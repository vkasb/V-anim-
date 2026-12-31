package com.example.studio.rigforge.draw

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import java.util.ArrayDeque
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Software rasterizer that renders a layer's base bitmap plus ordered [DrawAction]s into a
 * crisp ARGB_8888 bitmap for both live preview and final PNG export into AssetStore.
 */
object LayerRasterizer {

    const val CANVAS_SIZE = 512

    fun render(
        baseBitmap: Bitmap?,
        actions: List<DrawAction>,
        sizePx: Int = CANVAS_SIZE,
    ): Bitmap {
        val out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)

        val lastClearIdx = actions.indexOfLast { it is DrawAction.ClearAll }
        val effectiveActions = if (lastClearIdx >= 0) {
            actions.subList(lastClearIdx + 1, actions.size)
        } else {
            if (baseBitmap != null && !baseBitmap.isRecycled) {
                drawFittedBitmap(canvas, baseBitmap, sizePx)
            }
            actions
        }

        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val eraserPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }

        for (action in effectiveActions) {
            when (action) {
                is DrawAction.ClearAll -> canvas.drawColor(0, PorterDuff.Mode.CLEAR)
                is DrawAction.Stroke -> drawStroke(canvas, action, strokePaint, eraserPaint, fillPaint)
                is DrawAction.Shape -> drawShape(canvas, action, strokePaint, fillPaint)
                is DrawAction.Stamp -> VectorStampCatalog.drawStamp(canvas, action.placed)
                is DrawAction.FloodFill -> floodFillInPlace(
                    bitmap = out,
                    startX = action.x.roundToInt(),
                    startY = action.y.roundToInt(),
                    fillColor = action.argb,
                    tolerance = action.tolerance,
                )
            }
        }
        return out
    }

    private fun drawFittedBitmap(canvas: Canvas, src: Bitmap, sizePx: Int) {
        val scale = min(sizePx.toFloat() / src.width.coerceAtLeast(1), sizePx.toFloat() / src.height.coerceAtLeast(1))
        val drawW = src.width * scale
        val drawH = src.height * scale
        val left = (sizePx - drawW) * 0.5f
        val top = (sizePx - drawH) * 0.5f
        val dst = RectF(left, top, left + drawW, top + drawH)
        canvas.drawBitmap(src, null, dst, Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG))
    }

    private fun drawStroke(
        canvas: Canvas,
        action: DrawAction.Stroke,
        strokePaint: Paint,
        eraserPaint: Paint,
        fillPaint: Paint,
    ) {
        if (action.points.isEmpty()) return
        val w = action.strokeWidthPx.coerceAtLeast(1f)
        val brush = if (action.isEraser && action.brushType != BrushType.ERASER_SOFT) {
            BrushType.ERASER_HARD
        } else {
            action.brushType
        }

        when (brush) {
            BrushType.AIRBRUSH_SPRAY -> {
                val rnd = Random(action.points.size * 31 + action.argb)
                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = ColorHexUtil.applyAlpha(action.argb, 0.42f)
                    style = Paint.Style.FILL
                }
                for (pt in action.points) {
                    val spread = w * 1.1f
                    val dots = (w * 0.9f).toInt().coerceIn(6, 26)
                    repeat(dots) {
                        val angle = rnd.nextFloat() * 2f * PI.toFloat()
                        val r = rnd.nextFloat() * spread
                        val dx = cos(angle) * r
                        val dy = sin(angle) * r
                        canvas.drawCircle(pt.x + dx, pt.y + dy, (0.9f + rnd.nextFloat() * (w * 0.14f)).coerceAtMost(4f), dotPaint)
                    }
                }
                return
            }

            BrushType.SCRATCHED -> {
                val rnd = Random(action.points.size * 17 + action.argb)
                val scPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = action.argb
                    style = Paint.Style.STROKE
                    strokeCap = Paint.Cap.SQUARE
                    strokeWidth = (w * 0.24f).coerceAtLeast(1f)
                }
                for (i in 1 until action.points.size) {
                    val p0 = action.points[i - 1]
                    val p1 = action.points[i]
                    val strands = 4
                    repeat(strands) {
                        val ox = (rnd.nextFloat() - 0.5f) * w * 0.85f
                        val oy = (rnd.nextFloat() - 0.5f) * w * 0.85f
                        scPaint.alpha = (110 + rnd.nextInt(145)).coerceIn(0, 255)
                        canvas.drawLine(p0.x + ox, p0.y + oy, p1.x + ox, p1.y + oy, scPaint)
                    }
                }
                return
            }

            BrushType.CALLIGRAPHY -> {
                val nibPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = action.argb
                    style = Paint.Style.STROKE
                    strokeWidth = (w * 0.35f).coerceAtLeast(1.5f)
                    strokeCap = Paint.Cap.BUTT
                }
                val half = w * 0.45f
                for (i in 1 until action.points.size) {
                    val p0 = action.points[i - 1]
                    val p1 = action.points[i]
                    val nibPath = Path().apply {
                        moveTo(p0.x - half, p0.y + half * 0.5f)
                        lineTo(p0.x + half, p0.y - half * 0.5f)
                        lineTo(p1.x + half, p1.y - half * 0.5f)
                        lineTo(p1.x - half, p1.y + half * 0.5f)
                        close()
                    }
                    fillPaint.color = action.argb
                    canvas.drawPath(nibPath, fillPaint)
                    canvas.drawLine(p0.x, p0.y, p1.x, p1.y, nibPaint)
                }
                return
            }

            BrushType.ERASER_SOFT -> {
                val softEraser = Paint(eraserPaint).apply {
                    strokeWidth = w
                    maskFilter = BlurMaskFilter((w * 0.45f).coerceAtLeast(2f), BlurMaskFilter.Blur.NORMAL)
                }
                drawSmoothPath(canvas, action.points, softEraser)
                return
            }

            BrushType.ERASER_HARD -> {
                eraserPaint.strokeWidth = w
                if (action.points.size == 1) {
                    val pt = action.points.first()
                    val p = Paint(eraserPaint).apply { style = Paint.Style.FILL }
                    canvas.drawCircle(pt.x, pt.y, w * 0.5f, p)
                } else {
                    drawSmoothPath(canvas, action.points, eraserPaint)
                }
                return
            }

            BrushType.PENCIL -> {
                val pencilPaint = Paint(strokePaint).apply {
                    color = ColorHexUtil.applyAlpha(action.argb, 0.72f)
                    strokeWidth = (w * 0.7f).coerceAtLeast(1.2f)
                    pathEffect = null
                }
                drawSmoothPath(canvas, action.points, pencilPaint)
                val grainPaint = Paint(pencilPaint).apply {
                    color = ColorHexUtil.applyAlpha(action.argb, 0.35f)
                    strokeWidth = (w * 0.32f).coerceAtLeast(1f)
                }
                canvas.save()
                canvas.translate(0.9f, -0.7f)
                drawSmoothPath(canvas, action.points, grainPaint)
                canvas.restore()
                return
            }

            BrushType.MARKER -> {
                val markerPaint = Paint(strokePaint).apply {
                    color = ColorHexUtil.applyAlpha(action.argb, 0.55f)
                    strokeWidth = (w * 1.45f).coerceAtLeast(3f)
                    strokeCap = Paint.Cap.SQUARE
                    pathEffect = null
                }
                drawSmoothPath(canvas, action.points, markerPaint)
                return
            }

            BrushType.DASHED -> {
                val dashedPaint = Paint(strokePaint).apply {
                    color = action.argb
                    strokeWidth = w
                    pathEffect = DashPathEffect(floatArrayOf(w * 2.2f, w * 1.6f), 0f)
                }
                drawSmoothPath(canvas, action.points, dashedPaint)
                return
            }

            BrushType.INK_PEN -> {
                strokePaint.color = action.argb
                strokePaint.strokeWidth = w
                strokePaint.pathEffect = null
                if (action.points.size == 1) {
                    val pt = action.points.first()
                    fillPaint.color = action.argb
                    canvas.drawCircle(pt.x, pt.y, w * 0.5f, fillPaint)
                } else {
                    drawSmoothPath(canvas, action.points, strokePaint)
                }
            }
        }
    }

    private fun drawSmoothPath(canvas: Canvas, points: List<DrawPoint>, paint: Paint) {
        if (points.isEmpty()) return
        if (points.size == 1) {
            val pt = points.first()
            canvas.drawPoint(pt.x, pt.y, paint)
            return
        }
        val path = Path()
        val p0 = points.first()
        path.moveTo(p0.x, p0.y)
        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val curr = points[i]
            val midX = (prev.x + curr.x) * 0.5f
            val midY = (prev.y + curr.y) * 0.5f
            path.quadTo(prev.x, prev.y, midX, midY)
        }
        val last = points.last()
        path.lineTo(last.x, last.y)
        canvas.drawPath(path, paint)
    }

    private fun drawShape(
        canvas: Canvas,
        action: DrawAction.Shape,
        strokePaint: Paint,
        fillPaint: Paint,
    ) {
        val left = min(action.start.x, action.end.x)
        val top = min(action.start.y, action.end.y)
        val right = max(action.start.x, action.end.x)
        val bottom = max(action.start.y, action.end.y)
        strokePaint.pathEffect = null

        if (action.tool == DrawTool.LINE) {
            strokePaint.color = action.outlineArgb
            strokePaint.strokeWidth = action.outlineWidthPx.coerceAtLeast(1f)
            canvas.drawLine(action.start.x, action.start.y, action.end.x, action.end.y, strokePaint)
            return
        }

        val path = Path().apply {
            when (action.tool) {
                DrawTool.RECT -> addRect(left, top, right, bottom, Path.Direction.CW)
                DrawTool.OVAL -> addOval(RectF(left, top, right, bottom), Path.Direction.CW)
                DrawTool.CIRCLE -> {
                    val radius = hypot(action.end.x - action.start.x, action.end.y - action.start.y)
                    addCircle(action.start.x, action.start.y, radius, Path.Direction.CW)
                }
                else -> Unit
            }
        }
        if (action.filled) {
            VectorStampCatalog.drawTexturedFillPath(canvas, path, action.fillArgb, action.fillTexture, fillPaint)
        }
        if (action.outlineWidthPx > 0.2f || !action.filled) {
            strokePaint.color = action.outlineArgb
            strokePaint.strokeWidth = action.outlineWidthPx.coerceAtLeast(1f)
            canvas.drawPath(path, strokePaint)
        }
    }

    fun floodFillInPlace(
        bitmap: Bitmap,
        startX: Int,
        startY: Int,
        fillColor: Int,
        tolerance: Int = 28,
    ) {
        val w = bitmap.width
        val h = bitmap.height
        if (startX !in 0 until w || startY !in 0 until h) return
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
        val targetColor = pixels[startY * w + startX]
        if (colorsClose(targetColor, fillColor, 2)) return

        val visited = BooleanArray(w * h)
        val queue = ArrayDeque<Int>()
        val startIdx = startY * w + startX
        queue.add(startIdx)
        visited[startIdx] = true

        while (queue.isNotEmpty()) {
            val idx = queue.removeFirst()
            pixels[idx] = fillColor
            val x = idx % w
            val y = idx / w
            if (x > 0) {
                val n = idx - 1
                if (!visited[n] && colorsClose(pixels[n], targetColor, tolerance)) {
                    visited[n] = true
                    queue.add(n)
                }
            }
            if (x < w - 1) {
                val n = idx + 1
                if (!visited[n] && colorsClose(pixels[n], targetColor, tolerance)) {
                    visited[n] = true
                    queue.add(n)
                }
            }
            if (y > 0) {
                val n = idx - w
                if (!visited[n] && colorsClose(pixels[n], targetColor, tolerance)) {
                    visited[n] = true
                    queue.add(n)
                }
            }
            if (y < h - 1) {
                val n = idx + w
                if (!visited[n] && colorsClose(pixels[n], targetColor, tolerance)) {
                    visited[n] = true
                    queue.add(n)
                }
            }
        }
        bitmap.setPixels(pixels, 0, w, 0, 0, w, h)
    }

    fun samplePixel(bitmap: Bitmap, x: Int, y: Int): Int? {
        if (x !in 0 until bitmap.width || y !in 0 until bitmap.height) return null
        return bitmap.getPixel(x, y)
    }

    private fun colorsClose(c1: Int, c2: Int, tolerance: Int): Boolean {
        val a1 = (c1 ushr 24) and 0xFF
        val a2 = (c2 ushr 24) and 0xFF
        if (abs(a1 - a2) > tolerance) return false
        if (a1 < 12 && a2 < 12) return true
        val r1 = (c1 ushr 16) and 0xFF
        val r2 = (c2 ushr 16) and 0xFF
        val g1 = (c1 ushr 8) and 0xFF
        val g2 = (c2 ushr 8) and 0xFF
        val b1 = c1 and 0xFF
        val b2 = c2 and 0xFF
        return abs(r1 - r2) <= tolerance && abs(g1 - g2) <= tolerance && abs(b1 - b2) <= tolerance
    }
}
