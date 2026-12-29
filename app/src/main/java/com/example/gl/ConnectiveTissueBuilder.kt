package com.example.gl

import com.example.data.AnatomyCategory
import com.example.data.Vec3
import kotlin.math.PI
import kotlin.math.sin

/**
 * Procedural 3D builders for real human connective tissue structures:
 * hyaline costal cartilage, 23 intervertebral fibrocartilage discs,
 * tendinous diaphragm dome, knee menisci & cruciate ligaments,
 * patellar tendon, Achilles tendon, hip iliofemoral ligaments & pubic symphysis,
 * and shoulder/elbow articular ligaments.
 */
object ConnectiveTissueBuilder {

    // Translucent glistening hyaline pearl-blue & woven collagen silver-ivory tones
    private const val CART_R = 0.62f
    private const val CART_G = 0.84f
    private const val CART_B = 0.94f

    private const val TENDON_R = 0.84f
    private const val TENDON_G = 0.90f
    private const val TENDON_B = 0.95f

    fun buildAll(): List<ScenePart> = listOf(
        buildCostalCartilage(),
        buildIntervertebralDiscs(),
        buildDiaphragmDome(),
        buildKneeCartilageAndCruciates(),
        buildPatellarTendon(),
        buildAchillesTendon(),
        buildHipLigamentsAndSymphysis(),
        buildShoulderElbowLigaments()
    )

    private fun buildCostalCartilage(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        val total = 12
        for (i in 0..9) {
            val t = i.toFloat() / (total - 1)
            val yBack = MeshBuilder.lerp(0.91f, 0.36f, t)
            val yFront = yBack - (0.045f + t * 0.065f)
            val frontDepth = if (i < 7) 0.145f else 0.122f - (i - 7) * 0.022f

            for (side in listOf(-1f, 1f)) {
                val ribTip = if (i < 7) {
                    Vec3(side * 0.105f, yFront, frontDepth)
                } else {
                    Vec3(side * (0.125f + (i - 7) * 0.036f), yFront, frontDepth)
                }
                val sternumJoin = if (i < 7) {
                    Vec3(side * 0.034f, MeshBuilder.lerp(0.86f, 0.56f, i / 6f), 0.168f)
                } else {
                    // False ribs VIII–X sweep upward to join 7th costal arch
                    Vec3(side * (0.082f + (i - 7) * 0.025f), 0.54f - (i - 7) * 0.035f, 0.155f)
                }
                val mid = Vec3(
                    (ribTip.x + sternumJoin.x) * 0.5f,
                    (ribTip.y + sternumJoin.y) * 0.5f - 0.012f,
                    maxOf(ribTip.z, sternumJoin.z) + 0.014f
                )
                val pts = MeshBuilder.bezierCurve(ribTip, mid, sternumJoin, sternumJoin, steps = 10)
                meshes.add(MeshBuilder.sweptTube(pts, List(pts.size) { 0.0145f }, radialSegs = 8, scaleY = 1.25f, scaleZ = 0.72f))
            }
        }
        for (side in listOf(-1f, 1f)) {
            colliders.add(PickShape.Capsule(Vec3(side * 0.06f, 0.85f, 0.16f), Vec3(side * 0.10f, 0.50f, 0.15f), 0.052f))
        }
        return ScenePart(
            partId = "conn_costal_cartilage",
            category = AnatomyCategory.CONNECTIVE,
            mesh = MeshBuilder.merge(meshes),
            r = CART_R, g = CART_G, b = CART_B,
            alpha = 0.90f,
            shininess = 56f, specularStrength = 0.52f, rimStrength = 0.70f,
            pickShapes = colliders,
            pivot = Vec3(0f, 0.68f, 0.16f),
            isTranslucentByDefault = true
        )
    }

    private fun buildIntervertebralDiscs(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        // Cervical C2–C7 discs (5)
        for (i in 0 until 5) {
            val t = i / 4f
            val y = MeshBuilder.lerp(1.18f, 0.975f, t)
            val z = -0.055f + sin(t * PI).toFloat() * 0.022f
            meshes.add(MeshBuilder.ellipsoid(Vec3(0f, y, z), 0.043f, 0.0085f, 0.040f, 8, 12))
        }
        // Thoracic T1–T12 discs (12)
        for (i in 0 until 12) {
            val t = i / 11f
            val y = MeshBuilder.lerp(0.90f, 0.365f, t)
            val z = -0.072f - sin(t * PI).toFloat() * 0.074f
            meshes.add(MeshBuilder.ellipsoid(Vec3(0f, y, z), 0.049f, 0.010f, 0.047f, 8, 12))
        }
        // Lumbar L1–S1 thick shock-absorbing discs (5)
        for (i in 0 until 5) {
            val t = i / 4f
            val y = MeshBuilder.lerp(0.25f, 0.015f, t)
            val z = -0.080f + sin(t * PI).toFloat() * 0.042f
            meshes.add(MeshBuilder.ellipsoid(Vec3(0f, y, z), 0.064f, 0.014f, 0.058f, 8, 12))
        }
        return ScenePart(
            partId = "conn_intervertebral_discs",
            category = AnatomyCategory.CONNECTIVE,
            mesh = MeshBuilder.merge(meshes),
            r = CART_R * 0.96f, g = CART_G * 0.98f, b = CART_B,
            shininess = 52f, specularStrength = 0.46f, rimStrength = 0.65f,
            pickShapes = listOf(
                PickShape.Capsule(Vec3(0f, 1.18f, -0.05f), Vec3(0f, 0.02f, -0.07f), 0.072f)
            ),
            pivot = Vec3(0f, 0.40f, -0.08f)
        )
    }

    private fun buildDiaphragmDome(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        // Right & left muscular-tendinous dome arching over liver and stomach
        meshes.add(
            MeshBuilder.ellipsoid(Vec3(-0.095f, 0.485f, 0.015f), 0.145f, 0.056f, 0.105f, 12, 16) { _, uy, _ ->
                Vec3(0f, if (uy < 0f) -uy * 0.022f else 0f, 0f)
            }
        )
        meshes.add(
            MeshBuilder.ellipsoid(Vec3(0.095f, 0.472f, 0.015f), 0.140f, 0.052f, 0.105f, 12, 16) { _, uy, _ ->
                Vec3(0f, if (uy < 0f) -uy * 0.022f else 0f, 0f)
            }
        )
        // Central trefoil white tendinous sheet
        meshes.add(MeshBuilder.ellipsoid(Vec3(0f, 0.502f, 0.025f), 0.095f, 0.024f, 0.078f, 10, 14))
        return ScenePart(
            partId = "conn_fascia_diaphragm",
            category = AnatomyCategory.CONNECTIVE,
            mesh = MeshBuilder.merge(meshes),
            r = 0.72f, g = 0.88f, b = 0.94f,
            alpha = 0.56f,
            shininess = 46f, specularStrength = 0.40f, rimStrength = 0.72f,
            pickShapes = listOf(PickShape.Capsule(Vec3(-0.18f, 0.49f, 0.02f), Vec3(0.18f, 0.48f, 0.02f), 0.055f)),
            pivot = Vec3(0f, 0.49f, 0.02f),
            isTranslucentByDefault = true
        )
    }

    private fun buildKneeCartilageAndCruciates(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val kx = side * 0.163f
            val ky = -0.958f
            // Medial & lateral C-shaped menisci cushions
            for (m in listOf(-1f, 1f)) {
                val cPts = MeshBuilder.bezierCurve(
                    Vec3(kx + m * 0.016f, ky, -0.028f),
                    Vec3(kx + m * 0.054f, ky, -0.010f),
                    Vec3(kx + m * 0.054f, ky, 0.026f),
                    Vec3(kx + m * 0.016f, ky, 0.036f),
                    steps = 8
                )
                meshes.add(MeshBuilder.sweptTube(cPts, List(cPts.size) { 0.012f }, radialSegs = 8, scaleY = 0.65f))
            }
            // ACL & PCL criss-crossing ligaments inside joint cavity
            meshes.add(
                MeshBuilder.longBone(
                    Vec3(kx - 0.012f, ky - 0.028f, 0.022f),
                    Vec3(kx + 0.014f, ky + 0.044f, -0.018f),
                    0.009f, 0.012f, 0.012f, radialSegs = 6, lengthSegs = 4
                )
            )
            meshes.add(
                MeshBuilder.longBone(
                    Vec3(kx + 0.012f, ky - 0.028f, -0.020f),
                    Vec3(kx - 0.014f, ky + 0.044f, 0.018f),
                    0.009f, 0.012f, 0.012f, radialSegs = 6, lengthSegs = 4
                )
            )
            // Medial & lateral collateral bands
            for (m in listOf(-1f, 1f)) {
                meshes.add(
                    MeshBuilder.longBone(
                        Vec3(kx + m * 0.062f, ky + 0.055f, 0.0f),
                        Vec3(kx + m * 0.060f, ky - 0.055f, 0.0f),
                        0.008f, 0.012f, 0.012f, radialSegs = 6, lengthSegs = 4
                    )
                )
            }
            colliders.add(PickShape.Sphere(Vec3(kx, ky, 0.0f), 0.068f))
        }
        return ScenePart(
            partId = "conn_knee_cartilage",
            category = AnatomyCategory.CONNECTIVE,
            mesh = MeshBuilder.merge(meshes),
            r = CART_R, g = CART_G, b = CART_B,
            shininess = 58f, specularStrength = 0.54f, rimStrength = 0.72f,
            pickShapes = colliders,
            pivot = Vec3(0.165f, -0.96f, 0.0f)
        )
    }

    private fun buildPatellarTendon(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val kx = side * 0.163f
            // Upper quadriceps tendon insertion into patella
            meshes.add(
                MeshBuilder.longBone(
                    Vec3(kx, -0.84f, 0.062f),
                    Vec3(kx, -0.925f, 0.070f),
                    0.019f, 0.024f, 0.022f, radialSegs = 8, lengthSegs = 5
                )
            )
            // Strong patellar ligament ribbon down to tibial tuberosity
            meshes.add(
                MeshBuilder.longBone(
                    Vec3(kx, -0.965f, 0.070f),
                    Vec3(kx, -1.068f, 0.044f),
                    0.016f, 0.020f, 0.018f, radialSegs = 8, lengthSegs = 5
                )
            )
            colliders.add(PickShape.Capsule(Vec3(kx, -0.95f, 0.07f), Vec3(kx, -1.07f, 0.05f), 0.042f))
        }
        return ScenePart(
            partId = "conn_patellar_tendon",
            category = AnatomyCategory.CONNECTIVE,
            mesh = MeshBuilder.merge(meshes),
            r = TENDON_R, g = TENDON_G, b = TENDON_B,
            shininess = 54f, specularStrength = 0.50f, rimStrength = 0.68f,
            pickShapes = colliders,
            pivot = Vec3(0.165f, -1.01f, 0.06f)
        )
    }

    private fun buildAchillesTendon(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            val pts = MeshBuilder.bezierCurve(
                Vec3(side * 0.162f, -1.36f, -0.056f),
                Vec3(side * 0.162f, -1.48f, -0.054f),
                Vec3(side * 0.160f, -1.58f, -0.064f),
                Vec3(side * 0.160f, -1.662f, -0.082f),
                steps = 10
            )
            val radii = pts.indices.map { i ->
                val t = i.toFloat() / pts.lastIndex
                0.024f - t * 0.008f + (if (t > 0.8f) 0.008f else 0f)
            }
            meshes.add(MeshBuilder.sweptTube(pts, radii, radialSegs = 10))
            colliders.add(PickShape.Capsule(Vec3(side * 0.16f, -1.38f, -0.055f), Vec3(side * 0.16f, -1.66f, -0.08f), 0.044f))
        }
        return ScenePart(
            partId = "conn_achilles",
            category = AnatomyCategory.CONNECTIVE,
            mesh = MeshBuilder.merge(meshes),
            r = TENDON_R, g = TENDON_G, b = TENDON_B,
            shininess = 58f, specularStrength = 0.54f, rimStrength = 0.72f,
            pickShapes = colliders,
            pivot = Vec3(0.16f, -1.52f, -0.065f)
        )
    }

    private fun buildHipLigamentsAndSymphysis(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        // Pubic symphysis fibrocartilage pad linking left & right pubic bones
        meshes.add(MeshBuilder.ellipsoid(Vec3(0f, -0.195f, 0.132f), 0.015f, 0.032f, 0.026f, 8, 10))
        colliders.add(PickShape.Sphere(Vec3(0f, -0.195f, 0.132f), 0.045f))

        // Y-shaped iliofemoral ligaments wrapping both hip joints
        for (side in listOf(-1f, 1f)) {
            val branchA = MeshBuilder.longBone(
                Vec3(side * 0.21f, -0.05f, 0.072f),
                Vec3(side * 0.225f, -0.185f, 0.045f),
                0.015f, 0.018f, 0.018f, radialSegs = 8, lengthSegs = 5
            )
            val branchB = MeshBuilder.longBone(
                Vec3(side * 0.20f, -0.06f, 0.070f),
                Vec3(side * 0.155f, -0.19f, 0.048f),
                0.014f, 0.017f, 0.017f, radialSegs = 8, lengthSegs = 5
            )
            meshes.add(branchA)
            meshes.add(branchB)
            colliders.add(PickShape.Sphere(Vec3(side * 0.195f, -0.13f, 0.055f), 0.065f))
        }
        return ScenePart(
            partId = "conn_hip_ligaments",
            category = AnatomyCategory.CONNECTIVE,
            mesh = MeshBuilder.merge(meshes),
            r = TENDON_R * 0.94f, g = TENDON_G * 0.98f, b = TENDON_B,
            shininess = 52f, specularStrength = 0.48f, rimStrength = 0.68f,
            pickShapes = colliders,
            pivot = Vec3(0.12f, -0.15f, 0.08f)
        )
    }

    private fun buildShoulderElbowLigaments(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for (side in listOf(-1f, 1f)) {
            // Acromioclavicular & rotator cuff straps over humeral head
            val sA = MeshBuilder.bezierCurve(
                Vec3(side * 0.28f, 0.92f, 0.015f),
                Vec3(side * 0.35f, 0.94f, 0.038f),
                Vec3(side * 0.39f, 0.89f, 0.032f),
                Vec3(side * 0.395f, 0.82f, 0.018f),
                steps = 8
            )
            meshes.add(MeshBuilder.sweptTube(sA, List(sA.size) { 0.013f }, radialSegs = 8))

            val sB = MeshBuilder.bezierCurve(
                Vec3(side * 0.27f, 0.86f, -0.12f),
                Vec3(side * 0.34f, 0.91f, -0.08f),
                Vec3(side * 0.395f, 0.88f, -0.03f),
                Vec3(side * 0.40f, 0.81f, -0.01f),
                steps = 8
            )
            meshes.add(MeshBuilder.sweptTube(sB, List(sB.size) { 0.012f }, radialSegs = 8))

            // Elbow collateral stabilizing bands
            val eX = side * 0.42f
            meshes.add(
                MeshBuilder.longBone(
                    Vec3(eX - 0.035f, 0.32f, 0.012f),
                    Vec3(eX - 0.035f, 0.25f, 0.012f),
                    0.008f, 0.011f, 0.011f, radialSegs = 6, lengthSegs = 4
                )
            )
            meshes.add(
                MeshBuilder.longBone(
                    Vec3(eX + 0.035f, 0.32f, 0.012f),
                    Vec3(eX + 0.035f, 0.25f, 0.012f),
                    0.008f, 0.011f, 0.011f, radialSegs = 6, lengthSegs = 4
                )
            )
            colliders.add(PickShape.Sphere(Vec3(side * 0.36f, 0.88f, 0.01f), 0.068f))
            colliders.add(PickShape.Sphere(Vec3(eX, 0.29f, 0.01f), 0.055f))
        }
        return ScenePart(
            partId = "conn_rotator_tendons",
            category = AnatomyCategory.CONNECTIVE,
            mesh = MeshBuilder.merge(meshes),
            r = TENDON_R * 0.92f, g = TENDON_G * 0.96f, b = TENDON_B,
            shininess = 50f, specularStrength = 0.46f, rimStrength = 0.68f,
            pickShapes = colliders,
            pivot = Vec3(0.36f, 0.86f, 0.02f)
        )
    }
}
