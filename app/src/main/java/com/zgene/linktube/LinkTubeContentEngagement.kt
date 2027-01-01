package com.zgene.linktube

import io.github.jan.supabase.SupabaseClient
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

internal data class LinkTubeContentMetric(
    val contentId: String,
    val viewCount: Long = 0L,
    val likeCount: Long = 0L,
    val isLiked: Boolean = false
)

private fun JsonObject.contentMetricLong(key: String): Long =
    this[key]?.jsonPrimitive?.longOrNull ?: 0L

private fun JsonObject.contentMetricBoolean(key: String): Boolean =
    this[key]?.jsonPrimitive?.booleanOrNull ?: false

private fun JsonObject.toLinkTubeContentMetric(): LinkTubeContentMetric =
    LinkTubeContentMetric(
        contentId = this["content_id"]?.jsonPrimitive?.contentOrNull.orEmpty(),
        viewCount = contentMetricLong("view_count"),
        likeCount = contentMetricLong("like_count"),
        isLiked = contentMetricBoolean("is_liked")
    )

internal object LinkTubeContentEngagementStore {
    suspend fun loadMetrics(
        client: SupabaseClient,
        contentIds: List<String>
    ): Map<String, LinkTubeContentMetric> {
        val ids = contentIds.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        if (ids.isEmpty()) return emptyMap()

        return ids.chunked(100).flatMap { batch ->
            client.postgrest.rpc(
                function = "get_creator_content_metrics",
                parameters = buildJsonObject {
                    put("p_content_ids", JsonArray(batch.map { JsonPrimitive(it) }))
                }
            ).decodeList<JsonObject>()
        }.map { it.toLinkTubeContentMetric() }
            .associateBy { it.contentId }
    }

    suspend fun setLiked(
        client: SupabaseClient,
        contentId: String,
        isLiked: Boolean
    ): LinkTubeContentMetric {
        require(contentId.isNotBlank()) { "Content identifier is missing." }
        val row = client.postgrest.rpc(
            function = "set_creator_content_like",
            parameters = buildJsonObject {
                put("p_content_id", contentId)
                put("p_is_liked", isLiked)
            }
        ).decodeList<JsonObject>().firstOrNull()
            ?: error("Supabase did not return the saved like status.")
        return row.toLinkTubeContentMetric()
    }

    suspend fun recordQualifiedView(
        client: SupabaseClient,
        contentId: String,
        playedSeconds: Int
    ): LinkTubeContentMetric {
        require(contentId.isNotBlank()) { "Content identifier is missing." }
        require(playedSeconds in 10..60) { "A qualified view requires 10 seconds of playback." }
        val row = client.postgrest.rpc(
            function = "record_creator_content_view",
            parameters = buildJsonObject {
                put("p_content_id", contentId)
                put("p_played_seconds", playedSeconds)
            }
        ).decodeList<JsonObject>().firstOrNull()
            ?: error("Supabase did not return the saved view count.")
        return row.toLinkTubeContentMetric()
    }
}

internal fun formatLinkTubeContentCount(value: Long): String {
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
