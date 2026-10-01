package com.medlock.domain.usecase

import com.medlock.domain.model.AdherenceLog
import com.medlock.domain.model.DoseStatus
import com.medlock.domain.repository.MedicationRepository
import io.mockk.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class SendCaregiverAlertUseCaseTest {

    private lateinit var repository: MedicationRepository
    private lateinit var useCase: SendCaregiverAlertUseCase

    @Before
    fun setUp() {
        repository = mockk(relaxed = true)
        useCase = SendCaregiverAlertUseCase(repository)
    }

    @Test
    fun `execute marks dose as missed, silences box, and syncs cloud alert`() = runBlocking {
        val missedLog = AdherenceLog(
            id = 99L,
            medicineName = "Amlodipine",
            dosage = "5mg",
            compartment = 4,
            scheduledTime = 1700000000000L,
            status = DoseStatus.MISSED
        )

        coEvery { repository.stopHardwareAlert(4) } returns true
        coEvery { repository.recordDoseMissed("Amlodipine", "5mg", 4, any()) } returns missedLog
        coEvery { repository.syncWithCloud() } returns true

        val result = useCase.execute(
            medicineName = "Amlodipine",
            dosage = "5mg",
            compartment = 4,
            scheduledTime = 1700000000000L,
            caregiverEmail = "caregiver@family.com"
        )

        assertEquals(99L, result.id)
        assertTrue(result.isMissed)
        assertFalse(result.isTaken)

        coVerify(exactly = 1) { repository.stopHardwareAlert(4) }
        coVerify(exactly = 1) { repository.recordDoseMissed("Amlodipine", "5mg", 4, 1700000000000L) }
        coVerify(exactly = 1) { repository.syncWithCloud() }
    }
}
