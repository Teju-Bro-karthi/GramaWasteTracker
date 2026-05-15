package com.example.gramawastetracker.service

import android.Manifest
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.gramawastetracker.data.model.TractorLocation
import com.example.gramawastetracker.data.repository.AppRepository
import com.example.gramawastetracker.data.repository.LocationRepository
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TractorTrackingService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var locationRepository: LocationRepository
    private lateinit var repository: AppRepository
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private val _tractorLocation = MutableStateFlow<TractorLocation?>(null)
    val tractorLocation: StateFlow<TractorLocation?> = _tractorLocation

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate() {
        super.onCreate()
        try {
            NotificationHelper.createNotificationChannels(this)
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
            locationRepository = LocationRepository(this, fusedLocationClient)
            repository = AppRepository(this)
        } catch (e: Exception) {
            Log.e("TractorTracking", "onCreate failed", e)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            val notification = NotificationHelper.buildTrackingNotification(this, "Starting...").build()
            startForeground(NotificationHelper.NOTIFICATION_ID_TRACKING, notification)
        } catch (e: Exception) {
            Log.e("TractorTracking", "startForeground failed", e)
            stopSelf()
            return START_NOT_STICKY
        }

        serviceScope.launch {
            try {
                locationRepository.observeCurrentLocation(interval = 10000).collect @androidx.annotation.RequiresPermission(
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) { location ->
                    if (location != null) {
                        try {
                            val streetName = GeocoderHelper.getStreetName(
                                this@TractorTrackingService,
                                location.latitude,
                                location.longitude
                            )

                            val tractorLoc = TractorLocation(
                                id = "tractor_1",
                                latitude = location.latitude,
                                longitude = location.longitude,
                                timestamp = System.currentTimeMillis(),
                                route = "Main Route",
                                nextStreet = streetName,
                                speed = if (location.hasSpeed()) location.speed else 0f
                            )
                            _tractorLocation.value = tractorLoc
                            repository.updateTractorLocation(tractorLoc)

                            val notification = NotificationHelper.buildTrackingNotification(
                                this@TractorTrackingService, tractorLoc.nextStreet
                            ).build()
                            NotificationManagerCompat.from(this@TractorTrackingService)
                                .notify(NotificationHelper.NOTIFICATION_ID_TRACKING, notification)
                        } catch (e: Exception) {
                            Log.e("TractorTracking", "Location update failed", e)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("TractorTracking", "Location observation failed", e)
            }
        }

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        fun hasBackgroundLocationPermission(context: android.content.Context): Boolean {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_BACKGROUND_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        }
    }
}
