package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AnatomyCategory
import com.example.data.AppDestination
import com.example.ui.theme.AtlasBoneIvory
import com.example.ui.theme.AtlasCellTeal
import com.example.ui.theme.AtlasConnectivePearl
import com.example.ui.theme.AtlasCyan
import com.example.ui.theme.AtlasGlass
import com.example.ui.theme.AtlasGlassBorder
import com.example.ui.theme.AtlasMuscleCrimson
import com.example.ui.theme.AtlasOrganCoral
import com.example.ui.theme.AtlasSlateDeep
import com.example.ui.theme.AtlasTextPrimary
import com.example.ui.theme.AtlasTextSecondary
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalOnToggleTheme

@Composable
fun ThemeToggleButton(
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val onToggle = LocalOnToggleTheme.current
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = AtlasGlass,
        border = BorderStroke(1.dp, AtlasGlassBorder)
    ) {
        IconButton(
            onClick = onToggle,
            modifier = Modifier.testTag("theme_toggle_button")
        ) {
            Icon(
                imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                contentDescription = stringResource(
                    if (isDark) R.string.action_theme_light else R.string.action_theme_dark
                ),
                tint = AtlasCyan,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun AtlasArtwork(
    @DrawableRes resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    aspectRatioValue: Float = 16f / 9f
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(resId)
    } else {
        null
    }
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatioValue)
            .clip(RoundedCornerShape(16.dp))
    )
}

@Composable
fun CategoryBadge(
    category: AnatomyCategory,
    modifier: Modifier = Modifier
) {
    val (labelRes, tint) = when (category) {
        AnatomyCategory.BONE -> R.string.category_bone to AtlasBoneIvory
        AnatomyCategory.CONNECTIVE -> R.string.category_connective to AtlasConnectivePearl
        AnatomyCategory.MUSCLE -> R.string.category_muscle to AtlasMuscleCrimson
        AnatomyCategory.ORGAN -> R.string.category_organ to AtlasOrganCoral
        AnatomyCategory.CELL -> R.string.category_cell to AtlasCellTeal
    }
    Surface(
        modifier = modifier,
        color = tint.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.42f)),
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = tint,
                maxLines = 1
            )
        }
    }
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    color: Color = AtlasGlass,
    borderColor: Color = AtlasGlassBorder,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = color,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 6.dp
    ) {
        Box { content() }
    }
}

private data class NavEntry(
    val destination: AppDestination,
    val labelRes: Int,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String
)

private val navEntries = listOf(
    NavEntry(AppDestination.ATLAS_3D, R.string.nav_atlas, Icons.Filled.ViewInAr, Icons.Outlined.ViewInAr, "nav_atlas"),
    NavEntry(AppDestination.TEXTBOOK, R.string.nav_textbook, Icons.Filled.AutoStories, Icons.Outlined.AutoStories, "nav_textbook"),
    NavEntry(AppDestination.INTERACTIONS, R.string.nav_interactions, Icons.Filled.Hub, Icons.Outlined.Hub, "nav_interactions"),
    NavEntry(AppDestination.CATALOG, R.string.nav_catalog, Icons.Filled.Search, Icons.Outlined.Search, "nav_catalog"),
    NavEntry(AppDestination.QUIZ, R.string.nav_quiz, Icons.Filled.Quiz, Icons.Outlined.Quiz, "nav_quiz")
)

@Composable
fun AnatomyBottomBar(
    currentDestination: AppDestination,
    onNavigate: (AppDestination) -> Unit
) {
    NavigationBar(
        containerColor = AtlasSlateDeep.copy(alpha = 0.96f),
        contentColor = AtlasTextPrimary,
        windowInsets = WindowInsets.navigationBars,
        tonalElevation = 8.dp
    ) {
        navEntries.forEach { entry ->
            val selected = currentDestination == entry.destination
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(entry.destination) },
                modifier = Modifier.testTag(entry.testTag),
                icon = {
                    Icon(
                        imageVector = if (selected) entry.selectedIcon else entry.unselectedIcon,
                        contentDescription = stringResource(entry.labelRes),
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = stringResource(entry.labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AtlasCyan,
                    selectedTextColor = AtlasCyan,
                    indicatorColor = AtlasCyan.copy(alpha = 0.16f),
                    unselectedIconColor = AtlasTextSecondary,
                    unselectedTextColor = AtlasTextSecondary
                )
            )
        }
    }
}

@Composable
fun AnatomyNavRail(
    currentDestination: AppDestination,
    onNavigate: (AppDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        modifier = modifier,
        containerColor = AtlasSlateDeep,
        contentColor = AtlasTextPrimary
    ) {
        navEntries.forEach { entry ->
            val selected = currentDestination == entry.destination
            NavigationRailItem(
                selected = selected,
                onClick = { onNavigate(entry.destination) },
                modifier = Modifier.testTag(entry.testTag),
                icon = {
                    Icon(
                        imageVector = if (selected) entry.selectedIcon else entry.unselectedIcon,
                        contentDescription = stringResource(entry.labelRes),
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = stringResource(entry.labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = AtlasCyan,
                    selectedTextColor = AtlasCyan,
                    indicatorColor = AtlasCyan.copy(alpha = 0.16f),
                    unselectedIconColor = AtlasTextSecondary,
                    unselectedTextColor = AtlasTextSecondary
                )
            )
        }
    }
}
