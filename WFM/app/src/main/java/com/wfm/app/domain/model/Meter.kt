package com.wfm.app.domain.model

data class Meter(
    val id: String,
    val serialNumber: String,
    val make: String,
    val type: String,
    val allocated: Boolean = false,
    val installed: Boolean = false,
    val projectId: String,
    val assignedTaskId: String? = null
)
