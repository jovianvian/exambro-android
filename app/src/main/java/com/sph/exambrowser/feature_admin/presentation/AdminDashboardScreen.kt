package com.sph.exambrowser.feature_admin.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sph.exambrowser.core.designsystem.AppSpacing
import com.sph.exambrowser.core.designsystem.components.AppPrimaryButton
import com.sph.exambrowser.core.designsystem.components.AppSecondaryButton
import com.sph.exambrowser.core.designsystem.components.AppSoftCard
import com.sph.exambrowser.core.designsystem.components.BadgeTone
import com.sph.exambrowser.core.designsystem.components.EmptyStateCard
import com.sph.exambrowser.core.designsystem.components.LoadingStateCard
import com.sph.exambrowser.core.designsystem.components.SphTopAppBar
import com.sph.exambrowser.core.designsystem.components.StatusBadge
import com.sph.exambrowser.core.designsystem.components.SummaryStatCard
import com.sph.exambrowser.core.designsystem.components.WarningCard

@Composable
fun AdminDashboardScreen(
    onOpenViolationList: () -> Unit,
    onOpenViolationDetail: (String) -> Unit,
    onOpenExamCodeManagement: () -> Unit,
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
            title = "Admin Dashboard",
            subtitle = "Live monitoring panel",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.medium),
        ) {
            SummaryStatCard(
                label = "Sesi Ujian Aktif",
                value = "${uiState.activeExamCount}",
                badge = { StatusBadge(label = "Live", tone = BadgeTone.Success) },
                modifier = Modifier.weight(1f),
            )
            SummaryStatCard(
                label = "Pelanggaran Hari Ini",
                value = "${uiState.totalViolationsToday}",
                badge = { StatusBadge(label = "Perlu Tinjau", tone = BadgeTone.Warning) },
                modifier = Modifier.weight(1f),
            )
        }

        SummaryStatCard(
            label = "Student Online",
            value = "${uiState.activeStudentCount}",
            badge = { StatusBadge(label = "Stabil", tone = BadgeTone.Neutral) },
        )

        uiState.errorMessage?.let { error ->
            WarningCard(
                title = "Admin Monitoring Error",
                message = error,
            )
        }

        if (uiState.isLoading) {
            LoadingStateCard(
                title = "Sinkronisasi Monitoring",
                message = "Memuat data terbaru sesi ujian dan log pelanggaran...",
            )
        } else {
            WarningCard(
                title = "Priority Alert",
                message = "Review pelanggaran terbaru untuk memastikan integritas ujian tetap terjaga.",
            )

            AppSoftCard(
                title = "Violation Terbaru",
                subtitle = "5 log terakhir dari sistem monitoring ujian.",
            ) {
                if (uiState.latestViolations.isEmpty()) {
                    EmptyStateCard(
                        title = "Tidak ada violation terbaru",
                        message = "Belum ada data pelanggaran yang masuk.",
                    )
                } else {
                    uiState.latestViolations.forEach { violation ->
                        val tone = when (violation.severity.name) {
                            "HIGH" -> BadgeTone.Danger
                            "MEDIUM" -> BadgeTone.Warning
                            else -> BadgeTone.Neutral
                        }
                        SummaryStatCard(
                            label = violation.studentSessionIdentifier,
                            value = violation.type.name,
                            badge = { StatusBadge(label = violation.severity.name, tone = tone) },
                            modifier = Modifier.padding(bottom = AppSpacing.small),
                        )
                        AppSecondaryButton(
                            text = "Detail Violation",
                            onClick = { onOpenViolationDetail(violation.id) },
                            modifier = Modifier.padding(bottom = AppSpacing.medium),
                        )
                    }
                }
                AppPrimaryButton(
                    text = "Lihat Semua Violation",
                    onClick = onOpenViolationList,
                )
            }

            AppSoftCard(
                title = "Ujian Aktif",
                subtitle = "Daftar ujian yang sedang berjalan.",
            ) {
                if (uiState.activeExamTitles.isEmpty()) {
                    EmptyStateCard(
                        title = "Belum ada ujian aktif",
                        message = "Data ujian aktif akan muncul saat sesi berjalan.",
                    )
                } else {
                    uiState.activeExamTitles.forEach { examTitle ->
                        SummaryStatCard(
                            label = "Exam",
                            value = examTitle,
                            badge = { StatusBadge(label = "Aktif", tone = BadgeTone.Success) },
                            modifier = Modifier.padding(bottom = AppSpacing.small),
                        )
                    }
                }
            }

            AppSoftCard(
                title = "Siswa Aktif",
                subtitle = "Monitoring siswa yang sedang ujian.",
            ) {
                if (uiState.activeStudents.isEmpty()) {
                    EmptyStateCard(
                        title = "Belum ada siswa aktif",
                        message = "Siswa yang sedang exam mode akan tampil di sini.",
                    )
                } else {
                    uiState.activeStudents.forEach { session ->
                        SummaryStatCard(
                            label = session.studentName,
                            value = session.examTitle,
                            badge = { StatusBadge(label = session.status.name, tone = BadgeTone.Neutral) },
                            modifier = Modifier.padding(bottom = AppSpacing.small),
                        )
                    }
                }
            }

            AppSoftCard(
                title = "Ringkasan Exam Code",
                subtitle = "Kode masuk/keluar ringkas per exam.",
            ) {
                if (uiState.examCodeConfigs.isEmpty()) {
                    EmptyStateCard(
                        title = "Belum ada konfigurasi kode",
                        message = "Silakan buat exam code dari menu pengaturan ujian.",
                    )
                } else {
                    uiState.examCodeConfigs.forEach { codeConfig ->
                        SummaryStatCard(
                            label = codeConfig.examId,
                            value = "${codeConfig.entryCode} / ${codeConfig.exitCode}",
                            badge = { StatusBadge(label = "Aktif", tone = BadgeTone.Success) },
                            modifier = Modifier.padding(bottom = AppSpacing.small),
                        )
                    }
                }
                AppPrimaryButton(
                    text = "Kelola Exam Code",
                    onClick = onOpenExamCodeManagement,
                )
            }
        }
    }
}

