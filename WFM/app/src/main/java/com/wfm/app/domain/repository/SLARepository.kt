package com.wfm.app.domain.repository

import com.wfm.app.domain.model.DailyTarget
import com.wfm.app.domain.model.SLAMetrics
import com.wfm.app.domain.model.WorkerPerformance
import kotlinx.coroutines.flow.Flow

interface SLARepository {
    fun getDailyTargets(date: String): Flow<List<DailyTarget>>
    fun getMyDailyTarget(userId: String, date: String): Flow<DailyTarget?>
    suspend fun getSLAMetrics(projectId: String): SLAMetrics
    suspend fun getAllSLAMetrics(): List<SLAMetrics>
    fun getWorkerPerformance(userId: String): Flow<WorkerPerformance>
    fun getTeamPerformance(supervisorId: String): Flow<List<WorkerPerformance>>
    suspend fun setDailyTarget(userId: String, target: Int)
}
