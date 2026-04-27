package com.sph.exambrowser.data.remote.api

import com.squareup.moshi.Json

data class ApiEnvelope<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null,
    val meta: ApiMetaDto? = null,
    val errors: Map<String, List<String>>? = null,
)

data class ApiMetaDto(
    @Json(name = "current_page") val currentPage: Int? = null,
    @Json(name = "last_page") val lastPage: Int? = null,
    @Json(name = "per_page") val perPage: Int? = null,
    val total: Int? = null,
)

data class AdminLoginRequestDto(
    val email: String,
    val password: String,
    @Json(name = "device_name") val deviceName: String? = null,
)

data class AdminLoginDataDto(
    val token: String,
    @Json(name = "token_type") val tokenType: String,
    val admin: AdminUserDto,
)

data class AdminUserDto(
    val id: Long,
    val uuid: String? = null,
    val name: String,
    val email: String,
    val role: String,
)

data class DashboardSummaryDto(
    @Json(name = "active_exams") val activeExams: Int,
    @Json(name = "active_students") val activeStudents: Int,
    @Json(name = "active_sessions") val activeSessions: Int,
    @Json(name = "violations_today") val violationsToday: Int,
)

data class WhitelistDomainsDataDto(
    @Json(name = "whitelist_domains") val whitelistDomains: List<WhitelistDomainDto>,
)

data class WhitelistDomainDto(
    val id: Long,
    val uuid: String? = null,
    val domain: String,
    val notes: String? = null,
)

data class UrlPatternsDataDto(
    @Json(name = "exam_url_patterns") val examUrlPatterns: List<UrlPatternConfigDto>,
)

data class UrlPatternConfigDto(
    val id: Long,
    val uuid: String? = null,
    val name: String,
    val pattern: String,
    @Json(name = "is_regex") val isRegex: Boolean,
    @Json(name = "is_exam_entry_point") val isExamEntryPoint: Boolean,
    val description: String? = null,
)

data class VerifyEntryCodeRequestDto(
    @Json(name = "exam_id") val examId: Long,
    val code: String,
)

data class VerifyExitCodeRequestDto(
    @Json(name = "exam_session_id") val examSessionId: Long,
    val code: String,
)

data class VerifyCodeDataDto(
    @Json(name = "is_valid") val isValid: Boolean,
    @Json(name = "exam_id") val examId: Long? = null,
    @Json(name = "exam_session_id") val examSessionId: Long? = null,
)

data class StartSessionRequestDto(
    @Json(name = "exam_id") val examId: Long,
    @Json(name = "student_id") val studentId: Long,
    @Json(name = "device_id") val deviceId: String? = null,
    @Json(name = "device_model") val deviceModel: String? = null,
    @Json(name = "app_version") val appVersion: String? = null,
)

data class EndSessionRequestDto(
    @Json(name = "exam_session_id") val examSessionId: Long,
)

data class ExamSessionDto(
    val id: Long,
    @Json(name = "session_uuid") val sessionUuid: String,
    @Json(name = "exam_id") val examId: Long,
    @Json(name = "course_id") val courseId: Long? = null,
    @Json(name = "student_id") val studentId: Long,
    val status: String,
    @Json(name = "device_id") val deviceId: String? = null,
    @Json(name = "device_model") val deviceModel: String? = null,
    @Json(name = "app_version") val appVersion: String? = null,
    @Json(name = "started_at") val startedAt: String? = null,
    @Json(name = "last_activity_at") val lastActivityAt: String? = null,
    @Json(name = "ended_at") val endedAt: String? = null,
)

data class LogViolationRequestDto(
    @Json(name = "exam_session_id") val examSessionId: Long,
    @Json(name = "exam_id") val examId: Long,
    @Json(name = "student_id") val studentId: Long,
    @Json(name = "event_type") val eventType: String,
    val severity: String,
    val metadata: Map<String, Any?>? = null,
    @Json(name = "occurred_at") val occurredAt: String? = null,
)

data class ViolationLogDto(
    val id: Long,
    @Json(name = "exam_session_id") val examSessionId: Long? = null,
    @Json(name = "exam_id") val examId: Long,
    @Json(name = "course_id") val courseId: Long? = null,
    @Json(name = "student_id") val studentId: Long,
    @Json(name = "event_type") val eventType: String,
    val severity: String,
    val metadata: Map<String, Any?>? = null,
    @Json(name = "occurred_at") val occurredAt: String? = null,
)

data class AdminViolationItemDto(
    val id: Long,
    @Json(name = "exam_session_id") val examSessionId: Long? = null,
    @Json(name = "event_type") val eventType: String,
    val severity: String,
    @Json(name = "occurred_at") val occurredAt: String,
    val exam: AdminViolationExamDto? = null,
    val student: AdminViolationStudentDto? = null,
    @Json(name = "exam_session") val examSession: AdminViolationSessionDto? = null,
)

data class AdminViolationExamDto(
    val id: Long,
    val name: String? = null,
)

data class AdminViolationStudentDto(
    val id: Long,
    val name: String? = null,
    @Json(name = "student_identifier") val studentIdentifier: String? = null,
)

data class AdminViolationSessionDto(
    val id: Long,
    @Json(name = "session_uuid") val sessionUuid: String? = null,
    val status: String? = null,
)

data class UpdateEntryCodeRequestDto(
    @Json(name = "entry_code") val entryCode: String,
)

data class UpdateExitCodeRequestDto(
    @Json(name = "exit_code") val exitCode: String,
)

data class UpdatedExamCodeDto(
    val id: Long,
    val name: String? = null,
    @Json(name = "updated_by") val updatedBy: Long? = null,
    @Json(name = "updated_at") val updatedAt: String? = null,
)
