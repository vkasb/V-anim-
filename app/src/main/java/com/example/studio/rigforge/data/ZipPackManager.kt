package com.example.studio.rigforge.data
import android.content.Context
import android.net.Uri
import com.example.studio.rigforge.model.CharacterProject
import com.example.studio.rigforge.model.SceneConfig
import com.example.studio.rigforge.model.VehicleProject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

sealed class ZipResult<out T> {
    data class Success<T>(val data: T, val uncompressedBytes: Long) : ZipResult<T>()
    data class Error(val message: String) : ZipResult<Nothing>()
}

sealed class ImportedPack {
    data class Character(val project: CharacterProject) : ImportedPack()
    data class Vehicle(val vehicle: VehicleProject) : ImportedPack()
}

class ZipPackManager(
    private val context: Context,
    private val assetStore: AssetStore,
) {
    companion object {
        const val MAX_UNCOMPRESSED_BYTES: Long = 40L * 1024L * 1024L // 40 MB strict limit
    }

    fun estimateCharacterPackBytes(project: CharacterProject): Long {
        val manifest = ManifestSerializer.buildCharacterManifestV4(project)
        var total = manifest.manifestJson.toByteArray(Charsets.UTF_8).size.toLong()
        val seenIds = mutableSetOf<String>()
        manifest.assetEntries.forEach { (_, assetId) ->
            // Each entry writes its own copy inside the ZIP so count uncompressed sum of all entries
            total += assetStore.byteSize(assetId)
            seenIds.add(assetId)
        }
        return total
    }

    fun estimateVehiclePackBytes(vehicle: VehicleProject): Long {
        val (json, entries) = ManifestSerializer.buildVehicleConfigJson(vehicle)
        var total = json.toByteArray(Charsets.UTF_8).size.toLong()
        entries.forEach { (_, assetId) -> total += assetStore.byteSize(assetId) }
        return total
    }

    fun estimateScenePackBytes(scene: SceneConfig): Long {
        val json = ManifestSerializer.buildSceneManifestV1(scene)
        return json.toByteArray(Charsets.UTF_8).size.toLong() + assetStore.byteSize(scene.localAssetId)
    }

    fun writeCharacterZip(project: CharacterProject, outputStream: OutputStream): ZipResult<Unit> {
        return try {
            val result = ManifestSerializer.buildCharacterManifestV4(project)
            val manifestBytes = result.manifestJson.toByteArray(Charsets.UTF_8)
            var totalBytes = manifestBytes.size.toLong()

            val payloads = mutableListOf<Pair<String, ByteArray>>()
            for ((entryPath, assetId) in result.assetEntries) {
                val safePath = ManifestSerializer.sanitizeEntryPath(entryPath)
                val bytes = assetStore.readBytes(assetId) ?: continue
                totalBytes += bytes.size.toLong()
                if (totalBytes >= MAX_UNCOMPRESSED_BYTES) {
                    return ZipResult.Error("Uncompressed ZIP exceeds 40 MB limit. Compress or remove large PNGs.")
                }
                payloads.add(safePath to bytes)
            }

            ZipOutputStream(outputStream).use { zos ->
                writeEntry(zos, "manifest.json", manifestBytes)
                val written = mutableSetOf<String>()
                payloads.forEach { (path, bytes) ->
                    if (written.add(path)) {
                        writeEntry(zos, path, bytes)
                    }
                }
            }
            ZipResult.Success(Unit, totalBytes)
        } catch (e: Exception) {
            ZipResult.Error(e.message ?: "Failed to export character ZIP")
        }
    }

    fun writeVehicleZip(vehicle: VehicleProject, outputStream: OutputStream): ZipResult<Unit> {
        return try {
            val (json, entries) = ManifestSerializer.buildVehicleConfigJson(vehicle)
            val jsonBytes = json.toByteArray(Charsets.UTF_8)
            var totalBytes = jsonBytes.size.toLong()

            val payloads = mutableListOf<Pair<String, ByteArray>>()
            for ((entryPath, assetId) in entries) {
                val safePath = ManifestSerializer.sanitizeEntryPath(entryPath)
                val bytes = assetStore.readBytes(assetId) ?: continue
                totalBytes += bytes.size.toLong()
                if (totalBytes >= MAX_UNCOMPRESSED_BYTES) {
                    return ZipResult.Error("Vehicle ZIP exceeds 40 MB limit.")
                }
                payloads.add(safePath to bytes)
            }

            ZipOutputStream(outputStream).use { zos ->
                writeEntry(zos, "vehicle_config.json", jsonBytes)
                payloads.forEach { (path, bytes) -> writeEntry(zos, path, bytes) }
            }
            ZipResult.Success(Unit, totalBytes)
        } catch (e: Exception) {
            ZipResult.Error(e.message ?: "Failed to export vehicle ZIP")
        }
    }

    fun writeSceneZip(scene: SceneConfig, outputStream: OutputStream): ZipResult<Unit> {
        return try {
            val jsonBytes = ManifestSerializer.buildSceneManifestV1(scene).toByteArray(Charsets.UTF_8)
            var totalBytes = jsonBytes.size.toLong()
            val bgBytes = assetStore.readBytes(scene.localAssetId)
            if (bgBytes != null) {
                totalBytes += bgBytes.size.toLong()
            }
            if (totalBytes >= MAX_UNCOMPRESSED_BYTES) {
                return ZipResult.Error("Scene ZIP exceeds 40 MB limit.")
            }
            ZipOutputStream(outputStream).use { zos ->
                writeEntry(zos, "manifest.json", jsonBytes)
                if (bgBytes != null) {
                    writeEntry(zos, "assets/scene_bg.png", bgBytes)
                }
            }
            ZipResult.Success(Unit, totalBytes)
        } catch (e: Exception) {
            ZipResult.Error(e.message ?: "Failed to export scene ZIP")
        }
    }

    fun createShareableCacheFile(fileName: String, writer: (OutputStream) -> ZipResult<Unit>): ZipResult<File> {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val file = File(dir, safeName)
        return FileOutputStream(file).use { fos ->
            when (val res = writer(fos)) {
                is ZipResult.Success -> ZipResult.Success(file, res.uncompressedBytes)
                is ZipResult.Error -> ZipResult.Error(res.message)
            }
        }
    }

    fun importPackFromUri(uri: Uri): ZipResult<ImportedPack> {
        return try {
            val entries = LinkedHashMap<String, ByteArray>()
            var totalBytes = 0L
            context.contentResolver.openInputStream(uri)?.use { raw ->
                ZipInputStream(raw).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null) {
                        if (!entry.isDirectory) {
                            val name = entry.name.replace('\\', '/')
                            if (name.contains("..") || name.startsWith("/")) {
                                return ZipResult.Error("Unsafe ZIP entry blocked: $name")
                            }
                            val baos = ByteArrayOutputStream()
                            val buf = ByteArray(8192)
                            var read = zis.read(buf)
                            while (read != -1) {
                                totalBytes += read
                                if (totalBytes >= MAX_UNCOMPRESSED_BYTES) {
                                    return ZipResult.Error("ZIP exceeds 40 MB uncompressed limit.")
                                }
                                baos.write(buf, 0, read)
                                read = zis.read(buf)
                            }
                            entries[name] = baos.toByteArray()
                        }
                        zis.closeEntry()
                        entry = zis.nextEntry
                    }
                }
            } ?: return ZipResult.Error("Could not open selected ZIP file.")

            val assetIdCache = mutableMapOf<String, String?>()
            val resolver: (String) -> String? = { entryPath ->
                val clean = entryPath.replace('\\', '/').trimStart('/')
                assetIdCache.getOrPut(clean) {
                    val bytes = entries[clean]
                    if (bytes != null) assetStore.importPngBytes(bytes) else null
                }
            }

            val charManifest = entries["manifest.json"]
            val vehicleConfig = entries["vehicle_config.json"]
            when {
                charManifest != null -> {
                    val text = charManifest.toString(Charsets.UTF_8)
                    val project = ManifestSerializer.parseCharacterManifest(text, resolver)
                    ZipResult.Success(ImportedPack.Character(project), totalBytes)
                }
                vehicleConfig != null -> {
                    val text = vehicleConfig.toString(Charsets.UTF_8)
                    val vehicle = ManifestSerializer.parseVehicleConfigJson(text, resolver)
                    ZipResult.Success(ImportedPack.Vehicle(vehicle), totalBytes)
                }
                else -> ZipResult.Error("No root manifest.json or vehicle_config.json found in ZIP.")
            }
        } catch (e: Exception) {
            ZipResult.Error(e.message ?: "Failed to import ZIP pack")
        }
    }

    private fun writeEntry(zos: ZipOutputStream, entryName: String, bytes: ByteArray) {
        val entry = ZipEntry(entryName)
        zos.putNextEntry(entry)
        zos.write(bytes)
        zos.closeEntry()
    }
}
