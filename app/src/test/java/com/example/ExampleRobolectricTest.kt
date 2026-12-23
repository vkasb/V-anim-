package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.studio.data.LocalProjectRepository
import org.junit.Assert.assertEquals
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
    assertTrue("Right button should shift bone X positive", afterRightOffset > 0.01f)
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
}
