package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AnatomyDarkColorScheme = darkColorScheme(
    primary = AtlasCyan,
    onPrimary = AtlasObsidian,
    primaryContainer = AtlasCyanContainer,
    onPrimaryContainer = AtlasCyan,
    secondary = AtlasCellTeal,
    onSecondary = AtlasObsidian,
    secondaryContainer = ColorTokens.TealContainer,
    onSecondaryContainer = AtlasCellTeal,
    tertiary = AtlasOrganCoral,
    onTertiary = AtlasObsidian,
    tertiaryContainer = ColorTokens.CoralContainer,
    onTertiaryContainer = AtlasOrganCoral,
    background = AtlasObsidian,
    onBackground = AtlasTextPrimary,
    surface = AtlasSlateDeep,
    onSurface = AtlasTextPrimary,
    surfaceVariant = AtlasSurface,
    onSurfaceVariant = AtlasTextSecondary,
    surfaceContainerLowest = AtlasObsidian,
    surfaceContainerLow = AtlasSlateDeep,
    surfaceContainer = AtlasSurface,
    surfaceContainerHigh = AtlasSurfaceElevated,
    surfaceContainerHighest = ColorTokens.SurfaceHighest,
    outline = AtlasGlassBorder,
    outlineVariant = ColorTokens.OutlineSubtle,
    error = AtlasError,
    onError = AtlasObsidian,
    errorContainer = AtlasErrorContainer,
    onErrorContainer = AtlasError
)

private object ColorTokens {
    val TealContainer = androidx.compose.ui.graphics.Color(0xFF0E3A38)
    val CoralContainer = androidx.compose.ui.graphics.Color(0xFF421D24)
    val SurfaceHighest = androidx.compose.ui.graphics.Color(0xFF243952)
    val OutlineSubtle = androidx.compose.ui.graphics.Color(0x2294A3B8)
}

private val AnatomyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun Anatomy3DTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AnatomyDarkColorScheme,
        typography = AnatomyTypography,
        shapes = AnatomyShapes,
        content = content
    )
}
