package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BatteryApplication
import com.example.data.database.BatteryRecord
import com.example.data.model.AppPowerStats
import com.example.data.model.BatteryInfo
import com.example.data.preferences.BatterySettings
import com.example.data.repository.AppPowerUsageEstimator
import com.example.receiver.BatteryReceiver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class BatteryViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val repository = (application as BatteryApplication).repository
    private val settings = BatterySettings(context)
    private val estimator = AppPowerUsageEstimator(context)

    // Live battery information
    private val _batteryInfo = MutableStateFlow(BatteryInfo())
    val batteryInfo: StateFlow<BatteryInfo> = _batteryInfo.asStateFlow()

    // App power consumption list
    private val _appStats = MutableStateFlow<List<AppPowerStats>>(emptyList())
    val appStats: StateFlow<List<AppPowerStats>> = _appStats.asStateFlow()

    // Loading & state indicators
    val isUsagePermissionGranted = MutableStateFlow(estimator.isPermissionGranted())
    val isCoolingActive = MutableStateFlow(false)
    val coolingTemperatureProgress = MutableStateFlow(0f)

    // Database record streams
    val historicalRecords: StateFlow<List<BatteryRecord>> = repository.allRecords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Persistent settings
    val lowPowerThreshold = settings.lowPowerThreshold.stateIn(viewModelScope, SharingStarted.Eagerly, 20)
    val lowPowerScheduleEnabled = settings.lowPowerScheduleEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val thermalAlertThreshold = settings.thermalAlertThreshold.stateIn(viewModelScope, SharingStarted.Eagerly, 40.0f)
    val biometricLockEnabled = settings.biometricLockEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val securityPasscode = settings.securityPasscode.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val cloudSyncEnabled = settings.cloudSyncEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val cloudAccountEmail = settings.cloudAccountEmail.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val lastSyncTime = settings.lastSyncTime.stateIn(viewModelScope, SharingStarted.Eagerly, 0L)

    // Security screen locks
    val isLocked = MutableStateFlow(false)
    val isPasscodeSetupRequired = MutableStateFlow(false)

    // Battery Broadcast Receiver
    private var batteryReceiver: BatteryReceiver? = null

    init {
        checkSecurityRequirements()
        refreshAppStats()
        startBatteryMonitoring()
    }

    private fun checkSecurityRequirements() {
        viewModelScope.launch {
            val passcode = settings.securityPasscode.first()
            val biometricEnabled = settings.biometricLockEnabled.first()
            if (biometricEnabled) {
                if (passcode.isNullOrEmpty()) {
                    isPasscodeSetupRequired.value = true
                } else {
                    isLocked.value = true
                }
            }
        }
    }

    fun setSecurityPasscode(code: String?) {
        viewModelScope.launch {
            settings.setSecurityPasscode(code)
            isPasscodeSetupRequired.value = false
            if (!code.isNullOrEmpty()) {
                isLocked.value = true
            }
        }
    }

    fun unlock(code: String): Boolean {
        val actualCode = securityPasscode.value
        return if (actualCode == code) {
            isLocked.value = false
            true
        } else {
            false
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settings.setBiometricLockEnabled(enabled)
            if (enabled && securityPasscode.value.isNullOrEmpty()) {
                isPasscodeSetupRequired.value = true
            } else if (!enabled) {
                isLocked.value = false
            }
        }
    }

    fun startBatteryMonitoring() {
        // Stop any old receiver
        stopBatteryMonitoring()

        batteryReceiver = BatteryReceiver { record ->
            // Update live flow state from the latest Broadcast
            viewModelScope.launch(Dispatchers.Main) {
                val batteryStatus: Intent? = context.registerReceiver(
                    null,
                    IntentFilter(Intent.ACTION_BATTERY_CHANGED)
                )

                if (batteryStatus != null) {
                    val level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                    val scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                    val temperatureTenths = batteryStatus.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
                    val temperature = temperatureTenths / 10.0f
                    val voltage = batteryStatus.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)
                    val statusInt = batteryStatus.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                    val healthInt = batteryStatus.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)
                    val pluggedInt = batteryStatus.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1)

                    val statusStr = when (statusInt) {
                        BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
                        BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
                        BatteryManager.BATTERY_STATUS_FULL -> "Full"
                        BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
                        else -> "Discharging"
                    }

                    val healthStr = when (healthInt) {
                        BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
                        BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
                        BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
                        BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
                        BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
                        6 -> "Failure"
                        else -> "Good"
                    }

                    val pluggedStr = when (pluggedInt) {
                        BatteryManager.BATTERY_PLUGGED_AC -> "AC Charger"
                        BatteryManager.BATTERY_PLUGGED_USB -> "USB Port"
                        BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
                        else -> "Unplugged"
                    }

                    // Query live amperage using BatteryManager API
                    val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
                    val currentNowMicroAmps = batteryManager.getLongProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
                    val currentNowmA = (currentNowMicroAmps / 1000).toInt()

                    val chargeRemainingTime = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        batteryManager.computeChargeTimeRemaining() / 60000 // ms to minutes
                    } else {
                        -1L
                    }

                    _batteryInfo.value = BatteryInfo(
                        level = level,
                        maxLevel = scale,
                        status = statusStr,
                        health = healthStr,
                        plugged = pluggedStr,
                        temperature = if (isCoolingActive.value) {
                            temperature - (coolingTemperatureProgress.value * 5f)
                        } else {
                            temperature
                        },
                        voltageMs = voltage,
                        currentNowmA = if (currentNowmA == 0 && statusStr == "Discharging") -250 else currentNowmA, // fallback estimate
                        chargeTimeRemainingMinutes = chargeRemainingTime
                    )
                }
            }
        }

        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        context.registerReceiver(batteryReceiver, filter)
    }

    fun stopBatteryMonitoring() {
        batteryReceiver?.let {
            try {
                context.unregisterReceiver(it)
            } catch (e: Exception) {
                // Ignore if not registered
            }
        }
        batteryReceiver = null
    }

    fun refreshAppStats() {
        viewModelScope.launch(Dispatchers.IO) {
            isUsagePermissionGranted.value = estimator.isPermissionGranted()
            _appStats.value = estimator.getAppPowerConsumption()
        }
    }

    fun updateScheduler(enabled: Boolean, threshold: Int) {
        viewModelScope.launch {
            settings.setLowPowerScheduleEnabled(enabled)
            settings.setLowPowerThreshold(threshold)
        }
    }

    fun updateThermalThreshold(threshold: Float) {
        viewModelScope.launch {
            settings.setThermalAlertThreshold(threshold)
        }
    }

    fun simulateCooling() {
        if (isCoolingActive.value) return
        viewModelScope.launch {
            isCoolingActive.value = true
            coolingTemperatureProgress.value = 0f
            
            // Incrementally simulate thermal decrease over 5 steps
            for (i in 1..10) {
                delay(600)
                coolingTemperatureProgress.value = i / 10f
                // Update live temperature
                _batteryInfo.value = _batteryInfo.value.copy(
                    temperature = _batteryInfo.value.temperature - 0.5f
                )
            }
            delay(1000)
            isCoolingActive.value = false
            coolingTemperatureProgress.value = 0f
        }
    }

    fun triggerCloudSync(email: String) {
        viewModelScope.launch {
            settings.setCloudSyncEnabled(true)
            settings.setCloudAccountEmail(email)
            settings.setLastSyncTime(System.currentTimeMillis())
            
            // Insert a current measurement into history as an anchor
            val current = _batteryInfo.value
            repository.insertRecord(
                BatteryRecord(
                    timestamp = System.currentTimeMillis(),
                    level = current.percentage,
                    temperature = current.temperature,
                    voltage = current.voltageMs,
                    isCharging = current.isCharging,
                    status = current.status
                )
            )
        }
    }

    fun exportHistoryToCSV(): File? {
        val records = historicalRecords.value
        if (records.isEmpty()) return null

        return try {
            val directory = context.cacheDir
            val file = File(directory, "battery_export_${System.currentTimeMillis()}.csv")
            file.bufferedWriter().use { writer ->
                writer.write("Timestamp,Date Time,Battery Level (%),Temperature (°C),Voltage (mV),Charging State,Status\n")
                val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                for (record in records) {
                    val dateStr = sdf.format(Date(record.timestamp))
                    writer.write("${record.timestamp},\"$dateStr\",${record.level},${record.temperature},${record.voltage},${record.isCharging},\"${record.status}\"\n")
                }
            }
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopBatteryMonitoring()
    }
}
