package com.wfm.app.data.local.dao

import androidx.room.*
import com.wfm.app.data.local.entity.MISubmissionEntity

@Dao
interface MISubmissionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MISubmissionEntity)

    @Query("SELECT * FROM mi_submissions WHERE taskId = :taskId LIMIT 1")
    suspend fun getByTask(taskId: String): MISubmissionEntity?

    @Query("SELECT * FROM mi_submissions WHERE isSynced = 0")
    suspend fun getUnsynced(): List<MISubmissionEntity>

    @Query("UPDATE mi_submissions SET isSynced = 1, photoBeforeUrl = :beforeUrl, photoAfterUrl = :afterUrl WHERE id = :id")
    suspend fun markSynced(id: String, beforeUrl: String?, afterUrl: String?)
}
