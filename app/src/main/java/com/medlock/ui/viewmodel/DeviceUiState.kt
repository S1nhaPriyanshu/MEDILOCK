package com.medlock.ui.viewmodel

import com.medlock.model.CompartmentInfo

/**
 * Immutable UI State for the Smart Pill Box hardware control dashboard.
 *
 * @param host IP address of the device / prototype (default: "192.168.1.100")
 * @param connected True if actively connected and communicating with hardware
 * @param status Connection status description ("Waiting…", "Connected to ...", "Disconnected")
 * @param response Last response or message returned by the hardware
 * @param busy True while an asynchronous network call is in flight
 * @param compartments Live detection and alert status for compartments 1 through 4
 */
data class DeviceUiState(
    val host: String = "192.168.4.1",
    val connected: Boolean = false,
    val status: String = "Disconnected",
    val response: String = "Waiting…",
    val busy: Boolean = false,
    val lastSyncTime: String? = null,
    val compartments: List<CompartmentInfo> = (1..4).map { CompartmentInfo(id = it) }
)
