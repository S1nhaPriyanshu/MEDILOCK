package com.medlock.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.medlock.domain.model.Medicine

/**
 * Room database entity storing medication configuration.
 */
@Entity(tableName = "medicines")
data class MedicineEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val medicineName: String,
    val dosage: String,
    val compartmentNumber: Int,
    val frequency: String,
    val scheduleTimesCsv: String = "",
    val instructions: String = ""
) {
    fun toDomainModel(): Medicine {
        val times = if (scheduleTimesCsv.isBlank()) emptyList() else scheduleTimesCsv.split(",")
        return Medicine(
            id = id,
            medicineName = medicineName,
            dosage = dosage,
            compartmentNumber = compartmentNumber,
            frequency = frequency,
            scheduleTimes = times,
            instructions = instructions
        )
    }

    companion object {
        fun fromDomainModel(medicine: Medicine): MedicineEntity {
            return MedicineEntity(
                id = medicine.id,
                medicineName = medicine.medicineName,
                dosage = medicine.dosage,
                compartmentNumber = medicine.compartmentNumber,
                frequency = medicine.frequency,
                scheduleTimesCsv = medicine.scheduleTimes.joinToString(","),
                instructions = medicine.instructions
            )
        }
    }
}
