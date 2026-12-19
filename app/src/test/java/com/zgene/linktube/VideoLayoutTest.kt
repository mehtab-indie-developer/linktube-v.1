package com.zgene.linktube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VideoLayoutTest {
    @Test
    fun identifiesPortraitLinksByTheirVideoRoute() {
        assertEquals(DEFAULT_SHORT_ASPECT_RATIO, videoAspectRatioHint("https://www.youtube.com/shorts/abc123"), 0.001f)
        assertEquals(DEFAULT_SHORT_ASPECT_RATIO, videoAspectRatioHint("https://www.instagram.com/reel/abc123/"), 0.001f)
        assertEquals(DEFAULT_SHORT_ASPECT_RATIO, videoAspectRatioHint("https://www.facebook.com/reel/12345/"), 0.001f)
        assertEquals(DEFAULT_SHORT_ASPECT_RATIO, videoAspectRatioHint("https://www.tiktok.com/@creator/video/12345"), 0.001f)
        assertEquals(DEFAULT_SHORT_ASPECT_RATIO, videoAspectRatioHint("https://mojapp.in/@creator/video/12345"), 0.001f)
        assertEquals(DEFAULT_SHORT_ASPECT_RATIO, videoAspectRatioHint("https://share.myjosh.in/video/12345"), 0.001f)
    }

    @Test
    fun keepsRegularAndUnknownVideoLinksLandscapeByDefault() {
        assertEquals(DEFAULT_VIDEO_ASPECT_RATIO, videoAspectRatioHint("https://youtu.be/YE7VzlLtp-4"), 0.001f)
        assertEquals(DEFAULT_VIDEO_ASPECT_RATIO, videoAspectRatioHint("https://www.facebook.com/creator/videos/12345"), 0.001f)
        assertEquals(DEFAULT_VIDEO_ASPECT_RATIO, videoAspectRatioHint("https://vimeo.com/76979871"), 0.001f)
        assertEquals(DEFAULT_VIDEO_ASPECT_RATIO, videoAspectRatioHint("https://www.reddit.com/r/example/comments/abc/post/"), 0.001f)
        assertEquals(DEFAULT_VIDEO_ASPECT_RATIO, videoAspectRatioHint("https://www.twitch.tv/videos/12345"), 0.001f)
        assertEquals(DEFAULT_VIDEO_ASPECT_RATIO, videoAspectRatioHint("not a url"), 0.001f)
        assertEquals(DEFAULT_VIDEO_ASPECT_RATIO, videoAspectRatioHint(null), 0.001f)
    }

    @Test
    fun squareAndPortraitDimensionsBelongInShorts() {
        assertTrue(isNonLandscapeAspectRatio(1f))
        assertTrue(isNonLandscapeAspectRatio(9f / 16f))
        assertFalse(isNonLandscapeAspectRatio(16f / 9f))
    }

    @Test
    fun readsRealDimensionsAndAppliesRotationAndPixelRatio() {
        assertEquals(16f / 9f, aspectRatioFromVideoDimensions(1920, 1080)!!, 0.001f)
        assertEquals(1f, aspectRatioFromVideoDimensions(1080, 1080)!!, 0.001f)
        assertEquals(9f / 16f, aspectRatioFromVideoDimensions(1080, 1920)!!, 0.001f)
        assertEquals(9f / 16f, aspectRatioFromVideoDimensions(1920, 1080, rotationDegrees = 90)!!, 0.001f)
        assertNull(aspectRatioFromVideoDimensions(0, 1080))
    }
}
