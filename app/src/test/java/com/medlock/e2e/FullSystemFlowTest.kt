package com.medlock.e2e

import com.medlock.data.local.dao.DoseDao
import com.medlock.data.local.dao.MedicineDao
import com.medlock.data.local.entity.DoseEntity
import com.medlock.data.local.entity.MedicineEntity
import com.medlock.data.remote.ESP8266CommunicationService
import com.medlock.data.remote.FirestoreSyncService
import com.medlock.data.repository.MedicationRepositoryImpl
import com.medlock.domain.model.DoseStatus
import com.medlock.domain.usecase.AcknowledgeDoseUseCase
import com.medlock.domain.usecase.GenerateWeeklyReportUseCase
import com.medlock.domain.usecase.ScheduleMedicineUseCase
import io.mockk.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * End-to-End System Pipeline Test.
 * Simulates the complete interaction sequence from Slide 4 & 5 of PPT_MEDI_LOCK.pptx:
 *
 * App / Schedule -> ESP32 -> LED + Buzzer + LCD
 * -> Patient Pushbutton -> Dose Acknowledged -> Room DB -> Cloud Sync -> Caregiver -> Weekly Report.
 */
class FullSystemFlowTest {

    private lateinit var medicineDao: MedicineDao
    private lateinit var doseDao: DoseDao
    private lateinit var firestoreService: FirestoreSyncService
    private lateinit var espService: ESP8266CommunicationService
    private lateinit var repository: MedicationRepositoryImpl

    private lateinit var scheduleUseCase: ScheduleMedicineUseCase
    private lateinit var acknowledgeUseCase: AcknowledgeDoseUseCase
    private lateinit var reportUseCase: GenerateWeeklyReportUseCase

    // In-memory data store for integration assertions
    private val memoryMedicines = mutableListOf<MedicineEntity>()
    private val memoryDoses = mutableListOf<DoseEntity>()

    @Before
    fun setUp() {
        medicineDao = mockk(relaxed = true)
        doseDao = mockk(relaxed = true)
        firestoreService = mockk(relaxed = true)
        espService = mockk(relaxed = true)

        // Mock stateful in-memory behaviors for accurate end-to-end simulation
        coEvery { medicineDao.insertMedicine(any()) } answers {
            val entity = firstArg<MedicineEntity>()
            val withId = entity.copy(id = memoryMedicines.size + 1L)
            memoryMedicines.add(withId)
            withId.id
        }
        coEvery { medicineDao.getAllMedicines() } answers { memoryMedicines.toList() }
        coEvery { medicineDao.getMedicineByCompartment(any()) } answers {
            val comp = firstArg<Int>()
            memoryMedicines.find { it.compartmentNumber == comp }
        }

        coEvery { doseDao.insertDose(any()) } answers {
            val entity = firstArg<DoseEntity>()
            val withId = entity.copy(id = memoryDoses.size + 1L)
            memoryDoses.add(withId)
            withId.id
        }
        coEvery { doseDao.getLogsBetween(any(), any()) } answers { memoryDoses.toList() }
        coEvery { espService.sendCompartmentTrigger(any(), any(), any()) } returns true
        coEvery { espService.stopCompartmentAlert(any()) } returns true

        repository = MedicationRepositoryImpl(
            medicineDao = medicineDao,
            doseDao = doseDao,
            firestoreSyncService = firestoreService,
            esp8266Service = espService
        )

        scheduleUseCase = ScheduleMedicineUseCase(repository)
        acknowledgeUseCase = AcknowledgeDoseUseCase(repository)
        reportUseCase = GenerateWeeklyReportUseCase(repository)
    }

    @Test
    fun `complete end to end medication adherence lifecycle`() = runBlocking {
        // STEP 1: Caregiver / Patient schedules medication for Box Compartment 2
        val medicineId = scheduleUseCase.execute(
            name = "Lisinopril",
            dosage = "10mg",
            compartment = 2,
            frequency = "ONCE_DAILY",
            scheduleTimes = listOf("08:00")
        )
        assertTrue("Medicine should be assigned an ID", medicineId > 0)
        assertEquals(1, memoryMedicines.size)
        assertEquals(2, memoryMedicines[0].compartmentNumber)

        // STEP 2: Exact Scheduled Dose Time Arrives -> Trigger Hardware Alert
        val alertSent = repository.triggerHardwareAlert(
            compartment = 2,
            medicineName = "Lisinopril",
            dosage = "10mg"
        )
        assertTrue("Hardware trigger command should succeed", alertSent)
        coVerify(exactly = 1) { espService.sendCompartmentTrigger(2, "Lisinopril", "10mg") }

        // STEP 3: User opens Compartment 2 on Box and presses the physical acknowledgment button
        val scheduledTime = System.currentTimeMillis()
        val recordedLog = acknowledgeUseCase.execute(
            medicineName = "Lisinopril",
            dosage = "10mg",
            compartment = 2,
            scheduledTime = scheduledTime
        )

        // Verify hardware buzzer was shut down
        coVerify(exactly = 1) { espService.stopCompartmentAlert(2) }

        // Verify dose log state
        assertEquals(DoseStatus.TAKEN, recordedLog.status)
        assertEquals(1, memoryDoses.size)
        assertEquals("TAKEN", memoryDoses[0].status)

        // Verify Cloud Firestore sync occurred
        coVerify(atLeast = 1) { firestoreService.pushDoseLogToCloud(any(), match { it.isTaken }) }

        // STEP 4: Generate Weekly Adherence Report
        val weeklyReport = reportUseCase.execute(
            startDateMillis = scheduledTime - 10000L,
            endDateMillis = scheduledTime + 10000L
        )

        assertEquals(1, weeklyReport.totalScheduled)
        assertEquals(1, weeklyReport.totalTaken)
        assertEquals(0, weeklyReport.totalMissed)
        assertEquals(100, weeklyReport.overallAdherencePercentage)
        assertTrue(weeklyReport.isHighAdherence)
    }
}
