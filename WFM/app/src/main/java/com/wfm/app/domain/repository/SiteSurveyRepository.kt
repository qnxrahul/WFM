package com.wfm.app.domain.repository

import com.wfm.app.domain.model.SiteSurvey
import kotlinx.coroutines.flow.Flow

interface SiteSurveyRepository {
    suspend fun submitSurvey(survey: SiteSurvey): Result<Unit>
    fun getSurveysByUser(userId: String): Flow<List<SiteSurvey>>
    suspend fun getSurveyByTask(taskId: String): SiteSurvey?
    fun getPendingSurveys(): Flow<List<SiteSurvey>>
    suspend fun getUnsyncedSurveys(): List<SiteSurvey>
    suspend fun markSynced(id: String)
}
