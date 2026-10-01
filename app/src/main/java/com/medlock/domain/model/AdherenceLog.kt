package com.medlock.domain.model

/**
 * Domain representation of a dose event log.
 * Tracks physical compartment interactions, timestamps, and compliance status.
 *
 * @property id Unique record identifier.
 * @property medicineId Foreign key reference to the scheduled medicine.
 * @property medicineName Name of the medicine at time of dose.
 * @property dosage Dosage amount.
 * @property compartment Physical compartment number (1..4).
 * @property scheduledTime Scheduled epoch timestamp in milliseconds.
 * @property recordedTime Timestamp when the action was recorded or logged.
 * @property status Current status: PENDING, TAKEN, or MISSED.
 * @property acknowledgedBy Caregiver or Patient or Hardware Button.
 */
data class AdherenceLog(
    val id: Long = 0,
    val medicineId: Long = 0,
    val medicineName: String,
    val dosage: String,
    val compartment: Int,
    val scheduledTime: Long,
    val recordedTime: Long = System.currentTimeMillis(),
    val status: DoseStatus = DoseStatus.PENDING,
    val acknowledgedBy: AcknowledgmentSource = AcknowledgmentSource.HARDWARE_BUTTON
) {
    val isTaken: Boolean get() = status == DoseStatus.TAKEN
    val isMissed: Boolean get() = status == DoseStatus.MISSED

    val statusLabel: String
        get() = when (status) {
            DoseStatus.TAKEN -> "Taken ✓"
            DoseStatus.MISSED -> "Missed ⚠"
            DoseStatus.PENDING -> "Pending ⏳"
        }
}

enum class DoseStatus {
    PENDING,
    TAKEN,
    MISSED
}

enum class AcknowledgmentSource {
    HARDWARE_BUTTON,
    APP_SCREEN,
    CAREGIVER_OVERRIDE,
    TIMEOUT_MISSED
}
