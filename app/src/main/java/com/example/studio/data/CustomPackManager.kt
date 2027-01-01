package com.example.studio.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.studio.model.BoneId
import com.example.studio.model.CharacterViewData
import com.example.studio.model.CustomBoneAttachment
import com.example.studio.model.CustomCharacterTemplate
import com.example.studio.model.CustomCreatorKind
import com.example.studio.model.CustomPartAttachment
import com.example.studio.model.CustomRigDefinition
import com.example.studio.model.CustomRigMode
import com.example.studio.model.CustomSceneTemplate
import com.example.studio.model.RigBoneNode
import com.example.studio.model.SpriteSlot
import com.example.studio.rig.CustomSpriteSheetCache
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Local persistent library for reusable Custom Scenes created inside Create -> Scene
 * or imported via portable .zip packs.
 */
object CustomSceneRepository {
  private const val DIR_ROOT = "custom_scenes"
  private const val DIR_IMAGES = "images"
  private const val FILE_INDEX = "scenes.json"
  private const val MAX_SCENE_DIM = 1440

  private fun rootDir(context: Context): File =
    File(context.filesDir, DIR_ROOT).apply { if (!exists()) mkdirs() }

  fun imagesDir(context: Context): File =
    File(rootDir(context), DIR_IMAGES).apply { if (!exists()) mkdirs() }

  private fun indexFile(context: Context): File =
    File(rootDir(context), FILE_INDEX)

  fun listScenes(context: Context): List<CustomSceneTemplate> {
    val file = indexFile(context)
    if (!file.exists()) return emptyList()
    return runCatching { deserializeScenesJson(file.readText()) }.getOrDefault(emptyList())
  }

  fun saveScene(context: Context, scene: CustomSceneTemplate): List<CustomSceneTemplate> {
    val list = listScenes(context).toMutableList()
    val idx = list.indexOfFirst { it.id == scene.id }
    if (idx >= 0) list[idx] = scene else list.add(0, scene)
    indexFile(context).writeText(serializeScenesJson(list))
    return list
  }

  fun duplicateScene(context: Context, sceneId: String): List<CustomSceneTemplate> {
    val list = listScenes(context).toMutableList()
    val src = list.firstOrNull { it.id == sceneId } ?: return list
    val newPath = src.imagePath?.let { p ->
      val f = File(p)
      if (f.exists()) {
        val dst = File(imagesDir(context), "scene_${UUID.randomUUID()}.png")
        runCatching { f.copyTo(dst, overwrite = true) }
        dst.absolutePath
      } else null
    }
    list.add(0, src.copy(id = UUID.randomUUID().toString(), name = "${src.name} Copy", imagePath = newPath, createdAtMs = System.currentTimeMillis()))
    indexFile(context).writeText(serializeScenesJson(list))
    return list
  }

  fun deleteScene(context: Context, sceneId: String): List<CustomSceneTemplate> {
    val existing = listScenes(context)
    val removed = existing.firstOrNull { it.id == sceneId }
    val remaining = existing.filterNot { it.id == sceneId }
    indexFile(context).writeText(serializeScenesJson(remaining))
    if (removed?.imagePath != null) {
      val stillUsed = remaining.any { it.imagePath == removed.imagePath }
      if (!stillUsed) {
        CustomSpriteSheetCache.invalidate(removed.imagePath)
        runCatching { File(removed.imagePath).delete() }
      }
    }
    return remaining
  }

  fun importSceneImage(context: Context, uri: Uri): String? {
    return runCatching {
      val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
      val isGif = (bytes.size >= 6 &&
        bytes[0] == 'G'.code.toByte() &&
        bytes[1] == 'I'.code.toByte() &&
        bytes[2] == 'F'.code.toByte() &&
        bytes[3] == '8'.code.toByte()) ||
        (context.contentResolver.getType(uri)?.equals("image/gif", ignoreCase = true) == true)
      if (isGif) {
        val outFile = File(imagesDir(context), "scene_${UUID.randomUUID()}.gif")
        FileOutputStream(outFile).use { it.write(bytes) }
        return outFile.absolutePath
      }
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
      if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

      var sample = 1
      val largest = maxOf(bounds.outWidth, bounds.outHeight)
      while (largest / sample > MAX_SCENE_DIM * 2 && sample < 16) sample *= 2

      val decoded = BitmapFactory.decodeByteArray(
        bytes, 0, bytes.size,
        BitmapFactory.Options().apply { inSampleSize = sample; inPreferredConfig = Bitmap.Config.ARGB_8888 },
      ) ?: return null

      val maxDim = maxOf(decoded.width, decoded.height)
      val finalBmp = if (maxDim > MAX_SCENE_DIM) {
        val ratio = MAX_SCENE_DIM.toFloat() / maxDim.toFloat()
        Bitmap.createScaledBitmap(decoded, (decoded.width * ratio).toInt().coerceAtLeast(1), (decoded.height * ratio).toInt().coerceAtLeast(1), true)
      } else decoded

      val outFile = File(imagesDir(context), "scene_${UUID.randomUUID()}.png")
      FileOutputStream(outFile).use { fos ->
        finalBmp.compress(Bitmap.CompressFormat.PNG, 96, fos)
      }
      if (finalBmp !== decoded) finalBmp.recycle()
      decoded.recycle()
      outFile.absolutePath
    }.getOrNull()
  }

  fun serializeScenesJson(list: List<CustomSceneTemplate>): String {
    val arr = JSONArray()
    list.forEach { s ->
      arr.put(
        JSONObject().apply {
          put("id", s.id)
          put("name", s.name)
          put("imagePath", s.imagePath ?: "")
          put("bgColorHex", s.bgColorHex)
          put("zoom", s.zoom.toDouble())
          put("offsetX", s.offsetX.toDouble())
          put("offsetY", s.offsetY.toDouble())
          put("createdAtMs", s.createdAtMs)
        },
      )
    }
    return arr.toString(2)
  }

  fun deserializeScenesJson(json: String): List<CustomSceneTemplate> {
    if (json.isBlank()) return emptyList()
    val arr = JSONArray(json)
    val out = mutableListOf<CustomSceneTemplate>()
    for (i in 0 until arr.length()) {
      val o = arr.optJSONObject(i) ?: continue
      out += CustomSceneTemplate(
        id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
        name = o.optString("name", "Custom Scene"),
        imagePath = o.optString("imagePath").takeIf { it.isNotBlank() },
        bgColorHex = o.optLong("bgColorHex", 0xFF1E293B),
        zoom = o.optDouble("zoom", 1.0).toFloat(),
        offsetX = o.optDouble("offsetX", 0.0).toFloat(),
        offsetY = o.optDouble("offsetY", 0.0).toFloat(),
        createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis()),
      )
    }
    return out
  }
}

sealed class ImportedCustomPackResult {
  data class CharacterImported(val template: CustomCharacterTemplate) : ImportedCustomPackResult()
  data class SceneImported(val scene: CustomSceneTemplate) : ImportedCustomPackResult()
  data class Error(val message: String) : ImportedCustomPackResult()
}

/**
 * Portable .zip pack exporter/importer so custom characters (with all PNG parts)
 * and custom scenes (with background image) can be shared or moved to another device.
 */
object CustomPackManager {
  private const val MANIFEST_NAME = "manifest.json"
  private const val TYPE_CHARACTER = "CHARACTER"
  private const val TYPE_SCENE = "SCENE"

  private fun writeViewToZip(
    vd: CharacterViewData,
    prefix: String,
    zos: ZipOutputStream,
  ): JSONObject {
    val partsArr = JSONArray()
    vd.parts.forEachIndexed { idx, p ->
      var entryName = ""
      val srcPath = p.imagePath
      if (!srcPath.isNullOrBlank()) {
        val f = File(srcPath)
        if (f.exists()) {
          val ext = f.extension.ifBlank { "png" }
          entryName = "assets/${prefix}part_${idx}_${p.slot.name.lowercase()}.$ext"
          zos.putNextEntry(ZipEntry(entryName))
          f.inputStream().use { it.copyTo(zos) }
          zos.closeEntry()
        }
      }
      partsArr.put(
        JSONObject().apply {
          put("slot", p.slot.name)
          put("assetEntry", entryName)
          put("useVectorFallback", p.useVectorFallback)
          put("visible", p.visible)
          put("scale", p.scale.toDouble())
          put("rotationDeg", p.rotationDeg.toDouble())
          put("offsetXNorm", p.offsetXNorm.toDouble())
          put("offsetYNorm", p.offsetYNorm.toDouble())
          put("pivotX", p.pivotX.toDouble())
          put("pivotY", p.pivotY.toDouble())
          put("flipH", p.flipH)
          put("layerOffset", p.layerOffset)
        },
      )
    }

    val customBonesArr = JSONArray()
    vd.customBones.forEachIndexed { idx, cb ->
      var entryName = ""
      val srcPath = cb.imagePath
      if (!srcPath.isNullOrBlank()) {
        val f = File(srcPath)
        if (f.exists()) {
          val ext = f.extension.ifBlank { "png" }
          entryName = "assets/${prefix}cbone_${idx}.$ext"
          zos.putNextEntry(ZipEntry(entryName))
          f.inputStream().use { it.copyTo(zos) }
          zos.closeEntry()
        }
      }
      customBonesArr.put(
        JSONObject().apply {
          put("id", cb.id)
          put("name", cb.name)
          put("parentBone", cb.parentBone.name)
          if (!cb.parentCustomBoneId.isNullOrBlank()) put("parentCustomBoneId", cb.parentCustomBoneId)
          put("attachToParentEnd", cb.attachToParentEnd)
          put("offsetXNorm", cb.offsetXNorm.toDouble())
          put("offsetYNorm", cb.offsetYNorm.toDouble())
          put("lengthNorm", cb.lengthNorm.toDouble())
          put("angleDeg", cb.angleDeg.toDouble())
          put("assetEntry", entryName)
          put("scale", cb.scale.toDouble())
          put("pivotX", cb.pivotX.toDouble())
          put("pivotY", cb.pivotY.toDouble())
          put("flipH", cb.flipH)
          put("layerOffset", cb.layerOffset)
          put("visible", cb.visible)
          put("swayAmountDeg", cb.swayAmountDeg.toDouble())
          put("swaySpeed", cb.swaySpeed.toDouble())
        },
      )
    }

    val bxObj = JSONObject().apply {
      vd.boneXOffsets.forEach { (k, v) -> put(k.name, v.toDouble()) }
      vd.extraBoneXOffsets.forEach { (k, v) -> put(k, v.toDouble()) }
    }
    val byObj = JSONObject().apply {
      vd.boneYOffsets.forEach { (k, v) -> put(k.name, v.toDouble()) }
      vd.extraBoneYOffsets.forEach { (k, v) -> put(k, v.toDouble()) }
    }
    val bsObj = JSONObject().apply {
      vd.boneScales.forEach { (k, v) -> put(k.name, v.toDouble()) }
      vd.extraBoneScales.forEach { (k, v) -> put(k, v.toDouble()) }
    }
    val brObj = JSONObject().apply {
      vd.boneRotations.forEach { (k, v) -> put(k.name, v.toDouble()) }
      vd.extraBoneRotations.forEach { (k, v) -> put(k, v.toDouble()) }
    }

    val customRigObj: JSONObject? = vd.customRig?.let { cr ->
      var fullBodyEntry = ""
      val fbPath = cr.fullBodyImagePath
      if (!fbPath.isNullOrBlank()) {
        val f = File(fbPath)
        if (f.exists()) {
          val ext = f.extension.ifBlank { "png" }
          fullBodyEntry = "assets/${prefix}rig_fullbody.$ext"
          zos.putNextEntry(ZipEntry(fullBodyEntry))
          f.inputStream().use { it.copyTo(zos) }
          zos.closeEntry()
        }
      }
      val bonesArr = JSONArray()
      cr.bones.forEachIndexed { idx, b ->
        var partEntry = ""
        val pPath = b.partImagePath
        if (!pPath.isNullOrBlank()) {
          val f = File(pPath)
          if (f.exists()) {
            val ext = f.extension.ifBlank { "png" }
            partEntry = "assets/${prefix}rig_bone_$idx.$ext"
            zos.putNextEntry(ZipEntry(partEntry))
            f.inputStream().use { it.copyTo(zos) }
            zos.closeEntry()
          }
        }
        bonesArr.put(
          JSONObject().apply {
            put("id", b.id)
            put("name", b.name)
            put("parentId", b.parentId ?: "")
            put("startXNorm", b.startXNorm.toDouble())
            put("startYNorm", b.startYNorm.toDouble())
            put("endXNorm", b.endXNorm.toDouble())
            put("endYNorm", b.endYNorm.toDouble())
            put("influenceNorm", b.influenceNorm.toDouble())
            put("assetEntry", partEntry)
            put("partScale", b.partScale.toDouble())
            put("partRotationDeg", b.partRotationDeg.toDouble())
            put("partOffsetXNorm", b.partOffsetXNorm.toDouble())
            put("partOffsetYNorm", b.partOffsetYNorm.toDouble())
            put("partPivotX", b.partPivotX.toDouble())
            put("partPivotY", b.partPivotY.toDouble())
            put("partFlipH", b.partFlipH)
            put("layerOrder", b.layerOrder)
            put("visible", b.visible)
            b.pngAnchorXNorm?.let { put("pngAnchorXNorm", it.toDouble()) }
            b.pngAnchorYNorm?.let { put("pngAnchorYNorm", it.toDouble()) }
            b.pngBaseAngleDeg?.let { put("pngBaseAngleDeg", it.toDouble()) }
            put("standardRole", b.standardRole?.name ?: "")
            put("connectedToParent", b.connectedToParent)
            put("swayAmountDeg", b.swayAmountDeg.toDouble())
            put("swaySpeed", b.swaySpeed.toDouble())
          },
        )
      }
      JSONObject().apply {
        put("mode", cr.mode.name)
        put("fullBodyEntry", fullBodyEntry)
        put("meshCols", cr.meshCols)
        put("meshRows", cr.meshRows)
        put("bones", bonesArr)
      }
    }

    return JSONObject().apply {
      put("baseTemplateId", vd.baseTemplateId ?: "")
      put("parts", partsArr)
      put("boneXOffsets", bxObj)
      put("boneYOffsets", byObj)
      put("boneScales", bsObj)
      put("boneRotations", brObj)
      put("customBones", customBonesArr)
      if (customRigObj != null) put("customRig", customRigObj)
    }
  }

  private fun readViewFromJson(
    o: JSONObject,
    extractedBytes: Map<String, ByteArray>,
    characterPartsDir: File,
    filePrefix: String,
  ): CharacterViewData {
    val arr = o.optJSONArray("parts") ?: JSONArray()
    val parts = mutableListOf<CustomPartAttachment>()
    for (i in 0 until arr.length()) {
      val p = arr.optJSONObject(i) ?: continue
      val slot = runCatching { SpriteSlot.valueOf(p.optString("slot")) }.getOrNull() ?: continue
      val assetEntry = p.optString("assetEntry")
      val localPath = extractedBytes[assetEntry]?.let { bytes ->
        val ext = assetEntry.substringAfterLast('.', "png").ifBlank { "png" }
        val dst = File(characterPartsDir, "imp_${filePrefix}${slot.name.lowercase()}_${UUID.randomUUID()}.$ext")
        dst.writeBytes(bytes)
        dst.absolutePath
      }
      val (dx, dy) = slot.defaultPivot()
      parts += CustomPartAttachment(
        slot = slot,
        imagePath = localPath,
        useVectorFallback = p.optBoolean("useVectorFallback", true),
        visible = p.optBoolean("visible", true),
        scale = p.optDouble("scale", 1.0).toFloat(),
        rotationDeg = p.optDouble("rotationDeg", 0.0).toFloat(),
        offsetXNorm = p.optDouble("offsetXNorm", 0.0).toFloat(),
        offsetYNorm = p.optDouble("offsetYNorm", 0.0).toFloat(),
        pivotX = p.optDouble("pivotX", dx.toDouble()).toFloat(),
        pivotY = p.optDouble("pivotY", dy.toDouble()).toFloat(),
        flipH = p.optBoolean("flipH", false),
        layerOffset = p.optInt("layerOffset", 0),
      )
    }
    val customBonesArr = o.optJSONArray("customBones") ?: JSONArray()
    val customBones = mutableListOf<CustomBoneAttachment>()
    for (i in 0 until customBonesArr.length()) {
      val b = customBonesArr.optJSONObject(i) ?: continue
      val parent = runCatching { BoneId.valueOf(b.optString("parentBone")) }.getOrDefault(BoneId.TORSO)
      val assetEntry = b.optString("assetEntry")
      val localPath = extractedBytes[assetEntry]?.let { bytes ->
        val ext = assetEntry.substringAfterLast('.', "png").ifBlank { "png" }
        val dst = File(characterPartsDir, "imp_${filePrefix}cbone_${UUID.randomUUID()}.$ext")
        dst.writeBytes(bytes)
        dst.absolutePath
      }
      customBones += CustomBoneAttachment(
        id = b.optString("id").ifBlank { UUID.randomUUID().toString() },
        name = b.optString("name", "Custom Bone"),
        parentBone = parent,
        offsetXNorm = b.optDouble("offsetXNorm", 0.0).toFloat(),
        offsetYNorm = b.optDouble("offsetYNorm", 0.0).toFloat(),
        lengthNorm = b.optDouble("lengthNorm", 0.14).toFloat(),
        angleDeg = b.optDouble("angleDeg", 0.0).toFloat(),
        imagePath = localPath,
        scale = b.optDouble("scale", 1.0).toFloat(),
        pivotX = b.optDouble("pivotX", 0.5).toFloat(),
        pivotY = b.optDouble("pivotY", 0.1).toFloat(),
        flipH = b.optBoolean("flipH", false),
        layerOffset = b.optInt("layerOffset", 1),
        visible = b.optBoolean("visible", true),
        swayAmountDeg = b.optDouble("swayAmountDeg", 0.0).toFloat(),
        swaySpeed = b.optDouble("swaySpeed", 1.0).toFloat(),
        parentCustomBoneId = b.optString("parentCustomBoneId").takeIf { it.isNotBlank() },
        attachToParentEnd = b.optBoolean("attachToParentEnd", false),
      )
    }
    fun readBoneFloatMap(key: String): Map<BoneId, Float> {
      val out = mutableMapOf<BoneId, Float>()
      o.optJSONObject(key)?.let { obj ->
        val keys = obj.keys()
        while (keys.hasNext()) {
          val k = keys.next()
          val id = runCatching { BoneId.valueOf(k) }.getOrNull() ?: continue
          out[id] = obj.optDouble(k, 0.0).toFloat()
        }
      }
      return out
    }
    fun readExtraBoneFloatMap(key: String): Map<String, Float> {
      val out = mutableMapOf<String, Float>()
      o.optJSONObject(key)?.let { obj ->
        val keys = obj.keys()
        while (keys.hasNext()) {
          val k = keys.next()
          if (runCatching { BoneId.valueOf(k) }.getOrNull() == null) {
            out[k] = obj.optDouble(k, 0.0).toFloat()
          }
        }
      }
      return out
    }
    val importedCustomRig = o.optJSONObject("customRig")?.let { crObj ->
      val mode = runCatching { CustomRigMode.valueOf(crObj.optString("mode")) }.getOrDefault(CustomRigMode.FULL_BODY)
      val fbEntry = crObj.optString("fullBodyEntry")
      val fbPath = extractedBytes[fbEntry]?.let { bytes ->
        val ext = fbEntry.substringAfterLast('.', "png").ifBlank { "png" }
        val dst = File(characterPartsDir, "imp_${filePrefix}rig_full_${UUID.randomUUID()}.$ext")
        dst.writeBytes(bytes)
        dst.absolutePath
      }
      val bArr = crObj.optJSONArray("bones") ?: JSONArray()
      val rigBones = mutableListOf<RigBoneNode>()
      for (i in 0 until bArr.length()) {
        val b = bArr.optJSONObject(i) ?: continue
        val entry = b.optString("assetEntry")
        val localPath = extractedBytes[entry]?.let { bytes ->
          val ext = entry.substringAfterLast('.', "png").ifBlank { "png" }
          val dst = File(characterPartsDir, "imp_${filePrefix}rig_bone_${UUID.randomUUID()}.$ext")
          dst.writeBytes(bytes)
          dst.absolutePath
        }
        val roleStr = b.optString("standardRole")
        rigBones += RigBoneNode(
          id = b.optString("id").ifBlank { UUID.randomUUID().toString() },
          name = b.optString("name", "Bone"),
          parentId = b.optString("parentId").takeIf { it.isNotBlank() },
          startXNorm = b.optDouble("startXNorm", 0.5).toFloat(),
          startYNorm = b.optDouble("startYNorm", 0.5).toFloat(),
          endXNorm = b.optDouble("endXNorm", 0.5).toFloat(),
          endYNorm = b.optDouble("endYNorm", 0.36).toFloat(),
          influenceNorm = b.optDouble("influenceNorm", 0.22).toFloat(),
          partImagePath = localPath,
          partScale = b.optDouble("partScale", 1.0).toFloat(),
          partRotationDeg = b.optDouble("partRotationDeg", 0.0).toFloat(),
          partOffsetXNorm = b.optDouble("partOffsetXNorm", 0.0).toFloat(),
          partOffsetYNorm = b.optDouble("partOffsetYNorm", 0.0).toFloat(),
          partPivotX = b.optDouble("partPivotX", 0.5).toFloat(),
          partPivotY = b.optDouble("partPivotY", 0.12).toFloat(),
          partFlipH = b.optBoolean("partFlipH", false),
          layerOrder = b.optInt("layerOrder", 0),
          visible = b.optBoolean("visible", true),
          pngAnchorXNorm = if (b.has("pngAnchorXNorm") && !b.isNull("pngAnchorXNorm")) b.optDouble("pngAnchorXNorm").toFloat() else null,
          pngAnchorYNorm = if (b.has("pngAnchorYNorm") && !b.isNull("pngAnchorYNorm")) b.optDouble("pngAnchorYNorm").toFloat() else null,
          pngBaseAngleDeg = if (b.has("pngBaseAngleDeg") && !b.isNull("pngBaseAngleDeg")) b.optDouble("pngBaseAngleDeg").toFloat() else null,
          standardRole = if (roleStr.isBlank()) null else runCatching { BoneId.valueOf(roleStr) }.getOrNull(),
          connectedToParent = b.optBoolean("connectedToParent", true),
          swayAmountDeg = b.optDouble("swayAmountDeg", 0.0).toFloat(),
          swaySpeed = b.optDouble("swaySpeed", 1.0).toFloat(),
        )
      }
      CustomRigDefinition(
        mode = mode,
        fullBodyImagePath = fbPath,
        meshCols = crObj.optInt("meshCols", 14).coerceIn(6, 24),
        meshRows = crObj.optInt("meshRows", 18).coerceIn(8, 28),
        bones = rigBones,
      )
    }
    val extraX = readExtraBoneFloatMap("boneXOffsets")
    val extraY = readExtraBoneFloatMap("boneYOffsets")
    val extraScales = readExtraBoneFloatMap("boneScales")
    val extraRots = readExtraBoneFloatMap("boneRotations")
    return CharacterViewData(
      baseTemplateId = o.optString("baseTemplateId").takeIf { it.isNotBlank() },
      parts = parts,
      boneXOffsets = readBoneFloatMap("boneXOffsets"),
      boneYOffsets = readBoneFloatMap("boneYOffsets"),
      boneScales = readBoneFloatMap("boneScales"),
      boneRotations = readBoneFloatMap("boneRotations"),
      extraBoneXOffsets = extraX,
      extraBoneYOffsets = extraY,
      extraBoneScales = extraScales,
      extraBoneRotations = extraRots,
      useCreatorExactRig = extraX.isNotEmpty() || extraY.isNotEmpty() || extraScales.isNotEmpty() || extraRots.isNotEmpty() || o.optInt("version", 0) >= 4,
      customBones = customBones,
      customRig = importedCustomRig,
    )
  }

  fun exportCharacterZip(template: CustomCharacterTemplate, output: OutputStream) {
    ZipOutputStream(output).use { zos ->
      val primaryJson = writeViewToZip(template.viewDataFor(template.defaultFrontView), "", zos)
      val frontJson = template.frontViewData?.let { writeViewToZip(it, "front/", zos) }
      val sideJson = template.sideViewData?.let { writeViewToZip(it, "side/", zos) }
      val avail = JSONArray().apply {
        if (template.supportsView(true)) put("FRONT")
        if (template.supportsView(false)) put("SIDE")
      }
      val manifest = JSONObject().apply {
        put("packType", TYPE_CHARACTER)
        put("version", 4)
        put("name", template.name)
        put("roleTag", template.roleTag)
        put("categoryKind", template.categoryKind.name)
        put("baseTemplateId", template.baseTemplateId ?: "")
        put("skinColorHex", template.skinColorHex)
        put("shirtColorHex", template.shirtColorHex)
        put("pantsColorHex", template.pantsColorHex)
        put("hairColorHex", template.hairColorHex)
        put("defaultFrontView", template.defaultFrontView)
        put("availableViews", avail)
        put("parts", primaryJson.optJSONArray("parts") ?: JSONArray())
        put("boneXOffsets", primaryJson.optJSONObject("boneXOffsets") ?: JSONObject())
        put("boneYOffsets", primaryJson.optJSONObject("boneYOffsets") ?: JSONObject())
        put("boneScales", primaryJson.optJSONObject("boneScales") ?: JSONObject())
        put("boneRotations", primaryJson.optJSONObject("boneRotations") ?: JSONObject())
        put("customBones", primaryJson.optJSONArray("customBones") ?: JSONArray())
        primaryJson.optJSONObject("customRig")?.let { put("customRig", it) }
        if (frontJson != null) put("frontView", frontJson)
        if (sideJson != null) put("sideView", sideJson)
      }
      zos.putNextEntry(ZipEntry(MANIFEST_NAME))
      zos.write(manifest.toString(2).toByteArray(Charsets.UTF_8))
      zos.closeEntry()
    }
  }

  fun exportSceneZip(scene: CustomSceneTemplate, output: OutputStream) {
    ZipOutputStream(output).use { zos ->
      var assetEntry = ""
      val srcPath = scene.imagePath
      if (!srcPath.isNullOrBlank()) {
        val f = File(srcPath)
        if (f.exists()) {
          assetEntry = "assets/scene_bg.png"
          zos.putNextEntry(ZipEntry(assetEntry))
          f.inputStream().use { it.copyTo(zos) }
          zos.closeEntry()
        }
      }
      val manifest = JSONObject().apply {
        put("packType", TYPE_SCENE)
        put("version", 1)
        put("name", scene.name)
        put("assetEntry", assetEntry)
        put("bgColorHex", scene.bgColorHex)
        put("zoom", scene.zoom.toDouble())
        put("offsetX", scene.offsetX.toDouble())
        put("offsetY", scene.offsetY.toDouble())
      }
      zos.putNextEntry(ZipEntry(MANIFEST_NAME))
      zos.write(manifest.toString(2).toByteArray(Charsets.UTF_8))
      zos.closeEntry()
    }
  }

  /**
   * Reads a .zip pack from [input] safely (ignoring path-traversal entries) and extracts
   * images into [characterPartsDir] or [sceneImagesDir] based on packType.
   */
  fun importPackStream(
    input: InputStream,
    characterPartsDir: File,
    sceneImagesDir: File,
  ): ImportedCustomPackResult {
    return runCatching {
      var manifestJson: String? = null
      val extractedBytes = mutableMapOf<String, ByteArray>()
      var totalBytes = 0L
      val maxTotalBytes = 40L * 1024L * 1024L

      ZipInputStream(input).use { zis ->
        var entry = zis.nextEntry
        while (entry != null) {
          val safeName = entry.name.replace('\\', '/').trimStart('/')
          if (!entry.isDirectory && !safeName.contains("..")) {
            val baos = ByteArrayOutputStream()
            val buf = ByteArray(8192)
            var read = zis.read(buf)
            while (read > 0) {
              totalBytes += read
              if (totalBytes > maxTotalBytes) {
                return ImportedCustomPackResult.Error("Pack file is too large (max 40 MB).")
              }
              baos.write(buf, 0, read)
              read = zis.read(buf)
            }
            if (safeName == MANIFEST_NAME) {
              manifestJson = baos.toString(Charsets.UTF_8.name())
            } else if (safeName.startsWith("assets/")) {
              extractedBytes[safeName] = baos.toByteArray()
            }
          }
          zis.closeEntry()
          entry = zis.nextEntry
        }
      }

      val jsonText = manifestJson ?: return ImportedCustomPackResult.Error("Invalid pack: missing manifest.json")
      val o = JSONObject(jsonText)
      when (o.optString("packType")) {
        TYPE_CHARACTER -> {
          characterPartsDir.mkdirs()
          val primaryView = readViewFromJson(o, extractedBytes, characterPartsDir, "")
          val frontView = o.optJSONObject("frontView")?.let {
            readViewFromJson(it, extractedBytes, characterPartsDir, "front_")
          }
          val sideView = o.optJSONObject("sideView")?.let {
            readViewFromJson(it, extractedBytes, characterPartsDir, "side_")
          }
          val isExactCreator = o.optInt("version", 0) >= 4 ||
            primaryView.useCreatorExactRig ||
            sideView?.useCreatorExactRig == true
          val template = CustomCharacterTemplate(
            id = UUID.randomUUID().toString(),
            name = o.optString("name", "Imported Character"),
            roleTag = o.optString("roleTag", "Imported"),
            categoryKind = runCatching { CustomCreatorKind.valueOf(o.optString("categoryKind")) }
              .getOrDefault(CustomCreatorKind.HUMAN),
            baseTemplateId = primaryView.baseTemplateId,
            parts = primaryView.parts,
            boneXOffsets = primaryView.boneXOffsets,
            boneYOffsets = primaryView.boneYOffsets,
            boneScales = primaryView.boneScales,
            boneRotations = primaryView.boneRotations,
            extraBoneXOffsets = primaryView.extraBoneXOffsets,
            extraBoneYOffsets = primaryView.extraBoneYOffsets,
            extraBoneScales = primaryView.extraBoneScales,
            extraBoneRotations = primaryView.extraBoneRotations,
            useCreatorExactRig = isExactCreator,
            customBones = primaryView.customBones,
            customRig = primaryView.customRig,
            frontViewData = frontView,
            sideViewData = sideView,
            skinColorHex = o.optLong("skinColorHex", 0xFFE2AB83),
            shirtColorHex = o.optLong("shirtColorHex", 0xFF3B82F6),
            pantsColorHex = o.optLong("pantsColorHex", 0xFF1E293B),
            hairColorHex = o.optLong("hairColorHex", 0xFF1C1917),
            defaultFrontView = false,
            createdAtMs = System.currentTimeMillis(),
          )
          ImportedCustomPackResult.CharacterImported(template)
        }
        TYPE_SCENE -> {
          sceneImagesDir.mkdirs()
          val assetEntry = o.optString("assetEntry")
          val localPath = extractedBytes[assetEntry]?.let { bytes ->
            val dst = File(sceneImagesDir, "imp_scene_${UUID.randomUUID()}.png")
            dst.writeBytes(bytes)
            dst.absolutePath
          }
          val scene = CustomSceneTemplate(
            id = UUID.randomUUID().toString(),
            name = o.optString("name", "Imported Scene"),
            imagePath = localPath,
            bgColorHex = o.optLong("bgColorHex", 0xFF1E293B),
            zoom = o.optDouble("zoom", 1.0).toFloat(),
            offsetX = o.optDouble("offsetX", 0.0).toFloat(),
            offsetY = o.optDouble("offsetY", 0.0).toFloat(),
            createdAtMs = System.currentTimeMillis(),
          )
          ImportedCustomPackResult.SceneImported(scene)
        }
        else -> ImportedCustomPackResult.Error("Unknown pack type.")
      }
    }.getOrElse {
      ImportedCustomPackResult.Error(it.message ?: "Failed to import pack.")
    }
  }
}
