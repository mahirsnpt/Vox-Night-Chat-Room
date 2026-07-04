package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val VoxColorScheme = darkColorScheme(
    primary = PrimaryNeonPink,
    onPrimary = OnBackground,
    primaryContainer = PrimaryNeonPink,
    onPrimaryContainer = OnBackground,
    secondary = SecondaryNeonPurple,
    onSecondary = OnBackground,
    secondaryContainer = SurfaceContainer,
    onSecondaryContainer = OnBackground,
    tertiary = TertiaryCyan,
    onTertiary = OnBackground,
    background = DarkBackground,
    onBackground = OnBackground,
    surface = DarkSurface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceContainer,
    onSurfaceVariant = OnSurfaceVariant,
    outline = OutlineColor,
    errorContainer = ErrorContainerColor,
    onErrorContainer = OnErrorContainerColor
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VoxColorScheme,
        typography = Typography,
        content = content
    )
}
