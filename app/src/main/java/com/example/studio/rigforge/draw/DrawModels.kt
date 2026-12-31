package com.example.studio.rigforge.draw

import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class DrawTool(val label: String) {
    BRUSH("Brush"),
    ERASER("Eraser"),
    FILL("Fill"),
    LINE("Line"),
    RECT("Rect"),
    OVAL("Oval"),
    CIRCLE("Circle"),
    EYEDROPPER("Pick"),
}

enum class BrushType(val label: String) {
    INK_PEN("Ink Pen"),
    PENCIL("Pencil"),
    MARKER("Marker"),
    AIRBRUSH_SPRAY("Spray"),
    SCRATCHED("Scratched"),
    CALLIGRAPHY("Calligraphy"),
    DASHED("Dashed"),
    ERASER_HARD("Hard Erase"),
    ERASER_SOFT("Soft Erase"),
}

enum class FillTexture(val label: String) {
    SOLID("Solid"),
    SPRAY("Spray"),
    SCRATCHED("Scratched"),
}

data class DrawPoint(val x: Float, val y: Float)

data class PlacedStamp(
    val instanceId: String = "st_${System.nanoTime()}",
    val stampId: String,
    val centerX: Float = 256f,
    val centerY: Float = 256f,
    val scale: Float = 1f,
    val rotationDeg: Float = 0f,
    val flipH: Boolean = false,
    val fillArgb: Int = 0xFF3B82F6.toInt(),
    val outlineArgb: Int = 0xFF111827.toInt(),
    val outlineWidthPx: Float = 4f,
    val fillTexture: FillTexture = FillTexture.SOLID,
)

sealed class DrawAction {
    data class Stroke(
        val points: List<DrawPoint>,
        val argb: Int,
        val strokeWidthPx: Float,
        val isEraser: Boolean = false,
        val brushType: BrushType = if (isEraser) BrushType.ERASER_HARD else BrushType.INK_PEN,
        val smoothness: Float = 0.6f,
    ) : DrawAction()

    data class Shape(
        val tool: DrawTool,
        val start: DrawPoint,
        val end: DrawPoint,
        val argb: Int,
        val strokeWidthPx: Float,
        val filled: Boolean = false,
        val fillArgb: Int = argb,
        val outlineArgb: Int = argb,
        val outlineWidthPx: Float = strokeWidthPx,
        val fillTexture: FillTexture = FillTexture.SOLID,
    ) : DrawAction()

    data class Stamp(
        val placed: PlacedStamp,
    ) : DrawAction()

    data class FloodFill(
        val x: Float,
        val y: Float,
        val argb: Int,
        val tolerance: Int = 28,
    ) : DrawAction()

    data object ClearAll : DrawAction()
}

/**
 * Pure Kotlin color & HEX utility (unit-testable without Android framework).
 * Supports #RRGGBB, RRGGBB, #AARRGGBB, and AARRGGBB formats.
 */
object ColorHexUtil {

    fun parseHexOrNull(raw: String, fallbackAlpha: Int = 0xFF): Int? {
        val cleaned = raw.trim().removePrefix("#").uppercase()
        if (cleaned.isEmpty()) return null
        if (!cleaned.all { it in '0'..'9' || it in 'A'..'F' }) return null
        return when (cleaned.length) {
            3 -> {
                val r = "${cleaned[0]}${cleaned[0]}".toInt(16)
                val g = "${cleaned[1]}${cleaned[1]}".toInt(16)
                val b = "${cleaned[2]}${cleaned[2]}".toInt(16)
                packArgb(fallbackAlpha.coerceIn(0, 255), r, g, b)
            }
            6 -> {
                val rgb = cleaned.toLong(16).toInt()
                packArgb(fallbackAlpha.coerceIn(0, 255), (rgb shr 16) and 0xFF, (rgb shr 8) and 0xFF, rgb and 0xFF)
            }
            8 -> {
                cleaned.toLong(16).toInt()
            }
            else -> null
        }
    }

    fun formatHex(argb: Int, includeAlpha: Boolean = false): String {
        val a = (argb ushr 24) and 0xFF
        val r = (argb ushr 16) and 0xFF
        val g = (argb ushr 8) and 0xFF
        val b = argb and 0xFF
        return if (includeAlpha || a < 255) {
            String.format("#%02X%02X%02X%02X", a, r, g, b)
        } else {
            String.format("#%02X%02X%02X", r, g, b)
        }
    }

    fun packArgb(a: Int, r: Int, g: Int, b: Int): Int {
        return ((a.coerceIn(0, 255) and 0xFF) shl 24) or
            ((r.coerceIn(0, 255) and 0xFF) shl 16) or
            ((g.coerceIn(0, 255) and 0xFF) shl 8) or
            (b.coerceIn(0, 255) and 0xFF)
    }

    fun argbToComposeColor(argb: Int): Color = Color(
        red = ((argb ushr 16) and 0xFF) / 255f,
        green = ((argb ushr 8) and 0xFF) / 255f,
        blue = (argb and 0xFF) / 255f,
        alpha = ((argb ushr 24) and 0xFF) / 255f,
    )

    /**
     * Converts a touch offset relative to the center of the circular color wheel into an ARGB color.
     * Automatically lifts near-black value (< 0.35f) to 1f so tapping a bright hue on the wheel
     * never returns a muddy/dark color.
     */
    fun pickWheelArgb(
        dx: Float,
        dy: Float,
        radius: Float,
        currentValue: Float,
        alpha: Float = 1f,
    ): Int {
        val safeR = radius.coerceAtLeast(1f)
        val angleDeg = ((atan2(dy, dx) * 180.0 / PI).toFloat() + 360f) % 360f
        val sat = (hypot(dx, dy) / safeR).coerceIn(0f, 1f)
        val liftedValue = if (currentValue < 0.35f) 1f else currentValue.coerceIn(0f, 1f)
        return hsvToArgb(angleDeg, sat, liftedValue, alpha)
    }

    fun hsvToArgb(hue: Float, sat: Float, value: Float, alpha: Float = 1f): Int {
        val h = ((hue % 360f) + 360f) % 360f
        val s = sat.coerceIn(0f, 1f)
        val v = value.coerceIn(0f, 1f)
        val c = v * s
        val x = c * (1f - abs((h / 60f) % 2f - 1f))
        val m = v - c
        val (rp, gp, bp) = when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        return packArgb(
            a = (alpha.coerceIn(0f, 1f) * 255f).roundToInt(),
            r = ((rp + m) * 255f).roundToInt(),
            g = ((gp + m) * 255f).roundToInt(),
            b = ((bp + m) * 255f).roundToInt(),
        )
    }

    /** Returns Triple(hue 0..360, sat 0..1, value 0..1). */
    fun argbToHsv(argb: Int): Triple<Float, Float, Float> {
        val r = ((argb ushr 16) and 0xFF) / 255f
        val g = ((argb ushr 8) and 0xFF) / 255f
        val b = (argb and 0xFF) / 255f
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val delta = maxC - minC
        val hue = when {
            delta <= 1e-5f -> 0f
            maxC == r -> 60f * (((g - b) / delta) % 6f)
            maxC == g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }.let { if (it < 0f) it + 360f else it }
        val sat = if (maxC <= 1e-5f) 0f else delta / maxC
        return Triple(hue, sat, maxC)
    }

    fun applyAlpha(argb: Int, alpha: Float): Int {
        val a = (alpha.coerceIn(0f, 1f) * 255f).roundToInt()
        return (a shl 24) or (argb and 0x00FFFFFF)
    }

    val defaultPalette: List<Int> = listOf(
        0xFF111827.toInt(), // Deep Ink
        0xFFFFFFFF.toInt(), // White
        0xFFE2AB83.toInt(), // Warm Skin
        0xFFC68652.toInt(), // Medium Skin
        0xFF8D5524.toInt(), // Deep Skin
        0xFFEF4444.toInt(), // Red
        0xFFF97316.toInt(), // Orange
        0xFFFACC15.toInt(), // Yellow
        0xFF22C55E.toInt(), // Green
        0xFF06B6D4.toInt(), // Cyan
        0xFF3B82F6.toInt(), // Blue
        0xFF8B5CF6.toInt(), // Purple
        0xFFEC4899.toInt(), // Pink
        0xFF92400E.toInt(), // Brown
        0xFF6B7280.toInt(), // Slate Gray
    )
}
