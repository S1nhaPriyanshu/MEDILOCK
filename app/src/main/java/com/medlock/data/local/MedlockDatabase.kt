package com.medlock.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.medlock.data.local.dao.DoseDao
import com.medlock.data.local.dao.MedicineDao
import com.medlock.data.local.entity.DoseEntity
import com.medlock.data.local.entity.MedicineEntity

/**
 * Unified Room Database for MEDLOCK application.
 * Contains medicines inventory and historical adherence logs.
 */
@Database(
    entities = [MedicineEntity::class, DoseEntity::class],
    version = 2,
    exportSchema = false
)
abstract class MedlockDatabase : RoomDatabase() {
    abstract fun medicineDao(): MedicineDao
    abstract fun doseDao(): DoseDao

    companion object {
        private const val DATABASE_NAME = "medlock.db"

        @Volatile
        private var INSTANCE: MedlockDatabase? = null

        fun getInstance(context: Context): MedlockDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MedlockDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }

        /**
         * Migration 1 -> 2: Ensures schema integrity with scheduleTimesCsv, instructions,
         * and the complete dose_logs table.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS dose_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        medicineId INTEGER NOT NULL DEFAULT 0,
                        medicineName TEXT NOT NULL,
                        dosage TEXT NOT NULL,
                        compartment INTEGER NOT NULL DEFAULT 1,
                        scheduledTime INTEGER NOT NULL DEFAULT 0,
                        recordedTime INTEGER NOT NULL DEFAULT 0,
                        status TEXT NOT NULL,
                        acknowledgedBy TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }
    }
}
