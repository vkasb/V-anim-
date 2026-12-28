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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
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
import com.example.studio.rigforge.model.VehicleProject
import com.example.studio.rigforge.model.WheelStyle
import com.example.studio.rigforge.rig.VehicleRenderer.drawProceduralBodyPlaceholder
import com.example.studio.rigforge.rig.VehicleRenderer.drawProceduralRotor
import com.example.studio.rigforge.rig.VehicleRenderer.drawProceduralWheel
import com.example.studio.rigforge.ui.CanvasBackground
import com.example.studio.rigforge.ui.VehicleTab
import com.example.studio.rigforge.ui.theme.BoneCyan
import com.example.studio.rigforge.ui.theme.PartAmber
import com.example.studio.rigforge.ui.theme.StudioObsidian
import kotlin.math.roundToInt

@Composable
fun VehicleCanvas(
    vehicle: VehicleProject,
    activeTab: VehicleTab,
    selectedWheelId: String?,
    spinEnabled: Boolean,
    driveSpeed: Float,
    showVisuals: Boolean,
    cameraResetToken: Int,
    canvasBackground: CanvasBackground = CanvasBackground.CheckerDark,
    assetStore: AssetStore,
    onSelectWheel: (String) -> Unit,
    onMoveWheel: (id: String, xNorm: Float, yNorm: Float) -> Unit,
    onMoveRotor: (xNorm: Float, yNorm: Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var timeSec by remember { mutableFloatStateOf(0f) }
    var bodyRect by remember { mutableStateOf(Rect.Zero) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(cameraResetToken) {
        zoom = 1f
        panOffset = Offset.Zero
    }

    LaunchedEffect(spinEnabled, driveSpeed) {
        if (!spinEnabled) return@LaunchedEffect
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

    val curVehicle by rememberUpdatedState(vehicle)
    val curTab by rememberUpdatedState(activeTab)
    val curWheelId by rememberUpdatedState(selectedWheelId)
    val curOnSelectWheel by rememberUpdatedState(onSelectWheel)
    val curOnMoveWheel by rememberUpdatedState(onMoveWheel)
    val curOnMoveRotor by rememberUpdatedState(onMoveRotor)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioObsidian)
            .onSizeChanged { canvasSize = it }
            .testTag("vehicle_canvas")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val firstDown = awaitFirstDown(requireUnconsumed = false)
                    val startScreen = firstDown.position
                    val slop = viewConfiguration.touchSlop
                    var didDrag = false
                    var isMultiTouch = false
                    val center = Offset(canvasSize.width * 0.5f, canvasSize.height * 0.5f)

                    while (true) {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.filter { it.pressed }
                        if (pressed.isEmpty()) break

                        if (pressed.size >= 2) {
                            isMultiTouch = true
                            didDrag = true
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val centroid = event.calculateCentroid(useCurrent = true)
                            if (zoomChange != 1f || panChange != Offset.Zero) {
                                val oldZoom = zoom
                                val newZoom = (oldZoom * zoomChange).coerceIn(0.4f, 4.0f)
                                val factor = newZoom / oldZoom
                                val rel = centroid - center - panOffset
                                panOffset = panOffset + panChange + rel * (1f - factor)
                                zoom = newZoom
                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                            }
                        } else if (!isMultiTouch) {
                            val change = pressed.first()
                            val delta = change.position - change.previousPosition
                            if (!didDrag && (change.position - startScreen).getDistance() > slop) {
                                didDrag = true
                            }
                            if (didDrag && delta != Offset.Zero && bodyRect.width > 1f && bodyRect.height > 1f) {
                                change.consume()
                                val worldDelta = delta / zoom
                                val dxNorm = worldDelta.x / bodyRect.width
                                val dyNorm = worldDelta.y / bodyRect.height
                                if (curTab == VehicleTab.ROTOR) {
                                    curOnMoveRotor(
                                        (curVehicle.rotorXNorm + dxNorm).coerceIn(0f, 1f),
                                        (curVehicle.rotorYNorm + dyNorm).coerceIn(0f, 1f),
                                    )
                                } else {
                                    val wId = curWheelId ?: curVehicle.wheels.firstOrNull()?.id
                                    val w = curVehicle.wheels.firstOrNull { it.id == wId }
                                    if (w != null) {
                                        curOnMoveWheel(
                                            w.id,
                                            (w.xNorm + dxNorm).coerceIn(0f, 1f),
                                            (w.yNorm + dyNorm).coerceIn(0f, 1f),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (!didDrag && !isMultiTouch && !bodyRect.isEmpty) {
                        val worldPos = (startScreen - center - panOffset) / zoom + center
                        val hitWheel = curVehicle.wheels.minByOrNull { w ->
                            val c = Offset(
                                bodyRect.left + w.xNorm * bodyRect.width,
                                bodyRect.top + w.yNorm * bodyRect.height,
                            )
                            (worldPos - c).getDistance()
                        }
                        if (hitWheel != null) {
                            val c = Offset(
                                bodyRect.left + hitWheel.xNorm * bodyRect.width,
                                bodyRect.top + hitWheel.yNorm * bodyRect.height,
                            )
                            val r = hitWheel.radiusNorm * bodyRect.height
                            if ((worldPos - c).getDistance() <= maxOf(r * 1.4f, 44f / zoom)) {
                                curOnSelectWheel(hitWheel.id)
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
            val bodyImg = assetStore.loadImageBitmap(vehicle.bodyAssetId)
            val maxW = size.width * 0.72f
            val maxH = size.height * 0.52f
            val (bw, bh) = if (bodyImg != null && bodyImg.height > 0) {
                val aspect = bodyImg.width.toFloat() / bodyImg.height.toFloat()
                if (maxW / maxH > aspect) (maxH * aspect) to maxH else maxW to (maxW / aspect)
            } else {
                maxW to (maxW * 0.44f).coerceAtMost(maxH)
            }
            val origin = Offset((size.width - bw) * 0.5f, (size.height - bh) * 0.56f)
            bodyRect = Rect(origin, Size(bw, bh))

            withTransform({
                translate(left = center.x + panOffset.x, top = center.y + panOffset.y)
                scale(scaleX = zoom, scaleY = zoom, pivot = Offset.Zero)
                translate(left = -center.x, top = -center.y)
            }) {
                val roadY = origin.y + bh * 0.99f
                drawLine(BoneCyan.copy(alpha = 0.25f), Offset(0f, roadY), Offset(size.width, roadY), strokeWidth = 2f / zoom)
                drawOval(
                    color = Color.Black.copy(alpha = 0.35f),
                    topLeft = Offset(origin.x + bw * 0.06f, roadY - bh * 0.06f),
                    size = Size(bw * 0.88f, bh * 0.12f),
                )

                val wheelAngleBase = timeSec * driveSpeed * 220f

                if (showVisuals) {
                    vehicle.wheels.filter { !it.inFrontOfBody }.forEach { w ->
                        val c = Offset(origin.x + w.xNorm * bw, origin.y + w.yNorm * bh)
                        val rad = w.radiusNorm * bh
                        val img = if (w.style == WheelStyle.CUSTOM_PNG) assetStore.loadImageBitmap(w.customImageAssetId) else null
                        drawSingleWheel(c, rad, w.style, wheelAngleBase * w.spinMultiplier, img, w.id == selectedWheelId, 1f / zoom)
                    }

                    if (bodyImg != null) {
                        drawImage(
                            image = bodyImg,
                            dstOffset = IntOffset(origin.x.roundToInt(), origin.y.roundToInt()),
                            dstSize = IntSize(bw.roundToInt().coerceAtLeast(1), bh.roundToInt().coerceAtLeast(1)),
                        )
                    } else {
                        drawProceduralBodyPlaceholder(Size(bw, bh), origin)
                    }

                    vehicle.wheels.filter { it.inFrontOfBody }.forEach { w ->
                        val c = Offset(origin.x + w.xNorm * bw, origin.y + w.yNorm * bh)
                        val rad = w.radiusNorm * bh
                        val img = if (w.style == WheelStyle.CUSTOM_PNG) assetStore.loadImageBitmap(w.customImageAssetId) else null
                        drawSingleWheel(c, rad, w.style, wheelAngleBase * w.spinMultiplier, img, w.id == selectedWheelId, 1f / zoom)
                    }
                } else {
                    vehicle.wheels.forEach { w ->
                        val c = Offset(origin.x + w.xNorm * bw, origin.y + w.yNorm * bh)
                        val rad = w.radiusNorm * bh
                        drawCircle(
                            color = if (w.id == selectedWheelId) PartAmber else BoneCyan.copy(alpha = 0.6f),
                            radius = rad,
                            center = c,
                            style = Stroke(2f / zoom),
                        )
                    }
                }

                val rotorImg = assetStore.loadImageBitmap(vehicle.rotorAssetId)
                if (rotorImg != null || vehicle.rotorSpinSpeed != 0f || activeTab == VehicleTab.ROTOR) {
                    val rCenter = Offset(origin.x + vehicle.rotorXNorm * bw, origin.y + vehicle.rotorYNorm * bh)
                    val rRadius = bh * 0.38f * vehicle.rotorScale
                    val rAngle = timeSec * vehicle.rotorSpinSpeed * 120f
                    if (showVisuals) {
                        if (rotorImg != null && rotorImg.height > 0) {
                            val aspect = rotorImg.width.toFloat() / rotorImg.height.toFloat()
                            val rh = rRadius * 0.8f
                            val rw = rh * aspect
                            withTransform({ rotate(rAngle, rCenter) }) {
                                drawImage(
                                    image = rotorImg,
                                    dstOffset = IntOffset((rCenter.x - rw * 0.5f).roundToInt(), (rCenter.y - rh * 0.5f).roundToInt()),
                                    dstSize = IntSize(rw.roundToInt().coerceAtLeast(1), rh.roundToInt().coerceAtLeast(1)),
                                )
                            }
                        } else {
                            drawProceduralRotor(rCenter, rRadius, rAngle)
                        }
                    }
                    if (activeTab == VehicleTab.ROTOR) {
                        drawCircle(BoneCyan, 10f / zoom, rCenter, style = Stroke(2.2f / zoom))
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawSingleWheel(
    center: Offset,
    radius: Float,
    style: WheelStyle,
    angleDeg: Float,
    customBitmap: ImageBitmap?,
    isSelected: Boolean,
    invScale: Float,
) {
    if (customBitmap != null) {
        withTransform({ rotate(angleDeg, center) }) {
            val d = (radius * 2f).roundToInt().coerceAtLeast(1)
            drawImage(
                image = customBitmap,
                dstOffset = IntOffset((center.x - radius).roundToInt(), (center.y - radius).roundToInt()),
                dstSize = IntSize(d, d),
            )
        }
    } else {
        drawProceduralWheel(center, radius, style, angleDeg)
    }
    if (isSelected) {
        drawCircle(PartAmber, radius + 4f * invScale, center, style = Stroke(2.5f * invScale))
    }
}
