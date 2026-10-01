package com.medlock.model

/**
 * Status response from the local Smart Pill Box / Laptop prototype hardware.
 *
 * @param connected True if the device responded successfully
 * @param device Name or model of the connected hardware
 * @param message Diagnostic or operational message
 */
data class DeviceStatus(
    val connected: Boolean,
    val device: String = "Laptop Prototype",
    val message: String
)
