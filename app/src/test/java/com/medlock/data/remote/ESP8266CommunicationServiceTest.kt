package com.medlock.data.remote

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ESP8266CommunicationServiceTest {

    private lateinit var service: ESP8266CommunicationService

    @Before
    fun setUp() {
        service = ESP8266CommunicationService()
    }

    @Test
    fun `pairDevice succeeds with valid token`() = runBlocking {
        val paired = service.pairDevice("MEDLOCK_BOX_AP", "ALPHA2026")
        assertTrue("Pairing with valid >= 6 token should succeed", paired)
    }

    @Test
    fun `pairDevice fails with short token`() = runBlocking {
        val paired = service.pairDevice("MEDLOCK_BOX_AP", "123")
        assertFalse("Pairing with token < 6 chars should fail", paired)
    }

    @Test
    fun `sendCompartmentTrigger executes successfully`() = runBlocking {
        val result = service.sendCompartmentTrigger(1, "Lisinopril", "10mg")
        assertTrue(result)
    }

    @Test
    fun `stopCompartmentAlert executes successfully`() = runBlocking {
        val result = service.stopCompartmentAlert(1)
        assertTrue(result)
    }

    @Test
    fun `syncRtcTime executes with epoch timestamp`() = runBlocking {
        val result = service.syncRtcTime(1700000000L)
        assertTrue(result)
    }
}
