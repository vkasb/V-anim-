package com.example

import com.example.studio.creator.CreatorAnimPreset
import com.example.studio.creator.CreatorBoneKey
import com.example.studio.creator.CreatorCategory
import com.example.studio.creator.CreatorCustomBone
import com.example.studio.creator.CreatorDraft
import com.example.studio.creator.CreatorHistoryStack
import com.example.studio.creator.CreatorRigMath
import com.example.studio.creator.CreatorStorage
import com.example.studio.creator.creatorSlotZIndex
import com.example.studio.model.BoneId
import com.example.studio.model.SpriteSlot
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipInputStream
import kotlin.math.hypot

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CreatorStudioUnitTest {

  @Test
  fun testExactHumanBoneLengthsAndLockedChain() {
    val draft = CreatorDraft(category = CreatorCategory.HUMAN)
    val h = 1000f
    val rig = CreatorRigMath.solveRig(draft, 500f, 900f, h, CreatorAnimPreset.IDLE, 0L)

    fun lenOf(k: CreatorBoneKey): Float {
      val b = rig.bones[k]!!
      return hypot(b.endX - b.startX, b.endY - b.startY)
    }

    assertEquals(255f, lenOf(CreatorBoneKey.TORSO), 0.5f)
    assertEquals(38f, lenOf(CreatorBoneKey.NECK), 0.5f)
    assertEquals(245f, lenOf(CreatorBoneKey.HEAD), 0.5f)
    assertEquals(132f, lenOf(CreatorBoneKey.UPPER_ARM_L), 0.5f)
    assertEquals(122f, lenOf(CreatorBoneKey.LOWER_ARM_L), 0.5f)
    assertEquals(55f, lenOf(CreatorBoneKey.HAND_L), 0.5f)
    assertEquals(155f, lenOf(CreatorBoneKey.UPPER_LEG_L), 0.5f)
    assertEquals(155f, lenOf(CreatorBoneKey.LOWER_LEG_L), 0.5f)
    assertEquals(60f, lenOf(CreatorBoneKey.FOOT_L), 0.5f)

    // Legs remain separated at rest
    assertTrue(rig.bones[CreatorBoneKey.UPPER_LEG_L]!!.startX < rig.bones[CreatorBoneKey.UPPER_LEG_R]!!.startX)
    // Chain locked: neck starts at torso end; head starts at neck end
    val torso = rig.bones[CreatorBoneKey.TORSO]!!
    val neck = rig.bones[CreatorBoneKey.NECK]!!
    val head = rig.bones[CreatorBoneKey.HEAD]!!
    assertEquals(torso.endX, neck.startX, 0.05f)
    assertEquals(torso.endY, neck.startY, 0.05f)
    assertEquals(neck.endX, head.startX, 0.05f)
    assertEquals(neck.endY, head.startY, 0.05f)
  }

  @Test
  fun testClavicleDoesNotRotateUpperArmAndEndpointOnlyClampsScale() {
    val base = CreatorDraft(category = CreatorCategory.HUMAN)
    val baseRig = CreatorRigMath.solveRig(base, 500f, 900f, 800f, CreatorAnimPreset.IDLE, 0L)
    val shifted = base.withBoneRotation(CreatorBoneKey.CLAVICLE_L, 32f)
    val shiftedRig = CreatorRigMath.solveRig(shifted, 500f, 900f, 800f, CreatorAnimPreset.IDLE, 0L)

    // Upper arm keeps same angle (inheritParentRotation = false)
    assertEquals(
      baseRig.bones[CreatorBoneKey.UPPER_ARM_L]!!.angleDeg,
      shiftedRig.bones[CreatorBoneKey.UPPER_ARM_L]!!.angleDeg,
      0.01f,
    )

    // Endpoint drag very far clamps scale <= 3.0 and keeps start point locked
    val armStart = baseRig.bones[CreatorBoneKey.UPPER_ARM_L]!!
    val stretched = CreatorRigMath.solveBoneFromEndpoint(base, CreatorBoneKey.UPPER_ARM_L, baseRig, armStart.startX, armStart.startY + 5000f)
    assertEquals(3.0f, stretched.boneScales[CreatorBoneKey.UPPER_ARM_L]!!, 0.01f)
    val stretchedRig = CreatorRigMath.solveRig(stretched, 500f, 900f, 800f, CreatorAnimPreset.IDLE, 0L)
    assertEquals(armStart.startX, stretchedRig.bones[CreatorBoneKey.UPPER_ARM_L]!!.startX, 0.05f)
    assertEquals(armStart.startY, stretchedRig.bones[CreatorBoneKey.UPPER_ARM_L]!!.startY, 0.05f)
  }

  @Test
  fun testSmartOverlapZOrderAndCustomBoneSafeDelete() {
    val d = CreatorDraft().withFullArmL(true).withFullLegR(true)
    assertTrue(d.isSlotSuppressedByOverlap(SpriteSlot.UPPER_ARM_L))
    assertTrue(d.isSlotSuppressedByOverlap(SpriteSlot.LOWER_ARM_L))
    assertFalse(d.isSlotSuppressedByOverlap(SpriteSlot.FULL_ARM_L))
    assertTrue(d.isSlotSuppressedByOverlap(SpriteSlot.FOOT_R))
    assertFalse(d.isSlotSuppressedByOverlap(SpriteSlot.FULL_LEG_R))

    // Strict back-to-front Z order
    assertTrue(creatorSlotZIndex(SpriteSlot.UPPER_ARM_L) < creatorSlotZIndex(SpriteSlot.UPPER_LEG_L))
    assertTrue(creatorSlotZIndex(SpriteSlot.FOOT_L) < creatorSlotZIndex(SpriteSlot.UPPER_LEG_R))
    assertTrue(creatorSlotZIndex(SpriteSlot.FOOT_R) < creatorSlotZIndex(SpriteSlot.TORSO))
    assertTrue(creatorSlotZIndex(SpriteSlot.TORSO) < creatorSlotZIndex(SpriteSlot.NECK))
    assertTrue(creatorSlotZIndex(SpriteSlot.NECK) < creatorSlotZIndex(SpriteSlot.HEAD))
    assertTrue(creatorSlotZIndex(SpriteSlot.HEAD) < creatorSlotZIndex(SpriteSlot.EYES))
    assertTrue(creatorSlotZIndex(SpriteSlot.EYES) < creatorSlotZIndex(SpriteSlot.HAIR))
    assertTrue(creatorSlotZIndex(SpriteSlot.HAIR) < creatorSlotZIndex(SpriteSlot.UPPER_ARM_R))
    assertTrue(creatorSlotZIndex(SpriteSlot.HAND_R) < creatorSlotZIndex(SpriteSlot.JOINED_ARMS))

    // Deleting parent custom bone re-parents child safely
    val p = CreatorCustomBone(id = "parent1", name = "Cape", parentBone = BoneId.TORSO)
    val c = CreatorCustomBone(id = "child1", name = "Tip", parentBone = BoneId.TORSO, parentCustomBoneId = "parent1")
    val after = d.copy(customBones = listOf(p, c)).deleteCustomBoneSafe("parent1")
    assertEquals(1, after.customBones.size)
    assertNull(after.customBones.first().parentCustomBoneId)
    assertEquals(BoneId.TORSO, after.customBones.first().parentBone)
  }

  @Test
  fun testHistoryStack25StepsAndExportHidesEyes() {
    val stack = CreatorHistoryStack<Int>(25)
    for (i in 1..30) stack.push(i)
    var cur = 31
    var undoCount = 0
    while (stack.canUndo) {
      cur = stack.undo(cur)!!
      undoCount++
    }
    assertEquals(25, undoCount)
    assertEquals(6, cur)
    assertEquals(7, stack.redo(cur))

    val tmpDir = File(System.getProperty("java.io.tmpdir"), "creator_test_${System.nanoTime()}").apply { mkdirs() }
    try {
      val fakePng = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
      val headFile = File(tmpDir, "head.png").apply { writeBytes(fakePng) }
      val eyesFile = File(tmpDir, "eyes.png").apply { writeBytes(fakePng) }

      val draft = CreatorDraft(name = "Raju", faceAlreadyHasEyes = true)
        .withUpdatedPart(SpriteSlot.HEAD) { it.copy(imagePath = headFile.absolutePath) }
        .withUpdatedPart(SpriteSlot.EYES) { it.copy(imagePath = eyesFile.absolutePath) }

      val out = ByteArrayOutputStream()
      val res = CreatorStorage.exportCharacterZipV4(draft, "Raju", faceHasEyes = true, out)
      assertTrue(res.isSuccess)

      var manifestText: String? = null
      ZipInputStream(ByteArrayInputStream(out.toByteArray())).use { zis ->
        var e = zis.nextEntry
        while (e != null) {
          assertFalse("EYES PNG must not be exported when faceAlreadyHasEyes is ON", e.name.contains("_eyes"))
          if (e.name == "manifest.json") manifestText = zis.readBytes().toString(Charsets.UTF_8)
          e = zis.nextEntry
        }
      }
      assertNotNull(manifestText)
      val mo = JSONObject(manifestText!!)
      assertEquals(4, mo.getInt("version"))
      assertEquals(1, mo.getJSONArray("parts").length())
      assertEquals("HEAD", mo.getJSONArray("parts").getJSONObject(0).getString("slot"))
      assertTrue(mo.has("frontView"))
      assertTrue(mo.has("sideView"))
    } finally {
      tmpDir.deleteRecursively()
    }
  }
}
