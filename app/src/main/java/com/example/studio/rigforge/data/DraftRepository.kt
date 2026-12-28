package com.example.studio.rigforge.data
import android.content.Context
import com.example.studio.rigforge.model.CharacterProject
import com.example.studio.rigforge.model.SceneConfig
import com.example.studio.rigforge.model.StudioCategory
import com.example.studio.rigforge.model.VehicleProject
import org.json.JSONObject
import java.io.File

class DraftRepository(private val context: Context) {
    private val draftsDir = File(context.filesDir, "drafts").apply { mkdirs() }

    fun saveCharacterDraft(project: CharacterProject) {
        try {
            val file = File(draftsDir, "char_${project.category.name.lowercase()}.json")
            val json = serializeLocalCharacter(project)
            file.writeText(json)
        } catch (_: Exception) {
        }
    }

    fun loadCharacterDraft(category: StudioCategory): CharacterProject? {
        return try {
            val file = File(draftsDir, "char_${category.name.lowercase()}.json")
            if (!file.exists()) return null
            val raw = file.readText()
            // Local draft stores assetId directly inside assetEntry
            ManifestSerializer.parseCharacterManifest(raw) { entry ->
                entry.takeIf { it.isNotBlank() }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun saveVehicleDraft(vehicle: VehicleProject) {
        try {
            val file = File(draftsDir, "vehicle.json")
            val root = JSONObject().apply {
                put("name", vehicle.name)
                put("bodyImage", vehicle.bodyAssetId ?: "")
                put("rotorImage", vehicle.rotorAssetId ?: "")
                put("rotorXNorm", vehicle.rotorXNorm.toDouble())
                put("rotorYNorm", vehicle.rotorYNorm.toDouble())
                put("rotorScale", vehicle.rotorScale.toDouble())
                put("rotorSpinSpeed", vehicle.rotorSpinSpeed.toDouble())
                val arr = org.json.JSONArray()
                vehicle.wheels.forEach { w ->
                    arr.put(
                        JSONObject().apply {
                            put("label", w.label)
                            put("xNorm", w.xNorm.toDouble())
                            put("yNorm", w.yNorm.toDouble())
                            put("radiusNorm", w.radiusNorm.toDouble())
                            put("style", w.style.name)
                            put("customImage", w.customImageAssetId ?: "")
                            put("inFrontOfBody", w.inFrontOfBody)
                            put("spinMultiplier", w.spinMultiplier.toDouble())
                        }
                    )
                }
                put("wheels", arr)
            }
            file.writeText(root.toString())
        } catch (_: Exception) {
        }
    }

    fun loadVehicleDraft(): VehicleProject? {
        return try {
            val file = File(draftsDir, "vehicle.json")
            if (!file.exists()) return null
            ManifestSerializer.parseVehicleConfigJson(file.readText()) { entry ->
                entry.takeIf { it.isNotBlank() }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun saveSceneDraft(scene: SceneConfig) {
        try {
            val file = File(draftsDir, "scene.json")
            val root = JSONObject().apply {
                put("name", scene.name)
                put("localAssetId", scene.localAssetId ?: "")
                put("bgColorHex", scene.bgColorHex)
                put("zoom", scene.zoom.toDouble())
                put("offsetX", scene.offsetX.toDouble())
                put("offsetY", scene.offsetY.toDouble())
            }
            file.writeText(root.toString())
        } catch (_: Exception) {
        }
    }

    fun loadSceneDraft(): SceneConfig? {
        return try {
            val file = File(draftsDir, "scene.json")
            if (!file.exists()) return null
            val o = JSONObject(file.readText())
            SceneConfig(
                name = o.optString("name", "Village Stage"),
                localAssetId = o.optString("localAssetId", "").takeIf { it.isNotBlank() },
                bgColorHex = o.optLong("bgColorHex", 0xFF1E293BL),
                zoom = o.optDouble("zoom", 1.0).toFloat(),
                offsetX = o.optDouble("offsetX", 0.0).toFloat(),
                offsetY = o.optDouble("offsetY", 0.0).toFloat(),
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun serializeLocalCharacter(project: CharacterProject): String {
        val result = ManifestSerializer.buildCharacterManifestV4(project, stripSeparateEyes = false)
        val root = JSONObject(result.manifestJson)
        // Replace ZIP entry paths with raw local assetIds so drafts survive restarts seamlessly
        val entryToLocalId = result.assetEntries.toMap()
        remapViewAssetIds(root, entryToLocalId)
        root.optJSONObject("frontView")?.let { remapViewAssetIds(it, entryToLocalId) }
        root.optJSONObject("sideView")?.let { remapViewAssetIds(it, entryToLocalId) }
        return root.toString()
    }

    private fun remapViewAssetIds(viewObj: JSONObject, entryToLocalId: Map<String, String>) {
        val parts = viewObj.optJSONArray("parts")
        if (parts != null) {
            for (i in 0 until parts.length()) {
                val p = parts.optJSONObject(i) ?: continue
                val key = p.optString("assetEntry", "")
                if (key.isNotBlank()) p.put("assetEntry", entryToLocalId[key] ?: "")
            }
        }
        val cbones = viewObj.optJSONArray("customBones")
        if (cbones != null) {
            for (i in 0 until cbones.length()) {
                val c = cbones.optJSONObject(i) ?: continue
                val key = c.optString("assetEntry", "")
                if (key.isNotBlank()) c.put("assetEntry", entryToLocalId[key] ?: "")
            }
        }
    }
}
