package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.studio.data.LocalProjectRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("VectorAnim Studio", appName)
  }

  @Test
  fun `deleting all projects keeps saved project list empty`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val initial = LocalProjectRepository.loadActiveProject(context)
    assertTrue(LocalProjectRepository.listProjects(context).isNotEmpty())

    LocalProjectRepository.listProjects(context).forEach { summary ->
      LocalProjectRepository.deleteProject(context, summary.id)
    }

    assertTrue(LocalProjectRepository.listProjects(context).isEmpty())
    assertNull(LocalProjectRepository.loadExistingActiveProject(context))
    // Calling loadActiveProject after explicit deletion must NOT re-save starter project
    val fallback = LocalProjectRepository.loadActiveProject(context)
    assertTrue(fallback.id != initial.id)
    assertTrue(LocalProjectRepository.listProjects(context).isEmpty())
  }

  @Test
  fun `ik bone left right step buttons shift position X and deselectAll works cleanly`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val vm = com.example.studio.ui.StudioViewModel(app)
    val charEl = vm.uiState.value.project.elements.first {
      it.type == com.example.studio.model.StageElementType.CHARACTER
    }
    vm.selectElement(charEl.id)
    if (!vm.uiState.value.ikEditMode) vm.toggleIkEditMode()
    vm.selectBone(com.example.studio.model.BoneId.UPPER_ARM_L)

    val beforeAngle = com.example.studio.timeline.TimelineAndCameraMath.evaluateCharacterBoneAngle(
      vm.uiState.value.project.elements.first { it.id == charEl.id },
      vm.uiState.value.playheadMs,
      com.example.studio.model.BoneId.UPPER_ARM_L,
    )
    vm.nudgeSelectedBonePositionX(moveRight = true)
    val afterRightEl = vm.uiState.value.project.elements.first { it.id == charEl.id }
    val afterRightOffset = afterRightEl.boneXOffsets[com.example.studio.model.BoneId.UPPER_ARM_L] ?: 0f
    assertTrue("Right button should shift bone X positive with fine step", afterRightOffset in 0.003f..0.005f)
    val afterRightAngle = com.example.studio.timeline.TimelineAndCameraMath.evaluateCharacterBoneAngle(
      afterRightEl,
      vm.uiState.value.playheadMs,
      com.example.studio.model.BoneId.UPPER_ARM_L,
    )
    assertEquals("Shifting bone X must not rotate the bone", beforeAngle, afterRightAngle, 0.01f)

    vm.nudgeSelectedBonePositionX(moveRight = false)
    val afterLeftEl = vm.uiState.value.project.elements.first { it.id == charEl.id }
    assertEquals(0f, afterLeftEl.boneXOffsets[com.example.studio.model.BoneId.UPPER_ARM_L] ?: 0f, 0.001f)

    vm.nudgeSelectedBonePositionX(moveRight = false)
    vm.resetSelectedBonePositionX()
    val resetEl = vm.uiState.value.project.elements.first { it.id == charEl.id }
    assertNull(resetEl.boneXOffsets[com.example.studio.model.BoneId.UPPER_ARM_L])

    vm.deselectAll()
    assertNull(vm.uiState.value.selectedElementId)
    assertNull(vm.uiState.value.selectedAudioTrackId)
    assertNull(vm.uiState.value.selectedBone)
  }

  @Test
  fun `manual keyframe default, same-lane split, lane move, and extend replace copy`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val vm = com.example.studio.ui.StudioViewModel(app)

    // 1. Auto-keyframe defaults to Manual (false)
    assertEquals(false, vm.uiState.value.autoKeyframe)

    // 2. Splitting an element keeps both halves on the exact same timelineLane
    val charEl = vm.uiState.value.project.elements.first {
      it.type == com.example.studio.model.StageElementType.CHARACTER
    }
    vm.selectElement(charEl.id)
    vm.moveElementToLane(charEl.id, 1)
    val midMs = (charEl.startMs + charEl.endMs) / 2L
    vm.seekTo(midMs)
    val countBeforeSplit = vm.uiState.value.project.elements.size
    vm.splitSelectedAtPlayhead()

    val elementsAfterSplit = vm.uiState.value.project.elements
    assertEquals(countBeforeSplit + 1, elementsAfterSplit.size)
    val leftHalf = elementsAfterSplit.first { it.id == charEl.id }
    val rightHalf = elementsAfterSplit.first { it.id == vm.uiState.value.selectedElementId }
    assertEquals(1, leftHalf.timelineLane)
    assertEquals(1, rightHalf.timelineLane)
    assertEquals(leftHalf.endMs, rightHalf.startMs)

    // 3. Selecting a lane with free space at playhead places new prop on that same lane;
    // selecting an occupied time falls onto a non-overlapping lane
    vm.selectTimelineLane(1)
    vm.seekTo(rightHalf.endMs + 200L)
    vm.addPropOrVehicle(com.example.studio.model.PropCategory.TEA_CUP)
    val addedAhead = vm.uiState.value.project.elements.first { it.id == vm.uiState.value.selectedElementId }
    assertEquals(1, addedAhead.timelineLane)

    vm.selectTimelineLane(1)
    vm.seekTo(midMs)
    vm.addPropOrVehicle(com.example.studio.model.PropCategory.AAM_MANGO)
    val addedOverlap = vm.uiState.value.project.elements.first { it.id == vm.uiState.value.selectedElementId }
    assertTrue("Overlapping insert on occupied lane 1 must pick a free lane", addedOverlap.timelineLane != 1)

    // 4. Extend increases clip endMs instead of copying/creating a duplicate element
    val beforeExtendCount = vm.uiState.value.project.elements.size
    val beforeEnd = addedOverlap.endMs
    vm.duplicateSelected()
    val afterExtendEl = vm.uiState.value.project.elements.first { it.id == addedOverlap.id }
    assertEquals(beforeExtendCount, vm.uiState.value.project.elements.size)
    assertEquals(beforeEnd + 2000L, afterExtendEl.endMs)

    // 5. Moving clip vertically to another lane updates its timelineLane
    vm.moveElementToLane(addedOverlap.id, 4)
    val movedEl = vm.uiState.value.project.elements.first { it.id == addedOverlap.id }
    assertEquals(4, movedEl.timelineLane)
  }

  @Test
  fun `custom scene json and zip pack export import round trip with zip slip guard`() {
    val scenes = listOf(
      com.example.studio.model.CustomSceneTemplate(
        id = "sc_1",
        name = "Village Sunset",
        imagePath = "/tmp/sunset.png",
        bgColorHex = 0xFF7C2D12L,
        zoom = 1.35f,
        offsetX = -0.12f,
        offsetY = 0.08f,
      ),
    )
    val restoredScenes = com.example.studio.data.CustomSceneRepository.deserializeScenesJson(
      com.example.studio.data.CustomSceneRepository.serializeScenesJson(scenes),
    )
    assertEquals(1, restoredScenes.size)
    assertEquals("Village Sunset", restoredScenes.first().name)
    assertEquals(1.35f, restoredScenes.first().zoom, 0.001f)
    assertEquals(-0.12f, restoredScenes.first().offsetX, 0.001f)

    val tmpDir = java.nio.file.Files.createTempDirectory("custom_pack_robo_test").toFile()
    try {
      val fakePng = java.io.File(tmpDir, "fake_head.png").apply {
        writeBytes(byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 1, 2, 3))
      }
      val partsDir = java.io.File(tmpDir, "parts").apply { mkdirs() }
      val sceneDir = java.io.File(tmpDir, "scenes").apply { mkdirs() }

      val charTpl = com.example.studio.model.CustomCharacterTemplate(
        id = "ch_exp",
        name = "Parrot Friend",
        roleTag = "Bird",
        categoryKind = com.example.studio.model.CustomCreatorKind.BIRD,
        baseTemplateId = "bird_peacock",
        parts = listOf(
          com.example.studio.model.CustomPartAttachment(
            slot = com.example.studio.model.SpriteSlot.HEAD,
            imagePath = fakePng.absolutePath,
            scale = 1.25f,
            layerOffset = 2,
          ),
        ),
      )
      val charOut = java.io.ByteArrayOutputStream()
      com.example.studio.data.CustomPackManager.exportCharacterZip(charTpl, charOut)
      val charRes = com.example.studio.data.CustomPackManager.importPackStream(
        java.io.ByteArrayInputStream(charOut.toByteArray()),
        partsDir,
        sceneDir,
      )
      assertTrue(charRes is com.example.studio.data.ImportedCustomPackResult.CharacterImported)
      val impChar = (charRes as com.example.studio.data.ImportedCustomPackResult.CharacterImported).template
      assertEquals("Parrot Friend", impChar.name)
      assertEquals(com.example.studio.model.CustomCreatorKind.BIRD, impChar.categoryKind)
      assertEquals(1.25f, impChar.parts.first().scale, 0.001f)
      assertEquals(2, impChar.parts.first().layerOffset)
      assertTrue(java.io.File(impChar.parts.first().imagePath!!).exists())

      val sceneTpl = com.example.studio.model.CustomSceneTemplate(
        id = "sc_exp",
        name = "Forest Night",
        imagePath = fakePng.absolutePath,
        zoom = 1.4f,
      )
      val sceneOut = java.io.ByteArrayOutputStream()
      com.example.studio.data.CustomPackManager.exportSceneZip(sceneTpl, sceneOut)
      val sceneRes = com.example.studio.data.CustomPackManager.importPackStream(
        java.io.ByteArrayInputStream(sceneOut.toByteArray()),
        partsDir,
        sceneDir,
      )
      assertTrue(sceneRes is com.example.studio.data.ImportedCustomPackResult.SceneImported)
      val impScene = (sceneRes as com.example.studio.data.ImportedCustomPackResult.SceneImported).scene
      assertEquals("Forest Night", impScene.name)
      assertEquals(1.4f, impScene.zoom, 0.001f)
      assertTrue(java.io.File(impScene.imagePath!!).exists())

      val maliciousZip = java.io.ByteArrayOutputStream()
      java.util.zip.ZipOutputStream(maliciousZip).use { zos ->
        zos.putNextEntry(java.util.zip.ZipEntry("../evil.txt"))
        zos.write("bad".toByteArray())
        zos.closeEntry()
      }
      val badRes = com.example.studio.data.CustomPackManager.importPackStream(
        java.io.ByteArrayInputStream(maliciousZip.toByteArray()),
        partsDir,
        sceneDir,
      )
      assertTrue(badRes is com.example.studio.data.ImportedCustomPackResult.Error)
      assertTrue(!java.io.File(tmpDir, "evil.txt").exists())
    } finally {
      tmpDir.deleteRecursively()
    }
  }

  @Test
  fun `hair sway cascading lag, speed multiplier, and custom vehicle json round-trip`() {
    val head = com.example.studio.model.RigBoneNode(
      id = "head",
      name = "Head",
      parentId = null,
      startXNorm = 0.50f,
      startYNorm = 0.35f,
      endXNorm = 0.50f,
      endYNorm = 0.20f,
      standardRole = com.example.studio.model.BoneId.HEAD,
    )
    val hairRoot = com.example.studio.rig.CustomRigEngine.createConnectedChildBone(
      parent = head,
      id = "hair_1",
      name = "Hair 1",
      lengthNorm = 0.10f,
      swayAmountDeg = 18f,
      swaySpeed = 1.0f,
    )
    val hairTip = com.example.studio.rig.CustomRigEngine.createConnectedChildBone(
      parent = hairRoot,
      id = "hair_2",
      name = "Hair 2",
      lengthNorm = 0.10f,
      swayAmountDeg = 18f,
      swaySpeed = 1.0f,
    )
    val rigDef = com.example.studio.model.CustomRigDefinition(bones = listOf(head, hairRoot, hairTip))
    val frame = android.graphics.RectF(490f, 300f, 790f, 600f)
    val pose = com.example.studio.rig.ChromaToonsRigEngine.evaluateProceduralPose(
      com.example.studio.model.CharacterAction.IDLE,
      0L,
    )
    val t1 = com.example.studio.rig.CustomRigEngine.solveWorldBones(
      def = rigDef,
      frame = frame,
      pose = pose,
      timeMs = 250L,
      speedMultiplier = 1.0f,
    )
    val t1Fast = com.example.studio.rig.CustomRigEngine.solveWorldBones(
      def = rigDef,
      frame = frame,
      pose = pose,
      timeMs = 250L,
      speedMultiplier = 2.0f,
    )
    val t2 = com.example.studio.rig.CustomRigEngine.solveWorldBones(
      def = rigDef,
      frame = frame,
      pose = pose,
      timeMs = 500L,
      speedMultiplier = 1.0f,
    )
    assertEquals(t2["hair_1"]!!.worldAngleRad, t1Fast["hair_1"]!!.worldAngleRad, 0.005f)
    assertTrue(kotlin.math.abs(t1["hair_1"]!!.worldAngleRad - t1["hair_2"]!!.worldAngleRad) > 0.01f)

    val vehicle = com.example.studio.model.CustomVehicleTemplate(
      id = "v_truck_1",
      name = "Village Truck",
      bodyImagePath = "/files/custom_vehicles/images/truck.png",
      bodyScale = 1.15f,
      defaultAutoSpinSpeed = 0.8f,
      rotorImagePath = "/files/custom_vehicles/images/fan.gif",
      rotorXNorm = 0.52f,
      rotorYNorm = 0.14f,
      rotorScale = 0.50f,
      rotorSpinSpeed = 1.8f,
      wheels = listOf(
        com.example.studio.model.CustomWheelAttachment(
          id = "w1",
          label = "Rear",
          xNorm = 0.25f,
          yNorm = 0.85f,
          radiusNorm = 0.18f,
          style = com.example.studio.model.BuiltInWheelStyle.TRUCK,
          inFrontOfBody = true,
          spinMultiplier = 1.0f,
        ),
        com.example.studio.model.CustomWheelAttachment(
          id = "w2",
          label = "Front",
          xNorm = 0.78f,
          yNorm = 0.85f,
          radiusNorm = 0.16f,
          style = com.example.studio.model.BuiltInWheelStyle.CUSTOM_PNG,
          customImagePath = "/files/custom_vehicles/images/wheel.png",
          inFrontOfBody = false,
          spinMultiplier = 1.25f,
        ),
      ),
    )
    val restored = com.example.studio.data.CustomVehicleRepository.deserializeVehicle(
      com.example.studio.data.CustomVehicleRepository.serializeVehicle(vehicle),
    )!!
    assertEquals("Village Truck", restored.name)
    assertEquals("/files/custom_vehicles/images/fan.gif", restored.rotorImagePath)
    assertEquals(2, restored.wheels.size)
    assertEquals(com.example.studio.model.BuiltInWheelStyle.TRUCK, restored.wheels[0].style)
    assertEquals(false, restored.wheels[1].inFrontOfBody)
  }

  @Test
  fun `manual vs auto 4-way nudge, delete starting keyframe, and timeline scene grouping`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val vm = com.example.studio.ui.StudioViewModel(app)
    val charEl = vm.uiState.value.project.elements.first {
      it.type == com.example.studio.model.StageElementType.CHARACTER
    }
    vm.selectElement(charEl.id)

    // 1. In Manual mode (autoKeyframe = false), nudging away from existing keyframes must NOT auto-create a new keyframe
    assertEquals(false, vm.uiState.value.autoKeyframe)
    val initialKfCount = vm.uiState.value.project.elements.first { it.id == charEl.id }.transformKeyframes.size
    vm.seekTo(2500L)
    vm.moveSelectedElementByNormDelta(0.05f, -0.02f, recordUndo = true)
    val afterManualKfCount = vm.uiState.value.project.elements.first { it.id == charEl.id }.transformKeyframes.size
    assertEquals("Manual nudge must not add a new keyframe", initialKfCount, afterManualKfCount)

    // 2. In Auto mode (autoKeyframe = true), nudging at 2500ms DOES auto-create a keyframe
    vm.toggleAutoKeyframe()
    assertEquals(true, vm.uiState.value.autoKeyframe)
    vm.moveSelectedElementByNormDelta(0.04f, 0.02f, recordUndo = true)
    val afterAutoKfs = vm.uiState.value.project.elements.first { it.id == charEl.id }.transformKeyframes
    assertTrue("Auto nudge must insert a keyframe at playhead", afterAutoKfs.any { kotlin.math.abs(it.timeMs - 2500L) < 40L })

    // 3. Starting (0ms) / sole keyframe is deletable
    vm.seekTo(0L)
    assertTrue(vm.hasDeletableKeyframeAtPlayhead())
    vm.deleteKeyframeNearPlayhead()
    val afterDelete0 = vm.uiState.value.project.elements.first { it.id == charEl.id }.transformKeyframes
    assertTrue("0ms starting keyframe must be deletable", afterDelete0.none { it.timeMs == 0L })

    // 4. Timeline Scene Grouping: group all, move, duplicate at playhead, and ungroup
    vm.selectAllForTimelineGroup()
    vm.createTimelineGroupFromSelection("Opening Scene", saveToShelf = true)
    val grp = vm.uiState.value.project.timelineGroups.first()
    assertEquals("Opening Scene", grp.name)
    assertEquals(1, vm.uiState.value.project.savedSceneGroups.size)

    val beforeCount = vm.uiState.value.project.elements.size
    vm.seekTo(4000L)
    vm.duplicateTimelineGroupAtPlayhead(grp.id)
    assertEquals("Duplicating group must clone all member elements", beforeCount * 2, vm.uiState.value.project.elements.size)

    vm.ungroupTimelineGroup(grp.id)
    assertTrue(vm.uiState.value.project.timelineGroups.none { it.id == grp.id })
  }

  @Test
  fun `timeline group duplicates and inserts cleanly at playhead with zOrder and lane safety and invalid gif guards`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val vm = com.example.studio.ui.StudioViewModel(app)

    // Group the existing scene (Background + Character + Props)
    val origElements = vm.uiState.value.project.elements
    val origBg = origElements.firstOrNull { it.type == com.example.studio.model.StageElementType.BACKGROUND }
    val origChar = origElements.first { it.type == com.example.studio.model.StageElementType.CHARACTER }
    val origMinStart = origElements.minOf { it.startMs }
    val origCharOffset = origChar.startMs - origMinStart

    vm.selectAllForTimelineGroup()
    vm.createTimelineGroupFromSelection("Village Beat", saveToShelf = true)
    val srcGroup = vm.uiState.value.project.timelineGroups.first { it.name == "Village Beat" }
    val savedGroup = vm.uiState.value.project.savedSceneGroups.first { it.name == "Village Beat" }

    // 1. Duplicate at 7000ms playhead
    vm.seekTo(7000L)
    vm.duplicateTimelineGroupAtPlayhead(srcGroup.id)
    val afterDupProj = vm.uiState.value.project
    assertEquals("Playhead must stay at insertion target", 7000L, vm.uiState.value.playheadMs)
    val dupGroup = afterDupProj.timelineGroups.first { it.name == "Village Beat Copy" }
    val dupElements = afterDupProj.elements.filter { it.id in dupGroup.elementIds }
    assertEquals(origElements.size, dupElements.size)
    assertEquals("Earliest cloned clip must start exactly at 7000ms", 7000L, dupElements.minOf { it.startMs })
    val dupChar = dupElements.first { it.type == com.example.studio.model.StageElementType.CHARACTER }
    assertEquals(
      "Relative offset inside group must be preserved",
      origCharOffset,
      dupChar.startMs - dupElements.minOf { it.startMs },
    )
    if (origBg != null) {
      val dupBg = dupElements.first { it.type == com.example.studio.model.StageElementType.BACKGROUND }
      assertTrue("Cloned background zOrder must stay below character", dupBg.zOrder < dupChar.zOrder)
    }

    // Verify no two elements share an overlapping time interval on the same resolved lane
    val resolvedLanes = com.example.studio.timeline.TimelineLanePlanner.resolveElementLanes(afterDupProj.elements)
    afterDupProj.elements.groupBy { resolvedLanes[it.id] ?: 0 }.values.forEach { laneClips ->
      val sorted = laneClips.sortedBy { it.startMs }
      for (i in 0 until sorted.lastIndex) {
        assertTrue(
          "Lane clips must not overlap: ${sorted[i].name} (${sorted[i].startMs}..${sorted[i].endMs}) vs ${sorted[i + 1].name} (${sorted[i + 1].startMs}..${sorted[i + 1].endMs})",
          sorted[i].endMs <= sorted[i + 1].startMs,
        )
      }
    }

    // 2. Insert saved scene group at 12000ms playhead
    vm.seekTo(12000L)
    vm.insertSavedSceneGroupAtPlayhead(savedGroup.id)
    val afterInsertProj = vm.uiState.value.project
    val insertedGroup = afterInsertProj.timelineGroups.last()
    val insertedElements = afterInsertProj.elements.filter { it.id in insertedGroup.elementIds }
    assertEquals(12000L, vm.uiState.value.playheadMs)
    assertEquals("Saved group insert must start exactly at 12000ms", 12000L, insertedElements.minOf { it.startMs })

    // 3. Deleting a visual lane removes stale element IDs from timelineGroups
    val laneToDelete = resolvedLanes[dupChar.id] ?: dupChar.timelineLane
    val deletedIds = afterInsertProj.elements.filter {
      (com.example.studio.timeline.TimelineLanePlanner.resolveElementLanes(afterInsertProj.elements)[it.id] ?: it.timelineLane) == laneToDelete
    }.map { it.id }.toSet()
    assertTrue(deletedIds.isNotEmpty())
    vm.deleteTimelineVisualLane(laneToDelete)
    val remainingGroupIds = vm.uiState.value.project.timelineGroups.flatMap { it.elementIds }.toSet()
    assertTrue(
      "Deleted lane element IDs must be pruned from timelineGroups",
      deletedIds.none { it in remainingGroupIds },
    )

    // 4. Malformed GIF with invalid lzwMinCodeSize = 12 must NOT crash
    val badLzwGif = byteArrayOf(
      'G'.code.toByte(), 'I'.code.toByte(), 'F'.code.toByte(),
      '8'.code.toByte(), '9'.code.toByte(), 'a'.code.toByte(),
      4, 0, 4, 0, 0x00, 0, 0, // 4x4 canvas, no GCT
      0x2C, 0, 0, 0, 0, 4, 0, 4, 0, 0x00, // 4x4 image descriptor
      12, // INVALID lzwMinCodeSize (must be rejected safely)
      2, 0x01, 0x02, 0x00, // sub-block + terminator
      0x3B, // trailer
    )
    val parsedBadLzw = com.example.studio.render.AnimatedGifCache.parseGifFrames(badLzwGif)
    assertTrue("Invalid LZW minCodeSize=12 must yield zero decoded frames without throwing", parsedBadLzw == null || parsedBadLzw.frames.isEmpty())

    // 5. Oversized GIF canvas (4096x4096) must be rejected safely
    val hugeCanvasGif = byteArrayOf(
      'G'.code.toByte(), 'I'.code.toByte(), 'F'.code.toByte(),
      '8'.code.toByte(), '9'.code.toByte(), 'a'.code.toByte(),
      0x00, 0x10, 0x00, 0x10, 0x00, 0, 0, // 4096x4096
      0x3B,
    )
    assertNull("Oversized GIF canvas must be rejected to prevent OOM", com.example.studio.render.AnimatedGifCache.parseGifFrames(hugeCanvasGif))
  }

  @Test
  fun `manual mode never auto-creates keyframes on pose action expression flip or camera`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val vm = com.example.studio.ui.StudioViewModel(app)
    val charEl = vm.uiState.value.project.elements.first {
      it.type == com.example.studio.model.StageElementType.CHARACTER
    }
    vm.selectElement(charEl.id)
    assertEquals(false, vm.uiState.value.autoKeyframe)

    val beforeTf = vm.uiState.value.project.elements.first { it.id == charEl.id }.transformKeyframes.size
    val beforePose = vm.uiState.value.project.elements.first { it.id == charEl.id }.poseKeyframes.size
    val beforeAct = vm.uiState.value.project.elements.first { it.id == charEl.id }.actionKeyframes.size
    val beforeUpper = vm.uiState.value.project.elements.first { it.id == charEl.id }.upperActionKeyframes.size
    val beforeLower = vm.uiState.value.project.elements.first { it.id == charEl.id }.lowerActionKeyframes.size
    val beforeExp = vm.uiState.value.project.elements.first { it.id == charEl.id }.expressionKeyframes.size
    val beforeCam = vm.uiState.value.project.cameraKeyframes.size

    vm.seekTo(2200L)
    vm.selectBone(com.example.studio.model.BoneId.UPPER_ARM_R)
    vm.setSelectedBoneRotationDeg(-35f)
    vm.applyCharacterAction(com.example.studio.model.CharacterAction.WALK)
    vm.setUpperBodyAction(com.example.studio.model.UpperBodyAction.WAVE_HELLO)
    vm.setLowerBodyAction(com.example.studio.model.LowerBodyAction.STAND_STEADY)
    vm.applyCharacterExpression(com.example.studio.model.FacialExpression.HAPPY)
    vm.toggleFlipX()
    vm.updateCameraKeyframeAtPlayhead(panX = 0.2f, zoom = 1.25f)

    val after = vm.uiState.value.project.elements.first { it.id == charEl.id }
    assertEquals("Manual flip must not create new transform keyframe", beforeTf, after.transformKeyframes.size)
    assertTrue("Manual pose must not create new keyframe at 2200ms", after.poseKeyframes.none { kotlin.math.abs(it.timeMs - 2200L) < 100L })
    assertEquals("Manual action must not add keyframe", beforeAct.coerceAtLeast(1), after.actionKeyframes.size)
    assertEquals("Manual upper action must not add keyframe", beforeUpper.coerceAtLeast(1), after.upperActionKeyframes.size)
    assertEquals("Manual lower action must not add keyframe", beforeLower.coerceAtLeast(1), after.lowerActionKeyframes.size)
    assertTrue("Manual upper action must not create keyframe at 2200ms", after.upperActionKeyframes.none { kotlin.math.abs(it.timeMs - 2200L) < 100L })
    assertTrue("Manual lower action must not create keyframe at 2200ms", after.lowerActionKeyframes.none { kotlin.math.abs(it.timeMs - 2200L) < 100L })
    assertTrue("Manual expression must not add keyframe at 2200ms", after.expressionKeyframes.none { kotlin.math.abs(it.timeMs - 2200L) < 100L })
    assertTrue("Manual camera update must not create keyframe at 2200ms", vm.uiState.value.project.cameraKeyframes.none { kotlin.math.abs(it.timeMs - 2200L) < 100L })
    assertTrue("Manual mode should not accumulate extra pose keyframes", after.poseKeyframes.size <= beforePose.coerceAtLeast(1))
    assertTrue("Manual mode should not accumulate extra exp keyframes", after.expressionKeyframes.size <= beforeExp.coerceAtLeast(1))
    assertTrue("Manual mode should not accumulate extra cam keyframes", vm.uiState.value.project.cameraKeyframes.size <= beforeCam.coerceAtLeast(1))

    // Pressing +Key MUST explicitly add a keyframe at playhead 2200ms
    vm.addTransformKeyframeAtPlayhead()
    val afterKey = vm.uiState.value.project.elements.first { it.id == charEl.id }
    assertTrue("+Key must create a transform keyframe at playhead", afterKey.transformKeyframes.any { kotlin.math.abs(it.timeMs - 2200L) < 35L })

    // Built-in human character in 3/4 view (!isFrontView) must have clearly separated arms and legs
    val world = com.example.studio.rig.ChromaToonsRigEngine.computeWorldSkeleton(
      pose = com.example.studio.rig.SkeletonPose(),
      anchorX = 500f,
      anchorY = 800f,
      charHeightPx = 1000f,
      rootRotationDeg = 0f,
      flipX = false,
      flipY = false,
      expression = com.example.studio.model.FacialExpression.IDLE,
      mouthShape = com.example.studio.model.MouthShape.CLOSED,
      isBlinking = false,
      isFrontView = false,
    )
    val armGap = kotlin.math.abs(world.bones[com.example.studio.model.BoneId.UPPER_ARM_R]!!.startX - world.bones[com.example.studio.model.BoneId.UPPER_ARM_L]!!.startX)
    val legGap = kotlin.math.abs(world.bones[com.example.studio.model.BoneId.UPPER_LEG_R]!!.startX - world.bones[com.example.studio.model.BoneId.UPPER_LEG_L]!!.startX)
    assertTrue("Built-in 3/4 view shoulders must be separated (got $armGap)", armGap > 80f)
    assertTrue("Built-in 3/4 view hips must be separated (got $legGap)", legGap > 50f)
  }

  @Test
  fun `direct character edit preserves timeline and look settings with fine micro nudge`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val vm = com.example.studio.ui.StudioViewModel(app)
    val charEl = vm.uiState.value.project.elements.first {
      it.type == com.example.studio.model.StageElementType.CHARACTER
    }
    vm.selectElement(charEl.id)
    assertEquals(com.example.studio.model.GarmentCutStyle.SIDE_SLIT, charEl.rigStyle.garmentCut)

    // Customize Look garment cut + outline
    val updatedStyle = charEl.rigStyle.copy(
      garmentCut = com.example.studio.model.GarmentCutStyle.DOUBLE_SLIT,
      garmentCutDepth = 0.42f,
      showOutline = false,
    )
    vm.updateCharacterStyle(charEl.id, updatedStyle)
    val kfCountBefore = vm.uiState.value.project.elements.first { it.id == charEl.id }.transformKeyframes.size

    // Verify fine micro-nudge step (0.004f instead of 0.015f)
    vm.selectBone(com.example.studio.model.BoneId.UPPER_ARM_L)
    vm.nudgeSelectedBonePositionX(moveRight = true)
    val nudgedOffset = vm.uiState.value.project.elements.first { it.id == charEl.id }.boneXOffsets[com.example.studio.model.BoneId.UPPER_ARM_L] ?: 0f
    assertTrue("Default micro-nudge must be fine (<= 0.005f), got ${kotlin.math.abs(nudgedOffset)}", kotlin.math.abs(nudgedOffset) in 0.003f..0.005f)

    // Open built-in character directly in Character Creator
    vm.openSelectedCharacterInCreator()
    val req = vm.uiState.value.editingCharacterRequest
    assertNotNull("Built-in character must open in Character Creator", req)
    assertEquals(charEl.id, vm.uiState.value.editingStageElementId)

    // Save back from Creator to timeline
    vm.saveOrUpdateCustomCharacter(req!!.copy(name = "Edited Hero"), addToStageNow = true)
    val afterEdit = vm.uiState.value.project.elements.first { it.id == charEl.id }
    assertEquals("Edited Hero", afterEdit.name)
    assertEquals(kfCountBefore, afterEdit.transformKeyframes.size)
    assertEquals(com.example.studio.model.GarmentCutStyle.DOUBLE_SLIT, afterEdit.rigStyle.garmentCut)
    assertEquals(0.42f, afterEdit.rigStyle.garmentCutDepth, 0.001f)
    assertEquals(false, afterEdit.rigStyle.showOutline)
    assertNull(vm.uiState.value.editingStageElementId)
    assertEquals("Edit", com.example.studio.model.BottomSubTool.IK_POSE.label)
  }
}

