package com.medlock.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.util.Log
import com.medlock.data.local.MedlockDatabase
import com.medlock.data.remote.ESP8266CommunicationService
import com.medlock.data.remote.FirestoreSyncService
import com.medlock.data.repository.MedicationRepositoryImpl
import com.medlock.domain.usecase.AcknowledgeDoseUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * BroadcastReceiver triggered by AlarmManager at the exact scheduled medication dose time.
 * Coordinates audio-visual alarms on the hardware box and mobile notifications.
 */
class DoseAlarmReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "DoseAlarmReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "MEDLOCK:DoseAlarmWakeLock"
        )
        wakeLock.acquire(10 * 1000L) // 10 seconds timeout

        try {
            when (action) {
                Intent.ACTION_BOOT_COMPLETED -> {
                    Log.d(TAG, "Device rebooted. Rescheduling all active medication alarms.")
                    rescheduleAlarmsOnBoot(context)
                }
                NotificationHelper.ACTION_ACK_FROM_NOTIFICATION -> {
                    val medName = intent.getStringExtra(NotificationHelper.EXTRA_MEDICINE_NAME) ?: "Medicine"
                    val dosage = intent.getStringExtra(NotificationHelper.EXTRA_DOSAGE) ?: ""
                    val compartment = intent.getIntExtra(NotificationHelper.EXTRA_COMPARTMENT, 1)
                    val scheduledTime = intent.getLongExtra(NotificationHelper.EXTRA_SCHEDULED_TIME, System.currentTimeMillis())

                    Log.d(TAG, "Dose acknowledged from notification banner: $medName (Comp $compartment)")
                    handleAcknowledgeDose(context, medName, dosage, compartment, scheduledTime)
                }
                else -> {
                    val medName = intent.getStringExtra(NotificationHelper.EXTRA_MEDICINE_NAME) ?: "Medicine"
                    val dosage = intent.getStringExtra(NotificationHelper.EXTRA_DOSAGE) ?: ""
                    val compartment = intent.getIntExtra(NotificationHelper.EXTRA_COMPARTMENT, 1)
                    val scheduledTime = intent.getLongExtra(NotificationHelper.EXTRA_SCHEDULED_TIME, System.currentTimeMillis())

                    Log.i(TAG, "Triggering exact dose alarm: $medName ($dosage) for Compartment $compartment")

                    // 1. Post high priority heads-up mobile notification
                    val notificationHelper = NotificationHelper(context)
                    notificationHelper.showDoseNotification(
                        notificationId = compartment,
                        medicineName = medName,
                        dosage = dosage,
                        compartment = compartment,
                        scheduledTime = scheduledTime
                    )

                    // 2. Command ESP8266 to sound buzzer, light compartment LED & write to 16x2 LCD
                    CoroutineScope(Dispatchers.IO).launch {
                        val espService = ESP8266CommunicationService()
                        espService.sendCompartmentTrigger(compartment, medName, dosage)
                    }
                }
            }
        } finally {
            if (wakeLock.isHeld) {
                wakeLock.release()
            }
        }
    }

    private fun handleAcknowledgeDose(
        context: Context,
        medicineName: String,
        dosage: String,
        compartment: Int,
        scheduledTime: Long
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            val db = MedlockDatabase.getInstance(context)
            val repo = MedicationRepositoryImpl(
                medicineDao = db.medicineDao(),
                doseDao = db.doseDao(),
                firestoreSyncService = FirestoreSyncService(),
                esp8266Service = ESP8266CommunicationService()
            )
            val useCase = AcknowledgeDoseUseCase(repo)
            useCase.execute(
                medicineName = medicineName,
                dosage = dosage,
                compartment = compartment,
                scheduledTime = scheduledTime
            )
        }
    }

    private fun rescheduleAlarmsOnBoot(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            val db = MedlockDatabase.getInstance(context)
            val medicines = db.medicineDao().getAllMedicines()
            val scheduler = DoseReminderScheduler(context)
            medicines.forEach { entity ->
                val med = entity.toDomainModel()
                med.scheduleTimes.forEachIndexed { index, timeStr ->
                    val parts = timeStr.split(":")
                    if (parts.size == 2) {
                        val hour = parts[0].toIntOrNull() ?: 8
                        val minute = parts[1].toIntOrNull() ?: 0
                        scheduler.scheduleExactReminder(
                            requestCode = (med.id * 100 + index).toInt(),
                            medicine = med,
                            hour = hour,
                            minute = minute
                        )
                    }
                }
            }
        }
    }
}
