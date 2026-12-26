package com.example.studio.render

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LightingColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaMetadataRetriever
import android.net.Uri
import com.example.studio.model.BackgroundPreset
import com.example.studio.model.BoneId
import com.example.studio.model.PropCategory
import com.example.studio.model.StageElementType
import com.example.studio.model.StudioProject
import com.example.studio.rig.CustomSpriteSheetCache
import com.example.studio.rig.VectorCharacterRenderer
import com.example.studio.timeline.EvaluatedCamera
import com.example.studio.timeline.EvaluatedElementState
import com.example.studio.timeline.ProximityLinkCandidate
import com.example.studio.timeline.TimelineAndCameraMath
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

object StageMediaBitmapCache {
  private val imageCache = mutableMapOf<String, Bitmap>()
  private val videoFrameCache = mutableMapOf<String, Bitmap>()
  private val bakedBackgroundCache = object : LinkedHashMap<String, Bitmap>(6, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Bitmap>?): Boolean = size > 6
  }

  @Synchronized
  fun getBakedBackgroundBitmap(
    w: Int,
    h: Int,
    preset: BackgroundPreset,
    render: (Canvas, Float, Float) -> Unit,
  ): Bitmap? {
    if (w < 16 || h < 16 || preset == BackgroundPreset.CUSTOM_IMAGE) return null
    val maxDim = 2048f
    val downScale = minOf(1f, maxDim / maxOf(w, h).toFloat())
    val bw = (w * downScale).toInt().coerceAtLeast(16)
    val bh = (h * downScale).toInt().coerceAtLeast(16)
    val key = "${preset.name}@${bw}x${bh}"
    bakedBackgroundCache[key]?.let { if (!it.isRecycled) return it }
    return try {
      val bmp = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
      val c = Canvas(bmp)
      render(c, bw.toFloat(), bh.toFloat())
      bakedBackgroundCache[key] = bmp
      bmp
    } catch (_: OutOfMemoryError) {
      bakedBackgroundCache.clear()
      null
    }
  }

  fun getImage(path: String?, trimTransparency: Boolean = true): Bitmap? {
    if (path.isNullOrBlank()) return null
    val key = "$path#$trimTransparency"
    imageCache[key]?.let { return it }
    val f = File(path)
    if (!f.exists()) return null
    val raw = BitmapFactory.decodeFile(f.absolutePath) ?: return null
    val bmp = if (trimTransparency) CustomSpriteSheetCache.trimTransparentBounds(raw) else raw
    if (imageCache.size > 40) imageCache.clear()
    imageCache[key] = bmp
    return bmp
  }

  fun getVideoFrame(context: Context, uriString: String?, sourceTimeMs: Long): Bitmap? {
    if (uriString.isNullOrBlank()) return null
    val bucketMs = (sourceTimeMs / 66L) * 66L
    val key = "$uriString@$bucketMs"
    videoFrameCache[key]?.let { return it }
    return try {
      val retriever = MediaMetadataRetriever()
      if (uriString.startsWith("content://") || uriString.startsWith("file://")) {
        retriever.setDataSource(context, Uri.parse(uriString))
      } else {
        retriever.setDataSource(uriString)
      }
      val frame = retriever.getFrameAtTime(bucketMs * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
      retriever.release()
      if (frame != null) {
        if (videoFrameCache.size > 48) {
          videoFrameCache.clear()
        }
        videoFrameCache[key] = frame
      }
      frame
    } catch (_: Exception) {
      null
    }
  }
}

sealed class StageHitTarget {
  data class BoneHandle(val elementId: String, val boneId: BoneId) : StageHitTarget()
  data class ElementBody(val elementId: String) : StageHitTarget()
}

object StudioStageRenderer {

  private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeCap = Paint.Cap.ROUND
    strokeJoin = Paint.Join.ROUND
  }
  private val selectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    color = Color.parseColor("#22D3EE")
    strokeWidth = 3f
  }
  private val linkGuidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    color = Color.parseColor("#FBBF24")
    strokeWidth = 2.5f
  }
  private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    textAlign = Paint.Align.CENTER
  }

  private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

  private fun resetSharedPaints() {
    fillPaint.shader = null
    fillPaint.colorFilter = null
    fillPaint.alpha = 255
    strokePaint.shader = null
    strokePaint.colorFilter = null
    strokePaint.alpha = 255
    bitmapPaint.alpha = 255
    bitmapPaint.colorFilter = null
  }

  fun renderStageToCanvas(
    context: Context,
    canvas: Canvas,
    widthPx: Float,
    heightPx: Float,
    project: StudioProject,
    timeMs: Long,
    selectedElementId: String?,
    selectedBone: BoneId?,
    showEditorOverlays: Boolean,
    ikEditMode: Boolean = false,
    proximityCandidate: ProximityLinkCandidate? = null,
    speechSampler: (String, Long) -> Pair<com.example.studio.model.MouthShape, Float>,
  ): Pair<List<EvaluatedElementState>, EvaluatedCamera> {
    resetSharedPaints()
    val camera = TimelineAndCameraMath.evaluateCamera(project.cameraKeyframes, timeMs)
    val states = TimelineAndCameraMath.resolveStageAtTime(
      project = project,
      timeMs = timeMs,
      stageWidthPx = widthPx,
      stageHeightPx = heightPx,
      speechSampler = speechSampler,
    )

    canvas.save()
    canvas.clipRect(0f, 0f, widthPx, heightPx)
    canvas.drawColor(Color.parseColor("#111827"))

    val cx = widthPx * 0.5f
    val cy = heightPx * 0.5f
    canvas.translate(cx, cy)
    canvas.scale(camera.zoom, camera.zoom)
    canvas.rotate(camera.rotationDeg)
    canvas.translate(
      -cx + (camera.panX + camera.shakeOffsetX) * widthPx,
      -cy + (camera.panY + camera.shakeOffsetY) * heightPx,
    )

    var maxFlashAlpha = 0f
    var maxDipAlpha = 0f

    val backgrounds = states.filter { it.element.type == StageElementType.BACKGROUND }
    if (backgrounds.isEmpty()) {
      fillPaint.shader = LinearGradient(0f, 0f, 0f, heightPx, Color.parseColor("#0F172A"), Color.parseColor("#1E293B"), Shader.TileMode.CLAMP)
      canvas.drawRect(0f, 0f, widthPx, heightPx, fillPaint)
      fillPaint.shader = null
      fillPaint.color = Color.parseColor("#111827")
      canvas.drawRect(0f, heightPx * 0.72f, widthPx, heightPx, fillPaint)
      strokePaint.color = Color.argb(90, 56, 189, 248)
      strokePaint.strokeWidth = 2f
      canvas.drawLine(0f, heightPx * 0.72f, widthPx, heightPx * 0.72f, strokePaint)
    } else {
      backgrounds.forEach { bg ->
        maxFlashAlpha = maxOf(maxFlashAlpha, bg.transitionFlashAlpha)
        maxDipAlpha = maxOf(maxDipAlpha, bg.transitionDipAlpha)
        val hasBgWipe = bg.transitionWipeLeftFrac > 0.001f || bg.transitionWipeRightFrac < 0.999f
        canvas.save()
        if (hasBgWipe) {
          canvas.clipRect(
            bg.transitionWipeLeftFrac * widthPx,
            0f,
            bg.transitionWipeRightFrac * widthPx,
            heightPx,
          )
        }
        canvas.translate(bg.worldX, bg.worldY)
        canvas.rotate(bg.worldRotationDeg)
        canvas.scale(
          bg.worldScale * (if (bg.flipX) -1f else 1f),
          bg.worldScale * (if (bg.element.flipY) -1f else 1f),
        )
        canvas.translate(-widthPx * 0.5f, -heightPx * 0.5f)
        val bgTimeMs = ((timeMs - bg.element.startMs).coerceAtLeast(0L) * bg.element.speed.coerceIn(0.25f, 4f)).toLong() + bg.element.sourceStartMs
        val bmp = if (com.example.studio.model.isAnimatedGifPath(bg.element.mediaPath)) {
          AnimatedGifCache.getFrame(bg.element.mediaPath, bgTimeMs)
        } else {
          StageMediaBitmapCache.getImage(bg.element.mediaPath, trimTransparency = false)
        }
        drawBackgroundPreset(
          canvas = canvas,
          w = widthPx,
          h = heightPx,
          preset = bg.element.backgroundPreset,
          customBmp = bmp,
          opacity = bg.opacity,
          colorTintHex = bg.element.colorTintHex,
        )
        canvas.restore()
      }
      resetSharedPaints()
    }

    states.filter { it.element.type != StageElementType.BACKGROUND }.forEach { state ->
      val el = state.element
      maxFlashAlpha = maxOf(maxFlashAlpha, state.transitionFlashAlpha)
      maxDipAlpha = maxOf(maxDipAlpha, state.transitionDipAlpha)

      val hasWipe = state.transitionWipeLeftFrac > 0.001f || state.transitionWipeRightFrac < 0.999f
      if (hasWipe) {
        canvas.save()
        canvas.clipRect(
          state.transitionWipeLeftFrac * widthPx,
          0f,
          state.transitionWipeRightFrac * widthPx,
          heightPx,
        )
      }

      val elAnimTimeMs = ((timeMs - el.startMs).coerceAtLeast(0L) * el.speed.coerceIn(0.25f, 4f)).toLong() + el.sourceStartMs

      when (el.type) {
        StageElementType.IMAGE_PNG -> {
          val bmp = if (com.example.studio.model.isAnimatedGifPath(el.mediaPath)) {
            AnimatedGifCache.getFrame(el.mediaPath, elAnimTimeMs)
          } else {
            StageMediaBitmapCache.getImage(el.mediaPath, trimTransparency = true)
          }
          drawMediaCardOrBitmap(canvas, state, heightPx * 0.42f, bmp, el.name)
        }
        StageElementType.VIDEO_CLIP -> {
          val sourceTime = ((timeMs - el.startMs) * el.speed).toLong() + el.sourceStartMs
          val frame = StageMediaBitmapCache.getVideoFrame(context, el.mediaPath, sourceTime)
          drawMediaCardOrBitmap(canvas, state, heightPx * 0.58f, frame, el.name)
        }
        StageElementType.PROP_VEHICLE -> {
          val customVeh = el.customVehicleId?.let { CustomVehicleRuntimeRegistry.get(it) }
          if (customVeh != null) {
            val baseUnitPx = heightPx * 0.145f * state.worldScale
            canvas.save()
            canvas.translate(state.worldX, state.worldY)
            canvas.rotate(state.worldRotationDeg)
            if (state.flipX) canvas.scale(-1f, 1f)
            if (el.flipY) canvas.scale(1f, -1f)
            CustomVehicleRenderer.drawCustomVehicle(
              canvas = canvas,
              vehicle = customVeh,
              baseUnitPx = baseUnitPx,
              wheelSpinDeg = state.wheelSpinDeg,
              rotorSpinDeg = state.rotorSpinDeg,
              opacity = state.opacity,
              timeMs = elAnimTimeMs,
            )
            canvas.restore()
          } else if (el.propCategory == PropCategory.CUSTOM_PNG) {
            val bmp = if (com.example.studio.model.isAnimatedGifPath(el.mediaPath)) {
              AnimatedGifCache.getFrame(el.mediaPath, elAnimTimeMs)
            } else {
              StageMediaBitmapCache.getImage(el.mediaPath, trimTransparency = true)
            }
            drawMediaCardOrBitmap(canvas, state, heightPx * 0.28f, bmp, el.name)
          } else {
            PropAndVehicleRenderer.drawPropOrVehicle(canvas, state, heightPx)
          }
        }
        StageElementType.CHARACTER -> {
          val rig = state.evaluatedRig
          if (rig != null) {
            val showIk = showEditorOverlays && ikEditMode && el.id == selectedElementId
            VectorCharacterRenderer.drawCharacter(
              canvas = canvas,
              rig = rig,
              style = el.rigStyle,
              charHeightPx = heightPx * 0.46f * state.worldScale * el.rigStyle.heightFactor,
              opacity = state.opacity,
              anchorX = state.worldX,
              anchorY = state.worldY,
              showIkHandles = showIk,
              selectedBone = if (el.id == selectedElementId) selectedBone else null,
              boneZOffsets = el.boneZOffsets,
              sourcePose = state.basePose,
              timeMs = timeMs,
              speedMultiplier = el.speed,
            )
          }
        }
        StageElementType.TEXT_OVERLAY -> {
          drawTextOverlay(canvas, state, heightPx)
        }
        StageElementType.PARTICLE_FX -> {
          val customBmp = if (com.example.studio.model.isAnimatedGifPath(el.mediaPath)) {
            AnimatedGifCache.getFrame(el.mediaPath, elAnimTimeMs)
          } else {
            StageMediaBitmapCache.getImage(el.mediaPath, trimTransparency = true)
          }
          VideoEffectsRenderer.drawParticles(canvas, widthPx, heightPx, state, timeMs, customBmp)
        }
        StageElementType.LIVE_FX -> {
          VideoEffectsRenderer.drawLiveNatureFx(canvas, state, heightPx, timeMs)
        }
        StageElementType.STICKER -> {
          VideoEffectsRenderer.drawSticker(context, canvas, state, heightPx, timeMs)
        }
        StageElementType.BACKGROUND -> Unit
      }

      if (hasWipe) {
        canvas.restore()
      }

      if (showEditorOverlays && el.id == selectedElementId && el.type != StageElementType.PARTICLE_FX) {
        val bounds = computeSelectionBounds(state, heightPx, context)
        canvas.drawRoundRect(bounds, 12f, 12f, selectionPaint)
        // Crisp corner L-brackets so the full selection outline stands out clearly over any background
        val cornerLen = (minOf(bounds.width(), bounds.height()) * 0.16f).coerceIn(10f, 24f)
        val bracketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeCap = Paint.Cap.ROUND
          strokeJoin = Paint.Join.ROUND
          strokeWidth = (selectionPaint.strokeWidth * 1.45f).coerceIn(3f, 5.5f)
          color = selectionPaint.color
        }
        canvas.drawLine(bounds.left, bounds.top + cornerLen, bounds.left, bounds.top, bracketPaint)
        canvas.drawLine(bounds.left, bounds.top, bounds.left + cornerLen, bounds.top, bracketPaint)
        canvas.drawLine(bounds.right - cornerLen, bounds.top, bounds.right, bounds.top, bracketPaint)
        canvas.drawLine(bounds.right, bounds.top, bounds.right, bounds.top + cornerLen, bracketPaint)
        canvas.drawLine(bounds.left, bounds.bottom - cornerLen, bounds.left, bounds.bottom, bracketPaint)
        canvas.drawLine(bounds.left, bounds.bottom, bounds.left + cornerLen, bounds.bottom, bracketPaint)
        canvas.drawLine(bounds.right - cornerLen, bounds.bottom, bounds.right, bounds.bottom, bracketPaint)
        canvas.drawLine(bounds.right, bounds.bottom, bounds.right, bounds.bottom - cornerLen, bracketPaint)
        state.activeLink?.parentId?.let { pid ->
          states.firstOrNull { it.element.id == pid }?.let { parent ->
            canvas.drawLine(parent.worldX, parent.worldY, state.worldX, state.worldY, linkGuidePaint)
          }
        }
        if (proximityCandidate != null && state.activeLink == null) {
          val ringR = (heightPx * 0.042f).coerceIn(16f, 34f)
          linkGuidePaint.color = Color.parseColor("#FACC15")
          canvas.drawCircle(proximityCandidate.targetX, proximityCandidate.targetY, ringR, linkGuidePaint)
          canvas.drawLine(state.worldX, state.worldY, proximityCandidate.targetX, proximityCandidate.targetY, linkGuidePaint)
        }
      }
    }

    canvas.restore()

    // Global project Color Filter & Overlay FX + Transition Flash/Dip
    VideoEffectsRenderer.drawProjectFilterAndOverlay(
      canvas = canvas,
      w = widthPx,
      h = heightPx,
      filter = project.colorFilter,
      overlay = project.overlayEffect,
      intensity = project.overlayIntensity,
      timeMs = timeMs,
    )
    if (maxFlashAlpha > 0.01f) {
      fillPaint.color = Color.argb((255 * maxFlashAlpha).toInt().coerceIn(0, 255), 255, 255, 255)
      canvas.drawRect(0f, 0f, widthPx, heightPx, fillPaint)
    }
    if (maxDipAlpha > 0.01f) {
      fillPaint.color = Color.argb((255 * maxDipAlpha).toInt().coerceIn(0, 255), 0, 0, 0)
      canvas.drawRect(0f, 0f, widthPx, heightPx, fillPaint)
    }

    return states to camera
  }

  internal fun drawSky(canvas: Canvas, w: Float, hSplit: Float, topHex: String, bottomHex: String) {
    fillPaint.shader = LinearGradient(0f, 0f, 0f, hSplit, Color.parseColor(topHex), Color.parseColor(bottomHex), Shader.TileMode.CLAMP)
    canvas.drawRect(0f, 0f, w, hSplit, fillPaint)
    fillPaint.shader = null
  }

  internal fun drawClouds(canvas: Canvas, w: Float, h: Float, alpha: Int) {
    val edge = (h * 0.0042f).coerceIn(1.5f, 3.0f)
    strokePaint.color = Color.argb((alpha * 0.78f).toInt(), 58, 108, 152)
    strokePaint.strokeWidth = edge
    fun drawPuffyCluster(cx: Float, cy: Float, scale: Float) {
      val rw = w * 0.14f * scale
      val rh = h * 0.065f * scale
      // Cool comic underside shadow
      fillPaint.color = Color.argb((alpha * 0.85f).toInt(), 214, 236, 255)
      canvas.drawOval(RectF(cx - rw * 0.95f, cy - rh * 0.10f, cx + rw * 0.95f, cy + rh * 0.95f), fillPaint)
      // Bright puffy cloud domes
      fillPaint.color = Color.argb((alpha * 0.96f).toInt(), 255, 255, 255)
      canvas.drawOval(RectF(cx - rw, cy - rh * 0.30f, cx - rw * 0.05f, cy + rh * 0.75f), fillPaint)
      canvas.drawOval(RectF(cx - rw * 0.45f, cy - rh * 0.90f, cx + rw * 0.48f, cy + rh * 0.65f), fillPaint)
      canvas.drawOval(RectF(cx + rw * 0.02f, cy - rh * 0.28f, cx + rw, cy + rh * 0.78f), fillPaint)
      // Crisp outer comic ink contour
      canvas.drawArc(RectF(cx - rw, cy - rh * 0.30f, cx - rw * 0.05f, cy + rh * 0.75f), 110f, 155f, false, strokePaint)
      canvas.drawArc(RectF(cx - rw * 0.45f, cy - rh * 0.90f, cx + rw * 0.48f, cy + rh * 0.65f), 195f, 150f, false, strokePaint)
      canvas.drawArc(RectF(cx + rw * 0.02f, cy - rh * 0.28f, cx + rw, cy + rh * 0.78f), 280f, 155f, false, strokePaint)
      canvas.drawLine(cx - rw * 0.78f, cy + rh * 0.72f, cx + rw * 0.78f, cy + rh * 0.74f, strokePaint)
    }
    drawPuffyCluster(w * 0.22f, h * 0.13f, 1.0f)
    drawPuffyCluster(w * 0.66f, h * 0.16f, 0.86f)
  }

  internal fun drawGrassTufts(canvas: Canvas, w: Float, baseY: Float, alpha: Int, darkHex: String = "#14532D", lightHex: String = "#84CC16") {
    val ink = (w * 0.0022f).coerceIn(1.4f, 2.8f)
    strokePaint.color = Color.argb(alpha, 18, 20, 28)
    strokePaint.strokeWidth = ink
    val baseCol = Color.parseColor(darkHex)
    val hiCol = Color.parseColor(lightHex)
    val xs = listOf(0.05f, 0.13f, 0.24f, 0.38f, 0.51f, 0.64f, 0.78f, 0.91f)
    xs.forEachIndexed { idx, fx ->
      val gx = w * fx
      val gy = baseY + (idx % 3) * (w * 0.012f)
      val gh = w * (0.020f + (idx % 2) * 0.008f)
      val tuft = Path().apply {
        moveTo(gx - gh * 0.75f, gy)
        quadTo(gx - gh * 0.55f, gy - gh * 0.75f, gx - gh * 0.85f, gy - gh)
        quadTo(gx - gh * 0.25f, gy - gh * 0.45f, gx - gh * 0.15f, gy - gh * 0.18f)
        quadTo(gx, gy - gh * 1.15f, gx + gh * 0.12f, gy - gh * 1.25f)
        quadTo(gx + gh * 0.22f, gy - gh * 0.45f, gx + gh * 0.32f, gy - gh * 0.20f)
        quadTo(gx + gh * 0.55f, gy - gh * 0.82f, gx + gh * 0.82f, gy - gh * 0.92f)
        quadTo(gx + gh * 0.55f, gy - gh * 0.35f, gx + gh * 0.68f, gy)
        close()
      }
      fillPaint.color = if (idx % 2 == 0) baseCol else hiCol
      fillPaint.alpha = alpha
      canvas.drawPath(tuft, fillPaint)
      canvas.drawPath(tuft, strokePaint)
    }
  }

  internal fun drawTree(canvas: Canvas, x: Float, groundY: Float, h: Float, alpha: Int, canopyHex: String = "#15803D") {
    val inkW = (h * 0.0052f).coerceIn(1.8f, 3.8f)
    strokePaint.color = Color.argb(alpha, 18, 20, 28)
    strokePaint.strokeWidth = inkW

    // Organic flared tree trunk with cel-shadow and bark lines
    val trunkPath = Path().apply {
      moveTo(x - h * 0.062f, groundY + h * 0.010f)
      quadTo(x - h * 0.030f, groundY - h * 0.07f, x - h * 0.026f, groundY - h * 0.28f)
      lineTo(x + h * 0.026f, groundY - h * 0.28f)
      quadTo(x + h * 0.032f, groundY - h * 0.07f, x + h * 0.066f, groundY + h * 0.010f)
      close()
    }
    fillPaint.shader = LinearGradient(
      x - h * 0.04f, groundY - h * 0.28f, x + h * 0.05f, groundY,
      Color.argb(alpha, 178, 108, 48), Color.argb(alpha, 104, 58, 24), Shader.TileMode.CLAMP,
    )
    canvas.drawPath(trunkPath, fillPaint)
    fillPaint.shader = null
    canvas.drawPath(trunkPath, strokePaint)

    // Vertical comic bark grooves
    strokePaint.color = Color.argb((alpha * 0.65f).toInt(), 68, 36, 14)
    strokePaint.strokeWidth = (inkW * 0.55f).coerceAtLeast(1.2f)
    canvas.drawLine(x - h * 0.010f, groundY - h * 0.24f, x - h * 0.014f, groundY - h * 0.02f, strokePaint)
    canvas.drawLine(x + h * 0.011f, groundY - h * 0.20f, x + h * 0.018f, groundY - h * 0.01f, strokePaint)

    val baseCanopy = Color.parseColor(canopyHex)
    val darkCanopy = Color.argb(
      alpha,
      (Color.red(baseCanopy) * 0.68f).toInt(),
      (Color.green(baseCanopy) * 0.68f).toInt(),
      (Color.blue(baseCanopy) * 0.68f).toInt(),
    )
    val hiCanopy = Color.argb(
      alpha,
      (Color.red(baseCanopy) * 1.28f).toInt().coerceAtMost(255),
      (Color.green(baseCanopy) * 1.24f).toInt().coerceAtMost(255),
      (Color.blue(baseCanopy) * 1.15f).toInt().coerceAtMost(255),
    )

    // Multi-lobed leafy silhouette (cel shadow -> midtone -> sunlit crest -> comic ink outline)
    val blobs = listOf(
      Triple(x - h * 0.088f, groundY - h * 0.265f, h * 0.082f),
      Triple(x + h * 0.088f, groundY - h * 0.265f, h * 0.082f),
      Triple(x - h * 0.055f, groundY - h * 0.345f, h * 0.088f),
      Triple(x + h * 0.055f, groundY - h * 0.345f, h * 0.088f),
      Triple(x, groundY - h * 0.325f, h * 0.118f),
    )
    fillPaint.color = darkCanopy
    blobs.forEach { (bx, by, r) -> canvas.drawCircle(bx, by + h * 0.010f, r, fillPaint) }

    fillPaint.color = baseCanopy
    fillPaint.alpha = alpha
    blobs.forEach { (bx, by, r) -> canvas.drawCircle(bx, by, r * 0.94f, fillPaint) }

    fillPaint.color = hiCanopy
    canvas.drawCircle(x - h * 0.032f, groundY - h * 0.365f, h * 0.076f, fillPaint)
    canvas.drawCircle(x + h * 0.042f, groundY - h * 0.345f, h * 0.058f, fillPaint)

    // Inked outer perimeter arcs (preserving internal leafy volume without cluttering center)
    strokePaint.color = Color.argb(alpha, 18, 20, 28)
    strokePaint.strokeWidth = inkW
    canvas.drawArc(RectF(x - h * 0.170f, groundY - h * 0.347f, x - h * 0.006f, groundY - h * 0.183f), 85f, 185f, false, strokePaint)
    canvas.drawArc(RectF(x + h * 0.006f, groundY - h * 0.347f, x + h * 0.170f, groundY - h * 0.183f), 270f, 185f, false, strokePaint)
    canvas.drawArc(RectF(x - h * 0.143f, groundY - h * 0.433f, x + h * 0.033f, groundY - h * 0.257f), 175f, 130f, false, strokePaint)
    canvas.drawArc(RectF(x - h * 0.033f, groundY - h * 0.433f, x + h * 0.143f, groundY - h * 0.257f), 235f, 130f, false, strokePaint)
    canvas.drawArc(RectF(x - h * 0.118f, groundY - h * 0.443f, x + h * 0.118f, groundY - h * 0.207f), 220f, 100f, false, strokePaint)
    canvas.drawArc(RectF(x - h * 0.118f, groundY - h * 0.443f, x + h * 0.118f, groundY - h * 0.207f), 25f, 130f, false, strokePaint)
  }

  internal fun drawCartoonBushes(canvas: Canvas, w: Float, baseY: Float, alpha: Int) {
    strokePaint.color = Color.argb(alpha, 18, 20, 28)
    strokePaint.strokeWidth = (w * 0.0032f).coerceIn(1.8f, 3.2f)
    val clusters = listOf(0.07f, 0.17f, 0.28f, 0.41f, 0.78f, 0.90f)
    clusters.forEachIndexed { idx, cx ->
      val bx = w * cx
      val r = w * (0.056f + (idx % 2) * 0.014f)
      // Shadow base
      fillPaint.color = Color.argb(alpha, 20, 83, 45)
      canvas.drawOval(RectF(bx - r * 1.15f, baseY - r * 0.85f, bx + r * 1.15f, baseY + r * 0.50f), fillPaint)
      // Mid foliage domes
      fillPaint.color = Color.argb(alpha, 34, 139, 58)
      canvas.drawCircle(bx - r * 0.55f, baseY - r * 0.18f, r * 0.72f, fillPaint)
      canvas.drawCircle(bx + r * 0.55f, baseY - r * 0.16f, r * 0.70f, fillPaint)
      canvas.drawCircle(bx, baseY - r * 0.42f, r * 0.85f, fillPaint)
      // Sunlit leaf highlights
      fillPaint.color = Color.argb(alpha, 132, 204, 22)
      canvas.drawCircle(bx - r * 0.18f, baseY - r * 0.56f, r * 0.48f, fillPaint)
      canvas.drawCircle(bx + r * 0.42f, baseY - r * 0.34f, r * 0.36f, fillPaint)
      // Comic ink arches
      canvas.drawArc(RectF(bx - r * 1.27f, baseY - r * 0.90f, bx + r * 0.17f, baseY + r * 0.54f), 160f, 130f, false, strokePaint)
      canvas.drawArc(RectF(bx - r * 0.85f, baseY - r * 1.27f, bx + r * 0.85f, baseY + r * 0.43f), 195f, 150f, false, strokePaint)
      canvas.drawArc(RectF(bx - r * 0.15f, baseY - r * 0.86f, bx + r * 1.25f, baseY + r * 0.54f), 255f, 125f, false, strokePaint)
    }
  }

  internal fun drawParkFence(canvas: Canvas, w: Float, baseY: Float, alpha: Int) {
    strokePaint.color = Color.argb(alpha, 18, 20, 28)
    strokePaint.strokeWidth = 2.0f
    fillPaint.color = Color.argb(alpha, 198, 166, 130)
    canvas.drawRect(0f, baseY - 14f, w, baseY - 8f, fillPaint)
    canvas.drawRect(0f, baseY - 14f, w, baseY - 8f, strokePaint)
    canvas.drawRect(0f, baseY - 3f, w, baseY + 3f, fillPaint)
    canvas.drawRect(0f, baseY - 3f, w, baseY + 3f, strokePaint)
    for (i in 0..8) {
      val px = w * (0.04f + i * 0.11f)
      val post = RectF(px - 4.5f, baseY - 22f, px + 4.5f, baseY + 10f)
      fillPaint.color = Color.argb(alpha, 180, 146, 108)
      canvas.drawRoundRect(post, 2f, 2f, fillPaint)
      canvas.drawRoundRect(post, 2f, 2f, strokePaint)
    }
  }

  internal fun drawTexturedHeroTree(canvas: Canvas, cx: Float, groundY: Float, w: Float, h: Float, alpha: Int) {
    strokePaint.color = Color.argb(alpha, 18, 20, 28)
    strokePaint.strokeWidth = (h * 0.0075f).coerceIn(2.5f, 4.8f)
    val trunkPath = Path().apply {
      moveTo(cx - w * 0.46f, groundY + h * 0.08f)
      quadTo(cx - w * 0.15f, groundY - h * 0.07f, cx - w * 0.12f, h * 0.24f)
      quadTo(cx - w * 0.15f, h * 0.08f, cx - w * 0.26f, 0f)
      lineTo(cx + w * 0.35f, 0f)
      quadTo(cx + w * 0.24f, h * 0.18f, cx + w * 0.26f, groundY)
      quadTo(cx + w * 0.35f, groundY + h * 0.06f, cx + w * 0.44f, groundY + h * 0.08f)
      quadTo(cx + w * 0.18f, groundY + h * 0.04f, cx + w * 0.06f, groundY + h * 0.07f)
      quadTo(cx - w * 0.16f, groundY + h * 0.03f, cx - w * 0.46f, groundY + h * 0.08f)
      close()
    }
    fillPaint.shader = LinearGradient(
      cx - w * 0.16f, 0f, cx + w * 0.26f, 0f,
      Color.argb(alpha, 204, 142, 74), Color.argb(alpha, 96, 56, 22), Shader.TileMode.CLAMP,
    )
    canvas.drawPath(trunkPath, fillPaint)
    fillPaint.shader = null
    canvas.drawPath(trunkPath, strokePaint)

    // Root & shadow contour inside trunk
    fillPaint.color = Color.argb((alpha * 0.32f).toInt(), 58, 32, 12)
    val knotOval = RectF(cx + w * 0.01f, h * 0.36f, cx + w * 0.06f, h * 0.45f)
    canvas.drawOval(knotOval, fillPaint)

    // Rich comic bark texture grooves
    val barkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = (h * 0.0052f).coerceIn(1.8f, 3.8f)
      color = Color.argb((alpha * 0.78f).toInt(), 72, 40, 14)
      strokeCap = Paint.Cap.ROUND
    }
    for (i in -3..3) {
      val bx = cx + i * w * 0.042f
      val wavePath = Path().apply {
        moveTo(bx, h * 0.04f)
        quadTo(bx + w * 0.012f, h * 0.30f, bx - w * 0.006f, groundY - h * 0.04f)
      }
      canvas.drawPath(wavePath, barkPaint)
    }
    // Overhanging leafy canopy lip at top
    fillPaint.color = Color.argb(alpha, 22, 128, 52)
    canvas.drawOval(RectF(cx - w * 0.38f, -h * 0.10f, cx + w * 0.12f, h * 0.07f), fillPaint)
    canvas.drawOval(RectF(cx - w * 0.04f, -h * 0.11f, cx + w * 0.48f, h * 0.06f), fillPaint)
    canvas.drawArc(RectF(cx - w * 0.38f, -h * 0.10f, cx + w * 0.12f, h * 0.07f), 12f, 155f, false, strokePaint)
    canvas.drawArc(RectF(cx - w * 0.04f, -h * 0.11f, cx + w * 0.48f, h * 0.06f), 15f, 150f, false, strokePaint)
  }

  private fun comicInkStroke(h: Float, alpha: Int, scale: Float = 0.0052f) {
    strokePaint.color = Color.argb(alpha, 18, 20, 28)
    strokePaint.strokeWidth = (h * scale).coerceIn(1.8f, 4.2f)
  }

  private fun drawOutlinedRect(canvas: Canvas, rect: RectF, colorInt: Int, alpha: Int) {
    fillPaint.color = colorInt
    fillPaint.alpha = alpha
    canvas.drawRect(rect, fillPaint)
    canvas.drawRect(rect, strokePaint)
  }

  private fun drawOutlinedRoundRect(canvas: Canvas, rect: RectF, radius: Float, colorInt: Int, alpha: Int) {
    fillPaint.color = colorInt
    fillPaint.alpha = alpha
    canvas.drawRoundRect(rect, radius, radius, fillPaint)
    canvas.drawRoundRect(rect, radius, radius, strokePaint)
  }

  private fun drawBackgroundPreset(
    canvas: Canvas,
    w: Float,
    h: Float,
    preset: BackgroundPreset,
    customBmp: Bitmap?,
    opacity: Float,
    colorTintHex: Long = 0L,
  ) {
    val alpha = (255 * opacity).toInt().coerceIn(0, 255)
    if (alpha == 0) return
    val tintFilter = if (colorTintHex != 0L) {
      val tc = colorTintHex.toInt()
      val mr = (255 * 0.42f + Color.red(tc) * 0.58f).toInt().coerceIn(0, 255)
      val mg = (255 * 0.42f + Color.green(tc) * 0.58f).toInt().coerceIn(0, 255)
      val mb = (255 * 0.42f + Color.blue(tc) * 0.58f).toInt().coerceIn(0, 255)
      val addR = (Color.red(tc) * 0.10f).toInt()
      val addG = (Color.green(tc) * 0.10f).toInt()
      val addB = (Color.blue(tc) * 0.10f).toInt()
      LightingColorFilter(Color.rgb(mr, mg, mb), Color.rgb(addR, addG, addB))
    } else null

    if (preset == BackgroundPreset.CUSTOM_IMAGE && customBmp != null) {
      bitmapPaint.alpha = alpha
      bitmapPaint.colorFilter = tintFilter
      canvas.drawBitmap(customBmp, null, RectF(0f, 0f, w, h), bitmapPaint)
      bitmapPaint.colorFilter = null
      bitmapPaint.alpha = 255
      return
    }
    val bakedBmp = StageMediaBitmapCache.getBakedBackgroundBitmap(w.toInt(), h.toInt(), preset) { offCanvas, bw, bh ->
      drawBackgroundPresetVector(offCanvas, bw, bh, preset, alpha = 255)
    }
    if (bakedBmp != null) {
      bitmapPaint.alpha = alpha
      bitmapPaint.colorFilter = tintFilter
      canvas.drawBitmap(bakedBmp, null, RectF(0f, 0f, w, h), bitmapPaint)
      bitmapPaint.colorFilter = null
      bitmapPaint.alpha = 255
      return
    }
    drawBackgroundPresetVector(canvas, w, h, preset, alpha)
    if (colorTintHex != 0L) {
      val tc = colorTintHex.toInt()
      fillPaint.shader = null
      fillPaint.color = Color.argb((alpha * 0.25f).toInt(), Color.red(tc), Color.green(tc), Color.blue(tc))
      canvas.drawRect(0f, 0f, w, h, fillPaint)
    }
  }

  internal fun drawBackgroundPresetVector(
    canvas: Canvas,
    w: Float,
    h: Float,
    preset: BackgroundPreset,
    alpha: Int,
  ) {
    resetSharedPaints()
    comicInkStroke(h, alpha)

    when (preset) {
      BackgroundPreset.GAON_KHET -> {
        drawSky(canvas, w, h * 0.65f, "#38BDF8", "#E0F2FE")
        fillPaint.color = Color.argb(alpha, 253, 224, 71)
        canvas.drawCircle(w * 0.84f, h * 0.16f, h * 0.075f, fillPaint)
        canvas.drawCircle(w * 0.84f, h * 0.16f, h * 0.075f, strokePaint)
        drawClouds(canvas, w, h, alpha)
        // Distant sunlit hills with ink ridge
        fillPaint.color = Color.argb(alpha, 110, 231, 183)
        canvas.drawOval(RectF(-w * 0.1f, h * 0.45f, w * 0.6f, h * 0.80f), fillPaint)
        canvas.drawOval(RectF(-w * 0.1f, h * 0.45f, w * 0.6f, h * 0.80f), strokePaint)
        fillPaint.color = Color.argb(alpha, 52, 211, 153)
        canvas.drawOval(RectF(w * 0.4f, h * 0.42f, w * 1.1f, h * 0.82f), fillPaint)
        canvas.drawOval(RectF(w * 0.4f, h * 0.42f, w * 1.1f, h * 0.82f), strokePaint)
        drawTree(canvas, w * 0.14f, h * 0.66f, h, alpha)
        drawTree(canvas, w * 0.88f, h * 0.66f, h * 0.85f, alpha, "#16A34A")
        // Ploughed green & mustard crop fields
        fillPaint.color = Color.argb(alpha, 101, 163, 13)
        canvas.drawRect(0f, h * 0.64f, w, h, fillPaint)
        canvas.drawLine(0f, h * 0.64f, w, h * 0.64f, strokePaint)
        drawCartoonBushes(canvas, w, h * 0.65f, alpha)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        for (i in 0..8) {
          canvas.drawCircle(w * (0.06f + i * 0.11f), h * 0.71f, h * 0.015f, fillPaint)
          canvas.drawCircle(w * (0.06f + i * 0.11f), h * 0.71f, h * 0.015f, strokePaint)
        }
        // Mud farm track + grass tufts
        fillPaint.color = Color.argb(alpha, 194, 128, 60)
        canvas.drawRect(0f, h * 0.76f, w, h * 0.94f, fillPaint)
        canvas.drawLine(0f, h * 0.76f, w, h * 0.76f, strokePaint)
        canvas.drawLine(0f, h * 0.94f, w, h * 0.94f, strokePaint)
        drawGrassTufts(canvas, w, h * 0.76f, alpha)
      }

      BackgroundPreset.GAON_CHAUPAL -> {
        drawSky(canvas, w, h * 0.68f, "#38BDF8", "#BAE6FD")
        fillPaint.color = Color.argb(alpha, 253, 224, 71)
        canvas.drawCircle(w * 0.82f, h * 0.18f, h * 0.07f, fillPaint)
        canvas.drawCircle(w * 0.82f, h * 0.18f, h * 0.07f, strokePaint)
        drawClouds(canvas, w, h, alpha)
        // Village mud hut + thatched comic roof with straw strokes
        drawOutlinedRect(canvas, RectF(w * 0.06f, h * 0.42f, w * 0.28f, h * 0.68f), Color.parseColor("#FEF3C7"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.13f, h * 0.52f, w * 0.21f, h * 0.68f), Color.parseColor("#78350F"), alpha)
        val roof = Path().apply {
          moveTo(w * 0.02f, h * 0.43f); lineTo(w * 0.17f, h * 0.28f); lineTo(w * 0.32f, h * 0.43f); close()
        }
        fillPaint.color = Color.argb(alpha, 196, 114, 34)
        canvas.drawPath(roof, fillPaint); canvas.drawPath(roof, strokePaint)
        // Thatch rib lines
        for (i in -2..2) {
          canvas.drawLine(w * 0.17f, h * 0.29f, w * (0.17f + i * 0.055f), h * 0.42f, strokePaint)
        }
        drawTree(canvas, w * 0.76f, h * 0.68f, h * 1.1f, alpha)
        drawCartoonBushes(canvas, w, h * 0.67f, alpha)
        // Chaupal stone platform under banyan
        drawOutlinedRoundRect(canvas, RectF(w * 0.60f, h * 0.61f, w * 0.90f, h * 0.69f), 8f, Color.parseColor("#CBD5E1"), alpha)
        fillPaint.color = Color.argb(alpha, 101, 163, 13)
        canvas.drawRect(0f, h * 0.66f, w, h, fillPaint)
        canvas.drawLine(0f, h * 0.66f, w, h * 0.66f, strokePaint)
        drawOutlinedRect(canvas, RectF(0f, h * 0.74f, w, h * 0.95f), Color.parseColor("#A8A29E"), alpha)
        drawGrassTufts(canvas, w, h * 0.74f, alpha)
      }

      BackgroundPreset.SCHOOL_CLASSROOM -> {
        fillPaint.color = Color.argb(alpha, 254, 249, 195)
        canvas.drawRect(0f, 0f, w, h * 0.74f, fillPaint)
        // Green chalkboard with wooden frame
        drawOutlinedRect(canvas, RectF(w * 0.18f, h * 0.14f, w * 0.66f, h * 0.50f), Color.parseColor("#14532D"), alpha)
        strokePaint.color = Color.argb(alpha, 120, 53, 15)
        strokePaint.strokeWidth = 7f
        canvas.drawRect(w * 0.18f, h * 0.14f, w * 0.66f, h * 0.50f, strokePaint)
        comicInkStroke(h, alpha)
        textPaint.color = Color.argb(alpha, 240, 253, 244)
        textPaint.textSize = h * 0.055f
        canvas.drawText("A  B  C   क ख ग", w * 0.42f, h * 0.34f, textPaint)
        // Window with panes
        drawOutlinedRect(canvas, RectF(w * 0.74f, h * 0.16f, w * 0.92f, h * 0.44f), Color.parseColor("#93C5FD"), alpha)
        canvas.drawLine(w * 0.83f, h * 0.16f, w * 0.83f, h * 0.44f, strokePaint)
        canvas.drawLine(w * 0.74f, h * 0.30f, w * 0.92f, h * 0.30f, strokePaint)
        // Floor + Teacher desk
        drawOutlinedRect(canvas, RectF(0f, h * 0.72f, w, h), Color.parseColor("#D99B52"), alpha)
        drawOutlinedRoundRect(canvas, RectF(w * 0.08f, h * 0.58f, w * 0.28f, h * 0.74f), 6f, Color.parseColor("#92400E"), alpha)
      }

      BackgroundPreset.SCHOOL_PLAYGROUND -> {
        drawSky(canvas, w, h * 0.66f, "#0EA5E9", "#E0F2FE")
        drawClouds(canvas, w, h, alpha)
        // School building with outlined windows & gate
        drawOutlinedRect(canvas, RectF(w * 0.12f, h * 0.32f, w * 0.56f, h * 0.66f), Color.parseColor("#FDE68A"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.10f, h * 0.27f, w * 0.58f, h * 0.33f), Color.parseColor("#DC2626"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.30f, h * 0.48f, w * 0.38f, h * 0.66f), Color.parseColor("#78350F"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.17f, h * 0.39f, w * 0.25f, h * 0.49f), Color.parseColor("#93C5FD"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.43f, h * 0.39f, w * 0.51f, h * 0.49f), Color.parseColor("#93C5FD"), alpha)
        drawTree(canvas, w * 0.66f, h * 0.66f, h * 0.88f, alpha)
        // Playground grass + football goal
        fillPaint.color = Color.argb(alpha, 34, 197, 94)
        canvas.drawRect(0f, h * 0.66f, w, h, fillPaint)
        canvas.drawLine(0f, h * 0.66f, w, h * 0.66f, strokePaint)
        drawGrassTufts(canvas, w, h * 0.68f, alpha)
        strokePaint.color = Color.argb(alpha, 248, 250, 252)
        strokePaint.strokeWidth = 5f
        canvas.drawRect(w * 0.74f, h * 0.52f, w * 0.92f, h * 0.70f, strokePaint)
        comicInkStroke(h, alpha)
      }

      BackgroundPreset.HOSPITAL_WARD -> {
        fillPaint.color = Color.argb(alpha, 236, 253, 245)
        canvas.drawRect(0f, 0f, w, h * 0.74f, fillPaint)
        drawOutlinedRect(canvas, RectF(0f, h * 0.54f, w, h * 0.74f), Color.parseColor("#A7F3D0"), alpha)
        // Red Cross Emblem
        drawOutlinedRect(canvas, RectF(w * 0.48f, h * 0.12f, w * 0.52f, h * 0.26f), Color.parseColor("#DC2626"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.44f, h * 0.17f, w * 0.56f, h * 0.21f), Color.parseColor("#DC2626"), alpha)
        // Hospital Bed on right
        drawOutlinedRoundRect(canvas, RectF(w * 0.62f, h * 0.56f, w * 0.92f, h * 0.70f), 8f, Color.parseColor("#FFFFFF"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.72f, h * 0.56f, w * 0.92f, h * 0.66f), Color.parseColor("#38BDF8"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.74f, w, h), Color.parseColor("#CBD5E1"), alpha)
      }

      BackgroundPreset.COURTROOM_KACHAHRI -> {
        fillPaint.color = Color.argb(alpha, 254, 243, 199)
        canvas.drawRect(0f, 0f, w, h * 0.74f, fillPaint)
        drawOutlinedRect(canvas, RectF(0f, h * 0.46f, w, h * 0.74f), Color.parseColor("#78350F"), alpha)
        drawOutlinedRoundRect(canvas, RectF(w * 0.30f, h * 0.34f, w * 0.70f, h * 0.64f), 8f, Color.parseColor("#5C280C"), alpha)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        canvas.drawCircle(w * 0.50f, h * 0.18f, h * 0.06f, fillPaint)
        canvas.drawCircle(w * 0.50f, h * 0.18f, h * 0.06f, strokePaint)
        drawOutlinedRect(canvas, RectF(0f, h * 0.74f, w, h), Color.parseColor("#92400E"), alpha)
      }

      BackgroundPreset.POLICE_THANA -> {
        fillPaint.color = Color.argb(alpha, 241, 245, 249)
        canvas.drawRect(0f, 0f, w, h * 0.74f, fillPaint)
        drawOutlinedRect(canvas, RectF(w * 0.05f, h * 0.16f, w * 0.32f, h * 0.74f), Color.parseColor("#1E293B"), alpha)
        strokePaint.color = Color.argb(alpha, 148, 163, 184)
        strokePaint.strokeWidth = 5f
        for (i in 1..4) {
          val bx = w * (0.05f + i * 0.054f)
          canvas.drawLine(bx, h * 0.16f, bx, h * 0.74f, strokePaint)
        }
        comicInkStroke(h, alpha)
        drawOutlinedRect(canvas, RectF(w * 0.48f, h * 0.12f, w * 0.66f, h * 0.22f), Color.parseColor("#DC2626"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.66f, h * 0.12f, w * 0.84f, h * 0.22f), Color.parseColor("#2563EB"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.52f, h * 0.58f, w * 0.86f, h * 0.74f), Color.parseColor("#78350F"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.74f, w, h), Color.parseColor("#64748B"), alpha)
      }

      BackgroundPreset.CITY_HIGHWAY -> {
        drawSky(canvas, w, h * 0.68f, "#1E293B", "#475569")
        val buildingColors = listOf("#334155", "#1E3A5F", "#3B3B58", "#27374D")
        for (i in 0..5) {
          val bx = i * w * 0.18f
          val bh = h * (0.28f + (i % 3) * 0.11f)
          drawOutlinedRect(canvas, RectF(bx, h * 0.68f - bh, bx + w * 0.16f, h * 0.68f), Color.parseColor(buildingColors[i % buildingColors.size]), alpha)
          fillPaint.color = Color.argb((alpha * 0.75f).toInt(), 253, 224, 71)
          for (wy in 0..2) {
            canvas.drawRect(bx + w * 0.03f, h * 0.68f - bh + wy * h * 0.08f + 16f, bx + w * 0.065f, h * 0.68f - bh + wy * h * 0.08f + 32f, fillPaint)
            canvas.drawRect(bx + w * 0.095f, h * 0.68f - bh + wy * h * 0.08f + 16f, bx + w * 0.13f, h * 0.68f - bh + wy * h * 0.08f + 32f, fillPaint)
          }
        }
        drawOutlinedRect(canvas, RectF(0f, h * 0.68f, w, h), Color.parseColor("#334155"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.74f, w, h), Color.parseColor("#1E293B"), alpha)
        fillPaint.color = Color.argb(alpha, 250, 204, 21)
        for (i in 0..6) {
          canvas.drawRect(i * w * 0.17f, h * 0.86f, i * w * 0.17f + w * 0.09f, h * 0.88f, fillPaint)
        }
      }

      BackgroundPreset.BAZAAR_MANDI -> {
        drawSky(canvas, w, h * 0.68f, "#FB923C", "#FEF3C7")
        drawClouds(canvas, w, h, alpha)
        val stalls = listOf(0.05f to "#DC2626", 0.36f to "#16A34A", 0.68f to "#2563EB")
        stalls.forEach { (sx, col) ->
          drawOutlinedRect(canvas, RectF(w * sx, h * 0.36f, w * (sx + 0.25f), h * 0.72f), Color.parseColor("#78350F"), alpha)
          drawOutlinedRoundRect(canvas, RectF(w * (sx - 0.02f), h * 0.30f, w * (sx + 0.27f), h * 0.40f), 8f, Color.parseColor(col), alpha)
          // Striped awning ribs
          fillPaint.color = Color.argb((alpha * 0.9f).toInt(), 255, 255, 255)
          canvas.drawRect(w * (sx + 0.04f), h * 0.305f, w * (sx + 0.09f), h * 0.395f, fillPaint)
          canvas.drawRect(w * (sx + 0.16f), h * 0.305f, w * (sx + 0.21f), h * 0.395f, fillPaint)
          fillPaint.color = Color.argb(alpha, 250, 204, 21)
          canvas.drawCircle(w * (sx + 0.08f), h * 0.60f, h * 0.03f, fillPaint)
          canvas.drawCircle(w * (sx + 0.08f), h * 0.60f, h * 0.03f, strokePaint)
          fillPaint.color = Color.argb(alpha, 249, 115, 22)
          canvas.drawCircle(w * (sx + 0.16f), h * 0.60f, h * 0.03f, fillPaint)
          canvas.drawCircle(w * (sx + 0.16f), h * 0.60f, h * 0.03f, strokePaint)
        }
        drawOutlinedRect(canvas, RectF(0f, h * 0.72f, w, h), Color.parseColor("#92400E"), alpha)
      }

      BackgroundPreset.LIVING_ROOM -> {
        fillPaint.color = Color.argb(alpha, 254, 243, 199)
        canvas.drawRect(0f, 0f, w, h * 0.72f, fillPaint)
        drawOutlinedRect(canvas, RectF(0f, h * 0.72f, w, h), Color.parseColor("#92400E"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.62f, h * 0.16f, w * 0.84f, h * 0.44f), Color.parseColor("#93C5FD"), alpha)
        canvas.drawLine(w * 0.73f, h * 0.16f, w * 0.73f, h * 0.44f, strokePaint)
        canvas.drawLine(w * 0.62f, h * 0.30f, w * 0.84f, h * 0.30f, strokePaint)
        // Outlined comic sofa + cushion creases
        drawOutlinedRoundRect(canvas, RectF(w * 0.14f, h * 0.50f, w * 0.50f, h * 0.74f), 14f, Color.parseColor("#E11D48"), alpha)
        canvas.drawLine(w * 0.26f, h * 0.54f, w * 0.26f, h * 0.73f, strokePaint)
        canvas.drawLine(w * 0.38f, h * 0.54f, w * 0.38f, h * 0.73f, strokePaint)
      }

      BackgroundPreset.AANGAN_RASOI -> {
        fillPaint.color = Color.argb(alpha, 254, 215, 170)
        canvas.drawRect(0f, 0f, w, h * 0.72f, fillPaint)
        drawOutlinedRect(canvas, RectF(0f, 0f, w, h * 0.14f), Color.parseColor("#9A3412"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.08f, h * 0.56f, w * 0.44f, h * 0.74f), Color.parseColor("#78350F"), alpha)
        fillPaint.color = Color.argb(alpha, 194, 65, 12)
        canvas.drawCircle(w * 0.22f, h * 0.51f, h * 0.055f, fillPaint); canvas.drawCircle(w * 0.22f, h * 0.51f, h * 0.055f, strokePaint)
        canvas.drawCircle(w * 0.34f, h * 0.52f, h * 0.045f, fillPaint); canvas.drawCircle(w * 0.34f, h * 0.52f, h * 0.045f, strokePaint)
        drawOutlinedRect(canvas, RectF(0f, h * 0.72f, w, h), Color.parseColor("#D97706"), alpha)
      }

      BackgroundPreset.SARKARI_DAFTAR -> {
        fillPaint.color = Color.argb(alpha, 226, 232, 240)
        canvas.drawRect(0f, 0f, w, h * 0.72f, fillPaint)
        drawOutlinedRect(canvas, RectF(w * 0.08f, h * 0.24f, w * 0.26f, h * 0.72f), Color.parseColor("#475569"), alpha)
        canvas.drawLine(w * 0.17f, h * 0.24f, w * 0.17f, h * 0.72f, strokePaint)
        drawOutlinedRect(canvas, RectF(w * 0.40f, h * 0.18f, w * 0.72f, h * 0.44f), Color.parseColor("#166534"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.44f, h * 0.56f, w * 0.86f, h * 0.74f), Color.parseColor("#92400E"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.72f, w, h), Color.parseColor("#94A3B8"), alpha)
      }

      BackgroundPreset.RAILWAY_STATION -> {
        drawSky(canvas, w, h * 0.55f, "#38BDF8", "#E0F2FE")
        drawClouds(canvas, w, h, alpha)
        drawOutlinedRect(canvas, RectF(w * 0.08f, h * 0.22f, w * 0.92f, h * 0.30f), Color.parseColor("#B91C1C"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.18f, h * 0.30f, w * 0.21f, h * 0.70f), Color.parseColor("#475569"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.80f, h * 0.30f, w * 0.83f, h * 0.70f), Color.parseColor("#475569"), alpha)
        drawOutlinedRoundRect(canvas, RectF(w * 0.36f, h * 0.34f, w * 0.64f, h * 0.46f), 6f, Color.parseColor("#FACC15"), alpha)
        textPaint.color = Color.argb(alpha, 15, 23, 42)
        textPaint.textSize = h * 0.045f
        canvas.drawText("STATION", w * 0.50f, h * 0.42f, textPaint)
        drawOutlinedRect(canvas, RectF(0f, h * 0.68f, w, h * 0.84f), Color.parseColor("#94A3B8"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.84f, w, h), Color.parseColor("#334155"), alpha)
      }

      BackgroundPreset.BUS_STAND -> {
        drawSky(canvas, w, h * 0.66f, "#0284C7", "#BAE6FD")
        drawClouds(canvas, w, h, alpha)
        drawOutlinedRect(canvas, RectF(w * 0.10f, h * 0.34f, w * 0.50f, h * 0.42f), Color.parseColor("#DC2626"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.14f, h * 0.42f, w * 0.16f, h * 0.72f), Color.parseColor("#334155"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.44f, h * 0.42f, w * 0.46f, h * 0.72f), Color.parseColor("#334155"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.18f, h * 0.60f, w * 0.42f, h * 0.66f), Color.parseColor("#FACC15"), alpha)
        drawTree(canvas, w * 0.80f, h * 0.70f, h * 0.90f, alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.70f, w, h), Color.parseColor("#334155"), alpha)
      }

      BackgroundPreset.AIRPORT_RUNWAY -> {
        drawSky(canvas, w, h * 0.68f, "#0284C7", "#E0F2FE")
        drawClouds(canvas, w, h, alpha)
        drawOutlinedRect(canvas, RectF(w * 0.76f, h * 0.26f, w * 0.82f, h * 0.68f), Color.parseColor("#64748B"), alpha)
        drawOutlinedRoundRect(canvas, RectF(w * 0.72f, h * 0.18f, w * 0.86f, h * 0.28f), 8f, Color.parseColor("#38BDF8"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.06f, h * 0.44f, w * 0.54f, h * 0.68f), Color.parseColor("#94A3B8"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.68f, w, h), Color.parseColor("#1E293B"), alpha)
        fillPaint.color = Color.argb(alpha, 255, 255, 255)
        for (i in 0..5) {
          canvas.drawRect(i * w * 0.18f + w * 0.04f, h * 0.82f, i * w * 0.18f + w * 0.13f, h * 0.85f, fillPaint)
        }
      }

      BackgroundPreset.KHULA_AASMAN -> {
        drawSky(canvas, w, h, "#0284C7", "#BAE6FD")
        fillPaint.color = Color.argb(alpha, 253, 224, 71)
        canvas.drawCircle(w * 0.85f, h * 0.18f, h * 0.09f, fillPaint)
        canvas.drawCircle(w * 0.85f, h * 0.18f, h * 0.09f, strokePaint)
        drawClouds(canvas, w, h, alpha)
        fillPaint.color = Color.argb((alpha * 0.80f).toInt(), 255, 255, 255)
        canvas.drawOval(RectF(w * 0.04f, h * 0.62f, w * 0.40f, h * 0.80f), fillPaint)
        canvas.drawOval(RectF(w * 0.56f, h * 0.55f, w * 0.96f, h * 0.76f), fillPaint)
      }

      BackgroundPreset.JUNGLE_PATH -> {
        drawSky(canvas, w, h * 0.68f, "#065F46", "#6EE7B7")
        drawTree(canvas, w * 0.12f, h * 0.72f, h * 1.15f, alpha, "#14532D")
        drawTree(canvas, w * 0.35f, h * 0.70f, h * 1.0f, alpha, "#166534")
        drawTree(canvas, w * 0.68f, h * 0.72f, h * 1.15f, alpha, "#15803D")
        drawTree(canvas, w * 0.90f, h * 0.70f, h * 1.05f, alpha, "#14532D")
        drawCartoonBushes(canvas, w, h * 0.70f, alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.70f, w, h), Color.parseColor("#16A34A"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.76f, w, h * 0.94f), Color.parseColor("#92400E"), alpha)
        drawGrassTufts(canvas, w, h * 0.76f, alpha)
      }

      BackgroundPreset.NADI_KINARA -> {
        drawSky(canvas, w, h * 0.56f, "#38BDF8", "#E0F2FE")
        drawClouds(canvas, w, h, alpha)
        fillPaint.color = Color.argb(alpha, 16, 185, 129)
        canvas.drawOval(RectF(-w * 0.1f, h * 0.42f, w * 0.65f, h * 0.72f), fillPaint)
        canvas.drawOval(RectF(-w * 0.1f, h * 0.42f, w * 0.65f, h * 0.72f), strokePaint)
        canvas.drawOval(RectF(w * 0.45f, h * 0.40f, w * 1.1f, h * 0.72f), fillPaint)
        canvas.drawOval(RectF(w * 0.45f, h * 0.40f, w * 1.1f, h * 0.72f), strokePaint)
        drawTree(canvas, w * 0.14f, h * 0.58f, h * 0.85f, alpha, "#16A34A")
        drawCartoonBushes(canvas, w, h * 0.57f, alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.60f, w, h), Color.parseColor("#0EA5E9"), alpha)
        fillPaint.color = Color.argb((alpha * 0.65f).toInt(), 224, 242, 254)
        for (i in 0..5) {
          canvas.drawRoundRect(RectF(w * (0.06f + i * 0.17f), h * (0.72f + (i % 2) * 0.08f), w * (0.16f + i * 0.17f), h * (0.735f + (i % 2) * 0.08f)), 4f, 4f, fillPaint)
        }
        drawOutlinedRect(canvas, RectF(0f, h * 0.56f, w, h * 0.62f), Color.parseColor("#92400E"), alpha)
      }

      BackgroundPreset.GAON_MELA -> {
        drawSky(canvas, w, h * 0.68f, "#FB7185", "#FDE68A")
        drawClouds(canvas, w, h, alpha)
        strokePaint.color = Color.argb(alpha, 255, 255, 255)
        strokePaint.strokeWidth = 4f
        canvas.drawCircle(w * 0.76f, h * 0.38f, h * 0.22f, strokePaint)
        canvas.drawLine(w * 0.76f, h * 0.38f, w * 0.66f, h * 0.68f, strokePaint)
        canvas.drawLine(w * 0.76f, h * 0.38f, w * 0.86f, h * 0.68f, strokePaint)
        comicInkStroke(h, alpha)
        val tent = Path().apply { moveTo(w * 0.06f, h * 0.44f); lineTo(w * 0.25f, h * 0.24f); lineTo(w * 0.44f, h * 0.44f); close() }
        fillPaint.color = Color.argb(alpha, 220, 38, 38)
        canvas.drawPath(tent, fillPaint); canvas.drawPath(tent, strokePaint)
        drawOutlinedRect(canvas, RectF(w * 0.08f, h * 0.44f, w * 0.42f, h * 0.70f), Color.parseColor("#FACC15"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.70f, w, h), Color.parseColor("#B45309"), alpha)
      }

      BackgroundPreset.RAAT_GAON -> {
        drawSky(canvas, w, h * 0.70f, "#0F172A", "#1E3A8A")
        fillPaint.color = Color.argb(alpha, 254, 240, 138)
        canvas.drawCircle(w * 0.80f, h * 0.18f, h * 0.065f, fillPaint)
        for (i in 0..10) {
          canvas.drawCircle(w * ((i * 0.09f + 0.05f) % 0.95f), h * (0.08f + (i % 4) * 0.09f), 2.5f, fillPaint)
        }
        drawOutlinedRect(canvas, RectF(w * 0.10f, h * 0.44f, w * 0.32f, h * 0.68f), Color.parseColor("#334155"), alpha)
        val hutRoof = Path().apply { moveTo(w * 0.07f, h * 0.45f); lineTo(w * 0.21f, h * 0.32f); lineTo(w * 0.35f, h * 0.45f); close() }
        fillPaint.color = Color.argb(alpha, 30, 41, 59)
        canvas.drawPath(hutRoof, fillPaint); canvas.drawPath(hutRoof, strokePaint)
        drawOutlinedRect(canvas, RectF(w * 0.16f, h * 0.50f, w * 0.24f, h * 0.58f), Color.parseColor("#FBBF24"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.68f, w, h), Color.parseColor("#1E293B"), alpha)
      }

      BackgroundPreset.GAON_KUAN_TALAB -> {
        drawSky(canvas, w, h * 0.64f, "#38BDF8", "#E0F2FE")
        drawClouds(canvas, w, h, alpha)
        drawTree(canvas, w * 0.14f, h * 0.66f, h * 1.05f, alpha, "#15803D")
        drawCartoonBushes(canvas, w, h * 0.65f, alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.64f, w, h), Color.parseColor("#65A30D"), alpha)
        fillPaint.color = Color.argb(alpha, 14, 165, 233)
        canvas.drawOval(RectF(w * 0.48f, h * 0.68f, w * 0.98f, h * 0.96f), fillPaint)
        canvas.drawOval(RectF(w * 0.48f, h * 0.68f, w * 0.98f, h * 0.96f), strokePaint)
        drawOutlinedRoundRect(canvas, RectF(w * 0.18f, h * 0.56f, w * 0.36f, h * 0.72f), 8f, Color.parseColor("#B45309"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.19f, h * 0.38f, w * 0.21f, h * 0.57f), Color.parseColor("#78350F"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.33f, h * 0.38f, w * 0.35f, h * 0.57f), Color.parseColor("#78350F"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.17f, h * 0.36f, w * 0.37f, h * 0.39f), Color.parseColor("#78350F"), alpha)
        fillPaint.color = Color.argb(alpha, 148, 163, 184)
        canvas.drawCircle(w * 0.27f, h * 0.43f, h * 0.032f, fillPaint)
        canvas.drawCircle(w * 0.27f, h * 0.43f, h * 0.032f, strokePaint)
        drawGrassTufts(canvas, w, h * 0.74f, alpha)
      }

      BackgroundPreset.CITY_DAYLIGHT_STREET -> {
        drawSky(canvas, w, h * 0.66f, "#0EA5E9", "#E0F2FE")
        drawClouds(canvas, w, h, alpha)
        val cols = listOf("#64748B", "#475569", "#0284C7", "#334155")
        for (i in 0..4) {
          val bx = w * (0.04f + i * 0.19f)
          val bh = h * (0.28f + (i % 2) * 0.12f)
          drawOutlinedRect(canvas, RectF(bx, h * 0.66f - bh, bx + w * 0.16f, h * 0.66f), Color.parseColor(cols[i % cols.size]), alpha)
          drawOutlinedRect(canvas, RectF(bx + w * 0.03f, h * 0.66f - bh + 18f, bx + w * 0.13f, h * 0.66f - bh + 38f), Color.parseColor("#BAE6FD"), alpha)
        }
        drawOutlinedRect(canvas, RectF(0f, h * 0.66f, w, h * 0.74f), Color.parseColor("#CBD5E1"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.74f, w, h), Color.parseColor("#334155"), alpha)
        fillPaint.color = Color.argb(alpha, 248, 250, 252)
        for (z in 0..4) {
          canvas.drawRect(w * (0.32f + z * 0.08f), h * 0.80f, w * (0.37f + z * 0.08f), h * 0.94f, fillPaint)
        }
      }

      BackgroundPreset.CITY_SKYLINE_PARK -> {
        drawSky(canvas, w, h * 0.62f, "#38BDF8", "#BAE6FD")
        drawClouds(canvas, w, h, alpha)
        for (i in 0..5) {
          val bx = w * (0.04f + i * 0.16f)
          val bh = h * (0.20f + (i % 3) * 0.08f)
          drawOutlinedRect(canvas, RectF(bx, h * 0.62f - bh, bx + w * 0.12f, h * 0.62f), Color.parseColor("#64748B"), alpha)
        }
        drawParkFence(canvas, w, h * 0.62f, alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.62f, w, h), Color.parseColor("#65A30D"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.76f, w, h * 0.90f), Color.parseColor("#F5F0E0"), alpha)
        drawCartoonBushes(canvas, w, h * 0.64f, alpha)
        drawTree(canvas, w * 0.16f, h * 0.64f, h, alpha, "#16A34A")
        drawTree(canvas, w * 0.84f, h * 0.64f, h * 0.95f, alpha, "#15803D")
        drawOutlinedRoundRect(canvas, RectF(w * 0.40f, h * 0.62f, w * 0.60f, h * 0.71f), 6f, Color.parseColor("#92400E"), alpha)
        drawGrassTufts(canvas, w, h * 0.76f, alpha)
      }

      BackgroundPreset.MEDICAL_STORE_BAZAAR -> {
        drawSky(canvas, w, h * 0.66f, "#38BDF8", "#E0F2FE")
        drawClouds(canvas, w, h, alpha)
        drawOutlinedRect(canvas, RectF(w * 0.10f, h * 0.24f, w * 0.56f, h * 0.72f), Color.parseColor("#F1F5F9"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.08f, h * 0.20f, w * 0.58f, h * 0.30f), Color.parseColor("#16A34A"), alpha)
        fillPaint.color = Color.argb(alpha, 220, 38, 38)
        canvas.drawRect(w * 0.14f, h * 0.22f, w * 0.16f, h * 0.28f, fillPaint)
        canvas.drawRect(w * 0.125f, h * 0.242f, w * 0.175f, h * 0.258f, fillPaint)
        textPaint.color = Color.argb(alpha, 255, 255, 255)
        textPaint.textSize = h * 0.040f
        canvas.drawText("MEDICAL STORE", w * 0.38f, h * 0.265f, textPaint)
        drawOutlinedRect(canvas, RectF(w * 0.62f, h * 0.32f, w * 0.94f, h * 0.72f), Color.parseColor("#FDE68A"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.60f, h * 0.28f, w * 0.96f, h * 0.35f), Color.parseColor("#EA580C"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.72f, w, h), Color.parseColor("#475569"), alpha)
      }

      BackgroundPreset.PAHAD_VALLEY -> {
        drawSky(canvas, w, h * 0.66f, "#0284C7", "#BAE6FD")
        drawClouds(canvas, w, h, alpha)
        val m1 = Path().apply { moveTo(0f, h * 0.66f); lineTo(w * 0.26f, h * 0.20f); lineTo(w * 0.54f, h * 0.66f); close() }
        val m2 = Path().apply { moveTo(w * 0.38f, h * 0.66f); lineTo(w * 0.72f, h * 0.16f); lineTo(w * 1.04f, h * 0.66f); close() }
        fillPaint.color = Color.argb(alpha, 71, 85, 105)
        canvas.drawPath(m1, fillPaint); canvas.drawPath(m1, strokePaint)
        fillPaint.color = Color.argb(alpha, 51, 65, 85)
        canvas.drawPath(m2, fillPaint); canvas.drawPath(m2, strokePaint)
        val snow = Path().apply { moveTo(w * 0.63f, h * 0.30f); lineTo(w * 0.72f, h * 0.16f); lineTo(w * 0.81f, h * 0.30f); close() }
        fillPaint.color = Color.argb(alpha, 248, 250, 252)
        canvas.drawPath(snow, fillPaint); canvas.drawPath(snow, strokePaint)
        drawOutlinedRect(canvas, RectF(w * 0.70f, h * 0.34f, w * 0.75f, h * 0.72f), Color.parseColor("#38BDF8"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.66f, w, h), Color.parseColor("#16A34A"), alpha)
        drawCartoonBushes(canvas, w, h * 0.67f, alpha)
        drawTree(canvas, w * 0.14f, h * 0.68f, h * 0.9f, alpha, "#14532D")
        drawTree(canvas, w * 0.88f, h * 0.68f, h * 0.95f, alpha, "#14532D")
        drawGrassTufts(canvas, w, h * 0.72f, alpha)
      }

      BackgroundPreset.DESERT_DUNES -> {
        drawSky(canvas, w, h * 0.62f, "#F97316", "#FEF08A")
        fillPaint.color = Color.argb(alpha, 254, 240, 138)
        canvas.drawCircle(w * 0.78f, h * 0.18f, h * 0.085f, fillPaint)
        canvas.drawCircle(w * 0.78f, h * 0.18f, h * 0.085f, strokePaint)
        fillPaint.color = Color.argb(alpha, 245, 158, 11)
        canvas.drawOval(RectF(-w * 0.15f, h * 0.46f, w * 0.65f, h * 0.86f), fillPaint)
        canvas.drawOval(RectF(-w * 0.15f, h * 0.46f, w * 0.65f, h * 0.86f), strokePaint)
        fillPaint.color = Color.argb(alpha, 217, 119, 6)
        canvas.drawOval(RectF(w * 0.35f, h * 0.42f, w * 1.15f, h * 0.88f), fillPaint)
        canvas.drawOval(RectF(w * 0.35f, h * 0.42f, w * 1.15f, h * 0.88f), strokePaint)
        drawOutlinedRect(canvas, RectF(0f, h * 0.68f, w, h), Color.parseColor("#FBBF24"), alpha)
        drawOutlinedRoundRect(canvas, RectF(w * 0.16f, h * 0.46f, w * 0.19f, h * 0.70f), 8f, Color.parseColor("#15803D"), alpha)
        drawOutlinedRoundRect(canvas, RectF(w * 0.12f, h * 0.52f, w * 0.17f, h * 0.56f), 6f, Color.parseColor("#15803D"), alpha)
        drawOutlinedRoundRect(canvas, RectF(w * 0.18f, h * 0.50f, w * 0.23f, h * 0.54f), 6f, Color.parseColor("#15803D"), alpha)
      }

      BackgroundPreset.KHAI_KHADDA -> {
        drawSky(canvas, w, h * 0.54f, "#0284C7", "#E2E8F0")
        drawClouds(canvas, w, h, alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.54f, w * 0.34f, h), Color.parseColor("#78350F"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.66f, h * 0.54f, w, h), Color.parseColor("#78350F"), alpha)
        fillPaint.shader = LinearGradient(0f, h * 0.54f, 0f, h, Color.parseColor("#451A03"), Color.parseColor("#020617"), Shader.TileMode.CLAMP)
        canvas.drawRect(w * 0.34f, h * 0.54f, w * 0.66f, h, fillPaint)
        fillPaint.shader = null
        drawOutlinedRect(canvas, RectF(0f, h * 0.52f, w * 0.34f, h * 0.57f), Color.parseColor("#65A30D"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.66f, h * 0.52f, w, h * 0.57f), Color.parseColor("#65A30D"), alpha)
      }

      BackgroundPreset.JHOPDI_JHUGGI -> {
        drawSky(canvas, w, h * 0.64f, "#7DD3FC", "#FEF3C7")
        drawClouds(canvas, w, h, alpha)
        val huts = listOf(0.06f to "#D97706", 0.36f to "#2563EB", 0.66f to "#EA580C")
        huts.forEach { (hx, tarpHex) ->
          drawOutlinedRect(canvas, RectF(w * hx, h * 0.44f, w * (hx + 0.24f), h * 0.70f), Color.parseColor("#D6D3D1"), alpha)
          fillPaint.color = Color.parseColor(tarpHex)
          fillPaint.alpha = alpha
          val tarp = Path().apply {
            moveTo(w * (hx - 0.02f), h * 0.46f); lineTo(w * (hx + 0.12f), h * 0.31f); lineTo(w * (hx + 0.26f), h * 0.46f); close()
          }
          canvas.drawPath(tarp, fillPaint); canvas.drawPath(tarp, strokePaint)
          drawOutlinedRect(canvas, RectF(w * (hx + 0.09f), h * 0.54f, w * (hx + 0.15f), h * 0.70f), Color.parseColor("#44403C"), alpha)
        }
        drawOutlinedRect(canvas, RectF(0f, h * 0.70f, w, h), Color.parseColor("#92400E"), alpha)
        drawGrassTufts(canvas, w, h * 0.71f, alpha)
      }

      BackgroundPreset.ARMY_CAMP -> {
        drawSky(canvas, w, h * 0.64f, "#38BDF8", "#DBEAFE")
        drawClouds(canvas, w, h, alpha)
        val tent1 = Path().apply { moveTo(w * 0.06f, h * 0.66f); lineTo(w * 0.22f, h * 0.38f); lineTo(w * 0.38f, h * 0.66f); close() }
        val tent2 = Path().apply { moveTo(w * 0.34f, h * 0.66f); lineTo(w * 0.50f, h * 0.40f); lineTo(w * 0.66f, h * 0.66f); close() }
        fillPaint.color = Color.argb(alpha, 63, 98, 18)
        canvas.drawPath(tent1, fillPaint); canvas.drawPath(tent1, strokePaint)
        fillPaint.color = Color.argb(alpha, 77, 124, 15)
        canvas.drawPath(tent2, fillPaint); canvas.drawPath(tent2, strokePaint)
        drawOutlinedRect(canvas, RectF(w * 0.78f, h * 0.32f, w * 0.80f, h * 0.68f), Color.parseColor("#78350F"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.88f, h * 0.32f, w * 0.90f, h * 0.68f), Color.parseColor("#78350F"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.75f, h * 0.26f, w * 0.93f, h * 0.34f), Color.parseColor("#78350F"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.50f, h * 0.18f, w * 0.60f, h * 0.21f), Color.parseColor("#F97316"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.50f, h * 0.21f, w * 0.60f, h * 0.24f), Color.parseColor("#FFFFFF"), alpha)
        drawOutlinedRect(canvas, RectF(w * 0.50f, h * 0.24f, w * 0.60f, h * 0.27f), Color.parseColor("#16A34A"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.66f, w, h), Color.parseColor("#92400E"), alpha)
        drawGrassTufts(canvas, w, h * 0.68f, alpha)
      }

      BackgroundPreset.MANDIR_TEMPLE -> {
        drawSky(canvas, w, h * 0.66f, "#FB923C", "#FEF3C7")
        drawClouds(canvas, w, h, alpha)
        drawOutlinedRect(canvas, RectF(w * 0.28f, h * 0.42f, w * 0.72f, h * 0.72f), Color.parseColor("#FDBA74"), alpha)
        val shikhara = Path().apply { moveTo(w * 0.34f, h * 0.42f); lineTo(w * 0.50f, h * 0.14f); lineTo(w * 0.66f, h * 0.42f); close() }
        fillPaint.color = Color.argb(alpha, 234, 88, 12)
        canvas.drawPath(shikhara, fillPaint); canvas.drawPath(shikhara, strokePaint)
        drawOutlinedRect(canvas, RectF(w * 0.50f, h * 0.08f, w * 0.58f, h * 0.14f), Color.parseColor("#DC2626"), alpha)
        drawOutlinedRoundRect(canvas, RectF(w * 0.44f, h * 0.52f, w * 0.56f, h * 0.72f), 14f, Color.parseColor("#78350F"), alpha)
        drawOutlinedRect(canvas, RectF(0f, h * 0.72f, w, h), Color.parseColor("#FED7AA"), alpha)
      }

      BackgroundPreset.CUSTOM_IMAGE -> {
        fillPaint.color = Color.argb(alpha, 0, 177, 64)
        canvas.drawRect(0f, 0f, w, h, fillPaint)
      }

      else -> ExpandedBackgroundRenderer.drawExtraBackground(canvas, w, h, preset, alpha)
    }
  }

  private fun drawMediaCardOrBitmap(
    canvas: Canvas,
    state: EvaluatedElementState,
    baseSizePx: Float,
    bmp: Bitmap?,
    fallbackLabel: String,
  ) {
    val alpha = (255 * state.opacity).toInt().coerceIn(0, 255)
    if (alpha == 0) return
    canvas.save()
    canvas.translate(state.worldX, state.worldY)
    canvas.rotate(state.worldRotationDeg)
    canvas.scale(
      state.worldScale * (if (state.flipX) -1f else 1f),
      state.worldScale * (if (state.element.flipY) -1f else 1f),
    )

    if (bmp != null) {
      val aspect = bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()
      val h = baseSizePx
      val w = h * aspect
      fillPaint.alpha = alpha
      canvas.drawBitmap(bmp, null, RectF(-w * 0.5f, -h * 0.5f, w * 0.5f, h * 0.5f), fillPaint)
      fillPaint.alpha = 255
    } else {
      val w = baseSizePx * 1.2f
      val h = baseSizePx * 0.8f
      fillPaint.color = Color.argb(alpha, 30, 41, 59)
      canvas.drawRoundRect(RectF(-w * 0.5f, -h * 0.5f, w * 0.5f, h * 0.5f), 16f, 16f, fillPaint)
      strokePaint.color = Color.argb(alpha, 34, 211, 238)
      strokePaint.strokeWidth = 3f
      canvas.drawRoundRect(RectF(-w * 0.5f, -h * 0.5f, w * 0.5f, h * 0.5f), 16f, 16f, strokePaint)
      textPaint.color = Color.argb(alpha, 241, 245, 249)
      textPaint.textSize = baseSizePx * 0.15f
      canvas.drawText(fallbackLabel, 0f, 6f, textPaint)
    }
    canvas.restore()
  }



  private fun drawTextOverlay(
    canvas: Canvas,
    state: EvaluatedElementState,
    stageH: Float,
  ) {
    val el = state.element
    val alpha = (255 * state.opacity).toInt().coerceIn(0, 255)
    if (alpha == 0) return
    canvas.save()
    canvas.translate(state.worldX, state.worldY)
    canvas.rotate(state.worldRotationDeg)
    canvas.scale(state.worldScale, state.worldScale)

    val fontSize = (stageH * 0.048f * (el.textSizeSp / 24f)).coerceIn(14f, 108f)
    textPaint.textSize = fontSize
    val textW = textPaint.measureText(el.textContent)
    val padX = fontSize * 0.65f
    val padY = fontSize * 0.45f
    val bgRect = RectF(-textW * 0.5f - padX, -fontSize - padY * 0.4f, textW * 0.5f + padX, padY)

    val bgA = (((el.textBgHex ushr 24) and 0xFF) * state.opacity).toInt().coerceIn(0, 255)
    if (bgA > 4) {
      val bgR = ((el.textBgHex ushr 16) and 0xFF).toInt()
      val bgG = ((el.textBgHex ushr 8) and 0xFF).toInt()
      val bgB = (el.textBgHex and 0xFF).toInt()
      fillPaint.color = Color.argb(bgA, bgR, bgG, bgB)
      canvas.drawRoundRect(bgRect, 14f, 14f, fillPaint)
    }

    // Drop shadow
    textPaint.style = Paint.Style.FILL
    textPaint.color = Color.argb((alpha * 0.55f).toInt(), 0, 0, 0)
    canvas.drawText(el.textContent, 2f, -fontSize * 0.15f + 2f, textPaint)

    // Colorful outline stroke
    val outA = (((el.textOutlineHex ushr 24) and 0xFF).takeIf { it > 0 } ?: 255)
    val outR = ((el.textOutlineHex ushr 16) and 0xFF).toInt()
    val outG = ((el.textOutlineHex ushr 8) and 0xFF).toInt()
    val outB = (el.textOutlineHex and 0xFF).toInt()
    if (outA > 8) {
      textPaint.style = Paint.Style.STROKE
      textPaint.strokeWidth = (fontSize * 0.14f).coerceIn(2f, 9f)
      textPaint.strokeJoin = Paint.Join.ROUND
      textPaint.color = Color.argb((outA * state.opacity).toInt().coerceIn(0, 255), outR, outG, outB)
      canvas.drawText(el.textContent, 0f, -fontSize * 0.15f, textPaint)
    }

    // Crisp colorful fill
    val txR = ((el.textColorHex ushr 16) and 0xFF).toInt()
    val txG = ((el.textColorHex ushr 8) and 0xFF).toInt()
    val txB = (el.textColorHex and 0xFF).toInt()
    textPaint.style = Paint.Style.FILL
    textPaint.color = Color.argb(alpha, txR, txG, txB)
    canvas.drawText(el.textContent, 0f, -fontSize * 0.15f, textPaint)

    canvas.restore()
  }

  /**
   * Computes an accurate axis-aligned bounding box around the entire rendered element
   * so selection outlines and tap hit-testing wrap head-to-toe around characters, full houses/trees/vehicles,
   * imported PNG/video frames, text overlays, and stickers instead of hovering at the bottom anchor.
   */
  internal fun computeSelectionBounds(
    state: EvaluatedElementState,
    stageH: Float,
    context: Context? = null,
  ): RectF {
    val el = state.element
    val sc = state.worldScale.coerceAtLeast(0.10f)
    val wx = state.worldX
    val wy = state.worldY

    fun rotatedCenteredBox(halfW: Float, halfH: Float, centerX: Float = wx, centerY: Float = wy): RectF {
      val rad = state.worldRotationDeg * (PI.toFloat() / 180f)
      val c = kotlin.math.abs(kotlin.math.cos(rad))
      val s = kotlin.math.abs(kotlin.math.sin(rad))
      val rw = halfW * c + halfH * s
      val rh = halfW * s + halfH * c
      return RectF(centerX - rw, centerY - rh, centerX + rw, centerY + rh)
    }

    return when (el.type) {
      StageElementType.CHARACTER -> {
        val charH = stageH * 0.46f * sc * el.rigStyle.heightFactor
        val rig = state.evaluatedRig
        if (rig != null && rig.bones.isNotEmpty()) {
          var minX = Float.POSITIVE_INFINITY
          var maxX = Float.NEGATIVE_INFINITY
          var minY = Float.POSITIVE_INFINITY
          var maxY = Float.NEGATIVE_INFINITY
          rig.bones.values.forEach { b ->
            minX = minOf(minX, b.startX, b.endX)
            maxX = maxOf(maxX, b.startX, b.endX)
            minY = minOf(minY, b.startY, b.endY)
            maxY = maxOf(maxY, b.startY, b.endY)
          }
          val headBone = rig.bones[BoneId.HEAD]
          val headLen = headBone?.let { hypot(it.endX - it.startX, it.endY - it.startY) } ?: (charH * 0.24f)
          val padTop = maxOf(headLen * 0.85f, charH * 0.14f)
          val padSide = maxOf(headLen * 0.56f, charH * 0.13f)
          val padBot = charH * 0.055f
          RectF(minX - padSide, minY - padTop, maxX + padSide, maxY + padBot)
        } else {
          val halfW = charH * 0.28f
          RectF(wx - halfW, wy - charH * 1.04f, wx + halfW, wy + charH * 0.06f)
        }
      }
      StageElementType.IMAGE_PNG -> {
        val bmp = StageMediaBitmapCache.getImage(el.mediaPath, trimTransparency = true)
        val baseH = stageH * 0.42f * sc
        val halfH = baseH * 0.5f
        val halfW = if (bmp != null) {
          val aspect = (bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()).coerceIn(0.25f, 4.0f)
          baseH * aspect * 0.5f
        } else baseH * 0.6f
        rotatedCenteredBox(halfW + 6f, halfH + 6f)
      }
      StageElementType.VIDEO_CLIP -> {
        val frame = if (context != null) StageMediaBitmapCache.getVideoFrame(context, el.mediaPath, el.sourceStartMs) else null
        val baseH = stageH * 0.58f * sc
        val halfH = baseH * 0.5f
        val halfW = if (frame != null) {
          val aspect = (frame.width.toFloat() / frame.height.coerceAtLeast(1).toFloat()).coerceIn(0.25f, 4.0f)
          baseH * aspect * 0.5f
        } else baseH * 0.85f
        rotatedCenteredBox(halfW + 6f, halfH + 6f)
      }
      StageElementType.TEXT_OVERLAY -> {
        val fontSize = (stageH * 0.048f * (el.textSizeSp / 24f)).coerceIn(14f, 108f) * sc
        textPaint.textSize = (stageH * 0.048f * (el.textSizeSp / 24f)).coerceIn(14f, 108f)
        val textW = textPaint.measureText(el.textContent) * sc
        val padX = fontSize * 0.65f
        val padY = fontSize * 0.45f
        val boxTop = wy - fontSize - padY * 0.4f
        val boxBot = wy + padY
        rotatedCenteredBox(textW * 0.5f + padX, (boxBot - boxTop) * 0.5f, wx, (boxTop + boxBot) * 0.5f)
      }
      StageElementType.PROP_VEHICLE -> {
        if (el.propCategory == PropCategory.CUSTOM_PNG) {
          val bmp = StageMediaBitmapCache.getImage(el.mediaPath, trimTransparency = true)
          val baseH = stageH * 0.28f * sc
          val halfH = baseH * 0.5f
          val halfW = if (bmp != null) {
            val aspect = (bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()).coerceIn(0.25f, 4.0f)
            baseH * aspect * 0.5f
          } else baseH * 0.6f
          rotatedCenteredBox(halfW + 6f, halfH + 6f)
        } else {
          val s = stageH * 0.14f * sc
          val cat = el.propCategory
          val (halfW, topSpan, botSpan) = when {
            cat in setOf(
              PropCategory.BUILDING_APARTMENT, PropCategory.BUILDING_GLASS_TOWER,
              PropCategory.BUILDING_SKYSCRAPER, PropCategory.BUILDING_MARKET_SHOP,
              PropCategory.BUILDING_SCHOOL_HOSPITAL,
            ) -> Triple(s * 1.38f, s * 3.15f, s * 0.14f)
            cat in setOf(
              PropCategory.HOUSE_MAKAAN, PropCategory.HOUSE_DOUBLE_VILLA, PropCategory.HOUSE_COTTAGE,
              PropCategory.HOUSE_VILLAGE_HAVELI, PropCategory.HOUSE_KACHCHA,
              PropCategory.JHOPDI_HUT, PropCategory.JHOPDI_BAMBOO, PropCategory.JHOPDI_DOME,
              PropCategory.JHOPDI_RIVER_CABIN, PropCategory.JHOPDI_TENT_CAMP,
            ) -> Triple(s * 1.48f, s * 2.25f, s * 0.14f)
            cat == PropCategory.PED_TREE -> Triple(s * 1.25f, s * 2.75f, s * 0.14f)
            cat in setOf(
              PropCategory.CHAIR_KURSI, PropCategory.TABLE_MEJ, PropCategory.CHARPAI_COT,
              PropCategory.CHULHA_STOVE, PropCategory.STANDING_MIC, PropCategory.TRIPOD_CAMERA,
              PropCategory.PODIUM_MIC, PropCategory.BOOM_STUDIO_MIC,
            ) -> Triple(s * 0.92f, s * 1.55f, s * 0.16f)
            cat.isVehicle -> Triple(s * 1.95f, s * 1.95f, s * 0.18f)
            cat == PropCategory.PICNIC_MAT -> Triple(s * 1.65f, s * 0.52f, s * 0.36f)
            cat == PropCategory.GHAS_GRASS -> Triple(s * 1.15f, s * 0.72f, s * 0.14f)
            else -> Triple(s * 0.68f, s * 0.82f, s * 0.52f)
          }
          val cxLocal = wx
          val cyLocal = wy + (botSpan - topSpan) * 0.5f
          rotatedCenteredBox(halfW + 6f, (topSpan + botSpan) * 0.5f + 6f, cxLocal, cyLocal)
        }
      }
      StageElementType.STICKER -> {
        val half = stageH * 0.12f * sc + 8f
        rotatedCenteredBox(half, half)
      }
      StageElementType.LIVE_FX -> {
        val half = stageH * 0.18f * sc + 8f
        rotatedCenteredBox(half, half)
      }
      StageElementType.PARTICLE_FX, StageElementType.BACKGROUND -> RectF(wx - 24f, wy - 24f, wx + 24f, wy + 24f)
    }
  }

  fun hitTestStage(
    touchX: Float,
    touchY: Float,
    widthPx: Float,
    heightPx: Float,
    states: List<EvaluatedElementState>,
    camera: EvaluatedCamera,
    selectedElementId: String?,
    ikEnabled: Boolean = false,
  ): StageHitTarget? {
    val cx = widthPx * 0.5f
    val cy = heightPx * 0.5f
    val unPannedX = (touchX - cx) / camera.zoom + cx - (camera.panX + camera.shakeOffsetX) * widthPx
    val unPannedY = (touchY - cy) / camera.zoom + cy - (camera.panY + camera.shakeOffsetY) * heightPx

    if (ikEnabled) {
      val selectedState = states.firstOrNull { it.element.id == selectedElementId && !it.element.locked }
      if (selectedState?.evaluatedRig != null) {
        val hitRadius = (heightPx * 0.048f).coerceIn(22f, 44f)
        val bestBone = selectedState.evaluatedRig.bones.entries.minByOrNull { (_, b) ->
          hypot(unPannedX - b.endX, unPannedY - b.endY)
        }
        if (bestBone != null && hypot(unPannedX - bestBone.value.endX, unPannedY - bestBone.value.endY) <= hitRadius) {
          return StageHitTarget.BoneHandle(selectedState.element.id, bestBone.key)
        }
      }
    }

    val foreground = states.filter {
      !it.element.locked && it.element.type != StageElementType.BACKGROUND && it.element.type != StageElementType.PARTICLE_FX
    }.asReversed()
    for (state in foreground) {
      val box = computeSelectionBounds(state, heightPx)
      val hitPad = 14f
      if (unPannedX in (box.left - hitPad)..(box.right + hitPad) && unPannedY in (box.top - hitPad)..(box.bottom + hitPad)) {
        return StageHitTarget.ElementBody(state.element.id)
      }
    }
    return null
  }
}
