package com.wfm.app.domain.usecase

import com.wfm.app.domain.model.RNI
import com.wfm.app.domain.model.RNICode
import com.wfm.app.domain.model.TaskStatus
import com.wfm.app.domain.repository.RNIRepository
import com.wfm.app.domain.repository.TaskRepository
import javax.inject.Inject

class ReportRNIUseCase @Inject constructor(
    private val rniRepository: RNIRepository,
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(rni: RNI): Result<Unit> {
        if (rni.rniCode == RNICode.RNI_OTHER && rni.customReason.isNullOrBlank()) {
            return Result.failure(IllegalArgumentException("Please specify the reason"))
        }
        if (rni.photoPath.isBlank()) return Result.failure(IllegalArgumentException("Photo evidence required"))
        if (rni.latitude == 0.0 && rni.longitude == 0.0) return Result.failure(IllegalArgumentException("GPS required"))

        val result = rniRepository.reportRNI(rni)
        if (result.isSuccess) {
            taskRepository.updateTaskStatus(rni.taskId, TaskStatus.REJECTED)
        }
        return result
    }
}
