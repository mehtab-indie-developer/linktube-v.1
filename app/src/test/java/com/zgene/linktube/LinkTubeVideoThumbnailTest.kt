package com.zgene.linktube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LinkTubeVideoThumbnailTest {
    @Test
    fun buildsThumbnailOnlyForValidatedYouTubeVideoLinks() {
        assertEquals(
            "https://i.ytimg.com/vi/aqz-KE-bpKQ/hqdefault.jpg",
            youtubeThumbnailUrl("https://youtu.be/aqz-KE-bpKQ")
        )
        assertEquals(
            "https://i.ytimg.com/vi/aqz-KE-bpKQ/hqdefault.jpg",
            youtubeThumbnailUrl("https://www.youtube.com/shorts/aqz-KE-bpKQ")
        )
    }

    @Test
    fun rejectsNonYouTubeVideoThumbnails() {
        assertNull(youtubeThumbnailUrl("https://vimeo.com/76979871"))
        assertNull(youtubeThumbnailUrl("https://www.instagram.com/reel/abc123/"))
        assertNull(youtubeThumbnailUrl("https://www.tiktok.com/@creator/video/12345"))
        assertNull(youtubeThumbnailUrl("https://example.com/shorts/aqz-KE-bpKQ"))
    }
}
