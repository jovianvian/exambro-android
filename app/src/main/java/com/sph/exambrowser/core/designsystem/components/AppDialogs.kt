package com.sph.exambrowser.core.designsystem.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun AppConfirmationDialog(
    show: Boolean,
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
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
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
            )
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
