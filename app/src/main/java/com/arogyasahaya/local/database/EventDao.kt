package com.arogyasahaya.local.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("SELECT * FROM health_events ORDER BY date ASC")
    fun getAllEvents(): Flow<List<HealthEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: HealthEventEntity)

    @Delete
    suspend fun deleteEvent(event: HealthEventEntity)

    @Query("DELETE FROM health_events")
    suspend fun deleteAll()
}
