package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class RunwaySemanticColors(
    val growth: Color,
    val growthContainer: Color,
    val burn: Color,
    val burnContainer: Color,
    val watch: Color,
    val watchContainer: Color,
    val cashLine: Color,
    val cashArea: Color,
    val hairline: Color,
    val subtleSurface: Color,
    val isDark: Boolean
)

private val LightSemanticColors = RunwaySemanticColors(
    growth = EmeraldGrowth,
    growthContainer = EmeraldTintLight,
    burn = CrimsonBurn,
    burnContainer = CrimsonTintLight,
    watch = AmberWatch,
    watchContainer = AmberTintLight,
    cashLine = CobaltPrimary,
    cashArea = CobaltPrimary.copy(alpha = 0.14f),
    hairline = HairlineLight,
    subtleSurface = SoftTintSurface,
    isDark = false
)

private val DarkSemanticColors = RunwaySemanticColors(
    growth = EmeraldGrowthLight,
    growthContainer = EmeraldTintDark,
    burn = CrimsonBurnLight,
    burnContainer = CrimsonTintDark,
    watch = AmberWatchLight,
    watchContainer = AmberTintDark,
    cashLine = CobaltLight,
    cashArea = CobaltLight.copy(alpha = 0.18f),
    hairline = HairlineDark,
    subtleSurface = NightElevated,
    isDark = true
)

val LocalRunwayColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = CobaltContainerLight,
    onPrimaryContainer = InkObsidian,
    secondary = EmeraldGrowth,
    onSecondary = Color.White,
    secondaryContainer = EmeraldTintLight,
    onSecondaryContainer = InkObsidian,
    tertiary = AmberWatch,
    error = CrimsonBurn,
    errorContainer = CrimsonTintLight,
    background = AlabasterCanvas,
    onBackground = InkObsidian,
    surface = PureCard,
    onSurface = InkObsidian,
    surfaceVariant = SoftTintSurface,
    onSurfaceVariant = MutedSlate,
    outline = HairlineLight,
    outlineVariant = HairlineLight
)

private val DarkColorScheme = darkColorScheme(
    primary = CobaltLight,
    onPrimary = InkObsidian,
    primaryContainer = CobaltContainerDark,
    onPrimaryContainer = CloudText,
    secondary = EmeraldGrowthLight,
    onSecondary = InkObsidian,
    secondaryContainer = EmeraldTintDark,
    onSecondaryContainer = CloudText,
    tertiary = AmberWatchLight,
    error = CrimsonBurnLight,
    errorContainer = CrimsonTintDark,
    background = DeepNightCanvas,
    onBackground = CloudText,
    surface = NightCard,
    onSurface = CloudText,
    surfaceVariant = NightElevated,
    onSurfaceVariant = CloudMuted,
    outline = HairlineDark,
    outlineVariant = HairlineDark
)

@Composable
fun RunwayLabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalRunwayColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RunwayTypography,
            content = content
        )
    }
}
