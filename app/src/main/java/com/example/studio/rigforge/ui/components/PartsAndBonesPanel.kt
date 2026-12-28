package com.example.studio.rigforge.ui.components
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.studio.rigforge.model.BoneId
import com.example.studio.rigforge.model.CustomBoneConfig
import com.example.studio.rigforge.model.PartConfig
import com.example.studio.rigforge.model.PartGroup
import com.example.studio.rigforge.model.PartSlot
import com.example.studio.rigforge.model.SmartOverlap
import com.example.studio.rigforge.model.ViewRigData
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

@Composable
fun PartsPanel(
    viewRig: ViewRigData,
    selectedPartSlot: PartSlot,
    onSelectPart: (PartSlot) -> Unit,
    onToggleVisibility: (PartSlot) -> Unit,
    onSwitchLimbMode: (PartGroup, Boolean) -> Unit,
    onUploadPngForSlot: (PartSlot) -> Unit,
    headIncludesEyes: Boolean = false,
    onToggleHeadIncludesEyes: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        PartGroup.entries.forEach { group ->
            val groupSlots = PartSlot.entries.filter { it.group == group }
            val hasLimbModeSwitch = group in setOf(PartGroup.ARM_L, PartGroup.ARM_R, PartGroup.LEG_L, PartGroup.LEG_R)
            val isFullMode = hasLimbModeSwitch && SmartOverlap.isFullMode(viewRig.parts, group)

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StudioSurfaceElevated,
                border = BorderStroke(1.dp, StudioOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = group.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = BoneCyan,
                            fontWeight = FontWeight.Bold,
                        )
                        if (hasLimbModeSwitch) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StudioTogglePill(
                                    label = "Full",
                                    checked = isFullMode,
                                    accent = PartAmber,
                                    onToggle = { onSwitchLimbMode(group, true) },
                                    testTag = "limb_full_${group.name.lowercase()}",
                                )
                                StudioTogglePill(
                                    label = "Split",
                                    checked = !isFullMode,
                                    accent = BoneCyan,
                                    onToggle = { onSwitchLimbMode(group, false) },
                                    testTag = "limb_split_${group.name.lowercase()}",
                                )
                            }
                        }
                    }

                    groupSlots.forEach { slot ->
                        val config = viewRig.getPart(slot)
                        PartSlotRow(
                            part = config,
                            isSelected = slot == selectedPartSlot,
                            onSelect = { onSelectPart(slot) },
                            onToggleVisible = { onToggleVisibility(slot) },
                            onUpload = { onUploadPngForSlot(slot) },
                        )
                    }
                    if (group == PartGroup.CORE) {
                        val hasHeadPng = viewRig.getPart(PartSlot.HEAD).localAssetId != null
                        if (hasHeadPng || headIncludesEyes) {
                            FaceHasEyesToggleRow(
                                checked = headIncludesEyes,
                                onToggle = onToggleHeadIncludesEyes,
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun PartSlotRow(
    part: PartConfig,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onToggleVisible: () -> Unit,
    onUpload: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) PartAmber.copy(alpha = 0.14f) else StudioSurface,
        border = BorderStroke(1.dp, if (isSelected) PartAmber else StudioOutline.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .testTag("part_slot_${part.slot.lowerName}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = part.slot.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (part.visible) StudioTextPrimary else StudioTextMuted,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (part.localAssetId != null) "PNG attached" else if (part.visible) "Vector fallback" else "Hidden",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (part.localAssetId != null) StatusEmerald else StudioTextMuted,
                )
            }
            IconButton(onClick = onUpload) {
                Icon(
                    imageVector = Icons.Filled.AddPhotoAlternate,
                    contentDescription = stringResource(R.string.action_upload_png),
                    tint = if (part.localAssetId != null) StatusEmerald else PartAmber,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(onClick = onToggleVisible) {
                Icon(
                    imageVector = if (part.visible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                    contentDescription = stringResource(R.string.cd_toggle_visibility),
                    tint = if (part.visible) BoneCyan else StudioTextMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
fun FaceHasEyesToggleRow(
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = { onToggle(!checked) },
        shape = RoundedCornerShape(10.dp),
        color = PartAmber.copy(alpha = if (checked) 0.18f else 0.10f),
        border = BorderStroke(1.dp, PartAmber.copy(alpha = if (checked) 0.9f else 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("face_has_eyes_toggle"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = if (checked) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                contentDescription = null,
                tint = PartAmber,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "Face already has eyes — hide separate EYES slot",
                style = MaterialTheme.typography.labelSmall,
                color = StudioTextPrimary,
                fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = if (checked) "ON" else "OFF",
                style = MaterialTheme.typography.labelSmall,
                color = if (checked) StatusEmerald else StudioTextMuted,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun ExtraBonesPanel(
    customBones: List<CustomBoneConfig>,
    selectedCustomBoneId: String?,
    onSelectCustomBone: (String?) -> Unit,
    onAddBone: (name: String, parent: BoneId) -> Unit,
    onDeleteBone: (String) -> Unit,
    onUpdateSelected: ((CustomBoneConfig) -> CustomBoneConfig) -> Unit,
    onUploadSelectedPng: () -> Unit,
    onClearSelectedPng: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Extra Bones", style = MaterialTheme.typography.titleSmall, color = StudioTextPrimary)
            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = StatusViolet, contentColor = StudioObsidian),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("add_extra_bone_button"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.action_add_bone))
            }
        }

        if (customBones.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StudioSurfaceElevated,
                border = BorderStroke(1.dp, StudioOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "No extra bones",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StudioTextSecondary,
                    modifier = Modifier.padding(16.dp),
                )
            }
        } else {
            customBones.forEach { cb ->
                val isSelected = cb.id == selectedCustomBoneId
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) StatusViolet.copy(alpha = 0.16f) else StudioSurfaceElevated,
                    border = BorderStroke(1.dp, if (isSelected) StatusViolet else StudioOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectCustomBone(cb.id) },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cb.name, style = MaterialTheme.typography.bodyMedium, color = StudioTextPrimary, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Parent: ${cb.parentBone.shortCode} · Sway: ${cb.swayAmountDeg.toInt()}° · Layer ${cb.layerOffset}",
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioTextSecondary,
                            )
                        }
                        IconButton(onClick = { onDeleteBone(cb.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.cd_delete_bone), tint = StatusCoral, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            val selected = customBones.firstOrNull { it.id == selectedCustomBoneId }
            if (selected != null) {
                CustomBoneInspectorBody(
                    cb = selected,
                    onUpdate = onUpdateSelected,
                    onUploadPng = onUploadSelectedPng,
                    onClearPng = onClearSelectedPng,
                    onDelete = { onDeleteBone(selected.id) },
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    if (showAddDialog) {
        var boneName by remember { mutableStateOf("Tail") }
        var parentBone by remember { mutableStateOf(BoneId.TORSO) }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = StudioSurfaceElevated,
            title = { Text("Add Extra Bone", color = StudioTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = boneName,
                        onValueChange = { boneName = it },
                        label = { Text("Bone Name (e.g. Tail, Braid)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_bone_name_input"),
                    )
                    Text("Parent Bone", style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(BoneId.entries) { b ->
                            StudioTogglePill(
                                label = b.shortCode,
                                checked = parentBone == b,
                                accent = StatusViolet,
                                onToggle = { parentBone = b },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddBone(boneName, parentBone)
                        showAddDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusViolet, contentColor = StudioObsidian),
                    modifier = Modifier.testTag("confirm_add_bone_button"),
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel", color = StudioTextSecondary) }
            },
        )
    }
}
