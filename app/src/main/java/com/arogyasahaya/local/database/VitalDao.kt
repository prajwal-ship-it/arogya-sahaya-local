package com.arogyasahaya.local.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface VitalDao {
    @Query("SELECT * FROM vital_logs ORDER BY recordedAt DESC")
    fun getAllVitalLogs(): Flow<List<VitalLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVitalLog(vitalLog: VitalLogEntity)

    @Delete
    suspend fun deleteVitalLog(vitalLog: VitalLogEntity)
}
