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
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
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
import com.example.studio.model.CustomCharacterTemplate
import com.example.studio.model.CustomCreatorKind
import com.example.studio.model.CustomRigDefinition
import com.example.studio.model.CustomRigMode
import com.example.studio.model.LowerBodyAction
import com.example.studio.model.RigBoneNode
import com.example.studio.model.UpperBodyAction
import com.example.studio.rig.ChromaToonsRigEngine
import com.example.studio.rig.CustomRigEngine
import com.example.studio.rig.CustomSpriteSheetCache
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
import kotlin.math.hypot
import kotlin.math.roundToInt

private enum class RigEditorTab(val label: String, val icon: ImageVector) {
  MOVE("Move", Icons.Default.OpenWith),
  ROTATE("Rotate", Icons.Default.RotateRight),
  RIG("Rig", Icons.Default.AccountTree),
  PART("Part", Icons.Default.Layers),
  POSE("Pose", Icons.Default.TouchApp),
}

private enum class RigPartSliderMode(val label: String) {
  SCALE("Scale"),
  ROT("Rot"),
  LAYER("Layer"),
}

private enum class RigTestPose(val label: String) {
  REST("Rest"),
  WALK("Walk"),
  WAVE("Wave"),
  PALTHI("Palthi"),
  TALK("Talk"),
}

private enum class RigStarterKind(val label: String) {
  HUMAN("Human"),
  ANIMAL("Animal"),
  BIRD("Bird"),
  BLANK("Blank"),
}

/**
 * Dedicated standalone Custom Rig Editor where users upload a Full-Body PNG or individual
 * Multi-Part PNGs, drag/pinch-zoom to place custom parent-child bones directly on the artwork,
 * tune mesh influence radius, test live poses, and save directly into the character library.
 */
@Composable
fun CustomRigEditorScreen(
  initialTemplate: CustomCharacterTemplate? = null,
  onSaveAndImport: (CustomCharacterTemplate, addToStage: Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var rigDef by remember(initialTemplate?.id) {
    mutableStateOf(
      initialTemplate?.customRig?.takeIf { it.bones.isNotEmpty() }
        ?: CustomRigEngine.defaultStarterDefinition(CustomRigMode.FULL_BODY),
    )
  }
  val undoStack = remember { mutableStateListOf<CustomRigDefinition>() }
  val redoStack = remember { mutableStateListOf<CustomRigDefinition>() }
  var selectedBoneId by remember(initialTemplate?.id) {
    mutableStateOf(rigDef.bones.firstOrNull()?.id)
  }
  var activeTab by remember { mutableStateOf(RigEditorTab.MOVE) }
  var partSliderMode by remember { mutableStateOf(RigPartSliderMode.SCALE) }
  var moveAxisIsY by remember { mutableStateOf(false) }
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
  var toastMsg by remember { mutableStateOf<String?>(null) }

  val latestRigDef by rememberUpdatedState(rigDef)
  val latestSelectedBoneId by rememberUpdatedState(selectedBoneId)
  val latestActiveTab by rememberUpdatedState(activeTab)
  val latestViewZoom by rememberUpdatedState(viewZoom)
  val latestViewPan by rememberUpdatedState(viewPan)
  val latestFrame by rememberUpdatedState(lastFrame)
  val latestSolved by rememberUpdatedState(lastSolved)
  val latestTestRotOffsets by rememberUpdatedState(testRotOffsets)
  val latestIsAddTapMode by rememberUpdatedState(isAddTapMode)

  val selectedBone = rigDef.bones.firstOrNull { it.id == selectedBoneId }

  fun commitRig(next: CustomRigDefinition, recordUndo: Boolean = true) {
    if (next == rigDef) return
    if (recordUndo) {
      if (undoStack.size >= 30) undoStack.removeAt(0)
      undoStack.add(rigDef)
      redoStack.clear()
    }
    rigDef = next
  }

  fun updateBone(boneId: String, recordUndo: Boolean = false, syncChildren: Boolean = true, transform: (RigBoneNode) -> RigBoneNode) {
    val cur = latestRigDef
    val updated = cur.bones.map { if (it.id == boneId) transform(it) else it }
    val finalBones = if (syncChildren) CustomRigEngine.syncConnectedBoneChain(updated, boneId) else updated
    commitRig(cur.copy(bones = finalBones), recordUndo = recordUndo)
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
          CustomCharacterRepository.importCustomRigPng(context, uri, "fullbody")
        }
        if (saved != null) {
          commitRig(latestRigDef.copy(mode = CustomRigMode.FULL_BODY, fullBodyImagePath = saved), recordUndo = true)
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
    val targetId = latestSelectedBoneId ?: return@rememberLauncherForActivityResult
    if (uri != null) {
      scope.launch {
        val saved = withContext(Dispatchers.IO) {
          CustomCharacterRepository.importCustomRigPng(context, uri, "part_$targetId")
        }
        if (saved != null) {
          updateBone(targetId, recordUndo = true) { it.copy(partImagePath = saved, visible = true) }
          toastMsg = "Part PNG attached to bone"
        } else {
          toastMsg = "Could not load image"
        }
      }
    }
  }

  BackHandler { onDismiss() }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(StudioVoid)
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .navigationBarsPadding(),
  ) {
    // 1. Top Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(52.dp)
        .background(StudioSurface)
        .border(0.5.dp, StudioBorder)
        .padding(horizontal = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onDismiss, modifier = Modifier.testTag("rig_editor_close")) {
        Icon(Icons.Default.Close, contentDescription = "Close Custom Rig Editor", tint = RoseAlert)
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          "Custom Rig Editor",
          color = TextPrimary,
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          "${rigDef.mode.label} • ${rigDef.bones.size} bones",
          color = CyanElectric,
          fontSize = 10.sp,
          maxLines = 1,
        )
      }
      IconButton(
        enabled = undoStack.isNotEmpty(),
        onClick = {
          if (undoStack.isNotEmpty()) {
            redoStack.add(rigDef)
            rigDef = undoStack.removeAt(undoStack.lastIndex)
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
            rigDef = redoStack.removeAt(redoStack.lastIndex)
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
        onClick = { showSaveDialog = true },
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAudio, contentColor = StudioVoid),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.padding(end = 6.dp).testTag("rig_editor_save"),
      ) {
        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text("Save", fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }
    }

    // 2. Compact Mode & Upload Toolbar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(StudioSurfaceElevated)
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 8.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      CustomRigMode.entries.forEach { mode ->
        FilterChip(
          selected = rigDef.mode == mode,
          onClick = { commitRig(rigDef.copy(mode = mode), recordUndo = true) },
          label = { Text(mode.label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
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
          label = { Text("Starter ▾", fontSize = 11.sp) },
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
                  RigStarterKind.ANIMAL -> CustomRigEngine.defaultAnimalRigNodes()
                  RigStarterKind.BIRD -> CustomRigEngine.defaultBirdRigNodes()
                  RigStarterKind.BLANK -> CustomRigEngine.defaultBlankRigNodes()
                }
                testRotOffsets = emptyMap()
                commitRig(rigDef.copy(bones = bones), recordUndo = true)
                selectedBoneId = bones.firstOrNull()?.id
                toastMsg = "${starter.label} starter skeleton loaded"
              },
            )
          }
        }
      }

      FilterChip(
        selected = true,
        onClick = {
          val req = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
          if (rigDef.mode == CustomRigMode.FULL_BODY) fullBodyPicker.launch(req) else partPngPicker.launch(req)
        },
        leadingIcon = { Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp)) },
        label = {
          Text(
            if (rigDef.mode == CustomRigMode.FULL_BODY) "Upload Body PNG" else "Upload Part PNG",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
          )
        },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = CyanElectric.copy(alpha = 0.22f),
          selectedLabelColor = CyanElectric,
          selectedLeadingIconColor = CyanElectric,
        ),
        modifier = Modifier.testTag("rig_upload_png"),
      )

      FilterChip(
        selected = isAddTapMode,
        onClick = { isAddTapMode = !isAddTapMode },
        leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
        label = { Text(if (isAddTapMode) "Tap Canvas..." else "Tap-Add", fontSize = 11.sp) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = AmberKeyframe.copy(alpha = 0.25f),
          selectedLabelColor = AmberKeyframe,
          selectedLeadingIconColor = AmberKeyframe,
        ),
        modifier = Modifier.testTag("rig_tap_add_toggle"),
      )
    }

    // 3. Main Interactive Rig Canvas
    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(6.dp)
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
                // Single tap on empty canvas while Tap-Add mode is enabled -> spawn child bone
                if (!isMulti && !dragStarted && latestIsAddTapMode) {
                  val w = toWorld(downPos)
                  val f = latestFrame
                  val fw = f.width().coerceAtLeast(16f)
                  val fh = f.height().coerceAtLeast(16f)
                  val nx = ((w.x - f.left) / fw).coerceIn(0.02f, 0.98f)
                  val ny = ((w.y - f.top) / fh).coerceIn(0.02f, 0.98f)
                  val parentId = latestSelectedBoneId
                  val newId = "b_${UUID.randomUUID().toString().take(6)}"
                  val newNode = RigBoneNode(
                    id = newId,
                    name = "Bone ${latestRigDef.bones.size + 1}",
                    parentId = parentId,
                    startXNorm = nx,
                    startYNorm = ny,
                    endXNorm = nx,
                    endYNorm = (ny - 0.14f).coerceAtLeast(0.02f),
                    influenceNorm = 0.18f,
                    layerOrder = latestRigDef.bones.firstOrNull { it.id == parentId }?.layerOrder ?: 0,
                  )
                  commitRig(latestRigDef.copy(bones = latestRigDef.bones + newNode), recordUndo = true)
                  selectedBoneId = newId
                  isAddTapMode = false
                  toastMsg = "Added ${newNode.name}"
                }
                break
              }

              if (pressed.size >= 2) {
                isMulti = true
                val z = ev.calculateZoom()
                val pan = ev.calculatePan()
                val rot = ev.calculateRotation()
                val targetId = latestSelectedBoneId
                if (latestActiveTab == RigEditorTab.PART && targetId != null && (rot != 0f || abs(z - 1f) > 0.005f)) {
                  updateBone(targetId, recordUndo = false) { b ->
                    b.copy(
                      partScale = (b.partScale * z).coerceIn(0.15f, 12.0f),
                      partRotationDeg = CustomRigEngine.wrapDeg(b.partRotationDeg + rot),
                    )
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
                    handleRadiusPx = 46f / latestViewZoom.coerceAtLeast(0.6f),
                  )
                  when (val h = dragHit) {
                    is RigHitResult.StartHandle -> selectedBoneId = h.boneId
                    is RigHitResult.EndHandle -> selectedBoneId = h.boneId
                    is RigHitResult.BoneBody -> selectedBoneId = h.boneId
                    null -> Unit
                  }
                }

                if (dragStarted) {
                  val h = dragHit
                  if (h != null) {
                    val f = latestFrame
                    val fw = f.width().coerceAtLeast(16f)
                    val fh = f.height().coerceAtLeast(16f)
                    val z = latestViewZoom.coerceAtLeast(0.4f)
                    val wCur = toWorld(curPos)
                    if (latestActiveTab == RigEditorTab.POSE) {
                      val bId = when (h) {
                        is RigHitResult.StartHandle -> h.boneId
                        is RigHitResult.EndHandle -> h.boneId
                        is RigHitResult.BoneBody -> h.boneId
                      }
                      val sb = latestSolved[bId]
                      if (sb != null) {
                        val curAng = atan2(wCur.y - sb.worldStartY, wCur.x - sb.worldStartX) * (180f / PI.toFloat())
                        val restDeg = sb.restAngleRad * (180f / PI.toFloat())
                        val targetDeg = CustomRigEngine.wrapDeg(curAng - restDeg).coerceIn(-150f, 150f)
                        testRotOffsets = latestTestRotOffsets + (bId to targetDeg)
                      }
                    } else {
                      if (!undoSaved) {
                        undoSaved = true
                        if (undoStack.size >= 30) undoStack.removeAt(0)
                        undoStack.add(latestRigDef)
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
                    }
                    ev.changes.forEach { it.consume() }
                  } else if (delta != Offset.Zero) {
                    viewPan = Offset(
                      x = (latestViewPan.x + delta.x).coerceIn(-900f, 900f),
                      y = (latestViewPan.y + delta.y).coerceIn(-900f, 900f),
                    )
                    ev.changes.forEach { it.consume() }
                  }
                } else {
                  // Tap selection check on lift handled cleanly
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
          RigTestPose.WALK -> ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.WALK, animTimeMs, 0f, true)
          RigTestPose.WAVE -> ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.WAVE, animTimeMs, 0f, true)
          RigTestPose.TALK -> ChromaToonsRigEngine.evaluateProceduralPose(CharacterAction.TALKING, animTimeMs, 0.5f, true)
          RigTestPose.PALTHI -> ChromaToonsRigEngine.evaluateDualBodyPose(
            fullAction = CharacterAction.IDLE,
            fullElapsedMs = animTimeMs,
            upperAction = UpperBodyAction.IDLE_REST,
            upperElapsedMs = animTimeMs,
            lowerAction = LowerBodyAction.SIT_PALTHI,
            lowerElapsedMs = animTimeMs,
            isFrontView = true,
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
            "Upload Body PNG (or switch to Multi-Part)\nthen drag cyan/amber dots onto joints",
            color = TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          )
        }
      }

      selectedBone?.let { sb ->
        CanvasPositionControlsOverlay(
          targetLabel = if (activeTab == RigEditorTab.PART && sb.hasPartPng()) "${sb.name} (Part)" else sb.name,
          xValue = sb.startXNorm,
          yValue = sb.startYNorm,
          xRange = 0.01f..0.99f,
          yRange = 0.01f..0.99f,
          accentColor = if (activeTab == RigEditorTab.RIG) VioletRig else CyanElectric,
          stepPresets = listOf("S" to 0.005f, "M" to 0.015f, "L" to 0.04f),
          testTagPrefix = "rig_canvas",
          onSetX = { nx ->
            updateBone(sb.id, recordUndo = false) { CustomRigEngine.translateBone(it, nx - it.startXNorm, 0f) }
          },
          onSetY = { ny ->
            updateBone(sb.id, recordUndo = false) { CustomRigEngine.translateBone(it, 0f, ny - it.startYNorm) }
          },
          onNudge = { dx, dy ->
            updateBone(sb.id, recordUndo = true) { CustomRigEngine.translateBone(it, dx, dy) }
          },
          onReset = {
            updateBone(sb.id, recordUndo = true) { CustomRigEngine.translateBone(it, 0.50f - it.startXNorm, 0.50f - it.startYNorm) }
          },
        )
      }

      toastMsg?.let { msg ->
        Surface(
          color = StudioSurfaceElevated.copy(alpha = 0.94f),
          shape = RoundedCornerShape(99.dp),
          modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = 48.dp)
            .border(1.dp, CyanElectric.copy(alpha = 0.6f), RoundedCornerShape(99.dp)),
        ) {
          Text(msg, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
        }
      }
    }

    // 4. Compact Bottom Control Panel (One active function at a time + collapsible for max canvas space)
    HorizontalDivider(color = StudioBorder)
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(StudioSurface)
        .padding(horizontal = 8.dp, vertical = 4.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      // Single compact header bar: Bone selector pill + Function tabs + Collapse chevron
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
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
                    b.name,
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

        Row(
          modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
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

      if (isPanelExpanded && selectedBone != null) {
        when (activeTab) {
          RigEditorTab.MOVE -> {
            val step = 0.015f
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              IconButton(
                onClick = { updateBone(selectedBone.id, recordUndo = true) { CustomRigEngine.translateBone(it, -step, 0f) } },
                modifier = Modifier.testTag("rig_move_left"),
              ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Move bone left", tint = CyanElectric, modifier = Modifier.size(18.dp))
              }
              IconButton(
                onClick = { updateBone(selectedBone.id, recordUndo = true) { CustomRigEngine.translateBone(it, 0f, -step) } },
                modifier = Modifier.testTag("rig_move_up"),
              ) {
                Icon(Icons.Default.ArrowUpward, contentDescription = "Move bone up", tint = CyanElectric, modifier = Modifier.size(18.dp))
              }
              IconButton(
                onClick = { updateBone(selectedBone.id, recordUndo = true) { CustomRigEngine.translateBone(it, 0f, step) } },
                modifier = Modifier.testTag("rig_move_down"),
              ) {
                Icon(Icons.Default.ArrowDownward, contentDescription = "Move bone down", tint = CyanElectric, modifier = Modifier.size(18.dp))
              }
              IconButton(
                onClick = { updateBone(selectedBone.id, recordUndo = true) { CustomRigEngine.translateBone(it, step, 0f) } },
                modifier = Modifier.testTag("rig_move_right"),
              ) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Move bone right", tint = CyanElectric, modifier = Modifier.size(18.dp))
              }
              FilterChip(
                selected = !moveAxisIsY,
                onClick = { moveAxisIsY = false },
                label = { Text("X", fontSize = 10.sp) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = VioletRig, selectedLabelColor = TextPrimary),
              )
              FilterChip(
                selected = moveAxisIsY,
                onClick = { moveAxisIsY = true },
                label = { Text("Y", fontSize = 10.sp) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = VioletRig, selectedLabelColor = TextPrimary),
              )
              val axisVal = if (moveAxisIsY) selectedBone.startYNorm else selectedBone.startXNorm
              Slider(
                value = axisVal.coerceIn(0.01f, 0.99f),
                onValueChange = { next ->
                  val delta = next - axisVal
                  updateBone(selectedBone.id, recordUndo = false) {
                    if (moveAxisIsY) CustomRigEngine.translateBone(it, 0f, delta)
                    else CustomRigEngine.translateBone(it, delta, 0f)
                  }
                },
                valueRange = 0.01f..0.99f,
                colors = SliderDefaults.colors(thumbColor = CyanElectric, activeTrackColor = CyanElectric),
                modifier = Modifier.weight(1f),
              )
            }
          }

          RigEditorTab.ROTATE -> {
            val curDeg = CustomRigEngine.boneAngleDeg(selectedBone)
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              TextButton(
                onClick = { updateBone(selectedBone.id, recordUndo = true) { CustomRigEngine.rotateBoneBy(it, -15f) } },
                modifier = Modifier.testTag("rig_rot_m15"),
              ) { Text("-15°", color = CyanElectric, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
              TextButton(
                onClick = { updateBone(selectedBone.id, recordUndo = true) { CustomRigEngine.rotateBoneBy(it, -1f) } },
                modifier = Modifier.testTag("rig_rot_m1"),
              ) { Text("-1°", color = TextPrimary, fontSize = 11.sp) }
              Slider(
                value = curDeg.coerceIn(-180f, 180f),
                onValueChange = { target ->
                  updateBone(selectedBone.id, recordUndo = false) { CustomRigEngine.rotateBoneToAngle(it, target) }
                },
                valueRange = -180f..180f,
                colors = SliderDefaults.colors(thumbColor = AmberKeyframe, activeTrackColor = AmberKeyframe),
                modifier = Modifier.weight(1f),
              )
              TextButton(
                onClick = { updateBone(selectedBone.id, recordUndo = true) { CustomRigEngine.rotateBoneBy(it, 1f) } },
                modifier = Modifier.testTag("rig_rot_p1"),
              ) { Text("+1°", color = TextPrimary, fontSize = 11.sp) }
              TextButton(
                onClick = { updateBone(selectedBone.id, recordUndo = true) { CustomRigEngine.rotateBoneBy(it, 15f) } },
                modifier = Modifier.testTag("rig_rot_p15"),
              ) { Text("+15°", color = CyanElectric, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            }
          }

          RigEditorTab.RIG -> {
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
                  rigDef.bones.filter { it.id != selectedBone.id }.forEach { cand ->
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
                  Text(if (selectedBone.connectedToParent) "Connected (1-Pt)" else "Keep Offset", fontSize = 10.sp)
                },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldAudio.copy(alpha = 0.3f), selectedLabelColor = TextPrimary),
                modifier = Modifier.testTag("rig_connected_toggle"),
              )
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

          RigEditorTab.PART -> {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              IconButton(
                onClick = { partPngPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.testTag("rig_attach_part_png"),
              ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Attach or replace part PNG", tint = EmeraldAudio)
              }
              IconButton(onClick = { updateBone(selectedBone.id, recordUndo = true) { it.copy(partFlipH = !it.partFlipH) } }) {
                Icon(Icons.Default.Flip, contentDescription = "Flip part", tint = if (selectedBone.partFlipH) CyanElectric else TextSecondary)
              }
              IconButton(onClick = { updateBone(selectedBone.id, recordUndo = true) { it.copy(visible = !it.visible) } }) {
                Icon(if (selectedBone.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = "Toggle visibility", tint = TextPrimary)
              }
              if (selectedBone.hasPartPng()) {
                IconButton(onClick = { updateBone(selectedBone.id, recordUndo = true) { it.copy(partImagePath = null) } }) {
                  Icon(Icons.Default.DeleteOutline, contentDescription = "Remove part PNG", tint = RoseAlert)
                }
              }
              RigPartSliderMode.entries.forEach { sm ->
                FilterChip(
                  selected = partSliderMode == sm,
                  onClick = { partSliderMode = sm },
                  label = { Text(sm.label, fontSize = 10.sp) },
                  colors = FilterChipDefaults.filterChipColors(selectedContainerColor = VioletRig, selectedLabelColor = TextPrimary),
                )
              }
            }
            when (partSliderMode) {
              RigPartSliderMode.SCALE -> RigCompactSlider("Scale", "${"%.2f".format(selectedBone.partScale)}x", selectedBone.partScale, 0.15f..12.0f) { v ->
                updateBone(selectedBone.id, recordUndo = false) { it.copy(partScale = v) }
              }
              RigPartSliderMode.ROT -> RigCompactSlider("Rot", "${selectedBone.partRotationDeg.roundToInt()}°", selectedBone.partRotationDeg, -180f..180f) { v ->
                updateBone(selectedBone.id, recordUndo = false) { it.copy(partRotationDeg = v) }
              }
              RigPartSliderMode.LAYER -> RigCompactSlider("Layer", "${selectedBone.layerOrder}", selectedBone.layerOrder.toFloat(), -5f..8f) { v ->
                updateBone(selectedBone.id, recordUndo = false) { it.copy(layerOrder = v.roundToInt()) }
              }
            }
          }

          RigEditorTab.POSE -> {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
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
    AlertDialog(
      onDismissRequest = { showSaveDialog = false },
      containerColor = StudioSurfaceElevated,
      title = { Text("Save Custom Rig", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = saveName, onValueChange = { saveName = it }, singleLine = true, label = { Text("Character Name") })
          OutlinedTextField(value = saveRole, onValueChange = { saveRole = it }, singleLine = true, label = { Text("Role / Tag") })
          Text(
            if (rigDef.isActive()) "Ready to animate on Stage, Timeline & Export!" else "Tip: Upload a Body PNG or attach a Part PNG before adding to stage.",
            color = if (rigDef.isActive()) EmeraldAudio else AmberKeyframe,
            fontSize = 11.sp,
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val tpl = (initialTemplate ?: CustomCharacterTemplate(name = saveName)).copy(
              name = saveName.trim().ifBlank { "My Custom Rig" },
              roleTag = saveRole.trim().ifBlank { "Custom Rig" },
              categoryKind = initialTemplate?.categoryKind ?: CustomCreatorKind.HUMAN,
              baseTemplateId = null,
              customRig = rigDef,
              defaultFrontView = true,
            )
            showSaveDialog = false
            onSaveAndImport(tpl, true)
          },
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldAudio, contentColor = StudioVoid),
        ) { Text("Save & Add", fontWeight = FontWeight.Bold) }
      },
      dismissButton = {
        Row {
          TextButton(onClick = {
            val tpl = (initialTemplate ?: CustomCharacterTemplate(name = saveName)).copy(
              name = saveName.trim().ifBlank { "My Custom Rig" },
              roleTag = saveRole.trim().ifBlank { "Custom Rig" },
              categoryKind = initialTemplate?.categoryKind ?: CustomCreatorKind.HUMAN,
              baseTemplateId = null,
              customRig = rigDef,
              defaultFrontView = true,
            )
            showSaveDialog = false
            onSaveAndImport(tpl, false)
          }) { Text("Save Only", color = CyanElectric) }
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
