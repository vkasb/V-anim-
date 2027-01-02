package com.example.studio.rig

import android.graphics.Bitmap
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
import com.example.studio.model.CustomPartAttachment
import com.example.studio.model.FacialExpression
import com.example.studio.model.FootwearStyle
import com.example.studio.model.GarmentCutStyle
import com.example.studio.model.HairStyle
import com.example.studio.model.HandHeldProp
import com.example.studio.model.MouthShape
import com.example.studio.model.RigBodyForm
import com.example.studio.model.SpriteSlot
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot

object VectorCharacterRenderer {

  private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    color = Color.argb(245, 18, 20, 28)
    strokeCap = Paint.Cap.ROUND
    strokeJoin = Paint.Join.ROUND
  }

  private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.FILL
  }

  private val shadePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.FILL
  }

  private val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeCap = Paint.Cap.ROUND
  }

  private val handleOuterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeWidth = 3f
    color = Color.parseColor("#22D3EE")
  }

  private val handleInnerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.FILL
    color = Color.parseColor("#CC0F1420")
  }

  private val ikLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeWidth = 2.5f
    color = Color.argb(160, 34, 211, 238)
  }

  private fun toAndroidColor(hex: Long, alphaMultiplier: Float): Int {
    val a = (((hex ushr 24) and 0xFF).takeIf { it > 0 } ?: 255)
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

  fun drawCharacter(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    style: CharacterRigStyle,
    charHeightPx: Float,
    opacity: Float,
    anchorX: Float,
    anchorY: Float,
    showIkHandles: Boolean,
    selectedBone: BoneId? = null,
    boneZOffsets: Map<BoneId, Int> = emptyMap(),
    sourcePose: SkeletonPose? = null,
    timeMs: Long = 0L,
    speedMultiplier: Float = 1.0f,
  ) {
    val alphaInt = (255 * opacity).toInt().coerceIn(0, 255)
    if (alphaInt == 0) return

    val activeCustomRig = style.customRig?.takeIf { it.isActive() }
    if (activeCustomRig != null) {
      CustomRigEngine.drawCustomRigCharacter(
        canvas = canvas,
        def = activeCustomRig,
        charHeightPx = charHeightPx,
        anchorX = anchorX,
        anchorY = anchorY,
        alphaInt = alphaInt,
        flipX = rig.flipX,
        pose = sourcePose,
        timeMs = timeMs,
        speedMultiplier = speedMultiplier,
      )
      if (showIkHandles) {
        drawIkHandlesOverlay(canvas, rig, charHeightPx, selectedBone)
      }
      return
    }

    val customRig = CustomSpriteSheetCache.getParts(
      path = style.customSpriteSheetPath,
      customCrops = style.customSpriteCrops,
      asSingleBody = false,
    )

    if (customRig != null && customRig.bones.isNotEmpty()) {
      if (style.customBones.isNotEmpty()) {
        drawCustomBones(canvas, rig, style.customBones.filter { it.layerOffset < 0 }, charHeightPx, alphaInt, timeMs, speedMultiplier, style.useCreatorExactRig, style.customBones)
      }
      drawCustomSpriteCharacter(canvas, rig, customRig, charHeightPx, alphaInt)
      if (style.customBones.isNotEmpty()) {
        drawCustomBones(canvas, rig, style.customBones.filter { it.layerOffset >= 0 }, charHeightPx, alphaInt, timeMs, speedMultiplier, style.useCreatorExactRig, style.customBones)
      }
    } else if (style.hasCustomPartOverrides() && style.customHideUnassignedBase && style.useCreatorExactRig) {
      drawCreatorPartsAndCustomBonesSorted(
        canvas = canvas,
        rig = rig,
        parts = style.customParts,
        customBones = style.customBones,
        charHeightPx = charHeightPx,
        alphaInt = alphaInt,
        timeMs = timeMs,
        speedMultiplier = speedMultiplier,
      )
    } else {
      if (style.customBones.isNotEmpty()) {
        drawCustomBones(canvas, rig, style.customBones.filter { it.layerOffset < 0 }, charHeightPx, alphaInt, timeMs, speedMultiplier, style.useCreatorExactRig, style.customBones)
      }
      if (style.hasCustomPartOverrides()) {
        val partMap = style.customParts.associateBy { it.slot }
        if (!style.customHideUnassignedBase) {
          if (style.bodyForm != RigBodyForm.HUMAN) {
            CreatureVectorRenderer.drawCreature(canvas, rig, style, charHeightPx, opacity, alphaInt)
            drawCustomPartsSorted(canvas, rig, style.customParts, charHeightPx, alphaInt, style.useCreatorExactRig)
          } else {
            drawVectorCartoonCharacter(
              canvas, rig, style, charHeightPx, opacity, alphaInt, boneZOffsets,
              customPartMap = partMap,
            )
          }
        } else {
          drawCustomPartsSorted(canvas, rig, style.customParts, charHeightPx, alphaInt, style.useCreatorExactRig)
        }
      } else if (style.bodyForm != RigBodyForm.HUMAN) {
        CreatureVectorRenderer.drawCreature(canvas, rig, style, charHeightPx, opacity, alphaInt)
      } else {
        drawVectorCartoonCharacter(canvas, rig, style, charHeightPx, opacity, alphaInt, boneZOffsets)
      }
      if (style.customBones.isNotEmpty()) {
        drawCustomBones(canvas, rig, style.customBones.filter { it.layerOffset >= 0 }, charHeightPx, alphaInt, timeMs, speedMultiplier, style.useCreatorExactRig, style.customBones)
      }
    }

    if (showIkHandles) {
      drawIkHandlesOverlay(canvas, rig, charHeightPx, selectedBone)
    }
  }

  private fun defaultSlotBaseZ(slot: SpriteSlot, isFrontView: Boolean): Int = when (slot) {
    SpriteSlot.UPPER_LEG_L -> if (isFrontView) 0 else 10
    SpriteSlot.LOWER_LEG_L -> if (isFrontView) 1 else 11
    SpriteSlot.FOOT_L -> if (isFrontView) 2 else 12
    SpriteSlot.FULL_LEG_L -> if (isFrontView) 1 else 11
    SpriteSlot.UPPER_LEG_R -> if (isFrontView) 10 else 0
    SpriteSlot.LOWER_LEG_R -> if (isFrontView) 11 else 1
    SpriteSlot.FOOT_R -> if (isFrontView) 12 else 2
    SpriteSlot.FULL_LEG_R -> if (isFrontView) 11 else 1
    SpriteSlot.DHOTI_LEGS -> 14
    SpriteSlot.DHOTI_LEGS_SEATED -> 14
    SpriteSlot.UPPER_ARM_L -> if (isFrontView) 42 else 60
    SpriteSlot.LOWER_ARM_L -> if (isFrontView) 43 else 61
    SpriteSlot.HAND_L -> if (isFrontView) 44 else 62
    SpriteSlot.FULL_ARM_L -> if (isFrontView) 43 else 61
    SpriteSlot.NECK -> 26
    SpriteSlot.TORSO -> 30
    SpriteSlot.HEAD -> 50
    SpriteSlot.EYES -> 52
    SpriteSlot.MOUTH -> 53
    SpriteSlot.HAIR -> 54
    SpriteSlot.JOINED_ARMS -> 58
    SpriteSlot.UPPER_ARM_R -> if (isFrontView) 60 else -10
    SpriteSlot.LOWER_ARM_R -> if (isFrontView) 61 else -9
    SpriteSlot.HAND_R -> if (isFrontView) 62 else -8
    SpriteSlot.FULL_ARM_R -> if (isFrontView) 61 else -9
  }

  private fun shouldRenderCustomPart(
    part: CustomPartAttachment,
    rig: EvaluatedRigWorld,
    partMap: Map<SpriteSlot, CustomPartAttachment>,
  ): Boolean {
    if (!part.visible || !part.hasCustomPng()) return false
    fun hasActive(slot: SpriteSlot): Boolean =
      partMap[slot]?.let { it.visible && it.hasCustomPng() } == true
    when (part.slot) {
      SpriteSlot.UPPER_ARM_L, SpriteSlot.LOWER_ARM_L, SpriteSlot.HAND_L -> if (hasActive(SpriteSlot.FULL_ARM_L)) return false
      SpriteSlot.UPPER_ARM_R, SpriteSlot.LOWER_ARM_R, SpriteSlot.HAND_R -> if (hasActive(SpriteSlot.FULL_ARM_R)) return false
      SpriteSlot.UPPER_LEG_L, SpriteSlot.LOWER_LEG_L, SpriteSlot.FOOT_L -> if (hasActive(SpriteSlot.FULL_LEG_L)) return false
      SpriteSlot.UPPER_LEG_R, SpriteSlot.LOWER_LEG_R, SpriteSlot.FOOT_R -> if (hasActive(SpriteSlot.FULL_LEG_R)) return false
      SpriteSlot.DHOTI_LEGS_SEATED -> return rig.isSeatedPalthi
      SpriteSlot.DHOTI_LEGS -> if (rig.isSeatedPalthi && hasActive(SpriteSlot.DHOTI_LEGS_SEATED)) return false
      else -> Unit
    }
    return true
  }

  private fun creatorSlotBaseZ(slot: SpriteSlot): Int = when (slot) {
    SpriteSlot.UPPER_ARM_R -> -10
    SpriteSlot.LOWER_ARM_R, SpriteSlot.FULL_ARM_R -> -9
    SpriteSlot.HAND_R -> -8
    SpriteSlot.UPPER_LEG_R -> -5
    SpriteSlot.LOWER_LEG_R, SpriteSlot.FULL_LEG_R -> -4
    SpriteSlot.FOOT_R -> -3
    SpriteSlot.UPPER_LEG_L -> 1
    SpriteSlot.LOWER_LEG_L, SpriteSlot.FULL_LEG_L -> 2
    SpriteSlot.FOOT_L, SpriteSlot.DHOTI_LEGS, SpriteSlot.DHOTI_LEGS_SEATED -> 3
    SpriteSlot.TORSO -> 4
    SpriteSlot.NECK -> 5
    SpriteSlot.HEAD -> 10
    SpriteSlot.EYES, SpriteSlot.MOUTH -> 12
    SpriteSlot.HAIR -> 14
    SpriteSlot.UPPER_ARM_L -> 15
    SpriteSlot.LOWER_ARM_L, SpriteSlot.FULL_ARM_L -> 16
    SpriteSlot.HAND_L -> 17
    SpriteSlot.JOINED_ARMS -> 18
  }

  private fun drawCustomPartsSorted(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    parts: List<CustomPartAttachment>,
    charHeightPx: Float,
    alphaInt: Int,
    useCreatorExactRig: Boolean = false,
  ) {
    val partMap = parts.associateBy { it.slot }
    parts
      .filter { shouldRenderCustomPart(it, rig, partMap) }
      .sortedBy {
        if (useCreatorExactRig) {
          creatorSlotBaseZ(it.slot) + it.layerOffset
        } else {
          defaultSlotBaseZ(it.slot, rig.isFrontView) + it.layerOffset * 15
        }
      }
      .forEach { part ->
        drawCustomPartAttachment(canvas, rig, part, charHeightPx, alphaInt)
      }
  }

  /**
   * Draws an individual custom PNG part anchored to its skeleton bone with full offset,
   * scale, rotation, pivot, horizontal flip, blink (EYES), and lip-sync (MOUTH) support.
   */
  fun drawCustomPartAttachment(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    part: CustomPartAttachment,
    charHeightPx: Float,
    alphaInt: Int,
  ) {
    if (!part.visible || !part.hasCustomPng()) return
    when (part.slot) {
      SpriteSlot.DHOTI_LEGS -> {
        SkinnedMeshRenderer.drawJoinedDhotiMesh(canvas, rig, part, charHeightPx, alphaInt, gentleSeatedSway = false)
        return
      }
      SpriteSlot.DHOTI_LEGS_SEATED -> {
        SkinnedMeshRenderer.drawJoinedDhotiMesh(canvas, rig, part, charHeightPx, alphaInt, gentleSeatedSway = true)
        return
      }
      SpriteSlot.JOINED_ARMS -> {
        SkinnedMeshRenderer.drawJoinedArmsMesh(canvas, rig, part, charHeightPx, alphaInt)
        return
      }
      SpriteSlot.FULL_ARM_L -> {
        SkinnedMeshRenderer.drawThreeBoneLimbMesh(
          canvas, rig, part, charHeightPx, alphaInt,
          BoneId.UPPER_ARM_L, BoneId.LOWER_ARM_L, BoneId.HAND_L,
        )
        return
      }
      SpriteSlot.FULL_ARM_R -> {
        SkinnedMeshRenderer.drawThreeBoneLimbMesh(
          canvas, rig, part, charHeightPx, alphaInt,
          BoneId.UPPER_ARM_R, BoneId.LOWER_ARM_R, BoneId.HAND_R,
        )
        return
      }
      SpriteSlot.FULL_LEG_L -> {
        SkinnedMeshRenderer.drawThreeBoneLimbMesh(
          canvas, rig, part, charHeightPx, alphaInt,
          BoneId.UPPER_LEG_L, BoneId.LOWER_LEG_L, BoneId.FOOT_L,
        )
        return
      }
      SpriteSlot.FULL_LEG_R -> {
        SkinnedMeshRenderer.drawThreeBoneLimbMesh(
          canvas, rig, part, charHeightPx, alphaInt,
          BoneId.UPPER_LEG_R, BoneId.LOWER_LEG_R, BoneId.FOOT_R,
        )
        return
      }
      else -> Unit
    }
    val bmp = CustomSpriteSheetCache.loadPartBitmap(part.imagePath) ?: return
    val slot = part.slot
    val boneId = slot.boneId ?: BoneId.HEAD
    val bone = rig.bones[boneId] ?: return
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = alphaInt }

    val len = hypot(bone.endX - bone.startX, bone.endY - bone.startY).coerceAtLeast(8f)
    val bmpAspect = (bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()).coerceIn(0.20f, 4.0f)
    val baseSize = when (slot) {
      SpriteSlot.HEAD -> len * 1.18f
      SpriteSlot.HAIR -> len * 1.48f
      SpriteSlot.NECK -> len * 1.25f
      SpriteSlot.TORSO -> len * 1.24f
      SpriteSlot.EYES -> len * 0.62f
      SpriteSlot.MOUTH -> len * 0.44f
      SpriteSlot.FOOT_L, SpriteSlot.FOOT_R -> len * 1.38f
      SpriteSlot.HAND_L, SpriteSlot.HAND_R -> len * 1.25f
      else -> len * 1.16f
    }

    val drawH = baseSize * part.scale.coerceIn(0.15f, 12.0f)
    val drawW = drawH * bmpAspect
    val angle = atan2(bone.endY - bone.startY, bone.endX - bone.startX) * (180f / PI.toFloat())
    val upward = slot.isUpwardBone() || slot == SpriteSlot.EYES || slot == SpriteSlot.MOUTH

    val shiftX = part.offsetXNorm * charHeightPx * 0.45f
    val shiftY = part.offsetYNorm * charHeightPx * 0.45f

    canvas.save()
    canvas.translate(bone.startX, bone.startY)
    if (upward) {
      canvas.rotate(angle + 90f)
    } else {
      canvas.rotate(angle - 90f)
    }
    if (rig.flipX) canvas.scale(-1f, 1f)
    canvas.translate(shiftX, shiftY)
    canvas.rotate(part.rotationDeg)
    if (part.flipH) canvas.scale(-1f, 1f)

    when (slot) {
      SpriteSlot.EYES -> {
        val blinkScaleY = if (rig.isBlinking) 0.14f else 1.0f
        val eh = drawH * blinkScaleY
        val cy = -len * 0.56f
        val left = -drawW * part.pivotX
        val right = drawW * (1f - part.pivotX)
        canvas.drawBitmap(bmp, null, RectF(left, cy - eh * part.pivotY, right, cy + eh * (1f - part.pivotY)), paint)
      }
      SpriteSlot.MOUTH -> {
        val mScale = when (rig.mouthShape) {
          MouthShape.CLOSED -> 0.42f
          MouthShape.SMALL_OPEN -> 0.78f
          MouthShape.WIDE_OPEN -> 1.38f
          MouthShape.ROUND_O -> 1.05f
          MouthShape.SMILE_E -> 0.90f
        }
        val mh = drawH * mScale
        val cy = -len * 0.25f
        val left = -drawW * part.pivotX
        val right = drawW * (1f - part.pivotX)
        canvas.drawBitmap(bmp, null, RectF(left, cy - mh * part.pivotY, right, cy + mh * (1f - part.pivotY)), paint)
      }
      else -> {
        val left = -drawW * part.pivotX
        val right = drawW * (1f - part.pivotX)
        val top = -drawH * part.pivotY
        val bottom = drawH * (1f - part.pivotY)
        canvas.drawBitmap(bmp, null, RectF(left, top, right, bottom), paint)
      }
    }
    canvas.restore()
  }

  private data class SolvedCustomBone(
    val bone: com.example.studio.model.CustomBoneAttachment,
    val originX: Float,
    val originY: Float,
    val endX: Float,
    val endY: Float,
    val worldFrameAngleDeg: Float,
    val swayDeg: Float,
    val lengthPx: Float,
  )

  private fun resolveCustomBonesWorld(
    rig: EvaluatedRigWorld,
    allBones: List<com.example.studio.model.CustomBoneAttachment>,
    charHeightPx: Float,
    timeMs: Long,
    speedMultiplier: Float,
    useCreatorExactRig: Boolean,
  ): Map<String, SolvedCustomBone> {
    if (allBones.isEmpty()) return emptyMap()
    val byId = allBones.associateBy { it.id }
    val resolved = LinkedHashMap<String, SolvedCustomBone>(allBones.size)
    val resolving = mutableSetOf<String>()
    val offsetScale = if (useCreatorExactRig) 1.0f else 0.45f
    val sx = if (rig.flipX) -1f else 1f

    fun rotVec(x: Float, y: Float, deg: Float): Pair<Float, Float> {
      val rad = deg * (PI.toFloat() / 180f)
      val c = kotlin.math.cos(rad)
      val s = kotlin.math.sin(rad)
      return (x * c - y * s) to (x * s + y * c)
    }

    fun resolve(cb: com.example.studio.model.CustomBoneAttachment, index: Int): SolvedCustomBone? {
      resolved[cb.id]?.let { return it }
      if (!resolving.add(cb.id)) return null
      val parentCustom = cb.parentCustomBoneId?.let { byId[it] }?.takeIf { it.id != cb.id }
      val (anchorX, anchorY, parentFrameDeg) = if (parentCustom != null) {
        val pIdx = allBones.indexOfFirst { it.id == parentCustom.id }.coerceAtLeast(0)
        val pSolved = resolve(parentCustom, pIdx) ?: return null
        val ax = if (cb.attachToParentEnd) pSolved.endX else pSolved.originX
        val ay = if (cb.attachToParentEnd) pSolved.endY else pSolved.originY
        Triple(ax, ay, pSolved.worldFrameAngleDeg)
      } else {
        val pStd = rig.bones[cb.parentBone] ?: return null
        val ax = if (cb.attachToParentEnd) pStd.endX else pStd.startX
        val ay = if (cb.attachToParentEnd) pStd.endY else pStd.startY
        val rawAng = atan2(pStd.endY - pStd.startY, pStd.endX - pStd.startX) * (180f / PI.toFloat())
        val upward = cb.parentBone == BoneId.TORSO || cb.parentBone == BoneId.NECK || cb.parentBone == BoneId.HEAD
        val frameDeg = if (upward) rawAng + 90f else rawAng - 90f
        Triple(ax, ay, frameDeg)
      }
      val (offX, offY) = rotVec(cb.offsetXNorm * charHeightPx * offsetScale * sx, cb.offsetYNorm * charHeightPx * offsetScale, parentFrameDeg)
      val originX = anchorX + offX
      val originY = anchorY + offY
      val swayDeg = if (cb.swayAmountDeg > 0.05f && cb.swaySpeed > 0.01f) {
        val effSpeed = cb.swaySpeed.coerceIn(0f, 3.5f) * speedMultiplier.coerceIn(0.25f, 4f)
        kotlin.math.sin((timeMs * 0.001f * effSpeed * 2f * PI.toFloat()) + index * 0.7f) * cb.swayAmountDeg
      } else 0f
      val worldDeg = parentFrameDeg + (cb.angleDeg + swayDeg) * sx
      val lenPx = cb.lengthNorm * charHeightPx * cb.scale.coerceIn(0.15f, 12.0f)
      val (dirX, dirY) = rotVec(0f, lenPx, worldDeg)
      val result = SolvedCustomBone(
        bone = cb,
        originX = originX,
        originY = originY,
        endX = originX + dirX,
        endY = originY + dirY,
        worldFrameAngleDeg = worldDeg,
        swayDeg = swayDeg,
        lengthPx = lenPx,
      )
      resolving.remove(cb.id)
      resolved[cb.id] = result
      return result
    }

    allBones.forEachIndexed { idx, cb -> resolve(cb, idx) }
    return resolved
  }

  private fun drawCreatorPartsAndCustomBonesSorted(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    parts: List<CustomPartAttachment>,
    customBones: List<com.example.studio.model.CustomBoneAttachment>,
    charHeightPx: Float,
    alphaInt: Int,
    timeMs: Long,
    speedMultiplier: Float,
  ) {
    val partMap = parts.associateBy { it.slot }
    val solvedCustom = resolveCustomBonesWorld(rig, customBones, charHeightPx, timeMs, speedMultiplier, useCreatorExactRig = true)
    val layers = mutableListOf<Pair<Int, () -> Unit>>()
    parts.filter { shouldRenderCustomPart(it, rig, partMap) }.forEach { part ->
      val z = creatorSlotBaseZ(part.slot) + part.layerOffset
      layers += z to { drawCustomPartAttachment(canvas, rig, part, charHeightPx, alphaInt) }
    }
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = alphaInt }
    customBones.forEach { cb ->
      if (cb.visible && cb.hasCustomPng()) {
        val solved = solvedCustom[cb.id] ?: return@forEach
        layers += cb.layerOffset to { drawSolvedCustomBone(canvas, rig, solved, charHeightPx, paint, useCreatorExactRig = true) }
      }
    }
    layers.sortedBy { it.first }.forEach { it.second.invoke() }
  }

  private fun drawSolvedCustomBone(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    solved: SolvedCustomBone,
    charHeightPx: Float,
    paint: Paint,
    useCreatorExactRig: Boolean,
  ) {
    val cb = solved.bone
    val bmp = CustomSpriteSheetCache.loadPartBitmap(cb.imagePath) ?: return
    val bmpAspect = (bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()).coerceIn(0.15f, 6.0f)
    val drawH = if (useCreatorExactRig) {
      solved.lengthPx.coerceAtLeast(20f)
    } else {
      (charHeightPx * 0.22f).coerceAtLeast(16f) * cb.scale.coerceIn(0.15f, 12.0f)
    }
    val drawW = drawH * bmpAspect
    canvas.save()
    canvas.translate(solved.originX, solved.originY)
    canvas.rotate(solved.worldFrameAngleDeg)
    if (rig.flipX) canvas.scale(-1f, 1f)
    if (cb.flipH) canvas.scale(-1f, 1f)
    val left = -drawW * cb.pivotX
    val right = drawW * (1f - cb.pivotX)
    val top = -drawH * cb.pivotY
    val bottom = drawH * (1f - cb.pivotY)
    canvas.drawBitmap(bmp, null, RectF(left, top, right, bottom), paint)
    canvas.restore()
  }

  private fun drawCustomBones(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    bones: List<com.example.studio.model.CustomBoneAttachment>,
    charHeightPx: Float,
    alphaInt: Int,
    timeMs: Long = 0L,
    speedMultiplier: Float = 1.0f,
    useCreatorExactRig: Boolean = false,
    allBonesForResolve: List<com.example.studio.model.CustomBoneAttachment> = bones,
  ) {
    if (bones.isEmpty()) return
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = alphaInt }
    val solvedMap = resolveCustomBonesWorld(rig, allBonesForResolve, charHeightPx, timeMs, speedMultiplier, useCreatorExactRig)
    bones
      .filter { it.visible && it.hasCustomPng() }
      .sortedBy { it.layerOffset }
      .forEach { cb ->
        val solved = solvedMap[cb.id] ?: return@forEach
        drawSolvedCustomBone(canvas, rig, solved, charHeightPx, paint, useCreatorExactRig)
      }
  }

  /**
   * Draws clean bone alignment guides and a snapping pivot crosshair for the Custom Character Creator.
   */
  fun drawBoneGuidesOverlay(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    charHeightPx: Float,
    selectedSlot: SpriteSlot?,
    selectedPart: CustomPartAttachment?,
    selectedBoneOverride: BoneId? = null,
    customBones: List<com.example.studio.model.CustomBoneAttachment> = emptyList(),
    selectedCustomBoneId: String? = null,
  ) {
    val activeBone = if (selectedCustomBoneId != null) null else (
      selectedBoneOverride
        ?: selectedSlot?.boneId
        ?: if (selectedSlot == SpriteSlot.EYES || selectedSlot == SpriteSlot.MOUTH) BoneId.HEAD else null
      )
    val boneLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeWidth = (charHeightPx * 0.008f).coerceIn(2f, 4.5f)
      color = Color.argb(175, 148, 163, 184)
    }
    val activeLine = Paint(boneLine).apply {
      strokeWidth = (charHeightPx * 0.013f).coerceIn(3f, 7f)
      color = Color.rgb(34, 211, 238)
    }
    val customBoneLine = Paint(boneLine).apply {
      color = Color.argb(215, 192, 132, 252)
    }
    val customActiveLine = Paint(boneLine).apply {
      strokeWidth = (charHeightPx * 0.014f).coerceIn(3.5f, 7.5f)
      color = Color.rgb(250, 204, 21)
    }
    val jointDot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.argb(220, 248, 250, 252)
    }
    val customJointDot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.rgb(192, 132, 252)
    }
    val activeDot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = (charHeightPx * 0.009f).coerceIn(2.5f, 5f)
      color = Color.rgb(250, 204, 21)
    }

    val activeMultiBones: Set<BoneId> = if (selectedCustomBoneId == null && selectedBoneOverride == null) {
      when (selectedSlot) {
        SpriteSlot.DHOTI_LEGS, SpriteSlot.DHOTI_LEGS_SEATED -> setOf(
          BoneId.UPPER_LEG_L, BoneId.LOWER_LEG_L, BoneId.FOOT_L,
          BoneId.UPPER_LEG_R, BoneId.LOWER_LEG_R, BoneId.FOOT_R,
        )
        SpriteSlot.JOINED_ARMS -> setOf(
          BoneId.TORSO,
          BoneId.UPPER_ARM_L, BoneId.LOWER_ARM_L, BoneId.HAND_L,
          BoneId.UPPER_ARM_R, BoneId.LOWER_ARM_R, BoneId.HAND_R,
        )
        SpriteSlot.FULL_ARM_L -> setOf(BoneId.UPPER_ARM_L, BoneId.LOWER_ARM_L, BoneId.HAND_L)
        SpriteSlot.FULL_ARM_R -> setOf(BoneId.UPPER_ARM_R, BoneId.LOWER_ARM_R, BoneId.HAND_R)
        SpriteSlot.FULL_LEG_L -> setOf(BoneId.UPPER_LEG_L, BoneId.LOWER_LEG_L, BoneId.FOOT_L)
        SpriteSlot.FULL_LEG_R -> setOf(BoneId.UPPER_LEG_R, BoneId.LOWER_LEG_R, BoneId.FOOT_R)
        else -> emptySet()
      }
    } else emptySet()

    rig.bones.forEach { (id, b) ->
      val isSel = id == activeBone || id in activeMultiBones
      canvas.drawLine(b.startX, b.startY, b.endX, b.endY, if (isSel) activeLine else boneLine)
      canvas.drawCircle(b.startX, b.startY, (charHeightPx * 0.014f).coerceIn(3.5f, 7.5f), jointDot)
    }

    val solvedCustomGuides = resolveCustomBonesWorld(rig, customBones, charHeightPx, 0L, 1.0f, useCreatorExactRig = true)
    customBones.forEach { cb ->
      val solved = solvedCustomGuides[cb.id] ?: return@forEach
      val isSel = cb.id == selectedCustomBoneId
      val r = (charHeightPx * 0.032f).coerceIn(9f, 20f)
      canvas.drawLine(solved.originX, solved.originY, solved.endX, solved.endY, if (isSel) customActiveLine else customBoneLine)
      canvas.drawCircle(solved.originX, solved.originY, (charHeightPx * 0.015f).coerceIn(4f, 8f), customJointDot)
      canvas.drawCircle(solved.endX, solved.endY, (charHeightPx * 0.011f).coerceIn(3f, 6f), jointDot)
      if (isSel) {
        canvas.drawCircle(solved.originX, solved.originY, r, activeDot)
        canvas.drawLine(solved.originX - r * 1.4f, solved.originY, solved.originX + r * 1.4f, solved.originY, activeDot)
        canvas.drawLine(solved.originX, solved.originY - r * 1.4f, solved.originX, solved.originY + r * 1.4f, activeDot)
      }
    }

    if (activeBone != null) {
      val b = rig.bones[activeBone]
      if (b != null) {
        val sx = if (selectedBoneOverride != null) 0f else (selectedPart?.offsetXNorm ?: 0f) * charHeightPx * 0.45f
        val sy = if (selectedBoneOverride != null) 0f else (selectedPart?.offsetYNorm ?: 0f) * charHeightPx * 0.45f
        val angle = atan2(b.endY - b.startY, b.endX - b.startX) * (180f / PI.toFloat())
        val upward = if (selectedBoneOverride != null) {
          activeBone == BoneId.TORSO || activeBone == BoneId.NECK || activeBone == BoneId.HEAD
        } else {
          selectedSlot?.let { it.isUpwardBone() || it == SpriteSlot.EYES || it == SpriteSlot.MOUTH } ?: true
        }
        val r = (charHeightPx * 0.036f).coerceIn(10f, 22f)
        canvas.save()
        canvas.translate(b.startX, b.startY)
        canvas.rotate(if (upward) angle + 90f else angle - 90f)
        if (rig.flipX) canvas.scale(-1f, 1f)
        canvas.translate(sx, sy)
        canvas.drawCircle(0f, 0f, r, activeDot)
        canvas.drawLine(-r * 1.4f, 0f, r * 1.4f, 0f, activeDot)
        canvas.drawLine(0f, -r * 1.4f, 0f, r * 1.4f, activeDot)
        canvas.restore()
      }
    }
  }

  /**
   * Renders an imported Full-Body PNG character cleanly anchored at feet, preserving true aspect ratio
   * and following hip bounce + torso lean cleanly without scattering into grid cells.
   */
  private fun drawSingleBodyPngCharacter(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    bmp: Bitmap,
    charHeightPx: Float,
    anchorX: Float,
    anchorY: Float,
    alphaInt: Int,
  ) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = alphaInt }
    val aspect = (bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()).coerceIn(0.28f, 1.6f)
    val drawH = charHeightPx * 0.98f
    val drawW = drawH * aspect
    val torso = rig.bones[BoneId.TORSO]
    val footY = listOfNotNull(rig.bones[BoneId.FOOT_L]?.startY, rig.bones[BoneId.FOOT_R]?.startY).maxOrNull() ?: anchorY
    val tiltDeg = if (torso != null) ((torso.worldAngleDeg + 90f) * 0.35f).coerceIn(-18f, 18f) else 0f

    canvas.save()
    canvas.translate(anchorX, footY)
    canvas.rotate(tiltDeg)
    if (rig.flipX) canvas.scale(-1f, 1f)
    if (rig.flipY) canvas.scale(1f, -1f)
    canvas.drawBitmap(bmp, null, RectF(-drawW * 0.5f, -drawH, drawW * 0.5f, 0f), paint)
    canvas.restore()
  }

  /**
   * Renders multi-part ChromaToons sprite sheets with proper upright orientation for HEAD/TORSO
   * (since their bones point upward -90 deg) and aspect-preserving tight-trimmed bone fitting.
   */
  private fun drawCustomSpriteCharacter(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    sliced: SlicedSpriteRig,
    charHeightPx: Float,
    alphaInt: Int,
  ) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = alphaInt }
    val drawOrder = listOf(
      SpriteSlot.UPPER_LEG_L to 0.11f,
      SpriteSlot.LOWER_LEG_L to 0.095f,
      SpriteSlot.FOOT_L to 0.075f,
      SpriteSlot.UPPER_ARM_L to 0.085f,
      SpriteSlot.LOWER_ARM_L to 0.075f,
      SpriteSlot.HAND_L to 0.06f,
      SpriteSlot.TORSO to 0.24f,
      SpriteSlot.UPPER_LEG_R to 0.11f,
      SpriteSlot.LOWER_LEG_R to 0.095f,
      SpriteSlot.FOOT_R to 0.075f,
      SpriteSlot.HEAD to 0.25f,
      SpriteSlot.UPPER_ARM_R to 0.085f,
      SpriteSlot.LOWER_ARM_R to 0.075f,
      SpriteSlot.HAND_R to 0.06f,
    )

    drawOrder.forEach { (slot, maxWidthRatio) ->
      val boneId = slot.boneId ?: return@forEach
      val bone = rig.bones[boneId] ?: return@forEach
      val bmp = sliced.bones[boneId] ?: return@forEach
      val crop = sliced.crops[slot]
      val pivotX = crop?.pivotX ?: 0.5f
      val isUpwardBone = slot == SpriteSlot.TORSO || slot == SpriteSlot.HEAD
      val isFoot = slot == SpriteSlot.FOOT_L || slot == SpriteSlot.FOOT_R

      val len = hypot(bone.endX - bone.startX, bone.endY - bone.startY).coerceAtLeast(8f)
      val bmpAspect = (bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()).coerceIn(0.30f, 2.2f)
      val drawLen = len * if (isFoot) 1.35f else 1.16f
      val wFromAspect = drawLen * bmpAspect
      val maxW = charHeightPx * maxWidthRatio * 1.45f
      val w = wFromAspect.coerceIn(charHeightPx * 0.045f, maxW)

      val angle = atan2(bone.endY - bone.startY, bone.endX - bone.startX) * (180f / PI.toFloat())

      canvas.save()
      canvas.translate(bone.startX, bone.startY)
      if (isUpwardBone) {
        // TORSO & HEAD bones travel upward (-90 deg); add +90f so upright sprites stay upright!
        canvas.rotate(angle + 90f)
        if (rig.flipX) canvas.scale(-1f, 1f)
        val pivotY = (crop?.pivotY ?: 0.88f).coerceIn(0.55f, 1.0f)
        val left = -w * pivotX
        val right = w * (1f - pivotX)
        val top = -drawLen * pivotY
        val bottom = drawLen * (1f - pivotY) + len * 0.06f
        canvas.drawBitmap(bmp, null, RectF(left, top, right, bottom), paint)

        if (slot == SpriteSlot.HEAD) {
          sliced.eyes?.let { eBmp ->
            val eyeH = if (rig.isBlinking) len * 0.04f else len * 0.22f
            val ey = top + drawLen * 0.34f
            canvas.drawBitmap(eBmp, null, RectF(-w * 0.28f, ey, w * 0.32f, ey + eyeH), paint)
          }
          sliced.mouth?.let { mBmp ->
            val mScale = when (rig.mouthShape) {
              MouthShape.CLOSED -> 0.35f
              MouthShape.SMALL_OPEN -> 0.7f
              MouthShape.WIDE_OPEN -> 1.35f
              MouthShape.ROUND_O -> 1.0f
              MouthShape.SMILE_E -> 0.9f
            }
            val mH = len * 0.15f * mScale
            val my = top + drawLen * 0.66f
            canvas.drawBitmap(mBmp, null, RectF(-w * 0.20f, my, w * 0.26f, my + mH), paint)
          }
        }
      } else {
        // Arm/Leg/Hand/Foot bones point downward (+90 deg); rotate (angle - 90f)
        canvas.rotate(angle - 90f)
        if (rig.flipX) canvas.scale(-1f, 1f)
        val pivotY = (crop?.pivotY ?: 0.12f).coerceIn(0f, 0.45f)
        val left = -w * pivotX
        val right = w * (1f - pivotX)
        val top = -drawLen * pivotY
        val bottom = top + drawLen
        canvas.drawBitmap(bmp, null, RectF(left, top, right, bottom), paint)
      }
      canvas.restore()
    }
  }

  /**
   * Seamless 2D comic cartoon character renderer with 2-bone skinned limbs (zero joint circles),
   * clean 3/4 front-facing neck/shoulder alignment, chibi proportions, natural fabric folds,
   * dot-eye expressive faces, and squash-and-stretch animation.
   */
  private fun drawVectorCartoonCharacter(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    style: CharacterRigStyle,
    h: Float,
    opacity: Float,
    alphaInt: Int,
    boneZOffsets: Map<BoneId, Int> = emptyMap(),
    customPartMap: Map<SpriteSlot, CustomPartAttachment> = emptyMap(),
  ) {
    fun hasActive(slot: SpriteSlot): Boolean =
      customPartMap[slot]?.let { it.visible && it.hasCustomPng() } == true

    val hasJoinedDhoti = hasActive(SpriteSlot.DHOTI_LEGS) || (rig.isSeatedPalthi && hasActive(SpriteSlot.DHOTI_LEGS_SEATED))
    val hasJoinedArms = hasActive(SpriteSlot.JOINED_ARMS)
    val hasFullLegL = hasActive(SpriteSlot.FULL_LEG_L)
    val hasFullLegR = hasActive(SpriteSlot.FULL_LEG_R)
    val hasFullArmL = hasActive(SpriteSlot.FULL_ARM_L)
    val hasFullArmR = hasActive(SpriteSlot.FULL_ARM_R)

    fun isSuppressed(slot: SpriteSlot): Boolean {
      if (hasJoinedDhoti && (
          slot == SpriteSlot.UPPER_LEG_L ||
          slot == SpriteSlot.LOWER_LEG_L ||
          slot == SpriteSlot.FOOT_L ||
          slot == SpriteSlot.UPPER_LEG_R ||
          slot == SpriteSlot.LOWER_LEG_R ||
          slot == SpriteSlot.FOOT_R
        )
      ) return true
      if (hasFullLegL && (slot == SpriteSlot.UPPER_LEG_L || slot == SpriteSlot.LOWER_LEG_L || slot == SpriteSlot.FOOT_L)) return true
      if (hasFullLegR && (slot == SpriteSlot.UPPER_LEG_R || slot == SpriteSlot.LOWER_LEG_R || slot == SpriteSlot.FOOT_R)) return true
      if (hasJoinedArms && (
          slot == SpriteSlot.UPPER_ARM_L ||
          slot == SpriteSlot.LOWER_ARM_L ||
          slot == SpriteSlot.HAND_L ||
          slot == SpriteSlot.UPPER_ARM_R ||
          slot == SpriteSlot.LOWER_ARM_R ||
          slot == SpriteSlot.HAND_R
        )
      ) return true
      if (hasFullArmL && (slot == SpriteSlot.UPPER_ARM_L || slot == SpriteSlot.LOWER_ARM_L || slot == SpriteSlot.HAND_L)) return true
      if (hasFullArmR && (slot == SpriteSlot.UPPER_ARM_R || slot == SpriteSlot.LOWER_ARM_R || slot == SpriteSlot.HAND_R)) return true
      val ov = customPartMap[slot] ?: return false
      return !ov.visible || ov.hasCustomPng()
    }
    val skin = toAndroidColor(style.skinColorHex, opacity)
    val skinShade = darken(skin, 0.84f)
    val skinLight = lighten(skin, 1.08f)
    val shirt = toAndroidColor(style.shirtColorHex, opacity)
    val shirtShade = darken(shirt, 0.78f)
    val shirtLight = lighten(shirt, 1.12f)
    val pants = toAndroidColor(style.pantsColorHex, opacity)
    val pantsShade = darken(pants, 0.76f)
    val hair = toAndroidColor(style.hairColorHex, opacity)
    val accent = toAndroidColor(style.accentColorHex, opacity)
    val shoeColor = toAndroidColor(style.shoeColorHex, opacity)
    val shoeShade = darken(shoeColor, 0.72f)
    val build = style.bodyBuild
    val artStyle = style.artStyle
    val isStickman = artStyle == CharacterArtStyle.STICKMAN || build == BodyBuild.STICKMAN
    val isTribeStick = artStyle == CharacterArtStyle.TRIBE_STICK
    val isChibiPark = artStyle == CharacterArtStyle.CHIBI_PARK
    val isChubbyStyle = artStyle == CharacterArtStyle.CHUBBY_ROUND || build == BodyBuild.CHUBBY
    val isKid = build == BodyBuild.KID
    val wf = style.widthFactor.coerceIn(0.55f, 1.75f)
    val artLimbMult = when {
      isChibiPark -> 1.12f
      isChubbyStyle && build != BodyBuild.CHUBBY -> 1.15f
      artStyle == CharacterArtStyle.RETRO_RUBBER -> 0.88f
      artStyle == CharacterArtStyle.BLOCKY_TOY -> 1.08f
      else -> 1f
    }
    val artTorsoMult = when {
      isChibiPark -> 1.10f
      isChubbyStyle && build != BodyBuild.CHUBBY -> 1.18f
      artStyle == CharacterArtStyle.RETRO_RUBBER -> 0.94f
      artStyle == CharacterArtStyle.BLOCKY_TOY -> 1.12f
      else -> 1f
    }
    val ls = build.limbScale * (if (isKid) 1.05f else 1.0f) * (0.62f + 0.38f * wf) * artLimbMult
    val ts = build.torsoScaleX * (if (isKid) 0.92f else 1.0f) * wf * artTorsoMult
    val sway = kotlin.math.sin(rig.secondaryPhaseRad) * h * 0.008f
    val activeClothPattern = style.resolvedClothPattern()

    fillPaint.shader = null
    fillPaint.colorFilter = null
    fillPaint.alpha = alphaInt
    val outlineMult = when (artStyle) {
      CharacterArtStyle.BOLD_MARKER -> 1.65f
      CharacterArtStyle.RETRO_RUBBER -> 1.38f
      CharacterArtStyle.CHIBI_PARK -> 1.28f
      CharacterArtStyle.CHUBBY_ROUND -> 1.16f
      CharacterArtStyle.TRIBE_STICK -> 1.24f
      CharacterArtStyle.ANIME_MANGA -> 0.82f
      CharacterArtStyle.FLAT_VECTOR -> 0.44f
      else -> 1f
    }
    val outlineAlphaMult = if (artStyle == CharacterArtStyle.FLAT_VECTOR) 0.28f else 1f
    val baseStrokeW = (h * 0.0056f * outlineMult).coerceIn(0.9f, 3.6f)
    val baseOutlineColor = if (isTribeStick) {
      Color.argb((252 * opacity).toInt().coerceIn(24, 255), 21, 21, 24)
    } else {
      Color.argb((245 * opacity * outlineAlphaMult).toInt().coerceIn(24, 255), 18, 20, 28)
    }
    val faceFeaturePaint = Paint(outlinePaint).apply {
      strokeWidth = baseStrokeW
      color = baseOutlineColor
    }
    if (style.showOutline) {
      outlinePaint.strokeWidth = baseStrokeW
      outlinePaint.color = baseOutlineColor
    } else {
      outlinePaint.strokeWidth = 0f
      outlinePaint.color = Color.TRANSPARENT
      outlinePaint.alpha = 0
    }
    highlightPaint.strokeWidth = baseStrokeW * 0.85f
    highlightPaint.color = Color.argb((82 * opacity).toInt(), 255, 255, 255)

    // Subtle squash-and-stretch anchored at character feet
    canvas.save()
    val sySq = rig.squashY
    val sxSq = (1f / sySq).coerceIn(0.92f, 1.08f)
    val footAnchorY = listOfNotNull(rig.bones[BoneId.FOOT_L]?.startY, rig.bones[BoneId.FOOT_R]?.startY).maxOrNull()
    val footAnchorX = rig.bones[BoneId.TORSO]?.startX
    if (footAnchorX != null && footAnchorY != null && kotlin.math.abs(sySq - 1f) > 0.002f) {
      canvas.translate(footAnchorX, footAnchorY)
      canvas.scale(sxSq, sySq)
      canvas.translate(-footAnchorX, -footAnchorY)
    }

    val isFullSleeve = style.outfit in setOf(
      CharacterOutfit.DOCTOR_COAT, CharacterOutfit.TEACHER_FORMAL, CharacterOutfit.VAKIL_COAT,
      CharacterOutfit.JUDGE_ROBE, CharacterOutfit.POLICE_DAROGA, CharacterOutfit.POLICE_SIPAHI,
      CharacterOutfit.NETAJI_JACKET, CharacterOutfit.DRIVER_UNIFORM, CharacterOutfit.KURTA_DHOTI,
      CharacterOutfit.GAMCHA_KURTA, CharacterOutfit.SALWAR_KAMEEZ, CharacterOutfit.FAUJI_CAMO,
      CharacterOutfit.GROOM_SHERWANI, CharacterOutfit.RAJA_ROYAL, CharacterOutfit.SUPERHERO_SUIT,
      CharacterOutfit.CHECK_SHIRT, CharacterOutfit.MODERN_HOODIE, CharacterOutfit.DENIM_JACKET,
      CharacterOutfit.JESTER_MOTLEY, CharacterOutfit.KNIGHT_ARMOR, CharacterOutfit.PRIEST_CASSOCK,
      CharacterOutfit.BLAZER_SKIRT, CharacterOutfit.HERO_CAPE_SUIT, CharacterOutfit.TRENCHCOAT,
      CharacterOutfit.PARK_PLAID_OPEN,
    )
    val isSleeveless = style.outfit in setOf(
      CharacterOutfit.VEST_LUNGI, CharacterOutfit.PARTY_DRESS, CharacterOutfit.FROCK_DRESS,
      CharacterOutfit.WIDE_GOWN, CharacterOutfit.MINI_SHORTS_CROP, CharacterOutfit.BEACHWEAR_TWO_PIECE,
      CharacterOutfit.CAVEMAN_PELT, CharacterOutfit.TRIBE_FUR_PELT, CharacterOutfit.PARK_SASH_DRESS,
    )
    val sleeveRatio: Float? = when {
      isFullSleeve -> null
      isSleeveless -> 0f
      style.outfit == CharacterOutfit.ANKLE_MAXI -> 0.30f
      else -> 0.56f
    }
    val shortsRatio: Float? = when {
      style.outfit == CharacterOutfit.BEACHWEAR_TWO_PIECE -> 0.12f
      style.outfit == CharacterOutfit.MINI_SHORTS_CROP -> 0.28f
      style.outfit == CharacterOutfit.TSHIRT_SHORTS -> 0.82f
      style.outfit == CharacterOutfit.SCHOOL_UNIFORM && !style.hasDressRibbon -> 0.82f
      else -> null
    }
    val hasBareLowerLegs = shortsRatio != null
    fun boneZ(baseZ: Int, id: BoneId): Int = baseZ + (boneZOffsets[id] ?: 0) * 15

    val renderLayers = ArrayList<Pair<Int, () -> Unit>>(14)

    fun queueTwoBoneLimb(
      baseZ: Int,
      upperId: BoneId,
      lowerId: BoneId,
      rRoot: Float,
      rMid: Float,
      rEnd: Float,
      upperColor: Int,
      upperShade: Int,
      lowerColor: Int,
      lowerShade: Int,
      sleeveRatioOnUpper: Float?,
      clothPattern: ClothPattern,
      strokeRootCap: Boolean,
      outerShoulderRefX: Float? = null,
      outerShoulderRefY: Float? = null,
    ) {
      val b1 = rig.bones[upperId] ?: return
      val b2 = rig.bones[lowerId] ?: return
      val zUpOffset = boneZOffsets[upperId] ?: 0
      val zLoOffset = boneZOffsets[lowerId] ?: 0
      if (isStickman || isTribeStick) {
        val stickW = if (isTribeStick) {
          (h * 0.0205f * wf).coerceIn(3.4f, 9.6f)
        } else {
          (h * 0.021f * wf).coerceIn(3.8f, 11f)
        }
        val stickCol = if (isTribeStick) {
          Color.argb(alphaInt, 21, 21, 24)
        } else if (upperId == BoneId.UPPER_LEG_L || upperId == BoneId.UPPER_LEG_R) {
          if (style.pantsColorHex == 0xFFE2E8F0L) Color.argb(alphaInt, 20, 22, 28) else darken(upperColor, 0.88f)
        } else {
          if (style.shirtColorHex == 0xFFF8FAFC) Color.argb(alphaInt, 20, 22, 28) else darken(upperColor, 0.88f)
        }
        renderLayers += (baseZ + zUpOffset * 15) to {
          ComicCharacterPartPainters.drawStickLimbChain(
            canvas = canvas, b1 = b1, b2 = b2,
            strokeColor = stickCol, strokeWidth = stickW,
            artStyle = artStyle, outlinePaint = outlinePaint,
          )
        }
      } else if (zUpOffset == zLoOffset) {
        renderLayers += (baseZ + zUpOffset * 15) to {
          ComicCharacterPartPainters.drawSkinnedTwoBoneChain(
            canvas = canvas, b1 = b1, b2 = b2,
            rRoot = rRoot, rMid = rMid, rEnd = rEnd,
            upperColor = upperColor, upperShade = upperShade,
            lowerColor = lowerColor, lowerShade = lowerShade,
            sleeveRatioOnUpper = sleeveRatioOnUpper,
            clothPattern = clothPattern,
            strokeRootCap = strokeRootCap,
            outerShoulderRefX = outerShoulderRefX,
            outerShoulderRefY = outerShoulderRefY,
            fillPaint = fillPaint, outlinePaint = outlinePaint, highlightPaint = highlightPaint,
          )
        }
      } else {
        renderLayers += boneZ(baseZ, upperId) to {
          ComicCharacterPartPainters.drawSingleSkinnedBone(
            canvas = canvas, b = b1, rStart = rRoot, rEnd = rMid,
            color = upperColor, shade = upperShade,
            sleeveRatio = sleeveRatioOnUpper,
            sleeveBaseColor = lowerColor, sleeveBaseShade = lowerShade,
            clothPattern = clothPattern,
            fillPaint = fillPaint, outlinePaint = outlinePaint, highlightPaint = highlightPaint,
          )
        }
        renderLayers += boneZ(baseZ + 1, lowerId) to {
          ComicCharacterPartPainters.drawSingleSkinnedBone(
            canvas = canvas, b = b2, rStart = rMid, rEnd = rEnd,
            color = lowerColor, shade = lowerShade,
            sleeveRatio = null,
            clothPattern = if (sleeveRatioOnUpper == null) clothPattern else ClothPattern.NONE,
            fillPaint = fillPaint, outlinePaint = outlinePaint, highlightPaint = highlightPaint,
          )
        }
      }
    }

    val legLIsFront = !rig.isFrontView
    // 1. Left Leg (front overlapping leg in 3/4 view matching front ARM_L; back leg in Front view) + Footwear
    if (!isSuppressed(SpriteSlot.UPPER_LEG_L) && !isSuppressed(SpriteSlot.LOWER_LEG_L)) {
      queueTwoBoneLimb(
        baseZ = if (legLIsFront) 10 else 0, upperId = BoneId.UPPER_LEG_L, lowerId = BoneId.LOWER_LEG_L,
        rRoot = h * (if (legLIsFront) 0.045f else 0.043f) * ls,
        rMid = h * (if (legLIsFront) 0.036f else 0.034f) * ls,
        rEnd = h * (if (legLIsFront) 0.026f else 0.025f) * ls,
        upperColor = if (legLIsFront) pants else pantsShade,
        upperShade = if (legLIsFront) pantsShade else darken(pantsShade, 0.85f),
        lowerColor = if (hasBareLowerLegs) (if (legLIsFront) skin else skinShade) else (if (legLIsFront) pants else pantsShade),
        lowerShade = if (hasBareLowerLegs) (if (legLIsFront) skinShade else darken(skinShade, 0.85f)) else (if (legLIsFront) pantsShade else darken(pantsShade, 0.85f)),
        sleeveRatioOnUpper = shortsRatio, clothPattern = ClothPattern.NONE, strokeRootCap = true,
      )
    }
    if (!isSuppressed(SpriteSlot.FOOT_L)) {
      renderLayers += boneZ(if (legLIsFront) 12 else 2, BoneId.FOOT_L) to {
        if (isTribeStick) {
          drawTribeStickFootTick(canvas, rig, BoneId.FOOT_L, h, wf, alphaInt)
        } else {
          ComicCharacterPartPainters.drawFootwear(
            canvas, rig, BoneId.FOOT_L,
            if (legLIsFront) shoeColor else shoeShade,
            if (legLIsFront) shoeShade else darken(shoeShade, 0.75f),
            if (legLIsFront) skin else skinShade,
            style.footwearStyle, h, ls, alphaInt, fillPaint, outlinePaint,
          )
        }
      }
    }

    // 2. Right Leg (behind LEG_L in 3/4 view matching back ARM_R; front leg in Front view) + Footwear
    if (!isSuppressed(SpriteSlot.UPPER_LEG_R) && !isSuppressed(SpriteSlot.LOWER_LEG_R)) {
      queueTwoBoneLimb(
        baseZ = if (legLIsFront) 0 else 10, upperId = BoneId.UPPER_LEG_R, lowerId = BoneId.LOWER_LEG_R,
        rRoot = h * (if (legLIsFront) 0.043f else 0.045f) * ls,
        rMid = h * (if (legLIsFront) 0.034f else 0.036f) * ls,
        rEnd = h * (if (legLIsFront) 0.025f else 0.026f) * ls,
        upperColor = if (legLIsFront) pantsShade else pants,
        upperShade = if (legLIsFront) darken(pantsShade, 0.85f) else pantsShade,
        lowerColor = if (hasBareLowerLegs) (if (legLIsFront) skinShade else skin) else (if (legLIsFront) pantsShade else pants),
        lowerShade = if (hasBareLowerLegs) (if (legLIsFront) darken(skinShade, 0.85f) else skinShade) else (if (legLIsFront) darken(pantsShade, 0.85f) else pantsShade),
        sleeveRatioOnUpper = shortsRatio, clothPattern = ClothPattern.NONE, strokeRootCap = true,
      )
    }
    if (!isSuppressed(SpriteSlot.FOOT_R)) {
      renderLayers += boneZ(if (legLIsFront) 2 else 12, BoneId.FOOT_R) to {
        if (isTribeStick) {
          drawTribeStickFootTick(canvas, rig, BoneId.FOOT_R, h, wf, alphaInt)
        } else {
          ComicCharacterPartPainters.drawFootwear(
            canvas, rig, BoneId.FOOT_R,
            if (legLIsFront) shoeShade else shoeColor,
            if (legLIsFront) darken(shoeShade, 0.75f) else shoeShade,
            if (legLIsFront) skinShade else skin,
            style.footwearStyle, h, ls, alphaInt, fillPaint, outlinePaint,
          )
        }
      }
    }

    val torso = rig.bones[BoneId.TORSO]
    val frontShRefX = if (rig.isFrontView) torso?.endX else null
    val frontShRefY = if (rig.isFrontView) torso?.endY else null

    // 3. Left Arm (front overlapping arm in 3/4 view matching user design; symmetrical side arm in Front view) + Hand
    val armLIsFront = !rig.isFrontView
    val armLUpperCol = if (isSleeveless) skin else shirt
    val armLLowerCol = if (isFullSleeve) shirt else skin
    if (!isSuppressed(SpriteSlot.UPPER_ARM_L) && !isSuppressed(SpriteSlot.LOWER_ARM_L)) {
      queueTwoBoneLimb(
        baseZ = if (rig.isFrontView) 42 else 60, upperId = BoneId.UPPER_ARM_L, lowerId = BoneId.LOWER_ARM_L,
        rRoot = h * (if (armLIsFront) 0.033f else 0.032f) * ls,
        rMid = h * (if (armLIsFront) 0.0265f else 0.026f) * ls,
        rEnd = h * (if (armLIsFront) 0.020f else 0.019f) * ls,
        upperColor = armLUpperCol,
        upperShade = darken(armLUpperCol, 0.84f),
        lowerColor = armLLowerCol,
        lowerShade = darken(armLLowerCol, 0.84f),
        sleeveRatioOnUpper = if (isSleeveless || isFullSleeve) null else sleeveRatio,
        clothPattern = if (!isSleeveless) activeClothPattern else ClothPattern.NONE,
        strokeRootCap = isSleeveless,
        outerShoulderRefX = frontShRefX,
        outerShoulderRefY = frontShRefY,
      )
    }
    if (!isSuppressed(SpriteSlot.HAND_L)) {
      rig.bones[BoneId.HAND_L]?.let { handL ->
        renderLayers += boneZ(if (rig.isFrontView) 44 else 62, BoneId.HAND_L) to {
          val activeProp = if (armLIsFront) style.resolvedHandProp() else HandHeldProp.NONE
          val effectiveHandArt = if (isStickman) CharacterArtStyle.STICKMAN else artStyle
          if (activeProp == HandHeldProp.PHONE_MOBILE) {
            ComicCharacterPartPainters.drawComicHand(canvas, handL, skin, h, ls, fillPaint, outlinePaint, artStyle = effectiveHandArt)
            ComicCharacterPartPainters.drawHandHeldProp(
              canvas = canvas,
              prop = activeProp,
              handBone = handL,
              anchorY = footAnchorY ?: (handL.endY + h * 0.35f),
              flipX = rig.flipX,
              h = h,
              opacity = opacity,
              accent = accent,
              fillPaint = fillPaint,
              outlinePaint = outlinePaint,
            )
            ComicCharacterPartPainters.drawMobileGripTabs(canvas, handL, skin, h, rig.flipX, fillPaint, outlinePaint)
          } else {
            if (activeProp != HandHeldProp.NONE) {
              ComicCharacterPartPainters.drawHandHeldProp(
                canvas = canvas,
                prop = activeProp,
                handBone = handL,
                anchorY = footAnchorY ?: (handL.endY + h * 0.35f),
                flipX = rig.flipX,
                h = h,
                opacity = opacity,
                accent = accent,
                fillPaint = fillPaint,
                outlinePaint = outlinePaint,
              )
            }
            ComicCharacterPartPainters.drawComicHand(canvas, handL, skin, h, ls, fillPaint, outlinePaint, artStyle = effectiveHandArt)
          }
        }
      }
    }

    // 4. Short, Seamless Neck (baseZ = 26 behind Torso 30 & Head 50, tucked cleanly into collar)
    val neck = rig.bones[BoneId.NECK]
    if (neck != null && !isSuppressed(SpriteSlot.NECK)) {
      renderLayers += boneZ(26, BoneId.NECK) to {
        if (isStickman || isTribeStick) {
          val stickNeckCol = if (isTribeStick) {
            Color.argb(alphaInt, 21, 21, 24)
          } else if (style.shirtColorHex == 0xFFF8FAFC) Color.argb(alphaInt, 20, 22, 28) else darken(shirt, 0.88f)
          val stickNeckP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            this.strokeCap = Paint.Cap.ROUND
            this.color = stickNeckCol
            this.strokeWidth = (h * (if (isTribeStick) 0.016f else 0.018f) * wf).coerceIn(2.8f, 9f)
          }
          canvas.drawLine(neck.startX, neck.startY, neck.endX, neck.endY, stickNeckP)
        } else {
          val nDx = neck.endX - neck.startX
          val nDy = neck.endY - neck.startY
          val nLen = hypot(nDx, nDy).coerceAtLeast(4f)
          val nAng = atan2(nDy, nDx) * (180f / PI.toFloat())
          val nr = h * if (isKid) 0.027f else 0.025f
          canvas.save()
          canvas.translate(neck.startX, neck.startY)
          canvas.rotate(nAng)
          fillPaint.colorFilter = null
          fillPaint.alpha = alphaInt
          fillPaint.shader = LinearGradient(0f, -nr, 0f, nr, skinShade, darken(skinShade, 0.90f), Shader.TileMode.CLAMP)
          canvas.drawRect(-nLen * 2.10f, -nr, nLen * 1.85f, nr, fillPaint)
          fillPaint.shader = null
          canvas.drawLine(-nLen * 1.80f, -nr, nLen * 1.45f, -nr, outlinePaint)
          canvas.drawLine(-nLen * 1.80f, nr, nLen * 1.45f, nr, outlinePaint)
          canvas.restore()
        }
      }
    }

    // 5. Strict 3/4 Forward-Aligned Organic Chibi Torso + Lower Skirt Drapes (or clean Stickman spine)
    if (torso != null && !isSuppressed(SpriteSlot.TORSO)) {
      if (style.outfit == CharacterOutfit.TRIBE_FUR_PELT && isTribeStick) {
        renderLayers += boneZ(30, BoneId.TORSO) to {
          drawTribeFurPeltTunic(
            canvas, rig, torso, style, h, ts, alphaInt, skin, shirt, accent,
          )
        }
      } else if (isStickman || isTribeStick) {
        renderLayers += boneZ(30, BoneId.TORSO) to {
          val stickTorsoCol = if (isTribeStick) {
            Color.argb(alphaInt, 21, 21, 24)
          } else if (style.shirtColorHex == 0xFFF8FAFC) Color.argb(alphaInt, 20, 22, 28) else darken(shirt, 0.88f)
          val stickP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            this.strokeCap = Paint.Cap.ROUND
            this.color = stickTorsoCol
            this.strokeWidth = (h * (if (isTribeStick) 0.019f else 0.026f) * wf).coerceIn(3.8f, 13f)
          }
          val spine = Path().apply {
            moveTo(torso.startX, torso.startY)
            lineTo(torso.endX, torso.endY)
          }
          ComicCharacterPartPainters.drawArtOutline(canvas, spine, stickP, artStyle, seed = 9.1f)
        }
      } else {
        renderLayers += boneZ(30, BoneId.TORSO) to {
          drawOrganicChibiTorso(
            canvas, rig, torso, style, h, ts, sway, opacity, alphaInt,
            skin, shirt, shirtShade, shirtLight, pants, pantsShade, accent,
          )
        }
        renderLayers += boneZ(34, BoneId.TORSO) to {
          drawLowerSkirtDrapes(canvas, rig, torso, style, h, ts, sway, shirt, shirtShade, pants, pantsShade, accent)
        }
      }
    }

    // 6. Expressive Comic Chibi Head + Hair + Dot Eyes + Lip-Sync
    val head = rig.bones[BoneId.HEAD]
    if (head != null && !isSuppressed(SpriteSlot.HEAD)) {
      val effectiveHeadStyle = if (isSuppressed(SpriteSlot.HAIR)) style.copy(hairStyle = HairStyle.BALD) else style
      renderLayers += boneZ(50, BoneId.HEAD) to {
        ComicCharacterPartPainters.drawComicHeadAndFace(
          canvas = canvas, head = head, rig = rig, style = effectiveHeadStyle, h = h,
          opacity = opacity, alphaInt = alphaInt,
          skin = skin, skinShade = skinShade, skinLight = skinLight,
          hair = hair, accent = accent,
          fillPaint = fillPaint, outlinePaint = outlinePaint, highlightPaint = highlightPaint,
          featureInkPaint = faceFeaturePaint,
        )
      }
    }

    // 7. Right Arm (behind torso & legs in 3/4 view matching user design; front overlapping arm in Front view) + Hand
    val armRIsBack = !rig.isFrontView
    val armRUpperCol = if (isSleeveless) (if (armRIsBack) skinShade else skin) else (if (armRIsBack) shirtShade else shirt)
    val armRLowerCol = if (isFullSleeve) (if (armRIsBack) shirtShade else shirt) else (if (armRIsBack) skinShade else skin)
    if (!isSuppressed(SpriteSlot.UPPER_ARM_R) && !isSuppressed(SpriteSlot.LOWER_ARM_R)) {
      queueTwoBoneLimb(
        baseZ = if (rig.isFrontView) 60 else -10, upperId = BoneId.UPPER_ARM_R, lowerId = BoneId.LOWER_ARM_R,
        rRoot = h * (if (armRIsBack) 0.030f else 0.032f) * ls,
        rMid = h * (if (armRIsBack) 0.026f else 0.0265f) * ls,
        rEnd = h * (if (armRIsBack) 0.019f else 0.020f) * ls,
        upperColor = armRUpperCol,
        upperShade = darken(armRUpperCol, if (armRIsBack) 0.86f else 0.84f),
        lowerColor = armRLowerCol,
        lowerShade = darken(armRLowerCol, if (armRIsBack) 0.86f else 0.84f),
        sleeveRatioOnUpper = if (isSleeveless || isFullSleeve) null else sleeveRatio,
        clothPattern = if (!isSleeveless) activeClothPattern else ClothPattern.NONE,
        strokeRootCap = armRIsBack || isSleeveless,
        outerShoulderRefX = frontShRefX,
        outerShoulderRefY = frontShRefY,
      )
    }
    if (!isSuppressed(SpriteSlot.HAND_R)) {
      rig.bones[BoneId.HAND_R]?.let { handR ->
        renderLayers += boneZ(if (rig.isFrontView) 62 else -8, BoneId.HAND_R) to {
          val activeProp = if (rig.isFrontView) style.resolvedHandProp() else HandHeldProp.NONE
          val effectiveHandArt = if (isStickman) CharacterArtStyle.STICKMAN else artStyle
          val handCol = if (armRIsBack) skinShade else skin
          if (activeProp == HandHeldProp.PHONE_MOBILE) {
            ComicCharacterPartPainters.drawComicHand(canvas, handR, handCol, h, ls, fillPaint, outlinePaint, artStyle = effectiveHandArt)
            ComicCharacterPartPainters.drawHandHeldProp(
              canvas = canvas,
              prop = activeProp,
              handBone = handR,
              anchorY = footAnchorY ?: (handR.endY + h * 0.35f),
              flipX = rig.flipX,
              h = h,
              opacity = opacity,
              accent = accent,
              fillPaint = fillPaint,
              outlinePaint = outlinePaint,
            )
            ComicCharacterPartPainters.drawMobileGripTabs(canvas, handR, handCol, h, rig.flipX, fillPaint, outlinePaint)
          } else {
            if (activeProp != HandHeldProp.NONE) {
              ComicCharacterPartPainters.drawHandHeldProp(
                canvas = canvas,
                prop = activeProp,
                handBone = handR,
                anchorY = footAnchorY ?: (handR.endY + h * 0.35f),
                flipX = rig.flipX,
                h = h,
                opacity = opacity,
                accent = accent,
                fillPaint = fillPaint,
                outlinePaint = outlinePaint,
              )
            }
            ComicCharacterPartPainters.drawComicHand(canvas, handR, handCol, h, ls, fillPaint, outlinePaint, artStyle = effectiveHandArt)
          }
        }
      }
    }

    // Queue all visible custom PNG part attachments into the exact same Z-sorted layer list
    if (customPartMap.isNotEmpty()) {
      customPartMap.values
        .filter { shouldRenderCustomPart(it, rig, customPartMap) }
        .forEach { part ->
          val z = if (style.useCreatorExactRig) {
            creatorSlotBaseZ(part.slot) + part.layerOffset
          } else {
            defaultSlotBaseZ(part.slot, rig.isFrontView) + part.layerOffset * 15
          }
          renderLayers += z to {
            drawCustomPartAttachment(canvas, rig, part, h, alphaInt)
          }
        }
    }

    renderLayers.sortedBy { it.first }.forEach {
      fillPaint.shader = null
      fillPaint.colorFilter = null
      fillPaint.alpha = alphaInt
      it.second.invoke()
    }

    canvas.restore() // end squash-stretch
  }

  private fun drawOrganicChibiTorso(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    torso: BoneWorldTransform,
    style: CharacterRigStyle,
    h: Float,
    ts: Float,
    sway: Float,
    opacity: Float,
    alphaInt: Int,
    skin: Int,
    shirt: Int,
    shirtShade: Int,
    shirtLight: Int,
    pants: Int,
    pantsShade: Int,
    accent: Int,
  ) {
    val len = hypot(torso.endX - torso.startX, torso.endY - torso.startY).coerceAtLeast(10f)
    val ang = atan2(torso.endY - torso.startY, torso.endX - torso.startX) * (180f / PI.toFloat())
    val isSlim = style.bodyBuild == BodyBuild.SLIM
    val isKid = style.bodyBuild == BodyBuild.KID

    // Symmetrical front geometry when rig.isFrontView == true, otherwise strict 3/4 alignment
    val isFront = rig.isFrontView
    val backNeckX = if (isFront) -h * 0.050f * ts else -h * 0.036f * ts
    val backHipX = if (isFront) -h * (if (isSlim) 0.072f else 0.092f) * ts else -h * (if (isSlim) 0.068f else 0.082f) * ts
    val frontChestX = if (isFront) h * (if (isSlim) 0.088f else if (isKid) 0.090f else 0.102f) * ts else h * (if (isSlim) 0.068f else if (isKid) 0.074f else 0.084f) * ts
    val frontBellyX = if (isFront) -backHipX else h * (if (isSlim) 0.082f else if (isKid) 0.098f else 0.106f) * ts
    val frontWaistX = if (isFront) frontBellyX * 0.90f else h * (if (isSlim) 0.072f else 0.092f) * ts
    val cx34 = if (isFront) 0f else frontChestX * 0.28f

    canvas.save()
    canvas.translate(torso.startX, torso.startY)
    canvas.rotate(ang + 90f)
    if (rig.flipX) canvas.scale(-1f, 1f)

    val torsoPath = if (style.artStyle == CharacterArtStyle.BLOCKY_TOY) {
      val bw = maxOf(frontChestX, frontBellyX) * 1.04f
      val bhTop = -len * 0.96f
      val bhBot = len * 0.12f
      Path().apply {
        addRoundRect(RectF(-bw, bhTop, bw, bhBot), h * 0.032f, h * 0.032f, Path.Direction.CW)
      }
    } else if (isFront) {
      val shoulderHalf = frontChestX
      val neckHalf = -backNeckX
      val topShoulderY = -len * 0.855f
      Path().apply {
        moveTo(0f, len * 0.12f)
        cubicTo(backHipX * 0.72f, len * 0.12f, backHipX * 1.02f, len * 0.02f, backHipX, -len * 0.14f)
        cubicTo(backHipX * 0.96f, -len * 0.44f, -shoulderHalf * 1.02f, -len * 0.68f, -shoulderHalf, topShoulderY)
        quadTo(-shoulderHalf * 0.66f, -len * 0.97f, -neckHalf, -len * 0.965f)
        quadTo(0f, -len * 0.995f, neckHalf, -len * 0.965f)
        quadTo(shoulderHalf * 0.66f, -len * 0.97f, shoulderHalf, topShoulderY)
        cubicTo(shoulderHalf * 1.02f, -len * 0.68f, frontWaistX, -len * 0.44f, frontBellyX, -len * 0.14f)
        cubicTo(frontBellyX * 1.02f, len * 0.02f, frontBellyX * 0.72f, len * 0.12f, 0f, len * 0.12f)
        close()
      }
    } else {
      val lShEdge = -h * (if (isSlim) 0.068f else if (isKid) 0.072f else 0.080f) * ts
      val rShEdge = frontChestX
      val hemY = len * 0.14f
      val cutDepth = style.garmentCutDepth.coerceIn(0.05f, 0.70f)
      val slitH = len * (0.12f + cutDepth * 0.34f)
      val slitW = (frontBellyX - backHipX) * 0.14f
      Path().apply {
        // Sloping rounded shoulders + relaxed kurta silhouette matching user's red-kurta character
        when (style.garmentCut) {
          GarmentCutStyle.SIDE_SLIT -> {
            moveTo(frontBellyX * 0.92f, hemY)
            quadTo(cx34 * 0.45f, hemY + len * 0.03f, backHipX * 0.56f, hemY)
            lineTo(backHipX * 0.78f, hemY - slitH)
            lineTo(backHipX * 0.98f, hemY - len * 0.02f)
          }
          GarmentCutStyle.DOUBLE_SLIT -> {
            moveTo(frontBellyX * 0.96f, hemY - len * 0.02f)
            lineTo(frontBellyX * 0.74f, hemY - slitH)
            lineTo(frontBellyX * 0.52f, hemY)
            quadTo(cx34 * 0.40f, hemY + len * 0.035f, backHipX * 0.52f, hemY)
            lineTo(backHipX * 0.76f, hemY - slitH)
            lineTo(backHipX * 0.98f, hemY - len * 0.02f)
          }
          GarmentCutStyle.CURVED_HEM -> {
            moveTo(frontBellyX * 0.96f, hemY - slitH * 0.55f)
            quadTo(cx34 * 0.45f, hemY + len * 0.09f, backHipX * 0.96f, hemY - slitH * 0.55f)
          }
          GarmentCutStyle.CENTER_SPLIT -> {
            val midSplitX = (backHipX + frontBellyX) * 0.44f
            moveTo(frontBellyX * 0.94f, hemY)
            lineTo(midSplitX + slitW * 0.8f, hemY)
            lineTo(midSplitX, hemY - slitH)
            lineTo(midSplitX - slitW * 0.8f, hemY)
            lineTo(backHipX * 0.94f, hemY)
          }
          GarmentCutStyle.NONE -> {
            moveTo(cx34 * 0.35f, hemY)
            cubicTo(backHipX * 0.70f, hemY, backHipX * 1.00f, len * 0.04f, backHipX, -len * 0.14f)
          }
        }
        if (style.garmentCut != GarmentCutStyle.NONE) {
          cubicTo(backHipX * 1.02f, len * 0.01f, backHipX * 0.98f, -len * 0.24f, backHipX * 0.94f, -len * 0.42f)
        } else {
          lineTo(backHipX * 0.94f, -len * 0.42f)
        }
        // Smooth rounded sloping shoulders matching user's drawn upper-body arch
        cubicTo(lShEdge * 1.00f, -len * 0.62f, lShEdge * 0.94f, -len * 0.78f, lShEdge * 0.72f, -len * 0.855f)
        quadTo(backNeckX * 1.15f, -len * 0.885f, backNeckX * 0.85f, -len * 0.875f)
        // Clean collar line directly beneath neck
        lineTo(frontChestX * 0.40f, -len * 0.875f)
        // Smooth right/front rounded sloping shoulder matching left dome
        quadTo(rShEdge * 0.80f, -len * 0.885f, rShEdge * 0.96f, -len * 0.77f)
        cubicTo(rShEdge * 1.02f, -len * 0.62f, frontWaistX * 0.98f, -len * 0.34f, frontBellyX, -len * 0.10f)
        if (style.garmentCut == GarmentCutStyle.NONE) {
          cubicTo(frontBellyX * 1.02f, len * 0.05f, frontBellyX * 0.74f, hemY, cx34 * 0.35f, hemY)
        } else {
          quadTo(frontBellyX * 1.01f, len * 0.03f, frontBellyX * 0.94f, hemY - if (style.garmentCut == GarmentCutStyle.CURVED_HEM) slitH * 0.55f else if (style.garmentCut == GarmentCutStyle.DOUBLE_SLIT) len * 0.02f else 0f)
        }
        close()
      }
    }

    if (style.outfit == CharacterOutfit.HERO_CAPE_SUIT) {
      fillPaint.color = accent
      val capePath = if (isFront) {
        Path().apply {
          moveTo(-frontChestX * 0.92f, -len * 0.92f)
          lineTo(frontChestX * 0.92f, -len * 0.92f)
          cubicTo(frontBellyX * 1.45f, -len * 0.25f, frontBellyX * 1.68f + sway, len * 0.65f, frontBellyX * 1.48f + sway, len * 0.98f)
          quadTo(0f, len * 1.12f, -frontBellyX * 1.48f + sway, len * 0.98f)
          cubicTo(-frontBellyX * 1.68f + sway, len * 0.65f, -frontBellyX * 1.45f, -len * 0.25f, -frontChestX * 0.92f, -len * 0.92f)
          close()
        }
      } else {
        Path().apply {
          moveTo(backNeckX * 0.9f, -len * 0.92f)
          cubicTo(backHipX * 2.2f, -len * 0.40f, backHipX * 3.1f + sway, len * 0.35f, backHipX * 2.6f + sway * 1.3f, len * 0.96f)
          quadTo(backHipX * 1.1f + sway, len * 1.04f, backHipX * 0.35f, len * 0.60f)
          lineTo(backNeckX * 0.2f, -len * 0.78f)
          close()
        }
      }
      canvas.drawPath(capePath, fillPaint)
      canvas.drawPath(capePath, outlinePaint)
    }

    fillPaint.colorFilter = null
    fillPaint.alpha = alphaInt
    fillPaint.shader = LinearGradient(backHipX, -len, frontBellyX, 0f, shirtShade, shirtLight, Shader.TileMode.CLAMP)
    canvas.drawPath(torsoPath, fillPaint)
    fillPaint.shader = null

    canvas.save()
    canvas.clipPath(torsoPath)

    // Multi-type Cloth Pattern applied cleanly across torso before collar/placket/waistband
    val resolvedPattern = style.resolvedClothPattern()
    val effectiveTorsoPattern = when {
      resolvedPattern != ClothPattern.NONE -> resolvedPattern
      style.outfit == CharacterOutfit.CHECK_SHIRT -> ClothPattern.CLASSIC_CHECK
      else -> ClothPattern.NONE
    }
    if (effectiveTorsoPattern != ClothPattern.NONE) {
      ComicCharacterPartPainters.drawClothPatternInBounds(
        canvas = canvas,
        left = minOf(backHipX, -frontChestX) * 1.18f,
        top = -len * 1.08f,
        right = maxOf(frontBellyX, frontChestX) * 1.18f,
        bottom = len * 0.16f,
        baseColor = shirt,
        pattern = effectiveTorsoPattern,
        cellSize = ((frontBellyX - backHipX) * 0.20f).coerceAtLeast(6f),
        strokeW = (h * 0.0072f).coerceIn(1.2f, 3.0f),
        alphaInt = alphaInt,
      )
    }

    val frontX = 0f
    val vHalfW = h * if (isKid) 0.028f else 0.026f
    val vTopY = -len * 0.895f
    val vApexY = -len * 0.795f
    val vCtrlY = -len * 0.715f
    fun drawCenteredRoundNeck() {
      fillPaint.color = skin
      val neckCutPath = Path().apply {
        moveTo(-vHalfW, vTopY)
        lineTo(vHalfW, vTopY)
        lineTo(vHalfW, -len * 0.875f)
        quadTo(0f, vCtrlY, -vHalfW, -len * 0.875f)
        close()
      }
      canvas.drawPath(neckCutPath, fillPaint)
      val curveOutline = Path().apply {
        moveTo(-vHalfW, -len * 0.875f)
        quadTo(0f, vCtrlY, vHalfW, -len * 0.875f)
      }
      canvas.drawPath(curveOutline, outlinePaint)
    }
    when (style.outfit) {
      CharacterOutfit.VEST_LUNGI -> {
        // Sleeveless white ribbed cotton baniyan neckline & scoop
        fillPaint.color = skin
        canvas.drawOval(RectF(frontX - h * 0.028f, -len * 0.94f, frontX + h * 0.030f, -len * 0.68f), fillPaint)
        canvas.drawArc(RectF(frontX - h * 0.028f, -len * 0.94f, frontX + h * 0.030f, -len * 0.68f), 0f, 180f, false, outlinePaint)
        val ribP = Paint(outlinePaint).apply { strokeWidth = (outlinePaint.strokeWidth * 0.4f).coerceAtLeast(1f); color = darken(shirt, 0.88f) }
        for (ri in -2..2) {
          val rx = ri * h * 0.018f
          canvas.drawLine(rx, -len * 0.68f, rx, -len * 0.14f, ribP)
        }
      }
      CharacterOutfit.KURTA_DHOTI, CharacterOutfit.GAMCHA_KURTA -> {
        // Centered small round kurta neckline + vertical button placket
        drawCenteredRoundNeck()
        canvas.drawLine(0f, vApexY, 0f, -len * 0.36f, outlinePaint)
        fillPaint.color = accent
        for (bi in 0..2) {
          canvas.drawCircle(0f, -len * (0.68f - bi * 0.12f), h * 0.0065f, fillPaint)
        }
      }
      CharacterOutfit.SAREE_TRADITIONAL, CharacterOutfit.BRIDE_LEHENGA -> {
        // Diagonal saree pallu drape + decorative gold border
        fillPaint.color = pants
        val pallu = Path().apply {
          moveTo(backNeckX * 0.85f, -len * 0.94f)
          lineTo(frontChestX * 0.36f, -len * 0.90f)
          lineTo(frontBellyX * 1.05f, -len * 0.08f)
          lineTo(backHipX * 0.55f, len * 0.06f)
          close()
        }
        canvas.drawPath(pallu, fillPaint)
        fillPaint.color = accent
        canvas.drawLine(frontChestX * 0.34f, -len * 0.90f, frontBellyX * 1.04f, -len * 0.08f, Paint(outlinePaint).apply { color = accent; strokeWidth = outlinePaint.strokeWidth * 1.35f })
        canvas.drawPath(pallu, outlinePaint)
      }
      CharacterOutfit.SALWAR_KAMEEZ, CharacterOutfit.PARTY_DRESS, CharacterOutfit.FROCK_DRESS -> {
        // Rounded collar neckline + soft dupatta / lapel fold
        fillPaint.color = skin
        canvas.drawOval(RectF(frontX - h * 0.022f, -len * 1.02f, frontX + h * 0.026f, -len * 0.80f), fillPaint)
        canvas.drawArc(RectF(frontX - h * 0.022f, -len * 1.02f, frontX + h * 0.026f, -len * 0.80f), 0f, 180f, false, outlinePaint)
        if (style.outfit == CharacterOutfit.SALWAR_KAMEEZ) {
          fillPaint.color = accent
          val dupatta = Path().apply {
            moveTo(backNeckX * 0.6f, -len * 0.94f)
            lineTo(frontChestX * 0.35f, -len * 0.90f)
            lineTo(frontBellyX * 0.92f, -len * 0.16f)
            lineTo(frontChestX * 0.12f, -len * 0.10f)
            close()
          }
          canvas.drawPath(dupatta, fillPaint)
          canvas.drawPath(dupatta, outlinePaint)
        }
      }
      CharacterOutfit.SCHOOL_UNIFORM -> {
        // Crisp white collar + school tie
        fillPaint.color = Color.argb(alphaInt, 248, 250, 252)
        val col = Path().apply {
          moveTo(backNeckX * 0.6f, -len * 0.96f)
          lineTo(frontChestX * 0.62f, -len * 0.92f)
          lineTo(frontX, -len * 0.78f)
          close()
        }
        canvas.drawPath(col, fillPaint); canvas.drawPath(col, outlinePaint)
        fillPaint.color = accent
        val tie = Path().apply {
          moveTo(frontX - h * 0.010f, -len * 0.82f)
          lineTo(frontX + h * 0.010f, -len * 0.82f)
          lineTo(frontX + h * 0.015f, -len * 0.36f)
          lineTo(frontX, -len * 0.25f)
          lineTo(frontX - h * 0.015f, -len * 0.36f)
          close()
        }
        canvas.drawPath(tie, fillPaint); canvas.drawPath(tie, outlinePaint)
      }
      CharacterOutfit.CHECK_SHIRT -> {
        // Double shirt collar flaps + front pocket + central button placket
        fillPaint.color = shirtLight
        val collar = Path().apply {
          moveTo(backNeckX * 0.5f, -len * 0.96f)
          lineTo(frontX, -len * 0.76f)
          lineTo(frontChestX * 0.65f, -len * 0.91f)
          close()
        }
        canvas.drawPath(collar, fillPaint); canvas.drawPath(collar, outlinePaint)
        canvas.drawRoundRect(RectF(frontX * 0.08f, -len * 0.64f, frontX * 0.68f, -len * 0.44f), 4f, 4f, outlinePaint)
      }
      CharacterOutfit.DOCTOR_COAT, CharacterOutfit.TEACHER_FORMAL, CharacterOutfit.VAKIL_COAT,
      CharacterOutfit.JUDGE_ROBE, CharacterOutfit.NETAJI_JACKET -> {
        fillPaint.color = if (style.outfit == CharacterOutfit.DOCTOR_COAT) Color.argb(alphaInt, 37, 99, 235) else Color.argb(alphaInt, 248, 250, 252)
        val innerV = Path().apply {
          moveTo(backNeckX * 0.35f, -len * 0.95f)
          lineTo(frontChestX * 0.56f, -len * 0.92f)
          lineTo(frontX, -len * 0.46f)
          close()
        }
        canvas.drawPath(innerV, fillPaint); canvas.drawPath(innerV, outlinePaint)
        canvas.drawLine(frontX, -len * 0.46f, frontX, len * 0.08f, outlinePaint)
        if (style.outfit == CharacterOutfit.NETAJI_JACKET) {
          fillPaint.color = Color.argb(alphaInt, 244, 63, 94)
          canvas.drawCircle(frontX * 0.72f, -len * 0.62f, h * 0.012f, fillPaint)
        }
      }
      CharacterOutfit.POLICE_DAROGA, CharacterOutfit.POLICE_SIPAHI, CharacterOutfit.DRIVER_UNIFORM -> {
        canvas.drawLine(frontX, -len * 0.90f, frontX, len * 0.08f, outlinePaint)
        fillPaint.color = accent
        canvas.drawRect(frontX * 0.1f, -len * 0.64f, frontX * 0.72f, -len * 0.46f, fillPaint)
        canvas.drawRect(frontX * 0.1f, -len * 0.64f, frontX * 0.72f, -len * 0.46f, outlinePaint)
      }
      CharacterOutfit.FAUJI_CAMO -> {
        fillPaint.color = darken(shirt, 0.62f)
        canvas.drawOval(RectF(backHipX * 0.55f, -len * 0.76f, frontX * 0.35f, -len * 0.48f), fillPaint)
        canvas.drawOval(RectF(frontX * 0.2f, -len * 0.38f, frontBellyX * 0.85f, -len * 0.12f), fillPaint)
        fillPaint.color = lighten(shirt, 1.24f)
        canvas.drawOval(RectF(-backHipX * 0.15f, -len * 0.55f, frontBellyX * 0.55f, -len * 0.32f), fillPaint)
      }
      CharacterOutfit.MINI_SHORTS_CROP, CharacterOutfit.BEACHWEAR_TWO_PIECE -> {
        // Midriff bare waist below cropped/bikini top
        val cropBottom = if (style.outfit == CharacterOutfit.BEACHWEAR_TWO_PIECE) -len * 0.54f else -len * 0.42f
        fillPaint.color = skin
        canvas.drawRect(backHipX * 1.15f, cropBottom, frontBellyX * 1.15f, len * 0.16f, fillPaint)
        canvas.drawLine(backHipX * 1.15f, cropBottom, frontBellyX * 1.15f, cropBottom, outlinePaint)
        if (style.outfit == CharacterOutfit.BEACHWEAR_TWO_PIECE) {
          // Top neckline / bikini strap cut + center tie accent
          canvas.drawOval(RectF(frontX - h * 0.028f, -len * 1.03f, frontX + h * 0.034f, -len * 0.76f), fillPaint)
          canvas.drawArc(RectF(frontX - h * 0.028f, -len * 1.03f, frontX + h * 0.034f, -len * 0.76f), 0f, 180f, false, outlinePaint)
          fillPaint.color = accent
          canvas.drawCircle(frontX, cropBottom - h * 0.006f, h * 0.011f, fillPaint)
        }
      }
      CharacterOutfit.WIDE_GOWN, CharacterOutfit.ANKLE_MAXI -> {
        // Sweetheart / wide scoop collar neckline + bodice seam
        fillPaint.color = skin
        canvas.drawOval(RectF(frontX - h * 0.026f, -len * 1.03f, frontX + h * 0.030f, -len * 0.78f), fillPaint)
        canvas.drawArc(RectF(frontX - h * 0.026f, -len * 1.03f, frontX + h * 0.030f, -len * 0.78f), 0f, 180f, false, outlinePaint)
        fillPaint.color = accent
        canvas.drawLine(backHipX * 0.8f, -len * 0.28f, frontBellyX * 0.8f, -len * 0.28f, outlinePaint)
      }
      CharacterOutfit.MODERN_HOODIE -> {
        // Hoodie front kangaroo pocket & neck drawstrings
        fillPaint.color = darken(shirt, 0.86f)
        val pocket = Path().apply {
          moveTo(frontX * 0.05f, -len * 0.36f)
          lineTo(frontBellyX * 0.78f, -len * 0.36f)
          lineTo(frontBellyX * 0.88f, -len * 0.08f)
          lineTo(-backHipX * 0.10f, -len * 0.08f)
          close()
        }
        canvas.drawPath(pocket, fillPaint); canvas.drawPath(pocket, outlinePaint)
        val laceP = Paint(outlinePaint).apply { color = Color.argb(alphaInt, 248, 250, 252); strokeWidth = outlinePaint.strokeWidth * 0.75f }
        canvas.drawLine(frontX * 0.45f, -len * 0.90f, frontX * 0.32f, -len * 0.56f, laceP)
        canvas.drawLine(frontX * 0.72f, -len * 0.88f, frontX * 0.66f, -len * 0.54f, laceP)
      }
      CharacterOutfit.DENIM_JACKET -> {
        // White inner tee V + twin jacket lapels + flap pocket
        fillPaint.color = Color.argb(alphaInt, 248, 250, 252)
        val teeV = Path().apply {
          moveTo(frontX * 0.20f, -len * 0.94f)
          lineTo(frontX * 0.88f, -len * 0.90f)
          lineTo(frontX * 0.58f, -len * 0.24f)
          close()
        }
        canvas.drawPath(teeV, fillPaint); canvas.drawPath(teeV, outlinePaint)
        canvas.drawLine(frontX * 0.55f, -len * 0.24f, frontX * 0.55f, len * 0.08f, outlinePaint)
        canvas.drawRoundRect(RectF(frontX * 0.02f, -len * 0.64f, frontX * 0.44f, -len * 0.42f), 4f, 4f, outlinePaint)
      }
      CharacterOutfit.PARK_PLAID_OPEN -> {
        // Open modern check shirt V-neck collar showing skin/tee + crisp collar lapels + buttons
        fillPaint.color = skin
        val vNeck = Path().apply {
          moveTo(backNeckX * 0.68f, -len * 0.96f)
          lineTo(frontChestX * 0.68f, -len * 0.96f)
          lineTo(frontX * 0.14f, -len * 0.42f)
          close()
        }
        canvas.drawPath(vNeck, fillPaint)
        canvas.drawPath(vNeck, outlinePaint)
        val lapelP = Paint(outlinePaint).apply { strokeWidth = (outlinePaint.strokeWidth * 0.9f).coerceAtLeast(1.4f) }
        fillPaint.color = shirtLight
        val leftLapel = Path().apply {
          moveTo(backNeckX * 0.68f, -len * 0.96f)
          lineTo(backNeckX * 1.15f, -len * 0.62f)
          lineTo(frontX * 0.08f, -len * 0.48f)
          close()
        }
        val rightLapel = Path().apply {
          moveTo(frontChestX * 0.68f, -len * 0.96f)
          lineTo(frontChestX * 0.98f, -len * 0.62f)
          lineTo(frontX * 0.20f, -len * 0.48f)
          close()
        }
        canvas.drawPath(leftLapel, fillPaint); canvas.drawPath(leftLapel, lapelP)
        canvas.drawPath(rightLapel, fillPaint); canvas.drawPath(rightLapel, lapelP)
        canvas.drawLine(frontX * 0.14f, -len * 0.42f, frontX * 0.14f, len * 0.08f, outlinePaint)
      }
      CharacterOutfit.PARK_SASH_DRESS -> {
        // Clean cute sleeveless pastel dress bodice with rounded neckline & delicate shoulder straps
        fillPaint.color = skin
        val scoop = Path().apply {
          moveTo(backNeckX * 0.85f, -len * 0.96f)
          quadTo(frontX * 0.1f, -len * 0.62f, frontChestX * 0.72f, -len * 0.95f)
          close()
        }
        canvas.drawPath(scoop, fillPaint)
        canvas.drawPath(scoop, outlinePaint)
      }
      CharacterOutfit.CAVEMAN_PELT, CharacterOutfit.TRIBE_FUR_PELT -> {
        // Diagonal one-shoulder primitive pelt + animal spots / fur ticks
        fillPaint.color = skin
        val shoulderBare = Path().apply {
          moveTo(backNeckX * 0.2f, -len * 1.02f)
          lineTo(frontChestX * 1.15f, -len * 1.02f)
          lineTo(frontChestX * 1.15f, -len * 0.52f)
          close()
        }
        canvas.drawPath(shoulderBare, fillPaint)
        canvas.drawLine(backNeckX * 0.2f, -len * 1.02f, frontChestX * 1.15f, -len * 0.52f, outlinePaint)
        if (style.outfit == CharacterOutfit.TRIBE_FUR_PELT) {
          val tuftP = Paint(outlinePaint).apply {
            strokeWidth = (outlinePaint.strokeWidth * 0.58f).coerceAtLeast(1.1f)
            color = accent
          }
          val tufts = listOf(
            -0.36f to -0.64f, -0.14f to -0.44f, 0.14f to -0.62f,
            0.34f to -0.36f, -0.26f to -0.24f, 0.08f to -0.16f,
          )
          tufts.forEach { (fx, fy) ->
            canvas.drawLine(frontBellyX * fx, len * fy, frontBellyX * (fx + 0.06f), len * (fy + 0.11f), tuftP)
          }
        } else {
          fillPaint.color = accent
          canvas.drawOval(RectF(backHipX * 0.55f, -len * 0.68f, backHipX * 0.10f, -len * 0.50f), fillPaint)
          canvas.drawOval(RectF(frontX * 0.05f, -len * 0.46f, frontX * 0.55f, -len * 0.26f), fillPaint)
          canvas.drawOval(RectF(-backHipX * 0.15f, -len * 0.78f, frontBellyX * 0.45f, -len * 0.62f), fillPaint)
        }
      }
      CharacterOutfit.JESTER_MOTLEY -> {
        // Harlequin split half + jagged collar trim with golden bells
        fillPaint.color = accent
        canvas.drawRect(frontX, -len * 1.02f, frontBellyX * 1.15f, len * 0.14f, fillPaint)
        canvas.drawLine(frontX, -len * 0.98f, frontX, len * 0.10f, outlinePaint)
        fillPaint.color = Color.argb(alphaInt, 250, 204, 21)
        val ruff = Path().apply {
          moveTo(backHipX * 0.92f, -len * 0.94f)
          lineTo(backHipX * 0.35f, -len * 0.70f)
          lineTo(frontX, -len * 0.88f)
          lineTo(frontChestX * 0.55f, -len * 0.70f)
          lineTo(frontChestX * 0.96f, -len * 0.92f)
          close()
        }
        canvas.drawPath(ruff, fillPaint); canvas.drawPath(ruff, outlinePaint)
      }
      CharacterOutfit.KNIGHT_ARMOR -> {
        // Steel breastplate ridges + knight chest cross emblem
        val plateShade = darken(shirt, 0.78f)
        fillPaint.color = plateShade
        canvas.drawArc(RectF(backHipX * 0.85f, -len * 0.96f, frontBellyX * 0.92f, -len * 0.42f), 0f, 180f, false, outlinePaint)
        canvas.drawLine(frontX, -len * 0.94f, frontX, -len * 0.08f, outlinePaint)
        fillPaint.color = accent
        canvas.drawRect(frontX - h * 0.008f, -len * 0.76f, frontX + h * 0.008f, -len * 0.48f, fillPaint)
        canvas.drawRect(frontX - h * 0.028f, -len * 0.67f, frontX + h * 0.028f, -len * 0.61f, fillPaint)
      }
      CharacterOutfit.CAFE_APRON -> {
        // Contrasting apron over crisp tee/shirt
        fillPaint.color = accent
        val apron = RectF(backHipX * 0.72f, -len * 0.74f, frontBellyX * 0.80f, len * 0.12f)
        canvas.drawRoundRect(apron, 6f, 6f, fillPaint)
        canvas.drawRoundRect(apron, 6f, 6f, outlinePaint)
        val strapP = Paint(outlinePaint).apply { color = accent; strokeWidth = outlinePaint.strokeWidth * 1.4f }
        canvas.drawLine(backHipX * 0.55f, -len * 0.92f, apron.left + h * 0.01f, apron.top, strapP)
        canvas.drawLine(frontBellyX * 0.60f, -len * 0.92f, apron.right - h * 0.01f, apron.top, strapP)
      }
      CharacterOutfit.PRIEST_CASSOCK -> {
        // White clerical collar tab + gold cross pendant
        fillPaint.color = Color.argb(alphaInt, 248, 250, 252)
        canvas.drawRoundRect(RectF(frontX - h * 0.014f, -len * 0.98f, frontX + h * 0.014f, -len * 0.84f), 3f, 3f, fillPaint)
        canvas.drawRoundRect(RectF(frontX - h * 0.014f, -len * 0.98f, frontX + h * 0.014f, -len * 0.84f), 3f, 3f, outlinePaint)
        fillPaint.color = accent
        canvas.drawRect(frontX - h * 0.005f, -len * 0.74f, frontX + h * 0.005f, -len * 0.50f, fillPaint)
        canvas.drawRect(frontX - h * 0.018f, -len * 0.67f, frontX + h * 0.018f, -len * 0.61f, fillPaint)
      }
      CharacterOutfit.BLAZER_SKIRT, CharacterOutfit.TRENCHCOAT -> {
        // Tailored blazer/trenchcoat lapel + inner contrast top
        fillPaint.color = accent
        val innerV = Path().apply {
          moveTo(backNeckX * 0.35f, -len * 0.95f)
          lineTo(frontChestX * 0.56f, -len * 0.92f)
          lineTo(frontX, -len * 0.42f)
          close()
        }
        canvas.drawPath(innerV, fillPaint); canvas.drawPath(innerV, outlinePaint)
        canvas.drawLine(frontX, -len * 0.42f, frontX, len * 0.08f, outlinePaint)
        fillPaint.color = darken(shirt, 0.72f)
        for (bi in 0..1) {
          canvas.drawCircle(frontX + h * 0.016f, -len * (0.34f - bi * 0.14f), h * 0.007f, fillPaint)
        }
      }
      CharacterOutfit.HERO_CAPE_SUIT -> {
        // Bold hero chest diamond emblem
        fillPaint.color = accent
        val emblem = Path().apply {
          moveTo(frontX, -len * 0.76f)
          lineTo(frontX + h * 0.032f, -len * 0.60f)
          lineTo(frontX, -len * 0.42f)
          lineTo(frontX - h * 0.032f, -len * 0.60f)
          close()
        }
        canvas.drawPath(emblem, fillPaint); canvas.drawPath(emblem, outlinePaint)
      }
      CharacterOutfit.STRIPED_TEE -> {
        fillPaint.color = accent
        for (si in 0..4) {
          val syTop = -len * (0.86f - si * 0.18f)
          canvas.drawRect(backHipX * 1.15f, syTop, frontBellyX * 1.15f, syTop + len * 0.075f, fillPaint)
        }
        drawCenteredRoundNeck()
      }
      else -> {
        // Clean small rounded collar cut directly beneath the neck
        drawCenteredRoundNeck()
      }
    }

    // Centered vertical button placket ("button wali patti") starting cleanly below the rounded collar
    val drawsButtonPlacket = style.outfit in setOf(
      CharacterOutfit.CASUAL, CharacterOutfit.CHECK_SHIRT, CharacterOutfit.TSHIRT_SHORTS,
      CharacterOutfit.STRIPED_TEE, CharacterOutfit.POLICE_DAROGA, CharacterOutfit.POLICE_SIPAHI,
      CharacterOutfit.DRIVER_UNIFORM, CharacterOutfit.FAUJI_CAMO, CharacterOutfit.GROOM_SHERWANI,
      CharacterOutfit.RAJA_ROYAL, CharacterOutfit.KURTA_DHOTI, CharacterOutfit.GAMCHA_KURTA,
    )
    if (drawsButtonPlacket) {
      val pattiHalfW = (h * 0.0115f).coerceAtLeast(2.2f)
      val pattiTop = vApexY
      val pattiBot = -len * 0.18f
      val pattiRect = RectF(frontX - pattiHalfW, pattiTop, frontX + pattiHalfW, pattiBot)
      val trimP = Paint(outlinePaint).apply { strokeWidth = (outlinePaint.strokeWidth * 0.58f).coerceAtLeast(1.1f) }
      fillPaint.color = lighten(shirt, 1.10f)
      canvas.drawRoundRect(pattiRect, 3f, 3f, fillPaint)
      canvas.drawRoundRect(pattiRect, 3f, 3f, trimP)
      val btnR = (h * 0.0062f).coerceIn(1.5f, 3.4f)
      for (bi in 0..2) {
        val by = -len * (0.66f - bi * 0.16f)
        fillPaint.color = darken(shirt, 0.52f)
        canvas.drawCircle(frontX, by, btnR * 1.15f, fillPaint)
        fillPaint.color = Color.argb(alphaInt, 248, 250, 252)
        canvas.drawCircle(frontX, by, btnR * 0.72f, fillPaint)
      }
    }

    // Crisp waistband / belt strap ("patti") on non-kurta outfits (skip on kurtas so hem slit stays clean)
    val isKurtaOutfit = style.outfit in setOf(
      CharacterOutfit.KURTA_DHOTI, CharacterOutfit.GAMCHA_KURTA, CharacterOutfit.SALWAR_KAMEEZ,
    )
    if (style.outfit != CharacterOutfit.BEACHWEAR_TWO_PIECE && !isKurtaOutfit) {
      val usesSash = style.outfit in setOf(
        CharacterOutfit.SAREE_TRADITIONAL, CharacterOutfit.FROCK_DRESS, CharacterOutfit.PARTY_DRESS,
        CharacterOutfit.WIDE_GOWN, CharacterOutfit.ANKLE_MAXI, CharacterOutfit.VEST_LUNGI,
      )
      val pattiColor = if (usesSash) darken(accent, 0.88f) else darken(pants, 0.45f)
      val beltTop = -len * 0.155f
      val beltBot = -len * 0.035f
      val pattiRect = RectF(backHipX * 1.06f, beltTop, frontBellyX * 1.06f, beltBot)
      fillPaint.color = pattiColor
      canvas.drawRect(pattiRect, fillPaint)
      val pattiOutline = Paint(outlinePaint).apply { strokeWidth = (outlinePaint.strokeWidth * 0.72f).coerceAtLeast(1.3f) }
      canvas.drawLine(pattiRect.left, pattiRect.top, pattiRect.right, pattiRect.top, pattiOutline)
      canvas.drawLine(pattiRect.left, pattiRect.bottom, pattiRect.right, pattiRect.bottom, pattiOutline)
      // Small front clasp / patti highlight
      fillPaint.color = if (usesSash) lighten(accent, 1.18f) else Color.argb(alphaInt, 250, 204, 21)
      val claspCx = 0f
      val buckle = RectF(claspCx - h * 0.015f, beltTop + len * 0.01f, claspCx + h * 0.015f, beltBot - len * 0.01f)
      canvas.drawRoundRect(buckle, 3f, 3f, fillPaint)
      canvas.drawRoundRect(buckle, 3f, 3f, pattiOutline)
    }
    canvas.restore() // end torsoPath clip

    // Crisp comic ink outline on torso (deterministic sketch/marker/flat styles supported)
    ComicCharacterPartPainters.drawArtOutline(canvas, torsoPath, outlinePaint, style.artStyle, seed = 3.6f)

    // Seamless centered rounded neck bridge over the top collar outline so neck flows straight into the body
    val usesCenteredRoundNeck = style.outfit in setOf(
      CharacterOutfit.CASUAL, CharacterOutfit.CHECK_SHIRT, CharacterOutfit.TSHIRT_SHORTS,
      CharacterOutfit.STRIPED_TEE, CharacterOutfit.KURTA_DHOTI, CharacterOutfit.GAMCHA_KURTA,
      CharacterOutfit.SALWAR_KAMEEZ, CharacterOutfit.POLICE_DAROGA, CharacterOutfit.POLICE_SIPAHI,
      CharacterOutfit.DRIVER_UNIFORM, CharacterOutfit.FAUJI_CAMO, CharacterOutfit.GROOM_SHERWANI,
      CharacterOutfit.RAJA_ROYAL,
    )
    if (usesCenteredRoundNeck) {
      fillPaint.colorFilter = null
      fillPaint.alpha = alphaInt
      val neckBaseShade = darken(skin, 0.88f)
      fillPaint.shader = LinearGradient(-vHalfW, 0f, vHalfW, 0f, neckBaseShade, darken(neckBaseShade, 0.90f), Shader.TileMode.CLAMP)
      val openNeckTop = -len * 0.90f
      val bridgePath = Path().apply {
        moveTo(-vHalfW, openNeckTop)
        lineTo(vHalfW, openNeckTop)
        lineTo(vHalfW, -len * 0.875f)
        quadTo(0f, vCtrlY, -vHalfW, -len * 0.875f)
        close()
      }
      canvas.drawPath(bridgePath, fillPaint)
      fillPaint.shader = null
      val curveOutline = Path().apply {
        moveTo(-vHalfW, -len * 0.875f)
        quadTo(0f, vCtrlY, vHalfW, -len * 0.875f)
      }
      canvas.drawPath(curveOutline, outlinePaint)
    }

    // Gamcha (checkered red/accent scarf) draped over shoulder with swaying tail
    if (style.hasGamcha || style.outfit == CharacterOutfit.GAMCHA_KURTA) {
      val gamchaCol = if (style.accentColorHex == 0xFFFACC15L && style.outfit == CharacterOutfit.GAMCHA_KURTA) {
        Color.argb(alphaInt, 220, 38, 38)
      } else accent
      fillPaint.color = gamchaCol
      val gamchaPath = Path().apply {
        moveTo(backNeckX * 0.2f, -len * 0.95f)
        quadTo(frontChestX * 0.48f, -len * 0.92f, frontChestX * 0.62f, -len * 0.66f)
        cubicTo(frontChestX * 0.78f, -len * 0.34f, frontChestX * 0.58f + sway, -len * 0.05f, frontChestX * 0.45f + sway * 1.3f, len * 0.14f)
        lineTo(frontChestX * 0.08f + sway * 1.3f, len * 0.12f)
        cubicTo(frontChestX * 0.18f, -len * 0.24f, frontChestX * 0.10f, -len * 0.64f, -backNeckX * 0.1f, -len * 0.90f)
        close()
      }
      canvas.drawPath(gamchaPath, fillPaint)
      // White gamcha stripe detail
      val gStripe = Paint(outlinePaint).apply { color = Color.argb(alphaInt, 248, 250, 252); strokeWidth = outlinePaint.strokeWidth * 0.6f }
      canvas.drawLine(frontChestX * 0.16f + sway, len * 0.04f, frontChestX * 0.42f + sway, len * 0.05f, gStripe)
      canvas.drawPath(gamchaPath, outlinePaint)
    }

    // Gold neck chain
    if (style.hasNeckChain) {
      val chainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.style = Paint.Style.STROKE
        this.strokeWidth = (h * 0.0075f).coerceIn(1.4f, 3.2f)
        this.color = Color.argb(alphaInt, 250, 204, 21)
      }
      canvas.drawArc(
        RectF(frontChestX * 0.18f, -len * 1.00f, frontChestX * 0.72f, -len * 0.72f),
        12f, 156f, false, chainPaint,
      )
    }
    canvas.restore()
  }

  private fun drawLowerSkirtDrapes(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    torso: BoneWorldTransform,
    style: CharacterRigStyle,
    h: Float,
    ts: Float,
    sway: Float,
    shirt: Int,
    shirtShade: Int,
    pants: Int,
    pantsShade: Int,
    accent: Int,
  ) {
    val hasSkirt = style.outfit in setOf(
      CharacterOutfit.PARTY_DRESS, CharacterOutfit.FROCK_DRESS, CharacterOutfit.SAREE_TRADITIONAL,
      CharacterOutfit.BRIDE_LEHENGA, CharacterOutfit.VEST_LUNGI, CharacterOutfit.KURTA_DHOTI,
      CharacterOutfit.GAMCHA_KURTA, CharacterOutfit.SALWAR_KAMEEZ,
      CharacterOutfit.WIDE_GOWN, CharacterOutfit.ANKLE_MAXI,
      CharacterOutfit.CAVEMAN_PELT, CharacterOutfit.TRIBE_FUR_PELT, CharacterOutfit.PRIEST_CASSOCK, CharacterOutfit.BLAZER_SKIRT,
      CharacterOutfit.TRENCHCOAT, CharacterOutfit.KNIGHT_ARMOR, CharacterOutfit.PARK_SASH_DRESS,
    ) || (style.outfit == CharacterOutfit.SCHOOL_UNIFORM && style.hasDressRibbon)
    if (!hasSkirt) return

    val len = hypot(torso.endX - torso.startX, torso.endY - torso.startY).coerceAtLeast(10f)
    val ang = atan2(torso.endY - torso.startY, torso.endX - torso.startX) * (180f / PI.toFloat())
    val isSlim = style.bodyBuild == BodyBuild.SLIM
    val backHipX = if (rig.isFrontView) -h * (if (isSlim) 0.072f else 0.092f) * ts else -h * (if (isSlim) 0.068f else 0.082f) * ts
    val frontBellyX = if (rig.isFrontView) -backHipX else h * (if (isSlim) 0.082f else 0.106f) * ts

    canvas.save()
    canvas.translate(torso.startX, torso.startY)
    canvas.rotate(ang + 90f)
    if (rig.flipX) canvas.scale(-1f, 1f)

    val isLungiOrSaree = style.outfit == CharacterOutfit.VEST_LUNGI ||
      style.outfit == CharacterOutfit.SAREE_TRADITIONAL ||
      style.outfit == CharacterOutfit.BRIDE_LEHENGA
    val isKurtaHem = style.outfit == CharacterOutfit.KURTA_DHOTI ||
      style.outfit == CharacterOutfit.GAMCHA_KURTA ||
      style.outfit == CharacterOutfit.SALWAR_KAMEEZ

    val dropRatio = when {
      style.outfit == CharacterOutfit.ANKLE_MAXI -> 1.24f
      style.outfit == CharacterOutfit.PRIEST_CASSOCK -> 1.18f
      style.outfit == CharacterOutfit.WIDE_GOWN -> 1.08f
      style.outfit == CharacterOutfit.SAREE_TRADITIONAL || style.outfit == CharacterOutfit.BRIDE_LEHENGA -> 1.05f
      style.outfit == CharacterOutfit.VEST_LUNGI || style.outfit == CharacterOutfit.TRENCHCOAT -> 0.88f
      style.outfit == CharacterOutfit.KNIGHT_ARMOR || style.outfit == CharacterOutfit.CAVEMAN_PELT || style.outfit == CharacterOutfit.TRIBE_FUR_PELT -> 0.42f
      isKurtaHem -> 0.44f
      else -> 0.56f
    }
    val flare = when {
      style.outfit == CharacterOutfit.WIDE_GOWN -> 2.15f
      style.outfit == CharacterOutfit.ANKLE_MAXI -> 1.48f
      isKurtaHem || style.outfit == CharacterOutfit.TRENCHCOAT -> 1.15f
      else -> 1.38f
    }
    val skirtColor = when {
      isLungiOrSaree || style.outfit == CharacterOutfit.SCHOOL_UNIFORM || style.outfit == CharacterOutfit.BLAZER_SKIRT -> pants
      else -> shirt
    }
    val skirtShade = when {
      isLungiOrSaree || style.outfit == CharacterOutfit.SCHOOL_UNIFORM || style.outfit == CharacterOutfit.BLAZER_SKIRT -> pantsShade
      else -> shirtShade
    }

    val cutDepth = style.garmentCutDepth.coerceIn(0.05f, 0.70f)
    val skirtSlitH = len * dropRatio * (0.20f + cutDepth * 0.48f)
    val skirtBotY = len * dropRatio
    val lHemX = backHipX * flare + sway * 0.6f
    val rHemX = frontBellyX * flare + sway
    val skirtMidX = (lHemX + rHemX) * 0.5f
    val slitSpan = (rHemX - lHemX) * 0.14f
    val applySkirtCut = isKurtaHem || style.outfit == CharacterOutfit.TRENCHCOAT || style.garmentCut != GarmentCutStyle.NONE && !isLungiOrSaree
    val skirt = Path().apply {
      moveTo(backHipX * 0.92f, -len * 0.10f)
      quadTo(frontBellyX * 0.25f, -len * 0.05f, frontBellyX * 0.96f, -len * 0.10f)
      cubicTo(
        frontBellyX * 1.15f, len * dropRatio * 0.4f,
        rHemX, len * dropRatio * 0.82f,
        rHemX, if (applySkirtCut && style.garmentCut == GarmentCutStyle.CURVED_HEM) skirtBotY - skirtSlitH * 0.55f else skirtBotY,
      )
      if (applySkirtCut) {
        when (style.garmentCut) {
          GarmentCutStyle.SIDE_SLIT -> {
            quadTo(skirtMidX, skirtBotY + len * 0.06f, lHemX + slitSpan * 2.2f, skirtBotY)
            lineTo(lHemX + slitSpan * 1.0f, skirtBotY - skirtSlitH)
            lineTo(lHemX, skirtBotY - len * 0.02f)
          }
          GarmentCutStyle.DOUBLE_SLIT -> {
            lineTo(rHemX - slitSpan * 1.0f, skirtBotY - skirtSlitH)
            lineTo(rHemX - slitSpan * 2.2f, skirtBotY)
            quadTo(skirtMidX, skirtBotY + len * 0.06f, lHemX + slitSpan * 2.2f, skirtBotY)
            lineTo(lHemX + slitSpan * 1.0f, skirtBotY - skirtSlitH)
            lineTo(lHemX, skirtBotY - len * 0.02f)
          }
          GarmentCutStyle.CURVED_HEM -> {
            quadTo(skirtMidX, skirtBotY + len * 0.14f, lHemX, skirtBotY - skirtSlitH * 0.55f)
          }
          GarmentCutStyle.CENTER_SPLIT -> {
            lineTo(skirtMidX + slitSpan * 0.85f, skirtBotY)
            lineTo(skirtMidX, skirtBotY - skirtSlitH)
            lineTo(skirtMidX - slitSpan * 0.85f, skirtBotY)
            lineTo(lHemX, skirtBotY)
          }
          GarmentCutStyle.NONE -> {
            quadTo(frontBellyX * 0.2f + sway * 0.5f, len * (dropRatio + 0.08f), lHemX, skirtBotY)
          }
        }
      } else {
        quadTo(frontBellyX * 0.2f + sway * 0.5f, len * (dropRatio + 0.08f), lHemX, skirtBotY)
      }
      cubicTo(
        backHipX * 1.16f + sway * 0.4f, len * dropRatio * 0.65f,
        backHipX * 1.02f, len * dropRatio * 0.30f,
        backHipX * 0.92f, -len * 0.10f,
      )
      close()
    }

    fillPaint.colorFilter = null
    fillPaint.alpha = Color.alpha(skirtColor)
    fillPaint.shader = LinearGradient(backHipX, 0f, frontBellyX, 0f, skirtShade, skirtColor, Shader.TileMode.CLAMP)
    canvas.drawPath(skirt, fillPaint)
    fillPaint.shader = null

    val skirtPattern = style.resolvedClothPattern()
    if (skirtPattern != ClothPattern.NONE) {
      canvas.save()
      canvas.clipPath(skirt)
      ComicCharacterPartPainters.drawClothPatternInBounds(
        canvas = canvas,
        left = backHipX * flare - h * 0.04f,
        top = -len * 0.14f,
        right = frontBellyX * flare + h * 0.04f,
        bottom = len * (dropRatio + 0.12f),
        baseColor = skirtColor,
        pattern = skirtPattern,
        cellSize = ((frontBellyX - backHipX) * 0.22f).coerceAtLeast(6f),
        strokeW = (h * 0.0070f).coerceIn(1.2f, 3.0f),
        alphaInt = Color.alpha(skirtColor),
      )
      canvas.restore()
    }

    // Natural fabric pleat / fold lines
    val foldPaint = Paint(outlinePaint).apply { strokeWidth = (outlinePaint.strokeWidth * 0.55f).coerceAtLeast(1.1f) }
    val midX = (backHipX + frontBellyX) * 0.5f + sway * 0.4f
    canvas.drawLine(midX, len * 0.04f, midX + sway * 0.3f, len * (dropRatio - 0.04f), foldPaint)
    canvas.drawLine(frontBellyX * 0.55f, len * 0.06f, frontBellyX * 0.68f + sway * 0.5f, len * (dropRatio - 0.05f), foldPaint)

    if (style.outfit == CharacterOutfit.SAREE_TRADITIONAL || style.outfit == CharacterOutfit.BRIDE_LEHENGA) {
      fillPaint.color = accent
      canvas.drawRect(backHipX * flare * 0.92f + sway * 0.6f, len * (dropRatio - 0.12f), frontBellyX * flare * 0.95f + sway, len * dropRatio, fillPaint)
    }

    canvas.drawPath(skirt, outlinePaint)

    // Waist sash & bow ribbon for dresses/frocks
    if (style.hasDressRibbon) {
      fillPaint.color = Color.argb(Color.alpha(shirt), 248, 250, 252)
      val sash = RectF(backHipX * 0.94f, -len * 0.13f, frontBellyX * 0.98f, 0f)
      canvas.drawRoundRect(sash, 8f, 8f, fillPaint)
      canvas.drawRoundRect(sash, 8f, 8f, outlinePaint)
      val bowTail = Path().apply {
        moveTo(frontBellyX * 0.62f, -len * 0.04f)
        lineTo(frontBellyX * 1.15f + sway, len * 0.25f)
        lineTo(frontBellyX * 0.88f + sway, len * 0.31f)
        lineTo(frontBellyX * 0.52f, len * 0.02f)
        close()
      }
      canvas.drawPath(bowTail, fillPaint)
      canvas.drawPath(bowTail, outlinePaint)
    }

    canvas.restore()
  }

  private fun drawTribeStickFootTick(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    boneId: BoneId,
    h: Float,
    wf: Float,
    alphaInt: Int,
  ) {
    val b = rig.bones[boneId] ?: return
    val footP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      color = Color.argb(alphaInt, 21, 21, 24)
      strokeWidth = (h * 0.022f * wf).coerceIn(3.6f, 10.5f)
    }
    val dir = if (rig.flipX) -1f else 1f
    val footLen = (h * 0.042f).coerceAtLeast(7f)
    val ex = if (rig.isFrontView) {
      b.startX + (if (boneId == BoneId.FOOT_L) -footLen * 0.45f else footLen * 0.45f)
    } else {
      b.startX + dir * footLen
    }
    canvas.drawLine(b.startX, b.startY, ex, b.startY + h * 0.006f, footP)
  }

  /**
   * Renders the primitive stick tribe character's rounded, fuller one-shoulder brown fur pelt tunic.
   * Shoulders are sized directly to match front-view `shoulderSpread` so arms always touch the body
   * cleanly with zero floating gap, and all contours + bottom hem use soft rounded curves.
   */
  private fun drawTribeFurPeltTunic(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    torso: BoneWorldTransform,
    style: CharacterRigStyle,
    h: Float,
    ts: Float,
    alphaInt: Int,
    skin: Int,
    furColor: Int,
    tuftColor: Int,
  ) {
    val len = hypot(torso.endX - torso.startX, torso.endY - torso.startY).coerceAtLeast(12f)
    val ang = atan2(torso.endY - torso.startY, torso.endX - torso.startX) * (180f / PI.toFloat())
    val isKid = style.bodyBuild == BodyBuild.KID
    // Match front-view shoulderSpread so stick arms physically connect inside the rounded shoulders
    val wf = style.widthFactor.coerceIn(0.55f, 1.75f)
    val frontChestHalf = (if (isKid) 0.114f else 0.130f) * h * ts.coerceAtLeast(0.75f)
    val topHalfW = if (rig.isFrontView) maxOf(frontChestHalf, (if (isKid) 0.106f else 0.124f) * h * wf) else h * (if (isKid) 0.098f else 0.114f) * ts
    val botHalfW = topHalfW * 1.24f
    val hemY = len * 0.44f

    canvas.save()
    canvas.translate(torso.startX, torso.startY)
    canvas.rotate(ang + 90f)
    if (rig.flipX) canvas.scale(-1f, 1f)

    // Upper bare cream rounded shoulder/chest curve behind the diagonal fur strap
    val bareShoulder = Path().apply {
      moveTo(-topHalfW * 0.88f, -len * 0.94f)
      quadTo(0f, -len * 1.04f, topHalfW * 0.88f, -len * 0.88f)
      cubicTo(topHalfW * 1.08f, -len * 0.72f, topHalfW * 1.06f, -len * 0.48f, topHalfW * 0.96f, -len * 0.34f)
      lineTo(-topHalfW * 0.38f, -len * 0.50f)
      close()
    }
    fillPaint.shader = null
    fillPaint.color = skin
    fillPaint.alpha = alphaInt
    canvas.drawPath(bareShoulder, fillPaint)
    canvas.drawPath(bareShoulder, outlinePaint)

    // Fuller, softly rounded brown fur pelt tunic with gentle scalloped wavy hem
    val pelt = Path().apply {
      moveTo(-topHalfW * 0.92f, -len * 0.88f)
      quadTo(-topHalfW * 0.68f, -len * 0.98f, -topHalfW * 0.42f, -len * 0.88f)
      // Smooth diagonal fur drape curving gently across chest toward bare opposite shoulder
      cubicTo(
        -topHalfW * 0.04f, -len * 0.68f,
        topHalfW * 0.42f, -len * 0.52f,
        topHalfW * 0.92f, -len * 0.44f,
      )
      // Softly rounded plump right side
      cubicTo(
        botHalfW * 0.98f, -len * 0.16f,
        botHalfW * 1.06f, len * 0.12f,
        botHalfW * 0.92f, hemY * 0.84f,
      )
      // Soft rounded scalloped wavy bottom hem (no harsh razor spikes!)
      quadTo(botHalfW * 0.72f, hemY * 1.14f, botHalfW * 0.48f, hemY * 0.88f)
      quadTo(botHalfW * 0.24f, hemY * 1.18f, 0f, hemY * 0.90f)
      quadTo(-botHalfW * 0.24f, hemY * 1.18f, -botHalfW * 0.48f, hemY * 0.88f)
      quadTo(-botHalfW * 0.74f, hemY * 1.12f, -botHalfW * 0.94f, hemY * 0.82f)
      // Softly rounded plump left side curving back up smoothly over the fur shoulder strap
      cubicTo(
        -botHalfW * 1.08f, len * 0.14f,
        -botHalfW * 1.04f, -len * 0.24f,
        -topHalfW * 1.02f, -len * 0.62f,
      )
      quadTo(-topHalfW * 1.02f, -len * 0.80f, -topHalfW * 0.92f, -len * 0.88f)
      close()
    }
    fillPaint.color = furColor
    fillPaint.alpha = alphaInt
    canvas.drawPath(pelt, fillPaint)
    canvas.drawPath(pelt, outlinePaint)

    // Soft deterministic curved fur-tuft strokes (zero Random -> zero export flicker)
    val tuftP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      this.style = Paint.Style.STROKE
      this.strokeCap = Paint.Cap.ROUND
      this.strokeJoin = Paint.Join.ROUND
      this.color = tuftColor
      this.strokeWidth = (outlinePaint.strokeWidth * 0.50f).coerceIn(1.2f, 2.8f)
    }
    val strokeSpecs = listOf(
      Triple(-0.62f, -0.56f, 0.08f),
      Triple(-0.36f, -0.40f, 0.10f),
      Triple(-0.14f, -0.24f, 0.10f),
      Triple(0.24f, -0.26f, 0.09f),
      Triple(0.56f, -0.16f, 0.10f),
      Triple(-0.68f, -0.04f, 0.10f),
      Triple(-0.32f, 0.04f, 0.09f),
      Triple(0.06f, 0.00f, 0.10f),
      Triple(0.46f, 0.08f, 0.10f),
      Triple(0.68f, 0.18f, 0.08f),
      Triple(-0.56f, 0.22f, 0.09f),
      Triple(-0.14f, 0.24f, 0.09f),
      Triple(0.26f, 0.26f, 0.09f),
    )
    strokeSpecs.forEachIndexed { idx, (fx, fy, fh) ->
      val px = botHalfW * fx
      val py = len * fy
      val dy = len * fh
      val dx = botHalfW * 0.05f * (if (idx % 2 == 0) 1f else -1f)
      canvas.drawLine(px, py, px + dx, py + dy, tuftP)
    }

    canvas.restore()
  }

  private fun drawIkHandlesOverlay(
    canvas: Canvas,
    rig: EvaluatedRigWorld,
    h: Float,
    selectedBone: BoneId?,
  ) {
    val radius = (h * 0.028f).coerceIn(7f, 16f)
    rig.bones.forEach { (id, bone) ->
      val isKeyEffector = id == BoneId.HAND_L || id == BoneId.HAND_R || id == BoneId.FOOT_L || id == BoneId.FOOT_R || id == BoneId.HEAD || id == BoneId.TORSO
      val isSelected = id == selectedBone
      handleOuterPaint.color = when {
        isSelected -> Color.parseColor("#FBBF24")
        isKeyEffector -> Color.parseColor("#22D3EE")
        else -> Color.argb(170, 167, 139, 250)
      }
      val r = if (isSelected) radius * 1.35f else if (isKeyEffector) radius else radius * 0.65f
      canvas.drawCircle(bone.endX, bone.endY, r, handleInnerPaint)
      canvas.drawCircle(bone.endX, bone.endY, r, handleOuterPaint)
    }
  }
}
