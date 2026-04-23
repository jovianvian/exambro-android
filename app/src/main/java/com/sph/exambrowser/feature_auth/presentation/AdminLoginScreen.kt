package com.sph.exambrowser.feature_auth.presentation

import androidx.compose.runtime.Composable
import com.sph.exambrowser.core.PlaceholderScaffold

@Composable
fun AdminLoginScreen(onLoginSuccess: () -> Unit) {
    PlaceholderScaffold(
        title = "Admin Login",
        subtitle = "Authenticate super admin / petugas account.",
        actionLabel = "Mock Login",
        onAction = onLoginSuccess,
    )
}

