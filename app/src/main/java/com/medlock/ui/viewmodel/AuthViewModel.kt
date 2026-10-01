package com.medlock.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.medlock.domain.model.UserRole
import com.medlock.domain.usecase.AuthenticateUserUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * UI State for the Authentication Screen.
 */
data class AuthUiState(
    val selectedRole: UserRole = UserRole.PATIENT,
    val enteredPin: String = "",
    val isAuthenticated: Boolean = false,
    val authError: String? = null
)

/**
 * ViewModel for managing PIN entry, role selection, and authentication state.
 * Modeled after Google's official Android Architecture Samples.
 */
class AuthViewModel(
    private val authUseCase: AuthenticateUserUseCase = AuthenticateUserUseCase()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun selectRole(role: UserRole) {
        _uiState.value = _uiState.value.copy(selectedRole = role, authError = null)
    }

    fun onDigitEntered(digit: String, onSuccess: (UserRole) -> Unit = {}) {
        val currentPin = _uiState.value.enteredPin
        if (currentPin.length < 4) {
            val newPin = currentPin + digit
            if (newPin.length == 4) {
                // Check PIN (default demo PIN is 1234)
                if (authUseCase.verifyPin(newPin, "1234")) {
                    _uiState.value = _uiState.value.copy(
                        enteredPin = newPin,
                        isAuthenticated = true,
                        authError = null
                    )
                    onSuccess(_uiState.value.selectedRole)
                } else {
                    _uiState.value = _uiState.value.copy(
                        enteredPin = "",
                        authError = "Incorrect PIN. Try again."
                    )
                }
            } else {
                _uiState.value = _uiState.value.copy(enteredPin = newPin, authError = null)
            }
        }
    }

    fun onDeleteDigit() {
        val currentPin = _uiState.value.enteredPin
        if (currentPin.isNotEmpty()) {
            _uiState.value = _uiState.value.copy(
                enteredPin = currentPin.dropLast(1),
                authError = null
            )
        }
    }

    fun onBiometricSuccess(onSuccess: (UserRole) -> Unit = {}) {
        _uiState.value = _uiState.value.copy(isAuthenticated = true, authError = null)
        onSuccess(_uiState.value.selectedRole)
    }
}
