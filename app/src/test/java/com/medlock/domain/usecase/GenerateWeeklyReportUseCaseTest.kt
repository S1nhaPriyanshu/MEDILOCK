package com.medlock.domain.usecase

import com.medlock.domain.model.AdherenceLog
import com.medlock.domain.model.DoseStatus
import com.medlock.domain.model.Medicine
import com.medlock.domain.repository.MedicationRepository
import io.mockk.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class GenerateWeeklyReportUseCaseTest {

    private lateinit var repository: MedicationRepository
    private lateinit var useCase: GenerateWeeklyReportUseCase

    @Before
    fun setUp() {
        repository = mockk(relaxed = true)
        useCase = GenerateWeeklyReportUseCase(repository)
    }

    @Test
    fun `execute calculates exact adherence percentages and handles partial compliance`() = runBlocking {
        val meds = listOf(
            Medicine(1, "Lisinopril", "10mg", 1),
            Medicine(2, "Metformin", "500mg", 2)
        )

        val logs = listOf(
            AdherenceLog(1, 1, "Lisinopril", "10mg", 1, 1000L, status = DoseStatus.TAKEN),
            AdherenceLog(2, 1, "Lisinopril", "10mg", 1, 2000L, status = DoseStatus.TAKEN),
            AdherenceLog(3, 2, "Metformin", "500mg", 2, 3000L, status = DoseStatus.TAKEN),
            AdherenceLog(4, 2, "Metformin", "500mg", 2, 4000L, status = DoseStatus.MISSED)
        )

        coEvery { repository.getAllMedicines() } returns meds
        coEvery { repository.getLogsBetween(any(), any()) } returns logs

        val report = useCase.execute(1000L, 5000L)

        assertEquals(4, report.totalScheduled)
        assertEquals(3, report.totalTaken)
        assertEquals(1, report.totalMissed)
        assertEquals(75, report.overallAdherencePercentage) // 3/4 = 75%

        val lisinoprilMetric = report.medicineMetrics.find { it.medicineName == "Lisinopril" }
        assertNotNull(lisinoprilMetric)
        assertEquals(100, lisinoprilMetric!!.adherencePercentage) // 2/2 = 100%

        val metforminMetric = report.medicineMetrics.find { it.medicineName == "Metformin" }
        assertNotNull(metforminMetric)
        assertEquals(50, metforminMetric!!.adherencePercentage) // 1/2 = 50%
    }

    @Test
    fun `execute handles empty schedule cleanly without division by zero`() = runBlocking {
        coEvery { repository.getAllMedicines() } returns emptyList()
        coEvery { repository.getLogsBetween(any(), any()) } returns emptyList()

        val report = useCase.execute()

        assertEquals(0, report.totalScheduled)
        assertEquals(0, report.totalTaken)
        assertEquals(100, report.overallAdherencePercentage)
    }
}
