package com.arogyasahaya.local.model

data class HealthEvent(
    val id: Int,
    val name: String,
    val date: String, // format "yyyy-MM-dd"
    val time: String,
    val location: String,
    val category: String, // e.g. "EYE CHECKUP", "BP CHECKUP"
    val description: String,
    val lat: Double? = null,
    val lng: Double? = null,
    val isHighlighted: Boolean = false
)
