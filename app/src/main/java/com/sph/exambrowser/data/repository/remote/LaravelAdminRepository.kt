package com.sph.exambrowser.data.repository.remote

import com.sph.exambrowser.data.remote.api.AdminApi
import com.sph.exambrowser.data.remote.api.UpdateEntryCodeRequestDto
import com.sph.exambrowser.data.remote.api.UpdateExitCodeRequestDto
import com.sph.exambrowser.data.remote.api.toDomain
import com.sph.exambrowser.data.repository.fake.FakeAdminRepository
import com.sph.exambrowser.domain.model.ActiveStudentSession
import com.sph.exambrowser.domain.model.DashboardSummary
import com.sph.exambrowser.domain.model.ExamCodeConfig
import com.sph.exambrowser.domain.repository.AdminRepository
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Singleton
class LaravelAdminRepository @Inject constructor(
    private val adminApi: AdminApi,
    private val fakeRepository: FakeAdminRepository,
) : AdminRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val dashboardState = MutableStateFlow(com.sph.exambrowser.data.mock.MockData.dashboardSummary)

    init {
        scope.launch {
            runCatching { refreshDashboard() }
        }
    }

    override fun getDashboardSummary(): Flow<DashboardSummary> {
        scope.launch {
            runCatching { refreshDashboard() }
        }
        return dashboardState.asStateFlow()
    }

    override fun getActiveStudentSessions(): Flow<List<ActiveStudentSession>> {
        return fakeRepository.getActiveStudentSessions()
    }

    override suspend fun getExamCodeConfigs(): List<ExamCodeConfig> {
        return fakeRepository.getExamCodeConfigs()
    }

    override suspend fun updateExamCodeConfig(config: ExamCodeConfig): ExamCodeConfig {
        if (shouldUseFakeBackend()) {
            return fakeRepository.updateExamCodeConfig(config)
        }

        return try {
            val examId = config.examId.toApiExamId()
            val entryResponse = adminApi.updateEntryCode(
                examId = examId,
                request = UpdateEntryCodeRequestDto(entryCode = config.entryCode),
            )
            if (!entryResponse.success) {
                throw IllegalStateException(entryResponse.message.ifBlank { "Failed to update entry code." })
            }

            val exitResponse = adminApi.updateExitCode(
                examId = examId,
                request = UpdateExitCodeRequestDto(exitCode = config.exitCode),
            )
            if (!exitResponse.success) {
                throw IllegalStateException(exitResponse.message.ifBlank { "Failed to update exit code." })
            }

            val updated = config.copy(updatedAt = Instant.now().toString())
            fakeRepository.updateExamCodeConfig(updated)
        } catch (ex: Throwable) {
            logRemoteError("Admin.updateExamCodeConfig", ex)
            if (ex.shouldFallbackToFake()) {
                fakeRepository.updateExamCodeConfig(config)
            } else {
                throw IllegalStateException(ex.toRepositoryMessage("Failed to update exam codes."), ex)
            }
        }
    }

    private suspend fun refreshDashboard() {
        if (shouldUseFakeBackend()) {
            dashboardState.value = fakeRepository.getDashboardSummary().first()
            return
        }

        try {
            val response = adminApi.getDashboardSummary()
            val payload = response.data
                ?: throw IllegalStateException(response.message.ifBlank { "Failed to fetch dashboard." })
            dashboardState.value = payload.toDomain()
        } catch (ex: Throwable) {
            logRemoteError("Admin.getDashboardSummary", ex)
            if (ex.shouldFallbackToFake()) {
                dashboardState.value = fakeRepository.getDashboardSummary().first()
            } else {
                throw IllegalStateException(ex.toRepositoryMessage("Failed to fetch dashboard."), ex)
            }
        }
    }
}
