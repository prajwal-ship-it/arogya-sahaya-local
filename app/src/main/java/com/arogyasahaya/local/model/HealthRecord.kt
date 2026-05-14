package com.arogyasahaya.local.model

data class HealthRecord(
    val id: Int = 0,
    val title: String,
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)
