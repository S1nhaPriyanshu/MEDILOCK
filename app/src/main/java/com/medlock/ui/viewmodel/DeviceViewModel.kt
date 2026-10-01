package com.medlock.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medlock.network.HttpDeviceApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing device connectivity, IP configuration, and message sending.
 */
class DeviceViewModel(
    private val api: HttpDeviceApi = HttpDeviceApi()
) : ViewModel() {

    private var reminderRepo: com.medlock.data.ReminderRepository? = null
    private val _state = MutableStateFlow(DeviceUiState())
    val state: StateFlow<DeviceUiState> = _state.asStateFlow()

    /**
     * Initializes repository reference and loads persisted host IP.
     */
    fun setReminderRepo(repo: com.medlock.data.ReminderRepository) {
        this.reminderRepo = repo
        val savedHost = repo.getDeviceHost()
        val hostToUse = if (savedHost.isNotBlank()) savedHost else "192.168.4.1"
        _state.update { it.copy(host = hostToUse) }
        // Auto-connect to device on app launch
        connect()
    }

    /**
     * Updates the target device IP address and persists it.
     */
    fun host(newHost: String) {
        _state.update { it.copy(host = newHost) }
        reminderRepo?.setDeviceHost(newHost)
    }

    var onConnectionStateChanged: ((Boolean, String?) -> Unit)? = null

    /**
     * Tests and establishes a connection with the hardware device.
     */
    fun connect(scope: CoroutineScope = viewModelScope) {
        val wasConnected = _state.value.connected
        runCommand(scope) {
            val status = api.status(_state.value.host)
            val compartments = api.compartments(_state.value.host)
            _state.update {
                it.copy(
                    connected = status.connected,
                    status = if (status.connected) "Connected to ${status.device}" else "Disconnected",
                    response = status.message,
                    compartments = compartments,
                    busy = false
                )
            }
            if (status.connected) {
                // Auto sync time to hardware DS3231 RTC
                syncTimeToDevice(scope)
                if (!wasConnected) {
                    onConnectionStateChanged?.invoke(true, status.device)
                }
            } else if (wasConnected) {
                onConnectionStateChanged?.invoke(false, null)
            }
        }
    }

    /**
     * Synchronizes the current phone time to the hardware DS3231 Real-Time Clock.
     */
    fun syncTimeToDevice(scope: CoroutineScope = viewModelScope) {
        scope.launch {
            try {
                val epoch = System.currentTimeMillis() / 1000
                val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
                val formattedTime = sdf.format(java.util.Date(epoch * 1000))
                api.syncTime(_state.value.host, epoch)
                _state.update {
                    it.copy(
                        lastSyncTime = formattedTime,
                        response = "RTC Time Synced: $formattedTime"
                    )
                }
            } catch (e: Exception) {
                // Silently ignore or retain current response
            }
        }
    }

    /**
     * Stops all active alarms across the hardware and phone.
     */
    fun stopAllAlerts(scope: CoroutineScope = viewModelScope) {
        runCommand(scope) {
            api.stopAllAlerts(_state.value.host)
            _state.update { state ->
                val cleared = state.compartments.map { it.copy(isAlertActive = false) }
                state.copy(
                    response = "All Alerts Stopped",
                    compartments = cleared,
                    busy = false
                )
            }
        }
    }

    /**
     * Sends a text message to be displayed on the device LCD / OLED screen.
     */
    fun send(scope: CoroutineScope = viewModelScope, message: String) {
        if (message.isBlank()) {
            _state.update { it.copy(response = "Enter a message first.") }
            return
        }

        runCommand(scope) {
            val result = api.display(_state.value.host, message)
            _state.update {
                it.copy(
                    response = result.message,
                    busy = false
                )
            }
        }
    }

    /**
     * Physically triggers the LED and buzzer alert on the hardware for a specific box.
     */
    fun locateCompartment(scope: CoroutineScope = viewModelScope, compartment: Int, medicine: String) {
        runCommand(scope) {
            val result = api.locateCompartment(_state.value.host, compartment, medicine)
            _state.update { state ->
                val updatedCompartments = state.compartments.map {
                    if (it.id == compartment) it.copy(isAlertActive = true, medicine = medicine) else it
                }
                state.copy(
                    response = "Box $compartment Alert Active: ${result.message}",
                    compartments = updatedCompartments,
                    busy = false
                )
            }
        }
    }

    /**
     * Stops the physical alert on the hardware for a specific box.
     */
    fun stopCompartment(scope: CoroutineScope = viewModelScope, compartment: Int) {
        runCommand(scope) {
            val result = api.stopCompartment(_state.value.host, compartment)
            _state.update { state ->
                val updatedCompartments = state.compartments.map {
                    if (it.id == compartment) it.copy(isAlertActive = false) else it
                }
                state.copy(
                    response = "Box $compartment Alert Stopped: ${result.message}",
                    compartments = updatedCompartments,
                    busy = false
                )
            }
        }
    }

    /**
     * Syncs scheduled reminders to the 4 compartments in state so the UI shows where pills are located.
     */
    fun syncCompartmentsWithReminders(reminders: List<com.medlock.model.MedicineReminder>) {
        _state.update { state ->
            val updated = (1..4).map { boxId ->
                val matching = reminders.firstOrNull { it.compartment == boxId }
                com.medlock.model.CompartmentInfo(
                    id = boxId,
                    medicine = matching?.medicine,
                    hasPill = matching != null,
                    isAlertActive = state.compartments.firstOrNull { it.id == boxId }?.isAlertActive ?: false
                )
            }
            state.copy(compartments = updated)
        }
    }

    private fun runCommand(scope: CoroutineScope, block: suspend () -> Unit) {
        _state.update { it.copy(busy = true) }
        scope.launch {
            try {
                block()
            } catch (e: Exception) {
                val wasConnected = _state.value.connected
                _state.update {
                    it.copy(
                        connected = false,
                        status = "Disconnected",
                        response = "Could not reach device: check IP and Wi‑Fi",
                        busy = false
                    )
                }
                if (wasConnected) {
                    onConnectionStateChanged?.invoke(false, null)
                }
            }
        }
    }
}
