package com.example.studio.creator

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.studio.model.BoneId
import com.example.studio.model.BuiltInWheelStyle
import com.example.studio.model.CustomVehicleTemplate
import com.example.studio.model.CustomWheelAttachment
import com.example.studio.model.SpriteSlot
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
 * Local draft auto-save, zero-permission PNG import, Character ZIP v4 export/re-import,
 * and Vehicle ZIP export/re-import with strict 40 MB + path-traversal validation.
 */
object CreatorStorage {
  private const val ROOT_DIR = "creator_studio"
  private const val IMAGES_DIR = "images"
  private const val MAX_UNCOMPRESSED_BYTES = 40L * 1024L * 1024L
  private const val MAX_IMAGE_DIM = 1440

  private fun rootDir(context: Context): File = File(context.filesDir, ROOT_DIR).apply { if (!exists()) mkdirs() }
  private fun imagesDir(context: Context): File = File(rootDir(context), IMAGES_DIR).apply { if (!exists()) mkdirs() }
  private fun draftFile(context: Context, category: CreatorCategory): File =
    File(rootDir(context), "draft_${category.name.lowercase()}.json")

  /** Copies a PNG chosen via zero-permission PickVisualMedia into private app storage. */
  fun importImageFromUri(context: Context, uri: Uri, prefix: String = "part"): String? {
    return runCatching {
      val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
      if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
      var sample = 1
      val largest = maxOf(bounds.outWidth, bounds.outHeight)
      while (largest / sample > MAX_IMAGE_DIM * 2 && sample < 16) sample *= 2
      val decoded = BitmapFactory.decodeByteArray(
        bytes, 0, bytes.size,
        BitmapFactory.Options().apply { inSampleSize = sample; inPreferredConfig = Bitmap.Config.ARGB_8888 },
      ) ?: return null
      val maxDim = maxOf(decoded.width, decoded.height)
      val finalBmp = if (maxDim > MAX_IMAGE_DIM) {
        val ratio = MAX_IMAGE_DIM.toFloat() / maxDim.toFloat()
        Bitmap.createScaledBitmap(decoded, (decoded.width * ratio).toInt().coerceAtLeast(1), (decoded.height * ratio).toInt().coerceAtLeast(1), true)
      } else decoded
      val dst = File(imagesDir(context), "${prefix}_${UUID.randomUUID()}.png")
      FileOutputStream(dst).use { finalBmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
      if (finalBmp !== decoded) finalBmp.recycle()
      decoded.recycle()
      dst.absolutePath
    }.getOrNull()
  }

  fun saveDraft(context: Context, draft: CreatorDraft) {
    runCatching {
      val json = serializeDraft(draft)
      draftFile(context, draft.category).writeText(json.toString(2))
    }
  }

  fun loadDraft(context: Context, category: CreatorCategory): CreatorDraft {
    val file = draftFile(context, category)
    if (!file.exists()) return CreatorDraft(category = category, name = if (category == CreatorCategory.VEHICLE) "My Vehicle" else "My ${category.label}")
    return runCatching { deserializeDraft(JSONObject(file.readText()), category) }
      .getOrElse { CreatorDraft(category = category, name = if (category == CreatorCategory.VEHICLE) "My Vehicle" else "My ${category.label}") }
  }

  private fun serializeDraft(draft: CreatorDraft): JSONObject = JSONObject().apply {
    put("category", draft.category.name)
    put("name", draft.name)
    put("faceAlreadyHasEyes", draft.faceAlreadyHasEyes)
    put("useFullArmL", draft.useFullArmL)
    put("useFullArmR", draft.useFullArmR)
    put("useFullLegL", draft.useFullLegL)
    put("useFullLegR", draft.useFullLegR)
    put("bgMode", draft.bgMode.name)
    put("bgColorHex", draft.bgColorHex)
    put("parts", JSONArray().apply {
      draft.parts.values.forEach { p ->
        put(JSONObject().apply {
          put("slot", p.slot.name)
          put("imagePath", p.imagePath ?: "")
          put("visible", p.visible)
          put("scale", p.scale.toDouble())
          put("rotationDeg", p.rotationDeg.toDouble())
          put("offsetXNorm", p.offsetXNorm.toDouble())
          put("offsetYNorm", p.offsetYNorm.toDouble())
          put("pivotX", p.pivotX.toDouble())
          put("pivotY", p.pivotY.toDouble())
          put("flipH", p.flipH)
          put("layerOffset", p.layerOffset)
          put("useVectorFallback", p.useVectorFallback)
        })
      }
    })
    put("boneScales", JSONObject().apply { draft.boneScales.forEach { (k, v) -> put(k.name, v.toDouble()) } })
    put("boneRotations", JSONObject().apply { draft.boneRotations.forEach { (k, v) -> put(k.name, v.toDouble()) } })
    put("customBones", JSONArray().apply {
      draft.customBones.forEach { cb ->
        put(JSONObject().apply {
          put("id", cb.id)
          put("name", cb.name)
          put("parentBone", cb.parentBone.name)
          put("parentCustomBoneId", cb.parentCustomBoneId ?: "")
          put("attachToParentEnd", cb.attachToParentEnd)
          put("offsetXNorm", cb.offsetXNorm.toDouble())
          put("offsetYNorm", cb.offsetYNorm.toDouble())
          put("lengthNorm", cb.lengthNorm.toDouble())
          put("angleDeg", cb.angleDeg.toDouble())
          put("imagePath", cb.imagePath ?: "")
          put("scale", cb.scale.toDouble())
          put("pivotX", cb.pivotX.toDouble())
          put("pivotY", cb.pivotY.toDouble())
          put("flipH", cb.flipH)
          put("layerOffset", cb.layerOffset)
          put("visible", cb.visible)
          put("swayAmountDeg", cb.swayAmountDeg.toDouble())
          put("swaySpeed", cb.swaySpeed.toDouble())
        })
      }
    })
    put("vehicle", serializeVehicle(draft.vehicle))
  }

  private fun deserializeDraft(o: JSONObject, fallbackCat: CreatorCategory): CreatorDraft {
    val partsMap = defaultCreatorParts().toMutableMap()
    o.optJSONArray("parts")?.let { arr ->
      for (i in 0 until arr.length()) {
        val po = arr.optJSONObject(i) ?: continue
        val slot = runCatching { SpriteSlot.valueOf(po.optString("slot")) }.getOrNull() ?: continue
        val (dx, dy) = slot.defaultPivot()
        partsMap[slot] = CreatorPartState(
          slot = slot,
          imagePath = po.optString("imagePath").takeIf { it.isNotBlank() && File(it).exists() },
          visible = po.optBoolean("visible", true),
          scale = po.optDouble("scale", 1.0).toFloat(),
          rotationDeg = po.optDouble("rotationDeg", 0.0).toFloat(),
          offsetXNorm = po.optDouble("offsetXNorm", 0.0).toFloat(),
          offsetYNorm = po.optDouble("offsetYNorm", 0.0).toFloat(),
          pivotX = po.optDouble("pivotX", dx.toDouble()).toFloat(),
          pivotY = po.optDouble("pivotY", dy.toDouble()).toFloat(),
          flipH = po.optBoolean("flipH", false),
          layerOffset = po.optInt("layerOffset", 0),
          useVectorFallback = po.optBoolean("useVectorFallback", true),
        )
      }
    }
    fun readBoneMap(key: String): Map<CreatorBoneKey, Float> {
      val out = mutableMapOf<CreatorBoneKey, Float>()
      o.optJSONObject(key)?.let { bo ->
        val keys = bo.keys()
        while (keys.hasNext()) {
          val k = keys.next()
          val bk = runCatching { CreatorBoneKey.valueOf(k) }.getOrNull() ?: continue
          out[bk] = bo.optDouble(k, if (key == "boneScales") 1.0 else 0.0).toFloat()
        }
      }
      return out
    }
    val customBones = mutableListOf<CreatorCustomBone>()
    o.optJSONArray("customBones")?.let { arr ->
      for (i in 0 until arr.length()) {
        val bo = arr.optJSONObject(i) ?: continue
        customBones += CreatorCustomBone(
          id = bo.optString("id").ifBlank { UUID.randomUUID().toString() },
          name = bo.optString("name", "Extra Bone"),
          parentBone = runCatching { BoneId.valueOf(bo.optString("parentBone")) }.getOrDefault(BoneId.TORSO),
          parentCustomBoneId = bo.optString("parentCustomBoneId").takeIf { it.isNotBlank() },
          attachToParentEnd = bo.optBoolean("attachToParentEnd", true),
          offsetXNorm = bo.optDouble("offsetXNorm", 0.0).toFloat(),
          offsetYNorm = bo.optDouble("offsetYNorm", 0.0).toFloat(),
          lengthNorm = bo.optDouble("lengthNorm", 0.14).toFloat(),
          angleDeg = bo.optDouble("angleDeg", 0.0).toFloat(),
          imagePath = bo.optString("imagePath").takeIf { it.isNotBlank() && File(it).exists() },
          scale = bo.optDouble("scale", 1.0).toFloat(),
          pivotX = bo.optDouble("pivotX", 0.5).toFloat(),
          pivotY = bo.optDouble("pivotY", 0.12).toFloat(),
          flipH = bo.optBoolean("flipH", false),
          layerOffset = bo.optInt("layerOffset", 1),
          visible = bo.optBoolean("visible", true),
          swayAmountDeg = bo.optDouble("swayAmountDeg", 0.0).toFloat(),
          swaySpeed = bo.optDouble("swaySpeed", 1.0).toFloat(),
        )
      }
    }
    return CreatorDraft(
      category = runCatching { CreatorCategory.valueOf(o.optString("category")) }.getOrDefault(fallbackCat),
      name = o.optString("name", "My ${fallbackCat.label}"),
      faceAlreadyHasEyes = o.optBoolean("faceAlreadyHasEyes", false),
      parts = partsMap,
      useFullArmL = o.optBoolean("useFullArmL", false),
      useFullArmR = o.optBoolean("useFullArmR", false),
      useFullLegL = o.optBoolean("useFullLegL", false),
      useFullLegR = o.optBoolean("useFullLegR", false),
      boneScales = readBoneMap("boneScales"),
      boneRotations = readBoneMap("boneRotations"),
      customBones = customBones,
      bgMode = runCatching { CreatorBgMode.valueOf(o.optString("bgMode")) }.getOrDefault(CreatorBgMode.SOLID),
      bgColorHex = o.optLong("bgColorHex", 0xFFFFF8DC),
      vehicle = o.optJSONObject("vehicle")?.let { deserializeVehicle(it) } ?: CustomVehicleTemplate(name = "My Vehicle", bodyImagePath = ""),
    )
  }

  private fun serializeVehicle(v: CustomVehicleTemplate): JSONObject = JSONObject().apply {
    put("id", v.id)
    put("name", v.name)
    put("bodyImagePath", v.bodyImagePath)
    put("bodyScale", v.bodyScale.toDouble())
    put("defaultAutoSpinSpeed", v.defaultAutoSpinSpeed.toDouble())
    put("rotorImagePath", v.rotorImagePath ?: "")
    put("rotorXNorm", v.rotorXNorm.toDouble())
    put("rotorYNorm", v.rotorYNorm.toDouble())
    put("rotorScale", v.rotorScale.toDouble())
    put("rotorSpinSpeed", v.rotorSpinSpeed.toDouble())
    put("wheels", JSONArray().apply {
      v.wheels.forEach { w ->
        put(JSONObject().apply {
          put("id", w.id)
          put("label", w.label)
          put("xNorm", w.xNorm.toDouble())
          put("yNorm", w.yNorm.toDouble())
          put("radiusNorm", w.radiusNorm.toDouble())
          put("style", w.style.name)
          put("customImagePath", w.customImagePath ?: "")
          put("inFrontOfBody", w.inFrontOfBody)
          put("spinMultiplier", w.spinMultiplier.toDouble())
        })
      }
    })
  }

  private fun deserializeVehicle(o: JSONObject): CustomVehicleTemplate {
    val wheels = mutableListOf<CustomWheelAttachment>()
    o.optJSONArray("wheels")?.let { arr ->
      for (i in 0 until arr.length()) {
        val wo = arr.optJSONObject(i) ?: continue
        wheels += CustomWheelAttachment(
          id = wo.optString("id").ifBlank { UUID.randomUUID().toString() },
          label = wo.optString("label", "Wheel"),
          xNorm = wo.optDouble("xNorm", 0.28).toFloat(),
          yNorm = wo.optDouble("yNorm", 0.84).toFloat(),
          radiusNorm = wo.optDouble("radiusNorm", 0.16).toFloat(),
          style = runCatching { BuiltInWheelStyle.valueOf(wo.optString("style")) }.getOrDefault(BuiltInWheelStyle.CAR),
          customImagePath = wo.optString("customImagePath").takeIf { it.isNotBlank() && File(it).exists() },
          inFrontOfBody = wo.optBoolean("inFrontOfBody", true),
          spinMultiplier = wo.optDouble("spinMultiplier", 1.0).toFloat(),
        )
      }
    }
    return CustomVehicleTemplate(
      id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
      name = o.optString("name", "My Vehicle"),
      bodyImagePath = o.optString("bodyImagePath").takeIf { it.isNotBlank() && File(it).exists() } ?: "",
      bodyScale = o.optDouble("bodyScale", 1.0).toFloat(),
      defaultAutoSpinSpeed = o.optDouble("defaultAutoSpinSpeed", 0.0).toFloat(),
      rotorImagePath = o.optString("rotorImagePath").takeIf { it.isNotBlank() && File(it).exists() },
      rotorXNorm = o.optDouble("rotorXNorm", 0.5).toFloat(),
      rotorYNorm = o.optDouble("rotorYNorm", 0.16).toFloat(),
      rotorScale = o.optDouble("rotorScale", 0.45).toFloat(),
      rotorSpinSpeed = o.optDouble("rotorSpinSpeed", 1.4).toFloat(),
      wheels = wheels,
    )
  }

  /**
   * Exports Character ZIP v4 directly matching CustomPackManager.
   * Respects [draft.faceAlreadyHasEyes]: if true and HEAD has a PNG, EYES is NEVER exported/baked.
   * Auto-mirrors sideView -> frontView internally for ZIP v4 compatibility.
   */
  fun exportCharacterZipV4(draft: CreatorDraft, nameOverride: String, faceHasEyes: Boolean, output: OutputStream): Result<Unit> = runCatching {
    val exportDraft = draft.copy(name = nameOverride.trim().ifBlank { "Character" }, faceAlreadyHasEyes = faceHasEyes)
    val activeParts = exportDraft.activeSlots()
      .map { exportDraft.partFor(it) }
      .filter { it.hasPng() && !(faceHasEyes && exportDraft.headHasPng() && it.slot == SpriteSlot.EYES) }

    val bytesWritten = longArrayOf(0L)
    fun checkedWrite(zos: ZipOutputStream, entry: String, data: ByteArray) {
      bytesWritten[0] += data.size
      if (bytesWritten[0] > MAX_UNCOMPRESSED_BYTES) error("Export exceeds 40 MB limit.")
      zos.putNextEntry(ZipEntry(entry))
      zos.write(data)
      zos.closeEntry()
    }

    ZipOutputStream(output).use { zos ->
      fun buildView(prefix: String, mirrored: Boolean): JSONObject {
        val partsArr = JSONArray()
        activeParts.forEachIndexed { idx, p ->
          val src = p.imagePath?.let { File(it) }?.takeIf { it.exists() }
          val entryName = if (src != null) {
            val e = "assets/${prefix}part_${idx}_${p.slot.name.lowercase()}.png"
            checkedWrite(zos, e, src.readBytes())
            e
          } else ""
          partsArr.put(JSONObject().apply {
            put("slot", if (mirrored) (p.slot.oppositeSide() ?: p.slot).name else p.slot.name)
            put("assetEntry", entryName)
            put("useVectorFallback", false)
            put("visible", p.visible)
            put("scale", p.scale.toDouble())
            put("rotationDeg", (if (mirrored) -p.rotationDeg else p.rotationDeg).toDouble())
            put("offsetXNorm", (if (mirrored) -p.offsetXNorm else p.offsetXNorm).toDouble())
            put("offsetYNorm", p.offsetYNorm.toDouble())
            put("pivotX", (if (mirrored) 1f - p.pivotX else p.pivotX).toDouble())
            put("pivotY", p.pivotY.toDouble())
            put("flipH", if (mirrored) !p.flipH else p.flipH)
            put("layerOffset", p.layerOffset)
          })
        }
        val cBonesArr = JSONArray()
        exportDraft.customBones.forEachIndexed { idx, cb ->
          val src = cb.imagePath?.let { File(it) }?.takeIf { it.exists() }
          val entryName = if (src != null) {
            val e = "assets/${prefix}cbone_${idx}.png"
            checkedWrite(zos, e, src.readBytes())
            e
          } else ""
          cBonesArr.put(JSONObject().apply {
            put("id", cb.id)
            put("name", cb.name)
            put("parentBone", cb.parentBone.name)
            put("offsetXNorm", (if (mirrored) -cb.offsetXNorm else cb.offsetXNorm).toDouble())
            put("offsetYNorm", cb.offsetYNorm.toDouble())
            put("lengthNorm", cb.lengthNorm.toDouble())
            put("angleDeg", (if (mirrored) -cb.angleDeg else cb.angleDeg).toDouble())
            put("assetEntry", entryName)
            put("scale", cb.scale.toDouble())
            put("pivotX", cb.pivotX.toDouble())
            put("pivotY", cb.pivotY.toDouble())
            put("flipH", if (mirrored) !cb.flipH else cb.flipH)
            put("layerOffset", cb.layerOffset)
            put("visible", cb.visible)
            put("swayAmountDeg", cb.swayAmountDeg.toDouble())
            put("swaySpeed", cb.swaySpeed.toDouble())
          })
        }
        val bsObj = JSONObject()
        val brObj = JSONObject()
        exportDraft.boneScales.forEach { (k, v) -> k.standardBoneId?.let { bsObj.put(it.name, v.toDouble()) } }
        exportDraft.boneRotations.forEach { (k, v) ->
          k.standardBoneId?.let { brObj.put(it.name, (if (mirrored) -v else v).toDouble()) }
        }
        return JSONObject().apply {
          put("baseTemplateId", exportDraft.category.templateId ?: "aadmi")
          put("parts", partsArr)
          put("boneXOffsets", JSONObject())
          put("boneYOffsets", JSONObject())
          put("boneScales", bsObj)
          put("boneRotations", brObj)
          put("customBones", cBonesArr)
        }
      }

      val primary = buildView("", mirrored = false)
      val sideView = buildView("side/", mirrored = false)
      val frontView = buildView("front/", mirrored = true)

      val manifest = JSONObject().apply {
        put("packType", "CHARACTER")
        put("version", 4)
        put("name", exportDraft.name)
        put("roleTag", "Creator")
        put("categoryKind", exportDraft.category.toCreatorKind().name)
        put("baseTemplateId", exportDraft.category.templateId ?: "aadmi")
        put("skinColorHex", 0xFFE2AB83)
        put("shirtColorHex", 0xFF3B82F6)
        put("pantsColorHex", 0xFF1E293B)
        put("hairColorHex", 0xFF1C1917)
        put("defaultFrontView", false)
        put("availableViews", JSONArray().put("FRONT").put("SIDE"))
        put("parts", primary.getJSONArray("parts"))
        put("boneXOffsets", primary.getJSONObject("boneXOffsets"))
        put("boneYOffsets", primary.getJSONObject("boneYOffsets"))
        put("boneScales", primary.getJSONObject("boneScales"))
        put("boneRotations", primary.getJSONObject("boneRotations"))
        put("customBones", primary.getJSONArray("customBones"))
        put("sideView", sideView)
        put("frontView", frontView)
      }
      checkedWrite(zos, "manifest.json", manifest.toString(2).toByteArray(Charsets.UTF_8))
    }
  }

  /** Exports Vehicle ZIP containing vehicle_config.json + body/rotor/wheel PNGs (40 MB limit). */
  fun exportVehicleZip(vehicle: CustomVehicleTemplate, nameOverride: String, output: OutputStream): Result<Unit> = runCatching {
    val v = vehicle.copy(name = nameOverride.trim().ifBlank { "Vehicle" })
    val bytesWritten = longArrayOf(0L)
    fun checkedWrite(zos: ZipOutputStream, entry: String, data: ByteArray) {
      bytesWritten[0] += data.size
      if (bytesWritten[0] > MAX_UNCOMPRESSED_BYTES) error("Export exceeds 40 MB limit.")
      zos.putNextEntry(ZipEntry(entry))
      zos.write(data)
      zos.closeEntry()
    }
    ZipOutputStream(output).use { zos ->
      val bodyEntry = File(v.bodyImagePath).takeIf { v.bodyImagePath.isNotBlank() && it.exists() }?.let {
        checkedWrite(zos, "body.png", it.readBytes())
        "body.png"
      } ?: ""
      val rotorEntry = v.rotorImagePath?.let { File(it) }?.takeIf { it.exists() }?.let {
        checkedWrite(zos, "rotor.png", it.readBytes())
        "rotor.png"
      } ?: ""
      val wheelsArr = JSONArray()
      v.wheels.forEachIndexed { idx, w ->
        val wEntry = w.customImagePath?.let { File(it) }?.takeIf { it.exists() }?.let {
          val e = "wheel_$idx.png"
          checkedWrite(zos, e, it.readBytes())
          e
        } ?: ""
        wheelsArr.put(JSONObject().apply {
          put("label", w.label)
          put("xNorm", w.xNorm.toDouble())
          put("yNorm", w.yNorm.toDouble())
          put("radiusNorm", w.radiusNorm.toDouble())
          put("style", w.style.name)
          put("imageEntry", wEntry)
          put("inFrontOfBody", w.inFrontOfBody)
          put("spinMultiplier", w.spinMultiplier.toDouble())
        })
      }
      val cfg = JSONObject().apply {
        put("packType", "VEHICLE")
        put("version", 1)
        put("name", v.name)
        put("bodyEntry", bodyEntry)
        put("bodyScale", v.bodyScale.toDouble())
        put("defaultAutoSpinSpeed", v.defaultAutoSpinSpeed.toDouble())
        put("rotorEntry", rotorEntry)
        put("rotorXNorm", v.rotorXNorm.toDouble())
        put("rotorYNorm", v.rotorYNorm.toDouble())
        put("rotorScale", v.rotorScale.toDouble())
        put("rotorSpinSpeed", v.rotorSpinSpeed.toDouble())
        put("wheels", wheelsArr)
      }
      checkedWrite(zos, "vehicle_config.json", cfg.toString(2).toByteArray(Charsets.UTF_8))
    }
  }

  /** Safely re-imports a Character ZIP v4 or Vehicle ZIP (40 MB cap, blocks path traversal). */
  fun reimportZip(context: Context, input: InputStream): Result<CreatorDraft> = runCatching {
    val entries = mutableMapOf<String, ByteArray>()
    var total = 0L
    ZipInputStream(input).use { zis ->
      var ze = zis.nextEntry
      while (ze != null) {
        val safe = ze.name.replace('\\', '/').trimStart('/')
        if (!ze.isDirectory && !safe.contains("..")) {
          val baos = ByteArrayOutputStream()
          val buf = ByteArray(8192)
          var r = zis.read(buf)
          while (r > 0) {
            total += r
            if (total > MAX_UNCOMPRESSED_BYTES) error("ZIP exceeds 40 MB limit.")
            baos.write(buf, 0, r)
            r = zis.read(buf)
          }
          entries[safe] = baos.toByteArray()
        }
        zis.closeEntry()
        ze = zis.nextEntry
      }
    }
    val dir = imagesDir(context)
    val vehicleBytes = entries["vehicle_config.json"]
    if (vehicleBytes != null) {
      val vo = JSONObject(vehicleBytes.toString(Charsets.UTF_8))
      val bodyPath = entries[vo.optString("bodyEntry")]?.let {
        val f = File(dir, "imp_vbody_${UUID.randomUUID()}.png"); f.writeBytes(it); f.absolutePath
      } ?: ""
      val rotorPath = entries[vo.optString("rotorEntry")]?.let {
        val f = File(dir, "imp_vrotor_${UUID.randomUUID()}.png"); f.writeBytes(it); f.absolutePath
      }
      val wheels = mutableListOf<CustomWheelAttachment>()
      vo.optJSONArray("wheels")?.let { arr ->
        for (i in 0 until arr.length()) {
          val wo = arr.optJSONObject(i) ?: continue
          val wPath = entries[wo.optString("imageEntry")]?.let {
            val f = File(dir, "imp_vwheel_${UUID.randomUUID()}.png"); f.writeBytes(it); f.absolutePath
          }
          wheels += CustomWheelAttachment(
            label = wo.optString("label", "Wheel"),
            xNorm = wo.optDouble("xNorm", 0.25).toFloat(),
            yNorm = wo.optDouble("yNorm", 0.85).toFloat(),
            radiusNorm = wo.optDouble("radiusNorm", 0.16).toFloat(),
            style = runCatching { BuiltInWheelStyle.valueOf(wo.optString("style")) }.getOrDefault(BuiltInWheelStyle.CAR),
            customImagePath = wPath,
            inFrontOfBody = wo.optBoolean("inFrontOfBody", true),
            spinMultiplier = wo.optDouble("spinMultiplier", 1.0).toFloat(),
          )
        }
      }
      return@runCatching CreatorDraft(
        category = CreatorCategory.VEHICLE,
        name = vo.optString("name", "Imported Vehicle"),
        vehicle = CustomVehicleTemplate(
          name = vo.optString("name", "Imported Vehicle"),
          bodyImagePath = bodyPath,
          bodyScale = vo.optDouble("bodyScale", 1.0).toFloat(),
          defaultAutoSpinSpeed = vo.optDouble("defaultAutoSpinSpeed", 0.0).toFloat(),
          rotorImagePath = rotorPath,
          rotorXNorm = vo.optDouble("rotorXNorm", 0.5).toFloat(),
          rotorYNorm = vo.optDouble("rotorYNorm", 0.16).toFloat(),
          rotorScale = vo.optDouble("rotorScale", 0.45).toFloat(),
          rotorSpinSpeed = vo.optDouble("rotorSpinSpeed", 1.4).toFloat(),
          wheels = wheels,
        ),
      )
    }

    val manifestBytes = entries["manifest.json"] ?: error("Invalid ZIP: missing manifest.json or vehicle_config.json")
    val mo = JSONObject(manifestBytes.toString(Charsets.UTF_8))
    val cat = when (mo.optString("categoryKind")) {
      "ANIMAL" -> CreatorCategory.ANIMAL
      "BIRD" -> CreatorCategory.BIRD
      else -> CreatorCategory.HUMAN
    }
    val parts = defaultCreatorParts().toMutableMap()
    var fullArmL = false
    var fullArmR = false
    var fullLegL = false
    var fullLegR = false
    mo.optJSONArray("parts")?.let { arr ->
      for (i in 0 until arr.length()) {
        val po = arr.optJSONObject(i) ?: continue
        val slot = runCatching { SpriteSlot.valueOf(po.optString("slot")) }.getOrNull() ?: continue
        val imgPath = entries[po.optString("assetEntry")]?.let {
          val f = File(dir, "imp_${slot.name.lowercase()}_${UUID.randomUUID()}.png"); f.writeBytes(it); f.absolutePath
        }
        val (dx, dy) = slot.defaultPivot()
        parts[slot] = CreatorPartState(
          slot = slot,
          imagePath = imgPath,
          visible = po.optBoolean("visible", true),
          scale = po.optDouble("scale", 1.0).toFloat(),
          rotationDeg = po.optDouble("rotationDeg", 0.0).toFloat(),
          offsetXNorm = po.optDouble("offsetXNorm", 0.0).toFloat(),
          offsetYNorm = po.optDouble("offsetYNorm", 0.0).toFloat(),
          pivotX = po.optDouble("pivotX", dx.toDouble()).toFloat(),
          pivotY = po.optDouble("pivotY", dy.toDouble()).toFloat(),
          flipH = po.optBoolean("flipH", false),
          layerOffset = po.optInt("layerOffset", 0),
          useVectorFallback = po.optBoolean("useVectorFallback", true),
        )
        if (!imgPath.isNullOrBlank()) when (slot) {
          SpriteSlot.FULL_ARM_L -> fullArmL = true
          SpriteSlot.FULL_ARM_R -> fullArmR = true
          SpriteSlot.FULL_LEG_L -> fullLegL = true
          SpriteSlot.FULL_LEG_R -> fullLegR = true
          else -> Unit
        }
      }
    }
    val cBones = mutableListOf<CreatorCustomBone>()
    mo.optJSONArray("customBones")?.let { arr ->
      for (i in 0 until arr.length()) {
        val bo = arr.optJSONObject(i) ?: continue
        val imgPath = entries[bo.optString("assetEntry")]?.let {
          val f = File(dir, "imp_cb_${UUID.randomUUID()}.png"); f.writeBytes(it); f.absolutePath
        }
        cBones += CreatorCustomBone(
          id = bo.optString("id").ifBlank { UUID.randomUUID().toString() },
          name = bo.optString("name", "Extra Bone"),
          parentBone = runCatching { BoneId.valueOf(bo.optString("parentBone")) }.getOrDefault(BoneId.TORSO),
          offsetXNorm = bo.optDouble("offsetXNorm", 0.0).toFloat(),
          offsetYNorm = bo.optDouble("offsetYNorm", 0.0).toFloat(),
          lengthNorm = bo.optDouble("lengthNorm", 0.14).toFloat(),
          angleDeg = bo.optDouble("angleDeg", 0.0).toFloat(),
          imagePath = imgPath,
          scale = bo.optDouble("scale", 1.0).toFloat(),
          pivotX = bo.optDouble("pivotX", 0.5).toFloat(),
          pivotY = bo.optDouble("pivotY", 0.12).toFloat(),
          flipH = bo.optBoolean("flipH", false),
          layerOffset = bo.optInt("layerOffset", 1),
          visible = bo.optBoolean("visible", true),
          swayAmountDeg = bo.optDouble("swayAmountDeg", 0.0).toFloat(),
          swaySpeed = bo.optDouble("swaySpeed", 1.0).toFloat(),
        )
      }
    }
    val bs = mutableMapOf<CreatorBoneKey, Float>()
    mo.optJSONObject("boneScales")?.let { bo ->
      val ks = bo.keys()
      while (ks.hasNext()) {
        val k = ks.next()
        val id = runCatching { BoneId.valueOf(k) }.getOrNull() ?: continue
        bs[CreatorBoneKey.fromBoneId(id)] = bo.optDouble(k, 1.0).toFloat()
      }
    }
    val br = mutableMapOf<CreatorBoneKey, Float>()
    mo.optJSONObject("boneRotations")?.let { bo ->
      val ks = bo.keys()
      while (ks.hasNext()) {
        val k = ks.next()
        val id = runCatching { BoneId.valueOf(k) }.getOrNull() ?: continue
        br[CreatorBoneKey.fromBoneId(id)] = bo.optDouble(k, 0.0).toFloat()
      }
    }
    CreatorDraft(
      category = cat,
      name = mo.optString("name", "Imported"),
      parts = parts,
      useFullArmL = fullArmL,
      useFullArmR = fullArmR,
      useFullLegL = fullLegL,
      useFullLegR = fullLegR,
      boneScales = bs,
      boneRotations = br,
      customBones = cBones,
    )
  }
}
