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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.HideImage
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LinearScale
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.studio.rigforge.data.AssetStore
import com.example.studio.rigforge.draw.DrawStudioSheet
import com.example.studio.rigforge.model.BoneId
import com.example.studio.rigforge.model.EditMode
import com.example.studio.rigforge.model.PartSlot
import com.example.studio.rigforge.model.ViewSide
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Layers
import com.example.studio.rigforge.ui.components.BackgroundColorDialog
import com.example.studio.rigforge.ui.components.CanvasOverlayXSlider
import com.example.studio.rigforge.ui.components.CanvasOverlayYSlider
import com.example.studio.rigforge.ui.components.CategoryPickerDialog
import com.example.studio.rigforge.ui.components.CharacterCanvas
import com.example.studio.rigforge.ui.components.ExtraBonesPanel
import com.example.studio.rigforge.ui.components.LayerManagerPopoverDialog
import com.example.studio.rigforge.ui.components.NewCharacterNameDialog
import com.example.studio.rigforge.ui.components.PartsPanel
import com.example.studio.rigforge.ui.components.StudioBottomDock
import com.example.studio.rigforge.ui.components.StudioTogglePill
import com.example.studio.rigforge.ui.components.VehicleCanvas
import com.example.studio.rigforge.ui.components.WardrobePopoverDialog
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
    onExitToStudio: (() -> Unit)? = null,
    onSaveToScene: (() -> Unit)? = null,
) {
    var showWardrobePopover by remember { mutableStateOf(false) }
    var showLayerManagerPopover by remember { mutableStateOf(false) }
    var showNewCharDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = StudioObsidian,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp),
            )
        },
    ) { _ ->
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 720.dp
            val showBottomPanel = !state.isFullscreenCanvas &&
                (!state.activeCategory.isCharacter || state.activeDockSection != CreatorDockSection.NONE)

            if (isExpanded) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight(),
                    ) {
                        if (!state.isFullscreenCanvas) {
                            CreatorTopBar(
                                state = state,
                                viewModel = viewModel,
                                onExitToStudio = onExitToStudio,
                                onSaveToScene = onSaveToScene,
                            )
                        }
                        CleanCanvasStage(
                            state = state,
                            assetStore = assetStore,
                            viewModel = viewModel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        )
                    }
                    if (showBottomPanel) {
                        Column(
                            modifier = Modifier
                                .weight(0.95f)
                                .fillMaxHeight()
                                .background(StudioSurface)
                                .statusBarsPadding(),
                        ) {
                            CreatorModeStrip(
                                state = state,
                                viewModel = viewModel,
                                onOpenWardrobe = { showWardrobePopover = true },
                                onOpenLayers = { showLayerManagerPopover = true },
                                onOpenNewCharacter = { showNewCharDialog = true },
                            )
                            HorizontalDivider(color = StudioOutline, thickness = 1.dp)
                            StudioBottomDock(
                                state = state,
                                viewModel = viewModel,
                                onPickImage = onPickImage,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                            )
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (!state.isFullscreenCanvas) {
                        CreatorTopBar(
                            state = state,
                            viewModel = viewModel,
                            onExitToStudio = onExitToStudio,
                            onSaveToScene = onSaveToScene,
                        )
                    }
                    // Top ~52%: clean, unobstructed canvas
                    CleanCanvasStage(
                        state = state,
                        assetStore = assetStore,
                        viewModel = viewModel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(if (showBottomPanel) 0.52f else 1f),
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
                        visible = showBottomPanel,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.48f),
                    ) {
                        // Bottom ~48%: clean mode bar + smooth scrollable tools panel
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(StudioSurface),
                        ) {
                            HorizontalDivider(color = StudioOutline, thickness = 1.dp)
                            CreatorModeStrip(
                                state = state,
                                viewModel = viewModel,
                                onOpenWardrobe = { showWardrobePopover = true },
                                onOpenLayers = { showLayerManagerPopover = true },
                                onOpenNewCharacter = { showNewCharDialog = true },
                            )
                            HorizontalDivider(color = StudioOutline.copy(alpha = 0.6f), thickness = 1.dp)
                            StudioBottomDock(
                                state = state,
                                viewModel = viewModel,
                                onPickImage = onPickImage,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }

    // Full-screen 50/50 Layer Drawing Studio
    if (state.showDrawStudio && state.activeCategory.isCharacter) {
        val targetCustomId = state.drawStudioTargetCustomBoneId
        val targetCustom = targetCustomId?.let { id -> state.activeViewRig.customBones.firstOrNull { it.id == id } }
        val layerName = targetCustom?.name ?: state.selectedPartSlot.displayName
        val existingAssetId = targetCustom?.localAssetId ?: state.selectedPart.localAssetId
        val initialBitmap = remember(existingAssetId, state.showDrawStudio) {
            existingAssetId?.let { assetStore.loadAndroidBitmap(it) }
        }
        DrawStudioSheet(
            layerName = layerName,
            initialBitmap = initialBitmap,
            onSave = viewModel::saveDrawnBitmapToActiveLayer,
            onDismiss = viewModel::dismissDrawStudio,
        )
    }

    if (showWardrobePopover && state.activeCategory.isCharacter) {
        WardrobePopoverDialog(
            onApplyPreset = { preset, fill, outline, outlineW, texture, scale ->
                viewModel.applyWardrobePreset(preset, fill, outline, outlineW, texture, scale)
            },
            onDismiss = { showWardrobePopover = false },
        )
    }

    if (showLayerManagerPopover && state.activeCategory.isCharacter) {
        LayerManagerPopoverDialog(
            state = state,
            viewModel = viewModel,
            onDismiss = { showLayerManagerPopover = false },
        )
    }

    if (showNewCharDialog) {
        NewCharacterNameDialog(
            initialCategory = state.activeCategory,
            onCreate = { name, cat ->
                viewModel.createNewNamedCharacter(name, cat)
                showNewCharDialog = false
            },
            onDismiss = { showNewCharDialog = false },
        )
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
                    text = "Export ZIP Backup",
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
                        label = { Text("Character Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("export_name_input"),
                    )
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
                    Text("Export ZIP")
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
private fun CreatorTopBar(
    state: StudioUiState,
    viewModel: StudioViewModel,
    onExitToStudio: (() -> Unit)?,
    onSaveToScene: (() -> Unit)?,
) {
    Surface(
        color = StudioSurface,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
        ) {
            if (onExitToStudio != null) {
                IconButton(onClick = onExitToStudio, modifier = Modifier.testTag("creator_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Timeline",
                        tint = StudioTextPrimary,
                    )
                }
            }
            Text(
                text = if (state.activeCategory.isCharacter) state.activeCharacter.name else state.vehicleProject.name,
                color = StudioTextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
            )
            IconButton(
                onClick = viewModel::undo,
                enabled = state.canUndo,
                modifier = Modifier.testTag("undo_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Undo,
                    contentDescription = "Undo",
                    tint = if (state.canUndo) BoneCyan else StudioTextMuted.copy(alpha = 0.35f),
                )
            }
            IconButton(
                onClick = viewModel::redo,
                enabled = state.canRedo,
                modifier = Modifier.testTag("redo_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Redo,
                    contentDescription = "Redo",
                    tint = if (state.canRedo) BoneCyan else StudioTextMuted.copy(alpha = 0.35f),
                )
            }
            if (state.activeCategory.isCharacter) {
                IconButton(
                    onClick = viewModel::togglePlaying,
                    modifier = Modifier.testTag("rail_play_pause_button"),
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (state.isPlaying) stringResource(R.string.toggle_pause) else stringResource(R.string.toggle_play),
                        tint = if (state.isPlaying) StatusEmerald else StudioTextPrimary,
                    )
                }
            } else {
                IconButton(
                    onClick = viewModel::toggleWheelSpin,
                    modifier = Modifier.testTag("rail_play_pause_button"),
                ) {
                    Icon(
                        imageVector = if (state.wheelSpinEnabled) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = "Toggle Wheel Spin",
                        tint = if (state.wheelSpinEnabled) StatusEmerald else StudioTextPrimary,
                    )
                }
            }
            if (onSaveToScene != null && state.activeCategory.isCharacter) {
                Button(
                    onClick = onSaveToScene,
                    enabled = !state.isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = StatusEmerald, contentColor = StudioObsidian),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("save_to_scene_button"),
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = if (state.editingStudioTemplateId != null) "Update" else "Save",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            IconButton(
                onClick = viewModel::toggleFullscreenCanvas,
                modifier = Modifier.testTag("fullscreen_toggle_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Fullscreen,
                    contentDescription = "Fullscreen Canvas",
                    tint = BoneCyan,
                )
            }
        }
    }
}

@Composable
private fun CreatorModeStrip(
    state: StudioUiState,
    viewModel: StudioViewModel,
    onOpenWardrobe: () -> Unit,
    onOpenLayers: () -> Unit,
    onOpenNewCharacter: () -> Unit,
) {
    val bgTint = when (val bg = state.canvasBackground) {
        is CanvasBackground.Solid -> Color(bg.colorHex)
        else -> BoneCyan
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        if (state.activeCategory.isCharacter) {
            IconButton(
                onClick = onOpenNewCharacter,
                modifier = Modifier.testTag("btn_new_character"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "New Character", tint = StatusEmerald)
            }
            StudioTogglePill(
                label = "Draw",
                checked = state.showDrawStudio,
                accent = StatusEmerald,
                onToggle = { viewModel.openDrawStudio() },
                modifier = Modifier.testTag("open_draw_studio_button"),
            )
            StudioTogglePill(
                label = "Wardrobe",
                checked = false,
                accent = PartAmber,
                onToggle = onOpenWardrobe,
                modifier = Modifier.testTag("open_wardrobe_button"),
            )
            StudioTogglePill(
                label = "Layers",
                checked = false,
                accent = StatusViolet,
                onToggle = onOpenLayers,
                modifier = Modifier.testTag("open_layers_button"),
            )
            StudioTogglePill(
                label = "Auto-Rig",
                checked = false,
                accent = BoneCyan,
                onToggle = viewModel::autoRigAllLayers,
                modifier = Modifier.testTag("btn_auto_rig"),
            )
            StudioTogglePill(
                label = "Rig",
                checked = state.isPartsToolsOpen,
                accent = PartAmber,
                onToggle = { viewModel.toggleDockSection(CreatorDockSection.PARTS) },
                modifier = Modifier.testTag("rail_parts_button"),
            )
            StudioTogglePill(
                label = "Pose",
                checked = state.activeDockSection == CreatorDockSection.POSE,
                accent = BoneCyan,
                onToggle = { viewModel.toggleDockSection(CreatorDockSection.POSE) },
                modifier = Modifier.testTag("rail_pose_button"),
            )
            StudioTogglePill(
                label = if (state.ikModeEnabled) "IK ON" else "IK",
                checked = state.ikModeEnabled,
                accent = StatusViolet,
                onToggle = viewModel::toggleIkMode,
                modifier = Modifier.testTag("ik_mode_toggle_button"),
            )
            IconButton(
                onClick = viewModel::cutSelectedLayerToClipboard,
                modifier = Modifier.testTag("creator_cut_button"),
            ) {
                Icon(Icons.Filled.ContentCut, contentDescription = "Cut Layer", tint = PartAmber)
            }
            IconButton(
                onClick = viewModel::copySelectedLayerToClipboard,
                modifier = Modifier.testTag("creator_copy_button"),
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Layer", tint = BoneCyan)
            }
            IconButton(
                onClick = viewModel::pasteLayerFromClipboard,
                modifier = Modifier.testTag("creator_paste_button"),
            ) {
                Icon(Icons.Filled.ContentPaste, contentDescription = "Paste Layer", tint = StatusEmerald)
            }
            IconButton(
                onClick = viewModel::openPartsSheet,
                modifier = Modifier.testTag("rail_base_button"),
            ) {
                Icon(Icons.Filled.Tune, contentDescription = "Base Parts & Overlap", tint = BoneCyan)
            }
            IconButton(
                onClick = viewModel::toggleSkeleton,
                modifier = Modifier.testTag("toggle_skeleton_button"),
            ) {
                Icon(
                    Icons.Filled.LinearScale,
                    contentDescription = stringResource(R.string.toggle_skeleton),
                    tint = if (state.showSkeleton) BoneCyan else StudioTextMuted,
                )
            }
        }
        IconButton(
            onClick = viewModel::togglePngs,
            modifier = Modifier.testTag("toggle_pngs_button"),
        ) {
            Icon(
                imageVector = if (state.showPngs) Icons.Filled.Image else Icons.Filled.HideImage,
                contentDescription = "Toggle PNG Visibility",
                tint = if (state.showPngs) PartAmber else StudioTextMuted,
            )
        }
        IconButton(
            onClick = viewModel::openBgColorDialog,
            modifier = Modifier.testTag("background_color_button"),
        ) {
            Icon(Icons.Filled.Palette, contentDescription = "Background Color", tint = bgTint)
        }
        IconButton(
            onClick = viewModel::openExportDialog,
            modifier = Modifier.testTag("open_export_dialog_button"),
        ) {
            Icon(Icons.Filled.Archive, contentDescription = stringResource(R.string.action_export_zip), tint = StatusEmerald)
        }
    }
}

@Composable
private fun CleanCanvasStage(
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
    val xReadout = viewModel.overlayXReadout(state)
    val yReadout = viewModel.overlayYReadout(state)
    val showXYOverlays = !state.isFullscreenCanvas &&
        (!state.activeCategory.isCharacter || state.activeTool == PartToolMode.MOVE)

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
                ikModeEnabled = state.ikModeEnabled,
                onIkDragBone = viewModel::applyTwoBoneIkDrag,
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

        // X/Y precision sliders only appear when Move tool is active — keeps canvas clean & unobstructed
        if (showXYOverlays) {
            CanvasOverlayXSlider(
                value = xVal,
                readout = xReadout,
                accent = accent,
                onValueChange = viewModel::setOverlayX,
                onDragStart = viewModel::beginEditBatch,
                onDragEnd = viewModel::endEditBatch,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(start = 8.dp, end = 8.dp, top = 4.dp),
            )
            CanvasOverlayYSlider(
                value = yVal,
                readout = yReadout,
                accent = accent,
                onValueChange = viewModel::setOverlayY,
                onDragStart = viewModel::beginEditBatch,
                onDragEnd = viewModel::endEditBatch,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(top = 44.dp, bottom = 8.dp, end = 6.dp),
            )
        }

        // Subtle status pill when IK Mode is active
        if (state.activeCategory.isCharacter && state.ikModeEnabled) {
            Surface(
                color = StatusViolet.copy(alpha = 0.9f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp),
            ) {
                Text(
                    text = "IK Active · Drag hand/foot",
                    color = StudioObsidian,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}
