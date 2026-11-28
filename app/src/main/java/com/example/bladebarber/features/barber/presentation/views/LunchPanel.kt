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
internal fun BarberLunchView() {
    var saved by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeading(stringResource(R.string.barber_nav_lunch), stringResource(R.string.lunch_subtitle))
        BarberCard {
            Text(stringResource(R.string.select_block_upper), color = BladeTextSecondary, fontSize = 11.sp)
            Spacer(Modifier.height(12.dp))
            BarberInput("28/08/2026", {}, stringResource(R.string.date_label), readOnly = true)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LunchOption("12:00", stringResource(R.string.until_time, "13:00"), Modifier.weight(1f))
                LunchOption("13:00", stringResource(R.string.until_time, "14:00"), Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            GoldButton(if (saved) stringResource(R.string.block_saved) else stringResource(R.string.save_block)) { saved = true }
        }
    }
}

@Composable
internal fun LunchOption(time: String, note: String, modifier: Modifier) {
    var selected by remember { mutableStateOf(time == "12:00") }
    Surface(
        modifier = modifier,
        color = if (selected) BladeGold.copy(alpha = 0.12f) else BladeDarkBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (selected) BladeGold else BladeBorder),
        onClick = { selected = !selected }
    ) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(time, color = BladeTextPrimary, fontWeight = FontWeight.Bold)
            Text(note, color = BladeTextSecondary, fontSize = 10.sp)
        }
    }
}
