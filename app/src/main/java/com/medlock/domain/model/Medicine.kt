package com.medlock.domain.model

/**
 * Domain representation of a medication assigned to an IoT pill compartment.
 *
 * @property id Unique identifier for the medicine.
 * @property medicineName Brand or generic name of the medicine (e.g. "Lisinopril").
 * @property dosage Specific dosage amount and unit (e.g. "10mg", "1 tablet").
 * @property compartmentNumber Physical compartment number (1 through 4).
 * @property frequency Schedule frequency description (e.g. "ONCE_DAILY", "TWICE_DAILY", "CUSTOM").
 * @property scheduleTimes List of scheduled times in "HH:mm" format (24h).
 * @property instructions Special instructions (e.g. "Take after meal").
 */
data class Medicine(
    val id: Long = 0,
    val medicineName: String,
    val dosage: String,
    val compartmentNumber: Int,
    val frequency: String = "ONCE_DAILY",
    val scheduleTimes: List<String> = emptyList(),
    val instructions: String = ""
) {
    init {
        require(compartmentNumber in 1..4) {
            "Compartment number must be between 1 and 4 for the MEDILOCK hardware box."
        }
        require(medicineName.isNotBlank()) { "Medicine name cannot be blank." }
        require(dosage.isNotBlank()) { "Dosage cannot be blank." }
    }

    /**
     * Clear, elderly-readable presentation text for screen displays and notifications.
     */
    fun toDisplayText(): String = "$medicineName ($dosage) — Compartment $compartmentNumber"
}
