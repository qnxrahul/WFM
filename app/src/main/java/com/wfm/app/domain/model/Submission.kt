package com.wfm.app.domain.model

data class CISubmission(
    val id: String,
    val taskId: String,
    val consumerId: String,
    val consumerName: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val photoPath: String,
    val photoUrl: String? = null,
    val submittedBy: String,
    val submittedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)

data class MISubmission(
    val id: String,
    val taskId: String,
    val newMeterSerial: String,
    val oldMeterSerial: String?,
    val oldMeterReading: String?,
    val latitude: Double,
    val longitude: Double,
    val photoBeforePath: String,
    val photoAfterPath: String,
    val photoBeforeUrl: String? = null,
    val photoAfterUrl: String? = null,
    val barcodeScanResult: String?,
    val submittedBy: String,
    val submittedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)

data class MeterReturnSubmission(
    val id: String,
    val taskId: String,
    val oldMeterSerial: String,
    val oldMeterReading: String,
    val condition: String, // "GOOD", "DAMAGED", "TAMPERED"
    val photoPath: String,
    val photoUrl: String? = null,
    val returnedTo: String, // store supervisor name
    val returnedAt: Long = System.currentTimeMillis(),
    val submittedBy: String,
    val isSynced: Boolean = false
)
