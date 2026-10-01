package com.medlock.data

import com.medlock.model.MedicineReminder
import com.medlock.model.Repeat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test verifying MedicineReminder data formatting and operations.
 */
class MedicineReminderTest {

    @Test
    fun testTimeLabelMorningFormatting() {
        val reminder = MedicineReminder(
            id = 1,
            medicine = "Aspirin",
            hour = 8,
            minute = 30,
            repeat = Repeat.DAILY
        )
        assertEquals("8:30 AM", reminder.timeLabel)
    }

    @Test
    fun testTimeLabelNoonFormatting() {
        val reminder = MedicineReminder(
            id = 2,
            medicine = "Metformin",
            hour = 12,
            minute = 0,
            repeat = Repeat.DAILY
        )
        assertEquals("12:00 PM", reminder.timeLabel)
    }

    @Test
    fun testTimeLabelMidnightFormatting() {
        val reminder = MedicineReminder(
            id = 3,
            medicine = "Melatonin",
            hour = 0,
            minute = 15,
            repeat = Repeat.ONCE
        )
        assertEquals("12:15 AM", reminder.timeLabel)
    }

    @Test
    fun testTimeLabelEveningFormatting() {
        val reminder = MedicineReminder(
            id = 4,
            medicine = "Lisinopril",
            hour = 21,
            minute = 5,
            repeat = Repeat.DAILY
        )
        assertEquals("9:05 PM", reminder.timeLabel)
    }

    @Test
    fun testTakenTodayToggle() {
        val reminder = MedicineReminder(
            id = 5,
            medicine = "Vitamin D",
            hour = 10,
            minute = 0,
            repeat = Repeat.DAILY,
            takenToday = false
        )
        assertFalse(reminder.takenToday)

        val updated = reminder.copy(takenToday = true)
        assertTrue(updated.takenToday)
    }

    @Test
    fun testCompartmentAssignment() {
        val reminder = MedicineReminder(
            id = 6,
            medicine = "Aspirin",
            hour = 8,
            minute = 0,
            repeat = Repeat.DAILY,
            compartment = 3
        )
        assertEquals(3, reminder.compartment)
    }

    @Test
    fun testDosageAndMessageDefaults() {
        val reminder = MedicineReminder(
            id = 7,
            medicine = "Metformin",
            hour = 12,
            minute = 0,
            repeat = Repeat.DAILY
        )
        assertEquals("1 Tablet", reminder.dosage)
        assertEquals("", reminder.message)
    }

    @Test
    fun testLcdFormatting16CharMax() {
        val reminder = MedicineReminder(
            id = 8,
            medicine = "Paracetamol 500mg Extra Strength",
            hour = 9,
            minute = 30,
            repeat = Repeat.DAILY,
            compartment = 2,
            dosage = "2 Capsules",
            message = "Take with warm water"
        )
        // LCD Line 1: Take: Paracetamo (max 16 chars)
        assertTrue(reminder.lcdLine1.length <= 16)
        assertTrue(reminder.lcdLine1.startsWith("Take: "))

        // LCD Line 2: Dose: 2 Cap B2 (max 16 chars)
        assertTrue(reminder.lcdLine2.length <= 16)
        assertTrue(reminder.lcdLine2.startsWith("Dose: "))
        assertTrue(reminder.lcdLine2.endsWith("B2"))
    }
}
