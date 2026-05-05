package com.wfm.app.di

import android.content.Context
import androidx.room.Room
import com.wfm.app.data.local.WFMDatabase
import com.wfm.app.data.local.dao.*
import com.wfm.app.data.remote.SupabaseConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): WFMDatabase {
        return Room.databaseBuilder(
            context,
            WFMDatabase::class.java,
            "wfm_database"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideTaskDao(db: WFMDatabase): TaskDao = db.taskDao()

    @Provides
    @Singleton
    fun provideUserDao(db: WFMDatabase): UserDao = db.userDao()

    @Provides
    @Singleton
    fun provideMeterDao(db: WFMDatabase): MeterDao = db.meterDao()

    @Provides
    @Singleton
    fun provideCISubmissionDao(db: WFMDatabase): CISubmissionDao = db.ciSubmissionDao()

    @Provides
    @Singleton
    fun provideMISubmissionDao(db: WFMDatabase): MISubmissionDao = db.miSubmissionDao()

    @Provides
    @Singleton
    fun provideMeterReturnDao(db: WFMDatabase): MeterReturnDao = db.meterReturnDao()

    @Provides
    @Singleton
    fun provideSyncQueueDao(db: WFMDatabase): SyncQueueDao = db.syncQueueDao()

    @Provides
    @Singleton
    fun provideSupabaseClient(): SupabaseClient = SupabaseConfig.client
}
