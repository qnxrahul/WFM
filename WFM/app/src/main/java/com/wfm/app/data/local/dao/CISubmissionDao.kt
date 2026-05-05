package com.wfm.app.data.local.dao

import androidx.room.*
import com.wfm.app.data.local.entity.CISubmissionEntity

@Dao
interface CISubmissionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CISubmissionEntity)

    @Query("SELECT * FROM ci_submissions WHERE taskId = :taskId LIMIT 1")
    suspend fun getByTask(taskId: String): CISubmissionEntity?

    @Query("SELECT * FROM ci_submissions WHERE isSynced = 0")
    suspend fun getUnsynced(): List<CISubmissionEntity>

    @Query("UPDATE ci_submissions SET isSynced = 1, photoUrl = :photoUrl WHERE id = :id")
    suspend fun markSynced(id: String, photoUrl: String?)
}
