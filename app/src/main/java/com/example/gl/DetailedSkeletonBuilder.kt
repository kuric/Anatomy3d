package com.example.gl

import com.example.data.AnatomyCategory
import com.example.data.Vec3
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Procedural 3D builders for the expanded 206-bone human skeleton:
 * - Individual sculpted skull bones (with brow ridge, orbital sockets, nasal bridge, upper teeth)
 * - Hyoid bone & middle ear ossicles
 * - Atlas (C1), Axis (C2), Sacrum, Coccyx
 * - True (I–VII), False (VIII–X), and Floating (XI–XII) ribs
 * - Distinct Ischium & Pubis pelvic landmarks
 * - Segmented Carpals (16), Metacarpals (10), Hand Phalanges (28)
 * - Segmented Tarsals (14), Metatarsals (10), Foot Phalanges (28)
 */
object DetailedSkeletonBuilder {

    // Subtle realistic museum-bone ivory shading variations
    private const val BONE_R = 0.93f
    private const val BONE_G = 0.89f
    private const val BONE_B = 0.80f

    fun buildAll(): List<ScenePart> {
        val vault = buildSplitCranialVault()
        return listOf(
            // Seamless sculpted cranium split into individual pickable bones
            vault.frontal,
            vault.parietal,
            vault.occipital,
            vault.temporal,
            // Recessed anatomical cavities (orbits, piriform nasal aperture, ear canals, oral backing)
            buildSkullCavities(),
            // Individual facial & deep skull bones
            buildSphenoidBone(),
            buildEthmoidBone(),
            buildNasalBones(),
            buildZygomaticBones(),
            buildMaxilla(),
            buildLacrimalPalatineVomer(),
            buildHyoidBone(),
            buildEarOssicles(),
            // Spine details
            buildAtlasC1(),
            buildAxisC2(),
            buildSacrum(),
            buildCoccyx(),
            // Thorax split
            buildTrueRibs(),
            buildFalseRibs(),
            buildFloatingRibs(),
            // Pelvic landmarks
            buildIschium(),
            buildPubis(),
            // Hands (54 bones total)
            buildCarpals(),
            buildMetacarpals(),
            buildHandPhalanges(),
            // Feet (52 bones total)
            buildTarsals(),
            buildMetatarsals(),
            buildFootPhalanges()
        )
    }

    // ==================== SKULL (WATERTIGHT VAULT + SCULPTED FACE + DARK CAVITIES) ====================

    private data class CranialVaultParts(
        val frontal: ScenePart,
        val parietal: ScenePart,
        val occipital: ScenePart,
        val temporal: ScenePart
    )

    private fun cranialVaultPoint(ux: Float, uy: Float, uz: Float): Vec3 {
        val cx = 0f
        val cy = 1.500f
        val cz = -0.014f

        // Smooth human egg-shaped cranium: fuller parietal bosses, gently flatter temples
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

        // Subtle brow prominence across forehead just above eye sockets
        val browBand = if (uz > 0.55f && uy in -0.36f..0.04f) {
            val by = (1f - kotlin.math.abs(uy + 0.18f) / 0.20f).coerceIn(0f, 1f)
            val bx = (1f - (ux / 0.72f).let { it * it }).coerceIn(0f, 1f)
            0.011f * by * bx
        } else 0f

        // Subtle external occipital protuberance bump at rear base
        val occiputBump = if (uz < -0.78f && kotlin.math.abs(uy + 0.18f) < 0.22f) {
            -0.009f * (1f - kotlin.math.abs(uy + 0.18f) / 0.22f)
        } else 0f

        // Tuck lower skull base cleanly so it tapers into the neck above Atlas C1
        val baseTuck = if (uy < -0.38f) (-uy - 0.38f) * 0.048f else 0f
        // Pull front-lower wall slightly back behind orbital cavities
        val faceRecess = if (uz > 0.30f && uy < -0.16f) (-uy - 0.16f) * (uz - 0.30f) * 0.088f else 0f

        // Subtle micro-indent along major cranial sutures (coronal, sagittal, lambdoid)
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
        // Compute accurate smooth normal using small tangent perturbations on the unit sphere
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
        // Ensure normal points outward
        if (MeshBuilder.dot(n, Vec3(ux, uy, uz)) < 0f) n = MeshBuilder.neg(n)
        return n
    }

    private fun buildSplitCranialVault(): CranialVaultParts {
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
        val parietalMesh = RawMesh()
        val occipitalMesh = RawMesh()
        val temporalMesh = RawMesh()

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

            // Leave clean recessed opening at lower-front face for eye sockets & nasal cavity
            if (uz > 0.42f && uy < -0.25f) return

            val target = when {
                uz > 0.25f && uy >= -0.25f -> frontalMesh
                uz < -0.52f + uy * 0.14f || (uy < -0.40f && uz < -0.10f) -> occipitalMesh
                kotlin.math.abs(ux) > 0.56f && uy < 0.14f && uz in -0.58f..0.32f -> temporalMesh
                uy < -0.46f && uz <= 0.42f -> occipitalMesh
                else -> parietalMesh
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

        // Add sculpted supraorbital brow arches curving smoothly across the top of both orbits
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
        // Glabella bridge pad between brows
        frontalParts.add(MeshBuilder.ellipsoid(Vec3(0f, 1.450f, 0.144f), 0.022f, 0.016f, 0.014f, 8, 10))

        // Add mastoid processes & posterior zygomatic roots onto temporal bones
        val temporalParts = ArrayList<RawMesh>()
        temporalParts.add(temporalMesh)
        for (side in listOf(-1f, 1f)) {
            temporalParts.add(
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
            temporalParts.add(MeshBuilder.sweptTube(archRoot, List(archRoot.size) { 0.010f }, radialSegs = 8))
        }

        // Occipital foramen magnum base ring meeting Atlas C1 cleanly
        val occipitalParts = ArrayList<RawMesh>()
        occipitalParts.add(occipitalMesh)
        occipitalParts.add(MeshBuilder.ellipsoid(Vec3(0f, 1.345f, -0.062f), 0.072f, 0.024f, 0.066f, 8, 14))

        return CranialVaultParts(
            frontal = ScenePart(
                partId = "frontal_bone",
                category = AnatomyCategory.BONE,
                mesh = MeshBuilder.merge(frontalParts),
                r = BONE_R * 1.01f, g = BONE_G * 1.00f, b = BONE_B * 0.99f,
                shininess = 42f, specularStrength = 0.34f,
                pickShapes = listOf(PickShape.Sphere(Vec3(0f, 1.54f, 0.09f), 0.112f)),
                pivot = Vec3(0f, 1.54f, 0.09f)
            ),
            parietal = ScenePart(
                partId = "parietal_bone",
                category = AnatomyCategory.BONE,
                mesh = parietalMesh.toGpuMesh(),
                r = BONE_R * 0.97f, g = BONE_G * 0.96f, b = BONE_B * 0.94f,
                shininess = 40f, specularStrength = 0.32f,
                pickShapes = listOf(
                    PickShape.Sphere(Vec3(-0.072f, 1.56f, -0.04f), 0.098f),
                    PickShape.Sphere(Vec3(0.072f, 1.56f, -0.04f), 0.098f)
                ),
                pivot = Vec3(0f, 1.56f, -0.04f)
            ),
            occipital = ScenePart(
                partId = "occipital_bone",
                category = AnatomyCategory.BONE,
                mesh = MeshBuilder.merge(occipitalParts),
                r = BONE_R * 0.93f, g = BONE_G * 0.91f, b = BONE_B * 0.89f,
                shininess = 36f, specularStrength = 0.28f,
                pickShapes = listOf(PickShape.Sphere(Vec3(0f, 1.44f, -0.11f), 0.10f)),
                pivot = Vec3(0f, 1.44f, -0.11f)
            ),
            temporal = ScenePart(
                partId = "temporal_bone",
                category = AnatomyCategory.BONE,
                mesh = MeshBuilder.merge(temporalParts),
                r = BONE_R * 0.95f, g = BONE_G * 0.93f, b = BONE_B * 0.90f,
                shininess = 38f, specularStrength = 0.32f,
                pickShapes = listOf(
                    PickShape.Sphere(Vec3(-0.118f, 1.425f, -0.02f), 0.068f),
                    PickShape.Sphere(Vec3(0.118f, 1.425f, -0.02f), 0.068f)
                ),
                pivot = Vec3(0.118f, 1.425f, -0.02f)
            )
        )
    }

    /**
     * Deep shadowed orbital sockets, inverted-pear piriform nasal opening, external ear canals,
     * and recessed oral cavity behind the teeth. Non-pickable so ray-casting hits real bones.
     */
    private fun buildSkullCavities(): ScenePart {
        val meshes = ArrayList<RawMesh>()

        // Deep rounded-square eye sockets (orbits) nested snugly inside orbital bone rims
        for (side in listOf(-1f, 1f)) {
            meshes.add(
                MeshBuilder.ellipsoid(
                    center = Vec3(side * 0.054f, 1.412f, 0.112f),
                    rx = 0.036f, ry = 0.029f, rz = 0.026f,
                    stacks = 12, slices = 16
                ) { ux, uy, _ ->
                    // Subtly flatten corners into iconic rounded-trapezoid human skull orbit
                    val sq = 0.0045f * ux * ux * uy * uy
                    Vec3(ux * sq * 12f, uy * sq * 8f, 0f)
                }
            )
            // Dark ear canal (external acoustic meatus) ahead of mastoid process
            meshes.add(
                MeshBuilder.ellipsoid(
                    center = Vec3(side * 0.123f, 1.384f, -0.024f),
                    rx = 0.008f, ry = 0.014f, rz = 0.011f,
                    stacks = 8, slices = 10
                )
            )
        }

        // Inverted-pear piriform nasal aperture
        meshes.add(
            MeshBuilder.ellipsoid(
                center = Vec3(0f, 1.362f, 0.130f),
                rx = 0.024f, ry = 0.031f, rz = 0.024f,
                stacks = 12, slices = 14
            ) { ux, uy, _ ->
                // Narrow top apex under nasal bridge, broaden lower floor
                val pinch = if (uy > 0f) -ux * uy * 0.016f else ux * (-uy) * 0.005f
                Vec3(pinch, 0f, 0f)
            }
        )

        // Recessed dark oral cavity backing so upper/lower ivory teeth stand out crisply
        meshes.add(
            MeshBuilder.ellipsoid(
                center = Vec3(0f, 1.284f, 0.110f),
                rx = 0.048f, ry = 0.026f, rz = 0.036f,
                stacks = 8, slices = 14
            )
        )

        // Cranial base shadow plug closing view under palate
        meshes.add(
            MeshBuilder.ellipsoid(
                center = Vec3(0f, 1.356f, 0.028f),
                rx = 0.088f, ry = 0.036f, rz = 0.072f,
                stacks = 8, slices = 12
            )
        )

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
        // Central body inside skull base (sella turcica area)
        meshes.add(MeshBuilder.ellipsoid(Vec3(0f, 1.405f, 0.022f), 0.042f, 0.026f, 0.032f, 8, 10))
        // Flat butterfly greater wings nestled subtly on the side temples behind lateral orbital rim
        for (side in listOf(-1f, 1f)) {
            meshes.add(
                MeshBuilder.ellipsoid(
                    center = Vec3(side * 0.106f, 1.430f, 0.068f),
                    rx = 0.018f, ry = 0.028f, rz = 0.026f,
                    stacks = 8, slices = 10
                )
            )
        }
        return ScenePart(
            partId = "sphenoid_bone",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R * 0.92f, g = BONE_G * 0.89f, b = BONE_B * 0.84f,
            pickShapes = listOf(
                PickShape.Sphere(Vec3(-0.105f, 1.43f, 0.068f), 0.038f),
                PickShape.Sphere(Vec3(0.105f, 1.43f, 0.068f), 0.038f)
            ),
            pivot = Vec3(0.10f, 1.43f, 0.06f)
        )
    }

    private fun buildEthmoidBone(): ScenePart {
        // Internal upper cribriform core + razor-thin upper nasal septum visible inside dark nose cavity
        val core = MeshBuilder.ellipsoid(Vec3(0f, 1.422f, 0.088f), 0.024f, 0.024f, 0.024f, 8, 10)
        val septum = MeshBuilder.ellipsoid(Vec3(0f, 1.376f, 0.132f), 0.004f, 0.022f, 0.024f, 6, 8)
        return ScenePart(
            partId = "ethmoid_bone",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(listOf(core, septum)),
            r = BONE_R * 0.90f, g = BONE_G * 0.86f, b = BONE_B * 0.80f,
            pickShapes = listOf(PickShape.Sphere(Vec3(0f, 1.41f, 0.11f), 0.030f)),
            pivot = Vec3(0f, 1.40f, 0.11f)
        )
    }

    private fun buildNasalBones(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        for (side in listOf(-1f, 1f)) {
            val ridge = MeshBuilder.bezierCurve(
                Vec3(side * 0.006f, 1.448f, 0.144f),
                Vec3(side * 0.008f, 1.428f, 0.156f),
                Vec3(side * 0.011f, 1.408f, 0.162f),
                Vec3(side * 0.014f, 1.394f, 0.164f),
                steps = 6
            )
            meshes.add(MeshBuilder.sweptTube(ridge, listOf(0.010f, 0.011f, 0.012f, 0.011f, 0.010f, 0.009f, 0.008f), radialSegs = 8))
        }
        return ScenePart(
            partId = "nasal_bone",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R * 1.02f, g = BONE_G * 1.01f, b = BONE_B * 0.98f,
            shininess = 44f, specularStrength = 0.36f,
            pickShapes = listOf(PickShape.Sphere(Vec3(0f, 1.42f, 0.158f), 0.030f)),
            pivot = Vec3(0f, 1.42f, 0.158f)
        )
    }

    private fun buildZygomaticBones(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            // Prominent sculpted malar cheekbone curving under outer orbit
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
            // Strong outer orbital pillar rising straight to frontal brow corner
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
            // Slender sweeping zygomatic arch bridging to temporal bone root
            val arch = MeshBuilder.bezierCurve(
                Vec3(side * 0.102f, 1.384f, 0.104f),
                Vec3(side * 0.128f, 1.386f, 0.072f),
                Vec3(side * 0.132f, 1.388f, 0.036f),
                Vec3(side * 0.124f, 1.390f, 0.008f),
                steps = 8
            )
            meshes.add(MeshBuilder.sweptTube(arch, List(arch.size) { 0.011f }, radialSegs = 8))
            colliders.add(PickShape.Sphere(Vec3(side * 0.096f, 1.386f, 0.108f), 0.044f))
        }
        return ScenePart(
            partId = "zygomatic_bone",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            shininess = 42f, specularStrength = 0.35f,
            pickShapes = colliders,
            pivot = Vec3(0.096f, 1.386f, 0.108f)
        )
    }

    private fun buildMaxilla(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        for (side in listOf(-1f, 1f)) {
            // Frontal process rising cleanly along inner eye socket beside nasal bridge
            meshes.add(
                MeshBuilder.longBone(
                    Vec3(side * 0.024f, 1.372f, 0.142f),
                    Vec3(side * 0.020f, 1.444f, 0.140f),
                    shaftRadius = 0.011f, startBulbRadius = 0.015f, endBulbRadius = 0.012f,
                    radialSegs = 8, lengthSegs = 5
                )
            )
            // Lateral piriform cheek face curving around nasal cavity (sleek, NOT puffy)
            val cheekCurve = MeshBuilder.bezierCurve(
                Vec3(side * 0.028f, 1.382f, 0.142f),
                Vec3(side * 0.038f, 1.356f, 0.140f),
                Vec3(side * 0.034f, 1.334f, 0.142f),
                Vec3(side * 0.008f, 1.334f, 0.148f),
                steps = 6
            )
            meshes.add(MeshBuilder.sweptTube(cheekCurve, List(cheekCurve.size) { 0.012f }, radialSegs = 8))

            // Smooth recessed cheek wall linking nasal margin out to cheekbone underside
            meshes.add(
                MeshBuilder.ellipsoid(
                    center = Vec3(side * 0.056f, 1.350f, 0.114f),
                    rx = 0.034f, ry = 0.032f, rz = 0.030f,
                    stacks = 8, slices = 12
                )
            )
        }

        // Sharp anterior nasal spine at base of nasal opening
        meshes.add(MeshBuilder.ellipsoid(Vec3(0f, 1.334f, 0.150f), 0.010f, 0.008f, 0.012f, 6, 8))

        // U-shaped upper alveolar arch holding the teeth cleanly
        val archPts = (0..12).map { i ->
            val a = -1.28f + 2.56f * i / 12f
            Vec3(sin(a) * 0.058f, 1.318f, 0.096f + cos(a) * 0.052f)
        }
        meshes.add(MeshBuilder.sweptTube(archPts, List(archPts.size) { 0.0155f }, radialSegs = 8, scaleY = 1.15f))

        // 10 crisp, tightly-aligned upper ivory teeth curving along the U-arch
        for (t in 0..9) {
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

        return ScenePart(
            partId = "maxilla",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R * 1.02f, g = BONE_G * 1.01f, b = BONE_B * 0.99f,
            shininess = 46f, specularStrength = 0.38f,
            pickShapes = listOf(PickShape.Capsule(Vec3(-0.06f, 1.335f, 0.12f), Vec3(0.06f, 1.335f, 0.12f), 0.048f)),
            pivot = Vec3(0f, 1.325f, 0.13f)
        )
    }

    private fun buildLacrimalPalatineVomer(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        // Thin lower vomer septum continuing inside the dark nasal cavity
        meshes.add(MeshBuilder.ellipsoid(Vec3(0f, 1.350f, 0.134f), 0.004f, 0.019f, 0.022f, 6, 8))
        for (side in listOf(-1f, 1f)) {
            // Subtle medial orbital wall lacrimal plate
            meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.026f, 1.410f, 0.118f), 0.008f, 0.018f, 0.014f, 6, 8))
            // Hard palate rear plates inside roof of mouth
            meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.024f, 1.314f, 0.080f), 0.024f, 0.009f, 0.024f, 6, 8))
        }
        return ScenePart(
            partId = "lacrimal_palatine_vomer",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R * 0.88f, g = BONE_G * 0.83f, b = BONE_B * 0.76f,
            pickShapes = listOf(PickShape.Sphere(Vec3(0f, 1.36f, 0.125f), 0.032f)),
            pivot = Vec3(0f, 1.36f, 0.125f)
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
        val mesh = MeshBuilder.merge(listOf(MeshBuilder.sweptTube(pts, List(pts.size) { 0.0095f }, radialSegs = 8)))
        return ScenePart(
            partId = "hyoid_bone",
            category = AnatomyCategory.BONE,
            mesh = mesh,
            r = BONE_R, g = BONE_G, b = BONE_B,
            pickShapes = listOf(PickShape.Capsule(Vec3(-0.045f, 1.175f, 0.07f), Vec3(0.045f, 1.175f, 0.07f), 0.030f)),
            pivot = Vec3(0f, 1.175f, 0.08f)
        )
    }

    private fun buildEarOssicles(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val baseX = side * 0.126f
            meshes.add(MeshBuilder.ellipsoid(Vec3(baseX, 1.404f, -0.016f), 0.006f, 0.009f, 0.006f, 6, 8))
            meshes.add(MeshBuilder.ellipsoid(Vec3(baseX - side * 0.006f, 1.398f, -0.022f), 0.006f, 0.008f, 0.006f, 6, 8))
            meshes.add(MeshBuilder.ellipsoid(Vec3(baseX - side * 0.011f, 1.396f, -0.016f), 0.005f, 0.005f, 0.007f, 6, 8))
            colliders.add(PickShape.Sphere(Vec3(baseX, 1.40f, -0.018f), 0.026f))
        }
        return ScenePart(
            partId = "ear_ossicles",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = 0.96f, g = 0.92f, b = 0.84f,
            shininess = 48f, specularStrength = 0.42f,
            pickShapes = colliders,
            pivot = Vec3(0.126f, 1.40f, -0.018f)
        )
    }

    // ==================== SPINE DETAILS (C1, C2, SACRUM, COCCYX) ====================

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
            partId = "atlas_c1",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(listOf(ring, leftWing, rightWing)),
            r = BONE_R, g = BONE_G, b = BONE_B,
            pickShapes = listOf(PickShape.Sphere(Vec3(0f, 1.242f, -0.052f), 0.062f)),
            pivot = Vec3(0f, 1.242f, -0.052f)
        )
    }

    private fun buildAxisC2(): ScenePart {
        val body = MeshBuilder.ellipsoid(Vec3(0f, 1.198f, -0.050f), 0.042f, 0.017f, 0.040f, 8, 12)
        // Dens (odontoid peg rising into Atlas ring)
        val dens = MeshBuilder.longBone(
            Vec3(0f, 1.205f, -0.032f), Vec3(0f, 1.258f, -0.032f),
            0.012f, 0.014f, 0.010f, radialSegs = 8, lengthSegs = 4
        )
        val spinous = MeshBuilder.longBone(
            Vec3(0f, 1.198f, -0.078f), Vec3(0f, 1.186f, -0.128f),
            0.009f, 0.013f, 0.011f, radialSegs = 6, lengthSegs = 4
        )
        return ScenePart(
            partId = "axis_c2",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(listOf(body, dens, spinous)),
            r = BONE_R, g = BONE_G, b = BONE_B,
            pickShapes = listOf(PickShape.Sphere(Vec3(0f, 1.20f, -0.050f), 0.058f)),
            pivot = Vec3(0f, 1.198f, -0.050f)
        )
    }

    private fun buildSacrum(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        // Shield-shaped fused wedge of 5 sacral vertebrae
        meshes.add(
            MeshBuilder.ellipsoid(Vec3(0f, -0.062f, -0.095f), 0.096f, 0.112f, 0.046f, 14, 16) { ux, uy, _ ->
                val taper = if (uy < 0f) -ux * (-uy) * 0.062f else 0f
                val ridge = sin((uy + 1f) * 14f) * 0.003f
                Vec3(taper, 0f, -uy * 0.016f + ridge)
            }
        )
        // Subtle lateral alae ridges joining iliac bones
        for (side in listOf(-1f, 1f)) {
            meshes.add(
                MeshBuilder.ellipsoid(Vec3(side * 0.076f, -0.010f, -0.088f), 0.036f, 0.048f, 0.034f, 8, 10)
            )
        }
        return ScenePart(
            partId = "sacrum",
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
            partId = "coccyx",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(listOf(MeshBuilder.sweptTube(pts, radii, radialSegs = 8))),
            r = BONE_R * 0.94f, g = BONE_G * 0.92f, b = BONE_B * 0.88f,
            pickShapes = listOf(PickShape.Sphere(Vec3(0f, -0.20f, -0.084f), 0.044f)),
            pivot = Vec3(0f, -0.20f, -0.085f)
        )
    }

    // ==================== THORAX SPLIT (TRUE / FALSE / FLOATING RIBS) ====================

    private fun buildRibRange(startIdx: Int, endIdxInclusive: Int): Pair<RawMesh, List<PickShape>> {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        val total = 12
        for (i in startIdx..endIdxInclusive) {
            val t = i.toFloat() / (total - 1)
            val yBack = MeshBuilder.lerp(0.91f, 0.36f, t)
            val yFront = yBack - (0.045f + t * 0.065f)
            val maxWidth = 0.18f + sin((t * 0.88f + 0.12f) * PI).toFloat() * 0.135f
            val frontDepth = when {
                i < 7 -> 0.145f // Stops slightly short of sternum so costal cartilage bridges forward!
                i < 10 -> 0.122f - (i - 7) * 0.022f
                else -> 0.04f - (i - 10) * 0.03f
            }
            val backDepth = -0.10f - sin(t * PI).toFloat() * 0.065f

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
                meshes.add(MeshBuilder.sweptTube(ribPts, List(ribPts.size) { 0.0145f }, radialSegs = 8, scaleY = 1.35f, scaleZ = 0.72f))
            }
        }
        val midY = MeshBuilder.lerp(0.91f, 0.36f, ((startIdx + endIdxInclusive) * 0.5f) / (total - 1))
        val topY = MeshBuilder.lerp(0.91f, 0.36f, startIdx.toFloat() / (total - 1))
        val botY = MeshBuilder.lerp(0.91f, 0.36f, endIdxInclusive.toFloat() / (total - 1))
        for (side in listOf(-1f, 1f)) {
            if (endIdxInclusive < 10) {
                colliders.add(PickShape.Capsule(Vec3(side * 0.24f, topY, 0.0f), Vec3(side * 0.25f, botY, 0.0f), 0.068f))
            } else {
                colliders.add(PickShape.Capsule(Vec3(side * 0.14f, topY, -0.09f), Vec3(side * 0.20f, botY, -0.02f), 0.062f))
            }
        }
        // Dummy merged RawMesh helper
        val combined = RawMesh()
        for (m in meshes) {
            val baseOffset = (combined.positions.size / 3).toShort()
            combined.positions.addAll(m.positions)
            combined.normals.addAll(m.normals)
            for (idx in m.indices) combined.indices.add((idx + baseOffset).toShort())
        }
        return combined to colliders
    }

    private fun buildTrueRibs(): ScenePart {
        val (raw, colliders) = buildRibRange(0, 6)
        return ScenePart(
            partId = "ribs_true",
            category = AnatomyCategory.BONE,
            mesh = raw.toGpuMesh(),
            r = BONE_R, g = BONE_G, b = BONE_B,
            shininess = 36f, specularStrength = 0.30f,
            pickShapes = colliders,
            pivot = Vec3(0f, 0.70f, 0f)
        )
    }

    private fun buildFalseRibs(): ScenePart {
        val (raw, colliders) = buildRibRange(7, 9)
        return ScenePart(
            partId = "ribs_false",
            category = AnatomyCategory.BONE,
            mesh = raw.toGpuMesh(),
            r = BONE_R * 0.97f, g = BONE_G * 0.96f, b = BONE_B * 0.94f,
            shininess = 34f, specularStrength = 0.28f,
            pickShapes = colliders,
            pivot = Vec3(0f, 0.48f, 0f)
        )
    }

    private fun buildFloatingRibs(): ScenePart {
        val (raw, colliders) = buildRibRange(10, 11)
        return ScenePart(
            partId = "ribs_floating",
            category = AnatomyCategory.BONE,
            mesh = raw.toGpuMesh(),
            r = BONE_R * 0.95f, g = BONE_G * 0.93f, b = BONE_B * 0.90f,
            shininess = 32f, specularStrength = 0.26f,
            pickShapes = colliders,
            pivot = Vec3(0f, 0.34f, -0.08f)
        )
    }

    // ==================== PELVIS SUB-BONES (ISCHIUM & PUBIS) ====================

    private fun buildIschium(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val loopPts = MeshBuilder.bezierCurve(
                Vec3(side * 0.165f, -0.14f, -0.01f),
                Vec3(side * 0.158f, -0.245f, -0.036f),
                Vec3(side * 0.092f, -0.255f, 0.055f),
                Vec3(side * 0.025f, -0.205f, 0.116f),
                steps = 10
            )
            meshes.add(MeshBuilder.sweptTube(loopPts, List(loopPts.size) { 0.024f }, radialSegs = 8))
            // Ischial tuberosity knob
            meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.125f, -0.238f, -0.012f), 0.034f, 0.030f, 0.032f, 8, 10))
            colliders.add(PickShape.Sphere(Vec3(side * 0.12f, -0.22f, -0.01f), 0.068f))
        }
        return ScenePart(
            partId = "ischium",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R * 0.97f, g = BONE_G * 0.96f, b = BONE_B * 0.93f,
            pickShapes = colliders,
            pivot = Vec3(0.12f, -0.22f, -0.01f)
        )
    }

    private fun buildPubis(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        for (side in listOf(-1f, 1f)) {
            val archPts = MeshBuilder.bezierCurve(
                Vec3(side * 0.195f, -0.10f, 0.058f),
                Vec3(side * 0.145f, -0.175f, 0.118f),
                Vec3(side * 0.062f, -0.196f, 0.132f),
                Vec3(side * 0.012f, -0.196f, 0.134f),
                steps = 10
            )
            meshes.add(MeshBuilder.sweptTube(archPts, List(archPts.size) { 0.026f }, radialSegs = 10))
        }
        return ScenePart(
            partId = "pubis",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            pickShapes = listOf(PickShape.Capsule(Vec3(-0.12f, -0.18f, 0.12f), Vec3(0.12f, -0.18f, 0.12f), 0.058f)),
            pivot = Vec3(0f, -0.19f, 0.13f)
        )
    }

    // ==================== HANDS (16 CARPALS + 10 METACARPALS + 28 PHALANGES) ====================

    private fun buildCarpals(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val wrist = Vec3(side * 0.496f, -0.200f, 0.028f)
            // Two anatomical rows of 4 distinct rounded carpal bones each (8 per hand)
            for (row in 0..1) {
                for (col in 0..3) {
                    val cx = wrist.x + side * ((col - 1.5f) * 0.020f)
                    val cy = wrist.y - row * 0.021f
                    val cz = wrist.z + sin(col * 0.9f) * 0.005f
                    meshes.add(MeshBuilder.ellipsoid(Vec3(cx, cy, cz), 0.0115f, 0.011f, 0.012f, 6, 8))
                }
            }
            colliders.add(PickShape.Sphere(Vec3(wrist.x, wrist.y - 0.01f, wrist.z), 0.055f))
        }
        return ScenePart(
            partId = "carpals",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R * 0.98f, g = BONE_G * 0.96f, b = BONE_B * 0.93f,
            pickShapes = colliders,
            pivot = Vec3(-0.50f, -0.21f, 0.03f)
        )
    }

    private fun buildMetacarpals(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        val specs = listOf(
            // (dxStart, dyStart, dzStart, dxEnd, dyEnd, dzEnd)
            floatArrayOf(0.032f, -0.018f, 0.014f, 0.062f, -0.072f, 0.028f),   // I (thumb)
            floatArrayOf(0.022f, -0.034f, 0.008f, 0.036f, -0.106f, 0.014f),   // II (index)
            floatArrayOf(0.004f, -0.036f, 0.004f, 0.008f, -0.112f, 0.008f),   // III (middle)
            floatArrayOf(-0.014f, -0.034f, 0.000f, -0.018f, -0.104f, 0.002f), // IV (ring)
            floatArrayOf(-0.028f, -0.030f, -0.004f, -0.042f, -0.094f, -0.004f)// V (pinky)
        )
        for (side in listOf(-1f, 1f)) {
            val wrist = Vec3(side * 0.496f, -0.200f, 0.028f)
            for (s in specs) {
                val a = Vec3(wrist.x + side * s[0], wrist.y + s[1], wrist.z + s[2])
                val b = Vec3(wrist.x + side * s[3], wrist.y + s[4], wrist.z + s[5])
                meshes.add(MeshBuilder.longBone(a, b, 0.0068f, 0.0105f, 0.0105f, radialSegs = 6, lengthSegs = 4))
            }
            colliders.add(PickShape.Capsule(Vec3(wrist.x, wrist.y - 0.035f, wrist.z), Vec3(wrist.x + side * 0.01f, wrist.y - 0.11f, wrist.z + 0.01f), 0.056f))
        }
        return ScenePart(
            partId = "metacarpals",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            pickShapes = colliders,
            pivot = Vec3(-0.50f, -0.27f, 0.03f)
        )
    }

    private fun buildHandPhalanges(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        data class FingerSpec(val startX: Float, val startY: Float, val startZ: Float, val dirX: Float, val dirY: Float, val dirZ: Float, val segLens: List<Float>)
        val fingers = listOf(
            FingerSpec(0.062f, -0.072f, 0.028f, 0.46f, -0.85f, 0.22f, listOf(0.034f, 0.026f)),         // thumb (2)
            FingerSpec(0.036f, -0.106f, 0.014f, 0.16f, -0.98f, 0.08f, listOf(0.044f, 0.030f, 0.022f)), // index (3)
            FingerSpec(0.008f, -0.112f, 0.008f, 0.02f, -0.99f, 0.06f, listOf(0.048f, 0.034f, 0.024f)), // middle (3)
            FingerSpec(-0.018f, -0.104f, 0.002f, -0.12f, -0.99f, 0.04f, listOf(0.044f, 0.031f, 0.022f)),// ring (3)
            FingerSpec(-0.042f, -0.094f, -0.004f, -0.26f, -0.96f, 0.02f, listOf(0.034f, 0.024f, 0.018f))// pinky (3)
        )
        for (side in listOf(-1f, 1f)) {
            val wrist = Vec3(side * 0.496f, -0.200f, 0.028f)
            for (f in fingers) {
                var cur = Vec3(wrist.x + side * f.startX, wrist.y + f.startY, wrist.z + f.startZ)
                f.segLens.forEachIndexed { idx, len ->
                    val next = Vec3(cur.x + side * f.dirX * len, cur.y + f.dirY * len, cur.z + f.dirZ * len)
                    val baseR = 0.0072f - idx * 0.0011f
                    meshes.add(
                        MeshBuilder.longBone(
                            cur, next,
                            shaftRadius = baseR,
                            startBulbRadius = baseR * 1.45f,
                            endBulbRadius = baseR * 1.25f,
                            radialSegs = 6, lengthSegs = 3
                        )
                    )
                    cur = Vec3(next.x + side * f.dirX * 0.004f, next.y + f.dirY * 0.004f, next.z + f.dirZ * 0.004f)
                }
            }
            colliders.add(PickShape.Capsule(Vec3(wrist.x, wrist.y - 0.11f, wrist.z), Vec3(wrist.x + side * 0.015f, wrist.y - 0.23f, wrist.z + 0.02f), 0.068f))
        }
        return ScenePart(
            partId = "hand_phalanges",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            pickShapes = colliders,
            pivot = Vec3(-0.52f, -0.37f, 0.04f)
        )
    }

    // ==================== FEET (14 TARSALS + 10 METATARSALS + 28 PHALANGES) ====================

    private fun buildTarsals(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val baseX = side * 0.160f
            // Calcaneus (large heel bone)
            meshes.add(MeshBuilder.ellipsoid(Vec3(baseX, -1.670f, -0.046f), 0.036f, 0.034f, 0.056f, 10, 12))
            // Talus (ankle joint saddle)
            meshes.add(MeshBuilder.ellipsoid(Vec3(baseX, -1.622f, -0.010f), 0.032f, 0.024f, 0.034f, 8, 10))
            // Navicular, cuboid & 3 cuneiforms (5 distinct midfoot blocks)
            val offsets = listOf(
                Vec3(side * -0.018f, -1.648f, 0.030f),
                Vec3(side * 0.022f, -1.660f, 0.032f),
                Vec3(side * -0.026f, -1.652f, 0.062f),
                Vec3(side * -0.004f, -1.652f, 0.064f),
                Vec3(side * 0.018f, -1.656f, 0.064f)
            )
            offsets.forEach { o ->
                meshes.add(MeshBuilder.ellipsoid(Vec3(baseX + o.x, o.y, o.z), 0.016f, 0.016f, 0.018f, 6, 8))
            }
            colliders.add(PickShape.Capsule(Vec3(baseX, -1.65f, -0.06f), Vec3(baseX, -1.65f, 0.07f), 0.060f))
        }
        return ScenePart(
            partId = "tarsals",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R * 0.98f, g = BONE_G * 0.96f, b = BONE_B * 0.93f,
            pickShapes = colliders,
            pivot = Vec3(0.16f, -1.65f, 0.01f)
        )
    }

    private fun buildMetatarsals(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            for (t in 0..4) {
                val tx = side * (0.125f + t * 0.021f)
                val len = 0.082f - t * 0.004f
                val r = if (t == 0) 0.012f else 0.0078f
                meshes.add(
                    MeshBuilder.longBone(
                        Vec3(tx, -1.658f, 0.072f),
                        Vec3(tx, -1.688f, 0.072f + len),
                        shaftRadius = r,
                        startBulbRadius = r * 1.45f,
                        endBulbRadius = r * 1.35f,
                        bendOffset = Vec3(0f, 0.010f, 0f),
                        radialSegs = 6, lengthSegs = 4
                    )
                )
            }
            colliders.add(PickShape.Capsule(Vec3(side * 0.16f, -1.67f, 0.07f), Vec3(side * 0.16f, -1.69f, 0.16f), 0.058f))
        }
        return ScenePart(
            partId = "metatarsals",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            pickShapes = colliders,
            pivot = Vec3(0.165f, -1.67f, 0.12f)
        )
    }

    private fun buildFootPhalanges(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            for (t in 0..4) {
                val tx = side * (0.125f + t * 0.021f)
                val segs = if (t == 0) listOf(0.036f, 0.028f) else listOf(0.026f, 0.018f, 0.014f)
                var curZ = 0.156f - t * 0.004f
                segs.forEachIndexed { idx, len ->
                    val r = (if (t == 0) 0.011f else 0.0072f) - idx * 0.0010f
                    meshes.add(
                        MeshBuilder.longBone(
                            Vec3(tx, -1.690f, curZ),
                            Vec3(tx, -1.694f, curZ + len),
                            shaftRadius = r,
                            startBulbRadius = r * 1.38f,
                            endBulbRadius = r * 1.2f,
                            radialSegs = 6, lengthSegs = 3
                        )
                    )
                    curZ += len + 0.004f
                }
            }
            colliders.add(PickShape.Capsule(Vec3(side * 0.16f, -1.69f, 0.16f), Vec3(side * 0.16f, -1.69f, 0.24f), 0.062f))
        }
        return ScenePart(
            partId = "foot_phalanges",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            pickShapes = colliders,
            pivot = Vec3(0.17f, -1.69f, 0.20f)
        )
    }
}
