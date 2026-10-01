package com.medlock.data.repository

import com.medlock.data.local.dao.DoseDao
import com.medlock.data.local.dao.MedicineDao
import com.medlock.data.local.entity.DoseEntity
import com.medlock.data.local.entity.MedicineEntity
import com.medlock.data.remote.ESP8266CommunicationService
import com.medlock.data.remote.FirestoreSyncService
import com.medlock.domain.model.*
import com.medlock.domain.repository.MedicationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Production implementation of MedicationRepository uniting Room local storage,
 * Firestore remote synchronization, and ESP8266 hardware communications.
 */
class MedicationRepositoryImpl(
    private val medicineDao: MedicineDao,
    private val doseDao: DoseDao,
    private val firestoreSyncService: FirestoreSyncService = FirestoreSyncService(),
    private val esp8266Service: ESP8266CommunicationService = ESP8266CommunicationService(),
    private val currentPatientId: String = "patient_default"
) : MedicationRepository {

    override fun observeAllMedicines(): Flow<List<Medicine>> {
        return medicineDao.observeAllMedicines().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun getAllMedicines(): List<Medicine> {
        return medicineDao.getAllMedicines().map { it.toDomainModel() }
    }

    override suspend fun getMedicineById(id: Long): Medicine? {
        return medicineDao.getMedicineById(id)?.toDomainModel()
    }

    override suspend fun getMedicineByCompartment(compartment: Int): Medicine? {
        return medicineDao.getMedicineByCompartment(compartment)?.toDomainModel()
    }

    override suspend fun saveMedicine(medicine: Medicine): Long {
        val entity = MedicineEntity.fromDomainModel(medicine)
        val id = medicineDao.insertMedicine(entity)
        // Background sync to cloud
        firestoreSyncService.syncMedicinesToCloud(currentPatientId, getAllMedicines())
        return id
    }

    override suspend fun deleteMedicine(id: Long) {
        medicineDao.deleteMedicineById(id)
        firestoreSyncService.syncMedicinesToCloud(currentPatientId, getAllMedicines())
    }

    override fun observeAdherenceLogs(): Flow<List<AdherenceLog>> {
        return doseDao.observeAllLogs().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun getLogsBetween(startTime: Long, endTime: Long): List<AdherenceLog> {
        return doseDao.getLogsBetween(startTime, endTime).map { it.toDomainModel() }
    }

    override suspend fun recordDoseTaken(
        medicineName: String,
        dosage: String,
        compartment: Int,
        scheduledTime: Long
    ): AdherenceLog {
        val domainLog = AdherenceLog(
            medicineName = medicineName,
            dosage = dosage,
            compartment = compartment,
            scheduledTime = scheduledTime,
            recordedTime = System.currentTimeMillis(),
            status = DoseStatus.TAKEN,
            acknowledgedBy = AcknowledgmentSource.HARDWARE_BUTTON
        )
        val entity = DoseEntity.fromDomainModel(domainLog)
        val generatedId = doseDao.insertDose(entity)
        val finalLog = domainLog.copy(id = generatedId)

        // Sync to cloud
        firestoreSyncService.pushDoseLogToCloud(currentPatientId, finalLog)
        return finalLog
    }

    override suspend fun recordDoseMissed(
        medicineName: String,
        dosage: String,
        compartment: Int,
        scheduledTime: Long
    ): AdherenceLog {
        val domainLog = AdherenceLog(
            medicineName = medicineName,
            dosage = dosage,
            compartment = compartment,
            scheduledTime = scheduledTime,
            recordedTime = System.currentTimeMillis(),
            status = DoseStatus.MISSED,
            acknowledgedBy = AcknowledgmentSource.TIMEOUT_MISSED
        )
        val entity = DoseEntity.fromDomainModel(domainLog)
        val generatedId = doseDao.insertDose(entity)
        val finalLog = domainLog.copy(id = generatedId)

        firestoreSyncService.pushDoseLogToCloud(currentPatientId, finalLog)
        return finalLog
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
        return esp8266Service.sendCompartmentTrigger(compartment, medicineName, dosage)
    }

    override suspend fun stopHardwareAlert(compartment: Int): Boolean {
        return esp8266Service.stopCompartmentAlert(compartment)
    }

    override suspend fun pairHardwareBox(ssid: String, securityToken: String): Boolean {
        return esp8266Service.pairDevice(ssid, securityToken)
    }

    override suspend fun syncWithCloud(): Boolean {
        return firestoreSyncService.syncMedicinesToCloud(currentPatientId, getAllMedicines())
    }
}
