package com.wfm.app.domain.repository

import com.wfm.app.domain.model.Task
import com.wfm.app.domain.model.TaskStatus
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getAssignedTasks(userId: String): Flow<List<Task>>
    fun getTasksForValidation(supervisorId: String): Flow<List<Task>>
    suspend fun getTaskById(taskId: String): Task?
    suspend fun updateTaskStatus(taskId: String, status: TaskStatus, reason: String? = null)
    suspend fun submitCI(taskId: String, latitude: Double, longitude: Double, photoPath: String)
    suspend fun submitMI(taskId: String, latitude: Double, longitude: Double, photos: List<String>, oldMeterReading: String)
    suspend fun syncTasks()
}
