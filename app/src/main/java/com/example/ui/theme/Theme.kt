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
    primary = VioletPrimary,
    onPrimary = TextLight,
    primaryContainer = VioletSoft,
    onPrimaryContainer = InkDark,
    secondary = MintAccent,
    onSecondary = MidnightDeep,
    secondaryContainer = MintSoft,
    onSecondaryContainer = InkDark,
    tertiary = CoralPop,
    onTertiary = TextLight,
    tertiaryContainer = CoralSoft,
    onTertiaryContainer = CoralPop,
    background = MidnightBase,
    onBackground = TextLight,
    surface = PorcelainCard,
    onSurface = InkDark,
    surfaceVariant = PorcelainMuted,
    onSurfaceVariant = InkMuted,
    outline = PorcelainBorder,
    error = CoralPop,
    onError = TextLight
)

private val VibeDarkColorScheme = darkColorScheme(
    primary = VioletBright,
    onPrimary = MidnightDeep,
    primaryContainer = MidnightSurface,
    onPrimaryContainer = TextLight,
    secondary = MintBright,
    onSecondary = MidnightDeep,
    tertiary = CoralPop,
    onTertiary = TextLight,
    background = MidnightDeep,
    onBackground = TextLight,
    surface = MidnightBase,
    onSurface = TextLight,
    surfaceVariant = MidnightSurface,
    onSurfaceVariant = TextMutedLight,
    outline = MidnightBorder,
    error = CoralPop,
    onError = TextLight
)

val VibeShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun VibeMatchTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) VibeDarkColorScheme else VibeLightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VibeTypography,
            shapes = VibeShapes,
            content = content
        )
    }
}
