package com.zgene.linktube

import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShortsPlaybackTest {
    @Test
    fun currentPageCanPlayWhilePagerIsMoving() {
        assertTrue(isShortPagePlaybackActive(page = 1, currentPage = 1))
    }

    @Test
    fun onlyTheCurrentPageIsEligibleForPlayback() {
        assertTrue(isShortPagePlaybackActive(page = 2, currentPage = 2))
        assertFalse(isShortPagePlaybackActive(page = 1, currentPage = 2))
    }

    @Test
    fun changingCurrentPageActivatesNewShortAndDeactivatesPrevious() {
        assertTrue(isShortPagePlaybackActive(page = 3, currentPage = 3))
        assertFalse(isShortPagePlaybackActive(page = 2, currentPage = 3))
    }

    @Test
    fun numericViewCountsRemainVisibleAndTestDescriptionsAreNotShownAsViews() {
        assertEquals("12.5K views", shortsViewsLabel("12.5K views"))
        assertEquals("92K views", shortsViewsLabel("92K"))
        assertEquals("Views —", shortsViewsLabel("Public external test link • YouTube embed"))
    }
}
