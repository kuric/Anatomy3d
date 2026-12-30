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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnatomyCategory
import com.example.data.AnatomyPart
import com.example.data.AnatomyRepository
import com.example.gl.BoneLabelRegistry
import com.example.ui.components.AtlasArtwork
import com.example.ui.components.CategoryBadge
import com.example.ui.components.ThemeToggleButton
import com.example.ui.theme.AtlasBoneIvory
import com.example.ui.theme.AtlasCyan
import com.example.ui.theme.AtlasGlassBorder
import com.example.ui.theme.AtlasObsidian
import com.example.ui.theme.AtlasSurface
import com.example.ui.theme.AtlasTextPrimary
import com.example.ui.theme.AtlasTextSecondary

@Composable
fun CatalogScreen(
    searchQuery: String,
    selectedCategory: AnatomyCategory?,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (AnatomyCategory?) -> Unit,
    onOpenPartIn3D: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredParts = remember(searchQuery, selectedCategory) {
        val base = AnatomyRepository.partsByCategory(selectedCategory)
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) base else base.filter { part ->
            part.nameUk.lowercase().contains(q) ||
                part.nameLat.lowercase().contains(q) ||
                part.region.lowercase().contains(q) ||
                part.shortSummary.lowercase().contains(q)
        }
    }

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
                Text(
                    text = stringResource(R.string.nav_catalog),
                    style = MaterialTheme.typography.displaySmall,
                    color = AtlasTextPrimary
                )
                ThemeToggleButton()
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("catalog_search_input"),
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_placeholder),
                        color = AtlasTextSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = AtlasCyan
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Очистити",
                                tint = AtlasTextSecondary
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AtlasCyan,
                    unfocusedBorderColor = AtlasGlassBorder,
                    focusedContainerColor = AtlasSurface,
                    unfocusedContainerColor = AtlasSurface,
                    focusedTextColor = AtlasTextPrimary,
                    unfocusedTextColor = AtlasTextPrimary
                )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CatalogFilterChip(
                    label = stringResource(R.string.filter_all),
                    selected = selectedCategory == null,
                    testTag = "catalog_filter_all",
                    onClick = { onSelectCategory(null) }
                )
                CatalogFilterChip(
                    label = stringResource(R.string.filter_bones),
                    selected = selectedCategory == AnatomyCategory.BONE,
                    testTag = "catalog_filter_bones",
                    onClick = { onSelectCategory(AnatomyCategory.BONE) }
                )
                CatalogFilterChip(
                    label = stringResource(R.string.layer_muscles),
                    selected = selectedCategory == AnatomyCategory.MUSCLE,
                    testTag = "catalog_filter_muscles",
                    onClick = { onSelectCategory(AnatomyCategory.MUSCLE) }
                )
                CatalogFilterChip(
                    label = stringResource(R.string.filter_connective),
                    selected = selectedCategory == AnatomyCategory.CONNECTIVE,
                    testTag = "catalog_filter_connective",
                    onClick = { onSelectCategory(AnatomyCategory.CONNECTIVE) }
                )
                CatalogFilterChip(
                    label = stringResource(R.string.filter_organs),
                    selected = selectedCategory == AnatomyCategory.ORGAN,
                    testTag = "catalog_filter_organs",
                    onClick = { onSelectCategory(AnatomyCategory.ORGAN) }
                )
                CatalogFilterChip(
                    label = stringResource(R.string.filter_cells),
                    selected = selectedCategory == AnatomyCategory.CELL,
                    testTag = "catalog_filter_cells",
                    onClick = { onSelectCategory(AnatomyCategory.CELL) }
                )
            }
        }

        if (filteredParts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.SearchOff,
                    contentDescription = null,
                    tint = AtlasTextSecondary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.empty_search_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = AtlasTextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.empty_search_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = AtlasTextSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selectedCategory == AnatomyCategory.CELL && searchQuery.isBlank()) {
                    item(key = "cell_banner_header") {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            AtlasArtwork(
                                resId = R.drawable.img_cell_banner,
                                contentDescription = "Будова клітини людини",
                                aspectRatioValue = 16f / 9f
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = AtlasCyan.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, AtlasCyan.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "У каталозі ${filteredParts.size} органел і спеціалізованих клітин людини",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = AtlasCyan,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                } else if (selectedCategory == AnatomyCategory.BONE && searchQuery.isBlank()) {
                    item(key = "bone_banner_header") {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            AtlasArtwork(
                                resId = R.drawable.img_bone_micro,
                                contentDescription = "Мікробудова кістки",
                                aspectRatioValue = 16f / 9f
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = AtlasBoneIvory.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, AtlasBoneIvory.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Усього в скелеті дорослої людини: 206 кісток",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = AtlasBoneIvory,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                } else if (selectedCategory == AnatomyCategory.CONNECTIVE && searchQuery.isBlank()) {
                    item(key = "connective_banner_header") {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            AtlasArtwork(
                                resId = R.drawable.img_connective_tissue,
                                contentDescription = "Структури сполучної тканини",
                                aspectRatioValue = 16f / 9f
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = AtlasCyan.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, AtlasCyan.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Усі ${AnatomyRepository.tissues.size} типів тканин із гістологією — у вкладці «Взаємодії → Тканини»",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = AtlasCyan,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                items(filteredParts, key = { it.id }) { part ->
                    CatalogPartRow(
                        part = part,
                        onClick = { onOpenPartIn3D(part.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CatalogFilterChip(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.testTag(testTag),
        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = AtlasSurface,
            labelColor = AtlasTextSecondary,
            selectedContainerColor = AtlasCyan,
            selectedLabelColor = AtlasObsidian
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = AtlasGlassBorder,
            selectedBorderColor = AtlasCyan
        )
    )
}

@Composable
private fun CatalogPartRow(
    part: AnatomyPart,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("catalog_item_${part.id}"),
        shape = RoundedCornerShape(18.dp),
        color = AtlasSurface,
        border = BorderStroke(1.dp, AtlasGlassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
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
                    style = MaterialTheme.typography.titleMedium,
                    color = AtlasTextPrimary
                )
                Text(
                    text = part.shortSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = AtlasTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (part.tissueType.isNotBlank()) {
                    Text(
                        text = part.tissueType,
                        style = MaterialTheme.typography.labelSmall,
                        color = AtlasCyan.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                val subLatin = remember(part.id) { BoneLabelRegistry.subBonesLatinFor(part.id) }
                if (subLatin.isNotEmpty()) {
                    Text(
                        text = subLatin.joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                        color = AtlasBoneIvory.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Оглянути в 3D",
                tint = AtlasCyan,
                modifier = Modifier
                    .padding(start = 10.dp)
                    .size(20.dp)
            )
        }
    }
}
