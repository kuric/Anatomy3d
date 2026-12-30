package com.example.gl

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.SurfaceTexture
import android.os.SystemClock
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.TextureView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.AnatomyRepository
import com.example.data.CameraTarget
import com.example.data.InteractionTool
import com.example.data.LayerMode
import com.example.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay
import kotlin.math.hypot

private data class CalloutHitRect(
    val rect: Rect,
    val partId: String
)

data class CameraCommand(
    val id: Long,
    val type: CameraCommandType,
    val target: CameraTarget? = null
)

enum class CameraCommandType {
    FOCUS,
    RESET,
    ZOOM_IN,
    ZOOM_OUT
}

@SuppressLint("ClickableViewAccessibility")
private class AnatomyGLTextureView(
    context: Context,
    val renderer: AnatomyRenderer
) : TextureView(context), TextureView.SurfaceTextureListener {

    var toolMode: InteractionTool = InteractionTool.ORBIT
    var onPartSelected: (String?) -> Unit = {}
    var onPartHovered: (String?) -> Unit = {}
    var onPartDoubleTapped: (String) -> Unit = {}
    var calloutHitRects: List<CalloutHitRect> = emptyList()

    private var renderThread: GLTextureRenderThread? = null
    private var lifecyclePaused = false

    private var lastX = 0f
    private var lastY = 0f
    private var downX = 0f
    private var downY = 0f
    private var downTime = 0L
    private var totalDragDist = 0f
    private var isMultiTouch = false
    private var lastTapTime = 0L
    private var lastTapPartId: String? = null

    private val scaleDetector = ScaleGestureDetector(
        context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                renderer.zoomByFactor(detector.scaleFactor)
                return true
            }
        }
    )

    init {
        isOpaque = true
        surfaceTextureListener = this

        // Hover support for mouse / trackpad / stylus / browser emulator cursor
        setOnHoverListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_HOVER_MOVE, MotionEvent.ACTION_HOVER_ENTER -> {
                    val x = event.x
                    val y = event.y
                    val hit = renderer.pickPartAt(x, y)
                    renderer.hoveredPartId = hit
                    onPartHovered(hit)
                }
                MotionEvent.ACTION_HOVER_EXIT -> {
                    renderer.hoveredPartId = null
                    onPartHovered(null)
                }
            }
            true
        }
    }

    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
        stopRenderThread()
        val thread = GLTextureRenderThread(surface, renderer, width, height)
        if (lifecyclePaused) {
            thread.pauseRendering()
        }
        renderThread = thread
        thread.start()
    }

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
        renderThread?.onSurfaceSizeChanged(width, height)
    }

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        stopRenderThread()
        return true
    }

    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit

    fun onResume() {
        lifecyclePaused = false
        renderThread?.resumeRendering()
    }

    fun onPause() {
        lifecyclePaused = true
        renderThread?.pauseRendering()
    }

    private fun stopRenderThread() {
        val thread = renderThread ?: return
        renderThread = null
        thread.requestExitAndWait()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                renderer.setUserInteracting(true)
                downX = event.x
                downY = event.y
                lastX = event.x
                lastY = event.y
                downTime = SystemClock.uptimeMillis()
                totalDragDist = 0f
                isMultiTouch = false
            }

            MotionEvent.ACTION_POINTER_DOWN -> {
                isMultiTouch = true
                lastX = averageX(event)
                lastY = averageY(event)
            }

            MotionEvent.ACTION_MOVE -> {
                val pointerCount = event.pointerCount
                if (pointerCount >= 2) {
                    isMultiTouch = true
                    val avgX = averageX(event)
                    val avgY = averageY(event)
                    val dx = avgX - lastX
                    val dy = avgY - lastY
                    renderer.panBy(dx, dy)
                    lastX = avgX
                    lastY = avgY
                } else if (!scaleDetector.isInProgress && !isMultiTouch) {
                    val dx = event.x - lastX
                    val dy = event.y - lastY
                    totalDragDist += hypot(dx, dy)
                    if (toolMode == InteractionTool.PAN) {
                        renderer.panBy(dx, dy)
                    } else {
                        renderer.orbitBy(dx, dy)
                    }
                    lastX = event.x
                    lastY = event.y
                }
            }

            MotionEvent.ACTION_POINTER_UP -> {
                if (event.pointerCount <= 2) {
                    val remaining = if (event.actionIndex == 0) 1 else 0
                    lastX = event.getX(remaining)
                    lastY = event.getY(remaining)
                }
            }

            MotionEvent.ACTION_UP -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                renderer.setUserInteracting(false)
                val elapsed = SystemClock.uptimeMillis() - downTime
                if (!isMultiTouch && totalDragDist < 22f && elapsed < 360L) {
                    val calloutHit = findCalloutHit(event.x, event.y)
                    val hit = calloutHit ?: renderer.pickPartAt(event.x, event.y)
                    val now = SystemClock.uptimeMillis()
                    if (hit != null && hit == lastTapPartId && now - lastTapTime < 360L) {
                        onPartDoubleTapped(hit)
                    } else {
                        onPartSelected(hit)
                    }
                    lastTapTime = now
                    lastTapPartId = hit
                }
            }

            MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                renderer.setUserInteracting(false)
            }
        }
        return true
    }

    private fun averageX(event: MotionEvent): Float {
        var sum = 0f
        for (i in 0 until event.pointerCount) sum += event.getX(i)
        return sum / event.pointerCount.coerceAtLeast(1)
    }

    private fun averageY(event: MotionEvent): Float {
        var sum = 0f
        for (i in 0 until event.pointerCount) sum += event.getY(i)
        return sum / event.pointerCount.coerceAtLeast(1)
    }

    private fun findCalloutHit(x: Float, y: Float): String? {
        val pad = 4f
        for (entry in calloutHitRects) {
            val r = entry.rect
            if (x >= r.left - pad && x <= r.right + pad && y >= r.top - pad && y <= r.bottom + pad) {
                return entry.partId
            }
        }
        return null
    }
}

@Composable
fun AnatomyGLView(
    modifier: Modifier = Modifier,
    layerMode: LayerMode,
    toolMode: InteractionTool,
    boneXrayAlpha: Float,
    showSkeleton: Boolean = true,
    showConnective: Boolean = true,
    showMuscles: Boolean = false,
    showOrgans: Boolean = layerMode != LayerMode.SKELETON,
    connectiveAlpha: Float = 0.85f,
    muscleAlpha: Float = 0.50f,
    organsAlpha: Float = 1.0f,
    isolatedOrganIds: Set<String> = emptySet(),
    selectedPartId: String?,
    hoveredPartId: String?,
    highlightedPartIds: Set<String> = emptySet(),
    isIsolated: Boolean = false,
    autoRotate: Boolean = false,
    showBoneLabels: Boolean = false,
    customHighlights: Map<String, HighlightOverride> = emptyMap(),
    cameraCommand: CameraCommand? = null,
    onPartSelected: (String?) -> Unit,
    onPartHovered: (String?) -> Unit = {},
    onPartDoubleTapped: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isDarkTheme = LocalIsDarkTheme.current
    val renderer = remember { AnatomyRenderer() }
    val glView = remember { AnatomyGLTextureView(context, renderer) }

    LaunchedEffect(cameraCommand?.id) {
        val cmd = cameraCommand ?: return@LaunchedEffect
        when (cmd.type) {
            CameraCommandType.FOCUS -> cmd.target?.let { renderer.animateToCamera(it) }
            CameraCommandType.RESET -> renderer.resetCameraForCurrentLayer()
            CameraCommandType.ZOOM_IN -> renderer.stepZoom(inward = true)
            CameraCommandType.ZOOM_OUT -> renderer.stepZoom(inward = false)
        }
    }

    DisposableEffect(glView, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glView.onResume()
                Lifecycle.Event.ON_PAUSE -> glView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            glView.onResume()
        }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            glView.onPause()
        }
    }

    BoxWithConstraints(modifier = modifier) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        AndroidView(
            factory = { glView },
            update = { view ->
                view.toolMode = toolMode
                view.onPartSelected = onPartSelected
                view.onPartHovered = onPartHovered
                view.onPartDoubleTapped = onPartDoubleTapped

                renderer.layerMode = layerMode
                renderer.showSkeleton = showSkeleton
                renderer.showConnective = showConnective
                renderer.showMuscles = showMuscles
                renderer.showOrgans = showOrgans
                renderer.boneXrayAlpha = boneXrayAlpha
                renderer.connectiveAlpha = connectiveAlpha
                renderer.muscleAlpha = muscleAlpha
                renderer.organsAlpha = organsAlpha
                renderer.isolatedOrganIds = isolatedOrganIds
                renderer.selectedPartId = selectedPartId
                renderer.hoveredPartId = hoveredPartId
                renderer.highlightedPartIds = highlightedPartIds
                renderer.isIsolated = isIsolated
                renderer.autoRotate = autoRotate
                renderer.customHighlights = customHighlights
                renderer.isLightTheme = !isDarkTheme
            },
            modifier = Modifier.fillMaxSize()
        )

        if (showBoneLabels && showSkeleton && layerMode != LayerMode.CELL && widthPx > 10f && heightPx > 10f) {
            BoneLabelsOverlay(
                renderer = renderer,
                widthPx = widthPx,
                heightPx = heightPx,
                selectedPartId = selectedPartId,
                hoveredPartId = hoveredPartId,
                isDarkTheme = isDarkTheme,
                onHitRectsUpdated = { rects -> glView.calloutHitRects = rects },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            glView.calloutHitRects = emptyList()
        }
    }
}

private data class CalloutItem(
    val label: ProjectedBoneLabel,
    val layout: androidx.compose.ui.text.TextLayoutResult,
    val subLayout: androidx.compose.ui.text.TextLayoutResult?,
    val boxW: Float,
    val boxH: Float,
    val isHighlighted: Boolean,
    var y: Float = 0f
)

@Composable
private fun BoneLabelsOverlay(
    renderer: AnatomyRenderer,
    widthPx: Float,
    heightPx: Float,
    selectedPartId: String?,
    hoveredPartId: String?,
    isDarkTheme: Boolean,
    onHitRectsUpdated: (List<CalloutHitRect>) -> Unit,
    modifier: Modifier = Modifier
) {
    var projected by remember { mutableStateOf<List<ProjectedBoneLabel>>(emptyList()) }
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    val labelStyle = remember {
        TextStyle(
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            fontStyle = FontStyle.Italic,
            letterSpacing = 0.05.sp
        )
    }

    val subLabelStyle = remember {
        TextStyle(
            fontSize = 9.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.sp
        )
    }

    DisposableEffect(Unit) {
        onDispose { onHitRectsUpdated(emptyList()) }
    }

    LaunchedEffect(renderer, widthPx, heightPx, selectedPartId, hoveredPartId) {
        while (true) {
            projected = renderer.projectVisibleBoneLabels(widthPx, heightPx)
            delay(33L)
        }
    }

    Canvas(modifier = modifier) {
        if (projected.isEmpty()) {
            onHitRectsUpdated(emptyList())
            return@Canvas
        }
        val padH = with(density) { 6.5.dp.toPx() }
        val padV = with(density) { 3.dp.toPx() }
        val subGap = with(density) { 1.dp.toPx() }
        val vGap = with(density) { 4.5.dp.toPx() }
        val marginLeft = with(density) { 8.dp.toPx() }
        val marginRightDock = with(density) { 60.dp.toPx() }
        val marginRightClear = with(density) { 8.dp.toPx() }
        val topSafe = with(density) { 122.dp.toPx() }
        val bottomSafe = size.height - with(density) { if (selectedPartId != null) 256.dp.toPx() else 96.dp.toPx() }
        if (bottomSafe <= topSafe + 40f) {
            onHitRectsUpdated(emptyList())
            return@Canvas
        }

        val dockBandTop = size.height * 0.5f - with(density) { 150.dp.toPx() }
        val dockBandBottom = size.height * 0.5f + with(density) { 150.dp.toPx() }

        val dotRadius = with(density) { 2.8.dp.toPx() }
        val pillCorner = with(density) { 7.dp.toPx() }
        val accentBarW = with(density) { 2.8.dp.toPx() }
        val strokeLeader = with(density) { 1.05.dp.toPx() }
        val strokeLeaderHi = with(density) { 1.75.dp.toPx() }
        val strokeHalo = with(density) { 2.5.dp.toPx() }
        val strokeBorder = with(density) { 1.05.dp.toPx() }
        val shadowOffY = with(density) { 1.5.dp.toPx() }
        val maxPillWidth = (size.width * 0.37f).coerceAtMost(with(density) { 168.dp.toPx() })
        val elbowInset = with(density) { 9.dp.toPx() }

        val avgRowHeight = with(density) { 24.dp.toPx() }
        if (bottomSafe <= topSafe + avgRowHeight * 1.5f) {
            onHitRectsUpdated(emptyList())
            return@Canvas
        }
        val maxPerSide = (((bottomSafe - topSafe) / avgRowHeight).toInt()).coerceIn(1, 14)

        val centerX = size.width * 0.50f
        val leftItems = ArrayList<CalloutItem>(maxPerSide)
        val rightItems = ArrayList<CalloutItem>(maxPerSide)

        for (lbl in projected) {
            val isHighlighted = lbl.partId == selectedPartId || lbl.partId == hoveredPartId
            if (!isHighlighted && (lbl.screenY < topSafe - 24f || lbl.screenY > bottomSafe + 24f)) continue

            val goLeft = lbl.screenX < centerX
            val bucket = if (goLeft) leftItems else rightItems
            if (!isHighlighted && bucket.size >= maxPerSide) continue

            val maxTextW = (maxPillWidth - padH * 2f - accentBarW).toInt().coerceAtLeast(36)
            val layout = textMeasurer.measure(
                text = lbl.latinName,
                style = labelStyle,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                constraints = Constraints(maxWidth = maxTextW)
            )
            // Show concise Ukrainian name right inside the active/hovered Latin callout pill
            val subLayout = if (isHighlighted) {
                val ukName = AnatomyRepository.findPart(lbl.partId)?.nameUk
                if (!ukName.isNullOrBlank()) {
                    textMeasurer.measure(
                        text = ukName,
                        style = subLabelStyle,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        constraints = Constraints(maxWidth = maxTextW)
                    )
                } else {
                    null
                }
            } else {
                null
            }

            val contentW = maxOf(layout.size.width, subLayout?.size?.width ?: 0)
            val contentH = layout.size.height + if (subLayout != null) subGap + subLayout.size.height else 0f
            val boxW = (contentW + padH * 2f + accentBarW).coerceAtMost(maxPillWidth)
            val boxH = contentH + padV * 2f

            if (isHighlighted && bucket.size >= maxPerSide) {
                val dropIdx = bucket.indexOfLast { !it.isHighlighted }
                if (dropIdx >= 0) bucket.removeAt(dropIdx)
            }
            bucket.add(CalloutItem(lbl, layout, subLayout, boxW, boxH, isHighlighted))
        }

        fun layoutColumn(items: MutableList<CalloutItem>) {
            if (items.isEmpty()) return
            items.sortBy { it.label.screenY }
            var cursorY = topSafe
            for (item in items) {
                val maxY = (bottomSafe - item.boxH).coerceAtLeast(topSafe)
                val desiredY = (item.label.screenY - item.boxH * 0.5f).coerceIn(topSafe, maxY)
                item.y = maxOf(desiredY, cursorY)
                cursorY = item.y + item.boxH + vGap
            }
            val lastIdx = items.lastIndex
            if (items[lastIdx].y + items[lastIdx].boxH > bottomSafe) {
                items[lastIdx].y = (bottomSafe - items[lastIdx].boxH).coerceAtLeast(topSafe)
                for (i in lastIdx - 1 downTo 0) {
                    val maxAllowed = items[i + 1].y - items[i].boxH - vGap
                    if (items[i].y > maxAllowed) {
                        items[i].y = maxAllowed.coerceAtLeast(topSafe)
                    }
                }
            }
        }

        layoutColumn(leftItems)
        layoutColumn(rightItems)

        val newHits = ArrayList<CalloutHitRect>(leftItems.size + rightItems.size)

        fun drawColumn(items: List<CalloutItem>, isLeft: Boolean) {
            for (item in items) {
                val lbl = item.label
                val hi = item.isHighlighted

                val pillCenterY = item.y + item.boxH * 0.5f
                val inDockBand = pillCenterY in dockBandTop..dockBandBottom
                val rectLeft = if (isLeft) {
                    marginLeft
                } else {
                    val rightEdge = size.width - if (inDockBand) marginRightDock else marginRightClear
                    (rightEdge - item.boxW).coerceAtLeast(centerX + elbowInset)
                }
                val rect = Rect(rectLeft, item.y, rectLeft + item.boxW, item.y + item.boxH)
                newHits.add(CalloutHitRect(rect, lbl.partId))

                val haloCol = if (isDarkTheme) Color(0x99060C14) else Color(0xB8E2EBF3)
                val leaderCol = if (isDarkTheme) {
                    if (hi) Color(0xFF38BDF8) else Color(0xB8F3E6CA)
                } else {
                    if (hi) Color(0xFF0369A1) else Color(0xC2334155)
                }
                val dotCol = if (isDarkTheme) {
                    if (hi) Color(0xFF38BDF8) else Color(0xFFF3E6CA)
                } else {
                    if (hi) Color(0xFF0369A1) else Color(0xFF1E293B)
                }
                val bgCol = if (isDarkTheme) {
                    if (hi) Color(0xF00C4A6E) else Color(0xDB0D1927)
                } else {
                    if (hi) Color(0xF20369A1) else Color(0xEBFFFFFF)
                }
                val borderCol = if (isDarkTheme) {
                    if (hi) Color(0xFF38BDF8) else Color(0x8CF3E6CA)
                } else {
                    if (hi) Color(0xFF075985) else Color(0x66475569)
                }
                val accentCol = if (isDarkTheme) {
                    if (hi) Color(0xFF38BDF8) else Color(0xFFE7CE9B)
                } else {
                    if (hi) Color(0xFFBAE6FD) else Color(0xFFB45309)
                }
                val textCol = if (isDarkTheme) {
                    if (hi) Color(0xFFFFFFFF) else Color(0xFFF8F1E1)
                } else {
                    if (hi) Color(0xFFFFFFFF) else Color(0xFF0F172A)
                }
                val subTextCol = if (isDarkTheme) {
                    if (hi) Color(0xFFE0F2FE) else Color(0xFFCBD5E1)
                } else {
                    if (hi) Color(0xFFE0F2FE) else Color(0xFF475569)
                }
                val shadowCol = if (isDarkTheme) Color(0x45000000) else Color(0x240F172A)

                val edgeX = if (isLeft) rect.right else rect.left
                val elbowX = if (isLeft) {
                    (edgeX + elbowInset).coerceAtMost(maxOf(edgeX, lbl.screenX))
                } else {
                    (edgeX - elbowInset).coerceAtLeast(minOf(edgeX, lbl.screenX))
                }
                val leaderStroke = if (hi) strokeLeaderHi else strokeLeader

                // Soft halo under leader line so it remains sharp over dark bone cavities
                drawLine(
                    color = haloCol,
                    start = Offset(lbl.screenX, lbl.screenY),
                    end = Offset(elbowX, pillCenterY),
                    strokeWidth = leaderStroke + strokeHalo * 0.55f
                )
                drawLine(
                    color = haloCol,
                    start = Offset(elbowX, pillCenterY),
                    end = Offset(edgeX, pillCenterY),
                    strokeWidth = leaderStroke + strokeHalo * 0.55f
                )
                // Crisp elbowed leader: bone anchor -> knee -> margin pill edge
                drawLine(
                    color = leaderCol,
                    start = Offset(lbl.screenX, lbl.screenY),
                    end = Offset(elbowX, pillCenterY),
                    strokeWidth = leaderStroke
                )
                drawLine(
                    color = leaderCol,
                    start = Offset(elbowX, pillCenterY),
                    end = Offset(edgeX, pillCenterY),
                    strokeWidth = leaderStroke
                )

                // Exact bone pin dot with contrasting outer halo ring
                drawCircle(
                    color = if (isDarkTheme) Color(0xEE081018) else Color(0xEEFFFFFF),
                    radius = if (hi) dotRadius * 1.85f else dotRadius * 1.45f,
                    center = Offset(lbl.screenX, lbl.screenY)
                )
                drawCircle(
                    color = dotCol,
                    radius = if (hi) dotRadius * 1.3f else dotRadius * 0.96f,
                    center = Offset(lbl.screenX, lbl.screenY)
                )

                // Subtle drop shadow under callout pill
                drawRoundRect(
                    color = shadowCol,
                    topLeft = Offset(rect.left, rect.top + shadowOffY),
                    size = Size(item.boxW, item.boxH),
                    cornerRadius = CornerRadius(pillCorner, pillCorner)
                )
                // High-contrast interactive callout pill
                drawRoundRect(
                    color = bgCol,
                    topLeft = Offset(rect.left, rect.top),
                    size = Size(item.boxW, item.boxH),
                    cornerRadius = CornerRadius(pillCorner, pillCorner)
                )
                // Distinct side indicator tab pointing toward the leader line
                val barLeft = if (isLeft) rect.right - accentBarW else rect.left
                drawRoundRect(
                    color = accentCol,
                    topLeft = Offset(barLeft, rect.top + with(density) { 2.dp.toPx() }),
                    size = Size(accentBarW, (item.boxH - with(density) { 4.dp.toPx() }).coerceAtLeast(2f)),
                    cornerRadius = CornerRadius(accentBarW * 0.5f, accentBarW * 0.5f)
                )
                // Crisp outer border
                drawRoundRect(
                    color = borderCol,
                    topLeft = Offset(rect.left, rect.top),
                    size = Size(item.boxW, item.boxH),
                    cornerRadius = CornerRadius(pillCorner, pillCorner),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = if (hi) strokeBorder * 1.45f else strokeBorder
                    )
                )
                val textLeft = if (isLeft) rect.left + padH else rect.left + padH + accentBarW
                drawText(
                    textLayoutResult = item.layout,
                    color = textCol,
                    topLeft = Offset(textLeft, rect.top + padV)
                )
                item.subLayout?.let { sub ->
                    drawText(
                        textLayoutResult = sub,
                        color = subTextCol,
                        topLeft = Offset(textLeft, rect.top + padV + item.layout.size.height + subGap)
                    )
                }
            }
        }

        drawColumn(leftItems, isLeft = true)
        drawColumn(rightItems, isLeft = false)
        onHitRectsUpdated(newHits)
    }
}
