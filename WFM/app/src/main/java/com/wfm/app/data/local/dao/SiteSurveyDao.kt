package com.wfm.app.data.local.dao

import androidx.room.*
import com.wfm.app.data.local.entity.SiteSurveyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SiteSurveyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SiteSurveyEntity)

    @Query("SELECT * FROM site_surveys WHERE surveyedBy = :userId ORDER BY surveyedAt DESC")
    fun getSurveysByUser(userId: String): Flow<List<SiteSurveyEntity>>

    @Query("SELECT * FROM site_surveys WHERE taskId = :taskId LIMIT 1")
    suspend fun getByTask(taskId: String): SiteSurveyEntity?

    @Query("SELECT * FROM site_surveys WHERE isSynced = 0")
    suspend fun getUnsynced(): List<SiteSurveyEntity>

    @Query("UPDATE site_surveys SET isSynced = 1 WHERE id = :id")
    suspend fun markSynced(id: String)
}
