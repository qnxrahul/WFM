package com.wfm.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entityType: String,
    val entityId: String,
    val action: String,
    val payload: String,
    val photoPath: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val retryCount: Int = 0
)
