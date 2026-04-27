package com.sph.exambrowser.feature_auth.presentation

data class AdminLoginUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoginSuccess: Boolean = false,
) {
    val isSubmitEnabled: Boolean
        get() = username.isNotBlank() && password.length >= 4 && !isLoading
}
