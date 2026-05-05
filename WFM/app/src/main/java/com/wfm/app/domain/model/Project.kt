package com.wfm.app.domain.model

data class Project(
    val id: String,
    val name: String,
    val description: String,
    val zone: String,
    val division: String,
    val subdivision: String,
    val totalMeters: Int,
    val installedMeters: Int,
    val pendingMeters: Int,
    val rejectedCount: Int,
    val createdAt: Long = System.currentTimeMillis()
)
