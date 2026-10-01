package com.medlock.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.medlock.R
import com.medlock.data.ReminderRepository
import com.medlock.network.HttpDeviceApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * BroadcastReceiver triggered by AlarmManager to post medicine reminder notifications.
 * Automatically communicates with the Smart Pill Box over Wi-Fi to light up the specific
 * compartment LED, sound the buzzer, and display the medication instructions on the LCD.
 * Works even after the app has been closed or backgrounded.
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val medicine = intent.getStringExtra("medicine") ?: "your medicine"
        val id = intent.getIntExtra("id", 1001)
        val compartment = intent.getIntExtra("compartment", 1)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create high-importance notification channel for Android 8.0+ (API 26+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Medicine reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Urgent notifications for timely medication intake"
                enableVibration(true)
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Build heads-up medicine alert notification with explicit box guidance
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_pill)
            .setContentTitle("💊 Box #$compartment: $medicine")
            .setContentText("Time to take $medicine. It is in Box #$compartment.")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Time to take $medicine. Your medication is located in Box #$compartment. Please open Box #$compartment on your smart pill box.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(id, notification)

        // Automatically trigger hardware alert on the physical Smart Pill Box over Wi-Fi
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = ReminderRepository(context)
                val host = repository.getDeviceHost()
                HttpDeviceApi().locateCompartment(host, compartment, medicine)
            } catch (e: Exception) {
                // Hardware may be currently offline or out of Wi-Fi range; local notification is already active
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val CHANNEL_ID = "medicine_reminders"
    }
}
