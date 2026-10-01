package com.medlock.ui.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * Unit test for DeviceViewModel state transitions.
 */
class DeviceViewModelTest {

    @Test
    fun testHostUpdate() {
        val viewModel = DeviceViewModel()
        assertEquals("192.168.4.1", viewModel.state.value.host)

        viewModel.host("10.0.0.5")
        assertEquals("10.0.0.5", viewModel.state.value.host)
    }

    @Test
    fun testEmptyMessageValidation() {
        val viewModel = DeviceViewModel()
        viewModel.send(message = "   ")
        assertEquals("Enter a message first.", viewModel.state.value.response)
        assertFalse(viewModel.state.value.busy)
    }
}
