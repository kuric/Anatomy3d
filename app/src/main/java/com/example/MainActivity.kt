package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppDestination
import com.example.ui.AnatomyViewModel
import com.example.ui.components.AnatomyBottomBar
import com.example.ui.components.AnatomyNavRail
import com.example.ui.screens.Atlas3DScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.InteractionsScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.TextbookScreen
import com.example.ui.theme.Anatomy3DTheme
import com.example.ui.theme.AtlasObsidian

class MainActivity : ComponentActivity() {

    private val viewModel: AnatomyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
            androidx.compose.runtime.DisposableEffect(isDarkTheme) {
                val barStyle = if (isDarkTheme) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    )
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
                onDispose {}
            }
            Anatomy3DTheme(
                darkTheme = isDarkTheme,
                onToggleTheme = viewModel::toggleTheme
            ) {
                AnatomyAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun AnatomyAppRoot(viewModel: AnatomyViewModel) {
    val destination by viewModel.currentDestination.collectAsStateWithLifecycle()
    val atlasState by viewModel.atlasState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val catalogFilter by viewModel.catalogFilter.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val completedLessonIds by viewModel.completedLessonIds.collectAsStateWithLifecycle()
    val completedRoadmapStepIds by viewModel.completedRoadmapStepIds.collectAsStateWithLifecycle()

    // Return to 3D Atlas when pressing back from secondary tabs
    if (destination != AppDestination.ATLAS_3D && !quizState.isSessionActive) {
        BackHandler { viewModel.navigateTo(AppDestination.ATLAS_3D) }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AtlasObsidian)
    ) {
        val useNavRail = maxWidth >= 600.dp

        if (useNavRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                AnatomyNavRail(
                    currentDestination = destination,
                    onNavigate = { viewModel.navigateTo(it) }
                )
                Box(modifier = Modifier.weight(1f)) {
                    ScreenHost(
                        destination = destination,
                        viewModel = viewModel,
                        atlasState = atlasState,
                        searchQuery = searchQuery,
                        catalogFilter = catalogFilter,
                        quizState = quizState,
                        completedLessonIds = completedLessonIds,
                        completedRoadmapStepIds = completedRoadmapStepIds
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = AtlasObsidian,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    AnatomyBottomBar(
                        currentDestination = destination,
                        onNavigate = { viewModel.navigateTo(it) }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                        .background(Color.Transparent)
                ) {
                    ScreenHost(
                        destination = destination,
                        viewModel = viewModel,
                        atlasState = atlasState,
                        searchQuery = searchQuery,
                        catalogFilter = catalogFilter,
                        quizState = quizState,
                        completedLessonIds = completedLessonIds,
                        completedRoadmapStepIds = completedRoadmapStepIds
                    )
                }
            }
        }
    }
}

@Composable
private fun ScreenHost(
    destination: AppDestination,
    viewModel: AnatomyViewModel,
    atlasState: com.example.ui.AtlasUiState,
    searchQuery: String,
    catalogFilter: com.example.data.AnatomyCategory?,
    quizState: com.example.ui.QuizUiState,
    completedLessonIds: Set<String>,
    completedRoadmapStepIds: Set<String>
) {
    when (destination) {
        AppDestination.ATLAS_3D -> Atlas3DScreen(
            state = atlasState,
            onSetLayer = viewModel::setLayerMode,
            onSetTool = viewModel::setToolMode,
            onSetXrayAlpha = viewModel::setBoneXrayAlpha,
            onSetMuscleAlpha = viewModel::setMuscleAlpha,
            onSetConnectiveAlpha = viewModel::setConnectiveAlpha,
            onSetOrgansAlpha = viewModel::setOrgansAlpha,
            onToggleSkeleton = viewModel::toggleSkeletonLayer,
            onToggleMuscles = viewModel::toggleMusclesLayer,
            onToggleConnective = viewModel::toggleConnectiveLayer,
            onToggleOrgans = viewModel::toggleOrgansLayer,
            onToggleLayersPanel = viewModel::toggleLayersPanel,
            onToggleOrganIsolation = viewModel::toggleOrganIsolation,
            onIsolateOrganGroup = viewModel::isolateOrganGroup,
            onClearOrganIsolation = viewModel::clearOrganIsolation,
            onIsolateSelectedOrgan = viewModel::isolateSelectedOrganAndFocus,
            onToggleAutoRotate = viewModel::toggleAutoRotate,
            onToggleBoneLabels = viewModel::toggleBoneLabels,
            onToggleIsolate = viewModel::toggleIsolate,
            onPartSelected = viewModel::onPartSelected,
            onPartHovered = viewModel::onPartHovered,
            onPartDoubleTapped = { partId -> viewModel.focusOnPart(partId, openDetail = false) },
            onZoomToSelected = viewModel::zoomToSelectedPart,
            onZoomStep = viewModel::zoomStep,
            onResetCamera = viewModel::resetCamera,
            onExpandDetail = viewModel::expandDetailSheet,
            onClearSelection = viewModel::clearSelection,
            onFocusRelatedPart = { partId -> viewModel.focusOnPart(partId, openDetail = true) }
        )

        AppDestination.TEXTBOOK -> TextbookScreen(
            completedLessonIds = completedLessonIds,
            completedRoadmapStepIds = completedRoadmapStepIds,
            onToggleLessonCompleted = viewModel::toggleLessonCompleted,
            onToggleRoadmapStepCompleted = viewModel::toggleRoadmapStepCompleted,
            onOpen3DLink = viewModel::openTextbook3DLink,
            onOpenQuizCategory = viewModel::openQuizCategory
        )

        AppDestination.INTERACTIONS -> InteractionsScreen(
            onShowInteractionIn3D = viewModel::showInteractionIn3D,
            onOpenPartIn3D = { partId -> viewModel.focusOnPart(partId, openDetail = true) }
        )

        AppDestination.CATALOG -> CatalogScreen(
            searchQuery = searchQuery,
            selectedCategory = catalogFilter,
            onSearchQueryChange = viewModel::updateSearchQuery,
            onSelectCategory = viewModel::setCatalogFilter,
            onOpenPartIn3D = { partId -> viewModel.focusOnPart(partId, openDetail = true) }
        )

        AppDestination.QUIZ -> QuizScreen(
            state = quizState,
            onSelectCategory = viewModel::selectQuizCategory,
            onSelectMode = viewModel::selectQuizMode,
            onSelectLimit = viewModel::selectQuizLimit,
            onStartQuiz = viewModel::startQuizSession,
            onAnswerClassic = viewModel::answerClassicQuestion,
            onTypedLatinChange = viewModel::updateTypedLatinInput,
            onSubmitLatin = viewModel::submitLatinAnswer,
            onAnswer3D = viewModel::answer3DQuestion,
            onToggleHint = viewModel::toggleQuizHint,
            onResetQuizCamera = viewModel::resetQuizCamera,
            onNextQuestion = viewModel::nextQuizQuestion,
            onExitSession = viewModel::exitQuizSession
        )
    }
}
