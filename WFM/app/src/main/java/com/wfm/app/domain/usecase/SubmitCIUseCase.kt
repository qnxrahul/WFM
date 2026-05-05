package com.wfm.app.domain.usecase

import com.wfm.app.domain.model.CISubmission
import com.wfm.app.domain.model.TaskStatus
import com.wfm.app.domain.repository.SubmissionRepository
import com.wfm.app.domain.repository.TaskRepository
import javax.inject.Inject

class SubmitCIUseCase @Inject constructor(
    private val submissionRepository: SubmissionRepository,
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(submission: CISubmission): Result<Unit> {
        if (submission.consumerName.isBlank()) return Result.failure(IllegalArgumentException("Consumer name is required"))
        if (submission.address.isBlank()) return Result.failure(IllegalArgumentException("Address is required"))
        if (submission.photoPath.isBlank()) return Result.failure(IllegalArgumentException("Photo is required"))
        if (submission.latitude == 0.0 && submission.longitude == 0.0) return Result.failure(IllegalArgumentException("GPS location is required"))

        val result = submissionRepository.submitCI(submission)
        if (result.isSuccess) {
            taskRepository.updateTaskStatus(submission.taskId, TaskStatus.CI_COMPLETED)
        }
        return result
    }
}
