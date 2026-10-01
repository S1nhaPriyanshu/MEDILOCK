package com.medlock.network

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit test for HttpDeviceApi URL sanitization and formatting.
 */
class HttpDeviceApiTest {

    private val api = HttpDeviceApi()

    @Test
    fun testBaseUrlSanitization() {
        assertEquals("http://192.168.1.100", api.base("192.168.1.100"))
        assertEquals("http://192.168.1.100", api.base("http://192.168.1.100"))
        assertEquals("http://192.168.1.100", api.base("https://192.168.1.100/"))
        assertEquals("http://192.168.1.100:8080", api.base(" 192.168.1.100:8080/ "))
    }
}
