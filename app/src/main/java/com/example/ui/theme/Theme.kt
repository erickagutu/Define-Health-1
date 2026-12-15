package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = SageContainer,
    onPrimaryContainer = SageOnContainer,
    secondary = TerracottaSecondary,
    onSecondary = TerracottaOnSecondary,
    secondaryContainer = PeachContainer,
    onSecondaryContainer = PeachOnContainer,
    tertiary = SlateTealTertiary,
    onTertiary = EmeraldOnPrimary,
    tertiaryContainer = SlateTealContainer,
    onTertiaryContainer = SlateTealOnContainer,
    background = AlabasterBackground,
    onBackground = DeepPineOnBackground,
    surface = CrispWhiteSurface,
    onSurface = DeepPineOnBackground,
    surfaceVariant = SoftSageSurfaceVariant,
    onSurfaceVariant = MutedSlateOnSurfaceVariant,
    outline = SubtleSageOutline,
    error = WellnessError,
    onError = EmeraldOnPrimary
)

private val DarkColorScheme = darkColorScheme(
    primary = LuminousMintPrimary,
    onPrimary = LuminousMintOnPrimary,
    primaryContainer = DarkSageContainer,
    onPrimaryContainer = SageContainer,
    secondary = DarkTerracotta,
    onSecondary = PeachOnContainer,
    secondaryContainer = PeachOnContainer,
    onSecondaryContainer = PeachContainer,
    tertiary = SlateTealContainer,
    onTertiary = SlateTealOnContainer,
    background = DarkPineBackground,
    onBackground = DarkOnSurface,
    surface = DarkPineSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkPineSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkSageContainer,
    error = DarkTerracotta,
    onError = PeachOnContainer
)

private val DefineHealthShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DefineHealthTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = DefineHealthShapes,
        content = content
    )
}
