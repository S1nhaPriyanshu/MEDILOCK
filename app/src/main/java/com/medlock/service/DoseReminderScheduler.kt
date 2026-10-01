package com.medlock.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.medlock.domain.model.Medicine
import java.util.Calendar

/**
 * Encapsulates AlarmManager logic for scheduling exact dose reminders
 * that wake the device and execute even in Doze mode.
 */
class DoseReminderScheduler(private val context: Context) {

    companion object {
        private const val TAG = "DoseScheduler"
    }

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    /**
     * Schedules exact daily reminder for a medicine.
     */
    fun scheduleExactReminder(
        requestCode: Int,
        medicine: Medicine,
        hour: Int,
        minute: Int
    ) {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            // If time is already past today, schedule for tomorrow
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(context, DoseAlarmReceiver::class.java).apply {
            setPackage(context.packageName)
            action = "com.medlock.ACTION_DOSE_ALARM"
            putExtra(NotificationHelper.EXTRA_MEDICINE_NAME, medicine.medicineName)
            putExtra(NotificationHelper.EXTRA_DOSAGE, medicine.dosage)
            putExtra(NotificationHelper.EXTRA_COMPARTMENT, medicine.compartmentNumber)
            putExtra(NotificationHelper.EXTRA_SCHEDULED_TIME, calendar.timeInMillis)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAtMillis = calendar.timeInMillis

        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
            Log.d(TAG, "Scheduled exact alarm for ${medicine.medicineName} at ${calendar.time}")
        } catch (e: SecurityException) {
            Log.e(TAG, "Missing SCHEDULE_EXACT_ALARM permission: ${e.message}")
            // Fallback
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    /**
     * Cancels an active alarm.
     */
    fun cancelReminder(requestCode: Int) {
        val intent = Intent(context, DoseAlarmReceiver::class.java).apply {
            setPackage(context.packageName)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
