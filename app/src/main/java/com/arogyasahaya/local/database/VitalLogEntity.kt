package com.arogyasahaya.local.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vital_logs")
data class VitalLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val systolic: Int,
    val diastolic: Int,
    val heartRate: Int,
    val glucoseLevel: Float?,
    val recordedAt: Long = System.currentTimeMillis()
)
