package com.example.bladebarber.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BladeDarkColorScheme = darkColorScheme(
    primary = BladeGold,
    onPrimary = Color.Black,
    primaryContainer = BladeGoldVariant,
    onPrimaryContainer = Color.Black,
    secondary = BladeGold,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF3A321F),
    onSecondaryContainer = BladeGoldVariant,
    background = BladeDarkBg,
    onBackground = BladeTextPrimary,
    surface = BladeCardBg,
    onSurface = BladeTextPrimary,
    surfaceVariant = BladeSurfaceHigh,
    onSurfaceVariant = BladeTextSecondary,
    surfaceTint = BladeGold,
    surfaceContainerLowest = BladeDarkBg,
    surfaceContainerLow = BladeSurfaceLow,
    surfaceContainer = BladeCardBg,
    surfaceContainerHigh = BladeSurfaceHigh,
    surfaceContainerHighest = Color(0xFF242428),
    inverseSurface = BladeTextPrimary,
    inverseOnSurface = BladeDarkBg,
    outline = Color(0xFF3A3A40),
    outlineVariant = BladeBorder,
    tertiary = BladeInfo,
    onTertiary = Color.Black,
    error = BladeError,
    onError = Color.White,
    errorContainer = Color(0xFF3B1616),
    onErrorContainer = Color(0xFFFCA5A5)
)

private val BladeShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BladeBarberTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BladeDarkColorScheme,
        shapes = BladeShapes,
        typography = Typography,
        content = content
    )
}
