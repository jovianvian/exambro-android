package com.sph.exambrowser.feature_auth.presentation

import androidx.compose.runtime.Composable
import com.sph.exambrowser.core.PlaceholderScaffold

@Composable
fun SplashScreen(onContinue: () -> Unit) {
    PlaceholderScaffold(
        title = "SPH Exam Browser",
        subtitle = "Initializing secure exam environment...",
        actionLabel = "Continue",
        onAction = onContinue,
    )
}

