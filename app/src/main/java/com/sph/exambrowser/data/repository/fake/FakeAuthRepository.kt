package com.sph.exambrowser.data.repository.fake

import com.sph.exambrowser.data.local.datastore.AdminSessionCache
import com.sph.exambrowser.data.local.datastore.SessionDataStoreManager
import com.sph.exambrowser.data.mock.MockData
import com.sph.exambrowser.domain.model.AdminUser
import com.sph.exambrowser.domain.model.StudentProfile
import com.sph.exambrowser.domain.model.UserRole
import com.sph.exambrowser.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class FakeAuthRepository @Inject constructor(
    private val sessionStore: SessionDataStoreManager,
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
        return sessionStore.adminSessionFlow.map { cache -> cache?.toDomain() }
    }

    override suspend fun setCurrentRole(role: UserRole) {
        sessionStore.setCurrentRole(role.name)
    }

    override suspend fun loginAdmin(username: String, password: String): Result<AdminUser> {
        if (username.isBlank() || password.length < 4) {
            return Result.failure(IllegalArgumentException("Invalid admin credentials"))
        }
        val admin = MockData.adminUser.copy(email = "$username@sph.sch.id")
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
        return Result.success(admin)
    }

    override suspend fun logoutAdmin() {
        sessionStore.clearAdminSession()
    }

    override suspend fun getStudentProfile(studentId: String): StudentProfile {
        return MockData.studentProfile.copy(id = studentId)
    }
}

private fun AdminSessionCache.toDomain(): AdminUser {
    return AdminUser(
        id = id,
        fullName = fullName,
        email = email,
        token = token,
        isSuperAdmin = isSuperAdmin,
        lastLoginAt = lastLoginAt,
    )
}
