package com.example.studio.rigforge.data
import com.example.studio.rigforge.model.BoneId
import com.example.studio.rigforge.model.CharacterProject
import com.example.studio.rigforge.model.CustomBoneConfig
import com.example.studio.rigforge.model.PartConfig
import com.example.studio.rigforge.model.PartSlot
import com.example.studio.rigforge.model.SceneConfig
import com.example.studio.rigforge.model.StudioCategory
import com.example.studio.rigforge.model.VehicleProject
import com.example.studio.rigforge.model.ViewRigData
import com.example.studio.rigforge.model.WheelConfig
import com.example.studio.rigforge.model.WheelStyle
import org.json.JSONArray
import org.json.JSONObject

data class SerializedViewAssets(
    val viewJson: JSONObject,
    val assetEntries: List<Pair<String, String>>, // Pair(zipEntryPath, localAssetId)
)

data class CharacterManifestResult(
    val manifestJson: String,
    val assetEntries: List<Pair<String, String>>, // Pair(zipEntryPath, localAssetId)
)

object ManifestSerializer {

    /**
     * Produces the exact ZIP v4 manifest.json schema required by the animation app.
     * Primary (default) view assets use assets/part_{idx}_{slot_lowercase}.png and assets/cbone_{idx}.png.
     * Front view assets use assets/front/... and Side view assets use assets/side/...
     */
    fun buildCharacterManifestV4(
        project: CharacterProject,
        stripSeparateEyes: Boolean = project.headIncludesEyes,
    ): CharacterManifestResult {
        val allAssets = mutableListOf<Pair<String, String>>()

        val primaryView = project.primaryViewData()
        val primarySerialized = serializeView(primaryView, prefix = "assets/", addToList = allAssets, stripSeparateEyes = stripSeparateEyes)
        val frontSerialized = serializeView(project.frontView, prefix = "assets/front/", addToList = allAssets, stripSeparateEyes = stripSeparateEyes)
        val sideSerialized = serializeView(project.sideView, prefix = "assets/side/", addToList = allAssets, stripSeparateEyes = stripSeparateEyes)

        val root = JSONObject().apply {
            put("packType", "CHARACTER")
            put("version", 4)
            put("name", project.name.trim().ifEmpty { "My Character" })
            put("roleTag", project.roleTag.trim().ifEmpty { "Custom" })
            put("categoryKind", project.category.toCategoryKind())
            put("baseTemplateId", primaryView.baseTemplateId)
            put("skinColorHex", project.skinColorHex and 0xFFFFFFFFL)
            put("shirtColorHex", project.shirtColorHex and 0xFFFFFFFFL)
            put("pantsColorHex", project.pantsColorHex and 0xFFFFFFFFL)
            put("hairColorHex", project.hairColorHex and 0xFFFFFFFFL)
            put("defaultFrontView", project.defaultFrontView)
            put("headIncludesEyes", project.headIncludesEyes)
            put("availableViews", JSONArray().apply {
                put("FRONT")
                put("SIDE")
            })
            put("parts", primarySerialized.viewJson.getJSONArray("parts"))
            put("boneXOffsets", primarySerialized.viewJson.getJSONObject("boneXOffsets"))
            put("boneYOffsets", primarySerialized.viewJson.getJSONObject("boneYOffsets"))
            put("boneScales", primarySerialized.viewJson.getJSONObject("boneScales"))
            put("boneRotations", primarySerialized.viewJson.getJSONObject("boneRotations"))
            put("customBones", primarySerialized.viewJson.getJSONArray("customBones"))
            put("frontView", frontSerialized.viewJson)
            put("sideView", sideSerialized.viewJson)
        }

        return CharacterManifestResult(
            manifestJson = root.toString(2),
            assetEntries = allAssets,
        )
    }

    private fun serializeView(
        view: ViewRigData,
        prefix: String,
        addToList: MutableList<Pair<String, String>>,
        stripSeparateEyes: Boolean = false,
    ): SerializedViewAssets {
        val partsArray = JSONArray()
        view.parts.forEachIndexed { idx, part ->
            val suppressEyes = stripSeparateEyes && part.slot == PartSlot.EYES
            val assetEntry = if (!suppressEyes && !part.localAssetId.isNullOrBlank()) {
                val entryPath = sanitizeEntryPath("${prefix}part_${idx}_${part.slot.lowerName}.png")
                addToList.add(entryPath to part.localAssetId)
                entryPath
            } else {
                ""
            }
            val pObj = JSONObject().apply {
                put("slot", part.slot.name)
                put("assetEntry", assetEntry)
                put("useVectorFallback", if (suppressEyes) true else (part.useVectorFallback || assetEntry.isEmpty()))
                put("visible", if (suppressEyes) false else part.visible)
                put("scale", round4(part.scale))
                put("rotationDeg", round4(part.rotationDeg))
                put("offsetXNorm", round4(part.offsetXNorm))
                put("offsetYNorm", round4(part.offsetYNorm))
                put("pivotX", round4(part.pivotX))
                put("pivotY", round4(part.pivotY))
                put("flipH", part.flipH)
                put("layerOffset", part.layerOffset)
            }
            partsArray.put(pObj)
        }

        val xObj = JSONObject()
        view.boneXOffsets.forEach { (bone, v) -> if (v != 0f) xObj.put(bone.name, round4(v)) }

        val yObj = JSONObject()
        view.boneYOffsets.forEach { (bone, v) -> if (v != 0f) yObj.put(bone.name, round4(v)) }

        val sObj = JSONObject()
        view.boneScales.forEach { (bone, v) ->
            val clamped = v.coerceIn(ViewRigData.MIN_BONE_SCALE, ViewRigData.MAX_BONE_SCALE)
            if (clamped != 1.0f) sObj.put(bone.name, round4(clamped))
        }

        val rObj = JSONObject()
        view.boneRotations.forEach { (bone, v) -> if (v != 0f) rObj.put(bone.name, round4(v)) }

        val customArray = JSONArray()
        view.customBones.forEachIndexed { idx, cb ->
            val assetEntry = if (!cb.localAssetId.isNullOrBlank()) {
                val entryPath = sanitizeEntryPath("${prefix}cbone_${idx}.png")
                addToList.add(entryPath to cb.localAssetId)
                entryPath
            } else {
                ""
            }
            val cbObj = JSONObject().apply {
                put("id", cb.id)
                put("name", cb.name)
                put("parentBone", cb.parentBone.name)
                if (!cb.parentCustomBoneId.isNullOrBlank()) put("parentCustomBoneId", cb.parentCustomBoneId)
                put("attachToParentEnd", cb.attachToParentEnd)
                put("offsetXNorm", round4(cb.offsetXNorm))
                put("offsetYNorm", round4(cb.offsetYNorm))
                put("lengthNorm", round4(cb.lengthNorm))
                put("angleDeg", round4(cb.angleDeg))
                put("assetEntry", assetEntry)
                put("scale", round4(cb.scale))
                put("pivotX", round4(cb.pivotX))
                put("pivotY", round4(cb.pivotY))
                put("flipH", cb.flipH)
                put("layerOffset", cb.layerOffset)
                put("visible", cb.visible)
                put("swayAmountDeg", round4(cb.swayAmountDeg))
                put("swaySpeed", round4(cb.swaySpeed))
            }
            customArray.put(cbObj)
        }

        val viewObj = JSONObject().apply {
            put("baseTemplateId", view.baseTemplateId)
            put("parts", partsArray)
            put("boneXOffsets", xObj)
            put("boneYOffsets", yObj)
            put("boneScales", sObj)
            put("boneRotations", rObj)
            put("customBones", customArray)
        }

        return SerializedViewAssets(viewObj, emptyList())
    }

    fun parseCharacterManifest(
        jsonString: String,
        assetResolver: (entryPath: String) -> String?,
    ): CharacterProject {
        val root = JSONObject(jsonString)
        val catStr = root.optString("categoryKind", "HUMAN")
        val category = StudioCategory.entries.firstOrNull {
            it.name.equals(catStr, ignoreCase = true)
        } ?: StudioCategory.HUMAN
        val defaultFront = root.optBoolean("defaultFrontView", false)

        val fallbackView = parseViewRigData(root, assetResolver)
        val frontObj = root.optJSONObject("frontView")
        val sideObj = root.optJSONObject("sideView")

        val frontView = if (frontObj != null) parseViewRigData(frontObj, assetResolver) else fallbackView
        val sideView = if (sideObj != null) parseViewRigData(sideObj, assetResolver) else fallbackView

        return CharacterProject(
            name = root.optString("name", "Imported Character"),
            roleTag = root.optString("roleTag", "Custom"),
            category = category,
            skinColorHex = root.optLong("skinColorHex", 0xFFE2AB83L),
            shirtColorHex = root.optLong("shirtColorHex", 0xFF3A7CD6L),
            pantsColorHex = root.optLong("pantsColorHex", 0xFF1F2D3DL),
            hairColorHex = root.optLong("hairColorHex", 0xFF1C1717L),
            defaultFrontView = defaultFront,
            headIncludesEyes = root.optBoolean("headIncludesEyes", false),
            sideView = sideView,
            frontView = frontView,
        )
    }

    private fun parseViewRigData(
        obj: JSONObject,
        assetResolver: (String) -> String?,
    ): ViewRigData {
        val partsList = mutableListOf<PartConfig>()
        val partsArr = obj.optJSONArray("parts") ?: JSONArray()
        for (i in 0 until partsArr.length()) {
            val pObj = partsArr.optJSONObject(i) ?: continue
            val slot = PartSlot.fromName(pObj.optString("slot", "")) ?: continue
            val entry = pObj.optString("assetEntry", "")
            val assetId = if (entry.isNotBlank()) assetResolver(entry) else null
            partsList.add(
                PartConfig(
                    slot = slot,
                    localAssetId = assetId,
                    useVectorFallback = pObj.optBoolean("useVectorFallback", assetId == null),
                    visible = pObj.optBoolean("visible", true),
                    scale = pObj.optDouble("scale", 1.0).toFloat(),
                    rotationDeg = pObj.optDouble("rotationDeg", 0.0).toFloat(),
                    offsetXNorm = pObj.optDouble("offsetXNorm", 0.0).toFloat(),
                    offsetYNorm = pObj.optDouble("offsetYNorm", 0.0).toFloat(),
                    pivotX = pObj.optDouble("pivotX", slot.defaultPivotX.toDouble()).toFloat(),
                    pivotY = pObj.optDouble("pivotY", slot.defaultPivotY.toDouble()).toFloat(),
                    flipH = pObj.optBoolean("flipH", false),
                    layerOffset = pObj.optInt("layerOffset", 0),
                )
            )
        }
        // Ensure all enum slots exist
        val existingSlots = partsList.map { it.slot }.toSet()
        PartSlot.entries.forEach { slot ->
            if (slot !in existingSlots) {
                partsList.add(PartConfig(slot = slot, visible = false, useVectorFallback = true))
            }
        }

        val customList = mutableListOf<CustomBoneConfig>()
        val cArr = obj.optJSONArray("customBones") ?: JSONArray()
        for (i in 0 until cArr.length()) {
            val cObj = cArr.optJSONObject(i) ?: continue
            val parent = BoneId.entries.firstOrNull {
                it.name.equals(cObj.optString("parentBone", "TORSO"), ignoreCase = true)
            } ?: BoneId.TORSO
            val entry = cObj.optString("assetEntry", "")
            val assetId = if (entry.isNotBlank()) assetResolver(entry) else null
            customList.add(
                CustomBoneConfig(
                    id = cObj.optString("id", "cb_$i"),
                    name = cObj.optString("name", "Extra Bone"),
                    parentBone = parent,
                    parentCustomBoneId = cObj.optString("parentCustomBoneId", "").takeIf { it.isNotBlank() },
                    attachToParentEnd = cObj.optBoolean("attachToParentEnd", false),
                    offsetXNorm = cObj.optDouble("offsetXNorm", 0.0).toFloat(),
                    offsetYNorm = cObj.optDouble("offsetYNorm", 0.0).toFloat(),
                    lengthNorm = cObj.optDouble("lengthNorm", 0.14).toFloat(),
                    angleDeg = cObj.optDouble("angleDeg", 0.0).toFloat(),
                    localAssetId = assetId,
                    scale = cObj.optDouble("scale", 1.0).toFloat(),
                    pivotX = cObj.optDouble("pivotX", 0.5).toFloat(),
                    pivotY = cObj.optDouble("pivotY", 0.1).toFloat(),
                    flipH = cObj.optBoolean("flipH", false),
                    layerOffset = cObj.optInt("layerOffset", 1),
                    visible = cObj.optBoolean("visible", true),
                    swayAmountDeg = cObj.optDouble("swayAmountDeg", 0.0).toFloat(),
                    swaySpeed = cObj.optDouble("swaySpeed", 1.0).toFloat(),
                )
            )
        }

        return ViewRigData(
            baseTemplateId = obj.optString("baseTemplateId", "aadmi"),
            parts = partsList,
            boneXOffsets = parseBoneFloatMap(obj.optJSONObject("boneXOffsets")),
            boneYOffsets = parseBoneFloatMap(obj.optJSONObject("boneYOffsets")),
            boneScales = parseBoneFloatMap(obj.optJSONObject("boneScales")).mapValues {
                it.value.coerceIn(ViewRigData.MIN_BONE_SCALE, ViewRigData.MAX_BONE_SCALE)
            },
            boneRotations = parseBoneFloatMap(obj.optJSONObject("boneRotations")),
            customBones = customList,
        )
    }

    private fun parseBoneFloatMap(obj: JSONObject?): Map<BoneId, Float> {
        if (obj == null) return emptyMap()
        val map = LinkedHashMap<BoneId, Float>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val bone = BoneId.entries.firstOrNull { it.name.equals(k, ignoreCase = true) } ?: continue
            map[bone] = obj.optDouble(k, 0.0).toFloat()
        }
        return map
    }

    fun buildVehicleConfigJson(vehicle: VehicleProject): Pair<String, List<Pair<String, String>>> {
        val entries = mutableListOf<Pair<String, String>>()
        val bodyEntry = if (!vehicle.bodyAssetId.isNullOrBlank()) {
            entries.add("body.png" to vehicle.bodyAssetId)
            "body.png"
        } else {
            ""
        }
        val rotorEntry = if (!vehicle.rotorAssetId.isNullOrBlank()) {
            entries.add("rotor.png" to vehicle.rotorAssetId)
            "rotor.png"
        } else {
            ""
        }

        val wheelsArr = JSONArray()
        vehicle.wheels.forEachIndexed { idx, wheel ->
            val customEntry = if (wheel.style == WheelStyle.CUSTOM_PNG && !wheel.customImageAssetId.isNullOrBlank()) {
                val file = "wheel_${idx}.png"
                entries.add(file to wheel.customImageAssetId)
                file
            } else {
                ""
            }
            wheelsArr.put(
                JSONObject().apply {
                    put("label", wheel.label)
                    put("xNorm", round4(wheel.xNorm))
                    put("yNorm", round4(wheel.yNorm))
                    put("radiusNorm", round4(wheel.radiusNorm))
                    put("style", wheel.style.name)
                    put("customImage", customEntry)
                    put("inFrontOfBody", wheel.inFrontOfBody)
                    put("spinMultiplier", round4(wheel.spinMultiplier))
                }
            )
        }

        val root = JSONObject().apply {
            put("name", vehicle.name.trim().ifEmpty { "Vehicle" })
            put("bodyImage", bodyEntry)
            put("rotorImage", rotorEntry)
            put("rotorXNorm", round4(vehicle.rotorXNorm))
            put("rotorYNorm", round4(vehicle.rotorYNorm))
            put("rotorScale", round4(vehicle.rotorScale))
            put("rotorSpinSpeed", round4(vehicle.rotorSpinSpeed))
            put("wheels", wheelsArr)
        }
        return root.toString(2) to entries
    }

    fun parseVehicleConfigJson(
        jsonString: String,
        assetResolver: (String) -> String?,
    ): VehicleProject {
        val root = JSONObject(jsonString)
        val bodyEntry = root.optString("bodyImage", "")
        val rotorEntry = root.optString("rotorImage", "")
        val wheelsList = mutableListOf<WheelConfig>()
        val wArr = root.optJSONArray("wheels") ?: JSONArray()
        for (i in 0 until wArr.length()) {
            val wObj = wArr.optJSONObject(i) ?: continue
            val customEntry = wObj.optString("customImage", "")
            wheelsList.add(
                WheelConfig(
                    label = wObj.optString("label", "Wheel ${i + 1}"),
                    xNorm = wObj.optDouble("xNorm", 0.3).toFloat().coerceIn(0f, 1f),
                    yNorm = wObj.optDouble("yNorm", 0.78).toFloat().coerceIn(0f, 1f),
                    radiusNorm = wObj.optDouble("radiusNorm", 0.2).toFloat().coerceIn(0.05f, 0.6f),
                    style = WheelStyle.fromName(wObj.optString("style", "CAR")),
                    customImageAssetId = if (customEntry.isNotBlank()) assetResolver(customEntry) else null,
                    inFrontOfBody = wObj.optBoolean("inFrontOfBody", true),
                    spinMultiplier = wObj.optDouble("spinMultiplier", 1.0).toFloat(),
                )
            )
        }
        return VehicleProject(
            name = root.optString("name", "Imported Vehicle"),
            bodyAssetId = if (bodyEntry.isNotBlank()) assetResolver(bodyEntry) else null,
            rotorAssetId = if (rotorEntry.isNotBlank()) assetResolver(rotorEntry) else null,
            rotorXNorm = root.optDouble("rotorXNorm", 0.5).toFloat(),
            rotorYNorm = root.optDouble("rotorYNorm", 0.14).toFloat(),
            rotorScale = root.optDouble("rotorScale", 1.0).toFloat(),
            rotorSpinSpeed = root.optDouble("rotorSpinSpeed", 0.0).toFloat(),
            wheels = wheelsList,
        )
    }

    fun buildSceneManifestV1(scene: SceneConfig): String {
        return JSONObject().apply {
            put("packType", "SCENE")
            put("version", 1)
            put("name", scene.name.trim().ifEmpty { "Scene" })
            put("assetEntry", "assets/scene_bg.png")
            put("bgColorHex", scene.bgColorHex and 0xFFFFFFFFL)
            put("zoom", round4(scene.zoom))
            put("offsetX", round4(scene.offsetX))
            put("offsetY", round4(scene.offsetY))
        }.toString(2)
    }

    fun sanitizeEntryPath(path: String): String {
        val normalized = path.replace('\\', '/').trimStart('/')
        require(!normalized.contains("..")) { "Invalid path traversal in ZIP entry: $path" }
        return normalized
    }

    private fun round4(v: Float): Double = kotlin.math.round(v * 10000.0) / 10000.0
}
