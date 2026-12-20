package com.zgene.linktube

import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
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
    fun upwardSwipeMovesToNextShort() {
        assertEquals(1, shortsVerticalSwipeDirection(deltaX = 8f, deltaY = -80f, touchSlop = 24f))
    }

    @Test
    fun downwardSwipeMovesToPreviousShort() {
        assertEquals(-1, shortsVerticalSwipeDirection(deltaX = 8f, deltaY = 80f, touchSlop = 24f))
    }

    @Test
    fun horizontalMovementAndSmallTapsDoNotNavigate() {
        assertNull(shortsVerticalSwipeDirection(deltaX = 90f, deltaY = 20f, touchSlop = 24f))
        assertNull(shortsVerticalSwipeDirection(deltaX = 5f, deltaY = 12f, touchSlop = 24f))
    }

    @Test
    fun numericViewCountsRemainVisibleAndTestDescriptionsAreNotShownAsViews() {
        assertEquals("12.5K views", shortsViewsLabel("12.5K views"))
        assertEquals("92K views", shortsViewsLabel("92K"))
        assertEquals("Views —", shortsViewsLabel("Public external test link • YouTube embed"))
    }
}
