package com.example.studio.rig

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.studio.model.BoneId
import com.example.studio.model.CharacterRigStyle
import com.example.studio.model.CreatureSpecies
import com.example.studio.model.FacialExpression
import com.example.studio.model.MouthShape
import com.example.studio.model.RigBodyForm
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * High-detail vector cel-shaded renderer for rigged Quadrupeds (Wild & Domestic Animals),
 * Birds (Pakshi), and Insects (Kida Makode). Every bone is driven by [EvaluatedRigWorld] so
 * all procedural actions, IK dragging, blink, audio lip-sync, and prop linking work identically.
 */
object CreatureVectorRenderer {

  private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeCap = Paint.Cap.ROUND
    strokeJoin = Paint.Join.ROUND
  }
  private val featureStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeCap = Paint.Cap.ROUND
    strokeJoin = Paint.Join.ROUND
  }
  private val accentStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeCap = Paint.Cap.ROUND
    strokeJoin = Paint.Join.ROUND
  }

  private fun toAndroidColor(hex: Long, alphaMultiplier: Float): Int {
    val a = ((hex ushr 24) and 0xFF).toInt().takeIf { it > 0 } ?: 255
    val finalA = (a * alphaMultiplier).toInt().coerceIn(0, 255)
    val r = ((hex ushr 16) and 0xFF).toInt()
    val g = ((hex ushr 8) and 0xFF).toInt()
    val b = (hex and 0xFF).toInt()
    return Color.argb(finalA, r, g, b)
  }

  private fun darken(colorInt: Int, factor: Float = 0.78f): Int {
    val a = Color.alpha(colorInt)
    val r = (Color.red(colorInt) * factor).toInt().coerceIn(0, 255)
    val g = (Color.green(colorInt) * factor).toInt().coerceIn(0, 255)
    val b = (Color.blue(colorInt) * factor).toInt().coerceIn(0, 255)
    return Color.argb(a, r, g, b)
  }

  private fun lighten(colorInt: Int, factor: Float = 1.18f): Int {
    val a = Color.alpha(colorInt)
    val r = (Color.red(colorInt) * factor).toInt().coerceIn(0, 255)
    val g = (Color.green(colorInt) * factor).toInt().coerceIn(0, 255)
    val b = (Color.blue(colorInt) * factor).toInt().coerceIn(0, 255)
    return Color.argb(a, r, g, b)
  }

  private fun withAlpha(colorInt: Int, alpha01: Float): Int {
    val a = (Color.alpha(colorInt) * alpha01).toInt().coerceIn(0, 255)
    return Color.argb(a, Color.red(colorInt), Color.green(colorInt), Color.blue(colorInt))
  }

  fun drawCreature(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    style: CharacterRigStyle,
    h: Float,
    opacity: Float,
    alphaInt: Int,
  ) {
    fillPaint.shader = null
    fillPaint.colorFilter = null
    fillPaint.alpha = alphaInt
    val baseStrokeW = (h * 0.0110f).coerceIn(1.6f, 4.4f)
    val baseStrokeCol = Color.argb((244 * opacity).toInt().coerceIn(0, 255), 18, 20, 28)
    featureStrokePaint.strokeWidth = baseStrokeW
    featureStrokePaint.color = baseStrokeCol
    if (style.showOutline) {
      strokePaint.strokeWidth = baseStrokeW
      strokePaint.color = baseStrokeCol
    } else {
      strokePaint.strokeWidth = 0f
      strokePaint.color = Color.TRANSPARENT
      strokePaint.alpha = 0
    }

    when (style.bodyForm) {
      RigBodyForm.QUADRUPED -> drawQuadruped(canvas, rig, style, h, opacity, alphaInt)
      RigBodyForm.BIRD -> drawBird(canvas, rig, style, h, opacity, alphaInt)
      RigBodyForm.INSECT -> drawInsect(canvas, rig, style, h, opacity, alphaInt)
      RigBodyForm.HUMAN -> Unit
    }
  }

  private fun addTaperedSegmentPath(
    bone: BoneWorldTransform?,
    topRadius: Float,
    botRadius: Float,
    pad: Float = 0f,
    outCanvas: Canvas,
    paint: Paint,
  ) {
    if (bone == null) return
    val dx = bone.endX - bone.startX
    val dy = bone.endY - bone.startY
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val ang = atan2(dy, dx) * (180f / PI.toFloat())
    val tr = (topRadius + pad).coerceAtLeast(0.5f)
    val br = (botRadius + pad).coerceAtLeast(0.5f)
    outCanvas.save()
    outCanvas.translate(bone.startX, bone.startY)
    outCanvas.rotate(ang)
    val p = Path().apply {
      moveTo(0f, -tr)
      lineTo(len, -br)
      arcTo(RectF(len - br, -br, len + br, br), -90f, 180f)
      lineTo(0f, tr)
      arcTo(RectF(-tr, -tr, tr, tr), 90f, 180f)
      close()
    }
    outCanvas.drawPath(p, paint)
    outCanvas.restore()
  }

  private fun drawTaperedSegment(
    canvas: Canvas,
    bone: BoneWorldTransform?,
    topRadius: Float,
    botRadius: Float,
    color: Int,
  ) {
    if (bone == null) return
    if (strokePaint.alpha > 0 && strokePaint.strokeWidth > 0f) {
      val inkPad = strokePaint.strokeWidth.coerceAtLeast(1.2f)
      fillPaint.color = strokePaint.color
      addTaperedSegmentPath(bone, topRadius, botRadius, inkPad, canvas, fillPaint)
    }
    fillPaint.color = color
    addTaperedSegmentPath(bone, topRadius, botRadius, 0f, canvas, fillPaint)
  }

  private fun drawSeamlessLimbChain(
    canvas: Canvas,
    upper: BoneWorldTransform?,
    lower: BoneWorldTransform?,
    foot: BoneWorldTransform?,
    rTop: Float,
    rMid: Float,
    rBot: Float,
    limbColor: Int,
    footColor: Int,
    footRx: Float,
    footRy: Float,
  ) {
    if (strokePaint.alpha > 0 && strokePaint.strokeWidth > 0f) {
      val inkPad = strokePaint.strokeWidth.coerceAtLeast(1.2f)
      // Pass 1: Continuous outer silhouette outline ONLY (zero internal joint lines!)
      fillPaint.color = strokePaint.color
      addTaperedSegmentPath(upper, rTop, rMid, inkPad, canvas, fillPaint)
      addTaperedSegmentPath(lower, rMid, rBot, inkPad, canvas, fillPaint)
      if (foot != null && footRx > 0f && footRy > 0f) {
        canvas.drawOval(
          RectF(foot.endX - footRx - inkPad, foot.endY - footRy - inkPad, foot.endX + footRx + inkPad, foot.endY + footRy + inkPad),
          fillPaint,
        )
      }
    }
    // Pass 2: Seamless interior fill on top
    fillPaint.color = limbColor
    addTaperedSegmentPath(upper, rTop, rMid, 0f, canvas, fillPaint)
    addTaperedSegmentPath(lower, rMid, rBot, 0f, canvas, fillPaint)
    if (foot != null && footRx > 0f && footRy > 0f) {
      fillPaint.color = footColor
      canvas.drawOval(RectF(foot.endX - footRx, foot.endY - footRy, foot.endX + footRx, foot.endY + footRy), fillPaint)
    }
  }

  private fun drawCreatureEye(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    rig: EvaluatedRigWorld,
    alphaInt: Int,
    irisColor: Int = Color.argb(alphaInt, 45, 32, 22),
  ) {
    if (rig.isBlinking) {
      canvas.drawLine(cx - rx, cy, cx + rx, cy, featureStrokePaint)
      return
    }
    fillPaint.color = Color.argb(alphaInt, 255, 255, 255)
    val r = RectF(cx - rx, cy - ry, cx + rx, cy + ry)
    canvas.drawOval(r, fillPaint)
    canvas.drawOval(r, featureStrokePaint)
    fillPaint.color = irisColor
    canvas.drawCircle(cx + rx * 0.16f, cy, rx * 0.58f, fillPaint)
    fillPaint.color = Color.argb(alphaInt, 12, 14, 20)
    canvas.drawCircle(cx + rx * 0.20f, cy, rx * 0.36f, fillPaint)
    fillPaint.color = Color.argb(alphaInt, 255, 255, 255)
    canvas.drawCircle(cx - rx * 0.04f, cy - ry * 0.26f, rx * 0.21f, fillPaint)
    canvas.drawCircle(cx + rx * 0.34f, cy + ry * 0.20f, rx * 0.10f, fillPaint)
  }

  private fun drawMouthForCreature(
    canvas: Canvas,
    mx: Float,
    my: Float,
    mw: Float,
    mh: Float,
    rig: EvaluatedRigWorld,
    alphaInt: Int,
    showFangs: Boolean = false,
  ) {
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
        FacialExpression.HAPPY -> canvas.drawArc(RectF(mx - mw, my - mh * 0.5f, mx + mw, my + mh * 0.7f), 10f, 160f, false, featureStrokePaint)
        FacialExpression.SAD, FacialExpression.ANGRY -> canvas.drawArc(RectF(mx - mw, my, mx + mw, my + mh), 200f, 140f, false, featureStrokePaint)
        else -> canvas.drawArc(RectF(mx - mw * 0.65f, my - mh * 0.14f, mx + mw * 0.65f, my + mh * 0.20f), 15f, 150f, false, featureStrokePaint)
      }
      MouthShape.SMALL_OPEN -> {
        fillPaint.color = Color.argb(alphaInt, 115, 22, 34)
        val rect = RectF(mx - mw * 0.68f, my - mh * 0.38f, mx + mw * 0.68f, my + mh * 0.55f)
        canvas.drawOval(rect, fillPaint)
        canvas.drawOval(rect, featureStrokePaint)
      }
      MouthShape.WIDE_OPEN -> {
        fillPaint.color = Color.argb(alphaInt, 125, 20, 32)
        val rect = RectF(mx - mw * 0.88f, my - mh * 0.45f, mx + mw * 0.88f, my + mh * 1.1f)
        canvas.drawOval(rect, fillPaint)
        fillPaint.color = Color.argb(alphaInt, 238, 102, 118)
        canvas.drawArc(RectF(rect.left + rect.width() * 0.22f, rect.top + rect.height() * 0.48f, rect.right - rect.width() * 0.22f, rect.bottom), 180f, 180f, true, fillPaint)
        if (showFangs) {
          fillPaint.color = Color.argb(alphaInt, 250, 250, 250)
          val fL = Path().apply {
            moveTo(mx - mw * 0.5f, rect.top + mh * 0.1f)
            lineTo(mx - mw * 0.35f, rect.top + mh * 0.65f)
            lineTo(mx - mw * 0.2f, rect.top + mh * 0.1f)
            close()
          }
          val fR = Path().apply {
            moveTo(mx + mw * 0.2f, rect.top + mh * 0.1f)
            lineTo(mx + mw * 0.35f, rect.top + mh * 0.65f)
            lineTo(mx + mw * 0.5f, rect.top + mh * 0.1f)
            close()
          }
          canvas.drawPath(fL, fillPaint)
          canvas.drawPath(fR, fillPaint)
        }
        canvas.drawOval(rect, featureStrokePaint)
      }
      MouthShape.ROUND_O -> {
        fillPaint.color = Color.argb(alphaInt, 115, 20, 30)
        canvas.drawCircle(mx, my + mh * 0.25f, mw * 0.55f, fillPaint)
        canvas.drawCircle(mx, my + mh * 0.25f, mw * 0.55f, featureStrokePaint)
      }
      MouthShape.SMILE_E -> {
        fillPaint.color = Color.argb(alphaInt, 248, 250, 252)
        val rect = RectF(mx - mw * 0.85f, my - mh * 0.28f, mx + mw * 0.85f, my + mh * 0.55f)
        canvas.drawRoundRect(rect, 8f, 8f, fillPaint)
        canvas.drawRoundRect(rect, 8f, 8f, featureStrokePaint)
      }
    }
  }

  // ============================================================================================
  // 1. QUADRUPEDS (10 Jungli Janwar + 10 Paaltu Janwar)
  // ============================================================================================
  private fun drawQuadruped(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    style: CharacterRigStyle,
    h: Float,
    opacity: Float,
    alphaInt: Int,
  ) {
    val sp = style.creatureSpecies
    val coat = toAndroidColor(style.skinColorHex, opacity)
    val coatShade = darken(coat, 0.78f)
    val coatLight = lighten(coat, 1.10f)
    val belly = toAndroidColor(style.shirtColorHex, opacity)
    val pattern = toAndroidColor(style.pantsColorHex, opacity)
    val maneHorn = toAndroidColor(style.hairColorHex, opacity)
    val accent = toAndroidColor(style.accentColorHex, opacity)
    val hoofCol = toAndroidColor(style.shoeColorHex, opacity)
    val wf = style.widthFactor.coerceIn(0.55f, 1.75f)
    val ls = style.bodyBuild.limbScale * (0.65f + 0.35f * wf)
    val ts = style.bodyBuild.torsoScaleX * wf
    val dir = if (rig.flipX) -1f else 1f

    val limbThick = when (sp) {
      CreatureSpecies.ELEPHANT, CreatureSpecies.RHINO, CreatureSpecies.HIPPO -> 0.044f * h
      CreatureSpecies.BEAR, CreatureSpecies.BUFFALO, CreatureSpecies.YAK, CreatureSpecies.PANDA, CreatureSpecies.GORILLA -> 0.036f * h
      CreatureSpecies.DEER, CreatureSpecies.GIRAFFE, CreatureSpecies.GOAT, CreatureSpecies.CHEETAH,
      CreatureSpecies.LLAMA, CreatureSpecies.MULE -> 0.020f * h
      CreatureSpecies.RABBIT, CreatureSpecies.CAT, CreatureSpecies.PUPPY, CreatureSpecies.KITTEN, CreatureSpecies.HEDGEHOG -> 0.021f * h
      else -> 0.028f * h
    } * ls

    val quadFootRx = limbThick * (if (sp == CreatureSpecies.RABBIT || sp == CreatureSpecies.KANGAROO) 1.45f else 1.05f)
    val quadFootRy = limbThick * 0.68f
    val useCoatFoot = sp == CreatureSpecies.ELEPHANT || sp == CreatureSpecies.HIPPO || sp == CreatureSpecies.RHINO

    // 1. Far Hind & Front Legs (2-pass seamless union — zero knee/ankle/foot joint lines!)
    drawSeamlessLimbChain(
      canvas = canvas,
      upper = rig.bones[BoneId.UPPER_LEG_L],
      lower = rig.bones[BoneId.LOWER_LEG_L],
      foot = rig.bones[BoneId.FOOT_L],
      rTop = limbThick * 1.15f,
      rMid = limbThick * 0.85f,
      rBot = limbThick * 0.65f,
      limbColor = coatShade,
      footColor = if (useCoatFoot) coatShade else hoofCol,
      footRx = quadFootRx,
      footRy = quadFootRy,
    )
    drawSeamlessLimbChain(
      canvas = canvas,
      upper = rig.bones[BoneId.UPPER_ARM_L],
      lower = rig.bones[BoneId.LOWER_ARM_L],
      foot = rig.bones[BoneId.HAND_L],
      rTop = limbThick * 1.08f,
      rMid = limbThick * 0.82f,
      rBot = limbThick * 0.64f,
      limbColor = coatShade,
      footColor = if (useCoatFoot) coatShade else hoofCol,
      footRx = quadFootRx,
      footRy = quadFootRy,
    )

    val torso = rig.bones[BoneId.TORSO]
    val neck = rig.bones[BoneId.NECK]
    val head = rig.bones[BoneId.HEAD]

    // 2. Animated Tail rooted at Hip
    if (torso != null) {
      val wag = ((torso.worldAngleDeg) * 0.35f).coerceIn(-25f, 25f)
      canvas.save()
      canvas.translate(torso.startX, torso.startY)
      if (rig.flipX) canvas.scale(-1f, 1f)
      when (sp) {
        CreatureSpecies.RABBIT, CreatureSpecies.SHEEP, CreatureSpecies.DEER, CreatureSpecies.PANDA, CreatureSpecies.HEDGEHOG -> {
          fillPaint.color = belly
          canvas.drawCircle(-h * 0.045f, -h * 0.01f, h * 0.036f, fillPaint)
          canvas.drawCircle(-h * 0.045f, -h * 0.01f, h * 0.036f, strokePaint)
        }
        CreatureSpecies.PIG -> {
          accentStrokePaint.color = accent
          accentStrokePaint.strokeWidth = h * 0.013f
          val curl = Path().apply {
            moveTo(0f, 0f)
            cubicTo(-h * 0.05f, -h * 0.06f, -h * 0.10f, h * 0.02f, -h * 0.06f, h * 0.05f)
            quadTo(-h * 0.03f, h * 0.04f, -h * 0.09f, -h * 0.02f)
          }
          canvas.drawPath(curl, accentStrokePaint)
        }
        CreatureSpecies.FOX, CreatureSpecies.WOLF, CreatureSpecies.HYENA -> {
          val tailP = Path().apply {
            moveTo(0f, 0f)
            quadTo(-h * 0.14f, -h * 0.06f + wag * 0.6f, -h * 0.18f, h * 0.04f)
            quadTo(-h * 0.10f, h * 0.08f, 0f, h * 0.03f)
            close()
          }
          fillPaint.color = coat
          canvas.drawPath(tailP, fillPaint)
          canvas.drawPath(tailP, strokePaint)
          fillPaint.color = belly
          canvas.drawCircle(-h * 0.165f, h * 0.035f, h * 0.032f, fillPaint)
        }
        CreatureSpecies.HORSE, CreatureSpecies.MULE, CreatureSpecies.YAK -> {
          val tailP = Path().apply {
            moveTo(0f, 0f)
            quadTo(-h * 0.14f, -h * 0.02f, -h * 0.16f, h * 0.17f + wag)
            quadTo(-h * 0.08f, h * 0.14f, -h * 0.04f, h * 0.02f)
            close()
          }
          fillPaint.color = maneHorn
          canvas.drawPath(tailP, fillPaint)
          canvas.drawPath(tailP, strokePaint)
        }
        CreatureSpecies.KANGAROO -> {
          val tailP = Path().apply {
            moveTo(0f, 0f)
            quadTo(-h * 0.14f, h * 0.10f, -h * 0.24f, h * 0.08f + wag * 0.5f)
            quadTo(-h * 0.14f, h * 0.02f, 0f, -h * 0.02f)
            close()
          }
          fillPaint.color = coatShade
          canvas.drawPath(tailP, fillPaint)
          canvas.drawPath(tailP, strokePaint)
        }
        CreatureSpecies.BEAR, CreatureSpecies.GORILLA -> {
          fillPaint.color = coatShade
          canvas.drawCircle(-h * 0.03f, 0f, h * 0.026f, fillPaint)
          canvas.drawCircle(-h * 0.03f, 0f, h * 0.026f, strokePaint)
        }
        else -> {
          val tailPath = Path().apply {
            moveTo(0f, 0f)
            val ctrlY = if (sp == CreatureSpecies.MONKEY || sp == CreatureSpecies.CAT) -h * 0.16f else h * 0.08f
            val endX = if (sp == CreatureSpecies.MONKEY) -h * 0.19f else -h * 0.14f
            val endY = if (sp == CreatureSpecies.MONKEY || sp == CreatureSpecies.CAT) -h * 0.18f + wag else h * 0.14f + wag
            quadTo(-h * 0.10f, ctrlY, endX, endY)
          }
          accentStrokePaint.color = coatShade
          accentStrokePaint.strokeWidth = h * 0.022f
          canvas.drawPath(tailPath, accentStrokePaint)
          accentStrokePaint.color = coat
          accentStrokePaint.strokeWidth = h * 0.015f
          canvas.drawPath(tailPath, accentStrokePaint)
          if (sp == CreatureSpecies.LION || sp == CreatureSpecies.COW || sp == CreatureSpecies.BUFFALO || sp == CreatureSpecies.OX) {
            val tipX = -h * 0.14f
            val tipY = h * 0.14f + wag
            fillPaint.color = maneHorn
            canvas.drawOval(RectF(tipX - h * 0.024f, tipY - h * 0.016f, tipX + h * 0.024f, tipY + h * 0.026f), fillPaint)
            canvas.drawOval(RectF(tipX - h * 0.024f, tipY - h * 0.016f, tipX + h * 0.024f, tipY + h * 0.026f), strokePaint)
          }
        }
      }
      canvas.restore()
    }

    // 3. Quadruped Torso + Belly + Patterns
    if (torso != null) {
      val dx = torso.endX - torso.startX
      val dy = torso.endY - torso.startY
      val tLen = hypot(dx, dy).coerceAtLeast(16f)
      val ang = atan2(dy, dx) * (180f / PI.toFloat())
      val bodyRy = when (sp) {
        CreatureSpecies.ELEPHANT, CreatureSpecies.BUFFALO, CreatureSpecies.BEAR,
        CreatureSpecies.HIPPO, CreatureSpecies.RHINO, CreatureSpecies.YAK -> 0.125f * h
        CreatureSpecies.SHEEP, CreatureSpecies.COW, CreatureSpecies.OX, CreatureSpecies.PIG,
        CreatureSpecies.PANDA, CreatureSpecies.BULLOCK -> 0.108f * h
        CreatureSpecies.DEER, CreatureSpecies.GIRAFFE, CreatureSpecies.DOG, CreatureSpecies.CAT,
        CreatureSpecies.CHEETAH, CreatureSpecies.PUPPY, CreatureSpecies.KITTEN -> 0.076f * h
        else -> 0.092f * h
      } * ts

      if (rig.isFrontView) {
        // Front-facing chest barrel & underbelly
        val chestW = bodyRy * 1.12f
        val chestH = tLen * 0.72f
        canvas.save()
        canvas.translate((torso.startX + torso.endX) * 0.5f, (torso.startY + torso.endY) * 0.5f)
        canvas.rotate(ang + 90f)
        val chestRect = RectF(-chestW, -chestH, chestW, chestH)
        fillPaint.color = coat
        canvas.drawRoundRect(chestRect, chestW * 0.85f, chestW * 0.85f, fillPaint)
        fillPaint.color = belly
        canvas.drawOval(RectF(-chestW * 0.62f, -chestH * 0.45f, chestW * 0.62f, chestH * 0.88f), fillPaint)
        if (sp == CreatureSpecies.COW || sp == CreatureSpecies.CALF || sp == CreatureSpecies.PANDA) {
          fillPaint.color = pattern
          canvas.drawOval(RectF(-chestW * 0.78f, -chestH * 0.6f, -chestW * 0.25f, chestH * 0.1f), fillPaint)
          canvas.drawOval(RectF(chestW * 0.28f, -chestH * 0.3f, chestW * 0.76f, chestH * 0.4f), fillPaint)
        }
        canvas.drawRoundRect(chestRect, chestW * 0.85f, chestW * 0.85f, strokePaint)
        canvas.restore()
      } else {
      canvas.save()
      canvas.translate((torso.startX + torso.endX) * 0.5f, (torso.startY + torso.endY) * 0.5f)
      canvas.rotate(ang)
      if (rig.flipX) canvas.scale(1f, -1f)

      if (sp == CreatureSpecies.CAMEL) {
        fillPaint.color = coat
        val hump = RectF(-tLen * 0.34f, -bodyRy * 1.65f, tLen * 0.28f, -bodyRy * 0.25f)
        canvas.drawOval(hump, fillPaint)
        canvas.drawOval(hump, strokePaint)
      } else if (sp == CreatureSpecies.BULLOCK) {
        fillPaint.color = coat
        val hump = RectF(tLen * 0.02f, -bodyRy * 1.50f, tLen * 0.45f, -bodyRy * 0.30f)
        canvas.drawOval(hump, fillPaint)
        canvas.drawOval(hump, strokePaint)
      }

      val bodyRect = RectF(-tLen * 0.62f, -bodyRy, tLen * 0.62f, bodyRy)
      fillPaint.color = coat
      canvas.drawRoundRect(bodyRect, bodyRy * 0.9f, bodyRy * 0.9f, fillPaint)

      // Underbelly shading
      fillPaint.color = belly
      canvas.drawArc(RectF(-tLen * 0.45f, -bodyRy * 0.1f, tLen * 0.45f, bodyRy * 0.96f), 0f, 180f, true, fillPaint)

      // Species markings
      when (sp) {
        CreatureSpecies.TIGER, CreatureSpecies.ZEBRA -> {
          fillPaint.color = if (sp == CreatureSpecies.ZEBRA) maneHorn else accent
          for (i in -2..2) {
            val sxPos = i * tLen * 0.17f
            val stripe = Path().apply {
              moveTo(sxPos - tLen * 0.03f, -bodyRy * 0.92f)
              lineTo(sxPos + tLen * 0.03f, -bodyRy * 0.92f)
              lineTo(sxPos, bodyRy * 0.1f)
              close()
            }
            canvas.drawPath(stripe, fillPaint)
          }
        }
        CreatureSpecies.GIRAFFE, CreatureSpecies.CHEETAH, CreatureSpecies.LEOPARD, CreatureSpecies.HYENA -> {
          fillPaint.color = accent
          canvas.drawCircle(-tLen * 0.28f, -bodyRy * 0.42f, h * 0.018f, fillPaint)
          canvas.drawCircle(0f, -bodyRy * 0.30f, h * 0.020f, fillPaint)
          canvas.drawCircle(tLen * 0.26f, -bodyRy * 0.45f, h * 0.017f, fillPaint)
          canvas.drawCircle(-tLen * 0.12f, -bodyRy * 0.08f, h * 0.015f, fillPaint)
        }
        CreatureSpecies.COW, CreatureSpecies.CALF -> {
          fillPaint.color = pattern
          canvas.drawOval(RectF(-tLen * 0.32f, -bodyRy * 0.85f, -tLen * 0.02f, -bodyRy * 0.1f), fillPaint)
          canvas.drawOval(RectF(tLen * 0.10f, -bodyRy * 0.65f, tLen * 0.36f, bodyRy * 0.1f), fillPaint)
        }
        CreatureSpecies.PANDA -> {
          fillPaint.color = pattern
          canvas.drawRect(tLen * 0.05f, -bodyRy * 0.94f, tLen * 0.44f, bodyRy * 0.94f, fillPaint)
        }
        CreatureSpecies.KANGAROO -> {
          fillPaint.color = coatShade
          canvas.drawArc(RectF(tLen * 0.02f, bodyRy * 0.08f, tLen * 0.46f, bodyRy * 0.85f), 0f, 180f, true, fillPaint)
          canvas.drawArc(RectF(tLen * 0.02f, bodyRy * 0.08f, tLen * 0.46f, bodyRy * 0.85f), 0f, 180f, false, strokePaint)
        }
        CreatureSpecies.HEDGEHOG -> {
          fillPaint.color = maneHorn
          for (i in -3..2) {
            val sx = i * tLen * 0.14f
            val spike = Path().apply {
              moveTo(sx - tLen * 0.07f, -bodyRy * 0.65f)
              lineTo(sx - tLen * 0.02f, -bodyRy * 1.48f)
              lineTo(sx + tLen * 0.08f, -bodyRy * 0.65f)
              close()
            }
            canvas.drawPath(spike, fillPaint)
            canvas.drawPath(spike, strokePaint)
          }
        }
        CreatureSpecies.DEER -> {
          fillPaint.color = belly
          for (i in -2..1) {
            canvas.drawCircle(i * tLen * 0.16f, -bodyRy * 0.38f, h * 0.014f, fillPaint)
            canvas.drawCircle(i * tLen * 0.16f + tLen * 0.07f, -bodyRy * 0.18f, h * 0.011f, fillPaint)
          }
        }
        CreatureSpecies.SHEEP, CreatureSpecies.LLAMA -> {
          fillPaint.color = coatLight
          for (i in -2..2) {
            canvas.drawCircle(i * tLen * 0.21f, -bodyRy * 0.58f, bodyRy * 0.46f, fillPaint)
            canvas.drawCircle(i * tLen * 0.19f, bodyRy * 0.38f, bodyRy * 0.42f, fillPaint)
          }
        }
        CreatureSpecies.RHINO -> {
          canvas.drawLine(-tLen * 0.16f, -bodyRy * 0.85f, -tLen * 0.16f, bodyRy * 0.85f, strokePaint)
          canvas.drawLine(tLen * 0.22f, -bodyRy * 0.85f, tLen * 0.22f, bodyRy * 0.85f, strokePaint)
        }
        CreatureSpecies.CROCODILE -> {
          fillPaint.color = coatShade
          for (i in -3..2) {
            val sx = i * tLen * 0.15f
            val scute = Path().apply {
              moveTo(sx - tLen * 0.06f, -bodyRy * 0.82f)
              lineTo(sx, -bodyRy * 1.32f)
              lineTo(sx + tLen * 0.06f, -bodyRy * 0.82f)
              close()
            }
            canvas.drawPath(scute, fillPaint)
            canvas.drawPath(scute, strokePaint)
          }
        }
        else -> Unit
      }
      canvas.drawRoundRect(bodyRect, bodyRy * 0.9f, bodyRy * 0.9f, strokePaint)
      canvas.restore()
      }
    }

    // 4. Neck Segment
    if (neck != null) {
      val neckR = when (sp) {
        CreatureSpecies.GIRAFFE -> 0.032f * h
        CreatureSpecies.ELEPHANT, CreatureSpecies.OX, CreatureSpecies.BUFFALO, CreatureSpecies.LION -> 0.068f * h
        else -> 0.045f * h
      } * ts
      drawTaperedSegment(canvas, neck, neckR * 1.15f, neckR * 0.9f, coat)
      if (sp == CreatureSpecies.HORSE || sp == CreatureSpecies.ZEBRA) {
        // Neck mane strip
        accentStrokePaint.color = maneHorn
        accentStrokePaint.strokeWidth = h * 0.030f
        canvas.drawLine(
          neck.startX - dir * h * 0.03f, neck.startY,
          neck.endX - dir * h * 0.025f, neck.endY,
          accentStrokePaint,
        )
      }
    }

    // 5. Near Hind & Front Legs (2-pass seamless union — outer outline ONLY, zero knee/elbow/hip joint lines!)
    drawSeamlessLimbChain(
      canvas = canvas,
      upper = rig.bones[BoneId.UPPER_LEG_R],
      lower = rig.bones[BoneId.LOWER_LEG_R],
      foot = rig.bones[BoneId.FOOT_R],
      rTop = limbThick * 1.18f,
      rMid = limbThick * 0.88f,
      rBot = limbThick * 0.66f,
      limbColor = coat,
      footColor = if (useCoatFoot) coat else hoofCol,
      footRx = quadFootRx,
      footRy = quadFootRy,
    )
    drawSeamlessLimbChain(
      canvas = canvas,
      upper = rig.bones[BoneId.UPPER_ARM_R],
      lower = rig.bones[BoneId.LOWER_ARM_R],
      foot = rig.bones[BoneId.HAND_R],
      rTop = limbThick * 1.10f,
      rMid = limbThick * 0.84f,
      rBot = limbThick * 0.65f,
      limbColor = coat,
      footColor = if (useCoatFoot) coat else hoofCol,
      footRx = quadFootRx,
      footRy = quadFootRy,
    )

    // 6. Species Head + Ears + Horns/Mane/Trunk + Eyes + Lip-Sync Jaw
    if (head != null) {
      val headRx = when (sp) {
        CreatureSpecies.ELEPHANT -> 0.115f * h
        CreatureSpecies.LION, CreatureSpecies.BEAR, CreatureSpecies.BUFFALO -> 0.095f * h
        else -> 0.082f * h
      }
      val headRy = headRx * 0.82f
      val headAngle = atan2(head.endY - head.startY, head.endX - head.startX) * (180f / PI.toFloat())
      val cx = (head.startX + head.endX) * 0.5f
      val cy = (head.startY + head.endY) * 0.5f

      if (rig.isFrontView) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(headAngle + 90f)
        if (rig.flipX) canvas.scale(-1f, 1f)

        // Symmetrical Left & Right Ears
        fillPaint.color = coatShade
        when (sp) {
          CreatureSpecies.ELEPHANT -> {
            val eL = RectF(-headRx * 1.75f, -headRy * 0.75f, -headRx * 0.60f, headRy * 0.92f)
            val eR = RectF(headRx * 0.60f, -headRy * 0.75f, headRx * 1.75f, headRy * 0.92f)
            canvas.drawOval(eL, fillPaint); canvas.drawOval(eL, strokePaint)
            canvas.drawOval(eR, fillPaint); canvas.drawOval(eR, strokePaint)
            fillPaint.color = accent
            canvas.drawOval(RectF(-headRx * 1.50f, -headRy * 0.45f, -headRx * 0.72f, headRy * 0.62f), fillPaint)
            canvas.drawOval(RectF(headRx * 0.72f, -headRy * 0.45f, headRx * 1.50f, headRy * 0.62f), fillPaint)
          }
          CreatureSpecies.RABBIT -> {
            val eL = RectF(-headRx * 0.55f, -headRy * 2.5f, -headRx * 0.14f, -headRy * 0.55f)
            val eR = RectF(headRx * 0.14f, -headRy * 2.5f, headRx * 0.55f, -headRy * 0.55f)
            canvas.drawOval(eL, fillPaint); canvas.drawOval(eL, strokePaint)
            canvas.drawOval(eR, fillPaint); canvas.drawOval(eR, strokePaint)
          }
          else -> {
            val eL = RectF(-headRx * 0.98f, -headRy * 1.25f, -headRx * 0.48f, -headRy * 0.45f)
            val eR = RectF(headRx * 0.48f, -headRy * 1.25f, headRx * 0.98f, -headRy * 0.45f)
            canvas.drawOval(eL, fillPaint); canvas.drawOval(eL, strokePaint)
            canvas.drawOval(eR, fillPaint); canvas.drawOval(eR, strokePaint)
          }
        }
        // Lion Mane ring in front view
        if (sp == CreatureSpecies.LION) {
          fillPaint.color = maneHorn
          for (i in 0 until 12) {
            val a = (i / 12f) * 2f * PI.toFloat()
            canvas.drawCircle(cos(a) * headRx * 0.98f, sin(a) * headRy * 1.02f, headRx * 0.42f, fillPaint)
          }
          canvas.drawCircle(0f, 0f, headRx * 1.24f, strokePaint)
        }
        // Horns / Antlers in Front view
        if (sp in setOf(CreatureSpecies.COW, CreatureSpecies.OX, CreatureSpecies.BUFFALO, CreatureSpecies.GOAT, CreatureSpecies.YAK, CreatureSpecies.BULLOCK)) {
          fillPaint.color = maneHorn
          val hL = Path().apply { moveTo(-headRx * 0.55f, -headRy * 0.72f); quadTo(-headRx * 1.25f, -headRy * 1.45f, -headRx * 0.68f, -headRy * 1.65f); quadTo(-headRx * 0.80f, -headRy * 1.1f, -headRx * 0.35f, -headRy * 0.75f); close() }
          val hR = Path().apply { moveTo(headRx * 0.55f, -headRy * 0.72f); quadTo(headRx * 1.25f, -headRy * 1.45f, headRx * 0.68f, -headRy * 1.65f); quadTo(headRx * 0.80f, -headRy * 1.1f, headRx * 0.35f, -headRy * 0.75f); close() }
          canvas.drawPath(hL, fillPaint); canvas.drawPath(hL, strokePaint)
          canvas.drawPath(hR, fillPaint); canvas.drawPath(hR, strokePaint)
        }
        // Front Skull & Muzzle
        val fSkull = RectF(-headRx * 0.94f, -headRy, headRx * 0.94f, headRy)
        fillPaint.color = coat
        canvas.drawOval(fSkull, fillPaint); canvas.drawOval(fSkull, strokePaint)
        if (sp == CreatureSpecies.PANDA) {
          fillPaint.color = pattern
          canvas.drawOval(RectF(-headRx * 0.58f, -headRy * 0.35f, -headRx * 0.16f, headRy * 0.12f), fillPaint)
          canvas.drawOval(RectF(headRx * 0.16f, -headRy * 0.35f, headRx * 0.58f, headRy * 0.12f), fillPaint)
        }
        val fMuzzle = RectF(-headRx * 0.52f, -headRy * 0.06f, headRx * 0.52f, headRy * 0.78f)
        fillPaint.color = belly
        canvas.drawOval(fMuzzle, fillPaint); canvas.drawOval(fMuzzle, strokePaint)
        if (sp == CreatureSpecies.ELEPHANT) {
          fillPaint.color = Color.argb(alphaInt, 254, 249, 232)
          canvas.drawArc(RectF(-headRx * 0.65f, headRy * 0.18f, -headRx * 0.25f, headRy * 0.90f), 10f, 160f, true, fillPaint)
          canvas.drawArc(RectF(headRx * 0.25f, headRy * 0.18f, headRx * 0.65f, headRy * 0.90f), 10f, 160f, true, fillPaint)
          fillPaint.color = coat
          val fTrunk = RectF(-headRx * 0.18f, headRy * 0.12f, headRx * 0.18f, headRy * 1.48f)
          canvas.drawRoundRect(fTrunk, headRx * 0.16f, headRx * 0.16f, fillPaint)
          canvas.drawRoundRect(fTrunk, headRx * 0.16f, headRx * 0.16f, strokePaint)
        } else {
          fillPaint.color = accent
          canvas.drawOval(RectF(-headRx * 0.18f, headRy * 0.04f, headRx * 0.18f, headRy * 0.26f), fillPaint)
          drawMouthForCreature(canvas, 0f, headRy * 0.48f, headRx * 0.34f, headRy * 0.30f, rig, alphaInt, showFangs = sp in setOf(CreatureSpecies.LION, CreatureSpecies.TIGER, CreatureSpecies.WOLF, CreatureSpecies.DOG, CreatureSpecies.BEAR))
        }
        drawCreatureEye(canvas, -headRx * 0.38f, -headRy * 0.18f, headRx * 0.17f, headRy * 0.19f, rig, alphaInt)
        drawCreatureEye(canvas, headRx * 0.38f, -headRy * 0.18f, headRx * 0.17f, headRy * 0.19f, rig, alphaInt)
        canvas.restore()
      } else {
      canvas.save()
      canvas.translate(cx, cy)
      canvas.rotate(if (rig.flipX) headAngle + 180f else headAngle)
      if (rig.flipX) canvas.scale(-1f, 1f)
      // Align head forward horizontally in 3/4 view instead of pitching upward
      canvas.rotate(-4f)

      // Lion Mane
      if (sp == CreatureSpecies.LION) {
        fillPaint.color = maneHorn
        for (i in 0 until 10) {
          val a = (i / 10f) * 2f * PI.toFloat()
          canvas.drawCircle(cos(a) * headRx * 0.85f - headRx * 0.15f, sin(a) * headRy * 0.95f, headRx * 0.50f, fillPaint)
        }
        canvas.drawCircle(-headRx * 0.12f, 0f, headRx * 1.16f, strokePaint)
      }

      // Far Ear
      fillPaint.color = coatShade
      when (sp) {
        CreatureSpecies.RABBIT -> {
          val ear = RectF(-headRx * 0.45f, -headRy * 2.5f, -headRx * 0.05f, -headRy * 0.5f)
          canvas.drawOval(ear, fillPaint)
          canvas.drawOval(ear, strokePaint)
        }
        CreatureSpecies.ELEPHANT -> Unit // Big elephant ear drawn after head
        else -> {
          canvas.drawOval(RectF(-headRx * 0.55f, -headRy * 1.25f, -headRx * 0.12f, -headRy * 0.45f), fillPaint)
          canvas.drawOval(RectF(-headRx * 0.55f, -headRy * 1.25f, -headRx * 0.12f, -headRy * 0.45f), strokePaint)
        }
      }

      // Horns / Antlers / Ossicones / Rhino Horn
      when (sp) {
        CreatureSpecies.COW, CreatureSpecies.OX, CreatureSpecies.BUFFALO, CreatureSpecies.GOAT,
        CreatureSpecies.YAK, CreatureSpecies.BULLOCK, CreatureSpecies.CALF -> {
          fillPaint.color = maneHorn
          val hSpan = if (sp == CreatureSpecies.BUFFALO || sp == CreatureSpecies.YAK || sp == CreatureSpecies.BULLOCK) 1.38f else 0.95f
          val hornL = Path().apply {
            moveTo(-headRx * 0.25f, -headRy * 0.72f)
            quadTo(-headRx * 0.75f * hSpan, -headRy * 1.45f, -headRx * 0.25f, -headRy * 1.65f)
            quadTo(-headRx * 0.40f, -headRy * 1.1f, -headRx * 0.08f, -headRy * 0.75f)
            close()
          }
          val hornR = Path().apply {
            moveTo(headRx * 0.15f, -headRy * 0.75f)
            quadTo(headRx * 0.65f * hSpan, -headRy * 1.45f, headRx * 0.25f, -headRy * 1.68f)
            quadTo(headRx * 0.35f, -headRy * 1.1f, 0f, -headRy * 0.75f)
            close()
          }
          canvas.drawPath(hornL, fillPaint); canvas.drawPath(hornL, strokePaint)
          canvas.drawPath(hornR, fillPaint); canvas.drawPath(hornR, strokePaint)
        }
        CreatureSpecies.RHINO -> {
          fillPaint.color = maneHorn
          val bigHorn = Path().apply {
            moveTo(headRx * 0.68f, -headRy * 0.08f)
            quadTo(headRx * 1.38f, -headRy * 0.95f, headRx * 1.05f, -headRy * 1.08f)
            quadTo(headRx * 0.95f, -headRy * 0.42f, headRx * 0.50f, -headRy * 0.25f)
            close()
          }
          canvas.drawPath(bigHorn, fillPaint)
          canvas.drawPath(bigHorn, strokePaint)
        }
        CreatureSpecies.DEER -> {
          accentStrokePaint.color = maneHorn
          accentStrokePaint.strokeWidth = headRx * 0.11f
          canvas.drawLine(0f, -headRy * 0.75f, -headRx * 0.25f, -headRy * 1.75f, accentStrokePaint)
          canvas.drawLine(-headRx * 0.12f, -headRy * 1.25f, headRx * 0.22f, -headRy * 1.55f, accentStrokePaint)
          canvas.drawLine(-headRx * 0.20f, -headRy * 1.50f, -headRx * 0.55f, -headRy * 1.75f, accentStrokePaint)
        }
        CreatureSpecies.GIRAFFE -> {
          accentStrokePaint.color = maneHorn
          accentStrokePaint.strokeWidth = headRx * 0.10f
          canvas.drawLine(-headRx * 0.22f, -headRy * 0.75f, -headRx * 0.28f, -headRy * 1.42f, accentStrokePaint)
          canvas.drawLine(headRx * 0.10f, -headRy * 0.75f, headRx * 0.08f, -headRy * 1.44f, accentStrokePaint)
          fillPaint.color = maneHorn
          canvas.drawCircle(-headRx * 0.28f, -headRy * 1.44f, headRx * 0.11f, fillPaint)
          canvas.drawCircle(headRx * 0.08f, -headRy * 1.46f, headRx * 0.11f, fillPaint)
        }
        else -> Unit
      }

      // Main Cranium
      val skullRect = RectF(-headRx * 0.85f, -headRy, headRx * 0.82f, headRy)
      fillPaint.color = coat
      canvas.drawOval(skullRect, fillPaint)
      canvas.drawOval(skullRect, strokePaint)
      if (sp == CreatureSpecies.PANDA) {
        fillPaint.color = pattern
        canvas.drawOval(RectF(-headRx * 0.12f, -headRy * 0.35f, headRx * 0.22f, headRy * 0.12f), fillPaint)
        canvas.drawOval(RectF(headRx * 0.34f, -headRy * 0.35f, headRx * 0.70f, headRy * 0.12f), fillPaint)
      }

      // Snout / Muzzle
      val snoutRx = headRx * 0.58f
      val snoutRy = headRy * 0.50f
      val snoutCx = headRx * 0.72f
      val snoutCy = headRy * 0.24f
      val snoutRect = RectF(snoutCx - snoutRx, snoutCy - snoutRy, snoutCx + snoutRx, snoutCy + snoutRy)
      fillPaint.color = if (sp == CreatureSpecies.MONKEY || sp == CreatureSpecies.COW || sp == CreatureSpecies.LION || sp == CreatureSpecies.BEAR) belly else coatLight
      canvas.drawOval(snoutRect, fillPaint)
      canvas.drawOval(snoutRect, strokePaint)

      // Elephant Trunk & Ivory Tusk!
      if (sp == CreatureSpecies.ELEPHANT) {
        val talkLift = if (rig.mouthShape != MouthShape.CLOSED) -headRy * 0.35f else 0f
        val trunk = Path().apply {
          moveTo(headRx * 0.65f, -headRy * 0.08f)
          quadTo(headRx * 1.65f, headRy * 0.15f + talkLift, headRx * 1.42f, headRy * 1.55f + talkLift)
          quadTo(headRx * 1.25f, headRy * 1.72f + talkLift, headRx * 1.06f, headRy * 1.38f + talkLift)
          quadTo(headRx * 1.24f, headRy * 0.38f + talkLift, headRx * 0.58f, headRy * 0.36f)
          close()
        }
        fillPaint.color = coat
        canvas.drawPath(trunk, fillPaint)
        canvas.drawPath(trunk, strokePaint)

        // Tusk
        fillPaint.color = Color.argb(alphaInt, 254, 249, 232)
        val tusk = Path().apply {
          moveTo(headRx * 0.55f, headRy * 0.35f)
          quadTo(headRx * 1.08f, headRy * 0.72f, headRx * 1.22f, headRy * 0.32f)
          quadTo(headRx * 0.92f, headRy * 0.45f, headRx * 0.58f, headRy * 0.22f)
          close()
        }
        canvas.drawPath(tusk, fillPaint)
        canvas.drawPath(tusk, strokePaint)
      }

      // Near Ear
      when (sp) {
        CreatureSpecies.ELEPHANT -> {
          fillPaint.color = coatShade
          val earR = RectF(-headRx * 1.15f, -headRy * 0.75f, -headRx * 0.15f, headRy * 0.95f)
          canvas.drawOval(earR, fillPaint)
          canvas.drawOval(earR, strokePaint)
          fillPaint.color = accent
          canvas.drawOval(RectF(-headRx * 0.98f, -headRy * 0.45f, -headRx * 0.30f, headRy * 0.65f), fillPaint)
        }
        CreatureSpecies.RABBIT -> {
          fillPaint.color = coat
          val earR = RectF(-headRx * 0.20f, -headRy * 2.55f, headRx * 0.24f, -headRy * 0.55f)
          canvas.drawOval(earR, fillPaint)
          canvas.drawOval(earR, strokePaint)
          fillPaint.color = accent
          canvas.drawOval(RectF(-headRx * 0.10f, -headRy * 2.25f, headRx * 0.14f, -headRy * 0.75f), fillPaint)
        }
        CreatureSpecies.DOG -> {
          fillPaint.color = coatShade
          val floppy = RectF(-headRx * 0.72f, -headRy * 0.25f, -headRx * 0.18f, headRy * 0.78f)
          canvas.drawOval(floppy, fillPaint)
          canvas.drawOval(floppy, strokePaint)
        }
        CreatureSpecies.MONKEY -> {
          fillPaint.color = belly
          canvas.drawCircle(-headRx * 0.68f, -headRy * 0.12f, headRx * 0.34f, fillPaint)
          canvas.drawCircle(-headRx * 0.68f, -headRy * 0.12f, headRx * 0.34f, strokePaint)
        }
        else -> {
          fillPaint.color = coat
          val earR = RectF(-headRx * 0.36f, -headRy * 1.32f, headRx * 0.10f, -headRy * 0.48f)
          canvas.drawOval(earR, fillPaint)
          canvas.drawOval(earR, strokePaint)
        }
      }

      // Warm cute cheek blush matching screenshot cartoon style
      fillPaint.color = Color.argb((54 * opacity).toInt(), 244, 114, 148)
      canvas.drawOval(RectF(-headRx * 0.12f, headRy * 0.18f, headRx * 0.16f, headRy * 0.36f), fillPaint)

      // Eyes (3/4 near + far)
      val eyeY = -headRy * 0.14f
      drawCreatureEye(canvas, headRx * 0.08f, eyeY, headRx * 0.16f, headRy * 0.19f, rig, alphaInt)
      drawCreatureEye(canvas, headRx * 0.52f, eyeY, headRx * 0.18f, headRy * 0.20f, rig, alphaInt)

      // Nose button (or flat Pig snout / Boar tusks)
      fillPaint.color = accent
      canvas.drawOval(RectF(snoutCx + snoutRx * 0.28f, snoutCy - snoutRy * 0.55f, snoutCx + snoutRx * 0.85f, snoutCy - snoutRy * 0.08f), fillPaint)
      if (sp == CreatureSpecies.BOAR) {
        fillPaint.color = Color.argb(alphaInt, 254, 249, 232)
        val tusk = Path().apply {
          moveTo(snoutCx + snoutRx * 0.4f, snoutCy + snoutRy * 0.1f)
          quadTo(snoutCx + snoutRx * 1.1f, snoutCy - snoutRy * 0.65f, snoutCx + snoutRx * 0.72f, snoutCy - snoutRy * 0.85f)
          close()
        }
        canvas.drawPath(tusk, fillPaint)
        canvas.drawPath(tusk, strokePaint)
      }

      // Whiskers for felines & rabbit
      if (sp == CreatureSpecies.CAT || sp == CreatureSpecies.KITTEN || sp == CreatureSpecies.LION || sp == CreatureSpecies.TIGER || sp == CreatureSpecies.RABBIT) {
        canvas.drawLine(snoutCx + snoutRx * 0.2f, snoutCy + snoutRy * 0.05f, snoutCx + snoutRx * 1.25f, snoutCy - snoutRy * 0.15f, strokePaint)
        canvas.drawLine(snoutCx + snoutRx * 0.2f, snoutCy + snoutRy * 0.20f, snoutCx + snoutRx * 1.25f, snoutCy + snoutRy * 0.28f, strokePaint)
      }

      // Lip-Sync Mouth inside Snout
      val isCarnivore = sp == CreatureSpecies.LION || sp == CreatureSpecies.TIGER || sp == CreatureSpecies.WOLF ||
        sp == CreatureSpecies.DOG || sp == CreatureSpecies.BEAR || sp == CreatureSpecies.CHEETAH ||
        sp == CreatureSpecies.LEOPARD || sp == CreatureSpecies.HYENA
      drawMouthForCreature(
        canvas = canvas,
        mx = snoutCx + snoutRx * 0.22f,
        my = snoutCy + snoutRy * 0.28f,
        mw = snoutRx * 0.52f,
        mh = snoutRy * 0.58f,
        rig = rig,
        alphaInt = alphaInt,
        showFangs = isCarnivore,
      )

      canvas.restore()
      }
    }
  }

  // ============================================================================================
  // 2. BIRDS / PAKSHI (10 Species)
  // ============================================================================================
  private fun drawBird(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    style: CharacterRigStyle,
    h: Float,
    opacity: Float,
    alphaInt: Int,
  ) {
    val sp = style.creatureSpecies
    val feather = toAndroidColor(style.skinColorHex, opacity)
    val featherShade = darken(feather, 0.78f)
    val breast = toAndroidColor(style.shirtColorHex, opacity)
    val wingTipCol = toAndroidColor(style.pantsColorHex, opacity)
    val crestCol = toAndroidColor(style.hairColorHex, opacity)
    val beakCol = toAndroidColor(style.accentColorHex, opacity)
    val talonCol = toAndroidColor(style.shoeColorHex, opacity)
    val wf = style.widthFactor.coerceIn(0.55f, 1.75f)
    val ts = style.bodyBuild.torsoScaleX * wf
    val ls = style.bodyBuild.limbScale * (0.65f + 0.35f * wf)

    val torso = rig.bones[BoneId.TORSO]
    val neck = rig.bones[BoneId.NECK]
    val head = rig.bones[BoneId.HEAD]

    // 1. Tail Feathers (Peacock Iridescent Fan / Rooster Plumes / Forked Bird Tail)
    if (torso != null) {
      val wingR = rig.bones[BoneId.UPPER_ARM_R]
      val spreadBoost = if (wingR != null && wingR.endY < wingR.startY) 1.22f else 1.0f
      canvas.save()
      canvas.translate(torso.startX, torso.startY)
      if (rig.flipX) canvas.scale(-1f, 1f)

      when (sp) {
        CreatureSpecies.PEACOCK -> {
          val fanCount = 7
          for (i in 0 until fanCount) {
            val a = (-165f + i * 20f) * spreadBoost.coerceAtMost(1.1f)
            val rad = a * (PI.toFloat() / 180f)
            val fx = cos(rad) * h * 0.28f
            val fy = sin(rad) * h * 0.28f
            accentStrokePaint.color = feather
            accentStrokePaint.strokeWidth = h * 0.022f
            canvas.drawLine(0f, 0f, fx, fy, accentStrokePaint)
            fillPaint.color = wingTipCol
            canvas.drawCircle(fx, fy, h * 0.032f, fillPaint)
            fillPaint.color = beakCol
            canvas.drawCircle(fx, fy, h * 0.018f, fillPaint)
            fillPaint.color = crestCol
            canvas.drawCircle(fx, fy, h * 0.009f, fillPaint)
          }
        }
        CreatureSpecies.ROOSTER -> {
          for (i in 0..3) {
            val p = Path().apply {
              moveTo(0f, 0f)
              quadTo(-h * (0.14f + i * 0.03f), -h * (0.14f - i * 0.02f), -h * (0.20f + i * 0.02f), h * (-0.04f + i * 0.035f))
            }
            accentStrokePaint.color = if (i % 2 == 0) wingTipCol else beakCol
            accentStrokePaint.strokeWidth = h * 0.024f
            canvas.drawPath(p, accentStrokePaint)
          }
        }
        else -> {
          val tailP = Path().apply {
            moveTo(0f, -h * 0.01f)
            lineTo(-h * 0.16f, -h * 0.045f)
            lineTo(-h * 0.13f, h * 0.015f)
            lineTo(-h * 0.17f, h * 0.055f)
            lineTo(0f, h * 0.035f)
            close()
          }
          fillPaint.color = featherShade
          canvas.drawPath(tailP, fillPaint)
          canvas.drawPath(tailP, strokePaint)
        }
      }
      canvas.restore()
    }

    // 2. Far Wing (`UPPER_ARM_L -> LOWER_ARM_L -> HAND_L`)
    drawBirdWing(
      canvas = canvas,
      uBone = rig.bones[BoneId.UPPER_ARM_L],
      lBone = rig.bones[BoneId.LOWER_ARM_L],
      hBone = rig.bones[BoneId.HAND_L],
      featherColor = featherShade,
      tipColor = darken(wingTipCol, 0.8f),
      h = h,
    )

    // 3. Bird Tarsus Legs + Talons / Webbed Feet (seamless 2-pass)
    fun drawBirdLeg(u: BoneWorldTransform?, l: BoneWorldTransform?, f: BoneWorldTransform?, col: Int) {
      val legW = h * 0.011f * ls
      drawSeamlessLimbChain(
        canvas = canvas,
        upper = u,
        lower = l,
        foot = null,
        rTop = legW * 1.4f,
        rMid = legW,
        rBot = legW * 0.85f,
        limbColor = col,
        footColor = col,
        footRx = 0f,
        footRy = 0f,
      )
      if (f != null) {
        if (sp == CreatureSpecies.DUCK) {
          fillPaint.color = col
          val web = Path().apply {
            moveTo(f.startX, f.startY)
            lineTo(f.endX + h * 0.02f, f.endY + h * 0.012f)
            lineTo(f.endX - h * 0.02f, f.endY + h * 0.012f)
            close()
          }
          canvas.drawPath(web, fillPaint)
          canvas.drawPath(web, strokePaint)
        } else {
          accentStrokePaint.color = col
          accentStrokePaint.strokeWidth = legW * 0.9f
          canvas.drawLine(f.startX, f.startY, f.endX, f.endY, accentStrokePaint)
          canvas.drawLine(f.startX, f.startY, f.startX - (f.endX - f.startX) * 0.45f, f.endY, accentStrokePaint)
        }
      }
    }
    drawBirdLeg(rig.bones[BoneId.UPPER_LEG_L], rig.bones[BoneId.LOWER_LEG_L], rig.bones[BoneId.FOOT_L], darken(talonCol, 0.8f))
    drawBirdLeg(rig.bones[BoneId.UPPER_LEG_R], rig.bones[BoneId.LOWER_LEG_R], rig.bones[BoneId.FOOT_R], talonCol)

    // 4. Feathered Avian Torso & Breast
    if (torso != null) {
      val dx = torso.endX - torso.startX
      val dy = torso.endY - torso.startY
      val tLen = hypot(dx, dy).coerceAtLeast(14f)
      val ang = atan2(dy, dx) * (180f / PI.toFloat())
      if (rig.isFrontView) {
        val rx = (if (sp == CreatureSpecies.OWL || sp == CreatureSpecies.DUCK) 0.105f else 0.088f) * h * ts
        val ry = tLen * 0.72f
        canvas.save()
        canvas.translate((torso.startX + torso.endX) * 0.5f, (torso.startY + torso.endY) * 0.5f)
        canvas.rotate(ang + 90f)
        val rect = RectF(-rx, -ry, rx, ry)
        fillPaint.color = feather
        canvas.drawOval(rect, fillPaint)
        fillPaint.color = breast
        canvas.drawOval(RectF(-rx * 0.68f, -ry * 0.55f, rx * 0.68f, ry * 0.88f), fillPaint)
        canvas.drawOval(rect, strokePaint)
        canvas.restore()
      } else {
        val rx = tLen * 0.56f
        val ry = (if (sp == CreatureSpecies.OWL || sp == CreatureSpecies.DUCK) 0.092f else 0.078f) * h * ts

        canvas.save()
        canvas.translate((torso.startX + torso.endX) * 0.5f, (torso.startY + torso.endY) * 0.5f)
        canvas.rotate(ang)
        if (rig.flipX) canvas.scale(1f, -1f)

        val rect = RectF(-rx, -ry, rx, ry)
        fillPaint.color = feather
        canvas.drawOval(rect, fillPaint)
        fillPaint.color = breast
        canvas.drawArc(RectF(-rx * 0.7f, -ry * 0.1f, rx * 0.92f, ry * 0.96f), -20f, 195f, true, fillPaint)
        if (sp == CreatureSpecies.OWL) {
          fillPaint.color = featherShade
          canvas.drawCircle(0f, ry * 0.42f, h * 0.011f, fillPaint)
          canvas.drawCircle(rx * 0.35f, ry * 0.38f, h * 0.011f, fillPaint)
        }
        canvas.drawOval(rect, strokePaint)
        canvas.restore()
      }
    }

    // 5. Neck
    if (neck != null) {
      drawTaperedSegment(canvas, neck, h * 0.036f * ts, h * 0.028f * ts, feather)
    }

    // 6. Bird Head + Crown/Comb + Hinged Beak
    if (head != null) {
      val headR = h * (if (sp == CreatureSpecies.OWL) 0.082f else 0.066f)
      val ang = atan2(head.endY - head.startY, head.endX - head.startX) * (180f / PI.toFloat())
      val cx = (head.startX + head.endX) * 0.5f
      val cy = (head.startY + head.endY) * 0.5f

      if (rig.isFrontView) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(ang + 90f)
        fillPaint.color = if (sp == CreatureSpecies.DUCK) crestCol else feather
        canvas.drawCircle(0f, 0f, headR, fillPaint)
        canvas.drawCircle(0f, 0f, headR, strokePaint)
        drawCreatureEye(canvas, -headR * 0.38f, -headR * 0.14f, headR * 0.22f, headR * 0.24f, rig, alphaInt)
        drawCreatureEye(canvas, headR * 0.38f, -headR * 0.14f, headR * 0.22f, headR * 0.24f, rig, alphaInt)
        val beakColor = if (sp == CreatureSpecies.CROW || sp == CreatureSpecies.KOEL) crestCol else beakCol
        val jawShift = when (rig.mouthShape) {
          MouthShape.CLOSED -> 0f
          MouthShape.SMALL_OPEN -> headR * 0.14f
          MouthShape.WIDE_OPEN -> headR * 0.30f
          else -> headR * 0.20f
        }
        fillPaint.color = beakColor
        val uB = Path().apply { moveTo(-headR * 0.22f, headR * 0.18f); lineTo(headR * 0.22f, headR * 0.18f); lineTo(0f, headR * 0.56f); close() }
        canvas.drawPath(uB, fillPaint); canvas.drawPath(uB, strokePaint)
        if (jawShift > 1f) {
          fillPaint.color = darken(beakColor, 0.85f)
          val lB = Path().apply { moveTo(-headR * 0.16f, headR * 0.24f + jawShift); lineTo(headR * 0.16f, headR * 0.24f + jawShift); lineTo(0f, headR * 0.52f + jawShift); close() }
          canvas.drawPath(lB, fillPaint); canvas.drawPath(lB, strokePaint)
        }
        canvas.restore()
      } else {
      canvas.save()
      canvas.translate(cx, cy)
      canvas.rotate(if (rig.flipX) ang + 180f else ang)
      if (rig.flipX) canvas.scale(-1f, 1f)
      canvas.rotate(-2f)

      // Crest / Comb / Owl Tufts
      when (sp) {
        CreatureSpecies.PEACOCK -> {
          accentStrokePaint.color = crestCol
          accentStrokePaint.strokeWidth = headR * 0.08f
          for (i in -1..1) {
            val tx = i * headR * 0.25f - headR * 0.1f
            val ty = -headR * 1.55f
            canvas.drawLine(0f, -headR * 0.85f, tx, ty, accentStrokePaint)
            fillPaint.color = beakCol
            canvas.drawCircle(tx, ty, headR * 0.14f, fillPaint)
          }
        }
        CreatureSpecies.ROOSTER -> {
          fillPaint.color = beakCol
          val comb = Path().apply {
            moveTo(-headR * 0.35f, -headR * 0.72f)
            quadTo(-headR * 0.2f, -headR * 1.42f, 0f, -headR * 1.05f)
            quadTo(headR * 0.18f, -headR * 1.48f, headR * 0.35f, -headR * 0.98f)
            quadTo(headR * 0.55f, -headR * 1.25f, headR * 0.45f, -headR * 0.70f)
            close()
          }
          canvas.drawPath(comb, fillPaint)
          canvas.drawPath(comb, strokePaint)
        }
        CreatureSpecies.OWL -> {
          fillPaint.color = featherShade
          val tL = Path().apply { moveTo(-headR * 0.55f, -headR * 0.6f); lineTo(-headR * 0.75f, -headR * 1.25f); lineTo(-headR * 0.2f, -headR * 0.8f); close() }
          val tR = Path().apply { moveTo(headR * 0.25f, -headR * 0.8f); lineTo(headR * 0.75f, -headR * 1.25f); lineTo(headR * 0.55f, -headR * 0.6f); close() }
          canvas.drawPath(tL, fillPaint); canvas.drawPath(tL, strokePaint)
          canvas.drawPath(tR, fillPaint); canvas.drawPath(tR, strokePaint)
        }
        CreatureSpecies.CRANE -> {
          fillPaint.color = Color.argb(alphaInt, 220, 38, 38)
          canvas.drawOval(RectF(-headR * 0.28f, -headR * 1.02f, headR * 0.28f, -headR * 0.65f), fillPaint)
        }
        else -> Unit
      }

      // Cranium
      fillPaint.color = if (sp == CreatureSpecies.DUCK) crestCol else feather
      canvas.drawCircle(0f, 0f, headR, fillPaint)
      canvas.drawCircle(0f, 0f, headR, strokePaint)

      // Owl Facial Disc or Parrot Cheek
      if (sp == CreatureSpecies.OWL) {
        fillPaint.color = breast
        canvas.drawCircle(-headR * 0.08f, 0f, headR * 0.45f, fillPaint)
        canvas.drawCircle(headR * 0.38f, 0f, headR * 0.45f, fillPaint)
      }

      // Hinged Beak (opens dynamically with MouthShape / FacialExpression!)
      val jawOpenDeg = when (rig.mouthShape) {
        MouthShape.CLOSED -> if (rig.expression == FacialExpression.HAPPY) 8f else if (rig.expression == FacialExpression.SURPRISED) 22f else 0f
        MouthShape.SMALL_OPEN -> 14f
        MouthShape.WIDE_OPEN -> 32f
        MouthShape.ROUND_O -> 24f
        MouthShape.SMILE_E -> 16f
      }
      val beakLen = when (sp) {
        CreatureSpecies.CRANE, CreatureSpecies.KINGFISHER, CreatureSpecies.WOODPECKER -> headR * 1.62f
        CreatureSpecies.FLAMINGO -> headR * 1.28f
        CreatureSpecies.DUCK, CreatureSpecies.SWAN -> headR * 1.15f
        else -> headR * 0.92f
      }
      val beakColor = if (sp == CreatureSpecies.CROW || sp == CreatureSpecies.KOEL) crestCol else beakCol
      val isHooked = sp == CreatureSpecies.EAGLE || sp == CreatureSpecies.PARROT || sp == CreatureSpecies.OWL ||
        sp == CreatureSpecies.VULTURE || sp == CreatureSpecies.FLAMINGO

      // Upper Beak
      fillPaint.color = beakColor
      val uBeak = Path().apply {
        moveTo(headR * 0.72f, -headR * 0.22f)
        if (isHooked) {
          quadTo(headR * 0.72f + beakLen, -headR * 0.18f, headR * 0.72f + beakLen * 0.92f, headR * 0.24f)
        } else {
          lineTo(headR * 0.72f + beakLen, headR * 0.02f)
        }
        lineTo(headR * 0.72f, headR * 0.08f)
        close()
      }
      canvas.drawPath(uBeak, fillPaint)
      canvas.drawPath(uBeak, strokePaint)

      // Lower Beak (rotates down on jawOpenDeg)
      canvas.save()
      canvas.translate(headR * 0.72f, headR * 0.08f)
      canvas.rotate(jawOpenDeg)
      if (jawOpenDeg > 3f) {
        fillPaint.color = Color.argb(alphaInt, 165, 32, 42)
        canvas.drawOval(RectF(0f, -headR * 0.14f, beakLen * 0.55f, headR * 0.12f), fillPaint)
      }
      fillPaint.color = darken(beakColor, 0.86f)
      val lBeak = Path().apply {
        moveTo(0f, 0f)
        lineTo(beakLen * 0.84f, 0f)
        lineTo(0f, headR * 0.22f)
        close()
      }
      canvas.drawPath(lBeak, fillPaint)
      canvas.drawPath(lBeak, strokePaint)
      canvas.restore()

      // Bird Eyes
      if (sp == CreatureSpecies.OWL) {
        drawCreatureEye(canvas, -headR * 0.08f, -headR * 0.05f, headR * 0.28f, headR * 0.30f, rig, alphaInt, Color.argb(alphaInt, 217, 119, 6))
        drawCreatureEye(canvas, headR * 0.42f, -headR * 0.05f, headR * 0.28f, headR * 0.30f, rig, alphaInt, Color.argb(alphaInt, 217, 119, 6))
      } else {
        drawCreatureEye(canvas, headR * 0.32f, -headR * 0.18f, headR * 0.22f, headR * 0.24f, rig, alphaInt)
      }

      canvas.restore()
      }
    }

    // 7. Near Feathered Wing (`UPPER_ARM_R -> LOWER_ARM_R -> HAND_R`)
    drawBirdWing(
      canvas = canvas,
      uBone = rig.bones[BoneId.UPPER_ARM_R],
      lBone = rig.bones[BoneId.LOWER_ARM_R],
      hBone = rig.bones[BoneId.HAND_R],
      featherColor = feather,
      tipColor = wingTipCol,
      h = h,
    )
  }

  private fun drawBirdWing(
    canvas: Canvas,
    uBone: BoneWorldTransform?,
    lBone: BoneWorldTransform?,
    hBone: BoneWorldTransform?,
    featherColor: Int,
    tipColor: Int,
    h: Float,
  ) {
    if (uBone == null || lBone == null || hBone == null) return
    val wingSpan = Path().apply {
      moveTo(uBone.startX, uBone.startY)
      lineTo(lBone.startX, lBone.startY)
      lineTo(hBone.endX, hBone.endY)
      quadTo(
        (lBone.endX + uBone.startX) * 0.5f,
        (lBone.endY + uBone.startY) * 0.5f + h * 0.075f,
        uBone.startX,
        uBone.startY + h * 0.055f,
      )
      close()
    }
    fillPaint.color = featherColor
    canvas.drawPath(wingSpan, fillPaint)
    canvas.drawPath(wingSpan, strokePaint)

    // Flight feather tip accent
    val tip = Path().apply {
      moveTo(lBone.startX, lBone.startY)
      lineTo(hBone.endX, hBone.endY)
      lineTo(lBone.endX, lBone.endY + h * 0.032f)
      close()
    }
    fillPaint.color = tipColor
    canvas.drawPath(tip, fillPaint)
    canvas.drawPath(tip, strokePaint)
  }

  // ============================================================================================
  // 3. INSECTS / KIDA MAKODE (10 Species)
  // ============================================================================================
  private fun drawInsect(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    style: CharacterRigStyle,
    h: Float,
    opacity: Float,
    alphaInt: Int,
  ) {
    val sp = style.creatureSpecies
    val bodyCol = toAndroidColor(style.skinColorHex, opacity)
    val bodyShade = darken(bodyCol, 0.78f)
    val wingPrimary = toAndroidColor(style.shirtColorHex, opacity)
    val wingPattern = toAndroidColor(style.pantsColorHex, opacity)
    val antennaCol = toAndroidColor(style.hairColorHex, opacity)
    val spotCol = toAndroidColor(style.accentColorHex, opacity)
    val legCol = toAndroidColor(style.shoeColorHex, opacity)
    val dir = if (rig.flipX) -1f else 1f

    val torso = rig.bones[BoneId.TORSO]
    val head = rig.bones[BoneId.HEAD]
    val isWinged = sp == CreatureSpecies.BUTTERFLY ||
      sp == CreatureSpecies.HONEYBEE ||
      sp == CreatureSpecies.DRAGONFLY ||
      sp == CreatureSpecies.MOSQUITO ||
      sp == CreatureSpecies.LADYBUG ||
      sp == CreatureSpecies.FIREFLY ||
      sp == CreatureSpecies.MOTH ||
      sp == CreatureSpecies.WASP ||
      sp == CreatureSpecies.BEETLE ||
      sp == CreatureSpecies.COCKROACH

    // 1. Scuttling / Hopping Arthropod Legs (seamless 2-pass — zero internal joint seams)
    val wf = style.widthFactor.coerceIn(0.55f, 1.75f)
    val legThick = h * 0.011f * (0.65f + 0.35f * wf)
    fun drawJointedBugLeg(u: BoneWorldTransform?, l: BoneWorldTransform?, col: Int, thick: Float = legThick) {
      drawSeamlessLimbChain(
        canvas = canvas,
        upper = u,
        lower = l,
        foot = null,
        rTop = thick,
        rMid = thick * 0.8f,
        rBot = thick * 0.55f,
        limbColor = col,
        footColor = col,
        footRx = 0f,
        footRy = 0f,
      )
    }
    drawJointedBugLeg(rig.bones[BoneId.UPPER_LEG_L], rig.bones[BoneId.LOWER_LEG_L], darken(legCol, 0.78f))
    drawJointedBugLeg(rig.bones[BoneId.UPPER_LEG_R], rig.bones[BoneId.LOWER_LEG_R], legCol)

    // Extra middle/front arthropod leg pairs synchronized to hip/thorax (single outer silhouette)
    if (torso != null) {
      val midX = (torso.startX + torso.endX) * 0.5f
      val midY = (torso.startY + torso.endY) * 0.5f
      val rLeg = rig.bones[BoneId.LOWER_LEG_R]
      val sway = if (rLeg != null) (rLeg.endX - rLeg.startX) * 0.35f else 0f
      val extraPairs = if (sp == CreatureSpecies.SPIDER) 3 else 2
      for (i in 1..extraPairs) {
        val bx = midX + dir * (i - 1.2f) * h * 0.042f
        val by = midY + h * 0.015f
        val kx = bx + dir * h * 0.025f * (if (i % 2 == 0) 1f else -1f) + sway
        val ky = by + h * 0.055f
        val fx = kx + dir * h * 0.015f
        val fy = ky + h * 0.065f
        val legPath = Path().apply { moveTo(bx, by); lineTo(kx, ky); lineTo(fx, fy) }
        accentStrokePaint.color = strokePaint.color
        accentStrokePaint.strokeWidth = legThick * 0.9f + strokePaint.strokeWidth * 1.4f
        canvas.drawPath(legPath, accentStrokePaint)
        accentStrokePaint.color = legCol
        accentStrokePaint.strokeWidth = legThick * 0.9f
        canvas.drawPath(legPath, accentStrokePaint)
      }
    }

    // 2. Far Wing (if winged) OR Far Pincer (for Scorpion/Ground bugs)
    if (isWinged) {
      drawInsectWing(
        canvas = canvas,
        sp = sp,
        uBone = rig.bones[BoneId.UPPER_ARM_L],
        hBone = rig.bones[BoneId.HAND_L],
        wingColor = darken(wingPrimary, 0.84f),
        patternColor = darken(wingPattern, 0.84f),
        spotColor = spotCol,
        h = h,
      )
    } else if (sp == CreatureSpecies.SCORPION) {
      drawSeamlessLimbChain(
        canvas = canvas,
        upper = rig.bones[BoneId.UPPER_ARM_L],
        lower = rig.bones[BoneId.LOWER_ARM_L],
        foot = null,
        rTop = h * 0.018f,
        rMid = h * 0.016f,
        rBot = h * 0.012f,
        limbColor = bodyShade,
        footColor = bodyShade,
        footRx = 0f,
        footRy = 0f,
      )
    }

    // 3. Abdomen + Thorax (or Caterpillar segments / Scorpion Stinger Tail — outer body outline ONLY!)
    if (torso != null) {
      val dx = torso.endX - torso.startX
      val dy = torso.endY - torso.startY
      val tLen = hypot(dx, dy).coerceAtLeast(12f)
      val ang = atan2(dy, dx) * (180f / PI.toFloat())
      val inkPad = strokePaint.strokeWidth.coerceAtLeast(1.2f)

      // Scorpion curled stinger tail (2-pass outer silhouette)
      if (sp == CreatureSpecies.SCORPION) {
        canvas.save()
        canvas.translate(torso.startX, torso.startY)
        if (rig.flipX) canvas.scale(-1f, 1f)
        val tailPts = listOf(
          0f to 0f,
          -h * 0.07f to -h * 0.04f,
          -h * 0.10f to -h * 0.12f,
          -h * 0.05f to -h * 0.19f,
          h * 0.02f to -h * 0.21f,
        )
        fillPaint.color = strokePaint.color
        for (i in 0 until tailPts.lastIndex) {
          val (x1, y1) = tailPts[i]; val (x2, y2) = tailPts[i + 1]
          canvas.drawCircle((x1 + x2) * 0.5f, (y1 + y2) * 0.5f, h * 0.026f + inkPad, fillPaint)
        }
        canvas.drawCircle(h * 0.03f, -h * 0.20f, h * 0.022f + inkPad, fillPaint)
        fillPaint.color = bodyCol
        for (i in 0 until tailPts.lastIndex) {
          val (x1, y1) = tailPts[i]; val (x2, y2) = tailPts[i + 1]
          canvas.drawCircle((x1 + x2) * 0.5f, (y1 + y2) * 0.5f, h * 0.026f, fillPaint)
        }
        fillPaint.color = spotCol
        canvas.drawCircle(h * 0.03f, -h * 0.20f, h * 0.022f, fillPaint)
        canvas.restore()
      }

      canvas.save()
      canvas.translate((torso.startX + torso.endX) * 0.5f, (torso.startY + torso.endY) * 0.5f)
      canvas.rotate(ang)
      if (rig.flipX) canvas.scale(1f, -1f)

      when (sp) {
        CreatureSpecies.CATERPILLAR, CreatureSpecies.CENTIPEDE, CreatureSpecies.SILKWORM -> {
          val segCount = if (sp == CreatureSpecies.CENTIPEDE) 3 else 2
          val rSeg = if (sp == CreatureSpecies.CENTIPEDE) h * 0.030f else h * 0.042f
          // Pass 1: Continuous outer silhouette outline ONLY
          fillPaint.color = strokePaint.color
          for (i in -segCount..segCount) {
            val sy = sin(i * 1.1f) * h * 0.008f
            canvas.drawCircle(i * tLen * 0.22f, sy, rSeg + inkPad, fillPaint)
          }
          // Pass 2: Seamless interior fills without internal segment cut-lines
          for (i in -segCount..segCount) {
            fillPaint.color = if (i % 2 == 0) bodyCol else spotCol
            val sy = sin(i * 1.1f) * h * 0.008f
            canvas.drawCircle(i * tLen * 0.22f, sy, rSeg, fillPaint)
          }
        }
        CreatureSpecies.SNAIL -> {
          // Cute slug body + spiral coiled shell!
          val slug = RectF(-tLen * 0.72f, h * 0.01f, tLen * 0.56f, h * 0.062f)
          fillPaint.color = bodyCol
          canvas.drawRoundRect(slug, h * 0.025f, h * 0.025f, fillPaint)
          canvas.drawRoundRect(slug, h * 0.025f, h * 0.025f, strokePaint)
          fillPaint.color = wingPrimary
          canvas.drawCircle(-tLen * 0.12f, -h * 0.036f, h * 0.072f, fillPaint)
          canvas.drawCircle(-tLen * 0.12f, -h * 0.036f, h * 0.072f, strokePaint)
          canvas.drawCircle(-tLen * 0.12f, -h * 0.036f, h * 0.038f, strokePaint)
        }
        CreatureSpecies.FIREFLY -> {
          val abd = RectF(-tLen * 0.85f, -h * 0.052f, 0f, h * 0.052f)
          fillPaint.color = bodyCol
          canvas.drawOval(abd, fillPaint)
          // Glowing neon lantern abdomen tip
          fillPaint.color = spotCol
          canvas.drawOval(RectF(-tLen * 0.90f, -h * 0.044f, -tLen * 0.45f, h * 0.044f), fillPaint)
          canvas.drawOval(abd, strokePaint)
        }
        CreatureSpecies.LADYBUG, CreatureSpecies.BEETLE -> {
          val dome = RectF(-tLen * 0.65f, -h * 0.075f, tLen * 0.52f, h * 0.055f)
          fillPaint.color = bodyCol
          canvas.drawOval(dome, fillPaint)
          canvas.drawOval(dome, strokePaint)
          fillPaint.color = spotCol
          canvas.drawCircle(-tLen * 0.30f, -h * 0.015f, h * 0.017f, fillPaint)
          canvas.drawCircle(tLen * 0.02f, -h * 0.025f, h * 0.019f, fillPaint)
          canvas.drawCircle(tLen * 0.22f, h * 0.010f, h * 0.015f, fillPaint)
        }
        CreatureSpecies.HONEYBEE, CreatureSpecies.WASP -> {
          val abd = RectF(-tLen * 0.85f, -h * 0.056f, 0f, h * 0.056f)
          fillPaint.color = bodyCol
          canvas.drawOval(abd, fillPaint)
          fillPaint.color = spotCol
          canvas.drawRect(-tLen * 0.68f, -h * 0.042f, -tLen * 0.54f, h * 0.042f, fillPaint)
          canvas.drawRect(-tLen * 0.38f, -h * 0.048f, -tLen * 0.24f, h * 0.048f, fillPaint)
          canvas.drawOval(abd, strokePaint)
          fillPaint.color = bodyShade
          canvas.drawOval(RectF(-tLen * 0.06f, -h * 0.042f, tLen * 0.45f, h * 0.042f), fillPaint)
          canvas.drawOval(RectF(-tLen * 0.06f, -h * 0.042f, tLen * 0.45f, h * 0.042f), strokePaint)
        }
        CreatureSpecies.DRAGONFLY, CreatureSpecies.MOSQUITO, CreatureSpecies.MANTIS -> {
          val tailR = RectF(-tLen * 1.05f, -h * 0.022f, 0f, h * 0.022f)
          fillPaint.color = bodyCol
          canvas.drawRoundRect(tailR, h * 0.02f, h * 0.02f, fillPaint)
          canvas.drawRoundRect(tailR, h * 0.02f, h * 0.02f, strokePaint)
          fillPaint.color = spotCol
          canvas.drawOval(RectF(-tLen * 0.05f, -h * 0.045f, tLen * 0.48f, h * 0.045f), fillPaint)
          canvas.drawOval(RectF(-tLen * 0.05f, -h * 0.045f, tLen * 0.48f, h * 0.045f), strokePaint)
        }
        else -> {
          val abd = RectF(-tLen * 0.85f, -h * 0.055f, -tLen * 0.05f, h * 0.055f)
          fillPaint.color = bodyCol
          canvas.drawOval(abd, fillPaint)
          canvas.drawOval(abd, strokePaint)
          val thx = RectF(-tLen * 0.10f, -h * 0.040f, tLen * 0.48f, h * 0.040f)
          fillPaint.color = bodyShade
          canvas.drawOval(thx, fillPaint)
          canvas.drawOval(thx, strokePaint)
        }
      }
      canvas.restore()
    }

    // 4. Head + Antennae + Blinking Eyes + Mandible/Lip-Sync Mouth
    if (head != null) {
      val headR = h * (if (sp == CreatureSpecies.SPIDER) 0.050f else 0.056f)
      val ang = atan2(head.endY - head.startY, head.endX - head.startX) * (180f / PI.toFloat())
      val cx = (head.startX + head.endX) * 0.5f
      val cy = (head.startY + head.endY) * 0.5f

      canvas.save()
      canvas.translate(cx, cy)
      if (rig.isFrontView) {
        canvas.rotate(ang + 90f)
      } else {
        canvas.rotate(if (rig.flipX) ang + 180f else ang)
        if (rig.flipX) canvas.scale(-1f, 1f)
        canvas.rotate(-4f)
      }

      // Antennae (all insects except spider/scorpion)
      if (sp != CreatureSpecies.SPIDER && sp != CreatureSpecies.SCORPION) {
        accentStrokePaint.color = antennaCol
        accentStrokePaint.strokeWidth = headR * 0.09f
        canvas.drawLine(-headR * 0.25f, -headR * 0.78f, -headR * 0.52f, -headR * 1.68f, accentStrokePaint)
        canvas.drawLine(headR * 0.25f, -headR * 0.78f, headR * 0.52f, -headR * 1.65f, accentStrokePaint)
        if (sp == CreatureSpecies.BUTTERFLY) {
          fillPaint.color = spotCol
          canvas.drawCircle(-headR * 0.52f, -headR * 1.68f, headR * 0.13f, fillPaint)
          canvas.drawCircle(headR * 0.52f, -headR * 1.65f, headR * 0.13f, fillPaint)
        }
      }

      // Head Sphere
      fillPaint.color = bodyCol
      canvas.drawCircle(0f, 0f, headR, fillPaint)
      canvas.drawCircle(0f, 0f, headR, strokePaint)

      // Mosquito needle proboscis
      if (sp == CreatureSpecies.MOSQUITO) {
        accentStrokePaint.color = antennaCol
        accentStrokePaint.strokeWidth = headR * 0.10f
        if (rig.isFrontView) {
          canvas.drawLine(0f, headR * 0.45f, 0f, headR * 1.45f, accentStrokePaint)
        } else {
          canvas.drawLine(headR * 0.75f, headR * 0.20f, headR * 1.85f, headR * 0.55f, accentStrokePaint)
        }
      }

      // Cartoon Compound Eyes
      val eyeR = headR * (if (sp == CreatureSpecies.DRAGONFLY) 0.36f else 0.26f)
      if (rig.isFrontView) {
        drawCreatureEye(canvas, -headR * 0.38f, -headR * 0.16f, eyeR, eyeR, rig, alphaInt)
        drawCreatureEye(canvas, headR * 0.38f, -headR * 0.16f, eyeR, eyeR, rig, alphaInt)
        drawMouthForCreature(canvas, 0f, headR * 0.44f, headR * 0.34f, headR * 0.38f, rig, alphaInt)
      } else {
        drawCreatureEye(canvas, headR * 0.06f, -headR * 0.16f, eyeR * 0.85f, eyeR, rig, alphaInt)
        drawCreatureEye(canvas, headR * 0.48f, -headR * 0.16f, eyeR, eyeR * 1.05f, rig, alphaInt)
        drawMouthForCreature(
          canvas = canvas,
          mx = headR * 0.38f,
          my = headR * 0.44f,
          mw = headR * 0.34f,
          mh = headR * 0.38f,
          rig = rig,
          alphaInt = alphaInt,
        )
      }
      canvas.restore()
    }

    // 5. Near Wing OR Near Pincer (`UPPER_ARM_R -> LOWER_ARM_R -> HAND_R`)
    if (isWinged) {
      drawInsectWing(
        canvas = canvas,
        sp = sp,
        uBone = rig.bones[BoneId.UPPER_ARM_R],
        hBone = rig.bones[BoneId.HAND_R],
        wingColor = wingPrimary,
        patternColor = wingPattern,
        spotColor = spotCol,
        h = h,
      )
    } else if (sp == CreatureSpecies.SCORPION) {
      drawSeamlessLimbChain(
        canvas = canvas,
        upper = rig.bones[BoneId.UPPER_ARM_R],
        lower = rig.bones[BoneId.HAND_R] ?: rig.bones[BoneId.LOWER_ARM_R],
        foot = rig.bones[BoneId.HAND_R] ?: rig.bones[BoneId.LOWER_ARM_R],
        rTop = h * 0.020f,
        rMid = h * 0.017f,
        rBot = h * 0.015f,
        limbColor = bodyCol,
        footColor = bodyCol,
        footRx = h * 0.032f,
        footRy = h * 0.032f,
      )
    }
  }

  private fun drawInsectWing(
    canvas: Canvas,
    sp: CreatureSpecies,
    uBone: BoneWorldTransform?,
    hBone: BoneWorldTransform?,
    wingColor: Int,
    patternColor: Int,
    spotColor: Int,
    h: Float,
  ) {
    if (uBone == null || hBone == null) return
    val dx = hBone.endX - uBone.startX
    val dy = hBone.endY - uBone.startY
    val len = hypot(dx, dy).coerceAtLeast(16f)
    val ang = atan2(dy, dx) * (180f / PI.toFloat())

    canvas.save()
    canvas.translate(uBone.startX, uBone.startY)
    canvas.rotate(ang)

    when (sp) {
      CreatureSpecies.BUTTERFLY -> {
        val foreWing = RectF(0f, -len * 0.42f, len * 1.15f, len * 0.22f)
        fillPaint.color = wingColor
        canvas.drawOval(foreWing, fillPaint)
        canvas.drawOval(foreWing, strokePaint)
        fillPaint.color = patternColor
        canvas.drawOval(RectF(len * 0.22f, -len * 0.28f, len * 0.92f, len * 0.12f), fillPaint)
        fillPaint.color = spotColor
        canvas.drawCircle(len * 0.68f, -len * 0.12f, len * 0.12f, fillPaint)

        val hindWing = RectF(-len * 0.15f, len * 0.05f, len * 0.72f, len * 0.46f)
        fillPaint.color = wingColor
        canvas.drawOval(hindWing, fillPaint)
        canvas.drawOval(hindWing, strokePaint)
        fillPaint.color = spotColor
        canvas.drawCircle(len * 0.36f, len * 0.25f, len * 0.09f, fillPaint)
      }
      CreatureSpecies.LADYBUG -> {
        val elytra = RectF(0f, -len * 0.32f, len * 0.85f, len * 0.22f)
        fillPaint.color = withAlpha(wingColor, 0.88f)
        canvas.drawOval(elytra, fillPaint)
        canvas.drawOval(elytra, strokePaint)
        fillPaint.color = spotColor
        canvas.drawCircle(len * 0.35f, -len * 0.08f, len * 0.08f, fillPaint)
        canvas.drawCircle(len * 0.62f, 0f, len * 0.07f, fillPaint)
      }
      else -> {
        // Translucent veined insect wing (Bee, Dragonfly, Mosquito)
        val wingRect = RectF(0f, -len * 0.24f, len * 1.05f, len * 0.22f)
        fillPaint.color = withAlpha(wingColor, 0.72f)
        canvas.drawOval(wingRect, fillPaint)
        canvas.drawOval(wingRect, strokePaint)
        if (sp == CreatureSpecies.DRAGONFLY) {
          val secondWing = RectF(0f, len * 0.06f, len * 0.92f, len * 0.36f)
          canvas.drawOval(secondWing, fillPaint)
          canvas.drawOval(secondWing, strokePaint)
        }
        canvas.drawLine(len * 0.1f, 0f, len * 0.92f, 0f, strokePaint)
      }
    }
    canvas.restore()
  }
}
