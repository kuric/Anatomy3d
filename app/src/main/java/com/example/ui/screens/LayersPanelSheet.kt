package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnatomyCategory
import com.example.data.AnatomyRepository
import com.example.ui.AtlasUiState
import com.example.ui.components.GlassSurface
import com.example.ui.theme.AtlasBoneIvory
import com.example.ui.theme.AtlasCellTeal
import com.example.ui.theme.AtlasConnectivePearl
import com.example.ui.theme.AtlasCyan
import com.example.ui.theme.AtlasGlassBorder
import com.example.ui.theme.AtlasMuscleCrimson
import com.example.ui.theme.AtlasObsidian
import com.example.ui.theme.AtlasOrganCoral
import com.example.ui.theme.AtlasSurfaceElevated
import com.example.ui.theme.AtlasTextPrimary
import com.example.ui.theme.AtlasTextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LayersPanelSheet(
    state: AtlasUiState,
    onToggleSkeleton: () -> Unit,
    onToggleMuscles: () -> Unit,
    onToggleConnective: () -> Unit,
    onToggleOrgans: () -> Unit,
    onSetSkeletonAlpha: (Float) -> Unit,
    onSetMuscleAlpha: (Float) -> Unit,
    onSetConnectiveAlpha: (Float) -> Unit,
    onSetOrgansAlpha: (Float) -> Unit,
    onToggleOrganIsolation: (String) -> Unit,
    onIsolateGroup: (Set<String>, String) -> Unit,
    onClearOrganIsolation: () -> Unit,
    onToggleBoneLabels: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allOrgans = remember {
        AnatomyRepository.partsByCategory(AnatomyCategory.ORGAN)
    }

    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 360.dp),
        shape = RoundedCornerShape(24.dp),
        color = AtlasObsidian.copy(alpha = 0.90f),
        borderColor = AtlasCyan.copy(alpha = 0.55f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AtlasCyan.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Layers,
                            contentDescription = null,
                            tint = AtlasCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.panel_layers_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = AtlasTextPrimary
                        )
                        Text(
                            text = stringResource(R.string.panel_layers_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = AtlasTextSecondary
                        )
                    }
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("layers_panel_close")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Закрити",
                        tint = AtlasTextSecondary
                    )
                }
            }

            // Independent Layer Rows with visibility Switch + Opacity Slider
            LayerControlCard(
                label = stringResource(R.string.label_layer_muscles),
                checked = state.showMuscles,
                alpha = state.muscleAlpha,
                alphaRange = 0.14f..1.0f,
                accent = AtlasMuscleCrimson,
                switchTag = "layer_switch_muscles",
                sliderTag = "layer_slider_muscles",
                onToggle = onToggleMuscles,
                onAlphaChange = onSetMuscleAlpha
            )

            LayerControlCard(
                label = stringResource(R.string.label_layer_skeleton),
                checked = state.showSkeleton,
                alpha = state.boneXrayAlpha,
                alphaRange = 0.14f..1.0f,
                accent = AtlasBoneIvory,
                switchTag = "layer_switch_skeleton",
                sliderTag = "layer_slider_skeleton",
                onToggle = onToggleSkeleton,
                onAlphaChange = onSetSkeletonAlpha
            )

            LayerControlCard(
                label = stringResource(R.string.label_layer_connective),
                checked = state.showConnective,
                alpha = state.connectiveAlpha,
                alphaRange = 0.18f..1.0f,
                accent = AtlasConnectivePearl,
                switchTag = "layer_switch_connective",
                sliderTag = "layer_slider_connective",
                onToggle = onToggleConnective,
                onAlphaChange = onSetConnectiveAlpha
            )

            LayerControlCard(
                label = stringResource(R.string.label_layer_organs),
                checked = state.showOrgans,
                alpha = state.organsAlpha,
                alphaRange = 0.20f..1.0f,
                accent = AtlasOrganCoral,
                switchTag = "layer_switch_organs",
                sliderTag = "layer_slider_organs",
                onToggle = onToggleOrgans,
                onAlphaChange = onSetOrgansAlpha
            )

            // Latin callouts toggle moved here from top bar
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = AtlasSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    if (state.showBoneLabels) AtlasBoneIvory.copy(alpha = 0.45f) else AtlasGlassBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TextFields,
                            contentDescription = null,
                            tint = if (state.showBoneLabels) AtlasBoneIvory else AtlasTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.label_latin_pins),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (state.showBoneLabels) AtlasTextPrimary else AtlasTextSecondary
                            )
                            Text(
                                text = "Підписи кісток на 3D-скелеті",
                                style = MaterialTheme.typography.labelSmall,
                                color = AtlasTextSecondary
                            )
                        }
                    }
                    Switch(
                        checked = state.showBoneLabels,
                        onCheckedChange = { onToggleBoneLabels() },
                        modifier = Modifier.testTag("layer_switch_latin_labels"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AtlasObsidian,
                            checkedTrackColor = AtlasBoneIvory,
                            uncheckedThumbColor = AtlasTextSecondary,
                            uncheckedTrackColor = AtlasGlassBorder
                        )
                    )
                }
            }

            HorizontalDivider(color = AtlasGlassBorder)

            // Multi-organ Isolation Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.panel_organs_isolation),
                        style = MaterialTheme.typography.titleSmall,
                        color = AtlasTextPrimary
                    )
                    Text(
                        text = if (state.isolatedOrganIds.isEmpty()) {
                            "Обери 1 або кілька органів для детального огляду"
                        } else {
                            "Ізольовано: ${state.isolatedOrganIds.size} із ${allOrgans.size}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.isolatedOrganIds.isNotEmpty()) AtlasCellTeal else AtlasTextSecondary
                    )
                }
                if (state.isolatedOrganIds.isNotEmpty()) {
                    TextButton(
                        onClick = onClearOrganIsolation,
                        modifier = Modifier.testTag("clear_organ_isolation_button"),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.action_reset_organs),
                            style = MaterialTheme.typography.labelMedium,
                            color = AtlasCyan
                        )
                    }
                }
            }

            // Quick Interaction Presets
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PresetChip(
                    label = stringResource(R.string.preset_cardio),
                    active = state.isolatedOrganIds == setOf("heart", "lungs", "trachea"),
                    testTag = "preset_cardio",
                    onClick = {
                        onIsolateGroup(setOf("heart", "lungs", "trachea"), "Серце, легені та трахея")
                    }
                )
                PresetChip(
                    label = stringResource(R.string.preset_digestion),
                    active = state.isolatedOrganIds == setOf("liver", "stomach", "intestines"),
                    testTag = "preset_digestion",
                    onClick = {
                        onIsolateGroup(setOf("liver", "stomach", "intestines"), "Травна взаємодія")
                    }
                )
                PresetChip(
                    label = stringResource(R.string.preset_renal),
                    active = state.isolatedOrganIds == setOf("kidneys", "bladder"),
                    testTag = "preset_renal",
                    onClick = {
                        onIsolateGroup(setOf("kidneys", "bladder"), "Нирки та сечовий міхур")
                    }
                )
            }

            // Individual Organ Multi-Select Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                allOrgans.forEach { organ ->
                    val selected = state.isolatedOrganIds.contains(organ.id)
                    FilterChip(
                        selected = selected,
                        onClick = { onToggleOrganIsolation(organ.id) },
                        modifier = Modifier.testTag("isolate_organ_chip_${organ.id}"),
                        label = {
                            Text(
                                text = organ.nameUk,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        },
                        leadingIcon = if (selected) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.Visibility,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = AtlasSurfaceElevated,
                            labelColor = AtlasTextSecondary,
                            selectedContainerColor = AtlasOrganCoral.copy(alpha = 0.24f),
                            selectedLabelColor = AtlasOrganCoral,
                            selectedLeadingIconColor = AtlasOrganCoral
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = AtlasGlassBorder,
                            selectedBorderColor = AtlasOrganCoral.copy(alpha = 0.7f)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun LayerControlCard(
    label: String,
    checked: Boolean,
    alpha: Float,
    alphaRange: ClosedFloatingPointRange<Float>,
    accent: Color,
    switchTag: String,
    sliderTag: String,
    onToggle: () -> Unit,
    onAlphaChange: (Float) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AtlasSurfaceElevated,
        border = BorderStroke(1.dp, if (checked) accent.copy(alpha = 0.35f) else AtlasGlassBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (checked) accent else AtlasTextSecondary.copy(alpha = 0.4f))
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (checked) AtlasTextPrimary else AtlasTextSecondary
                    )
                    Text(
                        text = if (checked) "${(alpha * 100).toInt()}%" else "Сховано",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (checked) accent else AtlasTextSecondary
                    )
                }
                Switch(
                    checked = checked,
                    onCheckedChange = { onToggle() },
                    modifier = Modifier.testTag(switchTag),
                    thumbContent = {
                        Icon(
                            imageVector = if (checked) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = AtlasObsidian,
                        checkedTrackColor = accent,
                        checkedIconColor = AtlasObsidian,
                        uncheckedThumbColor = AtlasTextSecondary,
                        uncheckedTrackColor = AtlasGlassBorder
                    )
                )
            }
            if (checked) {
                Slider(
                    value = alpha,
                    onValueChange = onAlphaChange,
                    valueRange = alphaRange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .testTag(sliderTag),
                    colors = SliderDefaults.colors(
                        thumbColor = accent,
                        activeTrackColor = accent,
                        inactiveTrackColor = AtlasGlassBorder
                    )
                )
            }
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.testTag(testTag),
        shape = RoundedCornerShape(999.dp),
        color = if (active) AtlasCellTeal else AtlasCellTeal.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, AtlasCellTeal.copy(alpha = if (active) 1f else 0.45f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (active) AtlasObsidian else AtlasCellTeal,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}
