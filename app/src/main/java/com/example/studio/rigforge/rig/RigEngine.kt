package com.example.studio.rigforge.rig
import androidx.compose.ui.geometry.Offset
import com.example.studio.rigforge.model.BoneId
import com.example.studio.rigforge.model.CustomBoneConfig
import com.example.studio.rigforge.model.PartConfig
import com.example.studio.rigforge.model.PartSlot
import com.example.studio.rigforge.model.PreviewAnim
import com.example.studio.rigforge.model.StudioCategory
import com.example.studio.rigforge.model.ViewRigData
import com.example.studio.rigforge.model.ViewSide
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class BoneRestSpec(
    val attachXNorm: Float,
    val attachYNorm: Float,
    val lengthNorm: Float,
    val restAngleDeg: Float = 0f,
    val pointsUp: Boolean = false,
    /** When true, this bone's start point stays locked directly to parent.end (never detaches). */
    val attachToParentEnd: Boolean = false,
    /** When true (and not tip-attached), attachment offset scales proportionally with parent.scale. */
    val scaleAttachWithParent: Boolean = false,
    /** When false, bone stays anchored to parent.end but inherits grandparent orientation (used for shoulder/hip connectors). */
    val inheritParentRotation: Boolean = true,
)

data class WorldBoneTransform(
    val boneId: BoneId,
    val origin: Offset,
    val end: Offset,
    /** Total world frame rotation in degrees relative to rest pose (for rotating child local offsets). */
    val worldFrameAngleDeg: Float,
    /** Parent's world frame rotation in degrees (used to map screen drag deltas back into parent local space). */
    val parentFrameAngleDeg: Float,
    /** Cumulative bone rotation including rest orientation so limbs draw properly. */
    val visualAngleDeg: Float,
    val scale: Float,
    val lengthPx: Float,
)

data class WorldCustomBoneTransform(
    val config: CustomBoneConfig,
    val origin: Offset,
    val end: Offset,
    val worldFrameAngleDeg: Float,
    val parentFrameAngleDeg: Float,
    val swayDeg: Float,
    val lengthPx: Float,
)

data class AnimPose(
    val rootBobYNorm: Float = 0f,
    val rootShiftXNorm: Float = 0f,
    val boneDeltaDeg: Map<BoneId, Float> = emptyMap(),
    val talkMouthOpen: Float = 0f,
    val blinkAmount: Float = 0f,
    val eyeGazeX: Float = 0f,
)

data class PartDrawMetrics(
    val anchorPos: Offset,
    val alignAngleDeg: Float,
    val shiftX: Float,
    val shiftY: Float,
    val drawW: Float,
    val drawH: Float,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val anchorCy: Float,
    val pivotPx: Offset,
    val totalRotationDeg: Float,
    val flipX: Boolean,
)

data class SolvedRig(
    val rigHeightPx: Float,
    val bones: Map<BoneId, WorldBoneTransform>,
    val customBones: List<WorldCustomBoneTransform>,
    val animPose: AnimPose,
) {
    /** Transforms a part PNG's local offset (offsetNorm * h * 0.45) inside its bone/anchor frame into world canvas coordinates. */
    fun projectPartOrigin(part: PartConfig): Offset {
        val anchorAndAngle = RigEngine.partAnchorAndAlignAngle(part.slot, this) ?: return Offset.Zero
        val (anchor, alignAngle) = anchorAndAngle
        val bone = bones[part.slot.attachedBone]
        val len = bone?.lengthPx ?: 0f
        val cy = RigEngine.localAnchorCyForSlot(part.slot, len)
        val localOffset = Offset(
            x = part.offsetXNorm * rigHeightPx * RigEngine.OFFSET_NORM_SCALE,
            y = part.offsetYNorm * rigHeightPx * RigEngine.OFFSET_NORM_SCALE + cy,
        )
        return anchor + RigMath.rotate(localOffset, alignAngle)
    }

    fun boneFrameAngle(boneId: BoneId): Float = bones[boneId]?.worldFrameAngleDeg ?: 0f
}

object RigMath {
    fun rotate(v: Offset, angleDeg: Float): Offset {
        if (angleDeg == 0f) return v
        val rad = angleDeg * (PI / 180.0)
        val c = cos(rad).toFloat()
        val s = sin(rad).toFloat()
        return Offset(
            x = v.x * c - v.y * s,
            y = v.x * s + v.y * c,
        )
    }

    fun inverseRotate(v: Offset, angleDeg: Float): Offset = rotate(v, -angleDeg)

    fun distanceToSegment(p: Offset, a: Offset, b: Offset): Float {
        val ab = b - a
        val lenSq = ab.x * ab.x + ab.y * ab.y
        if (lenSq <= 0.0001f) return (p - a).getDistance()
        val t = (((p.x - a.x) * ab.x + (p.y - a.y) * ab.y) / lenSq).coerceIn(0f, 1f)
        val proj = Offset(a.x + t * ab.x, a.y + t * ab.y)
        return (p - proj).getDistance()
    }

    /** Returns the angle in degrees needed to rotate baseDir ((0,-1) if pointsUp else (0,1)) to match localVec. */
    fun angleFromLocalVector(localVec: Offset, pointsUp: Boolean): Float {
        val rad = if (pointsUp) {
            kotlin.math.atan2(localVec.x.toDouble(), -localVec.y.toDouble())
        } else {
            kotlin.math.atan2(-localVec.x.toDouble(), localVec.y.toDouble())
        }
        return normalizeDegrees(Math.toDegrees(rad).toFloat())
    }

    fun normalizeDegrees(deg: Float): Float {
        var d = deg % 360f
        if (d > 180f) d -= 360f
        if (d < -180f) d += 360f
        return d
    }
}

object RigEngine {
    /**
     * Exact rest skeleton specs normalized by rig height.
     * Each child's (attachXNorm, attachYNorm) is in the parent bone's local coordinate frame!
     * Positive Y goes down; negative Y goes up.
     */
    fun getRestSpecs(category: StudioCategory, viewSide: ViewSide): Map<BoneId, BoneRestSpec> {
        return when (category) {
            StudioCategory.HUMAN -> if (viewSide == ViewSide.FRONT) humanFrontSpecs() else humanSideSpecs()
            StudioCategory.ANIMAL -> if (viewSide == ViewSide.FRONT) animalFrontSpecs() else animalSideSpecs()
            StudioCategory.BIRD -> if (viewSide == ViewSide.FRONT) birdFrontSpecs() else birdSideSpecs()
            StudioCategory.VEHICLE -> humanSideSpecs()
        }
    }

    const val OFFSET_NORM_SCALE = 0.45f
    const val MIN_PART_SCALE = 0.15f
    const val MAX_PART_SCALE = 12.0f
    const val MIN_BMP_ASPECT = 0.20f
    const val MAX_BMP_ASPECT = 4.0f

    // Exact Human bone lengths as fractions of total character height `h`
    const val TORSO_LEN_NORM = 0.255f
    const val NECK_LEN_NORM = 0.038f
    const val HEAD_LEN_NORM = 0.245f
    const val UPPER_ARM_LEN_NORM = 0.132f
    const val LOWER_ARM_LEN_NORM = 0.122f
    const val HAND_LEN_NORM = 0.055f
    const val LEG_HIP_Y_OFFSET_NORM = 0.01f
    const val UPPER_LEG_LEN_NORM = 0.155f
    const val LOWER_LEG_LEN_NORM = 0.155f
    const val FOOT_LEN_NORM = 0.060f

    private fun humanSideSpecs(): Map<BoneId, BoneRestSpec> = mapOf(
        BoneId.ROOT to BoneRestSpec(0f, 0f, 0.06f, 0f, pointsUp = true),
        BoneId.TORSO to BoneRestSpec(0f, 0f, TORSO_LEN_NORM, 0f, pointsUp = true),
        BoneId.NECK to BoneRestSpec(0f, -TORSO_LEN_NORM, NECK_LEN_NORM, 0f, pointsUp = true, attachToParentEnd = true),
        BoneId.HEAD to BoneRestSpec(0f, -NECK_LEN_NORM, HEAD_LEN_NORM, 0f, pointsUp = true, attachToParentEnd = true),
        BoneId.CLAVICLE_L to BoneRestSpec(0f, -TORSO_LEN_NORM, 0.068f, 80f, pointsUp = false, attachToParentEnd = true),
        BoneId.UPPER_ARM_L to BoneRestSpec(0f, 0f, UPPER_ARM_LEN_NORM, 12f, attachToParentEnd = true, inheritParentRotation = false),
        BoneId.LOWER_ARM_L to BoneRestSpec(0f, UPPER_ARM_LEN_NORM, LOWER_ARM_LEN_NORM, -8f, attachToParentEnd = true),
        BoneId.HAND_L to BoneRestSpec(0f, LOWER_ARM_LEN_NORM, HAND_LEN_NORM, -2f, attachToParentEnd = true),
        BoneId.CLAVICLE_R to BoneRestSpec(0f, -TORSO_LEN_NORM, 0.068f, -80f, pointsUp = false, attachToParentEnd = true),
        BoneId.UPPER_ARM_R to BoneRestSpec(0f, 0f, UPPER_ARM_LEN_NORM, -10f, attachToParentEnd = true, inheritParentRotation = false),
        BoneId.LOWER_ARM_R to BoneRestSpec(0f, UPPER_ARM_LEN_NORM, LOWER_ARM_LEN_NORM, 6f, attachToParentEnd = true),
        BoneId.HAND_R to BoneRestSpec(0f, LOWER_ARM_LEN_NORM, HAND_LEN_NORM, 2f, attachToParentEnd = true),
        BoneId.HIP_L to BoneRestSpec(0f, LEG_HIP_Y_OFFSET_NORM, 0.052f, 88f, pointsUp = false),
        BoneId.UPPER_LEG_L to BoneRestSpec(0f, 0f, UPPER_LEG_LEN_NORM, 2f, attachToParentEnd = true, inheritParentRotation = false),
        BoneId.LOWER_LEG_L to BoneRestSpec(0f, UPPER_LEG_LEN_NORM, LOWER_LEG_LEN_NORM, -1f, attachToParentEnd = true),
        BoneId.FOOT_L to BoneRestSpec(0f, LOWER_LEG_LEN_NORM, FOOT_LEN_NORM, -90f, attachToParentEnd = true),
        BoneId.HIP_R to BoneRestSpec(0f, LEG_HIP_Y_OFFSET_NORM, 0.052f, -88f, pointsUp = false),
        BoneId.UPPER_LEG_R to BoneRestSpec(0f, 0f, UPPER_LEG_LEN_NORM, -2f, attachToParentEnd = true, inheritParentRotation = false),
        BoneId.LOWER_LEG_R to BoneRestSpec(0f, UPPER_LEG_LEN_NORM, LOWER_LEG_LEN_NORM, 1f, attachToParentEnd = true),
        BoneId.FOOT_R to BoneRestSpec(0f, LOWER_LEG_LEN_NORM, FOOT_LEN_NORM, -90f, attachToParentEnd = true),
    )

    private fun humanFrontSpecs(): Map<BoneId, BoneRestSpec> = mapOf(
        BoneId.ROOT to BoneRestSpec(0f, 0f, 0.06f, 0f, pointsUp = true),
        BoneId.TORSO to BoneRestSpec(0f, 0f, TORSO_LEN_NORM, 0f, pointsUp = true),
        BoneId.NECK to BoneRestSpec(0f, -TORSO_LEN_NORM, NECK_LEN_NORM, 0f, pointsUp = true, attachToParentEnd = true),
        BoneId.HEAD to BoneRestSpec(0f, -NECK_LEN_NORM, HEAD_LEN_NORM, 0f, pointsUp = true, attachToParentEnd = true),
        BoneId.CLAVICLE_L to BoneRestSpec(0f, -TORSO_LEN_NORM, 0.112f, 84f, pointsUp = false, attachToParentEnd = true),
        BoneId.UPPER_ARM_L to BoneRestSpec(0f, 0f, UPPER_ARM_LEN_NORM, 12f, attachToParentEnd = true, inheritParentRotation = false),
        BoneId.LOWER_ARM_L to BoneRestSpec(0f, UPPER_ARM_LEN_NORM, LOWER_ARM_LEN_NORM, -4f, attachToParentEnd = true),
        BoneId.HAND_L to BoneRestSpec(0f, LOWER_ARM_LEN_NORM, HAND_LEN_NORM, 0f, attachToParentEnd = true),
        BoneId.CLAVICLE_R to BoneRestSpec(0f, -TORSO_LEN_NORM, 0.112f, -84f, pointsUp = false, attachToParentEnd = true),
        BoneId.UPPER_ARM_R to BoneRestSpec(0f, 0f, UPPER_ARM_LEN_NORM, -12f, attachToParentEnd = true, inheritParentRotation = false),
        BoneId.LOWER_ARM_R to BoneRestSpec(0f, UPPER_ARM_LEN_NORM, LOWER_ARM_LEN_NORM, 4f, attachToParentEnd = true),
        BoneId.HAND_R to BoneRestSpec(0f, LOWER_ARM_LEN_NORM, HAND_LEN_NORM, 0f, attachToParentEnd = true),
        BoneId.HIP_L to BoneRestSpec(0f, LEG_HIP_Y_OFFSET_NORM, 0.06f, 88f, pointsUp = false),
        BoneId.UPPER_LEG_L to BoneRestSpec(0f, 0f, UPPER_LEG_LEN_NORM, 3f, attachToParentEnd = true, inheritParentRotation = false),
        BoneId.LOWER_LEG_L to BoneRestSpec(0f, UPPER_LEG_LEN_NORM, LOWER_LEG_LEN_NORM, 0f, attachToParentEnd = true),
        BoneId.FOOT_L to BoneRestSpec(0f, LOWER_LEG_LEN_NORM, FOOT_LEN_NORM, 25f, attachToParentEnd = true),
        BoneId.HIP_R to BoneRestSpec(0f, LEG_HIP_Y_OFFSET_NORM, 0.06f, -88f, pointsUp = false),
        BoneId.UPPER_LEG_R to BoneRestSpec(0f, 0f, UPPER_LEG_LEN_NORM, -3f, attachToParentEnd = true, inheritParentRotation = false),
        BoneId.LOWER_LEG_R to BoneRestSpec(0f, UPPER_LEG_LEN_NORM, LOWER_LEG_LEN_NORM, 0f, attachToParentEnd = true),
        BoneId.FOOT_R to BoneRestSpec(0f, LOWER_LEG_LEN_NORM, FOOT_LEN_NORM, -25f, attachToParentEnd = true),
    )

    private fun animalSideSpecs(): Map<BoneId, BoneRestSpec> = mapOf(
        BoneId.ROOT to BoneRestSpec(0f, 0f, 0.08f, 0f, pointsUp = true),
        BoneId.TORSO to BoneRestSpec(0f, -0.04f, 0.22f, 68f, pointsUp = true),
        BoneId.NECK to BoneRestSpec(0f, 0f, 0.11f, -32f, pointsUp = true, attachToParentEnd = true),
        BoneId.HEAD to BoneRestSpec(0f, 0f, 0.13f, -36f, pointsUp = true, attachToParentEnd = true),
        BoneId.CLAVICLE_L to BoneRestSpec(0f, 0f, 0.075f, -35f, pointsUp = false, attachToParentEnd = true),
        BoneId.UPPER_ARM_L to BoneRestSpec(0f, 0f, 0.12f, 6f, attachToParentEnd = true, inheritParentRotation = false),
        BoneId.LOWER_ARM_L to BoneRestSpec(0f, 0.12f, 0.12f, -4f, attachToParentEnd = true),
        BoneId.HAND_L to BoneRestSpec(0f, 0.12f, 0.04f, -80f, attachToParentEnd = true),
        BoneId.CLAVICLE_R to BoneRestSpec(0f, 0f, 0.06f, -55f, pointsUp = false, attachToParentEnd = true),
        BoneId.UPPER_ARM_R to BoneRestSpec(0f, 0f, 0.12f, -6f, attachToParentEnd = true, inheritParentRotation = false),
        BoneId.LOWER_ARM_R to BoneRestSpec(0f, 0.12f, 0.12f, 6f, attachToParentEnd = true),
        BoneId.HAND_R to BoneRestSpec(0f, 0.12f, 0.04f, -80f, attachToParentEnd = true),
        BoneId.HIP_L to BoneRestSpec(0f, 0f, 0.08f, 75f, pointsUp = false),
        BoneId.UPPER_LEG_L to BoneRestSpec(0f, 0f, 0.125f, 8f, attachToParentEnd = true, inheritParentRotation = false),
        BoneId.LOWER_LEG_L to BoneRestSpec(0f, 0.125f, 0.12f, -10f, attachToParentEnd = true),
        BoneId.FOOT_L to BoneRestSpec(0f, 0.12f, 0.04f, -80f, attachToParentEnd = true),
        BoneId.HIP_R to BoneRestSpec(0f, 0f, 0.055f, 70f, pointsUp = false),
        BoneId.UPPER_LEG_R to BoneRestSpec(0f, 0f, 0.125f, -6f, attachToParentEnd = true, inheritParentRotation = false),
        BoneId.LOWER_LEG_R to BoneRestSpec(0f, 0.125f, 0.12f, 6f, attachToParentEnd = true),
        BoneId.FOOT_R to BoneRestSpec(0f, 0.12f, 0.04f, -80f, attachToParentEnd = true),
    )

    private fun animalFrontSpecs(): Map<BoneId, BoneRestSpec> = animalSideSpecs()

    private fun birdSideSpecs(): Map<BoneId, BoneRestSpec> = mapOf(
        BoneId.ROOT to BoneRestSpec(0f, 0f, 0.06f, 0f, pointsUp = true),
        BoneId.TORSO to BoneRestSpec(0f, -0.03f, 0.20f, 20f, pointsUp = true),
        BoneId.NECK to BoneRestSpec(0f, 0f, 0.06f, -10f, pointsUp = true, attachToParentEnd = true),
        BoneId.HEAD to BoneRestSpec(0f, 0f, 0.12f, -10f, pointsUp = true, attachToParentEnd = true),
        BoneId.CLAVICLE_L to BoneRestSpec(0f, 0f, 0.06f, 20f, pointsUp = false, attachToParentEnd = true),
        BoneId.UPPER_ARM_L to BoneRestSpec(0f, 0f, 0.13f, 26f, attachToParentEnd = true, inheritParentRotation = false),
        BoneId.LOWER_ARM_L to BoneRestSpec(0f, 0.13f, 0.10f, 18f, attachToParentEnd = true),
        BoneId.HAND_L to BoneRestSpec(0f, 0.10f, 0.06f, 12f, attachToParentEnd = true),
        BoneId.CLAVICLE_R to BoneRestSpec(0f, 0f, 0.06f, -12f, pointsUp = false, attachToParentEnd = true),
        BoneId.UPPER_ARM_R to BoneRestSpec(0f, 0f, 0.13f, 22f, attachToParentEnd = true, inheritParentRotation = false),
        BoneId.LOWER_ARM_R to BoneRestSpec(0f, 0.13f, 0.10f, 18f, attachToParentEnd = true),
        BoneId.HAND_R to BoneRestSpec(0f, 0.10f, 0.06f, 12f, attachToParentEnd = true),
        BoneId.HIP_L to BoneRestSpec(0f, 0f, 0.03f, 65f, pointsUp = false),
        BoneId.UPPER_LEG_L to BoneRestSpec(0f, 0f, 0.10f, -10f, attachToParentEnd = true, inheritParentRotation = false),
        BoneId.LOWER_LEG_L to BoneRestSpec(0f, 0.10f, 0.10f, 18f, attachToParentEnd = true),
        BoneId.FOOT_L to BoneRestSpec(0f, 0.10f, 0.055f, -86f, attachToParentEnd = true),
        BoneId.HIP_R to BoneRestSpec(0f, 0f, 0.03f, -65f, pointsUp = false),
        BoneId.UPPER_LEG_R to BoneRestSpec(0f, 0f, 0.10f, 6f, attachToParentEnd = true, inheritParentRotation = false),
        BoneId.LOWER_LEG_R to BoneRestSpec(0f, 0.10f, 0.10f, 12f, attachToParentEnd = true),
        BoneId.FOOT_R to BoneRestSpec(0f, 0.10f, 0.055f, -86f, attachToParentEnd = true),
    )

    private fun birdFrontSpecs(): Map<BoneId, BoneRestSpec> = birdSideSpecs()

    fun evaluateAnimationPose(
        anim: PreviewAnim,
        timeSec: Float,
        category: StudioCategory,
        isFront: Boolean,
    ): AnimPose {
        val w = timeSec * 2f * PI.toFloat()
        val blinkPeriod = if (anim == PreviewAnim.TALK) 2.1f else 3.8f
        val blinkPhase = timeSec % blinkPeriod
        val blink = when {
            blinkPhase < 0.09f -> blinkPhase / 0.09f
            blinkPhase < 0.20f -> 1f - (blinkPhase - 0.09f) / 0.11f
            else -> 0f
        }.coerceIn(0f, 1f)
        return when (anim) {
            PreviewAnim.IDLE -> {
                val breathe = sin(w * 0.45f)
                val wingFlap = if (category == StudioCategory.BIRD) sin(w * 0.7f) * 8f else 0f
                AnimPose(
                    rootBobYNorm = breathe * 0.005f,
                    boneDeltaDeg = mapOf(
                        BoneId.TORSO to breathe * 1.4f,
                        BoneId.HEAD to -breathe * 1.8f,
                        BoneId.UPPER_ARM_L to breathe * 2.2f + wingFlap,
                        BoneId.UPPER_ARM_R to -breathe * 2.2f - wingFlap,
                    ),
                    blinkAmount = blink,
                )
            }

            PreviewAnim.WALK -> {
                val cyc = sin(w * 0.95f)
                val cyc2 = cos(w * 0.95f)
                val swing = if (isFront) 14f else 28f
                val armSwing = if (isFront) 10f else 24f
                AnimPose(
                    rootBobYNorm = -kotlin.math.abs(cyc) * 0.018f,
                    boneDeltaDeg = mapOf(
                        BoneId.TORSO to cyc2 * 3f + if (isFront) 0f else 4f,
                        BoneId.HEAD to -cyc2 * 2f,
                        BoneId.UPPER_LEG_L to cyc * swing,
                        BoneId.LOWER_LEG_L to (-cyc.coerceAtMost(0f)) * 28f,
                        BoneId.UPPER_LEG_R to -cyc * swing,
                        BoneId.LOWER_LEG_R to (cyc.coerceAtLeast(0f)) * 28f,
                        BoneId.UPPER_ARM_L to -cyc * armSwing,
                        BoneId.LOWER_ARM_L to (-12f - cyc * 10f),
                        BoneId.UPPER_ARM_R to cyc * armSwing,
                        BoneId.LOWER_ARM_R to (-12f + cyc * 10f),
                    ),
                    blinkAmount = blink,
                )
            }

            PreviewAnim.RUN -> {
                val cyc = sin(w * 1.65f)
                val swing = if (isFront) 20f else 44f
                val wingFlap = if (category == StudioCategory.BIRD) sin(w * 2.4f) * 42f else 0f
                AnimPose(
                    rootBobYNorm = -kotlin.math.abs(cyc) * 0.036f,
                    boneDeltaDeg = mapOf(
                        BoneId.TORSO to if (isFront) cyc * 5f else 14f + cyc * 4f,
                        BoneId.HEAD to if (isFront) 0f else -8f,
                        BoneId.UPPER_LEG_L to cyc * swing,
                        BoneId.LOWER_LEG_L to (22f + (-cyc).coerceAtLeast(0f) * 46f),
                        BoneId.UPPER_LEG_R to -cyc * swing,
                        BoneId.LOWER_LEG_R to (22f + cyc.coerceAtLeast(0f) * 46f),
                        BoneId.UPPER_ARM_L to -cyc * 46f + wingFlap,
                        BoneId.LOWER_ARM_L to -42f,
                        BoneId.UPPER_ARM_R to cyc * 46f - wingFlap,
                        BoneId.LOWER_ARM_R to -42f,
                    ),
                    blinkAmount = blink,
                )
            }

            PreviewAnim.SIT -> {
                val breathe = sin(w * 0.4f)
                AnimPose(
                    rootBobYNorm = 0.14f + breathe * 0.004f,
                    boneDeltaDeg = mapOf(
                        BoneId.TORSO to breathe * 1.6f + 3f,
                        BoneId.HEAD to -breathe * 1.5f,
                        BoneId.UPPER_LEG_L to if (isFront) -18f else -82f,
                        BoneId.LOWER_LEG_L to if (isFront) 22f else 84f,
                        BoneId.UPPER_LEG_R to if (isFront) 18f else -78f,
                        BoneId.LOWER_LEG_R to if (isFront) -22f else 80f,
                        BoneId.UPPER_ARM_L to -18f,
                        BoneId.LOWER_ARM_L to -32f,
                        BoneId.UPPER_ARM_R to -18f,
                        BoneId.LOWER_ARM_R to -32f,
                    ),
                    blinkAmount = blink,
                )
            }

            PreviewAnim.WAVE -> {
                val wave = sin(w * 1.7f)
                val breathe = sin(w * 0.45f)
                AnimPose(
                    rootBobYNorm = breathe * 0.005f,
                    boneDeltaDeg = mapOf(
                        BoneId.TORSO to -3f + breathe * 1.5f,
                        BoneId.HEAD to 4f + wave * 3f,
                        BoneId.UPPER_ARM_R to if (isFront) -132f + wave * 14f else -128f + wave * 16f,
                        BoneId.LOWER_ARM_R to if (isFront) -26f + wave * 28f else -24f + wave * 30f,
                        BoneId.HAND_R to wave * 22f,
                        BoneId.UPPER_ARM_L to 8f,
                        BoneId.LOWER_ARM_L to -10f,
                    ),
                    blinkAmount = blink,
                )
            }

            PreviewAnim.TALK -> {
                val mouth = (kotlin.math.abs(sin(w * 2.1f)) * 0.65f + kotlin.math.abs(sin(w * 3.5f)) * 0.35f).coerceIn(0f, 1f)
                val gesture = sin(w * 0.9f)
                val gaze = (sin(w * 0.65f) * 0.6f + sin(w * 1.25f) * 0.4f).coerceIn(-1f, 1f)
                AnimPose(
                    rootBobYNorm = sin(w * 0.45f) * 0.004f,
                    boneDeltaDeg = mapOf(
                        BoneId.TORSO to gesture * 2f,
                        BoneId.HEAD to sin(w * 1.15f) * 4.5f,
                        BoneId.UPPER_ARM_R to -36f + gesture * 12f,
                        BoneId.LOWER_ARM_R to -42f + cos(w * 1.4f) * 18f,
                        BoneId.UPPER_ARM_L to -14f - gesture * 8f,
                        BoneId.LOWER_ARM_L to -26f,
                    ),
                    talkMouthOpen = mouth,
                    blinkAmount = blink,
                    eyeGazeX = gaze,
                )
            }

            PreviewAnim.DANCE -> {
                val beat = sin(w * 1.35f)
                val bounce = kotlin.math.abs(sin(w * 1.35f))
                AnimPose(
                    rootBobYNorm = -bounce * 0.032f,
                    rootShiftXNorm = beat * 0.025f,
                    boneDeltaDeg = mapOf(
                        BoneId.TORSO to beat * 11f,
                        BoneId.HEAD to -beat * 12f,
                        BoneId.UPPER_ARM_L to -92f + beat * 42f,
                        BoneId.LOWER_ARM_L to -44f - beat * 28f,
                        BoneId.UPPER_ARM_R to -92f - beat * 42f,
                        BoneId.LOWER_ARM_R to -44f + beat * 28f,
                        BoneId.UPPER_LEG_L to beat * 18f,
                        BoneId.LOWER_LEG_L to bounce * 22f,
                        BoneId.UPPER_LEG_R to -beat * 18f,
                        BoneId.LOWER_LEG_R to bounce * 22f,
                    ),
                    blinkAmount = blink,
                )
            }
        }
    }

    /**
     * Solves the complete joint-locked hierarchical rig.
     * Used identically by Live Preview, hit-testing, and export verification.
     */
    fun solveRig(
        viewRig: ViewRigData,
        category: StudioCategory,
        viewSide: ViewSide,
        anchorOrigin: Offset,
        rigHeightPx: Float,
        anim: PreviewAnim,
        timeSec: Float,
        applyAnimation: Boolean = true,
    ): SolvedRig {
        val specs = getRestSpecs(category, viewSide)
        val pose = if (applyAnimation) {
            evaluateAnimationPose(anim, timeSec, category, viewSide == ViewSide.FRONT)
        } else {
            AnimPose()
        }

        val solved = LinkedHashMap<BoneId, WorldBoneTransform>(BoneId.entries.size)

        // BoneId.entries is ordered parent-before-child.
        for (boneId in BoneId.entries) {
            val spec = specs[boneId] ?: BoneRestSpec(0f, 0f, 0.1f)
            val userOffsetX = viewRig.boneXOffsets[boneId] ?: 0f
            val userOffsetY = viewRig.boneYOffsets[boneId] ?: 0f
            val userScale = (viewRig.boneScales[boneId] ?: 1.0f).coerceIn(
                ViewRigData.MIN_BONE_SCALE,
                ViewRigData.MAX_BONE_SCALE,
            )
            val userRotDeg = viewRig.boneRotations[boneId] ?: 0f
            val animRotDeg = pose.boneDeltaDeg[boneId] ?: 0f

            val parentTransform = boneId.parent?.let { solved[it] }
            val parentFrameAngle = parentTransform?.worldFrameAngleDeg ?: 0f
            val origin = when {
                parentTransform == null -> {
                    anchorOrigin + Offset(
                        x = (userOffsetX + pose.rootShiftXNorm) * rigHeightPx,
                        y = (userOffsetY + pose.rootBobYNorm) * rigHeightPx,
                    )
                }
                spec.attachToParentEnd -> {
                    // Chain-locked: child ALWAYS begins at parent's exact solved endpoint so joints never detach.
                    val userLocal = Offset(userOffsetX * rigHeightPx, userOffsetY * rigHeightPx)
                    parentTransform.end + RigMath.rotate(userLocal, parentFrameAngle)
                }
                else -> {
                    // Non-tip child (e.g. shoulders on torso): optionally scale attachment by parent scale.
                    val attachScale = if (spec.scaleAttachWithParent) parentTransform.scale else 1f
                    val localAttach = Offset(
                        x = (spec.attachXNorm + userOffsetX) * rigHeightPx,
                        y = (spec.attachYNorm * attachScale + userOffsetY) * rigHeightPx,
                    )
                    parentTransform.origin + RigMath.rotate(localAttach, parentFrameAngle)
                }
            }

            // World frame angle propagates cleanly to children and attached Part PNGs.
            // Connector children (inheritParentRotation = false) lock to parent.end but inherit grandparent orientation.
            val effectiveParentAngle = if (spec.inheritParentRotation) {
                parentFrameAngle
            } else {
                parentTransform?.parentFrameAngleDeg ?: 0f
            }
            val localDeltaRot = spec.restAngleDeg + userRotDeg + animRotDeg
            val worldFrameAngle = effectiveParentAngle + localDeltaRot
            val lengthPx = spec.lengthNorm * rigHeightPx * userScale
            val baseDir = if (spec.pointsUp) Offset(0f, -lengthPx) else Offset(0f, lengthPx)
            val end = origin + RigMath.rotate(baseDir, worldFrameAngle)

            solved[boneId] = WorldBoneTransform(
                boneId = boneId,
                origin = origin,
                end = end,
                worldFrameAngleDeg = worldFrameAngle,
                parentFrameAngleDeg = effectiveParentAngle,
                visualAngleDeg = worldFrameAngle,
                scale = userScale,
                lengthPx = lengthPx,
            )
        }

        val cbById = viewRig.customBones.associateBy { it.id }
        val resolvedCustom = LinkedHashMap<String, WorldCustomBoneTransform>(viewRig.customBones.size)
        val resolving = mutableSetOf<String>()

        fun resolveCustom(cb: CustomBoneConfig, index: Int): WorldCustomBoneTransform {
            resolvedCustom[cb.id]?.let { return it }
            if (!resolving.add(cb.id)) {
                val fallback = solved[cb.parentBone] ?: solved[BoneId.ROOT]!!
                return WorldCustomBoneTransform(cb, fallback.end, fallback.end, fallback.worldFrameAngleDeg, fallback.worldFrameAngleDeg, 0f, cb.lengthNorm * rigHeightPx * cb.scale)
            }
            val parentCustom = cb.parentCustomBoneId?.let { cbById[it] }?.takeIf { it.id != cb.id }
            val (parentAnchor, parentAngle) = if (parentCustom != null) {
                val parentIdx = viewRig.customBones.indexOfFirst { it.id == parentCustom.id }.coerceAtLeast(0)
                val pSolved = resolveCustom(parentCustom, parentIdx)
                (if (cb.attachToParentEnd) pSolved.end else pSolved.origin) to pSolved.worldFrameAngleDeg
            } else {
                val pStd = solved[cb.parentBone] ?: solved[BoneId.ROOT]!!
                (if (cb.attachToParentEnd) pStd.end else pStd.origin) to pStd.worldFrameAngleDeg
            }
            val localAttach = Offset(cb.offsetXNorm * rigHeightPx, cb.offsetYNorm * rigHeightPx)
            val origin = parentAnchor + RigMath.rotate(localAttach, parentAngle)
            val sway = if (applyAnimation && cb.swayAmountDeg != 0f) {
                sin((timeSec * cb.swaySpeed * 2.0 * PI) + index * 0.7).toFloat() * cb.swayAmountDeg
            } else {
                0f
            }
            val worldAngle = parentAngle + cb.angleDeg + sway
            val lenPx = cb.lengthNorm * rigHeightPx * cb.scale
            val end = origin + RigMath.rotate(Offset(0f, lenPx), worldAngle)
            val result = WorldCustomBoneTransform(
                config = cb,
                origin = origin,
                end = end,
                worldFrameAngleDeg = worldAngle,
                parentFrameAngleDeg = parentAngle,
                swayDeg = sway,
                lengthPx = lenPx,
            )
            resolving.remove(cb.id)
            resolvedCustom[cb.id] = result
            return result
        }

        val solvedCustom = viewRig.customBones.mapIndexed { index, cb -> resolveCustom(cb, index) }

        return SolvedRig(
            rigHeightPx = rigHeightPx,
            bones = solved,
            customBones = solvedCustom,
            animPose = pose,
        )
    }

    /**
     * Given a desired new screen-space endpoint (tip) for a bone, computes the exact
     * (boneScale, boneRotationDeg) around the bone's LOCKED start point so the bone
     * resizes/rotates cleanly and every child bone stays attached automatically.
     */
    fun solveEndpointToScaleAndRotation(
        boneId: BoneId,
        newTipScreenPos: Offset,
        solvedRig: SolvedRig,
        category: StudioCategory,
        viewSide: ViewSide,
    ): Pair<Float, Float>? {
        val bone = solvedRig.bones[boneId] ?: return null
        val spec = getRestSpecs(category, viewSide)[boneId] ?: return null
        val baseLenPx = (spec.lengthNorm * solvedRig.rigHeightPx).coerceAtLeast(1f)
        val worldVec = newTipScreenPos - bone.origin
        val localVec = RigMath.inverseRotate(worldVec, bone.parentFrameAngleDeg)
        val distPx = localVec.getDistance().coerceAtLeast(baseLenPx * ViewRigData.MIN_BONE_SCALE)
        val newScale = (distPx / baseLenPx).coerceIn(ViewRigData.MIN_BONE_SCALE, ViewRigData.MAX_BONE_SCALE)
        val animRot = solvedRig.animPose.boneDeltaDeg[boneId] ?: 0f
        val desiredLocalAngle = RigMath.angleFromLocalVector(localVec, spec.pointsUp)
        val newUserRot = RigMath.normalizeDegrees(desiredLocalAngle - spec.restAngleDeg - animRot)
        return newScale to newUserRot
    }

    /**
     * Same locked-start endpoint solver for Extra/Custom bones: returns (newLengthNorm, newAngleDeg).
     */
    fun solveCustomBoneEndpoint(
        customBoneId: String,
        newTipScreenPos: Offset,
        solvedRig: SolvedRig,
    ): Pair<Float, Float>? {
        val cb = solvedRig.customBones.firstOrNull { it.config.id == customBoneId } ?: return null
        val rigH = solvedRig.rigHeightPx.coerceAtLeast(1f)
        val worldVec = newTipScreenPos - cb.origin
        val localVec = RigMath.inverseRotate(worldVec, cb.parentFrameAngleDeg)
        val scale = cb.config.scale.coerceAtLeast(0.1f)
        val newLengthNorm = (localVec.getDistance() / (rigH * scale)).coerceIn(0.03f, 0.8f)
        val desiredLocalAngle = RigMath.angleFromLocalVector(localVec, pointsUp = false)
        val newAngleDeg = RigMath.normalizeDegrees(desiredLocalAngle - cb.swayDeg)
        return newLengthNorm to newAngleDeg
    }

    /**
     * Rotate-only solver for finger drags on standard bones.
     * Preserves exact current boneScale/length and clamps per-frame angular delta so bones never flip wildly.
     */
    fun solveBoneRotationOnly(
        boneId: BoneId,
        prevScreenPos: Offset,
        nextScreenPos: Offset,
        solvedRig: SolvedRig,
        currentUserRotDeg: Float,
        minRadiusPx: Float = 14f,
    ): Float? {
        val bone = solvedRig.bones[boneId] ?: return null
        val vPrev = prevScreenPos - bone.origin
        val vNext = nextScreenPos - bone.origin
        if (vPrev.getDistance() < minRadiusPx || vNext.getDistance() < minRadiusPx) return null
        val prevAng = Math.toDegrees(kotlin.math.atan2(vPrev.y.toDouble(), vPrev.x.toDouble())).toFloat()
        val nextAng = Math.toDegrees(kotlin.math.atan2(vNext.y.toDouble(), vNext.x.toDouble())).toFloat()
        val delta = RigMath.normalizeDegrees(nextAng - prevAng).coerceIn(-25f, 25f)
        return RigMath.normalizeDegrees(currentUserRotDeg + delta)
    }

    /**
     * Rotate-only solver for finger drags on custom/extra bones.
     * Preserves exact current lengthNorm/scale and clamps per-frame angular delta.
     */
    fun solveCustomBoneRotationOnly(
        customBoneId: String,
        prevScreenPos: Offset,
        nextScreenPos: Offset,
        solvedRig: SolvedRig,
        currentAngleDeg: Float,
        minRadiusPx: Float = 14f,
    ): Float? {
        val cb = solvedRig.customBones.firstOrNull { it.config.id == customBoneId } ?: return null
        val vPrev = prevScreenPos - cb.origin
        val vNext = nextScreenPos - cb.origin
        if (vPrev.getDistance() < minRadiusPx || vNext.getDistance() < minRadiusPx) return null
        val prevAng = Math.toDegrees(kotlin.math.atan2(vPrev.y.toDouble(), vPrev.x.toDouble())).toFloat()
        val nextAng = Math.toDegrees(kotlin.math.atan2(vNext.y.toDouble(), vNext.x.toDouble())).toFloat()
        val delta = RigMath.normalizeDegrees(nextAng - prevAng).coerceIn(-25f, 25f)
        return RigMath.normalizeDegrees(currentAngleDeg + delta)
    }

    data class TwoBoneIkResult(
        val upperBoneId: BoneId,
        val lowerBoneId: BoneId,
        val upperUserRotDeg: Float,
        val lowerUserRotDeg: Float,
    )

    /** Maps a dragged end-effector or forearm/shin bone to its (upper, lower) 2-bone IK chain. */
    fun ikChainForBone(boneId: BoneId): Pair<BoneId, BoneId>? = when (boneId) {
        BoneId.HAND_L, BoneId.LOWER_ARM_L -> BoneId.UPPER_ARM_L to BoneId.LOWER_ARM_L
        BoneId.HAND_R, BoneId.LOWER_ARM_R -> BoneId.UPPER_ARM_R to BoneId.LOWER_ARM_R
        BoneId.FOOT_L, BoneId.LOWER_LEG_L -> BoneId.UPPER_LEG_L to BoneId.LOWER_LEG_L
        BoneId.FOOT_R, BoneId.LOWER_LEG_R -> BoneId.UPPER_LEG_R to BoneId.LOWER_LEG_R
        else -> null
    }

    /**
     * Analytical Law-of-Cosines 2-Bone IK solver for Character Creator.
     * Keeps both upper and lower bone lengths unchanged while smoothly bending the elbow/knee.
     */
    fun solveTwoBoneIk(
        upperBoneId: BoneId,
        lowerBoneId: BoneId,
        targetWorldPos: Offset,
        solvedRig: SolvedRig,
        category: StudioCategory,
        viewSide: ViewSide,
        bendSign: Float = 1f,
    ): TwoBoneIkResult? {
        val upper = solvedRig.bones[upperBoneId] ?: return null
        val lower = solvedRig.bones[lowerBoneId] ?: return null
        val specs = getRestSpecs(category, viewSide)
        val upperSpec = specs[upperBoneId] ?: return null
        val lowerSpec = specs[lowerBoneId] ?: return null

        val l1 = upper.lengthPx.coerceAtLeast(4f)
        val l2 = lower.lengthPx.coerceAtLeast(4f)
        val vec = targetWorldPos - upper.origin
        val minReach = kotlin.math.abs(l1 - l2) + 2f
        val maxReach = (l1 + l2) - 0.5f
        val dist = vec.getDistance().coerceIn(minReach, maxReach)

        val baseWorldAngleRad = kotlin.math.atan2(vec.y.toDouble(), vec.x.toDouble())
        val cosAlpha = (((l1 * l1) + (dist * dist) - (l2 * l2)) / (2.0 * l1 * dist)).coerceIn(-1.0, 1.0)
        val cosBeta = (((l1 * l1) + (l2 * l2) - (dist * dist)) / (2.0 * l1 * l2)).coerceIn(-1.0, 1.0)
        val alpha = kotlin.math.acos(cosAlpha)
        val beta = kotlin.math.acos(cosBeta)

        val s = if (bendSign >= 0f) 1.0 else -1.0
        val upperTargetWorldDeg = Math.toDegrees(baseWorldAngleRad + s * alpha).toFloat()
        val lowerTargetWorldDeg = Math.toDegrees(baseWorldAngleRad + s * (alpha - (PI - beta))).toFloat()

        // Convert world vector angles (atan2, 0°=+X) into local bone frame angles (0°=+Y for downward limbs)
        val upperLocalVec = RigMath.inverseRotate(
            Offset(cos(Math.toRadians(upperTargetWorldDeg.toDouble())).toFloat(), sin(Math.toRadians(upperTargetWorldDeg.toDouble())).toFloat()),
            upper.parentFrameAngleDeg,
        )
        val upperDesiredLocalDeg = RigMath.angleFromLocalVector(upperLocalVec, upperSpec.pointsUp)
        val upperAnimRot = solvedRig.animPose.boneDeltaDeg[upperBoneId] ?: 0f
        val newUpperUserRot = RigMath.normalizeDegrees(upperDesiredLocalDeg - upperSpec.restAngleDeg - upperAnimRot)

        // Lower bone's parent frame rotation is the upper bone's new cumulative frame angle
        val upperNewFrameDeg = upper.parentFrameAngleDeg + upperSpec.restAngleDeg + newUpperUserRot + upperAnimRot
        val lowerLocalVec = RigMath.inverseRotate(
            Offset(cos(Math.toRadians(lowerTargetWorldDeg.toDouble())).toFloat(), sin(Math.toRadians(lowerTargetWorldDeg.toDouble())).toFloat()),
            upperNewFrameDeg,
        )
        val lowerDesiredLocalDeg = RigMath.angleFromLocalVector(lowerLocalVec, lowerSpec.pointsUp)
        val lowerAnimRot = solvedRig.animPose.boneDeltaDeg[lowerBoneId] ?: 0f
        val newLowerUserRot = RigMath.normalizeDegrees(lowerDesiredLocalDeg - lowerSpec.restAngleDeg - lowerAnimRot)

        return TwoBoneIkResult(
            upperBoneId = upperBoneId,
            lowerBoneId = lowerBoneId,
            upperUserRotDeg = newUpperUserRot,
            lowerUserRotDeg = newLowerUserRot,
        )
    }

    fun isUpwardSlot(slot: PartSlot): Boolean = when (slot) {
        PartSlot.HEAD,
        PartSlot.HAIR,
        PartSlot.NECK,
        PartSlot.TORSO,
        PartSlot.EYES,
        PartSlot.MOUTH,
        PartSlot.JOINED_ARMS,
        -> true
        else -> false
    }

    /** Exact bone angle in degrees (atan2(end - start)) matching the target animation app. */
    fun boneAngleDeg(bone: WorldBoneTransform): Float {
        val diff = bone.end - bone.origin
        return Math.toDegrees(kotlin.math.atan2(diff.y.toDouble(), diff.x.toDouble())).toFloat()
    }

    /** Vertical anchor offset in bone-local space (used for EYES and MOUTH anchored on HEAD bone). */
    fun localAnchorCyForSlot(slot: PartSlot, headBoneLenPx: Float): Float = when (slot) {
        PartSlot.EYES -> -headBoneLenPx * 0.56f
        PartSlot.MOUTH -> -headBoneLenPx * 0.25f
        else -> 0f
    }

    /** Returns (worldAnchor, alignRotationDeg) for single-part and multi-bone slots. */
    fun partAnchorAndAlignAngle(slot: PartSlot, solved: SolvedRig): Pair<Offset, Float>? {
        return when (slot) {
            PartSlot.DHOTI_LEGS, PartSlot.DHOTI_LEGS_SEATED -> {
                val uLegL = solved.bones[BoneId.UPPER_LEG_L] ?: return null
                val uLegR = solved.bones[BoneId.UPPER_LEG_R] ?: return null
                val midpoint = Offset(
                    x = (uLegL.origin.x + uLegR.origin.x) * 0.5f,
                    y = (uLegL.origin.y + uLegR.origin.y) * 0.5f,
                )
                midpoint to 0f
            }
            else -> {
                val bone = solved.bones[slot.attachedBone] ?: return null
                val angle = boneAngleDeg(bone)
                val align = if (isUpwardSlot(slot)) angle + 90f else angle - 90f
                bone.origin to align
            }
        }
    }

    /**
     * Exact draw height multiplier formula from the target animation app:
     * - Single parts use exact slot multipliers on bone length `len`
     * - Multi-bone meshes (`DHOTI_LEGS*`, `FULL_ARM_*`, `FULL_LEG_*`) sum bone lengths
     */
    fun baseDrawHeightForSlot(slot: PartSlot, solved: SolvedRig): Float {
        return when (slot) {
            PartSlot.DHOTI_LEGS -> {
                val uL = solved.bones[BoneId.UPPER_LEG_L]?.lengthPx ?: 0f
                val uR = solved.bones[BoneId.UPPER_LEG_R]?.lengthPx ?: 0f
                val lL = solved.bones[BoneId.LOWER_LEG_L]?.lengthPx ?: 0f
                val lR = solved.bones[BoneId.LOWER_LEG_R]?.lengthPx ?: 0f
                val avgThigh = (uL + uR) * 0.5f
                val avgShin = (lL + lR) * 0.5f
                (avgThigh + avgShin) * 1.18f
            }
            PartSlot.DHOTI_LEGS_SEATED -> {
                val uL = solved.bones[BoneId.UPPER_LEG_L]?.lengthPx ?: 0f
                val uR = solved.bones[BoneId.UPPER_LEG_R]?.lengthPx ?: 0f
                val lL = solved.bones[BoneId.LOWER_LEG_L]?.lengthPx ?: 0f
                val lR = solved.bones[BoneId.LOWER_LEG_R]?.lengthPx ?: 0f
                val avgThigh = (uL + uR) * 0.5f
                val avgShin = (lL + lR) * 0.5f
                (avgThigh + avgShin) * 0.78f
            }
            PartSlot.FULL_ARM_L -> {
                val l1 = solved.bones[BoneId.UPPER_ARM_L]?.lengthPx ?: 0f
                val l2 = solved.bones[BoneId.LOWER_ARM_L]?.lengthPx ?: 0f
                val l3 = solved.bones[BoneId.HAND_L]?.lengthPx ?: 0f
                (l1 + l2 + l3) * 1.12f
            }
            PartSlot.FULL_ARM_R -> {
                val l1 = solved.bones[BoneId.UPPER_ARM_R]?.lengthPx ?: 0f
                val l2 = solved.bones[BoneId.LOWER_ARM_R]?.lengthPx ?: 0f
                val l3 = solved.bones[BoneId.HAND_R]?.lengthPx ?: 0f
                (l1 + l2 + l3) * 1.12f
            }
            PartSlot.FULL_LEG_L -> {
                val l1 = solved.bones[BoneId.UPPER_LEG_L]?.lengthPx ?: 0f
                val l2 = solved.bones[BoneId.LOWER_LEG_L]?.lengthPx ?: 0f
                val l3 = solved.bones[BoneId.FOOT_L]?.lengthPx ?: 0f
                (l1 + l2 + l3) * 1.12f
            }
            PartSlot.FULL_LEG_R -> {
                val l1 = solved.bones[BoneId.UPPER_LEG_R]?.lengthPx ?: 0f
                val l2 = solved.bones[BoneId.LOWER_LEG_R]?.lengthPx ?: 0f
                val l3 = solved.bones[BoneId.FOOT_R]?.lengthPx ?: 0f
                (l1 + l2 + l3) * 1.12f
            }
            else -> {
                val len = solved.bones[slot.attachedBone]?.lengthPx ?: 0f
                when (slot) {
                    PartSlot.HEAD -> len * 1.18f
                    PartSlot.HAIR -> len * 1.48f
                    PartSlot.NECK -> len * 1.25f
                    PartSlot.TORSO -> len * 1.24f
                    PartSlot.EYES -> len * 0.62f
                    PartSlot.MOUTH -> len * 0.44f
                    PartSlot.FOOT_L, PartSlot.FOOT_R -> len * 1.38f
                    PartSlot.HAND_L, PartSlot.HAND_R -> len * 1.25f
                    else -> len * 1.16f
                }
            }
        }
    }

    /** Aspect ratio used ONLY for built-in vector fallback shapes (uploaded PNGs use clamped bitmap aspect). */
    fun vectorAspectForSlot(slot: PartSlot, category: StudioCategory): Float {
        return when (category) {
            StudioCategory.HUMAN -> when (slot) {
                PartSlot.HEAD -> 0.85f
                PartSlot.HAIR -> 0.90f
                PartSlot.EYES -> 1.85f
                PartSlot.MOUTH -> 1.55f
                PartSlot.NECK -> 1.15f
                PartSlot.TORSO -> 0.68f
                PartSlot.FULL_ARM_L, PartSlot.FULL_ARM_R -> 0.32f
                PartSlot.UPPER_ARM_L, PartSlot.UPPER_ARM_R -> 0.48f
                PartSlot.LOWER_ARM_L, PartSlot.LOWER_ARM_R -> 0.44f
                PartSlot.HAND_L, PartSlot.HAND_R -> 0.85f
                PartSlot.FULL_LEG_L, PartSlot.FULL_LEG_R -> 0.32f
                PartSlot.UPPER_LEG_L, PartSlot.UPPER_LEG_R -> 0.52f
                PartSlot.LOWER_LEG_L, PartSlot.LOWER_LEG_R -> 0.45f
                PartSlot.FOOT_L, PartSlot.FOOT_R -> 1.45f
                PartSlot.JOINED_ARMS -> 1.75f
                PartSlot.DHOTI_LEGS -> 0.82f
                PartSlot.DHOTI_LEGS_SEATED -> 1.25f
            }
            StudioCategory.ANIMAL -> when (slot) {
                PartSlot.HEAD -> 1.18f
                PartSlot.EYES -> 2.10f
                PartSlot.MOUTH -> 1.75f
                PartSlot.NECK -> 0.86f
                PartSlot.TORSO -> 1.90f
                PartSlot.FULL_ARM_L, PartSlot.FULL_ARM_R,
                PartSlot.FULL_LEG_L, PartSlot.FULL_LEG_R -> 0.35f
                else -> 0.54f
            }
            StudioCategory.BIRD -> when (slot) {
                PartSlot.HEAD -> 1.08f
                PartSlot.EYES -> 1.95f
                PartSlot.MOUTH -> 1.85f
                PartSlot.NECK -> 0.90f
                PartSlot.TORSO -> 0.88f
                PartSlot.FULL_ARM_L, PartSlot.FULL_ARM_R -> 0.54f
                else -> 0.46f
            }
            StudioCategory.VEHICLE -> 1.0f
        }
    }

    /**
     * Single source of truth for preview rendering, hit-testing, and export verification.
     * Matches the target animation app's draw formula pixel-for-pixel.
     */
    fun computePartDrawMetrics(
        part: PartConfig,
        solved: SolvedRig,
        category: StudioCategory,
        bitmapWidth: Int? = null,
        bitmapHeight: Int? = null,
        charFlipX: Boolean = false,
    ): PartDrawMetrics? {
        val (anchorPos, alignAngle) = partAnchorAndAlignAngle(part.slot, solved) ?: return null
        val boneLen = solved.bones[part.slot.attachedBone]?.lengthPx ?: 0f
        val baseSize = baseDrawHeightForSlot(part.slot, solved)
        val rawAspect = if (bitmapWidth != null && bitmapHeight != null && bitmapHeight > 0) {
            bitmapWidth.toFloat() / bitmapHeight.toFloat()
        } else {
            vectorAspectForSlot(part.slot, category)
        }
        val bmpAspect = rawAspect.coerceIn(MIN_BMP_ASPECT, MAX_BMP_ASPECT)
        val drawH = baseSize * part.scale.coerceIn(MIN_PART_SCALE, MAX_PART_SCALE)
        val drawW = drawH * bmpAspect
        val h = solved.rigHeightPx
        val shiftX = part.offsetXNorm * h * OFFSET_NORM_SCALE
        val shiftY = part.offsetYNorm * h * OFFSET_NORM_SCALE
        val cy = localAnchorCyForSlot(part.slot, boneLen)
        val left = -drawW * part.pivotX
        val right = drawW * (1f - part.pivotX)
        val top = cy - drawH * part.pivotY
        val bottom = cy + drawH * (1f - part.pivotY)
        return PartDrawMetrics(
            anchorPos = anchorPos,
            alignAngleDeg = alignAngle,
            shiftX = shiftX,
            shiftY = shiftY,
            drawW = drawW,
            drawH = drawH,
            left = left,
            top = top,
            right = right,
            bottom = bottom,
            anchorCy = cy,
            pivotPx = Offset(part.pivotX * drawW, part.pivotY * drawH),
            totalRotationDeg = part.rotationDeg,
            flipX = charFlipX,
        )
    }

    /** Approximate bounding box size (in px) for a PartSlot when rendering vector fallback or scaling uploaded PNG. */
    fun defaultSlotBoxPx(slot: PartSlot, rigHeightPx: Float, category: StudioCategory): Pair<Float, Float> {
        val h = rigHeightPx
        val baseH = when (category) {
            StudioCategory.HUMAN -> when (slot) {
                PartSlot.HEAD -> HEAD_LEN_NORM * h * 1.18f
                PartSlot.HAIR -> HEAD_LEN_NORM * h * 1.48f
                PartSlot.EYES -> HEAD_LEN_NORM * h * 0.62f
                PartSlot.MOUTH -> HEAD_LEN_NORM * h * 0.44f
                PartSlot.NECK -> NECK_LEN_NORM * h * 1.25f
                PartSlot.TORSO -> TORSO_LEN_NORM * h * 1.24f
                PartSlot.FULL_ARM_L, PartSlot.FULL_ARM_R -> (UPPER_ARM_LEN_NORM + LOWER_ARM_LEN_NORM + HAND_LEN_NORM) * h * 1.12f
                PartSlot.UPPER_ARM_L, PartSlot.UPPER_ARM_R -> UPPER_ARM_LEN_NORM * h * 1.16f
                PartSlot.LOWER_ARM_L, PartSlot.LOWER_ARM_R -> LOWER_ARM_LEN_NORM * h * 1.16f
                PartSlot.HAND_L, PartSlot.HAND_R -> HAND_LEN_NORM * h * 1.25f
                PartSlot.FULL_LEG_L, PartSlot.FULL_LEG_R -> (UPPER_LEG_LEN_NORM + LOWER_LEG_LEN_NORM + FOOT_LEN_NORM) * h * 1.12f
                PartSlot.UPPER_LEG_L, PartSlot.UPPER_LEG_R -> UPPER_LEG_LEN_NORM * h * 1.16f
                PartSlot.LOWER_LEG_L, PartSlot.LOWER_LEG_R -> LOWER_LEG_LEN_NORM * h * 1.16f
                PartSlot.FOOT_L, PartSlot.FOOT_R -> FOOT_LEN_NORM * h * 1.38f
                PartSlot.JOINED_ARMS -> TORSO_LEN_NORM * h * 1.16f
                PartSlot.DHOTI_LEGS -> (UPPER_LEG_LEN_NORM + LOWER_LEG_LEN_NORM) * h * 1.18f
                PartSlot.DHOTI_LEGS_SEATED -> (UPPER_LEG_LEN_NORM + LOWER_LEG_LEN_NORM) * h * 0.78f
            }
            StudioCategory.ANIMAL -> when (slot) {
                PartSlot.HEAD -> h * 0.16f
                PartSlot.EYES -> h * 0.04f
                PartSlot.MOUTH -> h * 0.045f
                PartSlot.NECK -> h * 0.14f
                PartSlot.TORSO -> h * 0.22f
                PartSlot.FULL_ARM_L, PartSlot.FULL_ARM_R,
                PartSlot.FULL_LEG_L, PartSlot.FULL_LEG_R -> h * 0.26f
                else -> h * 0.14f
            }
            StudioCategory.BIRD -> when (slot) {
                PartSlot.HEAD -> h * 0.13f
                PartSlot.EYES -> h * 0.035f
                PartSlot.MOUTH -> h * 0.045f
                PartSlot.NECK -> h * 0.09f
                PartSlot.TORSO -> h * 0.25f
                PartSlot.FULL_ARM_L, PartSlot.FULL_ARM_R -> h * 0.26f
                else -> h * 0.12f
            }
            StudioCategory.VEHICLE -> h * 0.2f
        }
        return (baseH * vectorAspectForSlot(slot, category)) to baseH
    }
}
