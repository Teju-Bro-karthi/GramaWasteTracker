package com.example.gramawastetracker.service

import android.content.Context
import android.location.Address
import android.location.Geocoder
import java.util.Locale

object GeocoderHelper {
    fun getStreetName(context: Context, latitude: Double, longitude: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)
            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                address.thoroughfare
                    ?: address.subThoroughfare
                    ?: address.locality
                    ?: address.featureName
                    ?: "Unknown Road"
            } else {
                "Village Road"
            }
        } catch (e: Exception) {
            "Village Road"
        }
    }

    fun getFullAddress(context: Context, latitude: Double, longitude: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)
            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                address.getAddressLine(0) ?: "Unknown Location"
            } else {
                "Unknown Location"
            }
        } catch (e: Exception) {
            "Unknown Location"
        }
    }
}
