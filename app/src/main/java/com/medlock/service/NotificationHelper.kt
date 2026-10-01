package com.medlock.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.medlock.MainActivity
import com.medlock.R

/**
 * Manages high-priority elderly-friendly medication notifications.
 *
 * Implements specifications from UI_UX_RESEARCH_RESOURCES.md:
 * - Channel: IMPORTANCE_HIGH (heads-up banner, sound, vibration)
 * - Distinct, audible alarm tone
 * - Full lock screen visibility
 * - Exact text: "Take [Medicine] [Dosage] — Compartment [N]"
 */
class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "medlock_dose_reminders"
        const val CHANNEL_NAME = "Medication Dose Reminders"
        const val CHANNEL_DEVICE_STATUS = "medlock_device_status"
        const val CHANNEL_DEVICE_NAME = "Smart Pill Box Connectivity"
        const val EXTRA_MEDICINE_NAME = "extra_med_name"
        const val EXTRA_DOSAGE = "extra_dosage"
        const val EXTRA_COMPARTMENT = "extra_compartment"
        const val EXTRA_SCHEDULED_TIME = "extra_time"
        const val ACTION_ACK_FROM_NOTIFICATION = "com.medlock.ACTION_ACK_DOSE"
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val audioAttributes = AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .setUsage(AudioAttributes.USAGE_ALARM)
            .build()

        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_description)
            enableLights(true)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 500, 200, 500, 200, 1000)
            lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            setSound(soundUri, audioAttributes)
        }

        val deviceChannel = NotificationChannel(
            CHANNEL_DEVICE_STATUS,
            CHANNEL_DEVICE_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Alerts when Smart Pill Box connects or disconnects"
            enableLights(true)
        }

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
        notificationManager.createNotificationChannel(deviceChannel)
    }

    /**
     * Posts full-screen heads-up notification with action button.
     */
    fun showDoseNotification(
        notificationId: Int,
        medicineName: String,
        dosage: String,
        compartment: Int,
        scheduledTime: Long
    ) {
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            setPackage(context.packageName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_MEDICINE_NAME, medicineName)
            putExtra(EXTRA_DOSAGE, dosage)
            putExtra(EXTRA_COMPARTMENT, compartment)
            putExtra(EXTRA_SCHEDULED_TIME, scheduledTime)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val ackIntent = Intent(context, DoseAlarmReceiver::class.java).apply {
            setPackage(context.packageName)
            action = ACTION_ACK_FROM_NOTIFICATION
            putExtra(EXTRA_MEDICINE_NAME, medicineName)
            putExtra(EXTRA_DOSAGE, dosage)
            putExtra(EXTRA_COMPARTMENT, compartment)
            putExtra(EXTRA_SCHEDULED_TIME, scheduledTime)
        }

        val ackPendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId + 1000,
            ackIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "Time for Medication"
        val bodyText = "Take $medicineName $dosage — Compartment $compartment"

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_pill)
            .setContentTitle(title)
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$bodyText\n\nPlease open compartment $compartment and press the button on the box."))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(
                android.R.drawable.checkbox_on_background,
                "Acknowledge Taken",
                ackPendingIntent
            )

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, builder.build())
    }

    /**
     * Posts a notification when the smart pill box connects over Wi-Fi.
     */
    fun showDeviceConnectedNotification(deviceName: String, host: String) {
        val builder = NotificationCompat.Builder(context, CHANNEL_DEVICE_STATUS)
            .setSmallIcon(R.drawable.ic_notification_pill)
            .setContentTitle("✓ Smart Pill Box Connected")
            .setContentText("Connected to $deviceName ($host). Hardware reminders active.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(9001, builder.build())
    }

    /**
     * Posts an alert notification when the smart pill box disconnects.
     */
    fun showDeviceDisconnectedNotification() {
        val builder = NotificationCompat.Builder(context, CHANNEL_DEVICE_STATUS)
            .setSmallIcon(R.drawable.ic_notification_pill)
            .setContentTitle("⚠️ Smart Pill Box Disconnected")
            .setContentText("Check Wi-Fi and device IP. Scheduled reminders will still ring on your phone.")
            .setStyle(NotificationCompat.BigTextStyle().bigText("Smart pill box is offline. Please check your Wi-Fi connection and IP address. Medicine reminders will still ring on this phone."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(9002, builder.build())
    }
}
