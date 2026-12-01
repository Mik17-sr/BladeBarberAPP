package com.example.bladebarber.features.client.presentation.views

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import com.example.bladebarber.features.client.presentation.viewmodels.ClientDashboardViewModel
import com.example.bladebarber.features.client.presentation.viewmodels.ClientWorkflowViewModel

@Composable
fun ClientDashboardRoute(
    clientName: String,
    onLogout: () -> Unit,
    viewModel: ClientDashboardViewModel,
    workflowViewModel: ClientWorkflowViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.load()
    }
    ClientDashboardScreen(
        clientName = clientName,
        onLogout = onLogout,
        dashboardState = state,
        workflowViewModel = workflowViewModel
    )
}
