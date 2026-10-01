package com.medlock.domain.model

/**
 * Domain representation of weekly adherence statistics tailored for elderly readability
 * and caregiver monitoring.
 *
 * @property startDateMillis Epoch timestamp for start of week.
 * @property endDateMillis Epoch timestamp for end of week.
 * @property totalScheduled Total number of doses scheduled in the period.
 * @property totalTaken Total number of doses successfully taken on time.
 * @property totalMissed Total number of unacknowledged/missed doses.
 * @property medicineMetrics Per-medicine breakdown of compliance.
 */
data class WeeklyAdherenceReport(
    val startDateMillis: Long,
    val endDateMillis: Long,
    val totalScheduled: Int,
    val totalTaken: Int,
    val totalMissed: Int,
    val medicineMetrics: List<MedicineAdherenceMetric> = emptyList()
) {
    /**
     * Overall compliance percentage rounded to nearest integer (0..100).
     */
    val overallAdherencePercentage: Int
        get() = if (totalScheduled == 0) 100 else ((totalTaken.toDouble() / totalScheduled) * 100).toInt()

    val isHighAdherence: Boolean get() = overallAdherencePercentage >= 85
}

/**
 * Per-medicine adherence summary for the weekly report card layout.
 */
data class MedicineAdherenceMetric(
    val medicineName: String,
    val dosage: String,
    val compartment: Int,
    val takenCount: Int,
    val totalScheduled: Int
) {
    val adherencePercentage: Int
        get() = if (totalScheduled == 0) 100 else ((takenCount.toDouble() / totalScheduled) * 100).toInt()

    val displayRatio: String get() = "$takenCount / $totalScheduled taken"
}
