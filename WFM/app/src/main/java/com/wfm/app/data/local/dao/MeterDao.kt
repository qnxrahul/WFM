package com.wfm.app.data.local.dao

import androidx.room.*
import com.wfm.app.data.local.entity.MeterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MeterDao {
    @Query("SELECT * FROM meters WHERE projectId = :projectId")
    fun getMetersByProject(projectId: String): Flow<List<MeterEntity>>

    @Query("SELECT * FROM meters WHERE serialNumber = :serial LIMIT 1")
    suspend fun getMeterBySerial(serial: String): MeterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeters(meters: List<MeterEntity>)

    @Update
    suspend fun updateMeter(meter: MeterEntity)

    @Query("SELECT * FROM meters WHERE projectId = :projectId AND allocated = 0")
    fun getUnallocatedMeters(projectId: String): Flow<List<MeterEntity>>
}
