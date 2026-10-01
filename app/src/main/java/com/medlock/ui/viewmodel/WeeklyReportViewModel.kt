package com.medlock.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medlock.domain.model.WeeklyAdherenceReport
import com.medlock.domain.usecase.GenerateWeeklyReportUseCase
import com.medlock.util.Async
import com.medlock.util.WhileUiSubscribed
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI State for the Weekly Report Screen.
 */
data class WeeklyReportUiState(
    val report: WeeklyAdherenceReport = WeeklyAdherenceReport(0, 0, 0, 0, 0, emptyList()),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/**
 * ViewModel for generating and observing 7-day medication adherence reports.
 * Modeled after Google's official Android Architecture Samples.
 */
class WeeklyReportViewModel(
    private val generateWeeklyReportUseCase: GenerateWeeklyReportUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeeklyReportUiState(isLoading = true))
    val uiState: StateFlow<WeeklyReportUiState> = _uiState.asStateFlow()

    init {
        loadReport()
    }

    fun loadReport() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val report = generateWeeklyReportUseCase.execute()
                _uiState.value = WeeklyReportUiState(
                    report = report,
                    isLoading = false,
                    errorMessage = null
                )
            } catch (e: Exception) {
                _uiState.value = WeeklyReportUiState(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to generate weekly report"
                )
            }
        }
    }
}
