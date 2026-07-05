package com.example.data.model

data class BatteryInfo(
    val level: Int = 100,
    val maxLevel: Int = 100,
    val status: String = "Unknown",
    val health: String = "Good",
    val plugged: String = "Unplugged",
    val temperature: Float = 25.0f, // in Celsius
    val voltageMs: Int = 4000, // in mV
    val technology: String = "Li-ion",
    val currentNowmA: Int = 0, // mA (negative for discharge, positive for charge)
    val totalCapacitymAh: Int = 4500, // standard assumption
    val chargeTimeRemainingMinutes: Long = -1 // -1 means unknown or not charging
) {
    val percentage: Int
        get() = if (maxLevel > 0) (level * 100) / maxLevel else 0

    val voltageVolts: Float
        get() = voltageMs / 1000f

    val wattRate: Float
        get() = (voltageVolts * Math.abs(currentNowmA)) / 1000f

    val isCharging: Boolean
        get() = status == "Charging" || status == "Full"
}
