package com.sph.exambrowser.data.repository.fake

import com.sph.exambrowser.data.local.room.ViolationQueueDao
import com.sph.exambrowser.data.local.room.ViolationQueueEntity
import com.sph.exambrowser.data.mock.MockData
import com.sph.exambrowser.core.network.NetworkMonitor
import com.sph.exambrowser.domain.model.ViolationLog
import com.sph.exambrowser.domain.model.ViolationType
import com.sph.exambrowser.domain.repository.ViolationRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@Singleton
class FakeViolationRepository @Inject constructor(
    private val queueDao: ViolationQueueDao,
    private val networkMonitor: NetworkMonitor,
) : ViolationRepository {
    private val violationsState = MutableStateFlow(MockData.violationLogs.toList())

    override fun getViolationLogs(
        sessionId: String?,
        type: ViolationType?,
    ): Flow<List<ViolationLog>> {
        return violationsState.asStateFlow().map { logs ->
            logs.filter { log ->
                val sessionMatch = sessionId == null || log.studentSessionIdentifier.startsWith(sessionId)
                val typeMatch = type == null || log.type == type
                sessionMatch && typeMatch
            }
        }
    }

    override suspend fun logViolation(violation: ViolationLog) {
        val isOnline = networkMonitor.isOnline.first()
        val localLog = violation.copy(synced = false)
        val updated = violationsState.value.toMutableList().apply { add(0, localLog) }
        violationsState.value = updated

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

        if (isOnline) {
            queueDao.markSynced(queueId)
            violationsState.value = violationsState.value.map { log ->
                if (log.id == violation.id) log.copy(synced = true) else log
            }
        }
    }

    override suspend fun syncPendingViolations() {
        val isOnline = networkMonitor.isOnline.first()
        if (!isOnline) return

        val pending = queueDao.getUnsynced()
        pending.forEach { entity ->
            queueDao.markSynced(entity.id)
            violationsState.value = violationsState.value.map { log ->
                if (log.id == entity.violationId) log.copy(synced = true) else log
            }
        }
    }
}
