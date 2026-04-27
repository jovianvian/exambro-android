package com.sph.exambrowser.feature_exam.domain

import com.sph.exambrowser.domain.model.ViolationLog
import com.sph.exambrowser.domain.model.ViolationSeverity
import com.sph.exambrowser.domain.model.ViolationType
import com.sph.exambrowser.domain.repository.ViolationRepository
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ViolationLogger @Inject constructor(
    private val violationRepository: ViolationRepository,
) {
    suspend fun log(
        type: ViolationType,
        severity: ViolationSeverity,
        studentSessionIdentifier: String,
        examId: String,
        courseId: String,
        message: String,
        currentUrl: String,
    ) {
        violationRepository.logViolation(
            ViolationLog(
                id = "vio-${System.currentTimeMillis()}",
                studentSessionIdentifier = studentSessionIdentifier,
                examId = examId,
                courseId = courseId,
                type = type,
                message = message,
                timestamp = Instant.now().toString(),
                currentUrl = currentUrl,
                severity = severity,
                synced = false,
            ),
        )
    }
}
