package com.zgene.linktube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VideoOrientationTest {
    @Test
    fun landscapeVideoIsListedAsVideo() {
        assertEquals("Video", linkTubeContentTypeForDimensions(1920, 1080))
    }

    @Test
    fun portraitVideoIsListedAsShorts() {
        assertEquals("Shorts", linkTubeContentTypeForDimensions(1080, 1920))
    }

    @Test
    fun squareVideoIsListedAsShorts() {
        assertEquals("Shorts", linkTubeContentTypeForDimensions(1080, 1080))
    }

    @Test
    fun invalidDimensionsAreNotClassified() {
        assertNull(linkTubeContentTypeForDimensions(0, 1080))
        assertNull(linkTubeContentTypeForDimensions(1920, 0))
        assertNull(linkTubeContentTypeForDimensions(-1, 1080))
    }
}
