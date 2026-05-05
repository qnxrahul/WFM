package com.wfm.app.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.wfm.app.data.local.dao.*
import com.wfm.app.data.remote.dto.*
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val taskDao: TaskDao,
    private val ciDao: CISubmissionDao,
    private val miDao: MISubmissionDao,
    private val meterReturnDao: MeterReturnDao,
    private val syncQueueDao: SyncQueueDao,
    private val supabaseClient: SupabaseClient
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            syncTasks()
            syncCISubmissions()
            syncMISubmissions()
            syncMeterReturns()
            cleanSyncQueue()
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    private suspend fun syncTasks() {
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

    private suspend fun syncCISubmissions() {
        val unsynced = ciDao.getUnsynced()
        for (ci in unsynced) {
            try {
                supabaseClient.postgrest["ci_submissions"].insert(
                    CIDto(
                        id = ci.id, taskId = ci.taskId, consumerId = ci.consumerId,
                        consumerName = ci.consumerName, address = ci.address,
                        latitude = ci.latitude, longitude = ci.longitude,
                        photoUrl = ci.photoUrl, submittedBy = ci.submittedBy
                    )
                )
                ciDao.markSynced(ci.id, ci.photoUrl)
            } catch (_: Exception) { }
        }
    }

    private suspend fun syncMISubmissions() {
        val unsynced = miDao.getUnsynced()
        for (mi in unsynced) {
            try {
                supabaseClient.postgrest["mi_submissions"].insert(
                    MIDto(
                        id = mi.id, taskId = mi.taskId, newMeterSerial = mi.newMeterSerial,
                        oldMeterSerial = mi.oldMeterSerial, oldMeterReading = mi.oldMeterReading,
                        latitude = mi.latitude, longitude = mi.longitude,
                        photoBeforeUrl = mi.photoBeforeUrl, photoAfterUrl = mi.photoAfterUrl,
                        barcodeScanResult = mi.barcodeScanResult, submittedBy = mi.submittedBy
                    )
                )
                miDao.markSynced(mi.id, mi.photoBeforeUrl, mi.photoAfterUrl)
            } catch (_: Exception) { }
        }
    }

    private suspend fun syncMeterReturns() {
        val unsynced = meterReturnDao.getUnsynced()
        for (mr in unsynced) {
            try {
                supabaseClient.postgrest["meter_returns"].insert(
                    MeterReturnDto(
                        id = mr.id, taskId = mr.taskId, oldMeterSerial = mr.oldMeterSerial,
                        oldMeterReading = mr.oldMeterReading, condition = mr.condition,
                        photoUrl = mr.photoUrl, returnedTo = mr.returnedTo,
                        submittedBy = mr.submittedBy
                    )
                )
                meterReturnDao.markSynced(mr.id, mr.photoUrl)
            } catch (_: Exception) { }
        }
    }

    private suspend fun cleanSyncQueue() {
        val queue = syncQueueDao.getAll()
        for (item in queue) {
            syncQueueDao.delete(item)
        }
    }
}
