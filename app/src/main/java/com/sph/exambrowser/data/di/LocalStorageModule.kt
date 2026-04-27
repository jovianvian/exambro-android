package com.sph.exambrowser.data.di

import android.content.Context
import androidx.room.Room
import com.sph.exambrowser.data.local.room.AppDatabase
import com.sph.exambrowser.data.local.room.ViolationQueueDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LocalStorageModule {
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "sph_exam_browser.db",
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideViolationQueueDao(
        database: AppDatabase,
    ): ViolationQueueDao = database.violationQueueDao()
}
