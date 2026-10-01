package com.medlock.domain.usecase

import com.medlock.domain.model.MedicineAdherenceMetric
import com.medlock.domain.model.WeeklyAdherenceReport
import com.medlock.domain.repository.MedicationRepository

/**
 * UseCase to generate comprehensive weekly adherence analytics.
 * Prepares data for elderly-friendly progress bar cards and caregiver dashboards.
 */
class GenerateWeeklyReportUseCase(
    private val repository: MedicationRepository
) {
    /**
     * Aggregates adherence stats for the specified time window (defaults to last 7 days).
     */
    suspend fun execute(
        startDateMillis: Long = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000,
        endDateMillis: Long = System.currentTimeMillis()
    ): WeeklyAdherenceReport {
        val logs = repository.getLogsBetween(startDateMillis, endDateMillis)
        val medicines = repository.getAllMedicines()

        val totalScheduled = logs.size
        val totalTaken = logs.count { it.isTaken }
        val totalMissed = logs.count { it.isMissed }

        // Group by medicine
        val metrics = medicines.map { med ->
            val medLogs = logs.filter { it.compartment == med.compartmentNumber }
            val taken = medLogs.count { it.isTaken }
            val scheduled = medLogs.size
            MedicineAdherenceMetric(
                medicineName = med.medicineName,
                dosage = med.dosage,
                compartment = med.compartmentNumber,
                takenCount = taken,
                totalScheduled = scheduled
            )
        }

        return WeeklyAdherenceReport(
            startDateMillis = startDateMillis,
            endDateMillis = endDateMillis,
            totalScheduled = totalScheduled,
            totalTaken = totalTaken,
            totalMissed = totalMissed,
            medicineMetrics = metrics
        )
    }
}
