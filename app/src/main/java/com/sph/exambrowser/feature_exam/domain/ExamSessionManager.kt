package com.sph.exambrowser.feature_exam.domain

import com.sph.exambrowser.data.local.datastore.SessionDataStoreManager
import com.sph.exambrowser.domain.model.ExamSession
import com.sph.exambrowser.domain.repository.ExamRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@Singleton
class ExamSessionManager @Inject constructor(
    private val examRepository: ExamRepository,
    private val sessionStore: SessionDataStoreManager,
) {
    val activeSessionIdFlow: Flow<String?> = sessionStore.currentExamSessionIdFlow
    val hasActiveSessionFlow: Flow<Boolean> = activeSessionIdFlow.map { !it.isNullOrBlank() }

    suspend fun ensureActiveSession(
        examId: String,
        studentId: String,
    ): ExamSession {
        val current = examRepository.getActiveExamSession().first()
        if (current != null) return current
        return examRepository.startExamSession(examId = examId, studentId = studentId)
    }

    suspend fun endActiveSession() {
        examRepository.clearActiveSession()
    }
}
