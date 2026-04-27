package com.sph.exambrowser.feature_auth.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import com.sph.exambrowser.core.designsystem.AppSpacing
import com.sph.exambrowser.core.designsystem.components.AppPrimaryButton
import com.sph.exambrowser.core.designsystem.components.AppSoftCard
import com.sph.exambrowser.ui.theme.AppColors

@Composable
fun SplashScreen(onContinue: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(AppColors.CreamElevated, AppColors.CreamBackground),
                ),
            )
            .padding(AppSpacing.xLarge),
        verticalArrangement = Arrangement.Center,
    ) {
        AppSoftCard(
            title = "SPH Exam Browser",
            subtitle = "Secure Moodle exam environment for official school assessment.",
        ) {
            Text(
                text = "Academic Integrity Mode",
                style = MaterialTheme.typography.labelLarge,
                color = AppColors.MaroonSecondary,
                fontWeight = FontWeight.SemiBold,
            )
            AppPrimaryButton(
                text = "Masuk",
                onClick = onContinue,
                modifier = Modifier.padding(top = AppSpacing.small),
            )
        }
        Text(
            text = "Version 1.0.0",
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = AppSpacing.large),
            style = MaterialTheme.typography.labelMedium,
            color = AppColors.TextSecondary,
        )
    }
}

