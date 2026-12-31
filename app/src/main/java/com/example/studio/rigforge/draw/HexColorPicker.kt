package com.example.studio.rigforge.draw

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studio.rigforge.ui.theme.BoneCyan
import com.example.studio.rigforge.ui.theme.StudioOutline
import com.example.studio.rigforge.ui.theme.StudioSurface
import com.example.studio.rigforge.ui.theme.StudioSurfaceElevated
import com.example.studio.rigforge.ui.theme.StudioTextPrimary
import com.example.studio.rigforge.ui.theme.StudioTextSecondary

private val StudioAccent get() = BoneCyan
private val StudioBorder get() = StudioOutline
private val StudioPanel get() = StudioSurface
private val StudioPanelHigh get() = StudioSurfaceElevated

/**
 * Full HSV + Opacity + HEX code color picker panel (#RRGGBB / #AARRGGBB).
 */
@Composable
fun HexColorPickerPanel(
    selectedArgb: Int,
    recentColors: List<Int>,
    onColorSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboardManager.current
    val initialHsv = remember(selectedArgb) { ColorHexUtil.argbToHsv(selectedArgb) }
    var hue by remember { mutableFloatStateOf(initialHsv.first) }
    var sat by remember { mutableFloatStateOf(initialHsv.second) }
    var value by remember { mutableFloatStateOf(initialHsv.third) }
    var alpha by remember { mutableFloatStateOf(((selectedArgb ushr 24) and 0xFF) / 255f) }
    var hexInput by remember { mutableStateOf(ColorHexUtil.formatHex(selectedArgb, includeAlpha = alpha < 0.99f)) }
    var hexError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedArgb) {
        val currentComputed = ColorHexUtil.hsvToArgb(hue, sat, value, alpha)
        if (currentComputed != selectedArgb) {
            val hsv = ColorHexUtil.argbToHsv(selectedArgb)
            hue = hsv.first
            sat = hsv.second
            value = hsv.third
            alpha = ((selectedArgb ushr 24) and 0xFF) / 255f
            hexInput = ColorHexUtil.formatHex(selectedArgb, includeAlpha = alpha < 0.99f)
            hexError = null
        }
    }

    fun emitHsv(h: Float = hue, s: Float = sat, v: Float = value, a: Float = alpha) {
        hue = h.coerceIn(0f, 360f)
        sat = s.coerceIn(0f, 1f)
        value = v.coerceIn(0f, 1f)
        alpha = a.coerceIn(0f, 1f)
        val argb = ColorHexUtil.hsvToArgb(hue, sat, value, alpha)
        hexInput = ColorHexUtil.formatHex(argb, includeAlpha = alpha < 0.99f)
        hexError = null
        onColorSelected(argb)
    }

    Surface(
        color = StudioPanel,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
            .padding(10.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // 2D Saturation / Hue Spectrum Field
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                    .pointerInput(Unit) {
                        detectTapGestures { pos ->
                            val h = (pos.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f) * 360f
                            val s = 1f - (pos.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                            emitHsv(h = h, s = s)
                        }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val h = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f) * 360f
                            val s = 1f - (change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                            emitHsv(h = h, s = s)
                        }
                    }
                    .testTag("color_spectrum_pad"),
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val hueStops = listOf(
                        Color(0xFFFF0000),
                        Color(0xFFFFFF00),
                        Color(0xFF00FF00),
                        Color(0xFF00FFFF),
                        Color(0xFF0000FF),
                        Color(0xFFFF00FF),
                        Color(0xFFFF0000),
                    )
                    drawRect(brush = Brush.horizontalGradient(hueStops))
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.White),
                        ),
                    )
                    val cx = (hue / 360f) * size.width
                    val cy = (1f - sat) * size.height
                    drawCircle(
                        color = Color.Black,
                        radius = 10.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(width = 3.dp.toPx()),
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 8.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx()),
                    )
                }
            }

            // Brightness (Value) Slider
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Bright", color = StudioTextSecondary, fontSize = 11.sp, modifier = Modifier.width(48.dp))
                Slider(
                    value = value,
                    onValueChange = { emitHsv(v = it) },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(thumbColor = StudioAccent, activeTrackColor = StudioAccent),
                    modifier = Modifier.weight(1f).testTag("color_brightness_slider"),
                )
                Text("${(value * 100).toInt()}%", color = StudioTextPrimary, fontSize = 11.sp, modifier = Modifier.width(38.dp))
            }

            // Opacity (Alpha) Slider
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Alpha", color = StudioTextSecondary, fontSize = 11.sp, modifier = Modifier.width(48.dp))
                Slider(
                    value = alpha,
                    onValueChange = { emitHsv(a = it) },
                    valueRange = 0.05f..1f,
                    colors = SliderDefaults.colors(thumbColor = StudioAccent, activeTrackColor = StudioAccent),
                    modifier = Modifier.weight(1f).testTag("color_alpha_slider"),
                )
                Text("${(alpha * 100).toInt()}%", color = StudioTextPrimary, fontSize = 11.sp, modifier = Modifier.width(38.dp))
            }

            // HEX Code Input + Preview Swatch + Apply + Copy
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ColorHexUtil.argbToComposeColor(selectedArgb))
                        .border(1.5.dp, Color.White, RoundedCornerShape(8.dp)),
                )
                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        hexInput = raw.take(9)
                        val parsed = ColorHexUtil.parseHexOrNull(raw, fallbackAlpha = (alpha * 255).toInt())
                        if (parsed != null) {
                            hexError = null
                            val hsv = ColorHexUtil.argbToHsv(parsed)
                            hue = hsv.first
                            sat = hsv.second
                            value = hsv.third
                            alpha = ((parsed ushr 24) and 0xFF) / 255f
                            onColorSelected(parsed)
                        } else if (raw.isNotBlank()) {
                            hexError = "Use #RRGGBB or #AARRGGBB"
                        }
                    },
                    singleLine = true,
                    label = { Text("HEX", fontSize = 10.sp) },
                    isError = hexError != null,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StudioTextPrimary,
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = StudioAccent,
                        unfocusedBorderColor = StudioBorder,
                        focusedLabelColor = StudioAccent,
                        unfocusedLabelColor = StudioTextSecondary,
                    ),
                    modifier = Modifier.weight(1f).testTag("hex_color_input"),
                )
                IconButton(
                    onClick = {
                        val parsed = ColorHexUtil.parseHexOrNull(hexInput, fallbackAlpha = (alpha * 255).toInt())
                        if (parsed != null) {
                            hexError = null
                            onColorSelected(parsed)
                        } else {
                            hexError = "Invalid HEX"
                        }
                    },
                    modifier = Modifier.testTag("hex_apply_button"),
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Apply HEX color", tint = StudioAccent)
                }
                IconButton(
                    onClick = { clipboard.setText(AnnotatedString(ColorHexUtil.formatHex(selectedArgb, includeAlpha = alpha < 0.99f))) },
                    modifier = Modifier.testTag("hex_copy_button"),
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy HEX code", tint = StudioTextSecondary)
                }
            }
            if (hexError != null) {
                Text(hexError ?: "", color = Color(0xFFFF6B6B), fontSize = 10.sp)
            }

            // Recent Colors
            if (recentColors.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                ) {
                    Text("Recent", color = StudioTextSecondary, fontSize = 10.sp)
                    recentColors.distinct().take(10).forEach { c ->
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(ColorHexUtil.argbToComposeColor(c))
                                .border(
                                    width = if (c == selectedArgb) 2.5.dp else 1.dp,
                                    color = if (c == selectedArgb) Color.White else StudioBorder,
                                    shape = CircleShape,
                                )
                                .clickable { onColorSelected(c) },
                        )
                    }
                }
            }

            // Standard Quick Palette
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            ) {
                ColorHexUtil.defaultPalette.forEach { c ->
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(ColorHexUtil.argbToComposeColor(c))
                            .border(
                                width = if (c == selectedArgb) 2.5.dp else 1.dp,
                                color = if (c == selectedArgb) Color.White else StudioPanelHigh,
                                shape = CircleShape,
                            )
                            .clickable { onColorSelected(c) },
                    )
                }
                Spacer(Modifier.width(4.dp))
            }
        }
    }
}
