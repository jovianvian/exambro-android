package com.sph.exambrowser.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sph.exambrowser.ui.theme.AppColors

enum class BadgeTone {
    Neutral,
    Success,
    Warning,
    Danger,
}

@Composable
fun StatusBadge(
    label: String,
    tone: BadgeTone,
    modifier: Modifier = Modifier,
) {
    val (container, border, content) = when (tone) {
        BadgeTone.Neutral -> Triple(AppColors.CreamElevated, AppColors.BorderSoft, AppColors.TextSecondary)
        BadgeTone.Success -> Triple(AppColors.Success.copy(alpha = 0.14f), AppColors.Success.copy(alpha = 0.4f), AppColors.Success)
        BadgeTone.Warning -> Triple(AppColors.Warning.copy(alpha = 0.14f), AppColors.Warning.copy(alpha = 0.4f), AppColors.Warning)
        BadgeTone.Danger -> Triple(AppColors.Danger.copy(alpha = 0.14f), AppColors.Danger.copy(alpha = 0.4f), AppColors.Danger)
    }
    Text(
        text = label,
        modifier = modifier
            .border(width = 1.dp, color = border, shape = RoundedCornerShape(999.dp))
            .background(color = container, shape = RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelMedium,
        color = content,
    )
}
