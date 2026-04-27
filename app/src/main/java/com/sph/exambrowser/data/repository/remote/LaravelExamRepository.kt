package com.sph.exambrowser.data.repository.remote

import com.sph.exambrowser.BuildConfig
import com.sph.exambrowser.data.local.datastore.SessionDataStoreManager
import com.sph.exambrowser.data.remote.api.EndSessionRequestDto
import com.sph.exambrowser.data.remote.api.ExamApi
import com.sph.exambrowser.data.remote.api.StartSessionRequestDto
import com.sph.exambrowser.data.remote.api.VerifyEntryCodeRequestDto
import com.sph.exambrowser.data.remote.api.VerifyExitCodeRequestDto
import com.sph.exambrowser.data.remote.api.toDomain
import com.sph.exambrowser.data.repository.fake.FakeExamRepository
import com.sph.exambrowser.domain.model.Course
import com.sph.exambrowser.domain.model.Exam
import com.sph.exambrowser.domain.model.ExamSession
import com.sph.exambrowser.domain.repository.ExamRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first

@Singleton
class LaravelExamRepository @Inject constructor(
    private val examApi: ExamApi,
    private val sessionStore: SessionDataStoreManager,
    private val fakeRepository: FakeExamRepository,
) : ExamRepository {
    private val activeSessionState = MutableStateFlow<ExamSession?>(null)

    override fun getActiveExamSession(): Flow<ExamSession?> = activeSessionState.asStateFlow()

    override suspend fun getCourses(studentId: String): List<Course> {
        return fakeRepository.getCourses(studentId)
    }

    override suspend fun getExams(courseId: String): List<Exam> {
        return fakeRepository.getExams(courseId)
    }

    override suspend fun startExamSession(
        examId: String,
        studentId: String,
    ): ExamSession {
        if (shouldUseFakeBackend()) {
            val fake = fakeRepository.startExamSession(examId, studentId)
            activeSessionState.value = fake
            return fake
        }

        return try {
            val response = examApi.startSession(
                StartSessionRequestDto(
                    examId = examId.toApiExamId(),
                    studentId = studentId.toApiStudentId(),
                    deviceId = android.os.Build.DEVICE,
                    deviceModel = android.os.Build.MODEL,
                    appVersion = BuildConfig.VERSION_NAME,
                ),
            )
            val payload = response.data
                ?: throw IllegalStateException(response.message.ifBlank { "Start exam session failed." })
            val mapped = payload.toDomain()
            activeSessionState.value = mapped
            sessionStore.setCurrentExamSessionId(mapped.sessionId)
            mapped
        } catch (ex: Throwable) {
            logRemoteError("Exam.startExamSession", ex)
            if (ex.shouldFallbackToFake()) {
                val fake = fakeRepository.startExamSession(examId, studentId)
                activeSessionState.value = fake
                fake
            } else {
                throw IllegalStateException(ex.toRepositoryMessage("Start exam session failed."), ex)
            }
        }
    }

    override suspend fun verifyEntryCode(
        examId: String,
        code: String,
    ): Boolean {
        if (shouldUseFakeBackend()) {
            return fakeRepository.verifyEntryCode(examId, code)
        }

        return try {
            val response = examApi.verifyEntryCode(
                VerifyEntryCodeRequestDto(
                    examId = examId.toApiExamId(),
                    code = code,
                ),
            )
            if (!response.success) {
                throw IllegalStateException(response.message.ifBlank { "Verify entry code failed." })
            }
            val isValid = response.data?.isValid == true
            if (isValid) {
                activeSessionState.value = activeSessionState.value?.copy(entryCodeVerified = true)
            }
            isValid
        } catch (ex: Throwable) {
            logRemoteError("Exam.verifyEntryCode", ex)
            if (ex.shouldFallbackToFake()) {
                fakeRepository.verifyEntryCode(examId, code)
            } else {
                throw IllegalStateException(ex.toRepositoryMessage("Verify entry code failed."), ex)
            }
        }
    }

    override suspend fun verifyExitCode(
        examId: String,
        code: String,
    ): Boolean {
        if (shouldUseFakeBackend()) {
            return fakeRepository.verifyExitCode(examId, code)
        }

        return try {
            val sessionId = activeSessionState.value?.sessionId
                ?: sessionStore.currentExamSessionIdFlow.first()
                ?: ""
            val response = examApi.verifyExitCode(
                VerifyExitCodeRequestDto(
                    examSessionId = sessionId.toApiSessionId(),
                    code = code,
                ),
            )
            if (!response.success) {
                throw IllegalStateException(response.message.ifBlank { "Verify exit code failed." })
            }
            val isValid = response.data?.isValid == true
            if (isValid) {
                activeSessionState.value = activeSessionState.value?.copy(
                    exitCodeVerified = true,
                    isActive = false,
                )
            }
            isValid
        } catch (ex: Throwable) {
            logRemoteError("Exam.verifyExitCode", ex)
            if (ex.shouldFallbackToFake()) {
                fakeRepository.verifyExitCode(examId, code)
            } else {
                throw IllegalStateException(ex.toRepositoryMessage("Verify exit code failed."), ex)
            }
        }
    }

    override suspend fun clearActiveSession() {
        if (shouldUseFakeBackend()) {
            fakeRepository.clearActiveSession()
            activeSessionState.value = null
            return
        }

        val sessionId = activeSessionState.value?.sessionId ?: sessionStore.currentExamSessionIdFlow.first()
        if (!sessionId.isNullOrBlank()) {
            runCatching {
                examApi.endSession(EndSessionRequestDto(examSessionId = sessionId.toApiSessionId()))
            }
        }
        activeSessionState.value = null
        sessionStore.setCurrentExamSessionId(null)
    }
}
