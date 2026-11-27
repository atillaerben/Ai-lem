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

private val AilemLightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = PeachContainer,
    onPrimaryContainer = OnPeachContainer,
    secondary = SageSecondary,
    onSecondary = Color.White,
    secondaryContainer = SageContainer,
    onSecondaryContainer = OnSageContainer,
    tertiary = HoneyTertiary,
    onTertiary = Color.White,
    tertiaryContainer = HoneyContainer,
    onTertiaryContainer = OnHoneyContainer,
    background = CreamBackground,
    onBackground = EspressoInk,
    surface = PureCardSurface,
    onSurface = EspressoInk,
    surfaceVariant = WarmSurface,
    onSurfaceVariant = WarmMutedInk,
    surfaceContainerLow = WarmSurface,
    surfaceContainer = WarmSurface,
    surfaceContainerHigh = WarmSurfaceHigh,
    outline = SoftOutline,
    outlineVariant = Color(0xFFF0E4D8),
    error = Color(0xFFC94A4A),
    onError = Color.White,
    errorContainer = Color(0xFFFDE4E4),
    onErrorContainer = Color(0xFF5D1313)
)

private val AilemDarkColorScheme = darkColorScheme(
    primary = DarkTerracotta,
    onPrimary = Color(0xFF421507),
    primaryContainer = DarkPeachContainer,
    onPrimaryContainer = PeachContainer,
    secondary = DarkSage,
    onSecondary = Color(0xFF0A332A),
    secondaryContainer = DarkSageContainer,
    onSecondaryContainer = SageContainer,
    tertiary = DarkHoney,
    onTertiary = Color(0xFF3A2400),
    tertiaryContainer = DarkHoneyContainer,
    onTertiaryContainer = HoneyContainer,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkMutedInk,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceHigh,
    surfaceContainerHigh = Color(0xFF3D332D),
    outline = DarkOutline,
    outlineVariant = Color(0xFF3A302A)
)

val AilemShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AilemTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AilemDarkColorScheme else AilemLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AilemTypography,
        shapes = AilemShapes,
        content = content
    )
}
