package com.example.bladebarber.features.shared.presentation.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationDrawerItemColors
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bladebarber.core.theme.BladeBorder
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeGoldVariant
import com.example.bladebarber.core.theme.BladeHeroBrush
import com.example.bladebarber.core.theme.BladeSurfaceHigh
import com.example.bladebarber.core.theme.BladeTextMuted
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary

/** Presentational building blocks for the role dashboards' drawer and top bar. */

@Composable
fun BladeDrawerHeader(
    name: String,
    roleLabel: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null
) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(BladeHeroBrush)
            .border(1.dp, BladeGold.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
    ) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .size(110.dp)
                .background(
                    Brush.radialGradient(listOf(BladeGold.copy(alpha = 0.22f), Color.Transparent)),
                    CircleShape
                )
        )
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            if (leading != null) leading() else BladeAvatar(name = name, size = 50.dp, filled = true)
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    name,
                    color = BladeTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, color = BladeTextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                BladeStatusPill(text = roleLabel, tone = BladeTone.Gold)
            }
        }
    }
}

@Composable
fun BladeDrawerSectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        color = BladeTextMuted,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp,
        modifier = modifier.padding(start = 14.dp, top = 14.dp, bottom = 6.dp)
    )
}

@Composable
fun bladeDrawerItemColors(): NavigationDrawerItemColors = NavigationDrawerItemDefaults.colors(
    selectedContainerColor = BladeGold.copy(alpha = 0.16f),
    unselectedContainerColor = Color.Transparent,
    selectedTextColor = BladeGoldVariant,
    unselectedTextColor = BladeTextPrimary,
    selectedIconColor = BladeGold,
    unselectedIconColor = BladeTextSecondary,
    selectedBadgeColor = BladeGold,
    unselectedBadgeColor = BladeGold
)

val BladeDrawerItemShape = RoundedCornerShape(14.dp)

/** Small gold count badge used in the drawer. */
@Composable
fun BladeCountBadge(text: String) {
    Box(
        Modifier
            .clip(CircleShape)
            .background(BladeGold)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
    }
}

/** Two-line top bar title: small gold eyebrow + bold section title. */
@Composable
fun BladeTopBarTitle(title: String, eyebrow: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        BladeEyebrow(eyebrow)
        Text(
            title,
            color = BladeTextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Rounded icon button for the top bar actions. */
@Composable
fun BladeTopBarAction(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    tint: Color = BladeTextPrimary
) {
    IconButton(onClick = onClick) {
        Box(
            Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(BladeSurfaceHigh)
                .border(1.dp, BladeBorder, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(20.dp))
        }
    }
}

/** Draws a 1dp bottom border – used under the top bar. */
fun Modifier.bladeBottomBorder(color: Color = BladeBorder): Modifier = this.drawBehind {
    val y = size.height - 0.5f
    drawLine(color, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
}

@Composable
fun BladeDrawerFooterSpacer() {
    Spacer(Modifier.height(12.dp))
}
