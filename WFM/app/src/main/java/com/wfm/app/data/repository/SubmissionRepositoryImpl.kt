package com.wfm.app.data.repository

import com.wfm.app.data.local.dao.CISubmissionDao
import com.wfm.app.data.local.dao.MISubmissionDao
import com.wfm.app.data.local.dao.MeterReturnDao
import com.wfm.app.data.local.dao.SyncQueueDao
import com.wfm.app.data.local.entity.CISubmissionEntity
import com.wfm.app.data.local.entity.MISubmissionEntity
import com.wfm.app.data.local.entity.MeterReturnEntity
import com.wfm.app.data.local.entity.SyncQueueEntity
import com.wfm.app.domain.model.CISubmission
import com.wfm.app.domain.model.MISubmission
import com.wfm.app.domain.model.MeterReturnSubmission
import com.wfm.app.domain.repository.SubmissionRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.storage.storage
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubmissionRepositoryImpl @Inject constructor(
    private val ciDao: CISubmissionDao,
    private val miDao: MISubmissionDao,
    private val meterReturnDao: MeterReturnDao,
    private val syncQueueDao: SyncQueueDao,
    private val supabaseClient: SupabaseClient
) : SubmissionRepository {

    override suspend fun submitCI(submission: CISubmission): Result<Unit> {
        return try {
            ciDao.insert(CISubmissionEntity.fromDomain(submission))
            syncQueueDao.insert(
                SyncQueueEntity(
                    entityType = "ci_submission",
                    entityId = submission.id,
                    action = "INSERT",
                    payload = Json.encodeToString(
                        kotlinx.serialization.serializer<Map<String, String>>(),
                        mapOf("task_id" to submission.taskId, "consumer_id" to submission.consumerId)
                    ),
                    photoPath = submission.photoPath
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun submitMI(submission: MISubmission): Result<Unit> {
        return try {
            miDao.insert(MISubmissionEntity.fromDomain(submission))
            syncQueueDao.insert(
                SyncQueueEntity(
                    entityType = "mi_submission",
                    entityId = submission.id,
                    action = "INSERT",
                    payload = Json.encodeToString(
                        kotlinx.serialization.serializer<Map<String, String>>(),
                        mapOf("task_id" to submission.taskId, "meter_serial" to submission.newMeterSerial)
                    ),
                    photoPath = submission.photoBeforePath
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun submitMeterReturn(submission: MeterReturnSubmission): Result<Unit> {
        return try {
            meterReturnDao.insert(MeterReturnEntity.fromDomain(submission))
            syncQueueDao.insert(
                SyncQueueEntity(
                    entityType = "meter_return",
                    entityId = submission.id,
                    action = "INSERT",
                    payload = Json.encodeToString(
                        kotlinx.serialization.serializer<Map<String, String>>(),
                        mapOf("task_id" to submission.taskId, "serial" to submission.oldMeterSerial)
                    ),
                    photoPath = submission.photoPath
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUnsyncedSubmissions(): List<Any> {
        val ciList = ciDao.getUnsynced()
        val miList = miDao.getUnsynced()
        val mrList = meterReturnDao.getUnsynced()
        return ciList + miList + mrList
    }

    override suspend fun markAsSynced(id: String, type: String) {
        when (type) {
            "ci_submission" -> ciDao.markSynced(id, null)
            "mi_submission" -> miDao.markSynced(id, null, null)
            "meter_return" -> meterReturnDao.markSynced(id, null)
        }
    }

    override suspend fun getCIByTask(taskId: String): CISubmission? {
        return ciDao.getByTask(taskId)?.toDomain()
    }

    override suspend fun getMIByTask(taskId: String): MISubmission? {
        return miDao.getByTask(taskId)?.toDomain()
    }

    override suspend fun getMeterReturnByTask(taskId: String): MeterReturnSubmission? {
        return meterReturnDao.getByTask(taskId)?.toDomain()
    }
}
