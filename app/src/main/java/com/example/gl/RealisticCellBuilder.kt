package com.example.gl

import com.example.data.AnatomyCategory
import com.example.data.Vec3
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Upgraded realistic 3D eukaryotic human cell scene featuring:
 * - Translucent lipid-bilayer membrane with transmembrane ion channel pores
 * - Nuclear envelope with chromatin DNA strands & dense nucleolus inside
 * - Rough Endoplasmic Reticulum folds studded with granular bumps
 * - Golgi apparatus cisternae stacks with budding secretory vesicles
 * - Bean-shaped mitochondria with visible undulating inner cristae ridges
 * - Free ribosomes, enzymatic lysosomes, orthogonal centrosome centrioles
 * - Crisscrossing cytoskeleton microtubule filament network
 */
object RealisticCellBuilder {

    fun buildCellScene(): List<ScenePart> = listOf(
        buildNucleolus(),
        buildNucleus(),
        buildER(),
        buildSmoothER(),
        buildGolgi(),
        buildSecretoryVesicles(),
        buildMitochondria(),
        buildRibosomes(),
        buildLysosomes(),
        buildPeroxisomes(),
        buildCentrosome(),
        buildCytoskeleton(),
        buildMembraneChannels(),
        // Outer translucent lipid bilayer membrane drawn last
        buildMembrane()
    )

    private fun buildMembrane(): ScenePart {
        // Subtle organic ruffled sphere shell
        val outer = MeshBuilder.ellipsoid(
            Vec3(0f, 0f, 0f), 1.06f, 0.92f, 0.92f, 26, 30
        ) { ux, uy, uz ->
            val wave = (sin(ux * 9f) * cos(uy * 8f) + sin(uz * 10f)) * 0.012f
            Vec3(ux * wave, uy * wave, uz * wave)
        }
        return ScenePart(
            partId = "cell_membrane",
            category = AnatomyCategory.CELL,
            mesh = MeshBuilder.merge(listOf(outer)),
            r = 0.14f, g = 0.78f, b = 0.92f,
            alpha = 0.21f,
            shininess = 56f, specularStrength = 0.54f, rimStrength = 0.95f,
            pickShapes = listOf(PickShape.Sphere(Vec3(0f, 0f, 0f), 1.08f)),
            isTranslucentByDefault = true
        )
    }

    private fun buildMembraneChannels(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        val dirs = listOf(
            Vec3(0.76f, 0.36f, 0.44f),
            Vec3(-0.72f, 0.42f, 0.38f),
            Vec3(0.62f, -0.44f, 0.50f),
            Vec3(-0.64f, -0.36f, -0.52f),
            Vec3(0.24f, 0.80f, -0.28f),
            Vec3(0.84f, -0.05f, -0.34f),
            Vec3(-0.82f, 0.06f, -0.36f),
            Vec3(0.18f, -0.78f, 0.36f)
        )
        for (d in dirs) {
            val n = MeshBuilder.normalize(d)
            val inner = Vec3(n.x * 0.92f, n.y * 0.80f, n.z * 0.80f)
            val outer = Vec3(n.x * 1.11f, n.y * 0.97f, n.z * 0.97f)
            meshes.add(
                MeshBuilder.longBone(
                    inner, outer,
                    shaftRadius = 0.046f,
                    startBulbRadius = 0.062f,
                    endBulbRadius = 0.062f,
                    radialSegs = 10, lengthSegs = 5
                )
            )
            colliders.add(PickShape.Sphere(Vec3((inner.x + outer.x) * 0.5f, (inner.y + outer.y) * 0.5f, (inner.z + outer.z) * 0.5f), 0.11f))
        }
        return ScenePart(
            partId = "cell_channels",
            category = AnatomyCategory.CELL,
            mesh = MeshBuilder.merge(meshes),
            r = 0.24f, g = 0.86f, b = 0.98f,
            shininess = 62f, specularStrength = 0.58f, rimStrength = 0.80f,
            pickShapes = colliders,
            pivot = Vec3(0.76f, 0.36f, 0.44f)
        )
    }

    private fun buildNucleus(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        // Slightly translucent outer nuclear envelope with sculpted pore dimples
        val envelope = MeshBuilder.ellipsoid(
            Vec3(0f, 0.02f, 0f), 0.32f, 0.30f, 0.30f, 22, 24
        ) { ux, uy, uz ->
            val porePattern = sin(ux * 16f) * sin(uy * 16f) * cos(uz * 16f)
            val dimple = if (porePattern > 0.55f) -0.014f else 0f
            Vec3(ux * dimple, uy * dimple, uz * dimple)
        }
        meshes.add(envelope)

        // Inner coiled chromatin DNA helix ribbons visible slightly protruding/layered
        for (strand in 0..2) {
            val phase = strand * 2.1f
            val pts = (0..18).map { i ->
                val t = i / 18f
                val a = t * PI * 3.0 + phase
                val r = 0.18f + sin(t * PI).toFloat() * 0.06f
                Vec3(
                    cos(a).toFloat() * r,
                    0.02f + (t - 0.5f) * 0.32f,
                    sin(a).toFloat() * r
                )
            }
            meshes.add(MeshBuilder.sweptTube(pts, List(pts.size) { 0.018f }, radialSegs = 6))
        }
        // Dense nucleolus core
        meshes.add(MeshBuilder.ellipsoid(Vec3(0.02f, 0.03f, 0.02f), 0.115f, 0.11f, 0.11f, 12, 14))

        return ScenePart(
            partId = "cell_nucleus",
            category = AnatomyCategory.CELL,
            mesh = MeshBuilder.merge(meshes),
            r = 0.62f, g = 0.42f, b = 0.96f,
            alpha = 0.72f,
            shininess = 50f, specularStrength = 0.46f, rimStrength = 0.78f,
            pickShapes = listOf(PickShape.Sphere(Vec3(0f, 0.02f, 0f), 0.34f)),
            pivot = Vec3(0f, 0.02f, 0f),
            isTranslucentByDefault = true
        )
    }

    private fun buildNucleolus(): ScenePart {
        val core = MeshBuilder.ellipsoid(Vec3(0.02f, 0.03f, 0.02f), 0.13f, 0.12f, 0.12f, 14, 16)
        return ScenePart(
            partId = "cell_nucleolus",
            category = AnatomyCategory.CELL,
            mesh = MeshBuilder.merge(listOf(core)),
            r = 0.88f, g = 0.46f, b = 0.98f,
            shininess = 64f, specularStrength = 0.56f, rimStrength = 0.86f,
            pickShapes = listOf(PickShape.Sphere(Vec3(0.02f, 0.03f, 0.02f), 0.15f)),
            pivot = Vec3(0.02f, 0.03f, 0.02f)
        )
    }

    private fun buildER(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        for (i in 0..4) {
            val angleOffset = i * 0.38f
            val r = 0.40f + i * 0.065f
            val pts = (0..16).map { step ->
                val a = PI * (0.62 + step * 0.062) + angleOffset * 0.22
                Vec3(
                    cos(a).toFloat() * r,
                    sin(a * 1.5).toFloat() * 0.15f + (i - 2.0f) * 0.075f,
                    sin(a).toFloat() * r * 0.86f
                )
            }
            meshes.add(MeshBuilder.sweptTube(pts, List(pts.size) { 0.036f }, radialSegs = 10, scaleY = 1.55f, scaleZ = 0.50f))

            // Studded rough ER ribosome granules along outer curve
            pts.forEachIndexed { idx, p ->
                if (idx % 3 == 1 && i < 3) {
                    meshes.add(MeshBuilder.ellipsoid(Vec3(p.x * 1.05f, p.y + 0.02f, p.z * 1.05f), 0.015f, 0.015f, 0.015f, 6, 8))
                }
            }
        }
        return ScenePart(
            partId = "cell_er",
            category = AnatomyCategory.CELL,
            mesh = MeshBuilder.merge(meshes),
            r = 0.20f, g = 0.62f, b = 0.98f,
            shininess = 38f, specularStrength = 0.38f, rimStrength = 0.66f,
            pickShapes = listOf(
                PickShape.Sphere(Vec3(-0.42f, 0.04f, 0.18f), 0.24f),
                PickShape.Sphere(Vec3(-0.36f, -0.05f, -0.18f), 0.22f)
            ),
            pivot = Vec3(-0.40f, 0.02f, 0.08f)
        )
    }

    private fun buildGolgi(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        for (layer in 0..5) {
            val yOff = -0.36f + layer * 0.048f
            val pts = MeshBuilder.bezierCurve(
                Vec3(0.08f, yOff, 0.20f),
                Vec3(0.24f, yOff + 0.045f, 0.40f),
                Vec3(0.42f, yOff + 0.020f, 0.32f),
                Vec3(0.48f, yOff - 0.025f, 0.14f),
                steps = 12
            )
            meshes.add(MeshBuilder.sweptTube(pts, List(pts.size) { 0.025f + layer * 0.002f }, radialSegs = 8, scaleY = 0.68f))
            // Budding secretory vesicles pinching off both cisternae rims
            meshes.add(MeshBuilder.ellipsoid(Vec3(pts.first().x - 0.02f, yOff, pts.first().z + 0.02f), 0.022f, 0.022f, 0.022f, 8, 10))
            meshes.add(MeshBuilder.ellipsoid(Vec3(pts.last().x + 0.03f, yOff - 0.01f, pts.last().z + 0.02f), 0.026f, 0.026f, 0.026f, 8, 10))
        }
        return ScenePart(
            partId = "cell_golgi",
            category = AnatomyCategory.CELL,
            mesh = MeshBuilder.merge(meshes),
            r = 0.18f, g = 0.86f, b = 0.78f,
            shininess = 44f, specularStrength = 0.42f, rimStrength = 0.68f,
            pickShapes = listOf(PickShape.Sphere(Vec3(0.28f, -0.25f, 0.28f), 0.25f)),
            pivot = Vec3(0.28f, -0.25f, 0.28f)
        )
    }

    private fun buildMitochondria(): ScenePart {
        val positions = listOf(
            Vec3(0.56f, 0.18f, 0.26f) to Vec3(0.40f, 0.38f, 0.14f),
            Vec3(0.58f, 0.12f, -0.32f) to Vec3(0.40f, -0.02f, -0.48f),
            Vec3(-0.30f, 0.46f, -0.28f) to Vec3(-0.08f, 0.54f, -0.14f),
            Vec3(-0.50f, -0.34f, -0.22f) to Vec3(-0.28f, -0.44f, -0.40f),
            Vec3(0.06f, -0.52f, 0.34f) to Vec3(-0.14f, -0.44f, 0.46f)
        )
        val meshes = ArrayList<RawMesh>()
        val colliders = ArrayList<PickShape>()
        for ((a, b) in positions) {
            // Outer bean capsule
            meshes.add(
                MeshBuilder.longBone(
                    a, b,
                    shaftRadius = 0.095f,
                    startBulbRadius = 0.084f,
                    endBulbRadius = 0.084f,
                    radialSegs = 14, lengthSegs = 12
                )
            )
            // Sculpted zigzag cristae ridge folds wrapping visibly along the crest
            val dir = MeshBuilder.normalize(MeshBuilder.sub(b, a))
            val side = MeshBuilder.normalize(MeshBuilder.cross(dir, if (kotlin.math.abs(dir.y) < 0.8f) Vec3(0f, 1f, 0f) else Vec3(1f, 0f, 0f)))
            val cristaePts = (0..10).map { i ->
                val t = 0.14f + i * 0.072f
                val base = Vec3(MeshBuilder.lerp(a.x, b.x, t), MeshBuilder.lerp(a.y, b.y, t), MeshBuilder.lerp(a.z, b.z, t))
                val zig = if (i % 2 == 0) 0.056f else -0.056f
                Vec3(base.x + side.x * zig, base.y + side.y * zig + 0.082f, base.z + side.z * zig)
            }
            meshes.add(MeshBuilder.sweptTube(cristaePts, List(cristaePts.size) { 0.015f }, radialSegs = 6))
            colliders.add(PickShape.Capsule(a, b, 0.13f))
        }
        return ScenePart(
            partId = "cell_mitochondria",
            category = AnatomyCategory.CELL,
            mesh = MeshBuilder.merge(meshes),
            r = 0.96f, g = 0.40f, b = 0.46f,
            shininess = 48f, specularStrength = 0.45f, rimStrength = 0.74f,
            pickShapes = colliders,
            pivot = Vec3(0.48f, 0.26f, 0.20f)
        )
    }

    private fun buildRibosomes(): ScenePart {
        val pts = listOf(
            Vec3(-0.56f, 0.26f, 0.22f), Vec3(-0.42f, 0.34f, 0.36f), Vec3(-0.28f, 0.22f, 0.44f),
            Vec3(-0.52f, 0.10f, 0.36f), Vec3(-0.62f, -0.02f, 0.24f), Vec3(-0.32f, 0.36f, 0.14f),
            Vec3(0.18f, 0.48f, 0.34f), Vec3(0.06f, 0.56f, 0.18f), Vec3(-0.14f, 0.46f, 0.38f),
            Vec3(0.32f, 0.38f, -0.34f), Vec3(-0.58f, 0.20f, -0.18f), Vec3(0.04f, -0.52f, 0.24f),
            Vec3(0.44f, 0.02f, 0.46f), Vec3(-0.20f, 0.08f, -0.52f), Vec3(0.24f, -0.14f, -0.52f)
        )
        val meshes = ArrayList<RawMesh>()
        for (p in pts) {
            // Realistic two-subunit ribosome pair (large + small)
            meshes.add(MeshBuilder.ellipsoid(p, 0.032f, 0.028f, 0.030f, 8, 10))
            meshes.add(MeshBuilder.ellipsoid(Vec3(p.x, p.y + 0.028f, p.z + 0.008f), 0.022f, 0.018f, 0.022f, 6, 8))
        }
        return ScenePart(
            partId = "cell_ribosomes",
            category = AnatomyCategory.CELL,
            mesh = MeshBuilder.merge(meshes),
            r = 0.99f, g = 0.86f, b = 0.28f,
            shininess = 52f, specularStrength = 0.48f, rimStrength = 0.68f,
            pickShapes = pts.map { PickShape.Sphere(it, 0.08f) },
            pivot = Vec3(-0.42f, 0.26f, 0.30f)
        )
    }

    private fun buildLysosomes(): ScenePart {
        val centers = listOf(
            Vec3(-0.26f, -0.38f, 0.38f),
            Vec3(0.14f, -0.46f, -0.30f),
            Vec3(0.32f, -0.08f, -0.44f),
            Vec3(-0.10f, -0.54f, 0.06f),
            Vec3(-0.56f, -0.18f, 0.28f)
        )
        val meshes = centers.map { MeshBuilder.ellipsoid(it, 0.068f, 0.068f, 0.068f, 12, 14) }
        return ScenePart(
            partId = "cell_lysosomes",
            category = AnatomyCategory.CELL,
            mesh = MeshBuilder.merge(meshes),
            r = 0.22f, g = 0.84f, b = 0.60f,
            shininess = 54f, specularStrength = 0.48f, rimStrength = 0.72f,
            pickShapes = centers.map { PickShape.Sphere(it, 0.11f) },
            pivot = Vec3(-0.26f, -0.38f, 0.38f)
        )
    }

    private fun buildCentrosome(): ScenePart {
        val base = Vec3(0.24f, 0.28f, 0.16f)
        // Two perpendicular microtubule triplet barrels
        val barrelA = MeshBuilder.longBone(
            Vec3(base.x - 0.055f, base.y, base.z),
            Vec3(base.x + 0.055f, base.y, base.z),
            0.036f, 0.038f, 0.038f, radialSegs = 9, lengthSegs = 4
        )
        val barrelB = MeshBuilder.longBone(
            Vec3(base.x + 0.01f, base.y - 0.068f, base.z + 0.05f),
            Vec3(base.x + 0.01f, base.y + 0.068f, base.z + 0.05f),
            0.036f, 0.038f, 0.038f, radialSegs = 9, lengthSegs = 4
        )
        return ScenePart(
            partId = "cell_centrosome",
            category = AnatomyCategory.CELL,
            mesh = MeshBuilder.merge(listOf(barrelA, barrelB)),
            r = 0.96f, g = 0.62f, b = 0.12f,
            shininess = 58f, specularStrength = 0.52f, rimStrength = 0.78f,
            pickShapes = listOf(PickShape.Sphere(base, 0.13f)),
            pivot = base
        )
    }

    private fun buildCytoskeleton(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val filaments = listOf(
            MeshBuilder.bezierCurve(Vec3(-0.78f, 0.42f, -0.10f), Vec3(-0.28f, 0.58f, 0.32f), Vec3(0.28f, 0.34f, 0.44f), Vec3(0.76f, 0.18f, 0.12f), 10),
            MeshBuilder.bezierCurve(Vec3(0.68f, -0.44f, 0.24f), Vec3(0.18f, -0.52f, -0.18f), Vec3(-0.34f, -0.34f, -0.38f), Vec3(-0.74f, -0.16f, 0.08f), 10),
            MeshBuilder.bezierCurve(Vec3(0.24f, 0.28f, 0.16f), Vec3(0.46f, 0.52f, -0.22f), Vec3(0.68f, 0.32f, -0.34f), Vec3(0.80f, 0.02f, -0.18f), 10),
            MeshBuilder.bezierCurve(Vec3(0.24f, 0.28f, 0.16f), Vec3(-0.18f, 0.62f, 0.08f), Vec3(-0.56f, 0.52f, -0.18f), Vec3(-0.78f, 0.24f, -0.28f), 10),
            MeshBuilder.bezierCurve(Vec3(-0.12f, -0.76f, 0.05f), Vec3(0.12f, -0.24f, 0.66f), Vec3(-0.14f, 0.28f, 0.62f), Vec3(0.08f, 0.72f, 0.14f), 10)
        )
        for (pts in filaments) {
            meshes.add(MeshBuilder.sweptTube(pts, List(pts.size) { 0.011f }, radialSegs = 6))
        }
        return ScenePart(
            partId = "cell_cytoskeleton",
            category = AnatomyCategory.CELL,
            mesh = MeshBuilder.merge(meshes),
            r = 0.42f, g = 0.91f, b = 0.98f,
            alpha = 0.78f,
            shininess = 46f, specularStrength = 0.42f, rimStrength = 0.80f,
            pickShapes = listOf(PickShape.Capsule(Vec3(-0.6f, 0.4f, 0.1f), Vec3(0.6f, -0.3f, 0.2f), 0.06f)),
            pivot = Vec3(0f, 0.08f, 0f),
            isTranslucentByDefault = true
        )
    }

    private fun buildSmoothER(): ScenePart {
        val meshes = ArrayList<RawMesh>()
        val branches = listOf(
            MeshBuilder.bezierCurve(Vec3(-0.36f, -0.18f, -0.10f), Vec3(-0.48f, -0.26f, -0.24f), Vec3(-0.32f, -0.36f, -0.32f), Vec3(-0.18f, -0.28f, -0.28f), 10),
            MeshBuilder.bezierCurve(Vec3(-0.42f, -0.24f, -0.18f), Vec3(-0.56f, -0.16f, -0.26f), Vec3(-0.54f, -0.02f, -0.34f), Vec3(-0.40f, 0.06f, -0.32f), 10),
            MeshBuilder.bezierCurve(Vec3(-0.28f, -0.32f, -0.22f), Vec3(-0.22f, -0.44f, -0.14f), Vec3(-0.36f, -0.48f, -0.06f), Vec3(-0.46f, -0.36f, -0.08f), 10)
        )
        for (pts in branches) {
            meshes.add(MeshBuilder.sweptTube(pts, List(pts.size) { 0.028f }, radialSegs = 8))
        }
        return ScenePart(
            partId = "cell_smooth_er",
            category = AnatomyCategory.CELL,
            mesh = MeshBuilder.merge(meshes),
            r = 0.38f, g = 0.64f, b = 0.98f,
            shininess = 46f, specularStrength = 0.44f, rimStrength = 0.72f,
            pickShapes = listOf(
                PickShape.Sphere(Vec3(-0.38f, -0.28f, -0.22f), 0.22f)
            ),
            pivot = Vec3(-0.38f, -0.28f, -0.22f)
        )
    }

    private fun buildPeroxisomes(): ScenePart {
        val centers = listOf(
            Vec3(0.42f, -0.12f, 0.36f),
            Vec3(0.54f, -0.24f, -0.14f),
            Vec3(0.28f, 0.46f, -0.38f),
            Vec3(-0.16f, 0.56f, 0.28f)
        )
        val meshes = centers.map { MeshBuilder.ellipsoid(it, 0.056f, 0.056f, 0.056f, 10, 12) }
        return ScenePart(
            partId = "cell_peroxisomes",
            category = AnatomyCategory.CELL,
            mesh = MeshBuilder.merge(meshes),
            r = 0.98f, g = 0.58f, b = 0.22f,
            shininess = 58f, specularStrength = 0.50f, rimStrength = 0.76f,
            pickShapes = centers.map { PickShape.Sphere(it, 0.095f) },
            pivot = Vec3(0.42f, -0.12f, 0.36f)
        )
    }

    private fun buildSecretoryVesicles(): ScenePart {
        val centers = listOf(
            Vec3(0.48f, -0.28f, 0.36f),
            Vec3(0.56f, -0.18f, 0.44f),
            Vec3(0.62f, -0.32f, 0.28f),
            Vec3(0.38f, -0.38f, 0.48f),
            Vec3(0.52f, -0.08f, 0.52f)
        )
        val meshes = centers.map { MeshBuilder.ellipsoid(it, 0.036f, 0.036f, 0.036f, 10, 12) }
        return ScenePart(
            partId = "cell_vesicles",
            category = AnatomyCategory.CELL,
            mesh = MeshBuilder.merge(meshes),
            r = 0.24f, g = 0.92f, b = 0.84f,
            shininess = 62f, specularStrength = 0.56f, rimStrength = 0.82f,
            pickShapes = centers.map { PickShape.Sphere(it, 0.075f) },
            pivot = Vec3(0.48f, -0.28f, 0.36f)
        )
    }
}
