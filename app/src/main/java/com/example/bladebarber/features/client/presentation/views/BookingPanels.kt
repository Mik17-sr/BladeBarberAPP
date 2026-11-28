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
fun AgendaPanel(onNavigate: (String) -> Unit) {
    var currentStep by remember { mutableStateOf(1) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(stringResource(R.string.booking_title), color = BladeTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.booking_subtitle), color = BladeTextSecondary, fontSize = 14.sp)
        }
        
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            StepItem("1", stringResource(R.string.service_label), currentStep >= 1)
            HorizontalDivider(Modifier.weight(1f).padding(horizontal = 8.dp), color = if(currentStep > 1) VioletPrimary else BladeBorder)
            StepItem("2", stringResource(R.string.barber), currentStep >= 2)
            HorizontalDivider(Modifier.weight(1f).padding(horizontal = 8.dp), color = if(currentStep > 2) VioletPrimary else BladeBorder)
            StepItem("3", stringResource(R.string.booking_date_time), currentStep >= 3)
            HorizontalDivider(Modifier.weight(1f).padding(horizontal = 8.dp), color = if(currentStep > 3) VioletPrimary else BladeBorder)
            StepItem("4", stringResource(R.string.booking_step_confirm), currentStep >= 4)
        }
        
        when(currentStep) {
            1 -> {
                SectionCard(stringResource(R.string.booking_choose_service)) {
                    Text(stringResource(R.string.booking_multiple_services), color = BladeTextSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(16.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BladeDarkBg),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, VioletPrimary, RoundedCornerShape(12.dp))
                    ) {
                        Row(Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(R.string.cut_barba_service), color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                                Text("$25.000", color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text(stringResource(R.string.available_service, 40), color = BladeTextSecondary, fontSize = 12.sp)
                            }
                            RadioButton(selected = true, onClick = {}, colors = RadioButtonDefaults.colors(selectedColor = VioletPrimary))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BladeDarkBg),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, BladeBorder, RoundedCornerShape(12.dp))
                    ) {
                        Row(Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(R.string.haircut_classic), color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                                Text("$15.000", color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text(stringResource(R.string.available_service, 30), color = BladeTextSecondary, fontSize = 12.sp)
                            }
                            RadioButton(selected = false, onClick = {}, colors = RadioButtonDefaults.colors(selectedColor = VioletPrimary))
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = { currentStep = 2 }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)) {
                        Text(stringResource(R.string.booking_next_barber), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
            2 -> {
                SectionCard(stringResource(R.string.booking_choose_barber)) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BladeDarkBg),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, VioletPrimary, RoundedCornerShape(12.dp))
                    ) {
                        Row(Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(BladeCardBg).border(1.dp, VioletPrimary, CircleShape), contentAlignment = Alignment.Center) {
                                Text("L", color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Luis Mora", color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                                Text(stringResource(R.string.specialist_fade), color = BladeTextSecondary, fontSize = 12.sp)
                            }
                            RadioButton(selected = true, onClick = {}, colors = RadioButtonDefaults.colors(selectedColor = VioletPrimary))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BladeDarkBg),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, BladeBorder, RoundedCornerShape(12.dp))
                    ) {
                        Row(Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(BladeCardBg).border(1.dp, BladeBorder, CircleShape), contentAlignment = Alignment.Center) {
                                Text("P", color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Pedro Gómez", color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                                Text(stringResource(R.string.classic_barber), color = BladeTextSecondary, fontSize = 12.sp)
                            }
                            RadioButton(selected = false, onClick = {}, colors = RadioButtonDefaults.colors(selectedColor = VioletPrimary))
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { currentStep = 1 }, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = BladeTextPrimary)) {
                            Text(stringResource(R.string.back))
                        }
                        Button(onClick = { currentStep = 3 }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)) {
                            Text(stringResource(R.string.next), color = Color.White)
                        }
                    }
                }
            }
            3 -> {
                SectionCard(stringResource(R.string.booking_choose_date)) {
                    Text(stringResource(R.string.month_may_year, 2024), color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (i in 17..21) {
                            val isSelected = i == 18
                            Column(
                                modifier = Modifier
                                    .background(if (isSelected) VioletPrimary else BladeDarkBg, RoundedCornerShape(8.dp))
                                    .border(1.dp, if (isSelected) VioletPrimary else BladeBorder, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    listOf(
                                        stringResource(R.string.weekday_friday_short),
                                        stringResource(R.string.weekday_saturday_short),
                                        stringResource(R.string.weekday_sunday_short),
                                        stringResource(R.string.weekday_monday_short),
                                        stringResource(R.string.weekday_tuesday_short)
                                    )[i - 17],
                                    color = if (isSelected) Color.White else BladeTextSecondary,
                                    fontSize = 10.sp
                                )
                                Text(i.toString(), color = if(isSelected) Color.White else BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(stringResource(R.string.available_times), color = BladeTextSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = false, onClick = {}, label = { Text("3:00 PM") })
                        FilterChip(selected = true, onClick = {}, label = { Text("4:00 PM") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = VioletPrimary, selectedLabelColor = Color.White))
                        FilterChip(selected = false, onClick = {}, label = { Text("5:30 PM") })
                    }
                    Spacer(Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { currentStep = 2 }, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = BladeTextPrimary)) {
                            Text(stringResource(R.string.back))
                        }
                        Button(onClick = { currentStep = 4 }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)) {
                            Text(stringResource(R.string.next), color = Color.White)
                        }
                    }
                }
            }
            4 -> {
                SectionCard(stringResource(R.string.booking_confirmation)) {
                    Column(Modifier.background(BladeDarkBg, RoundedCornerShape(12.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(stringResource(R.string.service_label), color = BladeTextSecondary, fontSize = 12.sp)
                            Text(stringResource(R.string.haircut_beard), color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(stringResource(R.string.barber), color = BladeTextSecondary, fontSize = 12.sp)
                            Text("Luis Mora", color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(stringResource(R.string.booking_date_time), color = BladeTextSecondary, fontSize = 12.sp)
                            Text(
                                stringResource(
                                    R.string.booking_date_confirmation,
                                    stringResource(R.string.weekday_saturday_short),
                                    18,
                                    stringResource(R.string.month_may_upper),
                                    "4:00 PM"
                                ),
                                color = BladeTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        HorizontalDivider(color = BladeBorder)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(stringResource(R.string.estimated_total), color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                            Text("$25.000", color = VioletPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { currentStep = 3 }, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = BladeTextPrimary)) {
                            Text(stringResource(R.string.back))
                        }
                        Button(onClick = { onNavigate("mis-citas") }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = GreenAccent)) {
                            Text(stringResource(R.string.confirm_appointment), color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StepItem(number: String, label: String, active: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(if(active) VioletPrimary else BladeDarkBg).border(1.dp, if(active) VioletPrimary else BladeBorder, CircleShape), contentAlignment = Alignment.Center) {
            Text(number, color = if(active) Color.White else BladeTextSecondary, fontWeight = FontWeight.Bold)
        }
        Text(label, color = if(active) VioletPrimary else BladeTextSecondary, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
fun MisCitasPanel(onNavigate: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.my_appointments_upper), color = BladeTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.appointment_history), color = BladeTextSecondary, fontSize = 14.sp)
            }
            Button(onClick = { onNavigate("agenda") }, colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)) {
                Text(stringResource(R.string.new_short), color = Color.White)
            }
        }
        
        SectionCard(stringResource(R.string.upcoming_upper)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.background(BladeDarkBg, RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("18", color = VioletPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.month_may_upper), color = BladeTextSecondary, fontSize = 10.sp)
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.haircut_fade_beard), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(stringResource(R.string.appointment_time_barber, "4:00 PM", "Juan Rodríguez"), color = BladeTextSecondary, fontSize = 12.sp)
                }
                Text(stringResource(R.string.pending), color = Color(0xFFF59E0B), fontSize = 10.sp, modifier = Modifier.background(Color(0xFFF59E0B).copy(alpha=0.1f), RoundedCornerShape(8.dp)).padding(horizontal=8.dp, vertical=4.dp))
            }
        }

        SectionCard(stringResource(R.string.history_upper)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.background(BladeDarkBg, RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("02", color = BladeTextSecondary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.month_may_upper), color = BladeTextSecondary, fontSize = 10.sp)
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.haircut_classic), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(stringResource(R.string.appointment_time_barber, "11:30 AM", "Luis Mora"), color = BladeTextSecondary, fontSize = 12.sp)
                }
                Text(stringResource(R.string.completed), color = GreenAccent, fontSize = 10.sp, modifier = Modifier.background(GreenAccent.copy(alpha=0.1f), RoundedCornerShape(8.dp)).padding(horizontal=8.dp, vertical=4.dp))
            }
        }
    }
}
