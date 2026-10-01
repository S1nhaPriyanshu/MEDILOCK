package com.medlock.ui.viewmodel

import com.medlock.data.repository.FakeMedicationRepository
import com.medlock.domain.model.DoseSchedule
import com.medlock.domain.model.Medicine
import com.medlock.domain.model.UserRole
import com.medlock.domain.usecase.AcknowledgeDoseUseCase
import com.medlock.domain.usecase.AuthenticateUserUseCase
import com.medlock.domain.usecase.GenerateWeeklyReportUseCase
import com.medlock.domain.usecase.ScheduleMedicineUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for all ViewModels in MEDLOCK.
 * Modeled after ViewModel tests in Google's official Android Architecture Samples.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelTests {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeMedicationRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeMedicationRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun medicineSetupViewModel_savesMedicineSuccessfully() = runTest(testDispatcher) {
        val useCase = ScheduleMedicineUseCase(fakeRepository)
        val viewModel = MedicineSetupViewModel(useCase)

        viewModel.onNameChanged("Metformin")
        viewModel.onDosageChanged("500mg")
        viewModel.onCompartmentSelected(2)
        viewModel.onTimeSelected("08:00")

        var successCallbackCalled = false
        viewModel.saveMedicine { successCallbackCalled = true }

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse("Should not be loading after save", state.isLoading)
        assertTrue("isSavedSuccess should be true", state.isSavedSuccess)
        assertNull("Error message should be null", state.errorMessage)
        assertTrue("Success callback must be triggered", successCallbackCalled)

        val savedMed = fakeRepository.getMedicineByCompartment(2)
        assertNotNull("Medicine should be persisted in repository", savedMed)
        assertEquals("Metformin", savedMed?.medicineName)
        assertEquals("500mg", savedMed?.dosage)
    }

    @Test
    fun medicineSetupViewModel_showsErrorOnEmptyFields() = runTest(testDispatcher) {
        val useCase = ScheduleMedicineUseCase(fakeRepository)
        val viewModel = MedicineSetupViewModel(useCase)

        viewModel.saveMedicine()

        val state = viewModel.uiState.value
        assertNotNull("Error message should be present", state.errorMessage)
        assertFalse("isSavedSuccess should be false", state.isSavedSuccess)
    }

    @Test
    fun authViewModel_verifiesCorrectPin() {
        val useCase = AuthenticateUserUseCase()
        val viewModel = AuthViewModel(useCase)

        viewModel.selectRole(UserRole.PATIENT)
        var authenticatedRole: UserRole? = null

        viewModel.onDigitEntered("1")
        viewModel.onDigitEntered("2")
        viewModel.onDigitEntered("3")
        viewModel.onDigitEntered("4") { role ->
            authenticatedRole = role
        }

        val state = viewModel.uiState.value
        assertTrue("User should be authenticated", state.isAuthenticated)
        assertEquals(UserRole.PATIENT, authenticatedRole)
        assertNull("authError should be null", state.authError)
    }

    @Test
    fun authViewModel_rejectsIncorrectPin() {
        val useCase = AuthenticateUserUseCase()
        val viewModel = AuthViewModel(useCase)

        viewModel.onDigitEntered("9")
        viewModel.onDigitEntered("9")
        viewModel.onDigitEntered("9")
        viewModel.onDigitEntered("9")

        val state = viewModel.uiState.value
        assertFalse("User should not be authenticated", state.isAuthenticated)
        assertEquals("", state.enteredPin)
        assertNotNull("authError should be populated", state.authError)
    }

    @Test
    fun weeklyReportViewModel_loadsReportCorrectly() = runTest(testDispatcher) {
        val useCase = GenerateWeeklyReportUseCase(fakeRepository)
        val viewModel = WeeklyReportViewModel(useCase)

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.report)
        assertNull(state.errorMessage)
    }

    @Test
    fun caregiverDashboardViewModel_triggersReminderSuccessfully() = runTest(testDispatcher) {
        val viewModel = CaregiverDashboardViewModel(fakeRepository)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.triggerRemoteReminder(compartment = 1, medicineName = "Lisinopril", dosage = "10mg")

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isTriggeringReminder)
        assertEquals("Remote reminder sent to pill box!", state.userMessage)
        collectJob.cancel()
    }

    @Test
    fun doseReminderViewModel_acknowledgesDoseSuccessfully() = runTest(testDispatcher) {
        val acknowledgeUseCase = AcknowledgeDoseUseCase(fakeRepository)
        val viewModel = DoseReminderViewModel(fakeRepository, acknowledgeUseCase)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val testDose = DoseSchedule(
            scheduleId = "sched_1",
            medicineId = 1L,
            medicineName = "Lisinopril",
            dosage = "10mg",
            compartment = 1,
            triggerTimeHour = 8,
            triggerTimeMinute = 0
        )

        viewModel.acknowledgeDose(testDose)

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isAcknowledged)
        assertEquals("Dose recorded successfully!", state.userMessage)
        collectJob.cancel()
    }
}
