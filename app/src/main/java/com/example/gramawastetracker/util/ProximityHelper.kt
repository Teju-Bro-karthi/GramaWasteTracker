package com.example.gramawastetracker.util

import android.location.Location

object ProximityHelper {

    private const val ARRIVAL_RADIUS_METERS = 500.0
    private const val WARNING_RADIUS_METERS = 1000.0

    fun distanceBetween(
        lat1: Double, lng1: Double,
        lat2: Double, lng2: Double
    ): Float {
        val results = FloatArray(1)
        Location.distanceBetween(lat1, lng1, lat2, lng2, results)
        return results[0]
    }

    fun isArriving(tractorLat: Double, tractorLng: Double, userLat: Double, userLng: Double): Boolean {
        val distance = distanceBetween(tractorLat, tractorLng, userLat, userLng)
        return distance <= ARRIVAL_RADIUS_METERS
    }

    fun isNearby(tractorLat: Double, tractorLng: Double, userLat: Double, userLng: Double): Boolean {
        val distance = distanceBetween(tractorLat, tractorLng, userLat, userLng)
        return distance <= WARNING_RADIUS_METERS
    }

    fun getArrivalMinutes(distanceMeters: Float): Int {
        if (distanceMeters <= 0) return 0
        val avgSpeedKmph = 15.0
        val hours = distanceMeters / 1000.0 / avgSpeedKmph
        return (hours * 60).toInt().coerceAtLeast(1)
    }
}
