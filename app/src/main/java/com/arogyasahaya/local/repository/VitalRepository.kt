package com.arogyasahaya.local.repository

import com.arogyasahaya.local.database.VitalDao
import com.arogyasahaya.local.database.VitalLogEntity
import kotlinx.coroutines.flow.Flow

class VitalRepository(private val vitalDao: VitalDao) {
    val allVitalLogs: Flow<List<VitalLogEntity>> = vitalDao.getAllVitalLogs()

    suspend fun insert(vitalLog: VitalLogEntity) {
        vitalDao.insertVitalLog(vitalLog)
    }

    suspend fun delete(vitalLog: VitalLogEntity) {
        vitalDao.deleteVitalLog(vitalLog)
    }
}
