package com.example.studio.timeline

import com.example.studio.model.ActionKeyframe
import com.example.studio.model.AttachBone
import com.example.studio.model.AudioClipTrack
import com.example.studio.model.BoneId
import com.example.studio.model.CameraKeyframe
import com.example.studio.model.CharacterAction
import com.example.studio.model.ExpressionKeyframe
import com.example.studio.model.FacialExpression
import com.example.studio.model.HairStyle
import com.example.studio.model.InterpolationCurve
import com.example.studio.model.LinkKeyframe
import com.example.studio.model.LowerActionKeyframe
import com.example.studio.model.LowerBodyAction
import com.example.studio.model.MouthShape
import com.example.studio.model.PoseKeyframe
import com.example.studio.model.StageElement
import com.example.studio.model.StageElementType
import com.example.studio.model.StudioProject
import com.example.studio.model.TransformKeyframe
import com.example.studio.model.TransitionType
import com.example.studio.model.UpperActionKeyframe
import com.example.studio.model.UpperBodyAction
import com.example.studio.rig.ChromaToonsRigEngine
import com.example.studio.rig.EvaluatedRigWorld
import com.example.studio.rig.SkeletonPose
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class EvaluatedTransform(
  val x: Float,
  val y: Float,
  val scale: Float,
  val rotationDeg: Float,
  val opacity: Float,
  val flipX: Boolean? = null,
)

data class EvaluatedCamera(
  val panX: Float,
  val panY: Float,
  val zoom: Float,
  val rotationDeg: Float,
  val shakeOffsetX: Float,
  val shakeOffsetY: Float,
)

data class ProximityLinkCandidate(
  val parentElementId: String,
  val parentName: String,
  val attachBone: AttachBone,
  val targetX: Float,
  val targetY: Float,
  val distancePx: Float,
  val localOffsetX: Float,
  val localOffsetY: Float,
  val localRotationDeg: Float,
)

data class EvaluatedElementState(
  val element: StageElement,
  val worldX: Float,
  val worldY: Float,
  val worldScale: Float,
  val worldRotationDeg: Float,
  val opacity: Float,
  val wheelSpinDeg: Float,
  val rotorSpinDeg: Float,
  val activeLink: LinkKeyframe?,
  val evaluatedRig: EvaluatedRigWorld?,
  val basePose: SkeletonPose?,
  val transitionWipeLeftFrac: Float = 0f,
  val transitionWipeRightFrac: Float = 1f,
  val transitionFlashAlpha: Float = 0f,
  val transitionDipAlpha: Float = 0f,
  val flipX: Boolean = false,
)

object TimelineAndCameraMath {

  fun applyCurve(
    t: Float,
    curve: InterpolationCurve,
    p1x: Float = 0.25f,
    p1y: Float = 0.1f,
    p2x: Float = 0.25f,
    p2y: Float = 1.0f,
  ): Float {
    val x = t.coerceIn(0f, 1f)
    return when (curve) {
      InterpolationCurve.LINEAR -> x
      InterpolationCurve.EASE_IN -> x * x * x
      InterpolationCurve.EASE_OUT -> 1f - (1f - x) * (1f - x) * (1f - x)
      InterpolationCurve.EASE_IN_OUT ->
        if (x < 0.5f) 4f * x * x * x else 1f - (-2f * x + 2f).let { it * it * it } / 2f
      InterpolationCurve.CUSTOM_BEZIER -> solveCubicBezier(x, p1x, p1y, p2x, p2y)
    }
  }

  /**
   * Solves CSS/animation cubic-bezier(p1x, p1y, p2x, p2y) using Newton-Raphson with bisection fallback
   * so custom easing curves stay monotonic, accurate, and fast on-device.
   */
  fun solveCubicBezier(x: Float, p1x: Float, p1y: Float, p2x: Float, p2y: Float): Float {
    val targetX = x.coerceIn(0f, 1f)
    if (targetX <= 0f || targetX >= 1f) return targetX
    val cx1 = p1x.coerceIn(0f, 1f)
    val cx2 = p2x.coerceIn(0f, 1f)

    fun sampleX(u: Float): Float {
      val inv = 1f - u
      return 3f * inv * inv * u * cx1 + 3f * inv * u * u * cx2 + u * u * u
    }
    fun sampleDX(u: Float): Float {
      val inv = 1f - u
      return 3f * inv * inv * cx1 + 6f * inv * u * (cx2 - cx1) + 3f * u * u * (1f - cx2)
    }
    fun sampleY(u: Float): Float {
      val inv = 1f - u
      return 3f * inv * inv * u * p1y + 3f * inv * u * u * p2y + u * u * u
    }

    var lo = 0f
    var hi = 1f
    var u = targetX
    for (i in 0 until 8) {
      val err = sampleX(u) - targetX
      if (kotlin.math.abs(err) < 0.0005f) break
      if (err < 0f) lo = u else hi = u
      val slope = sampleDX(u)
      u = if (kotlin.math.abs(slope) > 1e-5f) {
        (u - err / slope).coerceIn(lo, hi)
      } else {
        (lo + hi) * 0.5f
      }
    }
    return sampleY(u)
  }

  fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

  /** Shortest-angle interpolation in degrees (e.g., 350° -> 10° travels +20°, never -340°). */
  fun lerpAngleDeg(a: Float, b: Float, t: Float): Float {
    var delta = ((b - a) % 360f + 540f) % 360f - 180f
    if (delta == -180f && b > a) delta = 180f
    return a + delta * t
  }

  fun evaluateFlipX(
    keyframes: List<TransformKeyframe>,
    timeMs: Long,
    defaultFlipX: Boolean,
  ): Boolean {
    if (keyframes.isEmpty()) return defaultFlipX
    val sorted = keyframes.sortedBy { it.timeMs }
    return sorted.lastOrNull { it.timeMs <= timeMs && it.flipX != null }?.flipX ?: defaultFlipX
  }

  fun evaluateTransform(
    keyframes: List<TransformKeyframe>,
    timeMs: Long,
    defaultY: Float = 0.68f,
  ): EvaluatedTransform {
    if (keyframes.isEmpty()) {
      return EvaluatedTransform(0.5f, defaultY, 1f, 0f, 1f, null)
    }
    val sorted = keyframes.sortedBy { it.timeMs }
    val stepFlipX = sorted.lastOrNull { it.timeMs <= timeMs && it.flipX != null }?.flipX
    if (timeMs <= sorted.first().timeMs) {
      val k = sorted.first()
      return EvaluatedTransform(k.x, k.y, k.scale, k.rotationDeg, k.opacity, k.flipX)
    }
    if (timeMs >= sorted.last().timeMs) {
      val k = sorted.last()
      return EvaluatedTransform(k.x, k.y, k.scale, k.rotationDeg, k.opacity, stepFlipX)
    }
    val idx = sorted.indexOfLast { it.timeMs <= timeMs }.coerceIn(0, sorted.lastIndex - 1)
    val a = sorted[idx]
    val b = sorted[idx + 1]
    val span = (b.timeMs - a.timeMs).coerceAtLeast(1L).toFloat()
    val rawT = (timeMs - a.timeMs).toFloat() / span
    val t = applyCurve(rawT, b.curve)
    return EvaluatedTransform(
      x = lerp(a.x, b.x, t),
      y = lerp(a.y, b.y, t),
      scale = lerp(a.scale, b.scale, t),
      rotationDeg = lerpAngleDeg(a.rotationDeg, b.rotationDeg, t),
      opacity = lerp(a.opacity, b.opacity, t).coerceIn(0f, 1f),
      flipX = stepFlipX,
    )
  }

  fun evaluateActionTransition(
    keyframes: List<ActionKeyframe>,
    timeMs: Long,
    speed: Float = 1f,
  ): Pair<ActionKeyframe, ActionKeyframe?> {
    if (keyframes.isEmpty()) {
      return ActionKeyframe(timeMs = 0L, action = CharacterAction.IDLE) to null
    }
    val sorted = keyframes.sortedBy { it.timeMs }
    val idx = sorted.indexOfLast { it.timeMs <= timeMs }
    if (idx <= 0) {
      return sorted.first() to null
    }
    val curr = sorted[idx]
    val prev = sorted[idx - 1]
    val sinceSwitch = ((timeMs - curr.timeMs) * speed).toLong()
    return if (sinceSwitch in 0L..220L) curr to prev else curr to null
  }

  fun evaluateUpperActionTransition(
    keyframes: List<UpperActionKeyframe>,
    timeMs: Long,
    speed: Float = 1f,
  ): Pair<UpperActionKeyframe, UpperActionKeyframe?> {
    if (keyframes.isEmpty()) {
      return UpperActionKeyframe(timeMs = 0L, action = UpperBodyAction.INHERIT_FULL) to null
    }
    val sorted = keyframes.sortedBy { it.timeMs }
    val idx = sorted.indexOfLast { it.timeMs <= timeMs }
    if (idx <= 0) {
      return sorted.first() to null
    }
    val curr = sorted[idx]
    val prev = sorted[idx - 1]
    val sinceSwitch = ((timeMs - curr.timeMs) * speed).toLong()
    return if (sinceSwitch in 0L..220L) curr to prev else curr to null
  }

  fun evaluateLowerActionTransition(
    keyframes: List<LowerActionKeyframe>,
    timeMs: Long,
    speed: Float = 1f,
  ): Pair<LowerActionKeyframe, LowerActionKeyframe?> {
    if (keyframes.isEmpty()) {
      return LowerActionKeyframe(timeMs = 0L, action = LowerBodyAction.INHERIT_FULL) to null
    }
    val sorted = keyframes.sortedBy { it.timeMs }
    val idx = sorted.indexOfLast { it.timeMs <= timeMs }
    if (idx <= 0) {
      return sorted.first() to null
    }
    val curr = sorted[idx]
    val prev = sorted[idx - 1]
    val sinceSwitch = ((timeMs - curr.timeMs) * speed).toLong()
    return if (sinceSwitch in 0L..220L) curr to prev else curr to null
  }

  fun evaluateExpression(keyframes: List<ExpressionKeyframe>, timeMs: Long): FacialExpression {
    if (keyframes.isEmpty()) return FacialExpression.IDLE
    val sorted = keyframes.sortedBy { it.timeMs }
    return sorted.lastOrNull { it.timeMs <= timeMs }?.expression ?: sorted.first().expression
  }

  fun evaluatePoseOverrides(
    keyframes: List<PoseKeyframe>,
    timeMs: Long,
  ): Triple<Map<BoneId, Float>, Float, Float> {
    if (keyframes.isEmpty()) return Triple(emptyMap(), 0f, 0f)
    val sorted = keyframes.sortedBy { it.timeMs }
    if (timeMs <= sorted.first().timeMs) {
      val k = sorted.first()
      return Triple(k.boneAngles, k.hipOffsetX, k.hipOffsetY)
    }
    if (timeMs >= sorted.last().timeMs) {
      val k = sorted.last()
      return Triple(k.boneAngles, k.hipOffsetX, k.hipOffsetY)
    }
    val idx = sorted.indexOfLast { it.timeMs <= timeMs }.coerceIn(0, sorted.lastIndex - 1)
    val a = sorted[idx]
    val b = sorted[idx + 1]
    val span = (b.timeMs - a.timeMs).coerceAtLeast(1L).toFloat()
    val t = applyCurve((timeMs - a.timeMs) / span, b.curve)
    val allBones = (a.boneAngles.keys + b.boneAngles.keys).distinct()
    val merged = allBones.associateWith { bone ->
      lerpAngleDeg(a.boneAngles[bone] ?: 0f, b.boneAngles[bone] ?: 0f, t)
    }
    return Triple(merged, lerp(a.hipOffsetX, b.hipOffsetX, t), lerp(a.hipOffsetY, b.hipOffsetY, t))
  }

  fun evaluateLinkAtTime(keyframes: List<LinkKeyframe>, timeMs: Long): LinkKeyframe? {
    if (keyframes.isEmpty()) return null
    val sorted = keyframes.sortedBy { it.timeMs }
    val active = sorted.lastOrNull { it.timeMs <= timeMs } ?: return null
    return if (active.parentId != null && active.attachBone != AttachBone.NONE) active else null
  }

  fun evaluateCamera(keyframes: List<CameraKeyframe>, timeMs: Long): EvaluatedCamera {
    if (keyframes.isEmpty()) {
      return EvaluatedCamera(0f, 0f, 1f, 0f, 0f, 0f)
    }
    val sorted = keyframes.sortedBy { it.timeMs }
    val base = when {
      timeMs <= sorted.first().timeMs -> sorted.first()
      timeMs >= sorted.last().timeMs -> sorted.last()
      else -> {
        val idx = sorted.indexOfLast { it.timeMs <= timeMs }.coerceIn(0, sorted.lastIndex - 1)
        val a = sorted[idx]
        val b = sorted[idx + 1]
        val span = (b.timeMs - a.timeMs).coerceAtLeast(1L).toFloat()
        val t = applyCurve((timeMs - a.timeMs) / span, b.curve)
        CameraKeyframe(
          timeMs = timeMs,
          panX = lerp(a.panX, b.panX, t),
          panY = lerp(a.panY, b.panY, t),
          zoom = lerp(a.zoom, b.zoom, t).coerceIn(0.4f, 3.5f),
          rotationDeg = lerpAngleDeg(a.rotationDeg, b.rotationDeg, t),
          shakeIntensity = lerp(a.shakeIntensity, b.shakeIntensity, t),
        )
      }
    }

    val shake = base.shakeIntensity.coerceIn(0f, 1f)
    val shakeX = if (shake > 0.005f) {
      (sin(timeMs * 0.047f) * 0.7f + cos(timeMs * 0.083f) * 0.3f) * shake * 0.03f
    } else 0f
    val shakeY = if (shake > 0.005f) {
      (cos(timeMs * 0.053f) * 0.7f + sin(timeMs * 0.071f) * 0.3f) * shake * 0.03f
    } else 0f

    return EvaluatedCamera(
      panX = base.panX,
      panY = base.panY,
      zoom = base.zoom,
      rotationDeg = base.rotationDeg,
      shakeOffsetX = shakeX,
      shakeOffsetY = shakeY,
    )
  }

  fun evaluateCharacterPose(
    el: StageElement,
    timeMs: Long,
    speechEnergy: Float = 0f,
  ): SkeletonPose {
    val (currFull, prevFull) = evaluateActionTransition(el.actionKeyframes, timeMs, el.speed)
    val (currUpper, prevUpper) = evaluateUpperActionTransition(el.upperActionKeyframes, timeMs, el.speed)
    val (currLower, prevLower) = evaluateLowerActionTransition(el.lowerActionKeyframes, timeMs, el.speed)

    val fullElapsed = ((timeMs - currFull.timeMs).coerceAtLeast(0L) * el.speed).toLong() + currFull.phaseOffsetMs
    val upperElapsed = ((timeMs - currUpper.timeMs).coerceAtLeast(0L) * el.speed).toLong() + currUpper.phaseOffsetMs
    val lowerElapsed = ((timeMs - currLower.timeMs).coerceAtLeast(0L) * el.speed).toLong() + currLower.phaseOffsetMs

    var pose = ChromaToonsRigEngine.evaluateDualBodyPose(
      fullAction = currFull.action,
      fullElapsedMs = fullElapsed,
      upperAction = currUpper.action,
      upperElapsedMs = upperElapsed,
      lowerAction = currLower.action,
      lowerElapsedMs = lowerElapsed,
      speakingEnergy = speechEnergy,
      isFrontView = el.rigStyle.isFrontView,
    )

    if (prevFull != null || prevUpper != null || prevLower != null) {
      val refSwitchMs = maxOf(
        if (prevFull != null) currFull.timeMs else Long.MIN_VALUE,
        if (prevUpper != null) currUpper.timeMs else Long.MIN_VALUE,
        if (prevLower != null) currLower.timeMs else Long.MIN_VALUE,
      )
      if (refSwitchMs != Long.MIN_VALUE) {
        val prevFullAction = prevFull?.action ?: currFull.action
        val prevFullTime = prevFull?.timeMs ?: currFull.timeMs
        val prevFullPhase = prevFull?.phaseOffsetMs ?: 0L
        val prevUpperAction = prevUpper?.action ?: currUpper.action
        val prevUpperTime = prevUpper?.timeMs ?: currUpper.timeMs
        val prevUpperPhase = prevUpper?.phaseOffsetMs ?: 0L
        val prevLowerAction = prevLower?.action ?: currLower.action
        val prevLowerTime = prevLower?.timeMs ?: currLower.timeMs
        val prevLowerPhase = prevLower?.phaseOffsetMs ?: 0L

        val prevPose = ChromaToonsRigEngine.evaluateDualBodyPose(
          fullAction = prevFullAction,
          fullElapsedMs = ((timeMs - prevFullTime).coerceAtLeast(0L) * el.speed).toLong() + prevFullPhase,
          upperAction = prevUpperAction,
          upperElapsedMs = ((timeMs - prevUpperTime).coerceAtLeast(0L) * el.speed).toLong() + prevUpperPhase,
          lowerAction = prevLowerAction,
          lowerElapsedMs = ((timeMs - prevLowerTime).coerceAtLeast(0L) * el.speed).toLong() + prevLowerPhase,
          speakingEnergy = speechEnergy,
          isFrontView = el.rigStyle.isFrontView,
        )
        val blend = (((timeMs - refSwitchMs) * el.speed) / 220f).coerceIn(0f, 1f)
        pose = ChromaToonsRigEngine.lerpPose(prevPose, pose, blend)
      }
    }

    pose = ChromaToonsRigEngine.adaptPoseForCreature(
      pose = pose,
      bodyForm = el.rigStyle.bodyForm,
      species = el.rigStyle.creatureSpecies,
    )
    val (overrides, hipX, hipY) = evaluatePoseOverrides(el.poseKeyframes, timeMs)
    if (overrides.isNotEmpty() || hipX != 0f || hipY != 0f) {
      pose = pose.withOverrides(overrides, hipX, hipY)
    }
    return pose
  }

  fun evaluateCharacterBoneAngle(
    el: StageElement,
    timeMs: Long,
    bone: BoneId,
    speechEnergy: Float = 0f,
  ): Float = evaluateCharacterPose(el, timeMs, speechEnergy).angleFor(bone)

  /**
   * Resolves all active stage elements at [timeMs] into pixel-space coordinates,
   * supporting independent + simultaneous Upper/Lower body actions, IK, parent-child linking,
   * clip in/out transitions, and audio lip-sync.
   */
  fun resolveStageAtTime(
    project: StudioProject,
    timeMs: Long,
    stageWidthPx: Float,
    stageHeightPx: Float,
    speechSampler: (characterId: String, timeMs: Long) -> Pair<MouthShape, Float>,
  ): List<EvaluatedElementState> {
    val activeElements = project.elements.filter {
      it.visible && timeMs in it.startMs..it.endMs
    }.sortedBy { it.zOrder }

    val baseTransformMap = activeElements.associate { el ->
      el.id to evaluateTransform(
        el.transformKeyframes,
        timeMs,
        defaultY = if (el.type == StageElementType.BACKGROUND) 0.5f else 0.68f,
      )
    }
    val linkMap = activeElements.associate { el ->
      el.id to evaluateLinkAtTime(el.linkKeyframes, timeMs)
    }
    val flipMap = activeElements.associate { el ->
      el.id to evaluateFlipX(el.transformKeyframes, timeMs, el.flipX)
    }

    val resolvedMap = mutableMapOf<String, EvaluatedElementState>()
    val visiting = mutableSetOf<String>()

    fun computeCharacterPose(el: StageElement, speechEnergy: Float): SkeletonPose =
      evaluateCharacterPose(el, timeMs, speechEnergy)

    fun isCharacterBlinking(el: StageElement): Boolean {
      if (timeMs <= el.manualBlinkUntilMs) return true
      if (!el.autoBlink) return false
      val offset = (el.id.hashCode() and 0x7FFF) % 1200
      val cycle = (timeMs + offset) % 3400L
      return cycle in 3260L..3400L
    }

    fun applyClipTransitions(
      el: StageElement,
      inOpacity: Float,
      inX: Float,
      inY: Float,
      inScale: Float,
      inRot: Float,
    ): TransitionMods {
      val clipLen = (el.endMs - el.startMs).coerceAtLeast(1L)
      val tDur = el.transitionDurationMs.coerceIn(120L, (clipLen / 2L).coerceAtLeast(120L)).toFloat()
      var op = inOpacity
      var wx = inX
      var wy = inY
      var ws = inScale
      var wr = inRot
      var wipeL = 0f
      var wipeR = 1f
      var flash = 0f
      var dip = 0f

      val sinceStart = (timeMs - el.startMs).toFloat()
      if (el.inTransition != TransitionType.NONE && sinceStart in 0f..tDur) {
        val p = applyCurve((sinceStart / tDur).coerceIn(0f, 1f), InterpolationCurve.LINEAR)
        when (el.inTransition) {
          TransitionType.CROSSFADE -> op *= p
          TransitionType.WIPE_LEFT -> wipeR = p
          TransitionType.WIPE_RIGHT -> wipeL = 1f - p
          TransitionType.SLIDE_UP -> {
            wy += (1f - p) * stageHeightPx * 0.35f
            op *= (0.25f + 0.75f * p)
          }
          TransitionType.ZOOM_IN -> {
            ws *= (0.3f + 0.7f * p)
            op *= p
          }
          TransitionType.ZOOM_OUT -> {
            ws *= (1.7f - 0.7f * p)
            op *= p
          }
          TransitionType.FLASH_WHITE -> flash = maxOf(flash, 1f - p)
          TransitionType.DIP_BLACK -> dip = maxOf(dip, 1f - p)
          TransitionType.WHIP_SPIN -> {
            wr += (1f - p) * -180f
            ws *= (0.5f + 0.5f * p)
            op *= p
          }
          TransitionType.NONE -> Unit
        }
      }

      val untilEnd = (el.endMs - timeMs).toFloat()
      if (el.outTransition != TransitionType.NONE && untilEnd in 0f..tDur) {
        val p = applyCurve((untilEnd / tDur).coerceIn(0f, 1f), InterpolationCurve.LINEAR)
        when (el.outTransition) {
          TransitionType.CROSSFADE -> op *= p
          TransitionType.WIPE_LEFT -> wipeL = maxOf(wipeL, 1f - p)
          TransitionType.WIPE_RIGHT -> wipeR = minOf(wipeR, p)
          TransitionType.SLIDE_UP -> {
            wy -= (1f - p) * stageHeightPx * 0.35f
            op *= p
          }
          TransitionType.ZOOM_IN -> {
            ws *= (1.6f - 0.6f * p)
            op *= p
          }
          TransitionType.ZOOM_OUT -> {
            ws *= (0.3f + 0.7f * p)
            op *= p
          }
          TransitionType.FLASH_WHITE -> flash = maxOf(flash, 1f - p)
          TransitionType.DIP_BLACK -> dip = maxOf(dip, 1f - p)
          TransitionType.WHIP_SPIN -> {
            wr += (1f - p) * 180f
            ws *= (0.5f + 0.5f * p)
            op *= p
          }
          TransitionType.NONE -> Unit
        }
      }

      return TransitionMods(
        worldX = wx,
        worldY = wy,
        worldScale = ws.coerceAtLeast(0.05f),
        worldRot = wr,
        opacity = op.coerceIn(0f, 1f),
        wipeLeftFrac = wipeL,
        wipeRightFrac = wipeR,
        flashAlpha = flash.coerceIn(0f, 1f),
        dipAlpha = dip.coerceIn(0f, 1f),
      )
    }

    fun resolveElement(el: StageElement): EvaluatedElementState {
      resolvedMap[el.id]?.let { return it }

      val tf = baseTransformMap[el.id] ?: EvaluatedTransform(
        0.5f,
        if (el.type == StageElementType.BACKGROUND) 0.5f else 0.68f,
        1f,
        0f,
        1f,
      )
      val elFlipX = flipMap[el.id] ?: el.flipX
      val link = linkMap[el.id]
      val charBaseHeight = stageHeightPx * 0.46f * el.rigStyle.heightFactor

      var worldX = tf.x * stageWidthPx
      var worldY = tf.y * stageHeightPx
      var worldScale = tf.scale
      var worldRot = tf.rotationDeg

      if (link != null && link.parentId != null && !visiting.contains(el.id)) {
        val parentEl = activeElements.firstOrNull { it.id == link.parentId }
        if (parentEl != null) {
          visiting.add(el.id)
          val parentState = resolveElement(parentEl)
          visiting.remove(el.id)

          when (link.attachBone) {
            AttachBone.HAND_L, AttachBone.HAND_R, AttachBone.HEAD, AttachBone.TORSO -> {
              val parentHeightScale = if (parentEl.type == StageElementType.CHARACTER) {
                parentEl.rigStyle.heightFactor.coerceIn(0.4f, 1.8f)
              } else 1f
              val effectiveParentScale = parentState.worldScale * parentHeightScale
              val anchorBone = parentState.evaluatedRig?.attachAnchor(link.attachBone)
              if (anchorBone != null) {
                val boneRot = when (link.attachBone) {
                  AttachBone.HEAD -> anchorBone.worldAngleDeg + 90f
                  AttachBone.TORSO -> anchorBone.worldAngleDeg + 90f
                  else -> anchorBone.worldAngleDeg
                }
                val rad = boneRot * (PI.toFloat() / 180f)
                val ox = link.offsetX * stageHeightPx * effectiveParentScale
                val oy = link.offsetY * stageHeightPx * effectiveParentScale
                worldX = anchorBone.endX + (ox * cos(rad) - oy * sin(rad))
                worldY = anchorBone.endY + (ox * sin(rad) + oy * cos(rad))
                worldScale = effectiveParentScale * link.offsetScale
                worldRot = boneRot + link.offsetRotationDeg
              } else {
                worldX = parentState.worldX + link.offsetX * stageHeightPx * effectiveParentScale
                worldY = parentState.worldY + link.offsetY * stageHeightPx * effectiveParentScale
                worldScale = effectiveParentScale * link.offsetScale
                worldRot = parentState.worldRotationDeg + link.offsetRotationDeg
              }
            }
            AttachBone.VEHICLE_SEAT -> {
              val seatOffsetX = (link.offsetX * stageHeightPx * parentState.worldScale) * (if (parentState.flipX) -1f else 1f)
              val seatOffsetY = (-0.06f + link.offsetY) * stageHeightPx * parentState.worldScale
              val rad = parentState.worldRotationDeg * (PI.toFloat() / 180f)
              worldX = parentState.worldX + (seatOffsetX * cos(rad) - seatOffsetY * sin(rad))
              worldY = parentState.worldY + (seatOffsetX * sin(rad) + seatOffsetY * cos(rad))
              worldScale = parentState.worldScale * link.offsetScale
              worldRot = parentState.worldRotationDeg + link.offsetRotationDeg
            }
            AttachBone.VEHICLE_PUSH_HANDS -> {
              val pushDir = if (parentState.flipX) 1f else -1f
              val pushX = (0.19f * pushDir + link.offsetX) * stageHeightPx * parentState.worldScale
              val pushY = link.offsetY * stageHeightPx * parentState.worldScale
              worldX = parentState.worldX + pushX
              worldY = parentState.worldY + pushY
              worldScale = parentState.worldScale * link.offsetScale
              worldRot = parentState.worldRotationDeg + link.offsetRotationDeg
            }
            AttachBone.VEHICLE_HITCH -> {
              val hitchDir = if (parentState.flipX) 1f else -1f
              val hitchX = (0.34f * hitchDir + link.offsetX) * stageHeightPx * parentState.worldScale
              val hitchY = link.offsetY * stageHeightPx * parentState.worldScale
              val rad = parentState.worldRotationDeg * (PI.toFloat() / 180f)
              worldX = parentState.worldX + (hitchX * cos(rad) - hitchY * sin(rad))
              worldY = parentState.worldY + (hitchX * sin(rad) + hitchY * cos(rad))
              worldScale = parentState.worldScale * link.offsetScale
              worldRot = parentState.worldRotationDeg + link.offsetRotationDeg
            }
            AttachBone.NONE -> Unit
          }
        }
      }

      val trans = applyClipTransitions(el, tf.opacity, worldX, worldY, worldScale, worldRot)
      worldX = trans.worldX
      worldY = trans.worldY
      worldScale = trans.worldScale
      worldRot = trans.worldRot

      val wheelSpinDeg = if (el.type == StageElementType.PROP_VEHICLE && (el.propCategory.isVehicle || !el.customVehicleId.isNullOrBlank())) {
        val initialX = el.transformKeyframes.minByOrNull { it.timeMs }?.x ?: tf.x
        val dxPx = (worldX - (initialX * stageWidthPx)) * (if (elFlipX) -1f else 1f)
        val baseRadius = if (!el.customVehicleId.isNullOrBlank()) 0.055f else el.propCategory.defaultWheelRadius
        val radiusPx = (baseRadius * stageHeightPx * worldScale).coerceAtLeast(12f)
        val dispSpin = (dxPx / radiusPx) * (180f / PI.toFloat())
        val autoSpin = timeMs * el.autoWheelSpinSpeed * 0.36f
        dispSpin + autoSpin
      } else 0f

      val rotorSpinDeg = if (el.type == StageElementType.PROP_VEHICLE && (el.propCategory.isAircraft || !el.customVehicleId.isNullOrBlank())) {
        timeMs * el.speed * 1.4f
      } else 0f

      var basePose: SkeletonPose? = null
      val rigWorld = if (el.type == StageElementType.CHARACTER) {
        val (audioMouthShape, energy) = speechSampler(el.id, timeMs)
        val pose = computeCharacterPose(el, energy)
        basePose = pose
        val expr = evaluateExpression(el.expressionKeyframes, timeMs)
        val activeFull = evaluateActionTransition(el.actionKeyframes, timeMs, el.speed).first.action
        val effectiveExpr = when {
          energy > 0.10f && expr == FacialExpression.IDLE -> FacialExpression.TALKING
          activeFull == CharacterAction.TALKING && expr == FacialExpression.IDLE -> FacialExpression.TALKING
          else -> expr
        }
        val isTalkingActive = effectiveExpr == FacialExpression.TALKING || activeFull == CharacterAction.TALKING
        val speedScaledMs = (timeMs * el.speed.coerceIn(0.25f, 4.0f)).toLong()
        // When talking is selected manually (without audio), run a calm natural lip-sync cycle scaled by speed
        val mouthShape = if (audioMouthShape != MouthShape.CLOSED || energy > 0.08f) {
          audioMouthShape
        } else if (isTalkingActive) {
          evaluateSyntheticTalkingMouth(speedScaledMs)
        } else {
          MouthShape.CLOSED
        }
        val baseBlink = isCharacterBlinking(el)
        val talkingBlink = isTalkingActive && el.autoBlink && ((speedScaledMs + (el.id.hashCode().toLong() and 0x7FFL)) % 2400L) in 0L..165L
        val isElder = el.rigStyle.hasWrinkles ||
          el.rigStyle.hairStyle == HairStyle.SILVER_ELDER ||
          el.rigStyle.presetId in setOf("buzurg", "dadi", "gaon_nani")
        val activeUpper = evaluateUpperActionTransition(el.upperActionKeyframes, timeMs, el.speed).first.action
        val activeLower = evaluateLowerActionTransition(el.lowerActionKeyframes, timeMs, el.speed).first.action
        val isCompletelyIdle = activeFull == CharacterAction.IDLE &&
          (activeUpper == UpperBodyAction.INHERIT_FULL || activeUpper == UpperBodyAction.IDLE_REST) &&
          (activeLower == LowerBodyAction.INHERIT_FULL || activeLower == LowerBodyAction.STAND_STEADY) &&
          !isTalkingActive &&
          energy <= 0.05f
        val mergedBoneX = if (el.rigStyle.customBoneXOffsets.isEmpty()) el.boneXOffsets else {
          (el.rigStyle.customBoneXOffsets.keys + el.boneXOffsets.keys).associateWith {
            (el.rigStyle.customBoneXOffsets[it] ?: 0f) + (el.boneXOffsets[it] ?: 0f)
          }
        }
        val mergedBoneY = if (el.rigStyle.customBoneYOffsets.isEmpty()) el.boneYOffsets else {
          (el.rigStyle.customBoneYOffsets.keys + el.boneYOffsets.keys).associateWith {
            (el.rigStyle.customBoneYOffsets[it] ?: 0f) + (el.boneYOffsets[it] ?: 0f)
          }
        }
        val isSeatedPalthi = activeLower == LowerBodyAction.SIT_PALTHI ||
          (activeLower == LowerBodyAction.INHERIT_FULL && activeFull == CharacterAction.SIT && el.rigStyle.isFrontView)
        val effPose = if (el.rigStyle.useCreatorExactRig && isCompletelyIdle && el.poseKeyframes.isEmpty()) {
          SkeletonPose(
            hipOffsetX = pose.hipOffsetX,
            hipOffsetY = pose.hipOffsetY,
            torsoAngleDeg = 0f,
            neckAngleDeg = 0f,
            headAngleDeg = 0f,
            upperArmLDeg = 0f,
            lowerArmLDeg = 0f,
            handLDeg = 0f,
            upperArmRDeg = 0f,
            lowerArmRDeg = 0f,
            handRDeg = 0f,
            upperLegLDeg = 0f,
            lowerLegLDeg = 0f,
            footLDeg = 0f,
            upperLegRDeg = 0f,
            lowerLegRDeg = 0f,
            footRDeg = 0f,
          )
        } else pose
        ChromaToonsRigEngine.computeWorldSkeleton(
          pose = effPose,
          anchorX = worldX,
          anchorY = worldY,
          charHeightPx = charBaseHeight * worldScale,
          rootRotationDeg = worldRot,
          flipX = elFlipX,
          flipY = el.flipY,
          expression = effectiveExpr,
          mouthShape = mouthShape,
          isBlinking = baseBlink || talkingBlink,
          bodyForm = el.rigStyle.bodyForm,
          creatureSpecies = el.rigStyle.creatureSpecies,
          bodyBuild = el.rigStyle.bodyBuild,
          isElder = isElder,
          timeMs = timeMs,
          boneXOffsets = mergedBoneX,
          boneYOffsets = mergedBoneY,
          isFrontView = el.rigStyle.isFrontView,
          widthFactor = el.rigStyle.widthFactor,
          enableSecondarySway = !isCompletelyIdle,
          isSeatedPalthi = isSeatedPalthi,
          boneScales = el.rigStyle.customBoneScales,
          boneRotations = el.rigStyle.customBoneRotations,
          useCreatorExactRig = el.rigStyle.useCreatorExactRig,
          extraBoneXOffsets = el.rigStyle.customExtraBoneXOffsets,
          extraBoneYOffsets = el.rigStyle.customExtraBoneYOffsets,
          extraBoneScales = el.rigStyle.customExtraBoneScales,
          extraBoneRotations = el.rigStyle.customExtraBoneRotations,
        )
      } else null

      val state = EvaluatedElementState(
        element = el,
        worldX = worldX,
        worldY = worldY,
        worldScale = worldScale,
        worldRotationDeg = worldRot,
        opacity = trans.opacity,
        wheelSpinDeg = wheelSpinDeg,
        rotorSpinDeg = rotorSpinDeg,
        activeLink = link,
        evaluatedRig = rigWorld,
        basePose = basePose,
        transitionWipeLeftFrac = trans.wipeLeftFrac,
        transitionWipeRightFrac = trans.wipeRightFrac,
        transitionFlashAlpha = trans.flashAlpha,
        transitionDipAlpha = trans.dipAlpha,
        flipX = elFlipX,
      )
      resolvedMap[el.id] = state
      return state
    }

    return activeElements.map { resolveElement(it) }
  }

  /**
   * Finds the nearest character bone (HAND_R, HAND_L, HEAD, TORSO) within magnetic proximity of [draggedState]
   * and returns the inverse local bone-space offset so snapping keeps the object right in place.
   */
  fun findNearestBoneLinkCandidate(
    states: List<EvaluatedElementState>,
    draggedElementId: String,
    stageHeightPx: Float,
  ): ProximityLinkCandidate? {
    val dragged = states.firstOrNull { it.element.id == draggedElementId } ?: return null
    val type = dragged.element.type
    if (type != StageElementType.PROP_VEHICLE &&
      type != StageElementType.IMAGE_PNG &&
      type != StageElementType.STICKER &&
      type != StageElementType.LIVE_FX
    ) return null
    if (dragged.element.propCategory.isVehicle) return null

    val maxDistPx = (stageHeightPx * 0.125f).coerceAtLeast(36f)
    var best: ProximityLinkCandidate? = null

    val candidateBones = listOf(AttachBone.HAND_R, AttachBone.HAND_L, AttachBone.HEAD, AttachBone.TORSO)
    for (parent in states) {
      if (parent.element.id == draggedElementId) continue
      val rig = parent.evaluatedRig ?: continue
      for (bone in candidateBones) {
        val anchor = rig.attachAnchor(bone) ?: continue
        val dist = kotlin.math.hypot(dragged.worldX - anchor.endX, dragged.worldY - anchor.endY)
        if (dist <= maxDistPx && (best == null || dist < best.distancePx)) {
          val boneRot = when (bone) {
            AttachBone.HEAD, AttachBone.TORSO -> anchor.worldAngleDeg + 90f
            else -> anchor.worldAngleDeg
          }
          val dx = dragged.worldX - anchor.endX
          val dy = dragged.worldY - anchor.endY
          val rad = -boneRot * (PI.toFloat() / 180f)
          val denom = (stageHeightPx * parent.worldScale).coerceAtLeast(1f)
          val localOx = (dx * cos(rad) - dy * sin(rad)) / denom
          val localOy = (dx * sin(rad) + dy * cos(rad)) / denom
          best = ProximityLinkCandidate(
            parentElementId = parent.element.id,
            parentName = parent.element.name,
            attachBone = bone,
            targetX = anchor.endX,
            targetY = anchor.endY,
            distancePx = dist,
            localOffsetX = localOx,
            localOffsetY = localOy,
            localRotationDeg = dragged.worldRotationDeg - boneRot,
          )
        }
      }
    }
    return best
  }

  /**
   * Converts a stage-space drag delta (dxPx, dyPx) into parent-bone local normalized offset delta
   * so already-linked objects can be adjusted smoothly without ever detaching from their parent.
   */
  fun stageDeltaToLinkLocalOffsetDelta(
    dxPx: Float,
    dyPx: Float,
    parentState: EvaluatedElementState,
    attachBone: AttachBone,
    stageHeightPx: Float,
  ): Pair<Float, Float> {
    val denom = (stageHeightPx * parentState.worldScale).coerceAtLeast(1f)
    return when (attachBone) {
      AttachBone.HAND_L, AttachBone.HAND_R, AttachBone.HEAD, AttachBone.TORSO -> {
        val anchorBone = parentState.evaluatedRig?.attachAnchor(attachBone)
        if (anchorBone != null) {
          val boneRot = when (attachBone) {
            AttachBone.HEAD, AttachBone.TORSO -> anchorBone.worldAngleDeg + 90f
            else -> anchorBone.worldAngleDeg
          }
          val rad = -boneRot * (PI.toFloat() / 180f)
          val localDx = (dxPx * cos(rad) - dyPx * sin(rad)) / denom
          val localDy = (dxPx * sin(rad) + dyPx * cos(rad)) / denom
          localDx to localDy
        } else {
          (dxPx / stageHeightPx.coerceAtLeast(1f)) to (dyPx / stageHeightPx.coerceAtLeast(1f))
        }
      }
      AttachBone.VEHICLE_SEAT, AttachBone.VEHICLE_HITCH -> {
        val rad = -parentState.worldRotationDeg * (PI.toFloat() / 180f)
        val rx = (dxPx * cos(rad) - dyPx * sin(rad)) / denom
        val ry = (dxPx * sin(rad) + dyPx * cos(rad)) / denom
        val fx = if (attachBone == AttachBone.VEHICLE_SEAT && parentState.flipX) -rx else rx
        fx to ry
      }
      AttachBone.VEHICLE_PUSH_HANDS -> (dxPx / denom) to (dyPx / denom)
      AttachBone.NONE -> 0f to 0f
    }
  }

  private data class TransitionMods(
    val worldX: Float,
    val worldY: Float,
    val worldScale: Float,
    val worldRot: Float,
    val opacity: Float,
    val wipeLeftFrac: Float,
    val wipeRightFrac: Float,
    val flashAlpha: Float,
    val dipAlpha: Float,
  )

  /**
   * Natural speaking cadence mouth cycle (~170ms per syllable) used whenever
   * Face -> Talking or Action -> Talking is active without a playing audio clip.
   */
  fun evaluateSyntheticTalkingMouth(timeMs: Long): MouthShape {
    val phase = ((timeMs.coerceAtLeast(0L) / 170L) % 8L).toInt()
    return when (phase) {
      0 -> MouthShape.CLOSED
      1 -> MouthShape.SMALL_OPEN
      2 -> MouthShape.WIDE_OPEN
      3 -> MouthShape.ROUND_O
      4 -> MouthShape.SMALL_OPEN
      5 -> MouthShape.SMILE_E
      6 -> MouthShape.WIDE_OPEN
      else -> MouthShape.CLOSED
    }
  }
}

object TimelineLanePlanner {

  fun overlaps(aStart: Long, aEnd: Long, bStart: Long, bEnd: Long): Boolean {
    return maxOf(aStart, bStart) < minOf(aEnd, bEnd)
  }

  fun hasOverlapOnLane(intervals: List<Pair<Long, Long>>, startMs: Long, endMs: Long): Boolean {
    return intervals.any { (s, e) -> overlaps(s, e, startMs, endMs) }
  }

  fun resolveElementLanes(elements: List<StageElement>): Map<String, Int> {
    val result = mutableMapOf<String, Int>()
    val occupied = mutableMapOf<Int, MutableList<Pair<Long, Long>>>()

    // Respect explicit non-negative lanes first, bumping to next non-overlapping lane if two overlap.
    elements.sortedWith(compareBy<StageElement>({ if (it.timelineLane >= 0) it.timelineLane else Int.MAX_VALUE }, { -it.zOrder }))
      .forEach { el ->
        if (el.timelineLane >= 0) {
          var lane = el.timelineLane
          while (occupied[lane]?.let { hasOverlapOnLane(it, el.startMs, el.endMs) } == true) {
            lane++
          }
          result[el.id] = lane
          occupied.getOrPut(lane) { mutableListOf() }.add(el.startMs to el.endMs)
        }
      }

    // Place unassigned elements ordered top-to-bottom by descending zOrder so higher zOrder sits higher.
    elements.filter { it.timelineLane < 0 }
      .sortedByDescending { it.zOrder }
      .forEach { el ->
        var lane = 0
        while (occupied[lane]?.let { hasOverlapOnLane(it, el.startMs, el.endMs) } == true) {
          lane++
        }
        result[el.id] = lane
        occupied.getOrPut(lane) { mutableListOf() }.add(el.startMs to el.endMs)
      }
    return result
  }

  /**
   * Synchronizes visual Z-order directly from timeline lane order:
   * lane 0 (top row in timeline) gets the highest zOrder (drawn on top),
   * higher lane numbers (lower rows) get lower zOrder (drawn behind).
   */
  fun syncZOrdersFromLanes(elements: List<StageElement>): List<StageElement> {
    if (elements.isEmpty()) return elements
    val laneMap = resolveElementLanes(elements)
    val ordered = elements.sortedWith(
      compareByDescending<StageElement> { laneMap[it.id] ?: 0 }
        .thenBy { it.zOrder }
        .thenBy { it.startMs },
    )
    return ordered.mapIndexed { idx, el ->
      val lane = laneMap[el.id] ?: el.timelineLane.coerceAtLeast(0)
      el.copy(timelineLane = lane, zOrder = idx)
    }
  }

  fun resolveAudioLanes(tracks: List<AudioClipTrack>): Map<String, Int> {
    val result = mutableMapOf<String, Int>()
    val occupied = mutableMapOf<Int, MutableList<Pair<Long, Long>>>()

    tracks.sortedBy { if (it.timelineLane >= 0) it.timelineLane else Int.MAX_VALUE }
      .forEach { tr ->
        if (tr.timelineLane >= 0) {
          var lane = tr.timelineLane
          while (occupied[lane]?.let { hasOverlapOnLane(it, tr.startMs, tr.endMs) } == true) {
            lane++
          }
          result[tr.id] = lane
          occupied.getOrPut(lane) { mutableListOf() }.add(tr.startMs to tr.endMs)
        }
      }

    tracks.filter { it.timelineLane < 0 }.forEach { tr ->
      var lane = 0
      while (occupied[lane]?.let { hasOverlapOnLane(it, tr.startMs, tr.endMs) } == true) {
        lane++
      }
      result[tr.id] = lane
      occupied.getOrPut(lane) { mutableListOf() }.add(tr.startMs to tr.endMs)
    }
    return result
  }

  fun pickLaneForNewElement(
    elements: List<StageElement>,
    preferredLane: Int?,
    startMs: Long,
    endMs: Long,
  ): Int {
    val laneMap = resolveElementLanes(elements)
    val intervalsByLane = mutableMapOf<Int, MutableList<Pair<Long, Long>>>()
    elements.forEach { el ->
      val lane = laneMap[el.id] ?: 0
      intervalsByLane.getOrPut(lane) { mutableListOf() }.add(el.startMs to el.endMs)
    }
    if (preferredLane != null && preferredLane >= 0) {
      val existing = intervalsByLane[preferredLane].orEmpty()
      if (!hasOverlapOnLane(existing, startMs, endMs)) return preferredLane
    }
    var lane = 0
    while (intervalsByLane[lane]?.let { hasOverlapOnLane(it, startMs, endMs) } == true) {
      lane++
    }
    return lane
  }

  fun pickLaneForNewAudio(
    tracks: List<AudioClipTrack>,
    preferredLane: Int?,
    startMs: Long,
    endMs: Long,
  ): Int {
    val laneMap = resolveAudioLanes(tracks)
    val intervalsByLane = mutableMapOf<Int, MutableList<Pair<Long, Long>>>()
    tracks.forEach { tr ->
      val lane = laneMap[tr.id] ?: 0
      intervalsByLane.getOrPut(lane) { mutableListOf() }.add(tr.startMs to tr.endMs)
    }
    if (preferredLane != null && preferredLane >= 0) {
      val existing = intervalsByLane[preferredLane].orEmpty()
      if (!hasOverlapOnLane(existing, startMs, endMs)) return preferredLane
    }
    var lane = 0
    while (intervalsByLane[lane]?.let { hasOverlapOnLane(it, startMs, endMs) } == true) {
      lane++
    }
    return lane
  }
}
