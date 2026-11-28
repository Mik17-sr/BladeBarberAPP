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
fun BarberosPanel(onNavigate: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(stringResource(R.string.our_barbers_upper), color = BladeTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.our_barbers_subtitle), color = BladeTextSecondary, fontSize = 14.sp)
        }
        
        BarberoCardMock("Juan Rodríguez", stringResource(R.string.barber_role_name), "J", "4.8", 120, onNavigate)
        BarberoCardMock("Luis Mora", stringResource(R.string.specialist_fade), "L", "4.9", 85, onNavigate)
        BarberoCardMock("Pedro Gómez", stringResource(R.string.color_design_specialist), "P", "4.5", 40, onNavigate)
    }
}

@Composable
fun BarberoCardMock(name: String, role: String, initial: String, rating: String, reviews: Int, onNavigate: (String) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = BladeCardBg),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, BladeBorder, RoundedCornerShape(16.dp))
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(BladeDarkBg).border(1.dp, VioletPrimary, CircleShape), contentAlignment = Alignment.Center) {
                    Text(initial, color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(name, color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                    Text(role, color = BladeTextSecondary, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = VioletPrimary, modifier = Modifier.size(12.dp))
                        repeat(4) { Icon(Icons.Default.Star, contentDescription = null, tint = BladeGold, modifier = Modifier.size(12.dp)) }
                        Spacer(Modifier.width(4.dp))
                        Text(rating, color = BladeTextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("(${stringResource(R.string.barber_reviews_count, reviews)})", color = BladeTextSecondary, fontSize = 10.sp)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onNavigate("agenda") }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)) {
                    Text(stringResource(R.string.book), color = Color.White)
                }
                OutlinedButton(onClick = {}, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = BladeTextPrimary)) {
                    Text(stringResource(R.string.reviews))
                }
            }
        }
    }
}
