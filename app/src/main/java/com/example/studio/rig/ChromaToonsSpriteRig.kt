package com.example.studio.rig

import com.example.studio.model.AttachBone
import com.example.studio.model.BodyBuild
import com.example.studio.model.BoneId
import com.example.studio.model.CharacterAction
import com.example.studio.model.CreatureSpecies
import com.example.studio.model.FacialExpression
import com.example.studio.model.LowerBodyAction
import com.example.studio.model.MouthShape
import com.example.studio.model.RigBodyForm
import com.example.studio.model.UpperBodyAction
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class SkeletonPose(
  val hipOffsetX: Float = 0f,
  val hipOffsetY: Float = 0f,
  val torsoAngleDeg: Float = 0f,
  val neckAngleDeg: Float = 0f,
  val headAngleDeg: Float = 0f,
  val upperArmLDeg: Float = 10f,
  val lowerArmLDeg: Float = 8f,
  val handLDeg: Float = 0f,
  val upperArmRDeg: Float = -10f,
  val lowerArmRDeg: Float = -8f,
  val handRDeg: Float = 0f,
  val upperLegLDeg: Float = 1.5f,
  val lowerLegLDeg: Float = 0f,
  val footLDeg: Float = 0f,
  val upperLegRDeg: Float = -1.5f,
  val lowerLegRDeg: Float = 0f,
  val footRDeg: Float = 0f,
) {
  fun angleFor(bone: BoneId): Float = when (bone) {
    BoneId.TORSO -> torsoAngleDeg
    BoneId.NECK -> neckAngleDeg
    BoneId.HEAD -> headAngleDeg
    BoneId.UPPER_ARM_L -> upperArmLDeg
    BoneId.LOWER_ARM_L -> lowerArmLDeg
    BoneId.HAND_L -> handLDeg
    BoneId.UPPER_ARM_R -> upperArmRDeg
    BoneId.LOWER_ARM_R -> lowerArmRDeg
    BoneId.HAND_R -> handRDeg
    BoneId.UPPER_LEG_L -> upperLegLDeg
    BoneId.LOWER_LEG_L -> lowerLegLDeg
    BoneId.FOOT_L -> footLDeg
    BoneId.UPPER_LEG_R -> upperLegRDeg
    BoneId.LOWER_LEG_R -> lowerLegRDeg
    BoneId.FOOT_R -> footRDeg
  }

  fun withAngle(bone: BoneId, deg: Float): SkeletonPose = when (bone) {
    BoneId.TORSO -> copy(torsoAngleDeg = deg)
    BoneId.NECK -> copy(neckAngleDeg = deg)
    BoneId.HEAD -> copy(headAngleDeg = deg)
    BoneId.UPPER_ARM_L -> copy(upperArmLDeg = deg)
    BoneId.LOWER_ARM_L -> copy(lowerArmLDeg = deg)
    BoneId.HAND_L -> copy(handLDeg = deg)
    BoneId.UPPER_ARM_R -> copy(upperArmRDeg = deg)
    BoneId.LOWER_ARM_R -> copy(lowerArmRDeg = deg)
    BoneId.HAND_R -> copy(handRDeg = deg)
    BoneId.UPPER_LEG_L -> copy(upperLegLDeg = deg)
    BoneId.LOWER_LEG_L -> copy(lowerLegLDeg = deg)
    BoneId.FOOT_L -> copy(footLDeg = deg)
    BoneId.UPPER_LEG_R -> copy(upperLegRDeg = deg)
    BoneId.LOWER_LEG_R -> copy(lowerLegRDeg = deg)
    BoneId.FOOT_R -> copy(footRDeg = deg)
  }

  fun withOverrides(overrides: Map<BoneId, Float>, hipX: Float, hipY: Float): SkeletonPose {
    var pose = copy(hipOffsetX = hipOffsetX + hipX, hipOffsetY = hipOffsetY + hipY)
    overrides.forEach { (bone, deg) ->
      pose = pose.withAngle(bone, deg)
    }
    return pose
  }
}

data class BoneWorldTransform(
  val startX: Float,
  val startY: Float,
  val endX: Float,
  val endY: Float,
  val worldAngleDeg: Float,
)

data class EvaluatedRigWorld(
  val bones: Map<BoneId, BoneWorldTransform>,
  val expression: FacialExpression,
  val mouthShape: MouthShape,
  val isBlinking: Boolean,
  val flipX: Boolean,
  val flipY: Boolean,
  val squashY: Float = 1f,
  val secondaryPhaseRad: Float = 0f,
  val isFrontView: Boolean = false,
  val isSeatedPalthi: Boolean = false,
) {
  fun attachAnchor(attachBone: AttachBone): BoneWorldTransform? = when (attachBone) {
    AttachBone.HAND_L -> bones[BoneId.HAND_L]
    AttachBone.HAND_R -> bones[BoneId.HAND_R]
    AttachBone.HEAD -> bones[BoneId.HEAD]
    AttachBone.TORSO -> bones[BoneId.TORSO]
    else -> bones[BoneId.TORSO]
  }
}

object ChromaToonsRigEngine {

  private const val TORSO_LEN = 0.270f
  private const val NECK_LEN = 0.056f
  private const val HEAD_LEN = 0.205f
  private const val UPPER_ARM_LEN = 0.132f
  private const val LOWER_ARM_LEN = 0.122f
  private const val HAND_LEN = 0.055f
  private const val UPPER_LEG_LEN = 0.155f
  private const val LOWER_LEG_LEN = 0.155f
  private const val FOOT_LEN = 0.060f

  val UPPER_BODY_BONES = setOf(
    BoneId.UPPER_ARM_L, BoneId.LOWER_ARM_L, BoneId.HAND_L,
    BoneId.UPPER_ARM_R, BoneId.LOWER_ARM_R, BoneId.HAND_R,
  )

  val LOWER_BODY_BONES = setOf(
    BoneId.UPPER_LEG_L, BoneId.LOWER_LEG_L, BoneId.FOOT_L,
    BoneId.UPPER_LEG_R, BoneId.LOWER_LEG_R, BoneId.FOOT_R,
  )

  fun bonesForDraggedBone(draggedBone: BoneId): Set<BoneId> = when (draggedBone) {
    BoneId.HAND_R, BoneId.LOWER_ARM_R, BoneId.UPPER_ARM_R ->
      setOf(BoneId.UPPER_ARM_R, BoneId.LOWER_ARM_R, BoneId.HAND_R)
    BoneId.HAND_L, BoneId.LOWER_ARM_L, BoneId.UPPER_ARM_L ->
      setOf(BoneId.UPPER_ARM_L, BoneId.LOWER_ARM_L, BoneId.HAND_L)
    BoneId.FOOT_R, BoneId.LOWER_LEG_R, BoneId.UPPER_LEG_R ->
      setOf(BoneId.UPPER_LEG_R, BoneId.LOWER_LEG_R, BoneId.FOOT_R)
    BoneId.FOOT_L, BoneId.LOWER_LEG_L, BoneId.UPPER_LEG_L ->
      setOf(BoneId.UPPER_LEG_L, BoneId.LOWER_LEG_L, BoneId.FOOT_L)
    BoneId.HEAD, BoneId.NECK -> setOf(BoneId.HEAD, BoneId.NECK)
    BoneId.TORSO -> setOf(BoneId.TORSO)
  }

  fun lerpPose(a: SkeletonPose, b: SkeletonPose, t: Float): SkeletonPose {
    val k = t.coerceIn(0f, 1f)
    fun l(v1: Float, v2: Float) = v1 + (v2 - v1) * k
    return SkeletonPose(
      hipOffsetX = l(a.hipOffsetX, b.hipOffsetX),
      hipOffsetY = l(a.hipOffsetY, b.hipOffsetY),
      torsoAngleDeg = l(a.torsoAngleDeg, b.torsoAngleDeg),
      neckAngleDeg = l(a.neckAngleDeg, b.neckAngleDeg),
      headAngleDeg = l(a.headAngleDeg, b.headAngleDeg),
      upperArmLDeg = l(a.upperArmLDeg, b.upperArmLDeg),
      lowerArmLDeg = l(a.lowerArmLDeg, b.lowerArmLDeg),
      handLDeg = l(a.handLDeg, b.handLDeg),
      upperArmRDeg = l(a.upperArmRDeg, b.upperArmRDeg),
      lowerArmRDeg = l(a.lowerArmRDeg, b.lowerArmRDeg),
      handRDeg = l(a.handRDeg, b.handRDeg),
      upperLegLDeg = l(a.upperLegLDeg, b.upperLegLDeg),
      lowerLegLDeg = l(a.lowerLegLDeg, b.lowerLegLDeg),
      footLDeg = l(a.footLDeg, b.footLDeg),
      upperLegRDeg = l(a.upperLegRDeg, b.upperLegRDeg),
      lowerLegRDeg = l(a.lowerLegRDeg, b.lowerLegRDeg),
      footRDeg = l(a.footRDeg, b.footRDeg),
    )
  }

  private fun phaseValues(cycleMs: Long, isLooping: Boolean, elapsedMs: Long): Triple<Float, Float, Float> {
    val cycle = cycleMs.coerceAtLeast(200L).toFloat()
    val rawPhase = if (isLooping) {
      ((elapsedMs.coerceAtLeast(0L) % cycleMs).toFloat() / cycle)
    } else {
      (elapsedMs.coerceAtLeast(0L).toFloat() / cycle).coerceIn(0f, 1f)
    }
    val rad = rawPhase * (2f * PI.toFloat())
    return Triple(rawPhase, sin(rad), cos(rad))
  }

  /**
   * Full-body action presets (used as default base or when Upper/Lower are INHERIT_FULL).
   */
  fun evaluateProceduralPose(
    action: CharacterAction,
    elapsedInActionMs: Long,
    speakingEnergy: Float = 0f,
    isFrontView: Boolean = false,
  ): SkeletonPose {
    val (rawPhase, s, c) = phaseValues(action.cycleMs, action.isLooping, elapsedInActionMs)
    val absS = kotlin.math.abs(s)

    var base = if (isFrontView) {
      when (action) {
        CharacterAction.IDLE -> SkeletonPose(
          hipOffsetY = 0f, torsoAngleDeg = 0f, headAngleDeg = 0f,
          upperArmLDeg = -11f, lowerArmLDeg = -2f,
          upperArmRDeg = 11f, lowerArmRDeg = 2f,
          upperLegLDeg = -2.5f, lowerLegLDeg = 0f, upperLegRDeg = 2.5f, lowerLegRDeg = 0f,
        )
        CharacterAction.WALK -> SkeletonPose(
          hipOffsetY = -absS * 0.025f, torsoAngleDeg = s * 2.5f, headAngleDeg = -s * 1.5f,
          upperArmLDeg = -14f + s * 7f, lowerArmLDeg = -8f - absS * 6f,
          upperArmRDeg = 14f - s * 7f, lowerArmRDeg = 8f + absS * 6f,
          upperLegLDeg = -3.5f - 10f * s, lowerLegLDeg = (-10f * (-c).coerceAtLeast(0f)), footLDeg = 4f * c,
          upperLegRDeg = 3.5f + 10f * s, lowerLegRDeg = (10f * c.coerceAtLeast(0f)), footRDeg = -4f * c,
        )
        CharacterAction.RUN -> SkeletonPose(
          hipOffsetY = -absS * 0.048f, torsoAngleDeg = s * 3.5f, headAngleDeg = -s * 2f,
          upperArmLDeg = -28f + s * 16f, lowerArmLDeg = -56f,
          upperArmRDeg = 28f - s * 16f, lowerArmRDeg = 56f,
          upperLegLDeg = -6f - 16f * s, lowerLegLDeg = (-14f * (-c).coerceAtLeast(0f)), footLDeg = 6f,
          upperLegRDeg = 6f + 16f * s, lowerLegRDeg = (14f * c.coerceAtLeast(0f)), footRDeg = 6f,
        )
        CharacterAction.SIT -> SkeletonPose(
          hipOffsetY = 0.14f + s * 0.005f, torsoAngleDeg = s * 1.2f, headAngleDeg = 2f,
          upperArmLDeg = -18f, lowerArmLDeg = 26f + s * 4f,
          upperArmRDeg = 18f, lowerArmRDeg = -26f - s * 4f,
          upperLegLDeg = -22f, lowerLegLDeg = 16f, footLDeg = -4f,
          upperLegRDeg = 22f, lowerLegRDeg = -16f, footRDeg = 4f,
        )
        CharacterAction.JUMP -> {
          val arc = sin(rawPhase * PI.toFloat())
          SkeletonPose(
            hipOffsetY = -arc * 0.24f + (1f - arc) * 0.04f, torsoAngleDeg = 0f, headAngleDeg = -6f * arc,
            upperArmLDeg = -138f * arc - 10f, lowerArmLDeg = -18f * arc - 2f,
            upperArmRDeg = 138f * arc + 10f, lowerArmRDeg = 18f * arc + 2f,
            upperLegLDeg = -14f * arc - 3f, lowerLegLDeg = 8f * arc,
            upperLegRDeg = 14f * arc + 3f, lowerLegRDeg = -8f * arc,
          )
        }
        CharacterAction.FALL_DOWN -> {
          val ease = 1f - (1f - rawPhase) * (1f - rawPhase)
          SkeletonPose(
            hipOffsetX = -0.06f * ease, hipOffsetY = 0.28f * ease, torsoAngleDeg = -82f * ease,
            neckAngleDeg = -8f * ease, headAngleDeg = 14f * ease,
            upperArmLDeg = -68f * ease, lowerArmLDeg = -24f * ease,
            upperArmRDeg = 68f * ease, lowerArmRDeg = 24f * ease,
            upperLegLDeg = -18f * ease, lowerLegLDeg = 12f * ease,
            upperLegRDeg = 18f * ease, lowerLegRDeg = -12f * ease,
          )
        }
        CharacterAction.PUNCH -> {
          val strike = sin(rawPhase * PI.toFloat())
          SkeletonPose(
            torsoAngleDeg = 8f * strike, headAngleDeg = -4f * strike,
            upperArmLDeg = -24f, lowerArmLDeg = 76f,
            upperArmRDeg = 104f * strike + 12f, lowerArmRDeg = 14f * (1f - strike),
            upperLegLDeg = -10f * strike - 3f, lowerLegLDeg = 4f * strike,
            upperLegRDeg = 10f * strike + 3f, lowerLegRDeg = -4f * strike,
          )
        }
        CharacterAction.KICK -> {
          val strike = sin(rawPhase * PI.toFloat())
          SkeletonPose(
            hipOffsetY = -0.02f * strike, torsoAngleDeg = -10f * strike, headAngleDeg = 8f * strike,
            upperArmLDeg = -46f * strike - 8f, lowerArmLDeg = -32f * strike,
            upperArmRDeg = 46f * strike + 8f, lowerArmRDeg = 32f * strike,
            upperLegLDeg = -4f, lowerLegLDeg = 0f,
            upperLegRDeg = 68f * strike + 6f, lowerLegRDeg = -8f * (1f - strike), footRDeg = 16f * strike,
          )
        }
        CharacterAction.DANCE -> SkeletonPose(
          hipOffsetX = s * 0.03f, hipOffsetY = -absS * 0.045f,
          torsoAngleDeg = s * 8f, headAngleDeg = -c * 8f,
          upperArmLDeg = -96f - s * 32f, lowerArmLDeg = -48f - c * 22f,
          upperArmRDeg = 96f + s * 32f, lowerArmRDeg = 48f + c * 22f,
          upperLegLDeg = -12f - 10f * s, lowerLegLDeg = 6f * absS,
          upperLegRDeg = 12f + 10f * s, lowerLegRDeg = -6f * absS,
        )
        CharacterAction.WAVE -> SkeletonPose(
          hipOffsetY = s * 0.006f, torsoAngleDeg = -2f + s * 1.5f, headAngleDeg = 5f * s,
          upperArmLDeg = -8f, lowerArmLDeg = -4f,
          upperArmRDeg = 136f + s * 14f, lowerArmRDeg = 26f + c * 26f, handRDeg = s * 22f,
          upperLegLDeg = -3f, upperLegRDeg = 3f,
        )
        CharacterAction.POINT -> SkeletonPose(
          torsoAngleDeg = 4f, headAngleDeg = -3f,
          upperArmLDeg = -8f, lowerArmLDeg = -4f,
          upperArmRDeg = 88f + s * 4f, lowerArmRDeg = 6f, handRDeg = -6f,
          upperLegLDeg = -4f, upperLegRDeg = 4f,
        )
        CharacterAction.LAUGH -> SkeletonPose(
          hipOffsetY = -absS * 0.028f, torsoAngleDeg = s * 4f, headAngleDeg = -10f + c * 7f,
          upperArmLDeg = -32f - s * 10f, lowerArmLDeg = -72f - c * 14f,
          upperArmRDeg = 32f + s * 10f, lowerArmRDeg = 72f + c * 14f,
          upperLegLDeg = -4f, lowerLegLDeg = 0f, upperLegRDeg = 4f, lowerLegRDeg = 0f,
        )
        CharacterAction.CRY -> SkeletonPose(
          hipOffsetY = 0.02f + absS * 0.015f, torsoAngleDeg = s * 3f, headAngleDeg = 14f + c * 5f,
          upperArmLDeg = -58f, lowerArmLDeg = 104f + s * 6f,
          upperArmRDeg = 58f, lowerArmRDeg = -104f - s * 6f,
          upperLegLDeg = -3f, lowerLegLDeg = 0f, upperLegRDeg = 3f, lowerLegRDeg = 0f,
        )
        CharacterAction.ANGRY_SHOUT -> SkeletonPose(
          hipOffsetY = -absS * 0.018f, torsoAngleDeg = s * 4f, headAngleDeg = -6f + c * 5f,
          upperArmLDeg = -46f - s * 14f, lowerArmLDeg = 78f,
          upperArmRDeg = 46f + s * 14f, lowerArmRDeg = -78f,
          upperLegLDeg = -8f, lowerLegLDeg = 0f, upperLegRDeg = 8f, lowerLegRDeg = 0f,
        )
        CharacterAction.THINKING -> SkeletonPose(
          torsoAngleDeg = -3f, headAngleDeg = 10f + s * 3f,
          upperArmLDeg = -10f, lowerArmLDeg = -6f,
          upperArmRDeg = 48f, lowerArmRDeg = -124f + s * 4f, handRDeg = -14f,
          upperLegLDeg = -3f, upperLegRDeg = 3f,
        )
        CharacterAction.SCARED -> SkeletonPose(
          hipOffsetX = s * 0.012f, hipOffsetY = 0.03f + absS * 0.012f,
          torsoAngleDeg = s * 3f, headAngleDeg = 6f - s * 4f,
          upperArmLDeg = -74f - s * 10f, lowerArmLDeg = 88f,
          upperArmRDeg = 74f + s * 10f, lowerArmRDeg = -88f,
          upperLegLDeg = -8f, lowerLegLDeg = 6f, upperLegRDeg = 8f, lowerLegRDeg = -6f,
        )
        CharacterAction.DRIVING_PUSHING -> SkeletonPose(
          hipOffsetY = s * 0.012f, torsoAngleDeg = 4f, headAngleDeg = -4f,
          upperArmLDeg = -54f - s * 5f, lowerArmLDeg = 62f,
          upperArmRDeg = 54f + s * 5f, lowerArmRDeg = -62f,
          upperLegLDeg = -6f + 8f * s, lowerLegLDeg = 0f,
          upperLegRDeg = 6f - 8f * s, lowerLegRDeg = 0f,
        )
        CharacterAction.TALKING -> SkeletonPose(
          hipOffsetY = s * 0.004f, torsoAngleDeg = s * 1.2f, headAngleDeg = c * 3.0f,
          upperArmLDeg = -22f - s * 7f, lowerArmLDeg = -44f - c * 8f,
          upperArmRDeg = 22f + s * 7f, lowerArmRDeg = 44f + c * 8f,
          upperLegLDeg = -3f, upperLegRDeg = 3f,
        )
        CharacterAction.SHOCKED -> SkeletonPose(
          hipOffsetY = -0.025f - absS * 0.015f, torsoAngleDeg = s * 2f, headAngleDeg = -6f - c * 3f,
          upperArmLDeg = -92f - s * 8f, lowerArmLDeg = -64f, handLDeg = -16f,
          upperArmRDeg = 92f + s * 8f, lowerArmRDeg = 64f, handRDeg = 16f,
          upperLegLDeg = -8f, lowerLegLDeg = 6f, upperLegRDeg = 8f, lowerLegRDeg = -6f,
        )
        CharacterAction.LIE_DOWN -> SkeletonPose(
          hipOffsetX = -0.10f, hipOffsetY = 0.26f + s * 0.005f, torsoAngleDeg = -84f + s * 1.5f,
          neckAngleDeg = -6f, headAngleDeg = 14f + c * 2f,
          upperArmLDeg = -24f, lowerArmLDeg = -28f, handLDeg = -6f,
          upperArmRDeg = 24f, lowerArmRDeg = 28f, handRDeg = 6f,
          upperLegLDeg = -6f, lowerLegLDeg = 0f, upperLegRDeg = 6f, lowerLegRDeg = 0f,
        )
      }
    } else {
      when (action) {
        CharacterAction.IDLE -> SkeletonPose(
          hipOffsetY = 0f, torsoAngleDeg = 0f, headAngleDeg = 0f,
          upperArmLDeg = 18f, lowerArmLDeg = 10f,
          upperArmRDeg = 10f, lowerArmRDeg = 8f,
          upperLegLDeg = 1.5f, lowerLegLDeg = 0f, upperLegRDeg = -1.5f, lowerLegRDeg = 0f,
        )
        CharacterAction.WALK -> SkeletonPose(
          hipOffsetY = -absS * 0.025f, torsoAngleDeg = 6f + c * 3f, headAngleDeg = -4f - c * 2f,
          upperArmLDeg = -26f * s + 14f, lowerArmLDeg = 22f + 12f * (-s).coerceAtLeast(0f),
          upperArmRDeg = 32f * s + 5f, lowerArmRDeg = 22f + 12f * s.coerceAtLeast(0f),
          upperLegLDeg = 34f * s, lowerLegLDeg = (-28f * c).coerceAtMost(0f) - 8f, footLDeg = 8f * c,
          upperLegRDeg = -34f * s, lowerLegRDeg = (28f * c).coerceAtMost(0f) - 8f, footRDeg = -8f * c,
        )
        CharacterAction.RUN -> SkeletonPose(
          hipOffsetY = -absS * 0.048f, torsoAngleDeg = 18f + s * 4f, headAngleDeg = -12f,
          upperArmLDeg = -58f * s + 12f, lowerArmLDeg = 68f + 15f * s,
          upperArmRDeg = 58f * s + 12f, lowerArmRDeg = 68f - 15f * s,
          upperLegLDeg = 54f * s + 8f, lowerLegLDeg = (-56f * c).coerceAtMost(-10f), footLDeg = 14f,
          upperLegRDeg = -54f * s + 8f, lowerLegRDeg = (56f * c).coerceAtMost(-10f), footRDeg = 14f,
        )
        CharacterAction.SIT -> SkeletonPose(
          hipOffsetY = 0.14f + s * 0.005f, torsoAngleDeg = -5f + s * 1.5f, headAngleDeg = 3f,
          upperArmLDeg = 28f, lowerArmLDeg = 42f + s * 4f,
          upperArmRDeg = 22f, lowerArmRDeg = 46f - s * 4f,
          upperLegLDeg = 82f, lowerLegLDeg = -84f, footLDeg = 8f,
          upperLegRDeg = 76f, lowerLegRDeg = -80f, footRDeg = 8f,
        )
        CharacterAction.JUMP -> {
          val arc = sin(rawPhase * PI.toFloat())
          SkeletonPose(
            hipOffsetY = -arc * 0.24f + (1f - arc) * 0.04f, torsoAngleDeg = -8f * arc, headAngleDeg = -10f * arc,
            upperArmLDeg = 135f * arc + 20f, lowerArmLDeg = 25f * arc,
            upperArmRDeg = 125f * arc - 20f, lowerArmRDeg = 25f * arc,
            upperLegLDeg = 36f * arc, lowerLegLDeg = -65f * arc,
            upperLegRDeg = 22f * arc, lowerLegRDeg = -52f * arc,
          )
        }
        CharacterAction.FALL_DOWN -> {
          val ease = 1f - (1f - rawPhase) * (1f - rawPhase)
          SkeletonPose(
            hipOffsetX = -0.10f * ease, hipOffsetY = 0.28f * ease, torsoAngleDeg = -86f * ease,
            neckAngleDeg = -10f * ease, headAngleDeg = 18f * ease,
            upperArmLDeg = -45f * ease, lowerArmLDeg = 35f * ease,
            upperArmRDeg = 65f * ease, lowerArmRDeg = 45f * ease,
            upperLegLDeg = 20f * ease, lowerLegLDeg = -28f * ease,
            upperLegRDeg = -14f * ease, lowerLegRDeg = -18f * ease,
          )
        }
        CharacterAction.PUNCH -> {
          val strike = sin(rawPhase * PI.toFloat())
          SkeletonPose(
            torsoAngleDeg = 16f * strike, headAngleDeg = -8f * strike,
            upperArmLDeg = -24f, lowerArmLDeg = 75f,
            upperArmRDeg = 92f * strike - 10f, lowerArmRDeg = 12f * (1f - strike),
            upperLegLDeg = 24f * strike, lowerLegLDeg = -18f * strike,
            upperLegRDeg = -26f * strike, lowerLegRDeg = -12f * strike,
          )
        }
        CharacterAction.KICK -> {
          val strike = sin(rawPhase * PI.toFloat())
          SkeletonPose(
            hipOffsetY = -0.02f * strike, torsoAngleDeg = -18f * strike, headAngleDeg = 12f * strike,
            upperArmLDeg = -42f * strike, lowerArmLDeg = 48f * strike,
            upperArmRDeg = 38f * strike, lowerArmRDeg = 52f * strike,
            upperLegLDeg = -12f, lowerLegLDeg = -6f,
            upperLegRDeg = 98f * strike, lowerLegRDeg = -12f * (1f - strike), footRDeg = 22f * strike,
          )
        }
        CharacterAction.DANCE -> SkeletonPose(
          hipOffsetX = s * 0.03f, hipOffsetY = -absS * 0.045f,
          torsoAngleDeg = s * 11f, headAngleDeg = -c * 10f,
          upperArmLDeg = 95f + s * 35f, lowerArmLDeg = 45f + c * 25f,
          upperArmRDeg = -85f + s * 35f, lowerArmRDeg = 45f - c * 25f,
          upperLegLDeg = 18f * s + 8f, lowerLegLDeg = -22f * absS,
          upperLegRDeg = -18f * s - 8f, lowerLegRDeg = -22f * absS,
        )
        CharacterAction.WAVE -> SkeletonPose(
          hipOffsetY = s * 0.006f, torsoAngleDeg = -3f + s * 2f, headAngleDeg = 6f * s,
          upperArmLDeg = 18f, lowerArmLDeg = 15f,
          upperArmRDeg = 132f + s * 14f, lowerArmRDeg = 32f + c * 28f, handRDeg = s * 22f,
          upperLegLDeg = 6f, upperLegRDeg = -6f,
        )
        CharacterAction.POINT -> SkeletonPose(
          torsoAngleDeg = 8f, headAngleDeg = -4f,
          upperArmLDeg = 14f, lowerArmLDeg = 20f,
          upperArmRDeg = 86f + s * 4f, lowerArmRDeg = 8f, handRDeg = -6f,
          upperLegLDeg = 12f, upperLegRDeg = -12f,
        )
        CharacterAction.LAUGH -> SkeletonPose(
          hipOffsetY = -absS * 0.028f, torsoAngleDeg = -10f + s * 6f, headAngleDeg = -14f + c * 8f,
          upperArmLDeg = 28f + s * 10f, lowerArmLDeg = 76f + c * 14f,
          upperArmRDeg = 24f - s * 10f, lowerArmRDeg = 78f - c * 14f,
          upperLegLDeg = 8f, lowerLegLDeg = -10f, upperLegRDeg = -8f, lowerLegRDeg = -10f,
        )
        CharacterAction.CRY -> SkeletonPose(
          hipOffsetY = 0.02f + absS * 0.015f, torsoAngleDeg = 14f + s * 4f, headAngleDeg = 18f + c * 5f,
          upperArmLDeg = 64f, lowerArmLDeg = 94f + s * 6f,
          upperArmRDeg = 60f, lowerArmRDeg = 98f - s * 6f,
          upperLegLDeg = 6f, lowerLegLDeg = -8f, upperLegRDeg = -6f, lowerLegRDeg = -8f,
        )
        CharacterAction.ANGRY_SHOUT -> SkeletonPose(
          hipOffsetY = -absS * 0.018f, torsoAngleDeg = 12f + s * 4f, headAngleDeg = -8f + c * 6f,
          upperArmLDeg = -26f - s * 12f, lowerArmLDeg = 82f,
          upperArmRDeg = 56f + s * 22f, lowerArmRDeg = 54f,
          upperLegLDeg = 16f, lowerLegLDeg = -14f, upperLegRDeg = -16f, lowerLegRDeg = -10f,
        )
        CharacterAction.THINKING -> SkeletonPose(
          torsoAngleDeg = -4f, headAngleDeg = 12f + s * 3f,
          upperArmLDeg = 18f, lowerArmLDeg = 36f,
          upperArmRDeg = 54f, lowerArmRDeg = 104f + s * 4f, handRDeg = 16f,
          upperLegLDeg = 5f, upperLegRDeg = -5f,
        )
        CharacterAction.SCARED -> SkeletonPose(
          hipOffsetX = s * 0.012f, hipOffsetY = 0.03f + absS * 0.012f,
          torsoAngleDeg = -14f + s * 4f, headAngleDeg = 10f - s * 5f,
          upperArmLDeg = 76f + s * 10f, lowerArmLDeg = 82f,
          upperArmRDeg = 68f - s * 10f, lowerArmRDeg = 86f,
          upperLegLDeg = 18f, lowerLegLDeg = -26f, upperLegRDeg = -10f, lowerLegRDeg = -22f,
        )
        CharacterAction.DRIVING_PUSHING -> SkeletonPose(
          hipOffsetY = s * 0.012f, torsoAngleDeg = 14f, headAngleDeg = -8f,
          upperArmLDeg = 66f + s * 6f, lowerArmLDeg = 32f,
          upperArmRDeg = 62f + s * 6f, lowerArmRDeg = 34f,
          upperLegLDeg = 22f * s + 6f, lowerLegLDeg = -18f,
          upperLegRDeg = -22f * s - 6f, lowerLegRDeg = -18f,
        )
        CharacterAction.TALKING -> SkeletonPose(
          hipOffsetY = s * 0.004f, torsoAngleDeg = 2f + s * 1.4f, headAngleDeg = c * 3.2f,
          upperArmLDeg = 20f + s * 7f, lowerArmLDeg = 48f + c * 9f,
          upperArmRDeg = 24f - s * 8f, lowerArmRDeg = 50f - c * 10f,
          upperLegLDeg = 5f, upperLegRDeg = -5f,
        )
        CharacterAction.SHOCKED -> SkeletonPose(
          hipOffsetY = -0.025f - absS * 0.015f, torsoAngleDeg = -10f + s * 2f, headAngleDeg = -6f - c * 3f,
          upperArmLDeg = 62f + s * 6f, lowerArmLDeg = 104f, handLDeg = 18f,
          upperArmRDeg = 68f - s * 6f, lowerArmRDeg = 102f, handRDeg = -18f,
          upperLegLDeg = 14f, lowerLegLDeg = -20f, upperLegRDeg = -10f, lowerLegRDeg = -18f,
        )
        CharacterAction.LIE_DOWN -> SkeletonPose(
          hipOffsetX = -0.10f, hipOffsetY = 0.26f + s * 0.005f, torsoAngleDeg = -84f + s * 1.5f,
          neckAngleDeg = -8f, headAngleDeg = 16f + c * 2f,
          upperArmLDeg = -18f, lowerArmLDeg = 42f, handLDeg = 8f,
          upperArmRDeg = 36f, lowerArmRDeg = 72f + s * 4f, handRDeg = 12f,
          upperLegLDeg = 8f, lowerLegLDeg = -10f, upperLegRDeg = -4f, lowerLegRDeg = -6f,
        )
      }
    }

    if (speakingEnergy > 0.05f && action != CharacterAction.FALL_DOWN && action != CharacterAction.TALKING) {
      val e = speakingEnergy.coerceIn(0f, 1f)
      val gestureWave = sin(elapsedInActionMs * 0.006f)
      base = if (isFrontView) {
        base.copy(
          headAngleDeg = base.headAngleDeg + gestureWave * 5f * e,
          upperArmLDeg = base.upperArmLDeg - (14f - gestureWave * 8f) * e,
          lowerArmLDeg = base.lowerArmLDeg - (18f + gestureWave * 10f) * e,
          upperArmRDeg = base.upperArmRDeg + (14f + gestureWave * 10f) * e,
          lowerArmRDeg = base.lowerArmRDeg + (18f - gestureWave * 10f) * e,
        )
      } else {
        base.copy(
          headAngleDeg = base.headAngleDeg + gestureWave * 5f * e,
          upperArmRDeg = base.upperArmRDeg + (18f + gestureWave * 14f) * e,
          lowerArmRDeg = base.lowerArmRDeg + (24f - gestureWave * 12f) * e,
          upperArmLDeg = base.upperArmLDeg + (10f - gestureWave * 8f) * e,
        )
      }
    }
    return base
  }

  /**
   * Evaluates combined Full-Body + Separate Upper-Body (Hands/Arms) + Lower-Body (Legs/Feet) actions
   * simultaneously so a character can walk/run/sit while waving, drinking, calling, or holding props!
   */
  fun evaluateDualBodyPose(
    fullAction: CharacterAction,
    fullElapsedMs: Long,
    upperAction: UpperBodyAction,
    upperElapsedMs: Long,
    lowerAction: LowerBodyAction,
    lowerElapsedMs: Long,
    speakingEnergy: Float = 0f,
    isFrontView: Boolean = false,
  ): SkeletonPose {
    var pose = evaluateProceduralPose(fullAction, fullElapsedMs, speakingEnergy, isFrontView)

    if (lowerAction != LowerBodyAction.INHERIT_FULL) {
      val lp = evaluateLowerBodyPose(lowerAction, lowerElapsedMs, isFrontView)
      pose = pose.copy(
        hipOffsetX = lp.hipOffsetX,
        hipOffsetY = lp.hipOffsetY,
        upperLegLDeg = lp.upperLegLDeg,
        lowerLegLDeg = lp.lowerLegLDeg,
        footLDeg = lp.footLDeg,
        upperLegRDeg = lp.upperLegRDeg,
        lowerLegRDeg = lp.lowerLegRDeg,
        footRDeg = lp.footRDeg,
        torsoAngleDeg = if (lowerAction == LowerBodyAction.LIE_DOWN || lowerAction == LowerBodyAction.STUMBLE_FALL) {
          lp.torsoAngleDeg
        } else {
          (pose.torsoAngleDeg * 0.4f + lp.torsoAngleDeg * 0.6f)
        },
      )
    }

    if (upperAction != UpperBodyAction.INHERIT_FULL) {
      val up = evaluateUpperBodyPose(upperAction, upperElapsedMs, speakingEnergy, isFrontView)
      val keepLowerTorso = lowerAction == LowerBodyAction.LIE_DOWN || lowerAction == LowerBodyAction.STUMBLE_FALL
      pose = pose.copy(
        torsoAngleDeg = if (keepLowerTorso) pose.torsoAngleDeg else (pose.torsoAngleDeg * 0.55f + up.torsoAngleDeg * 0.45f),
        headAngleDeg = pose.headAngleDeg * 0.4f + up.headAngleDeg * 0.6f,
        upperArmLDeg = up.upperArmLDeg,
        lowerArmLDeg = up.lowerArmLDeg,
        handLDeg = up.handLDeg,
        upperArmRDeg = up.upperArmRDeg,
        lowerArmRDeg = up.lowerArmRDeg,
        handRDeg = up.handRDeg,
      )
    }

    return pose
  }

  fun evaluateUpperBodyPose(
    action: UpperBodyAction,
    elapsedMs: Long,
    speakingEnergy: Float = 0f,
    isFrontView: Boolean = false,
  ): SkeletonPose {
    val (rawPhase, s, c) = phaseValues(action.cycleMs, action.isLooping, elapsedMs)
    val strike = sin(rawPhase * PI.toFloat())
    val speakAdd = (speakingEnergy.coerceIn(0f, 1f)) * sin(elapsedMs * 0.012f) * 6f

    if (isFrontView) {
      return when (action) {
        UpperBodyAction.INHERIT_FULL, UpperBodyAction.IDLE_REST -> SkeletonPose(
          torsoAngleDeg = 0f, headAngleDeg = speakAdd,
          upperArmLDeg = -6f, lowerArmLDeg = -2f,
          upperArmRDeg = 6f, lowerArmRDeg = 2f,
        )
        UpperBodyAction.WAVE_HELLO -> SkeletonPose(
          torsoAngleDeg = -2f + s * 1.5f, headAngleDeg = 5f * s + speakAdd,
          upperArmLDeg = -8f, lowerArmLDeg = -4f,
          upperArmRDeg = 136f + s * 14f, lowerArmRDeg = 26f + c * 26f, handRDeg = s * 24f,
        )
        UpperBodyAction.NAMASTE -> SkeletonPose(
          torsoAngleDeg = 4f + s * 1.5f, headAngleDeg = 10f + s * 2f,
          upperArmLDeg = -46f, lowerArmLDeg = 104f, handLDeg = 10f,
          upperArmRDeg = 46f, lowerArmRDeg = -104f, handRDeg = -10f,
        )
        UpperBodyAction.POINT_FORWARD -> SkeletonPose(
          torsoAngleDeg = 4f, headAngleDeg = -3f + speakAdd,
          upperArmLDeg = -8f, lowerArmLDeg = -4f,
          upperArmRDeg = 88f + s * 4f, lowerArmRDeg = 6f, handRDeg = -6f,
        )
        UpperBodyAction.CLAP_HANDS -> SkeletonPose(
          torsoAngleDeg = 3f * s, headAngleDeg = -3f * c,
          upperArmLDeg = -44f + 16f * s, lowerArmLDeg = 94f - 18f * s,
          upperArmRDeg = 44f - 16f * s, lowerArmRDeg = -94f + 18f * s,
        )
        UpperBodyAction.THUMBS_UP -> SkeletonPose(
          torsoAngleDeg = -2f, headAngleDeg = -4f + speakAdd,
          upperArmLDeg = -8f, lowerArmLDeg = -4f,
          upperArmRDeg = 58f + s * 4f, lowerArmRDeg = 76f, handRDeg = -18f,
        )
        UpperBodyAction.SALUTE -> SkeletonPose(
          torsoAngleDeg = -3f, headAngleDeg = -2f,
          upperArmLDeg = -8f, lowerArmLDeg = -4f,
          upperArmRDeg = 110f, lowerArmRDeg = -124f, handRDeg = -15f,
        )
        UpperBodyAction.PHONE_CALL -> SkeletonPose(
          torsoAngleDeg = 2f, headAngleDeg = 6f + speakAdd,
          upperArmLDeg = -12f - s * 6f, lowerArmLDeg = -18f,
          upperArmRDeg = 58f, lowerArmRDeg = -126f - s * 3f, handRDeg = -12f,
        )
        UpperBodyAction.DRINK_CUP -> SkeletonPose(
          torsoAngleDeg = -2f, headAngleDeg = -6f * (0.5f + 0.5f * s),
          upperArmLDeg = -10f, lowerArmLDeg = -6f,
          upperArmRDeg = 50f + 18f * s, lowerArmRDeg = -94f - 22f * s, handRDeg = 14f * s,
        )
        UpperBodyAction.EAT_FOOD -> SkeletonPose(
          torsoAngleDeg = 3f, headAngleDeg = 8f + 5f * s,
          upperArmLDeg = -22f, lowerArmLDeg = 62f,
          upperArmRDeg = 46f + 18f * s, lowerArmRDeg = -90f - 22f * s, handRDeg = -10f,
        )
        UpperBodyAction.READ_WRITE -> SkeletonPose(
          torsoAngleDeg = 4f, headAngleDeg = 18f + s * 2f,
          upperArmLDeg = -44f, lowerArmLDeg = 76f,
          upperArmRDeg = 46f + s * 6f, lowerArmRDeg = -78f - c * 8f, handRDeg = s * 10f,
        )
        UpperBodyAction.CARRY_BASKET -> SkeletonPose(
          torsoAngleDeg = -4f + s * 1.5f, headAngleDeg = 3f,
          upperArmLDeg = -50f, lowerArmLDeg = 68f,
          upperArmRDeg = 50f, lowerArmRDeg = -68f,
        )
        UpperBodyAction.PUSH_DRIVE -> SkeletonPose(
          torsoAngleDeg = 4f, headAngleDeg = -4f,
          upperArmLDeg = -54f - s * 6f, lowerArmLDeg = 62f,
          upperArmRDeg = 54f + s * 6f, lowerArmRDeg = -62f,
        )
        UpperBodyAction.HOLD_LATHI_UP -> SkeletonPose(
          torsoAngleDeg = 3f, headAngleDeg = -4f + speakAdd,
          upperArmLDeg = -10f, lowerArmLDeg = -6f,
          upperArmRDeg = 108f + s * 8f, lowerArmRDeg = 36f + c * 8f, handRDeg = -12f,
        )
        UpperBodyAction.AIM_GUN -> SkeletonPose(
          torsoAngleDeg = 4f, headAngleDeg = 3f,
          upperArmLDeg = -52f, lowerArmLDeg = 68f,
          upperArmRDeg = 84f, lowerArmRDeg = 12f, handRDeg = -6f,
        )
        UpperBodyAction.SWORD_STRIKE -> SkeletonPose(
          torsoAngleDeg = 12f * strike, headAngleDeg = -6f * strike,
          upperArmLDeg = -24f, lowerArmLDeg = -32f,
          upperArmRDeg = 145f - 110f * strike, lowerArmRDeg = 18f, handRDeg = 20f * strike,
        )
        UpperBodyAction.PUNCH -> SkeletonPose(
          torsoAngleDeg = 10f * strike, headAngleDeg = -6f * strike,
          upperArmLDeg = -26f, lowerArmLDeg = 76f,
          upperArmRDeg = 94f * strike + 12f, lowerArmRDeg = 12f * (1f - strike),
        )
        UpperBodyAction.SLAP -> SkeletonPose(
          torsoAngleDeg = 10f * strike, headAngleDeg = -4f,
          upperArmLDeg = -12f, lowerArmLDeg = -8f,
          upperArmRDeg = 82f * strike + 20f, lowerArmRDeg = 34f * strike, handRDeg = 25f * strike,
        )
        UpperBodyAction.CROSS_ARMS -> SkeletonPose(
          torsoAngleDeg = -2f, headAngleDeg = 4f + speakAdd,
          upperArmLDeg = -36f, lowerArmLDeg = 104f,
          upperArmRDeg = 36f, lowerArmRDeg = -104f,
        )
        UpperBodyAction.RAISE_BOTH_CHEER -> SkeletonPose(
          torsoAngleDeg = s * 3f, headAngleDeg = -8f + c * 4f,
          upperArmLDeg = -142f - s * 14f, lowerArmLDeg = -18f - c * 10f,
          upperArmRDeg = 142f + s * 14f, lowerArmRDeg = 18f + c * 10f,
        )
        UpperBodyAction.THINK_CHIN -> SkeletonPose(
          torsoAngleDeg = -3f, headAngleDeg = 10f + s * 3f,
          upperArmLDeg = -12f, lowerArmLDeg = -8f,
          upperArmRDeg = 48f, lowerArmRDeg = -124f + s * 4f, handRDeg = -14f,
        )
        UpperBodyAction.COVER_FACE_CRY -> SkeletonPose(
          torsoAngleDeg = s * 3f, headAngleDeg = 14f + c * 4f,
          upperArmLDeg = -58f, lowerArmLDeg = 104f + s * 6f,
          upperArmRDeg = 58f, lowerArmRDeg = -104f - s * 6f,
        )
        UpperBodyAction.SWEEP_HAMMER -> SkeletonPose(
          torsoAngleDeg = 8f * s, headAngleDeg = 10f + 4f * s,
          upperArmLDeg = -40f - 14f * s, lowerArmLDeg = 52f + 12f * c,
          upperArmRDeg = 56f + 24f * s, lowerArmRDeg = -46f - 22f * c,
        )
        UpperBodyAction.WIPE_SWEAT -> SkeletonPose(
          torsoAngleDeg = 3f, headAngleDeg = 6f,
          upperArmLDeg = -10f, lowerArmLDeg = -6f,
          upperArmRDeg = 98f + s * 10f, lowerArmRDeg = -114f - c * 12f, handRDeg = s * 16f,
        )
        UpperBodyAction.SHRUG -> SkeletonPose(
          torsoAngleDeg = -2f, headAngleDeg = 5f * s + speakAdd,
          upperArmLDeg = -48f - s * 8f, lowerArmLDeg = -68f, handLDeg = -25f,
          upperArmRDeg = 48f + s * 8f, lowerArmRDeg = 68f, handRDeg = 25f,
        )
      }
    }

    return when (action) {
      UpperBodyAction.INHERIT_FULL, UpperBodyAction.IDLE_REST -> SkeletonPose(
        torsoAngleDeg = 0f, headAngleDeg = speakAdd,
        upperArmLDeg = 10f, lowerArmLDeg = 8f,
        upperArmRDeg = 10f, lowerArmRDeg = 8f,
      )
      UpperBodyAction.WAVE_HELLO -> SkeletonPose(
        torsoAngleDeg = -3f + s * 2f, headAngleDeg = 5f * s + speakAdd,
        upperArmLDeg = 18f, lowerArmLDeg = 14f,
        upperArmRDeg = 136f + s * 14f, lowerArmRDeg = 30f + c * 28f, handRDeg = s * 24f,
      )
      UpperBodyAction.NAMASTE -> SkeletonPose(
        torsoAngleDeg = 8f + s * 2f, headAngleDeg = 12f + s * 2f,
        upperArmLDeg = 48f, lowerArmLDeg = 94f, handLDeg = 12f,
        upperArmRDeg = 48f, lowerArmRDeg = 94f, handRDeg = 12f,
      )
      UpperBodyAction.POINT_FORWARD -> SkeletonPose(
        torsoAngleDeg = 8f, headAngleDeg = -3f + speakAdd,
        upperArmLDeg = 14f, lowerArmLDeg = 22f,
        upperArmRDeg = 88f + s * 4f, lowerArmRDeg = 6f, handRDeg = -6f,
      )
      UpperBodyAction.CLAP_HANDS -> SkeletonPose(
        torsoAngleDeg = 4f * s, headAngleDeg = -4f * c,
        upperArmLDeg = 42f + 16f * s, lowerArmLDeg = 76f + 18f * s,
        upperArmRDeg = 42f + 16f * s, lowerArmRDeg = 76f + 18f * s,
      )
      UpperBodyAction.THUMBS_UP -> SkeletonPose(
        torsoAngleDeg = -2f, headAngleDeg = -4f + speakAdd,
        upperArmLDeg = 16f, lowerArmLDeg = 20f,
        upperArmRDeg = 62f + s * 4f, lowerArmRDeg = 68f, handRDeg = -18f,
      )
      UpperBodyAction.SALUTE -> SkeletonPose(
        torsoAngleDeg = -4f, headAngleDeg = -2f,
        upperArmLDeg = 12f, lowerArmLDeg = 10f,
        upperArmRDeg = 112f, lowerArmRDeg = 118f, handRDeg = -15f,
      )
      UpperBodyAction.PHONE_CALL -> SkeletonPose(
        torsoAngleDeg = 2f, headAngleDeg = 8f + speakAdd,
        upperArmLDeg = 20f + s * 8f, lowerArmLDeg = 28f + c * 8f,
        upperArmRDeg = 56f, lowerArmRDeg = 116f + s * 3f, handRDeg = 12f,
      )
      UpperBodyAction.DRINK_CUP -> SkeletonPose(
        torsoAngleDeg = -2f, headAngleDeg = -8f * (0.5f + 0.5f * s),
        upperArmLDeg = 18f, lowerArmLDeg = 22f,
        upperArmRDeg = 50f + 18f * s, lowerArmRDeg = 94f + 22f * s, handRDeg = -16f * s,
      )
      UpperBodyAction.EAT_FOOD -> SkeletonPose(
        torsoAngleDeg = 6f, headAngleDeg = 10f + 6f * s,
        upperArmLDeg = 28f, lowerArmLDeg = 62f,
        upperArmRDeg = 46f + 18f * s, lowerArmRDeg = 88f + 24f * s, handRDeg = 10f,
      )
      UpperBodyAction.READ_WRITE -> SkeletonPose(
        torsoAngleDeg = 10f, headAngleDeg = 22f + s * 2f,
        upperArmLDeg = 46f, lowerArmLDeg = 76f,
        upperArmRDeg = 48f + s * 6f, lowerArmRDeg = 78f + c * 8f, handRDeg = s * 10f,
      )
      UpperBodyAction.CARRY_BASKET -> SkeletonPose(
        torsoAngleDeg = -6f + s * 2f, headAngleDeg = 4f,
        upperArmLDeg = 52f, lowerArmLDeg = 66f,
        upperArmRDeg = 50f, lowerArmRDeg = 68f,
      )
      UpperBodyAction.PUSH_DRIVE -> SkeletonPose(
        torsoAngleDeg = 12f, headAngleDeg = -6f,
        upperArmLDeg = 66f + s * 6f, lowerArmLDeg = 32f,
        upperArmRDeg = 62f + s * 6f, lowerArmRDeg = 34f,
      )
      UpperBodyAction.HOLD_LATHI_UP -> SkeletonPose(
        torsoAngleDeg = 6f, headAngleDeg = -4f + speakAdd,
        upperArmLDeg = 18f, lowerArmLDeg = 20f,
        upperArmRDeg = 108f + s * 8f, lowerArmRDeg = 36f + c * 8f, handRDeg = -12f,
      )
      UpperBodyAction.AIM_GUN -> SkeletonPose(
        torsoAngleDeg = 8f, headAngleDeg = 4f,
        upperArmLDeg = 74f, lowerArmLDeg = 24f,
        upperArmRDeg = 84f, lowerArmRDeg = 12f, handRDeg = -6f,
      )
      UpperBodyAction.SWORD_STRIKE -> SkeletonPose(
        torsoAngleDeg = 18f * strike, headAngleDeg = -8f * strike,
        upperArmLDeg = -20f, lowerArmLDeg = 48f,
        upperArmRDeg = 145f - 120f * strike, lowerArmRDeg = 18f, handRDeg = 20f * strike,
      )
      UpperBodyAction.PUNCH -> SkeletonPose(
        torsoAngleDeg = 16f * strike, headAngleDeg = -8f * strike,
        upperArmLDeg = -24f, lowerArmLDeg = 76f,
        upperArmRDeg = 94f * strike - 10f, lowerArmRDeg = 10f * (1f - strike),
      )
      UpperBodyAction.SLAP -> SkeletonPose(
        torsoAngleDeg = 14f * strike, headAngleDeg = -4f,
        upperArmLDeg = 16f, lowerArmLDeg = 30f,
        upperArmRDeg = 82f * strike + 20f, lowerArmRDeg = 38f * strike, handRDeg = 25f * strike,
      )
      UpperBodyAction.CROSS_ARMS -> SkeletonPose(
        torsoAngleDeg = -4f, headAngleDeg = 4f + speakAdd,
        upperArmLDeg = 34f, lowerArmLDeg = 96f,
        upperArmRDeg = 30f, lowerArmRDeg = 98f,
      )
      UpperBodyAction.RAISE_BOTH_CHEER -> SkeletonPose(
        torsoAngleDeg = -6f + s * 4f, headAngleDeg = -10f + c * 4f,
        upperArmLDeg = 142f + s * 14f, lowerArmLDeg = 18f + c * 10f,
        upperArmRDeg = 142f - s * 14f, lowerArmRDeg = 18f - c * 10f,
      )
      UpperBodyAction.THINK_CHIN -> SkeletonPose(
        torsoAngleDeg = -4f, headAngleDeg = 12f + s * 3f,
        upperArmLDeg = 20f, lowerArmLDeg = 42f,
        upperArmRDeg = 54f, lowerArmRDeg = 106f + s * 4f, handRDeg = 16f,
      )
      UpperBodyAction.COVER_FACE_CRY -> SkeletonPose(
        torsoAngleDeg = 12f + s * 4f, headAngleDeg = 18f + c * 4f,
        upperArmLDeg = 64f, lowerArmLDeg = 94f + s * 6f,
        upperArmRDeg = 60f, lowerArmRDeg = 98f - s * 6f,
      )
      UpperBodyAction.SWEEP_HAMMER -> SkeletonPose(
        torsoAngleDeg = 14f + 8f * s, headAngleDeg = 12f + 4f * s,
        upperArmLDeg = 42f + 16f * s, lowerArmLDeg = 48f + 14f * c,
        upperArmRDeg = 58f + 26f * s, lowerArmRDeg = 44f + 24f * c,
      )
      UpperBodyAction.WIPE_SWEAT -> SkeletonPose(
        torsoAngleDeg = 6f, headAngleDeg = 8f,
        upperArmLDeg = 16f, lowerArmLDeg = 18f,
        upperArmRDeg = 96f + s * 10f, lowerArmRDeg = 104f + c * 14f, handRDeg = s * 16f,
      )
      UpperBodyAction.SHRUG -> SkeletonPose(
        torsoAngleDeg = -4f, headAngleDeg = 6f * s + speakAdd,
        upperArmLDeg = 48f + s * 8f, lowerArmLDeg = 68f, handLDeg = 25f,
        upperArmRDeg = 48f + s * 8f, lowerArmRDeg = 68f, handRDeg = 25f,
      )
    }
  }

  fun evaluateLowerBodyPose(
    action: LowerBodyAction,
    elapsedMs: Long,
    isFrontView: Boolean = false,
  ): SkeletonPose {
    val (rawPhase, s, c) = phaseValues(action.cycleMs, action.isLooping, elapsedMs)
    val absS = kotlin.math.abs(s)
    val strike = sin(rawPhase * PI.toFloat())

    if (isFrontView) {
      return when (action) {
        LowerBodyAction.INHERIT_FULL, LowerBodyAction.STAND_STEADY -> SkeletonPose(
          hipOffsetY = 0f, upperLegLDeg = -2.5f, lowerLegLDeg = 0f, upperLegRDeg = 2.5f, lowerLegRDeg = 0f,
        )
        LowerBodyAction.WALK -> SkeletonPose(
          hipOffsetY = -absS * 0.025f, torsoAngleDeg = s * 2f,
          upperLegLDeg = -3.5f - 10f * s, lowerLegLDeg = -8f * (-c).coerceAtLeast(0f), footLDeg = 4f * c,
          upperLegRDeg = 3.5f + 10f * s, lowerLegRDeg = 8f * c.coerceAtLeast(0f), footRDeg = -4f * c,
        )
        LowerBodyAction.BRISK_WALK -> SkeletonPose(
          hipOffsetY = -absS * 0.032f, torsoAngleDeg = s * 3f,
          upperLegLDeg = -5f - 13f * s, lowerLegLDeg = -10f * (-c).coerceAtLeast(0f), footLDeg = 5f * c,
          upperLegRDeg = 5f + 13f * s, lowerLegRDeg = 10f * c.coerceAtLeast(0f), footRDeg = -5f * c,
        )
        LowerBodyAction.RUN -> SkeletonPose(
          hipOffsetY = -absS * 0.048f, torsoAngleDeg = s * 3.5f,
          upperLegLDeg = -6f - 16f * s, lowerLegLDeg = -14f * (-c).coerceAtLeast(0f), footLDeg = 6f,
          upperLegRDeg = 6f + 16f * s, lowerLegRDeg = 14f * c.coerceAtLeast(0f), footRDeg = 6f,
        )
        LowerBodyAction.SIT_CHAIR -> SkeletonPose(
          hipOffsetY = 0.14f + s * 0.004f, torsoAngleDeg = 0f,
          upperLegLDeg = -22f, lowerLegLDeg = 16f, footLDeg = -4f,
          upperLegRDeg = 22f, lowerLegRDeg = -16f, footRDeg = 4f,
        )
        LowerBodyAction.SIT_PALTHI -> SkeletonPose(
          hipOffsetY = 0.265f + s * 0.003f, torsoAngleDeg = 0f,
          upperLegLDeg = -82f, lowerLegLDeg = 122f, footLDeg = -18f,
          upperLegRDeg = 82f, lowerLegRDeg = -122f, footRDeg = 18f,
        )
        LowerBodyAction.SQUAT_CROUCH -> SkeletonPose(
          hipOffsetY = 0.16f + s * 0.01f, torsoAngleDeg = 4f,
          upperLegLDeg = -34f, lowerLegLDeg = 28f, footLDeg = -4f,
          upperLegRDeg = 34f, lowerLegRDeg = -28f, footRDeg = 4f,
        )
        LowerBodyAction.JUMP -> SkeletonPose(
          hipOffsetY = -strike * 0.24f + (1f - strike) * 0.03f, torsoAngleDeg = 0f,
          upperLegLDeg = -14f * strike - 3f, lowerLegLDeg = 8f * strike,
          upperLegRDeg = 14f * strike + 3f, lowerLegRDeg = -8f * strike,
        )
        LowerBodyAction.HIGH_KICK -> SkeletonPose(
          hipOffsetY = -0.02f * strike, torsoAngleDeg = -8f * strike,
          upperLegLDeg = -4f, lowerLegLDeg = 0f,
          upperLegRDeg = 68f * strike + 6f, lowerLegRDeg = -8f * (1f - strike), footRDeg = 16f * strike,
        )
        LowerBodyAction.KNEEL -> SkeletonPose(
          hipOffsetY = 0.18f, torsoAngleDeg = 0f,
          upperLegLDeg = -26f, lowerLegLDeg = 24f, footLDeg = -4f,
          upperLegRDeg = 26f, lowerLegRDeg = -24f, footRDeg = 4f,
        )
        LowerBodyAction.TIP_TOE -> SkeletonPose(
          hipOffsetY = -0.025f - absS * 0.015f, torsoAngleDeg = s * 2f,
          upperLegLDeg = -4f - 8f * s, lowerLegLDeg = 0f, footLDeg = 14f,
          upperLegRDeg = 4f + 8f * s, lowerLegRDeg = 0f, footRDeg = 14f,
        )
        LowerBodyAction.CLIMB_STAIRS -> SkeletonPose(
          hipOffsetY = -absS * 0.04f, torsoAngleDeg = s * 3f,
          upperLegLDeg = -18f * s.coerceAtLeast(0f) - 4f, lowerLegLDeg = 12f * s.coerceAtLeast(0f),
          upperLegRDeg = 18f * (-s).coerceAtLeast(0f) + 4f, lowerLegRDeg = -12f * (-s).coerceAtLeast(0f),
        )
        LowerBodyAction.CYCLE_PEDAL -> SkeletonPose(
          hipOffsetY = 0.11f, torsoAngleDeg = 2f,
          upperLegLDeg = -18f - 14f * s, lowerLegLDeg = 14f + 10f * c, footLDeg = -4f,
          upperLegRDeg = 18f + 14f * s, lowerLegRDeg = -14f - 10f * c, footRDeg = 4f,
        )
        LowerBodyAction.DANCE_STEP -> SkeletonPose(
          hipOffsetX = s * 0.03f, hipOffsetY = -absS * 0.045f, torsoAngleDeg = s * 7f,
          upperLegLDeg = -12f - 10f * s, lowerLegLDeg = 6f * absS,
          upperLegRDeg = 12f + 10f * s, lowerLegRDeg = -6f * absS,
        )
        LowerBodyAction.STUMBLE_FALL -> {
          val ease = 1f - (1f - rawPhase) * (1f - rawPhase)
          SkeletonPose(
            hipOffsetX = -0.08f * ease, hipOffsetY = 0.28f * ease, torsoAngleDeg = -80f * ease,
            upperLegLDeg = -18f * ease, lowerLegLDeg = 12f * ease,
            upperLegRDeg = 18f * ease, lowerLegRDeg = -12f * ease,
          )
        }
        LowerBodyAction.LIE_DOWN -> SkeletonPose(
          hipOffsetX = -0.10f, hipOffsetY = 0.30f, torsoAngleDeg = -84f,
          upperLegLDeg = -6f, lowerLegLDeg = 0f,
          upperLegRDeg = 6f, lowerLegRDeg = 0f,
        )
      }
    }

    return when (action) {
      LowerBodyAction.INHERIT_FULL, LowerBodyAction.STAND_STEADY -> SkeletonPose(
        hipOffsetY = 0f, upperLegLDeg = 1.5f, lowerLegLDeg = 0f, upperLegRDeg = -1.5f, lowerLegRDeg = 0f,
      )
      LowerBodyAction.WALK -> SkeletonPose(
        hipOffsetY = -absS * 0.025f, torsoAngleDeg = 5f + c * 2f,
        upperLegLDeg = 34f * s, lowerLegLDeg = (-28f * c).coerceAtMost(0f) - 8f, footLDeg = 8f * c,
        upperLegRDeg = -34f * s, lowerLegRDeg = (28f * c).coerceAtMost(0f) - 8f, footRDeg = -8f * c,
      )
      LowerBodyAction.BRISK_WALK -> SkeletonPose(
        hipOffsetY = -absS * 0.032f, torsoAngleDeg = 9f + c * 3f,
        upperLegLDeg = 44f * s, lowerLegLDeg = (-38f * c).coerceAtMost(0f) - 10f, footLDeg = 10f * c,
        upperLegRDeg = -44f * s, lowerLegRDeg = (38f * c).coerceAtMost(0f) - 10f, footRDeg = -10f * c,
      )
      LowerBodyAction.RUN -> SkeletonPose(
        hipOffsetY = -absS * 0.048f, torsoAngleDeg = 16f + s * 3f,
        upperLegLDeg = 56f * s + 8f, lowerLegLDeg = (-56f * c).coerceAtMost(-10f), footLDeg = 14f,
        upperLegRDeg = -56f * s + 8f, lowerLegRDeg = (56f * c).coerceAtMost(-10f), footRDeg = 14f,
      )
      LowerBodyAction.SIT_CHAIR -> SkeletonPose(
        hipOffsetY = 0.14f + s * 0.004f, torsoAngleDeg = -4f,
        upperLegLDeg = 82f, lowerLegLDeg = -84f, footLDeg = 8f,
        upperLegRDeg = 76f, lowerLegRDeg = -80f, footRDeg = 8f,
      )
      LowerBodyAction.SIT_PALTHI -> SkeletonPose(
        hipOffsetY = 0.265f + s * 0.003f, torsoAngleDeg = 1.5f,
        upperLegLDeg = 84f, lowerLegLDeg = -124f, footLDeg = 18f,
        upperLegRDeg = -78f, lowerLegRDeg = 120f, footRDeg = -18f,
      )
      LowerBodyAction.SQUAT_CROUCH -> SkeletonPose(
        hipOffsetY = 0.16f + s * 0.01f, torsoAngleDeg = 18f,
        upperLegLDeg = 72f, lowerLegLDeg = -112f, footLDeg = 12f,
        upperLegRDeg = 60f, lowerLegRDeg = -104f, footRDeg = 12f,
      )
      LowerBodyAction.JUMP -> SkeletonPose(
        hipOffsetY = -strike * 0.24f + (1f - strike) * 0.03f, torsoAngleDeg = -6f * strike,
        upperLegLDeg = 36f * strike, lowerLegLDeg = -65f * strike,
        upperLegRDeg = 22f * strike, lowerLegRDeg = -52f * strike,
      )
      LowerBodyAction.HIGH_KICK -> SkeletonPose(
        hipOffsetY = -0.02f * strike, torsoAngleDeg = -16f * strike,
        upperLegLDeg = -10f, lowerLegLDeg = -6f,
        upperLegRDeg = 98f * strike, lowerLegRDeg = -12f * (1f - strike), footRDeg = 22f * strike,
      )
      LowerBodyAction.KNEEL -> SkeletonPose(
        hipOffsetY = 0.18f, torsoAngleDeg = 4f,
        upperLegLDeg = 76f, lowerLegLDeg = -86f, footLDeg = 6f,
        upperLegRDeg = -8f, lowerLegRDeg = -96f, footRDeg = -24f,
      )
      LowerBodyAction.TIP_TOE -> SkeletonPose(
        hipOffsetY = -0.025f - absS * 0.015f, torsoAngleDeg = 14f,
        upperLegLDeg = 26f * s, lowerLegLDeg = -24f - 14f * (-c).coerceAtLeast(0f), footLDeg = 28f,
        upperLegRDeg = -26f * s, lowerLegRDeg = -24f - 14f * c.coerceAtLeast(0f), footRDeg = 28f,
      )
      LowerBodyAction.CLIMB_STAIRS -> SkeletonPose(
        hipOffsetY = -absS * 0.04f, torsoAngleDeg = 12f,
        upperLegLDeg = 52f * s.coerceAtLeast(0f) + 12f, lowerLegLDeg = -58f * s.coerceAtLeast(0f) - 10f,
        upperLegRDeg = 52f * (-s).coerceAtLeast(0f) + 12f, lowerLegRDeg = -58f * (-s).coerceAtLeast(0f) - 10f,
      )
      LowerBodyAction.CYCLE_PEDAL -> SkeletonPose(
        hipOffsetY = 0.11f, torsoAngleDeg = 14f,
        upperLegLDeg = 46f + 26f * s, lowerLegLDeg = -52f - 28f * c, footLDeg = 10f,
        upperLegRDeg = 46f - 26f * s, lowerLegRDeg = -52f + 28f * c, footRDeg = 10f,
      )
      LowerBodyAction.DANCE_STEP -> SkeletonPose(
        hipOffsetX = s * 0.03f, hipOffsetY = -absS * 0.045f, torsoAngleDeg = s * 9f,
        upperLegLDeg = 22f * s + 10f, lowerLegLDeg = -26f * absS,
        upperLegRDeg = -22f * s - 10f, lowerLegRDeg = -26f * absS,
      )
      LowerBodyAction.STUMBLE_FALL -> {
        val ease = 1f - (1f - rawPhase) * (1f - rawPhase)
        SkeletonPose(
          hipOffsetX = -0.10f * ease, hipOffsetY = 0.28f * ease, torsoAngleDeg = -84f * ease,
          upperLegLDeg = 20f * ease, lowerLegLDeg = -28f * ease,
          upperLegRDeg = -14f * ease, lowerLegRDeg = -18f * ease,
        )
      }
      LowerBodyAction.LIE_DOWN -> SkeletonPose(
        hipOffsetX = -0.12f, hipOffsetY = 0.30f, torsoAngleDeg = -88f,
        upperLegLDeg = 6f, lowerLegLDeg = -8f,
        upperLegRDeg = -4f, lowerLegRDeg = -4f,
      )
    }
  }

  fun solveTwoBoneIK(
    rootX: Float,
    rootY: Float,
    targetX: Float,
    targetY: Float,
    upperLen: Float,
    lowerLen: Float,
    bendSign: Float = 1f,
  ): Pair<Float, Float> {
    val dx = targetX - rootX
    val dy = targetY - rootY
    val rawDist = hypot(dx, dy).coerceIn(0.001f, upperLen + lowerLen - 0.001f)
    val targetAngle = atan2(dx, dy)

    val cosShoulder = ((upperLen * upperLen + rawDist * rawDist - lowerLen * lowerLen) /
      (2f * upperLen * rawDist)).coerceIn(-1f, 1f)
    val shoulderOffset = acos(cosShoulder) * bendSign

    val cosElbow = ((upperLen * upperLen + lowerLen * lowerLen - rawDist * rawDist) /
      (2f * upperLen * lowerLen)).coerceIn(-1f, 1f)
    val interiorElbow = acos(cosElbow)
    val lowerRelativeRad = (PI.toFloat() - interiorElbow) * (-bendSign)

    val upperRad = targetAngle + shoulderOffset
    val toDeg = 180f / PI.toFloat()
    return Pair(upperRad * toDeg, lowerRelativeRad * toDeg)
  }

  fun adaptPoseForCreature(
    pose: SkeletonPose,
    bodyForm: RigBodyForm,
    species: CreatureSpecies = CreatureSpecies.NONE,
  ): SkeletonPose {
    if (bodyForm == RigBodyForm.HUMAN) return pose
    return when (bodyForm) {
      RigBodyForm.QUADRUPED -> {
        val isSitting = pose.upperLegLDeg > 55f && pose.lowerLegLDeg < -50f
        val isFalling = pose.torsoAngleDeg < -60f
        val torsoTilt = when {
          isFalling -> pose.torsoAngleDeg * 0.35f
          isSitting -> -26f
          species == CreatureSpecies.MONKEY || species == CreatureSpecies.GORILLA || species == CreatureSpecies.KANGAROO ->
            -26f + pose.torsoAngleDeg * 0.45f
          else -> pose.torsoAngleDeg * 0.45f
        }
        val uArmL = if (isSitting) 18f else (pose.upperArmLDeg * 0.65f).coerceIn(-68f, 130f)
        val uArmR = if (isSitting) 24f else (pose.upperArmRDeg * 0.65f).coerceIn(-68f, 135f)
        val lArmL = (pose.lowerArmLDeg * 0.42f - 6f).coerceIn(-65f, 45f)
        val lArmR = (pose.lowerArmRDeg * 0.42f - 6f).coerceIn(-65f, 45f)
        val uLegL = if (isSitting) 68f else (pose.upperLegLDeg * 0.68f - 8f).coerceIn(-65f, 88f)
        val uLegR = if (isSitting) 62f else (pose.upperLegRDeg * 0.68f - 8f).coerceIn(-65f, 88f)
        val lLegL = if (isSitting) -84f else (pose.lowerLegLDeg * 0.48f + 12f).coerceIn(-75f, 40f)
        val lLegR = if (isSitting) -78f else (pose.lowerLegRDeg * 0.48f + 12f).coerceIn(-75f, 40f)
        pose.copy(
          hipOffsetY = pose.hipOffsetY * 0.6f,
          torsoAngleDeg = torsoTilt,
          headAngleDeg = (pose.headAngleDeg * 0.85f).coerceIn(-55f, 55f),
          upperArmLDeg = uArmL,
          lowerArmLDeg = lArmL,
          upperArmRDeg = uArmR,
          lowerArmRDeg = lArmR,
          upperLegLDeg = uLegL,
          lowerLegLDeg = lLegL,
          upperLegRDeg = uLegR,
          lowerLegRDeg = lLegR,
        )
      }
      RigBodyForm.BIRD -> {
        val isActiveFlap = kotlin.math.abs(pose.upperArmRDeg) > 16f ||
          kotlin.math.abs(pose.upperArmLDeg) > 16f ||
          pose.hipOffsetY < -0.02f
        val rWingUpper = if (!isActiveFlap) {
          -72f - pose.upperArmRDeg * 0.35f
        } else {
          (-128f - pose.upperArmRDeg * 0.45f).coerceIn(-172f, 145f)
        }
        val lWingUpper = if (!isActiveFlap) {
          -84f + pose.upperArmLDeg * 0.35f
        } else {
          (-142f + pose.upperArmLDeg * 0.45f).coerceIn(-176f, 155f)
        }
        val wingLowerR = if (!isActiveFlap) -18f else (pose.lowerArmRDeg * 0.25f).coerceIn(-45f, 45f)
        val wingLowerL = if (!isActiveFlap) -16f else (pose.lowerArmLDeg * 0.25f).coerceIn(-45f, 45f)
        pose.copy(
          hipOffsetY = pose.hipOffsetY * 0.68f,
          torsoAngleDeg = (pose.torsoAngleDeg * 0.55f).coerceIn(-55f, 65f),
          upperArmLDeg = lWingUpper,
          lowerArmLDeg = wingLowerL,
          upperArmRDeg = rWingUpper,
          lowerArmRDeg = wingLowerR,
          upperLegLDeg = (pose.upperLegLDeg * 0.65f).coerceIn(-65f, 85f),
          lowerLegLDeg = (pose.lowerLegLDeg * 0.55f).coerceIn(-85f, 15f),
          upperLegRDeg = (pose.upperLegRDeg * 0.65f).coerceIn(-65f, 85f),
          lowerLegRDeg = (pose.lowerLegRDeg * 0.55f).coerceIn(-85f, 15f),
        )
      }
      RigBodyForm.INSECT -> {
        val isWinged = species == CreatureSpecies.BUTTERFLY ||
          species == CreatureSpecies.HONEYBEE ||
          species == CreatureSpecies.DRAGONFLY ||
          species == CreatureSpecies.MOSQUITO ||
          species == CreatureSpecies.LADYBUG ||
          species == CreatureSpecies.FIREFLY ||
          species == CreatureSpecies.MOTH ||
          species == CreatureSpecies.WASP ||
          species == CreatureSpecies.BEETLE ||
          species == CreatureSpecies.COCKROACH
        val isFlapping = kotlin.math.abs(pose.upperArmRDeg) > 16f ||
          kotlin.math.abs(pose.upperLegLDeg) > 12f ||
          pose.hipOffsetY < -0.02f
        val uArmL: Float
        val uArmR: Float
        val lArmL: Float
        val lArmR: Float
        if (isWinged) {
          uArmR = if (isFlapping) -125f - pose.upperArmRDeg * 0.4f else -145f - pose.upperArmRDeg * 0.2f
          uArmL = if (isFlapping) -155f + pose.upperArmLDeg * 0.4f else -165f + pose.upperArmLDeg * 0.2f
          lArmR = if (isFlapping) pose.lowerArmRDeg * 0.2f else -10f
          lArmL = if (isFlapping) pose.lowerArmLDeg * 0.2f else -10f
        } else {
          // Ground bug pincers / front feelers
          uArmR = (70f + pose.upperArmRDeg * 0.45f).coerceIn(10f, 145f)
          uArmL = (62f + pose.upperArmLDeg * 0.45f).coerceIn(10f, 145f)
          lArmR = (-24f + pose.lowerArmRDeg * 0.3f).coerceIn(-65f, 45f)
          lArmL = (-20f + pose.lowerArmLDeg * 0.3f).coerceIn(-65f, 45f)
        }
        val hoverLift = if (isWinged && isFlapping) -0.08f else 0f
        pose.copy(
          hipOffsetY = pose.hipOffsetY * 0.6f + hoverLift,
          torsoAngleDeg = (pose.torsoAngleDeg * 0.45f).coerceIn(-45f, 55f),
          upperArmLDeg = uArmL,
          lowerArmLDeg = lArmL,
          upperArmRDeg = uArmR,
          lowerArmRDeg = lArmR,
          upperLegLDeg = (pose.upperLegLDeg * 0.62f).coerceIn(-55f, 65f),
          lowerLegLDeg = (pose.lowerLegLDeg * 0.45f - 10f).coerceIn(-70f, 35f),
          upperLegRDeg = (pose.upperLegRDeg * 0.62f).coerceIn(-55f, 65f),
          lowerLegRDeg = (pose.lowerLegRDeg * 0.45f - 10f).coerceIn(-70f, 35f),
        )
      }
      RigBodyForm.HUMAN -> pose
    }
  }

  private fun creatureSegmentLengths(
    bodyForm: RigBodyForm,
    species: CreatureSpecies,
    h: Float,
    bodyBuild: BodyBuild = BodyBuild.STANDARD,
  ): CreatureDims = when (bodyForm) {
    RigBodyForm.HUMAN -> if (bodyBuild == BodyBuild.KID) {
      CreatureDims(
        torsoLen = 0.228f * h,
        neckLen = 0.048f * h,
        headLen = 0.235f * h,
        uArmLen = 0.105f * h,
        lArmLen = 0.095f * h,
        handLen = 0.048f * h,
        uLegLen = 0.125f * h,
        lLegLen = 0.125f * h,
        footLen = 0.052f * h,
      )
    } else {
      CreatureDims(
        torsoLen = TORSO_LEN * h,
        neckLen = NECK_LEN * h,
        headLen = HEAD_LEN * h,
        uArmLen = UPPER_ARM_LEN * h,
        lArmLen = LOWER_ARM_LEN * h,
        handLen = HAND_LEN * h,
        uLegLen = UPPER_LEG_LEN * h,
        lLegLen = LOWER_LEG_LEN * h,
        footLen = FOOT_LEN * h,
      )
    }
    RigBodyForm.QUADRUPED -> {
      val tallScale = when (species) {
        CreatureSpecies.GIRAFFE -> 1.18f
        CreatureSpecies.ELEPHANT, CreatureSpecies.CAMEL, CreatureSpecies.RHINO, CreatureSpecies.HIPPO -> 1.08f
        CreatureSpecies.RABBIT, CreatureSpecies.CAT, CreatureSpecies.PUPPY, CreatureSpecies.KITTEN,
        CreatureSpecies.HEDGEHOG, CreatureSpecies.CALF -> 0.80f
        else -> 1.0f
      }
      CreatureDims(
        torsoLen = (when (species) {
          CreatureSpecies.GIRAFFE -> 0.25f
          CreatureSpecies.RABBIT, CreatureSpecies.PUPPY, CreatureSpecies.KITTEN, CreatureSpecies.HEDGEHOG -> 0.21f
          else -> 0.31f
        }) * h,
        neckLen = (when (species) {
          CreatureSpecies.GIRAFFE -> 0.22f
          CreatureSpecies.CAMEL, CreatureSpecies.LLAMA -> 0.14f
          CreatureSpecies.HORSE, CreatureSpecies.DEER, CreatureSpecies.ZEBRA, CreatureSpecies.CHEETAH -> 0.11f
          CreatureSpecies.RABBIT, CreatureSpecies.BEAR, CreatureSpecies.PANDA, CreatureSpecies.HEDGEHOG,
          CreatureSpecies.PUPPY, CreatureSpecies.KITTEN -> 0.055f
          else -> 0.08f
        }) * h,
        headLen = (when (species) {
          CreatureSpecies.ELEPHANT, CreatureSpecies.HIPPO, CreatureSpecies.RHINO -> 0.185f
          CreatureSpecies.PUPPY, CreatureSpecies.KITTEN, CreatureSpecies.PANDA -> 0.16f
          else -> 0.145f
        }) * h,
        uArmLen = 0.122f * tallScale * h,
        lArmLen = 0.112f * tallScale * h,
        handLen = 0.044f * h,
        uLegLen = 0.128f * tallScale * h,
        lLegLen = 0.118f * tallScale * h,
        footLen = 0.046f * h,
      )
    }
    RigBodyForm.BIRD -> {
      val legScale = when (species) {
        CreatureSpecies.CRANE, CreatureSpecies.FLAMINGO, CreatureSpecies.OSTRICH -> 1.48f
        CreatureSpecies.PEACOCK, CreatureSpecies.SWAN -> 1.12f
        CreatureSpecies.DUCK, CreatureSpecies.PENGUIN -> 0.70f
        else -> 1.0f
      }
      CreatureDims(
        torsoLen = 0.21f * h,
        neckLen = (when (species) {
          CreatureSpecies.CRANE, CreatureSpecies.FLAMINGO, CreatureSpecies.OSTRICH, CreatureSpecies.SWAN -> 0.145f
          CreatureSpecies.PEACOCK -> 0.095f
          CreatureSpecies.DUCK -> 0.085f
          else -> 0.055f
        }) * h,
        headLen = 0.135f * h,
        uArmLen = 0.135f * h,
        lArmLen = 0.115f * h,
        handLen = 0.052f * h,
        uLegLen = 0.105f * legScale * h,
        lLegLen = 0.105f * legScale * h,
        footLen = 0.055f * h,
      )
    }
    RigBodyForm.INSECT -> CreatureDims(
      torsoLen = 0.21f * h,
      neckLen = 0.035f * h,
      headLen = 0.115f * h,
      uArmLen = 0.13f * h,
      lArmLen = 0.105f * h,
      handLen = 0.045f * h,
      uLegLen = 0.095f * h,
      lLegLen = 0.095f * h,
      footLen = 0.04f * h,
    )
  }

  private data class CreatureDims(
    val torsoLen: Float,
    val neckLen: Float,
    val headLen: Float,
    val uArmLen: Float,
    val lArmLen: Float,
    val handLen: Float,
    val uLegLen: Float,
    val lLegLen: Float,
    val footLen: Float,
  )

  fun computeWorldSkeleton(
    pose: SkeletonPose,
    anchorX: Float,
    anchorY: Float,
    charHeightPx: Float,
    rootRotationDeg: Float,
    flipX: Boolean,
    flipY: Boolean,
    expression: FacialExpression,
    mouthShape: MouthShape,
    isBlinking: Boolean,
    bodyForm: RigBodyForm = RigBodyForm.HUMAN,
    creatureSpecies: CreatureSpecies = CreatureSpecies.NONE,
    bodyBuild: BodyBuild = BodyBuild.STANDARD,
    isElder: Boolean = false,
    timeMs: Long = 0L,
    boneXOffsets: Map<BoneId, Float> = emptyMap(),
    boneYOffsets: Map<BoneId, Float> = emptyMap(),
    isFrontView: Boolean = false,
    widthFactor: Float = 1.0f,
    enableSecondarySway: Boolean = true,
    isSeatedPalthi: Boolean = false,
    boneScales: Map<BoneId, Float> = emptyMap(),
    boneRotations: Map<BoneId, Float> = emptyMap(),
    useCreatorExactRig: Boolean = false,
    extraBoneXOffsets: Map<String, Float> = emptyMap(),
    extraBoneYOffsets: Map<String, Float> = emptyMap(),
    extraBoneScales: Map<String, Float> = emptyMap(),
    extraBoneRotations: Map<String, Float> = emptyMap(),
  ): EvaluatedRigWorld {
    val sx = if (flipX) -1f else 1f
    val sy = if (flipY) -1f else 1f
    val h = charHeightPx
    fun bx(id: BoneId): Float = (boneXOffsets[id] ?: 0f) * h
    fun by(id: BoneId): Float = (boneYOffsets[id] ?: 0f) * h
    fun bs(id: BoneId): Float = (boneScales[id] ?: 1f).coerceIn(0.35f, 3.0f)
    fun br(id: BoneId): Float = boneRotations[id] ?: 0f
    fun ex(key: String): Float = (extraBoneXOffsets[key] ?: 0f) * h
    fun ey(key: String): Float = (extraBoneYOffsets[key] ?: 0f) * h
    fun es(key: String): Float = (extraBoneScales[key] ?: 1f).coerceIn(0.35f, 3.0f)
    fun er(key: String): Float = extraBoneRotations[key] ?: 0f

    fun toWorld(localX: Float, localY: Float): Pair<Float, Float> {
      val fx = localX * sx
      val fy = localY * sy
      val rad = rootRotationDeg * (PI.toFloat() / 180f)
      val rx = fx * cos(rad) - fy * sin(rad)
      val ry = fx * sin(rad) + fy * cos(rad)
      return (anchorX + rx) to (anchorY + ry)
    }

    fun step(x: Float, y: Float, angleFromUpDeg: Float, len: Float, upIsNegativeY: Boolean): Triple<Float, Float, Float> {
      val rad = angleFromUpDeg * (PI.toFloat() / 180f)
      val nx = x + sin(rad) * len
      val ny = if (upIsNegativeY) y - cos(rad) * len else y + cos(rad) * len
      return Triple(nx, ny, angleFromUpDeg)
    }

    val bones = mutableMapOf<BoneId, BoneWorldTransform>()

    fun recordBone(id: BoneId, lx1: Float, ly1: Float, lx2: Float, ly2: Float) {
      val (x1, y1) = toWorld(lx1, ly1)
      val (x2, y2) = toWorld(lx2, ly2)
      val worldAng = atan2(y2 - y1, x2 - x1) * (180f / PI.toFloat())
      bones[id] = BoneWorldTransform(x1, y1, x2, y2, worldAng)
    }

    fun rotOffset(ox: Float, oy: Float, angleFromUpDeg: Float): Pair<Float, Float> {
      val rad = angleFromUpDeg * (PI.toFloat() / 180f)
      val c = cos(rad)
      val s = sin(rad)
      return (ox * c - oy * s) to (ox * s + oy * c)
    }

    val dims = creatureSegmentLengths(bodyForm, creatureSpecies, h, bodyBuild)

    if (bodyForm == RigBodyForm.HUMAN && useCreatorExactRig) {
      // Exact pixel-for-pixel match to RigForge's RigEngine.solveRig(HUMAN, SIDE)
      fun stepRigDown(x: Float, y: Float, angleDeg: Float, len: Float): Triple<Float, Float, Float> {
        val rad = angleDeg * (PI.toFloat() / 180f)
        // RigMath.rotate(Offset(0, +len), angleDeg) = (-sin * len, +cos * len)
        return Triple(x - sin(rad) * len, y + cos(rad) * len, angleDeg)
      }
      val hipBaseY = if (bodyBuild == BodyBuild.KID) -0.295f else -0.355f
      val rootX = pose.hipOffsetX * h + ex("ROOT")
      val rootY = (hipBaseY + pose.hipOffsetY) * h + ey("ROOT")
      val rootFrame = er("ROOT")

      val (tOffX, tOffY) = rotOffset(bx(BoneId.TORSO), by(BoneId.TORSO), rootFrame)
      val torsoStartX = rootX + tOffX
      val torsoStartY = rootY + tOffY
      val (shX, shY, torsoA) = step(
        torsoStartX, torsoStartY,
        rootFrame + pose.torsoAngleDeg + br(BoneId.TORSO),
        dims.torsoLen * bs(BoneId.TORSO),
        upIsNegativeY = true,
      )
      recordBone(BoneId.TORSO, torsoStartX, torsoStartY, shX, shY)

      val (nkOffX, nkOffY) = rotOffset(bx(BoneId.NECK), by(BoneId.NECK), torsoA)
      val neckStartX = shX + nkOffX
      val neckStartY = shY + nkOffY
      val (nkX, nkY, neckA) = step(
        neckStartX, neckStartY,
        torsoA + pose.neckAngleDeg + br(BoneId.NECK),
        dims.neckLen * bs(BoneId.NECK),
        upIsNegativeY = true,
      )
      recordBone(BoneId.NECK, neckStartX, neckStartY, nkX, nkY)

      val (hdOffX, hdOffY) = rotOffset(bx(BoneId.HEAD), by(BoneId.HEAD), neckA)
      val headStartX = nkX + hdOffX
      val headStartY = nkY + hdOffY
      val (hdX, hdY, _) = step(
        headStartX, headStartY,
        neckA + pose.headAngleDeg + br(BoneId.HEAD),
        dims.headLen * bs(BoneId.HEAD),
        upIsNegativeY = true,
      )
      recordBone(BoneId.HEAD, headStartX, headStartY, hdX, hdY)

      // CLAVICLE_L (len 0.080, rest +78°, pointsDown) -> UPPER_ARM_L (inheritParentRotation = false -> inherits torsoA)
      val (clLOffX, clLOffY) = rotOffset(ex("CLAVICLE_L"), ey("CLAVICLE_L"), torsoA)
      val (clLShX, clLShY, _) = stepRigDown(
        shX + clLOffX, shY + clLOffY,
        torsoA + 78f + er("CLAVICLE_L"),
        0.080f * h * es("CLAVICLE_L"),
      )
      val (lUaOffX, lUaOffY) = rotOffset(bx(BoneId.UPPER_ARM_L), by(BoneId.UPPER_ARM_L), torsoA)
      val lShX = clLShX + lUaOffX
      val lShY = clLShY + lUaOffY
      val (lElX, lElY, lUaA) = stepRigDown(
        lShX, lShY,
        torsoA + 10f + br(BoneId.UPPER_ARM_L) - pose.upperArmLDeg,
        dims.uArmLen * bs(BoneId.UPPER_ARM_L),
      )
      recordBone(BoneId.UPPER_ARM_L, lShX, lShY, lElX, lElY)
      val (lLoOffX, lLoOffY) = rotOffset(bx(BoneId.LOWER_ARM_L), by(BoneId.LOWER_ARM_L), lUaA)
      val (lWrX, lWrY, lLaA) = stepRigDown(
        lElX + lLoOffX, lElY + lLoOffY,
        lUaA - 8f + br(BoneId.LOWER_ARM_L) - pose.lowerArmLDeg,
        dims.lArmLen * bs(BoneId.LOWER_ARM_L),
      )
      recordBone(BoneId.LOWER_ARM_L, lElX + lLoOffX, lElY + lLoOffY, lWrX, lWrY)
      val (lHnOffX, lHnOffY) = rotOffset(bx(BoneId.HAND_L), by(BoneId.HAND_L), lLaA)
      val (lHnX, lHnY, _) = stepRigDown(
        lWrX + lHnOffX, lWrY + lHnOffY,
        lLaA - 2f + br(BoneId.HAND_L) - pose.handLDeg,
        dims.handLen * bs(BoneId.HAND_L),
      )
      recordBone(BoneId.HAND_L, lWrX + lHnOffX, lWrY + lHnOffY, lHnX, lHnY)

      // CLAVICLE_R (len 0.086, rest -76°, pointsDown) -> UPPER_ARM_R (inheritParentRotation = false -> inherits torsoA)
      val (clROffX, clROffY) = rotOffset(ex("CLAVICLE_R"), ey("CLAVICLE_R"), torsoA)
      val (clRShX, clRShY, _) = stepRigDown(
        shX + clROffX, shY + clROffY,
        torsoA - 76f + er("CLAVICLE_R"),
        0.086f * h * es("CLAVICLE_R"),
      )
      val (rUaOffX, rUaOffY) = rotOffset(bx(BoneId.UPPER_ARM_R), by(BoneId.UPPER_ARM_R), torsoA)
      val rShX = clRShX + rUaOffX
      val rShY = clRShY + rUaOffY
      val (rElX, rElY, rUaA) = stepRigDown(
        rShX, rShY,
        torsoA - 10f + br(BoneId.UPPER_ARM_R) - pose.upperArmRDeg,
        dims.uArmLen * bs(BoneId.UPPER_ARM_R),
      )
      recordBone(BoneId.UPPER_ARM_R, rShX, rShY, rElX, rElY)
      val (rLoOffX, rLoOffY) = rotOffset(bx(BoneId.LOWER_ARM_R), by(BoneId.LOWER_ARM_R), rUaA)
      val (rWrX, rWrY, rLaA) = stepRigDown(
        rElX + rLoOffX, rElY + rLoOffY,
        rUaA + 6f + br(BoneId.LOWER_ARM_R) - pose.lowerArmRDeg,
        dims.lArmLen * bs(BoneId.LOWER_ARM_R),
      )
      recordBone(BoneId.LOWER_ARM_R, rElX + rLoOffX, rElY + rLoOffY, rWrX, rWrY)
      val (rHnOffX, rHnOffY) = rotOffset(bx(BoneId.HAND_R), by(BoneId.HAND_R), rLaA)
      val (rHnX, rHnY, _) = stepRigDown(
        rWrX + rHnOffX, rWrY + rHnOffY,
        rLaA + 2f + br(BoneId.HAND_R) - pose.handRDeg,
        dims.handLen * bs(BoneId.HAND_R),
      )
      recordBone(BoneId.HAND_R, rWrX + rHnOffX, rWrY + rHnOffY, rHnX, rHnY)

      // HIP_L (len 0.056, rest +85°, attachY = +0.01) -> UPPER_LEG_L (inheritParentRotation = false -> rootFrame)
      val (hipLOffX, hipLOffY) = rotOffset(ex("HIP_L"), 0.01f * h + ey("HIP_L"), rootFrame)
      val (hipLEndX, hipLEndY, _) = stepRigDown(
        rootX + hipLOffX, rootY + hipLOffY,
        rootFrame + 85f + er("HIP_L"),
        0.056f * h * es("HIP_L"),
      )
      val (lUlOffX, lUlOffY) = rotOffset(bx(BoneId.UPPER_LEG_L), by(BoneId.UPPER_LEG_L), rootFrame)
      val lHipX = hipLEndX + lUlOffX
      val lHipY = hipLEndY + lUlOffY
      val (lKnX, lKnY, lUlA) = stepRigDown(
        lHipX, lHipY,
        rootFrame + 4f + br(BoneId.UPPER_LEG_L) - pose.upperLegLDeg,
        dims.uLegLen * bs(BoneId.UPPER_LEG_L),
      )
      recordBone(BoneId.UPPER_LEG_L, lHipX, lHipY, lKnX, lKnY)
      val (lLlOffX, lLlOffY) = rotOffset(bx(BoneId.LOWER_LEG_L), by(BoneId.LOWER_LEG_L), lUlA)
      val (lAnX, lAnY, lLlA) = stepRigDown(
        lKnX + lLlOffX, lKnY + lLlOffY,
        lUlA - 3f + br(BoneId.LOWER_LEG_L) - pose.lowerLegLDeg,
        dims.lLegLen * bs(BoneId.LOWER_LEG_L),
      )
      recordBone(BoneId.LOWER_LEG_L, lKnX + lLlOffX, lKnY + lLlOffY, lAnX, lAnY)
      val (lFtOffX, lFtOffY) = rotOffset(bx(BoneId.FOOT_L), by(BoneId.FOOT_L), lLlA)
      val (lFtX, lFtY, _) = stepRigDown(
        lAnX + lFtOffX, lAnY + lFtOffY,
        lLlA - 90f + br(BoneId.FOOT_L) - pose.footLDeg,
        dims.footLen * bs(BoneId.FOOT_L),
      )
      recordBone(BoneId.FOOT_L, lAnX + lFtOffX, lAnY + lFtOffY, lFtX, lFtY)

      // HIP_R (len 0.060, rest -84°, attachY = +0.01) -> UPPER_LEG_R (inheritParentRotation = false -> rootFrame)
      val (hipROffX, hipROffY) = rotOffset(ex("HIP_R"), 0.01f * h + ey("HIP_R"), rootFrame)
      val (hipREndX, hipREndY, _) = stepRigDown(
        rootX + hipROffX, rootY + hipROffY,
        rootFrame - 84f + er("HIP_R"),
        0.060f * h * es("HIP_R"),
      )
      val (rUlOffX, rUlOffY) = rotOffset(bx(BoneId.UPPER_LEG_R), by(BoneId.UPPER_LEG_R), rootFrame)
      val rHipX = hipREndX + rUlOffX
      val rHipY = hipREndY + rUlOffY
      val (rKnX, rKnY, rUlA) = stepRigDown(
        rHipX, rHipY,
        rootFrame - 4f + br(BoneId.UPPER_LEG_R) - pose.upperLegRDeg,
        dims.uLegLen * bs(BoneId.UPPER_LEG_R),
      )
      recordBone(BoneId.UPPER_LEG_R, rHipX, rHipY, rKnX, rKnY)
      val (rLlOffX, rLlOffY) = rotOffset(bx(BoneId.LOWER_LEG_R), by(BoneId.LOWER_LEG_R), rUlA)
      val (rAnX, rAnY, rLlA) = stepRigDown(
        rKnX + rLlOffX, rKnY + rLlOffY,
        rUlA + 3f + br(BoneId.LOWER_LEG_R) - pose.lowerLegRDeg,
        dims.lLegLen * bs(BoneId.LOWER_LEG_R),
      )
      recordBone(BoneId.LOWER_LEG_R, rKnX + rLlOffX, rKnY + rLlOffY, rAnX, rAnY)
      val (rFtOffX, rFtOffY) = rotOffset(bx(BoneId.FOOT_R), by(BoneId.FOOT_R), rLlA)
      val (rFtX, rFtY, _) = stepRigDown(
        rAnX + rFtOffX, rAnY + rFtOffY,
        rLlA - 90f + br(BoneId.FOOT_R) - pose.footRDeg,
        dims.footLen * bs(BoneId.FOOT_R),
      )
      recordBone(BoneId.FOOT_R, rAnX + rFtOffX, rAnY + rFtOffY, rFtX, rFtY)
    } else if (bodyForm == RigBodyForm.HUMAN) {
      val hipBaseY = if (bodyBuild == BodyBuild.KID) -0.295f else -0.355f
      val hipLocalX = pose.hipOffsetX * h
      val hipLocalY = (hipBaseY + pose.hipOffsetY) * h
      val elderTorsoAdd = if (isElder && !isFrontView) 10f else 0f
      val elderHeadCounter = if (isElder && !isFrontView) -6f else 0f

      val torsoStartX = hipLocalX + bx(BoneId.TORSO)
      val torsoStartY = hipLocalY + by(BoneId.TORSO)
      val (shX, shY, torsoA) = step(torsoStartX, torsoStartY, pose.torsoAngleDeg + elderTorsoAdd + br(BoneId.TORSO), dims.torsoLen * bs(BoneId.TORSO), upIsNegativeY = true)
      recordBone(BoneId.TORSO, torsoStartX, torsoStartY, shX, shY)

      val (nkOffX, nkOffY) = rotOffset(bx(BoneId.NECK), by(BoneId.NECK), torsoA)
      val neckStartX = shX + nkOffX
      val neckStartY = shY + nkOffY
      val (nkX, nkY, neckA) = step(neckStartX, neckStartY, torsoA + pose.neckAngleDeg + br(BoneId.NECK), dims.neckLen * bs(BoneId.NECK), upIsNegativeY = true)
      recordBone(BoneId.NECK, neckStartX, neckStartY, nkX, nkY)
      val (hdOffX, hdOffY) = rotOffset(bx(BoneId.HEAD), by(BoneId.HEAD), neckA)
      val headStartX = nkX + hdOffX
      val headStartY = nkY + hdOffY
      val (hdX, hdY, _) = step(headStartX, headStartY, neckA + pose.headAngleDeg + elderHeadCounter + br(BoneId.HEAD), dims.headLen * bs(BoneId.HEAD), upIsNegativeY = true)
      recordBone(BoneId.HEAD, headStartX, headStartY, hdX, hdY)

      val wf = widthFactor.coerceIn(0.55f, 1.75f)
      val isKidBuild = bodyBuild == BodyBuild.KID
      val isSlimBuild = bodyBuild == BodyBuild.SLIM
      val frontTorsoScale = bodyBuild.torsoScaleX * (if (isKidBuild) 0.92f else 1.0f) * wf
      val frontLimbScale = bodyBuild.limbScale * (if (isKidBuild) 1.05f else 1.0f) * (0.62f + 0.38f * wf)
      val baseHalfChest = (if (isSlimBuild) 0.088f else if (isKidBuild) 0.090f else 0.102f) * frontTorsoScale
      val armRootR = 0.032f * frontLimbScale
      val shoulderSpread = if (isFrontView) (baseHalfChest + armRootR * 0.44f).coerceAtLeast(0.028f * wf) else 0f
      val torsoNorm = (dims.torsoLen / h.coerceAtLeast(1f)).coerceAtLeast(0.10f)
      val shoulderDrop = if (isFrontView) {
        (torsoNorm * 0.145f + armRootR * 0.92f).coerceIn(torsoNorm * 0.21f, torsoNorm * 0.38f)
      } else {
        0.038f
      }

      // Rotate shoulder socket offsets WITH torsoA so arms stay rigidly pinned to shoulders during Walk/Run/Sit!
      val lShBaseX = if (isFrontView) -shoulderSpread * h else -0.058f * wf * h
      val lShBaseY = if (isFrontView) shoulderDrop * h else 0.032f * h
      val (lShOffX, lShOffY) = rotOffset(lShBaseX + bx(BoneId.UPPER_ARM_L), lShBaseY + by(BoneId.UPPER_ARM_L), torsoA)
      val lShX = shX + lShOffX
      val lShY = shY + lShOffY
      val (lElX, lElY, lUaA) = step(lShX, lShY, pose.upperArmLDeg + torsoA * 0.35f + br(BoneId.UPPER_ARM_L), dims.uArmLen * bs(BoneId.UPPER_ARM_L), upIsNegativeY = false)
      recordBone(BoneId.UPPER_ARM_L, lShX, lShY, lElX, lElY)
      val (lLoOffX, lLoOffY) = rotOffset(bx(BoneId.LOWER_ARM_L), by(BoneId.LOWER_ARM_L), -lUaA)
      val lLoStartX = lElX + lLoOffX
      val lLoStartY = lElY + lLoOffY
      val (lWrX, lWrY, lLaA) = step(lLoStartX, lLoStartY, lUaA + pose.lowerArmLDeg + br(BoneId.LOWER_ARM_L), dims.lArmLen * bs(BoneId.LOWER_ARM_L), upIsNegativeY = false)
      recordBone(BoneId.LOWER_ARM_L, lLoStartX, lLoStartY, lWrX, lWrY)
      val (lHnOffX, lHnOffY) = rotOffset(bx(BoneId.HAND_L), by(BoneId.HAND_L), -lLaA)
      val lHnStartX = lWrX + lHnOffX
      val lHnStartY = lWrY + lHnOffY
      val (lHnX, lHnY, _) = step(lHnStartX, lHnStartY, lLaA + pose.handLDeg + br(BoneId.HAND_L), dims.handLen * bs(BoneId.HAND_L), upIsNegativeY = false)
      recordBone(BoneId.HAND_L, lHnStartX, lHnStartY, lHnX, lHnY)

      val rShBaseX = if (isFrontView) shoulderSpread * h else 0.068f * wf * h
      val rShBaseY = if (isFrontView) shoulderDrop * h else 0.034f * h
      val (rShOffX, rShOffY) = rotOffset(rShBaseX + bx(BoneId.UPPER_ARM_R), rShBaseY + by(BoneId.UPPER_ARM_R), torsoA)
      val rShX = shX + rShOffX
      val rShY = shY + rShOffY
      val (rElX, rElY, rUaA) = step(rShX, rShY, pose.upperArmRDeg + torsoA * 0.35f + br(BoneId.UPPER_ARM_R), dims.uArmLen * bs(BoneId.UPPER_ARM_R), upIsNegativeY = false)
      recordBone(BoneId.UPPER_ARM_R, rShX, rShY, rElX, rElY)
      val (rLoOffX, rLoOffY) = rotOffset(bx(BoneId.LOWER_ARM_R), by(BoneId.LOWER_ARM_R), -rUaA)
      val rLoStartX = rElX + rLoOffX
      val rLoStartY = rElY + rLoOffY
      val (rWrX, rWrY, rLaA) = step(rLoStartX, rLoStartY, rUaA + pose.lowerArmRDeg + br(BoneId.LOWER_ARM_R), dims.lArmLen * bs(BoneId.LOWER_ARM_R), upIsNegativeY = false)
      recordBone(BoneId.LOWER_ARM_R, rLoStartX, rLoStartY, rWrX, rWrY)
      val (rHnOffX, rHnOffY) = rotOffset(bx(BoneId.HAND_R), by(BoneId.HAND_R), -rLaA)
      val rHnStartX = rWrX + rHnOffX
      val rHnStartY = rWrY + rHnOffY
      val (rHnX, rHnY, _) = step(rHnStartX, rHnStartY, rLaA + pose.handRDeg + br(BoneId.HAND_R), dims.handLen * bs(BoneId.HAND_R), upIsNegativeY = false)
      recordBone(BoneId.HAND_R, rHnStartX, rHnStartY, rHnX, rHnY)

      val hipSpread = if (isFrontView) (0.044f * wf).coerceIn(0.028f, 0.072f) else (0.042f * wf).coerceIn(0.026f, 0.064f)
      val lHipX = hipLocalX - hipSpread * h + bx(BoneId.UPPER_LEG_L)
      val lHipY = hipLocalY + 0.01f * h + by(BoneId.UPPER_LEG_L)
      val (lKnX, lKnY, lUlA) = step(lHipX, lHipY, pose.upperLegLDeg + br(BoneId.UPPER_LEG_L), dims.uLegLen * bs(BoneId.UPPER_LEG_L), upIsNegativeY = false)
      recordBone(BoneId.UPPER_LEG_L, lHipX, lHipY, lKnX, lKnY)
      val (lLlOffX, lLlOffY) = rotOffset(bx(BoneId.LOWER_LEG_L), by(BoneId.LOWER_LEG_L), -lUlA)
      val lLlStartX = lKnX + lLlOffX
      val lLlStartY = lKnY + lLlOffY
      val (lAnX, lAnY, lLlA) = step(lLlStartX, lLlStartY, lUlA + pose.lowerLegLDeg + br(BoneId.LOWER_LEG_L), dims.lLegLen * bs(BoneId.LOWER_LEG_L), upIsNegativeY = false)
      recordBone(BoneId.LOWER_LEG_L, lLlStartX, lLlStartY, lAnX, lAnY)
      val (lFtOffX, lFtOffY) = rotOffset(bx(BoneId.FOOT_L), by(BoneId.FOOT_L), -lLlA)
      val lFtStartX = lAnX + lFtOffX
      val lFtStartY = lAnY + lFtOffY
      val (lFtX, lFtY, _) = step(lFtStartX, lFtStartY, 90f + pose.footLDeg + br(BoneId.FOOT_L), dims.footLen * bs(BoneId.FOOT_L), upIsNegativeY = false)
      recordBone(BoneId.FOOT_L, lFtStartX, lFtStartY, lFtX, lFtY)

      val rHipX = hipLocalX + hipSpread * h + bx(BoneId.UPPER_LEG_R)
      val rHipY = hipLocalY + 0.01f * h + by(BoneId.UPPER_LEG_R)
      val (rKnX, rKnY, rUlA) = step(rHipX, rHipY, pose.upperLegRDeg + br(BoneId.UPPER_LEG_R), dims.uLegLen * bs(BoneId.UPPER_LEG_R), upIsNegativeY = false)
      recordBone(BoneId.UPPER_LEG_R, rHipX, rHipY, rKnX, rKnY)
      val (rLlOffX, rLlOffY) = rotOffset(bx(BoneId.LOWER_LEG_R), by(BoneId.LOWER_LEG_R), -rUlA)
      val rLlStartX = rKnX + rLlOffX
      val rLlStartY = rKnY + rLlOffY
      val (rAnX, rAnY, rLlA) = step(rLlStartX, rLlStartY, rUlA + pose.lowerLegRDeg + br(BoneId.LOWER_LEG_R), dims.lLegLen * bs(BoneId.LOWER_LEG_R), upIsNegativeY = false)
      recordBone(BoneId.LOWER_LEG_R, rLlStartX, rLlStartY, rAnX, rAnY)
      val (rFtOffX, rFtOffY) = rotOffset(bx(BoneId.FOOT_R), by(BoneId.FOOT_R), -rLlA)
      val rFtStartX = rAnX + rFtOffX
      val rFtStartY = rAnY + rFtOffY
      val (rFtX, rFtY, _) = step(rFtStartX, rFtStartY, 90f + pose.footRDeg + br(BoneId.FOOT_R), dims.footLen * bs(BoneId.FOOT_R), upIsNegativeY = false)
      recordBone(BoneId.FOOT_R, rFtStartX, rFtStartY, rFtX, rFtY)
    } else if (isFrontView) {
      val baseHipY = when (bodyForm) {
        RigBodyForm.QUADRUPED -> -0.25f
        RigBodyForm.BIRD -> -0.23f
        RigBodyForm.INSECT -> -0.20f
        RigBodyForm.HUMAN -> -0.40f
      }
      val hipLocalX = pose.hipOffsetX * h
      val hipLocalY = (baseHipY + pose.hipOffsetY) * h

      val torsoStartX = hipLocalX + bx(BoneId.TORSO)
      val torsoStartY = hipLocalY + by(BoneId.TORSO)
      val (shX, shY, torsoA) = step(
        torsoStartX, torsoStartY, pose.torsoAngleDeg * 0.45f + br(BoneId.TORSO), dims.torsoLen * 0.72f * bs(BoneId.TORSO), upIsNegativeY = true,
      )
      recordBone(BoneId.TORSO, torsoStartX, torsoStartY, shX, shY)

      val (nkOffX, nkOffY) = rotOffset(bx(BoneId.NECK), by(BoneId.NECK), torsoA)
      val neckStartX = shX + nkOffX
      val neckStartY = shY + nkOffY
      val (nkX, nkY, neckA) = step(neckStartX, neckStartY, torsoA + pose.neckAngleDeg * 0.45f + br(BoneId.NECK), dims.neckLen * 0.65f * bs(BoneId.NECK), upIsNegativeY = true)
      recordBone(BoneId.NECK, neckStartX, neckStartY, nkX, nkY)

      val (hdOffX, hdOffY) = rotOffset(bx(BoneId.HEAD), by(BoneId.HEAD), neckA)
      val headStartX = nkX + hdOffX
      val headStartY = nkY + hdOffY
      val (hdX, hdY, _) = step(headStartX, headStartY, neckA + pose.headAngleDeg * 0.5f + br(BoneId.HEAD), dims.headLen * bs(BoneId.HEAD), upIsNegativeY = true)
      recordBone(BoneId.HEAD, headStartX, headStartY, hdX, hdY)

      val spreadArm = when (bodyForm) {
        RigBodyForm.QUADRUPED -> 0.056f * h
        RigBodyForm.BIRD -> 0.068f * h
        RigBodyForm.INSECT -> 0.060f * h
        RigBodyForm.HUMAN -> 0.088f * h
      }
      val armAngleBias = if (bodyForm == RigBodyForm.BIRD || bodyForm == RigBodyForm.INSECT) 34f else 4f

      val (lShOffX, lShOffY) = rotOffset(-spreadArm + bx(BoneId.UPPER_ARM_L), 0.04f * h + by(BoneId.UPPER_ARM_L), torsoA)
      val lShX = shX + lShOffX
      val lShY = shY + lShOffY
      val (lElX, lElY, lUaA) = step(lShX, lShY, -armAngleBias + pose.upperArmLDeg * 0.55f + br(BoneId.UPPER_ARM_L), dims.uArmLen * bs(BoneId.UPPER_ARM_L), upIsNegativeY = false)
      recordBone(BoneId.UPPER_ARM_L, lShX, lShY, lElX, lElY)
      val (lLoOffX, lLoOffY) = rotOffset(bx(BoneId.LOWER_ARM_L), by(BoneId.LOWER_ARM_L), -lUaA)
      val lLoStartX = lElX + lLoOffX
      val lLoStartY = lElY + lLoOffY
      val (lWrX, lWrY, lLaA) = step(lLoStartX, lLoStartY, lUaA + pose.lowerArmLDeg * 0.5f + br(BoneId.LOWER_ARM_L), dims.lArmLen * bs(BoneId.LOWER_ARM_L), upIsNegativeY = false)
      recordBone(BoneId.LOWER_ARM_L, lLoStartX, lLoStartY, lWrX, lWrY)
      val (lHnOffX, lHnOffY) = rotOffset(bx(BoneId.HAND_L), by(BoneId.HAND_L), -lLaA)
      val lHnStartX = lWrX + lHnOffX
      val lHnStartY = lWrY + lHnOffY
      val (lHnX, lHnY, _) = step(lHnStartX, lHnStartY, lLaA + pose.handLDeg + br(BoneId.HAND_L), dims.handLen * bs(BoneId.HAND_L), upIsNegativeY = false)
      recordBone(BoneId.HAND_L, lHnStartX, lHnStartY, lHnX, lHnY)

      val (rShOffX, rShOffY) = rotOffset(spreadArm + bx(BoneId.UPPER_ARM_R), 0.04f * h + by(BoneId.UPPER_ARM_R), torsoA)
      val rShX = shX + rShOffX
      val rShY = shY + rShOffY
      val (rElX, rElY, rUaA) = step(rShX, rShY, armAngleBias + pose.upperArmRDeg * 0.55f + br(BoneId.UPPER_ARM_R), dims.uArmLen * bs(BoneId.UPPER_ARM_R), upIsNegativeY = false)
      recordBone(BoneId.UPPER_ARM_R, rShX, rShY, rElX, rElY)
      val (rLoOffX, rLoOffY) = rotOffset(bx(BoneId.LOWER_ARM_R), by(BoneId.LOWER_ARM_R), -rUaA)
      val rLoStartX = rElX + rLoOffX
      val rLoStartY = rElY + rLoOffY
      val (rWrX, rWrY, rLaA) = step(rLoStartX, rLoStartY, rUaA + pose.lowerArmRDeg * 0.5f + br(BoneId.LOWER_ARM_R), dims.lArmLen * bs(BoneId.LOWER_ARM_R), upIsNegativeY = false)
      recordBone(BoneId.LOWER_ARM_R, rLoStartX, rLoStartY, rWrX, rWrY)
      val (rHnOffX, rHnOffY) = rotOffset(bx(BoneId.HAND_R), by(BoneId.HAND_R), -rLaA)
      val rHnStartX = rWrX + rHnOffX
      val rHnStartY = rWrY + rHnOffY
      val (rHnX, rHnY, _) = step(rHnStartX, rHnStartY, rLaA + pose.handRDeg + br(BoneId.HAND_R), dims.handLen * bs(BoneId.HAND_R), upIsNegativeY = false)
      recordBone(BoneId.HAND_R, rHnStartX, rHnStartY, rHnX, rHnY)

      val spreadLeg = if (bodyForm == RigBodyForm.QUADRUPED) 0.042f * h else 0.036f * h
      val lHipX = hipLocalX - spreadLeg + bx(BoneId.UPPER_LEG_L)
      val lHipY = hipLocalY + 0.03f * h + by(BoneId.UPPER_LEG_L)
      val (lKnX, lKnY, lUlA) = step(lHipX, lHipY, pose.upperLegLDeg * 0.45f + br(BoneId.UPPER_LEG_L), dims.uLegLen * bs(BoneId.UPPER_LEG_L), upIsNegativeY = false)
      recordBone(BoneId.UPPER_LEG_L, lHipX, lHipY, lKnX, lKnY)
      val (lLlOffX, lLlOffY) = rotOffset(bx(BoneId.LOWER_LEG_L), by(BoneId.LOWER_LEG_L), -lUlA)
      val lLlStartX = lKnX + lLlOffX
      val lLlStartY = lKnY + lLlOffY
      val (lAnX, lAnY, lLlA) = step(lLlStartX, lLlStartY, lUlA + pose.lowerLegLDeg * 0.45f + br(BoneId.LOWER_LEG_L), dims.lLegLen * bs(BoneId.LOWER_LEG_L), upIsNegativeY = false)
      recordBone(BoneId.LOWER_LEG_L, lLlStartX, lLlStartY, lAnX, lAnY)
      val (lFtOffX, lFtOffY) = rotOffset(bx(BoneId.FOOT_L), by(BoneId.FOOT_L), -lLlA)
      val lFtStartX = lAnX + lFtOffX
      val lFtStartY = lAnY + lFtOffY
      val (lFtX, lFtY, _) = step(lFtStartX, lFtStartY, 90f + pose.footLDeg + br(BoneId.FOOT_L), dims.footLen * bs(BoneId.FOOT_L), upIsNegativeY = false)
      recordBone(BoneId.FOOT_L, lFtStartX, lFtStartY, lFtX, lFtY)

      val rHipX = hipLocalX + spreadLeg + bx(BoneId.UPPER_LEG_R)
      val rHipY = hipLocalY + 0.03f * h + by(BoneId.UPPER_LEG_R)
      val (rKnX, rKnY, rUlA) = step(rHipX, rHipY, pose.upperLegRDeg * 0.45f + br(BoneId.UPPER_LEG_R), dims.uLegLen * bs(BoneId.UPPER_LEG_R), upIsNegativeY = false)
      recordBone(BoneId.UPPER_LEG_R, rHipX, rHipY, rKnX, rKnY)
      val (rLlOffX, rLlOffY) = rotOffset(bx(BoneId.LOWER_LEG_R), by(BoneId.LOWER_LEG_R), -rUlA)
      val rLlStartX = rKnX + rLlOffX
      val rLlStartY = rKnY + rLlOffY
      val (rAnX, rAnY, rLlA) = step(rLlStartX, rLlStartY, rUlA + pose.lowerLegRDeg * 0.45f + br(BoneId.LOWER_LEG_R), dims.lLegLen * bs(BoneId.LOWER_LEG_R), upIsNegativeY = false)
      recordBone(BoneId.LOWER_LEG_R, rLlStartX, rLlStartY, rAnX, rAnY)
      val (rFtOffX, rFtOffY) = rotOffset(bx(BoneId.FOOT_R), by(BoneId.FOOT_R), -rLlA)
      val rFtStartX = rAnX + rFtOffX
      val rFtStartY = rAnY + rFtOffY
      val (rFtX, rFtY, _) = step(rFtStartX, rFtStartY, 90f + pose.footRDeg + br(BoneId.FOOT_R), dims.footLen * bs(BoneId.FOOT_R), upIsNegativeY = false)
      recordBone(BoneId.FOOT_R, rFtStartX, rFtStartY, rFtX, rFtY)
    } else {
      val baseHipX = when (bodyForm) {
        RigBodyForm.QUADRUPED -> -0.16f
        RigBodyForm.BIRD -> -0.05f
        RigBodyForm.INSECT -> -0.10f
        RigBodyForm.HUMAN -> 0f
      }
      val baseHipY = when (bodyForm) {
        RigBodyForm.QUADRUPED -> when (creatureSpecies) {
          CreatureSpecies.GIRAFFE -> -0.32f
          CreatureSpecies.RABBIT, CreatureSpecies.PUPPY, CreatureSpecies.KITTEN, CreatureSpecies.HEDGEHOG -> -0.19f
          else -> -0.26f
        }
        RigBodyForm.BIRD -> when (creatureSpecies) {
          CreatureSpecies.CRANE, CreatureSpecies.FLAMINGO, CreatureSpecies.OSTRICH -> -0.34f
          CreatureSpecies.PEACOCK, CreatureSpecies.SWAN -> -0.28f
          CreatureSpecies.DUCK, CreatureSpecies.PENGUIN -> -0.20f
          else -> -0.25f
        }
        RigBodyForm.INSECT -> -0.21f
        RigBodyForm.HUMAN -> -0.40f
      }
      val baseTorsoFromUp = when (bodyForm) {
        RigBodyForm.QUADRUPED -> 86f
        RigBodyForm.BIRD -> 34f
        RigBodyForm.INSECT -> 78f
        RigBodyForm.HUMAN -> 0f
      }
      val baseNeckFromUp = when (bodyForm) {
        RigBodyForm.QUADRUPED -> if (creatureSpecies == CreatureSpecies.GIRAFFE || creatureSpecies == CreatureSpecies.LLAMA) 28f else 58f
        RigBodyForm.BIRD -> if (
          creatureSpecies == CreatureSpecies.CRANE ||
          creatureSpecies == CreatureSpecies.FLAMINGO ||
          creatureSpecies == CreatureSpecies.OSTRICH ||
          creatureSpecies == CreatureSpecies.SWAN
        ) 26f else 48f
        RigBodyForm.INSECT -> 78f
        RigBodyForm.HUMAN -> 0f
      }
      val baseHeadFromUp = when (bodyForm) {
        RigBodyForm.QUADRUPED -> 96f
        RigBodyForm.BIRD -> 92f
        RigBodyForm.INSECT -> 96f
        RigBodyForm.HUMAN -> 0f
      }

      val hipLocalX = (baseHipX + pose.hipOffsetX) * h
      val hipLocalY = (baseHipY + pose.hipOffsetY) * h

      val torsoStartX = hipLocalX + bx(BoneId.TORSO)
      val torsoStartY = hipLocalY + by(BoneId.TORSO)
      val (shX, shY, torsoA) = step(
        torsoStartX, torsoStartY, baseTorsoFromUp + pose.torsoAngleDeg + br(BoneId.TORSO), dims.torsoLen * bs(BoneId.TORSO), upIsNegativeY = true,
      )
      recordBone(BoneId.TORSO, torsoStartX, torsoStartY, shX, shY)

      val (nkOffX, nkOffY) = rotOffset(bx(BoneId.NECK), by(BoneId.NECK), torsoA)
      val neckStartX = shX + nkOffX
      val neckStartY = shY + nkOffY
      val neckBaseAng = baseNeckFromUp + (torsoA - baseTorsoFromUp) * 0.45f + pose.neckAngleDeg + br(BoneId.NECK)
      val (nkX, nkY, neckA) = step(neckStartX, neckStartY, neckBaseAng, dims.neckLen * bs(BoneId.NECK), upIsNegativeY = true)
      recordBone(BoneId.NECK, neckStartX, neckStartY, nkX, nkY)

      val (hdOffX, hdOffY) = rotOffset(bx(BoneId.HEAD), by(BoneId.HEAD), neckA)
      val headStartX = nkX + hdOffX
      val headStartY = nkY + hdOffY
      val headBaseAng = baseHeadFromUp + (neckA - baseNeckFromUp) * 0.5f + pose.headAngleDeg + br(BoneId.HEAD)
      val (hdX, hdY, _) = step(headStartX, headStartY, headBaseAng, dims.headLen * bs(BoneId.HEAD), upIsNegativeY = true)
      recordBone(BoneId.HEAD, headStartX, headStartY, hdX, hdY)

      // Upper limbs: Front Legs (QUADRUPED), Feathered Wings (BIRD), Wings/Pincers (INSECT)
      val armAttachShiftX = when (bodyForm) {
        RigBodyForm.QUADRUPED -> -0.02f * h
        RigBodyForm.BIRD -> -0.055f * h
        RigBodyForm.INSECT -> -0.075f * h
        RigBodyForm.HUMAN -> 0f
      }
      val armAttachShiftY = when (bodyForm) {
        RigBodyForm.QUADRUPED -> 0.03f * h
        RigBodyForm.BIRD -> 0.06f * h
        RigBodyForm.INSECT -> 0.015f * h
        RigBodyForm.HUMAN -> 0f
      }

      val (lShOffX, lShOffY) = rotOffset(bx(BoneId.UPPER_ARM_L), by(BoneId.UPPER_ARM_L), torsoA)
      val lShX = shX + armAttachShiftX - 0.012f * h + lShOffX
      val lShY = shY + armAttachShiftY + lShOffY
      val (lElX, lElY, lUaA) = step(lShX, lShY, pose.upperArmLDeg + br(BoneId.UPPER_ARM_L), dims.uArmLen * bs(BoneId.UPPER_ARM_L), upIsNegativeY = false)
      recordBone(BoneId.UPPER_ARM_L, lShX, lShY, lElX, lElY)
      val (lLoOffX, lLoOffY) = rotOffset(bx(BoneId.LOWER_ARM_L), by(BoneId.LOWER_ARM_L), -lUaA)
      val lLoStartX = lElX + lLoOffX
      val lLoStartY = lElY + lLoOffY
      val (lWrX, lWrY, lLaA) = step(lLoStartX, lLoStartY, lUaA + pose.lowerArmLDeg + br(BoneId.LOWER_ARM_L), dims.lArmLen * bs(BoneId.LOWER_ARM_L), upIsNegativeY = false)
      recordBone(BoneId.LOWER_ARM_L, lLoStartX, lLoStartY, lWrX, lWrY)
      val (lHnOffX, lHnOffY) = rotOffset(bx(BoneId.HAND_L), by(BoneId.HAND_L), -lLaA)
      val lHnStartX = lWrX + lHnOffX
      val lHnStartY = lWrY + lHnOffY
      val (lHnX, lHnY, _) = step(lHnStartX, lHnStartY, lLaA + pose.handLDeg + br(BoneId.HAND_L), dims.handLen * bs(BoneId.HAND_L), upIsNegativeY = false)
      recordBone(BoneId.HAND_L, lHnStartX, lHnStartY, lHnX, lHnY)

      val (rShOffX, rShOffY) = rotOffset(bx(BoneId.UPPER_ARM_R), by(BoneId.UPPER_ARM_R), torsoA)
      val rShX = shX + armAttachShiftX + 0.008f * h + rShOffX
      val rShY = shY + armAttachShiftY + 0.005f * h + rShOffY
      val (rElX, rElY, rUaA) = step(rShX, rShY, pose.upperArmRDeg + br(BoneId.UPPER_ARM_R), dims.uArmLen * bs(BoneId.UPPER_ARM_R), upIsNegativeY = false)
      recordBone(BoneId.UPPER_ARM_R, rShX, rShY, rElX, rElY)
      val (rLoOffX, rLoOffY) = rotOffset(bx(BoneId.LOWER_ARM_R), by(BoneId.LOWER_ARM_R), -rUaA)
      val rLoStartX = rElX + rLoOffX
      val rLoStartY = rElY + rLoOffY
      val (rWrX, rWrY, rLaA) = step(rLoStartX, rLoStartY, rUaA + pose.lowerArmRDeg + br(BoneId.LOWER_ARM_R), dims.lArmLen * bs(BoneId.LOWER_ARM_R), upIsNegativeY = false)
      recordBone(BoneId.LOWER_ARM_R, rLoStartX, rLoStartY, rWrX, rWrY)
      val (rHnOffX, rHnOffY) = rotOffset(bx(BoneId.HAND_R), by(BoneId.HAND_R), -rLaA)
      val rHnStartX = rWrX + rHnOffX
      val rHnStartY = rWrY + rHnOffY
      val (rHnX, rHnY, _) = step(rHnStartX, rHnStartY, rLaA + pose.handRDeg + br(BoneId.HAND_R), dims.handLen * bs(BoneId.HAND_R), upIsNegativeY = false)
      recordBone(BoneId.HAND_R, rHnStartX, rHnStartY, rHnX, rHnY)

      // Lower limbs: Hind Legs (QUADRUPED), Bird Tarsus Legs (BIRD), Insect Scuttle Legs (INSECT)
      val legShiftX = when (bodyForm) {
        RigBodyForm.QUADRUPED -> 0.015f * h
        RigBodyForm.BIRD -> 0.035f * h
        RigBodyForm.INSECT -> 0.045f * h
        RigBodyForm.HUMAN -> 0f
      }
      val legShiftY = when (bodyForm) {
        RigBodyForm.QUADRUPED -> 0.025f * h
        RigBodyForm.BIRD -> 0.028f * h
        RigBodyForm.INSECT -> 0.018f * h
        RigBodyForm.HUMAN -> 0f
      }

      val lHipX = hipLocalX + legShiftX - 0.01f * h + bx(BoneId.UPPER_LEG_L)
      val lHipY = hipLocalY + legShiftY + by(BoneId.UPPER_LEG_L)
      val (lKnX, lKnY, lUlA) = step(lHipX, lHipY, pose.upperLegLDeg + br(BoneId.UPPER_LEG_L), dims.uLegLen * bs(BoneId.UPPER_LEG_L), upIsNegativeY = false)
      recordBone(BoneId.UPPER_LEG_L, lHipX, lHipY, lKnX, lKnY)
      val (lLlOffX, lLlOffY) = rotOffset(bx(BoneId.LOWER_LEG_L), by(BoneId.LOWER_LEG_L), -lUlA)
      val lLlStartX = lKnX + lLlOffX
      val lLlStartY = lKnY + lLlOffY
      val (lAnX, lAnY, lLlA) = step(lLlStartX, lLlStartY, lUlA + pose.lowerLegLDeg + br(BoneId.LOWER_LEG_L), dims.lLegLen * bs(BoneId.LOWER_LEG_L), upIsNegativeY = false)
      recordBone(BoneId.LOWER_LEG_L, lLlStartX, lLlStartY, lAnX, lAnY)
      val (lFtOffX, lFtOffY) = rotOffset(bx(BoneId.FOOT_L), by(BoneId.FOOT_L), -lLlA)
      val lFtStartX = lAnX + lFtOffX
      val lFtStartY = lAnY + lFtOffY
      val (lFtX, lFtY, _) = step(lFtStartX, lFtStartY, 90f + pose.footLDeg + br(BoneId.FOOT_L), dims.footLen * bs(BoneId.FOOT_L), upIsNegativeY = false)
      recordBone(BoneId.FOOT_L, lFtStartX, lFtStartY, lFtX, lFtY)

      val rHipX = hipLocalX + legShiftX + 0.01f * h + bx(BoneId.UPPER_LEG_R)
      val rHipY = hipLocalY + legShiftY + 0.004f * h + by(BoneId.UPPER_LEG_R)
      val (rKnX, rKnY, rUlA) = step(rHipX, rHipY, pose.upperLegRDeg + br(BoneId.UPPER_LEG_R), dims.uLegLen * bs(BoneId.UPPER_LEG_R), upIsNegativeY = false)
      recordBone(BoneId.UPPER_LEG_R, rHipX, rHipY, rKnX, rKnY)
      val (rLlOffX, rLlOffY) = rotOffset(bx(BoneId.LOWER_LEG_R), by(BoneId.LOWER_LEG_R), -rUlA)
      val rLlStartX = rKnX + rLlOffX
      val rLlStartY = rKnY + rLlOffY
      val (rAnX, rAnY, rLlA) = step(rLlStartX, rLlStartY, rUlA + pose.lowerLegRDeg + br(BoneId.LOWER_LEG_R), dims.lLegLen * bs(BoneId.LOWER_LEG_R), upIsNegativeY = false)
      recordBone(BoneId.LOWER_LEG_R, rLlStartX, rLlStartY, rAnX, rAnY)
      val (rFtOffX, rFtOffY) = rotOffset(bx(BoneId.FOOT_R), by(BoneId.FOOT_R), -rLlA)
      val rFtStartX = rAnX + rFtOffX
      val rFtStartY = rAnY + rFtOffY
      val (rFtX, rFtY, _) = step(rFtStartX, rFtStartY, 90f + pose.footRDeg + br(BoneId.FOOT_R), dims.footLen * bs(BoneId.FOOT_R), upIsNegativeY = false)
      recordBone(BoneId.FOOT_R, rFtStartX, rFtStartY, rFtX, rFtY)
    }

    val squashY = (1f + pose.hipOffsetY * 0.22f).coerceIn(0.92f, 1.07f)
    val secondaryPhaseRad = if (enableSecondarySway) (timeMs / 1000f) * 4.2f else 0f

    return EvaluatedRigWorld(
      bones = bones,
      expression = expression,
      mouthShape = mouthShape,
      isBlinking = isBlinking,
      flipX = flipX,
      flipY = flipY,
      squashY = squashY,
      secondaryPhaseRad = secondaryPhaseRad,
      isFrontView = isFrontView,
      isSeatedPalthi = isSeatedPalthi,
    )
  }

  fun applyBoneDragIK(
    currentPose: SkeletonPose,
    draggedBone: BoneId,
    targetStageDeltaX: Float,
    targetStageDeltaY: Float,
    charHeightPx: Float,
    flipX: Boolean,
    rigWorld: EvaluatedRigWorld,
    bodyForm: RigBodyForm = RigBodyForm.HUMAN,
    creatureSpecies: CreatureSpecies = CreatureSpecies.NONE,
    bodyBuild: BodyBuild = BodyBuild.STANDARD,
  ): SkeletonPose {
    val bone = rigWorld.bones[draggedBone] ?: return currentPose
    val newEndX = bone.endX + targetStageDeltaX
    val newEndY = bone.endY + targetStageDeltaY
    val h = charHeightPx.coerceAtLeast(40f)
    val sx = if (flipX) -1f else 1f
    val dims = creatureSegmentLengths(bodyForm, creatureSpecies, h, bodyBuild)
    val torsoInfluence = if (bodyForm == RigBodyForm.HUMAN) currentPose.torsoAngleDeg * 0.35f else 0f
    val isHuman = bodyForm == RigBodyForm.HUMAN
    val isFront = rigWorld.isFrontView

    val elbowMin = if (isHuman && !isFront) -12f else -145f
    val elbowMax = if (isHuman) 142f else 145f
    val kneeMin = if (isHuman) -138f else -135f
    val kneeMax = if (isHuman && !isFront) -2f else 135f

    return when (draggedBone) {
      BoneId.TORSO -> currentPose.copy(
        hipOffsetX = (currentPose.hipOffsetX + (targetStageDeltaX * sx) / h).coerceIn(-0.35f, 0.35f),
        hipOffsetY = (currentPose.hipOffsetY + targetStageDeltaY / h).coerceIn(-0.35f, 0.35f),
      )
      BoneId.HEAD, BoneId.NECK -> {
        val ang = atan2((newEndX - bone.startX) * sx, -(newEndY - bone.startY)) * (180f / PI.toFloat())
        val baseHead = when (bodyForm) {
          RigBodyForm.QUADRUPED -> 96f
          RigBodyForm.BIRD -> 92f
          RigBodyForm.INSECT -> 96f
          RigBodyForm.HUMAN -> currentPose.torsoAngleDeg
        }
        val lim = if (isHuman) 45f else 65f
        currentPose.copy(headAngleDeg = (ang - baseHead).coerceIn(-lim, lim))
      }
      BoneId.HAND_R -> {
        val sh = rigWorld.bones[BoneId.UPPER_ARM_R] ?: return currentPose
        val (uA, lA) = solveTwoBoneIK(
          sh.startX, sh.startY, newEndX, newEndY,
          dims.uArmLen, dims.lArmLen + dims.handLen * 0.5f, -sx,
        )
        currentPose.copy(
          upperArmRDeg = (uA * sx - torsoInfluence).coerceIn(-155f, 165f),
          lowerArmRDeg = (lA * sx).coerceIn(elbowMin, elbowMax),
        )
      }
      BoneId.HAND_L -> {
        val sh = rigWorld.bones[BoneId.UPPER_ARM_L] ?: return currentPose
        val (uA, lA) = solveTwoBoneIK(
          sh.startX, sh.startY, newEndX, newEndY,
          dims.uArmLen, dims.lArmLen + dims.handLen * 0.5f, if (isFront) sx else -sx,
        )
        currentPose.copy(
          upperArmLDeg = (uA * sx - torsoInfluence).coerceIn(-165f, 155f),
          lowerArmLDeg = (lA * sx).coerceIn(elbowMin, elbowMax),
        )
      }
      BoneId.FOOT_R -> {
        val hip = rigWorld.bones[BoneId.UPPER_LEG_R] ?: return currentPose
        val (uA, lA) = solveTwoBoneIK(
          hip.startX, hip.startY, newEndX, newEndY,
          dims.uLegLen, dims.lLegLen, sx,
        )
        currentPose.copy(
          upperLegRDeg = (uA * sx).coerceIn(-95f, 118f),
          lowerLegRDeg = (lA * sx).coerceIn(kneeMin, kneeMax),
        )
      }
      BoneId.FOOT_L -> {
        val hip = rigWorld.bones[BoneId.UPPER_LEG_L] ?: return currentPose
        val (uA, lA) = solveTwoBoneIK(
          hip.startX, hip.startY, newEndX, newEndY,
          dims.uLegLen, dims.lLegLen, sx,
        )
        currentPose.copy(
          upperLegLDeg = (uA * sx).coerceIn(-95f, 118f),
          lowerLegLDeg = (lA * sx).coerceIn(kneeMin, kneeMax),
        )
      }
      BoneId.UPPER_ARM_R, BoneId.LOWER_ARM_R,
      BoneId.UPPER_ARM_L, BoneId.LOWER_ARM_L,
      BoneId.UPPER_LEG_R, BoneId.LOWER_LEG_R,
      BoneId.UPPER_LEG_L, BoneId.LOWER_LEG_L -> {
        val ang = atan2((newEndX - bone.startX) * sx, newEndY - bone.startY) * (180f / PI.toFloat())
        when (draggedBone) {
          BoneId.UPPER_ARM_R -> currentPose.copy(upperArmRDeg = ang.coerceIn(-155f, 165f))
          BoneId.LOWER_ARM_R -> currentPose.copy(lowerArmRDeg = (ang - currentPose.upperArmRDeg).coerceIn(elbowMin, elbowMax))
          BoneId.UPPER_ARM_L -> currentPose.copy(upperArmLDeg = ang.coerceIn(-155f, 165f))
          BoneId.LOWER_ARM_L -> currentPose.copy(lowerArmLDeg = (ang - currentPose.upperArmLDeg).coerceIn(elbowMin, elbowMax))
          BoneId.UPPER_LEG_R -> currentPose.copy(upperLegRDeg = ang.coerceIn(-95f, 118f))
          BoneId.LOWER_LEG_R -> currentPose.copy(lowerLegRDeg = (ang - currentPose.upperLegRDeg).coerceIn(kneeMin, kneeMax))
          BoneId.UPPER_LEG_L -> currentPose.copy(upperLegLDeg = ang.coerceIn(-95f, 118f))
          BoneId.LOWER_LEG_L -> currentPose.copy(lowerLegLDeg = (ang - currentPose.upperLegLDeg).coerceIn(kneeMin, kneeMax))
          else -> currentPose
        }
      }
    }
  }
}
