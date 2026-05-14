package com.arogyasahaya.local.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "health_events")
data class HealthEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val date: String,
    val time: String,
    val location: String,
    val category: String,
    val description: String,
    val lat: Double? = null,
    val lng: Double? = null
)
