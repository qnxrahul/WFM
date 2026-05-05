package com.wfm.app.data.local.dao

import androidx.room.*
import com.wfm.app.data.local.entity.SyncQueueEntity

@Dao
interface SyncQueueDao {
    @Insert
    suspend fun insert(entity: SyncQueueEntity)

    @Query("SELECT * FROM sync_queue ORDER BY createdAt ASC")
    suspend fun getAll(): List<SyncQueueEntity>

    @Delete
    suspend fun delete(entity: SyncQueueEntity)

    @Query("SELECT * FROM sync_queue WHERE entityId = :entityId AND entityType = :entityType")
    suspend fun getByEntity(entityId: String, entityType: String): SyncQueueEntity?
}
