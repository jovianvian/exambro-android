package com.sph.exambrowser.data.di

import com.sph.exambrowser.data.repository.remote.LaravelAdminRepository
import com.sph.exambrowser.data.repository.remote.LaravelAuthRepository
import com.sph.exambrowser.data.repository.remote.LaravelConfigRepository
import com.sph.exambrowser.data.repository.remote.LaravelExamRepository
import com.sph.exambrowser.data.repository.remote.LaravelViolationRepository
import com.sph.exambrowser.domain.repository.AdminRepository
import com.sph.exambrowser.domain.repository.AuthRepository
import com.sph.exambrowser.domain.repository.ConfigRepository
import com.sph.exambrowser.domain.repository.ExamRepository
import com.sph.exambrowser.domain.repository.ViolationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: LaravelAuthRepository,
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindExamRepository(
        impl: LaravelExamRepository,
    ): ExamRepository

    @Binds
    @Singleton
    abstract fun bindAdminRepository(
        impl: LaravelAdminRepository,
    ): AdminRepository

    @Binds
    @Singleton
    abstract fun bindViolationRepository(
        impl: LaravelViolationRepository,
    ): ViolationRepository

    @Binds
    @Singleton
    abstract fun bindConfigRepository(
        impl: LaravelConfigRepository,
    ): ConfigRepository
}
