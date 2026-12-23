package com.example.studio.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.studio.model.PropCategory
import com.example.studio.timeline.EvaluatedElementState

/**
 * Dual-view (3/4 + Front) crisp cartoon renderer for multi-style Microphones,
 * Cameras, Houses (Ghar), Huts (Jhopdi), and Urban Buildings (Shahri Building).
 */
object ArchitectureAndStudioPropRenderer {

  private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeCap = Paint.Cap.ROUND
    strokeJoin = Paint.Join.ROUND
  }
  private val detailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeCap = Paint.Cap.ROUND
  }

  fun handles(cat: PropCategory): Boolean = when (cat) {
    PropCategory.STANDING_MIC,
    PropCategory.TABLE_MIC,
    PropCategory.PODIUM_MIC,
    PropCategory.BOOM_STUDIO_MIC,
    PropCategory.VIDEO_CAMERA,
    PropCategory.TRIPOD_CAMERA,
    PropCategory.VLOG_ACTION_CAM,
    PropCategory.VINTAGE_FILM_CAMERA,
    PropCategory.HOUSE_DOUBLE_VILLA,
    PropCategory.HOUSE_COTTAGE,
    PropCategory.HOUSE_VILLAGE_HAVELI,
    PropCategory.HOUSE_KACHCHA,
    PropCategory.JHOPDI_BAMBOO,
    PropCategory.JHOPDI_DOME,
    PropCategory.JHOPDI_RIVER_CABIN,
    PropCategory.JHOPDI_TENT_CAMP,
    PropCategory.BUILDING_APARTMENT,
    PropCategory.BUILDING_GLASS_TOWER,
    PropCategory.BUILDING_MARKET_SHOP,
    PropCategory.BUILDING_SKYSCRAPER,
    PropCategory.BUILDING_SCHOOL_HOSPITAL -> true
    else -> false
  }

  fun drawProp(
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
    strokePaint.strokeWidth = (s * 0.044f).coerceIn(2.0f, 4.8f)
    detailPaint.color = Color.argb(alpha, 18, 20, 28)
    detailPaint.strokeWidth = (s * 0.024f).coerceIn(1.2f, 2.8f)

    when (cat) {
      // ======== MICROPHONES (4 new + HAND_MIC = 5 total) ========
      PropCategory.STANDING_MIC -> {
        val v = s * 1.45f
        val metal = PropAndVehicleRenderer.applyTint(Color.rgb(71, 85, 105), tint, alpha)
        val chrome = Color.argb(alpha, 203, 213, 225)
        // Base (tripod legs in 3/4, wide round base in Front)
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        if (front) {
          canvas.drawOval(RectF(-v * 0.30f, -v * 0.10f, v * 0.30f, v * 0.02f), fillPaint)
          canvas.drawOval(RectF(-v * 0.30f, -v * 0.10f, v * 0.30f, v * 0.02f), strokePaint)
        } else {
          canvas.drawLine(0f, -v * 0.14f, -v * 0.28f, 0f, strokePaint)
          canvas.drawLine(0f, -v * 0.14f, v * 0.28f, 0f, strokePaint)
          canvas.drawLine(0f, -v * 0.14f, -v * 0.06f, v * 0.04f, strokePaint)
        }
        // Telescopic pole
        fillPaint.color = metal
        canvas.drawRoundRect(RectF(-v * 0.032f, -v * 0.92f, v * 0.032f, -v * 0.06f), 4f, 4f, fillPaint)
        canvas.drawRoundRect(RectF(-v * 0.032f, -v * 0.92f, v * 0.032f, -v * 0.06f), 4f, 4f, strokePaint)
        // Clutch knob
        fillPaint.color = Color.argb(alpha, 245, 158, 11)
        canvas.drawRoundRect(RectF(-v * 0.055f, -v * 0.56f, v * 0.055f, -v * 0.48f), 3f, 3f, fillPaint)
        canvas.drawRoundRect(RectF(-v * 0.055f, -v * 0.56f, v * 0.055f, -v * 0.48f), 3f, 3f, detailPaint)
        if (front) {
          // Centered front stage mic
          fillPaint.color = Color.argb(alpha, 30, 41, 59)
          canvas.drawRoundRect(RectF(-v * 0.055f, -v * 1.12f, v * 0.055f, -v * 0.90f), 4f, 4f, fillPaint)
          canvas.drawRoundRect(RectF(-v * 0.055f, -v * 1.12f, v * 0.055f, -v * 0.90f), 4f, 4f, strokePaint)
          fillPaint.color = chrome
          canvas.drawCircle(0f, -v * 1.18f, v * 0.11f, fillPaint)
          canvas.drawCircle(0f, -v * 1.18f, v * 0.11f, strokePaint)
          canvas.drawLine(-v * 0.09f, -v * 1.18f, v * 0.09f, -v * 1.18f, detailPaint)
        } else {
          // 3/4 Boom arm + tilted capsule
          canvas.drawLine(-v * 0.18f, -v * 0.84f, v * 0.24f, -v * 1.08f, strokePaint)
          canvas.save()
          canvas.translate(v * 0.24f, -v * 1.08f)
          canvas.rotate(32f)
          fillPaint.color = Color.argb(alpha, 30, 41, 59)
          canvas.drawRoundRect(RectF(-v * 0.045f, -v * 0.08f, v * 0.045f, v * 0.12f), 4f, 4f, fillPaint)
          canvas.drawRoundRect(RectF(-v * 0.045f, -v * 0.08f, v * 0.045f, v * 0.12f), 4f, 4f, strokePaint)
          fillPaint.color = chrome
          canvas.drawCircle(0f, -v * 0.12f, v * 0.095f, fillPaint)
          canvas.drawCircle(0f, -v * 0.12f, v * 0.095f, strokePaint)
          canvas.restore()
        }
      }

      PropCategory.TABLE_MIC -> {
        val bodyCol = PropAndVehicleRenderer.applyTint(Color.rgb(51, 65, 85), tint, alpha)
        val trimCol = Color.argb(alpha, 56, 189, 248)
        // Weighted desk base
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawRoundRect(RectF(-s * 0.22f, s * 0.16f, s * 0.22f, s * 0.26f), 6f, 6f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.22f, s * 0.16f, s * 0.22f, s * 0.26f), 6f, 6f, strokePaint)
        // U-bracket mount
        canvas.drawLine(-s * 0.14f, s * 0.16f, -s * 0.14f, -s * 0.08f, strokePaint)
        canvas.drawLine(s * 0.14f, s * 0.16f, s * 0.14f, -s * 0.08f, strokePaint)
        canvas.drawLine(-s * 0.14f, s * 0.16f, s * 0.14f, s * 0.16f, strokePaint)
        // Condenser body
        fillPaint.color = bodyCol
        canvas.drawRoundRect(RectF(-s * 0.095f, -s * 0.26f, s * 0.095f, s * 0.08f), 10f, 10f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.095f, -s * 0.26f, s * 0.095f, s * 0.08f), 10f, 10f, strokePaint)
        // Grille mesh + glowing LED ring
        fillPaint.color = Color.argb(alpha, 203, 213, 225)
        canvas.drawRoundRect(RectF(-s * 0.09f, -s * 0.26f, s * 0.09f, -s * 0.08f), 8f, 8f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.09f, -s * 0.26f, s * 0.09f, -s * 0.08f), 8f, 8f, detailPaint)
        fillPaint.color = trimCol
        canvas.drawRect(-s * 0.08f, -s * 0.05f, s * 0.08f, -s * 0.01f, fillPaint)
        // Pop filter disc in front/side
        val px = if (front) 0f else s * 0.16f
        fillPaint.color = Color.argb((alpha * 0.72f).toInt(), 15, 23, 42)
        canvas.drawCircle(px, -s * 0.14f, s * 0.09f, fillPaint)
        canvas.drawCircle(px, -s * 0.14f, s * 0.09f, detailPaint)
      }

      PropCategory.PODIUM_MIC -> {
        val baseCol = PropAndVehicleRenderer.applyTint(Color.rgb(30, 41, 59), tint, alpha)
        fillPaint.color = baseCol
        canvas.drawRoundRect(RectF(-s * 0.18f, s * 0.14f, s * 0.18f, s * 0.26f), 5f, 5f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.18f, s * 0.14f, s * 0.18f, s * 0.26f), 5f, 5f, strokePaint)
        // Green status dot
        fillPaint.color = Color.argb(alpha, 34, 197, 94)
        canvas.drawCircle(s * 0.08f, s * 0.20f, s * 0.025f, fillPaint)
        // Curved gooseneck
        val neck = Path().apply {
          moveTo(0f, s * 0.14f)
          if (front) {
            quadTo(0f, -s * 0.08f, 0f, -s * 0.22f)
          } else {
            quadTo(-s * 0.12f, -s * 0.12f, s * 0.10f, -s * 0.24f)
          }
        }
        canvas.drawPath(neck, strokePaint)
        // Foam windscreen with red studio ring
        val mx = if (front) 0f else s * 0.12f
        val my = -s * 0.25f
        fillPaint.color = Color.argb(alpha, 239, 68, 68)
        canvas.drawCircle(mx, my + s * 0.03f, s * 0.045f, fillPaint)
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawOval(RectF(mx - s * 0.06f, my - s * 0.08f, mx + s * 0.06f, my + s * 0.04f), fillPaint)
        canvas.drawOval(RectF(mx - s * 0.06f, my - s * 0.08f, mx + s * 0.06f, my + s * 0.04f), strokePaint)
      }

      PropCategory.BOOM_STUDIO_MIC -> {
        val armCol = PropAndVehicleRenderer.applyTint(Color.rgb(51, 65, 85), tint, alpha)
        // Desk clamp + articulated scissor boom
        fillPaint.color = armCol
        canvas.drawRoundRect(RectF(-s * 0.30f, s * 0.16f, -s * 0.16f, s * 0.26f), 4f, 4f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.30f, s * 0.16f, -s * 0.16f, s * 0.26f), 4f, 4f, strokePaint)
        val elbowX = if (front) 0f else -s * 0.28f
        val elbowY = -s * 0.16f
        val tipX = if (front) 0f else s * 0.14f
        val tipY = -s * 0.26f
        canvas.drawLine(-s * 0.22f, s * 0.16f, elbowX, elbowY, strokePaint)
        canvas.drawLine(elbowX, elbowY, tipX, tipY, strokePaint)
        fillPaint.color = Color.argb(alpha, 245, 158, 11)
        canvas.drawCircle(elbowX, elbowY, s * 0.042f, fillPaint)
        canvas.drawCircle(elbowX, elbowY, s * 0.042f, detailPaint)
        // Shock-mount studio mic suspended downward
        canvas.drawRoundRect(RectF(tipX - s * 0.09f, tipY, tipX + s * 0.09f, tipY + s * 0.24f), 8f, 8f, detailPaint)
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawRoundRect(RectF(tipX - s * 0.06f, tipY + s * 0.04f, tipX + s * 0.06f, tipY + s * 0.22f), 6f, 6f, fillPaint)
        canvas.drawRoundRect(RectF(tipX - s * 0.06f, tipY + s * 0.04f, tipX + s * 0.06f, tipY + s * 0.22f), 6f, 6f, strokePaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawRect(tipX - s * 0.05f, tipY + s * 0.09f, tipX + s * 0.05f, tipY + s * 0.12f, fillPaint)
      }

      // ======== CAMERAS (4 new + CAMERA_DSLR = 5 total) ========
      PropCategory.VIDEO_CAMERA -> {
        val bodyCol = PropAndVehicleRenderer.applyTint(Color.rgb(30, 41, 59), tint, alpha)
        fillPaint.color = bodyCol
        if (front) {
          canvas.drawRoundRect(RectF(-s * 0.18f, -s * 0.16f, s * 0.18f, s * 0.18f), 10f, 10f, fillPaint)
          canvas.drawRoundRect(RectF(-s * 0.18f, -s * 0.16f, s * 0.18f, s * 0.18f), 10f, 10f, strokePaint)
          // Top handle + flip screen edge
          canvas.drawRoundRect(RectF(-s * 0.10f, -s * 0.26f, s * 0.10f, -s * 0.14f), 5f, 5f, strokePaint)
          fillPaint.color = Color.argb(alpha, 56, 189, 248)
          canvas.drawCircle(0f, s * 0.02f, s * 0.11f, fillPaint)
          canvas.drawCircle(0f, s * 0.02f, s * 0.11f, strokePaint)
          fillPaint.color = Color.argb(alpha, 239, 68, 68)
          canvas.drawCircle(s * 0.11f, -s * 0.09f, s * 0.032f, fillPaint)
        } else {
          // Camcorder body + side flip LCD + matte lens hood
          canvas.drawRoundRect(RectF(-s * 0.26f, -s * 0.14f, s * 0.18f, s * 0.16f), 8f, 8f, fillPaint)
          canvas.drawRoundRect(RectF(-s * 0.26f, -s * 0.14f, s * 0.18f, s * 0.16f), 8f, 8f, strokePaint)
          // Top carry handle
          canvas.drawLine(-s * 0.18f, -s * 0.14f, -s * 0.14f, -s * 0.24f, strokePaint)
          canvas.drawLine(-s * 0.14f, -s * 0.24f, s * 0.10f, -s * 0.24f, strokePaint)
          canvas.drawLine(s * 0.10f, -s * 0.24f, s * 0.12f, -s * 0.14f, strokePaint)
          // Lens hood
          fillPaint.color = Color.argb(alpha, 15, 23, 42)
          val hood = Path().apply {
            moveTo(s * 0.18f, -s * 0.10f); lineTo(s * 0.34f, -s * 0.15f)
            lineTo(s * 0.34f, s * 0.13f); lineTo(s * 0.18f, s * 0.08f); close()
          }
          canvas.drawPath(hood, fillPaint); canvas.drawPath(hood, strokePaint)
          // Flip-out LCD screen
          fillPaint.color = Color.argb(alpha, 56, 189, 248)
          canvas.drawRoundRect(RectF(-s * 0.20f, -s * 0.06f, -s * 0.02f, s * 0.10f), 3f, 3f, fillPaint)
          canvas.drawRoundRect(RectF(-s * 0.20f, -s * 0.06f, -s * 0.02f, s * 0.10f), 3f, 3f, detailPaint)
          fillPaint.color = Color.argb(alpha, 239, 68, 68)
          canvas.drawCircle(-s * 0.16f, -s * 0.09f, s * 0.03f, fillPaint)
        }
      }

      PropCategory.TRIPOD_CAMERA -> {
        val v = s * 1.45f
        val bodyCol = PropAndVehicleRenderer.applyTint(Color.rgb(30, 41, 59), tint, alpha)
        // 3 tripod legs down to y = 0
        canvas.drawLine(0f, -v * 0.72f, -v * 0.34f, 0f, strokePaint)
        canvas.drawLine(0f, -v * 0.72f, v * 0.34f, 0f, strokePaint)
        canvas.drawLine(0f, -v * 0.72f, if (front) 0f else -v * 0.06f, -v * 0.04f, strokePaint)
        // Tripod head plate
        fillPaint.color = Color.argb(alpha, 100, 116, 139)
        canvas.drawRoundRect(RectF(-v * 0.12f, -v * 0.78f, v * 0.12f, -v * 0.68f), 4f, 4f, fillPaint)
        canvas.drawRoundRect(RectF(-v * 0.12f, -v * 0.78f, v * 0.12f, -v * 0.68f), 4f, 4f, detailPaint)
        // Camera on top
        fillPaint.color = bodyCol
        if (front) {
          canvas.drawRoundRect(RectF(-v * 0.20f, -v * 1.06f, v * 0.20f, -v * 0.78f), 8f, 8f, fillPaint)
          canvas.drawRoundRect(RectF(-v * 0.20f, -v * 1.06f, v * 0.20f, -v * 0.78f), 8f, 8f, strokePaint)
          fillPaint.color = Color.argb(alpha, 56, 189, 248)
          canvas.drawCircle(0f, -v * 0.92f, v * 0.10f, fillPaint)
          canvas.drawCircle(0f, -v * 0.92f, v * 0.10f, strokePaint)
        } else {
          canvas.drawRoundRect(RectF(-v * 0.24f, -v * 1.04f, v * 0.18f, -v * 0.78f), 8f, 8f, fillPaint)
          canvas.drawRoundRect(RectF(-v * 0.24f, -v * 1.04f, v * 0.18f, -v * 0.78f), 8f, 8f, strokePaint)
          fillPaint.color = Color.argb(alpha, 56, 189, 248)
          canvas.drawRoundRect(RectF(v * 0.16f, -v * 0.98f, v * 0.30f, -v * 0.82f), 4f, 4f, fillPaint)
          canvas.drawRoundRect(RectF(v * 0.16f, -v * 0.98f, v * 0.30f, -v * 0.82f), 4f, 4f, strokePaint)
          // Pan handle bar
          canvas.drawLine(-v * 0.10f, -v * 0.76f, -v * 0.32f, -v * 0.62f, strokePaint)
        }
      }

      PropCategory.VLOG_ACTION_CAM -> {
        val camCol = PropAndVehicleRenderer.applyTint(Color.rgb(15, 23, 42), tint, alpha)
        // Selfie / mini vlog grip
        fillPaint.color = Color.argb(alpha, 71, 85, 105)
        canvas.drawRoundRect(RectF(-s * 0.05f, s * 0.04f, s * 0.05f, s * 0.28f), 5f, 5f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.05f, s * 0.04f, s * 0.05f, s * 0.28f), 5f, 5f, strokePaint)
        // Compact cube camera + fluffy top mic windscreen
        fillPaint.color = Color.argb(alpha, 203, 213, 225)
        canvas.drawOval(RectF(-s * 0.10f, -s * 0.27f, s * 0.04f, -s * 0.15f), fillPaint)
        canvas.drawOval(RectF(-s * 0.10f, -s * 0.27f, s * 0.04f, -s * 0.15f), detailPaint)
        fillPaint.color = camCol
        canvas.drawRoundRect(RectF(-s * 0.16f, -s * 0.16f, s * 0.16f, s * 0.06f), 8f, 8f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.16f, -s * 0.16f, s * 0.16f, s * 0.06f), 8f, 8f, strokePaint)
        val lx = if (front) 0f else s * 0.05f
        fillPaint.color = Color.argb(alpha, 56, 189, 248)
        canvas.drawCircle(lx, -s * 0.05f, s * 0.075f, fillPaint)
        canvas.drawCircle(lx, -s * 0.05f, s * 0.075f, strokePaint)
        fillPaint.color = Color.argb(alpha, 239, 68, 68)
        canvas.drawCircle(-s * 0.09f, -s * 0.10f, s * 0.025f, fillPaint)
      }

      PropCategory.VINTAGE_FILM_CAMERA -> {
        val bodyCol = PropAndVehicleRenderer.applyTint(Color.rgb(120, 53, 15), tint, alpha)
        val metal = Color.argb(alpha, 226, 232, 240)
        // Twin top film reels
        val reelL = if (front) -s * 0.12f else -s * 0.16f
        val reelR = if (front) s * 0.12f else s * 0.04f
        fillPaint.color = metal
        canvas.drawCircle(reelL, -s * 0.18f, s * 0.11f, fillPaint); canvas.drawCircle(reelL, -s * 0.18f, s * 0.11f, strokePaint)
        canvas.drawCircle(reelR, -s * 0.18f, s * 0.11f, fillPaint); canvas.drawCircle(reelR, -s * 0.18f, s * 0.11f, strokePaint)
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawCircle(reelL, -s * 0.18f, s * 0.04f, fillPaint)
        canvas.drawCircle(reelR, -s * 0.18f, s * 0.04f, fillPaint)
        // Brass/wood camera body + lens
        fillPaint.color = bodyCol
        canvas.drawRoundRect(RectF(-s * 0.22f, -s * 0.08f, s * 0.16f, s * 0.18f), 6f, 6f, fillPaint)
        canvas.drawRoundRect(RectF(-s * 0.22f, -s * 0.08f, s * 0.16f, s * 0.18f), 6f, 6f, strokePaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        if (front) {
          canvas.drawCircle(0f, s * 0.05f, s * 0.085f, fillPaint); canvas.drawCircle(0f, s * 0.05f, s * 0.085f, strokePaint)
        } else {
          canvas.drawRoundRect(RectF(s * 0.14f, -s * 0.02f, s * 0.30f, s * 0.12f), 4f, 4f, fillPaint)
          canvas.drawRoundRect(RectF(s * 0.14f, -s * 0.02f, s * 0.30f, s * 0.12f), 4f, 4f, strokePaint)
        }
      }

      // ======== HOUSES / GHAR (4 new + HOUSE_MAKAAN = 5 total) ========
      PropCategory.HOUSE_DOUBLE_VILLA -> {
        val v = s * 1.95f
        val wall = PropAndVehicleRenderer.applyTint(Color.rgb(248, 250, 252), tint, alpha)
        val trim = PropAndVehicleRenderer.applyTint(Color.rgb(14, 165, 233), tint, alpha)
        val roof = PropAndVehicleRenderer.applyTint(Color.rgb(234, 88, 12), tint, alpha)
        if (front) {
          // Ground + First floor
          fillPaint.color = wall
          canvas.drawRect(-v * 0.66f, -v * 1.12f, v * 0.66f, -v * 0.04f, fillPaint)
          canvas.drawRect(-v * 0.66f, -v * 1.12f, v * 0.66f, -v * 0.04f, strokePaint)
          // Accent band & Balcony railing
          fillPaint.color = trim
          canvas.drawRect(-v * 0.72f, -v * 0.62f, v * 0.72f, -v * 0.54f, fillPaint)
          canvas.drawRect(-v * 0.72f, -v * 0.62f, v * 0.72f, -v * 0.54f, detailPaint)
          // Sloped villa roof
          fillPaint.color = roof
          val rf = Path().apply {
            moveTo(-v * 0.74f, -v * 1.10f); lineTo(0f, -v * 1.38f); lineTo(v * 0.74f, -v * 1.10f); close()
          }
          canvas.drawPath(rf, fillPaint); canvas.drawPath(rf, strokePaint)
          // Door + porch pillars + upper glass balcony window
          fillPaint.color = Color.argb(alpha, 120, 53, 15)
          canvas.drawRoundRect(RectF(-v * 0.16f, -v * 0.44f, v * 0.16f, -v * 0.04f), 6f, 6f, fillPaint)
          canvas.drawRoundRect(RectF(-v * 0.16f, -v * 0.44f, v * 0.16f, -v * 0.04f), 6f, 6f, strokePaint)
          fillPaint.color = Color.argb(alpha, 147, 197, 253)
          canvas.drawRect(-v * 0.48f, -v * 0.98f, -v * 0.14f, -v * 0.68f, fillPaint)
          canvas.drawRect(-v * 0.48f, -v * 0.98f, -v * 0.14f, -v * 0.68f, detailPaint)
          canvas.drawRect(v * 0.14f, -v * 0.98f, v * 0.48f, -v * 0.68f, fillPaint)
          canvas.drawRect(v * 0.14f, -v * 0.98f, v * 0.48f, -v * 0.68f, detailPaint)
          canvas.drawRect(-v * 0.52f, -v * 0.42f, -v * 0.28f, -v * 0.20f, fillPaint)
          canvas.drawRect(v * 0.28f, -v * 0.42f, v * 0.52f, -v * 0.20f, fillPaint)
        } else {
          // 3/4 Villa with side facade & balcony
          fillPaint.color = wall
          canvas.drawRect(-v * 0.72f, -v * 1.12f, v * 0.22f, -v * 0.04f, fillPaint)
          canvas.drawRect(-v * 0.72f, -v * 1.12f, v * 0.22f, -v * 0.04f, strokePaint)
          fillPaint.color = Color.argb(alpha, 226, 232, 240)
          canvas.drawRect(v * 0.22f, -v * 1.08f, v * 0.72f, -v * 0.04f, fillPaint)
          canvas.drawRect(v * 0.22f, -v * 1.08f, v * 0.72f, -v * 0.04f, strokePaint)
          fillPaint.color = trim
          canvas.drawRect(-v * 0.76f, -v * 0.62f, v * 0.24f, -v * 0.54f, fillPaint)
          fillPaint.color = roof
          val rf = Path().apply {
            moveTo(-v * 0.78f, -v * 1.10f); lineTo(-v * 0.24f, -v * 1.38f)
            lineTo(v * 0.48f, -v * 1.34f); lineTo(v * 0.78f, -v * 1.08f); close()
          }
          canvas.drawPath(rf, fillPaint); canvas.drawPath(rf, strokePaint)
          fillPaint.color = Color.argb(alpha, 120, 53, 15)
          canvas.drawRect(-v * 0.42f, -v * 0.44f, -v * 0.14f, -v * 0.04f, fillPaint)
          canvas.drawRect(-v * 0.42f, -v * 0.44f, -v * 0.14f, -v * 0.04f, strokePaint)
          fillPaint.color = Color.argb(alpha, 147, 197, 253)
          canvas.drawRect(-v * 0.50f, -v * 0.96f, -v * 0.04f, -v * 0.68f, fillPaint)
          canvas.drawRect(v * 0.34f, -v * 0.92f, v * 0.58f, -v * 0.66f, fillPaint)
          canvas.drawRect(v * 0.34f, -v * 0.46f, v * 0.58f, -v * 0.22f, fillPaint)
        }
      }

      PropCategory.HOUSE_COTTAGE -> {
        val v = s * 1.88f
        val wood = PropAndVehicleRenderer.applyTint(Color.rgb(254, 243, 199), tint, alpha)
        val beam = PropAndVehicleRenderer.applyTint(Color.rgb(146, 64, 14), tint, alpha)
        val roof = PropAndVehicleRenderer.applyTint(Color.rgb(22, 163, 74), tint, alpha)
        // Brick chimney
        fillPaint.color = Color.argb(alpha, 185, 28, 28)
        canvas.drawRect(v * 0.26f, -v * 1.32f, v * 0.42f, -v * 0.92f, fillPaint)
        canvas.drawRect(v * 0.26f, -v * 1.32f, v * 0.42f, -v * 0.92f, strokePaint)
        fillPaint.color = wood
        val wallR = if (front) RectF(-v * 0.58f, -v * 0.72f, v * 0.58f, -v * 0.04f) else RectF(-v * 0.66f, -v * 0.72f, v * 0.52f, -v * 0.04f)
        canvas.drawRect(wallR, fillPaint); canvas.drawRect(wallR, strokePaint)
        // Timber stone plinth at bottom
        fillPaint.color = Color.argb(alpha, 148, 163, 184)
        canvas.drawRect(wallR.left, -v * 0.14f, wallR.right, -v * 0.04f, fillPaint)
        fillPaint.color = roof
        val apex = if (front) 0f else -v * 0.08f
        val rf = Path().apply {
          moveTo(wallR.left - v * 0.14f, -v * 0.70f); lineTo(apex, -v * 1.24f)
          lineTo(wallR.right + v * 0.14f, -v * 0.70f); close()
        }
        canvas.drawPath(rf, fillPaint); canvas.drawPath(rf, strokePaint)
        fillPaint.color = beam
        val dx = if (front) 0f else -v * 0.20f
        canvas.drawRoundRect(RectF(dx - v * 0.14f, -v * 0.50f, dx + v * 0.14f, -v * 0.04f), 14f, 14f, fillPaint)
        canvas.drawRoundRect(RectF(dx - v * 0.14f, -v * 0.50f, dx + v * 0.14f, -v * 0.04f), 14f, 14f, strokePaint)
        fillPaint.color = Color.argb(alpha, 186, 230, 253)
        canvas.drawCircle(apex, -v * 0.90f, v * 0.09f, fillPaint)
        canvas.drawCircle(apex, -v * 0.90f, v * 0.09f, detailPaint)
        if (front) {
          canvas.drawRect(-v * 0.46f, -v * 0.50f, -v * 0.26f, -v * 0.26f, fillPaint)
          canvas.drawRect(v * 0.26f, -v * 0.50f, v * 0.46f, -v * 0.26f, fillPaint)
        } else {
          canvas.drawRect(v * 0.14f, -v * 0.50f, v * 0.38f, -v * 0.24f, fillPaint)
          canvas.drawRect(v * 0.14f, -v * 0.50f, v * 0.38f, -v * 0.24f, detailPaint)
        }
      }

      PropCategory.HOUSE_VILLAGE_HAVELI -> {
        val v = s * 1.92f
        val wall = PropAndVehicleRenderer.applyTint(Color.rgb(254, 215, 170), tint, alpha)
        val arch = PropAndVehicleRenderer.applyTint(Color.rgb(180, 83, 9), tint, alpha)
        val parapet = PropAndVehicleRenderer.applyTint(Color.rgb(234, 88, 12), tint, alpha)
        fillPaint.color = wall
        val wLeft = if (front) -v * 0.72f else -v * 0.76f
        val wRight = if (front) v * 0.72f else v * 0.68f
        canvas.drawRect(wLeft, -v * 0.88f, wRight, -v * 0.04f, fillPaint)
        canvas.drawRect(wLeft, -v * 0.88f, wRight, -v * 0.04f, strokePaint)
        // Flat terrace chhat + decorative parapet border
        fillPaint.color = parapet
        canvas.drawRect(wLeft - v * 0.04f, -v * 0.98f, wRight + v * 0.04f, -v * 0.84f, fillPaint)
        canvas.drawRect(wLeft - v * 0.04f, -v * 0.98f, wRight + v * 0.04f, -v * 0.84f, strokePaint)
        // Veranda pillars + carved arches
        fillPaint.color = Color.argb(alpha, 120, 53, 15)
        for (px in listOf(-v * 0.52f, -v * 0.18f, v * 0.18f, v * 0.52f)) {
          canvas.drawRect(px - v * 0.04f, -v * 0.68f, px + v * 0.04f, -v * 0.04f, fillPaint)
          canvas.drawRect(px - v * 0.04f, -v * 0.68f, px + v * 0.04f, -v * 0.04f, detailPaint)
        }
        fillPaint.color = arch
        canvas.drawRoundRect(RectF(-v * 0.16f, -v * 0.56f, v * 0.16f, -v * 0.04f), 16f, 16f, fillPaint)
        canvas.drawRoundRect(RectF(-v * 0.16f, -v * 0.56f, v * 0.16f, -v * 0.04f), 16f, 16f, strokePaint)
        // Upper carved chhatri/jharokha dome
        fillPaint.color = parapet
        canvas.drawRoundRect(RectF(-v * 0.22f, -v * 1.18f, v * 0.22f, -v * 0.98f), 10f, 10f, fillPaint)
        canvas.drawRoundRect(RectF(-v * 0.22f, -v * 1.18f, v * 0.22f, -v * 0.98f), 10f, 10f, strokePaint)
      }

      PropCategory.HOUSE_KACHCHA -> {
        val v = s * 1.85f
        val mud = PropAndVehicleRenderer.applyTint(Color.rgb(217, 179, 130), tint, alpha)
        val tileRoof = PropAndVehicleRenderer.applyTint(Color.rgb(180, 83, 9), tint, alpha)
        val door = Color.argb(alpha, 101, 52, 20)
        fillPaint.color = mud
        val r = if (front) RectF(-v * 0.62f, -v * 0.66f, v * 0.62f, -v * 0.04f) else RectF(-v * 0.68f, -v * 0.66f, v * 0.56f, -v * 0.04f)
        canvas.drawRect(r, fillPaint); canvas.drawRect(r, strokePaint)
        // Gerua red folk floor border
        fillPaint.color = Color.argb(alpha, 185, 28, 28)
        canvas.drawRect(r.left, -v * 0.14f, r.right, -v * 0.04f, fillPaint)
        // Khaprel clay-tile sloped roof
        fillPaint.color = tileRoof
        val roof = if (front) {
          Path().apply {
            moveTo(r.left - v * 0.10f, -v * 0.64f); lineTo(-v * 0.44f, -v * 0.96f)
            lineTo(v * 0.44f, -v * 0.96f); lineTo(r.right + v * 0.10f, -v * 0.64f); close()
          }
        } else {
          Path().apply {
            moveTo(r.left - v * 0.10f, -v * 0.64f); lineTo(-v * 0.30f, -v * 1.00f)
            lineTo(v * 0.42f, -v * 0.96f); lineTo(r.right + v * 0.10f, -v * 0.64f); close()
          }
        }
        canvas.drawPath(roof, fillPaint); canvas.drawPath(roof, strokePaint)
        for (i in -3..3) canvas.drawLine(i * v * 0.15f, -v * 0.94f, i * v * 0.18f, -v * 0.65f, detailPaint)
        fillPaint.color = door
        val dx = if (front) 0f else -v * 0.14f
        canvas.drawRect(dx - v * 0.14f, -v * 0.48f, dx + v * 0.14f, -v * 0.04f, fillPaint)
        canvas.drawRect(dx - v * 0.14f, -v * 0.48f, dx + v * 0.14f, -v * 0.04f, strokePaint)
      }

      // ======== HUTS / JHOPDI (4 new + JHOPDI_HUT = 5 total) ========
      PropCategory.JHOPDI_BAMBOO -> {
        val v = s * 1.85f
        val bamboo = PropAndVehicleRenderer.applyTint(Color.rgb(217, 179, 92), tint, alpha)
        val leafRoof = PropAndVehicleRenderer.applyTint(Color.rgb(101, 163, 13), tint, alpha)
        // Raised stilts / platform
        fillPaint.color = Color.argb(alpha, 120, 53, 15)
        for (sx in listOf(-v * 0.44f, 0f, v * 0.44f)) {
          canvas.drawRect(sx - v * 0.04f, -v * 0.24f, sx + v * 0.04f, -v * 0.02f, fillPaint)
          canvas.drawRect(sx - v * 0.04f, -v * 0.24f, sx + v * 0.04f, -v * 0.02f, detailPaint)
        }
        canvas.drawRect(-v * 0.58f, -v * 0.28f, v * 0.58f, -v * 0.20f, fillPaint)
        // Bamboo woven wall
        fillPaint.color = bamboo
        canvas.drawRect(-v * 0.50f, -v * 0.72f, v * 0.50f, -v * 0.26f, fillPaint)
        canvas.drawRect(-v * 0.50f, -v * 0.72f, v * 0.50f, -v * 0.26f, strokePaint)
        for (bx in -2..2) canvas.drawLine(bx * v * 0.18f, -v * 0.72f, bx * v * 0.18f, -v * 0.26f, detailPaint)
        // Layered palm roof
        fillPaint.color = leafRoof
        val roof = Path().apply {
          moveTo(-v * 0.66f, -v * 0.68f); lineTo(if (front) 0f else -v * 0.06f, -v * 1.18f)
          lineTo(v * 0.66f, -v * 0.68f); close()
        }
        canvas.drawPath(roof, fillPaint); canvas.drawPath(roof, strokePaint)
        fillPaint.color = Color.argb(alpha, 92, 50, 20)
        canvas.drawRect(-v * 0.12f, -v * 0.56f, v * 0.12f, -v * 0.26f, fillPaint)
      }

      PropCategory.JHOPDI_DOME -> {
        val v = s * 1.85f
        val mud = PropAndVehicleRenderer.applyTint(Color.rgb(254, 249, 195), tint, alpha)
        val thatch = PropAndVehicleRenderer.applyTint(Color.rgb(217, 119, 6), tint, alpha)
        fillPaint.color = mud
        canvas.drawRoundRect(RectF(-v * 0.54f, -v * 0.62f, v * 0.54f, -v * 0.04f), 26f, 26f, fillPaint)
        canvas.drawRoundRect(RectF(-v * 0.54f, -v * 0.62f, v * 0.54f, -v * 0.04f), 26f, 26f, strokePaint)
        // Folk white/terracotta border dots
        fillPaint.color = Color.argb(alpha, 220, 38, 38)
        for (di in -2..2) canvas.drawCircle(di * v * 0.18f, -v * 0.50f, v * 0.03f, fillPaint)
        // Dome conical thatch roof
        fillPaint.color = thatch
        val dome = Path().apply {
          moveTo(-v * 0.64f, -v * 0.58f)
          quadTo(0f, -v * 1.24f, v * 0.64f, -v * 0.58f)
          close()
        }
        canvas.drawPath(dome, fillPaint); canvas.drawPath(dome, strokePaint)
        fillPaint.color = Color.argb(alpha, 120, 53, 15)
        val dx = if (front) 0f else -v * 0.10f
        canvas.drawArc(RectF(dx - v * 0.14f, -v * 0.44f, dx + v * 0.14f, -v * 0.04f), 180f, 180f, true, fillPaint)
        canvas.drawArc(RectF(dx - v * 0.14f, -v * 0.44f, dx + v * 0.14f, -v * 0.04f), 180f, 180f, true, strokePaint)
      }

      PropCategory.JHOPDI_RIVER_CABIN -> {
        val v = s * 1.85f
        val logCol = PropAndVehicleRenderer.applyTint(Color.rgb(161, 98, 7), tint, alpha)
        val roofCol = PropAndVehicleRenderer.applyTint(Color.rgb(180, 83, 9), tint, alpha)
        fillPaint.color = logCol
        val wRect = if (front) RectF(-v * 0.58f, -v * 0.68f, v * 0.58f, -v * 0.04f) else RectF(-v * 0.64f, -v * 0.68f, v * 0.50f, -v * 0.04f)
        canvas.drawRect(wRect, fillPaint); canvas.drawRect(wRect, strokePaint)
        for (ry in 1..4) {
          val ly = -v * (0.04f + ry * 0.13f)
          canvas.drawLine(wRect.left, ly, wRect.right, ly, detailPaint)
        }
        fillPaint.color = roofCol
        val roof = Path().apply {
          moveTo(wRect.left - v * 0.16f, -v * 0.66f); lineTo(if (front) 0f else -v * 0.08f, -v * 1.12f)
          lineTo(wRect.right + v * 0.22f, -v * 0.66f); close()
        }
        canvas.drawPath(roof, fillPaint); canvas.drawPath(roof, strokePaint)
        fillPaint.color = Color.argb(alpha, 92, 50, 20)
        canvas.drawRect(-v * 0.14f, -v * 0.50f, v * 0.12f, -v * 0.04f, fillPaint)
        canvas.drawRect(-v * 0.14f, -v * 0.50f, v * 0.12f, -v * 0.04f, strokePaint)
        // Warm glowing cabin window
        fillPaint.color = Color.argb(alpha, 253, 224, 71)
        canvas.drawRect(v * 0.22f, -v * 0.46f, v * 0.40f, -v * 0.28f, fillPaint)
        canvas.drawRect(v * 0.22f, -v * 0.46f, v * 0.40f, -v * 0.28f, detailPaint)
      }

      PropCategory.JHOPDI_TENT_CAMP -> {
        val v = s * 1.85f
        val straw = PropAndVehicleRenderer.applyTint(Color.rgb(217, 119, 6), tint, alpha)
        fillPaint.color = straw
        val aFrame = Path().apply {
          moveTo(-v * 0.66f, -v * 0.04f)
          lineTo(if (front) 0f else -v * 0.06f, -v * 1.14f)
          lineTo(v * 0.66f, -v * 0.04f)
          close()
        }
        canvas.drawPath(aFrame, fillPaint); canvas.drawPath(aFrame, strokePaint)
        // Ridge beam poles crossed at apex
        canvas.drawLine(-v * 0.10f, -v * 1.24f, v * 0.06f, -v * 1.04f, strokePaint)
        canvas.drawLine(v * 0.10f, -v * 1.24f, -v * 0.06f, -v * 1.04f, strokePaint)
        // Dark triangular entrance
        fillPaint.color = Color.argb(alpha, 69, 26, 3)
        val door = Path().apply {
          moveTo(-v * 0.22f, -v * 0.04f); lineTo(0f, -v * 0.58f); lineTo(v * 0.22f, -v * 0.04f); close()
        }
        canvas.drawPath(door, fillPaint); canvas.drawPath(door, strokePaint)
      }

      // ======== URBAN BUILDINGS / SHAHRI BUILDING (5 styles) ========
      PropCategory.BUILDING_APARTMENT -> {
        val v = s * 1.95f
        val wall = PropAndVehicleRenderer.applyTint(Color.rgb(254, 215, 170), tint, alpha)
        val side = PropAndVehicleRenderer.applyTint(Color.rgb(251, 146, 60), tint, alpha)
        if (front) {
          fillPaint.color = wall
          canvas.drawRect(-v * 0.56f, -v * 1.32f, v * 0.56f, -v * 0.04f, fillPaint)
          canvas.drawRect(-v * 0.56f, -v * 1.32f, v * 0.56f, -v * 0.04f, strokePaint)
        } else {
          fillPaint.color = wall
          canvas.drawRect(-v * 0.60f, -v * 1.32f, v * 0.24f, -v * 0.04f, fillPaint)
          canvas.drawRect(-v * 0.60f, -v * 1.32f, v * 0.24f, -v * 0.04f, strokePaint)
          fillPaint.color = side
          canvas.drawRect(v * 0.24f, -v * 1.26f, v * 0.62f, -v * 0.04f, fillPaint)
          canvas.drawRect(v * 0.24f, -v * 1.26f, v * 0.62f, -v * 0.04f, strokePaint)
        }
        // Rooftop parapet & water tank
        fillPaint.color = Color.argb(alpha, 100, 116, 139)
        canvas.drawRect(-v * 0.58f, -v * 1.38f, v * 0.58f, -v * 1.30f, fillPaint)
        canvas.drawRect(-v * 0.36f, -v * 1.50f, -v * 0.14f, -v * 1.36f, fillPaint)
        // Lit apartment windows & balconies (3 rows)
        for (row in 0..2) {
          val wy = -v * (1.14f - row * 0.32f)
          for (col in listOf(-v * 0.36f, -v * 0.02f)) {
            fillPaint.color = if ((row + (if (col > -v * 0.1f) 1 else 0)) % 2 == 0) Color.argb(alpha, 147, 197, 253) else Color.argb(alpha, 254, 240, 138)
            canvas.drawRect(col, wy, col + v * 0.18f, wy + v * 0.16f, fillPaint)
            canvas.drawRect(col, wy, col + v * 0.18f, wy + v * 0.16f, detailPaint)
            // Balcony rail
            fillPaint.color = Color.argb(alpha, 71, 85, 105)
            canvas.drawRect(col - v * 0.02f, wy + v * 0.14f, col + v * 0.20f, wy + v * 0.20f, fillPaint)
          }
        }
        // Ground entrance gate
        fillPaint.color = Color.argb(alpha, 51, 65, 85)
        canvas.drawRoundRect(RectF(-v * 0.28f, -v * 0.28f, v * 0.02f, -v * 0.04f), 6f, 6f, fillPaint)
      }

      PropCategory.BUILDING_GLASS_TOWER -> {
        val v = s * 1.95f
        val glass = PropAndVehicleRenderer.applyTint(Color.rgb(56, 189, 248), tint, alpha)
        val frame = PropAndVehicleRenderer.applyTint(Color.rgb(30, 58, 138), tint, alpha)
        // Spire antenna
        canvas.drawLine(0f, -v * 1.56f, 0f, -v * 1.36f, strokePaint)
        fillPaint.color = Color.argb(alpha, 239, 68, 68)
        canvas.drawCircle(0f, -v * 1.56f, v * 0.03f, fillPaint)
        if (front) {
          fillPaint.color = glass
          canvas.drawRect(-v * 0.44f, -v * 1.36f, v * 0.44f, -v * 0.04f, fillPaint)
          canvas.drawRect(-v * 0.44f, -v * 1.36f, v * 0.44f, -v * 0.04f, strokePaint)
        } else {
          fillPaint.color = glass
          canvas.drawRect(-v * 0.48f, -v * 1.36f, v * 0.16f, -v * 0.04f, fillPaint)
          canvas.drawRect(-v * 0.48f, -v * 1.36f, v * 0.16f, -v * 0.04f, strokePaint)
          fillPaint.color = frame
          canvas.drawRect(v * 0.16f, -v * 1.30f, v * 0.48f, -v * 0.04f, fillPaint)
          canvas.drawRect(v * 0.16f, -v * 1.30f, v * 0.48f, -v * 0.04f, strokePaint)
        }
        // Glass curtain grid bands
        fillPaint.color = frame
        for (gy in 1..5) {
          val yPos = -v * (0.14f + gy * 0.21f)
          canvas.drawLine(-v * 0.44f, yPos, if (front) v * 0.44f else v * 0.16f, yPos, detailPaint)
        }
        // Lobby glass arch
        fillPaint.color = Color.argb(alpha, 224, 242, 254)
        canvas.drawRoundRect(RectF(-v * 0.24f, -v * 0.26f, v * 0.04f, -v * 0.04f), 8f, 8f, fillPaint)
        canvas.drawRoundRect(RectF(-v * 0.24f, -v * 0.26f, v * 0.04f, -v * 0.04f), 8f, 8f, detailPaint)
      }

      PropCategory.BUILDING_MARKET_SHOP -> {
        val v = s * 1.92f
        val upperWall = PropAndVehicleRenderer.applyTint(Color.rgb(254, 240, 138), tint, alpha)
        val shopWall = PropAndVehicleRenderer.applyTint(Color.rgb(226, 232, 240), tint, alpha)
        val awningCol = PropAndVehicleRenderer.applyTint(Color.rgb(220, 38, 38), tint, alpha)
        val wL = if (front) -v * 0.64f else -v * 0.68f
        val wR = if (front) v * 0.64f else v * 0.60f
        // Ground shop + 2nd floor flat
        fillPaint.color = shopWall
        canvas.drawRect(wL, -v * 0.56f, wR, -v * 0.04f, fillPaint)
        canvas.drawRect(wL, -v * 0.56f, wR, -v * 0.04f, strokePaint)
        fillPaint.color = upperWall
        canvas.drawRect(wL, -v * 1.04f, wR, -v * 0.56f, fillPaint)
        canvas.drawRect(wL, -v * 1.04f, wR, -v * 0.56f, strokePaint)
        // Shop signboard
        fillPaint.color = Color.argb(alpha, 37, 99, 235)
        canvas.drawRoundRect(RectF(wL + v * 0.06f, -v * 0.66f, wR - v * 0.06f, -v * 0.50f), 4f, 4f, fillPaint)
        canvas.drawRoundRect(RectF(wL + v * 0.06f, -v * 0.66f, wR - v * 0.06f, -v * 0.50f), 4f, 4f, detailPaint)
        // Striped shop awning
        fillPaint.color = awningCol
        val awning = Path().apply {
          moveTo(wL, -v * 0.50f); lineTo(wR, -v * 0.50f)
          lineTo(wR + v * 0.08f, -v * 0.36f); lineTo(wL - v * 0.08f, -v * 0.36f); close()
        }
        canvas.drawPath(awning, fillPaint); canvas.drawPath(awning, strokePaint)
        // Open shop shutter / glass window + upstairs windows
        fillPaint.color = Color.argb(alpha, 147, 197, 253)
        canvas.drawRect(wL + v * 0.14f, -v * 0.34f, wR - v * 0.14f, -v * 0.04f, fillPaint)
        canvas.drawRect(wL + v * 0.14f, -v * 0.34f, wR - v * 0.14f, -v * 0.04f, detailPaint)
        canvas.drawRect(wL + v * 0.16f, -v * 0.90f, wL + v * 0.42f, -v * 0.72f, fillPaint)
        canvas.drawRect(wR - v * 0.42f, -v * 0.90f, wR - v * 0.16f, -v * 0.72f, fillPaint)
      }

      PropCategory.BUILDING_SKYSCRAPER -> {
        val v = s * 1.95f
        val baseCol = PropAndVehicleRenderer.applyTint(Color.rgb(51, 65, 85), tint, alpha)
        val topCol = PropAndVehicleRenderer.applyTint(Color.rgb(71, 85, 105), tint, alpha)
        // Stepped silhouette (wide base, narrower upper tower, spire)
        canvas.drawLine(0f, -v * 1.60f, 0f, -v * 1.40f, strokePaint)
        fillPaint.color = topCol
        canvas.drawRect(-v * 0.32f, -v * 1.40f, v * 0.32f, -v * 0.92f, fillPaint)
        canvas.drawRect(-v * 0.32f, -v * 1.40f, v * 0.32f, -v * 0.92f, strokePaint)
        fillPaint.color = baseCol
        canvas.drawRect(-v * 0.50f, -v * 0.94f, v * 0.50f, -v * 0.04f, fillPaint)
        canvas.drawRect(-v * 0.50f, -v * 0.94f, v * 0.50f, -v * 0.04f, strokePaint)
        // Lit yellow & cyan city windows
        for (ry in 0..4) {
          val y = -v * (1.28f - ry * 0.22f)
          val cols = if (ry <= 1) listOf(-v * 0.18f, v * 0.04f) else listOf(-v * 0.36f, -v * 0.12f, v * 0.12f)
          for (cx in cols) {
            fillPaint.color = if ((ry + cols.indexOf(cx)) % 2 == 0) Color.argb(alpha, 250, 204, 21) else Color.argb(alpha, 125, 211, 252)
            canvas.drawRect(cx, y, cx + v * 0.14f, y + v * 0.12f, fillPaint)
          }
        }
        fillPaint.color = Color.argb(alpha, 226, 232, 240)
        canvas.drawRect(-v * 0.16f, -v * 0.22f, v * 0.16f, -v * 0.04f, fillPaint)
      }

      PropCategory.BUILDING_SCHOOL_HOSPITAL -> {
        val v = s * 1.95f
        val wall = PropAndVehicleRenderer.applyTint(Color.rgb(248, 250, 252), tint, alpha)
        val wing = PropAndVehicleRenderer.applyTint(Color.rgb(254, 226, 226), tint, alpha)
        val roof = PropAndVehicleRenderer.applyTint(Color.rgb(220, 38, 38), tint, alpha)
        // Side wings + tall center portico
        fillPaint.color = wing
        canvas.drawRect(-v * 0.74f, -v * 0.78f, v * 0.74f, -v * 0.04f, fillPaint)
        canvas.drawRect(-v * 0.74f, -v * 0.78f, v * 0.74f, -v * 0.04f, strokePaint)
        fillPaint.color = wall
        canvas.drawRect(-v * 0.34f, -v * 1.06f, v * 0.34f, -v * 0.04f, fillPaint)
        canvas.drawRect(-v * 0.34f, -v * 1.06f, v * 0.34f, -v * 0.04f, strokePaint)
        // Central triangular gable + clock/crest circle
        fillPaint.color = roof
        val gable = Path().apply {
          moveTo(-v * 0.40f, -v * 1.04f); lineTo(0f, -v * 1.32f); lineTo(v * 0.40f, -v * 1.04f); close()
        }
        canvas.drawPath(gable, fillPaint); canvas.drawPath(gable, strokePaint)
        fillPaint.color = Color.argb(alpha, 254, 240, 138)
        canvas.drawCircle(0f, -v * 0.92f, v * 0.10f, fillPaint)
        canvas.drawCircle(0f, -v * 0.92f, v * 0.10f, detailPaint)
        // Main double doorway + wing windows
        fillPaint.color = Color.argb(alpha, 120, 53, 15)
        canvas.drawRoundRect(RectF(-v * 0.14f, -v * 0.42f, v * 0.14f, -v * 0.04f), 6f, 6f, fillPaint)
        fillPaint.color = Color.argb(alpha, 147, 197, 253)
        canvas.drawRect(-v * 0.62f, -v * 0.62f, -v * 0.42f, -v * 0.38f, fillPaint)
        canvas.drawRect(-v * 0.62f, -v * 0.62f, -v * 0.42f, -v * 0.38f, detailPaint)
        canvas.drawRect(v * 0.42f, -v * 0.62f, v * 0.62f, -v * 0.38f, fillPaint)
        canvas.drawRect(v * 0.42f, -v * 0.62f, v * 0.62f, -v * 0.38f, detailPaint)
      }

      else -> Unit
    }
  }
}
