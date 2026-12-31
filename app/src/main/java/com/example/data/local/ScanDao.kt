package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanDao {
    @Query("SELECT * FROM plant_scans ORDER BY timestampMs DESC")
    fun observeAllScans(): Flow<List<ScanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScan(entity: ScanEntity): Long

    @Query("DELETE FROM plant_scans WHERE id = :id")
    suspend fun deleteScanById(id: Long)

    @Query("DELETE FROM plant_scans")
    suspend fun clearAllScans()
}
