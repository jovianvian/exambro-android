package com.sph.exambrowser.domain.model

enum class UserRole {
    STUDENT,
    ADMIN,
}

data class AdminUser(
    val id: String,
    val fullName: String,
    val email: String,
    val token: String,
    val isSuperAdmin: Boolean,
    val lastLoginAt: String,
)

data class StudentProfile(
    val id: String,
    val nisn: String,
    val fullName: String,
    val grade: String,
    val classroom: String,
    val moodleUsername: String,
)

data class Course(
    val id: String,
    val shortName: String,
    val fullName: String,
    val teacherName: String,
    val isActive: Boolean,
)

enum class ExamStatus {
    SCHEDULED,
    ONGOING,
    FINISHED,
}

data class Exam(
    val id: String,
    val courseId: String,
    val courseName: String,
    val title: String,
    val description: String,
    val startAt: String,
    val endAt: String,
    val durationMinutes: Int,
    val status: ExamStatus,
)

data class ExamSession(
    val sessionId: String,
    val examId: String,
    val studentId: String,
    val startedAt: String,
    val lastSeenAt: String,
    val isActive: Boolean,
    val isLocked: Boolean,
    val entryCodeVerified: Boolean,
    val exitCodeVerified: Boolean,
)

data class ExamCodeConfig(
    val examId: String,
    val entryCode: String,
    val exitCode: String,
    val updatedBy: String,
    val updatedAt: String,
)

enum class ViolationType {
    APP_BACKGROUND,
    APP_MINIMIZED,
    FORBIDDEN_URL_ATTEMPT,
    ENTRY_CODE_FAILED,
    EXIT_CODE_FAILED,
    NETWORK_LOST,
    PAGE_LEAVE_ATTEMPT,
    SESSION_TIMEOUT,
    EXAM_STARTED,
    EXAM_ENDED,
}

enum class ViolationSeverity {
    LOW,
    MEDIUM,
    HIGH,
}

data class ViolationLog(
    val id: String,
    val studentSessionIdentifier: String,
    val examId: String,
    val courseId: String,
    val type: ViolationType,
    val message: String,
    val timestamp: String,
    val currentUrl: String,
    val severity: ViolationSeverity,
    val synced: Boolean,
)

data class WhitelistDomain(
    val id: String,
    val domain: String,
    val isActive: Boolean,
    val notes: String,
)

data class UrlPatternConfig(
    val id: String,
    val name: String,
    val pattern: String,
    val isRegex: Boolean,
    val isExamEntryPoint: Boolean,
    val description: String,
)

data class DashboardSummary(
    val activeExams: Int,
    val activeStudents: Int,
    val totalViolationsToday: Int,
    val criticalViolations: Int,
    val pendingCodeUpdates: Int,
    val lastSyncAt: String,
)

enum class StudentSessionStatus {
    ACTIVE,
    PAUSED,
    FLAGGED,
}

data class ActiveStudentSession(
    val sessionId: String,
    val studentName: String,
    val examTitle: String,
    val deviceName: String,
    val lastActivityAt: String,
    val violationCount: Int,
    val status: StudentSessionStatus,
)

data class AppConfig(
    val moodleBaseUrl: String,
    val supportEmail: String,
    val enableStrictMode: Boolean,
    val allowScreenshotDetection: Boolean,
    val whitelistDomains: List<WhitelistDomain>,
    val urlPatterns: List<UrlPatternConfig>,
    val updatedAt: String,
)
