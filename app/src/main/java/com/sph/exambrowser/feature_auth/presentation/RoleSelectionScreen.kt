package com.sph.exambrowser.feature_auth.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.sph.exambrowser.core.designsystem.AppSpacing
import com.sph.exambrowser.core.designsystem.components.AppPrimaryButton
import com.sph.exambrowser.core.designsystem.components.AppSecondaryButton
import com.sph.exambrowser.core.designsystem.components.AppSoftCard
import com.sph.exambrowser.core.designsystem.components.SphTopAppBar
import com.sph.exambrowser.ui.theme.AppColors

@Composable
fun RoleSelectionScreen(
    onStudentSelected: () -> Unit,
    onAdminSelected: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = AppSpacing.large)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.large),
    ) {
        SphTopAppBar(
            title = "SPH Exam Browser",
            subtitle = "Role Access Selection",
        )

        Text(
            text = "Pilih akses sesuai peran sesi ujian Anda.",
            style = MaterialTheme.typography.bodyLarge,
            color = AppColors.TextSecondary,
        )

        AppSoftCard(
            title = "Student Access",
            subtitle = "Masuk sebagai siswa untuk membuka course Moodle dan mengikuti exam mode.",
        ) {
            AppPrimaryButton(text = "Masuk Sebagai Student", onClick = onStudentSelected)
        }

        AppSoftCard(
            title = "Super Admin / Petugas",
            subtitle = "Masuk untuk monitoring ujian aktif, pengaturan kode, dan verifikasi pelanggaran.",
        ) {
            AppSecondaryButton(text = "Masuk Sebagai Admin", onClick = onAdminSelected)
        }

        Text(
            text = "Pastikan memilih role yang benar sebelum melanjutkan.",
            modifier = Modifier.align(Alignment.CenterHorizontally),
            style = MaterialTheme.typography.labelMedium,
            color = AppColors.TextSecondary,
        )
    }
}

