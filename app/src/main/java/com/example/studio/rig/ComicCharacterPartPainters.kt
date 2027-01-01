package com.example.studio.rig

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import com.example.studio.model.BodyBuild
import com.example.studio.model.BoneId
import com.example.studio.model.CharacterArtStyle
import com.example.studio.model.CharacterOutfit
import com.example.studio.model.CharacterRigStyle
import com.example.studio.model.ClothPattern
import com.example.studio.model.FaceStyle
import com.example.studio.model.FacialExpression
import com.example.studio.model.FootwearStyle
import com.example.studio.model.HairStyle
import com.example.studio.model.HandHeldProp
import com.example.studio.model.MouthShape
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Hand-drawn 2D comic cartoon painters for seamless skinned limbs, chibi outfits,
 * dot-eye expressive faces, flowing hair, articulated fingers, and elder walking sticks.
 */
object ComicCharacterPartPainters {

  fun darken(colorInt: Int, factor: Float = 0.78f): Int {
    val a = Color.alpha(colorInt)
    val r = (Color.red(colorInt) * factor).toInt().coerceIn(0, 255)
    val g = (Color.green(colorInt) * factor).toInt().coerceIn(0, 255)
    val b = (Color.blue(colorInt) * factor).toInt().coerceIn(0, 255)
    return Color.argb(a, r, g, b)
  }

  fun lighten(colorInt: Int, factor: Float = 1.16f): Int {
    val a = Color.alpha(colorInt)
    val r = (Color.red(colorInt) * factor).toInt().coerceIn(0, 255)
    val g = (Color.green(colorInt) * factor).toInt().coerceIn(0, 255)
    val b = (Color.blue(colorInt) * factor).toInt().coerceIn(0, 255)
    return Color.argb(a, r, g, b)
  }

  /**
   * Deterministic (zero-flicker) outline painter that adapts stroke feel for hand-drawn sketch,
   * bold marker, flat vector, anime, and retro rubber-hose styles.
   */
  fun drawArtOutline(
    canvas: Canvas,
    path: Path,
    outlinePaint: Paint,
    artStyle: CharacterArtStyle,
    seed: Float = 1f,
  ) {
    if (outlinePaint.alpha == 0 || outlinePaint.strokeWidth <= 0f) return
    when (artStyle) {
      CharacterArtStyle.HAND_DRAWN_SKETCH -> {
        val primary = Paint(outlinePaint).apply {
          strokeWidth = (outlinePaint.strokeWidth * 0.92f).coerceAtLeast(1.4f)
        }
        val ghost = Paint(outlinePaint).apply {
          strokeWidth = (outlinePaint.strokeWidth * 0.56f).coerceAtLeast(0.9f)
          alpha = (outlinePaint.alpha * 0.48f).toInt().coerceIn(30, 180)
        }
        val dx = sin(seed * 12.9898f) * 1.9f
        val dy = cos(seed * 78.233f) * 1.6f
        canvas.drawPath(path, primary)
        canvas.save()
        canvas.translate(dx, dy)
        canvas.drawPath(path, ghost)
        canvas.restore()
        canvas.save()
        canvas.translate(-dx * 0.65f, dy * 0.7f)
        ghost.alpha = (outlinePaint.alpha * 0.28f).toInt().coerceIn(20, 120)
        canvas.drawPath(path, ghost)
        canvas.restore()
      }
      CharacterArtStyle.FLAT_VECTOR -> {
        val subtle = Paint(outlinePaint).apply {
          strokeWidth = (outlinePaint.strokeWidth * 0.42f).coerceAtLeast(0.8f)
          alpha = (outlinePaint.alpha * 0.26f).toInt().coerceIn(18, 95)
        }
        canvas.drawPath(path, subtle)
      }
      else -> canvas.drawPath(path, outlinePaint)
    }
  }

  /**
   * Renders a clean stick-figure limb segment with rounded caps and no joint cut-outs.
   */
  fun drawStickLimbChain(
    canvas: Canvas,
    b1: BoneWorldTransform,
    b2: BoneWorldTransform,
    strokeColor: Int,
    strokeWidth: Float,
    artStyle: CharacterArtStyle,
    outlinePaint: Paint,
  ) {
    val limbPath = Path().apply {
      moveTo(b1.startX, b1.startY)
      lineTo(b1.endX, b1.endY)
      lineTo(b2.endX, b2.endY)
    }
    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeJoin = Paint.Join.ROUND
      color = strokeColor
      this.strokeWidth = strokeWidth.coerceAtLeast(3.2f)
    }
    drawArtOutline(canvas, limbPath, p, artStyle, seed = b1.startX * 0.01f + b2.endY * 0.01f)
    if (artStyle == CharacterArtStyle.HAND_DRAWN_SKETCH) {
      val inkHint = Paint(outlinePaint).apply {
        this.strokeWidth = (strokeWidth * 0.28f).coerceAtLeast(0.9f)
        this.alpha = (outlinePaint.alpha * 0.45f).toInt()
      }
      canvas.save()
      canvas.translate(1.4f, -1.2f)
      canvas.drawPath(limbPath, inkHint)
      canvas.restore()
    }
  }

  /**
   * Merges a 2-bone limb chain (upper arm + forearm, or thigh + shin) into a single continuous
   * organic silhouette with zero cut-out joint circles at shoulders, elbows, hips, or knees.
   */
  fun drawSkinnedTwoBoneChain(
    canvas: Canvas,
    b1: BoneWorldTransform,
    b2: BoneWorldTransform,
    rRoot: Float,
    rMid: Float,
    rEnd: Float,
    upperColor: Int,
    upperShade: Int,
    lowerColor: Int,
    lowerShade: Int,
    sleeveRatioOnUpper: Float? = null,
    clothPattern: ClothPattern = ClothPattern.NONE,
    strokeRootCap: Boolean = false,
    outerShoulderRefX: Float? = null,
    outerShoulderRefY: Float? = null,
    fillPaint: Paint,
    outlinePaint: Paint,
    highlightPaint: Paint,
  ) {
    val dx1 = b1.endX - b1.startX
    val dy1 = b1.endY - b1.startY
    val len1 = hypot(dx1, dy1).coerceAtLeast(2f)
    val ux1 = dx1 / len1
    val uy1 = dy1 / len1
    val nx1 = -uy1
    val ny1 = ux1

    val dx2 = b2.endX - b2.startX
    val dy2 = b2.endY - b2.startY
    val len2 = hypot(dx2, dy2).coerceAtLeast(2f)
    val ux2 = dx2 / len2
    val uy2 = dy2 / len2
    val nx2 = -uy2
    val ny2 = ux2

    // Smooth bisector normal at joint to prevent pinched inner creases or broken outer elbows
    val bxRaw = nx1 + nx2
    val byRaw = ny1 + ny2
    val bLen = hypot(bxRaw, byRaw)
    val (jnx, jny) = if (bLen < 0.25f) {
      nx1 to ny1
    } else {
      val dot = (nx1 * nx2 + ny1 * ny2).coerceIn(-0.6f, 1f)
      val miterScale = (1f / kotlin.math.sqrt((1f + dot) * 0.5f).coerceAtLeast(0.68f)).coerceAtMost(1.38f)
      (bxRaw / bLen) * miterScale to (byRaw / bLen) * miterScale
    }

    val jx = (b1.endX + b2.startX) * 0.5f
    val jy = (b1.endY + b2.startY) * 0.5f

    val sLx = b1.startX + nx1 * rRoot
    val sLy = b1.startY + ny1 * rRoot
    val sRx = b1.startX - nx1 * rRoot
    val sRy = b1.startY - ny1 * rRoot

    val mLx = jx + jnx * rMid
    val mLy = jy + jny * rMid
    val mRx = jx - jnx * rMid
    val mRy = jy - jny * rMid

    val eLx = b2.endX + nx2 * rEnd
    val eLy = b2.endY + ny2 * rEnd
    val eRx = b2.endX - nx2 * rEnd
    val eRy = b2.endY - ny2 * rEnd

    // Mid-segment curve handles for organic comic flesh/cloth curvature
    val c1Lx = b1.startX + dx1 * 0.52f + nx1 * (rRoot + rMid) * 0.53f
    val c1Ly = b1.startY + dy1 * 0.52f + ny1 * (rRoot + rMid) * 0.53f
    val c2Lx = jx + dx2 * 0.50f + nx2 * (rMid + rEnd) * 0.52f
    val c2Ly = jy + dy2 * 0.50f + ny2 * (rMid + rEnd) * 0.52f

    val c2Rx = jx + dx2 * 0.50f - nx2 * (rMid + rEnd) * 0.52f
    val c2Ry = jy + dy2 * 0.50f - ny2 * (rMid + rEnd) * 0.52f
    val c1Rx = b1.startX + dx1 * 0.52f - nx1 * (rRoot + rMid) * 0.53f
    val c1Ry = b1.startY + dy1 * 0.52f - ny1 * (rRoot + rMid) * 0.53f

    val endAngDeg = atan2(dy2, dx2) * (180f / PI.toFloat())
    val startAngDeg = atan2(dy1, dx1) * (180f / PI.toFloat())

    val fullLimbPath = Path().apply {
      moveTo(sLx, sLy)
      quadTo(c1Lx, c1Ly, mLx, mLy)
      quadTo(c2Lx, c2Ly, eLx, eLy)
      arcTo(RectF(b2.endX - rEnd, b2.endY - rEnd, b2.endX + rEnd, b2.endY + rEnd), endAngDeg + 90f, -180f, false)
      quadTo(c2Rx, c2Ry, mRx, mRy)
      quadTo(c1Rx, c1Ry, sRx, sRy)
      arcTo(RectF(b1.startX - rRoot, b1.startY - rRoot, b1.startX + rRoot, b1.startY + rRoot), startAngDeg - 90f, -180f, false)
      close()
    }

    // 1. Base fill (skin or continuous full-sleeve/pant)
    val baseFill = if (sleeveRatioOnUpper != null) lowerColor else upperColor
    val baseShade = if (sleeveRatioOnUpper != null) lowerShade else upperShade
    fillPaint.colorFilter = null
    fillPaint.alpha = Color.alpha(baseFill)
    fillPaint.shader = LinearGradient(
      sLx, sLy, sRx, sRy, baseFill, baseShade, Shader.TileMode.CLAMP,
    )
    canvas.drawPath(fullLimbPath, fillPaint)
    fillPaint.shader = null

    // 2. If half-sleeve / knee-length shorts/skirt: clip neatly inside seamless silhouette & draw cuff line (zero joint circle!)
    if (sleeveRatioOnUpper != null && sleeveRatioOnUpper > 0.05f) {
      val splitDist = len1 * sleeveRatioOnUpper.coerceIn(0.1f, 0.98f)
      val cx = b1.startX + ux1 * splitDist
      val cy = b1.startY + uy1 * splitDist
      val cuffR = rRoot + (rMid - rRoot) * sleeveRatioOnUpper
      canvas.save()
      canvas.clipPath(fullLimbPath)
      val sleeveClip = Path().apply {
        moveTo(b1.startX + nx1 * rRoot * 2f - ux1 * rRoot * 1.5f, b1.startY + ny1 * rRoot * 2f - uy1 * rRoot * 1.5f)
        lineTo(cx + nx1 * cuffR * 1.8f, cy + ny1 * cuffR * 1.8f)
        quadTo(cx + ux1 * cuffR * 0.25f, cy + uy1 * cuffR * 0.25f, cx - nx1 * cuffR * 1.8f, cy - ny1 * cuffR * 1.8f)
        lineTo(b1.startX - nx1 * rRoot * 2f - ux1 * rRoot * 1.5f, b1.startY - ny1 * rRoot * 2f - uy1 * rRoot * 1.5f)
        close()
      }
      fillPaint.colorFilter = null
      fillPaint.alpha = Color.alpha(upperColor)
      fillPaint.shader = LinearGradient(sLx, sLy, sRx, sRy, upperColor, upperShade, Shader.TileMode.CLAMP)
      canvas.drawPath(sleeveClip, fillPaint)
      fillPaint.shader = null
      if (clothPattern != ClothPattern.NONE) {
        drawClothPatternAlongLimb(
          canvas = canvas,
          x1 = b1.startX,
          y1 = b1.startY,
          x2 = cx,
          y2 = cy,
          halfW = rRoot * 1.4f,
          baseColor = upperColor,
          pattern = clothPattern,
          strokeW = outlinePaint.strokeWidth * 0.65f,
        )
      }
      // Natural curved fabric cuff fold
      val cuffStroke = Paint(outlinePaint).apply { strokeWidth = outlinePaint.strokeWidth * 0.85f }
      val cuffCurve = Path().apply {
        moveTo(cx + nx1 * cuffR * 1.05f, cy + ny1 * cuffR * 1.05f)
        quadTo(cx + ux1 * cuffR * 0.22f, cy + uy1 * cuffR * 0.22f, cx - nx1 * cuffR * 1.05f, cy - ny1 * cuffR * 1.05f)
      }
      canvas.drawPath(cuffCurve, cuffStroke)
      canvas.restore()
    } else if (clothPattern != ClothPattern.NONE) {
      canvas.save()
      canvas.clipPath(fullLimbPath)
      drawClothPatternAlongLimb(
        canvas = canvas,
        x1 = b1.startX,
        y1 = b1.startY,
        x2 = b2.endX,
        y2 = b2.endY,
        halfW = rRoot * 1.45f,
        baseColor = upperColor,
        pattern = clothPattern,
        strokeW = outlinePaint.strokeWidth * 0.65f,
      )
      canvas.restore()
    }

    // 3. Single continuous outer ink stroke (skip root cap if shoulder blends seamlessly into shirt!)
    if (strokeRootCap) {
      canvas.drawPath(fullLimbPath, outlinePaint)
    } else {
      val openShoulderContour = Path().apply {
        moveTo(sLx, sLy)
        quadTo(c1Lx, c1Ly, mLx, mLy)
        quadTo(c2Lx, c2Ly, eLx, eLy)
        arcTo(RectF(b2.endX - rEnd, b2.endY - rEnd, b2.endX + rEnd, b2.endY + rEnd), endAngDeg + 90f, -180f, false)
        quadTo(c2Rx, c2Ry, mRx, mRy)
        quadTo(c1Rx, c1Ry, sRx, sRy)
      }
      canvas.drawPath(openShoulderContour, outlinePaint)
      if (outerShoulderRefX != null && outerShoulderRefY != null) {
        val outDx = b1.startX - outerShoulderRefX
        val outDy = b1.startY - outerShoulderRefY
        val dotNegN = (-nx1) * outDx + (-ny1) * outDy
        val capRect = RectF(b1.startX - rRoot, b1.startY - rRoot, b1.startX + rRoot, b1.startY + rRoot)
        val outerShoulderArc = Path().apply {
          if (dotNegN >= 0f) {
            arcTo(capRect, startAngDeg - 90f, -96f, true)
          } else {
            arcTo(capRect, startAngDeg + 90f, 96f, true)
          }
        }
        canvas.drawPath(outerShoulderArc, outlinePaint)
      }
    }
  }

  /**
   * Renders a single bone segment (tapered organic capsule) when its Z-order is overridden
   * independently of its parent/child neighbor bone.
   */
  fun drawSingleSkinnedBone(
    canvas: Canvas,
    b: BoneWorldTransform,
    rStart: Float,
    rEnd: Float,
    color: Int,
    shade: Int,
    sleeveRatio: Float? = null,
    sleeveBaseColor: Int = color,
    sleeveBaseShade: Int = shade,
    clothPattern: ClothPattern = ClothPattern.NONE,
    fillPaint: Paint,
    outlinePaint: Paint,
    highlightPaint: Paint,
  ) {
    val dx = b.endX - b.startX
    val dy = b.endY - b.startY
    val len = hypot(dx, dy).coerceAtLeast(2f)
    val ux = dx / len
    val uy = dy / len
    val nx = -uy
    val ny = ux
    val angDeg = atan2(dy, dx) * (180f / PI.toFloat())

    val sLx = b.startX + nx * rStart
    val sLy = b.startY + ny * rStart
    val sRx = b.startX - nx * rStart
    val sRy = b.startY - ny * rStart
    val eLx = b.endX + nx * rEnd
    val eLy = b.endY + ny * rEnd
    val eRx = b.endX - nx * rEnd
    val eRy = b.endY - ny * rEnd

    val path = Path().apply {
      moveTo(sLx, sLy)
      lineTo(eLx, eLy)
      arcTo(RectF(b.endX - rEnd, b.endY - rEnd, b.endX + rEnd, b.endY + rEnd), angDeg + 90f, -180f, false)
      lineTo(sRx, sRy)
      arcTo(RectF(b.startX - rStart, b.startY - rStart, b.startX + rStart, b.startY + rStart), angDeg - 90f, -180f, false)
      close()
    }

    val baseFill = if (sleeveRatio != null) sleeveBaseColor else color
    val baseShade = if (sleeveRatio != null) sleeveBaseShade else shade
    fillPaint.colorFilter = null
    fillPaint.alpha = Color.alpha(baseFill)
    fillPaint.shader = LinearGradient(sLx, sLy, sRx, sRy, baseFill, baseShade, Shader.TileMode.CLAMP)
    canvas.drawPath(path, fillPaint)
    fillPaint.shader = null

    if (sleeveRatio != null && sleeveRatio > 0.05f) {
      val splitDist = len * sleeveRatio.coerceIn(0.1f, 0.98f)
      val cx = b.startX + ux * splitDist
      val cy = b.startY + uy * splitDist
      val cuffR = rStart + (rEnd - rStart) * sleeveRatio
      canvas.save()
      canvas.clipPath(path)
      val sleeveClip = Path().apply {
        moveTo(b.startX + nx * rStart * 2f - ux * rStart * 1.5f, b.startY + ny * rStart * 2f - uy * rStart * 1.5f)
        lineTo(cx + nx * cuffR * 1.8f, cy + ny * cuffR * 1.8f)
        quadTo(cx + ux * cuffR * 0.25f, cy + uy * cuffR * 0.25f, cx - nx * cuffR * 1.8f, cy - ny * cuffR * 1.8f)
        lineTo(b.startX - nx * rStart * 2f - ux * rStart * 1.5f, b.startY - ny * rStart * 2f - uy * rStart * 1.5f)
        close()
      }
      fillPaint.colorFilter = null
      fillPaint.alpha = Color.alpha(color)
      fillPaint.shader = LinearGradient(sLx, sLy, sRx, sRy, color, shade, Shader.TileMode.CLAMP)
      canvas.drawPath(sleeveClip, fillPaint)
      fillPaint.shader = null
      if (clothPattern != ClothPattern.NONE) {
        drawClothPatternAlongLimb(
          canvas = canvas,
          x1 = b.startX,
          y1 = b.startY,
          x2 = cx,
          y2 = cy,
          halfW = rStart * 1.4f,
          baseColor = color,
          pattern = clothPattern,
          strokeW = outlinePaint.strokeWidth * 0.65f,
        )
      }
      canvas.restore()
    } else if (clothPattern != ClothPattern.NONE) {
      canvas.save()
      canvas.clipPath(path)
      drawClothPatternAlongLimb(
        canvas = canvas,
        x1 = b.startX,
        y1 = b.startY,
        x2 = b.endX,
        y2 = b.endY,
        halfW = rStart * 1.45f,
        baseColor = color,
        pattern = clothPattern,
        strokeW = outlinePaint.strokeWidth * 0.65f,
      )
      canvas.restore()
    }

    canvas.drawPath(path, outlinePaint)
  }

  private fun drawClothPatternAlongLimb(
    canvas: Canvas,
    x1: Float,
    y1: Float,
    x2: Float,
    y2: Float,
    halfW: Float,
    baseColor: Int,
    pattern: ClothPattern,
    strokeW: Float,
  ) {
    if (pattern == ClothPattern.NONE) return
    val ang = atan2(y2 - y1, x2 - x1) * (180f / PI.toFloat())
    val len = hypot(x2 - x1, y2 - y1)
    canvas.save()
    canvas.translate(x1, y1)
    canvas.rotate(ang)
    drawClothPatternInBounds(
      canvas = canvas,
      left = -halfW * 0.4f,
      top = -halfW * 1.25f,
      right = len + halfW * 0.4f,
      bottom = halfW * 1.25f,
      baseColor = baseColor,
      pattern = pattern,
      cellSize = (halfW * 0.60f).coerceAtLeast(6f),
      strokeW = strokeW,
      alphaInt = Color.alpha(baseColor),
    )
    canvas.restore()
  }

  fun drawClothPatternInBounds(
    canvas: Canvas,
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    baseColor: Int,
    pattern: ClothPattern,
    cellSize: Float,
    strokeW: Float,
    alphaInt: Int,
  ) {
    if (pattern == ClothPattern.NONE) return
    val step = cellSize.coerceAtLeast(6f)
    val patFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    val patLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = strokeW.coerceIn(1.1f, 3.0f)
    }
    val black = Color.argb(alphaInt, 20, 22, 28)
    val red = Color.argb(alphaInt, 220, 38, 38)
    val white = Color.argb(alphaInt, 248, 250, 252)
    val multiColors = intArrayOf(
      Color.argb(alphaInt, 239, 68, 68),
      Color.argb(alphaInt, 250, 204, 21),
      Color.argb(alphaInt, 34, 197, 94),
      Color.argb(alphaInt, 56, 189, 248),
      Color.argb(alphaInt, 168, 85, 247),
      Color.argb(alphaInt, 249, 115, 22),
    )

    when (pattern) {
      ClothPattern.NONE -> Unit
      ClothPattern.CLASSIC_CHECK -> {
        patLine.color = darken(baseColor, 0.68f)
        var x = left
        while (x <= right) {
          canvas.drawLine(x, top, x - step * 0.18f, bottom, patLine)
          x += step
        }
        var y = top
        while (y <= bottom) {
          canvas.drawLine(left, y, right, y, patLine)
          y += step
        }
      }
      ClothPattern.BLACK_RED_CHECK, ClothPattern.BLACK_WHITE_CHECK, ClothPattern.MULTICOLOR_CHECK -> {
        var row = 0
        var y = top
        while (y < bottom) {
          var col = 0
          var x = left
          while (x < right) {
            patFill.color = when (pattern) {
              ClothPattern.BLACK_RED_CHECK -> if ((row + col) % 2 == 0) black else red
              ClothPattern.BLACK_WHITE_CHECK -> if ((row + col) % 2 == 0) black else white
              else -> multiColors[(row * 2 + col) % multiColors.size]
            }
            canvas.drawRect(x, y, x + step, y + step, patFill)
            x += step
            col++
          }
          y += step
          row++
        }
        patLine.color = Color.argb((alphaInt * 0.35f).toInt(), 15, 23, 42)
        patLine.strokeWidth = (strokeW * 0.65f).coerceAtLeast(0.8f)
        var gx = left
        while (gx <= right) {
          canvas.drawLine(gx, top, gx, bottom, patLine)
          gx += step
        }
        var gy = top
        while (gy <= bottom) {
          canvas.drawLine(left, gy, right, gy, patLine)
          gy += step
        }
      }
      ClothPattern.BLACK_RED_STRIPES, ClothPattern.BLACK_WHITE_STRIPES, ClothPattern.MULTICOLOR_STRIPES -> {
        val bandH = (step * 0.68f).coerceAtLeast(4.5f)
        var idx = 0
        var y = top
        while (y < bottom) {
          patFill.color = when (pattern) {
            ClothPattern.BLACK_RED_STRIPES -> if (idx % 2 == 0) black else red
            ClothPattern.BLACK_WHITE_STRIPES -> if (idx % 2 == 0) black else white
            else -> multiColors[idx % multiColors.size]
          }
          canvas.drawRect(left, y, right, y + bandH, patFill)
          y += bandH
          idx++
        }
      }
      ClothPattern.FLORAL_PRINT -> {
        val flowerStep = (step * 1.45f).coerceAtLeast(10f)
        var row = 0
        var y = top + flowerStep * 0.45f
        while (y <= bottom) {
          var col = 0
          var x = left + if (row % 2 == 1) flowerStep * 0.5f else 0f
          while (x <= right) {
            val petalCol = when ((row + col) % 3) {
              0 -> Color.argb(alphaInt, 244, 114, 182)
              1 -> Color.argb(alphaInt, 251, 146, 60)
              else -> Color.argb(alphaInt, 56, 189, 248)
            }
            val pr = flowerStep * 0.16f
            val dist = flowerStep * 0.21f
            // Small green leaf beside flower
            patFill.color = Color.argb(alphaInt, 34, 197, 94)
            canvas.drawOval(RectF(x + dist * 0.5f, y + dist * 0.35f, x + dist * 1.45f, y + dist * 0.95f), patFill)
            // 5 petals
            patFill.color = petalCol
            for (p in 0 until 5) {
              val pa = (p / 5f) * 2f * PI.toFloat()
              canvas.drawCircle(x + cos(pa) * dist, y + sin(pa) * dist, pr, patFill)
            }
            // Golden flower center
            patFill.color = Color.argb(alphaInt, 250, 204, 21)
            canvas.drawCircle(x, y, pr * 0.82f, patFill)
            x += flowerStep
            col++
          }
          y += flowerStep
          row++
        }
      }
      ClothPattern.POLKA_DOTS -> {
        val dotStep = (step * 1.15f).coerceAtLeast(8f)
        val dotR = dotStep * 0.24f
        var row = 0
        var y = top + dotStep * 0.4f
        while (y <= bottom) {
          var col = 0
          var x = left + if (row % 2 == 1) dotStep * 0.5f else 0f
          while (x <= right) {
            patFill.color = if ((row + col) % 2 == 0) white else Color.argb(alphaInt, 250, 204, 21)
            canvas.drawCircle(x, y, dotR, patFill)
            x += dotStep
            col++
          }
          y += dotStep
          row++
        }
      }
      ClothPattern.ZIGZAG_CHEVRON -> {
        val zigStepY = (step * 0.95f).coerceAtLeast(7f)
        val zigStepX = step.coerceAtLeast(7f)
        patLine.strokeWidth = (strokeW * 1.35f).coerceIn(1.6f, 4.2f)
        var row = 0
        var y = top
        while (y <= bottom + zigStepY) {
          patLine.color = when (row % 3) {
            0 -> lighten(baseColor, 1.35f)
            1 -> darken(baseColor, 0.55f)
            else -> Color.argb(alphaInt, 250, 204, 21)
          }
          val zig = Path()
          var x = left - zigStepX
          var up = true
          zig.moveTo(x, y)
          while (x <= right + zigStepX) {
            x += zigStepX * 0.5f
            zig.lineTo(x, if (up) y - zigStepY * 0.36f else y + zigStepY * 0.36f)
            up = !up
          }
          canvas.drawPath(zig, patLine)
          y += zigStepY
          row++
        }
      }
    }
  }

  /**
   * Small expressive chibi hand with distinct thumb and curved fingers.
   */
  fun drawComicHand(
    canvas: Canvas,
    b: BoneWorldTransform,
    handColor: Int,
    h: Float,
    ls: Float,
    fillPaint: Paint,
    outlinePaint: Paint,
    artStyle: CharacterArtStyle = CharacterArtStyle.COMIC_CLASSIC,
  ) {
    val ang = atan2(b.endY - b.startY, b.endX - b.startX) * (180f / PI.toFloat())
    val len = hypot(b.endX - b.startX, b.endY - b.startY).coerceAtLeast(6f)
    if (artStyle == CharacterArtStyle.STICKMAN || artStyle == CharacterArtStyle.TRIBE_STICK) {
      val r = (h * (if (artStyle == CharacterArtStyle.TRIBE_STICK) 0.0155f else 0.017f)).coerceAtLeast(3.0f)
      val dotColor = if (artStyle == CharacterArtStyle.TRIBE_STICK) Color.argb(Color.alpha(handColor), 21, 21, 24) else handColor
      fillPaint.color = dotColor
      val cx = b.startX + (b.endX - b.startX) * 0.35f
      val cy = b.startY + (b.endY - b.startY) * 0.35f
      canvas.drawCircle(cx, cy, r, fillPaint)
      if (artStyle != CharacterArtStyle.TRIBE_STICK) {
        drawArtOutline(
          canvas,
          Path().apply { addCircle(cx, cy, r, Path.Direction.CW) },
          outlinePaint,
          artStyle,
          seed = 4.2f,
        )
      }
      return
    }
    val effectiveColor = if (artStyle == CharacterArtStyle.RETRO_RUBBER) {
      Color.argb(Color.alpha(handColor), 248, 250, 252)
    } else handColor
    val rx = (h * 0.024f * ls).coerceAtLeast(4.2f) * (if (artStyle == CharacterArtStyle.RETRO_RUBBER) 1.24f else 1f)
    canvas.save()
    canvas.translate(b.startX, b.startY)
    canvas.rotate(ang)

    val handSilhouette = if (artStyle == CharacterArtStyle.BLOCKY_TOY) {
      Path().apply { addRoundRect(RectF(0f, -rx * 0.72f, len * 1.05f, rx * 0.72f), rx * 0.25f, rx * 0.25f, Path.Direction.CW) }
    } else {
      Path().apply {
        moveTo(0f, -rx * 0.65f)
        quadTo(len * 0.25f, -rx * 1.15f, len * 0.45f, -rx * 0.95f) // thumb
        quadTo(len * 0.55f, -rx * 0.72f, len * 0.50f, -rx * 0.58f)
        cubicTo(len * 0.85f, -rx * 0.72f, len * 1.18f, -rx * 0.45f, len * 1.12f, -rx * 0.12f)
        cubicTo(len * 1.22f, rx * 0.12f, len * 1.10f, rx * 0.52f, len * 0.88f, rx * 0.64f)
        quadTo(len * 0.45f, rx * 0.82f, 0f, rx * 0.65f)
        close()
      }
    }
    fillPaint.color = effectiveColor
    canvas.drawPath(handSilhouette, fillPaint)
    drawArtOutline(canvas, handSilhouette, outlinePaint, artStyle, seed = 2.7f)

    // Subtle delicate finger separation lines
    val fingerLine = Paint(outlinePaint).apply { strokeWidth = (outlinePaint.strokeWidth * 0.55f).coerceAtLeast(1.0f) }
    canvas.drawLine(len * 0.76f, -rx * 0.22f, len * 1.04f, -rx * 0.16f, fingerLine)
    canvas.drawLine(len * 0.74f, rx * 0.14f, len * 1.04f, rx * 0.18f, fingerLine)
    canvas.restore()
  }

  /**
   * Draws two small rounded finger/thumb pads only along the outer edge of the mobile bezel
   * so the hand never crosses over or obscures the phone screen.
   */
  fun drawMobileGripTabs(
    canvas: Canvas,
    handBone: BoneWorldTransform,
    skinColor: Int,
    h: Float,
    flipX: Boolean,
    fillPaint: Paint,
    outlinePaint: Paint,
  ) {
    canvas.save()
    canvas.translate(handBone.endX, handBone.endY)
    if (flipX) canvas.scale(-1f, 1f)
    val tabW = (h * 0.0115f).coerceAtLeast(2.4f)
    val tabH = (h * 0.0135f).coerceAtLeast(2.6f)
    val leftBezelX = -h * 0.030f
    val rightBezelX = h * 0.030f
    val thumb = RectF(leftBezelX - tabW * 0.55f, -h * 0.036f, leftBezelX + tabW * 0.35f, -h * 0.036f + tabH * 1.15f)
    val fingerTop = RectF(rightBezelX - tabW * 0.35f, -h * 0.056f, rightBezelX + tabW * 0.55f, -h * 0.056f + tabH)
    val fingerBot = RectF(rightBezelX - tabW * 0.35f, -h * 0.034f, rightBezelX + tabW * 0.55f, -h * 0.034f + tabH)
    val thinOutline = Paint(outlinePaint).apply { strokeWidth = (outlinePaint.strokeWidth * 0.75f).coerceAtLeast(1.1f) }
    fillPaint.color = skinColor
    canvas.drawRoundRect(thumb, tabW * 0.5f, tabW * 0.5f, fillPaint)
    canvas.drawRoundRect(thumb, tabW * 0.5f, tabW * 0.5f, thinOutline)
    canvas.drawRoundRect(fingerTop, tabW * 0.5f, tabW * 0.5f, fillPaint)
    canvas.drawRoundRect(fingerTop, tabW * 0.5f, tabW * 0.5f, thinOutline)
    canvas.drawRoundRect(fingerBot, tabW * 0.5f, tabW * 0.5f, fillPaint)
    canvas.drawRoundRect(fingerBot, tabW * 0.5f, tabW * 0.5f, thinOutline)
    canvas.restore()
  }

  /**
   * Wooden walking stick (Lathi / Chhadi) anchored gently in front hand for elders (Dada/Dadi).
   */
  fun drawWalkingStick(
    canvas: Canvas,
    handBone: BoneWorldTransform,
    anchorY: Float,
    h: Float,
    opacity: Float,
    fillPaint: Paint,
    outlinePaint: Paint,
  ) {
    val stickX = handBone.endX
    val stickTopY = handBone.endY - h * 0.015f
    val stickBotY = maxOf(anchorY, handBone.endY + h * 0.14f)
    val stickW = (h * 0.016f).coerceIn(3f, 7f)
    val wood = Color.argb((255 * opacity).toInt(), 120, 63, 24)
    val woodHi = Color.argb((255 * opacity).toInt(), 168, 98, 42)
    val stickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeJoin = Paint.Join.ROUND
    }
    // Outer ink
    stickPaint.color = outlinePaint.color
    stickPaint.strokeWidth = stickW + outlinePaint.strokeWidth * 1.5f
    canvas.drawLine(stickX, stickTopY, stickX + h * 0.01f, stickBotY, stickPaint)
    canvas.drawArc(
      RectF(stickX - h * 0.028f, stickTopY - h * 0.025f, stickX + h * 0.005f, stickTopY + h * 0.015f),
      180f, 180f, false, stickPaint,
    )
    // Inner wood
    stickPaint.color = wood
    stickPaint.strokeWidth = stickW
    canvas.drawLine(stickX, stickTopY, stickX + h * 0.01f, stickBotY, stickPaint)
    canvas.drawArc(
      RectF(stickX - h * 0.028f, stickTopY - h * 0.025f, stickX + h * 0.005f, stickTopY + h * 0.015f),
      180f, 180f, false, stickPaint,
    )
    // Subtle wood highlight
    stickPaint.color = woodHi
    stickPaint.strokeWidth = stickW * 0.35f
    canvas.drawLine(stickX - stickW * 0.2f, stickTopY + h * 0.02f, stickX, stickBotY - h * 0.02f, stickPaint)
  }

  /**
   * Hand-held comic props attached directly to the front hand (R Hand), rotating and following
   * arm IK/actions and flipX seamlessly.
   */
  fun drawHandHeldProp(
    canvas: Canvas,
    prop: HandHeldProp,
    handBone: BoneWorldTransform,
    anchorY: Float,
    flipX: Boolean,
    h: Float,
    opacity: Float,
    accent: Int,
    fillPaint: Paint,
    outlinePaint: Paint,
  ) {
    if (prop == HandHeldProp.NONE) return
    if (prop == HandHeldProp.WALKING_STICK) {
      drawWalkingStick(canvas, handBone, anchorY, h, opacity, fillPaint, outlinePaint)
      return
    }
    val alphaInt = (255 * opacity).toInt().coerceIn(0, 255)
    val ang = atan2(handBone.endY - handBone.startY, handBone.endX - handBone.startX) * (180f / PI.toFloat())
    val gx = (handBone.startX + handBone.endX * 2f) / 3f
    val gy = (handBone.startY + handBone.endY * 2f) / 3f

    canvas.save()
    canvas.translate(gx, gy)
    if (prop == HandHeldProp.THAILA_BAG || prop == HandHeldProp.UMBRELLA || prop == HandHeldProp.LALTAIN_LANTERN) {
      // Gravity-aligned props hang downward naturally from hand regardless of forearm angle
      if (flipX) canvas.scale(-1f, 1f)
    } else {
      canvas.rotate(ang - 90f)
      if (flipX) canvas.scale(-1f, 1f)
    }

    when (prop) {
      HandHeldProp.BANDUK_RIFLE -> {
        val wood = Color.argb(alphaInt, 130, 72, 32)
        val steel = Color.argb(alphaInt, 55, 65, 81)
        val stock = Path().apply {
          moveTo(-h * 0.14f, h * 0.02f)
          lineTo(-h * 0.02f, -h * 0.01f)
          lineTo(h * 0.08f, -h * 0.01f)
          lineTo(h * 0.06f, h * 0.03f)
          lineTo(-h * 0.06f, h * 0.03f)
          lineTo(-h * 0.14f, h * 0.065f)
          close()
        }
        fillPaint.color = wood
        canvas.drawPath(stock, fillPaint); canvas.drawPath(stock, outlinePaint)
        fillPaint.color = steel
        val barrel = RectF(-h * 0.02f, -h * 0.032f, h * 0.34f, -h * 0.008f)
        canvas.drawRoundRect(barrel, 4f, 4f, fillPaint)
        canvas.drawRoundRect(barrel, 4f, 4f, outlinePaint)
        canvas.drawOval(RectF(h * 0.02f, h * 0.008f, h * 0.06f, h * 0.045f), outlinePaint)
      }
      HandHeldProp.TEER_KAMAN -> {
        val wood = Color.argb(alphaInt, 146, 84, 34)
        val bowStroke = Paint(outlinePaint).apply { this.color = wood; this.strokeWidth = (h * 0.014f).coerceIn(2.6f, 6f) }
        val bowRect = RectF(-h * 0.14f, -h * 0.22f, h * 0.14f, h * 0.22f)
        canvas.drawArc(bowRect, -82f, 164f, false, outlinePaint)
        canvas.drawArc(bowRect, -82f, 164f, false, bowStroke)
        val strP = Paint(outlinePaint).apply { this.strokeWidth = (outlinePaint.strokeWidth * 0.45f).coerceAtLeast(1.2f); this.color = Color.argb(alphaInt, 241, 245, 249) }
        canvas.drawLine(-h * 0.02f, -h * 0.21f, -h * 0.05f, 0f, strP)
        canvas.drawLine(-h * 0.05f, 0f, -h * 0.02f, h * 0.21f, strP)
        // Arrow (Teer) nocked ready to shoot
        val arrowP = Paint(outlinePaint).apply { this.strokeWidth = (h * 0.009f).coerceIn(1.8f, 4f); this.color = Color.argb(alphaInt, 180, 120, 56) }
        canvas.drawLine(-h * 0.05f, 0f, h * 0.28f, 0f, arrowP)
        fillPaint.color = Color.argb(alphaInt, 203, 213, 225)
        val head = Path().apply { moveTo(h * 0.25f, -h * 0.018f); lineTo(h * 0.31f, 0f); lineTo(h * 0.25f, h * 0.018f); close() }
        canvas.drawPath(head, fillPaint); canvas.drawPath(head, outlinePaint)
        fillPaint.color = accent
        canvas.drawOval(RectF(-h * 0.08f, -h * 0.015f, -h * 0.02f, h * 0.015f), fillPaint)
      }
      HandHeldProp.THAILA_BAG -> {
        val handleP = Paint(outlinePaint).apply { this.strokeWidth = (h * 0.010f).coerceIn(2f, 4.5f); this.color = darken(accent, 0.72f) }
        canvas.drawArc(RectF(-h * 0.045f, -h * 0.01f, h * 0.045f, h * 0.08f), 180f, 180f, false, handleP)
        fillPaint.color = accent
        val bag = Path().apply {
          moveTo(-h * 0.075f, h * 0.06f)
          lineTo(h * 0.075f, h * 0.06f)
          lineTo(h * 0.095f, h * 0.22f)
          quadTo(0f, h * 0.245f, -h * 0.095f, h * 0.22f)
          close()
        }
        canvas.drawPath(bag, fillPaint); canvas.drawPath(bag, outlinePaint)
        fillPaint.color = lighten(accent, 1.25f)
        canvas.drawRect(-h * 0.055f, h * 0.11f, h * 0.055f, h * 0.145f, fillPaint)
      }
      HandHeldProp.TALWAR_SWORD -> {
        fillPaint.color = Color.argb(alphaInt, 203, 213, 225)
        val blade = Path().apply {
          moveTo(h * 0.03f, -h * 0.014f)
          quadTo(h * 0.18f, -h * 0.035f, h * 0.30f, -h * 0.006f)
          quadTo(h * 0.20f, h * 0.014f, h * 0.03f, h * 0.014f)
          close()
        }
        canvas.drawPath(blade, fillPaint); canvas.drawPath(blade, outlinePaint)
        fillPaint.color = Color.argb(alphaInt, 217, 119, 6)
        canvas.drawRoundRect(RectF(h * 0.02f, -h * 0.042f, h * 0.042f, h * 0.042f), 4f, 4f, fillPaint)
        canvas.drawRoundRect(RectF(-h * 0.045f, -h * 0.012f, h * 0.025f, h * 0.012f), 4f, 4f, fillPaint)
        canvas.drawRoundRect(RectF(h * 0.02f, -h * 0.042f, h * 0.042f, h * 0.042f), 4f, 4f, outlinePaint)
      }
      HandHeldProp.UMBRELLA -> {
        val shaftP = Paint(outlinePaint).apply { this.strokeWidth = (h * 0.012f).coerceIn(2.2f, 5f); this.color = Color.argb(alphaInt, 51, 65, 85) }
        canvas.drawLine(0f, h * 0.02f, 0f, -h * 0.26f, shaftP)
        fillPaint.color = accent
        val canopy = Path().apply {
          moveTo(-h * 0.22f, -h * 0.20f)
          quadTo(0f, -h * 0.36f, h * 0.22f, -h * 0.20f)
          quadTo(h * 0.11f, -h * 0.23f, 0f, -h * 0.20f)
          quadTo(-h * 0.11f, -h * 0.23f, -h * 0.22f, -h * 0.20f)
          close()
        }
        canvas.drawPath(canopy, fillPaint); canvas.drawPath(canopy, outlinePaint)
      }
      HandHeldProp.CHAI_CUP -> {
        fillPaint.color = Color.argb(alphaInt, 248, 250, 252)
        val cup = RectF(-h * 0.01f, -h * 0.048f, h * 0.075f, h * 0.025f)
        canvas.drawRoundRect(cup, 6f, 6f, fillPaint); canvas.drawRoundRect(cup, 6f, 6f, outlinePaint)
        fillPaint.color = Color.argb(alphaInt, 180, 105, 48)
        canvas.drawOval(RectF(-h * 0.005f, -h * 0.052f, h * 0.070f, -h * 0.036f), fillPaint)
        canvas.drawOval(RectF(-h * 0.005f, -h * 0.052f, h * 0.070f, -h * 0.036f), outlinePaint)
      }
      HandHeldProp.LALTAIN_LANTERN -> {
        val wireP = Paint(outlinePaint).apply { this.strokeWidth = (h * 0.008f).coerceIn(1.5f, 3.5f) }
        canvas.drawArc(RectF(-h * 0.03f, 0f, h * 0.03f, h * 0.07f), 180f, 180f, false, wireP)
        fillPaint.color = Color.argb((195 * opacity).toInt(), 253, 224, 71)
        val glass = RectF(-h * 0.045f, h * 0.06f, h * 0.045f, h * 0.15f)
        canvas.drawRoundRect(glass, 10f, 10f, fillPaint); canvas.drawRoundRect(glass, 10f, 10f, outlinePaint)
        fillPaint.color = Color.argb(alphaInt, 220, 38, 38)
        canvas.drawRoundRect(RectF(-h * 0.055f, h * 0.045f, h * 0.055f, h * 0.068f), 4f, 4f, fillPaint)
        canvas.drawRoundRect(RectF(-h * 0.058f, h * 0.145f, h * 0.058f, h * 0.175f), 4f, 4f, fillPaint)
      }
      HandHeldProp.MICROPHONE -> {
        fillPaint.color = Color.argb(alphaInt, 30, 41, 59)
        canvas.drawRoundRect(RectF(-h * 0.012f, -h * 0.11f, h * 0.012f, h * 0.03f), 5f, 5f, fillPaint)
        canvas.drawRoundRect(RectF(-h * 0.012f, -h * 0.11f, h * 0.012f, h * 0.03f), 5f, 5f, outlinePaint)
        fillPaint.color = Color.argb(alphaInt, 148, 163, 184)
        canvas.drawCircle(0f, -h * 0.125f, h * 0.026f, fillPaint)
        canvas.drawCircle(0f, -h * 0.125f, h * 0.026f, outlinePaint)
      }
      HandHeldProp.KITAB_BOOK -> {
        fillPaint.color = accent
        val book = RectF(-h * 0.02f, -h * 0.065f, h * 0.11f, h * 0.035f)
        canvas.drawRoundRect(book, 5f, 5f, fillPaint); canvas.drawRoundRect(book, 5f, 5f, outlinePaint)
        fillPaint.color = Color.argb(alphaInt, 248, 250, 252)
        canvas.drawRect(h * 0.088f, -h * 0.058f, h * 0.106f, h * 0.028f, fillPaint)
      }
      HandHeldProp.TRISHUL -> {
        val gold = Color.argb(alphaInt, 234, 179, 8)
        val rodP = Paint(outlinePaint).apply { this.color = gold; this.strokeWidth = (h * 0.013f).coerceIn(2.4f, 5.5f) }
        canvas.drawLine(0f, h * 0.22f, 0f, -h * 0.28f, outlinePaint)
        canvas.drawLine(0f, h * 0.22f, 0f, -h * 0.28f, rodP)
        val prongs = Path().apply {
          moveTo(-h * 0.055f, -h * 0.25f)
          quadTo(-h * 0.06f, -h * 0.16f, 0f, -h * 0.16f)
          quadTo(h * 0.06f, -h * 0.16f, h * 0.055f, -h * 0.25f)
        }
        canvas.drawPath(prongs, outlinePaint)
        canvas.drawPath(prongs, rodP)
      }
      HandHeldProp.SPEAR_BHALA -> {
        val wood = Color.argb(alphaInt, 146, 84, 34)
        val shaftP = Paint(outlinePaint).apply { this.color = wood; this.strokeWidth = (h * 0.014f).coerceIn(2.6f, 5.6f) }
        canvas.drawLine(0f, h * 0.24f, 0f, -h * 0.28f, outlinePaint)
        canvas.drawLine(0f, h * 0.24f, 0f, -h * 0.28f, shaftP)
        fillPaint.color = Color.argb(alphaInt, 203, 213, 225)
        val tip = Path().apply {
          moveTo(0f, -h * 0.38f)
          lineTo(h * 0.036f, -h * 0.25f)
          lineTo(0f, -h * 0.27f)
          lineTo(-h * 0.036f, -h * 0.25f)
          close()
        }
        canvas.drawPath(tip, fillPaint); canvas.drawPath(tip, outlinePaint)
      }
      HandHeldProp.AXE_KULHADI -> {
        val wood = Color.argb(alphaInt, 138, 78, 32)
        val shaftP = Paint(outlinePaint).apply { this.color = wood; this.strokeWidth = (h * 0.016f).coerceIn(2.8f, 6f) }
        canvas.drawLine(0f, h * 0.18f, 0f, -h * 0.22f, outlinePaint)
        canvas.drawLine(0f, h * 0.18f, 0f, -h * 0.22f, shaftP)
        fillPaint.color = Color.argb(alphaInt, 186, 198, 212)
        val blade = Path().apply {
          moveTo(0f, -h * 0.20f)
          lineTo(h * 0.085f, -h * 0.25f)
          quadTo(h * 0.105f, -h * 0.17f, h * 0.080f, -h * 0.10f)
          lineTo(0f, -h * 0.13f)
          close()
        }
        canvas.drawPath(blade, fillPaint); canvas.drawPath(blade, outlinePaint)
      }
      HandHeldProp.WRENCH_PANA -> {
        fillPaint.color = Color.argb(alphaInt, 182, 194, 210)
        canvas.drawRoundRect(RectF(-h * 0.015f, -h * 0.16f, h * 0.015f, h * 0.08f), 4f, 4f, fillPaint)
        canvas.drawRoundRect(RectF(-h * 0.015f, -h * 0.16f, h * 0.015f, h * 0.08f), 4f, 4f, outlinePaint)
        val jaw = Path().apply {
          moveTo(-h * 0.036f, -h * 0.21f)
          lineTo(-h * 0.020f, -h * 0.15f)
          lineTo(h * 0.020f, -h * 0.15f)
          lineTo(h * 0.036f, -h * 0.21f)
          lineTo(h * 0.018f, -h * 0.225f)
          lineTo(h * 0.012f, -h * 0.185f)
          lineTo(-h * 0.012f, -h * 0.185f)
          lineTo(-h * 0.018f, -h * 0.225f)
          close()
        }
        canvas.drawPath(jaw, fillPaint); canvas.drawPath(jaw, outlinePaint)
      }
      HandHeldProp.PHONE_MOBILE -> {
        val body = RectF(-h * 0.030f, -h * 0.118f, h * 0.030f, h * 0.014f)
        fillPaint.color = Color.argb(alphaInt, 24, 28, 38)
        canvas.drawRoundRect(body, 7f, 7f, fillPaint)
        canvas.drawRoundRect(body, 7f, 7f, outlinePaint)
        // Bright screen
        val screen = RectF(-h * 0.023f, -h * 0.104f, h * 0.023f, h * 0.002f)
        fillPaint.color = accent
        canvas.drawRoundRect(screen, 4f, 4f, fillPaint)
        fillPaint.color = Color.argb((195 * opacity).toInt(), 224, 242, 254)
        canvas.drawRoundRect(RectF(screen.left + 1.5f, screen.top + 3.5f, screen.right - 1.5f, screen.bottom - 2.5f), 3f, 3f, fillPaint)
        // Speaker notch & home indicator
        fillPaint.color = Color.argb(alphaInt, 15, 23, 42)
        canvas.drawRoundRect(RectF(-h * 0.009f, -h * 0.112f, h * 0.009f, -h * 0.107f), 2f, 2f, fillPaint)
        canvas.drawRoundRect(RectF(-h * 0.010f, h * 0.006f, h * 0.010f, h * 0.009f), 2f, 2f, fillPaint)
      }
      HandHeldProp.WOOD_CLUB -> {
        fillPaint.color = Color.argb(alphaInt, 146, 88, 40)
        val club = Path().apply {
          moveTo(-h * 0.012f, h * 0.04f)
          lineTo(-h * 0.038f, -h * 0.22f)
          quadTo(0f, -h * 0.26f, h * 0.038f, -h * 0.22f)
          lineTo(h * 0.012f, h * 0.04f)
          close()
        }
        canvas.drawPath(club, fillPaint); canvas.drawPath(club, outlinePaint)
      }
      else -> Unit
    }
    canvas.restore()
  }

  fun drawFootwear(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    boneId: BoneId,
    color: Int,
    shade: Int,
    skin: Int,
    footwear: FootwearStyle,
    h: Float,
    ls: Float,
    alphaInt: Int,
    fillPaint: Paint,
    outlinePaint: Paint,
  ) {
    val b = rig.bones[boneId] ?: return
    val ang = atan2(b.endY - b.startY, b.endX - b.startX) * (180f / PI.toFloat())
    val len = hypot(b.endX - b.startX, b.endY - b.startY)
    val sy = if (rig.flipX) -1f else 1f
    val sh = (h * 0.028f * ls).coerceAtLeast(4f)
    if (rig.isFrontView) {
      // Symmetrical forward-facing toe-box footwear
      canvas.save()
      canvas.translate(b.startX, b.startY)
      val toeR = sh * 1.15f
      val frontRect = RectF(-toeR, -sh * 0.55f, toeR, sh * 1.10f)
      when (footwear) {
        FootwearStyle.BAREFOOT -> {
          fillPaint.color = skin
          canvas.drawOval(frontRect, fillPaint)
          canvas.drawOval(frontRect, outlinePaint)
        }
        FootwearStyle.CHAPPAL -> {
          fillPaint.color = skin
          canvas.drawOval(frontRect, fillPaint)
          canvas.drawOval(frontRect, outlinePaint)
          fillPaint.color = shade
          canvas.drawRoundRect(RectF(-toeR * 1.05f, sh * 0.65f, toeR * 1.05f, sh * 1.12f), sh * 0.25f, sh * 0.25f, fillPaint)
          fillPaint.color = color
          canvas.drawArc(RectF(-toeR * 0.85f, -sh * 0.15f, toeR * 0.85f, sh * 0.65f), 190f, 160f, false, outlinePaint)
        }
        FootwearStyle.BOOTS -> {
          fillPaint.color = color
          val bootR = RectF(-toeR * 1.05f, -sh * 1.40f, toeR * 1.05f, sh * 1.12f)
          canvas.drawRoundRect(bootR, toeR * 0.65f, toeR * 0.65f, fillPaint)
          fillPaint.color = shade
          canvas.drawRect(-toeR * 1.05f, sh * 0.72f, toeR * 1.05f, sh * 1.12f, fillPaint)
          canvas.drawRoundRect(bootR, toeR * 0.65f, toeR * 0.65f, outlinePaint)
        }
        FootwearStyle.SHOES -> {
          fillPaint.color = color
          canvas.drawRoundRect(frontRect, toeR * 0.8f, toeR * 0.8f, fillPaint)
          fillPaint.color = Color.argb(alphaInt, 241, 245, 249)
          canvas.drawRoundRect(RectF(-toeR * 0.96f, sh * 0.66f, toeR * 0.96f, sh * 1.12f), 4f, 4f, fillPaint)
          canvas.drawRoundRect(frontRect, toeR * 0.8f, toeR * 0.8f, outlinePaint)
        }
      }
      canvas.restore()
      return
    }
    canvas.save()
    canvas.translate(b.startX, b.startY)
    canvas.rotate(ang)
    canvas.scale(1f, sy)
    val heelBack = sh * 1.06f
    val soleBottom = sh * 1.08f
    when (footwear) {
      FootwearStyle.BAREFOOT -> {
        val footPath = Path().apply {
          moveTo(-heelBack * 0.96f, -sh * 0.62f)
          lineTo(len * 0.36f, -sh * 0.54f)
          quadTo(len * 1.04f, -sh * 0.28f, len * 0.98f, soleBottom * 0.96f)
          lineTo(-heelBack * 0.96f, soleBottom * 0.96f)
          close()
        }
        fillPaint.color = skin
        canvas.drawPath(footPath, fillPaint)
        canvas.drawPath(footPath, outlinePaint)
      }
      FootwearStyle.CHAPPAL -> {
        val footPath = Path().apply {
          moveTo(-heelBack * 0.95f, -sh * 0.62f)
          lineTo(len * 0.38f, -sh * 0.54f)
          quadTo(len * 1.04f, -sh * 0.26f, len * 0.98f, sh * 0.80f)
          lineTo(-heelBack * 0.95f, sh * 0.80f)
          close()
        }
        fillPaint.color = skin
        canvas.drawPath(footPath, fillPaint)
        canvas.drawPath(footPath, outlinePaint)
        fillPaint.color = shade
        canvas.drawRoundRect(
          RectF(-heelBack * 1.02f, sh * 0.58f, len * 1.08f, soleBottom),
          sh * 0.25f,
          sh * 0.25f,
          fillPaint,
        )
        fillPaint.color = color
        val strap = Path().apply {
          moveTo(len * 0.02f, -sh * 0.60f)
          lineTo(len * 0.36f, -sh * 0.50f)
          lineTo(len * 0.68f, sh * 0.62f)
          lineTo(len * 0.26f, sh * 0.62f)
          close()
        }
        canvas.drawPath(strap, fillPaint)
        canvas.drawPath(strap, outlinePaint)
      }
      FootwearStyle.BOOTS -> {
        val bootPath = Path().apply {
          moveTo(-heelBack, -sh * 1.48f)
          lineTo(sh * 0.66f, -sh * 1.48f)
          lineTo(len * 0.30f, -sh * 0.52f)
          quadTo(len * 1.12f, -sh * 0.42f, len * 1.08f, soleBottom)
          lineTo(-heelBack, soleBottom)
          close()
        }
        fillPaint.color = color
        canvas.drawPath(bootPath, fillPaint)
        fillPaint.color = shade
        canvas.drawRect(-heelBack, sh * 0.68f, len * 1.08f, soleBottom, fillPaint)
        canvas.drawPath(bootPath, outlinePaint)
      }
      FootwearStyle.SHOES -> {
        val shoePath = Path().apply {
          moveTo(-heelBack, -sh * 0.80f)
          lineTo(len * 0.38f, -sh * 0.72f)
          quadTo(len * 1.14f, -sh * 0.48f, len * 1.08f, soleBottom)
          lineTo(-heelBack, soleBottom)
          close()
        }
        fillPaint.color = color
        canvas.drawPath(shoePath, fillPaint)
        fillPaint.color = Color.argb(alphaInt, 241, 245, 249)
        canvas.drawRect(-heelBack, sh * 0.66f, len * 1.06f, soleBottom, fillPaint)
        val stripeP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          this.style = Paint.Style.STROKE
          this.strokeWidth = (sh * 0.22f).coerceAtLeast(1.3f)
          this.color = Color.argb(alphaInt, 241, 245, 249)
          this.strokeCap = Paint.Cap.ROUND
        }
        for (i in 0..2) {
          val sx = -sh * 0.22f + len * (i * 0.20f)
          canvas.drawLine(sx, -sh * 0.22f, sx + len * 0.14f, sh * 0.48f, stripeP)
        }
        canvas.drawPath(shoePath, outlinePaint)
      }
    }
    canvas.restore()
  }

  /**
   * Renders rich hand-drawn comic hair/headgear + solid black dot eyes + expressive eyebrows +
   * rosy cheeks + optional elder wrinkles + glasses/sunglasses + lower-face-anchored lip-sync mouth.
   */
  fun drawComicHeadAndFace(
    canvas: Canvas,
    head: BoneWorldTransform,
    rig: EvaluatedRigWorld,
    style: CharacterRigStyle,
    h: Float,
    opacity: Float,
    alphaInt: Int,
    skin: Int,
    skinShade: Int,
    skinLight: Int,
    hair: Int,
    accent: Int,
    fillPaint: Paint,
    outlinePaint: Paint,
    highlightPaint: Paint,
    featureInkPaint: Paint = outlinePaint,
  ) {
    val len = hypot(head.endX - head.startX, head.endY - head.startY).coerceAtLeast(10f)
    val ang = atan2(head.endY - head.startY, head.endX - head.startX) * (180f / PI.toFloat())
    val isKid = style.bodyBuild == BodyBuild.KID
    val isStick = style.artStyle == CharacterArtStyle.STICKMAN || style.bodyBuild == BodyBuild.STICKMAN
    val isTribeStick = style.artStyle == CharacterArtStyle.TRIBE_STICK
    val isChibiPark = style.artStyle == CharacterArtStyle.CHIBI_PARK
    val isChubbyArt = style.artStyle == CharacterArtStyle.CHUBBY_ROUND || style.bodyBuild == BodyBuild.CHUBBY
    val isChibiBuild = style.bodyBuild == BodyBuild.TINY_CHIBI
    val headScaleX = when {
      isChibiPark -> 1.18f
      isTribeStick -> if (isKid) 1.18f else 1.08f
      isChibiBuild -> 1.14f
      isChubbyArt -> 1.10f
      isStick -> 1.04f
      else -> 1f
    }
    val headScaleY = when {
      isChibiPark -> 1.08f
      isTribeStick -> if (isKid) 1.14f else 1.05f
      isChibiBuild -> 1.10f
      isChubbyArt -> 0.98f
      isStick -> 1.02f
      else -> 1f
    }
    val headRx = len * (if (isKid) 0.64f else 0.58f) * headScaleX
    val headRy = len * (if (isKid) 0.64f else 0.60f) * headScaleY
    val sway = sin(rig.secondaryPhaseRad) * headRx * 0.04f

    canvas.save()
    canvas.translate((head.startX + head.endX) * 0.5f, (head.startY + head.endY) * 0.5f)
    canvas.rotate(ang + 90f)
    if (rig.flipX) canvas.scale(-1f, 1f)

    if (style.hasHalo) {
      fillPaint.color = Color.argb((75 * opacity).toInt(), 253, 224, 71)
      canvas.drawCircle(0f, -headRy * 0.08f, headRy * 1.52f, fillPaint)
      fillPaint.color = Color.argb((145 * opacity).toInt(), 250, 204, 21)
      canvas.drawCircle(0f, -headRy * 0.08f, headRy * 1.24f, fillPaint)
    }

    fillPaint.shader = null
    fillPaint.alpha = alphaInt

    val isHeadgear = style.hairStyle in setOf(
      HairStyle.TURBAN_PAGRI, HairStyle.SAFA_GROOM, HairStyle.POLICE_CAP, HairStyle.ARMY_HELMET,
      HairStyle.CROWN_RAJA, HairStyle.GANDHI_CAP, HairStyle.HIJAB_DUPATTA,
      HairStyle.REAL_BASEBALL_CAP, HairStyle.REAL_GAMCHA_SAFA, HairStyle.COWBOY_HAT, HairStyle.WINTER_BEANIE,
      HairStyle.CHEF_TOQUE, HairStyle.JESTER_HAT, HairStyle.KNIGHT_HELMET,
    )
    val rH = Color.red(hair); val gH = Color.green(hair); val bH = Color.blue(hair)
    val chromaH = maxOf(rH, gH, bH) - minOf(rH, gH, bH)
    val isNaturalHairTone = chromaH < 52 || (rH > gH && gH >= bH && (rH - bH) < 120)
    val facialHairColor = if (!isHeadgear || isNaturalHairTone) hair else Color.argb(alphaInt, 28, 25, 23)
    val hairShade = darken(hair, 0.78f)
    val hairHi = lighten(hair, 1.14f)

    // Back hair for long/ponytail/bun/curly styles (with gentle secondary sway!)
    when (style.hairStyle) {
      HairStyle.LONG_WAVY, HairStyle.LONG_STRAIGHT, HairStyle.HIJAB_DUPATTA -> {
        fillPaint.color = hair
        val backHair = Path().apply {
          moveTo(-headRx * 1.05f, -headRy * 0.45f)
          cubicTo(-headRx * 1.24f, headRy * 0.35f, -headRx * 1.18f + sway, headRy * 1.10f, -headRx * 0.90f + sway, headRy * 1.52f)
          quadTo(0f, headRy * 1.58f, headRx * 0.64f + sway * 0.5f, headRy * 1.44f)
          lineTo(headRx * 0.60f, -headRy * 0.42f)
          close()
        }
        canvas.drawPath(backHair, fillPaint)
        canvas.drawPath(backHair, outlinePaint)
      }
      HairStyle.FLUFFY_BOB -> {
        fillPaint.color = hair
        val bob = Path().apply {
          moveTo(-headRx * 1.16f, -headRy * 0.32f)
          cubicTo(-headRx * 1.42f, headRy * 0.18f, -headRx * 1.28f + sway, headRy * 0.72f, -headRx * 0.88f + sway, headRy * 0.82f)
          quadTo(0f, headRy * 0.88f, headRx * 0.90f, headRy * 0.74f)
          cubicTo(headRx * 1.18f, headRy * 0.42f, headRx * 1.16f, -headRy * 0.12f, headRx * 0.84f, -headRy * 0.42f)
          close()
        }
        canvas.drawPath(bob, fillPaint)
        canvas.drawPath(bob, outlinePaint)
      }
      HairStyle.AFRO_CURLS -> {
        fillPaint.color = hair
        val afroRect = RectF(-headRx * 1.38f, -headRy * 1.34f, headRx * 1.28f, headRy * 0.52f)
        canvas.drawOval(afroRect, fillPaint)
        canvas.drawOval(afroRect, outlinePaint)
      }
      HairStyle.CAVEMAN_SHAG -> {
        fillPaint.color = hair
        val shag = Path().apply {
          moveTo(-headRx * 1.16f, -headRy * 0.25f)
          lineTo(-headRx * 1.36f, headRy * 0.45f)
          lineTo(-headRx * 1.05f + sway, headRy * 0.92f)
          lineTo(-headRx * 0.70f, headRy * 0.64f)
          lineTo(-headRx * 0.38f, headRy * 0.96f)
          lineTo(headRx * 0.72f, headRy * 0.70f)
          lineTo(headRx * 0.96f, -headRy * 0.20f)
          close()
        }
        canvas.drawPath(shag, fillPaint); canvas.drawPath(shag, outlinePaint)
      }
      HairStyle.WOMAN_LONG_CURLY, HairStyle.SUPERHERO_MASK -> {
        fillPaint.color = hair
        val backCurls = Path().apply {
          moveTo(-headRx * 1.04f, -headRy * 0.40f)
          cubicTo(-headRx * 1.38f, headRy * 0.15f, -headRx * 1.10f + sway, headRy * 0.78f, -headRx * 1.26f + sway, headRy * 1.18f)
          cubicTo(-headRx * 1.05f + sway, headRy * 1.62f, -headRx * 0.38f + sway * 0.7f, headRy * 1.54f, 0f, headRy * 1.58f)
          cubicTo(headRx * 0.52f + sway * 0.4f, headRy * 1.56f, headRx * 0.85f + sway * 0.5f, headRy * 1.25f, headRx * 0.70f, headRy * 0.75f)
          lineTo(headRx * 0.58f, -headRy * 0.42f)
          close()
        }
        canvas.drawPath(backCurls, fillPaint)
        canvas.drawPath(backCurls, outlinePaint)
      }
      HairStyle.PONYTAIL -> {
        fillPaint.color = hair
        val pony = Path().apply {
          moveTo(-headRx * 0.92f, -headRy * 0.25f)
          cubicTo(-headRx * 1.55f + sway, -headRy * 0.15f, -headRx * 1.48f + sway, headRy * 0.55f, -headRx * 1.18f + sway * 1.4f, headRy * 0.98f)
          quadTo(-headRx * 0.94f + sway, headRy * 0.76f, -headRx * 0.90f, headRy * 0.08f)
          close()
        }
        canvas.drawPath(pony, fillPaint)
        canvas.drawPath(pony, outlinePaint)
        fillPaint.color = accent
        canvas.drawCircle(-headRx * 0.94f, -headRy * 0.14f, headRx * 0.15f, fillPaint)
        canvas.drawCircle(-headRx * 0.94f, -headRy * 0.14f, headRx * 0.15f, outlinePaint)
      }
      HairStyle.BRAID_BUN, HairStyle.WOMAN_BRAID_GAJRA -> {
        fillPaint.color = hair
        val choti = Path().apply {
          moveTo(-headRx * 1.02f, -headRy * 0.10f)
          quadTo(-headRx * 1.18f + sway, headRy * 0.58f, -headRx * 0.95f + sway * 1.2f, headRy * 1.25f)
          quadTo(-headRx * 0.76f + sway, headRy * 1.10f, -headRx * 0.78f, headRy * 0.20f)
          close()
        }
        canvas.drawPath(choti, fillPaint)
        canvas.drawPath(choti, outlinePaint)
        if (style.hairStyle == HairStyle.WOMAN_BRAID_GAJRA) {
          fillPaint.color = Color.argb(alphaInt, 248, 250, 252)
          canvas.drawCircle(-headRx * 0.98f + sway * 0.5f, headRy * 0.34f, headRx * 0.12f, fillPaint)
          canvas.drawCircle(-headRx * 0.98f + sway * 0.5f, headRy * 0.34f, headRx * 0.12f, outlinePaint)
          fillPaint.color = Color.argb(alphaInt, 244, 63, 94)
          canvas.drawCircle(-headRx * 0.96f + sway * 1.1f, headRy * 1.22f, headRx * 0.10f, fillPaint)
        }
      }
      HairStyle.TRIBE_MESSY_GREY -> {
        // Soft shaggy grey back halo behind ears/head
        fillPaint.color = hair
        val backGrey = Path().apply {
          moveTo(-headRx * 1.18f, headRy * 0.12f)
          lineTo(-headRx * 1.24f, headRy * 0.42f)
          lineTo(-headRx * 0.96f, headRy * 0.62f)
          lineTo(-headRx * 0.64f, headRy * 0.88f)
          lineTo(-headRx * 0.25f, headRy * 0.78f)
          lineTo(headRx * 0.42f, headRy * 0.82f)
          lineTo(headRx * 0.86f, headRy * 0.62f)
          lineTo(headRx * 1.08f, headRy * 0.26f)
          lineTo(headRx * 0.98f, -headRy * 0.42f)
          lineTo(-headRx * 1.02f, -headRy * 0.42f)
          close()
        }
        canvas.drawPath(backGrey, fillPaint)
        canvas.drawPath(backGrey, outlinePaint)
      }
      HairStyle.PARK_LONG_SIDE_SWEEP -> {
        // Long sweeping silky hair flowing past shoulders with bold ink outline (matches girl in screenshot)
        fillPaint.color = hair
        val backFlow = Path().apply {
          moveTo(-headRx * 1.04f, -headRy * 0.56f)
          cubicTo(-headRx * 1.28f, headRy * 0.22f, -headRx * 1.32f + sway, headRy * 1.18f, -headRx * 0.88f + sway, headRy * 1.72f)
          quadTo(-headRx * 0.12f + sway * 0.4f, headRy * 1.92f, headRx * 0.72f + sway * 0.4f, headRy * 1.62f)
          cubicTo(headRx * 1.08f, headRy * 1.08f, headRx * 1.02f, headRy * 0.24f, headRx * 0.86f, -headRy * 0.48f)
          close()
        }
        canvas.drawPath(backFlow, fillPaint)
        canvas.drawPath(backFlow, outlinePaint)
      }
      HairStyle.PARK_CURTAIN_SWEEP -> {
        // Fuller back-volume swept dark hair silhouette matching cool guy in screenshot
        fillPaint.color = hair
        val backSweep = Path().apply {
          moveTo(-headRx * 1.12f, -headRy * 0.58f)
          cubicTo(-headRx * 1.28f, -headRy * 0.04f, -headRx * 1.24f, headRy * 0.56f, -headRx * 0.96f, headRy * 0.78f)
          lineTo(headRx * 0.96f, headRy * 0.66f)
          cubicTo(headRx * 1.22f, headRy * 0.34f, headRx * 1.18f, -headRy * 0.46f, headRx * 0.90f, -headRy * 0.92f)
          close()
        }
        canvas.drawPath(backSweep, fillPaint)
        canvas.drawPath(backSweep, outlinePaint)
      }
      else -> Unit
    }

    // Ears (both left & right symmetrical ears in Front view, back ear only in 3/4 view; omitted on TRIBE_STICK)
    if (!isTribeStick) {
      fillPaint.color = skinShade
      canvas.drawOval(RectF(-headRx * 1.08f, -headRy * 0.12f, -headRx * 0.74f, headRy * 0.28f), fillPaint)
      canvas.drawOval(RectF(-headRx * 1.08f, -headRy * 0.12f, -headRx * 0.74f, headRy * 0.28f), outlinePaint)
      if (rig.isFrontView) {
        fillPaint.color = skin
        canvas.drawOval(RectF(headRx * 0.74f, -headRy * 0.12f, headRx * 1.08f, headRy * 0.28f), fillPaint)
        canvas.drawOval(RectF(headRx * 0.74f, -headRy * 0.12f, headRx * 1.08f, headRy * 0.28f), outlinePaint)
      }
    }

    // Chibi Rounded Head Contour (adapted to CharacterArtStyle; classic unchanged)
    val headColorTop = when {
      isTribeStick -> skin
      isStick && style.artStyle == CharacterArtStyle.STICKMAN -> Color.argb(alphaInt, 248, 250, 252)
      else -> skinShade
    }
    val headColorBot = when {
      isTribeStick -> skin
      isStick && style.artStyle == CharacterArtStyle.STICKMAN -> Color.argb(alphaInt, 241, 245, 249)
      else -> skinLight
    }
    fillPaint.shader = if (isTribeStick) null else LinearGradient(-headRx, -headRy, headRx, headRy, headColorTop, headColorBot, Shader.TileMode.CLAMP)
    if (isTribeStick) fillPaint.color = skin
    val headPath = when {
      style.artStyle == CharacterArtStyle.BLOCKY_TOY -> Path().apply {
        addRoundRect(RectF(-headRx * 0.94f, -headRy * 0.96f, headRx * 0.94f, headRy * 0.96f), headRx * 0.28f, headRx * 0.28f, Path.Direction.CW)
      }
      isChibiPark -> Path().apply {
        // Soft slightly-squarish rounded cute chibi head contour matching the attached picnic illustration
        addRoundRect(RectF(-headRx * 0.96f, -headRy * 0.96f, headRx * 0.96f, headRy * 0.96f), headRx * 0.68f, headRy * 0.72f, Path.Direction.CW)
      }
      isStick || isTribeStick -> Path().apply {
        addCircle(0f, 0f, maxOf(headRx, headRy) * 0.96f, Path.Direction.CW)
      }
      rig.isFrontView -> Path().apply {
        addOval(RectF(-headRx * 0.96f, -headRy, headRx * 0.96f, headRy), Path.Direction.CW)
      }
      else -> Path().apply {
        moveTo(0f, -headRy)
        cubicTo(headRx * 0.80f, -headRy, headRx * 1.05f, -headRy * 0.34f, headRx * 0.98f, headRy * 0.20f)
        cubicTo(headRx * 0.92f, headRy * 0.76f, headRx * 0.44f, headRy * 1.02f, 0f, headRy)
        cubicTo(-headRx * 0.62f, headRy, -headRx * 0.98f, headRy * 0.56f, -headRx * 0.96f, 0f)
        cubicTo(-headRx * 0.94f, -headRy * 0.62f, -headRx * 0.56f, -headRy, 0f, -headRy)
        close()
      }
    }
    canvas.drawPath(headPath, fillPaint)
    fillPaint.shader = null
    drawArtOutline(canvas, headPath, outlinePaint, style.artStyle, seed = 1.3f)

    // Beard (or cute neat chin goatee / soul-patch for CHIBI_PARK matching screenshot guy)
    if (style.hasBeard) {
      fillPaint.color = facialHairColor
      if (isChibiPark) {
        val gCx = if (rig.isFrontView) 0f else headRx * 0.22f
        val goatee = Path().apply {
          moveTo(gCx - headRx * 0.14f, headRy * 0.72f)
          quadTo(gCx, headRy * 0.76f, gCx + headRx * 0.14f, headRy * 0.72f)
          lineTo(gCx + headRx * 0.10f, headRy * 0.90f)
          quadTo(gCx, headRy * 0.96f, gCx - headRx * 0.10f, headRy * 0.90f)
          close()
        }
        canvas.drawPath(goatee, fillPaint)
      } else {
        val beardPath = if (rig.isFrontView) {
          Path().apply {
            moveTo(-headRx * 0.92f, headRy * 0.14f)
            quadTo(-headRx * 0.45f, headRy * 0.34f, 0f, headRy * 0.36f)
            quadTo(headRx * 0.45f, headRy * 0.34f, headRx * 0.92f, headRy * 0.14f)
            cubicTo(headRx * 0.90f, headRy * 0.80f, headRx * 0.45f, headRy * 1.12f, 0f, headRy * 1.08f)
            cubicTo(-headRx * 0.45f, headRy * 1.12f, -headRx * 0.90f, headRy * 0.80f, -headRx * 0.92f, headRy * 0.14f)
            close()
          }
        } else {
          Path().apply {
            moveTo(-headRx * 0.88f, headRy * 0.14f)
            quadTo(-headRx * 0.30f, headRy * 0.32f, headRx * 0.08f, headRy * 0.38f)
            lineTo(headRx * 0.52f, headRy * 0.36f)
            quadTo(headRx * 0.80f, headRy * 0.26f, headRx * 0.94f, headRy * 0.18f)
            cubicTo(headRx * 0.90f, headRy * 0.82f, headRx * 0.44f, headRy * 1.12f, 0f, headRy * 1.08f)
            cubicTo(-headRx * 0.62f, headRy * 1.04f, -headRx * 0.96f, headRy * 0.62f, -headRx * 0.88f, headRy * 0.14f)
            close()
          }
        }
        canvas.drawPath(beardPath, fillPaint)
        canvas.drawPath(beardPath, outlinePaint)
      }
    }

    // Warm Rosy Cheek Blush (enhanced for Chubby Cute / Chibi Kawaii; sketched hatch for Hand-Drawn)
    val faceStyle = style.faceStyle
    if ((style.hasCheekBlush || faceStyle == FaceStyle.CHUBBY_CUTE || faceStyle == FaceStyle.CHIBI_KAWAII) && !style.hasBeard && faceStyle != FaceStyle.STICKMAN_SIMPLE && faceStyle != FaceStyle.MINIMAL_FLAT) {
      val blushAlpha = when (faceStyle) {
        FaceStyle.CHUBBY_CUTE, FaceStyle.CHIBI_KAWAII -> (108 * opacity).toInt()
        else -> (64 * opacity).toInt()
      }
      val blushScale = if (faceStyle == FaceStyle.CHUBBY_CUTE || faceStyle == FaceStyle.CHIBI_KAWAII) 1.24f else 1f
      fillPaint.color = Color.argb(blushAlpha, 244, 114, 148)
      val cL = if (rig.isFrontView) RectF(-headRx * 0.68f, headRy * 0.15f, -headRx * 0.34f, headRy * 0.34f)
      else RectF(-headRx * 0.22f, headRy * 0.15f, headRx * 0.12f, headRy * 0.34f)
      val cR = if (rig.isFrontView) RectF(headRx * 0.34f, headRy * 0.15f, headRx * 0.68f, headRy * 0.34f)
      else RectF(headRx * 0.42f, headRy * 0.15f, headRx * 0.72f, headRy * 0.33f)
      cL.inset(-cL.width() * (blushScale - 1f) * 0.45f, -cL.height() * (blushScale - 1f) * 0.4f)
      cR.inset(-cR.width() * (blushScale - 1f) * 0.45f, -cR.height() * (blushScale - 1f) * 0.4f)
      canvas.drawOval(cL, fillPaint)
      canvas.drawOval(cR, fillPaint)
      if (faceStyle == FaceStyle.HAND_DRAWN) {
        val hatchP = Paint(outlinePaint).apply {
          strokeWidth = (outlinePaint.strokeWidth * 0.48f).coerceAtLeast(0.9f)
          color = Color.argb((125 * opacity).toInt(), 219, 39, 119)
        }
        listOf(cL, cR).forEach { r ->
          for (i in 0..2) {
            val ox = r.left + r.width() * (0.2f + i * 0.3f)
            canvas.drawLine(ox - r.width() * 0.08f, r.bottom - r.height() * 0.18f, ox + r.width() * 0.10f, r.top + r.height() * 0.18f, hatchP)
          }
        }
      }
      fillPaint.alpha = alphaInt
    }

    // Subtle Elder Wrinkle Lines (Dada/Dadi)
    if (style.hasWrinkles) {
      val wrinklePaint = Paint(outlinePaint).apply {
        strokeWidth = (outlinePaint.strokeWidth * 0.52f).coerceAtLeast(1.0f)
        color = Color.argb((125 * opacity).toInt(), 110, 62, 42)
      }
      val wShift = if (rig.isFrontView) -headRx * 0.24f else 0f
      // Forehead worry lines
      canvas.drawArc(RectF(-headRx * 0.10f + wShift, -headRy * 0.56f, headRx * 0.56f + wShift, -headRy * 0.42f), 195f, 150f, false, wrinklePaint)
      canvas.drawArc(RectF(-headRx * 0.04f + wShift, -headRy * 0.46f, headRx * 0.50f + wShift, -headRy * 0.34f), 195f, 150f, false, wrinklePaint)
      // Laugh / cheek crease lines
      canvas.drawArc(RectF(-headRx * 0.28f + wShift, headRy * 0.22f, -headRx * 0.04f + wShift, headRy * 0.56f), 120f, 120f, false, wrinklePaint)
      canvas.drawArc(RectF(headRx * 0.56f + wShift, headRy * 0.22f, headRx * 0.80f + wShift, headRy * 0.56f), 290f, 120f, false, wrinklePaint)
    }

    // Hair / Caps / Crowns
    drawHairOrHeadgear(canvas, style.hairStyle, headRx, headRy, hair, hairShade, hairHi, accent, alphaInt, fillPaint, outlinePaint, rig.isFrontView)
    if (style.artStyle == CharacterArtStyle.ANIME_MANGA && !isHeadgear && style.hairStyle !in setOf(HairStyle.BALD, HairStyle.BALD_SIDE_TUFTS, HairStyle.SHIKHA_BALD)) {
      val sheenP = Paint(highlightPaint).apply {
        color = Color.argb((115 * opacity).toInt(), 255, 255, 255)
        strokeWidth = (headRy * 0.08f).coerceAtLeast(2.2f)
        strokeCap = Paint.Cap.ROUND
      }
      canvas.drawArc(RectF(-headRx * 0.66f, -headRy * 0.88f, headRx * 0.66f, -headRy * 0.26f), 205f, 130f, false, sheenP)
    }

    val faceCenterX = if (rig.isFrontView) 0f else headRx * 0.26f
    if (style.hasTilak) {
      fillPaint.color = Color.argb(alphaInt, 220, 38, 38)
      canvas.drawRoundRect(RectF(faceCenterX - headRx * 0.06f, -headRy * 0.45f, faceCenterX + headRx * 0.06f, -headRy * 0.18f), 4f, 4f, fillPaint)
    }
    if (style.hasBindi) {
      fillPaint.color = Color.argb(alphaInt, 225, 29, 72)
      canvas.drawCircle(faceCenterX, -headRy * 0.22f, headRx * 0.085f, fillPaint)
    }

    // Eyes adapted to FaceStyle (default cartoon untouched; blinking & SURPRISED work for all styles)
    val eyeY = -headRy * 0.05f
    val leftEyeX = if (rig.isFrontView) -headRx * 0.36f else -headRx * 0.04f
    val rightEyeX = if (rig.isFrontView) headRx * 0.36f else headRx * 0.48f
    val dotR = headRx * if (isKid) 0.128f else 0.102f

    if (rig.isBlinking) {
      val blinkP = Paint(featureInkPaint).apply { strokeWidth = (featureInkPaint.strokeWidth * 1.15f) }
      canvas.drawArc(RectF(leftEyeX - dotR * 1.25f, eyeY - dotR * 0.4f, leftEyeX + dotR * 1.25f, eyeY + dotR * 0.9f), 15f, 150f, false, blinkP)
      canvas.drawArc(RectF(rightEyeX - dotR * 1.35f, eyeY - dotR * 0.4f, rightEyeX + dotR * 1.35f, eyeY + dotR * 0.9f), 15f, 150f, false, blinkP)
    } else if (rig.expression == FacialExpression.SURPRISED) {
      // Wide shocked comic eyes for SHOCKED / SURPRISED
      fillPaint.color = Color.argb(alphaInt, 255, 255, 255)
      canvas.drawCircle(leftEyeX, eyeY, dotR * 1.38f, fillPaint)
      canvas.drawCircle(leftEyeX, eyeY, dotR * 1.38f, featureInkPaint)
      canvas.drawCircle(rightEyeX, eyeY, dotR * 1.52f, fillPaint)
      canvas.drawCircle(rightEyeX, eyeY, dotR * 1.52f, featureInkPaint)
      fillPaint.color = Color.argb(alphaInt, 16, 18, 24)
      canvas.drawCircle(leftEyeX + if (rig.isFrontView) 0f else dotR * 0.15f, eyeY, dotR * 0.65f, fillPaint)
      canvas.drawCircle(rightEyeX + if (rig.isFrontView) 0f else dotR * 0.15f, eyeY, dotR * 0.72f, fillPaint)
    } else {
      when (faceStyle) {
        FaceStyle.DEFAULT_CARTOON -> {
          fillPaint.color = Color.argb(alphaInt, 16, 18, 24)
          val rDotRatio = if (rig.isFrontView) 0.95f else 1.02f
          canvas.drawOval(RectF(leftEyeX - dotR * 0.95f, eyeY - dotR * 1.12f, leftEyeX + dotR * 0.95f, eyeY + dotR * 1.12f), fillPaint)
          canvas.drawOval(RectF(rightEyeX - dotR * rDotRatio, eyeY - dotR * 1.15f, rightEyeX + dotR * rDotRatio, eyeY + dotR * 1.15f), fillPaint)
          fillPaint.color = Color.argb((210 * opacity).toInt(), 255, 255, 255)
          canvas.drawCircle(leftEyeX - dotR * 0.25f, eyeY - dotR * 0.38f, dotR * 0.26f, fillPaint)
          canvas.drawCircle(rightEyeX - dotR * 0.25f, eyeY - dotR * 0.38f, dotR * 0.28f, fillPaint)
        }
        FaceStyle.CHUBBY_CUTE -> {
          val er = dotR * 1.24f
          listOf(leftEyeX, rightEyeX).forEach { ex ->
            fillPaint.color = Color.argb(alphaInt, 22, 24, 34)
            canvas.drawCircle(ex, eyeY, er, fillPaint)
            fillPaint.color = Color.argb((235 * opacity).toInt(), 255, 255, 255)
            canvas.drawCircle(ex - er * 0.30f, eyeY - er * 0.32f, er * 0.34f, fillPaint)
            canvas.drawCircle(ex + er * 0.26f, eyeY + er * 0.28f, er * 0.16f, fillPaint)
          }
        }
        FaceStyle.STICKMAN_SIMPLE -> {
          fillPaint.color = Color.argb(alphaInt, 15, 23, 42)
          canvas.drawCircle(leftEyeX, eyeY, dotR * 0.78f, fillPaint)
          canvas.drawCircle(rightEyeX, eyeY, dotR * 0.78f, fillPaint)
        }
        FaceStyle.HAND_DRAWN -> {
          val inkP = Paint(featureInkPaint).apply { strokeWidth = (featureInkPaint.strokeWidth * 0.9f).coerceAtLeast(1.2f) }
          listOf(leftEyeX, rightEyeX).forEachIndexed { idx, ex ->
            val p = Path().apply {
              addOval(RectF(ex - dotR * 1.05f, eyeY - dotR * 1.2f, ex + dotR * 1.05f, eyeY + dotR * 1.2f), Path.Direction.CW)
            }
            fillPaint.color = Color.argb(alphaInt, 28, 25, 23)
            canvas.drawPath(p, fillPaint)
            drawArtOutline(canvas, p, inkP, CharacterArtStyle.HAND_DRAWN_SKETCH, seed = idx + 3.1f)
            fillPaint.color = Color.argb((220 * opacity).toInt(), 255, 255, 255)
            canvas.drawCircle(ex - dotR * 0.25f, eyeY - dotR * 0.34f, dotR * 0.26f, fillPaint)
          }
        }
        FaceStyle.ANIME_EYES -> {
          val ew = dotR * 1.72f
          val eh = dotR * 1.88f
          val lashP = Paint(featureInkPaint).apply { strokeWidth = (featureInkPaint.strokeWidth * 1.65f).coerceAtLeast(2.2f); strokeCap = Paint.Cap.ROUND }
          listOf(leftEyeX, rightEyeX).forEach { ex ->
            val sclera = RectF(ex - ew * 0.85f, eyeY - eh * 0.78f, ex + ew * 0.85f, eyeY + eh * 0.82f)
            fillPaint.color = Color.argb(alphaInt, 255, 255, 255)
            canvas.drawOval(sclera, fillPaint)
            val iris = RectF(ex - ew * 0.56f, eyeY - eh * 0.56f, ex + ew * 0.56f, eyeY + eh * 0.66f)
            fillPaint.color = darken(accent, 0.72f)
            canvas.drawOval(iris, fillPaint)
            fillPaint.color = Color.argb(alphaInt, 15, 23, 42)
            canvas.drawCircle(ex, eyeY - eh * 0.04f, ew * 0.32f, fillPaint)
            fillPaint.color = Color.argb((240 * opacity).toInt(), 255, 255, 255)
            canvas.drawCircle(ex - ew * 0.26f, eyeY - eh * 0.30f, ew * 0.24f, fillPaint)
            canvas.drawCircle(ex + ew * 0.24f, eyeY + eh * 0.28f, ew * 0.13f, fillPaint)
            canvas.drawArc(sclera, 195f, 150f, false, lashP)
          }
        }
        FaceStyle.CHIBI_KAWAII -> {
          val ew = dotR * 1.75f
          val eh = dotR * 2.02f
          listOf(leftEyeX, rightEyeX).forEach { ex ->
            val eRect = RectF(ex - ew * 0.82f, eyeY - eh * 0.78f, ex + ew * 0.82f, eyeY + eh * 0.78f)
            fillPaint.color = Color.argb(alphaInt, 24, 24, 38)
            canvas.drawOval(eRect, fillPaint)
            fillPaint.color = lighten(accent, 1.25f)
            canvas.drawOval(RectF(ex - ew * 0.52f, eyeY + eh * 0.12f, ex + ew * 0.52f, eyeY + eh * 0.68f), fillPaint)
            fillPaint.color = Color.argb((245 * opacity).toInt(), 255, 255, 255)
            canvas.drawCircle(ex - ew * 0.26f, eyeY - eh * 0.28f, ew * 0.32f, fillPaint)
            canvas.drawCircle(ex + ew * 0.28f, eyeY + eh * 0.12f, ew * 0.15f, fillPaint)
            canvas.drawCircle(ex - ew * 0.08f, eyeY + eh * 0.34f, ew * 0.10f, fillPaint)
          }
        }
        FaceStyle.RETRO_PIE -> {
          val ew = dotR * 1.18f
          val eh = dotR * 1.95f
          val pieStart = if (rig.flipX) 195f else 285f
          listOf(leftEyeX, rightEyeX).forEach { ex ->
            val eRect = RectF(ex - ew, eyeY - eh * 0.85f, ex + ew, eyeY + eh * 0.85f)
            fillPaint.color = Color.argb(alphaInt, 18, 18, 22)
            canvas.drawOval(eRect, fillPaint)
            fillPaint.color = skinLight
            canvas.drawArc(eRect, pieStart, 56f, true, fillPaint)
          }
        }
        FaceStyle.BOLD_COMIC -> {
          val ew = dotR * 1.56f
          val eh = dotR * 1.44f
          val boldP = Paint(featureInkPaint).apply { strokeWidth = (featureInkPaint.strokeWidth * 1.35f).coerceAtLeast(1.8f) }
          listOf(leftEyeX, rightEyeX).forEach { ex ->
            val eRect = RectF(ex - ew * 0.86f, eyeY - eh * 0.72f, ex + ew * 0.86f, eyeY + eh * 0.76f)
            fillPaint.color = Color.argb(alphaInt, 255, 255, 255)
            canvas.drawOval(eRect, fillPaint)
            canvas.drawOval(eRect, boldP)
            fillPaint.color = Color.argb(alphaInt, 15, 23, 42)
            canvas.drawCircle(ex + (if (rig.isFrontView) 0f else dotR * 0.22f), eyeY, dotR * 0.62f, fillPaint)
          }
        }
        FaceStyle.MINIMAL_FLAT -> {
          fillPaint.color = Color.argb(alphaInt, 20, 22, 30)
          canvas.drawCircle(leftEyeX, eyeY, dotR * 0.68f, fillPaint)
          canvas.drawCircle(rightEyeX, eyeY, dotR * 0.68f, fillPaint)
        }
      }
    }
    fillPaint.alpha = alphaInt
    fillPaint.shader = null

    if (style.hasSunglasses) {
      val isChunkyShades = isChibiPark
      val frameStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.style = Paint.Style.STROKE
        this.strokeWidth = (h * (if (isChunkyShades) 0.022f else 0.014f)).coerceIn(2.2f, 8.2f)
        this.color = accent
        this.strokeJoin = Paint.Join.ROUND
      }
      val lensPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.style = Paint.Style.FILL
        this.color = Color.argb((if (isChunkyShades) 196 else 212 * 1), 36, 38, 56).let {
          Color.argb((Color.alpha(it) * opacity).toInt().coerceIn(0, 255), 42, 46, 62)
        }
      }
      val padW = if (isChunkyShades) 2.55f else 2.05f
      val padH = if (isChunkyShades) 2.35f else 1.85f
      val cornerR = if (isChunkyShades) headRx * 0.16f else 10f
      val glL = RectF(leftEyeX - dotR * padW, eyeY - dotR * padH, leftEyeX + dotR * (padW - 0.12f), eyeY + dotR * (padH + 0.18f))
      val glR = RectF(rightEyeX - dotR * (padW - 0.12f), eyeY - dotR * padH, rightEyeX + dotR * padW, eyeY + dotR * (padH + 0.18f))
      canvas.drawRoundRect(glL, cornerR, cornerR, lensPaint)
      canvas.drawRoundRect(glR, cornerR, cornerR, lensPaint)
      canvas.drawRoundRect(glL, cornerR, cornerR, frameStroke)
      canvas.drawRoundRect(glR, cornerR, cornerR, frameStroke)
      canvas.drawLine(glL.right, eyeY - dotR * 0.45f, glR.left, eyeY - dotR * 0.45f, frameStroke)
      if (!rig.isFrontView) {
        canvas.drawLine(-headRx * 0.88f, eyeY - dotR * 0.55f, glL.left, eyeY - dotR * 0.35f, frameStroke)
      }
      canvas.drawLine(glL.left + 5f, glL.top + 6f, glL.left + 12f, glL.top + 14f, highlightPaint)
      canvas.drawLine(glR.left + 5f, glR.top + 6f, glR.left + 12f, glR.top + 14f, highlightPaint)
    } else if (style.hasGlasses) {
      val wire = Paint(featureInkPaint).apply {
        strokeWidth = (featureInkPaint.strokeWidth * 0.85f)
        color = Color.argb(alphaInt, 36, 44, 62)
      }
      canvas.drawCircle(leftEyeX, eyeY, dotR * 2.0f, wire)
      canvas.drawCircle(rightEyeX, eyeY, dotR * (if (rig.isFrontView) 2.0f else 2.15f), wire)
      canvas.drawLine(leftEyeX + dotR * 2.0f, eyeY, rightEyeX - dotR * 2.0f, eyeY, wire)
      if (!rig.isFrontView) {
        canvas.drawLine(-headRx * 0.86f, eyeY - dotR * 0.35f, leftEyeX - dotR * 2.0f, eyeY, wire)
      }
    }

    // Softly Curved Expressive Eyebrows (hidden on MINIMAL_FLAT and TRIBE_STICK unless angry/sad/surprised)
    val showBrows = (faceStyle != FaceStyle.MINIMAL_FLAT && !isTribeStick) || rig.expression in setOf(FacialExpression.ANGRY, FacialExpression.SAD, FacialExpression.SURPRISED)
    if (showBrows) {
      val browY = eyeY - headRy * (if (faceStyle == FaceStyle.ANIME_EYES || faceStyle == FaceStyle.CHIBI_KAWAII) 0.28f else 0.23f)
      val browTilt = when (rig.expression) {
        FacialExpression.ANGRY -> 0.12f * headRy
        FacialExpression.SAD -> -0.10f * headRy
        FacialExpression.SURPRISED -> -0.13f * headRy
        FacialExpression.HAPPY -> -0.04f * headRy
        else -> 0f
      }
      val browArch = headRy * (if (faceStyle == FaceStyle.RETRO_PIE) 0.13f else 0.085f)
      val browWidthMult = when (faceStyle) {
        FaceStyle.BOLD_COMIC -> 1.85f
        FaceStyle.RETRO_PIE -> 1.45f
        FaceStyle.STICKMAN_SIMPLE -> 0.92f
        else -> 1.24f
      }
      val browPaint = Paint(featureInkPaint).apply { strokeWidth = featureInkPaint.strokeWidth * browWidthMult }
      val browL = Path().apply {
        moveTo(leftEyeX - dotR * 1.45f, browY - browTilt * 0.6f)
        quadTo(leftEyeX, browY - browArch + browTilt * 0.1f, leftEyeX + dotR * 1.45f, browY + browTilt)
      }
      val browR = Path().apply {
        moveTo(rightEyeX - dotR * 1.50f, browY + browTilt)
        quadTo(rightEyeX, browY - browArch + browTilt * 0.1f, rightEyeX + dotR * 1.50f, browY - browTilt * 0.6f)
      }
      val browArt = if (faceStyle == FaceStyle.HAND_DRAWN) CharacterArtStyle.HAND_DRAWN_SKETCH else style.artStyle
      drawArtOutline(canvas, browL, browPaint, browArt, seed = 6.1f)
      drawArtOutline(canvas, browR, browPaint, browArt, seed = 6.7f)
    }

    // Nose adapted to FaceStyle
    if (faceStyle != FaceStyle.STICKMAN_SIMPLE && faceStyle != FaceStyle.MINIMAL_FLAT) {
      if (faceStyle == FaceStyle.CHUBBY_CUTE) {
        fillPaint.color = darken(skinShade, 0.92f)
        val nx = if (rig.isFrontView) 0f else headRx * 0.28f
        canvas.drawOval(RectF(nx - headRx * 0.07f, eyeY + headRy * 0.14f, nx + headRx * 0.07f, eyeY + headRy * 0.24f), fillPaint)
      } else if (faceStyle == FaceStyle.ANIME_EYES || faceStyle == FaceStyle.CHIBI_KAWAII) {
        val nx = if (rig.isFrontView) 0f else headRx * 0.27f
        canvas.drawLine(nx, eyeY + headRy * 0.14f, nx + (if (rig.isFrontView) 0f else headRx * 0.06f), eyeY + headRy * 0.22f, featureInkPaint)
      } else {
        val nosePath = if (rig.isFrontView) {
          Path().apply {
            moveTo(0f, eyeY + headRy * 0.10f)
            quadTo(headRx * 0.10f, eyeY + headRy * 0.25f, -headRx * 0.06f, eyeY + headRy * 0.28f)
          }
        } else {
          Path().apply {
            moveTo(headRx * 0.26f, eyeY + headRy * 0.08f)
            quadTo(headRx * 0.48f, eyeY + headRy * 0.22f, headRx * 0.25f, eyeY + headRy * 0.28f)
          }
        }
        drawArtOutline(canvas, nosePath, featureInkPaint, if (faceStyle == FaceStyle.HAND_DRAWN) CharacterArtStyle.HAND_DRAWN_SKETCH else style.artStyle, seed = 7.4f)
      }
    }

    if (style.hasMoustache) {
      fillPaint.color = facialHairColor
      val mxShift = if (rig.isFrontView) -headRx * 0.26f else 0f
      canvas.drawOval(RectF((-headRx * 0.02f) + mxShift, headRy * 0.30f, headRx * 0.28f + mxShift, headRy * 0.43f), fillPaint)
      canvas.drawOval(RectF(headRx * 0.24f + mxShift, headRy * 0.30f, headRx * 0.56f + mxShift, headRy * 0.43f), fillPaint)
    }

    // Rule 4: Mouth anchored strictly to lower face center, safely clear of the nose
    val mouthX = if (rig.isFrontView) 0f else headRx * 0.20f
    val mouthY = headRy * 0.57f
    val mouthW = headRx * 0.32f
    val effectiveMouth = if (rig.mouthShape != MouthShape.CLOSED) {
      rig.mouthShape
    } else {
      when (rig.expression) {
        FacialExpression.SURPRISED -> MouthShape.ROUND_O
        FacialExpression.HAPPY -> MouthShape.SMILE_E
        else -> MouthShape.CLOSED
      }
    }

    when (effectiveMouth) {
      MouthShape.CLOSED -> when (rig.expression) {
        FacialExpression.HAPPY -> {
          if (faceStyle == FaceStyle.CHIBI_KAWAII || faceStyle == FaceStyle.CHUBBY_CUTE) {
            val catSmile = Path().apply {
              moveTo(mouthX - mouthW * 0.85f, mouthY - headRy * 0.02f)
              quadTo(mouthX - mouthW * 0.42f, mouthY + headRy * 0.16f, mouthX, mouthY)
              quadTo(mouthX + mouthW * 0.42f, mouthY + headRy * 0.16f, mouthX + mouthW * 0.85f, mouthY - headRy * 0.02f)
            }
            canvas.drawPath(catSmile, featureInkPaint)
          } else {
            canvas.drawArc(RectF(mouthX - mouthW, mouthY - mouthW * 0.45f, mouthX + mouthW, mouthY + mouthW * 0.55f), 10f, 160f, false, featureInkPaint)
          }
        }
        FacialExpression.SAD, FacialExpression.ANGRY -> canvas.drawArc(RectF(mouthX - mouthW, mouthY, mouthX + mouthW, mouthY + mouthW * 0.72f), 200f, 140f, false, featureInkPaint)
        else -> {
          if (faceStyle == FaceStyle.MINIMAL_FLAT) {
            canvas.drawLine(mouthX - mouthW * 0.48f, mouthY, mouthX + mouthW * 0.48f, mouthY, featureInkPaint)
          } else if (faceStyle == FaceStyle.CHIBI_KAWAII) {
            val wSmile = Path().apply {
              moveTo(mouthX - mouthW * 0.62f, mouthY)
              quadTo(mouthX - mouthW * 0.31f, mouthY + headRy * 0.10f, mouthX, mouthY)
              quadTo(mouthX + mouthW * 0.31f, mouthY + headRy * 0.10f, mouthX + mouthW * 0.62f, mouthY)
            }
            canvas.drawPath(wSmile, featureInkPaint)
          } else if (faceStyle == FaceStyle.HAND_DRAWN) {
            val mp = Path().apply {
              addArc(RectF(mouthX - mouthW * 0.72f, mouthY - headRy * 0.045f, mouthX + mouthW * 0.72f, mouthY + headRy * 0.055f), 15f, 150f)
            }
            drawArtOutline(canvas, mp, featureInkPaint, CharacterArtStyle.HAND_DRAWN_SKETCH, seed = 8.9f)
          } else if (isTribeStick) {
            canvas.drawArc(RectF(mouthX - mouthW * 0.78f, mouthY - headRy * 0.14f, mouthX + mouthW * 0.78f, mouthY + headRy * 0.11f), 14f, 152f, false, featureInkPaint)
          } else {
            canvas.drawArc(RectF(mouthX - mouthW * 0.72f, mouthY - headRy * 0.045f, mouthX + mouthW * 0.72f, mouthY + headRy * 0.055f), 15f, 150f, false, featureInkPaint)
          }
        }
      }
      MouthShape.SMALL_OPEN -> {
        fillPaint.color = Color.argb(alphaInt, 125, 26, 38)
        val rect = RectF(mouthX - mouthW * 0.68f, mouthY - headRy * 0.06f, mouthX + mouthW * 0.68f, mouthY + headRy * 0.11f)
        canvas.drawOval(rect, fillPaint)
        canvas.drawOval(rect, featureInkPaint)
      }
      MouthShape.WIDE_OPEN -> {
        fillPaint.color = Color.argb(alphaInt, 132, 22, 36)
        val rect = RectF(mouthX - mouthW * 0.88f, mouthY - headRy * 0.08f, mouthX + mouthW * 0.88f, mouthY + headRy * 0.23f)
        canvas.drawOval(rect, fillPaint)
        // Upper white teeth strip + pink tongue
        fillPaint.color = Color.argb(alphaInt, 250, 250, 252)
        canvas.drawArc(RectF(rect.left + rect.width() * 0.15f, rect.top, rect.right - rect.width() * 0.15f, rect.top + rect.height() * 0.45f), 0f, 180f, true, fillPaint)
        fillPaint.color = Color.argb(alphaInt, 235, 95, 110)
        canvas.drawArc(RectF(rect.left + rect.width() * 0.2f, rect.top + rect.height() * 0.45f, rect.right - rect.width() * 0.2f, rect.bottom), 180f, 180f, true, fillPaint)
        canvas.drawOval(rect, featureInkPaint)
      }
      MouthShape.ROUND_O -> {
        fillPaint.color = Color.argb(alphaInt, 112, 20, 32)
        val r = headRy * 0.125f
        canvas.drawCircle(mouthX, mouthY + r * 0.15f, r, fillPaint)
        canvas.drawCircle(mouthX, mouthY + r * 0.15f, r, featureInkPaint)
      }
      MouthShape.SMILE_E -> {
        fillPaint.color = Color.argb(alphaInt, 250, 250, 252)
        val rect = RectF(mouthX - mouthW * 0.9f, mouthY - headRy * 0.05f, mouthX + mouthW * 0.9f, mouthY + headRy * 0.13f)
        canvas.drawRoundRect(rect, 8f, 8f, fillPaint)
        canvas.drawRoundRect(rect, 8f, 8f, featureInkPaint)
      }
    }

    canvas.restore()
  }

  private fun drawHairOrHeadgear(
    canvas: Canvas,
    hairStyle: HairStyle,
    headRx: Float,
    headRy: Float,
    hair: Int,
    hairShade: Int,
    hairHi: Int,
    accent: Int,
    alphaInt: Int,
    fillPaint: Paint,
    outlinePaint: Paint,
    isFrontView: Boolean = false,
  ) {
    when (hairStyle) {
      HairStyle.TURBAN_PAGRI, HairStyle.SAFA_GROOM -> {
        fillPaint.color = hair
        canvas.drawOval(RectF(-headRx * 1.18f, -headRy * 1.28f, headRx * 1.12f, -headRy * 0.25f), fillPaint)
        canvas.drawOval(RectF(-headRx * 1.18f, -headRy * 1.28f, headRx * 1.12f, -headRy * 0.25f), outlinePaint)
        fillPaint.color = hairShade
        canvas.drawOval(RectF(-headRx * 0.92f, -headRy * 1.00f, headRx * 0.92f, -headRy * 0.44f), fillPaint)
        fillPaint.color = hairHi
        canvas.drawOval(RectF(-headRx * 0.64f, -headRy * 1.22f, headRx * 0.56f, -headRy * 0.76f), fillPaint)
        if (hairStyle == HairStyle.SAFA_GROOM) {
          fillPaint.color = accent
          val badgeX = if (isFrontView) 0f else headRx * 0.30f
          canvas.drawCircle(badgeX, -headRy * 0.85f, headRx * 0.16f, fillPaint)
          canvas.drawCircle(badgeX, -headRy * 0.85f, headRx * 0.16f, outlinePaint)
        }
      }
      HairStyle.POLICE_CAP, HairStyle.ARMY_HELMET -> {
        fillPaint.color = hair
        canvas.drawArc(RectF(-headRx * 1.08f, -headRy * 1.32f, headRx * 1.08f, -headRy * 0.18f), 180f, 180f, true, fillPaint)
        canvas.drawArc(RectF(-headRx * 1.08f, -headRy * 1.32f, headRx * 1.08f, -headRy * 0.18f), 180f, 180f, true, outlinePaint)
        fillPaint.color = hairShade
        canvas.drawRoundRect(RectF(-headRx * 1.02f, -headRy * 0.48f, headRx * 1.02f, -headRy * 0.26f), 6f, 6f, fillPaint)
        if (hairStyle == HairStyle.POLICE_CAP) {
          fillPaint.color = Color.argb(alphaInt, 18, 22, 32)
          if (isFrontView) {
            canvas.drawRoundRect(RectF(-headRx * 0.96f, -headRy * 0.38f, headRx * 0.96f, -headRy * 0.16f), 12f, 12f, fillPaint)
            fillPaint.color = accent
            canvas.drawCircle(0f, -headRy * 0.78f, headRx * 0.13f, fillPaint)
          } else {
            canvas.drawRoundRect(RectF(-headRx * 0.08f, -headRy * 0.42f, headRx * 1.34f, -headRy * 0.22f), 8f, 8f, fillPaint)
            fillPaint.color = accent
            canvas.drawCircle(headRx * 0.22f, -headRy * 0.78f, headRx * 0.13f, fillPaint)
          }
        }
      }
      HairStyle.CROWN_RAJA -> {
        fillPaint.color = hair
        val crown = Path().apply {
          moveTo(-headRx * 0.85f, -headRy * 0.42f); lineTo(-headRx * 0.75f, -headRy * 1.24f)
          lineTo(-headRx * 0.35f, -headRy * 0.80f); lineTo(0f, -headRy * 1.36f)
          lineTo(headRx * 0.35f, -headRy * 0.80f); lineTo(headRx * 0.75f, -headRy * 1.24f)
          lineTo(headRx * 0.85f, -headRy * 0.42f); close()
        }
        canvas.drawPath(crown, fillPaint)
        canvas.drawPath(crown, outlinePaint)
        fillPaint.color = accent
        canvas.drawCircle(0f, -headRy * 0.78f, headRx * 0.10f, fillPaint)
      }
      HairStyle.GANDHI_CAP -> {
        fillPaint.color = hair
        val cap = Path().apply {
          moveTo(-headRx * 0.96f, -headRy * 0.36f)
          quadTo(-headRx * 0.80f, -headRy * 1.05f, -headRx * 0.48f, -headRy * 1.14f)
          quadTo(headRx * 0.16f, -headRy * 1.06f, headRx * 0.74f, -headRy * 1.00f)
          quadTo(headRx * 0.94f, -headRy * 0.72f, headRx * 0.92f, -headRy * 0.36f); close()
        }
        canvas.drawPath(cap, fillPaint); canvas.drawPath(cap, outlinePaint)
        fillPaint.color = hairShade
        canvas.drawRoundRect(RectF(-headRx * 0.90f, -headRy * 0.50f, headRx * 0.90f, -headRy * 0.34f), 6f, 6f, fillPaint)
      }
      HairStyle.BALD -> Unit
      HairStyle.SPIKY_STANDING -> {
        fillPaint.color = hair
        val spiky = Path().apply {
          moveTo(-headRx * 1.04f, -headRy * 0.08f)
          lineTo(-headRx * 1.18f, -headRy * 0.65f); lineTo(-headRx * 0.88f, -headRy * 0.82f)
          lineTo(-headRx * 0.96f, -headRy * 1.36f); lineTo(-headRx * 0.52f, -headRy * 1.02f)
          lineTo(-headRx * 0.42f, -headRy * 1.54f); lineTo(-headRx * 0.08f, -headRy * 1.08f)
          lineTo(headRx * 0.14f, -headRy * 1.58f); lineTo(headRx * 0.38f, -headRy * 1.06f)
          lineTo(headRx * 0.72f, -headRy * 1.38f); lineTo(headRx * 0.70f, -headRy * 0.88f)
          lineTo(headRx * 1.05f, -headRy * 0.68f); lineTo(headRx * 0.92f, -headRy * 0.24f)
          quadTo(headRx * 0.32f, -headRy * 0.56f, -headRx * 0.24f, -headRy * 0.42f)
          quadTo(-headRx * 0.72f, -headRy * 0.36f, -headRx * 1.04f, -headRy * 0.08f)
          close()
        }
        canvas.drawPath(spiky, fillPaint)
        canvas.drawPath(spiky, outlinePaint)
      }
      HairStyle.MESSY_TOUSLED -> {
        fillPaint.color = hair
        val tousled = Path().apply {
          moveTo(-headRx * 1.08f, headRy * 0.14f)
          cubicTo(-headRx * 1.24f, -headRy * 0.48f, -headRx * 1.02f, -headRy * 1.22f, -headRx * 0.28f, -headRy * 1.26f)
          lineTo(-headRx * 0.08f, -headRy * 1.08f); lineTo(headRx * 0.26f, -headRy * 1.30f)
          quadTo(headRx * 0.96f, -headRy * 1.04f, headRx * 1.06f, -headRy * 0.38f)
          lineTo(headRx * 0.68f, -headRy * 0.32f); lineTo(headRx * 0.48f, -headRy * 0.58f)
          lineTo(headRx * 0.24f, -headRy * 0.28f); lineTo(-headRx * 0.06f, -headRy * 0.54f)
          lineTo(-headRx * 0.36f, -headRy * 0.24f); lineTo(-headRx * 0.66f, -headRy * 0.44f)
          quadTo(-headRx * 0.82f, -headRy * 0.05f, -headRx * 1.08f, headRy * 0.14f)
          close()
        }
        canvas.drawPath(tousled, fillPaint)
        canvas.drawPath(tousled, outlinePaint)
      }
      HairStyle.TIED_HAIR -> {
        // Tied man-bun / choti topknot at crown back + headband
        fillPaint.color = hair
        canvas.drawCircle(-headRx * 0.44f, -headRy * 1.18f, headRx * 0.30f, fillPaint)
        canvas.drawCircle(-headRx * 0.44f, -headRy * 1.18f, headRx * 0.30f, outlinePaint)
        val sleek = Path().apply {
          moveTo(-headRx * 1.02f, -headRy * 0.06f)
          cubicTo(-headRx * 1.04f, -headRy * 0.72f, -headRx * 0.46f, -headRy * 1.12f, headRx * 0.10f, -headRy * 1.08f)
          cubicTo(headRx * 0.72f, -headRy * 1.02f, headRx * 0.96f, -headRy * 0.54f, headRx * 0.90f, -headRy * 0.22f)
          quadTo(headRx * 0.32f, -headRy * 0.62f, -headRx * 0.24f, -headRy * 0.44f)
          quadTo(-headRx * 0.72f, -headRy * 0.34f, -headRx * 1.02f, -headRy * 0.06f)
          close()
        }
        canvas.drawPath(sleek, fillPaint); canvas.drawPath(sleek, outlinePaint)
        fillPaint.color = accent
        canvas.drawRoundRect(RectF(-headRx * 0.66f, -headRy * 1.08f, -headRx * 0.24f, -headRy * 0.90f), 4f, 4f, fillPaint)
      }
      HairStyle.WOMAN_LONG_CURLY -> {
        fillPaint.color = hair
        val waveCrown = Path().apply {
          moveTo(-headRx * 1.06f, headRy * 0.24f)
          cubicTo(-headRx * 1.16f, -headRy * 0.64f, -headRx * 0.52f, -headRy * 1.18f, headRx * 0.08f, -headRy * 1.16f)
          cubicTo(headRx * 0.74f, -headRy * 1.12f, headRx * 1.06f, -headRy * 0.56f, headRx * 0.94f, -headRy * 0.16f)
          quadTo(headRx * 0.52f, -headRy * 0.64f, headRx * 0.04f, -headRy * 0.48f)
          quadTo(-headRx * 0.56f, -headRy * 0.32f, -headRx * 0.80f, headRy * 0.34f)
          close()
        }
        canvas.drawPath(waveCrown, fillPaint)
        canvas.drawPath(waveCrown, outlinePaint)
      }
      HairStyle.WOMAN_BRAID_GAJRA -> {
        fillPaint.color = hair
        canvas.drawArc(RectF(-headRx * 1.02f, -headRy * 1.12f, headRx * 1.02f, -headRy * 0.16f), 180f, 180f, true, fillPaint)
        canvas.drawArc(RectF(-headRx * 1.02f, -headRy * 1.12f, headRx * 1.02f, -headRy * 0.16f), 180f, 180f, true, outlinePaint)
        canvas.drawCircle(-headRx * 0.98f, -headRy * 0.16f, headRx * 0.32f, fillPaint)
        canvas.drawCircle(-headRx * 0.98f, -headRy * 0.16f, headRx * 0.32f, outlinePaint)
        // White jasmine Gajra beads curving around bun
        fillPaint.color = Color.argb(alphaInt, 255, 255, 255)
        for (gi in 0..3) {
          val gy = -headRy * 0.38f + gi * headRy * 0.15f
          canvas.drawCircle(-headRx * 0.78f - gi * headRx * 0.04f, gy, headRx * 0.085f, fillPaint)
          canvas.drawCircle(-headRx * 0.78f - gi * headRx * 0.04f, gy, headRx * 0.085f, outlinePaint)
        }
      }
      HairStyle.WOMAN_HIGH_BUN -> {
        fillPaint.color = hair
        canvas.drawCircle(-headRx * 0.18f, -headRy * 1.24f, headRx * 0.38f, fillPaint)
        canvas.drawCircle(-headRx * 0.18f, -headRy * 1.24f, headRx * 0.38f, outlinePaint)
        fillPaint.color = accent
        canvas.drawRoundRect(RectF(-headRx * 0.52f, -headRy * 1.02f, headRx * 0.16f, -headRy * 0.88f), 6f, 6f, fillPaint)
        fillPaint.color = hair
        canvas.drawArc(RectF(-headRx * 1.02f, -headRy * 1.08f, headRx * 1.02f, -headRy * 0.14f), 180f, 180f, true, fillPaint)
        canvas.drawArc(RectF(-headRx * 1.02f, -headRy * 1.08f, headRx * 1.02f, -headRy * 0.14f), 180f, 180f, true, outlinePaint)
      }
      HairStyle.SHIKHA_BALD -> {
        fillPaint.color = hair
        canvas.drawCircle(-headRx * 0.65f, -headRy * 0.72f, headRx * 0.22f, fillPaint)
        canvas.drawCircle(-headRx * 0.65f, -headRy * 0.72f, headRx * 0.22f, outlinePaint)
      }
      HairStyle.BALD_SIDE_TUFTS -> {
        fillPaint.color = hair
        val tuft = Path().apply {
          moveTo(-headRx * 1.04f, -headRy * 0.08f)
          quadTo(-headRx * 1.08f, -headRy * 0.60f, -headRx * 0.58f, -headRy * 0.78f)
          quadTo(-headRx * 0.72f, -headRy * 0.42f, -headRx * 0.76f, -headRy * 0.06f)
          close()
        }
        canvas.drawPath(tuft, fillPaint)
        canvas.drawPath(tuft, outlinePaint)
        canvas.drawCircle(headRx * 0.88f, -headRy * 0.32f, headRx * 0.14f, fillPaint)
        canvas.drawCircle(headRx * 0.88f, -headRy * 0.32f, headRx * 0.14f, outlinePaint)
      }
      HairStyle.BRAID_BUN -> {
        fillPaint.color = hair
        canvas.drawArc(RectF(-headRx * 1.00f, -headRy * 1.08f, headRx * 1.00f, -headRy * 0.14f), 180f, 180f, true, fillPaint)
        canvas.drawArc(RectF(-headRx * 1.00f, -headRy * 1.08f, headRx * 1.00f, -headRy * 0.14f), 180f, 180f, true, outlinePaint)
        canvas.drawCircle(-headRx * 1.02f, -headRy * 0.18f, headRx * 0.34f, fillPaint)
        canvas.drawCircle(-headRx * 1.02f, -headRy * 0.18f, headRx * 0.34f, outlinePaint)
      }
      HairStyle.PONYTAIL -> {
        fillPaint.color = hair
        val cap = Path().apply {
          moveTo(-headRx * 1.02f, -headRy * 0.08f)
          cubicTo(-headRx * 1.04f, -headRy * 0.72f, -headRx * 0.44f, -headRy * 1.14f, headRx * 0.06f, -headRy * 1.12f)
          cubicTo(headRx * 0.68f, -headRy * 1.10f, headRx * 0.98f, -headRy * 0.58f, headRx * 0.90f, -headRy * 0.22f)
          quadTo(headRx * 0.36f, -headRy * 0.68f, -headRx * 0.18f, -headRy * 0.44f)
          quadTo(-headRx * 0.72f, -headRy * 0.36f, -headRx * 1.02f, -headRy * 0.08f)
          close()
        }
        canvas.drawPath(cap, fillPaint)
        canvas.drawPath(cap, outlinePaint)
      }
      HairStyle.MESSY_KID -> {
        fillPaint.color = hair
        val messy = Path().apply {
          moveTo(-headRx * 1.02f, -headRy * 0.08f)
          quadTo(-headRx * 1.16f, -headRy * 0.78f, -headRx * 0.66f, -headRy * 1.08f)
          lineTo(-headRx * 0.34f, -headRy * 1.28f); lineTo(-headRx * 0.04f, -headRy * 1.04f)
          lineTo(headRx * 0.24f, -headRy * 1.32f); lineTo(headRx * 0.48f, -headRy * 1.04f)
          quadTo(headRx * 0.98f, -headRy * 0.82f, headRx * 0.94f, -headRy * 0.26f)
          lineTo(headRx * 0.46f, -headRy * 0.52f); lineTo(headRx * 0.14f, -headRy * 0.36f)
          lineTo(-headRx * 0.18f, -headRy * 0.54f); lineTo(-headRx * 0.62f, -headRy * 0.32f)
          close()
        }
        canvas.drawPath(messy, fillPaint)
        canvas.drawPath(messy, outlinePaint)
      }
      HairStyle.MOHAWK_HERO -> {
        fillPaint.color = hair
        val spikes = Path().apply {
          moveTo(-headRx * 0.85f, -headRy * 0.35f); lineTo(-headRx * 0.35f, -headRy * 1.26f)
          lineTo(0f, -headRy * 0.88f); lineTo(headRx * 0.45f, -headRy * 1.30f)
          lineTo(headRx * 0.88f, -headRy * 0.35f); close()
        }
        canvas.drawPath(spikes, fillPaint); canvas.drawPath(spikes, outlinePaint)
      }
      HairStyle.SWEPT_SIDE_HAIR -> {
        fillPaint.color = hair
        val swept = Path().apply {
          moveTo(-headRx * 1.08f, headRy * 0.46f)
          cubicTo(-headRx * 1.20f, -headRy * 0.28f, -headRx * 0.92f, -headRy * 1.20f, 0f, -headRy * 1.16f)
          cubicTo(headRx * 0.68f, -headRy * 1.16f, headRx * 1.04f, -headRy * 0.66f, headRx * 0.94f, -headRy * 0.28f)
          quadTo(headRx * 0.26f, -headRy * 0.62f, -headRx * 0.34f, -headRy * 0.38f)
          quadTo(-headRx * 0.68f, headRy * 0.16f, -headRx * 0.78f, headRy * 0.58f)
          close()
        }
        canvas.drawPath(swept, fillPaint); canvas.drawPath(swept, outlinePaint)
      }
      HairStyle.LONG_STRAIGHT -> {
        fillPaint.color = hair
        val frontCap = Path().apply {
          moveTo(-headRx * 1.02f, headRy * 0.30f)
          cubicTo(-headRx * 1.04f, -headRy * 0.65f, -headRx * 0.52f, -headRy * 1.14f, headRx * 0.06f, -headRy * 1.12f)
          cubicTo(headRx * 0.68f, -headRy * 1.10f, headRx * 1.00f, -headRy * 0.56f, headRx * 0.92f, -headRy * 0.18f)
          quadTo(headRx * 0.42f, -headRy * 0.70f, 0f, -headRy * 0.58f)
          quadTo(-headRx * 0.50f, -headRy * 0.30f, -headRx * 0.76f, headRy * 0.42f)
          close()
        }
        canvas.drawPath(frontCap, fillPaint); canvas.drawPath(frontCap, outlinePaint)
      }
      HairStyle.REAL_BASEBALL_CAP -> {
        fillPaint.shader = LinearGradient(-headRx, -headRy * 1.2f, headRx, -headRy * 0.2f, hairHi, hairShade, Shader.TileMode.CLAMP)
        val dome = RectF(-headRx * 1.05f, -headRy * 1.24f, headRx * 1.02f, -headRy * 0.24f)
        canvas.drawArc(dome, 180f, 180f, true, fillPaint)
        fillPaint.shader = null
        canvas.drawArc(dome, 180f, 180f, true, outlinePaint)
        // Panel stitching & top button
        val seam = Paint(outlinePaint).apply { this.strokeWidth = (outlinePaint.strokeWidth * 0.5f).coerceAtLeast(1.1f) }
        canvas.drawArc(RectF(-headRx * 0.35f, -headRy * 1.22f, headRx * 0.35f, -headRy * 0.30f), 220f, 100f, false, seam)
        fillPaint.color = accent
        canvas.drawCircle(0f, -headRy * 1.24f, headRx * 0.08f, fillPaint)
        canvas.drawCircle(headRx * 0.36f, -headRy * 0.72f, headRx * 0.14f, fillPaint)
        canvas.drawCircle(headRx * 0.36f, -headRy * 0.72f, headRx * 0.14f, seam)
        // 3D curved front brim/visor (symmetrical rounded brim in Front view)
        val visor = if (isFrontView) {
          Path().apply {
            addRoundRect(RectF(-headRx * 0.94f, -headRy * 0.40f, headRx * 0.94f, -headRy * 0.14f), 14f, 14f, Path.Direction.CW)
          }
        } else {
          Path().apply {
            moveTo(-headRx * 0.08f, -headRy * 0.38f)
            quadTo(headRx * 0.88f, -headRy * 0.44f, headRx * 1.54f, -headRy * 0.24f)
            quadTo(headRx * 0.92f, -headRy * 0.14f, -headRx * 0.08f, -headRy * 0.22f)
            close()
          }
        }
        fillPaint.color = hairShade
        canvas.drawPath(visor, fillPaint)
        canvas.drawPath(visor, outlinePaint)
        // Rear strap arch
        fillPaint.color = hair
        canvas.drawRoundRect(RectF(-headRx * 1.06f, -headRy * 0.44f, -headRx * 0.65f, -headRy * 0.24f), 6f, 6f, fillPaint)
        canvas.drawRoundRect(RectF(-headRx * 1.06f, -headRy * 0.44f, -headRx * 0.65f, -headRy * 0.24f), 6f, 6f, outlinePaint)
      }
      HairStyle.REAL_GAMCHA_SAFA -> {
        // Real layered village cloth gamcha-safa with folds, stripes & dangling cloth tail
        fillPaint.color = hairShade
        val tail = Path().apply {
          moveTo(-headRx * 0.85f, -headRy * 0.30f)
          quadTo(-headRx * 1.32f, headRy * 0.05f, -headRx * 1.18f, headRy * 0.56f)
          lineTo(-headRx * 0.88f, headRy * 0.50f)
          quadTo(-headRx * 0.92f, headRy * 0.08f, -headRx * 0.62f, -headRy * 0.26f)
          close()
        }
        canvas.drawPath(tail, fillPaint); canvas.drawPath(tail, outlinePaint)
        fillPaint.shader = LinearGradient(-headRx * 1.2f, -headRy * 1.3f, headRx, -headRy * 0.3f, hairHi, hair, Shader.TileMode.CLAMP)
        val wrap1 = RectF(-headRx * 1.18f, -headRy * 1.28f, headRx * 1.10f, -headRy * 0.24f)
        canvas.drawOval(wrap1, fillPaint)
        fillPaint.shader = null
        canvas.drawOval(wrap1, outlinePaint)
        // Cross folds & gamcha stripes
        fillPaint.color = hair
        val fold = Path().apply {
          moveTo(-headRx * 1.08f, -headRy * 0.48f)
          quadTo(0f, -headRy * 1.08f, headRx * 1.05f, -headRy * 0.62f)
          quadTo(0f, -headRy * 0.72f, -headRx * 1.06f, -headRy * 0.30f)
          close()
        }
        canvas.drawPath(fold, fillPaint); canvas.drawPath(fold, outlinePaint)
        fillPaint.color = Color.argb(alphaInt, 248, 250, 252)
        canvas.drawRoundRect(RectF(-headRx * 0.82f, -headRy * 0.96f, headRx * 0.76f, -headRy * 0.82f), 4f, 4f, fillPaint)
        fillPaint.color = accent
        canvas.drawCircle(headRx * 0.52f, -headRy * 0.72f, headRx * 0.14f, fillPaint)
      }
      HairStyle.COWBOY_HAT -> {
        fillPaint.shader = LinearGradient(-headRx, -headRy * 1.4f, headRx, -headRy * 0.4f, hairHi, hairShade, Shader.TileMode.CLAMP)
        val crown = Path().apply {
          moveTo(-headRx * 0.78f, -headRy * 0.42f)
          lineTo(-headRx * 0.60f, -headRy * 1.28f)
          quadTo(-headRx * 0.25f, -headRy * 1.42f, 0f, -headRy * 1.18f)
          quadTo(headRx * 0.30f, -headRy * 1.42f, headRx * 0.62f, -headRy * 1.24f)
          lineTo(headRx * 0.78f, -headRy * 0.42f)
          close()
        }
        canvas.drawPath(crown, fillPaint)
        fillPaint.shader = null
        canvas.drawPath(crown, outlinePaint)
        fillPaint.color = accent
        canvas.drawRoundRect(RectF(-headRx * 0.76f, -headRy * 0.58f, headRx * 0.76f, -headRy * 0.40f), 4f, 4f, fillPaint)
        fillPaint.color = hair
        val brim = Path().apply {
          moveTo(-headRx * 1.38f, -headRy * 0.50f)
          quadTo(0f, -headRy * 0.12f, headRx * 1.44f, -headRy * 0.48f)
          quadTo(headRx * 0.85f, -headRy * 0.24f, 0f, -headRy * 0.28f)
          quadTo(-headRx * 0.85f, -headRy * 0.26f, -headRx * 1.38f, -headRy * 0.50f)
          close()
        }
        canvas.drawPath(brim, fillPaint); canvas.drawPath(brim, outlinePaint)
      }
      HairStyle.WINTER_BEANIE -> {
        fillPaint.color = accent
        canvas.drawCircle(0f, -headRy * 1.32f, headRx * 0.22f, fillPaint)
        canvas.drawCircle(0f, -headRy * 1.32f, headRx * 0.22f, outlinePaint)
        fillPaint.shader = LinearGradient(-headRx, -headRy * 1.2f, headRx, -headRy * 0.3f, hairHi, hair, Shader.TileMode.CLAMP)
        val dome = RectF(-headRx * 1.04f, -headRy * 1.26f, headRx * 1.04f, -headRy * 0.26f)
        canvas.drawArc(dome, 180f, 180f, true, fillPaint)
        fillPaint.shader = null
        canvas.drawArc(dome, 180f, 180f, true, outlinePaint)
        fillPaint.color = hairShade
        val cuff = RectF(-headRx * 1.08f, -headRy * 0.56f, headRx * 1.08f, -headRy * 0.22f)
        canvas.drawRoundRect(cuff, 14f, 14f, fillPaint); canvas.drawRoundRect(cuff, 14f, 14f, outlinePaint)
      }
      HairStyle.FLUFFY_BOB -> {
        fillPaint.color = hair
        val crown = Path().apply {
          moveTo(-headRx * 1.12f, headRy * 0.18f)
          cubicTo(-headRx * 1.26f, -headRy * 0.65f, -headRx * 0.65f, -headRy * 1.24f, 0f, -headRy * 1.20f)
          cubicTo(headRx * 0.72f, -headRy * 1.18f, headRx * 1.16f, -headRy * 0.58f, headRx * 1.04f, headRy * 0.12f)
          quadTo(headRx * 0.52f, -headRy * 0.62f, headRx * 0.08f, -headRy * 0.42f)
          quadTo(-headRx * 0.52f, -headRy * 0.36f, -headRx * 1.12f, headRy * 0.18f)
          close()
        }
        canvas.drawPath(crown, fillPaint); canvas.drawPath(crown, outlinePaint)
      }
      HairStyle.AFRO_CURLS -> {
        fillPaint.color = hair
        val puffs = listOf(
          Triple(-headRx * 0.85f, -headRy * 0.55f, headRx * 0.42f),
          Triple(-headRx * 0.48f, -headRy * 0.98f, headRx * 0.46f),
          Triple(0.05f * headRx, -headRy * 1.06f, headRx * 0.48f),
          Triple(headRx * 0.56f, -headRy * 0.86f, headRx * 0.44f),
          Triple(headRx * 0.88f, -headRy * 0.46f, headRx * 0.36f),
        )
        puffs.forEach { (px, py, pr) ->
          canvas.drawCircle(px, py, pr, fillPaint)
        }
        val afroRim = RectF(-headRx * 1.20f, -headRy * 1.38f, headRx * 1.16f, -headRy * 0.16f)
        canvas.drawArc(afroRim, 172f, 196f, false, outlinePaint)
      }
      HairStyle.CHEF_TOQUE -> {
        fillPaint.color = hair
        val puff = Path().apply {
          moveTo(-headRx * 0.92f, -headRy * 0.44f)
          cubicTo(-headRx * 1.28f, -headRy * 0.98f, -headRx * 0.88f, -headRy * 1.56f, -headRx * 0.25f, -headRy * 1.48f)
          quadTo(0f, -headRy * 1.68f, headRx * 0.34f, -headRy * 1.46f)
          cubicTo(headRx * 0.98f, -headRy * 1.52f, headRx * 1.22f, -headRy * 0.95f, headRx * 0.92f, -headRy * 0.44f)
          close()
        }
        canvas.drawPath(puff, fillPaint); canvas.drawPath(puff, outlinePaint)
        fillPaint.color = accent
        canvas.drawRoundRect(RectF(-headRx * 0.96f, -headRy * 0.54f, headRx * 0.96f, -headRy * 0.26f), 8f, 8f, fillPaint)
        canvas.drawRoundRect(RectF(-headRx * 0.96f, -headRy * 0.54f, headRx * 0.96f, -headRy * 0.26f), 8f, 8f, outlinePaint)
      }
      HairStyle.JESTER_HAT -> {
        // Left & right & center curved jester horns with golden bell tips
        fillPaint.color = hair
        val leftHorn = Path().apply {
          moveTo(-headRx * 0.82f, -headRy * 0.38f)
          cubicTo(-headRx * 1.42f, -headRy * 0.95f, -headRx * 1.48f, -headRy * 1.52f, -headRx * 1.22f, -headRy * 1.58f)
          quadTo(-headRx * 0.92f, -headRy * 1.18f, -headRx * 0.20f, -headRy * 0.72f)
          close()
        }
        canvas.drawPath(leftHorn, fillPaint); canvas.drawPath(leftHorn, outlinePaint)
        fillPaint.color = accent
        val rightHorn = Path().apply {
          moveTo(headRx * 0.82f, -headRy * 0.38f)
          cubicTo(headRx * 1.42f, -headRy * 0.95f, headRx * 1.48f, -headRy * 1.52f, headRx * 1.22f, -headRy * 1.58f)
          quadTo(headRx * 0.92f, -headRy * 1.18f, headRx * 0.20f, -headRy * 0.72f)
          close()
        }
        canvas.drawPath(rightHorn, fillPaint); canvas.drawPath(rightHorn, outlinePaint)
        fillPaint.color = hairHi
        val midHorn = Path().apply {
          moveTo(-headRx * 0.48f, -headRy * 0.50f)
          quadTo(0f, -headRy * 1.62f, headRx * 0.48f, -headRy * 0.50f)
          close()
        }
        canvas.drawPath(midHorn, fillPaint); canvas.drawPath(midHorn, outlinePaint)
        fillPaint.color = Color.argb(alphaInt, 250, 204, 21)
        listOf(-headRx * 1.22f to -headRy * 1.58f, headRx * 1.22f to -headRy * 1.58f, 0f to -headRy * 1.56f).forEach { (bx, by) ->
          canvas.drawCircle(bx, by, headRx * 0.16f, fillPaint)
          canvas.drawCircle(bx, by, headRx * 0.16f, outlinePaint)
        }
      }
      HairStyle.KNIGHT_HELMET -> {
        // Plume crest
        fillPaint.color = accent
        val plume = Path().apply {
          moveTo(-headRx * 0.35f, -headRy * 1.12f)
          cubicTo(-headRx * 0.65f, -headRy * 1.68f, headRx * 0.35f, -headRy * 1.72f, headRx * 0.58f, -headRy * 1.18f)
          close()
        }
        canvas.drawPath(plume, fillPaint); canvas.drawPath(plume, outlinePaint)
        fillPaint.shader = LinearGradient(-headRx, -headRy * 1.2f, headRx, -headRy * 0.2f, hairHi, hairShade, Shader.TileMode.CLAMP)
        val dome = RectF(-headRx * 1.08f, -headRy * 1.26f, headRx * 1.08f, -headRy * 0.18f)
        canvas.drawArc(dome, 180f, 180f, true, fillPaint)
        fillPaint.shader = null
        canvas.drawArc(dome, 180f, 180f, true, outlinePaint)
        fillPaint.color = hairShade
        canvas.drawRoundRect(RectF(-headRx * 1.02f, -headRy * 0.44f, headRx * 1.02f, -headRy * 0.22f), 8f, 8f, fillPaint)
        canvas.drawRoundRect(RectF(-headRx * 1.02f, -headRy * 0.44f, headRx * 1.02f, -headRy * 0.22f), 8f, 8f, outlinePaint)
      }
      HairStyle.SUPERHERO_MASK -> {
        fillPaint.color = hair
        val hairCap = Path().apply {
          moveTo(-headRx * 1.02f, -headRy * 0.08f)
          cubicTo(-headRx * 1.04f, -headRy * 0.72f, -headRx * 0.46f, -headRy * 1.14f, headRx * 0.08f, -headRy * 1.12f)
          cubicTo(headRx * 0.70f, -headRy * 1.10f, headRx * 0.98f, -headRy * 0.58f, headRx * 0.92f, -headRy * 0.22f)
          quadTo(headRx * 0.34f, -headRy * 0.64f, -headRx * 0.20f, -headRy * 0.44f)
          close()
        }
        canvas.drawPath(hairCap, fillPaint); canvas.drawPath(hairCap, outlinePaint)
        // Domino superhero mask framing both eyes (eyes render cleanly on top!)
        val mLeft = if (isFrontView) -headRx * 0.78f else -headRx * 0.36f
        val mRight = if (isFrontView) headRx * 0.78f else headRx * 0.86f
        fillPaint.color = accent
        val mask = Path().apply {
          moveTo(mLeft, -headRy * 0.22f)
          quadTo((mLeft + mRight) * 0.5f, -headRy * 0.34f, mRight, -headRy * 0.22f)
          quadTo(mRight + headRx * 0.08f, headRy * 0.04f, mRight - headRx * 0.08f, headRy * 0.14f)
          quadTo((mLeft + mRight) * 0.5f, headRy * 0.04f, mLeft + headRx * 0.08f, headRy * 0.14f)
          quadTo(mLeft - headRx * 0.08f, headRy * 0.04f, mLeft, -headRy * 0.22f)
          close()
        }
        canvas.drawPath(mask, fillPaint); canvas.drawPath(mask, outlinePaint)
        // Crisp bright eye openings inside mask so dot eyes stay vivid
        val leX = if (isFrontView) -headRx * 0.36f else -headRx * 0.04f
        val reX = if (isFrontView) headRx * 0.36f else headRx * 0.48f
        fillPaint.color = Color.argb(alphaInt, 255, 255, 255)
        canvas.drawOval(RectF(leX - headRx * 0.20f, -headRy * 0.17f, leX + headRx * 0.20f, headRy * 0.07f), fillPaint)
        canvas.drawOval(RectF(reX - headRx * 0.20f, -headRy * 0.17f, reX + headRx * 0.20f, headRy * 0.07f), fillPaint)
      }
      HairStyle.CAVEMAN_SHAG -> {
        fillPaint.color = hair
        val shagCap = Path().apply {
          moveTo(-headRx * 1.10f, headRy * 0.18f)
          cubicTo(-headRx * 1.24f, -headRy * 0.52f, -headRx * 0.96f, -headRy * 1.26f, -headRx * 0.15f, -headRy * 1.22f)
          lineTo(headRx * 0.12f, -headRy * 1.32f)
          cubicTo(headRx * 0.78f, -headRy * 1.18f, headRx * 1.12f, -headRy * 0.62f, headRx * 1.00f, -headRy * 0.18f)
          lineTo(headRx * 0.62f, -headRy * 0.34f)
          lineTo(headRx * 0.38f, -headRy * 0.56f)
          lineTo(headRx * 0.06f, -headRy * 0.28f)
          lineTo(-headRx * 0.28f, -headRy * 0.52f)
          lineTo(-headRx * 0.68f, -headRy * 0.26f)
          close()
        }
        canvas.drawPath(shagCap, fillPaint); canvas.drawPath(shagCap, outlinePaint)
      }
      HairStyle.SCIENTIST_WILD -> {
        fillPaint.color = hair
        val wild = Path().apply {
          moveTo(-headRx * 1.05f, -headRy * 0.05f)
          lineTo(-headRx * 1.48f, -headRy * 0.35f)
          lineTo(-headRx * 1.12f, -headRy * 0.65f)
          lineTo(-headRx * 1.38f, -headRy * 1.12f)
          lineTo(-headRx * 0.72f, -headRy * 0.94f)
          lineTo(-headRx * 0.42f, -headRy * 1.44f)
          lineTo(0f, -headRy * 0.98f)
          lineTo(headRx * 0.46f, -headRy * 1.38f)
          lineTo(headRx * 0.78f, -headRy * 0.88f)
          lineTo(headRx * 1.32f, -headRy * 0.72f)
          lineTo(headRx * 0.98f, -headRy * 0.32f)
          quadTo(headRx * 0.35f, -headRy * 0.56f, -headRx * 0.32f, -headRy * 0.44f)
          close()
        }
        canvas.drawPath(wild, fillPaint); canvas.drawPath(wild, outlinePaint)
        // Forehead mad-scientist cyan goggles
        val gShift = if (isFrontView) 0f else headRx * 0.18f
        fillPaint.color = accent
        canvas.drawRoundRect(RectF(-headRx * 0.88f, -headRy * 0.58f, headRx * 0.88f, -headRy * 0.44f), 5f, 5f, fillPaint)
        fillPaint.color = Color.argb(alphaInt, 165, 243, 252)
        canvas.drawCircle(gShift - headRx * 0.28f, -headRy * 0.54f, headRx * 0.24f, fillPaint)
        canvas.drawCircle(gShift - headRx * 0.28f, -headRy * 0.54f, headRx * 0.24f, outlinePaint)
        canvas.drawCircle(gShift + headRx * 0.28f, -headRy * 0.54f, headRx * 0.24f, fillPaint)
        canvas.drawCircle(gShift + headRx * 0.28f, -headRy * 0.54f, headRx * 0.24f, outlinePaint)
      }
      HairStyle.TRIBE_SPIKY_BLACK -> {
        // Wild thin radiating spikes fanning around the top & sides of the round head + wispy forehead bangs
        val spikeP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          this.style = Paint.Style.STROKE
          this.strokeCap = Paint.Cap.ROUND
          this.strokeJoin = Paint.Join.ROUND
          this.color = hair
          this.strokeWidth = (headRx * 0.11f).coerceIn(2.6f, 8.5f)
        }
        val fineSpikeP = Paint(spikeP).apply { this.strokeWidth = (spikeP.strokeWidth * 0.72f).coerceAtLeast(2.0f) }
        val r = maxOf(headRx, headRy) * 0.92f
        val angles = floatArrayOf(
          168f, 182f, 194f, 206f, 218f, 230f, 242f, 253f, 264f, 276f, 288f, 300f, 312f, 325f, 338f, 352f,
        )
        val lengths = floatArrayOf(
          0.36f, 0.56f, 0.68f, 0.48f, 0.76f, 0.52f, 0.80f, 0.54f, 0.74f, 0.60f, 0.72f, 0.46f, 0.64f, 0.44f, 0.34f, 0.24f,
        )
        val p = Path()
        angles.forEachIndexed { idx, deg ->
          val rad = deg * (PI.toFloat() / 180f)
          val bend = if (idx % 2 == 0) 0.08f else -0.07f
          val sx = cos(rad) * (r * 0.86f)
          val sy = sin(rad) * (r * 0.86f)
          val ex = cos(rad + bend) * (r * (0.98f + lengths[idx]))
          val ey = sin(rad + bend) * (r * (0.98f + lengths[idx]))
          p.reset()
          p.moveTo(sx, sy)
          p.quadTo(cos(rad) * (r * 1.15f), sin(rad) * (r * 1.15f), ex, ey)
          canvas.drawPath(p, if (idx % 3 == 0) fineSpikeP else spikeP)
        }
        // Thin dark hair band hugging top rim so spikes feel rooted on the head
        canvas.drawArc(RectF(-r * 0.94f, -r * 0.96f, r * 0.94f, r * 0.88f), 192f, 152f, false, spikeP)
        // Sparse wispy forehead bangs matching left character in reference image
        val bangShift = if (isFrontView) 0f else headRx * 0.08f
        val bangSpecs = listOf(
          Triple(-0.56f, -0.78f, -0.44f to -0.34f),
          Triple(-0.24f, -0.88f, -0.18f to -0.48f),
          Triple(0.08f, -0.88f, 0.16f to -0.50f),
          Triple(0.38f, -0.80f, 0.48f to -0.38f),
          Triple(0.64f, -0.64f, 0.72f to -0.26f),
        )
        bangSpecs.forEach { (sx, sy, endPt) ->
          canvas.drawLine(
            bangShift + headRx * sx, headRy * sy,
            bangShift + headRx * endPt.first, headRy * endPt.second,
            fineSpikeP,
          )
        }
      }
      HairStyle.TRIBE_MESSY_GREY -> {
        // Layered soft-spiky messy medium-grey hair cap matching center-left character
        val cap = Path().apply {
          moveTo(-headRx * 1.02f, headRy * 0.06f)
          lineTo(-headRx * 1.24f, -headRy * 0.10f)
          lineTo(-headRx * 1.04f, -headRy * 0.34f)
          lineTo(-headRx * 1.32f, -headRy * 0.56f)
          lineTo(-headRx * 1.00f, -headRy * 0.72f)
          lineTo(-headRx * 1.12f, -headRy * 1.06f)
          lineTo(-headRx * 0.66f, -headRy * 1.00f)
          lineTo(-headRx * 0.46f, -headRy * 1.34f)
          lineTo(-headRx * 0.14f, -headRy * 1.08f)
          lineTo(headRx * 0.10f, -headRy * 1.38f)
          lineTo(headRx * 0.38f, -headRy * 1.04f)
          lineTo(headRx * 0.74f, -headRy * 1.24f)
          lineTo(headRx * 0.84f, -headRy * 0.88f)
          lineTo(headRx * 1.16f, -headRy * 0.76f)
          lineTo(headRx * 0.98f, -headRy * 0.44f)
          lineTo(headRx * 1.18f, -headRy * 0.22f)
          lineTo(headRx * 0.92f, -headRy * 0.12f)
          // Uneven wispy bangs dipping lightly across upper forehead
          lineTo(headRx * 0.68f, -headRy * 0.46f)
          lineTo(headRx * 0.44f, -headRy * 0.34f)
          lineTo(headRx * 0.20f, -headRy * 0.62f)
          lineTo(-headRx * 0.04f, -headRy * 0.38f)
          lineTo(-headRx * 0.32f, -headRy * 0.64f)
          lineTo(-headRx * 0.58f, -headRy * 0.34f)
          lineTo(-headRx * 0.80f, -headRy * 0.50f)
          close()
        }
        fillPaint.color = hair
        canvas.drawPath(cap, fillPaint)
        canvas.drawPath(cap, outlinePaint)
        // Subtle inner tuft lines in darker grey for hand-drawn storybook texture
        val tuftP = Paint(outlinePaint).apply {
          this.strokeWidth = (outlinePaint.strokeWidth * 0.62f).coerceAtLeast(1.1f)
          this.color = darken(hair, 0.58f)
        }
        canvas.drawLine(-headRx * 0.42f, -headRy * 0.98f, -headRx * 0.34f, -headRy * 0.70f, tuftP)
        canvas.drawLine(headRx * 0.04f, -headRy * 1.04f, headRx * 0.08f, -headRy * 0.68f, tuftP)
        canvas.drawLine(headRx * 0.52f, -headRy * 0.92f, headRx * 0.46f, -headRy * 0.58f, tuftP)
      }
      HairStyle.TRIBE_SHAGGY_FULL -> {
        // Dense fuller spiky black hair cap matching center-right character
        val cap = Path().apply {
          moveTo(-headRx * 1.00f, headRy * 0.02f)
          lineTo(-headRx * 1.28f, -headRy * 0.24f)
          lineTo(-headRx * 1.02f, -headRy * 0.46f)
          lineTo(-headRx * 1.32f, -headRy * 0.74f)
          lineTo(-headRx * 0.96f, -headRy * 0.84f)
          lineTo(-headRx * 1.08f, -headRy * 1.22f)
          lineTo(-headRx * 0.64f, -headRy * 1.04f)
          lineTo(-headRx * 0.44f, -headRy * 1.40f)
          lineTo(-headRx * 0.12f, -headRy * 1.06f)
          lineTo(headRx * 0.16f, -headRy * 1.42f)
          lineTo(headRx * 0.42f, -headRy * 1.04f)
          lineTo(headRx * 0.78f, -headRy * 1.30f)
          lineTo(headRx * 0.84f, -headRy * 0.92f)
          lineTo(headRx * 1.18f, -headRy * 0.86f)
          lineTo(headRx * 0.98f, -headRy * 0.56f)
          lineTo(headRx * 1.16f, -headRy * 0.36f)
          lineTo(headRx * 0.86f, -headRy * 0.22f)
          // Short spiky bangs over forehead
          lineTo(headRx * 0.64f, -headRy * 0.48f)
          lineTo(headRx * 0.42f, -headRy * 0.38f)
          lineTo(headRx * 0.20f, -headRy * 0.58f)
          lineTo(-headRx * 0.04f, -headRy * 0.38f)
          lineTo(-headRx * 0.28f, -headRy * 0.58f)
          lineTo(-headRx * 0.54f, -headRy * 0.38f)
          lineTo(-headRx * 0.76f, -headRy * 0.54f)
          close()
        }
        fillPaint.color = hair
        canvas.drawPath(cap, fillPaint)
      }
      HairStyle.TRIBE_KID_TUFTS -> {
        // Sparse radiating cute spiky black tufts on top crown of kid's big round head
        val tuftP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          this.style = Paint.Style.STROKE
          this.strokeCap = Paint.Cap.ROUND
          this.color = hair
          this.strokeWidth = (headRx * 0.095f).coerceIn(2.2f, 6.8f)
        }
        val r = maxOf(headRx, headRy) * 0.90f
        val angles = floatArrayOf(212f, 226f, 239f, 252f, 265f, 279f, 292f, 306f, 322f)
        val lens = floatArrayOf(0.28f, 0.42f, 0.34f, 0.48f, 0.36f, 0.50f, 0.34f, 0.40f, 0.26f)
        angles.forEachIndexed { idx, deg ->
          val rad = deg * (PI.toFloat() / 180f)
          canvas.drawLine(
            cos(rad) * (r * 0.80f), sin(rad) * (r * 0.80f),
            cos(rad) * (r * (1.0f + lens[idx])), sin(rad) * (r * (1.0f + lens[idx])),
            tuftP,
          )
        }
        // Small crown base cap so tufts sit neatly on top
        fillPaint.color = hair
        canvas.drawArc(RectF(-r * 0.62f, -r * 1.00f, r * 0.62f, -r * 0.48f), 188f, 164f, true, fillPaint)
      }
      HairStyle.PARK_CURTAIN_SWEEP -> {
        // Cool swept-back black curtain hair with layered sweeping side locks (matches guy in screenshot)
        fillPaint.color = hair
        val top = Path().apply {
          moveTo(-headRx * 1.04f, headRy * 0.34f)
          cubicTo(-headRx * 1.24f, -headRy * 0.38f, -headRx * 1.12f, -headRy * 1.18f, -headRx * 0.28f, -headRy * 1.24f)
          cubicTo(headRx * 0.42f, -headRy * 1.28f, headRx * 1.08f, -headRy * 0.98f, headRx * 1.04f, -headRy * 0.22f)
          lineTo(headRx * 0.88f, -headRy * 0.48f)
          lineTo(headRx * 0.62f, -headRy * 0.72f)
          // Dramatic cool swoop across forehead leaving right eye/shades clear
          cubicTo(headRx * 0.14f, -headRy * 0.82f, -headRx * 0.46f, -headRy * 0.66f, -headRx * 0.78f, -headRy * 0.22f)
          cubicTo(-headRx * 0.92f, headRy * 0.04f, -headRx * 0.86f, headRy * 0.40f, -headRx * 0.76f, headRy * 0.64f)
          lineTo(-headRx * 1.02f, headRy * 0.56f)
          close()
        }
        canvas.drawPath(top, fillPaint)
        canvas.drawPath(top, outlinePaint)
        // Glossy subtle sweeping strand lines
        val sheen = Paint(outlinePaint).apply {
          this.strokeWidth = (outlinePaint.strokeWidth * 0.55f).coerceAtLeast(1.1f)
          this.color = lighten(hair, 1.85f)
        }
        canvas.drawArc(RectF(-headRx * 0.88f, -headRy * 1.08f, headRx * 0.48f, -headRy * 0.42f), 205f, 115f, false, sheen)
      }
      HairStyle.PARK_LONG_SIDE_SWEEP -> {
        // Long sweeping silky brown hair crown with soft forehead part & curved side locks (matches girl in screenshot)
        fillPaint.color = hair
        val bangs = Path().apply {
          moveTo(-headRx * 1.06f, headRy * 0.36f)
          cubicTo(-headRx * 1.18f, -headRy * 0.44f, -headRx * 0.98f, -headRy * 1.14f, -headRx * 0.08f, -headRy * 1.16f)
          cubicTo(headRx * 0.74f, -headRy * 1.16f, headRx * 1.12f, -headRy * 0.68f, headRx * 1.04f, headRy * 0.14f)
          // Gentle curved sweeping side part framing cheeks nicely
          lineTo(headRx * 0.86f, -headRy * 0.24f)
          cubicTo(headRx * 0.66f, -headRy * 0.58f, headRx * 0.22f, -headRy * 0.72f, -headRx * 0.04f, -headRy * 0.82f)
          cubicTo(-headRx * 0.34f, -headRy * 0.54f, -headRx * 0.74f, -headRy * 0.36f, -headRx * 0.88f, headRy * 0.08f)
          lineTo(-headRx * 0.96f, headRy * 0.46f)
          close()
        }
        canvas.drawPath(bangs, fillPaint)
        canvas.drawPath(bangs, outlinePaint)
        val strandP = Paint(outlinePaint).apply {
          this.strokeWidth = (outlinePaint.strokeWidth * 0.52f).coerceAtLeast(1.0f)
          this.color = darken(hair, 0.72f)
        }
        canvas.drawLine(-headRx * 0.06f, -headRy * 0.82f, headRx * 0.18f, -headRy * 0.56f, strandP)
        canvas.drawLine(-headRx * 0.08f, -headRy * 0.82f, -headRx * 0.48f, -headRy * 0.48f, strandP)
      }
      else -> {
        fillPaint.color = hair
        canvas.drawArc(RectF(-headRx * 1.02f, -headRy * 1.12f, headRx * 1.02f, -headRy * 0.12f), 180f, 180f, true, fillPaint)
        canvas.drawArc(RectF(-headRx * 1.02f, -headRy * 1.12f, headRx * 1.02f, -headRy * 0.12f), 180f, 180f, true, outlinePaint)
      }
    }
  }
}
