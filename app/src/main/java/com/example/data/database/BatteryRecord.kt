package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "battery_records")
data class BatteryRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val level: Int,
    val temperature: Float, // in Celsius
    val voltage: Int, // in mV
    val isCharging: Boolean,
    val status: String
)
