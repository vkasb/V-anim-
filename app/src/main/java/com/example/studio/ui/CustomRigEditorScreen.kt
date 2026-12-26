package com.example.studio.ui

import android.graphics.Canvas
import android.graphics.RectF
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.PhotoSizeSelectLarge
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studio.data.CustomCharacterRepository
import com.example.studio.model.BoneId
import com.example.studio.model.CharacterAction
import com.example.studio.model.CharacterViewData
import com.example.studio.model.CustomCharacterTemplate
import com.example.studio.model.CustomCreatorKind
import com.example.studio.model.CustomRigDefinition
import com.example.studio.model.CustomRigMode
import com.example.studio.model.LowerBodyAction
import com.example.studio.model.RigBoneNode
import com.example.studio.model.UpperBodyAction
import com.example.studio.rig.ChromaToonsRigEngine
import com.example.studio.rig.CustomRigEngine
import com.example.studio.rig.RigHitResult
import com.example.studio.rig.SkeletonPose
import com.example.studio.rig.SolvedRigBone
import com.example.ui.theme.AmberKeyframe
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldAudio
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHighest
import com.example.ui.theme.StudioVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletRig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class RigEditorTab(val label: String, val icon: ImageVector) {
  MOVE("Move", Icons.Default.OpenWith),
  SIZE("Size", Icons.Default.PhotoSizeSelectLarge),
  ROTATE("Rotate", Icons.Default.RotateRight),
  PIVOT("Pivot", Icons.Default.Adjust),
  RIG("Rig", Icons.Default.AccountTree),
  POSE("Pose", Icons.Default.TouchApp),
}

private enum class RigTransformTarget(val label: String) {
  BONE("Bone"),
  PNG("PNG"),
}

private enum class RigTestPose(val label: String) {
  REST("Rest"),
  WALK("Walk"),
  WAVE("Wave"),
  PALTHI("Palthi"),
  TALK("Talk"),
}

private enum class RigStarterKind(val label: String) {
  HUMAN("Human (Front)"),
  HUMAN_SIDE("Human (Side 3/4)"),
  ANIMAL("Animal"),
  BIRD("Bird"),
  BLANK("Blank"),
}

/**
 * Dedicated standalone Custom Rig Editor matching Character Creator's compact 2-toolbar layout:
 * - Dual-View (Side / 3/4 + Front) authoring and unique-name saving into one character template.
 * - Independent Bone vs PNG transform mode (move, scale, rotate attached PNGs without moving bones).
 * - Slim top X & right Y sliders on the preview canvas + single-line 1-point step arrows below.
 */
@Composable
fun CustomRigEditorScreen(
  initialTemplate: CustomCharacterTemplate? = null,
  existingCharacters: List<CustomCharacterTemplate> = emptyList(),
  onSaveAndImport: (CustomCharacterTemplate, addToStage: Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var activeIsFront by remember(initialTemplate?.id) {
    mutableStateOf(
      when {
        initialTemplate == null -> true
        initialTemplate.supportsView(initialTemplate.defaultFrontView) -> initialTemplate.defaultFrontView
        initialTemplate.supportsView(true) -> true
        else -> false
      },
    )
  }
  var sideEnabled by remember(initialTemplate?.id) {
    mutableStateOf(initialTemplate?.supportsView(false) ?: false)
  }
  var frontEnabled by remember(initialTemplate?.id) {
    mutableStateOf(initialTemplate?.supportsView(true) ?: true)
  }
  var sideViewRig by remember(initialTemplate?.id) {
    mutableStateOf(
      initialTemplate?.takeIf { it.supportsView(false) }?.viewDataFor(false)?.customRig?.takeIf { it.bones.isNotEmpty() }
        ?: CustomRigEngine.defaultStarterDefinition(CustomRigMode.FULL_BODY, isFrontView = false),
    )
  }
  var frontViewRig by remember(initialTemplate?.id) {
    mutableStateOf(
      initialTemplate?.takeIf { it.supportsView(true) }?.viewDataFor(true)?.customRig?.takeIf { it.bones.isNotEmpty() }
        ?: CustomRigEngine.defaultStarterDefinition(CustomRigMode.FULL_BODY, isFrontView = true),
    )
  }

  val rigDefState = remember(initialTemplate?.id) {
    mutableStateOf(if (activeIsFront) frontViewRig else sideViewRig)
  }
  val rigDef = rigDefState.value
  val undoStack = remember { mutableStateListOf<CustomRigDefinition>() }
  val redoStack = remember { mutableStateListOf<CustomRigDefinition>() }
  var selectedBoneId by remember(initialTemplate?.id) {
    mutableStateOf(rigDef.bones.firstOrNull()?.id)
  }
  var activeTab by remember { mutableStateOf(RigEditorTab.MOVE) }
  var transformTarget by remember { mutableStateOf(RigTransformTarget.BONE) }
  var isPanelExpanded by remember { mutableStateOf(true) }
  var showBonePickerMenu by remember { mutableStateOf(false) }
  var testPose by remember { mutableStateOf(RigTestPose.REST) }
  var testRotOffsets by remember { mutableStateOf<Map<String, Float>>(emptyMap()) }
  var animTimeMs by remember { mutableLongStateOf(0L) }
  var isAddTapMode by remember { mutableStateOf(false) }

  var viewZoom by remember { mutableFloatStateOf(1f) }
  var viewPan by remember { mutableStateOf(Offset.Zero) }
  var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }
  var lastFrame by remember { mutableStateOf(RectF(0f, 0f, 100f, 100f)) }
  var lastSolved by remember { mutableStateOf<Map<String, SolvedRigBone>>(emptyMap()) }

  var showStarterMenu by remember { mutableStateOf(false) }
  var showParentMenu by remember { mutableStateOf(false) }
  var showRoleMenu by remember { mutableStateOf(false) }
  var showRenameDialog by remember { mutableStateOf(false) }
  var renameText by remember { mutableStateOf("") }
  var showSaveDialog by remember { mutableStateOf(false) }
  var saveName by remember(initialTemplate?.id) { mutableStateOf(initialTemplate?.name ?: "My Custom Rig") }
  var saveRole by remember(initialTemplate?.id) { mutableStateOf(initialTemplate?.roleTag ?: "Custom Rig") }
  var saveIncludeSide by remember(initialTemplate?.id) { mutableStateOf(sideEnabled) }
  var saveIncludeFront by remember(initialTemplate?.id) { mutableStateOf(frontEnabled) }
  var toastMsg by remember { mutableStateOf<String?>(null) }

  val latestActiveIsFront by rememberUpdatedState(activeIsFront)
  val latestSelectedBoneId by rememberUpdatedState(selectedBoneId)
  val latestActiveTab by rememberUpdatedState(activeTab)
  val latestTransformTarget by rememberUpdatedState(transformTarget)
  val latestViewZoom by rememberUpdatedState(viewZoom)
  val latestViewPan by rememberUpdatedState(viewPan)
  val latestFrame by rememberUpdatedState(lastFrame)
  val latestSolved by rememberUpdatedState(lastSolved)
  val latestTestRotOffsets by rememberUpdatedState(testRotOffsets)
  val latestIsAddTapMode by rememberUpdatedState(isAddTapMode)
  val latestCanvasHeight by rememberUpdatedState(canvasSize.height.toFloat().coerceAtLeast(100f))

  val selectedBone = rigDef.bones.firstOrNull { it.id == selectedBoneId }

  fun commitRig(next: CustomRigDefinition, recordUndo: Boolean = true) {
    val current = rigDefState.value
    if (next == current) return
    if (recordUndo) {
      if (undoStack.size >= 30) undoStack.removeAt(0)
      undoStack.add(current)
      redoStack.clear()
    }
    rigDefState.value = next
    if (latestActiveIsFront) frontViewRig = next else sideViewRig = next
  }

  fun updateBone(
    boneId: String,
    recordUndo: Boolean = false,
    syncChildren: Boolean = true,
    transform: (RigBoneNode) -> RigBoneNode,
  ) {
    val cur = rigDefState.value
    val updated = cur.bones.map { bone ->
      // Freeze legacy attached PNG anchors BEFORE any bone edit or connected-chain sync
      val frozen = if (bone.hasPartPng() && bone.pngAnchorXNorm == null) {
        bone.copy(
          pngAnchorXNorm = bone.startXNorm,
          pngAnchorYNorm = bone.startYNorm,
          pngBaseAngleDeg = CustomRigEngine.boneAngleDeg(bone),
        )
      } else bone
      if (bone.id == boneId) transform(frozen) else frozen
    }
    val finalBones = if (syncChildren) CustomRigEngine.syncConnectedBoneChain(updated, boneId) else updated
    commitRig(cur.copy(bones = finalBones), recordUndo = recordUndo)
  }

  fun scaleBoneLength(node: RigBoneNode, scaleFactor: Float): RigBoneNode {
    val dx = node.endXNorm - node.startXNorm
    val dy = node.endYNorm - node.startYNorm
    val len = hypot(dx, dy).coerceAtLeast(0.01f)
    val nextLen = (len * scaleFactor).coerceIn(0.03f, 0.70f)
    val ux = dx / len
    val uy = dy / len
    return node.copy(
      endXNorm = (node.startXNorm + ux * nextLen).coerceIn(0.01f, 0.99f),
      endYNorm = (node.startYNorm + uy * nextLen).coerceIn(0.01f, 0.99f),
    )
  }

  fun setBoneLength(node: RigBoneNode, targetLen: Float): RigBoneNode {
    val dx = node.endXNorm - node.startXNorm
    val dy = node.endYNorm - node.startYNorm
    val len = hypot(dx, dy).coerceAtLeast(0.001f)
    val nextLen = targetLen.coerceIn(0.03f, 0.70f)
    val ux = dx / len
    val uy = dy / len
    return node.copy(
      endXNorm = (node.startXNorm + ux * nextLen).coerceIn(0.01f, 0.99f),
      endYNorm = (node.startYNorm + uy * nextLen).coerceIn(0.01f, 0.99f),
    )
  }

  fun switchRigView(toFront: Boolean) {
    if (toFront == activeIsFront) return
    if (activeIsFront) frontViewRig = rigDefState.value else sideViewRig = rigDefState.value
    if (toFront) frontEnabled = true else sideEnabled = true
    activeIsFront = toFront
    val targetRig = if (toFront) frontViewRig else sideViewRig
    rigDefState.value = targetRig
    selectedBoneId = targetRig.bones.firstOrNull()?.id
    undoStack.clear()
    redoStack.clear()
    testRotOffsets = emptyMap()
    toastMsg = if (toFront) "Switched to Front View rig" else "Switched to Side / 3/4 View rig"
  }

  LaunchedEffect(testPose) {
    val start = System.currentTimeMillis()
    while (true) {
      if (testPose == RigTestPose.REST) {
        animTimeMs = 0L
        delay(220L)
      } else {
        animTimeMs = System.currentTimeMillis() - start
        delay(32L)
      }
    }
  }

  LaunchedEffect(toastMsg) {
    if (toastMsg != null) {
      delay(2200L)
      toastMsg = null
    }
  }

  val fullBodyPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      scope.launch {
        val saved = withContext(Dispatchers.IO) {
          val path = CustomCharacterRepository.importCustomRigPng(context, uri, "fullbody")
          if (path != null && com.example.studio.rig.CustomSpriteSheetCache.loadPartBitmap(path) != null) path else null
        }
        if (saved != null) {
          val cur = rigDefState.value
          commitRig(cur.copy(mode = CustomRigMode.FULL_BODY, fullBodyImagePath = saved), recordUndo = true)
          transformTarget = RigTransformTarget.BONE
          toastMsg = "Full-body PNG loaded — drag bones onto joints"
        } else {
          toastMsg = "Could not load image"
        }
      }
    }
  }

  val partPngPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    val targetId = latestSelectedBoneId ?: rigDefState.value.bones.firstOrNull()?.id ?: return@rememberLauncherForActivityResult
    if (uri != null) {
      scope.launch {
        val saved = withContext(Dispatchers.IO) {
          val path = CustomCharacterRepository.importCustomRigPng(context, uri, "part_$targetId")
          if (path != null && com.example.studio.rig.CustomSpriteSheetCache.loadPartBitmap(path) != null) path else null
        }
        if (saved != null) {
          val cur = rigDefState.value
          val updatedBones = cur.bones.map { bone ->
            if (bone.id == targetId) {
              bone.copy(
                partImagePath = saved,
                visible = true,
                partOffsetXNorm = 0f,
                partOffsetYNorm = 0f,
                partRotationDeg = 0f,
                pngAnchorXNorm = bone.startXNorm,
                pngAnchorYNorm = bone.startYNorm,
                pngBaseAngleDeg = CustomRigEngine.boneAngleDeg(bone),
              )
            } else bone
          }
          commitRig(cur.copy(mode = CustomRigMode.MULTI_PART, bones = updatedBones), recordUndo = true)
          selectedBoneId = targetId
          transformTarget = RigTransformTarget.PNG
          toastMsg = "Part PNG attached — drag/pinch to adjust PNG"
        } else {
          toastMsg = "Could not load image"
        }
      }
    }
  }

  fun buildFinalTemplate(
    nameInput: String,
    roleInput: String,
    includeSide: Boolean,
    includeFront: Boolean,
  ): CustomCharacterTemplate {
    val finalSideRig = if (activeIsFront) sideViewRig else rigDef
    val finalFrontRig = if (activeIsFront) rigDef else frontViewRig
    val keepSide = includeSide || !includeFront
    val keepFront = includeFront
    val primaryFront = when {
      activeIsFront && keepFront -> true
      !activeIsFront && keepSide -> false
      keepSide -> false
      else -> true
    }
    val sideVd = CharacterViewData(baseTemplateId = null, customRig = finalSideRig)
    val frontVd = CharacterViewData(baseTemplateId = null, customRig = finalFrontRig)
    val primaryRig = if (primaryFront) finalFrontRig else finalSideRig

    return (initialTemplate ?: CustomCharacterTemplate(name = nameInput)).copy(
      name = nameInput.trim().ifBlank { "My Custom Rig" },
      roleTag = roleInput.trim().ifBlank { "Custom Rig" },
      categoryKind = initialTemplate?.categoryKind ?: CustomCreatorKind.HUMAN,
      baseTemplateId = null,
      parts = emptyList(),
      boneXOffsets = emptyMap(),
      boneYOffsets = emptyMap(),
      boneScales = emptyMap(),
      boneRotations = emptyMap(),
      customBones = emptyList(),
      customRig = primaryRig,
      frontViewData = if (keepFront) frontVd else null,
      sideViewData = if (keepSide) sideVd else null,
      defaultFrontView = primaryFront,
    )
  }

  BackHandler { onDismiss() }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(StudioVoid)
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .navigationBarsPadding(),
  ) {
    // 1. Slim Top Bar (Close + Dual-View Pills + Undo/Redo + Save)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(50.dp)
        .background(StudioSurface)
        .border(0.5.dp, StudioBorder)
        .padding(horizontal = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      IconButton(onClick = onDismiss, modifier = Modifier.testTag("rig_editor_close")) {
        Icon(Icons.Default.Close, contentDescription = "Close Custom Rig Editor", tint = RoseAlert)
      }
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        FilterChip(
          selected = !activeIsFront,
          onClick = { switchRigView(toFront = false) },
          label = { Text(if (sideEnabled) "Side ●" else "Side", fontSize = 10.sp, maxLines = 1) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = CyanElectric,
            selectedLabelColor = StudioVoid,
          ),
          modifier = Modifier.testTag("rig_view_side"),
        )
        FilterChip(
          selected = activeIsFront,
          onClick = { switchRigView(toFront = true) },
          label = { Text(if (frontEnabled) "Front ●" else "Front", fontSize = 10.sp, maxLines = 1) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = VioletRig,
            selectedLabelColor = TextPrimary,
          ),
          modifier = Modifier.testTag("rig_view_front"),
        )
      }
      IconButton(
        enabled = undoStack.isNotEmpty(),
        onClick = {
          if (undoStack.isNotEmpty()) {
            redoStack.add(rigDef)
            val prev = undoStack.removeAt(undoStack.lastIndex)
            rigDefState.value = prev
            if (activeIsFront) frontViewRig = prev else sideViewRig = prev
          }
        },
        modifier = Modifier.testTag("rig_editor_undo"),
      ) {
        Icon(
          Icons.AutoMirrored.Filled.Undo,
          contentDescription = "Undo",
          tint = if (undoStack.isNotEmpty()) TextPrimary else TextSecondary.copy(alpha = 0.4f),
          modifier = Modifier.size(18.dp),
        )
      }
      IconButton(
        enabled = redoStack.isNotEmpty(),
        onClick = {
          if (redoStack.isNotEmpty()) {
            undoStack.add(rigDef)
            val next = redoStack.removeAt(redoStack.lastIndex)
            rigDefState.value = next
            if (activeIsFront) frontViewRig = next else sideViewRig = next
          }
        },
        modifier = Modifier.testTag("rig_editor_redo"),
      ) {
        Icon(
          Icons.AutoMirrored.Filled.Redo,
          contentDescription = "Redo",
          tint = if (redoStack.isNotEmpty()) TextPrimary else TextSecondary.copy(alpha = 0.4f),
          modifier = Modifier.size(18.dp),
        )
      }
      Button(
        onClick = {
          if (activeIsFront) frontViewRig = rigDef else sideViewRig = rigDef
          saveIncludeSide = sideEnabled
          saveIncludeFront = frontEnabled
          showSaveDialog = true
        },
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAudio, contentColor = StudioVoid),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.padding(end = 4.dp).testTag("rig_editor_save"),
      ) {
        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(3.dp))
        Text("Save", fontSize = 11.sp, fontWeight = FontWeight.Bold)
      }
    }

    // 2. Main Interactive Rig Canvas
    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(4.dp)
        .clip(RoundedCornerShape(14.dp))
        .border(1.dp, if (isAddTapMode) AmberKeyframe else StudioSurfaceHighest, RoundedCornerShape(14.dp))
        .onSizeChanged { canvasSize = it }
        .pointerInput(Unit) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val downPos = down.position
            var isMulti = false
            var dragStarted = false
            var dragHit: RigHitResult? = null
            var lastPos = downPos
            var undoSaved = false

            fun toWorld(screen: Offset): Offset {
              val cx = canvasSize.width * 0.5f
              val cy = canvasSize.height * 0.5f
              return Offset(
                x = (screen.x - cx - latestViewPan.x) / latestViewZoom.coerceAtLeast(0.4f) + cx,
                y = (screen.y - cy - latestViewPan.y) / latestViewZoom.coerceAtLeast(0.4f) + cy,
              )
            }

            while (true) {
              val ev = awaitPointerEvent()
              val pressed = ev.changes.filter { it.pressed }
              if (pressed.isEmpty()) {
                if (!isMulti && !dragStarted) {
                  val w = toWorld(downPos)
                  if (latestIsAddTapMode) {
                    val f = latestFrame
                    val fw = f.width().coerceAtLeast(16f)
                    val fh = f.height().coerceAtLeast(16f)
                    val nx = ((w.x - f.left) / fw).coerceIn(0.02f, 0.98f)
                    val ny = ((w.y - f.top) / fh).coerceIn(0.02f, 0.98f)
                    val parentId = latestSelectedBoneId
                    val newId = "b_${UUID.randomUUID().toString().take(6)}"
                    val newNode = RigBoneNode(
                      id = newId,
                      name = "Bone ${rigDefState.value.bones.size + 1}",
                      parentId = parentId,
                      startXNorm = nx,
                      startYNorm = ny,
                      endXNorm = nx,
                      endYNorm = (ny - 0.14f).coerceAtLeast(0.02f),
                      influenceNorm = 0.18f,
                      layerOrder = rigDefState.value.bones.firstOrNull { it.id == parentId }?.layerOrder ?: 0,
                    )
                    commitRig(rigDefState.value.copy(bones = rigDefState.value.bones + newNode), recordUndo = true)
                    selectedBoneId = newId
                    isAddTapMode = false
                    toastMsg = "Added ${newNode.name}"
                  } else {
                    val tapHit = CustomRigEngine.hitTestRigHandle(
                      touchX = w.x,
                      touchY = w.y,
                      solved = latestSolved,
                      handleRadiusPx = 48f / latestViewZoom.coerceAtLeast(0.6f),
                    )
                    val hitBoneId = when (tapHit) {
                      is RigHitResult.StartHandle -> tapHit.boneId
                      is RigHitResult.EndHandle -> tapHit.boneId
                      is RigHitResult.BoneBody -> tapHit.boneId
                      null -> null
                    }
                    if (hitBoneId != null) {
                      selectedBoneId = hitBoneId
                      val bName = rigDefState.value.bones.firstOrNull { it.id == hitBoneId }?.name ?: "Bone"
                      toastMsg = "Selected: $bName"
                    }
                  }
                }
                break
              }

              if (pressed.size >= 2) {
                isMulti = true
                val z = ev.calculateZoom()
                val pan = ev.calculatePan()
                val rot = ev.calculateRotation()
                val targetId = latestSelectedBoneId
                val curBone = rigDefState.value.bones.firstOrNull { it.id == targetId }
                if (latestTransformTarget == RigTransformTarget.PNG && curBone != null && curBone.hasPartPng() && (rot != 0f || abs(z - 1f) > 0.005f)) {
                  if (!undoSaved) {
                    undoSaved = true
                    if (undoStack.size >= 30) undoStack.removeAt(0)
                    undoStack.add(rigDefState.value)
                    redoStack.clear()
                  }
                  updateBone(curBone.id, recordUndo = false, syncChildren = false) { b ->
                    b.copy(
                      partScale = (b.partScale * z).coerceIn(0.15f, 12.0f),
                      partRotationDeg = CustomRigEngine.wrapDeg(b.partRotationDeg + rot),
                    )
                  }
                } else if (latestTransformTarget == RigTransformTarget.BONE && curBone != null && (rot != 0f || abs(z - 1f) > 0.005f) && latestActiveTab != RigEditorTab.POSE) {
                  if (!undoSaved) {
                    undoSaved = true
                    if (undoStack.size >= 30) undoStack.removeAt(0)
                    undoStack.add(rigDefState.value)
                    redoStack.clear()
                  }
                  updateBone(curBone.id, recordUndo = false, syncChildren = true) { b ->
                    val scaled = if (abs(z - 1f) > 0.005f) scaleBoneLength(b, z) else b
                    if (abs(rot) > 0.1f) CustomRigEngine.rotateBoneBy(scaled, rot) else scaled
                  }
                } else {
                  viewZoom = (latestViewZoom * z).coerceIn(0.5f, 5.0f)
                  viewPan = Offset(
                    x = (latestViewPan.x + pan.x).coerceIn(-900f, 900f),
                    y = (latestViewPan.y + pan.y).coerceIn(-900f, 900f),
                  )
                }
                ev.changes.forEach { it.consume() }
              } else if (!isMulti) {
                val curPos = pressed.first().position
                val delta = curPos - lastPos
                lastPos = curPos

                if (!dragStarted && hypot(curPos.x - downPos.x, curPos.y - downPos.y) > 7f) {
                  dragStarted = true
                  val worldStart = toWorld(downPos)
                  dragHit = CustomRigEngine.hitTestRigHandle(
                    touchX = worldStart.x,
                    touchY = worldStart.y,
                    solved = latestSolved,
                    handleRadiusPx = 48f / latestViewZoom.coerceAtLeast(0.6f),
                  )
                  if (latestTransformTarget == RigTransformTarget.BONE) {
                    when (val h = dragHit) {
                      is RigHitResult.StartHandle -> selectedBoneId = h.boneId
                      is RigHitResult.EndHandle -> selectedBoneId = h.boneId
                      is RigHitResult.BoneBody -> selectedBoneId = h.boneId
                      null -> Unit
                    }
                  }
                }

                if (dragStarted) {
                  val z = latestViewZoom.coerceAtLeast(0.4f)
                  if (latestActiveTab == RigEditorTab.POSE && dragHit != null) {
                    val h = dragHit!!
                    val bId = when (h) {
                      is RigHitResult.StartHandle -> h.boneId
                      is RigHitResult.EndHandle -> h.boneId
                      is RigHitResult.BoneBody -> h.boneId
                    }
                    val sb = latestSolved[bId]
                    if (sb != null) {
                      val wCur = toWorld(curPos)
                      val curAng = atan2(wCur.y - sb.worldStartY, wCur.x - sb.worldStartX) * (180f / PI.toFloat())
                      val restDeg = sb.restAngleRad * (180f / PI.toFloat())
                      val targetDeg = CustomRigEngine.wrapDeg(curAng - restDeg).coerceIn(-150f, 150f)
                      testRotOffsets = latestTestRotOffsets + (bId to targetDeg)
                    }
                    ev.changes.forEach { it.consume() }
                  } else if (latestTransformTarget == RigTransformTarget.PNG) {
                    val bId = latestSelectedBoneId
                    val curBone = rigDefState.value.bones.firstOrNull { it.id == bId }
                    val sb = if (bId != null) latestSolved[bId] else null
                    if (curBone != null && curBone.hasPartPng() && sb != null) {
                      if (!undoSaved) {
                        undoSaved = true
                        if (undoStack.size >= 30) undoStack.removeAt(0)
                        undoStack.add(rigDefState.value)
                        redoStack.clear()
                      }
                      val dxWorld = delta.x / z
                      val dyWorld = delta.y / z
                      val rawRestDeg = curBone.pngBaseAngleDeg ?: (sb.restAngleRad * (180f / PI.toFloat()))
                      val isUpwardRest = if (curBone.pngBaseAngleDeg != null) {
                        rawRestDeg in -175f..-5f
                      } else {
                        curBone.endYNorm < curBone.startYNorm
                      }
                      val angleDeg = rawRestDeg + (sb.deltaAngleRad * (180f / PI.toFloat()))
                      val baseRotDeg = if (isUpwardRest) angleDeg + 90f else angleDeg - 90f
                      val negRad = -baseRotDeg * (PI.toFloat() / 180f)
                      val localDx = dxWorld * cos(negRad) - dyWorld * sin(negRad)
                      val localDy = dxWorld * sin(negRad) + dyWorld * cos(negRad)
                      val denom = (latestCanvasHeight * 0.80f * 0.45f).coerceAtLeast(30f)
                      updateBone(curBone.id, recordUndo = false, syncChildren = false) { b ->
                        b.copy(
                          partOffsetXNorm = (b.partOffsetXNorm + localDx / denom).coerceIn(-2.5f, 2.5f),
                          partOffsetYNorm = (b.partOffsetYNorm + localDy / denom).coerceIn(-2.5f, 2.5f),
                        )
                      }
                      ev.changes.forEach { it.consume() }
                    } else if (delta != Offset.Zero) {
                      viewPan = Offset(
                        x = (latestViewPan.x + delta.x).coerceIn(-900f, 900f),
                        y = (latestViewPan.y + delta.y).coerceIn(-900f, 900f),
                      )
                      ev.changes.forEach { it.consume() }
                    }
                  } else if (dragHit != null) {
                    val h = dragHit!!
                    val f = latestFrame
                    val fw = f.width().coerceAtLeast(16f)
                    val fh = f.height().coerceAtLeast(16f)
                    if (!undoSaved) {
                      undoSaved = true
                      if (undoStack.size >= 30) undoStack.removeAt(0)
                      undoStack.add(rigDefState.value)
                      redoStack.clear()
                    }
                    val dnx = (delta.x / z) / fw
                    val dny = (delta.y / z) / fh
                    when (h) {
                      is RigHitResult.StartHandle -> {
                        updateBone(h.boneId, recordUndo = false) { b ->
                          b.copy(
                            startXNorm = (b.startXNorm + dnx).coerceIn(0.01f, 0.99f),
                            startYNorm = (b.startYNorm + dny).coerceIn(0.01f, 0.99f),
                          )
                        }
                      }
                      is RigHitResult.EndHandle -> {
                        updateBone(h.boneId, recordUndo = false) { b ->
                          b.copy(
                            endXNorm = (b.endXNorm + dnx).coerceIn(0.01f, 0.99f),
                            endYNorm = (b.endYNorm + dny).coerceIn(0.01f, 0.99f),
                          )
                        }
                      }
                      is RigHitResult.BoneBody -> {
                        updateBone(h.boneId, recordUndo = false) { b ->
                          b.copy(
                            startXNorm = (b.startXNorm + dnx).coerceIn(0.01f, 0.99f),
                            startYNorm = (b.startYNorm + dny).coerceIn(0.01f, 0.99f),
                            endXNorm = (b.endXNorm + dnx).coerceIn(0.01f, 0.99f),
                            endYNorm = (b.endYNorm + dny).coerceIn(0.01f, 0.99f),
                          )
                        }
                      }
                    }
                    ev.changes.forEach { it.consume() }
                  } else if (delta != Offset.Zero) {
                    viewPan = Offset(
                      x = (latestViewPan.x + delta.x).coerceIn(-900f, 900f),
                      y = (latestViewPan.y + delta.y).coerceIn(-900f, 900f),
                    )
                    ev.changes.forEach { it.consume() }
                  }
                }
              }
            }
          }
        },
    ) {
      ComposeCanvas(modifier = Modifier.fillMaxSize()) {
        val tile = 22f
        val cols = (size.width / tile).toInt() + 1
        val rows = (size.height / tile).toInt() + 1
        for (r in 0..rows) {
          for (c in 0..cols) {
            drawRect(
              color = if ((r + c) % 2 == 0) Color(0xFF1E293B) else Color(0xFF141C2B),
              topLeft = Offset(c * tile, r * tile),
              size = Size(tile, tile),
            )
          }
        }

        val nc: Canvas = drawContext.canvas.nativeCanvas
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val charH = size.height * 0.80f
        val anchorX = size.width * 0.5f
        val anchorY = size.height * 0.90f

        val activePose: SkeletonPose? = when (testPose) {
          RigTestPose.REST -> null
          RigTestPose.WALK -> ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.WALK, animTimeMs, 0f, activeIsFront)
          RigTestPose.WAVE -> ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.WAVE, animTimeMs, 0f, activeIsFront)
          RigTestPose.TALK -> ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.TALKING, animTimeMs, 0.5f, activeIsFront)
          RigTestPose.PALTHI -> ChromaToonsRigEngine.evaluateDualBodyPose(
            fullAction = CharacterAction.IDLE,
            fullElapsedMs = animTimeMs,
            upperAction = UpperBodyAction.IDLE_REST,
            upperElapsedMs = animTimeMs,
            lowerAction = LowerBodyAction.SIT_PALTHI,
            lowerElapsedMs = animTimeMs,
            isFrontView = activeIsFront,
          )
        }

        nc.save()
        nc.translate(cx + viewPan.x, cy + viewPan.y)
        nc.scale(viewZoom, viewZoom)
        nc.translate(-cx, -cy)

        val (frame, solved) = CustomRigEngine.drawCustomRigCharacter(
          canvas = nc,
          def = rigDef,
          charHeightPx = charH,
          anchorX = anchorX,
          anchorY = anchorY,
          alphaInt = 255,
          flipX = false,
          pose = activePose,
          testRotOffsetsDeg = testRotOffsets,
          timeMs = animTimeMs,
        )
        lastFrame = frame
        lastSolved = solved

        CustomRigEngine.drawCustomRigOverlay(
          canvas = nc,
          def = rigDef,
          frame = frame,
          solved = solved,
          selectedBoneId = selectedBoneId,
          showInfluence = activeTab == RigEditorTab.RIG,
        )

        nc.restore()
      }

      if (rigDef.fullBodyImagePath.isNullOrBlank() && rigDef.bones.none { it.hasPartPng() }) {
        Surface(
          color = StudioVoid.copy(alpha = 0.78f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.align(Alignment.Center).padding(16.dp),
        ) {
          Text(
            "Upload Body PNG or attach Part PNG\nthen tap bone & switch Bone / PNG",
            color = TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          )
        }
      }

      // Slim top X & right Y sliders on preview canvas (bound to Bone OR PNG based on active target!)
      selectedBone?.let { sb ->
        if (transformTarget == RigTransformTarget.PNG && sb.hasPartPng()) {
          CanvasPositionControlsOverlay(
            xValue = sb.partOffsetXNorm,
            yValue = sb.partOffsetYNorm,
            xRange = -1.5f..1.5f,
            yRange = -1.5f..1.5f,
            accentColor = EmeraldAudio,
            testTagPrefix = "rig_png_canvas",
            onSetX = { nx ->
              updateBone(sb.id, recordUndo = false, syncChildren = false) { it.copy(partOffsetXNorm = nx) }
            },
            onSetY = { ny ->
              updateBone(sb.id, recordUndo = false, syncChildren = false) { it.copy(partOffsetYNorm = ny) }
            },
          )
        } else {
          CanvasPositionControlsOverlay(
            xValue = sb.startXNorm,
            yValue = sb.startYNorm,
            xRange = 0.01f..0.99f,
            yRange = 0.01f..0.99f,
            accentColor = if (activeTab == RigEditorTab.RIG) VioletRig else CyanElectric,
            testTagPrefix = "rig_canvas",
            onSetX = { nx ->
              updateBone(sb.id, recordUndo = false) { CustomRigEngine.translateBone(it, nx - it.startXNorm, 0f) }
            },
            onSetY = { ny ->
              updateBone(sb.id, recordUndo = false) { CustomRigEngine.translateBone(it, 0f, ny - it.startYNorm) }
            },
          )
        }
      }

      toastMsg?.let { msg ->
        Surface(
          color = StudioSurfaceElevated.copy(alpha = 0.94f),
          shape = RoundedCornerShape(99.dp),
          modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = 34.dp)
            .border(1.dp, CyanElectric.copy(alpha = 0.6f), RoundedCornerShape(99.dp)),
        ) {
          Text(
            msg,
            color = TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          )
        }
      }
    }

    // 3. Compact 2-Toolbar Bottom Panel (Matches Character Creator spacing & density)
    HorizontalDivider(color = StudioBorder)
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(StudioSurface)
        .padding(horizontal = 6.dp, vertical = 3.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      // Toolbar Row 1: Bone selector + Bone/PNG toggle + Mode + Starter + Tap-Add + Upload PNG
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box {
          FilterChip(
            selected = false,
            onClick = { showBonePickerMenu = true },
            label = {
              Text(
                selectedBone?.name ?: "Bone",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = VioletRig,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            },
            modifier = Modifier.testTag("rig_bone_selector"),
          )
          DropdownMenu(
            expanded = showBonePickerMenu,
            onDismissRequest = { showBonePickerMenu = false },
            containerColor = StudioSurfaceElevated,
          ) {
            rigDef.bones.forEach { b ->
              DropdownMenuItem(
                text = {
                  Text(
                    if (b.hasPartPng()) "${b.name} • PNG" else b.name,
                    color = if (b.id == selectedBoneId) CyanElectric else TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = if (b.id == selectedBoneId) FontWeight.Bold else FontWeight.Normal,
                  )
                },
                onClick = {
                  selectedBoneId = b.id
                  showBonePickerMenu = false
                },
              )
            }
          }
        }

        RigTransformTarget.entries.forEach { tgt ->
          val active = transformTarget == tgt
          FilterChip(
            selected = active,
            onClick = {
              transformTarget = tgt
              if (tgt == RigTransformTarget.PNG && selectedBone?.hasPartPng() != true) {
                toastMsg = "Attach a Part PNG to move/scale it separately"
              }
            },
            label = { Text(tgt.label, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = if (tgt == RigTransformTarget.PNG) EmeraldAudio else CyanElectric,
              selectedLabelColor = StudioVoid,
            ),
            modifier = Modifier.testTag("rig_target_${tgt.name.lowercase()}"),
          )
        }

        CustomRigMode.entries.forEach { mode ->
          FilterChip(
            selected = rigDef.mode == mode,
            onClick = { commitRig(rigDef.copy(mode = mode), recordUndo = true) },
            label = { Text(mode.label, fontSize = 10.sp, maxLines = 1) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = VioletRig,
              selectedLabelColor = TextPrimary,
            ),
            modifier = Modifier.testTag("rig_mode_${mode.name.lowercase()}"),
          )
        }

        Box {
          FilterChip(
            selected = false,
            onClick = { showStarterMenu = true },
            label = { Text("Starter ▾", fontSize = 10.sp, maxLines = 1) },
            modifier = Modifier.testTag("rig_starter_menu"),
          )
          DropdownMenu(
            expanded = showStarterMenu,
            onDismissRequest = { showStarterMenu = false },
            containerColor = StudioSurfaceElevated,
          ) {
            RigStarterKind.entries.forEach { starter ->
              DropdownMenuItem(
                text = { Text("${starter.label} Rig", color = TextPrimary, fontSize = 12.sp) },
                onClick = {
                  showStarterMenu = false
                  val bones = when (starter) {
                    RigStarterKind.HUMAN -> CustomRigEngine.defaultHumanRigNodes()
                    RigStarterKind.HUMAN_SIDE -> CustomRigEngine.defaultHumanSideRigNodes()
                    RigStarterKind.ANIMAL -> CustomRigEngine.defaultAnimalRigNodes()
                    RigStarterKind.BIRD -> CustomRigEngine.defaultBirdRigNodes()
                    RigStarterKind.BLANK -> CustomRigEngine.defaultBlankRigNodes()
                  }
                  testRotOffsets = emptyMap()
                  commitRig(rigDef.copy(bones = bones), recordUndo = true)
                  selectedBoneId = bones.firstOrNull()?.id
                  toastMsg = "${starter.label} skeleton loaded"
                },
              )
            }
          }
        }

        FilterChip(
          selected = isAddTapMode,
          onClick = { isAddTapMode = !isAddTapMode },
          leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp)) },
          label = { Text(if (isAddTapMode) "Tap..." else "Add", fontSize = 10.sp, maxLines = 1) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = AmberKeyframe.copy(alpha = 0.25f),
            selectedLabelColor = AmberKeyframe,
            selectedLeadingIconColor = AmberKeyframe,
          ),
          modifier = Modifier.testTag("rig_tap_add_toggle"),
        )

        FilterChip(
          selected = true,
          onClick = {
            val req = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            if (rigDef.mode == CustomRigMode.FULL_BODY) fullBodyPicker.launch(req) else partPngPicker.launch(req)
          },
          leadingIcon = { Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(14.dp)) },
          label = { Text(if (rigDef.mode == CustomRigMode.FULL_BODY) "Body PNG" else "Part PNG", fontSize = 10.sp, maxLines = 1) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = CyanElectric.copy(alpha = 0.22f),
            selectedLabelColor = CyanElectric,
            selectedLeadingIconColor = CyanElectric,
          ),
          modifier = Modifier.testTag("rig_upload_png"),
        )
      }

      // Multi-Part Quick Strip: quick bone chips (emerald dot if PNG attached), + PNG, and Full Arm/Leg presets
      if (rigDef.mode == CustomRigMode.MULTI_PART) {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          FilterChip(
            selected = false,
            onClick = {
              partPngPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            leadingIcon = {
              Icon(
                Icons.Default.AddPhotoAlternate,
                contentDescription = "Attach PNG to selected part",
                tint = EmeraldAudio,
                modifier = Modifier.size(14.dp),
              )
            },
            label = { Text("+ PNG", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EmeraldAudio, maxLines = 1) },
            modifier = Modifier.testTag("rig_multipart_attach_png"),
          )
          rigDef.bones.forEach { b ->
            val isSel = b.id == selectedBoneId
            val hasPng = b.hasPartPng()
            FilterChip(
              selected = isSel,
              onClick = {
                selectedBoneId = b.id
                if (hasPng) transformTarget = RigTransformTarget.PNG
              },
              leadingIcon = if (hasPng) {
                {
                  Box(
                    modifier = Modifier
                      .size(7.dp)
                      .clip(CircleShape)
                      .background(if (isSel) StudioVoid else EmeraldAudio),
                  )
                }
              } else null,
              label = { Text(b.name, fontSize = 10.sp, maxLines = 1) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = if (hasPng) EmeraldAudio else CyanElectric,
                selectedLabelColor = StudioVoid,
              ),
              modifier = Modifier.testTag("rig_part_chip_${b.id}"),
            )
          }
          val presets = listOf(
            Triple("Full Arm L", BoneId.UPPER_ARM_L, floatArrayOf(0.36f, 0.36f, 0.24f, 0.58f, -1f)),
            Triple("Full Arm R", BoneId.UPPER_ARM_R, floatArrayOf(0.64f, 0.36f, 0.76f, 0.58f, 2f)),
            Triple("Full Leg L", BoneId.UPPER_LEG_L, floatArrayOf(0.43f, 0.58f, 0.41f, 0.90f, 0f)),
            Triple("Full Leg R", BoneId.UPPER_LEG_R, floatArrayOf(0.57f, 0.58f, 0.59f, 0.90f, 1f)),
          )
          presets.forEach { (presetLabel, role, coords) ->
            FilterChip(
              selected = false,
              onClick = {
                val cur = rigDefState.value
                val parentId = cur.bones.firstOrNull { it.standardRole == BoneId.TORSO }?.id
                  ?: cur.bones.firstOrNull { it.parentId == null }?.id
                val newId = "limb_${role.name.lowercase()}_${UUID.randomUUID().toString().take(4)}"
                val node = RigBoneNode(
                  id = newId,
                  name = presetLabel,
                  parentId = parentId,
                  startXNorm = coords[0],
                  startYNorm = coords[1],
                  endXNorm = coords[2],
                  endYNorm = coords[3],
                  influenceNorm = 0.22f,
                  layerOrder = coords[4].toInt(),
                  standardRole = role,
                  connectedToParent = false,
                  visible = true,
                )
                commitRig(cur.copy(bones = cur.bones + node), recordUndo = true)
                selectedBoneId = newId
                transformTarget = RigTransformTarget.BONE
                toastMsg = "$presetLabel added — tap + PNG to attach"
              },
              leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(13.dp)) },
              label = { Text(presetLabel, fontSize = 10.sp, maxLines = 1) },
              modifier = Modifier.testTag("rig_preset_${role.name.lowercase()}"),
            )
          }
        }
      }

      // Toolbar Row 2: Function tabs + Collapse chevron + quick Part PNG button
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Row(
          modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(2.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          RigEditorTab.entries.forEach { tab ->
            FilterChip(
              selected = isPanelExpanded && activeTab == tab,
              onClick = {
                activeTab = tab
                isPanelExpanded = true
              },
              label = { Text(tab.label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = if (tab == RigEditorTab.POSE) AmberKeyframe else CyanElectric,
                selectedLabelColor = StudioVoid,
              ),
              modifier = Modifier.testTag("rig_tab_${tab.name.lowercase()}"),
            )
          }
        }
        IconButton(
          onClick = { partPngPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
          modifier = Modifier.testTag("rig_quick_attach_part"),
        ) {
          Icon(
            Icons.Default.AddPhotoAlternate,
            contentDescription = "Attach part PNG to selected bone",
            tint = EmeraldAudio,
            modifier = Modifier.size(20.dp),
          )
        }
        IconButton(
          onClick = { isPanelExpanded = !isPanelExpanded },
          modifier = Modifier.testTag("rig_panel_toggle"),
        ) {
          Icon(
            if (isPanelExpanded) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
            contentDescription = if (isPanelExpanded) "Collapse controls" else "Expand controls",
            tint = TextSecondary,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      // Active Function Controls (Single-line Move arrows — NO redundant bottom X/Y sliders!)
      if (isPanelExpanded && selectedBone != null) {
        val isPngMode = transformTarget == RigTransformTarget.PNG && selectedBone.hasPartPng()
        when (activeTab) {
          RigEditorTab.MOVE -> {
            val boneStep = 0.01f
            val pngStep = 0.025f
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                if (isPngMode) "PNG" else "Bone",
                color = if (isPngMode) EmeraldAudio else CyanElectric,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp),
              )
              IconButton(
                onClick = {
                  if (isPngMode) {
                    updateBone(selectedBone.id, recordUndo = true, syncChildren = false) {
                      it.copy(partOffsetXNorm = (it.partOffsetXNorm - pngStep).coerceIn(-2.5f, 2.5f))
                    }
                  } else {
                    updateBone(selectedBone.id, recordUndo = true) { CustomRigEngine.translateBone(it, -boneStep, 0f) }
                  }
                },
                modifier = Modifier.testTag("rig_move_left"),
              ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Move left", tint = if (isPngMode) EmeraldAudio else CyanElectric, modifier = Modifier.size(20.dp))
              }
              IconButton(
                onClick = {
                  if (isPngMode) {
                    updateBone(selectedBone.id, recordUndo = true, syncChildren = false) {
                      it.copy(partOffsetYNorm = (it.partOffsetYNorm - pngStep).coerceIn(-2.5f, 2.5f))
                    }
                  } else {
                    updateBone(selectedBone.id, recordUndo = true) { CustomRigEngine.translateBone(it, 0f, -boneStep) }
                  }
                },
                modifier = Modifier.testTag("rig_move_up"),
              ) {
                Icon(Icons.Default.ArrowUpward, contentDescription = "Move up", tint = if (isPngMode) EmeraldAudio else CyanElectric, modifier = Modifier.size(20.dp))
              }
              IconButton(
                onClick = {
                  if (isPngMode) {
                    updateBone(selectedBone.id, recordUndo = true, syncChildren = false) {
                      it.copy(partOffsetYNorm = (it.partOffsetYNorm + pngStep).coerceIn(-2.5f, 2.5f))
                    }
                  } else {
                    updateBone(selectedBone.id, recordUndo = true) { CustomRigEngine.translateBone(it, 0f, boneStep) }
                  }
                },
                modifier = Modifier.testTag("rig_move_down"),
              ) {
                Icon(Icons.Default.ArrowDownward, contentDescription = "Move down", tint = if (isPngMode) EmeraldAudio else CyanElectric, modifier = Modifier.size(20.dp))
              }
              IconButton(
                onClick = {
                  if (isPngMode) {
                    updateBone(selectedBone.id, recordUndo = true, syncChildren = false) {
                      it.copy(partOffsetXNorm = (it.partOffsetXNorm + pngStep).coerceIn(-2.5f, 2.5f))
                    }
                  } else {
                    updateBone(selectedBone.id, recordUndo = true) { CustomRigEngine.translateBone(it, boneStep, 0f) }
                  }
                },
                modifier = Modifier.testTag("rig_move_right"),
              ) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Move right", tint = if (isPngMode) EmeraldAudio else CyanElectric, modifier = Modifier.size(20.dp))
              }
              IconButton(
                onClick = {
                  if (isPngMode) {
                    updateBone(selectedBone.id, recordUndo = true, syncChildren = false) {
                      it.copy(partOffsetXNorm = 0f, partOffsetYNorm = 0f)
                    }
                    toastMsg = "PNG offset reset"
                  } else {
                    val starter = if (activeIsFront) CustomRigEngine.defaultHumanRigNodes() else CustomRigEngine.defaultHumanSideRigNodes()
                    val ref = starter.firstOrNull { it.id == selectedBone.id }
                    if (ref != null) {
                      updateBone(selectedBone.id, recordUndo = true) {
                        it.copy(startXNorm = ref.startXNorm, startYNorm = ref.startYNorm, endXNorm = ref.endXNorm, endYNorm = ref.endYNorm)
                      }
                      toastMsg = "Bone position reset"
                    }
                  }
                },
                modifier = Modifier.testTag("rig_move_reset"),
              ) {
                Icon(Icons.Default.RestartAlt, contentDescription = "Reset position", tint = AmberKeyframe, modifier = Modifier.size(20.dp))
              }
              if (viewZoom != 1f || viewPan != Offset.Zero) {
                TextButton(onClick = { viewZoom = 1f; viewPan = Offset.Zero }) {
                  Text("Fit", color = TextSecondary, fontSize = 11.sp)
                }
              }
            }
          }

          RigEditorTab.SIZE -> {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (selectedBone.hasPartPng()) {
                  IconButton(onClick = { updateBone(selectedBone.id, recordUndo = true, syncChildren = false) { it.copy(partFlipH = !it.partFlipH) } }) {
                    Icon(Icons.Default.Flip, contentDescription = "Flip part PNG", tint = if (selectedBone.partFlipH) CyanElectric else TextSecondary)
                  }
                  IconButton(onClick = { updateBone(selectedBone.id, recordUndo = true, syncChildren = false) { it.copy(visible = !it.visible) } }) {
                    Icon(if (selectedBone.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = "Toggle visibility", tint = TextPrimary)
                  }
                  IconButton(
                    onClick = {
                      updateBone(selectedBone.id, recordUndo = true, syncChildren = false) {
                        it.copy(
                          partImagePath = null,
                          pngAnchorXNorm = null,
                          pngAnchorYNorm = null,
                          pngBaseAngleDeg = null,
                        )
                      }
                    },
                  ) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Remove part PNG", tint = RoseAlert)
                  }
                }
                Text(
                  if (isPngMode) "PNG Size & Layer" else "Bone Length & Layer",
                  color = if (isPngMode) EmeraldAudio else CyanElectric,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 6.dp),
                )
              }
              if (isPngMode) {
                RigCompactSlider(
                  label = "Scale",
                  valueText = "${"%.2f".format(selectedBone.partScale)}x",
                  value = selectedBone.partScale,
                  range = 0.15f..12.0f,
                ) { v ->
                  updateBone(selectedBone.id, recordUndo = false, syncChildren = false) { it.copy(partScale = v) }
                }
              } else {
                val curLen = hypot(selectedBone.endXNorm - selectedBone.startXNorm, selectedBone.endYNorm - selectedBone.startYNorm)
                RigCompactSlider(
                  label = "Length",
                  valueText = "${(curLen * 100).roundToInt()}%",
                  value = curLen,
                  range = 0.03f..0.70f,
                ) { v ->
                  updateBone(selectedBone.id, recordUndo = false) { setBoneLength(it, v) }
                }
              }
              RigCompactSlider(
                label = "Layer",
                valueText = "${selectedBone.layerOrder}",
                value = selectedBone.layerOrder.toFloat(),
                range = -5f..8f,
              ) { v ->
                updateBone(selectedBone.id, recordUndo = false, syncChildren = false) { it.copy(layerOrder = v.roundToInt()) }
              }
            }
          }

          RigEditorTab.ROTATE -> {
            val curDeg = if (isPngMode) selectedBone.partRotationDeg else CustomRigEngine.boneAngleDeg(selectedBone)
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              TextButton(
                onClick = {
                  if (isPngMode) {
                    updateBone(selectedBone.id, recordUndo = true, syncChildren = false) {
                      it.copy(partRotationDeg = CustomRigEngine.wrapDeg(it.partRotationDeg - 15f))
                    }
                  } else {
                    updateBone(selectedBone.id, recordUndo = true) { CustomRigEngine.rotateBoneBy(it, -15f) }
                  }
                },
                modifier = Modifier.testTag("rig_rot_m15"),
              ) { Text("-15°", color = if (isPngMode) EmeraldAudio else CyanElectric, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
              TextButton(
                onClick = {
                  if (isPngMode) {
                    updateBone(selectedBone.id, recordUndo = true, syncChildren = false) {
                      it.copy(partRotationDeg = CustomRigEngine.wrapDeg(it.partRotationDeg - 1f))
                    }
                  } else {
                    updateBone(selectedBone.id, recordUndo = true) { CustomRigEngine.rotateBoneBy(it, -1f) }
                  }
                },
                modifier = Modifier.testTag("rig_rot_m1"),
              ) { Text("-1°", color = TextPrimary, fontSize = 10.sp) }
              Slider(
                value = curDeg.coerceIn(-180f, 180f),
                onValueChange = { target ->
                  if (isPngMode) {
                    updateBone(selectedBone.id, recordUndo = false, syncChildren = false) { it.copy(partRotationDeg = target) }
                  } else {
                    updateBone(selectedBone.id, recordUndo = false) { CustomRigEngine.rotateBoneToAngle(it, target) }
                  }
                },
                valueRange = -180f..180f,
                colors = SliderDefaults.colors(
                  thumbColor = if (isPngMode) EmeraldAudio else AmberKeyframe,
                  activeTrackColor = if (isPngMode) EmeraldAudio else AmberKeyframe,
                ),
                modifier = Modifier.weight(1f),
              )
              TextButton(
                onClick = {
                  if (isPngMode) {
                    updateBone(selectedBone.id, recordUndo = true, syncChildren = false) {
                      it.copy(partRotationDeg = CustomRigEngine.wrapDeg(it.partRotationDeg + 1f))
                    }
                  } else {
                    updateBone(selectedBone.id, recordUndo = true) { CustomRigEngine.rotateBoneBy(it, 1f) }
                  }
                },
                modifier = Modifier.testTag("rig_rot_p1"),
              ) { Text("+1°", color = TextPrimary, fontSize = 10.sp) }
              TextButton(
                onClick = {
                  if (isPngMode) {
                    updateBone(selectedBone.id, recordUndo = true, syncChildren = false) {
                      it.copy(partRotationDeg = CustomRigEngine.wrapDeg(it.partRotationDeg + 15f))
                    }
                  } else {
                    updateBone(selectedBone.id, recordUndo = true) { CustomRigEngine.rotateBoneBy(it, 15f) }
                  }
                },
                modifier = Modifier.testTag("rig_rot_p15"),
              ) { Text("+15°", color = if (isPngMode) EmeraldAudio else CyanElectric, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
              if (isPngMode) {
                IconButton(
                  onClick = { updateBone(selectedBone.id, recordUndo = true, syncChildren = false) { it.copy(partRotationDeg = 0f) } },
                ) {
                  Icon(Icons.Default.RestartAlt, contentDescription = "Reset PNG rotation", tint = AmberKeyframe, modifier = Modifier.size(18.dp))
                }
              }
            }
          }

          RigEditorTab.PIVOT -> {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              RigCompactSlider(
                label = "Pivot X",
                valueText = "${(selectedBone.partPivotX * 100).roundToInt()}%",
                value = selectedBone.partPivotX,
                range = 0f..1f,
              ) { v ->
                updateBone(selectedBone.id, recordUndo = false, syncChildren = false) { it.copy(partPivotX = v) }
              }
              RigCompactSlider(
                label = "Pivot Y",
                valueText = "${(selectedBone.partPivotY * 100).roundToInt()}%",
                value = selectedBone.partPivotY,
                range = 0f..1f,
              ) { v ->
                updateBone(selectedBone.id, recordUndo = false, syncChildren = false) { it.copy(partPivotY = v) }
              }
            }
          }

          RigEditorTab.RIG -> {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                IconButton(
                  onClick = {
                    val p = selectedBone
                    val newId = "b_${UUID.randomUUID().toString().take(6)}"
                    val newNode = CustomRigEngine.createConnectedChildBone(
                      parent = p,
                      id = newId,
                      name = "Bone ${rigDef.bones.size + 1}",
                      lengthNorm = 0.14f,
                      layerOrder = p.layerOrder,
                      connectedToParent = true,
                    )
                    commitRig(rigDef.copy(bones = rigDef.bones + newNode), recordUndo = true)
                    selectedBoneId = newId
                  },
                  modifier = Modifier.testTag("rig_add_bone"),
                ) {
                  Icon(Icons.Default.Add, contentDescription = "Add connected child bone", tint = EmeraldAudio)
                }
                IconButton(onClick = { renameText = selectedBone.name; showRenameDialog = true }) {
                  Icon(Icons.Default.DriveFileRenameOutline, contentDescription = "Rename bone", tint = CyanElectric, modifier = Modifier.size(18.dp))
                }
                IconButton(
                  enabled = rigDef.bones.size > 1,
                  onClick = {
                    val delId = selectedBone.id
                    val remapped = rigDef.bones
                      .filterNot { it.id == delId }
                      .map { if (it.parentId == delId) it.copy(parentId = selectedBone.parentId) else it }
                    commitRig(rigDef.copy(bones = remapped), recordUndo = true)
                    selectedBoneId = remapped.firstOrNull()?.id
                  },
                  modifier = Modifier.testTag("rig_delete_bone"),
                ) {
                  Icon(Icons.Default.DeleteOutline, contentDescription = "Delete bone", tint = if (rigDef.bones.size > 1) RoseAlert else TextSecondary)
                }
                Box {
                  TextButton(onClick = { showParentMenu = true }) {
                    val pName = rigDef.bones.firstOrNull { it.id == selectedBone.parentId }?.name ?: "Root"
                    Text("P: $pName ▾", fontSize = 11.sp, color = TextPrimary, maxLines = 1)
                  }
                  DropdownMenu(expanded = showParentMenu, onDismissRequest = { showParentMenu = false }, containerColor = StudioSurfaceElevated) {
                    DropdownMenuItem(
                      text = { Text("None (Root)", color = TextPrimary, fontSize = 12.sp) },
                      onClick = { showParentMenu = false; updateBone(selectedBone.id, recordUndo = true) { it.copy(parentId = null) } },
                    )
                    val blockedIds = CustomRigEngine.collectDescendantIds(rigDef.bones, selectedBone.id) + selectedBone.id
                    rigDef.bones.filterNot { it.id in blockedIds }.forEach { cand ->
                      DropdownMenuItem(
                        text = { Text(cand.name, color = TextPrimary, fontSize = 12.sp) },
                        onClick = { showParentMenu = false; updateBone(selectedBone.id, recordUndo = true) { it.copy(parentId = cand.id) } },
                      )
                    }
                  }
                }
                Box {
                  TextButton(onClick = { showRoleMenu = true }) {
                    Text("Role: ${selectedBone.standardRole?.label ?: "Free"} ▾", fontSize = 11.sp, color = VioletRig, maxLines = 1)
                  }
                  DropdownMenu(expanded = showRoleMenu, onDismissRequest = { showRoleMenu = false }, containerColor = StudioSurfaceElevated) {
                    DropdownMenuItem(
                      text = { Text("Free (Custom Sway)", color = TextPrimary, fontSize = 12.sp) },
                      onClick = { showRoleMenu = false; updateBone(selectedBone.id, recordUndo = true) { it.copy(standardRole = null) } },
                    )
                    BoneId.entries.forEach { role ->
                      DropdownMenuItem(
                        text = { Text(role.label, color = TextPrimary, fontSize = 12.sp) },
                        onClick = { showRoleMenu = false; updateBone(selectedBone.id, recordUndo = true) { it.copy(standardRole = role) } },
                      )
                    }
                  }
                }
                if (selectedBone.parentId != null) {
                  FilterChip(
                    selected = selectedBone.connectedToParent,
                    onClick = {
                      updateBone(selectedBone.id, recordUndo = true, syncChildren = false) {
                        it.copy(connectedToParent = !it.connectedToParent)
                      }
                    },
                    label = {
                      Text(if (selectedBone.connectedToParent) "Connected" else "Offset", fontSize = 10.sp)
                    },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldAudio.copy(alpha = 0.3f), selectedLabelColor = TextPrimary),
                    modifier = Modifier.testTag("rig_connected_toggle"),
                  )
                }
              }
              RigCompactSlider(
                label = "Influence",
                valueText = "${(selectedBone.influenceNorm * 100).roundToInt()}%",
                value = selectedBone.influenceNorm,
                range = 0.02f..0.70f,
              ) { v ->
                updateBone(selectedBone.id, recordUndo = false, syncChildren = false) { it.copy(influenceNorm = v) }
              }
              if (selectedBone.parentId != null && selectedBone.standardRole == null) {
                RigCompactSlider(
                  label = "Sway°",
                  valueText = "${selectedBone.swayAmountDeg.roundToInt()}°",
                  value = selectedBone.swayAmountDeg,
                  range = 0f..35f,
                ) { v ->
                  updateBone(selectedBone.id, recordUndo = false, syncChildren = false) { it.copy(swayAmountDeg = v) }
                }
                RigCompactSlider(
                  label = "Sway Spd",
                  valueText = "${"%.1f".format(selectedBone.swaySpeed)}x",
                  value = selectedBone.swaySpeed,
                  range = 0f..3f,
                ) { v ->
                  updateBone(selectedBone.id, recordUndo = false, syncChildren = false) { it.copy(swaySpeed = v) }
                }
              }
            }
          }

          RigEditorTab.POSE -> {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                RigTestPose.entries.forEach { p ->
                  FilterChip(
                    selected = testPose == p,
                    onClick = { testPose = p },
                    label = { Text(p.label, fontSize = 10.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = EmeraldAudio.copy(alpha = 0.25f),
                      selectedLabelColor = EmeraldAudio,
                    ),
                  )
                }
                TextButton(onClick = { testRotOffsets = emptyMap(); testPose = RigTestPose.REST }) {
                  Text("Reset", color = AmberKeyframe, fontSize = 11.sp)
                }
                if (viewZoom != 1f || viewPan != Offset.Zero) {
                  IconButton(onClick = { viewZoom = 1f; viewPan = Offset.Zero }) {
                    Icon(Icons.Default.RestartAlt, contentDescription = "Reset zoom", tint = CyanElectric, modifier = Modifier.size(18.dp))
                  }
                }
              }
              val curAng = testRotOffsets[selectedBone.id] ?: 0f
              RigCompactSlider(
                label = "Bend",
                valueText = "${curAng.roundToInt()}°",
                value = curAng,
                range = -150f..150f,
              ) { v ->
                testRotOffsets = testRotOffsets + (selectedBone.id to v)
              }
            }
          }
        }
      }
    }
  }

  if (showRenameDialog && selectedBone != null) {
    AlertDialog(
      onDismissRequest = { showRenameDialog = false },
      containerColor = StudioSurfaceElevated,
      title = { Text("Rename Bone", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold) },
      text = {
        OutlinedTextField(
          value = renameText,
          onValueChange = { renameText = it },
          singleLine = true,
          label = { Text("Bone Name") },
        )
      },
      confirmButton = {
        TextButton(onClick = {
          val n = renameText.trim().ifBlank { selectedBone.name }
          updateBone(selectedBone.id, recordUndo = true) { it.copy(name = n) }
          showRenameDialog = false
        }) { Text("Save", color = EmeraldAudio) }
      },
      dismissButton = {
        TextButton(onClick = { showRenameDialog = false }) { Text("Cancel", color = TextSecondary) }
      },
    )
  }

  if (showSaveDialog) {
    val trimmed = saveName.trim()
    val hasConflict = trimmed.isNotEmpty() && CustomCharacterRepository.hasNameConflict(
      list = existingCharacters,
      name = trimmed,
      excludeId = initialTemplate?.id,
    )
    val canSave = trimmed.isNotEmpty() && !hasConflict && (saveIncludeSide || saveIncludeFront)
    AlertDialog(
      onDismissRequest = { showSaveDialog = false },
      containerColor = StudioSurfaceElevated,
      title = { Text("Save Custom Rig (Dual-View)", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = saveName,
            onValueChange = { saveName = it },
            singleLine = true,
            isError = hasConflict,
            label = { Text("Unique Character Name") },
            supportingText = if (hasConflict) {
              { Text("Name already used — choose a unique name", color = RoseAlert, fontSize = 10.sp) }
            } else null,
          )
          OutlinedTextField(
            value = saveRole,
            onValueChange = { saveRole = it },
            singleLine = true,
            label = { Text("Role / Tag") },
          )
          Text("Include Views:", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
              selected = saveIncludeSide,
              onClick = { saveIncludeSide = !saveIncludeSide },
              label = { Text("Side / 3/4", fontSize = 11.sp) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = CyanElectric,
                selectedLabelColor = StudioVoid,
              ),
            )
            FilterChip(
              selected = saveIncludeFront,
              onClick = { saveIncludeFront = !saveIncludeFront },
              label = { Text("Front View", fontSize = 11.sp) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = VioletRig,
                selectedLabelColor = TextPrimary,
              ),
            )
          }
          if (!saveIncludeSide && !saveIncludeFront) {
            Text("Select at least one view to save", color = RoseAlert, fontSize = 10.sp)
          }
          Text(
            if (rigDef.isActive()) "Ready to animate on Stage, Timeline & Export!" else "Tip: Upload a Body PNG or attach a Part PNG before adding to stage.",
            color = if (rigDef.isActive()) EmeraldAudio else AmberKeyframe,
            fontSize = 11.sp,
          )
        }
      },
      confirmButton = {
        Button(
          enabled = canSave,
          onClick = {
            val tpl = buildFinalTemplate(saveName, saveRole, saveIncludeSide, saveIncludeFront)
            showSaveDialog = false
            onSaveAndImport(tpl, true)
          },
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldAudio, contentColor = StudioVoid),
        ) { Text("Save & Add", fontWeight = FontWeight.Bold) }
      },
      dismissButton = {
        Row {
          TextButton(
            enabled = canSave,
            onClick = {
              val tpl = buildFinalTemplate(saveName, saveRole, saveIncludeSide, saveIncludeFront)
              showSaveDialog = false
              onSaveAndImport(tpl, false)
            },
          ) { Text("Save Only", color = if (canSave) CyanElectric else TextSecondary) }
          TextButton(onClick = { showSaveDialog = false }) { Text("Cancel", color = TextSecondary) }
        }
      },
    )
  }
}

@Composable
private fun RigCompactSlider(
  label: String,
  valueText: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
) {
  Row(modifier = Modifier.fillMaxWidth().height(34.dp), verticalAlignment = Alignment.CenterVertically) {
    Text(label, color = TextSecondary, fontSize = 10.sp, modifier = Modifier.width(52.dp))
    Slider(
      value = value.coerceIn(range.start, range.endInclusive),
      onValueChange = onValueChange,
      valueRange = range,
      colors = SliderDefaults.colors(thumbColor = CyanElectric, activeTrackColor = CyanElectric),
      modifier = Modifier.weight(1f),
    )
    Text(valueText, color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(42.dp))
  }
}
