package com.sph.exambrowser.feature_admin.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sph.exambrowser.core.designsystem.AppSpacing
import com.sph.exambrowser.core.designsystem.components.AppPrimaryButton
import com.sph.exambrowser.core.designsystem.components.AppSoftCard
import com.sph.exambrowser.core.designsystem.components.EmptyStateCard
import com.sph.exambrowser.core.designsystem.components.LoadingStateCard
import com.sph.exambrowser.core.designsystem.components.SphTopAppBar
import com.sph.exambrowser.core.designsystem.components.WarningCard

@Composable
fun ExamCodeManagementScreen(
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
            title = "Exam Code Management",
            subtitle = "Kelola kode masuk dan keluar per ujian",
        )

        if (uiState.isLoading) {
            LoadingStateCard(
                title = "Memuat exam code",
                message = "Mengambil konfigurasi kode ujian...",
            )
        } else if (!uiState.errorMessage.isNullOrBlank()) {
            WarningCard(
                title = "Error Exam Code",
                message = uiState.errorMessage,
            )
        } else if (uiState.examCodeConfigs.isEmpty()) {
            EmptyStateCard(
                title = "Belum ada exam code",
                message = "Data exam code belum tersedia.",
            )
        } else {
            uiState.examCodeConfigs.forEach { config ->
                var entryCode by remember(config.examId) { mutableStateOf(config.entryCode) }
                var exitCode by remember(config.examId) { mutableStateOf(config.exitCode) }

                AppSoftCard(
                    title = config.examId,
                    subtitle = "Updated by ${config.updatedBy}",
                ) {
                    OutlinedTextField(
                        value = entryCode,
                        onValueChange = { entryCode = it },
                        label = { Text("Kode Masuk") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = AppSpacing.small),
                    )
                    OutlinedTextField(
                        value = exitCode,
                        onValueChange = { exitCode = it },
                        label = { Text("Kode Keluar") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = AppSpacing.small),
                    )
                    AppPrimaryButton(
                        text = "Simpan Perubahan",
                        onClick = {
                            viewModel.updateExamCodes(
                                examId = config.examId,
                                entryCode = entryCode,
                                exitCode = exitCode,
                            )
                        },
                    )
                }
            }
        }
    }
}
