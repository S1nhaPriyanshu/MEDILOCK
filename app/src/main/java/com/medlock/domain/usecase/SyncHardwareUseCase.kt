package com.medlock.domain.usecase

import com.medlock.domain.repository.MedicationRepository

/**
 * UseCase for hardware synchronization with the ESP8266 Wi-Fi module on the MEDLOCK box.
 */
class SyncHardwareUseCase(
    private val repository: MedicationRepository
) {
    /**
     * Triggers active audio-visual reminder on hardware box at scheduled time.
     */
    suspend fun triggerDoseAlert(compartment: Int, medicineName: String, dosage: String): Boolean {
        require(compartment in 1..4) { "Compartment must be between 1 and 4." }
        return repository.triggerHardwareAlert(compartment, medicineName, dosage)
    }

    /**
     * Pairs the mobile app with the MEDLOCK box over secure local Wi-Fi handshake.
     */
    suspend fun pairBox(ssid: String, token: String): Boolean {
        require(ssid.isNotBlank()) { "SSID cannot be blank." }
        require(token.length >= 6) { "Security pairing token must be at least 6 characters." }
        return repository.pairHardwareBox(ssid, token)
    }
}
