package com.teamlearner.vernacularapp.ui.theme

import androidx.compose.ui.graphics.Color

// "Jharkhand Tribal Hearth" Daylight High-Contrast Classroom Palette (SIH 2026 PS #26042)
val DeepForestTeal = Color(0xFF1B5E20)   // Sal Leaf Forest Green (#1B5E20)
val ForestTealLight = Color(0xFF2E7D32)
val MidnightIndigo = Color(0xFF283593)
val TealContainer = Color(0xFFE8F5E9)

val SalLeafEmerald = Color(0xFF1B5E20)
val EmeraldSoft = Color(0xFFE8F5E9)
val EmeraldDark = Color(0xFF144A18)

val MarigoldSun = Color(0xFFF59E0B)
val MarigoldDark = Color(0xFFB45309)
val GoldenSand = Color(0xFFFFF8E1)

val TerracottaCoral = Color(0xFFD84315)  // Sohrai Terracotta Ochre (#D84315)
val CoralDark = Color(0xFFBF360C)
val WarmPeach = Color(0xFFFBE9E7)

// Language-Specific Bubble Tints (Instant Teacher vs Student Visual Separation)
val TeacherIndigoTint = Color(0xFFE8EAF6) // Teacher Hindi Bubble (#E8EAF6)
val StudentOchreTint = Color(0xFFFBE9E7)  // Student Tribal Bubble (#FBE9E7)

val SoftWarmCream = Color(0xFFFAF8F5)    // Warm Chalk Off-White (#FAF8F5)
val CrispWhite = Color(0xFFFFFFFF)
val SoftBorder = Color(0xFFE2DDD5)
val WarmDivider = Color(0xFFF0EBE3)

// Pastel Tool Card Tints
val PastelSky = Color(0xFFE8EAF6)      // Teacher / Translate Indigo
val PastelLavender = Color(0xFFEDE9FE) // Worksheets
val PastelMint = Color(0xFFE8F5E9)     // Flashcards / Board
val PastelPeach = Color(0xFFFBE9E7)    // Sohrai / Scanner / Student Tribal
val PastelRose = Color(0xFFFCE7F3)     // Family / Village / ORF Pulse

val InkPrimary = Color(0xFF1C1B1F)     // High-Contrast Charcoal (#1C1B1F)
val InkSecondary = Color(0xFF49454F)
val InkMuted = Color(0xFF6B7280)

val DangerRed = Color(0xFFDC2626)
val DangerContainer = Color(0xFFFEE2E2)

fun parseHexTint(hex: String?, fallback: Color = PastelMint): Color {
    if (hex.isNullOrBlank()) return fallback
    return runCatching {
        Color(android.graphics.Color.parseColor(hex.trim()))
    }.getOrDefault(fallback)
}
