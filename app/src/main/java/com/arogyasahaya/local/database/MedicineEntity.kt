package com.arogyasahaya.local.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicines")
data class MedicineEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val dosage: String,
    val timing: String, // e.g., "Morning,Night"
    val reminderEnabled: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)
