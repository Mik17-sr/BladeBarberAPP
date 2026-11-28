package com.example.bladebarber.features.admin.presentation.views.panels

import androidx.compose.ui.res.stringResource
import com.example.bladebarber.R
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bladebarber.features.admin.presentation.views.AdminSection
import com.example.bladebarber.core.theme.*

@Composable
fun WelcomePanel(onNavigate: (AdminSection) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = BladeCardBg),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BladeBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(stringResource(R.string.admin_panel), color = BladeGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(stringResource(R.string.welcome_admin), color = BladeTextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(stringResource(R.string.admin_welcome_subtitle), color = BladeTextSecondary, fontSize = 13.sp)
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Modifier.weight(1f), stringResource(R.string.active_barbers), "4", Icons.Default.Group, BladeGold, "↑ 1 ${stringResource(R.string.this_month)}")
                StatCard(Modifier.weight(1f), stringResource(R.string.appointments_today), "12", Icons.Default.CalendarToday, BladeSuccess, "↑ 3 ${stringResource(R.string.vs_yesterday)}")
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Modifier.weight(1f), stringResource(R.string.total_clients), "87", Icons.Default.Person, Color(0xFF60A5FA), "↑ 5 ${stringResource(R.string.this_week)}")
                StatCard(Modifier.weight(1f), stringResource(R.string.monthly_income), "$2.4M", Icons.Default.AttachMoney, Color(0xFFA78BFA), stringResource(R.string.current_month))
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = BladeCardBg),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BladeBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.quick_access), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onNavigate(AdminSection.Agenda) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = BladeGold),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(stringResource(R.string.admin_nav_view_schedule), color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onNavigate(AdminSection.BarbersList) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = BladeCardBg),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BladeBorder)
                        ) {
                            Text(stringResource(R.string.admin_category_barbers), color = BladeTextPrimary, fontSize = 12.sp)
                        }
                        Button(
                            onClick = { onNavigate(AdminSection.Promociones) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = BladeCardBg),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BladeBorder)
                        ) {
                            Text(stringResource(R.string.promo_short), color = BladeTextPrimary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(modifier: Modifier = Modifier, title: String, value: String, icon: ImageVector, color: Color, subtitle: String) {
    Card(
        modifier = modifier.border(1.dp, BladeBorder, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = BladeCardBg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = BladeTextSecondary, fontSize = 12.sp)
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(color.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.sp.value.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, color = BladeTextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, color = BladeSuccess, fontSize = 11.sp)
        }
    }
}
