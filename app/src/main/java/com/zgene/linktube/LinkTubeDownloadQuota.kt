package com.zgene.linktube

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

internal data class LinkTubeDownloadReservation(
    val allowed: Boolean,
    val reservationId: String?,
    val planTier: String,
    val dailyLimit: Int?,
    val usedCount: Int,
    val reservedCount: Int,
    val remainingCount: Int?
)

internal data class LinkTubeDownloadUsage(
    val planTier: String,
    val usedCount: Int,
    val reservedCount: Int,
    val dailyLimit: Int?,
    val remainingCount: Int?
) {
    val displayLabel: String
        get() = if (dailyLimit == null) {
            "Downloads today: $usedCount · Unlimited"
        } else {
            "Downloads today: ${usedCount + reservedCount} / $dailyLimit · ${remainingCount ?: 0} left"
        }
}

private fun JsonObject.downloadString(key: String): String =
    this[key]?.jsonPrimitive?.contentOrNull.orEmpty()

private fun JsonObject.downloadInt(key: String): Int =
    this[key]?.jsonPrimitive?.intOrNull ?: 0

private fun JsonObject.downloadNullableInt(key: String): Int? =
    this[key]?.jsonPrimitive?.intOrNull

private fun JsonObject.downloadBoolean(key: String): Boolean =
    this[key]?.jsonPrimitive?.booleanOrNull ?: false

internal object LinkTubeDownloadQuotaStore {
    suspend fun reserve(
        client: SupabaseClient,
        downloadType: String,
        contentId: String? = null,
        contentTitle: String? = null,
        mimeType: String? = null
    ): LinkTubeDownloadReservation {
        require(downloadType in setOf("meme_png", "video", "short", "audio", "other")) {
            "This download type is not supported by LinkTube."
        }

        val row = client.postgrest.rpc(
            function = "start_linktube_download",
            parameters = buildJsonObject {
                put("p_download_type", downloadType)
                put("p_content_id", contentId?.let(::JsonPrimitive) ?: JsonNull)
                put("p_content_title", contentTitle?.let(::JsonPrimitive) ?: JsonNull)
                put("p_mime_type", mimeType?.let(::JsonPrimitive) ?: JsonNull)
            }
        ).decodeList<JsonObject>().firstOrNull()
            ?: error("LinkTube did not return your daily download allowance.")

        return LinkTubeDownloadReservation(
            allowed = row.downloadBoolean("allowed"),
            reservationId = row.downloadString("reservation_id").takeIf { it.isNotBlank() },
            planTier = row.downloadString("plan_tier").ifBlank { "free" },
            dailyLimit = row.downloadNullableInt("daily_limit"),
            usedCount = row.downloadInt("used_count"),
            reservedCount = row.downloadInt("reserved_count"),
            remainingCount = row.downloadNullableInt("remaining_count")
        )
    }

    suspend fun complete(client: SupabaseClient, reservationId: String): Boolean {
        val row = client.postgrest.rpc(
            function = "complete_linktube_download",
            parameters = buildJsonObject {
                put("p_reservation_id", reservationId)
            }
        ).decodeList<JsonObject>().firstOrNull()
            ?: error("LinkTube could not confirm the completed download.")
        return row.downloadBoolean("completed")
    }

    suspend fun cancel(client: SupabaseClient, reservationId: String): Boolean {
        val row = client.postgrest.rpc(
            function = "cancel_linktube_download",
            parameters = buildJsonObject {
                put("p_reservation_id", reservationId)
            }
        ).decodeList<JsonObject>().firstOrNull()
            ?: error("LinkTube could not release the unused download allowance.")
        return row.downloadBoolean("cancelled")
    }

    suspend fun loadUsage(client: SupabaseClient): LinkTubeDownloadUsage {
        val row = client.postgrest.rpc(
            function = "get_linktube_download_usage"
        ).decodeList<JsonObject>().firstOrNull()
            ?: error("LinkTube could not load your download allowance.")
        return LinkTubeDownloadUsage(
            planTier = row.downloadString("plan_tier").ifBlank { "free" },
            usedCount = row.downloadInt("used_count"),
            reservedCount = row.downloadInt("reserved_count"),
            dailyLimit = row.downloadNullableInt("daily_limit"),
            remainingCount = row.downloadNullableInt("remaining_count")
        )
    }
}

/**
 * DownloadManager persists downloads outside the Compose screen. Keep the reservation id
 * beside the DownloadManager id so completion/failure can update the server even if the
 * user leaves the Downloads screen or Android recreates the process.
 */
internal object LinkTubeDownloadCompletionStore {
    private const val PREFERENCES = "linktube_download_quota"
    private const val KEY_PREFIX = "reservation_"

    fun rememberReservation(context: Context, downloadId: Long, reservationId: String) {
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PREFIX + downloadId, reservationId)
            .apply()
    }

    suspend fun finish(context: Context, downloadId: Long, successful: Boolean): Boolean {
        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        val key = KEY_PREFIX + downloadId
        val reservationId = preferences.getString(key, null) ?: return false

        if (successful) {
            LinkTubeDownloadQuotaStore.complete(LinkTubeAuth.client, reservationId)
        } else {
            LinkTubeDownloadQuotaStore.cancel(LinkTubeAuth.client, reservationId)
        }

        // Both RPCs are idempotent from the app's perspective. Remove the local mapping
        // only after the server responds, so the next screen open can retry on network loss.
        preferences.edit().remove(key).apply()
        return true
    }

    suspend fun reconcilePending(context: Context) {
        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        val pending = preferences.all.mapNotNull { (key, value) ->
            if (!key.startsWith(KEY_PREFIX) || value !is String) {
                null
            } else {
                key.removePrefix(KEY_PREFIX).toLongOrNull()?.let { it to value }
            }
        }

        for ((downloadId, _) in pending) {
            val status = withContext(Dispatchers.IO) {
                runCatching {
                    val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                    manager.query(DownloadManager.Query().setFilterById(downloadId)).use { cursor ->
                        if (!cursor.moveToFirst()) null
                        else {
                            val column = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                            if (column >= 0) cursor.getInt(column) else null
                        }
                    }
                }.getOrNull()
            }

            when (status) {
                DownloadManager.STATUS_SUCCESSFUL -> runCatching {
                    finish(context, downloadId, successful = true)
                }
                DownloadManager.STATUS_FAILED -> runCatching {
                    finish(context, downloadId, successful = false)
                }
                null -> runCatching {
                    finish(context, downloadId, successful = false)
                }
                else -> Unit
            }
        }
    }
}

internal class LinkTubeDownloadCompletionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != DownloadManager.ACTION_DOWNLOAD_COMPLETE) return
        val downloadId = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
        if (downloadId < 0L) return

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val status = runCatching {
                    val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                    manager.query(DownloadManager.Query().setFilterById(downloadId)).use { cursor ->
                        if (!cursor.moveToFirst()) null
                        else {
                            val column = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                            if (column >= 0) cursor.getInt(column) else null
                        }
                    }
                }.getOrNull()

                when (status) {
                    DownloadManager.STATUS_SUCCESSFUL ->
                        LinkTubeDownloadCompletionStore.finish(context, downloadId, successful = true)
                    DownloadManager.STATUS_FAILED ->
                        LinkTubeDownloadCompletionStore.finish(context, downloadId, successful = false)
                    else -> Unit
                }
            } catch (_: Exception) {
                // The saved preference mapping lets the next screen opening retry the RPC.
            } finally {
                pendingResult.finish()
            }
        }
    }
}
