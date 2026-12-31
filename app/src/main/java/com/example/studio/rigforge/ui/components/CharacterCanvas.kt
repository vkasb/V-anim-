package com.example.studio.rigforge.ui.components
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.studio.rigforge.data.AssetStore
import com.example.studio.rigforge.model.BoneId
import com.example.studio.rigforge.model.CharacterProject
import com.example.studio.rigforge.model.CustomBoneConfig
import com.example.studio.rigforge.model.EditMode
import com.example.studio.rigforge.model.PartConfig
import com.example.studio.rigforge.model.PartSlot
import com.example.studio.rigforge.model.PreviewAnim
import com.example.studio.rigforge.model.ViewSide
import com.example.studio.rigforge.rig.RigEngine
import com.example.studio.rigforge.rig.RigMath
import com.example.studio.rigforge.rig.SolvedRig
import com.example.studio.rigforge.rig.VectorPartRenderer.drawCustomBoneFallback
import com.example.studio.rigforge.rig.VectorPartRenderer.drawVectorPart
import com.example.studio.rigforge.ui.CanvasBackground
import com.example.studio.rigforge.ui.PartToolMode
import com.example.studio.rigforge.ui.theme.BoneCyan
import com.example.studio.rigforge.ui.theme.CheckerDark
import com.example.studio.rigforge.ui.theme.CheckerLight
import com.example.studio.rigforge.ui.theme.PartAmber
import com.example.studio.rigforge.ui.theme.StatusViolet
import com.example.studio.rigforge.ui.theme.StudioObsidian
import kotlin.math.atan2
import kotlin.math.roundToInt
import kotlin.math.sin

private sealed class RenderItem(val layer: Int) {
    class PartItem(val config: PartConfig, layer: Int) : RenderItem(layer)
    class CustomItem(val config: CustomBoneConfig, val index: Int, layer: Int) : RenderItem(layer)
}

@Composable
fun CharacterCanvas(
    project: CharacterProject,
    viewSide: ViewSide,
    editMode: EditMode,
    activeTool: PartToolMode = PartToolMode.MOVE,
    previewAnim: PreviewAnim,
    isPlaying: Boolean,
    showSkeleton: Boolean,
    showPngs: Boolean,
    showPivots: Boolean,
    selectedPartSlot: PartSlot,
    selectedBoneId: BoneId,
    selectedCustomBoneId: String?,
    cameraResetToken: Int,
    canvasBackground: CanvasBackground = CanvasBackground.CheckerDark,
    assetStore: AssetStore,
    onSelectPart: (PartSlot) -> Unit,
    onSelectBone: (BoneId) -> Unit,
    onSelectCustomBone: (String?) -> Unit,
    onDragDelta: (worldDeltaPx: Offset, rigHeightPx: Float, frameAngleDeg: Float) -> Unit,
    onDragBoneEndpoint: (boneId: BoneId, newTipWorldPos: Offset, solvedRig: SolvedRig) -> Unit,
    onDragCustomBoneEndpoint: (customBoneId: String, newTipWorldPos: Offset, solvedRig: SolvedRig) -> Unit,
    onRotateBoneDrag: (boneId: BoneId, prevWorldPos: Offset, nextWorldPos: Offset, solvedRig: SolvedRig) -> Unit = { _, _, _, _ -> },
    onRotateCustomBoneDrag: (customBoneId: String, prevWorldPos: Offset, nextWorldPos: Offset, solvedRig: SolvedRig) -> Unit = { _, _, _, _ -> },
    ikModeEnabled: Boolean = false,
    onIkDragBone: (boneId: BoneId, targetWorldPos: Offset, solvedRig: SolvedRig) -> Unit = { _, _, _ -> },
    onDragStart: () -> Unit = {},
    onDragEnd: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var timeSec by remember { mutableFloatStateOf(0f) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var lastSolved by remember { mutableStateOf<SolvedRig?>(null) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(cameraResetToken) {
        zoom = 1f
        panOffset = Offset.Zero
    }

    LaunchedEffect(isPlaying, previewAnim) {
        if (!isPlaying) return@LaunchedEffect
        var prevNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (prevNanos != 0L) {
                    val dt = ((nanos - prevNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                    timeSec += dt
                }
                prevNanos = nanos
            }
        }
    }

    val viewRig = project.viewData(viewSide)

    // Keep latest state accessible inside persistent pointerInput coroutine
    val curEditMode by rememberUpdatedState(editMode)
    val curActiveTool by rememberUpdatedState(activeTool)
    val curShowSkeleton by rememberUpdatedState(showSkeleton)
    val curSelectedPart by rememberUpdatedState(selectedPartSlot)
    val curSelectedBone by rememberUpdatedState(selectedBoneId)
    val curSelectedCustom by rememberUpdatedState(selectedCustomBoneId)
    val curViewRig by rememberUpdatedState(viewRig)
    val curCategory by rememberUpdatedState(project.category)
    val curOnSelectPart by rememberUpdatedState(onSelectPart)
    val curOnSelectBone by rememberUpdatedState(onSelectBone)
    val curOnSelectCustom by rememberUpdatedState(onSelectCustomBone)
    val curOnDragDelta by rememberUpdatedState(onDragDelta)
    val curOnDragBoneTip by rememberUpdatedState(onDragBoneEndpoint)
    val curOnDragCustomTip by rememberUpdatedState(onDragCustomBoneEndpoint)
    val curOnRotateBoneDrag by rememberUpdatedState(onRotateBoneDrag)
    val curOnRotateCustomDrag by rememberUpdatedState(onRotateCustomBoneDrag)
    val curIkMode by rememberUpdatedState(ikModeEnabled)
    val curOnIkDrag by rememberUpdatedState(onIkDragBone)
    val curOnDragStart by rememberUpdatedState(onDragStart)
    val curOnDragEnd by rememberUpdatedState(onDragEnd)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioObsidian)
            .onSizeChanged { canvasSize = it }
            .testTag("character_canvas")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val firstDown = awaitFirstDown(requireUnconsumed = false)
                    val startScreenPos = firstDown.position
                    val touchSlop = viewConfiguration.touchSlop
                    var didDrag = false
                    var batchStarted = false
                    var isMultiTouch = false
                    var activeTipPos: Offset? = null
                    val center = Offset(canvasSize.width * 0.5f, canvasSize.height * 0.5f)

                    val startSolved = lastSolved
                    if (startSolved != null) {
                        activeTipPos = when {
                            curSelectedCustom != null ->
                                startSolved.customBones.firstOrNull { it.config.id == curSelectedCustom }?.end
                            curEditMode == EditMode.BONE ->
                                startSolved.bones[curSelectedBone]?.end
                            else -> null
                        }
                    }

                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val pressed = event.changes.filter { it.pressed }
                            if (pressed.isEmpty()) break

                            if (pressed.size >= 2) {
                                isMultiTouch = true
                                didDrag = true
                                if (batchStarted) {
                                    curOnDragEnd()
                                    batchStarted = false
                                }
                                val zoomChange = event.calculateZoom()
                                val panChange = event.calculatePan()
                                val centroid = event.calculateCentroid(useCurrent = true)
                                if (zoomChange != 1f || panChange != Offset.Zero) {
                                    val oldZoom = zoom
                                    val newZoom = (oldZoom * zoomChange).coerceIn(0.4f, 4.0f)
                                    val zoomFactor = newZoom / oldZoom
                                    val relCentroid = centroid - center - panOffset
                                    panOffset = panOffset + panChange + relCentroid * (1f - zoomFactor)
                                    zoom = newZoom
                                    event.changes.forEach { if (it.positionChanged()) it.consume() }
                                }
                            } else if (!isMultiTouch) {
                                val change = pressed.first()
                                val deltaScreen = change.position - change.previousPosition
                                val canCanvasDrag = when {
                                    curActiveTool == PartToolMode.LAYER -> false
                                    curSelectedCustom != null -> curActiveTool != PartToolMode.SIZE
                                    curEditMode == EditMode.BONE && curIkMode && RigEngine.ikChainForBone(curSelectedBone) != null -> true
                                    curEditMode == EditMode.BONE -> curActiveTool == PartToolMode.MOVE || curActiveTool == PartToolMode.ROTATE
                                    else -> true
                                }
                                if (!didDrag && (change.position - startScreenPos).getDistance() > touchSlop) {
                                    didDrag = true
                                    if (canCanvasDrag) {
                                        curOnDragStart()
                                        batchStarted = true
                                    }
                                }
                                if (didDrag && deltaScreen != Offset.Zero) {
                                    change.consume()
                                    val solved = lastSolved
                                    if (solved != null && canCanvasDrag) {
                                        val worldDelta = deltaScreen / zoom
                                        val prevWorldPos = screenToWorld(change.previousPosition, center, zoom, panOffset)
                                        val nextWorldPos = screenToWorld(change.position, center, zoom, panOffset)
                                        when {
                                            curSelectedCustom != null -> {
                                                when (curActiveTool) {
                                                    PartToolMode.ROTATE -> {
                                                        curOnRotateCustomDrag(curSelectedCustom!!, prevWorldPos, nextWorldPos, solved)
                                                    }
                                                    PartToolMode.MOVE -> {
                                                        val cb = solved.customBones.firstOrNull { it.config.id == curSelectedCustom }
                                                        val frameAngle = if (cb?.config?.attachToParentEnd == true) 0f else (cb?.parentFrameAngleDeg ?: 0f)
                                                        curOnDragDelta(worldDelta, solved.rigHeightPx, frameAngle)
                                                    }
                                                    PartToolMode.PIVOT -> {
                                                        val frameAngle = solved.customBones
                                                            .firstOrNull { it.config.id == curSelectedCustom }
                                                            ?.parentFrameAngleDeg ?: 0f
                                                        curOnDragDelta(worldDelta, solved.rigHeightPx, frameAngle)
                                                    }
                                                    PartToolMode.SIZE, PartToolMode.LAYER -> Unit
                                                }
                                            }
                                            curEditMode == EditMode.BONE -> {
                                                val ikChain = if (curIkMode) RigEngine.ikChainForBone(curSelectedBone) else null
                                                when {
                                                    ikChain != null -> {
                                                        curOnIkDrag(curSelectedBone, nextWorldPos, solved)
                                                    }
                                                    curActiveTool == PartToolMode.ROTATE -> {
                                                        curOnRotateBoneDrag(curSelectedBone, prevWorldPos, nextWorldPos, solved)
                                                    }
                                                    curActiveTool == PartToolMode.MOVE -> {
                                                        val isChainLocked = RigEngine.getRestSpecs(curCategory, ViewSide.SIDE)[curSelectedBone]?.attachToParentEnd == true
                                                        val frameAngle = if (isChainLocked) 0f else (solved.bones[curSelectedBone]?.parentFrameAngleDeg ?: 0f)
                                                        curOnDragDelta(worldDelta, solved.rigHeightPx, frameAngle)
                                                    }
                                                    else -> Unit
                                                }
                                            }
                                            else -> {
                                                val frameAngle = RigEngine.partAnchorAndAlignAngle(curSelectedPart, solved)?.second
                                                    ?: solved.boneFrameAngle(curSelectedPart.attachedBone)
                                                curOnDragDelta(worldDelta, solved.rigHeightPx, frameAngle)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } finally {
                        if (batchStarted) {
                            curOnDragEnd()
                        }
                    }

                    // Single-finger tap selection (inverse-transformed through zoom & pan)
                    if (!didDrag && !isMultiTouch) {
                        val solved = lastSolved ?: return@awaitEachGesture
                        val worldTap = screenToWorld(startScreenPos, center, zoom, panOffset)
                        val hitRadiusScale = 1f / zoom

                        val hitCustom = solved.customBones.minByOrNull { cb ->
                            minOf(
                                (worldTap - cb.end).getDistance(),
                                RigMath.distanceToSegment(worldTap, cb.origin, cb.end),
                            )
                        }
                        if (hitCustom != null && RigMath.distanceToSegment(worldTap, hitCustom.origin, hitCustom.end) < 36f * hitRadiusScale) {
                            curOnSelectCustom(hitCustom.config.id)
                            return@awaitEachGesture
                        }

                        if (curShowSkeleton && curEditMode == EditMode.BONE) {
                            val nearestTip = solved.bones.values.minByOrNull { (worldTap - it.end).getDistance() }
                            if (nearestTip != null && (worldTap - nearestTip.end).getDistance() < 34f * hitRadiusScale) {
                                curOnSelectBone(nearestTip.boneId)
                                return@awaitEachGesture
                            }
                            val nearestBone = solved.bones.values.minByOrNull { b ->
                                RigMath.distanceToSegment(worldTap, b.origin, b.end)
                            }
                            if (nearestBone != null && RigMath.distanceToSegment(worldTap, nearestBone.origin, nearestBone.end) < 48f * hitRadiusScale) {
                                curOnSelectBone(nearestBone.boneId)
                            }
                        } else {
                            val visibleParts = curViewRig.parts.filter { it.visible }
                            val scored = visibleParts.mapNotNull { part ->
                                val metrics = RigEngine.computePartDrawMetrics(part, solved, curCategory) ?: return@mapNotNull null
                                val pt = solved.projectPartOrigin(part)
                                val bw = metrics.drawW.coerceAtLeast(36f)
                                val bh = metrics.drawH.coerceAtLeast(36f)
                                val mid = pt + Offset(0f, (0.5f - part.pivotY) * bh)
                                val normDist = (worldTap - mid).getDistance() / maxOf(bw, bh, 40f)
                                part to normDist
                            }.minByOrNull { it.second }
                            if (scored != null && scored.second <= 1.15f) {
                                curOnSelectPart(scored.first.slot)
                            }
                        }
                    }
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (canvasBackground) {
                CanvasBackground.CheckerDark -> drawStudioCheckerboard(tilePx = 28f)
                CanvasBackground.CheckerLight -> drawCheckerboard(Color(0xFFE5E7EB), Color(0xFFFFFFFF), tilePx = 28f)
                is CanvasBackground.Solid -> drawRect(Color(canvasBackground.colorHex))
            }

            val center = Offset(size.width * 0.5f, size.height * 0.5f)
            val rigH = (size.height * 0.68f).coerceIn(220f, size.width * 1.15f)
            val anchor = Offset(x = size.width * 0.5f, y = size.height * 0.56f)

            val solved = RigEngine.solveRig(
                viewRig = viewRig,
                category = project.category,
                viewSide = viewSide,
                anchorOrigin = anchor,
                rigHeightPx = rigH,
                anim = previewAnim,
                timeSec = timeSec,
                applyAnimation = true,
            )
            lastSolved = solved

            withTransform({
                translate(left = center.x + panOffset.x, top = center.y + panOffset.y)
                scale(scaleX = zoom, scaleY = zoom, pivot = Offset.Zero)
                translate(left = -center.x, top = -center.y)
            }) {
                // Ground plane & shadow (feet bottom sits at hipY + 0.01 + 0.155 + 0.155 + 0.03 = ~0.35h)
                val groundY = anchor.y + rigH * 0.35f
                drawLine(
                    color = BoneCyan.copy(alpha = 0.22f),
                    start = Offset(size.width * 0.08f, groundY),
                    end = Offset(size.width * 0.92f, groundY),
                    strokeWidth = 1.5f / zoom,
                )
                drawOval(
                    color = Color.Black.copy(alpha = 0.42f),
                    topLeft = Offset(anchor.x - rigH * 0.20f, groundY - rigH * 0.028f),
                    size = Size(rigH * 0.40f, rigH * 0.056f),
                )

                // Parts & custom bone PNG visuals (toggleable via left-side PNG icon)
                if (showPngs) {
                    val items = mutableListOf<RenderItem>()
                    viewRig.parts.forEach { part ->
                        if (part.visible) {
                            items.add(RenderItem.PartItem(part, part.slot.defaultLayer + part.layerOffset))
                        }
                    }
                    solved.customBones.forEachIndexed { idx, cb ->
                        if (cb.config.visible) {
                            items.add(RenderItem.CustomItem(cb.config, idx, cb.config.layerOffset))
                        }
                    }
                    items.sortBy { it.layer }

                    for (item in items) {
                        when (item) {
                            is RenderItem.PartItem -> {
                                val part = item.config
                                val imageBitmap = if (!part.useVectorFallback) assetStore.loadImageBitmap(part.localAssetId) else null
                                val metrics = RigEngine.computePartDrawMetrics(
                                    part = part,
                                    solved = solved,
                                    category = project.category,
                                    bitmapWidth = imageBitmap?.width,
                                    bitmapHeight = imageBitmap?.height,
                                    charFlipX = false,
                                ) ?: continue
                                val isSelected = selectedCustomBoneId == null && editMode == EditMode.PART_PNG && part.slot == selectedPartSlot
                                val partOrigin = solved.projectPartOrigin(part)

                                withTransform({
                                    translate(left = metrics.anchorPos.x, top = metrics.anchorPos.y)
                                    rotate(degrees = metrics.alignAngleDeg, pivot = Offset.Zero)
                                    if (metrics.flipX) scale(scaleX = -1f, scaleY = 1f, pivot = Offset.Zero)
                                    translate(left = metrics.shiftX, top = metrics.shiftY)
                                    rotate(degrees = metrics.totalRotationDeg, pivot = Offset.Zero)
                                    if (part.flipH) scale(scaleX = -1f, scaleY = 1f, pivot = Offset.Zero)
                                }) {
                                    if (imageBitmap != null) {
                                        when (part.slot) {
                                            PartSlot.EYES -> {
                                                val blinkScaleY = (1f - solved.animPose.blinkAmount * 0.88f).coerceAtLeast(0.12f)
                                                val gazeShiftX = solved.animPose.eyeGazeX * metrics.drawW * 0.035f
                                                val eh = metrics.drawH * blinkScaleY
                                                val drawLeft = metrics.left + gazeShiftX
                                                val drawTop = metrics.anchorCy - eh * part.pivotY
                                                drawImage(
                                                    image = imageBitmap,
                                                    dstOffset = IntOffset(drawLeft.roundToInt(), drawTop.roundToInt()),
                                                    dstSize = IntSize(
                                                        metrics.drawW.roundToInt().coerceAtLeast(1),
                                                        eh.roundToInt().coerceAtLeast(1),
                                                    ),
                                                )
                                            }
                                            PartSlot.MOUTH -> {
                                                val mouthScaleY = if (previewAnim == PreviewAnim.TALK || solved.animPose.talkMouthOpen > 0.01f) {
                                                    0.42f + solved.animPose.talkMouthOpen * 0.96f
                                                } else {
                                                    1.0f
                                                }
                                                val mh = metrics.drawH * mouthScaleY
                                                val drawTop = metrics.anchorCy - mh * part.pivotY
                                                drawImage(
                                                    image = imageBitmap,
                                                    dstOffset = IntOffset(metrics.left.roundToInt(), drawTop.roundToInt()),
                                                    dstSize = IntSize(
                                                        metrics.drawW.roundToInt().coerceAtLeast(1),
                                                        mh.roundToInt().coerceAtLeast(1),
                                                    ),
                                                )
                                            }
                                            else -> {
                                                drawImage(
                                                    image = imageBitmap,
                                                    dstOffset = IntOffset(metrics.left.roundToInt(), metrics.top.roundToInt()),
                                                    dstSize = IntSize(
                                                        metrics.drawW.roundToInt().coerceAtLeast(1),
                                                        metrics.drawH.roundToInt().coerceAtLeast(1),
                                                    ),
                                                )
                                            }
                                        }
                                    } else {
                                        drawVectorPart(
                                            slot = part.slot,
                                            project = project,
                                            viewSide = viewSide,
                                            boxW = metrics.drawW,
                                            boxH = metrics.drawH,
                                            pivotPx = Offset(-metrics.left, -metrics.top),
                                            animPose = solved.animPose,
                                        )
                                    }

                                    if (isSelected) {
                                        drawRect(
                                            color = PartAmber,
                                            topLeft = Offset(metrics.left, metrics.top),
                                            size = Size(metrics.drawW, metrics.drawH),
                                            style = Stroke(width = 2.2f / zoom),
                                        )
                                    }
                                }

                                if (isSelected && showPivots) {
                                    drawPivotCrosshair(partOrigin, PartAmber, invScale = 1f / zoom)
                                }
                            }

                            is RenderItem.CustomItem -> {
                                val solvedCb = solved.customBones.getOrNull(item.index) ?: continue
                                val cb = solvedCb.config
                                val isSelected = selectedCustomBoneId == cb.id
                                val img = assetStore.loadImageBitmap(cb.localAssetId)
                                withTransform({
                                    translate(left = solvedCb.origin.x, top = solvedCb.origin.y)
                                    rotate(degrees = solvedCb.worldFrameAngleDeg, pivot = Offset.Zero)
                                    if (cb.flipH) scale(scaleX = -1f, scaleY = 1f, pivot = Offset.Zero)
                                }) {
                                    if (img != null && img.height > 0) {
                                        val aspect = img.width.toFloat() / img.height.toFloat()
                                        val h = solvedCb.lengthPx.coerceAtLeast(20f)
                                        val w = h * aspect
                                        val px = cb.pivotX * w
                                        val py = cb.pivotY * h
                                        drawImage(
                                            image = img,
                                            dstOffset = IntOffset((-px).roundToInt(), (-py).roundToInt()),
                                            dstSize = IntSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1)),
                                        )
                                        if (isSelected) {
                                            drawRect(StatusViolet, Offset(-px, -py), Size(w, h), style = Stroke(2.2f / zoom))
                                        }
                                    } else {
                                        drawCustomBoneFallback(
                                            cb = cb,
                                            lengthPx = solvedCb.lengthPx,
                                            accentHex = project.hairColorHex,
                                            outline = if (isSelected) StatusViolet else Color(0xFF0A0D12).copy(alpha = 0.6f),
                                        )
                                    }
                                }
                                if (isSelected && showPivots) {
                                    drawPivotCrosshair(solvedCb.origin, StatusViolet, invScale = 1f / zoom)
                                }
                            }
                        }
                    }
                } else if (showPivots && selectedCustomBoneId == null && editMode == EditMode.PART_PNG) {
                    val part = viewRig.getPart(selectedPartSlot)
                    drawPivotCrosshair(solved.projectPartOrigin(part), PartAmber, invScale = 1f / zoom)
                }

                // Skeleton overlay with locked start pins & endpoint-only draggable handles
                if (showSkeleton) {
                    val invScale = 1f / zoom
                    solved.bones.values.forEach { b ->
                        val isSelected = selectedCustomBoneId == null && editMode == EditMode.BONE && b.boneId == selectedBoneId
                        val isConnector = b.boneId == BoneId.CLAVICLE_L || b.boneId == BoneId.CLAVICLE_R ||
                            b.boneId == BoneId.HIP_L || b.boneId == BoneId.HIP_R
                        val baseColor = when {
                            isSelected -> BoneCyan
                            isConnector -> PartAmber.copy(alpha = 0.72f)
                            else -> BoneCyan.copy(alpha = 0.56f)
                        }
                        drawBoneDiamond(
                            start = b.origin,
                            end = b.end,
                            color = baseColor,
                            isSelected = isSelected,
                            invScale = invScale,
                        )
                    }
                    solved.customBones.forEach { cb ->
                        val isSelected = selectedCustomBoneId == cb.config.id
                        drawBoneDiamond(
                            start = cb.origin,
                            end = cb.end,
                            color = if (isSelected) StatusViolet else StatusViolet.copy(alpha = 0.68f),
                            isSelected = isSelected,
                            invScale = invScale,
                        )
                    }
                }
            }
        }
    }
}

private fun screenToWorld(screenPt: Offset, center: Offset, zoom: Float, pan: Offset): Offset {
    return (screenPt - center - pan) / zoom + center
}

internal fun DrawScope.drawStudioCheckerboard(tilePx: Float) {
    drawRect(CheckerDark)
    val cols = (size.width / tilePx).toInt() + 1
    val rows = (size.height / tilePx).toInt() + 1
    for (r in 0..rows) {
        for (c in 0..cols) {
            if ((r + c) % 2 == 0) {
                drawRect(
                    color = CheckerLight,
                    topLeft = Offset(c * tilePx, r * tilePx),
                    size = Size(tilePx, tilePx),
                )
            }
        }
    }
}

private fun DrawScope.drawBoneDiamond(
    start: Offset,
    end: Offset,
    color: Color,
    isSelected: Boolean,
    invScale: Float,
) {
    val diff = end - start
    val len = diff.getDistance()
    if (len < 3f) {
        drawCircle(color, (if (isSelected) 9f else 5f) * invScale, start)
        return
    }
    val angle = atan2(diff.y, diff.x)
    val perp = Offset(-sin(angle), kotlin.math.cos(angle))
    val mid = start + diff * 0.26f
    val halfW = (len * 0.11f).coerceIn(3.5f * invScale, 9.5f * invScale)
    val path = Path().apply {
        moveTo(start.x, start.y)
        lineTo(mid.x + perp.x * halfW, mid.y + perp.y * halfW)
        lineTo(end.x, end.y)
        lineTo(mid.x - perp.x * halfW, mid.y - perp.y * halfW)
        close()
    }
    drawPath(path, color.copy(alpha = if (isSelected) 0.36f else 0.18f))
    drawPath(path, color, style = Stroke((if (isSelected) 2.5f else 1.5f) * invScale))
    // Start point = locked anchor pin
    drawCircle(Color(0xFF0C0F14), (if (isSelected) 5.2f else 3.8f) * invScale, start)
    drawCircle(
        color.copy(alpha = if (isSelected) 0.9f else 0.72f),
        (if (isSelected) 5.2f else 3.8f) * invScale,
        start,
        style = Stroke(1.6f * invScale),
    )
    // End point = ONLY draggable handle
    if (isSelected) {
        drawCircle(color.copy(alpha = 0.24f), 20f * invScale, end)
        drawCircle(Color(0xFF0C0F14), 10f * invScale, end)
        drawCircle(color, 10f * invScale, end, style = Stroke(2.8f * invScale))
        drawCircle(Color.White, 3.8f * invScale, end)
    } else {
        drawCircle(color.copy(alpha = 0.72f), 3.6f * invScale, end)
    }
}

private fun DrawScope.drawPivotCrosshair(pos: Offset, color: Color, invScale: Float) {
    val r = 13f * invScale
    drawCircle(Color(0xFF0C0F14), r, pos)
    drawCircle(color, r, pos, style = Stroke(2.2f * invScale))
    drawLine(color, Offset(pos.x - r - 6f * invScale, pos.y), Offset(pos.x + r + 6f * invScale, pos.y), strokeWidth = 2f * invScale)
    drawLine(color, Offset(pos.x, pos.y - r - 6f * invScale), Offset(pos.x, pos.y + r + 6f * invScale), strokeWidth = 2f * invScale)
}
