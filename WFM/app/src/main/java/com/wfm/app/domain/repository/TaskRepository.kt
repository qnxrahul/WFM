package com.wfm.app.domain.repository

import com.wfm.app.domain.model.Task
import com.wfm.app.domain.model.TaskStatus
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getTasksByUser(userId: String): Flow<List<Task>>
    fun getTasksForValidation(supervisorId: String): Flow<List<Task>>
    fun getAllTasks(): Flow<List<Task>>
    suspend fun getTaskById(taskId: String): Task?
    suspend fun updateTaskStatus(taskId: String, status: TaskStatus)
    suspend fun assignTask(taskId: String, userId: String)
    suspend fun rejectTask(taskId: String, reason: String)
    suspend fun syncTasks()
    suspend fun importTasksFromRemote()
}
