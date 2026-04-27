package com.sph.exambrowser.data.repository.remote

import com.sph.exambrowser.data.local.datastore.SessionDataStoreManager
import com.sph.exambrowser.data.local.room.ViolationQueueDao
import com.sph.exambrowser.data.local.room.ViolationQueueEntity
import com.sph.exambrowser.data.remote.api.AdminApi
import com.sph.exambrowser.data.remote.api.ViolationApi
import com.sph.exambrowser.data.remote.api.toDomain
import com.sph.exambrowser.data.remote.api.toLogViolationRequest
import com.sph.exambrowser.data.repository.fake.FakeViolationRepository
import com.sph.exambrowser.core.network.NetworkMonitor
import com.sph.exambrowser.domain.model.ViolationLog
import com.sph.exambrowser.domain.model.ViolationType
import com.sph.exambrowser.domain.repository.ViolationRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@Singleton
class LaravelViolationRepository @Inject constructor(
    private val violationApi: ViolationApi,
    private val adminApi: AdminApi,
    private val queueDao: ViolationQueueDao,
    private val networkMonitor: NetworkMonitor,
    private val sessionStore: SessionDataStoreManager,
    private val fakeRepository: FakeViolationRepository,
) : ViolationRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val violationsState = MutableStateFlow<List<ViolationLog>>(emptyList())

    init {
        if (shouldUseFakeBackend()) {
            scope.launch {
                fakeRepository.getViolationLogs().collect { violationsState.value = it }
            }
        } else {
            scope.launch {
                runCatching { refreshRemoteViolations() }
            }
        }
    }

    override fun getViolationLogs(
        sessionId: String?,
        type: ViolationType?,
    ): Flow<List<ViolationLog>> {
        if (!shouldUseFakeBackend()) {
            scope.launch {
                runCatching { refreshRemoteViolations() }
            }
        }

        return violationsState.asStateFlow().map { logs ->
            logs.filter { log ->
                val sessionMatch = sessionId == null || log.studentSessionIdentifier.contains(sessionId, ignoreCase = true)
                val typeMatch = type == null || log.type == type
                sessionMatch && typeMatch
            }
        }
    }

    override suspend fun logViolation(violation: ViolationLog) {
        if (shouldUseFakeBackend()) {
            fakeRepository.logViolation(violation)
            return
        }

        val localLog = violation.copy(synced = false)
        violationsState.value = listOf(localLog) + violationsState.value

        val queueId = queueDao.insert(
            ViolationQueueEntity(
                violationId = violation.id,
                studentSessionIdentifier = violation.studentSessionIdentifier,
                examId = violation.examId,
                courseId = violation.courseId,
                type = violation.type.name,
                severity = violation.severity.name,
                message = violation.message,
                timestamp = violation.timestamp,
                currentUrl = violation.currentUrl,
                synced = false,
            ),
        )

        val online = networkMonitor.isOnline.first()
        if (!online) return

        val sessionIdRaw = sessionStore.currentExamSessionIdFlow.first().orEmpty()
        val request = violation.toLogViolationRequest(
            examSessionId = sessionIdRaw.toApiSessionId(),
            examId = violation.examId.toApiExamId(),
            studentId = violation.studentSessionIdentifier.toApiStudentId(),
        )

        runCatching {
            violationApi.logViolation(request)
        }.onSuccess {
            queueDao.markSynced(queueId)
            violationsState.value = violationsState.value.map { log ->
                if (log.id == violation.id) log.copy(synced = true) else log
            }
        }.onFailure { ex ->
            logRemoteError("Violation.logViolation", ex)
        }
    }

    override suspend fun syncPendingViolations() {
        if (shouldUseFakeBackend()) {
            fakeRepository.syncPendingViolations()
            return
        }

        val online = networkMonitor.isOnline.first()
        if (!online) return

        val pending = queueDao.getUnsynced()
        val sessionIdRaw = sessionStore.currentExamSessionIdFlow.first().orEmpty()

        pending.forEach { entity ->
            val request = ViolationLog(
                id = entity.violationId,
                studentSessionIdentifier = entity.studentSessionIdentifier,
                examId = entity.examId,
                courseId = entity.courseId,
                type = runCatching { ViolationType.valueOf(entity.type) }.getOrDefault(ViolationType.PAGE_LEAVE_ATTEMPT),
                message = entity.message,
                timestamp = entity.timestamp,
                currentUrl = entity.currentUrl,
                severity = runCatching {
                    com.sph.exambrowser.domain.model.ViolationSeverity.valueOf(entity.severity)
                }.getOrDefault(com.sph.exambrowser.domain.model.ViolationSeverity.MEDIUM),
                synced = false,
            ).toLogViolationRequest(
                examSessionId = sessionIdRaw.toApiSessionId(),
                examId = entity.examId.toApiExamId(),
                studentId = entity.studentSessionIdentifier.toApiStudentId(),
            )

            runCatching {
                violationApi.logViolation(request)
            }.onSuccess {
                queueDao.markSynced(entity.id)
                violationsState.value = violationsState.value.map { log ->
                    if (log.id == entity.violationId) log.copy(synced = true) else log
                }
            }.onFailure { ex ->
                logRemoteError("Violation.syncPending", ex)
            }
        }

        runCatching { refreshRemoteViolations() }.onFailure { ex ->
            logRemoteError("Violation.refreshAfterSync", ex)
        }
    }

    private suspend fun refreshRemoteViolations() {
        val response = adminApi.getViolations(perPage = 50)
        if (!response.success) {
            throw IllegalStateException(response.message.ifBlank { "Failed to fetch violations." })
        }

        val mapped = response.data.orEmpty().map { it.toDomain() }
        violationsState.value = mapped
    }
}
