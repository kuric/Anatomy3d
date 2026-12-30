package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

data class AtlasPalette(
    val obsidian: Color,
    val slateDeep: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceHighest: Color,
    val glass: Color,
    val glassBorder: Color,
    val outlineSubtle: Color,
    val cyan: Color,
    val cyanDim: Color,
    val cyanContainer: Color,
    val boneIvory: Color,
    val muscleCrimson: Color,
    val connectivePearl: Color,
    val organCoral: Color,
    val organAmber: Color,
    val cellTeal: Color,
    val cellTealContainer: Color,
    val coralContainer: Color,
    val cellViolet: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val success: Color,
    val successContainer: Color,
    val error: Color,
    val errorContainer: Color,
    val warning: Color
)

// Surgical Scientific Atlas — Dark Palette
val DarkAtlasPalette = AtlasPalette(
    obsidian = Color(0xFF0A1018),
    slateDeep = Color(0xFF101926),
    surface = Color(0xFF152233),
    surfaceElevated = Color(0xFF1C2D42),
    surfaceHighest = Color(0xFF243952),
    glass = Color(0xD9101A28),
    glassBorder = Color(0x3894A3B8),
    outlineSubtle = Color(0x2294A3B8),
    cyan = Color(0xFF38BDF8),
    cyanDim = Color(0xFF0284C7),
    cyanContainer = Color(0xFF0C344E),
    boneIvory = Color(0xFFF0E8D8),
    muscleCrimson = Color(0xFFC95E63),
    connectivePearl = Color(0xFF7EC8E3),
    organCoral = Color(0xFFE06D77),
    organAmber = Color(0xFFF5B76E),
    cellTeal = Color(0xFF2DD4BF),
    cellTealContainer = Color(0xFF0E3A38),
    coralContainer = Color(0xFF421D24),
    cellViolet = Color(0xFFA78BFA),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFF94A3B8),
    textMuted = Color(0xFF64748B),
    success = Color(0xFF34D399),
    successContainer = Color(0xFF0B3B2E),
    error = Color(0xFFF87171),
    errorContainer = Color(0xFF451A1E),
    warning = Color(0xFFFBBF24)
)

// Medical Museum Porcelain — Light Palette
val LightAtlasPalette = AtlasPalette(
    obsidian = Color(0xFFF3F6FA),
    slateDeep = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFE6EEF6),
    surfaceHighest = Color(0xFFD7E3F0),
    glass = Color(0xEBFFFFFF),
    glassBorder = Color(0x33334155),
    outlineSubtle = Color(0x22334155),
    cyan = Color(0xFF0369A1),
    cyanDim = Color(0xFF075985),
    cyanContainer = Color(0xFFE0F2FE),
    boneIvory = Color(0xFF8F6B36),
    muscleCrimson = Color(0xFFB83B44),
    connectivePearl = Color(0xFF0E7490),
    organCoral = Color(0xFFBE3455),
    organAmber = Color(0xFFB45309),
    cellTeal = Color(0xFF0F766E),
    cellTealContainer = Color(0xFFCCFBF1),
    coralContainer = Color(0xFFFFE4E6),
    cellViolet = Color(0xFF6D28D9),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    textMuted = Color(0xFF64748B),
    success = Color(0xFF059669),
    successContainer = Color(0xFFD1FAE5),
    error = Color(0xFFDC2626),
    errorContainer = Color(0xFFFEE2E2),
    warning = Color(0xFFB45309)
)

var activeAtlasPalette: AtlasPalette by mutableStateOf(DarkAtlasPalette)
    internal set

// Reactive semantic tokens — reading them inside Compose automatically updates on theme switch
val AtlasObsidian: Color get() = activeAtlasPalette.obsidian
val AtlasSlateDeep: Color get() = activeAtlasPalette.slateDeep
val AtlasSurface: Color get() = activeAtlasPalette.surface
val AtlasSurfaceElevated: Color get() = activeAtlasPalette.surfaceElevated
val AtlasGlass: Color get() = activeAtlasPalette.glass
val AtlasGlassBorder: Color get() = activeAtlasPalette.glassBorder

val AtlasCyan: Color get() = activeAtlasPalette.cyan
val AtlasCyanDim: Color get() = activeAtlasPalette.cyanDim
val AtlasCyanContainer: Color get() = activeAtlasPalette.cyanContainer

val AtlasBoneIvory: Color get() = activeAtlasPalette.boneIvory
val AtlasMuscleCrimson: Color get() = activeAtlasPalette.muscleCrimson
val AtlasConnectivePearl: Color get() = activeAtlasPalette.connectivePearl
val AtlasOrganCoral: Color get() = activeAtlasPalette.organCoral
val AtlasOrganAmber: Color get() = activeAtlasPalette.organAmber
val AtlasCellTeal: Color get() = activeAtlasPalette.cellTeal
val AtlasCellViolet: Color get() = activeAtlasPalette.cellViolet

val AtlasTextPrimary: Color get() = activeAtlasPalette.textPrimary
val AtlasTextSecondary: Color get() = activeAtlasPalette.textSecondary
val AtlasTextMuted: Color get() = activeAtlasPalette.textMuted

val AtlasSuccess: Color get() = activeAtlasPalette.success
val AtlasSuccessContainer: Color get() = activeAtlasPalette.successContainer
val AtlasError: Color get() = activeAtlasPalette.error
val AtlasErrorContainer: Color get() = activeAtlasPalette.errorContainer
val AtlasWarning: Color get() = activeAtlasPalette.warning
