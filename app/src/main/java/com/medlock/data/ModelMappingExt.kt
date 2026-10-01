package com.medlock.data

import com.medlock.data.local.entity.DoseEntity
import com.medlock.data.local.entity.MedicineEntity
import com.medlock.domain.model.AdherenceLog
import com.medlock.domain.model.Medicine

/**
 * Data model mapping extension functions.
 * Modeled after Google's official Android Architecture Samples.
 *
 * Provides bidirectional transformations between:
 * - Local Database Entities (MedicineEntity, DoseEntity)
 * - Domain Models (Medicine, AdherenceLog)
 */

// Medicine mappings
fun Medicine.toLocal(): MedicineEntity = MedicineEntity.fromDomainModel(this)

fun List<Medicine>.toLocal(): List<MedicineEntity> = map(Medicine::toLocal)

fun MedicineEntity.toExternal(): Medicine = toDomainModel()

@JvmName("medicineEntityToExternal")
fun List<MedicineEntity>.toExternal(): List<Medicine> = map(MedicineEntity::toExternal)

// Dose / AdherenceLog mappings
fun AdherenceLog.toLocal(): DoseEntity = DoseEntity.fromDomainModel(this)

@JvmName("adherenceLogToLocal")
fun List<AdherenceLog>.toLocal(): List<DoseEntity> = map(AdherenceLog::toLocal)

fun DoseEntity.toExternal(): AdherenceLog = toDomainModel()

@JvmName("doseEntityToExternal")
fun List<DoseEntity>.toExternal(): List<AdherenceLog> = map(DoseEntity::toExternal)
