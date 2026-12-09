package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val VibeLightColorScheme = lightColorScheme(
    primary = EmeraldVibrant,
    onPrimary = WarmOffWhite,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = ForestDark,
    secondary = ForestDark,
    onSecondary = WarmOffWhite,
    secondaryContainer = ForestElevated,
    onSecondaryContainer = TextOnDark,
    tertiary = CoralContrast,
    onTertiary = WarmOffWhite,
    tertiaryContainer = CoralSoft,
    onTertiaryContainer = CoralContrast,
    background = ForestDark,
    onBackground = TextOnDark,
    surface = WarmOffWhite,
    onSurface = InkPrimary,
    surfaceVariant = WarmSandMuted,
    onSurfaceVariant = InkSecondary,
    outline = WarmBorder,
    error = CoralContrast,
    onError = WarmOffWhite
)

private val VibeDarkColorScheme = darkColorScheme(
    primary = EmeraldBright,
    onPrimary = ForestDeep,
    primaryContainer = ForestElevated,
    onPrimaryContainer = TextOnDark,
    secondary = EmeraldVibrant,
    onSecondary = TextOnDark,
    tertiary = CoralContrast,
    onTertiary = WarmOffWhite,
    background = ForestDeep,
    onBackground = TextOnDark,
    surface = ForestDark,
    onSurface = TextOnDark,
    surfaceVariant = ForestElevated,
    onSurfaceVariant = TextMutedOnDark,
    outline = ForestElevated,
    error = CoralContrast,
    onError = WarmOffWhite
)

val VibeShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun VibeMatchTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) VibeDarkColorScheme else VibeLightColorScheme

    // Enforce RTL layout direction for Arabic native experience
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VibeTypography,
            shapes = VibeShapes,
            content = content
        )
    }
}
