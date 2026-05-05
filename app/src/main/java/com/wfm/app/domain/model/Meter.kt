package com.wfm.app.domain.model

data class Meter(
    val id: String,
    val serialNumber: String,
    val make: String,
    val type: String, // 1-phase, 3-phase
    val allocated: Boolean = false,
    val installed: Boolean = false,
    val projectId: String,
    val assignedTaskId: String? = null
)
