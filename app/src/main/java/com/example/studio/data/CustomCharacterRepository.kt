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
import com.example.studio.model.RigBoneNode
import com.example.studio.model.SpriteSlot
import com.example.studio.rig.CustomSpriteSheetCache
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Local persistent library for reusable custom characters created in Custom Character Studio.
 * All imported part PNGs are copied into app-private storage (preserving transparency) so
 * deleting gallery photos never breaks saved custom characters.
 */
object CustomCharacterRepository {

  private const val DIR_ROOT = "custom_characters"
  private const val DIR_PARTS = "parts"
  private const val FILE_INDEX = "library.json"
  private const val MAX_PART_DIMENSION = 768

  private fun rootDir(context: Context): File =
    File(context.filesDir, DIR_ROOT).apply { if (!exists()) mkdirs() }

  fun partsDir(context: Context): File =
    File(rootDir(context), DIR_PARTS).apply { if (!exists()) mkdirs() }

  private fun indexFile(context: Context): File =
    File(rootDir(context), FILE_INDEX)

  fun listTemplates(context: Context): List<CustomCharacterTemplate> {
    val file = indexFile(context)
    if (!file.exists()) return emptyList()
    return runCatching {
      deserializeTemplatesJson(file.readText())
    }.getOrDefault(emptyList())
  }

  fun saveTemplate(context: Context, template: CustomCharacterTemplate): List<CustomCharacterTemplate> {
    val existing = listTemplates(context).toMutableList()
    val idx = existing.indexOfFirst { it.id == template.id }
    if (idx >= 0) existing[idx] = template else existing.add(0, template)
    persistAll(context, existing)
    return existing
  }

  fun findByNormalizedName(
    list: List<CustomCharacterTemplate>,
    name: String,
    excludeId: String? = null,
  ): CustomCharacterTemplate? {
    val norm = name.trim().lowercase()
    if (norm.isBlank()) return null
    return list.firstOrNull { it.id != excludeId && it.name.trim().lowercase() == norm }
  }

  fun hasNameConflict(
    list: List<CustomCharacterTemplate>,
    name: String,
    excludeId: String? = null,
  ): Boolean = findByNormalizedName(list, name, excludeId) != null

  private fun cloneViewAssets(context: Context, vd: CharacterViewData?): CharacterViewData? {
    if (vd == null) return null
    fun cloneFile(path: String?, prefix: String): String? {
      if (path.isNullOrBlank()) return null
      val f = File(path)
      if (!f.exists()) return null
      val ext = f.extension.ifBlank { "png" }
      val dst = File(partsDir(context), "${prefix}_${UUID.randomUUID()}.$ext")
      runCatching { f.copyTo(dst, overwrite = true) }
      return dst.absolutePath
    }
    return vd.copy(
      parts = vd.parts.map { it.copy(imagePath = cloneFile(it.imagePath, "part")) },
      customBones = vd.customBones.map { it.copy(id = UUID.randomUUID().toString(), imagePath = cloneFile(it.imagePath, "cbone")) },
      customRig = vd.customRig?.let { cr ->
        cr.copy(
          fullBodyImagePath = cloneFile(cr.fullBodyImagePath, "rig_full"),
          bones = cr.bones.map { b -> b.copy(partImagePath = cloneFile(b.partImagePath, "rig_part")) },
        )
      },
    )
  }

  fun duplicateTemplate(context: Context, sourceId: String): List<CustomCharacterTemplate> {
    val existing = listTemplates(context).toMutableList()
    val src = existing.firstOrNull { it.id == sourceId } ?: return existing
    val baseCopy = src.copy(
      id = UUID.randomUUID().toString(),
      name = "${src.name} Copy",
      createdAtMs = System.currentTimeMillis(),
      parts = src.parts.map { part ->
        val path = part.imagePath
        if (!path.isNullOrBlank() && File(path).exists()) {
          val ext = File(path).extension.ifBlank { "png" }
          val dst = File(partsDir(context), "part_${UUID.randomUUID()}.$ext")
          runCatching { File(path).copyTo(dst, overwrite = true) }
          part.copy(imagePath = dst.absolutePath)
        } else part
      },
      customBones = src.customBones.map { cb ->
        val path = cb.imagePath
        if (!path.isNullOrBlank() && File(path).exists()) {
          val ext = File(path).extension.ifBlank { "png" }
          val dst = File(partsDir(context), "cbone_${UUID.randomUUID()}.$ext")
          runCatching { File(path).copyTo(dst, overwrite = true) }
          cb.copy(id = UUID.randomUUID().toString(), imagePath = dst.absolutePath)
        } else cb.copy(id = UUID.randomUUID().toString())
      },
      frontViewData = cloneViewAssets(context, src.frontViewData),
      sideViewData = cloneViewAssets(context, src.sideViewData),
    )
    existing.add(0, baseCopy)
    persistAll(context, existing)
    return existing
  }

  fun deleteTemplate(context: Context, templateId: String): List<CustomCharacterTemplate> {
    val existing = listTemplates(context)
    val removed = existing.firstOrNull { it.id == templateId }
    val remaining = existing.filterNot { it.id == templateId }
    persistAll(context, remaining)
    // Remove orphaned part/custom-bone/view files that are not referenced by any remaining saved template
    if (removed != null) {
      val stillReferenced = remaining.flatMap { it.allImagePaths() }.toSet()
      removed.allImagePaths().forEach { path ->
        if (path !in stillReferenced) {
          CustomSpriteSheetCache.invalidate(path)
          runCatching { File(path).delete() }
        }
      }
    }
    return remaining
  }

  /**
   * Copies an imported gallery/file image into app-private storage as a transparent PNG,
   * safely downscaling oversized images so rendering stays smooth on mobile devices.
   */
  fun importPartPng(context: Context, uri: Uri, slot: SpriteSlot): String? {
    return runCatching {
      val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
      if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

      var sample = 1
      val largest = maxOf(bounds.outWidth, bounds.outHeight)
      while (largest / sample > MAX_PART_DIMENSION * 2 && sample < 16) sample *= 2

      val decoded = BitmapFactory.decodeByteArray(
        bytes,
        0,
        bytes.size,
        BitmapFactory.Options().apply {
          inSampleSize = sample
          inPreferredConfig = Bitmap.Config.ARGB_8888
        },
      ) ?: return null

      val maxDim = maxOf(decoded.width, decoded.height)
      val finalBmp = if (maxDim > MAX_PART_DIMENSION) {
        val ratio = MAX_PART_DIMENSION.toFloat() / maxDim.toFloat()
        Bitmap.createScaledBitmap(
          decoded,
          (decoded.width * ratio).toInt().coerceAtLeast(1),
          (decoded.height * ratio).toInt().coerceAtLeast(1),
          true,
        )
      } else decoded

      val outFile = File(partsDir(context), "part_${slot.name.lowercase()}_${UUID.randomUUID()}.png")
      FileOutputStream(outFile).use { fos ->
        finalBmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
      }
      if (finalBmp !== decoded) finalBmp.recycle()
      decoded.recycle()
      CustomSpriteSheetCache.invalidate(outFile.absolutePath)
      outFile.absolutePath
    }.getOrNull()
  }

  fun importCustomRigPng(context: Context, uri: Uri, tag: String): String? =
    importCustomBonePng(context, uri, "rig_$tag")

  fun importCustomBonePng(context: Context, uri: Uri, boneId: String): String? {
    return runCatching {
      val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
      if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

      var sample = 1
      val largest = maxOf(bounds.outWidth, bounds.outHeight)
      while (largest / sample > MAX_PART_DIMENSION * 2 && sample < 16) sample *= 2

      val decoded = BitmapFactory.decodeByteArray(
        bytes,
        0,
        bytes.size,
        BitmapFactory.Options().apply {
          inSampleSize = sample
          inPreferredConfig = Bitmap.Config.ARGB_8888
        },
      ) ?: return null

      val maxDim = maxOf(decoded.width, decoded.height)
      val finalBmp = if (maxDim > MAX_PART_DIMENSION) {
        val ratio = MAX_PART_DIMENSION.toFloat() / maxDim.toFloat()
        Bitmap.createScaledBitmap(
          decoded,
          (decoded.width * ratio).toInt().coerceAtLeast(1),
          (decoded.height * ratio).toInt().coerceAtLeast(1),
          true,
        )
      } else decoded

      val safeId = boneId.replace(Regex("[^a-zA-Z0-9_]"), "").take(16)
      val outFile = File(partsDir(context), "cbone_${safeId}_${UUID.randomUUID()}.png")
      FileOutputStream(outFile).use { fos ->
        finalBmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
      }
      if (finalBmp !== decoded) finalBmp.recycle()
      decoded.recycle()
      CustomSpriteSheetCache.invalidate(outFile.absolutePath)
      outFile.absolutePath
    }.getOrNull()
  }

  private fun persistAll(context: Context, list: List<CustomCharacterTemplate>) {
    indexFile(context).writeText(serializeTemplatesJson(list))
  }

  private fun serializeViewData(vd: CharacterViewData): JSONObject = JSONObject().apply {
    put("baseTemplateId", vd.baseTemplateId ?: "")
    put("parts", serializePartsJsonArray(vd.parts))
    put("boneXOffsets", serializeBoneOffsets(vd.boneXOffsets))
    put("boneYOffsets", serializeBoneOffsets(vd.boneYOffsets))
    put("boneScales", serializeBoneOffsets(vd.boneScales))
    put("boneRotations", serializeBoneOffsets(vd.boneRotations))
    put("extraBoneXOffsets", serializeStringFloatMap(vd.extraBoneXOffsets))
    put("extraBoneYOffsets", serializeStringFloatMap(vd.extraBoneYOffsets))
    put("extraBoneScales", serializeStringFloatMap(vd.extraBoneScales))
    put("extraBoneRotations", serializeStringFloatMap(vd.extraBoneRotations))
    put("useCreatorExactRig", vd.useCreatorExactRig)
    put("customBones", serializeCustomBonesJsonArray(vd.customBones))
    vd.customRig?.let { put("customRig", serializeCustomRigJson(it)) }
  }

  private fun deserializeViewData(o: JSONObject?): CharacterViewData? {
    if (o == null) return null
    return CharacterViewData(
      baseTemplateId = o.optString("baseTemplateId").takeIf { it.isNotBlank() },
      parts = deserializePartsJsonArray(o.optJSONArray("parts")),
      boneXOffsets = deserializeBoneOffsets(o.optJSONObject("boneXOffsets")),
      boneYOffsets = deserializeBoneOffsets(o.optJSONObject("boneYOffsets")),
      boneScales = deserializeBoneOffsets(o.optJSONObject("boneScales")),
      boneRotations = deserializeBoneOffsets(o.optJSONObject("boneRotations")),
      extraBoneXOffsets = deserializeStringFloatMap(o.optJSONObject("extraBoneXOffsets")),
      extraBoneYOffsets = deserializeStringFloatMap(o.optJSONObject("extraBoneYOffsets")),
      extraBoneScales = deserializeStringFloatMap(o.optJSONObject("extraBoneScales")),
      extraBoneRotations = deserializeStringFloatMap(o.optJSONObject("extraBoneRotations")),
      useCreatorExactRig = o.optBoolean("useCreatorExactRig", false),
      customBones = deserializeCustomBonesJsonArray(o.optJSONArray("customBones")),
      customRig = deserializeCustomRigJson(o.optJSONObject("customRig")),
    )
  }

  fun serializeTemplatesJson(list: List<CustomCharacterTemplate>): String {
    val arr = JSONArray()
    list.forEach { t ->
      val obj = JSONObject().apply {
        put("id", t.id)
        put("name", t.name)
        put("roleTag", t.roleTag)
        put("categoryKind", t.categoryKind.name)
        put("baseTemplateId", t.baseTemplateId ?: "")
        put("skinColorHex", t.skinColorHex)
        put("shirtColorHex", t.shirtColorHex)
        put("pantsColorHex", t.pantsColorHex)
        put("hairColorHex", t.hairColorHex)
        put("defaultFrontView", t.defaultFrontView)
        put("createdAtMs", t.createdAtMs)
        put("parts", serializePartsJsonArray(t.parts))
        put("boneXOffsets", serializeBoneOffsets(t.boneXOffsets))
        put("boneYOffsets", serializeBoneOffsets(t.boneYOffsets))
        put("boneScales", serializeBoneOffsets(t.boneScales))
        put("boneRotations", serializeBoneOffsets(t.boneRotations))
        put("extraBoneXOffsets", serializeStringFloatMap(t.extraBoneXOffsets))
        put("extraBoneYOffsets", serializeStringFloatMap(t.extraBoneYOffsets))
        put("extraBoneScales", serializeStringFloatMap(t.extraBoneScales))
        put("extraBoneRotations", serializeStringFloatMap(t.extraBoneRotations))
        put("useCreatorExactRig", t.useCreatorExactRig)
        put("customBones", serializeCustomBonesJsonArray(t.customBones))
        t.customRig?.let { put("customRig", serializeCustomRigJson(it)) }
        t.frontViewData?.let { put("frontViewData", serializeViewData(it)) }
        t.sideViewData?.let { put("sideViewData", serializeViewData(it)) }
      }
      arr.put(obj)
    }
    return arr.toString(2)
  }

  fun deserializeTemplatesJson(json: String): List<CustomCharacterTemplate> {
    if (json.isBlank()) return emptyList()
    val arr = JSONArray(json)
    val result = mutableListOf<CustomCharacterTemplate>()
    for (i in 0 until arr.length()) {
      val o = arr.optJSONObject(i) ?: continue
      result += CustomCharacterTemplate(
        id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
        name = o.optString("name", "Custom Character"),
        roleTag = o.optString("roleTag", "Custom"),
        categoryKind = runCatching { CustomCreatorKind.valueOf(o.optString("categoryKind")) }
          .getOrDefault(CustomCreatorKind.HUMAN),
        baseTemplateId = o.optString("baseTemplateId").takeIf { it.isNotBlank() },
        skinColorHex = o.optLong("skinColorHex", 0xFFE2AB83),
        shirtColorHex = o.optLong("shirtColorHex", 0xFF3B82F6),
        pantsColorHex = o.optLong("pantsColorHex", 0xFF1E293B),
        hairColorHex = o.optLong("hairColorHex", 0xFF1C1917),
        defaultFrontView = o.optBoolean("defaultFrontView", false),
        createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis()),
        parts = deserializePartsJsonArray(o.optJSONArray("parts")),
        boneXOffsets = deserializeBoneOffsets(o.optJSONObject("boneXOffsets")),
        boneYOffsets = deserializeBoneOffsets(o.optJSONObject("boneYOffsets")),
        boneScales = deserializeBoneOffsets(o.optJSONObject("boneScales")),
        boneRotations = deserializeBoneOffsets(o.optJSONObject("boneRotations")),
        extraBoneXOffsets = deserializeStringFloatMap(o.optJSONObject("extraBoneXOffsets")),
        extraBoneYOffsets = deserializeStringFloatMap(o.optJSONObject("extraBoneYOffsets")),
        extraBoneScales = deserializeStringFloatMap(o.optJSONObject("extraBoneScales")),
        extraBoneRotations = deserializeStringFloatMap(o.optJSONObject("extraBoneRotations")),
        useCreatorExactRig = o.optBoolean("useCreatorExactRig", false),
        customBones = deserializeCustomBonesJsonArray(o.optJSONArray("customBones")),
        customRig = deserializeCustomRigJson(o.optJSONObject("customRig")),
        frontViewData = deserializeViewData(o.optJSONObject("frontViewData")),
        sideViewData = deserializeViewData(o.optJSONObject("sideViewData")),
      )
    }
    return result
  }

  private fun serializeBoneOffsets(offsets: Map<BoneId, Float>): JSONObject {
    val obj = JSONObject()
    offsets.forEach { (bone, value) -> obj.put(bone.name, value.toDouble()) }
    return obj
  }

  private fun deserializeBoneOffsets(obj: JSONObject?): Map<BoneId, Float> {
    if (obj == null) return emptyMap()
    val out = mutableMapOf<BoneId, Float>()
    val keys = obj.keys()
    while (keys.hasNext()) {
      val k = keys.next()
      val bone = runCatching { BoneId.valueOf(k) }.getOrNull() ?: continue
      out[bone] = obj.optDouble(k, 0.0).toFloat()
    }
    return out
  }

  private fun serializeStringFloatMap(map: Map<String, Float>): JSONObject {
    val obj = JSONObject()
    map.forEach { (key, value) -> obj.put(key, value.toDouble()) }
    return obj
  }

  private fun deserializeStringFloatMap(obj: JSONObject?): Map<String, Float> {
    if (obj == null) return emptyMap()
    val out = mutableMapOf<String, Float>()
    val keys = obj.keys()
    while (keys.hasNext()) {
      val k = keys.next()
      out[k] = obj.optDouble(k, 0.0).toFloat()
    }
    return out
  }

  private fun serializeCustomBonesJsonArray(bones: List<CustomBoneAttachment>): JSONArray {
    val arr = JSONArray()
    bones.forEach { b ->
      arr.put(
        JSONObject().apply {
          put("id", b.id)
          put("name", b.name)
          put("parentBone", b.parentBone.name)
          put("offsetXNorm", b.offsetXNorm.toDouble())
          put("offsetYNorm", b.offsetYNorm.toDouble())
          put("lengthNorm", b.lengthNorm.toDouble())
          put("angleDeg", b.angleDeg.toDouble())
          put("imagePath", b.imagePath ?: "")
          put("scale", b.scale.toDouble())
          put("pivotX", b.pivotX.toDouble())
          put("pivotY", b.pivotY.toDouble())
          put("flipH", b.flipH)
          put("layerOffset", b.layerOffset)
          put("visible", b.visible)
          put("swayAmountDeg", b.swayAmountDeg.toDouble())
          put("swaySpeed", b.swaySpeed.toDouble())
          if (!b.parentCustomBoneId.isNullOrBlank()) put("parentCustomBoneId", b.parentCustomBoneId)
          put("attachToParentEnd", b.attachToParentEnd)
        },
      )
    }
    return arr
  }

  private fun deserializeCustomBonesJsonArray(arr: JSONArray?): List<CustomBoneAttachment> {
    if (arr == null) return emptyList()
    val list = mutableListOf<CustomBoneAttachment>()
    for (i in 0 until arr.length()) {
      val o = arr.optJSONObject(i) ?: continue
      val parent = runCatching { BoneId.valueOf(o.optString("parentBone")) }.getOrDefault(BoneId.TORSO)
      list += CustomBoneAttachment(
        id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
        name = o.optString("name", "Custom Bone"),
        parentBone = parent,
        offsetXNorm = o.optDouble("offsetXNorm", 0.0).toFloat(),
        offsetYNorm = o.optDouble("offsetYNorm", 0.0).toFloat(),
        lengthNorm = o.optDouble("lengthNorm", 0.14).toFloat(),
        angleDeg = o.optDouble("angleDeg", 0.0).toFloat(),
        imagePath = o.optString("imagePath").takeIf { it.isNotBlank() },
        scale = o.optDouble("scale", 1.0).toFloat(),
        pivotX = o.optDouble("pivotX", 0.5).toFloat(),
        pivotY = o.optDouble("pivotY", 0.1).toFloat(),
        flipH = o.optBoolean("flipH", false),
        layerOffset = o.optInt("layerOffset", 1),
        visible = o.optBoolean("visible", true),
        swayAmountDeg = o.optDouble("swayAmountDeg", 0.0).toFloat(),
        swaySpeed = o.optDouble("swaySpeed", 1.0).toFloat(),
        parentCustomBoneId = o.optString("parentCustomBoneId").takeIf { it.isNotBlank() },
        attachToParentEnd = o.optBoolean("attachToParentEnd", false),
      )
    }
    return list
  }

  private fun serializePartsJsonArray(parts: List<CustomPartAttachment>): JSONArray {
    val arr = JSONArray()
    parts.forEach { p ->
      arr.put(
        JSONObject().apply {
          put("slot", p.slot.name)
          put("imagePath", p.imagePath ?: "")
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
    return arr
  }

  private fun deserializePartsJsonArray(arr: JSONArray?): List<CustomPartAttachment> {
    if (arr == null) return emptyList()
    val list = mutableListOf<CustomPartAttachment>()
    for (i in 0 until arr.length()) {
      val o = arr.optJSONObject(i) ?: continue
      val slot = runCatching { SpriteSlot.valueOf(o.optString("slot")) }.getOrNull() ?: continue
      val (defPx, defPy) = slot.defaultPivot()
      list += CustomPartAttachment(
        slot = slot,
        imagePath = o.optString("imagePath").takeIf { it.isNotBlank() },
        useVectorFallback = o.optBoolean("useVectorFallback", true),
        visible = o.optBoolean("visible", true),
        scale = o.optDouble("scale", 1.0).toFloat(),
        rotationDeg = o.optDouble("rotationDeg", 0.0).toFloat(),
        offsetXNorm = o.optDouble("offsetXNorm", 0.0).toFloat(),
        offsetYNorm = o.optDouble("offsetYNorm", 0.0).toFloat(),
        pivotX = o.optDouble("pivotX", defPx.toDouble()).toFloat(),
        pivotY = o.optDouble("pivotY", defPy.toDouble()).toFloat(),
        flipH = o.optBoolean("flipH", false),
        layerOffset = o.optInt("layerOffset", 0),
      )
    }
    return list
  }

  fun serializeCustomRigJson(rig: CustomRigDefinition): JSONObject = JSONObject().apply {
    put("mode", rig.mode.name)
    put("fullBodyImagePath", rig.fullBodyImagePath ?: "")
    put("meshCols", rig.meshCols)
    put("meshRows", rig.meshRows)
    val bonesArr = JSONArray()
    rig.bones.forEach { b ->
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
          put("partImagePath", b.partImagePath ?: "")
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
    put("bones", bonesArr)
  }

  fun deserializeCustomRigJson(o: JSONObject?): CustomRigDefinition? {
    if (o == null) return null
    val mode = runCatching { CustomRigMode.valueOf(o.optString("mode")) }.getOrDefault(CustomRigMode.FULL_BODY)
    val arr = o.optJSONArray("bones") ?: JSONArray()
    val bones = mutableListOf<RigBoneNode>()
    for (i in 0 until arr.length()) {
      val b = arr.optJSONObject(i) ?: continue
      val roleStr = b.optString("standardRole")
      bones += RigBoneNode(
        id = b.optString("id").ifBlank { UUID.randomUUID().toString() },
        name = b.optString("name", "Bone"),
        parentId = b.optString("parentId").takeIf { it.isNotBlank() },
        startXNorm = b.optDouble("startXNorm", 0.5).toFloat(),
        startYNorm = b.optDouble("startYNorm", 0.5).toFloat(),
        endXNorm = b.optDouble("endXNorm", 0.5).toFloat(),
        endYNorm = b.optDouble("endYNorm", 0.36).toFloat(),
        influenceNorm = b.optDouble("influenceNorm", 0.22).toFloat(),
        partImagePath = b.optString("partImagePath").takeIf { it.isNotBlank() },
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
        connectedToParent = b.optBoolean("connectedToParent", false),
        swayAmountDeg = b.optDouble("swayAmountDeg", 0.0).toFloat(),
        swaySpeed = b.optDouble("swaySpeed", 1.0).toFloat(),
      )
    }
    return CustomRigDefinition(
      mode = mode,
      fullBodyImagePath = o.optString("fullBodyImagePath").takeIf { it.isNotBlank() },
      meshCols = o.optInt("meshCols", 14).coerceIn(6, 24),
      meshRows = o.optInt("meshRows", 18).coerceIn(8, 28),
      bones = bones,
    )
  }
}
