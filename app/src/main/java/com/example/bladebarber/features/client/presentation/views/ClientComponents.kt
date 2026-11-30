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
fun ClientDashboardSummaryCard(
    appointments: Int,
    services: Int,
    queueActive: Boolean,
    serviceNames: List<String> = emptyList(),
    barberNames: List<String> = emptyList(),
    appointmentRows: List<String> = emptyList()
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(
                R.string.dashboard_summary,
                appointments,
                services,
                stringResource(if (queueActive) R.string.queue_active else R.string.queue_inactive)
            ),
            color = BladeTextSecondary,
            fontSize = 12.sp
        )
        if (serviceNames.isNotEmpty()) SectionCard("Servicios disponibles") {
            serviceNames.forEach { Text(it, color = BladeTextPrimary, modifier = Modifier.padding(vertical = 4.dp)) }
        }
        if (barberNames.isNotEmpty()) SectionCard("Barberos") {
            Text(barberNames.joinToString(" · "), color = BladeTextPrimary)
        }
        if (appointmentRows.isNotEmpty()) SectionCard("Mis citas") {
            appointmentRows.forEach { Text(it, color = BladeTextPrimary, modifier = Modifier.padding(vertical = 4.dp)) }
        }
    }
}

@Composable
fun DashboardErrorBanner(message: String) {
    val localizedMessage = when (message) {
        "No fue posible conectar con el servidor." -> stringResource(R.string.error_network)
        "Ocurrió un error inesperado." -> stringResource(R.string.error_unexpected)
        else -> message
    }
    Text(
        text = localizedMessage,
        color = BladeError,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        fontSize = 12.sp
    )
}

@Composable
fun StatCard(modifier: Modifier = Modifier, icon: ImageVector, value: String, label: String) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = BladeCardBg),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = BladeGold, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, color = BladeTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(label, color = BladeTextSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = BladeCardBg),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, BladeBorder, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 12.dp))
            content()
        }
    }
}

@Composable
fun ListItemMock(title: String, subtitle: String, trailing: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = BladeTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = BladeTextSecondary, fontSize = 12.sp)
        }
        Text(trailing, color = BladeGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
