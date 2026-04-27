package com.sph.exambrowser.data.repository.remote

import com.sph.exambrowser.data.local.datastore.AdminSessionCache
import com.sph.exambrowser.data.local.datastore.SessionDataStoreManager
import com.sph.exambrowser.data.remote.api.AdminLoginRequestDto
import com.sph.exambrowser.data.remote.api.AuthApi
import com.sph.exambrowser.data.remote.api.toDomain
import com.sph.exambrowser.data.repository.fake.FakeAuthRepository
import com.sph.exambrowser.domain.model.AdminUser
import com.sph.exambrowser.domain.model.StudentProfile
import com.sph.exambrowser.domain.model.UserRole
import com.sph.exambrowser.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class LaravelAuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val sessionStore: SessionDataStoreManager,
    private val fakeRepository: FakeAuthRepository,
) : AuthRepository {
    override fun getCurrentRole(): Flow<UserRole?> {
        return sessionStore.currentRoleFlow.map { raw ->
            when (raw) {
                UserRole.STUDENT.name -> UserRole.STUDENT
                UserRole.ADMIN.name -> UserRole.ADMIN
                else -> null
            }
        }
    }

    override fun getAdminSession(): Flow<AdminUser?> {
        return sessionStore.adminSessionFlow.map { cache ->
            cache?.let {
                AdminUser(
                    id = it.id,
                    fullName = it.fullName,
                    email = it.email,
                    token = it.token,
                    isSuperAdmin = it.isSuperAdmin,
                    lastLoginAt = it.lastLoginAt,
                )
            }
        }
    }

    override suspend fun setCurrentRole(role: UserRole) {
        sessionStore.setCurrentRole(role.name)
    }

    override suspend fun loginAdmin(
        username: String,
        password: String,
    ): Result<AdminUser> {
        if (shouldUseFakeBackend()) {
            return fakeRepository.loginAdmin(username, password)
        }

        return try {
            val email = username.trim().let { input ->
                if ("@" in input) input else "$input@sph.local"
            }
            val response = authApi.loginAdmin(
                AdminLoginRequestDto(
                    email = email,
                    password = password,
                    deviceName = "android-app",
                ),
            )

            val payload = response.data
            if (!response.success || payload == null) {
                Result.failure(IllegalStateException(response.message.ifBlank { "Admin login failed." }))
            } else {
                val admin = payload.toDomain()
                sessionStore.saveAdminSession(
                    AdminSessionCache(
                        id = admin.id,
                        fullName = admin.fullName,
                        email = admin.email,
                        token = admin.token,
                        isSuperAdmin = admin.isSuperAdmin,
                        lastLoginAt = admin.lastLoginAt,
                    ),
                )
                setCurrentRole(UserRole.ADMIN)
                Result.success(admin)
            }
        } catch (ex: Throwable) {
            logRemoteError("Auth.loginAdmin", ex)
            if (ex.shouldFallbackToFake()) {
                fakeRepository.loginAdmin(username, password)
            } else {
                Result.failure(IllegalStateException(ex.toRepositoryMessage("Admin login failed."), ex))
            }
        }
    }

    override suspend fun logoutAdmin() {
        sessionStore.clearAdminSession()
    }

    override suspend fun getStudentProfile(studentId: String): StudentProfile {
        return fakeRepository.getStudentProfile(studentId)
    }
}
