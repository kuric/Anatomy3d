package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.QuizCategory
import com.example.data.RoadmapData
import com.example.data.RoadmapStage
import com.example.data.RoadmapStep
import com.example.data.RoadmapStepKind
import com.example.data.Textbook3DLink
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

private fun isStepDone(
    step: RoadmapStep,
    completedLessonIds: Set<String>,
    completedRoadmapStepIds: Set<String>
): Boolean = completedRoadmapStepIds.contains(step.id) ||
    (step.targetLessonId != null && completedLessonIds.contains(step.targetLessonId))

/**
 * Emits the complete interactive Learning Roadmap directly inside the Textbook LazyColumn.
 */
fun LazyListScope.roadmapListContent(
    completedLessonIds: Set<String>,
    completedRoadmapStepIds: Set<String>,
    onToggleStepCompleted: (RoadmapStep) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpen3DLink: (Textbook3DLink) -> Unit,
    onOpenProcessesTab: () -> Unit,
    onOpenQuizCategory: (QuizCategory) -> Unit
) {
    val stages = RoadmapData.stages
    val allSteps = RoadmapData.allSteps
    val doneSteps = allSteps.count { isStepDone(it, completedLessonIds, completedRoadmapStepIds) }
    val doneStages = stages.count { st ->
        st.steps.all { isStepDone(it, completedLessonIds, completedRoadmapStepIds) }
    }
    val nextStep = allSteps.firstOrNull { !isStepDone(it, completedLessonIds, completedRoadmapStepIds) }
    val nextStage = nextStep?.let { target -> stages.firstOrNull { it.steps.any { s -> s.id == target.id } } }

    item(key = "roadmap_hero") {
        RoadmapHeroCard(
            doneSteps = doneSteps,
            totalSteps = allSteps.size,
            doneStages = doneStages,
            totalStages = stages.size,
            nextStep = nextStep,
            nextStage = nextStage,
            onLaunchStep = { step ->
                when (step.kind) {
                    RoadmapStepKind.LESSON -> step.targetLessonId?.let(onOpenLesson)
                    RoadmapStepKind.ATLAS_3D -> step.link3D?.let(onOpen3DLink)
                    RoadmapStepKind.PROCESSES -> onOpenProcessesTab()
                    RoadmapStepKind.QUIZ -> onOpenQuizCategory(step.quizCategory ?: QuizCategory.ALL)
                }
            }
        )
    }

    items(stages, key = { it.id }) { stage ->
        RoadmapStageCard(
            stage = stage,
            isLastStage = stage.order == stages.size,
            completedLessonIds = completedLessonIds,
            completedRoadmapStepIds = completedRoadmapStepIds,
            onToggleStepCompleted = onToggleStepCompleted,
            onOpenLesson = onOpenLesson,
            onOpen3DLink = onOpen3DLink,
            onOpenProcessesTab = onOpenProcessesTab,
            onOpenQuizCategory = onOpenQuizCategory
        )
    }
}

@Composable
private fun RoadmapHeroCard(
    doneSteps: Int,
    totalSteps: Int,
    doneStages: Int,
    totalStages: Int,
    nextStep: RoadmapStep?,
    nextStage: RoadmapStage?,
    onLaunchStep: (RoadmapStep) -> Unit
) {
    val progress = if (totalSteps == 0) 0f else doneSteps.toFloat() / totalSteps.toFloat()
    val percent = (progress * 100f).toInt()

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = AtlasSurface,
        border = BorderStroke(1.dp, AtlasCyan.copy(alpha = 0.40f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("roadmap_hero_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            AtlasCyan.copy(alpha = 0.14f),
                            AtlasSurface,
                            AtlasCellTeal.copy(alpha = 0.08f)
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AtlasCyan.copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Route,
                            contentDescription = null,
                            tint = AtlasCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Роадмап навчання",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AtlasTextPrimary
                        )
                        Text(
                            text = "Від основ 3D до ДНК, вірусів і фагів",
                            style = MaterialTheme.typography.bodySmall,
                            color = AtlasTextSecondary
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = AtlasObsidian.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, AtlasSuccess.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "$percent%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = AtlasSuccess,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = AtlasSuccess,
                trackColor = AtlasSurfaceElevated
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val longCount = com.example.data.CellProcessesAndTextbookData.allLessons.count { it.readMinutes > 20 }
                RoadmapStatChip("Етапи", "$doneStages / $totalStages", AtlasCyan, Modifier.weight(1f))
                RoadmapStatChip("Кроки", "$doneSteps / $totalSteps", AtlasSuccess, Modifier.weight(1f))
                RoadmapStatChip("Статті", "$longCount • >20 хв", AtlasWarning, Modifier.weight(1f))
            }

            if (nextStep != null && nextStage != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AtlasObsidian.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, Color(nextStage.accentHex).copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Наступний рекомендований крок • Етап ${nextStage.order}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(nextStage.accentHex)
                        )
                        Text(
                            text = nextStep.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = AtlasTextPrimary
                        )
                        Text(
                            text = nextStep.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = AtlasTextSecondary
                        )
                        Button(
                            onClick = { onLaunchStep(nextStep) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AtlasCyan,
                                contentColor = AtlasObsidian
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("roadmap_continue_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = when (nextStep.kind) {
                                    RoadmapStepKind.LESSON -> "Читати (~${nextStep.estimatedMinutes} хв)"
                                    RoadmapStepKind.ATLAS_3D -> "Відкрити в 3D"
                                    RoadmapStepKind.PROCESSES -> "Вивчати процеси"
                                    RoadmapStepKind.QUIZ -> "Пройти тест"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AtlasSuccess.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, AtlasSuccess.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Вітаємо! Ти пройшов усі $totalStages етапів екзаменаційного роадмапу «БіоАтлас 3D»!",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = AtlasSuccess,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RoadmapStatChip(
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = AtlasObsidian.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = tint,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = AtlasTextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun RoadmapStageCard(
    stage: RoadmapStage,
    isLastStage: Boolean,
    completedLessonIds: Set<String>,
    completedRoadmapStepIds: Set<String>,
    onToggleStepCompleted: (RoadmapStep) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpen3DLink: (Textbook3DLink) -> Unit,
    onOpenProcessesTab: () -> Unit,
    onOpenQuizCategory: (QuizCategory) -> Unit
) {
    val accent = Color(stage.accentHex)
    val doneInStage = stage.steps.count { isStepDone(it, completedLessonIds, completedRoadmapStepIds) }
    val allDone = doneInStage == stage.steps.size
    val progress = if (stage.steps.isEmpty()) 0f else doneInStage.toFloat() / stage.steps.size.toFloat()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("roadmap_stage_${stage.id}"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Timeline rail + stage circle node
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(34.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (allDone) AtlasSuccess else accent.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                if (allDone) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Етап завершено",
                        tint = AtlasObsidian,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = "${stage.order}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
            }
            if (!isLastStage) {
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(48.dp)
                        .background(if (allDone) AtlasSuccess.copy(alpha = 0.55f) else AtlasGlassBorder)
                )
            }
        }

        // Stage body card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = AtlasSurface,
            border = BorderStroke(
                1.dp,
                if (allDone) AtlasSuccess.copy(alpha = 0.45f) else accent.copy(alpha = 0.30f)
            ),
            modifier = Modifier.weight(1f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = accent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.42f))
                        ) {
                            Text(
                                text = stage.levelUk,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = AtlasSurfaceElevated
                        ) {
                            Text(
                                text = stage.estimatedHours,
                                style = MaterialTheme.typography.labelSmall,
                                color = AtlasTextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = "$doneInStage/${stage.steps.size}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (allDone) AtlasSuccess else AtlasTextPrimary
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = stage.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AtlasTextPrimary
                    )
                    Text(
                        text = stage.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = AtlasTextSecondary
                    )
                    Text(
                        text = "Мета: ${stage.goalUk}",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent.copy(alpha = 0.92f)
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape),
                    color = if (allDone) AtlasSuccess else accent,
                    trackColor = AtlasSurfaceElevated
                )

                HorizontalDivider(color = AtlasGlassBorder)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    stage.steps.forEach { step ->
                        val stepDone = isStepDone(step, completedLessonIds, completedRoadmapStepIds)
                        RoadmapStepRow(
                            step = step,
                            accent = accent,
                            isDone = stepDone,
                            onToggleDone = { onToggleStepCompleted(step) },
                            onOpen = {
                                when (step.kind) {
                                    RoadmapStepKind.LESSON -> step.targetLessonId?.let(onOpenLesson)
                                    RoadmapStepKind.ATLAS_3D -> step.link3D?.let(onOpen3DLink)
                                    RoadmapStepKind.PROCESSES -> onOpenProcessesTab()
                                    RoadmapStepKind.QUIZ -> onOpenQuizCategory(step.quizCategory ?: QuizCategory.ALL)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoadmapStepRow(
    step: RoadmapStep,
    accent: Color,
    isDone: Boolean,
    onToggleDone: () -> Unit,
    onOpen: () -> Unit
) {
    val kindIcon = when (step.kind) {
        RoadmapStepKind.LESSON -> Icons.Filled.MenuBook
        RoadmapStepKind.ATLAS_3D -> Icons.Filled.ViewInAr
        RoadmapStepKind.PROCESSES -> Icons.Filled.Biotech
        RoadmapStepKind.QUIZ -> Icons.Filled.Quiz
    }
    val kindLabel = when (step.kind) {
        RoadmapStepKind.LESSON -> "Стаття • ${step.estimatedMinutes} хв"
        RoadmapStepKind.ATLAS_3D -> "3D-практика • ${step.estimatedMinutes} хв"
        RoadmapStepKind.PROCESSES -> "Процеси клітини • ${step.estimatedMinutes} хв"
        RoadmapStepKind.QUIZ -> "Тест • ${step.estimatedMinutes} хв"
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AtlasSurfaceElevated,
        border = BorderStroke(
            1.dp,
            if (isDone) AtlasSuccess.copy(alpha = 0.45f) else AtlasGlassBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("roadmap_step_${step.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 2.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleDone,
                modifier = Modifier.testTag("roadmap_toggle_${step.id}")
            ) {
                Icon(
                    imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                    contentDescription = if (isDone) "Позначено виконаним" else "Позначити виконаним",
                    tint = if (isDone) AtlasSuccess else AtlasTextMuted,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDone) AtlasTextSecondary else AtlasTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = kindIcon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = kindLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            OutlinedButton(
                onClick = onOpen,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.testTag("roadmap_open_${step.id}")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Перейти до кроку",
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
