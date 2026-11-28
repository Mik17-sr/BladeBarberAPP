package com.example.bladebarber.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bladebarber.core.error.AppException
import com.example.bladebarber.features.auth.domain.usecases.LoginUseCase
import com.example.bladebarber.features.auth.presentation.state.LoginUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(private val login: LoginUseCase) : ViewModel() {
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun submit(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _state.value = LoginUiState(errorMessage = "Ingresa tu usuario y contraseña.")
            return
        }

        _state.value = LoginUiState(isLoading = true)
        viewModelScope.launch {
            try {
                _state.value = LoginUiState(session = login(username.trim(), password))
            } catch (exception: AppException) {
                _state.value = LoginUiState(errorMessage = exception.error.userMessage)
            }
        }
    }

    fun consumeSession() {
        _state.value = LoginUiState()
    }
}
