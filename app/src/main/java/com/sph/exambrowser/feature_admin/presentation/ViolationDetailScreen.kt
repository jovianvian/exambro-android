package com.sph.exambrowser.feature_admin.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sph.exambrowser.core.designsystem.AppSpacing
import com.sph.exambrowser.core.designsystem.components.AppSoftCard
import com.sph.exambrowser.core.designsystem.components.EmptyStateCard
import com.sph.exambrowser.core.designsystem.components.LoadingStateCard
import com.sph.exambrowser.core.designsystem.components.SphTopAppBar
import com.sph.exambrowser.core.designsystem.components.WarningCard

@Composable
fun ViolationDetailScreen(
    violationId: String,
    viewModel: AdminMonitoringViewModel = hiltViewModel(),
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    val violation = viewModel.getViolationById(violationId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AppSpacing.large),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.large),
    ) {
        SphTopAppBar(
            title = "Violation Detail",
            subtitle = violationId,
        )

        if (uiState.isLoading) {
            LoadingStateCard(
                title = "Memuat detail violation",
                message = "Menyiapkan data violation yang dipilih...",
            )
        } else if (!uiState.errorMessage.isNullOrBlank()) {
            WarningCard(
                title = "Error",
                message = uiState.errorMessage,
            )
        } else if (violation == null) {
            EmptyStateCard(
                title = "Violation tidak ditemukan",
                message = "ID tidak tersedia pada data monitoring saat ini.",
            )
        } else {
            AppSoftCard(
                title = violation.type.name,
                subtitle = "Severity: ${violation.severity.name}",
            ) {
                Text("Student/Session: ${violation.studentSessionIdentifier}")
                Text("Exam ID: ${violation.examId}")
                Text("Course ID: ${violation.courseId}")
                Text("Message: ${violation.message}")
                Text("Timestamp: ${violation.timestamp}")
                Text("Current URL: ${violation.currentUrl}")
                Text("Synced: ${violation.synced}")
                Text("Total filtered logs: ${uiState.filteredViolations.size}")
            }
        }
    }
}
