package com.example.bladebarber.features.auth.presentation.state

import com.example.bladebarber.features.auth.domain.entities.AuthSession

data class LoginUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val session: AuthSession? = null
)
