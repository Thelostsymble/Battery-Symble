package com.example.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.data.database.AppDatabase
import com.example.data.database.BatteryRecord
import com.example.data.preferences.BatterySettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BatteryReceiver(
    private val onBatteryChanged: ((BatteryRecord) -> Unit)? = null
) : BroadcastReceiver() {

    private val scope = CoroutineScope(Dispatchers.IO)

    companion object {
        private const val CHANNEL_ID = "thermal_alerts_channel"
        private const val NOTIFICATION_ID = 101
        private var lastSavedTime = 0L
        private const val SAVE_INTERVAL_MS = 60_000 // limit database logs to once a minute
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BATTERY_CHANGED) {
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            val temperatureTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
            val temperature = temperatureTenths / 10.0f
            val voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)
            val statusInt = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val healthInt = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)

            val percentage = if (level >= 0 && scale > 0) (level * 100) / scale else 0
            val isCharging = statusInt == BatteryManager.BATTERY_STATUS_CHARGING ||
                    statusInt == BatteryManager.BATTERY_STATUS_FULL

            val statusStr = getStatusString(statusInt)
            val healthStr = getHealthString(healthInt)

            val record = BatteryRecord(
                timestamp = System.currentTimeMillis(),
                level = percentage,
                temperature = temperature,
                voltage = voltage,
                isCharging = isCharging,
                status = statusStr
            )

            // Notify dynamic UI observers
            onBatteryChanged?.invoke(record)

            // Save to database periodically
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastSavedTime >= SAVE_INTERVAL_MS) {
                lastSavedTime = currentTime
                scope.launch {
                    try {
                        val db = AppDatabase.getDatabase(context)
                        db.batteryRecordDao().insertRecord(record)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }

            // Check thermal thresholds and dispatch alerts
            scope.launch {
                val settings = BatterySettings(context)
                val threshold = settings.thermalAlertThreshold.first()
                if (temperature >= threshold) {
                    showThermalNotification(
                        context, 
                        temperature, 
                        "CRITICAL THERMAL ALERT: Battery is running hot at ${temperature}°C. Tap to cool down or optimize."
                    )
                } else if (percentage <= 15 && !isCharging) {
                    showThermalNotification(
                        context,
                        temperature,
                        "LOW BATTERY ALERT: Battery is down to ${percentage}%. Enable low power scheduler."
                    )
                }
            }
        }
    }

    private fun showThermalNotification(context: Context, temperature: Float, message: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Battery Alerts & Anomalies",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Urgent notifications for thermal alerts, rapid discharge, and battery anomalies."
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Battery Anomaly Detected")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun getStatusString(status: Int): String {
        return when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
            else -> "Unknown"
        }
    }

    private fun getHealthString(health: Int): String {
        return when (health) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            6 -> "Failure"
            else -> "Good"
        }
    }
}
