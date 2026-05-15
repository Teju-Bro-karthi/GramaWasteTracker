package com.example.gramawastetracker.data.model

data class TractorLocation(
    val id: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val route: String = "",
    val nextStreet: String = "",
    val speed: Float = 0f
)
