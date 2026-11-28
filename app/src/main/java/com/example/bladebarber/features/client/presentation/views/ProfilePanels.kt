package com.example.bladebarber.features.client.presentation.views

import androidx.compose.ui.res.stringResource
import com.example.bladebarber.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bladebarber.core.theme.*
import kotlinx.coroutines.launch

@Composable
fun WelcomePanel(clientName: String, onNavigate: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Banner
        Column {
            Text(stringResource(R.string.client_welcome_title), color = BladeGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.client_hello, clientName), color = BladeTextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp)
            Text(stringResource(R.string.client_welcome_back), color = BladeTextSecondary, fontSize = 14.sp)
        }

        // Stats Grid
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard(modifier = Modifier.weight(1f), icon = Icons.Default.DateRange, value = "2", label = stringResource(R.string.client_upcoming_appointments))
            StatCard(modifier = Modifier.weight(1f), icon = Icons.Default.Check, value = "14", label = stringResource(R.string.client_total_appointments))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard(modifier = Modifier.weight(1f), icon = Icons.Default.Person, value = "#3", label = stringResource(R.string.client_queue_today))
            StatCard(modifier = Modifier.weight(1f), icon = Icons.Default.Home, value = "AB", label = stringResource(R.string.shop_open))
        }

        // Próxima Cita
        SectionCard(title = stringResource(R.string.client_next_appointment)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.background(BladeDarkBg, RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("07", color = VioletPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.month_may_upper), color = BladeTextSecondary, fontSize = 10.sp)
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.haircut_beard), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(stringResource(R.string.appointment_time_barber, "10:00 AM", "Luis Mora"), color = BladeTextSecondary, fontSize = 12.sp)
                }
                Text(stringResource(R.string.upcoming_short), color = VioletPrimary, fontSize = 10.sp, modifier = Modifier.background(VioletPrimary.copy(alpha=0.1f), RoundedCornerShape(8.dp)).padding(horizontal=8.dp, vertical=4.dp))
            }
            
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.background(BladeDarkBg, RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("15", color = VioletPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.month_may_upper), color = BladeTextSecondary, fontSize = 10.sp)
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.haircut_classic), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(stringResource(R.string.appointment_time_barber, "2:30 PM", "Pedro Gómez"), color = BladeTextSecondary, fontSize = 12.sp)
                }
                Text(stringResource(R.string.pending), color = Color(0xFFF59E0B), fontSize = 10.sp, modifier = Modifier.background(Color(0xFFF59E0B).copy(alpha=0.1f), RoundedCornerShape(8.dp)).padding(horizontal=8.dp, vertical=4.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { onNavigate("agenda") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
            ) {
                Text(stringResource(R.string.client_book_appointment), color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        // Estado y Fila
        SectionCard(title = stringResource(R.string.client_queue_status)) {
            Row(
                modifier = Modifier.fillMaxWidth().background(GreenAccent.copy(alpha=0.1f), RoundedCornerShape(8.dp)).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(GreenAccent))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(stringResource(R.string.barbershop_open_status), color = GreenAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(stringResource(R.string.dashboard_opening_hours), color = GreenAccent.copy(alpha=0.8f), fontSize = 12.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BladeDarkBg, RoundedCornerShape(10.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.client_queue_position), color = BladeTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("#3", color = VioletPrimary, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.wait_minutes_approx, 20), color = BladeTextSecondary, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = { onNavigate("fila") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = BladeTextPrimary)
            ) {
                Icon(Icons.AutoMirrored.Filled.List, null, modifier=Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.view_full_queue))
            }
        }

        // Últimas del Muro
        SectionCard(title = stringResource(R.string.latest_posts)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(32.dp).clip(CircleShape).background(BladeDarkBg), contentAlignment = Alignment.Center) { Text("A", color = BladeTextPrimary) }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("${stringResource(R.string.administrator_short)} BladeBarber", color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(stringResource(R.string.demo_availability_notice), color = BladeTextSecondary, fontSize = 12.sp)
                    }
                }
                Text(stringResource(R.string.time_hours_ago, 2), color = VioletPrimary, fontSize = 10.sp, modifier = Modifier.background(VioletPrimary.copy(alpha=0.1f), RoundedCornerShape(8.dp)).padding(horizontal=8.dp, vertical=4.dp))
            }
        }
    }
}

@Composable
fun ProfileViewPanel(clientName: String, onNavigate: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Hero Card
        Card(
            colors = CardDefaults.cardColors(containerColor = BladeCardBg),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().border(1.dp, BladeBorder, RoundedCornerShape(16.dp))
        ) {
            Column(Modifier.padding(24.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier.size(80.dp).clip(CircleShape).background(BladeDarkBg).border(2.dp, VioletPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(clientName.take(1).uppercase(), color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(16.dp))
                Text(clientName, color = BladeTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("carlos@barberos.com", color = BladeTextSecondary, fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.client), color = BladeTextPrimary, fontSize = 10.sp, modifier = Modifier.background(BladeDarkBg, RoundedCornerShape(12.dp)).border(1.dp, VioletPrimary, RoundedCornerShape(12.dp)).padding(horizontal = 8.dp, vertical = 4.dp))
                    Text(stringResource(R.string.profile_frequent_short), color = BladeTextPrimary, fontSize = 10.sp, modifier = Modifier.background(BladeDarkBg, RoundedCornerShape(12.dp)).border(1.dp, VioletPrimary, RoundedCornerShape(12.dp)).padding(horizontal = 8.dp, vertical = 4.dp))
                    Text(stringResource(R.string.active), color = BladeTextPrimary, fontSize = 10.sp, modifier = Modifier.background(BladeDarkBg, RoundedCornerShape(12.dp)).border(1.dp, VioletPrimary, RoundedCornerShape(12.dp)).padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }
        }

        SectionCard(stringResource(R.string.section_information)) {
            ListItemMock("Nombre", clientName, "")
            ListItemMock("Correo", "carlos@barberos.com", "")
            ListItemMock(stringResource(R.string.auth_phone), "+57 300 123 4567", "")
            ListItemMock(stringResource(R.string.member_since), "26 Aug 2024", "")
        }
        
        SectionCard(stringResource(R.string.section_actions)) {
            Button(onClick = { onNavigate("profile-edit") }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.nav_edit_profile), color = Color.White)
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = { onNavigate("change-pass") }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = BladeTextPrimary)) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = BladeTextPrimary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.admin_nav_change_password))
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = { onNavigate("mis-citas") }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = BladeTextPrimary)) {
                Icon(Icons.AutoMirrored.Filled.List, contentDescription = null, tint = BladeTextPrimary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.nav_my_appointments))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditPanel(clientName: String, onNavigate: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = BladeCardBg),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().border(1.dp, BladeBorder, RoundedCornerShape(16.dp))
        ) {
            Row(Modifier.padding(24.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(64.dp).clip(CircleShape).background(BladeDarkBg).border(2.dp, VioletPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(clientName.take(1).uppercase(), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(stringResource(R.string.nav_edit_profile).uppercase(), color = BladeTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.edit_profile_hint), color = BladeTextSecondary, fontSize = 12.sp)
                }
            }
        }

        SectionCard(stringResource(R.string.personal_data)) {
            Text(stringResource(R.string.full_name_upper), color = BladeTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(value = clientName, onValueChange = {}, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BladeBorder, focusedBorderColor = VioletPrimary))
            
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.email_upper), color = BladeTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(value = "carlos@barberos.com", onValueChange = {}, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BladeBorder, focusedBorderColor = VioletPrimary))
            
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.username_upper), color = BladeTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(value = "carlosm", onValueChange = {}, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BladeBorder, focusedBorderColor = VioletPrimary))
            
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.phone_upper), color = BladeTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(value = "+57 300 123 4567", onValueChange = {}, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BladeBorder, focusedBorderColor = VioletPrimary))
            
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.profile_photo), color = BladeTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = BladeTextPrimary)) {
                Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.select_image))
            }

            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onNavigate("profile-view") }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)) {
                    Text(stringResource(R.string.save_changes), color = Color.White)
                }
                OutlinedButton(onClick = { onNavigate("profile-view") }, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = BladeTextPrimary)) {
                    Text(stringResource(R.string.cancel))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePassPanel() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionCard(stringResource(R.string.change_password).uppercase()) {
            Text(stringResource(R.string.current_password_upper), color = BladeTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = "********", onValueChange = {}, modifier = Modifier.fillMaxWidth(), 
                leadingIcon = { Icon(Icons.Default.Lock, null, tint=BladeTextSecondary, modifier=Modifier.size(16.dp)) },
                trailingIcon = { Icon(Icons.Default.Visibility, null, tint=BladeTextSecondary, modifier=Modifier.size(16.dp)) },
                colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BladeBorder, focusedBorderColor = VioletPrimary)
            )
            
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.new_password_upper), color = BladeTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = "********", onValueChange = {}, modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Lock, null, tint=BladeTextSecondary, modifier=Modifier.size(16.dp)) },
                trailingIcon = { Icon(Icons.Default.Visibility, null, tint=BladeTextSecondary, modifier=Modifier.size(16.dp)) },
                colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BladeBorder, focusedBorderColor = VioletPrimary)
            )
            
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.confirm_password_upper), color = BladeTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = "********", onValueChange = {}, modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Lock, null, tint=BladeTextSecondary, modifier=Modifier.size(16.dp)) },
                colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BladeBorder, focusedBorderColor = VioletPrimary)
            )
            
            Spacer(Modifier.height(24.dp))
            Button(onClick = { }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)) {
                Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.update_password), color = Color.White)
            }
        }
    }
}

val VioletPrimary = Color(0xFF8B5CF6)
val GreenAccent = Color(0xFF10B981)
