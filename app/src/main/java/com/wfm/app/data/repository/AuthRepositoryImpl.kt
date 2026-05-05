package com.wfm.app.data.repository

import com.wfm.app.data.local.dao.UserDao
import com.wfm.app.data.local.entity.UserEntity
import com.wfm.app.data.remote.SupabaseConfig
import com.wfm.app.domain.model.User
import com.wfm.app.domain.model.UserRole
import com.wfm.app.domain.repository.AuthRepository
import io.github.jan.supabase.gotrue.gotrue
import io.github.jan.supabase.gotrue.providers.builtin.Email
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao
) : AuthRepository {

    private val supabase = SupabaseConfig.client

    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            supabase.gotrue.loginWith(Email) {
                this.email = email
                this.password = password
            }
            // Fetch user profile from 'profiles' table
            val session = supabase.gotrue.currentSessionOrNull()
            val userId = session?.user?.id ?: throw Exception("Login failed")

            // TODO: Fetch user profile from Supabase postgrest
            val user = User(
                id = userId,
                name = "",
                email = email,
                phone = "",
                role = UserRole.TEAM
            )

            // Cache locally
            userDao.insertUser(
                UserEntity(
                    id = user.id,
                    name = user.name,
                    email = user.email,
                    phone = user.phone,
                    role = user.role.name,
                    assignedZone = user.assignedZone,
                    assignedDivision = user.assignedDivision,
                    supervisorId = user.supervisorId
                )
            )

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        supabase.gotrue.logout()
        userDao.clearAll()
    }

    override fun getCurrentUser(): Flow<User?> = flow {
        val session = supabase.gotrue.currentSessionOrNull()
        val userId = session?.user?.id
        if (userId != null) {
            val entity = userDao.getUserById(userId)
            emit(entity?.let {
                User(it.id, it.name, it.email, it.phone, UserRole.valueOf(it.role), it.assignedZone, it.assignedDivision, it.supervisorId)
            })
        } else {
            emit(null)
        }
    }

    override suspend fun isLoggedIn(): Boolean {
        return supabase.gotrue.currentSessionOrNull() != null
    }
}
