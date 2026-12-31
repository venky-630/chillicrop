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
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = ChilliCrimson,
    onSecondary = Color.White,
    secondaryContainer = ChilliCrimsonContainer,
    onSecondaryContainer = OnChilliCrimsonContainer,
    tertiary = HydrationBlue,
    onTertiary = Color.White,
    tertiaryContainer = HydrationBlueContainer,
    onTertiaryContainer = OnHydrationBlueContainer,
    background = CanvasLightStart,
    onBackground = InkPrimary,
    surface = GlassCardFill,
    onSurface = InkPrimary,
    surfaceVariant = CanvasLightMid,
    onSurfaceVariant = InkSecondary,
    outline = GlassBorderMint,
    error = ChilliCrimson,
    onError = Color.White,
    errorContainer = ChilliCrimsonContainer,
    onErrorContainer = OnChilliCrimsonContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldDarkPrimary,
    onPrimary = EmeraldDeep,
    primaryContainer = EmeraldDarkContainer,
    onPrimaryContainer = EmeraldContainer,
    secondary = Color(0xFFF97066),
    onSecondary = Color(0xFF450A0A),
    secondaryContainer = Color(0xFF55160C),
    onSecondaryContainer = ChilliCrimsonContainer,
    tertiary = Color(0xFF38BDF8),
    onTertiary = Color(0xFF082F49),
    background = CanvasDarkBg,
    onBackground = InkDarkPrimary,
    surface = CanvasDarkSurface,
    onSurface = InkDarkPrimary,
    surfaceVariant = Color(0xFF143022),
    onSurfaceVariant = InkDarkSecondary,
    outline = Color(0x474ADE80),
    error = Color(0xFFF97066),
    onError = Color(0xFF450A0A)
)

val ChilliGuardShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ChilliGuardTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme && isSystemInDarkTheme()) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ChilliGuardTypography,
        shapes = ChilliGuardShapes,
        content = content
    )
}
