package com.wfm.app.domain.usecase

import com.wfm.app.domain.model.MISubmission
import com.wfm.app.domain.model.TaskStatus
import com.wfm.app.domain.repository.SubmissionRepository
import com.wfm.app.domain.repository.TaskRepository
import javax.inject.Inject

class SubmitMIUseCase @Inject constructor(
    private val submissionRepository: SubmissionRepository,
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(submission: MISubmission): Result<Unit> {
        if (submission.newMeterSerial.isBlank()) return Result.failure(IllegalArgumentException("New meter serial is required"))
        if (submission.photoBeforePath.isBlank()) return Result.failure(IllegalArgumentException("Photo before installation is required"))
        if (submission.photoAfterPath.isBlank()) return Result.failure(IllegalArgumentException("Photo after installation is required"))
        if (submission.latitude == 0.0 && submission.longitude == 0.0) return Result.failure(IllegalArgumentException("GPS location is required"))

        val result = submissionRepository.submitMI(submission)
        if (result.isSuccess) {
            taskRepository.updateTaskStatus(submission.taskId, TaskStatus.MI_COMPLETED)
        }
        return result
    }
}
