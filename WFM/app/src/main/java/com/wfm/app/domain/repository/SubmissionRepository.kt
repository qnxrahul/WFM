package com.wfm.app.domain.repository

import com.wfm.app.domain.model.CISubmission
import com.wfm.app.domain.model.MISubmission
import com.wfm.app.domain.model.MeterReturnSubmission

interface SubmissionRepository {
    suspend fun submitCI(submission: CISubmission): Result<Unit>
    suspend fun submitMI(submission: MISubmission): Result<Unit>
    suspend fun submitMeterReturn(submission: MeterReturnSubmission): Result<Unit>
    suspend fun getUnsyncedSubmissions(): List<Any>
    suspend fun markAsSynced(id: String, type: String)
    suspend fun getCIByTask(taskId: String): CISubmission?
    suspend fun getMIByTask(taskId: String): MISubmission?
    suspend fun getMeterReturnByTask(taskId: String): MeterReturnSubmission?
}
