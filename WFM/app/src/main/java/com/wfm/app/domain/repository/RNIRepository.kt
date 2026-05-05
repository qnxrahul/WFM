package com.wfm.app.domain.repository

import com.wfm.app.domain.model.RNI
import com.wfm.app.domain.model.RNIStatus
import com.wfm.app.domain.model.RNISummary
import kotlinx.coroutines.flow.Flow

interface RNIRepository {
    suspend fun reportRNI(rni: RNI): Result<Unit>
    fun getRNIByUser(userId: String): Flow<List<RNI>>
    fun getRNIByZone(zone: String): Flow<List<RNI>>
    fun getAllRNI(): Flow<List<RNI>>
    fun getOpenRNI(): Flow<List<RNI>>
    suspend fun updateRNIStatus(rniId: String, status: RNIStatus, remarks: String?): Result<Unit>
    suspend fun scheduleRevisit(rniId: String, revisitDate: Long): Result<Unit>
    suspend fun escalateRNI(rniId: String, escalatedTo: String, remarks: String): Result<Unit>
    suspend fun resolveRNI(rniId: String, resolvedBy: String): Result<Unit>
    suspend fun getRNISummary(zone: String?): RNISummary
    suspend fun getDueRevisits(userId: String): List<RNI>
}
