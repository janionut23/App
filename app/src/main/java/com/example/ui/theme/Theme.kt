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

private val LightColorScheme = lightColorScheme(
    primary = CivicNavy,
    onPrimary = Color.White,
    primaryContainer = CivicNavyContainer,
    onPrimaryContainer = CivicNavy,
    secondary = SupportTeal,
    onSecondary = Color.White,
    secondaryContainer = SupportTealContainer,
    onSecondaryContainer = SupportTeal,
    tertiary = SignalCrimson,
    onTertiary = Color.White,
    tertiaryContainer = SignalCrimsonContainer,
    onTertiaryContainer = SignalCrimson,
    background = WarmAlabaster,
    onBackground = InkDark,
    surface = PureSurface,
    onSurface = InkDark,
    surfaceVariant = SoftStone,
    onSurfaceVariant = InkMuted,
    outline = StoneOutline,
    outlineVariant = StoneOutlineVariant,
    error = SignalCrimson,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = CivicNavyDarkPrimary,
    onPrimary = Color(0xFF0A192F),
    primaryContainer = CivicNavyDarkContainer,
    onPrimaryContainer = CivicNavyContainer,
    secondary = SupportTealDark,
    onSecondary = Color(0xFF00363C),
    secondaryContainer = SupportTealDarkContainer,
    onSecondaryContainer = SupportTealContainer,
    tertiary = SignalCrimsonDark,
    onTertiary = Color(0xFF5F0F0F),
    tertiaryContainer = SignalCrimsonDarkContainer,
    onTertiaryContainer = SignalCrimsonContainer,
    background = SlateNight,
    onBackground = MistText,
    surface = SlateCard,
    onSurface = MistText,
    surfaceVariant = SlateElevated,
    onSurfaceVariant = MistMuted,
    outline = SlateOutline,
    outlineVariant = SlateOutlineVariant,
    error = SignalCrimsonDark,
    onError = Color(0xFF5F0F0F)
)

val BeaconShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BeaconLineTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BeaconTypography,
        shapes = BeaconShapes,
        content = content
    )
}
