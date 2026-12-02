package com.example.bladebarber.core.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val BladeDarkBg = Color(0xFF0B0B0C)
val BladeCardBg = Color(0xFF151517)
val BladeSurfaceHigh = Color(0xFF1D1D20)
val BladeSurfaceLow = Color(0xFF111113)
val BladeGold = Color(0xFFC9A84C)
val BladeGoldVariant = Color(0xFFE2C46E)
val BladeGoldDeep = Color(0xFF8A6A22)
val BladeTextPrimary = Color(0xFFF2F2F2)
val BladeTextSecondary = Color(0xFFA3A3A8)
val BladeTextMuted = Color(0xFF6E6E74)
val BladeBorder = Color(0xFF2A2A2E)
val BladeError = Color(0xFFEF4444)
val BladeSuccess = Color(0xFF10B981)
val BladeWarning = Color(0xFFF59E0B)
val BladeInfo = Color(0xFF60A5FA)
val BladeViolet = Color(0xFFA78BFA)

/** Gold gradient used for primary accents (buttons, avatars, highlights). */
val BladeGoldBrush: Brush
    get() = Brush.linearGradient(listOf(BladeGoldVariant, BladeGold, BladeGoldDeep))

/** Soft gradient for hero / header surfaces. */
val BladeHeroBrush: Brush
    get() = Brush.linearGradient(
        listOf(Color(0xFF2A2312), Color(0xFF17150F), BladeCardBg)
    )

/** Subtle vertical gradient for screen backgrounds. */
val BladeBackgroundBrush: Brush
    get() = Brush.verticalGradient(listOf(Color(0xFF141210), BladeDarkBg, BladeDarkBg))
