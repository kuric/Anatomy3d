package com.example.gl

import com.example.data.Vec3
import kotlin.math.PI
import kotlin.math.sin

/**
 * 3D world-space anchor for projecting Terminologia Anatomica Latin labels
 * directly onto every visible individual bone of the 206-bone human skeleton.
 *
 * Coordinate convention (skeleton faces +Z):
 * - side = -1f (-X) = anatomical RIGHT (dx / dexter)
 * - side = +1f (+X) = anatomical LEFT  (sin / sinister)
 */
data class BoneLabelAnchor(
    val id: String,
    val partId: String,
    val latinName: String,
    val worldPos: Vec3,
    /**
     * 0 = major bone (visible at full-body view),
     * 1 = regional bone (visible on medium zoom),
     * 2 = small/individual bone (visible on close zoom or when bone is selected).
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

    private fun suf(side: Float): String = if (side < 0f) "dx" else "sin"

    /**
     * Official Latin breakdown for grouped skeletal entries (used when a grouped catalog
     * item is opened; individual `b_*` bones are already atomic).
     */
    fun subBonesLatinFor(partId: String): List<String> = when (partId) {
        "ear_ossicles" -> listOf("Malleus (×2)", "Incus (×2)", "Stapes (×2)")
        "lacrimal_palatine_vomer" -> listOf(
            "Os lacrimale (×2)", "Os palatinum (×2)",
            "Concha nasalis inferior (×2)", "Vomer (×1)"
        )
        "sternum", "b_sternum" -> listOf("Manubrium sterni", "Corpus sterni", "Processus xiphoideus")
        "cervical_spine" -> (3..7).map { "Vertebra cervicalis $it (C$it)" }
        "thoracic_spine" -> (1..12).map { "Vertebra thoracica $it (T$it)" }
        "lumbar_spine" -> (1..5).map { "Vertebra lumbalis $it (L$it)" }
        "ribs_true" -> listOf("Costa I", "Costa II", "Costa III", "Costa IV", "Costa V", "Costa VI", "Costa VII")
        "ribs_false" -> listOf("Costa VIII", "Costa IX", "Costa X")
        "ribs_floating" -> listOf("Costa XI", "Costa XII")
        "pelvis", "b_coxae_dx", "b_coxae_sin" -> listOf("Os ilium (pars)", "Os ischii (pars)", "Os pubis (pars)")
        "carpals" -> listOf(
            "Os scaphoideum", "Os lunatum", "Os triquetrum", "Os pisiforme",
            "Os trapezium", "Os trapezoideum", "Os capitatum", "Os hamatum"
        )
        "metacarpals" -> listOf("Os metacarpi I", "Os metacarpi II", "Os metacarpi III", "Os metacarpi IV", "Os metacarpi V")
        "hand_phalanges" -> listOf("Phalanx proximalis I–V", "Phalanx media II–V", "Phalanx distalis I–V")
        "tarsals" -> listOf(
            "Talus", "Calcaneus", "Os naviculare", "Os cuboideum",
            "Os cuneiforme mediale", "Os cuneiforme intermedium", "Os cuneiforme laterale"
        )
        "metatarsals" -> listOf("Os metatarsi I", "Os metatarsi II", "Os metatarsi III", "Os metatarsi IV", "Os metatarsi V")
        "foot_phalanges" -> listOf("Phalanx proximalis pedis I–V", "Phalanx media pedis II–V", "Phalanx distalis pedis I–V")
        else -> emptyList()
    }

    private fun buildAnchors(): List<BoneLabelAnchor> {
        val list = ArrayList<BoneLabelAnchor>(230)

        // ==================== SKULL & NECK (29 bones) ====================
        list.add(BoneLabelAnchor("lbl_frontal", "b_frontale", "Os frontale", Vec3(0f, 1.545f, 0.132f), 0, 95))
        for (s in listOf(-1f, 1f)) {
            val t = suf(s)
            list.add(BoneLabelAnchor("lbl_parietal_$t", "b_parietale_$t", "Os parietale", Vec3(s * 0.088f, 1.592f, -0.028f), 1, 78, "Os parietale"))
            list.add(BoneLabelAnchor("lbl_temporal_$t", "b_temporale_$t", "Os temporale", Vec3(s * 0.128f, 1.430f, -0.020f), 1, 76, "Os temporale"))
            list.add(BoneLabelAnchor("lbl_nasal_$t", "b_nasale_$t", "Os nasale", Vec3(s * 0.010f, 1.422f, 0.164f), 1, 74, "Os nasale"))
            list.add(BoneLabelAnchor("lbl_zygomatic_$t", "b_zygomaticum_$t", "Os zygomaticum", Vec3(s * 0.104f, 1.386f, 0.114f), 1, 77, "Os zygomaticum"))
            list.add(BoneLabelAnchor("lbl_maxilla_$t", "b_maxilla_$t", "Maxilla", Vec3(s * 0.036f, 1.326f, 0.146f), 1, 79, "Maxilla"))
            list.add(BoneLabelAnchor("lbl_lacrimal_$t", "b_lacrimale_$t", "Os lacrimale", Vec3(s * 0.028f, 1.410f, 0.128f), 2, 65, "Os lacrimale"))
            list.add(BoneLabelAnchor("lbl_palatinum_$t", "b_palatinum_$t", "Os palatinum", Vec3(s * 0.024f, 1.312f, 0.088f), 2, 60, "Os palatinum"))
            list.add(BoneLabelAnchor("lbl_concha_$t", "b_concha_nasalis_inf_$t", "Concha nasalis inf.", Vec3(s * 0.018f, 1.356f, 0.130f), 2, 58, "Concha nasalis inf."))
            list.add(BoneLabelAnchor("lbl_sphenoid_$t", "b_sphenoidale", "Os sphenoidale", Vec3(s * 0.114f, 1.432f, 0.068f), 2, 70, "Os sphenoidale"))
            // Tiny middle-ear ossicles
            val baseX = s * 0.128f
            list.add(BoneLabelAnchor("lbl_malleus_$t", "b_malleus_$t", "Malleus", Vec3(baseX, 1.406f, -0.012f), 2, 72, "Malleus"))
            list.add(BoneLabelAnchor("lbl_incus_$t", "b_incus_$t", "Incus", Vec3(baseX - s * 0.007f, 1.397f, -0.024f), 2, 70, "Incus"))
            list.add(BoneLabelAnchor("lbl_stapes_$t", "b_stapes_$t", "Stapes", Vec3(baseX - s * 0.013f, 1.392f, -0.012f), 2, 68, "Stapes"))
        }
        list.add(BoneLabelAnchor("lbl_occipital", "b_occipitale", "Os occipitale", Vec3(0f, 1.448f, -0.174f), 1, 80))
        list.add(BoneLabelAnchor("lbl_ethmoid", "b_ethmoidale", "Os ethmoidale", Vec3(0f, 1.380f, 0.138f), 2, 66))
        list.add(BoneLabelAnchor("lbl_vomer", "b_vomer", "Vomer", Vec3(0f, 1.350f, 0.140f), 2, 64))
        list.add(BoneLabelAnchor("lbl_mandible", "b_mandibula", "Mandibula", Vec3(0f, 1.228f, 0.154f), 0, 92))
        list.add(BoneLabelAnchor("lbl_hyoid", "b_hyoideum", "Os hyoideum", Vec3(0f, 1.174f, 0.088f), 1, 72))

        // ==================== SPINE (26 bones) & PELVIS (2 bones) ====================
        list.add(BoneLabelAnchor("lbl_c1", "b_c1", "Atlas (C1)", Vec3(0f, 1.242f, -0.056f), 1, 73))
        list.add(BoneLabelAnchor("lbl_c2", "b_c2", "Axis (C2)", Vec3(0f, 1.198f, -0.054f), 1, 71))
        for (i in 0..4) {
            val t = i / 4f
            val y = MeshBuilder.lerp(1.15f, 0.96f, t)
            val z = -0.056f + sin(t * PI).toFloat() * 0.022f
            list.add(BoneLabelAnchor("lbl_c${i + 3}", "b_c${i + 3}", "C${i + 3}", Vec3(0f, y, z - 0.036f), 2, 54))
        }
        list.add(BoneLabelAnchor("lbl_cervical", "b_c5", "Vertebrae cervicales", Vec3(0f, 1.055f, -0.056f), 1, 68))

        list.add(BoneLabelAnchor("lbl_thoracic", "b_t6", "Columna thoracica", Vec3(0f, 0.63f, -0.165f), 0, 76))
        for (i in 0..11) {
            val t = i / 11f
            val y = MeshBuilder.lerp(0.92f, 0.34f, t)
            val z = -0.07f - sin(t * PI).toFloat() * 0.075f - 0.045f
            list.add(BoneLabelAnchor("lbl_t${i + 1}", "b_t${i + 1}", "T${i + 1}", Vec3(0f, y, z), 2, 50))
        }

        list.add(BoneLabelAnchor("lbl_lumbar", "b_l3", "Columna lumbalis", Vec3(0f, 0.15f, -0.095f), 0, 82))
        for (i in 0..4) {
            val t = i / 4f
            val y = MeshBuilder.lerp(0.28f, 0.02f, t)
            val z = -0.08f + sin(t * PI).toFloat() * 0.045f - 0.048f
            list.add(BoneLabelAnchor("lbl_l${i + 1}", "b_l${i + 1}", "L${i + 1}", Vec3(0f, y, z), 2, 52))
        }

        list.add(BoneLabelAnchor("lbl_sacrum", "b_sacrum", "Os sacrum", Vec3(0f, -0.062f, -0.125f), 0, 80))
        list.add(BoneLabelAnchor("lbl_coccyx", "b_coccyx", "Os coccygis", Vec3(0f, -0.205f, -0.096f), 1, 70))

        for (s in listOf(-1f, 1f)) {
            val t = suf(s)
            list.add(BoneLabelAnchor("lbl_coxae_$t", "b_coxae_$t", "Os coxae", Vec3(s * 0.21f, 0.02f, 0.04f), 0, 90, "Os coxae"))
            list.add(BoneLabelAnchor("lbl_ischium_$t", "b_coxae_$t", "Os ischii", Vec3(s * 0.125f, -0.238f, -0.012f), 2, 62, "Os ischii"))
            list.add(BoneLabelAnchor("lbl_pubis_$t", "b_coxae_$t", "Os pubis", Vec3(s * 0.062f, -0.196f, 0.138f), 2, 64, "Os pubis"))
        }

        // ==================== THORAX & SHOULDER GIRDLE ====================
        for (s in listOf(-1f, 1f)) {
            val t = suf(s)
            list.add(BoneLabelAnchor("lbl_clavicle_$t", "b_clavicula_$t", "Clavicula", Vec3(s * 0.20f, 0.945f, 0.12f), 0, 92, "Clavicula"))
            list.add(BoneLabelAnchor("lbl_scapula_$t", "b_scapula_$t", "Scapula", Vec3(s * 0.21f, 0.72f, -0.18f), 0, 84, "Scapula"))
        }
        list.add(BoneLabelAnchor("lbl_sternum", "b_sternum", "Sternum", Vec3(0f, 0.72f, 0.185f), 0, 94))
        list.add(BoneLabelAnchor("lbl_manubrium", "b_sternum", "Manubrium sterni", Vec3(0f, 0.875f, 0.168f), 2, 62))
        list.add(BoneLabelAnchor("lbl_xiphoid", "b_sternum", "Proc. xiphoideus", Vec3(0f, 0.505f, 0.175f), 2, 60))

        val roman = arrayOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII")
        for (i in 0..11) {
            val t = i / 11f
            val yBack = MeshBuilder.lerp(0.91f, 0.36f, t)
            val yFront = yBack - (0.045f + t * 0.065f)
            val maxWidth = 0.18f + sin((t * 0.88f + 0.12f) * PI).toFloat() * 0.135f
            val zPos = if (i < 10) 0.08f else -0.04f
            for (s in listOf(-1f, 1f)) {
                val tag = suf(s)
                list.add(
                    BoneLabelAnchor(
                        id = "lbl_rib_${i + 1}_$tag",
                        partId = "b_rib_${i + 1}_$tag",
                        latinName = "Costa ${roman[i]}",
                        worldPos = Vec3(s * maxWidth * 0.94f, (yBack + yFront) * 0.5f, zPos),
                        detailLevel = if (i in listOf(0, 4, 7, 10)) 1 else 2,
                        priority = if (i in listOf(0, 4, 7, 10)) 72 else 55,
                        dedupKey = "Costa ${roman[i]}"
                    )
                )
            }
        }
        list.add(BoneLabelAnchor("lbl_ribs_true", "b_rib_4_sin", "Costae verae", Vec3(0.265f, 0.70f, 0.09f), 0, 86))
        list.add(BoneLabelAnchor("lbl_ribs_false", "b_rib_9_sin", "Costae spuriae", Vec3(0.255f, 0.45f, 0.09f), 1, 74))
        list.add(BoneLabelAnchor("lbl_ribs_floating", "b_rib_11_sin", "Costae fluctuantes", Vec3(0.205f, 0.33f, -0.06f), 1, 72))

        // ==================== ARMS ====================
        for (s in listOf(-1f, 1f)) {
            val t = suf(s)
            list.add(BoneLabelAnchor("lbl_humerus_$t", "b_humerus_$t", "Humerus", Vec3(s * 0.395f, 0.56f, 0.01f), 0, 91, "Humerus"))
            list.add(BoneLabelAnchor("lbl_radius_$t", "b_radius_$t", "Radius", Vec3(s * 0.495f, 0.08f, 0.032f), 0, 88, "Radius"))
            list.add(BoneLabelAnchor("lbl_ulna_$t", "b_ulna_$t", "Ulna", Vec3(s * 0.435f, 0.06f, 0.005f), 0, 86, "Ulna"))
        }

        // ==================== HANDS (ALL 54 INDIVIDUAL BONES LABELED) ====================
        val carpalKeys = listOf(
            listOf("pisiforme", "triquetrum", "lunatum", "scaphoideum"),
            listOf("hamatum", "capitatum", "trapezoideum", "trapezium")
        )
        val carpalNames = listOf(
            listOf("Os pisiforme", "Os triquetrum", "Os lunatum", "Os scaphoideum"),
            listOf("Os hamatum", "Os capitatum", "Os trapezoideum", "Os trapezium")
        )
        val metacarpalSpecs = listOf(
            floatArrayOf(0.032f, -0.018f, 0.014f, 0.062f, -0.072f, 0.028f),
            floatArrayOf(0.022f, -0.034f, 0.008f, 0.036f, -0.106f, 0.014f),
            floatArrayOf(0.004f, -0.036f, 0.004f, 0.008f, -0.112f, 0.008f),
            floatArrayOf(-0.014f, -0.034f, 0.000f, -0.018f, -0.104f, 0.002f),
            floatArrayOf(-0.028f, -0.030f, -0.004f, -0.042f, -0.094f, -0.004f)
        )
        data class FingerAnchorSpec(val digit: Int, val startX: Float, val startY: Float, val startZ: Float, val dirX: Float, val dirY: Float, val dirZ: Float, val segLens: List<Float>, val roman: String)
        val handFingers = listOf(
            FingerAnchorSpec(1, 0.062f, -0.072f, 0.028f, 0.46f, -0.85f, 0.22f, listOf(0.034f, 0.026f), "I"),
            FingerAnchorSpec(2, 0.036f, -0.106f, 0.014f, 0.16f, -0.98f, 0.08f, listOf(0.044f, 0.030f, 0.022f), "II"),
            FingerAnchorSpec(3, 0.008f, -0.112f, 0.008f, 0.02f, -0.99f, 0.06f, listOf(0.048f, 0.034f, 0.024f), "III"),
            FingerAnchorSpec(4, -0.018f, -0.104f, 0.002f, -0.12f, -0.99f, 0.04f, listOf(0.044f, 0.031f, 0.022f), "IV"),
            FingerAnchorSpec(5, -0.042f, -0.094f, -0.004f, -0.26f, -0.96f, 0.02f, listOf(0.034f, 0.024f, 0.018f), "V")
        )

        for (s in listOf(-1f, 1f)) {
            val tag = suf(s)
            val wrist = Vec3(s * 0.496f, -0.200f, 0.028f)

            list.add(BoneLabelAnchor("lbl_carpals_$tag", "b_carpal_capitatum_$tag", "Ossa carpi", Vec3(wrist.x, wrist.y - 0.010f, wrist.z + 0.014f), 0, 81, "Ossa carpi"))
            list.add(BoneLabelAnchor("lbl_metacarpals_$tag", "b_metacarpal_3_$tag", "Ossa metacarpi", Vec3(wrist.x, wrist.y - 0.070f, wrist.z + 0.014f), 1, 70, "Ossa metacarpi"))
            list.add(BoneLabelAnchor("lbl_hand_phal_$tag", "b_h_ph_3_prox_$tag", "Phalanges manus", Vec3(wrist.x + s * 0.005f, wrist.y - 0.175f, wrist.z + 0.016f), 1, 69, "Phalanges manus"))

            for (row in 0..1) {
                for (col in 0..3) {
                    val cx = wrist.x + s * ((col - 1.5f) * 0.020f)
                    val cy = wrist.y - row * 0.021f
                    val cz = wrist.z + sin(col * 0.9f) * 0.005f + 0.010f
                    val name = carpalNames[row][col]
                    val key = carpalKeys[row][col]
                    list.add(BoneLabelAnchor("lbl_carpal_${tag}_${key}", "b_carpal_${key}_$tag", name, Vec3(cx, cy, cz), 2, 66, name))
                }
            }
            metacarpalSpecs.forEachIndexed { idx, sp ->
                val mx = wrist.x + s * ((sp[0] + sp[3]) * 0.5f)
                val my = wrist.y + (sp[1] + sp[4]) * 0.5f
                val mz = wrist.z + (sp[2] + sp[5]) * 0.5f + 0.008f
                val name = "Os metacarpi ${roman[idx]}"
                list.add(BoneLabelAnchor("lbl_mc_${tag}_${idx + 1}", "b_metacarpal_${idx + 1}_$tag", name, Vec3(mx, my, mz), 2, 61, name))
            }
            handFingers.forEach { f ->
                var cur = Vec3(wrist.x + s * f.startX, wrist.y + f.startY, wrist.z + f.startZ)
                f.segLens.forEachIndexed { idx, len ->
                    val next = Vec3(cur.x + s * f.dirX * len, cur.y + f.dirY * len, cur.z + f.dirZ * len)
                    val mid = Vec3((cur.x + next.x) * 0.5f, (cur.y + next.y) * 0.5f, (cur.z + next.z) * 0.5f + 0.008f)
                    val stageKey = when {
                        f.digit == 1 && idx == 0 -> "prox"
                        f.digit == 1 -> "dist"
                        idx == 0 -> "prox"
                        idx == 1 -> "med"
                        else -> "dist"
                    }
                    val stageLabel = when (stageKey) {
                        "prox" -> "Phalanx prox. ${f.roman}"
                        "med" -> "Phalanx med. ${f.roman}"
                        else -> "Phalanx dist. ${f.roman}"
                    }
                    list.add(BoneLabelAnchor("lbl_hp_${tag}_${f.digit}_$stageKey", "b_h_ph_${f.digit}_${stageKey}_$tag", stageLabel, mid, 2, 56, stageLabel))
                    cur = Vec3(next.x + s * f.dirX * 0.004f, next.y + f.dirY * 0.004f, next.z + f.dirZ * 0.004f)
                }
            }
        }

        // ==================== LEGS ====================
        for (s in listOf(-1f, 1f)) {
            val t = suf(s)
            list.add(BoneLabelAnchor("lbl_femur_$t", "b_femur_$t", "Femur", Vec3(s * 0.185f, -0.56f, 0.025f), 0, 93, "Femur"))
            list.add(BoneLabelAnchor("lbl_patella_$t", "b_patella_$t", "Patella", Vec3(s * 0.158f, -0.96f, 0.095f), 0, 87, "Patella"))
            list.add(BoneLabelAnchor("lbl_tibia_$t", "b_tibia_$t", "Tibia", Vec3(s * 0.155f, -1.30f, 0.022f), 0, 89, "Tibia"))
            list.add(BoneLabelAnchor("lbl_fibula_$t", "b_fibula_$t", "Fibula", Vec3(s * 0.220f, -1.30f, -0.018f), 0, 83, "Fibula"))
        }

        // ==================== FEET (ALL 52 INDIVIDUAL BONES LABELED) ====================
        for (s in listOf(-1f, 1f)) {
            val tag = suf(s)
            val baseX = s * 0.160f

            list.add(BoneLabelAnchor("lbl_tarsals_$tag", "b_tarsal_talus_$tag", "Ossa tarsi", Vec3(baseX, -1.64f, 0.01f), 0, 81, "Ossa tarsi"))
            list.add(BoneLabelAnchor("lbl_metatarsals_$tag", "b_metatarsal_3_$tag", "Ossa metatarsi", Vec3(baseX, -1.668f, 0.115f), 1, 70, "Ossa metatarsi"))
            list.add(BoneLabelAnchor("lbl_foot_phal_$tag", "b_f_ph_1_prox_$tag", "Phalanges pedis", Vec3(baseX, -1.690f, 0.195f), 1, 69, "Phalanges pedis"))

            list.add(BoneLabelAnchor("lbl_calcaneus_$tag", "b_tarsal_calcaneus_$tag", "Calcaneus", Vec3(baseX, -1.670f, -0.056f), 1, 74, "Calcaneus"))
            list.add(BoneLabelAnchor("lbl_talus_$tag", "b_tarsal_talus_$tag", "Talus", Vec3(baseX, -1.615f, -0.010f), 1, 72, "Talus"))
            list.add(BoneLabelAnchor("lbl_naviculare_$tag", "b_tarsal_naviculare_$tag", "Os naviculare", Vec3(baseX - s * 0.018f, -1.646f, 0.030f), 2, 65, "Os naviculare"))
            list.add(BoneLabelAnchor("lbl_cuboideum_$tag", "b_tarsal_cuboideum_$tag", "Os cuboideum", Vec3(baseX + s * 0.022f, -1.658f, 0.032f), 2, 64, "Os cuboideum"))
            list.add(BoneLabelAnchor("lbl_cun_med_$tag", "b_tarsal_cun_med_$tag", "Os cuneiforme med.", Vec3(baseX - s * 0.026f, -1.648f, 0.062f), 2, 62, "Os cuneiforme med."))
            list.add(BoneLabelAnchor("lbl_cun_int_$tag", "b_tarsal_cun_int_$tag", "Os cuneiforme interm.", Vec3(baseX - s * 0.004f, -1.648f, 0.064f), 2, 60, "Os cuneiforme interm."))
            list.add(BoneLabelAnchor("lbl_cun_lat_$tag", "b_tarsal_cun_lat_$tag", "Os cuneiforme lat.", Vec3(baseX + s * 0.018f, -1.652f, 0.064f), 2, 59, "Os cuneiforme lat."))

            for (t in 0..4) {
                val tx = s * (0.125f + t * 0.021f)
                val len = 0.082f - t * 0.004f
                val name = "Os metatarsi ${roman[t]}"
                list.add(BoneLabelAnchor("lbl_mt_${tag}_${t + 1}", "b_metatarsal_${t + 1}_$tag", name, Vec3(tx, -1.668f, 0.072f + len * 0.5f), 2, 60, name))
            }
            for (t in 0..4) {
                val digit = t + 1
                val tx = s * (0.125f + t * 0.021f)
                val segs = if (t == 0) listOf(0.036f, 0.028f) else listOf(0.026f, 0.018f, 0.014f)
                var curZ = 0.156f - t * 0.004f
                segs.forEachIndexed { idx, len ->
                    val stageKey = when {
                        digit == 1 && idx == 0 -> "prox"
                        digit == 1 -> "dist"
                        idx == 0 -> "prox"
                        idx == 1 -> "med"
                        else -> "dist"
                    }
                    val name = when (stageKey) {
                        "prox" -> "Phalanx prox. pedis ${roman[t]}"
                        "med" -> "Phalanx med. pedis ${roman[t]}"
                        else -> "Phalanx dist. pedis ${roman[t]}"
                    }
                    list.add(BoneLabelAnchor("lbl_fp_${tag}_${digit}_$stageKey", "b_f_ph_${digit}_${stageKey}_$tag", name, Vec3(tx, -1.690f, curZ + len * 0.5f), 2, 55, name))
                    curZ += len + 0.004f
                }
            }
        }

        return list
    }
}
