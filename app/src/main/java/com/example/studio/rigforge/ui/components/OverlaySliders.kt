package com.example.studio.rigforge.ui.components
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studio.rigforge.ui.theme.StudioObsidian
import com.example.studio.rigforge.ui.theme.StudioOutline
import com.example.studio.rigforge.ui.theme.StudioSurface
import com.example.studio.rigforge.ui.theme.StudioTextPrimary

/**
 * Horizontal precision X slider overlaid at the top edge of the canvas.
 * Range: [-1f..1f] where 0f is center (+0).
 */
@Composable
fun CanvasOverlayXSlider(
    value: Float,
    readout: String,
    accent: Color,
    onValueChange: (Float) -> Unit,
    onDragStart: () -> Unit = {},
    onDragEnd: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val curOnChange by rememberUpdatedState(onValueChange)
    val curOnStart by rememberUpdatedState(onDragStart)
    val curOnEnd by rememberUpdatedState(onDragEnd)
    val clamped = value.coerceIn(-1f, 1f)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = StudioSurface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, StudioOutline.copy(alpha = 0.9f)),
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .testTag("overlay_x_slider"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "X",
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                fontWeight = FontWeight.Bold,
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            curOnStart()
                            try {
                                val pad = 12f
                                val trackW = (size.width - pad * 2f).coerceAtLeast(1f)
                                fun emit(x: Float) {
                                    val frac = ((x - pad) / trackW).coerceIn(0f, 1f)
                                    curOnChange(frac * 2f - 1f)
                                }
                                emit(down.position.x)
                                down.consume()
                                while (true) {
                                    val ev = awaitPointerEvent()
                                    val ch = ev.changes.firstOrNull { it.pressed } ?: break
                                    if (ch.positionChanged()) {
                                        emit(ch.position.x)
                                        ch.consume()
                                    }
                                }
                            } finally {
                                curOnEnd()
                            }
                        }
                    },
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pad = 12f
                    val trackW = (size.width - pad * 2f).coerceAtLeast(1f)
                    val cy = size.height * 0.5f
                    val cx = pad + trackW * 0.5f
                    val thumbX = pad + trackW * ((clamped + 1f) * 0.5f)
                    val trackH = 4.dp.toPx()

                    drawRoundRect(
                        color = StudioOutline,
                        topLeft = Offset(pad, cy - trackH * 0.5f),
                        size = Size(trackW, trackH),
                        cornerRadius = CornerRadius(trackH * 0.5f, trackH * 0.5f),
                    )
                    val startX = minOf(cx, thumbX)
                    val endX = maxOf(cx, thumbX)
                    if (endX - startX > 1f) {
                        drawRoundRect(
                            color = accent,
                            topLeft = Offset(startX, cy - trackH * 0.5f),
                            size = Size(endX - startX, trackH),
                            cornerRadius = CornerRadius(trackH * 0.5f, trackH * 0.5f),
                        )
                    }
                    // Zero tick
                    drawLine(
                        color = StudioTextPrimary.copy(alpha = 0.45f),
                        start = Offset(cx, cy - 8.dp.toPx()),
                        end = Offset(cx, cy + 8.dp.toPx()),
                        strokeWidth = 1.5.dp.toPx(),
                    )
                    // Thumb
                    drawCircle(accent.copy(alpha = 0.28f), 11.dp.toPx(), Offset(thumbX, cy))
                    drawCircle(StudioObsidian, 7.dp.toPx(), Offset(thumbX, cy))
                    drawCircle(accent, 5.dp.toPx(), Offset(thumbX, cy))
                }
            }
            Text(
                text = readout,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = StudioTextPrimary,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.End,
                modifier = Modifier.widthIn(min = 30.dp),
            )
        }
    }
}

/**
 * Vertical precision Y slider overlaid along the right edge of the canvas.
 * Range: [-1f..1f] where -1f is top (up), 0f is center (+0), +1f is bottom (down).
 */
@Composable
fun CanvasOverlayYSlider(
    value: Float,
    readout: String,
    accent: Color,
    onValueChange: (Float) -> Unit,
    onDragStart: () -> Unit = {},
    onDragEnd: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val curOnChange by rememberUpdatedState(onValueChange)
    val curOnStart by rememberUpdatedState(onDragStart)
    val curOnEnd by rememberUpdatedState(onDragEnd)
    val clamped = value.coerceIn(-1f, 1f)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = StudioSurface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, StudioOutline.copy(alpha = 0.9f)),
        modifier = modifier
            .width(38.dp)
            .fillMaxHeight()
            .testTag("overlay_y_slider"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "Y",
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                fontWeight = FontWeight.Bold,
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .width(38.dp)
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            curOnStart()
                            try {
                                val pad = 12f
                                val trackH = (size.height - pad * 2f).coerceAtLeast(1f)
                                fun emit(y: Float) {
                                    val frac = ((y - pad) / trackH).coerceIn(0f, 1f)
                                    curOnChange(frac * 2f - 1f)
                                }
                                emit(down.position.y)
                                down.consume()
                                while (true) {
                                    val ev = awaitPointerEvent()
                                    val ch = ev.changes.firstOrNull { it.pressed } ?: break
                                    if (ch.positionChanged()) {
                                        emit(ch.position.y)
                                        ch.consume()
                                    }
                                }
                            } finally {
                                curOnEnd()
                            }
                        }
                    },
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pad = 12f
                    val trackH = (size.height - pad * 2f).coerceAtLeast(1f)
                    val cx = size.width * 0.5f
                    val cy = pad + trackH * 0.5f
                    val thumbY = pad + trackH * ((clamped + 1f) * 0.5f)
                    val trackW = 4.dp.toPx()

                    drawRoundRect(
                        color = StudioOutline,
                        topLeft = Offset(cx - trackW * 0.5f, pad),
                        size = Size(trackW, trackH),
                        cornerRadius = CornerRadius(trackW * 0.5f, trackW * 0.5f),
                    )
                    val startY = minOf(cy, thumbY)
                    val endY = maxOf(cy, thumbY)
                    if (endY - startY > 1f) {
                        drawRoundRect(
                            color = accent,
                            topLeft = Offset(cx - trackW * 0.5f, startY),
                            size = Size(trackW, endY - startY),
                            cornerRadius = CornerRadius(trackW * 0.5f, trackW * 0.5f),
                        )
                    }
                    // Zero tick
                    drawLine(
                        color = StudioTextPrimary.copy(alpha = 0.45f),
                        start = Offset(cx - 8.dp.toPx(), cy),
                        end = Offset(cx + 8.dp.toPx(), cy),
                        strokeWidth = 1.5.dp.toPx(),
                    )
                    // Thumb
                    drawCircle(accent.copy(alpha = 0.28f), 11.dp.toPx(), Offset(cx, thumbY))
                    drawCircle(StudioObsidian, 7.dp.toPx(), Offset(cx, thumbY))
                    drawCircle(accent, 5.dp.toPx(), Offset(cx, thumbY))
                }
            }
            Text(
                text = readout,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = StudioTextPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}
