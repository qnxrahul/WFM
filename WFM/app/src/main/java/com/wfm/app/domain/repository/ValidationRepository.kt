package com.wfm.app.domain.repository

import com.wfm.app.domain.model.Validation
import kotlinx.coroutines.flow.Flow

interface ValidationRepository {
    fun getPendingValidations(supervisorId: String): Flow<List<Validation>>
    suspend fun approveTask(validationId: String, taskId: String)
    suspend fun rejectTask(validationId: String, taskId: String, reason: String)
    fun getValidationHistory(supervisorId: String): Flow<List<Validation>>
}
