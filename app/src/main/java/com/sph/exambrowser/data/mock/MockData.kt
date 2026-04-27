package com.sph.exambrowser.data.mock

import com.sph.exambrowser.domain.model.ActiveStudentSession
import com.sph.exambrowser.domain.model.AdminUser
import com.sph.exambrowser.domain.model.AppConfig
import com.sph.exambrowser.domain.model.Course
import com.sph.exambrowser.domain.model.DashboardSummary
import com.sph.exambrowser.domain.model.Exam
import com.sph.exambrowser.domain.model.ExamCodeConfig
import com.sph.exambrowser.domain.model.ExamSession
import com.sph.exambrowser.domain.model.ExamStatus
import com.sph.exambrowser.domain.model.StudentProfile
import com.sph.exambrowser.domain.model.StudentSessionStatus
import com.sph.exambrowser.domain.model.ViolationLog
import com.sph.exambrowser.domain.model.ViolationSeverity
import com.sph.exambrowser.domain.model.ViolationType
import com.sph.exambrowser.domain.model.UrlPatternConfig
import com.sph.exambrowser.domain.model.WhitelistDomain
import java.time.Instant

object MockData {
    val adminUser = AdminUser(
        id = "admin-001",
        fullName = "Rina Pratama",
        email = "rina.pratama@sph.sch.id",
        token = "mock-token-admin-001",
        isSuperAdmin = true,
        lastLoginAt = "2026-04-24T08:15:00Z",
    )

    val studentProfile = StudentProfile(
        id = "std-23077",
        nisn = "0047219983",
        fullName = "Nadya Putri Arunika",
        grade = "Grade 11",
        classroom = "XI IPA 2",
        moodleUsername = "nadya.arunika",
    )

    val courses = listOf(
        Course("course-math-11", "MATH11", "Mathematics Grade 11", "Pak Fajar", true),
        Course("course-bio-11", "BIO11", "Biology Grade 11", "Bu Thalia", true),
        Course("course-eng-11", "ENG11", "English Grade 11", "Mr. Daniel", true),
    )

    val exams = listOf(
        Exam(
            id = "exam-math-mid-01",
            courseId = "course-math-11",
            courseName = "Mathematics Grade 11",
            title = "Midterm Algebra and Trigonometry",
            description = "Closed-book exam with strict browser monitoring.",
            startAt = "2026-04-24T01:00:00Z",
            endAt = "2026-04-24T03:00:00Z",
            durationMinutes = 90,
            status = ExamStatus.ONGOING,
        ),
        Exam(
            id = "exam-bio-lab-01",
            courseId = "course-bio-11",
            courseName = "Biology Grade 11",
            title = "Lab Safety and Cell Biology Quiz",
            description = "Laboratory theory assessment.",
            startAt = "2026-04-25T01:00:00Z",
            endAt = "2026-04-25T02:00:00Z",
            durationMinutes = 60,
            status = ExamStatus.SCHEDULED,
        ),
        Exam(
            id = "exam-eng-read-01",
            courseId = "course-eng-11",
            courseName = "English Grade 11",
            title = "Reading Comprehension Final",
            description = "Timed reading test via Moodle.",
            startAt = "2026-04-20T01:00:00Z",
            endAt = "2026-04-20T02:30:00Z",
            durationMinutes = 90,
            status = ExamStatus.FINISHED,
        ),
    )

    val examCodeConfigs = mutableListOf(
        ExamCodeConfig("exam-math-mid-01", "MTH24IN", "MTH24OUT", "Rina Pratama", "2026-04-24T00:55:00Z"),
        ExamCodeConfig("exam-bio-lab-01", "BIO11IN", "BIO11OUT", "Rina Pratama", "2026-04-23T11:10:00Z"),
        ExamCodeConfig("exam-eng-read-01", "ENG11IN", "ENG11OUT", "Rina Pratama", "2026-04-19T12:00:00Z"),
    )

    val whitelistDomains = listOf(
        WhitelistDomain("wd-01", "moodle.sph.sch.id", true, "Primary Moodle portal"),
        WhitelistDomain("wd-02", "cdn.moodle.sph.sch.id", true, "Moodle static assets"),
        WhitelistDomain("wd-03", "accounts.google.com", false, "Disabled on exam mode"),
    )

    val urlPatternConfigs = listOf(
        UrlPatternConfig("up-01", "Course Pages", "/course/view.php*", false, false, "General course pages"),
        UrlPatternConfig("up-02", "Quiz Start", "/mod/quiz/view.php*", false, true, "Exam entry pages"),
        UrlPatternConfig("up-03", "Quiz Attempt", ".*/mod/quiz/attempt.php.*", true, true, "Active exam attempt page"),
    )

    val dashboardSummary = DashboardSummary(
        activeExams = 4,
        activeStudents = 132,
        totalViolationsToday = 19,
        criticalViolations = 3,
        pendingCodeUpdates = 1,
        lastSyncAt = "2026-04-24T08:20:00Z",
    )

    val activeStudentSessions = listOf(
        ActiveStudentSession(
            sessionId = "ses-001",
            studentName = "Nadya Putri Arunika",
            examTitle = "Midterm Algebra and Trigonometry",
            deviceName = "Samsung Galaxy Tab A9",
            lastActivityAt = "2026-04-24T08:18:00Z",
            violationCount = 0,
            status = StudentSessionStatus.ACTIVE,
        ),
        ActiveStudentSession(
            sessionId = "ses-002",
            studentName = "Farel Mahesa",
            examTitle = "Midterm Algebra and Trigonometry",
            deviceName = "Xiaomi Pad 6",
            lastActivityAt = "2026-04-24T08:17:35Z",
            violationCount = 2,
            status = StudentSessionStatus.FLAGGED,
        ),
    )

    val violationLogs = mutableListOf(
        ViolationLog(
            id = "vio-001",
            studentSessionIdentifier = "ses-002|Farel Mahesa",
            examId = "exam-math-mid-01",
            courseId = "course-math-11",
            type = ViolationType.FORBIDDEN_URL_ATTEMPT,
            message = "Attempted to open external URL: https://google.com",
            timestamp = "2026-04-24T08:12:20Z",
            currentUrl = "https://google.com",
            severity = ViolationSeverity.HIGH,
            synced = true,
        ),
        ViolationLog(
            id = "vio-002",
            studentSessionIdentifier = "ses-002|Farel Mahesa",
            examId = "exam-math-mid-01",
            courseId = "course-math-11",
            type = ViolationType.APP_BACKGROUND,
            message = "App moved to background for 3 seconds.",
            timestamp = "2026-04-24T08:13:05Z",
            currentUrl = "https://moodle.sph.sch.id/mod/quiz/attempt.php?id=88",
            severity = ViolationSeverity.MEDIUM,
            synced = true,
        ),
    )

    val appConfig = AppConfig(
        moodleBaseUrl = "https://moodle.sph.sch.id",
        supportEmail = "exam-support@sph.sch.id",
        enableStrictMode = true,
        allowScreenshotDetection = true,
        whitelistDomains = whitelistDomains,
        urlPatterns = urlPatternConfigs,
        updatedAt = "2026-04-24T08:10:00Z",
    )

    fun createExamSession(examId: String, studentId: String): ExamSession {
        val now = Instant.now().toString()
        return ExamSession(
            sessionId = "ses-${Instant.now().epochSecond}",
            examId = examId,
            studentId = studentId,
            startedAt = now,
            lastSeenAt = now,
            isActive = true,
            isLocked = true,
            entryCodeVerified = false,
            exitCodeVerified = false,
        )
    }
}
