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
fun FilaPanel() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(stringResource(R.string.queue_title), color = BladeTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.queue_subtitle), color = BladeTextSecondary, fontSize = 14.sp)
        }
        
        SectionCard(stringResource(R.string.queue_your_turn)) {
            Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.your_queue_position), color = BladeTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(8.dp))
                Text("#3", color = VioletPrimary, fontSize = 56.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.waiting_time_estimated, 20), color = BladeTextPrimary, fontSize = 14.sp)
                Spacer(Modifier.height(24.dp))
                OutlinedButton(onClick = {}, colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)), modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.leave_queue))
                }
            }
        }
        
        SectionCard(stringResource(R.string.queue_current_upper)) {
            Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.queue_waiting_people, 3), color = BladeTextSecondary, fontSize = 12.sp, modifier = Modifier.background(BladeDarkBg, RoundedCornerShape(12.dp)).padding(horizontal = 8.dp, vertical = 4.dp))
            }
            
            // User 1
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(32.dp).clip(CircleShape).background(BladeDarkBg), contentAlignment = Alignment.Center) { Text("1", color = BladeTextSecondary, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Andrés F.", color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(stringResource(R.string.current_barber_in_chair), color = GreenAccent, fontSize = 12.sp)
                }
            }
            // User 2
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(32.dp).clip(CircleShape).background(BladeDarkBg), contentAlignment = Alignment.Center) { Text("2", color = BladeTextSecondary, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Mateo Gómez", color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(stringResource(R.string.waiting), color = BladeTextSecondary, fontSize = 12.sp)
                }
            }
            // Current User
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp).background(VioletPrimary.copy(alpha=0.1f), RoundedCornerShape(8.dp)).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(32.dp).clip(CircleShape).background(VioletPrimary), contentAlignment = Alignment.Center) { Text("3", color = Color.White, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.you_marker, "Carlos Méndez"), color = VioletPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(stringResource(R.string.waiting), color = VioletPrimary, fontSize = 12.sp)
                }
            }
        }
    }
}
