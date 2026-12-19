package com.zgene.linktube

import java.net.URI
import java.util.Locale

internal const val DEFAULT_VIDEO_ASPECT_RATIO = 16f / 9f
internal const val DEFAULT_SHORT_ASPECT_RATIO = 9f / 16f

internal fun videoAspectRatioHint(rawUrl: String?): Float {
    val value = rawUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return DEFAULT_VIDEO_ASPECT_RATIO
    val uri = runCatching { URI(value) }.getOrNull() ?: return DEFAULT_VIDEO_ASPECT_RATIO
    val scheme = uri.scheme?.lowercase(Locale.ROOT)
    if (scheme != "https" && scheme != "http") return DEFAULT_VIDEO_ASPECT_RATIO
    val host = uri.host?.lowercase(Locale.ROOT) ?: return DEFAULT_VIDEO_ASPECT_RATIO
    val segments = uri.path.orEmpty().lowercase(Locale.ROOT).split('/').filter { it.isNotBlank() }

    val isYouTube = host == "youtu.be" || host == "youtube.com" || host.endsWith(".youtube.com")
    val isInstagram = host == "instagram.com" || host.endsWith(".instagram.com")
    val isFacebook = host == "facebook.com" || host.endsWith(".facebook.com")
    val isTikTok = host == "tiktok.com" || host.endsWith(".tiktok.com")
    val isMoj = host == "mojapp.in" || host.endsWith(".mojapp.in")
    val isJosh = host == "myjosh.in" || host.endsWith(".myjosh.in")

    val isPortraitUrl = when {
        isYouTube -> segments.firstOrNull() == "shorts"
        isInstagram -> segments.firstOrNull() == "reel"
        isFacebook -> segments.firstOrNull() == "reel"
        isTikTok -> "video" in segments
        isMoj -> segments.isNotEmpty()
        isJosh -> segments.firstOrNull() == "video"
        else -> false
    }
    return if (isPortraitUrl) DEFAULT_SHORT_ASPECT_RATIO else DEFAULT_VIDEO_ASPECT_RATIO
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
