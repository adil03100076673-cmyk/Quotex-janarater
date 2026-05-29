package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SignalDao {
    @Query("SELECT * FROM signals ORDER BY timestamp DESC")
    fun getAllSignals(): Flow<List<SignalHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSignal(signal: SignalHistory): Long

    @Update
    suspend fun updateSignal(signal: SignalHistory)

    @Delete
    suspend fun deleteSignal(signal: SignalHistory)

    @Query("DELETE FROM signals")
    suspend fun deleteAll()
}
