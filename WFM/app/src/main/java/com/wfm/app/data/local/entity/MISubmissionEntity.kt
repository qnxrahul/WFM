package com.wfm.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.wfm.app.domain.model.MISubmission

@Entity(tableName = "mi_submissions")
data class MISubmissionEntity(
    @PrimaryKey val id: String,
    val taskId: String,
    val newMeterSerial: String,
    val oldMeterSerial: String?,
    val oldMeterReading: String?,
    val latitude: Double,
    val longitude: Double,
    val photoBeforePath: String,
    val photoAfterPath: String,
    val photoBeforeUrl: String?,
    val photoAfterUrl: String?,
    val barcodeScanResult: String?,
    val submittedBy: String,
    val submittedAt: Long,
    val isSynced: Boolean = false
) {
    fun toDomain(): MISubmission = MISubmission(
        id = id, taskId = taskId, newMeterSerial = newMeterSerial,
        oldMeterSerial = oldMeterSerial, oldMeterReading = oldMeterReading,
        latitude = latitude, longitude = longitude,
        photoBeforePath = photoBeforePath, photoAfterPath = photoAfterPath,
        photoBeforeUrl = photoBeforeUrl, photoAfterUrl = photoAfterUrl,
        barcodeScanResult = barcodeScanResult, submittedBy = submittedBy,
        submittedAt = submittedAt, isSynced = isSynced
    )

    companion object {
        fun fromDomain(mi: MISubmission): MISubmissionEntity = MISubmissionEntity(
            id = mi.id, taskId = mi.taskId, newMeterSerial = mi.newMeterSerial,
            oldMeterSerial = mi.oldMeterSerial, oldMeterReading = mi.oldMeterReading,
            latitude = mi.latitude, longitude = mi.longitude,
            photoBeforePath = mi.photoBeforePath, photoAfterPath = mi.photoAfterPath,
            photoBeforeUrl = mi.photoBeforeUrl, photoAfterUrl = mi.photoAfterUrl,
            barcodeScanResult = mi.barcodeScanResult, submittedBy = mi.submittedBy,
            submittedAt = mi.submittedAt, isSynced = mi.isSynced
        )
    }
}
