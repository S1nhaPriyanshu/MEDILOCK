package com.medlock.model

/**
 * Result of an action sent to the Smart Pill Box device (e.g. display message or sync reminder).
 *
 * @param success True if the device accepted the request
 * @param message Response or confirmation text from the hardware
 */
data class ApiResult(
    val success: Boolean,
    val message: String
)
