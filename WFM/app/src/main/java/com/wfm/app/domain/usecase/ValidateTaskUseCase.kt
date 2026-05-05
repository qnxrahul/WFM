package com.wfm.app.domain.usecase

import com.wfm.app.domain.repository.ValidationRepository
import javax.inject.Inject

class ValidateTaskUseCase @Inject constructor(
    private val validationRepository: ValidationRepository
) {
    suspend fun approve(validationId: String, taskId: String): Result<Unit> {
        return try {
            validationRepository.approveTask(validationId, taskId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun reject(validationId: String, taskId: String, reason: String): Result<Unit> {
        if (reason.isBlank()) return Result.failure(IllegalArgumentException("Rejection reason is required"))
        return try {
            validationRepository.rejectTask(validationId, taskId, reason)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
