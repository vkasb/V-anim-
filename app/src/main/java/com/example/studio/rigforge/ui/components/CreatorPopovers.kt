package com.example.studio.rigforge.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.studio.rigforge.draw.ColorHexUtil
import com.example.studio.rigforge.draw.ColorTargetMode
import com.example.studio.rigforge.draw.FillTexture
import com.example.studio.rigforge.draw.HexColorPickerPanel
import com.example.studio.rigforge.model.StudioCategory
import com.example.studio.rigforge.ui.StudioUiState
import com.example.studio.rigforge.ui.StudioViewModel
import com.example.studio.rigforge.ui.theme.BoneCyan
import com.example.studio.rigforge.ui.theme.PartAmber
import com.example.studio.rigforge.ui.theme.StatusCoral
import com.example.studio.rigforge.ui.theme.StatusEmerald
import com.example.studio.rigforge.ui.theme.StatusViolet
import com.example.studio.rigforge.ui.theme.StudioObsidian
import com.example.studio.rigforge.ui.theme.StudioOutline
import com.example.studio.rigforge.ui.theme.StudioSurface
import com.example.studio.rigforge.ui.theme.StudioSurfaceElevated
import com.example.studio.rigforge.ui.theme.StudioTextPrimary
import com.example.studio.rigforge.ui.theme.StudioTextSecondary
import com.example.studio.rigforge.wardrobe.WardrobeCategory
import com.example.studio.rigforge.wardrobe.WardrobePreset
import com.example.studio.rigforge.wardrobe.WardrobePresetCatalog

/**
 * 1-Click Fixed Auto-Layered Wardrobe Popover Dialog.
 * Includes Torso clothes, Indian traditional wear (Dhoti-Kurta, Suit-Salwar, Saree),
 * Caps/Pagdi/Hair, Shoes/Chappal/Tamad/Payal, and Jewelry — all editable with
 * Fill Color, Outline Color, Outline Width, Size, and Solid/Spray/Scratched textures.
 */
@Composable
fun WardrobePopoverDialog(
    onApplyPreset: (WardrobePreset, Int, Int, Float, FillTexture, Float) -> Unit,
    onDismiss: () -> Unit,
) {
    var activeCategory by remember { mutableStateOf(WardrobeCategory.TORSO) }
    var fillArgb by remember { mutableIntStateOf(0xFFF59E0B.toInt()) }
    var outlineArgb by remember { mutableIntStateOf(0xFF111827.toInt()) }
    var outlineWidthPx by remember { mutableFloatStateOf(8f) }
    var fillTexture by remember { mutableStateOf(FillTexture.SOLID) }
    var sizeScale by remember { mutableFloatStateOf(1.0f) }
    var showColorWheel by remember { mutableStateOf(false) }
    var colorTarget by remember { mutableStateOf(ColorTargetMode.FILL) }
    val recentColors = remember { mutableStateListOf(0xFFF59E0B.toInt(), 0xFF3B82F6.toInt(), 0xFFDC2626.toInt(), 0xFFFFFFFF.toInt(), 0xFF111827.toInt()) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = StudioSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, StudioOutline),
            modifier = Modifier.fillMaxWidth().heightIn(max = 620.dp),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("1-Click Wardrobe & Accessories", color = StudioTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close wardrobe", tint = StudioTextSecondary)
                    }
                }

                // Category tabs
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                ) {
                    WardrobeCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = activeCategory == cat,
                            onClick = { activeCategory = cat },
                            label = { Text(cat.label, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PartAmber,
                                selectedLabelColor = StudioObsidian,
                            ),
                            modifier = Modifier.testTag("wardrobe_cat_${cat.name.lowercase()}"),
                        )
                    }
                }

                // Color / Fill / Outline / Texture quick strip
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(ColorHexUtil.argbToComposeColor(fillArgb))
                            .border(3.dp, ColorHexUtil.argbToComposeColor(outlineArgb), CircleShape)
                            .clickable { showColorWheel = !showColorWheel }
                            .testTag("wardrobe_color_button"),
                    )
                    FillTexture.entries.forEach { tex ->
                        FilterChip(
                            selected = fillTexture == tex,
                            onClick = { fillTexture = tex },
                            label = { Text(tex.label, fontSize = 10.sp) },
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Size", color = StudioTextSecondary, fontSize = 10.sp, modifier = Modifier.width(34.dp))
                    Slider(
                        value = sizeScale,
                        onValueChange = { sizeScale = it },
                        valueRange = 0.6f..1.5f,
                        modifier = Modifier.weight(1f).height(30.dp),
                    )
                    Text("${String.format("%.1f", sizeScale)}x", color = StudioTextPrimary, fontSize = 10.sp, modifier = Modifier.width(34.dp))
                }

                if (showColorWheel) {
                    Column(modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp).verticalScroll(rememberScrollState())) {
                        HexColorPickerPanel(
                            selectedArgb = if (colorTarget == ColorTargetMode.FILL) fillArgb else outlineArgb,
                            recentColors = recentColors,
                            onColorSelected = { argb ->
                                if (colorTarget == ColorTargetMode.FILL) fillArgb = argb else outlineArgb = argb
                                if (recentColors.firstOrNull() != argb) {
                                    recentColors.remove(argb)
                                    recentColors.add(0, argb)
                                }
                            },
                            showFillOutlineTabs = true,
                            activeTargetMode = colorTarget,
                            onTargetModeChange = { colorTarget = it },
                            fillArgb = fillArgb,
                            outlineArgb = outlineArgb,
                            outlineWidthPx = outlineWidthPx,
                            onOutlineWidthChange = { outlineWidthPx = it },
                            onApplyDismiss = { showColorWheel = false },
                        )
                    }
                }

                val presets = remember(activeCategory) { WardrobePresetCatalog.byCategory(activeCategory) }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth().height(250.dp),
                ) {
                    items(presets, key = { it.id }) { preset ->
                        val preview = remember(preset.id, fillArgb, outlineArgb, fillTexture, outlineWidthPx) {
                            WardrobePresetCatalog.renderPresetBitmap(
                                preset = preset,
                                fillArgb = fillArgb,
                                outlineArgb = outlineArgb,
                                outlineWidthPx = outlineWidthPx,
                                fillTexture = fillTexture,
                                sizePx = 128,
                            ).asImageBitmap()
                        }
                        Surface(
                            onClick = {
                                onApplyPreset(
                                    preset,
                                    fillArgb,
                                    outlineArgb,
                                    outlineWidthPx,
                                    fillTexture,
                                    preset.defaultScale * sizeScale,
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = StudioSurfaceElevated,
                            border = BorderStroke(1.dp, StudioOutline),
                            modifier = Modifier.testTag("wardrobe_item_${preset.id}"),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(6.dp),
                            ) {
                                Image(bitmap = preview, contentDescription = preset.label, modifier = Modifier.size(52.dp))
                                Text(
                                    text = preset.label,
                                    color = StudioTextPrimary,
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Layer Management Popover with Hide/Unhide, Duplicate, Delete, Up/Down reorder,
 * Cut/Copy/Paste, and 1-Click Auto-Rig button.
 */
@Composable
fun LayerManagerPopoverDialog(
    state: StudioUiState,
    viewModel: StudioViewModel,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = StudioSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, StudioOutline),
            modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Layers & Auto-Rig", color = StudioTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close layers", tint = StudioTextSecondary)
                    }
                }

                // 1-Click Auto-Rig + Clipboard actions
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = { viewModel.autoRigAllLayers() },
                        colors = ButtonDefaults.buttonColors(containerColor = StatusEmerald, contentColor = StudioObsidian),
                        modifier = Modifier.weight(1f).height(44.dp).testTag("btn_auto_rig_layers"),
                    ) {
                        Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Auto-Rig", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = viewModel::cutSelectedLayerToClipboard,
                        modifier = Modifier.height(44.dp).testTag("btn_layer_cut"),
                    ) {
                        Icon(Icons.Default.ContentCut, contentDescription = "Cut layer", modifier = Modifier.size(15.dp))
                    }
                    OutlinedButton(
                        onClick = viewModel::copySelectedLayerToClipboard,
                        modifier = Modifier.height(44.dp).testTag("btn_layer_copy"),
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy layer", modifier = Modifier.size(15.dp))
                    }
                    OutlinedButton(
                        onClick = viewModel::pasteLayerFromClipboard,
                        modifier = Modifier.height(44.dp).testTag("btn_layer_paste"),
                    ) {
                        Icon(Icons.Default.ContentPaste, contentDescription = "Paste layer", modifier = Modifier.size(15.dp))
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth().height(340.dp),
                ) {
                    // Custom / Wardrobe / Accessory Layers
                    items(state.activeViewRig.customBones.reversed(), key = { it.id }) { cb ->
                        val selected = state.selectedCustomBoneId == cb.id
                        Surface(
                            onClick = { viewModel.selectCustomBone(cb.id) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) StatusViolet.copy(alpha = 0.2f) else StudioSurfaceElevated,
                            border = BorderStroke(1.dp, if (selected) StatusViolet else StudioOutline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cb.name, color = StudioTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                    Text("${cb.parentBone.displayName} · Z${cb.layerOffset}", color = StudioTextSecondary, fontSize = 9.sp)
                                }
                                IconButton(onClick = { viewModel.toggleCustomBoneVisibility(cb.id) }) {
                                    Icon(
                                        if (cb.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle layer visibility",
                                        tint = if (cb.visible) BoneCyan else StudioTextSecondary,
                                    )
                                }
                                IconButton(onClick = { viewModel.moveCustomBoneOrder(cb.id, moveUp = true) }) {
                                    Icon(Icons.Default.ArrowUpward, contentDescription = "Move layer up", tint = StudioTextPrimary)
                                }
                                IconButton(onClick = { viewModel.moveCustomBoneOrder(cb.id, moveUp = false) }) {
                                    Icon(Icons.Default.ArrowDownward, contentDescription = "Move layer down", tint = StudioTextPrimary)
                                }
                                IconButton(onClick = { viewModel.duplicateCustomBone(cb.id) }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate layer", tint = PartAmber)
                                }
                                IconButton(onClick = { viewModel.deleteCustomBone(cb.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete layer", tint = StatusCoral)
                                }
                            }
                        }
                    }

                    // Standard Body Part Layers
                    val visibleParts = state.activeViewRig.parts.filter { it.visible || it.localAssetId != null }
                    items(visibleParts, key = { it.slot.name }) { part ->
                        val selected = state.selectedCustomBoneId == null && state.selectedPartSlot == part.slot
                        Surface(
                            onClick = { viewModel.selectPart(part.slot) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) BoneCyan.copy(alpha = 0.18f) else StudioSurfaceElevated,
                            border = BorderStroke(1.dp, if (selected) BoneCyan else StudioOutline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(part.slot.displayName, color = StudioTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    Text("Bone: ${part.slot.attachedBone.shortCode} · Z${part.slot.defaultLayer + part.layerOffset}", color = StudioTextSecondary, fontSize = 9.sp)
                                }
                                IconButton(onClick = { viewModel.togglePartVisibility(part.slot) }) {
                                    Icon(
                                        if (part.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle part visibility",
                                        tint = if (part.visible) BoneCyan else StudioTextSecondary,
                                    )
                                }
                                IconButton(onClick = { viewModel.shiftPartLayerWithChildren(part.slot, 1) }) {
                                    Icon(Icons.Default.ArrowUpward, contentDescription = "Bring forward", tint = StudioTextPrimary)
                                }
                                IconButton(onClick = { viewModel.shiftPartLayerWithChildren(part.slot, -1) }) {
                                    Icon(Icons.Default.ArrowDownward, contentDescription = "Send backward", tint = StudioTextPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * + New Character creation dialog with name input and category picker.
 */
@Composable
fun NewCharacterNameDialog(
    initialCategory: StudioCategory = StudioCategory.HUMAN,
    onCreate: (String, StudioCategory) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(if (initialCategory.isCharacter) initialCategory else StudioCategory.HUMAN) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurfaceElevated,
        title = { Text("New Character", color = BoneCyan, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Character Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("new_character_name_input"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(StudioCategory.HUMAN, StudioCategory.ANIMAL, StudioCategory.BIRD).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BoneCyan,
                                selectedLabelColor = StudioObsidian,
                            ),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name.trim().ifEmpty { "My ${category.label}" }, category) },
                colors = ButtonDefaults.buttonColors(containerColor = StatusEmerald, contentColor = StudioObsidian),
                modifier = Modifier.testTag("confirm_new_character_button"),
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = StudioTextSecondary)
            }
        },
    )
}
