package com.example.studio.rigforge.data

import com.example.studio.data.CustomPackManager
import com.example.studio.data.ImportedCustomPackResult
import com.example.studio.model.CustomCharacterTemplate
import com.example.studio.rigforge.model.CharacterProject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipInputStream

/**
 * Direct in-memory bridge between Character Creator (RigForge) and Animator's local character library.
 * Reuses the exact v4 manifest serializer/parser so bones, PNG parts, pivots, offsets, and custom
 * bones round-trip 1:1 with zero ZIP file import/export required.
 */
object RigForgeStudioBridge {

    fun exportProjectToTemplate(
        project: CharacterProject,
        zipPackManager: ZipPackManager,
        characterPartsDir: File,
        sceneImagesDir: File,
        preserveTemplateId: String? = null,
    ): Result<CustomCharacterTemplate> {
        val baos = ByteArrayOutputStream()
        when (val written = zipPackManager.writeCharacterZip(project, baos)) {
            is ZipResult.Error -> return Result.failure(IllegalStateException(written.message))
            is ZipResult.Success -> Unit
        }
        val imported = CustomPackManager.importPackStream(
            input = ByteArrayInputStream(baos.toByteArray()),
            characterPartsDir = characterPartsDir,
            sceneImagesDir = sceneImagesDir,
        )
        return when (imported) {
            is ImportedCustomPackResult.CharacterImported -> {
                val tpl = if (!preserveTemplateId.isNullOrBlank()) {
                    imported.template.copy(id = preserveTemplateId)
                } else {
                    imported.template
                }
                Result.success(tpl)
            }
            is ImportedCustomPackResult.Error ->
                Result.failure(IllegalStateException(imported.message))
            is ImportedCustomPackResult.SceneImported ->
                Result.failure(IllegalStateException("Expected character data, got scene."))
        }
    }

    fun loadTemplateIntoProject(
        template: CustomCharacterTemplate,
        assetStore: AssetStore,
    ): Result<CharacterProject> {
        return runCatching {
            val baos = ByteArrayOutputStream()
            CustomPackManager.exportCharacterZip(template, baos)

            val entries = LinkedHashMap<String, ByteArray>()
            ZipInputStream(ByteArrayInputStream(baos.toByteArray())).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        val safeName = entry.name.replace('\\', '/').trimStart('/')
                        if (!safeName.contains("..")) {
                            entries[safeName] = zis.readBytes()
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }

            val manifestBytes = entries["manifest.json"]
                ?: error("Missing manifest.json in character data.")
            val manifestText = manifestBytes.toString(Charsets.UTF_8)

            val idCache = mutableMapOf<String, String?>()
            val resolver: (String) -> String? = { entryPath ->
                val clean = entryPath.replace('\\', '/').trimStart('/')
                idCache.getOrPut(clean) {
                    entries[clean]?.let { assetStore.importPngBytes(it) }
                }
            }

            val parsed = ManifestSerializer.parseCharacterManifest(manifestText, resolver)
            val unifiedRig = if (parsed.defaultFrontView) parsed.frontView else parsed.sideView
            parsed.copy(
                defaultFrontView = false,
                sideView = unifiedRig,
                frontView = unifiedRig,
            )
        }
    }
}
