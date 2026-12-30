package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalIsDarkTheme = staticCompositionLocalOf { true }
val LocalOnToggleTheme = staticCompositionLocalOf<() -> Unit> { {} }

private val AnatomyDarkColorScheme = darkColorScheme(
    primary = DarkAtlasPalette.cyan,
    onPrimary = DarkAtlasPalette.obsidian,
    primaryContainer = DarkAtlasPalette.cyanContainer,
    onPrimaryContainer = DarkAtlasPalette.cyan,
    secondary = DarkAtlasPalette.cellTeal,
    onSecondary = DarkAtlasPalette.obsidian,
    secondaryContainer = DarkAtlasPalette.cellTealContainer,
    onSecondaryContainer = DarkAtlasPalette.cellTeal,
    tertiary = DarkAtlasPalette.organCoral,
    onTertiary = DarkAtlasPalette.obsidian,
    tertiaryContainer = DarkAtlasPalette.coralContainer,
    onTertiaryContainer = DarkAtlasPalette.organCoral,
    background = DarkAtlasPalette.obsidian,
    onBackground = DarkAtlasPalette.textPrimary,
    surface = DarkAtlasPalette.slateDeep,
    onSurface = DarkAtlasPalette.textPrimary,
    surfaceVariant = DarkAtlasPalette.surface,
    onSurfaceVariant = DarkAtlasPalette.textSecondary,
    surfaceContainerLowest = DarkAtlasPalette.obsidian,
    surfaceContainerLow = DarkAtlasPalette.slateDeep,
    surfaceContainer = DarkAtlasPalette.surface,
    surfaceContainerHigh = DarkAtlasPalette.surfaceElevated,
    surfaceContainerHighest = DarkAtlasPalette.surfaceHighest,
    outline = DarkAtlasPalette.glassBorder,
    outlineVariant = DarkAtlasPalette.outlineSubtle,
    error = DarkAtlasPalette.error,
    onError = DarkAtlasPalette.obsidian,
    errorContainer = DarkAtlasPalette.errorContainer,
    onErrorContainer = DarkAtlasPalette.error
)

private val AnatomyLightColorScheme = lightColorScheme(
    primary = LightAtlasPalette.cyan,
    onPrimary = LightAtlasPalette.obsidian,
    primaryContainer = LightAtlasPalette.cyanContainer,
    onPrimaryContainer = LightAtlasPalette.cyan,
    secondary = LightAtlasPalette.cellTeal,
    onSecondary = LightAtlasPalette.slateDeep,
    secondaryContainer = LightAtlasPalette.cellTealContainer,
    onSecondaryContainer = LightAtlasPalette.cellTeal,
    tertiary = LightAtlasPalette.organCoral,
    onTertiary = LightAtlasPalette.slateDeep,
    tertiaryContainer = LightAtlasPalette.coralContainer,
    onTertiaryContainer = LightAtlasPalette.organCoral,
    background = LightAtlasPalette.obsidian,
    onBackground = LightAtlasPalette.textPrimary,
    surface = LightAtlasPalette.slateDeep,
    onSurface = LightAtlasPalette.textPrimary,
    surfaceVariant = LightAtlasPalette.surface,
    onSurfaceVariant = LightAtlasPalette.textSecondary,
    surfaceContainerLowest = LightAtlasPalette.slateDeep,
    surfaceContainerLow = LightAtlasPalette.obsidian,
    surfaceContainer = LightAtlasPalette.surface,
    surfaceContainerHigh = LightAtlasPalette.surfaceElevated,
    surfaceContainerHighest = LightAtlasPalette.surfaceHighest,
    outline = LightAtlasPalette.glassBorder,
    outlineVariant = LightAtlasPalette.outlineSubtle,
    error = LightAtlasPalette.error,
    onError = LightAtlasPalette.slateDeep,
    errorContainer = LightAtlasPalette.errorContainer,
    onErrorContainer = LightAtlasPalette.error
)

private val AnatomyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun Anatomy3DTheme(
    darkTheme: Boolean = true,
    onToggleTheme: () -> Unit = {},
    content: @Composable () -> Unit
) {
    activeAtlasPalette = if (darkTheme) DarkAtlasPalette else LightAtlasPalette
    CompositionLocalProvider(
        LocalIsDarkTheme provides darkTheme,
        LocalOnToggleTheme provides onToggleTheme
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) AnatomyDarkColorScheme else AnatomyLightColorScheme,
            typography = AnatomyTypography,
            shapes = AnatomyShapes,
            content = content
        )
    }
}
