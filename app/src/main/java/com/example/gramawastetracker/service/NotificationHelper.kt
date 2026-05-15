package com.example.gramawastetracker.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import com.example.gramawastetracker.MainActivity

object NotificationHelper {
    const val CHANNEL_TRACKING = "tractor_tracking"
    const val CHANNEL_ALERT = "tractor_alert"
    const val NOTIFICATION_ID_TRACKING = 1
    const val NOTIFICATION_ID_ALERT = 2

    @RequiresApi(Build.VERSION_CODES.O)
    fun createNotificationChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val trackingChannel = NotificationChannel(
            CHANNEL_TRACKING,
            "Tractor Tracking",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows tractor tracking status"
            setShowBadge(false)
        }

        val alertChannel = NotificationChannel(
            CHANNEL_ALERT,
            "Tractor Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerts when tractor is nearby"
        }

        manager.createNotificationChannel(trackingChannel)
        manager.createNotificationChannel(alertChannel)
    }

    fun buildTrackingNotification(
        context: Context,
        streetName: String
    ): NotificationCompat.Builder {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, CHANNEL_TRACKING)
            .setContentTitle("Tractor Tracking Active")
            .setContentText("Current location: $streetName")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
    }

    fun buildArrivalAlert(
        context: Context,
        message: String
    ): NotificationCompat.Builder {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 1, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, CHANNEL_ALERT)
            .setContentTitle("Tractor Arriving!")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
    }
}
