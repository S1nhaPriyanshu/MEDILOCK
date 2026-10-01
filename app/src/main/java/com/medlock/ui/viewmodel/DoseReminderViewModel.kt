package com.medlock.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medlock.domain.model.DoseSchedule
import com.medlock.domain.repository.MedicationRepository
import com.medlock.domain.usecase.AcknowledgeDoseUseCase
import com.medlock.util.WhileUiSubscribed
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * UI State for the Dose Reminder Screen.
 */
data class DoseReminderUiState(
    val currentDose: DoseSchedule? = null,
    val isAcknowledged: Boolean = false,
    val isSnoozed: Boolean = false,
    val userMessage: String? = null
)

/**
 * ViewModel for managing active dose reminders and acknowledgments.
 * Modeled after Google's official Android Architecture Samples.
 */
class DoseReminderViewModel(
    private val repository: MedicationRepository,
    private val acknowledgeDoseUseCase: AcknowledgeDoseUseCase
) : ViewModel() {

    private val _isAcknowledged = MutableStateFlow(false)
    private val _isSnoozed = MutableStateFlow(false)
    private val _userMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DoseReminderUiState> = combine(
        repository.observeAllMedicines().map { medicines ->
            medicines.map { med ->
                DoseSchedule(
                    scheduleId = "sched_${med.id}",
                    medicineId = med.id,
                    medicineName = med.medicineName,
                    dosage = med.dosage,
                    compartment = med.compartmentNumber,
                    triggerTimeHour = 8,
                    triggerTimeMinute = 0
                )
            }
        },
        _isAcknowledged,
        _isSnoozed,
        _userMessage
    ) { doses, acknowledged, snoozed, message ->
        DoseReminderUiState(
            currentDose = doses.firstOrNull(),
            isAcknowledged = acknowledged,
            isSnoozed = snoozed,
            userMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = WhileUiSubscribed,
        initialValue = DoseReminderUiState()
    )

    fun acknowledgeDose(dose: DoseSchedule) {
        viewModelScope.launch {
            try {
                acknowledgeDoseUseCase.execute(
                    medicineName = dose.medicineName,
                    dosage = dose.dosage,
                    compartment = dose.compartment,
                    scheduledTime = System.currentTimeMillis()
                )
                _isAcknowledged.value = true
                _userMessage.value = "Dose recorded successfully!"
            } catch (e: Exception) {
                _userMessage.value = "Failed to record dose: ${e.message}"
            }
        }
    }

    fun snoozeReminder() {
        _isSnoozed.value = true
        _userMessage.value = "Reminder snoozed for 10 minutes."
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }
}
