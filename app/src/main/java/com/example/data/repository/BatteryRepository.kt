package com.example.data.repository

import com.example.data.database.BatteryRecord
import com.example.data.database.BatteryRecordDao
import kotlinx.coroutines.flow.Flow

class BatteryRepository(private val batteryRecordDao: BatteryRecordDao) {

    val allRecords: Flow<List<BatteryRecord>> = batteryRecordDao.getAllRecords()

    fun getRecentRecords(limit: Int): Flow<List<BatteryRecord>> = 
        batteryRecordDao.getRecentRecords(limit)

    suspend fun insertRecord(record: BatteryRecord) {
        batteryRecordDao.insertRecord(record)
    }

    suspend fun cleanOldRecords(keepDurationMs: Long) {
        val cutoff = System.currentTimeMillis() - keepDurationMs
        batteryRecordDao.deleteRecordsOlderThan(cutoff)
    }

    suspend fun clearHistory() {
        batteryRecordDao.clearAll()
    }
}
