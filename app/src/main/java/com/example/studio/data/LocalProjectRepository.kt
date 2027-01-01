package com.example.studio.data

import android.content.Context
import com.example.studio.model.ActionKeyframe
import com.example.studio.model.AspectRatioPreset
import com.example.studio.model.AttachBone
import com.example.studio.model.AudioClipTrack
import com.example.studio.model.BackgroundPreset
import com.example.studio.model.BodyBuild
import com.example.studio.model.BoneId
import com.example.studio.model.CameraKeyframe
import com.example.studio.model.CharacterAction
import com.example.studio.model.CharacterArtStyle
import com.example.studio.model.CharacterOutfit
import com.example.studio.model.CharacterRigStyle
import com.example.studio.model.ClothPattern
import com.example.studio.model.ColorFilterPreset
import com.example.studio.model.CreatureSpecies
import com.example.studio.model.ExpressionKeyframe
import com.example.studio.model.FaceStyle
import com.example.studio.model.FacialExpression
import com.example.studio.model.FootwearStyle
import com.example.studio.model.HairStyle
import com.example.studio.model.HandHeldProp
import com.example.studio.model.InterpolationCurve
import com.example.studio.model.LinkKeyframe
import com.example.studio.model.LiveNatureFx
import com.example.studio.model.LowerActionKeyframe
import com.example.studio.model.LowerBodyAction
import com.example.studio.model.OverlayEffectPreset
import com.example.studio.model.ParticlePreset
import com.example.studio.model.PoseKeyframe
import com.example.studio.model.PropCategory
import com.example.studio.model.RigBodyForm
import com.example.studio.model.SavedImageAsset
import com.example.studio.model.CustomBoneAttachment
import com.example.studio.model.CustomPartAttachment
import com.example.studio.model.SpritePartCrop
import com.example.studio.model.SpriteSlot
import com.example.studio.model.StageElement
import com.example.studio.model.StageElementType
import com.example.studio.model.StickerPreset
import com.example.studio.model.StudioProject
import com.example.studio.model.TransformKeyframe
import com.example.studio.model.TransitionType
import com.example.studio.model.UpperActionKeyframe
import com.example.studio.model.UpperBodyAction
import com.example.studio.model.VoiceEffect
import com.example.studio.model.VolumeKeyframe
import com.example.studio.rig.CharacterPresetCatalog
import java.io.File
import java.util.UUID

data class ProjectSummary(
  val id: String,
  val title: String,
  val updatedAtMs: Long,
  val durationMs: Long,
  val aspectRatio: AspectRatioPreset,
)

/**
 * Pure-Kotlin JSON parser/writer so project persistence works identically on Android devices
 * and in offline JVM unit tests without Android SDK stub dependencies.
 */
object StudioJson {
  fun encode(value: Any?): String = when (value) {
    null -> "null"
    is Boolean, is Number -> value.toString()
    is String -> buildString {
      append('"')
      for (c in value) {
        when (c) {
          '"' -> append("\\\"")
          '\\' -> append("\\\\")
          '\n' -> append("\\n")
          '\r' -> append("\\r")
          '\t' -> append("\\t")
          else -> append(c)
        }
      }
      append('"')
    }
    is Map<*, *> -> value.entries.joinToString(prefix = "{", postfix = "}") { (k, v) ->
      "${encode(k.toString())}:${encode(v)}"
    }
    is Iterable<*> -> value.joinToString(prefix = "[", postfix = "]") { encode(it) }
    else -> encode(value.toString())
  }

  fun parseObject(json: String): Map<String, Any?> {
    val parser = Parser(json)
    @Suppress("UNCHECKED_CAST")
    return (parser.readValue() as? Map<String, Any?>) ?: emptyMap()
  }

  private class Parser(private val s: String) {
    private var i = 0
    private fun skipWs() {
      while (i < s.length && s[i].isWhitespace()) i++
    }

    fun readValue(): Any? {
      skipWs()
      if (i >= s.length) return null
      return when (s[i]) {
        '{' -> readObject()
        '[' -> readArray()
        '"' -> readString()
        't' -> { i = (i + 4).coerceAtMost(s.length); true }
        'f' -> { i = (i + 5).coerceAtMost(s.length); false }
        'n' -> { i = (i + 4).coerceAtMost(s.length); null }
        else -> readNumber()
      }
    }

    private fun readObject(): Map<String, Any?> {
      i++
      val map = LinkedHashMap<String, Any?>()
      skipWs()
      if (i < s.length && s[i] == '}') { i++; return map }
      while (i < s.length) {
        skipWs()
        val key = readString()
        skipWs()
        if (i < s.length && s[i] == ':') i++
        map[key] = readValue()
        skipWs()
        if (i < s.length && s[i] == ',') { i++; continue }
        if (i < s.length && s[i] == '}') { i++; break }
        break
      }
      return map
    }

    private fun readArray(): List<Any?> {
      i++
      val list = ArrayList<Any?>()
      skipWs()
      if (i < s.length && s[i] == ']') { i++; return list }
      while (i < s.length) {
        list.add(readValue())
        skipWs()
        if (i < s.length && s[i] == ',') { i++; continue }
        if (i < s.length && s[i] == ']') { i++; break }
        break
      }
      return list
    }

    private fun readString(): String {
      i++
      val sb = StringBuilder()
      while (i < s.length) {
        val c = s[i++]
        if (c == '"') break
        if (c == '\\' && i < s.length) {
          when (val esc = s[i++]) {
            'n' -> sb.append('\n')
            'r' -> sb.append('\r')
            't' -> sb.append('\t')
            'u' -> {
              if (i + 4 <= s.length) {
                s.substring(i, i + 4).toIntOrNull(16)?.let { sb.append(it.toChar()) }
                i += 4
              }
            }
            else -> sb.append(esc)
          }
        } else {
          sb.append(c)
        }
      }
      return sb.toString()
    }

    private fun readNumber(): Number {
      val start = i
      while (i < s.length && (s[i].isDigit() || s[i] in "-+.eE")) i++
      val token = s.substring(start, i)
      return if (token.contains('.') || token.contains('e') || token.contains('E')) {
        token.toDoubleOrNull() ?: 0.0
      } else {
        token.toLongOrNull() ?: 0L
      }
    }
  }
}

object LocalProjectRepository {

  private const val PROJECTS_DIR = "projects"
  private const val ACTIVE_ID_FILE = "active_project_id.txt"
  private const val SEEDED_FLAG_FILE = "starter_seeded.flag"
  private const val SAVED_IMAGES_DIR = "saved_images"
  private const val SAVED_IMAGES_INDEX = "index.json"

  fun getProjectMediaDir(context: Context, projectId: String): File {
    return File(File(File(context.filesDir, PROJECTS_DIR), projectId), "media").apply { mkdirs() }
  }

  fun listSavedImages(context: Context): List<SavedImageAsset> {
    val dir = File(context.filesDir, SAVED_IMAGES_DIR).apply { mkdirs() }
    val indexFile = File(dir, SAVED_IMAGES_INDEX)
    if (!indexFile.exists()) return emptyList()
    return runCatching {
      val obj = StudioJson.parseObject(indexFile.readText())
      obj.listOfMaps("items").mapNotNull { item ->
        val path = item.str("filePath")
        if (path.isBlank() || !File(path).exists()) return@mapNotNull null
        SavedImageAsset(
          id = item.str("id").ifBlank { UUID.randomUUID().toString() },
          filePath = path,
          label = item.str("label", "Saved Image"),
          addedAtMs = item.lng("addedAtMs", System.currentTimeMillis()),
        )
      }.sortedByDescending { it.addedAtMs }
    }.getOrElse { emptyList() }
  }

  private fun writeSavedImagesIndex(dir: File, items: List<SavedImageAsset>) {
    val encoded = StudioJson.encode(
      mapOf(
        "items" to items.map {
          mapOf("id" to it.id, "filePath" to it.filePath, "label" to it.label, "addedAtMs" to it.addedAtMs)
        },
      ),
    )
    File(dir, SAVED_IMAGES_INDEX).writeText(encoded)
  }

  fun saveImageToLibrary(context: Context, sourceFilePath: String, label: String): SavedImageAsset? {
    val src = File(sourceFilePath)
    if (!src.exists()) return null
    val dir = File(context.filesDir, SAVED_IMAGES_DIR).apply { mkdirs() }
    val existing = listSavedImages(context)
    val id = "img_${UUID.randomUUID().toString().take(8)}"
    val ext = src.extension.ifBlank { "png" }
    val dst = File(dir, "$id.$ext")
    runCatching { src.copyTo(dst, overwrite = true) }.getOrNull() ?: return null
    val asset = SavedImageAsset(
      id = id,
      filePath = dst.absolutePath,
      label = label.ifBlank { "Saved Image" }.take(32),
      addedAtMs = System.currentTimeMillis(),
    )
    writeSavedImagesIndex(dir, listOf(asset) + existing)
    return asset
  }

  fun deleteSavedImage(context: Context, assetId: String) {
    val dir = File(context.filesDir, SAVED_IMAGES_DIR).apply { mkdirs() }
    val current = listSavedImages(context)
    val target = current.firstOrNull { it.id == assetId }
    if (target != null) {
      runCatching { File(target.filePath).delete() }
    }
    writeSavedImagesIndex(dir, current.filterNot { it.id == assetId })
  }

  fun createStarterProject(title: String = "Gaon Chai Story"): StudioProject {
    val kisanStyle = CharacterPresetCatalog.byId("kisan").style
    val mahilaStyle = CharacterPresetCatalog.byId("mahila").style

    val bgId = "el_bg_1"
    val thelaId = "el_thela_1"
    val kisanId = "el_kisan_1"
    val mahilaId = "el_mahila_1"
    val cupId = "el_cup_1"

    return StudioProject(
      id = "proj_${UUID.randomUUID().toString().take(8)}",
      title = title,
      durationMs = 8_000L,
      aspectRatio = AspectRatioPreset.YOUTUBE_16_9,
      updatedAtMs = System.currentTimeMillis(),
      elements = listOf(
        StageElement(
          id = bgId,
          name = "Sadak & Chaupal",
          type = StageElementType.BACKGROUND,
          zOrder = 0,
          startMs = 0L,
          endMs = 8_000L,
          backgroundPreset = BackgroundPreset.GAON_CHAUPAL,
          transformKeyframes = listOf(TransformKeyframe(timeMs = 0L, x = 0.5f, y = 0.5f, scale = 1.0f)),
        ),
        StageElement(
          id = thelaId,
          name = "Thela Pushcart",
          type = StageElementType.PROP_VEHICLE,
          zOrder = 1,
          startMs = 0L,
          endMs = 8_000L,
          propCategory = PropCategory.THELA_CART,
          transformKeyframes = listOf(
            TransformKeyframe(timeMs = 0L, x = 0.24f, y = 0.78f, scale = 1.0f),
            TransformKeyframe(timeMs = 4_000L, x = 0.58f, y = 0.78f, scale = 1.0f, curve = InterpolationCurve.LINEAR),
          ),
        ),
        StageElement(
          id = kisanId,
          name = "Kisan",
          type = StageElementType.CHARACTER,
          zOrder = 2,
          startMs = 0L,
          endMs = 8_000L,
          rigStyle = kisanStyle,
          actionKeyframes = listOf(
            ActionKeyframe(timeMs = 0L, action = CharacterAction.DRIVING_PUSHING),
            ActionKeyframe(timeMs = 4_100L, action = CharacterAction.WAVE),
          ),
          upperActionKeyframes = listOf(
            UpperActionKeyframe(timeMs = 0L, action = UpperBodyAction.PUSH_DRIVE),
            UpperActionKeyframe(timeMs = 4_100L, action = UpperBodyAction.WAVE_HELLO),
          ),
          lowerActionKeyframes = listOf(
            LowerActionKeyframe(timeMs = 0L, action = LowerBodyAction.WALK),
            LowerActionKeyframe(timeMs = 4_100L, action = LowerBodyAction.STAND_STEADY),
          ),
          expressionKeyframes = listOf(
            ExpressionKeyframe(timeMs = 0L, expression = FacialExpression.HAPPY),
          ),
          linkKeyframes = listOf(
            LinkKeyframe(
              timeMs = 0L,
              parentId = thelaId,
              attachBone = AttachBone.VEHICLE_PUSH_HANDS,
            ),
          ),
          transformKeyframes = listOf(
            TransformKeyframe(timeMs = 0L, x = 0.14f, y = 0.78f, scale = 0.96f),
          ),
        ),
        StageElement(
          id = mahilaId,
          name = "Gaon ki Mahila",
          type = StageElementType.CHARACTER,
          zOrder = 3,
          startMs = 0L,
          endMs = 8_000L,
          flipX = true,
          rigStyle = mahilaStyle,
          actionKeyframes = listOf(
            ActionKeyframe(timeMs = 0L, action = CharacterAction.IDLE),
            ActionKeyframe(timeMs = 3_600L, action = CharacterAction.TALKING),
          ),
          expressionKeyframes = listOf(
            ExpressionKeyframe(timeMs = 0L, expression = FacialExpression.IDLE),
            ExpressionKeyframe(timeMs = 3_600L, expression = FacialExpression.HAPPY),
          ),
          transformKeyframes = listOf(
            TransformKeyframe(timeMs = 0L, x = 0.80f, y = 0.78f, scale = 0.96f),
          ),
        ),
        StageElement(
          id = cupId,
          name = "Tea Cup",
          type = StageElementType.PROP_VEHICLE,
          zOrder = 4,
          startMs = 0L,
          endMs = 8_000L,
          propCategory = PropCategory.TEA_CUP,
          linkKeyframes = listOf(
            LinkKeyframe(
              timeMs = 0L,
              parentId = mahilaId,
              attachBone = AttachBone.HAND_R,
              offsetX = 0f,
              offsetY = -0.02f,
              offsetRotationDeg = -80f,
              offsetScale = 0.85f,
            ),
          ),
          transformKeyframes = listOf(
            TransformKeyframe(timeMs = 0L, x = 0.72f, y = 0.62f, scale = 0.85f),
          ),
        ),
      ),
      cameraKeyframes = listOf(
        CameraKeyframe(timeMs = 0L, panX = 0f, panY = 0f, zoom = 1.0f),
        CameraKeyframe(timeMs = 4_200L, panX = -0.03f, panY = -0.02f, zoom = 1.12f, curve = InterpolationCurve.LINEAR),
        CameraKeyframe(timeMs = 7_800L, panX = 0f, panY = 0f, zoom = 1.0f, curve = InterpolationCurve.LINEAR),
      ),
    )
  }

  fun createBlankProject(title: String): StudioProject = StudioProject(
    id = "proj_${UUID.randomUUID().toString().take(8)}",
    title = title.ifBlank { "New Cartoon Scene" },
    durationMs = 8_000L,
    aspectRatio = AspectRatioPreset.YOUTUBE_16_9,
    updatedAtMs = System.currentTimeMillis(),
    elements = listOf(
      StageElement(
        name = "Gaon ka Khet",
        type = StageElementType.BACKGROUND,
        zOrder = 0,
        startMs = 0L,
        endMs = 8_000L,
        backgroundPreset = BackgroundPreset.GAON_KHET,
        transformKeyframes = listOf(TransformKeyframe(timeMs = 0L, x = 0.5f, y = 0.5f, scale = 1.0f)),
      ),
      StageElement(
        name = "Kisan",
        type = StageElementType.CHARACTER,
        zOrder = 1,
        startMs = 0L,
        endMs = 8_000L,
        rigStyle = CharacterPresetCatalog.byId("kisan").style,
        transformKeyframes = listOf(TransformKeyframe(timeMs = 0L, x = 0.50f, y = 0.78f, scale = 0.96f)),
      ),
    ),
  )

  fun createBlankVideoEditorProject(title: String): StudioProject = StudioProject(
    id = "proj_${UUID.randomUUID().toString().take(8)}",
    title = title.ifBlank { "New Video Edit" },
    durationMs = 10_000L,
    aspectRatio = AspectRatioPreset.SHORTS_9_16,
    updatedAtMs = System.currentTimeMillis(),
    elements = emptyList(),
  )

  fun saveProject(context: Context, project: StudioProject) {
    runCatching {
      val root = File(context.filesDir, PROJECTS_DIR).apply { mkdirs() }
      val projDir = File(root, project.id).apply { mkdirs() }
      val stamped = project.copy(updatedAtMs = System.currentTimeMillis())
      val target = File(projDir, "project.json")
      val tmp = File(projDir, "project.json.tmp")
      tmp.writeText(serializeProjectToString(stamped))
      if (!tmp.renameTo(target)) {
        target.writeText(tmp.readText())
        tmp.delete()
      }
      File(root, ACTIVE_ID_FILE).writeText(project.id)
      File(root, SEEDED_FLAG_FILE).writeText("1")
    }
  }

  fun setActiveProjectId(context: Context, projectId: String) {
    val root = File(context.filesDir, PROJECTS_DIR).apply { mkdirs() }
    File(root, ACTIVE_ID_FILE).writeText(projectId)
  }

  fun loadExistingActiveProject(context: Context): StudioProject? {
    val root = File(context.filesDir, PROJECTS_DIR).apply { mkdirs() }
    val activeIdFile = File(root, ACTIVE_ID_FILE)
    val activeId = if (activeIdFile.exists()) activeIdFile.readText().trim() else ""
    if (activeId.isNotBlank()) {
      val jsonFile = File(File(root, activeId), "project.json")
      if (jsonFile.exists()) {
        runCatching { return deserializeProjectFromString(jsonFile.readText()) }
      }
    }
    val firstProj = root.listFiles()?.firstOrNull { it.isDirectory && File(it, "project.json").exists() }
    if (firstProj != null) {
      runCatching { return deserializeProjectFromString(File(firstProj, "project.json").readText()) }
    }
    return null
  }

  fun loadActiveProject(context: Context): StudioProject {
    loadExistingActiveProject(context)?.let { return it }
    val root = File(context.filesDir, PROJECTS_DIR).apply { mkdirs() }
    val seededFile = File(root, SEEDED_FLAG_FILE)
    if (seededFile.exists()) {
      // User explicitly deleted all projects — keep saved list empty until they create one
      return createBlankProject("Untitled Scene")
    }
    val starter = createStarterProject()
    saveProject(context, starter)
    return starter
  }

  fun loadProjectById(context: Context, projectId: String): StudioProject? {
    val jsonFile = File(File(File(context.filesDir, PROJECTS_DIR), projectId), "project.json")
    if (!jsonFile.exists()) return null
    return runCatching { deserializeProjectFromString(jsonFile.readText()) }.getOrNull()
  }

  fun listProjects(context: Context): List<ProjectSummary> {
    val root = File(context.filesDir, PROJECTS_DIR).apply { mkdirs() }
    return root.listFiles()
      ?.filter { it.isDirectory }
      ?.mapNotNull { dir ->
        val f = File(dir, "project.json")
        if (!f.exists()) return@mapNotNull null
        runCatching {
          val p = deserializeProjectFromString(f.readText())
          ProjectSummary(p.id, p.title, p.updatedAtMs, p.durationMs, p.aspectRatio)
        }.getOrNull()
      }
      ?.sortedByDescending { it.updatedAtMs }
      ?: emptyList()
  }

  fun duplicateProject(context: Context, source: StudioProject): StudioProject {
    val newId = "proj_${UUID.randomUUID().toString().take(8)}"
    val copy = source.copy(
      id = newId,
      title = "${source.title} Copy",
      updatedAtMs = System.currentTimeMillis(),
    )
    val srcMedia = getProjectMediaDir(context, source.id)
    val dstMedia = getProjectMediaDir(context, newId)
    srcMedia.listFiles()?.forEach { file ->
      runCatching { file.copyTo(File(dstMedia, file.name), overwrite = true) }
    }
    saveProject(context, copy)
    return copy
  }

  fun deleteProject(context: Context, projectId: String) {
    val root = File(context.filesDir, PROJECTS_DIR).apply { mkdirs() }
    File(root, SEEDED_FLAG_FILE).writeText("1")
    val activeFile = File(root, ACTIVE_ID_FILE)
    if (activeFile.exists() && activeFile.readText().trim() == projectId) {
      activeFile.delete()
    }
    val dir = File(root, projectId)
    if (dir.exists()) dir.deleteRecursively()
  }

  fun serializeProjectToString(p: StudioProject): String {
    val map = mapOf(
      "id" to p.id,
      "title" to p.title,
      "durationMs" to p.durationMs,
      "aspectRatio" to p.aspectRatio.name,
      "colorFilter" to p.colorFilter.name,
      "overlayEffect" to p.overlayEffect.name,
      "overlayIntensity" to p.overlayIntensity,
      "updatedAtMs" to p.updatedAtMs,
      "elements" to p.elements.map { serializeElement(it) },
      "cameraKeyframes" to p.cameraKeyframes.map {
        mapOf(
          "id" to it.id, "timeMs" to it.timeMs, "panX" to it.panX, "panY" to it.panY,
          "zoom" to it.zoom, "rotationDeg" to it.rotationDeg, "shakeIntensity" to it.shakeIntensity,
          "curve" to it.curve.name,
        )
      },
      "audioTracks" to p.audioTracks.map { serializeAudioTrack(it) },
      "timelineGroups" to p.timelineGroups.map { g ->
        mapOf(
          "id" to g.id,
          "name" to g.name,
          "elementIds" to g.elementIds,
          "audioTrackIds" to g.audioTrackIds,
          "collapsed" to g.collapsed,
          "accentColorHex" to g.accentColorHex,
          "createdAtMs" to g.createdAtMs,
        )
      },
      "savedSceneGroups" to p.savedSceneGroups.map { sg ->
        mapOf(
          "id" to sg.id,
          "name" to sg.name,
          "durationMs" to sg.durationMs,
          "accentColorHex" to sg.accentColorHex,
          "createdAtMs" to sg.createdAtMs,
          "elements" to sg.elements.map { serializeElement(it) },
          "audioTracks" to sg.audioTracks.map { serializeAudioTrack(it) },
        )
      },
    )
    return StudioJson.encode(map)
  }

  fun deserializeProjectFromString(json: String): StudioProject {
    val obj = StudioJson.parseObject(json)
    val elementsList = obj.listOfMaps("elements").map { deserializeElement(it) }
    val camList = obj.listOfMaps("cameraKeyframes").map {
      CameraKeyframe(
        id = it.str("id"),
        timeMs = it.lng("timeMs"),
        panX = it.flt("panX", 0f),
        panY = it.flt("panY", 0f),
        zoom = it.flt("zoom", 1f),
        rotationDeg = it.flt("rotationDeg", 0f),
        shakeIntensity = it.flt("shakeIntensity", 0f),
        curve = enumOrDefault(it.str("curve"), InterpolationCurve.LINEAR),
      )
    }.let { it }
    val audioList = obj.listOfMaps("audioTracks").map { deserializeAudioTrack(it) }
    val groupList = obj.listOfMaps("timelineGroups").map { g ->
      com.example.studio.model.TimelineGroup(
        id = g.str("id").ifBlank { java.util.UUID.randomUUID().toString() },
        name = g.str("name", "Scene Group"),
        elementIds = ((g["elementIds"] as? List<*>) ?: emptyList<Any?>()).mapNotNull { it?.toString() },
        audioTrackIds = ((g["audioTrackIds"] as? List<*>) ?: emptyList<Any?>()).mapNotNull { it?.toString() },
        collapsed = g.bool("collapsed", true),
        accentColorHex = g.lng("accentColorHex", 0xFF38BDF8),
        createdAtMs = g.lng("createdAtMs", System.currentTimeMillis()),
      )
    }
    val savedGroupList = obj.listOfMaps("savedSceneGroups").map { sg ->
      com.example.studio.model.SavedSceneGroup(
        id = sg.str("id").ifBlank { java.util.UUID.randomUUID().toString() },
        name = sg.str("name", "Saved Group"),
        durationMs = sg.lng("durationMs", 3_000L),
        accentColorHex = sg.lng("accentColorHex", 0xFF38BDF8),
        createdAtMs = sg.lng("createdAtMs", System.currentTimeMillis()),
        elements = sg.listOfMaps("elements").map { deserializeElement(it) },
        audioTracks = sg.listOfMaps("audioTracks").map { deserializeAudioTrack(it) },
      )
    }

    return StudioProject(
      id = obj.str("id", "proj_1"),
      title = obj.str("title", "Untitled Scene"),
      durationMs = obj.lng("durationMs", 8000L),
      aspectRatio = enumOrDefault(obj.str("aspectRatio"), AspectRatioPreset.YOUTUBE_16_9),
      colorFilter = enumOrDefault(obj.str("colorFilter"), ColorFilterPreset.NORMAL),
      overlayEffect = enumOrDefault(obj.str("overlayEffect"), OverlayEffectPreset.NONE),
      overlayIntensity = obj.flt("overlayIntensity", 0.65f),
      updatedAtMs = obj.lng("updatedAtMs", System.currentTimeMillis()),
      elements = elementsList,
      cameraKeyframes = camList,
      audioTracks = audioList,
      timelineGroups = groupList,
      savedSceneGroups = savedGroupList,
    )
  }

  private fun serializeElement(e: StageElement): Map<String, Any?> = mapOf(
    "id" to e.id,
    "name" to e.name,
    "type" to e.type.name,
    "zOrder" to e.zOrder,
    "timelineLane" to e.timelineLane,
    "boneZOffsets" to e.boneZOffsets.entries.associate { it.key.name to it.value },
    "boneXOffsets" to e.boneXOffsets.entries.associate { it.key.name to it.value },
    "boneYOffsets" to e.boneYOffsets.entries.associate { it.key.name to it.value },
    "startMs" to e.startMs,
    "endMs" to e.endMs,
    "sourceStartMs" to e.sourceStartMs,
    "speed" to e.speed,
    "visible" to e.visible,
    "locked" to e.locked,
    "flipX" to e.flipX,
    "flipY" to e.flipY,
    "autoBlink" to e.autoBlink,
    "rigStyle" to mapOf(
      "presetId" to e.rigStyle.presetId,
      "skinColorHex" to e.rigStyle.skinColorHex,
      "shirtColorHex" to e.rigStyle.shirtColorHex,
      "pantsColorHex" to e.rigStyle.pantsColorHex,
      "hairColorHex" to e.rigStyle.hairColorHex,
      "accentColorHex" to e.rigStyle.accentColorHex,
      "shoeColorHex" to e.rigStyle.shoeColorHex,
      "hairStyle" to e.rigStyle.hairStyle.name,
      "outfit" to e.rigStyle.outfit.name,
      "bodyBuild" to e.rigStyle.bodyBuild.name,
      "footwearStyle" to e.rigStyle.footwearStyle.name,
      "hasGlasses" to e.rigStyle.hasGlasses,
      "hasMoustache" to e.rigStyle.hasMoustache,
      "hasBeard" to e.rigStyle.hasBeard,
      "hasBindi" to e.rigStyle.hasBindi,
      "hasTilak" to e.rigStyle.hasTilak,
      "hasHalo" to e.rigStyle.hasHalo,
      "hasSunglasses" to e.rigStyle.hasSunglasses,
      "hasNeckChain" to e.rigStyle.hasNeckChain,
      "hasCheckPattern" to e.rigStyle.hasCheckPattern,
      "clothPattern" to e.rigStyle.clothPattern.name,
      "hasDressRibbon" to e.rigStyle.hasDressRibbon,
      "hasCheekBlush" to e.rigStyle.hasCheekBlush,
      "hasWrinkles" to e.rigStyle.hasWrinkles,
      "hasWalkingStick" to e.rigStyle.hasWalkingStick,
      "hasGamcha" to e.rigStyle.hasGamcha,
      "heightFactor" to e.rigStyle.heightFactor,
      "widthFactor" to e.rigStyle.widthFactor,
      "bodyForm" to e.rigStyle.bodyForm.name,
      "creatureSpecies" to e.rigStyle.creatureSpecies.name,
      "customSpriteSheetPath" to (e.rigStyle.customSpriteSheetPath ?: ""),
      "customPngAsSingleBody" to e.rigStyle.customPngAsSingleBody,
      "handProp" to e.rigStyle.handProp.name,
      "isFrontView" to e.rigStyle.isFrontView,
      "artStyle" to e.rigStyle.artStyle.name,
      "faceStyle" to e.rigStyle.faceStyle.name,
      "showOutline" to e.rigStyle.showOutline,
      "garmentCut" to e.rigStyle.garmentCut.name,
      "garmentCutDepth" to e.rigStyle.garmentCutDepth,
      "customSpriteCrops" to e.rigStyle.customSpriteCrops.map { c ->
        mapOf(
          "slot" to c.slot.name,
          "xNorm" to c.xNorm,
          "yNorm" to c.yNorm,
          "wNorm" to c.wNorm,
          "hNorm" to c.hNorm,
          "pivotX" to c.pivotX,
          "pivotY" to c.pivotY,
        )
      },
      "customCharacterId" to (e.rigStyle.customCharacterId ?: ""),
      "customHideUnassignedBase" to e.rigStyle.customHideUnassignedBase,
      "customParts" to e.rigStyle.customParts.map { p ->
        mapOf(
          "slot" to p.slot.name,
          "imagePath" to (p.imagePath ?: ""),
          "useVectorFallback" to p.useVectorFallback,
          "visible" to p.visible,
          "scale" to p.scale,
          "rotationDeg" to p.rotationDeg,
          "offsetXNorm" to p.offsetXNorm,
          "offsetYNorm" to p.offsetYNorm,
          "pivotX" to p.pivotX,
          "pivotY" to p.pivotY,
          "flipH" to p.flipH,
          "layerOffset" to p.layerOffset,
        )
      },
      "customBoneXOffsets" to e.rigStyle.customBoneXOffsets.entries.associate { it.key.name to it.value },
      "customBoneYOffsets" to e.rigStyle.customBoneYOffsets.entries.associate { it.key.name to it.value },
      "customBoneScales" to e.rigStyle.customBoneScales.entries.associate { it.key.name to it.value },
      "customBoneRotations" to e.rigStyle.customBoneRotations.entries.associate { it.key.name to it.value },
      "customExtraBoneXOffsets" to e.rigStyle.customExtraBoneXOffsets,
      "customExtraBoneYOffsets" to e.rigStyle.customExtraBoneYOffsets,
      "customExtraBoneScales" to e.rigStyle.customExtraBoneScales,
      "customExtraBoneRotations" to e.rigStyle.customExtraBoneRotations,
      "useCreatorExactRig" to e.rigStyle.useCreatorExactRig,
      "customBones" to e.rigStyle.customBones.map { b ->
        mapOf(
          "id" to b.id,
          "name" to b.name,
          "parentBone" to b.parentBone.name,
          "parentCustomBoneId" to (b.parentCustomBoneId ?: ""),
          "attachToParentEnd" to b.attachToParentEnd,
          "offsetXNorm" to b.offsetXNorm,
          "offsetYNorm" to b.offsetYNorm,
          "lengthNorm" to b.lengthNorm,
          "angleDeg" to b.angleDeg,
          "imagePath" to (b.imagePath ?: ""),
          "scale" to b.scale,
          "pivotX" to b.pivotX,
          "pivotY" to b.pivotY,
          "flipH" to b.flipH,
          "layerOffset" to b.layerOffset,
          "visible" to b.visible,
          "swayAmountDeg" to b.swayAmountDeg,
          "swaySpeed" to b.swaySpeed,
        )
      },
      "customRig" to e.rigStyle.customRig?.let { cr ->
        mapOf(
          "mode" to cr.mode.name,
          "fullBodyImagePath" to (cr.fullBodyImagePath ?: ""),
          "meshCols" to cr.meshCols,
          "meshRows" to cr.meshRows,
          "bones" to cr.bones.map { n ->
            mapOf(
              "id" to n.id,
              "name" to n.name,
              "parentId" to (n.parentId ?: ""),
              "startXNorm" to n.startXNorm,
              "startYNorm" to n.startYNorm,
              "endXNorm" to n.endXNorm,
              "endYNorm" to n.endYNorm,
              "influenceNorm" to n.influenceNorm,
              "partImagePath" to (n.partImagePath ?: ""),
              "partScale" to n.partScale,
              "partRotationDeg" to n.partRotationDeg,
              "partOffsetXNorm" to n.partOffsetXNorm,
              "partOffsetYNorm" to n.partOffsetYNorm,
              "partPivotX" to n.partPivotX,
              "partPivotY" to n.partPivotY,
              "partFlipH" to n.partFlipH,
              "layerOrder" to n.layerOrder,
              "visible" to n.visible,
              "pngAnchorXNorm" to n.pngAnchorXNorm,
              "pngAnchorYNorm" to n.pngAnchorYNorm,
              "pngBaseAngleDeg" to n.pngBaseAngleDeg,
              "standardRole" to (n.standardRole?.name ?: ""),
              "connectedToParent" to n.connectedToParent,
              "swayAmountDeg" to n.swayAmountDeg,
              "swaySpeed" to n.swaySpeed,
            )
          },
        )
      },
    ),
    "propCategory" to e.propCategory.name,
    "backgroundPreset" to e.backgroundPreset.name,
    "particlePreset" to e.particlePreset.name,
    "particleIntensity" to e.particleIntensity,
    "liveNatureFx" to e.liveNatureFx.name,
    "fxIntensity" to e.fxIntensity,
    "stickerPreset" to e.stickerPreset.name,
    "inTransition" to e.inTransition.name,
    "outTransition" to e.outTransition.name,
    "transitionDurationMs" to e.transitionDurationMs,
    "mediaPath" to (e.mediaPath ?: ""),
    "textContent" to e.textContent,
    "textColorHex" to e.textColorHex,
    "textBgHex" to e.textBgHex,
    "textOutlineHex" to e.textOutlineHex,
    "textSizeSp" to e.textSizeSp,
    "autoWheelSpinSpeed" to e.autoWheelSpinSpeed,
    "isFrontView" to e.isFrontView,
    "colorTintHex" to e.colorTintHex,
    "customVehicleId" to (e.customVehicleId ?: ""),
    "groupId" to (e.groupId ?: ""),
    "transformKeyframes" to e.transformKeyframes.map {
      mapOf(
        "id" to it.id, "timeMs" to it.timeMs, "x" to it.x, "y" to it.y,
        "scale" to it.scale, "rotationDeg" to it.rotationDeg, "opacity" to it.opacity,
        "curve" to it.curve.name,
        "flipX" to it.flipX,
      )
    },
    "actionKeyframes" to e.actionKeyframes.map {
      mapOf("id" to it.id, "timeMs" to it.timeMs, "action" to it.action.name, "phaseOffsetMs" to it.phaseOffsetMs)
    },
    "upperActionKeyframes" to e.upperActionKeyframes.map {
      mapOf("id" to it.id, "timeMs" to it.timeMs, "action" to it.action.name, "phaseOffsetMs" to it.phaseOffsetMs)
    },
    "lowerActionKeyframes" to e.lowerActionKeyframes.map {
      mapOf("id" to it.id, "timeMs" to it.timeMs, "action" to it.action.name, "phaseOffsetMs" to it.phaseOffsetMs)
    },
    "expressionKeyframes" to e.expressionKeyframes.map {
      mapOf("id" to it.id, "timeMs" to it.timeMs, "expression" to it.expression.name)
    },
    "poseKeyframes" to e.poseKeyframes.map { k ->
      mapOf(
        "id" to k.id, "timeMs" to k.timeMs, "hipOffsetX" to k.hipOffsetX,
        "hipOffsetY" to k.hipOffsetY, "curve" to k.curve.name,
        "boneAngles" to k.boneAngles.entries.associate { it.key.name to it.value },
      )
    },
    "linkKeyframes" to e.linkKeyframes.map { k ->
      mapOf(
        "id" to k.id, "timeMs" to k.timeMs, "parentId" to (k.parentId ?: ""),
        "attachBone" to k.attachBone.name, "offsetX" to k.offsetX, "offsetY" to k.offsetY,
        "offsetRotationDeg" to k.offsetRotationDeg, "offsetScale" to k.offsetScale,
      )
    },
  )

  private fun deserializeElement(o: Map<String, Any?>): StageElement {
    @Suppress("UNCHECKED_CAST")
    val rs = o["rigStyle"] as? Map<String, Any?>
    val rigStyle = if (rs != null) {
      val crops = rs.listOfMaps("customSpriteCrops").mapNotNull { c ->
        val slot = runCatching { SpriteSlot.valueOf(c.str("slot")) }.getOrNull() ?: return@mapNotNull null
        SpritePartCrop(
          slot = slot,
          xNorm = c.flt("xNorm", 0f),
          yNorm = c.flt("yNorm", 0f),
          wNorm = c.flt("wNorm", 0.25f),
          hNorm = c.flt("hNorm", 0.25f),
          pivotX = c.flt("pivotX", 0.5f),
          pivotY = c.flt("pivotY", 0.15f),
        )
      }
      CharacterRigStyle(
        presetId = rs.str("presetId", "kisan"),
        skinColorHex = rs.lng("skinColorHex", 0xFFE2AB83),
        shirtColorHex = rs.lng("shirtColorHex", 0xFFF8FAFC),
        pantsColorHex = rs.lng("pantsColorHex", 0xFFE2E8F0),
        hairColorHex = rs.lng("hairColorHex", 0xFF1C1917),
        accentColorHex = rs.lng("accentColorHex", 0xFFDC2626),
        shoeColorHex = rs.lng("shoeColorHex", 0xFF1E293B),
        hairStyle = when (val hs = rs.str("hairStyle")) {
          "CHEF_HAT" -> HairStyle.GANDHI_CAP
          "WIZARD_HAT" -> HairStyle.TURBAN_PAGRI
          "DACOIT_BANDANA" -> HairStyle.REAL_GAMCHA_SAFA
          else -> enumOrDefault(hs, HairStyle.SIDE_PART)
        },
        outfit = enumOrDefault(rs.str("outfit"), CharacterOutfit.CASUAL),
        bodyBuild = enumOrDefault(rs.str("bodyBuild"), BodyBuild.STANDARD),
        footwearStyle = enumOrDefault(rs.str("footwearStyle"), FootwearStyle.SHOES),
        hasGlasses = rs.bool("hasGlasses", false),
        hasMoustache = rs.bool("hasMoustache", false),
        hasBeard = rs.bool("hasBeard", false),
        hasBindi = rs.bool("hasBindi", false),
        hasTilak = rs.bool("hasTilak", false),
        hasHalo = rs.bool("hasHalo", false),
        hasSunglasses = rs.bool("hasSunglasses", false),
        hasNeckChain = rs.bool("hasNeckChain", false),
        hasCheckPattern = rs.bool("hasCheckPattern", false),
        clothPattern = enumOrDefault(
          rs.str("clothPattern"),
          if (rs.bool("hasCheckPattern", false)) ClothPattern.CLASSIC_CHECK else ClothPattern.NONE,
        ),
        hasDressRibbon = rs.bool("hasDressRibbon", false),
        hasCheekBlush = rs.bool("hasCheekBlush", true),
        hasWrinkles = rs.bool("hasWrinkles", false),
        hasWalkingStick = rs.bool("hasWalkingStick", false),
        hasGamcha = rs.bool("hasGamcha", false),
        heightFactor = rs.flt("heightFactor", 1.0f),
        widthFactor = rs.flt("widthFactor", 1.0f),
        bodyForm = enumOrDefault(rs.str("bodyForm"), RigBodyForm.HUMAN),
        creatureSpecies = enumOrDefault(rs.str("creatureSpecies"), CreatureSpecies.NONE),
        customSpriteSheetPath = rs.str("customSpriteSheetPath").takeIf { it.isNotBlank() },
        customPngAsSingleBody = rs.bool("customPngAsSingleBody", false),
        customSpriteCrops = crops,
        customCharacterId = rs.str("customCharacterId").takeIf { it.isNotBlank() },
        customHideUnassignedBase = rs.bool("customHideUnassignedBase", false),
        customParts = rs.listOfMaps("customParts").mapNotNull { p ->
          val slot = runCatching { SpriteSlot.valueOf(p.str("slot")) }.getOrNull() ?: return@mapNotNull null
          val (defPx, defPy) = slot.defaultPivot()
          CustomPartAttachment(
            slot = slot,
            imagePath = p.str("imagePath").takeIf { it.isNotBlank() },
            useVectorFallback = p.bool("useVectorFallback", true),
            visible = p.bool("visible", true),
            scale = p.flt("scale", 1.0f),
            rotationDeg = p.flt("rotationDeg", 0f),
            offsetXNorm = p.flt("offsetXNorm", 0f),
            offsetYNorm = p.flt("offsetYNorm", 0f),
            pivotX = p.flt("pivotX", defPx),
            pivotY = p.flt("pivotY", defPy),
            flipH = p.bool("flipH", false),
            layerOffset = p.lng("layerOffset", 0L).toInt(),
          )
        },
        customBoneXOffsets = ((rs["customBoneXOffsets"] as? Map<*, *>) ?: emptyMap<Any?, Any?>())
          .entries.mapNotNull { (k, v) ->
            val bone = runCatching { BoneId.valueOf(k.toString()) }.getOrNull() ?: return@mapNotNull null
            bone to ((v as? Number)?.toFloat() ?: 0f)
          }.toMap(),
        customBoneYOffsets = ((rs["customBoneYOffsets"] as? Map<*, *>) ?: emptyMap<Any?, Any?>())
          .entries.mapNotNull { (k, v) ->
            val bone = runCatching { BoneId.valueOf(k.toString()) }.getOrNull() ?: return@mapNotNull null
            bone to ((v as? Number)?.toFloat() ?: 0f)
          }.toMap(),
        customBoneScales = ((rs["customBoneScales"] as? Map<*, *>) ?: emptyMap<Any?, Any?>())
          .entries.mapNotNull { (k, v) ->
            val bone = runCatching { BoneId.valueOf(k.toString()) }.getOrNull() ?: return@mapNotNull null
            bone to ((v as? Number)?.toFloat() ?: 1f)
          }.toMap(),
        customBoneRotations = ((rs["customBoneRotations"] as? Map<*, *>) ?: emptyMap<Any?, Any?>())
          .entries.mapNotNull { (k, v) ->
            val bone = runCatching { BoneId.valueOf(k.toString()) }.getOrNull() ?: return@mapNotNull null
            bone to ((v as? Number)?.toFloat() ?: 0f)
          }.toMap(),
        customExtraBoneXOffsets = ((rs["customExtraBoneXOffsets"] as? Map<*, *>) ?: emptyMap<Any?, Any?>())
          .entries.mapNotNull { (k, v) -> k.toString() to ((v as? Number)?.toFloat() ?: 0f) }.toMap(),
        customExtraBoneYOffsets = ((rs["customExtraBoneYOffsets"] as? Map<*, *>) ?: emptyMap<Any?, Any?>())
          .entries.mapNotNull { (k, v) -> k.toString() to ((v as? Number)?.toFloat() ?: 0f) }.toMap(),
        customExtraBoneScales = ((rs["customExtraBoneScales"] as? Map<*, *>) ?: emptyMap<Any?, Any?>())
          .entries.mapNotNull { (k, v) -> k.toString() to ((v as? Number)?.toFloat() ?: 1f) }.toMap(),
        customExtraBoneRotations = ((rs["customExtraBoneRotations"] as? Map<*, *>) ?: emptyMap<Any?, Any?>())
          .entries.mapNotNull { (k, v) -> k.toString() to ((v as? Number)?.toFloat() ?: 0f) }.toMap(),
        useCreatorExactRig = rs["useCreatorExactRig"] as? Boolean ?: false,
        customBones = rs.listOfMaps("customBones").mapNotNull { b ->
          val parent = enumOrDefault(b.str("parentBone"), BoneId.TORSO)
          CustomBoneAttachment(
            id = b.str("id").ifBlank { java.util.UUID.randomUUID().toString() },
            name = b.str("name", "Custom Bone"),
            parentBone = parent,
            parentCustomBoneId = b.str("parentCustomBoneId").takeIf { it.isNotBlank() },
            attachToParentEnd = b.bool("attachToParentEnd", false),
            offsetXNorm = b.flt("offsetXNorm", 0f),
            offsetYNorm = b.flt("offsetYNorm", 0f),
            lengthNorm = b.flt("lengthNorm", 0.14f),
            angleDeg = b.flt("angleDeg", 0f),
            imagePath = b.str("imagePath").takeIf { it.isNotBlank() },
            scale = b.flt("scale", 1.0f),
            pivotX = b.flt("pivotX", 0.5f),
            pivotY = b.flt("pivotY", 0.1f),
            flipH = b.bool("flipH", false),
            layerOffset = b.lng("layerOffset", 1L).toInt(),
            visible = b.bool("visible", true),
            swayAmountDeg = b.flt("swayAmountDeg", 0f),
            swaySpeed = b.flt("swaySpeed", 1.0f),
          )
        },
        customRig = (rs["customRig"] as? Map<*, *>)?.let { crRaw ->
          @Suppress("UNCHECKED_CAST")
          val cr = crRaw as Map<String, Any?>
          val mode = enumOrDefault(cr.str("mode"), com.example.studio.model.CustomRigMode.FULL_BODY)
          val bones = cr.listOfMaps("bones").map { n ->
            val roleStr = n.str("standardRole")
            com.example.studio.model.RigBoneNode(
              id = n.str("id").ifBlank { java.util.UUID.randomUUID().toString() },
              name = n.str("name", "Bone"),
              parentId = n.str("parentId").takeIf { it.isNotBlank() },
              startXNorm = n.flt("startXNorm", 0.5f),
              startYNorm = n.flt("startYNorm", 0.5f),
              endXNorm = n.flt("endXNorm", 0.5f),
              endYNorm = n.flt("endYNorm", 0.36f),
              influenceNorm = n.flt("influenceNorm", 0.22f),
              partImagePath = n.str("partImagePath").takeIf { it.isNotBlank() },
              partScale = n.flt("partScale", 1.0f),
              partRotationDeg = n.flt("partRotationDeg", 0f),
              partOffsetXNorm = n.flt("partOffsetXNorm", 0f),
              partOffsetYNorm = n.flt("partOffsetYNorm", 0f),
              partPivotX = n.flt("partPivotX", 0.5f),
              partPivotY = n.flt("partPivotY", 0.12f),
              partFlipH = n.bool("partFlipH", false),
              layerOrder = n.lng("layerOrder", 0L).toInt(),
              visible = n.bool("visible", true),
              pngAnchorXNorm = n["pngAnchorXNorm"]?.let { (it as? Number)?.toFloat() },
              pngAnchorYNorm = n["pngAnchorYNorm"]?.let { (it as? Number)?.toFloat() },
              pngBaseAngleDeg = n["pngBaseAngleDeg"]?.let { (it as? Number)?.toFloat() },
              standardRole = if (roleStr.isBlank()) null else runCatching { BoneId.valueOf(roleStr) }.getOrNull(),
              connectedToParent = n.bool("connectedToParent", false),
              swayAmountDeg = n.flt("swayAmountDeg", 0f),
              swaySpeed = n.flt("swaySpeed", 1.0f),
            )
          }
          com.example.studio.model.CustomRigDefinition(
            mode = mode,
            fullBodyImagePath = cr.str("fullBodyImagePath").takeIf { it.isNotBlank() },
            meshCols = cr.lng("meshCols", 14L).toInt().coerceIn(6, 24),
            meshRows = cr.lng("meshRows", 18L).toInt().coerceIn(8, 28),
            bones = bones,
          )
        },
        handProp = enumOrDefault(
          rs.str("handProp"),
          if (rs.bool("hasWalkingStick", false)) HandHeldProp.WALKING_STICK else HandHeldProp.NONE,
        ),
        isFrontView = rs.bool("isFrontView", false),
        artStyle = enumOrDefault(rs.str("artStyle"), CharacterArtStyle.COMIC_CLASSIC),
        faceStyle = enumOrDefault(rs.str("faceStyle"), FaceStyle.DEFAULT_CARTOON),
        showOutline = rs.bool("showOutline", true),
        garmentCut = enumOrDefault(rs.str("garmentCut"), com.example.studio.model.GarmentCutStyle.SIDE_SLIT),
        garmentCutDepth = rs.flt("garmentCutDepth", 0.28f).coerceIn(0.05f, 0.70f),
      )
    } else CharacterRigStyle()

    val tfs = o.listOfMaps("transformKeyframes").map {
      TransformKeyframe(
        id = it.str("id"),
        timeMs = it.lng("timeMs"),
        x = it.flt("x", 0.5f),
        y = it.flt("y", 0.68f),
        scale = it.flt("scale", 1.0f),
        rotationDeg = it.flt("rotationDeg", 0f),
        opacity = it.flt("opacity", 1.0f),
        curve = enumOrDefault(it.str("curve"), InterpolationCurve.LINEAR),
        flipX = it["flipX"] as? Boolean,
      )
    }
    val acts = o.listOfMaps("actionKeyframes").map {
      ActionKeyframe(
        id = it.str("id"),
        timeMs = it.lng("timeMs"),
        action = enumOrDefault(it.str("action"), CharacterAction.IDLE),
        phaseOffsetMs = it.lng("phaseOffsetMs", 0L),
      )
    }
    val uActs = o.listOfMaps("upperActionKeyframes").map {
      UpperActionKeyframe(
        id = it.str("id"),
        timeMs = it.lng("timeMs"),
        action = enumOrDefault(it.str("action"), UpperBodyAction.INHERIT_FULL),
        phaseOffsetMs = it.lng("phaseOffsetMs", 0L),
      )
    }
    val lActs = o.listOfMaps("lowerActionKeyframes").map {
      LowerActionKeyframe(
        id = it.str("id"),
        timeMs = it.lng("timeMs"),
        action = enumOrDefault(it.str("action"), LowerBodyAction.INHERIT_FULL),
        phaseOffsetMs = it.lng("phaseOffsetMs", 0L),
      )
    }
    val exps = o.listOfMaps("expressionKeyframes").map {
      ExpressionKeyframe(
        id = it.str("id"),
        timeMs = it.lng("timeMs"),
        expression = enumOrDefault(it.str("expression"), FacialExpression.IDLE),
      )
    }
    val poses = o.listOfMaps("poseKeyframes").map { k ->
      @Suppress("UNCHECKED_CAST")
      val bObj = (k["boneAngles"] as? Map<String, Any?>) ?: emptyMap()
      val boneMap = bObj.entries.mapNotNull { (key, valAny) ->
        runCatching { BoneId.valueOf(key) }.getOrNull()?.let { it to ((valAny as? Number)?.toFloat() ?: 0f) }
      }.toMap()
      PoseKeyframe(
        id = k.str("id"),
        timeMs = k.lng("timeMs"),
        boneAngles = boneMap,
        hipOffsetX = k.flt("hipOffsetX", 0f),
        hipOffsetY = k.flt("hipOffsetY", 0f),
        curve = enumOrDefault(k.str("curve"), InterpolationCurve.LINEAR),
      )
    }
    val links = o.listOfMaps("linkKeyframes").map { k ->
      LinkKeyframe(
        id = k.str("id"),
        timeMs = k.lng("timeMs"),
        parentId = k.str("parentId").takeIf { it.isNotBlank() },
        attachBone = enumOrDefault(k.str("attachBone"), AttachBone.NONE),
        offsetX = k.flt("offsetX", 0f),
        offsetY = k.flt("offsetY", 0f),
        offsetRotationDeg = k.flt("offsetRotationDeg", 0f),
        offsetScale = k.flt("offsetScale", 1f),
      )
    }
    @Suppress("UNCHECKED_CAST")
    val bzObj = (o["boneZOffsets"] as? Map<String, Any?>) ?: emptyMap()
    val boneZMap = bzObj.entries.mapNotNull { (key, valAny) ->
      runCatching { BoneId.valueOf(key) }.getOrNull()?.let { it to ((valAny as? Number)?.toInt() ?: 0) }
    }.toMap()
    @Suppress("UNCHECKED_CAST")
    val bxObj = (o["boneXOffsets"] as? Map<String, Any?>) ?: emptyMap()
    val boneXMap = bxObj.entries.mapNotNull { (key, valAny) ->
      runCatching { BoneId.valueOf(key) }.getOrNull()?.let { it to ((valAny as? Number)?.toFloat() ?: 0f) }
    }.toMap()
    @Suppress("UNCHECKED_CAST")
    val byObj = (o["boneYOffsets"] as? Map<String, Any?>) ?: emptyMap()
    val boneYMap = byObj.entries.mapNotNull { (key, valAny) ->
      runCatching { BoneId.valueOf(key) }.getOrNull()?.let { it to ((valAny as? Number)?.toFloat() ?: 0f) }
    }.toMap()

    val elType = enumOrDefault(o.str("type"), StageElementType.CHARACTER)
    return StageElement(
      id = o.str("id"),
      name = o.str("name", "Layer"),
      type = elType,
      zOrder = o.lng("zOrder", 0L).toInt(),
      timelineLane = o.lng("timelineLane", -1L).toInt(),
      boneZOffsets = boneZMap,
      boneXOffsets = boneXMap,
      boneYOffsets = boneYMap,
      startMs = o.lng("startMs", 0L),
      endMs = o.lng("endMs", 8000L),
      sourceStartMs = o.lng("sourceStartMs", 0L),
      speed = o.flt("speed", 1.0f),
      visible = o.bool("visible", true),
      locked = o.bool("locked", false),
      flipX = o.bool("flipX", false),
      flipY = o.bool("flipY", false),
      autoBlink = o.bool("autoBlink", true),
      rigStyle = rigStyle,
      propCategory = enumOrDefault(o.str("propCategory"), PropCategory.TEA_CUP),
      backgroundPreset = enumOrDefault(o.str("backgroundPreset"), BackgroundPreset.GAON_CHAUPAL),
      particlePreset = enumOrDefault(o.str("particlePreset"), ParticlePreset.RAIN),
      particleIntensity = o.flt("particleIntensity", 0.7f),
      liveNatureFx = enumOrDefault(o.str("liveNatureFx"), LiveNatureFx.FIRE_FLAME),
      fxIntensity = o.flt("fxIntensity", 0.85f),
      stickerPreset = enumOrDefault(o.str("stickerPreset"), StickerPreset.SPEECH_BUBBLE),
      inTransition = enumOrDefault(o.str("inTransition"), TransitionType.NONE),
      outTransition = enumOrDefault(o.str("outTransition"), TransitionType.NONE),
      transitionDurationMs = o.lng("transitionDurationMs", 500L),
      mediaPath = o.str("mediaPath").takeIf { it.isNotBlank() },
      textContent = o.str("textContent", ""),
      textColorHex = o.lng("textColorHex", 0xFFFFFFFF),
      textBgHex = o.lng("textBgHex", 0xAA0F172A),
      textOutlineHex = o.lng("textOutlineHex", 0xFF0F172A),
      textSizeSp = o.flt("textSizeSp", 24f),
      autoWheelSpinSpeed = o.flt("autoWheelSpinSpeed", 0f),
      isFrontView = o.bool("isFrontView", false),
      colorTintHex = o.lng("colorTintHex", 0L),
      customVehicleId = o.str("customVehicleId").takeIf { it.isNotBlank() },
      groupId = o.str("groupId").takeIf { it.isNotBlank() },
      transformKeyframes = tfs,
      actionKeyframes = acts,
      upperActionKeyframes = uActs,
      lowerActionKeyframes = lActs,
      expressionKeyframes = exps,
      poseKeyframes = poses,
      linkKeyframes = links,
    )
  }

  private fun serializeAudioTrack(a: AudioClipTrack): Map<String, Any?> = mapOf(
    "id" to a.id, "name" to a.name, "filePath" to a.filePath,
    "rawFilePath" to a.rawFilePath,
    "voiceEffect" to a.voiceEffect.name,
    "pitchSemitones" to a.pitchSemitones,
    "dspSpeedApplied" to a.dspSpeedApplied,
    "boundCharacterId" to (a.boundCharacterId ?: ""),
    "timelineLane" to a.timelineLane,
    "startMs" to a.startMs, "durationMs" to a.durationMs,
    "trimStartMs" to a.trimStartMs, "trimEndMs" to a.trimEndMs,
    "speed" to a.speed, "volume" to a.volume, "muted" to a.muted,
    "sourceLabel" to a.sourceLabel,
    "amplitudeEnvelope" to a.amplitudeEnvelope,
    "volumeEnvelope" to a.volumeEnvelope.map {
      mapOf("id" to it.id, "timeMs" to it.timeMs, "volume" to it.volume)
    },
    "groupId" to (a.groupId ?: ""),
  )

  private fun deserializeAudioTrack(o: Map<String, Any?>): AudioClipTrack {
    val env = ((o["amplitudeEnvelope"] as? List<*>) ?: emptyList<Any?>())
      .mapNotNull { (it as? Number)?.toFloat() }
    val vEnv = o.listOfMaps("volumeEnvelope").map {
      VolumeKeyframe(id = it.str("id"), timeMs = it.lng("timeMs"), volume = it.flt("volume", 1.0f))
    }
    val filePath = o.str("filePath")
    val rawPath = o.str("rawFilePath").ifBlank { filePath }
    val legacyEff = when (o.str("voiceEffect")) {
      "CHILD_CARTOON", "CHIPMUNK" -> VoiceEffect.CHILD
      "DEEP_MONSTER" -> VoiceEffect.GHOST
      "FEMALE" -> VoiceEffect.GIRL
      "MALE" -> VoiceEffect.MAN
      else -> enumOrDefault(o.str("voiceEffect"), VoiceEffect.NORMAL)
    }
    return AudioClipTrack(
      id = o.str("id"),
      name = o.str("name", "Audio"),
      filePath = filePath,
      rawFilePath = rawPath,
      voiceEffect = legacyEff,
      pitchSemitones = o.flt("pitchSemitones", 0f),
      dspSpeedApplied = o.flt("dspSpeedApplied", 1.0f),
      boundCharacterId = o.str("boundCharacterId").takeIf { it.isNotBlank() },
      timelineLane = o.lng("timelineLane", -1L).toInt(),
      startMs = o.lng("startMs", 0L),
      durationMs = o.lng("durationMs", 1000L),
      trimStartMs = o.lng("trimStartMs", 0L),
      trimEndMs = o.lng("trimEndMs", 1000L),
      speed = o.flt("speed", 1.0f),
      volume = o.flt("volume", 1.0f),
      muted = o.bool("muted", false),
      sourceLabel = o.str("sourceLabel", "Offline Audio"),
      amplitudeEnvelope = env,
      volumeEnvelope = vEnv,
      groupId = o.str("groupId").takeIf { it.isNotBlank() },
    )
  }

  private inline fun <reified T : Enum<T>> enumOrDefault(name: String, default: T): T =
    runCatching { enumValueOf<T>(name) }.getOrDefault(default)

  private fun Map<String, Any?>.str(key: String, default: String = ""): String =
    (this[key] as? String) ?: default

  private fun Map<String, Any?>.lng(key: String, default: Long = 0L): Long =
    (this[key] as? Number)?.toLong() ?: default

  private fun Map<String, Any?>.flt(key: String, default: Float = 0f): Float =
    (this[key] as? Number)?.toFloat() ?: default

  private fun Map<String, Any?>.bool(key: String, default: Boolean = false): Boolean =
    (this[key] as? Boolean) ?: default

  @Suppress("UNCHECKED_CAST")
  private fun Map<String, Any?>.listOfMaps(key: String): List<Map<String, Any?>> =
    ((this[key] as? List<*>) ?: emptyList<Any?>()).mapNotNull { it as? Map<String, Any?> }
}
