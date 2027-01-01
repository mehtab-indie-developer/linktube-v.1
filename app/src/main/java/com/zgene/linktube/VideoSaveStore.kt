package com.zgene.linktube

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

internal data class LinkTubeSavedContent(
    val contentCode: String,
    val contentType: String,
    val title: String,
    val creatorName: String,
    val sourcePlatform: String,
    val duration: String,
    val contentUrl: String? = null,
    val downloadUrl: String? = null,
    val thumbnailUrl: String? = null,
    val contentId: String? = null,
    val savedAt: String? = null
)

internal data class LinkTubePlaylist(
    val id: String,
    val name: String,
    val items: List<LinkTubeSavedContent> = emptyList(),
    val createdAt: String? = null
)

private fun JsonObject.readString(key: String): String =
    this[key]?.jsonPrimitive?.contentOrNull.orEmpty()

private fun JsonObject.readNullableString(key: String): String? =
    this[key]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }

internal object LinkTubeVideoSaveStore {
    suspend fun loadWatchLater(client: SupabaseClient, userId: String): List<LinkTubeSavedContent> {
        return client.from("watch_later")
            .select { filter { eq("user_id", userId) } }
            .decodeList<JsonObject>()
            .map { it.toSavedContent() }
            .sortedByDescending { it.savedAt.orEmpty() }
    }

    suspend fun saveWatchLater(
        client: SupabaseClient,
        userId: String,
        content: LinkTubeSavedContent
    ) {
        val payload = content.toJson(userId, includeWatchLaterFields = true)
        client.from("watch_later").upsert(payload) {
            onConflict = "user_id,content_code"
        }
    }

    suspend fun removeWatchLater(client: SupabaseClient, userId: String, contentCode: String) {
        client.from("watch_later").delete {
            filter {
                eq("user_id", userId)
                eq("content_code", contentCode)
            }
        }
    }

    suspend fun loadPlaylists(client: SupabaseClient, userId: String): List<LinkTubePlaylist> {
        val playlistRows = client.from("playlists")
            .select { filter { eq("user_id", userId) } }
            .decodeList<JsonObject>()

        if (playlistRows.isEmpty()) return emptyList()

        val itemRows = client.from("playlist_items")
            .select { filter { eq("user_id", userId) } }
            .decodeList<JsonObject>()

        val groupedItems = itemRows.groupBy { it.readString("playlist_id") }
        return playlistRows.map { row ->
            val id = row.readString("id")
            val items = groupedItems[id].orEmpty()
                .sortedBy { it["sort_order"]?.jsonPrimitive?.intOrNull ?: 0 }
                .map { it.toSavedContent() }
            LinkTubePlaylist(
                id = id,
                name = row.readString("name"),
                items = items,
                createdAt = row.readNullableString("created_at")
            )
        }.sortedByDescending { it.createdAt.orEmpty() }
    }

    suspend fun createPlaylist(client: SupabaseClient, userId: String, rawName: String): LinkTubePlaylist {
        val name = rawName.trim().take(80)
        require(name.isNotBlank()) { "Enter a playlist name." }

        val payload = buildJsonObject {
            put("user_id", JsonPrimitive(userId))
            put("name", JsonPrimitive(name))
        }
        client.from("playlists").insert(payload)

        val rows = client.from("playlists")
            .select { filter {
                eq("user_id", userId)
                eq("name", name)
            } }
            .decodeList<JsonObject>()

        val created = rows.maxByOrNull { it.readString("created_at") }
            ?: throw IllegalStateException("Playlist was created but could not be loaded.")
        return LinkTubePlaylist(
            id = created.readString("id"),
            name = created.readString("name"),
            createdAt = created.readNullableString("created_at")
        )
    }

    suspend fun addToPlaylist(
        client: SupabaseClient,
        userId: String,
        playlistId: String,
        content: LinkTubeSavedContent,
        sortOrder: Int = 0
    ) {
        val payload = buildJsonObject {
            put("playlist_id", JsonPrimitive(playlistId))
            put("user_id", JsonPrimitive(userId))
            put("content_id", content.contentId?.let { JsonPrimitive(it) } ?: JsonNull)
            put("content_code", JsonPrimitive(content.contentCode))
            put("content_type", JsonPrimitive(content.contentType))
            put("title", JsonPrimitive(content.title))
            put("creator_name", JsonPrimitive(content.creatorName))
            put("source_platform", JsonPrimitive(content.sourcePlatform))
            put("duration", JsonPrimitive(content.duration))
            put("content_url", content.contentUrl?.let { JsonPrimitive(it) } ?: JsonNull)
            put("download_url", content.downloadUrl?.let { JsonPrimitive(it) } ?: JsonNull)
            put("thumbnail_url", content.thumbnailUrl?.let { JsonPrimitive(it) } ?: JsonNull)
            put("sort_order", JsonPrimitive(sortOrder))
        }
        client.from("playlist_items").upsert(payload) {
            onConflict = "playlist_id,content_code"
        }
    }

    suspend fun removeFromPlaylist(
        client: SupabaseClient,
        userId: String,
        playlistId: String,
        contentCode: String
    ) {
        client.from("playlist_items").delete {
            filter {
                eq("user_id", userId)
                eq("playlist_id", playlistId)
                eq("content_code", contentCode)
            }
        }
    }

    suspend fun deletePlaylist(client: SupabaseClient, userId: String, playlistId: String) {
        client.from("playlist_items").delete {
            filter {
                eq("user_id", userId)
                eq("playlist_id", playlistId)
            }
        }
        client.from("playlists").delete {
            filter {
                eq("user_id", userId)
                eq("id", playlistId)
            }
        }
    }

    suspend fun reorderPlaylist(
        client: SupabaseClient,
        userId: String,
        playlistId: String,
        orderedContentCodes: List<String>
    ) {
        orderedContentCodes.forEachIndexed { index, code ->
            val payload = buildJsonObject { put("sort_order", JsonPrimitive(index)) }
            client.from("playlist_items").update(payload) {
                filter {
                    eq("user_id", userId)
                    eq("playlist_id", playlistId)
                    eq("content_code", code)
                }
            }
        }
    }

    private fun LinkTubeSavedContent.toJson(
        userId: String,
        includeWatchLaterFields: Boolean
    ) = buildJsonObject {
        put("user_id", JsonPrimitive(userId))
        put("content_id", contentId?.let { JsonPrimitive(it) } ?: JsonNull)
        put("content_code", JsonPrimitive(contentCode))
        put("content_type", JsonPrimitive(contentType))
        put("title", JsonPrimitive(title))
        put("creator_name", JsonPrimitive(creatorName))
        put("source_platform", JsonPrimitive(sourcePlatform))
        put("duration", JsonPrimitive(duration))
        put("content_url", contentUrl?.let { JsonPrimitive(it) } ?: JsonNull)
        put("download_url", downloadUrl?.let { JsonPrimitive(it) } ?: JsonNull)
        put("thumbnail_key", JsonNull)
        put("thumbnail_url", thumbnailUrl?.let { JsonPrimitive(it) } ?: JsonNull)
    }

    private fun JsonObject.toSavedContent() = LinkTubeSavedContent(
        contentCode = readString("content_code"),
        contentType = readString("content_type"),
        title = readString("title"),
        creatorName = readString("creator_name"),
        sourcePlatform = readString("source_platform"),
        duration = readString("duration"),
        contentUrl = readNullableString("content_url"),
        downloadUrl = readNullableString("download_url"),
        thumbnailUrl = readNullableString("thumbnail_url"),
        contentId = readNullableString("content_id"),
        savedAt = readNullableString("saved_at") ?: readNullableString("added_at")
    )
}
