package com.wfm.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.wfm.app.data.local.dao.TaskDao
import com.wfm.app.data.local.dao.UserDao
import com.wfm.app.data.local.dao.MeterDao
import com.wfm.app.data.local.entity.TaskEntity
import com.wfm.app.data.local.entity.UserEntity
import com.wfm.app.data.local.entity.MeterEntity
import com.wfm.app.data.local.entity.SyncQueueEntity

@Database(
    entities = [TaskEntity::class, UserEntity::class, MeterEntity::class, SyncQueueEntity::class],
    version = 1,
    exportSchema = true
)
abstract class WFMDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun userDao(): UserDao
    abstract fun meterDao(): MeterDao
}
