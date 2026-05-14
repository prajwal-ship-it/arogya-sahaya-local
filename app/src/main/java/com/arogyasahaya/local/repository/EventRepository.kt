package com.arogyasahaya.local.repository

import com.arogyasahaya.local.database.EventDao
import com.arogyasahaya.local.database.HealthEventEntity
import kotlinx.coroutines.flow.Flow

class EventRepository(private val eventDao: EventDao) {
    val allEvents: Flow<List<HealthEventEntity>> = eventDao.getAllEvents()

    suspend fun insert(event: HealthEventEntity) {
        eventDao.insertEvent(event)
    }

    suspend fun delete(event: HealthEventEntity) {
        eventDao.deleteEvent(event)
    }
}
