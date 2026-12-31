package com.example.studio.rigforge.data
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class AssetStore(private val context: Context) {
    private val assetsDir: File = File(context.filesDir, "rig_assets").apply { mkdirs() }
    private val cacheLock = Any()
    private val cache: LruCache<String, ImageBitmap> = object : LruCache<String, ImageBitmap>(computeCacheBudgetBytes()) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            // 4 bytes per ARGB_8888 pixel, minimum 1 byte to keep LruCache happy.
            val bytes = value.width.toLong() * value.height.toLong() * 4L
            return bytes.coerceIn(1L, Int.MAX_VALUE.toLong()).toInt()
        }
    }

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
            synchronized(cacheLock) { cache.remove(id) }
            id
        } catch (_: Exception) {
            null
        }
    }

    /** Saves a drawn ARGB_8888 Bitmap as a compressed PNG asset and returns its assetId. */
    fun saveBitmapAsAsset(bitmap: Bitmap): String? {
        return try {
            val pngBytes = encodePng(bitmap)
            val id = UUID.randomUUID().toString().replace("-", "").take(16)
            val file = fileFor(id)
            FileOutputStream(file).use { it.write(pngBytes) }
            synchronized(cacheLock) { cache.remove(id) }
            id
        } catch (_: Exception) {
            null
        }
    }

    fun overwriteAssetWithBitmap(assetId: String, bitmap: Bitmap): Boolean {
        return try {
            val pngBytes = encodePng(bitmap)
            FileOutputStream(fileFor(assetId)).use { it.write(pngBytes) }
            synchronized(cacheLock) { cache.remove(assetId) }
            true
        } catch (_: Exception) {
            false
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

    fun loadAndroidBitmap(assetId: String?): Bitmap? {
        val file = getFile(assetId) ?: return null
        return try {
            val opts = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        } catch (_: Exception) {
            null
        }
    }

    fun loadImageBitmap(assetId: String?): ImageBitmap? {
        if (assetId.isNullOrBlank()) return null
        synchronized(cacheLock) { cache.get(assetId) }?.let { return it }
        val file = getFile(assetId) ?: return null
        return try {
            val bitmap = BitmapFactory.decodeFile(file.absolutePath) ?: return null
            val imageBitmap = bitmap.asImageBitmap()
            synchronized(cacheLock) { cache.put(assetId, imageBitmap) }
            imageBitmap
        } catch (_: Exception) {
            null
        }
    }

    fun clearMemoryCache() {
        synchronized(cacheLock) { cache.evictAll() }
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

        private fun computeCacheBudgetBytes(): Int {
            val eighthMax = Runtime.getRuntime().maxMemory() / 8L
            return eighthMax.coerceIn(16L * 1024L * 1024L, 64L * 1024L * 1024L).toInt()
        }
    }
}
