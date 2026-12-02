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
import com.example.bladebarber.features.shared.presentation.views.localizedWorkflowMessage
import com.example.bladebarber.features.shared.presentation.views.DashboardMetricCard
import kotlinx.coroutines.launch
import com.example.bladebarber.features.shared.presentation.views.*

@Composable
fun ClientDashboardSummaryCard(
    appointments: Int,
    services: Int,
    queueActive: Boolean,
    serviceNames: List<String> = emptyList(),
    barberNames: List<String> = emptyList(),
    appointmentRows: List<String> = emptyList()
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BladeSectionTitle(stringResource(R.string.dashboard_overview))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DashboardMetricCard(
                label = stringResource(R.string.nav_my_appointments),
                value = appointments.toString(),
                icon = Icons.Default.CalendarMonth,
                modifier = Modifier.weight(1f)
            )
            DashboardMetricCard(
                label = stringResource(R.string.admin_category_services),
                value = services.toString(),
                icon = Icons.Default.ContentCut,
                accent = BladeInfo,
                modifier = Modifier.weight(1f)
            )
            DashboardMetricCard(
                label = stringResource(R.string.nav_queue),
                value = stringResource(if (queueActive) R.string.queue_active else R.string.queue_inactive),
                icon = Icons.Default.Groups,
                accent = if (queueActive) BladeSuccess else BladeTextSecondary,
                modifier = Modifier.weight(1f)
            )
        }
        if (serviceNames.isNotEmpty()) BladeSectionCard(
            title = stringResource(R.string.services_available_list),
            icon = Icons.Default.ContentCut
        ) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                serviceNames.forEach { service ->
                    BladeStatusPill(text = service, tone = BladeTone.Gold, icon = Icons.Default.ContentCut)
                }
            }
        }
        if (barberNames.isNotEmpty()) BladeSectionCard(
            title = stringResource(R.string.nav_our_barbers),
            icon = Icons.Default.Face
        ) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                barberNames.forEach { barber ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.width(68.dp)
                    ) {
                        BladeAvatar(name = barber, size = 52.dp)
                        Text(
                            barber,
                            color = BladeTextPrimary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        if (appointmentRows.isNotEmpty()) BladeSectionCard(
            title = stringResource(R.string.nav_my_appointments),
            icon = Icons.Default.EventAvailable
        ) {
            appointmentRows.forEach { appointment ->
                BladeInsetRow {
                    Icon(Icons.Default.EventAvailable, contentDescription = null, tint = BladeGold, modifier = Modifier.size(18.dp))
                    Text(appointment, color = BladeTextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun DashboardErrorBanner(message: String) {
    val localizedMessage = localizedWorkflowMessage(message)
    BladeNoticeBanner(
        text = localizedMessage,
        tone = BladeTone.Danger,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
fun StatCard(modifier: Modifier = Modifier, icon: ImageVector, value: String, label: String) {
    BladeStatTile(label = label, value = value, icon = icon, modifier = modifier)
}

@Composable
fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    BladeCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(width = 4.dp, height = 18.dp)
                    .clip(CircleShape)
                    .background(BladeGoldBrush)
            )
            Spacer(Modifier.width(10.dp))
            Text(title, color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        content()
    }
}

@Composable
fun ListItemMock(title: String, subtitle: String, trailing: String) {
    BladeInsetRow {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = BladeTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = BladeTextSecondary, fontSize = 12.sp)
        }
        Text(trailing, color = BladeGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
