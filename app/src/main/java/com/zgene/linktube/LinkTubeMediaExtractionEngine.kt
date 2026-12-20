package com.zgene.linktube

import java.net.URI
import java.util.Locale

internal sealed interface LinkTubeExtractionPlan {
    val normalizedUrl: String

    data class Invalid(
        override val normalizedUrl: String,
        val reason: String
    ) : LinkTubeExtractionPlan

    data class OfficialPlatformDownload(
        override val normalizedUrl: String,
        val platform: String,
        val message: String
    ) : LinkTubeExtractionPlan

    data class ProtectedTransport(
        override val normalizedUrl: String,
        val platform: String,
        val message: String
    ) : LinkTubeExtractionPlan

    data class AdaptiveStream(
        override val normalizedUrl: String,
        val format: String,
        val message: String
    ) : LinkTubeExtractionPlan

    data class DirectMediaFile(
        override val normalizedUrl: String,
        val extension: String
    ) : LinkTubeExtractionPlan

    data class WebPage(
        override val normalizedUrl: String
    ) : LinkTubeExtractionPlan
}

/** A small route handler for one source family. Add new authorized providers here. */
internal interface LinkTubePlatformRouteHandler {
    val id: String
    fun matches(uri: URI): Boolean
    fun createPlan(uri: URI): LinkTubeExtractionPlan
}

internal class LinkTubeMediaExtractionEngine(
    private val handlers: List<LinkTubePlatformRouteHandler>
) {
    fun route(rawUrl: String): LinkTubeExtractionPlan {
        val normalized = normalize(rawUrl)
            ?: return LinkTubeExtractionPlan.Invalid(
                normalizedUrl = rawUrl.trim(),
                reason = "Only valid public HTTP and HTTPS links are supported."
            )

        val uri = runCatching { URI(normalized) }.getOrNull()
            ?: return LinkTubeExtractionPlan.Invalid(normalized, "The link is malformed.")

        val handler = handlers.firstOrNull { it.matches(uri) }
            ?: return LinkTubeExtractionPlan.WebPage(normalized)

        return handler.createPlan(uri)
    }

    private fun normalize(rawUrl: String): String? {
        val raw = rawUrl.trim()
        if (raw.isEmpty() || raw.any(Char::isWhitespace)) return null
        val candidate = if (
            raw.startsWith("http://", ignoreCase = true) ||
            raw.startsWith("https://", ignoreCase = true)
        ) raw else "https://$raw"

        return runCatching {
            val uri = URI(candidate)
            val scheme = uri.scheme?.lowercase(Locale.ROOT)
            if (
                (scheme != "http" && scheme != "https") ||
                uri.host.isNullOrBlank() ||
                uri.userInfo != null
            ) null else uri.normalize().toASCIIString()
        }.getOrNull()
    }

    companion object {
        val default = LinkTubeMediaExtractionEngine(
            listOf(
                YouTubeRouteHandler,
                GoogleVideoTransportHandler,
                AdaptiveStreamRouteHandler,
                DirectMediaFileRouteHandler
            )
        )
    }
}

private object YouTubeRouteHandler : LinkTubePlatformRouteHandler {
    override val id = "youtube"

    override fun matches(uri: URI): Boolean {
        val host = uri.host.orEmpty().lowercase(Locale.ROOT)
        return host == "youtu.be" ||
            host == "youtube.com" ||
            host.endsWith(".youtube.com") ||
            host == "youtube-nocookie.com" ||
            host.endsWith(".youtube-nocookie.com")
    }

    override fun createPlan(uri: URI) = LinkTubeExtractionPlan.OfficialPlatformDownload(
        normalizedUrl = uri.toASCIIString(),
        platform = "YouTube",
        message = "Use YouTube's official Download option when it is available for this video."
    )
}

private object GoogleVideoTransportHandler : LinkTubePlatformRouteHandler {
    override val id = "googlevideo-transport"

    override fun matches(uri: URI): Boolean {
        val host = uri.host.orEmpty().lowercase(Locale.ROOT)
        return host == "googlevideo.com" || host.endsWith(".googlevideo.com")
    }

    override fun createPlan(uri: URI) = LinkTubeExtractionPlan.ProtectedTransport(
        normalizedUrl = uri.toASCIIString(),
        platform = "YouTube",
        message = "This is a protected YouTube media transport. LinkTube does not extract or bypass it."
    )
}

private object AdaptiveStreamRouteHandler : LinkTubePlatformRouteHandler {
    override val id = "adaptive-stream"

    override fun matches(uri: URI): Boolean {
        val path = uri.path.orEmpty().lowercase(Locale.ROOT)
        return path.endsWith(".m3u8") || path.endsWith(".mpd") ||
            path.endsWith(".ts") || path.endsWith(".m4s")
    }

    override fun createPlan(uri: URI): LinkTubeExtractionPlan {
        val path = uri.path.orEmpty().lowercase(Locale.ROOT)
        val format = if (path.endsWith(".m3u8") || path.endsWith(".ts")) "HLS" else "DASH"
        return LinkTubeExtractionPlan.AdaptiveStream(
            normalizedUrl = uri.toASCIIString(),
            format = format,
            message = "$format streams require a platform-authorized download provider."
        )
    }
}

private object DirectMediaFileRouteHandler : LinkTubePlatformRouteHandler {
    override val id = "direct-media-file"

    private val extensions = setOf(
        "mp4", "m4v", "mov", "webm", "3gp",
        "mp3", "m4a", "aac", "wav", "ogg", "flac"
    )

    override fun matches(uri: URI): Boolean {
        val extension = uri.path.orEmpty().substringAfterLast('.', "").lowercase(Locale.ROOT)
        return extension in extensions
    }

    override fun createPlan(uri: URI) = LinkTubeExtractionPlan.DirectMediaFile(
        normalizedUrl = uri.toASCIIString(),
        extension = uri.path.orEmpty().substringAfterLast('.', "").lowercase(Locale.ROOT)
    )
}
