package com.example.studio.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.studio.model.LiveNatureFx
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders 62 additional realistic, animated daily-life Live Props / Live FX
 * (fire, water, heart/dil, daily appliances, celebration, nature life) in crisp cartoon vector style.
 */
object ExpandedLiveFxRenderer {

  private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeCap = Paint.Cap.ROUND
    strokeJoin = Paint.Join.ROUND
  }
  private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    textAlign = Paint.Align.CENTER
  }

  private fun outline(alpha: Int, w: Float): Paint = strokePaint.apply {
    color = Color.argb(alpha, 18, 22, 32)
    strokeWidth = w.coerceIn(1.5f, 4.5f)
  }

  private fun drawHeartPath(cx: Float, cy: Float, r: Float): Path = Path().apply {
    moveTo(cx, cy + r * 0.85f)
    cubicTo(cx - r * 1.25f, cy + r * 0.10f, cx - r * 1.15f, cy - r * 0.85f, cx, cy - r * 0.30f)
    cubicTo(cx + r * 1.15f, cy - r * 0.85f, cx + r * 1.25f, cy + r * 0.10f, cx, cy + r * 0.85f)
    close()
  }

  private fun drawFlameTongue(
    canvas: Canvas,
    cx: Float,
    baseY: Float,
    halfW: Float,
    height: Float,
    sway: Float,
    alpha: Int,
  ) {
    fillPaint.color = Color.argb(alpha, 239, 68, 68)
    val outer = Path().apply {
      moveTo(cx - halfW, baseY)
      cubicTo(cx - halfW * 1.05f, baseY - height * 0.45f, cx + sway - halfW * 0.3f, baseY - height * 0.85f, cx + sway, baseY - height)
      cubicTo(cx + sway + halfW * 0.3f, baseY - height * 0.85f, cx + halfW * 1.05f, baseY - height * 0.45f, cx + halfW, baseY)
      close()
    }
    canvas.drawPath(outer, fillPaint)
    fillPaint.color = Color.argb(alpha, 250, 204, 21)
    val coreH = height * 0.62f
    val coreW = halfW * 0.56f
    val core = Path().apply {
      moveTo(cx - coreW, baseY)
      cubicTo(cx - coreW, baseY - coreH * 0.45f, cx + sway * 0.6f - coreW * 0.25f, baseY - coreH * 0.85f, cx + sway * 0.6f, baseY - coreH)
      cubicTo(cx + sway * 0.6f + coreW * 0.25f, baseY - coreH * 0.85f, cx + coreW, baseY - coreH * 0.45f, cx + coreW, baseY)
      close()
    }
    canvas.drawPath(core, fillPaint)
  }

  private fun resetPaints() {
    fillPaint.shader = null
    fillPaint.colorFilter = null
    fillPaint.alpha = 255
    strokePaint.shader = null
    strokePaint.colorFilter = null
    strokePaint.alpha = 255
  }

  fun drawExtraLiveFx(
    canvas: Canvas,
    fx: LiveNatureFx,
    s: Float,
    k: Float,
    tSec: Float,
    alpha: Int,
  ) {
    resetPaints()
    val lineW = (s * 0.032f).coerceIn(1.5f, 4f)
    when (fx) {
      // ===== Aag & Pani =====
      LiveNatureFx.CAMPFIRE_WOOD -> {
        fillPaint.shader = RadialGradient(0f, -s * 0.35f, s * 1.15f * k, intArrayOf(Color.argb((alpha * 0.42f).toInt(), 249, 115, 22), Color.TRANSPARENT), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, -s * 0.35f, s * 1.15f * k, fillPaint)
        fillPaint.shader = null
        // Stones ring
        fillPaint.color = Color.argb(alpha, 100, 116, 139)
        for (i in -2..2) {
          canvas.drawCircle(i * s * 0.24f, s * 0.14f, s * 0.11f, fillPaint)
          canvas.drawCircle(i * s * 0.24f, s * 0.14f, s * 0.11f, outline(alpha, lineW * 0.7f))
        }
        // Crossed logs
        canvas.save(); canvas.rotate(16f)
        fillPaint.color = Color.argb(alpha, 120, 53, 15)
        canvas.drawRoundRect(RectF(-s * 0.56f, -s * 0.06f, s * 0.56f, s * 0.10f), 8f, 8f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.56f, -s * 0.06f, s * 0.56f, s * 0.10f), 8f, 8f, outline(alpha, lineW * 0.8f))
        canvas.restore()
        canvas.save(); canvas.rotate(-16f)
        canvas.drawRoundRect(RectF(-s * 0.56f, -s * 0.06f, s * 0.56f, s * 0.10f), 8f, 8f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.56f, -s * 0.06f, s * 0.56f, s * 0.10f), 8f, 8f, outline(alpha, lineW * 0.8f))
        canvas.restore()
        val sway = sin(tSec * 8f) * s * 0.10f
        drawFlameTongue(canvas, 0f, 0f, s * 0.38f, s * 0.98f * k, sway, alpha)
      }

      LiveNatureFx.CANDLE_GLOW -> {
        val flicker = sin(tSec * 12f) * s * 0.05f
        fillPaint.shader = RadialGradient(0f, -s * 0.62f, s * 0.78f * k, intArrayOf(Color.argb((alpha * 0.45f).toInt(), 253, 224, 71), Color.TRANSPARENT), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, -s * 0.62f, s * 0.78f * k, fillPaint)
        fillPaint.shader = null
        // Wax body & drip
        fillPaint.color = Color.argb(alpha, 254, 243, 199)
        canvas.drawRoundRect(RectF(-s * 0.18f, -s * 0.32f, s * 0.18f, s * 0.48f), 8f, 8f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.18f, -s * 0.32f, s * 0.18f, s * 0.48f), 8f, 8f, outline(alpha, lineW * 0.8f))
        canvas.drawLine(0f, -s * 0.32f, 0f, -s * 0.42f, outline(alpha, lineW))
        drawFlameTongue(canvas, 0f, -s * 0.40f, s * 0.12f, s * 0.36f * k, flicker, alpha)
      }

      LiveNatureFx.DIYA_LAMP -> {
        val flicker = sin(tSec * 10f) * s * 0.06f
        fillPaint.shader = RadialGradient(s * 0.25f, -s * 0.36f, s * 0.82f * k, intArrayOf(Color.argb((alpha * 0.48f).toInt(), 251, 146, 60), Color.TRANSPARENT), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
        canvas.drawCircle(s * 0.25f, -s * 0.36f, s * 0.82f * k, fillPaint)
        fillPaint.shader = null
        // Terracotta bowl
        fillPaint.color = Color.argb(alpha, 180, 83, 9)
        val bowl = Path().apply {
          moveTo(-s * 0.56f, 0f)
          quadTo(0f, s * 0.52f, s * 0.64f, -s * 0.04f)
          quadTo(0f, s * 0.16f, -s * 0.56f, 0f)
          close()
        }
        canvas.drawPath(bowl, fillPaint)
        canvas.drawPath(bowl, outline(alpha, lineW))
        drawFlameTongue(canvas, s * 0.38f, -s * 0.04f, s * 0.14f, s * 0.42f * k, flicker, alpha)
      }

      LiveNatureFx.GAS_BURNER_FLAME -> {
        fillPaint.color = Color.argb(alpha, 51, 65, 85)
        canvas.drawRoundRect(RectF(-s * 0.58f, s * 0.05f, s * 0.58f, s * 0.22f), 8f, 8f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.58f, s * 0.05f, s * 0.58f, s * 0.22f), 8f, 8f, outline(alpha, lineW * 0.8f))
        val pulse = 0.85f + 0.15f * sin(tSec * 18f)
        for (i in -3..3) {
          val bx = i * s * 0.14f
          val bh = s * 0.34f * k * pulse
          fillPaint.color = Color.argb(alpha, 56, 189, 248)
          val jet = Path().apply { moveTo(bx - s * 0.05f, s * 0.05f); lineTo(bx, s * 0.05f - bh); lineTo(bx + s * 0.05f, s * 0.05f); close() }
          canvas.drawPath(jet, fillPaint)
        }
      }

      LiveNatureFx.HOT_TEA_STEAM -> {
        // Tea cup + rising curling steam
        fillPaint.color = Color.argb(alpha, 248, 250, 252)
        canvas.drawRoundRect(RectF(-s * 0.36f, -s * 0.04f, s * 0.36f, s * 0.48f), 14f, 14f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.36f, -s * 0.04f, s * 0.36f, s * 0.48f), 14f, 14f, outline(alpha, lineW))
        canvas.drawArc(RectF(s * 0.24f, s * 0.04f, s * 0.52f, s * 0.34f), -90f, 180f, false, outline(alpha, lineW))
        fillPaint.color = Color.argb(alpha, 180, 83, 9)
        canvas.drawOval(RectF(-s * 0.30f, -s * 0.10f, s * 0.30f, s * 0.04f), fillPaint)
        for (i in -1..1) {
          val phase = (tSec * 0.7f * k + (i + 1) * 0.33f) % 1f
          val sx = i * s * 0.16f + sin(tSec * 4f + i) * s * 0.08f
          val sy = -s * 0.16f - phase * s * 0.82f
          fillPaint.color = Color.argb(((1f - phase) * 0.78f * alpha).toInt(), 241, 245, 249)
          canvas.drawCircle(sx, sy, s * (0.09f + phase * 0.14f), fillPaint)
        }
      }

      LiveNatureFx.BOILING_POT -> {
        fillPaint.color = Color.argb(alpha, 148, 163, 184)
        canvas.drawRoundRect(RectF(-s * 0.48f, -s * 0.04f, s * 0.48f, s * 0.46f), 14f, 14f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.48f, -s * 0.04f, s * 0.48f, s * 0.46f), 14f, 14f, outline(alpha, lineW))
        fillPaint.color = Color.argb(alpha, 56, 189, 248)
        canvas.drawOval(RectF(-s * 0.44f, -s * 0.12f, s * 0.44f, s * 0.04f), fillPaint)
        for (i in 0..4) {
          val p = (tSec * 1.4f * k + i * 0.21f) % 1f
          val bx = -s * 0.30f + i * s * 0.15f
          val by = -s * 0.06f - p * s * 0.65f
          fillPaint.color = Color.argb(((1f - p) * alpha).toInt(), 224, 242, 254)
          canvas.drawCircle(bx, by, s * (0.06f + p * 0.06f), fillPaint)
        }
      }

      LiveNatureFx.TORCH_FLAME -> {
        fillPaint.color = Color.argb(alpha, 120, 53, 15)
        canvas.drawRoundRect(RectF(-s * 0.09f, -s * 0.10f, s * 0.09f, s * 0.64f), 6f, 6f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.09f, -s * 0.10f, s * 0.09f, s * 0.64f), 6f, 6f, outline(alpha, lineW * 0.8f))
        fillPaint.color = Color.argb(alpha, 71, 85, 105)
        canvas.drawRoundRect(RectF(-s * 0.18f, -s * 0.22f, s * 0.18f, -s * 0.06f), 6f, 6f, fillPaint)
        drawFlameTongue(canvas, 0f, -s * 0.20f, s * 0.24f, s * 0.72f * k, sin(tSec * 9f) * s * 0.09f, alpha)
      }

      LiveNatureFx.INCENSE_SMOKE -> {
        fillPaint.color = Color.argb(alpha, 146, 64, 14)
        canvas.drawLine(0f, s * 0.55f, 0f, -s * 0.06f, outline(alpha, lineW * 1.3f))
        fillPaint.color = Color.argb(alpha, 249, 115, 22)
        canvas.drawCircle(0f, -s * 0.08f, s * 0.055f, fillPaint)
        strokePaint.color = Color.argb((alpha * 0.72f).toInt(), 226, 232, 240)
        strokePaint.strokeWidth = lineW
        val p = Path().apply {
          moveTo(0f, -s * 0.10f)
          for (step in 1..10) {
            val f = step / 10f
            lineTo(sin(tSec * 3.5f + f * 5f) * s * 0.22f * f, -s * 0.10f - f * s * 1.05f * k)
          }
        }
        canvas.drawPath(p, strokePaint)
      }

      LiveNatureFx.WATERFALL_STREAM -> {
        fillPaint.color = Color.argb((alpha * 0.86f).toInt(), 14, 165, 233)
        canvas.drawRoundRect(RectF(-s * 0.36f, -s * 0.80f, s * 0.36f, s * 0.56f), 14f, 14f, fillPaint)
        strokePaint.color = Color.argb(alpha, 224, 242, 254)
        strokePaint.strokeWidth = lineW
        for (i in -2..2) {
          val x = i * s * 0.12f
          val shift = ((tSec * 1.3f * k + i * 0.2f) % 1f) * s * 0.90f
          canvas.drawLine(x, -s * 0.72f + shift * 0.4f, x, -s * 0.42f + shift * 0.6f, strokePaint)
        }
        // Foam splash bottom
        val foamR = s * (0.20f + 0.05f * sin(tSec * 8f))
        fillPaint.color = Color.argb((alpha * 0.90f).toInt(), 240, 249, 255)
        canvas.drawCircle(-s * 0.24f, s * 0.52f, foamR, fillPaint)
        canvas.drawCircle(0f, s * 0.56f, foamR * 1.15f, fillPaint)
        canvas.drawCircle(s * 0.24f, s * 0.52f, foamR, fillPaint)
      }

      LiveNatureFx.WATER_FOUNTAIN -> {
        fillPaint.color = Color.argb(alpha, 100, 116, 139)
        canvas.drawRoundRect(RectF(-s * 0.58f, s * 0.28f, s * 0.58f, s * 0.52f), 12f, 12f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.58f, s * 0.28f, s * 0.58f, s * 0.52f), 12f, 12f, outline(alpha, lineW))
        for (side in listOf(-1f, 1f)) {
          for (i in 0..5) {
            val p = (tSec * 1.2f * k + i / 6f) % 1f
            val x = side * p * s * 0.54f
            val y = s * 0.24f - (4f * p * (1f - p)) * s * 0.92f
            fillPaint.color = Color.argb(alpha, 56, 189, 248)
            canvas.drawCircle(x, y, s * 0.075f, fillPaint)
          }
        }
      }

      LiveNatureFx.OCEAN_WAVES -> {
        val w = s * 1.6f
        fillPaint.color = Color.argb((alpha * 0.85f).toInt(), 2, 132, 199)
        val wave = Path().apply {
          moveTo(-w * 0.5f, s * 0.45f)
          for (i in 0..16) {
            val f = i / 16f
            val x = -w * 0.5f + f * w
            val y = sin(f * 3f * PI.toFloat() + tSec * 4f * k) * s * 0.14f
            lineTo(x, y)
          }
          lineTo(w * 0.5f, s * 0.45f); close()
        }
        canvas.drawPath(wave, fillPaint)
        strokePaint.color = Color.argb(alpha, 224, 242, 254)
        strokePaint.strokeWidth = lineW
        for (i in 0..15) {
          val f = i / 15f
          val x = -w * 0.5f + f * w
          val y = sin(f * 3f * PI.toFloat() + tSec * 4f * k) * s * 0.14f
          canvas.drawCircle(x, y, s * 0.03f, strokePaint)
        }
      }

      LiveNatureFx.DRIPPING_TAP -> {
        fillPaint.color = Color.argb(alpha, 148, 163, 184)
        canvas.drawRoundRect(RectF(-s * 0.54f, -s * 0.42f, s * 0.18f, -s * 0.20f), 8f, 8f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.54f, -s * 0.42f, s * 0.18f, -s * 0.20f), 8f, 8f, outline(alpha, lineW * 0.8f))
        canvas.drawRoundRect(RectF(0f, -s * 0.34f, s * 0.20f, -s * 0.08f), 6f, 6f, fillPaint)
        canvas.drawRoundRect(RectF(0f, -s * 0.34f, s * 0.20f, -s * 0.08f), 6f, 6f, outline(alpha, lineW * 0.8f))
        val p = (tSec * 1.1f * k) % 1f
        val dy = -s * 0.02f + p * p * s * 0.65f
        fillPaint.color = Color.argb(alpha, 56, 189, 248)
        canvas.drawCircle(s * 0.10f, dy, s * 0.09f, fillPaint)
        if (p > 0.82f) {
          strokePaint.color = Color.argb(((1f - (p - 0.82f) / 0.18f) * alpha).toInt(), 125, 211, 252)
          strokePaint.strokeWidth = lineW
          canvas.drawOval(RectF(-s * 0.22f, s * 0.52f, s * 0.42f, s * 0.68f), strokePaint)
        }
      }

      LiveNatureFx.RAIN_PUDDLE -> {
        for (i in 0..2) {
          val p = (tSec * 0.9f * k + i * 0.33f) % 1f
          val rx = s * (0.20f + p * 0.72f)
          val ry = rx * 0.34f
          strokePaint.color = Color.argb(((1f - p) * alpha).toInt(), 56, 189, 248)
          strokePaint.strokeWidth = lineW
          canvas.drawOval(RectF(-rx, -ry, rx, ry), strokePaint)
        }
      }

      LiveNatureFx.LIGHTNING_BOLT -> {
        val flash = if (((tSec * 3f) % 1f) < 0.72f) 1f else 0.35f
        fillPaint.color = Color.argb((alpha * flash).toInt(), 250, 204, 21)
        val bolt = Path().apply {
          moveTo(s * 0.14f, -s * 0.72f)
          lineTo(-s * 0.26f, -s * 0.04f)
          lineTo(s * 0.04f, -s * 0.04f)
          lineTo(-s * 0.18f, s * 0.72f)
          lineTo(s * 0.34f, -s * 0.14f)
          lineTo(s * 0.02f, -s * 0.14f)
          close()
        }
        canvas.drawPath(bolt, fillPaint)
        canvas.drawPath(bolt, outline(alpha, lineW * 0.9f))
      }

      LiveNatureFx.SHINING_SUN -> {
        fillPaint.shader = RadialGradient(0f, 0f, s * 0.95f * k, intArrayOf(Color.argb((alpha * 0.48f).toInt(), 253, 224, 71), Color.TRANSPARENT), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, 0f, s * 0.95f * k, fillPaint)
        fillPaint.shader = null
        strokePaint.color = Color.argb(alpha, 250, 204, 21)
        strokePaint.strokeWidth = lineW * 1.4f
        for (i in 0 until 12) {
          val a = (i / 12f) * 2f * PI.toFloat() + tSec * 0.6f
          canvas.drawLine(cos(a) * s * 0.44f, sin(a) * s * 0.44f, cos(a) * s * 0.72f, sin(a) * s * 0.72f, strokePaint)
        }
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawCircle(0f, 0f, s * 0.36f, fillPaint)
        canvas.drawCircle(0f, 0f, s * 0.36f, outline(alpha, lineW * 0.8f))
      }

      LiveNatureFx.CRESCENT_MOON -> {
        canvas.rotate(sin(tSec * 1.2f) * 6f)
        fillPaint.shader = RadialGradient(0f, 0f, s * 0.82f, intArrayOf(Color.argb((alpha * 0.32f).toInt(), 254, 240, 138), Color.TRANSPARENT), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, 0f, s * 0.82f, fillPaint)
        fillPaint.shader = null
        fillPaint.color = Color.argb(alpha, 254, 240, 138)
        val moon = Path().apply {
          addArc(RectF(-s * 0.46f, -s * 0.46f, s * 0.46f, s * 0.46f), 40f, 280f)
          cubicTo(-s * 0.05f, -s * 0.25f, -s * 0.05f, s * 0.25f, s * 0.35f, s * 0.29f)
          close()
        }
        canvas.drawPath(moon, fillPaint)
        canvas.drawPath(moon, outline(alpha, lineW * 0.7f))
      }

      LiveNatureFx.TWINKLE_STARS -> {
        val pts = listOf(-0.46f to -0.25f, 0f to 0f, 0.44f to -0.30f, -0.22f to 0.38f, 0.36f to 0.34f)
        pts.forEachIndexed { idx, (px, py) ->
          val pulse = 0.45f + 0.55f * abs(sin(tSec * 3.5f + idx * 1.3f))
          val r = s * 0.22f * pulse
          fillPaint.color = Color.argb((alpha * pulse).toInt(), 254, 240, 138)
          val cx = px * s; val cy = py * s
          val star = Path().apply {
            moveTo(cx, cy - r); lineTo(cx + r * 0.28f, cy - r * 0.28f); lineTo(cx + r, cy)
            lineTo(cx + r * 0.28f, cy + r * 0.28f); lineTo(cx, cy + r); lineTo(cx - r * 0.28f, cy + r * 0.28f)
            lineTo(cx - r, cy); lineTo(cx - r * 0.28f, cy - r * 0.28f); close()
          }
          canvas.drawPath(star, fillPaint)
        }
      }

      LiveNatureFx.RAINBOW_ARC -> {
        val colors = listOf(Color.rgb(239, 68, 68), Color.rgb(249, 115, 22), Color.rgb(250, 204, 21), Color.rgb(34, 197, 94), Color.rgb(59, 130, 246), Color.rgb(168, 85, 247))
        val pulse = 0.85f + 0.15f * sin(tSec * 2f)
        strokePaint.strokeWidth = (s * 0.085f).coerceAtLeast(3f)
        colors.forEachIndexed { i, col ->
          val r = s * (0.92f - i * 0.09f)
          strokePaint.color = Color.argb((alpha * 0.88f * pulse).toInt(), Color.red(col), Color.green(col), Color.blue(col))
          canvas.drawArc(RectF(-r, -r * 0.72f, r, r * 0.92f), 180f, 180f, false, strokePaint)
        }
      }

      // ===== Dil & Mood =====
      LiveNatureFx.BEATING_HEART -> {
        val beat = 1f + 0.18f * abs(sin(tSec * 5.2f * k))
        canvas.scale(beat, beat)
        fillPaint.color = Color.argb(alpha, 244, 63, 94)
        val hp = drawHeartPath(0f, 0f, s * 0.62f)
        canvas.drawPath(hp, fillPaint)
        canvas.drawPath(hp, outline(alpha, lineW))
        fillPaint.color = Color.argb((alpha * 0.55f).toInt(), 255, 255, 255)
        canvas.drawCircle(-s * 0.26f, -s * 0.20f, s * 0.11f, fillPaint)
      }

      LiveNatureFx.FLOATING_HEARTS -> {
        for (i in 0..4) {
          val p = (tSec * 0.65f * k + i * 0.21f) % 1f
          val hx = sin(tSec * 3f + i * 1.7f) * s * 0.34f + (i - 2) * s * 0.18f
          val hy = s * 0.45f - p * s * 1.25f
          fillPaint.color = Color.argb(((1f - p) * alpha).toInt(), 244, 63, 94)
          canvas.drawPath(drawHeartPath(hx, hy, s * (0.18f + (i % 2) * 0.06f)), fillPaint)
        }
      }

      LiveNatureFx.BROKEN_HEART -> {
        val split = (0.04f + 0.08f * abs(sin(tSec * 3f))) * s
        fillPaint.color = Color.argb(alpha, 225, 29, 72)
        val left = Path().apply {
          moveTo(-split, -s * 0.24f)
          cubicTo(-s * 0.85f, -s * 0.78f, -s * 0.95f, s * 0.08f, -split, s * 0.58f)
          lineTo(-split - s * 0.10f, s * 0.20f); lineTo(-split + s * 0.05f, -s * 0.02f); close()
        }
        val right = Path().apply {
          moveTo(split, -s * 0.24f)
          cubicTo(s * 0.85f, -s * 0.78f, s * 0.95f, s * 0.08f, split, s * 0.58f)
          lineTo(split + s * 0.08f, s * 0.18f); lineTo(split - s * 0.04f, -s * 0.02f); close()
        }
        canvas.drawPath(left, fillPaint); canvas.drawPath(left, outline(alpha, lineW))
        canvas.drawPath(right, fillPaint); canvas.drawPath(right, outline(alpha, lineW))
      }

      LiveNatureFx.CRYING_TEARS -> {
        for (side in listOf(-1f, 1f)) {
          val p = (tSec * 1.2f * k + if (side > 0) 0.4f else 0f) % 1f
          val tx = side * (s * 0.24f + p * s * 0.14f)
          val ty = -s * 0.30f + p * s * 0.85f
          fillPaint.color = Color.argb(((1f - p * 0.35f) * alpha).toInt(), 56, 189, 248)
          val drop = Path().apply {
            moveTo(tx, ty - s * 0.16f)
            cubicTo(tx - s * 0.14f, ty + s * 0.05f, tx - s * 0.10f, ty + s * 0.18f, tx, ty + s * 0.18f)
            cubicTo(tx + s * 0.10f, ty + s * 0.18f, tx + s * 0.14f, ty + s * 0.05f, tx, ty - s * 0.16f)
            close()
          }
          canvas.drawPath(drop, fillPaint)
          canvas.drawPath(drop, outline(alpha, lineW * 0.7f))
        }
      }

      LiveNatureFx.SWEAT_DROP -> {
        val slide = ((tSec * 0.85f * k) % 1f) * s * 0.32f
        fillPaint.color = Color.argb(alpha, 125, 211, 252)
        val drop = Path().apply {
          moveTo(0f, -s * 0.36f + slide)
          cubicTo(-s * 0.24f, -s * 0.04f + slide, -s * 0.22f, s * 0.26f + slide, 0f, s * 0.26f + slide)
          cubicTo(s * 0.22f, s * 0.26f + slide, s * 0.24f, -s * 0.04f + slide, 0f, -s * 0.36f + slide)
          close()
        }
        canvas.drawPath(drop, fillPaint)
        canvas.drawPath(drop, outline(alpha, lineW))
      }

      LiveNatureFx.ANGER_STEAM -> {
        val pulse = 1f + 0.15f * sin(tSec * 10f)
        canvas.scale(pulse, pulse)
        strokePaint.color = Color.argb(alpha, 239, 68, 68)
        strokePaint.strokeWidth = lineW * 1.5f
        for (q in 0..3) {
          canvas.save(); canvas.rotate(q * 90f)
          val arc = Path().apply { moveTo(s * 0.14f, -s * 0.42f); quadTo(s * 0.16f, -s * 0.16f, s * 0.42f, -s * 0.14f) }
          canvas.drawPath(arc, strokePaint)
          canvas.restore()
        }
      }

      LiveNatureFx.IDEA_BULB -> {
        val glow = 0.65f + 0.35f * sin(tSec * 6f)
        fillPaint.shader = RadialGradient(0f, -s * 0.14f, s * 0.85f * glow, intArrayOf(Color.argb((alpha * 0.55f).toInt(), 253, 224, 71), Color.TRANSPARENT), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, -s * 0.14f, s * 0.85f * glow, fillPaint)
        fillPaint.shader = null
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawCircle(0f, -s * 0.16f, s * 0.34f, fillPaint)
        canvas.drawCircle(0f, -s * 0.16f, s * 0.34f, outline(alpha, lineW))
        fillPaint.color = Color.argb(alpha, 148, 163, 184)
        canvas.drawRoundRect(RectF(-s * 0.16f, s * 0.14f, s * 0.16f, s * 0.36f), 6f, 6f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.16f, s * 0.14f, s * 0.16f, s * 0.36f), 6f, 6f, outline(alpha, lineW * 0.8f))
      }

      LiveNatureFx.SLEEP_ZZZ -> {
        textPaint.color = Color.argb(alpha, 96, 165, 250)
        for (i in 0..2) {
          val p = (tSec * 0.55f + i * 0.33f) % 1f
          val x = i * s * 0.24f + sin(tSec * 3f + i) * s * 0.08f
          val y = s * 0.25f - p * s * 0.95f
          textPaint.textSize = s * (0.28f + p * 0.20f)
          textPaint.alpha = ((1f - p) * alpha).toInt()
          canvas.drawText("Z", x, y, textPaint)
        }
      }

      LiveNatureFx.QUESTION_BUBBLE -> {
        val bob = sin(tSec * 4f) * s * 0.08f
        canvas.translate(0f, bob)
        fillPaint.color = Color.argb(alpha, 255, 255, 255)
        canvas.drawCircle(0f, -s * 0.12f, s * 0.42f, fillPaint)
        canvas.drawCircle(0f, -s * 0.12f, s * 0.42f, outline(alpha, lineW))
        textPaint.color = Color.argb(alpha, 220, 38, 38)
        textPaint.textSize = s * 0.54f
        canvas.drawText("?", 0f, s * 0.06f, textPaint)
      }

      LiveNatureFx.SHOCK_SPARKS -> {
        strokePaint.color = Color.argb(alpha, 250, 204, 21)
        strokePaint.strokeWidth = lineW * 1.4f
        for (i in 0..5) {
          val a = (i / 6f) * 2f * PI.toFloat() + tSec * 4f
          val r1 = s * 0.25f
          val r2 = s * (0.62f + 0.18f * sin(tSec * 14f + i))
          canvas.drawLine(cos(a) * r1, sin(a) * r1, cos(a) * r2, sin(a) * r2, strokePaint)
        }
      }

      LiveNatureFx.MUSIC_NOTES -> {
        val cols = listOf(Color.rgb(34, 211, 238), Color.rgb(244, 114, 182), Color.rgb(250, 204, 21))
        for (i in 0..2) {
          val p = (tSec * 0.6f + i * 0.34f) % 1f
          val nx = (i - 1) * s * 0.36f + sin(tSec * 3.5f + i) * s * 0.10f
          val ny = s * 0.30f - p * s * 0.90f
          val c = cols[i % cols.size]
          fillPaint.color = Color.argb(((1f - p * 0.5f) * alpha).toInt(), Color.red(c), Color.green(c), Color.blue(c))
          canvas.drawCircle(nx, ny, s * 0.11f, fillPaint)
          strokePaint.color = fillPaint.color
          strokePaint.strokeWidth = lineW
          canvas.drawLine(nx + s * 0.09f, ny, nx + s * 0.09f, ny - s * 0.32f, strokePaint)
          canvas.drawLine(nx + s * 0.09f, ny - s * 0.32f, nx + s * 0.24f, ny - s * 0.24f, strokePaint)
        }
      }

      LiveNatureFx.LAUGH_WAVES -> {
        textPaint.color = Color.argb(alpha, 250, 204, 21)
        val bob = sin(tSec * 10f) * s * 0.07f
        textPaint.textSize = s * 0.38f
        canvas.drawText("HAHA!", 0f, bob, textPaint)
        textPaint.textSize = s * 0.26f
        canvas.drawText("Hehe!", s * 0.28f, -s * 0.34f - bob, textPaint)
      }

      // ===== Daily Life =====
      LiveNatureFx.CEILING_FAN -> {
        fillPaint.color = Color.argb(alpha, 100, 116, 139)
        canvas.drawRoundRect(RectF(-s * 0.05f, -s * 0.62f, s * 0.05f, -s * 0.14f), 4f, 4f, fillPaint)
        canvas.save()
        canvas.scale(1f, 0.42f)
        canvas.rotate(tSec * 520f * k)
        fillPaint.color = Color.argb(alpha, 248, 250, 252)
        for (b in 0..2) {
          canvas.save(); canvas.rotate(b * 120f)
          canvas.drawRoundRect(RectF(s * 0.14f, -s * 0.12f, s * 0.96f, s * 0.12f), 12f, 12f, fillPaint)
          canvas.drawRoundRect(RectF(s * 0.14f, -s * 0.12f, s * 0.96f, s * 0.12f), 12f, 12f, outline(alpha, lineW * 0.8f))
          canvas.restore()
        }
        fillPaint.color = Color.argb(alpha, 51, 65, 85)
        canvas.drawCircle(0f, 0f, s * 0.22f, fillPaint)
        canvas.restore()
      }

      LiveNatureFx.TABLE_FAN -> {
        fillPaint.color = Color.argb(alpha, 51, 65, 85)
        canvas.drawRoundRect(RectF(-s * 0.28f, s * 0.34f, s * 0.28f, s * 0.50f), 8f, 8f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.06f, s * 0.06f, s * 0.06f, s * 0.38f), 4f, 4f, fillPaint)
        canvas.save()
        canvas.translate(0f, -s * 0.14f)
        canvas.drawCircle(0f, 0f, s * 0.46f, outline(alpha, lineW * 1.1f))
        canvas.rotate(tSec * 620f * k)
        fillPaint.color = Color.argb(alpha, 56, 189, 248)
        for (b in 0..2) {
          canvas.save(); canvas.rotate(b * 120f)
          canvas.drawOval(RectF(s * 0.06f, -s * 0.10f, s * 0.40f, s * 0.10f), fillPaint)
          canvas.restore()
        }
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawCircle(0f, 0f, s * 0.10f, fillPaint)
        canvas.restore()
      }

      LiveNatureFx.WALL_CLOCK -> {
        fillPaint.color = Color.argb(alpha, 248, 250, 252)
        canvas.drawCircle(0f, 0f, s * 0.48f, fillPaint)
        canvas.drawCircle(0f, 0f, s * 0.48f, outline(alpha, lineW * 1.4f))
        val secA = (tSec * 36f * k - 90f) * PI.toFloat() / 180f
        val minA = (tSec * 6f * k - 90f) * PI.toFloat() / 180f
        canvas.drawLine(0f, 0f, cos(minA) * s * 0.28f, sin(minA) * s * 0.28f, outline(alpha, lineW * 1.1f))
        strokePaint.color = Color.argb(alpha, 220, 38, 38)
        strokePaint.strokeWidth = lineW * 0.8f
        canvas.drawLine(0f, 0f, cos(secA) * s * 0.38f, sin(secA) * s * 0.38f, strokePaint)
      }

      LiveNatureFx.GLOWING_BULB -> {
        val pulse = 0.7f + 0.3f * sin(tSec * 5f)
        fillPaint.shader = RadialGradient(0f, -s * 0.06f, s * 0.92f * k * pulse, intArrayOf(Color.argb((alpha * 0.55f).toInt(), 254, 240, 138), Color.TRANSPARENT), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, -s * 0.06f, s * 0.92f * k * pulse, fillPaint)
        fillPaint.shader = null
        fillPaint.color = Color.argb(alpha, 254, 240, 138)
        canvas.drawCircle(0f, -s * 0.10f, s * 0.34f, fillPaint)
        canvas.drawCircle(0f, -s * 0.10f, s * 0.34f, outline(alpha, lineW))
        fillPaint.color = Color.argb(alpha, 100, 116, 139)
        canvas.drawRoundRect(RectF(-s * 0.14f, s * 0.18f, s * 0.14f, s * 0.36f), 6f, 6f, fillPaint)
      }

      LiveNatureFx.TUBE_LIGHT -> {
        val flicker = if (sin(tSec * 24f) > -0.82f) 1f else 0.35f
        fillPaint.shader = RadialGradient(0f, 0f, s * 1.1f * flicker, intArrayOf(Color.argb((alpha * 0.45f * flicker).toInt(), 224, 242, 254), Color.TRANSPARENT), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, 0f, s * 1.1f * flicker, fillPaint)
        fillPaint.shader = null
        fillPaint.color = Color.argb((alpha * flicker).toInt(), 248, 250, 252)
        canvas.drawRoundRect(RectF(-s * 0.92f, -s * 0.09f, s * 0.92f, s * 0.09f), 8f, 8f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.92f, -s * 0.09f, s * 0.92f, s * 0.09f), 8f, 8f, outline(alpha, lineW * 0.8f))
      }

      LiveNatureFx.STREET_LAMP -> {
        fillPaint.color = Color.argb(alpha, 51, 65, 85)
        canvas.drawRoundRect(RectF(-s * 0.06f, -s * 0.56f, s * 0.06f, s * 0.62f), 4f, 4f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.02f, -s * 0.62f, s * 0.44f, -s * 0.48f), 6f, 6f, fillPaint)
        fillPaint.color = Color.argb((alpha * 0.36f).toInt(), 254, 240, 138)
        val cone = Path().apply {
          moveTo(s * 0.24f, -s * 0.48f); lineTo(-s * 0.14f, s * 0.56f); lineTo(s * 0.72f, s * 0.56f); close()
        }
        canvas.drawPath(cone, fillPaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawCircle(s * 0.28f, -s * 0.48f, s * 0.10f, fillPaint)
      }

      LiveNatureFx.TRAFFIC_SIGNAL -> {
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawRoundRect(RectF(-s * 0.22f, -s * 0.60f, s * 0.22f, s * 0.52f), 12f, 12f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.22f, -s * 0.60f, s * 0.22f, s * 0.52f), 12f, 12f, outline(alpha, lineW))
        val phase = ((tSec * 0.7f).toInt()) % 3
        val cols = listOf(Color.rgb(239, 68, 68), Color.rgb(250, 204, 21), Color.rgb(34, 197, 94))
        cols.forEachIndexed { idx, col ->
          val bright = idx == phase
          fillPaint.color = Color.argb((alpha * if (bright) 1f else 0.26f).toInt(), Color.red(col), Color.green(col), Color.blue(col))
          canvas.drawCircle(0f, -s * 0.34f + idx * s * 0.34f, s * 0.12f, fillPaint)
        }
      }

      LiveNatureFx.POLICE_SIREN -> {
        val redOn = ((tSec * 6f).toInt() % 2) == 0
        fillPaint.shader = RadialGradient(0f, -s * 0.08f, s * 0.90f, intArrayOf(Color.argb((alpha * 0.55f).toInt(), if (redOn) 239 else 37, if (redOn) 68 else 99, if (redOn) 68 else 235), Color.TRANSPARENT), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, -s * 0.08f, s * 0.90f, fillPaint)
        fillPaint.shader = null
        fillPaint.color = Color.argb(alpha, if (redOn) 239 else 59, if (redOn) 68 else 130, if (redOn) 68 else 246)
        canvas.drawArc(RectF(-s * 0.28f, -s * 0.34f, s * 0.28f, s * 0.22f), 180f, 180f, true, fillPaint)
        canvas.drawArc(RectF(-s * 0.28f, -s * 0.34f, s * 0.28f, s * 0.22f), 180f, 180f, true, outline(alpha, lineW))
        fillPaint.color = Color.argb(alpha, 51, 65, 85)
        canvas.drawRoundRect(RectF(-s * 0.34f, -s * 0.06f, s * 0.34f, s * 0.14f), 6f, 6f, fillPaint)
      }

      LiveNatureFx.TV_SCREEN -> {
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawRoundRect(RectF(-s * 0.64f, -s * 0.42f, s * 0.64f, s * 0.36f), 12f, 12f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.64f, -s * 0.42f, s * 0.64f, s * 0.36f), 12f, 12f, outline(alpha, lineW))
        fillPaint.color = Color.argb(alpha, 14, 165, 233)
        canvas.drawRoundRect(RectF(-s * 0.54f, -s * 0.34f, s * 0.54f, s * 0.28f), 8f, 8f, fillPaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        val barX = -s * 0.42f + ((tSec * 0.6f) % 1f) * s * 0.84f
        canvas.drawCircle(barX, -s * 0.04f, s * 0.10f, fillPaint)
      }

      LiveNatureFx.SPEAKER_BASS -> {
        val thump = 1f + 0.14f * abs(sin(tSec * 12f * k))
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawRoundRect(RectF(-s * 0.42f, -s * 0.56f, s * 0.42f, s * 0.56f), 14f, 14f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.42f, -s * 0.56f, s * 0.42f, s * 0.56f), 14f, 14f, outline(alpha, lineW))
        fillPaint.color = Color.argb(alpha, 71, 85, 105)
        canvas.drawCircle(0f, -s * 0.28f, s * 0.14f, fillPaint)
        fillPaint.color = Color.argb(alpha, 15, 23, 42)
        canvas.drawCircle(0f, s * 0.16f, s * 0.28f * thump, fillPaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawCircle(0f, s * 0.16f, s * 0.11f * thump, fillPaint)
      }

      LiveNatureFx.WIFI_SIGNAL -> {
        val activeRing = ((tSec * 3f).toInt()) % 4
        fillPaint.color = Color.argb(alpha, 34, 211, 238)
        canvas.drawCircle(0f, s * 0.30f, s * 0.09f, fillPaint)
        strokePaint.strokeWidth = lineW * 1.4f
        for (i in 1..3) {
          val r = s * i * 0.22f
          val bright = activeRing >= i
          strokePaint.color = Color.argb((alpha * if (bright) 1f else 0.28f).toInt(), 34, 211, 238)
          canvas.drawArc(RectF(-r, s * 0.30f - r, r, s * 0.30f + r), 225f, 90f, false, strokePaint)
        }
      }

      LiveNatureFx.RINGING_PHONE -> {
        val vib = sin(tSec * 28f) * 10f
        canvas.rotate(vib)
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawRoundRect(RectF(-s * 0.22f, -s * 0.42f, s * 0.22f, s * 0.42f), 12f, 12f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.22f, -s * 0.42f, s * 0.22f, s * 0.42f), 12f, 12f, outline(alpha, lineW))
        fillPaint.color = Color.argb(alpha, 34, 197, 94)
        canvas.drawRoundRect(RectF(-s * 0.17f, -s * 0.32f, s * 0.17f, s * 0.30f), 6f, 6f, fillPaint)
      }

      LiveNatureFx.TEMPLE_BELL -> {
        val swing = sin(tSec * 5f * k) * 20f
        canvas.rotate(swing)
        fillPaint.color = Color.argb(alpha, 245, 158, 11)
        val bell = Path().apply {
          moveTo(-s * 0.40f, s * 0.30f)
          cubicTo(-s * 0.34f, -s * 0.24f, -s * 0.20f, -s * 0.44f, 0f, -s * 0.44f)
          cubicTo(s * 0.20f, -s * 0.44f, s * 0.34f, -s * 0.24f, s * 0.40f, s * 0.30f)
          close()
        }
        canvas.drawPath(bell, fillPaint)
        canvas.drawPath(bell, outline(alpha, lineW))
        fillPaint.color = Color.argb(alpha, 180, 83, 9)
        canvas.drawCircle(0f, s * 0.34f, s * 0.09f, fillPaint)
      }

      LiveNatureFx.SPINNING_GEAR -> {
        canvas.rotate(tSec * 120f * k)
        fillPaint.color = Color.argb(alpha, 148, 163, 184)
        for (i in 0 until 8) {
          canvas.save(); canvas.rotate(i * 45f)
          canvas.drawRoundRect(RectF(-s * 0.09f, -s * 0.50f, s * 0.09f, -s * 0.32f), 4f, 4f, fillPaint)
          canvas.restore()
        }
        canvas.drawCircle(0f, 0f, s * 0.36f, fillPaint)
        canvas.drawCircle(0f, 0f, s * 0.36f, outline(alpha, lineW))
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawCircle(0f, 0f, s * 0.14f, fillPaint)
      }

      LiveNatureFx.PENDULUM_SWING -> {
        val a = sin(tSec * 3.5f * k) * 28f
        canvas.rotate(a)
        canvas.drawLine(0f, -s * 0.56f, 0f, s * 0.32f, outline(alpha, lineW * 1.2f))
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawCircle(0f, s * 0.38f, s * 0.18f, fillPaint)
        canvas.drawCircle(0f, s * 0.38f, s * 0.18f, outline(alpha, lineW))
      }

      LiveNatureFx.STEAM_IRON -> {
        fillPaint.color = Color.argb(alpha, 59, 130, 246)
        val body = Path().apply {
          moveTo(-s * 0.52f, s * 0.18f); lineTo(s * 0.58f, s * 0.18f)
          cubicTo(s * 0.42f, -s * 0.16f, -s * 0.18f, -s * 0.24f, -s * 0.46f, -s * 0.02f); close()
        }
        canvas.drawPath(body, fillPaint); canvas.drawPath(body, outline(alpha, lineW))
        for (i in 0..2) {
          val p = (tSec * 1.2f + i * 0.33f) % 1f
          fillPaint.color = Color.argb(((1f - p) * alpha).toInt(), 241, 245, 249)
          canvas.drawCircle(s * 0.22f + p * s * 0.35f, s * 0.14f - p * s * 0.45f, s * 0.09f, fillPaint)
        }
      }

      LiveNatureFx.WASHING_DRUM -> {
        fillPaint.color = Color.argb(alpha, 241, 245, 249)
        canvas.drawRoundRect(RectF(-s * 0.46f, -s * 0.54f, s * 0.46f, s * 0.54f), 14f, 14f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.46f, -s * 0.54f, s * 0.46f, s * 0.54f), 14f, 14f, outline(alpha, lineW))
        fillPaint.color = Color.argb(alpha, 56, 189, 248)
        canvas.drawCircle(0f, s * 0.06f, s * 0.30f, fillPaint)
        canvas.drawCircle(0f, s * 0.06f, s * 0.30f, outline(alpha, lineW))
        canvas.save(); canvas.translate(0f, s * 0.06f); canvas.rotate(tSec * 360f * k)
        fillPaint.color = Color.argb(alpha, 255, 255, 255)
        canvas.drawCircle(s * 0.14f, 0f, s * 0.06f, fillPaint)
        canvas.drawCircle(-s * 0.14f, 0f, s * 0.06f, fillPaint)
        canvas.restore()
      }

      LiveNatureFx.CCTV_CAMERA -> {
        val pan = sin(tSec * 1.6f * k) * 24f
        canvas.rotate(pan)
        fillPaint.color = Color.argb(alpha, 248, 250, 252)
        canvas.drawRoundRect(RectF(-s * 0.42f, -s * 0.18f, s * 0.34f, s * 0.18f), 10f, 10f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.42f, -s * 0.18f, s * 0.34f, s * 0.18f), 10f, 10f, outline(alpha, lineW))
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawCircle(s * 0.30f, 0f, s * 0.10f, fillPaint)
        if (((tSec * 2f).toInt() % 2) == 0) {
          fillPaint.color = Color.argb(alpha, 239, 68, 68)
          canvas.drawCircle(-s * 0.24f, -s * 0.06f, s * 0.05f, fillPaint)
        }
      }

      // ===== Celebration & Nature Life =====
      LiveNatureFx.FLYING_BIRD_FLOCK -> {
        strokePaint.color = Color.argb(alpha, 30, 41, 59)
        strokePaint.strokeWidth = lineW * 1.2f
        val flap = sin(tSec * 9f * k) * s * 0.18f
        val offsets = listOf(-0.45f to -0.15f, 0f to 0f, 0.45f to -0.22f, -0.20f to 0.28f)
        offsets.forEachIndexed { idx, (ox, oy) ->
          val cx = ox * s + sin(tSec * 2f + idx) * s * 0.08f
          val cy = oy * s
          val f = flap * (if (idx % 2 == 0) 1f else -0.8f)
          val wing = Path().apply {
            moveTo(cx - s * 0.20f, cy - f)
            quadTo(cx - s * 0.10f, cy - s * 0.12f, cx, cy)
            quadTo(cx + s * 0.10f, cy - s * 0.12f, cx + s * 0.20f, cy - f)
          }
          canvas.drawPath(wing, strokePaint)
        }
      }

      LiveNatureFx.FLUTTER_BUTTERFLY -> {
        val flap = 0.35f + 0.65f * abs(sin(tSec * 10f * k))
        canvas.translate(0f, sin(tSec * 4f) * s * 0.12f)
        fillPaint.color = Color.argb(alpha, 249, 115, 22)
        canvas.drawOval(RectF(-s * 0.56f * flap, -s * 0.38f, 0f, s * 0.10f), fillPaint)
        canvas.drawOval(RectF(0f, -s * 0.38f, s * 0.56f * flap, s * 0.10f), fillPaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawOval(RectF(-s * 0.40f * flap, 0f, 0f, s * 0.36f), fillPaint)
        canvas.drawOval(RectF(0f, 0f, s * 0.40f * flap, s * 0.36f), fillPaint)
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawRoundRect(RectF(-s * 0.05f, -s * 0.28f, s * 0.05f, s * 0.32f), 4f, 4f, fillPaint)
      }

      LiveNatureFx.SWIMMING_FISH -> {
        val swimY = sin(tSec * 4f) * s * 0.08f
        val tailSwing = sin(tSec * 12f * k) * s * 0.14f
        canvas.translate(0f, swimY)
        fillPaint.color = Color.argb(alpha, 249, 115, 22)
        val tail = Path().apply {
          moveTo(-s * 0.32f, 0f)
          lineTo(-s * 0.62f, -s * 0.24f + tailSwing)
          lineTo(-s * 0.62f, s * 0.24f + tailSwing)
          close()
        }
        canvas.drawPath(tail, fillPaint); canvas.drawPath(tail, outline(alpha, lineW * 0.8f))
        canvas.drawOval(RectF(-s * 0.38f, -s * 0.24f, s * 0.42f, s * 0.24f), fillPaint)
        canvas.drawOval(RectF(-s * 0.38f, -s * 0.24f, s * 0.42f, s * 0.24f), outline(alpha, lineW))
        fillPaint.color = Color.argb(alpha, 15, 23, 42)
        canvas.drawCircle(s * 0.24f, -s * 0.06f, s * 0.045f, fillPaint)
      }

      LiveNatureFx.BUZZING_BEE -> {
        canvas.translate(sin(tSec * 7f) * s * 0.12f, cos(tSec * 9f) * s * 0.10f)
        fillPaint.color = Color.argb((alpha * 0.78f).toInt(), 224, 242, 254)
        val wFlap = sin(tSec * 28f) * s * 0.08f
        canvas.drawOval(RectF(-s * 0.16f, -s * 0.36f + wFlap, s * 0.14f, -s * 0.04f), fillPaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawOval(RectF(-s * 0.32f, -s * 0.16f, s * 0.32f, s * 0.20f), fillPaint)
        canvas.drawOval(RectF(-s * 0.32f, -s * 0.16f, s * 0.32f, s * 0.20f), outline(alpha, lineW * 0.8f))
      }

      LiveNatureFx.GLOWING_FIREFLY -> {
        for (i in 0..4) {
          val fxX = sin(tSec * 1.9f + i * 2.1f) * s * 0.56f
          val fxY = cos(tSec * 2.4f + i * 1.7f) * s * 0.42f
          val pulse = 0.3f + 0.7f * abs(sin(tSec * 5f + i))
          fillPaint.shader = RadialGradient(fxX, fxY, s * 0.24f * pulse, intArrayOf(Color.argb((alpha * pulse).toInt(), 190, 242, 100), Color.TRANSPARENT), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
          canvas.drawCircle(fxX, fxY, s * 0.24f * pulse, fillPaint)
          fillPaint.shader = null
          fillPaint.color = Color.argb(alpha, 217, 249, 157)
          canvas.drawCircle(fxX, fxY, s * 0.06f, fillPaint)
        }
      }

      LiveNatureFx.BLOOMING_ROSE -> {
        val bloom = 0.82f + 0.18f * sin(tSec * 2.2f * k)
        fillPaint.color = Color.argb(alpha, 22, 163, 74)
        canvas.drawRoundRect(RectF(-s * 0.05f, 0f, s * 0.05f, s * 0.62f), 4f, 4f, fillPaint)
        canvas.scale(bloom, bloom)
        fillPaint.color = Color.argb(alpha, 225, 29, 72)
        for (p in 0..4) {
          val a = (p / 5f) * 2f * PI.toFloat()
          canvas.drawCircle(cos(a) * s * 0.20f, -s * 0.16f + sin(a) * s * 0.20f, s * 0.22f, fillPaint)
        }
        fillPaint.color = Color.argb(alpha, 251, 113, 133)
        canvas.drawCircle(0f, -s * 0.16f, s * 0.18f, fillPaint)
        canvas.drawCircle(0f, -s * 0.16f, s * 0.38f, outline(alpha, lineW * 0.7f))
      }

      LiveNatureFx.FALLING_PETALS -> {
        val cols = listOf(Color.rgb(244, 63, 94), Color.rgb(251, 113, 133), Color.rgb(249, 115, 22), Color.rgb(250, 204, 21))
        for (i in 0..7) {
          val p = (tSec * 0.6f * k + i * 0.13f) % 1f
          val px = (i - 3.5f) * s * 0.22f + sin(tSec * 3.5f + i) * s * 0.18f
          val py = -s * 0.75f + p * s * 1.55f
          val c = cols[i % cols.size]
          fillPaint.color = Color.argb(alpha, Color.red(c), Color.green(c), Color.blue(c))
          canvas.save(); canvas.translate(px, py); canvas.rotate(tSec * 140f + i * 40f)
          canvas.drawOval(RectF(-s * 0.11f, -s * 0.06f, s * 0.11f, s * 0.06f), fillPaint)
          canvas.restore()
        }
      }

      LiveNatureFx.SWAYING_GRASS -> {
        val sway = sin(tSec * 3.2f * k) * s * 0.18f
        fillPaint.color = Color.argb(alpha, 34, 197, 94)
        for (i in -3..3) {
          val bx = i * s * 0.16f
          val bh = s * (0.58f + (abs(i) % 2) * 0.18f)
          val blade = Path().apply {
            moveTo(bx - s * 0.06f, s * 0.28f)
            quadTo(bx + sway * 0.4f, s * 0.28f - bh * 0.5f, bx + sway, s * 0.28f - bh)
            quadTo(bx + sway * 0.4f + s * 0.06f, s * 0.28f - bh * 0.45f, bx + s * 0.06f, s * 0.28f)
            close()
          }
          canvas.drawPath(blade, fillPaint)
          canvas.drawPath(blade, outline(alpha, lineW * 0.6f))
        }
      }

      LiveNatureFx.SOAP_BUBBLES -> {
        for (i in 0..4) {
          val p = (tSec * 0.55f * k + i * 0.22f) % 1f
          val bx = (i - 2) * s * 0.24f + sin(tSec * 3f + i) * s * 0.10f
          val by = s * 0.45f - p * s * 1.15f
          val r = s * (0.14f + (i % 3) * 0.06f)
          fillPaint.color = Color.argb(((1f - p * 0.4f) * 0.30f * alpha).toInt(), 186, 230, 253)
          canvas.drawCircle(bx, by, r, fillPaint)
          strokePaint.color = Color.argb(((1f - p * 0.4f) * alpha).toInt(), 224, 242, 254)
          strokePaint.strokeWidth = lineW * 0.8f
          canvas.drawCircle(bx, by, r, strokePaint)
        }
      }

      LiveNatureFx.PARTY_BALLOONS -> {
        val cols = listOf(Color.rgb(239, 68, 68), Color.rgb(59, 130, 246), Color.rgb(250, 204, 21))
        for (i in -1..1) {
          val bob = sin(tSec * 2.8f + i * 1.3f) * s * 0.10f
          val bx = i * s * 0.30f
          val by = -s * 0.22f + bob
          canvas.drawLine(0f, s * 0.48f, bx, by + s * 0.24f, outline(alpha, lineW * 0.7f))
          val c = cols[(i + 1) % cols.size]
          fillPaint.color = Color.argb(alpha, Color.red(c), Color.green(c), Color.blue(c))
          canvas.drawOval(RectF(bx - s * 0.20f, by - s * 0.28f, bx + s * 0.20f, by + s * 0.24f), fillPaint)
          canvas.drawOval(RectF(bx - s * 0.20f, by - s * 0.28f, bx + s * 0.20f, by + s * 0.24f), outline(alpha, lineW * 0.8f))
        }
      }

      LiveNatureFx.FLYING_KITE -> {
        val bobX = sin(tSec * 3.2f) * s * 0.14f
        val bobY = cos(tSec * 2.5f) * s * 0.10f
        canvas.translate(bobX, bobY)
        canvas.rotate(sin(tSec * 2.8f) * 14f)
        fillPaint.color = Color.argb(alpha, 236, 72, 153)
        val kite = Path().apply {
          moveTo(0f, -s * 0.52f); lineTo(s * 0.42f, -s * 0.08f)
          lineTo(0f, s * 0.42f); lineTo(-s * 0.42f, -s * 0.08f); close()
        }
        canvas.drawPath(kite, fillPaint); canvas.drawPath(kite, outline(alpha, lineW))
        strokePaint.color = Color.argb(alpha, 250, 204, 21); strokePaint.strokeWidth = lineW
        canvas.drawLine(0f, -s * 0.52f, 0f, s * 0.42f, strokePaint)
        canvas.drawLine(-s * 0.42f, -s * 0.08f, s * 0.42f, -s * 0.08f, strokePaint)
        val tail = Path().apply {
          moveTo(0f, s * 0.42f)
          quadTo(sin(tSec * 7f) * s * 0.25f, s * 0.65f, -sin(tSec * 7f) * s * 0.18f, s * 0.90f)
        }
        canvas.drawPath(tail, strokePaint)
      }

      LiveNatureFx.WAVING_FLAG -> {
        fillPaint.color = Color.argb(alpha, 120, 53, 15)
        canvas.drawRoundRect(RectF(-s * 0.54f, -s * 0.56f, -s * 0.46f, s * 0.68f), 4f, 4f, fillPaint)
        val wave = sin(tSec * 5f * k) * s * 0.07f
        val bands = listOf(Color.rgb(249, 115, 22), Color.rgb(255, 255, 255), Color.rgb(22, 163, 74))
        bands.forEachIndexed { idx, col ->
          val y0 = -s * 0.52f + idx * s * 0.18f
          fillPaint.color = Color.argb(alpha, Color.red(col), Color.green(col), Color.blue(col))
          val p = Path().apply {
            moveTo(-s * 0.46f, y0)
            quadTo(0f, y0 + wave, s * 0.48f, y0 - wave)
            lineTo(s * 0.48f, y0 + s * 0.18f - wave)
            quadTo(0f, y0 + s * 0.18f + wave, -s * 0.46f, y0 + s * 0.18f)
            close()
          }
          canvas.drawPath(p, fillPaint)
        }
        fillPaint.color = Color.argb(alpha, 30, 58, 138)
        canvas.drawCircle(s * 0.01f, -s * 0.25f + wave * 0.5f, s * 0.07f, fillPaint)
      }

      LiveNatureFx.SPARKLER_PHULJHARI -> {
        fillPaint.color = Color.argb(alpha, 100, 116, 139)
        canvas.drawLine(0f, s * 0.62f, 0f, -s * 0.18f, outline(alpha, lineW * 1.2f))
        strokePaint.strokeWidth = lineW
        for (i in 0 until 12) {
          val a = (i / 12f) * 2f * PI.toFloat() + tSec * 7f
          val len = s * (0.28f + 0.28f * ((tSec * 6f + i * 0.17f) % 1f)) * k
          strokePaint.color = if (i % 2 == 0) Color.argb(alpha, 250, 204, 21) else Color.argb(alpha, 251, 146, 60)
          canvas.drawLine(0f, -s * 0.20f, cos(a) * len, -s * 0.20f + sin(a) * len, strokePaint)
        }
      }

      LiveNatureFx.FIREWORK_BURST -> {
        val p = (tSec * 0.85f * k) % 1f
        val cols = listOf(Color.rgb(244, 63, 94), Color.rgb(250, 204, 21), Color.rgb(34, 211, 238), Color.rgb(168, 85, 247))
        for (i in 0 until 14) {
          val a = (i / 14f) * 2f * PI.toFloat()
          val r = s * (0.12f + p * 0.82f)
          val c = cols[i % cols.size]
          fillPaint.color = Color.argb(((1f - p) * alpha).toInt(), Color.red(c), Color.green(c), Color.blue(c))
          canvas.drawCircle(cos(a) * r, sin(a) * r + p * p * s * 0.22f, s * (0.08f * (1f - p * 0.4f)), fillPaint)
        }
      }

      LiveNatureFx.BROOM_SWEEP -> {
        val sweep = sin(tSec * 5.2f * k)
        canvas.save()
        canvas.translate(sweep * s * 0.35f, 0f)
        canvas.rotate(sweep * 16f)
        // Wooden broom handle
        fillPaint.color = Color.argb(alpha, 161, 98, 7)
        canvas.drawRoundRect(RectF(-s * 0.06f, -s * 0.85f, s * 0.06f, s * 0.05f), 6f, 6f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.06f, -s * 0.85f, s * 0.06f, s * 0.05f), 6f, 6f, outline(alpha, lineW * 0.8f))
        // Binding band
        fillPaint.color = Color.argb(alpha, 220, 38, 38)
        canvas.drawRoundRect(RectF(-s * 0.14f, s * 0.02f, s * 0.14f, s * 0.16f), 4f, 4f, fillPaint)
        // Golden straw bristles
        fillPaint.color = Color.argb(alpha, 234, 179, 8)
        val bristles = Path().apply {
          moveTo(-s * 0.12f, s * 0.16f); lineTo(s * 0.12f, s * 0.16f)
          lineTo(s * 0.36f, s * 0.68f); lineTo(-s * 0.36f, s * 0.68f); close()
        }
        canvas.drawPath(bristles, fillPaint); canvas.drawPath(bristles, outline(alpha, lineW))
        canvas.restore()
        // Swept dust clouds
        for (i in 0..3) {
          val p = (tSec * 1.3f * k + i * 0.25f) % 1f
          val dx = -sweep * s * 0.25f + (i - 1.5f) * s * 0.24f * p
          val dy = s * 0.64f - p * s * 0.28f
          fillPaint.color = Color.argb(((1f - p) * 0.62f * alpha).toInt(), 214, 211, 209)
          canvas.drawCircle(dx, dy, s * (0.08f + p * 0.14f), fillPaint)
        }
      }

      LiveNatureFx.VEG_CHOP_TADKA -> {
        // Wooden cutting board
        fillPaint.color = Color.argb(alpha, 180, 118, 60)
        canvas.drawRoundRect(RectF(-s * 0.72f, s * 0.22f, s * 0.72f, s * 0.48f), 10f, 10f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.72f, s * 0.22f, s * 0.72f, s * 0.48f), 10f, 10f, outline(alpha, lineW))
        // Carrot & greens slices
        fillPaint.color = Color.argb(alpha, 249, 115, 22)
        canvas.drawCircle(-s * 0.28f, s * 0.18f, s * 0.12f, fillPaint)
        fillPaint.color = Color.argb(alpha, 34, 197, 94)
        canvas.drawCircle(s * 0.12f, s * 0.18f, s * 0.11f, fillPaint)
        // Chopping knife motion
        val chop = abs(sin(tSec * 8f * k))
        canvas.save()
        canvas.translate(s * 0.10f, s * 0.14f - chop * s * 0.34f)
        canvas.rotate(-12f - chop * 18f)
        fillPaint.color = Color.argb(alpha, 226, 232, 240)
        canvas.drawRoundRect(RectF(-s * 0.48f, -s * 0.12f, s * 0.08f, s * 0.08f), 6f, 6f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.48f, -s * 0.12f, s * 0.08f, s * 0.08f), 6f, 6f, outline(alpha, lineW * 0.8f))
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawRoundRect(RectF(s * 0.08f, -s * 0.08f, s * 0.36f, s * 0.04f), 5f, 5f, fillPaint)
        canvas.restore()
        // Rising tadka sizzle sparks
        for (i in 0..4) {
          val p = (tSec * 1.4f + i * 0.21f) % 1f
          val sx = sin(tSec * 6f + i * 2f) * s * 0.35f
          val sy = -p * s * 0.72f
          fillPaint.color = Color.argb(((1f - p) * alpha).toInt(), 250, 204, 21)
          canvas.drawCircle(sx, sy, s * 0.055f, fillPaint)
        }
      }

      LiveNatureFx.MONEY_FLYING -> {
        for (i in 0..4) {
          val p = (tSec * 0.65f * k + i * 0.21f) % 1f
          val mx = (i - 2) * s * 0.26f + sin(tSec * 3.8f + i * 1.4f) * s * 0.22f
          val my = s * 0.55f - p * s * 1.35f
          canvas.save()
          canvas.translate(mx, my)
          canvas.rotate(sin(tSec * 4.5f + i) * 28f)
          fillPaint.color = Color.argb(((1f - p * 0.35f) * alpha).toInt(), 34, 197, 94)
          val r = RectF(-s * 0.24f, -s * 0.13f, s * 0.24f, s * 0.13f)
          canvas.drawRoundRect(r, 5f, 5f, fillPaint)
          canvas.drawRoundRect(r, 5f, 5f, outline(alpha, lineW * 0.7f))
          fillPaint.color = Color.argb(((1f - p * 0.35f) * alpha).toInt(), 220, 252, 231)
          canvas.drawCircle(0f, 0f, s * 0.07f, fillPaint)
          canvas.restore()
        }
      }

      LiveNatureFx.HAMMER_NAIL -> {
        // Wooden block + nail
        fillPaint.color = Color.argb(alpha, 146, 64, 14)
        canvas.drawRoundRect(RectF(-s * 0.55f, s * 0.30f, s * 0.55f, s * 0.62f), 8f, 8f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.55f, s * 0.30f, s * 0.55f, s * 0.62f), 8f, 8f, outline(alpha, lineW))
        val strikeCycle = (tSec * 1.8f * k) % 1f
        val swingDeg = if (strikeCycle < 0.7f) -42f + (strikeCycle / 0.7f) * 42f else 0f
        // Nail
        fillPaint.color = Color.argb(alpha, 203, 213, 225)
        canvas.drawRect(-s * 0.03f, s * 0.06f, s * 0.03f, s * 0.32f, fillPaint)
        canvas.drawRect(-s * 0.09f, s * 0.02f, s * 0.09f, s * 0.07f, fillPaint)
        // Hammer pivoting
        canvas.save()
        canvas.translate(-s * 0.45f, s * 0.10f)
        canvas.rotate(swingDeg)
        fillPaint.color = Color.argb(alpha, 161, 98, 7)
        canvas.drawRoundRect(RectF(0f, -s * 0.05f, s * 0.52f, s * 0.05f), 4f, 4f, fillPaint)
        fillPaint.color = Color.argb(alpha, 100, 116, 139)
        canvas.drawRoundRect(RectF(s * 0.38f, -s * 0.22f, s * 0.56f, s * 0.16f), 6f, 6f, fillPaint)
        canvas.drawRoundRect(RectF(s * 0.38f, -s * 0.22f, s * 0.56f, s * 0.16f), 6f, 6f, outline(alpha, lineW * 0.8f))
        canvas.restore()
        // Impact sparks
        if (strikeCycle > 0.68f) {
          strokePaint.color = Color.argb(alpha, 250, 204, 21)
          strokePaint.strokeWidth = lineW
          for (i in -2..2) {
            canvas.drawLine(0f, s * 0.02f, i * s * 0.14f, -s * 0.20f + abs(i) * s * 0.04f, strokePaint)
          }
        }
      }

      LiveNatureFx.PLANT_WATERING -> {
        // Sprouting green plant on right
        fillPaint.color = Color.argb(alpha, 22, 163, 74)
        canvas.drawRoundRect(RectF(s * 0.22f, s * 0.16f, s * 0.29f, s * 0.58f), 4f, 4f, fillPaint)
        canvas.drawOval(RectF(s * 0.04f, s * 0.04f, s * 0.26f, s * 0.22f), fillPaint)
        canvas.drawOval(RectF(s * 0.25f, s * 0.02f, s * 0.48f, s * 0.20f), fillPaint)
        // Tilting watering can on left
        val tilt = 16f + sin(tSec * 2.5f) * 6f
        canvas.save()
        canvas.translate(-s * 0.36f, -s * 0.28f)
        canvas.rotate(tilt)
        fillPaint.color = Color.argb(alpha, 14, 165, 233)
        canvas.drawRoundRect(RectF(-s * 0.26f, -s * 0.20f, s * 0.22f, s * 0.20f), 10f, 10f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.26f, -s * 0.20f, s * 0.22f, s * 0.20f), 10f, 10f, outline(alpha, lineW))
        canvas.drawLine(s * 0.20f, s * 0.04f, s * 0.46f, -s * 0.12f, outline(alpha, lineW * 1.4f))
        canvas.restore()
        // Pouring water droplets
        fillPaint.color = Color.argb((alpha * 0.85f).toInt(), 56, 189, 248)
        for (i in 0..5) {
          val p = (tSec * 1.5f * k + i * 0.18f) % 1f
          val wx = s * (0.04f + p * 0.24f) + (i % 2) * s * 0.06f
          val wy = -s * 0.24f + p * s * 0.68f
          canvas.drawCircle(wx, wy, s * 0.045f, fillPaint)
        }
      }

      LiveNatureFx.DOOR_KNOCK -> {
        val pulse = (tSec * 2.2f * k) % 1f
        val shake = if (pulse < 0.25f) sin(tSec * 55f) * s * 0.04f else 0f
        canvas.save()
        canvas.translate(shake, 0f)
        fillPaint.color = Color.argb(alpha, 146, 64, 14)
        canvas.drawRoundRect(RectF(-s * 0.42f, -s * 0.68f, s * 0.42f, s * 0.68f), 10f, 10f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.42f, -s * 0.68f, s * 0.42f, s * 0.68f), 10f, 10f, outline(alpha, lineW))
        fillPaint.color = Color.argb(alpha, 120, 53, 15)
        canvas.drawRoundRect(RectF(-s * 0.28f, -s * 0.52f, s * 0.28f, -s * 0.08f), 6f, 6f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.28f, s * 0.06f, s * 0.28f, s * 0.52f), 6f, 6f, fillPaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawCircle(s * 0.28f, 0f, s * 0.06f, fillPaint)
        canvas.restore()
        // Knock ring waves
        strokePaint.color = Color.argb(((1f - pulse) * alpha).toInt(), 254, 240, 138)
        strokePaint.strokeWidth = lineW
        canvas.drawCircle(0f, -s * 0.14f, s * (0.14f + pulse * 0.46f), strokePaint)
      }

      LiveNatureFx.BLOOD_FLOW -> {
        fillPaint.color = Color.argb(alpha, 185, 28, 28)
        // Pool at bottom
        canvas.drawOval(RectF(-s * 0.58f, s * 0.34f, s * 0.58f, s * 0.62f), fillPaint)
        fillPaint.color = Color.argb(alpha, 220, 38, 38)
        // Flowing crimson streams & falling drops
        for (i in -1..1) {
          val p = (tSec * 1.1f * k + (i + 1) * 0.32f) % 1f
          val sx = i * s * 0.22f
          canvas.drawRoundRect(RectF(sx - s * 0.06f, -s * 0.55f, sx + s * 0.06f, -s * 0.10f + p * s * 0.50f), 6f, 6f, fillPaint)
          canvas.drawCircle(sx, -s * 0.10f + p * s * 0.54f, s * 0.08f, fillPaint)
        }
      }

      LiveNatureFx.BULLET_BLOOD -> {
        val p = (tSec * 1.6f * k) % 1f
        // Fast golden bullet streak left -> center
        if (p < 0.45f) {
          val bx = -s * 0.90f + (p / 0.45f) * s * 0.90f
          fillPaint.color = Color.argb(alpha, 250, 204, 21)
          canvas.drawRoundRect(RectF(bx - s * 0.16f, -s * 0.04f, bx + s * 0.08f, s * 0.04f), 4f, 4f, fillPaint)
        }
        // Blood burst from impact point
        val splatP = ((p - 0.25f) / 0.75f).coerceIn(0f, 1f)
        fillPaint.color = Color.argb(((1f - splatP * 0.35f) * alpha).toInt(), 220, 38, 38)
        canvas.drawCircle(0f, 0f, s * (0.10f + splatP * 0.18f), fillPaint)
        for (i in 0..8) {
          val ang = -0.75f + (i / 8f) * 1.5f
          val dist = s * (0.14f + splatP * 0.76f)
          val dx = cos(ang) * dist
          val dy = sin(ang) * dist + splatP * splatP * s * 0.26f
          canvas.drawCircle(dx, dy, s * (0.09f - splatP * 0.04f), fillPaint)
        }
      }

      LiveNatureFx.KNIFE_CUT_BLOOD -> {
        val p = (tSec * 1.4f * k) % 1f
        // Glinting white-silver slash arc
        val slashAlpha = ((1f - p * 0.55f) * alpha).toInt().coerceIn(0, 255)
        strokePaint.color = Color.argb(slashAlpha, 241, 245, 249)
        strokePaint.strokeWidth = (s * 0.10f * (1f - p * 0.5f)).coerceAtLeast(2f)
        canvas.drawLine(-s * 0.65f, -s * 0.48f, s * 0.65f, s * 0.48f, strokePaint)
        // Crimson gash + flying droplets
        fillPaint.color = Color.argb(alpha, 185, 28, 28)
        val gash = Path().apply {
          moveTo(-s * 0.48f, -s * 0.35f)
          quadTo(0f, -s * 0.10f, s * 0.48f, s * 0.35f)
          quadTo(0f, s * 0.12f, -s * 0.48f, -s * 0.35f)
          close()
        }
        canvas.drawPath(gash, fillPaint)
        fillPaint.color = Color.argb(((1f - p * 0.4f) * alpha).toInt(), 220, 38, 38)
        for (i in 0..5) {
          val dx = (i - 2.5f) * s * 0.20f
          val dy = (i - 2.5f) * s * 0.14f + p * s * 0.52f
          canvas.drawCircle(dx, dy, s * 0.065f, fillPaint)
        }
      }

      else -> Unit
    }
    resetPaints()
  }
}
