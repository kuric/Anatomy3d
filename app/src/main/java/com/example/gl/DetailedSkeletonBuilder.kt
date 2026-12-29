package com.example.gl

import com.example.data.AnatomyCategory
import com.example.data.Vec3
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Procedural 3D builders for the expanded 206-bone human skeleton.
 * Every single bone in Terminologia Anatomica is emitted as its own individually
 * pickable, highlightable, and labelable [ScenePart] matching [com.example.data.Full206BonesData].
 *
 * Coordinate convention (skeleton faces +Z):
 * - side = -1f (-X) = anatomical RIGHT (dx / dexter)
 * - side = +1f (+X) = anatomical LEFT  (sin / sinister)
 */
object DetailedSkeletonBuilder {

    private const val BONE_R = 0.93f
    private const val BONE_G = 0.89f
    private const val BONE_B = 0.80f

    private fun sideSuffix(side: Float): String = if (side < 0f) "dx" else "sin"

    /**
     * Exact list of the 162 bone IDs produced by this builder (safe for local JVM tests
     * because it does not touch OpenGL ES).
     */
    val builtBoneIds: List<String> by lazy {
        buildList(162) {
            add("b_frontale")
            add("b_parietale_dx"); add("b_parietale_sin")
            add("b_occipitale")
            add("b_temporale_dx"); add("b_temporale_sin")
            add("b_sphenoidale")
            add("b_ethmoidale")
            add("b_nasale_dx"); add("b_nasale_sin")
            add("b_zygomaticum_dx"); add("b_zygomaticum_sin")
            add("b_maxilla_dx"); add("b_maxilla_sin")
            add("b_lacrimale_dx"); add("b_lacrimale_sin")
            add("b_palatinum_dx"); add("b_palatinum_sin")
            add("b_concha_nasalis_inf_dx"); add("b_concha_nasalis_inf_sin")
            add("b_vomer")
            add("b_hyoideum")
            for (s in listOf("dx", "sin")) {
                add("b_malleus_$s"); add("b_incus_$s"); add("b_stapes_$s")
            }
            add("b_c1"); add("b_c2"); add("b_sacrum"); add("b_coccyx")
            for (i in 1..12) {
                add("b_rib_${i}_dx"); add("b_rib_${i}_sin")
            }
            val carpalKeys = listOf(
                "pisiforme", "triquetrum", "lunatum", "scaphoideum",
                "hamatum", "capitatum", "trapezoideum", "trapezium"
            )
            for (s in listOf("dx", "sin")) {
                carpalKeys.forEach { add("b_carpal_${it}_$s") }
                for (i in 1..5) add("b_metacarpal_${i}_$s")
                add("b_h_ph_1_prox_$s"); add("b_h_ph_1_dist_$s")
                for (d in 2..5) {
                    add("b_h_ph_${d}_prox_$s"); add("b_h_ph_${d}_med_$s"); add("b_h_ph_${d}_dist_$s")
                }
                listOf("talus", "calcaneus", "naviculare", "cuboideum", "cun_med", "cun_int", "cun_lat")
                    .forEach { add("b_tarsal_${it}_$s") }
                for (i in 1..5) add("b_metatarsal_${i}_$s")
                add("b_f_ph_1_prox_$s"); add("b_f_ph_1_dist_$s")
                for (d in 2..5) {
                    add("b_f_ph_${d}_prox_$s"); add("b_f_ph_${d}_med_$s"); add("b_f_ph_${d}_dist_$s")
                }
            }
        }
    }

    fun buildAll(): List<ScenePart> {
        val parts = ArrayList<ScenePart>(164)
        // Seamless sculpted cranium split into 6 individual pickable bones
        parts.addAll(buildSplitCranialVault())
        // Recessed anatomical cavities (non-pickable visual backing)
        parts.add(buildSkullCavities())
        // Deep & facial skull bones (15 individual bones)
        parts.add(buildSphenoidBone())
        parts.add(buildEthmoidBone())
        parts.addAll(buildNasalBones())
        parts.addAll(buildZygomaticBones())
        parts.addAll(buildMaxillaBones())
        parts.addAll(buildLacrimalBones())
        parts.addAll(buildPalatineBones())
        parts.addAll(buildInferiorConchae())
        parts.add(buildVomer())
        parts.add(buildHyoidBone())
        parts.addAll(buildEarOssicles())
        // Spine endpoints (4 individual bones)
        parts.add(buildAtlasC1())
        parts.add(buildAxisC2())
        parts.add(buildSacrum())
        parts.add(buildCoccyx())
        // All 24 individual ribs (I–XII × dx/sin)
        parts.addAll(buildAllRibs())
        // Hands (54 individual bones: 16 carpals + 10 metacarpals + 28 phalanges)
        parts.addAll(buildCarpals())
        parts.addAll(buildMetacarpals())
        parts.addAll(buildHandPhalanges())
        // Feet (52 individual bones: 14 tarsals + 10 metatarsals + 28 phalanges)
        parts.addAll(buildTarsals())
        parts.addAll(buildMetatarsals())
        parts.addAll(buildFootPhalanges())
        return parts
    }

    // ==================== SKULL (WATERTIGHT VAULT + INDIVIDUAL BONES) ====================

    private fun cranialVaultPoint(ux: Float, uy: Float, uz: Float): Vec3 {
        val cx = 0f
        val cy = 1.500f
        val cz = -0.014f

        val parietalBoss = if (uy > -0.10f && uz in -0.62f..0.22f) {
            val bz = (1f - ((uz + 0.20f) / 0.42f).let { it * it }).coerceIn(0f, 1f)
            val by = (1f - kotlin.math.abs(uy - 0.34f) / 0.68f).coerceIn(0f, 1f)
            0.011f * bz * by
        } else 0f

        val templeFlat = if (uz > 0.16f && uy < 0.38f && kotlin.math.abs(ux) > 0.45f) {
            (kotlin.math.abs(ux) - 0.45f) * 0.024f
        } else 0f

        val rx = 0.130f + parietalBoss - templeFlat
        val ry = 0.146f

        val occiputStretch = if (uz < -0.10f && uy in -0.65f..0.35f) {
            (-uz - 0.10f) * 0.020f
        } else 0f
        val rz = 0.158f + occiputStretch

        val browBand = if (uz > 0.55f && uy in -0.36f..0.04f) {
            val by = (1f - kotlin.math.abs(uy + 0.18f) / 0.20f).coerceIn(0f, 1f)
            val bx = (1f - (ux / 0.72f).let { it * it }).coerceIn(0f, 1f)
            0.011f * by * bx
        } else 0f

        val occiputBump = if (uz < -0.78f && kotlin.math.abs(uy + 0.18f) < 0.22f) {
            -0.009f * (1f - kotlin.math.abs(uy + 0.18f) / 0.22f)
        } else 0f

        val baseTuck = if (uy < -0.38f) (-uy - 0.38f) * 0.048f else 0f
        val faceRecess = if (uz > 0.30f && uy < -0.16f) (-uy - 0.16f) * (uz - 0.30f) * 0.088f else 0f

        val coronal = kotlin.math.abs(uz - 0.25f)
        val sagittal = kotlin.math.abs(ux)
        val lambdoid = kotlin.math.abs(uz + 0.54f - uy * 0.18f)
        var sutureIndent = 0f
        if (uy > 0.02f && coronal < 0.032f) sutureIndent -= (1f - coronal / 0.032f) * 0.0018f
        if (uy > 0.20f && uz in -0.56f..0.26f && sagittal < 0.028f) sutureIndent -= (1f - sagittal / 0.028f) * 0.0016f
        if (uy > -0.12f && lambdoid < 0.032f) sutureIndent -= (1f - lambdoid / 0.032f) * 0.0018f

        val scaleR = 1f + sutureIndent * 6.5f
        return Vec3(
            cx + ux * (rx - baseTuck) * scaleR,
            cy + uy * ry * scaleR,
            cz + uz * rz * scaleR + browBand + occiputBump - faceRecess
        )
    }

    private fun cranialVaultNormal(ux: Float, uy: Float, uz: Float): Vec3 {
        val p0 = cranialVaultPoint(ux, uy, uz)
        val ref = if (kotlin.math.abs(uy) < 0.9f) Vec3(0f, 1f, 0f) else Vec3(1f, 0f, 0f)
        val t1 = MeshBuilder.normalize(MeshBuilder.cross(Vec3(ux, uy, uz), ref))
        val t2 = MeshBuilder.normalize(MeshBuilder.cross(Vec3(ux, uy, uz), t1))
        val eps = 0.015f
        val u1 = MeshBuilder.normalize(Vec3(ux + t1.x * eps, uy + t1.y * eps, uz + t1.z * eps))
        val u2 = MeshBuilder.normalize(Vec3(ux + t2.x * eps, uy + t2.y * eps, uz + t2.z * eps))
        val d1 = MeshBuilder.sub(cranialVaultPoint(u1.x, u1.y, u1.z), p0)
        val d2 = MeshBuilder.sub(cranialVaultPoint(u2.x, u2.y, u2.z), p0)
        var n = MeshBuilder.normalize(MeshBuilder.cross(d2, d1))
        if (MeshBuilder.dot(n, Vec3(ux, uy, uz)) < 0f) n = MeshBuilder.neg(n)
        return n
    }

    private fun buildSplitCranialVault(): List<ScenePart> {
        val stacks = 30
        val slices = 44
        val stride = slices + 1

        val pts = ArrayList<Vec3>((stacks + 1) * stride)
        val norms = ArrayList<Vec3>((stacks + 1) * stride)
        val dirs = ArrayList<Vec3>((stacks + 1) * stride)

        for (i in 0..stacks) {
            val phi = PI * i / stacks
            val sinPhi = sin(phi).toFloat()
            val cosPhi = cos(phi).toFloat()
            for (j in 0..slices) {
                val theta = 2.0 * PI * j / slices
                val ux = sinPhi * cos(theta).toFloat()
                val uy = cosPhi
                val uz = sinPhi * sin(theta).toFloat()
                dirs.add(Vec3(ux, uy, uz))
                pts.add(cranialVaultPoint(ux, uy, uz))
                norms.add(cranialVaultNormal(ux, uy, uz))
            }
        }

        val frontalMesh = RawMesh()
        val parietalDxMesh = RawMesh()
        val parietalSinMesh = RawMesh()
        val occipitalMesh = RawMesh()
        val temporalDxMesh = RawMesh()
        val temporalSinMesh = RawMesh()

        fun addTriTo(target: RawMesh, a: Int, b: Int, c: Int) {
            val ia = target.addVertex(pts[a].x, pts[a].y, pts[a].z, norms[a].x, norms[a].y, norms[a].z)
            val ib = target.addVertex(pts[b].x, pts[b].y, pts[b].z, norms[b].x, norms[b].y, norms[b].z)
            val ic = target.addVertex(pts[c].x, pts[c].y, pts[c].z, norms[c].x, norms[c].y, norms[c].z)
            target.addTriangle(ia, ib, ic)
        }

        fun assignTri(a: Int, b: Int, c: Int) {
            val ux = (dirs[a].x + dirs[b].x + dirs[c].x) / 3f
            val uy = (dirs[a].y + dirs[b].y + dirs[c].y) / 3f
            val uz = (dirs[a].z + dirs[b].z + dirs[c].z) / 3f

            if (uz > 0.42f && uy < -0.25f) return

            val target = when {
                uz > 0.25f && uy >= -0.25f -> frontalMesh
                uz < -0.52f + uy * 0.14f || (uy < -0.40f && uz < -0.10f) -> occipitalMesh
                kotlin.math.abs(ux) > 0.56f && uy < 0.14f && uz in -0.58f..0.32f ->
                    if (ux < 0f) temporalDxMesh else temporalSinMesh
                uy < -0.46f && uz <= 0.42f -> occipitalMesh
                else -> if (ux < 0f) parietalDxMesh else parietalSinMesh
            }
            addTriTo(target, a, b, c)
        }

        for (i in 0 until stacks) {
            for (j in 0 until slices) {
                val a = i * stride + j
                val b = (i + 1) * stride + j
                val c = (i + 1) * stride + (j + 1)
                val d = i * stride + (j + 1)
                assignTri(a, b, d)
                assignTri(b, c, d)
            }
        }

        // Frontal supraorbital brow arches + glabella
        val frontalParts = ArrayList<RawMesh>()
        frontalParts.add(frontalMesh)
        for (side in listOf(-1f, 1f)) {
            val rimPts = MeshBuilder.bezierCurve(
                Vec3(side * 0.015f, 1.448f, 0.146f),
                Vec3(side * 0.048f, 1.460f, 0.150f),
                Vec3(side * 0.082f, 1.454f, 0.136f),
                Vec3(side * 0.097f, 1.434f, 0.114f),
                steps = 10
            )
            frontalParts.add(MeshBuilder.sweptTube(rimPts, List(rimPts.size) { 0.013f }, radialSegs = 8))
        }
        frontalParts.add(MeshBuilder.ellipsoid(Vec3(0f, 1.450f, 0.144f), 0.022f, 0.016f, 0.014f, 8, 10))

        // Left & right temporal bones with mastoid processes & posterior zygomatic arch roots
        val temporalParts = listOf(-1f, 1f).map { side ->
            val suf = sideSuffix(side)
            val baseMesh = if (side < 0f) temporalDxMesh else temporalSinMesh
            val list = ArrayList<RawMesh>()
            list.add(baseMesh)
            list.add(
                MeshBuilder.longBone(
                    Vec3(side * 0.104f, 1.390f, -0.052f),
                    Vec3(side * 0.098f, 1.340f, -0.056f),
                    shaftRadius = 0.018f, startBulbRadius = 0.024f, endBulbRadius = 0.015f,
                    radialSegs = 8, lengthSegs = 5
                )
            )
            val archRoot = MeshBuilder.bezierCurve(
                Vec3(side * 0.126f, 1.388f, 0.024f),
                Vec3(side * 0.132f, 1.392f, -0.012f),
                Vec3(side * 0.122f, 1.396f, -0.042f),
                Vec3(side * 0.110f, 1.398f, -0.058f),
                steps = 6
            )
            list.add(MeshBuilder.sweptTube(archRoot, List(archRoot.size) { 0.010f }, radialSegs = 8))
            ScenePart(
                partId = "b_temporale_$suf",
                category = AnatomyCategory.BONE,
                mesh = MeshBuilder.merge(list),
                r = BONE_R * 0.95f, g = BONE_G * 0.93f, b = BONE_B * 0.90f,
                shininess = 38f, specularStrength = 0.32f,
                pickShapes = listOf(PickShape.Sphere(Vec3(side * 0.108f, 1.430f, -0.028f), 0.058f)),
                pivot = Vec3(side * 0.118f, 1.425f, -0.02f)
            )
        }

        // Occipital foramen magnum base ring
        val occipitalParts = listOf(
            occipitalMesh,
            MeshBuilder.ellipsoid(Vec3(0f, 1.345f, -0.062f), 0.072f, 0.024f, 0.066f, 8, 14)
        )

        return listOf(
            ScenePart(
                partId = "b_frontale",
                category = AnatomyCategory.BONE,
                mesh = MeshBuilder.merge(frontalParts),
                r = BONE_R * 1.01f, g = BONE_G * 1.00f, b = BONE_B * 0.99f,
                shininess = 42f, specularStrength = 0.34f,
                pickShapes = listOf(PickShape.Sphere(Vec3(0f, 1.54f, 0.09f), 0.112f)),
                pivot = Vec3(0f, 1.54f, 0.09f)
            ),
            ScenePart(
                partId = "b_parietale_dx",
                category = AnatomyCategory.BONE,
                mesh = parietalDxMesh.toGpuMesh(),
                r = BONE_R * 0.97f, g = BONE_G * 0.96f, b = BONE_B * 0.94f,
                shininess = 40f, specularStrength = 0.32f,
                pickShapes = listOf(PickShape.Sphere(Vec3(-0.072f, 1.56f, -0.04f), 0.096f)),
                pivot = Vec3(-0.072f, 1.56f, -0.04f)
            ),
            ScenePart(
                partId = "b_parietale_sin",
                category = AnatomyCategory.BONE,
                mesh = parietalSinMesh.toGpuMesh(),
                r = BONE_R * 0.97f, g = BONE_G * 0.96f, b = BONE_B * 0.94f,
                shininess = 40f, specularStrength = 0.32f,
                pickShapes = listOf(PickShape.Sphere(Vec3(0.072f, 1.56f, -0.04f), 0.096f)),
                pivot = Vec3(0.072f, 1.56f, -0.04f)
            ),
            ScenePart(
                partId = "b_occipitale",
                category = AnatomyCategory.BONE,
                mesh = MeshBuilder.merge(occipitalParts),
                r = BONE_R * 0.93f, g = BONE_G * 0.91f, b = BONE_B * 0.89f,
                shininess = 36f, specularStrength = 0.28f,
                pickShapes = listOf(PickShape.Sphere(Vec3(0f, 1.44f, -0.11f), 0.10f)),
                pivot = Vec3(0f, 1.44f, -0.11f)
            )
        ) + temporalParts
    }

    /** Recessed shadowed orbits, piriform nasal aperture, ear canals & oral backing. Non-pickable. */
    private fun buildSkullCavities(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        for (side in listOf(-1f, 1f)) {
            meshes.add(
                MeshBuilder.ellipsoid(
                    center = Vec3(side * 0.054f, 1.412f, 0.112f),
                    rx = 0.036f, ry = 0.029f, rz = 0.026f,
                    stacks = 12, slices = 16
                ) { ux, uy, _ ->
                    val sq = 0.0045f * ux * ux * uy * uy
                    Vec3(ux * sq * 12f, uy * sq * 8f, 0f)
                }
            )
            meshes.add(
                MeshBuilder.ellipsoid(
                    center = Vec3(side * 0.123f, 1.384f, -0.024f),
                    rx = 0.008f, ry = 0.014f, rz = 0.011f,
                    stacks = 8, slices = 10
                )
            )
        }
        meshes.add(
            MeshBuilder.ellipsoid(
                center = Vec3(0f, 1.362f, 0.130f),
                rx = 0.024f, ry = 0.031f, rz = 0.024f,
                stacks = 12, slices = 14
            ) { ux, uy, _ ->
                val pinch = if (uy > 0f) -ux * uy * 0.016f else ux * (-uy) * 0.005f
                Vec3(pinch, 0f, 0f)
            }
        )
        meshes.add(MeshBuilder.ellipsoid(Vec3(0f, 1.284f, 0.110f), 0.048f, 0.026f, 0.036f, 8, 14))
        meshes.add(MeshBuilder.ellipsoid(Vec3(0f, 1.356f, 0.028f), 0.088f, 0.036f, 0.072f, 8, 12))
        return ScenePart(
            partId = "skull_cavities",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = 0.055f, g = 0.042f, b = 0.038f,
            shininess = 4f, specularStrength = 0.02f, rimStrength = 0.04f,
            pickShapes = emptyList(),
            pivot = Vec3(0f, 1.40f, 0.10f)
        )
    }

    private fun buildSphenoidBone(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        meshes.add(MeshBuilder.ellipsoid(Vec3(0f, 1.405f, 0.022f), 0.042f, 0.026f, 0.032f, 8, 10))
        for (side in listOf(-1f, 1f)) {
            meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.106f, 1.430f, 0.068f), 0.018f, 0.028f, 0.026f, 8, 10))
        }
        return ScenePart(
            partId = "b_sphenoidale",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R * 0.92f, g = BONE_G * 0.89f, b = BONE_B * 0.84f,
            pickShapes = listOf(
                PickShape.Sphere(Vec3(-0.105f, 1.43f, 0.068f), 0.036f),
                PickShape.Sphere(Vec3(0.105f, 1.43f, 0.068f), 0.036f)
            ),
            pivot = Vec3(-0.105f, 1.43f, 0.068f)
        )
    }

    private fun buildEthmoidBone(): ScenePart {
        val core = MeshBuilder.ellipsoid(Vec3(0f, 1.422f, 0.088f), 0.024f, 0.024f, 0.024f, 8, 10)
        val septum = MeshBuilder.ellipsoid(Vec3(0f, 1.376f, 0.132f), 0.004f, 0.022f, 0.024f, 6, 8)
        return ScenePart(
            partId = "b_ethmoidale",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(listOf(core, septum)),
            r = BONE_R * 0.90f, g = BONE_G * 0.86f, b = BONE_B * 0.80f,
            pickShapes = listOf(PickShape.Sphere(Vec3(0f, 1.41f, 0.11f), 0.028f)),
            pivot = Vec3(0f, 1.40f, 0.11f)
        )
    }

    private fun buildNasalBones(): List<ScenePart> = listOf(-1f, 1f).map { side ->
        val ridge = MeshBuilder.bezierCurve(
            Vec3(side * 0.006f, 1.448f, 0.144f),
            Vec3(side * 0.008f, 1.428f, 0.156f),
            Vec3(side * 0.011f, 1.408f, 0.162f),
            Vec3(side * 0.014f, 1.394f, 0.164f),
            steps = 6
        )
        val mesh = MeshBuilder.sweptTube(ridge, listOf(0.010f, 0.011f, 0.012f, 0.011f, 0.010f, 0.009f, 0.008f), radialSegs = 8)
        ScenePart(
            partId = "b_nasale_${sideSuffix(side)}",
            category = AnatomyCategory.BONE,
            mesh = mesh.toGpuMesh(),
            r = BONE_R * 1.02f, g = BONE_G * 1.01f, b = BONE_B * 0.98f,
            shininess = 44f, specularStrength = 0.36f,
            pickShapes = listOf(PickShape.Sphere(Vec3(side * 0.010f, 1.422f, 0.158f), 0.020f)),
            pivot = Vec3(side * 0.010f, 1.422f, 0.158f)
        )
    }

    private fun buildZygomaticBones(): List<ScenePart> = listOf(-1f, 1f).map { side ->
        val meshes = ArrayList<RawMesh>()
        val infraRim = MeshBuilder.bezierCurve(
            Vec3(side * 0.026f, 1.384f, 0.136f),
            Vec3(side * 0.056f, 1.376f, 0.140f),
            Vec3(side * 0.088f, 1.378f, 0.130f),
            Vec3(side * 0.102f, 1.384f, 0.106f),
            steps = 8
        )
        meshes.add(
            MeshBuilder.sweptTube(
                infraRim,
                listOf(0.011f, 0.012f, 0.014f, 0.017f, 0.019f, 0.021f, 0.020f, 0.018f, 0.015f),
                radialSegs = 8
            )
        )
        meshes.add(
            MeshBuilder.longBone(
                Vec3(side * 0.095f, 1.386f, 0.116f),
                Vec3(side * 0.094f, 1.442f, 0.116f),
                shaftRadius = 0.012f,
                startBulbRadius = 0.018f,
                endBulbRadius = 0.014f,
                radialSegs = 8, lengthSegs = 5
            )
        )
        val arch = MeshBuilder.bezierCurve(
            Vec3(side * 0.102f, 1.384f, 0.104f),
            Vec3(side * 0.128f, 1.386f, 0.072f),
            Vec3(side * 0.132f, 1.388f, 0.036f),
            Vec3(side * 0.124f, 1.390f, 0.008f),
            steps = 8
        )
        meshes.add(MeshBuilder.sweptTube(arch, List(arch.size) { 0.011f }, radialSegs = 8))
        ScenePart(
            partId = "b_zygomaticum_${sideSuffix(side)}",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            shininess = 42f, specularStrength = 0.35f,
            pickShapes = listOf(PickShape.Sphere(Vec3(side * 0.096f, 1.386f, 0.108f), 0.042f)),
            pivot = Vec3(side * 0.096f, 1.386f, 0.108f)
        )
    }

    private fun buildMaxillaBones(): List<ScenePart> = listOf(-1f, 1f).map { side ->
        val meshes = ArrayList<RawMesh>()
        // Frontal process beside nasal bridge
        meshes.add(
            MeshBuilder.longBone(
                Vec3(side * 0.024f, 1.372f, 0.142f),
                Vec3(side * 0.020f, 1.444f, 0.140f),
                shaftRadius = 0.011f, startBulbRadius = 0.015f, endBulbRadius = 0.012f,
                radialSegs = 8, lengthSegs = 5
            )
        )
        // Lateral piriform cheek curve
        val cheekCurve = MeshBuilder.bezierCurve(
            Vec3(side * 0.028f, 1.382f, 0.142f),
            Vec3(side * 0.038f, 1.356f, 0.140f),
            Vec3(side * 0.034f, 1.334f, 0.142f),
            Vec3(side * 0.008f, 1.334f, 0.148f),
            steps = 6
        )
        meshes.add(MeshBuilder.sweptTube(cheekCurve, List(cheekCurve.size) { 0.012f }, radialSegs = 8))
        // Cheek wall
        meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.056f, 1.350f, 0.114f), 0.034f, 0.032f, 0.030f, 8, 12))
        // Anterior nasal spine half
        meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.004f, 1.334f, 0.150f), 0.006f, 0.008f, 0.012f, 6, 8))
        // Half upper alveolar arch
        val archPts = (0..6).map { i ->
            val a = side * (1.28f * i / 6f)
            Vec3(sin(a) * 0.058f, 1.318f, 0.096f + cos(a) * 0.052f)
        }
        meshes.add(MeshBuilder.sweptTube(archPts, List(archPts.size) { 0.0155f }, radialSegs = 8, scaleY = 1.15f))
        // 5 upper teeth on this side
        val teethIndices = if (side < 0f) 0..4 else 5..9
        for (t in teethIndices) {
            val angle = (t - 4.5f) * 0.21f
            val tx = sin(angle) * 0.059f
            val tz = 0.098f + cos(angle) * 0.051f
            val isFront = kotlin.math.abs(t - 4.5f) < 1.6f
            meshes.add(
                MeshBuilder.ellipsoid(
                    center = Vec3(tx, 1.298f, tz),
                    rx = if (isFront) 0.0076f else 0.0068f,
                    ry = if (isFront) 0.015f else 0.013f,
                    rz = 0.0062f,
                    stacks = 6, slices = 8
                )
            )
        }
        ScenePart(
            partId = "b_maxilla_${sideSuffix(side)}",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R * 1.02f, g = BONE_G * 1.01f, b = BONE_B * 0.99f,
            shininess = 46f, specularStrength = 0.38f,
            pickShapes = listOf(PickShape.Capsule(Vec3(side * 0.012f, 1.335f, 0.132f), Vec3(side * 0.062f, 1.335f, 0.112f), 0.036f)),
            pivot = Vec3(side * 0.036f, 1.330f, 0.128f)
        )
    }

    private fun buildLacrimalBones(): List<ScenePart> = listOf(-1f, 1f).map { side ->
        val c = Vec3(side * 0.026f, 1.410f, 0.122f)
        ScenePart(
            partId = "b_lacrimale_${sideSuffix(side)}",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.ellipsoid(c, 0.009f, 0.018f, 0.014f, 6, 8).toGpuMesh(),
            r = BONE_R * 0.89f, g = BONE_G * 0.85f, b = BONE_B * 0.78f,
            pickShapes = listOf(PickShape.Sphere(c, 0.019f)),
            pivot = c
        )
    }

    private fun buildPalatineBones(): List<ScenePart> = listOf(-1f, 1f).map { side ->
        val c = Vec3(side * 0.022f, 1.314f, 0.080f)
        val horiz = MeshBuilder.ellipsoid(c, 0.022f, 0.008f, 0.024f, 6, 8)
        val vert = MeshBuilder.ellipsoid(Vec3(side * 0.030f, 1.332f, 0.072f), 0.006f, 0.022f, 0.016f, 6, 8)
        ScenePart(
            partId = "b_palatinum_${sideSuffix(side)}",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(listOf(horiz, vert)),
            r = BONE_R * 0.88f, g = BONE_G * 0.84f, b = BONE_B * 0.76f,
            pickShapes = listOf(PickShape.Sphere(c, 0.024f)),
            pivot = c
        )
    }

    private fun buildInferiorConchae(): List<ScenePart> = listOf(-1f, 1f).map { side ->
        val pts = MeshBuilder.bezierCurve(
            Vec3(side * 0.015f, 1.356f, 0.140f),
            Vec3(side * 0.019f, 1.354f, 0.124f),
            Vec3(side * 0.018f, 1.352f, 0.106f),
            Vec3(side * 0.014f, 1.350f, 0.090f),
            steps = 6
        )
        val mesh = MeshBuilder.sweptTube(pts, listOf(0.0045f, 0.0055f, 0.0062f, 0.0060f, 0.0055f, 0.0048f, 0.0040f), radialSegs = 6, scaleY = 1.45f)
        val c = Vec3(side * 0.016f, 1.354f, 0.126f)
        ScenePart(
            partId = "b_concha_nasalis_inf_${sideSuffix(side)}",
            category = AnatomyCategory.BONE,
            mesh = mesh.toGpuMesh(),
            r = BONE_R * 0.87f, g = BONE_G * 0.82f, b = BONE_B * 0.75f,
            pickShapes = listOf(PickShape.Sphere(c, 0.018f)),
            pivot = c
        )
    }

    private fun buildVomer(): ScenePart {
        val c = Vec3(0f, 1.350f, 0.134f)
        return ScenePart(
            partId = "b_vomer",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.ellipsoid(c, 0.0045f, 0.021f, 0.024f, 6, 8).toGpuMesh(),
            r = BONE_R * 0.88f, g = BONE_G * 0.83f, b = BONE_B * 0.76f,
            pickShapes = listOf(PickShape.Sphere(Vec3(0f, 1.352f, 0.138f), 0.018f)),
            pivot = c
        )
    }

    private fun buildHyoidBone(): ScenePart {
        val pts = MeshBuilder.bezierCurve(
            Vec3(-0.044f, 1.182f, 0.046f),
            Vec3(-0.036f, 1.170f, 0.088f),
            Vec3(0.036f, 1.170f, 0.088f),
            Vec3(0.044f, 1.182f, 0.046f),
            steps = 10
        )
        return ScenePart(
            partId = "b_hyoideum",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.sweptTube(pts, List(pts.size) { 0.0095f }, radialSegs = 8).toGpuMesh(),
            r = BONE_R, g = BONE_G, b = BONE_B,
            pickShapes = listOf(PickShape.Capsule(Vec3(-0.045f, 1.175f, 0.07f), Vec3(0.045f, 1.175f, 0.07f), 0.028f)),
            pivot = Vec3(0f, 1.175f, 0.08f)
        )
    }

    private fun buildEarOssicles(): List<ScenePart> {
        val out = ArrayList<ScenePart>(6)
        for (side in listOf(-1f, 1f)) {
            val suf = sideSuffix(side)
            val baseX = side * 0.128f
            val malleusC = Vec3(baseX, 1.406f, -0.012f)
            val incusC = Vec3(baseX - side * 0.007f, 1.397f, -0.024f)
            val stapesC = Vec3(baseX - side * 0.013f, 1.392f, -0.012f)

            out.add(
                ScenePart(
                    partId = "b_malleus_$suf",
                    category = AnatomyCategory.BONE,
                    mesh = MeshBuilder.ellipsoid(malleusC, 0.0065f, 0.0095f, 0.0065f, 6, 8).toGpuMesh(),
                    r = 0.96f, g = 0.92f, b = 0.84f,
                    shininess = 48f, specularStrength = 0.42f,
                    pickShapes = listOf(PickShape.Sphere(malleusC, 0.014f)),
                    pivot = malleusC
                )
            )
            out.add(
                ScenePart(
                    partId = "b_incus_$suf",
                    category = AnatomyCategory.BONE,
                    mesh = MeshBuilder.ellipsoid(incusC, 0.0065f, 0.0085f, 0.0065f, 6, 8).toGpuMesh(),
                    r = 0.95f, g = 0.91f, b = 0.82f,
                    shininess = 48f, specularStrength = 0.42f,
                    pickShapes = listOf(PickShape.Sphere(incusC, 0.014f)),
                    pivot = incusC
                )
            )
            out.add(
                ScenePart(
                    partId = "b_stapes_$suf",
                    category = AnatomyCategory.BONE,
                    mesh = MeshBuilder.ellipsoid(stapesC, 0.0055f, 0.0055f, 0.0075f, 6, 8).toGpuMesh(),
                    r = 0.97f, g = 0.93f, b = 0.86f,
                    shininess = 50f, specularStrength = 0.44f,
                    pickShapes = listOf(PickShape.Sphere(stapesC, 0.014f)),
                    pivot = stapesC
                )
            )
        }
        return out
    }

    // ==================== SPINE ENDPOINTS (C1, C2, SACRUM, COCCYX) ====================

    private fun buildAtlasC1(): ScenePart {
        val ringPts = (0..16).map { i ->
            val a = 2.0 * PI * i / 16.0
            Vec3(cos(a).toFloat() * 0.048f, 1.242f, -0.052f + sin(a).toFloat() * 0.040f)
        }
        val ring = MeshBuilder.sweptTube(ringPts, List(ringPts.size) { 0.012f }, radialSegs = 8)
        val leftWing = MeshBuilder.longBone(
            Vec3(-0.042f, 1.242f, -0.052f), Vec3(-0.072f, 1.242f, -0.056f),
            0.009f, 0.012f, 0.010f, radialSegs = 6, lengthSegs = 3
        )
        val rightWing = MeshBuilder.longBone(
            Vec3(0.042f, 1.242f, -0.052f), Vec3(0.072f, 1.242f, -0.056f),
            0.009f, 0.012f, 0.010f, radialSegs = 6, lengthSegs = 3
        )
        return ScenePart(
            partId = "b_c1",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(listOf(ring, leftWing, rightWing)),
            r = BONE_R, g = BONE_G, b = BONE_B,
            pickShapes = listOf(PickShape.Sphere(Vec3(0f, 1.242f, -0.052f), 0.054f)),
            pivot = Vec3(0f, 1.242f, -0.052f)
        )
    }

    private fun buildAxisC2(): ScenePart {
        val body = MeshBuilder.ellipsoid(Vec3(0f, 1.198f, -0.050f), 0.042f, 0.017f, 0.040f, 8, 12)
        val dens = MeshBuilder.longBone(
            Vec3(0f, 1.205f, -0.032f), Vec3(0f, 1.258f, -0.032f),
            0.012f, 0.014f, 0.010f, radialSegs = 8, lengthSegs = 4
        )
        val spinous = MeshBuilder.longBone(
            Vec3(0f, 1.198f, -0.078f), Vec3(0f, 1.186f, -0.128f),
            0.009f, 0.013f, 0.011f, radialSegs = 6, lengthSegs = 4
        )
        return ScenePart(
            partId = "b_c2",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(listOf(body, dens, spinous)),
            r = BONE_R, g = BONE_G, b = BONE_B,
            pickShapes = listOf(PickShape.Sphere(Vec3(0f, 1.198f, -0.050f), 0.050f)),
            pivot = Vec3(0f, 1.198f, -0.050f)
        )
    }

    private fun buildSacrum(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        meshes.add(
            MeshBuilder.ellipsoid(Vec3(0f, -0.062f, -0.095f), 0.096f, 0.112f, 0.046f, 14, 16) { ux, uy, _ ->
                val taper = if (uy < 0f) -ux * (-uy) * 0.062f else 0f
                val ridge = sin((uy + 1f) * 14f) * 0.003f
                Vec3(taper, 0f, -uy * 0.016f + ridge)
            }
        )
        for (side in listOf(-1f, 1f)) {
            meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.076f, -0.010f, -0.088f), 0.036f, 0.048f, 0.034f, 8, 10))
        }
        return ScenePart(
            partId = "b_sacrum",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R * 0.96f, g = BONE_G * 0.95f, b = BONE_B * 0.92f,
            pickShapes = listOf(PickShape.Capsule(Vec3(0f, 0.02f, -0.095f), Vec3(0f, -0.15f, -0.095f), 0.078f)),
            pivot = Vec3(0f, -0.06f, -0.095f)
        )
    }

    private fun buildCoccyx(): ScenePart {
        val pts = listOf(
            Vec3(0f, -0.165f, -0.092f),
            Vec3(0f, -0.205f, -0.086f),
            Vec3(0f, -0.236f, -0.072f)
        )
        val radii = listOf(0.024f, 0.018f, 0.010f)
        return ScenePart(
            partId = "b_coccyx",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.sweptTube(pts, radii, radialSegs = 8).toGpuMesh(),
            r = BONE_R * 0.94f, g = BONE_G * 0.92f, b = BONE_B * 0.88f,
            pickShapes = listOf(PickShape.Sphere(Vec3(0f, -0.20f, -0.084f), 0.040f)),
            pivot = Vec3(0f, -0.20f, -0.085f)
        )
    }

    // ==================== ALL 24 INDIVIDUAL RIBS (I–XII × dx/sin) ====================

    private fun buildAllRibs(): List<ScenePart> {
        val out = ArrayList<ScenePart>(24)
        val total = 12
        for (i in 0 until total) {
            val ribNumber = i + 1
            val t = i.toFloat() / (total - 1)
            val yBack = MeshBuilder.lerp(0.91f, 0.36f, t)
            val yFront = yBack - (0.045f + t * 0.065f)
            val maxWidth = 0.18f + sin((t * 0.88f + 0.12f) * PI).toFloat() * 0.135f
            val frontDepth = when {
                i < 7 -> 0.145f
                i < 10 -> 0.122f - (i - 7) * 0.022f
                else -> 0.04f - (i - 10) * 0.03f
            }
            val backDepth = -0.10f - sin(t * PI).toFloat() * 0.065f
            val shade = when {
                i < 7 -> 1.0f
                i < 10 -> 0.97f
                else -> 0.95f
            }

            for (side in listOf(-1f, 1f)) {
                val endX = when {
                    i < 7 -> side * 0.105f
                    i < 10 -> side * (0.125f + (i - 7) * 0.036f)
                    else -> side * (maxWidth * 0.82f)
                }
                val ribPts = if (i < 10) {
                    MeshBuilder.bezierCurve(
                        Vec3(side * 0.035f, yBack, backDepth),
                        Vec3(side * maxWidth * 1.05f, yBack - 0.01f, backDepth - 0.02f),
                        Vec3(side * maxWidth * 1.08f, (yBack + yFront) * 0.5f, frontDepth * 0.95f),
                        Vec3(endX, yFront, frontDepth),
                        steps = 14
                    )
                } else {
                    MeshBuilder.bezierCurve(
                        Vec3(side * 0.04f, yBack, backDepth),
                        Vec3(side * maxWidth * 0.72f, yBack - 0.02f, backDepth - 0.01f),
                        Vec3(side * maxWidth * 0.92f, yBack - 0.055f, 0.0f),
                        Vec3(endX, yFront, frontDepth),
                        steps = 12
                    )
                }
                val mesh = MeshBuilder.sweptTube(ribPts, List(ribPts.size) { 0.0145f }, radialSegs = 8, scaleY = 1.35f, scaleZ = 0.72f)
                val p0 = ribPts[0]
                val pMid = ribPts[ribPts.size / 2]
                val pEnd = ribPts.last()
                val pickShapes = listOf(
                    PickShape.Capsule(p0, pMid, 0.026f),
                    PickShape.Capsule(pMid, pEnd, 0.026f)
                )
                out.add(
                    ScenePart(
                        partId = "b_rib_${ribNumber}_${sideSuffix(side)}",
                        category = AnatomyCategory.BONE,
                        mesh = mesh.toGpuMesh(),
                        r = BONE_R * shade, g = BONE_G * shade, b = BONE_B * shade,
                        shininess = 36f, specularStrength = 0.30f,
                        pickShapes = pickShapes,
                        pivot = pMid
                    )
                )
            }
        }
        return out
    }

    // ==================== HANDS (16 CARPALS + 10 METACARPALS + 28 PHALANGES) ====================

    private fun buildCarpals(): List<ScenePart> {
        val out = ArrayList<ScenePart>(16)
        // Row 0 = proximal (ulnar -> radial), Row 1 = distal (ulnar -> radial)
        val keys = listOf(
            listOf("pisiforme", "triquetrum", "lunatum", "scaphoideum"),
            listOf("hamatum", "capitatum", "trapezoideum", "trapezium")
        )
        for (side in listOf(-1f, 1f)) {
            val suf = sideSuffix(side)
            val wrist = Vec3(side * 0.496f, -0.200f, 0.028f)
            for (row in 0..1) {
                for (col in 0..3) {
                    val cx = wrist.x + side * ((col - 1.5f) * 0.020f)
                    val cy = wrist.y - row * 0.021f
                    val cz = wrist.z + sin(col * 0.9f) * 0.005f
                    val c = Vec3(cx, cy, cz)
                    out.add(
                        ScenePart(
                            partId = "b_carpal_${keys[row][col]}_$suf",
                            category = AnatomyCategory.BONE,
                            mesh = MeshBuilder.ellipsoid(c, 0.0115f, 0.011f, 0.012f, 6, 8).toGpuMesh(),
                            r = BONE_R * 0.98f, g = BONE_G * 0.96f, b = BONE_B * 0.93f,
                            pickShapes = listOf(PickShape.Sphere(c, 0.015f)),
                            pivot = c
                        )
                    )
                }
            }
        }
        return out
    }

    private fun buildMetacarpals(): List<ScenePart> {
        val out = ArrayList<ScenePart>(10)
        val specs = listOf(
            floatArrayOf(0.032f, -0.018f, 0.014f, 0.062f, -0.072f, 0.028f),   // I (thumb)
            floatArrayOf(0.022f, -0.034f, 0.008f, 0.036f, -0.106f, 0.014f),   // II (index)
            floatArrayOf(0.004f, -0.036f, 0.004f, 0.008f, -0.112f, 0.008f),   // III (middle)
            floatArrayOf(-0.014f, -0.034f, 0.000f, -0.018f, -0.104f, 0.002f), // IV (ring)
            floatArrayOf(-0.028f, -0.030f, -0.004f, -0.042f, -0.094f, -0.004f)// V (pinky)
        )
        for (side in listOf(-1f, 1f)) {
            val suf = sideSuffix(side)
            val wrist = Vec3(side * 0.496f, -0.200f, 0.028f)
            specs.forEachIndexed { idx, s ->
                val a = Vec3(wrist.x + side * s[0], wrist.y + s[1], wrist.z + s[2])
                val b = Vec3(wrist.x + side * s[3], wrist.y + s[4], wrist.z + s[5])
                val mid = Vec3((a.x + b.x) * 0.5f, (a.y + b.y) * 0.5f, (a.z + b.z) * 0.5f)
                out.add(
                    ScenePart(
                        partId = "b_metacarpal_${idx + 1}_$suf",
                        category = AnatomyCategory.BONE,
                        mesh = MeshBuilder.longBone(a, b, 0.0068f, 0.0105f, 0.0105f, radialSegs = 6, lengthSegs = 4).toGpuMesh(),
                        r = BONE_R, g = BONE_G, b = BONE_B,
                        pickShapes = listOf(PickShape.Capsule(a, b, 0.014f)),
                        pivot = mid
                    )
                )
            }
        }
        return out
    }

    private fun buildHandPhalanges(): List<ScenePart> {
        val out = ArrayList<ScenePart>(28)
        data class FingerSpec(val digit: Int, val startX: Float, val startY: Float, val startZ: Float, val dirX: Float, val dirY: Float, val dirZ: Float, val segLens: List<Float>)
        val fingers = listOf(
            FingerSpec(1, 0.062f, -0.072f, 0.028f, 0.46f, -0.85f, 0.22f, listOf(0.034f, 0.026f)),
            FingerSpec(2, 0.036f, -0.106f, 0.014f, 0.16f, -0.98f, 0.08f, listOf(0.044f, 0.030f, 0.022f)),
            FingerSpec(3, 0.008f, -0.112f, 0.008f, 0.02f, -0.99f, 0.06f, listOf(0.048f, 0.034f, 0.024f)),
            FingerSpec(4, -0.018f, -0.104f, 0.002f, -0.12f, -0.99f, 0.04f, listOf(0.044f, 0.031f, 0.022f)),
            FingerSpec(5, -0.042f, -0.094f, -0.004f, -0.26f, -0.96f, 0.02f, listOf(0.034f, 0.024f, 0.018f))
        )
        for (side in listOf(-1f, 1f)) {
            val suf = sideSuffix(side)
            val wrist = Vec3(side * 0.496f, -0.200f, 0.028f)
            for (f in fingers) {
                var cur = Vec3(wrist.x + side * f.startX, wrist.y + f.startY, wrist.z + f.startZ)
                f.segLens.forEachIndexed { idx, len ->
                    val next = Vec3(cur.x + side * f.dirX * len, cur.y + f.dirY * len, cur.z + f.dirZ * len)
                    val baseR = 0.0072f - idx * 0.0011f
                    val stage = when {
                        f.digit == 1 && idx == 0 -> "prox"
                        f.digit == 1 -> "dist"
                        idx == 0 -> "prox"
                        idx == 1 -> "med"
                        else -> "dist"
                    }
                    val mid = Vec3((cur.x + next.x) * 0.5f, (cur.y + next.y) * 0.5f, (cur.z + next.z) * 0.5f)
                    out.add(
                        ScenePart(
                            partId = "b_h_ph_${f.digit}_${stage}_$suf",
                            category = AnatomyCategory.BONE,
                            mesh = MeshBuilder.longBone(
                                cur, next,
                                shaftRadius = baseR,
                                startBulbRadius = baseR * 1.45f,
                                endBulbRadius = baseR * 1.25f,
                                radialSegs = 6, lengthSegs = 3
                            ).toGpuMesh(),
                            r = BONE_R, g = BONE_G, b = BONE_B,
                            pickShapes = listOf(PickShape.Capsule(cur, next, 0.013f)),
                            pivot = mid
                        )
                    )
                    cur = Vec3(next.x + side * f.dirX * 0.004f, next.y + f.dirY * 0.004f, next.z + f.dirZ * 0.004f)
                }
            }
        }
        return out
    }

    // ==================== FEET (14 TARSALS + 10 METATARSALS + 28 PHALANGES) ====================

    private fun buildTarsals(): List<ScenePart> {
        val out = ArrayList<ScenePart>(14)
        for (side in listOf(-1f, 1f)) {
            val suf = sideSuffix(side)
            val baseX = side * 0.160f

            val calcC = Vec3(baseX, -1.670f, -0.046f)
            out.add(
                ScenePart(
                    partId = "b_tarsal_calcaneus_$suf",
                    category = AnatomyCategory.BONE,
                    mesh = MeshBuilder.ellipsoid(calcC, 0.036f, 0.034f, 0.056f, 10, 12).toGpuMesh(),
                    r = BONE_R * 0.98f, g = BONE_G * 0.96f, b = BONE_B * 0.93f,
                    pickShapes = listOf(PickShape.Sphere(calcC, 0.046f)),
                    pivot = calcC
                )
            )
            val talusC = Vec3(baseX, -1.622f, -0.010f)
            out.add(
                ScenePart(
                    partId = "b_tarsal_talus_$suf",
                    category = AnatomyCategory.BONE,
                    mesh = MeshBuilder.ellipsoid(talusC, 0.032f, 0.024f, 0.034f, 8, 10).toGpuMesh(),
                    r = BONE_R * 0.98f, g = BONE_G * 0.96f, b = BONE_B * 0.93f,
                    pickShapes = listOf(PickShape.Sphere(talusC, 0.034f)),
                    pivot = talusC
                )
            )
            val midFoot = listOf(
                "naviculare" to Vec3(side * -0.018f, -1.648f, 0.030f),
                "cuboideum" to Vec3(side * 0.022f, -1.660f, 0.032f),
                "cun_med" to Vec3(side * -0.026f, -1.652f, 0.062f),
                "cun_int" to Vec3(side * -0.004f, -1.652f, 0.064f),
                "cun_lat" to Vec3(side * 0.018f, -1.656f, 0.064f)
            )
            for ((key, offset) in midFoot) {
                val c = Vec3(baseX + offset.x, offset.y, offset.z)
                out.add(
                    ScenePart(
                        partId = "b_tarsal_${key}_$suf",
                        category = AnatomyCategory.BONE,
                        mesh = MeshBuilder.ellipsoid(c, 0.016f, 0.016f, 0.018f, 6, 8).toGpuMesh(),
                        r = BONE_R * 0.98f, g = BONE_G * 0.96f, b = BONE_B * 0.93f,
                        pickShapes = listOf(PickShape.Sphere(c, 0.020f)),
                        pivot = c
                    )
                )
            }
        }
        return out
    }

    private fun buildMetatarsals(): List<ScenePart> {
        val out = ArrayList<ScenePart>(10)
        for (side in listOf(-1f, 1f)) {
            val suf = sideSuffix(side)
            for (t in 0..4) {
                val tx = side * (0.125f + t * 0.021f)
                val len = 0.082f - t * 0.004f
                val r = if (t == 0) 0.012f else 0.0078f
                val a = Vec3(tx, -1.658f, 0.072f)
                val b = Vec3(tx, -1.688f, 0.072f + len)
                val mid = Vec3(tx, -1.672f, 0.072f + len * 0.5f)
                out.add(
                    ScenePart(
                        partId = "b_metatarsal_${t + 1}_$suf",
                        category = AnatomyCategory.BONE,
                        mesh = MeshBuilder.longBone(
                            a, b,
                            shaftRadius = r,
                            startBulbRadius = r * 1.45f,
                            endBulbRadius = r * 1.35f,
                            bendOffset = Vec3(0f, 0.010f, 0f),
                            radialSegs = 6, lengthSegs = 4
                        ).toGpuMesh(),
                        r = BONE_R, g = BONE_G, b = BONE_B,
                        pickShapes = listOf(PickShape.Capsule(a, b, 0.014f)),
                        pivot = mid
                    )
                )
            }
        }
        return out
    }

    private fun buildFootPhalanges(): List<ScenePart> {
        val out = ArrayList<ScenePart>(28)
        for (side in listOf(-1f, 1f)) {
            val suf = sideSuffix(side)
            for (t in 0..4) {
                val digit = t + 1
                val tx = side * (0.125f + t * 0.021f)
                val segs = if (t == 0) listOf(0.036f, 0.028f) else listOf(0.026f, 0.018f, 0.014f)
                var curZ = 0.156f - t * 0.004f
                segs.forEachIndexed { idx, len ->
                    val r = (if (t == 0) 0.011f else 0.0072f) - idx * 0.0010f
                    val a = Vec3(tx, -1.690f, curZ)
                    val b = Vec3(tx, -1.694f, curZ + len)
                    val stage = when {
                        digit == 1 && idx == 0 -> "prox"
                        digit == 1 -> "dist"
                        idx == 0 -> "prox"
                        idx == 1 -> "med"
                        else -> "dist"
                    }
                    val mid = Vec3(tx, -1.692f, curZ + len * 0.5f)
                    out.add(
                        ScenePart(
                            partId = "b_f_ph_${digit}_${stage}_$suf",
                            category = AnatomyCategory.BONE,
                            mesh = MeshBuilder.longBone(
                                a, b,
                                shaftRadius = r,
                                startBulbRadius = r * 1.38f,
                                endBulbRadius = r * 1.2f,
                                radialSegs = 6, lengthSegs = 3
                            ).toGpuMesh(),
                            r = BONE_R, g = BONE_G, b = BONE_B,
                            pickShapes = listOf(PickShape.Capsule(a, b, 0.013f)),
                            pivot = mid
                        )
                    )
                    curZ += len + 0.004f
                }
            }
        }
        return out
    }
}
