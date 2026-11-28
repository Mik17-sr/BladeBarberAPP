package com.example.bladebarber.features.auth.presentation.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import com.example.bladebarber.core.theme.BladeCardBg
import com.example.bladebarber.core.theme.BladeDarkBg
import com.example.bladebarber.core.theme.BladeError
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeSuccess
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.R
import com.example.bladebarber.main.LanguageSelector

@Composable
fun AuthBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(BladeDarkBg, Color(0xFF14120F), BladeDarkBg)
                )
            ),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
        ) {
            LanguageSelector()
        }
        content()
    }
}

@Composable
fun BladeLogo(modifier: Modifier = Modifier, size: Int = 40) {
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(BladeGold),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Default.ContentCut,
            contentDescription = stringResource(R.string.app_name),
            tint = Color.Black,
            modifier = Modifier.size((size * 0.6).dp)
        )
    }
}

@Composable
fun AuthCard(
    title: String,
    subtitle: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    AuthBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BladeCardBg)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BladeLogo(size = 48)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = BladeTextPrimary
                        )
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(subtitle, color = BladeTextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(24.dp))
                    content()
                }
            }
        }
    }
}

@Composable
fun AuthFeedback(message: String?, isSuccess: Boolean = false) {
    if (message == null) return
    val localizedMessage = when (message) {
        stringResource(R.string.validation_login_required) -> stringResource(R.string.validation_login_required)
        stringResource(R.string.validation_register_required) -> stringResource(R.string.validation_register_required)
        stringResource(R.string.validation_email) -> stringResource(R.string.validation_email)
        "El teléfono debe tener al menos 7 caracteres." ->
            stringResource(R.string.validation_phone_min_length, 7)
        "La contraseña debe tener al menos 6 caracteres." ->
            stringResource(R.string.validation_password_min_length, 6)
        stringResource(R.string.validation_password_mismatch) -> stringResource(R.string.validation_password_mismatch)
        stringResource(R.string.register_success) -> stringResource(R.string.register_success)
        stringResource(R.string.error_network) -> stringResource(R.string.error_network)
        stringResource(R.string.error_unexpected) -> stringResource(R.string.error_unexpected)
        else -> message
    }
    val color = if (isSuccess) BladeSuccess else BladeError
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = localizedMessage,
            color = color,
            modifier = Modifier.padding(12.dp),
            fontSize = 14.sp
        )
    }
    Spacer(Modifier.height(12.dp))
}

@Composable
fun AuthSubmitButton(
    label: String,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    androidx.compose.material3.Button(
        onClick = onClick,
        enabled = !isLoading,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(12.dp),
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = BladeGold)
    ) {
        if (isLoading) {
            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color.Black,
                strokeWidth = 2.dp
            )
        } else {
            Text(label, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false
) {
    val visualTransformation = if (isPassword) {
        androidx.compose.ui.text.input.PasswordVisualTransformation()
    } else {
        androidx.compose.ui.text.input.VisualTransformation.None
    }
    androidx.compose.material3.OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        visualTransformation = visualTransformation,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = if (isPassword) {
                androidx.compose.ui.text.input.KeyboardType.Password
            } else {
                androidx.compose.ui.text.input.KeyboardType.Text
            }
        ),
        shape = RoundedCornerShape(12.dp),
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
            focusedBorderColor = BladeGold,
            unfocusedBorderColor = com.example.bladebarber.core.theme.BladeBorder,
            focusedLabelColor = BladeGold,
            unfocusedLabelColor = BladeTextSecondary,
            cursorColor = BladeGold
        )
    )
}
