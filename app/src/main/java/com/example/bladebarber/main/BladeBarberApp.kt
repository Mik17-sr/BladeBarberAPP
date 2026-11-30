package com.example.bladebarber.main

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bladebarber.core.di.AppContainer
import com.example.bladebarber.core.di.AppViewModelFactory
import com.example.bladebarber.core.error.AppException
import com.example.bladebarber.core.theme.BladeBarberTheme
import com.example.bladebarber.features.admin.presentation.views.AdminDashboardScreen
import com.example.bladebarber.features.auth.domain.entities.AuthSession
import com.example.bladebarber.features.auth.domain.entities.UserRole
import com.example.bladebarber.features.auth.presentation.viewmodels.ForgotPasswordViewModel
import com.example.bladebarber.features.auth.presentation.viewmodels.LoginViewModel
import com.example.bladebarber.features.auth.presentation.viewmodels.RegisterViewModel
import com.example.bladebarber.features.auth.presentation.views.ForgotPasswordRoute
import com.example.bladebarber.features.auth.presentation.views.LoginRoute
import com.example.bladebarber.features.auth.presentation.views.RegisterRoute
import com.example.bladebarber.features.barber.presentation.views.BarberDashboardScreen
import com.example.bladebarber.features.client.presentation.viewmodels.ClientDashboardViewModel
import com.example.bladebarber.features.client.presentation.views.ClientDashboardRoute
import kotlinx.coroutines.launch

@Composable
fun BladeBarberApp(container: AppContainer) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val factory = remember(container) { AppViewModelFactory(container) }

    BladeBarberTheme {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = "login",
                modifier = Modifier.padding(padding)
            ) {
                composable("login") {
                    val viewModel: LoginViewModel = viewModel(factory = factory)
                    LoginRoute(
                        viewModel = viewModel,
                        onNavigateRegister = { navController.navigate("register") },
                        onNavigateForgot = { navController.navigate("forgot") },
                        onLoginSuccess = { session ->
                            val route = dashboardRoute(session)
                            navController.navigate(
                                "$route/${Uri.encode(session.user.name)}"
                            ) {
                                popUpTo(navController.graph.id) { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    )
                }
                composable("register") {
                    val viewModel: RegisterViewModel = viewModel(factory = factory)
                    RegisterRoute(viewModel) {
                        navController.navigate("login") {
                            popUpTo("register") { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
                composable("forgot") {
                    val viewModel: ForgotPasswordViewModel = viewModel(factory = factory)
                    ForgotPasswordRoute(viewModel) { navController.popBackStack() }
                }
                composable(
                    route = "admin_dashboard/{name}",
                    arguments = listOf(navArgument("name") { type = NavType.StringType })
                ) {
                    AdminDashboardScreen(
                        adminApi = container.adminApi,
                        sharedApi = container.sharedApi,
                        onLogout = {
                            logoutAndReturn(
                                container,
                                navController,
                                snackbarHostState,
                                scope
                            )
                        }
                    )
                }
                composable(
                    route = "barber_dashboard/{name}",
                    arguments = listOf(navArgument("name") { type = NavType.StringType })
                ) { entry ->
                    BarberDashboardScreen(
                        barberName = entry.arguments?.getString("name").orEmpty().ifBlank { "Barbero" },
                        barberApi = container.barberApi,
                        sharedApi = container.sharedApi,
                        onLogout = {
                            logoutAndReturn(
                                container,
                                navController,
                                snackbarHostState,
                                scope
                            )
                        }
                    )
                }
                composable(
                    route = "client_dashboard/{name}",
                    arguments = listOf(navArgument("name") { type = NavType.StringType })
                ) { entry ->
                    val viewModel: ClientDashboardViewModel = viewModel(factory = factory)
                    ClientDashboardRoute(
                        clientName = entry.arguments?.getString("name").orEmpty().ifBlank { "Usuario" },
                        onLogout = {
                            logoutAndReturn(
                                container,
                                navController,
                                snackbarHostState,
                                scope
                            )
                        },
                        viewModel = viewModel,
                        clientApi = container.clientApi,
                        sharedApi = container.sharedApi
                    )
                }
            }
        }
    }
}

private fun dashboardRoute(session: AuthSession): String = when (session.user.role) {
    UserRole.ADMIN -> "admin_dashboard"
    UserRole.BARBER -> "barber_dashboard"
    UserRole.CLIENT -> "client_dashboard"
}

private fun logoutAndReturn(
    container: AppContainer,
    navController: androidx.navigation.NavHostController,
    snackbarHostState: SnackbarHostState,
    scope: kotlinx.coroutines.CoroutineScope
) {
    scope.launch {
        var errorMessage: String? = null
        try {
            container.logoutUseCase()
        } catch (exception: AppException) {
            errorMessage = exception.error.userMessage
        }
        navController.navigate("login") {
            popUpTo(navController.graph.id) { inclusive = false }
            launchSingleTop = true
        }
        errorMessage?.let { snackbarHostState.showSnackbar(it) }
    }
}
