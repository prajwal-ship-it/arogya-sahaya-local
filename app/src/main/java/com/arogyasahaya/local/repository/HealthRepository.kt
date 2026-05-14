package com.arogyasahaya.local.repository

import com.arogyasahaya.local.database.HealthRecordDao
import com.arogyasahaya.local.database.HealthRecordEntity
import kotlinx.coroutines.flow.Flow

class HealthRepository(private val healthRecordDao: HealthRecordDao) {
    val allRecords: Flow<List<HealthRecordEntity>> = healthRecordDao.getAllRecords()

    suspend fun insert(record: HealthRecordEntity) {
        healthRecordDao.insertRecord(record)
    }

    suspend fun delete(id: Int) {
        healthRecordDao.deleteRecordById(id)
    }
}
