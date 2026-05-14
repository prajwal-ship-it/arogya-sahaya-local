package com.arogyasahaya.local.repository

import com.arogyasahaya.local.database.MedicineDao
import com.arogyasahaya.local.database.MedicineEntity
import kotlinx.coroutines.flow.Flow

class MedicineRepository(private val medicineDao: MedicineDao) {
    val allMedicines: Flow<List<MedicineEntity>> = medicineDao.getAllMedicines()

    suspend fun insert(medicine: MedicineEntity) {
        medicineDao.insertMedicine(medicine)
    }

    suspend fun delete(medicine: MedicineEntity) {
        medicineDao.deleteMedicine(medicine)
    }
}
