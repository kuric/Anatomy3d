package com.example.gl

import com.example.data.Vec3
import kotlin.math.PI
import kotlin.math.sin

/**
 * 3D world-space anchor for projecting Terminologia Anatomica Latin labels
 * directly onto every visible human bone — including tiny ossicles, skull plates,
 * carpals, tarsals, metacarpals, metatarsals, individual ribs, vertebrae, and phalanges.
 */
data class BoneLabelAnchor(
    val id: String,
    val partId: String,
    val latinName: String,
    val worldPos: Vec3,
    /**
     * 0 = major bone (visible at full-body view),
     * 1 = regional bone (visible on medium zoom),
     * 2 = small/individual bone (visible on close zoom or when parent part is selected).
     */
    val detailLevel: Int,
    /** Higher priority wins 2D collision avoidance when labels crowd together. */
    val priority: Int,
    /** Optional side key so mirrored left/right anchors deduplicate to the closer side. */
    val dedupKey: String = latinName
)

/** Projected 2D screen-space bone label ready for Compose Canvas overlay rendering. */
data class ProjectedBoneLabel(
    val id: String,
    val partId: String,
    val latinName: String,
    val screenX: Float,
    val screenY: Float,
    val ndcDepth: Float,
    val detailLevel: Int,
    val priority: Int,
    val dedupKey: String
)

object BoneLabelRegistry {

    val allAnchors: List<BoneLabelAnchor> by lazy { buildAnchors() }

    /**
     * Complete official Latin list of constituent small bones for grouped skeletal entries.
     */
    fun subBonesLatinFor(partId: String): List<String> = when (partId) {
        "ear_ossicles" -> listOf(
            "Malleus (×2)",
            "Incus (×2)",
            "Stapes (×2)"
        )
        "lacrimal_palatine_vomer" -> listOf(
            "Os lacrimale (×2)",
            "Os palatinum (×2)",
            "Concha nasalis inferior (×2)",
            "Vomer (×1)"
        )
        "sternum" -> listOf(
            "Manubrium sterni",
            "Corpus sterni",
            "Processus xiphoideus"
        )
        "cervical_spine" -> listOf(
            "Vertebra cervicalis III (C3)",
            "Vertebra cervicalis IV (C4)",
            "Vertebra cervicalis V (C5)",
            "Vertebra cervicalis VI (C6)",
            "Vertebra cervicalis VII (C7)"
        )
        "thoracic_spine" -> (1..12).map { "Vertebra thoracica $it (T$it)" }
        "lumbar_spine" -> (1..5).map { "Vertebra lumbalis $it (L$it)" }
        "ribs_true" -> listOf(
            "Costa I", "Costa II", "Costa III", "Costa IV",
            "Costa V", "Costa VI", "Costa VII"
        )
        "ribs_false" -> listOf("Costa VIII", "Costa IX", "Costa X")
        "ribs_floating" -> listOf("Costa XI", "Costa XII")
        "pelvis" -> listOf("Os ilium (×2)", "Os ischii (pars)", "Os pubis (pars)")
        "carpals" -> listOf(
            "Os scaphoideum", "Os lunatum", "Os triquetrum", "Os pisiforme",
            "Os trapezium", "Os trapezoideum", "Os capitatum", "Os hamatum"
        )
        "metacarpals" -> listOf(
            "Os metacarpi I", "Os metacarpi II", "Os metacarpi III",
            "Os metacarpi IV", "Os metacarpi V"
        )
        "hand_phalanges" -> listOf(
            "Phalanx proximalis I–V",
            "Phalanx media II–V",
            "Phalanx distalis I–V"
        )
        "tarsals" -> listOf(
            "Talus", "Calcaneus", "Os naviculare", "Os cuboideum",
            "Os cuneiforme mediale", "Os cuneiforme intermedium", "Os cuneiforme laterale"
        )
        "metatarsals" -> listOf(
            "Os metatarsi I", "Os metatarsi II", "Os metatarsi III",
            "Os metatarsi IV", "Os metatarsi V"
        )
        "foot_phalanges" -> listOf(
            "Phalanx proximalis pedis I–V",
            "Phalanx media pedis II–V",
            "Phalanx distalis pedis I–V"
        )
        else -> emptyList()
    }

    private fun buildAnchors(): List<BoneLabelAnchor> {
        val list = ArrayList<BoneLabelAnchor>(160)

        // ==================== SKULL & NECK ====================
        list.add(BoneLabelAnchor("lbl_frontal", "frontal_bone", "Os frontale", Vec3(0f, 1.545f, 0.132f), 0, 95))
        list.add(BoneLabelAnchor("lbl_parietal_r", "parietal_bone", "Os parietale", Vec3(0.088f, 1.592f, -0.028f), 1, 78, "Os parietale"))
        list.add(BoneLabelAnchor("lbl_parietal_l", "parietal_bone", "Os parietale", Vec3(-0.088f, 1.592f, -0.028f), 1, 78, "Os parietale"))
        list.add(BoneLabelAnchor("lbl_occipital", "occipital_bone", "Os occipitale", Vec3(0f, 1.448f, -0.174f), 1, 80))
        list.add(BoneLabelAnchor("lbl_temporal_r", "temporal_bone", "Os temporale", Vec3(0.128f, 1.430f, -0.020f), 1, 76, "Os temporale"))
        list.add(BoneLabelAnchor("lbl_temporal_l", "temporal_bone", "Os temporale", Vec3(-0.128f, 1.430f, -0.020f), 1, 76, "Os temporale"))
        list.add(BoneLabelAnchor("lbl_sphenoid_r", "sphenoid_bone", "Os sphenoidale", Vec3(0.114f, 1.432f, 0.068f), 2, 70, "Os sphenoidale"))
        list.add(BoneLabelAnchor("lbl_sphenoid_l", "sphenoid_bone", "Os sphenoidale", Vec3(-0.114f, 1.432f, 0.068f), 2, 70, "Os sphenoidale"))
        list.add(BoneLabelAnchor("lbl_ethmoid", "ethmoid_bone", "Os ethmoidale", Vec3(0f, 1.380f, 0.138f), 2, 66))
        list.add(BoneLabelAnchor("lbl_nasal", "nasal_bone", "Os nasale", Vec3(0f, 1.422f, 0.164f), 1, 74))
        list.add(BoneLabelAnchor("lbl_zygomatic_r", "zygomatic_bone", "Os zygomaticum", Vec3(0.104f, 1.386f, 0.114f), 1, 77, "Os zygomaticum"))
        list.add(BoneLabelAnchor("lbl_zygomatic_l", "zygomatic_bone", "Os zygomaticum", Vec3(-0.104f, 1.386f, 0.114f), 1, 77, "Os zygomaticum"))
        list.add(BoneLabelAnchor("lbl_maxilla", "maxilla", "Maxilla", Vec3(0.036f, 1.326f, 0.146f), 1, 79))
        list.add(BoneLabelAnchor("lbl_mandible", "mandible", "Mandibula", Vec3(0f, 1.228f, 0.154f), 0, 92))
        list.add(BoneLabelAnchor("lbl_lacrimal_r", "lacrimal_palatine_vomer", "Os lacrimale", Vec3(0.028f, 1.410f, 0.128f), 2, 65, "Os lacrimale"))
        list.add(BoneLabelAnchor("lbl_lacrimal_l", "lacrimal_palatine_vomer", "Os lacrimale", Vec3(-0.028f, 1.410f, 0.128f), 2, 65, "Os lacrimale"))
        list.add(BoneLabelAnchor("lbl_vomer", "lacrimal_palatine_vomer", "Vomer", Vec3(0f, 1.350f, 0.140f), 2, 64))
        list.add(BoneLabelAnchor("lbl_palatinum", "lacrimal_palatine_vomer", "Os palatinum", Vec3(0.024f, 1.312f, 0.088f), 2, 60))
        list.add(BoneLabelAnchor("lbl_concha_r", "lacrimal_palatine_vomer", "Concha nasalis inf.", Vec3(0.018f, 1.356f, 0.130f), 2, 58, "Concha nasalis inf."))
        list.add(BoneLabelAnchor("lbl_hyoid", "hyoid_bone", "Os hyoideum", Vec3(0f, 1.174f, 0.088f), 1, 72))

        // Tiny middle-ear ossicles (both sides)
        for (s in listOf(1f, -1f)) {
            val tag = if (s > 0f) "r" else "l"
            val baseX = s * 0.126f
            list.add(BoneLabelAnchor("lbl_malleus_$tag", "ear_ossicles", "Malleus", Vec3(baseX, 1.404f, -0.016f), 2, 72, "Malleus"))
            list.add(BoneLabelAnchor("lbl_incus_$tag", "ear_ossicles", "Incus", Vec3(baseX - s * 0.006f, 1.398f, -0.022f), 2, 70, "Incus"))
            list.add(BoneLabelAnchor("lbl_stapes_$tag", "ear_ossicles", "Stapes", Vec3(baseX - s * 0.011f, 1.396f, -0.016f), 2, 68, "Stapes"))
        }

        // ==================== SPINE & PELVIS ====================
        list.add(BoneLabelAnchor("lbl_c1", "atlas_c1", "Atlas (C1)", Vec3(0f, 1.242f, -0.056f), 1, 73))
        list.add(BoneLabelAnchor("lbl_c2", "axis_c2", "Axis (C2)", Vec3(0f, 1.198f, -0.054f), 1, 71))
        for (i in 0..4) {
            val t = i / 4f
            val y = MeshBuilder.lerp(1.15f, 0.96f, t)
            val z = -0.056f + sin(t * PI).toFloat() * 0.022f
            list.add(BoneLabelAnchor("lbl_c${i + 3}", "cervical_spine", "C${i + 3}", Vec3(0f, y, z - 0.036f), 2, 54))
        }
        list.add(BoneLabelAnchor("lbl_cervical", "cervical_spine", "Vertebrae cervicales", Vec3(0f, 1.055f, -0.056f), 1, 68))

        list.add(BoneLabelAnchor("lbl_thoracic", "thoracic_spine", "Columna thoracica", Vec3(0f, 0.63f, -0.165f), 0, 76))
        for (i in 0..11) {
            val t = i / 11f
            val y = MeshBuilder.lerp(0.92f, 0.34f, t)
            val z = -0.07f - sin(t * PI).toFloat() * 0.075f - 0.045f
            list.add(BoneLabelAnchor("lbl_t${i + 1}", "thoracic_spine", "T${i + 1}", Vec3(0f, y, z), 2, 50))
        }

        list.add(BoneLabelAnchor("lbl_lumbar", "lumbar_spine", "Columna lumbalis", Vec3(0f, 0.15f, -0.095f), 0, 82))
        for (i in 0..4) {
            val t = i / 4f
            val y = MeshBuilder.lerp(0.28f, 0.02f, t)
            val z = -0.08f + sin(t * PI).toFloat() * 0.045f - 0.048f
            list.add(BoneLabelAnchor("lbl_l${i + 1}", "lumbar_spine", "L${i + 1}", Vec3(0f, y, z), 2, 52))
        }

        list.add(BoneLabelAnchor("lbl_sacrum", "sacrum", "Os sacrum", Vec3(0f, -0.062f, -0.125f), 0, 80))
        list.add(BoneLabelAnchor("lbl_coccyx", "coccyx", "Os coccygis", Vec3(0f, -0.205f, -0.096f), 1, 70))

        list.add(BoneLabelAnchor("lbl_pelvis_r", "pelvis", "Os ilium", Vec3(0.21f, 0.02f, 0.04f), 0, 90, "Os ilium"))
        list.add(BoneLabelAnchor("lbl_pelvis_l", "pelvis", "Os ilium", Vec3(-0.21f, 0.02f, 0.04f), 0, 90, "Os ilium"))
        list.add(BoneLabelAnchor("lbl_ischium_r", "ischium", "Os ischii", Vec3(0.125f, -0.238f, -0.012f), 1, 74, "Os ischii"))
        list.add(BoneLabelAnchor("lbl_ischium_l", "ischium", "Os ischii", Vec3(-0.125f, -0.238f, -0.012f), 1, 74, "Os ischii"))
        list.add(BoneLabelAnchor("lbl_pubis", "pubis", "Os pubis", Vec3(0f, -0.196f, 0.145f), 1, 76))

        // ==================== THORAX & SHOULDER GIRDLE ====================
        list.add(BoneLabelAnchor("lbl_clavicle_r", "clavicle", "Clavicula", Vec3(0.20f, 0.945f, 0.12f), 0, 92, "Clavicula"))
        list.add(BoneLabelAnchor("lbl_clavicle_l", "clavicle", "Clavicula", Vec3(-0.20f, 0.945f, 0.12f), 0, 92, "Clavicula"))
        list.add(BoneLabelAnchor("lbl_scapula_r", "scapula", "Scapula", Vec3(0.21f, 0.72f, -0.18f), 0, 84, "Scapula"))
        list.add(BoneLabelAnchor("lbl_scapula_l", "scapula", "Scapula", Vec3(-0.21f, 0.72f, -0.18f), 0, 84, "Scapula"))
        list.add(BoneLabelAnchor("lbl_sternum", "sternum", "Sternum", Vec3(0f, 0.72f, 0.185f), 0, 94))
        list.add(BoneLabelAnchor("lbl_manubrium", "sternum", "Manubrium sterni", Vec3(0f, 0.875f, 0.168f), 2, 62))
        list.add(BoneLabelAnchor("lbl_xiphoid", "sternum", "Proc. xiphoideus", Vec3(0f, 0.505f, 0.175f), 2, 60))

        val roman = arrayOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII")
        for (i in 0..11) {
            val t = i / 11f
            val yBack = MeshBuilder.lerp(0.91f, 0.36f, t)
            val yFront = yBack - (0.045f + t * 0.065f)
            val maxWidth = 0.18f + sin((t * 0.88f + 0.12f) * PI).toFloat() * 0.135f
            val partId = when {
                i < 7 -> "ribs_true"
                i < 10 -> "ribs_false"
                else -> "ribs_floating"
            }
            val zPos = if (i < 10) 0.08f else -0.04f
            list.add(
                BoneLabelAnchor(
                    id = "lbl_rib_${i + 1}",
                    partId = partId,
                    latinName = "Costa ${roman[i]}",
                    worldPos = Vec3(maxWidth * 0.94f, (yBack + yFront) * 0.5f, zPos),
                    detailLevel = 2,
                    priority = 55
                )
            )
        }
        list.add(BoneLabelAnchor("lbl_ribs_true", "ribs_true", "Costae verae", Vec3(-0.265f, 0.70f, 0.09f), 0, 86))
        list.add(BoneLabelAnchor("lbl_ribs_false", "ribs_false", "Costae spuriae", Vec3(-0.255f, 0.45f, 0.09f), 1, 74))
        list.add(BoneLabelAnchor("lbl_ribs_floating", "ribs_floating", "Costae fluctuantes", Vec3(-0.205f, 0.33f, -0.06f), 1, 72))

        // ==================== ARMS ====================
        for (s in listOf(1f, -1f)) {
            val tag = if (s > 0f) "r" else "l"
            list.add(BoneLabelAnchor("lbl_humerus_$tag", "humerus", "Humerus", Vec3(s * 0.395f, 0.56f, 0.01f), 0, 91, "Humerus"))
            list.add(BoneLabelAnchor("lbl_radius_$tag", "radius", "Radius", Vec3(s * 0.495f, 0.08f, 0.032f), 0, 88, "Radius"))
            list.add(BoneLabelAnchor("lbl_ulna_$tag", "ulna", "Ulna", Vec3(s * 0.435f, 0.06f, 0.005f), 0, 86, "Ulna"))
        }

        // ==================== HANDS (ALL 54 BONES LABELED IN LATIN) ====================
        val carpalNames = listOf(
            // row 0 (proximal), col 0..3 (ulnar/pinky -> radial/thumb)
            listOf("Os pisiforme", "Os triquetrum", "Os lunatum", "Os scaphoideum"),
            // row 1 (distal), col 0..3 (ulnar/pinky -> radial/thumb)
            listOf("Os hamatum", "Os capitatum", "Os trapezoideum", "Os trapezium")
        )
        val metacarpalSpecs = listOf(
            floatArrayOf(0.032f, -0.018f, 0.014f, 0.062f, -0.072f, 0.028f),
            floatArrayOf(0.022f, -0.034f, 0.008f, 0.036f, -0.106f, 0.014f),
            floatArrayOf(0.004f, -0.036f, 0.004f, 0.008f, -0.112f, 0.008f),
            floatArrayOf(-0.014f, -0.034f, 0.000f, -0.018f, -0.104f, 0.002f),
            floatArrayOf(-0.028f, -0.030f, -0.004f, -0.042f, -0.094f, -0.004f)
        )
        data class FingerAnchorSpec(val startX: Float, val startY: Float, val startZ: Float, val dirX: Float, val dirY: Float, val dirZ: Float, val segLens: List<Float>, val roman: String)
        val handFingers = listOf(
            FingerAnchorSpec(0.062f, -0.072f, 0.028f, 0.46f, -0.85f, 0.22f, listOf(0.034f, 0.026f), "I"),
            FingerAnchorSpec(0.036f, -0.106f, 0.014f, 0.16f, -0.98f, 0.08f, listOf(0.044f, 0.030f, 0.022f), "II"),
            FingerAnchorSpec(0.008f, -0.112f, 0.008f, 0.02f, -0.99f, 0.06f, listOf(0.048f, 0.034f, 0.024f), "III"),
            FingerAnchorSpec(-0.018f, -0.104f, 0.002f, -0.12f, -0.99f, 0.04f, listOf(0.044f, 0.031f, 0.022f), "IV"),
            FingerAnchorSpec(-0.042f, -0.094f, -0.004f, -0.26f, -0.96f, 0.02f, listOf(0.034f, 0.024f, 0.018f), "V")
        )

        for (s in listOf(1f, -1f)) {
            val tag = if (s > 0f) "r" else "l"
            val wrist = Vec3(s * 0.496f, -0.200f, 0.028f)

            list.add(BoneLabelAnchor("lbl_carpals_$tag", "carpals", "Ossa carpi", Vec3(wrist.x, wrist.y - 0.010f, wrist.z + 0.014f), 0, 81, "Ossa carpi"))
            list.add(BoneLabelAnchor("lbl_metacarpals_$tag", "metacarpals", "Ossa metacarpi", Vec3(wrist.x, wrist.y - 0.070f, wrist.z + 0.014f), 1, 70, "Ossa metacarpi"))
            list.add(BoneLabelAnchor("lbl_hand_phal_$tag", "hand_phalanges", "Phalanges manus", Vec3(wrist.x + s * 0.005f, wrist.y - 0.175f, wrist.z + 0.016f), 1, 69, "Phalanges manus"))

            // All 8 individual carpals
            for (row in 0..1) {
                for (col in 0..3) {
                    val cx = wrist.x + s * ((col - 1.5f) * 0.020f)
                    val cy = wrist.y - row * 0.021f
                    val cz = wrist.z + sin(col * 0.9f) * 0.005f + 0.010f
                    val name = carpalNames[row][col]
                    list.add(BoneLabelAnchor("lbl_carpal_${tag}_${row}_${col}", "carpals", name, Vec3(cx, cy, cz), 2, 66, name))
                }
            }
            // All 5 metacarpals
            metacarpalSpecs.forEachIndexed { idx, sp ->
                val mx = wrist.x + s * ((sp[0] + sp[3]) * 0.5f)
                val my = wrist.y + (sp[1] + sp[4]) * 0.5f
                val mz = wrist.z + (sp[2] + sp[5]) * 0.5f + 0.008f
                val name = "Os metacarpi ${roman[idx]}"
                list.add(BoneLabelAnchor("lbl_mc_${tag}_${idx}", "metacarpals", name, Vec3(mx, my, mz), 2, 61, name))
            }
            // All 14 hand phalanges per hand
            handFingers.forEach { f ->
                var cur = Vec3(wrist.x + s * f.startX, wrist.y + f.startY, wrist.z + f.startZ)
                f.segLens.forEachIndexed { idx, len ->
                    val next = Vec3(cur.x + s * f.dirX * len, cur.y + f.dirY * len, cur.z + f.dirZ * len)
                    val mid = Vec3((cur.x + next.x) * 0.5f, (cur.y + next.y) * 0.5f, (cur.z + next.z) * 0.5f + 0.008f)
                    val stage = when {
                        f.segLens.size == 2 && idx == 0 -> "Phalanx prox. ${f.roman}"
                        f.segLens.size == 2 && idx == 1 -> "Phalanx dist. ${f.roman}"
                        idx == 0 -> "Phalanx prox. ${f.roman}"
                        idx == 1 -> "Phalanx med. ${f.roman}"
                        else -> "Phalanx dist. ${f.roman}"
                    }
                    list.add(BoneLabelAnchor("lbl_hp_${tag}_${f.roman}_${idx}", "hand_phalanges", stage, mid, 2, 56, stage))
                    cur = Vec3(next.x + s * f.dirX * 0.004f, next.y + f.dirY * 0.004f, next.z + f.dirZ * 0.004f)
                }
            }
        }

        // ==================== LEGS ====================
        for (s in listOf(1f, -1f)) {
            val tag = if (s > 0f) "r" else "l"
            list.add(BoneLabelAnchor("lbl_femur_$tag", "femur", "Femur", Vec3(s * 0.185f, -0.56f, 0.025f), 0, 93, "Femur"))
            list.add(BoneLabelAnchor("lbl_patella_$tag", "patella", "Patella", Vec3(s * 0.158f, -0.96f, 0.095f), 0, 87, "Patella"))
            list.add(BoneLabelAnchor("lbl_tibia_$tag", "tibia", "Tibia", Vec3(s * 0.155f, -1.30f, 0.022f), 0, 89, "Tibia"))
            list.add(BoneLabelAnchor("lbl_fibula_$tag", "fibula", "Fibula", Vec3(s * 0.220f, -1.30f, -0.018f), 0, 83, "Fibula"))
        }

        // ==================== FEET (ALL 52 BONES LABELED IN LATIN) ====================
        for (s in listOf(1f, -1f)) {
            val tag = if (s > 0f) "r" else "l"
            val baseX = s * 0.160f

            list.add(BoneLabelAnchor("lbl_tarsals_$tag", "tarsals", "Ossa tarsi", Vec3(baseX, -1.64f, 0.01f), 0, 81, "Ossa tarsi"))
            list.add(BoneLabelAnchor("lbl_metatarsals_$tag", "metatarsals", "Ossa metatarsi", Vec3(baseX, -1.668f, 0.115f), 1, 70, "Ossa metatarsi"))
            list.add(BoneLabelAnchor("lbl_foot_phal_$tag", "foot_phalanges", "Phalanges pedis", Vec3(baseX, -1.690f, 0.195f), 1, 69, "Phalanges pedis"))

            // All 7 individual tarsals
            list.add(BoneLabelAnchor("lbl_calcaneus_$tag", "tarsals", "Calcaneus", Vec3(baseX, -1.670f, -0.056f), 1, 74, "Calcaneus"))
            list.add(BoneLabelAnchor("lbl_talus_$tag", "tarsals", "Talus", Vec3(baseX, -1.615f, -0.010f), 1, 72, "Talus"))
            list.add(BoneLabelAnchor("lbl_naviculare_$tag", "tarsals", "Os naviculare", Vec3(baseX - s * 0.018f, -1.646f, 0.030f), 2, 65, "Os naviculare"))
            list.add(BoneLabelAnchor("lbl_cuboideum_$tag", "tarsals", "Os cuboideum", Vec3(baseX + s * 0.022f, -1.658f, 0.032f), 2, 64, "Os cuboideum"))
            list.add(BoneLabelAnchor("lbl_cun_med_$tag", "tarsals", "Os cuneiforme med.", Vec3(baseX - s * 0.026f, -1.648f, 0.062f), 2, 62, "Os cuneiforme med."))
            list.add(BoneLabelAnchor("lbl_cun_int_$tag", "tarsals", "Os cuneiforme interm.", Vec3(baseX - s * 0.004f, -1.648f, 0.064f), 2, 60, "Os cuneiforme interm."))
            list.add(BoneLabelAnchor("lbl_cun_lat_$tag", "tarsals", "Os cuneiforme lat.", Vec3(baseX + s * 0.018f, -1.652f, 0.064f), 2, 59, "Os cuneiforme lat."))

            // All 5 metatarsals
            for (t in 0..4) {
                val tx = s * (0.125f + t * 0.021f)
                val len = 0.082f - t * 0.004f
                val name = "Os metatarsi ${roman[t]}"
                list.add(BoneLabelAnchor("lbl_mt_${tag}_${t}", "metatarsals", name, Vec3(tx, -1.668f, 0.072f + len * 0.5f), 2, 60, name))
            }
            // All 14 foot phalanges per foot
            for (t in 0..4) {
                val tx = s * (0.125f + t * 0.021f)
                val segs = if (t == 0) listOf(0.036f, 0.028f) else listOf(0.026f, 0.018f, 0.014f)
                var curZ = 0.156f - t * 0.004f
                segs.forEachIndexed { idx, len ->
                    val name = when {
                        segs.size == 2 && idx == 0 -> "Phalanx prox. pedis ${roman[t]}"
                        segs.size == 2 && idx == 1 -> "Phalanx dist. pedis ${roman[t]}"
                        idx == 0 -> "Phalanx prox. pedis ${roman[t]}"
                        idx == 1 -> "Phalanx med. pedis ${roman[t]}"
                        else -> "Phalanx dist. pedis ${roman[t]}"
                    }
                    list.add(BoneLabelAnchor("lbl_fp_${tag}_${t}_${idx}", "foot_phalanges", name, Vec3(tx, -1.690f, curZ + len * 0.5f), 2, 55, name))
                    curZ += len + 0.003f
                }
            }
        }

        return list
    }
}
