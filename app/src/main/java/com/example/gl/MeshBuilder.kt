package com.example.gl

import com.example.data.Vec3
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Indexed triangle mesh stored in direct native buffers ready for OpenGL ES 2.0 draw calls.
 */
class GpuMesh(
    val vertexBuffer: FloatBuffer,
    val normalBuffer: FloatBuffer,
    val indexBuffer: ShortBuffer,
    val indexCount: Int
)

/**
 * Simple mutable mesh accumulator used during procedural anatomy generation.
 */
class RawMesh {
    val positions = ArrayList<Float>()
    val normals = ArrayList<Float>()
    val indices = ArrayList<Short>()

    fun addVertex(x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float): Short {
        val idx = (positions.size / 3).toShort()
        positions.add(x)
        positions.add(y)
        positions.add(z)
        val len = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-6f)
        normals.add(nx / len)
        normals.add(ny / len)
        normals.add(nz / len)
        return idx
    }

    fun addTriangle(a: Short, b: Short, c: Short) {
        indices.add(a)
        indices.add(b)
        indices.add(c)
    }

    fun toGpuMesh(): GpuMesh {
        val posArray = positions.toFloatArray()
        val normArray = normals.toFloatArray()
        val idxArray = indices.toShortArray()

        val vBuf = ByteBuffer.allocateDirect(posArray.size * 4)
            .order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
                put(posArray)
                position(0)
            }
        val nBuf = ByteBuffer.allocateDirect(normArray.size * 4)
            .order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
                put(normArray)
                position(0)
            }
        val iBuf = ByteBuffer.allocateDirect(idxArray.size * 2)
            .order(ByteOrder.nativeOrder()).asShortBuffer().apply {
                put(idxArray)
                position(0)
            }
        return GpuMesh(vBuf, nBuf, iBuf, idxArray.size)
    }
}

object MeshBuilder {

    fun ellipsoid(
        center: Vec3 = Vec3(),
        rx: Float,
        ry: Float,
        rz: Float,
        stacks: Int = 16,
        slices: Int = 20,
        deform: ((Float, Float, Float) -> Vec3)? = null
    ): RawMesh {
        val mesh = RawMesh()
        for (i in 0..stacks) {
            val phi = PI * i / stacks
            val sinPhi = sin(phi).toFloat()
            val cosPhi = cos(phi).toFloat()
            for (j in 0..slices) {
                val theta = 2.0 * PI * j / slices
                val sinTheta = sin(theta).toFloat()
                val cosTheta = cos(theta).toFloat()

                val ux = sinPhi * cosTheta
                val uy = cosPhi
                val uz = sinPhi * sinTheta

                var px = center.x + rx * ux
                var py = center.y + ry * uy
                var pz = center.z + rz * uz

                if (deform != null) {
                    val d = deform(ux, uy, uz)
                    px += d.x
                    py += d.y
                    pz += d.z
                }

                // Approximate ellipsoid normal
                val nx = ux / rx.coerceAtLeast(1e-4f)
                val ny = uy / ry.coerceAtLeast(1e-4f)
                val nz = uz / rz.coerceAtLeast(1e-4f)
                mesh.addVertex(px, py, pz, nx, ny, nz)
            }
        }

        val stride = slices + 1
        for (i in 0 until stacks) {
            for (j in 0 until slices) {
                val a = (i * stride + j).toShort()
                val b = ((i + 1) * stride + j).toShort()
                val c = ((i + 1) * stride + (j + 1)).toShort()
                val d = (i * stride + (j + 1)).toShort()
                mesh.addTriangle(a, b, d)
                mesh.addTriangle(b, c, d)
            }
        }
        return mesh
    }

    /**
     * Generates a smooth organic tube along a polyline using parallel-transport frames.
     * Great for curved ribs, clavicles, mandible, iliac rings, stomach, intestines, ER & Golgi.
     */
    fun sweptTube(
        points: List<Vec3>,
        radii: List<Float>,
        radialSegs: Int = 12,
        closedEnds: Boolean = true,
        scaleY: Float = 1.0f,
        scaleZ: Float = 1.0f
    ): RawMesh {
        val mesh = RawMesh()
        if (points.size < 2) return mesh

        val tangents = points.indices.map { i ->
            when (i) {
                0 -> normalize(sub(points[1], points[0]))
                points.lastIndex -> normalize(sub(points[i], points[i - 1]))
                else -> normalize(sub(points[i + 1], points[i - 1]))
            }
        }

        // Initial perpendicular frame
        val t0 = tangents[0]
        val arbitrary = if (kotlin.math.abs(t0.y) < 0.9f) Vec3(0f, 1f, 0f) else Vec3(1f, 0f, 0f)
        var normal = normalize(cross(t0, arbitrary))
        var binormal = normalize(cross(t0, normal))

        val rings = ArrayList<List<Short>>()

        for (i in points.indices) {
            val p = points[i]
            val t = tangents[i]
            // Parallel transport update to avoid sudden twisting
            val proj = dot(normal, t)
            val cand = Vec3(normal.x - t.x * proj, normal.y - t.y * proj, normal.z - t.z * proj)
            if (length(cand) > 1e-4f) {
                normal = normalize(cand)
                binormal = normalize(cross(t, normal))
            }
            val r = radii[i.coerceAtMost(radii.lastIndex)]
            val ring = ArrayList<Short>(radialSegs + 1)
            for (j in 0..radialSegs) {
                val theta = 2.0 * PI * j / radialSegs
                val c = cos(theta).toFloat()
                val s = sin(theta).toFloat()
                val ox = (normal.x * c * scaleY + binormal.x * s * scaleZ)
                val oy = (normal.y * c * scaleY + binormal.y * s * scaleZ)
                val oz = (normal.z * c * scaleY + binormal.z * s * scaleZ)
                ring.add(mesh.addVertex(p.x + ox * r, p.y + oy * r, p.z + oz * r, ox, oy, oz))
            }
            rings.add(ring)
        }

        for (i in 0 until rings.lastIndex) {
            val rA = rings[i]
            val rB = rings[i + 1]
            for (j in 0 until radialSegs) {
                mesh.addTriangle(rA[j], rB[j], rA[j + 1])
                mesh.addTriangle(rA[j + 1], rB[j], rB[j + 1])
            }
        }

        if (closedEnds) {
            val start = points.first()
            val tStart = neg(tangents.first())
            val startCenter = mesh.addVertex(start.x, start.y, start.z, tStart.x, tStart.y, tStart.z)
            val firstRing = rings.first()
            for (j in 0 until radialSegs) {
                mesh.addTriangle(startCenter, firstRing[j + 1], firstRing[j])
            }

            val end = points.last()
            val tEnd = tangents.last()
            val endCenter = mesh.addVertex(end.x, end.y, end.z, tEnd.x, tEnd.y, tEnd.z)
            val lastRing = rings.last()
            for (j in 0 until radialSegs) {
                mesh.addTriangle(endCenter, lastRing[j], lastRing[j + 1])
            }
        }

        return mesh
    }

    /**
     * Generates an organic human long bone with smoothly flared metaphyses and rounded epiphyses.
     */
    fun longBone(
        start: Vec3,
        end: Vec3,
        shaftRadius: Float,
        startBulbRadius: Float = shaftRadius * 1.65f,
        endBulbRadius: Float = shaftRadius * 1.55f,
        bendOffset: Vec3 = Vec3(),
        radialSegs: Int = 14,
        lengthSegs: Int = 14
    ): RawMesh {
        val points = ArrayList<Vec3>(lengthSegs + 1)
        val radii = ArrayList<Float>(lengthSegs + 1)
        for (i in 0..lengthSegs) {
            val t = i.toFloat() / lengthSegs
            val arc = sin(PI * t).toFloat()
            val px = lerp(start.x, end.x, t) + bendOffset.x * arc
            val py = lerp(start.y, end.y, t) + bendOffset.y * arc
            val pz = lerp(start.z, end.z, t) + bendOffset.z * arc
            points.add(Vec3(px, py, pz))

            // Organic bone profile: rounded bulbous ends, gently pinched diaphysis
            val r = when {
                t < 0.08f -> lerp(startBulbRadius * 0.2f, startBulbRadius, sin((t / 0.08f) * PI * 0.5).toFloat())
                t < 0.24f -> lerp(startBulbRadius, shaftRadius, (t - 0.08f) / 0.16f)
                t > 0.92f -> lerp(endBulbRadius, endBulbRadius * 0.2f, ((t - 0.92f) / 0.08f))
                t > 0.76f -> lerp(shaftRadius, endBulbRadius, (t - 0.76f) / 0.16f)
                else -> shaftRadius * (0.94f + 0.08f * cos((t - 0.5f) * PI * 2.0).toFloat())
            }
            radii.add(r)
        }
        return sweptTube(points, radii, radialSegs = radialSegs, closedEnds = true)
    }

    /**
     * Merges multiple RawMeshes into one GPU mesh for efficient single draw-call rendering per part.
     */
    fun merge(meshes: List<RawMesh>): GpuMesh {
        val combined = RawMesh()
        for (m in meshes) {
            val baseOffset = (combined.positions.size / 3).toShort()
            combined.positions.addAll(m.positions)
            combined.normals.addAll(m.normals)
            for (idx in m.indices) {
                combined.indices.add((idx + baseOffset).toShort())
            }
        }
        return combined.toGpuMesh()
    }

    /**
     * Evaluates a smooth cubic Bezier curve into N+1 points.
     */
    fun bezierCurve(p0: Vec3, p1: Vec3, p2: Vec3, p3: Vec3, steps: Int = 16): List<Vec3> {
        val out = ArrayList<Vec3>(steps + 1)
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val u = 1f - t
            val b0 = u * u * u
            val b1 = 3f * u * u * t
            val b2 = 3f * u * t * t
            val b3 = t * t * t
            out.add(
                Vec3(
                    b0 * p0.x + b1 * p1.x + b2 * p2.x + b3 * p3.x,
                    b0 * p0.y + b1 * p1.y + b2 * p2.y + b3 * p3.y,
                    b0 * p0.z + b1 * p1.z + b2 * p2.z + b3 * p3.z
                )
            )
        }
        return out
    }

    // Vector math helpers
    fun add(a: Vec3, b: Vec3) = Vec3(a.x + b.x, a.y + b.y, a.z + b.z)
    fun sub(a: Vec3, b: Vec3) = Vec3(a.x - b.x, a.y - b.y, a.z - b.z)
    fun neg(a: Vec3) = Vec3(-a.x, -a.y, -a.z)
    fun dot(a: Vec3, b: Vec3) = a.x * b.x + a.y * b.y + a.z * b.z
    fun cross(a: Vec3, b: Vec3) = Vec3(
        a.y * b.z - a.z * b.y,
        a.z * b.x - a.x * b.z,
        a.x * b.y - a.y * b.x
    )
    fun length(a: Vec3) = sqrt(a.x * a.x + a.y * a.y + a.z * a.z)
    fun normalize(a: Vec3): Vec3 {
        val l = length(a).coerceAtLeast(1e-6f)
        return Vec3(a.x / l, a.y / l, a.z / l)
    }
    fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
}
