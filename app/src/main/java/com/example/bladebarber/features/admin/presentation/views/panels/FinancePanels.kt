package com.example.bladebarber.features.admin.presentation.views.panels

import androidx.compose.ui.res.stringResource
import com.example.bladebarber.R
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.*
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
fun PromocionesPanel() {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(stringResource(R.string.promotion_management), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(stringResource(R.string.promotion_management_subtitle), color = BladeTextSecondary, fontSize = 12.sp)
            }
            Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = BladeGold), shape = RoundedCornerShape(10.dp)) {
                Text(stringResource(R.string.new_promotion), color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }

        val promos = listOf(
            Triple(stringResource(R.string.weekly_special), stringResource(R.string.campaign_wednesday), stringResource(R.string.promotion_current_status)),
            Triple(stringResource(R.string.beard_special), stringResource(R.string.beard_afternoon_offer), stringResource(R.string.promotion_current_status)),
            Triple(stringResource(R.string.birthday_bonus), stringResource(R.string.birthday_coupon), stringResource(R.string.promotion_inactive_status))
        )

        promos.forEach { (title, desc, state) ->
            val isVigente = state == stringResource(R.string.promotion_current_status)
            Card(colors = CardDefaults.cardColors(containerColor = BladeCardBg), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().border(1.dp, BladeBorder, RoundedCornerShape(14.dp))) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, color = BladeGold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(desc, color = BladeTextPrimary, fontSize = 13.sp)
                    }
                    Surface(color = (if (isVigente) BladeSuccess else BladeError).copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp)) {
                        Text(state, color = if (isVigente) BladeSuccess else BladeError, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun HistorialBarberosPanel() {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(stringResource(R.string.barber_history), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(stringResource(R.string.barber_history_subtitle), color = BladeTextSecondary, fontSize = 12.sp)
        }
        Card(colors = CardDefaults.cardColors(containerColor = BladeCardBg), shape = RoundedCornerShape(16.dp), modifier = Modifier.border(1.dp, BladeBorder, RoundedCornerShape(16.dp))) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Santiago Barber", color = BladeGold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                ProfileDetailRow(stringResource(R.string.completed_appointments), "45")
                ProfileDetailRow(stringResource(R.string.total_collected), "$1.450.000")
                ProfileDetailRow(stringResource(R.string.average_rating), "4.9 / 5.0 ⭐")
            }
        }
    }
}

@Composable
fun FidelidadConfigPanel() {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(stringResource(R.string.admin_nav_loyalty), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(stringResource(R.string.loyalty_config_subtitle), color = BladeTextSecondary, fontSize = 12.sp)
        }
        Card(colors = CardDefaults.cardColors(containerColor = BladeCardBg), shape = RoundedCornerShape(16.dp), modifier = Modifier.border(1.dp, BladeBorder, RoundedCornerShape(16.dp))) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(value = "10", onValueChange = {}, label = { Text(stringResource(R.string.visits_required)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
                OutlinedTextField(value = stringResource(R.string.free_haircut), onValueChange = {}, label = { Text(stringResource(R.string.benefit_description)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
                Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = BladeGold), modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(10.dp)) {
                    Text(stringResource(R.string.save_configuration), color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun NotificacionesPanel() {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(stringResource(R.string.notifications), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(stringResource(R.string.notification_center), color = BladeTextSecondary, fontSize = 12.sp)
            }
            TextButton(onClick = {}) {
                Text(stringResource(R.string.mark_all_read_short), color = BladeGold, fontSize = 12.sp)
            }
        }
        val notifs = listOf(
            Triple(stringResource(R.string.new_appointment_notice, "Carlos Méndez", "10:00 AM"), Icons.Default.CalendarToday, BladeGold),
            Triple(stringResource(R.string.barber_notice_request, "Santiago Barber"), Icons.Default.Warning, BladeError),
            Triple(stringResource(R.string.loyalty_threshold_notice, "Juan Pérez", 10), Icons.Default.CardGiftcard, BladeSuccess)
        )
        notifs.forEach { (msg, icon, iconColor) ->
            Card(colors = CardDefaults.cardColors(containerColor = BladeCardBg), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().border(1.dp, BladeBorder, RoundedCornerShape(12.dp))) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(msg, color = BladeTextPrimary, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun ComisionesPanel() {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(stringResource(R.string.staff_commissions), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(stringResource(R.string.commission_subtitle), color = BladeTextSecondary, fontSize = 12.sp)
        }

        val commissions = listOf(
            Triple("Santiago Barber", "$1.200.000", "$120.000 (10%)"),
            Triple("Mateo El Pro", "$980.000", "$98.000 (10%)"),
            Triple("Lucas Blade", "$1.100.000", "$110.000 (10%)")
        )

        commissions.forEach { (barber, base, comision) ->
            Card(colors = CardDefaults.cardColors(containerColor = BladeCardBg), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().border(1.dp, BladeBorder, RoundedCornerShape(14.dp))) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(barber, color = BladeGold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.base_amount, base), color = BladeTextSecondary, fontSize = 13.sp)
                        Text(stringResource(R.string.commission_amount, comision), color = BladeSuccess, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ReportesPanel() {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(stringResource(R.string.operational_reports), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(stringResource(R.string.reports_subtitle), color = BladeTextSecondary, fontSize = 12.sp)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(Modifier.weight(1f), stringResource(R.string.period_income), "$2.4M", Icons.Default.AttachMoney, BladeSuccess, stringResource(R.string.this_period))
            StatCard(Modifier.weight(1f), stringResource(R.string.client_total_appointments), "84", Icons.AutoMirrored.Filled.EventNote, BladeGold, stringResource(R.string.completed_plural))
        }

        Card(colors = CardDefaults.cardColors(containerColor = BladeCardBg), shape = RoundedCornerShape(16.dp), modifier = Modifier.border(1.dp, BladeBorder, RoundedCornerShape(16.dp))) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.popular_services), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                ProfileDetailRow("1. ${stringResource(R.string.haircut_beard)}", stringResource(R.string.service_count, 42))
                ProfileDetailRow("2. ${stringResource(R.string.haircut_fade)}", stringResource(R.string.service_count, 28))
                ProfileDetailRow("3. ${stringResource(R.string.hot_towel_shave)}", stringResource(R.string.service_count, 14))
            }
        }
    }
}

@Composable
fun IngresosPanel() {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(stringResource(R.string.income_management), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(stringResource(R.string.income_subtitle), color = BladeTextSecondary, fontSize = 12.sp)
        }
        Card(colors = CardDefaults.cardColors(containerColor = BladeCardBg), shape = RoundedCornerShape(16.dp), modifier = Modifier.border(1.dp, BladeBorder, RoundedCornerShape(16.dp))) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.monthly_total_income), color = BladeTextSecondary, fontSize = 13.sp)
                Text("$2.400.000", color = BladeSuccess, fontWeight = FontWeight.Bold, fontSize = 26.sp)
                Text(stringResource(R.string.average_ticket_transactions, "$28.500", 84), color = BladeTextPrimary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun InventarioEgresosPanel() {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(stringResource(R.string.admin_nav_inventory_expenses), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(stringResource(R.string.inventory_subtitle), color = BladeTextSecondary, fontSize = 12.sp)
        }
        Card(colors = CardDefaults.cardColors(containerColor = BladeCardBg), shape = RoundedCornerShape(16.dp), modifier = Modifier.border(1.dp, BladeBorder, RoundedCornerShape(16.dp))) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.items_in_stock), color = BladeGold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                ProfileDetailRow(stringResource(R.string.inventory_hair_gel), stringResource(R.string.stock_normal, 12))
                ProfileDetailRow(stringResource(R.string.inventory_razor_blades), stringResource(R.string.stock_low, 8))
                ProfileDetailRow(stringResource(R.string.inventory_aftershave), stringResource(R.string.stock_bottles, 5))
                Spacer(modifier = Modifier.height(6.dp))
                Text(stringResource(R.string.monthly_operating_expenses, "$450.000"), color = BladeError, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}
