package com.example.a210509_mrnelson_lab4.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterDao {
    @Query("SELECT * FROM water_entries ORDER BY timestamp DESC")
    fun getAllEntries(): Flow<List<WaterEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: WaterEntryEntity)

    @Delete
    suspend fun deleteEntry(entry: WaterEntryEntity)

    @Query("SELECT SUM(amountMl) FROM water_entries WHERE timestamp >= :startOfDay")
    fun getTodayTotal(startOfDay: Long): Flow<Int?>
}
