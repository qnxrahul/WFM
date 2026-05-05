package com.wfm.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val consumerName: String,
    val consumerAddress: String,
    val meterSerial: String,
    val oldMeterSerial: String? = null,
    val status: String,
    val assignedUserId: String,
    val supervisorId: String,
    val zone: String,
    val division: String,
    val subdivision: String,
    val substation: String,
    val feeder: String,
    val dtName: String,
    val requiresCI: Boolean,
    val ciCompleted: Boolean,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val rejectionReason: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val isSynced: Boolean = false
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val role: String,
    val assignedZone: String? = null,
    val assignedDivision: String? = null,
    val supervisorId: String? = null
)

@Entity(tableName = "meters")
data class MeterEntity(
    @PrimaryKey val id: String,
    val serialNumber: String,
    val make: String,
    val type: String,
    val allocated: Boolean,
    val installed: Boolean,
    val projectId: String,
    val assignedTaskId: String? = null
)

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entityType: String, // "task", "ci_submission", "mi_submission"
    val entityId: String,
    val action: String, // "create", "update"
    val payload: String, // JSON
    val photoPath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val retryCount: Int = 0
)
