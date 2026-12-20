package com.zgene.linktube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LinkTubeMediaExtractionEngineTest {
    private val engine = LinkTubeMediaExtractionEngine.default

    @Test
    fun youtubeWatchAndShortLinksUseOfficialRoute() {
        assertTrue(engine.route("https://www.youtube.com/watch?v=abc123") is LinkTubeExtractionPlan.OfficialPlatformDownload)
        assertTrue(engine.route("https://youtu.be/abc123") is LinkTubeExtractionPlan.OfficialPlatformDownload)
    }

    @Test
    fun youtubeMusicAndNoCookieHostsAreRecognized() {
        assertTrue(engine.route("https://music.youtube.com/watch?v=abc123") is LinkTubeExtractionPlan.OfficialPlatformDownload)
        assertTrue(engine.route("https://www.youtube-nocookie.com/embed/abc123") is LinkTubeExtractionPlan.OfficialPlatformDownload)
    }

    @Test
    fun googleVideoTransportIsNotAnOrdinaryFile() {
        assertTrue(engine.route("https://rr1---sn.googlevideo.com/videoplayback?id=sample") is LinkTubeExtractionPlan.ProtectedTransport)
    }

    @Test
    fun adaptiveFormatsAreClassifiedSeparately() {
        assertEquals("HLS", (engine.route("https://cdn.example.com/movie.m3u8?token=x") as LinkTubeExtractionPlan.AdaptiveStream).format)
        assertEquals("DASH", (engine.route("https://cdn.example.com/manifest.mpd") as LinkTubeExtractionPlan.AdaptiveStream).format)
    }

    @Test
    fun directMediaFileIsRecognizedWithQueryParameters() {
        val route = engine.route("https://cdn.example.com/video.mp4?download=1")
        assertTrue(route is LinkTubeExtractionPlan.DirectMediaFile)
        assertEquals("mp4", (route as LinkTubeExtractionPlan.DirectMediaFile).extension)
    }

    @Test
    fun ordinaryWebpageUsesBrowserRoute() {
        assertTrue(engine.route("https://example.com/watch/123") is LinkTubeExtractionPlan.WebPage)
    }

    @Test
    fun unsafeOrMalformedLinksAreRejected() {
        assertTrue(engine.route("javascript:alert(1)") is LinkTubeExtractionPlan.Invalid)
        assertTrue(engine.route("https://user:pass@example.com/file.mp4") is LinkTubeExtractionPlan.Invalid)
        assertTrue(engine.route("not a url") is LinkTubeExtractionPlan.Invalid)
    }

    @Test
    fun normalizationAddsHttpsAndPreservesQuery() {
        val route = engine.route("cdn.example.com/video.mp4?token=123")
        assertTrue(route is LinkTubeExtractionPlan.DirectMediaFile)
        assertEquals("https://cdn.example.com/video.mp4?token=123", route.normalizedUrl)
    }
}
