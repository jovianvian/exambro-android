package com.sph.exambrowser.feature_exam.presentation

import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sph.exambrowser.core.designsystem.AppSpacing
import com.sph.exambrowser.core.designsystem.components.AppPrimaryButton
import com.sph.exambrowser.core.designsystem.components.BadgeTone
import com.sph.exambrowser.core.designsystem.components.StatusBadge
import com.sph.exambrowser.core.designsystem.components.SphTopAppBar
import com.sph.exambrowser.core.designsystem.components.WarningCard
import com.sph.exambrowser.ui.theme.AppColors

@Composable
fun ExamBrowserScreen(
    viewModel: ExamBrowserViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val webView = remember {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
        }
    }

    LaunchedEffect(uiState.baseUrl) {
        if (uiState.baseUrl.isNotBlank() && webView.url.isNullOrBlank()) {
            webView.loadUrl(uiState.baseUrl)
        }
    }

    LaunchedEffect(uiState.pendingUrlToLoad) {
        val pendingUrl = uiState.pendingUrlToLoad
        if (!pendingUrl.isNullOrBlank()) {
            webView.loadUrl(pendingUrl)
            viewModel.consumePendingUrlToLoad()
        }
    }

    BackHandler(enabled = true) {
        when {
            uiState.isExamModeActive -> viewModel.requestExitCodeDialog()
            webView.canGoBack() -> webView.goBack()
            else -> Unit
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webView.stopLoading()
            webView.webChromeClient = null
            webView.destroy()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.small),
    ) {
        SphTopAppBar(
            title = "Secure Moodle Browser",
            subtitle = uiState.title,
        )

        Column(
            modifier = Modifier.padding(horizontal = AppSpacing.large),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.small),
        ) {
            if (uiState.isLoading) {
                LinearProgressIndicator(
                    progress = { (uiState.loadingProgress.coerceIn(0, 100) / 100f) },
                    modifier = Modifier.fillMaxWidth(),
                    color = AppColors.MaroonPrimary,
                    trackColor = AppColors.MaroonSoft,
                )
            }

            StatusBadge(
                label = if (uiState.examDetectionPending) {
                    "Exam Detection: Pending"
                } else if (uiState.isExamAreaDetected) {
                    "Exam Area: Detected"
                } else {
                    "Exam Area: Not Detected"
                },
                tone = when {
                    uiState.examDetectionPending -> BadgeTone.Warning
                    uiState.isExamAreaDetected -> BadgeTone.Success
                    else -> BadgeTone.Neutral
                },
            )

            Text(
                text = "URL: ${uiState.currentUrl.ifBlank { uiState.baseUrl }}",
                style = MaterialTheme.typography.labelMedium,
                color = AppColors.TextSecondary,
            )

            if (uiState.isExamModeActive) {
                AppPrimaryButton(
                    text = "Keluar Ujian",
                    onClick = viewModel::requestExitCodeDialog,
                )
            }

            uiState.errorMessage?.let { error ->
                WarningCard(
                    title = "Browser Alert",
                    message = error,
                )
            }

            if (uiState.showLeaveAppWarningBanner) {
                WarningCard(
                    title = "Warning: Leave App Terdeteksi",
                    message = "Sistem mendeteksi aplikasi sempat ditinggalkan saat mode ujian aktif.",
                )
            }
        }

        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = AppSpacing.small),
            factory = {
                webView.apply {
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        setSupportMultipleWindows(false)
                        javaScriptCanOpenWindowsAutomatically = false
                        allowFileAccess = false
                        allowContentAccess = false
                        allowFileAccessFromFileURLs = false
                        allowUniversalAccessFromFileURLs = false
                        builtInZoomControls = false
                        displayZoomControls = false
                        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        mediaPlaybackRequiresUserGesture = true
                        safeBrowsingEnabled = true
                    }

                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            viewModel.onWebProgress(newProgress)
                        }

                        override fun onReceivedTitle(view: WebView?, title: String?) {
                            val url = view?.url ?: return
                            viewModel.onPageFinished(url = url, title = title)
                        }
                    }

                    webViewClient = SecureExamWebViewClient(
                        evaluateNavigation = viewModel::evaluateNavigation,
                        onRequireEntryCode = viewModel::onRequireEntryCodeForUrl,
                        onUrlBlocked = viewModel::onBlockedUrlAttempt,
                        onPageStarted = viewModel::onPageStarted,
                        onPageFinished = viewModel::onPageFinished,
                        onPageError = viewModel::onWebError,
                    )
                }
            },
            update = {
                if (it.url.isNullOrBlank() && uiState.baseUrl.isNotBlank()) {
                    it.loadUrl(uiState.baseUrl)
                }
            },
        )

        ExamCodeDialog(
            show = uiState.showEntryCodeDialog,
            title = "Masukkan Kode Masuk Ujian",
            message = "Verifikasi kode petugas untuk masuk exam mode.",
            codeValue = uiState.entryCodeInput,
            errorMessage = uiState.codeErrorMessage,
            confirmLabel = "Verifikasi",
            dismissLabel = "Batal",
            onCodeChange = viewModel::onEntryCodeInputChange,
            onConfirm = viewModel::submitEntryCode,
            onDismiss = viewModel::dismissEntryCodeDialog,
        )

        ExamCodeDialog(
            show = uiState.showExitCodeDialog,
            title = "Masukkan Kode Keluar Ujian",
            message = "Masukkan kode keluar dari petugas untuk mengakhiri sesi ujian.",
            codeValue = uiState.exitCodeInput,
            errorMessage = uiState.codeErrorMessage,
            confirmLabel = "Akhiri Ujian",
            dismissLabel = "Kembali",
            onCodeChange = viewModel::onExitCodeInputChange,
            onConfirm = viewModel::submitExitCode,
            onDismiss = viewModel::dismissExitCodeDialog,
        )
    }
}

