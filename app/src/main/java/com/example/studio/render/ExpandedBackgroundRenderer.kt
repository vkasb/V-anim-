package com.example.studio.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.studio.model.BackgroundPreset

/**
 * Renders the +30 expanded cartoon backgrounds (doubling Scenes 30 -> 60) with bold dark ink
 * outlines, textured bark/foliage, puffy outlined clouds, grass tufts, and sunlit comic cel-shading.
 */
object ExpandedBackgroundRenderer {

  private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeCap = Paint.Cap.ROUND
    strokeJoin = Paint.Join.ROUND
  }
  private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.FILL
    textAlign = Paint.Align.CENTER
  }

  private fun drawOutlinedRect(canvas: Canvas, rect: RectF, colorInt: Int, alpha: Int) {
    fillPaint.color = colorInt
    fillPaint.alpha = alpha
    canvas.drawRect(rect, fillPaint)
    canvas.drawRect(rect, strokePaint)
  }

  private fun drawOutlinedRoundRect(canvas: Canvas, rect: RectF, radius: Float, colorInt: Int, alpha: Int) {
    fillPaint.color = colorInt
    fillPaint.alpha = alpha
    canvas.drawRoundRect(rect, radius, radius, fillPaint)
    canvas.drawRoundRect(rect, radius, radius, strokePaint)
  }

  fun drawExtraBackground(
    canvas: Canvas,
    w: Float,
    h: Float,
    preset: BackgroundPreset,
    alpha: Int,
  ) {
    fillPaint.shader = null
    fillPaint.colorFilter = null
    fillPaint.alpha = alpha
    strokePaint.shader = null
    strokePaint.colorFilter = null
    strokePaint.color = Color.argb(alpha, 18, 20, 28)
    strokePaint.strokeWidth = (h * 0.0052f).coerceIn(1.8f, 4.2f)

    when (preset) {
      // ======== +5 GAON (total 10) ========
      BackgroundPreset.GAON_BAGICHA -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.64f, "#38BDF8", "#E0F2FE")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        fillPaint.color = Color.argb(alpha, 134, 239, 172)
        canvas.drawOval(RectF(-w * 0.1f, h * 0.48f, w * 0.65f, h * 0.78f), fillPaint)
        canvas.drawOval(RectF(-w * 0.1f, h * 0.48f, w * 0.65f, h * 0.78f), strokePaint)
        fillPaint.color = Color.argb(alpha, 74, 222, 128)
        canvas.drawOval(RectF(w * 0.40f, h * 0.46f, w * 1.1f, h * 0.80f), fillPaint)
        canvas.drawOval(RectF(w * 0.40f, h * 0.46f, w * 1.1f, h * 0.80f), strokePaint)
        drawOutlinedRect(canvas, RectF(0f, h * 0.64f, w, h), Color.parseColor("#65A30D"), alpha)
        StudioStageRenderer.drawTree(canvas, w * 0.22f, h * 0.66f, h * 1.05f, alpha, "#16A34A")
        StudioStageRenderer.drawTree(canvas, w * 0.78f, h * 0.68f, h * 1.12f, alpha, "#15803D")
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        for (i in 0..4) {
          canvas.drawCircle(w * (0.16f + i * 0.03f), h * (0.34f + (i % 2) * 0.05f), h * 0.016f, fillPaint)
          canvas.drawCircle(w * (0.16f + i * 0.03f), h * (0.34f + (i % 2) * 0.05f), h * 0.016f, strokePaint)
          canvas.drawCircle(w * (0.72f + i * 0.03f), h * (0.32f + (i % 2) * 0.05f), h * 0.016f, fillPaint)
          canvas.drawCircle(w * (0.72f + i * 0.03f), h * (0.32f + (i % 2) * 0.05f), h * 0.016f, strokePaint)
        }
        StudioStageRenderer.drawCartoonBushes(canvas, w, h * 0.65f, alpha)
        StudioStageRenderer.drawGrassTufts(canvas, w, h * 0.72f, alpha)
      }

      BackgroundPreset.GAON_NAHAR -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.62f, "#0EA5E9", "#BAE6FD")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.62f, w, h), Color.parseColor("#65A30D"), alpha)
        val canal = Path().apply {
          moveTo(w * 0.36f, h * 0.62f); lineTo(w * 0.64f, h * 0.62f)
          lineTo(w * 0.96f, h); lineTo(w * 0.16f, h); close()
        }
        fillPaint.color = Color.argb(alpha, 14, 165, 233)
        canvas.drawPath(canal, fillPaint); canvas.drawPath(canal, strokePaint)
        StudioStageRenderer.drawCartoonBushes(canvas, w, h * 0.63f, alpha)
        StudioStageRenderer.drawTree(canvas, w * 0.15f, h * 0.64f, h * 0.95f, alpha, "#15803D")
        StudioStageRenderer.drawTree(canvas, w * 0.85f, h * 0.64f, h * 0.90f, alpha, "#16A34A")
        StudioStageRenderer.drawGrassTufts(canvas, w, h * 0.72f, alpha)
      }

      BackgroundPreset.GAON_PANCHAYAT -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.64f, "#38BDF8", "#FEF3C7")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        drawOutlinedRect(canvas, RectF(w * 0.18f, h * 0.34f, w * 0.72f, h * 0.68f), Color.parseColor("#FEF08A"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.16f, h * 0.28f, w * 0.74f, h * 0.35f), Color.parseColor("#DC2626"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.40f, h * 0.46f, w * 0.50f, h * 0.68f), Color.parseColor("#78350F"), alpha)
        textPaint.color = Color.argb(alpha, 255, 255, 255)
        textPaint.textSize = h * 0.042f
        canvas.drawText("GRAM PANCHAYAT", w * 0.45f, h * 0.33f, textPaint)
        StudioStageRenderer.drawTree(canvas, w * 0.86f, h * 0.68f, h, alpha, "#15803D")
        drawOutlinedRect(canvas, RectF(0f, h * 0.68f, w, h), Color.parseColor("#B48250"), alpha)
        StudioStageRenderer.drawGrassTufts(canvas, w, h * 0.72f, alpha)
      }

      BackgroundPreset.GAON_HAVELI -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.64f, "#F97316", "#FEF08A")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        drawOutlinedRect(canvas, RectF(w * 0.16f, h * 0.28f, w * 0.84f, h * 0.70f), Color.parseColor("#FED7AA"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.14f, h * 0.24f, w * 0.86f, h * 0.29f), Color.parseColor("#EA580C"), alpha)
        fillPaint.color = Color.argb(alpha, 146, 64, 14)
        canvas.drawArc(RectF(w * 0.42f, h * 0.44f, w * 0.58f, h * 0.72f), 180f, 180f, true, fillPaint)
        canvas.drawArc(RectF(w * 0.42f, h * 0.44f, w * 0.58f, h * 0.72f), 180f, 180f, false, strokePaint)
        drawOutlinedRect(canvas, RectF(w * 0.42f, h * 0.54f, w * 0.58f, h * 0.70f), Color.parseColor("#78350F"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.70f, w, h), Color.parseColor("#D97706"), alpha)
      }

      BackgroundPreset.GAON_CHAI_STALL -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.66f, "#38BDF8", "#E0F2FE")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        // Wooden tea stall + striped awning + serving counter + brass kettle
        drawOutlinedRect(canvas, RectF(w * 0.12f, h * 0.34f, w * 0.56f, h * 0.70f), Color.parseColor("#92400E"), alpha)
        drawOutlinedRoundRect(canvas, RectF(w * 0.10f, h * 0.25f, w * 0.58f, h * 0.36f), 8f, Color.parseColor("#EA580C"), alpha)
        fillPaint.color = Color.argb(alpha, 255, 255, 255)
        for (i in 0..3) {
          canvas.drawRect(w * (0.14f + i * 0.11f), h * 0.255f, w * (0.18f + i * 0.11f), h * 0.355f, fillPaint)
        }
        drawOutlinedRect(canvas, RectF(w * 0.14f, h * 0.54f, w * 0.54f, h * 0.70f), Color.parseColor("#78350F"), alpha)
        // Brass tea kettle & kulhad cups on counter
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawCircle(w * 0.26f, h * 0.50f, h * 0.036f, fillPaint)
        canvas.drawCircle(w * 0.26f, h * 0.50f, h * 0.036f, strokePaint)
        drawOutlinedRect(canvas, RectF(w * 0.36f, h * 0.49f, w * 0.39f, h * 0.54f), Color.parseColor("#F8FAFC"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.41f, h * 0.49f, w * 0.44f, h * 0.54f), Color.parseColor("#F8FAFC"), alpha)
        textPaint.color = Color.argb(alpha, 15, 23, 42)
        textPaint.textSize = h * 0.042f
        canvas.drawText("CHAI SAMOSA", w * 0.34f, h * 0.44f, textPaint)
        StudioStageRenderer.drawTree(canvas, w * 0.84f, h * 0.70f, h * 1.05f, alpha, "#16A34A")
        drawOutlinedRect(canvas, RectF(0f, h * 0.70f, w, h), Color.parseColor("#926E4B"), alpha)
        StudioStageRenderer.drawGrassTufts(canvas, w, h * 0.73f, alpha)
      }

      // ======== +5 SHAHAR (total 10) ========
      BackgroundPreset.PARK_PICNIC_TREE -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.56f, "#38BDF8", "#E0F2FE")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        fillPaint.color = Color.argb(alpha, 187, 247, 208)
        canvas.drawRect(0f, h * 0.44f, w, h * 0.58f, fillPaint)
        StudioStageRenderer.drawTree(canvas, w * 0.18f, h * 0.54f, h * 0.75f, alpha, "#84CC16")
        StudioStageRenderer.drawTree(canvas, w * 0.86f, h * 0.55f, h * 0.68f, alpha, "#65A30D")
        StudioStageRenderer.drawParkFence(canvas, w, h * 0.53f, alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.56f, w, h * 0.64f), Color.parseColor("#F5F0E0"), alpha)
        fillPaint.color = Color.argb(alpha, 101, 163, 13)
        canvas.drawRect(0f, h * 0.64f, w, h, fillPaint)
        canvas.drawLine(0f, h * 0.64f, w, h * 0.64f, strokePaint)
        StudioStageRenderer.drawCartoonBushes(canvas, w, h * 0.66f, alpha)
        StudioStageRenderer.drawTexturedHeroTree(canvas, w * 0.64f, h * 0.72f, w, h, alpha)
        StudioStageRenderer.drawGrassTufts(canvas, w, h * 0.78f, alpha)
      }

      BackgroundPreset.CITY_MALL_PLAZA -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.64f, "#0284C7", "#BAE6FD")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        drawOutlinedRect(canvas, RectF(w * 0.14f, h * 0.18f, w * 0.86f, h * 0.68f), Color.parseColor("#E2E8F0"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.20f, h * 0.34f, w * 0.80f, h * 0.66f), Color.parseColor("#38BDF8"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.28f, h * 0.20f, w * 0.72f, h * 0.29f), Color.parseColor("#EC4899"), alpha)
        textPaint.color = Color.argb(alpha, 255, 255, 255)
        textPaint.textSize = h * 0.045f
        canvas.drawText("CITY GRAND MALL", w * 0.50f, h * 0.26f, textPaint)
        drawOutlinedRect(canvas, RectF(0f, h * 0.68f, w, h), Color.parseColor("#94A3B8"), alpha)
      }

      BackgroundPreset.CITY_METRO_STATION -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.62f, "#0EA5E9", "#E0F2FE")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.32f, w, h * 0.44f), Color.parseColor("#64748B"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.18f, h * 0.44f, w * 0.24f, h * 0.68f), Color.parseColor("#475569"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.76f, h * 0.44f, w * 0.82f, h * 0.68f), Color.parseColor("#475569"), alpha)
        drawOutlinedRoundRect(canvas, RectF(w * 0.12f, h * 0.20f, w * 0.88f, h * 0.33f), 14f, Color.parseColor("#F8FAFC"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.12f, h * 0.28f, w * 0.88f, h * 0.31f), Color.parseColor("#2563EB"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.68f, w, h), Color.parseColor("#334155"), alpha)
      }

      BackgroundPreset.CITY_CAFE_STREET -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.64f, "#FB923C", "#FEF3C7")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        drawOutlinedRect(canvas, RectF(w * 0.10f, h * 0.24f, w * 0.56f, h * 0.68f), Color.parseColor("#FDE68A"), alpha)
        drawOutlinedRoundRect(canvas, RectF(w * 0.08f, h * 0.32f, w * 0.58f, h * 0.42f), 8f, Color.parseColor("#DC2626"), alpha)
        fillPaint.color = Color.argb(alpha, 255, 255, 255)
        for (i in 0..3) {
          canvas.drawRect(w * (0.12f + i * 0.11f), h * 0.325f, w * (0.16f + i * 0.11f), h * 0.415f, fillPaint)
        }
        fillPaint.color = Color.argb(alpha, 146, 64, 14)
        canvas.drawCircle(w * 0.74f, h * 0.60f, h * 0.055f, fillPaint)
        canvas.drawCircle(w * 0.74f, h * 0.60f, h * 0.055f, strokePaint)
        drawOutlinedRect(canvas, RectF(0f, h * 0.68f, w, h), Color.parseColor("#64748B"), alpha)
      }

      BackgroundPreset.CITY_NIGHT_BRIDGE -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.66f, "#020617", "#1E293B")
        fillPaint.color = Color.argb(alpha, 254, 240, 138)
        canvas.drawCircle(w * 0.80f, h * 0.18f, h * 0.06f, fillPaint)
        drawOutlinedRect(canvas, RectF(w * 0.24f, h * 0.22f, w * 0.28f, h * 0.66f), Color.parseColor("#EA580C"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.72f, h * 0.22f, w * 0.76f, h * 0.66f), Color.parseColor("#EA580C"), alpha)
        strokePaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawLine(0f, h * 0.46f, w * 0.26f, h * 0.24f, strokePaint)
        canvas.drawLine(w * 0.26f, h * 0.24f, w * 0.74f, h * 0.24f, strokePaint)
        canvas.drawLine(w * 0.74f, h * 0.24f, w, h * 0.46f, strokePaint)
        strokePaint.color = Color.argb(alpha, 18, 20, 28)
        drawOutlinedRect(canvas, RectF(0f, h * 0.66f, w, h), Color.parseColor("#0F172A"), alpha)
      }

      // ======== +6 NATURE (total 12) ========
      BackgroundPreset.SNOW_GLACIER -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.62f, "#0284C7", "#E0F2FE")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        val p1 = Path().apply { moveTo(0f, h * 0.62f); lineTo(w * 0.28f, h * 0.16f); lineTo(w * 0.58f, h * 0.62f); close() }
        val p2 = Path().apply { moveTo(w * 0.42f, h * 0.62f); lineTo(w * 0.76f, h * 0.14f); lineTo(w * 1.04f, h * 0.62f); close() }
        fillPaint.color = Color.argb(alpha, 248, 250, 252)
        canvas.drawPath(p1, fillPaint); canvas.drawPath(p1, strokePaint)
        canvas.drawPath(p2, fillPaint); canvas.drawPath(p2, strokePaint)
        drawOutlinedRect(canvas, RectF(0f, h * 0.62f, w, h), Color.parseColor("#E0F2FE"), alpha)
      }

      BackgroundPreset.BEACH_OCEAN -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.56f, "#0EA5E9", "#BAE6FD")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        fillPaint.color = Color.argb(alpha, 253, 224, 71)
        canvas.drawCircle(w * 0.78f, h * 0.18f, h * 0.07f, fillPaint)
        canvas.drawCircle(w * 0.78f, h * 0.18f, h * 0.07f, strokePaint)
        drawOutlinedRect(canvas, RectF(0f, h * 0.56f, w, h * 0.72f), Color.parseColor("#0284C7"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.72f, w, h), Color.parseColor("#FDE68A"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.14f, h * 0.34f, w * 0.17f, h * 0.74f), Color.parseColor("#92400E"), alpha)
        fillPaint.color = Color.argb(alpha, 22, 163, 74)
        canvas.drawOval(RectF(w * 0.05f, h * 0.28f, w * 0.26f, h * 0.38f), fillPaint)
        canvas.drawOval(RectF(w * 0.05f, h * 0.28f, w * 0.26f, h * 0.38f), strokePaint)
      }

      BackgroundPreset.WATERFALL_FOREST -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.60f, "#0284C7", "#A7F3D0")
        drawOutlinedRect(canvas, RectF(w * 0.24f, h * 0.18f, w * 0.76f, h * 0.68f), Color.parseColor("#475569"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.42f, h * 0.20f, w * 0.58f, h * 0.78f), Color.parseColor("#38BDF8"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.68f, w, h), Color.parseColor("#16A34A"), alpha)
        StudioStageRenderer.drawCartoonBushes(canvas, w, h * 0.69f, alpha)
        StudioStageRenderer.drawTree(canvas, w * 0.14f, h * 0.70f, h, alpha, "#14532D")
        StudioStageRenderer.drawTree(canvas, w * 0.86f, h * 0.70f, h, alpha, "#15803D")
        StudioStageRenderer.drawGrassTufts(canvas, w, h * 0.74f, alpha)
      }

      BackgroundPreset.CAVE_GUPHA -> {
        fillPaint.color = Color.argb(alpha, 41, 37, 36)
        canvas.drawRect(0f, 0f, w, h, fillPaint)
        fillPaint.color = Color.argb(alpha, 12, 10, 9)
        canvas.drawOval(RectF(w * 0.18f, h * 0.14f, w * 0.82f, h * 0.84f), fillPaint)
        canvas.drawOval(RectF(w * 0.18f, h * 0.14f, w * 0.82f, h * 0.84f), strokePaint)
        drawOutlinedRect(canvas, RectF(0f, h * 0.70f, w, h), Color.parseColor("#57534E"), alpha)
      }

      BackgroundPreset.SUNSET_MEADOW -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.64f, "#7C3AED", "#F97316")
        fillPaint.color = Color.argb(alpha, 253, 224, 71)
        canvas.drawCircle(w * 0.50f, h * 0.56f, h * 0.10f, fillPaint)
        canvas.drawCircle(w * 0.50f, h * 0.56f, h * 0.10f, strokePaint)
        drawOutlinedRect(canvas, RectF(0f, h * 0.64f, w, h), Color.parseColor("#166534"), alpha)
        StudioStageRenderer.drawCartoonBushes(canvas, w, h * 0.65f, alpha)
        StudioStageRenderer.drawTree(canvas, w * 0.16f, h * 0.66f, h, alpha, "#14532D")
        StudioStageRenderer.drawGrassTufts(canvas, w, h * 0.72f, alpha)
      }

      BackgroundPreset.AUTUMN_WOODS -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.64f, "#F59E0B", "#FEF3C7")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.64f, w, h), Color.parseColor("#B45309"), alpha)
        StudioStageRenderer.drawTree(canvas, w * 0.20f, h * 0.66f, h, alpha, "#EA580C")
        StudioStageRenderer.drawTree(canvas, w * 0.80f, h * 0.66f, h, alpha, "#D97706")
        StudioStageRenderer.drawGrassTufts(canvas, w, h * 0.72f, alpha, "#92400E", "#F59E0B")
      }

      // ======== +7 CAMP / PUBLIC (total 12) ========
      BackgroundPreset.CIRCUS_TENT -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.64f, "#1E3A8A", "#60A5FA")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        val tent = Path().apply { moveTo(w * 0.14f, h * 0.66f); lineTo(w * 0.50f, h * 0.16f); lineTo(w * 0.86f, h * 0.66f); close() }
        fillPaint.color = Color.argb(alpha, 220, 38, 38)
        canvas.drawPath(tent, fillPaint); canvas.drawPath(tent, strokePaint)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        val stripe = Path().apply { moveTo(w * 0.36f, h * 0.66f); lineTo(w * 0.50f, h * 0.16f); lineTo(w * 0.64f, h * 0.66f); close() }
        canvas.drawPath(stripe, fillPaint); canvas.drawPath(stripe, strokePaint)
        drawOutlinedRect(canvas, RectF(0f, h * 0.66f, w, h), Color.parseColor("#FEF08A"), alpha)
      }

      BackgroundPreset.STADIUM_CRICKET -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.58f, "#0284C7", "#BAE6FD")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        fillPaint.color = Color.argb(alpha, 100, 116, 139)
        canvas.drawArc(RectF(w * 0.04f, h * 0.34f, w * 0.96f, h * 0.82f), 180f, 180f, true, fillPaint)
        canvas.drawArc(RectF(w * 0.04f, h * 0.34f, w * 0.96f, h * 0.82f), 180f, 180f, false, strokePaint)
        drawOutlinedRect(canvas, RectF(0f, h * 0.60f, w, h), Color.parseColor("#16A34A"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.38f, h * 0.72f, w * 0.62f, h * 0.94f), Color.parseColor("#D9B382"), alpha)
      }

      BackgroundPreset.BANK_COUNTER -> {
        fillPaint.color = Color.argb(alpha, 226, 232, 240)
        canvas.drawRect(0f, 0f, w, h * 0.74f, fillPaint)
        drawOutlinedRect(canvas, RectF(w * 0.16f, h * 0.12f, w * 0.84f, h * 0.24f), Color.parseColor("#1E40AF"), alpha)
        textPaint.color = Color.argb(alpha, 255, 255, 255)
        textPaint.textSize = h * 0.05f
        canvas.drawText("BANK COUNTER", w * 0.50f, h * 0.20f, textPaint)
        drawOutlinedRect(canvas, RectF(w * 0.10f, h * 0.56f, w * 0.90f, h * 0.74f), Color.parseColor("#92400E"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.74f, w, h), Color.parseColor("#94A3B8"), alpha)
      }

      BackgroundPreset.FIRE_STATION -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.64f, "#38BDF8", "#E0F2FE")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        drawOutlinedRect(canvas, RectF(w * 0.16f, h * 0.22f, w * 0.84f, h * 0.68f), Color.parseColor("#DC2626"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.32f, h * 0.40f, w * 0.68f, h * 0.68f), Color.parseColor("#CBD5E1"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.68f, w, h), Color.parseColor("#475569"), alpha)
      }

      BackgroundPreset.POST_OFFICE -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.64f, "#38BDF8", "#FEF3C7")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        drawOutlinedRect(canvas, RectF(w * 0.18f, h * 0.24f, w * 0.82f, h * 0.68f), Color.parseColor("#FEF08A"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.16f, h * 0.18f, w * 0.84f, h * 0.27f), Color.parseColor("#DC2626"), alpha)
        textPaint.color = Color.argb(alpha, 255, 255, 255)
        textPaint.textSize = h * 0.044f
        canvas.drawText("POST OFFICE", w * 0.50f, h * 0.245f, textPaint)
        drawOutlinedRect(canvas, RectF(0f, h * 0.68f, w, h), Color.parseColor("#94A3B8"), alpha)
      }

      BackgroundPreset.MASJID_COURTYARD -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.64f, "#0EA5E9", "#E0F2FE")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        drawOutlinedRect(canvas, RectF(w * 0.24f, h * 0.40f, w * 0.76f, h * 0.70f), Color.parseColor("#F8FAFC"), alpha)
        fillPaint.color = Color.argb(alpha, 16, 185, 129)
        canvas.drawArc(RectF(w * 0.36f, h * 0.18f, w * 0.64f, h * 0.44f), 180f, 180f, true, fillPaint)
        canvas.drawArc(RectF(w * 0.36f, h * 0.18f, w * 0.64f, h * 0.44f), 180f, 180f, false, strokePaint)
        drawOutlinedRect(canvas, RectF(w * 0.18f, h * 0.22f, w * 0.24f, h * 0.70f), Color.parseColor("#10B981"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.76f, h * 0.22f, w * 0.82f, h * 0.70f), Color.parseColor("#10B981"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.70f, w, h), Color.parseColor("#E2E8F0"), alpha)
      }

      BackgroundPreset.HARBOR_DOCK -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.58f, "#0284C7", "#BAE6FD")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.58f, w, h * 0.74f), Color.parseColor("#0EA5E9"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.74f, w, h), Color.parseColor("#92400E"), alpha)
      }

      // ======== +3 SCHOOL / MED (total 6) ========
      BackgroundPreset.LIBRARY_HALL -> {
        fillPaint.color = Color.argb(alpha, 254, 243, 199)
        canvas.drawRect(0f, 0f, w, h * 0.74f, fillPaint)
        drawOutlinedRect(canvas, RectF(w * 0.10f, h * 0.18f, w * 0.42f, h * 0.72f), Color.parseColor("#78350F"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.58f, h * 0.18f, w * 0.90f, h * 0.72f), Color.parseColor("#78350F"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.72f, w, h), Color.parseColor("#B4783C"), alpha)
      }

      BackgroundPreset.SCIENCE_LAB -> {
        fillPaint.color = Color.argb(alpha, 224, 242, 254)
        canvas.drawRect(0f, 0f, w, h * 0.72f, fillPaint)
        drawOutlinedRect(canvas, RectF(w * 0.14f, h * 0.56f, w * 0.86f, h * 0.72f), Color.parseColor("#334155"), alpha)
        fillPaint.color = Color.argb(alpha, 34, 197, 94)
        canvas.drawCircle(w * 0.34f, h * 0.50f, h * 0.045f, fillPaint)
        canvas.drawCircle(w * 0.34f, h * 0.50f, h * 0.045f, strokePaint)
        fillPaint.color = Color.argb(alpha, 236, 72, 153)
        canvas.drawCircle(w * 0.64f, h * 0.50f, h * 0.045f, fillPaint)
        canvas.drawCircle(w * 0.64f, h * 0.50f, h * 0.045f, strokePaint)
        drawOutlinedRect(canvas, RectF(0f, h * 0.72f, w, h), Color.parseColor("#CBD5E1"), alpha)
      }

      BackgroundPreset.DENTAL_CLINIC -> {
        fillPaint.color = Color.argb(alpha, 236, 254, 255)
        canvas.drawRect(0f, 0f, w, h * 0.74f, fillPaint)
        drawOutlinedRoundRect(canvas, RectF(w * 0.34f, h * 0.46f, w * 0.66f, h * 0.70f), 16f, Color.parseColor("#06B6D4"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.74f, w, h), Color.parseColor("#CBD5E1"), alpha)
      }

      // ======== +4 HOME / TRAVEL (total 10) ========
      BackgroundPreset.KIDS_BEDROOM -> {
        fillPaint.color = Color.argb(alpha, 252, 231, 243)
        canvas.drawRect(0f, 0f, w, h * 0.72f, fillPaint)
        drawOutlinedRoundRect(canvas, RectF(w * 0.12f, h * 0.52f, w * 0.56f, h * 0.72f), 14f, Color.parseColor("#9333EA"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.72f, w, h), Color.parseColor("#FDE68A"), alpha)
      }

      BackgroundPreset.ROOFTOP_TERRACE -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.60f, "#0EA5E9", "#BAE6FD")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.58f, w, h * 0.68f), Color.parseColor("#CBD5E1"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.68f, w, h), Color.parseColor("#94A3B8"), alpha)
      }

      BackgroundPreset.GARAGE_WORKSHOP -> {
        fillPaint.color = Color.argb(alpha, 226, 232, 240)
        canvas.drawRect(0f, 0f, w, h * 0.70f, fillPaint)
        drawOutlinedRect(canvas, RectF(w * 0.22f, h * 0.24f, w * 0.78f, h * 0.70f), Color.parseColor("#64748B"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.70f, w, h), Color.parseColor("#475569"), alpha)
      }

      BackgroundPreset.PETROL_PUMP -> {
        StudioStageRenderer.drawSky(canvas, w, h * 0.64f, "#38BDF8", "#E0F2FE")
        StudioStageRenderer.drawClouds(canvas, w, h, alpha)
        drawOutlinedRect(canvas, RectF(w * 0.16f, h * 0.24f, w * 0.84f, h * 0.34f), Color.parseColor("#EA580C"), alpha)
        drawOutlinedRoundRect(canvas, RectF(w * 0.34f, h * 0.44f, w * 0.46f, h * 0.70f), 8f, Color.parseColor("#DC2626"), alpha)
        drawOutlinedRoundRect(canvas, RectF(w * 0.56f, h * 0.44f, w * 0.68f, h * 0.70f), 8f, Color.parseColor("#DC2626"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.70f, w, h), Color.parseColor("#475569"), alpha)
      }

      else -> Unit
    }
  }
}
