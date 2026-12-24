package com.example.studio.render

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.studio.model.ColorFilterPreset
import com.example.studio.model.LiveNatureFx
import com.example.studio.model.OverlayEffectPreset
import com.example.studio.model.ParticlePreset
import com.example.studio.model.StickerPreset
import com.example.studio.timeline.EvaluatedElementState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders deterministic frame-accurate Particle FX (10), Animated Stickers (20, incl. PNG props),
 * Project Color Filters (7), Cinematic Overlays (7), and Clip Transitions.
 */
object VideoEffectsRenderer {

  private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeCap = Paint.Cap.ROUND
  }
  private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
  private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    textAlign = Paint.Align.CENTER
  }
  private val stickerBitmapCache = mutableMapOf<String, Bitmap>()

  private fun resetPaints() {
    fillPaint.shader = null
    fillPaint.colorFilter = null
    fillPaint.alpha = 255
    strokePaint.shader = null
    strokePaint.colorFilter = null
    strokePaint.alpha = 255
    bitmapPaint.alpha = 255
    bitmapPaint.colorFilter = null
  }

  private fun getStickerBitmap(context: Context, drawableName: String): Bitmap? {
    stickerBitmapCache[drawableName]?.let { return it }
    val resId = context.resources.getIdentifier(drawableName, "drawable", context.packageName)
    if (resId == 0) return null
    val bmp = BitmapFactory.decodeResource(context.resources, resId) ?: return null
    if (stickerBitmapCache.size > 24) stickerBitmapCache.clear()
    stickerBitmapCache[drawableName] = bmp
    return bmp
  }

  private fun hash01(seed: Int): Float {
    var x = seed * 747796405 + 289133645
    x = ((x ushr ((x ushr 28) + 4)) xor x) * 277803737
    x = (x ushr 22) xor x
    return (abs(x) % 10000) / 10000f
  }

  fun drawParticles(
    canvas: Canvas,
    widthPx: Float,
    heightPx: Float,
    state: EvaluatedElementState,
    timeMs: Long,
    customBmp: Bitmap? = null,
  ) {
    val el = state.element
    val tSec = ((timeMs - el.startMs).coerceAtLeast(0L) * el.speed) / 1000f
    val intensity = el.particleIntensity.coerceIn(0.1f, 1.5f)
    val count = (36 * intensity).toInt().coerceIn(8, 72)
    val alpha = (255 * state.opacity).toInt().coerceIn(0, 255)
    if (alpha == 0) return
    resetPaints()
    val baseSeed = el.id.hashCode()

    if (customBmp != null) {
      val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha }
      val sizeBase = heightPx * 0.045f * state.worldScale
      for (i in 0 until (count * 0.65f).toInt().coerceAtLeast(6)) {
        val rx = hash01(baseSeed + i * 17)
        val spd = 0.18f + hash01(baseSeed + i * 31) * 0.25f
        val yFrac = (hash01(baseSeed + i * 43) + tSec * spd) % 1.15f - 0.08f
        val x = rx * widthPx + sin(tSec * 2.4f + i) * widthPx * 0.03f
        val y = yFrac * heightPx
        val r = sizeBase * (0.7f + 0.6f * hash01(baseSeed + i * 59))
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(tSec * 65f + i * 41f)
        canvas.drawBitmap(customBmp, null, RectF(-r, -r, r, r), bmpPaint)
        canvas.restore()
      }
      return
    }

    when (el.particlePreset) {
      ParticlePreset.RAIN -> {
        strokePaint.color = Color.argb((alpha * 0.72f).toInt(), 186, 230, 253)
        strokePaint.strokeWidth = (heightPx * 0.0035f).coerceIn(1.5f, 4f)
        for (i in 0 until count) {
          val rx = hash01(baseSeed + i * 17)
          val spd = 0.85f + hash01(baseSeed + i * 31) * 0.65f
          val yFrac = (hash01(baseSeed + i * 43) + tSec * spd) % 1.15f - 0.1f
          val x = ((rx + tSec * 0.15f) % 1.1f) * widthPx
          val y = yFrac * heightPx
          canvas.drawLine(x, y, x - heightPx * 0.015f, y + heightPx * 0.045f, strokePaint)
        }
      }
      ParticlePreset.SNOW -> {
        fillPaint.color = Color.argb((alpha * 0.85f).toInt(), 248, 250, 252)
        for (i in 0 until count) {
          val rx = hash01(baseSeed + i * 19)
          val spd = 0.16f + hash01(baseSeed + i * 29) * 0.22f
          val yFrac = (hash01(baseSeed + i * 41) + tSec * spd) % 1.1f - 0.05f
          val drift = sin(tSec * 2.1f + i) * widthPx * 0.025f
          val r = (heightPx * (0.004f + hash01(baseSeed + i * 53) * 0.007f)).coerceAtLeast(2f)
          canvas.drawCircle(rx * widthPx + drift, yFrac * heightPx, r, fillPaint)
        }
      }
      ParticlePreset.LEAVES -> {
        val cols = listOf(Color.rgb(234, 88, 12), Color.rgb(217, 119, 6), Color.rgb(180, 83, 9), Color.rgb(220, 38, 38))
        for (i in 0 until (count * 0.7f).toInt()) {
          val rx = hash01(baseSeed + i * 23)
          val spd = 0.20f + hash01(baseSeed + i * 37) * 0.22f
          val yFrac = (hash01(baseSeed + i * 59) + tSec * spd) % 1.1f - 0.05f
          val x = ((rx + tSec * 0.12f) % 1.1f) * widthPx + sin(tSec * 3f + i) * widthPx * 0.03f
          val y = yFrac * heightPx
          fillPaint.color = cols[i % cols.size]
          fillPaint.alpha = alpha
          canvas.save()
          canvas.translate(x, y)
          canvas.rotate(tSec * 90f + i * 47f)
          val r = heightPx * 0.015f
          canvas.drawOval(RectF(-r, -r * 0.55f, r, r * 0.55f), fillPaint)
          canvas.restore()
        }
      }
      ParticlePreset.CONFETTI -> {
        val cols = listOf(Color.rgb(34, 211, 238), Color.rgb(250, 204, 21), Color.rgb(244, 114, 182), Color.rgb(52, 211, 153))
        for (i in 0 until count) {
          val rx = hash01(baseSeed + i * 13)
          val spd = 0.30f + hash01(baseSeed + i * 27) * 0.30f
          val yFrac = (hash01(baseSeed + i * 61) + tSec * spd) % 1.1f - 0.05f
          val x = rx * widthPx + sin(tSec * 4f + i) * widthPx * 0.02f
          val y = yFrac * heightPx
          fillPaint.color = cols[i % cols.size]
          fillPaint.alpha = alpha
          canvas.save()
          canvas.translate(x, y)
          canvas.rotate(tSec * 160f + i * 33f)
          val w = heightPx * 0.014f
          canvas.drawRect(-w, -w * 0.5f, w, w * 0.5f, fillPaint)
          canvas.restore()
        }
      }
      ParticlePreset.SPARKLES -> {
        for (i in 0 until count) {
          val x = hash01(baseSeed + i * 11) * widthPx
          val y = hash01(baseSeed + i * 19) * heightPx
          val pulse = 0.3f + 0.7f * abs(sin(tSec * 3.5f + i * 1.1f))
          fillPaint.color = Color.argb((alpha * pulse).toInt(), 254, 240, 138)
          val r = heightPx * 0.014f * pulse
          canvas.drawCircle(x, y, r * 0.45f, fillPaint)
          canvas.drawRect(x - r, y - 1.5f, x + r, y + 1.5f, fillPaint)
          canvas.drawRect(x - 1.5f, y - r, x + 1.5f, y + r, fillPaint)
        }
      }
      ParticlePreset.HEARTS -> {
        for (i in 0 until (count * 0.65f).toInt()) {
          val rx = hash01(baseSeed + i * 29)
          val spd = 0.18f + hash01(baseSeed + i * 41) * 0.18f
          val yFrac = 1.05f - ((hash01(baseSeed + i * 47) + tSec * spd) % 1.15f)
          val x = rx * widthPx + sin(tSec * 2.5f + i) * widthPx * 0.02f
          val y = yFrac * heightPx
          fillPaint.color = Color.argb((alpha * 0.85f).toInt(), 244, 63, 94)
          val r = heightPx * 0.018f
          canvas.drawCircle(x - r * 0.4f, y - r * 0.2f, r * 0.48f, fillPaint)
          canvas.drawCircle(x + r * 0.4f, y - r * 0.2f, r * 0.48f, fillPaint)
          val tri = Path().apply {
            moveTo(x - r * 0.86f, y - r * 0.05f); lineTo(x + r * 0.86f, y - r * 0.05f); lineTo(x, y + r * 0.9f); close()
          }
          canvas.drawPath(tri, fillPaint)
        }
      }
      ParticlePreset.FIRE_EMBERS -> {
        for (i in 0 until count) {
          val rx = hash01(baseSeed + i * 31)
          val spd = 0.28f + hash01(baseSeed + i * 43) * 0.35f
          val yFrac = 1.05f - ((hash01(baseSeed + i * 53) + tSec * spd) % 1.15f)
          val x = rx * widthPx + sin(tSec * 5f + i) * widthPx * 0.02f
          val y = yFrac * heightPx
          fillPaint.color = if (i % 2 == 0) Color.argb(alpha, 249, 115, 22) else Color.argb(alpha, 250, 204, 21)
          canvas.drawCircle(x, y, heightPx * 0.007f, fillPaint)
        }
      }
      ParticlePreset.SMOKE_MIST -> {
        for (i in 0 until 14) {
          val rx = (hash01(baseSeed + i * 21) + tSec * 0.06f) % 1.2f - 0.1f
          val ry = 0.65f + hash01(baseSeed + i * 33) * 0.35f
          fillPaint.color = Color.argb((alpha * 0.16f).toInt(), 226, 232, 240)
          canvas.drawOval(RectF(rx * widthPx - widthPx * 0.16f, ry * heightPx - heightPx * 0.08f, rx * widthPx + widthPx * 0.16f, ry * heightPx + heightPx * 0.08f), fillPaint)
        }
      }
      ParticlePreset.DUST_WIND -> {
        strokePaint.color = Color.argb((alpha * 0.45f).toInt(), 254, 243, 199)
        strokePaint.strokeWidth = (heightPx * 0.004f).coerceAtLeast(2f)
        for (i in 0 until 18) {
          val x = ((hash01(baseSeed + i * 19) + tSec * 0.9f) % 1.3f - 0.2f) * widthPx
          val y = hash01(baseSeed + i * 37) * heightPx
          canvas.drawLine(x, y, x + widthPx * 0.12f, y + sin(tSec * 3f + i) * 6f, strokePaint)
        }
      }
      ParticlePreset.SPEED_LINES -> {
        val cx = widthPx * 0.5f
        val cy = heightPx * 0.5f
        strokePaint.color = Color.argb((alpha * 0.55f).toInt(), 255, 255, 255)
        strokePaint.strokeWidth = (heightPx * 0.005f).coerceAtLeast(2f)
        for (i in 0 until 24) {
          val a = (i / 24f) * 2f * PI.toFloat() + (tSec * 0.2f)
          val inner = minOf(widthPx, heightPx) * (0.34f + 0.08f * sin(tSec * 14f + i))
          val outer = maxOf(widthPx, heightPx) * 0.78f
          canvas.drawLine(cx + cos(a) * inner, cy + sin(a) * inner, cx + cos(a) * outer, cy + sin(a) * outer, strokePaint)
        }
      }
    }
  }

  fun drawLiveNatureFx(
    canvas: Canvas,
    state: EvaluatedElementState,
    stageH: Float,
    timeMs: Long,
  ) {
    val el = state.element
    val alpha = (255 * state.opacity).toInt().coerceIn(0, 255)
    if (alpha == 0) return
    resetPaints()
    val tSec = ((timeMs - el.startMs).coerceAtLeast(0L) * el.speed) / 1000f
    val s = stageH * 0.16f * state.worldScale
    val k = el.fxIntensity.coerceIn(0.2f, 1.5f)

    canvas.save()
    canvas.translate(state.worldX, state.worldY)
    canvas.rotate(state.worldRotationDeg)
    canvas.scale(if (state.flipX) -1f else 1f, if (el.flipY) -1f else 1f)

    when (el.liveNatureFx) {
      LiveNatureFx.FIRE_FLAME -> {
        // Warm glow halo
        fillPaint.shader = RadialGradient(
          0f, -s * 0.45f, s * 1.1f * k,
          intArrayOf(Color.argb((alpha * 0.45f).toInt(), 251, 146, 60), Color.TRANSPARENT),
          floatArrayOf(0f, 1f), Shader.TileMode.CLAMP,
        )
        canvas.drawCircle(0f, -s * 0.45f, s * 1.1f * k, fillPaint)
        fillPaint.shader = null

        // Charred wood logs at base
        fillPaint.color = Color.argb(alpha, 92, 40, 12)
        canvas.drawRoundRect(RectF(-s * 0.48f, -s * 0.08f, s * 0.48f, s * 0.12f), 8f, 8f, fillPaint)

        // Outer orange tongues + middle bright amber + inner yellow core
        for (layer in 0..2) {
          val sway = sin(tSec * (7.5f + layer * 2.2f) + layer) * s * 0.12f
          val height = s * (1.05f - layer * 0.24f) * (0.9f + 0.14f * sin(tSec * 11f + layer * 2)) * k
          val halfW = s * (0.42f - layer * 0.10f)
          fillPaint.color = when (layer) {
            0 -> Color.argb(alpha, 239, 68, 68)
            1 -> Color.argb(alpha, 249, 115, 22)
            else -> Color.argb(alpha, 253, 224, 71)
          }
          val flame = Path().apply {
            moveTo(-halfW, 0f)
            cubicTo(-halfW * 1.1f, -height * 0.45f, sway - halfW * 0.3f, -height * 0.85f, sway, -height)
            cubicTo(sway + halfW * 0.4f, -height * 0.80f, halfW * 1.05f, -height * 0.42f, halfW, 0f)
            close()
          }
          canvas.drawPath(flame, fillPaint)
        }
        // Rising embers
        for (i in 0..5) {
          val prog = (tSec * 0.9f + i * 0.17f) % 1f
          val ex = sin(tSec * 5f + i * 2.3f) * s * 0.35f
          val ey = -prog * s * 1.45f
          fillPaint.color = Color.argb(((1f - prog) * alpha).toInt(), 254, 240, 138)
          canvas.drawCircle(ex, ey, s * 0.04f, fillPaint)
        }
      }

      LiveNatureFx.FLOWING_WATER -> {
        val w = s * 1.85f
        val h = s * 0.55f
        fillPaint.color = Color.argb((alpha * 0.82f).toInt(), 14, 165, 233)
        canvas.drawRoundRect(RectF(-w * 0.5f, -h * 0.5f, w * 0.5f, h * 0.5f), h * 0.35f, h * 0.35f, fillPaint)
        strokePaint.color = Color.argb((alpha * 0.9f).toInt(), 224, 242, 254)
        strokePaint.strokeWidth = (s * 0.055f).coerceAtLeast(2f)
        for (row in -1..1) {
          val ry = row * h * 0.24f
          val shift = ((tSec * 0.85f * k + row * 0.33f) % 1f) * w * 0.5f
          for (seg in -1..1) {
            val sx = -w * 0.38f + seg * w * 0.38f + shift
            if (sx in -w * 0.45f..w * 0.38f) {
              val wave = Path().apply {
                moveTo(sx, ry)
                quadTo(sx + w * 0.08f, ry - h * 0.12f, sx + w * 0.16f, ry)
              }
              canvas.drawPath(wave, strokePaint)
            }
          }
        }
      }

      LiveNatureFx.BLOWING_WIND -> {
        strokePaint.color = Color.argb((alpha * 0.78f).toInt(), 224, 242, 254)
        strokePaint.strokeWidth = (s * 0.05f).coerceAtLeast(2f)
        for (i in 0..2) {
          val phase = (tSec * 0.9f * k + i * 0.35f) % 1f
          val ox = (-0.8f + phase * 1.6f) * s
          val oy = (i - 1) * s * 0.32f
          val streak = Path().apply {
            moveTo(ox - s * 0.45f, oy)
            quadTo(ox, oy - s * 0.10f * sin(tSec * 4f + i), ox + s * 0.45f, oy)
            cubicTo(ox + s * 0.62f, oy, ox + s * 0.62f, oy - s * 0.22f, ox + s * 0.42f, oy - s * 0.20f)
          }
          canvas.drawPath(streak, strokePaint)
          // Flying leaf
          fillPaint.color = Color.argb(alpha, 34, 197, 94)
          canvas.save()
          canvas.translate(ox + s * 0.25f, oy + s * 0.12f)
          canvas.rotate(tSec * 220f + i * 60f)
          canvas.drawOval(RectF(-s * 0.09f, -s * 0.045f, s * 0.09f, s * 0.045f), fillPaint)
          canvas.restore()
        }
      }

      LiveNatureFx.FALLING_RAIN -> {
        // Dark rain cloud top + falling raindrops below
        fillPaint.color = Color.argb(alpha, 100, 116, 139)
        canvas.drawCircle(-s * 0.42f, -s * 0.72f, s * 0.32f, fillPaint)
        canvas.drawCircle(0f, -s * 0.85f, s * 0.40f, fillPaint)
        canvas.drawCircle(s * 0.42f, -s * 0.70f, s * 0.30f, fillPaint)
        strokePaint.color = Color.argb((alpha * 0.85f).toInt(), 125, 211, 252)
        strokePaint.strokeWidth = (s * 0.038f).coerceAtLeast(2f)
        for (i in 0 until 12) {
          val rx = -s * 0.62f + (i / 11f) * s * 1.24f
          val prog = (tSec * 1.4f * k + i * 0.19f) % 1f
          val ry = -s * 0.50f + prog * s * 1.25f
          canvas.drawLine(rx, ry, rx - s * 0.06f, ry + s * 0.18f, strokePaint)
        }
      }

      LiveNatureFx.DRIFTING_CLOUD -> {
        val driftX = sin(tSec * 0.7f * k) * s * 0.24f
        val puff = 1f + 0.04f * sin(tSec * 1.6f)
        canvas.translate(driftX, 0f)
        canvas.scale(puff, puff)
        fillPaint.color = Color.argb((alpha * 0.94f).toInt(), 248, 250, 252)
        canvas.drawCircle(-s * 0.52f, s * 0.06f, s * 0.36f, fillPaint)
        canvas.drawCircle(-s * 0.12f, -s * 0.18f, s * 0.46f, fillPaint)
        canvas.drawCircle(s * 0.34f, -s * 0.08f, s * 0.40f, fillPaint)
        canvas.drawCircle(s * 0.64f, s * 0.10f, s * 0.28f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.78f, -s * 0.04f, s * 0.78f, s * 0.42f), s * 0.22f, s * 0.22f, fillPaint)
      }

      LiveNatureFx.RISING_SMOKE -> {
        for (i in 0 until 6) {
          val prog = (tSec * 0.55f * k + i / 6f) % 1f
          val sx = sin(tSec * 2.2f + i * 1.4f) * s * 0.24f * (0.4f + prog)
          val sy = -prog * s * 1.65f
          val r = s * (0.18f + prog * 0.42f)
          fillPaint.color = Color.argb(((1f - prog) * 0.72f * alpha).toInt(), 203, 213, 225)
          canvas.drawCircle(sx, sy, r, fillPaint)
        }
      }
      else -> ExpandedLiveFxRenderer.drawExtraLiveFx(canvas, el.liveNatureFx, s, k, tSec, alpha)
    }
    resetPaints()
    canvas.restore()
  }

  fun drawSticker(
    context: Context,
    canvas: Canvas,
    state: EvaluatedElementState,
    stageH: Float,
    timeMs: Long,
  ) {
    val el = state.element
    val alpha = (255 * state.opacity).toInt().coerceIn(0, 255)
    if (alpha == 0) return
    resetPaints()
    val isPngAsset = el.stickerPreset.drawableName != null
    val s = stageH * 0.11f * state.worldScale
    val bounce = if (isPngAsset) 1f else 1f + 0.05f * sin(((timeMs - el.startMs).coerceAtLeast(0L)) * 0.006f)

    canvas.save()
    canvas.translate(state.worldX, state.worldY)
    canvas.rotate(state.worldRotationDeg)
    canvas.scale(bounce * (if (state.flipX) -1f else 1f), bounce * (if (el.flipY) -1f else 1f))
    strokePaint.color = Color.argb(alpha, 15, 23, 42)
    strokePaint.strokeWidth = (s * 0.06f).coerceIn(2f, 5f)

    val pngName = el.stickerPreset.drawableName
    if (pngName != null) {
      val bmp = getStickerBitmap(context, pngName)
      if (bmp != null) {
        val aspect = bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()
        val h = s * 2.4f
        val w = h * aspect
        bitmapPaint.alpha = alpha
        canvas.drawBitmap(bmp, null, RectF(-w * 0.5f, -h * 0.5f, w * 0.5f, h * 0.5f), bitmapPaint)
      }
      resetPaints()
      canvas.restore()
      return
    }

    when (el.stickerPreset) {
      StickerPreset.SPEECH_BUBBLE -> {
        fillPaint.color = Color.argb(alpha, 255, 255, 255)
        canvas.drawRoundRect(RectF(-s * 1.15f, -s * 0.65f, s * 1.15f, s * 0.45f), s * 0.28f, s * 0.28f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 1.15f, -s * 0.65f, s * 1.15f, s * 0.45f), s * 0.28f, s * 0.28f, strokePaint)
        val tail = Path().apply { moveTo(-s * 0.35f, s * 0.42f); lineTo(-s * 0.58f, s * 0.85f); lineTo(-s * 0.02f, s * 0.42f); close() }
        canvas.drawPath(tail, fillPaint)
        canvas.drawPath(tail, strokePaint)
        textPaint.color = Color.argb(alpha, 15, 23, 42)
        textPaint.textSize = s * 0.38f
        canvas.drawText(el.textContent.ifBlank { "Hello!" }, 0f, s * 0.02f, textPaint)
      }
      StickerPreset.THOUGHT_CLOUD -> {
        fillPaint.color = Color.argb(alpha, 248, 250, 252)
        canvas.drawCircle(-s * 0.45f, 0f, s * 0.42f, fillPaint)
        canvas.drawCircle(s * 0.45f, 0f, s * 0.42f, fillPaint)
        canvas.drawCircle(0f, -s * 0.20f, s * 0.52f, fillPaint)
        canvas.drawCircle(0f, s * 0.10f, s * 0.46f, fillPaint)
        canvas.drawCircle(-s * 0.45f, s * 0.68f, s * 0.14f, fillPaint)
        canvas.drawCircle(-s * 0.65f, s * 0.92f, s * 0.08f, fillPaint)
        textPaint.color = Color.argb(alpha, 30, 41, 59)
        textPaint.textSize = s * 0.34f
        canvas.drawText("Hmm?", 0f, s * 0.04f, textPaint)
      }
      StickerPreset.COMIC_POW, StickerPreset.COMIC_WOW, StickerPreset.LAUGH_EMOJI -> {
        val bgCol = when (el.stickerPreset) {
          StickerPreset.COMIC_POW -> Color.argb(alpha, 239, 68, 68)
          StickerPreset.COMIC_WOW -> Color.argb(alpha, 250, 204, 21)
          else -> Color.argb(alpha, 34, 211, 238)
        }
        val star = Path()
        for (i in 0 until 16) {
          val a = (i / 16f) * 2f * PI.toFloat()
          val r = if (i % 2 == 0) s * 1.05f else s * 0.65f
          if (i == 0) star.moveTo(cos(a) * r, sin(a) * r * 0.72f) else star.lineTo(cos(a) * r, sin(a) * r * 0.72f)
        }
        star.close()
        fillPaint.color = bgCol
        canvas.drawPath(star, fillPaint)
        canvas.drawPath(star, strokePaint)
        textPaint.color = Color.argb(alpha, 15, 23, 42)
        textPaint.textSize = s * 0.46f
        val lbl = when (el.stickerPreset) {
          StickerPreset.COMIC_POW -> "POW!"
          StickerPreset.COMIC_WOW -> "WOW!"
          else -> "HAHA!"
        }
        canvas.drawText(lbl, 0f, s * 0.14f, textPaint)
      }
      StickerPreset.ARROW_POINTER -> {
        fillPaint.color = Color.argb(alpha, 239, 68, 68)
        val arr = Path().apply {
          moveTo(-s * 0.95f, -s * 0.24f); lineTo(s * 0.25f, -s * 0.24f); lineTo(s * 0.25f, -s * 0.54f)
          lineTo(s * 0.95f, 0f); lineTo(s * 0.25f, s * 0.54f); lineTo(s * 0.25f, s * 0.24f)
          lineTo(-s * 0.95f, s * 0.24f); close()
        }
        canvas.drawPath(arr, fillPaint)
        canvas.drawPath(arr, strokePaint)
      }
      StickerPreset.STAR_BADGE -> {
        val star = Path()
        for (i in 0 until 10) {
          val a = -PI.toFloat() / 2f + (i / 10f) * 2f * PI.toFloat()
          val r = if (i % 2 == 0) s * 0.78f else s * 0.36f
          if (i == 0) star.moveTo(cos(a) * r, sin(a) * r) else star.lineTo(cos(a) * r, sin(a) * r)
        }
        star.close()
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawPath(star, fillPaint)
        canvas.drawPath(star, strokePaint)
      }
      StickerPreset.HEART_BADGE -> {
        fillPaint.color = Color.argb(alpha, 244, 63, 94)
        canvas.drawCircle(-s * 0.32f, -s * 0.16f, s * 0.38f, fillPaint)
        canvas.drawCircle(s * 0.32f, -s * 0.16f, s * 0.38f, fillPaint)
        val tri = Path().apply { moveTo(-s * 0.68f, -s * 0.02f); lineTo(s * 0.68f, -s * 0.02f); lineTo(0f, s * 0.72f); close() }
        canvas.drawPath(tri, fillPaint)
      }
      StickerPreset.CROWN_KING -> {
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        val cr = Path().apply {
          moveTo(-s * 0.72f, s * 0.36f); lineTo(-s * 0.82f, -s * 0.36f); lineTo(-s * 0.35f, s * 0.02f)
          lineTo(0f, -s * 0.56f); lineTo(s * 0.35f, s * 0.02f); lineTo(s * 0.82f, -s * 0.36f)
          lineTo(s * 0.72f, s * 0.36f); close()
        }
        canvas.drawPath(cr, fillPaint)
        canvas.drawPath(cr, strokePaint)
      }
      StickerPreset.SUBSCRIBE_BELL -> {
        fillPaint.color = Color.argb(alpha, 220, 38, 38)
        canvas.drawRoundRect(RectF(-s * 1.15f, -s * 0.42f, s * 1.15f, s * 0.42f), 14f, 14f, fillPaint)
        textPaint.color = Color.argb(alpha, 255, 255, 255)
        textPaint.textSize = s * 0.36f
        canvas.drawText("LIKE + SUB", 0f, s * 0.12f, textPaint)
      }
      else -> Unit
    }
    resetPaints()
    canvas.restore()
  }

  fun drawProjectFilterAndOverlay(
    canvas: Canvas,
    w: Float,
    h: Float,
    filter: ColorFilterPreset,
    overlay: OverlayEffectPreset,
    intensity: Float,
    timeMs: Long,
  ) {
    resetPaints()
    val k = intensity.coerceIn(0f, 1f)
    when (filter) {
      ColorFilterPreset.NORMAL -> Unit
      ColorFilterPreset.WARM_GOLDEN -> {
        fillPaint.color = Color.argb((64 * k).toInt(), 251, 146, 60)
        canvas.drawRect(0f, 0f, w, h, fillPaint)
      }
      ColorFilterPreset.COOL_NIGHT -> {
        fillPaint.color = Color.argb((88 * k).toInt(), 15, 23, 62)
        canvas.drawRect(0f, 0f, w, h, fillPaint)
      }
      ColorFilterPreset.VINTAGE_SEPIA -> {
        fillPaint.color = Color.argb((82 * k).toInt(), 146, 84, 28)
        canvas.drawRect(0f, 0f, w, h, fillPaint)
      }
      ColorFilterPreset.NOIR_BW -> {
        fillPaint.color = Color.argb((110 * k).toInt(), 24, 24, 27)
        canvas.drawRect(0f, 0f, w, h, fillPaint)
      }
      ColorFilterPreset.CARTOON_POP -> {
        fillPaint.color = Color.argb((32 * k).toInt(), 34, 211, 238)
        canvas.drawRect(0f, 0f, w, h, fillPaint)
      }
      ColorFilterPreset.SUNSET_GLOW -> {
        fillPaint.color = Color.argb((74 * k).toInt(), 244, 63, 94)
        canvas.drawRect(0f, 0f, w, h, fillPaint)
      }
    }

    when (overlay) {
      OverlayEffectPreset.NONE -> Unit
      OverlayEffectPreset.VIGNETTE -> {
        val rad = maxOf(w, h) * 0.72f
        fillPaint.shader = RadialGradient(
          w * 0.5f, h * 0.5f, rad,
          intArrayOf(Color.TRANSPARENT, Color.argb((185 * k).toInt(), 0, 0, 0)),
          floatArrayOf(0.45f, 1.0f),
          Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, w, h, fillPaint)
        fillPaint.shader = null
      }
      OverlayEffectPreset.CINEMA_BARS -> {
        val barH = h * (0.06f + 0.06f * k)
        fillPaint.color = Color.BLACK
        canvas.drawRect(0f, 0f, w, barH, fillPaint)
        canvas.drawRect(0f, h - barH, w, h, fillPaint)
      }
      OverlayEffectPreset.FILM_GRAIN -> {
        val seed = (timeMs / 40L).toInt()
        fillPaint.color = Color.argb((60 * k).toInt(), 255, 255, 255)
        for (i in 0 until 45) {
          val x = hash01(seed + i * 17) * w
          val y = hash01(seed + i * 31) * h
          canvas.drawRect(x, y, x + 2.5f, y + 2.5f, fillPaint)
        }
      }
      OverlayEffectPreset.SUNBEAM -> {
        fillPaint.shader = RadialGradient(
          w * 0.1f, 0f, maxOf(w, h) * 0.75f,
          intArrayOf(Color.argb((110 * k).toInt(), 254, 240, 138), Color.TRANSPARENT),
          floatArrayOf(0f, 1f),
          Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, w, h, fillPaint)
        fillPaint.shader = null
      }
      OverlayEffectPreset.LIGHTNING_FLASH -> {
        val mod = (timeMs % 2400L)
        if (mod in 0L..120L || mod in 180L..260L) {
          fillPaint.color = Color.argb((170 * k).toInt(), 240, 249, 255)
          canvas.drawRect(0f, 0f, w, h, fillPaint)
        }
      }
      OverlayEffectPreset.SPOTLIGHT -> {
        fillPaint.shader = RadialGradient(
          w * 0.5f, h * 0.45f, minOf(w, h) * 0.52f,
          intArrayOf(Color.TRANSPARENT, Color.argb((205 * k).toInt(), 2, 6, 23)),
          floatArrayOf(0.35f, 1.0f),
          Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, w, h, fillPaint)
        fillPaint.shader = null
      }
    }
  }
}
