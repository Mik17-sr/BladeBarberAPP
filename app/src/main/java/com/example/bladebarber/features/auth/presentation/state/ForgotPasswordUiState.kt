package com.example.bladebarber.features.auth.presentation.state

data class ForgotPasswordUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val resetComplete: Boolean = false
)
