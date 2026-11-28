package com.example.bladebarber.features.auth.presentation.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bladebarber.R
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.features.auth.domain.entities.AuthSession
import com.example.bladebarber.features.auth.presentation.state.LoginUiState
import com.example.bladebarber.features.auth.presentation.viewmodels.LoginViewModel

@Composable
fun LoginRoute(
    viewModel: LoginViewModel,
    onNavigateRegister: () -> Unit,
    onNavigateForgot: () -> Unit,
    onLoginSuccess: (AuthSession) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.session) {
        state.session?.let {
            onLoginSuccess(it)
            viewModel.consumeSession()
        }
    }
    LoginScreen(
        state = state,
        onLogin = viewModel::submit,
        onNavigateRegister = onNavigateRegister,
        onNavigateForgot = onNavigateForgot
    )
}

@Composable
fun LoginScreen(
    state: LoginUiState,
    onLogin: (String, String) -> Unit,
    onNavigateRegister: () -> Unit,
    onNavigateForgot: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    AuthCard(
        title = stringResource(R.string.auth_welcome),
        subtitle = stringResource(R.string.auth_login_subtitle)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AuthFeedback(state.errorMessage)
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text(stringResource(R.string.auth_username)) },
                leadingIcon = { Icon(Icons.Default.Person, null, tint = BladeGold) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BladeGold,
                    unfocusedLabelColor = BladeTextSecondary,
                    cursorColor = BladeGold
                )
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(stringResource(R.string.auth_password)) },
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = BladeGold) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BladeGold,
                    unfocusedLabelColor = BladeTextSecondary,
                    cursorColor = BladeGold
                )
            )
            AuthSubmitButton(stringResource(R.string.auth_login), state.isLoading) {
                onLogin(username, password)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                TextButton(onClick = onNavigateForgot) {
                    Text(stringResource(R.string.auth_forgot_password), color = BladeTextSecondary, fontSize = 12.sp)
                }
                TextButton(onClick = onNavigateRegister) {
                    Text(stringResource(R.string.auth_create_account), color = BladeGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
