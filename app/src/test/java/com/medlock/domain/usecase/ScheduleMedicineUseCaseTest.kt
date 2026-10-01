package com.medlock.domain.usecase

import com.medlock.domain.model.Medicine
import com.medlock.domain.repository.MedicationRepository
import io.mockk.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ScheduleMedicineUseCaseTest {

    private lateinit var repository: MedicationRepository
    private lateinit var useCase: ScheduleMedicineUseCase

    @Before
    fun setUp() {
        repository = mockk(relaxed = true)
        useCase = ScheduleMedicineUseCase(repository)
    }

    @Test
    fun `execute successfully schedules medicine and syncs with cloud`() = runBlocking {
        coEvery { repository.getMedicineByCompartment(1) } returns null
        coEvery { repository.saveMedicine(any()) } returns 101L
        coEvery { repository.syncWithCloud() } returns true

        val id = useCase.execute(
            name = "Aspirin",
            dosage = "81mg",
            compartment = 1,
            frequency = "ONCE_DAILY",
            scheduleTimes = listOf("08:00")
        )

        assertEquals(101L, id)
        coVerify(exactly = 1) { repository.saveMedicine(match { it.medicineName == "Aspirin" && it.compartmentNumber == 1 }) }
        coVerify(exactly = 1) { repository.syncWithCloud() }
    }

    @Test
    fun `execute throws exception when compartment number is invalid`() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                useCase.execute("Aspirin", "81mg", compartment = 5) // Exceeds 4 compartments
            }
        }
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                useCase.execute("Aspirin", "81mg", compartment = 0) // Below 1
            }
        }
    }

    @Test
    fun `execute throws exception when medicine name or dosage is blank`() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                useCase.execute("", "81mg", compartment = 2)
            }
        }
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                useCase.execute("Aspirin", "", compartment = 2)
            }
        }
    }
}
