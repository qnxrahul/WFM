package com.wfm.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rni")
data class RNIEntity(
    @PrimaryKey val id: String,
    val taskId: String,
    val consumerId: String,
    val consumerName: String,
    val consumerAddress: String,
    val rniCode: String,
    val customReason: String?,
    val status: String,
    val photoPath: String,
    val photoUrl: String?,
    val latitude: Double,
    val longitude: Double,
    val attemptNumber: Int,
    val maxAttempts: Int,
    val revisitDate: Long?,
    val escalatedTo: String?,
    val escalationRemarks: String?,
    val reportedBy: String,
    val reportedAt: Long,
    val resolvedAt: Long?,
    val resolvedBy: String?,
    val zone: String,
    val division: String,
    val feeder: String,
    val isSynced: Boolean = false
)
