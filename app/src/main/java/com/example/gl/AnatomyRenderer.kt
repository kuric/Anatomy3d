package com.example.gl

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.SystemClock
import com.example.data.AnatomyCategory
import com.example.data.AnatomyRepository
import com.example.data.CameraTarget
import com.example.data.LayerMode
import com.example.data.Vec3
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class HighlightOverride(
    val partId: String,
    val r: Float,
    val g: Float,
    val b: Float,
    val strength: Float
)

class AnatomyRenderer : GLSurfaceView.Renderer {

    private var bgProgram = 0
    private var meshProgram = 0

    private var bgPosLoc = 0
    private var bgIsCellLoc = 0
    private var bgIsLightThemeLoc = 0

    private var posLoc = 0
    private var normLoc = 0
    private var mvpLoc = 0
    private var modelLoc = 0
    private var baseColorLoc = 0
    private var camPosLoc = 0
    private var highlightColorLoc = 0
    private var highlightStrengthLoc = 0
    private var shininessLoc = 0
    private var specularStrengthLoc = 0
    private var rimStrengthLoc = 0
    private var alphaOverrideLoc = 0
    private var dimFactorLoc = 0
    private var materialTypeLoc = 0

    private lateinit var bgQuadBuffer: FloatBuffer

    @Volatile private var bodyParts: List<ScenePart> = emptyList()
    @Volatile private var cellParts: List<ScenePart> = emptyList()

    @Volatile private var viewportWidth = 1
    @Volatile private var viewportHeight = 1

    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val inverseVpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    // Current smooth camera state
    @Volatile var targetX = 0f
    @Volatile var targetY = 0.05f
    @Volatile var targetZ = 0f
    @Volatile var yaw = 18f
    @Volatile var pitch = 6f
    @Volatile var distance = 4.65f

    // Desired camera state for smooth exponential zoom/focus animations
    @Volatile private var goalTargetX = 0f
    @Volatile private var goalTargetY = 0.05f
    @Volatile private var goalTargetZ = 0f
    @Volatile private var goalYaw = 18f
    @Volatile private var goalPitch = 6f
    @Volatile private var goalDistance = 4.65f
    @Volatile private var animatingCamera = false

    // Camera coordinates computed per frame (shared safely under lock for ray-casting)
    private val matrixLock = Any()
    private var camPosX = 0f
    private var camPosY = 0f
    private var camPosZ = 4.65f

    // Scene display state pushed from Compose
    @Volatile var layerMode: LayerMode = LayerMode.ALL
    @Volatile var showSkeleton: Boolean = true
    @Volatile var showConnective: Boolean = true
    @Volatile var showMuscles: Boolean = false
    @Volatile var showOrgans: Boolean = true
    @Volatile var boneXrayAlpha: Float = 0.94f
    @Volatile var connectiveAlpha: Float = 0.85f
    @Volatile var muscleAlpha: Float = 0.50f
    @Volatile var organsAlpha: Float = 1.0f
    @Volatile var isolatedOrganIds: Set<String> = emptySet()
    @Volatile var selectedPartId: String? = null
    @Volatile var hoveredPartId: String? = null
    @Volatile var highlightedPartIds: Set<String> = emptySet()
    @Volatile var isIsolated: Boolean = false
    @Volatile var autoRotate: Boolean = false
    @Volatile var customHighlights: Map<String, HighlightOverride> = emptyMap()
    @Volatile var isLightTheme: Boolean = false

    private var lastFrameMs = 0L
    private var startMs = 0L
    private var userInteracting = false

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.039f, 0.063f, 0.094f, 1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthFunc(GLES20.GL_LEQUAL)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glDisable(GLES20.GL_CULL_FACE)

        bgProgram = AnatomyShaders.linkProgram(AnatomyShaders.BG_VERTEX_SHADER, AnatomyShaders.BG_FRAGMENT_SHADER)
        bgPosLoc = GLES20.glGetAttribLocation(bgProgram, "aPosition")
        bgIsCellLoc = GLES20.glGetUniformLocation(bgProgram, "uIsCellMode")
        bgIsLightThemeLoc = GLES20.glGetUniformLocation(bgProgram, "uIsLightTheme")

        meshProgram = AnatomyShaders.linkProgram(AnatomyShaders.MESH_VERTEX_SHADER, AnatomyShaders.MESH_FRAGMENT_SHADER)
        posLoc = GLES20.glGetAttribLocation(meshProgram, "aPosition")
        normLoc = GLES20.glGetAttribLocation(meshProgram, "aNormal")
        mvpLoc = GLES20.glGetUniformLocation(meshProgram, "uMvpMatrix")
        modelLoc = GLES20.glGetUniformLocation(meshProgram, "uModelMatrix")
        baseColorLoc = GLES20.glGetUniformLocation(meshProgram, "uBaseColor")
        camPosLoc = GLES20.glGetUniformLocation(meshProgram, "uCameraPos")
        highlightColorLoc = GLES20.glGetUniformLocation(meshProgram, "uHighlightColor")
        highlightStrengthLoc = GLES20.glGetUniformLocation(meshProgram, "uHighlightStrength")
        shininessLoc = GLES20.glGetUniformLocation(meshProgram, "uShininess")
        specularStrengthLoc = GLES20.glGetUniformLocation(meshProgram, "uSpecularStrength")
        rimStrengthLoc = GLES20.glGetUniformLocation(meshProgram, "uRimStrength")
        alphaOverrideLoc = GLES20.glGetUniformLocation(meshProgram, "uAlphaOverride")
        dimFactorLoc = GLES20.glGetUniformLocation(meshProgram, "uDimFactor")
        materialTypeLoc = GLES20.glGetUniformLocation(meshProgram, "uMaterialType")

        val quad = floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f)
        bgQuadBuffer = ByteBuffer.allocateDirect(quad.size * 4)
            .order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
                put(quad)
                position(0)
            }

        bodyParts = AnatomySceneBuilder.buildBodyScene()
        cellParts = AnatomySceneBuilder.buildCellScene()
        startMs = SystemClock.uptimeMillis()
        lastFrameMs = startMs
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewportWidth = max(1, width)
        viewportHeight = max(1, height)
        GLES20.glViewport(0, 0, viewportWidth, viewportHeight)
        val aspect = viewportWidth.toFloat() / viewportHeight.toFloat()
        Matrix.perspectiveM(projectionMatrix, 0, 42f, aspect, 0.1f, 30f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = SystemClock.uptimeMillis()
        val dt = ((now - lastFrameMs).coerceIn(1L, 64L)) / 1000f
        lastFrameMs = now
        val elapsedSec = (now - startMs) / 1000f

        updateCamera(dt)

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        drawBackdrop()

        GLES20.glUseProgram(meshProgram)
        GLES20.glEnableVertexAttribArray(posLoc)
        GLES20.glEnableVertexAttribArray(normLoc)
        GLES20.glUniform3f(camPosLoc, camPosX, camPosY, camPosZ)

        val partsToDraw = activeParts()
        val pulse = (sin(elapsedSec * 4.2f) * 0.5f + 0.5f)

        // Separate opaque & layered translucent passes (organs -> bones -> connective -> outer muscles)
        val opaquePass = ArrayList<ScenePart>()
        val translucentOrgans = ArrayList<ScenePart>()
        val translucentBones = ArrayList<ScenePart>()
        val translucentConnective = ArrayList<ScenePart>()
        val translucentMuscles = ArrayList<ScenePart>()
        val translucentCell = ArrayList<ScenePart>()

        for (part in partsToDraw) {
            if (!isPartVisible(part)) continue
            val effectiveAlpha = effectiveAlphaFor(part)
            if (effectiveAlpha < 0.99f || part.isTranslucentByDefault) {
                when (part.category) {
                    AnatomyCategory.ORGAN -> translucentOrgans.add(part)
                    AnatomyCategory.BONE -> translucentBones.add(part)
                    AnatomyCategory.CONNECTIVE -> translucentConnective.add(part)
                    AnatomyCategory.MUSCLE -> translucentMuscles.add(part)
                    AnatomyCategory.CELL -> translucentCell.add(part)
                }
            } else {
                opaquePass.add(part)
            }
        }

        GLES20.glDepthMask(true)
        for (part in opaquePass) {
            drawPart(part, elapsedSec, pulse)
        }

        // Translucent overlay passes inside-out (depth test on, depth write off)
        GLES20.glDepthMask(false)
        for (part in translucentOrgans) drawPart(part, elapsedSec, pulse)
        for (part in translucentBones) drawPart(part, elapsedSec, pulse)
        for (part in translucentConnective) drawPart(part, elapsedSec, pulse)
        for (part in translucentMuscles) drawPart(part, elapsedSec, pulse)
        for (part in translucentCell) drawPart(part, elapsedSec, pulse)
        GLES20.glDepthMask(true)

        GLES20.glDisableVertexAttribArray(posLoc)
        GLES20.glDisableVertexAttribArray(normLoc)
    }

    private fun drawBackdrop() {
        GLES20.glDepthMask(false)
        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glUseProgram(bgProgram)
        GLES20.glUniform1f(bgIsCellLoc, if (layerMode == LayerMode.CELL) 1f else 0f)
        GLES20.glUniform1f(bgIsLightThemeLoc, if (isLightTheme) 1f else 0f)
        GLES20.glEnableVertexAttribArray(bgPosLoc)
        GLES20.glVertexAttribPointer(bgPosLoc, 2, GLES20.GL_FLOAT, false, 0, bgQuadBuffer)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        GLES20.glDisableVertexAttribArray(bgPosLoc)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthMask(true)
    }

    private fun drawPart(part: ScenePart, elapsedSec: Float, pulse: Float) {
        Matrix.setIdentityM(modelMatrix, 0)

        // Subtle living physiological animations!
        when (part.partId) {
            "heart" -> {
                // Realistic lub-dub double heartbeat curve
                val beatCycle = (elapsedSec * 1.18f) % 1f
                val lub = kotlin.math.exp(-((beatCycle - 0.14f) * (beatCycle - 0.14f)) / 0.0022f).toFloat()
                val dub = kotlin.math.exp(-((beatCycle - 0.30f) * (beatCycle - 0.30f)) / 0.0018f).toFloat()
                val scale = 1f + 0.065f * lub + 0.04f * dub
                Matrix.translateM(modelMatrix, 0, part.pivot.x, part.pivot.y, part.pivot.z)
                Matrix.scaleM(modelMatrix, 0, scale, scale, scale)
                Matrix.translateM(modelMatrix, 0, -part.pivot.x, -part.pivot.y, -part.pivot.z)
            }
            "lungs" -> {
                val breath = (sin(elapsedSec * 1.35f) * 0.5f + 0.5f)
                val sx = 1f + 0.032f * breath
                val sy = 1f + 0.022f * breath
                val sz = 1f + 0.035f * breath
                Matrix.translateM(modelMatrix, 0, part.pivot.x, part.pivot.y, part.pivot.z)
                Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
                Matrix.translateM(modelMatrix, 0, -part.pivot.x, -part.pivot.y, -part.pivot.z)
            }
            "cell_mitochondria", "cell_ribosomes", "cell_lysosomes" -> {
                val floatY = sin(elapsedSec * 1.2f + part.pivot.x * 4f) * 0.016f
                Matrix.translateM(modelMatrix, 0, 0f, floatY, 0f)
            }
            "cell_nucleus" -> {
                val breathe = 1f + sin(elapsedSec * 1.1f) * 0.014f
                Matrix.translateM(modelMatrix, 0, part.pivot.x, part.pivot.y, part.pivot.z)
                Matrix.scaleM(modelMatrix, 0, breathe, breathe, breathe)
                Matrix.translateM(modelMatrix, 0, -part.pivot.x, -part.pivot.y, -part.pivot.z)
            }
        }

        synchronized(matrixLock) {
            Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        }

        val custom = customHighlights[part.partId]
        val isSelected = selectedPartId == part.partId
        val isHovered = hoveredPartId == part.partId
        val isInGroup = highlightedPartIds.contains(part.partId)

        val hR: Float
        val hG: Float
        val hB: Float
        val hStrength: Float

        when {
            custom != null -> {
                hR = custom.r; hG = custom.g; hB = custom.b
                hStrength = custom.strength * (0.85f + 0.15f * pulse)
            }
            isSelected -> {
                // Electric sky-cyan selection pulse
                hR = 0.22f; hG = 0.74f; hB = 0.98f
                hStrength = 0.56f + 0.16f * pulse
            }
            isHovered -> {
                // Crisp lighter cyan hover glow
                hR = 0.45f; hG = 0.88f; hB = 1.0f
                hStrength = 0.42f
            }
            isInGroup -> {
                // Teal multi-highlight for system interaction pairs
                hR = 0.18f; hG = 0.85f; hB = 0.75f
                hStrength = 0.34f + 0.10f * pulse
            }
            else -> {
                hR = 0.22f; hG = 0.74f; hB = 0.98f
                hStrength = 0f
            }
        }

        val dimFactor = when {
            isIsolated && selectedPartId != null && !isSelected && !isInGroup -> 0.42f
            else -> 1.0f
        }

        val alphaOverride = effectiveAlphaFor(part)

        GLES20.glUniformMatrix4fv(mvpLoc, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(modelLoc, 1, false, modelMatrix, 0)
        GLES20.glUniform4f(baseColorLoc, part.r, part.g, part.b, part.alpha)
        GLES20.glUniform3f(highlightColorLoc, hR, hG, hB)
        GLES20.glUniform1f(highlightStrengthLoc, hStrength)
        GLES20.glUniform1f(shininessLoc, part.shininess)
        GLES20.glUniform1f(specularStrengthLoc, part.specularStrength)
        GLES20.glUniform1f(rimStrengthLoc, part.rimStrength)
        GLES20.glUniform1f(alphaOverrideLoc, alphaOverride)
        GLES20.glUniform1f(dimFactorLoc, dimFactor)
        val matType = when (part.category) {
            AnatomyCategory.BONE -> 0f
            AnatomyCategory.MUSCLE -> 1f
            AnatomyCategory.CONNECTIVE -> 2f
            AnatomyCategory.ORGAN -> 3f
            AnatomyCategory.CELL -> 4f
        }
        GLES20.glUniform1f(materialTypeLoc, matType)

        val mesh = part.mesh
        GLES20.glVertexAttribPointer(posLoc, 3, GLES20.GL_FLOAT, false, 0, mesh.vertexBuffer)
        GLES20.glVertexAttribPointer(normLoc, 3, GLES20.GL_FLOAT, false, 0, mesh.normalBuffer)
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, mesh.indexCount, GLES20.GL_UNSIGNED_SHORT, mesh.indexBuffer)
    }

    private fun activeParts(): List<ScenePart> =
        if (layerMode == LayerMode.CELL) cellParts else bodyParts

    private fun isPartVisible(part: ScenePart): Boolean {
        if (layerMode == LayerMode.CELL) {
            if (part.category != AnatomyCategory.CELL) return false
            if (isIsolated && selectedPartId != null) {
                return part.partId == selectedPartId ||
                    highlightedPartIds.contains(part.partId) ||
                    part.partId == "cell_membrane"
            }
            return true
        }

        if (part.category == AnatomyCategory.CELL) return false

        // Single-part isolate mode from the selected detail sheet
        if (isIsolated && selectedPartId != null) {
            return part.partId == selectedPartId ||
                highlightedPartIds.contains(part.partId) ||
                (part.category == AnatomyCategory.ORGAN && isolatedOrganIds.contains(part.partId))
        }

        // Independent multi-layer visibility controls
        return when (part.category) {
            AnatomyCategory.BONE -> showSkeleton
            AnatomyCategory.CONNECTIVE -> showConnective
            AnatomyCategory.MUSCLE -> showMuscles
            AnatomyCategory.ORGAN -> {
                if (!showOrgans) false
                else if (isolatedOrganIds.isNotEmpty()) isolatedOrganIds.contains(part.partId)
                else true
            }
            AnatomyCategory.CELL -> false
        }
    }

    private fun effectiveAlphaFor(part: ScenePart): Float {
        if (isIsolated && selectedPartId != null && part.partId == selectedPartId) return 1.0f
        if (layerMode == LayerMode.CELL && part.partId == "cell_membrane") {
            return if (selectedPartId == "cell_membrane" || hoveredPartId == "cell_membrane") 1.9f else 1.0f
        }
        return when (part.category) {
            AnatomyCategory.BONE -> boneXrayAlpha.coerceIn(0.12f, 1.0f)
            AnatomyCategory.CONNECTIVE -> connectiveAlpha.coerceIn(0.18f, 1.0f)
            AnatomyCategory.MUSCLE -> muscleAlpha.coerceIn(0.14f, 1.0f)
            AnatomyCategory.ORGAN -> {
                if (isolatedOrganIds.contains(part.partId)) 1.0f else organsAlpha.coerceIn(0.20f, 1.0f)
            }
            AnatomyCategory.CELL -> 1.0f
        }
    }

    private fun updateCamera(dt: Float) {
        if (autoRotate && !userInteracting && !animatingCamera) {
            yaw += dt * 18f
            goalYaw = yaw
        }
        if (animatingCamera) {
            val k = 1f - kotlin.math.exp(-dt * 6.8f)
            targetX += (goalTargetX - targetX) * k
            targetY += (goalTargetY - targetY) * k
            targetZ += (goalTargetZ - targetZ) * k
            yaw += shortestAngleDelta(yaw, goalYaw) * k
            pitch += (goalPitch - pitch) * k
            distance += (goalDistance - distance) * k
            if (kotlin.math.abs(goalTargetX - targetX) < 0.004f &&
                kotlin.math.abs(goalTargetY - targetY) < 0.004f &&
                kotlin.math.abs(goalTargetZ - targetZ) < 0.004f &&
                kotlin.math.abs(goalDistance - distance) < 0.01f &&
                kotlin.math.abs(shortestAngleDelta(yaw, goalYaw)) < 0.35f &&
                kotlin.math.abs(goalPitch - pitch) < 0.35f
            ) {
                targetX = goalTargetX
                targetY = goalTargetY
                targetZ = goalTargetZ
                yaw = goalYaw
                pitch = goalPitch
                distance = goalDistance
                animatingCamera = false
            }
        }

        val yawRad = Math.toRadians(yaw.toDouble()).toFloat()
        val pitchRad = Math.toRadians(pitch.coerceIn(-82f, 82f).toDouble()).toFloat()
        val cosPitch = cos(pitchRad)

        val cx = targetX + distance * cosPitch * sin(yawRad)
        val cy = targetY + distance * sin(pitchRad)
        val cz = targetZ + distance * cosPitch * cos(yawRad)

        synchronized(matrixLock) {
            camPosX = cx
            camPosY = cy
            camPosZ = cz
            Matrix.setLookAtM(viewMatrix, 0, cx, cy, cz, targetX, targetY, targetZ, 0f, 1f, 0f)
            Matrix.multiplyMM(vpMatrix, 0, projectionMatrix, 0, viewMatrix, 0)
            Matrix.invertM(inverseVpMatrix, 0, vpMatrix, 0)
        }
    }

    private fun shortestAngleDelta(fromDeg: Float, toDeg: Float): Float {
        var diff = (toDeg - fromDeg) % 360f
        if (diff > 180f) diff -= 360f
        if (diff < -180f) diff += 360f
        return diff
    }

    // ==================== CAMERA CONTROLS ====================

    fun setUserInteracting(interacting: Boolean) {
        userInteracting = interacting
        if (interacting) animatingCamera = false
    }

    fun orbitBy(dxPixels: Float, dyPixels: Float) {
        animatingCamera = false
        yaw -= dxPixels * 0.28f
        pitch = (pitch + dyPixels * 0.24f).coerceIn(-80f, 80f)
        goalYaw = yaw
        goalPitch = pitch
    }

    fun panBy(dxPixels: Float, dyPixels: Float) {
        animatingCamera = false
        val scale = distance * 0.00145f
        val yawRad = Math.toRadians(yaw.toDouble()).toFloat()
        val rightX = cos(yawRad)
        val rightZ = -sin(yawRad)
        targetX = (targetX - rightX * dxPixels * scale).coerceIn(-1.4f, 1.4f)
        targetZ = (targetZ - rightZ * dxPixels * scale).coerceIn(-1.4f, 1.4f)
        targetY = (targetY + dyPixels * scale).coerceIn(-1.8f, 1.8f)
        goalTargetX = targetX
        goalTargetY = targetY
        goalTargetZ = targetZ
    }

    fun zoomByFactor(scaleFactor: Float) {
        animatingCamera = false
        distance = (distance / scaleFactor).coerceIn(0.62f, 6.8f)
        goalDistance = distance
    }

    fun stepZoom(inward: Boolean) {
        goalTargetX = targetX
        goalTargetY = targetY
        goalTargetZ = targetZ
        goalYaw = yaw
        goalPitch = pitch
        goalDistance = (if (inward) distance * 0.78f else distance * 1.28f).coerceIn(0.62f, 6.8f)
        animatingCamera = true
    }

    fun animateToCamera(cameraTarget: CameraTarget) {
        goalTargetX = cameraTarget.target.x
        goalTargetY = cameraTarget.target.y
        goalTargetZ = cameraTarget.target.z
        goalYaw = cameraTarget.yaw
        goalPitch = cameraTarget.pitch
        goalDistance = cameraTarget.distance.coerceIn(0.62f, 6.8f)
        animatingCamera = true
    }

    fun resetCameraForCurrentLayer() {
        val cam = if (layerMode == LayerMode.CELL) {
            AnatomyRepository.DEFAULT_CELL_CAMERA
        } else {
            AnatomyRepository.DEFAULT_BODY_CAMERA
        }
        animateToCamera(cam)
    }

    // ==================== 3D -> 2D LATIN BONE LABEL PROJECTION ====================

    /**
     * Projects visible 3D bone label anchors into screen pixels using the latest camera VP matrix.
     * Zooming closer progressively reveals ALL small bones (ear ossicles, carpals, tarsals,
     * tiny skull bones, individual ribs, vertebrae, and phalanges).
     */
    fun projectVisibleBoneLabels(screenW: Float, screenH: Float): List<ProjectedBoneLabel> {
        if (!showSkeleton || layerMode == LayerMode.CELL || screenW <= 1f || screenH <= 1f) {
            return emptyList()
        }

        val vp = FloatArray(16)
        val camDist: Float
        synchronized(matrixLock) {
            System.arraycopy(vpMatrix, 0, vp, 0, 16)
            camDist = distance
        }

        val maxDetail = when {
            camDist < 1.65f -> 2 // Close zoom: ALL bones including tiny ones!
            camDist < 2.95f -> 1 // Medium zoom: major + regional bones
            else -> 0            // Full body: clean major bones
        }

        val selected = selectedPartId
        val hovered = hoveredPartId
        val isolated = isIsolated && selected != null

        val clip = FloatArray(4)
        val bestByKey = HashMap<String, ProjectedBoneLabel>(96)

        for (anchor in BoneLabelRegistry.allAnchors) {
            val isHighlighted = anchor.partId == selected || anchor.partId == hovered ||
                highlightedPartIds.contains(anchor.partId)
            if (isolated && !isHighlighted) continue
            if (anchor.detailLevel > maxDetail && !isHighlighted) continue

            clip[0] = vp[0] * anchor.worldPos.x + vp[4] * anchor.worldPos.y + vp[8] * anchor.worldPos.z + vp[12]
            clip[1] = vp[1] * anchor.worldPos.x + vp[5] * anchor.worldPos.y + vp[9] * anchor.worldPos.z + vp[13]
            clip[2] = vp[2] * anchor.worldPos.x + vp[6] * anchor.worldPos.y + vp[10] * anchor.worldPos.z + vp[14]
            clip[3] = vp[3] * anchor.worldPos.x + vp[7] * anchor.worldPos.y + vp[11] * anchor.worldPos.z + vp[15]

            val w = clip[3]
            if (w <= 0.05f) continue

            val ndcX = clip[0] / w
            val ndcY = clip[1] / w
            val ndcZ = clip[2] / w
            if (ndcZ < -1f || ndcZ > 1f) continue
            if (ndcX < -0.96f || ndcX > 0.96f || ndcY < -0.94f || ndcY > 0.94f) continue

            val sx = (ndcX * 0.5f + 0.5f) * screenW
            val sy = (1f - (ndcY * 0.5f + 0.5f)) * screenH

            val boost = if (isHighlighted) 500 else 0
            val candidate = ProjectedBoneLabel(
                id = anchor.id,
                partId = anchor.partId,
                latinName = anchor.latinName,
                screenX = sx,
                screenY = sy,
                ndcDepth = ndcZ,
                detailLevel = anchor.detailLevel,
                priority = anchor.priority + boost,
                dedupKey = anchor.dedupKey
            )

            // Keep whichever mirrored left/right side is closer to the camera
            val prev = bestByKey[anchor.dedupKey]
            if (prev == null || candidate.ndcDepth < prev.ndcDepth) {
                bestByKey[anchor.dedupKey] = candidate
            }
        }

        return bestByKey.values.sortedWith(
            compareByDescending<ProjectedBoneLabel> { it.priority }
                .thenBy { it.ndcDepth }
        )
    }

    // ==================== 3D RAY-CASTING PICKING ====================

    /**
     * Unprojects a screen coordinate (pixels) into a world-space ray and finds the closest
     * intersected bone, organ, or organelle!
     */
    fun pickPartAt(screenX: Float, screenY: Float): String? {
        if (viewportWidth <= 1 || viewportHeight <= 1) return null

        val inv = FloatArray(16)
        synchronized(matrixLock) {
            System.arraycopy(inverseVpMatrix, 0, inv, 0, 16)
        }

        val ndcX = (2f * screenX / viewportWidth) - 1f
        val ndcY = 1f - (2f * screenY / viewportHeight)

        val nearWorld = FloatArray(4)
        val farWorld = FloatArray(4)
        Matrix.multiplyMV(nearWorld, 0, inv, 0, floatArrayOf(ndcX, ndcY, -1f, 1f), 0)
        Matrix.multiplyMV(farWorld, 0, inv, 0, floatArrayOf(ndcX, ndcY, 1f, 1f), 0)

        if (nearWorld[3] == 0f || farWorld[3] == 0f) return null

        val origin = Vec3(nearWorld[0] / nearWorld[3], nearWorld[1] / nearWorld[3], nearWorld[2] / nearWorld[3])
        val farPt = Vec3(farWorld[0] / farWorld[3], farWorld[1] / farWorld[3], farWorld[2] / farWorld[3])
        val dir = MeshBuilder.normalize(MeshBuilder.sub(farPt, origin))

        val parts = activeParts()
        var bestId: String? = null
        var bestT = Float.MAX_VALUE

        for (part in parts) {
            if (!isPartVisible(part)) continue
            // Skip outer translucent cell membrane while picking inner organelles unless nothing else hit
            if (layerMode == LayerMode.CELL && part.partId == "cell_membrane") continue
            // Bias picking toward inner organs when outer bones or muscles are semi-transparent
            val alpha = effectiveAlphaFor(part)
            val bias = when {
                part.category == AnatomyCategory.MUSCLE && alpha < 0.72f -> 0.55f
                part.category == AnatomyCategory.CONNECTIVE && alpha < 0.68f -> 0.36f
                part.category == AnatomyCategory.BONE && alpha < 0.50f -> 0.42f
                else -> 0f
            }

            for (shape in part.pickShapes) {
                val hitT = when (shape) {
                    is PickShape.Sphere -> intersectRaySphere(origin, dir, shape.center, shape.radius)
                    is PickShape.Capsule -> intersectRayCapsule(origin, dir, shape.a, shape.b, shape.radius)
                }
                if (hitT != null) {
                    val shapeRadius = when (shape) {
                        is PickShape.Sphere -> shape.radius
                        is PickShape.Capsule -> shape.radius
                    }
                    val smallBoneBonus = if (part.category == AnatomyCategory.BONE && shapeRadius <= 0.028f && distance < 2.4f) {
                        -0.042f
                    } else 0f
                    val score = hitT + bias + smallBoneBonus
                    if (score < bestT) {
                        bestT = score
                        bestId = part.partId
                    }
                }
            }
        }

        // In cell mode fallback to membrane if user tapped empty cytoplasm rim
        if (bestId == null && layerMode == LayerMode.CELL) {
            val membrane = parts.firstOrNull { it.partId == "cell_membrane" }
            if (membrane != null) {
                val hit = membrane.pickShapes.firstOrNull()?.let { shape ->
                    if (shape is PickShape.Sphere) intersectRaySphere(origin, dir, shape.center, shape.radius) else null
                }
                if (hit != null) return "cell_membrane"
            }
        }

        return bestId
    }

    private fun intersectRaySphere(origin: Vec3, dir: Vec3, center: Vec3, radius: Float): Float? {
        val oc = MeshBuilder.sub(origin, center)
        val b = MeshBuilder.dot(oc, dir)
        val c = MeshBuilder.dot(oc, oc) - radius * radius
        val disc = b * b - c
        if (disc < 0f) return null
        val t = -b - sqrt(disc)
        return if (t >= 0f) t else {
            val t2 = -b + sqrt(disc)
            if (t2 >= 0f) t2 else null
        }
    }

    private fun intersectRayCapsule(origin: Vec3, dir: Vec3, a: Vec3, b: Vec3, radius: Float): Float? {
        // Sample closest distance between ray and segment via analytical approximation + sphere tests
        val ab = MeshBuilder.sub(b, a)
        val abLenSq = MeshBuilder.dot(ab, ab).coerceAtLeast(1e-6f)
        val ao = MeshBuilder.sub(origin, a)

        val dDotAb = MeshBuilder.dot(dir, ab)
        val dDotAo = MeshBuilder.dot(dir, ao)
        val abDotAo = MeshBuilder.dot(ab, ao)

        val denom = abLenSq - dDotAb * dDotAb
        var tRay: Float
        var sSeg: Float
        if (denom > 1e-6f) {
            sSeg = ((abDotAo - dDotAb * dDotAo) / denom).coerceIn(0f, 1f)
            tRay = max(0f, dDotAb * sSeg - dDotAo)
            // Refine segment param for clamped tRay
            sSeg = ((abDotAo + dDotAb * tRay) / abLenSq).coerceIn(0f, 1f)
            tRay = max(0f, dDotAb * sSeg - dDotAo)
        } else {
            sSeg = 0f
            tRay = max(0f, -dDotAo)
        }

        val closestOnRay = Vec3(origin.x + dir.x * tRay, origin.y + dir.y * tRay, origin.z + dir.z * tRay)
        val closestOnSeg = Vec3(a.x + ab.x * sSeg, a.y + ab.y * sSeg, a.z + ab.z * sSeg)
        val dist = MeshBuilder.length(MeshBuilder.sub(closestOnRay, closestOnSeg))

        return if (dist <= radius) {
            // Pull back slightly for front surface distance
            val pull = sqrt((radius * radius - dist * dist).coerceAtLeast(0f))
            max(0f, tRay - pull)
        } else {
            val h1 = intersectRaySphere(origin, dir, a, radius)
            val h2 = intersectRaySphere(origin, dir, b, radius)
            when {
                h1 != null && h2 != null -> min(h1, h2)
                h1 != null -> h1
                else -> h2
            }
        }
    }
}
