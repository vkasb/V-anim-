package com.example.studio.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import com.example.studio.model.BuiltInWheelStyle
import com.example.studio.model.CustomVehicleTemplate
import com.example.studio.model.CustomWheelAttachment
import com.example.studio.model.isAnimatedGifPath
import com.example.studio.rig.CustomSpriteSheetCache
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders user-created [CustomVehicleTemplate] instances with selectable built-in or custom PNG
 * wheels that automatically rotate from [wheelSpinDeg], plus an optional spinning rotor PNG.
 */
object CustomVehicleRenderer {

  private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
  private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
  private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

  /**
   * Draws [vehicle] with its bottom-center anchored at `(0, 0)` in current Canvas local space
   * (matching [PropAndVehicleRenderer] conventions).
   */
  fun drawCustomVehicle(
    canvas: Canvas,
    vehicle: CustomVehicleTemplate,
    baseUnitPx: Float,
    wheelSpinDeg: Float,
    rotorSpinDeg: Float,
    opacity: Float = 1f,
    timeMs: Long = 0L,
    highlightWheelId: String? = null,
    showGuides: Boolean = false,
  ) {
    val alphaInt = (opacity * 255f).toInt().coerceIn(0, 255)
    if (alphaInt == 0) return

    val bodyBmp = (if (isAnimatedGifPath(vehicle.bodyImagePath)) {
      AnimatedGifCache.getFrame(vehicle.bodyImagePath, timeMs)
    } else {
      CustomSpriteSheetCache.loadPartBitmap(vehicle.bodyImagePath)
    })?.takeIf { !it.isRecycled && it.width > 0 && it.height > 0 }

    val aspect = if (bodyBmp != null) {
      (bodyBmp.width.toFloat() / bodyBmp.height.toFloat()).coerceIn(0.4f, 3.2f)
    } else 1.8f
    val bodyH = (baseUnitPx * 1.45f * vehicle.bodyScale.coerceIn(0.35f, 3.0f)).coerceAtLeast(36f)
    val bodyW = bodyH * aspect
    val bodyRect = RectF(-bodyW * 0.5f, -bodyH, bodyW * 0.5f, 0f)

    // 1. Back wheels (behind vehicle body)
    vehicle.wheels.filter { !it.inFrontOfBody }.forEach { w ->
      drawSingleWheel(canvas, bodyRect, w, wheelSpinDeg * w.spinMultiplier, alphaInt, timeMs, w.id == highlightWheelId, showGuides)
    }

    // 2. Vehicle body PNG / animated GIF
    paint.alpha = alphaInt
    if (bodyBmp != null) {
      canvas.drawBitmap(bodyBmp, null, bodyRect, paint)
    } else {
      fillPaint.color = Color.argb(alphaInt, 71, 85, 105)
      canvas.drawRoundRect(bodyRect, bodyH * 0.12f, bodyH * 0.12f, fillPaint)
      strokePaint.color = Color.argb(alphaInt, 148, 163, 184)
      strokePaint.strokeWidth = 3f
      canvas.drawRoundRect(bodyRect, bodyH * 0.12f, bodyH * 0.12f, strokePaint)
    }

    // 3. Optional spinning rotor/fan PNG
    if (!vehicle.rotorImagePath.isNullOrBlank()) {
      val rotorBmp = (if (isAnimatedGifPath(vehicle.rotorImagePath)) {
        AnimatedGifCache.getFrame(vehicle.rotorImagePath, timeMs)
      } else {
        CustomSpriteSheetCache.loadPartBitmap(vehicle.rotorImagePath)
      })?.takeIf { !it.isRecycled && it.width > 0 && it.height > 0 }
      if (rotorBmp != null) {
        val rx = bodyRect.left + bodyRect.width() * vehicle.rotorXNorm
        val ry = bodyRect.top + bodyRect.height() * vehicle.rotorYNorm
        val rAspect = (rotorBmp.width.toFloat() / rotorBmp.height.coerceAtLeast(1).toFloat()).coerceIn(0.25f, 6f)
        val rH = (bodyH * vehicle.rotorScale.coerceIn(0.1f, 2.5f)).coerceAtLeast(12f)
        val rW = rH * rAspect
        canvas.save()
        canvas.translate(rx, ry)
        canvas.rotate(rotorSpinDeg * vehicle.rotorSpinSpeed)
        canvas.drawBitmap(rotorBmp, null, RectF(-rW * 0.5f, -rH * 0.5f, rW * 0.5f, rH * 0.5f), paint)
        canvas.restore()
      }
    }

    // 4. Front wheels (in front of vehicle body)
    vehicle.wheels.filter { it.inFrontOfBody }.forEach { w ->
      drawSingleWheel(canvas, bodyRect, w, wheelSpinDeg * w.spinMultiplier, alphaInt, timeMs, w.id == highlightWheelId, showGuides)
    }

    if (showGuides) {
      strokePaint.color = Color.argb(110, 56, 189, 248)
      strokePaint.strokeWidth = 2f
      canvas.drawRect(bodyRect, strokePaint)
    }
  }

  private fun drawSingleWheel(
    canvas: Canvas,
    bodyRect: RectF,
    wheel: CustomWheelAttachment,
    spinDeg: Float,
    alphaInt: Int,
    timeMs: Long,
    isHighlighted: Boolean,
    showGuides: Boolean,
  ) {
    val cx = bodyRect.left + bodyRect.width() * wheel.xNorm
    val cy = bodyRect.top + bodyRect.height() * wheel.yNorm
    val radius = (bodyRect.height() * wheel.radiusNorm.coerceIn(0.05f, 0.6f)).coerceAtLeast(8f)

    canvas.save()
    canvas.translate(cx, cy)
    canvas.rotate(spinDeg)

    val customBmp = if (wheel.style == BuiltInWheelStyle.CUSTOM_PNG && !wheel.customImagePath.isNullOrBlank()) {
      (if (isAnimatedGifPath(wheel.customImagePath)) {
        AnimatedGifCache.getFrame(wheel.customImagePath, timeMs)
      } else {
        CustomSpriteSheetCache.loadPartBitmap(wheel.customImagePath)
      })?.takeIf { !it.isRecycled && it.width > 0 && it.height > 0 }
    } else null

    if (customBmp != null) {
      paint.alpha = alphaInt
      canvas.drawBitmap(customBmp, null, RectF(-radius, -radius, radius, radius), paint)
    } else {
      drawBuiltInWheel(canvas, radius, wheel.style, alphaInt)
    }
    canvas.restore()

    if (showGuides && isHighlighted) {
      strokePaint.color = Color.argb(235, 250, 204, 21)
      strokePaint.strokeWidth = 3f
      canvas.drawCircle(cx, cy, radius + 5f, strokePaint)
      canvas.drawLine(cx - 10f, cy, cx + 10f, cy, strokePaint)
      canvas.drawLine(cx, cy - 10f, cx, cy + 10f, strokePaint)
    }
  }

  fun drawBuiltInWheel(canvas: Canvas, r: Float, style: BuiltInWheelStyle, alphaInt: Int = 255) {
    when (style) {
      BuiltInWheelStyle.BIKE_SPOKE -> {
        strokePaint.color = Color.argb(alphaInt, 24, 24, 27)
        strokePaint.strokeWidth = (r * 0.18f).coerceAtLeast(2.5f)
        canvas.drawCircle(0f, 0f, r * 0.91f, strokePaint)
        strokePaint.color = Color.argb(alphaInt, 226, 232, 240)
        strokePaint.strokeWidth = (r * 0.05f).coerceAtLeast(1.2f)
        for (i in 0 until 8) {
          val a = i * (Math.PI / 4.0)
          canvas.drawLine(0f, 0f, (cos(a) * r * 0.84f).toFloat(), (sin(a) * r * 0.84f).toFloat(), strokePaint)
        }
        fillPaint.color = Color.argb(alphaInt, 148, 163, 184)
        canvas.drawCircle(0f, 0f, r * 0.16f, fillPaint)
      }
      BuiltInWheelStyle.TRACTOR -> {
        fillPaint.color = Color.argb(alphaInt, 20, 24, 30)
        canvas.drawCircle(0f, 0f, r, fillPaint)
        // Heavy tread lugs
        for (i in 0 until 10) {
          val a = i * (Math.PI * 2.0 / 10.0)
          val lx = (cos(a) * r * 0.94f).toFloat()
          val ly = (sin(a) * r * 0.94f).toFloat()
          canvas.drawCircle(lx, ly, r * 0.12f, fillPaint)
        }
        fillPaint.color = Color.argb(alphaInt, 234, 179, 8)
        canvas.drawCircle(0f, 0f, r * 0.56f, fillPaint)
        fillPaint.color = Color.argb(alphaInt, 30, 41, 59)
        canvas.drawCircle(0f, 0f, r * 0.19f, fillPaint)
        for (i in 0 until 5) {
          val a = i * (Math.PI * 2.0 / 5.0)
          canvas.drawCircle((cos(a) * r * 0.36f).toFloat(), (sin(a) * r * 0.36f).toFloat(), r * 0.06f, fillPaint)
        }
      }
      BuiltInWheelStyle.CART_WOOD -> {
        strokePaint.color = Color.argb(alphaInt, 92, 54, 24)
        strokePaint.strokeWidth = (r * 0.22f).coerceAtLeast(3f)
        canvas.drawCircle(0f, 0f, r * 0.89f, strokePaint)
        strokePaint.color = Color.argb(alphaInt, 146, 92, 42)
        strokePaint.strokeWidth = (r * 0.10f).coerceAtLeast(2f)
        for (i in 0 until 6) {
          val a = i * (Math.PI / 3.0)
          canvas.drawLine(0f, 0f, (cos(a) * r * 0.84f).toFloat(), (sin(a) * r * 0.84f).toFloat(), strokePaint)
        }
        fillPaint.color = Color.argb(alphaInt, 71, 41, 18)
        canvas.drawCircle(0f, 0f, r * 0.22f, fillPaint)
      }
      BuiltInWheelStyle.TRUCK -> {
        fillPaint.color = Color.argb(alphaInt, 22, 26, 33)
        canvas.drawCircle(0f, 0f, r, fillPaint)
        fillPaint.color = Color.argb(alphaInt, 203, 213, 225)
        canvas.drawCircle(0f, 0f, r * 0.56f, fillPaint)
        fillPaint.color = Color.argb(alphaInt, 51, 65, 85)
        for (i in 0 until 6) {
          val a = i * (Math.PI * 2.0 / 6.0)
          canvas.drawCircle((cos(a) * r * 0.36f).toFloat(), (sin(a) * r * 0.36f).toFloat(), r * 0.08f, fillPaint)
        }
        fillPaint.color = Color.argb(alphaInt, 15, 23, 42)
        canvas.drawCircle(0f, 0f, r * 0.17f, fillPaint)
      }
      BuiltInWheelStyle.AUTO_SCOOTER -> {
        fillPaint.color = Color.argb(alphaInt, 25, 28, 36)
        canvas.drawCircle(0f, 0f, r, fillPaint)
        fillPaint.color = Color.argb(alphaInt, 226, 232, 240)
        canvas.drawCircle(0f, 0f, r * 0.48f, fillPaint)
        strokePaint.color = Color.argb(alphaInt, 51, 65, 85)
        strokePaint.strokeWidth = (r * 0.08f).coerceAtLeast(1.6f)
        for (i in 0 until 4) {
          val a = i * (Math.PI / 2.0)
          canvas.drawLine(0f, 0f, (cos(a) * r * 0.44f).toFloat(), (sin(a) * r * 0.44f).toFloat(), strokePaint)
        }
        fillPaint.color = Color.argb(alphaInt, 239, 68, 68)
        canvas.drawCircle(0f, 0f, r * 0.14f, fillPaint)
      }
      BuiltInWheelStyle.CAR, BuiltInWheelStyle.CUSTOM_PNG -> {
        PropAndVehicleRenderer.drawWheel(canvas, 0f, 0f, r, 0f, alphaInt)
      }
    }
  }
}
