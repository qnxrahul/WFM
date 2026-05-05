package com.wfm.app.data.repository

import com.wfm.app.data.local.dao.TaskDao
import com.wfm.app.data.local.entity.TaskEntity
import com.wfm.app.data.remote.dto.TaskDto
import com.wfm.app.domain.model.Task
import com.wfm.app.domain.model.TaskStatus
import com.wfm.app.domain.repository.TaskRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao,
    private val supabaseClient: SupabaseClient
) : TaskRepository {

    override fun getTasksByUser(userId: String): Flow<List<Task>> {
        return taskDao.getTasksByUser(userId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getTasksForValidation(supervisorId: String): Flow<List<Task>> {
        return taskDao.getTasksForValidation(supervisorId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getAllTasks(): Flow<List<Task>> {
        return taskDao.getAllTasks().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getTaskById(taskId: String): Task? {
        return taskDao.getTaskById(taskId)?.toDomain()
    }

    override suspend fun updateTaskStatus(taskId: String, status: TaskStatus) {
        val entity = taskDao.getTaskById(taskId) ?: return
        val updated = entity.copy(
            status = status.name,
            updatedAt = System.currentTimeMillis(),
            isSynced = false
        )
        taskDao.updateTask(updated)
    }

    override suspend fun assignTask(taskId: String, userId: String) {
        val entity = taskDao.getTaskById(taskId) ?: return
        val updated = entity.copy(
            assignedUserId = userId,
            status = TaskStatus.PENDING.name,
            updatedAt = System.currentTimeMillis(),
            isSynced = false
        )
        taskDao.updateTask(updated)
    }

    override suspend fun rejectTask(taskId: String, reason: String) {
        val entity = taskDao.getTaskById(taskId) ?: return
        val updated = entity.copy(
            status = TaskStatus.REJECTED.name,
            rejectionReason = reason,
            updatedAt = System.currentTimeMillis(),
            isSynced = false
        )
        taskDao.updateTask(updated)
    }

    override suspend fun syncTasks() {
        val unsynced = taskDao.getUnsyncedTasks()
        for (task in unsynced) {
            try {
                supabaseClient.postgrest["tasks"].update(
                    {
                        set("status", task.status)
                        set("assigned_user_id", task.assignedUserId)
                        set("rejection_reason", task.rejectionReason)
                        set("ci_completed", task.ciCompleted)
                        set("latitude", task.latitude)
                        set("longitude", task.longitude)
                    }
                ) { eq("id", task.id) }
                taskDao.updateTask(task.copy(isSynced = true))
            } catch (_: Exception) { }
        }
    }

    override suspend fun importTasksFromRemote() {
        try {
            val remoteTasks = supabaseClient.postgrest["tasks"]
                .select()
                .decodeList<TaskDto>()

            val entities = remoteTasks.map { dto ->
                TaskEntity(
                    id = dto.id, projectId = dto.projectId, consumerName = dto.consumerName,
                    consumerAddress = dto.consumerAddress, meterSerial = dto.meterSerial,
                    oldMeterSerial = dto.oldMeterSerial, status = dto.status,
                    assignedUserId = dto.assignedUserId, supervisorId = dto.supervisorId,
                    zone = dto.zone, division = dto.division, subdivision = dto.subdivision,
                    substation = dto.substation, feeder = dto.feeder, dtName = dto.dtName,
                    requiresCI = dto.requiresCI, ciCompleted = dto.ciCompleted,
                    latitude = dto.latitude, longitude = dto.longitude,
                    rejectionReason = dto.rejectionReason,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    isSynced = true
                )
            }
            taskDao.insertTasks(entities)
        } catch (_: Exception) { }
    }
}
