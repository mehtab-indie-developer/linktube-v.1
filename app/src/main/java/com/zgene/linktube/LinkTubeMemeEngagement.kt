package com.zgene.linktube

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

internal data class LinkTubeMemeMetric(
    val viewCount: Long,
    val likeCount: Long,
    val isLiked: Boolean
)

internal data class LinkTubeMemeLikeState(
    val isLiked: Boolean,
    val likeCount: Long
)

internal data class LinkTubeMemeFeedItem(
    val id: String,
    val creatorId: String,
    val creatorName: String,
    val creatorAvatarUrl: String?,
    val title: String,
    val tags: List<String>,
    val imageUrl: String,
    val createdAt: String,
    val viewCount: Long,
    val likeCount: Long,
    val isLiked: Boolean
)

private fun JsonObject.memeString(key: String): String =
    this[key]?.jsonPrimitive?.contentOrNull.orEmpty()

private fun JsonObject.memeLong(key: String): Long =
    this[key]?.jsonPrimitive?.longOrNull ?: 0L

private fun JsonObject.memeBoolean(key: String): Boolean =
    this[key]?.jsonPrimitive?.booleanOrNull ?: false

internal fun formatLinkTubeMemeCount(value: Long): String {
    val safeValue = value.coerceAtLeast(0L)
    return when {
        safeValue >= 1_000_000L ->
            (safeValue / 1_000_000L).toString() + "." +
                ((safeValue % 1_000_000L) / 100_000L).toString() + "M"
        safeValue >= 10_000L ->
            (safeValue / 1_000L).toString() + "K"
        safeValue >= 1_000L ->
            (safeValue / 1_000L).toString() + "." +
                ((safeValue % 1_000L) / 100L).toString() + "K"
        else -> safeValue.toString()
    }
}

internal object LinkTubeMemeEngagementStore {
    suspend fun loadMetrics(
        client: SupabaseClient,
        memeIds: List<String>
    ): Map<String, LinkTubeMemeMetric> {
        val uniqueIds = memeIds.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        if (uniqueIds.isEmpty()) return emptyMap()

        return uniqueIds.chunked(100).flatMap { batch ->
            client.postgrest.rpc(
                function = "get_creator_meme_metrics",
                parameters = buildJsonObject {
                    put("p_meme_ids", JsonArray(batch.map { JsonPrimitive(it) }))
                }
            ).decodeList<JsonObject>()
        }.associate { row ->
            row.memeString("meme_id") to LinkTubeMemeMetric(
                viewCount = row.memeLong("view_count"),
                likeCount = row.memeLong("like_count"),
                isLiked = row.memeBoolean("is_liked")
            )
        }
    }

    suspend fun loadDownloadCounts(
        client: SupabaseClient,
        memeIds: List<String>
    ): Map<String, Long> {
        val uniqueIds = memeIds.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        if (uniqueIds.isEmpty()) return emptyMap()

        return uniqueIds.chunked(100).flatMap { batch ->
            client.postgrest.rpc(
                function = "get_creator_meme_download_counts",
                parameters = buildJsonObject {
                    put("p_meme_ids", JsonArray(batch.map { JsonPrimitive(it) }))
                }
            ).decodeList<JsonObject>()
        }.associate { row ->
            row.memeString("meme_id") to row.memeLong("download_count")
        }
    }

    suspend fun loadPublicFeed(
        client: SupabaseClient,
        currentCreatorId: String? = null,
        currentCreatorAvatarUrl: String? = null
    ): List<LinkTubeMemeFeedItem> {
        val memeRows = client.from("creator_memes")
            .select { filter { eq("visibility", "public") } }
            .decodeList<JsonObject>()
            .sortedByDescending { it.memeString("created_at") }
        if (memeRows.isEmpty()) return emptyList()

        val creatorIds = memeRows.map { it.memeString("creator_id") }
            .filter { it.isNotBlank() }
            .distinct()

        val creatorNames = runCatching {
            client.from("profiles")
                .select { filter { eq("profile_complete", true) } }
                .decodeList<JsonObject>()
                .associate { row ->
                    row.memeString("id") to row.memeString("channel_name")
                        .ifBlank { "LinkTube Creator" }
                }
        }.getOrDefault(emptyMap())

        val creatorAvatars = runCatching {
            creatorIds.chunked(100).flatMap { batch ->
                client.postgrest.rpc(
                    function = "get_public_creator_google_avatars",
                    parameters = buildJsonObject {
                        put("p_creator_ids", JsonArray(batch.map { JsonPrimitive(it) }))
                    }
                ).decodeList<JsonObject>()
            }.associate { row ->
                row.memeString("creator_id") to row.memeString("google_avatar_url")
            }
        }.getOrDefault(emptyMap())

        val metrics = runCatching {
            loadMetrics(client, memeRows.map { it.memeString("id") })
        }.getOrDefault(emptyMap())

        return memeRows.mapNotNull { row ->
            val memeId = row.memeString("id").takeIf { it.isNotBlank() }
                ?: return@mapNotNull null
            val creatorId = row.memeString("creator_id")
            val imageUrl = row.memeString("image_url")
                .takeIf { it.startsWith("https://") }
                ?: return@mapNotNull null
            val metric = metrics[memeId]
            LinkTubeMemeFeedItem(
                id = memeId,
                creatorId = creatorId,
                creatorName = creatorNames[creatorId] ?: "LinkTube Creator",
                creatorAvatarUrl = if (creatorId == currentCreatorId) {
                    currentCreatorAvatarUrl?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
                        ?: creatorAvatars[creatorId]?.takeIf { it.startsWith("https://") }
                } else {
                    creatorAvatars[creatorId]?.takeIf { it.startsWith("https://") }
                },
                title = row.memeString("title"),
                tags = (row["tags"] as? JsonArray)
                    ?.mapNotNull { it.jsonPrimitive.contentOrNull }
                    .orEmpty(),
                imageUrl = imageUrl,
                createdAt = row.memeString("created_at"),
                viewCount = metric?.viewCount ?: 0L,
                likeCount = metric?.likeCount ?: 0L,
                isLiked = metric?.isLiked ?: false
            )
        }
    }

    suspend fun setLiked(
        client: SupabaseClient,
        memeId: String,
        isLiked: Boolean
    ): LinkTubeMemeLikeState {
        require(memeId.isNotBlank()) { "Meme identifier is missing." }
        val row = client.postgrest.rpc(
            function = "set_creator_meme_like",
            parameters = buildJsonObject {
                put("p_meme_id", memeId)
                put("p_is_liked", isLiked)
            }
        ).decodeList<JsonObject>().firstOrNull()
            ?: error("Supabase did not return the saved like status.")
        return LinkTubeMemeLikeState(
            isLiked = row.memeBoolean("is_liked"),
            likeCount = row.memeLong("like_count")
        )
    }
}
