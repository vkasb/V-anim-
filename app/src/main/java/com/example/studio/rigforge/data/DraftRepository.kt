package com.example.studio.rigforge.data
import android.content.Context
import com.example.studio.rigforge.model.CharacterProject
import com.example.studio.rigforge.model.SceneConfig
import com.example.studio.rigforge.model.StudioCategory
import com.example.studio.rigforge.model.VehicleProject
import org.json.JSONObject
import java.io.File

import java.util.UUID

data class CharacterDraftSummary(
    val id: String,
    val name: String,
    val category: StudioCategory,
    val updatedAtMs: Long,
)

class DraftRepository(private val context: Context) {
    private val draftsDir = File(context.filesDir, "drafts").apply { mkdirs() }
    private val namedCharDraftsDir = File(draftsDir, "named_chars").apply { mkdirs() }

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

    fun saveNamedCharacterDraft(
        project: CharacterProject,
        customName: String = project.name,
        existingId: String? = null,
    ): CharacterDraftSummary? {
        return try {
            val id = existingId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
            val cleanName = customName.trim().ifEmpty { project.name.ifBlank { "Character Draft" } }
            val namedProject = project.copy(name = cleanName)
            val now = System.currentTimeMillis()
            val root = JSONObject(serializeLocalCharacter(namedProject)).apply {
                put("_draftId", id)
                put("_draftName", cleanName)
                put("_draftCategory", namedProject.category.name)
                put("_draftUpdatedAtMs", now)
            }
            val safeFile = File(namedCharDraftsDir, "$id.json")
            safeFile.writeText(root.toString())
            CharacterDraftSummary(
                id = id,
                name = cleanName,
                category = namedProject.category,
                updatedAtMs = now,
            )
        } catch (_: Exception) {
            null
        }
    }

    fun listNamedCharacterDrafts(): List<CharacterDraftSummary> {
        return try {
            namedCharDraftsDir.listFiles { f -> f.isFile && f.extension == "json" }
                .orEmpty()
                .mapNotNull { file ->
                    try {
                        val obj = JSONObject(file.readText())
                        val id = obj.optString("_draftId", file.nameWithoutExtension)
                        val name = obj.optString("_draftName", obj.optString("name", "Draft"))
                        val catName = obj.optString("_draftCategory", obj.optString("category", "HUMAN"))
                        val cat = runCatching { StudioCategory.valueOf(catName) }.getOrDefault(StudioCategory.HUMAN)
                        val updated = obj.optLong("_draftUpdatedAtMs", file.lastModified())
                        CharacterDraftSummary(id = id, name = name, category = cat, updatedAtMs = updated)
                    } catch (_: Exception) {
                        null
                    }
                }
                .sortedByDescending { it.updatedAtMs }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun loadNamedCharacterDraft(id: String): CharacterProject? {
        return try {
            val file = File(namedCharDraftsDir, "$id.json")
            if (!file.exists()) return null
            val raw = file.readText()
            ManifestSerializer.parseCharacterManifest(raw) { entry ->
                entry.takeIf { it.isNotBlank() }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun deleteNamedCharacterDraft(id: String): Boolean {
        return try {
            val file = File(namedCharDraftsDir, "$id.json")
            file.exists() && file.delete()
        } catch (_: Exception) {
            false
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
