package com.example.studio.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.studio.model.PropCategory
import com.example.studio.timeline.EvaluatedElementState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders all 38+ daily-life attachable props (Fruits, Veg, Jhola, Thaila, Balti, Dibba,
 * Lathi, Banduk, Talwar, Tools, Kitchen/Daily) and all 31 rigged vehicles/aircraft with
 * spinning wheels and rotors.
 */
object PropAndVehicleRenderer {

  private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeCap = Paint.Cap.ROUND
    strokeJoin = Paint.Join.ROUND
  }

  internal fun applyTint(baseColor: Int, tintHex: Long, alpha: Int, strength: Float = 0.68f): Int {
    if (tintHex == 0L) {
      return Color.argb(alpha, Color.red(baseColor), Color.green(baseColor), Color.blue(baseColor))
    }
    val tintInt = tintHex.toInt()
    val r = (Color.red(baseColor) * (1f - strength) + Color.red(tintInt) * strength).toInt().coerceIn(0, 255)
    val g = (Color.green(baseColor) * (1f - strength) + Color.green(tintInt) * strength).toInt().coerceIn(0, 255)
    val b = (Color.blue(baseColor) * (1f - strength) + Color.blue(tintInt) * strength).toInt().coerceIn(0, 255)
    return Color.argb(alpha, r, g, b)
  }

  fun drawPropOrVehicle(
    canvas: Canvas,
    state: EvaluatedElementState,
    stageH: Float,
  ) {
    val alpha = (255 * state.opacity).toInt().coerceIn(0, 255)
    if (alpha == 0) return
    val el = state.element
    val s = stageH * 0.14f * state.worldScale
    val tint = el.colorTintHex
    val front = el.isFrontView

    canvas.save()
    canvas.translate(state.worldX, state.worldY)
    canvas.rotate(state.worldRotationDeg)
    canvas.scale(if (state.flipX) -1f else 1f, if (el.flipY) -1f else 1f)

    fillPaint.shader = null
    fillPaint.colorFilter = null
    strokePaint.shader = null
    strokePaint.colorFilter = null
    strokePaint.color = Color.argb(alpha, 18, 20, 28)
    strokePaint.strokeWidth = (s * 0.045f).coerceIn(2.2f, 5.2f)

    when (el.propCategory) {
      // ======== FRUITS & VEGETABLES ========
      PropCategory.AAM_MANGO -> {
        val p = Path().apply {
          moveTo(0f, -s * 0.24f)
          cubicTo(s * 0.24f, -s * 0.22f, s * 0.22f, s * 0.16f, -s * 0.02f, s * 0.24f)
          cubicTo(-s * 0.20f, s * 0.22f, -s * 0.16f, -s * 0.18f, 0f, -s * 0.24f)
        }
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawPath(p, fillPaint)
        canvas.drawPath(p, strokePaint)
        fillPaint.color = Color.argb(alpha, 22, 163, 74)
        canvas.drawOval(RectF(0f, -s * 0.30f, s * 0.16f, -s * 0.20f), fillPaint)
      }
      PropCategory.KELA_BANANA -> {
        fillPaint.color = Color.argb(alpha, 253, 224, 71)
        for (i in 0..2) {
          canvas.save()
          canvas.translate((i - 1) * s * 0.09f, 0f)
          canvas.rotate((i - 1) * 14f)
          canvas.drawArc(RectF(-s * 0.18f, -s * 0.28f, s * 0.22f, s * 0.26f), -65f, 150f, false, strokePaint)
          val b = Path().apply {
            moveTo(-s * 0.04f, -s * 0.26f)
            quadTo(s * 0.20f, 0f, -s * 0.06f, s * 0.25f)
            quadTo(s * 0.08f, 0f, -s * 0.04f, -s * 0.26f)
          }
          canvas.drawPath(b, fillPaint)
          canvas.drawPath(b, strokePaint)
          canvas.restore()
        }
      }
      PropCategory.SEB_APPLE -> {
        fillPaint.color = Color.argb(alpha, 220, 38, 38)
        canvas.drawCircle(-s * 0.06f, 0f, s * 0.17f, fillPaint)
        canvas.drawCircle(s * 0.06f, 0f, s * 0.17f, fillPaint)
        canvas.drawCircle(0f, s * 0.03f, s * 0.17f, strokePaint)
        fillPaint.color = Color.argb(alpha, 22, 163, 74)
        canvas.drawOval(RectF(0f, -s * 0.26f, s * 0.15f, -s * 0.14f), fillPaint)
      }
      PropCategory.TARBOOZ_WATERMELON -> {
        fillPaint.color = Color.argb(alpha, 21, 128, 61)
        canvas.drawOval(RectF(-s * 0.28f, -s * 0.22f, s * 0.28f, s * 0.22f), fillPaint)
        canvas.drawOval(RectF(-s * 0.28f, -s * 0.22f, s * 0.28f, s * 0.22f), strokePaint)
        strokePaint.color = Color.argb(alpha, 134, 239, 172)
        canvas.drawArc(RectF(-s * 0.18f, -s * 0.20f, s * 0.18f, s * 0.20f), -60f, 120f, false, strokePaint)
      }
      PropCategory.SABZI_BASKET -> {
        fillPaint.color = Color.argb(alpha, 180, 83, 9)
        val basket = Path().apply {
          moveTo(-s * 0.34f, -s * 0.04f)
          lineTo(s * 0.34f, -s * 0.04f)
          lineTo(s * 0.22f, s * 0.24f)
          lineTo(-s * 0.22f, s * 0.24f)
          close()
        }
        canvas.drawPath(basket, fillPaint)
        canvas.drawPath(basket, strokePaint)
        // Assorted fruits/veg inside
        fillPaint.color = Color.argb(alpha, 239, 68, 68)
        canvas.drawCircle(-s * 0.14f, -s * 0.10f, s * 0.09f, fillPaint)
        fillPaint.color = Color.argb(alpha, 34, 197, 94)
        canvas.drawCircle(s * 0.02f, -s * 0.12f, s * 0.10f, fillPaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawCircle(s * 0.16f, -s * 0.09f, s * 0.08f, fillPaint)
      }
      PropCategory.SABZI_CRATE -> {
        fillPaint.color = Color.argb(alpha, 146, 64, 14)
        canvas.drawRoundRect(RectF(-s * 0.34f, -s * 0.08f, s * 0.34f, s * 0.26f), 6f, 6f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.34f, -s * 0.08f, s * 0.34f, s * 0.26f), 6f, 6f, strokePaint)
        fillPaint.color = Color.argb(alpha, 220, 38, 38)
        for (i in -2..2) {
          canvas.drawCircle(i * s * 0.11f, -s * 0.12f, s * 0.07f, fillPaint)
        }
      }

      // ======== BAGS & CONTAINERS ========
      PropCategory.JHOLA_BAG -> {
        canvas.drawArc(RectF(-s * 0.16f, -s * 0.42f, s * 0.16f, -s * 0.08f), 180f, 180f, false, strokePaint)
        fillPaint.color = Color.argb(alpha, 234, 88, 12)
        val r = RectF(-s * 0.26f, -s * 0.16f, s * 0.26f, s * 0.34f)
        canvas.drawRoundRect(r, 8f, 8f, fillPaint)
        canvas.drawRoundRect(r, 8f, 8f, strokePaint)
        fillPaint.color = Color.argb(alpha, 254, 243, 199)
        canvas.drawRect(-s * 0.25f, s * 0.02f, s * 0.25f, s * 0.10f, fillPaint)
      }
      PropCategory.THAILA_BAG -> {
        canvas.drawArc(RectF(-s * 0.18f, -s * 0.44f, s * 0.18f, -s * 0.10f), 180f, 180f, false, strokePaint)
        fillPaint.color = Color.argb(alpha, 22, 163, 74)
        val r = RectF(-s * 0.28f, -s * 0.18f, s * 0.28f, s * 0.32f)
        canvas.drawRoundRect(r, 12f, 12f, fillPaint)
        canvas.drawRoundRect(r, 12f, 12f, strokePaint)
      }
      PropCategory.SCHOOL_BAG -> {
        fillPaint.color = Color.argb(alpha, 217, 119, 6)
        val bag = RectF(-s * 0.28f, -s * 0.15f, s * 0.28f, s * 0.45f)
        canvas.drawRoundRect(bag, 12f, 12f, fillPaint)
        canvas.drawRoundRect(bag, 12f, 12f, strokePaint)
        fillPaint.color = Color.argb(alpha, 180, 83, 9)
        canvas.drawRoundRect(RectF(-s * 0.24f, -s * 0.15f, s * 0.24f, s * 0.08f), 8f, 8f, fillPaint)
      }
      PropCategory.BRIEFCASE -> {
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        val r = RectF(-s * 0.34f, -s * 0.20f, s * 0.34f, s * 0.26f)
        canvas.drawRoundRect(r, 8f, 8f, fillPaint)
        canvas.drawRoundRect(r, 8f, 8f, strokePaint)
        canvas.drawArc(RectF(-s * 0.12f, -s * 0.32f, s * 0.12f, -s * 0.16f), 180f, 180f, false, strokePaint)
      }
      PropCategory.SUITCASE -> {
        fillPaint.color = Color.argb(alpha, 14, 165, 233)
        val r = RectF(-s * 0.36f, -s * 0.24f, s * 0.36f, s * 0.28f)
        canvas.drawRoundRect(r, 10f, 10f, fillPaint)
        canvas.drawRoundRect(r, 10f, 10f, strokePaint)
        fillPaint.color = Color.argb(alpha, 245, 158, 11)
        canvas.drawRect(-s * 0.16f, -s * 0.24f, -s * 0.10f, s * 0.28f, fillPaint)
        canvas.drawRect(s * 0.10f, -s * 0.24f, s * 0.16f, s * 0.28f, fillPaint)
      }
      PropCategory.BALTI_BUCKET -> {
        canvas.drawArc(RectF(-s * 0.22f, -s * 0.42f, s * 0.22f, -s * 0.10f), 180f, 180f, false, strokePaint)
        fillPaint.color = Color.argb(alpha, 37, 99, 235)
        val bucket = Path().apply {
          moveTo(-s * 0.26f, -s * 0.18f)
          lineTo(s * 0.26f, -s * 0.18f)
          lineTo(s * 0.18f, s * 0.30f)
          lineTo(-s * 0.18f, s * 0.30f)
          close()
        }
        canvas.drawPath(bucket, fillPaint)
        canvas.drawPath(bucket, strokePaint)
      }
      PropCategory.STEEL_DIBBA -> {
        fillPaint.color = Color.argb(alpha, 203, 213, 225)
        val r = RectF(-s * 0.22f, -s * 0.24f, s * 0.22f, s * 0.24f)
        canvas.drawRoundRect(r, 8f, 8f, fillPaint)
        canvas.drawRoundRect(r, 8f, 8f, strokePaint)
        fillPaint.color = Color.argb(alpha, 148, 163, 184)
        canvas.drawRoundRect(RectF(-s * 0.25f, -s * 0.28f, s * 0.25f, -s * 0.16f), 6f, 6f, fillPaint)
      }
      PropCategory.CLAY_MATKA -> {
        fillPaint.color = Color.argb(alpha, 194, 65, 12)
        canvas.drawCircle(0f, s * 0.06f, s * 0.24f, fillPaint)
        canvas.drawCircle(0f, s * 0.06f, s * 0.24f, strokePaint)
        canvas.drawRoundRect(RectF(-s * 0.12f, -s * 0.24f, s * 0.12f, -s * 0.12f), 6f, 6f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.12f, -s * 0.24f, s * 0.12f, -s * 0.12f), 6f, 6f, strokePaint)
      }
      PropCategory.MILK_CAN -> {
        fillPaint.color = Color.argb(alpha, 226, 232, 240)
        canvas.drawRoundRect(RectF(-s * 0.18f, -s * 0.12f, s * 0.18f, s * 0.34f), 8f, 8f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.18f, -s * 0.12f, s * 0.18f, s * 0.34f), 8f, 8f, strokePaint)
        canvas.drawRoundRect(RectF(-s * 0.11f, -s * 0.28f, s * 0.11f, -s * 0.10f), 4f, 4f, fillPaint)
      }

      // ======== TOOLS & WEAPONS ========
      PropCategory.LATHI_STICK -> {
        fillPaint.color = Color.argb(alpha, 146, 64, 14)
        canvas.drawRoundRect(RectF(-s * 0.05f, -s * 0.95f, s * 0.05f, s * 0.22f), 6f, 6f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.05f, -s * 0.95f, s * 0.05f, s * 0.22f), 6f, 6f, strokePaint)
      }
      PropCategory.BANDUK_RIFLE -> {
        fillPaint.color = Color.argb(alpha, 120, 53, 15)
        canvas.drawRoundRect(RectF(-s * 0.42f, -s * 0.04f, s * 0.16f, s * 0.12f), 5f, 5f, fillPaint)
        fillPaint.color = Color.argb(alpha, 51, 65, 85)
        canvas.drawRect(-s * 0.10f, -s * 0.10f, s * 0.65f, -s * 0.02f, fillPaint)
      }
      PropCategory.PISTOL_GUN -> {
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawRoundRect(RectF(-s * 0.14f, -s * 0.14f, s * 0.26f, -s * 0.02f), 4f, 4f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.14f, -s * 0.04f, -s * 0.02f, s * 0.18f), 4f, 4f, fillPaint)
      }
      PropCategory.TALWAR_SWORD -> {
        fillPaint.color = Color.argb(alpha, 226, 232, 240)
        val blade = Path().apply {
          moveTo(-s * 0.04f, 0f)
          quadTo(s * 0.08f, -s * 0.55f, 0f, -s * 0.92f)
          quadTo(-s * 0.10f, -s * 0.50f, s * 0.04f, 0f)
        }
        canvas.drawPath(blade, fillPaint)
        canvas.drawPath(blade, strokePaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawRect(-s * 0.14f, -s * 0.02f, s * 0.14f, s * 0.04f, fillPaint)
        canvas.drawRect(-s * 0.04f, s * 0.04f, s * 0.04f, s * 0.22f, fillPaint)
      }
      PropCategory.DHAL_SHIELD -> {
        fillPaint.color = Color.argb(alpha, 146, 64, 14)
        canvas.drawCircle(0f, 0f, s * 0.30f, fillPaint)
        canvas.drawCircle(0f, 0f, s * 0.30f, strokePaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawCircle(0f, 0f, s * 0.10f, fillPaint)
      }
      PropCategory.HAMMER -> {
        fillPaint.color = Color.argb(alpha, 146, 64, 14)
        canvas.drawRoundRect(RectF(-s * 0.04f, -s * 0.20f, s * 0.04f, s * 0.36f), 4f, 4f, fillPaint)
        fillPaint.color = Color.argb(alpha, 71, 85, 105)
        canvas.drawRoundRect(RectF(-s * 0.22f, -s * 0.36f, s * 0.22f, -s * 0.18f), 5f, 5f, fillPaint)
      }
      PropCategory.AXE_KULHADI -> {
        fillPaint.color = Color.argb(alpha, 146, 64, 14)
        canvas.drawRoundRect(RectF(-s * 0.04f, -s * 0.45f, s * 0.04f, s * 0.35f), 4f, 4f, fillPaint)
        fillPaint.color = Color.argb(alpha, 148, 163, 184)
        val ax = Path().apply {
          moveTo(0f, -s * 0.42f); lineTo(s * 0.24f, -s * 0.50f); lineTo(s * 0.22f, -s * 0.22f); lineTo(0f, -s * 0.30f); close()
        }
        canvas.drawPath(ax, fillPaint)
        canvas.drawPath(ax, strokePaint)
      }
      PropCategory.JHADU_BROOM -> {
        fillPaint.color = Color.argb(alpha, 146, 64, 14)
        canvas.drawRect(-s * 0.04f, -s * 0.72f, s * 0.04f, -s * 0.10f, fillPaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        val straws = Path().apply {
          moveTo(-s * 0.05f, -s * 0.12f); lineTo(s * 0.05f, -s * 0.12f)
          lineTo(s * 0.20f, s * 0.34f); lineTo(-s * 0.20f, s * 0.34f); close()
        }
        canvas.drawPath(straws, fillPaint)
        canvas.drawPath(straws, strokePaint)
      }
      PropCategory.DARATI_SICKLE -> {
        fillPaint.color = Color.argb(alpha, 146, 64, 14)
        canvas.drawRoundRect(RectF(-s * 0.04f, 0f, s * 0.04f, s * 0.22f), 4f, 4f, fillPaint)
        strokePaint.color = Color.argb(alpha, 203, 213, 225)
        strokePaint.strokeWidth = s * 0.08f
        canvas.drawArc(RectF(-s * 0.22f, -s * 0.40f, s * 0.22f, s * 0.02f), 190f, 220f, false, strokePaint)
      }
      PropCategory.UMBRELLA -> {
        fillPaint.color = applyTint(Color.rgb(239, 68, 68), tint, alpha)
        if (front) {
          canvas.drawCircle(0f, -s * 0.48f, s * 0.56f, fillPaint)
          canvas.drawCircle(0f, -s * 0.48f, s * 0.56f, strokePaint)
          for (i in 0 until 6) {
            val a = i * 60f * (PI.toFloat() / 180f)
            canvas.drawLine(0f, -s * 0.48f, cos(a) * s * 0.56f, -s * 0.48f + sin(a) * s * 0.56f, strokePaint)
          }
          canvas.drawLine(0f, -s * 0.02f, 0f, s * 0.28f, strokePaint)
        } else {
          canvas.drawArc(RectF(-s * 0.65f, -s * 0.85f, s * 0.65f, -s * 0.15f), 180f, 180f, true, fillPaint)
          canvas.drawArc(RectF(-s * 0.65f, -s * 0.85f, s * 0.65f, -s * 0.15f), 180f, 180f, true, strokePaint)
          canvas.drawLine(0f, -s * 0.50f, 0f, s * 0.25f, strokePaint)
        }
      }

      // ======== KITCHEN & DAILY ========
      PropCategory.STEEL_THALI -> {
        fillPaint.color = Color.argb(alpha, 226, 232, 240)
        canvas.drawOval(RectF(-s * 0.34f, -s * 0.16f, s * 0.34f, s * 0.16f), fillPaint)
        canvas.drawOval(RectF(-s * 0.34f, -s * 0.16f, s * 0.34f, s * 0.16f), strokePaint)
        fillPaint.color = Color.argb(alpha, 245, 158, 11)
        canvas.drawCircle(-s * 0.12f, -s * 0.02f, s * 0.06f, fillPaint)
        fillPaint.color = Color.argb(alpha, 248, 250, 252)
        canvas.drawCircle(s * 0.10f, 0f, s * 0.09f, fillPaint)
      }
      PropCategory.TEA_CUP -> {
        fillPaint.color = Color.argb(alpha, 248, 250, 252)
        val cup = RectF(-s * 0.18f, -s * 0.22f, s * 0.18f, s * 0.16f)
        canvas.drawRoundRect(cup, 8f, 12f, fillPaint)
        canvas.drawRoundRect(cup, 8f, 12f, strokePaint)
        fillPaint.color = Color.argb(alpha, 180, 83, 9)
        canvas.drawOval(RectF(-s * 0.16f, -s * 0.25f, s * 0.16f, -s * 0.16f), fillPaint)
        canvas.drawArc(RectF(s * 0.14f, -s * 0.14f, s * 0.30f, s * 0.06f), -90f, 180f, false, strokePaint)
      }
      PropCategory.TEA_KETTLE -> {
        fillPaint.color = Color.argb(alpha, 203, 213, 225)
        canvas.drawOval(RectF(-s * 0.22f, -s * 0.14f, s * 0.22f, s * 0.22f), fillPaint)
        canvas.drawOval(RectF(-s * 0.22f, -s * 0.14f, s * 0.22f, s * 0.22f), strokePaint)
        canvas.drawLine(s * 0.20f, 0f, s * 0.36f, -s * 0.14f, strokePaint)
        canvas.drawArc(RectF(-s * 0.16f, -s * 0.34f, s * 0.16f, -s * 0.08f), 180f, 180f, false, strokePaint)
      }
      PropCategory.WATER_BOTTLE -> {
        fillPaint.color = Color.argb(alpha, 56, 189, 248)
        canvas.drawRoundRect(RectF(-s * 0.11f, -s * 0.22f, s * 0.11f, s * 0.26f), 8f, 8f, fillPaint)
        fillPaint.color = Color.argb(alpha, 30, 64, 175)
        canvas.drawRect(-s * 0.06f, -s * 0.30f, s * 0.06f, -s * 0.22f, fillPaint)
      }
      PropCategory.PHONE -> {
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawRoundRect(RectF(-s * 0.16f, -s * 0.30f, s * 0.16f, s * 0.30f), 8f, 8f, fillPaint)
        fillPaint.color = Color.argb(alpha, 56, 189, 248)
        canvas.drawRoundRect(RectF(-s * 0.12f, -s * 0.23f, s * 0.12f, s * 0.22f), 4f, 4f, fillPaint)
      }
      PropCategory.BOOKS -> {
        fillPaint.color = Color.argb(alpha, 37, 99, 235)
        canvas.drawRoundRect(RectF(-s * 0.32f, -s * 0.12f, s * 0.32f, s * 0.05f), 4f, 4f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.32f, -s * 0.12f, s * 0.32f, s * 0.05f), 4f, 4f, strokePaint)
        fillPaint.color = Color.argb(alpha, 220, 38, 38)
        canvas.drawRoundRect(RectF(-s * 0.28f, -s * 0.28f, s * 0.28f, -s * 0.11f), 4f, 4f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.28f, -s * 0.28f, s * 0.28f, -s * 0.11f), 4f, 4f, strokePaint)
      }
      PropCategory.STETHOSCOPE -> {
        strokePaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawArc(RectF(-s * 0.25f, -s * 0.35f, s * 0.25f, s * 0.10f), 0f, 180f, false, strokePaint)
        canvas.drawLine(0f, s * 0.10f, 0f, s * 0.32f, strokePaint)
        fillPaint.color = Color.argb(alpha, 203, 213, 225)
        canvas.drawCircle(0f, s * 0.35f, s * 0.10f, fillPaint)
        canvas.drawCircle(0f, s * 0.35f, s * 0.10f, strokePaint)
      }
      PropCategory.JUDGE_GAVEL -> {
        fillPaint.color = Color.argb(alpha, 120, 53, 15)
        canvas.drawRoundRect(RectF(-s * 0.06f, -s * 0.35f, s * 0.06f, s * 0.28f), 4f, 4f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.28f, -s * 0.50f, s * 0.28f, -s * 0.24f), 8f, 8f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.28f, -s * 0.50f, s * 0.28f, -s * 0.24f), 8f, 8f, strokePaint)
      }
      PropCategory.LALTEN_LANTERN -> {
        fillPaint.color = Color.argb(alpha, 220, 38, 38)
        canvas.drawRoundRect(RectF(-s * 0.16f, s * 0.12f, s * 0.16f, s * 0.24f), 4f, 4f, fillPaint)
        fillPaint.color = Color.argb(alpha, 253, 224, 71)
        canvas.drawOval(RectF(-s * 0.14f, -s * 0.16f, s * 0.14f, s * 0.14f), fillPaint)
        canvas.drawArc(RectF(-s * 0.14f, -s * 0.34f, s * 0.14f, -s * 0.10f), 180f, 180f, false, strokePaint)
      }
      PropCategory.TORCH_LIGHT -> {
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawRoundRect(RectF(-s * 0.26f, -s * 0.08f, s * 0.12f, s * 0.08f), 4f, 4f, fillPaint)
        fillPaint.color = Color.argb(alpha, 253, 224, 71)
        val beam = Path().apply {
          moveTo(s * 0.12f, -s * 0.10f); lineTo(s * 0.55f, -s * 0.28f); lineTo(s * 0.55f, s * 0.28f); lineTo(s * 0.12f, s * 0.10f); close()
        }
        fillPaint.alpha = (alpha * 0.45f).toInt()
        canvas.drawPath(beam, fillPaint)
      }
      PropCategory.FLOWER_MALA -> {
        val cols = listOf(Color.rgb(249, 115, 22), Color.rgb(250, 204, 21), Color.rgb(220, 38, 38))
        for (i in 0..8) {
          val a = (i / 9f) * 2f * PI.toFloat()
          fillPaint.color = cols[i % cols.size]
          fillPaint.alpha = alpha
          canvas.drawCircle(cos(a) * s * 0.16f, sin(a) * s * 0.24f, s * 0.07f, fillPaint)
        }
      }
      PropCategory.HAND_MIC -> {
        fillPaint.color = applyTint(Color.rgb(30, 41, 59), tint, alpha)
        canvas.drawRoundRect(RectF(-s * 0.055f, -s * 0.16f, s * 0.055f, s * 0.28f), 4f, 4f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.055f, -s * 0.16f, s * 0.055f, s * 0.28f), 4f, 4f, strokePaint)
        fillPaint.color = applyTint(Color.rgb(220, 38, 38), tint, alpha)
        val r = if (front) s * 0.14f else s * 0.11f
        canvas.drawCircle(0f, -s * 0.24f, r, fillPaint)
        canvas.drawCircle(0f, -s * 0.24f, r, strokePaint)
        if (front) {
          canvas.drawLine(-r * 0.7f, -s * 0.24f, r * 0.7f, -s * 0.24f, strokePaint)
          canvas.drawLine(0f, -s * 0.24f - r * 0.7f, 0f, -s * 0.24f + r * 0.7f, strokePaint)
        }
      }
      PropCategory.CRICKET_BAT -> {
        fillPaint.color = Color.argb(alpha, 254, 243, 199)
        canvas.drawRoundRect(RectF(-s * 0.10f, -s * 0.10f, s * 0.10f, s * 0.50f), 6f, 6f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.10f, -s * 0.10f, s * 0.10f, s * 0.50f), 6f, 6f, strokePaint)
        fillPaint.color = Color.argb(alpha, 37, 99, 235)
        canvas.drawRect(-s * 0.03f, -s * 0.36f, s * 0.03f, -s * 0.10f, fillPaint)
      }

      // ======== 31 VEHICLES & AIRCRAFT (DUAL 3/4 + FRONT VIEW) ========
      PropCategory.TRACTOR -> {
        val col = applyTint(Color.rgb(220, 38, 38), tint, alpha)
        if (front) drawFrontTractor(canvas, s * 1.95f, alpha, col, state.wheelSpinDeg)
        else drawTractor(canvas, s * 1.95f, state.wheelSpinDeg, alpha, col)
      }
      PropCategory.TROLLEY -> {
        val col = applyTint(Color.rgb(217, 119, 6), tint, alpha)
        if (front) drawFrontBoxCart(canvas, s * 1.80f, alpha, col, state.wheelSpinDeg)
        else drawTrolley(canvas, s * 1.80f, state.wheelSpinDeg, alpha, col)
      }
      PropCategory.BAILGADI -> {
        val v = s * 1.90f
        val wood = applyTint(Color.rgb(146, 64, 14), tint, alpha)
        if (front) drawFrontBoxCart(canvas, v, alpha, wood, state.wheelSpinDeg)
        else {
          fillPaint.color = wood
          canvas.drawRoundRect(RectF(-v * 0.85f, -v * 0.76f, v * 0.40f, -v * 0.42f), 8f, 8f, fillPaint)
          canvas.drawLine(v * 0.40f, -v * 0.54f, v * 1.05f, -v * 0.68f, strokePaint)
          drawWheel(canvas, -v * 0.22f, -v * 0.34f, v * 0.34f, state.wheelSpinDeg, alpha)
        }
      }
      PropCategory.HORSE_TONGA -> {
        val v = s * 1.90f
        val body = applyTint(Color.rgb(180, 83, 9), tint, alpha)
        val canopy = applyTint(Color.rgb(220, 38, 38), tint, alpha)
        if (front) drawFrontAutoOrCart(canvas, v, alpha, body, canopy, threeWheels = false, spinDeg = state.wheelSpinDeg)
        else {
          fillPaint.color = body
          canvas.drawRoundRect(RectF(-v * 0.80f, -v * 0.84f, v * 0.30f, -v * 0.38f), 12f, 12f, fillPaint)
          fillPaint.color = canopy
          canvas.drawArc(RectF(-v * 0.85f, -v * 1.32f, v * 0.35f, -v * 0.58f), 180f, 180f, true, fillPaint)
          canvas.drawLine(v * 0.30f, -v * 0.52f, v * 1.02f, -v * 0.68f, strokePaint)
          drawWheel(canvas, -v * 0.24f, -v * 0.32f, v * 0.32f, state.wheelSpinDeg, alpha)
        }
      }
      PropCategory.THELA_CART -> {
        val v = s * 1.65f
        val body = applyTint(Color.rgb(180, 83, 9), tint, alpha)
        val roof = applyTint(Color.rgb(234, 88, 12), tint, alpha)
        if (front) drawFrontAutoOrCart(canvas, v, alpha, body, roof, threeWheels = false, spinDeg = state.wheelSpinDeg)
        else {
          fillPaint.color = body
          canvas.drawRoundRect(RectF(-v * 0.85f, -v * 0.62f, v * 0.85f, -v * 0.38f), 8f, 8f, fillPaint)
          canvas.drawRoundRect(RectF(-v * 0.85f, -v * 0.62f, v * 0.85f, -v * 0.38f), 8f, 8f, strokePaint)
          canvas.drawLine(-v * 0.72f, -v * 0.62f, -v * 0.72f, -v * 1.25f, strokePaint)
          canvas.drawLine(v * 0.72f, -v * 0.62f, v * 0.72f, -v * 1.25f, strokePaint)
          fillPaint.color = roof
          canvas.drawRoundRect(RectF(-v * 0.82f, -v * 1.32f, v * 0.82f, -v * 1.18f), 8f, 8f, fillPaint)
          canvas.drawLine(-v * 0.85f, -v * 0.50f, -v * 1.12f, -v * 0.66f, strokePaint)
          drawWheel(canvas, -v * 0.48f, -v * 0.22f, v * 0.22f, state.wheelSpinDeg, alpha)
          drawWheel(canvas, v * 0.48f, -v * 0.22f, v * 0.22f, state.wheelSpinDeg, alpha)
        }
      }
      PropCategory.CYCLE_RICKSHAW -> {
        val v = s * 1.75f
        val body = applyTint(Color.rgb(22, 163, 74), tint, alpha)
        val roof = applyTint(Color.rgb(37, 99, 235), tint, alpha)
        if (front) drawFrontAutoOrCart(canvas, v, alpha, body, roof, threeWheels = true, spinDeg = state.wheelSpinDeg)
        else {
          fillPaint.color = body
          canvas.drawRoundRect(RectF(-v * 0.85f, -v * 0.82f, -v * 0.08f, -v * 0.30f), 12f, 12f, fillPaint)
          fillPaint.color = roof
          canvas.drawArc(RectF(-v * 0.90f, -v * 1.30f, -v * 0.02f, -v * 0.62f), 180f, 180f, true, fillPaint)
          canvas.drawLine(-v * 0.08f, -v * 0.42f, v * 0.58f, -v * 0.24f, strokePaint)
          canvas.drawLine(v * 0.44f, -v * 0.76f, v * 0.58f, -v * 0.24f, strokePaint)
          drawWheel(canvas, -v * 0.52f, -v * 0.24f, v * 0.24f, state.wheelSpinDeg, alpha)
          drawWheel(canvas, v * 0.58f, -v * 0.24f, v * 0.24f, state.wheelSpinDeg, alpha)
        }
      }
      PropCategory.AUTO_RICKSHAW -> {
        val body = applyTint(Color.rgb(22, 163, 74), tint, alpha)
        val roof = applyTint(Color.rgb(250, 204, 21), tint, alpha)
        if (front) drawFrontAutoOrCart(canvas, s * 1.75f, alpha, body, roof, threeWheels = true, spinDeg = state.wheelSpinDeg)
        else drawAutoRickshaw(canvas, s * 1.75f, state.wheelSpinDeg, alpha, body, roof)
      }
      PropCategory.E_RICKSHAW -> {
        val body = applyTint(Color.rgb(14, 165, 233), tint, alpha)
        val roof = Color.argb(alpha, 248, 250, 252)
        if (front) drawFrontAutoOrCart(canvas, s * 1.78f, alpha, body, roof, threeWheels = true, spinDeg = state.wheelSpinDeg)
        else drawAutoRickshaw(canvas, s * 1.78f, state.wheelSpinDeg, alpha, body, roof)
      }
      PropCategory.BICYCLE -> {
        val col = applyTint(Color.rgb(22, 163, 74), tint, alpha)
        if (front) drawFrontBike(canvas, s * 1.55f, alpha, col, isMotor = false, spinDeg = state.wheelSpinDeg)
        else {
          val v = s * 1.55f
          drawWheel(canvas, -v * 0.56f, -v * 0.24f, v * 0.24f, state.wheelSpinDeg, alpha)
          drawWheel(canvas, v * 0.56f, -v * 0.24f, v * 0.24f, state.wheelSpinDeg, alpha)
          strokePaint.color = col
          strokePaint.strokeWidth = (s * 0.06f).coerceAtLeast(3f)
          canvas.drawLine(-v * 0.56f, -v * 0.24f, 0f, -v * 0.55f, strokePaint)
          canvas.drawLine(0f, -v * 0.55f, v * 0.56f, -v * 0.24f, strokePaint)
          canvas.drawLine(0f, -v * 0.55f, -v * 0.12f, -v * 0.74f, strokePaint)
          canvas.drawLine(v * 0.44f, -v * 0.76f, v * 0.56f, -v * 0.24f, strokePaint)
        }
      }
      PropCategory.SCOOTER -> {
        val col = applyTint(Color.rgb(14, 165, 233), tint, alpha)
        if (front) drawFrontBike(canvas, s * 1.55f, alpha, col, isMotor = true, spinDeg = state.wheelSpinDeg)
        else {
          val v = s * 1.55f
          drawWheel(canvas, -v * 0.50f, -v * 0.20f, v * 0.20f, state.wheelSpinDeg, alpha)
          drawWheel(canvas, v * 0.52f, -v * 0.20f, v * 0.20f, state.wheelSpinDeg, alpha)
          fillPaint.color = col
          canvas.drawRoundRect(RectF(-v * 0.64f, -v * 0.55f, v * 0.28f, -v * 0.24f), 14f, 14f, fillPaint)
          canvas.drawRoundRect(RectF(v * 0.28f, -v * 0.80f, v * 0.54f, -v * 0.24f), 10f, 10f, fillPaint)
        }
      }
      PropCategory.MOTORBIKE -> {
        val col = applyTint(Color.rgb(220, 38, 38), tint, alpha)
        if (front) drawFrontBike(canvas, s * 1.65f, alpha, col, isMotor = true, spinDeg = state.wheelSpinDeg)
        else drawBike(canvas, s * 1.65f, state.wheelSpinDeg, alpha, col)
      }
      PropCategory.SPORTS_BIKE -> {
        val col = applyTint(Color.rgb(249, 115, 22), tint, alpha)
        if (front) drawFrontBike(canvas, s * 1.72f, alpha, col, isMotor = true, sporty = true, spinDeg = state.wheelSpinDeg)
        else drawBike(canvas, s * 1.72f, state.wheelSpinDeg, alpha, col)
      }
      PropCategory.CAR -> {
        val col = applyTint(Color.rgb(37, 99, 235), tint, alpha)
        if (front) drawFrontCar(canvas, s * 1.9f, alpha, col, sporty = false, spinDeg = state.wheelSpinDeg)
        else drawCar(canvas, s * 1.9f, state.wheelSpinDeg, alpha, col, sporty = false)
      }
      PropCategory.SPORTS_CAR -> {
        val col = applyTint(Color.rgb(220, 38, 38), tint, alpha)
        if (front) drawFrontCar(canvas, s * 1.98f, alpha, col, sporty = true, spinDeg = state.wheelSpinDeg)
        else drawCar(canvas, s * 1.98f, state.wheelSpinDeg, alpha, col, sporty = true)
      }
      PropCategory.TAXI_CAB -> {
        val col = applyTint(Color.rgb(234, 179, 8), tint, alpha)
        if (front) {
          drawFrontCar(canvas, s * 1.9f, alpha, col, sporty = false, spinDeg = state.wheelSpinDeg)
          fillPaint.color = Color.argb(alpha, 15, 23, 42)
          canvas.drawRoundRect(RectF(-s * 0.32f, -s * 1.92f, s * 0.32f, -s * 1.76f), 4f, 4f, fillPaint)
        } else {
          drawCar(canvas, s * 1.9f, state.wheelSpinDeg, alpha, col, sporty = false)
          fillPaint.color = Color.argb(alpha, 15, 23, 42)
          canvas.drawRect(-s * 0.30f, -s * 1.96f, s * 0.20f, -s * 1.82f, fillPaint)
        }
      }
      PropCategory.SUV_JEEP -> {
        val col = applyTint(Color.rgb(21, 128, 61), tint, alpha)
        if (front) drawFrontCar(canvas, s * 2.0f, alpha, col, sporty = false, tall = true, spinDeg = state.wheelSpinDeg)
        else {
          val v = s * 2.0f
          fillPaint.color = col
          canvas.drawRoundRect(RectF(-v * 0.94f, -v * 0.62f, v * 0.94f, -v * 0.20f), 14f, 14f, fillPaint)
          canvas.drawRoundRect(RectF(-v * 0.86f, -v * 1.06f, v * 0.42f, -v * 0.56f), 14f, 14f, fillPaint)
          fillPaint.color = Color.argb(alpha, 186, 230, 253)
          canvas.drawRoundRect(RectF(-v * 0.72f, -v * 0.98f, v * 0.30f, -v * 0.64f), 8f, 8f, fillPaint)
          drawWheel(canvas, -v * 0.56f, -v * 0.22f, v * 0.24f, state.wheelSpinDeg, alpha)
          drawWheel(canvas, v * 0.56f, -v * 0.22f, v * 0.24f, state.wheelSpinDeg, alpha)
        }
      }
      PropCategory.POLICE_JEEP -> {
        val col = applyTint(Color.rgb(248, 250, 252), tint, alpha)
        if (front) {
          drawFrontCar(canvas, s * 2.0f, alpha, col, sporty = false, tall = true, spinDeg = state.wheelSpinDeg)
          fillPaint.color = Color.argb(alpha, 220, 38, 38)
          canvas.drawRect(-s * 0.32f, -s * 2.22f, 0f, -s * 2.10f, fillPaint)
          fillPaint.color = Color.argb(alpha, 59, 130, 246)
          canvas.drawRect(0f, -s * 2.22f, s * 0.32f, -s * 2.10f, fillPaint)
        } else {
          val v = s * 2.0f
          fillPaint.color = col
          canvas.drawRoundRect(RectF(-v * 0.94f, -v * 0.62f, v * 0.94f, -v * 0.20f), 14f, 14f, fillPaint)
          fillPaint.color = Color.argb(alpha, 30, 58, 138)
          canvas.drawRect(-v * 0.94f, -v * 0.42f, v * 0.94f, -v * 0.30f, fillPaint)
          canvas.drawRoundRect(RectF(-v * 0.82f, -v * 1.04f, v * 0.40f, -v * 0.58f), 12f, 12f, fillPaint)
          fillPaint.color = Color.argb(alpha, 220, 38, 38)
          canvas.drawRect(-v * 0.34f, -v * 1.14f, -v * 0.14f, -v * 1.04f, fillPaint)
          fillPaint.color = Color.argb(alpha, 59, 130, 246)
          canvas.drawRect(-v * 0.14f, -v * 1.14f, v * 0.06f, -v * 1.04f, fillPaint)
          drawWheel(canvas, -v * 0.56f, -v * 0.22f, v * 0.23f, state.wheelSpinDeg, alpha)
          drawWheel(canvas, v * 0.56f, -v * 0.22f, v * 0.23f, state.wheelSpinDeg, alpha)
        }
      }
      PropCategory.AMBULANCE -> {
        val col = applyTint(Color.WHITE, tint, alpha)
        if (front) drawFrontVanOrBus(canvas, s * 2.15f, alpha, col, isAmbulance = true, spinDeg = state.wheelSpinDeg)
        else drawVan(canvas, s * 2.15f, state.wheelSpinDeg, alpha, col, isAmbulance = true)
      }
      PropCategory.DELIVERY_VAN -> {
        val col = applyTint(Color.rgb(59, 130, 246), tint, alpha)
        if (front) drawFrontVanOrBus(canvas, s * 2.10f, alpha, col, isAmbulance = false, spinDeg = state.wheelSpinDeg)
        else drawVan(canvas, s * 2.10f, state.wheelSpinDeg, alpha, col, isAmbulance = false)
      }
      PropCategory.FIRE_TRUCK -> {
        val col = applyTint(Color.rgb(220, 38, 38), tint, alpha)
        if (front) drawFrontVanOrBus(canvas, s * 2.40f, alpha, col, isAmbulance = false, spinDeg = state.wheelSpinDeg)
        else {
          val v = s * 2.40f
          fillPaint.color = col
          canvas.drawRoundRect(RectF(-v * 1.0f, -v * 1.02f, v * 0.98f, -v * 0.24f), 14f, 14f, fillPaint)
          fillPaint.color = Color.argb(alpha, 226, 232, 240)
          canvas.drawRect(-v * 0.92f, -v * 1.16f, v * 0.42f, -v * 1.04f, fillPaint)
          fillPaint.color = Color.argb(alpha, 186, 230, 253)
          canvas.drawRoundRect(RectF(v * 0.46f, -v * 0.92f, v * 0.90f, -v * 0.56f), 8f, 8f, fillPaint)
          drawWheel(canvas, -v * 0.60f, -v * 0.24f, v * 0.23f, state.wheelSpinDeg, alpha)
          drawWheel(canvas, v * 0.62f, -v * 0.24f, v * 0.23f, state.wheelSpinDeg, alpha)
        }
      }
      PropCategory.PICKUP_TEMPO -> {
        val col = applyTint(Color.rgb(20, 184, 166), tint, alpha)
        if (front) drawFrontVanOrBus(canvas, s * 2.0f, alpha, col, isAmbulance = false, spinDeg = state.wheelSpinDeg)
        else {
          val v = s * 2.0f
          fillPaint.color = col
          canvas.drawRoundRect(RectF(-v * 0.95f, -v * 0.58f, v * 0.22f, -v * 0.24f), 8f, 8f, fillPaint)
          canvas.drawRoundRect(RectF(v * 0.24f, -v * 0.94f, v * 0.92f, -v * 0.24f), 12f, 12f, fillPaint)
          fillPaint.color = Color.argb(alpha, 186, 230, 253)
          canvas.drawRoundRect(RectF(v * 0.46f, -v * 0.86f, v * 0.84f, -v * 0.52f), 6f, 6f, fillPaint)
          drawWheel(canvas, -v * 0.55f, -v * 0.22f, v * 0.21f, state.wheelSpinDeg, alpha)
          drawWheel(canvas, v * 0.58f, -v * 0.22f, v * 0.21f, state.wheelSpinDeg, alpha)
        }
      }
      PropCategory.MILK_TANKER -> {
        val cabCol = applyTint(Color.rgb(37, 99, 235), tint, alpha)
        if (front) drawFrontVanOrBus(canvas, s * 2.35f, alpha, cabCol, isAmbulance = false, spinDeg = state.wheelSpinDeg)
        else {
          val v = s * 2.35f
          fillPaint.color = Color.argb(alpha, 241, 245, 249)
          canvas.drawRoundRect(RectF(-v * 0.98f, -v * 1.06f, v * 0.26f, -v * 0.30f), 42f, 42f, fillPaint)
          fillPaint.color = cabCol
          canvas.drawRoundRect(RectF(v * 0.30f, -v * 0.96f, v * 0.98f, -v * 0.26f), 14f, 14f, fillPaint)
          drawWheel(canvas, -v * 0.60f, -v * 0.24f, v * 0.23f, state.wheelSpinDeg, alpha)
          drawWheel(canvas, v * 0.62f, -v * 0.24f, v * 0.23f, state.wheelSpinDeg, alpha)
        }
      }
      PropCategory.SCHOOL_BUS -> {
        val col = applyTint(Color.rgb(250, 204, 21), tint, alpha)
        if (front) drawFrontVanOrBus(canvas, s * 2.40f, alpha, col, spinDeg = state.wheelSpinDeg)
        else drawBus(canvas, s * 2.40f, state.wheelSpinDeg, alpha, col)
      }
      PropCategory.BUS -> {
        val col = applyTint(Color.rgb(234, 88, 12), tint, alpha)
        if (front) drawFrontVanOrBus(canvas, s * 2.45f, alpha, col, spinDeg = state.wheelSpinDeg)
        else drawBus(canvas, s * 2.45f, state.wheelSpinDeg, alpha, col)
      }
      PropCategory.TRUCK -> {
        val col = applyTint(Color.rgb(245, 158, 11), tint, alpha)
        if (front) drawFrontVanOrBus(canvas, s * 2.40f, alpha, col, spinDeg = state.wheelSpinDeg)
        else drawTruck(canvas, s * 2.40f, state.wheelSpinDeg, alpha, col)
      }
      PropCategory.DUMP_TRUCK -> {
        val col = applyTint(Color.rgb(234, 179, 8), tint, alpha)
        if (front) drawFrontVanOrBus(canvas, s * 2.40f, alpha, col, spinDeg = state.wheelSpinDeg)
        else drawTruck(canvas, s * 2.40f, state.wheelSpinDeg, alpha, col)
      }
      PropCategory.TRAIN_ENGINE -> {
        val v = s * 2.55f
        val bodyCol = applyTint(Color.rgb(220, 38, 38), tint, alpha)
        if (front) {
          fillPaint.color = bodyCol
          canvas.drawRoundRect(RectF(-v * 0.42f, -v * 1.12f, v * 0.42f, -v * 0.16f), 20f, 20f, fillPaint)
          canvas.drawRoundRect(RectF(-v * 0.42f, -v * 1.12f, v * 0.42f, -v * 0.16f), 20f, 20f, strokePaint)
          fillPaint.color = Color.argb(alpha, 51, 65, 85)
          canvas.drawCircle(0f, -v * 0.56f, v * 0.24f, fillPaint)
          canvas.drawCircle(0f, -v * 0.56f, v * 0.24f, strokePaint)
          fillPaint.color = Color.argb(alpha, 250, 204, 21)
          canvas.drawCircle(0f, -v * 0.92f, v * 0.08f, fillPaint)
          fillPaint.color = Color.argb(alpha, 71, 85, 105)
          canvas.drawRect(-v * 0.08f, -v * 1.32f, v * 0.08f, -v * 1.12f, fillPaint)
        } else {
          fillPaint.color = Color.argb(alpha, 30, 41, 59)
          canvas.drawRoundRect(RectF(-v * 0.95f, -v * 1.15f, -v * 0.32f, -v * 0.26f), 8f, 8f, fillPaint)
          fillPaint.color = bodyCol
          canvas.drawRoundRect(RectF(-v * 0.34f, -v * 0.88f, v * 0.92f, -v * 0.26f), 18f, 18f, fillPaint)
          fillPaint.color = Color.argb(alpha, 71, 85, 105)
          canvas.drawRect(v * 0.56f, -v * 1.24f, v * 0.72f, -v * 0.88f, fillPaint)
          drawWheel(canvas, -v * 0.62f, -v * 0.24f, v * 0.24f, state.wheelSpinDeg, alpha)
          drawWheel(canvas, 0f, -v * 0.24f, v * 0.22f, state.wheelSpinDeg, alpha)
          drawWheel(canvas, v * 0.60f, -v * 0.22f, v * 0.20f, state.wheelSpinDeg, alpha)
        }
      }
      PropCategory.NAAV_BOAT -> {
        val v = s * 2.0f
        val wood = applyTint(Color.rgb(146, 64, 14), tint, alpha)
        if (front) {
          fillPaint.color = wood
          val bow = Path().apply {
            moveTo(-v * 0.48f, -v * 0.44f); lineTo(v * 0.48f, -v * 0.44f)
            lineTo(v * 0.26f, -v * 0.06f); lineTo(-v * 0.26f, -v * 0.06f); close()
          }
          canvas.drawPath(bow, fillPaint); canvas.drawPath(bow, strokePaint)
          fillPaint.color = applyTint(Color.rgb(217, 119, 6), tint, alpha)
          canvas.drawArc(RectF(-v * 0.34f, -v * 0.88f, v * 0.34f, -v * 0.16f), 180f, 180f, true, fillPaint)
        } else {
          fillPaint.color = wood
          val hull = Path().apply {
            moveTo(-v * 0.95f, -v * 0.42f); lineTo(v * 0.95f, -v * 0.42f)
            lineTo(v * 0.62f, -v * 0.08f); lineTo(-v * 0.62f, -v * 0.08f); close()
          }
          canvas.drawPath(hull, fillPaint); canvas.drawPath(hull, strokePaint)
          fillPaint.color = applyTint(Color.rgb(217, 119, 6), tint, alpha)
          canvas.drawArc(RectF(-v * 0.38f, -v * 0.88f, v * 0.28f, -v * 0.16f), 180f, 180f, true, fillPaint)
        }
      }
      PropCategory.SPEED_BOAT -> {
        val v = s * 2.0f
        val hullCol = applyTint(Color.rgb(248, 250, 252), tint, alpha)
        if (front) {
          fillPaint.color = hullCol
          val bow = Path().apply {
            moveTo(-v * 0.56f, -v * 0.42f); lineTo(v * 0.56f, -v * 0.42f); lineTo(0f, -v * 0.06f); close()
          }
          canvas.drawPath(bow, fillPaint); canvas.drawPath(bow, strokePaint)
          fillPaint.color = Color.argb(alpha, 14, 165, 233)
          canvas.drawRoundRect(RectF(-v * 0.36f, -v * 0.58f, v * 0.36f, -v * 0.40f), 8f, 8f, fillPaint)
        } else {
          fillPaint.color = hullCol
          val hull = Path().apply {
            moveTo(-v * 0.90f, -v * 0.40f); lineTo(v * 1.0f, -v * 0.48f)
            lineTo(v * 0.55f, -v * 0.08f); lineTo(-v * 0.80f, -v * 0.08f); close()
          }
          canvas.drawPath(hull, fillPaint)
          fillPaint.color = Color.argb(alpha, 14, 165, 233)
          canvas.drawRect(-v * 0.55f, -v * 0.54f, v * 0.28f, -v * 0.40f, fillPaint)
        }
      }
      PropCategory.AIRPLANE -> {
        val v = s * 2.30f
        val bodyCol = applyTint(Color.rgb(248, 250, 252), tint, alpha)
        if (front) {
          fillPaint.color = Color.argb(alpha, 37, 99, 235)
          canvas.drawRoundRect(RectF(-v * 1.05f, -v * 0.46f, v * 1.05f, -v * 0.32f), 8f, 8f, fillPaint)
          canvas.drawRoundRect(RectF(-v * 1.05f, -v * 0.46f, v * 1.05f, -v * 0.32f), 8f, 8f, strokePaint)
          fillPaint.color = Color.argb(alpha, 220, 38, 38)
          canvas.drawRect(-v * 0.06f, -v * 0.92f, v * 0.06f, -v * 0.48f, fillPaint)
          fillPaint.color = bodyCol
          canvas.drawCircle(0f, -v * 0.40f, v * 0.26f, fillPaint)
          canvas.drawCircle(0f, -v * 0.40f, v * 0.26f, strokePaint)
          fillPaint.color = Color.argb(alpha, 56, 189, 248)
          canvas.drawArc(RectF(-v * 0.16f, -v * 0.58f, v * 0.16f, -v * 0.32f), 180f, 180f, true, fillPaint)
          val rad = state.rotorSpinDeg * (PI.toFloat() / 180f)
          val px = cos(rad) * v * 0.34f
          val py = sin(rad) * v * 0.34f
          strokePaint.color = Color.argb(alpha, 30, 41, 59)
          canvas.drawLine(-px, -v * 0.40f - py, px, -v * 0.40f + py, strokePaint)
        } else {
          fillPaint.color = bodyCol
          canvas.drawOval(RectF(-v * 0.95f, -v * 0.58f, v * 0.95f, -v * 0.18f), fillPaint)
          fillPaint.color = Color.argb(alpha, 220, 38, 38)
          val tail = Path().apply {
            moveTo(-v * 0.88f, -v * 0.42f); lineTo(-v * 1.02f, -v * 0.92f); lineTo(-v * 0.62f, -v * 0.50f); close()
          }
          canvas.drawPath(tail, fillPaint)
          fillPaint.color = Color.argb(alpha, 37, 99, 235)
          canvas.drawRoundRect(RectF(-v * 0.22f, -v * 0.38f, v * 0.25f, -v * 0.04f), 8f, 8f, fillPaint)
          fillPaint.color = Color.argb(alpha, 56, 189, 248)
          for (i in 0..4) canvas.drawCircle(-v * 0.48f + i * v * 0.24f, -v * 0.40f, v * 0.045f, fillPaint)
          val bladeLen = v * 0.28f * cos(state.rotorSpinDeg * (PI.toFloat() / 180f))
          strokePaint.color = Color.argb(alpha, 30, 41, 59)
          canvas.drawLine(v * 0.95f, -v * 0.38f - bladeLen, v * 0.95f, -v * 0.38f + bladeLen, strokePaint)
        }
      }
      PropCategory.HELICOPTER -> {
        val v = s * 2.15f
        val bodyCol = applyTint(Color.rgb(234, 88, 12), tint, alpha)
        strokePaint.color = Color.argb(alpha, 51, 65, 85)
        if (front) {
          canvas.drawLine(-v * 0.44f, -v * 0.08f, v * 0.44f, -v * 0.08f, strokePaint)
          canvas.drawLine(-v * 0.26f, -v * 0.26f, -v * 0.36f, -v * 0.08f, strokePaint)
          canvas.drawLine(v * 0.26f, -v * 0.26f, v * 0.36f, -v * 0.08f, strokePaint)
          fillPaint.color = bodyCol
          canvas.drawOval(RectF(-v * 0.38f, -v * 0.88f, v * 0.38f, -v * 0.20f), fillPaint)
          canvas.drawOval(RectF(-v * 0.38f, -v * 0.88f, v * 0.38f, -v * 0.20f), strokePaint)
          fillPaint.color = Color.argb(alpha, 186, 230, 253)
          canvas.drawArc(RectF(-v * 0.30f, -v * 0.82f, v * 0.30f, -v * 0.32f), 180f, 180f, true, fillPaint)
          val mainHalf = v * 0.98f * (0.25f + 0.75f * abs(cos(state.rotorSpinDeg * (PI.toFloat() / 180f))))
          canvas.drawLine(0f, -v * 0.88f, 0f, -v * 1.02f, strokePaint)
          canvas.drawLine(-mainHalf, -v * 1.02f, mainHalf, -v * 1.02f, strokePaint)
        } else {
          canvas.drawLine(-v * 0.55f, -v * 0.08f, v * 0.55f, -v * 0.08f, strokePaint)
          canvas.drawLine(-v * 0.28f, -v * 0.28f, -v * 0.32f, -v * 0.08f, strokePaint)
          canvas.drawLine(v * 0.28f, -v * 0.28f, v * 0.32f, -v * 0.08f, strokePaint)
          fillPaint.color = bodyCol
          canvas.drawRect(-v * 1.05f, -v * 0.62f, -v * 0.30f, -v * 0.48f, fillPaint)
          canvas.drawOval(RectF(-v * 0.52f, -v * 0.88f, v * 0.66f, -v * 0.22f), fillPaint)
          fillPaint.color = Color.argb(alpha, 186, 230, 253)
          canvas.drawArc(RectF(0f, -v * 0.82f, v * 0.62f, -v * 0.32f), -90f, 180f, true, fillPaint)
          val mainHalf = v * 0.98f * (0.25f + 0.75f * abs(cos(state.rotorSpinDeg * (PI.toFloat() / 180f))))
          canvas.drawLine(0f, -v * 0.88f, 0f, -v * 1.02f, strokePaint)
          canvas.drawLine(-mainHalf, -v * 1.02f, mainHalf, -v * 1.02f, strokePaint)
          val tailHalf = v * 0.20f * sin(state.rotorSpinDeg * (PI.toFloat() / 180f))
          canvas.drawLine(-v * 1.05f, -v * 0.55f - tailHalf, -v * 1.05f, -v * 0.55f + tailHalf, strokePaint)
        }
      }
      PropCategory.CUSTOM_PNG -> Unit
      else -> ExpandedPropAndVehicleRenderer.drawExtraPropOrVehicle(canvas, el.propCategory, state, s, alpha)
    }

    canvas.restore()
  }

  internal fun drawFrontCar(
    canvas: Canvas,
    v: Float,
    alpha: Int,
    bodyCol: Int,
    sporty: Boolean,
    tall: Boolean = false,
    spinDeg: Float = 0f,
  ) {
    val roofH = when {
      tall -> -v * 1.04f
      sporty -> -v * 0.82f
      else -> -v * 0.94f
    }
    drawFrontRollingTire(canvas, RectF(-v * 0.54f, -v * 0.26f, -v * 0.34f, -v * 0.02f), 8f, spinDeg, alpha)
    drawFrontRollingTire(canvas, RectF(v * 0.34f, -v * 0.26f, v * 0.54f, -v * 0.02f), 8f, spinDeg, alpha)
    fillPaint.color = bodyCol
    fillPaint.alpha = alpha
    canvas.drawRoundRect(RectF(-v * 0.42f, roofH, v * 0.42f, -v * 0.48f), 16f, 16f, fillPaint)
    canvas.drawRoundRect(RectF(-v * 0.42f, roofH, v * 0.42f, -v * 0.48f), 16f, 16f, strokePaint)
    fillPaint.color = Color.argb(alpha, 186, 230, 253)
    canvas.drawRoundRect(RectF(-v * 0.34f, roofH + v * 0.08f, v * 0.34f, -v * 0.52f), 10f, 10f, fillPaint)
    fillPaint.color = bodyCol
    fillPaint.alpha = alpha
    canvas.drawRoundRect(RectF(-v * 0.56f, -v * 0.54f, v * 0.56f, -v * 0.16f), 16f, 16f, fillPaint)
    canvas.drawRoundRect(RectF(-v * 0.56f, -v * 0.54f, v * 0.56f, -v * 0.16f), 16f, 16f, strokePaint)
    fillPaint.color = Color.argb(alpha, 30, 41, 59)
    canvas.drawRoundRect(RectF(-v * 0.24f, -v * 0.42f, v * 0.24f, -v * 0.24f), 6f, 6f, fillPaint)
    fillPaint.color = Color.argb(alpha, 254, 240, 138)
    canvas.drawCircle(-v * 0.40f, -v * 0.36f, v * 0.085f, fillPaint)
    canvas.drawCircle(-v * 0.40f, -v * 0.36f, v * 0.085f, strokePaint)
    canvas.drawCircle(v * 0.40f, -v * 0.36f, v * 0.085f, fillPaint)
    canvas.drawCircle(v * 0.40f, -v * 0.36f, v * 0.085f, strokePaint)
  }

  internal fun drawFrontVanOrBus(
    canvas: Canvas,
    v: Float,
    alpha: Int,
    bodyCol: Int,
    isAmbulance: Boolean = false,
    doubleDecker: Boolean = false,
    spinDeg: Float = 0f,
  ) {
    val topY = if (doubleDecker) -v * 1.44f else -v * 1.08f
    drawFrontRollingTire(canvas, RectF(-v * 0.52f, -v * 0.26f, -v * 0.32f, -v * 0.02f), 8f, spinDeg, alpha)
    drawFrontRollingTire(canvas, RectF(v * 0.32f, -v * 0.26f, v * 0.52f, -v * 0.02f), 8f, spinDeg, alpha)
    fillPaint.color = bodyCol
    fillPaint.alpha = alpha
    canvas.drawRoundRect(RectF(-v * 0.54f, topY, v * 0.54f, -v * 0.18f), 18f, 18f, fillPaint)
    canvas.drawRoundRect(RectF(-v * 0.54f, topY, v * 0.54f, -v * 0.18f), 18f, 18f, strokePaint)
    fillPaint.color = Color.argb(alpha, 186, 230, 253)
    if (doubleDecker) {
      canvas.drawRoundRect(RectF(-v * 0.44f, -v * 1.32f, v * 0.44f, -v * 0.96f), 8f, 8f, fillPaint)
      canvas.drawRoundRect(RectF(-v * 0.44f, -v * 0.84f, v * 0.44f, -v * 0.50f), 8f, 8f, fillPaint)
    } else {
      canvas.drawRoundRect(RectF(-v * 0.44f, topY + v * 0.12f, v * 0.44f, -v * 0.52f), 10f, 10f, fillPaint)
    }
    if (isAmbulance) {
      fillPaint.color = Color.argb(alpha, 220, 38, 38)
      canvas.drawRect(-v * 0.06f, -v * 0.46f, v * 0.06f, -v * 0.24f, fillPaint)
      canvas.drawRect(-v * 0.14f, -v * 0.38f, v * 0.14f, -v * 0.32f, fillPaint)
    } else {
      fillPaint.color = Color.argb(alpha, 30, 41, 59)
      canvas.drawRoundRect(RectF(-v * 0.24f, -v * 0.42f, v * 0.24f, -v * 0.26f), 6f, 6f, fillPaint)
    }
    fillPaint.color = Color.argb(alpha, 254, 240, 138)
    canvas.drawCircle(-v * 0.38f, -v * 0.34f, v * 0.075f, fillPaint)
    canvas.drawCircle(v * 0.38f, -v * 0.34f, v * 0.075f, fillPaint)
  }

  internal fun drawFrontBike(
    canvas: Canvas,
    v: Float,
    alpha: Int,
    tankCol: Int,
    isMotor: Boolean,
    sporty: Boolean = false,
    spinDeg: Float = 0f,
  ) {
    val prevStrokeColor = strokePaint.color
    val prevStrokeWidth = strokePaint.strokeWidth
    drawFrontRollingTire(canvas, RectF(-v * 0.10f, -v * 0.52f, v * 0.10f, -v * 0.02f), 10f, spinDeg, alpha)
    strokePaint.color = Color.argb(alpha, 71, 85, 105)
    strokePaint.strokeWidth = (v * 0.055f).coerceAtLeast(3f)
    canvas.drawLine(-v * 0.12f, -v * 0.72f, -v * 0.07f, -v * 0.26f, strokePaint)
    canvas.drawLine(v * 0.12f, -v * 0.72f, v * 0.07f, -v * 0.26f, strokePaint)
    fillPaint.color = tankCol
    fillPaint.alpha = alpha
    val tankW = if (sporty) v * 0.26f else v * 0.20f
    canvas.drawRoundRect(RectF(-tankW, -v * 0.78f, tankW, -v * 0.42f), 14f, 14f, fillPaint)
    canvas.drawRoundRect(RectF(-tankW, -v * 0.78f, tankW, -v * 0.42f), 14f, 14f, strokePaint)
    strokePaint.color = Color.argb(alpha, 18, 20, 28)
    canvas.drawLine(-v * 0.40f, -v * 0.84f, v * 0.40f, -v * 0.84f, strokePaint)
    if (isMotor) {
      fillPaint.color = Color.argb(alpha, 254, 240, 138)
      canvas.drawCircle(0f, -v * 0.66f, v * 0.11f, fillPaint)
      canvas.drawCircle(0f, -v * 0.66f, v * 0.11f, strokePaint)
    }
    strokePaint.color = prevStrokeColor
    strokePaint.strokeWidth = prevStrokeWidth
  }

  private fun drawFrontAutoOrCart(
    canvas: Canvas,
    v: Float,
    alpha: Int,
    bodyCol: Int,
    roofCol: Int,
    threeWheels: Boolean,
    spinDeg: Float = 0f,
  ) {
    drawFrontRollingTire(canvas, RectF(-v * 0.54f, -v * 0.34f, -v * 0.38f, -v * 0.04f), 6f, spinDeg, alpha)
    drawFrontRollingTire(canvas, RectF(v * 0.38f, -v * 0.34f, v * 0.54f, -v * 0.04f), 6f, spinDeg, alpha)
    if (threeWheels) {
      drawFrontRollingTire(canvas, RectF(-v * 0.10f, -v * 0.30f, v * 0.10f, -v * 0.02f), 6f, spinDeg, alpha)
    }
    fillPaint.color = bodyCol
    fillPaint.alpha = alpha
    canvas.drawRoundRect(RectF(-v * 0.48f, -v * 0.84f, v * 0.48f, -v * 0.24f), 16f, 16f, fillPaint)
    canvas.drawRoundRect(RectF(-v * 0.48f, -v * 0.84f, v * 0.48f, -v * 0.24f), 16f, 16f, strokePaint)
    fillPaint.color = roofCol
    fillPaint.alpha = alpha
    canvas.drawArc(RectF(-v * 0.50f, -v * 1.32f, v * 0.50f, -v * 0.62f), 180f, 180f, true, fillPaint)
    canvas.drawArc(RectF(-v * 0.50f, -v * 1.32f, v * 0.50f, -v * 0.62f), 180f, 180f, true, strokePaint)
    fillPaint.color = Color.argb(alpha, 186, 230, 253)
    canvas.drawRoundRect(RectF(-v * 0.34f, -v * 0.98f, v * 0.34f, -v * 0.68f), 8f, 8f, fillPaint)
    fillPaint.color = Color.argb(alpha, 254, 240, 138)
    canvas.drawCircle(0f, -v * 0.52f, v * 0.09f, fillPaint)
  }

  private fun drawFrontTractor(canvas: Canvas, v: Float, alpha: Int, col: Int, spinDeg: Float = 0f) {
    drawFrontRollingTire(canvas, RectF(-v * 0.68f, -v * 0.64f, -v * 0.42f, -v * 0.04f), 10f, spinDeg, alpha)
    drawFrontRollingTire(canvas, RectF(v * 0.42f, -v * 0.64f, v * 0.68f, -v * 0.04f), 10f, spinDeg, alpha)
    drawFrontRollingTire(canvas, RectF(-v * 0.34f, -v * 0.34f, -v * 0.20f, -v * 0.02f), 6f, spinDeg, alpha)
    drawFrontRollingTire(canvas, RectF(v * 0.20f, -v * 0.34f, v * 0.34f, -v * 0.02f), 6f, spinDeg, alpha)
    fillPaint.color = col
    fillPaint.alpha = alpha
    canvas.drawRoundRect(RectF(-v * 0.28f, -v * 0.88f, v * 0.28f, -v * 0.30f), 14f, 14f, fillPaint)
    canvas.drawRoundRect(RectF(-v * 0.28f, -v * 0.88f, v * 0.28f, -v * 0.30f), 14f, 14f, strokePaint)
    fillPaint.color = Color.argb(alpha, 51, 65, 85)
    canvas.drawRect(-v * 0.18f, -v * 0.64f, v * 0.18f, -v * 0.40f, fillPaint)
    canvas.drawRect(-v * 0.26f, -v * 1.18f, -v * 0.18f, -v * 0.86f, fillPaint)
    fillPaint.color = Color.argb(alpha, 254, 240, 138)
    canvas.drawCircle(-v * 0.32f, -v * 0.62f, v * 0.06f, fillPaint)
    canvas.drawCircle(v * 0.32f, -v * 0.62f, v * 0.06f, fillPaint)
  }

  private fun drawFrontBoxCart(canvas: Canvas, v: Float, alpha: Int, col: Int, spinDeg: Float = 0f) {
    drawFrontRollingTire(canvas, RectF(-v * 0.56f, -v * 0.42f, -v * 0.42f, -v * 0.02f), 6f, spinDeg, alpha)
    drawFrontRollingTire(canvas, RectF(v * 0.42f, -v * 0.42f, v * 0.56f, -v * 0.02f), 6f, spinDeg, alpha)
    fillPaint.color = col
    fillPaint.alpha = alpha
    canvas.drawRoundRect(RectF(-v * 0.44f, -v * 0.78f, v * 0.44f, -v * 0.32f), 8f, 8f, fillPaint)
    canvas.drawRoundRect(RectF(-v * 0.44f, -v * 0.78f, v * 0.44f, -v * 0.32f), 8f, 8f, strokePaint)
  }

  private fun drawTractor(canvas: Canvas, v: Float, spin: Float, alpha: Int, col: Int) {
    fillPaint.color = col
    fillPaint.alpha = alpha
    canvas.drawRoundRect(RectF(-v * 0.76f, -v * 0.84f, v * 0.76f, -v * 0.30f), 14f, 14f, fillPaint)
    canvas.drawRoundRect(RectF(-v * 0.72f, -v * 1.24f, -v * 0.12f, -v * 0.78f), 10f, 10f, fillPaint)
    fillPaint.color = Color.argb(alpha, 51, 65, 85)
    canvas.drawRect(v * 0.48f, -v * 1.15f, v * 0.56f, -v * 0.82f, fillPaint)
    drawWheel(canvas, -v * 0.46f, -v * 0.32f, v * 0.32f, spin, alpha)
    drawWheel(canvas, v * 0.54f, -v * 0.20f, v * 0.20f, spin, alpha)
  }

  private fun drawTrolley(canvas: Canvas, v: Float, spin: Float, alpha: Int, col: Int) {
    fillPaint.color = col
    fillPaint.alpha = alpha
    canvas.drawRoundRect(RectF(-v * 0.88f, -v * 0.78f, v * 0.76f, -v * 0.30f), 8f, 8f, fillPaint)
    canvas.drawRoundRect(RectF(-v * 0.88f, -v * 0.78f, v * 0.76f, -v * 0.30f), 8f, 8f, strokePaint)
    canvas.drawLine(v * 0.76f, -v * 0.40f, v * 1.05f, -v * 0.40f, strokePaint)
    drawWheel(canvas, -v * 0.42f, -v * 0.24f, v * 0.24f, spin, alpha)
    drawWheel(canvas, v * 0.28f, -v * 0.24f, v * 0.24f, spin, alpha)
  }

  private fun drawAutoRickshaw(canvas: Canvas, v: Float, spin: Float, alpha: Int, bodyCol: Int, roofCol: Int) {
    fillPaint.color = bodyCol
    fillPaint.alpha = alpha
    canvas.drawRoundRect(RectF(-v * 0.78f, -v * 0.85f, v * 0.30f, -v * 0.28f), 16f, 16f, fillPaint)
    canvas.drawRoundRect(RectF(-v * 0.78f, -v * 0.85f, v * 0.30f, -v * 0.28f), 16f, 16f, strokePaint)
    fillPaint.color = roofCol
    fillPaint.alpha = alpha
    canvas.drawArc(RectF(-v * 0.82f, -v * 1.35f, v * 0.72f, -v * 0.45f), 180f, 180f, true, fillPaint)
    canvas.drawLine(v * 0.30f, -v * 0.38f, v * 0.65f, -v * 0.78f, strokePaint)
    drawWheel(canvas, -v * 0.48f, -v * 0.22f, v * 0.22f, spin, alpha)
    drawWheel(canvas, v * 0.64f, -v * 0.20f, v * 0.20f, spin, alpha)
  }

  internal fun drawBike(canvas: Canvas, v: Float, spin: Float, alpha: Int, tankCol: Int) {
    drawWheel(canvas, -v * 0.58f, -v * 0.25f, v * 0.25f, spin, alpha)
    drawWheel(canvas, v * 0.58f, -v * 0.25f, v * 0.25f, spin, alpha)
    fillPaint.color = tankCol
    fillPaint.alpha = alpha
    canvas.drawRoundRect(RectF(-v * 0.35f, -v * 0.62f, v * 0.35f, -v * 0.34f), 12f, 12f, fillPaint)
    fillPaint.color = Color.argb(alpha, 15, 23, 42)
    canvas.drawRoundRect(RectF(-v * 0.50f, -v * 0.60f, 0f, -v * 0.48f), 6f, 6f, fillPaint)
    canvas.drawLine(v * 0.36f, -v * 0.78f, v * 0.58f, -v * 0.25f, strokePaint)
  }

  internal fun drawCar(canvas: Canvas, v: Float, spin: Float, alpha: Int, bodyCol: Int, sporty: Boolean) {
    fillPaint.color = bodyCol
    fillPaint.alpha = alpha
    canvas.drawRoundRect(RectF(-v * 0.92f, -v * 0.56f, v * 0.92f, -v * 0.16f), 20f, 20f, fillPaint)
    val roofH = if (sporty) -v * 0.84f else -v * 0.96f
    canvas.drawRoundRect(RectF(-v * 0.56f, roofH, v * 0.48f, -v * 0.52f), 24f, 24f, fillPaint)
    fillPaint.color = Color.argb(alpha, 186, 230, 253)
    canvas.drawRoundRect(RectF(-v * 0.46f, roofH + v * 0.08f, v * 0.36f, -v * 0.58f), 12f, 12f, fillPaint)
    drawWheel(canvas, -v * 0.54f, -v * 0.18f, v * 0.20f, spin, alpha)
    drawWheel(canvas, v * 0.54f, -v * 0.18f, v * 0.20f, spin, alpha)
  }

  internal fun drawVan(canvas: Canvas, v: Float, spin: Float, alpha: Int, bodyCol: Int, isAmbulance: Boolean) {
    fillPaint.color = bodyCol
    fillPaint.alpha = alpha
    canvas.drawRoundRect(RectF(-v * 0.95f, -v * 1.05f, v * 0.95f, -v * 0.22f), 16f, 16f, fillPaint)
    canvas.drawRoundRect(RectF(-v * 0.95f, -v * 1.05f, v * 0.95f, -v * 0.22f), 16f, 16f, strokePaint)
    if (isAmbulance) {
      fillPaint.color = Color.argb(alpha, 220, 38, 38)
      canvas.drawRect(-v * 0.46f, -v * 0.82f, -v * 0.34f, -v * 0.46f, fillPaint)
      canvas.drawRect(-v * 0.58f, -v * 0.70f, -v * 0.22f, -v * 0.58f, fillPaint)
    }
    fillPaint.color = Color.argb(alpha, 56, 189, 248)
    canvas.drawRoundRect(RectF(v * 0.44f, -v * 0.94f, v * 0.86f, -v * 0.58f), 8f, 8f, fillPaint)
    drawWheel(canvas, -v * 0.56f, -v * 0.22f, v * 0.22f, spin, alpha)
    drawWheel(canvas, v * 0.56f, -v * 0.22f, v * 0.22f, spin, alpha)
  }

  internal fun drawBus(canvas: Canvas, v: Float, spin: Float, alpha: Int, bodyCol: Int) {
    fillPaint.color = bodyCol
    fillPaint.alpha = alpha
    canvas.drawRoundRect(RectF(-v * 1.0f, -v * 1.08f, v * 1.0f, -v * 0.22f), 16f, 16f, fillPaint)
    fillPaint.color = Color.argb(alpha, 186, 230, 253)
    for (i in 0..3) {
      val wx = -v * 0.84f + i * v * 0.42f
      canvas.drawRoundRect(RectF(wx, -v * 0.94f, wx + v * 0.32f, -v * 0.56f), 6f, 6f, fillPaint)
    }
    drawWheel(canvas, -v * 0.62f, -v * 0.22f, v * 0.22f, spin, alpha)
    drawWheel(canvas, v * 0.62f, -v * 0.22f, v * 0.22f, spin, alpha)
  }

  internal fun drawTruck(canvas: Canvas, v: Float, spin: Float, alpha: Int, cargoCol: Int) {
    fillPaint.color = cargoCol
    fillPaint.alpha = alpha
    canvas.drawRoundRect(RectF(-v * 1.0f, -v * 1.08f, v * 0.28f, -v * 0.26f), 10f, 10f, fillPaint)
    fillPaint.color = Color.argb(alpha, 220, 38, 38)
    canvas.drawRoundRect(RectF(v * 0.30f, -v * 0.98f, v * 0.98f, -v * 0.26f), 14f, 14f, fillPaint)
    fillPaint.color = Color.argb(alpha, 186, 230, 253)
    canvas.drawRoundRect(RectF(v * 0.50f, -v * 0.88f, v * 0.90f, -v * 0.54f), 8f, 8f, fillPaint)
    drawWheel(canvas, -v * 0.60f, -v * 0.24f, v * 0.23f, spin, alpha)
    drawWheel(canvas, v * 0.62f, -v * 0.24f, v * 0.23f, spin, alpha)
  }

  internal fun drawFrontRollingTire(
    canvas: Canvas,
    rect: RectF,
    cornerRadius: Float,
    spinDeg: Float,
    alpha: Int,
  ) {
    fillPaint.color = Color.argb(alpha, 24, 30, 44)
    canvas.drawRoundRect(rect, cornerRadius, cornerRadius, fillPaint)

    val h = rect.height().coerceAtLeast(4f)
    val bandCount = 4
    val spacing = h / bandCount
    val phase = ((spinDeg % 360f) + 360f) % 360f / 360f
    val barHalfH = (spacing * 0.16f).coerceAtLeast(1.4f)
    val marginX = (rect.width() * 0.14f).coerceAtLeast(1.2f)

    val clip = Path().apply { addRoundRect(rect, cornerRadius, cornerRadius, Path.Direction.CW) }
    canvas.save()
    canvas.clipPath(clip)
    for (i in -1..bandCount) {
      val cy = rect.top + (i + phase) * spacing
      fillPaint.color = if ((i and 1) == 0) {
        Color.argb(alpha, 100, 116, 139)
      } else {
        Color.argb(alpha, 148, 163, 184)
      }
      canvas.drawRect(rect.left + marginX, cy - barHalfH, rect.right - marginX, cy + barHalfH, fillPaint)
    }
    canvas.restore()
  }

  internal fun drawWheel(canvas: Canvas, cx: Float, cy: Float, radius: Float, spinDeg: Float, alpha: Int) {
    val prevStrokeColor = strokePaint.color
    val prevStrokeWidth = strokePaint.strokeWidth

    canvas.save()
    canvas.translate(cx, cy)
    canvas.rotate(spinDeg)

    // Outer rubber tire
    fillPaint.color = Color.argb(alpha, 24, 30, 44)
    canvas.drawCircle(0f, 0f, radius, fillPaint)

    // Crisp outer tread notches + one bright sidewall marker (makes rotation unmistakably clear)
    for (i in 0 until 8) {
      val a = i * 45f * (PI.toFloat() / 180f)
      fillPaint.color = if (i == 0) Color.argb(alpha, 226, 232, 240) else Color.argb(alpha, 100, 116, 139)
      canvas.drawCircle(cos(a) * radius * 0.85f, sin(a) * radius * 0.85f, (radius * 0.115f).coerceAtLeast(1.8f), fillPaint)
    }

    // Metallic rim disc
    fillPaint.color = Color.argb(alpha, 226, 232, 240)
    canvas.drawCircle(0f, 0f, radius * 0.60f, fillPaint)

    // 5 bold asymmetric spokes (72 deg spacing avoids 60-deg visual aliasing)
    strokePaint.color = Color.argb(alpha, 30, 41, 59)
    strokePaint.strokeWidth = (radius * 0.16f).coerceAtLeast(2.2f)
    for (i in 0 until 5) {
      val a = i * 72f * (PI.toFloat() / 180f)
      canvas.drawLine(0f, 0f, cos(a) * radius * 0.56f, sin(a) * radius * 0.56f, strokePaint)
    }

    // Center hub + contrasting lug/valve accent
    fillPaint.color = Color.argb(alpha, 245, 158, 11)
    canvas.drawCircle(0f, 0f, radius * 0.20f, fillPaint)
    fillPaint.color = Color.argb(alpha, 220, 38, 38)
    canvas.drawCircle(radius * 0.36f, 0f, (radius * 0.10f).coerceAtLeast(1.6f), fillPaint)

    canvas.restore()

    strokePaint.color = prevStrokeColor
    strokePaint.strokeWidth = prevStrokeWidth
  }
}
