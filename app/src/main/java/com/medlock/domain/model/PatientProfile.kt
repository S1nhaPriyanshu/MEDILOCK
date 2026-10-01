package com.medlock.domain.model

/**
 * User and role profile model for MEDLOCK.
 * Supports Patient (primary user) and Caregiver (remote monitoring user).
 */
data class PatientProfile(
    val userId: String,
    val fullName: String,
    val email: String,
    val role: UserRole = UserRole.PATIENT,
    val emergencyContactPhone: String = "",
    val linkedCaregiverEmail: String? = null,
    val pinCode: String = "1234",
    val biometricEnabled: Boolean = true,
    val devicePairedSsid: String? = null
)

enum class UserRole {
    PATIENT,
    CAREGIVER
}
