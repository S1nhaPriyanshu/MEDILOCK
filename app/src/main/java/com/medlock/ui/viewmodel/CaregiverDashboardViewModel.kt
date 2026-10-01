package com.medlock.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medlock.domain.model.AdherenceLog
import com.medlock.domain.repository.MedicationRepository
import com.medlock.util.WhileUiSubscribed
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * UI State for the Caregiver Dashboard Screen.
 */
data class CaregiverUiState(
    val patientName: String = "Grandpa John",
    val isHardwareConnected: Boolean = true,
    val recentLogs: List<AdherenceLog> = emptyList(),
    val isTriggeringReminder: Boolean = false,
    val userMessage: String? = null
)

/**
 * ViewModel for the Caregiver Dashboard enabling remote monitoring and hardware commands.
 * Modeled after Google's official Android Architecture Samples.
 */
class CaregiverDashboardViewModel(
    private val repository: MedicationRepository
) : ViewModel() {

    private val _isTriggering = MutableStateFlow(false)
    private val _userMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CaregiverUiState> = combine(
        repository.observeAdherenceLogs(),
        _isTriggering,
        _userMessage
    ) { logs, isTriggering, message ->
        CaregiverUiState(
            patientName = "Grandpa John",
            isHardwareConnected = true,
            recentLogs = logs.take(10),
            isTriggeringReminder = isTriggering,
            userMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = WhileUiSubscribed,
        initialValue = CaregiverUiState()
    )

    fun triggerRemoteReminder(compartment: Int = 1, medicineName: String = "Lisinopril", dosage: String = "10mg") {
        viewModelScope.launch {
            _isTriggering.value = true
            try {
                repository.triggerHardwareAlert(compartment, medicineName, dosage)
                _userMessage.value = "Remote reminder sent to pill box!"
            } catch (e: Exception) {
                _userMessage.value = "Could not reach pill box: ${e.message}"
            } finally {
                _isTriggering.value = false
            }
        }
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }
}
