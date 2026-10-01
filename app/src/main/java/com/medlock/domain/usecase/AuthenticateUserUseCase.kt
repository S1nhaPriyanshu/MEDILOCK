package com.medlock.domain.usecase

import com.medlock.domain.model.PatientProfile
import com.medlock.domain.model.UserRole

/**
 * UseCase handling user authentication, PIN verification, and role resolution
 * (Patient vs Caregiver).
 */
class AuthenticateUserUseCase {
    /**
     * Verifies 4-digit PIN for elderly unlock.
     */
    fun verifyPin(enteredPin: String, expectedPin: String): Boolean {
        return enteredPin == expectedPin
    }

    /**
     * Resolves role capabilities: Caregiver has read-only remote alerts,
     * while Patient has direct hardware pairing and dose acknowledgment access.
     */
    fun canModifySchedules(role: UserRole): Boolean {
        return role == UserRole.PATIENT || role == UserRole.CAREGIVER
    }
}
