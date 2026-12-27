package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AniDarkColorScheme = darkColorScheme(
    primary = AniCyanPrimary,
    onPrimary = AniMidnightBg,
    primaryContainer = AniCyanContainer,
    onPrimaryContainer = OnAniCyanContainer,
    secondary = AniGold,
    onSecondary = AniMidnightBg,
    secondaryContainer = AniGoldContainer,
    onSecondaryContainer = AniGoldGlow,
    tertiary = SubIndoGreen,
    onTertiary = AniMidnightBg,
    tertiaryContainer = SubIndoGreenContainer,
    onTertiaryContainer = SubIndoGreen,
    background = AniMidnightBg,
    onBackground = AniTextPrimary,
    surface = AniSurfaceDark,
    onSurface = AniTextPrimary,
    surfaceVariant = AniCardElevated,
    onSurfaceVariant = AniTextSecondary,
    surfaceContainerLowest = AniMidnightBg,
    surfaceContainerLow = AniSurfaceDark,
    surfaceContainer = AniCardElevated,
    surfaceContainerHigh = AniSurfaceHighest,
    surfaceContainerHighest = AniSurfaceHighest,
    outline = AniOutline,
    outlineVariant = AniOutline.copy(alpha = 0.6f),
    error = AniCrimson,
    onError = AniTextPrimary
)

val AniShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AniDonghuaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AniDarkColorScheme,
        typography = AniTypography, // Uses Cinzel for titles & Plus Jakarta Sans for clean reading
        shapes = AniShapes,
        content = content
    )
}
