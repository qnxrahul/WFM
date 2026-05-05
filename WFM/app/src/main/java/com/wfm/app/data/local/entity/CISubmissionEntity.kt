package com.wfm.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.wfm.app.domain.model.CISubmission

@Entity(tableName = "ci_submissions")
data class CISubmissionEntity(
    @PrimaryKey val id: String,
    val taskId: String,
    val consumerId: String,
    val consumerName: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val photoPath: String,
    val photoUrl: String?,
    val submittedBy: String,
    val submittedAt: Long,
    val isSynced: Boolean = false
) {
    fun toDomain(): CISubmission = CISubmission(
        id = id, taskId = taskId, consumerId = consumerId, consumerName = consumerName,
        address = address, latitude = latitude, longitude = longitude,
        photoPath = photoPath, photoUrl = photoUrl, submittedBy = submittedBy,
        submittedAt = submittedAt, isSynced = isSynced
    )

    companion object {
        fun fromDomain(ci: CISubmission): CISubmissionEntity = CISubmissionEntity(
            id = ci.id, taskId = ci.taskId, consumerId = ci.consumerId,
            consumerName = ci.consumerName, address = ci.address,
            latitude = ci.latitude, longitude = ci.longitude,
            photoPath = ci.photoPath, photoUrl = ci.photoUrl,
            submittedBy = ci.submittedBy, submittedAt = ci.submittedAt, isSynced = ci.isSynced
        )
    }
}
