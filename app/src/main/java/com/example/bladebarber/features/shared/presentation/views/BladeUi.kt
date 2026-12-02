package com.example.bladebarber.features.shared.presentation.views

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bladebarber.core.theme.BladeBorder
import com.example.bladebarber.core.theme.BladeCardBg
import com.example.bladebarber.core.theme.BladeError
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeGoldBrush
import com.example.bladebarber.core.theme.BladeGoldVariant
import com.example.bladebarber.core.theme.BladeHeroBrush
import com.example.bladebarber.core.theme.BladeInfo
import com.example.bladebarber.core.theme.BladeSuccess
import com.example.bladebarber.core.theme.BladeSurfaceHigh
import com.example.bladebarber.core.theme.BladeTextMuted
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.core.theme.BladeWarning

/*
 * BladeBarber UI kit.
 * Purely presentational building blocks shared by the client, barber and admin screens.
 * None of these components hold state or perform logic: they only receive values and callbacks.
 */

val BladeCardShape = RoundedCornerShape(20.dp)
val BladeInnerShape = RoundedCornerShape(14.dp)
val BladeButtonShape = RoundedCornerShape(14.dp)

/** Gradient border used on featured cards: gold on the top-left fading into the regular border. */
private val bladeAccentBorderBrush: Brush
    get() = Brush.linearGradient(listOf(BladeGold.copy(alpha = 0.75f), BladeBorder, BladeBorder))

/** Standard dark surface card with a subtle border. */
@Composable
fun BladeCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    spacing: Dp = 12.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val base = modifier
        .fillMaxWidth()
        .clip(BladeCardShape)
        .background(BladeCardBg)
        .then(
            if (highlighted) Modifier.border(BorderStroke(1.dp, bladeAccentBorderBrush), BladeCardShape)
            else Modifier.border(1.dp, BladeBorder, BladeCardShape)
        )
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    Column(
        modifier = base.padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(spacing),
        content = content
    )
}

/** Card with a header row (icon + title + optional subtitle + optional trailing slot). */
@Composable
fun BladeSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    accent: Color = BladeGold,
    highlighted: Boolean = false,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    BladeCard(modifier = modifier, highlighted = highlighted) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                BladeIconBadge(icon = icon, tint = accent, size = 38.dp)
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title,
                    color = BladeTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, color = BladeTextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            }
        }
        content()
    }
}

/** Large greeting / title banner with gold glow and icon. */
@Composable
fun BladeHeroHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    eyebrow: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null
) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(BladeHeroBrush)
            .border(BorderStroke(1.dp, bladeAccentBorderBrush), RoundedCornerShape(24.dp))
    ) {
        // decorative glow
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 0.dp)
                .size(140.dp)
                .background(
                    Brush.radialGradient(listOf(BladeGold.copy(alpha = 0.22f), Color.Transparent)),
                    CircleShape
                )
        )
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(BladeGoldBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = Color.Black, modifier = Modifier.size(26.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    if (!eyebrow.isNullOrBlank()) BladeEyebrow(eyebrow)
                    Text(
                        title,
                        color = BladeTextPrimary,
                        fontSize = 22.sp,
                        lineHeight = 27.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(subtitle, color = BladeTextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
                if (trailing != null) trailing()
            }
            if (footer != null) footer()
        }
    }
}

/** Small uppercase gold label used above titles. */
@Composable
fun BladeEyebrow(text: String, color: Color = BladeGold) {
    Text(
        text.uppercase(),
        color = color,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp
    )
}

/** Section title with gold accent bar, optional subtitle and trailing action. */
@Composable
fun BladeSectionTitle(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    Row(modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .width(4.dp)
                .height(if (subtitle.isNullOrBlank()) 20.dp else 34.dp)
                .clip(CircleShape)
                .background(BladeGoldBrush)
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = BladeTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            if (!subtitle.isNullOrBlank()) Text(subtitle, color = BladeTextSecondary, fontSize = 12.sp)
        }
        if (trailing != null) trailing()
    }
}

/** Rounded square tinted icon container. */
@Composable
fun BladeIconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = BladeGold,
    size: Dp = 40.dp
) {
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.32f))
            .background(tint.copy(alpha = 0.14f))
            .border(1.dp, tint.copy(alpha = 0.28f), RoundedCornerShape(size * 0.32f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

/** Circular avatar with gold gradient ring and initial. */
@Composable
fun BladeAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    filled: Boolean = false
) {
    val initial = name.trim().firstOrNull()?.uppercase() ?: "?"
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(BladeGoldBrush)
            .padding(if (filled) 0.dp else 2.dp)
            .clip(CircleShape)
            .background(if (filled) Color.Transparent else BladeSurfaceHigh),
        contentAlignment = Alignment.Center
    ) {
        Text(
            initial,
            color = if (filled) Color.Black else BladeGoldVariant,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.4f).sp
        )
    }
}

enum class BladeTone { Gold, Success, Warning, Danger, Info, Neutral }

fun BladeTone.color(): Color = when (this) {
    BladeTone.Gold -> BladeGold
    BladeTone.Success -> BladeSuccess
    BladeTone.Warning -> BladeWarning
    BladeTone.Danger -> BladeError
    BladeTone.Info -> BladeInfo
    BladeTone.Neutral -> BladeTextSecondary
}

/** Maps a raw status key (pending/confirmed/completed/cancelled/approved/rejected/...) to a tone. Visual only. */
fun bladeToneForStatus(status: String?): BladeTone = when (status?.lowercase()) {
    "pending", "waiting", "en_espera", "pendiente" -> BladeTone.Warning
    "confirmed", "in_progress", "attending", "active", "open", "confirmada" -> BladeTone.Info
    "completed", "done", "approved", "finished", "attended", "completada" -> BladeTone.Success
    "cancelled", "canceled", "rejected", "closed", "inactive", "cancelada" -> BladeTone.Danger
    else -> BladeTone.Neutral
}

/** Rounded pill with a coloured dot – for statuses, tags and badges. */
@Composable
fun BladeStatusPill(
    text: String,
    tone: BladeTone = BladeTone.Gold,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val c = tone.color()
    Row(
        modifier
            .clip(CircleShape)
            .background(c.copy(alpha = 0.13f))
            .border(1.dp, c.copy(alpha = 0.35f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (icon != null) Icon(icon, contentDescription = null, tint = c, modifier = Modifier.size(12.dp))
        else Box(Modifier.size(6.dp).clip(CircleShape).background(c))
        Text(text, color = c, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

/** Icon + label/value row used to present record details clearly. */
@Composable
fun BladeInfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    valueColor: Color = BladeTextPrimary,
    emphasize: Boolean = false
) {
    Row(
        modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = BladeGold.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(
            label,
            color = BladeTextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.width(10.dp))
        Text(
            value,
            color = valueColor,
            fontSize = if (emphasize) 15.sp else 13.sp,
            fontWeight = if (emphasize) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1.3f, fill = false)
        )
    }
}

/** Inset (darker) surface inside a card, e.g. for list rows. */
@Composable
fun BladeInsetRow(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(BladeInnerShape)
            .background(BladeSurfaceHigh.copy(alpha = 0.6f))
            .border(1.dp, BladeBorder, BladeInnerShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
fun BladeDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier.padding(vertical = 2.dp), color = BladeBorder, thickness = 1.dp)
}

/** Empty list placeholder with icon. */
@Composable
fun BladeEmptyState(
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Inbox,
    title: String? = null
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(BladeCardShape)
            .background(BladeCardBg.copy(alpha = 0.6f))
            .border(1.dp, BladeBorder, BladeCardShape)
            .padding(vertical = 28.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            Modifier.size(56.dp).clip(CircleShape).background(BladeGold.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = BladeGold.copy(alpha = 0.8f), modifier = Modifier.size(28.dp))
        }
        if (!title.isNullOrBlank()) Text(title, color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(
            message,
            color = BladeTextSecondary,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

/** Primary gold-gradient button. */
@Composable
fun BladePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    loading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 50.dp),
        shape = BladeButtonShape,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.Black,
            disabledContainerColor = BladeSurfaceHigh,
            disabledContentColor = BladeTextMuted
        )
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .then(if (enabled) Modifier.background(BladeGoldBrush) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(text, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth().height(2.dp), color = Color.Black)
    }
}

/** Outlined secondary button. Use [tone] = Danger for destructive actions. */
@Composable
fun BladeSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    tone: BladeTone = BladeTone.Gold
) {
    val c = if (tone == BladeTone.Neutral) BladeTextPrimary else tone.color()
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 46.dp),
        shape = BladeButtonShape,
        border = BorderStroke(1.dp, if (enabled) c.copy(alpha = 0.55f) else BladeBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = c.copy(alpha = 0.06f),
            contentColor = c,
            disabledContentColor = BladeTextMuted
        )
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Colours for OutlinedTextField that match the BladeBarber look. */
@Composable
fun bladeTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = BladeGold,
    unfocusedBorderColor = BladeBorder,
    disabledBorderColor = BladeBorder.copy(alpha = 0.5f),
    focusedLabelColor = BladeGold,
    unfocusedLabelColor = BladeTextSecondary,
    cursorColor = BladeGold,
    focusedTextColor = BladeTextPrimary,
    unfocusedTextColor = BladeTextPrimary,
    focusedContainerColor = BladeSurfaceHigh.copy(alpha = 0.55f),
    unfocusedContainerColor = BladeSurfaceHigh.copy(alpha = 0.35f),
    disabledContainerColor = BladeSurfaceHigh.copy(alpha = 0.2f),
    focusedLeadingIconColor = BladeGold,
    unfocusedLeadingIconColor = BladeTextSecondary,
    focusedTrailingIconColor = BladeGold,
    unfocusedTrailingIconColor = BladeTextSecondary
)

/** Inline success / info banner (replaces plain coloured text notices). */
@Composable
fun BladeNoticeBanner(
    text: String,
    modifier: Modifier = Modifier,
    tone: BladeTone = BladeTone.Success
) {
    val c = tone.color()
    AnimatedVisibility(visible = text.isNotBlank(), enter = fadeIn(), exit = fadeOut()) {
        Row(
            modifier
                .fillMaxWidth()
                .clip(BladeInnerShape)
                .background(c.copy(alpha = 0.10f))
                .border(1.dp, c.copy(alpha = 0.35f), BladeInnerShape)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                if (tone == BladeTone.Success) Icons.Default.CheckCircle else Icons.Default.Info,
                contentDescription = null,
                tint = c,
                modifier = Modifier.size(18.dp)
            )
            Text(text, color = c, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f))
        }
    }
}

/** Thin gold loading bar for the top of a panel. */
@Composable
fun BladeLoadingBar(modifier: Modifier = Modifier) {
    LinearProgressIndicator(
        modifier.fillMaxWidth().height(3.dp).clip(CircleShape),
        color = BladeGold,
        trackColor = BladeBorder
    )
}

/** Compact KPI tile: icon, big value, label. */
@Composable
fun BladeStatTile(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accent: Color = BladeGold
) {
    Column(
        modifier
            .clip(BladeCardShape)
            .background(
                Brush.verticalGradient(listOf(accent.copy(alpha = 0.10f), BladeCardBg))
            )
            .border(1.dp, accent.copy(alpha = 0.25f), BladeCardShape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BladeIconBadge(icon = icon, tint = accent, size = 34.dp)
        Text(
            value,
            color = BladeTextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            label,
            color = BladeTextSecondary,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Selectable chip (for filters, weekdays, options). */
@Composable
fun BladeChoiceChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) BladeGold.copy(alpha = 0.18f) else BladeSurfaceHigh.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, if (selected) BladeGold else BladeBorder),
        modifier = modifier
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) Icon(icon, null, tint = if (selected) BladeGold else BladeTextSecondary, modifier = Modifier.size(16.dp))
            Text(
                text,
                color = if (selected) BladeGoldVariant else BladeTextPrimary,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}
