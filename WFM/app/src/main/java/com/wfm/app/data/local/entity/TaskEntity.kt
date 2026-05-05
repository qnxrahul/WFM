package com.wfm.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.wfm.app.domain.model.Task
import com.wfm.app.domain.model.TaskStatus

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val consumerName: String,
    val consumerAddress: String,
    val meterSerial: String,
    val oldMeterSerial: String?,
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
    val latitude: Double?,
    val longitude: Double?,
    val rejectionReason: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val isSynced: Boolean = false
) {
    fun toDomain(): Task = Task(
        id = id, projectId = projectId, consumerName = consumerName,
        consumerAddress = consumerAddress, meterSerial = meterSerial,
        oldMeterSerial = oldMeterSerial, status = TaskStatus.valueOf(status),
        assignedUserId = assignedUserId, supervisorId = supervisorId,
        zone = zone, division = division, subdivision = subdivision,
        substation = substation, feeder = feeder, dtName = dtName,
        requiresCI = requiresCI, ciCompleted = ciCompleted,
        latitude = latitude, longitude = longitude,
        rejectionReason = rejectionReason, createdAt = createdAt, updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(task: Task, isSynced: Boolean = false): TaskEntity = TaskEntity(
            id = task.id, projectId = task.projectId, consumerName = task.consumerName,
            consumerAddress = task.consumerAddress, meterSerial = task.meterSerial,
            oldMeterSerial = task.oldMeterSerial, status = task.status.name,
            assignedUserId = task.assignedUserId, supervisorId = task.supervisorId,
            zone = task.zone, division = task.division, subdivision = task.subdivision,
            substation = task.substation, feeder = task.feeder, dtName = task.dtName,
            requiresCI = task.requiresCI, ciCompleted = task.ciCompleted,
            latitude = task.latitude, longitude = task.longitude,
            rejectionReason = task.rejectionReason, createdAt = task.createdAt,
            updatedAt = task.updatedAt, isSynced = isSynced
        )
    }
}
