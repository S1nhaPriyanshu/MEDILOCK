package com.medlock.domain.usecase

import com.medlock.domain.model.AdherenceLog
import com.medlock.domain.repository.MedicationRepository

/**
 * UseCase invoked when a medication reminder window expires without acknowledgment.
 * Records the dose as MISSED and pushes an escalating alert to the caregiver.
 */
class SendCaregiverAlertUseCase(
    private val repository: MedicationRepository
) {
    /**
     * Flags dose as missed, shuts off the physical buzzer if still sounding,
     * and broadcasts a caregiver alert.
     */
    suspend fun execute(
        medicineName: String,
        dosage: String,
        compartment: Int,
        scheduledTime: Long,
        caregiverEmail: String? = null
    ): AdherenceLog {
        // 1. Cut off buzzer on box
        repository.stopHardwareAlert(compartment)

        // 2. Record as missed in database
        val missedLog = repository.recordDoseMissed(
            medicineName = medicineName,
            dosage = dosage,
            compartment = compartment,
            scheduledTime = scheduledTime
        )

        // 3. Trigger cloud sync which dispatches FCM push notification to caregiver
        repository.syncWithCloud()

        return missedLog
    }
}
