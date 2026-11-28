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
internal fun BarberScheduleView() {
    val days = listOf(
        R.string.day_monday,
        R.string.day_tuesday,
        R.string.day_wednesday,
        R.string.day_thursday,
        R.string.day_friday,
        R.string.day_saturday,
        R.string.day_sunday
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeading(stringResource(R.string.barber_nav_schedule), stringResource(R.string.schedule_weekly_subtitle))
        BarberCard {
            Text(stringResource(R.string.schedule_assigned_by_admin), color = BladeTextSecondary, fontSize = 11.sp)
            Spacer(Modifier.height(12.dp))
            days.forEachIndexed { index, dayResId ->
                val isDayOff = index == days.lastIndex
                Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(dayResId), color = BladeTextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    Text(
                        if (isDayOff) stringResource(R.string.day_off) else "08:00 – 18:00",
                        color = if (isDayOff) BladeTextSecondary else BladeGold,
                        fontSize = 12.sp
                    )
                }
                if (!isDayOff) HorizontalDivider(color = BladeBorder)
            }
        }
        InfoNotice(stringResource(R.string.schedule_contact_admin))
    }
}
