package com.example.bladebarber.features.auth.presentation.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.res.stringResource
import com.example.bladebarber.R
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.features.auth.presentation.viewmodels.ForgotPasswordViewModel

@Composable
fun ForgotPasswordRoute(
    viewModel: ForgotPasswordViewModel,
    onNavigateLogin: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ForgotPasswordScreen(
        isLoading = state.isLoading,
        errorMessage = state.errorMessage,
        successMessage = state.successMessage,
        onSubmit = viewModel::submit,
        onReset = viewModel::reset,
        resetComplete = state.resetComplete,
        onNavigateLogin = onNavigateLogin
    )
}

@Composable
fun ForgotPasswordScreen(
    isLoading: Boolean,
    errorMessage: String?,
    successMessage: String?,
    onSubmit: (String) -> Unit,
    onReset: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    resetComplete: Boolean = false,
    onNavigateLogin: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    val instructionsSent = successMessage != null
    AuthCard(stringResource(R.string.auth_forgot_access), stringResource(R.string.auth_reset_subtitle)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AuthFeedback(errorMessage)
            AuthFeedback(successMessage, isSuccess = true)
            AuthTextField(email, { email = it }, stringResource(R.string.auth_registered_email))
            if (instructionsSent && !resetComplete) {
                AuthTextField(token, { token = it }, stringResource(R.string.workflow_reset_token))
                AuthTextField(password, { password = it }, stringResource(R.string.profile_new_password), isPassword = true)
                AuthTextField(confirmation, { confirmation = it }, stringResource(R.string.auth_confirm_password), isPassword = true)
                AuthSubmitButton(stringResource(R.string.change_password), isLoading) {
                    onReset(email, token, password, confirmation)
                }
            } else if (resetComplete) {
                TextButton(onClick = onNavigateLogin) {
                    Text(stringResource(R.string.workflow_go_to_login), color = BladeTextSecondary)
                }
            } else {
                AuthSubmitButton(stringResource(R.string.auth_send_instructions), isLoading) {
                    if (email.contains("@")) {
                        onSubmit(email)
                    }
                }
            }
            TextButton(onClick = onNavigateLogin) {
                Text(stringResource(R.string.auth_back_to_login), color = BladeTextSecondary)
            }
        }
    }
}
