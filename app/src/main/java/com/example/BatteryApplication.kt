package com.example

import android.app.Application
import android.content.Intent
import android.content.IntentFilter
import com.example.data.database.AppDatabase
import com.example.data.database.BatteryRecord
import com.example.data.repository.BatteryRepository
import com.example.receiver.BatteryReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BatteryApplication : Application() {

    lateinit var database: AppDatabase
    lateinit var repository: BatteryRepository
    private var batteryReceiver: BatteryReceiver? = null

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getDatabase(this)
        repository = BatteryRepository(database.batteryRecordDao())

        // Seed initial data if database is empty to show beautiful discharge graphs right away
        CoroutineScope(Dispatchers.IO).launch {
            val count = database.batteryRecordDao().getRecentRecords(1).first().size
            if (count == 0) {
                seedHistoricalData()
            }
        }

        // Register battery receiver dynamically
        batteryReceiver = BatteryReceiver()
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        registerReceiver(batteryReceiver, filter)
    }

    private suspend fun seedHistoricalData() {
        val now = System.currentTimeMillis()
        val records = mutableListOf<BatteryRecord>()
        
        // Seed 15 points representing a 24-hour discharge/recharge timeline
        val points = listOf(
            // discharge phase
            Triple(-24, 98, 28.5f),
            Triple(-22, 92, 29.1f),
            Triple(-20, 85, 30.2f),
            Triple(-18, 77, 31.0f),
            Triple(-16, 68, 29.5f),
            Triple(-14, 58, 28.0f),
            Triple(-12, 45, 32.4f), // gaming peak temp
            Triple(-10, 36, 31.2f),
            Triple(-8, 22, 28.6f),
            Triple(-6, 12, 27.5f),
            // charging phase
            Triple(-5, 20, 33.5f), // rapid charger active
            Triple(-4, 42, 35.1f),
            Triple(-3, 65, 34.0f),
            Triple(-2, 85, 31.5f),
            Triple(-1, 95, 29.2f)
        )

        for ((hourOffset, level, temp) in points) {
            records.add(
                BatteryRecord(
                    timestamp = now + (hourOffset * 3600 * 1000),
                    level = level,
                    temperature = temp,
                    voltage = 3700 + (level * 5),
                    isCharging = hourOffset >= -5,
                    status = if (hourOffset >= -5) "Charging" else "Discharging"
                )
            )
        }

        records.forEach { database.batteryRecordDao().insertRecord(it) }
    }

    override fun onTerminate() {
        super.onTerminate()
        batteryReceiver?.let {
            unregisterReceiver(it)
        }
    }
}
