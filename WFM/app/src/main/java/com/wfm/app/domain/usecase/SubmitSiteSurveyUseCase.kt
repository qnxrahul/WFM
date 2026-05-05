package com.wfm.app.domain.usecase

import com.wfm.app.domain.model.SiteSurvey
import com.wfm.app.domain.repository.SiteSurveyRepository
import javax.inject.Inject

class SubmitSiteSurveyUseCase @Inject constructor(
    private val repository: SiteSurveyRepository
) {
    suspend operator fun invoke(survey: SiteSurvey): Result<Unit> {
        if (survey.consumerMobile.isBlank()) return Result.failure(IllegalArgumentException("Consumer mobile required"))
        if (survey.premisesPhotoPath.isBlank()) return Result.failure(IllegalArgumentException("Premises photo required"))
        if (survey.meterLocationPhotoPath.isBlank()) return Result.failure(IllegalArgumentException("Meter location photo required"))
        if (survey.latitude == 0.0 && survey.longitude == 0.0) return Result.failure(IllegalArgumentException("GPS required"))
        return repository.submitSurvey(survey)
    }
}
