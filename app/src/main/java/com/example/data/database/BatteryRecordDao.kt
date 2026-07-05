package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BatteryRecordDao {
    @Query("SELECT * FROM battery_records ORDER BY timestamp ASC")
    fun getAllRecords(): Flow<List<BatteryRecord>>

    @Query("SELECT * FROM battery_records ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentRecords(limit: Int): Flow<List<BatteryRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: BatteryRecord)

    @Query("DELETE FROM battery_records WHERE timestamp < :cutoffTime")
    suspend fun deleteRecordsOlderThan(cutoffTime: Long)

    @Query("DELETE FROM battery_records")
    suspend fun clearAll()
}
