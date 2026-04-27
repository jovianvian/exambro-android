package com.sph.exambrowser.feature_admin.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sph.exambrowser.core.designsystem.AppSpacing
import com.sph.exambrowser.core.designsystem.components.AppPrimaryButton
import com.sph.exambrowser.core.designsystem.components.AppSoftCard
import com.sph.exambrowser.core.designsystem.components.BadgeTone
import com.sph.exambrowser.core.designsystem.components.EmptyStateCard
import com.sph.exambrowser.core.designsystem.components.LoadingStateCard
import com.sph.exambrowser.core.designsystem.components.SphTopAppBar
import com.sph.exambrowser.core.designsystem.components.StatusBadge
import com.sph.exambrowser.core.designsystem.components.SummaryStatCard
import com.sph.exambrowser.core.designsystem.components.WarningCard
import com.sph.exambrowser.domain.model.ViolationType
import com.sph.exambrowser.ui.theme.AppColors

@Composable
fun ViolationListScreen(
    onOpenViolationDetail: (String) -> Unit,
    viewModel: AdminMonitoringViewModel = hiltViewModel(),
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AppSpacing.large),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.large),
    ) {
        SphTopAppBar(
            title = "Violation Logs",
            subtitle = "Filter dan monitoring pelanggaran ujian",
        )

        AppSoftCard(
            title = "Filter",
            subtitle = "Filter by student, exam, violation type, and date (YYYY-MM-DD).",
        ) {
            OutlinedTextField(
                value = uiState.filter.studentQuery,
                onValueChange = viewModel::onStudentFilterChange,
                label = { Text("Student") },
                modifier = Modifier.padding(bottom = AppSpacing.small),
            )
            OutlinedTextField(
                value = uiState.filter.examQuery,
                onValueChange = viewModel::onExamFilterChange,
                label = { Text("Exam / Course") },
                modifier = Modifier.padding(bottom = AppSpacing.small),
            )
            OutlinedTextField(
                value = uiState.filter.dateQuery,
                onValueChange = viewModel::onDateFilterChange,
                label = { Text("Date") },
                modifier = Modifier.padding(bottom = AppSpacing.small),
            )

            FilterChip(
                selected = uiState.filter.type == null,
                onClick = { viewModel.onTypeFilterChange(null) },
                label = { Text("ALL") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AppColors.MaroonSoft,
                ),
                modifier = Modifier.padding(bottom = AppSpacing.small),
            )
            ViolationType.entries.forEach { type ->
                FilterChip(
                    selected = uiState.filter.type == type,
                    onClick = { viewModel.onTypeFilterChange(type) },
                    label = { Text(type.name) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AppColors.MaroonSoft,
                    ),
                    modifier = Modifier.padding(bottom = AppSpacing.small),
                )
            }
        }

        AppSoftCard(
            title = "Violation Results",
            subtitle = "${uiState.filteredViolations.size} log ditemukan",
        ) {
            if (uiState.isLoading) {
                LoadingStateCard(
                    title = "Memuat violation logs",
                    message = "Mengambil data pelanggaran terbaru...",
                )
            } else if (!uiState.errorMessage.isNullOrBlank()) {
                WarningCard(
                    title = "Gagal memuat violation logs",
                    message = uiState.errorMessage,
                )
            } else if (uiState.filteredViolations.isEmpty()) {
                EmptyStateCard(
                    title = "Tidak ada violation",
                    message = "Coba ubah kombinasi filter untuk melihat data lain.",
                )
            } else {
                uiState.filteredViolations.forEach { log ->
                    val tone = when (log.severity.name) {
                        "HIGH" -> BadgeTone.Danger
                        "MEDIUM" -> BadgeTone.Warning
                        else -> BadgeTone.Neutral
                    }
                    SummaryStatCard(
                        label = "${log.type.name} - ${log.examId}",
                        value = log.studentSessionIdentifier,
                        badge = { StatusBadge(label = log.severity.name, tone = tone) },
                        modifier = Modifier.padding(bottom = AppSpacing.small),
                    )
                    AppPrimaryButton(
                        text = "Lihat Detail",
                        onClick = { onOpenViolationDetail(log.id) },
                        modifier = Modifier.padding(bottom = AppSpacing.medium),
                    )
                }
            }
        }
    }
}
