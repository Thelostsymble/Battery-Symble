package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.widget.RemoteViews
import com.example.R

class BatteryAppWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.battery_widget)

            // Dynamic instant fetch of the last battery broadcast
            val batteryStatus: Intent? = context.registerReceiver(
                null,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            )

            if (batteryStatus != null) {
                val level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                val temperatureTenths = batteryStatus.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
                val statusInt = batteryStatus.getIntExtra(BatteryManager.EXTRA_STATUS, -1)

                val percentage = if (level >= 0 && scale > 0) (level * 100) / scale else 0
                val temperature = temperatureTenths / 10.0f
                val isCharging = statusInt == BatteryManager.BATTERY_STATUS_CHARGING ||
                        statusInt == BatteryManager.BATTERY_STATUS_FULL

                val statusStr = when (statusInt) {
                    BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
                    BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
                    BatteryManager.BATTERY_STATUS_FULL -> "Full"
                    BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
                    else -> "Active"
                }

                views.setTextViewText(R.id.widget_level, "$percentage%")
                views.setTextViewText(R.id.widget_temperature, "${String.format("%.1f", temperature)}°C")
                views.setTextViewText(R.id.widget_status, statusStr)
                views.setProgressBar(R.id.widget_progress, 100, percentage, false)

                // Choose a progress tint depending on state
                val progressTint = if (isCharging) {
                    0xFF00E676.toInt() // Vibrant green
                } else if (percentage <= 20) {
                    0xFFFF1744.toInt() // Warning Red
                } else {
                    0xFF00B0FF.toInt() // Sleek Blue
                }
                
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                    views.setColorStateList(R.id.widget_progress, "setProgressTintList", android.content.res.ColorStateList.valueOf(progressTint))
                }
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
