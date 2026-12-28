package com.example.studio.rigforge.data
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class AssetStore(private val context: Context) {
    private val assetsDir: File = File(context.filesDir, "rig_assets").apply { mkdirs() }
    private val cache = ConcurrentHashMap<String, ImageBitmap>()

    /** Copies/normalizes an imported image URI into an internal transparent PNG and returns its assetId. */
    fun importFromUri(uri: Uri): String? {
        return try {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            importPngBytes(rawBytes)
        } catch (_: Exception) {
            null
        }
    }

    /** Stores image bytes as a valid ARGB_8888 PNG (capped at 2048px max dimension to stay compact). */
    fun importPngBytes(rawBytes: ByteArray): String? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sampleSize = 1
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
            while (maxDim / sampleSize > MAX_DIMENSION) {
                sampleSize *= 2
            }

            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, opts) ?: return null
            val pngBytes = encodePng(decoded)
            decoded.recycle()

            val id = UUID.randomUUID().toString().replace("-", "").take(16)
            val file = fileFor(id)
            FileOutputStream(file).use { it.write(pngBytes) }
            cache.remove(id)
            id
        } catch (_: Exception) {
            null
        }
    }

    fun getFile(assetId: String?): File? {
        if (assetId.isNullOrBlank()) return null
        val file = fileFor(assetId)
        return if (file.exists()) file else null
    }

    fun readBytes(assetId: String?): ByteArray? {
        return try {
            getFile(assetId)?.readBytes()
        } catch (_: Exception) {
            null
        }
    }

    fun byteSize(assetId: String?): Long = getFile(assetId)?.length() ?: 0L

    fun loadImageBitmap(assetId: String?): ImageBitmap? {
        if (assetId.isNullOrBlank()) return null
        cache[assetId]?.let { return it }
        val file = getFile(assetId) ?: return null
        return try {
            val bitmap = BitmapFactory.decodeFile(file.absolutePath) ?: return null
            val imageBitmap = bitmap.asImageBitmap()
            cache[assetId] = imageBitmap
            imageBitmap
        } catch (_: Exception) {
            null
        }
    }

    fun encodePng(bitmap: Bitmap): ByteArray {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        return out.toByteArray()
    }

    private fun fileFor(assetId: String): File {
        val safeId = assetId.replace(Regex("[^a-zA-Z0-9_-]"), "")
        return File(assetsDir, "$safeId.png")
    }

    companion object {
        private const val MAX_DIMENSION = 2048
    }
}
