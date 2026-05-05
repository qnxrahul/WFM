package com.wfm.app.domain.repository

import com.wfm.app.domain.model.Meter
import kotlinx.coroutines.flow.Flow

interface MeterRepository {
    fun getMetersByProject(projectId: String): Flow<List<Meter>>
    suspend fun getMeterBySerial(serial: String): Meter?
    suspend fun importMetersFromCsv(csvContent: String): Result<Int>
    suspend fun updateMeter(meter: Meter)
    fun getUnallocatedMeters(projectId: String): Flow<List<Meter>>
}
