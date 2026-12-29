package com.example.studio.rigforge.ui.components
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.studio.rigforge.model.BoneId
import com.example.studio.rigforge.model.CustomBoneConfig
import com.example.studio.rigforge.model.EditMode
import com.example.studio.rigforge.model.PartConfig
import com.example.studio.rigforge.model.ViewRigData
import com.example.studio.rigforge.ui.theme.BoneCyan
import com.example.studio.rigforge.ui.theme.PartAmber
import com.example.studio.rigforge.ui.theme.StatusCoral
import com.example.studio.rigforge.ui.theme.StatusViolet
import com.example.studio.rigforge.ui.theme.StudioObsidian
import com.example.studio.rigforge.ui.theme.StudioOutline
import com.example.studio.rigforge.ui.theme.StudioSurfaceElevated
import com.example.studio.rigforge.ui.theme.StudioTextPrimary
import com.example.studio.rigforge.ui.theme.StudioTextSecondary

@Composable
fun RigInspectorPanel(
    viewRig: ViewRigData,
    editMode: EditMode,
    selectedPart: PartConfig,
    selectedBoneId: BoneId,
    selectedCustomBone: CustomBoneConfig?,
    fineNudgeMultiplier: Int,
    onSetEditMode: (EditMode) -> Unit,
    onSelectBone: (BoneId) -> Unit,
    onCycleMultiplier: () -> Unit,
    onNudge: (dx: Int, dy: Int) -> Unit,
    onReset: () -> Unit,
    onUploadPartPng: () -> Unit,
    onClearPartPng: () -> Unit,
    onUpdatePart: ((PartConfig) -> PartConfig) -> Unit,
    onUpdateBoneOffset: (Float, Float) -> Unit,
    onUpdateBoneScale: (Float) -> Unit,
    onUpdateBoneRotation: (Float) -> Unit,
    onUpdateCustomBone: ((CustomBoneConfig) -> CustomBoneConfig) -> Unit,
    onUploadCustomBonePng: () -> Unit,
    onClearCustomBonePng: () -> Unit,
    onDeleteCustomBone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (selectedCustomBone != null) {
            ArrowNudgeRow(
                targetLabel = "Extra: ${selectedCustomBone.name}",
                accent = StatusViolet,
                multiplier = fineNudgeMultiplier,
                onCycleMultiplier = onCycleMultiplier,
                onNudge = onNudge,
                onReset = onReset,
            )
            CustomBoneInspectorBody(
                cb = selectedCustomBone,
                onUpdate = onUpdateCustomBone,
                onUploadPng = onUploadCustomBonePng,
                onClearPng = onClearCustomBonePng,
                onDelete = onDeleteCustomBone,
            )
            return@Column
        }

        // Separate Part PNG vs Bone mode switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StudioTogglePill(
                label = stringResource(R.string.mode_part_png),
                checked = editMode == EditMode.PART_PNG,
                accent = PartAmber,
                onToggle = { onSetEditMode(EditMode.PART_PNG) },
                testTag = "mode_part_png_button",
                modifier = Modifier.weight(1f),
            )
            StudioTogglePill(
                label = stringResource(R.string.mode_bone),
                checked = editMode == EditMode.BONE,
                accent = BoneCyan,
                onToggle = { onSetEditMode(EditMode.BONE) },
                testTag = "mode_bone_button",
                modifier = Modifier.weight(1f),
            )
        }

        val targetLabel = if (editMode == EditMode.PART_PNG) selectedPart.slot.displayName else selectedBoneId.displayName
        val accent = if (editMode == EditMode.PART_PNG) PartAmber else BoneCyan
        ArrowNudgeRow(
            targetLabel = targetLabel,
            accent = accent,
            multiplier = fineNudgeMultiplier,
            onCycleMultiplier = onCycleMultiplier,
            onNudge = onNudge,
            onReset = onReset,
        )

        if (editMode == EditMode.PART_PNG) {
            PartPngInspectorBody(
                part = selectedPart,
                onUploadPng = onUploadPartPng,
                onClearPng = onClearPartPng,
                onUpdatePart = onUpdatePart,
            )
        } else {
            BoneInspectorBody(
                viewRig = viewRig,
                selectedBone = selectedBoneId,
                onSelectBone = onSelectBone,
                onUpdateOffset = onUpdateBoneOffset,
                onUpdateScale = onUpdateBoneScale,
                onUpdateRotation = onUpdateBoneRotation,
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun PartPngInspectorBody(
    part: PartConfig,
    onUploadPng: () -> Unit,
    onClearPng: () -> Unit,
    onUpdatePart: ((PartConfig) -> PartConfig) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Button(
            onClick = onUploadPng,
            colors = ButtonDefaults.buttonColors(containerColor = PartAmber, contentColor = StudioObsidian),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("upload_part_png_button"),
        ) {
            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (part.localAssetId != null) stringResource(R.string.action_replace_png) else stringResource(R.string.action_upload_png),
                style = MaterialTheme.typography.labelLarge,
            )
        }
        if (part.localAssetId != null) {
            OutlinedButton(
                onClick = onClearPng,
                border = BorderStroke(1.dp, StatusCoral.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("clear_part_png_button"),
            ) {
                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_clear_png), tint = StatusCoral, modifier = Modifier.size(18.dp))
            }
        }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        StudioTogglePill(
            label = stringResource(R.string.label_visible),
            checked = part.visible,
            accent = PartAmber,
            onToggle = { onUpdatePart { it.copy(visible = !it.visible) } },
            testTag = "part_visible_toggle",
            modifier = Modifier.weight(1f),
        )
        StudioTogglePill(
            label = stringResource(R.string.label_flip_h),
            checked = part.flipH,
            accent = PartAmber,
            onToggle = { onUpdatePart { it.copy(flipH = !it.flipH) } },
            testTag = "part_flip_toggle",
            modifier = Modifier.weight(1f),
        )
        StudioTogglePill(
            label = stringResource(R.string.label_vector_fallback),
            checked = part.useVectorFallback,
            accent = BoneCyan,
            onToggle = { onUpdatePart { it.copy(useVectorFallback = !it.useVectorFallback) } },
            testTag = "part_vector_toggle",
            modifier = Modifier.weight(1f),
        )
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = StudioSurfaceElevated,
        border = BorderStroke(1.dp, StudioOutline),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            StudioSliderRow(
                label = stringResource(R.string.label_scale),
                value = part.scale,
                valueRange = 0.25f..3.0f,
                formattedValue = String.format("%.2fx", part.scale),
                accent = PartAmber,
                onValueChange = { v -> onUpdatePart { it.copy(scale = v) } },
                testTag = "part_scale_slider",
            )
            StudioSliderRow(
                label = stringResource(R.string.label_rotation),
                value = part.rotationDeg,
                valueRange = -180f..180f,
                formattedValue = String.format("%.0f°", part.rotationDeg),
                accent = PartAmber,
                onValueChange = { v -> onUpdatePart { it.copy(rotationDeg = v) } },
            )
            StudioSliderRow(
                label = stringResource(R.string.label_offset_x),
                value = part.offsetXNorm,
                valueRange = -0.6f..0.6f,
                formattedValue = String.format("%+.3f", part.offsetXNorm),
                accent = PartAmber,
                onValueChange = { v -> onUpdatePart { it.copy(offsetXNorm = v) } },
            )
            StudioSliderRow(
                label = stringResource(R.string.label_offset_y),
                value = part.offsetYNorm,
                valueRange = -0.6f..0.6f,
                formattedValue = String.format("%+.3f", part.offsetYNorm),
                accent = PartAmber,
                onValueChange = { v -> onUpdatePart { it.copy(offsetYNorm = v) } },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    StudioSliderRow(
                        label = stringResource(R.string.label_pivot_x),
                        value = part.pivotX,
                        valueRange = 0f..1f,
                        formattedValue = String.format("%.2f", part.pivotX),
                        accent = PartAmber,
                        onValueChange = { v -> onUpdatePart { it.copy(pivotX = v) } },
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    StudioSliderRow(
                        label = stringResource(R.string.label_pivot_y),
                        value = part.pivotY,
                        valueRange = 0f..1f,
                        formattedValue = String.format("%.2f", part.pivotY),
                        accent = PartAmber,
                        onValueChange = { v -> onUpdatePart { it.copy(pivotY = v) } },
                    )
                }
            }
            // Layer Offset row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Layers, contentDescription = null, tint = StudioTextSecondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.label_layer),
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioTextSecondary,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onUpdatePart { it.copy(layerOffset = (it.layerOffset - 1).coerceAtLeast(-25)) } }) {
                        Text("-", style = MaterialTheme.typography.titleMedium, color = PartAmber, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = String.format("%+d", part.layerOffset),
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioTextPrimary,
                    )
                    IconButton(onClick = { onUpdatePart { it.copy(layerOffset = (it.layerOffset + 1).coerceAtMost(25)) } }) {
                        Text("+", style = MaterialTheme.typography.titleMedium, color = PartAmber, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun BoneInspectorBody(
    viewRig: ViewRigData,
    selectedBone: BoneId,
    onSelectBone: (BoneId) -> Unit,
    onUpdateOffset: (Float, Float) -> Unit,
    onUpdateScale: (Float) -> Unit,
    onUpdateRotation: (Float) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(BoneId.entries) { bone ->
            StudioTogglePill(
                label = bone.shortCode,
                checked = bone == selectedBone,
                accent = BoneCyan,
                onToggle = { onSelectBone(bone) },
                testTag = "bone_chip_${bone.name.lowercase()}",
            )
        }
    }

    val bx = viewRig.boneXOffsets[selectedBone] ?: 0f
    val by = viewRig.boneYOffsets[selectedBone] ?: 0f
    val bs = (viewRig.boneScales[selectedBone] ?: 1.0f).coerceIn(ViewRigData.MIN_BONE_SCALE, ViewRigData.MAX_BONE_SCALE)
    val br = viewRig.boneRotations[selectedBone] ?: 0f

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = StudioSurfaceElevated,
        border = BorderStroke(1.dp, StudioOutline),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            StudioSliderRow(
                label = "Bone Length / Scale (0.35–3.0)",
                value = bs,
                valueRange = ViewRigData.MIN_BONE_SCALE..ViewRigData.MAX_BONE_SCALE,
                formattedValue = String.format("%.2fx", bs),
                accent = BoneCyan,
                onValueChange = onUpdateScale,
                testTag = "bone_scale_slider",
            )
            StudioSliderRow(
                label = "Bone Rotation",
                value = br,
                valueRange = -180f..180f,
                formattedValue = String.format("%+.0f°", br),
                accent = BoneCyan,
                onValueChange = onUpdateRotation,
                testTag = "bone_rotation_slider",
            )
            StudioSliderRow(
                label = "Local X Offset",
                value = bx,
                valueRange = -0.5f..0.5f,
                formattedValue = String.format("%+.3f", bx),
                accent = BoneCyan,
                onValueChange = { onUpdateOffset(it, by) },
            )
            StudioSliderRow(
                label = "Local Y Offset",
                value = by,
                valueRange = -0.5f..0.5f,
                formattedValue = String.format("%+.3f", by),
                accent = BoneCyan,
                onValueChange = { onUpdateOffset(bx, it) },
            )
        }
    }
}

@Composable
fun CustomBoneInspectorBody(
    cb: CustomBoneConfig,
    onUpdate: ((CustomBoneConfig) -> CustomBoneConfig) -> Unit,
    onUploadPng: () -> Unit,
    onClearPng: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Button(
            onClick = onUploadPng,
            colors = ButtonDefaults.buttonColors(containerColor = StatusViolet, contentColor = StudioObsidian),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (cb.localAssetId != null) "Replace PNG" else "Attach PNG", style = MaterialTheme.typography.labelLarge)
        }
        if (cb.localAssetId != null) {
            OutlinedButton(onClick = onClearPng, shape = RoundedCornerShape(10.dp)) {
                Text("Clear", color = StudioTextSecondary)
            }
        }
        IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_custom_bone_button")) {
            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.cd_delete_bone), tint = StatusCoral)
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        StudioTogglePill(
            label = "Visible",
            checked = cb.visible,
            accent = StatusViolet,
            onToggle = { onUpdate { it.copy(visible = !it.visible) } },
            modifier = Modifier.weight(1f),
        )
        StudioTogglePill(
            label = "Flip H",
            checked = cb.flipH,
            accent = StatusViolet,
            onToggle = { onUpdate { it.copy(flipH = !it.flipH) } },
            modifier = Modifier.weight(1f),
        )
    }

    Text("Parent: ${cb.parentBone.displayName}", style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(BoneId.entries) { bone ->
            StudioTogglePill(
                label = bone.shortCode,
                checked = cb.parentBone == bone,
                accent = StatusViolet,
                onToggle = { onUpdate { it.copy(parentBone = bone) } },
            )
        }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = StudioSurfaceElevated,
        border = BorderStroke(1.dp, StudioOutline),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            StudioSliderRow("Length", cb.lengthNorm, 0.04f..0.6f, String.format("%.2f", cb.lengthNorm), StatusViolet, { v -> onUpdate { it.copy(lengthNorm = v) } })
            StudioSliderRow("Scale", cb.scale, 0.3f..3.0f, String.format("%.2fx", cb.scale), StatusViolet, { v -> onUpdate { it.copy(scale = v) } })
            StudioSliderRow("Angle", cb.angleDeg, -180f..180f, String.format("%+.0f°", cb.angleDeg), StatusViolet, { v -> onUpdate { it.copy(angleDeg = v) } })
            StudioSliderRow("Sway Amount", cb.swayAmountDeg, 0f..45f, String.format("%.0f°", cb.swayAmountDeg), StatusViolet, { v -> onUpdate { it.copy(swayAmountDeg = v) } })
            StudioSliderRow("Sway Speed", cb.swaySpeed, 0.1f..4.0f, String.format("%.1fx", cb.swaySpeed), StatusViolet, { v -> onUpdate { it.copy(swaySpeed = v) } })
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    StudioSliderRow("Pivot X", cb.pivotX, 0f..1f, String.format("%.2f", cb.pivotX), StatusViolet, { v -> onUpdate { it.copy(pivotX = v) } })
                }
                Column(modifier = Modifier.weight(1f)) {
                    StudioSliderRow("Pivot Y", cb.pivotY, 0f..1f, String.format("%.2f", cb.pivotY), StatusViolet, { v -> onUpdate { it.copy(pivotY = v) } })
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Z-Index Offset", style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
                Text(
                    String.format("Z %+d", cb.layerOffset),
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusViolet,
                    fontWeight = FontWeight.Bold,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { onUpdate { it.copy(layerOffset = (it.layerOffset - 1).coerceAtLeast(-25)) } }) {
                    Text("−", color = StatusViolet, fontWeight = FontWeight.Bold)
                }
                androidx.compose.material3.Slider(
                    value = cb.layerOffset.toFloat().coerceIn(-25f, 25f),
                    onValueChange = { raw -> onUpdate { it.copy(layerOffset = kotlin.math.round(raw).toInt().coerceIn(-25, 25)) } },
                    valueRange = -25f..25f,
                    steps = 49,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { onUpdate { it.copy(layerOffset = (it.layerOffset + 1).coerceAtMost(25)) } }) {
                    Text("+", color = StatusViolet, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
