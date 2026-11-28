package com.example.bladebarber.features.barber.presentation.views

import androidx.compose.ui.res.stringResource
import com.example.bladebarber.R
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bladebarber.core.theme.*
import kotlinx.coroutines.launch

@Composable
internal fun BarberEditProfileView(name: String) {
    var displayName by remember { mutableStateOf(name) }
    var email by remember { mutableStateOf("juan.barbero@barberos.com") }
    var phone by remember { mutableStateOf("+57 300 000 0000") }
    val defaultSpecialty = stringResource(R.string.haircut_beard_style)
    var specialty by remember { mutableStateOf(defaultSpecialty) }
    var description by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BarberCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(displayName.firstOrNull()?.toString() ?: "J", size = 54)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(stringResource(R.string.edit_profile), color = BladeTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.edit_profile_hint), color = BladeTextSecondary, fontSize = 11.sp)
                }
            }
        }
        BarberCard {
            Text(stringResource(R.string.personal_data), color = BladeTextSecondary, fontSize = 11.sp)
            Spacer(Modifier.height(10.dp))
            BarberInput(displayName, { displayName = it; saved = false }, stringResource(R.string.auth_full_name))
            Spacer(Modifier.height(8.dp))
            BarberInput(email, { email = it; saved = false }, stringResource(R.string.auth_email))
            Spacer(Modifier.height(8.dp))
            BarberInput(phone, { phone = it; saved = false }, stringResource(R.string.auth_phone))
            Spacer(Modifier.height(8.dp))
            BarberInput(specialty, { specialty = it; saved = false }, stringResource(R.string.field_specialty))
            Spacer(Modifier.height(8.dp))
            BarberInput(description, { description = it; saved = false }, stringResource(R.string.field_description), minLines = 3)
            Spacer(Modifier.height(12.dp))
            GoldButton(stringResource(R.string.save_profile)) { saved = true }
            if (saved) Text(stringResource(R.string.profile_saved_session), color = BladeSuccess, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
internal fun BarberPasswordView() {
    var current by remember { mutableStateOf("") }
    var new by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val passwordSavedMessage = stringResource(R.string.password_saved_session)
    val passwordMismatchMessage = stringResource(R.string.new_password_mismatch)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BarberCard {
            Text(stringResource(R.string.change_password).uppercase(), color = BladeTextSecondary, fontSize = 11.sp)
            HorizontalDivider(color = BladeBorder, modifier = Modifier.padding(vertical = 12.dp))
            BarberInput(current, { current = it; message = "" }, stringResource(R.string.profile_current_password), isPassword = true)
            Spacer(Modifier.height(12.dp))
            BarberInput(new, { new = it; message = "" }, stringResource(R.string.profile_new_password), isPassword = true)
            Spacer(Modifier.height(12.dp))
            BarberInput(confirm, { confirm = it; message = "" }, stringResource(R.string.auth_confirm_password), isPassword = true)
            Spacer(Modifier.height(16.dp))
            GoldButton(stringResource(R.string.update_password), enabled = current.isNotBlank() && new.isNotBlank() && confirm.isNotBlank()) {
                message = if (new == confirm) passwordSavedMessage else passwordMismatchMessage
            }
            if (message.isNotBlank()) Text(message, color = if (new == confirm) BladeSuccess else BladeError, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        }
    }
}
