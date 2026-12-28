package com.example.studio.creator

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.studio.model.BoneId
import com.example.studio.model.SpriteSlot
import com.example.studio.rig.CustomSpriteSheetCache
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class CreatorBoneWorld(
  val startX: Float,
  val startY: Float,
  val endX: Float,
  val endY: Float,
  val angleDeg: Float,
  val baseLength: Float,
  val upward: Boolean,
)

data class CreatorSolvedRig(
  val bones: Map<CreatorBoneKey, CreatorBoneWorld>,
  val customBones: Map<String, CreatorBoneWorld>,
  val hipX: Float,
  val hipY: Float,
  val charHeightPx: Float,
  val animTimeMs: Long,
  val isBlinking: Boolean,
  val mouthOpenRatio: Float,
  val isSeated: Boolean,
) {
  fun standardBone(boneId: BoneId): CreatorBoneWorld? = bones[CreatorBoneKey.fromBoneId(boneId)]
}

data class CreatorPoseAngles(
  val hipOffsetX: Float = 0f,
  val hipOffsetY: Float = 0f,
  val torsoDeg: Float = 0f,
  val neckDeg: Float = 0f,
  val headDeg: Float = 0f,
  val uArmLDeg: Float = 14f,
  val lArmLDeg: Float = -6f,
  val handLDeg: Float = 0f,
  val uArmRDeg: Float = -14f,
  val lArmRDeg: Float = -8f,
  val handRDeg: Float = 0f,
  val uLegLDeg: Float = -3f,
  val lLegLDeg: Float = 2f,
  val footLDeg: Float = 0f,
  val uLegRDeg: Float = 4f,
  val lLegRDeg: Float = 2f,
  val footRDeg: Float = 0f,
  val isSeated: Boolean = false,
  val mouthOpenRatio: Float = 0f,
)

/**
 * Exact target-app bone lengths, locked-chain solver, endpoint-only editor math,
 * and pixel-accurate draw routine matching VectorCharacterRenderer.
 */
object CreatorRigMath {

  const val TORSO_LEN = 0.255f
  const val NECK_LEN = 0.038f
  const val HEAD_LEN = 0.245f
  const val UPPER_ARM_LEN = 0.132f
  const val LOWER_ARM_LEN = 0.122f
  const val HAND_LEN = 0.055f
  const val UPPER_LEG_LEN = 0.155f
  const val LOWER_LEG_LEN = 0.155f
  const val FOOT_LEN = 0.060f

  private const val CLAVICLE_LEN = 0.088f
  private const val HIP_CONN_LEN = 0.055f
  private const val MIN_SCALE = 0.35f
  private const val MAX_SCALE = 3.0f

  fun baseLengthFraction(key: CreatorBoneKey, category: CreatorCategory = CreatorCategory.HUMAN): Float = when (category) {
    CreatorCategory.ANIMAL -> when (key) {
      CreatorBoneKey.TORSO -> 0.21f
      CreatorBoneKey.NECK -> 0.055f
      CreatorBoneKey.HEAD -> 0.19f
      CreatorBoneKey.CLAVICLE_L, CreatorBoneKey.CLAVICLE_R -> 0.11f
      CreatorBoneKey.HIP_L, CreatorBoneKey.HIP_R -> 0.10f
      CreatorBoneKey.UPPER_ARM_L, CreatorBoneKey.UPPER_ARM_R -> 0.145f
      CreatorBoneKey.LOWER_ARM_L, CreatorBoneKey.LOWER_ARM_R -> 0.13f
      CreatorBoneKey.HAND_L, CreatorBoneKey.HAND_R -> 0.048f
      CreatorBoneKey.UPPER_LEG_L, CreatorBoneKey.UPPER_LEG_R -> 0.145f
      CreatorBoneKey.LOWER_LEG_L, CreatorBoneKey.LOWER_LEG_R -> 0.135f
      CreatorBoneKey.FOOT_L, CreatorBoneKey.FOOT_R -> 0.052f
    }
    CreatorCategory.BIRD -> when (key) {
      CreatorBoneKey.TORSO -> 0.18f
      CreatorBoneKey.NECK -> 0.065f
      CreatorBoneKey.HEAD -> 0.145f
      CreatorBoneKey.CLAVICLE_L, CreatorBoneKey.CLAVICLE_R -> 0.075f
      CreatorBoneKey.HIP_L, CreatorBoneKey.HIP_R -> 0.042f
      CreatorBoneKey.UPPER_ARM_L, CreatorBoneKey.UPPER_ARM_R -> 0.14f
      CreatorBoneKey.LOWER_ARM_L, CreatorBoneKey.LOWER_ARM_R -> 0.125f
      CreatorBoneKey.HAND_L, CreatorBoneKey.HAND_R -> 0.07f
      CreatorBoneKey.UPPER_LEG_L, CreatorBoneKey.UPPER_LEG_R -> 0.12f
      CreatorBoneKey.LOWER_LEG_L, CreatorBoneKey.LOWER_LEG_R -> 0.12f
      CreatorBoneKey.FOOT_L, CreatorBoneKey.FOOT_R -> 0.055f
    }
    else -> when (key) {
      CreatorBoneKey.TORSO -> TORSO_LEN
      CreatorBoneKey.NECK -> NECK_LEN
      CreatorBoneKey.HEAD -> HEAD_LEN
      CreatorBoneKey.CLAVICLE_L, CreatorBoneKey.CLAVICLE_R -> CLAVICLE_LEN
      CreatorBoneKey.HIP_L, CreatorBoneKey.HIP_R -> HIP_CONN_LEN
      CreatorBoneKey.UPPER_ARM_L, CreatorBoneKey.UPPER_ARM_R -> UPPER_ARM_LEN
      CreatorBoneKey.LOWER_ARM_L, CreatorBoneKey.LOWER_ARM_R -> LOWER_ARM_LEN
      CreatorBoneKey.HAND_L, CreatorBoneKey.HAND_R -> HAND_LEN
      CreatorBoneKey.UPPER_LEG_L, CreatorBoneKey.UPPER_LEG_R -> UPPER_LEG_LEN
      CreatorBoneKey.LOWER_LEG_L, CreatorBoneKey.LOWER_LEG_R -> LOWER_LEG_LEN
      CreatorBoneKey.FOOT_L, CreatorBoneKey.FOOT_R -> FOOT_LEN
    }
  }

  fun evaluatePose(preset: CreatorAnimPreset, timeMs: Long): CreatorPoseAngles {
    val t = timeMs / 1000f
    return when (preset) {
      CreatorAnimPreset.IDLE -> {
        val b = sin(t * 2.2f)
        CreatorPoseAngles(
          hipOffsetY = b * 0.004f,
          torsoDeg = b * 1.1f,
          headDeg = -b * 1.0f,
          uArmLDeg = 12f + b * 2f,
          lArmLDeg = -5f,
          uArmRDeg = -12f - b * 2f,
          lArmRDeg = -6f,
          uLegLDeg = -3f,
          lLegLDeg = 1f,
          uLegRDeg = 4f,
          lLegRDeg = 1f,
        )
      }
      CreatorAnimPreset.WALK -> {
        val s = sin(t * 5.2f)
        val c = cos(t * 5.2f)
        val bob = -kotlin.math.abs(s) * 0.016f
        CreatorPoseAngles(
          hipOffsetY = bob,
          torsoDeg = 3.5f + s * 2f,
          headDeg = -2.5f - s * 1.5f,
          uArmLDeg = -s * 24f + 6f,
          lArmLDeg = -18f + c * 8f,
          uArmRDeg = s * 24f - 6f,
          lArmRDeg = -18f - c * 8f,
          uLegLDeg = s * 26f,
          lLegLDeg = (c * 14f + 14f).coerceAtLeast(0f),
          footLDeg = -s * 8f,
          uLegRDeg = -s * 26f,
          lLegRDeg = (-c * 14f + 14f).coerceAtLeast(0f),
          footRDeg = s * 8f,
        )
      }
      CreatorAnimPreset.RUN -> {
        val s = sin(t * 9.5f)
        val c = cos(t * 9.5f)
        CreatorPoseAngles(
          hipOffsetY = -kotlin.math.abs(s) * 0.032f,
          torsoDeg = 12f + s * 3.5f,
          headDeg = -9f,
          uArmLDeg = -s * 48f,
          lArmLDeg = -68f,
          uArmRDeg = s * 48f,
          lArmRDeg = -68f,
          uLegLDeg = s * 44f,
          lLegLDeg = (c * 28f + 26f).coerceAtLeast(0f),
          uLegRDeg = -s * 44f,
          lLegRDeg = (-c * 28f + 26f).coerceAtLeast(0f),
        )
      }
      CreatorAnimPreset.SIT -> {
        val b = sin(t * 2.0f)
        CreatorPoseAngles(
          hipOffsetY = 0.14f + b * 0.003f,
          torsoDeg = 2f + b * 1f,
          headDeg = -1.5f,
          uArmLDeg = 18f,
          lArmLDeg = -58f,
          uArmRDeg = -18f,
          lArmRDeg = -58f,
          uLegLDeg = -76f,
          lLegLDeg = 76f,
          footLDeg = -10f,
          uLegRDeg = -72f,
          lLegRDeg = 74f,
          footRDeg = -10f,
          isSeated = true,
        )
      }
      CreatorAnimPreset.WAVE -> {
        val w = sin(t * 7.8f)
        val b = sin(t * 2.4f)
        CreatorPoseAngles(
          hipOffsetY = b * 0.004f,
          torsoDeg = -2f + b * 1f,
          headDeg = 3f,
          uArmLDeg = 12f,
          lArmLDeg = -6f,
          uArmRDeg = -132f + w * 14f,
          lArmRDeg = -42f + w * 26f,
          handRDeg = w * 18f,
          uLegLDeg = -3f,
          uLegRDeg = 4f,
        )
      }
      CreatorAnimPreset.TALK -> {
        val g = sin(t * 4.5f)
        val m = (sin(t * 14.0f) * 0.5f + 0.5f)
        CreatorPoseAngles(
          hipOffsetY = sin(t * 2.5f) * 0.003f,
          torsoDeg = g * 2f,
          headDeg = sin(t * 3.1f) * 4.5f,
          uArmLDeg = 14f + g * 8f,
          lArmLDeg = -26f - g * 12f,
          uArmRDeg = -22f - g * 16f,
          lArmRDeg = -44f + g * 18f,
          uLegLDeg = -3f,
          uLegRDeg = 4f,
          mouthOpenRatio = m,
        )
      }
      CreatorAnimPreset.DANCE -> {
        val s = sin(t * 6.8f)
        val c = cos(t * 6.8f)
        CreatorPoseAngles(
          hipOffsetX = s * 0.028f,
          hipOffsetY = -kotlin.math.abs(c) * 0.024f,
          torsoDeg = -s * 9f,
          headDeg = s * 11f,
          uArmLDeg = -72f + s * 36f,
          lArmLDeg = -48f - c * 28f,
          uArmRDeg = -72f - s * 36f,
          lArmRDeg = -48f + c * 28f,
          uLegLDeg = -10f + s * 16f,
          lLegLDeg = 12f,
          uLegRDeg = 10f - s * 16f,
          lLegRDeg = 12f,
        )
      }
    }
  }

  private fun stepUp(sx: Float, sy: Float, angleFromUpDeg: Float, length: Float): CreatorBoneWorld {
    val rad = angleFromUpDeg * (PI.toFloat() / 180f)
    val ex = sx + sin(rad) * length
    val ey = sy - cos(rad) * length
    return CreatorBoneWorld(sx, sy, ex, ey, angleFromUpDeg, length, upward = true)
  }

  private fun stepDown(sx: Float, sy: Float, angleFromDownDeg: Float, length: Float): CreatorBoneWorld {
    val rad = angleFromDownDeg * (PI.toFloat() / 180f)
    val ex = sx + sin(rad) * length
    val ey = sy + cos(rad) * length
    return CreatorBoneWorld(sx, sy, ex, ey, angleFromDownDeg, length, upward = false)
  }

  private fun stepRaw(sx: Float, sy: Float, angleDegFromRight: Float, length: Float, upward: Boolean): CreatorBoneWorld {
    val rad = angleDegFromRight * (PI.toFloat() / 180f)
    val ex = sx + cos(rad) * length
    val ey = sy + sin(rad) * length
    return CreatorBoneWorld(sx, sy, ex, ey, angleDegFromRight, length, upward = upward)
  }

  fun solveRig(
    draft: CreatorDraft,
    anchorX: Float,
    anchorY: Float,
    charHeightPx: Float,
    preset: CreatorAnimPreset = CreatorAnimPreset.IDLE,
    timeMs: Long = 0L,
  ): CreatorSolvedRig {
    val pose = evaluatePose(preset, timeMs)
    val h = charHeightPx.coerceAtLeast(80f)
    val cat = draft.category

    fun sc(k: CreatorBoneKey): Float = (draft.boneScales[k] ?: 1.0f).coerceIn(MIN_SCALE, MAX_SCALE)
    fun rt(k: CreatorBoneKey): Float = draft.boneRotations[k] ?: 0f
    fun len(k: CreatorBoneKey): Float = baseLengthFraction(k, cat) * h * sc(k)

    val hipBaseY = anchorY - (UPPER_LEG_LEN + LOWER_LEG_LEN + FOOT_LEN * 0.72f) * h
    val hipX = anchorX + pose.hipOffsetX * h
    val hipY = hipBaseY + pose.hipOffsetY * h

    val map = mutableMapOf<CreatorBoneKey, CreatorBoneWorld>()

    // Spine chain (upward)
    val torso = stepUp(hipX, hipY, pose.torsoDeg + rt(CreatorBoneKey.TORSO), len(CreatorBoneKey.TORSO))
    map[CreatorBoneKey.TORSO] = torso

    val neck = stepUp(torso.endX, torso.endY, torso.angleDeg + pose.neckDeg + rt(CreatorBoneKey.NECK), len(CreatorBoneKey.NECK))
    map[CreatorBoneKey.NECK] = neck

    val head = stepUp(neck.endX, neck.endY, neck.angleDeg + pose.headDeg + rt(CreatorBoneKey.HEAD), len(CreatorBoneKey.HEAD))
    map[CreatorBoneKey.HEAD] = head

    // Shoulder connector bones locked to torso end (CLAVICLE_L/R)
    // inheritParentRotation = false on upper arms so adjusting clavicles shifts limbs cleanly without spinning them
    val shAnchorY = torso.endY + 0.015f * h
    val clavL = stepRaw(torso.endX, shAnchorY, 174f + rt(CreatorBoneKey.CLAVICLE_L), len(CreatorBoneKey.CLAVICLE_L), upward = false)
    val clavR = stepRaw(torso.endX, shAnchorY, 6f + rt(CreatorBoneKey.CLAVICLE_R), len(CreatorBoneKey.CLAVICLE_R), upward = false)
    map[CreatorBoneKey.CLAVICLE_L] = clavL
    map[CreatorBoneKey.CLAVICLE_R] = clavR

    // Left arm chain (inheritParentRotation = false from clavicle)
    val uArmL = stepDown(clavL.endX, clavL.endY, pose.uArmLDeg + rt(CreatorBoneKey.UPPER_ARM_L), len(CreatorBoneKey.UPPER_ARM_L))
    val lArmL = stepDown(uArmL.endX, uArmL.endY, uArmL.angleDeg + pose.lArmLDeg + rt(CreatorBoneKey.LOWER_ARM_L), len(CreatorBoneKey.LOWER_ARM_L))
    val handL = stepDown(lArmL.endX, lArmL.endY, lArmL.angleDeg + pose.handLDeg + rt(CreatorBoneKey.HAND_L), len(CreatorBoneKey.HAND_L))
    map[CreatorBoneKey.UPPER_ARM_L] = uArmL
    map[CreatorBoneKey.LOWER_ARM_L] = lArmL
    map[CreatorBoneKey.HAND_L] = handL

    // Right arm chain (inheritParentRotation = false from clavicle)
    val uArmR = stepDown(clavR.endX, clavR.endY, pose.uArmRDeg + rt(CreatorBoneKey.UPPER_ARM_R), len(CreatorBoneKey.UPPER_ARM_R))
    val lArmR = stepDown(uArmR.endX, uArmR.endY, uArmR.angleDeg + pose.lArmRDeg + rt(CreatorBoneKey.LOWER_ARM_R), len(CreatorBoneKey.LOWER_ARM_R))
    val handR = stepDown(lArmR.endX, lArmR.endY, lArmR.angleDeg + pose.handRDeg + rt(CreatorBoneKey.HAND_R), len(CreatorBoneKey.HAND_R))
    map[CreatorBoneKey.UPPER_ARM_R] = uArmR
    map[CreatorBoneKey.LOWER_ARM_R] = lArmR
    map[CreatorBoneKey.HAND_R] = handR

    // Hip connector bones locked to hip (legs remain clearly separated at rest)
    val legStartY = hipY + 0.01f * h
    val hipL = stepRaw(hipX, legStartY, 180f + rt(CreatorBoneKey.HIP_L), len(CreatorBoneKey.HIP_L), upward = false)
    val hipR = stepRaw(hipX, legStartY, 0f + rt(CreatorBoneKey.HIP_R), len(CreatorBoneKey.HIP_R), upward = false)
    map[CreatorBoneKey.HIP_L] = hipL
    map[CreatorBoneKey.HIP_R] = hipR

    // Left leg chain (inheritParentRotation = false from hip connector)
    val uLegL = stepDown(hipL.endX, hipL.endY, pose.uLegLDeg + rt(CreatorBoneKey.UPPER_LEG_L), len(CreatorBoneKey.UPPER_LEG_L))
    val lLegL = stepDown(uLegL.endX, uLegL.endY, uLegL.angleDeg + pose.lLegLDeg + rt(CreatorBoneKey.LOWER_LEG_L), len(CreatorBoneKey.LOWER_LEG_L))
    val footL = stepDown(lLegL.endX, lLegL.endY, lLegL.angleDeg + pose.footLDeg + rt(CreatorBoneKey.FOOT_L) - 72f, len(CreatorBoneKey.FOOT_L))
    map[CreatorBoneKey.UPPER_LEG_L] = uLegL
    map[CreatorBoneKey.LOWER_LEG_L] = lLegL
    map[CreatorBoneKey.FOOT_L] = footL

    // Right leg chain (inheritParentRotation = false from hip connector)
    val uLegR = stepDown(hipR.endX, hipR.endY, pose.uLegRDeg + rt(CreatorBoneKey.UPPER_LEG_R), len(CreatorBoneKey.UPPER_LEG_R))
    val lLegR = stepDown(uLegR.endX, uLegR.endY, uLegR.angleDeg + pose.lLegRDeg + rt(CreatorBoneKey.LOWER_LEG_R), len(CreatorBoneKey.LOWER_LEG_R))
    val footR = stepDown(lLegR.endX, lLegR.endY, lLegR.angleDeg + pose.footRDeg + rt(CreatorBoneKey.FOOT_R) - 72f, len(CreatorBoneKey.FOOT_R))
    map[CreatorBoneKey.UPPER_LEG_R] = uLegR
    map[CreatorBoneKey.LOWER_LEG_R] = lLegR
    map[CreatorBoneKey.FOOT_R] = footR

    // Custom / Extra bones (supports chaining to standard BoneId OR another custom bone end, cycle-safe)
    val customSolved = mutableMapOf<String, CreatorBoneWorld>()
    val byId = draft.customBones.associateBy { it.id }
    val tSec = timeMs / 1000f

    fun resolveCustom(cb: CreatorCustomBone, visiting: MutableSet<String>): CreatorBoneWorld {
      customSolved[cb.id]?.let { return it }
      if (!visiting.add(cb.id)) {
        val fallback = map[CreatorBoneKey.TORSO]!!
        return stepDown(fallback.endX, fallback.endY, cb.angleDeg, cb.lengthNorm * h)
      }
      val parentWorld = if (!cb.parentCustomBoneId.isNullOrBlank()) {
        byId[cb.parentCustomBoneId]?.let { resolveCustom(it, visiting) }
          ?: map[CreatorBoneKey.fromBoneId(cb.parentBone)]
      } else {
        map[CreatorBoneKey.fromBoneId(cb.parentBone)]
      } ?: map[CreatorBoneKey.TORSO]!!

      val sx = (if (cb.attachToParentEnd) parentWorld.endX else parentWorld.startX) + cb.offsetXNorm * h * 0.45f
      val sy = (if (cb.attachToParentEnd) parentWorld.endY else parentWorld.startY) + cb.offsetYNorm * h * 0.45f
      val sway = if (cb.swayAmountDeg > 0.01f) sin(tSec * cb.swaySpeed * 3.0f) * cb.swayAmountDeg else 0f
      val world = stepDown(sx, sy, cb.angleDeg + sway, (cb.lengthNorm * h).coerceAtLeast(10f))
      visiting.remove(cb.id)
      customSolved[cb.id] = world
      return world
    }

    draft.customBones.forEach { cb -> resolveCustom(cb, mutableSetOf()) }

    val blinkCycle = (timeMs % 3600L)
    val isBlinking = blinkCycle in 3460L..3590L

    return CreatorSolvedRig(
      bones = map,
      customBones = customSolved,
      hipX = hipX,
      hipY = hipY,
      charHeightPx = h,
      animTimeMs = timeMs,
      isBlinking = isBlinking,
      mouthOpenRatio = pose.mouthOpenRatio,
      isSeated = pose.isSeated,
    )
  }

  /**
   * Endpoint-only bone editing: solves clamped boneScale (0.35..3.0) and rotationDeg around the
   * bone's LOCKED start point so child bones stay rigidly attached.
   */
  fun solveBoneFromEndpoint(
    draft: CreatorDraft,
    key: CreatorBoneKey,
    currentRig: CreatorSolvedRig,
    targetEndX: Float,
    targetEndY: Float,
  ): CreatorDraft {
    val bone = currentRig.bones[key] ?: return draft
    val dx = targetEndX - bone.startX
    val dy = targetEndY - bone.startY
    val newLenPx = hypot(dx, dy).coerceAtLeast(6f)
    val basePx = (baseLengthFraction(key, draft.category) * currentRig.charHeightPx).coerceAtLeast(8f)
    val nextScale = (newLenPx / basePx).coerceIn(MIN_SCALE, MAX_SCALE)

    val currentWorldDeg = when {
      key.isConnector() -> atan2(dy, dx) * (180f / PI.toFloat())
      bone.upward -> atan2(dx, -dy) * (180f / PI.toFloat())
      else -> atan2(dx, dy) * (180f / PI.toFloat())
    }
    val deltaFromCurrent = wrapCreatorDeg(currentWorldDeg - bone.angleDeg)
    val nextRot = wrapCreatorDeg((draft.boneRotations[key] ?: 0f) + deltaFromCurrent)
    return draft.withBoneScale(key, nextScale).withBoneRotation(key, nextRot)
  }

  /** Exact target-app baseSize multiplier by slot. */
  fun slotBaseSizeMultiplier(slot: SpriteSlot): Float = when (slot) {
    SpriteSlot.HEAD -> 1.18f
    SpriteSlot.HAIR -> 1.48f
    SpriteSlot.NECK -> 1.25f
    SpriteSlot.TORSO -> 1.24f
    SpriteSlot.EYES -> 0.62f
    SpriteSlot.MOUTH -> 0.44f
    SpriteSlot.FOOT_L, SpriteSlot.FOOT_R -> 1.38f
    SpriteSlot.HAND_L, SpriteSlot.HAND_R -> 1.25f
    else -> 1.16f
  }

  fun isUpwardSlot(slot: SpriteSlot): Boolean =
    slot == SpriteSlot.HEAD ||
      slot == SpriteSlot.HAIR ||
      slot == SpriteSlot.NECK ||
      slot == SpriteSlot.TORSO ||
      slot == SpriteSlot.EYES ||
      slot == SpriteSlot.MOUTH ||
      slot == SpriteSlot.JOINED_ARMS

  private fun boneScreenAngleDeg(bone: CreatorBoneWorld): Float =
    atan2(bone.endY - bone.startY, bone.endX - bone.startX) * (180f / PI.toFloat())

  fun drawRigAndParts(
    canvas: Canvas,
    draft: CreatorDraft,
    rig: CreatorSolvedRig,
    showPngs: Boolean,
    showSkeleton: Boolean,
    selection: CreatorSelection?,
  ) {
    // Soft ground shadow
    val shadowY = rig.hipY + (UPPER_LEG_LEN + LOWER_LEG_LEN + FOOT_LEN * 0.78f) * rig.charHeightPx
    val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(55, 15, 23, 42) }
    canvas.drawOval(
      RectF(rig.hipX - rig.charHeightPx * 0.22f, shadowY - rig.charHeightPx * 0.025f, rig.hipX + rig.charHeightPx * 0.22f, shadowY + rig.charHeightPx * 0.032f),
      shadowPaint,
    )

    // Back custom bones
    if (showPngs) {
      draft.customBones.filter { it.visible && it.layerOffset < 0 }.sortedBy { it.layerOffset }.forEach { cb ->
        rig.customBones[cb.id]?.let { bw -> drawCustomBonePng(canvas, cb, bw, rig.charHeightPx) }
      }
    }

    // Standard multi-part slots sorted strictly back-to-front by Z-index (-10..18) + user layerOffset
    val sortedSlots = draft.activeSlots()
      .sortedWith(compareBy({ creatorSlotZIndex(it) + draft.partFor(it).layerOffset }, { creatorSlotZIndex(it) }))

    for (slot in sortedSlots) {
      val part = draft.partFor(slot)
      if (!part.visible) continue
      if (slot == SpriteSlot.DHOTI_LEGS_SEATED && !rig.isSeated) continue
      if (slot == SpriteSlot.DHOTI_LEGS && rig.isSeated && draft.partFor(SpriteSlot.DHOTI_LEGS_SEATED).hasPng()) continue

      val isSelected = selection is CreatorSelection.Part && selection.slot == slot
      if (showPngs && part.hasPng()) {
        drawPartExact(canvas, part, rig, isSelected)
      } else if (part.useVectorFallback && isCoreFallbackSlot(slot)) {
        drawVectorFallback(canvas, slot, rig, draft.category, isSelected)
      }
    }

    // Front custom bones
    if (showPngs) {
      draft.customBones.filter { it.visible && it.layerOffset >= 0 }.sortedBy { it.layerOffset }.forEach { cb ->
        rig.customBones[cb.id]?.let { bw -> drawCustomBonePng(canvas, cb, bw, rig.charHeightPx) }
      }
    }

    // Skeleton overlay (matches screenshot: translucent cyan diamonds, dark joint dots, amber active bone)
    if (showSkeleton) {
      drawSkeletonOverlay(canvas, draft, rig, selection)
    }

    // Amber selection box around active custom bone if selected
    if (selection is CreatorSelection.CustomBone) {
      rig.customBones[selection.id]?.let { bw ->
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = 3f
          color = Color.rgb(245, 158, 11)
        }
        val pad = rig.charHeightPx * 0.045f
        val minX = minOf(bw.startX, bw.endX) - pad
        val maxX = maxOf(bw.startX, bw.endX) + pad
        val minY = minOf(bw.startY, bw.endY) - pad
        val maxY = maxOf(bw.startY, bw.endY) + pad
        canvas.drawRect(minX, minY, maxX, maxY, p)
      }
    }
  }

  private fun isCoreFallbackSlot(slot: SpriteSlot): Boolean = when (slot) {
    SpriteSlot.HEAD, SpriteSlot.TORSO, SpriteSlot.NECK,
    SpriteSlot.UPPER_ARM_L, SpriteSlot.LOWER_ARM_L, SpriteSlot.HAND_L,
    SpriteSlot.UPPER_ARM_R, SpriteSlot.LOWER_ARM_R, SpriteSlot.HAND_R,
    SpriteSlot.UPPER_LEG_L, SpriteSlot.LOWER_LEG_L, SpriteSlot.FOOT_L,
    SpriteSlot.UPPER_LEG_R, SpriteSlot.LOWER_LEG_R, SpriteSlot.FOOT_R -> true
    else -> false
  }

  private fun drawVectorFallback(
    canvas: Canvas,
    slot: SpriteSlot,
    rig: CreatorSolvedRig,
    category: CreatorCategory,
    isSelected: Boolean,
  ) {
    val boneId = slot.boneId ?: return
    val bone = rig.standardBone(boneId) ?: return
    val h = rig.charHeightPx
    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = when (category) {
        CreatorCategory.ANIMAL -> when (slot) {
          SpriteSlot.TORSO, SpriteSlot.HEAD -> Color.rgb(180, 120, 68)
          else -> Color.rgb(148, 96, 52)
        }
        CreatorCategory.BIRD -> when (slot) {
          SpriteSlot.TORSO, SpriteSlot.HEAD -> Color.rgb(20, 130, 165)
          else -> Color.rgb(14, 100, 128)
        }
        else -> when (slot) {
          SpriteSlot.HEAD, SpriteSlot.NECK, SpriteSlot.HAND_L, SpriteSlot.HAND_R -> Color.rgb(232, 184, 148)
          SpriteSlot.TORSO, SpriteSlot.UPPER_ARM_L, SpriteSlot.UPPER_ARM_R,
          SpriteSlot.LOWER_ARM_L, SpriteSlot.LOWER_ARM_R -> Color.rgb(224, 114, 108)
          SpriteSlot.FOOT_L, SpriteSlot.FOOT_R -> Color.rgb(92, 52, 42)
          else -> Color.rgb(168, 198, 212)
        }
      }
    }
    val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 2.2f
      color = if (isSelected) Color.rgb(245, 158, 11) else Color.argb(180, 30, 41, 59)
    }
    val len = hypot(bone.endX - bone.startX, bone.endY - bone.startY).coerceAtLeast(8f)
    val ang = boneScreenAngleDeg(bone)
    canvas.save()
    canvas.translate(bone.startX, bone.startY)
    canvas.rotate(ang)
    val halfW = when (slot) {
      SpriteSlot.HEAD -> len * 0.36f
      SpriteSlot.TORSO -> h * 0.085f
      SpriteSlot.NECK -> h * 0.025f
      SpriteSlot.HAND_L, SpriteSlot.HAND_R, SpriteSlot.FOOT_L, SpriteSlot.FOOT_R -> h * 0.026f
      else -> h * 0.032f
    }
    val rect = RectF(0f, -halfW, len, halfW)
    canvas.drawRoundRect(rect, halfW * 0.85f, halfW * 0.85f, fill)
    canvas.drawRoundRect(rect, halfW * 0.85f, halfW * 0.85f, stroke)
    canvas.restore()
  }

  private fun drawPartExact(
    canvas: Canvas,
    part: CreatorPartState,
    rig: CreatorSolvedRig,
    isSelected: Boolean,
  ) {
    val bmp: Bitmap = CustomSpriteSheetCache.loadPartBitmap(part.imagePath) ?: return
    val slot = part.slot
    val h = rig.charHeightPx
    val bmpAspect = (bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()).coerceIn(0.20f, 4.0f)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    val anchorX: Float
    val anchorY: Float
    val boneAngleScreenDeg: Float
    val drawH: Float
    val cy: Float

    when (slot) {
      SpriteSlot.DHOTI_LEGS, SpriteSlot.DHOTI_LEGS_SEATED -> {
        val ul = rig.standardBone(BoneId.UPPER_LEG_L) ?: return
        val ur = rig.standardBone(BoneId.UPPER_LEG_R) ?: return
        val ll = rig.standardBone(BoneId.LOWER_LEG_L) ?: ul
        val lr = rig.standardBone(BoneId.LOWER_LEG_R) ?: ur
        val avgThigh = (hypot(ul.endX - ul.startX, ul.endY - ul.startY) + hypot(ur.endX - ur.startX, ur.endY - ur.startY)) * 0.5f
        val avgShin = (hypot(ll.endX - ll.startX, ll.endY - ll.startY) + hypot(lr.endX - lr.startX, lr.endY - lr.startY)) * 0.5f
        val mult = if (slot == SpriteSlot.DHOTI_LEGS_SEATED) 0.78f else 1.18f
        drawH = (avgThigh + avgShin) * mult * part.scale.coerceIn(0.15f, 12.0f)
        anchorX = (ul.startX + ur.startX) * 0.5f
        anchorY = (ul.startY + ur.startY) * 0.5f
        boneAngleScreenDeg = 90f
        cy = 0f
      }
      SpriteSlot.FULL_ARM_L, SpriteSlot.FULL_ARM_R, SpriteSlot.FULL_LEG_L, SpriteSlot.FULL_LEG_R -> {
        val (id1, id2, id3) = when (slot) {
          SpriteSlot.FULL_ARM_L -> Triple(BoneId.UPPER_ARM_L, BoneId.LOWER_ARM_L, BoneId.HAND_L)
          SpriteSlot.FULL_ARM_R -> Triple(BoneId.UPPER_ARM_R, BoneId.LOWER_ARM_R, BoneId.HAND_R)
          SpriteSlot.FULL_LEG_L -> Triple(BoneId.UPPER_LEG_L, BoneId.LOWER_LEG_L, BoneId.FOOT_L)
          else -> Triple(BoneId.UPPER_LEG_R, BoneId.LOWER_LEG_R, BoneId.FOOT_R)
        }
        val b1 = rig.standardBone(id1) ?: return
        val b2 = rig.standardBone(id2) ?: b1
        val b3 = rig.standardBone(id3) ?: b2
        val l1 = hypot(b1.endX - b1.startX, b1.endY - b1.startY)
        val l2 = hypot(b2.endX - b2.startX, b2.endY - b2.startY)
        val l3 = hypot(b3.endX - b3.startX, b3.endY - b3.startY)
        drawH = (l1 + l2 + l3) * 1.12f * part.scale.coerceIn(0.15f, 12.0f)
        anchorX = b1.startX
        anchorY = b1.startY
        boneAngleScreenDeg = boneScreenAngleDeg(b1)
        cy = 0f
      }
      else -> {
        val boneId = slot.boneId ?: BoneId.HEAD
        val bone = rig.standardBone(boneId) ?: return
        val len = hypot(bone.endX - bone.startX, bone.endY - bone.startY).coerceAtLeast(8f)
        val baseSize = slotBaseSizeMultiplier(slot) * len
        drawH = baseSize * part.scale.coerceIn(0.15f, 12.0f)
        anchorX = bone.startX
        anchorY = bone.startY
        boneAngleScreenDeg = boneScreenAngleDeg(bone)
        cy = when (slot) {
          SpriteSlot.EYES -> -len * 0.56f
          SpriteSlot.MOUTH -> -len * 0.25f
          else -> 0f
        }
      }
    }

    val drawW = drawH * bmpAspect
    val shiftX = part.offsetXNorm * h * 0.45f
    val shiftY = part.offsetYNorm * h * 0.45f
    val upward = isUpwardSlot(slot)

    canvas.save()
    canvas.translate(anchorX, anchorY)
    canvas.rotate(if (upward) boneAngleScreenDeg + 90f else boneAngleScreenDeg - 90f)
    canvas.translate(shiftX, shiftY)
    canvas.rotate(part.rotationDeg)
    if (part.flipH) canvas.scale(-1f, 1f)

    val effH = when (slot) {
      SpriteSlot.EYES -> drawH * (if (rig.isBlinking) 0.14f else 1.0f)
      SpriteSlot.MOUTH -> drawH * (0.42f + rig.mouthOpenRatio * 0.85f)
      else -> drawH
    }
    val rect = RectF(
      -drawW * part.pivotX,
      cy - effH * part.pivotY,
      drawW * (1f - part.pivotX),
      cy + effH * (1f - part.pivotY),
    )
    canvas.drawBitmap(bmp, null, rect, paint)

    if (isSelected) {
      val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.6f
        color = Color.rgb(245, 158, 11)
      }
      canvas.drawRect(rect, boxPaint)
      // Pivot crosshair dot
      val pDot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.rgb(245, 158, 11)
      }
      canvas.drawCircle(0f, cy, 5.5f, pDot)
    }
    canvas.restore()
  }

  private fun drawCustomBonePng(
    canvas: Canvas,
    cb: CreatorCustomBone,
    bw: CreatorBoneWorld,
    charHeightPx: Float,
  ) {
    val bmp = CustomSpriteSheetCache.loadPartBitmap(cb.imagePath) ?: return
    val len = hypot(bw.endX - bw.startX, bw.endY - bw.startY).coerceAtLeast(8f)
    val aspect = (bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()).coerceIn(0.20f, 4.0f)
    val drawH = len * 1.15f * cb.scale.coerceIn(0.15f, 12.0f)
    val drawW = drawH * aspect
    canvas.save()
    canvas.translate(bw.startX, bw.startY)
    canvas.rotate(boneScreenAngleDeg(bw) - 90f)
    if (cb.flipH) canvas.scale(-1f, 1f)
    canvas.drawBitmap(
      bmp, null,
      RectF(-drawW * cb.pivotX, -drawH * cb.pivotY, drawW * (1f - cb.pivotX), drawH * (1f - cb.pivotY)),
      Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG),
    )
    canvas.restore()
  }

  private fun drawSkeletonOverlay(
    canvas: Canvas,
    draft: CreatorDraft,
    rig: CreatorSolvedRig,
    selection: CreatorSelection?,
  ) {
    val lineCyan = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 2.0f
      color = Color.argb(190, 56, 189, 248)
    }
    val fillCyan = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.argb(46, 56, 189, 248)
    }
    val lineAmber = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 3.0f
      color = Color.rgb(245, 158, 11)
    }
    val jointDot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.rgb(15, 23, 42)
    }
    val endHandle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.rgb(245, 158, 11)
    }

    fun drawDiamondBone(bw: CreatorBoneWorld, selected: Boolean) {
      val dx = bw.endX - bw.startX
      val dy = bw.endY - bw.startY
      val len = hypot(dx, dy).coerceAtLeast(4f)
      val nx = -dy / len
      val ny = dx / len
      val midW = (len * 0.14f).coerceIn(3.5f, 12f)
      val midX = bw.startX + dx * 0.25f
      val midY = bw.startY + dy * 0.25f
      val path = Path().apply {
        moveTo(bw.startX, bw.startY)
        lineTo(midX + nx * midW, midY + ny * midW)
        lineTo(bw.endX, bw.endY)
        lineTo(midX - nx * midW, midY - ny * midW)
        close()
      }
      canvas.drawPath(path, fillCyan)
      canvas.drawPath(path, if (selected) lineAmber else lineCyan)
      canvas.drawCircle(bw.startX, bw.startY, if (selected) 5.5f else 4f, jointDot)
      canvas.drawCircle(bw.endX, bw.endY, if (selected) 7f else 3.5f, if (selected) endHandle else jointDot)
    }

    rig.bones.forEach { (key, bw) ->
      val isSel = selection is CreatorSelection.Bone && selection.bone == key
      drawDiamondBone(bw, isSel)
    }
    draft.customBones.forEach { cb ->
      if (!cb.visible) return@forEach
      val bw = rig.customBones[cb.id] ?: return@forEach
      val isSel = selection is CreatorSelection.CustomBone && selection.id == cb.id
      drawDiamondBone(bw, isSel)
    }
  }

  /** Hit-tests bones/custom bones by endpoint or segment distance in world canvas coordinates. */
  fun hitTestBone(rig: CreatorSolvedRig, wx: Float, wy: Float, hitRadius: Float = 28f): CreatorSelection? {
    var bestSel: CreatorSelection? = null
    var bestDist = hitRadius
    rig.customBones.forEach { (id, bw) ->
      val dEnd = hypot(wx - bw.endX, wy - bw.endY)
      if (dEnd < bestDist) {
        bestDist = dEnd
        bestSel = CreatorSelection.CustomBone(id)
      }
    }
    rig.bones.forEach { (key, bw) ->
      val dEnd = hypot(wx - bw.endX, wy - bw.endY)
      if (dEnd < bestDist) {
        bestDist = dEnd
        bestSel = CreatorSelection.Bone(key)
      }
    }
    if (bestSel != null) return bestSel
    rig.bones.forEach { (key, bw) ->
      val dSeg = pointToSegmentDist(wx, wy, bw.startX, bw.startY, bw.endX, bw.endY)
      if (dSeg < hitRadius * 0.78f && dSeg < bestDist) {
        bestDist = dSeg
        bestSel = CreatorSelection.Bone(key)
      }
    }
    return bestSel
  }

  /** Hit-tests visible active part slots in front-to-back order. */
  fun hitTestPart(draft: CreatorDraft, rig: CreatorSolvedRig, wx: Float, wy: Float): SpriteSlot? {
    val active = draft.activeSlots()
      .filter { draft.partFor(it).visible }
      .sortedByDescending { creatorSlotZIndex(it) + draft.partFor(it).layerOffset }
    for (slot in active) {
      val bone = when (slot) {
        SpriteSlot.DHOTI_LEGS, SpriteSlot.DHOTI_LEGS_SEATED -> rig.standardBone(BoneId.UPPER_LEG_L)
        else -> rig.standardBone(slot.boneId ?: BoneId.HEAD)
      } ?: continue
      val d = pointToSegmentDist(wx, wy, bone.startX, bone.startY, bone.endX, bone.endY)
      val r = when (slot) {
        SpriteSlot.HEAD, SpriteSlot.HAIR -> rig.charHeightPx * 0.13f
        SpriteSlot.TORSO -> rig.charHeightPx * 0.11f
        else -> rig.charHeightPx * 0.065f
      }
      if (d <= r) return slot
    }
    return null
  }

  private fun pointToSegmentDist(px: Float, py: Float, x1: Float, y1: Float, x2: Float, y2: Float): Float {
    val dx = x2 - x1
    val dy = y2 - y1
    val lenSq = dx * dx + dy * dy
    if (lenSq < 1e-4f) return hypot(px - x1, py - y1)
    val t = (((px - x1) * dx + (py - y1) * dy) / lenSq).coerceIn(0f, 1f)
    return hypot(px - (x1 + t * dx), py - (y1 + t * dy))
  }
}
