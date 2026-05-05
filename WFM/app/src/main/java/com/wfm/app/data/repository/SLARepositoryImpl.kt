package com.wfm.app.data.repository

import com.wfm.app.data.local.dao.SLADao
import com.wfm.app.data.local.entity.DailyTargetEntity
import com.wfm.app.domain.model.DailyTarget
import com.wfm.app.domain.model.SLAMetrics
import com.wfm.app.domain.model.WorkerPerformance
import com.wfm.app.domain.repository.SLARepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SLARepositoryImpl @Inject constructor(
    private val slaDao: SLADao
) : SLARepository {

    override fun getDailyTargets(date: String): Flow<List<DailyTarget>> {
        return slaDao.getDailyTargets(date).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getMyDailyTarget(userId: String, date: String): Flow<DailyTarget?> {
        return slaDao.getMyTarget(userId, date).map { it?.toDomain() }
    }

    override suspend fun getSLAMetrics(projectId: String): SLAMetrics {
        // Aggregate from tasks table in production
        return SLAMetrics(projectId, "", 0, 8, 0f, 0, 0, 0, 0L, true, 0)
    }

    override suspend fun getAllSLAMetrics(): List<SLAMetrics> = emptyList()

    override fun getWorkerPerformance(userId: String): Flow<WorkerPerformance> {
        return slaDao.getDailyTargets("").map { _ ->
            WorkerPerformance(userId, "", 0, 0, 0, 0f, 8, 0f, 0, "")
        }
    }

    override fun getTeamPerformance(supervisorId: String): Flow<List<WorkerPerformance>> {
        return slaDao.getDailyTargets("").map { emptyList() }
    }

    override suspend fun setDailyTarget(userId: String, target: Int) {
        // Update target for user
    }

    private fun DailyTargetEntity.toDomain() = DailyTarget(
        userId = userId, userName = userName, date = date,
        targetCount = targetCount, completedCount = completedCount,
        rniCount = rniCount, rejectedCount = rejectedCount,
        achievementPercentage = if (targetCount > 0) (completedCount.toFloat() / targetCount * 100) else 0f
    )
}
