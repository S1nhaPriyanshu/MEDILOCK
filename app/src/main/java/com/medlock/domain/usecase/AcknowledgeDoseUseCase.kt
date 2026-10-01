package com.medlock.domain.usecase

import com.medlock.domain.model.AdherenceLog
import com.medlock.domain.repository.MedicationRepository

/**
 * UseCase to acknowledge a scheduled dose taken either through the physical hardware button
 * on the MEDILOCK box or via the Android App UI.
 */
class AcknowledgeDoseUseCase(
    private val repository: MedicationRepository
) {
    /**
     * Records dose as taken, shuts off physical box buzzer/LED, and syncs log with Cloud.
     */
    suspend fun execute(
        medicineName: String,
        dosage: String,
        compartment: Int,
        scheduledTime: Long = System.currentTimeMillis()
    ): AdherenceLog {
        require(compartment in 1..4) { "Compartment must be between 1 and 4." }

        // 1. Send signal to stop physical buzzer and LED on MEDILOCK box
        repository.stopHardwareAlert(compartment)

        // 2. Persist the dose log in local Room DB
        val log = repository.recordDoseTaken(
            medicineName = medicineName,
            dosage = dosage,
            compartment = compartment,
            scheduledTime = scheduledTime
        )

        // 3. Sync to Firebase for caregiver dashboard visibility
        repository.syncWithCloud()

        return log
    }
}
