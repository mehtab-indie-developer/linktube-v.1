package com.zgene.linktube

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

private object LinkTubeThumbnailCache {
    private val images = ConcurrentHashMap<String, String>()

    fun get(sourceUrl: String): String? = images[sourceUrl]

    fun put(sourceUrl: String, imageUrl: String) {
        images[sourceUrl] = imageUrl
    }
}

/**
 * Loads the public preview image supplied by the source platform (or its
 * supported oEmbed metadata service). It does not download the video itself.
 */
@Composable
internal fun LinkTubeVideoThumbnail(
    rawUrl: String?,
    platformName: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val sourceUrl = rawUrl?.trim().orEmpty()
    val initialImage = remember(sourceUrl) {
        LinkTubeThumbnailCache.get(sourceUrl) ?: youtubeThumbnailUrl(sourceUrl)
    }
    var imageUrl by remember(sourceUrl) { mutableStateOf(initialImage) }

    LaunchedEffect(sourceUrl) {
        if (sourceUrl.isNotBlank() && imageUrl.isNullOrBlank()) {
            val resolved = fetchLinkTubeThumbnail(sourceUrl)
            if (!resolved.isNullOrBlank()) {
                LinkTubeThumbnailCache.put(sourceUrl, resolved)
                imageUrl = resolved
            }
        }
    }

    val palette = platformThumbnailPalette(platformName)
    Box(
        modifier = modifier.background(
            Brush.linearGradient(listOf(palette.first, palette.second))
        ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = platformName.uppercase(Locale.ROOT),
            color = Color.White.copy(alpha = 0.90f),
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp
        )
        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}

private fun platformThumbnailPalette(platformName: String): Pair<Color, Color> {
    return when (platformName.lowercase(Locale.ROOT)) {
        "youtube" -> Color(0xFF5A111B) to Color(0xFFAB2532)
        "instagram" -> Color(0xFF67234E) to Color(0xFFB94772)
        "facebook" -> Color(0xFF123B76) to Color(0xFF2472C8)
        "tiktok" -> Color(0xFF101820) to Color(0xFF394552)
        "x", "twitter" -> Color(0xFF121923) to Color(0xFF35475E)
        "reddit" -> Color(0xFF762B12) to Color(0xFFD85B22)
        "vimeo" -> Color(0xFF10435E) to Color(0xFF1AB7EA)
        "twitch" -> Color(0xFF3D2867) to Color(0xFF9146FF)
        else -> Color(0xFF253449) to Color(0xFF526A89)
    }
}

/** Returns only known provider metadata endpoints for safe public video links. */
internal fun thumbnailMetadataEndpoint(rawUrl: String): String? {
    val value = rawUrl.trim()
    val uri = runCatching { URI(value) }.getOrNull() ?: return null
    val scheme = uri.scheme?.lowercase(Locale.ROOT)
    if (scheme != "https" && scheme != "http") return null
    val host = uri.host?.lowercase(Locale.ROOT) ?: return null
    val encoded = URLEncoder.encode(value, "UTF-8")

    return when {
        host == "youtu.be" || host == "youtube.com" || host.endsWith(".youtube.com") ||
            host == "youtube-nocookie.com" || host.endsWith(".youtube-nocookie.com") -> null
        host == "vimeo.com" || host.endsWith(".vimeo.com") ->
            "https://vimeo.com/api/oembed.json?url=$encoded"
        host == "tiktok.com" || host.endsWith(".tiktok.com") ->
            "https://www.tiktok.com/oembed?url=$encoded"
        host == "reddit.com" || host.endsWith(".reddit.com") ->
            redditPostJsonEndpoint(uri)
        host == "instagram.com" || host.endsWith(".instagram.com") ||
            host == "facebook.com" || host.endsWith(".facebook.com") ||
            host == "x.com" || host.endsWith(".x.com") ||
            host == "twitter.com" || host.endsWith(".twitter.com") ->
            "https://noembed.com/embed?url=$encoded"
        else -> null
    }
}

private fun redditPostJsonEndpoint(uri: URI): String? {
    val segments = uri.path.orEmpty().split('/').filter { it.isNotBlank() }
    val commentsIndex = segments.indexOf("comments")
    val postId = segments.getOrNull(commentsIndex + 1)
    if (segments.firstOrNull() != "r" || commentsIndex < 2 ||
        postId?.matches(Regex("[a-z0-9]+", RegexOption.IGNORE_CASE)) != true
    ) return null

    val rawPath = uri.rawPath?.trimEnd('/')?.takeIf { it.startsWith("/r/") } ?: return null
    return "https://www.reddit.com$rawPath.json?raw_json=1"
}

internal fun normalizeLinkTubeThumbnailUrl(rawImageUrl: String?): String? {
    val raw = rawImageUrl?.trim()?.replace("&amp;", "&").orEmpty()
    if (raw.isBlank()) return null
    val httpsUrl = when {
        raw.startsWith("https://", ignoreCase = true) -> raw
        raw.startsWith("http://", ignoreCase = true) -> "https://" + raw.substring(7)
        else -> return null
    }
    val uri = runCatching { URI(httpsUrl) }.getOrNull() ?: return null
    if (uri.scheme != "https" || uri.host.isNullOrBlank() || uri.userInfo != null) return null
    return httpsUrl
}

internal fun thumbnailImageFromMetadata(rawUrl: String, responseBody: String): String? {
    val host = runCatching { URI(rawUrl.trim()).host?.lowercase(Locale.ROOT) }.getOrNull().orEmpty()
    val imageUrl = if (host == "reddit.com" || host.endsWith(".reddit.com")) {
        runCatching {
            val listing = JSONArray(responseBody).optJSONObject(0)?.optJSONObject("data")
            val post = listing?.optJSONArray("children")
                ?.optJSONObject(0)?.optJSONObject("data")
            val previewImage = post?.optJSONObject("preview")
                ?.optJSONArray("images")?.optJSONObject(0)
                ?.optJSONObject("source")?.optString("url")
            val thumbnail = post?.optString("thumbnail")
            previewImage?.takeIf { it.isNotBlank() && it != "null" } ?: thumbnail
        }.getOrNull()
    } else {
        runCatching { JSONObject(responseBody).optString("thumbnail_url") }.getOrNull()
    }
    return normalizeLinkTubeThumbnailUrl(imageUrl)
}

private suspend fun fetchLinkTubeThumbnail(sourceUrl: String): String? = withContext(Dispatchers.IO) {
    val endpoint = thumbnailMetadataEndpoint(sourceUrl) ?: return@withContext null
    val connection = runCatching {
        URL(endpoint).openConnection() as? HttpURLConnection
    }.getOrNull() ?: return@withContext null

    try {
        connection.requestMethod = "GET"
        connection.connectTimeout = 5_000
        connection.readTimeout = 5_000
        connection.setRequestProperty("Accept", "application/json")
        connection.setRequestProperty("User-Agent", "LinkTube Android video-preview/1.0")
        val status = connection.responseCode
        if (status !in 200..299) return@withContext null

        val responseBody = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        if (responseBody.length > 750_000) return@withContext null
        thumbnailImageFromMetadata(sourceUrl, responseBody)
    } catch (_: Exception) {
        null
    } finally {
        connection.disconnect()
    }
}
