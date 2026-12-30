package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.example.data.AnatomyCategory
import com.example.data.AnatomyPart
import com.example.data.AnatomyRepository
import com.example.data.AppDestination
import com.example.data.InteractionTool
import com.example.data.LayerMode
import com.example.data.QuizCategory
import com.example.data.QuizMode
import com.example.data.QuizQuestion
import com.example.data.QuizResultRecord
import com.example.data.RoadmapStep
import com.example.data.SystemInteraction
import com.example.data.Textbook3DLink
import com.example.gl.CameraCommand
import com.example.gl.CameraCommandType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicLong

data class AtlasUiState(
    val layerMode: LayerMode = LayerMode.ALL,
    val toolMode: InteractionTool = InteractionTool.ORBIT,
    val showSkeleton: Boolean = true,
    val showConnective: Boolean = true,
    val showMuscles: Boolean = true,
    val showOrgans: Boolean = true,
    val boneXrayAlpha: Float = 0.94f,
    val connectiveAlpha: Float = 0.85f,
    val muscleAlpha: Float = 0.40f,
    val organsAlpha: Float = 1.0f,
    val isolatedOrganIds: Set<String> = emptySet(),
    val isLayersPanelOpen: Boolean = false,
    val selectedPartId: String? = null,
    val hoveredPartId: String? = null,
    val highlightedPartIds: Set<String> = emptySet(),
    val activeInteractionTitle: String? = null,
    val isIsolated: Boolean = false,
    val autoRotate: Boolean = false,
    val showBoneLabels: Boolean = true,
    val isDetailSheetExpanded: Boolean = false,
    val cameraCommand: CameraCommand? = null
) {
    val selectedPart: AnatomyPart? get() = AnatomyRepository.findPart(selectedPartId)
    val hoveredPart: AnatomyPart? get() = AnatomyRepository.findPart(hoveredPartId)
    val hasActiveOrganIsolation: Boolean get() = isolatedOrganIds.isNotEmpty()
}

data class QuizUiState(
    val selectedCategory: QuizCategory = QuizCategory.ALL,
    val selectedMode: QuizMode = QuizMode.CLASSIC,
    val selectedQuestionLimit: Int? = 15,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val isSessionActive: Boolean = false,
    val isSessionFinished: Boolean = false,
    val selectedOptionIndex: Int? = null,
    val typedLatinInput: String = "",
    val tapped3DPartId: String? = null,
    val isAnswered: Boolean = false,
    val isCurrentAnswerCorrect: Boolean = false,
    val score: Int = 0,
    val streak: Int = 0,
    val bestStreakInSession: Int = 0,
    val totalQuizzesCompleted: Int = 0,
    val bestAccuracyPercent: Int = 0,
    val bestStreakEver: Int = 0,
    val recentResults: List<QuizResultRecord> = emptyList(),
    val quizCameraCommand: CameraCommand? = null,
    val showHint: Boolean = false
) {
    val currentQuestion: QuizQuestion?
        get() = questions.getOrNull(currentIndex)
}

class AnatomyViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("anatomy3d_quiz_stats", Context.MODE_PRIVATE)
    private val commandIdGen = AtomicLong(1L)

    private val _currentDestination = MutableStateFlow(AppDestination.ATLAS_3D)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _atlasState = MutableStateFlow(AtlasUiState())
    val atlasState: StateFlow<AtlasUiState> = _atlasState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _catalogFilter = MutableStateFlow<AnatomyCategory?>(null)
    val catalogFilter: StateFlow<AnatomyCategory?> = _catalogFilter.asStateFlow()

    private val _quizState = MutableStateFlow(loadInitialQuizState())
    val quizState: StateFlow<QuizUiState> = _quizState.asStateFlow()

    private val _completedLessonIds = MutableStateFlow(
        prefs.getStringSet("completed_lessons", emptySet())?.toSet() ?: emptySet()
    )
    val completedLessonIds: StateFlow<Set<String>> = _completedLessonIds.asStateFlow()

    private val _completedRoadmapStepIds = MutableStateFlow(
        prefs.getStringSet("completed_roadmap_steps", emptySet())?.toSet() ?: emptySet()
    )
    val completedRoadmapStepIds: StateFlow<Set<String>> = _completedRoadmapStepIds.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(
        prefs.getBoolean("is_dark_theme", true)
    )
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    fun toggleTheme() {
        val next = !_isDarkTheme.value
        _isDarkTheme.value = next
        prefs.edit().putBoolean("is_dark_theme", next).apply()
    }

    private fun loadInitialQuizState(): QuizUiState {
        return QuizUiState(
            totalQuizzesCompleted = prefs.getInt("total_completed", 0),
            bestAccuracyPercent = prefs.getInt("best_accuracy", 0),
            bestStreakEver = prefs.getInt("best_streak", 0)
        )
    }

    private fun saveQuizStats(total: Int, bestAcc: Int, bestStreak: Int) {
        prefs.edit()
            .putInt("total_completed", total)
            .putInt("best_accuracy", bestAcc)
            .putInt("best_streak", bestStreak)
            .apply()
    }

    fun navigateTo(destination: AppDestination) {
        _currentDestination.value = destination
    }

    // ==================== ATLAS 3D ACTIONS ====================

    fun setLayerMode(mode: LayerMode) {
        val nextShowSkeleton = mode != LayerMode.CELL
        val nextShowConnective = mode == LayerMode.ALL || mode == LayerMode.SKELETON
        val nextShowOrgans = mode == LayerMode.ALL || mode == LayerMode.ORGANS
        val nextShowMuscles = mode == LayerMode.ALL
        val nextBoneAlpha = when (mode) {
            LayerMode.ORGANS -> 0.20f
            LayerMode.SKELETON -> 1.0f
            LayerMode.ALL -> 0.94f
            LayerMode.CELL -> 1.0f
        }
        val nextMuscleAlpha = if (mode == LayerMode.ALL) 0.40f else _atlasState.value.muscleAlpha
        val resetCam = if (mode == LayerMode.CELL) {
            AnatomyRepository.DEFAULT_CELL_CAMERA
        } else {
            AnatomyRepository.DEFAULT_BODY_CAMERA
        }
        _atlasState.update {
            it.copy(
                layerMode = mode,
                showSkeleton = nextShowSkeleton,
                showConnective = nextShowConnective,
                showMuscles = nextShowMuscles,
                showOrgans = nextShowOrgans,
                boneXrayAlpha = nextBoneAlpha,
                muscleAlpha = nextMuscleAlpha,
                isolatedOrganIds = emptySet(),
                selectedPartId = null,
                hoveredPartId = null,
                highlightedPartIds = emptySet(),
                activeInteractionTitle = null,
                isIsolated = false,
                isDetailSheetExpanded = false,
                isLayersPanelOpen = false,
                cameraCommand = CameraCommand(commandIdGen.incrementAndGet(), CameraCommandType.FOCUS, resetCam)
            )
        }
    }

    fun setToolMode(tool: InteractionTool) {
        _atlasState.update { it.copy(toolMode = tool) }
    }

    fun toggleBoneLabels() {
        _atlasState.update { it.copy(showBoneLabels = !it.showBoneLabels) }
    }

    fun toggleLessonCompleted(lessonId: String) {
        val updated = if (_completedLessonIds.value.contains(lessonId)) {
            _completedLessonIds.value - lessonId
        } else {
            _completedLessonIds.value + lessonId
        }
        _completedLessonIds.value = updated
        prefs.edit().putStringSet("completed_lessons", updated).apply()
    }

    fun toggleRoadmapStepCompleted(step: RoadmapStep) {
        val lessonId = step.targetLessonId
        val currentlyDone = _completedRoadmapStepIds.value.contains(step.id) ||
            (lessonId != null && _completedLessonIds.value.contains(lessonId))

        val updatedSteps = if (currentlyDone) {
            _completedRoadmapStepIds.value - step.id
        } else {
            _completedRoadmapStepIds.value + step.id
        }
        _completedRoadmapStepIds.value = updatedSteps

        val editor = prefs.edit().putStringSet("completed_roadmap_steps", updatedSteps)
        if (lessonId != null) {
            val updatedLessons = if (currentlyDone) {
                _completedLessonIds.value - lessonId
            } else {
                _completedLessonIds.value + lessonId
            }
            _completedLessonIds.value = updatedLessons
            editor.putStringSet("completed_lessons", updatedLessons)
        }
        editor.apply()
    }

    fun openQuizCategory(category: QuizCategory) {
        exitQuizSession()
        selectQuizCategory(category)
        _currentDestination.value = AppDestination.QUIZ
    }

    fun openTextbook3DLink(link: Textbook3DLink) {
        when {
            link.highlightPartIds.isNotEmpty() -> {
                val targetMode = link.layerMode ?: LayerMode.ALL
                val organIds = link.highlightPartIds.filter { id ->
                    AnatomyRepository.findPart(id)?.category == AnatomyCategory.ORGAN
                }.toSet()
                val firstCam = link.focusCamera
                    ?: link.highlightPartIds.firstOrNull()?.let { AnatomyRepository.findPart(it)?.focusCamera }
                    ?: if (targetMode == LayerMode.CELL) AnatomyRepository.DEFAULT_CELL_CAMERA else AnatomyRepository.DEFAULT_BODY_CAMERA
                _currentDestination.value = AppDestination.ATLAS_3D
                _atlasState.update {
                    it.copy(
                        layerMode = targetMode,
                        showSkeleton = targetMode != LayerMode.CELL,
                        showMuscles = false,
                        showOrgans = targetMode != LayerMode.CELL && targetMode != LayerMode.SKELETON,
                        boneXrayAlpha = if (targetMode == LayerMode.ORGANS) 0.22f else 0.94f,
                        isolatedOrganIds = if (organIds.size >= 2) organIds else emptySet(),
                        selectedPartId = null,
                        highlightedPartIds = AnatomyRepository.expandPartIdsForHighlight(link.highlightPartIds),
                        activeInteractionTitle = link.label,
                        isIsolated = false,
                        isLayersPanelOpen = false,
                        autoRotate = false,
                        isDetailSheetExpanded = false,
                        cameraCommand = CameraCommand(commandIdGen.incrementAndGet(), CameraCommandType.FOCUS, firstCam)
                    )
                }
            }
            link.partId != null -> focusOnPart(link.partId, openDetail = true)
            link.layerMode != null -> {
                _currentDestination.value = AppDestination.ATLAS_3D
                setLayerMode(link.layerMode)
                link.focusCamera?.let { cam ->
                    _atlasState.update {
                        it.copy(cameraCommand = CameraCommand(commandIdGen.incrementAndGet(), CameraCommandType.FOCUS, cam))
                    }
                }
            }
        }
    }

    fun setBoneXrayAlpha(alpha: Float) {
        _atlasState.update { it.copy(boneXrayAlpha = alpha.coerceIn(0.14f, 1.0f)) }
    }

    fun setMuscleAlpha(alpha: Float) {
        _atlasState.update {
            it.copy(
                muscleAlpha = alpha.coerceIn(0.14f, 1.0f),
                showMuscles = true
            )
        }
    }

    fun setOrgansAlpha(alpha: Float) {
        _atlasState.update {
            it.copy(
                organsAlpha = alpha.coerceIn(0.20f, 1.0f),
                showOrgans = true
            )
        }
    }

    fun setConnectiveAlpha(alpha: Float) {
        _atlasState.update {
            it.copy(
                connectiveAlpha = alpha.coerceIn(0.18f, 1.0f),
                showConnective = true
            )
        }
    }

    fun toggleSkeletonLayer() {
        _atlasState.update {
            it.copy(
                showSkeleton = !it.showSkeleton,
                layerMode = if (it.layerMode == LayerMode.CELL) LayerMode.ALL else it.layerMode
            )
        }
    }

    fun toggleConnectiveLayer() {
        _atlasState.update {
            val next = !it.showConnective
            it.copy(
                showConnective = next,
                layerMode = if (it.layerMode == LayerMode.CELL) LayerMode.ALL else it.layerMode,
                selectedPartId = if (!next && it.selectedPart?.category == AnatomyCategory.CONNECTIVE) null else it.selectedPartId
            )
        }
    }

    fun toggleMusclesLayer() {
        _atlasState.update {
            val next = !it.showMuscles
            it.copy(
                showMuscles = next,
                layerMode = if (it.layerMode == LayerMode.CELL) LayerMode.ALL else it.layerMode,
                selectedPartId = if (!next && it.selectedPart?.category == AnatomyCategory.MUSCLE) null else it.selectedPartId
            )
        }
    }

    fun toggleOrgansLayer() {
        _atlasState.update {
            val next = !it.showOrgans
            it.copy(
                showOrgans = next,
                layerMode = if (it.layerMode == LayerMode.CELL) LayerMode.ALL else it.layerMode,
                selectedPartId = if (!next && it.selectedPart?.category == AnatomyCategory.ORGAN) null else it.selectedPartId
            )
        }
    }

    fun toggleLayersPanel(open: Boolean? = null) {
        _atlasState.update {
            val next = open ?: !it.isLayersPanelOpen
            it.copy(
                isLayersPanelOpen = next,
                isDetailSheetExpanded = if (next) false else it.isDetailSheetExpanded
            )
        }
    }

    fun toggleOrganIsolation(organId: String) {
        _atlasState.update { state ->
            val current = state.isolatedOrganIds
            val updated = if (current.contains(organId)) current - organId else current + organId
            state.copy(
                layerMode = if (state.layerMode == LayerMode.CELL) LayerMode.ORGANS else state.layerMode,
                showOrgans = true,
                showMuscles = false,
                boneXrayAlpha = if (updated.isNotEmpty()) state.boneXrayAlpha.coerceAtMost(0.24f) else state.boneXrayAlpha,
                isolatedOrganIds = updated,
                isIsolated = false
            )
        }
    }

    fun isolateOrganGroup(organIds: Set<String>, title: String? = null) {
        val firstPart = organIds.firstOrNull()?.let { AnatomyRepository.findPart(it) }
        _atlasState.update {
            it.copy(
                layerMode = LayerMode.ORGANS,
                showOrgans = true,
                showSkeleton = true,
                showMuscles = false,
                boneXrayAlpha = 0.20f,
                organsAlpha = 1.0f,
                isolatedOrganIds = organIds,
                selectedPartId = null,
                highlightedPartIds = organIds,
                activeInteractionTitle = title,
                isIsolated = false,
                cameraCommand = firstPart?.let { p ->
                    CameraCommand(commandIdGen.incrementAndGet(), CameraCommandType.FOCUS, p.focusCamera.copy(distance = 1.45f))
                } ?: it.cameraCommand
            )
        }
    }

    fun clearOrganIsolation() {
        _atlasState.update {
            it.copy(
                isolatedOrganIds = emptySet(),
                highlightedPartIds = emptySet(),
                activeInteractionTitle = null,
                showOrgans = true
            )
        }
    }

    fun isolateSelectedOrganAndFocus() {
        val part = _atlasState.value.selectedPart ?: return
        if (part.category != AnatomyCategory.ORGAN) {
            toggleIsolate()
            return
        }
        _atlasState.update {
            val isAlreadySole = it.isolatedOrganIds == setOf(part.id)
            if (isAlreadySole) {
                it.copy(isolatedOrganIds = emptySet(), showMuscles = false)
            } else {
                it.copy(
                    layerMode = LayerMode.ORGANS,
                    showOrgans = true,
                    showMuscles = false,
                    showSkeleton = true,
                    boneXrayAlpha = 0.18f,
                    organsAlpha = 1.0f,
                    isolatedOrganIds = setOf(part.id),
                    isIsolated = false,
                    autoRotate = false,
                    cameraCommand = CameraCommand(commandIdGen.incrementAndGet(), CameraCommandType.FOCUS, part.focusCamera)
                )
            }
        }
    }

    fun toggleAutoRotate() {
        _atlasState.update { it.copy(autoRotate = !it.autoRotate) }
    }

    fun toggleIsolate() {
        _atlasState.update { it.copy(isIsolated = !it.isIsolated) }
    }

    fun onPartHovered(partId: String?) {
        _atlasState.update {
            if (it.hoveredPartId == partId) it else it.copy(hoveredPartId = partId)
        }
    }

    fun onPartSelected(partId: String?) {
        _atlasState.update {
            it.copy(
                selectedPartId = partId,
                highlightedPartIds = emptySet(),
                activeInteractionTitle = null,
                isIsolated = if (partId == null) false else it.isIsolated,
                isDetailSheetExpanded = false
            )
        }
    }

    fun expandDetailSheet(expanded: Boolean) {
        _atlasState.update { it.copy(isDetailSheetExpanded = expanded) }
    }

    fun clearSelection() {
        _atlasState.update {
            it.copy(
                selectedPartId = null,
                highlightedPartIds = emptySet(),
                activeInteractionTitle = null,
                isIsolated = false,
                isDetailSheetExpanded = false
            )
        }
    }

    fun focusOnPart(partId: String, openDetail: Boolean = false) {
        val part = AnatomyRepository.findPart(partId) ?: return
        val desiredLayer = when (part.category) {
            AnatomyCategory.CELL -> if (part.id == "bone_cells") LayerMode.SKELETON else LayerMode.CELL
            AnatomyCategory.ORGAN -> LayerMode.ORGANS
            AnatomyCategory.MUSCLE -> LayerMode.ALL
            AnatomyCategory.CONNECTIVE -> LayerMode.ALL
            AnatomyCategory.BONE -> if (_atlasState.value.layerMode == LayerMode.CELL) LayerMode.ALL else _atlasState.value.layerMode
        }
        val desiredBoneAlpha = when (part.category) {
            AnatomyCategory.ORGAN -> 0.22f
            AnatomyCategory.CONNECTIVE -> 0.65f
            else -> 0.96f
        }
        val showConnectiveNext = part.category == AnatomyCategory.CONNECTIVE || desiredLayer == LayerMode.SKELETON || desiredLayer == LayerMode.ALL
        val connectiveAlphaNext = if (part.category == AnatomyCategory.CONNECTIVE) 1.0f else _atlasState.value.connectiveAlpha
        val showMusclesNext = part.category == AnatomyCategory.MUSCLE
        val muscleAlphaNext = if (part.category == AnatomyCategory.MUSCLE) 0.94f else _atlasState.value.muscleAlpha
        _currentDestination.value = AppDestination.ATLAS_3D
        _atlasState.update {
            it.copy(
                layerMode = desiredLayer,
                showSkeleton = desiredLayer != LayerMode.CELL,
                showConnective = showConnectiveNext,
                showMuscles = showMusclesNext,
                showOrgans = desiredLayer != LayerMode.CELL && desiredLayer != LayerMode.SKELETON,
                boneXrayAlpha = desiredBoneAlpha,
                connectiveAlpha = connectiveAlphaNext,
                muscleAlpha = muscleAlphaNext,
                isolatedOrganIds = if (part.category == AnatomyCategory.ORGAN && it.isolatedOrganIds.isNotEmpty()) {
                    it.isolatedOrganIds + part.id
                } else {
                    emptySet()
                },
                selectedPartId = part.id,
                highlightedPartIds = AnatomyRepository.expandBoneGroupToIndividualIds(part.id),
                activeInteractionTitle = null,
                autoRotate = false,
                isLayersPanelOpen = false,
                isDetailSheetExpanded = openDetail,
                cameraCommand = CameraCommand(
                    id = commandIdGen.incrementAndGet(),
                    type = CameraCommandType.FOCUS,
                    target = part.focusCamera
                )
            )
        }
    }

    fun zoomToSelectedPart() {
        val part = _atlasState.value.selectedPart ?: return
        _atlasState.update {
            it.copy(
                autoRotate = false,
                cameraCommand = CameraCommand(
                    id = commandIdGen.incrementAndGet(),
                    type = CameraCommandType.FOCUS,
                    target = part.focusCamera
                )
            )
        }
    }

    fun showInteractionIn3D(interaction: SystemInteraction) {
        val boneAlpha = if (interaction.layerMode == LayerMode.ORGANS) 0.20f else 0.55f
        val organIds = interaction.involvedPartIds.filter { id ->
            AnatomyRepository.findPart(id)?.category == AnatomyCategory.ORGAN
        }.toSet()
        _currentDestination.value = AppDestination.ATLAS_3D
        _atlasState.update {
            it.copy(
                layerMode = interaction.layerMode,
                showSkeleton = interaction.layerMode != LayerMode.CELL,
                showMuscles = false,
                showOrgans = interaction.layerMode != LayerMode.CELL,
                boneXrayAlpha = boneAlpha,
                isolatedOrganIds = if (organIds.size >= 2) organIds else emptySet(),
                selectedPartId = null,
                highlightedPartIds = AnatomyRepository.expandPartIdsForHighlight(interaction.involvedPartIds.toSet()),
                activeInteractionTitle = interaction.title,
                isIsolated = false,
                isLayersPanelOpen = false,
                autoRotate = false,
                isDetailSheetExpanded = false,
                cameraCommand = CameraCommand(
                    id = commandIdGen.incrementAndGet(),
                    type = CameraCommandType.FOCUS,
                    target = interaction.focusCamera
                )
            )
        }
    }

    fun zoomStep(inward: Boolean) {
        _atlasState.update {
            it.copy(
                cameraCommand = CameraCommand(
                    id = commandIdGen.incrementAndGet(),
                    type = if (inward) CameraCommandType.ZOOM_IN else CameraCommandType.ZOOM_OUT
                )
            )
        }
    }

    fun resetCamera() {
        _atlasState.update {
            it.copy(
                isIsolated = false,
                cameraCommand = CameraCommand(
                    id = commandIdGen.incrementAndGet(),
                    type = CameraCommandType.RESET
                )
            )
        }
    }

    // ==================== CATALOG ====================

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCatalogFilter(category: AnatomyCategory?) {
        _catalogFilter.value = category
    }

    // ==================== QUIZ ACTIONS ====================

    fun selectQuizCategory(category: QuizCategory) {
        _quizState.update { it.copy(selectedCategory = category) }
    }

    fun selectQuizMode(mode: QuizMode) {
        _quizState.update { it.copy(selectedMode = mode) }
    }

    fun selectQuizLimit(limit: Int?) {
        _quizState.update { it.copy(selectedQuestionLimit = limit) }
    }

    fun startQuizSession(
        category: QuizCategory = _quizState.value.selectedCategory,
        mode: QuizMode = _quizState.value.selectedMode
    ) {
        val limit = _quizState.value.selectedQuestionLimit
        val effectiveCategory = if (mode == QuizMode.TYPE_LATIN) QuizCategory.BONE_NAMES else category
        val sessionQuestions = AnatomyRepository.buildQuizSession(effectiveCategory, mode, limit)
        val firstCmd = cameraCommandForQuestion(sessionQuestions.firstOrNull())
        _quizState.update {
            it.copy(
                selectedCategory = effectiveCategory,
                selectedMode = mode,
                questions = sessionQuestions,
                currentIndex = 0,
                isSessionActive = true,
                isSessionFinished = false,
                selectedOptionIndex = null,
                typedLatinInput = "",
                tapped3DPartId = null,
                isAnswered = false,
                isCurrentAnswerCorrect = false,
                score = 0,
                streak = 0,
                bestStreakInSession = 0,
                quizCameraCommand = firstCmd,
                showHint = false
            )
        }
    }

    fun updateTypedLatinInput(value: String) {
        if (_quizState.value.isAnswered) return
        _quizState.update { it.copy(typedLatinInput = value) }
    }

    fun submitLatinAnswer() {
        val state = _quizState.value
        val question = state.currentQuestion ?: return
        if (state.isAnswered || question.mode != QuizMode.TYPE_LATIN) return
        val normalizedInput = normalizeLatin(state.typedLatinInput)
        if (normalizedInput.isEmpty()) return

        val accepted = (question.acceptedLatinAnswers + question.canonicalLatinAnswer)
            .map { normalizeLatin(it) }
            .filter { it.isNotEmpty() }
            .toSet()
        val correct = accepted.contains(normalizedInput)
        val newScore = if (correct) state.score + 1 else state.score
        val newStreak = if (correct) state.streak + 1 else 0
        val newBestStreak = maxOf(state.bestStreakInSession, newStreak)

        _quizState.update {
            it.copy(
                isAnswered = true,
                isCurrentAnswerCorrect = correct,
                score = newScore,
                streak = newStreak,
                bestStreakInSession = newBestStreak
            )
        }
    }

    private fun normalizeLatin(raw: String): String =
        raw.trim()
            .lowercase()
            .replace(Regex("[^a-z0-9\\s-]"), "")
            .replace("-", " ")
            .replace(Regex("\\s+"), " ")

    fun answerClassicQuestion(optionIndex: Int) {
        val state = _quizState.value
        val question = state.currentQuestion ?: return
        if (state.isAnswered) return

        val correct = optionIndex == question.correctOptionIndex
        val newScore = if (correct) state.score + 1 else state.score
        val newStreak = if (correct) state.streak + 1 else 0
        val newBestStreak = maxOf(state.bestStreakInSession, newStreak)

        _quizState.update {
            it.copy(
                selectedOptionIndex = optionIndex,
                isAnswered = true,
                isCurrentAnswerCorrect = correct,
                score = newScore,
                streak = newStreak,
                bestStreakInSession = newBestStreak
            )
        }
    }

    fun answer3DQuestion(partId: String?) {
        if (partId == null) return
        val state = _quizState.value
        val question = state.currentQuestion ?: return
        if (state.isAnswered) return

        val correct = partId == question.targetPartId
        val newScore = if (correct) state.score + 1 else state.score
        val newStreak = if (correct) state.streak + 1 else 0
        val newBestStreak = maxOf(state.bestStreakInSession, newStreak)

        val focusTarget = AnatomyRepository.findPart(question.targetPartId)?.focusCamera

        _quizState.update {
            it.copy(
                tapped3DPartId = partId,
                isAnswered = true,
                isCurrentAnswerCorrect = correct,
                score = newScore,
                streak = newStreak,
                bestStreakInSession = newBestStreak,
                quizCameraCommand = focusTarget?.let { cam ->
                    CameraCommand(commandIdGen.incrementAndGet(), CameraCommandType.FOCUS, cam)
                } ?: it.quizCameraCommand
            )
        }
    }

    fun toggleQuizHint() {
        _quizState.update { it.copy(showHint = !it.showHint) }
    }

    fun resetQuizCamera() {
        val q = _quizState.value.currentQuestion ?: return
        val cam = if (q.layerModeFor3D == LayerMode.CELL) {
            AnatomyRepository.DEFAULT_CELL_CAMERA
        } else {
            AnatomyRepository.DEFAULT_BODY_CAMERA
        }
        _quizState.update {
            it.copy(quizCameraCommand = CameraCommand(commandIdGen.incrementAndGet(), CameraCommandType.FOCUS, cam))
        }
    }

    fun nextQuizQuestion() {
        val state = _quizState.value
        val nextIdx = state.currentIndex + 1
        if (nextIdx >= state.questions.size) {
            val accuracy = if (state.questions.isEmpty()) 0 else ((state.score.toFloat() / state.questions.size) * 100f).toInt()
            val newTotal = state.totalQuizzesCompleted + 1
            val newBestAcc = maxOf(state.bestAccuracyPercent, accuracy)
            val newBestStreakEver = maxOf(state.bestStreakEver, state.bestStreakInSession)
            saveQuizStats(newTotal, newBestAcc, newBestStreakEver)

            val record = QuizResultRecord(
                id = System.currentTimeMillis(),
                categoryName = state.selectedCategory.titleUk,
                modeName = state.selectedMode.titleUk,
                score = state.score,
                total = state.questions.size,
                bestStreak = state.bestStreakInSession
            )
            _quizState.update {
                it.copy(
                    isSessionFinished = true,
                    totalQuizzesCompleted = newTotal,
                    bestAccuracyPercent = newBestAcc,
                    bestStreakEver = newBestStreakEver,
                    recentResults = (listOf(record) + it.recentResults).take(5)
                )
            }
        } else {
            val nextQuestion = state.questions[nextIdx]
            _quizState.update {
                it.copy(
                    currentIndex = nextIdx,
                    selectedOptionIndex = null,
                    typedLatinInput = "",
                    tapped3DPartId = null,
                    isAnswered = false,
                    isCurrentAnswerCorrect = false,
                    showHint = false,
                    quizCameraCommand = cameraCommandForQuestion(nextQuestion)
                )
            }
        }
    }

    fun exitQuizSession() {
        _quizState.update {
            it.copy(
                isSessionActive = false,
                isSessionFinished = false,
                selectedOptionIndex = null,
                typedLatinInput = "",
                tapped3DPartId = null,
                isAnswered = false,
                showHint = false
            )
        }
    }

    private fun cameraCommandForQuestion(question: QuizQuestion?): CameraCommand? {
        if (question == null) return null
        val target = if (question.showTargetHighlightedIn3D && question.targetPartId != null) {
            AnatomyRepository.findPart(question.targetPartId)?.focusCamera
        } else if (question.layerModeFor3D == LayerMode.CELL) {
            AnatomyRepository.DEFAULT_CELL_CAMERA
        } else {
            AnatomyRepository.DEFAULT_BODY_CAMERA
        }
        return target?.let {
            CameraCommand(commandIdGen.incrementAndGet(), CameraCommandType.FOCUS, it)
        }
    }
}
