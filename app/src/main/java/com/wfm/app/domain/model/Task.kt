package com.wfm.app.domain.model

enum class TaskStatus { PENDING, IN_PROGRESS, CI_COMPLETED, MI_COMPLETED, SUBMITTED, APPROVED, REJECTED }

data class Task(
    val id: String,
    val projectId: String,
    val consumerName: String,
    val consumerAddress: String,
    val meterSerial: String,
    val oldMeterSerial: String? = null,
    val status: TaskStatus = TaskStatus.PENDING,
    val assignedUserId: String,
    val supervisorId: String,
    val zone: String,
    val division: String,
    val subdivision: String,
    val substation: String,
    val feeder: String,
    val dtName: String,
    val requiresCI: Boolean = true,
    val ciCompleted: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val rejectionReason: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
