package com.medlock.model

import java.util.Locale

/**
 * Data model for a scheduled medicine reminder.
 * Matches the reference app structure with adherence tracking support.
 *
 * @param id Unique identifier (integer timestamp based)
 * @param medicine Name of the medicine / instruction
 * @param hour Hour in 24-hour format (0-23)
 * @param minute Minute (0-59)
 * @param repeat Repeat frequency (DAILY or ONCE)
 * @param takenToday Whether the dose was acknowledged/taken today
 */
data class MedicineReminder(
    val id: Int,
    val medicine: String,
    val hour: Int,
    val minute: Int,
    val repeat: Repeat,
    val compartment: Int = 1,
    val dosage: String = "1 Tablet",
    val message: String = "",
    val takenToday: Boolean = false
) {
    /**
     * Formats hour and minute into a readable 12-hour AM/PM string.
     * E.g. "8:30 AM", "12:00 PM", "9:05 PM"
     */
    val timeLabel: String
        get() {
            val hour12 = if (hour % 12 == 0) 12 else hour % 12
            val amPm = if (hour < 12) "AM" else "PM"
            return String.format(Locale.getDefault(), "%d:%02d %s", hour12, minute, amPm)
        }

    /**
     * Formats hour and minute into a 24-hour string "HH:mm" for hardware RTC alarm schedules.
     */
    val time24: String
        get() = String.format(Locale.US, "%02d:%02d", hour, minute)

    /**
     * First line for the 16x2 hardware LCD display.
     */
    val lcdLine1: String
        get() = "Take: ${medicine.take(10)}".take(16)

    /**
     * Second line for the 16x2 hardware LCD display with dosage and compartment.
     */
    val lcdLine2: String
        get() = "Dose: ${dosage.take(5)} B$compartment".take(16)
}
