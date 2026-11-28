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
internal fun BarberTeamView() {
    val barbers = listOf(
        Triple("Pedro G.", stringResource(R.string.haircut_beard_style), "28"),
        Triple("Luis M.", stringResource(R.string.specialty_classic), "15"),
        Triple("Andrés C.", stringResource(R.string.specialty_design), "5"),
        Triple("Camilo R.", stringResource(R.string.specialty_modern), "19")
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeading(stringResource(R.string.barber_team), stringResource(R.string.meet_colleagues))
        var query by remember { mutableStateOf("") }
        BarberInput(query, { query = it }, stringResource(R.string.search_colleague))
        barbers.filter { it.first.contains(query, true) || it.second.contains(query, true) }.forEach { (name, specialty, appointments) ->
            BarberCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(name.first().toString())
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(name, color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                        Text(specialty, color = BladeTextSecondary, fontSize = 12.sp)
                        Text(stringResource(R.string.active), color = BladeSuccess, fontSize = 10.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(appointments, color = BladeGold, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.appointments_label), color = BladeTextSecondary, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}
