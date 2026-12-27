package com.example.studio.rig

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import com.example.studio.model.BoneId
import com.example.studio.model.CustomPartAttachment
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Real-time 2D dual-leg mesh skinning renderer using Android's hardware-accelerated
 * [Canvas.drawBitmapMesh]. Allows a single uploaded joined-dhoti / lower-body PNG
 * to bend seamlessly with BOTH legs animating independently while keeping the waist
 * pinned and blending the center cloth smoothly without tears or gaps.
 */
object SkinnedMeshRenderer {

  private const val MESH_COLS = 14
  private const val MESH_ROWS = 14
  private const val LIMB_MESH_COLS = 8
  private const val LIMB_MESH_ROWS = 16

  /**
   * Pure-math vertex builder exposed for JVM unit testing without requiring Android Canvas.
   * Returns packed `[x0, y0, x1, y1, ...]` of length `(cols + 1) * (rows + 1) * 2`.
   *
   * When [gentleSeatedSway] is true (dedicated seated palthi dhoti PNG), the artwork preserves
   * its wide cross-legged silhouette anchored at the waist with subtle cloth sway so it never
   * over-twists under extreme horizontal leg angles.
   */
  fun computeDhotiMeshVertices(
    rig: EvaluatedRigWorld,
    part: CustomPartAttachment,
    bmpAspect: Float,
    charHeightPx: Float,
    cols: Int = MESH_COLS,
    rows: Int = MESH_ROWS,
    gentleSeatedSway: Boolean = false,
  ): FloatArray? {
    val uLegL = rig.bones[BoneId.UPPER_LEG_L] ?: return null
    val lLegL = rig.bones[BoneId.LOWER_LEG_L] ?: uLegL
    val footL = rig.bones[BoneId.FOOT_L] ?: lLegL
    val uLegR = rig.bones[BoneId.UPPER_LEG_R] ?: return null
    val lLegR = rig.bones[BoneId.LOWER_LEG_R] ?: uLegR
    val footR = rig.bones[BoneId.FOOT_R] ?: lLegR

    val thighLenL = hypot(uLegL.endX - uLegL.startX, uLegL.endY - uLegL.startY).coerceAtLeast(8f)
    val shinLenL = hypot(lLegL.endX - lLegL.startX, lLegL.endY - lLegL.startY).coerceAtLeast(8f)
    val thighLenR = hypot(uLegR.endX - uLegR.startX, uLegR.endY - uLegR.startY).coerceAtLeast(8f)
    val shinLenR = hypot(lLegR.endX - lLegR.startX, lLegR.endY - lLegR.startY).coerceAtLeast(8f)

    val avgThigh = (thighLenL + thighLenR) * 0.5f
    val avgShin = (shinLenL + shinLenR) * 0.5f
    val legSpan = (avgThigh + avgShin).coerceAtLeast(24f)

    val scale = part.scale.coerceIn(0.15f, 12.0f)
    val drawH = legSpan * (if (gentleSeatedSway) 0.78f else 1.18f) * scale
    val drawW = drawH * bmpAspect.coerceIn(0.35f, 2.8f)

    val waistMidX = (uLegL.startX + uLegR.startX) * 0.5f
    val waistMidY = (uLegL.startY + uLegR.startY) * 0.5f

    val rigFlipSign = if (rig.flipX) -1f else 1f
    val partFlipSign = if (part.flipH) -1f else 1f
    val rotRad = part.rotationDeg * (PI.toFloat() / 180f)
    val cosR = cos(rotRad)
    val sinR = sin(rotRad)
    val shiftX = part.offsetXNorm * charHeightPx * 0.45f * rigFlipSign
    val shiftY = part.offsetYNorm * charHeightPx * 0.45f

    val kneeV = (avgThigh / legSpan).coerceIn(0.38f, 0.62f)
    val ankleV = 0.88f
    val uLegCenterL = 0.28f
    val uLegCenterR = 0.72f

    val verts = FloatArray((cols + 1) * (rows + 1) * 2)
    var idx = 0

    for (r in 0..rows) {
      val v = r.toFloat() / rows.toFloat()
      val yFromWaist = (v - part.pivotY) * drawH
      val hipFollow = if (gentleSeatedSway) {
        smoothstep(0.18f, 0.95f, v) * 0.16f
      } else {
        smoothstep(0.0f, 0.20f, v)
      }
      val blendHalfWidth = lerp(0.42f, 0.14f, smoothstep(0.55f, 0.90f, v))
      val thighToShin = smoothstep(kneeV - 0.12f, kneeV + 0.12f, v)
      val shinToFoot = smoothstep(ankleV - 0.06f, ankleV + 0.06f, v)

      for (c in 0..cols) {
        val u = c.toFloat() / cols.toFloat()
        val xFromMid = (u - part.pivotX) * drawW * partFlipSign

        val restX = xFromMid * cosR - yFromWaist * sinR
        val restY = xFromMid * sinR + yFromWaist * cosR

        val acrossL = restX - (uLegCenterL - part.pivotX) * drawW * partFlipSign
        val acrossR = restX - (uLegCenterR - part.pivotX) * drawW * partFlipSign

        val (lxThigh, lyThigh) = projectAlongBone(uLegL, restY, acrossL, rigFlipSign)
        val (lxShin, lyShin) = projectAlongBone(lLegL, restY - thighLenL, acrossL, rigFlipSign)
        val (lxFoot, lyFoot) = projectAlongBone(footL, restY - thighLenL - shinLenL, acrossL, rigFlipSign)
        val lx = lerp(lerp(lxThigh, lxShin, thighToShin), lxFoot, shinToFoot * 0.45f)
        val ly = lerp(lerp(lyThigh, lyShin, thighToShin), lyFoot, shinToFoot * 0.45f)

        val (rxThigh, ryThigh) = projectAlongBone(uLegR, restY, acrossR, rigFlipSign)
        val (rxShin, ryShin) = projectAlongBone(lLegR, restY - thighLenR, acrossR, rigFlipSign)
        val (rxFoot, ryFoot) = projectAlongBone(footR, restY - thighLenR - shinLenR, acrossR, rigFlipSign)
        val rx = lerp(lerp(rxThigh, rxShin, thighToShin), rxFoot, shinToFoot * 0.45f)
        val ry = lerp(lerp(ryThigh, ryShin, thighToShin), ryFoot, shinToFoot * 0.45f)

        val wR = smoothstep(0.5f - blendHalfWidth, 0.5f + blendHalfWidth, u)
        val wL = 1f - wR

        val legsX = lx * wL + rx * wR
        val legsY = ly * wL + ry * wR

        val pinX = waistMidX + restX * rigFlipSign
        val pinY = waistMidY + restY

        val outX = lerp(pinX, legsX, hipFollow) + shiftX
        val outY = lerp(pinY, legsY, hipFollow) + shiftY

        verts[idx++] = outX
        verts[idx++] = outY
      }
    }
    return verts
  }

  /**
   * Renders a joined Dhoti / Both-Legs PNG smoothly deformed across Left & Right leg bones.
   */
  fun drawJoinedDhotiMesh(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    part: CustomPartAttachment,
    charHeightPx: Float,
    alphaInt: Int,
    gentleSeatedSway: Boolean = false,
  ) {
    if (!part.visible || !part.hasCustomPng()) return
    val bmp: Bitmap = CustomSpriteSheetCache.loadPartBitmap(part.imagePath) ?: return
    val aspect = bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()
    val verts = computeDhotiMeshVertices(
      rig = rig,
      part = part,
      bmpAspect = aspect,
      charHeightPx = charHeightPx,
      cols = MESH_COLS,
      rows = MESH_ROWS,
      gentleSeatedSway = gentleSeatedSway,
    ) ?: return

    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
      alpha = alphaInt
    }
    canvas.drawBitmapMesh(bmp, MESH_COLS, MESH_ROWS, verts, 0, null, 0, paint)
  }

  /**
   * Pure-math 3-bone smooth mesh skinning for a single full arm (`UPPER_ARM -> LOWER_ARM -> HAND`)
   * or full leg (`UPPER_LEG -> LOWER_LEG -> FOOT`) PNG so it bends seamlessly at the elbow/knee
   * and wrist/ankle with zero gap.
   */
  fun computeThreeBoneLimbMeshVertices(
    rig: EvaluatedRigWorld,
    part: CustomPartAttachment,
    bmpAspect: Float,
    charHeightPx: Float,
    upperId: BoneId,
    lowerId: BoneId,
    tipId: BoneId,
    cols: Int = LIMB_MESH_COLS,
    rows: Int = LIMB_MESH_ROWS,
  ): FloatArray? {
    val upper = rig.bones[upperId] ?: return null
    val lower = rig.bones[lowerId] ?: upper
    val tip = rig.bones[tipId] ?: lower

    val len1 = hypot(upper.endX - upper.startX, upper.endY - upper.startY).coerceAtLeast(8f)
    val len2 = hypot(lower.endX - lower.startX, lower.endY - lower.startY).coerceAtLeast(8f)
    val len3 = hypot(tip.endX - tip.startX, tip.endY - tip.startY).coerceAtLeast(6f)
    val totalLen = (len1 + len2 + len3).coerceAtLeast(24f)

    val scale = part.scale.coerceIn(0.15f, 12.0f)
    val drawH = totalLen * 1.12f * scale
    val drawW = drawH * bmpAspect.coerceIn(0.18f, 2.2f)

    val rigFlipSign = if (rig.flipX) -1f else 1f
    val partFlipSign = if (part.flipH) -1f else 1f
    val rotRad = part.rotationDeg * (PI.toFloat() / 180f)
    val cosR = cos(rotRad)
    val sinR = sin(rotRad)
    val localShiftX = part.offsetXNorm * charHeightPx * 0.45f
    val localShiftY = part.offsetYNorm * charHeightPx * 0.45f

    val vMid = (len1 / totalLen).coerceIn(0.28f, 0.54f)
    val vTip = ((len1 + len2) / totalLen).coerceIn(0.66f, 0.88f)

    val verts = FloatArray((cols + 1) * (rows + 1) * 2)
    var idx = 0

    for (r in 0..rows) {
      val v = r.toFloat() / rows.toFloat()
      val yFromPivot = (v - part.pivotY) * drawH
      val w12 = smoothstep(vMid - 0.10f, vMid + 0.10f, v)
      val w23 = smoothstep(vTip - 0.08f, vTip + 0.08f, v)

      for (c in 0..cols) {
        val u = c.toFloat() / cols.toFloat()
        val xFromPivot = (u - part.pivotX) * drawW * partFlipSign

        val restX = xFromPivot * cosR - yFromPivot * sinR + localShiftX
        val restY = xFromPivot * sinR + yFromPivot * cosR + localShiftY

        val (x1, y1) = projectAlongBone(upper, restY, restX, rigFlipSign)
        val (x2, y2) = projectAlongBone(lower, restY - len1, restX, rigFlipSign)
        val (x3, y3) = projectAlongBone(tip, restY - len1 - len2, restX, rigFlipSign)

        val bx = lerp(lerp(x1, x2, w12), x3, w23)
        val by = lerp(lerp(y1, y2, w12), y3, w23)

        verts[idx++] = bx
        verts[idx++] = by
      }
    }
    return verts
  }

  /**
   * Renders a full single-side arm or leg PNG smoothly skinned across its 3 bones.
   */
  fun drawThreeBoneLimbMesh(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    part: CustomPartAttachment,
    charHeightPx: Float,
    alphaInt: Int,
    upperId: BoneId,
    lowerId: BoneId,
    tipId: BoneId,
  ) {
    if (!part.visible || !part.hasCustomPng()) return
    val bmp: Bitmap = CustomSpriteSheetCache.loadPartBitmap(part.imagePath) ?: return
    val aspect = bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()
    val verts = computeThreeBoneLimbMeshVertices(
      rig = rig,
      part = part,
      bmpAspect = aspect,
      charHeightPx = charHeightPx,
      upperId = upperId,
      lowerId = lowerId,
      tipId = tipId,
      cols = LIMB_MESH_COLS,
      rows = LIMB_MESH_ROWS,
    ) ?: return

    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
      alpha = alphaInt
    }
    canvas.drawBitmapMesh(bmp, LIMB_MESH_COLS, LIMB_MESH_ROWS, verts, 0, null, 0, paint)
  }

  /**
   * Pure-math mesh skinning for a joined Both-Arms / Draped Shawl PNG (`JOINED_ARMS`):
   * pins the chest/shawl center to `TORSO` (rotating naturally with torso lean) while blending
   * the left and right outer sleeves smoothly across their respective 3-bone arm chains.
   */
  fun computeJoinedArmsMeshVertices(
    rig: EvaluatedRigWorld,
    part: CustomPartAttachment,
    bmpAspect: Float,
    charHeightPx: Float,
    cols: Int = MESH_COLS,
    rows: Int = MESH_ROWS,
  ): FloatArray? {
    val uArmL = rig.bones[BoneId.UPPER_ARM_L] ?: return null
    val lArmL = rig.bones[BoneId.LOWER_ARM_L] ?: uArmL
    val handL = rig.bones[BoneId.HAND_L] ?: lArmL
    val uArmR = rig.bones[BoneId.UPPER_ARM_R] ?: return null
    val lArmR = rig.bones[BoneId.LOWER_ARM_R] ?: uArmR
    val handR = rig.bones[BoneId.HAND_R] ?: lArmR
    val torso = rig.bones[BoneId.TORSO]

    val leftSideIsL = if (rig.flipX) uArmL.startX >= uArmR.startX else uArmL.startX <= uArmR.startX
    val leftU = if (leftSideIsL) uArmL else uArmR
    val leftL = if (leftSideIsL) lArmL else lArmR
    val leftH = if (leftSideIsL) handL else handR
    val rightU = if (leftSideIsL) uArmR else uArmL
    val rightL = if (leftSideIsL) lArmR else lArmL
    val rightH = if (leftSideIsL) handR else handL

    val uLenL = hypot(leftU.endX - leftU.startX, leftU.endY - leftU.startY).coerceAtLeast(8f)
    val lLenL = hypot(leftL.endX - leftL.startX, leftL.endY - leftL.startY).coerceAtLeast(8f)
    val hLenL = hypot(leftH.endX - leftH.startX, leftH.endY - leftH.startY).coerceAtLeast(6f)
    val uLenR = hypot(rightU.endX - rightU.startX, rightU.endY - rightU.startY).coerceAtLeast(8f)
    val lLenR = hypot(rightL.endX - rightL.startX, rightL.endY - rightL.startY).coerceAtLeast(8f)
    val hLenR = hypot(rightH.endX - rightH.startX, rightH.endY - rightH.startY).coerceAtLeast(6f)

    val avgUpper = (uLenL + uLenR) * 0.5f
    val avgLower = (lLenL + lLenR) * 0.5f
    val avgHand = (hLenL + hLenR) * 0.5f
    val armSpan = (avgUpper + avgLower + avgHand).coerceAtLeast(28f)

    val scale = part.scale.coerceIn(0.15f, 12.0f)
    val drawH = armSpan * 1.15f * scale
    val drawW = drawH * bmpAspect.coerceIn(0.45f, 3.0f)

    val shoulderMidX = (leftU.startX + rightU.startX) * 0.5f
    val shoulderMidY = (leftU.startY + rightU.startY) * 0.5f
    val torsoTiltRad = if (torso != null) {
      kotlin.math.atan2(torso.endY - torso.startY, torso.endX - torso.startX) + (PI.toFloat() * 0.5f)
    } else 0f
    val cosT = cos(torsoTiltRad)
    val sinT = sin(torsoTiltRad)

    val rigFlipSign = if (rig.flipX) -1f else 1f
    val partFlipSign = if (part.flipH) -1f else 1f
    val rotRad = part.rotationDeg * (PI.toFloat() / 180f)
    val cosR = cos(rotRad)
    val sinR = sin(rotRad)
    val shiftX = part.offsetXNorm * charHeightPx * 0.45f * rigFlipSign
    val shiftY = part.offsetYNorm * charHeightPx * 0.45f

    val vElbow = (avgUpper / armSpan).coerceIn(0.30f, 0.54f)
    val vWrist = ((avgUpper + avgLower) / armSpan).coerceIn(0.68f, 0.88f)
    val uArmCenterL = 0.22f
    val uArmCenterR = 0.78f

    val verts = FloatArray((cols + 1) * (rows + 1) * 2)
    var idx = 0

    for (r in 0..rows) {
      val v = r.toFloat() / rows.toFloat()
      val yFromPivot = (v - part.pivotY) * drawH
      val shoulderPin = smoothstep(0.0f, 0.16f, v)
      val w12 = smoothstep(vElbow - 0.10f, vElbow + 0.10f, v)
      val w23 = smoothstep(vWrist - 0.08f, vWrist + 0.08f, v)

      for (c in 0..cols) {
        val u = c.toFloat() / cols.toFloat()
        val xFromPivot = (u - part.pivotX) * drawW * partFlipSign

        val restX = xFromPivot * cosR - yFromPivot * sinR
        val restY = xFromPivot * sinR + yFromPivot * cosR

        val acrossL = restX - (uArmCenterL - part.pivotX) * drawW * partFlipSign
        val acrossR = restX - (uArmCenterR - part.pivotX) * drawW * partFlipSign

        val (lx1, ly1) = projectAlongBone(leftU, restY, acrossL, rigFlipSign)
        val (lx2, ly2) = projectAlongBone(leftL, restY - uLenL, acrossL, rigFlipSign)
        val (lx3, ly3) = projectAlongBone(leftH, restY - uLenL - lLenL, acrossL, rigFlipSign)
        val lx = lerp(lerp(lx1, lx2, w12), lx3, w23)
        val ly = lerp(lerp(ly1, ly2, w12), ly3, w23)

        val (rx1, ry1) = projectAlongBone(rightU, restY, acrossR, rigFlipSign)
        val (rx2, ry2) = projectAlongBone(rightL, restY - uLenR, acrossR, rigFlipSign)
        val (rx3, ry3) = projectAlongBone(rightH, restY - uLenR - lLenR, acrossR, rigFlipSign)
        val rx = lerp(lerp(rx1, rx2, w12), rx3, w23)
        val ry = lerp(lerp(ry1, ry2, w12), ry3, w23)

        val scaledRestX = restX * rigFlipSign
        val pinX = shoulderMidX + (scaledRestX * cosT - restY * sinT)
        val pinY = shoulderMidY + (scaledRestX * sinT + restY * cosT)

        val effL = (1f - smoothstep(0.22f, 0.44f, u)) * shoulderPin
        val effR = smoothstep(0.56f, 0.78f, u) * shoulderPin
        val effC = (1f - effL - effR).coerceAtLeast(0f)

        verts[idx++] = lx * effL + rx * effR + pinX * effC + shiftX
        verts[idx++] = ly * effL + ry * effR + pinY * effC + shiftY
      }
    }
    return verts
  }

  /**
   * Renders a joined Both-Arms / Shawl PNG smoothly deformed across torso and both 3-bone arm chains.
   */
  fun drawJoinedArmsMesh(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    part: CustomPartAttachment,
    charHeightPx: Float,
    alphaInt: Int,
  ) {
    if (!part.visible || !part.hasCustomPng()) return
    val bmp: Bitmap = CustomSpriteSheetCache.loadPartBitmap(part.imagePath) ?: return
    val aspect = bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()
    val verts = computeJoinedArmsMeshVertices(
      rig = rig,
      part = part,
      bmpAspect = aspect,
      charHeightPx = charHeightPx,
      cols = MESH_COLS,
      rows = MESH_ROWS,
    ) ?: return

    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
      alpha = alphaInt
    }
    canvas.drawBitmapMesh(bmp, MESH_COLS, MESH_ROWS, verts, 0, null, 0, paint)
  }

  private fun projectAlongBone(
    bone: BoneWorldTransform,
    along: Float,
    across: Float,
    sideSign: Float,
  ): Pair<Float, Float> {
    val dx = bone.endX - bone.startX
    val dy = bone.endY - bone.startY
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val dirX = dx / len
    val dirY = dy / len
    // Right-hand perpendicular to downward bone vector: for (0, 1) -> (1, 0) (screen right)
    val perpX = dirY
    val perpY = -dirX
    val wx = bone.startX + dirX * along + perpX * (across * sideSign)
    val wy = bone.startY + dirY * along + perpY * (across * sideSign)
    return wx to wy
  }

  private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

  private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
    val span = (edge1 - edge0).coerceAtLeast(0.0001f)
    val t = ((x - edge0) / span).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
  }
}
