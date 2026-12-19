package com.zgene.linktube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlatformPlaybackTest {
    @Test
    fun landscapeVideoIsListedAsVideo() {
        assertEquals("Video", linkTubeContentTypeForDimensions(1920, 1080))
    }

    @Test
    fun portraitAndSquareVideosAreListedAsShorts() {
        assertEquals("Shorts", linkTubeContentTypeForDimensions(1080, 1920))
        assertEquals("Shorts", linkTubeContentTypeForDimensions(1080, 1080))
    }

    @Test
    fun invalidDimensionsDoNotGuessAContentType() {
        assertNull(linkTubeContentTypeForDimensions(0, 1080))
        assertNull(linkTubeContentTypeForDimensions(1920, 0))
    }

    @Test
    fun mojAndJoshSharePagesUsePortraitBrowserViewports() {
        val portraitRatio = 9f / 16f
        assertEquals(
            portraitRatio,
            linkTubePlayerAspectRatio("https://mojapp.in/@moj/video/3629256923"),
            0.0001f
        )
        assertEquals(
            portraitRatio,
            linkTubePlayerAspectRatio("https://share.myjosh.in/video/78a5b33c-b4e7-446a-8c37-49a7c42c9bed"),
            0.0001f
        )
    }

    @Test
    fun otherProvidersKeepDefaultPlayerViewport() {
        val landscapeRatio = 16f / 9f
        assertEquals(
            landscapeRatio,
            linkTubePlayerAspectRatio("https://vimeo.com/76979871"),
            0.0001f
        )
        assertEquals(
            landscapeRatio,
            linkTubePlayerAspectRatio("https://youtu.be/YE7VzlLtp-4"),
            0.0001f
        )
    }
}
