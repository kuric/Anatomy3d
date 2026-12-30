package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnatomyRepository
import com.example.data.SystemInteraction
import com.example.data.TissueInfo
import com.example.ui.components.AtlasArtwork
import com.example.ui.components.ThemeToggleButton
import com.example.ui.theme.AtlasCellTeal
import com.example.ui.theme.AtlasCyan
import com.example.ui.theme.AtlasGlassBorder
import com.example.ui.theme.AtlasObsidian
import com.example.ui.theme.AtlasSurface
import com.example.ui.theme.AtlasSurfaceElevated
import com.example.ui.theme.AtlasTextPrimary
import com.example.ui.theme.AtlasTextSecondary

@Composable
fun InteractionsScreen(
    onShowInteractionIn3D: (SystemInteraction) -> Unit,
    onOpenPartIn3D: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val interactions = AnatomyRepository.interactions
    val tissues = AnatomyRepository.tissues
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (selectedTab == 0) {
                            stringResource(R.string.nav_interactions)
                        } else {
                            stringResource(R.string.tab_tissues)
                        },
                        style = MaterialTheme.typography.displaySmall,
                        color = AtlasTextPrimary
                    )
                    Text(
                        text = if (selectedTab == 0) {
                            "Як скелет, внутрішні органи, тканини та клітини працюють як єдина жива система"
                        } else {
                            "Детальна гістологія: клітини, матрикс, функції та регенерація тканин людини"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtlasTextSecondary
                    )
                }
                ThemeToggleButton()
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val tabs = listOf("Взаємодії (${interactions.size})", "Тканини (${tissues.size})")
                tabs.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
                        modifier = Modifier.testTag("interactions_tab_$idx"),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = AtlasCyan,
                            activeContentColor = AtlasObsidian,
                            inactiveContainerColor = AtlasSurface,
                            inactiveContentColor = AtlasTextSecondary
                        )
                    ) {
                        Text(label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(interactions, key = { it.id }) { interaction ->
                    InteractionCard(
                        interaction = interaction,
                        onShowIn3D = { onShowInteractionIn3D(interaction) },
                        onOpenPart = onOpenPartIn3D
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(tissues, key = { it.id }) { tissue ->
                    TissueCard(
                        tissue = tissue,
                        onOpenPart = onOpenPartIn3D
                    )
                }
            }
        }
    }
}

@Composable
private fun TissueCard(
    tissue: TissueInfo,
    onOpenPart: (String) -> Unit
) {
    val accent = Color(tissue.accentHex)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tissue_card_${tissue.id}"),
        shape = RoundedCornerShape(22.dp),
        color = AtlasSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            tissue.bannerRes?.let { resId ->
                AtlasArtwork(
                    resId = resId,
                    contentDescription = tissue.nameUk,
                    aspectRatioValue = 16f / 9f
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = accent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = tissue.groupUk,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = tissue.nameLat,
                        style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                        color = AtlasTextSecondary
                    )
                }
                Text(
                    text = tissue.nameUk,
                    style = MaterialTheme.typography.titleLarge,
                    color = AtlasTextPrimary
                )
                Text(
                    text = tissue.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AtlasTextSecondary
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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TissueField(label = "Будова", text = tissue.structure, accent = accent)
                    TissueField(label = "Міжклітинна речовина (матрикс)", text = tissue.matrix, accent = accent)
                    TissueField(label = "Клітини", text = tissue.cells.joinToString(" · "), accent = accent)
                    TissueField(label = "Де знаходиться", text = tissue.locations.joinToString(", "), accent = accent)
                    TissueField(label = "Регенерація", text = tissue.regeneration, accent = AtlasCellTeal)
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = AtlasObsidian.copy(alpha = 0.42f),
                border = BorderStroke(1.dp, AtlasGlassBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Основні функції",
                        style = MaterialTheme.typography.titleSmall,
                        color = accent
                    )
                    tissue.functions.forEach { fn ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("•", color = accent, fontWeight = FontWeight.Bold)
                            Text(
                                text = fn,
                                style = MaterialTheme.typography.bodySmall,
                                color = AtlasTextPrimary
                            )
                        }
                    }
                }
            }

            if (tissue.relatedPartIds.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tissue.relatedPartIds.forEach { partId ->
                        val part = AnatomyRepository.findPart(partId) ?: return@forEach
                        Surface(
                            onClick = { onOpenPart(part.id) },
                            shape = RoundedCornerShape(999.dp),
                            color = accent.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.38f))
                        ) {
                            Text(
                                text = part.nameUk,
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TissueField(label: String, text: String, accent: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = accent
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = AtlasTextPrimary
        )
    }
}

@Composable
private fun InteractionCard(
    interaction: SystemInteraction,
    onShowIn3D: () -> Unit,
    onOpenPart: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = AtlasSurface,
        border = BorderStroke(1.dp, AtlasGlassBorder),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            interaction.bannerRes?.let { resId ->
                AtlasArtwork(
                    resId = resId,
                    contentDescription = interaction.title,
                    aspectRatioValue = 16f / 9f
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = interaction.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = AtlasCellTeal
                )
                Text(
                    text = interaction.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = AtlasTextPrimary
                )
                Text(
                    text = interaction.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AtlasTextSecondary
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
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = interaction.mechanism,
                        style = MaterialTheme.typography.bodySmall,
                        color = AtlasTextPrimary
                    )
                    interaction.keyPoints.forEach { point ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("•", color = AtlasCyan, fontWeight = FontWeight.Bold)
                            Text(
                                text = point,
                                style = MaterialTheme.typography.bodySmall,
                                color = AtlasTextSecondary
                            )
                        }
                    }
                }
            }

            // Involved part chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                interaction.involvedPartIds.forEach { partId ->
                    val part = AnatomyRepository.findPart(partId) ?: return@forEach
                    Surface(
                        onClick = { onOpenPart(part.id) },
                        shape = RoundedCornerShape(999.dp),
                        color = AtlasCyan.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, AtlasCyan.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = part.nameUk,
                            style = MaterialTheme.typography.labelMedium,
                            color = AtlasCyan,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Button(
                onClick = onShowIn3D,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("interaction_3d_${interaction.id}"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AtlasCyan,
                    contentColor = AtlasObsidian
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.ViewInAr,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_show_in_3d),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
