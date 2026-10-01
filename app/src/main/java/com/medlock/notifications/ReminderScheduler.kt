package com.medlock.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.medlock.model.MedicineReminder
import com.medlock.model.Repeat
import java.util.Calendar

/**
 * Schedules exact medicine alarms using Android's AlarmManager.
 * Ensures reminders trigger reliably across device Doze mode.
 */
class ReminderScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    /**
     * Schedules a medicine reminder for its designated hour and minute.
     */
    fun schedule(reminder: MedicineReminder) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("medicine", reminder.medicine)
            putExtra("id", reminder.id)
            putExtra("compartment", reminder.compartment)
            setPackage(context.packageName) // Explicit package targeting for security
        }

        val pending = PendingIntent.getBroadcast(
            context,
            reminder.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val whenToFire = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, reminder.hour)
            set(Calendar.MINUTE, reminder.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            // If the time has already passed today, schedule for tomorrow
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }.timeInMillis

        if (reminder.repeat == Repeat.DAILY) {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                whenToFire,
                AlarmManager.INTERVAL_DAY,
                pending
            )
        } else {
            // Android 6.0+ (API 23+) exact alarm that wakes the device from Doze
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    whenToFire,
                    pending
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    whenToFire,
                    pending
                )
            }
        }
    }

    /**
     * Cancels a scheduled reminder alarm.
     */
    fun cancel(reminderId: Int) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            setPackage(context.packageName)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            reminderId,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            alarmManager.cancel(pending)
            pending.cancel()
        }
    }
}
