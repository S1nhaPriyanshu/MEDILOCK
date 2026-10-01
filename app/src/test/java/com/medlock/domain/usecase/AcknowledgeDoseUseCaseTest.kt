package com.medlock.domain.usecase

import com.medlock.domain.model.AdherenceLog
import com.medlock.domain.model.DoseStatus
import com.medlock.domain.repository.MedicationRepository
import io.mockk.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class AcknowledgeDoseUseCaseTest {

    private lateinit var repository: MedicationRepository
    private lateinit var useCase: AcknowledgeDoseUseCase

    @Before
    fun setUp() {
        repository = mockk(relaxed = true)
        useCase = AcknowledgeDoseUseCase(repository)
    }

    @Test
    fun `execute marks dose taken, silences hardware buzzer, and syncs cloud`() = runBlocking {
        val expectedLog = AdherenceLog(
            id = 55L,
            medicineName = "Metformin",
            dosage = "500mg",
            compartment = 3,
            scheduledTime = 1700000000000L,
            status = DoseStatus.TAKEN
        )

        coEvery { repository.stopHardwareAlert(3) } returns true
        coEvery { repository.recordDoseTaken("Metformin", "500mg", 3, any()) } returns expectedLog
        coEvery { repository.syncWithCloud() } returns true

        val result = useCase.execute("Metformin", "500mg", 3, 1700000000000L)

        assertEquals(55L, result.id)
        assertTrue(result.isTaken)
        assertFalse(result.isMissed)

        coVerify(exactly = 1) { repository.stopHardwareAlert(3) }
        coVerify(exactly = 1) { repository.recordDoseTaken("Metformin", "500mg", 3, 1700000000000L) }
        coVerify(exactly = 1) { repository.syncWithCloud() }
    }

    @Test
    fun `execute throws when compartment is out of range`() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                useCase.execute("Metformin", "500mg", compartment = 0)
            }
        }
    }
}
