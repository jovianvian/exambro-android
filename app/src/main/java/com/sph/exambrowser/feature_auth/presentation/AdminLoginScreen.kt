package com.sph.exambrowser.feature_auth.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sph.exambrowser.core.designsystem.AppSpacing
import com.sph.exambrowser.core.designsystem.components.AppConfirmationDialog
import com.sph.exambrowser.core.designsystem.components.AppPrimaryButton
import com.sph.exambrowser.core.designsystem.components.AppSoftCard
import com.sph.exambrowser.core.designsystem.components.BadgeTone
import com.sph.exambrowser.core.designsystem.components.SphTopAppBar
import com.sph.exambrowser.core.designsystem.components.StatusBadge
import com.sph.exambrowser.core.designsystem.components.WarningCard

@Composable
fun AdminLoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: AdminLoginViewModel = hiltViewModel(),
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    val showDialogState = remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isLoginSuccess) {
        if (uiState.isLoginSuccess) {
            onLoginSuccess()
            viewModel.consumeLoginSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AppSpacing.large),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.large),
    ) {
        SphTopAppBar(
            title = "Admin Access",
            subtitle = "Monitoring & exam control panel",
        )
        AppSoftCard(
            title = "Login Petugas",
            subtitle = "Gunakan akun petugas resmi untuk mengakses dashboard monitoring.",
        ) {
            OutlinedTextField(
                value = uiState.username,
                onValueChange = viewModel::onUsernameChange,
                label = { Text("Username") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = AppSpacing.small),
            )
            OutlinedTextField(
                value = uiState.password,
                onValueChange = viewModel::onPasswordChange,
                label = { Text("Password") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = AppSpacing.small),
            )
            AppPrimaryButton(
                text = if (uiState.isLoading) "Memproses..." else "Masuk Dashboard",
                onClick = { showDialogState.value = true },
                enabled = uiState.isSubmitEnabled,
                modifier = Modifier.padding(top = AppSpacing.medium),
            )
            uiState.errorMessage?.let { error ->
                StatusBadge(
                    label = error,
                    tone = BadgeTone.Danger,
                    modifier = Modifier.padding(top = AppSpacing.small),
                )
            }
        }
        WarningCard(
            title = "Restricted Area",
            message = "Semua perubahan kode ujian dan konfigurasi akan tercatat pada audit log.",
        )
    }

    AppConfirmationDialog(
        show = showDialogState.value,
        title = "Konfirmasi Login",
        message = "Lanjut masuk ke dashboard admin?",
        confirmLabel = "Lanjut",
        dismissLabel = "Batal",
        onConfirm = {
            showDialogState.value = false
            viewModel.login()
        },
        onDismiss = { showDialogState.value = false },
    )
}

