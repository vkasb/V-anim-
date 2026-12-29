package com.example.studio.rigforge.ui.components
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LinearScale
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.studio.rigforge.model.BoneId
import com.example.studio.rigforge.model.EditMode
import com.example.studio.rigforge.model.PartSlot
import com.example.studio.rigforge.model.PreviewAnim
import com.example.studio.rigforge.model.ViewRigData
import com.example.studio.rigforge.model.WheelStyle
import com.example.studio.rigforge.ui.CreatorDockSection
import com.example.studio.rigforge.ui.PartToolMode
import com.example.studio.rigforge.ui.PendingImageTarget
import com.example.studio.rigforge.ui.StudioUiState
import com.example.studio.rigforge.ui.StudioViewModel
import com.example.studio.rigforge.ui.VehicleTab
import com.example.studio.rigforge.ui.theme.BoneCyan
import com.example.studio.rigforge.ui.theme.PartAmber
import com.example.studio.rigforge.ui.theme.StatusCoral
import com.example.studio.rigforge.ui.theme.StatusEmerald
import com.example.studio.rigforge.ui.theme.StatusViolet
import com.example.studio.rigforge.ui.theme.StudioObsidian
import com.example.studio.rigforge.ui.theme.StudioOutline
import com.example.studio.rigforge.ui.theme.StudioSurface
import com.example.studio.rigforge.ui.theme.StudioSurfaceElevated
import com.example.studio.rigforge.ui.theme.StudioSurfaceHigh
import com.example.studio.rigforge.ui.theme.StudioTextMuted
import com.example.studio.rigforge.ui.theme.StudioTextPrimary
import com.example.studio.rigforge.ui.theme.StudioTextSecondary

@Composable
fun StudioBottomDock(
    state: StudioUiState,
    viewModel: StudioViewModel,
    onPickImage: (PendingImageTarget) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = StudioSurface,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 6.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (state.activeCategory.isCharacter) {
                CharacterDockContent(state = state, viewModel = viewModel, onPickImage = onPickImage)
            } else {
                VehicleDockContent(state = state, viewModel = viewModel, onPickImage = onPickImage)
                HorizontalDivider(color = StudioOutline.copy(alpha = 0.55f), thickness = 1.dp)
                ArrowNudgeBar(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun ArrowNudgeBar(viewModel: StudioViewModel) {
    // Icon-only Arrow Nudge Bar (Left, Up, Down, Right, Reset)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
                IconButton(
                    onClick = { viewModel.nudgeSelection(-1, 0) },
                    modifier = Modifier.testTag("nudge_left"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.cd_nudge_left),
                        tint = BoneCyan,
                        modifier = Modifier.size(30.dp),
                    )
                }
                IconButton(
                    onClick = { viewModel.nudgeSelection(0, -1) },
                    modifier = Modifier.testTag("nudge_up"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowUp,
                        contentDescription = stringResource(R.string.cd_nudge_up),
                        tint = BoneCyan,
                        modifier = Modifier.size(30.dp),
                    )
                }
                IconButton(
                    onClick = { viewModel.nudgeSelection(0, 1) },
                    modifier = Modifier.testTag("nudge_down"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.cd_nudge_down),
                        tint = BoneCyan,
                        modifier = Modifier.size(30.dp),
                    )
                }
                IconButton(
                    onClick = { viewModel.nudgeSelection(1, 0) },
                    modifier = Modifier.testTag("nudge_right"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.cd_nudge_right),
                        tint = BoneCyan,
                        modifier = Modifier.size(30.dp),
                    )
                }
                IconButton(
                    onClick = viewModel::resetSelectedTransform,
                    modifier = Modifier.testTag("nudge_reset"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.action_reset),
                        tint = StudioTextPrimary,
                        modifier = Modifier.size(25.dp),
                    )
                }
            }
}

@Composable
private fun CharacterDockContent(
    state: StudioUiState,
    viewModel: StudioViewModel,
    onPickImage: (PendingImageTarget) -> Unit,
) {
    val activeAccent = when {
        state.selectedCustomBoneId != null -> StatusViolet
        state.editMode == EditMode.BONE -> BoneCyan
        else -> PartAmber
    }

    when (state.activeDockSection) {
        CreatorDockSection.NONE -> Unit

        CreatorDockSection.POSE -> {
            // Separate Pose / Animation chips bar (Play/Pause lives standalone in the left rail)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Pose",
                    style = MaterialTheme.typography.labelMedium,
                    color = StatusEmerald,
                    fontWeight = FontWeight.Bold,
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    items(PreviewAnim.entries) { anim ->
                        CompactPill(
                            label = anim.label.lowercase().replaceFirstChar { it.uppercase() },
                            checked = state.previewAnim == anim,
                            accent = if (anim == PreviewAnim.IDLE) StatusEmerald else BoneCyan,
                            onClick = { viewModel.selectPreviewAnim(anim) },
                            testTag = "anim_chip_${anim.name.lowercase()}",
                        )
                    }
                }
            }
        }

        CreatorDockSection.PARTS -> {
            // Fixed Base + Bones/PNGs toggle pinned left; remaining chips scroll right
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = viewModel::openPartsSheet,
            shape = RoundedCornerShape(10.dp),
            color = StudioSurfaceElevated,
            border = BorderStroke(1.dp, StudioOutline),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("open_parts_sheet_button"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(Icons.Filled.Tune, contentDescription = "Parts & Overlap", tint = BoneCyan, modifier = Modifier.size(16.dp))
                Text("Base", style = MaterialTheme.typography.labelMedium, color = StudioTextPrimary)
            }
        }
        CompactPill(
            label = if (state.editMode == EditMode.BONE) "Bones" else "PNGs",
            checked = state.editMode == EditMode.BONE,
            accent = if (state.editMode == EditMode.BONE) BoneCyan else PartAmber,
            onClick = viewModel::toggleEditMode,
            testTag = "toggle_edit_mode_chip",
        )
        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            item {
                Surface(
                    onClick = viewModel::openAddBoneDialog,
                    shape = RoundedCornerShape(10.dp),
                    color = StatusViolet.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, StatusViolet.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("add_extra_bone_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add Bone", tint = StatusViolet, modifier = Modifier.size(16.dp))
                        Text("Bone", style = MaterialTheme.typography.labelMedium, color = StatusViolet, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

        if (state.editMode == EditMode.BONE && state.selectedCustomBoneId == null) {
            items(BoneId.entries) { bone ->
                val isConnector = bone == BoneId.CLAVICLE_L || bone == BoneId.CLAVICLE_R ||
                    bone == BoneId.HIP_L || bone == BoneId.HIP_R
                CompactPill(
                    label = bone.shortCode,
                    checked = bone == state.selectedBoneId,
                    accent = if (isConnector) PartAmber else BoneCyan,
                    onClick = { viewModel.selectBone(bone) },
                    testTag = "bone_chip_${bone.name.lowercase()}",
                )
            }
        } else {
            val activeParts = state.activeViewRig.parts.filter {
                it.visible || it.localAssetId != null || it.slot.group.name == "CORE"
            }
            items(activeParts, key = { it.slot.name }) { part ->
                CompactPill(
                    label = part.slot.displayName,
                    checked = state.selectedCustomBoneId == null && part.slot == state.selectedPartSlot,
                    accent = PartAmber,
                    onClick = { viewModel.selectPart(part.slot) },
                    testTag = "part_chip_${part.slot.lowerName}",
                )
            }
        }

        items(state.activeViewRig.customBones, key = { it.id }) { cb ->
            CompactPill(
                label = cb.name,
                checked = state.selectedCustomBoneId == cb.id,
                accent = StatusViolet,
                onClick = { viewModel.selectCustomBone(cb.id) },
                testTag = "custom_bone_chip_${cb.id}",
            )
        }
        }
    }
        }

        CreatorDockSection.TOOLS -> {

    val selectedCb = state.selectedCustomBone
    // Inline contextual warning toggle when HEAD has an uploaded PNG and user is editing HEAD or EYES
    val hasHeadPng = state.activeViewRig.getPart(PartSlot.HEAD).localAssetId != null
    if (selectedCb == null && state.editMode == EditMode.PART_PNG && hasHeadPng &&
        (state.selectedPartSlot == PartSlot.HEAD || state.selectedPartSlot == PartSlot.EYES)
    ) {
        FaceHasEyesToggleRow(
            checked = state.activeCharacter.headIncludesEyes,
            onToggle = viewModel::setHeadIncludesEyes,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }

    // Inline contextual slider/stepper row when Size / Rotate / Layer / Custom Bone is active
    if (selectedCb != null && state.activeTool != PartToolMode.MOVE) {
        InlineToolValueRow(state = state, viewModel = viewModel, accent = StatusViolet)
    } else if (selectedCb == null && state.activeTool != PartToolMode.MOVE && state.activeTool != PartToolMode.PIVOT) {
        InlineToolValueRow(state = state, viewModel = viewModel, accent = activeAccent)
    }

    // Row 3: Tool pills + Flip + Visibility + Green Upload PNG icon button
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            item {
                CompactPill(
                    label = "${state.fineNudgeMultiplier}x",
                    checked = state.fineNudgeMultiplier > 1,
                    accent = activeAccent,
                    onClick = viewModel::cycleNudgeStep,
                    testTag = "nudge_step_button",
                )
            }
            items(PartToolMode.entries) { tool ->
                CompactPill(
                    label = tool.label,
                    checked = state.activeTool == tool,
                    accent = activeAccent,
                    onClick = { viewModel.setActiveTool(tool) },
                    testTag = "tool_${tool.name.lowercase()}",
                )
            }
            if (selectedCb != null) {
                item {
                    IconButton(onClick = { viewModel.updateCustomBone(selectedCb.id, true) { it.copy(flipH = !it.flipH) } }) {
                        Icon(Icons.Filled.Flip, contentDescription = "Flip", tint = if (selectedCb.flipH) StatusViolet else StudioTextSecondary)
                    }
                }
                item {
                    IconButton(onClick = { viewModel.deleteCustomBone(selectedCb.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete Bone", tint = StatusCoral)
                    }
                }
            } else if (state.editMode == EditMode.PART_PNG) {
                item {
                    IconButton(onClick = { viewModel.updateSelectedPart({ it.copy(flipH = !it.flipH) }, true) }) {
                        Icon(
                            Icons.Filled.Flip,
                            contentDescription = "Flip",
                            tint = if (state.selectedPart.flipH) PartAmber else StudioTextSecondary,
                        )
                    }
                }
                item {
                    IconButton(onClick = { viewModel.togglePartVisibility(state.selectedPartSlot) }) {
                        Icon(
                            imageVector = if (state.selectedPart.visible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                            contentDescription = stringResource(R.string.cd_toggle_visibility),
                            tint = if (state.selectedPart.visible) BoneCyan else StudioTextMuted,
                        )
                    }
                }
                if (state.selectedPart.localAssetId != null) {
                    item {
                        IconButton(onClick = viewModel::clearSelectedPartPng) {
                            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_clear_png), tint = StatusCoral)
                        }
                    }
                }
            }
        }

        // Emerald Upload PNG button (matches screenshot right green square button)
        Surface(
            onClick = {
                if (selectedCb != null) {
                    onPickImage(PendingImageTarget.CUSTOM_BONE)
                } else {
                    if (state.editMode == EditMode.BONE) viewModel.setEditMode(EditMode.PART_PNG)
                    onPickImage(PendingImageTarget.PART_SLOT)
                }
            },
            shape = RoundedCornerShape(12.dp),
            color = StatusEmerald,
            modifier = Modifier
                .size(48.dp)
                .testTag("upload_part_png_button"),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.AddPhotoAlternate,
                    contentDescription = stringResource(R.string.action_upload_png),
                    tint = StudioObsidian,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }

    HorizontalDivider(color = StudioOutline.copy(alpha = 0.55f), thickness = 1.dp)
    ArrowNudgeBar(viewModel = viewModel)
        }
    }
}

@Composable
private fun InlineToolValueRow(
    state: StudioUiState,
    viewModel: StudioViewModel,
    accent: Color,
) {
    val cb = state.selectedCustomBone
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = StudioSurfaceElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
    ) {
        when {
            cb != null && state.activeTool == PartToolMode.SIZE -> {
                InlineSlider(
                    value = cb.scale,
                    range = 0.3f..3.0f,
                    readout = String.format("%.2fx", cb.scale),
                    accent = accent,
                    onValueChange = { v -> viewModel.updateCustomBone(cb.id, continuous = true) { it.copy(scale = v) } },
                    onValueChangeFinished = viewModel::endEditBatch,
                )
            }
            cb != null && state.activeTool == PartToolMode.ROTATE -> {
                InlineSlider(
                    value = cb.angleDeg,
                    range = -180f..180f,
                    readout = String.format("%+.0f°", cb.angleDeg),
                    accent = accent,
                    onValueChange = { v -> viewModel.updateCustomBone(cb.id, continuous = true) { it.copy(angleDeg = v) } },
                    onValueChangeFinished = viewModel::endEditBatch,
                )
            }
            cb != null && state.activeTool == PartToolMode.LAYER -> {
                InlineLayerSlider(
                    label = cb.name,
                    baseLayer = 0,
                    offsetValue = cb.layerOffset,
                    accent = accent,
                    onDec = { viewModel.shiftCustomBoneLayerWithChildren(cb.id, -1) },
                    onInc = { viewModel.shiftCustomBoneLayerWithChildren(cb.id, 1) },
                    onSlide = { target -> viewModel.setCustomBoneLayerOffsetWithChildren(cb.id, target, continuous = true) },
                    onSlideFinished = viewModel::endEditBatch,
                )
            }
            cb != null && state.activeTool == PartToolMode.PIVOT -> {
                InlineSlider(
                    value = cb.swayAmountDeg,
                    range = 0f..45f,
                    readout = String.format("Sway %.0f°", cb.swayAmountDeg),
                    accent = accent,
                    onValueChange = { v -> viewModel.updateCustomBone(cb.id, continuous = true) { it.copy(swayAmountDeg = v) } },
                    onValueChangeFinished = viewModel::endEditBatch,
                )
            }
            state.editMode == EditMode.BONE && state.activeTool == PartToolMode.SIZE -> {
                val bs = (state.activeViewRig.boneScales[state.selectedBoneId] ?: 1.0f)
                    .coerceIn(ViewRigData.MIN_BONE_SCALE, ViewRigData.MAX_BONE_SCALE)
                InlineSlider(
                    value = bs,
                    range = ViewRigData.MIN_BONE_SCALE..ViewRigData.MAX_BONE_SCALE,
                    readout = String.format("%.2fx", bs),
                    accent = accent,
                    onValueChange = viewModel::updateSelectedBoneScale,
                    onValueChangeFinished = viewModel::endEditBatch,
                )
            }
            state.editMode == EditMode.BONE && state.activeTool == PartToolMode.ROTATE -> {
                val br = state.activeViewRig.boneRotations[state.selectedBoneId] ?: 0f
                InlineSlider(
                    value = br,
                    range = -180f..180f,
                    readout = String.format("%+.0f°", br),
                    accent = accent,
                    onValueChange = viewModel::updateSelectedBoneRotation,
                    onValueChangeFinished = viewModel::endEditBatch,
                )
            }
            state.editMode == EditMode.PART_PNG && state.activeTool == PartToolMode.SIZE -> {
                InlineSlider(
                    value = state.selectedPart.scale,
                    range = 0.25f..3.0f,
                    readout = String.format("%.2fx", state.selectedPart.scale),
                    accent = accent,
                    onValueChange = { v -> viewModel.updateSelectedPart({ it.copy(scale = v) }, continuous = true) },
                    onValueChangeFinished = viewModel::endEditBatch,
                )
            }
            state.editMode == EditMode.PART_PNG && state.activeTool == PartToolMode.ROTATE -> {
                InlineSlider(
                    value = state.selectedPart.rotationDeg,
                    range = -180f..180f,
                    readout = String.format("%+.0f°", state.selectedPart.rotationDeg),
                    accent = accent,
                    onValueChange = { v -> viewModel.updateSelectedPart({ it.copy(rotationDeg = v) }, continuous = true) },
                    onValueChangeFinished = viewModel::endEditBatch,
                )
            }
            state.editMode == EditMode.BONE && state.activeTool == PartToolMode.LAYER -> {
                val bonePart = state.activeViewRig.parts.firstOrNull { it.slot.attachedBone == state.selectedBoneId }
                    ?: state.selectedPart
                InlineLayerSlider(
                    label = state.selectedBoneId.shortCode,
                    baseLayer = bonePart.slot.defaultLayer,
                    offsetValue = bonePart.layerOffset,
                    accent = accent,
                    onDec = { viewModel.shiftBoneLayerWithChildren(state.selectedBoneId, -1) },
                    onInc = { viewModel.shiftBoneLayerWithChildren(state.selectedBoneId, 1) },
                    onSlide = { target -> viewModel.setBoneLayerOffsetWithChildren(state.selectedBoneId, target, continuous = true) },
                    onSlideFinished = viewModel::endEditBatch,
                )
            }
            state.editMode == EditMode.PART_PNG && state.activeTool == PartToolMode.LAYER -> {
                InlineLayerSlider(
                    label = state.selectedPartSlot.displayName,
                    baseLayer = state.selectedPartSlot.defaultLayer,
                    offsetValue = state.selectedPart.layerOffset,
                    accent = accent,
                    onDec = { viewModel.shiftPartLayerWithChildren(state.selectedPartSlot, -1) },
                    onInc = { viewModel.shiftPartLayerWithChildren(state.selectedPartSlot, 1) },
                    onSlide = { target -> viewModel.setPartLayerOffsetWithChildren(state.selectedPartSlot, target, continuous = true) },
                    onSlideFinished = viewModel::endEditBatch,
                )
            }
            else -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.LinearScale, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(state.selectedBoneId.displayName, style = MaterialTheme.typography.labelMedium, color = StudioTextPrimary)
                }
            }
        }
    }
}

@Composable
private fun VehicleDockContent(
    state: StudioUiState,
    viewModel: StudioViewModel,
    onPickImage: (PendingImageTarget) -> Unit,
) {
    // Row 1: Spin toggle + Drive Speed slider
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconButton(onClick = viewModel::toggleWheelSpin, modifier = Modifier.testTag("vehicle_spin_toggle")) {
            Icon(
                imageVector = if (state.wheelSpinEnabled) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = if (state.wheelSpinEnabled) StatusEmerald else StudioTextSecondary,
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            InlineSlider(
                value = state.vehicleDriveSpeed,
                range = 0f..3f,
                readout = String.format("%.1fx", state.vehicleDriveSpeed),
                accent = BoneCyan,
                onValueChange = viewModel::setVehicleDriveSpeed,
            )
        }
    }

    // Row 2: Vehicle tabs + Wheel chips
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(VehicleTab.entries) { tab ->
            CompactPill(
                label = tab.label,
                checked = state.vehicleTab == tab,
                accent = BoneCyan,
                onClick = { viewModel.selectVehicleTab(tab) },
                testTag = "vehicle_tab_${tab.name.lowercase()}",
            )
        }
        if (state.vehicleTab == VehicleTab.WHEELS) {
            item {
                Surface(
                    onClick = viewModel::addWheel,
                    shape = RoundedCornerShape(10.dp),
                    color = PartAmber.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, PartAmber),
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add Wheel", tint = PartAmber, modifier = Modifier.size(16.dp))
                        Text("Wheel", style = MaterialTheme.typography.labelMedium, color = PartAmber)
                    }
                }
            }
            items(state.vehicleProject.wheels, key = { it.id }) { w ->
                CompactPill(
                    label = w.label,
                    checked = state.selectedWheel?.id == w.id,
                    accent = PartAmber,
                    onClick = { viewModel.selectWheel(w.id) },
                )
            }
        }
    }

    // Row 3: Contextual wheel/rotor size slider + green upload PNG button
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(modifier = Modifier.weight(1f)) {
            when (state.vehicleTab) {
                VehicleTab.ROTOR -> InlineSlider(
                    value = state.vehicleProject.rotorScale,
                    range = 0.2f..3.0f,
                    readout = String.format("R %.2fx", state.vehicleProject.rotorScale),
                    accent = BoneCyan,
                    onValueChange = { viewModel.updateRotor(scale = it) },
                    onValueChangeFinished = viewModel::endEditBatch,
                )
                VehicleTab.WHEELS -> {
                    val w = state.selectedWheel
                    if (w != null) {
                        InlineSlider(
                            value = w.radiusNorm,
                            range = 0.05f..0.6f,
                            readout = String.format("r %.2f", w.radiusNorm),
                            accent = PartAmber,
                            onValueChange = { r -> viewModel.updateWheel(w.id, continuous = true) { it.copy(radiusNorm = r) } },
                            onValueChangeFinished = viewModel::endEditBatch,
                        )
                    }
                }
                else -> Unit
            }
        }
        Surface(
            onClick = {
                val target = when (state.vehicleTab) {
                    VehicleTab.ROTOR -> PendingImageTarget.VEHICLE_ROTOR
                    VehicleTab.WHEELS -> {
                        val w = state.selectedWheel
                        if (w != null) {
                            viewModel.updateWheel(w.id) { it.copy(style = WheelStyle.CUSTOM_PNG) }
                        }
                        PendingImageTarget.VEHICLE_WHEEL
                    }
                    else -> PendingImageTarget.VEHICLE_BODY
                }
                onPickImage(target)
            },
            shape = RoundedCornerShape(12.dp),
            color = StatusEmerald,
            modifier = Modifier
                .size(48.dp)
                .testTag("upload_vehicle_png_button"),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.AddPhotoAlternate,
                    contentDescription = stringResource(R.string.action_upload_png),
                    tint = StudioObsidian,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
private fun CompactPill(
    label: String,
    checked: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String? = null,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (checked) accent.copy(alpha = 0.22f) else StudioSurfaceElevated,
        border = BorderStroke(1.dp, if (checked) accent else StudioOutline),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .let { if (testTag != null) it.testTag(testTag) else it },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (checked) accent else StudioTextSecondary,
                fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun InlineSlider(
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    readout: String,
    accent: Color,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = StudioSurfaceHigh,
            ),
            modifier = Modifier
                .weight(1f)
                .height(38.dp),
        )
        Text(
            text = readout,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun InlineLayerSlider(
    label: String,
    baseLayer: Int,
    offsetValue: Int,
    accent: Color,
    onDec: () -> Unit,
    onInc: () -> Unit,
    onSlide: (Int) -> Unit,
    onSlideFinished: () -> Unit,
) {
    val effectiveZ = baseLayer + offsetValue
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Z-Index · $label",
                style = MaterialTheme.typography.labelSmall,
                color = StudioTextSecondary,
                maxLines = 1,
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = accent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
            ) {
                Text(
                    text = String.format("Z %+d  (%+d)", effectiveZ, offsetValue),
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                        .testTag("layer_z_readout"),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            IconButton(
                onClick = onDec,
                modifier = Modifier.testTag("layer_z_dec"),
            ) {
                Text("−", style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.Bold)
            }
            Slider(
                value = offsetValue.toFloat().coerceIn(-25f, 25f),
                onValueChange = { raw -> onSlide(kotlin.math.round(raw).toInt().coerceIn(-25, 25)) },
                onValueChangeFinished = onSlideFinished,
                valueRange = -25f..25f,
                steps = 49,
                colors = SliderDefaults.colors(
                    thumbColor = accent,
                    activeTrackColor = accent,
                    inactiveTrackColor = StudioSurfaceHigh,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .testTag("layer_z_slider"),
            )
            IconButton(
                onClick = onInc,
                modifier = Modifier.testTag("layer_z_inc"),
            ) {
                Text("+", style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.Bold)
            }
        }
    }
}
