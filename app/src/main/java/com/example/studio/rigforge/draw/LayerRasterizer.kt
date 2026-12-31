package com.example.studio.rigforge.draw

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import java.util.ArrayDeque
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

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
        val paint = if (action.isEraser) {
            eraserPaint.also { it.strokeWidth = action.strokeWidthPx.coerceAtLeast(1f) }
        } else {
            strokePaint.also {
                it.color = action.argb
                it.strokeWidth = action.strokeWidthPx.coerceAtLeast(1f)
            }
        }
        if (action.points.size == 1) {
            val pt = action.points.first()
            if (action.isEraser) {
                val p = Paint(eraserPaint).apply { style = Paint.Style.FILL }
                canvas.drawCircle(pt.x, pt.y, action.strokeWidthPx * 0.5f, p)
            } else {
                fillPaint.color = action.argb
                canvas.drawCircle(pt.x, pt.y, action.strokeWidthPx * 0.5f, fillPaint)
            }
            return
        }
        val path = Path()
        val p0 = action.points.first()
        path.moveTo(p0.x, p0.y)
        for (i in 1 until action.points.size) {
            val prev = action.points[i - 1]
            val curr = action.points[i]
            val midX = (prev.x + curr.x) * 0.5f
            val midY = (prev.y + curr.y) * 0.5f
            path.quadTo(prev.x, prev.y, midX, midY)
        }
        val last = action.points.last()
        path.lineTo(last.x, last.y)
        canvas.drawPath(path, paint)
    }

    private fun drawShape(
        canvas: Canvas,
        action: DrawAction.Shape,
        strokePaint: Paint,
        fillPaint: Paint,
    ) {
        val paint = if (action.filled && action.tool != DrawTool.LINE) {
            fillPaint.also { it.color = action.argb }
        } else {
            strokePaint.also {
                it.color = action.argb
                it.strokeWidth = action.strokeWidthPx.coerceAtLeast(1f)
            }
        }
        val left = min(action.start.x, action.end.x)
        val top = min(action.start.y, action.end.y)
        val right = max(action.start.x, action.end.x)
        val bottom = max(action.start.y, action.end.y)
        when (action.tool) {
            DrawTool.LINE -> {
                strokePaint.color = action.argb
                strokePaint.strokeWidth = action.strokeWidthPx.coerceAtLeast(1f)
                canvas.drawLine(action.start.x, action.start.y, action.end.x, action.end.y, strokePaint)
            }
            DrawTool.RECT -> canvas.drawRect(left, top, right, bottom, paint)
            DrawTool.OVAL -> canvas.drawOval(RectF(left, top, right, bottom), paint)
            DrawTool.CIRCLE -> {
                val radius = hypot(action.end.x - action.start.x, action.end.y - action.start.y)
                canvas.drawCircle(action.start.x, action.start.y, radius, paint)
            }
            else -> Unit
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
