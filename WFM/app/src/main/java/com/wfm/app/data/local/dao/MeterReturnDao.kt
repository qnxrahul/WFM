package com.wfm.app.data.local.dao

import androidx.room.*
import com.wfm.app.data.local.entity.MeterReturnEntity

@Dao
interface MeterReturnDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MeterReturnEntity)

    @Query("SELECT * FROM meter_returns WHERE taskId = :taskId LIMIT 1")
    suspend fun getByTask(taskId: String): MeterReturnEntity?

    @Query("SELECT * FROM meter_returns WHERE isSynced = 0")
    suspend fun getUnsynced(): List<MeterReturnEntity>

    @Query("UPDATE meter_returns SET isSynced = 1, photoUrl = :photoUrl WHERE id = :id")
    suspend fun markSynced(id: String, photoUrl: String?)
}
