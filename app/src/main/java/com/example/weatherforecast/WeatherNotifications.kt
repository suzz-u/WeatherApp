package com.example.weatherforecast

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalTime
import java.util.concurrent.TimeUnit

object WeatherNotifications {
    private const val CHANNEL_ID = "daily_forecast"
    private const val WORK_NAME = "daily_weather"
    private const val PREF_TIME = "notify_minutes"
    private const val PREF_ON = "notify_enabled"
    const val DEFAULT_TIME = 7 * 60

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences("weather", Context.MODE_PRIVATE)
            .getBoolean(PREF_ON, false)

    fun enable(context: Context) {
        context.getSharedPreferences("weather", Context.MODE_PRIVATE)
            .edit().putBoolean(PREF_ON, true).apply()
        schedule(context)
    }

    fun disable(context: Context) {
        context.getSharedPreferences("weather", Context.MODE_PRIVATE)
            .edit().putBoolean(PREF_ON, false).apply()
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "毎日の天気",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "朝に今日の天気を知らせます"
        }
        manager.createNotificationChannel(channel)
    }

    fun schedule(context: Context) {
        ensureChannel(context)
        val request = PeriodicWorkRequestBuilder<WeatherUpdateWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(minutesUntil(context), TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    // Minutes after midnight at which the morning notification is sent.
    fun notifyTime(context: Context): Int =
        context.getSharedPreferences("weather", Context.MODE_PRIVATE)
            .getInt(PREF_TIME, DEFAULT_TIME)

    fun setNotifyTime(context: Context, minutes: Int) {
        val wrapped = ((minutes % (24 * 60)) + 24 * 60) % (24 * 60)
        context.getSharedPreferences("weather", Context.MODE_PRIVATE)
            .edit().putInt(PREF_TIME, wrapped).apply()
        if (isEnabled(context)) schedule(context)
    }

    fun notify(context: Context, title: String, body: String) {
        val allowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        if (!allowed) return

        ensureChannel(context)
        val intent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(intent)
            .setAutoCancel(true)
            .build()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.notify(1, notification)
    }

    private fun minutesUntil(context: Context): Long {
        val now = LocalTime.now()
        val minutes = notifyTime(context)
        val morning = LocalTime.of(minutes / 60, minutes % 60)
        val until = Duration.between(now, morning).toMinutes()
        return if (until < 0) until + 24 * 60 else until
    }
}
