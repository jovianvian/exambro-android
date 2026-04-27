package com.sph.exambrowser.data.repository.fake

import com.sph.exambrowser.data.local.datastore.SessionDataStoreManager
import com.sph.exambrowser.data.mock.MockData
import com.sph.exambrowser.domain.model.Course
import com.sph.exambrowser.domain.model.Exam
import com.sph.exambrowser.domain.model.ExamSession
import com.sph.exambrowser.domain.repository.ExamRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class FakeExamRepository @Inject constructor(
    private val sessionStore: SessionDataStoreManager,
) : ExamRepository {
    private val activeSession = MutableStateFlow<ExamSession?>(null)

    override fun getActiveExamSession(): Flow<ExamSession?> = activeSession.asStateFlow()

    override suspend fun getCourses(studentId: String): List<Course> {
        return MockData.courses.filter { it.isActive }
    }

    override suspend fun getExams(courseId: String): List<Exam> {
        return MockData.exams.filter { it.courseId == courseId }
    }

    override suspend fun startExamSession(examId: String, studentId: String): ExamSession {
        val session = MockData.createExamSession(examId = examId, studentId = studentId)
        activeSession.value = session
        sessionStore.setCurrentExamSessionId(session.sessionId)
        return session
    }

    override suspend fun verifyEntryCode(examId: String, code: String): Boolean {
        val expected = MockData.examCodeConfigs.firstOrNull { it.examId == examId }?.entryCode
        val isValid = expected.equals(code.trim(), ignoreCase = false)
        if (isValid) {
            activeSession.value = activeSession.value?.copy(entryCodeVerified = true)
        }
        return isValid
    }

    override suspend fun verifyExitCode(examId: String, code: String): Boolean {
        val expected = MockData.examCodeConfigs.firstOrNull { it.examId == examId }?.exitCode
        val isValid = expected.equals(code.trim(), ignoreCase = false)
        if (isValid) {
            activeSession.value = activeSession.value?.copy(exitCodeVerified = true, isActive = false)
        }
        return isValid
    }

    override suspend fun clearActiveSession() {
        activeSession.value = null
        sessionStore.setCurrentExamSessionId(null)
    }
}
