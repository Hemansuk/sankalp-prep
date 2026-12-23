package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SankalpLightColorScheme = lightColorScheme(
    primary = MidnightInk,
    onPrimary = Color.White,
    primaryContainer = MidnightInkContainer,
    onPrimaryContainer = OnMidnightInkContainer,
    secondary = SaffronGold,
    onSecondary = Color.White,
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = OnSaffronContainer,
    tertiary = SlateTeal,
    onTertiary = Color.White,
    tertiaryContainer = SlateTealContainer,
    onTertiaryContainer = OnSlateTealContainer,
    background = ParchmentBg,
    onBackground = InkOnLight,
    surface = ParchmentSurface,
    onSurface = InkOnLight,
    surfaceVariant = ParchmentSurfaceContainer,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = ParchmentSurface,
    surfaceContainerLow = ParchmentSurfaceLow,
    surfaceContainer = ParchmentSurfaceContainer,
    surfaceContainerHigh = ParchmentSurfaceHigh,
    surfaceContainerHighest = ParchmentOutlineVariant,
    outline = ParchmentOutline,
    outlineVariant = ParchmentOutlineVariant,
    error = CrimsonWeak,
    onError = Color.White,
    errorContainer = CrimsonWeakContainer,
    onErrorContainer = CrimsonWeak
)

private val SankalpDarkColorScheme = darkColorScheme(
    primary = DarkGoldPrimary,
    onPrimary = DarkOnGoldPrimary,
    primaryContainer = DarkGoldContainer,
    onPrimaryContainer = DarkOnGoldContainer,
    secondary = SaffronGoldBright,
    onSecondary = DarkOnGoldPrimary,
    secondaryContainer = Color(0xFF3E2908),
    onSecondaryContainer = DarkOnGoldContainer,
    tertiary = DarkTealTertiary,
    onTertiary = DarkOnTeal,
    tertiaryContainer = DarkTealContainer,
    onTertiaryContainer = Color(0xFFA7F3EB),
    background = DarkBg,
    onBackground = DarkIvoryText,
    surface = DarkSurface,
    onSurface = DarkIvoryText,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkMutedText,
    surfaceContainerLowest = DarkBg,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceHigh,
    surfaceContainerHigh = Color(0xFF253257),
    surfaceContainerHighest = Color(0xFF2F3E68),
    outline = DarkOutline,
    outlineVariant = Color(0xFF263252),
    error = Color(0xFFFB7185),
    onError = Color(0xFF4C0519),
    errorContainer = Color(0xFF5D1325),
    onErrorContainer = Color(0xFFFFD9DE)
)

val SankalpShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SankalpPrepTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SankalpDarkColorScheme else SankalpLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = SankalpShapes,
        content = content
    )
}
