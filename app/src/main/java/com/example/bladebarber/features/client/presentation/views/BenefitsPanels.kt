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
fun PromocionesPanel() {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column {
                Text(stringResource(R.string.promotions_upper), color = BladeTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.active_offers_subtitle), color = BladeTextSecondary, fontSize = 14.sp)
            }
            Text(stringResource(R.string.updated_at, "12:07 a. m."), color = BladeTextSecondary, fontSize = 10.sp)
        }
        
        SectionCard(stringResource(R.string.current_offers_upper)) {
            PromoCardMock(stringResource(R.string.discount_haircut_beard), stringResource(R.string.coupon_valid_until), "20%")
            Spacer(Modifier.height(12.dp))
            PromoCardMock(stringResource(R.string.student_day), stringResource(R.string.student_discount), "PROMO")
        }
    }
}

@Composable
fun PromoCardMock(title: String, desc: String, tag: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = BladeDarkBg),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, VioletPrimary, RoundedCornerShape(12.dp))
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).background(VioletPrimary.copy(alpha=0.2f)), contentAlignment = Alignment.Center) {
                Text(tag, color = VioletPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(desc, color = BladeTextSecondary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun FidelidadPanel() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(stringResource(R.string.loyalty_card_upper), color = BladeTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.loyalty_subtitle), color = BladeTextSecondary, fontSize = 14.sp)
        }
        
        Card(
            colors = CardDefaults.cardColors(containerColor = BladeDarkBg),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().border(1.dp, VioletPrimary, RoundedCornerShape(16.dp))
        ) {
            Column(Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ContentCut, contentDescription = null, tint = BladeTextSecondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("BLADEBARBER", color = BladeTextSecondary, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, fontSize = 12.sp)
                }
                Spacer(Modifier.height(24.dp))
                Text("7", color = VioletPrimary, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.visits_to_benefit, 7, 10), color = BladeTextSecondary, fontSize = 14.sp)
                Spacer(Modifier.height(24.dp))
                
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    for(i in 1..8) {
                        val isActive = i <= 7
                        Box(Modifier.size(24.dp).clip(CircleShape).background(if(isActive) VioletPrimary else BladeCardBg), contentAlignment = Alignment.Center) {
                            Text(i.toString(), color = if(isActive) Color.White else BladeTextSecondary, fontSize = 10.sp)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start, verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(24.dp).clip(CircleShape).background(BladeCardBg), contentAlignment = Alignment.Center) {
                        Text("9", color = BladeTextSecondary, fontSize = 10.sp)
                    }
                    Spacer(Modifier.width(18.dp))
                    Box(Modifier.size(24.dp).clip(CircleShape).background(BladeCardBg), contentAlignment = Alignment.Center) {
                        Text("10", color = BladeTextSecondary, fontSize = 10.sp)
                    }
                }
                
                Spacer(Modifier.height(24.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.free_haircut), color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.frequent_customer_upper), color = VioletPrimary, fontSize = 10.sp, modifier = Modifier.border(1.dp, VioletPrimary, RoundedCornerShape(12.dp)).padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }
        }
        
        SectionCard(stringResource(R.string.benefit_history_upper)) {
            ListItemMock(stringResource(R.string.free_haircut_redeemed), stringResource(R.string.benefit_completed_visits, 10), "15/02/2024")
            ListItemMock(stringResource(R.string.beard_discount), stringResource(R.string.father_day_coupon), "19/06/2023")
        }
    }
}

@Composable
fun NotificacionesPanel() {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(stringResource(R.string.notifications).uppercase(), color = BladeTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.notification_alerts_subtitle), color = BladeTextSecondary, fontSize = 14.sp)
        }
        
        TextButton(onClick = {}) {
            Icon(Icons.Default.Check, contentDescription = null, tint = VioletPrimary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.notifications_mark_read), color = VioletPrimary)
        }
        
        SectionCard(stringResource(R.string.today_upper)) {
            ListItemMock(
                stringResource(R.string.appointment_confirmed),
                stringResource(R.string.demo_appointment_confirmed, "4:00 PM", "Luis"),
                stringResource(R.string.time_hours_ago, 2)
            )
            ListItemMock(
                stringResource(R.string.new_promo),
                stringResource(R.string.promotion_details),
                stringResource(R.string.time_hours_ago, 5)
            )
        }
        
        SectionCard(stringResource(R.string.previous_upper)) {
            ListItemMock(stringResource(R.string.earned_point), stringResource(R.string.free_haircut_progress), stringResource(R.string.time_one_week_ago))
            ListItemMock(stringResource(R.string.welcome_to_app), stringResource(R.string.complete_profile_notice), stringResource(R.string.time_one_month_ago))
        }
    }
}
