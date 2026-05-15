package com.example.gramawastetracker.data.model

import java.util.UUID

data class BlackspotReport(
    val id: String = UUID.randomUUID().toString(),
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val photoUrl: String = "",
    val description: String = "",
    val reportedBy: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "pending"
)
