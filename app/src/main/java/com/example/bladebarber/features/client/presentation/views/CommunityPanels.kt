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
fun MuroPanel(onNavigate: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(stringResource(R.string.community_wall), color = BladeTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.community_posts_subtitle), color = BladeTextSecondary, fontSize = 14.sp)
        }
        
        Button(onClick = { onNavigate("publicar") }, colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)) {
            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.publish), color = Color.White)
        }
        
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = true, onClick = {}, label = { Text(stringResource(R.string.all)) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = VioletPrimary, selectedLabelColor = Color.White))
            FilterChip(selected = false, onClick = {}, label = { Text(stringResource(R.string.administrator)) }, colors = FilterChipDefaults.filterChipColors(labelColor = BladeTextSecondary))
        }
        
        PostCardMock(
            "${stringResource(R.string.administrator_short)} BladeBarber",
            stringResource(R.string.time_hours_ago, 2),
            stringResource(R.string.community_demo_promotions),
            true
        )
        PostCardMock(
            "Carlos Méndez",
            stringResource(R.string.time_days_ago, 1),
            stringResource(R.string.community_demo_review, "Luis Mora"),
            false
        )
        PostCardMock(
            "Pedro Gómez",
            stringResource(R.string.time_days_ago, 3),
            stringResource(R.string.community_demo_week),
            false
        )
    }
}

@Composable
fun PostCardMock(name: String, time: String, content: String, isAdmin: Boolean) {
    Card(
        colors = CardDefaults.cardColors(containerColor = BladeCardBg),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, BladeBorder, RoundedCornerShape(16.dp))
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(BladeDarkBg), contentAlignment = Alignment.Center) {
                    Text(name.take(1), color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(name, color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(time, color = BladeTextSecondary, fontSize = 12.sp)
                }
                if(isAdmin) {
                    Text(stringResource(R.string.administrator_short), color = VioletPrimary, fontSize = 10.sp, modifier = Modifier.border(1.dp, VioletPrimary, RoundedCornerShape(8.dp)).padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(150.dp).background(BladeDarkBg, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Image, contentDescription = null, tint = BladeTextSecondary)
            }
            Spacer(Modifier.height(12.dp))
            Text(content, color = BladeTextPrimary, fontSize = 14.sp)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = BladeTextSecondary, modifier = Modifier.size(20.dp))
                Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = BladeTextSecondary, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicarPanel(onNavigate: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(stringResource(R.string.new_post_upper), color = BladeTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.community_subtitle), color = BladeTextSecondary, fontSize = 14.sp)
        }
        
        SectionCard("") {
            Text(stringResource(R.string.share_prompt_upper), color = BladeTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = "", 
                onValueChange = {},
                placeholder = { Text(stringResource(R.string.share_placeholder)) },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BladeBorder, focusedBorderColor = VioletPrimary)
            )
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.optional_image_upper), color = BladeTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = BladeTextPrimary)) {
                Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.select_image))
            }
            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.publish), color = Color.White)
                }
                OutlinedButton(onClick = { onNavigate("muro") }, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = BladeTextPrimary)) {
                    Text(stringResource(R.string.cancel))
                }
            }
        }
    }
}
