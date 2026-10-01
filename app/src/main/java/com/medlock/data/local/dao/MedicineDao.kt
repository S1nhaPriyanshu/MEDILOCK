package com.medlock.data.local.dao

import androidx.room.*
import com.medlock.data.local.entity.MedicineEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for medicine records in Room database.
 */
@Dao
interface MedicineDao {
    @Query("SELECT * FROM medicines ORDER BY compartmentNumber ASC")
    fun observeAllMedicines(): Flow<List<MedicineEntity>>

    @Query("SELECT * FROM medicines ORDER BY compartmentNumber ASC")
    suspend fun getAllMedicines(): List<MedicineEntity>

    @Query("SELECT * FROM medicines WHERE id = :id LIMIT 1")
    suspend fun getMedicineById(id: Long): MedicineEntity?

    @Query("SELECT * FROM medicines WHERE compartmentNumber = :compartment LIMIT 1")
    suspend fun getMedicineByCompartment(compartment: Int): MedicineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: MedicineEntity): Long

    @Update
    suspend fun updateMedicine(medicine: MedicineEntity)

    @Query("DELETE FROM medicines WHERE id = :id")
    suspend fun deleteMedicineById(id: Long)

    @Query("DELETE FROM medicines")
    suspend fun deleteAll()
}
