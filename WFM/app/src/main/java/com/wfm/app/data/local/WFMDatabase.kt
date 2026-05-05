package com.wfm.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.wfm.app.data.local.dao.*
import com.wfm.app.data.local.entity.*

@Database(
    entities = [
        TaskEntity::class,
        UserEntity::class,
        MeterEntity::class,
        CISubmissionEntity::class,
        MISubmissionEntity::class,
        MeterReturnEntity::class,
        SyncQueueEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class WFMDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun userDao(): UserDao
    abstract fun meterDao(): MeterDao
    abstract fun ciSubmissionDao(): CISubmissionDao
    abstract fun miSubmissionDao(): MISubmissionDao
    abstract fun meterReturnDao(): MeterReturnDao
    abstract fun syncQueueDao(): SyncQueueDao
}
