package com.teamlearner.vernacularapp.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NatureStorybookColorScheme = lightColorScheme(
    primary = DeepForestTeal,
    onPrimary = CrispWhite,
    primaryContainer = TealContainer,
    onPrimaryContainer = DeepForestTeal,
    secondary = MarigoldSun,
    onSecondary = InkPrimary,
    secondaryContainer = GoldenSand,
    onSecondaryContainer = MarigoldDark,
    tertiary = SalLeafEmerald,
    onTertiary = CrispWhite,
    tertiaryContainer = EmeraldSoft,
    onTertiaryContainer = EmeraldDark,
    background = SoftWarmCream,
    onBackground = InkPrimary,
    surface = CrispWhite,
    onSurface = InkPrimary,
    surfaceVariant = WarmDivider,
    onSurfaceVariant = InkSecondary,
    outline = SoftBorder,
    error = DangerRed,
    onError = CrispWhite,
    errorContainer = DangerContainer,
    onErrorContainer = DangerRed
)

private val NatureStorybookShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NatureStorybookTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NatureStorybookColorScheme,
        typography = NatureStorybookTypography,
        shapes = NatureStorybookShapes,
        content = content
    )
}
