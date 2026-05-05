package com.wfm.app.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.wfm.app.data.local.dao.CISubmissionDao
import com.wfm.app.data.local.dao.MISubmissionDao
import com.wfm.app.data.local.dao.MeterReturnDao
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.storage.storage
import java.io.File

@HiltWorker
class PhotoUploadWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val ciDao: CISubmissionDao,
    private val miDao: MISubmissionDao,
    private val meterReturnDao: MeterReturnDao,
    private val supabaseClient: SupabaseClient
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            uploadCIPhotos()
            uploadMIPhotos()
            uploadMeterReturnPhotos()
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    private suspend fun uploadCIPhotos() {
        val unsynced = ciDao.getUnsynced()
        for (ci in unsynced) {
            if (ci.photoUrl == null && ci.photoPath.isNotBlank()) {
                try {
                    val file = File(ci.photoPath)
                    if (file.exists()) {
                        val bucket = supabaseClient.storage["photos"]
                        val path = "ci/${ci.id}/${file.name}"
                        bucket.upload(path, file.readBytes())
                        val url = bucket.publicUrl(path)
                        ciDao.markSynced(ci.id, url)
                    }
                } catch (_: Exception) { }
            }
        }
    }

    private suspend fun uploadMIPhotos() {
        val unsynced = miDao.getUnsynced()
        for (mi in unsynced) {
            try {
                val bucket = supabaseClient.storage["photos"]
                var beforeUrl = mi.photoBeforeUrl
                var afterUrl = mi.photoAfterUrl

                if (beforeUrl == null && mi.photoBeforePath.isNotBlank()) {
                    val file = File(mi.photoBeforePath)
                    if (file.exists()) {
                        val path = "mi/${mi.id}/before_${file.name}"
                        bucket.upload(path, file.readBytes())
                        beforeUrl = bucket.publicUrl(path)
                    }
                }
                if (afterUrl == null && mi.photoAfterPath.isNotBlank()) {
                    val file = File(mi.photoAfterPath)
                    if (file.exists()) {
                        val path = "mi/${mi.id}/after_${file.name}"
                        bucket.upload(path, file.readBytes())
                        afterUrl = bucket.publicUrl(path)
                    }
                }
                miDao.markSynced(mi.id, beforeUrl, afterUrl)
            } catch (_: Exception) { }
        }
    }

    private suspend fun uploadMeterReturnPhotos() {
        val unsynced = meterReturnDao.getUnsynced()
        for (mr in unsynced) {
            if (mr.photoUrl == null && mr.photoPath.isNotBlank()) {
                try {
                    val file = File(mr.photoPath)
                    if (file.exists()) {
                        val bucket = supabaseClient.storage["photos"]
                        val path = "meter_return/${mr.id}/${file.name}"
                        bucket.upload(path, file.readBytes())
                        val url = bucket.publicUrl(path)
                        meterReturnDao.markSynced(mr.id, url)
                    }
                } catch (_: Exception) { }
            }
        }
    }
}
