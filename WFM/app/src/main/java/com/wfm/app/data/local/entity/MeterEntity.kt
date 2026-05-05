package com.wfm.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.wfm.app.domain.model.Meter

@Entity(tableName = "meters")
data class MeterEntity(
    @PrimaryKey val id: String,
    val serialNumber: String,
    val make: String,
    val type: String,
    val allocated: Boolean,
    val installed: Boolean,
    val projectId: String,
    val assignedTaskId: String?
) {
    fun toDomain(): Meter = Meter(
        id = id, serialNumber = serialNumber, make = make, type = type,
        allocated = allocated, installed = installed, projectId = projectId,
        assignedTaskId = assignedTaskId
    )

    companion object {
        fun fromDomain(meter: Meter): MeterEntity = MeterEntity(
            id = meter.id, serialNumber = meter.serialNumber, make = meter.make,
            type = meter.type, allocated = meter.allocated, installed = meter.installed,
            projectId = meter.projectId, assignedTaskId = meter.assignedTaskId
        )
    }
}
