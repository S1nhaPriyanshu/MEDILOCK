package com.medlock.data.repository

import com.medlock.data.local.dao.DoseDao
import com.medlock.data.local.dao.MedicineDao
import com.medlock.data.local.entity.DoseEntity
import com.medlock.data.local.entity.MedicineEntity
import com.medlock.data.remote.ESP8266CommunicationService
import com.medlock.data.remote.FirestoreSyncService
import com.medlock.domain.model.DoseStatus
import com.medlock.domain.model.Medicine
import io.mockk.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class MedicationRepositoryTest {

    private lateinit var medicineDao: MedicineDao
    private lateinit var doseDao: DoseDao
    private lateinit var firestoreService: FirestoreSyncService
    private lateinit var espService: ESP8266CommunicationService
    private lateinit var repository: MedicationRepositoryImpl

    @Before
    fun setUp() {
        medicineDao = mockk(relaxed = true)
        doseDao = mockk(relaxed = true)
        firestoreService = mockk(relaxed = true)
        espService = mockk(relaxed = true)

        repository = MedicationRepositoryImpl(
            medicineDao = medicineDao,
            doseDao = doseDao,
            firestoreSyncService = firestoreService,
            esp8266Service = espService
        )
    }

    @Test
    fun `saveMedicine converts domain model to entity, inserts, and syncs cloud`() = runBlocking {
        val domainMed = Medicine(
            medicineName = "Atorvastatin",
            dosage = "20mg",
            compartmentNumber = 1,
            frequency = "ONCE_DAILY",
            scheduleTimes = listOf("21:00")
        )

        coEvery { medicineDao.insertMedicine(any()) } returns 42L
        coEvery { firestoreService.syncMedicinesToCloud(any(), any()) } returns true

        val resultId = repository.saveMedicine(domainMed)

        assertEquals(42L, resultId)
        coVerify(exactly = 1) {
            medicineDao.insertMedicine(match {
                it.medicineName == "Atorvastatin" &&
                it.dosage == "20mg" &&
                it.compartmentNumber == 1 &&
                it.scheduleTimesCsv == "21:00"
            })
        }
        coVerify(exactly = 1) { firestoreService.syncMedicinesToCloud(any(), any()) }
    }

    @Test
    fun `recordDoseTaken saves TAKEN status and pushes to firestore`() = runBlocking {
        coEvery { doseDao.insertDose(any()) } returns 88L
        coEvery { firestoreService.pushDoseLogToCloud(any(), any()) } returns true

        val log = repository.recordDoseTaken("Atorvastatin", "20mg", 1, 1700000000000L)

        assertEquals(88L, log.id)
        assertEquals(DoseStatus.TAKEN, log.status)
        coVerify(exactly = 1) {
            doseDao.insertDose(match {
                it.medicineName == "Atorvastatin" && it.status == "TAKEN"
            })
        }
        coVerify(exactly = 1) { firestoreService.pushDoseLogToCloud(any(), match { it.isTaken }) }
    }

    @Test
    fun `triggerHardwareAlert delegates to esp8266 service`() = runBlocking {
        coEvery { espService.sendCompartmentTrigger(2, "Metformin", "500mg") } returns true

        val ok = repository.triggerHardwareAlert(2, "Metformin", "500mg")
        assertTrue(ok)
        coVerify(exactly = 1) { espService.sendCompartmentTrigger(2, "Metformin", "500mg") }
    }
}
