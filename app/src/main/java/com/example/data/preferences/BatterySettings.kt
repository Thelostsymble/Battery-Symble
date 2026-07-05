package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "battery_settings")

class BatterySettings(private val context: Context) {

    companion object {
        val LOW_POWER_THRESHOLD = intPreferencesKey("low_power_threshold")
        val LOW_POWER_SCHEDULE_ENABLED = booleanPreferencesKey("low_power_schedule_enabled")
        val THERMAL_ALERT_THRESHOLD = floatPreferencesKey("thermal_alert_threshold")
        val BIOMETRIC_LOCK_ENABLED = booleanPreferencesKey("biometric_lock_enabled")
        val SECURITY_PASSCODE = stringPreferencesKey("security_passcode")
        val CLOUD_SYNC_ENABLED = booleanPreferencesKey("cloud_sync_enabled")
        val CLOUD_ACCOUNT_EMAIL = stringPreferencesKey("cloud_account_email")
        val LAST_SYNC_TIME = longPreferencesKey("last_sync_time")
    }

    val lowPowerThreshold: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[LOW_POWER_THRESHOLD] ?: 20
    }

    val lowPowerScheduleEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[LOW_POWER_SCHEDULE_ENABLED] ?: false
    }

    val thermalAlertThreshold: Flow<Float> = context.dataStore.data.map { preferences ->
        preferences[THERMAL_ALERT_THRESHOLD] ?: 40.0f
    }

    val biometricLockEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[BIOMETRIC_LOCK_ENABLED] ?: false
    }

    val securityPasscode: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[SECURITY_PASSCODE]
    }

    val cloudSyncEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[CLOUD_SYNC_ENABLED] ?: false
    }

    val cloudAccountEmail: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[CLOUD_ACCOUNT_EMAIL]
    }

    val lastSyncTime: Flow<Long> = context.dataStore.data.map { preferences ->
        preferences[LAST_SYNC_TIME] ?: 0L
    }

    suspend fun setLowPowerThreshold(threshold: Int) {
        context.dataStore.edit { preferences ->
            preferences[LOW_POWER_THRESHOLD] = threshold
        }
    }

    suspend fun setLowPowerScheduleEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[LOW_POWER_SCHEDULE_ENABLED] = enabled
        }
    }

    suspend fun setThermalAlertThreshold(threshold: Float) {
        context.dataStore.edit { preferences ->
            preferences[THERMAL_ALERT_THRESHOLD] = threshold
        }
    }

    suspend fun setBiometricLockEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[BIOMETRIC_LOCK_ENABLED] = enabled
        }
    }

    suspend fun setSecurityPasscode(passcode: String?) {
        context.dataStore.edit { preferences ->
            if (passcode == null) {
                preferences.remove(SECURITY_PASSCODE)
            } else {
                preferences[SECURITY_PASSCODE] = passcode
            }
        }
    }

    suspend fun setCloudSyncEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[CLOUD_SYNC_ENABLED] = enabled
        }
    }

    suspend fun setCloudAccountEmail(email: String?) {
        context.dataStore.edit { preferences ->
            if (email == null) {
                preferences.remove(CLOUD_ACCOUNT_EMAIL)
            } else {
                preferences[CLOUD_ACCOUNT_EMAIL] = email
            }
        }
    }

    suspend fun setLastSyncTime(timestamp: Long) {
        context.dataStore.edit { preferences ->
            preferences[LAST_SYNC_TIME] = timestamp
        }
    }
}
