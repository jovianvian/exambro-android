package com.sph.exambrowser.feature_exam.presentation

data class ExamBrowserUiState(
    val isLoading: Boolean = true,
    val loadingProgress: Int = 0,
    val currentUrl: String = "",
    val title: String = "SPH Exam Browser",
    val errorMessage: String? = null,
    val examDetectionPending: Boolean = true,
    val isExamAreaDetected: Boolean = false,
    val baseUrl: String = "",
    val allowedDomains: List<String> = emptyList(),
    val isExamModeActive: Boolean = false,
    val activeSessionId: String? = null,
    val showEntryCodeDialog: Boolean = false,
    val showExitCodeDialog: Boolean = false,
    val entryCodeInput: String = "",
    val exitCodeInput: String = "",
    val codeErrorMessage: String? = null,
    val pendingExamUrl: String? = null,
    val pendingUrlToLoad: String? = null,
    val showLeaveAppWarningBanner: Boolean = false,
)
