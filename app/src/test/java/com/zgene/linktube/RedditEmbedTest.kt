package com.zgene.linktube

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RedditEmbedTest {
    @Test
    fun redditPostEmbedUsesOfficialWidgetAndOriginalPostLink() {
        val url = "https://www.reddit.com/r/nextfuckinglevel/comments/mnouq4/learning_to_sing/"
        val html = redditPostEmbedHtml(url)
        assertTrue(html.contains("class=\"reddit-embed-bq\""))
        assertTrue(html.contains("https://embed.reddit.com/widgets.js"))
        assertTrue(html.contains("data-embed-theme=\"dark\""))
        assertTrue(html.contains("href=\"$url\""))
        assertFalse(html.contains("<iframe"))
        assertFalse(html.contains("src=\"https://www.reddit.com/"))
    }

    @Test
    fun redditPostEmbedEscapesAmpersandsInUrl() {
        val html = redditPostEmbedHtml("https://www.reddit.com/r/test/comments/abc/title/?a=1&b=2")
        assertTrue(html.contains("&amp;b=2"))
    }

    @Test
    fun invalidRedditLinkShowsMessageInsteadOfFullRedditPage() {
        val html = redditEmbedMessageHtml("Paste a direct public Reddit post link.")
        assertTrue(html.contains("Paste a direct public Reddit post link."))
        assertFalse(html.contains("reddit.com/"))
    }
}
