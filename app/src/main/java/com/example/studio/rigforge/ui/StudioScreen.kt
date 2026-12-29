package com.example.studio.rigforge.ui
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.HideImage
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LinearScale
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.studio.rigforge.data.AssetStore
import com.example.studio.rigforge.model.BoneId
import com.example.studio.rigforge.model.EditMode
import com.example.studio.rigforge.model.PartSlot
import com.example.studio.rigforge.model.ViewSide
import com.example.studio.rigforge.ui.components.BackgroundColorDialog
import com.example.studio.rigforge.ui.components.CanvasOverlayXSlider
import com.example.studio.rigforge.ui.components.CanvasOverlayYSlider
import com.example.studio.rigforge.ui.components.CategoryPickerDialog
import com.example.studio.rigforge.ui.components.CharacterCanvas
import com.example.studio.rigforge.ui.components.ExtraBonesPanel
import com.example.studio.rigforge.ui.components.FaceHasEyesToggleRow
import com.example.studio.rigforge.ui.components.PartsPanel
import com.example.studio.rigforge.ui.components.StudioBottomDock
import com.example.studio.rigforge.ui.components.StudioTogglePill
import com.example.studio.rigforge.ui.components.VehicleCanvas
import com.example.studio.rigforge.ui.theme.BoneCyan
import com.example.studio.rigforge.ui.theme.PartAmber
import com.example.studio.rigforge.ui.theme.StatusCoral
import com.example.studio.rigforge.ui.theme.StatusEmerald
import com.example.studio.rigforge.ui.theme.StatusViolet
import com.example.studio.rigforge.ui.theme.StudioObsidian
import com.example.studio.rigforge.ui.theme.StudioOutline
import com.example.studio.rigforge.ui.theme.StudioSurface
import com.example.studio.rigforge.ui.theme.StudioSurfaceElevated
import com.example.studio.rigforge.ui.theme.StudioTextMuted
import com.example.studio.rigforge.ui.theme.StudioTextPrimary
import com.example.studio.rigforge.ui.theme.StudioTextSecondary
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioScreen(
    state: StudioUiState,
    assetStore: AssetStore,
    snackbarHostState: SnackbarHostState,
    manifestPreview: Pair<String, String>?,
    onDismissManifestPreview: () -> Unit,
    viewModel: StudioViewModel,
    onPickImage: (PendingImageTarget) -> Unit,
    onExportZip: (isScene: Boolean) -> Unit,
    onShareZip: (isScene: Boolean) -> Unit,
    onImportZip: () -> Unit,
) {
    Scaffold(
        containerColor = StudioObsidian,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 120.dp),
            )
        },
    ) { _ ->
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 720.dp
            val showBottomBar = !state.isFullscreenCanvas &&
                (!state.activeCategory.isCharacter || state.activeDockSection != CreatorDockSection.NONE)
            if (isExpanded) {
                Row(modifier = Modifier.fillMaxSize()) {
                    FullHeightCanvasStage(
                        state = state,
                        assetStore = assetStore,
                        viewModel = viewModel,
                        onPickImage = onPickImage,
                        bottomBarVisible = showBottomBar,
                        modifier = Modifier
                            .weight(1.3f)
                            .fillMaxHeight(),
                    )
                    if (showBottomBar) {
                        Column(
                            modifier = Modifier
                                .weight(0.95f)
                                .fillMaxHeight()
                                .background(StudioSurface)
                                .statusBarsPadding(),
                        ) {
                            Spacer(Modifier.weight(1f))
                            StudioBottomDock(
                                state = state,
                                viewModel = viewModel,
                                onPickImage = onPickImage,
                            )
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    FullHeightCanvasStage(
                        state = state,
                        assetStore = assetStore,
                        viewModel = viewModel,
                        onPickImage = onPickImage,
                        bottomBarVisible = showBottomBar,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )
                    if (state.isBusy) {
                        LinearProgressIndicator(
                            color = BoneCyan,
                            trackColor = StudioSurfaceElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp),
                        )
                    }
                    AnimatedVisibility(
                        visible = showBottomBar,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            HorizontalDivider(color = StudioOutline, thickness = 1.dp)
                            StudioBottomDock(
                                state = state,
                                viewModel = viewModel,
                                onPickImage = onPickImage,
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.showBgColorDialog) {
        BackgroundColorDialog(
            current = state.canvasBackground,
            onSelect = viewModel::setCanvasBackground,
            onDismiss = viewModel::dismissBgColorDialog,
        )
    }

    if (state.showExportDialog) {
        val currentName = if (state.activeCategory.isCharacter) state.activeCharacter.name else state.vehicleProject.name
        var exportName by remember(state.showExportDialog, currentName) { mutableStateOf(currentName) }
        AlertDialog(
            onDismissRequest = viewModel::dismissExportDialog,
            containerColor = StudioSurfaceElevated,
            title = {
                Text(
                    text = "Export ZIP",
                    color = StatusEmerald,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = exportName,
                        onValueChange = { exportName = it },
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("export_name_input"),
                    )
                    if (state.activeCategory.isCharacter) {
                        val hasHeadPng = state.activeViewRig.getPart(PartSlot.HEAD).localAssetId != null
                        if (hasHeadPng || state.activeCharacter.headIncludesEyes) {
                            FaceHasEyesToggleRow(
                                checked = state.activeCharacter.headIncludesEyes,
                                onToggle = viewModel::setHeadIncludesEyes,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = exportName.trim().ifEmpty { currentName }
                        if (state.activeCategory.isCharacter) {
                            viewModel.updateCharacterMeta(name = trimmed)
                        } else {
                            viewModel.updateVehicleMeta(trimmed)
                        }
                        viewModel.dismissExportDialog()
                        onExportZip(false)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusEmerald, contentColor = StudioObsidian),
                    modifier = Modifier.testTag("confirm_export_zip_button"),
                ) {
                    Text("Export")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissExportDialog) {
                    Text("Cancel", color = StudioTextSecondary)
                }
            },
        )
    }

    if (state.showPartsSheet && state.activeCategory.isCharacter) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var showExtraTab by remember { mutableStateOf(false) }
        ModalBottomSheet(
            onDismissRequest = viewModel::dismissPartsSheet,
            sheetState = sheetState,
            containerColor = StudioSurface,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StudioTogglePill(
                        label = "Parts",
                        checked = !showExtraTab,
                        accent = PartAmber,
                        onToggle = { showExtraTab = false },
                        modifier = Modifier.weight(1f),
                    )
                    StudioTogglePill(
                        label = "Extra Bones",
                        checked = showExtraTab,
                        accent = StatusViolet,
                        onToggle = { showExtraTab = true },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (!showExtraTab) {
                    PartsPanel(
                        viewRig = state.activeViewRig,
                        selectedPartSlot = state.selectedPartSlot,
                        onSelectPart = { slot: PartSlot ->
                            viewModel.selectPart(slot)
                            viewModel.dismissPartsSheet()
                        },
                        onToggleVisibility = viewModel::togglePartVisibility,
                        onSwitchLimbMode = viewModel::switchLimbMode,
                        onUploadPngForSlot = { slot ->
                            viewModel.selectPart(slot)
                            onPickImage(PendingImageTarget.PART_SLOT)
                        },
                        headIncludesEyes = state.activeCharacter.headIncludesEyes,
                        onToggleHeadIncludesEyes = viewModel::setHeadIncludesEyes,
                    )
                } else {
                    ExtraBonesPanel(
                        customBones = state.activeViewRig.customBones,
                        selectedCustomBoneId = state.selectedCustomBoneId,
                        onSelectCustomBone = viewModel::selectCustomBone,
                        onAddBone = { name, parent -> viewModel.addCustomBone(name, parent, null, true) },
                        onDeleteBone = viewModel::deleteCustomBone,
                        onUpdateSelected = { fn ->
                            state.selectedCustomBoneId?.let { viewModel.updateCustomBone(it, pushUndo = false, continuous = true, fn) }
                        },
                        onUploadSelectedPng = { onPickImage(PendingImageTarget.CUSTOM_BONE) },
                        onClearSelectedPng = { state.selectedCustomBoneId?.let(viewModel::clearCustomBonePng) },
                    )
                }
            }
        }
    }

    if (state.showAddBoneDialog) {
        val defaultParentCustomId = state.selectedCustomBoneId
        val defaultParentStd = state.selectedCustomBone?.parentBone ?: state.selectedBoneId
        var boneName by remember(state.showAddBoneDialog) { mutableStateOf("") }
        var parentCustomId by remember(state.showAddBoneDialog, defaultParentCustomId) { mutableStateOf(defaultParentCustomId) }
        var parentBone by remember(state.showAddBoneDialog, defaultParentStd) { mutableStateOf(defaultParentStd) }

        AlertDialog(
            onDismissRequest = viewModel::dismissAddBoneDialog,
            containerColor = StudioSurfaceElevated,
            title = { Text("Add Bone", color = StudioTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = boneName,
                        onValueChange = { boneName = it },
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_bone_name_input"),
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(state.activeViewRig.customBones, key = { it.id }) { cb ->
                            StudioTogglePill(
                                label = cb.name,
                                checked = parentCustomId == cb.id,
                                accent = StatusViolet,
                                onToggle = {
                                    parentCustomId = cb.id
                                    parentBone = cb.parentBone
                                },
                            )
                        }
                        items(BoneId.entries) { b ->
                            StudioTogglePill(
                                label = b.shortCode,
                                checked = parentCustomId == null && parentBone == b,
                                accent = BoneCyan,
                                onToggle = {
                                    parentCustomId = null
                                    parentBone = b
                                },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addCustomBone(
                            name = boneName.ifBlank { "Bone ${state.activeViewRig.customBones.size + 1}" },
                            parentBone = parentBone,
                            parentCustomBoneId = parentCustomId,
                            attachToParentEnd = true,
                        )
                        viewModel.dismissAddBoneDialog()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusViolet, contentColor = StudioObsidian),
                    modifier = Modifier.testTag("confirm_add_bone_button"),
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissAddBoneDialog) {
                    Text("Cancel", color = StudioTextSecondary)
                }
            },
        )
    }

    if (manifestPreview != null) {
        AlertDialog(
            onDismissRequest = onDismissManifestPreview,
            containerColor = StudioSurfaceElevated,
            title = { Text(manifestPreview.first, color = BoneCyan, style = MaterialTheme.typography.titleMedium) },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .background(StudioObsidian, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                        .verticalScroll(rememberScrollState())
                        .horizontalScroll(rememberScrollState()),
                ) {
                    Text(
                        text = manifestPreview.second,
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioTextPrimary,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissManifestPreview) {
                    Text(stringResource(R.string.action_close), color = BoneCyan)
                }
            },
        )
    }

    if (state.showCategoryPicker) {
        CategoryPickerDialog(
            currentCategory = state.activeCategory,
            onSelectCategory = viewModel::chooseInitialCategory,
            onDismiss = viewModel::dismissCategoryPicker,
        )
    }
}

@Composable
private fun FullHeightCanvasStage(
    state: StudioUiState,
    assetStore: AssetStore,
    viewModel: StudioViewModel,
    onPickImage: (PendingImageTarget) -> Unit,
    bottomBarVisible: Boolean,
    modifier: Modifier = Modifier,
) {
    val accent = when {
        !state.activeCategory.isCharacter -> if (state.vehicleTab == VehicleTab.ROTOR) BoneCyan else PartAmber
        state.selectedCustomBoneId != null -> StatusViolet
        state.editMode == EditMode.BONE -> BoneCyan
        else -> PartAmber
    }
    val xVal = viewModel.overlayXNorm(state)
    val yVal = viewModel.overlayYNorm(state)
    val xReadout = String.format("%+d", (xVal * 100f).roundToInt())
    val yReadout = String.format("%+d", (yVal * 100f).roundToInt())

    Box(modifier = modifier) {
        if (state.activeCategory.isCharacter) {
            CharacterCanvas(
                project = state.activeCharacter,
                viewSide = ViewSide.SIDE,
                editMode = state.editMode,
                activeTool = state.activeTool,
                previewAnim = state.previewAnim,
                isPlaying = state.isPlaying,
                showSkeleton = state.showSkeleton,
                showPngs = state.showPngs,
                showPivots = state.showPivots,
                selectedPartSlot = state.selectedPartSlot,
                selectedBoneId = state.selectedBoneId,
                selectedCustomBoneId = state.selectedCustomBoneId,
                cameraResetToken = state.cameraResetToken,
                canvasBackground = state.canvasBackground,
                assetStore = assetStore,
                onSelectPart = viewModel::selectPart,
                onSelectBone = viewModel::selectBone,
                onSelectCustomBone = viewModel::selectCustomBone,
                onDragDelta = viewModel::applyCanvasDrag,
                onDragBoneEndpoint = viewModel::applyBoneEndpointDrag,
                onDragCustomBoneEndpoint = viewModel::applyCustomBoneEndpointDrag,
                onRotateBoneDrag = viewModel::applyBoneRotationDrag,
                onRotateCustomBoneDrag = viewModel::applyCustomBoneRotationDrag,
                onDragStart = viewModel::beginEditBatch,
                onDragEnd = viewModel::endEditBatch,
            )
        } else {
            VehicleCanvas(
                vehicle = state.vehicleProject,
                activeTab = state.vehicleTab,
                selectedWheelId = state.selectedWheel?.id,
                spinEnabled = state.wheelSpinEnabled,
                driveSpeed = state.vehicleDriveSpeed,
                showVisuals = state.showPngs,
                cameraResetToken = state.cameraResetToken,
                canvasBackground = state.canvasBackground,
                assetStore = assetStore,
                onSelectWheel = viewModel::selectWheel,
                onMoveWheel = { id, x, y -> viewModel.updateWheel(id, continuous = true) { it.copy(xNorm = x, yNorm = y) } },
                onMoveRotor = { x, y -> viewModel.updateRotor(xNorm = x, yNorm = y) },
            )
        }

        if (state.isFullscreenCanvas) {
            // Fullscreen mode: only a single floating restore button stays visible over 100% Canvas
            Surface(
                onClick = viewModel::toggleFullscreenCanvas,
                shape = RoundedCornerShape(12.dp),
                color = StudioSurface.copy(alpha = 0.88f),
                border = BorderStroke(1.5.dp, BoneCyan),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(start = 10.dp, top = 10.dp)
                    .size(48.dp)
                    .testTag("exit_fullscreen_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.FullscreenExit,
                        contentDescription = "Show Menus",
                        tint = BoneCyan,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            return@Box
        }

        // Top Overlay: Horizontal X precision slider right below status bar inset
        CanvasOverlayXSlider(
            value = xVal,
            readout = xReadout,
            accent = accent,
            onValueChange = viewModel::setOverlayX,
            onDragStart = viewModel::beginEditBatch,
            onDragEnd = viewModel::endEditBatch,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(start = 8.dp, end = 8.dp, top = 4.dp),
        )

        // Right Overlay: Vertical Y precision slider (clears top X slider and bottom action strip)
        val yBottomPad = if (bottomBarVisible) 50.dp else 56.dp
        CanvasOverlayYSlider(
            value = yVal,
            readout = yReadout,
            accent = accent,
            onValueChange = viewModel::setOverlayY,
            onDragStart = viewModel::beginEditBatch,
            onDragEnd = viewModel::endEditBatch,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .statusBarsPadding()
                .then(if (bottomBarVisible) Modifier else Modifier.navigationBarsPadding())
                .padding(top = 52.dp, bottom = yBottomPad, end = 6.dp),
        )

        val bgIconTint = when (val bg = state.canvasBackground) {
            is CanvasBackground.Solid -> Color(bg.colorHex)
            else -> BoneCyan
        }
        val selectedCb = state.selectedCustomBone
        val canDelete = if (state.activeCategory.isCharacter) {
            selectedCb != null || state.selectedPart.localAssetId != null
        } else {
            false
        }
        val isFlipped = selectedCb?.flipH ?: state.selectedPart.flipH

        // Left Overlay: Bottom-aligned compact non-scrolling rail starting right above the bottom strip
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .statusBarsPadding()
                .then(if (bottomBarVisible) Modifier else Modifier.navigationBarsPadding())
                .padding(top = 52.dp, bottom = 48.dp, start = 6.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CanvasIconButton(
                icon = Icons.Filled.Fullscreen,
                label = "Full",
                contentDescription = "Fullscreen Canvas",
                active = false,
                accent = BoneCyan,
                onClick = viewModel::toggleFullscreenCanvas,
                testTag = "fullscreen_toggle_button",
            )

            if (state.activeCategory.isCharacter) {
                CanvasIconButton(
                    icon = Icons.Filled.AccessibilityNew,
                    label = "Pose",
                    contentDescription = "Pose & Animations",
                    active = state.activeDockSection == CreatorDockSection.POSE,
                    accent = StatusEmerald,
                    onClick = { viewModel.toggleDockSection(CreatorDockSection.POSE) },
                    testTag = "rail_pose_button",
                )
                CanvasIconButton(
                    icon = Icons.Filled.Tune,
                    label = "Base",
                    contentDescription = "Base Parts & Overlap",
                    active = state.showPartsSheet,
                    accent = BoneCyan,
                    onClick = viewModel::openPartsSheet,
                    testTag = "rail_base_button",
                )
            }

            CanvasIconButton(
                icon = Icons.Filled.Archive,
                label = "ZIP",
                contentDescription = stringResource(R.string.action_export_zip),
                active = true,
                accent = StatusEmerald,
                onClick = viewModel::openExportDialog,
                testTag = "open_export_dialog_button",
            )
            CanvasIconButton(
                icon = Icons.Filled.Palette,
                label = "BG",
                contentDescription = "Background Color",
                active = state.canvasBackground is CanvasBackground.Solid,
                accent = bgIconTint,
                onClick = viewModel::openBgColorDialog,
                testTag = "background_color_button",
            )
            CanvasIconButton(
                icon = if (state.showPngs) Icons.Filled.Image else Icons.Filled.HideImage,
                label = "View",
                contentDescription = "Toggle PNG",
                active = state.showPngs,
                accent = PartAmber,
                onClick = viewModel::togglePngs,
                testTag = "toggle_pngs_button",
            )

            if (state.activeCategory.isCharacter) {
                CanvasIconButton(
                    icon = Icons.Filled.LinearScale,
                    label = "Rig",
                    contentDescription = stringResource(R.string.toggle_skeleton),
                    active = state.showSkeleton,
                    accent = BoneCyan,
                    onClick = viewModel::toggleSkeleton,
                    testTag = "toggle_skeleton_button",
                )
                CanvasIconButton(
                    icon = Icons.Filled.Delete,
                    label = "Del",
                    contentDescription = stringResource(R.string.action_clear_png),
                    active = canDelete,
                    enabled = canDelete,
                    accent = StatusCoral,
                    onClick = viewModel::deleteSelectedSelection,
                    testTag = "rail_delete_button",
                )
            }
        }

        // Bottom-of-Canvas Strip: 8 buttons side-by-side (white-marked buttons placed in red-marked slots)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .then(if (bottomBarVisible) Modifier else Modifier.navigationBarsPadding())
                .padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (state.activeCategory.isCharacter) {
                CanvasStripButton(
                    icon = Icons.Filled.Flip,
                    label = "Flip",
                    contentDescription = "Flip Horizontal",
                    active = isFlipped,
                    accent = if (selectedCb != null) StatusViolet else PartAmber,
                    onClick = viewModel::toggleFlipSelected,
                    testTag = "rail_flip_button",
                    modifier = Modifier.weight(1f),
                )
                CanvasStripButton(
                    icon = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    label = if (state.isPlaying) "Pause" else "Play",
                    contentDescription = if (state.isPlaying) stringResource(R.string.toggle_pause) else stringResource(R.string.toggle_play),
                    active = state.isPlaying,
                    accent = StatusEmerald,
                    onClick = viewModel::togglePlaying,
                    testTag = "rail_play_pause_button",
                    modifier = Modifier.weight(1f),
                )
                CanvasStripButton(
                    icon = Icons.Filled.SwapHoriz,
                    label = if (state.editMode == EditMode.BONE) "Bones" else "PNGs",
                    contentDescription = "Switch Bones or PNGs Mode",
                    active = state.editMode == EditMode.BONE,
                    accent = if (state.editMode == EditMode.BONE) BoneCyan else PartAmber,
                    onClick = viewModel::toggleEditMode,
                    testTag = "rail_mode_button",
                    modifier = Modifier.weight(1f),
                )
                CanvasStripButton(
                    icon = Icons.Filled.Category,
                    label = "Parts",
                    contentDescription = "Body Parts & Bones",
                    active = state.activeDockSection == CreatorDockSection.PARTS,
                    accent = PartAmber,
                    onClick = { viewModel.toggleDockSection(CreatorDockSection.PARTS) },
                    testTag = "rail_parts_button",
                    modifier = Modifier.weight(1f),
                )
            } else {
                CanvasStripButton(
                    icon = if (state.wheelSpinEnabled) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    label = if (state.wheelSpinEnabled) "Pause" else "Play",
                    contentDescription = "Toggle Wheel Spin",
                    active = state.wheelSpinEnabled,
                    accent = StatusEmerald,
                    onClick = viewModel::toggleWheelSpin,
                    testTag = "rail_play_pause_button",
                    modifier = Modifier.weight(1f),
                )
            }

            CanvasStripButton(
                icon = Icons.AutoMirrored.Filled.Undo,
                label = "Undo",
                contentDescription = "Undo",
                active = state.canUndo,
                enabled = state.canUndo,
                accent = BoneCyan,
                onClick = viewModel::undo,
                testTag = "undo_button",
                modifier = Modifier.weight(1f),
            )
            CanvasStripButton(
                icon = Icons.AutoMirrored.Filled.Redo,
                label = "Redo",
                contentDescription = "Redo",
                active = state.canRedo,
                enabled = state.canRedo,
                accent = BoneCyan,
                onClick = viewModel::redo,
                testTag = "redo_button",
                modifier = Modifier.weight(1f),
            )

            if (state.activeCategory.isCharacter) {
                CanvasStripButton(
                    icon = Icons.Filled.OpenWith,
                    label = "Tools",
                    contentDescription = "Move, Size, Pivot, Layer, Rotate",
                    active = state.activeDockSection == CreatorDockSection.TOOLS,
                    accent = PartAmber,
                    onClick = { viewModel.toggleDockSection(CreatorDockSection.TOOLS) },
                    testTag = "rail_tools_button",
                    modifier = Modifier.weight(1f),
                )
                CanvasStripButton(
                    icon = Icons.Filled.AddPhotoAlternate,
                    label = "PNG",
                    contentDescription = stringResource(R.string.action_upload_png),
                    active = true,
                    accent = StatusEmerald,
                    filledAccent = true,
                    onClick = {
                        if (selectedCb != null) {
                            onPickImage(PendingImageTarget.CUSTOM_BONE)
                        } else {
                            if (state.editMode == EditMode.BONE) viewModel.setEditMode(EditMode.PART_PNG)
                            onPickImage(PendingImageTarget.PART_SLOT)
                        }
                    },
                    testTag = "rail_upload_png_button",
                    modifier = Modifier.weight(1f),
                )
            } else {
                CanvasStripButton(
                    icon = Icons.Filled.AddPhotoAlternate,
                    label = "PNG",
                    contentDescription = stringResource(R.string.action_upload_png),
                    active = true,
                    accent = StatusEmerald,
                    filledAccent = true,
                    onClick = {
                        val target = when (state.vehicleTab) {
                            VehicleTab.ROTOR -> PendingImageTarget.VEHICLE_ROTOR
                            VehicleTab.WHEELS -> PendingImageTarget.VEHICLE_WHEEL
                            else -> PendingImageTarget.VEHICLE_BODY
                        }
                        onPickImage(target)
                    },
                    testTag = "rail_upload_png_button",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun CanvasIconButton(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    active: Boolean,
    accent: Color,
    enabled: Boolean = true,
    filledAccent: Boolean = false,
    onClick: () -> Unit,
    testTag: String,
) {
    val bgColor = when {
        filledAccent && enabled -> accent
        else -> StudioSurface.copy(alpha = if (active) 0.94f else 0.80f)
    }
    val contentColor = when {
        !enabled -> StudioTextMuted.copy(alpha = 0.42f)
        filledAccent -> StudioObsidian
        active -> accent
        else -> StudioTextPrimary
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(
            width = if (active) 1.4.dp else 1.dp,
            color = when {
                !enabled -> StudioOutline.copy(alpha = 0.35f)
                filledAccent -> accent
                active -> accent
                else -> StudioOutline
            },
        ),
        modifier = Modifier
            .size(width = 42.dp, height = 38.dp)
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                fontSize = 8.sp,
                lineHeight = 9.sp,
                fontWeight = if (active || filledAccent) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Clip,
            )
        }
    }
}

@Composable
private fun CanvasStripButton(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    active: Boolean,
    accent: Color,
    enabled: Boolean = true,
    filledAccent: Boolean = false,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val bgColor = when {
        filledAccent && enabled -> accent
        else -> StudioSurface.copy(alpha = if (active) 0.94f else 0.80f)
    }
    val contentColor = when {
        !enabled -> StudioTextMuted.copy(alpha = 0.38f)
        filledAccent -> StudioObsidian
        active -> accent
        else -> StudioTextPrimary
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(
            width = if (active && enabled) 1.3.dp else 1.dp,
            color = when {
                !enabled -> StudioOutline.copy(alpha = 0.30f)
                filledAccent -> accent
                active -> accent
                else -> StudioOutline
            },
        ),
        modifier = modifier
            .height(38.dp)
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                fontSize = 8.sp,
                lineHeight = 9.sp,
                fontWeight = if (active && enabled || filledAccent) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Clip,
            )
        }
    }
}
