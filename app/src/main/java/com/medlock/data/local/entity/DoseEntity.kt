package com.medlock.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.medlock.domain.model.AcknowledgmentSource
import com.medlock.domain.model.AdherenceLog
import com.medlock.domain.model.DoseStatus

/**
 * Room database entity storing historical dose events (taken, missed, or pending).
 */
@Entity(tableName = "dose_logs")
data class DoseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val medicineId: Long = 0,
    val medicineName: String,
    val dosage: String,
    val compartment: Int,
    val scheduledTime: Long,
    val recordedTime: Long = System.currentTimeMillis(),
    val status: String = DoseStatus.PENDING.name,
    val acknowledgedBy: String = AcknowledgmentSource.HARDWARE_BUTTON.name
) {
    fun toDomainModel(): AdherenceLog {
        val parsedStatus = try {
            DoseStatus.valueOf(status)
        } catch (_: Exception) {
            DoseStatus.PENDING
        }
        val parsedSource = try {
            AcknowledgmentSource.valueOf(acknowledgedBy)
        } catch (_: Exception) {
            AcknowledgmentSource.HARDWARE_BUTTON
        }
        return AdherenceLog(
            id = id,
            medicineId = medicineId,
            medicineName = medicineName,
            dosage = dosage,
            compartment = compartment,
            scheduledTime = scheduledTime,
            recordedTime = recordedTime,
            status = parsedStatus,
            acknowledgedBy = parsedSource
        )
    }

    companion object {
        fun fromDomainModel(log: AdherenceLog): DoseEntity {
            return DoseEntity(
                id = log.id,
                medicineId = log.medicineId,
                medicineName = log.medicineName,
                dosage = log.dosage,
                compartment = log.compartment,
                scheduledTime = log.scheduledTime,
                recordedTime = log.recordedTime,
                status = log.status.name,
                acknowledgedBy = log.acknowledgedBy.name
            )
        }
    }
}
