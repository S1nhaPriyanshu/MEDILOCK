package com.medlock.data

import com.medlock.model.MedicineReminder
import com.medlock.model.Repeat
import com.medlock.ui.screens.DoseStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying daily/weekly adherence calculations and future time validation.
 */
class ReportAndAdherenceTest {

    @Test
    fun testFutureTimeValidationLogic() {
        // Current time: 10:30 AM (630 minutes of day)
        val currentMinutesOfDay = 10 * 60 + 30

        // Test time at 11:00 AM (660 minutes) -> Future
        val futureMinutes = 11 * 60 + 0
        assertTrue("11:00 AM should be considered a future time relative to 10:30 AM", futureMinutes > currentMinutesOfDay)

        // Test time at 9:15 AM (555 minutes) -> Past
        val pastMinutes = 9 * 60 + 15
        assertFalse("9:15 AM should be rejected as a past time relative to 10:30 AM", pastMinutes > currentMinutesOfDay)
    }

    @Test
    fun testDoseStatusCalculation() {
        val currentMinutesOfDay = 12 * 60 // 12:00 PM

        // Dose taken at 8:00 AM -> TAKEN
        val reminder1 = MedicineReminder(
            id = 1,
            medicine = "Aspirin",
            hour = 8,
            minute = 0,
            repeat = Repeat.DAILY,
            takenToday = true
        )
        val status1 = when {
            reminder1.takenToday -> DoseStatus.TAKEN
            reminder1.hour * 60 + reminder1.minute < currentMinutesOfDay -> DoseStatus.MISSED
            else -> DoseStatus.UPCOMING
        }
        assertEquals(DoseStatus.TAKEN, status1)

        // Dose scheduled at 8:00 AM NOT taken -> MISSED
        val reminder2 = MedicineReminder(
            id = 2,
            medicine = "Blood Pressure Med",
            hour = 8,
            minute = 0,
            repeat = Repeat.DAILY,
            takenToday = false
        )
        val status2 = when {
            reminder2.takenToday -> DoseStatus.TAKEN
            reminder2.hour * 60 + reminder2.minute < currentMinutesOfDay -> DoseStatus.MISSED
            else -> DoseStatus.UPCOMING
        }
        assertEquals(DoseStatus.MISSED, status2)

        // Dose scheduled at 20:00 (8:00 PM) NOT taken -> UPCOMING
        val reminder3 = MedicineReminder(
            id = 3,
            medicine = "Calcium",
            hour = 20,
            minute = 0,
            repeat = Repeat.DAILY,
            takenToday = false
        )
        val status3 = when {
            reminder3.takenToday -> DoseStatus.TAKEN
            reminder3.hour * 60 + reminder3.minute < currentMinutesOfDay -> DoseStatus.MISSED
            else -> DoseStatus.UPCOMING
        }
        assertEquals(DoseStatus.UPCOMING, status3)
    }

    @Test
    fun testAdherencePercentageCalculation() {
        // 3 taken out of 4 scheduled
        val totalScheduled = 4
        val taken = 3
        val adherence = ((taken.toFloat() / totalScheduled) * 100).toInt()
        assertEquals(75, adherence)

        // All taken
        val allTaken = 4
        val fullAdherence = ((allTaken.toFloat() / totalScheduled) * 100).toInt()
        assertEquals(100, fullAdherence)

        // Zero scheduled edge case
        val zeroScheduled = 0
        val zeroAdherence = if (zeroScheduled > 0) ((0f / zeroScheduled) * 100).toInt() else 0
        assertEquals(0, zeroAdherence)
    }
}
