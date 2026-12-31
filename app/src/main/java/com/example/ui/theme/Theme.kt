package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val IronRankColorScheme = darkColorScheme(
    primary = VoltLime,
    onPrimary = OnVoltLime,
    primaryContainer = VoltContainer,
    onPrimaryContainer = VoltLime,
    secondary = HydroCyan,
    onSecondary = OnHydroCyan,
    secondaryContainer = HydroContainer,
    onSecondaryContainer = HydroCyan,
    tertiary = AmberProtein,
    onTertiary = OnAmberProtein,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberProtein,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceHigh,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    surfaceContainerHighest = ObsidianOutline,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineVariant,
    error = ErrorCoral,
    onError = ObsidianBg,
    errorContainer = ErrorContainer,
    onErrorContainer = ErrorCoral,
)

private val IronRankShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun IronRankTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = IronRankColorScheme,
        typography = IronRankTypography,
        shapes = IronRankShapes,
        content = content
    )
}
