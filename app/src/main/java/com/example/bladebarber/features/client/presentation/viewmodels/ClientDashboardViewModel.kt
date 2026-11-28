package com.example.bladebarber.features.client.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bladebarber.core.error.AppException
import com.example.bladebarber.features.client.domain.usecases.GetClientDashboardUseCase
import com.example.bladebarber.features.client.presentation.state.ClientDashboardUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ClientDashboardViewModel(
    private val getClientDashboard: GetClientDashboardUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(ClientDashboardUiState(isLoading = true))
    val state: StateFlow<ClientDashboardUiState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)
            try {
                _state.value = ClientDashboardUiState(summary = getClientDashboard())
            } catch (exception: AppException) {
                _state.value = ClientDashboardUiState(errorMessage = exception.error.userMessage)
            }
        }
    }
}
