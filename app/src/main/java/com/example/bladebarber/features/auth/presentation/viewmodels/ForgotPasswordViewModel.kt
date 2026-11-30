package com.example.bladebarber.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bladebarber.core.error.AppException
import com.example.bladebarber.features.auth.domain.usecases.RequestPasswordResetUseCase
import com.example.bladebarber.features.auth.presentation.state.ForgotPasswordUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ForgotPasswordViewModel(
    private val requestPasswordReset: RequestPasswordResetUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(ForgotPasswordUiState())
    val state: StateFlow<ForgotPasswordUiState> = _state.asStateFlow()

    fun submit(email: String) {
        if (email.isBlank() || !email.contains("@")) {
            _state.value = ForgotPasswordUiState(errorMessage = "Ingresa un correo válido.")
            return
        }

        _state.value = ForgotPasswordUiState(isLoading = true)
        viewModelScope.launch {
            try {
                _state.value = ForgotPasswordUiState(
                    successMessage = requestPasswordReset(email.trim())
                )
            } catch (exception: AppException) {
                _state.value = ForgotPasswordUiState(errorMessage = exception.error.userMessage)
            }
        }
    }

    fun reset(email: String, token: String, password: String, confirmation: String) {
        if (token.isBlank() || password.length < 6 || password != confirmation) {
            _state.value = ForgotPasswordUiState(errorMessage = "Revisa el código y confirma una contraseña de al menos 6 caracteres.")
            return
        }
        _state.value = ForgotPasswordUiState(isLoading = true)
        viewModelScope.launch {
            try {
                _state.value = ForgotPasswordUiState(
                    successMessage = requestPasswordReset.reset(email.trim(), token.trim(), password),
                    resetComplete = true
                )
            } catch (exception: AppException) {
                _state.value = ForgotPasswordUiState(errorMessage = exception.error.userMessage)
            }
        }
    }
}
