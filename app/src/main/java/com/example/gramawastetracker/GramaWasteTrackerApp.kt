package com.example.gramawastetracker

import android.app.Application
import com.example.gramawastetracker.service.NotificationHelper

class GramaWasteTrackerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannels(this)
    }
}
