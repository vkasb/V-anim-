package com.example.studio.rigforge.ui.components
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.studio.rigforge.ui.CanvasBackground
import com.example.studio.rigforge.ui.theme.BoneCyan
import com.example.studio.rigforge.ui.theme.StudioObsidian
import com.example.studio.rigforge.ui.theme.StudioOutline
import com.example.studio.rigforge.ui.theme.StudioSurface
import com.example.studio.rigforge.ui.theme.StudioSurfaceHigh
import com.example.studio.rigforge.ui.theme.StudioTextPrimary
import com.example.studio.rigforge.ui.theme.StudioTextSecondary
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private val presetBackgrounds: List<Pair<String, CanvasBackground>> = listOf(
    "Dark Grid" to CanvasBackground.CheckerDark,
    "Light Grid" to CanvasBackground.CheckerLight,
    "Black" to CanvasBackground.Solid(0xFF000000L),
    "Slate" to CanvasBackground.Solid(0xFF1E293BL),
    "Navy" to CanvasBackground.Solid(0xFF0F2942L),
    "Grey" to CanvasBackground.Solid(0xFF6B7280L),
    "White" to CanvasBackground.Solid(0xFFFFFFFFL),
    "Green" to CanvasBackground.Solid(0xFF00B140L),
    "Blue" to CanvasBackground.Solid(0xFF0047ABL),
    "Cream" to CanvasBackground.Solid(0xFFFEF3C7L),
)

@Composable
fun BackgroundColorDialog(
    current: CanvasBackground,
    onSelect: (CanvasBackground) -> Unit,
    onDismiss: () -> Unit,
) {
    val initialHsv = remember {
        val hsv = FloatArray(3)
        val initialArgb = when (current) {
            is CanvasBackground.Solid -> Color(current.colorHex).toArgb()
            CanvasBackground.CheckerLight -> Color(0xFFD1D5DBL).toArgb()
            CanvasBackground.CheckerDark -> Color(0xFF1E293BL).toArgb()
        }
        AndroidColor.colorToHSV(initialArgb, hsv)
        hsv
    }
    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var sat by remember { mutableFloatStateOf(initialHsv[1]) }
    var brightness by remember { mutableFloatStateOf(initialHsv[2].coerceAtLeast(0.15f)) }

    val wheelColor = Color(AndroidColor.HSVToColor(floatArrayOf(hue, sat, brightness)))
    val wheelHex = wheelColor.toArgb().toLong() and 0xFFFFFFFFL

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = StudioSurface,
            border = BorderStroke(1.dp, StudioOutline),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("background_color_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Background Color",
                    style = MaterialTheme.typography.titleMedium,
                    color = StudioTextPrimary,
                    fontWeight = FontWeight.Bold,
                )

                // Preset swatches (2 clean rows of 5)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    presetBackgrounds.chunked(5).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            rowItems.forEach { (label, bg) ->
                                val selected = current == bg
                                PresetBgCircle(
                                    label = label,
                                    background = bg,
                                    selected = selected,
                                    onClick = {
                                        onSelect(bg)
                                        if (bg is CanvasBackground.Solid) {
                                            val hsv = FloatArray(3)
                                            AndroidColor.colorToHSV(Color(bg.colorHex).toArgb(), hsv)
                                            hue = hsv[0]
                                            sat = hsv[1]
                                            brightness = hsv[2]
                                        }
                                    },
                                )
                            }
                        }
                    }
                }

                // Custom HSV Color Wheel
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .aspectRatio(1f)
                        .testTag("custom_color_wheel")
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val r = (minOf(size.width, size.height) * 0.5f).coerceAtLeast(1f)
                                val c = Offset(size.width * 0.5f, size.height * 0.5f)
                                fun pick(pt: Offset) {
                                    val dx = pt.x - c.x
                                    val dy = pt.y - c.y
                                    val dist = sqrt(dx * dx + dy * dy)
                                    val angleDeg = ((Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 360.0) % 360.0).toFloat()
                                    hue = angleDeg
                                    sat = (dist / r).coerceIn(0f, 1f)
                                    val picked = Color(AndroidColor.HSVToColor(floatArrayOf(hue, sat, brightness)))
                                    onSelect(CanvasBackground.Solid(picked.toArgb().toLong() and 0xFFFFFFFFL))
                                }
                                pick(down.position)
                                down.consume()
                                while (true) {
                                    val ev = awaitPointerEvent()
                                    val ch = ev.changes.firstOrNull { it.pressed } ?: break
                                    if (ch.positionChanged()) {
                                        pick(ch.position)
                                        ch.consume()
                                    }
                                }
                            }
                        },
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val radius = minOf(size.width, size.height) * 0.5f
                        val center = Offset(size.width * 0.5f, size.height * 0.5f)
                        val hueStops = listOf(
                            Color.Red,
                            Color.Yellow,
                            Color.Green,
                            Color.Cyan,
                            Color.Blue,
                            Color.Magenta,
                            Color.Red,
                        )
                        drawCircle(
                            brush = Brush.sweepGradient(hueStops, center),
                            radius = radius,
                            center = center,
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White, Color.Transparent),
                                center = center,
                                radius = radius,
                            ),
                            radius = radius,
                            center = center,
                        )
                        if (brightness < 1f) {
                            drawCircle(
                                color = Color.Black.copy(alpha = (1f - brightness).coerceIn(0f, 0.92f)),
                                radius = radius,
                                center = center,
                            )
                        }
                        drawCircle(
                            color = StudioOutline,
                            radius = radius,
                            center = center,
                            style = Stroke(1.5.dp.toPx()),
                        )

                        // Active thumb indicator
                        val rad = hue * (PI / 180.0)
                        val tx = center.x + cos(rad).toFloat() * sat * radius
                        val ty = center.y + sin(rad).toFloat() * sat * radius
                        drawCircle(Color.Black.copy(alpha = 0.65f), 11.dp.toPx(), Offset(tx, ty))
                        drawCircle(Color.White, 9.dp.toPx(), Offset(tx, ty), style = Stroke(2.5.dp.toPx()))
                        drawCircle(wheelColor, 6.dp.toPx(), Offset(tx, ty))
                    }
                }

                // Brightness slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(wheelColor)
                            .border(1.5.dp, Color.White, CircleShape),
                    )
                    Slider(
                        value = brightness,
                        onValueChange = { v ->
                            brightness = v
                            val picked = Color(AndroidColor.HSVToColor(floatArrayOf(hue, sat, brightness)))
                            onSelect(CanvasBackground.Solid(picked.toArgb().toLong() and 0xFFFFFFFFL))
                        },
                        valueRange = 0.05f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = BoneCyan,
                            activeTrackColor = BoneCyan,
                            inactiveTrackColor = StudioSurfaceHigh,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "#${(wheelHex and 0xFFFFFFL).toString(16).padStart(6, '0').uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioTextSecondary,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = StudioTextSecondary)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSelect(CanvasBackground.Solid(wheelHex))
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BoneCyan, contentColor = StudioObsidian),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("apply_bg_color_button"),
                    ) {
                        Text("Apply")
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetBgCircle(
    label: String,
    background: CanvasBackground,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("bg_preset_${label.lowercase().replace(" ", "_")}"),
    ) {
        Canvas(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .border(
                    width = if (selected) 2.5.dp else 1.2.dp,
                    color = if (selected) BoneCyan else StudioOutline,
                    shape = CircleShape,
                ),
        ) {
            when (background) {
                CanvasBackground.CheckerDark -> drawCheckerboard(Color(0xFF151921), Color(0xFF212734), 9.dp.toPx())
                CanvasBackground.CheckerLight -> drawCheckerboard(Color(0xFFE5E7EB), Color(0xFFFFFFFF), 9.dp.toPx())
                is CanvasBackground.Solid -> drawRect(Color(background.colorHex))
            }
        }
    }
}

internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCheckerboard(
    dark: Color,
    light: Color,
    tilePx: Float,
) {
    drawRect(dark)
    val cols = (size.width / tilePx).toInt() + 1
    val rows = (size.height / tilePx).toInt() + 1
    for (r in 0..rows) {
        for (c in 0..cols) {
            if ((r + c) % 2 == 0) {
                drawRect(
                    color = light,
                    topLeft = Offset(c * tilePx, r * tilePx),
                    size = androidx.compose.ui.geometry.Size(tilePx, tilePx),
                )
            }
        }
    }
}
