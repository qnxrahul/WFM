package com.wfm.app.domain.usecase

import com.wfm.app.domain.model.Task
import com.wfm.app.domain.repository.AuthRepository
import com.wfm.app.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class GetAssignedTasksUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(): Flow<List<Task>> {
        val user = authRepository.getCurrentUser().first()
            ?: return flowOf(emptyList())
        return taskRepository.getTasksByUser(user.id)
    }
}
