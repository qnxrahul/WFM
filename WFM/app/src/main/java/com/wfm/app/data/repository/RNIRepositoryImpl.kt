package com.wfm.app.data.repository

import com.wfm.app.data.local.dao.RNIDao
import com.wfm.app.data.local.entity.RNIEntity
import com.wfm.app.domain.model.*
import com.wfm.app.domain.repository.RNIRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RNIRepositoryImpl @Inject constructor(
    private val rniDao: RNIDao
) : RNIRepository {

    override suspend fun reportRNI(rni: RNI): Result<Unit> {
        return try {
            rniDao.insert(rni.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getRNIByUser(userId: String): Flow<List<RNI>> = rniDao.getByUser(userId).map { it.map { e -> e.toDomain() } }
    override fun getRNIByZone(zone: String): Flow<List<RNI>> = rniDao.getByZone(zone).map { it.map { e -> e.toDomain() } }
    override fun getAllRNI(): Flow<List<RNI>> = rniDao.getAll().map { it.map { e -> e.toDomain() } }
    override fun getOpenRNI(): Flow<List<RNI>> = rniDao.getOpen().map { it.map { e -> e.toDomain() } }

    override suspend fun updateRNIStatus(rniId: String, status: RNIStatus, remarks: String?): Result<Unit> {
        return try { rniDao.updateStatus(rniId, status.name); Result.success(Unit) } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun scheduleRevisit(rniId: String, revisitDate: Long): Result<Unit> {
        return try { rniDao.scheduleRevisit(rniId, revisitDate); Result.success(Unit) } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun escalateRNI(rniId: String, escalatedTo: String, remarks: String): Result<Unit> {
        return try { rniDao.escalate(rniId, escalatedTo, remarks); Result.success(Unit) } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun resolveRNI(rniId: String, resolvedBy: String): Result<Unit> {
        return try { rniDao.resolve(rniId, resolvedBy, System.currentTimeMillis()); Result.success(Unit) } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getRNISummary(zone: String?): RNISummary {
        val allRni = if (zone != null) rniDao.getByZone(zone) else rniDao.getAll()
        // Simplified - in production use SQL aggregation
        return RNISummary(0, 0, 0, 0, 0, 0, emptyMap())
    }

    override suspend fun getDueRevisits(userId: String): List<RNI> {
        return rniDao.getDueRevisits(userId, System.currentTimeMillis()).map { it.toDomain() }
    }

    private fun RNI.toEntity() = RNIEntity(id, taskId, consumerId, consumerName, consumerAddress, rniCode.name, customReason, status.name, photoPath, photoUrl, latitude, longitude, attemptNumber, maxAttempts, revisitDate, escalatedTo, escalationRemarks, reportedBy, reportedAt, resolvedAt, resolvedBy, zone, division, feeder)

    private fun RNIEntity.toDomain() = RNI(id, taskId, consumerId, consumerName, consumerAddress, RNICode.valueOf(rniCode), customReason, RNIStatus.valueOf(status), photoPath, photoUrl, latitude, longitude, attemptNumber, maxAttempts, revisitDate, escalatedTo, escalationRemarks, reportedBy, reportedAt, resolvedAt, resolvedBy, zone, division, feeder)
}
