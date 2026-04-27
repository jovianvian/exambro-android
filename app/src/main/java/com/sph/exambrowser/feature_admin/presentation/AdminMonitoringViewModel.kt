package com.sph.exambrowser.feature_admin.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sph.exambrowser.domain.model.ExamCodeConfig
import com.sph.exambrowser.domain.model.ViolationLog
import com.sph.exambrowser.domain.model.ViolationType
import com.sph.exambrowser.domain.repository.AdminRepository
import com.sph.exambrowser.domain.repository.ViolationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AdminMonitoringViewModel @Inject constructor(
    private val adminRepository: AdminRepository,
    private val violationRepository: ViolationRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AdminMonitoringUiState())
    val uiState: StateFlow<AdminMonitoringUiState> = _uiState.asStateFlow()

    private val filterState = MutableStateFlow(ViolationFilterState())
    private val examCodesState = MutableStateFlow<List<ExamCodeConfig>>(emptyList())

    init {
        refreshExamCodes()
        observeMonitoring()
    }

    private fun observeMonitoring() {
        viewModelScope.launch {
            combine(
                adminRepository.getDashboardSummary(),
                adminRepository.getActiveStudentSessions(),
                violationRepository.getViolationLogs(),
                filterState,
                examCodesState,
            ) { summary, activeStudents, violations, filter, examCodes ->
                val sorted = violations.sortedByDescending { it.timestamp }
                val filteredViolations = applyFilter(sorted, filter)
                AdminMonitoringUiState(
                    activeExamCount = summary.activeExams,
                    activeStudentCount = summary.activeStudents,
                    totalViolationsToday = summary.totalViolationsToday,
                    latestViolations = sorted.take(5),
                    filteredViolations = filteredViolations,
                    activeStudents = activeStudents,
                    activeExamTitles = activeStudents.map { it.examTitle }.distinct(),
                    examCodeConfigs = examCodes,
                    filter = filter,
                    isLoading = false,
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    private fun applyFilter(
        logs: List<ViolationLog>,
        filter: ViolationFilterState,
    ): List<ViolationLog> {
        return logs.filter { log ->
            val studentMatch = filter.studentQuery.isBlank() ||
                log.studentSessionIdentifier.contains(filter.studentQuery, ignoreCase = true)
            val examMatch = filter.examQuery.isBlank() ||
                log.examId.contains(filter.examQuery, ignoreCase = true) ||
                log.courseId.contains(filter.examQuery, ignoreCase = true)
            val typeMatch = filter.type == null || log.type == filter.type
            val dateMatch = filter.dateQuery.isBlank() ||
                log.timestamp.startsWith(filter.dateQuery) ||
                log.timestamp.contains(filter.dateQuery)
            studentMatch && examMatch && typeMatch && dateMatch
        }
    }

    fun onStudentFilterChange(value: String) {
        filterState.update { it.copy(studentQuery = value) }
    }

    fun onExamFilterChange(value: String) {
        filterState.update { it.copy(examQuery = value) }
    }

    fun onTypeFilterChange(value: ViolationType?) {
        filterState.update { it.copy(type = value) }
    }

    fun onDateFilterChange(value: String) {
        filterState.update { it.copy(dateQuery = value) }
    }

    fun updateExamCodes(
        examId: String,
        entryCode: String,
        exitCode: String,
    ) {
        viewModelScope.launch {
            runCatching {
                adminRepository.updateExamCodeConfig(
                    ExamCodeConfig(
                        examId = examId,
                        entryCode = entryCode,
                        exitCode = exitCode,
                        updatedBy = "Admin Monitoring",
                        updatedAt = Instant.now().toString(),
                    ),
                )
            }.onSuccess {
                _uiState.update { state -> state.copy(errorMessage = null) }
                refreshExamCodes()
            }.onFailure { ex ->
                _uiState.update { state ->
                    state.copy(errorMessage = ex.message ?: "Gagal memperbarui exam code.")
                }
            }
        }
    }

    fun getViolationById(id: String): ViolationLog? {
        return uiState.value.filteredViolations.firstOrNull { it.id == id }
            ?: uiState.value.latestViolations.firstOrNull { it.id == id }
    }

    fun refreshExamCodes() {
        viewModelScope.launch {
            runCatching {
                adminRepository.getExamCodeConfigs()
            }.onSuccess { codes ->
                examCodesState.value = codes
                _uiState.update { state -> state.copy(errorMessage = null) }
            }.onFailure { ex ->
                _uiState.update { state ->
                    state.copy(errorMessage = ex.message ?: "Gagal memuat exam code.")
                }
            }
        }
    }
}
