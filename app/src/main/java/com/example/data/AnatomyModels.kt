package com.example.data

import androidx.annotation.DrawableRes

enum class AnatomyCategory {
    BONE,
    MUSCLE,
    CONNECTIVE,
    ORGAN,
    CELL
}

enum class LayerMode {
    ALL,
    SKELETON,
    ORGANS,
    CELL
}

enum class InteractionTool {
    ORBIT,
    PAN
}

enum class AppDestination(val route: String) {
    ATLAS_3D("atlas_3d"),
    TEXTBOOK("textbook"),
    INTERACTIONS("interactions"),
    CATALOG("catalog"),
    QUIZ("quiz")
}

data class Vec3(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f
)

data class CameraTarget(
    val target: Vec3,
    val yaw: Float = 0f,
    val pitch: Float = 8f,
    val distance: Float = 4.6f
)

data class PartInteractionDetail(
    val targetName: String,
    val targetPartId: String? = null,
    val relationType: String,
    val description: String
)

data class TissueInfo(
    val id: String,
    val nameUk: String,
    val nameLat: String,
    val groupUk: String,
    val summary: String,
    val structure: String,
    val cells: List<String>,
    val matrix: String,
    val functions: List<String>,
    val locations: List<String>,
    val regeneration: String,
    val relatedPartIds: List<String> = emptyList(),
    val accentHex: Long = 0xFF38BDF8,
    @DrawableRes val bannerRes: Int? = null
)

data class AnatomyPart(
    val id: String,
    val nameUk: String,
    val nameLat: String,
    val category: AnatomyCategory,
    val region: String,
    val shortSummary: String,
    val description: String,
    val functions: List<String>,
    val interactions: List<String>,
    val cellStructure: String,
    val interestingFact: String,
    val focusCamera: CameraTarget,
    val relatedPartIds: List<String> = emptyList(),
    val accentColorHex: Long = 0xFF38BDF8,
    @DrawableRes val illustrationRes: Int? = null,
    val boneCount: Int = 0,
    val tissueType: String = "",
    val tissueDetails: String = "",
    val detailedInteractions: List<PartInteractionDetail> = emptyList(),
    val purposeSummary: String = ""
)

data class SystemInteraction(
    val id: String,
    val title: String,
    val subtitle: String,
    val summary: String,
    val mechanism: String,
    val keyPoints: List<String>,
    val involvedPartIds: List<String>,
    val layerMode: LayerMode = LayerMode.ALL,
    val focusCamera: CameraTarget,
    @DrawableRes val bannerRes: Int? = null
)

enum class QuizCategory(val titleUk: String, val subtitleUk: String) {
    ALL("Усі теми (Екзамен)", "Повний мікс: анатомія, клітини, мікробіологія, віруси й імунітет"),
    BONE_NAMES("Назви кісток", "Усі 206 кісток, череп, хребет і латинські терміни"),
    ORGAN_LOCATION("Розташування органів", "Топографія органів відносно кісток і порожнин"),
    ORGAN_FUNCTIONS("Функції та клітини", "Роль органів, взаємодії та органели клітини"),
    NEURO_MUSCLES_TISSUES("М'язи, тканини, НС", "Черепні нерви, сплетення, судини, гістологія, ембріологія"),
    MICROBIOLOGY("Мікробіологія", "Бактерії, Грама, антибіотики, AMR, патогени, гриби, паразити"),
    VIROLOGY_GENETICS("Віруси, фаги, ДНК", "ДНК/РНК, CRISPR, Балтімор, ВІЛ, гепатити й бактеріофаги"),
    IMMUNOLOGY("Імунологія", "Вроджений і адаптивний імунітет, MHC, антитіла, вакцини")
}

enum class QuizMode(val titleUk: String) {
    CLASSIC("Варіанти"),
    TYPE_LATIN("Латиною"),
    FIND_IN_3D("У 3D")
}

data class QuizQuestion(
    val id: String,
    val category: QuizCategory,
    val mode: QuizMode,
    val prompt: String,
    val targetPartId: String? = null,
    val showTargetHighlightedIn3D: Boolean = false,
    val layerModeFor3D: LayerMode = LayerMode.ALL,
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = 0,
    val explanation: String,
    val hintUk: String = "",
    val canonicalLatinAnswer: String = "",
    val acceptedLatinAnswers: List<String> = emptyList()
)

data class QuizResultRecord(
    val id: Long,
    val categoryName: String,
    val modeName: String,
    val score: Int,
    val total: Int,
    val bestStreak: Int
) {
    val accuracyPercent: Int
        get() = if (total == 0) 0 else ((score.toFloat() / total) * 100f).toInt()
}
