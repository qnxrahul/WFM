package com.wfm.app.di

import android.content.Context
import androidx.room.Room
import com.wfm.app.data.local.WFMDatabase
import com.wfm.app.data.local.dao.MeterDao
import com.wfm.app.data.local.dao.TaskDao
import com.wfm.app.data.local.dao.UserDao
import com.wfm.app.data.repository.AuthRepositoryImpl
import com.wfm.app.domain.repository.AuthRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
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
        ).build()
    }

    @Provides
    fun provideTaskDao(db: WFMDatabase): TaskDao = db.taskDao()

    @Provides
    fun provideUserDao(db: WFMDatabase): UserDao = db.userDao()

    @Provides
    fun provideMeterDao(db: WFMDatabase): MeterDao = db.meterDao()

    @Provides
    @Singleton
    fun provideAuthRepository(userDao: UserDao): AuthRepository {
        return AuthRepositoryImpl(userDao)
    }
}
