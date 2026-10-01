package com.medlock.data.repository

import com.medlock.domain.model.*
import com.medlock.domain.repository.MedicationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory test fake implementation of [MedicationRepository].
 * Modeled after FakeTaskRepository in Google's official Android Architecture Samples.
 */
class FakeMedicationRepository : MedicationRepository {

    private val medicinesMap = MutableStateFlow<Map<Long, Medicine>>(emptyMap())
    private val adherenceLogsList = MutableStateFlow<List<AdherenceLog>>(emptyList())

    private var nextMedicineId = 1L
    private var nextLogId = 1L

    var isHardwareOnline: Boolean = true
    var isCloudSynced: Boolean = true

    override fun observeAllMedicines(): Flow<List<Medicine>> {
        return medicinesMap.map { it.values.toList() }
    }

    override suspend fun getAllMedicines(): List<Medicine> {
        return medicinesMap.value.values.toList()
    }

    override suspend fun getMedicineById(id: Long): Medicine? {
        return medicinesMap.value[id]
    }

    override suspend fun getMedicineByCompartment(compartment: Int): Medicine? {
        return medicinesMap.value.values.find { it.compartmentNumber == compartment }
    }

    override suspend fun saveMedicine(medicine: Medicine): Long {
        val id = if (medicine.id == 0L) nextMedicineId++ else medicine.id
        val updatedMedicine = medicine.copy(id = id)
        val current = medicinesMap.value.toMutableMap()
        current[id] = updatedMedicine
        medicinesMap.value = current
        return id
    }

    override suspend fun deleteMedicine(id: Long) {
        val current = medicinesMap.value.toMutableMap()
        current.remove(id)
        medicinesMap.value = current
    }

    override fun observeAdherenceLogs(): Flow<List<AdherenceLog>> {
        return adherenceLogsList
    }

    override suspend fun getLogsBetween(startTime: Long, endTime: Long): List<AdherenceLog> {
        return adherenceLogsList.value.filter { it.scheduledTime in startTime..endTime }
    }

    override suspend fun recordDoseTaken(
        medicineName: String,
        dosage: String,
        compartment: Int,
        scheduledTime: Long
    ): AdherenceLog {
        val log = AdherenceLog(
            id = nextLogId++,
            medicineId = compartment.toLong(),
            medicineName = medicineName,
            dosage = dosage,
            compartment = compartment,
            scheduledTime = scheduledTime,
            recordedTime = System.currentTimeMillis(),
            status = DoseStatus.TAKEN,
            acknowledgedBy = AcknowledgmentSource.APP_SCREEN
        )
        adherenceLogsList.value = adherenceLogsList.value + log
        return log
    }

    override suspend fun recordDoseMissed(
        medicineName: String,
        dosage: String,
        compartment: Int,
        scheduledTime: Long
    ): AdherenceLog {
        val log = AdherenceLog(
            id = nextLogId++,
            medicineId = compartment.toLong(),
            medicineName = medicineName,
            dosage = dosage,
            compartment = compartment,
            scheduledTime = scheduledTime,
            recordedTime = System.currentTimeMillis(),
            status = DoseStatus.MISSED,
            acknowledgedBy = AcknowledgmentSource.TIMEOUT_MISSED
        )
        adherenceLogsList.value = adherenceLogsList.value + log
        return log
    }

    override suspend fun generateWeeklyReport(
        startDateMillis: Long,
        endDateMillis: Long
    ): WeeklyAdherenceReport {
        val logs = getLogsBetween(startDateMillis, endDateMillis)
        val medicines = getAllMedicines()
        val totalScheduled = logs.size
        val totalTaken = logs.count { it.isTaken }
        val totalMissed = logs.count { it.isMissed }

        val metrics = medicines.map { med ->
            val medLogs = logs.filter { it.compartment == med.compartmentNumber }
            MedicineAdherenceMetric(
                medicineName = med.medicineName,
                dosage = med.dosage,
                compartment = med.compartmentNumber,
                takenCount = medLogs.count { it.isTaken },
                totalScheduled = medLogs.size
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

    override suspend fun triggerHardwareAlert(
        compartment: Int,
        medicineName: String,
        dosage: String
    ): Boolean {
        return isHardwareOnline
    }

    override suspend fun stopHardwareAlert(compartment: Int): Boolean {
        return isHardwareOnline
    }

    override suspend fun pairHardwareBox(ssid: String, securityToken: String): Boolean {
        return isHardwareOnline
    }

    override suspend fun syncWithCloud(): Boolean {
        return isCloudSynced
    }
}
