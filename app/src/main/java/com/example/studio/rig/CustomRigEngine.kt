package com.example.studio.rig

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import com.example.studio.model.BoneId
import com.example.studio.model.CustomRigDefinition
import com.example.studio.model.CustomRigMode
import com.example.studio.model.RigBoneNode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class SolvedRigBone(
  val node: RigBoneNode,
  val restStartX: Float,
  val restStartY: Float,
  val restEndX: Float,
  val restEndY: Float,
  val worldStartX: Float,
  val worldStartY: Float,
  val worldEndX: Float,
  val worldEndY: Float,
  val restAngleRad: Float,
  val worldAngleRad: Float,
  val deltaAngleRad: Float,
)

sealed interface RigHitResult {
  data class StartHandle(val boneId: String) : RigHitResult
  data class EndHandle(val boneId: String) : RigHitResult
  data class BoneBody(val boneId: String) : RigHitResult
}

/**
 * Freeform user-authored bone rig engine supporting both:
 * 1. **Full-Body PNG mode:** smooth 2D Linear Blend Skinning via [Canvas.drawBitmapMesh] over any
 *    arbitrary parent-child bone tree.
 * 2. **Multi-Part PNG mode:** individual PNG parts attached to any bone, inheriting full forward
 *    kinematics from parent bones.
 */
object CustomRigEngine {

  private const val DEG_TO_RAD = PI.toFloat() / 180f
  private const val RAD_TO_DEG = 180f / PI.toFloat()

  fun wrapDeg(deg: Float): Float {
    var a = deg
    while (a > 180f) a -= 360f
    while (a < -180f) a += 360f
    return a
  }

  /**
   * Translates both [start] and [end] of [node] by `(dxNorm, dyNorm)` while clamping inside
   * `[0.01f, 0.99f]` and preserving bone span wherever space allows.
   */
  fun translateBone(node: RigBoneNode, dxNorm: Float, dyNorm: Float): RigBoneNode {
    val minX = minOf(node.startXNorm, node.endXNorm)
    val maxX = maxOf(node.startXNorm, node.endXNorm)
    val minY = minOf(node.startYNorm, node.endYNorm)
    val maxY = maxOf(node.startYNorm, node.endYNorm)
    val clampedDx = dxNorm.coerceIn(0.01f - minX, 0.99f - maxX)
    val clampedDy = dyNorm.coerceIn(0.01f - minY, 0.99f - maxY)
    return node.copy(
      startXNorm = (node.startXNorm + clampedDx).coerceIn(0.01f, 0.99f),
      startYNorm = (node.startYNorm + clampedDy).coerceIn(0.01f, 0.99f),
      endXNorm = (node.endXNorm + clampedDx).coerceIn(0.01f, 0.99f),
      endYNorm = (node.endYNorm + clampedDy).coerceIn(0.01f, 0.99f),
    )
  }

  /** Returns the current rest-pose direction angle of [node] in degrees `(-180..180]`. */
  fun boneAngleDeg(node: RigBoneNode): Float {
    val dx = node.endXNorm - node.startXNorm
    val dy = node.endYNorm - node.startYNorm
    return wrapDeg(atan2(dy, dx) * RAD_TO_DEG)
  }

  /**
   * Rotates [node]'s tip (`end`) around its root (`start`) to [targetAngleDeg] while preserving
   * its exact normalized length.
   */
  fun rotateBoneToAngle(node: RigBoneNode, targetAngleDeg: Float): RigBoneNode {
    val len = hypot(node.endXNorm - node.startXNorm, node.endYNorm - node.startYNorm).coerceAtLeast(0.01f)
    val rad = wrapDeg(targetAngleDeg) * DEG_TO_RAD
    return node.copy(
      endXNorm = (node.startXNorm + cos(rad) * len).coerceIn(0.01f, 0.99f),
      endYNorm = (node.startYNorm + sin(rad) * len).coerceIn(0.01f, 0.99f),
    )
  }

  /** Rotates [node]'s tip around its root by [deltaDeg] while preserving bone length. */
  fun rotateBoneBy(node: RigBoneNode, deltaDeg: Float): RigBoneNode =
    rotateBoneToAngle(node, boneAngleDeg(node) + deltaDeg)

  /** Collects all descendant bone IDs under [rootId] to prevent parent-child cycles. */
  fun collectDescendantIds(bones: List<RigBoneNode>, rootId: String): Set<String> {
    val children = HashMap<String, MutableList<String>>()
    bones.forEach { b ->
      val pid = b.parentId ?: return@forEach
      children.getOrPut(pid) { mutableListOf() }.add(b.id)
    }
    val result = HashSet<String>()
    val stack = ArrayDeque<String>()
    children[rootId]?.forEach { stack.addLast(it) }
    while (stack.isNotEmpty()) {
      val id = stack.removeLast()
      if (result.add(id)) {
        children[id]?.forEach { stack.addLast(it) }
      }
    }
    return result
  }

  /**
   * Synchronizes every connected child bone's [startXNorm]/[startYNorm] to match its parent's
   * [endXNorm]/[endYNorm] while keeping the child's direction & length (or translating it cleanly).
   * Bones with `connectedToParent = false` or `parentId == null` are untouched.
   */
  fun syncConnectedBoneChain(bones: List<RigBoneNode>, changedId: String? = null): List<RigBoneNode> {
    if (bones.size <= 1) return bones
    val mutable = bones.associateBy { it.id }.toMutableMap()
    val childrenMap = HashMap<String, MutableList<RigBoneNode>>()
    bones.forEach { b ->
      val pid = b.parentId ?: return@forEach
      childrenMap.getOrPut(pid) { mutableListOf() }.add(b)
    }
    val visited = HashSet<String>()

    fun propagate(parentId: String) {
      if (!visited.add(parentId)) return
      val parent = mutable[parentId] ?: return
      val kids = childrenMap[parentId] ?: return
      for (kid in kids) {
        val currentKid = mutable[kid.id] ?: continue
        if (currentKid.connectedToParent) {
          val dx = parent.endXNorm - currentKid.startXNorm
          val dy = parent.endYNorm - currentKid.startYNorm
          if (abs(dx) > 0.0001f || abs(dy) > 0.0001f) {
            mutable[kid.id] = currentKid.copy(
              startXNorm = parent.endXNorm.coerceIn(0.01f, 0.99f),
              startYNorm = parent.endYNorm.coerceIn(0.01f, 0.99f),
              endXNorm = (currentKid.endXNorm + dx).coerceIn(0.01f, 0.99f),
              endYNorm = (currentKid.endYNorm + dy).coerceIn(0.01f, 0.99f),
            )
          }
        }
        propagate(kid.id)
      }
    }

    if (changedId != null && mutable.containsKey(changedId)) {
      propagate(changedId)
    } else {
      bones.filter { it.parentId == null || !mutable.containsKey(it.parentId) }.forEach {
        propagate(it.id)
      }
    }
    return bones.map { mutable[it.id] ?: it }
  }

  /**
   * Computes a new connected child bone starting right at [parent]'s tip (`end`) pointing slightly
   * outward along the parent's direction.
   */
  fun createConnectedChildBone(
    parent: RigBoneNode,
    id: String,
    name: String,
    lengthNorm: Float = 0.14f,
    layerOrder: Int = parent.layerOrder,
    swayAmountDeg: Float = 0f,
    swaySpeed: Float = 1.0f,
    connectedToParent: Boolean = true,
  ): RigBoneNode {
    val rad = boneAngleDeg(parent) * DEG_TO_RAD
    val sx = parent.endXNorm.coerceIn(0.01f, 0.99f)
    val sy = parent.endYNorm.coerceIn(0.01f, 0.99f)
    val ex = (sx + cos(rad) * lengthNorm).coerceIn(0.02f, 0.98f)
    val ey = (sy + sin(rad) * lengthNorm).coerceIn(0.02f, 0.98f)
    return RigBoneNode(
      id = id,
      name = name,
      parentId = parent.id,
      startXNorm = sx,
      startYNorm = sy,
      endXNorm = ex,
      endYNorm = ey,
      influenceNorm = 0.16f,
      layerOrder = layerOrder,
      standardRole = null,
      connectedToParent = connectedToParent,
      swayAmountDeg = swayAmountDeg,
      swaySpeed = swaySpeed,
    )
  }

  /** Translates a single bone AND cascades any connected children along with it. */
  fun translateBoneWithConnectedChildren(
    bones: List<RigBoneNode>,
    boneId: String,
    dxNorm: Float,
    dyNorm: Float,
  ): List<RigBoneNode> {
    val target = bones.firstOrNull { it.id == boneId } ?: return bones
    val moved = translateBone(target, dxNorm, dyNorm)
    val updated = bones.map { if (it.id == boneId) moved else it }
    return syncConnectedBoneChain(updated, boneId)
  }

  /** Computes chain depth of a bone among free/sway bones for cascading wave lag. */
  private fun freeBoneChainDepth(node: RigBoneNode, byId: Map<String, RigBoneNode>): Int {
    var depth = 0
    var curr: RigBoneNode? = node
    val seen = HashSet<String>()
    while (curr?.parentId != null && seen.add(curr.id)) {
      val p = byId[curr.parentId] ?: break
      if (p.standardRole != null) break
      depth++
      curr = p
    }
    return depth
  }



  /** Computes the character frame rect inside the stage given bottom-center anchor & height. */
  fun computeRigFrame(
    anchorX: Float,
    anchorY: Float,
    charHeightPx: Float,
    aspect: Float,
  ): RectF {
    val safeH = charHeightPx.coerceAtLeast(32f)
    val safeAspect = aspect.coerceIn(0.32f, 2.2f)
    val drawW = safeH * safeAspect
    return RectF(
      anchorX - drawW * 0.5f,
      anchorY - safeH,
      anchorX + drawW * 0.5f,
      anchorY,
    )
  }

  /**
   * Solves forward kinematics for an arbitrary parent->child [RigBoneNode] hierarchy.
   * Rest pose sits in [frame] (`0..1` normalized coords). If [pose] is supplied, bones with a
   * [RigBoneNode.standardRole] smoothly inherit animation angles; [testRotOffsetsDeg] adds
   * direct manual rotation per bone ID (used in the Custom Rig Editor Pose Test mode).
   */
  fun solveWorldBones(
    def: CustomRigDefinition,
    frame: RectF,
    flipX: Boolean = false,
    pose: SkeletonPose? = null,
    testRotOffsetsDeg: Map<String, Float> = emptyMap(),
    timeMs: Long = 0L,
    speedMultiplier: Float = 1.0f,
  ): Map<String, SolvedRigBone> {
    if (def.bones.isEmpty()) return emptyMap()
    val byId = def.bones.associateBy { it.id }
    val solved = LinkedHashMap<String, SolvedRigBone>(def.bones.size)
    val visiting = HashSet<String>()
    val frameW = frame.width().coerceAtLeast(16f)
    val frameH = frame.height().coerceAtLeast(16f)
    val midX = frame.centerX()

    fun restPt(nx: Float, ny: Float): Pair<Float, Float> {
      val rx = frame.left + nx * frameW
      val ry = frame.top + ny * frameH
      return (if (flipX) midX - (rx - midX) else rx) to ry
    }

    fun localAnimDeltaRad(node: RigBoneNode): Float {
      val manualDeg = testRotOffsetsDeg[node.id] ?: 0f
      val poseDeg = if (pose != null && node.standardRole != null) {
        when (node.standardRole) {
          BoneId.TORSO -> pose.torsoAngleDeg * 0.65f
          BoneId.NECK -> pose.headAngleDeg * 0.30f
          BoneId.HEAD -> pose.headAngleDeg * 0.65f
          BoneId.UPPER_ARM_L -> pose.upperArmLDeg
          BoneId.LOWER_ARM_L -> pose.lowerArmLDeg
          BoneId.HAND_L -> pose.handLDeg * 0.7f
          BoneId.UPPER_ARM_R -> pose.upperArmRDeg
          BoneId.LOWER_ARM_R -> pose.lowerArmRDeg
          BoneId.HAND_R -> pose.handRDeg * 0.7f
          BoneId.UPPER_LEG_L -> pose.upperLegLDeg
          BoneId.LOWER_LEG_L -> pose.lowerLegLDeg
          BoneId.FOOT_L -> pose.footLDeg * 0.6f
          BoneId.UPPER_LEG_R -> pose.upperLegRDeg
          BoneId.LOWER_LEG_R -> pose.lowerLegRDeg
          BoneId.FOOT_R -> pose.footRDeg * 0.6f
        }
      } else if (node.parentId != null && (pose != null || node.swayAmountDeg > 0.05f)) {
        // Free / hair / dupatta / tail bones use per-bone sway speed, amount, and cascading wave lag
        val depth = freeBoneChainDepth(node, byId)
        val effAmp = if (node.swayAmountDeg > 0.01f) node.swayAmountDeg else if (pose != null) 6f else 0f
        val effSpeed = node.swaySpeed.coerceIn(0f, 3.5f) * speedMultiplier.coerceIn(0.25f, 4f)
        val phaseLag = depth * 0.78f
        val chainGain = 1f + (depth * 0.32f).coerceAtMost(1.2f)
        val seedPhase = (node.id.hashCode() and 0xFF) * 0.04f
        val primaryWave = sin((timeMs * 0.0042f * effSpeed) - phaseLag + seedPhase)
        val gustWave = sin((timeMs * 0.0019f * effSpeed) - phaseLag * 0.6f + seedPhase * 1.7f) * 0.3f
        (primaryWave + gustWave) * effAmp * chainGain
      } else 0f
      val rawDeg = manualDeg + poseDeg
      return (if (flipX) -rawDeg else rawDeg) * DEG_TO_RAD
    }

    fun solveOne(node: RigBoneNode): SolvedRigBone {
      solved[node.id]?.let { return it }
      if (!visiting.add(node.id)) {
        // Guard against accidental cycles in parent links
        val (rsx, rsy) = restPt(node.startXNorm, node.startYNorm)
        val (rex, rey) = restPt(node.endXNorm, node.endYNorm)
        val ra = atan2(rey - rsy, rex - rsx)
        return SolvedRigBone(node, rsx, rsy, rex, rey, rsx, rsy, rex, rey, ra, ra, 0f)
      }

      val (rsx, rsy) = restPt(node.startXNorm, node.startYNorm)
      val (rex, rey) = restPt(node.endXNorm, node.endYNorm)
      val restDx = rex - rsx
      val restDy = rey - rsy
      val restAngle = atan2(restDy, restDx)

      val parent = node.parentId?.let { byId[it] }?.let { solveOne(it) }
      val hipBobY = if (pose != null && parent == null) pose.hipOffsetY * frameH * 0.55f else 0f
      val hipBobX = if (pose != null && parent == null) pose.hipOffsetX * frameW * (if (flipX) -0.45f else 0.45f) else 0f

      val wsx: Float
      val wsy: Float
      val inheritedDelta: Float
      if (parent == null) {
        wsx = rsx + hipBobX
        wsy = rsy + hipBobY
        inheritedDelta = 0f
      } else if (node.connectedToParent && hypot(rsx - parent.restEndX, rsy - parent.restEndY) <= frameW.coerceAtLeast(frameH) * 0.06f) {
        // Blender-style single-point joint lock: connected child start stays locked directly to parent end
        wsx = parent.worldEndX
        wsy = parent.worldEndY
        inheritedDelta = parent.deltaAngleRad
      } else {
        // Keep Offset mode (or legacy separated joints): rigidly transform rest start by parent's transform
        val relX = rsx - parent.restStartX
        val relY = rsy - parent.restStartY
        val cp = cos(parent.deltaAngleRad)
        val sp = sin(parent.deltaAngleRad)
        wsx = parent.worldStartX + (relX * cp - relY * sp)
        wsy = parent.worldStartY + (relX * sp + relY * cp)
        inheritedDelta = parent.deltaAngleRad
      }

      val totalDelta = inheritedDelta + localAnimDeltaRad(node)
      val cd = cos(totalDelta)
      val sd = sin(totalDelta)
      val wex = wsx + (restDx * cd - restDy * sd)
      val wey = wsy + (restDx * sd + restDy * cd)
      val worldAngle = atan2(wey - wsy, wex - wsx)

      val res = SolvedRigBone(
        node = node,
        restStartX = rsx,
        restStartY = rsy,
        restEndX = rex,
        restEndY = rey,
        worldStartX = wsx,
        worldStartY = wsy,
        worldEndX = wex,
        worldEndY = wey,
        restAngleRad = restAngle,
        worldAngleRad = worldAngle,
        deltaAngleRad = totalDelta,
      )
      visiting.remove(node.id)
      solved[node.id] = res
      return res
    }

    def.bones.forEach { solveOne(it) }
    return solved
  }

  /**
   * Pure-math 2D Linear Blend Skinning vertex generator for Full-Body PNGs.
   * Uses smooth inverse-distance falloff to each bone segment scaled by [RigBoneNode.influenceNorm].
   */
  fun computeCustomRigMeshVertices(
    def: CustomRigDefinition,
    solved: Map<String, SolvedRigBone>,
    frame: RectF,
    cols: Int = def.meshCols.coerceIn(6, 24),
    rows: Int = def.meshRows.coerceIn(8, 28),
  ): FloatArray? {
    val boneList = def.bones.mapNotNull { solved[it.id] }
    if (boneList.isEmpty()) return null

    val frameW = frame.width().coerceAtLeast(16f)
    val frameH = frame.height().coerceAtLeast(16f)
    val maxDim = maxOf(frameW, frameH)
    val verts = FloatArray((cols + 1) * (rows + 1) * 2)
    val weights = FloatArray(boneList.size)
    var idx = 0

    for (r in 0..rows) {
      val v = r.toFloat() / rows.toFloat()
      val py = frame.top + v * frameH
      for (c in 0..cols) {
        val u = c.toFloat() / cols.toFloat()
        val px = frame.left + u * frameW

        var wSum = 0f
        for (i in boneList.indices) {
          val b = boneList[i]
          val d = pointToSegmentDist(px, py, b.restStartX, b.restStartY, b.restEndX, b.restEndY)
          val radius = (b.node.influenceNorm.coerceIn(0.05f, 0.90f) * maxDim).coerceAtLeast(12f)
          // Smooth Gaussian-like inverse weight with strong locality near the bone
          val normD = d / radius
          val w = 1f / (0.04f + normD * normD * normD * normD + normD * normD)
          weights[i] = w
          wSum += w
        }

        if (wSum <= 0.00001f) {
          verts[idx++] = px
          verts[idx++] = py
        } else {
          var ox = 0f
          var oy = 0f
          for (i in boneList.indices) {
            val w = weights[i] / wSum
            val b = boneList[i]
            val rx = px - b.restStartX
            val ry = py - b.restStartY
            val cd = cos(b.deltaAngleRad)
            val sd = sin(b.deltaAngleRad)
            val tx = b.worldStartX + (rx * cd - ry * sd)
            val ty = b.worldStartY + (rx * sd + ry * cd)
            ox += tx * w
            oy += ty * w
          }
          verts[idx++] = ox
          verts[idx++] = oy
        }
      }
    }
    return verts
  }

  /**
   * Renders a Custom Rig character on Android [Canvas] — Full-Body skinned mesh and/or
   * bone-attached Multi-Part PNGs sorted by [RigBoneNode.layerOrder].
   */
  fun drawCustomRigCharacter(
    canvas: Canvas,
    def: CustomRigDefinition,
    charHeightPx: Float,
    anchorX: Float,
    anchorY: Float,
    alphaInt: Int,
    flipX: Boolean = false,
    pose: SkeletonPose? = null,
    testRotOffsetsDeg: Map<String, Float> = emptyMap(),
    timeMs: Long = 0L,
    speedMultiplier: Float = 1.0f,
  ): Pair<RectF, Map<String, SolvedRigBone>> {
    val fullBmp: Bitmap? = if (!def.fullBodyImagePath.isNullOrBlank()) {
      CustomSpriteSheetCache.loadPartBitmap(def.fullBodyImagePath)?.takeIf { !it.isRecycled && it.width > 0 && it.height > 0 }
    } else null

    val aspect = if (fullBmp != null) {
      (fullBmp.width.toFloat() / fullBmp.height.coerceAtLeast(1).toFloat()).coerceIn(0.35f, 2.0f)
    } else {
      0.85f
    }

    val frame = computeRigFrame(anchorX, anchorY, charHeightPx, aspect)
    val solved = solveWorldBones(def, frame, flipX, pose, testRotOffsetsDeg, timeMs, speedMultiplier)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = alphaInt }

    // 1. Draw behind-body multi-part PNGs (layerOrder < 0)
    def.bones
      .filter { it.visible && it.hasPartPng() && it.layerOrder < 0 }
      .sortedBy { it.layerOrder }
      .forEach { node ->
        solved[node.id]?.let { sb -> drawBoneAttachedPart(canvas, frame, sb, charHeightPx, flipX, paint) }
      }

    // 2. Draw Full-Body smooth skinned mesh PNG
    if (fullBmp != null && def.mode == CustomRigMode.FULL_BODY) {
      val cols = def.meshCols.coerceIn(6, 24)
      val rows = def.meshRows.coerceIn(8, 28)
      val verts = computeCustomRigMeshVertices(def, solved, frame, cols, rows)
      if (verts != null) {
        // Flip texture UV horizontally when flipX is true by mirroring the vertex grid columns
        if (flipX) {
          val stride = (cols + 1) * 2
          for (r in 0..rows) {
            val rowOff = r * stride
            for (c in 0 until (cols + 1) / 2) {
              val iL = rowOff + c * 2
              val iR = rowOff + (cols - c) * 2
              val tx = verts[iL]; val ty = verts[iL + 1]
              verts[iL] = verts[iR]; verts[iL + 1] = verts[iR + 1]
              verts[iR] = tx; verts[iR + 1] = ty
            }
          }
        }
        val meshDrawn = runCatching {
          canvas.drawBitmapMesh(fullBmp, cols, rows, verts, 0, null, 0, paint)
        }.isSuccess
        if (!meshDrawn) {
          canvas.drawBitmap(fullBmp, null, frame, paint)
        }
      } else {
        canvas.save()
        if (flipX) {
          canvas.translate(frame.centerX(), 0f)
          canvas.scale(-1f, 1f)
          canvas.translate(-frame.centerX(), 0f)
        }
        canvas.drawBitmap(fullBmp, null, frame, paint)
        canvas.restore()
      }
    }

    // 3. Draw front / main multi-part PNGs (layerOrder >= 0)
    def.bones
      .filter { it.visible && it.hasPartPng() && it.layerOrder >= 0 }
      .sortedBy { it.layerOrder }
      .forEach { node ->
        solved[node.id]?.let { sb -> drawBoneAttachedPart(canvas, frame, sb, charHeightPx, flipX, paint) }
      }

    return frame to solved
  }

  private fun drawBoneAttachedPart(
    canvas: Canvas,
    frame: RectF,
    sb: SolvedRigBone,
    charHeightPx: Float,
    flipX: Boolean,
    paint: Paint,
  ) {
    val node = sb.node
    val bmp = CustomSpriteSheetCache.loadPartBitmap(node.partImagePath) ?: return
    val bmpAspect = (bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()).coerceIn(0.18f, 4.0f)
    // Fixed character-proportional base size: bone length/stretch edits NEVER resize or stretch the PNG!
    val basePartH = (charHeightPx * 0.28f).coerceAtLeast(24f)
    val drawH = basePartH * node.partScale.coerceIn(0.15f, 12.0f)
    val drawW = drawH * bmpAspect

    val hasFrozenAnchor = node.pngAnchorXNorm != null && node.pngAnchorYNorm != null
    val animShiftX = sb.worldStartX - sb.restStartX
    val animShiftY = sb.worldStartY - sb.restStartY
    val anchorX = if (hasFrozenAnchor) {
      val axNorm = node.pngAnchorXNorm!!
      val rx = frame.left + axNorm * frame.width()
      val mirrored = if (flipX) frame.centerX() - (rx - frame.centerX()) else rx
      mirrored + animShiftX
    } else {
      sb.worldStartX
    }
    val anchorY = if (hasFrozenAnchor) {
      val ayNorm = node.pngAnchorYNorm!!
      frame.top + ayNorm * frame.height() + animShiftY
    } else {
      sb.worldStartY
    }

    val rawRestDeg = node.pngBaseAngleDeg ?: (sb.restAngleRad * RAD_TO_DEG)
    val mirroredRestDeg = if (node.pngBaseAngleDeg != null && flipX) {
      wrapDeg(180f - rawRestDeg)
    } else {
      rawRestDeg
    }
    val angleDeg = mirroredRestDeg + (sb.deltaAngleRad * RAD_TO_DEG)
    // Upward-pointing rest bones (e.g., Torso, Neck, Head) have angle around -90° (-175°..-5°).
    // Align them with +90° offset so imported PNGs stand UPRIGHT at 0° rotation instead of flipping 180°!
    val isUpwardRest = if (node.pngBaseAngleDeg != null) {
      rawRestDeg in -175f..-5f
    } else {
      node.endYNorm < node.startYNorm
    }
    val shiftX = node.partOffsetXNorm * charHeightPx * 0.45f
    val shiftY = node.partOffsetYNorm * charHeightPx * 0.45f

    canvas.save()
    canvas.translate(anchorX, anchorY)
    canvas.rotate(if (isUpwardRest) angleDeg + 90f else angleDeg - 90f)
    if (flipX) canvas.scale(-1f, 1f)
    canvas.translate(shiftX, shiftY)
    // Rotate BEFORE partFlipH so pinch-rotate always matches finger direction!
    canvas.rotate(node.partRotationDeg)
    if (node.partFlipH) canvas.scale(-1f, 1f)
    val left = -drawW * node.partPivotX
    val right = drawW * (1f - node.partPivotX)
    val top = if (isUpwardRest) -drawH * (1f - node.partPivotY) else -drawH * node.partPivotY
    val bottom = if (isUpwardRest) drawH * node.partPivotY else drawH * (1f - node.partPivotY)
    canvas.drawBitmap(bmp, null, RectF(left, top, right, bottom), paint)
    canvas.restore()
  }

  /** Draws bone lines, parent-child dashes, start/end draggable joints, and influence circle. */
  fun drawCustomRigOverlay(
    canvas: Canvas,
    def: CustomRigDefinition,
    frame: RectF,
    solved: Map<String, SolvedRigBone>,
    selectedBoneId: String?,
    showInfluence: Boolean,
  ) {
    val maxDim = maxOf(frame.width(), frame.height()).coerceAtLeast(32f)
    val lineStroke = (maxDim * 0.0085f).coerceIn(2.5f, 6f)

    val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 2f
      color = Color.argb(90, 148, 163, 184)
      pathEffect = DashPathEffect(floatArrayOf(10f, 8f), 0f)
    }
    canvas.drawRect(frame, framePaint)

    val linkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = (lineStroke * 0.65f).coerceAtLeast(1.6f)
      color = Color.argb(145, 192, 132, 252)
      pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
    }

    val bonePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
      strokeWidth = lineStroke
      color = Color.argb(215, 226, 232, 240)
    }
    val selBonePaint = Paint(bonePaint).apply {
      strokeWidth = lineStroke * 1.45f
      color = Color.rgb(34, 211, 238)
    }
    val startDotFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.rgb(34, 211, 238)
    }
    val endDotFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.rgb(251, 191, 36)
    }
    val dotOutline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = (lineStroke * 0.65f).coerceAtLeast(2f)
      color = Color.rgb(15, 23, 42)
    }
    val infFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.argb(34, 34, 211, 238)
    }
    val infStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 2f
      color = Color.argb(135, 34, 211, 238)
      pathEffect = DashPathEffect(floatArrayOf(10f, 8f), 0f)
    }
    val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(248, 250, 252)
      textSize = (maxDim * 0.032f).coerceIn(18f, 30f)
      setShadowLayer(4f, 0f, 2f, Color.BLACK)
    }

    // Draw influence ring for selected bone in Full-Body mode
    if (showInfluence && selectedBoneId != null) {
      solved[selectedBoneId]?.let { sb ->
        val mx = (sb.worldStartX + sb.worldEndX) * 0.5f
        val my = (sb.worldStartY + sb.worldEndY) * 0.5f
        val r = (sb.node.influenceNorm.coerceIn(0.05f, 0.90f) * maxDim)
        canvas.drawCircle(mx, my, r, infFill)
        canvas.drawCircle(mx, my, r, infStroke)
      }
    }

    // Draw parent->child connector dashes first
    def.bones.forEach { node ->
      val pId = node.parentId ?: return@forEach
      val p = solved[pId] ?: return@forEach
      val c = solved[node.id] ?: return@forEach
      if (hypot(c.worldStartX - p.worldEndX, c.worldStartY - p.worldEndY) > 6f) {
        canvas.drawLine(p.worldEndX, p.worldEndY, c.worldStartX, c.worldStartY, linkPaint)
      }
    }

    // Draw bone shafts & single-point joint handles (connected children share parent's tip handle!)
    def.bones.forEach { node ->
      val sb = solved[node.id] ?: return@forEach
      val isSel = node.id == selectedBoneId
      canvas.drawLine(sb.worldStartX, sb.worldStartY, sb.worldEndX, sb.worldEndY, if (isSel) selBonePaint else bonePaint)

      val parentSolved = node.parentId?.let { solved[it] }
      val sharesParentTip = node.connectedToParent && parentSolved != null &&
        hypot(sb.worldStartX - parentSolved.worldEndX, sb.worldStartY - parentSolved.worldEndY) <= 8f

      val sr = if (isSel) (maxDim * 0.025f).coerceIn(9f, 18f) else (maxDim * 0.017f).coerceIn(6f, 12f)
      val er = if (isSel) (maxDim * 0.023f).coerceIn(8f, 16f) else (maxDim * 0.015f).coerceIn(5.5f, 11f)
      if (!sharesParentTip) {
        canvas.drawCircle(sb.worldStartX, sb.worldStartY, sr, startDotFill)
        canvas.drawCircle(sb.worldStartX, sb.worldStartY, sr, dotOutline)
      }
      canvas.drawCircle(sb.worldEndX, sb.worldEndY, er, endDotFill)
      canvas.drawCircle(sb.worldEndX, sb.worldEndY, er, dotOutline)

      if (isSel) {
        canvas.drawText(node.name, sb.worldEndX + er + 8f, sb.worldEndY + 6f, labelPaint)
      }
    }
  }

  /** Hit-tests bone handles inside canvas coordinates. */
  fun hitTestRigHandle(
    touchX: Float,
    touchY: Float,
    solved: Map<String, SolvedRigBone>,
    handleRadiusPx: Float = 42f,
  ): RigHitResult? {
    // 1. Prefer end handles; only hit start handle if bone is root or disconnected (single-point style!)
    var bestDist = handleRadiusPx
    var best: RigHitResult? = null
    solved.values.forEach { sb ->
      val dEnd = hypot(touchX - sb.worldEndX, touchY - sb.worldEndY)
      if (dEnd < bestDist) {
        bestDist = dEnd
        best = RigHitResult.EndHandle(sb.node.id)
      }
      val parentSolved = sb.node.parentId?.let { solved[it] }
      val sharesParentTip = sb.node.connectedToParent && parentSolved != null &&
        hypot(sb.worldStartX - parentSolved.worldEndX, sb.worldStartY - parentSolved.worldEndY) <= 8f
      if (!sharesParentTip) {
        val dStart = hypot(touchX - sb.worldStartX, touchY - sb.worldStartY)
        if (dStart < bestDist) {
          bestDist = dStart
          best = RigHitResult.StartHandle(sb.node.id)
        }
      }
    }
    if (best != null) return best

    // 2. Fallback to bone shaft proximity
    var bestLineDist = handleRadiusPx * 0.85f
    solved.values.forEach { sb ->
      val d = pointToSegmentDist(touchX, touchY, sb.worldStartX, sb.worldStartY, sb.worldEndX, sb.worldEndY)
      if (d < bestLineDist) {
        bestLineDist = d
        best = RigHitResult.BoneBody(sb.node.id)
      }
    }
    return best
  }

  private fun pointToSegmentDist(px: Float, py: Float, ax: Float, ay: Float, bx: Float, by: Float): Float {
    val dx = bx - ax
    val dy = by - ay
    val lenSq = dx * dx + dy * dy
    if (lenSq < 0.0001f) return hypot(px - ax, py - ay)
    val t = (((px - ax) * dx + (py - ay) * dy) / lenSq).coerceIn(0f, 1f)
    return hypot(px - (ax + t * dx), py - (ay + t * dy))
  }

  fun defaultHumanRigNodes(): List<RigBoneNode> = listOf(
    RigBoneNode(id = "torso", name = "Torso", parentId = null, startXNorm = 0.50f, startYNorm = 0.56f, endXNorm = 0.50f, endYNorm = 0.34f, influenceNorm = 0.25f, layerOrder = 2, standardRole = BoneId.TORSO, connectedToParent = false),
    RigBoneNode(id = "neck", name = "Neck", parentId = "torso", startXNorm = 0.50f, startYNorm = 0.34f, endXNorm = 0.50f, endYNorm = 0.27f, influenceNorm = 0.14f, layerOrder = 1, standardRole = BoneId.NECK, connectedToParent = true),
    RigBoneNode(id = "head", name = "Head", parentId = "neck", startXNorm = 0.50f, startYNorm = 0.27f, endXNorm = 0.50f, endYNorm = 0.09f, influenceNorm = 0.24f, layerOrder = 4, standardRole = BoneId.HEAD, connectedToParent = true),
    // Connector shoulder bones (Blender-style single-point chain from torso tip -> arm start)
    RigBoneNode(id = "shoulder_l", name = "L Shoulder", parentId = "torso", startXNorm = 0.50f, startYNorm = 0.34f, endXNorm = 0.37f, endYNorm = 0.36f, influenceNorm = 0.13f, layerOrder = 0, standardRole = null, connectedToParent = true, swayAmountDeg = 0f),
    RigBoneNode(id = "arm_l_u", name = "L Upper Arm", parentId = "shoulder_l", startXNorm = 0.37f, startYNorm = 0.36f, endXNorm = 0.26f, endYNorm = 0.49f, influenceNorm = 0.17f, layerOrder = 0, standardRole = BoneId.UPPER_ARM_L, connectedToParent = true),
    RigBoneNode(id = "arm_l_l", name = "L Forearm", parentId = "arm_l_u", startXNorm = 0.26f, startYNorm = 0.49f, endXNorm = 0.18f, endYNorm = 0.62f, influenceNorm = 0.15f, layerOrder = 0, standardRole = BoneId.LOWER_ARM_L, connectedToParent = true),
    RigBoneNode(id = "hand_l", name = "L Hand", parentId = "arm_l_l", startXNorm = 0.18f, startYNorm = 0.62f, endXNorm = 0.14f, endYNorm = 0.69f, influenceNorm = 0.12f, layerOrder = 0, standardRole = BoneId.HAND_L, connectedToParent = true),
    RigBoneNode(id = "shoulder_r", name = "R Shoulder", parentId = "torso", startXNorm = 0.50f, startYNorm = 0.34f, endXNorm = 0.63f, endYNorm = 0.36f, influenceNorm = 0.13f, layerOrder = 5, standardRole = null, connectedToParent = true, swayAmountDeg = 0f),
    RigBoneNode(id = "arm_r_u", name = "R Upper Arm", parentId = "shoulder_r", startXNorm = 0.63f, startYNorm = 0.36f, endXNorm = 0.74f, endYNorm = 0.49f, influenceNorm = 0.17f, layerOrder = 5, standardRole = BoneId.UPPER_ARM_R, connectedToParent = true),
    RigBoneNode(id = "arm_r_l", name = "R Forearm", parentId = "arm_r_u", startXNorm = 0.74f, startYNorm = 0.49f, endXNorm = 0.82f, endYNorm = 0.62f, influenceNorm = 0.15f, layerOrder = 5, standardRole = BoneId.LOWER_ARM_R, connectedToParent = true),
    RigBoneNode(id = "hand_r", name = "R Hand", parentId = "arm_r_l", startXNorm = 0.82f, startYNorm = 0.62f, endXNorm = 0.86f, endYNorm = 0.69f, influenceNorm = 0.12f, layerOrder = 5, standardRole = BoneId.HAND_R, connectedToParent = true),
    // Connector hip bones (keep offset from torso base cleanly connected at hip joint)
    RigBoneNode(id = "hip_l", name = "L Hip", parentId = "torso", startXNorm = 0.50f, startYNorm = 0.56f, endXNorm = 0.43f, endYNorm = 0.56f, influenceNorm = 0.14f, layerOrder = -1, standardRole = null, connectedToParent = false, swayAmountDeg = 0f),
    RigBoneNode(id = "leg_l_u", name = "L Thigh", parentId = "hip_l", startXNorm = 0.43f, startYNorm = 0.56f, endXNorm = 0.41f, endYNorm = 0.74f, influenceNorm = 0.19f, layerOrder = -1, standardRole = BoneId.UPPER_LEG_L, connectedToParent = true),
    RigBoneNode(id = "leg_l_l", name = "L Shin", parentId = "leg_l_u", startXNorm = 0.41f, startYNorm = 0.74f, endXNorm = 0.40f, endYNorm = 0.90f, influenceNorm = 0.17f, layerOrder = -1, standardRole = BoneId.LOWER_LEG_L, connectedToParent = true),
    RigBoneNode(id = "foot_l", name = "L Foot", parentId = "leg_l_l", startXNorm = 0.40f, startYNorm = 0.90f, endXNorm = 0.34f, endYNorm = 0.96f, influenceNorm = 0.13f, layerOrder = -1, standardRole = BoneId.FOOT_L, connectedToParent = true),
    RigBoneNode(id = "hip_r", name = "R Hip", parentId = "torso", startXNorm = 0.50f, startYNorm = 0.56f, endXNorm = 0.57f, endYNorm = 0.56f, influenceNorm = 0.14f, layerOrder = 1, standardRole = null, connectedToParent = false, swayAmountDeg = 0f),
    RigBoneNode(id = "leg_r_u", name = "R Thigh", parentId = "hip_r", startXNorm = 0.57f, startYNorm = 0.56f, endXNorm = 0.59f, endYNorm = 0.74f, influenceNorm = 0.19f, layerOrder = 1, standardRole = BoneId.UPPER_LEG_R, connectedToParent = true),
    RigBoneNode(id = "leg_r_l", name = "R Shin", parentId = "leg_r_u", startXNorm = 0.59f, startYNorm = 0.74f, endXNorm = 0.60f, endYNorm = 0.90f, influenceNorm = 0.17f, layerOrder = 1, standardRole = BoneId.LOWER_LEG_R, connectedToParent = true),
    RigBoneNode(id = "foot_r", name = "R Foot", parentId = "leg_r_l", startXNorm = 0.60f, startYNorm = 0.90f, endXNorm = 0.66f, endYNorm = 0.96f, influenceNorm = 0.13f, layerOrder = 1, standardRole = BoneId.FOOT_R, connectedToParent = true),
  )

  fun defaultAnimalRigNodes(): List<RigBoneNode> = listOf(
    RigBoneNode(id = "body", name = "Body", parentId = null, startXNorm = 0.32f, startYNorm = 0.50f, endXNorm = 0.66f, endYNorm = 0.48f, influenceNorm = 0.28f, layerOrder = 2, standardRole = BoneId.TORSO),
    RigBoneNode(id = "neck", name = "Neck", parentId = "body", startXNorm = 0.66f, startYNorm = 0.48f, endXNorm = 0.78f, endYNorm = 0.35f, influenceNorm = 0.18f, layerOrder = 3, standardRole = BoneId.NECK),
    RigBoneNode(id = "head", name = "Head", parentId = "neck", startXNorm = 0.78f, startYNorm = 0.35f, endXNorm = 0.90f, endYNorm = 0.31f, influenceNorm = 0.22f, layerOrder = 4, standardRole = BoneId.HEAD),
    RigBoneNode(id = "tail", name = "Tail", parentId = "body", startXNorm = 0.32f, startYNorm = 0.50f, endXNorm = 0.12f, endYNorm = 0.42f, influenceNorm = 0.16f, layerOrder = -1, standardRole = null),
    RigBoneNode(id = "leg_fl", name = "Front Leg L", parentId = "body", startXNorm = 0.60f, startYNorm = 0.52f, endXNorm = 0.62f, endYNorm = 0.88f, influenceNorm = 0.16f, layerOrder = -1, standardRole = BoneId.UPPER_ARM_L),
    RigBoneNode(id = "leg_fr", name = "Front Leg R", parentId = "body", startXNorm = 0.66f, startYNorm = 0.52f, endXNorm = 0.70f, endYNorm = 0.89f, influenceNorm = 0.16f, layerOrder = 3, standardRole = BoneId.UPPER_ARM_R),
    RigBoneNode(id = "leg_bl", name = "Back Leg L", parentId = "body", startXNorm = 0.34f, startYNorm = 0.53f, endXNorm = 0.32f, endYNorm = 0.88f, influenceNorm = 0.17f, layerOrder = -1, standardRole = BoneId.UPPER_LEG_L),
    RigBoneNode(id = "leg_br", name = "Back Leg R", parentId = "body", startXNorm = 0.40f, startYNorm = 0.53f, endXNorm = 0.41f, endYNorm = 0.89f, influenceNorm = 0.17f, layerOrder = 3, standardRole = BoneId.UPPER_LEG_R),
  )

  fun defaultBirdRigNodes(): List<RigBoneNode> = listOf(
    RigBoneNode(id = "body", name = "Body", parentId = null, startXNorm = 0.44f, startYNorm = 0.58f, endXNorm = 0.60f, endYNorm = 0.42f, influenceNorm = 0.25f, layerOrder = 2, standardRole = BoneId.TORSO),
    RigBoneNode(id = "head", name = "Head", parentId = "body", startXNorm = 0.60f, startYNorm = 0.42f, endXNorm = 0.72f, endYNorm = 0.28f, influenceNorm = 0.20f, layerOrder = 4, standardRole = BoneId.HEAD),
    RigBoneNode(id = "wing_l", name = "Wing L", parentId = "body", startXNorm = 0.50f, startYNorm = 0.48f, endXNorm = 0.22f, endYNorm = 0.26f, influenceNorm = 0.24f, layerOrder = -1, standardRole = BoneId.UPPER_ARM_L),
    RigBoneNode(id = "wing_r", name = "Wing R", parentId = "body", startXNorm = 0.54f, startYNorm = 0.50f, endXNorm = 0.84f, endYNorm = 0.28f, influenceNorm = 0.24f, layerOrder = 5, standardRole = BoneId.UPPER_ARM_R),
    RigBoneNode(id = "tail", name = "Tail", parentId = "body", startXNorm = 0.44f, startYNorm = 0.58f, endXNorm = 0.24f, endYNorm = 0.70f, influenceNorm = 0.18f, layerOrder = -1, standardRole = null),
    RigBoneNode(id = "leg_l", name = "Leg L", parentId = "body", startXNorm = 0.48f, startYNorm = 0.64f, endXNorm = 0.46f, endYNorm = 0.90f, influenceNorm = 0.13f, layerOrder = 0, standardRole = BoneId.UPPER_LEG_L),
    RigBoneNode(id = "leg_r", name = "Leg R", parentId = "body", startXNorm = 0.56f, startYNorm = 0.64f, endXNorm = 0.58f, endYNorm = 0.90f, influenceNorm = 0.13f, layerOrder = 1, standardRole = BoneId.UPPER_LEG_R),
  )

  fun defaultBlankRigNodes(): List<RigBoneNode> = listOf(
    RigBoneNode(id = "root", name = "Root Bone", parentId = null, startXNorm = 0.50f, startYNorm = 0.60f, endXNorm = 0.50f, endYNorm = 0.36f, influenceNorm = 0.30f, layerOrder = 0, standardRole = BoneId.TORSO),
  )

  fun defaultHumanSideRigNodes(): List<RigBoneNode> = listOf(
    // 3/4 & Side-view profile skeleton: narrower torso, staggered front/back limbs, forward-pointing feet (+X)
    RigBoneNode(id = "torso", name = "Torso", parentId = null, startXNorm = 0.48f, startYNorm = 0.56f, endXNorm = 0.50f, endYNorm = 0.34f, influenceNorm = 0.24f, layerOrder = 2, standardRole = BoneId.TORSO, connectedToParent = false),
    RigBoneNode(id = "neck", name = "Neck", parentId = "torso", startXNorm = 0.50f, startYNorm = 0.34f, endXNorm = 0.51f, endYNorm = 0.27f, influenceNorm = 0.14f, layerOrder = 1, standardRole = BoneId.NECK, connectedToParent = true),
    RigBoneNode(id = "head", name = "Head", parentId = "neck", startXNorm = 0.51f, startYNorm = 0.27f, endXNorm = 0.52f, endYNorm = 0.09f, influenceNorm = 0.24f, layerOrder = 4, standardRole = BoneId.HEAD, connectedToParent = true),
    // Far/Back arm (drawn behind torso)
    RigBoneNode(id = "shoulder_l", name = "Back Shoulder", parentId = "torso", startXNorm = 0.50f, startYNorm = 0.34f, endXNorm = 0.53f, endYNorm = 0.36f, influenceNorm = 0.12f, layerOrder = -2, standardRole = null, connectedToParent = true, swayAmountDeg = 0f),
    RigBoneNode(id = "arm_l_u", name = "Back Upper Arm", parentId = "shoulder_l", startXNorm = 0.53f, startYNorm = 0.36f, endXNorm = 0.56f, endYNorm = 0.49f, influenceNorm = 0.16f, layerOrder = -2, standardRole = BoneId.UPPER_ARM_L, connectedToParent = true),
    RigBoneNode(id = "arm_l_l", name = "Back Forearm", parentId = "arm_l_u", startXNorm = 0.56f, startYNorm = 0.49f, endXNorm = 0.61f, endYNorm = 0.61f, influenceNorm = 0.14f, layerOrder = -2, standardRole = BoneId.LOWER_ARM_L, connectedToParent = true),
    RigBoneNode(id = "hand_l", name = "Back Hand", parentId = "arm_l_l", startXNorm = 0.61f, startYNorm = 0.61f, endXNorm = 0.64f, endYNorm = 0.67f, influenceNorm = 0.11f, layerOrder = -2, standardRole = BoneId.HAND_L, connectedToParent = true),
    // Near/Front arm (drawn in front of torso)
    RigBoneNode(id = "shoulder_r", name = "Front Shoulder", parentId = "torso", startXNorm = 0.50f, startYNorm = 0.34f, endXNorm = 0.46f, endYNorm = 0.37f, influenceNorm = 0.12f, layerOrder = 5, standardRole = null, connectedToParent = true, swayAmountDeg = 0f),
    RigBoneNode(id = "arm_r_u", name = "Front Upper Arm", parentId = "shoulder_r", startXNorm = 0.46f, startYNorm = 0.37f, endXNorm = 0.45f, endYNorm = 0.50f, influenceNorm = 0.16f, layerOrder = 5, standardRole = BoneId.UPPER_ARM_R, connectedToParent = true),
    RigBoneNode(id = "arm_r_l", name = "Front Forearm", parentId = "arm_r_u", startXNorm = 0.45f, startYNorm = 0.50f, endXNorm = 0.50f, endYNorm = 0.62f, influenceNorm = 0.14f, layerOrder = 5, standardRole = BoneId.LOWER_ARM_R, connectedToParent = true),
    RigBoneNode(id = "hand_r", name = "Front Hand", parentId = "arm_r_l", startXNorm = 0.50f, startYNorm = 0.62f, endXNorm = 0.54f, endYNorm = 0.68f, influenceNorm = 0.11f, layerOrder = 5, standardRole = BoneId.HAND_R, connectedToParent = true),
    // Far/Back leg (drawn behind torso)
    RigBoneNode(id = "hip_l", name = "Back Hip", parentId = "torso", startXNorm = 0.48f, startYNorm = 0.56f, endXNorm = 0.51f, endYNorm = 0.56f, influenceNorm = 0.13f, layerOrder = -1, standardRole = null, connectedToParent = false, swayAmountDeg = 0f),
    RigBoneNode(id = "leg_l_u", name = "Back Thigh", parentId = "hip_l", startXNorm = 0.51f, startYNorm = 0.56f, endXNorm = 0.54f, endYNorm = 0.74f, influenceNorm = 0.18f, layerOrder = -1, standardRole = BoneId.UPPER_LEG_L, connectedToParent = true),
    RigBoneNode(id = "leg_l_l", name = "Back Shin", parentId = "leg_l_u", startXNorm = 0.54f, startYNorm = 0.74f, endXNorm = 0.53f, endYNorm = 0.90f, influenceNorm = 0.16f, layerOrder = -1, standardRole = BoneId.LOWER_LEG_L, connectedToParent = true),
    RigBoneNode(id = "foot_l", name = "Back Foot", parentId = "leg_l_l", startXNorm = 0.53f, startYNorm = 0.90f, endXNorm = 0.62f, endYNorm = 0.95f, influenceNorm = 0.12f, layerOrder = -1, standardRole = BoneId.FOOT_L, connectedToParent = true),
    // Near/Front leg (drawn in front)
    RigBoneNode(id = "hip_r", name = "Front Hip", parentId = "torso", startXNorm = 0.48f, startYNorm = 0.56f, endXNorm = 0.46f, endYNorm = 0.56f, influenceNorm = 0.13f, layerOrder = 1, standardRole = null, connectedToParent = false, swayAmountDeg = 0f),
    RigBoneNode(id = "leg_r_u", name = "Front Thigh", parentId = "hip_r", startXNorm = 0.46f, startYNorm = 0.56f, endXNorm = 0.48f, endYNorm = 0.74f, influenceNorm = 0.18f, layerOrder = 1, standardRole = BoneId.UPPER_LEG_R, connectedToParent = true),
    RigBoneNode(id = "leg_r_l", name = "Front Shin", parentId = "leg_r_u", startXNorm = 0.48f, startYNorm = 0.74f, endXNorm = 0.46f, endYNorm = 0.90f, influenceNorm = 0.16f, layerOrder = 1, standardRole = BoneId.LOWER_LEG_R, connectedToParent = true),
    RigBoneNode(id = "foot_r", name = "Front Foot", parentId = "leg_r_l", startXNorm = 0.46f, startYNorm = 0.90f, endXNorm = 0.56f, endYNorm = 0.95f, influenceNorm = 0.12f, layerOrder = 1, standardRole = BoneId.FOOT_R, connectedToParent = true),
  )

  fun defaultStarterDefinition(
    mode: CustomRigMode = CustomRigMode.FULL_BODY,
    isFrontView: Boolean = true,
  ): CustomRigDefinition =
    CustomRigDefinition(
      mode = mode,
      fullBodyImagePath = null,
      bones = if (isFrontView) defaultHumanRigNodes() else defaultHumanSideRigNodes(),
    )
}
