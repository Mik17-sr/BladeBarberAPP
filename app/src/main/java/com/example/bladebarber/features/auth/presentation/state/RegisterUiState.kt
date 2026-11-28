package com.example.bladebarber.features.auth.presentation.state

data class RegisterUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)
