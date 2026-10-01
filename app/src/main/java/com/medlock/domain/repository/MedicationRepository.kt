package com.medlock.domain.repository

import com.medlock.domain.model.AdherenceLog
import com.medlock.domain.model.DoseSchedule
import com.medlock.domain.model.Medicine
import com.medlock.domain.model.WeeklyAdherenceReport
import kotlinx.coroutines.flow.Flow

/**
 * Clean Architecture repository interface defining operations for medicine inventory,
 * schedules, hardware synchronization, and adherence history.
 */
interface MedicationRepository {
    fun observeAllMedicines(): Flow<List<Medicine>>
    suspend fun getAllMedicines(): List<Medicine>
    suspend fun getMedicineById(id: Long): Medicine?
    suspend fun getMedicineByCompartment(compartment: Int): Medicine?
    suspend fun saveMedicine(medicine: Medicine): Long
    suspend fun deleteMedicine(id: Long)

    fun observeAdherenceLogs(): Flow<List<AdherenceLog>>
    suspend fun getLogsBetween(startTime: Long, endTime: Long): List<AdherenceLog>
    suspend fun recordDoseTaken(
        medicineName: String,
        dosage: String,
        compartment: Int,
        scheduledTime: Long
    ): AdherenceLog

    suspend fun recordDoseMissed(
        medicineName: String,
        dosage: String,
        compartment: Int,
        scheduledTime: Long
    ): AdherenceLog

    suspend fun generateWeeklyReport(startDateMillis: Long, endDateMillis: Long): WeeklyAdherenceReport

    suspend fun triggerHardwareAlert(compartment: Int, medicineName: String, dosage: String): Boolean
    suspend fun stopHardwareAlert(compartment: Int): Boolean
    suspend fun pairHardwareBox(ssid: String, securityToken: String): Boolean
    suspend fun syncWithCloud(): Boolean
}
