package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnatomyCategory
import com.example.data.AnatomyPart
import com.example.data.AnatomyRepository
import com.example.data.InteractionTool
import com.example.data.LayerMode
import com.example.gl.AnatomyGLView
import com.example.gl.BoneLabelRegistry
import com.example.ui.AtlasUiState
import com.example.ui.components.AtlasArtwork
import com.example.ui.components.CategoryBadge
import com.example.ui.components.GlassSurface
import com.example.ui.theme.AtlasBoneIvory
import com.example.ui.theme.AtlasCellTeal
import com.example.ui.theme.AtlasConnectivePearl
import com.example.ui.theme.AtlasCyan
import com.example.ui.theme.AtlasGlass
import com.example.ui.theme.AtlasGlassBorder
import com.example.ui.theme.AtlasMuscleCrimson
import com.example.ui.theme.AtlasObsidian
import com.example.ui.theme.AtlasOrganCoral
import com.example.ui.theme.AtlasSurfaceElevated
import com.example.ui.theme.AtlasTextPrimary
import com.example.ui.theme.AtlasTextSecondary

@Composable
fun Atlas3DScreen(
    state: AtlasUiState,
    onSetLayer: (LayerMode) -> Unit,
    onSetTool: (InteractionTool) -> Unit,
    onSetXrayAlpha: (Float) -> Unit,
    onSetMuscleAlpha: (Float) -> Unit,
    onSetConnectiveAlpha: (Float) -> Unit,
    onSetOrgansAlpha: (Float) -> Unit,
    onToggleSkeleton: () -> Unit,
    onToggleMuscles: () -> Unit,
    onToggleConnective: () -> Unit,
    onToggleOrgans: () -> Unit,
    onToggleLayersPanel: (Boolean?) -> Unit,
    onToggleOrganIsolation: (String) -> Unit,
    onIsolateOrganGroup: (Set<String>, String) -> Unit,
    onClearOrganIsolation: () -> Unit,
    onIsolateSelectedOrgan: () -> Unit,
    onToggleAutoRotate: () -> Unit,
    onToggleBoneLabels: () -> Unit,
    onTogglePosterMode: () -> Unit,
    onToggleIsolate: () -> Unit,
    onPartSelected: (String?) -> Unit,
    onPartHovered: (String?) -> Unit,
    onPartDoubleTapped: (String) -> Unit,
    onZoomToSelected: () -> Unit,
    onZoomStep: (Boolean) -> Unit,
    onResetCamera: () -> Unit,
    onExpandDetail: (Boolean) -> Unit,
    onClearSelection: () -> Unit,
    onFocusRelatedPart: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.isLayersPanelOpen) {
        BackHandler { onToggleLayersPanel(false) }
    } else if (state.isDetailSheetExpanded) {
        BackHandler { onExpandDetail(false) }
    } else if (state.selectedPartId != null) {
        BackHandler { onClearSelection() }
    }

    val isPosterLight = state.lightPosterMode && state.layerMode != LayerMode.CELL
    val menuBg = if (isPosterLight) Color(0xFFF6EFE1) else AtlasSurfaceElevated
    val menuBorder = if (isPosterLight) Color(0xFFCBBBA2) else AtlasGlassBorder
    val dockBg = if (isPosterLight) Color(0xF0FFFDF7) else AtlasGlass
    val dockBorder = if (isPosterLight) Color(0xFF94836E) else AtlasGlassBorder

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(if (isPosterLight) Color(0xFFEDE3D1) else AtlasObsidian)
            .statusBarsPadding()
    ) {
        // 1. Dedicated Top Menu Bar (strictly above the 3D viewport)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("top_menu_bar"),
            color = menuBg,
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isPosterLight) Color(0xFF141B24) else AtlasTextPrimary
                            )
                            if (state.layerMode != LayerMode.CELL && state.showSkeleton) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isPosterLight) Color(0xFF1E3A5F).copy(alpha = 0.12f) else AtlasCyan.copy(alpha = 0.16f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isPosterLight) Color(0xFF1E3A5F).copy(alpha = 0.35f) else AtlasCyan.copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier.testTag("bone_count_badge")
                                ) {
                                    Text(
                                        text = "206 кісток",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isPosterLight) Color(0xFF1E3A5F) else AtlasCyan,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = when {
                                state.activeInteractionTitle != null -> state.activeInteractionTitle
                                state.hasActiveOrganIsolation -> "Ізольовано органів: ${state.isolatedOrganIds.size}"
                                state.layerMode == LayerMode.CELL -> stringResource(R.string.hint_cell_gesture)
                                state.showBoneLabels && state.showSkeleton -> stringResource(R.string.hint_latin_tap)
                                else -> stringResource(R.string.hint_gesture)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = when {
                                state.activeInteractionTitle != null || state.hasActiveOrganIsolation -> {
                                    if (isPosterLight) Color(0xFF0F766E) else AtlasCellTeal
                                }
                                isPosterLight -> Color(0xFF334155)
                                else -> AtlasTextSecondary
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Clear active interaction / organ isolation badge
                    if (state.activeInteractionTitle != null || state.hasActiveOrganIsolation) {
                        GlassSurface(
                            shape = CircleShape,
                            color = dockBg,
                            borderColor = dockBorder
                        ) {
                            IconButton(
                                onClick = {
                                    onClearOrganIsolation()
                                    onClearSelection()
                                },
                                modifier = Modifier.testTag("clear_interaction_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.action_show_all),
                                    tint = if (isPosterLight) Color(0xFF141B24) else AtlasTextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

            val chipBg = if (isPosterLight) Color(0xF5FFFDF8) else AtlasGlass
            val chipText = if (isPosterLight) Color(0xFF1E293B) else AtlasTextSecondary
            val chipBorder = if (isPosterLight) Color(0xFF94836E) else AtlasGlassBorder

            // Layer chips row: key poster controls (Layers, Latin, Poster) always come FIRST
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.layerMode != LayerMode.CELL) {
                    FilterChip(
                        selected = state.isLayersPanelOpen,
                        onClick = { onToggleLayersPanel(null) },
                        modifier = Modifier.testTag("open_layers_panel_chip"),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Layers,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.action_layers),
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = chipBg,
                            labelColor = if (isPosterLight) Color(0xFF0369A1) else AtlasCyan,
                            iconColor = if (isPosterLight) Color(0xFF0369A1) else AtlasCyan,
                            selectedContainerColor = if (isPosterLight) Color(0xFF0369A1) else AtlasCyan,
                            selectedLabelColor = if (isPosterLight) Color.White else AtlasObsidian,
                            selectedLeadingIconColor = if (isPosterLight) Color.White else AtlasObsidian
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = state.isLayersPanelOpen,
                            borderColor = if (isPosterLight) Color(0xFF0369A1).copy(alpha = 0.6f) else AtlasCyan.copy(alpha = 0.55f),
                            selectedBorderColor = if (isPosterLight) Color(0xFF0369A1) else AtlasCyan
                        )
                    )
                    FilterChip(
                        selected = state.showBoneLabels,
                        onClick = onToggleBoneLabels,
                        modifier = Modifier.testTag("toggle_latin_labels_chip"),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.TextFields,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.label_latin_pins),
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = chipBg,
                            labelColor = chipText,
                            iconColor = chipText,
                            selectedContainerColor = if (isPosterLight) Color(0xFF1E3A5F) else AtlasBoneIvory.copy(alpha = 0.28f),
                            selectedLabelColor = if (isPosterLight) Color.White else AtlasBoneIvory,
                            selectedLeadingIconColor = if (isPosterLight) Color.White else AtlasBoneIvory
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = state.showBoneLabels,
                            borderColor = chipBorder,
                            selectedBorderColor = if (isPosterLight) Color(0xFF1E3A5F) else AtlasBoneIvory.copy(alpha = 0.85f)
                        )
                    )
                    FilterChip(
                        selected = state.lightPosterMode,
                        onClick = onTogglePosterMode,
                        modifier = Modifier.testTag("toggle_poster_mode_chip"),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.LightMode,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.label_poster_mode),
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = chipBg,
                            labelColor = chipText,
                            iconColor = chipText,
                            selectedContainerColor = Color(0xFF8C5828),
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = state.lightPosterMode,
                            borderColor = chipBorder,
                            selectedBorderColor = Color(0xFF6E431B)
                        )
                    )
                    FilterChip(
                        selected = state.showMuscles,
                        onClick = onToggleMuscles,
                        modifier = Modifier.testTag("quick_toggle_muscles_chip"),
                        leadingIcon = {
                            Icon(
                                imageVector = if (state.showMuscles) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.layer_muscles),
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = chipBg,
                            labelColor = chipText,
                            iconColor = chipText,
                            selectedContainerColor = if (isPosterLight) Color(0xFF9F1239) else AtlasMuscleCrimson.copy(alpha = 0.28f),
                            selectedLabelColor = if (isPosterLight) Color.White else AtlasMuscleCrimson,
                            selectedLeadingIconColor = if (isPosterLight) Color.White else AtlasMuscleCrimson
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = state.showMuscles,
                            borderColor = chipBorder,
                            selectedBorderColor = if (isPosterLight) Color(0xFF881337) else AtlasMuscleCrimson.copy(alpha = 0.72f)
                        )
                    )
                    FilterChip(
                        selected = state.showConnective,
                        onClick = onToggleConnective,
                        modifier = Modifier.testTag("quick_toggle_connective_chip"),
                        leadingIcon = {
                            Icon(
                                imageVector = if (state.showConnective) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.layer_connective),
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = chipBg,
                            labelColor = chipText,
                            iconColor = chipText,
                            selectedContainerColor = if (isPosterLight) Color(0xFF0369A1) else AtlasConnectivePearl.copy(alpha = 0.24f),
                            selectedLabelColor = if (isPosterLight) Color.White else AtlasConnectivePearl,
                            selectedLeadingIconColor = if (isPosterLight) Color.White else AtlasConnectivePearl
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = state.showConnective,
                            borderColor = chipBorder,
                            selectedBorderColor = if (isPosterLight) Color(0xFF075985) else AtlasConnectivePearl.copy(alpha = 0.72f)
                        )
                    )
                }

                LayerChip(
                    label = stringResource(R.string.layer_all),
                    selected = state.layerMode == LayerMode.ALL && !state.hasActiveOrganIsolation,
                    lightMode = isPosterLight,
                    testTag = "layer_chip_all",
                    onClick = { onSetLayer(LayerMode.ALL) }
                )
                LayerChip(
                    label = stringResource(R.string.layer_skeleton),
                    selected = state.layerMode == LayerMode.SKELETON,
                    lightMode = isPosterLight,
                    testTag = "layer_chip_skeleton",
                    onClick = { onSetLayer(LayerMode.SKELETON) }
                )
                LayerChip(
                    label = stringResource(R.string.layer_organs),
                    selected = state.layerMode == LayerMode.ORGANS,
                    lightMode = isPosterLight,
                    testTag = "layer_chip_organs",
                    onClick = { onSetLayer(LayerMode.ORGANS) }
                )
                LayerChip(
                    label = stringResource(R.string.layer_cell),
                    selected = state.layerMode == LayerMode.CELL,
                    lightMode = isPosterLight,
                    testTag = "layer_chip_cell",
                    onClick = { onSetLayer(LayerMode.CELL) }
                )
            }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = menuBorder)

        // 2. Separate, Dedicated 3D Skeleton Viewport (strictly below the menu bar)
        val isPosterLightDock = isPosterLight
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clipToBounds()
                .testTag("atlas_3d_viewport_container")
        ) {
            AnatomyGLView(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("gl_anatomy_viewport"),
                layerMode = state.layerMode,
                toolMode = state.toolMode,
                boneXrayAlpha = state.boneXrayAlpha,
                showSkeleton = state.showSkeleton,
                showMuscles = state.showMuscles,
                showConnective = state.showConnective,
                showOrgans = state.showOrgans,
                muscleAlpha = state.muscleAlpha,
                connectiveAlpha = state.connectiveAlpha,
                organsAlpha = state.organsAlpha,
                isolatedOrganIds = state.isolatedOrganIds,
                selectedPartId = state.selectedPartId,
                hoveredPartId = state.hoveredPartId,
                highlightedPartIds = state.highlightedPartIds,
                isIsolated = state.isIsolated,
                autoRotate = state.autoRotate,
                showBoneLabels = state.showBoneLabels,
                lightPosterMode = state.lightPosterMode,
                cameraCommand = state.cameraCommand,
                onPartSelected = onPartSelected,
                onPartHovered = onPartHovered,
                onPartDoubleTapped = onPartDoubleTapped
            )

            // Instant Hover Tooltip Pill pinned cleanly inside top of 3D space
            androidx.compose.animation.AnimatedVisibility(
                visible = state.hoveredPart != null && state.hoveredPartId != state.selectedPartId,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                state.hoveredPart?.let { hovered ->
                    HoverTooltipBanner(part = hovered)
                }
            }

            // Active tool indicator pill when in Pan mode
            androidx.compose.animation.AnimatedVisibility(
                visible = state.toolMode == InteractionTool.PAN && state.selectedPart == null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = AtlasCyan.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, AtlasCyan.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "Режим руху (перетягування скелета)",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isPosterLightDock) Color(0xFF0369A1) else AtlasCyan,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            // Right-Edge 3D Control Dock (Rotate/Pan, Zoom +, Zoom -, Reset, Layers, Auto-rotate)
            GlassSurface(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp),
                shape = RoundedCornerShape(24.dp),
                color = dockBg,
                borderColor = dockBorder
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    ToolDockButton(
                        icon = if (state.toolMode == InteractionTool.ORBIT) Icons.Filled.RotateRight else Icons.Filled.OpenWith,
                        contentDescription = if (state.toolMode == InteractionTool.ORBIT) {
                            stringResource(R.string.mode_rotate)
                        } else {
                            stringResource(R.string.mode_pan)
                        },
                        active = state.toolMode == InteractionTool.PAN,
                        lightMode = isPosterLightDock,
                        testTag = "tool_toggle_button",
                        onClick = {
                            val next = if (state.toolMode == InteractionTool.ORBIT) InteractionTool.PAN else InteractionTool.ORBIT
                            onSetTool(next)
                        }
                    )
                    ToolDockButton(
                        icon = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.action_zoom_in),
                        lightMode = isPosterLightDock,
                        testTag = "zoom_in_button",
                        onClick = { onZoomStep(true) }
                    )
                    ToolDockButton(
                        icon = Icons.Filled.Remove,
                        contentDescription = stringResource(R.string.action_zoom_out),
                        lightMode = isPosterLightDock,
                        testTag = "zoom_out_button",
                        onClick = { onZoomStep(false) }
                    )
                    ToolDockButton(
                        icon = Icons.Filled.CenterFocusStrong,
                        contentDescription = stringResource(R.string.action_reset_view),
                        lightMode = isPosterLightDock,
                        testTag = "reset_camera_button",
                        onClick = onResetCamera
                    )
                    ToolDockButton(
                        icon = Icons.Filled.Layers,
                        contentDescription = stringResource(R.string.action_layers),
                        active = state.isLayersPanelOpen,
                        lightMode = isPosterLightDock,
                        testTag = "dock_layers_button",
                        onClick = { onToggleLayersPanel(null) }
                    )
                    ToolDockButton(
                        icon = Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.action_auto_rotate),
                        active = state.autoRotate,
                        lightMode = isPosterLightDock,
                        testTag = "auto_rotate_button",
                        onClick = onToggleAutoRotate
                    )
                }
            }
        }

        // 3. Bottom Docked Zone (strictly below the 3D viewport — never covers feet!)
        val hasBottomPanel = (state.isLayersPanelOpen && state.layerMode != LayerMode.CELL) ||
            (!state.isLayersPanelOpen && state.selectedPart != null) ||
            (!state.isLayersPanelOpen && state.selectedPart == null && state.showSkeleton && state.layerMode != LayerMode.CELL)

        if (hasBottomPanel) {
            HorizontalDivider(thickness = 1.dp, color = menuBorder)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = menuBg
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Bone X-ray transparency slider (when both panel & detail sheet are closed)
                    AnimatedVisibility(
                        visible = !state.isLayersPanelOpen && state.selectedPart == null && state.showSkeleton && state.layerMode != LayerMode.CELL,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Visibility,
                                contentDescription = null,
                                tint = if (isPosterLightDock) Color(0xFF6E431B) else AtlasBoneIvory,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.label_xray),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isPosterLightDock) Color(0xFF1E293B) else AtlasTextSecondary
                            )
                            Slider(
                                value = state.boneXrayAlpha,
                                onValueChange = onSetXrayAlpha,
                                valueRange = 0.14f..1.0f,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("xray_slider"),
                                colors = SliderDefaults.colors(
                                    thumbColor = if (isPosterLightDock) Color(0xFF0284C7) else AtlasCyan,
                                    activeTrackColor = if (isPosterLightDock) Color(0xFF0284C7) else AtlasCyan,
                                    inactiveTrackColor = if (isPosterLightDock) Color(0xFFD6CBB8) else AtlasGlassBorder
                                )
                            )
                        }
                    }

                    // Layered 3D Controls & Organ Isolation Panel
                    AnimatedVisibility(
                        visible = state.isLayersPanelOpen && state.layerMode != LayerMode.CELL,
                        enter = slideInVertically { it / 2 } + fadeIn(),
                        exit = slideOutVertically { it / 2 } + fadeOut()
                    ) {
                        LayersPanelSheet(
                            state = state,
                            onToggleSkeleton = onToggleSkeleton,
                            onToggleMuscles = onToggleMuscles,
                            onToggleConnective = onToggleConnective,
                            onToggleOrgans = onToggleOrgans,
                            onSetSkeletonAlpha = onSetXrayAlpha,
                            onSetMuscleAlpha = onSetMuscleAlpha,
                            onSetConnectiveAlpha = onSetConnectiveAlpha,
                            onSetOrgansAlpha = onSetOrgansAlpha,
                            onToggleOrganIsolation = onToggleOrganIsolation,
                            onIsolateGroup = onIsolateOrganGroup,
                            onClearOrganIsolation = onClearOrganIsolation,
                            onClose = { onToggleLayersPanel(false) }
                        )
                    }

                    // Selected Bone / Muscle / Organ / Cell Organelle Card
                    AnimatedVisibility(
                        visible = !state.isLayersPanelOpen && state.selectedPart != null,
                        enter = slideInVertically { it / 2 } + fadeIn(),
                        exit = slideOutVertically { it / 2 } + fadeOut()
                    ) {
                        state.selectedPart?.let { part ->
                            SelectedPartSheet(
                                part = part,
                                isIsolated = state.isIsolated || state.isolatedOrganIds == setOf(part.id),
                                expanded = state.isDetailSheetExpanded,
                                onToggleExpand = { onExpandDetail(!state.isDetailSheetExpanded) },
                                onZoomFocus = onZoomToSelected,
                                onToggleIsolate = {
                                    if (part.category == AnatomyCategory.ORGAN) {
                                        onIsolateSelectedOrgan()
                                    } else {
                                        onToggleIsolate()
                                    }
                                },
                                onClose = onClearSelection,
                                onSelectRelated = onFocusRelatedPart
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LayerChip(
    label: String,
    selected: Boolean,
    lightMode: Boolean = false,
    testTag: String,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.testTag(testTag),
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = if (lightMode) Color(0xF5FFFDF8) else AtlasGlass,
            labelColor = if (lightMode) Color(0xFF1E293B) else AtlasTextSecondary,
            selectedContainerColor = if (lightMode) Color(0xFF0F4C5C) else AtlasCyan,
            selectedLabelColor = if (lightMode) Color.White else AtlasObsidian
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = if (lightMode) Color(0xFF94836E) else AtlasGlassBorder,
            selectedBorderColor = if (lightMode) Color(0xFF0F4C5C) else AtlasCyan
        )
    )
}

@Composable
private fun ToolDockButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean = false,
    lightMode: Boolean = false,
    testTag: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(
                    when {
                        active && lightMode -> Color(0xFF0284C7).copy(alpha = 0.16f)
                        active -> AtlasCyan.copy(alpha = 0.24f)
                        else -> Color.Transparent
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = when {
                    active && lightMode -> Color(0xFF0284C7)
                    active -> AtlasCyan
                    lightMode -> Color(0xFF1E293B)
                    else -> AtlasTextPrimary
                },
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun HoverTooltipBanner(part: AnatomyPart) {
    val accent = when (part.category) {
        AnatomyCategory.BONE -> AtlasBoneIvory
        AnatomyCategory.MUSCLE -> AtlasMuscleCrimson
        AnatomyCategory.CONNECTIVE -> AtlasConnectivePearl
        AnatomyCategory.ORGAN -> AtlasOrganCoral
        AnatomyCategory.CELL -> AtlasCellTeal
    }
    GlassSurface(
        shape = RoundedCornerShape(16.dp),
        borderColor = accent.copy(alpha = 0.55f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = part.nameUk,
                    style = MaterialTheme.typography.titleSmall,
                    color = accent
                )
                Text(
                    text = "· ${part.nameLat}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AtlasTextSecondary
                )
            }
            if (part.category != AnatomyCategory.BONE) {
                Text(
                    text = part.shortSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = AtlasTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SelectedPartSheet(
    part: AnatomyPart,
    isIsolated: Boolean,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onZoomFocus: () -> Unit,
    onToggleIsolate: () -> Unit,
    onClose: () -> Unit,
    onSelectRelated: (String) -> Unit
) {
    val accent = when (part.category) {
        AnatomyCategory.BONE -> AtlasCyan
        AnatomyCategory.MUSCLE -> AtlasMuscleCrimson
        AnatomyCategory.CONNECTIVE -> AtlasConnectivePearl
        AnatomyCategory.ORGAN -> AtlasOrganCoral
        AnatomyCategory.CELL -> AtlasCellTeal
    }

    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = if (expanded) 470.dp else 250.dp),
        shape = RoundedCornerShape(24.dp),
        borderColor = accent.copy(alpha = 0.45f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .then(if (expanded) Modifier.verticalScroll(rememberScrollState()) else Modifier),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header row: Category, Title, Latin Name, Expand & Close buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryBadge(category = part.category)
                        if (part.boneCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = AtlasBoneIvory.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, AtlasBoneIvory.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = "${part.boneCount} к.",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = AtlasBoneIvory,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = part.nameLat,
                            style = MaterialTheme.typography.labelSmall,
                            color = AtlasTextSecondary
                        )
                    }
                    Text(
                        text = part.nameUk,
                        style = MaterialTheme.typography.titleLarge,
                        color = AtlasTextPrimary
                    )
                    Text(
                        text = part.shortSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = AtlasTextSecondary,
                        maxLines = if (expanded) 4 else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleExpand,
                        modifier = Modifier.testTag("sheet_expand_button")
                    ) {
                        Icon(
                            imageVector = if (expanded) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                            contentDescription = if (expanded) "Згорнути" else "Детальніше",
                            tint = AtlasTextPrimary
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("sheet_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Закрити",
                            tint = AtlasTextSecondary
                        )
                    }
                }
            }

            // Quick Actions: Zoom to Bone/Organ + Isolate in 3D
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onZoomFocus,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("focus_bone_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AtlasCyan,
                        contentColor = AtlasObsidian
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.ZoomIn,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_zoom_focus),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onToggleIsolate,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("isolate_part_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    border = BorderStroke(1.dp, if (isIsolated) AtlasCyan else AtlasGlassBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isIsolated) AtlasCyan.copy(alpha = 0.16f) else Color.Transparent,
                        contentColor = if (isIsolated) AtlasCyan else AtlasTextPrimary
                    )
                ) {
                    Icon(
                        imageVector = if (isIsolated) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = when {
                            isIsolated -> stringResource(R.string.action_show_all)
                            part.category == AnatomyCategory.ORGAN -> stringResource(R.string.action_isolate_selected_organ)
                            else -> stringResource(R.string.action_isolate)
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            // Expanded rich educational content: Functions, Interactions, Microstructure, Fact
            if (expanded) {
                part.illustrationRes?.let { resId ->
                    AtlasArtwork(
                        resId = resId,
                        contentDescription = part.nameUk,
                        aspectRatioValue = 16f / 9f
                    )
                }

                Text(
                    text = part.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AtlasTextPrimary
                )

                val subBonesLatin = BoneLabelRegistry.subBonesLatinFor(part.id)
                if (subBonesLatin.isNotEmpty()) {
                    SubBonesLatinCard(items = subBonesLatin)
                }

                SectionBulletCard(
                    title = stringResource(R.string.section_functions),
                    items = part.functions,
                    accent = accent
                )

                if (part.tissueType.isNotBlank() || part.tissueDetails.isNotBlank()) {
                    TissueDetailCard(
                        tissueType = part.tissueType,
                        tissueDetails = part.tissueDetails,
                        accent = accent
                    )
                }

                if (part.detailedInteractions.isNotEmpty()) {
                    DetailedInteractionsCard(
                        title = stringResource(R.string.section_interactions),
                        items = part.detailedInteractions,
                        onSelectPart = onSelectRelated
                    )
                } else {
                    SectionBulletCard(
                        title = stringResource(R.string.section_interactions),
                        items = part.interactions,
                        accent = AtlasCellTeal
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AtlasSurfaceElevated,
                    border = BorderStroke(1.dp, AtlasGlassBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.section_cells),
                            style = MaterialTheme.typography.titleSmall,
                            color = AtlasCyan
                        )
                        Text(
                            text = part.cellStructure,
                            style = MaterialTheme.typography.bodySmall,
                            color = AtlasTextSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AtlasCyan.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, AtlasCyan.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = AtlasCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = part.interestingFact,
                            style = MaterialTheme.typography.bodySmall,
                            color = AtlasTextPrimary
                        )
                    }
                }

                if (part.relatedPartIds.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        part.relatedPartIds.forEach { relId ->
                            val rel = AnatomyRepository.findPart(relId)
                            if (rel != null) {
                                FilterChip(
                                    selected = false,
                                    onClick = { onSelectRelated(rel.id) },
                                    label = { Text(rel.nameUk, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = AtlasSurfaceElevated,
                                        labelColor = AtlasTextPrimary
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TissueDetailCard(
    tissueType: String,
    tissueDetails: String,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AtlasSurfaceElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.section_tissue_details),
                style = MaterialTheme.typography.titleSmall,
                color = accent
            )
            if (tissueType.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = tissueType,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            if (tissueDetails.isNotBlank()) {
                Text(
                    text = tissueDetails,
                    style = MaterialTheme.typography.bodySmall,
                    color = AtlasTextPrimary
                )
            }
        }
    }
}

@Composable
private fun DetailedInteractionsCard(
    title: String,
    items: List<com.example.data.PartInteractionDetail>,
    onSelectPart: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AtlasSurfaceElevated,
        border = BorderStroke(1.dp, AtlasCellTeal.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = AtlasCellTeal
            )
            items.forEach { detail ->
                val clickable = detail.targetPartId != null
                Surface(
                    onClick = { detail.targetPartId?.let(onSelectPart) },
                    enabled = clickable,
                    shape = RoundedCornerShape(12.dp),
                    color = AtlasObsidian.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, AtlasGlassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = detail.targetName,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = if (clickable) AtlasCyan else AtlasTextPrimary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = AtlasCellTeal.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = detail.relationType,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AtlasCellTeal,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = detail.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = AtlasTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionBulletCard(
    title: String,
    items: List<String>,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AtlasSurfaceElevated,
        border = BorderStroke(1.dp, AtlasGlassBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = accent
            )
            items.forEach { item ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "•", color = accent, fontWeight = FontWeight.Bold)
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodySmall,
                        color = AtlasTextPrimary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SubBonesLatinCard(items: List<String>) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AtlasSurfaceElevated,
        border = BorderStroke(1.dp, AtlasBoneIvory.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.section_sub_bones_latin),
                style = MaterialTheme.typography.titleSmall,
                color = AtlasBoneIvory
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items.forEach { latin ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AtlasBoneIvory.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, AtlasBoneIvory.copy(alpha = 0.32f))
                    ) {
                        Text(
                            text = latin,
                            style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                            color = AtlasTextPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
