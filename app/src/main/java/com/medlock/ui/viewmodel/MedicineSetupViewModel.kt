package com.medlock.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medlock.domain.usecase.ScheduleMedicineUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI State for the Medicine Setup Screen.
 */
data class MedicineSetupUiState(
    val medicineName: String = "",
    val dosage: String = "",
    val selectedCompartment: Int = 1,
    val selectedTime: String = "08:00",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSavedSuccess: Boolean = false
)

/**
 * ViewModel for setting up new medications and assigning them to pill box compartments.
 * Modeled after Google's official Android Architecture Samples.
 */
class MedicineSetupViewModel(
    private val scheduleMedicineUseCase: ScheduleMedicineUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MedicineSetupUiState())
    val uiState: StateFlow<MedicineSetupUiState> = _uiState.asStateFlow()

    fun onNameChanged(newName: String) {
        _uiState.value = _uiState.value.copy(medicineName = newName, errorMessage = null)
    }

    fun onDosageChanged(newDosage: String) {
        _uiState.value = _uiState.value.copy(dosage = newDosage, errorMessage = null)
    }

    fun onCompartmentSelected(comp: Int) {
        if (comp in 1..4) {
            _uiState.value = _uiState.value.copy(selectedCompartment = comp)
        }
    }

    fun onTimeSelected(time: String) {
        _uiState.value = _uiState.value.copy(selectedTime = time)
    }

    fun saveMedicine(onSuccess: () -> Unit = {}) {
        val state = _uiState.value
        if (state.medicineName.isBlank() || state.dosage.isBlank()) {
            _uiState.value = state.copy(errorMessage = "Please enter both medicine name and dosage.")
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, errorMessage = null)
            try {
                scheduleMedicineUseCase.execute(
                    name = state.medicineName,
                    dosage = state.dosage,
                    compartment = state.selectedCompartment,
                    frequency = "DAILY",
                    scheduleTimes = listOf(state.selectedTime),
                    instructions = "Take as prescribed"
                )
                _uiState.value = state.copy(isLoading = false, isSavedSuccess = true)
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = state.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to save medicine"
                )
            }
        }
    }

    fun resetState() {
        _uiState.value = MedicineSetupUiState()
    }
}
