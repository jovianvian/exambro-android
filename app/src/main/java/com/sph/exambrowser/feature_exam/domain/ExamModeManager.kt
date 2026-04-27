package com.sph.exambrowser.feature_exam.domain

import com.sph.exambrowser.core.config.AppMockDefaults
import com.sph.exambrowser.data.local.datastore.SessionDataStoreManager
import com.sph.exambrowser.domain.model.ViolationSeverity
import com.sph.exambrowser.domain.model.ViolationType
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

@Singleton
class ExamModeManager @Inject constructor(
    private val sessionStore: SessionDataStoreManager,
    private val violationLogger: ViolationLogger,
) {
    val examModeActiveFlow: Flow<Boolean> = sessionStore.examModeActiveFlow
    val leaveAppDetectedFlow: Flow<Boolean> = sessionStore.leaveAppDetectedFlow

    suspend fun enableExamMode() {
        sessionStore.setExamModeActive(true)
    }

    suspend fun disableExamMode() {
        sessionStore.setExamModeActive(false)
        sessionStore.setLeaveAppDetected(false)
    }

    suspend fun onAppBackgroundedWhileExamMode() {
        logLeaveEvent(
            type = ViolationType.APP_BACKGROUND,
            message = "App moved to background while exam mode active.",
        )
    }

    suspend fun onAppMinimizedWhileExamMode() {
        logLeaveEvent(
            type = ViolationType.APP_MINIMIZED,
            message = "App minimized while exam mode active.",
        )
    }

    private suspend fun logLeaveEvent(
        type: ViolationType,
        message: String,
    ) {
        val isActive = sessionStore.examModeActiveFlow.first()
        if (!isActive) return

        val sessionId = sessionStore.currentExamSessionIdFlow.first() ?: "unknown-session"
        sessionStore.setLeaveAppDetected(true)
        violationLogger.log(
            type = type,
            severity = ViolationSeverity.MEDIUM,
            studentSessionIdentifier = sessionId,
            examId = AppMockDefaults.DEFAULT_EXAM_ID,
            courseId = AppMockDefaults.DEFAULT_COURSE_ID,
            message = message,
            currentUrl = "",
        )
    }
}
