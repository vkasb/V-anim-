package com.example

import androidx.compose.ui.geometry.Offset
import com.example.studio.rigforge.data.ManifestSerializer
import com.example.studio.rigforge.model.BoneId
import com.example.studio.rigforge.model.CustomBoneConfig
import com.example.studio.rigforge.model.PartSlot
import com.example.studio.rigforge.model.PreviewAnim
import com.example.studio.rigforge.model.RigTemplates
import com.example.studio.rigforge.model.SceneConfig
import com.example.studio.rigforge.model.SmartOverlap
import com.example.studio.rigforge.model.StudioCategory
import com.example.studio.rigforge.model.VehicleProject
import com.example.studio.rigforge.model.ViewRigData
import com.example.studio.rigforge.model.ViewSide
import com.example.studio.rigforge.rig.RigEngine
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
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RigForgeUnitTest {

    @Test
    fun smartOverlap_hidesSplitPartsWhenFullEnabled_andViceVersa() {
        val initial = RigTemplates.defaultParts(StudioCategory.HUMAN)
        val withFullArmL = SmartOverlap.applySmartOverlap(
            parts = initial.map { if (it.slot == PartSlot.FULL_ARM_L) it.copy(visible = true) else it },
            changedSlot = PartSlot.FULL_ARM_L,
            isNowVisible = true,
        )
        assertTrue(withFullArmL.first { it.slot == PartSlot.FULL_ARM_L }.visible)
        assertFalse(withFullArmL.first { it.slot == PartSlot.UPPER_ARM_L }.visible)
        assertFalse(withFullArmL.first { it.slot == PartSlot.LOWER_ARM_L }.visible)
        assertFalse(withFullArmL.first { it.slot == PartSlot.HAND_L }.visible)

        val backToSplit = SmartOverlap.applySmartOverlap(
            parts = withFullArmL.map { if (it.slot == PartSlot.LOWER_ARM_L) it.copy(visible = true) else it },
            changedSlot = PartSlot.LOWER_ARM_L,
            isNowVisible = true,
        )
        assertFalse(backToSplit.first { it.slot == PartSlot.FULL_ARM_L }.visible)
        assertTrue(backToSplit.first { it.slot == PartSlot.LOWER_ARM_L }.visible)
    }

    @Test
    fun rigEngine_rotatesChildOffsetsInParentLocalFrame() {
        val base = RigTemplates.createProject(StudioCategory.HUMAN).sideView
        val rigHeight = 400f
        val anchor = Offset(200f, 200f)

        val unrotated = RigEngine.solveRig(
            viewRig = base.copy(boneRotations = mapOf(BoneId.TORSO to 0f)),
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            anchorOrigin = anchor,
            rigHeightPx = rigHeight,
            anim = PreviewAnim.IDLE,
            timeSec = 0f,
            applyAnimation = false,
        )
        val rotated90 = RigEngine.solveRig(
            viewRig = base.copy(boneRotations = mapOf(BoneId.TORSO to 90f)),
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            anchorOrigin = anchor,
            rigHeightPx = rigHeight,
            anim = PreviewAnim.IDLE,
            timeSec = 0f,
            applyAnimation = false,
        )

        val torsoOrigin = unrotated.bones[BoneId.TORSO]!!.origin
        val neckVec0 = unrotated.bones[BoneId.NECK]!!.origin - torsoOrigin
        val neckVec90 = rotated90.bones[BoneId.NECK]!!.origin - torsoOrigin

        // Rotating torso by +90° CW must map (x, y) -> (-y, x)
        assertTrue("Expected x to rotate from -y", abs(neckVec90.x - (-neckVec0.y)) < 0.5f)
        assertTrue("Expected y to rotate from x", abs(neckVec90.y - neckVec0.x) < 0.5f)
    }

    @Test
    fun rigEngine_appliesFullLimbPartOffsetInBoneLocalFrame() {
        val base = RigTemplates.createProject(StudioCategory.HUMAN).sideView.updatePart(PartSlot.FULL_ARM_L) {
            it.copy(visible = true, offsetXNorm = 0.0f, offsetYNorm = 0.1f)
        }.setBoneRotation(BoneId.UPPER_ARM_L, 90f)

        val solved = RigEngine.solveRig(
            viewRig = base,
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset(200f, 200f),
            rigHeightPx = 400f,
            anim = PreviewAnim.IDLE,
            timeSec = 0f,
            applyAnimation = false,
        )
        val bone = solved.bones[BoneId.UPPER_ARM_L]!!
        val part = base.getPart(PartSlot.FULL_ARM_L)
        val projected = solved.projectPartOrigin(part)
        val delta = projected - bone.origin
        // Offset magnitude must stay exactly 0.1 * 400 * 0.45 = 18px and follow bone rotation
        assertTrue(abs(delta.getDistance() - 18f) < 0.5f)
        assertTrue(abs(delta.x) > 15f) // Rotated horizontally near 90°
    }

    @Test
    fun manifestV4_matchesExactSchemaAndPathRules() {
        val project = RigTemplates.createProject(StudioCategory.HUMAN).copy(
            name = "Raju",
            roleTag = "Hero",
            defaultFrontView = false,
        ).updateView(ViewSide.SIDE) { view ->
            view.updatePart(PartSlot.HEAD) { it.copy(localAssetId = "head_id_1", useVectorFallback = false) }
                .setBoneScale(BoneId.HEAD, 5.0f) // Must clamp to 3.0
                .copy(
                    customBones = listOf(
                        CustomBoneConfig(id = "cb1", name = "Scarf", parentBone = BoneId.NECK, localAssetId = "scarf_id")
                    )
                )
        }.updateView(ViewSide.FRONT) { view ->
            view.updatePart(PartSlot.HEAD) { it.copy(localAssetId = "front_head_id", useVectorFallback = false) }
        }

        val result = ManifestSerializer.buildCharacterManifestV4(project)
        val json = JSONObject(result.manifestJson)
        assertEquals("CHARACTER", json.getString("packType"))
        assertEquals(4, json.getInt("version"))
        assertEquals("Raju", json.getString("name"))
        assertEquals("HUMAN", json.getString("categoryKind"))
        assertFalse(json.getBoolean("defaultFrontView"))
        assertEquals(2, json.getJSONArray("availableViews").length())
        assertEquals(ViewRigData.MAX_BONE_SCALE.toDouble(), json.getJSONObject("boneScales").getDouble("HEAD"), 0.001)

        // Check exact file path conventions
        val entryPaths = result.assetEntries.map { it.first }
        assertTrue(entryPaths.any { it == "assets/part_0_head.png" })
        assertTrue(entryPaths.any { it == "assets/cbone_0.png" })
        assertTrue(entryPaths.any { it == "assets/front/part_0_head.png" })
        assertTrue(entryPaths.any { it == "assets/side/part_0_head.png" })
        assertTrue(entryPaths.none { it.contains("..") || it.contains("\\") })

        // Verify Scene v1 manifest
        val sceneJson = JSONObject(ManifestSerializer.buildSceneManifestV1(SceneConfig(name = "Market")))
        assertEquals("SCENE", sceneJson.getString("packType"))
        assertEquals(1, sceneJson.getInt("version"))
        assertEquals("assets/scene_bg.png", sceneJson.getString("assetEntry"))

        // Verify Vehicle config JSON
        val (vehJsonStr, vehEntries) = ManifestSerializer.buildVehicleConfigJson(
            VehicleProject(name = "Jeep", bodyAssetId = "body_asset")
        )
        val vehJson = JSONObject(vehJsonStr)
        assertEquals("Jeep", vehJson.getString("name"))
        assertEquals("body.png", vehJson.getString("bodyImage"))
        assertTrue(vehEntries.any { it.first == "body.png" })
    }

    @Test
    fun rigEngine_chainsChildStartToParentEndWhenResized() {
        val base = RigTemplates.createProject(StudioCategory.HUMAN).sideView
            .setBoneScale(BoneId.UPPER_ARM_L, 1.85f)
            .setBoneRotation(BoneId.UPPER_ARM_L, 35f)
            .setBoneScale(BoneId.LOWER_ARM_L, 1.4f)
            .setBoneRotation(BoneId.LOWER_ARM_L, -25f)

        val solved = RigEngine.solveRig(
            viewRig = base,
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset(200f, 200f),
            rigHeightPx = 400f,
            anim = PreviewAnim.IDLE,
            timeSec = 0f,
            applyAnimation = false,
        )

        val upperEnd = solved.bones[BoneId.UPPER_ARM_L]!!.end
        val lowerStart = solved.bones[BoneId.LOWER_ARM_L]!!.origin
        assertTrue("LOWER_ARM_L must stay attached to UPPER_ARM_L end", (lowerStart - upperEnd).getDistance() < 0.5f)

        val lowerEnd = solved.bones[BoneId.LOWER_ARM_L]!!.end
        val handStart = solved.bones[BoneId.HAND_L]!!.origin
        assertTrue("HAND_L must stay attached to LOWER_ARM_L end", (handStart - lowerEnd).getDistance() < 0.5f)
    }

    @Test
    fun rigEngine_endpointDragMovesBoneTipAndChildJointTogether() {
        val base = RigTemplates.createProject(StudioCategory.HUMAN).sideView
        val solvedBefore = RigEngine.solveRig(
            viewRig = base,
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset(200f, 300f),
            rigHeightPx = 400f,
            anim = PreviewAnim.IDLE,
            timeSec = 0f,
            applyAnimation = false,
        )

        val desiredTip = solvedBefore.bones[BoneId.TORSO]!!.end + Offset(28f, -32f)
        val (newScale, newRot) = RigEngine.solveEndpointToScaleAndRotation(
            boneId = BoneId.TORSO,
            newTipScreenPos = desiredTip,
            solvedRig = solvedBefore,
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
        )!!

        val updated = base.setBoneScale(BoneId.TORSO, newScale).setBoneRotation(BoneId.TORSO, newRot)
        val solvedAfter = RigEngine.solveRig(
            viewRig = updated,
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset(200f, 300f),
            rigHeightPx = 400f,
            anim = PreviewAnim.IDLE,
            timeSec = 0f,
            applyAnimation = false,
        )

        val torsoAfter = solvedAfter.bones[BoneId.TORSO]!!
        val neckAfter = solvedAfter.bones[BoneId.NECK]!!
        assertTrue("TORSO tip should match dragged tip", (torsoAfter.end - desiredTip).getDistance() < 1.0f)
        assertTrue("NECK origin must stay locked to TORSO tip", (neckAfter.origin - torsoAfter.end).getDistance() < 0.5f)
        assertTrue(
            "TORSO start must stay locked",
            (torsoAfter.origin - solvedBefore.bones[BoneId.TORSO]!!.origin).getDistance() < 0.5f,
        )
    }

    @Test
    fun rigEngine_connectorBonesChainShouldersAndHipsWithoutSpinningLimbs() {
        val base = RigTemplates.createProject(StudioCategory.HUMAN).sideView
        val solvedBefore = RigEngine.solveRig(
            viewRig = base,
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset(200f, 300f),
            rigHeightPx = 400f,
            anim = PreviewAnim.IDLE,
            timeSec = 0f,
            applyAnimation = false,
        )

        // Verify initial zero-gap continuity on both shoulders and hips
        val torsoEnd = solvedBefore.bones[BoneId.TORSO]!!.end
        assertTrue((solvedBefore.bones[BoneId.CLAVICLE_L]!!.origin - torsoEnd).getDistance() < 0.5f)
        assertTrue((solvedBefore.bones[BoneId.CLAVICLE_R]!!.origin - torsoEnd).getDistance() < 0.5f)
        assertTrue((solvedBefore.bones[BoneId.UPPER_ARM_L]!!.origin - solvedBefore.bones[BoneId.CLAVICLE_L]!!.end).getDistance() < 0.5f)
        assertTrue((solvedBefore.bones[BoneId.UPPER_ARM_R]!!.origin - solvedBefore.bones[BoneId.CLAVICLE_R]!!.end).getDistance() < 0.5f)

        val rootOrigin = solvedBefore.bones[BoneId.ROOT]!!.origin
        val expectedHipStart = rootOrigin + Offset(0f, RigEngine.LEG_HIP_Y_OFFSET_NORM * 400f)
        assertTrue((solvedBefore.bones[BoneId.HIP_L]!!.origin - expectedHipStart).getDistance() < 0.5f)
        assertTrue((solvedBefore.bones[BoneId.HIP_R]!!.origin - expectedHipStart).getDistance() < 0.5f)
        assertTrue((solvedBefore.bones[BoneId.UPPER_LEG_L]!!.origin - solvedBefore.bones[BoneId.HIP_L]!!.end).getDistance() < 0.5f)
        assertTrue((solvedBefore.bones[BoneId.UPPER_LEG_R]!!.origin - solvedBefore.bones[BoneId.HIP_R]!!.end).getDistance() < 0.5f)

        // Drag CLAVICLE_R endpoint outward: UPPER_ARM_R origin must follow while keeping its world angle!
        val desiredShoulder = solvedBefore.bones[BoneId.CLAVICLE_R]!!.end + Offset(30f, -10f)
        val (clavScale, clavRot) = RigEngine.solveEndpointToScaleAndRotation(
            boneId = BoneId.CLAVICLE_R,
            newTipScreenPos = desiredShoulder,
            solvedRig = solvedBefore,
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
        )!!
        val solvedAfter = RigEngine.solveRig(
            viewRig = base.setBoneScale(BoneId.CLAVICLE_R, clavScale).setBoneRotation(BoneId.CLAVICLE_R, clavRot),
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset(200f, 300f),
            rigHeightPx = 400f,
            anim = PreviewAnim.IDLE,
            timeSec = 0f,
            applyAnimation = false,
        )
        assertTrue((solvedAfter.bones[BoneId.CLAVICLE_R]!!.end - desiredShoulder).getDistance() < 1.0f)
        assertTrue((solvedAfter.bones[BoneId.UPPER_ARM_R]!!.origin - solvedAfter.bones[BoneId.CLAVICLE_R]!!.end).getDistance() < 0.5f)
        assertEquals(
            solvedBefore.bones[BoneId.UPPER_ARM_R]!!.worldFrameAngleDeg,
            solvedAfter.bones[BoneId.UPPER_ARM_R]!!.worldFrameAngleDeg,
            0.05f,
        )

        // Drag HIP_L endpoint: UPPER_LEG_L follows without detaching or spinning sideways
        val desiredHip = solvedBefore.bones[BoneId.HIP_L]!!.end + Offset(-20f, 12f)
        val (hipScale, hipRot) = RigEngine.solveEndpointToScaleAndRotation(
            boneId = BoneId.HIP_L,
            newTipScreenPos = desiredHip,
            solvedRig = solvedBefore,
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
        )!!
        val solvedHipAfter = RigEngine.solveRig(
            viewRig = base.setBoneScale(BoneId.HIP_L, hipScale).setBoneRotation(BoneId.HIP_L, hipRot),
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset(200f, 300f),
            rigHeightPx = 400f,
            anim = PreviewAnim.IDLE,
            timeSec = 0f,
            applyAnimation = false,
        )
        assertTrue((solvedHipAfter.bones[BoneId.HIP_L]!!.end - desiredHip).getDistance() < 1.0f)
        assertTrue((solvedHipAfter.bones[BoneId.UPPER_LEG_L]!!.origin - solvedHipAfter.bones[BoneId.HIP_L]!!.end).getDistance() < 0.5f)
        assertEquals(
            solvedBefore.bones[BoneId.UPPER_LEG_L]!!.worldFrameAngleDeg,
            solvedHipAfter.bones[BoneId.UPPER_LEG_L]!!.worldFrameAngleDeg,
            0.05f,
        )
    }

    @Test
    fun partLayerOrder_swappedLabelsAndFlippedTorsoZOrder() {
        // Viewer-left (*_L) is anatomically Right (in front); viewer-right (*_R) is anatomically Left (behind)
        assertEquals("Upper Arm R", PartSlot.UPPER_ARM_L.displayName)
        assertEquals("Upper Arm L", PartSlot.UPPER_ARM_R.displayName)
        assertEquals("Shoulder R", BoneId.CLAVICLE_L.displayName)
        assertEquals("Shoulder L", BoneId.CLAVICLE_R.displayName)
        assertEquals("SHR", BoneId.CLAVICLE_L.shortCode)
        assertEquals("SHL", BoneId.CLAVICLE_R.shortCode)
        assertEquals("Foot R", PartSlot.FOOT_L.displayName)
        assertEquals("Foot L", PartSlot.FOOT_R.displayName)

        val farArmMax = listOf(
            PartSlot.UPPER_ARM_R, PartSlot.LOWER_ARM_R, PartSlot.FULL_ARM_R, PartSlot.HAND_R
        ).maxOf { it.defaultLayer }
        val farLegMin = listOf(
            PartSlot.UPPER_LEG_R, PartSlot.LOWER_LEG_R, PartSlot.FULL_LEG_R, PartSlot.FOOT_R
        ).minOf { it.defaultLayer }
        val farLegMax = listOf(
            PartSlot.UPPER_LEG_R, PartSlot.LOWER_LEG_R, PartSlot.FULL_LEG_R, PartSlot.FOOT_R
        ).maxOf { it.defaultLayer }
        val nearLegMin = listOf(
            PartSlot.UPPER_LEG_L, PartSlot.LOWER_LEG_L, PartSlot.FULL_LEG_L, PartSlot.FOOT_L
        ).minOf { it.defaultLayer }
        val nearArmMin = listOf(
            PartSlot.UPPER_ARM_L, PartSlot.LOWER_ARM_L, PartSlot.FULL_ARM_L, PartSlot.HAND_L
        ).minOf { it.defaultLayer }

        assertTrue("Far arm (displayed Left) must be behind far leg", farArmMax < farLegMin)
        assertTrue("Far leg (displayed Left) must be behind near leg", farLegMax < nearLegMin)
        assertTrue("Near leg (displayed Right) must be behind torso", PartSlot.FOOT_L.defaultLayer < PartSlot.TORSO.defaultLayer)
        assertTrue("Near arm (displayed Right) must be in front of torso", nearArmMin > PartSlot.TORSO.defaultLayer)
        assertTrue("Near arm must be in front of hair", nearArmMin > PartSlot.HAIR.defaultLayer)
    }

    @Test
    fun humanRestPose_legsDoNotCross_andFacePartsAlignVertically() {
        val project = RigTemplates.createProject(StudioCategory.HUMAN)
        val solved = RigEngine.solveRig(
            viewRig = project.sideView,
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset(200f, 300f),
            rigHeightPx = 400f,
            anim = PreviewAnim.IDLE,
            timeSec = 0f,
            applyAnimation = false,
        )

        // Left leg stays strictly to the left of right leg along hip, knee, and ankle
        assertTrue(solved.bones[BoneId.HIP_L]!!.end.x < solved.bones[BoneId.HIP_R]!!.end.x)
        assertTrue(solved.bones[BoneId.UPPER_LEG_L]!!.end.x < solved.bones[BoneId.UPPER_LEG_R]!!.end.x)
        assertTrue(solved.bones[BoneId.LOWER_LEG_L]!!.end.x < solved.bones[BoneId.LOWER_LEG_R]!!.end.x)

        // Face parts vertical order: crown (HEAD.end) above Eyes (-0.56 * len) above Mouth (-0.25 * len) above Chin/Neck (HEAD.origin)
        val crownY = solved.bones[BoneId.HEAD]!!.end.y
        val eyesY = solved.projectPartOrigin(project.sideView.getPart(PartSlot.EYES)).y
        val mouthY = solved.projectPartOrigin(project.sideView.getPart(PartSlot.MOUTH)).y
        val neckY = solved.bones[BoneId.HEAD]!!.origin.y
        assertTrue("Crown ($crownY) should sit above Eyes ($eyesY)", crownY < eyesY)
        assertTrue("Eyes ($eyesY) should sit above Mouth ($mouthY)", eyesY < mouthY)
        assertTrue("Mouth ($mouthY) should sit above Chin/Neck ($neckY)", mouthY < neckY)
    }

    @Test
    fun customBones_chainFromParentEnd_andSerializeCleanly() {
        val cb1 = CustomBoneConfig(
            id = "chain_1",
            name = "Link 1",
            parentBone = BoneId.HEAD,
            parentCustomBoneId = null,
            attachToParentEnd = true,
            lengthNorm = 0.12f,
            angleDeg = 20f,
        )
        val cb2 = CustomBoneConfig(
            id = "chain_2",
            name = "Link 2",
            parentBone = BoneId.HEAD,
            parentCustomBoneId = "chain_1",
            attachToParentEnd = true,
            lengthNorm = 0.10f,
            angleDeg = 30f,
        )
        val project = RigTemplates.createProject(StudioCategory.HUMAN).updateView(ViewSide.SIDE) {
            it.copy(customBones = listOf(cb1, cb2))
        }
        val solved = RigEngine.solveRig(
            viewRig = project.sideView,
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset(200f, 300f),
            rigHeightPx = 400f,
            anim = PreviewAnim.IDLE,
            timeSec = 0f,
            applyAnimation = false,
        )
        val s1 = solved.customBones.first { it.config.id == "chain_1" }
        val s2 = solved.customBones.first { it.config.id == "chain_2" }
        assertTrue("Link 1 must attach to HEAD.end", (s1.origin - solved.bones[BoneId.HEAD]!!.end).getDistance() < 0.5f)
        assertTrue("Link 2 must attach to Link 1.end", (s2.origin - s1.end).getDistance() < 0.5f)

        // Serialization round-trip preserves chaining metadata
        val manifest = ManifestSerializer.buildCharacterManifestV4(project)
        val parsed = ManifestSerializer.parseCharacterManifest(manifest.manifestJson) { null }
        val p2 = parsed.sideView.customBones.first { it.id == "chain_2" }
        assertEquals("chain_1", p2.parentCustomBoneId)
        assertTrue(p2.attachToParentEnd)
    }

    @Test
    fun targetAppExactConstants_boneLengthsDrawFormulasPivotsAndEyesHygiene() {
        val h = 1000f
        val hipY = 500f
        val project = RigTemplates.createProject(StudioCategory.HUMAN)
        val solved = RigEngine.solveRig(
            viewRig = project.sideView,
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset(500f, hipY),
            rigHeightPx = h,
            anim = PreviewAnim.IDLE,
            timeSec = 0f,
            applyAnimation = false,
        )

        // 1. Exact human bone lengths & zero waist gap
        assertEquals(0.255f * h, solved.bones[BoneId.TORSO]!!.lengthPx, 0.05f)
        assertEquals(0.038f * h, solved.bones[BoneId.NECK]!!.lengthPx, 0.05f)
        assertEquals(0.245f * h, solved.bones[BoneId.HEAD]!!.lengthPx, 0.05f)
        assertEquals(0.132f * h, solved.bones[BoneId.UPPER_ARM_L]!!.lengthPx, 0.05f)
        assertEquals(0.122f * h, solved.bones[BoneId.LOWER_ARM_L]!!.lengthPx, 0.05f)
        assertEquals(0.055f * h, solved.bones[BoneId.HAND_L]!!.lengthPx, 0.05f)
        assertEquals(0.155f * h, solved.bones[BoneId.UPPER_LEG_L]!!.lengthPx, 0.05f)
        assertEquals(0.155f * h, solved.bones[BoneId.LOWER_LEG_L]!!.lengthPx, 0.05f)
        assertEquals(0.060f * h, solved.bones[BoneId.FOOT_L]!!.lengthPx, 0.05f)
        assertEquals(hipY, solved.bones[BoneId.TORSO]!!.origin.y, 0.05f)
        assertEquals(hipY + 0.01f * h, solved.bones[BoneId.HIP_L]!!.origin.y, 0.05f)

        // 2. Exact single-part draw formulas (including EYES/MOUTH cy & bitmap aspect/scale clamping)
        val headLen = solved.bones[BoneId.HEAD]!!.lengthPx
        val eyesMetrics = RigEngine.computePartDrawMetrics(
            part = project.sideView.getPart(PartSlot.EYES).copy(offsetXNorm = 0.2f, offsetYNorm = -0.1f, scale = 20f),
            solved = solved,
            category = StudioCategory.HUMAN,
            bitmapWidth = 500,
            bitmapHeight = 100, // 5.0 clamped to 4.0
        )!!
        assertEquals(headLen * 0.62f * 12.0f, eyesMetrics.drawH, 0.1f)
        assertEquals(eyesMetrics.drawH * 4.0f, eyesMetrics.drawW, 0.1f)
        assertEquals(-headLen * 0.56f, eyesMetrics.anchorCy, 0.05f)
        assertEquals(0.2f * h * 0.45f, eyesMetrics.shiftX, 0.05f)
        assertEquals(-0.1f * h * 0.45f, eyesMetrics.shiftY, 0.05f)
        assertEquals(0f, eyesMetrics.alignAngleDeg, 0.05f) // HEAD straight up (-90 + 90 = 0)

        val mouthMetrics = RigEngine.computePartDrawMetrics(
            part = project.sideView.getPart(PartSlot.MOUTH),
            solved = solved,
            category = StudioCategory.HUMAN,
        )!!
        assertEquals(-headLen * 0.25f, mouthMetrics.anchorCy, 0.05f)
        assertEquals(headLen * 0.44f, mouthMetrics.drawH, 0.05f)

        // 3. Exact multi-bone mesh draw heights
        val dhoti = RigEngine.computePartDrawMetrics(
            part = project.sideView.getPart(PartSlot.DHOTI_LEGS),
            solved = solved,
            category = StudioCategory.HUMAN,
        )!!
        val expectedMid = (solved.bones[BoneId.UPPER_LEG_L]!!.origin + solved.bones[BoneId.UPPER_LEG_R]!!.origin) * 0.5f
        assertTrue((dhoti.anchorPos - expectedMid).getDistance() < 0.05f)
        assertEquals((0.155f + 0.155f) * h * 1.18f, dhoti.drawH, 0.1f)

        val dhotiSeated = RigEngine.computePartDrawMetrics(
            part = project.sideView.getPart(PartSlot.DHOTI_LEGS_SEATED),
            solved = solved,
            category = StudioCategory.HUMAN,
        )!!
        assertEquals((0.155f + 0.155f) * h * 0.78f, dhotiSeated.drawH, 0.1f)

        val fullArm = RigEngine.computePartDrawMetrics(
            part = project.sideView.getPart(PartSlot.FULL_ARM_L),
            solved = solved,
            category = StudioCategory.HUMAN,
        )!!
        assertEquals((0.132f + 0.122f + 0.055f) * h * 1.12f, fullArm.drawH, 0.1f)

        // 4. Exact defaultPivot() & zero default offsets
        assertEquals(0.85f, PartSlot.HEAD.defaultPivotY, 0.001f)
        assertEquals(0.45f, PartSlot.HAIR.defaultPivotY, 0.001f)
        assertEquals(0.88f, PartSlot.NECK.defaultPivotY, 0.001f)
        assertEquals(0.88f, PartSlot.TORSO.defaultPivotY, 0.001f)
        assertEquals(0.08f, PartSlot.DHOTI_LEGS.defaultPivotY, 0.001f)
        assertEquals(0.18f, PartSlot.DHOTI_LEGS_SEATED.defaultPivotY, 0.001f)
        assertEquals(0.06f, PartSlot.FULL_ARM_L.defaultPivotY, 0.001f)
        assertEquals(0.06f, PartSlot.FULL_LEG_R.defaultPivotY, 0.001f)
        assertEquals(0.20f, PartSlot.HAND_L.defaultPivotY, 0.001f)
        assertEquals(0.35f, PartSlot.FOOT_L.defaultPivotX, 0.001f)
        assertEquals(0.45f, PartSlot.FOOT_L.defaultPivotY, 0.001f)
        assertEquals(0.14f, PartSlot.UPPER_ARM_L.defaultPivotY, 0.001f)
        assertTrue(project.sideView.parts.all { it.offsetXNorm == 0f && it.offsetYNorm == 0f })

        // 5. headIncludesEyes suppresses separate EYES PNG on export
        val withFaceEyes = project.copy(headIncludesEyes = true).updateView(ViewSide.SIDE) { view ->
            view.updatePart(PartSlot.HEAD) { it.copy(localAssetId = "face_png", useVectorFallback = false) }
                .updatePart(PartSlot.EYES) { it.copy(localAssetId = "eyes_png", visible = true, useVectorFallback = false) }
        }.let { it.copy(frontView = it.sideView) }

        val manifest = ManifestSerializer.buildCharacterManifestV4(withFaceEyes)
        assertTrue(manifest.assetEntries.none { it.first.contains("eyes") })
        val json = JSONObject(manifest.manifestJson)
        assertTrue(json.getBoolean("headIncludesEyes"))
        val parts = json.getJSONArray("parts")
        val eyesObj = (0 until parts.length()).map { parts.getJSONObject(it) }.first { it.getString("slot") == "EYES" }
        assertFalse(eyesObj.getBoolean("visible"))
        assertEquals("", eyesObj.getString("assetEntry"))
    }

    @Test
    fun creatorToAnimator_exactRestAndConnectorBonePositionsMatch() {
        val h = 600f
        val extraScales = mapOf("CLAVICLE_L" to 1.35f, "CLAVICLE_R" to 1.2f, "HIP_L" to 1.4f, "HIP_R" to 1.15f)
        val extraRots = mapOf("CLAVICLE_L" to 12f, "CLAVICLE_R" to -8f, "HIP_L" to -5f, "HIP_R" to 10f)
        val boneScales = mapOf(
            BoneId.TORSO to 1.05f,
            BoneId.UPPER_ARM_L to 1.12f,
            BoneId.UPPER_LEG_R to 0.94f,
        )
        val boneRots = mapOf(
            BoneId.TORSO to 6f,
            BoneId.UPPER_ARM_L to -14f,
            BoneId.LOWER_ARM_R to 18f,
            BoneId.UPPER_LEG_L to 9f,
        )

        val creatorRig = RigTemplates.createProject(StudioCategory.HUMAN).sideView.copy(
            boneScales = boneScales + extraScales.mapKeys { BoneId.valueOf(it.key) },
            boneRotations = boneRots + extraRots.mapKeys { BoneId.valueOf(it.key) },
        )
        val hipBaseY = -0.355f * h
        val creatorSolved = RigEngine.solveRig(
            viewRig = creatorRig,
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset(0f, hipBaseY),
            rigHeightPx = h,
            anim = PreviewAnim.IDLE,
            timeSec = 0f,
            applyAnimation = false,
        )

        val animBoneScales = mapOf(
            com.example.studio.model.BoneId.TORSO to 1.05f,
            com.example.studio.model.BoneId.UPPER_ARM_L to 1.12f,
            com.example.studio.model.BoneId.UPPER_LEG_R to 0.94f,
        )
        val animBoneRots = mapOf(
            com.example.studio.model.BoneId.TORSO to 6f,
            com.example.studio.model.BoneId.UPPER_ARM_L to -14f,
            com.example.studio.model.BoneId.LOWER_ARM_R to 18f,
            com.example.studio.model.BoneId.UPPER_LEG_L to 9f,
        )
        val animWorld = com.example.studio.rig.ChromaToonsRigEngine.computeWorldSkeleton(
            anchorX = 0f,
            anchorY = 0f,
            charHeightPx = h,
            rootRotationDeg = 0f,
            flipX = false,
            flipY = false,
            pose = com.example.studio.rig.SkeletonPose(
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
            ),
            expression = com.example.studio.model.FacialExpression.IDLE,
            mouthShape = com.example.studio.model.MouthShape.CLOSED,
            isBlinking = false,
            boneScales = animBoneScales,
            boneRotations = animBoneRots,
            useCreatorExactRig = true,
            extraBoneScales = extraScales,
            extraBoneRotations = extraRots,
        )

        val pairs = listOf(
            BoneId.TORSO to com.example.studio.model.BoneId.TORSO,
            BoneId.NECK to com.example.studio.model.BoneId.NECK,
            BoneId.HEAD to com.example.studio.model.BoneId.HEAD,
            BoneId.UPPER_ARM_L to com.example.studio.model.BoneId.UPPER_ARM_L,
            BoneId.LOWER_ARM_L to com.example.studio.model.BoneId.LOWER_ARM_L,
            BoneId.HAND_L to com.example.studio.model.BoneId.HAND_L,
            BoneId.UPPER_ARM_R to com.example.studio.model.BoneId.UPPER_ARM_R,
            BoneId.LOWER_ARM_R to com.example.studio.model.BoneId.LOWER_ARM_R,
            BoneId.HAND_R to com.example.studio.model.BoneId.HAND_R,
            BoneId.UPPER_LEG_L to com.example.studio.model.BoneId.UPPER_LEG_L,
            BoneId.LOWER_LEG_L to com.example.studio.model.BoneId.LOWER_LEG_L,
            BoneId.FOOT_L to com.example.studio.model.BoneId.FOOT_L,
            BoneId.UPPER_LEG_R to com.example.studio.model.BoneId.UPPER_LEG_R,
            BoneId.LOWER_LEG_R to com.example.studio.model.BoneId.LOWER_LEG_R,
            BoneId.FOOT_R to com.example.studio.model.BoneId.FOOT_R,
        )

        for ((cId, aId) in pairs) {
            val cb = creatorSolved.bones[cId]!!
            val ab = animWorld.bones[aId]!!
            assertEquals("${cId.name} startX", cb.origin.x, ab.startX, 0.5f)
            assertEquals("${cId.name} startY", cb.origin.y, ab.startY, 0.5f)
            assertEquals("${cId.name} endX", cb.end.x, ab.endX, 0.5f)
            assertEquals("${cId.name} endY", cb.end.y, ab.endY, 0.5f)
        }
    }

    @Test
    fun rotateOnlyBoneDrag_clampsJitterAndPreservesScale() {
        val rig = RigTemplates.createProject(StudioCategory.HUMAN).sideView
        val solved = RigEngine.solveRig(
            viewRig = rig,
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset(200f, 300f),
            rigHeightPx = 400f,
            anim = PreviewAnim.IDLE,
            timeSec = 0f,
            applyAnimation = false,
        )
        val arm = solved.bones[BoneId.UPPER_ARM_R]!!
        // Too close to origin -> ignored to prevent wild flipping
        assertEquals(
            null,
            RigEngine.solveBoneRotationOnly(
                BoneId.UPPER_ARM_R,
                arm.origin + Offset(2f, 2f),
                arm.origin + Offset(-3f, 4f),
                solved,
                currentUserRotDeg = 0f,
            ),
        )
        // Normal circular drag changes rotation smoothly and clamps step to <= 25 deg
        val nextRot = RigEngine.solveBoneRotationOnly(
            BoneId.UPPER_ARM_R,
            arm.origin + Offset(0f, 60f),
            arm.origin + Offset(60f, 0f),
            solved,
            currentUserRotDeg = 0f,
        )!!
        assertEquals(-25f, nextRot, 0.05f)
    }

    @Test
    fun layerShiftWithChildren_propagatesDeltaIdentically() {
        val cbChild = CustomBoneConfig(id = "c1", name = "Hat", parentBone = BoneId.HEAD, layerOffset = 2)
        val cbGrandchild = CustomBoneConfig(id = "c2", name = "Feather", parentBone = BoneId.HEAD, parentCustomBoneId = "c1", layerOffset = 3)
        val base = RigTemplates.createProject(StudioCategory.HUMAN).sideView.copy(
            customBones = listOf(cbChild, cbGrandchild),
        )
        val shifted = com.example.studio.rigforge.ui.RigHierarchyOps.shiftPartLayerWithChildren(base, PartSlot.HEAD, -4)
        assertEquals(-4, shifted.getPart(PartSlot.HEAD).layerOffset)
        assertEquals(-4, shifted.getPart(PartSlot.HAIR).layerOffset)
        assertEquals(-4, shifted.getPart(PartSlot.EYES).layerOffset)
        assertEquals(-4, shifted.getPart(PartSlot.MOUTH).layerOffset)
        assertEquals(-2, shifted.customBones.first { it.id == "c1" }.layerOffset)
        assertEquals(-1, shifted.customBones.first { it.id == "c2" }.layerOffset)
        // Unrelated parts remain untouched
        assertEquals(0, shifted.getPart(PartSlot.TORSO).layerOffset)
        assertEquals(0, shifted.getPart(PartSlot.FOOT_L).layerOffset)
    }

    @Test
    fun headAdjustments_propagateProportionallyToFaceFeatures() {
        val base = RigTemplates.createProject(StudioCategory.HUMAN).sideView
            .updatePart(PartSlot.EYES) { it.copy(offsetXNorm = 0.04f, offsetYNorm = -0.02f, scale = 1.0f) }
            .updatePart(PartSlot.MOUTH) { it.copy(offsetXNorm = 0.02f, offsetYNorm = 0.06f, scale = 0.9f) }
            .updatePart(PartSlot.HAIR) { it.copy(offsetXNorm = 0.0f, offsetYNorm = -0.05f, scale = 1.1f) }

        val updated = com.example.studio.rigforge.ui.RigHierarchyOps.applyPartTransformWithFaceSync(base, PartSlot.HEAD) {
            it.copy(offsetXNorm = 0.1f, offsetYNorm = -0.08f, scale = 1.5f)
        }
        val eyes = updated.getPart(PartSlot.EYES)
        val mouth = updated.getPart(PartSlot.MOUTH)
        val hair = updated.getPart(PartSlot.HAIR)
        assertEquals(1.5f, eyes.scale, 0.001f)
        assertEquals(1.35f, mouth.scale, 0.001f)
        assertEquals(1.65f, hair.scale, 0.001f)
        assertEquals(0.16f, eyes.offsetXNorm, 0.001f)
        assertEquals(-0.11f, eyes.offsetYNorm, 0.001f)
        assertEquals(0.13f, mouth.offsetXNorm, 0.001f)
        assertEquals(0.01f, mouth.offsetYNorm, 0.001f)
        assertEquals(0.10f, hair.offsetXNorm, 0.001f)
        assertEquals(-0.155f, hair.offsetYNorm, 0.001f)
        // Torso must NOT move
        assertEquals(0f, updated.getPart(PartSlot.TORSO).offsetXNorm, 0.001f)
        assertEquals(1.0f, updated.getPart(PartSlot.TORSO).scale, 0.001f)
    }

    @Test
    fun talkAnimation_animatesMouthBlinkAndEyeGaze() {
        val sampleMouth = (0..20).map {
            RigEngine.evaluateAnimationPose(PreviewAnim.TALK, it * 0.1f, StudioCategory.HUMAN, false).talkMouthOpen
        }
        val sampleBlink = (0..25).map {
            RigEngine.evaluateAnimationPose(PreviewAnim.TALK, it * 0.09f, StudioCategory.HUMAN, false).blinkAmount
        }
        val sampleGaze = (0..20).map {
            RigEngine.evaluateAnimationPose(PreviewAnim.TALK, it * 0.1f, StudioCategory.HUMAN, false).eyeGazeX
        }
        assertTrue("Mouth must open and close during TALK", sampleMouth.max() - sampleMouth.min() > 0.4f)
        assertTrue("Eyes must blink during TALK", sampleBlink.max() > 0.5f)
        assertTrue("Eyes must show subtle gaze motion during TALK", sampleGaze.max() - sampleGaze.min() > 0.5f)
    }

    @Test
    fun humanReferenceRestPose_andDockSections_matchSpec() {
        val project = RigTemplates.createProject(StudioCategory.HUMAN)
        val solved = RigEngine.solveRig(
            viewRig = project.sideView,
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset(500f, 500f),
            rigHeightPx = 1000f,
            anim = PreviewAnim.IDLE,
            timeSec = 0f,
            applyAnimation = false,
        )

        val shoulderWidth = solved.bones[BoneId.CLAVICLE_R]!!.end.x - solved.bones[BoneId.CLAVICLE_L]!!.end.x
        val hipWidth = solved.bones[BoneId.HIP_R]!!.end.x - solved.bones[BoneId.HIP_L]!!.end.x
        assertTrue("Shoulders ($shoulderWidth) should be wider than hips ($hipWidth)", shoulderWidth > hipWidth)

        // Arms hang relaxed downward below shoulders
        val shL = solved.bones[BoneId.UPPER_ARM_L]!!
        val shR = solved.bones[BoneId.UPPER_ARM_R]!!
        val foreL = solved.bones[BoneId.LOWER_ARM_L]!!
        val foreR = solved.bones[BoneId.LOWER_ARM_R]!!
        assertTrue(shL.end.y > shL.origin.y && foreL.end.y > foreL.origin.y)
        assertTrue(shR.end.y > shR.origin.y && foreR.end.y > foreR.origin.y)
        // Right forearm stays relaxed near body instead of kicking sharply outward
        assertTrue(
            "Right forearm should not kick sharply outward",
            abs(foreR.end.x - shR.end.x) < 25f,
        )

        // Both feet point flat forward to the right (within ~1 degree natural leg splay)
        val footL = solved.bones[BoneId.FOOT_L]!!
        val footR = solved.bones[BoneId.FOOT_R]!!
        assertTrue(footL.end.x > footL.origin.x && abs(footL.end.y - footL.origin.y) < 2.0f)
        assertTrue(footR.end.x > footR.origin.x && abs(footR.end.y - footR.origin.y) < 2.0f)

        // Verify all 4 single-section dock states exist
        val sections = com.example.studio.rigforge.ui.CreatorDockSection.entries.map { it.name }.toSet()
        assertEquals(setOf("NONE", "POSE", "PARTS", "TOOLS"), sections)
    }

    @Test
    fun undoRedo_worksForBatchedDrags_sliders_andVehicleEdits() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.studio.rigforge.ui.StudioViewModel(app)
        vm.chooseInitialCategory(StudioCategory.HUMAN)
        assertFalse(vm.uiState.value.canUndo)
        assertFalse(vm.uiState.value.canRedo)

        // 1. Batched part drag creates exactly 1 clean undo step
        val startX = vm.uiState.value.selectedPart.offsetXNorm
        vm.beginEditBatch()
        vm.applyCanvasDrag(Offset(15f, 0f), rigHeightPx = 400f, frameAngleDeg = 0f)
        vm.applyCanvasDrag(Offset(20f, 0f), rigHeightPx = 400f, frameAngleDeg = 0f)
        vm.endEditBatch()
        val movedX = vm.uiState.value.selectedPart.offsetXNorm
        assertTrue("Expected positive drag X delta", movedX > startX)
        assertTrue(vm.uiState.value.canUndo)
        assertFalse(vm.uiState.value.canRedo)

        // Undo restores exact pre-drag position and enables Redo
        vm.undo()
        assertEquals(startX, vm.uiState.value.selectedPart.offsetXNorm, 0.0001f)
        assertFalse(vm.uiState.value.canUndo)
        assertTrue(vm.uiState.value.canRedo)

        // Redo re-applies the dragged position
        vm.redo()
        assertEquals(movedX, vm.uiState.value.selectedPart.offsetXNorm, 0.0001f)
        assertTrue(vm.uiState.value.canUndo)
        assertFalse(vm.uiState.value.canRedo)

        // 2. Flipped part MOVE drag must still move RIGHT (+offsetXNorm) when dragged RIGHT
        vm.updateSelectedPart({ it.copy(flipH = true) }, pushUndo = true)
        val flippedStartX = vm.uiState.value.selectedPart.offsetXNorm
        vm.beginEditBatch()
        vm.applyCanvasDrag(Offset(18f, 0f), rigHeightPx = 400f, frameAngleDeg = 0f)
        vm.endEditBatch()
        assertTrue(
            "Flipped part MOVE should still follow finger rightward",
            vm.uiState.value.selectedPart.offsetXNorm > flippedStartX,
        )

        // 3. LAYER mode blocks X/Y overlay sliders from shifting part offsets
        val lockedX = vm.uiState.value.selectedPart.offsetXNorm
        val lockedY = vm.uiState.value.selectedPart.offsetYNorm
        vm.setActiveTool(com.example.studio.rigforge.ui.PartToolMode.LAYER)
        vm.setOverlayX(0.9f)
        vm.setOverlayY(-0.9f)
        assertEquals(lockedX, vm.uiState.value.selectedPart.offsetXNorm, 0.0001f)
        assertEquals(lockedY, vm.uiState.value.selectedPart.offsetYNorm, 0.0001f)

        // 4. Vehicle edits support Undo/Redo too
        vm.chooseInitialCategory(StudioCategory.VEHICLE)
        val origWheels = vm.uiState.value.vehicleProject.wheels.size
        vm.addWheel()
        assertEquals(origWheels + 1, vm.uiState.value.vehicleProject.wheels.size)
        assertTrue(vm.uiState.value.canUndo)
        vm.undo()
        assertEquals(origWheels, vm.uiState.value.vehicleProject.wheels.size)
        assertTrue(vm.uiState.value.canRedo)
        vm.redo()
        assertEquals(origWheels + 1, vm.uiState.value.vehicleProject.wheels.size)

        // 5. Z-index slider setter propagates delta cleanly to child parts and supports Undo
        vm.chooseInitialCategory(StudioCategory.HUMAN)
        vm.selectPart(PartSlot.HEAD)
        val origHeadLayer = vm.uiState.value.activeViewRig.getPart(PartSlot.HEAD).layerOffset
        vm.beginEditBatch()
        vm.setPartLayerOffsetWithChildren(PartSlot.HEAD, 6, continuous = true)
        vm.endEditBatch()
        assertEquals(6, vm.uiState.value.activeViewRig.getPart(PartSlot.HEAD).layerOffset)
        assertEquals(6, vm.uiState.value.activeViewRig.getPart(PartSlot.HAIR).layerOffset)
        assertEquals(6, vm.uiState.value.activeViewRig.getPart(PartSlot.EYES).layerOffset)
        vm.undo()
        assertEquals(origHeadLayer, vm.uiState.value.activeViewRig.getPart(PartSlot.HEAD).layerOffset)
    }

    @Test
    fun toolsAreStrictlyIsolated_forBonesCustomBonesAndParts() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.studio.rigforge.ui.StudioViewModel(app)
        vm.chooseInitialCategory(StudioCategory.HUMAN)

        // --- Standard Bone mode ---
        vm.setEditMode(com.example.studio.rigforge.model.EditMode.BONE)
        vm.selectBone(BoneId.UPPER_ARM_L)
        val initScale = vm.uiState.value.activeViewRig.boneScales[BoneId.UPPER_ARM_L] ?: 1.0f
        val initRot = vm.uiState.value.activeViewRig.boneRotations[BoneId.UPPER_ARM_L] ?: 0f

        // MOVE on chain-locked UPPER_ARM_L uses Parent Bone Auto-Stretch Lock:
        // stretches/rotates parent CLAVICLE_L, keeps child offset at 0 (zero gap),
        // and leaves child's own scale & rotation strictly untouched!
        vm.setActiveTool(com.example.studio.rigforge.ui.PartToolMode.MOVE)
        vm.setOverlayX(0.4f)
        vm.setOverlayY(-0.3f)
        vm.nudgeSelection(1, -1)
        vm.applyCanvasDrag(Offset(12f, 8f), rigHeightPx = 400f, frameAngleDeg = 0f)
        assertEquals(0f, vm.uiState.value.activeViewRig.boneXOffsets[BoneId.UPPER_ARM_L] ?: 0f, 0.0001f)
        assertEquals(0f, vm.uiState.value.activeViewRig.boneYOffsets[BoneId.UPPER_ARM_L] ?: 0f, 0.0001f)
        val stretchedClavScale = vm.uiState.value.activeViewRig.boneScales[BoneId.CLAVICLE_L] ?: 1.0f
        val stretchedClavRot = vm.uiState.value.activeViewRig.boneRotations[BoneId.CLAVICLE_L] ?: 0f
        assertTrue("Expected parent CLAVICLE_L to auto-stretch/rotate", stretchedClavScale != 1.0f || stretchedClavRot != 0f)
        assertEquals(initScale, vm.uiState.value.activeViewRig.boneScales[BoneId.UPPER_ARM_L] ?: 1.0f, 0.0001f)
        assertEquals(initRot, vm.uiState.value.activeViewRig.boneRotations[BoneId.UPPER_ARM_L] ?: 0f, 0.0001f)

        // Verify zero gap mathematically between CLAVICLE_L.end and UPPER_ARM_L.origin
        val solvedAfterMove = com.example.studio.rigforge.rig.RigEngine.solveRig(
            viewRig = vm.uiState.value.activeViewRig,
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset.Zero,
            rigHeightPx = 400f,
            anim = PreviewAnim.IDLE,
            timeSec = 0f,
            applyAnimation = false,
        )
        val gap = (solvedAfterMove.bones[BoneId.UPPER_ARM_L]!!.origin - solvedAfterMove.bones[BoneId.CLAVICLE_L]!!.end).getDistance()
        assertEquals("Expected zero gap between parent end and child origin", 0f, gap, 0.001f)

        // ROTATE changes ONLY bone rotation (never scale or parent stretch)
        vm.setActiveTool(com.example.studio.rigforge.ui.PartToolMode.ROTATE)
        vm.setOverlayX(0.25f)
        vm.setOverlayY(0.9f) // locked in ROTATE
        vm.nudgeSelection(1, 0)
        val rotatedAngle = vm.uiState.value.activeViewRig.boneRotations[BoneId.UPPER_ARM_L] ?: 0f
        assertTrue(rotatedAngle > 40f)
        assertEquals(initScale, vm.uiState.value.activeViewRig.boneScales[BoneId.UPPER_ARM_L] ?: 1.0f, 0.0001f)
        assertEquals(stretchedClavScale, vm.uiState.value.activeViewRig.boneScales[BoneId.CLAVICLE_L] ?: 1.0f, 0.0001f)
        assertEquals(stretchedClavRot, vm.uiState.value.activeViewRig.boneRotations[BoneId.CLAVICLE_L] ?: 0f, 0.0001f)

        // SIZE changes ONLY bone scale (never rotation or parent stretch) & ignores canvas drag
        vm.setActiveTool(com.example.studio.rigforge.ui.PartToolMode.SIZE)
        vm.setOverlayX(0.2f)
        vm.nudgeSelection(1, 0)
        val scaledBone = vm.uiState.value.activeViewRig.boneScales[BoneId.UPPER_ARM_L] ?: 1.0f
        vm.applyCanvasDrag(Offset(40f, -30f), rigHeightPx = 400f, frameAngleDeg = 0f)
        assertEquals(scaledBone, vm.uiState.value.activeViewRig.boneScales[BoneId.UPPER_ARM_L] ?: 1.0f, 0.0001f)
        assertEquals(rotatedAngle, vm.uiState.value.activeViewRig.boneRotations[BoneId.UPPER_ARM_L] ?: 0f, 0.0001f)
        assertEquals(stretchedClavScale, vm.uiState.value.activeViewRig.boneScales[BoneId.CLAVICLE_L] ?: 1.0f, 0.0001f)

        // --- Part PNG mode ---
        vm.setEditMode(com.example.studio.rigforge.model.EditMode.PART_PNG)
        vm.selectPart(PartSlot.HEAD)
        val pInitScale = vm.uiState.value.selectedPart.scale
        val pInitRot = vm.uiState.value.selectedPart.rotationDeg
        vm.setActiveTool(com.example.studio.rigforge.ui.PartToolMode.MOVE)
        vm.applyCanvasDrag(Offset(20f, 0f), rigHeightPx = 400f, frameAngleDeg = 0f)
        assertEquals(pInitScale, vm.uiState.value.selectedPart.scale, 0.0001f)
        assertEquals(pInitRot, vm.uiState.value.selectedPart.rotationDeg, 0.0001f)

        val pMovedX = vm.uiState.value.selectedPart.offsetXNorm
        vm.setActiveTool(com.example.studio.rigforge.ui.PartToolMode.SIZE)
        vm.applyCanvasDrag(Offset(20f, 0f), rigHeightPx = 400f, frameAngleDeg = 0f)
        assertTrue(vm.uiState.value.selectedPart.scale > pInitScale)
        assertEquals(pInitRot, vm.uiState.value.selectedPart.rotationDeg, 0.0001f)
        assertEquals(pMovedX, vm.uiState.value.selectedPart.offsetXNorm, 0.0001f)

        // --- Custom Bone mode (chain-locked to TORSO) ---
        vm.addCustomBone(name = "Tail", parentBone = BoneId.TORSO, attachToParentEnd = true)
        val cbId = vm.uiState.value.selectedCustomBoneId!!
        val cbInit = vm.uiState.value.selectedCustomBone!!
        val initTorsoScale = vm.uiState.value.activeViewRig.boneScales[BoneId.TORSO] ?: 1.0f
        val initTorsoRot = vm.uiState.value.activeViewRig.boneRotations[BoneId.TORSO] ?: 0f
        vm.setActiveTool(com.example.studio.rigforge.ui.PartToolMode.MOVE)
        vm.nudgeSelection(3, -2)
        val cbMoved = vm.uiState.value.selectedCustomBone!!
        assertEquals(0f, cbMoved.offsetXNorm, 0.0001f)
        assertEquals(0f, cbMoved.offsetYNorm, 0.0001f)
        assertTrue(
            (vm.uiState.value.activeViewRig.boneScales[BoneId.TORSO] ?: 1.0f) != initTorsoScale ||
                (vm.uiState.value.activeViewRig.boneRotations[BoneId.TORSO] ?: 0f) != initTorsoRot,
        )
        assertEquals(cbInit.lengthNorm, cbMoved.lengthNorm, 0.0001f)
        assertEquals(cbInit.scale, cbMoved.scale, 0.0001f)
        assertEquals(cbInit.angleDeg, cbMoved.angleDeg, 0.0001f)

        vm.setActiveTool(com.example.studio.rigforge.ui.PartToolMode.ROTATE)
        vm.nudgeSelection(1, 0)
        val cbRot = vm.uiState.value.selectedCustomBone!!
        assertTrue(cbRot.angleDeg > cbMoved.angleDeg)
        assertEquals(cbMoved.scale, cbRot.scale, 0.0001f)
        assertEquals(cbMoved.offsetXNorm, cbRot.offsetXNorm, 0.0001f)
        assertEquals(cbId, cbRot.id)

        // --- Combined Parts + Tools dock toggle ---
        assertTrue(vm.uiState.value.isPartsToolsOpen)
        vm.toggleDockSection(com.example.studio.rigforge.ui.CreatorDockSection.TOOLS)
        assertFalse(vm.uiState.value.isPartsToolsOpen)
        assertEquals(com.example.studio.rigforge.ui.CreatorDockSection.NONE, vm.uiState.value.activeDockSection)
        vm.toggleDockSection(com.example.studio.rigforge.ui.CreatorDockSection.TOOLS)
        assertTrue(vm.uiState.value.isPartsToolsOpen)
        vm.toggleDockSection(com.example.studio.rigforge.ui.CreatorDockSection.POSE)
        assertFalse(vm.uiState.value.isPartsToolsOpen)
        assertEquals(com.example.studio.rigforge.ui.CreatorDockSection.POSE, vm.uiState.value.activeDockSection)
    }

    @Test
    fun colorHexUtil_parsesFormatsAndRoundTripsHsv() {
        val hex = com.example.studio.rigforge.draw.ColorHexUtil.parseHexOrNull("#FF3B82")
        assertNotNull(hex)
        assertEquals("#FF3B82", com.example.studio.rigforge.draw.ColorHexUtil.formatHex(hex!!))

        val argb = com.example.studio.rigforge.draw.ColorHexUtil.parseHexOrNull("#8000FF00")
        assertNotNull(argb)
        assertEquals(0x80, (argb!! ushr 24) and 0xFF)
        assertEquals("#8000FF00", com.example.studio.rigforge.draw.ColorHexUtil.formatHex(argb, includeAlpha = true))

        val shortHex = com.example.studio.rigforge.draw.ColorHexUtil.parseHexOrNull("f0a")
        assertEquals("#FF00AA", com.example.studio.rigforge.draw.ColorHexUtil.formatHex(shortHex!!))

        assertNull(com.example.studio.rigforge.draw.ColorHexUtil.parseHexOrNull("#12ZZ34"))
        assertNull(com.example.studio.rigforge.draw.ColorHexUtil.parseHexOrNull("#12345"))

        val (h, s, v) = com.example.studio.rigforge.draw.ColorHexUtil.argbToHsv(hex)
        val back = com.example.studio.rigforge.draw.ColorHexUtil.hsvToArgb(h, s, v, 1f)
        assertEquals(hex, back)
    }

    @Test
    fun rigEngine_solveTwoBoneIk_bendsElbowWithoutStretchingBones() {
        val project = RigTemplates.createProject(StudioCategory.HUMAN)
        val solved = RigEngine.solveRig(
            viewRig = project.sideView,
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset(200f, 300f),
            rigHeightPx = 400f,
            anim = PreviewAnim.IDLE,
            timeSec = 0f,
            applyAnimation = false,
        )
        assertEquals(BoneId.UPPER_ARM_L to BoneId.LOWER_ARM_L, RigEngine.ikChainForBone(BoneId.HAND_L))
        assertEquals(BoneId.UPPER_LEG_R to BoneId.LOWER_LEG_R, RigEngine.ikChainForBone(BoneId.FOOT_R))
        assertNull(RigEngine.ikChainForBone(BoneId.TORSO))

        val upper = solved.bones[BoneId.UPPER_ARM_L]!!
        val lower = solved.bones[BoneId.LOWER_ARM_L]!!
        val target = upper.origin + Offset(40f, 55f)
        val ik = RigEngine.solveTwoBoneIk(
            upperBoneId = BoneId.UPPER_ARM_L,
            lowerBoneId = BoneId.LOWER_ARM_L,
            targetWorldPos = target,
            solvedRig = solved,
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            bendSign = 1f,
        )
        assertNotNull(ik)
        val updatedRig = project.sideView
            .setBoneRotation(ik!!.upperBoneId, ik.upperUserRotDeg)
            .setBoneRotation(ik.lowerBoneId, ik.lowerUserRotDeg)
        val reSolved = RigEngine.solveRig(
            viewRig = updatedRig,
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset(200f, 300f),
            rigHeightPx = 400f,
            anim = PreviewAnim.IDLE,
            timeSec = 0f,
            applyAnimation = false,
        )
        // Bone lengths must remain identical (zero stretching)
        assertEquals(upper.lengthPx, reSolved.bones[BoneId.UPPER_ARM_L]!!.lengthPx, 0.25f)
        assertEquals(lower.lengthPx, reSolved.bones[BoneId.LOWER_ARM_L]!!.lengthPx, 0.25f)
        // Hand/wrist tip must land close to the dragged target
        val tipDist = (reSolved.bones[BoneId.LOWER_ARM_L]!!.end - target).getDistance()
        assertTrue("IK tip should reach target closely, was ${tipDist}px away", tipDist < 2.5f)
    }

    @Test
    fun timelineMath_shortestAngleAndCubicBezierWorkCorrectly() {
        // Shortest path from 170° to -170° crosses +180° (midpoint ≈ ±180°, never 0°)
        val mid = com.example.studio.timeline.TimelineAndCameraMath.lerpAngleDeg(170f, -170f, 0.5f)
        assertEquals(180f, kotlin.math.abs(mid), 0.1f)

        val q = com.example.studio.timeline.TimelineAndCameraMath.lerpAngleDeg(-10f, 10f, 0.5f)
        assertEquals(0f, q, 0.1f)

        // Cubic Bezier endpoints and interior value
        assertEquals(0f, com.example.studio.timeline.TimelineAndCameraMath.solveCubicBezier(0f, 0.42f, 0f, 0.58f, 1f), 0.001f)
        assertEquals(1f, com.example.studio.timeline.TimelineAndCameraMath.solveCubicBezier(1f, 0.42f, 0f, 0.58f, 1f), 0.001f)
        val midBezier = com.example.studio.timeline.TimelineAndCameraMath.solveCubicBezier(0.5f, 0.42f, 0f, 0.58f, 1f)
        assertEquals(0.5f, midBezier, 0.02f)
    }

    @Test
    fun colorWheel_pickWheelArgb_liftsNearBlackValueToBrightHue() {
        // Default outline/ink #111827 has very low HSV value; touching red (angle 0°) on wheel must yield bright red
        val picked = com.example.studio.rigforge.draw.ColorHexUtil.pickWheelArgb(
            dx = 100f,
            dy = 0f,
            radius = 100f,
            currentValue = 0.15f,
            alpha = 1f,
        )
        val r = (picked ushr 16) and 0xFF
        val g = (picked ushr 8) and 0xFF
        val b = picked and 0xFF
        assertTrue("Expected bright red (>=240), got R=$r G=$g B=$b", r >= 240 && g <= 10 && b <= 10)

        // When user already chose a mid brightness (e.g. 0.6f), preserve it
        val midGreen = com.example.studio.rigforge.draw.ColorHexUtil.pickWheelArgb(
            dx = -50f,
            dy = 86.6f,
            radius = 100f,
            currentValue = 0.6f,
            alpha = 1f,
        )
        val (_, _, vMid) = com.example.studio.rigforge.draw.ColorHexUtil.argbToHsv(midGreen)
        assertEquals(0.6f, vMid, 0.03f)
    }

    @Test
    fun vectorStampCatalog_hasOver50StampsAcrossAllCategories() {
        val stamps = com.example.studio.rigforge.draw.VectorStampCatalog.allStamps
        assertTrue("Expected >= 50 stamps, found ${stamps.size}", stamps.size >= 50)
        assertEquals(stamps.size, stamps.map { it.id }.toSet().size)
        for (cat in com.example.studio.rigforge.draw.StampCategory.entries) {
            val count = stamps.count { it.category == cat }
            assertTrue("Category ${cat.name} must not be empty", count > 0)
        }
    }

    @Test
    fun wardrobePresetCatalog_containsTraditionalIndianWearAndTamad() {
        val ids = com.example.studio.rigforge.wardrobe.WardrobePresetCatalog.allPresets.map { it.id }.toSet()
        val required = listOf("top_kurta", "bot_dhoti", "head_gandhi_cap", "foot_tamad", "foot_payal", "foot_chappal")
        for (id in required) {
            assertTrue("Missing wardrobe preset: $id", id in ids)
        }
    }

    @Test
    fun autoRigEngine_enforcesSplitTwoPartLegs_andMapsIndianAccessories() {
        val base = RigTemplates.createProject(StudioCategory.HUMAN).sideView
        val withFullLeg = base.copy(
            parts = SmartOverlap.switchLimbMode(base.parts, com.example.studio.rigforge.model.PartGroup.LEG_L, useFull = true),
            customBones = listOf(
                CustomBoneConfig(id = "c1", name = "Gandhi Cap", parentBone = BoneId.TORSO, layerOffset = 0),
                CustomBoneConfig(id = "c2", name = "Tamad", parentBone = BoneId.TORSO, layerOffset = 0),
                CustomBoneConfig(id = "c3", name = "Watch", parentBone = BoneId.TORSO, layerOffset = 0),
                CustomBoneConfig(id = "c4", name = "Kurta", parentBone = BoneId.HEAD, layerOffset = 0),
                CustomBoneConfig(id = "c5", name = "Shoes", parentBone = BoneId.TORSO, layerOffset = 0),
            ),
        )
        val rigged = com.example.studio.rigforge.rig.AutoRigEngine.autoRig(withFullLeg)
        // Enforce 2-part split leg: FULL_LEG hidden, UPPER_LEG + LOWER_LEG + FOOT visible
        assertFalse(rigged.parts.first { it.slot == PartSlot.FULL_LEG_L }.visible)
        assertTrue(rigged.parts.first { it.slot == PartSlot.UPPER_LEG_L }.visible)
        assertTrue(rigged.parts.first { it.slot == PartSlot.LOWER_LEG_L }.visible)
        assertTrue(rigged.parts.first { it.slot == PartSlot.FOOT_L }.visible)

        val byName = rigged.customBones.associateBy { it.name }
        assertEquals(BoneId.HEAD, byName.getValue("Gandhi Cap").parentBone)
        assertEquals(BoneId.LOWER_LEG_L, byName.getValue("Tamad").parentBone)
        assertEquals(BoneId.LOWER_ARM_R, byName.getValue("Watch").parentBone)
        assertEquals(BoneId.TORSO, byName.getValue("Kurta").parentBone)
        assertEquals(BoneId.FOOT_L, byName.getValue("Shoes").parentBone)
    }

    @Test
    fun studioClipboard_roundTripsStampBoneAndTimeShiftedStageElement() {
        val clipboard = com.example.studio.data.StudioClipboard
        clipboard.clearAll()

        val stamp = com.example.studio.rigforge.draw.PlacedStamp(
            instanceId = "s1",
            stampId = "mouth_smile",
            centerX = 120f,
            centerY = 140f,
            fillArgb = 0xFFFF0000.toInt(),
            outlineArgb = 0xFF000000.toInt(),
            fillTexture = com.example.studio.rigforge.draw.FillTexture.SPRAY,
        )
        clipboard.copyStamp(stamp)
        val pastedStamp = clipboard.pasteStamp(offsetPx = 20f)
        assertNotNull(pastedStamp)
        assertEquals("mouth_smile", pastedStamp!!.stampId)
        assertEquals(140f, pastedStamp.centerX, 0.01f)
        assertEquals(com.example.studio.rigforge.draw.FillTexture.SPRAY, pastedStamp.fillTexture)

        val bone = CustomBoneConfig(id = "b1", name = "Crown", parentBone = BoneId.HEAD, offsetXNorm = 0.1f, offsetYNorm = -0.2f)
        clipboard.copyCustomBone(bone)
        val pastedBone = clipboard.pasteCustomBone(newId = "b2", offsetNorm = 0.05f)
        assertNotNull(pastedBone)
        assertEquals("b2", pastedBone!!.id)
        assertEquals("Crown Copy", pastedBone.name)
        assertEquals(0.15f, pastedBone.offsetXNorm, 0.001f)

        val elem = com.example.studio.model.StageElement(
            id = "e1",
            name = "Hero",
            type = com.example.studio.model.StageElementType.CHARACTER,
            startMs = 2000L,
            endMs = 6000L,
            transformKeyframes = listOf(com.example.studio.model.TransformKeyframe(timeMs = 2500L, x = 0.3f, y = 0.5f)),
            poseKeyframes = listOf(com.example.studio.model.PoseKeyframe(timeMs = 3000L, boneAngles = mapOf(com.example.studio.model.BoneId.TORSO to 15f))),
        )
        clipboard.copyStageElement(elem)
        val pastedElem = clipboard.pasteStageElement(newId = "e2", targetStartMs = 7000L)
        assertNotNull(pastedElem)
        assertEquals("e2", pastedElem!!.id)
        assertEquals(7000L, pastedElem.startMs)
        assertEquals(11000L, pastedElem.endMs)
        assertEquals(7500L, pastedElem.transformKeyframes.first().timeMs)
        assertEquals(8000L, pastedElem.poseKeyframes.first().timeMs)
        assertEquals(15f, pastedElem.poseKeyframes.first().boneAngles[com.example.studio.model.BoneId.TORSO]!!, 0.01f)
    }

    @Test
    fun creatorToAnimator_exactBoneAlignment_andExtraOffsetsRoundTripLosslessly() {
        val base = RigTemplates.createProject(StudioCategory.HUMAN)
        val tweakedSide = base.sideView.copy(
            boneXOffsets = mapOf(
                BoneId.ROOT to 0.04f,
                BoneId.CLAVICLE_L to 0.02f,
                BoneId.HIP_L to -0.015f,
                BoneId.LOWER_ARM_L to 0.01f,
            ),
            boneYOffsets = mapOf(
                BoneId.ROOT to -0.03f,
                BoneId.CLAVICLE_L to -0.01f,
                BoneId.HIP_L to 0.02f,
            ),
            boneScales = mapOf(
                BoneId.CLAVICLE_L to 1.2f,
                BoneId.TORSO to 1.15f,
                BoneId.UPPER_LEG_L to 1.1f,
            ),
            boneRotations = mapOf(
                BoneId.ROOT to 6f,
                BoneId.TORSO to -8f,
                BoneId.CLAVICLE_L to 10f,
                BoneId.UPPER_ARM_L to -14f,
                BoneId.LOWER_ARM_L to 22f,
            ),
            customBones = listOf(
                CustomBoneConfig(
                    id = "cb_parent",
                    name = "Cape",
                    parentBone = BoneId.TORSO,
                    attachToParentEnd = true,
                    offsetXNorm = 0.05f,
                    offsetYNorm = 0.02f,
                    lengthNorm = 0.18f,
                    angleDeg = 12f,
                    layerOffset = -2,
                ),
                CustomBoneConfig(
                    id = "cb_child",
                    name = "Cape Tip",
                    parentBone = BoneId.TORSO,
                    parentCustomBoneId = "cb_parent",
                    attachToParentEnd = true,
                    offsetXNorm = 0.01f,
                    offsetYNorm = -0.01f,
                    lengthNorm = 0.12f,
                    angleDeg = -18f,
                    layerOffset = -1,
                ),
            ),
        )
        val creatorProj = base.copy(sideView = tweakedSide, frontView = tweakedSide)
        val manifest = ManifestSerializer.buildCharacterManifestV4(creatorProj).manifestJson

        val zipBytes = java.io.ByteArrayOutputStream().also { baos ->
            java.util.zip.ZipOutputStream(baos).use { zos ->
                zos.putNextEntry(java.util.zip.ZipEntry("manifest.json"))
                zos.write(manifest.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
        }.toByteArray()

        val tempDir = java.io.File(System.getProperty("java.io.tmpdir"), "rig_sync_test_${System.nanoTime()}").apply { mkdirs() }
        val imported = com.example.studio.data.CustomPackManager.importPackStream(
            input = java.io.ByteArrayInputStream(zipBytes),
            characterPartsDir = tempDir,
            sceneImagesDir = tempDir,
        )
        assertTrue(imported is com.example.studio.data.ImportedCustomPackResult.CharacterImported)
        val tpl = (imported as com.example.studio.data.ImportedCustomPackResult.CharacterImported).template

        // Round-trip through CustomCharacterRepository JSON serialization (must not drop extraBone* or parentCustomBoneId)
        val json = com.example.studio.data.CustomCharacterRepository.serializeTemplatesJson(listOf(tpl))
        val reloaded = com.example.studio.data.CustomCharacterRepository.deserializeTemplatesJson(json).single()
        val style = reloaded.toRigStyle()
        assertTrue(style.useCreatorExactRig)
        assertEquals(0.04f, style.customExtraBoneXOffsets["ROOT"] ?: 0f, 0.001f)
        assertEquals(-0.03f, style.customExtraBoneYOffsets["ROOT"] ?: 0f, 0.001f)
        assertEquals(1.2f, style.customExtraBoneScales["CLAVICLE_L"] ?: 0f, 0.001f)
        assertEquals(6f, style.customExtraBoneRotations["ROOT"] ?: 0f, 0.001f)
        val cbChild = style.customBones.first { it.id == "cb_child" }
        assertEquals("cb_parent", cbChild.parentCustomBoneId)
        assertTrue(cbChild.attachToParentEnd)

        // Compare RigEngine.solveRig (Creator) vs ChromaToonsRigEngine.computeWorldSkeleton (Animator) at rest
        val h = 400f
        val anchorX = 200f
        val anchorY = 300f
        val hipBaseY = -0.355f
        val creatorSolved = RigEngine.solveRig(
            viewRig = tweakedSide,
            category = StudioCategory.HUMAN,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset(anchorX, anchorY + hipBaseY * h),
            rigHeightPx = h,
            anim = PreviewAnim.IDLE,
            timeSec = 0f,
            applyAnimation = false,
        )
        val animatorSolved = com.example.studio.rig.ChromaToonsRigEngine.computeWorldSkeleton(
            pose = com.example.studio.rig.SkeletonPose(
                hipOffsetX = 0f, hipOffsetY = 0f, torsoAngleDeg = 0f, neckAngleDeg = 0f, headAngleDeg = 0f,
                upperArmLDeg = 0f, lowerArmLDeg = 0f, handLDeg = 0f,
                upperArmRDeg = 0f, lowerArmRDeg = 0f, handRDeg = 0f,
                upperLegLDeg = 0f, lowerLegLDeg = 0f, footLDeg = 0f,
                upperLegRDeg = 0f, lowerLegRDeg = 0f, footRDeg = 0f,
            ),
            anchorX = anchorX,
            anchorY = anchorY,
            charHeightPx = h,
            rootRotationDeg = 0f,
            flipX = false,
            flipY = false,
            expression = com.example.studio.model.FacialExpression.IDLE,
            mouthShape = com.example.studio.model.MouthShape.CLOSED,
            isBlinking = false,
            boneXOffsets = style.customBoneXOffsets,
            boneYOffsets = style.customBoneYOffsets,
            boneScales = style.customBoneScales,
            boneRotations = style.customBoneRotations,
            useCreatorExactRig = style.useCreatorExactRig,
            extraBoneXOffsets = style.customExtraBoneXOffsets,
            extraBoneYOffsets = style.customExtraBoneYOffsets,
            extraBoneScales = style.customExtraBoneScales,
            extraBoneRotations = style.customExtraBoneRotations,
        )

        val pairs = listOf(
            BoneId.TORSO to com.example.studio.model.BoneId.TORSO,
            BoneId.NECK to com.example.studio.model.BoneId.NECK,
            BoneId.HEAD to com.example.studio.model.BoneId.HEAD,
            BoneId.UPPER_ARM_L to com.example.studio.model.BoneId.UPPER_ARM_L,
            BoneId.LOWER_ARM_L to com.example.studio.model.BoneId.LOWER_ARM_L,
            BoneId.HAND_L to com.example.studio.model.BoneId.HAND_L,
            BoneId.UPPER_ARM_R to com.example.studio.model.BoneId.UPPER_ARM_R,
            BoneId.UPPER_LEG_L to com.example.studio.model.BoneId.UPPER_LEG_L,
            BoneId.LOWER_LEG_L to com.example.studio.model.BoneId.LOWER_LEG_L,
            BoneId.FOOT_L to com.example.studio.model.BoneId.FOOT_L,
        )
        for ((cId, aId) in pairs) {
            val cb = creatorSolved.bones.getValue(cId)
            val ab = animatorSolved.bones.getValue(aId)
            assertEquals("$cId startX mismatch", cb.origin.x, ab.startX, 0.5f)
            assertEquals("$cId startY mismatch", cb.origin.y, ab.startY, 0.5f)
            assertEquals("$cId endX mismatch", cb.end.x, ab.endX, 0.5f)
            assertEquals("$cId endY mismatch", cb.end.y, ab.endY, 0.5f)
        }
        // Verify Look / Wardrobe sub-tool is restored in Animator
        assertTrue(com.example.studio.model.BottomSubTool.LOOK_WARDROBE in com.example.studio.model.BottomSubTool.entries)
        tempDir.deleteRecursively()
    }
}
