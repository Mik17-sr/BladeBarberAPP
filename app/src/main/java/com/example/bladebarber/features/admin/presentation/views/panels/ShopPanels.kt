package com.example.bladebarber.features.admin.presentation.views.panels

import androidx.compose.ui.res.stringResource
import com.example.bladebarber.R
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bladebarber.core.theme.*

@Composable
fun BarberiaPanel() {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(stringResource(R.string.shop_status_title), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(stringResource(R.string.shop_status_manage), color = BladeTextSecondary, fontSize = 12.sp)
        }

        Card(colors = CardDefaults.cardColors(containerColor = BladeCardBg), shape = RoundedCornerShape(16.dp), modifier = Modifier.border(1.dp, BladeBorder, RoundedCornerShape(16.dp))) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.current_status), color = BladeTextSecondary, fontSize = 14.sp)
                    Text(stringResource(R.string.state_active_upper), color = BladeSuccess, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Text(stringResource(R.string.general_hours), color = BladeTextPrimary, fontSize = 13.sp)
                Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = BladeError), modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(10.dp)) {
                    Text(stringResource(R.string.close_barbershop), color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ServiceRegisterPanel(onDone: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(stringResource(R.string.admin_nav_register_service), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(stringResource(R.string.service_register_subtitle), color = BladeTextSecondary, fontSize = 12.sp)
        }

        Card(colors = CardDefaults.cardColors(containerColor = BladeCardBg), shape = RoundedCornerShape(16.dp), modifier = Modifier.border(1.dp, BladeBorder, RoundedCornerShape(16.dp))) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(stringResource(R.string.service_name)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text(stringResource(R.string.service_price)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
                OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text(stringResource(R.string.duration_minutes)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))

                Button(onClick = onDone, colors = ButtonDefaults.buttonColors(containerColor = BladeGold), modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp)) {
                    Text(stringResource(R.string.save_service), color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
fun ServicesListPanel(onAddService: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(stringResource(R.string.admin_nav_view_services), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(stringResource(R.string.services_list_subtitle), color = BladeTextSecondary, fontSize = 12.sp)
            }
            Button(onClick = onAddService, colors = ButtonDefaults.buttonColors(containerColor = BladeGold), shape = RoundedCornerShape(10.dp)) {
                Text(stringResource(R.string.register), color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }

        val services = listOf(
            Triple(stringResource(R.string.haircut_classic), "$25.000", "30 min"),
            Triple(stringResource(R.string.haircut_beard), "$35.000", "45 min"),
            Triple(stringResource(R.string.hot_towel_shave), "$20.000", "25 min"),
            Triple(stringResource(R.string.service_design_fade), "$30.000", "40 min")
        )

        services.forEach { (name, price, duration) ->
            Card(colors = CardDefaults.cardColors(containerColor = BladeCardBg), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().border(1.dp, BladeBorder, RoundedCornerShape(14.dp))) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(name, color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(stringResource(R.string.service_duration_price, duration), color = BladeTextSecondary, fontSize = 12.sp)
                    }
                    Text(price, color = BladeGold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun FilaConfigPanel() {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(stringResource(R.string.virtual_queue), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(stringResource(R.string.virtual_queue_subtitle), color = BladeTextSecondary, fontSize = 12.sp)
        }

        Card(colors = CardDefaults.cardColors(containerColor = BladeCardBg), shape = RoundedCornerShape(16.dp), modifier = Modifier.border(1.dp, BladeBorder, RoundedCornerShape(16.dp))) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.queue_status), color = BladeTextSecondary)
                    Text(stringResource(R.string.queue_active_upper), color = BladeSuccess, fontWeight = FontWeight.Bold)
                }
                Text(stringResource(R.string.queue_interval, 30), color = BladeTextPrimary, fontSize = 13.sp)
                Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = BladeGold), modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(10.dp)) {
                    Text(stringResource(R.string.update_queue), color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
