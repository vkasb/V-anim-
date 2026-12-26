package com.example.studio.data

import android.content.Context
import android.net.Uri
import com.example.studio.model.BuiltInWheelStyle
import com.example.studio.model.CustomVehicleTemplate
import com.example.studio.model.CustomWheelAttachment
import com.example.studio.rig.CustomSpriteSheetCache
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Persistent local storage for user-created custom vehicles (body PNG, selectable built-in or
 * custom wheel PNGs, optional spinning rotor PNG). Matches [CustomPropRepository] conventions.
 */
class CustomVehicleRepository(private val context: Context) {

  private val baseDir: File by lazy {
    File(context.filesDir, "custom_vehicles").apply { mkdirs() }
  }
  private val imagesDir: File by lazy {
    File(baseDir, "images").apply { mkdirs() }
  }
  private val indexFile: File by lazy {
    File(baseDir, "vehicles_index.json")
  }

  fun importImageFromUri(uri: Uri, prefix: String = "veh"): String? {
    return runCatching {
      val ext = resolveExtension(uri)
      val outFile = File(imagesDir, "${prefix}_${UUID.randomUUID()}.$ext")
      context.contentResolver.openInputStream(uri)?.use { input ->
        FileOutputStream(outFile).use { output -> input.copyTo(output) }
      } ?: return null
      outFile.absolutePath.takeIf { outFile.exists() && outFile.length() > 0L }
    }.getOrNull()
  }

  private fun resolveExtension(uri: Uri): String {
    val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull()?.lowercase() ?: ""
    return when {
      mime.contains("gif") -> "gif"
      mime.contains("webp") -> "webp"
      mime.contains("jpeg") || mime.contains("jpg") -> "jpg"
      else -> "png"
    }
  }

  fun copyLocalAssetIfNeeded(path: String?, prefix: String = "veh"): String? {
    if (path.isNullOrBlank()) return null
    val src = File(path)
    if (!src.exists()) return null
    if (src.absolutePath.startsWith(imagesDir.absolutePath)) return src.absolutePath
    return runCatching {
      val ext = src.extension.ifBlank { "png" }.lowercase()
      val dst = File(imagesDir, "${prefix}_${UUID.randomUUID()}.$ext")
      src.copyTo(dst, overwrite = true)
      dst.absolutePath
    }.getOrNull() ?: path
  }

  fun loadAll(): List<CustomVehicleTemplate> {
    if (!indexFile.exists()) return emptyList()
    return runCatching {
      val arr = JSONArray(indexFile.readText())
      buildList {
        for (i in 0 until arr.length()) {
          val o = arr.optJSONObject(i) ?: continue
          deserializeVehicle(o)?.let(::add)
        }
      }.filter { it.bodyImagePath.isNotBlank() && File(it.bodyImagePath).exists() }
    }.getOrDefault(emptyList())
  }

  fun save(template: CustomVehicleTemplate): List<CustomVehicleTemplate> {
    val normalized = template.copy(
      bodyImagePath = copyLocalAssetIfNeeded(template.bodyImagePath, "veh_body") ?: template.bodyImagePath,
      rotorImagePath = copyLocalAssetIfNeeded(template.rotorImagePath, "veh_rotor"),
      wheels = template.wheels.map { w ->
        w.copy(customImagePath = copyLocalAssetIfNeeded(w.customImagePath, "veh_wheel"))
      },
    )
    val current = loadAll().toMutableList()
    val idx = current.indexOfFirst { it.id == normalized.id }
    if (idx >= 0) current[idx] = normalized else current.add(normalized)
    persist(current)
    return current
  }

  fun delete(id: String): List<CustomVehicleTemplate> {
    val current = loadAll()
    val removed = current.firstOrNull { it.id == id }
    val remaining = current.filterNot { it.id == id }
    persist(remaining)
    if (removed != null) {
      val keepPaths = buildSet {
        remaining.forEach { t ->
          add(t.bodyImagePath)
          t.rotorImagePath?.let(::add)
          t.wheels.mapNotNullTo(this) { it.customImagePath }
        }
      }
      val removeCandidates = buildList {
        add(removed.bodyImagePath)
        removed.rotorImagePath?.let(::add)
        addAll(removed.wheels.mapNotNull { it.customImagePath })
      }
      removeCandidates.forEach { p ->
        if (p !in keepPaths && p.startsWith(imagesDir.absolutePath)) {
          CustomSpriteSheetCache.invalidate(p)
          com.example.studio.render.AnimatedGifCache.evict(p)
          runCatching { File(p).delete() }
        }
      }
    }
    return remaining
  }

  private fun persist(list: List<CustomVehicleTemplate>) {
    runCatching {
      val arr = JSONArray()
      list.forEach { arr.put(serializeVehicle(it)) }
      indexFile.writeText(arr.toString())
    }
  }

  companion object {
    fun serializeVehicle(t: CustomVehicleTemplate): JSONObject = JSONObject().apply {
      put("id", t.id)
      put("name", t.name)
      put("bodyImagePath", t.bodyImagePath)
      put("bodyScale", t.bodyScale.toDouble())
      put("defaultAutoSpinSpeed", t.defaultAutoSpinSpeed.toDouble())
      put("rotorImagePath", t.rotorImagePath ?: "")
      put("rotorXNorm", t.rotorXNorm.toDouble())
      put("rotorYNorm", t.rotorYNorm.toDouble())
      put("rotorScale", t.rotorScale.toDouble())
      put("rotorSpinSpeed", t.rotorSpinSpeed.toDouble())
      put("createdAtMs", t.createdAtMs)
      val wArr = JSONArray()
      t.wheels.forEach { w ->
        wArr.put(
          JSONObject().apply {
            put("id", w.id)
            put("label", w.label)
            put("xNorm", w.xNorm.toDouble())
            put("yNorm", w.yNorm.toDouble())
            put("radiusNorm", w.radiusNorm.toDouble())
            put("style", w.style.name)
            put("customImagePath", w.customImagePath ?: "")
            put("inFrontOfBody", w.inFrontOfBody)
            put("spinMultiplier", w.spinMultiplier.toDouble())
          },
        )
      }
      put("wheels", wArr)
    }

    fun deserializeVehicle(o: JSONObject): CustomVehicleTemplate? {
      val body = o.optString("bodyImagePath")
      if (body.isBlank()) return null
      val wArr = o.optJSONArray("wheels") ?: JSONArray()
      val wheels = buildList {
        for (i in 0 until wArr.length()) {
          val w = wArr.optJSONObject(i) ?: continue
          val style = runCatching { BuiltInWheelStyle.valueOf(w.optString("style")) }
            .getOrDefault(BuiltInWheelStyle.CAR)
          add(
            CustomWheelAttachment(
              id = w.optString("id").ifBlank { UUID.randomUUID().toString() },
              label = w.optString("label", "Wheel ${i + 1}"),
              xNorm = w.optDouble("xNorm", 0.28).toFloat(),
              yNorm = w.optDouble("yNorm", 0.84).toFloat(),
              radiusNorm = w.optDouble("radiusNorm", 0.16).toFloat(),
              style = style,
              customImagePath = w.optString("customImagePath").takeIf { it.isNotBlank() },
              inFrontOfBody = w.optBoolean("inFrontOfBody", true),
              spinMultiplier = w.optDouble("spinMultiplier", 1.0).toFloat(),
            ),
          )
        }
      }
      return CustomVehicleTemplate(
        id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
        name = o.optString("name", "Custom Vehicle"),
        bodyImagePath = body,
        bodyScale = o.optDouble("bodyScale", 1.0).toFloat(),
        defaultAutoSpinSpeed = o.optDouble("defaultAutoSpinSpeed", 0.0).toFloat(),
        rotorImagePath = o.optString("rotorImagePath").takeIf { it.isNotBlank() },
        rotorXNorm = o.optDouble("rotorXNorm", 0.50).toFloat(),
        rotorYNorm = o.optDouble("rotorYNorm", 0.16).toFloat(),
        rotorScale = o.optDouble("rotorScale", 0.45).toFloat(),
        rotorSpinSpeed = o.optDouble("rotorSpinSpeed", 1.4).toFloat(),
        wheels = wheels,
        createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis()),
      )
    }
  }
}
