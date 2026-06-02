package com.davidjosh.fixingoureyes.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupmentDao {
    // Groupment methods
    @Query("SELECT * FROM groupments")
    fun getAllGroupments(): Flow<List<GroupmentEntity>>

    @Insert
    suspend fun insertGroupment(groupment: GroupmentEntity)

    @Delete
    suspend fun deleteGroupment(groupment: GroupmentEntity)

    // Daily Stats methods
    @Query("SELECT * FROM daily_stats WHERE date = :date")
    fun getStatsForDate(date: Long): Flow<DailyStats?>

    @Query("SELECT * FROM daily_stats ORDER BY date DESC LIMIT 7")
    fun getWeeklyStats(): Flow<List<DailyStats>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertInitialStats(stats: DailyStats)

    @Query("UPDATE daily_stats SET blockedAttempts = blockedAttempts + 1 WHERE date = :date")
    suspend fun incrementBlockedAttempts(date: Long)

    @Query("UPDATE daily_stats SET letMeInCount = letMeInCount + 1 WHERE date = :date")
    suspend fun incrementLetMeInCount(date: Long)
}
