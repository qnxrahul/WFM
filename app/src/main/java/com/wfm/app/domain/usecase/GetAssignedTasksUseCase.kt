package com.wfm.app.domain.usecase

import com.wfm.app.domain.model.Task
import com.wfm.app.domain.repository.AuthRepository
import com.wfm.app.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class GetAssignedTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<List<Task>> {
        // Will be connected once auth provides current user
        return emptyFlow()
    }
}
