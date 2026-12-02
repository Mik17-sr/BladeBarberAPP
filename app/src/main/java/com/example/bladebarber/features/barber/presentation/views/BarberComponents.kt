package com.example.bladebarber.features.barber.presentation.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bladebarber.core.theme.*
import kotlinx.coroutines.launch

@Composable
internal fun ScreenHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = BladeTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        if (subtitle.isNotBlank()) Text(subtitle, color = BladeTextSecondary, fontSize = 12.sp)
    }
}

@Composable
internal fun BarberCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = BladeCardBg),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, BladeBorder, RoundedCornerShape(20.dp))
    ) { Column(Modifier.padding(16.dp), content = content) }
}

@Composable
internal fun BarberInput(value: String, onValueChange: (String) -> Unit, label: String, readOnly: Boolean = false, minLines: Int = 1, isPassword: Boolean = false) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        modifier = Modifier.fillMaxWidth(),
        readOnly = readOnly,
        minLines = minLines,
        singleLine = minLines == 1 && !isPassword,
        visualTransformation = if (isPassword) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BladeGold, unfocusedBorderColor = BladeBorder, focusedLabelColor = BladeGold, unfocusedLabelColor = BladeTextSecondary, cursorColor = BladeGold)
    )
}

@Composable
internal fun GoldButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = BladeGold, contentColor = Color.Black)) {
        Text(text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
internal fun InfoNotice(text: String) {
    Surface(color = Color(0xFF16202A), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF283746), RoundedCornerShape(10.dp))) {
        Text(text, color = Color(0xFF9CCBFA), fontSize = 11.sp, modifier = Modifier.padding(12.dp))
    }
}

@Composable
internal fun Avatar(initial: String, size: Int = 42) {
    Box(Modifier.size(size.dp).background(BladeGold.copy(alpha = 0.14f), CircleShape).border(1.dp, BladeGold, CircleShape), contentAlignment = Alignment.Center) {
        Text(initial, color = BladeGold, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun HistoryMetric(value: String, label: String, modifier: Modifier) {
    Column(modifier) {
        BarberCard {
            Text(value, color = BladeTextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(label, color = BladeTextSecondary, fontSize = 10.sp)
        }
    }
}
