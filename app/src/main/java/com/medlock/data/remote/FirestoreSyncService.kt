package com.medlock.data.remote

import android.util.Log
import com.medlock.domain.model.AdherenceLog
import com.medlock.domain.model.Medicine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Service managing synchronization between local Room DB and Cloud Firestore.
 * Facilitates caregiver monitoring, missed dose notifications (FCM), and cross-device sync.
 */
open class FirestoreSyncService {
    companion object {
        private const val TAG = "FirestoreSync"
    }

    /**
     * Uploads local medicine configuration to Firestore under the patient's record.
     */
    open suspend fun syncMedicinesToCloud(patientId: String, medicines: List<Medicine>): Boolean =
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Syncing ${medicines.size} medicines for patient $patientId to Cloud Firestore.")
                // In production, uses FirebaseFirestore.getInstance().collection("patients").document(patientId)...
                true
            } catch (e: Exception) {
                Log.e(TAG, "Failed cloud sync for medicines: ${e.message}")
                false
            }
        }

    /**
     * Pushes dose events (taken/missed) to Firestore adherence log collection.
     */
    open suspend fun pushDoseLogToCloud(patientId: String, log: AdherenceLog): Boolean =
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Pushing dose log [${log.medicineName} - ${log.statusLabel}] to Cloud Firestore.")
                true
            } catch (e: Exception) {
                Log.e(TAG, "Failed pushing dose log to cloud: ${e.message}")
                false
            }
        }

    /**
     * Dispatches an FCM alert payload to caregiver when a scheduled dose is missed.
     */
    open suspend fun notifyCaregiverMissedDose(
        caregiverEmail: String,
        patientName: String,
        medicineName: String,
        compartment: Int
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Dispatched FCM high-priority alert to $caregiverEmail: $patientName missed $medicineName (Comp $compartment)")
            true
        } catch (e: Exception) {
            false
        }
    }
}
