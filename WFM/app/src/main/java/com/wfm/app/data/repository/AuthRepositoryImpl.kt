package com.wfm.app.data.repository

import com.wfm.app.data.local.dao.UserDao
import com.wfm.app.data.local.entity.UserEntity
import com.wfm.app.data.remote.dto.UserProfileDto
import com.wfm.app.domain.model.User
import com.wfm.app.domain.model.UserRole
import com.wfm.app.domain.repository.AuthRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.GoTrue
import io.github.jan.supabase.gotrue.gotrue
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
    private val userDao: UserDao
) : AuthRepository {

    private var currentUser: User? = null

    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            supabaseClient.gotrue.loginWith(Email) {
                this.email = email
                this.password = password
            }
            val session = supabaseClient.gotrue.currentSessionOrNull()
            val userId = session?.user?.id ?: throw Exception("Login failed: no session")

            val profileDto = supabaseClient.postgrest["profiles"]
                .select { eq("id", userId) }
                .decodeSingle<UserProfileDto>()

            val user = User(
                id = profileDto.id,
                name = profileDto.name,
                email = profileDto.email,
                phone = profileDto.phone,
                role = UserRole.valueOf(profileDto.role.uppercase()),
                assignedZone = profileDto.assignedZone,
                assignedDivision = profileDto.assignedDivision,
                supervisorId = profileDto.supervisorId
            )

            userDao.insertUser(UserEntity.fromDomain(user))
            currentUser = user
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        try {
            supabaseClient.gotrue.logout()
        } catch (_: Exception) {}
        userDao.clearAll()
        currentUser = null
    }

    override fun getCurrentUser(): Flow<User?> = flow {
        if (currentUser != null) {
            emit(currentUser)
        } else {
            val session = supabaseClient.gotrue.currentSessionOrNull()
            val userId = session?.user?.id
            if (userId != null) {
                val entity = userDao.getUserById(userId)
                currentUser = entity?.toDomain()
                emit(currentUser)
            } else {
                emit(null)
            }
        }
    }

    override suspend fun isLoggedIn(): Boolean {
        return supabaseClient.gotrue.currentSessionOrNull() != null
    }
}
