package com.example.studio.rigforge.draw

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studio.rigforge.ui.theme.BoneCyan
import com.example.studio.rigforge.ui.theme.StudioObsidian
import com.example.studio.rigforge.ui.theme.StudioOutline
import com.example.studio.rigforge.ui.theme.StudioSurface
import com.example.studio.rigforge.ui.theme.StudioSurfaceElevated
import com.example.studio.rigforge.ui.theme.StudioTextPrimary
import com.example.studio.rigforge.ui.theme.StudioTextSecondary

private val StudioAccent get() = BoneCyan
private val StudioBg get() = StudioObsidian
private val StudioBorder get() = StudioOutline
private val StudioPanel get() = StudioSurface
private val StudioPanelHigh get() = StudioSurfaceElevated

/**
 * Full-screen 50/50 layer Drawing Studio for any Character Creator body-part or custom bone.
 * Top ~52%: clean checkerboard canvas with live preview.
 * Bottom ~48%: smooth scrollable drawing tools, image import, size/opacity, and full HEX color picker.
 */
@Composable
fun DrawStudioSheet(
    layerName: String,
    initialBitmap: Bitmap?,
    onSave: (Bitmap) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var baseBitmap by remember(initialBitmap) { mutableStateOf(initialBitmap) }
    val actions = remember { mutableStateListOf<DrawAction>() }
    val redoStack = remember { mutableStateListOf<DrawAction>() }

    var activeTool by remember { mutableStateOf(DrawTool.BRUSH) }
    var brushSizePx by remember { mutableFloatStateOf(14f) }
    var brushOpacity by remember { mutableFloatStateOf(1f) }
    var selectedArgb by remember { mutableIntStateOf(0xFF111827.toInt()) }
    var fillShapes by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(true) }
    val recentColors = remember { mutableStateListOf(0xFF111827.toInt(), 0xFFE2AB83.toInt(), 0xFF3B82F6.toInt(), 0xFFEF4444.toInt()) }

    var livePoints by remember { mutableStateOf<List<DrawPoint>>(emptyList()) }
    var shapeStart by remember { mutableStateOf<DrawPoint?>(null) }
    var shapeEnd by remember { mutableStateOf<DrawPoint?>(null) }
    var renderVersion by remember { mutableIntStateOf(0) }

    val committedBitmap = remember(baseBitmap, renderVersion) {
        LayerRasterizer.render(baseBitmap = baseBitmap, actions = actions.toList())
    }

    val previewBitmap = remember(committedBitmap, livePoints, shapeStart, shapeEnd, activeTool, selectedArgb, brushSizePx, brushOpacity, fillShapes) {
        val activeArgb = ColorHexUtil.applyAlpha(selectedArgb, brushOpacity)
        val pending: DrawAction? = when {
            (activeTool == DrawTool.BRUSH || activeTool == DrawTool.ERASER) && livePoints.isNotEmpty() ->
                DrawAction.Stroke(
                    points = livePoints,
                    argb = activeArgb,
                    strokeWidthPx = brushSizePx,
                    isEraser = activeTool == DrawTool.ERASER,
                )
            (activeTool == DrawTool.LINE || activeTool == DrawTool.RECT || activeTool == DrawTool.OVAL || activeTool == DrawTool.CIRCLE) &&
                shapeStart != null && shapeEnd != null ->
                DrawAction.Shape(
                    tool = activeTool,
                    start = shapeStart!!,
                    end = shapeEnd!!,
                    argb = activeArgb,
                    strokeWidthPx = brushSizePx,
                    filled = fillShapes,
                )
            else -> null
        }
        if (pending == null) committedBitmap else LayerRasterizer.render(baseBitmap = committedBitmap, actions = listOf(pending))
    }

    fun selectColor(argb: Int) {
        selectedArgb = argb
        if (recentColors.firstOrNull() != argb) {
            recentColors.remove(argb)
            recentColors.add(0, argb)
            while (recentColors.size > 12) recentColors.removeAt(recentColors.lastIndex)
        }
    }

    fun pushAction(action: DrawAction) {
        actions.add(action)
        redoStack.clear()
        renderVersion++
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { ins ->
                    BitmapFactory.decodeStream(ins)
                }
            }.getOrNull()?.let { decoded ->
                baseBitmap = decoded
                actions.clear()
                redoStack.clear()
                renderVersion++
            }
        }
    }

    Surface(color = StudioBg, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Compact Top Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioPanel)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
            ) {
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("draw_close_button")) {
                    Icon(Icons.Default.Close, contentDescription = "Close Drawing Studio", tint = StudioTextPrimary)
                }
                Text(
                    text = "Draw: $layerName",
                    color = StudioTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = {
                        if (actions.isNotEmpty()) {
                            redoStack.add(actions.removeAt(actions.lastIndex))
                            renderVersion++
                        }
                    },
                    enabled = actions.isNotEmpty(),
                    modifier = Modifier.testTag("draw_undo_button"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Undo,
                        contentDescription = "Undo",
                        tint = if (actions.isNotEmpty()) StudioTextPrimary else StudioTextSecondary.copy(alpha = 0.4f),
                    )
                }
                IconButton(
                    onClick = {
                        if (redoStack.isNotEmpty()) {
                            actions.add(redoStack.removeAt(redoStack.lastIndex))
                            renderVersion++
                        }
                    },
                    enabled = redoStack.isNotEmpty(),
                    modifier = Modifier.testTag("draw_redo_button"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Redo,
                        contentDescription = "Redo",
                        tint = if (redoStack.isNotEmpty()) StudioTextPrimary else StudioTextSecondary.copy(alpha = 0.4f),
                    )
                }
                IconButton(
                    onClick = { pushAction(DrawAction.ClearAll) },
                    modifier = Modifier.testTag("draw_clear_button"),
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = "Clear layer", tint = Color(0xFFFF7A7A))
                }
                Button(
                    onClick = { onSave(committedBitmap) },
                    colors = ButtonDefaults.buttonColors(containerColor = StudioAccent, contentColor = Color(0xFF06131A)),
                    modifier = Modifier.padding(end = 4.dp).height(40.dp).testTag("draw_save_layer_button"),
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Top ~52%: Clean unobstructed drawing canvas
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.52f)
                    .background(Color(0xFF141820))
                    .padding(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.5.dp, StudioBorder, RoundedCornerShape(10.dp))
                        .pointerInput(activeTool, selectedArgb, brushSizePx, brushOpacity, fillShapes, committedBitmap) {
                            detectTapGestures { offset ->
                                val px = (offset.x / size.width.coerceAtLeast(1)) * LayerRasterizer.CANVAS_SIZE
                                val py = (offset.y / size.height.coerceAtLeast(1)) * LayerRasterizer.CANVAS_SIZE
                                val activeArgb = ColorHexUtil.applyAlpha(selectedArgb, brushOpacity)
                                when (activeTool) {
                                    DrawTool.FILL -> pushAction(DrawAction.FloodFill(px, py, activeArgb))
                                    DrawTool.EYEDROPPER -> {
                                        LayerRasterizer.samplePixel(committedBitmap, px.toInt(), py.toInt())?.let { sampled ->
                                            if (((sampled ushr 24) and 0xFF) > 10) {
                                                selectColor(sampled)
                                                activeTool = DrawTool.BRUSH
                                            }
                                        }
                                    }
                                    DrawTool.BRUSH, DrawTool.ERASER -> {
                                        pushAction(
                                            DrawAction.Stroke(
                                                points = listOf(DrawPoint(px, py)),
                                                argb = activeArgb,
                                                strokeWidthPx = brushSizePx,
                                                isEraser = activeTool == DrawTool.ERASER,
                                            ),
                                        )
                                    }
                                    else -> Unit
                                }
                            }
                        }
                        .pointerInput(activeTool, selectedArgb, brushSizePx, brushOpacity, fillShapes) {
                            detectDragGestures(
                                onDragStart = { start ->
                                    val px = (start.x / size.width.coerceAtLeast(1)) * LayerRasterizer.CANVAS_SIZE
                                    val py = (start.y / size.height.coerceAtLeast(1)) * LayerRasterizer.CANVAS_SIZE
                                    when (activeTool) {
                                        DrawTool.BRUSH, DrawTool.ERASER -> livePoints = listOf(DrawPoint(px, py))
                                        DrawTool.LINE, DrawTool.RECT, DrawTool.OVAL, DrawTool.CIRCLE -> {
                                            shapeStart = DrawPoint(px, py)
                                            shapeEnd = DrawPoint(px, py)
                                        }
                                        else -> Unit
                                    }
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val px = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f) * LayerRasterizer.CANVAS_SIZE
                                    val py = (change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f) * LayerRasterizer.CANVAS_SIZE
                                    when (activeTool) {
                                        DrawTool.BRUSH, DrawTool.ERASER -> livePoints = livePoints + DrawPoint(px, py)
                                        DrawTool.LINE, DrawTool.RECT, DrawTool.OVAL, DrawTool.CIRCLE -> shapeEnd = DrawPoint(px, py)
                                        else -> Unit
                                    }
                                },
                                onDragEnd = {
                                    val activeArgb = ColorHexUtil.applyAlpha(selectedArgb, brushOpacity)
                                    when (activeTool) {
                                        DrawTool.BRUSH, DrawTool.ERASER -> {
                                            if (livePoints.isNotEmpty()) {
                                                pushAction(
                                                    DrawAction.Stroke(
                                                        points = livePoints,
                                                        argb = activeArgb,
                                                        strokeWidthPx = brushSizePx,
                                                        isEraser = activeTool == DrawTool.ERASER,
                                                    ),
                                                )
                                            }
                                            livePoints = emptyList()
                                        }
                                        DrawTool.LINE, DrawTool.RECT, DrawTool.OVAL, DrawTool.CIRCLE -> {
                                            val s = shapeStart
                                            val e = shapeEnd
                                            if (s != null && e != null) {
                                                pushAction(
                                                    DrawAction.Shape(
                                                        tool = activeTool,
                                                        start = s,
                                                        end = e,
                                                        argb = activeArgb,
                                                        strokeWidthPx = brushSizePx,
                                                        filled = fillShapes,
                                                    ),
                                                )
                                            }
                                            shapeStart = null
                                            shapeEnd = null
                                        }
                                        else -> Unit
                                    }
                                },
                                onDragCancel = {
                                    livePoints = emptyList()
                                    shapeStart = null
                                    shapeEnd = null
                                },
                            )
                        }
                        .testTag("draw_canvas"),
                ) {
                    val imgBitmap = remember(previewBitmap) { previewBitmap.asImageBitmap() }
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Transparency checkerboard
                        val cells = 16
                        val cellW = size.width / cells
                        val cellH = size.height / cells
                        for (r in 0 until cells) {
                            for (c in 0 until cells) {
                                drawRect(
                                    color = if ((r + c) % 2 == 0) Color(0xFF2B313C) else Color(0xFF39414F),
                                    topLeft = Offset(c * cellW, r * cellH),
                                    size = Size(cellW + 0.5f, cellH + 0.5f),
                                )
                            }
                        }
                        drawImage(
                            image = imgBitmap,
                            dstOffset = IntOffset.Zero,
                            dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                        )
                    }
                }
            }

            // Bottom ~48%: Smooth scrollable Drawing Tools + Color Picker
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.48f)
                    .background(StudioPanelHigh)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                // Tool selector row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                ) {
                    DrawTool.entries.forEach { tool ->
                        val selected = activeTool == tool
                        FilterChip(
                            selected = selected,
                            onClick = { activeTool = tool },
                            label = { Text(tool.label, fontSize = 11.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = toolIcon(tool),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StudioAccent,
                                selectedLabelColor = Color(0xFF06131A),
                                selectedLeadingIconColor = Color(0xFF06131A),
                            ),
                            modifier = Modifier.testTag("draw_tool_${tool.name.lowercase()}"),
                        )
                    }
                }

                // Quick actions: Color toggle + HEX readout + Import Image
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Surface(
                        color = StudioPanel,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, if (showColorPicker) StudioAccent else StudioBorder, RoundedCornerShape(10.dp))
                            .clickable { showColorPicker = !showColorPicker }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("draw_toggle_color_picker"),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(ColorHexUtil.argbToComposeColor(selectedArgb))
                                    .border(1.dp, Color.White, CircleShape),
                            )
                            Text(
                                text = ColorHexUtil.formatHex(selectedArgb),
                                color = StudioTextPrimary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.weight(1f))
                            Icon(Icons.Default.Palette, contentDescription = null, tint = StudioAccent, modifier = Modifier.size(16.dp))
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.height(48.dp).testTag("draw_import_image_button"),
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Import", fontSize = 11.sp)
                    }
                }

                // Brush Size & Opacity sliders
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Size", color = StudioTextSecondary, fontSize = 11.sp, modifier = Modifier.width(48.dp))
                    Slider(
                        value = brushSizePx,
                        onValueChange = { brushSizePx = it },
                        valueRange = 2f..64f,
                        colors = SliderDefaults.colors(thumbColor = StudioAccent, activeTrackColor = StudioAccent),
                        modifier = Modifier.weight(1f).testTag("draw_size_slider"),
                    )
                    Text("${brushSizePx.toInt()}px", color = StudioTextPrimary, fontSize = 11.sp, modifier = Modifier.width(42.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Opacity", color = StudioTextSecondary, fontSize = 11.sp, modifier = Modifier.width(48.dp))
                    Slider(
                        value = brushOpacity,
                        onValueChange = { brushOpacity = it },
                        valueRange = 0.1f..1f,
                        colors = SliderDefaults.colors(thumbColor = StudioAccent, activeTrackColor = StudioAccent),
                        modifier = Modifier.weight(1f).testTag("draw_opacity_slider"),
                    )
                    Text("${(brushOpacity * 100).toInt()}%", color = StudioTextPrimary, fontSize = 11.sp, modifier = Modifier.width(42.dp))
                }

                if (activeTool == DrawTool.RECT || activeTool == DrawTool.OVAL || activeTool == DrawTool.CIRCLE) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Fill Shape", color = StudioTextPrimary, fontSize = 12.sp)
                        Switch(checked = fillShapes, onCheckedChange = { fillShapes = it })
                    }
                }

                // Full HSV + HEX Code Color Picker
                if (showColorPicker) {
                    HexColorPickerPanel(
                        selectedArgb = selectedArgb,
                        recentColors = recentColors,
                        onColorSelected = ::selectColor,
                    )
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

private fun toolIcon(tool: DrawTool): ImageVector = when (tool) {
    DrawTool.BRUSH -> Icons.Default.Brush
    DrawTool.ERASER -> Icons.Default.Circle
    DrawTool.FILL -> Icons.Default.FormatColorFill
    DrawTool.LINE -> Icons.Default.HorizontalRule
    DrawTool.RECT -> Icons.Default.CropSquare
    DrawTool.OVAL -> Icons.Outlined.Circle
    DrawTool.CIRCLE -> Icons.Outlined.Circle
    DrawTool.EYEDROPPER -> Icons.Default.Colorize
}
