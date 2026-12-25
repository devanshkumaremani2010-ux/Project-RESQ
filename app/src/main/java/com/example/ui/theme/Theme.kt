package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ResQSemanticColors(
    val isDark: Boolean,
    val canvas: Color,
    val card: Color,
    val cardMuted: Color,
    val hairline: Color,
    val ink: Color,
    val inkMuted: Color,
    val navy: Color,
    val navyTint: Color,
    val amber: Color,
    val amberTint: Color,
    val teal: Color,
    val tealTint: Color,
    val danger: Color,
    val dangerTint: Color,
    val chartGrid: Color,
    val chartBg: Color
)

private val LightSemanticColors = ResQSemanticColors(
    isDark = false,
    canvas = LightBackground,
    card = LightSurface,
    cardMuted = LightSurfaceVariant,
    hairline = LightBorder,
    ink = LightTextPrimary,
    inkMuted = LightTextSecondary,
    navy = LightNavy,
    navyTint = LightNavyContainer,
    amber = LightAmber,
    amberTint = LightAmberContainer,
    teal = LightTeal,
    tealTint = LightTealContainer,
    danger = LightDanger,
    dangerTint = LightDangerContainer,
    chartGrid = LightGridLine,
    chartBg = Color(0xFFFBFCFE)
)

private val DarkSemanticColors = ResQSemanticColors(
    isDark = true,
    canvas = DarkBackground,
    card = DarkSurface,
    cardMuted = DarkSurfaceVariant,
    hairline = DarkBorder,
    ink = DarkTextPrimary,
    inkMuted = DarkTextSecondary,
    navy = DarkNavy,
    navyTint = DarkNavyContainer,
    amber = DarkAmber,
    amberTint = DarkAmberContainer,
    teal = DarkTeal,
    tealTint = DarkTealContainer,
    danger = DarkDanger,
    dangerTint = DarkDangerContainer,
    chartGrid = DarkGridLine,
    chartBg = Color(0xFF0E1627)
)

val LocalResQColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = LightNavy,
    onPrimary = Color.White,
    primaryContainer = LightNavyContainer,
    onPrimaryContainer = LightNavy,
    secondary = LightAmber,
    onSecondary = Color.White,
    secondaryContainer = LightAmberContainer,
    onSecondaryContainer = LightAmber,
    tertiary = LightTeal,
    onTertiary = Color.White,
    tertiaryContainer = LightTealContainer,
    onTertiaryContainer = LightTeal,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = LightBorder,
    error = LightDanger,
    errorContainer = LightDangerContainer,
    onErrorContainer = LightDanger
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkNavy,
    onPrimary = Color(0xFF0B1120),
    primaryContainer = DarkNavyContainer,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = DarkAmber,
    onSecondary = Color(0xFF0B1120),
    secondaryContainer = DarkAmberContainer,
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = DarkTeal,
    onTertiary = Color(0xFF0B1120),
    tertiaryContainer = DarkTealContainer,
    onTertiaryContainer = Color(0xFF99F6E4),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = DarkDanger,
    errorContainer = DarkDangerContainer,
    onErrorContainer = Color(0xFFFECACA)
)

val ResQShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun ProjectResQTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalResQColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = ResQShapes,
            content = content
        )
    }
}

object ResQTheme {
    val colors: ResQSemanticColors
        @Composable
        get() = LocalResQColors.current
}
