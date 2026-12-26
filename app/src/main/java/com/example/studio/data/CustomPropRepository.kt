package com.example.studio.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.studio.model.CustomPropTemplate
import com.example.studio.rig.CustomSpriteSheetCache
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Local persistent library for reusable imported Props (transparent PNGs) that remain
 * permanently inside the Props grid across app restarts until explicitly deleted.
 */
object CustomPropRepository {

  private const val DIR_ROOT = "custom_props"
  private const val DIR_IMAGES = "images"
  private const val FILE_INDEX = "props.json"
  private const val MAX_PROP_DIM = 1024

  private fun rootDir(context: Context): File =
    File(context.filesDir, DIR_ROOT).apply { if (!exists()) mkdirs() }

  fun imagesDir(context: Context): File =
    File(rootDir(context), DIR_IMAGES).apply { if (!exists()) mkdirs() }

  private fun indexFile(context: Context): File =
    File(rootDir(context), FILE_INDEX)

  fun listProps(context: Context): List<CustomPropTemplate> {
    val file = indexFile(context)
    if (!file.exists()) return emptyList()
    return runCatching {
      deserializePropsJson(file.readText()).filter { File(it.imagePath).exists() }
    }.getOrDefault(emptyList())
  }

  fun saveProp(context: Context, prop: CustomPropTemplate): List<CustomPropTemplate> {
    val list = listProps(context).toMutableList()
    val idx = list.indexOfFirst { it.id == prop.id }
    if (idx >= 0) list[idx] = prop else list.add(0, prop)
    indexFile(context).writeText(serializePropsJson(list))
    return list
  }

  fun deleteProp(context: Context, propId: String): List<CustomPropTemplate> {
    val existing = listProps(context)
    val removed = existing.firstOrNull { it.id == propId }
    val remaining = existing.filterNot { it.id == propId }
    indexFile(context).writeText(serializePropsJson(remaining))
    if (removed != null) {
      val stillUsed = remaining.any { it.imagePath == removed.imagePath }
      if (!stillUsed) {
        CustomSpriteSheetCache.invalidate(removed.imagePath)
        runCatching { File(removed.imagePath).delete() }
      }
    }
    return remaining
  }

  fun importPropPng(context: Context, uri: Uri, displayName: String? = null): CustomPropTemplate? {
    return runCatching {
      val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
      val isGif = (bytes.size >= 6 &&
        bytes[0] == 'G'.code.toByte() && bytes[1] == 'I'.code.toByte() && bytes[2] == 'F'.code.toByte() &&
        bytes[3] == '8'.code.toByte() && (bytes[4] == '7'.code.toByte() || bytes[4] == '9'.code.toByte()) &&
        bytes[5] == 'a'.code.toByte()) ||
        (runCatching { context.contentResolver.getType(uri) }.getOrNull()?.lowercase()?.contains("gif") == true)

      val id = "prop_${UUID.randomUUID().toString().take(8)}"
      val outFile: File
      if (isGif) {
        outFile = File(imagesDir(context), "$id.gif")
        FileOutputStream(outFile).use { fos -> fos.write(bytes) }
      } else {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        val largest = maxOf(bounds.outWidth, bounds.outHeight)
        while (largest / sample > MAX_PROP_DIM * 2 && sample < 16) sample *= 2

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
        val finalBmp = if (maxDim > MAX_PROP_DIM) {
          val ratio = MAX_PROP_DIM.toFloat() / maxDim.toFloat()
          Bitmap.createScaledBitmap(
            decoded,
            (decoded.width * ratio).toInt().coerceAtLeast(1),
            (decoded.height * ratio).toInt().coerceAtLeast(1),
            true,
          )
        } else decoded

        outFile = File(imagesDir(context), "$id.png")
        FileOutputStream(outFile).use { fos ->
          finalBmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
        }
        if (finalBmp !== decoded) decoded.recycle()
        finalBmp.recycle()
      }

      val cleanName = displayName
        ?.substringAfterLast('/')
        ?.substringBeforeLast('.')
        ?.replace('_', ' ')
        ?.trim()
        ?.take(24)
        ?.ifBlank { null }
        ?: "Custom Prop"

      CustomPropTemplate(
        id = id,
        name = cleanName,
        imagePath = outFile.absolutePath,
        createdAtMs = System.currentTimeMillis(),
      )
    }.getOrNull()
  }

  /** Pure-Kotlin JSON serializer using [StudioJson] so it works cleanly in JVM unit tests. */
  fun serializePropsJson(props: List<CustomPropTemplate>): String = StudioJson.encode(
    mapOf(
      "items" to props.map { p ->
        mapOf(
          "id" to p.id,
          "name" to p.name,
          "imagePath" to p.imagePath,
          "createdAtMs" to p.createdAtMs,
        )
      },
    ),
  )

  fun deserializePropsJson(json: String): List<CustomPropTemplate> {
    if (json.isBlank()) return emptyList()
    val obj = StudioJson.parseObject(json)
    @Suppress("UNCHECKED_CAST")
    val items = (obj["items"] as? List<*>) ?: return emptyList()
    return items.mapNotNull { raw ->
      val m = raw as? Map<*, *> ?: return@mapNotNull null
      val path = (m["imagePath"] as? String).orEmpty()
      if (path.isBlank()) return@mapNotNull null
      CustomPropTemplate(
        id = (m["id"] as? String)?.ifBlank { null } ?: UUID.randomUUID().toString(),
        name = (m["name"] as? String)?.ifBlank { null } ?: "Custom Prop",
        imagePath = path,
        createdAtMs = (m["createdAtMs"] as? Number)?.toLong() ?: System.currentTimeMillis(),
      )
    }
  }
}
