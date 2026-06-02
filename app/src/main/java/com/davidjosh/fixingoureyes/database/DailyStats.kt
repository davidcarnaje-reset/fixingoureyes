package com.davidjosh.fixingoureyes.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_stats")
data class DailyStats(
    @PrimaryKey
    val date: Long, // Start of day timestamp
    val blockedAttempts: Int = 0,
    val letMeInCount: Int = 0
)
