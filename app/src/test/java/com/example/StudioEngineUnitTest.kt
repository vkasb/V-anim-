package com.example

import com.example.studio.audio.VoiceToAnimationEngine
import com.example.studio.data.LocalProjectRepository
import com.example.studio.export.ExportConfig
import com.example.studio.model.ActionKeyframe
import com.example.studio.model.AttachBone
import com.example.studio.model.AudioClipTrack
import com.example.studio.model.BackgroundPreset
import com.example.studio.model.BodyBuild
import com.example.studio.model.BoneId
import com.example.studio.model.CameraKeyframe
import com.example.studio.model.CharacterAction
import com.example.studio.model.CharacterArtStyle
import com.example.studio.model.CharacterCategory
import com.example.studio.model.CharacterOutfit
import com.example.studio.model.CharacterRigStyle
import com.example.studio.model.ClothPattern
import com.example.studio.model.ColorFilterPreset
import com.example.studio.model.CreatureSpecies
import com.example.studio.model.BottomMenuCategory
import com.example.studio.model.CustomCharacterTemplate
import com.example.studio.model.CustomPartAttachment
import com.example.studio.model.ExportFrameRate
import com.example.studio.model.ExportResolution
import com.example.studio.model.ExpressionKeyframe
import com.example.studio.model.FaceStyle
import com.example.studio.model.FacialExpression
import com.example.studio.model.FootwearStyle
import com.example.studio.model.HairStyle
import com.example.studio.model.HandHeldProp
import com.example.studio.model.InterpolationCurve
import com.example.studio.model.LinkKeyframe
import com.example.studio.model.LiveNatureFx
import com.example.studio.model.LowerActionKeyframe
import com.example.studio.model.LowerBodyAction
import com.example.studio.model.MouthShape
import com.example.studio.model.OverlayEffectPreset
import com.example.studio.model.ParticlePreset
import com.example.studio.model.PoseKeyframe
import com.example.studio.model.PropCategory
import com.example.studio.model.PropGroup
import com.example.studio.model.RigBodyForm
import com.example.studio.model.SavedImageAsset
import com.example.studio.model.SpritePartCrop
import com.example.studio.model.SpriteSlot
import com.example.studio.model.StageElement
import com.example.studio.model.StageElementType
import com.example.studio.model.StickerPreset
import com.example.studio.model.StudioProject
import com.example.studio.model.TransformKeyframe
import com.example.studio.model.TransitionType
import com.example.studio.model.UpperActionKeyframe
import com.example.studio.model.UpperBodyAction
import com.example.studio.model.VoiceEffect
import com.example.studio.rig.CharacterPresetCatalog
import com.example.studio.rig.ChromaToonsRigEngine
import com.example.studio.rig.CustomSpriteSheetCache
import com.example.studio.timeline.TimelineAndCameraMath
import com.example.studio.timeline.TimelineLanePlanner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sin

class StudioEngineUnitTest {

  @Test
  fun testAllCharacterPresetsAndExpandedCatalogCounts() {
    assertEquals("Expected curated 66 built-in characters", 66, CharacterPresetCatalog.presets.size)
    val deviDevta = CharacterPresetCatalog.presets.count { it.category == CharacterCategory.DEVI_DEVTA }
    val leaders = CharacterPresetCatalog.presets.count { it.category == CharacterCategory.LEADERS }
    val village = CharacterPresetCatalog.presets.count { it.category == CharacterCategory.VILLAGE }
    val roles = CharacterPresetCatalog.presets.count { it.category == CharacterCategory.ROLES }
    val wild = CharacterPresetCatalog.presets.count { it.category == CharacterCategory.WILD_ANIMALS }
    val domestic = CharacterPresetCatalog.presets.count { it.category == CharacterCategory.DOMESTIC_ANIMALS }
    val birds = CharacterPresetCatalog.presets.count { it.category == CharacterCategory.BIRDS }
    val insects = CharacterPresetCatalog.presets.count { it.category == CharacterCategory.INSECTS }
    val tribe = CharacterPresetCatalog.presets.count { it.category == CharacterCategory.PRIMITIVE_TRIBE }
    val park = CharacterPresetCatalog.presets.count { it.category == CharacterCategory.CHIBI_PARK }
    assertEquals("Expected 6 Devi-Devta presets", 6, deviDevta)
    assertEquals("Expected 4 Leader presets", 4, leaders)
    assertEquals("Expected 8 Village presets", 8, village)
    assertEquals("Expected 8 Roles presets", 8, roles)
    assertEquals("Expected 5 Wild Animals", 5, wild)
    assertEquals("Expected 5 Domestic Animals", 5, domestic)
    assertEquals("Expected 5 Birds", 5, birds)
    assertEquals("Expected 5 Insects", 5, insects)
    assertEquals("Expected 4 Primitive Tribe presets kept untouched", 4, tribe)
    assertEquals("Expected 8 Chibi Park presets kept untouched", 8, park)
    // Legacy retired ID must still resolve safely without crashing older projects
    assertTrue(CharacterPresetCatalog.isRetiredLegacyId("leader_trump"))
    assertEquals("leader_trump", CharacterPresetCatalog.byId("leader_trump").id)

    val arjun = CharacterPresetCatalog.byId("cool_boy_arjun")
    val ananya = CharacterPresetCatalog.byId("cute_girl_ananya")
    assertTrue(arjun.style.hasSunglasses && arjun.style.hasCheckPattern && arjun.style.hasNeckChain)
    assertTrue(ananya.style.hasDressRibbon && ananya.style.hasCheekBlush)

    val builtInProps = PropCategory.entries.filter { !it.isVehicle && it != PropCategory.CUSTOM_PNG }
    val vehicles = PropCategory.entries.filter { it.isVehicle }
    val scenes = BackgroundPreset.entries.filter { it != BackgroundPreset.CUSTOM_IMAGE }
    assertTrue("Expected at least 76 daily life props", builtInProps.size >= 76)
    assertTrue("Expected at least 62 vehicles & aircraft", vehicles.size >= 62)
    assertEquals(60, scenes.size)
    assertEquals(10, ParticlePreset.entries.size)
    assertEquals(20, StickerPreset.entries.size)
    assertEquals(10, TransitionType.entries.size)
    assertTrue("Expected at least 77 LiveNatureFx daily items", LiveNatureFx.entries.size >= 77)
    assertEquals(0xFFDC2626, CharacterPresetCatalog.byId("kisan").style.hairColorHex)
    assertEquals(0xFFFACC15, CharacterPresetCatalog.byId("shri_ram").style.hairColorHex)
    assertEquals(0xFFDC2626, CharacterPresetCatalog.byId("leader_akhilesh").style.hairColorHex)
  }

  @Test
  fun testSeparateAndSimultaneousUpperAndLowerBodyActions() {
    CharacterAction.entries.forEach { action ->
      val pose = ChromaToonsRigEngine.evaluateProceduralPose(action, 450L, speakingEnergy = 0.6f)
      assertTrue("${action.name} torso finite", pose.torsoAngleDeg.isFinite())
      assertTrue("${action.name} arm finite", pose.upperArmRDeg.isFinite())
      assertTrue("${action.name} leg finite", pose.upperLegLDeg.isFinite())
    }

    // Verify all 26 UpperBodyAction and 17 LowerBodyAction combine cleanly without NaN
    UpperBodyAction.entries.forEach { upper ->
      LowerBodyAction.entries.forEach { lower ->
        val dual = ChromaToonsRigEngine.evaluateDualBodyPose(
          fullAction = CharacterAction.IDLE,
          fullElapsedMs = 350L,
          upperAction = upper,
          upperElapsedMs = 350L,
          lowerAction = lower,
          lowerElapsedMs = 350L,
          speakingEnergy = 0.5f,
        )
        assertTrue(dual.upperArmRDeg.isFinite())
        assertTrue(dual.upperLegLDeg.isFinite())
      }
    }

    // Verify changing ONLY hands preserves walking legs, and changing ONLY legs preserves hand gesture
    val walkWave = ChromaToonsRigEngine.evaluateDualBodyPose(
      fullAction = CharacterAction.IDLE,
      fullElapsedMs = 200L,
      upperAction = UpperBodyAction.WAVE_HELLO,
      upperElapsedMs = 200L,
      lowerAction = LowerBodyAction.WALK,
      lowerElapsedMs = 200L,
    )
    val walkNamaste = ChromaToonsRigEngine.evaluateDualBodyPose(
      fullAction = CharacterAction.IDLE,
      fullElapsedMs = 200L,
      upperAction = UpperBodyAction.NAMASTE,
      upperElapsedMs = 200L,
      lowerAction = LowerBodyAction.WALK,
      lowerElapsedMs = 200L,
    )
    val sitNamaste = ChromaToonsRigEngine.evaluateDualBodyPose(
      fullAction = CharacterAction.IDLE,
      fullElapsedMs = 200L,
      upperAction = UpperBodyAction.NAMASTE,
      upperElapsedMs = 200L,
      lowerAction = LowerBodyAction.SIT_CHAIR,
      lowerElapsedMs = 200L,
    )
    assertEquals(walkWave.upperLegLDeg, walkNamaste.upperLegLDeg, 0.001f)
    assertEquals(walkWave.lowerLegLDeg, walkNamaste.lowerLegLDeg, 0.001f)
    assertNotEquals(walkWave.upperArmRDeg, walkNamaste.upperArmRDeg, 1.0f)

    assertEquals(walkNamaste.upperArmRDeg, sitNamaste.upperArmRDeg, 0.001f)
    assertNotEquals(walkNamaste.upperLegLDeg, sitNamaste.upperLegLDeg, 5.0f)
  }

  @Test
  fun testStandaloneVideoEditorProjectAndTransitions() {
    val blankVideoProj = LocalProjectRepository.createBlankVideoEditorProject("Reel Cut")
    assertTrue(blankVideoProj.elements.none { it.type == StageElementType.CHARACTER })

    val clip = StageElement(
      id = "vid_1",
      name = "Clip",
      type = StageElementType.VIDEO_CLIP,
      startMs = 0L,
      endMs = 4000L,
      inTransition = TransitionType.WIPE_LEFT,
      outTransition = TransitionType.FLASH_WHITE,
      transitionDurationMs = 1000L,
      transformKeyframes = listOf(TransformKeyframe(timeMs = 0L, x = 0.5f, y = 0.5f, scale = 1.2f, rotationDeg = 15f)),
    )
    val proj = blankVideoProj.copy(
      colorFilter = ColorFilterPreset.CARTOON_POP,
      overlayEffect = OverlayEffectPreset.VIGNETTE,
      elements = listOf(clip),
    )

    val startEval = TimelineAndCameraMath.resolveStageAtTime(proj, 500L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }
      .first { it.element.id == "vid_1" }
    assertTrue("Wipe left should mask partial width midway through transition", startEval.transitionWipeRightFrac in 0.1f..0.9f)

    val outEval = TimelineAndCameraMath.resolveStageAtTime(proj, 3500L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }
      .first { it.element.id == "vid_1" }
    assertTrue("Flash white alpha should be active near end", outEval.transitionFlashAlpha > 0.05f)
  }

  @Test
  fun testExportQualityPresets240pTo4kNoCodecSelectorNeeded() {
    val expectedShortSides = listOf(240, 360, 480, 720, 1080, 2160)
    assertEquals(expectedShortSides, ExportResolution.entries.map { it.shortSide })
    val proj = StudioProject()
    ExportResolution.entries.forEach { res ->
      val (w, h) = com.example.studio.export.VideoExporter.computeDimensions(proj, res)
      assertTrue("Width must be macroblock-aligned (16px): $w", w % 16 == 0)
      assertTrue("Height must be macroblock-aligned (16px): $h", h % 16 == 0)
      assertTrue("Height $h near ${res.shortSide}", kotlin.math.abs(h - res.shortSide) <= 8)
      assertTrue(res.bitrateBps > 500_000)
    }
  }

  @Test
  fun testTwoBoneIkSolverProducesFiniteAngles() {
    val (upper, lower) = ChromaToonsRigEngine.solveTwoBoneIK(
      rootX = 100f,
      rootY = 100f,
      targetX = 160f,
      targetY = 180f,
      upperLen = 70f,
      lowerLen = 65f,
      bendSign = 1f,
    )
    assertTrue(upper.isFinite())
    assertTrue(lower.isFinite())
  }

  @Test
  fun testParentChildBoneLinkingAndDetachAtTimestamp() {
    val charId = "char_1"
    val cupId = "cup_1"
    val project = StudioProject(
      durationMs = 6000L,
      elements = listOf(
        StageElement(
          id = charId,
          name = "Kisan",
          type = StageElementType.CHARACTER,
          upperActionKeyframes = listOf(UpperActionKeyframe(timeMs = 0L, action = UpperBodyAction.DRINK_CUP)),
          lowerActionKeyframes = listOf(LowerActionKeyframe(timeMs = 0L, action = LowerBodyAction.WALK)),
          transformKeyframes = listOf(
            TransformKeyframe(timeMs = 0L, x = 0.25f, y = 0.75f),
            TransformKeyframe(timeMs = 4000L, x = 0.75f, y = 0.75f),
          ),
        ),
        StageElement(
          id = cupId,
          name = "Tea Cup",
          type = StageElementType.PROP_VEHICLE,
          propCategory = PropCategory.TEA_CUP,
          transformKeyframes = listOf(TransformKeyframe(timeMs = 0L, x = 0.1f, y = 0.5f)),
          linkKeyframes = listOf(
            LinkKeyframe(timeMs = 0L, parentId = charId, attachBone = AttachBone.HAND_R),
            LinkKeyframe(timeMs = 3000L, parentId = null, attachBone = AttachBone.NONE),
          ),
        ),
      ),
    )

    val t1 = TimelineAndCameraMath.resolveStageAtTime(project, 1000L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }
    val charT1 = t1.first { it.element.id == charId }
    val cupT1 = t1.first { it.element.id == cupId }
    val handR = charT1.evaluatedRig!!.bones[BoneId.HAND_R]!!
    assertNotNull(cupT1.activeLink)
    assertEquals(handR.endX, cupT1.worldX, 1.5f)
    assertEquals(handR.endY, cupT1.worldY, 1.5f)

    val t2 = TimelineAndCameraMath.resolveStageAtTime(project, 3500L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }
    val cupT2 = t2.first { it.element.id == cupId }
    assertNull(cupT2.activeLink)
    assertEquals(0.1f * 1280f, cupT2.worldX, 1.0f)
  }

  @Test
  fun testTractorTrolleyHitchAndAircraftRotorSpin() {
    val tractorId = "tractor_1"
    val trolleyId = "trolley_1"
    val heliId = "heli_1"
    val project = StudioProject(
      durationMs = 2000L,
      elements = listOf(
        StageElement(
          id = tractorId,
          name = "Tractor",
          type = StageElementType.PROP_VEHICLE,
          propCategory = PropCategory.TRACTOR,
          transformKeyframes = listOf(
            TransformKeyframe(timeMs = 0L, x = 0.2f, y = 0.78f),
            TransformKeyframe(timeMs = 2000L, x = 0.7f, y = 0.78f),
          ),
        ),
        StageElement(
          id = trolleyId,
          name = "Trolley",
          type = StageElementType.PROP_VEHICLE,
          propCategory = PropCategory.TROLLEY,
          linkKeyframes = listOf(LinkKeyframe(timeMs = 0L, parentId = tractorId, attachBone = AttachBone.VEHICLE_HITCH)),
        ),
        StageElement(
          id = heliId,
          name = "Helicopter",
          type = StageElementType.PROP_VEHICLE,
          propCategory = PropCategory.HELICOPTER,
          transformKeyframes = listOf(TransformKeyframe(timeMs = 0L, x = 0.5f, y = 0.25f)),
        ),
      ),
    )
    val states = TimelineAndCameraMath.resolveStageAtTime(project, 2000L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }
    val tractorState = states.first { it.element.id == tractorId }
    val trolleyState = states.first { it.element.id == trolleyId }
    val heliState = states.first { it.element.id == heliId }

    assertTrue("Tractor wheels must spin forward", tractorState.wheelSpinDeg > 180f)
    assertTrue("Trolley hitched behind tractor", trolleyState.worldX < tractorState.worldX)
    assertTrue("Helicopter rotor must spin continuously", heliState.rotorSpinDeg > 360f)
  }

  @Test
  fun testLipSyncAnd44kHzVoiceChangerDsp() {
    val sr = VoiceToAnimationEngine.DEFAULT_SAMPLE_RATE
    assertEquals(44100, sr)
    val samples = ShortArray(sr) { i ->
      (sin(2.0 * PI * 220.0 * i / sr) * 18000.0).toInt().toShort()
    }
    val env = VoiceToAnimationEngine.computeAmplitudeEnvelope(samples, sr, 1)
    assertTrue(env.size >= 25)
    assertTrue(env.max() > 0.75f)

    val clean = VoiceToAnimationEngine.cleanVoicePcm(samples, sr)
    assertEquals(samples.size, clean.size)
    assertTrue("Cleaned speech should remain audible", clean.maxOf { kotlin.math.abs(it.toInt()) } > 8000)

    val girl = VoiceToAnimationEngine.applyVoiceEffect(clean, sr, VoiceEffect.GIRL)
    val cartoon = VoiceToAnimationEngine.applyVoiceEffect(clean, sr, VoiceEffect.CHILD)
    val man = VoiceToAnimationEngine.applyVoiceEffect(clean, sr, VoiceEffect.MAN)
    val oldMan = VoiceToAnimationEngine.applyVoiceEffect(clean, sr, VoiceEffect.OLD_MAN)
    val ghost = VoiceToAnimationEngine.applyVoiceEffect(clean, sr, VoiceEffect.GHOST)
    val robot = VoiceToAnimationEngine.applyVoiceEffect(clean, sr, VoiceEffect.ROBOT)
    assertTrue(girl.isNotEmpty() && cartoon.isNotEmpty() && man.isNotEmpty())
    assertTrue(oldMan.isNotEmpty() && ghost.isNotEmpty())
    assertEquals(clean.size, robot.size)

    val track = AudioClipTrack(
      name = "Test",
      filePath = "",
      boundCharacterId = "c1",
      startMs = 0L,
      durationMs = 1000L,
      trimStartMs = 0L,
      trimEndMs = 1000L,
      amplitudeEnvelope = env,
    )
    val (mouth, energy) = VoiceToAnimationEngine.sampleLipSync(listOf(track), "c1", 200L)
    assertTrue(energy > 0.5f)
    assertTrue(mouth != MouthShape.CLOSED)
  }

  @Test
  fun testProjectAndDualActionSerializationRoundTrip() {
    val customCrops = CustomSpriteSheetCache.defaultGrid4x4Crops().map {
      if (it.slot == SpriteSlot.HEAD) it.copy(pivotX = 0.42f, pivotY = 0.85f) else it
    }
    val starter = LocalProjectRepository.createStarterProject()
    val customized = starter.copy(
      colorFilter = ColorFilterPreset.WARM_GOLDEN,
      overlayEffect = OverlayEffectPreset.CINEMA_BARS,
      elements = starter.elements + StageElement(
        name = "Custom Rig",
        type = StageElementType.CHARACTER,
        upperActionKeyframes = listOf(UpperActionKeyframe(timeMs = 0L, action = UpperBodyAction.SALUTE)),
        lowerActionKeyframes = listOf(LowerActionKeyframe(timeMs = 0L, action = LowerBodyAction.WALK)),
        inTransition = TransitionType.CROSSFADE,
        rigStyle = CharacterRigStyle(
          presetId = "custom",
          outfit = CharacterOutfit.JUDGE_ROBE,
          hairStyle = HairStyle.TURBAN_PAGRI,
          hasGlasses = true,
          hasMoustache = true,
          heightFactor = 1.08f,
          customPngAsSingleBody = true,
          customSpriteSheetPath = "/tmp/custom_sheet.png",
          customSpriteCrops = customCrops,
        ),
      ),
    )

    val json = LocalProjectRepository.serializeProjectToString(customized)
    val restored = LocalProjectRepository.deserializeProjectFromString(json)
    assertEquals(customized.title, restored.title)
    assertEquals(ColorFilterPreset.WARM_GOLDEN, restored.colorFilter)
    assertEquals(OverlayEffectPreset.CINEMA_BARS, restored.overlayEffect)
    assertEquals(customized.elements.size, restored.elements.size)

    val restoredEl = restored.elements.last()
    assertEquals(UpperBodyAction.SALUTE, restoredEl.upperActionKeyframes.first().action)
    assertEquals(LowerBodyAction.WALK, restoredEl.lowerActionKeyframes.first().action)
    assertEquals(TransitionType.CROSSFADE, restoredEl.inTransition)
    assertTrue(restoredEl.rigStyle.customPngAsSingleBody)
    assertEquals(16, restoredEl.rigStyle.customSpriteCrops.size)
    val restoredHead: SpritePartCrop = restoredEl.rigStyle.customSpriteCrops.first { it.slot == SpriteSlot.HEAD }
    assertEquals(0.42f, restoredHead.pivotX, 0.001f)
  }

  @Test
  fun testWardrobeNatureFxAndTextOutlineSerialization() {
    val starter = LocalProjectRepository.createStarterProject()
    val charEl = StageElement(
      name = "Wardrobe Hero",
      type = StageElementType.CHARACTER,
      rigStyle = CharacterRigStyle(
        hairStyle = HairStyle.SWEPT_SIDE_HAIR,
        outfit = CharacterOutfit.CHECK_SHIRT,
        footwearStyle = FootwearStyle.CHAPPAL,
        shoeColorHex = 0xFF78350F,
        hasBeard = true,
        hasSunglasses = true,
        hasNeckChain = true,
        hasCheckPattern = true,
        hasDressRibbon = true,
        hasCheekBlush = false,
      ),
    )
    val natureEl = StageElement(
      name = "Campfire",
      type = StageElementType.LIVE_FX,
      liveNatureFx = LiveNatureFx.FIRE_FLAME,
      fxIntensity = 1.25f,
    )
    val textEl = StageElement(
      name = "Title",
      type = StageElementType.TEXT_OVERLAY,
      textContent = "Gaon Ki Kahani",
      textColorHex = 0xFFFACC15,
      textBgHex = 0xCCDC2626,
      textOutlineHex = 0xFF0F172A,
    )
    val thelaEl = StageElement(
      name = "Thela",
      type = StageElementType.PROP_VEHICLE,
      propCategory = PropCategory.THELA_CART,
      autoWheelSpinSpeed = 2.0f,
    )
    val picnicMatEl = StageElement(
      name = "Picnic Chatai",
      type = StageElementType.PROP_VEHICLE,
      propCategory = PropCategory.PICNIC_MAT,
    )
    val parkBgEl = StageElement(
      name = "Picnic Park",
      type = StageElementType.BACKGROUND,
      backgroundPreset = BackgroundPreset.PARK_PICNIC_TREE,
    )
    val proj = starter.copy(elements = listOf(charEl, natureEl, textEl, thelaEl, picnicMatEl, parkBgEl))
    val restored = LocalProjectRepository.deserializeProjectFromString(
      LocalProjectRepository.serializeProjectToString(proj),
    )

    val rChar = restored.elements[0]
    assertEquals(HairStyle.SWEPT_SIDE_HAIR, rChar.rigStyle.hairStyle)
    assertEquals(CharacterOutfit.CHECK_SHIRT, rChar.rigStyle.outfit)
    assertEquals(FootwearStyle.CHAPPAL, rChar.rigStyle.footwearStyle)
    assertEquals(0xFF78350F, rChar.rigStyle.shoeColorHex)
    assertTrue(rChar.rigStyle.hasBeard)
    assertTrue(rChar.rigStyle.hasSunglasses)
    assertTrue(rChar.rigStyle.hasNeckChain)
    assertTrue(rChar.rigStyle.hasCheckPattern)
    assertTrue(rChar.rigStyle.hasDressRibbon)
    assertTrue(!rChar.rigStyle.hasCheekBlush)

    val rNature = restored.elements[1]
    assertEquals(StageElementType.LIVE_FX, rNature.type)
    assertEquals(LiveNatureFx.FIRE_FLAME, rNature.liveNatureFx)
    assertEquals(1.25f, rNature.fxIntensity, 0.001f)

    val rText = restored.elements[2]
    assertEquals(0xFFFACC15, rText.textColorHex)
    assertEquals(0xCCDC2626, rText.textBgHex)
    assertEquals(0xFF0F172A, rText.textOutlineHex)

    val rThela = restored.elements[3]
    assertEquals(2.0f, rThela.autoWheelSpinSpeed, 0.001f)

    assertEquals(PropCategory.PICNIC_MAT, restored.elements[4].propCategory)
    assertEquals(BackgroundPreset.PARK_PICNIC_TREE, restored.elements[5].backgroundPreset)
  }

  @Test
  fun testPausedActionPhaseOffsetAndIsolatedIkPreservesWalk() {
    // When paused at t=0, a non-zero phaseOffsetMs makes WALK immediately show active stride rather than t=0 neutral
    val charPaused = StageElement(
      id = "c_walk",
      name = "Walker",
      type = StageElementType.CHARACTER,
      actionKeyframes = listOf(ActionKeyframe(timeMs = 0L, action = CharacterAction.WALK, phaseOffsetMs = 200L)),
      poseKeyframes = listOf(
        // Only right arm chain overridden (matching bonesForDraggedBone(HAND_R))
        PoseKeyframe(
          timeMs = 0L,
          boneAngles = mapOf(BoneId.UPPER_ARM_R to -95f, BoneId.LOWER_ARM_R to -25f, BoneId.HAND_R to 0f),
        ),
      ),
    )
    val proj = StudioProject(elements = listOf(charPaused))
    val stateT0 = TimelineAndCameraMath.resolveStageAtTime(proj, 0L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }.first()
    val stateT400 = TimelineAndCameraMath.resolveStageAtTime(proj, 400L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }.first()

    assertEquals(-95f, stateT0.basePose!!.upperArmRDeg, 0.01f)
    // Walking legs must animate independently between t=0 and t=400 even though right arm has IK override!
    assertNotEquals(stateT0.basePose!!.upperLegLDeg, stateT400.basePose!!.upperLegLDeg, 5f)
  }

  @Test
  fun testMagneticProximityLinkCandidateAndAutoWheelSpin() {
    val charEl = StageElement(
      id = "hero",
      name = "Hero",
      type = StageElementType.CHARACTER,
      transformKeyframes = listOf(TransformKeyframe(timeMs = 0L, x = 0.5f, y = 0.78f)),
    )
    val proj0 = StudioProject(elements = listOf(charEl))
    val baseStates = TimelineAndCameraMath.resolveStageAtTime(proj0, 0L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }
    val handR = baseStates.first().evaluatedRig!!.bones[BoneId.HAND_R]!!

    // Place a mango prop right near the character's right hand
    val mango = StageElement(
      id = "mango",
      name = "Mango",
      type = StageElementType.PROP_VEHICLE,
      propCategory = PropCategory.AAM_MANGO,
      transformKeyframes = listOf(TransformKeyframe(timeMs = 0L, x = handR.endX / 1280f, y = handR.endY / 720f)),
    )
    val thela = StageElement(
      id = "thela",
      name = "Thela",
      type = StageElementType.PROP_VEHICLE,
      propCategory = PropCategory.THELA_CART,
      autoWheelSpinSpeed = 2.5f,
      transformKeyframes = listOf(TransformKeyframe(timeMs = 0L, x = 0.25f, y = 0.78f)),
    )
    val projWithProps = StudioProject(elements = listOf(charEl, mango, thela))
    val states = TimelineAndCameraMath.resolveStageAtTime(projWithProps, 1000L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }

    val cand = TimelineAndCameraMath.findNearestBoneLinkCandidate(states, "mango", 720f)
    assertNotNull("Prop near hand should trigger magnetic proximity link candidate", cand)
    assertEquals(AttachBone.HAND_R, cand!!.attachBone)
    assertEquals("hero", cand.parentElementId)

    val thelaState = states.first { it.element.id == "thela" }
    assertTrue("Auto wheel spin speed must spin wheels even without X translation", thelaState.wheelSpinDeg > 180f)
  }

  @Test
  fun testWholeClipLinkDragOffsetAndAudioVoiceEffectRoundTrip() {
    val hero = StageElement(
      id = "hero",
      name = "Shri Ram",
      type = StageElementType.CHARACTER,
      rigStyle = CharacterRigStyle(hasHalo = true),
      transformKeyframes = listOf(
        TransformKeyframe(timeMs = 0L, x = 0.2f, y = 0.78f),
        TransformKeyframe(timeMs = 5000L, x = 0.8f, y = 0.78f),
      ),
    )
    val bow = StageElement(
      id = "bow",
      name = "Dhanush",
      type = StageElementType.PROP_VEHICLE,
      propCategory = PropCategory.LATHI_STICK,
      linkKeyframes = listOf(LinkKeyframe(timeMs = 0L, parentId = "hero", attachBone = AttachBone.HAND_R)),
    )
    val audio = AudioClipTrack(
      id = "a1",
      name = "Dialogue",
      filePath = "/tmp/fx.wav",
      rawFilePath = "/tmp/raw.wav",
      voiceEffect = VoiceEffect.GHOST,
      boundCharacterId = "hero",
    )
    val proj = StudioProject(durationMs = 5000L, elements = listOf(hero, bow), audioTracks = listOf(audio))

    val statesStart = TimelineAndCameraMath.resolveStageAtTime(proj, 0L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }
    val statesEnd = TimelineAndCameraMath.resolveStageAtTime(proj, 4800L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }
    val heroStart = statesStart.first { it.element.id == "hero" }
    val bowEnd = statesEnd.first { it.element.id == "bow" }
    val heroEnd = statesEnd.first { it.element.id == "hero" }
    assertNotNull(bowEnd.activeLink)
    assertEquals(heroEnd.evaluatedRig!!.bones[BoneId.HAND_R]!!.endX, bowEnd.worldX, 2.0f)

    val (dOx, dOy) = TimelineAndCameraMath.stageDeltaToLinkLocalOffsetDelta(
      dxPx = 36f,
      dyPx = -18f,
      parentState = heroStart,
      attachBone = AttachBone.HAND_R,
      stageHeightPx = 720f,
    )
    assertTrue(dOx.isFinite() && dOy.isFinite() && (dOx != 0f || dOy != 0f))

    val restored = LocalProjectRepository.deserializeProjectFromString(
      LocalProjectRepository.serializeProjectToString(proj),
    )
    assertTrue(restored.elements.first { it.id == "hero" }.rigStyle.hasHalo)
    assertEquals("/tmp/raw.wav", restored.audioTracks.first().rawFilePath)
    assertEquals(VoiceEffect.GHOST, restored.audioTracks.first().voiceEffect)
  }

  @Test
  fun testCreatureRigsAllActionsIkAndSerialization() {
    val lion = CharacterPresetCatalog.byId("wild_lion")
    val cow = CharacterPresetCatalog.byId("dom_cow")
    val peacock = CharacterPresetCatalog.byId("bird_peacock")
    val butterfly = CharacterPresetCatalog.byId("bug_butterfly")

    assertEquals(RigBodyForm.QUADRUPED, lion.style.bodyForm)
    assertEquals(CreatureSpecies.LION, lion.style.creatureSpecies)
    assertEquals(RigBodyForm.QUADRUPED, cow.style.bodyForm)
    assertEquals(RigBodyForm.BIRD, peacock.style.bodyForm)
    assertEquals(RigBodyForm.INSECT, butterfly.style.bodyForm)

    val creatureStyles = listOf(lion.style, cow.style, peacock.style, butterfly.style)
    creatureStyles.forEach { st ->
      CharacterAction.entries.forEach { action ->
        val rawPose = ChromaToonsRigEngine.evaluateProceduralPose(action, 300L, speakingEnergy = 0.5f)
        val adapted = ChromaToonsRigEngine.adaptPoseForCreature(rawPose, st.bodyForm, st.creatureSpecies)
        val rig = ChromaToonsRigEngine.computeWorldSkeleton(
          pose = adapted,
          anchorX = 640f,
          anchorY = 560f,
          charHeightPx = 300f,
          rootRotationDeg = 0f,
          flipX = false,
          flipY = false,
          expression = com.example.studio.model.FacialExpression.HAPPY,
          mouthShape = MouthShape.WIDE_OPEN,
          isBlinking = false,
          bodyForm = st.bodyForm,
          creatureSpecies = st.creatureSpecies,
        )
        assertEquals("Every creature rig must populate all 15 bones", BoneId.entries.size, rig.bones.size)
        rig.bones.values.forEach { b ->
          assertTrue(b.startX.isFinite() && b.endX.isFinite() && b.startY.isFinite() && b.endY.isFinite())
        }
        val dragged = ChromaToonsRigEngine.applyBoneDragIK(
          currentPose = adapted,
          draggedBone = BoneId.HAND_R,
          targetStageDeltaX = 24f,
          targetStageDeltaY = -30f,
          charHeightPx = 300f,
          flipX = false,
          rigWorld = rig,
          bodyForm = st.bodyForm,
          creatureSpecies = st.creatureSpecies,
        )
        assertTrue(dragged.upperArmRDeg.isFinite() && dragged.lowerArmRDeg.isFinite())
      }
    }

    val creaturePresets = CharacterPresetCatalog.presets.filter { it.style.bodyForm != RigBodyForm.HUMAN }
    assertEquals(20, creaturePresets.size)
    creaturePresets.forEach { preset ->
      val st = preset.style
      listOf(CharacterAction.IDLE, CharacterAction.WALK, CharacterAction.RUN, CharacterAction.DANCE).forEach { action ->
        val rawPose = ChromaToonsRigEngine.evaluateProceduralPose(action, 350L, speakingEnergy = 0.5f)
        val adapted = ChromaToonsRigEngine.adaptPoseForCreature(rawPose, st.bodyForm, st.creatureSpecies)
        val rig = ChromaToonsRigEngine.computeWorldSkeleton(
          pose = adapted,
          anchorX = 640f,
          anchorY = 560f,
          charHeightPx = 300f,
          rootRotationDeg = 0f,
          flipX = false,
          flipY = false,
          expression = com.example.studio.model.FacialExpression.HAPPY,
          mouthShape = MouthShape.WIDE_OPEN,
          isBlinking = false,
          bodyForm = st.bodyForm,
          creatureSpecies = st.creatureSpecies,
        )
        assertEquals("Every creature rig must populate all 15 bones (${preset.id})", BoneId.entries.size, rig.bones.size)
        rig.bones.values.forEach { b ->
          assertTrue(b.startX.isFinite() && b.endX.isFinite() && b.startY.isFinite() && b.endY.isFinite())
        }
      }
    }

    val proj = StudioProject(
      elements = listOf(
        StageElement(id = "el_peacock", name = peacock.name, type = StageElementType.CHARACTER, rigStyle = peacock.style),
        StageElement(id = "el_bug", name = butterfly.name, type = StageElementType.CHARACTER, rigStyle = butterfly.style),
      ),
    )
    val restored = LocalProjectRepository.deserializeProjectFromString(LocalProjectRepository.serializeProjectToString(proj))
    val rPeacock = restored.elements.first { it.id == "el_peacock" }
    val rBug = restored.elements.first { it.id == "el_bug" }
    assertEquals(RigBodyForm.BIRD, rPeacock.rigStyle.bodyForm)
    assertEquals(CreatureSpecies.PEACOCK, rPeacock.rigStyle.creatureSpecies)
    assertEquals(RigBodyForm.INSECT, rBug.rigStyle.bodyForm)
    assertEquals(CreatureSpecies.BUTTERFLY, rBug.rigStyle.creatureSpecies)
  }

  @Test
  fun testUnlimitedTimeline20MinEffectiveExportDurationAndMultiBackgrounds() {
    val bg1 = StageElement(
      id = "bg_1",
      name = BackgroundPreset.GAON_KHET.label,
      type = StageElementType.BACKGROUND,
      startMs = 0L,
      endMs = 600_000L,
      backgroundPreset = BackgroundPreset.GAON_KHET,
    )
    val bg2 = StageElement(
      id = "bg_2",
      name = BackgroundPreset.ARMY_CAMP.label,
      type = StageElementType.BACKGROUND,
      startMs = 600_000L,
      endMs = 1_200_000L,
      backgroundPreset = BackgroundPreset.ARMY_CAMP,
    )
    val hero = StageElement(
      id = "hero_long",
      name = "Kisan",
      type = StageElementType.CHARACTER,
      startMs = 1_190_000L,
      endMs = 1_205_000L,
      transformKeyframes = listOf(TransformKeyframe(timeMs = 1_190_000L, x = 0.5f, y = 0.78f)),
    )
    val longProj = StudioProject(
      durationMs = 8_000L,
      elements = listOf(bg1, bg2, hero),
    )
    assertEquals(1_205_000L, longProj.effectiveContentDurationMs())

    val trimmedProj = longProj.copy(elements = listOf(bg1.copy(endMs = 12_000L)))
    assertEquals(12_000L, trimmedProj.effectiveContentDurationMs())

    val audioOnlyProj = StudioProject(
      elements = emptyList(),
      audioTracks = listOf(
        AudioClipTrack(
          name = "Long Voice",
          filePath = "/tmp/voice.wav",
          startMs = 60_000L,
          durationMs = 45_000L,
          trimStartMs = 0L,
          trimEndMs = 45_000L,
        ),
      ),
    )
    assertEquals(105_000L, audioOnlyProj.effectiveContentDurationMs())

    val restored = LocalProjectRepository.deserializeProjectFromString(
      LocalProjectRepository.serializeProjectToString(longProj),
    )
    assertEquals(BackgroundPreset.ARMY_CAMP, restored.elements[1].backgroundPreset)
    assertEquals(1_205_000L, restored.effectiveContentDurationMs())
  }

  @Test
  fun testExpandedLivePropsSerializationAndVoiceNoiseGate() {
    val liveHeart = StageElement(
      id = "fx_heart",
      name = LiveNatureFx.BEATING_HEART.label,
      type = StageElementType.LIVE_FX,
      liveNatureFx = LiveNatureFx.BEATING_HEART,
      fxIntensity = 1.15f,
    )
    val liveFan = StageElement(
      id = "fx_fan",
      name = LiveNatureFx.CEILING_FAN.label,
      type = StageElementType.LIVE_FX,
      liveNatureFx = LiveNatureFx.CEILING_FAN,
    )
    val liveCandle = StageElement(
      id = "fx_candle",
      name = LiveNatureFx.CANDLE_GLOW.label,
      type = StageElementType.LIVE_FX,
      liveNatureFx = LiveNatureFx.CANDLE_GLOW,
    )
    val proj = StudioProject(elements = listOf(liveHeart, liveFan, liveCandle))
    val restored = LocalProjectRepository.deserializeProjectFromString(
      LocalProjectRepository.serializeProjectToString(proj),
    )
    assertEquals(LiveNatureFx.BEATING_HEART, restored.elements[0].liveNatureFx)
    assertEquals(LiveNatureFx.CEILING_FAN, restored.elements[1].liveNatureFx)
    assertEquals(LiveNatureFx.CANDLE_GLOW, restored.elements[2].liveNatureFx)
    assertEquals(5, LiveNatureFx.entries.map { it.category }.distinct().size)

    // Verify noise gate attenuates quiet background hiss before/after loud speech
    val sr = VoiceToAnimationEngine.DEFAULT_SAMPLE_RATE
    val noisyWithSpeech = ShortArray(sr) { i ->
      val hiss = ((i * 37) % 190 - 95)
      val speech = if (i in (sr / 4)..(sr * 3 / 4)) (sin(2.0 * PI * 240.0 * i / sr) * 14000.0).toInt() else 0
      (hiss + speech).toShort()
    }
    val cleaned = VoiceToAnimationEngine.cleanVoicePcm(noisyWithSpeech, sr)
    val leadMax = (200 until sr / 8).maxOf { kotlin.math.abs(cleaned[it].toInt()) }
    val midMax = ((sr * 3 / 8) until (sr * 5 / 8)).maxOf { kotlin.math.abs(cleaned[it].toInt()) }
    assertTrue("Quiet lead hiss should stay well attenuated ($leadMax vs $midMax)", leadMax < midMax / 20)
  }

  @Test
  fun testComicChibiRigArchetypesIkLimitsAnd60HzLipSync() {
    // 1. Kid vs Adult chibi proportions & height factors
    val kidBoy = CharacterPresetCatalog.byId("ladka")
    val kidGirl = CharacterPresetCatalog.byId("ladki")
    assertEquals(BodyBuild.KID, kidBoy.style.bodyBuild)
    assertEquals(BodyBuild.KID, kidGirl.style.bodyBuild)
    assertTrue(kidBoy.style.heightFactor in 0.55f..0.65f)
    assertTrue(kidGirl.style.heightFactor in 0.55f..0.65f)

    val idlePose = ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.IDLE, 120L)
    val kidRig = ChromaToonsRigEngine.computeWorldSkeleton(
      pose = idlePose,
      anchorX = 640f,
      anchorY = 600f,
      charHeightPx = 300f,
      rootRotationDeg = 0f,
      flipX = false,
      flipY = false,
      expression = FacialExpression.HAPPY,
      mouthShape = MouthShape.CLOSED,
      isBlinking = false,
      bodyBuild = BodyBuild.KID,
      isElder = false,
      timeMs = 120L,
    )
    val adultRig = ChromaToonsRigEngine.computeWorldSkeleton(
      pose = idlePose,
      anchorX = 640f,
      anchorY = 600f,
      charHeightPx = 300f,
      rootRotationDeg = 0f,
      flipX = false,
      flipY = false,
      expression = FacialExpression.HAPPY,
      mouthShape = MouthShape.CLOSED,
      isBlinking = false,
      bodyBuild = BodyBuild.HEAVY,
      isElder = false,
      timeMs = 120L,
    )
    // Kids must have larger normalized head-to-torso ratio than adults
    fun boneLen(b: com.example.studio.rig.BoneWorldTransform): Float =
      kotlin.math.hypot(b.endX - b.startX, b.endY - b.startY)
    val kidHeadLen = boneLen(kidRig.bones[BoneId.HEAD]!!)
    val kidTorsoLen = boneLen(kidRig.bones[BoneId.TORSO]!!)
    val adultHeadLen = boneLen(adultRig.bones[BoneId.HEAD]!!)
    val adultTorsoLen = boneLen(adultRig.bones[BoneId.TORSO]!!)
    assertTrue("Kid head/torso ratio must exceed adult", (kidHeadLen / kidTorsoLen) > (adultHeadLen / adultTorsoLen))

    // 2. Elder archetypes (Dada/Dadi) hunched forward posture & flags
    val dada = CharacterPresetCatalog.byId("buzurg")
    val dadi = CharacterPresetCatalog.byId("dadi")
    assertTrue(dada.style.hasWrinkles && dada.style.hasWalkingStick && dada.style.hasGlasses)
    assertTrue(dadi.style.hasWrinkles && dadi.style.hasWalkingStick && dadi.style.hasGlasses)

    val elderRig = ChromaToonsRigEngine.computeWorldSkeleton(
      pose = idlePose,
      anchorX = 640f,
      anchorY = 600f,
      charHeightPx = 300f,
      rootRotationDeg = 0f,
      flipX = false,
      flipY = false,
      expression = FacialExpression.IDLE,
      mouthShape = MouthShape.CLOSED,
      isBlinking = false,
      bodyBuild = dada.style.bodyBuild,
      isElder = true,
      timeMs = 120L,
    )
    val adultTorsoTopX = adultRig.bones[BoneId.TORSO]!!.endX
    val elderTorsoTopX = elderRig.bones[BoneId.TORSO]!!.endX
    assertTrue("Elder torso leans slightly forward", elderTorsoTopX > adultTorsoTopX)

    // 3. Shocked & Lie Down presets + anatomical IK clamping
    val shocked = ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.SHOCKED, 250L)
    val lieDown = ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.LIE_DOWN, 250L)
    assertTrue(shocked.upperArmRDeg > 50f && shocked.upperArmLDeg > 50f && shocked.lowerArmRDeg > 85f)
    assertTrue(kotlin.math.abs(lieDown.torsoAngleDeg) > 65f)

    val clampedArmPose = ChromaToonsRigEngine.applyBoneDragIK(
      currentPose = idlePose,
      draggedBone = BoneId.HAND_R,
      targetStageDeltaX = 120f,
      targetStageDeltaY = -280f,
      charHeightPx = 300f,
      flipX = false,
      rigWorld = adultRig,
      bodyBuild = BodyBuild.STANDARD,
    )
    assertTrue("Elbow must stay inside anatomical limits (-12..142)", clampedArmPose.lowerArmRDeg in -12f..142f)

    // 4. New HairStyle, CharacterOutfit & Rig flags JSON round-trip
    val comicChars = StudioProject(
      elements = listOf(
        StageElement(
          id = "elder_test",
          name = "Dada",
          type = StageElementType.CHARACTER,
          rigStyle = CharacterRigStyle(
            hairStyle = HairStyle.BALD_SIDE_TUFTS,
            outfit = CharacterOutfit.GAMCHA_KURTA,
            hasWrinkles = true,
            hasWalkingStick = true,
            hasGamcha = true,
          ),
        ),
        StageElement(
          id = "kid_test",
          name = "Golu",
          type = StageElementType.CHARACTER,
          rigStyle = CharacterRigStyle(
            hairStyle = HairStyle.MESSY_KID,
            outfit = CharacterOutfit.SCHOOL_UNIFORM,
            bodyBuild = BodyBuild.KID,
            heightFactor = 0.60f,
          ),
        ),
      ),
    )
    val restored = LocalProjectRepository.deserializeProjectFromString(
      LocalProjectRepository.serializeProjectToString(comicChars),
    )
    val rDada = restored.elements[0].rigStyle
    assertEquals(HairStyle.BALD_SIDE_TUFTS, rDada.hairStyle)
    assertEquals(CharacterOutfit.GAMCHA_KURTA, rDada.outfit)
    assertTrue(rDada.hasWrinkles && rDada.hasWalkingStick && rDada.hasGamcha)
    assertEquals(HairStyle.MESSY_KID, restored.elements[1].rigStyle.hairStyle)
    assertEquals(CharacterOutfit.SCHOOL_UNIFORM, restored.elements[1].rigStyle.outfit)

    // 5. 60Hz (16ms) lip-sync bucket density and instant amplitude onset
    val sr = VoiceToAnimationEngine.DEFAULT_SAMPLE_RATE
    val speechSamples = ShortArray(sr / 2) { i ->
      (sin(2.0 * PI * 210.0 * i / sr) * 9000.0).toInt().toShort()
    }
    val env60Hz = VoiceToAnimationEngine.computeAmplitudeEnvelope(speechSamples, sr, 1)
    assertTrue("Half second at 60Hz should have ~31 buckets", env60Hz.size >= 28)
    val speechTrack = AudioClipTrack(
      name = "Speech",
      filePath = "",
      boundCharacterId = "c1",
      startMs = 0L,
      durationMs = 500L,
      trimStartMs = 0L,
      trimEndMs = 500L,
      amplitudeEnvelope = env60Hz,
    )
    val (mouthOpen, energy) = VoiceToAnimationEngine.sampleLipSync(listOf(speechTrack), "c1", 40L)
    assertTrue(energy > 0.05f)
    assertTrue(mouthOpen != MouthShape.CLOSED)
  }

  @Test
  fun testCreatureHeadsLookForwardAndModernWardrobeHandPropsRoundTrip() {
    // 1. Quadruped, Bird, and Insect heads must point near-horizontal forward instead of pitching up to sky
    val forwardCreatures = listOf("wild_lion", "dom_cow", "bird_eagle", "bird_parrot", "bug_ant", "bug_butterfly")
    forwardCreatures.forEach { presetId ->
      val preset = CharacterPresetCatalog.byId(presetId)
      val idle = ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.IDLE, 100L)
      val adapted = ChromaToonsRigEngine.adaptPoseForCreature(idle, preset.style.bodyForm, preset.style.creatureSpecies)
      val rig = ChromaToonsRigEngine.computeWorldSkeleton(
        pose = adapted,
        anchorX = 640f,
        anchorY = 560f,
        charHeightPx = 300f,
        rootRotationDeg = 0f,
        flipX = false,
        flipY = false,
        expression = FacialExpression.IDLE,
        mouthShape = MouthShape.CLOSED,
        isBlinking = false,
        bodyForm = preset.style.bodyForm,
        creatureSpecies = preset.style.creatureSpecies,
      )
      val head = rig.bones[BoneId.HEAD]!!
      val dx = head.endX - head.startX
      val dy = head.endY - head.startY
      val pitchDeg = atan2(dy, dx) * (180f / PI.toFloat())
      assertTrue("$presetId head should face forward (dx=$dx)", dx > 10f)
      assertTrue("$presetId head pitch ($pitchDeg deg) should be near-horizontal, not skyward", abs(pitchDeg) <= 18f)
    }

    // 2. Modern outfits, real headgear, and hand-held props serialization + legacy stick fallback
    val legacyStickStyle = CharacterRigStyle(hasWalkingStick = true)
    assertEquals(HandHeldProp.WALKING_STICK, legacyStickStyle.resolvedHandProp())

    val charHero = StageElement(
      id = "modern_hero",
      name = "Modern Hero",
      type = StageElementType.CHARACTER,
      startMs = 0L,
      endMs = 4000L,
      rigStyle = CharacterRigStyle(
        hairStyle = HairStyle.REAL_BASEBALL_CAP,
        outfit = CharacterOutfit.WIDE_GOWN,
        handProp = HandHeldProp.TEER_KAMAN,
      ),
      poseKeyframes = listOf(
        PoseKeyframe(timeMs = 0L, boneAngles = mapOf(BoneId.UPPER_ARM_R to -72f)),
      ),
    )
    val charBeach = StageElement(
      id = "beach_char",
      name = "Beach",
      type = StageElementType.CHARACTER,
      rigStyle = CharacterRigStyle(
        hairStyle = HairStyle.REAL_GAMCHA_SAFA,
        outfit = CharacterOutfit.BEACHWEAR_TWO_PIECE,
        handProp = HandHeldProp.THAILA_BAG,
      ),
    )
    val proj = StudioProject(elements = listOf(charHero, charBeach))
    val restored = LocalProjectRepository.deserializeProjectFromString(LocalProjectRepository.serializeProjectToString(proj))
    val rHero = restored.elements[0]
    val rBeach = restored.elements[1]
    assertEquals(HairStyle.REAL_BASEBALL_CAP, rHero.rigStyle.hairStyle)
    assertEquals(CharacterOutfit.WIDE_GOWN, rHero.rigStyle.outfit)
    assertEquals(HandHeldProp.TEER_KAMAN, rHero.rigStyle.handProp)
    assertEquals(HandHeldProp.TEER_KAMAN, rHero.rigStyle.resolvedHandProp())
    assertEquals(HairStyle.REAL_GAMCHA_SAFA, rBeach.rigStyle.hairStyle)
    assertEquals(CharacterOutfit.BEACHWEAR_TWO_PIECE, rBeach.rigStyle.outfit)
    assertEquals(HandHeldProp.THAILA_BAG, rBeach.rigStyle.handProp)

    // 3. Bone angle helper reads exact overridden rotation for bottom rotation slider
    assertEquals(-72f, TimelineAndCameraMath.evaluateCharacterBoneAngle(rHero, 0L, BoneId.UPPER_ARM_R), 0.01f)
  }

  @Test
  fun testLinearCurveDefaultsBoneZOffsetsAndCubicVoiceOutput() {
    // 1. All default animation & camera curves default to LINEAR
    assertEquals(InterpolationCurve.LINEAR, TransformKeyframe(timeMs = 0L).curve)
    assertEquals(InterpolationCurve.LINEAR, PoseKeyframe(timeMs = 0L).curve)
    assertEquals(InterpolationCurve.LINEAR, CameraKeyframe(timeMs = 0L).curve)
    val starter = LocalProjectRepository.createStarterProject()
    starter.elements.forEach { el ->
      el.transformKeyframes.forEach { assertEquals(InterpolationCurve.LINEAR, it.curve) }
      el.poseKeyframes.forEach { assertEquals(InterpolationCurve.LINEAR, it.curve) }
    }
    starter.cameraKeyframes.forEach { assertEquals(InterpolationCurve.LINEAR, it.curve) }

    // 2. Per-bone Z-index offsets round-trip cleanly through project serialization
    val customZChar = StageElement(
      id = "z_char",
      name = "Layered Hero",
      type = StageElementType.CHARACTER,
      boneZOffsets = mapOf(BoneId.UPPER_ARM_L to 2, BoneId.UPPER_LEG_R to -1, BoneId.HEAD to 1),
    )
    val proj = starter.copy(elements = listOf(customZChar))
    val restored = LocalProjectRepository.deserializeProjectFromString(
      LocalProjectRepository.serializeProjectToString(proj),
    )
    val restoredZ = restored.elements.first().boneZOffsets
    assertEquals(2, restoredZ[BoneId.UPPER_ARM_L])
    assertEquals(-1, restoredZ[BoneId.UPPER_LEG_R])
    assertEquals(1, restoredZ[BoneId.HEAD])

    // 3. Clean voice DSP + cubic resampling outputs finite non-empty audio for every VoiceEffect
    val sr = VoiceToAnimationEngine.DEFAULT_SAMPLE_RATE
    val tone = ShortArray(sr / 2) { i ->
      (sin(2.0 * PI * 260.0 * i / sr) * 11000.0).toInt().toShort()
    }
    val cleaned = VoiceToAnimationEngine.cleanVoicePcm(tone, sr)
    assertEquals(tone.size, cleaned.size)
    VoiceEffect.entries.forEach { effect ->
      val fx = VoiceToAnimationEngine.applyVoiceEffect(cleaned, sr, effect)
      assertTrue("VoiceEffect ${effect.name} should return non-empty audio", fx.isNotEmpty())
      assertTrue("VoiceEffect ${effect.name} should remain audible", fx.maxOf { abs(it.toInt()) } > 500)
    }
  }

  @Test
  fun testLeftShoulderAttachmentAlignedWithTorso() {
    val h = 400f
    BodyBuild.entries.forEach { build ->
      val idle = ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.IDLE, 0L)
      val rig = ChromaToonsRigEngine.computeWorldSkeleton(
        pose = idle,
        anchorX = 500f,
        anchorY = 600f,
        charHeightPx = h,
        rootRotationDeg = 0f,
        flipX = false,
        flipY = false,
        expression = FacialExpression.IDLE,
        mouthShape = MouthShape.CLOSED,
        isBlinking = false,
        bodyBuild = build,
      )
      val torso = rig.bones[BoneId.TORSO]!!
      val upperArmL = rig.bones[BoneId.UPPER_ARM_L]!!
      val upperArmR = rig.bones[BoneId.UPPER_ARM_R]!!
      assertTrue(
        "${build.name} 3/4 view shoulders must bracket torso (${upperArmL.startX}, ${torso.endX}, ${upperArmR.startX})",
        upperArmL.startX < torso.endX && upperArmR.startX > torso.endX && (upperArmR.startX - upperArmL.startX) > h * 0.08f,
      )
      val rigShifted = ChromaToonsRigEngine.computeWorldSkeleton(
        pose = idle,
        anchorX = 500f,
        anchorY = 600f,
        charHeightPx = h,
        rootRotationDeg = 0f,
        flipX = false,
        flipY = false,
        expression = FacialExpression.IDLE,
        mouthShape = MouthShape.CLOSED,
        isBlinking = false,
        bodyBuild = build,
        boneXOffsets = mapOf(BoneId.UPPER_ARM_L to -0.05f),
      )
      assertEquals(
        upperArmL.startX - 0.05f * h,
        rigShifted.bones[BoneId.UPPER_ARM_L]!!.startX,
        0.5f,
      )
      assertEquals(
        upperArmR.startX,
        rigShifted.bones[BoneId.UPPER_ARM_R]!!.startX,
        0.5f,
      )
    }

    val el = StageElement(
      id = "x_char",
      name = "Shifted",
      type = StageElementType.CHARACTER,
      boneXOffsets = mapOf(BoneId.UPPER_ARM_L to -0.03f, BoneId.HEAD to 0.02f),
    )
    val proj = StudioProject(elements = listOf(el))
    val restored = LocalProjectRepository.deserializeProjectFromString(LocalProjectRepository.serializeProjectToString(proj))
    assertEquals(-0.03f, restored.elements.first().boneXOffsets[BoneId.UPPER_ARM_L] ?: 0f, 0.0001f)
    assertEquals(0.02f, restored.elements.first().boneXOffsets[BoneId.HEAD] ?: 0f, 0.0001f)
  }

  @Test
  fun testTimelineLanePlannerAndSerializationAndExportSizeEstimate() {
    assertFalse(TimelineLanePlanner.overlaps(0L, 3000L, 3000L, 6000L))
    assertTrue(TimelineLanePlanner.overlaps(0L, 3000L, 2500L, 6000L))

    val el1 = StageElement(
      id = "el1",
      name = "Clip A",
      type = StageElementType.CHARACTER,
      timelineLane = 0,
      startMs = 0L,
      endMs = 3000L,
    )
    val el2 = StageElement(
      id = "el2",
      name = "Clip A (2)",
      type = StageElementType.CHARACTER,
      timelineLane = 0,
      startMs = 3000L,
      endMs = 6000L,
    )
    val lanes = TimelineLanePlanner.resolveElementLanes(listOf(el1, el2))
    assertEquals(0, lanes["el1"])
    assertEquals(0, lanes["el2"])

    // Adding ahead on preferred lane 0 when [6000, 9000] is free stays on lane 0
    assertEquals(0, TimelineLanePlanner.pickLaneForNewElement(listOf(el1, el2), 0, 6000L, 9000L))
    // Adding overlapping clip on occupied lane 0 moves to lane 1
    assertEquals(1, TimelineLanePlanner.pickLaneForNewElement(listOf(el1, el2), 0, 1000L, 4000L))

    val aud1 = AudioClipTrack(
      id = "a1",
      name = "Voice 1",
      filePath = "/tmp/v1.wav",
      timelineLane = 2,
      startMs = 0L,
      durationMs = 4000L,
      trimStartMs = 0L,
      trimEndMs = 4000L,
    )
    assertEquals(2, TimelineLanePlanner.pickLaneForNewAudio(listOf(aud1), 2, 4000L, 7000L))
    assertEquals(0, TimelineLanePlanner.pickLaneForNewAudio(listOf(aud1), 2, 1000L, 3000L))

    val proj = StudioProject(durationMs = 12_000L, elements = listOf(el1.copy(timelineLane = 3), el2), audioTracks = listOf(aud1))
    val restored = LocalProjectRepository.deserializeProjectFromString(LocalProjectRepository.serializeProjectToString(proj))
    assertEquals(3, restored.elements.first().timelineLane)
    assertEquals(2, restored.audioTracks.first().timelineLane)

    // Export bitrate & file size estimation scale cleanly with resolution and frame rate
    val size240 = com.example.studio.export.VideoExporter.estimateFileSizeBytes(proj, ExportResolution.SD_240P, ExportFrameRate.FPS_24)
    val size1080 = com.example.studio.export.VideoExporter.estimateFileSizeBytes(proj, ExportResolution.FHD_1080P, ExportFrameRate.FPS_30)
    val size1080_60 = com.example.studio.export.VideoExporter.estimateFileSizeBytes(proj, ExportResolution.FHD_1080P, ExportFrameRate.FPS_60)
    assertTrue("1080p size ($size1080) should exceed 240p size ($size240)", size1080 > size240)
    assertTrue("60 FPS size ($size1080_60) should exceed 30 FPS size ($size1080)", size1080_60 > size1080)
    assertTrue(com.example.studio.export.VideoExporter.formatFileSizeMb(size1080).endsWith("MB"))

    // StudioUiState autoKeyframe defaults to Manual (false)
    assertFalse(com.example.studio.ui.StudioUiState().autoKeyframe)

    // New PNG stickers & Action & FX presets serialize cleanly
    val pngStickers = StickerPreset.entries.filter { it.drawableName != null }
    assertTrue("Expected at least 10 PNG sticker presets", pngStickers.size >= 10)
    val fxActionEl = StageElement(
      id = "fx_bullet",
      name = "Bullet Blood",
      type = StageElementType.LIVE_FX,
      liveNatureFx = LiveNatureFx.BULLET_BLOOD,
      timelineLane = 1,
    )
    val stickerHouseEl = StageElement(
      id = "st_house",
      name = "House PNG",
      type = StageElementType.STICKER,
      stickerPreset = StickerPreset.HOUSE_MAKAAN,
      timelineLane = 2,
    )
    val fxProj = StudioProject(elements = listOf(fxActionEl, stickerHouseEl))
    val fxRestored = LocalProjectRepository.deserializeProjectFromString(LocalProjectRepository.serializeProjectToString(fxProj))
    assertEquals(LiveNatureFx.BULLET_BLOOD, fxRestored.elements[0].liveNatureFx)
    assertEquals(StickerPreset.HOUSE_MAKAAN, fxRestored.elements[1].stickerPreset)
  }

  @Test
  fun testFrontViewRigEssentialPropsBgTransitionsAndIndependentVoiceDsp() {
    // 1. All 12 essential HOME_NATURE props exist
    val homeProps = PropCategory.entries.filter { it.propGroup == PropGroup.HOME_NATURE }
    val requiredProps = listOf(
      PropCategory.CHAIR_KURSI,
      PropCategory.TABLE_MEJ,
      PropCategory.CHARPAI_COT,
      PropCategory.HOUSE_MAKAAN,
      PropCategory.JHOPDI_HUT,
      PropCategory.PED_TREE,
      PropCategory.GHAS_GRASS,
      PropCategory.LIGHT_BULB,
      PropCategory.CHULHA_STOVE,
      PropCategory.ROTI_BREAD,
      PropCategory.FIRE_AAG,
      PropCategory.WOOD_LAKADI,
    )
    requiredProps.forEach { prop ->
      assertTrue("Missing HOME_NATURE prop: ${prop.name}", prop in homeProps)
    }

    // 2. Front-view skeleton produces finite bones for all 4 body forms
    val idle = ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.WALK, 400L)
    listOf(
      RigBodyForm.HUMAN to CreatureSpecies.NONE,
      RigBodyForm.QUADRUPED to CreatureSpecies.DOG,
      RigBodyForm.BIRD to CreatureSpecies.PARROT,
      RigBodyForm.INSECT to CreatureSpecies.ANT,
    ).forEach { (form, species) ->
      val frontRig = ChromaToonsRigEngine.computeWorldSkeleton(
        pose = idle,
        anchorX = 640f,
        anchorY = 500f,
        charHeightPx = 320f,
        rootRotationDeg = 0f,
        flipX = false,
        flipY = false,
        expression = FacialExpression.HAPPY,
        mouthShape = MouthShape.WIDE_OPEN,
        isBlinking = false,
        bodyForm = form,
        creatureSpecies = species,
        isFrontView = true,
      )
      assertEquals("All 15 bones must exist in front view for ${form.name}", BoneId.entries.size, frontRig.bones.size)
      frontRig.bones.values.forEach { b ->
        assertTrue(b.startX.isFinite() && b.startY.isFinite() && b.endX.isFinite() && b.endY.isFinite())
      }
    }

    // 3. Serialization roundtrip preserves isFrontView, colorTintHex, pitchSemitones, dspSpeedApplied
    val frontChar = StageElement(
      id = "fc1",
      name = "Front Hero",
      type = StageElementType.CHARACTER,
      rigStyle = CharacterRigStyle(isFrontView = true),
      isFrontView = true,
      colorTintHex = 0xFF33AAFFL,
    )
    val bgEl = StageElement(
      id = "bg_pan",
      name = "Village Pan",
      type = StageElementType.BACKGROUND,
      startMs = 0L,
      endMs = 4000L,
      inTransition = TransitionType.WIPE_RIGHT,
      transitionDurationMs = 1000L,
      colorTintHex = 0xFFFFCC88L,
      transformKeyframes = listOf(
        TransformKeyframe(timeMs = 0L, x = 0.25f, y = 0.5f, scale = 1.0f),
        TransformKeyframe(timeMs = 4000L, x = 0.75f, y = 0.4f, scale = 1.5f),
      ),
    )
    val track = AudioClipTrack(
      id = "aud_dsp",
      name = "Dubbing",
      filePath = "/tmp/dub.wav",
      durationMs = 2000L,
      trimEndMs = 2000L,
      speed = 1.5f,
      pitchSemitones = 4.5f,
      dspSpeedApplied = 1.5f,
    )
    assertEquals(2000L, track.effectiveDurationMs)

    val proj = StudioProject(elements = listOf(bgEl, frontChar), audioTracks = listOf(track))
    val restored = LocalProjectRepository.deserializeProjectFromString(LocalProjectRepository.serializeProjectToString(proj))
    val rBg = restored.elements[0]
    val rChar = restored.elements[1]
    val rAud = restored.audioTracks[0]
    assertTrue(rChar.isFrontView)
    assertTrue(rChar.rigStyle.isFrontView)
    assertEquals(0xFF33AAFFL, rChar.colorTintHex)
    assertEquals(TransitionType.WIPE_RIGHT, rBg.inTransition)
    assertEquals(0xFFFFCC88L, rBg.colorTintHex)
    assertEquals(4.5f, rAud.pitchSemitones, 0.001f)
    assertEquals(1.5f, rAud.dspSpeedApplied, 0.001f)

    // Background keyframed pan/zoom + transition evaluation check
    val resolvedBgList = TimelineAndCameraMath.resolveStageAtTime(restored, 500L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }
    val resolvedBg = resolvedBgList.first { it.element.id == "bg_pan" }
    assertTrue("Wipe right at midpoint should clip left frac ~0.5", resolvedBg.transitionWipeLeftFrac in 0.4f..0.6f)
    assertEquals(1.0625f, resolvedBg.worldScale, 0.05f)

    // 4. Independent pitch shift preserves duration, speed change scales duration
    val sr = VoiceToAnimationEngine.DEFAULT_SAMPLE_RATE
    val testAudio = ShortArray(sr) { i ->
      (sin(2.0 * PI * 240.0 * i / sr) * 12000.0).toInt().toShort()
    }
    val pitchOnly = VoiceToAnimationEngine.processVoiceAudio(
      input = testAudio,
      sampleRate = sr,
      effect = VoiceEffect.NORMAL,
      pitchSemitones = 5.0f,
      speed = 1.0f,
    )
    assertTrue(
      "Pitch-only change should keep duration ~1.0x (got ${pitchOnly.size} vs ${testAudio.size})",
      abs(pitchOnly.size - testAudio.size) < (testAudio.size * 0.05).toInt(),
    )
    assertTrue(pitchOnly.maxOf { abs(it.toInt()) } > 1000)

    val speed2x = VoiceToAnimationEngine.processVoiceAudio(
      input = testAudio,
      sampleRate = sr,
      effect = VoiceEffect.NORMAL,
      pitchSemitones = 0f,
      speed = 2.0f,
    )
    assertTrue(
      "2.0x speed change should yield ~50% samples (got ${speed2x.size} vs ${testAudio.size})",
      speed2x.size in (testAudio.size * 0.40).toInt()..(testAudio.size * 0.62).toInt(),
    )
    assertTrue(speed2x.maxOf { abs(it.toInt()) } > 1000)

    // SavedImageAsset defaults
    val saved = SavedImageAsset(filePath = "/tmp/saved.png", label = "Village Ref")
    assertEquals("Village Ref", saved.label)
  }

  @Test
  fun testFrontViewSymmetryAndCuteCatalog() {
    // 1. Front-view IDLE holds attention stance with L/R arms cleanly separated on opposite sides
    val frontIdle = ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.IDLE, 300L, isFrontView = true)
    assertTrue("Left arm angle should lean left (< 0) in front IDLE", frontIdle.upperArmLDeg < 0f)
    assertTrue("Right arm angle should lean right (> 0) in front IDLE", frontIdle.upperArmRDeg > 0f)
    val idleSkel = ChromaToonsRigEngine.computeWorldSkeleton(
      pose = frontIdle, anchorX = 640f, anchorY = 500f, charHeightPx = 320f,
      rootRotationDeg = 0f, flipX = false, flipY = false,
      expression = FacialExpression.IDLE, mouthShape = MouthShape.CLOSED, isBlinking = false,
      isFrontView = true,
    )
    val torsoX = idleSkel.bones[BoneId.TORSO]!!.startX
    assertTrue("HAND_L should be strictly left of torso", idleSkel.bones[BoneId.HAND_L]!!.endX < torsoX - 18f)
    assertTrue("HAND_R should be strictly right of torso", idleSkel.bones[BoneId.HAND_R]!!.endX > torsoX + 18f)

    // 2. Bilateral raised-arm poses in Front View raise Left arm left and Right arm right (never same side)
    listOf(CharacterAction.JUMP, CharacterAction.DANCE, CharacterAction.LAUGH, CharacterAction.TALKING).forEach { act ->
      val p = ChromaToonsRigEngine.evaluateProceduralPose(act, 350L, speakingEnergy = 0.7f, isFrontView = true)
      val skel = ChromaToonsRigEngine.computeWorldSkeleton(
        pose = p, anchorX = 640f, anchorY = 500f, charHeightPx = 320f,
        rootRotationDeg = 0f, flipX = false, flipY = false,
        expression = FacialExpression.HAPPY, mouthShape = MouthShape.SMALL_OPEN, isBlinking = false,
        isFrontView = true,
      )
      val tx = skel.bones[BoneId.TORSO]!!.startX
      assertTrue("${act.name} HAND_L must stay on left side", skel.bones[BoneId.HAND_L]!!.endX < tx)
      assertTrue("${act.name} HAND_R must stay on right side", skel.bones[BoneId.HAND_R]!!.endX > tx)
    }

    val cheerPose = ChromaToonsRigEngine.evaluateDualBodyPose(
      fullAction = CharacterAction.IDLE, fullElapsedMs = 200L,
      upperAction = UpperBodyAction.RAISE_BOTH_CHEER, upperElapsedMs = 200L,
      lowerAction = LowerBodyAction.STAND_STEADY, lowerElapsedMs = 200L,
      isFrontView = true,
    )
    assertTrue("RAISE_BOTH_CHEER upperArmL should be negative (left)", cheerPose.upperArmLDeg < -90f)
    assertTrue("RAISE_BOTH_CHEER upperArmR should be positive (right)", cheerPose.upperArmRDeg > 90f)

    // 3. Cute category presets count, unique IDs, 15-bone rig evaluation & JSON roundtrip
    val allIds = CharacterPresetCatalog.presets.map { it.id }
    assertEquals("All built-in preset IDs must be unique", allIds.size, allIds.toSet().size)
    val cutePresets = CharacterPresetCatalog.presets.filter { it.category == CharacterCategory.CUTE }
    assertEquals("Expected 8 curated Cute characters", 8, cutePresets.size)
    cutePresets.forEach { preset ->
      listOf(false, true).forEach { front ->
        val skel = ChromaToonsRigEngine.computeWorldSkeleton(
          pose = frontIdle, anchorX = 500f, anchorY = 500f, charHeightPx = 300f,
          rootRotationDeg = 0f, flipX = false, flipY = false,
          expression = FacialExpression.IDLE, mouthShape = MouthShape.CLOSED, isBlinking = false,
          bodyBuild = preset.style.bodyBuild, isFrontView = front,
        )
        assertEquals(BoneId.entries.size, skel.bones.size)
      }
    }

    val jesterPreset = CharacterPresetCatalog.byId("cute_carnival_jester")
    val cuteEl = StageElement(
      id = "cute_1",
      name = jesterPreset.name,
      type = StageElementType.CHARACTER,
      rigStyle = jesterPreset.style.copy(handProp = HandHeldProp.WRENCH_PANA, isFrontView = true),
      isFrontView = true,
    )
    val roundTrip = LocalProjectRepository.deserializeProjectFromString(
      LocalProjectRepository.serializeProjectToString(StudioProject(elements = listOf(cuteEl))),
    ).elements.first()
    assertEquals(HairStyle.JESTER_HAT, roundTrip.rigStyle.hairStyle)
    assertEquals(CharacterOutfit.JESTER_MOTLEY, roundTrip.rigStyle.outfit)
    assertEquals(HandHeldProp.WRENCH_PANA, roundTrip.rigStyle.handProp)
    assertTrue(roundTrip.isFrontView)
  }

  @Test
  fun testWidthMotaiClothPatternsFrontShouldersAndLaneDelete() {
    // 1. Legacy hasCheckPattern fallback + ClothPattern & widthFactor/heightFactor round-trip
    val legacyCheck = CharacterRigStyle(hasCheckPattern = true)
    assertEquals(ClothPattern.CLASSIC_CHECK, legacyCheck.resolvedClothPattern())

    val customChar = StageElement(
      id = "pattern_hero",
      name = "Pattern Hero",
      type = StageElementType.CHARACTER,
      rigStyle = CharacterRigStyle(
        clothPattern = ClothPattern.FLORAL_PRINT,
        widthFactor = 1.38f,
        heightFactor = 1.22f,
        isFrontView = true,
      ),
    )
    val restored = LocalProjectRepository.deserializeProjectFromString(
      LocalProjectRepository.serializeProjectToString(StudioProject(elements = listOf(customChar))),
    ).elements.first()
    assertEquals(ClothPattern.FLORAL_PRINT, restored.rigStyle.clothPattern)
    assertEquals(ClothPattern.FLORAL_PRINT, restored.rigStyle.resolvedClothPattern())
    assertEquals(1.38f, restored.rigStyle.widthFactor, 0.001f)
    assertEquals(1.22f, restored.rigStyle.heightFactor, 0.001f)
    assertEquals(11, ClothPattern.entries.size)

    // 2. Front-view shoulders remain symmetric & scale outward smoothly with widthFactor (Motai)
    val idle = ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.IDLE, 100L, isFrontView = true)
    BodyBuild.entries.forEach { build ->
      val slimRig = ChromaToonsRigEngine.computeWorldSkeleton(
        pose = idle, anchorX = 640f, anchorY = 500f, charHeightPx = 320f,
        rootRotationDeg = 0f, flipX = false, flipY = false,
        expression = FacialExpression.IDLE, mouthShape = MouthShape.CLOSED, isBlinking = false,
        bodyBuild = build, isFrontView = true, widthFactor = 0.75f,
      )
      val wideRig = ChromaToonsRigEngine.computeWorldSkeleton(
        pose = idle, anchorX = 640f, anchorY = 500f, charHeightPx = 320f,
        rootRotationDeg = 0f, flipX = false, flipY = false,
        expression = FacialExpression.IDLE, mouthShape = MouthShape.CLOSED, isBlinking = false,
        bodyBuild = build, isFrontView = true, widthFactor = 1.45f,
      )
      val lWide = wideRig.bones[BoneId.UPPER_ARM_L]!!
      val rWide = wideRig.bones[BoneId.UPPER_ARM_R]!!
      val torsoWide = wideRig.bones[BoneId.TORSO]!!
      assertEquals("${build.name} L/R shoulder Y should stay balanced", rWide.startY, lWide.startY, 2.5f)
      assertTrue("${build.name} L shoulder should be left of torso", lWide.startX < torsoWide.endX)
      assertTrue("${build.name} R shoulder should be right of torso", rWide.startX > torsoWide.endX)
      val slimSpan = slimRig.bones[BoneId.UPPER_ARM_R]!!.startX - slimRig.bones[BoneId.UPPER_ARM_L]!!.startX
      val wideSpan = rWide.startX - lWide.startX
      assertTrue("${build.name} wider Motai must widen shoulders ($wideSpan > $slimSpan)", wideSpan > slimSpan + 10f)
    }

    // 3. Timeline lane compaction when deleting middle lane removes gap cleanly
    val el0 = StageElement(id = "e0", name = "L0", type = StageElementType.BACKGROUND, timelineLane = 0)
    val el1 = StageElement(id = "e1", name = "L1", type = StageElementType.CHARACTER, timelineLane = 1)
    val el2 = StageElement(id = "e2", name = "L2", type = StageElementType.PROP_VEHICLE, timelineLane = 2)
    val laneMap = TimelineLanePlanner.resolveElementLanes(listOf(el0, el1, el2))
    val afterDeleteLane1 = listOf(el0, el1, el2).mapNotNull { el ->
      val oldLane = laneMap[el.id] ?: 0
      when {
        oldLane == 1 -> null
        oldLane > 1 -> el.copy(timelineLane = oldLane - 1)
        else -> el.copy(timelineLane = oldLane)
      }
    }
    val compactedMap = TimelineLanePlanner.resolveElementLanes(afterDeleteLane1)
    assertEquals(2, afterDeleteLane1.size)
    assertEquals(0, compactedMap["e0"])
    assertEquals(1, compactedMap["e2"])
  }

  @Test
  fun testMultiStylePropsAndShoulderBodyRatio() {
    // 1. Verify >= 5 styles each of Microphones, Cameras, Ghar (Houses), Jhopdi (Huts), Urban Buildings
    val mics = listOf(
      PropCategory.HAND_MIC, PropCategory.STANDING_MIC, PropCategory.TABLE_MIC,
      PropCategory.PODIUM_MIC, PropCategory.BOOM_STUDIO_MIC,
    )
    val cameras = listOf(
      PropCategory.CAMERA_DSLR, PropCategory.VIDEO_CAMERA, PropCategory.TRIPOD_CAMERA,
      PropCategory.VLOG_ACTION_CAM, PropCategory.VINTAGE_FILM_CAMERA,
    )
    val houses = listOf(
      PropCategory.HOUSE_MAKAAN, PropCategory.HOUSE_DOUBLE_VILLA, PropCategory.HOUSE_COTTAGE,
      PropCategory.HOUSE_VILLAGE_HAVELI, PropCategory.HOUSE_KACHCHA,
    )
    val huts = listOf(
      PropCategory.JHOPDI_HUT, PropCategory.JHOPDI_BAMBOO, PropCategory.JHOPDI_DOME,
      PropCategory.JHOPDI_RIVER_CABIN, PropCategory.JHOPDI_TENT_CAMP,
    )
    val urbanBuildings = listOf(
      PropCategory.BUILDING_APARTMENT, PropCategory.BUILDING_GLASS_TOWER, PropCategory.BUILDING_MARKET_SHOP,
      PropCategory.BUILDING_SKYSCRAPER, PropCategory.BUILDING_SCHOOL_HOSPITAL,
    )
    mics.forEach { assertEquals(PropGroup.MIC_CAMERA, it.propGroup) }
    cameras.forEach { assertEquals(PropGroup.MIC_CAMERA, it.propGroup) }
    (houses + huts + urbanBuildings).forEach { assertEquals(PropGroup.HOME_NATURE, it.propGroup) }
    assertEquals(5, mics.size)
    assertEquals(5, cameras.size)
    assertEquals(5, houses.size)
    assertEquals(5, huts.size)
    assertEquals(5, urbanBuildings.size)

    // All new props round-trip through JSON serialization cleanly with Front View flag
    val elements = (mics + cameras + houses + huts + urbanBuildings).mapIndexed { i, cat ->
      StageElement(
        id = "prop_$i",
        name = cat.label,
        type = StageElementType.PROP_VEHICLE,
        propCategory = cat,
        isFrontView = i % 2 == 0,
      )
    }
    val roundTrip = LocalProjectRepository.deserializeProjectFromString(
      LocalProjectRepository.serializeProjectToString(StudioProject(elements = elements)),
    )
    assertEquals(elements.size, roundTrip.elements.size)
    elements.indices.forEach { i ->
      assertEquals(elements[i].propCategory, roundTrip.elements[i].propCategory)
      assertEquals(elements[i].isFrontView, roundTrip.elements[i].isFrontView)
    }

    // 2. Verify front-view shoulder joint sits naturally below neck/collarbone and outside chest wall
    val idleFront = ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.IDLE, 0L, isFrontView = true)
    BodyBuild.entries.forEach { build ->
      val rig = ChromaToonsRigEngine.computeWorldSkeleton(
        pose = idleFront, anchorX = 640f, anchorY = 500f, charHeightPx = 320f,
        rootRotationDeg = 0f, flipX = false, flipY = false,
        expression = FacialExpression.IDLE, mouthShape = MouthShape.CLOSED, isBlinking = false,
        bodyBuild = build, isFrontView = true, widthFactor = 1.0f,
      )
      val torso = rig.bones[BoneId.TORSO]!!
      val lSh = rig.bones[BoneId.UPPER_ARM_L]!!
      val rSh = rig.bones[BoneId.UPPER_ARM_R]!!
      val torsoLen = kotlin.math.abs(torso.startY - torso.endY)
      val dropBelowNeck = lSh.startY - torso.endY
      // Shoulder joint center sits ~22-30% below torso top so top of deltoid aligns with collarbone instead of floating above body
      assertTrue("${build.name} shoulder must not float too high ($dropBelowNeck vs $torsoLen)", dropBelowNeck >= torsoLen * 0.20f)
      assertTrue("${build.name} shoulder must stay in upper chest zone", dropBelowNeck <= torsoLen * 0.40f)
      // Shoulders stay cleanly outside chest wall instead of sinking deep into torso
      val halfChestPx = (if (build == BodyBuild.SLIM) 0.088f else if (build == BodyBuild.KID) 0.090f else 0.102f) *
        build.torsoScaleX * (if (build == BodyBuild.KID) 0.92f else 1.0f) * 320f
      assertTrue("${build.name} L shoulder should sit outside chest half-width", (torso.endX - lSh.startX) > halfChestPx)
      assertTrue("${build.name} R shoulder should sit outside chest half-width", (rSh.startX - torso.endX) > halfChestPx)
    }
  }

  @Test
  fun testAllWheeledVehiclesSpinMathAndFlipDirection() {
    val wheeledVehicles = PropCategory.entries.filter { it.isVehicle && !it.isAircraft }
    assertTrue("Expected at least 50 wheeled/ground vehicles", wheeledVehicles.size >= 50)

    // 1. Every newly added wheeled vehicle (default autoWheelSpinSpeed = 1.0f) spins even while stationary or in front view
    wheeledVehicles.forEachIndexed { idx, cat ->
      val el = StageElement(
        id = "v_$idx",
        name = cat.label,
        type = StageElementType.PROP_VEHICLE,
        propCategory = cat,
        isFrontView = (idx % 2 == 0),
        autoWheelSpinSpeed = 1.0f,
        transformKeyframes = listOf(TransformKeyframe(timeMs = 0L, x = 0.5f, y = 0.78f)),
      )
      val proj = StudioProject(durationMs = 3000L, elements = listOf(el))
      val s0 = TimelineAndCameraMath.resolveStageAtTime(proj, 0L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }.first()
      val s500 = TimelineAndCameraMath.resolveStageAtTime(proj, 500L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }.first()
      val s1500 = TimelineAndCameraMath.resolveStageAtTime(proj, 1500L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }.first()

      assertEquals(0f, s0.wheelSpinDeg, 0.01f)
      assertTrue("${cat.name} should spin forward at 500ms", s500.wheelSpinDeg > 100f)
      assertTrue("${cat.name} should keep increasing spin at 1500ms", s1500.wheelSpinDeg > s500.wheelSpinDeg)
    }

    // 2. Flipped (left-facing) vehicle driving left rolls forward in mirrored local coordinates
    val leftCar = StageElement(
      id = "left_car",
      name = "Left Car",
      type = StageElementType.PROP_VEHICLE,
      propCategory = PropCategory.CAR,
      flipX = true,
      autoWheelSpinSpeed = 0f,
      transformKeyframes = listOf(
        TransformKeyframe(timeMs = 0L, x = 0.8f, y = 0.78f),
        TransformKeyframe(timeMs = 2000L, x = 0.2f, y = 0.78f),
      ),
    )
    // 3. Parked vehicle with autoWheelSpinSpeed = 0f and no X motion remains stationary
    val parkedBus = StageElement(
      id = "parked_bus",
      name = "Parked Bus",
      type = StageElementType.PROP_VEHICLE,
      propCategory = PropCategory.BUS,
      autoWheelSpinSpeed = 0f,
      transformKeyframes = listOf(TransformKeyframe(timeMs = 0L, x = 0.4f, y = 0.78f)),
    )
    val proj2 = StudioProject(durationMs = 2500L, elements = listOf(leftCar, parkedBus))
    val resolved = TimelineAndCameraMath.resolveStageAtTime(proj2, 2000L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }
    val leftState = resolved.first { it.element.id == "left_car" }
    val parkedState = resolved.first { it.element.id == "parked_bus" }

    assertTrue("Left-facing vehicle moving left must yield positive local wheelSpinDeg", leftState.wheelSpinDeg > 360f)
    assertEquals(0f, parkedState.wheelSpinDeg, 0.001f)
  }

  @Test
  fun testArtFaceAndBodyStyleSerializationRoundTrip() {
    val styledChar = StageElement(
      id = "styled_1",
      name = "Sketch Hero",
      type = StageElementType.CHARACTER,
      rigStyle = CharacterRigStyle(
        bodyBuild = BodyBuild.CHUBBY,
        artStyle = CharacterArtStyle.HAND_DRAWN_SKETCH,
        faceStyle = FaceStyle.CHIBI_KAWAII,
      ),
    )
    val proj = StudioProject(id = "style_test", title = "Style Test", elements = listOf(styledChar))
    val json = LocalProjectRepository.serializeProjectToString(proj)
    val restored = LocalProjectRepository.deserializeProjectFromString(json)
    val rs = restored.elements.first().rigStyle
    assertEquals(BodyBuild.CHUBBY, rs.bodyBuild)
    assertEquals(CharacterArtStyle.HAND_DRAWN_SKETCH, rs.artStyle)
    assertEquals(FaceStyle.CHIBI_KAWAII, rs.faceStyle)

    // Backward compatibility: legacy JSON without artStyle/faceStyle defaults cleanly to Classic
    val legacyJson = json
      .replace("\"artStyle\":\"HAND_DRAWN_SKETCH\",", "")
      .replace("\"faceStyle\":\"CHIBI_KAWAII\",", "")
    val legacyRestored = LocalProjectRepository.deserializeProjectFromString(legacyJson)
    val lrs = legacyRestored.elements.first().rigStyle
    assertEquals(CharacterArtStyle.COMIC_CLASSIC, lrs.artStyle)
    assertEquals(FaceStyle.DEFAULT_CARTOON, lrs.faceStyle)
  }

  @Test
  fun testLinkedPropAndImageRespectParentHeightFactorAndOffsetScale() {
    val smallChar = StageElement(
      id = "kid_1",
      name = "Small Kid",
      type = StageElementType.CHARACTER,
      rigStyle = CharacterRigStyle(bodyBuild = BodyBuild.KID, heightFactor = 0.60f),
      transformKeyframes = listOf(TransformKeyframe(timeMs = 0L, x = 0.5f, y = 0.78f, scale = 1.0f)),
    )
    val linkedProp = StageElement(
      id = "img_1",
      name = "Linked PNG",
      type = StageElementType.IMAGE_PNG,
      transformKeyframes = listOf(TransformKeyframe(timeMs = 0L, x = 0.5f, y = 0.5f, scale = 0.45f)),
      linkKeyframes = listOf(
        LinkKeyframe(
          timeMs = 0L,
          parentId = "kid_1",
          attachBone = AttachBone.HAND_R,
          offsetScale = 0.50f,
        ),
      ),
    )
    val proj = StudioProject(durationMs = 2000L, elements = listOf(smallChar, linkedProp))
    val resolved = TimelineAndCameraMath.resolveStageAtTime(proj, 500L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }
    val evalImg = resolved.first { it.element.id == "img_1" }
    // Parent scale 1.0 * heightFactor 0.60 * link offsetScale 0.50 = 0.30
    assertEquals(0.30f, evalImg.worldScale, 0.005f)
  }

  @Test
  fun testIdleCharacterIsCompletelyStillWithoutSubtleSway() {
    val idleChar = StageElement(
      id = "idle_hero",
      name = "Idle Hero",
      type = StageElementType.CHARACTER,
      actionKeyframes = listOf(ActionKeyframe(timeMs = 0L, action = CharacterAction.IDLE)),
      transformKeyframes = listOf(TransformKeyframe(timeMs = 0L, x = 0.5f, y = 0.78f, scale = 1.0f)),
    )
    val times = listOf(0L, 500L, 1200L, 2500L)
    listOf(false, true).forEach { isFront ->
      val viewLabel = if (isFront) "FRONT" else "3/4"
      val proj = StudioProject(
        durationMs = 4000L,
        elements = listOf(idleChar.copy(rigStyle = CharacterRigStyle(isFrontView = isFront))),
      )
      val baseRig = TimelineAndCameraMath.resolveStageAtTime(proj, times.first(), 1280f, 720f) { _, _ ->
        MouthShape.CLOSED to 0f
      }.first().evaluatedRig!!
      assertEquals("Idle secondaryPhaseRad must be 0 in $viewLabel", 0f, baseRig.secondaryPhaseRad, 0.0001f)
      times.drop(1).forEach { t ->
        val rig = TimelineAndCameraMath.resolveStageAtTime(proj, t, 1280f, 720f) { _, _ ->
          MouthShape.CLOSED to 0f
        }.first().evaluatedRig!!
        assertEquals("Idle secondaryPhaseRad must stay 0 at t=$t ($viewLabel)", 0f, rig.secondaryPhaseRad, 0.0001f)
        baseRig.bones.forEach { (boneId, baseBone) ->
          val curBone = rig.bones[boneId]!!
          assertEquals("Bone $boneId startX drifted at t=$t ($viewLabel)", baseBone.startX, curBone.startX, 0.001f)
          assertEquals("Bone $boneId startY drifted at t=$t ($viewLabel)", baseBone.startY, curBone.startY, 0.001f)
          assertEquals("Bone $boneId endX drifted at t=$t ($viewLabel)", baseBone.endX, curBone.endX, 0.001f)
          assertEquals("Bone $boneId endY drifted at t=$t ($viewLabel)", baseBone.endY, curBone.endY, 0.001f)
        }
      }
    }

    // Sanity check: WALK still animates normally
    val walkA = ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.WALK, 0L)
    val walkB = ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.WALK, 350L)
    assertTrue("WALK must still animate between frames", abs(walkA.upperLegRDeg - walkB.upperLegRDeg) > 2f)
  }

  @Test
  fun testLinkedPropOffsetMovesWorldPosition() {
    val parentChar = StageElement(
      id = "p1",
      name = "Parent",
      type = StageElementType.CHARACTER,
      transformKeyframes = listOf(TransformKeyframe(timeMs = 0L, x = 0.5f, y = 0.78f, scale = 1.0f)),
    )
    fun resolveWithOffset(bone: AttachBone, ox: Float, oy: Float) =
      TimelineAndCameraMath.resolveStageAtTime(
        StudioProject(
          durationMs = 2000L,
          elements = listOf(
            parentChar,
            StageElement(
              id = "prop_1",
              name = "Prop",
              type = StageElementType.PROP_VEHICLE,
              linkKeyframes = listOf(
                LinkKeyframe(timeMs = 0L, parentId = "p1", attachBone = bone, offsetX = ox, offsetY = oy),
              ),
            ),
          ),
        ),
        400L, 1280f, 720f,
      ) { _, _ -> MouthShape.CLOSED to 0f }.first { it.element.id == "prop_1" }
    val base = resolveWithOffset(AttachBone.TORSO, 0f, 0f)
    val moved = resolveWithOffset(AttachBone.TORSO, 0.25f, -0.20f)
    val dist = kotlin.math.hypot(moved.worldX - base.worldX, moved.worldY - base.worldY)
    val expected = kotlin.math.hypot(0.25f * 720f, -0.20f * 720f)
    assertEquals("Linked prop TORSO displacement should match exact stage offset", expected, dist, 1.5f)
    assertTrue("Linked prop X must move right when offsetX increases", moved.worldX > base.worldX + 120f)
    assertTrue("Linked prop Y must move up when offsetY decreases", moved.worldY < base.worldY - 100f)
  }

  @Test
  fun testTribeCharacterPresetsExistEmptyHandsAndRoundTrip() {
    val tribePresets = CharacterPresetCatalog.presets.filter { it.category == CharacterCategory.PRIMITIVE_TRIBE }
    assertEquals("Expected 4 primitive tribe characters", 4, tribePresets.size)
    val ids = tribePresets.map { it.id }.toSet()
    assertEquals(setOf("tribe_spiky", "tribe_grey", "tribe_shaggy", "tribe_kid"), ids)
    tribePresets.forEach { preset ->
      assertEquals(CharacterArtStyle.TRIBE_STICK, preset.style.artStyle)
      assertEquals(CharacterOutfit.TRIBE_FUR_PELT, preset.style.outfit)
      assertEquals("Tribe character ${preset.id} must have empty hands", HandHeldProp.NONE, preset.style.handProp)
      assertEquals(HandHeldProp.NONE, preset.style.resolvedHandProp())
      assertFalse(preset.style.hasWalkingStick)
    }
    assertEquals(BodyBuild.KID, CharacterPresetCatalog.byId("tribe_kid").style.bodyBuild)
    assertEquals(0xFF9B9EA2, CharacterPresetCatalog.byId("tribe_grey").style.hairColorHex)

    val proj = StudioProject(
      id = "tribe_proj",
      elements = tribePresets.mapIndexed { idx, p ->
        StageElement(id = "el_$idx", name = p.name, type = StageElementType.CHARACTER, rigStyle = p.style)
      },
    )
    val restored = LocalProjectRepository.deserializeProjectFromString(LocalProjectRepository.serializeProjectToString(proj))
    assertEquals(4, restored.elements.size)
    restored.elements.forEachIndexed { idx, el ->
      assertEquals(CharacterArtStyle.TRIBE_STICK, el.rigStyle.artStyle)
      assertEquals(CharacterOutfit.TRIBE_FUR_PELT, el.rigStyle.outfit)
      assertEquals(tribePresets[idx].style.hairStyle, el.rigStyle.hairStyle)
      assertEquals(HandHeldProp.NONE, el.rigStyle.resolvedHandProp())
    }
  }

  @Test
  fun testSideViewIdleArmsBendForward() {
    val idlePose = ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.IDLE, 0L, isFrontView = false)
    assertTrue("3/4 IDLE upperArmRDeg must bend forward (>0)", idlePose.upperArmRDeg > 0f)
    assertTrue("3/4 IDLE lowerArmRDeg must bend forward (>0)", idlePose.lowerArmRDeg > 0f)
    assertEquals(10f, idlePose.upperArmRDeg, 0.001f)
    assertEquals(8f, idlePose.lowerArmRDeg, 0.001f)

    val blendedPose = ChromaToonsRigEngine.evaluateUpperBodyPose(
      action = UpperBodyAction.IDLE_REST,
      elapsedMs = 0L,
      speakingEnergy = 0f,
      isFrontView = false,
    )
    assertTrue("UpperBody IDLE_REST right arm must bend forward", blendedPose.upperArmRDeg > 0f && blendedPose.lowerArmRDeg > 0f)

    val rig = ChromaToonsRigEngine.computeWorldSkeleton(
      pose = idlePose,
      anchorX = 640f,
      anchorY = 600f,
      charHeightPx = 300f,
      rootRotationDeg = 0f,
      flipX = false,
      flipY = false,
      expression = FacialExpression.IDLE,
      mouthShape = MouthShape.CLOSED,
      isBlinking = false,
      isFrontView = false,
      enableSecondarySway = false,
    )
    val shR = rig.bones[BoneId.UPPER_ARM_R]!!
    val hnR = rig.bones[BoneId.HAND_R]!!
    assertTrue("Right hand must sit in front of shoulder in 3/4 IDLE (${hnR.endX} vs ${shR.startX})", hnR.endX > shR.startX)
  }

  @Test
  fun testTribeFurTunicShouldersCoverFrontViewArms() {
    listOf("tribe_spiky", "tribe_kid").forEach { id ->
      val style = CharacterPresetCatalog.byId(id).style
      val h = 320f
      val rig = ChromaToonsRigEngine.computeWorldSkeleton(
        pose = ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.IDLE, 0L, isFrontView = true),
        anchorX = 640f,
        anchorY = 600f,
        charHeightPx = h,
        rootRotationDeg = 0f,
        flipX = false,
        flipY = false,
        expression = FacialExpression.IDLE,
        mouthShape = MouthShape.CLOSED,
        isBlinking = false,
        bodyBuild = style.bodyBuild,
        isFrontView = true,
        widthFactor = style.widthFactor,
        enableSecondarySway = false,
      )
      val torso = rig.bones[BoneId.TORSO]!!
      val lSh = rig.bones[BoneId.UPPER_ARM_L]!!
      val rSh = rig.bones[BoneId.UPPER_ARM_R]!!
      val shoulderHalfSpan = maxOf(abs(lSh.startX - torso.endX), abs(rSh.startX - torso.endX))
      val isKid = style.bodyBuild == BodyBuild.KID
      val tunicShoulderHalf = (if (isKid) 0.114f else 0.130f) * h * style.bodyBuild.torsoScaleX.coerceAtLeast(0.75f)
      assertTrue(
        "$id front tunic shoulder ($tunicShoulderHalf) must cover arm root ($shoulderHalfSpan)",
        tunicShoulderHalf >= shoulderHalfSpan,
      )
    }
  }

  @Test
  fun testChibiParkPresets4Men4WomenAndRoundTrip() {
    val park = CharacterPresetCatalog.presets.filter { it.category == CharacterCategory.CHIBI_PARK }
    assertEquals("Expected 8 Chibi Park characters (4 men + 4 women)", 8, park.size)
    val expectedIds = setOf(
      "park_aarav", "park_kabir", "park_rohan", "park_vikram",
      "park_meera", "park_ananya", "park_kavya", "park_priya",
    )
    assertEquals(expectedIds, park.map { it.id }.toSet())
    park.forEach { preset ->
      assertEquals(CharacterArtStyle.CHIBI_PARK, preset.style.artStyle)
      assertEquals(BodyBuild.TINY_CHIBI, preset.style.bodyBuild)
      assertTrue(preset.style.hasCheekBlush)
    }
    val coolGuy = CharacterPresetCatalog.byId("park_aarav").style
    assertEquals(HairStyle.PARK_CURTAIN_SWEEP, coolGuy.hairStyle)
    assertEquals(CharacterOutfit.PARK_PLAID_OPEN, coolGuy.outfit)
    assertTrue(coolGuy.hasSunglasses && coolGuy.hasNeckChain && coolGuy.hasBeard)

    val pinkGirl = CharacterPresetCatalog.byId("park_meera").style
    assertEquals(HairStyle.PARK_LONG_SIDE_SWEEP, pinkGirl.hairStyle)
    assertEquals(CharacterOutfit.PARK_SASH_DRESS, pinkGirl.outfit)
    assertTrue(pinkGirl.hasDressRibbon)

    val proj = StudioProject(
      id = "park_proj",
      elements = park.mapIndexed { idx, p ->
        StageElement(id = "pk_$idx", name = p.name, type = StageElementType.CHARACTER, rigStyle = p.style)
      },
    )
    val restored = LocalProjectRepository.deserializeProjectFromString(LocalProjectRepository.serializeProjectToString(proj))
    assertEquals(8, restored.elements.size)
    assertEquals(CharacterArtStyle.CHIBI_PARK, restored.elements.first().rigStyle.artStyle)
    assertEquals(HairStyle.PARK_LONG_SIDE_SWEEP, restored.elements[4].rigStyle.hairStyle)
  }

  @Test
  fun testCustomCharacterPartsMirrorAndProjectRoundTrip() {
    assertEquals(BoneId.HEAD, SpriteSlot.HAIR.boneId)
    assertTrue(SpriteSlot.HAIR.isUpwardBone())
    assertEquals(SpriteSlot.UPPER_ARM_R, SpriteSlot.UPPER_ARM_L.oppositeSide())
    assertEquals(SpriteSlot.FOOT_L, SpriteSlot.FOOT_R.oppositeSide())

    val leftArm = CustomPartAttachment(
      slot = SpriteSlot.UPPER_ARM_L,
      imagePath = "/tmp/fake_arm.png",
      scale = 1.25f,
      rotationDeg = 18f,
      offsetXNorm = -0.15f,
      offsetYNorm = 0.05f,
      pivotX = 0.30f,
      pivotY = 0.15f,
      flipH = false,
      layerOffset = -1,
    )
    val mirroredRight = leftArm.mirroredFor(SpriteSlot.UPPER_ARM_R)
    assertEquals(SpriteSlot.UPPER_ARM_R, mirroredRight.slot)
    assertEquals(-18f, mirroredRight.rotationDeg, 0.001f)
    assertEquals(0.15f, mirroredRight.offsetXNorm, 0.001f)
    assertEquals(0.70f, mirroredRight.pivotX, 0.001f)
    assertTrue(mirroredRight.flipH)
    assertEquals("/tmp/fake_arm.png", mirroredRight.imagePath)

    val template = CustomCharacterTemplate(
      id = "tpl_hero",
      name = "Hero Custom",
      roleTag = "Lead",
      baseTemplateId = null, // Blank PNG-only rig
      parts = listOf(
        CustomPartAttachment(slot = SpriteSlot.HAIR, imagePath = "/tmp/hair.png", layerOffset = -1),
        CustomPartAttachment(slot = SpriteSlot.HEAD, imagePath = "/tmp/head.png", scale = 1.1f),
        leftArm,
        mirroredRight,
      ),
      defaultFrontView = true,
    )
    val rigStyle = template.toRigStyle()
    assertTrue(rigStyle.hasCustomPartOverrides())
    assertTrue(rigStyle.customHideUnassignedBase)
    assertEquals("tpl_hero", rigStyle.customCharacterId)
    assertEquals(4, rigStyle.customParts.size)

    val proj = StudioProject(
      id = "custom_rig_proj",
      elements = listOf(
        StageElement(
          id = "c1",
          name = template.name,
          type = StageElementType.CHARACTER,
          rigStyle = rigStyle,
        ),
      ),
    )
    val restoredStyle = LocalProjectRepository.deserializeProjectFromString(
      LocalProjectRepository.serializeProjectToString(proj),
    ).elements.first().rigStyle
    assertEquals("tpl_hero", restoredStyle.customCharacterId)
    assertTrue(restoredStyle.customHideUnassignedBase)
    assertEquals(4, restoredStyle.customParts.size)
    assertEquals(SpriteSlot.HAIR, restoredStyle.customParts.first().slot)
    assertEquals(-1, restoredStyle.customParts.first().layerOffset)
    assertEquals(1.1f, restoredStyle.customParts[1].scale, 0.001f)
  }

  @Test
  fun testTalkingExpressionSyntheticLipsBlinkAndSlowControlledHands() {
    // 1. Verify Add rename preserved enum identity
    assertEquals("Add", BottomMenuCategory.CREATE.label)

    // 2. Verify Talking action cycle slowed to 1600ms and calm arm amplitude
    assertEquals(1600L, CharacterAction.TALKING.cycleMs)
    val armSamples = (0..1600 step 100).map { t ->
      ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.TALKING, t.toLong(), speakingEnergy = 0.8f)
    }
    val maxArmR = armSamples.maxOf { abs(it.upperArmRDeg) }
    val minArmR = armSamples.minOf { abs(it.upperArmRDeg) }
    assertTrue("Talking hands should animate gently without extreme swings (max=$maxArmR, min=$minArmR)", (maxArmR - minArmR) in 2f..36f)

    // 3. Synthetic lip-sync cycles across distinct mouth shapes without audio
    val shapes = (0..1200 step 170).map { TimelineAndCameraMath.evaluateSyntheticTalkingMouth(it.toLong()) }.toSet()
    assertTrue("Synthetic talking mouth should produce multiple distinct shapes, got $shapes", shapes.size >= 3)

    // 4. Face -> Talking runs lips and periodic eye blinking even with silent audio sampler
    val el = StageElement(
      id = "speaker",
      name = "Speaker",
      type = StageElementType.CHARACTER,
      expressionKeyframes = listOf(ExpressionKeyframe(timeMs = 0L, expression = FacialExpression.TALKING)),
    )
    val proj = StudioProject(elements = listOf(el))
    val evaluatedMouths = (0L..1200L step 170L).map { t ->
      val st = TimelineAndCameraMath.resolveStageAtTime(proj, t, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }
      st.first { it.element.id == "speaker" }.evaluatedRig!!.mouthShape
    }.toSet()
    assertTrue("Manual FacialExpression.TALKING must move lips without audio, got $evaluatedMouths", evaluatedMouths.any { it != MouthShape.CLOSED })

    val blinkSamples = (0L..2400L step 80L).map { t ->
      TimelineAndCameraMath.resolveStageAtTime(proj, t, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }
        .first { it.element.id == "speaker" }.evaluatedRig!!.isBlinking
    }
    assertTrue("Talking should blink naturally at least once in a 2.4s window", blinkSamples.any { it })
    assertTrue("Talking eyes should stay open between blinks", blinkSamples.any { !it })
  }

  @Test
  fun testTribeAndChibiParkPresetsUntouched() {
    assertEquals(4, CharacterPresetCatalog.presets.count { it.category == CharacterCategory.PRIMITIVE_TRIBE })
    assertEquals(8, CharacterPresetCatalog.presets.count { it.category == CharacterCategory.CHIBI_PARK })
  }

  @Test
  fun testPerKeyframeFlipXAndSerializationRoundTrip() {
    val walker = StageElement(
      id = "walker_flip",
      name = "Walker",
      type = StageElementType.CHARACTER,
      startMs = 0L,
      endMs = 6000L,
      flipX = false,
      actionKeyframes = listOf(ActionKeyframe(timeMs = 0L, action = CharacterAction.WALK, phaseOffsetMs = 150L)),
      transformKeyframes = listOf(
        TransformKeyframe(timeMs = 0L, x = 0.2f, y = 0.78f, flipX = false),
        TransformKeyframe(timeMs = 2000L, x = 0.8f, y = 0.78f, flipX = true),
        TransformKeyframe(timeMs = 4000L, x = 0.3f, y = 0.78f, flipX = null),
        TransformKeyframe(timeMs = 5000L, x = 0.6f, y = 0.78f, flipX = false),
      ),
    )
    val proj = StudioProject(durationMs = 6000L, elements = listOf(walker))

    val s0 = TimelineAndCameraMath.resolveStageAtTime(proj, 500L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }.first()
    val s1 = TimelineAndCameraMath.resolveStageAtTime(proj, 2500L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }.first()
    val s2 = TimelineAndCameraMath.resolveStageAtTime(proj, 4200L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }.first()
    val s3 = TimelineAndCameraMath.resolveStageAtTime(proj, 5200L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }.first()

    assertFalse("0..1999ms should face right (flipX=false)", s0.flipX)
    assertFalse("rig.flipX should match s0", s0.evaluatedRig!!.flipX)
    assertTrue("2000..3999ms should flip left (flipX=true)", s1.flipX)
    assertTrue("rig.flipX should match s1", s1.evaluatedRig!!.flipX)
    assertTrue("null flipX at 4000ms should hold previous true", s2.flipX)
    assertFalse("5000ms should flip back right (flipX=false)", s3.flipX)

    // Confirm walk cycle actually moves legs on early keyframes (no stiff sliding)
    val earlyA = TimelineAndCameraMath.resolveStageAtTime(proj, 200L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }.first()
    val earlyB = TimelineAndCameraMath.resolveStageAtTime(proj, 600L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }.first()
    assertNotEquals("Legs must swing on early keyframes when WALK starts at startMs", earlyA.basePose!!.upperLegLDeg, earlyB.basePose!!.upperLegLDeg, 5f)

    // Confirm JSON serialization preserves explicit true/false/null per keyframe
    val json = LocalProjectRepository.serializeProjectToString(proj)
    val restored = LocalProjectRepository.deserializeProjectFromString(json)
    val rTfs = restored.elements.first().transformKeyframes.sortedBy { it.timeMs }
    assertEquals(false, rTfs[0].flipX)
    assertEquals(true, rTfs[1].flipX)
    assertNull(rTfs[2].flipX)
    assertEquals(false, rTfs[3].flipX)

    // Backward compatibility: legacy element with all-null flipX falls back to el.flipX
    val legacy = walker.copy(
      flipX = true,
      transformKeyframes = listOf(
        TransformKeyframe(timeMs = 0L, x = 0.2f, y = 0.78f, flipX = null),
        TransformKeyframe(timeMs = 2000L, x = 0.8f, y = 0.78f, flipX = null),
      ),
    )
    assertTrue(TimelineAndCameraMath.evaluateFlipX(legacy.transformKeyframes, 1000L, legacy.flipX))
  }

  @Test
  fun testBoneYOffsetsAndCustomBonesPersistenceAndHighZoom() {
    val pose = ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.IDLE, 0L)
    val baseRig = ChromaToonsRigEngine.computeWorldSkeleton(
      pose = pose,
      anchorX = 500f,
      anchorY = 600f,
      charHeightPx = 400f,
      rootRotationDeg = 0f,
      flipX = false,
      flipY = false,
      expression = FacialExpression.IDLE,
      mouthShape = MouthShape.CLOSED,
      isBlinking = false,
    )
    val shiftedRig = ChromaToonsRigEngine.computeWorldSkeleton(
      pose = pose,
      anchorX = 500f,
      anchorY = 600f,
      charHeightPx = 400f,
      rootRotationDeg = 0f,
      flipX = false,
      flipY = false,
      expression = FacialExpression.IDLE,
      mouthShape = MouthShape.CLOSED,
      isBlinking = false,
      boneXOffsets = mapOf(BoneId.HEAD to 0.05f),
      boneYOffsets = mapOf(BoneId.HEAD to -0.10f),
    )
    assertEquals(baseRig.bones[BoneId.HEAD]!!.startX + 20f, shiftedRig.bones[BoneId.HEAD]!!.startX, 0.5f)
    assertEquals(baseRig.bones[BoneId.HEAD]!!.startY - 40f, shiftedRig.bones[BoneId.HEAD]!!.startY, 0.5f)

    // CustomCharacterTemplate propagates customBones, bone X/Y offsets, and >3.5x zoomed part scale
    val tail = com.example.studio.model.CustomBoneAttachment(
      id = "bone_tail_1",
      name = "Tail",
      parentBone = BoneId.TORSO,
      offsetXNorm = -0.18f,
      offsetYNorm = 0.06f,
      lengthNorm = 0.28f,
      angleDeg = -35f,
      scale = 4.5f,
      layerOffset = -1,
    )
    val tpl = CustomCharacterTemplate(
      name = "Dragon Hero",
      parts = listOf(CustomPartAttachment(slot = SpriteSlot.HEAD, scale = 10.0f)),
      boneXOffsets = mapOf(BoneId.NECK to 0.03f),
      boneYOffsets = mapOf(BoneId.HEAD to -0.04f),
      customBones = listOf(tail),
    )
    val style = tpl.toRigStyle()
    assertEquals(10.0f, style.customParts.first().scale, 0.001f)
    assertEquals(0.03f, style.customBoneXOffsets[BoneId.NECK]!!, 0.001f)
    assertEquals(-0.04f, style.customBoneYOffsets[BoneId.HEAD]!!, 0.001f)
    assertEquals(1, style.customBones.size)
    assertEquals("Tail", style.customBones.first().name)

    // StageElement + LocalProjectRepository JSON round-trip
    val el = StageElement(
      id = "custom_1",
      name = "Dragon Hero",
      type = StageElementType.CHARACTER,
      boneXOffsets = mapOf(BoneId.HAND_R to 0.06f),
      boneYOffsets = mapOf(BoneId.HAND_R to -0.08f),
      rigStyle = style,
    )
    val proj = StudioProject(durationMs = 6000L, elements = listOf(el))
    val json = LocalProjectRepository.serializeProjectToString(proj)
    val restored = LocalProjectRepository.deserializeProjectFromString(json).elements.first()
    assertEquals(0.06f, restored.boneXOffsets[BoneId.HAND_R]!!, 0.001f)
    assertEquals(-0.08f, restored.boneYOffsets[BoneId.HAND_R]!!, 0.001f)
    assertEquals(0.03f, restored.rigStyle.customBoneXOffsets[BoneId.NECK]!!, 0.001f)
    assertEquals(-0.04f, restored.rigStyle.customBoneYOffsets[BoneId.HEAD]!!, 0.001f)
    assertEquals("Tail", restored.rigStyle.customBones.first().name)
    assertEquals(4.5f, restored.rigStyle.customBones.first().scale, 0.001f)

    // Verify TimelineAndCameraMath merges template offsets + stage nudges
    val resolved = TimelineAndCameraMath.resolveStageAtTime(
      project = proj.copy(elements = listOf(el.copy(boneYOffsets = mapOf(BoneId.HEAD to -0.02f)))),
      timeMs = 0L,
      stageWidthPx = 1280f,
      stageHeightPx = 720f,
    ) { _, _ -> MouthShape.CLOSED to 0f }.first()
    val noOffsetRig = ChromaToonsRigEngine.computeWorldSkeleton(
      pose = resolved.basePose!!,
      anchorX = resolved.worldX,
      anchorY = resolved.worldY,
      charHeightPx = 720f * 0.46f * resolved.worldScale * resolved.element.rigStyle.heightFactor,
      rootRotationDeg = resolved.worldRotationDeg,
      flipX = resolved.flipX,
      flipY = resolved.element.flipY,
      expression = FacialExpression.IDLE,
      mouthShape = MouthShape.CLOSED,
      isBlinking = false,
      bodyForm = resolved.element.rigStyle.bodyForm,
      creatureSpecies = resolved.element.rigStyle.creatureSpecies,
      bodyBuild = resolved.element.rigStyle.bodyBuild,
      timeMs = 0L,
      isFrontView = resolved.element.rigStyle.isFrontView,
      widthFactor = resolved.element.rigStyle.widthFactor,
      enableSecondarySway = false,
    )
    assertTrue(
      "Merged HEAD Y offset (-0.04 + -0.02) must move head upward",
      resolved.evaluatedRig!!.bones[BoneId.HEAD]!!.startY < noOffsetRig.bones[BoneId.HEAD]!!.startY - 10f,
    )
  }

  @Test
  fun testJoinedDhotiDualLegMeshAndPersistence() {
    val standPose = ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.IDLE, 0L, isFrontView = true)
    val stepLeftPose = standPose.copy(upperLegLDeg = -35f, lowerLegLDeg = 20f, upperLegRDeg = 0f, lowerLegRDeg = 0f)

    val standRig = ChromaToonsRigEngine.computeWorldSkeleton(
      pose = standPose,
      anchorX = 500f, anchorY = 700f, charHeightPx = 400f,
      rootRotationDeg = 0f, flipX = false, flipY = false,
      expression = FacialExpression.IDLE, mouthShape = MouthShape.CLOSED, isBlinking = false,
      isFrontView = true,
    )
    val stepRig = ChromaToonsRigEngine.computeWorldSkeleton(
      pose = stepLeftPose,
      anchorX = 500f, anchorY = 700f, charHeightPx = 400f,
      rootRotationDeg = 0f, flipX = false, flipY = false,
      expression = FacialExpression.IDLE, mouthShape = MouthShape.CLOSED, isBlinking = false,
      isFrontView = true,
    )

    val dhotiPart = CustomPartAttachment(
      slot = SpriteSlot.DHOTI_LEGS,
      imagePath = "/fake/dhoti.png",
      visible = true,
      scale = 1.0f,
    )
    val vStand = com.example.studio.rig.SkinnedMeshRenderer.computeDhotiMeshVertices(standRig, dhotiPart, 0.85f, 400f)!!
    val vStep = com.example.studio.rig.SkinnedMeshRenderer.computeDhotiMeshVertices(stepRig, dhotiPart, 0.85f, 400f)!!
    assertEquals(15 * 15 * 2, vStand.size)
    assertTrue(vStep.all { it.isFinite() })

    val stride = 15 * 2
    // Top row (waist center, r=0, c=7) must stay tightly pinned to pelvis
    val waistIdx = 7 * 2
    assertEquals(vStand[waistIdx], vStep[waistIdx], 2.0f)
    assertEquals(vStand[waistIdx + 1], vStep[waistIdx + 1], 2.0f)

    // Bottom row (r=14): left edge moves much more than right edge when only Left Leg steps
    val botLeftIdx = 14 * stride + 1 * 2
    val botMidIdx = 14 * stride + 7 * 2
    val botRightIdx = 14 * stride + 13 * 2
    val moveL = kotlin.math.hypot(vStep[botLeftIdx] - vStand[botLeftIdx], vStep[botLeftIdx + 1] - vStand[botLeftIdx + 1])
    val moveMid = kotlin.math.hypot(vStep[botMidIdx] - vStand[botMidIdx], vStep[botMidIdx + 1] - vStand[botMidIdx + 1])
    val moveR = kotlin.math.hypot(vStep[botRightIdx] - vStand[botRightIdx], vStep[botRightIdx + 1] - vStand[botRightIdx + 1])
    assertTrue("Left leg side of dhoti should move significantly ($moveL)", moveL > 30f)
    assertTrue("Right leg side should stay mostly anchored ($moveR vs $moveL)", moveR < moveL * 0.25f)
    assertTrue("Middle dhoti cloth should smoothly blend between both legs ($moveMid)", moveMid > moveR && moveMid < moveL)

    // Persist DHOTI_LEGS cleanly in project JSON
    val proj = StudioProject(
      elements = listOf(
        StageElement(
          id = "dhoti_char",
          name = "Dhoti Man",
          type = StageElementType.CHARACTER,
          rigStyle = CharacterRigStyle(customParts = listOf(dhotiPart)),
        ),
      ),
    )
    val restored = LocalProjectRepository.deserializeProjectFromString(LocalProjectRepository.serializeProjectToString(proj))
    assertEquals(SpriteSlot.DHOTI_LEGS, restored.elements.first().rigStyle.customParts.first().slot)
  }

  @Test
  fun testFullLimbJoinedArmsAndSeatedPalthiSupport() {
    val idlePose = ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.IDLE, 0L, isFrontView = true)
    val bentArmPose = idlePose.copy(upperArmLDeg = 15f, lowerArmLDeg = -75f, handLDeg = -10f)
    val wavePose = idlePose.copy(
      upperArmLDeg = 70f, lowerArmLDeg = -40f, handLDeg = 0f,
      upperArmRDeg = 0f, lowerArmRDeg = 0f, handRDeg = 0f,
    )

    val idleRig = ChromaToonsRigEngine.computeWorldSkeleton(
      pose = idlePose,
      anchorX = 500f, anchorY = 700f, charHeightPx = 400f,
      rootRotationDeg = 0f, flipX = false, flipY = false,
      expression = FacialExpression.IDLE, mouthShape = MouthShape.CLOSED, isBlinking = false,
      isFrontView = true,
    )
    val bentArmRig = ChromaToonsRigEngine.computeWorldSkeleton(
      pose = bentArmPose,
      anchorX = 500f, anchorY = 700f, charHeightPx = 400f,
      rootRotationDeg = 0f, flipX = false, flipY = false,
      expression = FacialExpression.IDLE, mouthShape = MouthShape.CLOSED, isBlinking = false,
      isFrontView = true,
    )
    val waveRig = ChromaToonsRigEngine.computeWorldSkeleton(
      pose = wavePose,
      anchorX = 500f, anchorY = 700f, charHeightPx = 400f,
      rootRotationDeg = 0f, flipX = false, flipY = false,
      expression = FacialExpression.IDLE, mouthShape = MouthShape.CLOSED, isBlinking = false,
      isFrontView = true,
    )

    // 1. 3-Bone Full Arm Mesh (8x16 grid -> 9 * 17 * 2 = 306 floats)
    val fullArmL = CustomPartAttachment(slot = SpriteSlot.FULL_ARM_L, imagePath = "/fake/full_arm_l.png", visible = true)
    val vIdleArm = com.example.studio.rig.SkinnedMeshRenderer.computeThreeBoneLimbMeshVertices(
      idleRig, fullArmL, 0.35f, 400f,
      BoneId.UPPER_ARM_L, BoneId.LOWER_ARM_L, BoneId.HAND_L,
    )!!
    val vBentArm = com.example.studio.rig.SkinnedMeshRenderer.computeThreeBoneLimbMeshVertices(
      bentArmRig, fullArmL, 0.35f, 400f,
      BoneId.UPPER_ARM_L, BoneId.LOWER_ARM_L, BoneId.HAND_L,
    )!!
    assertEquals(9 * 17 * 2, vIdleArm.size)
    assertTrue(vBentArm.all { it.isFinite() })
    val limbStride = 9 * 2
    val wristIdleIdx = 16 * limbStride + 4 * 2
    val moveHand = kotlin.math.hypot(vBentArm[wristIdleIdx] - vIdleArm[wristIdleIdx], vBentArm[wristIdleIdx + 1] - vIdleArm[wristIdleIdx + 1])
    assertTrue("Full arm tip must swing smoothly when elbow bends ($moveHand)", moveHand > 25f)

    // 2. Joined Both-Arms / Shawl Mesh (14x14 grid -> 15 * 15 * 2 = 450 floats)
    val joinedArms = CustomPartAttachment(slot = SpriteSlot.JOINED_ARMS, imagePath = "/fake/shawl_arms.png", visible = true)
    val vIdleArms = com.example.studio.rig.SkinnedMeshRenderer.computeJoinedArmsMeshVertices(idleRig, joinedArms, 1.35f, 400f)!!
    val vWaveArms = com.example.studio.rig.SkinnedMeshRenderer.computeJoinedArmsMeshVertices(waveRig, joinedArms, 1.35f, 400f)!!
    assertEquals(15 * 15 * 2, vIdleArms.size)
    assertTrue(vWaveArms.all { it.isFinite() })
    val armStride = 15 * 2
    val centerTopIdx = 0 * armStride + 7 * 2
    val botArmLIdx = 14 * armStride + 1 * 2
    val botArmRIdx = 14 * armStride + 13 * 2
    assertEquals(vIdleArms[centerTopIdx], vWaveArms[centerTopIdx], 1.5f)
    assertEquals(vIdleArms[centerTopIdx + 1], vWaveArms[centerTopIdx + 1], 1.5f)
    val moveArmL = kotlin.math.hypot(vWaveArms[botArmLIdx] - vIdleArms[botArmLIdx], vWaveArms[botArmLIdx + 1] - vIdleArms[botArmLIdx + 1])
    val moveArmR = kotlin.math.hypot(vWaveArms[botArmRIdx] - vIdleArms[botArmRIdx], vWaveArms[botArmRIdx + 1] - vIdleArms[botArmRIdx + 1])
    assertTrue("Left sleeve should move significantly when waving left arm ($moveArmL)", moveArmL > 30f)
    assertTrue("Right sleeve should stay anchored relative to left ($moveArmR vs $moveArmL)", moveArmR < moveArmL * 0.25f)

    // 3. Refined Palthi Pose + Seated Dhoti gentle sway + JSON round-trip
    val palthiPose = ChromaToonsRigEngine.evaluateDualBodyPose(
      fullAction = CharacterAction.IDLE,
      fullElapsedMs = 0L,
      upperAction = UpperBodyAction.EAT_FOOD,
      upperElapsedMs = 200L,
      lowerAction = LowerBodyAction.SIT_PALTHI,
      lowerElapsedMs = 0L,
      isFrontView = true,
    )
    assertTrue("Palthi pose must splay left thigh wide (${palthiPose.upperLegLDeg})", palthiPose.upperLegLDeg < -75f)
    assertTrue("Palthi pose must splay right thigh wide (${palthiPose.upperLegRDeg})", palthiPose.upperLegRDeg > 75f)
    assertTrue("Palthi pose must lower pelvis (${palthiPose.hipOffsetY})", palthiPose.hipOffsetY > 0.25f)

    val palthiRig = ChromaToonsRigEngine.computeWorldSkeleton(
      pose = palthiPose,
      anchorX = 500f, anchorY = 700f, charHeightPx = 400f,
      rootRotationDeg = 0f, flipX = false, flipY = false,
      expression = FacialExpression.HAPPY, mouthShape = MouthShape.SMALL_OPEN, isBlinking = false,
      isFrontView = true,
      isSeatedPalthi = true,
    )
    assertTrue(palthiRig.isSeatedPalthi)
    val seatedDhoti = CustomPartAttachment(slot = SpriteSlot.DHOTI_LEGS_SEATED, imagePath = "/fake/palthi.png", visible = true)
    val vSeated = com.example.studio.rig.SkinnedMeshRenderer.computeDhotiMeshVertices(
      palthiRig, seatedDhoti, 1.35f, 400f, gentleSeatedSway = true,
    )!!
    assertEquals(15 * 15 * 2, vSeated.size)
    assertTrue(vSeated.all { it.isFinite() })

    val proj = StudioProject(
      elements = listOf(
        StageElement(
          id = "palthi_char",
          name = "Village Man",
          type = StageElementType.CHARACTER,
          rigStyle = CharacterRigStyle(
            customParts = listOf(
              fullArmL,
              CustomPartAttachment(slot = SpriteSlot.FULL_LEG_R, imagePath = "/fake/full_leg_r.png"),
              joinedArms,
              seatedDhoti,
            ),
          ),
        ),
      ),
    )
    val restoredProj = LocalProjectRepository.deserializeProjectFromString(LocalProjectRepository.serializeProjectToString(proj))
    val restoredSlots = restoredProj.elements.first().rigStyle.customParts.map { it.slot }.toSet()
    assertTrue(SpriteSlot.FULL_ARM_L in restoredSlots)
    assertTrue(SpriteSlot.FULL_LEG_R in restoredSlots)
    assertTrue(SpriteSlot.JOINED_ARMS in restoredSlots)
    assertTrue(SpriteSlot.DHOTI_LEGS_SEATED in restoredSlots)
  }

  @Test
  fun testFlippedMeshRotationAndCustomRigPersistence() {
    // 1. Verify wrapDeg wraps smoothly across ±180°
    assertEquals(-170f, com.example.studio.rig.CustomRigEngine.wrapDeg(190f), 0.01f)
    assertEquals(170f, com.example.studio.rig.CustomRigEngine.wrapDeg(-190f), 0.01f)
    assertEquals(45f, com.example.studio.rig.CustomRigEngine.wrapDeg(405f), 0.01f)

    // 2. Verify flipped part rotates in the SAME clockwise screen direction as unflipped part
    val idlePose = ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.IDLE, 0L, isFrontView = true)
    val rig = ChromaToonsRigEngine.computeWorldSkeleton(
      pose = idlePose,
      anchorX = 500f, anchorY = 700f, charHeightPx = 400f,
      rootRotationDeg = 0f, flipX = false, flipY = false,
      expression = FacialExpression.IDLE, mouthShape = MouthShape.CLOSED, isBlinking = false,
      isFrontView = true,
    )
    val basePart = CustomPartAttachment(slot = SpriteSlot.DHOTI_LEGS, imagePath = "/fake/d.png", rotationDeg = 0f, flipH = false)
    val rotPart = basePart.copy(rotationDeg = 25f, flipH = false)
    val flipBase = basePart.copy(rotationDeg = 0f, flipH = true)
    val flipRot = basePart.copy(rotationDeg = 25f, flipH = true)
    val vBase = com.example.studio.rig.SkinnedMeshRenderer.computeDhotiMeshVertices(rig, basePart, 1.0f, 400f, gentleSeatedSway = true)!!
    val vRot = com.example.studio.rig.SkinnedMeshRenderer.computeDhotiMeshVertices(rig, rotPart, 1.0f, 400f, gentleSeatedSway = true)!!
    val vFlipBase = com.example.studio.rig.SkinnedMeshRenderer.computeDhotiMeshVertices(rig, flipBase, 1.0f, 400f, gentleSeatedSway = true)!!
    val vFlipRot = com.example.studio.rig.SkinnedMeshRenderer.computeDhotiMeshVertices(rig, flipRot, 1.0f, 400f, gentleSeatedSway = true)!!
    val botMidIdx = 14 * (15 * 2) + 7 * 2
    val dxNormal = vRot[botMidIdx] - vBase[botMidIdx]
    val dxFlipped = vFlipRot[botMidIdx] - vFlipBase[botMidIdx]
    assertTrue("Clockwise +25° must shift bottom center left when unflipped ($dxNormal)", dxNormal < -5f)
    assertTrue("Clockwise +25° must shift bottom center in SAME direction when flipped ($dxFlipped)", dxFlipped < -5f)

    // 3. Verify starter rig definitions & project JSON round-trip
    val humanBones = com.example.studio.rig.CustomRigEngine.defaultHumanRigNodes()
    val animalBones = com.example.studio.rig.CustomRigEngine.defaultAnimalRigNodes()
    val birdBones = com.example.studio.rig.CustomRigEngine.defaultBirdRigNodes()
    assertTrue(humanBones.size >= 15)
    assertTrue(animalBones.size >= 8)
    assertTrue(birdBones.size >= 7)

    val customRigDef = com.example.studio.model.CustomRigDefinition(
      mode = com.example.studio.model.CustomRigMode.FULL_BODY,
      fullBodyImagePath = "/fake/hero_full.png",
      meshCols = 14,
      meshRows = 18,
      bones = humanBones,
    )
    assertTrue(customRigDef.isActive())
    val tpl = CustomCharacterTemplate(
      name = "Hero Rig",
      roleTag = "Custom Rig",
      baseTemplateId = null,
      customRig = customRigDef,
    )
    val proj = StudioProject(
      elements = listOf(
        StageElement(
          id = "rig_el",
          name = tpl.name,
          type = StageElementType.CHARACTER,
          rigStyle = tpl.toRigStyle(),
        ),
      ),
    )
    val restored = LocalProjectRepository.deserializeProjectFromString(LocalProjectRepository.serializeProjectToString(proj))
    val restoredRig = restored.elements.first().rigStyle.customRig!!
    assertEquals(com.example.studio.model.CustomRigMode.FULL_BODY, restoredRig.mode)
    assertEquals("/fake/hero_full.png", restoredRig.fullBodyImagePath)
    assertEquals(humanBones.size, restoredRig.bones.size)
    assertEquals(BoneId.HEAD, restoredRig.bones.first { it.id == "head" }.standardRole)
  }

  @Test
  fun testBoneTranslateRotateAndCustomPropPersistence() {
    val bone = com.example.studio.model.RigBoneNode(
      id = "b_arm",
      name = "Arm",
      startXNorm = 0.40f,
      startYNorm = 0.40f,
      endXNorm = 0.40f,
      endYNorm = 0.60f,
    )
    val origLen = kotlin.math.hypot(bone.endXNorm - bone.startXNorm, bone.endYNorm - bone.startYNorm)

    // Translate moves both start & end together and preserves length
    val moved = com.example.studio.rig.CustomRigEngine.translateBone(bone, 0.12f, -0.05f)
    assertEquals(0.52f, moved.startXNorm, 0.001f)
    assertEquals(0.35f, moved.startYNorm, 0.001f)
    assertEquals(0.52f, moved.endXNorm, 0.001f)
    assertEquals(0.55f, moved.endYNorm, 0.001f)

    // Clamp keeps bone intact inside [0.01, 0.99]
    val clamped = com.example.studio.rig.CustomRigEngine.translateBone(bone, -1.0f, 1.0f)
    assertEquals(0.01f, clamped.startXNorm, 0.001f)
    assertEquals(0.01f, clamped.endXNorm, 0.001f)
    assertEquals(0.99f, clamped.endYNorm, 0.001f)
    assertEquals(origLen, clamped.endYNorm - clamped.startYNorm, 0.001f)

    // Rotate preserves bone length and updates angle accurately
    val startDeg = com.example.studio.rig.CustomRigEngine.boneAngleDeg(bone)
    assertEquals(90f, startDeg, 0.1f)
    val rotated = com.example.studio.rig.CustomRigEngine.rotateBoneBy(bone, -90f)
    assertEquals(bone.startXNorm, rotated.startXNorm, 0.0001f)
    assertEquals(bone.startYNorm, rotated.startYNorm, 0.0001f)
    assertEquals(0f, com.example.studio.rig.CustomRigEngine.boneAngleDeg(rotated), 0.2f)
    val rotLen = kotlin.math.hypot(rotated.endXNorm - rotated.startXNorm, rotated.endYNorm - rotated.startYNorm)
    assertEquals(origLen, rotLen, 0.001f)

    // CustomPropRepository JSON round-trip
    val props = listOf(
      com.example.studio.model.CustomPropTemplate(id = "p1", name = "Matka", imagePath = "/files/custom_props/p1.png", createdAtMs = 12345L),
      com.example.studio.model.CustomPropTemplate(id = "p2", name = "Tree Cutout", imagePath = "/files/custom_props/p2.png", createdAtMs = 67890L),
    )
    val json = com.example.studio.data.CustomPropRepository.serializePropsJson(props)
    val restoredProps = com.example.studio.data.CustomPropRepository.deserializePropsJson(json)
    assertEquals(2, restoredProps.size)
    assertEquals("Matka", restoredProps[0].name)
    assertEquals("/files/custom_props/p2.png", restoredProps[1].imagePath)
  }

  @Test
  fun testBlenderSinglePointConnectedBonesAndKeepOffset() {
    val root = com.example.studio.model.RigBoneNode(
      id = "torso",
      name = "Torso",
      parentId = null,
      startXNorm = 0.50f,
      startYNorm = 0.60f,
      endXNorm = 0.50f,
      endYNorm = 0.40f,
      standardRole = BoneId.TORSO,
      connectedToParent = false,
    )
    val connectedChild = com.example.studio.rig.CustomRigEngine.createConnectedChildBone(
      parent = root,
      id = "head",
      name = "Head",
      lengthNorm = 0.14f,
      swayAmountDeg = 12f,
      swaySpeed = 1.5f,
      connectedToParent = true,
    )
    assertEquals(root.endXNorm, connectedChild.startXNorm, 0.0001f)
    assertEquals(root.endYNorm, connectedChild.startYNorm, 0.0001f)

    val offsetChild = com.example.studio.model.RigBoneNode(
      id = "detached_prop",
      name = "Floating Halo",
      parentId = "torso",
      startXNorm = 0.70f,
      startYNorm = 0.25f,
      endXNorm = 0.70f,
      endYNorm = 0.15f,
      connectedToParent = false,
    )

    val moved = com.example.studio.rig.CustomRigEngine.translateBoneWithConnectedChildren(
      bones = listOf(root, connectedChild, offsetChild),
      boneId = "torso",
      dxNorm = 0.08f,
      dyNorm = -0.04f,
    )
    val movedRoot = moved.first { it.id == "torso" }
    val movedConnected = moved.first { it.id == "head" }
    val movedOffset = moved.first { it.id == "detached_prop" }

    assertEquals(movedRoot.endXNorm, movedConnected.startXNorm, 0.0001f)
    assertEquals(movedRoot.endYNorm, movedConnected.startYNorm, 0.0001f)
    assertEquals(0.70f, movedOffset.startXNorm, 0.0001f)
    assertEquals(0.25f, movedOffset.startYNorm, 0.0001f)
  }

  @Test
  fun testSpeedScaledTalkingAndCustomVehicleWheelSpin() {
    val talkingSlow = StageElement(
      id = "talk_slow",
      name = "Slow Speaker",
      type = StageElementType.CHARACTER,
      speed = 1.0f,
      actionKeyframes = listOf(ActionKeyframe(timeMs = 0L, action = CharacterAction.TALKING)),
    )
    val talkingFast = StageElement(
      id = "talk_fast",
      name = "Fast Speaker",
      type = StageElementType.CHARACTER,
      speed = 2.0f,
      actionKeyframes = listOf(ActionKeyframe(timeMs = 0L, action = CharacterAction.TALKING)),
    )
    val customVeh = StageElement(
      id = "cv_el",
      name = "My Custom Truck",
      type = StageElementType.PROP_VEHICLE,
      propCategory = PropCategory.CAR,
      customVehicleId = "veh_123",
      transformKeyframes = listOf(
        TransformKeyframe(timeMs = 0L, x = 0.2f, y = 0.72f),
        TransformKeyframe(timeMs = 2000L, x = 0.7f, y = 0.72f),
      ),
    )
    val proj = StudioProject(durationMs = 2000L, elements = listOf(talkingSlow, talkingFast, customVeh))
    val resolved2s = TimelineAndCameraMath.resolveStageAtTime(proj, 2000L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }
    val vehState = resolved2s.first { it.element.id == "cv_el" }
    assertTrue("Custom vehicle wheels must auto-rotate when moving", vehState.wheelSpinDeg > 180f)

    // Synthetic talking speed scaling: fast at t=300ms matches slow at t=600ms
    val projTalk = StudioProject(durationMs = 2000L, elements = listOf(talkingSlow, talkingFast))
    val sFast = TimelineAndCameraMath.resolveStageAtTime(projTalk, 300L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }
      .first { it.element.id == "talk_fast" }
    val sSlow = TimelineAndCameraMath.resolveStageAtTime(projTalk, 600L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }
      .first { it.element.id == "talk_slow" }
    assertEquals(sSlow.evaluatedRig!!.mouthShape, sFast.evaluatedRig!!.mouthShape)
  }

  @Test
  fun testAnimatedGifParserTwoFrameDelayAndTransparency() {
    // Build spec-compliant GIF LZW stream for minCodeSize=2 (starts at 3-bit, bumps to 4-bit after 3rd literal)
    fun packGifCodes(codes: IntArray): ByteArray {
      var bitBuf = 0
      var bitCount = 0
      var codeSize = 3
      var available = 6
      val out = ArrayList<Byte>()
      var prevIsData = false
      for (c in codes) {
        bitBuf = bitBuf or (c shl bitCount)
        bitCount += codeSize
        while (bitCount >= 8) {
          out.add((bitBuf and 0xFF).toByte())
          bitBuf = bitBuf ushr 8
          bitCount -= 8
        }
        if (c == 4) {
          codeSize = 3
          available = 6
          prevIsData = false
        } else if (c != 5) {
          if (prevIsData) {
            available++
            if (available == (1 shl codeSize)) codeSize++
          }
          prevIsData = true
        }
      }
      if (bitCount > 0) out.add((bitBuf and 0xFF).toByte())
      return out.toByteArray()
    }
    val f1Codes = packGifCodes(intArrayOf(4, 0, 1, 2, 3, 5))
    val f2Codes = packGifCodes(intArrayOf(4, 2, 2, 1, 0, 5))
    val stream = java.io.ByteArrayOutputStream()
    // Header "GIF89a"
    stream.write(byteArrayOf('G'.code.toByte(), 'I'.code.toByte(), 'F'.code.toByte(), '8'.code.toByte(), '9'.code.toByte(), 'a'.code.toByte()))
    // Logical screen descriptor: width=2, height=2, packed=0x91 (GCT flag, size=4), bg=0, aspect=0
    stream.write(byteArrayOf(2, 0, 2, 0, 0x91.toByte(), 0, 0))
    // GCT: 0=red, 1=green, 2=blue, 3=white (used as transparent)
    stream.write(byteArrayOf(0xFF.toByte(), 0, 0, 0, 0xFF.toByte(), 0, 0, 0, 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte()))
    // Frame 1: delay 200ms, transparent idx 3
    stream.write(byteArrayOf(0x21, 0xF9.toByte(), 4, 0x09, 20, 0, 3, 0))
    stream.write(byteArrayOf(0x2C, 0, 0, 0, 0, 2, 0, 2, 0, 0))
    stream.write(2)
    stream.write(f1Codes.size)
    stream.write(f1Codes)
    stream.write(0)
    // Frame 2: delay 300ms, opaque
    stream.write(byteArrayOf(0x21, 0xF9.toByte(), 4, 0x04, 30, 0, 0, 0))
    stream.write(byteArrayOf(0x2C, 0, 0, 0, 0, 2, 0, 2, 0, 0))
    stream.write(2)
    stream.write(f2Codes.size)
    stream.write(f2Codes)
    stream.write(0)
    stream.write(0x3B)

    val parsed = com.example.studio.render.AnimatedGifCache.parseGifFrames(stream.toByteArray())
    assertNotNull(parsed)
    assertEquals(2, parsed!!.width)
    assertEquals(2, parsed.height)
    assertEquals(2, parsed.frames.size)
    assertEquals(200L, parsed.frames[0].delayMs)
    assertEquals(300L, parsed.frames[1].delayMs)
    // Frame 1 pixel colors: red, green, blue, transparent
    assertEquals(0xFFFF0000.toInt(), parsed.frames[0].pixels[0])
    assertEquals(0xFF00FF00.toInt(), parsed.frames[0].pixels[1])
    assertEquals(0xFF0000FF.toInt(), parsed.frames[0].pixels[2])
    assertEquals(0, parsed.frames[0].pixels[3]) // transparent
    // Frame 2 pixel colors: blue, blue, green, red
    assertEquals(0xFF0000FF.toInt(), parsed.frames[1].pixels[0])
    assertEquals(0xFFFF0000.toInt(), parsed.frames[1].pixels[3])
  }

  @Test
  fun testEmptyKeyframesSafetyAndTimelineGroupsRoundTrip() {
    // 1. Deleting the starting/sole keyframe leaves empty lists; evaluators & serializer must handle safely
    val emptyKfChar = StageElement(
      id = "c_empty",
      name = "Empty KF Hero",
      type = StageElementType.CHARACTER,
      customVehicleId = "v_truck_1",
      groupId = "grp_1",
      transformKeyframes = emptyList(),
      actionKeyframes = emptyList(),
      expressionKeyframes = emptyList(),
    )
    val aud = AudioClipTrack(
      id = "aud_1",
      name = "BGM",
      filePath = "/tmp/bgm.wav",
      groupId = "grp_1",
      boundCharacterId = "c_empty",
    )
    val grp = com.example.studio.model.TimelineGroup(
      id = "grp_1",
      name = "Intro Scene",
      elementIds = listOf("c_empty"),
      audioTrackIds = listOf("aud_1"),
      collapsed = true,
      accentColorHex = 0xFF38BDF8L,
    )
    val saved = com.example.studio.model.SavedSceneGroup(
      id = "sg_1",
      name = "Reusable Intro",
      durationMs = 5000L,
      elements = listOf(emptyKfChar.copy(groupId = null)),
      audioTracks = listOf(aud.copy(groupId = null)),
      accentColorHex = 0xFFA78BFAL,
    )
    val proj = StudioProject(
      durationMs = 5000L,
      elements = listOf(emptyKfChar),
      audioTracks = listOf(aud),
      cameraKeyframes = emptyList(),
      timelineGroups = listOf(grp),
      savedSceneGroups = listOf(saved),
    )

    val evalStates = TimelineAndCameraMath.resolveStageAtTime(proj, 1500L, 1280f, 720f) { _, _ -> MouthShape.CLOSED to 0f }
    assertEquals(1, evalStates.size)
    assertTrue(evalStates.first().worldX.isFinite() && evalStates.first().worldY.isFinite())

    val restored = LocalProjectRepository.deserializeProjectFromString(
      LocalProjectRepository.serializeProjectToString(proj),
    )
    assertTrue("Empty camera keyframes must stay empty after round-trip", restored.cameraKeyframes.isEmpty())
    val rEl = restored.elements.first()
    assertTrue("Empty transform keyframes must stay empty after round-trip", rEl.transformKeyframes.isEmpty())
    assertTrue("Empty action keyframes must stay empty after round-trip", rEl.actionKeyframes.isEmpty())
    assertTrue("Empty expression keyframes must stay empty after round-trip", rEl.expressionKeyframes.isEmpty())
    assertEquals("v_truck_1", rEl.customVehicleId)
    assertEquals("grp_1", rEl.groupId)
    assertEquals("grp_1", restored.audioTracks.first().groupId)
    assertEquals(1, restored.timelineGroups.size)
    assertEquals("Intro Scene", restored.timelineGroups.first().name)
    assertEquals(1, restored.savedSceneGroups.size)
    assertEquals("Reusable Intro", restored.savedSceneGroups.first().name)
  }

  @Test
  fun testCycleSafeHierarchyAndFrozenPngAnchorsRoundTrip() {
    val root = com.example.studio.model.RigBoneNode(
      id = "root",
      name = "Root",
      parentId = null,
      startXNorm = 0.50f,
      startYNorm = 0.60f,
      endXNorm = 0.50f,
      endYNorm = 0.35f,
      partImagePath = "/tmp/torso.png",
      pngAnchorXNorm = 0.48f,
      pngAnchorYNorm = 0.62f,
      pngBaseAngleDeg = -90f,
    )
    val child = com.example.studio.model.RigBoneNode(
      id = "child",
      name = "Child",
      parentId = "root",
      startXNorm = 0.50f,
      startYNorm = 0.35f,
      endXNorm = 0.50f,
      endYNorm = 0.20f,
    )
    val grandChild = com.example.studio.model.RigBoneNode(
      id = "grand",
      name = "GrandChild",
      parentId = "child",
      startXNorm = 0.50f,
      startYNorm = 0.20f,
      endXNorm = 0.50f,
      endYNorm = 0.10f,
    )
    val bones = listOf(root, child, grandChild)
    val desc = com.example.studio.rig.CustomRigEngine.collectDescendantIds(bones, "root")
    assertEquals(setOf("child", "grand"), desc)
    assertEquals(setOf("grand"), com.example.studio.rig.CustomRigEngine.collectDescendantIds(bones, "child"))
    assertTrue(com.example.studio.rig.CustomRigEngine.collectDescendantIds(bones, "grand").isEmpty())

    // Round-trip frozen PNG anchors through project serialization
    val customRig = com.example.studio.model.CustomRigDefinition(
      mode = com.example.studio.model.CustomRigMode.MULTI_PART,
      bones = bones,
    )
    val tpl = CustomCharacterTemplate(
      id = "tpl_anchor",
      name = "Frozen Anchor Rig",
      customRig = customRig,
    )
    val proj = StudioProject(
      elements = listOf(
        StageElement(
          id = "el_anchor",
          name = "Frozen Anchor Rig",
          type = StageElementType.CHARACTER,
          rigStyle = CharacterRigStyle(customCharacterId = tpl.id, customRig = customRig),
        ),
      ),
    )
    val restored = LocalProjectRepository.deserializeProjectFromString(
      LocalProjectRepository.serializeProjectToString(proj),
    )
    val rRoot = restored.elements.first().rigStyle.customRig!!.bones.first { it.id == "root" }
    assertEquals(0.48f, rRoot.pngAnchorXNorm!!, 0.001f)
    assertEquals(0.62f, rRoot.pngAnchorYNorm!!, 0.001f)
    assertEquals(-90f, rRoot.pngBaseAngleDeg!!, 0.001f)
    val rChild = restored.elements.first().rigStyle.customRig!!.bones.first { it.id == "child" }
    assertNull(rChild.pngAnchorXNorm)
  }

  @Test
  fun testShoulderAndElbowJointsStayLockedDuringWalkRunSit() {
    val boneXOffsets = mapOf(
      BoneId.UPPER_ARM_L to -0.06f,
      BoneId.UPPER_ARM_R to 0.05f,
      BoneId.LOWER_ARM_L to 0.02f,
      BoneId.LOWER_LEG_L to -0.025f,
      BoneId.HEAD to 0.015f,
    )
    val boneYOffsets = mapOf(
      BoneId.UPPER_ARM_L to 0.03f,
      BoneId.UPPER_ARM_R to -0.02f,
      BoneId.LOWER_ARM_L to 0.02f,
      BoneId.LOWER_LEG_L to 0.015f,
      BoneId.HEAD to -0.02f,
    )
    val actions = listOf(
      CharacterAction.IDLE,
      CharacterAction.WALK,
      CharacterAction.RUN,
      CharacterAction.SIT,
      CharacterAction.DANCE,
    )
    val times = listOf(0L, 180L, 360L, 540L, 720L)
    for (isFront in listOf(false, true)) {
      var refShDistL: Float? = null
      var refShDistR: Float? = null
      var refElDistL: Float? = null
      var refKnDistL: Float? = null
      var refHeadDist: Float? = null

      for (action in actions) {
        for (t in times) {
          val pose = ChromaToonsRigEngine.evaluateProceduralPose(action, t, 0f, isFront)
          val rig = ChromaToonsRigEngine.computeWorldSkeleton(
            pose = pose,
            anchorX = 640f,
            anchorY = 600f,
            charHeightPx = 320f,
            rootRotationDeg = 0f,
            flipX = false,
            flipY = false,
            expression = FacialExpression.IDLE,
            mouthShape = MouthShape.CLOSED,
            isBlinking = false,
            isFrontView = isFront,
            boneXOffsets = boneXOffsets,
            boneYOffsets = boneYOffsets,
          )
          val torso = rig.bones[BoneId.TORSO]!!
          val neck = rig.bones[BoneId.NECK]!!
          val head = rig.bones[BoneId.HEAD]!!
          val uArmL = rig.bones[BoneId.UPPER_ARM_L]!!
          val lArmL = rig.bones[BoneId.LOWER_ARM_L]!!
          val uArmR = rig.bones[BoneId.UPPER_ARM_R]!!
          val uLegL = rig.bones[BoneId.UPPER_LEG_L]!!
          val lLegL = rig.bones[BoneId.LOWER_LEG_L]!!

          val shDistL = kotlin.math.hypot(uArmL.startX - torso.endX, uArmL.startY - torso.endY)
          val shDistR = kotlin.math.hypot(uArmR.startX - torso.endX, uArmR.startY - torso.endY)
          val elDistL = kotlin.math.hypot(lArmL.startX - uArmL.endX, lArmL.startY - uArmL.endY)
          val knDistL = kotlin.math.hypot(lLegL.startX - uLegL.endX, lLegL.startY - uLegL.endY)
          val hdDist = kotlin.math.hypot(head.startX - neck.endX, head.startY - neck.endY)

          if (refShDistL == null) {
            refShDistL = shDistL
            refShDistR = shDistR
            refElDistL = elDistL
            refKnDistL = knDistL
            refHeadDist = hdDist
          } else {
            assertEquals("Left shoulder drifted (front=$isFront, $action@$t)", refShDistL, shDistL, 0.05f)
            assertEquals("Right shoulder drifted (front=$isFront, $action@$t)", refShDistR!!, shDistR, 0.05f)
            assertEquals("Left elbow drifted (front=$isFront, $action@$t)", refElDistL!!, elDistL, 0.05f)
            assertEquals("Left knee drifted (front=$isFront, $action@$t)", refKnDistL!!, knDistL, 0.05f)
            assertEquals("Head joint drifted (front=$isFront, $action@$t)", refHeadDist!!, hdDist, 0.05f)
          }
        }
      }
    }
  }
}
