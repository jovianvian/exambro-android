package com.sph.exambrowser.domain.repository

import com.sph.exambrowser.domain.model.ActiveStudentSession
import com.sph.exambrowser.domain.model.AdminUser
import com.sph.exambrowser.domain.model.AppConfig
import com.sph.exambrowser.domain.model.Course
import com.sph.exambrowser.domain.model.DashboardSummary
import com.sph.exambrowser.domain.model.Exam
import com.sph.exambrowser.domain.model.ExamCodeConfig
import com.sph.exambrowser.domain.model.ExamSession
import com.sph.exambrowser.domain.model.StudentProfile
import com.sph.exambrowser.domain.model.UrlPatternConfig
import com.sph.exambrowser.domain.model.UserRole
import com.sph.exambrowser.domain.model.ViolationLog
import com.sph.exambrowser.domain.model.ViolationType
import com.sph.exambrowser.domain.model.WhitelistDomain
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun getCurrentRole(): Flow<UserRole?>
    fun getAdminSession(): Flow<AdminUser?>
    suspend fun setCurrentRole(role: UserRole)
    suspend fun loginAdmin(username: String, password: String): Result<AdminUser>
    suspend fun logoutAdmin()
    suspend fun getStudentProfile(studentId: String): StudentProfile
}

interface ExamRepository {
    fun getActiveExamSession(): Flow<ExamSession?>
    suspend fun getCourses(studentId: String): List<Course>
    suspend fun getExams(courseId: String): List<Exam>
    suspend fun startExamSession(examId: String, studentId: String): ExamSession
    suspend fun verifyEntryCode(examId: String, code: String): Boolean
    suspend fun verifyExitCode(examId: String, code: String): Boolean
    suspend fun clearActiveSession()
}

interface AdminRepository {
    fun getDashboardSummary(): Flow<DashboardSummary>
    fun getActiveStudentSessions(): Flow<List<ActiveStudentSession>>
    suspend fun getExamCodeConfigs(): List<ExamCodeConfig>
    suspend fun updateExamCodeConfig(config: ExamCodeConfig): ExamCodeConfig
}

interface ViolationRepository {
    fun getViolationLogs(
        sessionId: String? = null,
        type: ViolationType? = null,
    ): Flow<List<ViolationLog>>

    suspend fun logViolation(violation: ViolationLog)
    suspend fun syncPendingViolations()
}

interface ConfigRepository {
    fun getAppConfig(): Flow<AppConfig>
    suspend fun refreshAppConfig(): AppConfig
    suspend fun getWhitelistDomains(): List<WhitelistDomain>
    suspend fun getUrlPatterns(): List<UrlPatternConfig>
}
