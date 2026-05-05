package com.wfm.app.data.local.dao

import androidx.room.*
import com.wfm.app.data.local.entity.RNIEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RNIDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: RNIEntity)

    @Query("SELECT * FROM rni WHERE reportedBy = :userId ORDER BY reportedAt DESC")
    fun getByUser(userId: String): Flow<List<RNIEntity>>

    @Query("SELECT * FROM rni WHERE zone = :zone ORDER BY reportedAt DESC")
    fun getByZone(zone: String): Flow<List<RNIEntity>>

    @Query("SELECT * FROM rni ORDER BY reportedAt DESC")
    fun getAll(): Flow<List<RNIEntity>>

    @Query("SELECT * FROM rni WHERE status = 'OPEN' OR status = 'REVISIT_SCHEDULED' ORDER BY reportedAt DESC")
    fun getOpen(): Flow<List<RNIEntity>>

    @Query("UPDATE rni SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("UPDATE rni SET revisitDate = :date, status = 'REVISIT_SCHEDULED' WHERE id = :id")
    suspend fun scheduleRevisit(id: String, date: Long)

    @Query("UPDATE rni SET escalatedTo = :to, escalationRemarks = :remarks, status = 'ESCALATED' WHERE id = :id")
    suspend fun escalate(id: String, to: String, remarks: String)

    @Query("UPDATE rni SET resolvedBy = :by, resolvedAt = :at, status = 'RESOLVED' WHERE id = :id")
    suspend fun resolve(id: String, by: String, at: Long)

    @Query("SELECT * FROM rni WHERE reportedBy = :userId AND status = 'REVISIT_SCHEDULED' AND revisitDate <= :today")
    suspend fun getDueRevisits(userId: String, today: Long): List<RNIEntity>

    @Query("SELECT COUNT(*) FROM rni WHERE zone = :zone AND status = :status")
    suspend fun countByZoneAndStatus(zone: String, status: String): Int

    @Query("SELECT COUNT(*) FROM rni WHERE rniCode = :code")
    suspend fun countByCode(code: String): Int
}
