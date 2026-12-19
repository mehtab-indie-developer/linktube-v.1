package com.zgene.linktube

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShortsPlaybackTest {
    @Test
    fun noShortPagePlaysWhileFingerIsDraggingOrPagerIsSettling() {
        assertFalse(isShortPagePlaybackActive(page = 2, settledPage = 1, isScrollInProgress = true))
        assertFalse(isShortPagePlaybackActive(page = 1, settledPage = 1, isScrollInProgress = true))
    }

    @Test
    fun onlyTheSettledPageIsEligibleForPlayback() {
        assertTrue(isShortPagePlaybackActive(page = 2, settledPage = 2, isScrollInProgress = false))
        assertFalse(isShortPagePlaybackActive(page = 1, settledPage = 2, isScrollInProgress = false))
    }

    @Test
    fun settledPageBecomesActiveAfterSwipeFinishes() {
        assertFalse(isShortPagePlaybackActive(page = 3, settledPage = 3, isScrollInProgress = true))
        assertTrue(isShortPagePlaybackActive(page = 3, settledPage = 3, isScrollInProgress = false))
    }

    @Test
    fun previousPageDoesNotRemainActiveAfterSwipeSettles() {
        assertFalse(isShortPagePlaybackActive(page = 2, settledPage = 3, isScrollInProgress = false))
    }
}
