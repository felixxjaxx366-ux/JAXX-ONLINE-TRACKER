package com.jaxx.onlinetracker.util

import android.Manifest
import android.annotation.SuppressLint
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
import com.jaxx.onlinetracker.MainActivity
import com.jaxx.onlinetracker.R
import com.jaxx.onlinetracker.data.model.AppPreferencesEntity
import java.util.Calendar

object NotificationHelper {

    const val CHANNEL_ID = "jaxx_observed_activity"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = context.getString(R.string.notification_channel_desc)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun isListenerEnabled(context: Context): Boolean {
        val enabledPackages = NotificationManagerCompat.getEnabledListenerPackages(context)
        return enabledPackages.contains(context.packageName)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    private fun isWithinQuietHours(prefs: AppPreferencesEntity): Boolean {
        if (!prefs.quietHoursEnabled) return false
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val start = prefs.quietStartHour
        val end = prefs.quietEndHour
        return if (start <= end) {
            hour in start until end
        } else {
            hour >= start || hour < end
        }
    }

    fun showObservedEventNotification(
        context: Context,
        prefs: AppPreferencesEntity,
        contactName: String,
        sourceLabel: String,
        occurredAtMillis: Long
    ) {
        if (!prefs.localNotificationsEnabled) return
        if (isWithinQuietHours(prefs)) return
        if (!hasNotificationPermission(context)) return

        ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pendingIntent = PendingIntent.getActivity(context, 0, openIntent, pendingFlags)

        val timeText = DateTimeUtils.formatTime(occurredAtMillis)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Atividade observada: $contactName")
            .setContentText("$sourceLabel às $timeText")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationId = ((contactName.hashCode() and 0x7FFF) + (occurredAtMillis % 1000).toInt())
        postSafely(context, notificationId, notification)
    }

    @SuppressLint("MissingPermission")
    private fun postSafely(context: Context, id: Int, notification: android.app.Notification) {
        if (!hasNotificationPermission(context)) return
        runCatching {
            NotificationManagerCompat.from(context).notify(id, notification)
        }
    }
}
