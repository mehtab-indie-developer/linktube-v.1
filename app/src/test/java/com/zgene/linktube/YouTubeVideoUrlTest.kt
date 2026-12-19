package com.zgene.linktube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class YouTubeVideoUrlTest {
    private val videoId = "aqz-KE-bpKQ"

    @Test
    fun parsesStandardWatchUrl() {
        assertEquals(videoId, youtubeVideoId("https://www.youtube.com/watch?v=$videoId"))
    }

    @Test
    fun parsesWatchUrlWithOtherQueryParameters() {
        assertEquals(
            videoId,
            youtubeVideoId("https://youtube.com/watch?feature=share&v=$videoId&t=12")
        )
    }

    @Test
    fun parsesShortShareDomain() {
        assertEquals(videoId, youtubeVideoId("https://youtu.be/$videoId"))
    }

    @Test
    fun parsesShortsUrl() {
        assertEquals(videoId, youtubeVideoId("https://www.youtube.com/shorts/$videoId?feature=share"))
    }

    @Test
    fun parsesEmbedAndLiveUrls() {
        assertEquals(videoId, youtubeVideoId("https://www.youtube.com/embed/$videoId"))
        assertEquals(videoId, youtubeVideoId("https://www.youtube.com/live/$videoId"))
    }

    @Test
    fun parsesMobileAndNoCookieYouTubeHosts() {
        assertEquals(videoId, youtubeVideoId("https://m.youtube.com/watch?v=$videoId"))
        assertEquals(videoId, youtubeVideoId("https://www.youtube-nocookie.com/embed/$videoId"))
    }

    @Test
    fun rejectsNonYouTubeHostsWithYouTubeLikePaths() {
        assertNull(youtubeVideoId("https://example.com/shorts/$videoId"))
        assertNull(youtubeVideoId("https://youtube.com.evil.example/watch?v=$videoId"))
        assertNull(youtubeVideoId("https://evil.youtube.com.example/embed/$videoId"))
    }

    @Test
    fun rejectsInvalidSchemesAndMalformedIds() {
        assertNull(youtubeVideoId("javascript://youtube.com/watch?v=$videoId"))
        assertNull(youtubeVideoId("https://www.youtube.com/watch?v=not-a-video!"))
        assertNull(youtubeVideoId("not a url"))
        assertNull(youtubeVideoId(null))
        assertNull(youtubeVideoId(""))
    }

    @Test
    fun parsesThePublicShortsUsedInTheHomeFeed() {
        assertEquals("grz0q-EiuyA", youtubeVideoId("https://www.youtube.com/shorts/grz0q-EiuyA"))
        assertEquals("Lk_oI04WKpg", youtubeVideoId("https://www.youtube.com/shorts/Lk_oI04WKpg"))
    }

    @Test
    fun doesNotTreatVimeoLinksAsYouTube() {
        assertNull(youtubeVideoId("https://vimeo.com/76979871"))
    }

    @Test
    fun buildsThumbnailFromValidatedVideoId() {
        assertEquals(
            "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
            youtubeThumbnailUrl("https://youtu.be/$videoId")
        )
        assertNull(youtubeThumbnailUrl("https://example.com/shorts/$videoId"))
    }
    @Test
    fun parsesTheExactBigBuckBunnyShareLinkUsedInTheWatchPage() {
        assertEquals("YE7VzlLtp-4", youtubeVideoId("https://youtu.be/YE7VzlLtp-4"))
    }

}


class MediaLinkMimeTypeTest {
    @Test
    fun mediaMimeTypeRecognizesHlsStreams() {
        assertEquals("application/x-mpegURL", mediaMimeType("https://cdn.example.com/live/master.m3u8?token=abc"))
    }

    @Test
    fun mediaMimeTypeRecognizesDashStreams() {
        assertEquals("application/dash+xml", mediaMimeType("https://cdn.example.com/live/manifest.mpd"))
    }

    @Test
    fun mediaMimeTypeRecognizesVideoAndAudioFiles() {
        assertEquals("video/mp4", mediaMimeType("https://cdn.example.com/clip.mp4?download=1"))
        assertEquals("video/webm", mediaMimeType("https://cdn.example.com/clip.webm"))
        assertEquals("audio/mpeg", mediaMimeType("https://cdn.example.com/music.mp3"))
        assertEquals("audio/ogg", mediaMimeType("https://cdn.example.com/music.opus"))
    }

    @Test
    fun mediaMimeTypeUsesExplicitMimeForSignedUrlsWithoutExtensions() {
        assertEquals(
            "video/mp4",
            mediaMimeType("https://cdn.example.com/file?id=42&mime_type=video%2Fmp4")
        )
    }

    @Test
    fun mediaMimeTypeRejectsWebPagesAndInvalidSchemes() {
        assertNull(mediaMimeType("https://example.com/watch?v=123"))
        assertNull(mediaMimeType("file:///sdcard/video.mp4"))
        assertNull(mediaMimeType("not a url"))
    }
}
