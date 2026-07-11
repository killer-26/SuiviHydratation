package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HydrationDao {
    @Query("SELECT * FROM hydration_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<HydrationRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: HydrationRecord)

    @Delete
    suspend fun deleteRecord(record: HydrationRecord)

    @Query("DELETE FROM hydration_records WHERE id = :id")
    suspend fun deleteRecordById(id: Int)

    @Query("DELETE FROM hydration_records")
    suspend fun deleteAllRecords()
}
