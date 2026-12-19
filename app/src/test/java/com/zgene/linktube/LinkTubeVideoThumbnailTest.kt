package com.zgene.linktube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LinkTubeVideoThumbnailTest {
    @Test
    fun usesOfficialVimeoOEmbedForPublicVideoPreview() {
        assertTrue(
            thumbnailMetadataEndpoint("https://vimeo.com/76979871")
                ?.startsWith("https://vimeo.com/api/oembed.json?url=") == true
        )
    }

    @Test
    fun usesOfficialTikTokOEmbedForPublicVideoPreview() {
        assertTrue(
            thumbnailMetadataEndpoint("https://www.tiktok.com/@creator/video/1234567890123456789")
                ?.startsWith("https://www.tiktok.com/oembed?url=") == true
        )
    }

    @Test
    fun resolvesRedditPublicPostThroughItsJsonPreviewMetadata() {
        assertEquals(
            "https://www.reddit.com/r/example/comments/abc123/post_title.json?raw_json=1",
            thumbnailMetadataEndpoint("https://www.reddit.com/r/example/comments/abc123/post_title/")
        )
    }

    @Test
    fun usesMetadataAggregatorOnlyForSupportedSocialPostHosts() {
        assertTrue(
            thumbnailMetadataEndpoint("https://www.instagram.com/reel/Example123/")
                ?.startsWith("https://noembed.com/embed?url=") == true
        )
        assertTrue(
            thumbnailMetadataEndpoint("https://www.facebook.com/page/videos/12345/")
                ?.startsWith("https://noembed.com/embed?url=") == true
        )
        assertTrue(
            thumbnailMetadataEndpoint("https://x.com/example/status/12345")
                ?.startsWith("https://noembed.com/embed?url=") == true
        )
    }

    @Test
    fun doesNotRequestUnknownOrMalformedLinkMetadata() {
        assertNull(thumbnailMetadataEndpoint("https://example.com/video/1"))
        assertNull(thumbnailMetadataEndpoint("javascript://youtube.com/watch?v=aqz-KE-bpKQ"))
        assertNull(thumbnailMetadataEndpoint("not a url"))
    }

    @Test
    fun upgradesProviderHttpThumbnailUrlsToHttpsAndRejectsUnsafeSchemes() {
        assertEquals(
            "https://cdn.example.com/thumb.jpg",
            normalizeLinkTubeThumbnailUrl("http://cdn.example.com/thumb.jpg")
        )
        assertEquals(
            "https://cdn.example.com/thumb.jpg?token=a&b=c",
            normalizeLinkTubeThumbnailUrl("https://cdn.example.com/thumb.jpg?token=a&amp;b=c")
        )
        assertNull(normalizeLinkTubeThumbnailUrl("javascript:alert(1)"))
        assertNull(normalizeLinkTubeThumbnailUrl("data:image/png;base64,AAAA"))
    }
}
