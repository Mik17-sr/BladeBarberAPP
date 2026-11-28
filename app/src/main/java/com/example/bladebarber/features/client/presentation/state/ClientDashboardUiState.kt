package com.example.bladebarber.features.client.presentation.state

import com.example.bladebarber.features.client.domain.entities.ClientDashboardSummary

data class ClientDashboardUiState(
    val isLoading: Boolean = false,
    val summary: ClientDashboardSummary? = null,
    val errorMessage: String? = null
)
