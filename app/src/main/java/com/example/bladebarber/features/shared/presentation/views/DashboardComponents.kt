package com.example.bladebarber.features.shared.presentation.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bladebarber.core.theme.BladeBorder
import com.example.bladebarber.core.theme.BladeCardBg
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeGoldBrush
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary

data class DashboardActivityPoint(val label: String, val value: Int)

@Composable
fun DashboardMetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accent: Color = BladeGold
) {
    BladeStatTile(
        label = label,
        value = value,
        icon = icon,
        accent = accent,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun DashboardActivityCard(
    title: String,
    points: List<DashboardActivityPoint>,
    emptyMessage: String,
    modifier: Modifier = Modifier
) {
    BladeCard(modifier = modifier, spacing = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BladeIconBadge(icon = Icons.Default.BarChart, size = 34.dp)
            Spacer(Modifier.width(12.dp))
            Text(title, color = BladeTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        if (points.isEmpty()) {
            Text(emptyMessage, color = BladeTextSecondary, fontSize = 13.sp)
        } else {
            val maxValue = points.maxOf { it.value }.coerceAtLeast(1)
            points.forEach { point ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        point.label,
                        color = BladeTextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(62.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(BladeBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((point.value.toFloat() / maxValue).coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(BladeGoldBrush)
                        )
                    }
                    Text(
                        point.value.toString(),
                        color = BladeTextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(34.dp).padding(start = 8.dp)
                    )
                }
            }
        }
    }
}
