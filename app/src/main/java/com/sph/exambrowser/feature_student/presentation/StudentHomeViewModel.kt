package com.sph.exambrowser.feature_student.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.util.Log
import com.sph.exambrowser.data.local.datastore.SessionDataStoreManager
import com.sph.exambrowser.domain.repository.AuthRepository
import com.sph.exambrowser.domain.repository.ExamRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@HiltViewModel
class StudentHomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val examRepository: ExamRepository,
    private val sessionStore: SessionDataStoreManager,
) : ViewModel() {
    private val _uiState = MutableStateFlow(StudentHomeUiState())
    val uiState: StateFlow<StudentHomeUiState> = _uiState.asStateFlow()

    init {
        observeUiState()
    }

    private fun observeUiState() {
        viewModelScope.launch {
            runCatching {
                val profile = authRepository.getStudentProfile(studentId = "std-23077")
                val courses = examRepository.getCourses(studentId = profile.id)

                combine(
                    examRepository.getActiveExamSession(),
                    sessionStore.currentExamSessionIdFlow,
                ) { activeSession, storedSessionId ->
                    StudentHomeUiState(
                        studentName = profile.fullName,
                        classroom = "${profile.grade} - ${profile.classroom}",
                        activeCourseCount = courses.size,
                        hasActiveSession = activeSession != null || !storedSessionId.isNullOrBlank(),
                        activeSessionId = activeSession?.sessionId ?: storedSessionId,
                        isLoading = false,
                        errorMessage = null,
                    )
                }.collect { state ->
                    _uiState.value = state
                }
            }.onFailure { throwable ->
                Log.e("StudentHomeVM", "Failed to load student home state", throwable)
                _uiState.value = StudentHomeUiState(
                    isLoading = false,
                    errorMessage = throwable.message ?: "Gagal memuat data student portal.",
                )
            }
        }
    }
}
