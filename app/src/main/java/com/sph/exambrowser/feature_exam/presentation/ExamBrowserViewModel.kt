package com.sph.exambrowser.feature_exam.presentation

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sph.exambrowser.core.config.AppMockDefaults
import com.sph.exambrowser.core.network.NetworkMonitor
import com.sph.exambrowser.domain.model.ExamSession
import com.sph.exambrowser.domain.model.UrlPatternConfig
import com.sph.exambrowser.domain.model.ViolationSeverity
import com.sph.exambrowser.domain.model.ViolationType
import com.sph.exambrowser.domain.repository.ConfigRepository
import com.sph.exambrowser.domain.repository.ExamRepository
import com.sph.exambrowser.domain.repository.ViolationRepository
import com.sph.exambrowser.feature_exam.domain.ExamModeManager
import com.sph.exambrowser.feature_exam.domain.ExamSessionManager
import com.sph.exambrowser.feature_exam.domain.ViolationLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ExamBrowserViewModel @Inject constructor(
    private val configRepository: ConfigRepository,
    private val examRepository: ExamRepository,
    private val examSessionManager: ExamSessionManager,
    private val examModeManager: ExamModeManager,
    private val violationLogger: ViolationLogger,
    private val networkMonitor: NetworkMonitor,
    private val violationRepository: ViolationRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ExamBrowserUiState())
    val uiState: StateFlow<ExamBrowserUiState> = _uiState.asStateFlow()

    private val defaultExamId = AppMockDefaults.DEFAULT_EXAM_ID
    private val defaultStudentId = AppMockDefaults.DEFAULT_STUDENT_ID
    private var latestExamSession: ExamSession? = null
    private var examPatterns = emptyList<UrlPatternConfig>()

    init {
        observeConfig()
        observeExamSession()
        observePersistedSession()
        observeExamModeState()
        observeNetwork()
    }

    private fun observeConfig() {
        viewModelScope.launch {
            configRepository.getAppConfig().collect { config ->
                val baseHost = Uri.parse(config.moodleBaseUrl).host.orEmpty()
                val dynamicWhitelist = config.whitelistDomains
                    .filter { it.isActive }
                    .map { it.domain }
                val mergedDomains = (dynamicWhitelist + baseHost)
                    .map { it.trim().lowercase() }
                    .filter { it.isNotBlank() }
                    .distinct()

                examPatterns = config.urlPatterns
                _uiState.update {
                    it.copy(
                        baseUrl = config.moodleBaseUrl,
                        allowedDomains = mergedDomains,
                    )
                }
            }
        }
    }

    private fun observeExamSession() {
        viewModelScope.launch {
            examRepository.getActiveExamSession().collect { session ->
                latestExamSession = session
                _uiState.update {
                    it.copy(
                        activeSessionId = session?.sessionId ?: it.activeSessionId,
                        isExamModeActive = session?.isActive == true || it.isExamModeActive,
                    )
                }
            }
        }
    }

    private fun observePersistedSession() {
        viewModelScope.launch {
            examSessionManager.activeSessionIdFlow.collect { sessionId ->
                _uiState.update {
                    it.copy(
                        activeSessionId = sessionId,
                        isExamModeActive = !sessionId.isNullOrBlank(),
                    )
                }
            }
        }
    }

    private fun observeExamModeState() {
        viewModelScope.launch {
            examModeManager.examModeActiveFlow.collect { active ->
                _uiState.update { it.copy(isExamModeActive = active) }
            }
        }
        viewModelScope.launch {
            examModeManager.leaveAppDetectedFlow.collect { detected ->
                _uiState.update { it.copy(showLeaveAppWarningBanner = detected) }
            }
        }
    }

    private fun observeNetwork() {
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                if (!online) {
                    logEvent(
                        type = ViolationType.NETWORK_LOST,
                        severity = ViolationSeverity.MEDIUM,
                        message = "Network lost during browser session.",
                    )
                    _uiState.update {
                        it.copy(errorMessage = "Koneksi internet terputus. Log disimpan lokal.")
                    }
                } else {
                    violationRepository.syncPendingViolations()
                }
            }
        }
    }

    fun onWebProgress(progress: Int) {
        _uiState.update { current ->
            current.copy(
                loadingProgress = progress,
                isLoading = progress in 0..99,
            )
        }
    }

    fun onPageStarted(url: String) {
        _uiState.update {
            it.copy(
                currentUrl = url,
                errorMessage = null,
                examDetectionPending = true,
                isLoading = true,
            )
        }
    }

    fun onPageFinished(
        url: String,
        title: String?,
    ) {
        val isExamArea = WebUrlSecurity.isExamAreaUrl(url, examPatterns)
        _uiState.update {
            it.copy(
                currentUrl = url,
                title = title ?: it.title,
                isLoading = false,
                examDetectionPending = false,
                isExamAreaDetected = isExamArea,
            )
        }
    }

    fun evaluateNavigation(url: String): NavigationDecision {
        if (!WebUrlSecurity.isAllowedUrl(url, uiState.value.allowedDomains)) {
            return NavigationDecision.BLOCK_FORBIDDEN_DOMAIN
        }
        val isExamArea = WebUrlSecurity.isExamAreaUrl(url, examPatterns)
        if (isExamArea && !uiState.value.isExamModeActive) {
            return NavigationDecision.BLOCK_REQUIRE_ENTRY_CODE
        }
        return NavigationDecision.ALLOW
    }

    fun onWebError(message: String) {
        _uiState.update {
            it.copy(
                isLoading = false,
                errorMessage = if (message.isBlank()) "Failed to load page." else message,
                examDetectionPending = false,
            )
        }
    }

    fun onRequireEntryCodeForUrl(url: String) {
        _uiState.update {
            it.copy(
                showEntryCodeDialog = true,
                pendingExamUrl = url,
                codeErrorMessage = null,
                examDetectionPending = true,
            )
        }
    }

    fun onBlockedUrlAttempt(url: String) {
        viewModelScope.launch {
            logEvent(
                type = ViolationType.FORBIDDEN_URL_ATTEMPT,
                severity = ViolationSeverity.HIGH,
                message = "Blocked forbidden URL attempt: $url",
                currentUrl = url,
            )
            _uiState.update {
                it.copy(errorMessage = "URL diblok karena di luar whitelist domain.")
            }
        }
    }

    fun onEntryCodeInputChange(value: String) {
        _uiState.update { it.copy(entryCodeInput = value, codeErrorMessage = null) }
    }

    fun onExitCodeInputChange(value: String) {
        _uiState.update { it.copy(exitCodeInput = value, codeErrorMessage = null) }
    }

    fun dismissEntryCodeDialog() {
        _uiState.update { it.copy(showEntryCodeDialog = false, entryCodeInput = "") }
    }

    fun requestExitCodeDialog() {
        viewModelScope.launch {
            if (uiState.value.isExamModeActive) {
                logEvent(
                    type = ViolationType.PAGE_LEAVE_ATTEMPT,
                    severity = ViolationSeverity.MEDIUM,
                    message = "User attempted to leave exam page without exit code.",
                )
            }
        }
        _uiState.update { it.copy(showExitCodeDialog = true, codeErrorMessage = null) }
    }

    fun dismissExitCodeDialog() {
        _uiState.update { it.copy(showExitCodeDialog = false, exitCodeInput = "") }
    }

    fun submitEntryCode() {
        val code = uiState.value.entryCodeInput.trim()
        if (code.isBlank()) {
            _uiState.update { it.copy(codeErrorMessage = "Kode masuk tidak boleh kosong.") }
            return
        }

        viewModelScope.launch {
            examSessionManager.ensureActiveSession(
                examId = defaultExamId,
                studentId = defaultStudentId,
            )

            val isValid = examRepository.verifyEntryCode(
                examId = defaultExamId,
                code = code,
            )

            if (isValid) {
                examModeManager.enableExamMode()
                logEvent(
                    type = ViolationType.EXAM_STARTED,
                    severity = ViolationSeverity.LOW,
                    message = "Exam mode activated after valid entry code.",
                )
                _uiState.update {
                    it.copy(
                        showEntryCodeDialog = false,
                        entryCodeInput = "",
                        codeErrorMessage = null,
                        isExamModeActive = true,
                        examDetectionPending = false,
                        isExamAreaDetected = true,
                        pendingUrlToLoad = it.pendingExamUrl,
                        pendingExamUrl = null,
                    )
                }
            } else {
                logEvent(
                    type = ViolationType.ENTRY_CODE_FAILED,
                    severity = ViolationSeverity.MEDIUM,
                    message = "Invalid exam entry code submitted.",
                )
                _uiState.update {
                    it.copy(codeErrorMessage = "Kode masuk ujian salah. Coba lagi.")
                }
            }
        }
    }

    fun submitExitCode() {
        val code = uiState.value.exitCodeInput.trim()
        if (code.isBlank()) {
            _uiState.update { it.copy(codeErrorMessage = "Kode keluar tidak boleh kosong.") }
            return
        }

        viewModelScope.launch {
            val isValid = examRepository.verifyExitCode(
                examId = defaultExamId,
                code = code,
            )

            if (isValid) {
                examSessionManager.endActiveSession()
                examModeManager.disableExamMode()
                logEvent(
                    type = ViolationType.EXAM_ENDED,
                    severity = ViolationSeverity.LOW,
                    message = "Exam session ended with valid exit code.",
                )
                _uiState.update {
                    it.copy(
                        showExitCodeDialog = false,
                        exitCodeInput = "",
                        codeErrorMessage = null,
                        isExamModeActive = false,
                        activeSessionId = null,
                        pendingExamUrl = null,
                        pendingUrlToLoad = it.baseUrl,
                    )
                }
            } else {
                logEvent(
                    type = ViolationType.EXIT_CODE_FAILED,
                    severity = ViolationSeverity.MEDIUM,
                    message = "Invalid exam exit code submitted.",
                )
                _uiState.update {
                    it.copy(codeErrorMessage = "Kode keluar ujian salah. Tetap di mode ujian.")
                }
            }
        }
    }

    fun consumePendingUrlToLoad() {
        _uiState.update { it.copy(pendingUrlToLoad = null) }
    }

    private suspend fun logEvent(
        type: ViolationType,
        severity: ViolationSeverity,
        message: String,
        currentUrl: String = uiState.value.currentUrl,
    ) {
        violationLogger.log(
            type = type,
            severity = severity,
            studentSessionIdentifier = latestExamSession?.sessionId ?: uiState.value.activeSessionId ?: "unknown-session",
            examId = latestExamSession?.examId ?: defaultExamId,
            courseId = AppMockDefaults.DEFAULT_COURSE_ID,
            message = message,
            currentUrl = currentUrl,
        )
    }
}
