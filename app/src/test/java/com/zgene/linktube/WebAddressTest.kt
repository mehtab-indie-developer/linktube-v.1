package com.zgene.linktube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WebAddressTest {
    @Test
    fun addsHttpsToBareHost() {
        assertEquals("https://example.com", normalizeWebAddress("example.com"))
    }

    @Test
    fun preservesHttpAndPath() {
        assertEquals(
            "http://example.com/watch?v=123",
            normalizeWebAddress("http://example.com/watch?v=123")
        )
    }

    @Test
    fun acceptsUppercaseScheme() {
        assertEquals(
            "HTTPS://example.com",
            normalizeWebAddress("HTTPS://example.com")
        )
    }

    @Test
    fun rejectsEmptyOrWhitespaceInput() {
        assertNull(normalizeWebAddress(""))
        assertNull(normalizeWebAddress("   "))
        assertNull(normalizeWebAddress("example .com"))
    }

    @Test
    fun rejectsUnsupportedOrMalformedAddresses() {
        assertNull(normalizeWebAddress("ftp://example.com"))
        assertNull(normalizeWebAddress("javascript:alert(1)"))
        assertNull(normalizeWebAddress("https:///missing-host"))
    }

    @Test
    fun rejectsEmbeddedCredentials() {
        assertNull(normalizeWebAddress("https://user:password@example.com"))
    }
}
