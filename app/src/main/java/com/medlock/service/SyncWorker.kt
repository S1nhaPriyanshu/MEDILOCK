package com.medlock.service

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.medlock.data.local.MedlockDatabase
import com.medlock.data.remote.ESP8266CommunicationService
import com.medlock.data.remote.FirestoreSyncService
import com.medlock.data.repository.MedicationRepositoryImpl

/**
 * WorkManager worker executing periodic background sync with Cloud Firestore
 * and health check for ESP8266 Wi-Fi connectivity.
 */
class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        Log.d("SyncWorker", "Executing periodic sync with cloud backend.")
        return try {
            val db = MedlockDatabase.getInstance(applicationContext)
            val repo = MedicationRepositoryImpl(
                medicineDao = db.medicineDao(),
                doseDao = db.doseDao(),
                firestoreSyncService = FirestoreSyncService(),
                esp8266Service = ESP8266CommunicationService()
            )
            repo.syncWithCloud()
            Result.success()
        } catch (e: Exception) {
            Log.e("SyncWorker", "Periodic sync failed: ${e.message}")
            Result.retry()
        }
    }
}
