package com.example.studio.rigforge.draw

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.outlined.AutoFixNormal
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
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studio.data.StudioClipboard
import com.example.studio.rigforge.ui.theme.BoneCyan
import com.example.studio.rigforge.ui.theme.PartAmber
import com.example.studio.rigforge.ui.theme.StatusCoral
import com.example.studio.rigforge.ui.theme.StatusEmerald
import com.example.studio.rigforge.ui.theme.StudioObsidian
import com.example.studio.rigforge.ui.theme.StudioOutline
import com.example.studio.rigforge.ui.theme.StudioSurface
import com.example.studio.rigforge.ui.theme.StudioSurfaceElevated
import com.example.studio.rigforge.ui.theme.StudioTextPrimary
import com.example.studio.rigforge.ui.theme.StudioTextSecondary

private enum class DrawPopover {
    NONE,
    COLOR_WHEEL,
    BRUSHES,
    ERASER,
    SHAPES,
    STAMPS,
    MORE,
}

/**
 * Clean 75% Open-Canvas Popover Drawing Studio.
 * Inspired by minimalist drawing workspaces:
 * - Slim Top Pill Row 1: [←] [●/○ Color Dot + Size Slider] [↶ Undo ↷ Redo] [Save]
 * - Slim Top Pill Row 2: 6 compact icons (Brush, Eraser, Pick, Shapes, 64 Stamps, More)
 * - Huge uncluttered checkerboard Canvas in the center (~75% area)
 * - Floating popovers for Circular Color Wheel (Fill/Outline + HEX), 9 Brushes (Spray/Scratched),
 *   64 Vector Stamps (+ Recently Used column), Cut/Copy/Paste, and Photo Picker import.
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
    var activeBrushType by remember { mutableStateOf(BrushType.INK_PEN) }
    var brushSizePx by remember { mutableFloatStateOf(12f) }
    var brushOpacity by remember { mutableFloatStateOf(1f) }
    var fillShapes by remember { mutableStateOf(true) }
    var fillTexture by remember { mutableStateOf(FillTexture.SOLID) }

    var fillArgb by remember { mutableIntStateOf(0xFF3B82F6.toInt()) }
    var outlineArgb by remember { mutableIntStateOf(0xFF111827.toInt()) }
    var outlineWidthPx by remember { mutableFloatStateOf(5f) }
    var colorTargetMode by remember { mutableStateOf(ColorTargetMode.FILL) }
    val activeColorArgb = if (colorTargetMode == ColorTargetMode.FILL) fillArgb else outlineArgb

    val recentColors = remember {
        mutableStateListOf(
            0xFF3B82F6.toInt(),
            0xFFEF4444.toInt(),
            0xFFFACC15.toInt(),
            0xFF22C55E.toInt(),
            0xFFE2AB83.toInt(),
            0xFF111827.toInt(),
        )
    }
    val recentStamps = remember { mutableStateListOf("mouth_smile", "eye_cute", "acc_glasses_round", "shape_heart", "shape_star") }
    var selectedStampCategory by remember { mutableStateOf(StampCategory.MOUTH) }
    var activePopover by remember { mutableStateOf(DrawPopover.NONE) }

    // Interactive stamp currently placed on canvas (movable/scalable/colorable before commit)
    var pendingStamp by remember { mutableStateOf<PlacedStamp?>(null) }
    val clipboardStamp by StudioClipboard.stampClip.collectAsState()

    var livePoints by remember { mutableStateOf<List<DrawPoint>>(emptyList()) }
    var shapeStart by remember { mutableStateOf<DrawPoint?>(null) }
    var shapeEnd by remember { mutableStateOf<DrawPoint?>(null) }
    var renderVersion by remember { mutableIntStateOf(0) }

    val committedBitmap = remember(baseBitmap, renderVersion) {
        LayerRasterizer.render(baseBitmap = baseBitmap, actions = actions.toList())
    }

    val previewBitmap = remember(
        committedBitmap, livePoints, shapeStart, shapeEnd, pendingStamp,
        activeTool, activeBrushType, fillArgb, outlineArgb, outlineWidthPx, brushSizePx, brushOpacity, fillShapes, fillTexture,
    ) {
        val pendingAction: DrawAction? = when {
            pendingStamp != null -> DrawAction.Stamp(pendingStamp!!)
            (activeTool == DrawTool.BRUSH || activeTool == DrawTool.ERASER) && livePoints.isNotEmpty() -> {
                val strokeArgb = if (activeTool == DrawTool.BRUSH) {
                    ColorHexUtil.applyAlpha(activeColorArgb, brushOpacity)
                } else {
                    0x00000000
                }
                DrawAction.Stroke(
                    points = livePoints,
                    argb = strokeArgb,
                    strokeWidthPx = brushSizePx,
                    isEraser = activeTool == DrawTool.ERASER,
                    brushType = if (activeTool == DrawTool.ERASER) {
                        if (activeBrushType == BrushType.ERASER_SOFT) BrushType.ERASER_SOFT else BrushType.ERASER_HARD
                    } else {
                        activeBrushType
                    },
                )
            }
            (activeTool == DrawTool.LINE || activeTool == DrawTool.RECT || activeTool == DrawTool.OVAL || activeTool == DrawTool.CIRCLE) &&
                shapeStart != null && shapeEnd != null ->
                DrawAction.Shape(
                    tool = activeTool,
                    start = shapeStart!!,
                    end = shapeEnd!!,
                    argb = ColorHexUtil.applyAlpha(outlineArgb, brushOpacity),
                    strokeWidthPx = outlineWidthPx,
                    filled = fillShapes,
                    fillArgb = ColorHexUtil.applyAlpha(fillArgb, brushOpacity),
                    outlineArgb = ColorHexUtil.applyAlpha(outlineArgb, brushOpacity),
                    outlineWidthPx = outlineWidthPx,
                    fillTexture = fillTexture,
                )
            else -> null
        }
        if (pendingAction == null) committedBitmap
        else LayerRasterizer.render(baseBitmap = committedBitmap, actions = listOf(pendingAction))
    }

    fun selectColor(argb: Int) {
        if (colorTargetMode == ColorTargetMode.FILL) {
            fillArgb = argb
            pendingStamp = pendingStamp?.copy(fillArgb = argb)
        } else {
            outlineArgb = argb
            pendingStamp = pendingStamp?.copy(outlineArgb = argb)
        }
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

    fun commitPendingStamp() {
        pendingStamp?.let {
            pushAction(DrawAction.Stamp(it))
            pendingStamp = null
        }
    }

    fun spawnStamp(stamp: VectorStampDef) {
        commitPendingStamp()
        val placed = PlacedStamp(
            stampId = stamp.id,
            centerX = 256f,
            centerY = 256f,
            scale = 1.6f,
            fillArgb = fillArgb,
            outlineArgb = outlineArgb,
            outlineWidthPx = outlineWidthPx,
            fillTexture = fillTexture,
        )
        pendingStamp = placed
        recentStamps.remove(stamp.id)
        recentStamps.add(0, stamp.id)
        while (recentStamps.size > 8) recentStamps.removeAt(recentStamps.lastIndex)
        activePopover = DrawPopover.NONE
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
                pendingStamp = null
                renderVersion++
                activePopover = DrawPopover.NONE
            }
        }
    }

    Surface(color = StudioObsidian, modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // ── Slim Floating Pill Row 1 ──────────────────────────────
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    Surface(
                        color = StudioSurface,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, StudioOutline),
                    ) {
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("draw_close_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close Drawing Studio", tint = StudioTextPrimary)
                        }
                    }

                    // Color Dot (Fill/Outline preview) + Brush Size Slider pill
                    Surface(
                        color = StudioSurface,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, StudioOutline),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(ColorHexUtil.argbToComposeColor(fillArgb))
                                    .border(3.dp, ColorHexUtil.argbToComposeColor(outlineArgb), CircleShape)
                                    .clickable {
                                        activePopover = if (activePopover == DrawPopover.COLOR_WHEEL) DrawPopover.NONE else DrawPopover.COLOR_WHEEL
                                    }
                                    .testTag("draw_toggle_color_picker"),
                            ) {}
                            Spacer(Modifier.width(6.dp))
                            Slider(
                                value = brushSizePx,
                                onValueChange = { brushSizePx = it },
                                valueRange = 2f..64f,
                                colors = SliderDefaults.colors(thumbColor = BoneCyan, activeTrackColor = BoneCyan),
                                modifier = Modifier.weight(1f).testTag("draw_size_slider"),
                            )
                            Text("${brushSizePx.toInt()}", color = StudioTextSecondary, fontSize = 10.sp)
                        }
                    }

                    // Undo / Redo pill
                    Surface(
                        color = StudioSurface,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, StudioOutline),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    if (pendingStamp != null) {
                                        pendingStamp = null
                                    } else if (actions.isNotEmpty()) {
                                        redoStack.add(actions.removeAt(actions.lastIndex))
                                        renderVersion++
                                    }
                                },
                                enabled = actions.isNotEmpty() || pendingStamp != null,
                                modifier = Modifier.testTag("draw_undo_button"),
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Undo,
                                    contentDescription = "Undo",
                                    tint = if (actions.isNotEmpty() || pendingStamp != null) StudioTextPrimary else StudioTextSecondary.copy(alpha = 0.35f),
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
                                    tint = if (redoStack.isNotEmpty()) StudioTextPrimary else StudioTextSecondary.copy(alpha = 0.35f),
                                )
                            }
                        }
                    }
                }

                // ── Slim Floating Pill Row 2 (6 Clean Tool Icons) ─────────
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                ) {
                    Surface(
                        color = StudioSurface,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, StudioOutline),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        ) {
                            PopoverToolIcon(
                                icon = Icons.Default.Brush,
                                contentDescription = "Brushes",
                                selected = activeTool == DrawTool.BRUSH || activeTool == DrawTool.FILL || activePopover == DrawPopover.BRUSHES,
                                testTag = "draw_tool_brush",
                                onClick = {
                                    if (activeTool != DrawTool.BRUSH && activeTool != DrawTool.FILL) {
                                        activeTool = DrawTool.BRUSH
                                    }
                                    activePopover = if (activePopover == DrawPopover.BRUSHES) DrawPopover.NONE else DrawPopover.BRUSHES
                                },
                            )
                            PopoverToolIcon(
                                icon = Icons.Outlined.AutoFixNormal,
                                contentDescription = "Eraser",
                                selected = activeTool == DrawTool.ERASER || activePopover == DrawPopover.ERASER,
                                testTag = "draw_tool_eraser",
                                onClick = {
                                    activeTool = DrawTool.ERASER
                                    activePopover = if (activePopover == DrawPopover.ERASER) DrawPopover.NONE else DrawPopover.ERASER
                                },
                            )
                            PopoverToolIcon(
                                icon = Icons.Default.Colorize,
                                contentDescription = "Eyedropper",
                                selected = activeTool == DrawTool.EYEDROPPER,
                                testTag = "draw_tool_eyedropper",
                                onClick = {
                                    activeTool = DrawTool.EYEDROPPER
                                    activePopover = DrawPopover.NONE
                                },
                            )
                            PopoverToolIcon(
                                icon = Icons.Outlined.Circle,
                                contentDescription = "Shapes",
                                selected = activeTool in listOf(DrawTool.LINE, DrawTool.RECT, DrawTool.OVAL, DrawTool.CIRCLE) || activePopover == DrawPopover.SHAPES,
                                testTag = "draw_tool_shapes",
                                onClick = {
                                    activePopover = if (activePopover == DrawPopover.SHAPES) DrawPopover.NONE else DrawPopover.SHAPES
                                },
                            )
                            PopoverToolIcon(
                                icon = Icons.Default.SentimentSatisfiedAlt,
                                contentDescription = "64 Vector Stamps",
                                selected = activePopover == DrawPopover.STAMPS || pendingStamp != null,
                                testTag = "draw_tool_stamps",
                                onClick = {
                                    activePopover = if (activePopover == DrawPopover.STAMPS) DrawPopover.NONE else DrawPopover.STAMPS
                                },
                            )
                            PopoverToolIcon(
                                icon = Icons.Default.MoreHoriz,
                                contentDescription = "Import, Cut/Copy/Paste & Clear",
                                selected = activePopover == DrawPopover.MORE,
                                testTag = "draw_tool_more",
                                onClick = {
                                    activePopover = if (activePopover == DrawPopover.MORE) DrawPopover.NONE else DrawPopover.MORE
                                },
                            )
                        }
                    }
                }

                // ── Huge ~75% Open Drawing Canvas ─────────────────────────
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color(0xFF141820))
                        .padding(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.5.dp, StudioOutline, RoundedCornerShape(12.dp))
                            .pointerInput(activeTool, activeBrushType, fillArgb, outlineArgb, outlineWidthPx, brushSizePx, brushOpacity, fillShapes, fillTexture, committedBitmap, pendingStamp) {
                                detectTapGestures { offset ->
                                    if (activePopover != DrawPopover.NONE) {
                                        activePopover = DrawPopover.NONE
                                        return@detectTapGestures
                                    }
                                    val px = (offset.x / size.width.coerceAtLeast(1)) * LayerRasterizer.CANVAS_SIZE
                                    val py = (offset.y / size.height.coerceAtLeast(1)) * LayerRasterizer.CANVAS_SIZE
                                    val activeArgb = ColorHexUtil.applyAlpha(activeColorArgb, brushOpacity)
                                    if (pendingStamp != null) {
                                        pendingStamp = pendingStamp?.copy(centerX = px, centerY = py)
                                        return@detectTapGestures
                                    }
                                    when (activeTool) {
                                        DrawTool.FILL -> pushAction(DrawAction.FloodFill(px, py, ColorHexUtil.applyAlpha(fillArgb, brushOpacity)))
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
                                                    brushType = if (activeTool == DrawTool.ERASER) {
                                                        if (activeBrushType == BrushType.ERASER_SOFT) BrushType.ERASER_SOFT else BrushType.ERASER_HARD
                                                    } else activeBrushType,
                                                ),
                                            )
                                        }
                                        else -> Unit
                                    }
                                }
                            }
                            .pointerInput(activeTool, activeBrushType, fillArgb, outlineArgb, outlineWidthPx, brushSizePx, brushOpacity, fillShapes, fillTexture, pendingStamp) {
                                detectDragGestures(
                                    onDragStart = { start ->
                                        if (activePopover != DrawPopover.NONE) {
                                            activePopover = DrawPopover.NONE
                                            return@detectDragGestures
                                        }
                                        val px = (start.x / size.width.coerceAtLeast(1)) * LayerRasterizer.CANVAS_SIZE
                                        val py = (start.y / size.height.coerceAtLeast(1)) * LayerRasterizer.CANVAS_SIZE
                                        if (pendingStamp != null) {
                                            pendingStamp = pendingStamp?.copy(centerX = px, centerY = py)
                                            return@detectDragGestures
                                        }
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
                                        if (pendingStamp != null) {
                                            pendingStamp = pendingStamp?.copy(centerX = px, centerY = py)
                                            return@detectDragGestures
                                        }
                                        when (activeTool) {
                                            DrawTool.BRUSH, DrawTool.ERASER -> livePoints = livePoints + DrawPoint(px, py)
                                            DrawTool.LINE, DrawTool.RECT, DrawTool.OVAL, DrawTool.CIRCLE -> shapeEnd = DrawPoint(px, py)
                                            else -> Unit
                                        }
                                    },
                                    onDragEnd = {
                                        if (pendingStamp != null) return@detectDragGestures
                                        val activeArgb = ColorHexUtil.applyAlpha(activeColorArgb, brushOpacity)
                                        when (activeTool) {
                                            DrawTool.BRUSH, DrawTool.ERASER -> {
                                                if (livePoints.isNotEmpty()) {
                                                    pushAction(
                                                        DrawAction.Stroke(
                                                            points = livePoints,
                                                            argb = activeArgb,
                                                            strokeWidthPx = brushSizePx,
                                                            isEraser = activeTool == DrawTool.ERASER,
                                                            brushType = if (activeTool == DrawTool.ERASER) {
                                                                if (activeBrushType == BrushType.ERASER_SOFT) BrushType.ERASER_SOFT else BrushType.ERASER_HARD
                                                            } else activeBrushType,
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
                                                            argb = ColorHexUtil.applyAlpha(outlineArgb, brushOpacity),
                                                            strokeWidthPx = outlineWidthPx,
                                                            filled = fillShapes,
                                                            fillArgb = ColorHexUtil.applyAlpha(fillArgb, brushOpacity),
                                                            outlineArgb = ColorHexUtil.applyAlpha(outlineArgb, brushOpacity),
                                                            outlineWidthPx = outlineWidthPx,
                                                            fillTexture = fillTexture,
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

                // ── Contextual Placed-Stamp Control Bar (only when a stamp is active) ──
                pendingStamp?.let { st ->
                    Surface(
                        color = StudioSurfaceElevated,
                        border = BorderStroke(1.dp, BoneCyan.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text("Size", color = StudioTextSecondary, fontSize = 10.sp)
                                Slider(
                                    value = st.scale,
                                    onValueChange = { pendingStamp = st.copy(scale = it) },
                                    valueRange = 0.4f..4.2f,
                                    modifier = Modifier.weight(1f).height(30.dp),
                                )
                                Text("Rot", color = StudioTextSecondary, fontSize = 10.sp)
                                Slider(
                                    value = st.rotationDeg,
                                    onValueChange = { pendingStamp = st.copy(rotationDeg = it) },
                                    valueRange = -180f..180f,
                                    modifier = Modifier.weight(1f).height(30.dp),
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            ) {
                                FillTexture.entries.forEach { tex ->
                                    FilterChip(
                                        selected = st.fillTexture == tex,
                                        onClick = {
                                            fillTexture = tex
                                            pendingStamp = st.copy(fillTexture = tex)
                                        },
                                        label = { Text(tex.label, fontSize = 10.sp) },
                                    )
                                }
                                IconButton(onClick = { pendingStamp = st.copy(flipH = !st.flipH) }) {
                                    Icon(Icons.Default.Flip, contentDescription = "Flip stamp", tint = BoneCyan)
                                }
                                IconButton(onClick = {
                                    StudioClipboard.copyStamp(st)
                                    pendingStamp = null
                                }) {
                                    Icon(Icons.Default.ContentCut, contentDescription = "Cut stamp", tint = PartAmber)
                                }
                                IconButton(onClick = { StudioClipboard.copyStamp(st) }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy stamp", tint = BoneCyan)
                                }
                                IconButton(onClick = { pendingStamp = null }) {
                                    Icon(Icons.Default.Close, contentDescription = "Discard stamp", tint = StatusCoral)
                                }
                                Button(
                                    onClick = ::commitPendingStamp,
                                    colors = ButtonDefaults.buttonColors(containerColor = StatusEmerald, contentColor = StudioObsidian),
                                    modifier = Modifier.height(40.dp).testTag("stamp_apply_button"),
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Place", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // ── Slim Bottom Action Bar ────────────────────────────────
                Surface(
                    color = StudioSurface,
                    border = BorderStroke(1.dp, StudioOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = layerName,
                                color = StudioTextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${activeBrushType.label} · ${fillTexture.label}",
                                color = StudioTextSecondary,
                                fontSize = 10.sp,
                            )
                        }
                        if (clipboardStamp != null) {
                            OutlinedButton(
                                onClick = {
                                    commitPendingStamp()
                                    pendingStamp = StudioClipboard.pasteStamp()
                                },
                                modifier = Modifier.height(40.dp).testTag("draw_paste_stamp_button"),
                            ) {
                                Icon(Icons.Default.ContentPaste, contentDescription = "Paste stamp", modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Paste", fontSize = 11.sp)
                            }
                        }
                        Button(
                            onClick = {
                                commitPendingStamp()
                                val finalBmp = LayerRasterizer.render(baseBitmap = baseBitmap, actions = actions.toList())
                                onSave(finalBmp)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusEmerald, contentColor = StudioObsidian),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.height(44.dp).testTag("draw_save_layer_button"),
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Save Layer", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // ── Floating Popovers (overlay cleanly near the top pill bar) ──
            if (activePopover != DrawPopover.NONE) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 116.dp, start = 12.dp, end = 12.dp, bottom = 68.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    when (activePopover) {
                        DrawPopover.COLOR_WHEEL -> {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = StudioSurface,
                                shadowElevation = 12.dp,
                                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                            ) {
                                HexColorPickerPanel(
                                    selectedArgb = activeColorArgb,
                                    recentColors = recentColors,
                                    onColorSelected = ::selectColor,
                                    showFillOutlineTabs = true,
                                    activeTargetMode = colorTargetMode,
                                    onTargetModeChange = { colorTargetMode = it },
                                    fillArgb = fillArgb,
                                    outlineArgb = outlineArgb,
                                    outlineWidthPx = outlineWidthPx,
                                    onOutlineWidthChange = { w ->
                                        outlineWidthPx = w
                                        pendingStamp = pendingStamp?.copy(outlineWidthPx = w)
                                    },
                                    onApplyDismiss = { activePopover = DrawPopover.NONE },
                                )
                            }
                        }

                        DrawPopover.BRUSHES -> {
                            FloatingPopoverCard(title = "Brushes & Texture", onClose = { activePopover = DrawPopover.NONE }) {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(3),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth().height(150.dp),
                                ) {
                                    val drawBrushes = BrushType.entries.filterNot {
                                        it == BrushType.ERASER_HARD || it == BrushType.ERASER_SOFT
                                    }
                                    items(drawBrushes) { b ->
                                        FilterChip(
                                            selected = activeTool == DrawTool.BRUSH && activeBrushType == b,
                                            onClick = {
                                                activeTool = DrawTool.BRUSH
                                                activeBrushType = b
                                                activePopover = DrawPopover.NONE
                                            },
                                            label = { Text(b.label, fontSize = 10.sp, maxLines = 1) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = BoneCyan,
                                                selectedLabelColor = StudioObsidian,
                                            ),
                                            modifier = Modifier.testTag("brush_type_${b.name.lowercase()}"),
                                        )
                                    }
                                    item {
                                        FilterChip(
                                            selected = activeTool == DrawTool.FILL,
                                            onClick = {
                                                activeTool = DrawTool.FILL
                                                activePopover = DrawPopover.NONE
                                            },
                                            leadingIcon = { Icon(Icons.Default.FormatColorFill, contentDescription = null, modifier = Modifier.size(14.dp)) },
                                            label = { Text("Fill", fontSize = 10.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = PartAmber,
                                                selectedLabelColor = StudioObsidian,
                                            ),
                                            modifier = Modifier.testTag("draw_tool_fill"),
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Text("Opacity", color = StudioTextSecondary, fontSize = 11.sp, modifier = Modifier.width(52.dp))
                                    Slider(
                                        value = brushOpacity,
                                        onValueChange = { brushOpacity = it },
                                        valueRange = 0.1f..1f,
                                        modifier = Modifier.weight(1f).testTag("draw_opacity_slider"),
                                    )
                                    Text("${(brushOpacity * 100).toInt()}%", color = StudioTextPrimary, fontSize = 11.sp, modifier = Modifier.width(36.dp))
                                }
                            }
                        }

                        DrawPopover.ERASER -> {
                            FloatingPopoverCard(title = "Eraser", onClose = { activePopover = DrawPopover.NONE }) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    FilterChip(
                                        selected = activeBrushType == BrushType.ERASER_HARD,
                                        onClick = {
                                            activeTool = DrawTool.ERASER
                                            activeBrushType = BrushType.ERASER_HARD
                                        },
                                        label = { Text("Hard Eraser", fontSize = 11.sp) },
                                        modifier = Modifier.weight(1f),
                                    )
                                    FilterChip(
                                        selected = activeBrushType == BrushType.ERASER_SOFT,
                                        onClick = {
                                            activeTool = DrawTool.ERASER
                                            activeBrushType = BrushType.ERASER_SOFT
                                        },
                                        label = { Text("Soft Eraser", fontSize = 11.sp) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }

                        DrawPopover.SHAPES -> {
                            FloatingPopoverCard(title = "Shapes (Fill & Outline)", onClose = { activePopover = DrawPopover.NONE }) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    listOf(
                                        DrawTool.LINE to Icons.Default.HorizontalRule,
                                        DrawTool.RECT to Icons.Default.CropSquare,
                                        DrawTool.OVAL to Icons.Outlined.Circle,
                                        DrawTool.CIRCLE to Icons.Outlined.Circle,
                                    ).forEach { (tool, icon) ->
                                        FilterChip(
                                            selected = activeTool == tool,
                                            onClick = { activeTool = tool },
                                            leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp)) },
                                            label = { Text(tool.label, fontSize = 10.sp) },
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text("Fill Inside Shape", color = StudioTextPrimary, fontSize = 12.sp)
                                    Switch(checked = fillShapes, onCheckedChange = { fillShapes = it })
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FillTexture.entries.forEach { tex ->
                                        FilterChip(
                                            selected = fillTexture == tex,
                                            onClick = { fillTexture = tex },
                                            label = { Text(tex.label, fontSize = 10.sp) },
                                        )
                                    }
                                }
                            }
                        }

                        DrawPopover.STAMPS -> {
                            FloatingPopoverCard(
                                title = "64 Vector Stamps (Colorable)",
                                onClose = { activePopover = DrawPopover.NONE },
                            ) {
                                // Categories Row
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                ) {
                                    StampCategory.entries.forEach { cat ->
                                        FilterChip(
                                            selected = selectedStampCategory == cat,
                                            onClick = { selectedStampCategory = cat },
                                            label = { Text(cat.label, fontSize = 10.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = BoneCyan,
                                                selectedLabelColor = StudioObsidian,
                                            ),
                                        )
                                    }
                                }

                                // Grid + Recently Used side column (matching reference screenshot)
                                Row(
                                    modifier = Modifier.fillMaxWidth().height(230.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    val stamps = remember(selectedStampCategory) {
                                        VectorStampCatalog.byCategory(selectedStampCategory)
                                    }
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(3),
                                        contentPadding = PaddingValues(2.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f).fillMaxHeight(),
                                    ) {
                                        items(stamps, key = { it.id }) { st ->
                                            StampTile(stamp = st, onClick = { spawnStamp(st) })
                                        }
                                    }

                                    // Recently Used vertical rail
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier
                                            .width(66.dp)
                                            .fillMaxHeight()
                                            .background(StudioSurfaceElevated, RoundedCornerShape(10.dp))
                                            .padding(4.dp)
                                            .verticalScroll(rememberScrollState()),
                                    ) {
                                        Text("Recent", color = StudioTextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        recentStamps.mapNotNull { VectorStampCatalog.byId(it) }.forEach { st ->
                                            StampTile(stamp = st, compact = true, onClick = { spawnStamp(st) })
                                        }
                                    }
                                }
                            }
                        }

                        DrawPopover.MORE -> {
                            FloatingPopoverCard(title = "Layer Tools", onClose = { activePopover = DrawPopover.NONE }) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = BoneCyan, contentColor = StudioObsidian),
                                        modifier = Modifier.fillMaxWidth().height(46.dp).testTag("draw_import_image_button"),
                                    ) {
                                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Import PNG / Photo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        OutlinedButton(
                                            onClick = {
                                                pendingStamp?.let {
                                                    StudioClipboard.copyStamp(it)
                                                    pendingStamp = null
                                                }
                                                activePopover = DrawPopover.NONE
                                            },
                                            modifier = Modifier.weight(1f).height(44.dp),
                                        ) {
                                            Icon(Icons.Default.ContentCut, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Cut", fontSize = 11.sp)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                pendingStamp?.let { StudioClipboard.copyStamp(it) }
                                                activePopover = DrawPopover.NONE
                                            },
                                            modifier = Modifier.weight(1f).height(44.dp),
                                        ) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Copy", fontSize = 11.sp)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                commitPendingStamp()
                                                pendingStamp = StudioClipboard.pasteStamp()
                                                activePopover = DrawPopover.NONE
                                            },
                                            enabled = clipboardStamp != null,
                                            modifier = Modifier.weight(1f).height(44.dp),
                                        ) {
                                            Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Paste", fontSize = 11.sp)
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            pendingStamp = null
                                            pushAction(DrawAction.ClearAll)
                                            activePopover = DrawPopover.NONE
                                        },
                                        modifier = Modifier.fillMaxWidth().height(44.dp).testTag("draw_clear_button"),
                                    ) {
                                        Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = StatusCoral, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Clear Layer", color = StatusCoral, fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        DrawPopover.NONE -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun PopoverToolIcon(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) BoneCyan.copy(alpha = 0.22f) else Color.Transparent)
            .testTag(testTag),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (selected) BoneCyan else StudioTextPrimary,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun FloatingPopoverCard(
    title: String,
    onClose: () -> Unit,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioOutline),
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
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
                Text(title, color = StudioTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close popover", tint = StudioTextSecondary, modifier = Modifier.size(18.dp))
                }
            }
            content()
        }
    }
}

@Composable
private fun StampTile(
    stamp: VectorStampDef,
    compact: Boolean = false,
    onClick: () -> Unit,
) {
    val thumb = remember(stamp.id) { VectorStampCatalog.renderThumbnail(stamp, if (compact) 64 else 88).asImageBitmap() }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = StudioSurfaceElevated,
        border = BorderStroke(1.dp, StudioOutline),
        modifier = Modifier
            .size(if (compact) 52.dp else 74.dp)
            .testTag("stamp_tile_${stamp.id}"),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(4.dp),
        ) {
            Image(
                bitmap = thumb,
                contentDescription = stamp.label,
                modifier = Modifier.size(if (compact) 36.dp else 44.dp),
            )
            if (!compact) {
                Text(
                    text = stamp.label,
                    color = StudioTextSecondary,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
