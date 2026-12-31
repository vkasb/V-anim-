package com.example.studio.rigforge.draw

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studio.rigforge.ui.theme.BoneCyan
import com.example.studio.rigforge.ui.theme.StudioObsidian
import com.example.studio.rigforge.ui.theme.StudioOutline
import com.example.studio.rigforge.ui.theme.StudioSurface
import com.example.studio.rigforge.ui.theme.StudioSurfaceElevated
import com.example.studio.rigforge.ui.theme.StudioTextPrimary
import com.example.studio.rigforge.ui.theme.StudioTextSecondary
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val StudioAccent get() = BoneCyan
private val StudioBorder get() = StudioOutline
private val StudioPanel get() = StudioSurface
private val StudioPanelHigh get() = StudioSurfaceElevated

enum class ColorTargetMode(val label: String) {
    FILL("Fill"),
    OUTLINE("Outline"),
}

/**
 * Circular HSV Color Wheel + Brightness + Checkerboard Alpha + HEX code (#RRGGBB / #AARRGGBB).
 *
 * Fixes the muddy-color bug where tapping bright hues on a V=1 spectrum pad kept a near-black
 * value (e.g. from #111827). Tapping the wheel automatically lifts near-black value to full
 * brightness (1f) so the selected color matches what the user sees on the wheel.
 */
@Composable
fun HexColorPickerPanel(
    selectedArgb: Int,
    recentColors: List<Int>,
    onColorSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showFillOutlineTabs: Boolean = false,
    activeTargetMode: ColorTargetMode = ColorTargetMode.FILL,
    onTargetModeChange: ((ColorTargetMode) -> Unit)? = null,
    fillArgb: Int = selectedArgb,
    outlineArgb: Int = 0xFF111827.toInt(),
    outlineWidthPx: Float = 4f,
    onOutlineWidthChange: ((Float) -> Unit)? = null,
    onApplyDismiss: (() -> Unit)? = null,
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
        hue = ((h % 360f) + 360f) % 360f
        sat = s.coerceIn(0f, 1f)
        value = v.coerceIn(0f, 1f)
        alpha = a.coerceIn(0f, 1f)
        val argb = ColorHexUtil.hsvToArgb(hue, sat, value, alpha)
        hexInput = ColorHexUtil.formatHex(argb, includeAlpha = alpha < 0.99f)
        hexError = null
        onColorSelected(argb)
    }

    fun pickFromWheel(x: Float, y: Float, w: Float, h: Float) {
        val cx = w * 0.5f
        val cy = h * 0.5f
        val radius = (minOf(w, h) * 0.5f).coerceAtLeast(1f)
        val dx = x - cx
        val dy = y - cy
        val dist = hypot(dx, dy)
        val angleDeg = ((atan2(dy, dx) * 180.0 / PI).toFloat() + 360f) % 360f
        val s = (dist / radius).coerceIn(0f, 1f)
        // Crucial bug fix: lift dark value when selecting a chromatic color from the wheel
        // so bright red/blue never comes out muddy brown/black.
        val nextValue = if (value < 0.35f) 1f else value
        emitHsv(h = angleDeg, s = s, v = nextValue)
    }

    val fullBrightHueColor = remember(hue, sat) {
        ColorHexUtil.argbToComposeColor(ColorHexUtil.hsvToArgb(hue, sat, 1f, 1f))
    }

    Surface(
        color = StudioPanel,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, StudioBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Optional Fill vs Outline Mode Selector
            if (showFillOutlineTabs && onTargetModeChange != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ColorTargetChip(
                        label = "Fill",
                        swatchArgb = fillArgb,
                        selected = activeTargetMode == ColorTargetMode.FILL,
                        onClick = { onTargetModeChange(ColorTargetMode.FILL) },
                        testTag = "color_target_fill",
                        modifier = Modifier.weight(1f),
                    )
                    ColorTargetChip(
                        label = "Outline",
                        swatchArgb = outlineArgb,
                        selected = activeTargetMode == ColorTargetMode.OUTLINE,
                        onClick = { onTargetModeChange(ColorTargetMode.OUTLINE) },
                        testTag = "color_target_outline",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Circular Rainbow HSV Color Wheel
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .size(164.dp)
                        .clip(CircleShape)
                        .border(2.dp, StudioBorder, CircleShape)
                        .pointerInput(Unit) {
                            detectTapGestures { pos ->
                                pickFromWheel(pos.x, pos.y, size.width.toFloat(), size.height.toFloat())
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                pickFromWheel(change.position.x, change.position.y, size.width.toFloat(), size.height.toFloat())
                            }
                        }
                        .testTag("color_spectrum_pad"),
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val center = Offset(size.width * 0.5f, size.height * 0.5f)
                        val radius = size.minDimension * 0.5f
                        val hueStops = listOf(
                            Color(0xFFFF0000),
                            Color(0xFFFFFF00),
                            Color(0xFF00FF00),
                            Color(0xFF00FFFF),
                            Color(0xFF0000FF),
                            Color(0xFFFF00FF),
                            Color(0xFFFF0000),
                        )
                        drawCircle(
                            brush = Brush.sweepGradient(colors = hueStops, center = center),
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
                        // Subtle brightness veil only when explicitly dimmed below 0.99
                        if (value < 0.99f && value >= 0.35f) {
                            drawCircle(
                                color = Color.Black.copy(alpha = (1f - value) * 0.72f),
                                radius = radius,
                                center = center,
                            )
                        }
                        // Selector reticle
                        val angleRad = hue * (PI / 180.0)
                        val indicatorR = sat * (radius - 6.dp.toPx()).coerceAtLeast(1f)
                        val cx = center.x + (cos(angleRad) * indicatorR).toFloat()
                        val cy = center.y + (sin(angleRad) * indicatorR).toFloat()
                        drawCircle(
                            color = ColorHexUtil.argbToComposeColor(selectedArgb).copy(alpha = 1f),
                            radius = 9.dp.toPx(),
                            center = Offset(cx, cy),
                        )
                        drawCircle(
                            color = Color.Black,
                            radius = 10.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.5.dp.toPx()),
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 8.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }
                }
            }

            // Brightness (Value) gradient bar + slider
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Bright", color = StudioTextSecondary, fontSize = 11.sp)
                    Text("${(value * 100).toInt()}%", color = StudioTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Brush.horizontalGradient(listOf(Color.Black, fullBrightHueColor)))
                            .border(0.5.dp, StudioBorder, RoundedCornerShape(5.dp)),
                    )
                    Slider(
                        value = value,
                        onValueChange = { emitHsv(v = it) },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = Color.Transparent,
                            inactiveTrackColor = Color.Transparent,
                        ),
                        modifier = Modifier.fillMaxWidth().height(32.dp).testTag("color_brightness_slider"),
                    )
                }
            }

            // Alpha (Opacity) checkerboard bar + slider
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Alpha", color = StudioTextSecondary, fontSize = 11.sp)
                    Text("${(alpha * 100).toInt()}%", color = StudioTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .border(0.5.dp, StudioBorder, RoundedCornerShape(5.dp)),
                    ) {
                        val cell = size.height / 2f
                        val cols = (size.width / cell).toInt() + 1
                        for (c in 0..cols) {
                            for (r in 0..1) {
                                drawRect(
                                    color = if ((r + c) % 2 == 0) Color(0xFFD1D5DB) else Color(0xFF9CA3AF),
                                    topLeft = Offset(c * cell, r * cell),
                                    size = Size(cell + 0.5f, cell + 0.5f),
                                )
                            }
                        }
                        drawRect(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, fullBrightHueColor),
                            ),
                        )
                    }
                    Slider(
                        value = alpha,
                        onValueChange = { emitHsv(a = it) },
                        valueRange = 0.05f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = Color.Transparent,
                            inactiveTrackColor = Color.Transparent,
                        ),
                        modifier = Modifier.fillMaxWidth().height(32.dp).testTag("color_alpha_slider"),
                    )
                }
            }

            // Optional Outline Width Slider when in Outline mode
            if (showFillOutlineTabs && activeTargetMode == ColorTargetMode.OUTLINE && onOutlineWidthChange != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Outline", color = StudioTextSecondary, fontSize = 11.sp, modifier = Modifier.width(52.dp))
                    Slider(
                        value = outlineWidthPx.coerceIn(0f, 24f),
                        onValueChange = onOutlineWidthChange,
                        valueRange = 0f..24f,
                        colors = SliderDefaults.colors(thumbColor = StudioAccent, activeTrackColor = StudioAccent),
                        modifier = Modifier.weight(1f).testTag("outline_width_slider"),
                    )
                    Text("${outlineWidthPx.toInt()}px", color = StudioTextPrimary, fontSize = 11.sp, modifier = Modifier.width(34.dp))
                }
            }

            // HEX Code Input + Live Swatch + Copy + Apply
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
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
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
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
                        clipboard.setText(
                            AnnotatedString(ColorHexUtil.formatHex(selectedArgb, includeAlpha = alpha < 0.99f)),
                        )
                    },
                    modifier = Modifier.testTag("hex_copy_button"),
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy HEX code", tint = StudioTextSecondary)
                }
                IconButton(
                    onClick = {
                        val parsed = ColorHexUtil.parseHexOrNull(hexInput, fallbackAlpha = (alpha * 255).toInt())
                        if (parsed != null) {
                            hexError = null
                            onColorSelected(parsed)
                            onApplyDismiss?.invoke()
                        } else {
                            hexError = "Invalid HEX"
                        }
                    },
                    modifier = Modifier.testTag("hex_apply_button"),
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Apply HEX color", tint = StudioAccent)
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
                                .size(26.dp)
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

            // Quick Vibrant Palette
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            ) {
                ColorHexUtil.defaultPalette.forEach { c ->
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(26.dp)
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

            if (onApplyDismiss != null) {
                Button(
                    onClick = onApplyDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = StudioAccent, contentColor = StudioObsidian),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp).testTag("color_wheel_apply_button"),
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Apply Color", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ColorTargetChip(
    label: String,
    swatchArgb: Int,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) StudioAccent.copy(alpha = 0.2f) else StudioPanelHigh,
        border = BorderStroke(1.5.dp, if (selected) StudioAccent else StudioBorder),
        modifier = modifier.height(44.dp).testTag(testTag),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(ColorHexUtil.argbToComposeColor(swatchArgb))
                    .border(1.5.dp, Color.White, CircleShape),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                color = if (selected) StudioAccent else StudioTextPrimary,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}
