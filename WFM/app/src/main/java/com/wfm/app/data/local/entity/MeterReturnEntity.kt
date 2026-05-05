package com.wfm.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.wfm.app.domain.model.MeterReturnSubmission

@Entity(tableName = "meter_returns")
data class MeterReturnEntity(
    @PrimaryKey val id: String,
    val taskId: String,
    val oldMeterSerial: String,
    val oldMeterReading: String,
    val condition: String,
    val photoPath: String,
    val photoUrl: String?,
    val returnedTo: String,
    val returnedAt: Long,
    val submittedBy: String,
    val isSynced: Boolean = false
) {
    fun toDomain(): MeterReturnSubmission = MeterReturnSubmission(
        id = id, taskId = taskId, oldMeterSerial = oldMeterSerial,
        oldMeterReading = oldMeterReading, condition = condition,
        photoPath = photoPath, photoUrl = photoUrl, returnedTo = returnedTo,
        returnedAt = returnedAt, submittedBy = submittedBy, isSynced = isSynced
    )

    companion object {
        fun fromDomain(mr: MeterReturnSubmission): MeterReturnEntity = MeterReturnEntity(
            id = mr.id, taskId = mr.taskId, oldMeterSerial = mr.oldMeterSerial,
            oldMeterReading = mr.oldMeterReading, condition = mr.condition,
            photoPath = mr.photoPath, photoUrl = mr.photoUrl, returnedTo = mr.returnedTo,
            returnedAt = mr.returnedAt, submittedBy = mr.submittedBy, isSynced = mr.isSynced
        )
    }
}
