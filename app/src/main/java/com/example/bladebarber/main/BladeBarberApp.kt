package com.example.bladebarber.main

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bladebarber.BuildConfig
import com.example.bladebarber.R
import com.example.bladebarber.core.di.AppContainer
import com.example.bladebarber.core.di.AppViewModelFactory
import com.example.bladebarber.core.error.AppException
import com.example.bladebarber.core.theme.BladeBarberTheme
import com.example.bladebarber.features.admin.presentation.views.AdminDashboardScreen
import com.example.bladebarber.features.admin.presentation.viewmodels.AdminWorkflowViewModel
import com.example.bladebarber.features.shared.data.datasources.remote.DeviceTokenRequest
import com.example.bladebarber.features.auth.domain.entities.AuthSession
import com.example.bladebarber.features.auth.domain.entities.UserRole
import com.example.bladebarber.features.auth.presentation.viewmodels.ForgotPasswordViewModel
import com.example.bladebarber.features.auth.presentation.viewmodels.LoginViewModel
import com.example.bladebarber.features.auth.presentation.viewmodels.RegisterViewModel
import com.example.bladebarber.features.auth.presentation.views.ForgotPasswordRoute
import com.example.bladebarber.features.auth.presentation.views.LoginRoute
import com.example.bladebarber.features.auth.presentation.views.RegisterRoute
import com.example.bladebarber.features.barber.presentation.views.BarberDashboardScreen
import com.example.bladebarber.features.barber.presentation.viewmodels.BarberWorkflowViewModel
import com.example.bladebarber.features.client.presentation.viewmodels.ClientDashboardViewModel
import com.example.bladebarber.features.client.presentation.viewmodels.ClientWorkflowViewModel
import com.example.bladebarber.features.client.presentation.views.ClientDashboardRoute
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun BladeBarberApp(container: AppContainer) {
    val context = LocalContext.current
    val localNetworkRequired = remember {
        Build.VERSION.SDK_INT >= 37 && usesLocalNetworkEndpoint(BuildConfig.API_BASE_URL)
    }
    var localNetworkGranted by remember(localNetworkRequired) {
        mutableStateOf(
            !localNetworkRequired ||
                context.checkSelfPermission(Manifest.permission.ACCESS_LOCAL_NETWORK) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val localNetworkPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        localNetworkGranted = granted
    }
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val factory = remember(container) { AppViewModelFactory(container) }
    val registerPushToken: () -> Unit = {
        scope.launch {
            try {
                val firebaseApp = FirebaseApp.initializeApp(context)
                    ?: throw IllegalStateException(context.getString(R.string.firebase_config_missing))
                val token = withContext(Dispatchers.IO) {
                    Tasks.await(FirebaseMessaging.getInstance().token)
                }
                container.sharedApi.registerDeviceToken(DeviceTokenRequest(token))
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                snackbarHostState.showSnackbar(
                    context.getString(
                        R.string.push_registration_error,
                        exception.localizedMessage ?: context.getString(R.string.error_unexpected)
                    )
                )
            }
        }
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            registerPushToken()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar(context.getString(R.string.push_permission_denied))
            }
        }
    }

    BladeBarberTheme {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { padding ->
            if (localNetworkRequired && !localNetworkGranted) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(stringResource(R.string.local_network_access_title))
                    Text(
                        stringResource(R.string.local_network_access_message),
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                    Button(
                        onClick = {
                            localNetworkPermissionLauncher.launch(
                                Manifest.permission.ACCESS_LOCAL_NETWORK
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.local_network_access_button))
                    }
                }
            } else {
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
                            if (
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                                PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                registerPushToken()
                            }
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
                    val viewModel: AdminWorkflowViewModel = viewModel(factory = factory)
                    AdminDashboardScreen(
                        viewModel = viewModel,
                        onLogout = {
                            logoutAndReturn(
                                container,
                                navController,
                                snackbarHostState,
                                scope,
                                context
                            )
                        }
                    )
                }
                composable(
                    route = "barber_dashboard/{name}",
                    arguments = listOf(navArgument("name") { type = NavType.StringType })
                ) { entry ->
                    val viewModel: BarberWorkflowViewModel = viewModel(factory = factory)
                    BarberDashboardScreen(
                        barberName = entry.arguments?.getString("name").orEmpty().ifBlank { "Barbero" },
                        viewModel = viewModel,
                        onLogout = {
                            logoutAndReturn(
                                container,
                                navController,
                                snackbarHostState,
                                scope,
                                context
                            )
                        }
                    )
                }
                composable(
                    route = "client_dashboard/{name}",
                    arguments = listOf(navArgument("name") { type = NavType.StringType })
                ) { entry ->
                    val viewModel: ClientDashboardViewModel = viewModel(factory = factory)
                    val workflowViewModel: ClientWorkflowViewModel = viewModel(factory = factory)
                    ClientDashboardRoute(
                        clientName = entry.arguments?.getString("name").orEmpty().ifBlank { "Usuario" },
                        onLogout = {
                            logoutAndReturn(
                                container,
                                navController,
                                snackbarHostState,
                                scope,
                                context
                            )
                        },
                        viewModel = viewModel,
                        workflowViewModel = workflowViewModel
                    )
                }
            }
        }
    }
}
}

private fun usesLocalNetworkEndpoint(baseUrl: String): Boolean {
    val host = Uri.parse(baseUrl).host?.lowercase() ?: return false
    if (host == "localhost" || host == "10.0.2.2" || host == "::1" ||
        host.endsWith(".local") || host.endsWith(".lan") || host.startsWith("fe80:")
    ) {
        return true
    }

    val octets = host.split('.').map { it.toIntOrNull() ?: return false }
    if (octets.size != 4 || octets.any { it !in 0..255 }) return false
    return octets[0] == 10 ||
        (octets[0] == 192 && octets[1] == 168) ||
        (octets[0] == 172 && octets[1] in 16..31) ||
        octets[0] == 127 ||
        (octets[0] == 169 && octets[1] == 254)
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
    scope: kotlinx.coroutines.CoroutineScope,
    context: android.content.Context
) {
    scope.launch {
        var errorMessage: String? = null
        try {
            val firebaseApp = FirebaseApp.initializeApp(context)
            if (firebaseApp != null) {
                val token = withContext(Dispatchers.IO) {
                    Tasks.await(FirebaseMessaging.getInstance().token)
                }
                container.sharedApi.unregisterDeviceToken(DeviceTokenRequest(token))
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            errorMessage = context.getString(R.string.push_unregister_error)
        }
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
