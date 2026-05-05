package com.wfm.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.wfm.app.domain.model.User
import com.wfm.app.domain.model.UserRole

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val role: String,
    val assignedZone: String?,
    val assignedDivision: String?,
    val supervisorId: String?
) {
    fun toDomain(): User = User(
        id = id, name = name, email = email, phone = phone,
        role = UserRole.valueOf(role), assignedZone = assignedZone,
        assignedDivision = assignedDivision, supervisorId = supervisorId
    )

    companion object {
        fun fromDomain(user: User): UserEntity = UserEntity(
            id = user.id, name = user.name, email = user.email, phone = user.phone,
            role = user.role.name, assignedZone = user.assignedZone,
            assignedDivision = user.assignedDivision, supervisorId = user.supervisorId
        )
    }
}
