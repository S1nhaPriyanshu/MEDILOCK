package com.medlock.domain.model

/**
 * Encapsulates an active dose schedule configuration for triggering exact reminders
 * and commanding the IoT pill box.
 */
data class DoseSchedule(
    val scheduleId: String,
    val medicineId: Long,
    val medicineName: String,
    val dosage: String,
    val compartment: Int,
    val triggerTimeHour: Int,
    val triggerTimeMinute: Int,
    val daysOfWeek: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7), // 1 = Monday, 7 = Sunday
    val isEnabled: Boolean = true
) {
    val formattedTime: String
        get() = "%02d:%02d".format(triggerTimeHour, triggerTimeMinute)
}
