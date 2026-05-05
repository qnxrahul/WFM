package com.wfm.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TaskDto(
    val id: String,
    @SerialName("project_id") val projectId: String,
    @SerialName("consumer_name") val consumerName: String,
    @SerialName("consumer_address") val consumerAddress: String,
    @SerialName("meter_serial") val meterSerial: String,
    @SerialName("old_meter_serial") val oldMeterSerial: String? = null,
    val status: String,
    @SerialName("assigned_user_id") val assignedUserId: String,
    @SerialName("supervisor_id") val supervisorId: String,
    val zone: String,
    val division: String,
    val subdivision: String,
    val substation: String,
    val feeder: String,
    @SerialName("dt_name") val dtName: String,
    @SerialName("requires_ci") val requiresCI: Boolean = true,
    @SerialName("ci_completed") val ciCompleted: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    @SerialName("rejection_reason") val rejectionReason: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class UserProfileDto(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val role: String,
    @SerialName("assigned_zone") val assignedZone: String? = null,
    @SerialName("assigned_division") val assignedDivision: String? = null,
    @SerialName("supervisor_id") val supervisorId: String? = null
)

@Serializable
data class MeterDto(
    val id: String,
    @SerialName("serial_number") val serialNumber: String,
    val make: String,
    val type: String,
    val allocated: Boolean = false,
    val installed: Boolean = false,
    @SerialName("project_id") val projectId: String,
    @SerialName("assigned_task_id") val assignedTaskId: String? = null
)

@Serializable
data class CIDto(
    val id: String,
    @SerialName("task_id") val taskId: String,
    @SerialName("consumer_id") val consumerId: String,
    @SerialName("consumer_name") val consumerName: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    @SerialName("photo_url") val photoUrl: String? = null,
    @SerialName("submitted_by") val submittedBy: String,
    @SerialName("submitted_at") val submittedAt: String? = null
)

@Serializable
data class MIDto(
    val id: String,
    @SerialName("task_id") val taskId: String,
    @SerialName("new_meter_serial") val newMeterSerial: String,
    @SerialName("old_meter_serial") val oldMeterSerial: String? = null,
    @SerialName("old_meter_reading") val oldMeterReading: String? = null,
    val latitude: Double,
    val longitude: Double,
    @SerialName("photo_before_url") val photoBeforeUrl: String? = null,
    @SerialName("photo_after_url") val photoAfterUrl: String? = null,
    @SerialName("barcode_scan_result") val barcodeScanResult: String? = null,
    @SerialName("submitted_by") val submittedBy: String,
    @SerialName("submitted_at") val submittedAt: String? = null
)

@Serializable
data class MeterReturnDto(
    val id: String,
    @SerialName("task_id") val taskId: String,
    @SerialName("old_meter_serial") val oldMeterSerial: String,
    @SerialName("old_meter_reading") val oldMeterReading: String,
    val condition: String,
    @SerialName("photo_url") val photoUrl: String? = null,
    @SerialName("returned_to") val returnedTo: String,
    @SerialName("returned_at") val returnedAt: String? = null,
    @SerialName("submitted_by") val submittedBy: String
)

@Serializable
data class ValidationDto(
    val id: String,
    @SerialName("task_id") val taskId: String,
    @SerialName("supervisor_id") val supervisorId: String,
    val type: String,
    val status: String,
    @SerialName("rejection_reason") val rejectionReason: String? = null,
    @SerialName("submitted_at") val submittedAt: String? = null,
    @SerialName("validated_at") val validatedAt: String? = null
)
