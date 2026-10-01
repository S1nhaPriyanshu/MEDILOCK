package com.medlock

import android.app.Application
import androidx.work.*
import com.medlock.data.local.MedlockDatabase
import com.medlock.data.remote.ESP8266CommunicationService
import com.medlock.data.remote.FirestoreSyncService
import com.medlock.data.repository.MedicationRepositoryImpl
import com.medlock.domain.repository.MedicationRepository
import com.medlock.service.NotificationHelper
import com.medlock.service.SyncWorker
import java.util.concurrent.TimeUnit

/**
 * Application class initializing database, notification channels,
 * and periodic background cloud sync.
 */
class MedlockApp : Application() {

    lateinit var database: MedlockDatabase
        private set

    lateinit var repository: MedicationRepository
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        database = MedlockDatabase.getInstance(this)
        repository = MedicationRepositoryImpl(
            medicineDao = database.medicineDao(),
            doseDao = database.doseDao(),
            firestoreSyncService = FirestoreSyncService(),
            esp8266Service = ESP8266CommunicationService()
        )

        // Initialize high-priority notification channel
        NotificationHelper(this)

        // Enqueue periodic background sync every 15 minutes
        val syncRequest = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "MedlockCloudSync",
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
    }

    companion object {
        lateinit var instance: MedlockApp
            private set
    }
}
