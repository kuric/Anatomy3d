package com.example.gl

import com.example.data.AnatomyCategory
import com.example.data.Vec3
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

sealed class PickShape {
    data class Sphere(val center: Vec3, val radius: Float) : PickShape()
    data class Capsule(val a: Vec3, val b: Vec3, val radius: Float) : PickShape()
}

data class ScenePart(
    val partId: String,
    val category: AnatomyCategory,
    val mesh: GpuMesh,
    val r: Float,
    val g: Float,
    val b: Float,
    val alpha: Float = 1.0f,
    val shininess: Float = 32f,
    val specularStrength: Float = 0.28f,
    val rimStrength: Float = 0.38f,
    val pickShapes: List<PickShape>,
    val pivot: Vec3 = Vec3(),
    val isTranslucentByDefault: Boolean = false
)

object AnatomySceneBuilder {

    // Warm ivory museum bone colors with subtle anatomical tonal variation
    private const val BONE_R = 0.93f
    private const val BONE_G = 0.89f
    private const val BONE_B = 0.81f

    private const val CARTILAGE_R = 0.78f
    private const val CARTILAGE_G = 0.82f
    private const val CARTILAGE_B = 0.85f

    // Deep anatomical striated muscle rose-crimson tone
    private const val MUSCLE_R = 0.76f
    private const val MUSCLE_G = 0.28f
    private const val MUSCLE_B = 0.30f

    fun buildBodyScene(): List<ScenePart> {
        val parts = ArrayList<ScenePart>()
        // Expanded 206-bone individual & segmented skeletal parts
        parts.addAll(DetailedSkeletonBuilder.buildAll())
        // Core axial & appendicular bones
        parts.add(buildMandible())
        parts.add(buildCervicalSpine())
        parts.add(buildThoracicSpine())
        parts.add(buildLumbarSpine())
        parts.add(buildClavicles())
        parts.add(buildScapulae())
        parts.add(buildSternum())
        parts.add(buildPelvis())
        parts.add(buildHumerusPair())
        parts.add(buildRadiusPair())
        parts.add(buildUlnaPair())
        parts.add(buildFemurPair())
        parts.add(buildPatellaPair())
        parts.add(buildTibiaPair())
        parts.add(buildFibulaPair())

        // Internal organs nested inside skeleton
        parts.add(buildBrain())
        parts.add(buildTrachea())
        parts.add(buildLungs())
        parts.add(buildHeart())
        parts.add(buildLiver())
        parts.add(buildStomach())
        parts.add(buildKidneys())
        parts.add(buildIntestines())
        parts.add(buildBladder())

        // Connective tissue structures (cartilage, discs, diaphragm, ligaments, tendons)
        parts.addAll(ConnectiveTissueBuilder.buildAll())

        // Outer muscular layer wrapping around skeleton & organs
        parts.add(buildPectoralis())
        parts.add(buildDeltoids())
        parts.add(buildBiceps())
        parts.add(buildForearmMuscles())
        parts.add(buildAbs())
        parts.add(buildBackMuscles())
        parts.add(buildGlutes())
        parts.add(buildQuadriceps())
        parts.add(buildCalves())

        return parts
    }

    fun buildCellScene(): List<ScenePart> = RealisticCellBuilder.buildCellScene()

    // ==================== SKELETON BUILDERS ====================

    private fun buildMandible(): ScenePart {
        val mandibleMeshes = ArrayList<RawMesh>()

        // Sleek U-shaped mandibular body sweeping from left gonial angle through chin to right angle
        val bodyPts = MeshBuilder.bezierCurve(
            Vec3(-0.084f, 1.268f, 0.024f),
            Vec3(-0.082f, 1.236f, 0.095f),
            Vec3(-0.044f, 1.228f, 0.148f),
            Vec3(0f, 1.226f, 0.152f),
            steps = 10
        ) + MeshBuilder.bezierCurve(
            Vec3(0f, 1.226f, 0.152f),
            Vec3(0.044f, 1.228f, 0.148f),
            Vec3(0.082f, 1.236f, 0.095f),
            Vec3(0.084f, 1.268f, 0.024f),
            steps = 10
        ).drop(1)
        val bodyRadii = bodyPts.indices.map { i ->
            val mid = kotlin.math.abs(i - bodyPts.size / 2f) / (bodyPts.size / 2f)
            0.021f - mid * 0.004f
        }
        mandibleMeshes.add(MeshBuilder.sweptTube(bodyPts, bodyRadii, 10, scaleY = 1.32f))

        // Crisp squared mental protuberance (chin)
        mandibleMeshes.add(MeshBuilder.ellipsoid(Vec3(0f, 1.228f, 0.146f), 0.036f, 0.026f, 0.022f, 10, 12))

        // Angled mandibular ramus, condyle (anchoring under ear), and coronoid process on both sides
        for (side in listOf(-1f, 1f)) {
            // Posterior ramus climbing to condyle under zygomatic arch root
            mandibleMeshes.add(
                MeshBuilder.longBone(
                    Vec3(side * 0.084f, 1.266f, 0.022f),
                    Vec3(side * 0.098f, 1.376f, 0.008f),
                    shaftRadius = 0.015f, startBulbRadius = 0.020f, endBulbRadius = 0.015f,
                    radialSegs = 8, lengthSegs = 6
                )
            )
            // Anterior ramus plate rising into coronoid tip behind cheekbone
            mandibleMeshes.add(
                MeshBuilder.longBone(
                    Vec3(side * 0.080f, 1.272f, 0.044f),
                    Vec3(side * 0.090f, 1.360f, 0.044f),
                    shaftRadius = 0.012f, startBulbRadius = 0.016f, endBulbRadius = 0.009f,
                    radialSegs = 6, lengthSegs = 5
                )
            )
            // Crisp gonial jaw corner boss
            mandibleMeshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.084f, 1.264f, 0.024f), 0.018f, 0.020f, 0.018f, 8, 10))
        }

        // 10 crisp lower ivory teeth aligned tightly underneath the upper maxilla dental arch
        for (t in 0..9) {
            val angle = (t - 4.5f) * 0.21f
            val tx = sin(angle) * 0.056f
            val tz = 0.095f + cos(angle) * 0.049f
            val isFront = kotlin.math.abs(t - 4.5f) < 1.6f
            mandibleMeshes.add(
                MeshBuilder.ellipsoid(
                    center = Vec3(tx, 1.268f, tz),
                    rx = if (isFront) 0.0070f else 0.0064f,
                    ry = if (isFront) 0.014f else 0.0125f,
                    rz = 0.0058f,
                    stacks = 6, slices = 8
                )
            )
        }

        val mesh = MeshBuilder.merge(mandibleMeshes)
        return ScenePart(
            partId = "mandible",
            category = AnatomyCategory.BONE,
            mesh = mesh,
            r = BONE_R, g = BONE_G, b = BONE_B,
            shininess = 42f, specularStrength = 0.34f,
            pickShapes = listOf(PickShape.Capsule(Vec3(-0.085f, 1.255f, 0.09f), Vec3(0.085f, 1.255f, 0.09f), 0.052f)),
            pivot = Vec3(0f, 1.255f, 0.09f)
        )
    }

    private fun buildVertebraStack(
        yStart: Float,
        yEnd: Float,
        count: Int,
        radiusX: Float,
        radiusY: Float,
        radiusZ: Float,
        zCurve: (Float) -> Float
    ): List<RawMesh> {
        val meshes = ArrayList<RawMesh>()
        for (i in 0 until count) {
            val t = if (count == 1) 0f else i.toFloat() / (count - 1)
            val y = MeshBuilder.lerp(yStart, yEnd, t)
            val z = zCurve(t)
            val s = 0.88f + 0.18f * t
            // Vertebral body
            meshes.add(MeshBuilder.ellipsoid(Vec3(0f, y, z), radiusX * s, radiusY, radiusZ * s, 8, 12))
            // Spinous process pointing backward
            meshes.add(
                MeshBuilder.longBone(
                    Vec3(0f, y, z - radiusZ * 0.6f),
                    Vec3(0f, y - 0.015f, z - radiusZ * 2.15f),
                    shaftRadius = radiusY * 0.42f,
                    startBulbRadius = radiusY * 0.6f,
                    endBulbRadius = radiusY * 0.45f,
                    radialSegs = 6, lengthSegs = 4
                )
            )
            // Transverse processes left & right
            for (side in listOf(-1f, 1f)) {
                meshes.add(
                    MeshBuilder.longBone(
                        Vec3(side * radiusX * 0.5f, y, z - radiusZ * 0.25f),
                        Vec3(side * radiusX * 1.48f, y, z - radiusZ * 0.55f),
                        shaftRadius = radiusY * 0.35f,
                        startBulbRadius = radiusY * 0.45f,
                        endBulbRadius = radiusY * 0.35f,
                        radialSegs = 6, lengthSegs = 4
                    )
                )
            }
        }
        return meshes
    }

    private fun buildCervicalSpine(): ScenePart {
        // C3–C7 below separate Atlas (C1) and Axis (C2)
        val meshes = buildVertebraStack(1.15f, 0.96f, 5, 0.044f, 0.0155f, 0.042f) { t ->
            -0.056f + sin(t * PI).toFloat() * 0.022f
        }
        return ScenePart(
            partId = "cervical_spine",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            pickShapes = listOf(PickShape.Capsule(Vec3(0f, 1.15f, -0.05f), Vec3(0f, 0.96f, -0.06f), 0.070f)),
            pivot = Vec3(0f, 1.05f, -0.05f)
        )
    }

    private fun buildThoracicSpine(): ScenePart {
        val meshes = buildVertebraStack(0.92f, 0.34f, 12, 0.050f, 0.018f, 0.048f) { t ->
            -0.07f - sin(t * PI).toFloat() * 0.075f
        }
        return ScenePart(
            partId = "thoracic_spine",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            pickShapes = listOf(PickShape.Capsule(Vec3(0f, 0.92f, -0.10f), Vec3(0f, 0.34f, -0.10f), 0.085f)),
            pivot = Vec3(0f, 0.63f, -0.12f)
        )
    }

    private fun buildLumbarSpine(): ScenePart {
        val meshes = buildVertebraStack(0.28f, 0.02f, 5, 0.062f, 0.025f, 0.056f) { t ->
            -0.08f + sin(t * PI).toFloat() * 0.045f
        }
        return ScenePart(
            partId = "lumbar_spine",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            pickShapes = listOf(PickShape.Capsule(Vec3(0f, 0.29f, -0.06f), Vec3(0f, 0.01f, -0.07f), 0.095f)),
            pivot = Vec3(0f, 0.15f, -0.06f)
        )
    }

    private fun buildClavicles(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val pts = MeshBuilder.bezierCurve(
                Vec3(side * 0.04f, 0.91f, 0.145f),
                Vec3(side * 0.14f, 0.945f, 0.19f),
                Vec3(side * 0.25f, 0.94f, 0.04f),
                Vec3(side * 0.36f, 0.92f, -0.02f),
                steps = 14
            )
            val radii = pts.indices.map { i ->
                val t = i.toFloat() / pts.lastIndex
                0.022f - 0.005f * sin(t * PI).toFloat()
            }
            meshes.add(MeshBuilder.sweptTube(pts, radii, 10))
            colliders.add(PickShape.Capsule(Vec3(side * 0.04f, 0.92f, 0.14f), Vec3(side * 0.36f, 0.92f, -0.01f), 0.042f))
        }
        return ScenePart(
            partId = "clavicle",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            shininess = 42f, specularStrength = 0.35f,
            pickShapes = colliders,
            pivot = Vec3(0f, 0.93f, 0.08f)
        )
    }

    private fun buildScapulae(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            // Triangular wing blade
            meshes.add(
                MeshBuilder.ellipsoid(
                    center = Vec3(side * 0.23f, 0.72f, -0.18f),
                    rx = 0.105f, ry = 0.165f, rz = 0.028f,
                    stacks = 12, slices = 14
                ) { ux, uy, _ ->
                    // Taper downward into classic triangular scapula silhouette
                    val taper = if (uy < 0f) -ux * (-uy) * 0.065f else 0f
                    Vec3(taper, 0f, if (uy > 0f) -0.01f else 0.012f)
                }
            )
            // Scapular spine & acromion ridge
            val spinePts = MeshBuilder.bezierCurve(
                Vec3(side * 0.14f, 0.80f, -0.195f),
                Vec3(side * 0.24f, 0.835f, -0.20f),
                Vec3(side * 0.34f, 0.88f, -0.14f),
                Vec3(side * 0.365f, 0.905f, -0.04f),
                steps = 10
            )
            meshes.add(MeshBuilder.sweptTube(spinePts, List(spinePts.size) { 0.020f }, 8))
            // Acromion shelf over shoulder head + anterior coracoid hook
            meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.365f, 0.910f, -0.025f), 0.032f, 0.015f, 0.036f, 8, 10))
            meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.325f, 0.875f, 0.038f), 0.016f, 0.016f, 0.026f, 6, 8))
            colliders.add(PickShape.Sphere(Vec3(side * 0.24f, 0.73f, -0.18f), 0.135f))
        }
        return ScenePart(
            partId = "scapula",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            pickShapes = colliders,
            pivot = Vec3(0f, 0.73f, -0.18f)
        )
    }

    private fun buildSternum(): ScenePart {
        val manubrium = MeshBuilder.ellipsoid(Vec3(0f, 0.858f, 0.145f), 0.068f, 0.056f, 0.020f, 10, 12) { _, uy, _ ->
            // Subtle suprasternal jugular notch dip at top
            Vec3(0f, if (uy > 0.75f) -0.012f * (uy - 0.75f) else 0f, 0f)
        }
        val body = MeshBuilder.ellipsoid(Vec3(0f, 0.695f, 0.168f), 0.042f, 0.148f, 0.019f, 14, 14) { _, uy, _ ->
            // Crisp costal joint scallops along lateral border
            val notch = sin((uy + 1f) * 16f) * 0.004f
            Vec3(notch, 0f, 0f)
        }
        val xiphoid = MeshBuilder.ellipsoid(Vec3(0f, 0.518f, 0.162f), 0.018f, 0.038f, 0.012f, 8, 10)
        return ScenePart(
            partId = "sternum",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(listOf(manubrium, body, xiphoid)),
            r = BONE_R, g = BONE_G, b = BONE_B,
            shininess = 44f, specularStrength = 0.38f,
            pickShapes = listOf(PickShape.Capsule(Vec3(0f, 0.88f, 0.16f), Vec3(0f, 0.52f, 0.16f), 0.068f)),
            pivot = Vec3(0f, 0.70f, 0.16f)
        )
    }

    private fun buildPelvis(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        // Left & right flared iliac wings (sacrum, coccyx, ischium & pubis are distinct selectable parts)
        for (side in listOf(-1f, 1f)) {
            meshes.add(
                MeshBuilder.ellipsoid(
                    center = Vec3(side * 0.165f, -0.01f, -0.01f),
                    rx = 0.115f, ry = 0.112f, rz = 0.068f,
                    stacks = 14, slices = 16
                ) { ux, uy, uz ->
                    Vec3(side * uy * 0.04f, 0f, ux * side * 0.04f + uz * 0.02f)
                }
            )
            // Iliac crest rim sweep
            val crestPts = MeshBuilder.bezierCurve(
                Vec3(side * 0.08f, 0.02f, -0.10f),
                Vec3(side * 0.22f, 0.09f, -0.06f),
                Vec3(side * 0.285f, 0.05f, 0.05f),
                Vec3(side * 0.23f, -0.05f, 0.11f),
                steps = 12
            )
            meshes.add(MeshBuilder.sweptTube(crestPts, List(crestPts.size) { 0.026f }, 10))
        }

        return ScenePart(
            partId = "pelvis",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            shininess = 36f, specularStrength = 0.30f,
            pickShapes = listOf(
                PickShape.Sphere(Vec3(-0.17f, -0.01f, 0.0f), 0.118f),
                PickShape.Sphere(Vec3(0.17f, -0.01f, 0.0f), 0.118f)
            ),
            pivot = Vec3(0f, -0.02f, 0f)
        )
    }

    private fun buildHumerusPair(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val shoulder = Vec3(side * 0.37f, 0.87f, -0.015f)
            val elbow = Vec3(side * 0.42f, 0.30f, 0.0f)
            meshes.add(
                MeshBuilder.longBone(
                    shoulder, elbow,
                    shaftRadius = 0.030f,
                    startBulbRadius = 0.056f,
                    endBulbRadius = 0.048f,
                    bendOffset = Vec3(side * 0.008f, 0f, -0.008f)
                )
            )
            // Humeral head ball into glenoid socket + greater tubercle bump
            meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.345f, 0.875f, -0.02f), 0.052f, 0.052f, 0.050f, 12, 14))
            meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.388f, 0.865f, 0.008f), 0.026f, 0.032f, 0.026f, 8, 10))
            // Elbow trochlea + medial/lateral epicondyles
            meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.42f, 0.298f, 0.0f), 0.058f, 0.024f, 0.028f, 10, 12))
            meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.385f, 0.292f, 0.002f), 0.022f, 0.022f, 0.022f, 8, 10))
            meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.455f, 0.292f, 0.002f), 0.020f, 0.020f, 0.020f, 8, 10))
            colliders.add(PickShape.Capsule(shoulder, elbow, 0.065f))
        }
        return ScenePart(
            partId = "humerus",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            shininess = 40f, specularStrength = 0.34f,
            pickShapes = colliders,
            pivot = Vec3(-0.39f, 0.58f, 0f)
        )
    }

    private fun buildRadiusPair(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val start = Vec3(side * 0.445f, 0.275f, 0.022f)
            val end = Vec3(side * 0.525f, -0.175f, 0.042f)
            meshes.add(
                MeshBuilder.longBone(
                    start, end,
                    shaftRadius = 0.017f,
                    startBulbRadius = 0.026f,
                    endBulbRadius = 0.030f,
                    bendOffset = Vec3(side * 0.014f, 0f, 0.006f)
                )
            )
            colliders.add(PickShape.Capsule(start, end, 0.045f))
        }
        return ScenePart(
            partId = "radius",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            pickShapes = colliders,
            pivot = Vec3(-0.49f, 0.05f, 0.03f)
        )
    }

    private fun buildUlnaPair(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val start = Vec3(side * 0.395f, 0.295f, -0.012f)
            val end = Vec3(side * 0.468f, -0.17f, 0.012f)
            meshes.add(
                MeshBuilder.longBone(
                    start, end,
                    shaftRadius = 0.016f,
                    startBulbRadius = 0.030f,
                    endBulbRadius = 0.022f,
                    bendOffset = Vec3(-side * 0.005f, 0f, -0.005f)
                )
            )
            colliders.add(PickShape.Capsule(start, end, 0.044f))
        }
        return ScenePart(
            partId = "ulna",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            pickShapes = colliders,
            pivot = Vec3(0.43f, 0.06f, 0f)
        )
    }



    private fun buildFemurPair(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val head = Vec3(side * 0.155f, -0.14f, 0.0f)
            val trochanter = Vec3(side * 0.242f, -0.185f, -0.005f)
            val knee = Vec3(side * 0.165f, -0.92f, 0.0f)
            // Femoral head ball + distinct greater & lesser trochanters
            meshes.add(MeshBuilder.ellipsoid(head, 0.054f, 0.054f, 0.054f, 12, 14))
            meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.256f, -0.172f, -0.010f), 0.032f, 0.044f, 0.034f, 8, 10))
            meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.212f, -0.242f, -0.020f), 0.022f, 0.022f, 0.022f, 6, 8))
            // Femoral neck connecting head to trochanter
            meshes.add(MeshBuilder.longBone(head, trochanter, 0.028f, 0.036f, 0.044f, radialSegs = 10, lengthSegs = 6))
            // Main femoral shaft bowing slightly forward
            meshes.add(
                MeshBuilder.longBone(
                    trochanter, knee,
                    shaftRadius = 0.037f,
                    startBulbRadius = 0.052f,
                    endBulbRadius = 0.058f,
                    bendOffset = Vec3(0f, 0f, 0.022f),
                    radialSegs = 14, lengthSegs = 16
                )
            )
            // Distinct paired medial & lateral femoral condyles (clean intercondylar notch at knee!)
            meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.132f, -0.922f, -0.008f), 0.036f, 0.042f, 0.054f, 10, 12))
            meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.198f, -0.922f, -0.008f), 0.034f, 0.042f, 0.054f, 10, 12))
            colliders.add(PickShape.Capsule(head, knee, 0.075f))
        }
        return ScenePart(
            partId = "femur",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            shininess = 42f, specularStrength = 0.35f,
            pickShapes = colliders,
            pivot = Vec3(0.19f, -0.55f, 0f)
        )
    }

    private fun buildPatellaPair(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val c = Vec3(side * 0.165f, -0.945f, 0.072f)
            meshes.add(MeshBuilder.ellipsoid(c, 0.040f, 0.044f, 0.022f, 10, 12))
            colliders.add(PickShape.Sphere(c, 0.065f))
        }
        return ScenePart(
            partId = "patella",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            shininess = 46f, specularStrength = 0.38f,
            pickShapes = colliders,
            pivot = Vec3(0.165f, -0.945f, 0.072f)
        )
    }

    private fun buildTibiaPair(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val top = Vec3(side * 0.16f, -0.99f, 0.0f)
            val ankle = Vec3(side * 0.15f, -1.60f, 0.0f)
            meshes.add(
                MeshBuilder.longBone(
                    top, ankle,
                    shaftRadius = 0.033f,
                    startBulbRadius = 0.060f,
                    endBulbRadius = 0.044f,
                    bendOffset = Vec3(0f, 0f, 0.012f),
                    radialSegs = 12, lengthSegs = 14
                )
            )
            // Broad tibial plateau + tibial tuberosity + medial malleolus at ankle
            meshes.add(MeshBuilder.ellipsoid(top, 0.066f, 0.030f, 0.050f, 10, 12))
            meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.16f, -1.052f, 0.044f), 0.020f, 0.024f, 0.020f, 6, 8))
            meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.125f, -1.608f, 0.004f), 0.020f, 0.032f, 0.026f, 8, 10))
            colliders.add(PickShape.Capsule(top, ankle, 0.06f))
        }
        return ScenePart(
            partId = "tibia",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            shininess = 40f, specularStrength = 0.32f,
            pickShapes = colliders,
            pivot = Vec3(0.155f, -1.29f, 0f)
        )
    }

    private fun buildFibulaPair(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val top = Vec3(side * 0.226f, -1.035f, -0.022f)
            val ankle = Vec3(side * 0.205f, -1.585f, -0.015f)
            meshes.add(
                MeshBuilder.longBone(
                    top, ankle,
                    shaftRadius = 0.014f,
                    startBulbRadius = 0.026f,
                    endBulbRadius = 0.025f,
                    radialSegs = 8, lengthSegs = 12
                )
            )
            // Lateral malleolus (malleolus lateralis) projecting slightly distal and lateral
            meshes.add(MeshBuilder.ellipsoid(Vec3(side * 0.214f, -1.608f, -0.014f), 0.022f, 0.032f, 0.024f, 10, 10))
            colliders.add(PickShape.Capsule(top, ankle, 0.045f))
        }
        return ScenePart(
            partId = "fibula",
            category = AnatomyCategory.BONE,
            mesh = MeshBuilder.merge(meshes),
            r = BONE_R, g = BONE_G, b = BONE_B,
            pickShapes = colliders,
            pivot = Vec3(0.215f, -1.30f, -0.02f)
        )
    }



    // ==================== INTERNAL ORGANS ====================

    private fun buildBrain(): ScenePart {
        val left = MeshBuilder.ellipsoid(
            Vec3(-0.046f, 1.50f, -0.015f),
            0.068f, 0.098f, 0.118f, 16, 18
        ) { ux, uy, uz ->
            val fold = (sin(uy * 20f) * cos(uz * 18f) + sin(ux * 22f)) * 0.0045f
            Vec3(ux * fold, uy * fold, uz * fold)
        }
        val right = MeshBuilder.ellipsoid(
            Vec3(0.046f, 1.50f, -0.015f),
            0.068f, 0.098f, 0.118f, 16, 18
        ) { ux, uy, uz ->
            val fold = (sin(uy * 20f) * cos(uz * 18f) + sin(ux * 22f)) * 0.0045f
            Vec3(ux * fold, uy * fold, uz * fold)
        }
        val cerebellum = MeshBuilder.ellipsoid(Vec3(0f, 1.40f, -0.088f), 0.072f, 0.040f, 0.042f, 10, 12)
        return ScenePart(
            partId = "brain",
            category = AnatomyCategory.ORGAN,
            mesh = MeshBuilder.merge(listOf(left, right, cerebellum)),
            r = 0.89f, g = 0.62f, b = 0.56f,
            shininess = 24f, specularStrength = 0.25f, rimStrength = 0.45f,
            pickShapes = listOf(PickShape.Sphere(Vec3(0f, 1.49f, -0.02f), 0.135f)),
            pivot = Vec3(0f, 1.49f, -0.02f)
        )
    }

    private fun buildTrachea(): ScenePart {
        val pts = listOf(Vec3(0f, 1.15f, 0.03f), Vec3(0f, 0.96f, 0.025f), Vec3(0f, 0.80f, 0.005f))
        val tube = MeshBuilder.sweptTube(pts, listOf(0.023f, 0.022f, 0.022f), 12)
        val leftBronchus = MeshBuilder.sweptTube(
            listOf(Vec3(0f, 0.80f, 0.005f), Vec3(0.11f, 0.72f, 0.0f)),
            listOf(0.017f, 0.014f), 8
        )
        val rightBronchus = MeshBuilder.sweptTube(
            listOf(Vec3(0f, 0.80f, 0.005f), Vec3(-0.11f, 0.72f, 0.0f)),
            listOf(0.017f, 0.014f), 8
        )
        return ScenePart(
            partId = "trachea",
            category = AnatomyCategory.ORGAN,
            mesh = MeshBuilder.merge(listOf(tube, leftBronchus, rightBronchus)),
            r = CARTILAGE_R * 0.82f, g = CARTILAGE_G * 0.96f, b = CARTILAGE_B * 1.05f,
            shininess = 36f, specularStrength = 0.35f,
            pickShapes = listOf(PickShape.Capsule(Vec3(0f, 1.15f, 0.03f), Vec3(0f, 0.79f, 0.01f), 0.048f)),
            pivot = Vec3(0f, 0.95f, 0.02f)
        )
    }

    private fun buildLungs(): ScenePart {
        // Right lung (viewer's left, -x) is slightly larger; Left lung (+x) has subtle cardiac notch
        val rightLung = MeshBuilder.ellipsoid(
            Vec3(-0.135f, 0.675f, 0.0f),
            0.108f, 0.21f, 0.105f, 16, 18
        ) { ux, uy, _ ->
            val taperTop = if (uy > 0f) -ux * uy * 0.035f else 0f
            val baseFlatten = if (uy < -0.5f) (uy + 0.5f) * -0.04f else 0f
            Vec3(taperTop, baseFlatten, 0f)
        }
        val leftLung = MeshBuilder.ellipsoid(
            Vec3(0.145f, 0.675f, -0.005f),
            0.098f, 0.205f, 0.102f, 16, 18
        ) { ux, uy, _ ->
            // Cardiac notch on medial lower face
            val notch = if (ux < -0.25f && uy < 0.05f) 0.034f else 0f
            Vec3(notch, 0f, 0f)
        }
        return ScenePart(
            partId = "lungs",
            category = AnatomyCategory.ORGAN,
            mesh = MeshBuilder.merge(listOf(rightLung, leftLung)),
            r = 0.87f, g = 0.54f, b = 0.59f,
            shininess = 22f, specularStrength = 0.22f, rimStrength = 0.48f,
            pickShapes = listOf(
                PickShape.Capsule(Vec3(-0.14f, 0.82f, 0.0f), Vec3(-0.14f, 0.52f, 0.0f), 0.105f),
                PickShape.Capsule(Vec3(0.15f, 0.82f, 0.0f), Vec3(0.15f, 0.52f, 0.0f), 0.10f)
            ),
            pivot = Vec3(0f, 0.67f, 0f)
        )
    }

    private fun buildHeart(): ScenePart {
        val body = MeshBuilder.ellipsoid(
            Vec3(0.045f, 0.625f, 0.058f),
            0.072f, 0.090f, 0.068f, 16, 18
        ) { ux, uy, _ ->
            // Point apex downward and slightly to subject's left (+x)
            val apexShift = if (uy < 0f) (-uy) * 0.032f else 0f
            val taper = if (uy < 0f) -ux * (-uy) * 0.024f else 0f
            Vec3(apexShift + taper, 0f, if (uy < 0f) -uy * 0.014f else 0f)
        }
        // Aorta arch emerging from top
        val aortaPts = MeshBuilder.bezierCurve(
            Vec3(0.025f, 0.68f, 0.055f),
            Vec3(0.01f, 0.785f, 0.05f),
            Vec3(0.05f, 0.79f, -0.01f),
            Vec3(0.03f, 0.69f, -0.04f),
            steps = 12
        )
        val aorta = MeshBuilder.sweptTube(aortaPts, List(aortaPts.size) { 0.020f }, 10)
        return ScenePart(
            partId = "heart",
            category = AnatomyCategory.ORGAN,
            mesh = MeshBuilder.merge(listOf(body, aorta)),
            r = 0.83f, g = 0.21f, b = 0.28f,
            shininess = 48f, specularStrength = 0.48f, rimStrength = 0.56f,
            pickShapes = listOf(PickShape.Sphere(Vec3(0.045f, 0.635f, 0.058f), 0.10f)),
            pivot = Vec3(0.045f, 0.635f, 0.058f)
        )
    }

    private fun buildLiver(): ScenePart {
        // Large right lobe (-x) tapering left across midline
        val rightLobe = MeshBuilder.ellipsoid(
            Vec3(-0.105f, 0.405f, 0.045f),
            0.125f, 0.088f, 0.086f, 14, 16
        ) { _, uy, _ ->
            Vec3(if (uy < 0f) -0.015f else 0f, 0f, 0f)
        }
        val leftLobe = MeshBuilder.ellipsoid(
            Vec3(0.02f, 0.435f, 0.055f),
            0.095f, 0.056f, 0.068f, 12, 14
        )
        return ScenePart(
            partId = "liver",
            category = AnatomyCategory.ORGAN,
            mesh = MeshBuilder.merge(listOf(rightLobe, leftLobe)),
            r = 0.61f, g = 0.27f, b = 0.20f,
            shininess = 38f, specularStrength = 0.36f, rimStrength = 0.44f,
            pickShapes = listOf(
                PickShape.Capsule(Vec3(-0.16f, 0.40f, 0.045f), Vec3(0.06f, 0.43f, 0.05f), 0.085f)
            ),
            pivot = Vec3(-0.07f, 0.41f, 0.05f)
        )
    }

    private fun buildStomach(): ScenePart {
        val pts = MeshBuilder.bezierCurve(
            Vec3(0.04f, 0.45f, 0.03f),
            Vec3(0.145f, 0.42f, 0.065f),
            Vec3(0.155f, 0.29f, 0.085f),
            Vec3(0.025f, 0.31f, 0.06f),
            steps = 16
        )
        val radii = pts.indices.map { i ->
            val t = i.toFloat() / pts.lastIndex
            0.030f + sin(t * PI).toFloat() * 0.052f
        }
        return ScenePart(
            partId = "stomach",
            category = AnatomyCategory.ORGAN,
            mesh = MeshBuilder.merge(listOf(MeshBuilder.sweptTube(pts, radii, 14))),
            r = 0.87f, g = 0.58f, b = 0.42f,
            shininess = 32f, specularStrength = 0.30f, rimStrength = 0.42f,
            pickShapes = listOf(PickShape.Capsule(Vec3(0.12f, 0.41f, 0.065f), Vec3(0.06f, 0.30f, 0.07f), 0.08f)),
            pivot = Vec3(0.09f, 0.36f, 0.06f)
        )
    }

    private fun buildKidneys(): ScenePart {
        val rightKidney = MeshBuilder.ellipsoid(
            Vec3(-0.095f, 0.235f, -0.072f),
            0.042f, 0.072f, 0.034f, 12, 14
        ) { ux, uy, _ -> Vec3(if (ux > 0f && kotlin.math.abs(uy) < 0.5f) -0.014f else 0f, 0f, 0f) }
        val leftKidney = MeshBuilder.ellipsoid(
            Vec3(0.095f, 0.265f, -0.072f),
            0.042f, 0.072f, 0.034f, 12, 14
        ) { ux, uy, _ -> Vec3(if (ux < 0f && kotlin.math.abs(uy) < 0.5f) 0.014f else 0f, 0f, 0f) }
        return ScenePart(
            partId = "kidneys",
            category = AnatomyCategory.ORGAN,
            mesh = MeshBuilder.merge(listOf(rightKidney, leftKidney)),
            r = 0.62f, g = 0.28f, b = 0.37f,
            shininess = 36f, specularStrength = 0.34f, rimStrength = 0.46f,
            pickShapes = listOf(
                PickShape.Sphere(Vec3(-0.095f, 0.235f, -0.072f), 0.075f),
                PickShape.Sphere(Vec3(0.095f, 0.265f, -0.072f), 0.075f)
            ),
            pivot = Vec3(0f, 0.25f, -0.072f)
        )
    }

    private fun buildIntestines(): ScenePart {
        // Outer colon frame + inner coiled small intestine serpentine
        val colonPts = listOf(
            Vec3(-0.145f, 0.05f, 0.045f),
            Vec3(-0.155f, 0.22f, 0.048f),
            Vec3(-0.11f, 0.275f, 0.072f),
            Vec3(0.0f, 0.26f, 0.088f),
            Vec3(0.115f, 0.275f, 0.070f),
            Vec3(0.155f, 0.22f, 0.045f),
            Vec3(0.145f, 0.06f, 0.042f),
            Vec3(0.06f, 0.005f, 0.032f),
            Vec3(0f, -0.055f, 0.018f)
        )
        val colon = MeshBuilder.sweptTube(colonPts, List(colonPts.size) { 0.034f }, 12)

        val smallPts = ArrayList<Vec3>()
        for (i in 0..32) {
            val t = i / 32f
            val x = sin(t * PI * 6.5).toFloat() * 0.095f
            val y = MeshBuilder.lerp(0.21f, 0.045f, t)
            val z = 0.068f + cos(t * PI * 6.5).toFloat() * 0.022f
            smallPts.add(Vec3(x, y, z))
        }
        val small = MeshBuilder.sweptTube(smallPts, List(smallPts.size) { 0.022f }, 10)
        return ScenePart(
            partId = "intestines",
            category = AnatomyCategory.ORGAN,
            mesh = MeshBuilder.merge(listOf(colon, small)),
            r = 0.84f, g = 0.61f, b = 0.50f,
            shininess = 26f, specularStrength = 0.26f, rimStrength = 0.42f,
            pickShapes = listOf(PickShape.Capsule(Vec3(-0.11f, 0.14f, 0.055f), Vec3(0.11f, 0.14f, 0.055f), 0.115f)),
            pivot = Vec3(0f, 0.14f, 0.055f)
        )
    }

    private fun buildBladder(): ScenePart {
        val mesh = MeshBuilder.ellipsoid(Vec3(0f, -0.135f, 0.055f), 0.056f, 0.052f, 0.050f, 12, 14)
        return ScenePart(
            partId = "bladder",
            category = AnatomyCategory.ORGAN,
            mesh = MeshBuilder.merge(listOf(mesh)),
            r = 0.36f, g = 0.64f, b = 0.94f,
            shininess = 40f, specularStrength = 0.40f, rimStrength = 0.52f,
            pickShapes = listOf(PickShape.Sphere(Vec3(0f, -0.135f, 0.055f), 0.075f)),
            pivot = Vec3(0f, -0.135f, 0.055f)
        )
    }

    // ==================== MUSCULAR SYSTEM LAYER ====================

    private fun buildPectoralis(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            meshes.add(
                MeshBuilder.ellipsoid(
                    center = Vec3(side * 0.145f, 0.73f, 0.185f),
                    rx = 0.135f, ry = 0.118f, rz = 0.052f,
                    stacks = 12, slices = 16
                ) { ux, uy, uz ->
                    // Taper laterally into shoulder tendon & add gentle fiber contour
                    val fan = if (ux * side > 0.2f) uy * 0.045f else 0f
                    val striation = sin(uy * 30f + ux * 10f) * 0.0025f
                    Vec3(0f, fan, striation * uz.coerceAtLeast(0f))
                }
            )
            colliders.add(PickShape.Sphere(Vec3(side * 0.15f, 0.73f, 0.185f), 0.125f))
        }
        return ScenePart(
            partId = "muscle_pectoralis",
            category = AnatomyCategory.MUSCLE,
            mesh = MeshBuilder.merge(meshes),
            r = MUSCLE_R, g = MUSCLE_G, b = MUSCLE_B,
            shininess = 26f, specularStrength = 0.24f, rimStrength = 0.56f,
            pickShapes = colliders,
            pivot = Vec3(0f, 0.73f, 0.18f)
        )
    }

    private fun buildDeltoids(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val c = Vec3(side * 0.365f, 0.855f, -0.015f)
            meshes.add(
                MeshBuilder.ellipsoid(c, 0.095f, 0.118f, 0.096f, 14, 16) { ux, uy, uz ->
                    val taper = if (uy < 0f) -ux * (-uy) * 0.032f else 0f
                    Vec3(taper, 0f, if (uy < 0f) -uz * (-uy) * 0.02f else 0f)
                }
            )
            colliders.add(PickShape.Sphere(c, 0.105f))
        }
        return ScenePart(
            partId = "muscle_deltoid",
            category = AnatomyCategory.MUSCLE,
            mesh = MeshBuilder.merge(meshes),
            r = MUSCLE_R * 1.04f, g = MUSCLE_G * 0.96f, b = MUSCLE_B * 0.96f,
            shininess = 26f, specularStrength = 0.25f, rimStrength = 0.56f,
            pickShapes = colliders,
            pivot = Vec3(0.365f, 0.855f, -0.015f)
        )
    }

    private fun buildBiceps(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val top = Vec3(side * 0.382f, 0.76f, 0.015f)
            val bot = Vec3(side * 0.422f, 0.34f, 0.022f)
            meshes.add(
                MeshBuilder.longBone(
                    top, bot,
                    shaftRadius = 0.064f,
                    startBulbRadius = 0.044f,
                    endBulbRadius = 0.040f,
                    bendOffset = Vec3(side * 0.008f, 0f, 0.016f),
                    radialSegs = 14, lengthSegs = 12
                )
            )
            colliders.add(PickShape.Capsule(top, bot, 0.068f))
        }
        return ScenePart(
            partId = "muscle_biceps",
            category = AnatomyCategory.MUSCLE,
            mesh = MeshBuilder.merge(meshes),
            r = MUSCLE_R * 0.98f, g = MUSCLE_G * 0.95f, b = MUSCLE_B * 0.98f,
            shininess = 24f, specularStrength = 0.22f, rimStrength = 0.52f,
            pickShapes = colliders,
            pivot = Vec3(-0.40f, 0.56f, 0.02f)
        )
    }

    private fun buildForearmMuscles(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val top = Vec3(side * 0.425f, 0.27f, 0.010f)
            val bot = Vec3(side * 0.495f, -0.15f, 0.028f)
            meshes.add(
                MeshBuilder.longBone(
                    top, bot,
                    shaftRadius = 0.048f,
                    startBulbRadius = 0.056f,
                    endBulbRadius = 0.028f,
                    bendOffset = Vec3(side * 0.012f, 0f, 0.006f),
                    radialSegs = 12, lengthSegs = 12
                )
            )
            colliders.add(PickShape.Capsule(top, bot, 0.054f))
        }
        return ScenePart(
            partId = "muscle_forearm",
            category = AnatomyCategory.MUSCLE,
            mesh = MeshBuilder.merge(meshes),
            r = MUSCLE_R * 0.95f, g = MUSCLE_G * 0.94f, b = MUSCLE_B * 0.95f,
            shininess = 24f, specularStrength = 0.20f, rimStrength = 0.50f,
            pickShapes = colliders,
            pivot = Vec3(-0.46f, 0.06f, 0.02f)
        )
    }

    private fun buildAbs(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        // 4 pairs of segmented abdominal blocks down the anterior wall
        val yLevels = listOf(0.47f, 0.34f, 0.21f, 0.06f)
        for ((idx, y) in yLevels.withIndex()) {
            val ry = if (idx == 3) 0.075f else 0.056f
            for (side in listOf(-1f, 1f)) {
                meshes.add(
                    MeshBuilder.ellipsoid(
                        Vec3(side * 0.068f, y, 0.165f - idx * 0.006f),
                        0.060f, ry, 0.036f, 10, 12
                    )
                )
            }
        }
        // Subtle lateral external obliques wrapping waist sides
        for (side in listOf(-1f, 1f)) {
            meshes.add(
                MeshBuilder.ellipsoid(
                    Vec3(side * 0.195f, 0.24f, 0.04f),
                    0.065f, 0.22f, 0.12f, 12, 14
                )
            )
        }
        return ScenePart(
            partId = "muscle_abs",
            category = AnatomyCategory.MUSCLE,
            mesh = MeshBuilder.merge(meshes),
            r = MUSCLE_R * 0.96f, g = MUSCLE_G * 1.02f, b = MUSCLE_B * 0.98f,
            shininess = 26f, specularStrength = 0.24f, rimStrength = 0.54f,
            pickShapes = listOf(PickShape.Capsule(Vec3(0f, 0.48f, 0.16f), Vec3(0f, 0.04f, 0.14f), 0.14f)),
            pivot = Vec3(0f, 0.26f, 0.14f)
        )
    }

    private fun buildBackMuscles(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        // Upper trapezius wedge
        meshes.add(
            MeshBuilder.ellipsoid(Vec3(0f, 0.90f, -0.145f), 0.175f, 0.135f, 0.060f, 12, 16)
        )
        // Left & right latissimus dorsi broad back sweeps
        for (side in listOf(-1f, 1f)) {
            meshes.add(
                MeshBuilder.ellipsoid(
                    Vec3(side * 0.165f, 0.56f, -0.195f),
                    0.148f, 0.285f, 0.058f, 14, 16
                ) { ux, uy, _ ->
                    // Wider near shoulders, narrowing down toward lower back
                    Vec3(side * uy * 0.045f, 0f, if (ux * side > 0f) 0.028f else 0f)
                }
            )
        }
        return ScenePart(
            partId = "muscle_back",
            category = AnatomyCategory.MUSCLE,
            mesh = MeshBuilder.merge(meshes),
            r = MUSCLE_R * 0.92f, g = MUSCLE_G * 0.90f, b = MUSCLE_B * 0.95f,
            shininess = 24f, specularStrength = 0.20f, rimStrength = 0.52f,
            pickShapes = listOf(
                PickShape.Capsule(Vec3(0f, 0.92f, -0.17f), Vec3(0f, 0.28f, -0.19f), 0.19f)
            ),
            pivot = Vec3(0f, 0.58f, -0.18f)
        )
    }

    private fun buildGlutes(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val c = Vec3(side * 0.125f, -0.11f, -0.138f)
            meshes.add(MeshBuilder.ellipsoid(c, 0.125f, 0.145f, 0.095f, 14, 16))
            colliders.add(PickShape.Sphere(c, 0.135f))
        }
        return ScenePart(
            partId = "muscle_glutes",
            category = AnatomyCategory.MUSCLE,
            mesh = MeshBuilder.merge(meshes),
            r = MUSCLE_R * 0.94f, g = MUSCLE_G * 0.90f, b = MUSCLE_B * 0.92f,
            shininess = 24f, specularStrength = 0.22f, rimStrength = 0.52f,
            pickShapes = colliders,
            pivot = Vec3(0f, -0.11f, -0.14f)
        )
    }

    private fun buildQuadriceps(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val top = Vec3(side * 0.185f, -0.22f, 0.015f)
            val bot = Vec3(side * 0.168f, -0.89f, 0.025f)
            meshes.add(
                MeshBuilder.longBone(
                    top, bot,
                    shaftRadius = 0.102f,
                    startBulbRadius = 0.112f,
                    endBulbRadius = 0.068f,
                    bendOffset = Vec3(side * 0.012f, 0f, 0.028f),
                    radialSegs = 16, lengthSegs = 14
                )
            )
            colliders.add(PickShape.Capsule(top, bot, 0.105f))
        }
        return ScenePart(
            partId = "muscle_quadriceps",
            category = AnatomyCategory.MUSCLE,
            mesh = MeshBuilder.merge(meshes),
            r = MUSCLE_R, g = MUSCLE_G * 0.96f, b = MUSCLE_B * 0.98f,
            shininess = 25f, specularStrength = 0.24f, rimStrength = 0.54f,
            pickShapes = colliders,
            pivot = Vec3(0.18f, -0.56f, 0.03f)
        )
    }

    private fun buildCalves(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val top = Vec3(side * 0.178f, -1.03f, -0.052f)
            val bot = Vec3(side * 0.162f, -1.52f, -0.038f)
            meshes.add(
                MeshBuilder.longBone(
                    top, bot,
                    shaftRadius = 0.068f,
                    startBulbRadius = 0.072f,
                    endBulbRadius = 0.032f,
                    bendOffset = Vec3(side * 0.008f, 0.06f, -0.032f),
                    radialSegs = 14, lengthSegs = 12
                )
            )
            colliders.add(PickShape.Capsule(top, bot, 0.072f))
        }
        return ScenePart(
            partId = "muscle_calf",
            category = AnatomyCategory.MUSCLE,
            mesh = MeshBuilder.merge(meshes),
            r = MUSCLE_R * 0.96f, g = MUSCLE_G * 0.94f, b = MUSCLE_B * 0.96f,
            shininess = 24f, specularStrength = 0.22f, rimStrength = 0.52f,
            pickShapes = colliders,
            pivot = Vec3(0.17f, -1.26f, -0.06f)
        )
    }

}
