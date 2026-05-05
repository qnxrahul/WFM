package com.wfm.app.domain.model

enum class UserRole { ADMIN, SUPERVISOR, CONTRACTOR, TEAM, INDIVIDUAL }

data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val role: UserRole,
    val assignedZone: String? = null,
    val assignedDivision: String? = null,
    val supervisorId: String? = null
)
