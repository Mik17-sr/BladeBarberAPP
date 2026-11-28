package com.example.bladebarber.features.auth.presentation.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.res.stringResource
import com.example.bladebarber.R
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.features.auth.presentation.viewmodels.RegisterViewModel

@Composable
fun RegisterRoute(
    viewModel: RegisterViewModel,
    onNavigateLogin: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.successMessage) {
        if (state.successMessage != null) onNavigateLogin()
    }
    RegisterScreen(
        isLoading = state.isLoading,
        errorMessage = state.errorMessage,
        onRegister = viewModel::submit,
        onNavigateLogin = onNavigateLogin
    )
}

@Composable
fun RegisterScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onRegister: (String, String, String, String, String, String) -> Unit,
    onNavigateLogin: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordConfirmation by remember { mutableStateOf("") }

    AuthCard(stringResource(R.string.auth_create_account), stringResource(R.string.auth_register_subtitle)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AuthFeedback(errorMessage)
            AuthTextField(name, { name = it }, stringResource(R.string.auth_full_name))
            AuthTextField(username, { username = it }, stringResource(R.string.auth_username))
            AuthTextField(email, { email = it }, stringResource(R.string.auth_email))
            AuthTextField(phone, { phone = it }, stringResource(R.string.auth_phone))
            AuthTextField(password, { password = it }, stringResource(R.string.auth_password), isPassword = true)
            AuthTextField(
                passwordConfirmation,
                { passwordConfirmation = it },
                stringResource(R.string.auth_confirm_password),
                isPassword = true
            )
            AuthSubmitButton(stringResource(R.string.auth_register), isLoading) {
                onRegister(name, username, email, phone, password, passwordConfirmation)
            }
            TextButton(onClick = onNavigateLogin) {
                Text(stringResource(R.string.auth_back_to_login), color = BladeTextSecondary)
            }
        }
    }
}
