package com.zgene.linktube

import java.net.URI
import java.util.Locale

/**
 * Public sample media used to verify real audio/video playback in LinkTube.
 * The horizontal clip tests normal video and the portrait clip tests Reels/Shorts sizing.
 */
internal object PlaybackDemo {
    const val SAMPLE_VIDEO_TITLE = "Big Buck Bunny — video playback test"
    const val SAMPLE_VIDEO_URL =
        "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"

    const val SAMPLE_REEL_TITLE = "Vertical MP4 — Reel playback test"
    const val SAMPLE_REEL_URL =
        "https://samplefiles-cdn.com/video/mp4/sample-720x1280-10s.mp4"

    const val EXTRA_MEDIA_URL = "com.zgene.linktube.extra.MEDIA_URL"
    const val EXTRA_TITLE = "com.zgene.linktube.extra.TITLE"

    fun isHttpMediaUrl(value: String): Boolean {
        val raw = value.trim()
        if (raw.isEmpty() || raw.any(Char::isWhitespace)) return false

        val uri = runCatching { URI(raw) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return false

        return scheme in setOf("http", "https") &&
            !uri.host.isNullOrBlank() &&
            uri.rawUserInfo == null
    }
}
