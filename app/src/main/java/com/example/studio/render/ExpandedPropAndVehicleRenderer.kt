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
 * Renders the +38 daily props (including screenshot-style Picnic Mat, Green Glass Bottle,
 * and Mineral Water Bottle) and +31 rigged vehicles/aircraft with bold cartoon ink outlines,
 * cel-shading, and spinning wheels/rotors.
 */
object ExpandedPropAndVehicleRenderer {

  private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeCap = Paint.Cap.ROUND
    strokeJoin = Paint.Join.ROUND
  }
  private val shinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeCap = Paint.Cap.ROUND
  }

  fun drawExtraPropOrVehicle(
    canvas: Canvas,
    cat: PropCategory,
    state: EvaluatedElementState,
    s: Float,
    alpha: Int,
  ) {
    val tint = state.element.colorTintHex
    val front = state.element.isFrontView
    fillPaint.shader = null
    fillPaint.colorFilter = null
    strokePaint.shader = null
    strokePaint.colorFilter = null
    strokePaint.color = Color.argb(alpha, 18, 20, 28)
    strokePaint.strokeWidth = (s * 0.045f).coerceIn(2f, 5f)
    shinePaint.color = Color.argb((140 * (alpha / 255f)).toInt(), 255, 255, 255)
    shinePaint.strokeWidth = (s * 0.032f).coerceIn(1.5f, 3.6f)

    when (cat) {
      // ======== +6 FRUITS & VEG ========
      PropCategory.SANTRA_ORANGE -> {
        fillPaint.color = Color.argb(alpha, 249, 115, 22)
        canvas.drawCircle(0f, 0f, s * 0.21f, fillPaint)
        canvas.drawCircle(0f, 0f, s * 0.21f, strokePaint)
        canvas.drawArc(RectF(-s * 0.14f, -s * 0.14f, s * 0.14f, s * 0.14f), 200f, 70f, false, shinePaint)
        fillPaint.color = Color.argb(alpha, 22, 163, 74)
        canvas.drawOval(RectF(-s * 0.02f, -s * 0.28f, s * 0.14f, -s * 0.17f), fillPaint)
        canvas.drawOval(RectF(-s * 0.02f, -s * 0.28f, s * 0.14f, -s * 0.17f), strokePaint)
      }
      PropCategory.ANGUR_GRAPES -> {
        val pts = listOf(-0.10f to -0.06f, 0.10f to -0.06f, 0f to -0.04f, -0.06f to 0.08f, 0.06f to 0.08f, 0f to 0.20f)
        fillPaint.color = Color.argb(alpha, 147, 51, 234)
        pts.forEach { (gx, gy) ->
          canvas.drawCircle(gx * s, gy * s, s * 0.095f, fillPaint)
          canvas.drawCircle(gx * s, gy * s, s * 0.095f, strokePaint)
        }
        fillPaint.color = Color.argb(alpha, 22, 163, 74)
        canvas.drawOval(RectF(-s * 0.06f, -s * 0.24f, s * 0.14f, -s * 0.13f), fillPaint)
        canvas.drawOval(RectF(-s * 0.06f, -s * 0.24f, s * 0.14f, -s * 0.13f), strokePaint)
      }
      PropCategory.ANAAR_POMEGRANATE -> {
        fillPaint.color = Color.argb(alpha, 225, 29, 72)
        canvas.drawCircle(0f, s * 0.02f, s * 0.20f, fillPaint)
        canvas.drawCircle(0f, s * 0.02f, s * 0.20f, strokePaint)
        val crown = Path().apply {
          moveTo(-s * 0.08f, -s * 0.16f); lineTo(-s * 0.10f, -s * 0.26f); lineTo(0f, -s * 0.21f)
          lineTo(s * 0.10f, -s * 0.26f); lineTo(s * 0.08f, -s * 0.16f); close()
        }
        canvas.drawPath(crown, fillPaint); canvas.drawPath(crown, strokePaint)
      }
      PropCategory.ANANNAS_PINEAPPLE -> {
        fillPaint.color = Color.argb(alpha, 22, 163, 74)
        val leaf = Path().apply {
          moveTo(-s * 0.12f, -s * 0.16f); lineTo(-s * 0.16f, -s * 0.36f); lineTo(0f, -s * 0.24f)
          lineTo(0f, -s * 0.42f); lineTo(s * 0.06f, -s * 0.24f); lineTo(s * 0.16f, -s * 0.36f)
          lineTo(s * 0.12f, -s * 0.16f); close()
        }
        canvas.drawPath(leaf, fillPaint); canvas.drawPath(leaf, strokePaint)
        fillPaint.color = Color.argb(alpha, 234, 179, 8)
        val r = RectF(-s * 0.17f, -s * 0.18f, s * 0.17f, s * 0.26f)
        canvas.drawOval(r, fillPaint); canvas.drawOval(r, strokePaint)
        canvas.drawLine(-s * 0.10f, -s * 0.08f, s * 0.10f, s * 0.14f, strokePaint)
        canvas.drawLine(s * 0.10f, -s * 0.08f, -s * 0.10f, s * 0.14f, strokePaint)
      }
      PropCategory.GAJAR_CARROT -> {
        fillPaint.color = Color.argb(alpha, 22, 163, 74)
        canvas.drawOval(RectF(-s * 0.09f, -s * 0.32f, s * 0.09f, -s * 0.16f), fillPaint)
        fillPaint.color = Color.argb(alpha, 249, 115, 22)
        val p = Path().apply {
          moveTo(-s * 0.12f, -s * 0.18f); lineTo(s * 0.12f, -s * 0.18f); lineTo(0f, s * 0.30f); close()
        }
        canvas.drawPath(p, fillPaint); canvas.drawPath(p, strokePaint)
      }
      PropCategory.BHUTTA_CORN -> {
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        val cob = RectF(-s * 0.11f, -s * 0.24f, s * 0.11f, s * 0.22f)
        canvas.drawOval(cob, fillPaint); canvas.drawOval(cob, strokePaint)
        fillPaint.color = Color.argb(alpha, 22, 163, 74)
        val husk = Path().apply {
          moveTo(-s * 0.14f, s * 0.02f); quadTo(0f, s * 0.32f, s * 0.14f, s * 0.02f)
          lineTo(0f, s * 0.28f); close()
        }
        canvas.drawPath(husk, fillPaint); canvas.drawPath(husk, strokePaint)
      }

      // ======== +9 BAGS & CONTAINERS ========
      PropCategory.POTLI_POUCH -> {
        fillPaint.color = Color.argb(alpha, 220, 38, 38)
        canvas.drawCircle(0f, s * 0.08f, s * 0.20f, fillPaint)
        canvas.drawCircle(0f, s * 0.08f, s * 0.20f, strokePaint)
        val top = Path().apply {
          moveTo(-s * 0.12f, -s * 0.24f); lineTo(s * 0.12f, -s * 0.24f)
          lineTo(s * 0.06f, -s * 0.08f); lineTo(-s * 0.06f, -s * 0.08f); close()
        }
        canvas.drawPath(top, fillPaint); canvas.drawPath(top, strokePaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawRect(-s * 0.08f, -s * 0.12f, s * 0.08f, -s * 0.06f, fillPaint)
      }
      PropCategory.BACKPACK -> {
        fillPaint.color = Color.argb(alpha, 37, 99, 235)
        val r = RectF(-s * 0.24f, -s * 0.24f, s * 0.24f, s * 0.30f)
        canvas.drawRoundRect(r, 14f, 14f, fillPaint); canvas.drawRoundRect(r, 14f, 14f, strokePaint)
        fillPaint.color = Color.argb(alpha, 56, 189, 248)
        val pock = RectF(-s * 0.16f, s * 0.02f, s * 0.16f, s * 0.22f)
        canvas.drawRoundRect(pock, 8f, 8f, fillPaint); canvas.drawRoundRect(pock, 8f, 8f, strokePaint)
      }
      PropCategory.TIFFIN_BOX -> {
        fillPaint.color = Color.argb(alpha, 226, 232, 240)
        for (i in 0..2) {
          val y = -s * 0.16f + i * s * 0.14f
          val r = RectF(-s * 0.18f, y, s * 0.18f, y + s * 0.13f)
          canvas.drawRoundRect(r, 5f, 5f, fillPaint); canvas.drawRoundRect(r, 5f, 5f, strokePaint)
        }
        canvas.drawArc(RectF(-s * 0.22f, -s * 0.30f, s * 0.22f, s * 0.28f), 180f, 180f, false, strokePaint)
      }
      PropCategory.PICNIC_BASKET -> {
        canvas.drawArc(RectF(-s * 0.22f, -s * 0.36f, s * 0.22f, -s * 0.04f), 180f, 180f, false, strokePaint)
        fillPaint.color = Color.argb(alpha, 217, 119, 6)
        val b = RectF(-s * 0.30f, -s * 0.08f, s * 0.30f, s * 0.24f)
        canvas.drawRoundRect(b, 8f, 8f, fillPaint); canvas.drawRoundRect(b, 8f, 8f, strokePaint)
        fillPaint.color = Color.argb(alpha, 239, 68, 68)
        canvas.drawRect(-s * 0.32f, -s * 0.12f, s * 0.32f, -s * 0.02f, fillPaint)
        canvas.drawRect(-s * 0.32f, -s * 0.12f, s * 0.32f, -s * 0.02f, strokePaint)
      }
      PropCategory.GHEE_POT -> {
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawCircle(0f, s * 0.05f, s * 0.21f, fillPaint)
        canvas.drawCircle(0f, s * 0.05f, s * 0.21f, strokePaint)
        fillPaint.color = Color.argb(alpha, 234, 88, 12)
        canvas.drawRoundRect(RectF(-s * 0.12f, -s * 0.22f, s * 0.12f, -s * 0.10f), 4f, 4f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.12f, -s * 0.22f, s * 0.12f, -s * 0.10f), 4f, 4f, strokePaint)
      }
      PropCategory.JERRYCAN -> {
        fillPaint.color = Color.argb(alpha, 220, 38, 38)
        val r = RectF(-s * 0.22f, -s * 0.22f, s * 0.22f, s * 0.26f)
        canvas.drawRoundRect(r, 8f, 8f, fillPaint); canvas.drawRoundRect(r, 8f, 8f, strokePaint)
        canvas.drawLine(-s * 0.12f, -s * 0.10f, s * 0.12f, s * 0.14f, strokePaint)
        canvas.drawLine(s * 0.12f, -s * 0.10f, -s * 0.12f, s * 0.14f, strokePaint)
      }
      PropCategory.BORI_SACK -> {
        fillPaint.color = Color.argb(alpha, 180, 130, 75)
        val r = RectF(-s * 0.26f, -s * 0.18f, s * 0.26f, s * 0.28f)
        canvas.drawRoundRect(r, 16f, 16f, fillPaint); canvas.drawRoundRect(r, 16f, 16f, strokePaint)
        canvas.drawLine(-s * 0.12f, -s * 0.18f, s * 0.12f, -s * 0.18f, strokePaint)
      }
      PropCategory.TRUNK_BOX -> {
        fillPaint.color = Color.argb(alpha, 71, 85, 105)
        val r = RectF(-s * 0.34f, -s * 0.18f, s * 0.34f, s * 0.24f)
        canvas.drawRoundRect(r, 6f, 6f, fillPaint); canvas.drawRoundRect(r, 6f, 6f, strokePaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawRect(-s * 0.06f, -s * 0.04f, s * 0.06f, s * 0.06f, fillPaint)
      }
      PropCategory.GIFT_BOX -> {
        fillPaint.color = Color.argb(alpha, 236, 72, 153)
        val r = RectF(-s * 0.24f, -s * 0.18f, s * 0.24f, s * 0.24f)
        canvas.drawRoundRect(r, 6f, 6f, fillPaint); canvas.drawRoundRect(r, 6f, 6f, strokePaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawRect(-s * 0.05f, -s * 0.18f, s * 0.05f, s * 0.24f, fillPaint)
        canvas.drawRect(-s * 0.24f, -s * 0.02f, s * 0.24f, s * 0.06f, fillPaint)
      }

      // ======== +10 WEAPONS & TOOLS ========
      PropCategory.TRISHUL -> {
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawRect(-s * 0.03f, -s * 0.45f, s * 0.03f, s * 0.36f, fillPaint)
        canvas.drawArc(RectF(-s * 0.22f, -s * 0.72f, s * 0.22f, -s * 0.24f), 0f, 180f, false, strokePaint)
        canvas.drawLine(0f, -s * 0.86f, 0f, s * 0.36f, strokePaint)
        canvas.drawLine(-s * 0.22f, -s * 0.72f, -s * 0.22f, -s * 0.48f, strokePaint)
        canvas.drawLine(s * 0.22f, -s * 0.72f, s * 0.22f, -s * 0.48f, strokePaint)
      }
      PropCategory.GADA_MACE -> {
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawRect(-s * 0.04f, -s * 0.24f, s * 0.04f, s * 0.34f, fillPaint)
        canvas.drawCircle(0f, -s * 0.34f, s * 0.22f, fillPaint)
        canvas.drawCircle(0f, -s * 0.34f, s * 0.22f, strokePaint)
      }
      PropCategory.DHANUSH_BOW -> {
        strokePaint.color = Color.argb(alpha, 180, 83, 9)
        canvas.drawArc(RectF(-s * 0.18f, -s * 0.56f, s * 0.28f, s * 0.56f), -90f, 180f, false, strokePaint)
        strokePaint.color = Color.argb(alpha, 226, 232, 240)
        canvas.drawLine(s * 0.05f, -s * 0.56f, s * 0.05f, s * 0.56f, strokePaint)
      }
      PropCategory.TIR_ARROW -> {
        canvas.drawLine(-s * 0.46f, 0f, s * 0.44f, 0f, strokePaint)
        fillPaint.color = Color.argb(alpha, 203, 213, 225)
        val tip = Path().apply { moveTo(s * 0.40f, -s * 0.08f); lineTo(s * 0.56f, 0f); lineTo(s * 0.40f, s * 0.08f); close() }
        canvas.drawPath(tip, fillPaint); canvas.drawPath(tip, strokePaint)
        fillPaint.color = Color.argb(alpha, 220, 38, 38)
        canvas.drawRect(-s * 0.52f, -s * 0.07f, -s * 0.34f, s * 0.07f, fillPaint)
      }
      PropCategory.CHAKRA_DISC -> {
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawCircle(0f, 0f, s * 0.25f, fillPaint)
        canvas.drawCircle(0f, 0f, s * 0.25f, strokePaint)
        fillPaint.color = Color.argb(alpha, 234, 88, 12)
        canvas.drawCircle(0f, 0f, s * 0.09f, fillPaint)
      }
      PropCategory.BELCHA_SHOVEL, PropCategory.FAWDA_SPADE -> {
        fillPaint.color = Color.argb(alpha, 146, 64, 14)
        canvas.drawRect(-s * 0.035f, -s * 0.62f, s * 0.035f, s * 0.14f, fillPaint)
        fillPaint.color = Color.argb(alpha, 148, 163, 184)
        val blade = RectF(-s * 0.16f, s * 0.10f, s * 0.16f, s * 0.36f)
        canvas.drawRoundRect(blade, 8f, 8f, fillPaint); canvas.drawRoundRect(blade, 8f, 8f, strokePaint)
      }
      PropCategory.WRENCH -> {
        fillPaint.color = Color.argb(alpha, 148, 163, 184)
        val r = RectF(-s * 0.06f, -s * 0.34f, s * 0.06f, s * 0.32f)
        canvas.drawRoundRect(r, 6f, 6f, fillPaint); canvas.drawRoundRect(r, 6f, 6f, strokePaint)
        canvas.drawCircle(0f, -s * 0.36f, s * 0.13f, fillPaint)
        canvas.drawCircle(0f, -s * 0.36f, s * 0.13f, strokePaint)
      }
      PropCategory.SAW_AARI -> {
        fillPaint.color = Color.argb(alpha, 180, 83, 9)
        canvas.drawRoundRect(RectF(-s * 0.36f, -s * 0.10f, -s * 0.14f, s * 0.12f), 6f, 6f, fillPaint)
        fillPaint.color = Color.argb(alpha, 203, 213, 225)
        val blade = Path().apply {
          moveTo(-s * 0.14f, -s * 0.08f); lineTo(s * 0.44f, -s * 0.02f); lineTo(s * 0.44f, s * 0.10f); lineTo(-s * 0.14f, s * 0.12f); close()
        }
        canvas.drawPath(blade, fillPaint); canvas.drawPath(blade, strokePaint)
      }
      PropCategory.MAGNIFIER -> {
        fillPaint.color = Color.argb(alpha, 120, 53, 15)
        canvas.drawRect(-s * 0.04f, s * 0.10f, s * 0.04f, s * 0.38f, fillPaint)
        fillPaint.color = Color.argb((155 * (alpha / 255f)).toInt(), 186, 230, 253)
        canvas.drawCircle(0f, -s * 0.10f, s * 0.20f, fillPaint)
        canvas.drawCircle(0f, -s * 0.10f, s * 0.20f, strokePaint)
      }

      // ======== +13 KITCHEN & DAILY (SCREENSHOT PROPS!) ========
      PropCategory.PICNIC_MAT -> {
        // Striped colorful woven picnic chatai mat matching reference screenshot!
        val v = s * 2.2f
        val stripeCols = listOf(
          Color.argb(alpha, 253, 230, 138),
          Color.argb(alpha, 245, 158, 11),
          Color.argb(alpha, 254, 249, 231),
          Color.argb(alpha, 56, 189, 248),
          Color.argb(alpha, 245, 158, 11),
        )
        val matPath = Path().apply {
          moveTo(-v * 0.92f, -v * 0.18f); lineTo(v * 0.85f, -v * 0.18f)
          lineTo(v * 1.15f, v * 0.26f); lineTo(-v * 1.15f, v * 0.26f); close()
        }
        canvas.save()
        canvas.clipPath(matPath)
        val bandH = (v * 0.44f) / stripeCols.size
        stripeCols.forEachIndexed { idx, col ->
          fillPaint.color = col
          val topY = -v * 0.18f + idx * bandH
          canvas.drawRect(-v * 1.2f, topY, v * 1.2f, topY + bandH + 1f, fillPaint)
        }
        canvas.restore()
        canvas.drawPath(matPath, strokePaint)
      }
      PropCategory.GREEN_GLASS_BOTTLE -> {
        // Emerald glass bottle with yellow label + gold neck foil matching screenshot!
        val body = Path().apply {
          moveTo(-s * 0.06f, -s * 0.44f); lineTo(s * 0.06f, -s * 0.44f)
          lineTo(s * 0.07f, -s * 0.24f); quadTo(s * 0.18f, -s * 0.18f, s * 0.17f, -s * 0.04f)
          lineTo(s * 0.17f, s * 0.34f); quadTo(0f, s * 0.40f, -s * 0.17f, s * 0.34f)
          lineTo(-s * 0.17f, -s * 0.04f); quadTo(-s * 0.18f, -s * 0.18f, -s * 0.07f, -s * 0.24f); close()
        }
        fillPaint.color = Color.argb(alpha, 21, 128, 61)
        canvas.drawPath(body, fillPaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawRect(-s * 0.065f, -s * 0.44f, s * 0.065f, -s * 0.34f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.12f, -s * 0.02f, s * 0.12f, s * 0.22f), 5f, 5f, fillPaint)
        canvas.drawLine(-s * 0.11f, -s * 0.10f, -s * 0.11f, s * 0.28f, shinePaint)
        canvas.drawPath(body, strokePaint)
      }
      PropCategory.MINERAL_WATER_BOTTLE -> {
        // Clear sky-blue mineral bottle with crisp red cap + blue label matching screenshot!
        val body = RectF(-s * 0.17f, -s * 0.20f, s * 0.17f, s * 0.34f)
        fillPaint.color = Color.argb((210 * (alpha / 255f)).toInt(), 186, 230, 253)
        canvas.drawRoundRect(body, 14f, 14f, fillPaint)
        canvas.drawRoundRect(body, 14f, 14f, strokePaint)
        fillPaint.color = Color.argb(alpha, 2, 132, 199)
        canvas.drawRect(-s * 0.16f, -s * 0.02f, s * 0.16f, s * 0.16f, fillPaint)
        fillPaint.color = Color.argb(alpha, 220, 38, 38)
        val cap = RectF(-s * 0.08f, -s * 0.32f, s * 0.08f, -s * 0.20f)
        canvas.drawRoundRect(cap, 4f, 4f, fillPaint); canvas.drawRoundRect(cap, 4f, 4f, strokePaint)
        canvas.drawLine(-s * 0.10f, -s * 0.12f, -s * 0.10f, s * 0.26f, shinePaint)
      }
      PropCategory.LOTA_TUMBLER -> {
        fillPaint.color = Color.argb(alpha, 217, 119, 6)
        canvas.drawCircle(0f, s * 0.06f, s * 0.20f, fillPaint)
        canvas.drawCircle(0f, s * 0.06f, s * 0.20f, strokePaint)
        canvas.drawRoundRect(RectF(-s * 0.12f, -s * 0.22f, s * 0.12f, -s * 0.10f), 4f, 4f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.12f, -s * 0.22f, s * 0.12f, -s * 0.10f), 4f, 4f, strokePaint)
      }
      PropCategory.TAWA_PAN -> {
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawCircle(-s * 0.08f, 0f, s * 0.24f, fillPaint)
        canvas.drawCircle(-s * 0.08f, 0f, s * 0.24f, strokePaint)
        canvas.drawRoundRect(RectF(s * 0.12f, -s * 0.04f, s * 0.44f, s * 0.04f), 4f, 4f, fillPaint)
      }
      PropCategory.BELAN_ROLLING -> {
        fillPaint.color = Color.argb(alpha, 180, 83, 9)
        val r = RectF(-s * 0.24f, -s * 0.08f, s * 0.24f, s * 0.08f)
        canvas.drawRoundRect(r, 6f, 6f, fillPaint); canvas.drawRoundRect(r, 6f, 6f, strokePaint)
        canvas.drawRect(-s * 0.40f, -s * 0.03f, -s * 0.24f, s * 0.03f, fillPaint)
        canvas.drawRect(s * 0.24f, -s * 0.03f, s * 0.40f, s * 0.03f, fillPaint)
      }
      PropCategory.GUITAR -> {
        fillPaint.color = Color.argb(alpha, 217, 119, 6)
        canvas.drawCircle(0f, s * 0.16f, s * 0.22f, fillPaint); canvas.drawCircle(0f, s * 0.16f, s * 0.22f, strokePaint)
        canvas.drawCircle(0f, -s * 0.04f, s * 0.16f, fillPaint); canvas.drawCircle(0f, -s * 0.04f, s * 0.16f, strokePaint)
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawCircle(0f, s * 0.10f, s * 0.07f, fillPaint)
        canvas.drawRect(-s * 0.04f, -s * 0.56f, s * 0.04f, -s * 0.16f, fillPaint)
      }
      PropCategory.DHOLAK -> {
        fillPaint.color = Color.argb(alpha, 180, 83, 9)
        val barrel = RectF(-s * 0.26f, -s * 0.16f, s * 0.26f, s * 0.16f)
        canvas.drawRoundRect(barrel, 18f, 18f, fillPaint); canvas.drawRoundRect(barrel, 18f, 18f, strokePaint)
        fillPaint.color = Color.argb(alpha, 254, 243, 199)
        canvas.drawOval(RectF(-s * 0.30f, -s * 0.15f, -s * 0.20f, s * 0.15f), fillPaint)
        canvas.drawOval(RectF(s * 0.20f, -s * 0.15f, s * 0.30f, s * 0.15f), fillPaint)
      }
      PropCategory.CAMERA_DSLR -> {
        val camCol = PropAndVehicleRenderer.applyTint(Color.rgb(30, 41, 59), tint, alpha)
        fillPaint.color = camCol
        if (front) {
          canvas.drawRoundRect(RectF(-s * 0.14f, -s * 0.24f, s * 0.14f, -s * 0.14f), 6f, 6f, fillPaint)
          canvas.drawRoundRect(RectF(-s * 0.14f, -s * 0.24f, s * 0.14f, -s * 0.14f), 6f, 6f, strokePaint)
          val body = RectF(-s * 0.28f, -s * 0.16f, s * 0.28f, s * 0.20f)
          canvas.drawRoundRect(body, 10f, 10f, fillPaint); canvas.drawRoundRect(body, 10f, 10f, strokePaint)
          fillPaint.color = Color.argb(alpha, 56, 189, 248)
          canvas.drawCircle(0f, s * 0.02f, s * 0.12f, fillPaint); canvas.drawCircle(0f, s * 0.02f, s * 0.12f, strokePaint)
          fillPaint.color = Color.argb(alpha, 248, 250, 252)
          canvas.drawCircle(-s * 0.17f, -s * 0.09f, s * 0.032f, fillPaint)
        } else {
          canvas.drawRoundRect(RectF(-s * 0.22f, -s * 0.23f, 0f, -s * 0.13f), 5f, 5f, fillPaint)
          val body = RectF(-s * 0.28f, -s * 0.15f, s * 0.10f, s * 0.20f)
          canvas.drawRoundRect(body, 8f, 8f, fillPaint); canvas.drawRoundRect(body, 8f, 8f, strokePaint)
          fillPaint.color = Color.argb(alpha, 15, 23, 42)
          canvas.drawRoundRect(RectF(s * 0.08f, -s * 0.08f, s * 0.30f, s * 0.14f), 5f, 5f, fillPaint)
          canvas.drawRoundRect(RectF(s * 0.08f, -s * 0.08f, s * 0.30f, s * 0.14f), 5f, 5f, strokePaint)
          fillPaint.color = Color.argb(alpha, 56, 189, 248)
          canvas.drawOval(RectF(s * 0.25f, -s * 0.06f, s * 0.32f, s * 0.12f), fillPaint)
        }
      }
      PropCategory.LAPTOP -> {
        fillPaint.color = Color.argb(alpha, 51, 65, 85)
        canvas.drawRoundRect(RectF(-s * 0.28f, -s * 0.26f, s * 0.28f, s * 0.08f), 6f, 6f, fillPaint)
        fillPaint.color = Color.argb(alpha, 56, 189, 248)
        canvas.drawRoundRect(RectF(-s * 0.23f, -s * 0.21f, s * 0.23f, s * 0.04f), 4f, 4f, fillPaint)
        fillPaint.color = Color.argb(alpha, 148, 163, 184)
        canvas.drawRoundRect(RectF(-s * 0.34f, s * 0.08f, s * 0.34f, s * 0.18f), 4f, 4f, fillPaint)
      }
      PropCategory.TROPHY_CUP -> {
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        val cup = Path().apply {
          moveTo(-s * 0.22f, -s * 0.24f); lineTo(s * 0.22f, -s * 0.24f)
          quadTo(s * 0.18f, s * 0.08f, 0f, s * 0.10f)
          quadTo(-s * 0.18f, s * 0.08f, -s * 0.22f, -s * 0.24f); close()
        }
        canvas.drawPath(cup, fillPaint); canvas.drawPath(cup, strokePaint)
        canvas.drawRect(-s * 0.14f, s * 0.14f, s * 0.14f, s * 0.26f, fillPaint)
      }
      PropCategory.NEWSPAPER -> {
        fillPaint.color = Color.argb(alpha, 241, 245, 249)
        val r = RectF(-s * 0.28f, -s * 0.20f, s * 0.28f, s * 0.22f)
        canvas.drawRoundRect(r, 4f, 4f, fillPaint); canvas.drawRoundRect(r, 4f, 4f, strokePaint)
        canvas.drawLine(-s * 0.20f, -s * 0.10f, s * 0.20f, -s * 0.10f, strokePaint)
        canvas.drawLine(-s * 0.20f, 0f, s * 0.20f, 0f, strokePaint)
        canvas.drawLine(-s * 0.20f, s * 0.10f, s * 0.08f, s * 0.10f, strokePaint)
      }
      PropCategory.DIYA_LAMP -> {
        fillPaint.color = Color.argb(alpha, 194, 65, 12)
        canvas.drawArc(RectF(-s * 0.24f, -s * 0.06f, s * 0.24f, s * 0.22f), 0f, 180f, true, fillPaint)
        canvas.drawArc(RectF(-s * 0.24f, -s * 0.06f, s * 0.24f, s * 0.22f), 0f, 180f, true, strokePaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawOval(RectF(-s * 0.07f, -s * 0.24f, s * 0.07f, -s * 0.02f), fillPaint)
      }

      // ======== +12 HOME, FURNITURE, VILLAGE & NATURE PROPS (3/4 + FRONT VIEW) ========
      PropCategory.CHAIR_KURSI -> {
        val wood = PropAndVehicleRenderer.applyTint(Color.rgb(180, 83, 9), tint, alpha)
        val seat = PropAndVehicleRenderer.applyTint(Color.rgb(217, 119, 6), tint, alpha)
        if (front) {
          // Symmetrical front chair
          fillPaint.color = wood
          canvas.drawRoundRect(RectF(-s * 0.24f, -s * 0.68f, s * 0.24f, -s * 0.06f), 8f, 8f, fillPaint)
          canvas.drawRoundRect(RectF(-s * 0.24f, -s * 0.68f, s * 0.24f, -s * 0.06f), 8f, 8f, strokePaint)
          fillPaint.color = seat
          canvas.drawRoundRect(RectF(-s * 0.28f, -s * 0.10f, s * 0.28f, s * 0.02f), 6f, 6f, fillPaint)
          canvas.drawRoundRect(RectF(-s * 0.28f, -s * 0.10f, s * 0.28f, s * 0.02f), 6f, 6f, strokePaint)
          fillPaint.color = wood
          canvas.drawRoundRect(RectF(-s * 0.24f, 0f, -s * 0.16f, s * 0.36f), 4f, 4f, fillPaint)
          canvas.drawRoundRect(RectF(-s * 0.24f, 0f, -s * 0.16f, s * 0.36f), 4f, 4f, strokePaint)
          canvas.drawRoundRect(RectF(s * 0.16f, 0f, s * 0.24f, s * 0.36f), 4f, 4f, fillPaint)
          canvas.drawRoundRect(RectF(s * 0.16f, 0f, s * 0.24f, s * 0.36f), 4f, 4f, strokePaint)
        } else {
          // 3/4 perspective chair
          fillPaint.color = wood
          val back = Path().apply {
            moveTo(-s * 0.26f, -s * 0.68f); lineTo(-s * 0.06f, -s * 0.64f)
            lineTo(-s * 0.06f, -s * 0.08f); lineTo(-s * 0.26f, -s * 0.06f); close()
          }
          canvas.drawPath(back, fillPaint); canvas.drawPath(back, strokePaint)
          canvas.drawRoundRect(RectF(-s * 0.24f, -s * 0.04f, -s * 0.16f, s * 0.36f), 4f, 4f, fillPaint)
          canvas.drawRoundRect(RectF(-s * 0.24f, -s * 0.04f, -s * 0.16f, s * 0.36f), 4f, 4f, strokePaint)
          canvas.drawRoundRect(RectF(s * 0.12f, -s * 0.02f, s * 0.20f, s * 0.36f), 4f, 4f, fillPaint)
          canvas.drawRoundRect(RectF(s * 0.12f, -s * 0.02f, s * 0.20f, s * 0.36f), 4f, 4f, strokePaint)
          canvas.drawRoundRect(RectF(s * 0.22f, -s * 0.08f, s * 0.29f, s * 0.28f), 4f, 4f, fillPaint)
          canvas.drawRoundRect(RectF(s * 0.22f, -s * 0.08f, s * 0.29f, s * 0.28f), 4f, 4f, strokePaint)
          fillPaint.color = seat
          val seatPath = Path().apply {
            moveTo(-s * 0.28f, -s * 0.06f); lineTo(s * 0.04f, -s * 0.12f)
            lineTo(s * 0.32f, -s * 0.04f); lineTo(s * 0.16f, s * 0.05f); lineTo(-s * 0.28f, s * 0.02f); close()
          }
          canvas.drawPath(seatPath, fillPaint); canvas.drawPath(seatPath, strokePaint)
        }
      }
      PropCategory.TABLE_MEJ -> {
        val wood = PropAndVehicleRenderer.applyTint(Color.rgb(146, 64, 14), tint, alpha)
        val topCol = PropAndVehicleRenderer.applyTint(Color.rgb(217, 119, 6), tint, alpha)
        if (front) {
          fillPaint.color = wood
          canvas.drawRoundRect(RectF(-s * 0.56f, -s * 0.18f, -s * 0.44f, s * 0.36f), 4f, 4f, fillPaint)
          canvas.drawRoundRect(RectF(-s * 0.56f, -s * 0.18f, -s * 0.44f, s * 0.36f), 4f, 4f, strokePaint)
          canvas.drawRoundRect(RectF(s * 0.44f, -s * 0.18f, s * 0.56f, s * 0.36f), 4f, 4f, fillPaint)
          canvas.drawRoundRect(RectF(s * 0.44f, -s * 0.18f, s * 0.56f, s * 0.36f), 4f, 4f, strokePaint)
          canvas.drawRoundRect(RectF(-s * 0.46f, -s * 0.18f, s * 0.46f, -s * 0.02f), 4f, 4f, fillPaint)
          canvas.drawRoundRect(RectF(-s * 0.46f, -s * 0.18f, s * 0.46f, -s * 0.02f), 4f, 4f, strokePaint)
          fillPaint.color = Color.argb(alpha, 250, 204, 21)
          canvas.drawCircle(0f, -s * 0.10f, s * 0.04f, fillPaint)
          fillPaint.color = topCol
          canvas.drawRoundRect(RectF(-s * 0.64f, -s * 0.28f, s * 0.64f, -s * 0.16f), 6f, 6f, fillPaint)
          canvas.drawRoundRect(RectF(-s * 0.64f, -s * 0.28f, s * 0.64f, -s * 0.16f), 6f, 6f, strokePaint)
        } else {
          fillPaint.color = wood
          for (lx in listOf(-s * 0.56f, -s * 0.34f, s * 0.34f, s * 0.52f)) {
            val legBottom = if (lx < -s * 0.4f || lx > s * 0.45f) s * 0.34f else s * 0.24f
            canvas.drawRoundRect(RectF(lx, -s * 0.16f, lx + s * 0.09f, legBottom), 4f, 4f, fillPaint)
            canvas.drawRoundRect(RectF(lx, -s * 0.16f, lx + s * 0.09f, legBottom), 4f, 4f, strokePaint)
          }
          fillPaint.color = topCol
          val topPath = Path().apply {
            moveTo(-s * 0.48f, -s * 0.34f); lineTo(s * 0.48f, -s * 0.34f)
            lineTo(s * 0.68f, -s * 0.14f); lineTo(-s * 0.68f, -s * 0.14f); close()
          }
          canvas.drawPath(topPath, fillPaint); canvas.drawPath(topPath, strokePaint)
          canvas.drawLine(-s * 0.68f, -s * 0.10f, s * 0.68f, -s * 0.10f, strokePaint)
        }
      }
      PropCategory.CHARPAI_COT -> {
        val frameCol = PropAndVehicleRenderer.applyTint(Color.rgb(146, 64, 14), tint, alpha)
        val ropeCol = PropAndVehicleRenderer.applyTint(Color.rgb(245, 158, 11), tint, alpha)
        if (front) {
          fillPaint.color = frameCol
          canvas.drawRoundRect(RectF(-s * 0.52f, -s * 0.22f, -s * 0.42f, s * 0.30f), 5f, 5f, fillPaint)
          canvas.drawRoundRect(RectF(-s * 0.52f, -s * 0.22f, -s * 0.42f, s * 0.30f), 5f, 5f, strokePaint)
          canvas.drawRoundRect(RectF(s * 0.42f, -s * 0.22f, s * 0.52f, s * 0.30f), 5f, 5f, fillPaint)
          canvas.drawRoundRect(RectF(s * 0.42f, -s * 0.22f, s * 0.52f, s * 0.30f), 5f, 5f, strokePaint)
          fillPaint.color = ropeCol
          canvas.drawRoundRect(RectF(-s * 0.46f, -s * 0.10f, s * 0.46f, s * 0.04f), 6f, 6f, fillPaint)
          canvas.drawRoundRect(RectF(-s * 0.46f, -s * 0.10f, s * 0.46f, s * 0.04f), 6f, 6f, strokePaint)
        } else {
          fillPaint.color = frameCol
          for (lx in listOf(-s * 0.82f, -s * 0.54f, s * 0.54f, s * 0.78f)) {
            canvas.drawRoundRect(RectF(lx, -s * 0.08f, lx + s * 0.08f, s * 0.32f), 4f, 4f, fillPaint)
            canvas.drawRoundRect(RectF(lx, -s * 0.08f, lx + s * 0.08f, s * 0.32f), 4f, 4f, strokePaint)
          }
          val mesh = Path().apply {
            moveTo(-s * 0.64f, -s * 0.26f); lineTo(s * 0.64f, -s * 0.26f)
            lineTo(s * 0.88f, 0f); lineTo(-s * 0.88f, 0f); close()
          }
          fillPaint.color = ropeCol
          canvas.drawPath(mesh, fillPaint); canvas.drawPath(mesh, strokePaint)
          for (i in -3..3) {
            canvas.drawLine(i * s * 0.20f, -s * 0.26f, i * s * 0.26f, 0f, strokePaint)
          }
        }
      }
      PropCategory.HOUSE_MAKAAN -> {
        val v = s * 1.9f
        val wallCol = PropAndVehicleRenderer.applyTint(Color.rgb(254, 243, 199), tint, alpha)
        val roofCol = PropAndVehicleRenderer.applyTint(Color.rgb(220, 38, 38), tint, alpha)
        val doorCol = PropAndVehicleRenderer.applyTint(Color.rgb(120, 53, 15), tint, alpha)
        if (front) {
          fillPaint.color = wallCol
          canvas.drawRect(-v * 0.66f, -v * 0.76f, v * 0.66f, -v * 0.04f, fillPaint)
          canvas.drawRect(-v * 0.66f, -v * 0.76f, v * 0.66f, -v * 0.04f, strokePaint)
          fillPaint.color = roofCol
          val roof = Path().apply {
            moveTo(-v * 0.76f, -v * 0.74f); lineTo(0f, -v * 1.18f); lineTo(v * 0.76f, -v * 0.74f); close()
          }
          canvas.drawPath(roof, fillPaint); canvas.drawPath(roof, strokePaint)
          fillPaint.color = doorCol
          canvas.drawRoundRect(RectF(-v * 0.16f, -v * 0.54f, v * 0.16f, -v * 0.04f), 8f, 8f, fillPaint)
          canvas.drawRoundRect(RectF(-v * 0.16f, -v * 0.54f, v * 0.16f, -v * 0.04f), 8f, 8f, strokePaint)
          fillPaint.color = Color.argb(alpha, 147, 197, 253)
          canvas.drawRect(-v * 0.52f, -v * 0.56f, -v * 0.28f, -v * 0.30f, fillPaint)
          canvas.drawRect(-v * 0.52f, -v * 0.56f, -v * 0.28f, -v * 0.30f, strokePaint)
          canvas.drawRect(v * 0.28f, -v * 0.56f, v * 0.52f, -v * 0.30f, fillPaint)
          canvas.drawRect(v * 0.28f, -v * 0.56f, v * 0.52f, -v * 0.30f, strokePaint)
        } else {
          // 3/4 house corner
          fillPaint.color = wallCol
          canvas.drawRect(-v * 0.72f, -v * 0.76f, v * 0.20f, -v * 0.04f, fillPaint)
          canvas.drawRect(-v * 0.72f, -v * 0.76f, v * 0.20f, -v * 0.04f, strokePaint)
          fillPaint.color = PropAndVehicleRenderer.applyTint(Color.rgb(253, 230, 138), tint, alpha)
          canvas.drawRect(v * 0.20f, -v * 0.76f, v * 0.72f, -v * 0.04f, fillPaint)
          canvas.drawRect(v * 0.20f, -v * 0.76f, v * 0.72f, -v * 0.04f, strokePaint)
          fillPaint.color = roofCol
          val roof = Path().apply {
            moveTo(-v * 0.80f, -v * 0.74f); lineTo(-v * 0.26f, -v * 1.18f)
            lineTo(v * 0.48f, -v * 1.14f); lineTo(v * 0.80f, -v * 0.74f); close()
          }
          canvas.drawPath(roof, fillPaint); canvas.drawPath(roof, strokePaint)
          fillPaint.color = doorCol
          canvas.drawRect(-v * 0.40f, -v * 0.52f, -v * 0.14f, -v * 0.04f, fillPaint)
          canvas.drawRect(-v * 0.40f, -v * 0.52f, -v * 0.14f, -v * 0.04f, strokePaint)
          fillPaint.color = Color.argb(alpha, 147, 197, 253)
          canvas.drawRect(v * 0.34f, -v * 0.54f, v * 0.58f, -v * 0.28f, fillPaint)
          canvas.drawRect(v * 0.34f, -v * 0.54f, v * 0.58f, -v * 0.28f, strokePaint)
        }
      }
      PropCategory.JHOPDI_HUT -> {
        val v = s * 1.85f
        val mud = PropAndVehicleRenderer.applyTint(Color.rgb(253, 230, 138), tint, alpha)
        val thatch = PropAndVehicleRenderer.applyTint(Color.rgb(196, 114, 34), tint, alpha)
        val wallRect = if (front) RectF(-v * 0.56f, -v * 0.66f, v * 0.56f, -v * 0.04f) else RectF(-v * 0.64f, -v * 0.66f, v * 0.44f, -v * 0.04f)
        fillPaint.color = mud
        canvas.drawRect(wallRect, fillPaint); canvas.drawRect(wallRect, strokePaint)
        fillPaint.color = PropAndVehicleRenderer.applyTint(Color.rgb(120, 53, 15), tint, alpha)
        val dx = if (front) 0f else -v * 0.12f
        canvas.drawRoundRect(RectF(dx - v * 0.15f, -v * 0.48f, dx + v * 0.15f, -v * 0.04f), 8f, 8f, fillPaint)
        canvas.drawRoundRect(RectF(dx - v * 0.15f, -v * 0.48f, dx + v * 0.15f, -v * 0.04f), 8f, 8f, strokePaint)
        fillPaint.color = thatch
        val apexX = if (front) 0f else -v * 0.08f
        val roof = Path().apply {
          moveTo(wallRect.left - v * 0.16f, -v * 0.62f); lineTo(apexX, -v * 1.18f)
          lineTo(wallRect.right + v * 0.16f, -v * 0.62f); close()
        }
        canvas.drawPath(roof, fillPaint); canvas.drawPath(roof, strokePaint)
        for (i in -2..2) canvas.drawLine(apexX, -v * 1.14f, apexX + i * v * 0.22f, -v * 0.63f, strokePaint)
      }
      PropCategory.PED_TREE -> {
        val v = s * 2.0f
        val trunkCol = Color.argb(alpha, 120, 62, 24)
        val leafCol = PropAndVehicleRenderer.applyTint(Color.rgb(22, 163, 74), tint, alpha)
        val hiLeafCol = PropAndVehicleRenderer.applyTint(Color.rgb(132, 204, 22), tint, alpha)
        fillPaint.color = trunkCol
        val trunk = Path().apply {
          moveTo(-v * 0.18f, -v * 0.02f); lineTo(-v * 0.09f, -v * 0.72f)
          lineTo(v * 0.09f, -v * 0.72f); lineTo(v * 0.18f, -v * 0.02f); close()
        }
        canvas.drawPath(trunk, fillPaint); canvas.drawPath(trunk, strokePaint)
        fillPaint.color = leafCol
        val rx = if (front) 0f else v * 0.06f
        canvas.drawCircle(-v * 0.28f + rx, -v * 0.82f, v * 0.28f, fillPaint)
        canvas.drawCircle(v * 0.28f + rx, -v * 0.82f, v * 0.28f, fillPaint)
        canvas.drawCircle(rx, -v * 1.06f, v * 0.36f, fillPaint)
        canvas.drawCircle(rx, -v * 1.06f, v * 0.36f, strokePaint)
        fillPaint.color = hiLeafCol
        canvas.drawCircle(rx - v * 0.10f, -v * 1.16f, v * 0.20f, fillPaint)
      }
      PropCategory.GHAS_GRASS -> {
        val baseG = PropAndVehicleRenderer.applyTint(Color.rgb(22, 163, 74), tint, alpha)
        val hiG = PropAndVehicleRenderer.applyTint(Color.rgb(132, 204, 22), tint, alpha)
        val count = if (front) 5 else 4
        for (i in 0 until count) {
          val offset = (i - (count - 1) / 2f) * s * 0.15f
          val lean = if (front) offset * 0.55f else offset * 0.4f + s * 0.08f
          val blade = Path().apply {
            moveTo(offset - s * 0.08f, s * 0.16f)
            quadTo(offset + lean * 0.5f, -s * 0.18f, offset + lean, -s * 0.36f - (i % 2) * s * 0.10f)
            quadTo(offset + lean * 0.4f + s * 0.05f, -s * 0.12f, offset + s * 0.08f, s * 0.16f)
            close()
          }
          fillPaint.color = if (i % 2 == 0) baseG else hiG
          canvas.drawPath(blade, fillPaint); canvas.drawPath(blade, strokePaint)
        }
      }
      PropCategory.LIGHT_BULB -> {
        val glassCol = PropAndVehicleRenderer.applyTint(Color.rgb(254, 240, 138), tint, alpha)
        // Soft warm glow halo
        fillPaint.color = Color.argb((alpha * 0.30f).toInt(), 253, 224, 71)
        canvas.drawCircle(0f, -s * 0.12f, s * 0.42f, fillPaint)
        fillPaint.color = Color.argb(alpha, 148, 163, 184)
        canvas.drawRoundRect(RectF(-s * 0.10f, s * 0.10f, s * 0.10f, s * 0.28f), 4f, 4f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.10f, s * 0.10f, s * 0.10f, s * 0.28f), 4f, 4f, strokePaint)
        fillPaint.color = glassCol
        canvas.drawCircle(0f, -s * 0.12f, s * 0.24f, fillPaint)
        canvas.drawCircle(0f, -s * 0.12f, s * 0.24f, strokePaint)
        strokePaint.color = Color.argb(alpha, 234, 88, 12)
        canvas.drawLine(-s * 0.06f, s * 0.10f, -s * 0.04f, -s * 0.14f, strokePaint)
        canvas.drawLine(-s * 0.04f, -s * 0.14f, s * 0.04f, -s * 0.14f, strokePaint)
        canvas.drawLine(s * 0.04f, -s * 0.14f, s * 0.06f, s * 0.10f, strokePaint)
        strokePaint.color = Color.argb(alpha, 18, 20, 28)
      }
      PropCategory.CHULHA_STOVE -> {
        val mud = PropAndVehicleRenderer.applyTint(Color.rgb(180, 110, 62), tint, alpha)
        fillPaint.color = mud
        if (front) {
          val arch = Path().apply {
            moveTo(-s * 0.36f, s * 0.18f); lineTo(-s * 0.36f, -s * 0.18f)
            lineTo(s * 0.36f, -s * 0.18f); lineTo(s * 0.36f, s * 0.18f)
            lineTo(s * 0.18f, s * 0.18f); lineTo(s * 0.18f, -s * 0.04f)
            quadTo(0f, -s * 0.12f, -s * 0.18f, -s * 0.04f)
            lineTo(-s * 0.18f, s * 0.18f); close()
          }
          canvas.drawPath(arch, fillPaint); canvas.drawPath(arch, strokePaint)
        } else {
          val body = Path().apply {
            moveTo(-s * 0.38f, s * 0.18f); lineTo(-s * 0.32f, -s * 0.22f)
            lineTo(s * 0.28f, -s * 0.22f); lineTo(s * 0.38f, s * 0.18f); close()
          }
          canvas.drawPath(body, fillPaint); canvas.drawPath(body, strokePaint)
        }
        // Glowing hearth embers & flame inside chulha
        fillPaint.color = Color.argb(alpha, 239, 68, 68)
        canvas.drawOval(RectF(-s * 0.14f, 0f, s * 0.14f, s * 0.16f), fillPaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawOval(RectF(-s * 0.08f, s * 0.04f, s * 0.08f, s * 0.15f), fillPaint)
      }
      PropCategory.ROTI_BREAD -> {
        val base = PropAndVehicleRenderer.applyTint(Color.rgb(253, 224, 152), tint, alpha)
        val spot = Color.argb(alpha, 146, 64, 14)
        fillPaint.color = base
        if (front) {
          canvas.drawCircle(0f, 0f, s * 0.24f, fillPaint)
          canvas.drawCircle(0f, 0f, s * 0.24f, strokePaint)
          fillPaint.color = spot
          canvas.drawCircle(-s * 0.08f, -s * 0.06f, s * 0.035f, fillPaint)
          canvas.drawCircle(s * 0.06f, s * 0.04f, s * 0.04f, fillPaint)
          canvas.drawCircle(s * 0.08f, -s * 0.10f, s * 0.028f, fillPaint)
        } else {
          for (i in 0..2) {
            val ry = s * 0.08f - i * s * 0.065f
            val r = RectF(-s * 0.28f, ry - s * 0.10f, s * 0.28f, ry + s * 0.10f)
            fillPaint.color = base
            canvas.drawOval(r, fillPaint); canvas.drawOval(r, strokePaint)
          }
          fillPaint.color = spot
          canvas.drawCircle(-s * 0.09f, -s * 0.05f, s * 0.03f, fillPaint)
          canvas.drawCircle(s * 0.08f, -s * 0.03f, s * 0.032f, fillPaint)
        }
      }
      PropCategory.FIRE_AAG -> {
        // Crossed firewood base
        fillPaint.color = Color.argb(alpha, 120, 53, 15)
        canvas.drawRoundRect(RectF(-s * 0.26f, s * 0.06f, s * 0.26f, s * 0.18f), 5f, 5f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.26f, s * 0.06f, s * 0.26f, s * 0.18f), 5f, 5f, strokePaint)
        // Outer red-orange flame
        fillPaint.color = PropAndVehicleRenderer.applyTint(Color.rgb(239, 68, 68), tint, alpha)
        val outer = Path().apply {
          moveTo(-s * 0.22f, s * 0.08f)
          quadTo(-s * 0.30f, -s * 0.18f, -s * 0.06f, -s * 0.42f)
          quadTo(s * 0.02f, -s * 0.56f, s * 0.10f, -s * 0.34f)
          quadTo(s * 0.30f, -s * 0.18f, s * 0.22f, s * 0.08f); close()
        }
        canvas.drawPath(outer, fillPaint); canvas.drawPath(outer, strokePaint)
        // Inner bright yellow core
        fillPaint.color = Color.argb(alpha, 253, 224, 71)
        val inner = Path().apply {
          moveTo(-s * 0.12f, s * 0.08f)
          quadTo(-s * 0.14f, -s * 0.10f, 0f, -s * 0.28f)
          quadTo(s * 0.14f, -s * 0.10f, s * 0.12f, s * 0.08f); close()
        }
        canvas.drawPath(inner, fillPaint)
      }
      PropCategory.WOOD_LAKADI -> {
        val bark = PropAndVehicleRenderer.applyTint(Color.rgb(120, 53, 15), tint, alpha)
        val grain = Color.argb(alpha, 253, 230, 138)
        if (front) {
          val pts = listOf(-s * 0.12f to s * 0.06f, s * 0.12f to s * 0.06f, 0f to -s * 0.14f)
          pts.forEach { (lx, ly) ->
            fillPaint.color = bark
            canvas.drawCircle(lx, ly, s * 0.12f, fillPaint)
            canvas.drawCircle(lx, ly, s * 0.12f, strokePaint)
            fillPaint.color = grain
            canvas.drawCircle(lx, ly, s * 0.08f, fillPaint)
          }
        } else {
          val offsets = listOf(0f to s * 0.06f, -s * 0.06f to -s * 0.08f)
          offsets.forEach { (ox, oy) ->
            fillPaint.color = bark
            val r = RectF(-s * 0.34f + ox, oy - s * 0.07f, s * 0.34f + ox, oy + s * 0.07f)
            canvas.drawRoundRect(r, 8f, 8f, fillPaint); canvas.drawRoundRect(r, 8f, 8f, strokePaint)
            fillPaint.color = grain
            canvas.drawOval(RectF(s * 0.25f + ox, oy - s * 0.065f, s * 0.34f + ox, oy + s * 0.065f), fillPaint)
          }
        }
      }

      // ======== +31 EXTRA VEHICLES & AIRCRAFT (DUAL 3/4 + FRONT VIEW) ========
      PropCategory.JEEP_OPEN -> {
        val col = PropAndVehicleRenderer.applyTint(Color.rgb(234, 88, 12), tint, alpha)
        if (front) {
          PropAndVehicleRenderer.drawFrontCar(canvas, s * 2.0f, alpha, col, sporty = false, tall = true, spinDeg = state.wheelSpinDeg)
        } else {
          val v = s * 2.0f
          fillPaint.color = col
          val body = RectF(-v * 0.90f, -v * 0.64f, v * 0.90f, -v * 0.22f)
          canvas.drawRoundRect(body, 14f, 14f, fillPaint); canvas.drawRoundRect(body, 14f, 14f, strokePaint)
          canvas.drawLine(v * 0.25f, -v * 0.64f, v * 0.42f, -v * 1.02f, strokePaint)
          PropAndVehicleRenderer.drawWheel(canvas, -v * 0.54f, -v * 0.22f, v * 0.24f, state.wheelSpinDeg, alpha)
          PropAndVehicleRenderer.drawWheel(canvas, v * 0.54f, -v * 0.22f, v * 0.24f, state.wheelSpinDeg, alpha)
        }
      }
      PropCategory.AMBULANCE_VAN, PropCategory.FIRE_LADDER -> {
        val isAmb = cat == PropCategory.AMBULANCE_VAN
        val col = PropAndVehicleRenderer.applyTint(if (isAmb) Color.rgb(248, 250, 252) else Color.rgb(220, 38, 38), tint, alpha)
        if (front) {
          PropAndVehicleRenderer.drawFrontVanOrBus(canvas, s * 2.25f, alpha, col, isAmbulance = isAmb, spinDeg = state.wheelSpinDeg)
        } else {
          PropAndVehicleRenderer.drawVan(canvas, s * 2.25f, state.wheelSpinDeg, alpha, col, isAmbulance = isAmb)
          if (!isAmb) {
            val v = s * 2.25f
            canvas.drawLine(-v * 0.72f, -v * 1.10f, v * 0.85f, -v * 1.38f, strokePaint)
          }
        }
      }
      PropCategory.METRO_TRAIN, PropCategory.PASSENGER_COACH -> {
        val col = PropAndVehicleRenderer.applyTint(if (cat == PropCategory.METRO_TRAIN) Color.rgb(226, 232, 240) else Color.rgb(30, 64, 175), tint, alpha)
        if (front) {
          PropAndVehicleRenderer.drawFrontVanOrBus(canvas, s * 2.5f, alpha, col, spinDeg = state.wheelSpinDeg)
        } else {
          val v = s * 2.6f
          fillPaint.color = col
          val body = RectF(-v * 1.05f, -v * 0.98f, v * 1.05f, -v * 0.20f)
          canvas.drawRoundRect(body, 22f, 22f, fillPaint); canvas.drawRoundRect(body, 22f, 22f, strokePaint)
          fillPaint.color = Color.argb(alpha, 37, 99, 235)
          canvas.drawRect(-v * 1.04f, -v * 0.48f, v * 1.04f, -v * 0.36f, fillPaint)
          fillPaint.color = Color.argb(alpha, 56, 189, 248)
          for (i in -2..2) canvas.drawRoundRect(RectF(i * v * 0.36f - v * 0.12f, -v * 0.84f, i * v * 0.36f + v * 0.12f, -v * 0.54f), 6f, 6f, fillPaint)
          PropAndVehicleRenderer.drawWheel(canvas, -v * 0.65f, -v * 0.18f, v * 0.16f, state.wheelSpinDeg, alpha)
          PropAndVehicleRenderer.drawWheel(canvas, v * 0.65f, -v * 0.18f, v * 0.16f, state.wheelSpinDeg, alpha)
        }
      }
      PropCategory.ROAD_ROLLER -> {
        val bodyCol = PropAndVehicleRenderer.applyTint(Color.rgb(234, 179, 8), tint, alpha)
        val v = s * 2.25f
        if (front) {
          // Wide rolling steel front drum with scrolling tread ribs
          val drumRect = RectF(-v * 0.48f, -v * 0.44f, v * 0.48f, -v * 0.02f)
          drawRollingDrumBand(canvas, drumRect, 12f, state.wheelSpinDeg, alpha, Color.rgb(148, 163, 184), Color.rgb(226, 232, 240))
          fillPaint.color = bodyCol
          canvas.drawRoundRect(RectF(-v * 0.38f, -v * 1.06f, v * 0.38f, -v * 0.42f), 14f, 14f, fillPaint)
          canvas.drawRoundRect(RectF(-v * 0.38f, -v * 1.06f, v * 0.38f, -v * 0.42f), 14f, 14f, strokePaint)
          fillPaint.color = Color.argb(alpha, 186, 230, 253)
          canvas.drawRoundRect(RectF(-v * 0.28f, -v * 0.96f, v * 0.28f, -v * 0.62f), 8f, 8f, fillPaint)
          fillPaint.color = Color.argb(alpha, 51, 65, 85)
          canvas.drawRect(v * 0.22f, -v * 1.24f, v * 0.30f, -v * 1.06f, fillPaint)
        } else {
          // Body & cab
          fillPaint.color = bodyCol
          val body = RectF(-v * 0.82f, -v * 0.88f, v * 0.30f, -v * 0.30f)
          canvas.drawRoundRect(body, 14f, 14f, fillPaint); canvas.drawRoundRect(body, 14f, 14f, strokePaint)
          fillPaint.color = Color.argb(alpha, 186, 230, 253)
          canvas.drawRoundRect(RectF(-v * 0.56f, -v * 1.18f, -v * 0.04f, -v * 0.82f), 8f, 8f, fillPaint)
          // Front fork arm + heavy spinning steel drum wheel
          val prevW = strokePaint.strokeWidth
          strokePaint.strokeWidth = (s * 0.11f).coerceAtLeast(3.5f)
          canvas.drawLine(v * 0.24f, -v * 0.62f, v * 0.62f, -v * 0.28f, strokePaint)
          strokePaint.strokeWidth = prevW
          drawWheelSteelDrum(canvas, v * 0.62f, -v * 0.28f, v * 0.28f, state.wheelSpinDeg, alpha)
          // Big rear drive wheel
          PropAndVehicleRenderer.drawWheel(canvas, -v * 0.52f, -v * 0.28f, v * 0.28f, state.wheelSpinDeg, alpha)
        }
      }
      PropCategory.BULLDOZER, PropCategory.CRANE_TRUCK, PropCategory.HARVESTER, PropCategory.CEMENT_MIXER -> {
        val baseC = when (cat) {
          PropCategory.HARVESTER -> Color.rgb(22, 163, 74)
          PropCategory.CEMENT_MIXER -> Color.rgb(249, 115, 22)
          else -> Color.rgb(234, 179, 8)
        }
        val bodyCol = PropAndVehicleRenderer.applyTint(baseC, tint, alpha)
        val v = s * 2.25f
        if (front) {
          when (cat) {
            PropCategory.BULLDOZER -> {
              PropAndVehicleRenderer.drawFrontRollingTire(canvas, RectF(-v * 0.56f, -v * 0.36f, -v * 0.30f, -v * 0.02f), 8f, state.wheelSpinDeg, alpha)
              PropAndVehicleRenderer.drawFrontRollingTire(canvas, RectF(v * 0.30f, -v * 0.36f, v * 0.56f, -v * 0.02f), 8f, state.wheelSpinDeg, alpha)
              fillPaint.color = bodyCol
              canvas.drawRoundRect(RectF(-v * 0.44f, -v * 1.06f, v * 0.44f, -v * 0.32f), 14f, 14f, fillPaint)
              canvas.drawRoundRect(RectF(-v * 0.44f, -v * 1.06f, v * 0.44f, -v * 0.32f), 14f, 14f, strokePaint)
              fillPaint.color = Color.argb(alpha, 186, 230, 253)
              canvas.drawRoundRect(RectF(-v * 0.34f, -v * 0.96f, v * 0.34f, -v * 0.62f), 8f, 8f, fillPaint)
              // Front scoop blade above treads
              fillPaint.color = Color.argb(alpha, 100, 116, 139)
              canvas.drawRoundRect(RectF(-v * 0.60f, -v * 0.44f, v * 0.60f, -v * 0.16f), 8f, 8f, fillPaint)
              canvas.drawRoundRect(RectF(-v * 0.60f, -v * 0.44f, v * 0.60f, -v * 0.16f), 8f, 8f, strokePaint)
            }
            PropCategory.HARVESTER -> {
              PropAndVehicleRenderer.drawFrontVanOrBus(canvas, v, alpha, bodyCol, spinDeg = state.wheelSpinDeg)
              // Wide front cutter bar with spinning tines
              val bar = RectF(-v * 0.68f, -v * 0.24f, v * 0.68f, -v * 0.04f)
              drawRollingDrumBand(canvas, bar, 6f, state.wheelSpinDeg, alpha, Color.rgb(220, 38, 38), Color.rgb(254, 240, 138))
            }
            else -> PropAndVehicleRenderer.drawFrontVanOrBus(canvas, v, alpha, bodyCol, spinDeg = state.wheelSpinDeg)
          }
        } else {
          fillPaint.color = bodyCol
          val body = RectF(-v * 0.78f, -v * 0.88f, v * 0.42f, -v * 0.28f)
          canvas.drawRoundRect(body, 14f, 14f, fillPaint); canvas.drawRoundRect(body, 14f, 14f, strokePaint)
          fillPaint.color = Color.argb(alpha, 186, 230, 253)
          canvas.drawRoundRect(RectF(-v * 0.45f, -v * 1.18f, v * 0.22f, -v * 0.82f), 8f, 8f, fillPaint)
          when (cat) {
            PropCategory.CEMENT_MIXER -> {
              val drumRect = RectF(-v * 0.85f, -v * 1.25f, v * 0.15f, -v * 0.52f)
              fillPaint.color = Color.argb(alpha, 248, 250, 252)
              canvas.drawOval(drumRect, fillPaint)
              val clipOval = Path().apply { addOval(drumRect, Path.Direction.CW) }
              canvas.save()
              canvas.clipPath(clipOval)
              val phase = ((state.wheelSpinDeg % 360f) + 360f) % 360f / 360f
              val dh = drumRect.height()
              val step = dh / 3f
              for (i in -2..4) {
                val yTop = drumRect.top + (i + phase) * step
                val band = Path().apply {
                  moveTo(drumRect.left - 10f, yTop)
                  lineTo(drumRect.right + 10f, yTop + step * 0.35f)
                  lineTo(drumRect.right + 10f, yTop + step * 0.72f)
                  lineTo(drumRect.left - 10f, yTop + step * 0.37f)
                  close()
                }
                fillPaint.color = if ((i and 1) == 0) bodyCol else Color.argb(alpha, 226, 232, 240)
                canvas.drawPath(band, fillPaint)
              }
              canvas.restore()
              canvas.drawOval(drumRect, strokePaint)
              PropAndVehicleRenderer.drawWheel(canvas, -v * 0.45f, -v * 0.24f, v * 0.24f, state.wheelSpinDeg, alpha)
              PropAndVehicleRenderer.drawWheel(canvas, v * 0.25f, -v * 0.24f, v * 0.24f, state.wheelSpinDeg, alpha)
            }
            PropCategory.BULLDOZER -> {
              val prevW = strokePaint.strokeWidth
              strokePaint.strokeWidth = (s * 0.12f).coerceAtLeast(4f)
              canvas.drawLine(v * 0.36f, -v * 0.65f, v * 0.92f, -v * 0.42f, strokePaint)
              canvas.drawLine(v * 0.92f, -v * 0.85f, v * 1.04f, -v * 0.18f, strokePaint)
              strokePaint.strokeWidth = prevW
              // Animated caterpillar belt + bogies
              drawTrackBelt(canvas, RectF(-v * 0.74f, -v * 0.42f, v * 0.54f, -v * 0.02f), v * 0.20f, state.wheelSpinDeg, alpha)
              PropAndVehicleRenderer.drawWheel(canvas, -v * 0.48f, -v * 0.22f, v * 0.18f, state.wheelSpinDeg, alpha)
              PropAndVehicleRenderer.drawWheel(canvas, -v * 0.10f, -v * 0.22f, v * 0.18f, state.wheelSpinDeg, alpha)
              PropAndVehicleRenderer.drawWheel(canvas, v * 0.28f, -v * 0.22f, v * 0.18f, state.wheelSpinDeg, alpha)
            }
            PropCategory.HARVESTER -> {
              val prevW = strokePaint.strokeWidth
              strokePaint.strokeWidth = (s * 0.10f).coerceAtLeast(3.5f)
              canvas.drawLine(v * 0.36f, -v * 0.65f, v * 0.88f, -v * 0.36f, strokePaint)
              strokePaint.strokeWidth = prevW
              // Spinning front crop-cutter reel
              drawCutterReel(canvas, v * 0.88f, -v * 0.32f, v * 0.26f, state.wheelSpinDeg, alpha)
              PropAndVehicleRenderer.drawWheel(canvas, -v * 0.45f, -v * 0.20f, v * 0.20f, state.wheelSpinDeg, alpha)
              PropAndVehicleRenderer.drawWheel(canvas, v * 0.28f, -v * 0.26f, v * 0.26f, state.wheelSpinDeg, alpha)
            }
            else -> {
              // CRANE_TRUCK
              val prevW = strokePaint.strokeWidth
              strokePaint.strokeWidth = (s * 0.12f).coerceAtLeast(4f)
              canvas.drawLine(v * 0.36f, -v * 0.65f, v * 0.92f, -v * 1.05f, strokePaint)
              canvas.drawLine(v * 0.92f, -v * 1.05f, v * 1.04f, -v * 0.45f, strokePaint)
              strokePaint.strokeWidth = prevW
              PropAndVehicleRenderer.drawWheel(canvas, -v * 0.45f, -v * 0.24f, v * 0.24f, state.wheelSpinDeg, alpha)
              PropAndVehicleRenderer.drawWheel(canvas, v * 0.25f, -v * 0.24f, v * 0.24f, state.wheelSpinDeg, alpha)
            }
          }
        }
      }
      PropCategory.OIL_TANKER, PropCategory.WATER_TANKER -> {
        val col = PropAndVehicleRenderer.applyTint(if (cat == PropCategory.OIL_TANKER) Color.rgb(234, 88, 12) else Color.rgb(14, 165, 233), tint, alpha)
        if (front) {
          PropAndVehicleRenderer.drawFrontVanOrBus(canvas, s * 2.35f, alpha, col, spinDeg = state.wheelSpinDeg)
        } else {
          val v = s * 2.35f
          fillPaint.color = col
          val tank = RectF(-v * 0.98f, -v * 1.04f, v * 0.26f, -v * 0.30f)
          canvas.drawRoundRect(tank, 36f, 36f, fillPaint); canvas.drawRoundRect(tank, 36f, 36f, strokePaint)
          fillPaint.color = Color.argb(alpha, 220, 38, 38)
          canvas.drawRoundRect(RectF(v * 0.30f, -v * 0.94f, v * 0.96f, -v * 0.26f), 14f, 14f, fillPaint)
          PropAndVehicleRenderer.drawWheel(canvas, -v * 0.58f, -v * 0.24f, v * 0.23f, state.wheelSpinDeg, alpha)
          PropAndVehicleRenderer.drawWheel(canvas, v * 0.60f, -v * 0.24f, v * 0.23f, state.wheelSpinDeg, alpha)
        }
      }
      PropCategory.ARMY_TANK -> {
        val v = s * 2.30f
        val tankCol = PropAndVehicleRenderer.applyTint(Color.rgb(63, 98, 18), tint, alpha)
        if (front) {
          PropAndVehicleRenderer.drawFrontRollingTire(canvas, RectF(-v * 0.56f, -v * 0.34f, -v * 0.28f, -v * 0.02f), 8f, state.wheelSpinDeg, alpha)
          PropAndVehicleRenderer.drawFrontRollingTire(canvas, RectF(v * 0.28f, -v * 0.34f, v * 0.56f, -v * 0.02f), 8f, state.wheelSpinDeg, alpha)
          fillPaint.color = tankCol
          canvas.drawRoundRect(RectF(-v * 0.54f, -v * 0.64f, v * 0.54f, -v * 0.14f), 16f, 16f, fillPaint)
          canvas.drawRoundRect(RectF(-v * 0.54f, -v * 0.64f, v * 0.54f, -v * 0.14f), 16f, 16f, strokePaint)
          canvas.drawRoundRect(RectF(-v * 0.34f, -v * 0.98f, v * 0.34f, -v * 0.62f), 12f, 12f, fillPaint)
          canvas.drawCircle(0f, -v * 0.80f, v * 0.08f, strokePaint)
        } else {
          fillPaint.color = tankCol
          val hull = RectF(-v * 0.88f, -v * 0.70f, v * 0.88f, -v * 0.28f)
          canvas.drawRoundRect(hull, 18f, 18f, fillPaint); canvas.drawRoundRect(hull, 18f, 18f, strokePaint)
          canvas.drawRoundRect(RectF(-v * 0.44f, -v * 1.04f, v * 0.36f, -v * 0.68f), 14f, 14f, fillPaint)
          canvas.drawRect(v * 0.32f, -v * 0.92f, v * 1.15f, -v * 0.82f, fillPaint)
          drawTrackBelt(canvas, RectF(-v * 0.84f, -v * 0.38f, v * 0.84f, -v * 0.02f), v * 0.18f, state.wheelSpinDeg, alpha)
          for (i in -2..2) PropAndVehicleRenderer.drawWheel(canvas, i * v * 0.32f, -v * 0.20f, v * 0.17f, state.wheelSpinDeg, alpha)
        }
      }
      PropCategory.GARBAGE_TRUCK -> {
        val col = PropAndVehicleRenderer.applyTint(Color.rgb(22, 163, 74), tint, alpha)
        if (front) PropAndVehicleRenderer.drawFrontVanOrBus(canvas, s * 2.30f, alpha, col, spinDeg = state.wheelSpinDeg)
        else PropAndVehicleRenderer.drawTruck(canvas, s * 2.30f, state.wheelSpinDeg, alpha, col)
      }
      PropCategory.CARGO_RICKSHAW -> {
        val col = PropAndVehicleRenderer.applyTint(Color.rgb(14, 165, 233), tint, alpha)
        if (front) PropAndVehicleRenderer.drawFrontVanOrBus(canvas, s * 1.85f, alpha, col, spinDeg = state.wheelSpinDeg)
        else PropAndVehicleRenderer.drawTruck(canvas, s * 1.85f, state.wheelSpinDeg, alpha, col)
      }
      PropCategory.SKATEBOARD -> {
        val v = s * 1.55f
        val deckCol = PropAndVehicleRenderer.applyTint(Color.rgb(249, 115, 22), tint, alpha)
        if (front) {
          PropAndVehicleRenderer.drawFrontRollingTire(canvas, RectF(-v * 0.34f, -v * 0.24f, -v * 0.18f, -v * 0.02f), 5f, state.wheelSpinDeg, alpha)
          PropAndVehicleRenderer.drawFrontRollingTire(canvas, RectF(v * 0.18f, -v * 0.24f, v * 0.34f, -v * 0.02f), 5f, state.wheelSpinDeg, alpha)
          fillPaint.color = deckCol
          val deck = RectF(-v * 0.40f, -v * 0.36f, v * 0.40f, -v * 0.20f)
          canvas.drawRoundRect(deck, 8f, 8f, fillPaint); canvas.drawRoundRect(deck, 8f, 8f, strokePaint)
        } else {
          fillPaint.color = deckCol
          val deck = RectF(-v * 0.85f, -v * 0.36f, v * 0.85f, -v * 0.22f)
          canvas.drawRoundRect(deck, 10f, 10f, fillPaint); canvas.drawRoundRect(deck, 10f, 10f, strokePaint)
          PropAndVehicleRenderer.drawWheel(canvas, -v * 0.48f, -v * 0.14f, v * 0.13f, state.wheelSpinDeg, alpha)
          PropAndVehicleRenderer.drawWheel(canvas, v * 0.48f, -v * 0.14f, v * 0.13f, state.wheelSpinDeg, alpha)
        }
      }
      PropCategory.SCOOTY_PINK -> {
        val col = PropAndVehicleRenderer.applyTint(Color.rgb(244, 114, 182), tint, alpha)
        if (front) PropAndVehicleRenderer.drawFrontBike(canvas, s * 1.60f, alpha, col, isMotor = true, spinDeg = state.wheelSpinDeg)
        else PropAndVehicleRenderer.drawBike(canvas, s * 1.60f, state.wheelSpinDeg, alpha, col)
      }
      PropCategory.CRUISER_BIKE -> {
        val col = PropAndVehicleRenderer.applyTint(Color.rgb(30, 41, 59), tint, alpha)
        if (front) PropAndVehicleRenderer.drawFrontBike(canvas, s * 1.75f, alpha, col, isMotor = true, spinDeg = state.wheelSpinDeg)
        else PropAndVehicleRenderer.drawBike(canvas, s * 1.75f, state.wheelSpinDeg, alpha, col)
      }
      PropCategory.BULLET_BIKE -> {
        val col = PropAndVehicleRenderer.applyTint(Color.rgb(185, 28, 28), tint, alpha)
        if (front) PropAndVehicleRenderer.drawFrontBike(canvas, s * 1.80f, alpha, col, isMotor = true, spinDeg = state.wheelSpinDeg)
        else PropAndVehicleRenderer.drawBike(canvas, s * 1.80f, state.wheelSpinDeg, alpha, col)
      }
      PropCategory.DOUBLE_DECKER_BUS -> {
        val col = PropAndVehicleRenderer.applyTint(Color.rgb(220, 38, 38), tint, alpha)
        if (front) {
          PropAndVehicleRenderer.drawFrontVanOrBus(canvas, s * 2.45f, alpha, col, doubleDecker = true, spinDeg = state.wheelSpinDeg)
        } else {
          val v = s * 2.45f
          fillPaint.color = col
          val bus = RectF(-v * 1.0f, -v * 1.48f, v * 1.0f, -v * 0.22f)
          canvas.drawRoundRect(bus, 18f, 18f, fillPaint); canvas.drawRoundRect(bus, 18f, 18f, strokePaint)
          fillPaint.color = Color.argb(alpha, 186, 230, 253)
          for (i in 0..3) {
            val wx = -v * 0.84f + i * v * 0.42f
            canvas.drawRoundRect(RectF(wx, -v * 1.34f, wx + v * 0.30f, -v * 0.98f), 6f, 6f, fillPaint)
            canvas.drawRoundRect(RectF(wx, -v * 0.82f, wx + v * 0.30f, -v * 0.50f), 6f, 6f, fillPaint)
          }
          PropAndVehicleRenderer.drawWheel(canvas, -v * 0.62f, -v * 0.22f, v * 0.22f, state.wheelSpinDeg, alpha)
          PropAndVehicleRenderer.drawWheel(canvas, v * 0.62f, -v * 0.22f, v * 0.22f, state.wheelSpinDeg, alpha)
        }
      }
      PropCategory.SUBMARINE -> {
        val v = s * 2.20f
        fillPaint.color = PropAndVehicleRenderer.applyTint(Color.rgb(250, 204, 21), tint, alpha)
        if (front) {
          canvas.drawCircle(0f, -v * 0.42f, v * 0.30f, fillPaint); canvas.drawCircle(0f, -v * 0.42f, v * 0.30f, strokePaint)
          canvas.drawRect(-v * 0.12f, -v * 0.94f, v * 0.12f, -v * 0.68f, fillPaint)
          fillPaint.color = Color.argb(alpha, 56, 189, 248)
          canvas.drawCircle(0f, -v * 0.42f, v * 0.14f, fillPaint)
        } else {
          val sub = RectF(-v * 0.95f, -v * 0.66f, v * 0.95f, -v * 0.14f)
          canvas.drawOval(sub, fillPaint); canvas.drawOval(sub, strokePaint)
          canvas.drawRect(-v * 0.18f, -v * 0.94f, v * 0.18f, -v * 0.62f, fillPaint)
          fillPaint.color = Color.argb(alpha, 56, 189, 248)
          for (i in -1..1) canvas.drawCircle(i * v * 0.34f, -v * 0.40f, v * 0.08f, fillPaint)
        }
      }
      PropCategory.FERRY_SHIP, PropCategory.CRUISE_SHIP, PropCategory.KAYAK_CANOE -> {
        val v = s * 2.25f
        val hullCol = PropAndVehicleRenderer.applyTint(if (cat == PropCategory.KAYAK_CANOE) Color.rgb(249, 115, 22) else Color.rgb(248, 250, 252), tint, alpha)
        fillPaint.color = hullCol
        if (front) {
          val bow = Path().apply { moveTo(-v * 0.56f, -v * 0.46f); lineTo(v * 0.56f, -v * 0.46f); lineTo(0f, -v * 0.06f); close() }
          canvas.drawPath(bow, fillPaint); canvas.drawPath(bow, strokePaint)
          if (cat != PropCategory.KAYAK_CANOE) {
            fillPaint.color = if (cat == PropCategory.CRUISE_SHIP) Color.argb(alpha, 14, 165, 233) else Color.argb(alpha, 239, 68, 68)
            canvas.drawRoundRect(RectF(-v * 0.42f, -v * 0.88f, v * 0.42f, -v * 0.44f), 10f, 10f, fillPaint)
          }
        } else {
          val hull = Path().apply {
            moveTo(-v * 0.95f, -v * 0.44f); lineTo(v * 0.98f, -v * 0.48f)
            lineTo(v * 0.65f, -v * 0.08f); lineTo(-v * 0.78f, -v * 0.08f); close()
          }
          canvas.drawPath(hull, fillPaint); canvas.drawPath(hull, strokePaint)
          if (cat == PropCategory.KAYAK_CANOE) {
            canvas.drawLine(-v * 0.35f, -v * 0.66f, v * 0.42f, -v * 0.12f, strokePaint)
          } else {
            fillPaint.color = if (cat == PropCategory.CRUISE_SHIP) Color.argb(alpha, 14, 165, 233) else Color.argb(alpha, 239, 68, 68)
            canvas.drawRoundRect(RectF(-v * 0.62f, -v * 0.88f, v * 0.52f, -v * 0.44f), 10f, 10f, fillPaint)
            canvas.drawRoundRect(RectF(-v * 0.62f, -v * 0.88f, v * 0.52f, -v * 0.44f), 10f, 10f, strokePaint)
          }
        }
      }
      PropCategory.JET_FIGHTER, PropCategory.CARGO_PLANE, PropCategory.GLIDER_PLANE -> {
        val v = s * 2.30f
        val baseC = when (cat) {
          PropCategory.JET_FIGHTER -> Color.rgb(100, 116, 139)
          PropCategory.GLIDER_PLANE -> Color.rgb(254, 240, 138)
          else -> Color.rgb(226, 232, 240)
        }
        fillPaint.color = PropAndVehicleRenderer.applyTint(baseC, tint, alpha)
        if (front) {
          canvas.drawRoundRect(RectF(-v * 1.0f, -v * 0.44f, v * 1.0f, -v * 0.30f), 6f, 6f, fillPaint)
          canvas.drawCircle(0f, -v * 0.38f, v * 0.22f, fillPaint)
          canvas.drawCircle(0f, -v * 0.38f, v * 0.22f, strokePaint)
        } else {
          val fuse = Path().apply {
            moveTo(-v * 0.95f, -v * 0.36f); lineTo(v * 1.05f, -v * 0.32f)
            lineTo(-v * 0.70f, -v * 0.66f); close()
          }
          canvas.drawPath(fuse, fillPaint); canvas.drawPath(fuse, strokePaint)
          fillPaint.color = Color.argb(alpha, 56, 189, 248)
          canvas.drawOval(RectF(v * 0.16f, -v * 0.56f, v * 0.62f, -v * 0.36f), fillPaint)
        }
      }
      PropCategory.HOT_AIR_BALLOON -> {
        val v = s * 2.15f
        fillPaint.color = PropAndVehicleRenderer.applyTint(Color.rgb(249, 115, 22), tint, alpha)
        canvas.drawCircle(0f, -v * 0.95f, v * 0.58f, fillPaint)
        canvas.drawCircle(0f, -v * 0.95f, v * 0.58f, strokePaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawOval(RectF(-v * 0.24f, -v * 1.50f, v * 0.24f, -v * 0.40f), fillPaint)
        fillPaint.color = Color.argb(alpha, 146, 64, 14)
        canvas.drawRoundRect(RectF(-v * 0.20f, -v * 0.28f, v * 0.20f, -v * 0.04f), 6f, 6f, fillPaint)
      }
      PropCategory.SPACE_ROCKET -> {
        val v = s * 2.15f
        fillPaint.color = PropAndVehicleRenderer.applyTint(Color.rgb(248, 250, 252), tint, alpha)
        val body = Path().apply {
          moveTo(0f, -v * 1.50f); quadTo(v * 0.36f, -v * 0.90f, v * 0.24f, -v * 0.22f)
          lineTo(-v * 0.24f, -v * 0.22f); quadTo(-v * 0.36f, -v * 0.90f, 0f, -v * 1.50f); close()
        }
        canvas.drawPath(body, fillPaint); canvas.drawPath(body, strokePaint)
        fillPaint.color = Color.argb(alpha, 220, 38, 38)
        canvas.drawRect(-v * 0.36f, -v * 0.42f, -v * 0.20f, -v * 0.16f, fillPaint)
        canvas.drawRect(v * 0.20f, -v * 0.42f, v * 0.36f, -v * 0.16f, fillPaint)
        fillPaint.color = Color.argb(alpha, 56, 189, 248)
        canvas.drawCircle(0f, -v * 0.85f, v * 0.11f, fillPaint)
      }
      PropCategory.CABLE_CAR -> {
        val v = s * 1.95f
        canvas.drawLine(-v * 1.0f, -v * 1.32f, v * 1.0f, -v * 1.32f, strokePaint)
        canvas.drawLine(0f, -v * 1.32f, 0f, -v * 0.96f, strokePaint)
        fillPaint.color = PropAndVehicleRenderer.applyTint(Color.rgb(239, 68, 68), tint, alpha)
        val cabin = RectF(-v * 0.56f, -v * 0.96f, v * 0.56f, -v * 0.18f)
        canvas.drawRoundRect(cabin, 16f, 16f, fillPaint); canvas.drawRoundRect(cabin, 16f, 16f, strokePaint)
        fillPaint.color = Color.argb(alpha, 186, 230, 253)
        canvas.drawRoundRect(RectF(-v * 0.42f, -v * 0.84f, v * 0.42f, -v * 0.52f), 8f, 8f, fillPaint)
      }
      PropCategory.UFO_SAUCER -> {
        val v = s * 2.10f
        fillPaint.color = Color.argb(alpha, 56, 189, 248)
        canvas.drawArc(RectF(-v * 0.42f, -v * 0.98f, v * 0.42f, -v * 0.38f), 180f, 180f, true, fillPaint)
        fillPaint.color = PropAndVehicleRenderer.applyTint(Color.rgb(148, 163, 184), tint, alpha)
        canvas.drawOval(RectF(-v * 0.92f, -v * 0.58f, v * 0.92f, -v * 0.22f), fillPaint)
        canvas.drawOval(RectF(-v * 0.92f, -v * 0.58f, v * 0.92f, -v * 0.22f), strokePaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        for (i in -2..2) canvas.drawCircle(i * v * 0.32f, -v * 0.40f, v * 0.06f, fillPaint)
      }
      else -> if (ArchitectureAndStudioPropRenderer.handles(cat)) {
        ArchitectureAndStudioPropRenderer.drawProp(canvas, cat, state, s, alpha)
      }
    }
  }

  private fun drawRollingDrumBand(
    canvas: Canvas,
    rect: RectF,
    cornerRadius: Float,
    spinDeg: Float,
    alpha: Int,
    baseColor: Int,
    stripeColor: Int,
  ) {
    fillPaint.color = Color.argb(alpha, Color.red(baseColor), Color.green(baseColor), Color.blue(baseColor))
    canvas.drawRoundRect(rect, cornerRadius, cornerRadius, fillPaint)

    val h = rect.height().coerceAtLeast(4f)
    val bandCount = 4
    val spacing = h / bandCount
    val phase = ((spinDeg % 360f) + 360f) % 360f / 360f
    val barHalfH = (spacing * 0.16f).coerceAtLeast(1.5f)
    val clip = Path().apply { addRoundRect(rect, cornerRadius, cornerRadius, Path.Direction.CW) }

    canvas.save()
    canvas.clipPath(clip)
    fillPaint.color = Color.argb(alpha, Color.red(stripeColor), Color.green(stripeColor), Color.blue(stripeColor))
    for (i in -1..bandCount) {
      val cy = rect.top + (i + phase) * spacing
      canvas.drawRect(rect.left, cy - barHalfH, rect.right, cy + barHalfH, fillPaint)
    }
    canvas.restore()

    canvas.drawRoundRect(rect, cornerRadius, cornerRadius, strokePaint)
  }

  private fun drawWheelSteelDrum(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    spinDeg: Float,
    alpha: Int,
  ) {
    val prevStrokeColor = strokePaint.color
    val prevStrokeWidth = strokePaint.strokeWidth

    canvas.save()
    canvas.translate(cx, cy)
    canvas.rotate(spinDeg)

    fillPaint.color = Color.argb(alpha, 148, 163, 184)
    canvas.drawCircle(0f, 0f, radius, fillPaint)
    canvas.drawCircle(0f, 0f, radius, strokePaint)

    fillPaint.color = Color.argb(alpha, 226, 232, 240)
    canvas.drawCircle(0f, 0f, radius * 0.68f, fillPaint)

    strokePaint.color = Color.argb(alpha, 71, 85, 105)
    strokePaint.strokeWidth = (radius * 0.14f).coerceAtLeast(2f)
    for (i in 0 until 5) {
      val a = i * 72f * (PI.toFloat() / 180f)
      canvas.drawLine(0f, 0f, cos(a) * radius * 0.90f, sin(a) * radius * 0.90f, strokePaint)
    }

    fillPaint.color = Color.argb(alpha, 234, 179, 8)
    canvas.drawCircle(0f, 0f, radius * 0.24f, fillPaint)
    fillPaint.color = Color.argb(alpha, 220, 38, 38)
    canvas.drawCircle(radius * 0.48f, 0f, (radius * 0.11f).coerceAtLeast(1.8f), fillPaint)

    canvas.restore()

    strokePaint.color = prevStrokeColor
    strokePaint.strokeWidth = prevStrokeWidth
  }

  private fun drawTrackBelt(
    canvas: Canvas,
    rect: RectF,
    cornerRadius: Float,
    spinDeg: Float,
    alpha: Int,
  ) {
    fillPaint.color = Color.argb(alpha, 30, 41, 59)
    canvas.drawRoundRect(rect, cornerRadius, cornerRadius, fillPaint)
    canvas.drawRoundRect(rect, cornerRadius, cornerRadius, strokePaint)

    val phase = ((spinDeg % 360f) + 360f) % 360f / 360f
    val cleatCount = 7
    val span = (rect.width() - cornerRadius).coerceAtLeast(10f)
    val step = span / cleatCount
    val cleatW = (step * 0.34f).coerceAtLeast(2.2f)
    val cleatH = (rect.height() * 0.16f).coerceAtLeast(2.0f)

    fillPaint.color = Color.argb(alpha, 148, 163, 184)
    val startX = rect.left + cornerRadius * 0.5f
    for (i in 0 until cleatCount) {
      val topOffset = ((i + phase) % cleatCount) * step
      canvas.drawRect(startX + topOffset, rect.top, startX + topOffset + cleatW, rect.top + cleatH, fillPaint)
      val botOffset = ((i + (1f - phase)) % cleatCount) * step
      canvas.drawRect(startX + botOffset, rect.bottom - cleatH, startX + botOffset + cleatW, rect.bottom, fillPaint)
    }
  }

  private fun drawCutterReel(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    spinDeg: Float,
    alpha: Int,
  ) {
    val prevStrokeColor = strokePaint.color
    val prevStrokeWidth = strokePaint.strokeWidth

    canvas.save()
    canvas.translate(cx, cy)
    canvas.rotate(spinDeg)

    strokePaint.color = Color.argb(alpha, 220, 38, 38)
    strokePaint.strokeWidth = (radius * 0.14f).coerceAtLeast(2.2f)
    canvas.drawCircle(0f, 0f, radius * 0.78f, strokePaint)
    for (i in 0 until 6) {
      val a = i * 60f * (PI.toFloat() / 180f)
      canvas.drawLine(0f, 0f, cos(a) * radius, sin(a) * radius, strokePaint)
    }
    fillPaint.color = Color.argb(alpha, 250, 204, 21)
    canvas.drawCircle(0f, 0f, radius * 0.22f, fillPaint)

    canvas.restore()

    strokePaint.color = prevStrokeColor
    strokePaint.strokeWidth = prevStrokeWidth
  }
}
