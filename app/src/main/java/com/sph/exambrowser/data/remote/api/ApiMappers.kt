package com.sph.exambrowser.data.remote.api

import com.sph.exambrowser.domain.model.AdminUser
import com.sph.exambrowser.domain.model.DashboardSummary
import com.sph.exambrowser.domain.model.ExamSession
import com.sph.exambrowser.domain.model.ViolationLog
import com.sph.exambrowser.domain.model.ViolationSeverity
import com.sph.exambrowser.domain.model.ViolationType
import com.sph.exambrowser.domain.model.UrlPatternConfig
import com.sph.exambrowser.domain.model.WhitelistDomain
import java.time.Instant

fun AdminLoginDataDto.toDomain(): AdminUser {
    return AdminUser(
        id = admin.id.toString(),
        fullName = admin.name,
        email = admin.email,
        token = token,
        isSuperAdmin = admin.role.equals("admin", ignoreCase = true),
        lastLoginAt = Instant.now().toString(),
    )
}

fun DashboardSummaryDto.toDomain(): DashboardSummary {
    return DashboardSummary(
        activeExams = activeExams,
        activeStudents = activeStudents,
        totalViolationsToday = violationsToday,
        criticalViolations = 0,
        pendingCodeUpdates = 0,
        lastSyncAt = Instant.now().toString(),
    )
}

fun WhitelistDomainDto.toDomain(): WhitelistDomain {
    return WhitelistDomain(
        id = id.toString(),
        domain = domain,
        isActive = true,
        notes = notes.orEmpty(),
    )
}

fun UrlPatternConfigDto.toDomain(): UrlPatternConfig {
    return UrlPatternConfig(
        id = id.toString(),
        name = name,
        pattern = pattern,
        isRegex = isRegex,
        isExamEntryPoint = isExamEntryPoint,
        description = description.orEmpty(),
    )
}

fun ExamSessionDto.toDomain(): ExamSession {
    val started = startedAt ?: Instant.now().toString()
    val lastSeen = lastActivityAt ?: started
    val isActive = status.equals("active", ignoreCase = true)
    return ExamSession(
        sessionId = id.toString(),
        examId = examId.toString(),
        studentId = studentId.toString(),
        startedAt = started,
        lastSeenAt = lastSeen,
        isActive = isActive,
        isLocked = isActive,
        entryCodeVerified = false,
        exitCodeVerified = false,
    )
}

fun AdminViolationItemDto.toDomain(): ViolationLog {
    val type = runCatching { ViolationType.valueOf(eventType.uppercase()) }
        .getOrDefault(ViolationType.PAGE_LEAVE_ATTEMPT)
    val severityValue = when (severity.lowercase()) {
        "high" -> ViolationSeverity.HIGH
        "medium" -> ViolationSeverity.MEDIUM
        else -> ViolationSeverity.LOW
    }
    val session = examSession?.sessionUuid ?: examSessionId?.toString().orEmpty()
    val studentName = student?.name.orEmpty()
    val sessionIdentifier = listOf(session, studentName)
        .filter { it.isNotBlank() }
        .joinToString("|")
        .ifBlank { "unknown-session" }

    return ViolationLog(
        id = id.toString(),
        studentSessionIdentifier = sessionIdentifier,
        examId = (exam?.id ?: 0L).toString(),
        courseId = (exam?.id ?: 0L).toString(),
        type = type,
        message = "${type.name} detected",
        timestamp = occurredAt,
        currentUrl = "",
        severity = severityValue,
        synced = true,
    )
}

fun ViolationLog.toLogViolationRequest(
    examSessionId: Long,
    examId: Long,
    studentId: Long,
): LogViolationRequestDto {
    return LogViolationRequestDto(
        examSessionId = examSessionId,
        examId = examId,
        studentId = studentId,
        eventType = type.name,
        severity = severity.name.lowercase(),
        metadata = mapOf(
            "message" to message,
            "current_url" to currentUrl,
        ),
        occurredAt = timestamp,
    )
}
