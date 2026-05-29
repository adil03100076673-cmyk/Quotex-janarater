package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "signals")
data class SignalHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val pair: String,
    val direction: String, // "CALL" (UP/Green) or "PUT" (DOWN/Red)
    val timestamp: Long,
    val entryPrice: Double,
    val closePrice: Double, // can be estimated or mock-filled upon signal resolution
    val expiryTimeMinutes: Int = 1,
    val result: String, // "WIN", "LOSS", "PENDING"
    val accuracy: Double, // e.g., 85.4
    val reason: String // Key explanation or technical reason
)
