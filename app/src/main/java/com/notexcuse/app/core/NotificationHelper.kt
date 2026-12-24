package com.notexcuse.app.core

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.notexcuse.app.MainActivity

class NotificationHelper(private val context: Context) {

    fun createChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return

        val monitor = NotificationChannel(
            Constants.NOTIFICATION_CHANNEL_MONITOR,
            context.getString(R.string.notification_channel_monitor),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Persistent status while NOT EXCUSE enforces your daily app limits."
            setShowBadge(false)
        }

        val alerts = NotificationChannel(
            Constants.NOTIFICATION_CHANNEL_ALERTS,
            context.getString(R.string.notification_channel_alerts),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Daily limit locks, 5-minute emergency warnings, and security alerts."
        }

        val friday = NotificationChannel(
            Constants.NOTIFICATION_CHANNEL_FRIDAY,
            context.getString(R.string.notification_channel_friday),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Weekly Friday reminders to review your daily app limits."
        }

        nm.createNotificationChannels(listOf(monitor, alerts, friday))
    }

    fun buildMonitorNotification(summaryText: String): Notification {
        val pending = openAppPendingIntent(0)
        return NotificationCompat.Builder(context, Constants.NOTIFICATION_CHANNEL_MONITOR)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle(Constants.APP_NAME)
            .setContentText(summaryText)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(pending)
            .build()
    }

    fun updateMonitorNotification(summaryText: String) {
        if (!canPostNotifications()) return
        runCatching {
            NotificationManagerCompat.from(context)
                .notify(Constants.NOTIFICATION_ID_MONITOR, buildMonitorNotification(summaryText))
        }
    }

    fun postEmergencyWarning(appName: String, remainingText: String) {
        if (!canPostNotifications()) return
        val id = 2000 + (appName.hashCode() and 0x0FFF)
        val notification = NotificationCompat.Builder(context, Constants.NOTIFICATION_CHANNEL_ALERTS)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("$appName • Emergency Warning")
            .setContentText("${Constants.EMERGENCY_WARNING_MESSAGE} ($remainingText left)")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(id))
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(id, notification) }
    }

    fun postAppLocked(appName: String, reason: String) {
        if (!canPostNotifications()) return
        val id = 3000 + (appName.hashCode() and 0x0FFF)
        val notification = NotificationCompat.Builder(context, Constants.NOTIFICATION_CHANNEL_ALERTS)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("$appName is Locked")
            .setContentText(reason)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(id))
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(id, notification) }
    }

    fun postFridayReminder() {
        if (!canPostNotifications()) return
        val notification = NotificationCompat.Builder(context, Constants.NOTIFICATION_CHANNEL_FRIDAY)
            .setSmallIcon(android.R.drawable.ic_menu_today)
            .setContentTitle("Friday Review Day")
            .setContentText("You may change each configured app's daily limit once today.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(Constants.NOTIFICATION_ID_FRIDAY))
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(Constants.NOTIFICATION_ID_FRIDAY, notification)
        }
    }

    fun postSecurityAlert(title: String, message: String) {
        if (!canPostNotifications()) return
        val notification = NotificationCompat.Builder(context, Constants.NOTIFICATION_CHANNEL_ALERTS)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(Constants.NOTIFICATION_ID_TAMPER))
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(Constants.NOTIFICATION_ID_TAMPER, notification)
        }
    }

    private fun canPostNotifications(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    private fun openAppPendingIntent(requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
