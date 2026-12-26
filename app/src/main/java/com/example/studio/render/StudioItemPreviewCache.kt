package com.example.studio.render

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.studio.model.BackgroundPreset
import com.example.studio.model.CharacterAction
import com.example.studio.model.CustomCharacterTemplate
import com.example.studio.model.CustomSceneTemplate
import com.example.studio.model.FacialExpression
import com.example.studio.model.LiveNatureFx
import com.example.studio.model.MouthShape
import com.example.studio.model.ParticlePreset
import com.example.studio.model.PropCategory
import com.example.studio.model.RigBodyForm
import com.example.studio.model.StageElement
import com.example.studio.model.StageElementType
import com.example.studio.model.StickerPreset
import com.example.studio.rig.BuiltInCharacterPreset
import com.example.studio.rig.ChromaToonsRigEngine
import com.example.studio.rig.CustomSpriteSheetCache
import com.example.studio.rig.VectorCharacterRenderer
import com.example.studio.timeline.EvaluatedElementState
import kotlinx.coroutines.yield

/**
 * Memory-bounded 1:1 preview thumbnail cache for Create panels (Characters, Vehicles,
 * Props, Scenes, Live FX, Particles, Stickers). Renders deterministic vector/PNG
 * thumbnails asynchronously on the main dispatcher so shared Paint objects on render
 * singletons never race across worker threads.
 */
object StudioItemPreviewCache {

  private const val THUMB_SIZE_PX = 104

  private val cache = object : LruCache<String, ImageBitmap>(240) {}
  private val bgTilePaint = Paint(Paint.ANTI_ALIAS_FLAG)

  fun peek(key: String): ImageBitmap? = cache.get(key)

  fun invalidate(key: String) {
    cache.remove(key)
  }

  fun getOrRender(
    key: String,
    darkBackdrop: Boolean = false,
    renderer: (Canvas, Float, Float) -> Unit,
  ): ImageBitmap? {
    cache.get(key)?.let { return it }
    return try {
      val bmp = Bitmap.createBitmap(THUMB_SIZE_PX, THUMB_SIZE_PX, Bitmap.Config.ARGB_8888)
      val c = Canvas(bmp)
      val s = THUMB_SIZE_PX.toFloat()
      if (darkBackdrop) {
        bgTilePaint.shader = LinearGradient(
          0f, 0f, 0f, s,
          Color.rgb(19, 27, 46),
          Color.rgb(11, 16, 29),
          Shader.TileMode.CLAMP,
        )
        c.drawRect(0f, 0f, s, s, bgTilePaint)
        bgTilePaint.shader = null
      }
      renderer(c, s, s)
      val img = bmp.asImageBitmap()
      cache.put(key, img)
      img
    } catch (_: OutOfMemoryError) {
      cache.evictAll()
      null
    }
  }

  fun characterRenderer(preset: BuiltInCharacterPreset): (Canvas, Float, Float) -> Unit = { canvas, w, h ->
    val st = preset.style
    val rawPose = ChromaToonsRigEngine.evaluateProceduralPose(
      action = CharacterAction.IDLE,
      elapsedInActionMs = 300L,
      speakingEnergy = 0f,
      isFrontView = st.isFrontView,
    )
    val pose = ChromaToonsRigEngine.adaptPoseForCreature(rawPose, st.bodyForm, st.creatureSpecies)
    val anchorY = if (st.bodyForm == RigBodyForm.HUMAN) h * 0.90f else h * 0.84f
    val charH = if (st.bodyForm == RigBodyForm.HUMAN) h * 0.84f else h * 0.78f
    val rig = ChromaToonsRigEngine.computeWorldSkeleton(
      pose = pose,
      anchorX = w * 0.5f,
      anchorY = anchorY,
      charHeightPx = charH,
      rootRotationDeg = 0f,
      flipX = false,
      flipY = false,
      expression = FacialExpression.HAPPY,
      mouthShape = MouthShape.CLOSED,
      isBlinking = false,
      bodyForm = st.bodyForm,
      creatureSpecies = st.creatureSpecies,
      bodyBuild = st.bodyBuild,
      isElder = st.hasWrinkles || st.hasWalkingStick,
      timeMs = 300L,
      isFrontView = st.isFrontView,
      widthFactor = st.widthFactor,
    )
    VectorCharacterRenderer.drawCharacter(
      canvas = canvas,
      rig = rig,
      style = st,
      charHeightPx = charH,
      opacity = 1f,
      anchorX = w * 0.5f,
      anchorY = anchorY,
      showIkHandles = false,
    )
  }

  fun customCharacterRenderer(template: CustomCharacterTemplate): (Canvas, Float, Float) -> Unit = { canvas, w, h ->
    val st = template.toRigStyle()
    val rawPose = ChromaToonsRigEngine.evaluateProceduralPose(
      action = CharacterAction.IDLE,
      elapsedInActionMs = 300L,
      speakingEnergy = 0f,
      isFrontView = st.isFrontView,
    )
    val anchorY = h * 0.90f
    val charH = h * 0.84f
    val rig = ChromaToonsRigEngine.computeWorldSkeleton(
      pose = rawPose,
      anchorX = w * 0.5f,
      anchorY = anchorY,
      charHeightPx = charH,
      rootRotationDeg = 0f,
      flipX = false,
      flipY = false,
      expression = FacialExpression.HAPPY,
      mouthShape = MouthShape.CLOSED,
      isBlinking = false,
      bodyForm = st.bodyForm,
      creatureSpecies = st.creatureSpecies,
      bodyBuild = st.bodyBuild,
      isElder = false,
      timeMs = 300L,
      isFrontView = st.isFrontView,
      widthFactor = st.widthFactor,
    )
    VectorCharacterRenderer.drawCharacter(
      canvas = canvas,
      rig = rig,
      style = st,
      charHeightPx = charH,
      opacity = 1f,
      anchorX = w * 0.5f,
      anchorY = anchorY,
      showIkHandles = false,
    )
  }

  fun propRenderer(cat: PropCategory): (Canvas, Float, Float) -> Unit = { canvas, w, h ->
    val isTallArchitectural = cat == PropCategory.HOUSE_MAKAAN ||
      cat == PropCategory.HOUSE_DOUBLE_VILLA ||
      cat == PropCategory.HOUSE_COTTAGE ||
      cat == PropCategory.HOUSE_VILLAGE_HAVELI ||
      cat == PropCategory.HOUSE_KACHCHA ||
      cat == PropCategory.JHOPDI_HUT ||
      cat == PropCategory.JHOPDI_BAMBOO ||
      cat == PropCategory.JHOPDI_DOME ||
      cat == PropCategory.JHOPDI_RIVER_CABIN ||
      cat == PropCategory.JHOPDI_TENT_CAMP ||
      cat == PropCategory.BUILDING_APARTMENT ||
      cat == PropCategory.BUILDING_GLASS_TOWER ||
      cat == PropCategory.BUILDING_MARKET_SHOP ||
      cat == PropCategory.BUILDING_SKYSCRAPER ||
      cat == PropCategory.BUILDING_SCHOOL_HOSPITAL ||
      cat == PropCategory.PED_TREE
    val isTallStandProp = cat == PropCategory.STANDING_MIC || cat == PropCategory.TRIPOD_CAMERA
    val isTallBaseProp = cat.isVehicle || isTallArchitectural || isTallStandProp
    val anchorY = when {
      isTallStandProp -> h * 0.86f
      isTallBaseProp -> h * 0.82f
      else -> h * 0.52f
    }
    val stageH = when {
      cat.isVehicle -> h * 1.35f
      cat == PropCategory.BUILDING_SKYSCRAPER || cat == PropCategory.BUILDING_GLASS_TOWER || cat == PropCategory.BUILDING_APARTMENT -> h * 1.36f
      isTallArchitectural -> h * 1.48f
      isTallStandProp -> h * 2.15f
      else -> h * 2.85f
    }
    val state = EvaluatedElementState(
      element = StageElement(
        name = cat.label,
        type = StageElementType.PROP_VEHICLE,
        propCategory = cat,
      ),
      worldX = w * 0.5f,
      worldY = anchorY,
      worldScale = 1f,
      worldRotationDeg = 0f,
      opacity = 1f,
      wheelSpinDeg = 0f,
      rotorSpinDeg = 0f,
      activeLink = null,
      evaluatedRig = null,
      basePose = null,
    )
    PropAndVehicleRenderer.drawPropOrVehicle(canvas, state, stageH)
  }

  fun backgroundRenderer(preset: BackgroundPreset): (Canvas, Float, Float) -> Unit = { canvas, w, h ->
    StudioStageRenderer.drawBackgroundPresetVector(canvas, w, h, preset, alpha = 255)
  }

  fun customPropRenderer(imagePath: String): (Canvas, Float, Float) -> Unit = { canvas, w, h ->
    val bmp = if (com.example.studio.model.isAnimatedGifPath(imagePath)) {
      AnimatedGifCache.getFrame(imagePath, 0L)
    } else {
      CustomSpriteSheetCache.loadPartBitmap(imagePath, maxDimPx = 180)
    }
    if (bmp != null && !bmp.isRecycled) {
      val bw = bmp.width.toFloat().coerceAtLeast(1f)
      val bh = bmp.height.toFloat().coerceAtLeast(1f)
      val scale = minOf((w * 0.86f) / bw, (h * 0.78f) / bh)
      val dw = bw * scale
      val dh = bh * scale
      val left = (w - dw) * 0.5f
      val top = (h * 0.84f - dh).coerceAtLeast(4f)
      canvas.drawBitmap(bmp, null, RectF(left, top, left + dw, top + dh), bgTilePaint)
    }
  }

  fun customVehicleRenderer(vehicle: com.example.studio.model.CustomVehicleTemplate): (Canvas, Float, Float) -> Unit = { canvas, w, h ->
    canvas.save()
    canvas.translate(w * 0.5f, h * 0.84f)
    CustomVehicleRenderer.drawCustomVehicle(
      canvas = canvas,
      vehicle = vehicle,
      baseUnitPx = minOf(w, h) * 0.42f,
      wheelSpinDeg = 0f,
      rotorSpinDeg = 0f,
      opacity = 1f,
      timeMs = 0L,
    )
    canvas.restore()
  }

  fun customSceneRenderer(scene: CustomSceneTemplate): (Canvas, Float, Float) -> Unit = { canvas, w, h ->
    canvas.drawColor(scene.bgColorHex.toInt())
    val bmp = CustomSpriteSheetCache.loadPartBitmap(scene.imagePath, maxDimPx = 220)
    if (bmp != null && !bmp.isRecycled) {
      val bw = bmp.width.toFloat().coerceAtLeast(1f)
      val bh = bmp.height.toFloat().coerceAtLeast(1f)
      val scale = maxOf(w / bw, h / bh)
      val dw = bw * scale
      val dh = bh * scale
      val left = (w - dw) * 0.5f
      val top = (h - dh) * 0.5f
      canvas.drawBitmap(bmp, null, RectF(left, top, left + dw, top + dh), bgTilePaint)
    }
  }

  fun stickerRenderer(context: Context, preset: StickerPreset): (Canvas, Float, Float) -> Unit = { canvas, w, h ->
    val state = EvaluatedElementState(
      element = StageElement(
        name = preset.label,
        type = StageElementType.STICKER,
        stickerPreset = preset,
        textContent = "Hi!",
      ),
      worldX = w * 0.5f,
      worldY = h * 0.52f,
      worldScale = 1f,
      worldRotationDeg = 0f,
      opacity = 1f,
      wheelSpinDeg = 0f,
      rotorSpinDeg = 0f,
      activeLink = null,
      evaluatedRig = null,
      basePose = null,
    )
    VideoEffectsRenderer.drawSticker(context, canvas, state, stageH = h * 2.5f, timeMs = 300L)
  }

  fun natureFxRenderer(fx: LiveNatureFx): (Canvas, Float, Float) -> Unit = { canvas, w, h ->
    val risesUp = fx == LiveNatureFx.FIRE_FLAME ||
      fx == LiveNatureFx.CAMPFIRE_WOOD ||
      fx == LiveNatureFx.CANDLE_GLOW ||
      fx == LiveNatureFx.DIYA_LAMP ||
      fx == LiveNatureFx.TORCH_FLAME ||
      fx == LiveNatureFx.GAS_BURNER_FLAME ||
      fx == LiveNatureFx.RISING_SMOKE ||
      fx == LiveNatureFx.HOT_TEA_STEAM ||
      fx == LiveNatureFx.BOILING_POT ||
      fx == LiveNatureFx.INCENSE_SMOKE ||
      fx == LiveNatureFx.WATER_FOUNTAIN ||
      fx == LiveNatureFx.PARTY_BALLOONS ||
      fx == LiveNatureFx.FALLING_RAIN
    val worldY = if (risesUp) h * 0.72f else h * 0.54f
    val state = EvaluatedElementState(
      element = StageElement(
        name = fx.label,
        type = StageElementType.LIVE_FX,
        liveNatureFx = fx,
        fxIntensity = 1.0f,
      ),
      worldX = w * 0.5f,
      worldY = worldY,
      worldScale = 1f,
      worldRotationDeg = 0f,
      opacity = 1f,
      wheelSpinDeg = 0f,
      rotorSpinDeg = 0f,
      activeLink = null,
      evaluatedRig = null,
      basePose = null,
    )
    VideoEffectsRenderer.drawLiveNatureFx(canvas, state, stageH = h * 2.15f, timeMs = 1200L)
  }

  fun particleRenderer(preset: ParticlePreset): (Canvas, Float, Float) -> Unit = { canvas, w, h ->
    val state = EvaluatedElementState(
      element = StageElement(
        name = preset.label,
        type = StageElementType.PARTICLE_FX,
        particlePreset = preset,
        particleIntensity = 1.0f,
      ),
      worldX = w * 0.5f,
      worldY = h * 0.5f,
      worldScale = 1f,
      worldRotationDeg = 0f,
      opacity = 1f,
      wheelSpinDeg = 0f,
      rotorSpinDeg = 0f,
      activeLink = null,
      evaluatedRig = null,
      basePose = null,
    )
    VideoEffectsRenderer.drawParticles(canvas, w, h, state, timeMs = 1200L)
  }
}

@Composable
fun rememberItemPreviewBitmap(
  key: String,
  darkBackdrop: Boolean = false,
  renderer: (Canvas, Float, Float) -> Unit,
): ImageBitmap? {
  val cached = remember(key) { StudioItemPreviewCache.peek(key) }
  val state by produceState(initialValue = cached, key1 = key) {
    if (value == null) {
      yield()
      value = StudioItemPreviewCache.getOrRender(key, darkBackdrop, renderer)
    }
  }
  return state
}
