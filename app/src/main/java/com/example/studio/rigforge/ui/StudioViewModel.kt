package com.example.studio.rigforge.ui
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.studio.data.CustomCharacterRepository
import com.example.studio.data.CustomSceneRepository
import com.example.studio.model.CustomCharacterTemplate
import com.example.studio.rigforge.data.AssetStore
import com.example.studio.rigforge.data.CharacterDraftSummary
import com.example.studio.rigforge.data.DraftRepository
import com.example.studio.rigforge.data.ImportedPack
import com.example.studio.rigforge.data.ManifestSerializer
import com.example.studio.rigforge.data.RigForgeStudioBridge
import com.example.studio.rigforge.data.ZipPackManager
import com.example.studio.rigforge.data.ZipResult
import com.example.studio.rigforge.model.BoneId
import com.example.studio.rigforge.model.CharacterProject
import com.example.studio.rigforge.model.CustomBoneConfig
import com.example.studio.rigforge.model.EditMode
import com.example.studio.rigforge.model.PartConfig
import com.example.studio.rigforge.model.PartGroup
import com.example.studio.rigforge.model.PartSlot
import com.example.studio.rigforge.model.PreviewAnim
import com.example.studio.rigforge.model.RigTemplates
import com.example.studio.rigforge.model.SceneConfig
import com.example.studio.rigforge.model.SmartOverlap
import com.example.studio.rigforge.model.StudioCategory
import com.example.studio.rigforge.model.TemplatePreset
import com.example.studio.rigforge.model.VehicleProject
import com.example.studio.rigforge.model.ViewRigData
import com.example.studio.rigforge.model.ViewSide
import com.example.studio.rigforge.model.WheelConfig
import com.example.studio.rigforge.model.WheelStyle
import com.example.studio.rigforge.rig.RigEngine
import com.example.studio.rigforge.rig.RigMath
import com.example.studio.rigforge.rig.SolvedRig
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.math.roundToInt

enum class CharacterTab(val label: String) {
    PARTS("Parts"),
    BONES("Bones"),
    INSPECTOR("Inspector"),
    PACK("Pack"),
}

enum class VehicleTab(val label: String) {
    BODY("Body"),
    WHEELS("Wheels"),
    ROTOR("Rotor"),
    PACK("Export"),
}

enum class PartToolMode(val label: String) {
    MOVE("Move"),
    SIZE("Size"),
    PIVOT("Pivot"),
    LAYER("Layer"),
    ROTATE("Rotate"),
}

enum class PendingImageTarget {
    PART_SLOT,
    CUSTOM_BONE,
    VEHICLE_BODY,
    VEHICLE_ROTOR,
    VEHICLE_WHEEL,
    SCENE_BG,
}

sealed interface CanvasBackground {
    data object CheckerDark : CanvasBackground
    data object CheckerLight : CanvasBackground
    data class Solid(val colorHex: Long) : CanvasBackground
}

sealed class StudioEvent {
    data class Toast(val message: String, val isError: Boolean = false) : StudioEvent()
    data class ShareZipFile(val file: File, val title: String) : StudioEvent()
    data class ShowManifestPreview(val json: String, val title: String) : StudioEvent()
}

enum class CreatorDockSection(val label: String) {
    NONE("Hidden"),
    POSE("Pose"),
    PARTS("Parts"),
    TOOLS("Tools"),
}

data class StudioUiState(
    val activeCategory: StudioCategory = StudioCategory.HUMAN,
    val activeView: ViewSide = ViewSide.SIDE,
    val editMode: EditMode = EditMode.PART_PNG,
    val activeTool: PartToolMode = PartToolMode.MOVE,
    val activeDockSection: CreatorDockSection = CreatorDockSection.PARTS,
    val isFullscreenCanvas: Boolean = false,
    val characterTab: CharacterTab = CharacterTab.INSPECTOR,
    val vehicleTab: VehicleTab = VehicleTab.BODY,
    val previewAnim: PreviewAnim = PreviewAnim.IDLE,
    val isPlaying: Boolean = true,
    val showSkeleton: Boolean = true,
    val showPngs: Boolean = true,
    val showPivots: Boolean = true,
    val fineNudgeMultiplier: Int = 1,
    val selectedPartSlot: PartSlot = PartSlot.HEAD,
    val selectedBoneId: BoneId = BoneId.CLAVICLE_R,
    val selectedCustomBoneId: String? = null,
    val selectedWheelId: String? = null,
    val characterProjects: Map<StudioCategory, CharacterProject> = emptyMap(),
    val vehicleProject: VehicleProject = VehicleProject(),
    val sceneConfig: SceneConfig = SceneConfig(),
    val estimatedPackBytes: Long = 0L,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val isBusy: Boolean = false,
    val pendingImageTarget: PendingImageTarget = PendingImageTarget.PART_SLOT,
    val wheelSpinEnabled: Boolean = true,
    val vehicleDriveSpeed: Float = 1.0f,
    val cameraResetToken: Int = 0,
    val canvasBackground: CanvasBackground = CanvasBackground.CheckerDark,
    val showBgColorDialog: Boolean = false,
    val showExportDialog: Boolean = false,
    val showPackSheet: Boolean = false,
    val showPartsSheet: Boolean = false,
    val showAddBoneDialog: Boolean = false,
    val showDraftsDialog: Boolean = false,
    val savedDrafts: List<CharacterDraftSummary> = emptyList(),
    val ikModeEnabled: Boolean = false,
    val editingStudioTemplateId: String? = null,
    /** Shown on first launch so the user chooses Human, Animal, Bird, or Vehicle first. */
    val showCategoryPicker: Boolean = true,
) {
    val activeCharacter: CharacterProject
        get() = characterProjects[activeCategory]
            ?: RigTemplates.createProject(if (activeCategory.isCharacter) activeCategory else StudioCategory.HUMAN)

    val activeViewRig: ViewRigData
        get() = activeCharacter.sideView

    val selectedPart: PartConfig
        get() = activeViewRig.getPart(selectedPartSlot)

    val selectedCustomBone: CustomBoneConfig?
        get() = activeViewRig.customBones.firstOrNull { it.id == selectedCustomBoneId }

    val selectedWheel: WheelConfig?
        get() = vehicleProject.wheels.firstOrNull { it.id == selectedWheelId }
            ?: vehicleProject.wheels.firstOrNull()

    /** Parts and Tools open together as one combined dock section. */
    val isPartsToolsOpen: Boolean
        get() = activeDockSection == CreatorDockSection.PARTS || activeDockSection == CreatorDockSection.TOOLS
}

class StudioViewModel(application: Application) : AndroidViewModel(application) {
    val assetStore = AssetStore(application)
    val zipPackManager = ZipPackManager(application, assetStore)
    private val draftRepo = DraftRepository(application)

    private val undoStacks = mutableMapOf<StudioCategory, ArrayDeque<CharacterProject>>()
    private val redoStacks = mutableMapOf<StudioCategory, ArrayDeque<CharacterProject>>()
    private val vehicleUndoStack = ArrayDeque<VehicleProject>()
    private val vehicleRedoStack = ArrayDeque<VehicleProject>()

    private var batchCharacterSnapshot: CharacterProject? = null
    private var batchCharacterCategory: StudioCategory? = null
    private var batchVehicleSnapshot: VehicleProject? = null
    private var lastAutoUndoMs: Long = 0L

    private val _events = MutableSharedFlow<StudioEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<StudioEvent> = _events.asSharedFlow()

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    init {
        refreshEstimatedSize()
        refreshSavedDrafts()
    }

    private fun loadInitialState(): StudioUiState {
        val projects = mutableMapOf<StudioCategory, CharacterProject>()
        listOf(StudioCategory.HUMAN, StudioCategory.ANIMAL, StudioCategory.BIRD).forEach { cat ->
            val loaded = draftRepo.loadCharacterDraft(cat) ?: RigTemplates.createProject(cat)
            val unified = if (loaded.defaultFrontView) loaded.copy(sideView = loaded.frontView, defaultFrontView = false) else loaded
            projects[cat] = unified.copy(frontView = unified.sideView)
        }
        val vehicle = draftRepo.loadVehicleDraft() ?: VehicleProject()
        val scene = draftRepo.loadSceneDraft() ?: SceneConfig()
        return StudioUiState(
            activeCategory = StudioCategory.HUMAN,
            activeView = ViewSide.SIDE,
            characterProjects = projects,
            vehicleProject = vehicle,
            sceneConfig = scene,
            selectedWheelId = vehicle.wheels.firstOrNull()?.id,
        )
    }

    fun chooseInitialCategory(category: StudioCategory) {
        cancelEditBatch()
        if (category.isCharacter) {
            val fresh = RigTemplates.createProject(category)
            undoStacks[category]?.clear()
            redoStacks[category]?.clear()
            _uiState.update { state ->
                state.copy(
                    activeCategory = category,
                    activeView = ViewSide.SIDE,
                    characterProjects = state.characterProjects + (category to fresh),
                    editingStudioTemplateId = null,
                    selectedCustomBoneId = null,
                    showCategoryPicker = false,
                    canUndo = false,
                    canRedo = false,
                    cameraResetToken = state.cameraResetToken + 1,
                )
            }
        } else {
            val freshVehicle = VehicleProject()
            vehicleUndoStack.clear()
            vehicleRedoStack.clear()
            _uiState.update { state ->
                state.copy(
                    activeCategory = category,
                    activeView = ViewSide.SIDE,
                    vehicleProject = freshVehicle,
                    selectedWheelId = freshVehicle.wheels.firstOrNull()?.id,
                    selectedCustomBoneId = null,
                    showCategoryPicker = false,
                    canUndo = false,
                    canRedo = false,
                    cameraResetToken = state.cameraResetToken + 1,
                )
            }
        }
        refreshEstimatedSize()
    }

    fun refreshSavedDrafts() {
        val list = draftRepo.listNamedCharacterDrafts()
        _uiState.update { it.copy(savedDrafts = list) }
    }

    fun openDraftsDialog() {
        refreshSavedDrafts()
        _uiState.update { it.copy(showDraftsDialog = true) }
    }

    fun dismissDraftsDialog() {
        _uiState.update { it.copy(showDraftsDialog = false) }
    }

    fun saveCurrentAsNamedDraft(name: String) {
        val state = _uiState.value
        if (!state.activeCategory.isCharacter) {
            _events.tryEmit(StudioEvent.Toast("Drafts are supported for characters only.", isError = true))
            return
        }
        val cleanName = name.trim().ifEmpty { state.activeCharacter.name }
        val namedProject = state.activeCharacter.copy(name = cleanName)
        val summary = draftRepo.saveNamedCharacterDraft(namedProject, customName = cleanName)
        if (summary != null) {
            refreshSavedDrafts()
            _uiState.update { s ->
                s.copy(
                    characterProjects = s.characterProjects + (namedProject.category to namedProject),
                )
            }
            _events.tryEmit(StudioEvent.Toast("Draft saved: ${summary.name}"))
        } else {
            _events.tryEmit(StudioEvent.Toast("Could not save draft.", isError = true))
        }
    }

    fun loadNamedDraft(id: String) {
        val loaded = draftRepo.loadNamedCharacterDraft(id)
        if (loaded == null) {
            _events.tryEmit(StudioEvent.Toast("Could not load draft.", isError = true))
            return
        }
        val cat = if (loaded.category.isCharacter) loaded.category else StudioCategory.HUMAN
        val unified = loaded.copy(frontView = loaded.sideView)
        cancelEditBatch()
        undoStacks[cat]?.clear()
        redoStacks[cat]?.clear()
        _uiState.update { state ->
            state.copy(
                activeCategory = cat,
                activeView = ViewSide.SIDE,
                characterProjects = state.characterProjects + (cat to unified),
                editingStudioTemplateId = null,
                selectedCustomBoneId = null,
                showDraftsDialog = false,
                showCategoryPicker = false,
                canUndo = false,
                canRedo = false,
                cameraResetToken = state.cameraResetToken + 1,
            )
        }
        refreshEstimatedSize()
        _events.tryEmit(StudioEvent.Toast("Loaded draft: ${unified.name}"))
    }

    fun deleteNamedDraft(id: String) {
        if (draftRepo.deleteNamedCharacterDraft(id)) {
            refreshSavedDrafts()
            _events.tryEmit(StudioEvent.Toast("Draft deleted."))
        }
    }

    fun openCategoryPicker() {
        _uiState.update { it.copy(showCategoryPicker = true) }
    }

    fun dismissCategoryPicker() {
        _uiState.update { it.copy(showCategoryPicker = false) }
    }

    fun openPackSheet() {
        _uiState.update { it.copy(showPackSheet = true) }
    }

    fun dismissPackSheet() {
        _uiState.update { it.copy(showPackSheet = false) }
    }

    fun openPartsSheet() {
        _uiState.update { it.copy(showPartsSheet = true) }
    }

    fun dismissPartsSheet() {
        _uiState.update { it.copy(showPartsSheet = false) }
    }

    fun toggleIkMode() {
        _uiState.update {
            val next = !it.ikModeEnabled
            _events.tryEmit(
                StudioEvent.Toast(
                    if (next) "IK Mode ON: Drag hand/foot to bend elbow/knee" else "IK Mode OFF: Direct bone control",
                ),
            )
            it.copy(ikModeEnabled = next)
        }
    }

    fun clearEditingStudioTemplate() {
        _uiState.update { it.copy(editingStudioTemplateId = null) }
    }

    fun loadExistingStudioCharacter(template: CustomCharacterTemplate) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val res = withContext(Dispatchers.IO) {
                RigForgeStudioBridge.loadTemplateIntoProject(template, assetStore)
            }
            _uiState.update { it.copy(isBusy = false) }
            res.onSuccess { proj ->
                val cat = if (proj.category.isCharacter) proj.category else StudioCategory.HUMAN
                undoStacks[cat]?.clear()
                redoStacks[cat]?.clear()
                _uiState.update {
                    it.copy(
                        activeCategory = cat,
                        activeView = ViewSide.SIDE,
                        characterProjects = it.characterProjects + (cat to proj),
                        editingStudioTemplateId = template.id,
                        showCategoryPicker = false,
                        selectedCustomBoneId = null,
                        cameraResetToken = it.cameraResetToken + 1,
                        canUndo = false,
                        canRedo = false,
                    )
                }
                draftRepo.saveCharacterDraft(proj)
                refreshEstimatedSize()
                _events.tryEmit(StudioEvent.Toast("Editing: ${template.name}"))
            }.onFailure { err ->
                _events.tryEmit(StudioEvent.Toast("Failed to load character: ${err.message}", isError = true))
            }
        }
    }

    fun saveCurrentCharacterToScene(
        addToStageNow: Boolean = true,
        onSaved: (CustomCharacterTemplate, Boolean) -> Unit,
    ) {
        val state = _uiState.value
        if (!state.activeCategory.isCharacter) {
            _events.tryEmit(StudioEvent.Toast("Open a Human, Animal, or Bird to save to scene.", isError = true))
            return
        }
        val app = getApplication<Application>()
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val res = withContext(Dispatchers.IO) {
                RigForgeStudioBridge.exportProjectToTemplate(
                    project = state.activeCharacter,
                    zipPackManager = zipPackManager,
                    characterPartsDir = CustomCharacterRepository.partsDir(app),
                    sceneImagesDir = CustomSceneRepository.imagesDir(app),
                    preserveTemplateId = state.editingStudioTemplateId,
                )
            }
            _uiState.update { it.copy(isBusy = false) }
            res.onSuccess { template ->
                _uiState.update { it.copy(editingStudioTemplateId = null) }
                onSaved(template, addToStageNow)
            }.onFailure { err ->
                _events.tryEmit(StudioEvent.Toast(err.message ?: "Save failed", isError = true))
            }
        }
    }

    fun openAddBoneDialog() {
        _uiState.update { it.copy(showAddBoneDialog = true) }
    }

    fun dismissAddBoneDialog() {
        _uiState.update { it.copy(showAddBoneDialog = false) }
    }

    fun openBgColorDialog() {
        _uiState.update { it.copy(showBgColorDialog = true) }
    }

    fun dismissBgColorDialog() {
        _uiState.update { it.copy(showBgColorDialog = false) }
    }

    fun setCanvasBackground(bg: CanvasBackground) {
        _uiState.update { it.copy(canvasBackground = bg) }
    }

    fun openExportDialog() {
        _uiState.update { it.copy(showExportDialog = true) }
    }

    fun dismissExportDialog() {
        _uiState.update { it.copy(showExportDialog = false) }
    }

    fun requestCameraReset() {
        _uiState.update { it.copy(cameraResetToken = it.cameraResetToken + 1) }
    }

    fun selectCategory(category: StudioCategory) {
        cancelEditBatch()
        _uiState.update { state ->
            val (canU, canR) = if (category.isCharacter) {
                (undoStacks[category]?.isNotEmpty() == true) to (redoStacks[category]?.isNotEmpty() == true)
            } else {
                vehicleUndoStack.isNotEmpty() to vehicleRedoStack.isNotEmpty()
            }
            state.copy(
                activeCategory = category,
                activeView = ViewSide.SIDE,
                selectedCustomBoneId = null,
                canUndo = canU,
                canRedo = canR,
                cameraResetToken = state.cameraResetToken + 1,
            )
        }
        refreshEstimatedSize()
    }

    fun selectView(viewSide: ViewSide) {
        // Unified single-view studio: keep internal view on SIDE for consistent ZIP v4 export.
        _uiState.update { it.copy(activeView = ViewSide.SIDE, selectedCustomBoneId = null) }
    }

    fun setEditMode(mode: EditMode) {
        _uiState.update { it.copy(editMode = mode, selectedCustomBoneId = null) }
    }

    fun setActiveTool(tool: PartToolMode) {
        _uiState.update { it.copy(activeTool = tool) }
    }

    fun selectCharacterTab(tab: CharacterTab) {
        _uiState.update { it.copy(characterTab = tab) }
    }

    fun selectVehicleTab(tab: VehicleTab) {
        _uiState.update { it.copy(vehicleTab = tab) }
    }

    fun selectPreviewAnim(anim: PreviewAnim) {
        _uiState.update { it.copy(previewAnim = anim, isPlaying = true) }
    }

    fun togglePlaying() {
        _uiState.update { it.copy(isPlaying = !it.isPlaying) }
    }

    fun toggleSkeleton() {
        _uiState.update { it.copy(showSkeleton = !it.showSkeleton) }
    }

    fun togglePngs() {
        _uiState.update { it.copy(showPngs = !it.showPngs) }
    }

    fun togglePivots() {
        _uiState.update { it.copy(showPivots = !it.showPivots) }
    }

    fun toggleDockSection(section: CreatorDockSection) {
        _uiState.update { state ->
            val next = when {
                section == CreatorDockSection.PARTS || section == CreatorDockSection.TOOLS -> {
                    if (state.isPartsToolsOpen && !state.isFullscreenCanvas) CreatorDockSection.NONE
                    else CreatorDockSection.PARTS
                }
                state.activeDockSection == section && !state.isFullscreenCanvas -> CreatorDockSection.NONE
                else -> section
            }
            state.copy(
                activeDockSection = next,
                isFullscreenCanvas = false,
            )
        }
    }

    fun toggleFullscreenCanvas() {
        _uiState.update { it.copy(isFullscreenCanvas = !it.isFullscreenCanvas) }
    }

    fun toggleEditMode() {
        _uiState.update { state ->
            val nextMode = if (state.editMode == EditMode.BONE) EditMode.PART_PNG else EditMode.BONE
            state.copy(editMode = nextMode, selectedCustomBoneId = null)
        }
    }

    fun toggleFlipSelected() {
        val state = _uiState.value
        val cb = state.selectedCustomBone
        if (cb != null) {
            updateCustomBone(cb.id, pushUndo = true) { it.copy(flipH = !it.flipH) }
        } else {
            updateSelectedPart({ it.copy(flipH = !it.flipH) }, pushUndo = true)
        }
    }

    fun deleteSelectedSelection() {
        val state = _uiState.value
        val cb = state.selectedCustomBone
        when {
            cb != null -> deleteCustomBone(cb.id)
            state.selectedPart.localAssetId != null -> clearSelectedPartPng()
            else -> _events.tryEmit(StudioEvent.Toast("No PNG on ${state.selectedPartSlot.displayName}"))
        }
    }

    fun cycleNudgeStep() {
        _uiState.update {
            val next = when (it.fineNudgeMultiplier) {
                1 -> 5
                5 -> 10
                else -> 1
            }
            it.copy(fineNudgeMultiplier = next)
        }
    }

    fun selectPart(slot: PartSlot) {
        _uiState.update {
            it.copy(
                selectedPartSlot = slot,
                selectedBoneId = slot.attachedBone,
                selectedCustomBoneId = null,
                editMode = EditMode.PART_PNG,
            )
        }
    }

    fun selectBone(boneId: BoneId) {
        val matchingPart = _uiState.value.activeViewRig.parts.firstOrNull {
            it.visible && it.slot.attachedBone == boneId
        }?.slot ?: _uiState.value.selectedPartSlot
        _uiState.update {
            it.copy(
                selectedBoneId = boneId,
                selectedPartSlot = matchingPart,
                selectedCustomBoneId = null,
                editMode = EditMode.BONE,
            )
        }
    }

    fun selectCustomBone(boneId: String?) {
        _uiState.update { it.copy(selectedCustomBoneId = boneId) }
    }

    fun selectWheel(wheelId: String?) {
        _uiState.update { it.copy(selectedWheelId = wheelId) }
    }

    fun toggleWheelSpin() {
        _uiState.update { it.copy(wheelSpinEnabled = !it.wheelSpinEnabled) }
    }

    fun setVehicleDriveSpeed(speed: Float) {
        _uiState.update { it.copy(vehicleDriveSpeed = speed.coerceIn(0f, 3f)) }
    }

    fun setPendingImageTarget(target: PendingImageTarget) {
        _uiState.update { it.copy(pendingImageTarget = target) }
    }

    fun handlePickedImage(uri: Uri) {
        val target = _uiState.value.pendingImageTarget
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val assetId = withContext(Dispatchers.IO) { assetStore.importFromUri(uri) }
            _uiState.update { it.copy(isBusy = false) }
            if (assetId == null) {
                _events.tryEmit(StudioEvent.Toast("Could not decode selected PNG image.", isError = true))
                return@launch
            }
            when (target) {
                PendingImageTarget.PART_SLOT -> {
                    val slot = _uiState.value.selectedPartSlot
                    mutateActiveCharacter(pushUndo = true) { project ->
                        project.updateView(_uiState.value.activeView) { view ->
                            view.updatePart(slot) {
                                it.copy(
                                    localAssetId = assetId,
                                    visible = true,
                                    useVectorFallback = false,
                                )
                            }
                        }
                    }
                    _events.tryEmit(StudioEvent.Toast("Attached PNG to ${slot.displayName}"))
                }

                PendingImageTarget.CUSTOM_BONE -> {
                    val cbId = _uiState.value.selectedCustomBoneId ?: return@launch
                    mutateActiveCharacter(pushUndo = true) { project ->
                        project.updateView(_uiState.value.activeView) { view ->
                            view.copy(customBones = view.customBones.map {
                                if (it.id == cbId) it.copy(localAssetId = assetId, visible = true) else it
                            })
                        }
                    }
                    _events.tryEmit(StudioEvent.Toast("Attached PNG to extra bone"))
                }

                PendingImageTarget.VEHICLE_BODY -> {
                    mutateVehicle { it.copy(bodyAssetId = assetId) }
                    _events.tryEmit(StudioEvent.Toast("Vehicle body PNG loaded"))
                }

                PendingImageTarget.VEHICLE_ROTOR -> {
                    mutateVehicle { it.copy(rotorAssetId = assetId, rotorSpinSpeed = if (it.rotorSpinSpeed == 0f) 4.5f else it.rotorSpinSpeed) }
                    _events.tryEmit(StudioEvent.Toast("Vehicle rotor PNG loaded"))
                }

                PendingImageTarget.VEHICLE_WHEEL -> {
                    val wId = _uiState.value.selectedWheel?.id ?: return@launch
                    mutateVehicle { v ->
                        v.copy(wheels = v.wheels.map {
                            if (it.id == wId) it.copy(customImageAssetId = assetId, style = WheelStyle.CUSTOM_PNG) else it
                        })
                    }
                    _events.tryEmit(StudioEvent.Toast("Custom wheel PNG loaded"))
                }

                PendingImageTarget.SCENE_BG -> {
                    _uiState.update { it.copy(sceneConfig = it.sceneConfig.copy(localAssetId = assetId)) }
                    draftRepo.saveSceneDraft(_uiState.value.sceneConfig)
                    _events.tryEmit(StudioEvent.Toast("Scene background PNG loaded"))
                }
            }
            refreshEstimatedSize()
        }
    }

    fun clearSelectedPartPng() {
        val slot = _uiState.value.selectedPartSlot
        mutateActiveCharacter(pushUndo = true) { project ->
            project.updateView(_uiState.value.activeView) { view ->
                view.updatePart(slot) { it.copy(localAssetId = null, useVectorFallback = true) }
            }
        }
        refreshEstimatedSize()
    }

    fun updateSelectedPart(
        transform: (PartConfig) -> PartConfig,
        pushUndo: Boolean = false,
        continuous: Boolean = false,
    ) {
        val slot = _uiState.value.selectedPartSlot
        mutateActiveCharacter(pushUndo = pushUndo, continuous = continuous) { project ->
            project.updateView(_uiState.value.activeView) { view ->
                RigHierarchyOps.applyPartTransformWithFaceSync(view, slot, transform)
            }
        }
    }

    fun shiftPartLayerWithChildren(slot: PartSlot, delta: Int) {
        mutateActiveCharacter(pushUndo = true) { project ->
            project.updateView(ViewSide.SIDE) { view ->
                RigHierarchyOps.shiftPartLayerWithChildren(view, slot, delta)
            }
        }
    }

    fun shiftBoneLayerWithChildren(boneId: BoneId, delta: Int) {
        mutateActiveCharacter(pushUndo = true) { project ->
            project.updateView(ViewSide.SIDE) { view ->
                RigHierarchyOps.shiftBoneLayerWithChildren(view, boneId, delta)
            }
        }
    }

    fun shiftCustomBoneLayerWithChildren(customBoneId: String, delta: Int) {
        mutateActiveCharacter(pushUndo = true) { project ->
            project.updateView(ViewSide.SIDE) { view ->
                RigHierarchyOps.shiftCustomBoneLayerWithChildren(view, customBoneId, delta)
            }
        }
    }

    fun setPartLayerOffsetWithChildren(slot: PartSlot, targetOffset: Int, continuous: Boolean = true) {
        val current = _uiState.value.activeViewRig.getPart(slot).layerOffset
        val delta = targetOffset.coerceIn(-25, 25) - current
        if (delta == 0) return
        mutateActiveCharacter(pushUndo = !continuous, continuous = continuous) { project ->
            project.updateView(ViewSide.SIDE) { view ->
                RigHierarchyOps.shiftPartLayerWithChildren(view, slot, delta)
            }
        }
    }

    fun setBoneLayerOffsetWithChildren(boneId: BoneId, targetOffset: Int, continuous: Boolean = true) {
        val viewRig = _uiState.value.activeViewRig
        val current = viewRig.parts.firstOrNull { it.slot.attachedBone == boneId }?.layerOffset
            ?: _uiState.value.selectedPart.layerOffset
        val delta = targetOffset.coerceIn(-25, 25) - current
        if (delta == 0) return
        mutateActiveCharacter(pushUndo = !continuous, continuous = continuous) { project ->
            project.updateView(ViewSide.SIDE) { view ->
                RigHierarchyOps.shiftBoneLayerWithChildren(view, boneId, delta)
            }
        }
    }

    fun setCustomBoneLayerOffsetWithChildren(customBoneId: String, targetOffset: Int, continuous: Boolean = true) {
        val current = _uiState.value.activeViewRig.customBones.firstOrNull { it.id == customBoneId }?.layerOffset ?: return
        val delta = targetOffset.coerceIn(-25, 25) - current
        if (delta == 0) return
        mutateActiveCharacter(pushUndo = !continuous, continuous = continuous) { project ->
            project.updateView(ViewSide.SIDE) { view ->
                RigHierarchyOps.shiftCustomBoneLayerWithChildren(view, customBoneId, delta)
            }
        }
    }

    fun togglePartVisibility(slot: PartSlot) {
        mutateActiveCharacter(pushUndo = true) { project ->
            project.updateView(_uiState.value.activeView) { view ->
                val current = view.getPart(slot)
                view.updatePart(slot) { it.copy(visible = !current.visible) }
            }
        }
    }

    fun switchLimbMode(group: PartGroup, useFull: Boolean) {
        mutateActiveCharacter(pushUndo = true) { project ->
            project.updateView(_uiState.value.activeView) { view ->
                view.copy(parts = SmartOverlap.switchLimbMode(view.parts, group, useFull))
            }
        }
    }

    fun updateSelectedBoneOffset(x: Float, y: Float, pushUndo: Boolean = false, continuous: Boolean = false) {
        val bone = _uiState.value.selectedBoneId
        mutateActiveCharacter(pushUndo = pushUndo, continuous = continuous) { project ->
            project.updateView(_uiState.value.activeView) { view -> view.setBoneOffset(bone, x, y) }
        }
    }

    fun updateSelectedBoneScale(scale: Float) {
        val bone = _uiState.value.selectedBoneId
        mutateActiveCharacter(pushUndo = false, continuous = true) { project ->
            project.updateView(_uiState.value.activeView) { view -> view.setBoneScale(bone, scale) }
        }
    }

    fun updateSelectedBoneRotation(deg: Float) {
        val bone = _uiState.value.selectedBoneId
        mutateActiveCharacter(pushUndo = false, continuous = true) { project ->
            project.updateView(_uiState.value.activeView) { view -> view.setBoneRotation(bone, deg) }
        }
    }

    fun resetSelectedTransform() {
        val state = _uiState.value
        if (!state.activeCategory.isCharacter) {
            if (state.vehicleTab == VehicleTab.ROTOR) {
                mutateVehicle { it.copy(rotorXNorm = 0.5f, rotorYNorm = 0.16f, rotorScale = 1.0f) }
            } else {
                val w = state.selectedWheel ?: return
                updateWheel(w.id) { it.copy(radiusNorm = 0.22f, spinMultiplier = 1f) }
            }
            return
        }
        val cbId = state.selectedCustomBoneId
        mutateActiveCharacter(pushUndo = true) { project ->
            project.updateView(ViewSide.SIDE) { view ->
                when {
                    cbId != null -> view.copy(customBones = view.customBones.map {
                        if (it.id == cbId) it.copy(offsetXNorm = 0f, offsetYNorm = 0f, angleDeg = 0f, scale = 1f, lengthNorm = 0.14f) else it
                    })
                    state.editMode == EditMode.PART_PNG -> RigHierarchyOps.applyPartTransformWithFaceSync(
                        view = view,
                        slot = state.selectedPartSlot,
                    ) {
                        val (dxDef, dyDef) = RigTemplates.defaultSlotOffset(state.activeCategory, it.slot)
                        it.copy(
                            offsetXNorm = dxDef,
                            offsetYNorm = dyDef,
                            scale = 1f,
                            rotationDeg = 0f,
                            pivotX = it.slot.defaultPivotX,
                            pivotY = it.slot.defaultPivotY,
                            flipH = false,
                        )
                    }
                    else -> {
                        val bone = state.selectedBoneId
                        view.copy(
                            boneXOffsets = view.boneXOffsets - bone,
                            boneYOffsets = view.boneYOffsets - bone,
                            boneScales = view.boneScales - bone,
                            boneRotations = view.boneRotations - bone,
                        )
                    }
                }
            }
        }
    }

    /** Normalized [-1..1] value for the overlay horizontal X slider bound to the active selection. */
    fun overlayXNorm(state: StudioUiState = _uiState.value): Float {
        if (!state.activeCategory.isCharacter) {
            val raw = if (state.vehicleTab == VehicleTab.ROTOR) state.vehicleProject.rotorXNorm
            else state.selectedWheel?.xNorm ?: 0.5f
            return ((raw - 0.5f) * 2f).coerceIn(-1f, 1f)
        }
        val cb = state.selectedCustomBone
        return when {
            cb != null -> when (state.activeTool) {
                PartToolMode.MOVE -> {
                    val ox = if (cb.attachToParentEnd) currentCustomBoneAnchorOffsetNorm(state, cb).first else cb.offsetXNorm
                    (ox / OVERLAY_BONE_RANGE).coerceIn(-1f, 1f)
                }
                PartToolMode.PIVOT -> ((cb.pivotX - 0.5f) * 2f).coerceIn(-1f, 1f)
                PartToolMode.ROTATE -> (cb.angleDeg / 180f).coerceIn(-1f, 1f)
                PartToolMode.SIZE -> rangeToNorm(cb.scale, 0.3f, 3.0f)
                PartToolMode.LAYER -> 0f
            }
            state.editMode == EditMode.BONE -> when (state.activeTool) {
                PartToolMode.MOVE -> {
                    val ox = currentBoneJointOffsetNorm(state, state.selectedBoneId).first
                    (ox / OVERLAY_BONE_RANGE).coerceIn(-1f, 1f)
                }
                PartToolMode.ROTATE -> {
                    val rot = state.activeViewRig.boneRotations[state.selectedBoneId] ?: 0f
                    (rot / 180f).coerceIn(-1f, 1f)
                }
                PartToolMode.SIZE -> {
                    val sc = state.activeViewRig.boneScales[state.selectedBoneId] ?: 1.0f
                    rangeToNorm(sc, ViewRigData.MIN_BONE_SCALE, ViewRigData.MAX_BONE_SCALE)
                }
                PartToolMode.PIVOT, PartToolMode.LAYER -> 0f
            }
            else -> when (state.activeTool) {
                PartToolMode.MOVE -> (state.selectedPart.offsetXNorm / OVERLAY_PART_RANGE).coerceIn(-1f, 1f)
                PartToolMode.PIVOT -> ((state.selectedPart.pivotX - 0.5f) * 2f).coerceIn(-1f, 1f)
                PartToolMode.ROTATE -> (state.selectedPart.rotationDeg / 180f).coerceIn(-1f, 1f)
                PartToolMode.SIZE -> rangeToNorm(state.selectedPart.scale, 0.25f, 3.0f)
                PartToolMode.LAYER -> 0f
            }
        }
    }

    /** Normalized [-1..1] value for the overlay vertical Y slider bound strictly to the active tool. */
    fun overlayYNorm(state: StudioUiState = _uiState.value): Float {
        if (!state.activeCategory.isCharacter) {
            val raw = if (state.vehicleTab == VehicleTab.ROTOR) state.vehicleProject.rotorYNorm
            else state.selectedWheel?.yNorm ?: 0.5f
            return ((raw - 0.5f) * 2f).coerceIn(-1f, 1f)
        }
        val cb = state.selectedCustomBone
        return when {
            cb != null -> when (state.activeTool) {
                PartToolMode.MOVE -> {
                    val oy = if (cb.attachToParentEnd) currentCustomBoneAnchorOffsetNorm(state, cb).second else cb.offsetYNorm
                    (oy / OVERLAY_BONE_RANGE).coerceIn(-1f, 1f)
                }
                PartToolMode.PIVOT -> ((cb.pivotY - 0.5f) * 2f).coerceIn(-1f, 1f)
                PartToolMode.ROTATE, PartToolMode.SIZE, PartToolMode.LAYER -> 0f
            }
            state.editMode == EditMode.BONE -> when (state.activeTool) {
                PartToolMode.MOVE -> {
                    val oy = currentBoneJointOffsetNorm(state, state.selectedBoneId).second
                    (oy / OVERLAY_BONE_RANGE).coerceIn(-1f, 1f)
                }
                PartToolMode.ROTATE, PartToolMode.SIZE, PartToolMode.PIVOT, PartToolMode.LAYER -> 0f
            }
            else -> when (state.activeTool) {
                PartToolMode.MOVE -> (state.selectedPart.offsetYNorm / OVERLAY_PART_RANGE).coerceIn(-1f, 1f)
                PartToolMode.PIVOT -> ((state.selectedPart.pivotY - 0.5f) * 2f).coerceIn(-1f, 1f)
                PartToolMode.ROTATE, PartToolMode.SIZE, PartToolMode.LAYER -> 0f
            }
        }
    }

    fun overlayXReadout(state: StudioUiState = _uiState.value): String {
        if (!state.activeCategory.isCharacter) {
            return String.format("%+d", (overlayXNorm(state) * 100f).roundToInt())
        }
        val cb = state.selectedCustomBone
        return when (state.activeTool) {
            PartToolMode.ROTATE -> {
                val deg = when {
                    cb != null -> cb.angleDeg
                    state.editMode == EditMode.BONE -> state.activeViewRig.boneRotations[state.selectedBoneId] ?: 0f
                    else -> state.selectedPart.rotationDeg
                }
                String.format("%+.0f°", deg)
            }
            PartToolMode.SIZE -> {
                val sc = when {
                    cb != null -> cb.scale
                    state.editMode == EditMode.BONE -> state.activeViewRig.boneScales[state.selectedBoneId] ?: 1.0f
                    else -> state.selectedPart.scale
                }
                String.format("%.2fx", sc)
            }
            PartToolMode.LAYER -> "Z"
            PartToolMode.PIVOT -> if (cb == null && state.editMode == EditMode.BONE) "—"
            else String.format("%+d", (overlayXNorm(state) * 100f).roundToInt())
            PartToolMode.MOVE -> String.format("%+d", (overlayXNorm(state) * 100f).roundToInt())
        }
    }

    fun overlayYReadout(state: StudioUiState = _uiState.value): String {
        if (!state.activeCategory.isCharacter) {
            return String.format("%+d", (overlayYNorm(state) * 100f).roundToInt())
        }
        val cb = state.selectedCustomBone
        return when (state.activeTool) {
            PartToolMode.ROTATE, PartToolMode.SIZE, PartToolMode.LAYER -> "—"
            PartToolMode.PIVOT -> if (cb == null && state.editMode == EditMode.BONE) "—"
            else String.format("%+d", (overlayYNorm(state) * 100f).roundToInt())
            PartToolMode.MOVE -> String.format("%+d", (overlayYNorm(state) * 100f).roundToInt())
        }
    }

    private fun rangeToNorm(value: Float, min: Float, max: Float): Float {
        return (((value - min) / (max - min)) * 2f - 1f).coerceIn(-1f, 1f)
    }

    private fun normToRange(norm: Float, min: Float, max: Float): Float {
        return (min + ((norm.coerceIn(-1f, 1f) + 1f) * 0.5f) * (max - min)).coerceIn(min, max)
    }

    fun setOverlayX(normValue: Float) {
        val v = normValue.coerceIn(-1f, 1f)
        val state = _uiState.value
        if (!state.activeCategory.isCharacter) {
            val mapped = (v * 0.5f + 0.5f).coerceIn(0f, 1f)
            if (state.vehicleTab == VehicleTab.ROTOR) updateRotor(xNorm = mapped)
            else state.selectedWheel?.let { w -> updateWheel(w.id, continuous = true) { it.copy(xNorm = mapped) } }
            return
        }
        if (state.activeTool == PartToolMode.LAYER) return
        val cbId = state.selectedCustomBoneId
        when {
            cbId != null -> when (state.activeTool) {
                PartToolMode.MOVE -> {
                    val cb = state.activeViewRig.customBones.firstOrNull { it.id == cbId } ?: return
                    if (cb.attachToParentEnd) {
                        val (_, curY) = currentCustomBoneAnchorOffsetNorm(state, cb)
                        moveCustomBoneAutoStretchToOffset(cb, v * OVERLAY_BONE_RANGE, curY, pushUndo = false, continuous = true)
                    } else {
                        updateCustomBone(cbId, continuous = true) {
                            it.copy(offsetXNorm = (v * OVERLAY_BONE_RANGE).coerceIn(-1.2f, 1.2f))
                        }
                    }
                }
                PartToolMode.PIVOT -> updateCustomBone(cbId, continuous = true) {
                    it.copy(pivotX = (v * 0.5f + 0.5f).coerceIn(0f, 1f))
                }
                PartToolMode.ROTATE -> updateCustomBone(cbId, continuous = true) {
                    it.copy(angleDeg = (v * 180f).coerceIn(-180f, 180f))
                }
                PartToolMode.SIZE -> updateCustomBone(cbId, continuous = true) {
                    it.copy(scale = normToRange(v, 0.3f, 3.0f))
                }
                PartToolMode.LAYER -> Unit
            }
            state.editMode == EditMode.BONE -> when (state.activeTool) {
                PartToolMode.MOVE -> {
                    val bone = state.selectedBoneId
                    if (isChainLockedBone(state.activeCategory, bone)) {
                        val (_, curY) = currentBoneJointOffsetNorm(state, bone)
                        moveStandardBoneAutoStretchToOffset(bone, v * OVERLAY_BONE_RANGE, curY, pushUndo = false, continuous = true)
                    } else {
                        val curY = state.activeViewRig.boneYOffsets[bone] ?: 0f
                        mutateActiveCharacter(pushUndo = false, continuous = true) { project ->
                            project.updateView(ViewSide.SIDE) { view ->
                                view.setBoneOffset(bone, v * OVERLAY_BONE_RANGE, curY)
                            }
                        }
                    }
                }
                PartToolMode.ROTATE -> updateSelectedBoneRotation(v * 180f)
                PartToolMode.SIZE -> updateSelectedBoneScale(
                    normToRange(v, ViewRigData.MIN_BONE_SCALE, ViewRigData.MAX_BONE_SCALE),
                )
                PartToolMode.PIVOT, PartToolMode.LAYER -> Unit
            }
            else -> when (state.activeTool) {
                PartToolMode.MOVE -> updateSelectedPart({ it.copy(offsetXNorm = v * OVERLAY_PART_RANGE) }, continuous = true)
                PartToolMode.PIVOT -> updateSelectedPart({ it.copy(pivotX = (v * 0.5f + 0.5f).coerceIn(0f, 1f)) }, continuous = true)
                PartToolMode.ROTATE -> updateSelectedPart({ it.copy(rotationDeg = (v * 180f).coerceIn(-180f, 180f)) }, continuous = true)
                PartToolMode.SIZE -> updateSelectedPart({ it.copy(scale = normToRange(v, 0.25f, 3.0f)) }, continuous = true)
                PartToolMode.LAYER -> Unit
            }
        }
    }

    fun setOverlayY(normValue: Float) {
        val v = normValue.coerceIn(-1f, 1f)
        val state = _uiState.value
        if (!state.activeCategory.isCharacter) {
            val mapped = (v * 0.5f + 0.5f).coerceIn(0f, 1f)
            if (state.vehicleTab == VehicleTab.ROTOR) updateRotor(yNorm = mapped)
            else state.selectedWheel?.let { w -> updateWheel(w.id, continuous = true) { it.copy(yNorm = mapped) } }
            return
        }
        val cbId = state.selectedCustomBoneId
        when {
            cbId != null -> when (state.activeTool) {
                PartToolMode.MOVE -> {
                    val cb = state.activeViewRig.customBones.firstOrNull { it.id == cbId } ?: return
                    if (cb.attachToParentEnd) {
                        val (curX, _) = currentCustomBoneAnchorOffsetNorm(state, cb)
                        moveCustomBoneAutoStretchToOffset(cb, curX, v * OVERLAY_BONE_RANGE, pushUndo = false, continuous = true)
                    } else {
                        updateCustomBone(cbId, continuous = true) {
                            it.copy(offsetYNorm = (v * OVERLAY_BONE_RANGE).coerceIn(-1.2f, 1.2f))
                        }
                    }
                }
                PartToolMode.PIVOT -> updateCustomBone(cbId, continuous = true) {
                    it.copy(pivotY = (v * 0.5f + 0.5f).coerceIn(0f, 1f))
                }
                PartToolMode.ROTATE, PartToolMode.SIZE, PartToolMode.LAYER -> Unit
            }
            state.editMode == EditMode.BONE -> when (state.activeTool) {
                PartToolMode.MOVE -> {
                    val bone = state.selectedBoneId
                    if (isChainLockedBone(state.activeCategory, bone)) {
                        val (curX, _) = currentBoneJointOffsetNorm(state, bone)
                        moveStandardBoneAutoStretchToOffset(bone, curX, v * OVERLAY_BONE_RANGE, pushUndo = false, continuous = true)
                    } else {
                        val curX = state.activeViewRig.boneXOffsets[bone] ?: 0f
                        mutateActiveCharacter(pushUndo = false, continuous = true) { project ->
                            project.updateView(ViewSide.SIDE) { view ->
                                view.setBoneOffset(bone, curX, v * OVERLAY_BONE_RANGE)
                            }
                        }
                    }
                }
                PartToolMode.ROTATE, PartToolMode.SIZE, PartToolMode.PIVOT, PartToolMode.LAYER -> Unit
            }
            else -> when (state.activeTool) {
                PartToolMode.MOVE -> updateSelectedPart({ it.copy(offsetYNorm = v * OVERLAY_PART_RANGE) }, continuous = true)
                PartToolMode.PIVOT -> updateSelectedPart({ it.copy(pivotY = (v * 0.5f + 0.5f).coerceIn(0f, 1f)) }, continuous = true)
                PartToolMode.ROTATE, PartToolMode.SIZE, PartToolMode.LAYER -> Unit
            }
        }
    }

    private fun isChainLockedBone(category: StudioCategory, boneId: BoneId): Boolean {
        if (boneId.parent == null) return false
        return RigEngine.getRestSpecs(category, ViewSide.SIDE)[boneId]?.attachToParentEnd == true
    }

    /** Computes current joint displacement relative to parent rest tip (for auto-stretch MOVE sliders). */
    private fun currentBoneJointOffsetNorm(state: StudioUiState, boneId: BoneId): Pair<Float, Float> {
        if (!isChainLockedBone(state.activeCategory, boneId)) {
            return (state.activeViewRig.boneXOffsets[boneId] ?: 0f) to (state.activeViewRig.boneYOffsets[boneId] ?: 0f)
        }
        val parent = boneId.parent ?: return 0f to 0f
        return currentBoneTipOffsetNorm(state, parent)
    }

    private fun currentCustomBoneAnchorOffsetNorm(state: StudioUiState, cb: CustomBoneConfig): Pair<Float, Float> {
        val parentCbId = cb.parentCustomBoneId
        return if (parentCbId != null) {
            currentCustomBoneTipOffsetNorm(state, parentCbId)
        } else {
            currentBoneTipOffsetNorm(state, cb.parentBone)
        }
    }

    /**
     * Parent Bone Auto-Stretch Lock: moves a chain-locked child bone's origin by stretching/rotating
     * its parent bone so the joint stays 100% locked with zero gap, leaving the child's own scale & rotation untouched.
     */
    private fun moveStandardBoneAutoStretch(
        boneId: BoneId,
        worldDeltaNorm: Offset,
        pushUndo: Boolean,
        continuous: Boolean,
    ) {
        val state = _uiState.value
        val parent = boneId.parent ?: return
        val rigH = 400f
        val cur = RigEngine.solveRig(
            viewRig = state.activeViewRig,
            category = state.activeCategory,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset.Zero,
            rigHeightPx = rigH,
            anim = state.previewAnim,
            timeSec = 0f,
            applyAnimation = false,
        )
        val curParent = cur.bones[parent] ?: return
        val desiredParentEnd = curParent.end + Offset(worldDeltaNorm.x * rigH, worldDeltaNorm.y * rigH)
        val res = RigEngine.solveEndpointToScaleAndRotation(
            boneId = parent,
            newTipScreenPos = desiredParentEnd,
            solvedRig = cur,
            category = state.activeCategory,
            viewSide = ViewSide.SIDE,
        ) ?: return
        mutateActiveCharacter(pushUndo = pushUndo, continuous = continuous) { project ->
            project.updateView(ViewSide.SIDE) { view ->
                view.setBoneOffset(boneId, 0f, 0f)
                    .setBoneScale(parent, res.first)
                    .setBoneRotation(parent, res.second)
            }
        }
    }

    private fun moveStandardBoneAutoStretchToOffset(
        boneId: BoneId,
        targetDxNorm: Float,
        targetDyNorm: Float,
        pushUndo: Boolean,
        continuous: Boolean,
    ) {
        val state = _uiState.value
        val parent = boneId.parent ?: return
        val (curDx, curDy) = currentBoneTipOffsetNorm(state, parent)
        moveStandardBoneAutoStretch(
            boneId = boneId,
            worldDeltaNorm = Offset(targetDxNorm - curDx, targetDyNorm - curDy),
            pushUndo = pushUndo,
            continuous = continuous,
        )
    }

    private fun moveCustomBoneAutoStretch(
        cb: CustomBoneConfig,
        worldDeltaNorm: Offset,
        pushUndo: Boolean,
        continuous: Boolean,
    ) {
        val state = _uiState.value
        val rigH = 400f
        val cur = RigEngine.solveRig(
            viewRig = state.activeViewRig,
            category = state.activeCategory,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset.Zero,
            rigHeightPx = rigH,
            anim = state.previewAnim,
            timeSec = 0f,
            applyAnimation = false,
        )
        val parentCbId = cb.parentCustomBoneId
        if (parentCbId != null) {
            val curParent = cur.customBones.firstOrNull { it.config.id == parentCbId } ?: return
            val desiredEnd = curParent.end + Offset(worldDeltaNorm.x * rigH, worldDeltaNorm.y * rigH)
            val res = RigEngine.solveCustomBoneEndpoint(parentCbId, desiredEnd, cur) ?: return
            mutateActiveCharacter(pushUndo = pushUndo, continuous = continuous) { project ->
                project.updateView(ViewSide.SIDE) { view ->
                    view.copy(customBones = view.customBones.map {
                        when (it.id) {
                            cb.id -> it.copy(offsetXNorm = 0f, offsetYNorm = 0f)
                            parentCbId -> it.copy(lengthNorm = res.first, angleDeg = res.second)
                            else -> it
                        }
                    })
                }
            }
        } else {
            val parent = cb.parentBone
            val curParent = cur.bones[parent] ?: return
            val desiredEnd = curParent.end + Offset(worldDeltaNorm.x * rigH, worldDeltaNorm.y * rigH)
            val res = RigEngine.solveEndpointToScaleAndRotation(
                boneId = parent,
                newTipScreenPos = desiredEnd,
                solvedRig = cur,
                category = state.activeCategory,
                viewSide = ViewSide.SIDE,
            ) ?: return
            mutateActiveCharacter(pushUndo = pushUndo, continuous = continuous) { project ->
                project.updateView(ViewSide.SIDE) { view ->
                    view.setBoneScale(parent, res.first)
                        .setBoneRotation(parent, res.second)
                        .copy(customBones = view.customBones.map {
                            if (it.id == cb.id) it.copy(offsetXNorm = 0f, offsetYNorm = 0f) else it
                        })
                }
            }
        }
    }

    private fun moveCustomBoneAutoStretchToOffset(
        cb: CustomBoneConfig,
        targetDxNorm: Float,
        targetDyNorm: Float,
        pushUndo: Boolean,
        continuous: Boolean,
    ) {
        val state = _uiState.value
        val (curDx, curDy) = currentCustomBoneAnchorOffsetNorm(state, cb)
        moveCustomBoneAutoStretch(
            cb = cb,
            worldDeltaNorm = Offset(targetDxNorm - curDx, targetDyNorm - curDy),
            pushUndo = pushUndo,
            continuous = continuous,
        )
    }

    private fun currentBoneTipOffsetNorm(state: StudioUiState, boneId: BoneId): Pair<Float, Float> {
        val rigH = 400f
        val cur = RigEngine.solveRig(
            viewRig = state.activeViewRig,
            category = state.activeCategory,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset.Zero,
            rigHeightPx = rigH,
            anim = state.previewAnim,
            timeSec = 0f,
            applyAnimation = false,
        )
        val rest = RigEngine.solveRig(
            viewRig = state.activeViewRig.copy(
                boneScales = state.activeViewRig.boneScales - boneId,
                boneRotations = state.activeViewRig.boneRotations - boneId,
            ),
            category = state.activeCategory,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset.Zero,
            rigHeightPx = rigH,
            anim = state.previewAnim,
            timeSec = 0f,
            applyAnimation = false,
        )
        val curBone = cur.bones[boneId] ?: return 0f to 0f
        val restBone = rest.bones[boneId] ?: return 0f to 0f
        val curLocal = curBone.end - curBone.origin
        val restLocal = restBone.end - restBone.origin
        return ((curLocal.x - restLocal.x) / rigH) to ((curLocal.y - restLocal.y) / rigH)
    }

    private fun applyBoneTipOffsetNorm(boneId: BoneId, dxNorm: Float, dyNorm: Float) {
        val state = _uiState.value
        val rigH = 400f
        val cur = RigEngine.solveRig(
            viewRig = state.activeViewRig,
            category = state.activeCategory,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset.Zero,
            rigHeightPx = rigH,
            anim = state.previewAnim,
            timeSec = 0f,
            applyAnimation = false,
        )
        val rest = RigEngine.solveRig(
            viewRig = state.activeViewRig.copy(
                boneScales = state.activeViewRig.boneScales - boneId,
                boneRotations = state.activeViewRig.boneRotations - boneId,
            ),
            category = state.activeCategory,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset.Zero,
            rigHeightPx = rigH,
            anim = state.previewAnim,
            timeSec = 0f,
            applyAnimation = false,
        )
        val curBone = cur.bones[boneId] ?: return
        val restBone = rest.bones[boneId] ?: return
        val restLocal = restBone.end - restBone.origin
        val desiredTip = curBone.origin + restLocal + Offset(dxNorm * rigH, dyNorm * rigH)
        val res = RigEngine.solveEndpointToScaleAndRotation(
            boneId = boneId,
            newTipScreenPos = desiredTip,
            solvedRig = cur,
            category = state.activeCategory,
            viewSide = ViewSide.SIDE,
        ) ?: return
        mutateActiveCharacter(pushUndo = false, continuous = true) { project ->
            project.updateView(ViewSide.SIDE) { view ->
                view.setBoneScale(boneId, res.first).setBoneRotation(boneId, res.second)
            }
        }
    }

    private fun currentCustomBoneTipOffsetNorm(state: StudioUiState, cbId: String): Pair<Float, Float> {
        val rigH = 400f
        val cur = RigEngine.solveRig(
            viewRig = state.activeViewRig,
            category = state.activeCategory,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset.Zero,
            rigHeightPx = rigH,
            anim = state.previewAnim,
            timeSec = 0f,
            applyAnimation = false,
        )
        val cb = cur.customBones.firstOrNull { it.config.id == cbId } ?: return 0f to 0f
        val rel = cb.end - cb.origin
        return (rel.x / rigH) to ((rel.y - 0.14f * rigH) / rigH)
    }

    private fun applyCustomBoneTipOffsetNorm(cbId: String, dxNorm: Float, dyNorm: Float) {
        val state = _uiState.value
        val rigH = 400f
        val cur = RigEngine.solveRig(
            viewRig = state.activeViewRig,
            category = state.activeCategory,
            viewSide = ViewSide.SIDE,
            anchorOrigin = Offset.Zero,
            rigHeightPx = rigH,
            anim = state.previewAnim,
            timeSec = 0f,
            applyAnimation = false,
        )
        val cb = cur.customBones.firstOrNull { it.config.id == cbId } ?: return
        val desiredTip = cb.origin + Offset(dxNorm * rigH, (0.14f + dyNorm) * rigH)
        val res = RigEngine.solveCustomBoneEndpoint(cbId, desiredTip, cur) ?: return
        updateCustomBone(cbId, pushUndo = false) { it.copy(lengthNorm = res.first, angleDeg = res.second) }
    }

    /**
     * Adjusts ONLY the bone's endpoint (tip) while keeping its start point locked to its parent joint.
     * Child bones automatically follow because their origins stay chained to parent endpoints.
     */
    fun applyBoneEndpointDrag(boneId: BoneId, newTipScreenPos: Offset, solvedRig: SolvedRig) {
        val state = _uiState.value
        val result = RigEngine.solveEndpointToScaleAndRotation(
            boneId = boneId,
            newTipScreenPos = newTipScreenPos,
            solvedRig = solvedRig,
            category = state.activeCategory,
            viewSide = state.activeView,
        ) ?: return
        val (newScale, newRotDeg) = result
        mutateActiveCharacter(pushUndo = false, continuous = true) { project ->
            project.updateView(state.activeView) { view ->
                view.setBoneScale(boneId, newScale).setBoneRotation(boneId, newRotDeg)
            }
        }
    }

    /** Adjusts ONLY an extra/custom bone's endpoint (tip) around its locked parent attachment point. */
    fun applyCustomBoneEndpointDrag(customBoneId: String, newTipScreenPos: Offset, solvedRig: SolvedRig) {
        val state = _uiState.value
        val result = RigEngine.solveCustomBoneEndpoint(customBoneId, newTipScreenPos, solvedRig) ?: return
        val (newLenNorm, newAngleDeg) = result
        mutateActiveCharacter(pushUndo = false, continuous = true) { project ->
            project.updateView(state.activeView) { view ->
                view.copy(customBones = view.customBones.map {
                    if (it.id == customBoneId) it.copy(lengthNorm = newLenNorm, angleDeg = newAngleDeg) else it
                })
            }
        }
    }

    /**
     * Rotate-only finger drag for standard bones: keeps boneScale strictly unchanged.
     * Resizing bones is done exclusively via the bottom Size slider.
     */
    fun applyBoneRotationDrag(
        boneId: BoneId,
        prevWorldPos: Offset,
        nextWorldPos: Offset,
        solvedRig: SolvedRig,
    ) {
        val state = _uiState.value
        val curRot = state.activeViewRig.boneRotations[boneId] ?: 0f
        val nextRot = RigEngine.solveBoneRotationOnly(
            boneId = boneId,
            prevScreenPos = prevWorldPos,
            nextScreenPos = nextWorldPos,
            solvedRig = solvedRig,
            currentUserRotDeg = curRot,
        ) ?: return
        mutateActiveCharacter(pushUndo = false, continuous = true) { project ->
            project.updateView(state.activeView) { view ->
                view.setBoneRotation(boneId, nextRot)
            }
        }
    }

    /**
     * Real-time 2-Bone IK drag: dragging a hand/foot/forearm/shin bends the elbow or knee
     * smoothly using Law of Cosines while preserving exact bone lengths.
     */
    fun applyTwoBoneIkDrag(
        draggedBoneId: BoneId,
        targetWorldPos: Offset,
        solvedRig: SolvedRig,
    ) {
        val state = _uiState.value
        val chain = RigEngine.ikChainForBone(draggedBoneId) ?: return
        val (upperId, lowerId) = chain
        val bendSign = when (upperId) {
            BoneId.UPPER_ARM_L, BoneId.UPPER_ARM_R -> 1f
            BoneId.UPPER_LEG_L, BoneId.UPPER_LEG_R -> -1f
            else -> 1f
        }
        val solved = RigEngine.solveTwoBoneIk(
            upperBoneId = upperId,
            lowerBoneId = lowerId,
            targetWorldPos = targetWorldPos,
            solvedRig = solvedRig,
            category = state.activeCategory,
            viewSide = state.activeView,
            bendSign = bendSign,
        ) ?: return
        mutateActiveCharacter(pushUndo = false, continuous = true) { project ->
            project.updateView(state.activeView) { view ->
                view
                    .setBoneRotation(solved.upperBoneId, solved.upperUserRotDeg)
                    .setBoneRotation(solved.lowerBoneId, solved.lowerUserRotDeg)
            }
        }
    }

    /**
     * Rotate-only finger drag for custom/extra bones: keeps lengthNorm/scale strictly unchanged.
     */
    fun applyCustomBoneRotationDrag(
        customBoneId: String,
        prevWorldPos: Offset,
        nextWorldPos: Offset,
        solvedRig: SolvedRig,
    ) {
        val state = _uiState.value
        val cb = state.activeViewRig.customBones.firstOrNull { it.id == customBoneId } ?: return
        val nextRot = RigEngine.solveCustomBoneRotationOnly(
            customBoneId = customBoneId,
            prevScreenPos = prevWorldPos,
            nextScreenPos = nextWorldPos,
            solvedRig = solvedRig,
            currentAngleDeg = cb.angleDeg,
        ) ?: return
        mutateActiveCharacter(pushUndo = false, continuous = true) { project ->
            project.updateView(state.activeView) { view ->
                view.copy(customBones = view.customBones.map {
                    if (it.id == customBoneId) it.copy(angleDeg = nextRot) else it
                })
            }
        }
    }

    /**
     * Converts a screen drag delta (in px) back into the active part's parent-rotated local coordinate frame.
     * Disabled in LAYER mode so dragging never moves parts accidentally.
     */
    fun applyCanvasDrag(screenDeltaPx: Offset, rigHeightPx: Float, frameAngleDeg: Float) {
        if (rigHeightPx <= 1f) return
        val state = _uiState.value
        if (state.activeTool == PartToolMode.LAYER) return

        val localDeltaPx = RigMath.inverseRotate(screenDeltaPx, frameAngleDeg)
        val boneDxNorm = localDeltaPx.x / rigHeightPx
        val boneDyNorm = localDeltaPx.y / rigHeightPx
        val offsetScale = (rigHeightPx * RigEngine.OFFSET_NORM_SCALE).coerceAtLeast(1f)
        val dxNorm = localDeltaPx.x / offsetScale
        val dyNorm = localDeltaPx.y / offsetScale

        val cbId = state.selectedCustomBoneId
        when {
            cbId != null -> {
                val cb = state.activeViewRig.customBones.firstOrNull { it.id == cbId } ?: return
                when (state.activeTool) {
                    PartToolMode.MOVE -> {
                        if (cb.attachToParentEnd) {
                            moveCustomBoneAutoStretch(cb, Offset(boneDxNorm, boneDyNorm), pushUndo = false, continuous = true)
                        } else {
                            updateCustomBone(cbId, continuous = true) {
                                it.copy(
                                    offsetXNorm = (it.offsetXNorm + boneDxNorm).coerceIn(-1.2f, 1.2f),
                                    offsetYNorm = (it.offsetYNorm + boneDyNorm).coerceIn(-1.2f, 1.2f),
                                )
                            }
                        }
                    }
                    PartToolMode.PIVOT -> {
                        val rotDelta = RigMath.inverseRotate(Offset(boneDxNorm, boneDyNorm), cb.angleDeg)
                        val pivotDx = if (cb.flipH) -rotDelta.x else rotDelta.x
                        updateCustomBone(cbId, continuous = true) {
                            it.copy(
                                pivotX = (it.pivotX + pivotDx * 2.5f).coerceIn(0f, 1f),
                                pivotY = (it.pivotY + rotDelta.y * 2.5f).coerceIn(0f, 1f),
                            )
                        }
                    }
                    PartToolMode.ROTATE, PartToolMode.SIZE, PartToolMode.LAYER -> Unit
                }
            }
            state.editMode == EditMode.BONE -> {
                if (state.activeTool == PartToolMode.MOVE) {
                    val bone = state.selectedBoneId
                    if (isChainLockedBone(state.activeCategory, bone)) {
                        moveStandardBoneAutoStretch(bone, Offset(boneDxNorm, boneDyNorm), pushUndo = false, continuous = true)
                    } else {
                        val curX = state.activeViewRig.boneXOffsets[bone] ?: 0f
                        val curY = state.activeViewRig.boneYOffsets[bone] ?: 0f
                        mutateActiveCharacter(pushUndo = false, continuous = true) { project ->
                            project.updateView(ViewSide.SIDE) { view ->
                                view.setBoneOffset(bone, curX + boneDxNorm, curY + boneDyNorm)
                            }
                        }
                    }
                }
            }
            else -> {
                val part = state.selectedPart
                val flippedDx = if (part.flipH) -dxNorm else dxNorm
                when (state.activeTool) {
                    PartToolMode.PIVOT -> {
                        val rotDelta = RigMath.inverseRotate(Offset(dxNorm, dyNorm), part.rotationDeg)
                        val pivotDx = if (part.flipH) -rotDelta.x else rotDelta.x
                        updateSelectedPart({ p ->
                            p.copy(
                                pivotX = (p.pivotX + pivotDx * 2.5f).coerceIn(0f, 1f),
                                pivotY = (p.pivotY + rotDelta.y * 2.5f).coerceIn(0f, 1f),
                            )
                        }, continuous = true)
                    }
                    PartToolMode.ROTATE -> {
                        val rotDelta = (flippedDx * 65f).coerceIn(-12f, 12f)
                        updateSelectedPart({ p ->
                            p.copy(rotationDeg = RigMath.normalizeDegrees(p.rotationDeg + rotDelta))
                        }, continuous = true)
                    }
                    PartToolMode.MOVE -> {
                        // part.flipH is applied AFTER translate(shiftX, shiftY), so MOVE must NOT negate dxNorm.
                        updateSelectedPart({ p ->
                            p.copy(
                                offsetXNorm = (p.offsetXNorm + dxNorm).coerceIn(-1.2f, 1.2f),
                                offsetYNorm = (p.offsetYNorm + dyNorm).coerceIn(-1.2f, 1.2f),
                            )
                        }, continuous = true)
                    }
                    PartToolMode.SIZE -> {
                        val scaleDelta = (dxNorm - dyNorm) * 0.85f
                        updateSelectedPart({ p ->
                            p.copy(scale = (p.scale + scaleDelta).coerceIn(0.25f, 3.0f))
                        }, continuous = true)
                    }
                    PartToolMode.LAYER -> Unit
                }
            }
        }
    }

    fun nudgeSelection(dxSteps: Int, dySteps: Int) {
        val state = _uiState.value
        val stepNorm = 0.005f * state.fineNudgeMultiplier
        val dx = dxSteps * stepNorm
        val dy = dySteps * stepNorm

        if (!state.activeCategory.isCharacter) {
            if (state.vehicleTab == VehicleTab.ROTOR) {
                updateRotor(
                    xNorm = (state.vehicleProject.rotorXNorm + dx * 1.6f).coerceIn(0f, 1f),
                    yNorm = (state.vehicleProject.rotorYNorm + dy * 1.6f).coerceIn(0f, 1f),
                )
            } else {
                val w = state.selectedWheel ?: return
                updateWheel(w.id) {
                    it.copy(
                        xNorm = (it.xNorm + dx * 1.6f).coerceIn(0f, 1f),
                        yNorm = (it.yNorm + dy * 1.6f).coerceIn(0f, 1f),
                    )
                }
            }
            return
        }

        val cbId = state.selectedCustomBoneId

        if (state.activeTool == PartToolMode.LAYER) {
            val delta = when {
                dySteps < 0 -> 1
                dySteps > 0 -> -1
                else -> return
            }
            when {
                cbId != null -> shiftCustomBoneLayerWithChildren(cbId, delta)
                state.editMode == EditMode.BONE -> shiftBoneLayerWithChildren(state.selectedBoneId, delta)
                else -> shiftPartLayerWithChildren(state.selectedPartSlot, delta)
            }
            return
        }

        val stepDeg = 2f * state.fineNudgeMultiplier
        val stepScale = 0.05f * state.fineNudgeMultiplier
        val dirScalar = dxSteps - dySteps

        if (cbId != null) {
            when (state.activeTool) {
                PartToolMode.MOVE -> {
                    val cb = state.activeViewRig.customBones.firstOrNull { it.id == cbId } ?: return
                    if (cb.attachToParentEnd) {
                        moveCustomBoneAutoStretch(cb, Offset(dx, dy), pushUndo = true, continuous = false)
                    } else {
                        updateCustomBone(cbId, pushUndo = true) {
                            it.copy(
                                offsetXNorm = (it.offsetXNorm + dx).coerceIn(-1.2f, 1.2f),
                                offsetYNorm = (it.offsetYNorm + dy).coerceIn(-1.2f, 1.2f),
                            )
                        }
                    }
                }
                PartToolMode.PIVOT -> updateCustomBone(cbId, pushUndo = true) {
                    it.copy(
                        pivotX = (it.pivotX + dx * 2f).coerceIn(0f, 1f),
                        pivotY = (it.pivotY + dy * 2f).coerceIn(0f, 1f),
                    )
                }
                PartToolMode.ROTATE -> updateCustomBone(cbId, pushUndo = true) {
                    it.copy(angleDeg = RigMath.normalizeDegrees(it.angleDeg + dirScalar * stepDeg))
                }
                PartToolMode.SIZE -> updateCustomBone(cbId, pushUndo = true) {
                    it.copy(scale = (it.scale + dirScalar * stepScale).coerceIn(0.3f, 3.0f))
                }
                PartToolMode.LAYER -> Unit
            }
        } else if (state.editMode == EditMode.PART_PNG) {
            when (state.activeTool) {
                PartToolMode.PIVOT -> updateSelectedPart({ part ->
                    part.copy(
                        pivotX = (part.pivotX + dx * 2f).coerceIn(0f, 1f),
                        pivotY = (part.pivotY + dy * 2f).coerceIn(0f, 1f),
                    )
                }, pushUndo = true)
                PartToolMode.MOVE -> updateSelectedPart({ part ->
                    part.copy(
                        offsetXNorm = (part.offsetXNorm + dx).coerceIn(-1.2f, 1.2f),
                        offsetYNorm = (part.offsetYNorm + dy).coerceIn(-1.2f, 1.2f),
                    )
                }, pushUndo = true)
                PartToolMode.ROTATE -> updateSelectedPart({ part ->
                    part.copy(rotationDeg = RigMath.normalizeDegrees(part.rotationDeg + dirScalar * stepDeg))
                }, pushUndo = true)
                PartToolMode.SIZE -> updateSelectedPart({ part ->
                    part.copy(scale = (part.scale + dirScalar * stepScale).coerceIn(0.25f, 3.0f))
                }, pushUndo = true)
                PartToolMode.LAYER -> Unit
            }
        } else {
            val bone = state.selectedBoneId
            when (state.activeTool) {
                PartToolMode.MOVE -> {
                    if (isChainLockedBone(state.activeCategory, bone)) {
                        moveStandardBoneAutoStretch(bone, Offset(dx, dy), pushUndo = true, continuous = false)
                    } else {
                        val curX = state.activeViewRig.boneXOffsets[bone] ?: 0f
                        val curY = state.activeViewRig.boneYOffsets[bone] ?: 0f
                        mutateActiveCharacter(pushUndo = true) { project ->
                            project.updateView(ViewSide.SIDE) { view ->
                                view.setBoneOffset(bone, curX + dx, curY + dy)
                            }
                        }
                    }
                }
                PartToolMode.ROTATE -> {
                    val curRot = state.activeViewRig.boneRotations[bone] ?: 0f
                    mutateActiveCharacter(pushUndo = true) { project ->
                        project.updateView(ViewSide.SIDE) { view ->
                            view.setBoneRotation(bone, RigMath.normalizeDegrees(curRot + dirScalar * stepDeg))
                        }
                    }
                }
                PartToolMode.SIZE -> {
                    val curScale = state.activeViewRig.boneScales[bone] ?: 1.0f
                    mutateActiveCharacter(pushUndo = true) { project ->
                        project.updateView(ViewSide.SIDE) { view ->
                            view.setBoneScale(bone, curScale + dirScalar * stepScale)
                        }
                    }
                }
                PartToolMode.PIVOT, PartToolMode.LAYER -> Unit
            }
        }
    }

    fun addCustomBone(
        name: String,
        parentBone: BoneId,
        parentCustomBoneId: String? = null,
        attachToParentEnd: Boolean = true,
    ) {
        val newBone = CustomBoneConfig(
            id = "cb_${UUID.randomUUID().toString().take(8)}",
            name = name.trim().ifEmpty { "Bone" },
            parentBone = parentBone,
            parentCustomBoneId = parentCustomBoneId,
            attachToParentEnd = attachToParentEnd,
            lengthNorm = 0.14f,
            layerOffset = 1,
            swayAmountDeg = 0f,
            swaySpeed = 1.0f,
        )
        mutateActiveCharacter(pushUndo = true) { project ->
            project.updateView(ViewSide.SIDE) { view ->
                view.copy(customBones = view.customBones + newBone)
            }
        }
        _uiState.update { it.copy(selectedCustomBoneId = newBone.id, characterTab = CharacterTab.BONES) }
    }

    fun updateCustomBone(
        id: String,
        pushUndo: Boolean = false,
        continuous: Boolean = false,
        transform: (CustomBoneConfig) -> CustomBoneConfig,
    ) {
        mutateActiveCharacter(pushUndo = pushUndo, continuous = continuous) { project ->
            project.updateView(ViewSide.SIDE) { view ->
                view.copy(customBones = view.customBones.map { if (it.id == id) transform(it) else it })
            }
        }
    }

    fun clearCustomBonePng(id: String) {
        updateCustomBone(id, pushUndo = true) { it.copy(localAssetId = null) }
    }

    fun deleteCustomBone(id: String) {
        mutateActiveCharacter(pushUndo = true) { project ->
            project.updateView(ViewSide.SIDE) { view ->
                val removed = view.customBones.firstOrNull { it.id == id }
                view.copy(
                    customBones = view.customBones
                        .filterNot { it.id == id }
                        .map { cb ->
                            if (cb.parentCustomBoneId == id && removed != null) {
                                cb.copy(
                                    parentBone = removed.parentBone,
                                    parentCustomBoneId = removed.parentCustomBoneId,
                                    attachToParentEnd = removed.attachToParentEnd,
                                )
                            } else {
                                cb
                            }
                        },
                )
            }
        }
        _uiState.update {
            if (it.selectedCustomBoneId == id) it.copy(selectedCustomBoneId = null) else it
        }
        refreshEstimatedSize()
    }

    fun updateCharacterMeta(
        name: String? = null,
        roleTag: String? = null,
        defaultFrontView: Boolean? = null,
        skinColorHex: Long? = null,
        shirtColorHex: Long? = null,
        pantsColorHex: Long? = null,
        hairColorHex: Long? = null,
    ) {
        mutateActiveCharacter(pushUndo = true) { p ->
            p.copy(
                name = name ?: p.name,
                roleTag = roleTag ?: p.roleTag,
                defaultFrontView = defaultFrontView ?: p.defaultFrontView,
                skinColorHex = skinColorHex ?: p.skinColorHex,
                shirtColorHex = shirtColorHex ?: p.shirtColorHex,
                pantsColorHex = pantsColorHex ?: p.pantsColorHex,
                hairColorHex = hairColorHex ?: p.hairColorHex,
            )
        }
    }

    fun applyTemplatePreset(preset: TemplatePreset) {
        val cat = _uiState.value.activeCategory
        if (!cat.isCharacter) return
        mutateActiveCharacter(pushUndo = true) { p ->
            val currentSide = p.sideView.copy(
                baseTemplateId = preset.id,
                customBones = if (p.sideView.customBones.isEmpty()) preset.defaultCustomBones else p.sideView.customBones,
            )
            val currentFront = p.frontView.copy(
                baseTemplateId = preset.id,
                customBones = if (p.frontView.customBones.isEmpty()) preset.defaultCustomBones.map { it.copy() } else p.frontView.customBones,
            )
            p.copy(
                roleTag = preset.roleTag,
                skinColorHex = preset.skinColorHex,
                shirtColorHex = preset.shirtColorHex,
                pantsColorHex = preset.pantsColorHex,
                hairColorHex = preset.hairColorHex,
                sideView = currentSide,
                frontView = currentFront,
            )
        }
        _events.tryEmit(StudioEvent.Toast("Applied ${preset.label} preset"))
    }

    fun mirrorActiveViewToOther() {
        val sourceSide = _uiState.value.activeView
        val targetSide = if (sourceSide == ViewSide.SIDE) ViewSide.FRONT else ViewSide.SIDE
        mutateActiveCharacter(pushUndo = true) { p ->
            val copy = p.viewData(sourceSide).copy()
            p.updateView(targetSide) { copy }
        }
        _events.tryEmit(StudioEvent.Toast("Copied ${sourceSide.label} rig to ${targetSide.label}"))
    }

    fun beginEditBatch() {
        val state = _uiState.value
        if (state.activeCategory.isCharacter) {
            batchCharacterCategory = state.activeCategory
            batchCharacterSnapshot = state.activeCharacter
        } else {
            batchVehicleSnapshot = state.vehicleProject
        }
    }

    fun endEditBatch() {
        val state = _uiState.value
        val cat = batchCharacterCategory
        val charSnap = batchCharacterSnapshot
        if (cat != null && charSnap != null) {
            val latest = state.characterProjects[cat]
            if (latest != null && latest != charSnap) {
                val stack = undoStacks.getOrPut(cat) { ArrayDeque() }
                stack.addLast(charSnap)
                if (stack.size > MAX_UNDO_STEPS) stack.removeFirst()
                redoStacks[cat]?.clear()
                if (state.activeCategory == cat) {
                    _uiState.update { it.copy(canUndo = stack.isNotEmpty(), canRedo = false) }
                }
            }
        }
        val vehSnap = batchVehicleSnapshot
        if (vehSnap != null && state.vehicleProject != vehSnap) {
            vehicleUndoStack.addLast(vehSnap)
            if (vehicleUndoStack.size > MAX_UNDO_STEPS) vehicleUndoStack.removeFirst()
            vehicleRedoStack.clear()
            if (!state.activeCategory.isCharacter) {
                _uiState.update { it.copy(canUndo = vehicleUndoStack.isNotEmpty(), canRedo = false) }
            }
        }
        batchCharacterCategory = null
        batchCharacterSnapshot = null
        batchVehicleSnapshot = null
    }

    private fun cancelEditBatch() {
        batchCharacterCategory = null
        batchCharacterSnapshot = null
        batchVehicleSnapshot = null
    }

    fun undo() {
        cancelEditBatch()
        val cat = _uiState.value.activeCategory
        if (!cat.isCharacter) {
            if (vehicleUndoStack.isEmpty()) return
            val current = _uiState.value.vehicleProject
            val prev = vehicleUndoStack.removeLast()
            vehicleRedoStack.addLast(current)
            if (vehicleRedoStack.size > MAX_UNDO_STEPS) vehicleRedoStack.removeFirst()
            _uiState.update {
                it.copy(
                    vehicleProject = prev,
                    selectedWheelId = prev.wheels.firstOrNull { w -> w.id == it.selectedWheelId }?.id
                        ?: prev.wheels.firstOrNull()?.id,
                    canUndo = vehicleUndoStack.isNotEmpty(),
                    canRedo = true,
                )
            }
            draftRepo.saveVehicleDraft(prev)
            refreshEstimatedSize()
            return
        }
        val stack = undoStacks[cat] ?: return
        if (stack.isEmpty()) return
        val current = _uiState.value.activeCharacter
        val prev = stack.removeLast()
        val redo = redoStacks.getOrPut(cat) { ArrayDeque() }
        redo.addLast(current)
        if (redo.size > MAX_UNDO_STEPS) redo.removeFirst()
        val normalized = prev.copy(defaultFrontView = false, frontView = prev.sideView)
        _uiState.update {
            it.copy(
                characterProjects = it.characterProjects + (cat to normalized),
                canUndo = stack.isNotEmpty(),
                canRedo = true,
            )
        }
        draftRepo.saveCharacterDraft(normalized)
        refreshEstimatedSize()
    }

    fun redo() {
        cancelEditBatch()
        val cat = _uiState.value.activeCategory
        if (!cat.isCharacter) {
            if (vehicleRedoStack.isEmpty()) return
            val current = _uiState.value.vehicleProject
            val next = vehicleRedoStack.removeLast()
            vehicleUndoStack.addLast(current)
            if (vehicleUndoStack.size > MAX_UNDO_STEPS) vehicleUndoStack.removeFirst()
            _uiState.update {
                it.copy(
                    vehicleProject = next,
                    selectedWheelId = next.wheels.firstOrNull { w -> w.id == it.selectedWheelId }?.id
                        ?: next.wheels.firstOrNull()?.id,
                    canUndo = true,
                    canRedo = vehicleRedoStack.isNotEmpty(),
                )
            }
            draftRepo.saveVehicleDraft(next)
            refreshEstimatedSize()
            return
        }
        val stack = redoStacks[cat] ?: return
        if (stack.isEmpty()) return
        val current = _uiState.value.activeCharacter
        val next = stack.removeLast()
        val undo = undoStacks.getOrPut(cat) { ArrayDeque() }
        undo.addLast(current)
        if (undo.size > MAX_UNDO_STEPS) undo.removeFirst()
        val normalized = next.copy(defaultFrontView = false, frontView = next.sideView)
        _uiState.update {
            it.copy(
                characterProjects = it.characterProjects + (cat to normalized),
                canUndo = true,
                canRedo = stack.isNotEmpty(),
            )
        }
        draftRepo.saveCharacterDraft(normalized)
        refreshEstimatedSize()
    }

    // --- Vehicle Actions ---
    fun updateVehicleMeta(name: String) {
        mutateVehicle(pushUndo = true) { it.copy(name = name) }
    }

    fun clearVehicleBodyPng() {
        mutateVehicle(pushUndo = true) { it.copy(bodyAssetId = null) }
    }

    fun clearVehicleRotorPng() {
        mutateVehicle(pushUndo = true) { it.copy(rotorAssetId = null) }
    }

    fun updateRotor(
        xNorm: Float? = null,
        yNorm: Float? = null,
        scale: Float? = null,
        spinSpeed: Float? = null,
    ) {
        mutateVehicle(pushUndo = false, continuous = true) {
            it.copy(
                rotorXNorm = (xNorm ?: it.rotorXNorm).coerceIn(0f, 1f),
                rotorYNorm = (yNorm ?: it.rotorYNorm).coerceIn(0f, 1f),
                rotorScale = (scale ?: it.rotorScale).coerceIn(0.2f, 3.0f),
                rotorSpinSpeed = (spinSpeed ?: it.rotorSpinSpeed).coerceIn(-12f, 12f),
            )
        }
    }

    fun addWheel() {
        val count = _uiState.value.vehicleProject.wheels.size
        val wheel = WheelConfig(
            label = "Wheel ${count + 1}",
            xNorm = (0.5f).coerceIn(0f, 1f),
            yNorm = 0.78f,
            radiusNorm = 0.22f,
            style = WheelStyle.CAR,
        )
        mutateVehicle(pushUndo = true) { it.copy(wheels = it.wheels + wheel) }
        _uiState.update { it.copy(selectedWheelId = wheel.id, vehicleTab = VehicleTab.WHEELS) }
    }

    fun updateWheel(id: String, continuous: Boolean = false, transform: (WheelConfig) -> WheelConfig) {
        mutateVehicle(pushUndo = !continuous, continuous = continuous) { v ->
            v.copy(wheels = v.wheels.map { if (it.id == id) transform(it) else it })
        }
    }

    fun deleteWheel(id: String) {
        mutateVehicle(pushUndo = true) { v ->
            v.copy(wheels = v.wheels.filterNot { it.id == id })
        }
        _uiState.update {
            if (it.selectedWheelId == id) {
                it.copy(selectedWheelId = it.vehicleProject.wheels.firstOrNull()?.id)
            } else {
                it
            }
        }
    }

    // --- Scene Actions ---
    fun updateScene(transform: (SceneConfig) -> SceneConfig) {
        _uiState.update { it.copy(sceneConfig = transform(it.sceneConfig)) }
        draftRepo.saveSceneDraft(_uiState.value.sceneConfig)
    }

    // --- Export / Import / Preview ---
    fun suggestedExportFileName(isScene: Boolean = false): String {
        val raw = when {
            isScene -> _uiState.value.sceneConfig.name
            _uiState.value.activeCategory == StudioCategory.VEHICLE -> _uiState.value.vehicleProject.name
            else -> _uiState.value.activeCharacter.name
        }
        val slug = raw.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifEmpty { "rigpack" }
        return when {
            isScene -> "${slug}_scene_v1.zip"
            _uiState.value.activeCategory == StudioCategory.VEHICLE -> "${slug}_vehicle.zip"
            else -> "${slug}_rig_v4.zip"
        }
    }

    fun exportCurrentPackToUri(uri: Uri, isScene: Boolean = false) {
        val resolver = getApplication<Application>().contentResolver
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val result = withContext(Dispatchers.IO) {
                resolver.openOutputStream(uri)?.use { out ->
                    when {
                        isScene -> zipPackManager.writeSceneZip(state.sceneConfig, out)
                        state.activeCategory == StudioCategory.VEHICLE -> zipPackManager.writeVehicleZip(state.vehicleProject, out)
                        else -> zipPackManager.writeCharacterZip(state.activeCharacter, out)
                    }
                } ?: ZipResult.Error("Cannot open output file stream.")
            }
            _uiState.update { it.copy(isBusy = false) }
            when (result) {
                is ZipResult.Success -> {
                    val mb = result.uncompressedBytes / (1024.0 * 1024.0)
                    val label = if (isScene) "Scene ZIP v1" else if (state.activeCategory == StudioCategory.VEHICLE) "Vehicle ZIP" else "ZIP v4"
                    _events.tryEmit(StudioEvent.Toast(String.format("Exported %s (%.2f MB)", label, mb)))
                }
                is ZipResult.Error -> _events.tryEmit(StudioEvent.Toast(result.message, isError = true))
            }
        }
    }

    fun shareCurrentPack(isScene: Boolean = false) {
        val state = _uiState.value
        val fileName = suggestedExportFileName(isScene)
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val result = withContext(Dispatchers.IO) {
                zipPackManager.createShareableCacheFile(fileName) { out ->
                    when {
                        isScene -> zipPackManager.writeSceneZip(state.sceneConfig, out)
                        state.activeCategory == StudioCategory.VEHICLE -> zipPackManager.writeVehicleZip(state.vehicleProject, out)
                        else -> zipPackManager.writeCharacterZip(state.activeCharacter, out)
                    }
                }
            }
            _uiState.update { it.copy(isBusy = false) }
            when (result) {
                is ZipResult.Success -> _events.tryEmit(StudioEvent.ShareZipFile(result.data, fileName))
                is ZipResult.Error -> _events.tryEmit(StudioEvent.Toast(result.message, isError = true))
            }
        }
    }

    fun importPackFromUri(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val res = withContext(Dispatchers.IO) { zipPackManager.importPackFromUri(uri) }
            _uiState.update { it.copy(isBusy = false) }
            when (res) {
                is ZipResult.Success -> when (val pack = res.data) {
                    is ImportedPack.Character -> {
                        val cat = if (pack.project.category.isCharacter) pack.project.category else StudioCategory.HUMAN
                        val unifiedRig = if (pack.project.defaultFrontView) pack.project.frontView else pack.project.sideView
                        val normalizedProject = pack.project.copy(
                            defaultFrontView = false,
                            sideView = unifiedRig,
                            frontView = unifiedRig,
                        )
                        _uiState.update {
                            it.copy(
                                activeCategory = cat,
                                activeView = ViewSide.SIDE,
                                characterProjects = it.characterProjects + (cat to normalizedProject),
                            )
                        }
                        draftRepo.saveCharacterDraft(normalizedProject)
                        refreshEstimatedSize()
                        _events.tryEmit(StudioEvent.Toast("Imported ${normalizedProject.name}"))
                    }
                    is ImportedPack.Vehicle -> {
                        _uiState.update {
                            it.copy(
                                activeCategory = StudioCategory.VEHICLE,
                                vehicleProject = pack.vehicle,
                                selectedWheelId = pack.vehicle.wheels.firstOrNull()?.id,
                            )
                        }
                        draftRepo.saveVehicleDraft(pack.vehicle)
                        refreshEstimatedSize()
                        _events.tryEmit(StudioEvent.Toast("Imported vehicle ${pack.vehicle.name}"))
                    }
                }
                is ZipResult.Error -> _events.tryEmit(StudioEvent.Toast(res.message, isError = true))
            }
        }
    }

    fun openManifestPreview() {
        val state = _uiState.value
        val (title, json) = if (state.activeCategory == StudioCategory.VEHICLE) {
            "vehicle_config.json" to ManifestSerializer.buildVehicleConfigJson(state.vehicleProject).first
        } else {
            "manifest.json (v4)" to ManifestSerializer.buildCharacterManifestV4(state.activeCharacter).manifestJson
        }
        _events.tryEmit(StudioEvent.ShowManifestPreview(json, title))
    }

    private fun mutateActiveCharacter(
        pushUndo: Boolean,
        continuous: Boolean = false,
        transform: (CharacterProject) -> CharacterProject,
    ) {
        val cat = _uiState.value.activeCategory
        if (!cat.isCharacter) return
        val current = _uiState.value.activeCharacter
        val rawUpdated = transform(current)
        if (rawUpdated == current) return
        val now = System.currentTimeMillis()
        val shouldRecordUndo = when {
            pushUndo -> true
            continuous && batchCharacterSnapshot == null && (now - lastAutoUndoMs) > AUTO_UNDO_DEBOUNCE_MS -> true
            else -> false
        }
        if (shouldRecordUndo) {
            val stack = undoStacks.getOrPut(cat) { ArrayDeque() }
            stack.addLast(current)
            if (stack.size > MAX_UNDO_STEPS) stack.removeFirst()
            redoStacks[cat]?.clear()
            lastAutoUndoMs = now
        }
        // Single unified rig: always keep frontView mirrored to sideView so ZIP v4 exports stay 100% compatible.
        val updated = rawUpdated.copy(
            defaultFrontView = false,
            frontView = rawUpdated.sideView,
        )
        _uiState.update {
            it.copy(
                characterProjects = it.characterProjects + (cat to updated),
                canUndo = undoStacks[cat]?.isNotEmpty() == true,
                canRedo = redoStacks[cat]?.isNotEmpty() == true,
            )
        }
        draftRepo.saveCharacterDraft(updated)
    }

    companion object {
        const val OVERLAY_PART_RANGE = 0.6f
        const val OVERLAY_BONE_RANGE = 0.45f
        private const val MAX_UNDO_STEPS = 25
        private const val AUTO_UNDO_DEBOUNCE_MS = 450L
    }

    private fun mutateVehicle(
        pushUndo: Boolean = false,
        continuous: Boolean = false,
        transform: (VehicleProject) -> VehicleProject,
    ) {
        val current = _uiState.value.vehicleProject
        val updated = transform(current)
        if (updated == current) return
        val now = System.currentTimeMillis()
        val shouldRecordUndo = when {
            pushUndo -> true
            continuous && batchVehicleSnapshot == null && (now - lastAutoUndoMs) > AUTO_UNDO_DEBOUNCE_MS -> true
            else -> false
        }
        if (shouldRecordUndo) {
            vehicleUndoStack.addLast(current)
            if (vehicleUndoStack.size > MAX_UNDO_STEPS) vehicleUndoStack.removeFirst()
            vehicleRedoStack.clear()
            lastAutoUndoMs = now
        }
        _uiState.update {
            it.copy(
                vehicleProject = updated,
                canUndo = if (!it.activeCategory.isCharacter) vehicleUndoStack.isNotEmpty() else it.canUndo,
                canRedo = if (!it.activeCategory.isCharacter) vehicleRedoStack.isNotEmpty() else it.canRedo,
            )
        }
        draftRepo.saveVehicleDraft(updated)
        refreshEstimatedSize()
    }

    fun createNewNamedCharacter(name: String, category: StudioCategory = StudioCategory.HUMAN) {
        val cleanName = name.trim().ifEmpty { "New Character" }
        val cat = if (category.isCharacter) category else StudioCategory.HUMAN
        val fresh = RigTemplates.createProject(cat).copy(name = cleanName)
        undoStacks[cat]?.clear()
        redoStacks[cat]?.clear()
        _uiState.update {
            it.copy(
                activeCategory = cat,
                activeView = ViewSide.SIDE,
                characterProjects = it.characterProjects + (cat to fresh),
                editingStudioTemplateId = null,
                selectedCustomBoneId = null,
                showCategoryPicker = false,
                canUndo = false,
                canRedo = false,
                cameraResetToken = it.cameraResetToken + 1,
            )
        }
        draftRepo.saveCharacterDraft(fresh)
        refreshEstimatedSize()
        _events.tryEmit(StudioEvent.Toast("Created: $cleanName"))
    }

    fun autoRigAllLayers() {
        mutateActiveCharacter(pushUndo = true) { project ->
            project.updateView(ViewSide.SIDE) { view ->
                com.example.studio.rigforge.rig.AutoRigEngine.autoRig(view)
            }
        }
        _events.tryEmit(StudioEvent.Toast("Auto-Rig complete! 2-part legs & Z-Order applied."))
    }

    fun applyWardrobePreset(
        preset: com.example.studio.rigforge.wardrobe.WardrobePreset,
        fillArgb: Int = preset.defaultFillArgb,
        outlineArgb: Int = preset.defaultOutlineArgb,
        outlineWidthPx: Float = 8f,
        fillTexture: com.example.studio.rigforge.draw.FillTexture = com.example.studio.rigforge.draw.FillTexture.SOLID,
        sizeScale: Float = preset.defaultScale,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val assetId = withContext(Dispatchers.IO) {
                val bmp = com.example.studio.rigforge.wardrobe.WardrobePresetCatalog.renderPresetBitmap(
                    preset = preset,
                    fillArgb = fillArgb,
                    outlineArgb = outlineArgb,
                    outlineWidthPx = outlineWidthPx,
                    fillTexture = fillTexture,
                )
                assetStore.saveBitmapAsAsset(bmp)
            }
            _uiState.update { it.copy(isBusy = false) }
            if (assetId == null) {
                _events.tryEmit(StudioEvent.Toast("Failed to apply ${preset.label}", isError = true))
                return@launch
            }
            mutateActiveCharacter(pushUndo = true) { project ->
                project.updateView(ViewSide.SIDE) { view ->
                    var next = view
                    // Ensure 2-part legs stay active when applying lower garments or footwear
                    if (preset.category == com.example.studio.rigforge.wardrobe.WardrobeCategory.LOWER ||
                        preset.category == com.example.studio.rigforge.wardrobe.WardrobeCategory.FOOTWEAR
                    ) {
                        next = next.copy(parts = SmartOverlap.switchLimbMode(next.parts, PartGroup.LEG_L, useFull = false))
                        next = next.copy(parts = SmartOverlap.switchLimbMode(next.parts, PartGroup.LEG_R, useFull = false))
                    }
                    when {
                        preset.attachBothLegs && preset.targetSlot == PartSlot.UPPER_LEG_L -> {
                            next = next.updatePart(PartSlot.UPPER_LEG_L) {
                                it.copy(localAssetId = assetId, useVectorFallback = false, visible = true, scale = sizeScale)
                            }.updatePart(PartSlot.UPPER_LEG_R) {
                                it.copy(localAssetId = assetId, useVectorFallback = false, visible = true, scale = sizeScale)
                            }
                            if (preset.id != "bot_shorts") {
                                next = next.updatePart(PartSlot.LOWER_LEG_L) {
                                    it.copy(localAssetId = assetId, useVectorFallback = false, visible = true, scale = sizeScale * 0.92f)
                                }.updatePart(PartSlot.LOWER_LEG_R) {
                                    it.copy(localAssetId = assetId, useVectorFallback = false, visible = true, scale = sizeScale * 0.92f)
                                }
                            }
                        }
                        preset.attachBothLegs && preset.targetSlot == PartSlot.FOOT_L -> {
                            next = next.updatePart(PartSlot.FOOT_L) {
                                it.copy(localAssetId = assetId, useVectorFallback = false, visible = true, scale = sizeScale)
                            }.updatePart(PartSlot.FOOT_R) {
                                it.copy(localAssetId = assetId, useVectorFallback = false, visible = true, scale = sizeScale)
                            }
                        }
                        preset.targetSlot != null -> {
                            next = next.updatePart(preset.targetSlot) {
                                it.copy(
                                    localAssetId = assetId,
                                    useVectorFallback = false,
                                    visible = true,
                                    scale = sizeScale,
                                    offsetYNorm = preset.defaultOffsetYNorm,
                                )
                            }
                        }
                        preset.attachBothLegs -> {
                            // E.g. Tamad / Payal on both lower legs
                            val idL = "ward_${preset.id}_L"
                            val idR = "ward_${preset.id}_R"
                            val existing = next.customBones.filterNot { it.id == idL || it.id == idR }
                            val pair = listOf(
                                CustomBoneConfig(
                                    id = idL,
                                    name = "${preset.label} R",
                                    parentBone = BoneId.LOWER_LEG_L,
                                    offsetYNorm = preset.defaultOffsetYNorm,
                                    localAssetId = assetId,
                                    scale = sizeScale,
                                    layerOffset = preset.defaultLayerOffset,
                                    visible = true,
                                ),
                                CustomBoneConfig(
                                    id = idR,
                                    name = "${preset.label} L",
                                    parentBone = BoneId.LOWER_LEG_R,
                                    offsetYNorm = preset.defaultOffsetYNorm,
                                    localAssetId = assetId,
                                    scale = sizeScale,
                                    layerOffset = preset.defaultLayerOffset - 1,
                                    visible = true,
                                ),
                            )
                            next = next.copy(customBones = existing + pair)
                        }
                        else -> {
                            // Single fixed accessory layer (cap, pagdi, glasses, necklace, watch, bangles, bindi...)
                            val slotId = "ward_${preset.id}"
                            val existing = next.customBones.filterNot { it.id == slotId }
                            val bone = CustomBoneConfig(
                                id = slotId,
                                name = preset.label,
                                parentBone = preset.targetBone,
                                offsetYNorm = preset.defaultOffsetYNorm,
                                localAssetId = assetId,
                                scale = sizeScale,
                                layerOffset = preset.defaultLayerOffset,
                                visible = true,
                            )
                            next = next.copy(customBones = existing + bone)
                        }
                    }
                    next
                }
            }
            refreshEstimatedSize()
            _events.tryEmit(StudioEvent.Toast("${preset.label} applied!"))
        }
    }

    fun copySelectedLayerToClipboard() {
        val state = _uiState.value
        val cb = state.selectedCustomBone
        if (cb != null) {
            com.example.studio.data.StudioClipboard.copyCustomBone(cb)
            _events.tryEmit(StudioEvent.Toast("Copied layer: ${cb.name}"))
        } else {
            com.example.studio.data.StudioClipboard.copyPartLayer(state.selectedPart)
            _events.tryEmit(StudioEvent.Toast("Copied part: ${state.selectedPartSlot.displayName}"))
        }
    }

    fun cutSelectedLayerToClipboard() {
        val state = _uiState.value
        val cb = state.selectedCustomBone
        if (cb != null) {
            com.example.studio.data.StudioClipboard.copyCustomBone(cb)
            deleteCustomBone(cb.id)
            _events.tryEmit(StudioEvent.Toast("Cut layer: ${cb.name}"))
        } else if (state.selectedPart.localAssetId != null) {
            com.example.studio.data.StudioClipboard.copyPartLayer(state.selectedPart)
            clearSelectedPartPng()
            _events.tryEmit(StudioEvent.Toast("Cut part PNG: ${state.selectedPartSlot.displayName}"))
        } else {
            _events.tryEmit(StudioEvent.Toast("Nothing to cut"))
        }
    }

    fun pasteLayerFromClipboard() {
        val cbPaste = com.example.studio.data.StudioClipboard.pasteCustomBone(
            newId = "cb_${UUID.randomUUID().toString().take(8)}",
        )
        if (cbPaste != null) {
            mutateActiveCharacter(pushUndo = true) { project ->
                project.updateView(ViewSide.SIDE) { view ->
                    view.copy(customBones = view.customBones + cbPaste)
                }
            }
            _uiState.update { it.copy(selectedCustomBoneId = cbPaste.id) }
            _events.tryEmit(StudioEvent.Toast("Pasted layer: ${cbPaste.name}"))
            return
        }
        val partPaste = com.example.studio.data.StudioClipboard.peekPartLayer()
        if (partPaste != null) {
            val slot = _uiState.value.selectedPartSlot
            mutateActiveCharacter(pushUndo = true) { project ->
                project.updateView(ViewSide.SIDE) { view ->
                    view.updatePart(slot) {
                        it.copy(
                            localAssetId = partPaste.localAssetId,
                            useVectorFallback = partPaste.useVectorFallback,
                            visible = true,
                            scale = partPaste.scale,
                            rotationDeg = partPaste.rotationDeg,
                            flipH = partPaste.flipH,
                        )
                    }
                }
            }
            _events.tryEmit(StudioEvent.Toast("Pasted onto ${slot.displayName}"))
        } else {
            _events.tryEmit(StudioEvent.Toast("Clipboard is empty"))
        }
    }

    fun duplicateCustomBone(customBoneId: String) {
        val src = _uiState.value.activeViewRig.customBones.firstOrNull { it.id == customBoneId } ?: return
        val dup = src.copy(
            id = "cb_${UUID.randomUUID().toString().take(8)}",
            name = "${src.name} Copy",
            offsetXNorm = (src.offsetXNorm + 0.03f).coerceIn(-0.8f, 0.8f),
            offsetYNorm = (src.offsetYNorm + 0.02f).coerceIn(-0.8f, 0.8f),
        )
        mutateActiveCharacter(pushUndo = true) { project ->
            project.updateView(ViewSide.SIDE) { view ->
                view.copy(customBones = view.customBones + dup)
            }
        }
        _uiState.update { it.copy(selectedCustomBoneId = dup.id) }
    }

    fun toggleCustomBoneVisibility(customBoneId: String) {
        mutateActiveCharacter(pushUndo = true) { project ->
            project.updateView(ViewSide.SIDE) { view ->
                view.copy(
                    customBones = view.customBones.map { cb ->
                        if (cb.id == customBoneId) cb.copy(visible = !cb.visible) else cb
                    },
                )
            }
        }
    }

    fun moveCustomBoneOrder(customBoneId: String, moveUp: Boolean) {
        mutateActiveCharacter(pushUndo = true) { project ->
            project.updateView(ViewSide.SIDE) { view ->
                val list = view.customBones.toMutableList()
                val idx = list.indexOfFirst { it.id == customBoneId }
                if (idx < 0) return@updateView view
                val target = if (moveUp) idx + 1 else idx - 1
                if (target !in list.indices) {
                    val delta = if (moveUp) 1 else -1
                    list[idx] = list[idx].copy(layerOffset = (list[idx].layerOffset + delta).coerceIn(-25, 25))
                } else {
                    val tmp = list[idx]
                    list[idx] = list[target]
                    list[target] = tmp
                    val zDelta = if (moveUp) 1 else -1
                    list[target] = list[target].copy(layerOffset = (list[target].layerOffset + zDelta).coerceIn(-25, 25))
                }
                view.copy(customBones = list)
            }
        }
    }

    private fun refreshEstimatedSize() {
        viewModelScope.launch(Dispatchers.IO) {
            val state = _uiState.value
            val bytes = if (state.activeCategory == StudioCategory.VEHICLE) {
                zipPackManager.estimateVehiclePackBytes(state.vehicleProject)
            } else {
                zipPackManager.estimateCharacterPackBytes(state.activeCharacter)
            }
            _uiState.update { it.copy(estimatedPackBytes = bytes) }
        }
    }
}

/**
 * Pure hierarchy helpers shared between ViewModel and unit tests:
 * - Z-index layer shifts propagate identically to all child parts & chained custom bones.
 * - HEAD position/scale/rotation edits propagate proportionally to HAIR, EYES, and MOUTH.
 */
object RigHierarchyOps {
    private const val MIN_LAYER = -25
    private const val MAX_LAYER = 25

    val HEAD_ATTACHED_SLOTS: Set<PartSlot> = setOf(
        PartSlot.HAIR,
        PartSlot.EYES,
        PartSlot.MOUTH,
    )

    fun descendantBones(root: BoneId): Set<BoneId> {
        val result = linkedSetOf(root)
        var added = true
        while (added) {
            added = false
            for (b in BoneId.entries) {
                if (b !in result && b.parent != null && b.parent in result) {
                    result.add(b)
                    added = true
                }
            }
        }
        return result
    }

    fun descendantCustomBoneIds(view: ViewRigData, rootIds: Set<String>): Set<String> {
        val result = linkedSetOf<String>()
        result.addAll(rootIds)
        var added = true
        while (added) {
            added = false
            for (cb in view.customBones) {
                if (cb.id !in result && cb.parentCustomBoneId != null && cb.parentCustomBoneId in result) {
                    result.add(cb.id)
                    added = true
                }
            }
        }
        return result
    }

    fun partHierarchyChildren(slot: PartSlot): Set<PartSlot> = when (slot) {
        PartSlot.HEAD -> HEAD_ATTACHED_SLOTS
        PartSlot.NECK -> setOf(PartSlot.HEAD, PartSlot.HAIR, PartSlot.EYES, PartSlot.MOUTH)
        PartSlot.TORSO -> {
            val torsoTree = descendantBones(BoneId.TORSO)
            PartSlot.entries.filterTo(linkedSetOf()) { it != slot && it.attachedBone in torsoTree }
        }
        PartSlot.UPPER_ARM_L -> setOf(PartSlot.LOWER_ARM_L, PartSlot.HAND_L)
        PartSlot.LOWER_ARM_L -> setOf(PartSlot.HAND_L)
        PartSlot.UPPER_ARM_R -> setOf(PartSlot.LOWER_ARM_R, PartSlot.HAND_R)
        PartSlot.LOWER_ARM_R -> setOf(PartSlot.HAND_R)
        PartSlot.UPPER_LEG_L -> setOf(PartSlot.LOWER_LEG_L, PartSlot.FOOT_L)
        PartSlot.LOWER_LEG_L -> setOf(PartSlot.FOOT_L)
        PartSlot.UPPER_LEG_R -> setOf(PartSlot.LOWER_LEG_R, PartSlot.FOOT_R)
        PartSlot.LOWER_LEG_R -> setOf(PartSlot.FOOT_R)
        else -> emptySet()
    }

    fun shiftPartLayerWithChildren(view: ViewRigData, slot: PartSlot, delta: Int): ViewRigData {
        if (delta == 0) return view
        val affectedSlots = setOf(slot) + partHierarchyChildren(slot)
        val rootBoneScope = when (slot) {
            PartSlot.HEAD -> setOf(BoneId.HEAD)
            PartSlot.NECK -> descendantBones(BoneId.NECK)
            PartSlot.TORSO -> descendantBones(BoneId.TORSO)
            else -> affectedSlots.map { it.attachedBone }.toSet()
        }
        val rootCustomIds = view.customBones
            .filter { it.parentCustomBoneId == null && it.parentBone in rootBoneScope }
            .map { it.id }
            .toSet()
        val affectedCustomIds = descendantCustomBoneIds(view, rootCustomIds)
        return view.copy(
            parts = view.parts.map { p ->
                if (p.slot in affectedSlots) {
                    p.copy(layerOffset = (p.layerOffset + delta).coerceIn(MIN_LAYER, MAX_LAYER))
                } else {
                    p
                }
            },
            customBones = view.customBones.map { cb ->
                if (cb.id in affectedCustomIds) {
                    cb.copy(layerOffset = (cb.layerOffset + delta).coerceIn(MIN_LAYER, MAX_LAYER))
                } else {
                    cb
                }
            },
        )
    }

    fun shiftBoneLayerWithChildren(view: ViewRigData, boneId: BoneId, delta: Int): ViewRigData {
        if (delta == 0) return view
        val affectedBones = descendantBones(boneId)
        val affectedSlots = view.parts
            .filter { it.slot.attachedBone in affectedBones }
            .map { it.slot }
            .toSet()
        val rootCustomIds = view.customBones
            .filter { it.parentCustomBoneId == null && it.parentBone in affectedBones }
            .map { it.id }
            .toSet()
        val affectedCustomIds = descendantCustomBoneIds(view, rootCustomIds)
        return view.copy(
            parts = view.parts.map { p ->
                if (p.slot in affectedSlots) {
                    p.copy(layerOffset = (p.layerOffset + delta).coerceIn(MIN_LAYER, MAX_LAYER))
                } else {
                    p
                }
            },
            customBones = view.customBones.map { cb ->
                if (cb.id in affectedCustomIds) {
                    cb.copy(layerOffset = (cb.layerOffset + delta).coerceIn(MIN_LAYER, MAX_LAYER))
                } else {
                    cb
                }
            },
        )
    }

    fun shiftCustomBoneLayerWithChildren(view: ViewRigData, customBoneId: String, delta: Int): ViewRigData {
        if (delta == 0) return view
        val affectedCustomIds = descendantCustomBoneIds(view, setOf(customBoneId))
        return view.copy(
            customBones = view.customBones.map { cb ->
                if (cb.id in affectedCustomIds) {
                    cb.copy(layerOffset = (cb.layerOffset + delta).coerceIn(MIN_LAYER, MAX_LAYER))
                } else {
                    cb
                }
            },
        )
    }

    fun applyPartTransformWithFaceSync(
        view: ViewRigData,
        slot: PartSlot,
        transform: (PartConfig) -> PartConfig,
    ): ViewRigData {
        val oldPart = view.getPart(slot)
        val updatedView = view.updatePart(slot, transform)
        if (slot != PartSlot.HEAD) return updatedView
        val newHead = updatedView.getPart(PartSlot.HEAD)
        val dOffX = newHead.offsetXNorm - oldPart.offsetXNorm
        val dOffY = newHead.offsetYNorm - oldPart.offsetYNorm
        val dRot = RigMath.normalizeDegrees(newHead.rotationDeg - oldPart.rotationDeg)
        val scaleRatio = if (oldPart.scale > 0.001f) newHead.scale / oldPart.scale else 1f
        if (dOffX == 0f && dOffY == 0f && dRot == 0f && kotlin.math.abs(scaleRatio - 1f) < 0.0001f) {
            return updatedView
        }
        val syncedParts = updatedView.parts.map { part ->
            if (part.slot in HEAD_ATTACHED_SLOTS) {
                val relX = (part.offsetXNorm - oldPart.offsetXNorm) * scaleRatio
                val relY = (part.offsetYNorm - oldPart.offsetYNorm) * scaleRatio
                part.copy(
                    offsetXNorm = (newHead.offsetXNorm + relX).coerceIn(-1.2f, 1.2f),
                    offsetYNorm = (newHead.offsetYNorm + relY).coerceIn(-1.2f, 1.2f),
                    scale = (part.scale * scaleRatio).coerceIn(0.25f, 3.0f),
                    rotationDeg = RigMath.normalizeDegrees(part.rotationDeg + dRot),
                )
            } else {
                part
            }
        }
        return updatedView.copy(parts = syncedParts)
    }
}
