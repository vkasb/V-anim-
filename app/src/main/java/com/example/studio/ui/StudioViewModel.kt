package com.example.studio.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.studio.audio.AudioMixerAndTtsEngine
import com.example.studio.audio.OfflineMicRecorder
import com.example.studio.audio.VoiceToAnimationEngine
import com.example.studio.data.CustomCharacterRepository
import com.example.studio.data.CustomPackManager
import com.example.studio.data.CustomPropRepository
import com.example.studio.data.CustomSceneRepository
import com.example.studio.data.CustomVehicleRepository
import com.example.studio.data.ImportedCustomPackResult
import com.example.studio.data.LocalProjectRepository
import com.example.studio.model.CustomCharacterTemplate
import com.example.studio.model.CustomCreatorKind
import com.example.studio.model.CustomPropTemplate
import com.example.studio.model.CustomSceneTemplate
import com.example.studio.model.CustomVehicleTemplate
import com.example.studio.model.SavedSceneGroup
import com.example.studio.model.TimelineGroup
import com.example.studio.render.StudioItemPreviewCache
import com.example.studio.data.ProjectSummary
import com.example.studio.export.ExportConfig
import com.example.studio.export.ExportResult
import com.example.studio.export.VideoExporter
import com.example.studio.model.ActionKeyframe
import com.example.studio.model.AspectRatioPreset
import com.example.studio.model.AttachBone
import com.example.studio.model.AudioClipTrack
import com.example.studio.model.BackgroundPreset
import com.example.studio.model.BoneId
import com.example.studio.model.BottomMenuCategory
import com.example.studio.model.BottomSubTool
import com.example.studio.model.CameraKeyframe
import com.example.studio.model.CharacterAction
import com.example.studio.model.CharacterRigStyle
import com.example.studio.model.ColorFilterPreset
import com.example.studio.model.ExportFrameRate
import com.example.studio.model.ExportResolution
import com.example.studio.model.ExpressionKeyframe
import com.example.studio.model.FacialExpression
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
import com.example.studio.model.SpritePartCrop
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
import com.example.studio.rig.BuiltInCharacterPreset
import com.example.studio.rig.CharacterPresetCatalog
import com.example.studio.rig.ChromaToonsRigEngine
import com.example.studio.rig.CustomSpriteSheetCache
import com.example.studio.rig.EvaluatedRigWorld
import com.example.studio.rig.SkeletonPose
import com.example.studio.timeline.EvaluatedElementState
import com.example.studio.timeline.ProximityLinkCandidate
import com.example.studio.timeline.TimelineAndCameraMath
import com.example.studio.timeline.TimelineLanePlanner
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.math.abs

sealed class ExportUiState {
  data object Idle : ExportUiState()
  data class Exporting(val progress: Float, val status: String) : ExportUiState()
  data class Success(val result: ExportResult) : ExportUiState()
  data class Error(val message: String) : ExportUiState()
}

data class StudioUiState(
  val project: StudioProject = LocalProjectRepository.createStarterProject(),
  val projectSummaries: List<ProjectSummary> = emptyList(),
  val savedImages: List<SavedImageAsset> = emptyList(),
  val playheadMs: Long = 0L,
  val isPlaying: Boolean = false,
  val isFullscreenPreview: Boolean = false,
  val selectedElementId: String? = null,
  val selectedAudioTrackId: String? = null,
  val selectedTimelineLane: Int? = null,
  val selectedKeyframeTimeMs: Long? = null,
  val selectedAudioLane: Int? = null,
  val selectedBone: BoneId? = null,
  val ikEditMode: Boolean = false,
  val proximityLinkCandidate: ProximityLinkCandidate? = null,
  val activeCategory: BottomMenuCategory? = null,
  val activeSubTool: BottomSubTool? = null,
  val autoKeyframe: Boolean = false,
  val showProjectsSheet: Boolean = false,
  val showExportSheet: Boolean = false,
  val showHomeScreen: Boolean = true,
  val isMainMenuOpen: Boolean = false,
  val activeSubMenuCategory: BottomMenuCategory? = null,
  val customCharacters: List<CustomCharacterTemplate> = emptyList(),
  val customScenes: List<CustomSceneTemplate> = emptyList(),
  val customProps: List<CustomPropTemplate> = emptyList(),
  val customVehicles: List<CustomVehicleTemplate> = emptyList(),
  val showCustomVehicleCreator: Boolean = false,
  val editingCustomVehicle: CustomVehicleTemplate? = null,
  val editingCharacterRequest: CustomCharacterTemplate? = null,
  val editingStageElementId: String? = null,
  val openRigForgeSignal: Int = 0,
  val isTimelineGroupMode: Boolean = false,
  val timelineGroupSelectedElementIds: Set<String> = emptySet(),
  val timelineGroupSelectedAudioIds: Set<String> = emptySet(),
  val openCustomListSignal: Int = 0,
  val statusBannerMessage: String? = null,
  val spriteEditorElementId: String? = null,
  val timelineZoomPxPerSec: Float = 96f,
  val canUndo: Boolean = false,
  val canRedo: Boolean = false,
  val isRecordingMic: Boolean = false,
  val isProcessingAudio: Boolean = false,
  val voiceStatusMessage: String? = null,
  val selectedCurve: InterpolationCurve = InterpolationCurve.LINEAR,
  val copiedTransformKeyframe: TransformKeyframe? = null,
  val exportResolution: ExportResolution = ExportResolution.HD_720P,
  val exportFrameRate: ExportFrameRate = ExportFrameRate.FPS_30,
  val exportState: ExportUiState = ExportUiState.Idle,
)

class StudioViewModel(application: Application) : AndroidViewModel(application) {

  private val appContext: Context = application.applicationContext
  val audioEngine = AudioMixerAndTtsEngine(appContext)
  private val micRecorder = OfflineMicRecorder()

  private val undoStack = ArrayDeque<StudioProject>()
  private val redoStack = ArrayDeque<StudioProject>()
  private var playbackJob: Job? = null
  private var exportJob: Job? = null
  private var audioProcessJob: Job? = null

  private val _uiState = MutableStateFlow(StudioUiState())
  val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

  init {
    val loaded = LocalProjectRepository.loadActiveProject(appContext)
    val summaries = LocalProjectRepository.listProjects(appContext)
    val savedImgs = LocalProjectRepository.listSavedImages(appContext)
    val savedCustomChars = CustomCharacterRepository.listTemplates(appContext)
    val savedCustomScenes = CustomSceneRepository.listScenes(appContext)
    val savedCustomProps = CustomPropRepository.listProps(appContext)
    val vehicleRepo = CustomVehicleRepository(appContext)
    val savedCustomVehicles = vehicleRepo.loadAll()
    com.example.studio.render.CustomVehicleRuntimeRegistry.replaceAll(savedCustomVehicles)
    val firstChar = loaded.elements.firstOrNull { it.type == StageElementType.CHARACTER }?.id
      ?: loaded.elements.firstOrNull { it.type != StageElementType.BACKGROUND }?.id
      ?: loaded.elements.firstOrNull()?.id
    _uiState.update {
      it.copy(
        project = loaded,
        projectSummaries = summaries,
        savedImages = savedImgs,
        customCharacters = savedCustomChars,
        customScenes = savedCustomScenes,
        customProps = savedCustomProps,
        customVehicles = savedCustomVehicles,
        selectedElementId = firstChar,
        selectedAudioTrackId = loaded.audioTracks.firstOrNull()?.id,
      )
    }
  }

  companion object {
    const val MAX_PROJECT_DURATION_MS = 3_600_000L // 60 minutes for long stories
  }

  private fun commitProject(
    recordUndo: Boolean = true,
    transform: (StudioProject) -> StudioProject,
  ) {
    val current = _uiState.value.project
    val rawUpdated = transform(current)
    val autoDur = rawUpdated.effectiveContentDurationMs()
    val updated = if (rawUpdated.durationMs != autoDur) rawUpdated.copy(durationMs = autoDur) else rawUpdated
    if (updated == current) return
    if (recordUndo) {
      if (undoStack.size >= 40) undoStack.removeFirst()
      undoStack.addLast(current)
      redoStack.clear()
    }
    _uiState.update {
      it.copy(
        project = updated,
        canUndo = undoStack.isNotEmpty(),
        canRedo = redoStack.isNotEmpty(),
      )
    }
    viewModelScope.launch(Dispatchers.IO) {
      LocalProjectRepository.saveProject(appContext, updated)
      val list = LocalProjectRepository.listProjects(appContext)
      _uiState.update { it.copy(projectSummaries = list) }
    }
  }

  fun undo() {
    if (undoStack.isEmpty()) return
    val prev = undoStack.removeLast()
    redoStack.addLast(_uiState.value.project)
    _uiState.update { state ->
      val validElId = state.selectedElementId?.takeIf { id -> prev.elements.any { it.id == id } }
      val validAudId = state.selectedAudioTrackId?.takeIf { id -> prev.audioTracks.any { it.id == id } }
      state.copy(
        project = prev,
        selectedElementId = validElId,
        selectedAudioTrackId = validAudId,
        selectedKeyframeTimeMs = if (validElId != state.selectedElementId) null else state.selectedKeyframeTimeMs,
        canUndo = undoStack.isNotEmpty(),
        canRedo = redoStack.isNotEmpty(),
      )
    }
    viewModelScope.launch(Dispatchers.IO) {
      LocalProjectRepository.saveProject(appContext, prev)
    }
  }

  fun redo() {
    if (redoStack.isEmpty()) return
    val next = redoStack.removeLast()
    undoStack.addLast(_uiState.value.project)
    _uiState.update { state ->
      val validElId = state.selectedElementId?.takeIf { id -> next.elements.any { it.id == id } }
      val validAudId = state.selectedAudioTrackId?.takeIf { id -> next.audioTracks.any { it.id == id } }
      state.copy(
        project = next,
        selectedElementId = validElId,
        selectedAudioTrackId = validAudId,
        selectedKeyframeTimeMs = if (validElId != state.selectedElementId) null else state.selectedKeyframeTimeMs,
        canUndo = undoStack.isNotEmpty(),
        canRedo = redoStack.isNotEmpty(),
      )
    }
    viewModelScope.launch(Dispatchers.IO) {
      LocalProjectRepository.saveProject(appContext, next)
    }
  }

  // ---- Clickable Expandable Bottom Menu & Sub-Tools ----

  fun selectMenuCategory(category: BottomMenuCategory) {
    _uiState.update { state ->
      if (state.activeCategory == category) {
        state.copy(activeCategory = null, activeSubTool = null)
      } else {
        val defaultSub = BottomSubTool.entries.first { it.category == category }
        state.copy(activeCategory = category, activeSubTool = defaultSub)
      }
    }
  }

  fun selectSubTool(subTool: BottomSubTool) {
    _uiState.update { it.copy(activeCategory = subTool.category, activeSubTool = subTool) }
  }

  fun closeMenuDrawer() {
    _uiState.update { it.copy(activeCategory = null, activeSubTool = null) }
  }

  fun toggleAutoKeyframe() {
    _uiState.update { it.copy(autoKeyframe = !it.autoKeyframe) }
  }

  fun toggleFullscreenPreview() {
    _uiState.update { it.copy(isFullscreenPreview = !it.isFullscreenPreview) }
  }

  fun openProjectsSheet() {
    val list = LocalProjectRepository.listProjects(appContext)
    _uiState.update { it.copy(showProjectsSheet = true, projectSummaries = list) }
  }

  fun closeProjectsSheet() {
    _uiState.update { it.copy(showProjectsSheet = false) }
  }

  fun openExportSheet() {
    _uiState.update { it.copy(showExportSheet = true) }
  }

  fun closeExportSheet() {
    _uiState.update { it.copy(showExportSheet = false) }
  }

  fun openSpriteSheetEditor(elementId: String) {
    _uiState.update { it.copy(spriteEditorElementId = elementId) }
  }

  fun closeSpriteSheetEditor() {
    _uiState.update { it.copy(spriteEditorElementId = null) }
  }

  fun renameCurrentProject(newTitle: String) {
    val trimmed = newTitle.trim().ifBlank { return }
    commitProject { it.copy(title = trimmed) }
  }

  fun openHomeScreen() {
    pausePlayback()
    val list = LocalProjectRepository.listProjects(appContext)
    _uiState.update {
      it.copy(
        showHomeScreen = true,
        projectSummaries = list,
        showProjectsSheet = false,
        showExportSheet = false,
      )
    }
  }

  fun closeHomeScreen() {
    _uiState.update { it.copy(showHomeScreen = false) }
  }

  fun createNewProjectWithRatio(
    title: String,
    ratio: AspectRatioPreset,
    isVideoEditor: Boolean = false,
  ) {
    pausePlayback()
    val base = if (isVideoEditor) {
      LocalProjectRepository.createBlankVideoEditorProject(title)
    } else {
      LocalProjectRepository.createBlankProject(title)
    }
    val created = base.copy(aspectRatio = ratio)
    LocalProjectRepository.saveProject(appContext, created)
    undoStack.clear()
    redoStack.clear()
    val firstSel = created.elements.firstOrNull { it.type == StageElementType.CHARACTER }?.id
      ?: created.elements.firstOrNull()?.id
    _uiState.update {
      it.copy(
        project = created,
        projectSummaries = LocalProjectRepository.listProjects(appContext),
        playheadMs = 0L,
        selectedElementId = firstSel,
        selectedAudioTrackId = null,
        selectedBone = null,
        canUndo = false,
        canRedo = false,
        showProjectsSheet = false,
        showHomeScreen = false,
        activeCategory = if (isVideoEditor) BottomMenuCategory.CREATE else null,
        activeSubTool = if (isVideoEditor) BottomSubTool.MEDIA_IMPORT else null,
      )
    }
  }

  fun createNewProject(title: String) {
    pausePlayback()
    val created = LocalProjectRepository.createBlankProject(title)
    LocalProjectRepository.saveProject(appContext, created)
    undoStack.clear()
    redoStack.clear()
    val firstChar = created.elements.firstOrNull { it.type == StageElementType.CHARACTER }?.id
    _uiState.update {
      it.copy(
        project = created,
        projectSummaries = LocalProjectRepository.listProjects(appContext),
        playheadMs = 0L,
        selectedElementId = firstChar,
        selectedAudioTrackId = null,
        selectedBone = null,
        canUndo = false,
        canRedo = false,
        showProjectsSheet = false,
        showHomeScreen = false,
      )
    }
  }

  fun createNewVideoEditProject(title: String) {
    pausePlayback()
    val created = LocalProjectRepository.createBlankVideoEditorProject(title)
    LocalProjectRepository.saveProject(appContext, created)
    undoStack.clear()
    redoStack.clear()
    _uiState.update {
      it.copy(
        project = created,
        projectSummaries = LocalProjectRepository.listProjects(appContext),
        playheadMs = 0L,
        selectedElementId = created.elements.firstOrNull()?.id,
        selectedAudioTrackId = null,
        selectedBone = null,
        canUndo = false,
        canRedo = false,
        showProjectsSheet = false,
        showHomeScreen = false,
        activeCategory = BottomMenuCategory.CREATE,
        activeSubTool = BottomSubTool.MEDIA_IMPORT,
      )
    }
  }

  fun openProject(projectId: String) {
    pausePlayback()
    val loaded = LocalProjectRepository.loadProjectById(appContext, projectId) ?: return
    LocalProjectRepository.saveProject(appContext, loaded)
    undoStack.clear()
    redoStack.clear()
    val firstChar = loaded.elements.firstOrNull { it.type == StageElementType.CHARACTER }?.id
      ?: loaded.elements.firstOrNull { it.type != StageElementType.BACKGROUND }?.id
      ?: loaded.elements.firstOrNull()?.id
    _uiState.update {
      it.copy(
        project = loaded,
        projectSummaries = LocalProjectRepository.listProjects(appContext),
        playheadMs = 0L,
        selectedElementId = firstChar,
        selectedAudioTrackId = loaded.audioTracks.firstOrNull()?.id,
        selectedBone = null,
        canUndo = false,
        canRedo = false,
        showProjectsSheet = false,
        showHomeScreen = false,
      )
    }
  }

  fun duplicateCurrentProject() {
    pausePlayback()
    val copy = LocalProjectRepository.duplicateProject(appContext, _uiState.value.project)
    undoStack.clear()
    redoStack.clear()
    _uiState.update {
      it.copy(
        project = copy,
        projectSummaries = LocalProjectRepository.listProjects(appContext),
        playheadMs = 0L,
        canUndo = false,
        canRedo = false,
        showProjectsSheet = false,
        showHomeScreen = false,
      )
    }
  }

  fun deleteProjectById(projectId: String) {
    LocalProjectRepository.deleteProject(appContext, projectId)
    val summaries = LocalProjectRepository.listProjects(appContext)
    if (summaries.isEmpty()) {
      pausePlayback()
      undoStack.clear()
      redoStack.clear()
      _uiState.update {
        it.copy(
          project = LocalProjectRepository.createBlankProject("New Scene"),
          projectSummaries = emptyList(),
          selectedElementId = null,
          selectedAudioTrackId = null,
          selectedBone = null,
          playheadMs = 0L,
          canUndo = false,
          canRedo = false,
          showProjectsSheet = false,
          showHomeScreen = true,
        )
      }
      return
    }
    if (_uiState.value.project.id == projectId) {
      val nextProj = LocalProjectRepository.loadExistingActiveProject(appContext)
        ?: LocalProjectRepository.loadActiveProject(appContext)
      LocalProjectRepository.setActiveProjectId(appContext, nextProj.id)
      val firstChar = nextProj.elements.firstOrNull { it.type == StageElementType.CHARACTER }?.id
        ?: nextProj.elements.firstOrNull()?.id
      _uiState.update {
        it.copy(
          project = nextProj,
          projectSummaries = summaries,
          selectedElementId = firstChar,
          selectedAudioTrackId = nextProj.audioTracks.firstOrNull()?.id,
          selectedBone = null,
          playheadMs = 0L,
        )
      }
    } else {
      _uiState.update { it.copy(projectSummaries = summaries) }
    }
  }

  // ---- Selection & Playback ----

  fun selectElement(elementId: String?) {
    val lane = elementId?.let { id ->
      TimelineLanePlanner.resolveElementLanes(_uiState.value.project.elements)[id]
    }
    _uiState.update {
      it.copy(
        selectedElementId = elementId,
        selectedTimelineLane = lane ?: it.selectedTimelineLane,
        selectedKeyframeTimeMs = null,
        selectedBone = null,
        proximityLinkCandidate = null,
      )
    }
  }

  fun selectTimelineLane(lane: Int?) {
    if (lane == null) {
      _uiState.update { it.copy(selectedTimelineLane = null) }
      return
    }
    val state = _uiState.value
    val laneMap = TimelineLanePlanner.resolveElementLanes(state.project.elements)
    val t = state.playheadMs
    val atPlayhead = state.project.elements.firstOrNull { laneMap[it.id] == lane && t in it.startMs..it.endMs }
    _uiState.update {
      it.copy(
        selectedTimelineLane = lane,
        selectedElementId = atPlayhead?.id,
        selectedBone = null,
        proximityLinkCandidate = null,
      )
    }
  }

  fun selectAudioTrack(trackId: String?) {
    val lane = trackId?.let { id ->
      TimelineLanePlanner.resolveAudioLanes(_uiState.value.project.audioTracks)[id]
    }
    _uiState.update {
      it.copy(
        selectedAudioTrackId = trackId,
        selectedAudioLane = lane ?: it.selectedAudioLane,
      )
    }
  }

  fun selectAudioLane(lane: Int?) {
    if (lane == null) {
      _uiState.update { it.copy(selectedAudioLane = null) }
      return
    }
    val state = _uiState.value
    val laneMap = TimelineLanePlanner.resolveAudioLanes(state.project.audioTracks)
    val t = state.playheadMs
    val atPlayhead = state.project.audioTracks.firstOrNull { laneMap[it.id] == lane && t in it.startMs..it.endMs }
    _uiState.update {
      it.copy(
        selectedAudioLane = lane,
        selectedAudioTrackId = atPlayhead?.id,
      )
    }
  }

  fun selectBone(boneId: BoneId?) {
    _uiState.update { it.copy(selectedBone = boneId) }
  }

  fun deselectAll() {
    _uiState.update {
      it.copy(
        selectedElementId = null,
        selectedAudioTrackId = null,
        selectedTimelineLane = null,
        selectedAudioLane = null,
        selectedBone = null,
        proximityLinkCandidate = null,
      )
    }
  }

  fun toggleIkEditMode() {
    _uiState.update {
      val next = !it.ikEditMode
      it.copy(ikEditMode = next, selectedBone = if (next) it.selectedBone else null)
    }
  }

  fun updateProximityLinkCandidate(states: List<EvaluatedElementState>, stageHeightPx: Float) {
    val selId = _uiState.value.selectedElementId
    val cand = if (selId != null) {
      TimelineAndCameraMath.findNearestBoneLinkCandidate(states, selId, stageHeightPx)
    } else null
    if (_uiState.value.proximityLinkCandidate != cand) {
      _uiState.update { it.copy(proximityLinkCandidate = cand) }
    }
  }

  fun clearProximityLinkCandidate() {
    if (_uiState.value.proximityLinkCandidate != null) {
      _uiState.update { it.copy(proximityLinkCandidate = null) }
    }
  }

  fun snapSelectedToProximityBone() {
    val cand = _uiState.value.proximityLinkCandidate ?: return
    val selId = _uiState.value.selectedElementId ?: return
    val sel = _uiState.value.project.elements.firstOrNull { it.id == selId } ?: return
    val t = _uiState.value.playheadMs
    val selEval = TimelineAndCameraMath.evaluateTransform(sel.transformKeyframes, t)
    val parent = _uiState.value.project.elements.firstOrNull { it.id == cand.parentElementId }
    val parentEval = parent?.let { TimelineAndCameraMath.evaluateTransform(it.transformKeyframes, t) }
    val parentHeightFactor = if (parent?.type == StageElementType.CHARACTER) {
      parent.rigStyle.heightFactor.coerceIn(0.4f, 1.8f)
    } else 1f
    val effectiveParentScale = (parentEval?.scale ?: 1f) * parentHeightFactor
    val relScale = if (parentEval != null && effectiveParentScale > 0.05f) {
      (selEval.scale / effectiveParentScale).coerceIn(0.08f, 4f)
    } else 1f
    setLinkAtPlayhead(
      parentId = cand.parentElementId,
      attachBone = cand.attachBone,
      offsetX = cand.localOffsetX,
      offsetY = cand.localOffsetY,
      offsetRotDeg = cand.localRotationDeg,
      offsetScale = relScale,
      wholeClip = true,
    )
    _uiState.update { it.copy(proximityLinkCandidate = null) }
  }

  fun setTimelineZoom(pxPerSec: Float) {
    _uiState.update { it.copy(timelineZoomPxPerSec = pxPerSec.coerceIn(12f, 320f)) }
  }

  fun seekTo(ms: Long) {
    val clamped = ms.coerceIn(0L, MAX_PROJECT_DURATION_MS)
    _uiState.update {
      val keepSelKf = it.selectedKeyframeTimeMs != null && abs(clamped - it.selectedKeyframeTimeMs) <= 20L
      it.copy(
        playheadMs = clamped,
        selectedKeyframeTimeMs = if (keepSelKf) it.selectedKeyframeTimeMs else null,
      )
    }
  }

  fun selectKeyframeAt(elementId: String?, timeMs: Long) {
    val clamped = timeMs.coerceIn(0L, MAX_PROJECT_DURATION_MS)
    val lane = elementId?.let { id ->
      TimelineLanePlanner.resolveElementLanes(_uiState.value.project.elements)[id]
    }
    _uiState.update {
      it.copy(
        selectedElementId = elementId ?: it.selectedElementId,
        selectedTimelineLane = lane ?: it.selectedTimelineLane,
        playheadMs = clamped,
        selectedKeyframeTimeMs = clamped,
      )
    }
  }

  fun stepFrame(deltaFrames: Int) {
    val frameMs = (1000L / _uiState.value.exportFrameRate.fps).coerceAtLeast(16L)
    seekTo(_uiState.value.playheadMs + deltaFrames * frameMs)
  }

  fun togglePlayPause() {
    if (_uiState.value.isPlaying) pausePlayback() else startPlayback()
  }

  private fun startPlayback() {
    playbackJob?.cancel()
    val contentDur = _uiState.value.project.effectiveContentDurationMs()
    val startMs = if (_uiState.value.playheadMs >= contentDur - 40L) 0L else _uiState.value.playheadMs
    _uiState.update { it.copy(isPlaying = true, playheadMs = startMs) }

    audioEngine.startRealtimePlayback(
      scope = viewModelScope,
      tracks = _uiState.value.project.audioTracks,
      startTimeMs = startMs,
      currentTimeProvider = { _uiState.value.playheadMs },
    )

    playbackJob = viewModelScope.launch {
      var lastTick = System.nanoTime()
      while (isActive && _uiState.value.isPlaying) {
        delay(16L)
        val now = System.nanoTime()
        val dtMs = ((now - lastTick) / 1_000_000L).coerceIn(1L, 80L)
        lastTick = now
        val dur = _uiState.value.project.effectiveContentDurationMs()
        val nextMs = _uiState.value.playheadMs + dtMs
        if (nextMs >= dur) {
          _uiState.update { it.copy(playheadMs = 0L) }
          audioEngine.startRealtimePlayback(
            scope = viewModelScope,
            tracks = _uiState.value.project.audioTracks,
            startTimeMs = 0L,
            currentTimeProvider = { _uiState.value.playheadMs },
          )
        } else {
          _uiState.update { it.copy(playheadMs = nextMs) }
        }
      }
    }
  }

  fun pausePlayback() {
    playbackJob?.cancel()
    playbackJob = null
    audioEngine.stopRealtimePlayback()
    _uiState.update { it.copy(isPlaying = false) }
  }

  fun updateAspectRatio(preset: AspectRatioPreset) {
    commitProject { it.copy(aspectRatio = preset) }
  }

  fun updateProjectDuration(durationMs: Long) {
    val clamped = durationMs.coerceIn(1_000L, MAX_PROJECT_DURATION_MS)
    commitProject { proj -> proj.copy(durationMs = clamped) }
  }

  fun updateSelectedCurve(curve: InterpolationCurve) {
    _uiState.update { it.copy(selectedCurve = curve) }
    val id = _uiState.value.selectedElementId ?: return
    val t = _uiState.value.playheadMs
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id) el else {
            el.copy(
              transformKeyframes = el.transformKeyframes.map { kf ->
                if (abs(kf.timeMs - t) < 80L) kf.copy(curve = curve) else kf
              },
              poseKeyframes = el.poseKeyframes.map { kf ->
                if (abs(kf.timeMs - t) < 80L) kf.copy(curve = curve) else kf
              },
            )
          }
        },
      )
    }
  }

  // ---- Element Creation & Video Editor FX ----

  private fun pickLaneForNewElementInProject(
    proj: StudioProject,
    startMs: Long,
    endMs: Long,
    preferredOverride: Int? = null,
  ): Int {
    val preferred = preferredOverride
      ?: _uiState.value.selectedTimelineLane
      ?: _uiState.value.selectedElementId?.let { TimelineLanePlanner.resolveElementLanes(proj.elements)[it] }
    return TimelineLanePlanner.pickLaneForNewElement(proj.elements, preferred, startMs, endMs)
  }

  fun addCharacter(preset: BuiltInCharacterPreset) {
    val t = _uiState.value.playheadMs
    val dur = _uiState.value.project.durationMs
    val endMs = if (t == 0L) maxOf(dur, 8_000L) else (t + 6_000L).coerceAtMost(MAX_PROJECT_DURATION_MS)
    val newZ = (_uiState.value.project.elements.maxOfOrNull { it.zOrder } ?: 0) + 1
    var createdId = ""
    commitProject { proj ->
      val lane = pickLaneForNewElementInProject(proj, t, endMs)
      val el = StageElement(
        name = preset.name,
        type = StageElementType.CHARACTER,
        zOrder = newZ,
        timelineLane = lane,
        startMs = t,
        endMs = endMs,
        rigStyle = preset.style,
        transformKeyframes = listOf(TransformKeyframe(timeMs = t, x = 0.5f, y = 0.78f, scale = 0.95f)),
      )
      createdId = el.id
      proj.copy(elements = proj.elements + el)
    }
    if (createdId.isNotEmpty()) selectElement(createdId)
  }

  fun toggleMainMenu() {
    _uiState.update { it.copy(isMainMenuOpen = !it.isMainMenuOpen) }
  }

  fun closeMainMenu() {
    _uiState.update { it.copy(isMainMenuOpen = false) }
  }

  fun openSubMenuDialog(category: BottomMenuCategory) {
    _uiState.update {
      it.copy(
        isMainMenuOpen = false,
        activeSubMenuCategory = category,
      )
    }
  }

  fun closeSubMenuDialog() {
    _uiState.update { it.copy(activeSubMenuCategory = null) }
  }

  fun clearStatusBanner() {
    _uiState.update { it.copy(statusBannerMessage = null) }
  }

  fun showStatusBanner(msg: String) {
    _uiState.update { it.copy(statusBannerMessage = msg) }
  }

  fun addCustomCharacterToStage(template: CustomCharacterTemplate) {
    val t = _uiState.value.playheadMs
    val dur = _uiState.value.project.durationMs
    val endMs = if (t == 0L) maxOf(dur, 8_000L) else (t + 6_000L).coerceAtMost(MAX_PROJECT_DURATION_MS)
    val newZ = (_uiState.value.project.elements.maxOfOrNull { it.zOrder } ?: 0) + 1
    var createdId = ""
    commitProject { proj ->
      val lane = pickLaneForNewElementInProject(proj, t, endMs)
      val el = StageElement(
        name = template.name,
        type = StageElementType.CHARACTER,
        zOrder = newZ,
        timelineLane = lane,
        startMs = t,
        endMs = endMs,
        rigStyle = template.toRigStyle(),
        transformKeyframes = listOf(TransformKeyframe(timeMs = t, x = 0.5f, y = 0.78f, scale = 0.95f)),
      )
      createdId = el.id
      proj.copy(elements = proj.elements + el)
    }
    if (createdId.isNotEmpty()) selectElement(createdId)
  }

  fun openCharacterCreatorForEdit(template: CustomCharacterTemplate, stageElementId: String? = null) {
    _uiState.update {
      it.copy(
        editingCharacterRequest = template,
        editingStageElementId = stageElementId,
        openRigForgeSignal = it.openRigForgeSignal + 1,
      )
    }
  }

  fun openSelectedCharacterInCreator() {
    val selectedId = _uiState.value.selectedElementId ?: return
    val el = _uiState.value.project.elements.firstOrNull {
      it.id == selectedId && it.type == StageElementType.CHARACTER
    } ?: return
    val existingCustom = el.rigStyle.customCharacterId?.let { cid ->
      _uiState.value.customCharacters.firstOrNull { it.id == cid }
    }
    if (existingCustom != null) {
      openCharacterCreatorForEdit(existingCustom, stageElementId = el.id)
      return
    }
    val basePresetId = el.rigStyle.presetId
      .takeIf { it.isNotBlank() && !it.startsWith("custom_") }
      ?: "aadmi"
    val linkedTemplate = CustomCharacterTemplate(
      id = el.rigStyle.customCharacterId ?: "stage_${el.id}",
      name = el.name,
      roleTag = "Edited",
      categoryKind = when (el.rigStyle.bodyForm) {
        RigBodyForm.BIRD -> CustomCreatorKind.BIRD
        RigBodyForm.QUADRUPED, RigBodyForm.INSECT -> CustomCreatorKind.ANIMAL
        RigBodyForm.HUMAN -> CustomCreatorKind.HUMAN
      },
      baseTemplateId = basePresetId,
      parts = el.rigStyle.customParts,
      boneXOffsets = el.rigStyle.customBoneXOffsets,
      boneYOffsets = el.rigStyle.customBoneYOffsets,
      boneScales = el.rigStyle.customBoneScales,
      boneRotations = el.rigStyle.customBoneRotations,
      extraBoneXOffsets = el.rigStyle.customExtraBoneXOffsets,
      extraBoneYOffsets = el.rigStyle.customExtraBoneYOffsets,
      extraBoneScales = el.rigStyle.customExtraBoneScales,
      extraBoneRotations = el.rigStyle.customExtraBoneRotations,
      useCreatorExactRig = el.rigStyle.useCreatorExactRig,
      customBones = el.rigStyle.customBones,
      customRig = el.rigStyle.customRig,
      skinColorHex = el.rigStyle.skinColorHex,
      shirtColorHex = el.rigStyle.shirtColorHex,
      pantsColorHex = el.rigStyle.pantsColorHex,
      hairColorHex = el.rigStyle.hairColorHex,
      defaultFrontView = el.rigStyle.isFrontView,
    )
    openCharacterCreatorForEdit(linkedTemplate, stageElementId = el.id)
  }

  fun clearEditingCharacterRequest() {
    _uiState.update { it.copy(editingCharacterRequest = null, editingStageElementId = null) }
  }

  fun saveOrUpdateCustomCharacter(
    template: CustomCharacterTemplate,
    addToStageNow: Boolean = true,
  ) {
    StudioItemPreviewCache.invalidate("custom_char_${template.id}")
    val updated = CustomCharacterRepository.saveTemplate(appContext, template)
    val newStyle = template.toRigStyle()
    val targetStageId = _uiState.value.editingStageElementId
    val hasExistingOnStage = _uiState.value.project.elements.any {
      it.type == StageElementType.CHARACTER && (
        (targetStageId != null && it.id == targetStageId) ||
          it.rigStyle.customCharacterId == template.id
        )
    }
    if (hasExistingOnStage) {
      commitProject { proj ->
        proj.copy(
          elements = proj.elements.map { el ->
            val matchesTarget = (targetStageId != null && el.id == targetStageId) ||
              el.rigStyle.customCharacterId == template.id
            if (el.type == StageElementType.CHARACTER && matchesTarget) {
              // Preserve timeline keyframes, timing, scale, position, actions, expressions,
              // and Animator Look customizations (garment cut, outline, outfit, hair, etc.).
              val mergedRigStyle = newStyle.copy(
                skinColorHex = el.rigStyle.skinColorHex,
                shirtColorHex = el.rigStyle.shirtColorHex,
                pantsColorHex = el.rigStyle.pantsColorHex,
                hairColorHex = el.rigStyle.hairColorHex,
                accentColorHex = el.rigStyle.accentColorHex,
                shoeColorHex = el.rigStyle.shoeColorHex,
                hairStyle = el.rigStyle.hairStyle,
                outfit = el.rigStyle.outfit,
                bodyBuild = el.rigStyle.bodyBuild,
                footwearStyle = el.rigStyle.footwearStyle,
                hasGlasses = el.rigStyle.hasGlasses,
                hasMoustache = el.rigStyle.hasMoustache,
                hasBeard = el.rigStyle.hasBeard,
                hasBindi = el.rigStyle.hasBindi,
                hasTilak = el.rigStyle.hasTilak,
                hasHalo = el.rigStyle.hasHalo,
                hasSunglasses = el.rigStyle.hasSunglasses,
                hasNeckChain = el.rigStyle.hasNeckChain,
                hasCheckPattern = el.rigStyle.hasCheckPattern,
                clothPattern = el.rigStyle.clothPattern,
                hasDressRibbon = el.rigStyle.hasDressRibbon,
                hasCheekBlush = el.rigStyle.hasCheekBlush,
                hasWrinkles = el.rigStyle.hasWrinkles,
                hasWalkingStick = el.rigStyle.hasWalkingStick,
                hasGamcha = el.rigStyle.hasGamcha,
                heightFactor = el.rigStyle.heightFactor,
                widthFactor = el.rigStyle.widthFactor,
                handProp = el.rigStyle.handProp,
                artStyle = el.rigStyle.artStyle,
                faceStyle = el.rigStyle.faceStyle,
                showOutline = el.rigStyle.showOutline,
                garmentCut = el.rigStyle.garmentCut,
                garmentCutDepth = el.rigStyle.garmentCutDepth,
                isFrontView = el.rigStyle.isFrontView,
                customCharacterId = template.id,
              )
              el.copy(
                name = template.name,
                rigStyle = mergedRigStyle,
              )
            } else {
              el
            }
          },
        )
      }
    }
    _uiState.update {
      it.copy(
        customCharacters = updated,
        editingCharacterRequest = null,
        editingStageElementId = null,
        statusBannerMessage = if (hasExistingOnStage) {
          "Updated on timeline: ${template.name}"
        } else {
          "Saved character: ${template.name}"
        },
      )
    }
    if (addToStageNow && !hasExistingOnStage) {
      addCustomCharacterToStage(template)
    }
  }

  fun duplicateCustomCharacter(templateId: String) {
    val updated = CustomCharacterRepository.duplicateTemplate(appContext, templateId)
    _uiState.update { it.copy(customCharacters = updated, statusBannerMessage = "Character copied") }
  }

  fun deleteCustomCharacter(templateId: String) {
    StudioItemPreviewCache.invalidate("custom_char_$templateId")
    val updated = CustomCharacterRepository.deleteTemplate(appContext, templateId)
    _uiState.update { it.copy(customCharacters = updated, statusBannerMessage = "Character deleted") }
  }

  fun applyCustomSceneToStage(scene: CustomSceneTemplate) {
    val t = _uiState.value.playheadMs
    val dur = _uiState.value.project.durationMs
    val selectedId = _uiState.value.selectedElementId
    var targetBgId: String? = null
    commitProject { proj ->
      val selectedBg = proj.elements.firstOrNull { it.id == selectedId && it.type == StageElementType.BACKGROUND }
      val bgAtTime = proj.elements.lastOrNull { it.type == StageElementType.BACKGROUND && t in it.startMs..it.endMs }
      val existingBg = selectedBg ?: bgAtTime
      if (existingBg != null) {
        targetBgId = existingBg.id
        proj.copy(
          elements = proj.elements.map { el ->
            if (el.id == existingBg.id) {
              el.copy(
                name = scene.name,
                backgroundPreset = BackgroundPreset.CUSTOM_IMAGE,
                mediaPath = scene.imagePath,
                colorTintHex = scene.bgColorHex,
                transformKeyframes = listOf(
                  TransformKeyframe(timeMs = el.startMs, x = 0.5f + scene.offsetX, y = 0.5f + scene.offsetY, scale = scene.zoom),
                ),
              )
            } else el
          },
        )
      } else {
        val endMs = if (t == 0L) maxOf(dur, 8_000L) else (t + 8_000L).coerceAtMost(MAX_PROJECT_DURATION_MS)
        val lane = pickLaneForNewElementInProject(proj, t, endMs)
        val bg = StageElement(
          name = scene.name,
          type = StageElementType.BACKGROUND,
          zOrder = -10,
          timelineLane = lane,
          startMs = t,
          endMs = endMs,
          backgroundPreset = BackgroundPreset.CUSTOM_IMAGE,
          mediaPath = scene.imagePath,
          colorTintHex = scene.bgColorHex,
          transformKeyframes = listOf(
            TransformKeyframe(timeMs = t, x = 0.5f + scene.offsetX, y = 0.5f + scene.offsetY, scale = scene.zoom),
          ),
        )
        targetBgId = bg.id
        proj.copy(elements = listOf(bg) + proj.elements)
      }
    }
    targetBgId?.let { selectElement(it) }
  }

  fun duplicateCustomScene(sceneId: String) {
    val updated = CustomSceneRepository.duplicateScene(appContext, sceneId)
    _uiState.update { it.copy(customScenes = updated, statusBannerMessage = "Scene copied") }
  }

  fun deleteCustomScene(sceneId: String) {
    StudioItemPreviewCache.invalidate("custom_scene_$sceneId")
    val updated = CustomSceneRepository.deleteScene(appContext, sceneId)
    _uiState.update { it.copy(customScenes = updated, statusBannerMessage = "Scene deleted") }
  }

  fun importCustomPropUri(uri: Uri, nameHint: String? = null) {
    viewModelScope.launch(Dispatchers.IO) {
      val resolvedName = nameHint ?: runCatching {
        appContext.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
          if (c.moveToFirst()) c.getString(0) else null
        }
      }.getOrNull()
      val imported = CustomPropRepository.importPropPng(appContext, uri, resolvedName)
      if (imported != null) {
        val updated = CustomPropRepository.saveProp(appContext, imported)
        _uiState.update {
          it.copy(
            customProps = updated,
            statusBannerMessage = "Prop saved: ${imported.name}",
          )
        }
      } else {
        _uiState.update { it.copy(statusBannerMessage = "Could not import prop image") }
      }
    }
  }

  fun addCustomPropToStage(prop: CustomPropTemplate) {
    val t = _uiState.value.playheadMs
    val dur = _uiState.value.project.durationMs
    val endMs = if (t == 0L) maxOf(dur, 8_000L) else (t + 6_000L).coerceAtMost(MAX_PROJECT_DURATION_MS)
    val newZ = (_uiState.value.project.elements.maxOfOrNull { it.zOrder } ?: 0) + 1
    var createdId = ""
    commitProject { proj ->
      val lane = pickLaneForNewElementInProject(proj, t, endMs)
      val el = StageElement(
        name = prop.name,
        type = StageElementType.PROP_VEHICLE,
        zOrder = newZ,
        timelineLane = lane,
        startMs = t,
        endMs = endMs,
        propCategory = PropCategory.CUSTOM_PNG,
        mediaPath = prop.imagePath,
        transformKeyframes = listOf(TransformKeyframe(timeMs = t, x = 0.5f, y = 0.62f, scale = 1.0f)),
      )
      createdId = el.id
      proj.copy(elements = proj.elements + el)
    }
    if (createdId.isNotEmpty()) selectElement(createdId)
  }

  fun deleteCustomProp(propId: String) {
    StudioItemPreviewCache.invalidate("custom_prop_$propId")
    val updated = CustomPropRepository.deleteProp(appContext, propId)
    _uiState.update { it.copy(customProps = updated, statusBannerMessage = "Prop deleted") }
  }

  fun importCustomSceneImageUri(uri: Uri, nameHint: String? = null) {
    viewModelScope.launch(Dispatchers.IO) {
      val path = CustomSceneRepository.importSceneImage(appContext, uri)
      if (path != null) {
        val rawName = nameHint ?: runCatching {
          appContext.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
          }
        }.getOrNull()
        val cleanName = rawName
          ?.substringAfterLast('/')
          ?.substringBeforeLast('.')
          ?.replace('_', ' ')
          ?.trim()
          ?.take(24)
          ?.ifBlank { null }
          ?: "Scene ${_uiState.value.customScenes.size + 1}"
        val scene = CustomSceneTemplate(name = cleanName, imagePath = path)
        val updated = CustomSceneRepository.saveScene(appContext, scene)
        _uiState.update {
          it.copy(
            customScenes = updated,
            statusBannerMessage = "Scene saved: $cleanName",
          )
        }
      } else {
        _uiState.update { it.copy(statusBannerMessage = "Could not import scene image") }
      }
    }
  }

  fun importCustomCharacterPngUri(uri: Uri) {
    viewModelScope.launch(Dispatchers.IO) {
      val path = CustomCharacterRepository.importCustomRigPng(appContext, uri, "char_imp")
      if (path != null) {
        val rawName = runCatching {
          appContext.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
          }
        }.getOrNull()
        val cleanName = rawName
          ?.substringAfterLast('/')
          ?.substringBeforeLast('.')
          ?.replace('_', ' ')
          ?.trim()
          ?.take(24)
          ?.ifBlank { null }
          ?: "Character ${_uiState.value.customCharacters.size + 1}"
        val part = com.example.studio.model.CustomPartAttachment(
          slot = com.example.studio.model.SpriteSlot.TORSO,
          imagePath = path,
          visible = true,
        )
        val tpl = CustomCharacterTemplate(
          name = cleanName,
          roleTag = "Imported Part",
          categoryKind = CustomCreatorKind.HUMAN,
          baseTemplateId = null,
          parts = listOf(part),
          defaultFrontView = true,
        )
        val updated = CustomCharacterRepository.saveTemplate(appContext, tpl)
        _uiState.update {
          it.copy(
            customCharacters = updated,
            statusBannerMessage = "Character saved: $cleanName",
          )
        }
      } else {
        _uiState.update { it.copy(statusBannerMessage = "Could not import character image") }
      }
    }
  }

  fun importCustomPackUri(uri: Uri) {
    viewModelScope.launch(Dispatchers.IO) {
      val result = appContext.contentResolver.openInputStream(uri)?.use { ins ->
        CustomPackManager.importPackStream(
          input = ins,
          characterPartsDir = CustomCharacterRepository.partsDir(appContext),
          sceneImagesDir = CustomSceneRepository.imagesDir(appContext),
        )
      } ?: ImportedCustomPackResult.Error("Could not open selected file.")

      when (result) {
        is ImportedCustomPackResult.CharacterImported -> {
          val list = CustomCharacterRepository.saveTemplate(appContext, result.template)
          _uiState.update {
            it.copy(
              customCharacters = list,
              activeCategory = BottomMenuCategory.CREATE,
              activeSubTool = BottomSubTool.CHARACTERS,
              openCustomListSignal = it.openCustomListSignal + 1,
              statusBannerMessage = "Imported Character: ${result.template.name}",
            )
          }
        }
        is ImportedCustomPackResult.SceneImported -> {
          val list = CustomSceneRepository.saveScene(appContext, result.scene)
          _uiState.update {
            it.copy(
              customScenes = list,
              activeCategory = BottomMenuCategory.CREATE,
              activeSubTool = BottomSubTool.CHARACTERS,
              openCustomListSignal = it.openCustomListSignal + 1,
              statusBannerMessage = "Imported Scene: ${result.scene.name}",
            )
          }
        }
        is ImportedCustomPackResult.Error -> {
          _uiState.update { it.copy(statusBannerMessage = result.message) }
        }
      }
    }
  }

  fun updateCharacterStyle(elementId: String, style: CharacterRigStyle) {
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id == elementId && el.type == StageElementType.CHARACTER) {
            el.copy(rigStyle = style)
          } else el
        },
      )
    }
  }

  fun setCustomPngMode(elementId: String, singleBody: Boolean) {
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id == elementId && el.type == StageElementType.CHARACTER) {
            el.rigStyle.customSpriteSheetPath?.let { CustomSpriteSheetCache.invalidate(it) }
            val crops = if (!singleBody && el.rigStyle.customSpriteCrops.isEmpty()) {
              CustomSpriteSheetCache.defaultGrid4x4Crops()
            } else el.rigStyle.customSpriteCrops
            el.copy(rigStyle = el.rigStyle.copy(customPngAsSingleBody = singleBody, customSpriteCrops = crops))
          } else el
        },
      )
    }
  }

  fun updateCharacterSpriteCrops(elementId: String, crops: List<SpritePartCrop>) {
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id == elementId && el.type == StageElementType.CHARACTER) {
            el.rigStyle.customSpriteSheetPath?.let { CustomSpriteSheetCache.invalidate(it) }
            el.copy(rigStyle = el.rigStyle.copy(customPngAsSingleBody = false, customSpriteCrops = crops))
          } else el
        },
      )
    }
  }

  fun addPropOrVehicle(category: PropCategory) {
    val t = _uiState.value.playheadMs
    val dur = _uiState.value.project.durationMs
    val endMs = if (t == 0L) maxOf(dur, 8_000L) else (t + 6_000L).coerceAtMost(MAX_PROJECT_DURATION_MS)
    val newZ = (_uiState.value.project.elements.maxOfOrNull { it.zOrder } ?: 0) + 1
    val defaultY = when {
      category.isAircraft -> 0.28f
      category.isVehicle -> 0.78f
      else -> 0.56f
    }
    var createdId = ""
    commitProject { proj ->
      val lane = pickLaneForNewElementInProject(proj, t, endMs)
      val el = StageElement(
        name = category.label,
        type = StageElementType.PROP_VEHICLE,
        zOrder = newZ,
        timelineLane = lane,
        startMs = t,
        endMs = endMs,
        propCategory = category,
        autoWheelSpinSpeed = if (category.isVehicle && !category.isAircraft) 1.0f else 0f,
        transformKeyframes = listOf(TransformKeyframe(timeMs = t, x = 0.5f, y = defaultY, scale = 1.0f)),
      )
      createdId = el.id
      proj.copy(elements = proj.elements + el)
    }
    if (createdId.isNotEmpty()) selectElement(createdId)
  }

  fun addTextOverlay(text: String) {
    val t = _uiState.value.playheadMs
    val endMs = (t + 3500L).coerceAtMost(MAX_PROJECT_DURATION_MS)
    val newZ = (_uiState.value.project.elements.maxOfOrNull { it.zOrder } ?: 0) + 1
    var createdId = ""
    commitProject { proj ->
      val lane = pickLaneForNewElementInProject(proj, t, endMs)
      val el = StageElement(
        name = text.take(16).ifBlank { "Title" },
        type = StageElementType.TEXT_OVERLAY,
        zOrder = newZ,
        timelineLane = lane,
        startMs = t,
        endMs = endMs,
        textContent = text.ifBlank { "Dialogue Subtitle" },
        transformKeyframes = listOf(TransformKeyframe(timeMs = t, x = 0.5f, y = 0.16f)),
      )
      createdId = el.id
      proj.copy(elements = proj.elements + el)
    }
    if (createdId.isNotEmpty()) selectElement(createdId)
  }

  fun addParticleLayer(preset: ParticlePreset) {
    val t = _uiState.value.playheadMs
    val endMs = (t + 5000L).coerceAtMost(MAX_PROJECT_DURATION_MS)
    val newZ = (_uiState.value.project.elements.maxOfOrNull { it.zOrder } ?: 0) + 1
    var createdId = ""
    commitProject { proj ->
      val lane = pickLaneForNewElementInProject(proj, t, endMs)
      val el = StageElement(
        name = preset.label,
        type = StageElementType.PARTICLE_FX,
        zOrder = newZ,
        timelineLane = lane,
        startMs = t,
        endMs = endMs,
        particlePreset = preset,
        particleIntensity = 0.75f,
        transformKeyframes = listOf(TransformKeyframe(timeMs = t, x = 0.5f, y = 0.5f)),
      )
      createdId = el.id
      proj.copy(elements = proj.elements + el)
    }
    if (createdId.isNotEmpty()) selectElement(createdId)
  }

  fun addLiveNatureFx(fx: LiveNatureFx) {
    val t = _uiState.value.playheadMs
    val dur = _uiState.value.project.durationMs
    val newZ = (_uiState.value.project.elements.maxOfOrNull { it.zOrder } ?: 0) + 1
    val defaultY = when (fx) {
      LiveNatureFx.FLOWING_WATER, LiveNatureFx.OCEAN_WAVES, LiveNatureFx.RAIN_PUDDLE,
      LiveNatureFx.SWAYING_GRASS, LiveNatureFx.SWIMMING_FISH -> 0.80f
      LiveNatureFx.DRIFTING_CLOUD, LiveNatureFx.CEILING_FAN, LiveNatureFx.TUBE_LIGHT,
      LiveNatureFx.SHINING_SUN, LiveNatureFx.CRESCENT_MOON, LiveNatureFx.TWINKLE_STARS,
      LiveNatureFx.RAINBOW_ARC, LiveNatureFx.FLYING_BIRD_FLOCK, LiveNatureFx.FLYING_KITE,
      LiveNatureFx.CCTV_CAMERA, LiveNatureFx.TEMPLE_BELL, LiveNatureFx.FIREWORK_BURST -> 0.24f
      LiveNatureFx.FIRE_FLAME, LiveNatureFx.CAMPFIRE_WOOD, LiveNatureFx.GAS_BURNER_FLAME,
      LiveNatureFx.BOILING_POT, LiveNatureFx.WATER_FOUNTAIN -> 0.72f
      LiveNatureFx.RISING_SMOKE, LiveNatureFx.STEAM_IRON, LiveNatureFx.WASHING_DRUM -> 0.65f
      else -> 0.50f
    }
    val endMs = if (t == 0L) maxOf(dur, 8_000L) else (t + 5000L).coerceAtMost(MAX_PROJECT_DURATION_MS)
    var createdId = ""
    commitProject { proj ->
      val lane = pickLaneForNewElementInProject(proj, t, endMs)
      val el = StageElement(
        name = fx.label,
        type = StageElementType.LIVE_FX,
        zOrder = newZ,
        timelineLane = lane,
        startMs = t,
        endMs = endMs,
        liveNatureFx = fx,
        fxIntensity = 0.85f,
        transformKeyframes = listOf(TransformKeyframe(timeMs = t, x = 0.5f, y = defaultY)),
      )
      createdId = el.id
      proj.copy(elements = proj.elements + el)
    }
    if (createdId.isNotEmpty()) selectElement(createdId)
  }

  fun updateLiveNatureFxIntensity(intensity: Float) {
    val id = _uiState.value.selectedElementId ?: return
    commitProject(recordUndo = false) { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id == id && el.type == StageElementType.LIVE_FX) {
            el.copy(fxIntensity = intensity.coerceIn(0.2f, 1.5f))
          } else el
        },
      )
    }
  }

  fun updateAutoWheelSpinSpeed(speed: Float) {
    val id = _uiState.value.selectedElementId ?: return
    commitProject(recordUndo = false) { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id == id && el.type == StageElementType.PROP_VEHICLE) {
            el.copy(autoWheelSpinSpeed = speed.coerceIn(-4f, 4f))
          } else el
        },
      )
    }
  }

  fun addStickerLayer(preset: StickerPreset, customLabel: String = "") {
    val t = _uiState.value.playheadMs
    val endMs = (t + 3500L).coerceAtMost(MAX_PROJECT_DURATION_MS)
    val newZ = (_uiState.value.project.elements.maxOfOrNull { it.zOrder } ?: 0) + 1
    var createdId = ""
    commitProject { proj ->
      val lane = pickLaneForNewElementInProject(proj, t, endMs)
      val el = StageElement(
        name = preset.label,
        type = StageElementType.STICKER,
        zOrder = newZ,
        timelineLane = lane,
        startMs = t,
        endMs = endMs,
        stickerPreset = preset,
        textContent = customLabel.ifBlank { "Hello!" },
        transformKeyframes = listOf(TransformKeyframe(timeMs = t, x = 0.5f, y = 0.35f)),
      )
      createdId = el.id
      proj.copy(elements = proj.elements + el)
    }
    if (createdId.isNotEmpty()) selectElement(createdId)
  }

  fun updateSelectedTransitions(
    inTransition: TransitionType? = null,
    outTransition: TransitionType? = null,
    durationMs: Long? = null,
  ) {
    val id = _uiState.value.selectedElementId ?: return
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id) el else el.copy(
            inTransition = inTransition ?: el.inTransition,
            outTransition = outTransition ?: el.outTransition,
            transitionDurationMs = (durationMs ?: el.transitionDurationMs).coerceIn(150L, 2000L),
          )
        },
      )
    }
  }

  fun updateColorFilter(filter: ColorFilterPreset) {
    commitProject { it.copy(colorFilter = filter) }
  }

  fun updateOverlayEffect(overlay: OverlayEffectPreset, intensity: Float? = null) {
    commitProject { proj ->
      proj.copy(
        overlayEffect = overlay,
        overlayIntensity = (intensity ?: proj.overlayIntensity).coerceIn(0f, 1f),
      )
    }
  }

  fun addBackgroundClip(preset: BackgroundPreset, customPath: String? = null) {
    val t = _uiState.value.playheadMs
    val bgAtPlayhead = _uiState.value.project.elements.lastOrNull {
      it.type == StageElementType.BACKGROUND && t in it.startMs..it.endMs
    }
    val startMs = bgAtPlayhead?.endMs ?: t
    val endMs = (startMs + 8_000L).coerceAtMost(MAX_PROJECT_DURATION_MS)
    val minZ = (_uiState.value.project.elements.minOfOrNull { it.zOrder } ?: 0) - 1
    var createdId = ""
    commitProject { proj ->
      val bgLane = bgAtPlayhead?.let { TimelineLanePlanner.resolveElementLanes(proj.elements)[it.id] }
      val lane = pickLaneForNewElementInProject(proj, startMs, endMs, preferredOverride = bgLane)
      val bg = StageElement(
        name = preset.label,
        type = StageElementType.BACKGROUND,
        zOrder = minZ.coerceAtMost(-10),
        timelineLane = lane,
        startMs = startMs,
        endMs = endMs,
        backgroundPreset = preset,
        mediaPath = customPath,
        transformKeyframes = listOf(TransformKeyframe(timeMs = startMs, x = 0.5f, y = 0.5f, scale = 1.0f)),
      )
      createdId = bg.id
      proj.copy(elements = listOf(bg) + proj.elements)
    }
    if (createdId.isNotEmpty()) selectElement(createdId)
  }

  fun setBackgroundPreset(
    preset: BackgroundPreset,
    customPath: String? = null,
    addNewClip: Boolean = false,
  ) {
    if (addNewClip) {
      addBackgroundClip(preset, customPath)
      return
    }
    val t = _uiState.value.playheadMs
    val dur = _uiState.value.project.durationMs
    val selectedId = _uiState.value.selectedElementId
    var targetBgId: String? = null
    commitProject { proj ->
      val selectedBg = proj.elements.firstOrNull { it.id == selectedId && it.type == StageElementType.BACKGROUND }
      val bgAtTime = proj.elements.lastOrNull { it.type == StageElementType.BACKGROUND && t in it.startMs..it.endMs }
      val existingBg = selectedBg ?: bgAtTime
      if (existingBg != null) {
        targetBgId = existingBg.id
        proj.copy(
          elements = proj.elements.map {
            if (it.id == existingBg.id) {
              it.copy(name = preset.label, backgroundPreset = preset, mediaPath = customPath ?: it.mediaPath)
            } else it
          },
        )
      } else {
        val endMs = if (t == 0L) maxOf(dur, 8_000L) else (t + 8_000L).coerceAtMost(MAX_PROJECT_DURATION_MS)
        val lane = pickLaneForNewElementInProject(proj, t, endMs)
        val bg = StageElement(
          name = preset.label,
          type = StageElementType.BACKGROUND,
          zOrder = -10,
          timelineLane = lane,
          startMs = t,
          endMs = endMs,
          backgroundPreset = preset,
          mediaPath = customPath,
          transformKeyframes = listOf(TransformKeyframe(timeMs = t, x = 0.5f, y = 0.5f, scale = 1.0f)),
        )
        targetBgId = bg.id
        proj.copy(elements = listOf(bg) + proj.elements)
      }
    }
    targetBgId?.let { selectElement(it) }
  }

  fun importLocalImage(uri: Uri, targetMode: String) {
    viewModelScope.launch {
      val localPath = copyUriToInternalFile(uri, "img_${UUID.randomUUID()}.png") ?: return@launch
      val displayName = uri.lastPathSegment?.substringAfterLast('/')?.take(28)?.ifBlank { null } ?: when (targetMode) {
        "SPRITE_SHEET" -> "Char Image"
        "BACKGROUND" -> "BG Image"
        "PNG_PROP" -> "Prop Image"
        "PARTICLE_PNG" -> "Particle Image"
        else -> "Saved Photo"
      }
      val saved = withContext(Dispatchers.IO) {
        LocalProjectRepository.saveImageToLibrary(appContext, localPath, displayName)
      }
      val libraryPath = saved?.filePath ?: localPath
      _uiState.update { it.copy(savedImages = LocalProjectRepository.listSavedImages(appContext)) }
      applyLocalImageToProject(libraryPath, targetMode, saved?.label)
    }
  }

  fun reuseSavedImage(asset: SavedImageAsset, targetMode: String) {
    applyLocalImageToProject(asset.filePath, targetMode, asset.label)
  }

  fun deleteSavedImage(assetId: String) {
    viewModelScope.launch(Dispatchers.IO) {
      LocalProjectRepository.deleteSavedImage(appContext, assetId)
      val refreshed = LocalProjectRepository.listSavedImages(appContext)
      _uiState.update { it.copy(savedImages = refreshed) }
    }
  }

  private fun applyLocalImageToProject(localPath: String, targetMode: String, labelOverride: String? = null) {
    val t = _uiState.value.playheadMs
    val dur = _uiState.value.project.durationMs
    val newZ = (_uiState.value.project.elements.maxOfOrNull { it.zOrder } ?: 0) + 1

    when (targetMode) {
      "SPRITE_SHEET" -> {
        val selectedId = _uiState.value.selectedElementId
        val selected = _uiState.value.project.elements.firstOrNull { it.id == selectedId && it.type == StageElementType.CHARACTER }
        CustomSpriteSheetCache.invalidate(localPath)
        val isSingleCutout = CustomSpriteSheetCache.isLikelySingleFullBodyPng(localPath)
        val defaultCrops = CustomSpriteSheetCache.defaultGrid4x4Crops()

        if (selected != null) {
          commitProject { proj ->
            proj.copy(
              elements = proj.elements.map {
                if (it.id == selected.id) {
                  it.copy(
                    rigStyle = it.rigStyle.copy(
                      customSpriteSheetPath = localPath,
                      customPngAsSingleBody = isSingleCutout,
                      customSpriteCrops = it.rigStyle.customSpriteCrops.ifEmpty { defaultCrops },
                    ),
                  )
                } else it
              },
            )
          }
          if (!isSingleCutout) openSpriteSheetEditor(selected.id)
        } else {
          val endMs = if (t == 0L) maxOf(dur, 8_000L) else (t + 6_000L).coerceAtMost(MAX_PROJECT_DURATION_MS)
          var createdId = ""
          commitProject { proj ->
            val lane = pickLaneForNewElementInProject(proj, t, endMs)
            val el = StageElement(
              name = labelOverride ?: if (isSingleCutout) "PNG Character" else "Sprite Rig",
              type = StageElementType.CHARACTER,
              zOrder = newZ,
              timelineLane = lane,
              startMs = t,
              endMs = endMs,
              rigStyle = CharacterPresetCatalog.presets.first().style.copy(
                customSpriteSheetPath = localPath,
                customPngAsSingleBody = isSingleCutout,
                customSpriteCrops = defaultCrops,
              ),
              transformKeyframes = listOf(TransformKeyframe(timeMs = t, x = 0.5f, y = 0.78f)),
            )
            createdId = el.id
            proj.copy(elements = proj.elements + el)
          }
          if (createdId.isNotEmpty()) {
            selectElement(createdId)
            if (!isSingleCutout) openSpriteSheetEditor(createdId)
          }
        }
      }
      "BACKGROUND" -> setBackgroundPreset(BackgroundPreset.CUSTOM_IMAGE, localPath, addNewClip = false)
      "PNG_PROP" -> {
        val endMs = if (t == 0L) maxOf(dur, 8_000L) else (t + 6_000L).coerceAtMost(MAX_PROJECT_DURATION_MS)
        var createdId = ""
        commitProject { proj ->
          val lane = pickLaneForNewElementInProject(proj, t, endMs)
          val el = StageElement(
            name = labelOverride ?: "Custom PNG Prop",
            type = StageElementType.PROP_VEHICLE,
            zOrder = newZ,
            timelineLane = lane,
            startMs = t,
            endMs = endMs,
            propCategory = PropCategory.CUSTOM_PNG,
            mediaPath = localPath,
            transformKeyframes = listOf(TransformKeyframe(timeMs = t, x = 0.5f, y = 0.55f)),
          )
          createdId = el.id
          proj.copy(elements = proj.elements + el)
        }
        if (createdId.isNotEmpty()) selectElement(createdId)
      }
      "PARTICLE_PNG" -> {
        val endMs = (t + 5000L).coerceAtMost(MAX_PROJECT_DURATION_MS)
        var createdId = ""
        commitProject { proj ->
          val lane = pickLaneForNewElementInProject(proj, t, endMs)
          val el = StageElement(
            name = labelOverride ?: "Custom Particle",
            type = StageElementType.PARTICLE_FX,
            zOrder = newZ,
            timelineLane = lane,
            startMs = t,
            endMs = endMs,
            particlePreset = ParticlePreset.SPARKLES,
            particleIntensity = 0.85f,
            mediaPath = localPath,
            transformKeyframes = listOf(TransformKeyframe(timeMs = t, x = 0.5f, y = 0.5f)),
          )
          createdId = el.id
          proj.copy(elements = proj.elements + el)
        }
        if (createdId.isNotEmpty()) selectElement(createdId)
      }
      else -> {
        val endMs = (t + 5000L).coerceAtMost(MAX_PROJECT_DURATION_MS)
        var createdId = ""
        commitProject { proj ->
          val lane = pickLaneForNewElementInProject(proj, t, endMs)
          val el = StageElement(
            name = labelOverride ?: "Photo Layer",
            type = StageElementType.IMAGE_PNG,
            zOrder = newZ,
            timelineLane = lane,
            startMs = t,
            endMs = endMs,
            mediaPath = localPath,
            transformKeyframes = listOf(TransformKeyframe(timeMs = t, x = 0.5f, y = 0.5f)),
          )
          createdId = el.id
          proj.copy(elements = proj.elements + el)
        }
        if (createdId.isNotEmpty()) selectElement(createdId)
      }
    }
  }

  fun importLocalVideo(uri: Uri) {
    viewModelScope.launch {
      val localPath = copyUriToInternalFile(uri, "vid_${UUID.randomUUID()}.mp4") ?: return@launch
      val t = _uiState.value.playheadMs
      val endMs = (t + 5000L).coerceAtMost(MAX_PROJECT_DURATION_MS)
      val newZ = (_uiState.value.project.elements.maxOfOrNull { it.zOrder } ?: 0) + 1
      var createdId = ""
      commitProject { proj ->
        val lane = pickLaneForNewElementInProject(proj, t, endMs)
        val el = StageElement(
          name = "Video Clip",
          type = StageElementType.VIDEO_CLIP,
          zOrder = newZ,
          timelineLane = lane,
          startMs = t,
          endMs = endMs,
          mediaPath = localPath,
          transformKeyframes = listOf(TransformKeyframe(timeMs = t, x = 0.5f, y = 0.5f)),
        )
        createdId = el.id
        proj.copy(elements = proj.elements + el)
      }
      if (createdId.isNotEmpty()) selectElement(createdId)
    }
  }

  private suspend fun copyUriToInternalFile(uri: Uri, filename: String): String? = withContext(Dispatchers.IO) {
    try {
      val dir = LocalProjectRepository.getProjectMediaDir(appContext, _uiState.value.project.id)
      val dest = File(dir, filename)
      appContext.contentResolver.openInputStream(uri)?.use { inp ->
        dest.outputStream().use { out -> inp.copyTo(out) }
      }
      if (dest.exists() && dest.length() > 0L) dest.absolutePath else null
    } catch (_: Exception) {
      null
    }
  }

  // ---- Transform, Keyframes, Rigging, Dual Hand/Leg Actions & IK ----

  fun moveSelectedElementByNormDelta(dxNorm: Float, dyNorm: Float, recordUndo: Boolean = false) {
    val id = _uiState.value.selectedElementId ?: return
    val t = _uiState.value.playheadMs
    val autoKey = _uiState.value.autoKeyframe
    commitProject(recordUndo = recordUndo) { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id || el.locked) el else {
            val defaultY = if (el.type == StageElementType.BACKGROUND) 0.5f else 0.68f
            val minY = if (el.type == StageElementType.BACKGROUND) -0.5f else -0.15f
            val maxY = if (el.type == StageElementType.BACKGROUND) 1.5f else 1.25f
            val existingNear = el.transformKeyframes.firstOrNull { abs(it.timeMs - t) < 40L }
            val curr = TimelineAndCameraMath.evaluateTransform(el.transformKeyframes, t, defaultY = defaultY)
            val newX = (curr.x + dxNorm).coerceIn(-0.65f, 1.65f)
            val newY = (curr.y + dyNorm).coerceIn(minY, maxY)
            if (autoKey) {
              val kf = TransformKeyframe(
                timeMs = existingNear?.timeMs ?: t,
                x = newX,
                y = newY,
                scale = curr.scale,
                rotationDeg = curr.rotationDeg,
                opacity = curr.opacity,
                curve = _uiState.value.selectedCurve,
                flipX = existingNear?.flipX,
              )
              val filtered = el.transformKeyframes.filterNot { abs(it.timeMs - kf.timeMs) < 40L }
              el.copy(transformKeyframes = (filtered + kf).sortedBy { it.timeMs })
            } else if (existingNear != null) {
              // Manual mode: update existing keyframe at playhead without creating any new keyframe
              el.copy(
                transformKeyframes = el.transformKeyframes.map {
                  if (it.id == existingNear.id) it.copy(x = newX, y = newY) else it
                },
              )
            } else if (el.transformKeyframes.isNotEmpty()) {
              // Manual mode: shift the nearest existing keyframe only (no auto-keyframe inserted at playhead)
              val nearest = el.transformKeyframes.minByOrNull { abs(it.timeMs - t) } ?: return@map el
              el.copy(
                transformKeyframes = el.transformKeyframes.map {
                  if (it.id == nearest.id) it.copy(x = (it.x + dxNorm).coerceIn(-0.65f, 1.65f), y = (it.y + dyNorm).coerceIn(minY, maxY)) else it
                },
              )
            } else {
              // Manual mode with empty keyframe list: store static base position at 0ms
              el.copy(
                transformKeyframes = listOf(TransformKeyframe(timeMs = 0L, x = newX, y = newY, scale = curr.scale, rotationDeg = curr.rotationDeg, opacity = curr.opacity)),
              )
            }
          }
        },
      )
    }
  }

  fun setSelectedStagePosition(xNorm: Float? = null, yNorm: Float? = null) {
    val id = _uiState.value.selectedElementId ?: return
    val t = _uiState.value.playheadMs
    val autoKey = _uiState.value.autoKeyframe
    commitProject(recordUndo = false) { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id || el.locked) el else {
            val defaultY = if (el.type == StageElementType.BACKGROUND) 0.5f else 0.68f
            val minY = if (el.type == StageElementType.BACKGROUND) -0.5f else -0.15f
            val maxY = if (el.type == StageElementType.BACKGROUND) 1.5f else 1.25f
            val existingNear = el.transformKeyframes.firstOrNull { abs(it.timeMs - t) < 40L }
            val curr = TimelineAndCameraMath.evaluateTransform(el.transformKeyframes, t, defaultY = defaultY)
            val newX = (xNorm ?: curr.x).coerceIn(-0.65f, 1.65f)
            val newY = (yNorm ?: curr.y).coerceIn(minY, maxY)
            if (autoKey || existingNear != null || el.transformKeyframes.isEmpty()) {
              val kf = TransformKeyframe(
                timeMs = existingNear?.timeMs ?: t,
                x = newX,
                y = newY,
                scale = curr.scale,
                rotationDeg = curr.rotationDeg,
                opacity = curr.opacity,
                curve = _uiState.value.selectedCurve,
                flipX = existingNear?.flipX,
              )
              val filtered = el.transformKeyframes.filterNot { abs(it.timeMs - kf.timeMs) < 40L }
              el.copy(transformKeyframes = (filtered + kf).sortedBy { it.timeMs })
            } else {
              val nearest = el.transformKeyframes.minByOrNull { abs(it.timeMs - t) } ?: return@map el
              el.copy(
                transformKeyframes = el.transformKeyframes.map {
                  if (it.id == nearest.id) {
                    it.copy(
                      x = (xNorm ?: it.x).coerceIn(-0.65f, 1.65f),
                      y = (yNorm ?: it.y).coerceIn(minY, maxY),
                    )
                  } else it
                },
              )
            }
          }
        },
      )
    }
  }

  fun updateSelectedTransform(
    scale: Float? = null,
    rotationDeg: Float? = null,
    opacity: Float? = null,
    recordUndo: Boolean = true,
  ) {
    val id = _uiState.value.selectedElementId ?: return
    val t = _uiState.value.playheadMs
    val autoKey = _uiState.value.autoKeyframe
    commitProject(recordUndo = recordUndo) { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id) el else {
            val defaultY = if (el.type == StageElementType.BACKGROUND) 0.5f else 0.68f
            val existingNear = el.transformKeyframes.firstOrNull { abs(it.timeMs - t) < 40L }
            val curr = TimelineAndCameraMath.evaluateTransform(el.transformKeyframes, t, defaultY = defaultY)
            val updatedTfEl = if (autoKey || existingNear != null || el.transformKeyframes.isEmpty()) {
              val updatedKf = TransformKeyframe(
                timeMs = existingNear?.timeMs ?: t,
                x = curr.x,
                y = curr.y,
                scale = (scale ?: curr.scale).coerceIn(0.05f, 12.0f),
                rotationDeg = rotationDeg ?: curr.rotationDeg,
                opacity = (opacity ?: curr.opacity).coerceIn(0f, 1f),
                curve = _uiState.value.selectedCurve,
                flipX = existingNear?.flipX,
              )
              val filtered = el.transformKeyframes.filterNot { abs(it.timeMs - updatedKf.timeMs) < 40L }
              el.copy(transformKeyframes = (filtered + updatedKf).sortedBy { it.timeMs })
            } else {
              val nearest = el.transformKeyframes.minByOrNull { abs(it.timeMs - t) } ?: return@map el
              el.copy(
                transformKeyframes = el.transformKeyframes.map {
                  if (it.id == nearest.id) it.copy(
                    scale = (scale ?: it.scale).coerceIn(0.05f, 12.0f),
                    rotationDeg = rotationDeg ?: it.rotationDeg,
                    opacity = (opacity ?: it.opacity).coerceIn(0f, 1f),
                  ) else it
                },
              )
            }
            if (scale != null) {
              val activeLink = TimelineAndCameraMath.evaluateLinkAtTime(el.linkKeyframes, t)
              val parentEl = activeLink?.parentId?.let { pid -> proj.elements.firstOrNull { it.id == pid } }
              if (activeLink != null && activeLink.parentId != null && parentEl != null) {
                val pEval = TimelineAndCameraMath.evaluateTransform(parentEl.transformKeyframes, t)
                val pHeight = if (parentEl.type == StageElementType.CHARACTER && activeLink.attachBone in setOf(AttachBone.HAND_L, AttachBone.HAND_R, AttachBone.HEAD, AttachBone.TORSO)) {
                  parentEl.rigStyle.heightFactor.coerceIn(0.4f, 1.8f)
                } else 1f
                val effParentScale = (pEval.scale * pHeight).coerceAtLeast(0.05f)
                val nextOffsetScale = (scale / effParentScale).coerceIn(0.08f, 4.0f)
                val updatedLinks = updatedTfEl.linkKeyframes.map { lk ->
                  if (lk.id == activeLink.id) lk.copy(offsetScale = nextOffsetScale) else lk
                }
                updatedTfEl.copy(linkKeyframes = updatedLinks)
              } else updatedTfEl
            } else updatedTfEl
          }
        },
      )
    }
  }

  fun rotateSelectedElementBy(deltaDeg: Float) {
    val id = _uiState.value.selectedElementId ?: return
    val el = _uiState.value.project.elements.firstOrNull { it.id == id } ?: return
    val curr = TimelineAndCameraMath.evaluateTransform(el.transformKeyframes, _uiState.value.playheadMs)
    updateSelectedTransform(rotationDeg = curr.rotationDeg + deltaDeg)
  }

  fun addTransformKeyframeAtPlayhead() {
    val t = _uiState.value.playheadMs
    val id = _uiState.value.selectedElementId
    if (id == null) {
      val audioId = _uiState.value.selectedAudioTrackId
      if (audioId != null) {
        val tr = _uiState.value.project.audioTracks.firstOrNull { it.id == audioId }
        if (tr != null) {
          addAudioVolumeKeyframe(tr.id, tr.volume)
          return
        }
      }
      val cam = TimelineAndCameraMath.evaluateCamera(_uiState.value.project.cameraKeyframes, t)
      updateCameraKeyframeAtPlayhead(panX = cam.panX, panY = cam.panY, zoom = cam.zoom, shake = 0f, forceCreate = true)
      _uiState.update { it.copy(statusBannerMessage = "Camera keyframe added") }
      return
    }
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id) el else {
            val defaultY = if (el.type == StageElementType.BACKGROUND) 0.5f else 0.68f
            val curr = TimelineAndCameraMath.evaluateTransform(el.transformKeyframes, t, defaultY = defaultY)
            val existingNear = el.transformKeyframes.firstOrNull { abs(it.timeMs - t) < 35L }
            val kf = TransformKeyframe(
              timeMs = t,
              x = curr.x,
              y = curr.y,
              scale = curr.scale,
              rotationDeg = curr.rotationDeg,
              opacity = curr.opacity,
              curve = _uiState.value.selectedCurve,
              flipX = existingNear?.flipX ?: curr.flipX,
            )
            val filtered = el.transformKeyframes.filterNot { abs(it.timeMs - t) < 35L }
            el.copy(transformKeyframes = (filtered + kf).sortedBy { it.timeMs })
          }
        },
      )
    }
    _uiState.update { it.copy(statusBannerMessage = "Keyframe added") }
  }

  fun copyTransformKeyframeAtPlayhead() {
    val id = _uiState.value.selectedElementId ?: return
    val el = _uiState.value.project.elements.firstOrNull { it.id == id } ?: return
    val t = _uiState.value.playheadMs
    val eval = TimelineAndCameraMath.evaluateTransform(el.transformKeyframes, t)
    val evalFlip = el.transformKeyframes.firstOrNull { abs(it.timeMs - t) < 35L }?.flipX
      ?: TimelineAndCameraMath.evaluateFlipX(el.transformKeyframes, t, el.flipX)
    _uiState.update {
      it.copy(
        copiedTransformKeyframe = TransformKeyframe(
          timeMs = t,
          x = eval.x,
          y = eval.y,
          scale = eval.scale,
          rotationDeg = eval.rotationDeg,
          opacity = eval.opacity,
          curve = it.selectedCurve,
          flipX = evalFlip,
        ),
      )
    }
  }

  fun pasteTransformKeyframeAtPlayhead() {
    val copied = _uiState.value.copiedTransformKeyframe ?: return
    val id = _uiState.value.selectedElementId ?: return
    val t = _uiState.value.playheadMs
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id) el else {
            val filtered = el.transformKeyframes.filterNot { abs(it.timeMs - t) < 35L }
            val pasted = copied.copy(id = UUID.randomUUID().toString(), timeMs = t)
            el.copy(transformKeyframes = (filtered + pasted).sortedBy { it.timeMs })
          }
        },
      )
    }
  }

  private fun keyframeDeleteToleranceMs(): Long {
    val pxPerSec = _uiState.value.timelineZoomPxPerSec.coerceAtLeast(24f)
    return ((22f / pxPerSec) * 1000f).toLong().coerceIn(140L, 480L)
  }

  private fun <T> removeClosestKeyframe(
    list: List<T>,
    targetMs: Long,
    toleranceMs: Long,
    keepAtLeastOne: Boolean,
    timeOf: (T) -> Long,
  ): Pair<List<T>, Boolean> {
    if (list.isEmpty()) return list to false
    if (keepAtLeastOne && list.size <= 1) return list to false
    val closest = list.withIndex().minByOrNull { abs(timeOf(it.value) - targetMs) } ?: return list to false
    if (abs(timeOf(closest.value) - targetMs) > toleranceMs) return list to false
    return list.filterIndexed { idx, _ -> idx != closest.index } to true
  }

  fun hasDeletableKeyframeAtPlayhead(state: StudioUiState = _uiState.value): Boolean {
    val targetMs = state.selectedKeyframeTimeMs ?: state.playheadMs
    val tol = ((22f / state.timelineZoomPxPerSec.coerceAtLeast(24f)) * 1000f).toLong().coerceIn(140L, 480L)
    val elId = state.selectedElementId
    if (elId == null) {
      val audioId = state.selectedAudioTrackId
      if (audioId != null) {
        val tr = state.project.audioTracks.firstOrNull { it.id == audioId } ?: return false
        val rel = (targetMs - tr.startMs).coerceAtLeast(0L)
        return tr.volumeEnvelope.any { abs(it.timeMs - rel) <= tol }
      }
      return state.project.cameraKeyframes.any { abs(it.timeMs - targetMs) <= tol }
    }
    val el = state.project.elements.firstOrNull { it.id == elId } ?: return false
    return el.transformKeyframes.any { abs(it.timeMs - targetMs) <= tol } ||
      el.actionKeyframes.any { abs(it.timeMs - targetMs) <= tol } ||
      el.upperActionKeyframes.any { abs(it.timeMs - targetMs) <= tol } ||
      el.lowerActionKeyframes.any { abs(it.timeMs - targetMs) <= tol } ||
      el.poseKeyframes.any { abs(it.timeMs - targetMs) <= tol } ||
      el.linkKeyframes.any { abs(it.timeMs - targetMs) <= tol } ||
      el.expressionKeyframes.any { abs(it.timeMs - targetMs) <= tol }
  }

  fun deleteSelectedKeyframeOrElement() {
    if (hasDeletableKeyframeAtPlayhead()) {
      deleteKeyframeNearPlayhead(fromClipDeleteButton = true)
    } else {
      deleteSelectedElement()
    }
  }

  fun deleteKeyframeNearPlayhead(fromClipDeleteButton: Boolean = false) {
    val t = _uiState.value.selectedKeyframeTimeMs ?: _uiState.value.playheadMs
    val tol = keyframeDeleteToleranceMs()
    val id = _uiState.value.selectedElementId
    var deletedAny = false

    if (id == null) {
      val audioId = _uiState.value.selectedAudioTrackId
      if (audioId != null) {
        commitProject { proj ->
          proj.copy(
            audioTracks = proj.audioTracks.map { tr ->
              if (tr.id != audioId) tr else {
                val rel = (t - tr.startMs).coerceAtLeast(0L)
                val (nextEnv, removed) = removeClosestKeyframe(tr.volumeEnvelope, rel, tol, false) { it.timeMs }
                if (removed) deletedAny = true
                tr.copy(volumeEnvelope = nextEnv)
              }
            },
          )
        }
      } else {
        commitProject { proj ->
          val (nextCam, removed) = removeClosestKeyframe(proj.cameraKeyframes, t, tol, false) { it.timeMs }
          if (removed) deletedAny = true
          proj.copy(cameraKeyframes = nextCam)
        }
      }
      _uiState.update {
        it.copy(
          selectedKeyframeTimeMs = null,
          statusBannerMessage = if (deletedAny) "Keyframe deleted" else "No deletable keyframe at playhead",
        )
      }
      return
    }

    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id) el else {
            val (tfs, d1) = removeClosestKeyframe(el.transformKeyframes, t, tol, false) { it.timeMs }
            val (acts, d2) = removeClosestKeyframe(el.actionKeyframes, t, tol, false) { it.timeMs }
            val (uActs, d3) = removeClosestKeyframe(el.upperActionKeyframes, t, tol, false) { it.timeMs }
            val (lActs, d4) = removeClosestKeyframe(el.lowerActionKeyframes, t, tol, false) { it.timeMs }
            val (poses, d5) = removeClosestKeyframe(el.poseKeyframes, t, tol, false) { it.timeMs }
            val (links, d6) = removeClosestKeyframe(el.linkKeyframes, t, tol, false) { it.timeMs }
            val (exprs, d7) = removeClosestKeyframe(el.expressionKeyframes, t, tol, false) { it.timeMs }
            if (d1 || d2 || d3 || d4 || d5 || d6 || d7) deletedAny = true
            el.copy(
              transformKeyframes = tfs,
              actionKeyframes = acts,
              upperActionKeyframes = uActs,
              lowerActionKeyframes = lActs,
              poseKeyframes = poses,
              linkKeyframes = links,
              expressionKeyframes = exprs,
            )
          }
        },
      )
    }
    _uiState.update {
      it.copy(
        selectedKeyframeTimeMs = null,
        statusBannerMessage = when {
          deletedAny && fromClipDeleteButton -> "Keyframe deleted (tap Del again to remove clip)"
          deletedAny -> "Keyframe deleted"
          else -> "No keyframe at playhead"
        },
      )
    }
  }

  fun jumpToPrevKeyframe() {
    val t = _uiState.value.playheadMs
    val times = collectSelectedKeyframeTimes()
    val prev = times.lastOrNull { it < t - 25L } ?: 0L
    seekTo(prev)
  }

  fun jumpToNextKeyframe() {
    val t = _uiState.value.playheadMs
    val times = collectSelectedKeyframeTimes()
    val next = times.firstOrNull { it > t + 25L } ?: _uiState.value.project.durationMs
    seekTo(next)
  }

  private fun collectSelectedKeyframeTimes(): List<Long> {
    val proj = _uiState.value.project
    val el = proj.elements.firstOrNull { it.id == _uiState.value.selectedElementId }
    val raw = if (el != null) {
      el.transformKeyframes.map { it.timeMs } +
        el.actionKeyframes.map { it.timeMs } +
        el.upperActionKeyframes.map { it.timeMs } +
        el.lowerActionKeyframes.map { it.timeMs } +
        el.poseKeyframes.map { it.timeMs } +
        el.linkKeyframes.map { it.timeMs }
    } else {
      proj.cameraKeyframes.map { it.timeMs }
    }
    return raw.distinct().sorted()
  }

  fun dragCharacterBoneIK(
    elementId: String,
    boneId: BoneId,
    dxPx: Float,
    dyPx: Float,
    charHeightPx: Float,
    currentPose: SkeletonPose,
    rigWorld: EvaluatedRigWorld,
  ) {
    val t = _uiState.value.playheadMs
    val el = _uiState.value.project.elements.firstOrNull { it.id == elementId } ?: return
    val newPose = ChromaToonsRigEngine.applyBoneDragIK(
      currentPose = currentPose,
      draggedBone = boneId,
      targetStageDeltaX = dxPx,
      targetStageDeltaY = dyPx,
      charHeightPx = charHeightPx,
      flipX = el.flipX,
      rigWorld = rigWorld,
      bodyForm = el.rigStyle.bodyForm,
      creatureSpecies = el.rigStyle.creatureSpecies,
      bodyBuild = el.rigStyle.bodyBuild,
    )
    // Only record the dragged limb chain so untouched actions on other limbs continue animating!
    val affectedBones = ChromaToonsRigEngine.bonesForDraggedBone(boneId)
    val autoKey = _uiState.value.autoKeyframe
    val existingNear = el.poseKeyframes.firstOrNull { abs(it.timeMs - t) < 40L }
    val targetKf = if (autoKey || existingNear != null || el.poseKeyframes.isEmpty()) {
      existingNear
    } else {
      el.poseKeyframes.minByOrNull { abs(it.timeMs - t) }
    }
    val targetTime = targetKf?.timeMs ?: if (autoKey) t else el.startMs
    val mergedAngles = (targetKf?.boneAngles ?: emptyMap()).toMutableMap()
    affectedBones.forEach { b -> mergedAngles[b] = newPose.angleFor(b) }
    val poseKf = PoseKeyframe(
      timeMs = targetTime,
      boneAngles = mergedAngles,
      hipOffsetX = if (boneId == BoneId.TORSO) newPose.hipOffsetX else (targetKf?.hipOffsetX ?: 0f),
      hipOffsetY = if (boneId == BoneId.TORSO) newPose.hipOffsetY else (targetKf?.hipOffsetY ?: 0f),
      curve = targetKf?.curve ?: _uiState.value.selectedCurve,
    )
    commitProject(recordUndo = false) { proj ->
      proj.copy(
        elements = proj.elements.map { item ->
          if (item.id != elementId) item else {
            val filtered = item.poseKeyframes.filterNot { abs(it.timeMs - poseKf.timeMs) < 40L }
            item.copy(poseKeyframes = (filtered + poseKf).sortedBy { it.timeMs })
          }
        },
      )
    }
  }

  fun setSelectedBoneRotationDeg(angleDeg: Float) {
    val id = _uiState.value.selectedElementId ?: return
    val bone = _uiState.value.selectedBone ?: return
    val t = _uiState.value.playheadMs
    val autoKey = _uiState.value.autoKeyframe
    val clamped = angleDeg.coerceIn(-180f, 180f)
    commitProject(recordUndo = false) { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id || el.type != StageElementType.CHARACTER) el else {
            val existingNear = el.poseKeyframes.firstOrNull { abs(it.timeMs - t) < 40L }
            val targetKf = if (autoKey || existingNear != null || el.poseKeyframes.isEmpty()) {
              existingNear
            } else {
              el.poseKeyframes.minByOrNull { abs(it.timeMs - t) }
            }
            val targetTime = targetKf?.timeMs ?: if (autoKey) t else el.startMs
            val mergedAngles = (targetKf?.boneAngles ?: emptyMap()).toMutableMap()
            mergedAngles[bone] = clamped
            val poseKf = PoseKeyframe(
              timeMs = targetTime,
              boneAngles = mergedAngles,
              hipOffsetX = targetKf?.hipOffsetX ?: 0f,
              hipOffsetY = targetKf?.hipOffsetY ?: 0f,
              curve = targetKf?.curve ?: _uiState.value.selectedCurve,
            )
            val filtered = el.poseKeyframes.filterNot { abs(it.timeMs - poseKf.timeMs) < 40L }
            el.copy(poseKeyframes = (filtered + poseKf).sortedBy { it.timeMs })
          }
        },
      )
    }
  }

  fun nudgeSelectedBonePositionX(moveRight: Boolean, stepRatio: Float = 0.004f) {
    val id = _uiState.value.selectedElementId ?: return
    val bone = _uiState.value.selectedBone ?: return
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { item ->
          if (item.id != id || item.type != StageElementType.CHARACTER) item else {
            val visualSign = if (item.flipX) -1f else 1f
            val cur = item.boneXOffsets[bone] ?: 0f
            val next = (cur + (if (moveRight) stepRatio else -stepRatio) * visualSign).coerceIn(-0.35f, 0.35f)
            val updated = item.boneXOffsets.toMutableMap()
            if (abs(next) < 0.002f) updated.remove(bone) else updated[bone] = next
            item.copy(boneXOffsets = updated)
          }
        },
      )
    }
  }

  fun resetSelectedBonePositionX() {
    val id = _uiState.value.selectedElementId ?: return
    val bone = _uiState.value.selectedBone ?: return
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { item ->
          if (item.id != id || item.type != StageElementType.CHARACTER || !item.boneXOffsets.containsKey(bone)) item else {
            item.copy(boneXOffsets = item.boneXOffsets - bone)
          }
        },
      )
    }
  }

  fun nudgeSelectedBonePositionY(moveDown: Boolean, stepRatio: Float = 0.004f) {
    val id = _uiState.value.selectedElementId ?: return
    val bone = _uiState.value.selectedBone ?: return
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { item ->
          if (item.id != id || item.type != StageElementType.CHARACTER) item else {
            val visualSign = if (item.flipY) -1f else 1f
            val cur = item.boneYOffsets[bone] ?: 0f
            val next = (cur + (if (moveDown) stepRatio else -stepRatio) * visualSign).coerceIn(-0.45f, 0.45f)
            val updated = item.boneYOffsets.toMutableMap()
            if (abs(next) < 0.002f) updated.remove(bone) else updated[bone] = next
            item.copy(boneYOffsets = updated)
          }
        },
      )
    }
  }

  fun resetSelectedBonePositionY() {
    val id = _uiState.value.selectedElementId ?: return
    val bone = _uiState.value.selectedBone ?: return
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { item ->
          if (item.id != id || item.type != StageElementType.CHARACTER || !item.boneYOffsets.containsKey(bone)) item else {
            item.copy(boneYOffsets = item.boneYOffsets - bone)
          }
        },
      )
    }
  }

  fun clearCustomIkPoseAtPlayhead() {
    val id = _uiState.value.selectedElementId ?: return
    val t = _uiState.value.playheadMs
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id) el else {
            el.copy(poseKeyframes = el.poseKeyframes.filterNot { abs(it.timeMs - t) < 80L })
          }
        },
      )
    }
  }

  /**
   * Applies a full-body preset, clears conflicting Upper/Lower & manual IK overrides at this timestamp,
   * and sets a non-zero phaseOffsetMs when paused so cyclic actions show an immediate dynamic pose.
   */
  fun applyCharacterAction(action: CharacterAction) {
    val id = _uiState.value.selectedElementId ?: return
    val t = _uiState.value.playheadMs
    val autoKey = _uiState.value.autoKeyframe
    val phaseOffset = if (_uiState.value.isPlaying) 0L else (action.cycleMs / 4L)
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id || el.type != StageElementType.CHARACTER) el else {
            val isSingleDefaultIdle = action != CharacterAction.IDLE &&
              el.actionKeyframes.size == 1 &&
              el.actionKeyframes.first().action == CharacterAction.IDLE &&
              el.actionKeyframes.first().phaseOffsetMs == 0L
            val nearAction = if (isSingleDefaultIdle) null
              else el.actionKeyframes.filter { abs(it.timeMs - t) <= 180L }.minByOrNull { abs(it.timeMs - t) }
            val targetTime = when {
              isSingleDefaultIdle -> el.startMs
              nearAction != null -> nearAction.timeMs
              autoKey -> t
              el.actionKeyframes.isNotEmpty() -> el.actionKeyframes.minByOrNull { abs(it.timeMs - t) }!!.timeMs
              else -> el.startMs
            }
            val filteredFull = if (isSingleDefaultIdle) emptyList()
              else el.actionKeyframes.filterNot { abs(it.timeMs - targetTime) <= 180L }
            val nextUpper = if (autoKey) {
              val filteredUpper = el.upperActionKeyframes.filterNot { abs(it.timeMs - targetTime) <= 180L }
              (filteredUpper + UpperActionKeyframe(timeMs = targetTime, action = UpperBodyAction.INHERIT_FULL)).sortedBy { it.timeMs }
            } else {
              el.upperActionKeyframes.map {
                if (abs(it.timeMs - targetTime) <= 180L) it.copy(action = UpperBodyAction.INHERIT_FULL) else it
              }
            }
            val nextLower = if (autoKey) {
              val filteredLower = el.lowerActionKeyframes.filterNot { abs(it.timeMs - targetTime) <= 180L }
              (filteredLower + LowerActionKeyframe(timeMs = targetTime, action = LowerBodyAction.INHERIT_FULL)).sortedBy { it.timeMs }
            } else {
              el.lowerActionKeyframes.map {
                if (abs(it.timeMs - targetTime) <= 180L) it.copy(action = LowerBodyAction.INHERIT_FULL) else it
              }
            }
            val cleanedPoses = el.poseKeyframes.mapNotNull { pk ->
              if (abs(pk.timeMs - targetTime) <= 180L) null
              else {
                val rem = pk.boneAngles.filterKeys { b ->
                  b !in ChromaToonsRigEngine.UPPER_BODY_BONES && b !in ChromaToonsRigEngine.LOWER_BODY_BONES
                }
                if (rem.isEmpty() && pk.hipOffsetX == 0f && pk.hipOffsetY == 0f) null
                else pk.copy(boneAngles = rem)
              }
            }
            el.copy(
              actionKeyframes = (filteredFull + ActionKeyframe(timeMs = targetTime, action = action, phaseOffsetMs = phaseOffset)).sortedBy { it.timeMs },
              upperActionKeyframes = nextUpper,
              lowerActionKeyframes = nextLower,
              poseKeyframes = cleanedPoses,
            )
          }
        },
      )
    }
  }

  /**
   * Sets ONLY Hands/Arms Upper-Body action at playhead while preserving current Legs/Lower-Body action & leg IK!
   */
  fun setUpperBodyAction(action: UpperBodyAction) {
    val id = _uiState.value.selectedElementId ?: return
    val t = _uiState.value.playheadMs
    val autoKey = _uiState.value.autoKeyframe
    val phaseOffset = if (_uiState.value.isPlaying) 0L else (action.cycleMs / 4L)
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id || el.type != StageElementType.CHARACTER) el else {
            val nearUpper = el.upperActionKeyframes.filter { abs(it.timeMs - t) <= 180L }.minByOrNull { abs(it.timeMs - t) }
            val targetTime = when {
              nearUpper != null -> nearUpper.timeMs
              autoKey -> t
              el.upperActionKeyframes.isNotEmpty() -> el.upperActionKeyframes.minByOrNull { abs(it.timeMs - t) }!!.timeMs
              else -> el.startMs
            }
            val filtered = el.upperActionKeyframes.filterNot { abs(it.timeMs - targetTime) <= 180L }
            val cleanedPoses = el.poseKeyframes.mapNotNull { pk ->
              if (abs(pk.timeMs - targetTime) > 180L) pk
              else {
                val rem = pk.boneAngles.filterKeys { it !in ChromaToonsRigEngine.UPPER_BODY_BONES }
                if (rem.isEmpty() && pk.hipOffsetX == 0f && pk.hipOffsetY == 0f) null else pk.copy(boneAngles = rem)
              }
            }
            el.copy(
              upperActionKeyframes = (filtered + UpperActionKeyframe(timeMs = targetTime, action = action, phaseOffsetMs = phaseOffset)).sortedBy { it.timeMs },
              poseKeyframes = cleanedPoses,
            )
          }
        },
      )
    }
  }

  /**
   * Sets ONLY Legs/Feet Lower-Body action at playhead while preserving current Hands/Arms action & arm IK!
   */
  fun setLowerBodyAction(action: LowerBodyAction) {
    val id = _uiState.value.selectedElementId ?: return
    val t = _uiState.value.playheadMs
    val autoKey = _uiState.value.autoKeyframe
    val phaseOffset = if (_uiState.value.isPlaying) 0L else (action.cycleMs / 4L)
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id || el.type != StageElementType.CHARACTER) el else {
            val nearLower = el.lowerActionKeyframes.filter { abs(it.timeMs - t) <= 180L }.minByOrNull { abs(it.timeMs - t) }
            val targetTime = when {
              nearLower != null -> nearLower.timeMs
              autoKey -> t
              el.lowerActionKeyframes.isNotEmpty() -> el.lowerActionKeyframes.minByOrNull { abs(it.timeMs - t) }!!.timeMs
              else -> el.startMs
            }
            val filtered = el.lowerActionKeyframes.filterNot { abs(it.timeMs - targetTime) <= 180L }
            val cleanedPoses = el.poseKeyframes.mapNotNull { pk ->
              if (abs(pk.timeMs - targetTime) > 180L) pk
              else {
                val rem = pk.boneAngles.filterKeys { it !in ChromaToonsRigEngine.LOWER_BODY_BONES }
                if (rem.isEmpty() && pk.hipOffsetX == 0f && pk.hipOffsetY == 0f) null else pk.copy(boneAngles = rem)
              }
            }
            el.copy(
              lowerActionKeyframes = (filtered + LowerActionKeyframe(timeMs = targetTime, action = action, phaseOffsetMs = phaseOffset)).sortedBy { it.timeMs },
              poseKeyframes = cleanedPoses,
            )
          }
        },
      )
    }
  }

  fun applyCharacterExpression(expression: FacialExpression) {
    val id = _uiState.value.selectedElementId ?: return
    val t = _uiState.value.playheadMs
    val autoKey = _uiState.value.autoKeyframe
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id || el.type != StageElementType.CHARACTER) el else {
            val nearExp = el.expressionKeyframes.filter { abs(it.timeMs - t) <= 180L }.minByOrNull { abs(it.timeMs - t) }
            val targetTime = when {
              nearExp != null -> nearExp.timeMs
              autoKey -> t
              el.expressionKeyframes.isNotEmpty() -> el.expressionKeyframes.minByOrNull { abs(it.timeMs - t) }!!.timeMs
              else -> el.startMs
            }
            val filtered = el.expressionKeyframes.filterNot { abs(it.timeMs - targetTime) <= 180L }
            val kf = ExpressionKeyframe(timeMs = targetTime, expression = expression)
            el.copy(expressionKeyframes = (filtered + kf).sortedBy { it.timeMs })
          }
        },
      )
    }
  }

  fun toggleFlipX() {
    val id = _uiState.value.selectedElementId ?: return
    val t = _uiState.value.playheadMs
    val autoKey = _uiState.value.autoKeyframe
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id) el else {
            val currentFlip = TimelineAndCameraMath.evaluateFlipX(el.transformKeyframes, t, el.flipX)
            val nextFlip = !currentFlip
            val isSingleAtStart = el.transformKeyframes.size <= 1 && t <= el.startMs + 40L
            if (isSingleAtStart) {
              val updatedTfs = if (el.transformKeyframes.isEmpty()) {
                listOf(TransformKeyframe(timeMs = el.startMs, y = if (el.type == StageElementType.BACKGROUND) 0.5f else 0.68f, flipX = nextFlip))
              } else {
                el.transformKeyframes.map { it.copy(flipX = nextFlip) }
              }
              el.copy(flipX = nextFlip, transformKeyframes = updatedTfs)
            } else if (!autoKey) {
              val sorted = el.transformKeyframes.sortedBy { it.timeMs }
              val existingNear = sorted.firstOrNull { abs(it.timeMs - t) < 40L }
              val targetKf = existingNear ?: sorted.minByOrNull { abs(it.timeMs - t) }
              if (targetKf == null) {
                val defaultY = if (el.type == StageElementType.BACKGROUND) 0.5f else 0.68f
                el.copy(
                  flipX = nextFlip,
                  transformKeyframes = listOf(TransformKeyframe(timeMs = el.startMs, y = defaultY, flipX = nextFlip)),
                )
              } else {
                val updatedTfs = el.transformKeyframes.map {
                  if (it.id == targetKf.id) it.copy(flipX = nextFlip) else it
                }
                el.copy(
                  flipX = if (el.transformKeyframes.size == 1) nextFlip else el.flipX,
                  transformKeyframes = updatedTfs,
                )
              }
            } else {
              val defaultY = if (el.type == StageElementType.BACKGROUND) 0.5f else 0.68f
              val curr = TimelineAndCameraMath.evaluateTransform(el.transformKeyframes, t, defaultY = defaultY)
              val sorted = el.transformKeyframes.sortedBy { it.timeMs }
              val existingNear = sorted.firstOrNull { abs(it.timeMs - t) < 40L }
              // Anchor earliest keyframe before t so flipping at t never flips earlier keyframes backwards
              val seeded = sorted.mapIndexed { idx, kf ->
                if (idx == 0 && kf.timeMs < t - 40L && kf.flipX == null) kf.copy(flipX = el.flipX) else kf
              }
              val kfTime = existingNear?.timeMs ?: t
              val updatedKf = if (existingNear != null) {
                existingNear.copy(flipX = nextFlip)
              } else {
                TransformKeyframe(
                  timeMs = kfTime,
                  x = curr.x,
                  y = curr.y,
                  scale = curr.scale,
                  rotationDeg = curr.rotationDeg,
                  opacity = curr.opacity,
                  curve = _uiState.value.selectedCurve,
                  flipX = nextFlip,
                )
              }
              val filtered = seeded.filterNot { abs(it.timeMs - kfTime) < 40L }
              el.copy(transformKeyframes = (filtered + updatedKf).sortedBy { it.timeMs })
            }
          }
        },
      )
    }
  }

  fun setSelectedFrontView(isFront: Boolean? = null) {
    val id = _uiState.value.selectedElementId ?: return
    val currentEl = _uiState.value.project.elements.firstOrNull { it.id == id } ?: return
    if (currentEl.type == StageElementType.CHARACTER) {
      return
    }
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id) el else when (el.type) {
            StageElementType.PROP_VEHICLE -> {
              val next = isFront ?: !el.isFrontView
              el.copy(isFrontView = next)
            }
            else -> el
          }
        },
      )
    }
  }

  fun updateSelectedTintColor(tintHex: Long) {
    val id = _uiState.value.selectedElementId ?: return
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id == id) el.copy(colorTintHex = tintHex) else el
        },
      )
    }
  }

  fun toggleAutoBlink() {
    val id = _uiState.value.selectedElementId ?: return
    commitProject { proj ->
      proj.copy(elements = proj.elements.map { if (it.id == id) it.copy(autoBlink = !it.autoBlink) else it })
    }
  }

  fun triggerManualBlink() {
    val id = _uiState.value.selectedElementId ?: return
    val until = _uiState.value.playheadMs + 180L
    _uiState.update { state ->
      state.copy(
        project = state.project.copy(
          elements = state.project.elements.map {
            if (it.id == id) it.copy(manualBlinkUntilMs = until) else it
          },
        ),
      )
    }
  }

  fun changeZOrder(delta: Int) {
    val id = _uiState.value.selectedElementId ?: return
    if (delta == 0) return
    var nextLaneResult: Int? = null
    commitProject { proj ->
      val laneMap = TimelineLanePlanner.resolveElementLanes(proj.elements)
      val maxLane = laneMap.values.maxOrNull() ?: 0
      val currentLane = laneMap[id] ?: return@commitProject proj
      // delta > 0 = bring forward (UP toward lane 0); delta < 0 = send backward (DOWN toward maxLane)
      val targetLane = (currentLane - delta).coerceIn(0, maxLane)
      if (targetLane == currentLane) return@commitProject proj

      val movingEl = proj.elements.firstOrNull { it.id == id } ?: return@commitProject proj
      val others = proj.elements.filter { it.id != id }
      val targetOverlaps = others.any {
        (laneMap[it.id] ?: 0) == targetLane &&
          TimelineLanePlanner.overlaps(it.startMs, it.endMs, movingEl.startMs, movingEl.endMs)
      }

      val reassigned = proj.elements.map { el ->
        val oldLane = laneMap[el.id] ?: 0
        when {
          el.id == id -> el.copy(timelineLane = targetLane)
          !targetOverlaps -> el.copy(timelineLane = oldLane)
          delta > 0 && oldLane in targetLane until currentLane -> el.copy(timelineLane = oldLane + 1)
          delta < 0 && oldLane in (currentLane + 1)..targetLane -> el.copy(timelineLane = oldLane - 1)
          else -> el.copy(timelineLane = oldLane)
        }
      }
      val synced = TimelineLanePlanner.syncZOrdersFromLanes(reassigned)
      nextLaneResult = synced.firstOrNull { it.id == id }?.timelineLane
      proj.copy(elements = synced)
    }
    nextLaneResult?.let { lane ->
      _uiState.update { it.copy(selectedTimelineLane = lane) }
    }
  }

  fun changeSelectedBoneZOrder(delta: Int) {
    val id = _uiState.value.selectedElementId ?: return
    val bone = _uiState.value.selectedBone ?: return
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id || el.type != StageElementType.CHARACTER) el else {
            val cur = el.boneZOffsets[bone] ?: 0
            val next = (cur + delta).coerceIn(-10, 10)
            val updated = el.boneZOffsets.toMutableMap()
            if (next == 0) updated.remove(bone) else updated[bone] = next
            el.copy(boneZOffsets = updated)
          }
        },
      )
    }
  }

  fun resetSelectedBoneZOrder() {
    val id = _uiState.value.selectedElementId ?: return
    val bone = _uiState.value.selectedBone ?: return
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id || el.type != StageElementType.CHARACTER || !el.boneZOffsets.containsKey(bone)) el else {
            el.copy(boneZOffsets = el.boneZOffsets - bone)
          }
        },
      )
    }
  }

  fun updateTextContent(newText: String) {
    updateTextStyle(text = newText)
  }

  fun updateTextStyle(
    text: String? = null,
    textColorHex: Long? = null,
    textBgHex: Long? = null,
    textOutlineHex: Long? = null,
    textSizeSp: Float? = null,
  ) {
    val id = _uiState.value.selectedElementId ?: return
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map {
          if (it.id == id && (it.type == StageElementType.TEXT_OVERLAY || it.type == StageElementType.STICKER)) {
            val nextText = text ?: it.textContent
            it.copy(
              textContent = nextText,
              name = nextText.take(16).ifBlank { it.name },
              textColorHex = textColorHex ?: it.textColorHex,
              textBgHex = textBgHex ?: it.textBgHex,
              textOutlineHex = textOutlineHex ?: it.textOutlineHex,
              textSizeSp = (textSizeSp ?: it.textSizeSp).coerceIn(12f, 54f),
            )
          } else it
        },
      )
    }
  }

  // ---- Parent-Child Linking & Layer Visibility / Lock ----

  fun toggleElementLock(elementId: String) {
    commitProject { proj ->
      proj.copy(elements = proj.elements.map { if (it.id == elementId) it.copy(locked = !it.locked) else it })
    }
  }

  fun toggleElementVisibility(elementId: String) {
    commitProject { proj ->
      proj.copy(elements = proj.elements.map { if (it.id == elementId) it.copy(visible = !it.visible) else it })
    }
  }

  fun moveLinkedElementOffsetByStageDelta(
    dxPx: Float,
    dyPx: Float,
    parentState: EvaluatedElementState,
    stageHeightPx: Float,
  ) {
    val id = _uiState.value.selectedElementId ?: return
    val t = _uiState.value.playheadMs
    commitProject(recordUndo = false) { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id || el.locked) el else {
            val activeLink = TimelineAndCameraMath.evaluateLinkAtTime(el.linkKeyframes, t) ?: return@map el
            val (dOx, dOy) = TimelineAndCameraMath.stageDeltaToLinkLocalOffsetDelta(
              dxPx = dxPx,
              dyPx = dyPx,
              parentState = parentState,
              attachBone = activeLink.attachBone,
              stageHeightPx = stageHeightPx,
            )
            val updated = activeLink.copy(
              offsetX = (activeLink.offsetX + dOx).coerceIn(-2.0f, 2.0f),
              offsetY = (activeLink.offsetY + dOy).coerceIn(-2.0f, 2.0f),
            )
            el.copy(
              linkKeyframes = el.linkKeyframes.map { kf -> if (kf.id == activeLink.id) updated else kf },
            )
          }
        },
      )
    }
  }

  fun setSelectedLinkedOffset(offsetX: Float? = null, offsetY: Float? = null) {
    val id = _uiState.value.selectedElementId ?: return
    val t = _uiState.value.playheadMs
    commitProject(recordUndo = false) { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id || el.locked) el else {
            val activeLink = TimelineAndCameraMath.evaluateLinkAtTime(el.linkKeyframes, t) ?: return@map el
            if (activeLink.parentId == null) return@map el
            val updated = activeLink.copy(
              offsetX = (offsetX ?: activeLink.offsetX).coerceIn(-1.5f, 1.5f),
              offsetY = (offsetY ?: activeLink.offsetY).coerceIn(-1.5f, 1.5f),
            )
            el.copy(
              linkKeyframes = el.linkKeyframes.map { kf -> if (kf.id == activeLink.id) updated else kf },
            )
          }
        },
      )
    }
  }

  fun setLinkAtPlayhead(
    parentId: String?,
    attachBone: AttachBone,
    offsetX: Float = 0f,
    offsetY: Float = 0f,
    offsetRotDeg: Float = 0f,
    offsetScale: Float = 1f,
    wholeClip: Boolean = true,
    bakeWorldXNorm: Float? = null,
    bakeWorldYNorm: Float? = null,
    bakeWorldScale: Float? = null,
  ) {
    val id = _uiState.value.selectedElementId ?: return
    if (parentId == id) return
    val t = _uiState.value.playheadMs
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != id) el else {
            if (parentId == null) {
              val bakedTfs = if (bakeWorldXNorm != null && bakeWorldYNorm != null) {
                val curr = TimelineAndCameraMath.evaluateTransform(el.transformKeyframes, t)
                val existingNear = el.transformKeyframes.firstOrNull { abs(it.timeMs - t) < 40L }
                val kf = TransformKeyframe(
                  timeMs = if (wholeClip && el.transformKeyframes.size <= 1) el.startMs else t,
                  x = bakeWorldXNorm.coerceIn(-0.2f, 1.2f),
                  y = bakeWorldYNorm.coerceIn(0.05f, 1.15f),
                  scale = (bakeWorldScale ?: curr.scale).coerceIn(0.05f, 12.0f),
                  rotationDeg = curr.rotationDeg,
                  opacity = curr.opacity,
                  curve = _uiState.value.selectedCurve,
                  flipX = existingNear?.flipX ?: curr.flipX,
                )
                if (wholeClip && el.transformKeyframes.size <= 1) listOf(kf)
                else (el.transformKeyframes.filterNot { abs(it.timeMs - t) < 40L } + kf).sortedBy { it.timeMs }
              } else el.transformKeyframes

              val nextLinks = if (wholeClip) emptyList() else {
                val filtered = el.linkKeyframes.filterNot { abs(it.timeMs - t) < 50L }
                (filtered + LinkKeyframe(timeMs = t, parentId = null, attachBone = AttachBone.NONE)).sortedBy { it.timeMs }
              }
              el.copy(linkKeyframes = nextLinks, transformKeyframes = bakedTfs)
            } else {
              val useWholeClip = wholeClip || el.linkKeyframes.isEmpty()
              val linkTime = if (useWholeClip) el.startMs else t
              val kf = LinkKeyframe(
                timeMs = linkTime,
                parentId = parentId,
                attachBone = attachBone,
                offsetX = offsetX,
                offsetY = offsetY,
                offsetRotationDeg = offsetRotDeg,
                offsetScale = offsetScale,
              )
              val nextLinks = if (useWholeClip) {
                listOf(kf)
              } else {
                val filtered = el.linkKeyframes.filterNot { abs(it.timeMs - t) < 50L }
                (filtered + kf).sortedBy { it.timeMs }
              }
              el.copy(linkKeyframes = nextLinks)
            }
          }
        },
      )
    }
  }

  // ---- Camera Track Controls ----

  fun updateCameraKeyframeAtPlayhead(
    panX: Float? = null,
    panY: Float? = null,
    zoom: Float? = null,
    shake: Float? = null,
    forceCreate: Boolean = false,
  ) {
    val t = _uiState.value.playheadMs
    val autoKey = _uiState.value.autoKeyframe || forceCreate
    commitProject { proj ->
      val curr = TimelineAndCameraMath.evaluateCamera(proj.cameraKeyframes, t)
      val existingNear = proj.cameraKeyframes.firstOrNull { abs(it.timeMs - t) < 50L }
      if (autoKey || existingNear != null || proj.cameraKeyframes.isEmpty()) {
        val targetTime = existingNear?.timeMs ?: if (autoKey) t else 0L
        val filtered = proj.cameraKeyframes.filterNot { abs(it.timeMs - targetTime) < 50L }
        val kf = CameraKeyframe(
          timeMs = targetTime,
          panX = (panX ?: curr.panX).coerceIn(-0.6f, 0.6f),
          panY = (panY ?: curr.panY).coerceIn(-0.6f, 0.6f),
          zoom = (zoom ?: curr.zoom).coerceIn(0.5f, 3.0f),
          rotationDeg = curr.rotationDeg,
          shakeIntensity = (shake ?: existingNear?.shakeIntensity ?: 0f).coerceIn(0f, 1f),
          curve = existingNear?.curve ?: _uiState.value.selectedCurve,
        )
        proj.copy(cameraKeyframes = (filtered + kf).sortedBy { it.timeMs })
      } else {
        val nearest = proj.cameraKeyframes.minByOrNull { abs(it.timeMs - t) } ?: return@commitProject proj
        proj.copy(
          cameraKeyframes = proj.cameraKeyframes.map {
            if (it.id == nearest.id) it.copy(
              panX = (panX ?: it.panX).coerceIn(-0.6f, 0.6f),
              panY = (panY ?: it.panY).coerceIn(-0.6f, 0.6f),
              zoom = (zoom ?: it.zoom).coerceIn(0.5f, 3.0f),
              shakeIntensity = (shake ?: it.shakeIntensity).coerceIn(0f, 1f),
            ) else it
          },
        )
      }
    }
  }

  // ---- NLE Timeline Tools ----

  fun splitSelectedAtPlayhead() {
    val state = _uiState.value
    val t = state.playheadMs
    val elId = state.selectedElementId
    val audioId = state.selectedAudioTrackId

    if (audioId != null && (elId == null || state.activeCategory == BottomMenuCategory.VOICE)) {
      splitAudioTrackAtPlayhead(audioId)
      return
    }

    val el = state.project.elements.firstOrNull { it.id == elId }
    if (el == null) {
      if (audioId != null) {
        splitAudioTrackAtPlayhead(audioId)
      } else {
        _uiState.update { it.copy(statusBannerMessage = "Select a clip or audio to split") }
      }
      return
    }
    if (el.locked) {
      _uiState.update { it.copy(statusBannerMessage = "Layer is locked. Unlock to split.") }
      return
    }
    if (t <= el.startMs + 150L || t >= el.endMs - 150L) {
      _uiState.update {
        it.copy(
          statusBannerMessage = "Move playhead inside clip (${"%.1f".format(el.startMs / 1000f)}s–${"%.1f".format(el.endMs / 1000f)}s) to split",
        )
      }
      return
    }
    val lane = TimelineLanePlanner.resolveElementLanes(state.project.elements)[el.id] ?: 0
    val defaultY = if (el.type == StageElementType.BACKGROUND) 0.5f else 0.68f
    val splitTransform = TimelineAndCameraMath.evaluateTransform(el.transformKeyframes, t, defaultY = defaultY)
    val splitFlipX = TimelineAndCameraMath.evaluateFlipX(el.transformKeyframes, t, el.flipX)
    val splitAnchorTransform = TransformKeyframe(
      timeMs = t,
      x = splitTransform.x,
      y = splitTransform.y,
      scale = splitTransform.scale,
      rotationDeg = splitTransform.rotationDeg,
      opacity = splitTransform.opacity,
      curve = InterpolationCurve.LINEAR,
      flipX = splitFlipX,
    )

    val firstTransformKfs = buildList {
      addAll(el.transformKeyframes.filter { it.timeMs < t })
      add(splitAnchorTransform.copy(id = UUID.randomUUID().toString()))
    }.sortedBy { it.timeMs }
    val secondTransformKfs = buildList {
      add(splitAnchorTransform.copy(id = UUID.randomUUID().toString()))
      addAll(el.transformKeyframes.filter { it.timeMs > t }.map { it.copy(id = UUID.randomUUID().toString()) })
    }.sortedBy { it.timeMs }

    val activeAction = TimelineAndCameraMath.evaluateActionTransition(el.actionKeyframes, t, el.speed).first
    val firstActionKfs = el.actionKeyframes.filter { it.timeMs <= t }.ifEmpty { listOf(activeAction.copy(id = UUID.randomUUID().toString(), timeMs = el.startMs)) }
    val secondActionKfs = buildList {
      add(activeAction.copy(id = UUID.randomUUID().toString(), timeMs = t))
      addAll(el.actionKeyframes.filter { it.timeMs > t }.map { it.copy(id = UUID.randomUUID().toString()) })
    }

    val activeUpper = TimelineAndCameraMath.evaluateUpperActionTransition(el.upperActionKeyframes, t, el.speed).first
    val firstUpperKfs = el.upperActionKeyframes.filter { it.timeMs <= t }
    val secondUpperKfs = if (el.upperActionKeyframes.isEmpty()) emptyList() else buildList {
      if (el.upperActionKeyframes.any { it.timeMs <= t }) add(activeUpper.copy(id = UUID.randomUUID().toString(), timeMs = t))
      addAll(el.upperActionKeyframes.filter { it.timeMs > t }.map { it.copy(id = UUID.randomUUID().toString()) })
    }

    val activeLower = TimelineAndCameraMath.evaluateLowerActionTransition(el.lowerActionKeyframes, t, el.speed).first
    val firstLowerKfs = el.lowerActionKeyframes.filter { it.timeMs <= t }
    val secondLowerKfs = if (el.lowerActionKeyframes.isEmpty()) emptyList() else buildList {
      if (el.lowerActionKeyframes.any { it.timeMs <= t }) add(activeLower.copy(id = UUID.randomUUID().toString(), timeMs = t))
      addAll(el.lowerActionKeyframes.filter { it.timeMs > t }.map { it.copy(id = UUID.randomUUID().toString()) })
    }

    val activeExpr = TimelineAndCameraMath.evaluateExpression(el.expressionKeyframes, t)
    val firstExprKfs = el.expressionKeyframes.filter { it.timeMs <= t }.ifEmpty { listOf(ExpressionKeyframe(timeMs = el.startMs, expression = activeExpr)) }
    val secondExprKfs = buildList {
      add(ExpressionKeyframe(timeMs = t, expression = activeExpr))
      addAll(el.expressionKeyframes.filter { it.timeMs > t }.map { it.copy(id = UUID.randomUUID().toString()) })
    }

    val (poseAngles, hipX, hipY) = TimelineAndCameraMath.evaluatePoseOverrides(el.poseKeyframes, t)
    val firstPoseKfs = if (el.poseKeyframes.isEmpty()) emptyList() else buildList {
      addAll(el.poseKeyframes.filter { it.timeMs < t })
      if (el.poseKeyframes.any { it.timeMs >= t }) {
        add(PoseKeyframe(timeMs = t, boneAngles = poseAngles, hipOffsetX = hipX, hipOffsetY = hipY))
      }
    }
    val secondPoseKfs = if (el.poseKeyframes.isEmpty()) emptyList() else buildList {
      if (el.poseKeyframes.any { it.timeMs <= t }) {
        add(PoseKeyframe(timeMs = t, boneAngles = poseAngles, hipOffsetX = hipX, hipOffsetY = hipY))
      }
      addAll(el.poseKeyframes.filter { it.timeMs > t }.map { it.copy(id = UUID.randomUUID().toString()) })
    }

    val activeLink = TimelineAndCameraMath.evaluateLinkAtTime(el.linkKeyframes, t)
    val firstLinkKfs = el.linkKeyframes.filter { it.timeMs <= t }
    val secondLinkKfs = if (el.linkKeyframes.isEmpty()) emptyList() else buildList {
      if (activeLink != null) add(activeLink.copy(id = UUID.randomUUID().toString(), timeMs = t))
      addAll(el.linkKeyframes.filter { it.timeMs > t }.map { it.copy(id = UUID.randomUUID().toString()) })
    }

    val first = el.copy(
      endMs = t,
      timelineLane = lane,
      transformKeyframes = firstTransformKfs,
      actionKeyframes = firstActionKfs,
      upperActionKeyframes = firstUpperKfs,
      lowerActionKeyframes = firstLowerKfs,
      expressionKeyframes = firstExprKfs,
      poseKeyframes = firstPoseKfs,
      linkKeyframes = firstLinkKfs,
    )
    val second = el.copy(
      id = UUID.randomUUID().toString(),
      name = "${el.name} (2)",
      timelineLane = lane,
      startMs = t,
      sourceStartMs = el.sourceStartMs + ((t - el.startMs) * el.speed).toLong(),
      transformKeyframes = secondTransformKfs,
      actionKeyframes = secondActionKfs,
      upperActionKeyframes = secondUpperKfs,
      lowerActionKeyframes = secondLowerKfs,
      expressionKeyframes = secondExprKfs,
      poseKeyframes = secondPoseKfs,
      linkKeyframes = secondLinkKfs,
    )
    commitProject { proj ->
      proj.copy(elements = proj.elements.flatMap { if (it.id == el.id) listOf(first, second) else listOf(it) })
    }
    selectElement(second.id)
    _uiState.update { it.copy(statusBannerMessage = "Split clip at ${"%.1f".format(t / 1000f)}s") }
  }

  fun splitAudioTrackAtPlayhead(trackId: String) {
    val t = _uiState.value.playheadMs
    val track = _uiState.value.project.audioTracks.firstOrNull { it.id == trackId } ?: run {
      _uiState.update { it.copy(statusBannerMessage = "Select an audio clip to split") }
      return
    }
    if (t <= track.startMs + 120L || t >= track.endMs - 120L) {
      _uiState.update {
        it.copy(
          statusBannerMessage = "Move playhead inside audio (${"%.1f".format(track.startMs / 1000f)}s–${"%.1f".format(track.endMs / 1000f)}s) to split",
        )
      }
      return
    }
    if (track.trimEndMs - track.trimStartMs < 120L) {
      _uiState.update { it.copy(statusBannerMessage = "Audio clip is too short to split") }
      return
    }
    val lane = TimelineLanePlanner.resolveAudioLanes(_uiState.value.project.audioTracks)[track.id] ?: 0
    val splitRelMs = (t - track.startMs).coerceAtLeast(0L)
    val splitSrcOffset = (splitRelMs * track.speed).toLong()
    val splitSrcMs = (track.trimStartMs + splitSrcOffset).coerceIn(track.trimStartMs + 50L, track.trimEndMs - 50L)

    val sortedEnv = track.volumeEnvelope.sortedBy { it.timeMs }
    val splitVol = sortedEnv.lastOrNull { it.timeMs <= splitRelMs }?.volume ?: track.volume
    val firstEnv = if (sortedEnv.isEmpty()) emptyList() else buildList {
      addAll(sortedEnv.filter { it.timeMs < splitRelMs })
      add(VolumeKeyframe(timeMs = splitRelMs, volume = splitVol))
    }
    val secondEnv = if (sortedEnv.isEmpty()) emptyList() else buildList {
      add(VolumeKeyframe(timeMs = 0L, volume = splitVol))
      addAll(sortedEnv.filter { it.timeMs > splitRelMs }.map { it.copy(id = UUID.randomUUID().toString(), timeMs = it.timeMs - splitRelMs) })
    }

    val firstHalf = track.copy(
      trimEndMs = splitSrcMs,
      timelineLane = lane,
      volumeEnvelope = firstEnv,
    )
    val secondHalf = track.copy(
      id = UUID.randomUUID().toString(),
      name = "${track.name} (2)",
      timelineLane = lane,
      startMs = t,
      trimStartMs = splitSrcMs,
      volumeEnvelope = secondEnv,
    )
    commitProject { proj ->
      proj.copy(audioTracks = proj.audioTracks.flatMap { if (it.id == trackId) listOf(firstHalf, secondHalf) else listOf(it) })
    }
    selectAudioTrack(secondHalf.id)
    _uiState.update { it.copy(statusBannerMessage = "Split audio at ${"%.1f".format(t / 1000f)}s") }
  }

  fun extendSelectedElement(deltaMs: Long = 2000L) {
    val elId = _uiState.value.selectedElementId
    if (elId != null) {
      val el = _uiState.value.project.elements.firstOrNull { it.id == elId } ?: return
      if (el.locked) {
        _uiState.update { it.copy(statusBannerMessage = "Layer is locked. Unlock to extend.") }
        return
      }
      val newEnd = (el.endMs + deltaMs).coerceIn(el.startMs + 200L, MAX_PROJECT_DURATION_MS)
      commitProject(recordUndo = true) { proj ->
        proj.copy(elements = proj.elements.map { if (it.id == elId) it.copy(endMs = newEnd) else it })
      }
      _uiState.update { it.copy(statusBannerMessage = "Extended to ${"%.1f".format(newEnd / 1000f)}s") }
      return
    }
    val audioId = _uiState.value.selectedAudioTrackId ?: run {
      _uiState.update { it.copy(statusBannerMessage = "Select a clip first") }
      return
    }
    val tr = _uiState.value.project.audioTracks.firstOrNull { it.id == audioId } ?: return
    val newTrimEnd = (tr.trimEndMs + (deltaMs * tr.speed).toLong()).coerceIn(tr.trimStartMs + 200L, tr.durationMs)
    if (newTrimEnd == tr.trimEndMs && deltaMs > 0L) {
      _uiState.update { it.copy(statusBannerMessage = "Reached end of audio clip") }
      return
    }
    trimAudioTrack(audioId, tr.startMs, tr.trimStartMs, newTrimEnd, recordUndo = true)
    _uiState.update { it.copy(statusBannerMessage = "Extended audio") }
  }

  fun duplicateSelected() {
    extendSelectedElement(2000L)
  }

  fun moveElementToLane(elementId: String, targetLane: Int) {
    val clamped = targetLane.coerceAtLeast(0)
    var finalLane = clamped
    commitProject(recordUndo = false) { proj ->
      val resolved = TimelineLanePlanner.resolveElementLanes(proj.elements)
      val moving = proj.elements.firstOrNull { it.id == elementId } ?: return@commitProject proj
      val hasOverlapOnTarget = proj.elements.any { other ->
        other.id != elementId &&
          (resolved[other.id] ?: 0) == clamped &&
          TimelineLanePlanner.overlaps(other.startMs, other.endMs, moving.startMs, moving.endMs)
      }
      // If target lane overlaps another clip, push that row (and rows below it) down cleanly by +1
      // so two objects NEVER sit on top of each other inside the same lane.
      val updated = proj.elements.map { el ->
        val oldLane = resolved[el.id] ?: 0
        when {
          el.id == elementId -> el.copy(timelineLane = clamped)
          hasOverlapOnTarget && oldLane >= clamped -> el.copy(timelineLane = oldLane + 1)
          else -> el.copy(timelineLane = oldLane)
        }
      }
      val synced = TimelineLanePlanner.syncZOrdersFromLanes(updated)
      finalLane = synced.firstOrNull { it.id == elementId }?.timelineLane ?: clamped
      proj.copy(elements = synced)
    }
    _uiState.update { it.copy(selectedTimelineLane = finalLane) }
  }

  fun moveAudioTrackToLane(trackId: String, targetLane: Int) {
    val clamped = targetLane.coerceAtLeast(0)
    commitProject(recordUndo = false) { proj ->
      val resolved = TimelineLanePlanner.resolveAudioLanes(proj.audioTracks)
      val moving = proj.audioTracks.firstOrNull { it.id == trackId } ?: return@commitProject proj
      val hasOverlap = proj.audioTracks.any { other ->
        other.id != trackId &&
          (resolved[other.id] ?: 0) == clamped &&
          TimelineLanePlanner.overlaps(other.startMs, other.endMs, moving.startMs, moving.endMs)
      }
      proj.copy(
        audioTracks = proj.audioTracks.map { tr ->
          val oldLane = resolved[tr.id] ?: 0
          when {
            tr.id == trackId -> tr.copy(timelineLane = clamped)
            hasOverlap && oldLane >= clamped -> tr.copy(timelineLane = oldLane + 1)
            else -> tr.copy(timelineLane = oldLane)
          }
        },
      )
    }
    _uiState.update { it.copy(selectedAudioLane = clamped) }
  }

  fun deleteSelectedElement() {
    val id = _uiState.value.selectedElementId ?: return
    val el = _uiState.value.project.elements.firstOrNull { it.id == id } ?: return
    if (el.locked) {
      _uiState.update { it.copy(statusBannerMessage = "Layer is locked. Unlock to delete.") }
      return
    }
    commitProject { proj ->
      val cleanedGroups = proj.timelineGroups.mapNotNull { g ->
        val nextE = g.elementIds.filterNot { it == id }
        if (nextE.isEmpty() && g.audioTrackIds.isEmpty()) null else g.copy(elementIds = nextE)
      }
      proj.copy(
        elements = proj.elements.filterNot { it.id == id },
        timelineGroups = cleanedGroups,
      )
    }
    selectElement(_uiState.value.project.elements.firstOrNull()?.id)
    _uiState.update { it.copy(statusBannerMessage = "Deleted: ${el.name}") }
  }

  fun deleteTimelineVisualLane(laneIdx: Int) {
    val current = _uiState.value.project
    val currentLaneMap = TimelineLanePlanner.resolveElementLanes(current.elements)
    val removedIds = currentLaneMap.filterValues { it == laneIdx }.keys
    val hasEmptyTrailing = laneIdx >= 0 && currentLaneMap.values.any { it > laneIdx }
    if (removedIds.isEmpty() && !hasEmptyTrailing) return

    commitProject { proj ->
      val resolved = TimelineLanePlanner.resolveElementLanes(proj.elements)
      val remaining = proj.elements.mapNotNull { el ->
        val oldLane = resolved[el.id] ?: 0
        when {
          oldLane == laneIdx -> null
          oldLane > laneIdx -> el.copy(timelineLane = oldLane - 1)
          el.timelineLane < 0 -> el.copy(timelineLane = oldLane)
          else -> el
        }
      }
      val removedSet = proj.elements.filter { (resolved[it.id] ?: 0) == laneIdx }.map { it.id }.toSet()
      val cleanedGroups = proj.timelineGroups.mapNotNull { g ->
        val nextE = g.elementIds.filterNot { it in removedSet }
        if (nextE.isEmpty() && g.audioTrackIds.isEmpty()) null else g.copy(elementIds = nextE)
      }
      proj.copy(elements = remaining, timelineGroups = cleanedGroups)
    }

    _uiState.update { state ->
      val nextSel = if (state.selectedElementId in removedIds) {
        state.project.elements.firstOrNull { it.type == StageElementType.CHARACTER }?.id
          ?: state.project.elements.firstOrNull()?.id
      } else state.selectedElementId
      val nextLane = when {
        state.selectedTimelineLane == null -> null
        state.selectedTimelineLane == laneIdx -> nextSel?.let { id ->
          TimelineLanePlanner.resolveElementLanes(state.project.elements)[id]
        }
        state.selectedTimelineLane > laneIdx -> state.selectedTimelineLane - 1
        else -> state.selectedTimelineLane
      }
      state.copy(
        selectedElementId = nextSel,
        selectedTimelineLane = nextLane,
        selectedBone = if (state.selectedElementId in removedIds) null else state.selectedBone,
        proximityLinkCandidate = null,
      )
    }
  }

  fun updateElementTiming(
    elementId: String,
    startMs: Long,
    endMs: Long,
    recordUndo: Boolean = false,
  ) {
    val projCurr = _uiState.value.project
    val current = projCurr.elements.firstOrNull { it.id == elementId } ?: return
    val span = (endMs - startMs).coerceAtLeast(200L)
    val isMovingWhole = abs((current.endMs - current.startMs) - span) <= 2L

    var s = startMs.coerceIn(0L, MAX_PROJECT_DURATION_MS - 200L)
    var e = endMs.coerceIn(s + 200L, MAX_PROJECT_DURATION_MS)

    // Magnetic edge-snap within ±100ms to adjacent clips or playhead for clean NLE cuts
    val anchors = projCurr.elements
      .filter { it.id != elementId }
      .flatMap { listOf(it.startMs, it.endMs) } + listOf(0L, _uiState.value.playheadMs)
    val snapStart = anchors.minByOrNull { abs(it - s) }?.takeIf { abs(it - s) <= 100L }
    val snapEnd = anchors.minByOrNull { abs(it - e) }?.takeIf { abs(it - e) <= 100L }

    if (isMovingWhole) {
      if (snapStart != null) {
        s = snapStart.coerceIn(0L, MAX_PROJECT_DURATION_MS - span)
        e = (s + span).coerceAtMost(MAX_PROJECT_DURATION_MS)
      } else if (snapEnd != null) {
        e = snapEnd.coerceIn(span, MAX_PROJECT_DURATION_MS)
        s = (e - span).coerceAtLeast(0L)
      }
    } else {
      if (startMs != current.startMs && snapStart != null) {
        s = snapStart.coerceIn(0L, e - 200L)
      }
      if (endMs != current.endMs && snapEnd != null) {
        e = snapEnd.coerceIn(s + 200L, MAX_PROJECT_DURATION_MS)
      }
    }

    // Strictly prevent overlapping another element on the SAME timeline lane.
    val laneMap = TimelineLanePlanner.resolveElementLanes(projCurr.elements)
    val myLane = laneMap[elementId] ?: current.timelineLane.coerceAtLeast(0)
    val sameLaneSiblings = projCurr.elements.filter {
      it.id != elementId && (laneMap[it.id] ?: 0) == myLane
    }
    val wouldOverlap = sameLaneSiblings.any { sib ->
      TimelineLanePlanner.overlaps(sib.startMs, sib.endMs, s, e)
    }
    if (wouldOverlap) {
      if (isMovingWhole) {
        // Revert to original spot if dragged onto another object on the same lane
        return
      } else {
        // Clamp trim edge cleanly against adjacent clip
        val blockingRight = sameLaneSiblings.filter { it.startMs >= current.endMs }.minByOrNull { it.startMs }
        val blockingLeft = sameLaneSiblings.filter { it.endMs <= current.startMs }.maxByOrNull { it.endMs }
        if (blockingLeft != null && s < blockingLeft.endMs) s = blockingLeft.endMs
        if (blockingRight != null && e > blockingRight.startMs) e = blockingRight.startMs
        if (e < s + 200L) return
      }
    }

    val deltaShift = if (isMovingWhole) (s - current.startMs) else 0L
    commitProject(recordUndo = recordUndo) { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id != elementId) el
          else if (deltaShift != 0L) shiftElementKeyframes(el.copy(startMs = s, endMs = e), deltaShift)
          else el.copy(startMs = s, endMs = e)
        },
      )
    }
  }

  fun setSelectedClipStartMs(newStartMs: Long) {
    val safeStart = newStartMs.coerceIn(0L, MAX_PROJECT_DURATION_MS - 200L)
    val elId = _uiState.value.selectedElementId
    if (elId != null) {
      val el = _uiState.value.project.elements.firstOrNull { it.id == elId } ?: return
      if (el.locked) {
        _uiState.update { it.copy(statusBannerMessage = "Layer is locked.") }
        return
      }
      val span = (el.endMs - el.startMs).coerceAtLeast(200L)
      val nextEnd = if (safeStart < el.endMs - 200L) el.endMs else (safeStart + span).coerceAtMost(MAX_PROJECT_DURATION_MS)
      updateElementTiming(elId, safeStart, nextEnd, recordUndo = true)
      return
    }
    val audioId = _uiState.value.selectedAudioTrackId ?: return
    updateAudioTrackControls(audioId, startMs = safeStart)
  }

  fun setSelectedClipEndMs(newEndMs: Long) {
    val elId = _uiState.value.selectedElementId
    if (elId != null) {
      val el = _uiState.value.project.elements.firstOrNull { it.id == elId } ?: return
      if (el.locked) {
        _uiState.update { it.copy(statusBannerMessage = "Layer is locked.") }
        return
      }
      val safeEnd = newEndMs.coerceIn(el.startMs + 200L, MAX_PROJECT_DURATION_MS)
      updateElementTiming(elId, el.startMs, safeEnd, recordUndo = true)
      return
    }
    val audioId = _uiState.value.selectedAudioTrackId ?: return
    val tr = _uiState.value.project.audioTracks.firstOrNull { it.id == audioId } ?: return
    val desiredDurationMs = (newEndMs - tr.startMs).coerceAtLeast(200L)
    val newTrimEnd = (tr.trimStartMs + (desiredDurationMs * tr.speed).toLong()).coerceIn(tr.trimStartMs + 200L, tr.durationMs)
    trimAudioTrack(audioId, tr.startMs, tr.trimStartMs, newTrimEnd, recordUndo = true)
  }

  private fun shiftElementKeyframes(el: StageElement, deltaMs: Long): StageElement {
    return el.copy(
      transformKeyframes = el.transformKeyframes.map { it.copy(timeMs = (it.timeMs + deltaMs).coerceAtLeast(0L)) },
      actionKeyframes = el.actionKeyframes.map { it.copy(timeMs = (it.timeMs + deltaMs).coerceAtLeast(0L)) },
      upperActionKeyframes = el.upperActionKeyframes.map { it.copy(timeMs = (it.timeMs + deltaMs).coerceAtLeast(0L)) },
      lowerActionKeyframes = el.lowerActionKeyframes.map { it.copy(timeMs = (it.timeMs + deltaMs).coerceAtLeast(0L)) },
      expressionKeyframes = el.expressionKeyframes.map { it.copy(timeMs = (it.timeMs + deltaMs).coerceAtLeast(0L)) },
      poseKeyframes = el.poseKeyframes.map { it.copy(timeMs = (it.timeMs + deltaMs).coerceAtLeast(0L)) },
      linkKeyframes = el.linkKeyframes.map { it.copy(timeMs = (it.timeMs + deltaMs).coerceAtLeast(0L)) },
    )
  }

  private fun shiftElementTime(el: StageElement, deltaMs: Long): StageElement {
    val span = (el.endMs - el.startMs).coerceAtLeast(200L)
    val newStart = (el.startMs + deltaMs).coerceAtLeast(0L)
    val actualDelta = newStart - el.startMs
    return shiftElementKeyframes(el.copy(startMs = newStart, endMs = newStart + span), actualDelta)
  }

  fun moveSelectedClipBy(deltaMs: Long) {
    val elId = _uiState.value.selectedElementId
    if (elId != null) {
      val el = _uiState.value.project.elements.firstOrNull { it.id == elId } ?: return
      if (el.locked) {
        _uiState.update { it.copy(statusBannerMessage = "Layer is locked.") }
        return
      }
      val span = (el.endMs - el.startMs).coerceAtLeast(200L)
      val newStart = (el.startMs + deltaMs).coerceIn(0L, MAX_PROJECT_DURATION_MS - span)
      updateElementTiming(elId, newStart, newStart + span, recordUndo = true)
      return
    }
    val audioId = _uiState.value.selectedAudioTrackId ?: return
    val tr = _uiState.value.project.audioTracks.firstOrNull { it.id == audioId } ?: return
    val newStart = (tr.startMs + deltaMs).coerceIn(0L, MAX_PROJECT_DURATION_MS - 200L)
    updateAudioTrackControls(audioId, startMs = newStart)
  }

  fun adjustSelectedClipDurationBy(deltaMs: Long) {
    val elId = _uiState.value.selectedElementId
    if (elId != null) {
      val el = _uiState.value.project.elements.firstOrNull { it.id == elId } ?: return
      if (el.locked) {
        _uiState.update { it.copy(statusBannerMessage = "Layer is locked.") }
        return
      }
      val newEnd = (el.endMs + deltaMs).coerceIn(el.startMs + 200L, MAX_PROJECT_DURATION_MS)
      updateElementTiming(elId, el.startMs, newEnd, recordUndo = true)
      return
    }
    val audioId = _uiState.value.selectedAudioTrackId ?: return
    val tr = _uiState.value.project.audioTracks.firstOrNull { it.id == audioId } ?: return
    val newTrimEnd = (tr.trimEndMs + (deltaMs * tr.speed).toLong()).coerceIn(tr.trimStartMs + 200L, tr.durationMs)
    trimAudioTrack(audioId, tr.startMs, tr.trimStartMs, newTrimEnd, recordUndo = true)
  }

  fun snapSelectedClipStartToPlayhead() {
    val t = _uiState.value.playheadMs
    val elId = _uiState.value.selectedElementId
    if (elId != null) {
      val el = _uiState.value.project.elements.firstOrNull { it.id == elId } ?: return
      if (el.locked) {
        _uiState.update { it.copy(statusBannerMessage = "Layer is locked.") }
        return
      }
      val span = (el.endMs - el.startMs).coerceAtLeast(200L)
      updateElementTiming(elId, t, (t + span).coerceAtMost(MAX_PROJECT_DURATION_MS), recordUndo = true)
      return
    }
    val audioId = _uiState.value.selectedAudioTrackId ?: return
    updateAudioTrackControls(audioId, startMs = t)
  }

  fun snapSelectedClipEndToPlayhead() {
    val t = _uiState.value.playheadMs
    val elId = _uiState.value.selectedElementId
    if (elId != null) {
      val el = _uiState.value.project.elements.firstOrNull { it.id == elId } ?: return
      if (el.locked) {
        _uiState.update { it.copy(statusBannerMessage = "Layer is locked.") }
        return
      }
      if (t < el.startMs + 200L) {
        _uiState.update { it.copy(statusBannerMessage = "Playhead must be after clip start") }
        return
      }
      updateElementTiming(elId, el.startMs, t, recordUndo = true)
      return
    }
    val audioId = _uiState.value.selectedAudioTrackId ?: return
    val tr = _uiState.value.project.audioTracks.firstOrNull { it.id == audioId } ?: return
    if (t < tr.startMs + 200L) {
      _uiState.update { it.copy(statusBannerMessage = "Playhead must be after audio start") }
      return
    }
    val desiredDurationMs = t - tr.startMs
    val newTrimEnd = (tr.trimStartMs + (desiredDurationMs * tr.speed).toLong()).coerceIn(tr.trimStartMs + 200L, tr.durationMs)
    trimAudioTrack(audioId, tr.startMs, tr.trimStartMs, newTrimEnd, recordUndo = true)
  }

  fun trimAudioTrack(
    trackId: String,
    newStartMs: Long,
    newTrimStartMs: Long,
    newTrimEndMs: Long,
    recordUndo: Boolean = false,
  ) {
    commitProject(recordUndo = recordUndo) { proj ->
      proj.copy(
        audioTracks = proj.audioTracks.map { tr ->
          if (tr.id != trackId) tr else {
            val s = newStartMs.coerceIn(0L, MAX_PROJECT_DURATION_MS - 200L)
            val ts = newTrimStartMs.coerceIn(0L, (tr.durationMs - 200L).coerceAtLeast(0L))
            val te = newTrimEndMs.coerceIn((ts + 200L).coerceAtMost(tr.durationMs), tr.durationMs)
            tr.copy(startMs = s, trimStartMs = ts, trimEndMs = te)
          }
        },
      )
    }
  }

  fun setBetweenClipsTransition(
    leftClipId: String,
    rightClipId: String,
    transition: TransitionType,
    durationMs: Long = 500L,
  ) {
    val clampedDur = durationMs.coerceIn(150L, 2000L)
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { el ->
          when (el.id) {
            leftClipId -> el.copy(
              outTransition = if (transition == TransitionType.CROSSFADE) TransitionType.CROSSFADE else TransitionType.NONE,
              transitionDurationMs = clampedDur,
            )
            rightClipId -> el.copy(
              inTransition = transition,
              transitionDurationMs = clampedDur,
            )
            else -> el
          }
        },
      )
    }
    selectElement(rightClipId)
  }

  fun updateSelectedSpeed(speed: Float) {
    val id = _uiState.value.selectedElementId ?: return
    commitProject { proj ->
      proj.copy(elements = proj.elements.map { if (it.id == id) it.copy(speed = speed.coerceIn(0.25f, 4.0f)) else it })
    }
  }

  // ---- Audio, Mic Voice Changer & Local Audio Import ----

  fun toggleMicRecording(voiceEffect: VoiceEffect) {
    if (_uiState.value.isRecordingMic) {
      val pcm = micRecorder.stopAndGetPcm()
      _uiState.update { it.copy(isRecordingMic = false, isProcessingAudio = true, voiceStatusMessage = "Applying ${voiceEffect.label} 44.1kHz DSP…") }
      val targetChar = _uiState.value.project.elements
        .firstOrNull { it.id == _uiState.value.selectedElementId && it.type == StageElementType.CHARACTER }?.id
      viewModelScope.launch {
        val res = audioEngine.saveRecordedMicToTrack(
          rawSamples = pcm,
          voiceEffect = voiceEffect,
          boundCharacterId = targetChar,
          startMs = _uiState.value.playheadMs,
        )
        res.onSuccess { track ->
          addAudioTrack(track)
          _uiState.update { it.copy(isProcessingAudio = false, voiceStatusMessage = "Recorded & lip-synced (${track.durationMs}ms)") }
        }.onFailure { err ->
          _uiState.update { it.copy(isProcessingAudio = false, voiceStatusMessage = err.message ?: "Recording failed") }
        }
      }
    } else {
      val started = micRecorder.start()
      _uiState.update {
        it.copy(
          isRecordingMic = started,
          voiceStatusMessage = if (started) "Recording 44.1kHz mic… Tap again to stop" else "Microphone busy or unavailable",
        )
      }
    }
  }

  fun importLocalAudio(uri: Uri, voiceEffect: VoiceEffect = VoiceEffect.NORMAL) {
    val targetChar = _uiState.value.project.elements
      .firstOrNull { it.id == _uiState.value.selectedElementId && it.type == StageElementType.CHARACTER }?.id
    _uiState.update { it.copy(isProcessingAudio = true, voiceStatusMessage = "Decoding audio & analyzing lip-sync…") }
    viewModelScope.launch {
      val copied = copyUriToInternalFile(uri, "raw_audio_${UUID.randomUUID()}")
      if (copied == null) {
        _uiState.update { it.copy(isProcessingAudio = false, voiceStatusMessage = "Failed to read audio file") }
        return@launch
      }
      val res = audioEngine.importLocalAudioToTrack(
        sourcePath = copied,
        displayName = uri.lastPathSegment?.substringAfterLast('/') ?: "Dialogue Clip",
        boundCharacterId = targetChar,
        startMs = _uiState.value.playheadMs,
        voiceEffect = voiceEffect,
      )
      res.onSuccess { track ->
        addAudioTrack(track)
        _uiState.update { it.copy(isProcessingAudio = false, voiceStatusMessage = "Audio bound (${voiceEffect.label}) & lip-sync ready") }
      }.onFailure { err ->
        _uiState.update { it.copy(isProcessingAudio = false, voiceStatusMessage = err.message ?: "Unsupported audio format") }
      }
    }
  }

  fun applyVoiceEffectToTrack(trackId: String, effect: VoiceEffect) {
    val track = _uiState.value.project.audioTracks.firstOrNull { it.id == trackId } ?: return
    if (track.voiceEffect == effect && track.rawFilePath.isNotBlank()) return
    pausePlayback()
    _uiState.update { it.copy(isProcessingAudio = true, voiceStatusMessage = "Converting voice to ${effect.label}…") }
    audioProcessJob?.cancel()
    audioProcessJob = viewModelScope.launch {
      val res = audioEngine.reprocessTrackWithEffect(track, effect, track.pitchSemitones, track.speed)
      res.onSuccess { updated ->
        commitProject { proj ->
          val newDur = maxOf(proj.durationMs, updated.endMs + 400L)
          proj.copy(
            durationMs = newDur,
            audioTracks = proj.audioTracks.map { if (it.id == trackId) updated else it },
          )
        }
        _uiState.update { it.copy(isProcessingAudio = false, voiceStatusMessage = "Applied ${effect.label} voice & lip-sync updated") }
      }.onFailure { err ->
        _uiState.update { it.copy(isProcessingAudio = false, voiceStatusMessage = err.message ?: "Voice FX failed") }
      }
    }
  }

  fun updateAudioTrackPitchAndSpeed(
    trackId: String,
    pitchSemitones: Float? = null,
    speed: Float? = null,
  ) {
    val currentTrack = _uiState.value.project.audioTracks.firstOrNull { it.id == trackId } ?: return
    val nextPitch = (pitchSemitones ?: currentTrack.pitchSemitones).coerceIn(-12f, 12f)
    val nextSpeed = (speed ?: currentTrack.speed).coerceIn(0.25f, 4.0f)

    // Optimistic state update so UI sliders stay responsive
    commitProject(recordUndo = false) { proj ->
      proj.copy(
        audioTracks = proj.audioTracks.map { t ->
          if (t.id != trackId) t else t.copy(pitchSemitones = nextPitch, speed = nextSpeed)
        },
      )
    }

    audioProcessJob?.cancel()
    audioProcessJob = viewModelScope.launch {
      delay(160L)
      val latestTrack = _uiState.value.project.audioTracks.firstOrNull { it.id == trackId } ?: return@launch
      _uiState.update {
        it.copy(
          isProcessingAudio = true,
          voiceStatusMessage = "Updating Pitch (${"%+.1f".format(nextPitch)} st) & Speed (${"%.2f".format(nextSpeed)}x)…",
        )
      }
      val res = audioEngine.reprocessTrackWithEffect(
        track = latestTrack,
        newEffect = latestTrack.voiceEffect,
        newPitchSemitones = nextPitch,
        newSpeed = nextSpeed,
      )
      res.onSuccess { updated ->
        commitProject(recordUndo = false) { proj ->
          val newDur = maxOf(proj.durationMs, updated.endMs + 400L)
          proj.copy(
            durationMs = newDur,
            audioTracks = proj.audioTracks.map { if (it.id == trackId) updated else it },
          )
        }
        _uiState.update {
          it.copy(
            isProcessingAudio = false,
            voiceStatusMessage = "Voice ready • Pitch ${"%+.1f".format(nextPitch)} st, Speed ${"%.2f".format(nextSpeed)}x",
          )
        }
      }.onFailure { err ->
        _uiState.update { it.copy(isProcessingAudio = false, voiceStatusMessage = err.message ?: "Pitch/Speed DSP failed") }
      }
    }
  }

  private fun addAudioTrack(track: AudioClipTrack) {
    var assignedId = track.id
    commitProject { proj ->
      val preferred = _uiState.value.selectedAudioLane
        ?: _uiState.value.selectedAudioTrackId?.let { TimelineLanePlanner.resolveAudioLanes(proj.audioTracks)[it] }
      val lane = TimelineLanePlanner.pickLaneForNewAudio(proj.audioTracks, preferred, track.startMs, track.endMs)
      val placed = track.copy(timelineLane = lane)
      assignedId = placed.id
      val newDur = maxOf(proj.durationMs, placed.endMs + 400L)
      proj.copy(durationMs = newDur, audioTracks = proj.audioTracks + placed)
    }
    selectAudioTrack(assignedId)
  }

  fun updateAudioTrackControls(
    trackId: String,
    volume: Float? = null,
    speed: Float? = null,
    muted: Boolean? = null,
    boundCharacterId: String? = null,
    updateBinding: Boolean = false,
    startMs: Long? = null,
  ) {
    if (speed != null) {
      updateAudioTrackPitchAndSpeed(trackId, speed = speed)
    }
    commitProject(recordUndo = startMs == null && speed == null) { proj ->
      proj.copy(
        audioTracks = proj.audioTracks.map { t ->
          if (t.id != trackId) t else t.copy(
            volume = (volume ?: t.volume).coerceIn(0f, 2.0f),
            speed = (speed ?: t.speed).coerceIn(0.25f, 4.0f),
            muted = muted ?: t.muted,
            boundCharacterId = if (updateBinding) boundCharacterId else t.boundCharacterId,
            startMs = (startMs ?: t.startMs).coerceIn(0L, MAX_PROJECT_DURATION_MS - 100L),
          )
        },
      )
    }
  }

  fun addAudioVolumeKeyframe(trackId: String, volume: Float) {
    val t = _uiState.value.playheadMs
    commitProject { proj ->
      proj.copy(
        audioTracks = proj.audioTracks.map { tr ->
          if (tr.id != trackId) tr else {
            val rel = (t - tr.startMs).coerceAtLeast(0L)
            val filtered = tr.volumeEnvelope.filterNot { abs(it.timeMs - rel) < 60L }
            tr.copy(volumeEnvelope = (filtered + VolumeKeyframe(timeMs = rel, volume = volume)).sortedBy { it.timeMs })
          }
        },
      )
    }
  }

  fun deleteAudioTrack(trackId: String) {
    commitProject { proj ->
      val cleanedGroups = proj.timelineGroups.mapNotNull { g ->
        val nextA = g.audioTrackIds.filterNot { it == trackId }
        if (g.elementIds.isEmpty() && nextA.isEmpty()) null else g.copy(audioTrackIds = nextA)
      }
      proj.copy(
        audioTracks = proj.audioTracks.filterNot { it.id == trackId },
        timelineGroups = cleanedGroups,
      )
    }
    selectAudioTrack(_uiState.value.project.audioTracks.firstOrNull()?.id)
    _uiState.update { it.copy(statusBannerMessage = "Audio clip deleted") }
  }

  fun deleteTimelineAudioLane(audioLaneIdx: Int) {
    val current = _uiState.value.project
    val currentLaneMap = TimelineLanePlanner.resolveAudioLanes(current.audioTracks)
    val removedIds = currentLaneMap.filterValues { it == audioLaneIdx }.keys
    val hasEmptyTrailing = audioLaneIdx >= 0 && currentLaneMap.values.any { it > audioLaneIdx }
    if (removedIds.isEmpty() && !hasEmptyTrailing) return

    commitProject { proj ->
      val resolved = TimelineLanePlanner.resolveAudioLanes(proj.audioTracks)
      val remaining = proj.audioTracks.mapNotNull { tr ->
        val oldLane = resolved[tr.id] ?: 0
        when {
          oldLane == audioLaneIdx -> null
          oldLane > audioLaneIdx -> tr.copy(timelineLane = oldLane - 1)
          tr.timelineLane < 0 -> tr.copy(timelineLane = oldLane)
          else -> tr
        }
      }
      val removedSet = proj.audioTracks.filter { (resolved[it.id] ?: 0) == audioLaneIdx }.map { it.id }.toSet()
      val cleanedGroups = proj.timelineGroups.mapNotNull { g ->
        val nextA = g.audioTrackIds.filterNot { it in removedSet }
        if (g.elementIds.isEmpty() && nextA.isEmpty()) null else g.copy(audioTrackIds = nextA)
      }
      proj.copy(audioTracks = remaining, timelineGroups = cleanedGroups)
    }

    _uiState.update { state ->
      val nextAud = if (state.selectedAudioTrackId in removedIds) {
        state.project.audioTracks.firstOrNull()?.id
      } else state.selectedAudioTrackId
      val nextLane = when {
        state.selectedAudioLane == null -> null
        state.selectedAudioLane == audioLaneIdx -> nextAud?.let { id ->
          TimelineLanePlanner.resolveAudioLanes(state.project.audioTracks)[id]
        }
        state.selectedAudioLane > audioLaneIdx -> state.selectedAudioLane - 1
        else -> state.selectedAudioLane
      }
      state.copy(
        selectedAudioTrackId = nextAud,
        selectedAudioLane = nextLane,
      )
    }
  }

  // ---- Offline MP4 Video Export ----

  fun setExportResolution(res: ExportResolution) {
    _uiState.update { it.copy(exportResolution = res) }
  }

  fun setExportFrameRate(fps: ExportFrameRate) {
    _uiState.update { it.copy(exportFrameRate = fps) }
  }

  fun startMp4Export() {
    pausePlayback()
    exportJob?.cancel()
    val state = _uiState.value
    _uiState.update { it.copy(exportState = ExportUiState.Exporting(0f, "Preparing offline encoder…")) }
    exportJob = viewModelScope.launch {
      val res = VideoExporter.exportProjectToMp4(
        context = appContext,
        project = state.project,
        config = ExportConfig(state.exportResolution, state.exportFrameRate),
        audioEngine = audioEngine,
        onProgress = { pct, msg ->
          _uiState.update { it.copy(exportState = ExportUiState.Exporting(pct, msg)) }
        },
      )
      res.onSuccess { exp ->
        _uiState.update { it.copy(exportState = ExportUiState.Success(exp)) }
      }.onFailure { err ->
        if (err is CancellationException) {
          _uiState.update { it.copy(exportState = ExportUiState.Idle) }
        } else {
          _uiState.update { it.copy(exportState = ExportUiState.Error(err.message ?: "MP4 export failed")) }
        }
      }
    }
  }

  fun cancelMp4Export() {
    exportJob?.cancel()
    exportJob = null
    _uiState.update { it.copy(exportState = ExportUiState.Idle) }
  }

  fun resetExportState() {
    _uiState.update { it.copy(exportState = ExportUiState.Idle) }
  }

  // ---- Custom Vehicle Creator (Selectable & Auto-Rotating Wheels) ----

  private val vehicleRepo by lazy { CustomVehicleRepository(appContext) }

  fun openCustomVehicleCreator(editing: CustomVehicleTemplate? = null) {
    _uiState.update {
      it.copy(
        showCustomVehicleCreator = true,
        editingCustomVehicle = editing,
      )
    }
  }

  fun closeCustomVehicleCreator() {
    _uiState.update { it.copy(showCustomVehicleCreator = false, editingCustomVehicle = null) }
  }

  fun importVehicleImageUri(uri: Uri, prefix: String = "veh"): String? =
    vehicleRepo.importImageFromUri(uri, prefix)

  fun saveCustomVehicle(vehicle: CustomVehicleTemplate, addToStageNow: Boolean = true) {
    val updated = runCatching { vehicleRepo.save(vehicle) }.getOrNull() ?: run {
      _uiState.update { it.copy(statusBannerMessage = "Could not save vehicle") }
      return
    }
    com.example.studio.render.CustomVehicleRuntimeRegistry.replaceAll(updated)
    StudioItemPreviewCache.invalidate("custom_veh_${vehicle.id}")
    _uiState.update {
      it.copy(
        customVehicles = updated,
        showCustomVehicleCreator = false,
        editingCustomVehicle = null,
        statusBannerMessage = "Vehicle saved: ${vehicle.name}",
      )
    }
    if (addToStageNow) {
      val saved = updated.firstOrNull { it.id == vehicle.id } ?: vehicle
      addCustomVehicleToStage(saved)
    }
  }

  fun deleteCustomVehicle(vehicleId: String) {
    val updated = vehicleRepo.delete(vehicleId)
    com.example.studio.render.CustomVehicleRuntimeRegistry.replaceAll(updated)
    StudioItemPreviewCache.invalidate("custom_veh_$vehicleId")
    _uiState.update { it.copy(customVehicles = updated, statusBannerMessage = "Vehicle deleted") }
  }

  fun addCustomVehicleToStage(vehicle: CustomVehicleTemplate) {
    val t = _uiState.value.playheadMs
    val dur = _uiState.value.project.durationMs
    val endMs = if (t == 0L) maxOf(dur, 8_000L) else (t + 6_000L).coerceAtMost(MAX_PROJECT_DURATION_MS)
    val newZ = (_uiState.value.project.elements.maxOfOrNull { it.zOrder } ?: 0) + 1
    var createdId = ""
    commitProject { proj ->
      val lane = pickLaneForNewElementInProject(proj, t, endMs)
      val el = StageElement(
        name = vehicle.name,
        type = StageElementType.PROP_VEHICLE,
        zOrder = newZ,
        timelineLane = lane,
        startMs = t,
        endMs = endMs,
        propCategory = PropCategory.CAR,
        customVehicleId = vehicle.id,
        autoWheelSpinSpeed = vehicle.defaultAutoSpinSpeed,
        transformKeyframes = listOf(TransformKeyframe(timeMs = t, x = 0.45f, y = 0.72f, scale = 1.0f)),
      )
      createdId = el.id
      proj.copy(elements = proj.elements + el)
    }
    if (createdId.isNotEmpty()) selectElement(createdId)
  }

  // ---- Timeline Scene Grouping (Multi-Select Group & Reuse Anywhere) ----

  fun toggleTimelineGroupMode() {
    _uiState.update { s ->
      val next = !s.isTimelineGroupMode
      s.copy(
        isTimelineGroupMode = next,
        timelineGroupSelectedElementIds = if (next) emptySet() else emptySet(),
        timelineGroupSelectedAudioIds = if (next) emptySet() else emptySet(),
      )
    }
  }

  fun toggleElementInGroupSelection(elementId: String) {
    _uiState.update { s ->
      val next = s.timelineGroupSelectedElementIds.toMutableSet()
      if (!next.add(elementId)) next.remove(elementId)
      s.copy(timelineGroupSelectedElementIds = next)
    }
  }

  fun toggleAudioInGroupSelection(audioId: String) {
    _uiState.update { s ->
      val next = s.timelineGroupSelectedAudioIds.toMutableSet()
      if (!next.add(audioId)) next.remove(audioId)
      s.copy(timelineGroupSelectedAudioIds = next)
    }
  }

  fun selectAllForTimelineGroup() {
    _uiState.update { s ->
      s.copy(
        isTimelineGroupMode = true,
        timelineGroupSelectedElementIds = s.project.elements.map { it.id }.toSet(),
        timelineGroupSelectedAudioIds = s.project.audioTracks.map { it.id }.toSet(),
      )
    }
  }

  fun clearGroupSelection() {
    _uiState.update {
      it.copy(
        isTimelineGroupMode = false,
        timelineGroupSelectedElementIds = emptySet(),
        timelineGroupSelectedAudioIds = emptySet(),
      )
    }
  }

  fun createTimelineGroupFromSelection(name: String, saveToShelf: Boolean = true) {
    val state = _uiState.value
    val elIds = state.timelineGroupSelectedElementIds.toList()
    val audIds = state.timelineGroupSelectedAudioIds.toList()
    if (elIds.isEmpty() && audIds.isEmpty()) return
    val groupId = java.util.UUID.randomUUID().toString()
    val safeName = name.trim().ifBlank { "Scene Group ${state.project.timelineGroups.size + 1}" }
    val palette = listOf(0xFF38BDF8L, 0xFFA78BFAL, 0xFF34D399L, 0xFFFBBF24L, 0xFFFB7185L)
    val accent = palette[state.project.timelineGroups.size % palette.size]

    commitProject { proj ->
      val memberEls = proj.elements.filter { it.id in elIds }
      val memberAuds = proj.audioTracks.filter { it.id in audIds }
      val groupStart = minOf(
        memberEls.minOfOrNull { it.startMs } ?: Long.MAX_VALUE,
        memberAuds.minOfOrNull { it.startMs } ?: Long.MAX_VALUE,
      ).takeIf { it != Long.MAX_VALUE } ?: 0L
      val groupEnd = maxOf(
        memberEls.maxOfOrNull { it.endMs } ?: 0L,
        memberAuds.maxOfOrNull { it.endMs } ?: 0L,
      ).coerceAtLeast(groupStart + 1_000L)

      val newGroup = TimelineGroup(
        id = groupId,
        name = safeName,
        elementIds = elIds,
        audioTrackIds = audIds,
        collapsed = true,
        accentColorHex = accent,
      )
      val savedShelf = if (saveToShelf) {
        val snapshotEls = memberEls.map { shiftElementTime(it, -groupStart).copy(groupId = null) }
        val snapshotAuds = memberAuds.map { it.copy(startMs = (it.startMs - groupStart).coerceAtLeast(0L), groupId = null) }
        proj.savedSceneGroups + SavedSceneGroup(
          name = safeName,
          durationMs = (groupEnd - groupStart).coerceAtLeast(500L),
          elements = snapshotEls,
          audioTracks = snapshotAuds,
          accentColorHex = accent,
        )
      } else proj.savedSceneGroups

      // Remove newly grouped members from any older group
      val cleanedOld = proj.timelineGroups.mapNotNull { g ->
        val nextE = g.elementIds.filterNot { it in elIds }
        val nextA = g.audioTrackIds.filterNot { it in audIds }
        if (nextE.isEmpty() && nextA.isEmpty()) null else g.copy(elementIds = nextE, audioTrackIds = nextA)
      }
      proj.copy(
        elements = proj.elements.map { if (it.id in elIds) it.copy(groupId = groupId) else it },
        audioTracks = proj.audioTracks.map { if (it.id in audIds) it.copy(groupId = groupId) else it },
        timelineGroups = cleanedOld + newGroup,
        savedSceneGroups = savedShelf,
      )
    }
    _uiState.update {
      it.copy(
        isTimelineGroupMode = false,
        timelineGroupSelectedElementIds = emptySet(),
        timelineGroupSelectedAudioIds = emptySet(),
        statusBannerMessage = "Group \"$safeName\" created (${elIds.size + audIds.size} items)",
      )
    }
  }

  fun toggleTimelineGroupCollapsed(groupId: String) {
    commitProject(recordUndo = false) { proj ->
      proj.copy(
        timelineGroups = proj.timelineGroups.map {
          if (it.id == groupId) it.copy(collapsed = !it.collapsed) else it
        },
      )
    }
  }

  fun ungroupTimelineGroup(groupId: String) {
    commitProject { proj ->
      proj.copy(
        elements = proj.elements.map { if (it.groupId == groupId) it.copy(groupId = null) else it },
        audioTracks = proj.audioTracks.map { if (it.groupId == groupId) it.copy(groupId = null) else it },
        timelineGroups = proj.timelineGroups.filterNot { it.id == groupId },
      )
    }
    _uiState.update { it.copy(statusBannerMessage = "Group ungrouped") }
  }

  fun moveTimelineGroupBy(groupId: String, deltaMs: Long) {
    if (deltaMs == 0L) return
    commitProject { proj ->
      val g = proj.timelineGroups.firstOrNull { it.id == groupId } ?: return@commitProject proj
      val memberEls = proj.elements.filter { it.id in g.elementIds }
      val memberAuds = proj.audioTracks.filter { it.id in g.audioTrackIds }
      val minStart = minOf(
        memberEls.minOfOrNull { it.startMs } ?: Long.MAX_VALUE,
        memberAuds.minOfOrNull { it.startMs } ?: Long.MAX_VALUE,
      ).takeIf { it != Long.MAX_VALUE } ?: 0L
      val clampedDelta = deltaMs.coerceAtLeast(-minStart)
      if (clampedDelta == 0L) return@commitProject proj
      proj.copy(
        elements = proj.elements.map { el ->
          if (el.id in g.elementIds) shiftElementTime(el, clampedDelta) else el
        },
        audioTracks = proj.audioTracks.map { tr ->
          if (tr.id in g.audioTrackIds) tr.copy(startMs = (tr.startMs + clampedDelta).coerceAtLeast(0L)) else tr
        },
      )
    }
  }

  fun duplicateTimelineGroupAtPlayhead(groupId: String) {
    val state = _uiState.value
    val g = state.project.timelineGroups.firstOrNull { it.id == groupId } ?: return
    val memberEls = state.project.elements.filter { it.id in g.elementIds }
    val memberAuds = state.project.audioTracks.filter { it.id in g.audioTrackIds }
    if (memberEls.isEmpty() && memberAuds.isEmpty()) return
    val targetStartMs = state.playheadMs
    insertGroupSnapshotAt(
      groupName = "${g.name} Copy",
      sourceElements = memberEls,
      sourceAudio = memberAuds,
      accentColorHex = g.accentColorHex,
      targetStartMs = targetStartMs,
    )
  }

  fun insertSavedSceneGroupAtPlayhead(savedGroupId: String) {
    val state = _uiState.value
    val sg = state.project.savedSceneGroups.firstOrNull { it.id == savedGroupId } ?: return
    insertGroupSnapshotAt(
      groupName = sg.name,
      sourceElements = sg.elements,
      sourceAudio = sg.audioTracks,
      accentColorHex = sg.accentColorHex,
      targetStartMs = state.playheadMs,
    )
  }

  fun deleteSavedSceneGroup(savedGroupId: String) {
    commitProject { proj ->
      proj.copy(savedSceneGroups = proj.savedSceneGroups.filterNot { it.id == savedGroupId })
    }
  }

  private fun insertGroupSnapshotAt(
    groupName: String,
    sourceElements: List<StageElement>,
    sourceAudio: List<AudioClipTrack>,
    accentColorHex: Long,
    targetStartMs: Long,
  ) {
    if (sourceElements.isEmpty() && sourceAudio.isEmpty()) return
    val safeTargetStartMs = targetStartMs.coerceIn(0L, MAX_PROJECT_DURATION_MS - 200L)
    val origStart = minOf(
      sourceElements.minOfOrNull { it.startMs } ?: Long.MAX_VALUE,
      sourceAudio.minOfOrNull { it.startMs } ?: Long.MAX_VALUE,
    ).takeIf { it != Long.MAX_VALUE } ?: 0L
    val deltaMs = safeTargetStartMs - origStart
    val newGroupId = java.util.UUID.randomUUID().toString()
    val idMap = sourceElements.associate { it.id to java.util.UUID.randomUUID().toString() }

    val clonedElsRaw = sourceElements.map { src ->
      val newId = idMap[src.id] ?: java.util.UUID.randomUUID().toString()
      val shifted = shiftElementTime(src, deltaMs)
      shifted.copy(
        id = newId,
        groupId = newGroupId,
        linkKeyframes = shifted.linkKeyframes.map { lk ->
          lk.copy(
            id = java.util.UUID.randomUUID().toString(),
            parentId = lk.parentId?.let { oldPid -> idMap[oldPid] ?: oldPid },
          )
        },
        transformKeyframes = shifted.transformKeyframes.map { it.copy(id = java.util.UUID.randomUUID().toString()) },
        actionKeyframes = shifted.actionKeyframes.map { it.copy(id = java.util.UUID.randomUUID().toString()) },
        upperActionKeyframes = shifted.upperActionKeyframes.map { it.copy(id = java.util.UUID.randomUUID().toString()) },
        lowerActionKeyframes = shifted.lowerActionKeyframes.map { it.copy(id = java.util.UUID.randomUUID().toString()) },
        expressionKeyframes = shifted.expressionKeyframes.map { it.copy(id = java.util.UUID.randomUUID().toString()) },
        poseKeyframes = shifted.poseKeyframes.map { it.copy(id = java.util.UUID.randomUUID().toString()) },
      )
    }

    val clonedAudsRaw = sourceAudio.map { src ->
      src.copy(
        id = java.util.UUID.randomUUID().toString(),
        groupId = newGroupId,
        startMs = (src.startMs + deltaMs).coerceIn(0L, MAX_PROJECT_DURATION_MS - 200L),
        boundCharacterId = src.boundCharacterId?.let { oldCid -> idMap[oldCid] ?: oldCid },
        volumeEnvelope = src.volumeEnvelope.map { it.copy(id = java.util.UUID.randomUUID().toString()) },
      )
    }

    val newGroup = TimelineGroup(
      id = newGroupId,
      name = groupName,
      elementIds = clonedElsRaw.map { it.id },
      audioTrackIds = clonedAudsRaw.map { it.id },
      collapsed = true,
      accentColorHex = accentColorHex,
    )

    var firstFocusId: String? = null
    commitProject { proj ->
      val maxZ = proj.elements.filter { it.type != StageElementType.BACKGROUND }.maxOfOrNull { it.zOrder } ?: 0
      val bgMinZ = proj.elements.filter { it.type == StageElementType.BACKGROUND }.minOfOrNull { it.zOrder } ?: -10

      // Assign clean non-overlapping lanes preserving internal relative order so clips land right at playheadMs
      val existingElLanes = TimelineLanePlanner.resolveElementLanes(proj.elements)
      val occupiedElIntervals = mutableMapOf<Int, MutableList<Pair<Long, Long>>>()
      proj.elements.forEach { el ->
        val lane = existingElLanes[el.id] ?: 0
        occupiedElIntervals.getOrPut(lane) { mutableListOf() }.add(el.startMs to el.endMs)
      }
      val srcElLaneMap = TimelineLanePlanner.resolveElementLanes(sourceElements)
      val orderedSrcIdByEl = sourceElements.associate { idMap.getValue(it.id) to (srcElLaneMap[it.id] ?: 0) }
      val nonBgIdx = mutableListOf<Int>()
      val placedEls = clonedElsRaw
        .sortedWith(compareBy<StageElement>({ orderedSrcIdByEl[it.id] ?: 0 }, { it.startMs }, { -it.zOrder }))
        .map { el ->
          val prefLane = orderedSrcIdByEl[el.id] ?: 0
          var chosenLane = prefLane
          while (occupiedElIntervals[chosenLane]?.let { TimelineLanePlanner.hasOverlapOnLane(it, el.startMs, el.endMs) } == true) {
            chosenLane++
          }
          occupiedElIntervals.getOrPut(chosenLane) { mutableListOf() }.add(el.startMs to el.endMs)
          val nextZ = if (el.type == StageElementType.BACKGROUND) {
            (bgMinZ - 1).coerceAtLeast(-100)
          } else {
            val z = maxZ + nonBgIdx.size + 1
            nonBgIdx.add(z)
            z
          }
          el.copy(timelineLane = chosenLane, zOrder = nextZ)
        }

      val existingAudLanes = TimelineLanePlanner.resolveAudioLanes(proj.audioTracks)
      val occupiedAudIntervals = mutableMapOf<Int, MutableList<Pair<Long, Long>>>()
      proj.audioTracks.forEach { tr ->
        val lane = existingAudLanes[tr.id] ?: 0
        occupiedAudIntervals.getOrPut(lane) { mutableListOf() }.add(tr.startMs to tr.endMs)
      }
      val srcAudLaneMap = TimelineLanePlanner.resolveAudioLanes(sourceAudio)
      val placedAuds = clonedAudsRaw.mapIndexed { idx, tr ->
        val prefLane = sourceAudio.getOrNull(idx)?.let { srcAudLaneMap[it.id] } ?: 0
        var chosenLane = prefLane
        while (occupiedAudIntervals[chosenLane]?.let { TimelineLanePlanner.hasOverlapOnLane(it, tr.startMs, tr.endMs) } == true) {
          chosenLane++
        }
        occupiedAudIntervals.getOrPut(chosenLane) { mutableListOf() }.add(tr.startMs to tr.endMs)
        tr.copy(timelineLane = chosenLane)
      }

      firstFocusId = placedEls.firstOrNull { it.type != StageElementType.BACKGROUND }?.id ?: placedEls.firstOrNull()?.id
      proj.copy(
        elements = proj.elements + placedEls,
        audioTracks = proj.audioTracks + placedAuds,
        timelineGroups = proj.timelineGroups + newGroup,
      )
    }

    val insertedEndMs = maxOf(
      clonedElsRaw.maxOfOrNull { it.endMs } ?: safeTargetStartMs,
      clonedAudsRaw.maxOfOrNull { it.endMs } ?: safeTargetStartMs,
    )
    _uiState.update {
      it.copy(
        selectedElementId = firstFocusId ?: it.selectedElementId,
        playheadMs = safeTargetStartMs,
        statusBannerMessage = "Inserted \"$groupName\" @ ${"%.1f".format(safeTargetStartMs / 1000f)}s–${"%.1f".format(insertedEndMs / 1000f)}s",
      )
    }
  }

  fun copySelectedElement() {
    val selId = _uiState.value.selectedElementId ?: run {
      _uiState.update { it.copy(statusBannerMessage = "Select a clip first") }
      return
    }
    val el = _uiState.value.project.elements.firstOrNull { it.id == selId } ?: return
    com.example.studio.data.StudioClipboard.copyStageElement(el)
    _uiState.update { it.copy(statusBannerMessage = "Copied: ${el.name}") }
  }

  fun cutSelectedElement() {
    val selId = _uiState.value.selectedElementId ?: run {
      _uiState.update { it.copy(statusBannerMessage = "Select a clip first") }
      return
    }
    val el = _uiState.value.project.elements.firstOrNull { it.id == selId } ?: return
    if (el.locked) {
      _uiState.update { it.copy(statusBannerMessage = "Layer is locked. Unlock to cut.") }
      return
    }
    com.example.studio.data.StudioClipboard.copyStageElement(el)
    deleteSelectedElement()
    _uiState.update { it.copy(statusBannerMessage = "Cut: ${el.name}") }
  }

  fun pasteElementAtPlayhead() {
    val newId = "el_${UUID.randomUUID().toString().take(8)}"
    val pasted = com.example.studio.data.StudioClipboard.pasteStageElement(
      newId = newId,
      targetStartMs = _uiState.value.playheadMs,
    ) ?: run {
      _uiState.update { it.copy(statusBannerMessage = "Clipboard is empty") }
      return
    }
    commitProject(recordUndo = true) { proj ->
      val maxZ = proj.elements.filter { it.type != StageElementType.BACKGROUND }.maxOfOrNull { it.zOrder } ?: 0
      proj.copy(elements = proj.elements + pasted.copy(zOrder = maxZ + 1, timelineLane = -1))
    }
    _uiState.update { it.copy(selectedElementId = newId, statusBannerMessage = "Pasted: ${pasted.name}") }
  }

  fun toggleCharacterVoiceMute(characterId: String) {
    val tracksForChar = _uiState.value.project.audioTracks.filter { it.boundCharacterId == characterId }
    if (tracksForChar.isEmpty()) {
      _uiState.update { it.copy(statusBannerMessage = "No voice clips yet. Tap Mic to record.") }
      return
    }
    val allMuted = tracksForChar.all { it.muted }
    val nextMuted = !allMuted
    commitProject(recordUndo = true) { proj ->
      proj.copy(
        audioTracks = proj.audioTracks.map { tr ->
          if (tr.boundCharacterId == characterId) tr.copy(muted = nextMuted) else tr
        },
      )
    }
    _uiState.update { it.copy(statusBannerMessage = if (nextMuted) "Character muted" else "Character unmuted") }
  }

  override fun onCleared() {
    super.onCleared()
    pausePlayback()
    exportJob?.cancel()
    audioEngine.release()
  }
}
