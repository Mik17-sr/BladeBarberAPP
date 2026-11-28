package com.example.bladebarber.features.admin.presentation.views.panels

import androidx.compose.ui.res.stringResource
import com.example.bladebarber.R
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
fun AgendaPanel() {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(stringResource(R.string.weekly_schedule), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(stringResource(R.string.week_range), color = BladeTextSecondary, fontSize = 12.sp)
            }
            Surface(color = BladeGold.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)) {
                Text(stringResource(R.string.filter_date), color = BladeGold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }

        // Days summary header
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                R.string.weekday_monday_short to 1,
                R.string.weekday_tuesday_short to 2,
                R.string.weekday_wednesday_short to 3,
                R.string.weekday_thursday_short to 4,
                R.string.weekday_friday_short to 5,
                R.string.weekday_saturday_short to 6,
                R.string.weekday_sunday_short to 7
            ).forEachIndexed { index, (dayResId, date) ->
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = if (index == 0) BladeGold else BladeCardBg),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(dayResId), color = if (index == 0) Color.Black else BladeTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(date.toString(), color = if (index == 0) Color.Black else BladeTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(stringResource(R.string.appointments_of_day), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)

        val confirmedStatus = stringResource(R.string.appointment_status_confirmed)
        val pendingStatus = stringResource(R.string.pending)
        val cancelledStatus = stringResource(R.string.appointment_status_cancelled)
        val appointments = listOf(
            Triple("10:00 AM", stringResource(R.string.appointment_detail, "Carlos Méndez", stringResource(R.string.haircut_beard)), confirmedStatus),
            Triple("11:30 AM", stringResource(R.string.appointment_detail, "Andrés Gómez", stringResource(R.string.haircut_fade)), pendingStatus),
            Triple("01:00 PM", stringResource(R.string.appointment_detail, "Felipe Restrepo", stringResource(R.string.hot_towel_shave)), confirmedStatus),
            Triple("03:30 PM", stringResource(R.string.appointment_detail, "David Ospina", stringResource(R.string.service_design_fade)), cancelledStatus)
        )

        appointments.forEach { (time, detail, status) ->
            val statusColor = when (status) {
                confirmedStatus -> BladeSuccess
                pendingStatus -> BladeGold
                else -> BladeError
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = BladeCardBg),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, BladeBorder, RoundedCornerShape(14.dp))
            ) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(time, color = BladeGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(detail, color = BladeTextPrimary, fontSize = 13.sp)
                    }
                    Surface(color = statusColor.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp)) {
                        Text(status, color = statusColor, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SchedulePanel() {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(stringResource(R.string.admin_nav_assign_schedule), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(stringResource(R.string.schedule_define), color = BladeTextSecondary, fontSize = 12.sp)
        }

        Card(colors = CardDefaults.cardColors(containerColor = BladeCardBg), shape = RoundedCornerShape(16.dp), modifier = Modifier.border(1.dp, BladeBorder, RoundedCornerShape(16.dp))) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(stringResource(R.string.select_barber), color = BladeGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                OutlinedTextField(value = "Santiago Barber", onValueChange = {}, label = { Text(stringResource(R.string.barber)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), readOnly = true)

                listOf(
                    R.string.day_monday,
                    R.string.day_tuesday,
                    R.string.day_wednesday,
                    R.string.day_thursday,
                    R.string.day_friday,
                    R.string.day_saturday
                ).forEach { dayResId ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(dayResId), color = BladeTextPrimary, fontSize = 13.sp, modifier = Modifier.width(90.dp))
                        Text("08:00 AM — 06:00 PM", color = BladeTextSecondary, fontSize = 12.sp)
                        Surface(color = BladeSuccess.copy(alpha = 0.15f), shape = RoundedCornerShape(4.dp)) {
                            Text(stringResource(R.string.active), color = BladeSuccess, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }

                Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = BladeGold), modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(10.dp)) {
                    Text(stringResource(R.string.save_schedule), color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
