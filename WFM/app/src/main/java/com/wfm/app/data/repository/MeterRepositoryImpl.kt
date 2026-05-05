package com.wfm.app.data.repository

import com.wfm.app.data.local.dao.MeterDao
import com.wfm.app.data.local.entity.MeterEntity
import com.wfm.app.domain.model.Meter
import com.wfm.app.domain.repository.MeterRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.BufferedReader
import java.io.StringReader
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MeterRepositoryImpl @Inject constructor(
    private val meterDao: MeterDao,
    private val supabaseClient: SupabaseClient
) : MeterRepository {

    override fun getMetersByProject(projectId: String): Flow<List<Meter>> {
        return meterDao.getMetersByProject(projectId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getMeterBySerial(serial: String): Meter? {
        return meterDao.getMeterBySerial(serial)?.toDomain()
    }

    override suspend fun importMetersFromCsv(csvContent: String): Result<Int> {
        return try {
            val reader = BufferedReader(StringReader(csvContent))
            val header = reader.readLine() ?: return Result.failure(Exception("Empty CSV"))
            val columns = header.split(",").map { it.trim().lowercase() }

            val serialIdx = columns.indexOf("serial_number")
            val makeIdx = columns.indexOf("make")
            val typeIdx = columns.indexOf("type")
            val projectIdx = columns.indexOf("project_id")

            if (serialIdx == -1 || makeIdx == -1 || typeIdx == -1 || projectIdx == -1) {
                return Result.failure(Exception("CSV must have columns: serial_number, make, type, project_id"))
            }

            val meters = mutableListOf<MeterEntity>()
            var line = reader.readLine()
            while (line != null) {
                if (line.isNotBlank()) {
                    val parts = line.split(",").map { it.trim() }
                    if (parts.size > maxOf(serialIdx, makeIdx, typeIdx, projectIdx)) {
                        meters.add(
                            MeterEntity(
                                id = UUID.randomUUID().toString(),
                                serialNumber = parts[serialIdx],
                                make = parts[makeIdx],
                                type = parts[typeIdx],
                                allocated = false,
                                installed = false,
                                projectId = parts[projectIdx],
                                assignedTaskId = null
                            )
                        )
                    }
                }
                line = reader.readLine()
            }
            reader.close()

            meterDao.insertMeters(meters)

            // Sync to Supabase
            try {
                for (meter in meters) {
                    supabaseClient.postgrest["meters"].insert(
                        mapOf(
                            "id" to meter.id,
                            "serial_number" to meter.serialNumber,
                            "make" to meter.make,
                            "type" to meter.type,
                            "allocated" to meter.allocated,
                            "installed" to meter.installed,
                            "project_id" to meter.projectId
                        )
                    )
                }
            } catch (_: Exception) { }

            Result.success(meters.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateMeter(meter: Meter) {
        meterDao.updateMeter(MeterEntity.fromDomain(meter))
    }

    override fun getUnallocatedMeters(projectId: String): Flow<List<Meter>> {
        return meterDao.getUnallocatedMeters(projectId).map { entities ->
            entities.map { it.toDomain() }
        }
    }
}
