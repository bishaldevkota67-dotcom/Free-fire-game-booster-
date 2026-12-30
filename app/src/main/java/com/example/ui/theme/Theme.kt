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
import com.example.data.model.ThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = NeonCrimson,
    onPrimary = Color.White,
    primaryContainer = CrimsonContainerDark,
    onPrimaryContainer = CrimsonGlow,
    secondary = EmberOrange,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF33190C),
    onSecondaryContainer = EmberOrange,
    tertiary = SignalEmerald,
    onTertiary = Color(0xFF002114),
    background = ObsidianVoid,
    onBackground = IceWhite,
    surface = ObsidianCard,
    onSurface = IceWhite,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = MistGrey,
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF1E222E),
    error = Color(0xFFFF4B5C),
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = RacingRed,
    onPrimary = Color.White,
    primaryContainer = RacingRedContainer,
    onPrimaryContainer = RacingRed,
    secondary = Color(0xFFD94A14),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFECE5),
    onSecondaryContainer = Color(0xFFB53B0C),
    tertiary = Color(0xFF008F5D),
    onTertiary = Color.White,
    background = TacticalCanvas,
    onBackground = InkBlack,
    surface = TacticalSurface,
    onSurface = InkBlack,
    surfaceVariant = TacticalElevated,
    onSurfaceVariant = InkMuted,
    outline = TacticalBorder,
    outlineVariant = Color(0xFFE4E7EE),
    error = Color(0xFFC62828),
    onError = Color.White
)

@Immutable
data class TurboAccentColors(
    val isDark: Boolean,
    val glowPrimary: Color,
    val cardBorder: Color,
    val accentBorder: Color,
    val optimal: Color,
    val warning: Color,
    val cyan: Color,
    val surfaceDeep: Color
)

val LocalTurboColors = staticCompositionLocalOf {
    TurboAccentColors(
        isDark = true,
        glowPrimary = NeonCrimson,
        cardBorder = ObsidianBorder,
        accentBorder = CrimsonBorder,
        optimal = SignalEmerald,
        warning = TurboGold,
        cyan = CyberCyan,
        surfaceDeep = ObsidianBase
    )
}

private val FFTurboShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FFTurboBoosterTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val accentColors = if (isDark) {
        TurboAccentColors(
            isDark = true,
            glowPrimary = NeonCrimson,
            cardBorder = ObsidianBorder,
            accentBorder = CrimsonBorder,
            optimal = SignalEmerald,
            warning = TurboGold,
            cyan = CyberCyan,
            surfaceDeep = ObsidianBase
        )
    } else {
        TurboAccentColors(
            isDark = false,
            glowPrimary = RacingRed,
            cardBorder = TacticalBorder,
            accentBorder = Color(0xFFFFB3C0),
            optimal = Color(0xFF008F5D),
            warning = Color(0xFFD97706),
            cyan = Color(0xFF0284C7),
            surfaceDeep = Color(0xFFECEEF3)
        )
    }

    CompositionLocalProvider(LocalTurboColors provides accentColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FFTurboTypography,
            shapes = FFTurboShapes,
            content = content
        )
    }
}
