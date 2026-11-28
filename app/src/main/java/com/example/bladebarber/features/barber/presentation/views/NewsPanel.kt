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
internal fun BarberNewsView() {
    var registered by remember { mutableStateOf(false) }
    var reason by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeading(stringResource(R.string.availability_notices), stringResource(R.string.notice_subtitle))
        BarberCard {
            Text(stringResource(R.string.new_notice_upper), color = BladeTextSecondary, fontSize = 11.sp)
            Spacer(Modifier.height(12.dp))
            BarberInput("28/08/2026", {}, stringResource(R.string.affected_date), readOnly = true)
            Spacer(Modifier.height(10.dp))
            BarberInput(reason, { reason = it; registered = false }, "Motivo")
            Spacer(Modifier.height(12.dp))
            GoldButton(stringResource(R.string.register_notice), enabled = reason.isNotBlank()) { registered = true }
            if (registered) Text(stringResource(R.string.notice_submitted), color = BladeSuccess, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        }
        ScreenHeading(stringResource(R.string.my_recent_notices), "")
        BarberCard {
            Text(stringResource(R.string.notice_absence_date), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(stringResource(R.string.notice_pending_review), color = BladeGold, fontSize = 11.sp)
        }
    }
}
