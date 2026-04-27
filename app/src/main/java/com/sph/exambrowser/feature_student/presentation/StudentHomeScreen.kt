package com.sph.exambrowser.feature_student.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.sph.exambrowser.ui.theme.AppColors

@Composable
fun StudentHomeScreen(
    onEnterELearning: () -> Unit,
    onContinueExamSession: (String) -> Unit,
    viewModel: StudentHomeViewModel = hiltViewModel(),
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
            title = "Student Portal",
            subtitle = "SPH Moodle Exam Access",
        )
        AppSoftCard(
            title = "Selamat datang, ${uiState.studentName}",
            subtitle = "Akses resmi ujian sekolah melalui browser internal yang diawasi.",
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                StatusBadge(label = "Exam Mode Ready", tone = BadgeTone.Success)
                StatusBadge(label = "Whitelist Active", tone = BadgeTone.Neutral)
            }

            if (uiState.isLoading) {
                LoadingStateCard(
                    title = "Memuat Session",
                    message = "Mengambil data kursus dan sesi ujian terakhir...",
                    modifier = Modifier.padding(top = AppSpacing.small),
                )
            }
            if (!uiState.errorMessage.isNullOrBlank()) {
                WarningCard(
                    title = "Gagal Memuat Data",
                    message = uiState.errorMessage,
                )
            }

            AppPrimaryButton(
                text = "Masuk E-Learning",
                onClick = onEnterELearning,
                modifier = Modifier.padding(top = AppSpacing.small),
            )
            if (uiState.hasActiveSession && uiState.activeSessionId != null) {
                AppSecondaryButton(
                    text = "Lanjut Ujian Aktif",
                    onClick = { onContinueExamSession(uiState.activeSessionId) },
                    modifier = Modifier.padding(top = AppSpacing.small),
                )
            }
        }

        SummaryStatCard(
            label = "Course Aktif",
            value = "${uiState.activeCourseCount} Course",
            badge = { StatusBadge(label = "Hari Ini", tone = BadgeTone.Neutral) },
        )

        WarningCard(
            title = "Perhatian Ujian",
            message = "Saat sesi dimulai, semua aktivitas mencurigakan akan tercatat otomatis oleh sistem.",
        )

        if (uiState.hasActiveSession) {
            WarningCard(
                title = "Sesi Ujian Terdeteksi",
                message = "Sesi sebelumnya masih tersimpan. Gunakan tombol Lanjut Ujian Aktif.",
            )
        } else if (!uiState.isLoading && uiState.activeCourseCount == 0) {
            EmptyStateCard(
                title = "Course belum tersedia",
                message = "Belum ada course aktif yang bisa diakses saat ini.",
            )
        } else {
            EmptyStateCard(
                title = "Belum ada sesi aktif",
                message = "Mulai dari Masuk E-Learning lalu pilih exam dari course yang tersedia.",
            )
        }

        Text(
            text = "Portal resmi SPH Exam Browser",
            style = MaterialTheme.typography.labelMedium,
            color = AppColors.TextSecondary,
            modifier = Modifier.padding(bottom = AppSpacing.large),
        )
    }
}

