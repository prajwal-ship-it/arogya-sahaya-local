package com.arogyasahaya.local.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "adherence_logs")
data class AdherenceLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val medicineId: Int,
    val medicineName: String,
    val takenAt: Long = System.currentTimeMillis()
)

@Dao
interface AdherenceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AdherenceLogEntity)

    @Query("SELECT * FROM adherence_logs ORDER BY takenAt DESC")
    fun getAllLogs(): Flow<List<AdherenceLogEntity>>
}
