package com.sph.exambrowser.feature_student.presentation

data class StudentHomeUiState(
    val studentName: String = "Siswa",
    val classroom: String = "",
    val activeCourseCount: Int = 0,
    val hasActiveSession: Boolean = false,
    val activeSessionId: String? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)
