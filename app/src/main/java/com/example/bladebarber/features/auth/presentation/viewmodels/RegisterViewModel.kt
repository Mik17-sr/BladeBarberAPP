package com.example.bladebarber.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bladebarber.core.error.AppException
import com.example.bladebarber.features.auth.domain.usecases.RegisterUseCase
import com.example.bladebarber.features.auth.presentation.state.RegisterUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RegisterViewModel(private val register: RegisterUseCase) : ViewModel() {
    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    fun submit(
        name: String,
        username: String,
        email: String,
        phone: String,
        password: String,
        passwordConfirmation: String
    ) {
        val validationError = when {
            listOf(name, username, email, phone, password, passwordConfirmation).any(String::isBlank) ->
                "Completa todos los campos."
            !email.contains("@") -> "Ingresa un correo válido."
            phone.trim().length < 7 -> "El teléfono debe tener al menos 7 caracteres."
            password.length < 6 -> "La contraseña debe tener al menos 6 caracteres."
            password != passwordConfirmation -> "Las contraseñas no coinciden."
            else -> null
        }
        if (validationError != null) {
            _state.value = RegisterUiState(errorMessage = validationError)
            return
        }

        _state.value = RegisterUiState(isLoading = true)
        viewModelScope.launch {
            try {
                register(name, username, email, phone, password, passwordConfirmation)
                _state.value = RegisterUiState(successMessage = "Cuenta creada. Ya puedes iniciar sesión.")
            } catch (exception: AppException) {
                _state.value = RegisterUiState(errorMessage = exception.error.userMessage)
            }
        }
    }
}
