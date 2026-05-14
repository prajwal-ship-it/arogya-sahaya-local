package com.arogyasahaya.local.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val passwordHash: String,
    val role: String, // "user" or "admin"
    val age: Int = 0,
    val chronicConditions: String = "",
    val emergencyContact: String = ""
)
