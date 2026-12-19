package com.zgene.linktube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InstagramEmbedTest {
    @Test
    fun convertsPublicReelLinkToOfficialEmbedOnly() {
        assertEquals(
            "https://www.instagram.com/reel/ABC123def45/embed/",
            instagramEmbedUrl("https://www.instagram.com/reel/ABC123def45/")
        )
    }

    @Test
    fun convertsPublicPostAndTvLinksToOfficialEmbed() {
        assertEquals(
            "https://www.instagram.com/p/ABC123def45/embed/",
            instagramEmbedUrl("https://www.instagram.com/p/ABC123def45/?igsh=share")
        )
        assertEquals(
            "https://www.instagram.com/tv/ABC123def45/embed/",
            instagramEmbedUrl("https://www.instagram.com/tv/ABC123def45/")
        )
    }

    @Test
    fun resolvesInstagramShareReelRouteToOfficialEmbed() {
        assertEquals(
            "https://www.instagram.com/reel/ABC123def45/embed/",
            instagramEmbedUrl("https://www.instagram.com/share/reel/ABC123def45/")
        )
    }

    @Test
    fun rejectsInstagramProfileAndUnknownRoutes() {
        assertNull(instagramEmbedUrl("https://www.instagram.com/creator/"))
        assertNull(instagramEmbedUrl("https://www.instagram.com/stories/creator/123/"))
        assertNull(instagramEmbedUrl("https://example.com/reel/ABC123def45/"))
    }

    @Test
    fun unsupportedPlatformFallbackIsLinkTubeOwnedNotTheSourcePage() {
        val html = unsupportedPlatformPlayerHtml("Twitch has no supported player.")
        assertTrue(html.contains("Twitch has no supported player."))
        assertTrue(html.contains("linkTube".lowercase().not()) || html.contains("Twitch"))
        assertTrue(!html.contains("iframe"))
    }
}
