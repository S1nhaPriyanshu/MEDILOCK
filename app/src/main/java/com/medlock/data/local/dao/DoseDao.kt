package com.medlock.data.local.dao

import androidx.room.*
import com.medlock.data.local.entity.DoseEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for dose compliance logs and weekly report analytics.
 */
@Dao
interface DoseDao {
    @Query("SELECT * FROM dose_logs ORDER BY scheduledTime DESC")
    fun observeAllLogs(): Flow<List<DoseEntity>>

    @Query("SELECT * FROM dose_logs WHERE scheduledTime >= :startTime AND scheduledTime <= :endTime ORDER BY scheduledTime ASC")
    suspend fun getLogsBetween(startTime: Long, endTime: Long): List<DoseEntity>

    @Query("SELECT * FROM dose_logs WHERE status = :status ORDER BY scheduledTime DESC")
    suspend fun getLogsByStatus(status: String): List<DoseEntity>

    @Query("SELECT * FROM dose_logs WHERE compartment = :compartment ORDER BY scheduledTime DESC LIMIT 1")
    suspend fun getLatestDoseForCompartment(compartment: Int): DoseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDose(dose: DoseEntity): Long

    @Update
    suspend fun updateDose(dose: DoseEntity)

    @Query("DELETE FROM dose_logs WHERE id = :id")
    suspend fun deleteDoseById(id: Long)

    @Query("DELETE FROM dose_logs")
    suspend fun deleteAll()
}
