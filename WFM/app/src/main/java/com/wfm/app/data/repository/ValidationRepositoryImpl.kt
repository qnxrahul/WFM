package com.wfm.app.data.repository

import com.wfm.app.data.local.dao.TaskDao
import com.wfm.app.data.remote.dto.ValidationDto
import com.wfm.app.domain.model.TaskStatus
import com.wfm.app.domain.model.Validation
import com.wfm.app.domain.model.ValidationStatus
import com.wfm.app.domain.repository.ValidationRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ValidationRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
    private val taskDao: TaskDao
) : ValidationRepository {

    override fun getPendingValidations(supervisorId: String): Flow<List<Validation>> = flow {
        try {
            val validations = supabaseClient.postgrest["validations"]
                .select {
                    eq("supervisor_id", supervisorId)
                    eq("status", "PENDING")
                }
                .decodeList<ValidationDto>()
                .map { it.toDomain() }
            emit(validations)
        } catch (_: Exception) {
            emit(emptyList())
        }
    }

    override suspend fun approveTask(validationId: String, taskId: String) {
        supabaseClient.postgrest["validations"].update(
            {
                set("status", "APPROVED")
                set("validated_at", System.currentTimeMillis().toString())
            }
        ) { eq("id", validationId) }

        val task = taskDao.getTaskById(taskId)
        if (task != null) {
            taskDao.updateTask(task.copy(status = TaskStatus.APPROVED.name, isSynced = false))
        }

        supabaseClient.postgrest["tasks"].update(
            { set("status", "APPROVED") }
        ) { eq("id", taskId) }
    }

    override suspend fun rejectTask(validationId: String, taskId: String, reason: String) {
        supabaseClient.postgrest["validations"].update(
            {
                set("status", "REJECTED")
                set("rejection_reason", reason)
                set("validated_at", System.currentTimeMillis().toString())
            }
        ) { eq("id", validationId) }

        val task = taskDao.getTaskById(taskId)
        if (task != null) {
            taskDao.updateTask(task.copy(status = TaskStatus.REJECTED.name, rejectionReason = reason, isSynced = false))
        }

        supabaseClient.postgrest["tasks"].update(
            {
                set("status", "REJECTED")
                set("rejection_reason", reason)
            }
        ) { eq("id", taskId) }
    }

    override fun getValidationHistory(supervisorId: String): Flow<List<Validation>> = flow {
        try {
            val validations = supabaseClient.postgrest["validations"]
                .select {
                    eq("supervisor_id", supervisorId)
                    neq("status", "PENDING")
                }
                .decodeList<ValidationDto>()
                .map { it.toDomain() }
            emit(validations)
        } catch (_: Exception) {
            emit(emptyList())
        }
    }

    private fun ValidationDto.toDomain() = Validation(
        id = id,
        taskId = taskId,
        supervisorId = supervisorId,
        type = type,
        status = ValidationStatus.valueOf(status.uppercase()),
        rejectionReason = rejectionReason,
        submittedAt = submittedAt?.toLongOrNull() ?: System.currentTimeMillis(),
        validatedAt = validatedAt?.toLongOrNull()
    )
}
