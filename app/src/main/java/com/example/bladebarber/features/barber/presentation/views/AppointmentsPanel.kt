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
internal fun BarberAppointmentsView(name: String, compact: Boolean) {
    val appointments = emptyList<Triple<String, String, String>>()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (compact) {
            Column(
                Modifier.fillMaxWidth()
                    .background(Brush.linearGradient(listOf(Color(0xFF1B2B37), Color(0xFF202020))), RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFF314451), RoundedCornerShape(16.dp))
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(stringResource(R.string.barber_panel_today), color = Color(0xFF8ABBE3), fontSize = 10.sp, letterSpacing = 1.sp)
                Text(stringResource(R.string.barber_greeting, name.uppercase()), color = BladeTextPrimary, fontSize = 20.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.scheduled_today, 0), color = BladeTextSecondary, fontSize = 11.sp)
            }

            BarberCard {
                Row(verticalAlignment = Alignment.Top) {
                    Box(Modifier.size(30.dp).background(BladeGold.copy(alpha = 0.16f), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = BladeGold, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("0", color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                        Text(stringResource(R.string.appointments_today), color = BladeTextSecondary, fontSize = 10.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.no_appointments), color = BladeSuccess, fontSize = 9.sp)
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = BladeCardBg),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, BladeBorder, RoundedCornerShape(14.dp))
            ) {
                Column {
                    Text(stringResource(R.string.upcoming_appointments_upper), color = BladeTextSecondary, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp))
                    HorizontalDivider(color = BladeBorder)
                    Text(stringResource(R.string.no_appointments_today), color = BladeTextSecondary, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 25.dp))
                }
            }
        } else {
            Text(stringResource(R.string.confirmed_today), color = BladeTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            if (appointments.isEmpty()) {
                BarberCard {
                    Text(stringResource(R.string.no_appointments_to_serve), color = BladeTextSecondary, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 20.dp))
                }
            }
        }
        appointments.forEach { (time, client, service) ->
            BarberCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(time, color = BladeGold, fontWeight = FontWeight.Bold, modifier = Modifier.width(76.dp))
                    Column(Modifier.weight(1f)) {
                        Text(client, color = BladeTextPrimary, fontWeight = FontWeight.SemiBold)
                        Text(service, color = BladeTextSecondary, fontSize = 12.sp)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = BladeTextSecondary)
                }
            }
        }
    }
}
