package com.example.studio.rigforge.ui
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.HideImage
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LinearScale
import androidx.compose.material.icons.filled.Palette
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
import androidx.compose.ui.unit.dp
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
            if (isExpanded) {
                Row(modifier = Modifier.fillMaxSize()) {
                    FullHeightCanvasStage(
                        state = state,
                        assetStore = assetStore,
                        viewModel = viewModel,
                        modifier = Modifier
                            .weight(1.3f)
                            .fillMaxHeight(),
                    )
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
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    FullHeightCanvasStage(
                        state = state,
                        assetStore = assetStore,
                        viewModel = viewModel,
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
                            state.selectedCustomBoneId?.let { viewModel.updateCustomBone(it, pushUndo = false, fn) }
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
                onMoveWheel = { id, x, y -> viewModel.updateWheel(id) { it.copy(xNorm = x, yNorm = y) } },
                onMoveRotor = { x, y -> viewModel.updateRotor(xNorm = x, yNorm = y) },
            )
        }

        // Top Overlay: Horizontal X precision slider right below status bar inset
        CanvasOverlayXSlider(
            value = xVal,
            readout = xReadout,
            accent = accent,
            onValueChange = viewModel::setOverlayX,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(start = 10.dp, end = 10.dp, top = 6.dp),
        )

        // Right Overlay: Vertical Y precision slider
        CanvasOverlayYSlider(
            value = yVal,
            readout = yReadout,
            accent = accent,
            onValueChange = viewModel::setOverlayY,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .statusBarsPadding()
                .padding(top = 62.dp, bottom = 12.dp, end = 10.dp),
        )

        // Left Overlay: ICON-ONLY vertical toolbar (Bone, PNG, Undo, Redo, Background Color, Direct Export)
        val bgIconTint = when (val bg = state.canvasBackground) {
            is CanvasBackground.Solid -> Color(bg.colorHex)
            else -> BoneCyan
        }
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .statusBarsPadding()
                .padding(top = 62.dp, bottom = 12.dp, start = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (state.activeCategory.isCharacter) {
                CanvasIconButton(
                    icon = Icons.Filled.LinearScale,
                    contentDescription = stringResource(R.string.toggle_skeleton),
                    active = state.showSkeleton,
                    accent = BoneCyan,
                    onClick = viewModel::toggleSkeleton,
                    testTag = "toggle_skeleton_button",
                )
            }
            CanvasIconButton(
                icon = if (state.showPngs) Icons.Filled.Image else Icons.Filled.HideImage,
                contentDescription = "Toggle PNG",
                active = state.showPngs,
                accent = PartAmber,
                onClick = viewModel::togglePngs,
                testTag = "toggle_pngs_button",
            )
            if (state.activeCategory.isCharacter) {
                CanvasIconButton(
                    icon = Icons.AutoMirrored.Filled.Undo,
                    contentDescription = "Undo",
                    active = false,
                    enabled = state.canUndo,
                    accent = StudioTextPrimary,
                    onClick = viewModel::undo,
                    testTag = "undo_button",
                )
                CanvasIconButton(
                    icon = Icons.AutoMirrored.Filled.Redo,
                    contentDescription = "Redo",
                    active = false,
                    enabled = state.canRedo,
                    accent = StudioTextPrimary,
                    onClick = viewModel::redo,
                    testTag = "redo_button",
                )
            }
            CanvasIconButton(
                icon = Icons.Filled.Palette,
                contentDescription = "Background Color",
                active = state.canvasBackground is CanvasBackground.Solid,
                accent = bgIconTint,
                onClick = viewModel::openBgColorDialog,
                testTag = "background_color_button",
            )
            CanvasIconButton(
                icon = Icons.Filled.Archive,
                contentDescription = stringResource(R.string.action_export_zip),
                active = true,
                accent = StatusEmerald,
                onClick = viewModel::openExportDialog,
                testTag = "open_export_dialog_button",
            )
        }
    }
}

@Composable
private fun CanvasIconButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    accent: Color,
    enabled: Boolean = true,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = StudioSurface.copy(alpha = if (active) 0.92f else 0.78f),
        border = BorderStroke(
            width = if (active) 1.5.dp else 1.dp,
            color = when {
                !enabled -> StudioOutline.copy(alpha = 0.35f)
                active -> accent
                else -> StudioOutline
            },
        ),
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = when {
                    !enabled -> StudioTextMuted.copy(alpha = 0.45f)
                    active -> accent
                    else -> StudioTextPrimary
                },
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
