package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnatomyRepository
import com.example.data.CellProcess
import com.example.data.CellProcessesAndTextbookData
import com.example.data.LayerMode
import com.example.data.QuizCategory
import com.example.data.RoadmapData
import com.example.data.RoadmapStep
import com.example.data.Textbook3DLink
import com.example.data.TextbookChapter
import com.example.data.TextbookLesson
import com.example.ui.components.AtlasArtwork
import com.example.ui.components.ThemeToggleButton
import com.example.ui.theme.AtlasCellTeal
import com.example.ui.theme.AtlasCyan
import com.example.ui.theme.AtlasGlassBorder
import com.example.ui.theme.AtlasObsidian
import com.example.ui.theme.AtlasSuccess
import com.example.ui.theme.AtlasSurface
import com.example.ui.theme.AtlasSurfaceElevated
import com.example.ui.theme.AtlasTextMuted
import com.example.ui.theme.AtlasTextPrimary
import com.example.ui.theme.AtlasTextSecondary
import com.example.ui.theme.AtlasWarning

@Composable
fun TextbookScreen(
    completedLessonIds: Set<String>,
    completedRoadmapStepIds: Set<String> = emptySet(),
    onToggleLessonCompleted: (String) -> Unit,
    onToggleRoadmapStepCompleted: (RoadmapStep) -> Unit = {},
    onOpen3DLink: (Textbook3DLink) -> Unit,
    onOpenQuizCategory: (QuizCategory) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activeLessonId by remember { mutableStateOf<String?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Chapters, 1 = Cell Processes, 2 = Roadmap
    var searchQuery by remember { mutableStateOf("") }
    var selectedProcessCategory by remember { mutableStateOf<String?>(null) }

    val activeLesson = remember(activeLessonId) {
        CellProcessesAndTextbookData.findLesson(activeLessonId)
    }

    if (activeLesson != null) {
        BackHandler { activeLessonId = null }
        LessonReaderView(
            lesson = activeLesson,
            isCompleted = completedLessonIds.contains(activeLesson.id),
            onBack = { activeLessonId = null },
            onToggleCompleted = { onToggleLessonCompleted(activeLesson.id) },
            onOpen3DLink = onOpen3DLink,
            onNavigateToLesson = { targetId -> activeLessonId = targetId },
            modifier = modifier
        )
        return
    }

    val allLessons = remember { CellProcessesAndTextbookData.allLessons }
    val totalLessons = allLessons.size
    val doneCount = allLessons.count { completedLessonIds.contains(it.id) }
    val progressFraction = if (totalLessons == 0) 0f else doneCount.toFloat() / totalLessons.toFloat()

    val normalizedQuery = remember(searchQuery) { searchQuery.trim().lowercase() }

    var onlyLongArticles by remember { mutableStateOf(false) }

    val filteredChapters = remember(normalizedQuery, onlyLongArticles) {
        CellProcessesAndTextbookData.textbookChapters.mapNotNull { ch ->
            val chMatch = normalizedQuery.isEmpty() ||
                ch.title.lowercase().contains(normalizedQuery) ||
                ch.subtitle.lowercase().contains(normalizedQuery)
            val matchedLessons = ch.lessons.filter { l ->
                val lengthOk = !onlyLongArticles || l.readMinutes >= 20
                val queryOk = normalizedQuery.isEmpty() ||
                    chMatch ||
                    l.title.lowercase().contains(normalizedQuery) ||
                    l.subtitle.lowercase().contains(normalizedQuery) ||
                    l.overview.lowercase().contains(normalizedQuery) ||
                    l.purposeBlock.lowercase().contains(normalizedQuery) ||
                    l.keyTerms.any { it.first.lowercase().contains(normalizedQuery) || it.second.lowercase().contains(normalizedQuery) } ||
                    l.articleSections.any { sec ->
                        sec.heading.lowercase().contains(normalizedQuery) ||
                            sec.paragraphs.any { it.lowercase().contains(normalizedQuery) } ||
                            sec.callout.lowercase().contains(normalizedQuery)
                    }
                lengthOk && queryOk
            }
            if (matchedLessons.isEmpty()) null else ch.copy(lessons = matchedLessons)
        }
    }

    val processCategories = remember {
        CellProcessesAndTextbookData.cellProcesses.map { it.categoryUk }.distinct()
    }

    val filteredProcesses = remember(normalizedQuery, selectedProcessCategory) {
        CellProcessesAndTextbookData.cellProcesses.filter { p ->
            val catOk = selectedProcessCategory == null || p.categoryUk == selectedProcessCategory
            val qOk = normalizedQuery.isEmpty() ||
                p.title.lowercase().contains(normalizedQuery) ||
                p.subtitle.lowercase().contains(normalizedQuery) ||
                p.purposeUk.lowercase().contains(normalizedQuery) ||
                p.steps.any { it.lowercase().contains(normalizedQuery) }
            catOk && qOk
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AtlasObsidian)
            .statusBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header + progress
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.textbook_title),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = AtlasTextPrimary
                            )
                            Text(
                                text = stringResource(R.string.textbook_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = AtlasTextSecondary
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = AtlasCyan.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, AtlasCyan.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "$doneCount / $totalLessons",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AtlasCyan,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            ThemeToggleButton()
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = AtlasSuccess,
                        trackColor = AtlasSurfaceElevated
                    )

                    // Search field (hidden on Roadmap view so hero card sits at the top)
                    if (selectedTab != 2) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("textbook_search_input"),
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.textbook_search_hint),
                                    color = AtlasTextMuted
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = AtlasTextSecondary
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Очистити пошук",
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
                    }

                    // Mode Switcher: Chapters / Roadmap / Cell Processes
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            modifier = Modifier.testTag("textbook_tab_chapters"),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.MenuBook,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = "${stringResource(R.string.textbook_chapters_tab)} (${CellProcessesAndTextbookData.textbookChapters.size})",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = AtlasSurface,
                                labelColor = AtlasTextSecondary,
                                iconColor = AtlasTextSecondary,
                                selectedContainerColor = AtlasCyan,
                                selectedLabelColor = AtlasObsidian,
                                selectedLeadingIconColor = AtlasObsidian
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedTab == 0,
                                borderColor = AtlasGlassBorder,
                                selectedBorderColor = AtlasCyan
                            )
                        )
                        FilterChip(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            modifier = Modifier.testTag("textbook_tab_roadmap"),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Route,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = "${stringResource(R.string.textbook_roadmap_tab)} (${RoadmapData.stages.size})",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = AtlasSurface,
                                labelColor = AtlasTextSecondary,
                                iconColor = AtlasWarning,
                                selectedContainerColor = AtlasWarning,
                                selectedLabelColor = AtlasObsidian,
                                selectedLeadingIconColor = AtlasObsidian
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedTab == 2,
                                borderColor = AtlasGlassBorder,
                                selectedBorderColor = AtlasWarning
                            )
                        )
                        FilterChip(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.testTag("textbook_tab_processes"),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Biotech,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = "${stringResource(R.string.textbook_processes_tab)} (${CellProcessesAndTextbookData.cellProcesses.size})",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = AtlasSurface,
                                labelColor = AtlasTextSecondary,
                                iconColor = AtlasTextSecondary,
                                selectedContainerColor = AtlasCellTeal,
                                selectedLabelColor = AtlasObsidian,
                                selectedLeadingIconColor = AtlasObsidian
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedTab == 1,
                                borderColor = AtlasGlassBorder,
                                selectedBorderColor = AtlasCellTeal
                            )
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                item {
                    val longCount = remember {
                        CellProcessesAndTextbookData.allLessons.count { it.readMinutes >= 20 }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !onlyLongArticles,
                            onClick = { onlyLongArticles = false },
                            modifier = Modifier.testTag("textbook_filter_all_lessons"),
                            label = { Text("Усі теми (${CellProcessesAndTextbookData.allLessons.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = AtlasSurface,
                                labelColor = AtlasTextSecondary,
                                selectedContainerColor = AtlasCyan,
                                selectedLabelColor = AtlasObsidian
                            )
                        )
                        FilterChip(
                            selected = onlyLongArticles,
                            onClick = { onlyLongArticles = !onlyLongArticles },
                            modifier = Modifier.testTag("textbook_filter_longform"),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Монографії >20 хв ($longCount)") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = AtlasSurface,
                                labelColor = AtlasTextSecondary,
                                iconColor = AtlasWarning,
                                selectedContainerColor = AtlasWarning,
                                selectedLabelColor = AtlasObsidian,
                                selectedLeadingIconColor = AtlasObsidian
                            )
                        )
                    }
                }
                if (normalizedQuery.isEmpty() && !onlyLongArticles) {
                    item(key = "roadmap_promo_banner") {
                        Surface(
                            onClick = { selectedTab = 2 },
                            shape = RoundedCornerShape(18.dp),
                            color = AtlasSurface,
                            border = BorderStroke(1.dp, AtlasWarning.copy(alpha = 0.42f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("textbook_roadmap_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(AtlasWarning.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Route,
                                        contentDescription = null,
                                        tint = AtlasWarning,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Покроковий роадмап навчання",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = AtlasTextPrimary
                                    )
                                    Text(
                                        text = "10 етапів: анатомія, клітини, мікробіологія, віруси й іспит",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AtlasTextSecondary
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Відкрити роадмап",
                                    tint = AtlasWarning,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
                if (filteredChapters.isEmpty()) {
                    item { TextbookEmptyState(query = searchQuery) }
                } else {
                    items(filteredChapters, key = { it.id }) { chapter ->
                        ChapterCard(
                            chapter = chapter,
                            completedLessonIds = completedLessonIds,
                            onSelectLesson = { lessonId -> activeLessonId = lessonId }
                        )
                    }
                }
            } else if (selectedTab == 2) {
                roadmapListContent(
                    completedLessonIds = completedLessonIds,
                    completedRoadmapStepIds = completedRoadmapStepIds,
                    onToggleStepCompleted = onToggleRoadmapStepCompleted,
                    onOpenLesson = { lessonId -> activeLessonId = lessonId },
                    onOpen3DLink = onOpen3DLink,
                    onOpenProcessesTab = { selectedTab = 1 },
                    onOpenQuizCategory = onOpenQuizCategory
                )
            } else {
                // Process category chips
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedProcessCategory == null,
                            onClick = { selectedProcessCategory = null },
                            label = { Text("Усі процеси") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = AtlasSurface,
                                labelColor = AtlasTextSecondary,
                                selectedContainerColor = AtlasCellTeal,
                                selectedLabelColor = AtlasObsidian
                            )
                        )
                        processCategories.forEach { cat ->
                            val active = selectedProcessCategory == cat
                            FilterChip(
                                selected = active,
                                onClick = { selectedProcessCategory = if (active) null else cat },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = AtlasSurface,
                                    labelColor = AtlasTextSecondary,
                                    selectedContainerColor = AtlasCellTeal,
                                    selectedLabelColor = AtlasObsidian
                                )
                            )
                        }
                    }
                }

                if (filteredProcesses.isEmpty()) {
                    item { TextbookEmptyState(query = searchQuery) }
                } else {
                    items(filteredProcesses, key = { it.id }) { process ->
                        CellProcessCard(
                            process = process,
                            onOpen3DLink = onOpen3DLink
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun ChapterCard(
    chapter: TextbookChapter,
    completedLessonIds: Set<String>,
    onSelectLesson: (String) -> Unit
) {
    val accent = Color(chapter.accentHex)
    val doneInChapter = chapter.lessons.count { completedLessonIds.contains(it.id) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = AtlasSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("textbook_chapter_${chapter.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                AtlasArtwork(
                    resId = chapter.bannerRes,
                    contentDescription = chapter.title,
                    aspectRatioValue = 16f / 7.5f
                )
                Surface(
                    shape = CircleShape,
                    color = AtlasObsidian.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "Розділ ${chapter.number}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = AtlasObsidian.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, AtlasGlassBorder),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "$doneInChapter/${chapter.lessons.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (doneInChapter == chapter.lessons.size) AtlasSuccess else AtlasTextPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AtlasTextPrimary
                )
                Text(
                    text = chapter.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = AtlasTextSecondary
                )
            }

            HorizontalDivider(color = AtlasGlassBorder)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                chapter.lessons.forEach { lesson ->
                    val isDone = completedLessonIds.contains(lesson.id)
                    Surface(
                        onClick = { onSelectLesson(lesson.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = AtlasSurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (isDone) AtlasSuccess.copy(alpha = 0.45f) else AtlasGlassBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("textbook_lesson_${lesson.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                contentDescription = if (isDone) "Прочитано" else "Не прочитано",
                                tint = if (isDone) AtlasSuccess else AtlasTextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = lesson.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AtlasTextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (lesson.readMinutes >= 20) {
                                        Surface(
                                            shape = CircleShape,
                                            color = AtlasWarning.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, AtlasWarning.copy(alpha = 0.45f))
                                        ) {
                                            Text(
                                                text = "${lesson.readMinutes} хв • ${lesson.articleSections.size} розд.",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = AtlasWarning,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "${lesson.readMinutes} ${stringResource(R.string.textbook_read_time)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AtlasTextSecondary
                                        )
                                    }
                                    Text(
                                        text = "• ${lesson.links3D.size} 3D",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AtlasCyan
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Відкрити урок",
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CellProcessCard(
    process: CellProcess,
    onOpen3DLink: (Textbook3DLink) -> Unit
) {
    val accent = Color(process.accentHex)
    var expanded by remember(process.id) { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = AtlasSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cell_process_card_${process.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = process.categoryUk,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = if (expanded) "Згорнути" else "Детальніше",
                    style = MaterialTheme.typography.labelMedium,
                    color = AtlasCyan
                )
            }

            if (expanded) {
                AtlasArtwork(
                    resId = process.illustrationRes,
                    contentDescription = process.title,
                    aspectRatioValue = 16f / 8f
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = process.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AtlasTextPrimary
                )
                Text(
                    text = process.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = accent
                )
            }

            Text(
                text = process.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = AtlasTextPrimary
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accent.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.30f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = stringResource(R.string.section_purpose),
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = process.purposeUk,
                        style = MaterialTheme.typography.bodySmall,
                        color = AtlasTextPrimary
                    )
                }
            }

            Text(
                text = "Енергія: ${process.energyBalance}",
                style = MaterialTheme.typography.labelMedium,
                color = AtlasTextSecondary
            )

            if (expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Етапи процесу",
                        style = MaterialTheme.typography.titleSmall,
                        color = AtlasTextPrimary
                    )
                    process.steps.forEachIndexed { idx, step ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.20f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = accent
                                )
                            }
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodySmall,
                                color = AtlasTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AtlasWarning.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, AtlasWarning.copy(alpha = 0.32f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = null,
                            tint = AtlasWarning,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Якщо процес порушується",
                                style = MaterialTheme.typography.labelLarge,
                                color = AtlasWarning,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = process.disruptionUk,
                                style = MaterialTheme.typography.bodySmall,
                                color = AtlasTextPrimary
                            )
                        }
                    }
                }
            }

            // 3D Jump Chips for participating organelles
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = {
                        onOpen3DLink(
                            Textbook3DLink(
                                label = process.title,
                                highlightPartIds = process.organelleIds.toSet(),
                                layerMode = LayerMode.CELL,
                                focusCamera = AnatomyRepository.DEFAULT_CELL_CAMERA
                            )
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = AtlasObsidian
                    ),
                    modifier = Modifier.testTag("process_show_all_3d_${process.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ViewInAr,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Органели в 3D", style = MaterialTheme.typography.labelLarge)
                }

                process.organelleIds.forEach { orgId ->
                    val orgName = AnatomyRepository.findPart(orgId)?.nameUk ?: return@forEach
                    OutlinedButton(
                        onClick = { onOpen3DLink(Textbook3DLink(label = orgName, partId = orgId)) },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        border = BorderStroke(1.dp, AtlasGlassBorder)
                    ) {
                        Text(
                            text = orgName,
                            style = MaterialTheme.typography.labelMedium,
                            color = AtlasTextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LessonReaderView(
    lesson: TextbookLesson,
    isCompleted: Boolean,
    onBack: () -> Unit,
    onToggleCompleted: () -> Unit,
    onOpen3DLink: (Textbook3DLink) -> Unit,
    onNavigateToLesson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val allLessons = remember { CellProcessesAndTextbookData.allLessons }
    val idx = allLessons.indexOfFirst { it.id == lesson.id }
    val prevLesson = if (idx > 0) allLessons[idx - 1] else null
    val nextLesson = if (idx in 0 until allLessons.lastIndex) allLessons[idx + 1] else null
    val chapter = remember(lesson.id) { CellProcessesAndTextbookData.findChapterForLesson(lesson.id) }
    val accent = Color(chapter?.accentHex ?: 0xFF38BDF8)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AtlasObsidian)
            .statusBarsPadding()
    ) {
        // Top reader bar
        Surface(
            color = AtlasSurfaceElevated,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("lesson_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад до розділів",
                        tint = AtlasTextPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chapter?.let { "Розділ ${it.number} • ${it.title}" } ?: "Підручник",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = AtlasTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onToggleCompleted,
                    modifier = Modifier.testTag("lesson_mark_done_icon")
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                        contentDescription = if (isCompleted) "Прочитано" else "Позначити прочитаним",
                        tint = if (isCompleted) AtlasSuccess else AtlasTextSecondary
                    )
                }
            }
        }
        HorizontalDivider(color = AtlasGlassBorder)

        // Scrollable lesson body
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AtlasArtwork(
                resId = lesson.heroRes,
                contentDescription = lesson.title,
                aspectRatioValue = 16f / 9f
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${lesson.readMinutes} ${stringResource(R.string.textbook_read_time)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = AtlasTextPrimary
                )
                Text(
                    text = lesson.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AtlasTextSecondary
                )
            }

            // Overview
            Text(
                text = lesson.overview,
                style = MaterialTheme.typography.bodyLarge,
                color = AtlasTextPrimary
            )

            // Interactive 3D Deep-Links card
            if (lesson.links3D.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = AtlasCyan.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, AtlasCyan.copy(alpha = 0.40f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ViewInAr,
                                contentDescription = null,
                                tint = AtlasCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Побачити деталі в 3D",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = AtlasCyan
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            lesson.links3D.forEachIndexed { linkIdx, link ->
                                Button(
                                    onClick = { onOpen3DLink(link) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AtlasCyan,
                                        contentColor = AtlasObsidian
                                    ),
                                    modifier = Modifier.testTag("lesson_3d_link_${lesson.id}_$linkIdx")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ViewInAr,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = link.label,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // "Для чого це потрібно" card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = AtlasCellTeal.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, AtlasCellTeal.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.section_purpose),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = AtlasCellTeal
                    )
                    Text(
                        text = lesson.purposeBlock,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtlasTextPrimary
                    )
                }
            }

            // Long-form editorial article sections (~20 min reads)
            if (lesson.articleSections.isNotEmpty()) {
                lesson.articleSections.forEach { section ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = AtlasSurface,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = section.heading,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                            section.paragraphs.forEach { paragraph ->
                                Text(
                                    text = paragraph,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
                                    ),
                                    color = AtlasTextPrimary
                                )
                            }
                            if (section.callout.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = AtlasCyan.copy(alpha = 0.10f),
                                    border = BorderStroke(1.dp, AtlasCyan.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = section.callout,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = AtlasTextPrimary,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Mechanism steps
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = AtlasSurface,
                border = BorderStroke(1.dp, AtlasGlassBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = lesson.mechanismTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    lesson.mechanismSteps.forEachIndexed { stepIdx, step ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.20f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${stepIdx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accent
                                )
                            }
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AtlasTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Disruption warning
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = AtlasWarning.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, AtlasWarning.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.WarningAmber,
                        contentDescription = null,
                        tint = AtlasWarning,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Що буває при порушенні",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = AtlasWarning
                        )
                        Text(
                            text = lesson.disruptionNote,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AtlasTextPrimary
                        )
                    }
                }
            }

            // Key Terms
            if (lesson.keyTerms.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = AtlasSurface,
                    border = BorderStroke(1.dp, AtlasGlassBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Ключові терміни",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = AtlasCyan
                        )
                        lesson.keyTerms.forEach { (term, def) ->
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = term,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AtlasTextPrimary
                                )
                                Text(
                                    text = def,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AtlasTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Fun fact
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = AtlasSurfaceElevated,
                border = BorderStroke(1.dp, AtlasCyan.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = AtlasCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = stringResource(R.string.section_facts),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = AtlasCyan
                        )
                        Text(
                            text = lesson.interestingFact,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AtlasTextPrimary
                        )
                    }
                }
            }

            // Mark completed primary button
            Button(
                onClick = onToggleCompleted,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lesson_mark_done_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCompleted) AtlasSuccess else AtlasCyan,
                    contentColor = AtlasObsidian
                )
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isCompleted) {
                        stringResource(R.string.textbook_mark_done)
                    } else {
                        stringResource(R.string.textbook_mark_read)
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            // Previous / Next Lesson
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (prevLesson != null) {
                    OutlinedButton(
                        onClick = { onNavigateToLesson(prevLesson.id) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AtlasGlassBorder)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = AtlasTextPrimary
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.textbook_prev_lesson),
                            color = AtlasTextPrimary,
                            maxLines = 1
                        )
                    }
                }
                if (nextLesson != null) {
                    Button(
                        onClick = { onNavigateToLesson(nextLesson.id) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AtlasSurfaceElevated,
                            contentColor = AtlasCyan
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.textbook_next_lesson),
                            maxLines = 1
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun TextbookEmptyState(query: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = AtlasSurface,
        border = BorderStroke(1.dp, AtlasGlassBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = AtlasTextMuted,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = "За запитом «$query» нічого не знайдено",
                style = MaterialTheme.typography.titleSmall,
                color = AtlasTextPrimary
            )
            Text(
                text = "Спробуйте «АТФ», «мітоз», «череп» або «серце»",
                style = MaterialTheme.typography.bodySmall,
                color = AtlasTextSecondary
            )
        }
    }
}
