package com.sph.exambrowser.feature_admin.presentation

import com.sph.exambrowser.domain.model.ActiveStudentSession
import com.sph.exambrowser.domain.model.ExamCodeConfig
import com.sph.exambrowser.domain.model.ViolationLog
import com.sph.exambrowser.domain.model.ViolationType

data class ViolationFilterState(
    val studentQuery: String = "",
    val examQuery: String = "",
    val type: ViolationType? = null,
    val dateQuery: String = "",
)

data class AdminMonitoringUiState(
    val activeExamCount: Int = 0,
    val activeStudentCount: Int = 0,
    val totalViolationsToday: Int = 0,
    val latestViolations: List<ViolationLog> = emptyList(),
    val filteredViolations: List<ViolationLog> = emptyList(),
    val activeStudents: List<ActiveStudentSession> = emptyList(),
    val activeExamTitles: List<String> = emptyList(),
    val examCodeConfigs: List<ExamCodeConfig> = emptyList(),
    val filter: ViolationFilterState = ViolationFilterState(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)
