package com.sph.exambrowser.feature_exam.presentation

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.sph.exambrowser.core.designsystem.AppSpacing
import com.sph.exambrowser.core.designsystem.components.AppPrimaryButton
import com.sph.exambrowser.core.designsystem.components.AppSecondaryButton
import com.sph.exambrowser.ui.theme.AppColors

@Composable
fun ExamCodeDialog(
    show: Boolean,
    title: String,
    message: String,
    codeValue: String,
    errorMessage: String?,
    confirmLabel: String,
    dismissLabel: String,
    onCodeChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (!show) return

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = AppColors.MaroonPrimary,
            )
        },
        text = {
            androidx.compose.foundation.layout.Column {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.TextSecondary,
                )
                OutlinedTextField(
                    value = codeValue,
                    onValueChange = onCodeChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AppSpacing.medium),
                    singleLine = true,
                    label = { Text("Kode") },
                    visualTransformation = PasswordVisualTransformation(),
                )
                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        color = AppColors.Danger,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(top = AppSpacing.small),
                    )
                }
            }
        },
        confirmButton = {
            AppPrimaryButton(
                text = confirmLabel,
                onClick = onConfirm,
            )
        },
        dismissButton = {
            AppSecondaryButton(
                text = dismissLabel,
                onClick = onDismiss,
            )
        },
        shape = MaterialTheme.shapes.large,
    )
}
