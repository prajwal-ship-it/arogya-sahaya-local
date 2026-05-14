package com.arogyasahaya.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MedicineEntity::class, 
        VitalLogEntity::class, 
        UserProfileEntity::class,
        AdherenceLogEntity::class,
        HealthEventEntity::class
    ], 
    version = 6, // Incremented version to ensure clean state after Auth implementation
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun medicineDao(): MedicineDao
    abstract fun vitalDao(): VitalDao
    abstract fun userDao(): UserDao
    abstract fun adherenceDao(): AdherenceDao
    abstract fun eventDao(): EventDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "arogya_sahaya_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
