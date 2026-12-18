package com.zgene.linktube

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackDemoTest {
    @Test
    fun horizontalSampleUsesSupportedHttpUrl() {
        assertTrue(PlaybackDemo.isHttpMediaUrl(PlaybackDemo.SAMPLE_VIDEO_URL))
    }

    @Test
    fun verticalReelSampleUsesSupportedHttpUrl() {
        assertTrue(PlaybackDemo.isHttpMediaUrl(PlaybackDemo.SAMPLE_REEL_URL))
    }

    @Test
    fun rejectsBlankMalformedAndNonHttpMediaUrls() {
        assertFalse(PlaybackDemo.isHttpMediaUrl(""))
        assertFalse(PlaybackDemo.isHttpMediaUrl("not-a-url"))
        assertFalse(PlaybackDemo.isHttpMediaUrl("file:///sdcard/video.mp4"))
        assertFalse(PlaybackDemo.isHttpMediaUrl("javascript:alert(1)"))
    }

    @Test
    fun rejectsUrlsContainingUserInfo() {
        assertFalse(PlaybackDemo.isHttpMediaUrl("https://user:password@example.com/video.mp4"))
    }
}
