package com.wfm.app.domain.model

enum class ValidationStatus { PENDING, APPROVED, REJECTED }

data class Validation(
    val id: String,
    val taskId: String,
    val supervisorId: String,
    val type: String, // "CI", "MI", "METER_RETURN"
    val status: ValidationStatus = ValidationStatus.PENDING,
    val rejectionReason: String? = null,
    val submittedAt: Long,
    val validatedAt: Long? = null
)
