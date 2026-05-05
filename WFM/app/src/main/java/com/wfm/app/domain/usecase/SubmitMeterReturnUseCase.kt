package com.wfm.app.domain.usecase

import com.wfm.app.domain.model.MeterReturnSubmission
import com.wfm.app.domain.repository.SubmissionRepository
import javax.inject.Inject

class SubmitMeterReturnUseCase @Inject constructor(
    private val submissionRepository: SubmissionRepository
) {
    suspend operator fun invoke(submission: MeterReturnSubmission): Result<Unit> {
        if (submission.oldMeterSerial.isBlank()) return Result.failure(IllegalArgumentException("Old meter serial is required"))
        if (submission.oldMeterReading.isBlank()) return Result.failure(IllegalArgumentException("Old meter reading is required"))
        if (submission.condition.isBlank()) return Result.failure(IllegalArgumentException("Condition is required"))
        if (submission.photoPath.isBlank()) return Result.failure(IllegalArgumentException("Photo is required"))
        if (submission.returnedTo.isBlank()) return Result.failure(IllegalArgumentException("Returned-to field is required"))

        return submissionRepository.submitMeterReturn(submission)
    }
}
