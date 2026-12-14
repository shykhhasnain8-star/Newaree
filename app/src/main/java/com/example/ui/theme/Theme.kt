package com.example.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.AreeThemePreset

@Immutable
data class AreeExtendedColors(
    val cardBorder: Color,
    val goldAccent: Color,
    val badgeSurface: Color,
    val heroTint: Color,
    val activeDot: Color,
    val isDark: Boolean
)

val LocalAreeColors = staticCompositionLocalOf {
    AreeExtendedColors(
        cardBorder = SandBorder,
        goldAccent = WarmGoldSecondary,
        badgeSurface = OliveContainer,
        heroTint = WarmSandBackground,
        activeDot = OlivePrimary,
        isDark = false
    )
}

val AreeShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private fun rawColorSchemeFor(preset: AreeThemePreset): ColorScheme = when (preset) {
    AreeThemePreset.WARM_SAND -> lightColorScheme(
        primary = OlivePrimary,
        onPrimary = Color.White,
        primaryContainer = OliveContainer,
        onPrimaryContainer = OnOliveContainer,
        secondary = WarmGoldSecondary,
        onSecondary = Color.White,
        secondaryContainer = WarmGoldContainer,
        onSecondaryContainer = EspressoText,
        tertiary = SoftClayTertiary,
        onTertiary = Color.White,
        background = WarmSandBackground,
        onBackground = EspressoText,
        surface = CreamCard,
        onSurface = EspressoText,
        surfaceVariant = WarmSandSurfaceVariant,
        onSurfaceVariant = MutedUmberText,
        surfaceContainerLowest = CreamElevated,
        surfaceContainerLow = CreamCard,
        surfaceContainer = CreamCard,
        surfaceContainerHigh = WarmSandSurfaceVariant,
        outline = MutedUmberText.copy(alpha = 0.45f),
        outlineVariant = SandBorder,
        error = ErrorCoral,
        onError = Color.White
    )

    AreeThemePreset.SAGE_GARDEN -> lightColorScheme(
        primary = DeepForestPrimary,
        onPrimary = Color.White,
        primaryContainer = ForestContainer,
        onPrimaryContainer = OnForestContainer,
        secondary = SageGoldSecondary,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFECE5D2),
        onSecondaryContainer = PineCharcoalText,
        tertiary = Color(0xFF5D7A66),
        onTertiary = Color.White,
        background = SageBackground,
        onBackground = PineCharcoalText,
        surface = IvoryCard,
        onSurface = PineCharcoalText,
        surfaceVariant = SageSurfaceVariant,
        onSurfaceVariant = MutedPineText,
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = IvoryCard,
        surfaceContainer = IvoryCard,
        surfaceContainerHigh = SageSurfaceVariant,
        outline = MutedPineText.copy(alpha = 0.45f),
        outlineVariant = SageBorder,
        error = ErrorCoral,
        onError = Color.White
    )

    AreeThemePreset.TERRACOTTA_SUN -> lightColorScheme(
        primary = TerracottaPrimary,
        onPrimary = Color.White,
        primaryContainer = TerracottaContainer,
        onPrimaryContainer = OnTerracottaContainer,
        secondary = AmberSecondary,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF6E6CD),
        onSecondaryContainer = UmberText,
        tertiary = OlivePrimary,
        onTertiary = Color.White,
        background = ParchmentBackground,
        onBackground = UmberText,
        surface = LinenCard,
        onSurface = UmberText,
        surfaceVariant = ParchmentSurfaceVariant,
        onSurfaceVariant = MutedClayText,
        surfaceContainerLowest = Color(0xFFFFFBF8),
        surfaceContainerLow = LinenCard,
        surfaceContainer = LinenCard,
        surfaceContainerHigh = ParchmentSurfaceVariant,
        outline = MutedClayText.copy(alpha = 0.45f),
        outlineVariant = ParchmentBorder,
        error = ErrorCoral,
        onError = Color.White
    )

    AreeThemePreset.MIDNIGHT_OLIVE -> darkColorScheme(
        primary = SageGlowPrimary,
        onPrimary = Color(0xFF1F2710),
        primaryContainer = DarkOliveContainer,
        onPrimaryContainer = OnDarkOliveContainer,
        secondary = NightGoldSecondary,
        onSecondary = Color(0xFF2C210B),
        secondaryContainer = Color(0xFF3E341D),
        onSecondaryContainer = NightIvoryText,
        tertiary = Color(0xFFD0987D),
        onTertiary = Color(0xFF2B1810),
        background = MidnightBackground,
        onBackground = NightIvoryText,
        surface = DeepMossCard,
        onSurface = NightIvoryText,
        surfaceVariant = MidnightSurfaceVariant,
        onSurfaceVariant = NightMutedText,
        surfaceContainerLowest = Color(0xFF121410),
        surfaceContainerLow = DeepMossCard,
        surfaceContainer = DeepMossCard,
        surfaceContainerHigh = MidnightSurfaceVariant,
        outline = NightMutedText.copy(alpha = 0.45f),
        outlineVariant = NightBorder,
        error = ErrorCoralDark,
        onError = Color(0xFF3A0D0B)
    )
}

private fun extendedColorsFor(preset: AreeThemePreset): AreeExtendedColors = when (preset) {
    AreeThemePreset.WARM_SAND -> AreeExtendedColors(
        cardBorder = SandBorder,
        goldAccent = WarmGoldSecondary,
        badgeSurface = OliveContainer,
        heroTint = WarmSandBackground,
        activeDot = OlivePrimary,
        isDark = false
    )
    AreeThemePreset.SAGE_GARDEN -> AreeExtendedColors(
        cardBorder = SageBorder,
        goldAccent = SageGoldSecondary,
        badgeSurface = ForestContainer,
        heroTint = SageBackground,
        activeDot = DeepForestPrimary,
        isDark = false
    )
    AreeThemePreset.TERRACOTTA_SUN -> AreeExtendedColors(
        cardBorder = ParchmentBorder,
        goldAccent = AmberSecondary,
        badgeSurface = TerracottaContainer,
        heroTint = ParchmentBackground,
        activeDot = TerracottaPrimary,
        isDark = false
    )
    AreeThemePreset.MIDNIGHT_OLIVE -> AreeExtendedColors(
        cardBorder = NightBorder,
        goldAccent = NightGoldSecondary,
        badgeSurface = DarkOliveContainer,
        heroTint = MidnightBackground,
        activeDot = SageGlowPrimary,
        isDark = true
    )
}

@Composable
fun AreeTheme(
    themePreset: AreeThemePreset = AreeThemePreset.WARM_SAND,
    content: @Composable () -> Unit
) {
    val targetScheme = rawColorSchemeFor(themePreset)
    val targetExtended = extendedColorsFor(themePreset)
    val animSpec = tween<Color>(durationMillis = 360)

    val animatedScheme = targetScheme.copy(
        primary = animateColorAsState(targetScheme.primary, animSpec, label = "primary").value,
        onPrimary = animateColorAsState(targetScheme.onPrimary, animSpec, label = "onPrimary").value,
        primaryContainer = animateColorAsState(targetScheme.primaryContainer, animSpec, label = "primaryContainer").value,
        onPrimaryContainer = animateColorAsState(targetScheme.onPrimaryContainer, animSpec, label = "onPrimaryContainer").value,
        secondary = animateColorAsState(targetScheme.secondary, animSpec, label = "secondary").value,
        secondaryContainer = animateColorAsState(targetScheme.secondaryContainer, animSpec, label = "secondaryContainer").value,
        background = animateColorAsState(targetScheme.background, animSpec, label = "background").value,
        onBackground = animateColorAsState(targetScheme.onBackground, animSpec, label = "onBackground").value,
        surface = animateColorAsState(targetScheme.surface, animSpec, label = "surface").value,
        onSurface = animateColorAsState(targetScheme.onSurface, animSpec, label = "onSurface").value,
        surfaceVariant = animateColorAsState(targetScheme.surfaceVariant, animSpec, label = "surfaceVariant").value,
        onSurfaceVariant = animateColorAsState(targetScheme.onSurfaceVariant, animSpec, label = "onSurfaceVariant").value,
        outlineVariant = animateColorAsState(targetScheme.outlineVariant, animSpec, label = "outlineVariant").value
    )

    val animatedExtended = AreeExtendedColors(
        cardBorder = animateColorAsState(targetExtended.cardBorder, animSpec, label = "cardBorder").value,
        goldAccent = animateColorAsState(targetExtended.goldAccent, animSpec, label = "goldAccent").value,
        badgeSurface = animateColorAsState(targetExtended.badgeSurface, animSpec, label = "badgeSurface").value,
        heroTint = animateColorAsState(targetExtended.heroTint, animSpec, label = "heroTint").value,
        activeDot = animateColorAsState(targetExtended.activeDot, animSpec, label = "activeDot").value,
        isDark = targetExtended.isDark
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars =
                    !themePreset.isDark
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars =
                    !themePreset.isDark
            }
        }
    }

    CompositionLocalProvider(LocalAreeColors provides animatedExtended) {
        MaterialTheme(
            colorScheme = animatedScheme,
            typography = AreeTypography,
            shapes = AreeShapes,
            content = content
        )
    }
}
