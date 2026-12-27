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
data class PratamaAccentColors(
    val profit: Color,
    val profitContainer: Color,
    val loss: Color,
    val lossContainer: Color,
    val amber: Color,
    val amberContainer: Color,
    val cyan: Color,
    val cyanContainer: Color,
    val ledgerCard: Color,
    val ledgerCardBorder: Color,
    val cardBorder: Color
)

private val LightAccents = PratamaAccentColors(
    profit = EmeraldProfit,
    profitContainer = EmeraldContainerLight,
    loss = CoralLoss,
    lossContainer = CoralContainerLight,
    amber = AmberBrand,
    amberContainer = AmberContainerLight,
    cyan = CyanBrand,
    cyanContainer = CyanContainerLight,
    ledgerCard = NavyObsidian,
    ledgerCardBorder = NavyElevated,
    cardBorder = SlateBorderLight
)

private val DarkAccents = PratamaAccentColors(
    profit = EmeraldBright,
    profitContainer = EmeraldContainerDark,
    loss = CoralBright,
    lossContainer = CoralContainerDark,
    amber = AmberGlow,
    amberContainer = AmberContainerDark,
    cyan = CyanNeon,
    cyanContainer = CyanContainerDark,
    ledgerCard = Color(0xFF0A1224),
    ledgerCardBorder = Color(0xFF283A56),
    cardBorder = SlateBorderDark
)

val LocalPratamaAccents = staticCompositionLocalOf { LightAccents }

private val LightColorScheme = lightColorScheme(
    primary = NavyObsidian,
    onPrimary = Color.White,
    primaryContainer = CyanContainerLight,
    onPrimaryContainer = NavyObsidian,
    secondary = CyanBrand,
    onSecondary = Color.White,
    secondaryContainer = CyanContainerLight,
    onSecondaryContainer = Color(0xFF082F49),
    tertiary = AmberBrand,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = Color(0xFF451A03),
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = SlateBorderLight,
    outlineVariant = Color(0xFFECEFF4),
    error = CoralLoss,
    onError = Color.White,
    errorContainer = CoralContainerLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkColorScheme = darkColorScheme(
    primary = CyanNeon,
    onPrimary = NavyObsidian,
    primaryContainer = CyanContainerDark,
    onPrimaryContainer = CyanNeon,
    secondary = AmberGlow,
    onSecondary = NavyObsidian,
    secondaryContainer = AmberContainerDark,
    onSecondaryContainer = AmberGlow,
    tertiary = EmeraldBright,
    onTertiary = NavyObsidian,
    tertiaryContainer = EmeraldContainerDark,
    onTertiaryContainer = EmeraldBright,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = SlateBorderDark,
    outlineVariant = Color(0xFF1D293E),
    error = CoralBright,
    onError = Color(0xFF450A0A),
    errorContainer = CoralContainerDark,
    onErrorContainer = Color(0xFFFECACA)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

object PratamaTheme {
    val accents: PratamaAccentColors
        @Composable get() = LocalPratamaAccents.current
}

@Composable
fun PratamaPrintTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val accents = if (darkTheme) DarkAccents else LightAccents

    CompositionLocalProvider(LocalPratamaAccents provides accents) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
