package com.example.bladebarber.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.bladebarber.features.auth.presentation.viewmodels.ForgotPasswordViewModel
import com.example.bladebarber.features.auth.presentation.viewmodels.LoginViewModel
import com.example.bladebarber.features.auth.presentation.viewmodels.RegisterViewModel
import com.example.bladebarber.features.admin.presentation.viewmodels.AdminWorkflowViewModel
import com.example.bladebarber.features.barber.presentation.viewmodels.BarberWorkflowViewModel
import com.example.bladebarber.features.client.presentation.viewmodels.ClientDashboardViewModel
import com.example.bladebarber.features.client.presentation.viewmodels.ClientWorkflowViewModel

class AppViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val viewModel = when {
            modelClass.isAssignableFrom(LoginViewModel::class.java) ->
                LoginViewModel(container.loginUseCase)
            modelClass.isAssignableFrom(RegisterViewModel::class.java) ->
                RegisterViewModel(container.registerUseCase)
            modelClass.isAssignableFrom(ForgotPasswordViewModel::class.java) ->
                ForgotPasswordViewModel(container.requestPasswordResetUseCase)
            modelClass.isAssignableFrom(ClientDashboardViewModel::class.java) ->
                ClientDashboardViewModel(container.getClientDashboardUseCase)
            modelClass.isAssignableFrom(ClientWorkflowViewModel::class.java) ->
                ClientWorkflowViewModel(container.clientApi, container.sharedApi)
            modelClass.isAssignableFrom(AdminWorkflowViewModel::class.java) ->
                AdminWorkflowViewModel(container.adminApi, container.sharedApi)
            modelClass.isAssignableFrom(BarberWorkflowViewModel::class.java) ->
                BarberWorkflowViewModel(container.barberApi, container.sharedApi)
            else -> throw IllegalArgumentException("Unsupported ViewModel: ${modelClass.name}")
        }
        return requireNotNull(modelClass.cast(viewModel)) {
            "ViewModel creation returned null for ${modelClass.name}."
        }
    }
}
