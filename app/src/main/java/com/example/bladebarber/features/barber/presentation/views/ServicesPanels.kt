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
internal fun BarberServiceForm() {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeading(stringResource(R.string.barber_nav_service_new), stringResource(R.string.service_create_subtitle))
        BarberCard {
            BarberInput(name, { name = it; saved = false }, stringResource(R.string.service_name))
            Spacer(Modifier.height(10.dp))
            BarberInput(price, { price = it; saved = false }, stringResource(R.string.service_price))
            Spacer(Modifier.height(10.dp))
            BarberInput(duration, { duration = it; saved = false }, stringResource(R.string.service_duration))
            Spacer(Modifier.height(16.dp))
            GoldButton(stringResource(R.string.save_service), enabled = name.isNotBlank() && price.isNotBlank()) { saved = true }
            if (saved) Text(stringResource(R.string.service_saved_session), color = BladeSuccess, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
internal fun BarberServicesView() {
    val services = listOf(
        Triple(stringResource(R.string.haircut_beard), stringResource(R.string.beard_trim_description), "$35.000"),
        Triple(stringResource(R.string.haircut_cut_classic), stringResource(R.string.haircut_traditional), "$25.000"),
        Triple(stringResource(R.string.hot_towel_shave), stringResource(R.string.hot_towel_shave), "$20.000")
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeading(stringResource(R.string.services_barbershop), stringResource(R.string.services_available_list))
        services.forEach { (name, description, price) ->
            BarberCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(name.first().toString())
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(name, color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(description, color = BladeTextSecondary, fontSize = 10.sp)
                    }
                    Text(price, color = BladeGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
