package com.example.bladebarber.features.client.presentation.views

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import com.example.bladebarber.features.client.data.datasources.remote.ClientApi
import com.example.bladebarber.features.client.presentation.viewmodels.ClientDashboardViewModel
import com.example.bladebarber.features.shared.data.datasources.remote.SharedApi

@Composable
fun ClientDashboardRoute(
    clientName: String,
    onLogout: () -> Unit,
    viewModel: ClientDashboardViewModel,
    clientApi: ClientApi,
    sharedApi: SharedApi
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.load()
    }
    ClientDashboardScreen(
        clientName = clientName,
        onLogout = onLogout,
        dashboardState = state,
        clientApi = clientApi,
        sharedApi = sharedApi
    )
}
