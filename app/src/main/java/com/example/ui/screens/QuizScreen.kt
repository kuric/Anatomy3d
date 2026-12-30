package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnatomyRepository
import com.example.data.InteractionTool
import com.example.data.LayerMode
import com.example.data.QuizCategory
import com.example.data.QuizMode
import com.example.data.QuizResultRecord
import com.example.gl.AnatomyGLView
import com.example.gl.HighlightOverride
import com.example.ui.QuizUiState
import com.example.ui.components.ThemeToggleButton
import com.example.ui.theme.AtlasBoneIvory
import com.example.ui.theme.AtlasCellTeal
import com.example.ui.theme.AtlasCyan
import com.example.ui.theme.AtlasError
import com.example.ui.theme.AtlasErrorContainer
import com.example.ui.theme.AtlasGlass
import com.example.ui.theme.AtlasGlassBorder
import com.example.ui.theme.AtlasObsidian
import com.example.ui.theme.AtlasOrganCoral
import com.example.ui.theme.AtlasSuccess
import com.example.ui.theme.AtlasSuccessContainer
import com.example.ui.theme.AtlasSurface
import com.example.ui.theme.AtlasSurfaceElevated
import com.example.ui.theme.AtlasTextPrimary
import com.example.ui.theme.AtlasTextSecondary
import com.example.ui.theme.AtlasWarning

@Composable
fun QuizScreen(
    state: QuizUiState,
    onSelectCategory: (QuizCategory) -> Unit,
    onSelectMode: (QuizMode) -> Unit,
    onSelectLimit: (Int?) -> Unit,
    onStartQuiz: (QuizCategory, QuizMode) -> Unit,
    onAnswerClassic: (Int) -> Unit,
    onTypedLatinChange: (String) -> Unit,
    onSubmitLatin: () -> Unit,
    onAnswer3D: (String?) -> Unit,
    onToggleHint: () -> Unit,
    onResetQuizCamera: () -> Unit,
    onNextQuestion: () -> Unit,
    onExitSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.isSessionActive) {
        BackHandler { onExitSession() }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        when {
            state.isSessionActive && state.isSessionFinished -> {
                QuizFinishedView(
                    state = state,
                    onRestart = { onStartQuiz(state.selectedCategory, state.selectedMode) },
                    onBackToHub = onExitSession
                )
            }
            state.isSessionActive && state.currentQuestion != null -> {
                ActiveQuizSessionView(
                    state = state,
                    onAnswerClassic = onAnswerClassic,
                    onTypedLatinChange = onTypedLatinChange,
                    onSubmitLatin = onSubmitLatin,
                    onAnswer3D = onAnswer3D,
                    onToggleHint = onToggleHint,
                    onResetQuizCamera = onResetQuizCamera,
                    onNextQuestion = onNextQuestion,
                    onExit = onExitSession
                )
            }
            else -> {
                QuizHubView(
                    state = state,
                    onSelectCategory = onSelectCategory,
                    onSelectMode = onSelectMode,
                    onSelectLimit = onSelectLimit,
                    onStartQuiz = onStartQuiz
                )
            }
        }
    }
}

@Composable
private fun QuizHubView(
    state: QuizUiState,
    onSelectCategory: (QuizCategory) -> Unit,
    onSelectMode: (QuizMode) -> Unit,
    onSelectLimit: (Int?) -> Unit,
    onStartQuiz: (QuizCategory, QuizMode) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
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
                        text = "Екзамен і тести",
                        style = MaterialTheme.typography.displaySmall,
                        color = AtlasTextPrimary
                    )
                    Text(
                        text = "Повний курс анатомії, клітин, імунології, мікробіології, вірусів і фагів",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtlasTextSecondary
                    )
                }
                ThemeToggleButton()
            }
        }

        // Scoreboard Overview Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = AtlasSurface,
                border = BorderStroke(1.dp, AtlasCyan.copy(alpha = 0.28f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatColumn(
                        icon = Icons.Filled.Quiz,
                        value = state.totalQuizzesCompleted.toString(),
                        label = "Пройдено",
                        tint = AtlasCyan
                    )
                    StatColumn(
                        icon = Icons.Filled.EmojiEvents,
                        value = "${state.bestAccuracyPercent}%",
                        label = "Рекорд",
                        tint = AtlasWarning
                    )
                    StatColumn(
                        icon = Icons.Filled.LocalFireDepartment,
                        value = state.bestStreakEver.toString(),
                        label = "Найкраща серія",
                        tint = AtlasOrganCoral
                    )
                }
            }
        }

        // Mode Switcher: Classic Options vs Interactive Find in 3D OpenGL ES!
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Формат тесту",
                    style = MaterialTheme.typography.titleSmall,
                    color = AtlasTextSecondary
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    QuizMode.entries.forEachIndexed { index, mode ->
                        val selected = state.selectedMode == mode
                        SegmentedButton(
                            selected = selected,
                            onClick = { onSelectMode(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index, QuizMode.entries.size),
                            modifier = Modifier.testTag("quiz_mode_${mode.name.lowercase()}"),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = AtlasCyan,
                                activeContentColor = AtlasObsidian,
                                inactiveContainerColor = AtlasSurface,
                                inactiveContentColor = AtlasTextSecondary
                            ),
                            icon = {
                                Icon(
                                    imageVector = when (mode) {
                                        QuizMode.FIND_IN_3D -> Icons.Filled.TouchApp
                                        QuizMode.TYPE_LATIN -> Icons.Filled.TextFields
                                        QuizMode.CLASSIC -> Icons.Filled.Quiz
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        ) {
                            Text(mode.titleUk, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                Text(
                    text = when (state.selectedMode) {
                        QuizMode.FIND_IN_3D -> "Обертай OpenGL ES 3D-модель та торкайся потрібної кістки, органу чи органели напряму"
                        QuizMode.TYPE_LATIN -> "Дивись на підсвічену кістку в 3D і вводь її офіційну латинську назву (Terminologia Anatomica)"
                        QuizMode.CLASSIC -> "Обирай правильну відповідь із 4 варіантів із 3D-підказкою на моделі"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = AtlasTextSecondary
                )
            }
        }

        // Session Length Switcher (works for all 3 modes!)
        item {
            val limitOptions = listOf(15 to "15", 30 to "30", 50 to "50", null to "Усі")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Кількість запитань у раунді",
                    style = MaterialTheme.typography.titleSmall,
                    color = AtlasTextSecondary
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    limitOptions.forEachIndexed { index, (value, label) ->
                        val selected = state.selectedQuestionLimit == value
                        SegmentedButton(
                            selected = selected,
                            onClick = { onSelectLimit(value) },
                            shape = SegmentedButtonDefaults.itemShape(index, limitOptions.size),
                            modifier = Modifier.testTag("quiz_limit_${value ?: "all"}"),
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
        }

        // Category Selection Cards
        item {
            Text(
                text = "Обери тему",
                style = MaterialTheme.typography.titleSmall,
                color = AtlasTextSecondary
            )
        }

        val visibleCategories = QuizCategory.entries.filter { cat ->
            if (state.selectedMode == QuizMode.TYPE_LATIN) {
                cat == QuizCategory.BONE_NAMES
            } else {
                AnatomyRepository.quizCountFor(cat, state.selectedMode) > 0
            }
        }
        items(visibleCategories) { category ->
            val count = AnatomyRepository.quizCountFor(category, state.selectedMode)
            val (icon, accent) = when (category) {
                QuizCategory.ALL -> Icons.Filled.Quiz to AtlasCyan
                QuizCategory.BONE_NAMES -> Icons.Filled.Biotech to AtlasBoneIvory
                QuizCategory.ORGAN_LOCATION -> Icons.Filled.LocationOn to AtlasOrganCoral
                QuizCategory.ORGAN_FUNCTIONS -> Icons.Filled.Lightbulb to AtlasCellTeal
                QuizCategory.NEURO_MUSCLES_TISSUES -> Icons.Filled.Psychology to Color(0xFFA78BFA)
                QuizCategory.MICROBIOLOGY -> Icons.Filled.Science to Color(0xFF10B981)
                QuizCategory.VIROLOGY_GENETICS -> Icons.Filled.Shield to Color(0xFF818CF8)
                QuizCategory.IMMUNOLOGY -> Icons.Filled.HealthAndSafety to Color(0xFF34D399)
            }
            QuizCategoryCard(
                category = category,
                questionCount = count,
                icon = icon,
                accent = accent,
                selected = state.selectedCategory == category,
                onClick = {
                    onSelectCategory(category)
                    onStartQuiz(category, state.selectedMode)
                }
            )
        }

        // Recent Results History
        if (state.recentResults.isNotEmpty()) {
            item {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Останні результати",
                    style = MaterialTheme.typography.titleSmall,
                    color = AtlasTextSecondary
                )
            }
            items(state.recentResults, key = { it.id }) { rec ->
                RecentResultRow(rec)
            }
        }
    }
}

@Composable
private fun StatColumn(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = AtlasTextPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = AtlasTextSecondary
        )
    }
}

@Composable
private fun QuizCategoryCard(
    category: QuizCategory,
    questionCount: Int,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quiz_cat_${category.name.lowercase()}"),
        shape = RoundedCornerShape(20.dp),
        color = AtlasSurface,
        border = BorderStroke(1.dp, if (selected) accent.copy(alpha = 0.6f) else AtlasGlassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = category.titleUk,
                    style = MaterialTheme.typography.titleMedium,
                    color = AtlasTextPrimary
                )
                Text(
                    text = category.subtitleUk,
                    style = MaterialTheme.typography.bodySmall,
                    color = AtlasTextSecondary
                )
                Text(
                    text = if (questionCount >= 100) "$questionCount запитань у базі" else "$questionCount запитань",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Почати тест",
                    tint = AtlasObsidian,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun RecentResultRow(record: QuizResultRecord) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = AtlasSurfaceElevated,
        border = BorderStroke(1.dp, AtlasGlassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(record.categoryName, style = MaterialTheme.typography.titleSmall, color = AtlasTextPrimary)
                Text(record.modeName, style = MaterialTheme.typography.bodySmall, color = AtlasTextSecondary)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${record.score}/${record.total}",
                    style = MaterialTheme.typography.titleMedium,
                    color = AtlasCyan
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (record.accuracyPercent >= 70) AtlasSuccessContainer else AtlasErrorContainer
                ) {
                    Text(
                        text = "${record.accuracyPercent}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (record.accuracyPercent >= 70) AtlasSuccess else AtlasError,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveQuizSessionView(
    state: QuizUiState,
    onAnswerClassic: (Int) -> Unit,
    onTypedLatinChange: (String) -> Unit,
    onSubmitLatin: () -> Unit,
    onAnswer3D: (String?) -> Unit,
    onToggleHint: () -> Unit,
    onResetQuizCamera: () -> Unit,
    onNextQuestion: () -> Unit,
    onExit: () -> Unit
) {
    val question = state.currentQuestion ?: return
    val progress = (state.currentIndex + 1).toFloat() / state.questions.size.coerceAtLeast(1)

    // Compute dynamic 3D highlights (cyan prompt highlight, emerald correct, coral wrong!)
    val customHighlights = buildMap {
        fun putExpanded(rawId: String, r: Float, g: Float, b: Float, strength: Float) {
            AnatomyRepository.expandPartIdsForHighlight(setOf(rawId)).forEach { meshId ->
                put(meshId, HighlightOverride(meshId, r, g, b, strength))
            }
        }
        if (question.mode == QuizMode.FIND_IN_3D) {
            if (state.isAnswered) {
                question.targetPartId?.let { target ->
                    putExpanded(target, 0.20f, 0.85f, 0.58f, 0.72f)
                }
                if (!state.isCurrentAnswerCorrect && state.tapped3DPartId != null) {
                    putExpanded(state.tapped3DPartId, 0.98f, 0.44f, 0.44f, 0.72f)
                }
            }
        } else {
            if (question.showTargetHighlightedIn3D && question.targetPartId != null) {
                val target = question.targetPartId
                when {
                    !state.isAnswered -> putExpanded(target, 0.22f, 0.74f, 0.98f, 0.65f)
                    state.isCurrentAnswerCorrect -> putExpanded(target, 0.20f, 0.85f, 0.58f, 0.72f)
                    else -> putExpanded(target, 0.98f, 0.72f, 0.20f, 0.72f)
                }
            }
        }
    }

    val xrayAlpha = if (question.layerModeFor3D == LayerMode.ORGANS) 0.20f else 0.96f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Header + Progress + Score & Streak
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
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("quiz_exit_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад",
                        tint = AtlasTextPrimary
                    )
                }

                Text(
                    text = "Питання ${state.currentIndex + 1} / ${state.questions.size}",
                    style = MaterialTheme.typography.titleMedium,
                    color = AtlasTextPrimary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = AtlasCyan.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, AtlasCyan.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "Рахунок: ${state.score}",
                            style = MaterialTheme.typography.labelMedium,
                            color = AtlasCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    if (state.streak >= 2) {
                        Surface(
                            shape = CircleShape,
                            color = AtlasOrganCoral.copy(alpha = 0.2f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    Icons.Filled.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = AtlasOrganCoral,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${state.streak}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AtlasOrganCoral
                                )
                            }
                        }
                    }
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = AtlasCyan,
                trackColor = AtlasSurfaceElevated
            )
        }

        // Embedded Interactive OpenGL ES 3D Canvas!
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(if (question.mode == QuizMode.FIND_IN_3D) 310.dp else 210.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(AtlasObsidian)
        ) {
            AnatomyGLView(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("quiz_gl_viewport"),
                layerMode = question.layerModeFor3D,
                toolMode = InteractionTool.ORBIT,
                boneXrayAlpha = xrayAlpha,
                selectedPartId = null,
                hoveredPartId = null,
                customHighlights = customHighlights,
                cameraCommand = state.quizCameraCommand,
                onPartSelected = { hitId ->
                    if (question.mode == QuizMode.FIND_IN_3D) {
                        onAnswer3D(hitId)
                    }
                }
            )

            // Reset 3D view pill in top-right
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                shape = CircleShape,
                color = AtlasGlass,
                border = BorderStroke(1.dp, AtlasGlassBorder)
            ) {
                IconButton(onClick = onResetQuizCamera) {
                    Icon(
                        imageVector = Icons.Filled.CenterFocusStrong,
                        contentDescription = stringResource(R.string.action_reset_view),
                        tint = AtlasTextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Badge bottom-left indicating 3D interactivity
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
                shape = CircleShape,
                color = AtlasGlass,
                border = BorderStroke(1.dp, AtlasGlassBorder)
            ) {
                Text(
                    text = if (question.mode == QuizMode.FIND_IN_3D) {
                        "Обертай і торкнися потрібної структури"
                    } else {
                        "OpenGL ES · Обертай для огляду"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = AtlasCyan,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // Question Prompt Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = question.category.titleUk,
                style = MaterialTheme.typography.labelMedium,
                color = AtlasCellTeal
            )
            Text(
                text = question.prompt,
                style = MaterialTheme.typography.titleLarge,
                color = AtlasTextPrimary
            )

            // Optional Hint Button
            if (question.hintUk.isNotBlank() && !state.isAnswered) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onToggleHint,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AtlasWarning.copy(alpha = 0.45f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = null,
                            tint = AtlasWarning,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (state.showHint) question.hintUk else "Підказка",
                            style = MaterialTheme.typography.labelMedium,
                            color = AtlasWarning
                        )
                    }
                }
            }

            // Classic Mode Options
            if (question.mode == QuizMode.CLASSIC) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    question.options.forEachIndexed { idx, optionText ->
                        val isCorrectOption = idx == question.correctOptionIndex
                        val isSelectedOption = idx == state.selectedOptionIndex

                        val bgColor = when {
                            !state.isAnswered -> AtlasSurface
                            isCorrectOption -> AtlasSuccessContainer
                            isSelectedOption && !isCorrectOption -> AtlasErrorContainer
                            else -> AtlasSurface.copy(alpha = 0.6f)
                        }
                        val borderColor = when {
                            !state.isAnswered -> AtlasGlassBorder
                            isCorrectOption -> AtlasSuccess
                            isSelectedOption && !isCorrectOption -> AtlasError
                            else -> AtlasGlassBorder
                        }
                        val textColor = when {
                            !state.isAnswered -> AtlasTextPrimary
                            isCorrectOption -> AtlasSuccess
                            isSelectedOption && !isCorrectOption -> AtlasError
                            else -> AtlasTextSecondary
                        }

                        Surface(
                            onClick = { if (!state.isAnswered) onAnswerClassic(idx) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_option_$idx"),
                            shape = RoundedCornerShape(16.dp),
                            color = bgColor,
                            border = BorderStroke(1.dp, borderColor)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                    color = textColor,
                                    modifier = Modifier.weight(1f)
                                )
                                if (state.isAnswered && isCorrectOption) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = AtlasSuccess, modifier = Modifier.size(20.dp))
                                } else if (state.isAnswered && isSelectedOption && !isCorrectOption) {
                                    Icon(Icons.Filled.Cancel, contentDescription = null, tint = AtlasError, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Latin Typing Mode Input
            if (question.mode == QuizMode.TYPE_LATIN) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = state.typedLatinInput,
                        onValueChange = onTypedLatinChange,
                        enabled = !state.isAnswered,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_latin_input"),
                        shape = RoundedCornerShape(16.dp),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                        label = { Text("Назва кістки латиною") },
                        placeholder = { Text("Напр.: Femur або Os frontale") },
                        trailingIcon = {
                            if (state.typedLatinInput.isNotEmpty() && !state.isAnswered) {
                                IconButton(onClick = { onTypedLatinChange("") }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Очистити")
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Ascii,
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { if (!state.isAnswered) onSubmitLatin() }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AtlasCyan,
                            unfocusedBorderColor = AtlasGlassBorder,
                            focusedTextColor = AtlasTextPrimary,
                            unfocusedTextColor = AtlasTextPrimary,
                            disabledTextColor = if (state.isCurrentAnswerCorrect) AtlasSuccess else AtlasError,
                            disabledBorderColor = if (state.isCurrentAnswerCorrect) AtlasSuccess else AtlasError,
                            focusedLabelColor = AtlasCyan,
                            unfocusedLabelColor = AtlasTextSecondary
                        )
                    )
                    if (!state.isAnswered) {
                        Button(
                            onClick = onSubmitLatin,
                            enabled = state.typedLatinInput.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("quiz_submit_latin_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AtlasCyan,
                                contentColor = AtlasObsidian
                            )
                        ) {
                            Text("Перевірити", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Explanation & Next Button after Answering
            AnimatedVisibility(visible = state.isAnswered, enter = fadeIn()) {
                val tappedName = AnatomyRepository.findPart(state.tapped3DPartId)?.nameUk
                val targetName = AnatomyRepository.findPart(question.targetPartId)?.nameUk
                val bannerBg = if (state.isCurrentAnswerCorrect) AtlasSuccessContainer else AtlasErrorContainer
                val bannerAccent = if (state.isCurrentAnswerCorrect) AtlasSuccess else AtlasError

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = bannerBg,
                        border = BorderStroke(1.dp, bannerAccent.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = when {
                                    state.isCurrentAnswerCorrect && question.mode == QuizMode.TYPE_LATIN ->
                                        "Правильно! +1 бал · ${question.canonicalLatinAnswer}"
                                    state.isCurrentAnswerCorrect -> "Правильно! +1 бал"
                                    question.mode == QuizMode.TYPE_LATIN ->
                                        "Правильна назва: ${question.canonicalLatinAnswer}"
                                    question.mode == QuizMode.FIND_IN_3D && tappedName != null && targetName != null ->
                                        "Ви натиснули: $tappedName. Правильно: $targetName"
                                    else -> "Не зовсім так"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = bannerAccent
                            )
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = AtlasTextPrimary
                            )
                        }
                    }

                    Button(
                        onClick = onNextQuestion,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("quiz_next_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AtlasCyan,
                            contentColor = AtlasObsidian
                        )
                    ) {
                        Text(
                            text = if (state.currentIndex + 1 == state.questions.size) {
                                stringResource(R.string.quiz_finish)
                            } else {
                                stringResource(R.string.quiz_next)
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizFinishedView(
    state: QuizUiState,
    onRestart: () -> Unit,
    onBackToHub: () -> Unit
) {
    val total = state.questions.size.coerceAtLeast(1)
    val accuracy = (state.score.toFloat() / total).coerceIn(0f, 1f)
    val percent = (accuracy * 100).toInt()
    val verdict = when {
        percent >= 90 -> "Блискучий результат! Ви справжній знавець анатомії."
        percent >= 70 -> "Чудова робота! Добре знання скелета та органів."
        percent >= 45 -> "Непоганий початок! Спробуйте ще раз у 3D-атласі."
        else -> "Варто переглянути 3D-модель та повторити основні кістки й органи."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.quiz_score_label),
            style = MaterialTheme.typography.labelLarge,
            color = AtlasCyan
        )
        Spacer(Modifier.height(16.dp))

        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { accuracy },
                modifier = Modifier.size(152.dp),
                strokeWidth = 10.dp,
                color = if (percent >= 70) AtlasSuccess else AtlasCyan,
                trackColor = AtlasSurfaceElevated
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.displaySmall,
                    color = AtlasTextPrimary
                )
                Text(
                    text = "${state.score} з ${state.questions.size}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AtlasTextSecondary
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = verdict,
            style = MaterialTheme.typography.titleMedium,
            color = AtlasTextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = AtlasSurface,
            border = BorderStroke(1.dp, AtlasGlassBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatColumn(Icons.Filled.EmojiEvents, "${state.bestAccuracyPercent}%", "Найкращий %", AtlasWarning)
                StatColumn(Icons.Filled.LocalFireDepartment, "${state.bestStreakInSession}", "Серія", AtlasOrganCoral)
            }
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onRestart,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("quiz_restart_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AtlasCyan, contentColor = AtlasObsidian)
        ) {
            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.quiz_restart), style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onBackToHub,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("quiz_hub_button"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, AtlasGlassBorder)
        ) {
            Text("До вибору вікторини", style = MaterialTheme.typography.labelLarge, color = AtlasTextPrimary)
        }
    }
}
