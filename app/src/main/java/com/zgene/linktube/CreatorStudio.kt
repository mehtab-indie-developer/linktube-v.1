package com.zgene.linktube

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.net.URI
import java.time.Instant
import java.time.OffsetDateTime
import java.time.temporal.ChronoUnit
import java.util.UUID

internal val LINKTUBE_VIDEO_CATEGORIES = listOf(
    "Gaming", "Music", "Live", "Action", "Education", "Animals", "Technology",
    "Entertainment", "Sports", "News", "Comedy", "Lifestyle", "Travel", "Science", "Other"
)

internal data class LinkTubeCreatorContent(
    val id: String,
    val creatorId: String,
    val contentCode: String,
    val category: String,
    val contentType: String,
    val title: String,
    val description: String,
    val sourcePlatform: String,
    val sourceUrl: String?,
    val mediaUrl: String?,
    val thumbnailUrl: String?,
    val visibility: String,
    val createdAt: String?
) {
    val playerPlatform: String
        get() = platformNameFromUrl(mediaUrl) ?: sourcePlatform

    val isShort: Boolean
        get() = contentType.equals("shot", ignoreCase = true)
}

private fun platformNameFromUrl(raw: String?): String? {
    val host = runCatching {
        URI(raw?.trim().orEmpty()).host?.lowercase()?.removePrefix("www.")
    }.getOrNull() ?: return null

    return when {
        host == "youtu.be" || host.endsWith("youtube.com") -> "YouTube"
        host.endsWith("instagram.com") -> "Instagram"
        host.endsWith("facebook.com") || host == "fb.watch" -> "Facebook"
        host.endsWith("tiktok.com") -> "TikTok"
        host == "x.com" || host.endsWith("twitter.com") -> "X"
        host.endsWith("vimeo.com") -> "Vimeo"
        host.endsWith("reddit.com") || host == "redd.it" -> "Reddit"
        host.endsWith("twitch.tv") -> "Twitch"
        else -> host.removePrefix("m.")
    }
}

private fun JsonObject.creatorString(key: String): String =
    this[key]?.jsonPrimitive?.contentOrNull.orEmpty()

private fun JsonObject.creatorNullableString(key: String): String? =
    this[key]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }

private fun JsonObject.toCreatorContent(): LinkTubeCreatorContent = LinkTubeCreatorContent(
    id = creatorString("id"),
    creatorId = creatorString("creator_id"),
    contentCode = creatorString("content_code"),
    category = creatorString("category").ifBlank { "Other" },
    contentType = creatorString("content_type"),
    title = creatorString("title"),
    description = creatorString("description"),
    sourcePlatform = creatorString("source_platform"),
    sourceUrl = creatorNullableString("source_url"),
    mediaUrl = creatorNullableString("media_url"),
    thumbnailUrl = creatorNullableString("thumbnail_url"),
    visibility = creatorString("visibility"),
    createdAt = creatorNullableString("created_at")
)

/**
 * LinkTube currently accepts YouTube only. A normal Video must be a YouTube
 * watch/share/embed/live URL; a Shot must use the YouTube Shorts route.
 */
internal fun isSupportedYouTubeUploadUrl(rawUrl: String, contentType: String): Boolean {
    val uri = runCatching { URI(rawUrl.trim()) }.getOrNull() ?: return false
    if (!uri.scheme.equals("https", ignoreCase = true)) return false
    if (uri.userInfo != null || (uri.port != -1 && uri.port != 443)) return false

    val host = uri.host?.lowercase()?.removePrefix("www.") ?: return false
    val videoHosts = setOf("youtube.com", "m.youtube.com", "music.youtube.com")
    val isShortHost = host in videoHosts
    val isShortLinkHost = host == "youtu.be"
    if (!isShortHost && !isShortLinkHost) return false

    val segments = uri.path.orEmpty().split('/').filter { it.isNotBlank() }
    fun isVideoId(value: String?): Boolean = value?.matches(Regex("[A-Za-z0-9_-]{11}")) == true

    return when (contentType.lowercase()) {
        "shot" -> isShortHost &&
            segments.size == 2 &&
            segments[0].equals("shorts", ignoreCase = true) &&
            isVideoId(segments[1])

        "video" -> when {
            isShortLinkHost -> segments.size == 1 && isVideoId(segments.firstOrNull())
            !isShortHost -> false
            segments.firstOrNull().equals("watch", ignoreCase = true) -> {
                val videoId = uri.rawQuery.orEmpty()
                    .split('&')
                    .firstOrNull { it.startsWith("v=") }
                    ?.substringAfter('=')
                segments.size == 1 && isVideoId(videoId)
            }
            segments.size == 2 &&
                (segments[0].equals("embed", ignoreCase = true) ||
                    segments[0].equals("live", ignoreCase = true)) -> isVideoId(segments[1])
            else -> false
        }

        else -> false
    }
}

/**
 * All creator uploads are saved in the existing public.creator_content table.
 * The authenticated user's id is always used as creator_id; RLS remains the
 * final ownership check on every read and write.
 */
internal object LinkTubeCreatorContentStore {
    fun newContentCode(contentType: String): String {
        val prefix = if (contentType.equals("Shot", true)) "LT-SHOT" else "LT-VID"
        return "$prefix-${UUID.randomUUID().toString().replace("-", "").take(16).uppercase()}"
    }

    suspend fun load(client: SupabaseClient, creatorId: String): List<LinkTubeCreatorContent> {
        return client.from("creator_content")
            .select {
                filter { eq("creator_id", creatorId) }
            }
            .decodeList<JsonObject>()
            .map { it.toCreatorContent() }
            .sortedByDescending { it.createdAt.orEmpty() }
    }

    suspend fun loadPublic(client: SupabaseClient): List<LinkTubeCreatorContent> {
        return client.from("creator_content")
            .select {
                filter { eq("visibility", "public") }
            }
            .decodeList<JsonObject>()
            .map { it.toCreatorContent() }
            .sortedByDescending { it.createdAt.orEmpty() }
    }

    suspend fun publish(
        client: SupabaseClient,
        creatorId: String,
        contentType: String,
        category: String,
        title: String,
        description: String,
        sourcePlatform: String,
        sourceUrl: String,
        mediaUrl: String
    ): LinkTubeCreatorContent {
        require(creatorId.isNotBlank()) { "Sign in before publishing." }
        require(contentType.equals("Video", true) || contentType.equals("Shot", true)) {
            "Only videos and Shots can be published."
        }
        require(title.trim().isNotBlank()) { "Enter a title before publishing." }
        require(category in LINKTUBE_VIDEO_CATEGORIES) { "Select a valid video category." }
        require(sourcePlatform.equals("YouTube", ignoreCase = true)) {
            "LinkTube currently accepts YouTube uploads only."
        }
        require(sourceUrl.trim() == mediaUrl.trim()) {
            "The original YouTube link is also used as the LinkTube player link."
        }
        require(isSupportedYouTubeUploadUrl(sourceUrl, contentType)) {
            if (contentType.equals("Shot", ignoreCase = true)) {
                "Paste a valid YouTube Shorts link."
            } else {
                "Paste a valid YouTube video link."
            }
        }

        val contentCode = newContentCode(contentType)
        val payload = buildJsonObject {
            put("creator_id", JsonPrimitive(creatorId))
            put("content_code", JsonPrimitive(contentCode))
            put("content_type", JsonPrimitive(contentType.lowercase()))
            put("title", JsonPrimitive(title.trim().take(180)))
            put("category", JsonPrimitive(category))
            put("description", JsonPrimitive(description.trim()))
            put("source_platform", JsonPrimitive(sourcePlatform))
            put("source_url", JsonPrimitive(sourceUrl.trim()))
            put("media_url", JsonPrimitive(mediaUrl.trim()))
            put("thumbnail_url", JsonNull)
            put("visibility", JsonPrimitive("public"))
        }

        client.from("creator_content").insert(payload)

        // Confirm the row is readable under the signed-in creator's RLS policy.
        val saved = client.from("creator_content")
            .select {
                filter {
                    eq("creator_id", creatorId)
                    eq("content_code", contentCode)
                }
            }
            .decodeList<JsonObject>()
            .firstOrNull()
            ?: throw IllegalStateException("The upload request completed, but the saved content could not be reloaded.")

        return saved.toCreatorContent()
    }

}

private val StudioNavy = Color(0xFF090B19)
private val StudioPanel = Color(0xFF17142D)
private val StudioPanelAlt = Color(0xFF21183C)
private val StudioPurple = Color(0xFF8B38FF)
private val StudioBlue = Color(0xFF3677FF)
private val StudioMuted = Color(0xFFAAA7C3)

@Composable
internal fun LinkTubeCreatorStudioScreen(
    profile: LinkTubeProfile?,
    content: List<LinkTubeCreatorContent>,
    loading: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onCreate: () -> Unit,
    onOpenContent: (LinkTubeCreatorContent) -> Unit
) {
    val selectedRangeState = remember { androidx.compose.runtime.mutableStateOf("All") }
    val selectedRange = selectedRangeState.value
    val filteredContent = remember(content, selectedRange) {
        val days = when (selectedRange) {
            "7D" -> 7L
            "30D" -> 30L
            "90D" -> 90L
            else -> null
        }
        val cutoff = days?.let { Instant.now().minus(it, ChronoUnit.DAYS) }
        if (cutoff == null) content
        else content.filter { item ->
            val instant = parseCreatorInstant(item.createdAt)
            instant != null && !instant.isBefore(cutoff)
        }
    }
    val videoCount = filteredContent.count { !it.isShort }
    val shotCount = filteredContent.count { it.isShort }
    val creatorName = profile?.channelName?.takeIf { it.isNotBlank() } ?: "Creator"
    val showAllUploads: () -> Unit = { selectedRangeState.value = "All" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(StudioNavy, Color(0xFF111029), Color(0xFF080A15))))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Column(Modifier.weight(1f)) {
                Text("LINKTUBE / CREATOR SPACE", color = StudioMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("Creator Studio", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            }
            IconButton(onClick = onRefresh, enabled = !loading) {
                Icon(Icons.Filled.Refresh, contentDescription = "Refresh Studio", tint = Color.White)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = StudioPanel,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                ) {
                    Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(54.dp).clip(CircleShape)
                                .background(Brush.linearGradient(listOf(StudioPurple, StudioBlue))),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!profile?.avatarUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = profile?.avatarUrl,
                                    contentDescription = "Creator avatar",
                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text(creatorName.take(1).uppercase(), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(creatorName, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                            Text(profile?.profession?.ifBlank { "LinkTube Creator" } ?: "LinkTube Creator", color = StudioMuted, fontSize = 11.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CloudDone, null, tint = Color(0xFF49D6A0), modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Synced with your LinkTube account", color = Color(0xFF8FE4C0), fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("YOUR PERFORMANCE", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        listOf("7D", "30D", "90D", "All").forEach { range ->
                            FilterChip(
                                selected = selectedRange == range,
                                onClick = { selectedRangeState.value = range },
                                label = { Text(range, fontSize = 9.sp) }
                            )
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    StudioMetricCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.VideoLibrary,
                        label = "Published",
                        value = filteredContent.size.toString(),
                        note = "Saved to your account",
                        accent = StudioBlue
                    )
                    StudioMetricCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.Visibility,
                        label = "Views",
                        value = "—",
                        note = "Tracking not active",
                        accent = StudioPurple
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    StudioMetricCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.Movie,
                        label = "Videos",
                        value = videoCount.toString(),
                        note = "Published videos",
                        accent = Color(0xFF28B9A0)
                    )
                    StudioMetricCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.PlayArrow,
                        label = "Shots",
                        value = shotCount.toString(),
                        note = "Published short content",
                        accent = Color(0xFFFF8B5C)
                    )
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(17.dp),
                    color = StudioPanelAlt,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF6D43A8).copy(alpha = 0.35f))
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AccessTime, null, tint = Color(0xFFBE9BFF), modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(7.dp))
                            Text("Watch time & engagement", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "These numbers will appear after LinkTube playback analytics are connected. External platform views are not counted as LinkTube views.",
                            color = StudioMuted,
                            fontSize = 10.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("YOUR PUBLISHED CONTENT", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.9.sp, modifier = Modifier.weight(1f))
                    Button(
                        onClick = onCreate,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StudioPurple),
                        contentPadding = PaddingValues(horizontal = 11.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (loading) {
                item {
                    Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = StudioPurple)
                    }
                }
            } else if (!errorMessage.isNullOrBlank()) {
                item {
                    StudioMessageCard(
                        title = "Couldn't load your saved content",
                        detail = errorMessage,
                        action = "Try again",
                        onAction = onRefresh
                    )
                }
            } else if (filteredContent.isEmpty()) {
                item {
                    StudioMessageCard(
                        title = if (content.isEmpty()) "Your Studio is ready" else "No uploads in this period",
                        detail = if (content.isEmpty()) {
                            "Videos and Shots you publish from Create will be saved to your LinkTube account and shown here."
                        } else {
                            "Choose another date range to see your saved uploads."
                        },
                        action = if (content.isEmpty()) "Publish your first video" else "Show all uploads",
                        onAction = if (content.isEmpty()) onCreate else showAllUploads
                    )
                }
            } else {
                items(filteredContent, key = { it.id }) { item ->
                    CreatorStudioContentCard(item = item, onClick = { onOpenContent(item) })
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(17.dp),
                    color = StudioPanel,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("CREATOR EARNINGS", color = Color(0xFFD1AEFF), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                        Text("Earnings are not connected yet", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "No estimated balance or payout is shown until verified LinkTube revenue records are available.",
                            color = StudioMuted,
                            fontSize = 10.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioMetricCard(
    modifier: Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    note: String,
    accent: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = StudioPanel),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text(label, color = StudioMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Text(value, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
            Text(note, color = StudioMuted, fontSize = 8.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun CreatorStudioContentCard(
    item: LinkTubeCreatorContent,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = StudioPanel),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(width = 116.dp, height = 82.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color(0xFF282342)),
                contentAlignment = Alignment.Center
            ) {
                if (!item.thumbnailUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = item.thumbnailUrl,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    LinkTubeVideoThumbnail(
                        rawUrl = item.mediaUrl ?: item.sourceUrl,
                        platformName = item.playerPlatform,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Surface(
                    modifier = Modifier.align(Alignment.BottomStart).padding(5.dp),
                    shape = RoundedCornerShape(5.dp),
                    color = Color.Black.copy(alpha = 0.78f)
                ) {
                    Text(
                        if (item.isShort) "SHOT" else "VIDEO",
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(item.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    "Category: ${item.category}",
                    color = Color(0xFFBE9BFF),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Original: ${item.sourcePlatform}  •  Player: ${item.playerPlatform}",
                    color = StudioMuted,
                    fontSize = 9.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    if (item.visibility.equals("public", true)) "Published" else item.visibility.replaceFirstChar { it.uppercase() },
                    color = Color(0xFF81DEB6),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PlayArrow, null, tint = Color(0xFFBFA5FF), modifier = Modifier.size(14.dp))
                    Text("Open in LinkTube", color = Color(0xFFBFA5FF), fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun StudioMessageCard(
    title: String,
    detail: String,
    action: String,
    onAction: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = StudioPanel,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
    ) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Icon(Icons.Filled.VideoLibrary, null, tint = Color(0xFFBFA5FF), modifier = Modifier.size(32.dp))
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(detail, color = StudioMuted, fontSize = 10.sp, lineHeight = 15.sp)
            Button(onClick = onAction, colors = ButtonDefaults.buttonColors(containerColor = StudioPurple), shape = RoundedCornerShape(12.dp)) {
                Text(action, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun parseCreatorInstant(value: String?): Instant? {
    if (value.isNullOrBlank()) return null
    return runCatching { Instant.parse(value) }
        .recoverCatching { OffsetDateTime.parse(value).toInstant() }
        .getOrNull()
}
