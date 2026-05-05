package com.wfm.app.data.local.dao

import androidx.room.*
import com.wfm.app.data.local.entity.DailyTargetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SLADao {
    @Query("SELECT * FROM daily_targets WHERE date = :date ORDER BY completedCount DESC")
    fun getDailyTargets(date: String): Flow<List<DailyTargetEntity>>

    @Query("SELECT * FROM daily_targets WHERE userId = :userId AND date = :date LIMIT 1")
    fun getMyTarget(userId: String, date: String): Flow<DailyTargetEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTarget(target: DailyTargetEntity)

    @Query("UPDATE daily_targets SET completedCount = completedCount + 1 WHERE userId = :userId AND date = :date")
    suspend fun incrementCompleted(userId: String, date: String)

    @Query("UPDATE daily_targets SET rniCount = rniCount + 1 WHERE userId = :userId AND date = :date")
    suspend fun incrementRNI(userId: String, date: String)

    @Query("SELECT AVG(completedCount) FROM daily_targets WHERE userId = :userId")
    suspend fun getAveragePerDay(userId: String): Float?

    @Query("SELECT * FROM daily_targets WHERE userId = :userId ORDER BY date DESC LIMIT 30")
    suspend fun getLast30Days(userId: String): List<DailyTargetEntity>
}
