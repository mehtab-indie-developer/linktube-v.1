package com.zgene.linktube

import androidx.compose.ui.graphics.Color
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

internal data class LinkTubeSubscriptionCreator(
    val id: String,
    val channelName: String,
    val profession: String
)

internal data class LinkTubeSubscriptionsSnapshot(
    val creatorIds: List<String> = emptyList(),
    val creators: List<LinkTubeSubscriptionCreator> = emptyList(),
    val videos: List<DemoVideo> = emptyList()
)

private fun JsonObject.subscriptionString(key: String): String =
    this[key]?.jsonPrimitive?.contentOrNull.orEmpty()

internal object LinkTubeSubscriptionStore {
    suspend fun loadCreatorIds(client: SupabaseClient, subscriberId: String): List<String> {
        return client.from("creator_subscriptions")
            .select {
                filter { eq("subscriber_id", subscriberId) }
            }
            .decodeList<JsonObject>()
            .map { it.subscriptionString("creator_id") }
            .filter { it.isNotBlank() && it != subscriberId }
            .distinct()
    }

    suspend fun load(client: SupabaseClient, subscriberId: String): LinkTubeSubscriptionsSnapshot {
        val creatorIds = loadCreatorIds(client, subscriberId)
        if (creatorIds.isEmpty()) return LinkTubeSubscriptionsSnapshot()

        val profileRows = creatorIds.chunked(100).flatMap { batch ->
            client.from("profiles")
                .select {
                    filter {
                        isIn("id", batch)
                        eq("profile_complete", true)
                    }
                }
                .decodeList<JsonObject>()
        }

        val creatorsById = profileRows.associate { row ->
            val id = row.subscriptionString("id")
            id to LinkTubeSubscriptionCreator(
                id = id,
                channelName = row.subscriptionString("channel_name")
                    .ifBlank { "LinkTube Creator" },
                profession = row.subscriptionString("profession")
            )
        }

        // A deleted or incomplete public profile is not shown, even if an old relation
        // remains visible during a database cleanup or session refresh.
        val visibleCreatorIds = creatorIds.filter { it in creatorsById }
        if (visibleCreatorIds.isEmpty()) {
            return LinkTubeSubscriptionsSnapshot(creatorIds = emptyList())
        }

        val contentRows = visibleCreatorIds.chunked(100).flatMap { batch ->
            client.from("creator_content")
                .select {
                    filter {
                        isIn("creator_id", batch)
                        eq("visibility", "public")
                    }
                }
                .decodeList<JsonObject>()
        }

        val creatorNameById = creatorsById.mapValues { it.value.channelName }
        val contentMetrics = runCatching {
            LinkTubeContentEngagementStore.loadMetrics(
                client,
                contentRows.map { it.subscriptionString("id") }
            )
        }.getOrDefault(emptyMap())
        val videos = contentRows
            .sortedByDescending { it.subscriptionString("created_at") }
            .distinctBy { row ->
                val sourceUrl = row["source_url"]?.jsonPrimitive?.contentOrNull
                    ?: row["media_url"]?.jsonPrimitive?.contentOrNull.orEmpty()
                "${row.subscriptionString("content_type")}:$sourceUrl"
            }
            .mapNotNull { row ->
                val creatorId = row.subscriptionString("creator_id")
                val creatorName = creatorNameById[creatorId] ?: return@mapNotNull null
                val contentCode = row.subscriptionString("content_code").trim()
                    .takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val sourceUrl = row["source_url"]?.jsonPrimitive?.contentOrNull
                    ?: row["media_url"]?.jsonPrimitive?.contentOrNull
                    ?: return@mapNotNull null
                val contentType = row.subscriptionString("content_type").lowercase()
                if (contentType != "video" && contentType != "shot") return@mapNotNull null

                val isShot = contentType == "shot"
                val contentId = row.subscriptionString("id").takeIf { it.isNotBlank() }
                val metric = contentId?.let { contentMetrics[it] }
                val platform = row.subscriptionString("source_platform").ifBlank { "YouTube" }
                DemoVideo(
                    id = Int.MIN_VALUE + (contentCode.hashCode() and 0x3fffffff),
                    creator = creatorName,
                    title = row.subscriptionString("title").ifBlank { "YouTube video" },
                    views = metric?.viewCount?.toString().orEmpty(),
                    age = "",
                    category = row.subscriptionString("category").ifBlank { "Other" },
                    source = platform,
                    duration = "",
                    live = false,
                    first = Color(0xFF1B4B42),
                    second = Color(0xFF4B9E77),
                    thumbnail = R.drawable.home_featured,
                    avatar = R.drawable.short_creator,
                    ratingVotes = listOf(0, 0, 0, 0, 0),
                    connectedPlatforms = listOf(platform),
                    contentUrl = sourceUrl,
                    aspectRatio = if (isShot) 9f / 16f else 16f / 9f,
                    contentCodeOverride = contentCode,
                    contentId = contentId,
                    viewCount = metric?.viewCount ?: 0L,
                    likeCount = metric?.likeCount ?: 0L,
                    isLiked = metric?.isLiked ?: false,
                    description = row.subscriptionString("description"),
                    creatorId = creatorId
                )
            }

        val creators = visibleCreatorIds.mapNotNull { creatorsById[it] }
        return LinkTubeSubscriptionsSnapshot(
            creatorIds = visibleCreatorIds,
            creators = creators,
            videos = videos
        )
    }

    suspend fun subscribe(client: SupabaseClient, subscriberId: String, creatorId: String) {
        require(subscriberId != creatorId) { "You cannot subscribe to your own creator profile." }
        val payload = buildJsonObject {
            put("subscriber_id", JsonPrimitive(subscriberId))
            put("creator_id", JsonPrimitive(creatorId))
        }
        client.from("creator_subscriptions").insert(payload)
    }

    suspend fun unsubscribe(client: SupabaseClient, subscriberId: String, creatorId: String) {
        client.from("creator_subscriptions").delete {
            filter {
                eq("subscriber_id", subscriberId)
                eq("creator_id", creatorId)
            }
        }
    }
}
