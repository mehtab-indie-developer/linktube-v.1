package com.zgene.linktube

import java.net.URI
import java.util.Locale

internal const val DEFAULT_VIDEO_ASPECT_RATIO = 16f / 9f
internal const val DEFAULT_SHORT_ASPECT_RATIO = 9f / 16f

internal fun videoAspectRatioHint(rawUrl: String?): Float {
    val value = rawUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return DEFAULT_VIDEO_ASPECT_RATIO
    if (youtubeVideoId(value) == null) return DEFAULT_VIDEO_ASPECT_RATIO
    val uri = runCatching { URI(value) }.getOrNull() ?: return DEFAULT_VIDEO_ASPECT_RATIO
    val host = uri.host?.lowercase(Locale.ROOT) ?: return DEFAULT_VIDEO_ASPECT_RATIO
    val isYouTubeHost = host == "youtu.be" || host == "youtube.com" ||
        host.endsWith(".youtube.com") || host == "youtube-nocookie.com" ||
        host.endsWith(".youtube-nocookie.com")
    if (!isYouTubeHost) return DEFAULT_VIDEO_ASPECT_RATIO
    val path = uri.path.orEmpty().lowercase(Locale.ROOT)
    return if (path.startsWith("/shorts/")) DEFAULT_SHORT_ASPECT_RATIO else DEFAULT_VIDEO_ASPECT_RATIO
}

internal fun isNonLandscapeAspectRatio(aspectRatio: Float): Boolean =
    aspectRatio.isFinite() && aspectRatio > 0f && aspectRatio <= 1f

internal fun aspectRatioFromVideoDimensions(
    width: Int,
    height: Int,
    pixelWidthHeightRatio: Float = 1f,
    rotationDegrees: Int = 0
): Float? {
    if (width <= 0 || height <= 0) return null
    val pixelRatio = pixelWidthHeightRatio.takeIf { it.isFinite() && it > 0f } ?: 1f
    var ratio = width.toFloat() * pixelRatio / height.toFloat()
    if (rotationDegrees % 180 != 0) ratio = 1f / ratio
    return ratio.takeIf { it.isFinite() && it > 0f }
}
