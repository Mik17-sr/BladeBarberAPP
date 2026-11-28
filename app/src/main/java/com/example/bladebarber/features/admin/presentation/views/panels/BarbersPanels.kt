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
fun BarbersListPanel(onAddBarber: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(stringResource(R.string.admin_nav_barber_list), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(stringResource(R.string.manage_barbers), color = BladeTextSecondary, fontSize = 12.sp)
            }
            Button(onClick = onAddBarber, colors = ButtonDefaults.buttonColors(containerColor = BladeGold), shape = RoundedCornerShape(10.dp)) {
                Text(stringResource(R.string.register), color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }

        val barbers = listOf(
            Triple("Santiago Barber", stringResource(R.string.specialty_fade_classic), "+57 300 111 2233"),
            Triple("Mateo El Pro", stringResource(R.string.specialty_beard_design), "+57 310 222 3344"),
            Triple("Lucas Blade", stringResource(R.string.specialty_urban_color), "+57 320 333 4455"),
            Triple("Pedro Gómez", stringResource(R.string.traditional_cuts), "+57 315 444 5566")
        )

        barbers.forEach { (name, spec, phone) ->
            Card(colors = CardDefaults.cardColors(containerColor = BladeCardBg), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().border(1.dp, BladeBorder, RoundedCornerShape(14.dp))) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(name, color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(spec, color = BladeGold, fontSize = 12.sp)
                        Text(stringResource(R.string.phone_prefix, phone), color = BladeTextSecondary, fontSize = 11.sp)
                    }
                    Surface(color = BladeSuccess.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp)) {
                        Text(stringResource(R.string.active), color = BladeSuccess, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun NovedadesAdminPanel() {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(stringResource(R.string.manage_notices), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(stringResource(R.string.review_notices_subtitle), color = BladeTextSecondary, fontSize = 12.sp)
        }

        Card(colors = CardDefaults.cardColors(containerColor = BladeCardBg), shape = RoundedCornerShape(16.dp), modifier = Modifier.border(1.dp, BladeBorder, RoundedCornerShape(16.dp))) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Santiago Barber", color = BladeGold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Surface(color = BladeGold.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp)) {
                        Text(stringResource(R.string.pending), color = BladeGold, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                }
                Text(stringResource(R.string.notice_reason_detail), color = BladeTextPrimary, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = BladeSuccess), shape = RoundedCornerShape(8.dp)) {
                        Text(stringResource(R.string.approve), color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = BladeError), shape = RoundedCornerShape(8.dp)) {
                        Text(stringResource(R.string.reject), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun BarberRegisterPanel(onDone: () -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var usuario by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(stringResource(R.string.admin_nav_register_barber), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(stringResource(R.string.register_barber_subtitle), color = BladeTextSecondary, fontSize = 12.sp)
        }

        Card(colors = CardDefaults.cardColors(containerColor = BladeCardBg), shape = RoundedCornerShape(16.dp), modifier = Modifier.border(1.dp, BladeBorder, RoundedCornerShape(16.dp))) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text(stringResource(R.string.auth_full_name)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text(stringResource(R.string.auth_email)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
                OutlinedTextField(value = usuario, onValueChange = { usuario = it }, label = { Text(stringResource(R.string.auth_username)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
                OutlinedTextField(value = telefono, onValueChange = { telefono = it }, label = { Text(stringResource(R.string.auth_phone)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text(stringResource(R.string.auth_password)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))

                Button(onClick = onDone, colors = ButtonDefaults.buttonColors(containerColor = BladeGold), modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp)) {
                    Text(stringResource(R.string.admin_nav_register_barber), color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}
