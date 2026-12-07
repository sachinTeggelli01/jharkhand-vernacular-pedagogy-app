package com.teamlearner.vernacularapp.ui.theme

import androidx.compose.ui.graphics.Color

// "Nature Storybook" Jharkhand Classroom Palette
val DeepForestTeal = Color(0xFF0F5156)
val ForestTealLight = Color(0xFF1A737A)
val MidnightIndigo = Color(0xFF1E3A5F)
val TealContainer = Color(0xFFCCFBF1)

val SalLeafEmerald = Color(0xFF15803D)
val EmeraldSoft = Color(0xFFDCFCE7)
val EmeraldDark = Color(0xFF14532D)

val MarigoldSun = Color(0xFFF59E0B)
val MarigoldDark = Color(0xFFB45309)
val GoldenSand = Color(0xFFFEF3C7)

val TerracottaCoral = Color(0xFFEA580C)
val CoralDark = Color(0xFFC2410C)
val WarmPeach = Color(0xFFFFEDD5)

val SoftWarmCream = Color(0xFFFFFBF2)
val CrispWhite = Color(0xFFFFFFFF)
val SoftBorder = Color(0xFFE5E0D5)
val WarmDivider = Color(0xFFF5EFE3)

// Pastel Tool Card Tints
val PastelSky = Color(0xFFE0F2FE)      // Translate
val PastelLavender = Color(0xFFEDE9FE) // Worksheets
val PastelMint = Color(0xFFDCFCE7)     // Flashcards
val PastelPeach = Color(0xFFFFEDD5)    // Textbook Scanner
val PastelRose = Color(0xFFFCE7F3)     // Family / Village

val InkPrimary = Color(0xFF102A2E)
val InkSecondary = Color(0xFF475569)
val InkMuted = Color(0xFF64748B)

val DangerRed = Color(0xFFDC2626)
val DangerContainer = Color(0xFFFEE2E2)

fun parseHexTint(hex: String?, fallback: Color = PastelMint): Color {
    if (hex.isNullOrBlank()) return fallback
    return runCatching {
        Color(android.graphics.Color.parseColor(hex.trim()))
    }.getOrDefault(fallback)
}
