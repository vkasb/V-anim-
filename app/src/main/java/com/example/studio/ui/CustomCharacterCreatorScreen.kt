package com.example.studio.ui

import android.graphics.Canvas
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.ZoomOutMap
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studio.data.CustomCharacterRepository
import com.example.studio.model.BoneId
import com.example.studio.model.CharacterAction
import com.example.studio.model.CustomBoneAttachment
import com.example.studio.model.CustomCharacterTemplate
import com.example.studio.model.CustomCreatorKind
import com.example.studio.model.CustomPartAttachment
import com.example.studio.model.FacialExpression
import com.example.studio.model.LowerBodyAction
import com.example.studio.model.MouthShape
import com.example.studio.model.SpriteSlot
import com.example.studio.model.UpperBodyAction
import com.example.studio.rig.ChromaToonsRigEngine
import com.example.studio.rig.VectorCharacterRenderer
import com.example.studio.timeline.TimelineAndCameraMath
import com.example.ui.theme.AmberKeyframe
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldAudio
import com.example.ui.theme.RoseAlert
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
import kotlin.math.roundToInt

private enum class CreatorPreviewPose(val label: String, val action: CharacterAction) {
  IDLE("Idle", CharacterAction.IDLE),
  WALK("Walk", CharacterAction.WALK),
  PALTHI("Palthi", CharacterAction.SIT),
  WAVE("Wave", CharacterAction.WAVE),
  TALK("Talk", CharacterAction.TALKING),
}

private enum class CreatorControlTab(val label: String, val icon: ImageVector) {
  MOVE("Move", Icons.Default.OpenWith),
  SIZE("Size", Icons.Default.ZoomOutMap),
  PIVOT("Pivot", Icons.Default.Tune),
  LAYER("Layer", Icons.Default.Layers),
  BONES("Bones", Icons.Default.AccessibilityNew),
}

private enum class CreatorBoneSubTool(val label: String) {
  MOVE("Move"),
  ROTATE("Rotate"),
  PART("Part"),
}

private fun matchingSlotForBone(bone: BoneId): SpriteSlot? = when (bone) {
  BoneId.HEAD, BoneId.NECK -> SpriteSlot.HEAD
  BoneId.TORSO -> SpriteSlot.TORSO
  BoneId.UPPER_ARM_L -> SpriteSlot.UPPER_ARM_L
  BoneId.LOWER_ARM_L -> SpriteSlot.LOWER_ARM_L
  BoneId.HAND_L -> SpriteSlot.HAND_L
  BoneId.UPPER_ARM_R -> SpriteSlot.UPPER_ARM_R
  BoneId.LOWER_ARM_R -> SpriteSlot.LOWER_ARM_R
  BoneId.HAND_R -> SpriteSlot.HAND_R
  BoneId.UPPER_LEG_L -> SpriteSlot.UPPER_LEG_L
  BoneId.LOWER_LEG_L -> SpriteSlot.LOWER_LEG_L
  BoneId.FOOT_L -> SpriteSlot.FOOT_L
  BoneId.UPPER_LEG_R -> SpriteSlot.UPPER_LEG_R
  BoneId.LOWER_LEG_R -> SpriteSlot.LOWER_LEG_R
  BoneId.FOOT_R -> SpriteSlot.FOOT_R
}

private data class BaseRigChoice(val label: String, val presetId: String?)

private fun baseChoicesFor(kind: CustomCreatorKind): List<BaseRigChoice> = when (kind) {
  CustomCreatorKind.ANIMAL -> listOf(
    BaseRigChoice("Lion", "wild_lion"),
    BaseRigChoice("Elephant", "wild_elephant"),
    BaseRigChoice("Cow", "dom_cow"),
    BaseRigChoice("Dog", "dom_dog"),
    BaseRigChoice("Horse", "dom_horse"),
    BaseRigChoice("Blank Rig", null),
  )
  CustomCreatorKind.BIRD -> listOf(
    BaseRigChoice("Peacock", "bird_peacock"),
    BaseRigChoice("Parrot", "bird_parrot"),
    BaseRigChoice("Eagle", "bird_eagle"),
    BaseRigChoice("Crow", "bird_crow"),
    BaseRigChoice("Duck", "bird_duck"),
    BaseRigChoice("Blank Rig", null),
  )
  else -> listOf(
    BaseRigChoice("Standard", "aadmi"),
    BaseRigChoice("Woman", "mahila"),
    BaseRigChoice("Kid", "ladka"),
    BaseRigChoice("Tribe", "tribe_spiky"),
    BaseRigChoice("Chibi", "park_aarav"),
    BaseRigChoice("Blank Rig", null),
  )
}

/**
 * No-Scroll dedicated Custom Character Creator workspace.
 * - Top bar `≡` button morphs into `✕` to open/close the Base Template & Body Parts drawer.
 * - Top bar `⋮` menu houses Mirror, Hide/Show, Remove PNG, Reset, Front/3-4 View, and Bones toggle.
 * - Fixed central live rig canvas stays visible while compact bottom tabs (Move / Size / Pivot / Layer)
 *   show only 2-3 precision controls at a time with zero vertical scrolling.
 */
@Composable
fun CustomCharacterCreatorScreen(
  initialTemplate: CustomCharacterTemplate?,
  initialKind: CustomCreatorKind = CustomCreatorKind.HUMAN,
  onSaveAndImport: (CustomCharacterTemplate, Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var draft by remember(initialTemplate?.id, initialKind) {
    mutableStateOf(
      initialTemplate ?: CustomCharacterTemplate(
        name = "My ${initialKind.label}",
        roleTag = initialKind.label,
        categoryKind = initialKind,
        baseTemplateId = initialKind.defaultPresetId,
      ),
    )
  }
  val undoStack = remember { mutableStateListOf<CustomCharacterTemplate>() }
  val redoStack = remember { mutableStateListOf<CustomCharacterTemplate>() }
  var isDirty by remember { mutableStateOf(false) }

  var isPartsDrawerOpen by remember { mutableStateOf(false) }
  var showOverflowMenu by remember { mutableStateOf(false) }
  var activeSlot by remember { mutableStateOf(SpriteSlot.HEAD) }
  var activeTab by remember { mutableStateOf(CreatorControlTab.MOVE) }
  var isBottomExpanded by remember { mutableStateOf(true) }
  var boneSubTool by remember { mutableStateOf(CreatorBoneSubTool.MOVE) }
  var boneAxisIsY by remember { mutableStateOf(false) }
  var showBoneMenu by remember { mutableStateOf(false) }
  var customBoneSizeIsScale by remember { mutableStateOf(false) }
  var selectedBoneId by remember { mutableStateOf(BoneId.HEAD) }
  var selectedCustomBoneId by remember { mutableStateOf<String?>(null) }
  var showAddCustomBoneDialog by remember { mutableStateOf(false) }
  var newBoneName by remember { mutableStateOf("") }
  var newBoneParent by remember { mutableStateOf(BoneId.TORSO) }
  var showBones by remember { mutableStateOf(true) }
  var previewPose by remember { mutableStateOf(CreatorPreviewPose.IDLE) }
  var animTimeMs by remember { mutableLongStateOf(0L) }
  var showSaveDialog by remember { mutableStateOf(false) }
  var showDiscardDialog by remember { mutableStateOf(false) }
  var saveName by remember(draft.id) { mutableStateOf(draft.name) }
  var saveRole by remember(draft.id) { mutableStateOf(draft.roleTag) }
  var statusToast by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(previewPose) {
    val start = System.currentTimeMillis()
    while (true) {
      if (previewPose == CreatorPreviewPose.IDLE) {
        animTimeMs = 0L
        delay(220L)
      } else {
        animTimeMs = System.currentTimeMillis() - start
        delay(32L)
      }
    }
  }

  LaunchedEffect(activeSlot) {
    if (activeSlot == SpriteSlot.DHOTI_LEGS_SEATED) {
      previewPose = CreatorPreviewPose.PALTHI
    }
  }

  LaunchedEffect(statusToast) {
    if (statusToast != null) {
      delay(2200L)
      statusToast = null
    }
  }

  fun pushHistory(newDraft: CustomCharacterTemplate, recordUndo: Boolean = true) {
    if (newDraft == draft) return
    if (recordUndo) {
      if (undoStack.size >= 30) undoStack.removeAt(0)
      undoStack.add(draft)
      redoStack.clear()
    }
    draft = newDraft
    isDirty = true
  }

  fun partFor(slot: SpriteSlot): CustomPartAttachment =
    draft.parts.firstOrNull { it.slot == slot } ?: CustomPartAttachment(slot = slot)

  fun updatePart(slot: SpriteSlot, recordUndo: Boolean = true, transform: (CustomPartAttachment) -> CustomPartAttachment) {
    val updated = transform(partFor(slot))
    val newList = draft.parts.filterNot { it.slot == slot } + updated
    pushHistory(draft.copy(parts = newList), recordUndo = recordUndo)
  }

  fun updateCustomBone(boneId: String, recordUndo: Boolean = true, transform: (CustomBoneAttachment) -> CustomBoneAttachment) {
    val updated = draft.customBones.map { if (it.id == boneId) transform(it) else it }
    pushHistory(draft.copy(customBones = updated), recordUndo = recordUndo)
  }

  fun updateStandardBoneOffset(bone: BoneId, dx: Float = 0f, dy: Float = 0f, recordUndo: Boolean = true) {
    val curX = draft.boneXOffsets[bone] ?: 0f
    val curY = draft.boneYOffsets[bone] ?: 0f
    val nextX = (curX + dx).coerceIn(-0.45f, 0.45f)
    val nextY = (curY + dy).coerceIn(-0.45f, 0.45f)
    val mapX = draft.boneXOffsets.toMutableMap().apply {
      if (kotlin.math.abs(nextX) < 0.002f) remove(bone) else put(bone, nextX)
    }
    val mapY = draft.boneYOffsets.toMutableMap().apply {
      if (kotlin.math.abs(nextY) < 0.002f) remove(bone) else put(bone, nextY)
    }
    pushHistory(draft.copy(boneXOffsets = mapX, boneYOffsets = mapY), recordUndo = recordUndo)
  }

  fun resetStandardBoneOffset(bone: BoneId) {
    pushHistory(
      draft.copy(
        boneXOffsets = draft.boneXOffsets - bone,
        boneYOffsets = draft.boneYOffsets - bone,
      ),
      recordUndo = true,
    )
  }

  val latestDraft by rememberUpdatedState(draft)
  val activePart = partFor(activeSlot)
  val activeCustomBone = draft.customBones.firstOrNull { it.id == selectedCustomBoneId }
  val isBoneEditMode = activeTab == CreatorControlTab.BONES
  val baseChoices = remember(draft.categoryKind) { baseChoicesFor(draft.categoryKind) }

  val photoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      val slotToBind = activeSlot
      scope.launch {
        val savedPath = withContext(Dispatchers.IO) {
          CustomCharacterRepository.importPartPng(context, uri, slotToBind)
        }
        if (savedPath != null) {
          updatePart(slotToBind, recordUndo = true) {
            it.copy(imagePath = savedPath, visible = true)
          }
          statusToast = "${slotToBind.label} PNG imported"
        } else {
          statusToast = "Could not load image"
        }
      }
    }
  }

  val customBonePhotoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    val targetId = selectedCustomBoneId ?: return@rememberLauncherForActivityResult
    if (uri != null) {
      scope.launch {
        val savedPath = withContext(Dispatchers.IO) {
          CustomCharacterRepository.importCustomBonePng(context, uri, targetId)
        }
        if (savedPath != null) {
          updateCustomBone(targetId, recordUndo = true) {
            it.copy(imagePath = savedPath, visible = true)
          }
          statusToast = "Custom bone PNG imported"
        } else {
          statusToast = "Could not load image"
        }
      }
    }
  }

  fun handleBack() {
    when {
      isPartsDrawerOpen -> isPartsDrawerOpen = false
      isDirty -> showDiscardDialog = true
      else -> onDismiss()
    }
  }

  BackHandler { handleBack() }

  Surface(
    color = StudioVoid,
    modifier = Modifier
      .fillMaxSize()
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // ─── Slim Top Bar with ≡ ⇄ ✕ Drawer Toggle & ⋮ Options Menu ────────────
      Surface(color = StudioSurface, tonalElevation = 4.dp) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = { isPartsDrawerOpen = !isPartsDrawerOpen },
            modifier = Modifier.testTag("creator_menu_toggle"),
          ) {
            Icon(
              if (isPartsDrawerOpen) Icons.Default.Close else Icons.Default.Menu,
              contentDescription = if (isPartsDrawerOpen) "Close Parts Menu" else "Open Parts Menu",
              tint = if (isPartsDrawerOpen) RoseAlert else CyanElectric,
              modifier = Modifier.size(24.dp),
            )
          }

          Column(modifier = Modifier.weight(1f)) {
            Text(
              "${draft.categoryKind.label} Creator",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              "Part: ${activeSlot.label}",
              fontSize = 10.sp,
              color = AmberKeyframe,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          IconButton(
            onClick = {
              if (undoStack.isNotEmpty()) {
                redoStack.add(draft)
                draft = undoStack.removeAt(undoStack.lastIndex)
              }
            },
            enabled = undoStack.isNotEmpty(),
            modifier = Modifier.testTag("creator_undo_button"),
          ) {
            Icon(
              Icons.AutoMirrored.Filled.Undo,
              contentDescription = "Undo",
              tint = if (undoStack.isNotEmpty()) TextPrimary else TextSecondary.copy(alpha = 0.35f),
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            onClick = {
              if (redoStack.isNotEmpty()) {
                undoStack.add(draft)
                draft = redoStack.removeAt(redoStack.lastIndex)
              }
            },
            enabled = redoStack.isNotEmpty(),
            modifier = Modifier.testTag("creator_redo_button"),
          ) {
            Icon(
              Icons.AutoMirrored.Filled.Redo,
              contentDescription = "Redo",
              tint = if (redoStack.isNotEmpty()) TextPrimary else TextSecondary.copy(alpha = 0.35f),
              modifier = Modifier.size(20.dp),
            )
          }

          Button(
            onClick = {
              saveName = draft.name
              saveRole = draft.roleTag
              showSaveDialog = true
            },
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAudio, contentColor = StudioVoid),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier.testTag("creator_save_button"),
          ) {
            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(3.dp))
            Text("Save", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }

          Box {
            IconButton(
              onClick = { showOverflowMenu = true },
              modifier = Modifier.testTag("creator_overflow_menu"),
            ) {
              Icon(Icons.Default.MoreVert, contentDescription = "More Options", tint = TextPrimary)
            }
            DropdownMenu(
              expanded = showOverflowMenu,
              onDismissRequest = { showOverflowMenu = false },
            ) {
              DropdownMenuItem(
                text = { Text(if (draft.defaultFrontView) "Switch to 3/4 View" else "Switch to Front View") },
                leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null) },
                onClick = {
                  showOverflowMenu = false
                  pushHistory(draft.copy(defaultFrontView = !draft.defaultFrontView))
                },
              )
              DropdownMenuItem(
                text = { Text(if (showBones) "Hide Bone Guides" else "Show Bone Guides") },
                leadingIcon = { Icon(Icons.Default.GridOn, contentDescription = null) },
                onClick = {
                  showOverflowMenu = false
                  showBones = !showBones
                },
              )
              val opposite = activeSlot.oppositeSide()
              if (opposite != null && activePart.hasCustomPng()) {
                DropdownMenuItem(
                  text = { Text("Mirror to ${opposite.label}") },
                  leadingIcon = { Icon(Icons.Default.Flip, contentDescription = null) },
                  onClick = {
                    showOverflowMenu = false
                    val mirrored = activePart.mirroredFor(opposite)
                    pushHistory(draft.copy(parts = draft.parts.filterNot { it.slot == opposite } + mirrored))
                    statusToast = "Mirrored to ${opposite.label}"
                  },
                )
              }
              DropdownMenuItem(
                text = { Text(if (activePart.visible) "Hide ${activeSlot.label}" else "Show ${activeSlot.label}") },
                leadingIcon = {
                  Icon(
                    if (activePart.visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = null,
                  )
                },
                onClick = {
                  showOverflowMenu = false
                  updatePart(activeSlot) { it.copy(visible = !it.visible) }
                },
              )
              if (activePart.hasCustomPng()) {
                DropdownMenuItem(
                  text = { Text("Remove PNG", color = RoseAlert) },
                  leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = RoseAlert) },
                  onClick = {
                    showOverflowMenu = false
                    updatePart(activeSlot) { it.copy(imagePath = null) }
                  },
                )
              }
              DropdownMenuItem(
                text = { Text("Reset Part Alignment") },
                leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null) },
                onClick = {
                  showOverflowMenu = false
                  val (dx, dy) = activeSlot.defaultPivot()
                  updatePart(activeSlot) {
                    it.copy(
                      scale = 1.0f, rotationDeg = 0f, offsetXNorm = 0f, offsetYNorm = 0f,
                      pivotX = dx, pivotY = dy, flipH = false, layerOffset = 0,
                    )
                  }
                },
              )
              HorizontalDivider()
              DropdownMenuItem(
                text = { Text("Close Creator", color = RoseAlert) },
                leadingIcon = { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = RoseAlert) },
                onClick = {
                  showOverflowMenu = false
                  if (isDirty) showDiscardDialog = true else onDismiss()
                },
              )
            }
          }
        }
      }

      // ─── Central Live Preview Stage + Overlay Parts Drawer ─────────────────
      Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxSize()) {
          // Checkerboard Interactive Canvas
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .padding(6.dp)
              .clip(RoundedCornerShape(14.dp))
              .border(1.dp, StudioSurfaceHighest, RoundedCornerShape(14.dp))
              .pointerInput(activeSlot, activeTab, selectedBoneId, selectedCustomBoneId) {
                detectTransformGestures { _, pan, zoom, rotation ->
                  if (pan == Offset.Zero && zoom == 1f && rotation == 0f) return@detectTransformGestures
                  fun wrapDeg(deg: Float): Float {
                    var a = deg
                    while (a > 180f) a -= 360f
                    while (a < -180f) a += 360f
                    return a
                  }
                  val canvasH = size.height.coerceAtLeast(1).toFloat()
                  val curDraft = latestDraft
                  if (activeTab == CreatorControlTab.BONES) {
                    val cbId = selectedCustomBoneId
                    if (cbId != null) {
                      val boneNormDiv = canvasH * 0.36f
                      val updatedBones = curDraft.customBones.map { cb ->
                        if (cb.id != cbId) cb else {
                          cb.copy(
                            offsetXNorm = (cb.offsetXNorm + pan.x / boneNormDiv).coerceIn(-2.5f, 2.5f),
                            offsetYNorm = (cb.offsetYNorm + pan.y / boneNormDiv).coerceIn(-2.5f, 2.5f),
                            lengthNorm = (cb.lengthNorm * zoom).coerceIn(0.03f, 1.2f),
                            scale = if (cb.hasCustomPng()) (cb.scale * zoom).coerceIn(0.15f, 12.0f) else cb.scale,
                            angleDeg = wrapDeg(cb.angleDeg + rotation),
                          )
                        }
                      }
                      pushHistory(curDraft.copy(customBones = updatedBones), recordUndo = false)
                    } else {
                      val charH = canvasH * 0.80f
                      val nextX = ((curDraft.boneXOffsets[selectedBoneId] ?: 0f) + pan.x / charH).coerceIn(-0.45f, 0.45f)
                      val nextY = ((curDraft.boneYOffsets[selectedBoneId] ?: 0f) + pan.y / charH).coerceIn(-0.45f, 0.45f)
                      val mapX = curDraft.boneXOffsets.toMutableMap().apply {
                        if (kotlin.math.abs(nextX) < 0.002f) remove(selectedBoneId) else put(selectedBoneId, nextX)
                      }
                      val mapY = curDraft.boneYOffsets.toMutableMap().apply {
                        if (kotlin.math.abs(nextY) < 0.002f) remove(selectedBoneId) else put(selectedBoneId, nextY)
                      }
                      var nextParts = curDraft.parts
                      val matchingSlot = SpriteSlot.entries.firstOrNull { it.boneId == selectedBoneId }
                      if (matchingSlot != null && (zoom != 1f || rotation != 0f)) {
                        val curPart = curDraft.parts.firstOrNull { it.slot == matchingSlot } ?: CustomPartAttachment(slot = matchingSlot)
                        val updPart = curPart.copy(
                          scale = (curPart.scale * zoom).coerceIn(0.15f, 12.0f),
                          rotationDeg = wrapDeg(curPart.rotationDeg + rotation),
                        )
                        nextParts = curDraft.parts.filterNot { it.slot == matchingSlot } + updPart
                      }
                      pushHistory(
                        curDraft.copy(boneXOffsets = mapX, boneYOffsets = mapY, parts = nextParts),
                        recordUndo = false,
                      )
                    }
                  } else {
                    val normDiv = canvasH * 0.38f
                    val curPart = curDraft.parts.firstOrNull { it.slot == activeSlot } ?: CustomPartAttachment(slot = activeSlot)
                    val upd = curPart.copy(
                      offsetXNorm = (curPart.offsetXNorm + pan.x / normDiv).coerceIn(-2.5f, 2.5f),
                      offsetYNorm = (curPart.offsetYNorm + pan.y / normDiv).coerceIn(-2.5f, 2.5f),
                      scale = (curPart.scale * zoom).coerceIn(0.15f, 12.0f),
                      rotationDeg = wrapDeg(curPart.rotationDeg + rotation),
                    )
                    pushHistory(curDraft.copy(parts = curDraft.parts.filterNot { it.slot == activeSlot } + upd), recordUndo = false)
                  }
                }
              },
          ) {
            val style = remember(draft) { draft.toRigStyle() }
            ComposeCanvas(modifier = Modifier.fillMaxSize()) {
              val tile = 22f
              val cols = (size.width / tile).toInt() + 1
              val rows = (size.height / tile).toInt() + 1
              for (r in 0..rows) {
                for (c in 0..cols) {
                  val light = (r + c) % 2 == 0
                  drawRect(
                    color = if (light) Color(0xFF1E293B) else Color(0xFF141C2B),
                    topLeft = Offset(c * tile, r * tile),
                    size = Size(tile, tile),
                  )
                }
              }

              val nc: Canvas = drawContext.canvas.nativeCanvas
              val charH = size.height * 0.80f
              val anchorX = size.width * 0.5f
              val anchorY = size.height * 0.89f

              val rawPose = if (previewPose == CreatorPreviewPose.PALTHI) {
                ChromaToonsRigEngine.evaluateDualBodyPose(
                  fullAction = CharacterAction.IDLE,
                  fullElapsedMs = animTimeMs,
                  upperAction = UpperBodyAction.IDLE_REST,
                  upperElapsedMs = animTimeMs,
                  lowerAction = LowerBodyAction.SIT_PALTHI,
                  lowerElapsedMs = animTimeMs,
                  speakingEnergy = 0f,
                  isFrontView = draft.defaultFrontView,
                )
              } else {
                ChromaToonsRigEngine.evaluateProceduralPose(
                  action = previewPose.action,
                  elapsedInActionMs = animTimeMs,
                  speakingEnergy = 0f,
                  isFrontView = draft.defaultFrontView,
                )
              }
              val pose = ChromaToonsRigEngine.adaptPoseForCreature(rawPose, style.bodyForm, style.creatureSpecies)
              val isBlinking = previewPose != CreatorPreviewPose.IDLE && (animTimeMs % 2400L) in 0L..165L
              val mouthShape = if (previewPose == CreatorPreviewPose.TALK) {
                TimelineAndCameraMath.evaluateSyntheticTalkingMouth(animTimeMs)
              } else MouthShape.CLOSED

              val rig = ChromaToonsRigEngine.computeWorldSkeleton(
                pose = pose,
                anchorX = anchorX,
                anchorY = anchorY,
                charHeightPx = charH,
                rootRotationDeg = 0f,
                flipX = false,
                flipY = false,
                expression = if (previewPose == CreatorPreviewPose.TALK) FacialExpression.TALKING else FacialExpression.HAPPY,
                mouthShape = mouthShape,
                isBlinking = isBlinking,
                bodyForm = style.bodyForm,
                creatureSpecies = style.creatureSpecies,
                bodyBuild = style.bodyBuild,
                isElder = false,
                timeMs = animTimeMs,
                boneXOffsets = draft.boneXOffsets,
                boneYOffsets = draft.boneYOffsets,
                isFrontView = draft.defaultFrontView,
                widthFactor = style.widthFactor,
                enableSecondarySway = previewPose != CreatorPreviewPose.IDLE,
                isSeatedPalthi = previewPose == CreatorPreviewPose.PALTHI,
              )

              VectorCharacterRenderer.drawCharacter(
                canvas = nc,
                rig = rig,
                style = style,
                charHeightPx = charH,
                opacity = 1f,
                anchorX = anchorX,
                anchorY = anchorY,
                showIkHandles = false,
              )

              if (showBones || isBoneEditMode) {
                VectorCharacterRenderer.drawBoneGuidesOverlay(
                  canvas = nc,
                  rig = rig,
                  charHeightPx = charH,
                  selectedSlot = if (isBoneEditMode) null else activeSlot,
                  selectedPart = if (isBoneEditMode) null else activePart,
                  selectedBoneOverride = if (isBoneEditMode && selectedCustomBoneId == null) selectedBoneId else null,
                  customBones = draft.customBones,
                  selectedCustomBoneId = if (isBoneEditMode) selectedCustomBoneId else null,
                )
              }
            }

            // Minimal View Pill + Active PNG Status (positioned below top X slider)
            Surface(
              color = StudioVoid.copy(alpha = 0.72f),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.align(Alignment.TopEnd).padding(top = 48.dp, end = 8.dp),
            ) {
              Text(
                if (draft.defaultFrontView) "Front" else "3/4 View",
                fontSize = 10.sp,
                color = CyanElectric,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
              )
            }

            // Stage-style Collapsible 4-Way Move D-Pad + Top X & Side Y Sliders
            run {
              val cb = if (isBoneEditMode) activeCustomBone else null
              val isCustomBoneTarget = cb != null
              val isStdBoneTarget = isBoneEditMode && cb == null
              val isPivotTarget = !isBoneEditMode && activeTab == CreatorControlTab.PIVOT

              val targetLabel = when {
                cb != null -> cb.name
                isStdBoneTarget -> selectedBoneId.label
                isPivotTarget -> "${activeSlot.label} Pivot"
                else -> activeSlot.label
              }
              val curX = when {
                cb != null -> cb.offsetXNorm
                isStdBoneTarget -> draft.boneXOffsets[selectedBoneId] ?: 0f
                isPivotTarget -> activePart.pivotX
                else -> activePart.offsetXNorm
              }
              val curY = when {
                cb != null -> cb.offsetYNorm
                isStdBoneTarget -> draft.boneYOffsets[selectedBoneId] ?: 0f
                isPivotTarget -> activePart.pivotY
                else -> activePart.offsetYNorm
              }
              val xRange = when {
                cb != null -> -0.6f..0.6f
                isStdBoneTarget -> -0.45f..0.45f
                isPivotTarget -> 0f..1f
                else -> -2.5f..2.5f
              }
              val yRange = xRange
              val accent = if (isCustomBoneTarget) AmberKeyframe else if (isStdBoneTarget) VioletRig else CyanElectric

              CanvasPositionControlsOverlay(
                targetLabel = targetLabel,
                xValue = curX,
                yValue = curY,
                xRange = xRange,
                yRange = yRange,
                accentColor = accent,
                stepPresets = if (isPivotTarget || isStdBoneTarget || isCustomBoneTarget) {
                  listOf("S" to 0.005f, "M" to 0.015f, "L" to 0.04f)
                } else {
                  listOf("S" to 0.005f, "M" to 0.02f, "L" to 0.06f)
                },
                testTagPrefix = "creator_canvas",
                onSetX = { nx ->
                  when {
                    cb != null -> updateCustomBone(cb.id, recordUndo = false) { b ->
                      b.copy(offsetXNorm = nx.coerceIn(xRange.start, xRange.endInclusive))
                    }
                    isStdBoneTarget -> updateStandardBoneOffset(selectedBoneId, dx = nx - curX, recordUndo = false)
                    isPivotTarget -> updatePart(activeSlot, recordUndo = false) { p ->
                      p.copy(pivotX = nx.coerceIn(0f, 1f))
                    }
                    else -> updatePart(activeSlot, recordUndo = false) { p ->
                      p.copy(offsetXNorm = nx.coerceIn(-2.5f, 2.5f))
                    }
                  }
                },
                onSetY = { ny ->
                  when {
                    cb != null -> updateCustomBone(cb.id, recordUndo = false) { b ->
                      b.copy(offsetYNorm = ny.coerceIn(yRange.start, yRange.endInclusive))
                    }
                    isStdBoneTarget -> updateStandardBoneOffset(selectedBoneId, dy = ny - curY, recordUndo = false)
                    isPivotTarget -> updatePart(activeSlot, recordUndo = false) { p ->
                      p.copy(pivotY = ny.coerceIn(0f, 1f))
                    }
                    else -> updatePart(activeSlot, recordUndo = false) { p ->
                      p.copy(offsetYNorm = ny.coerceIn(-2.5f, 2.5f))
                    }
                  }
                },
                onNudge = { dx, dy ->
                  when {
                    cb != null -> updateCustomBone(cb.id, recordUndo = true) { b ->
                      b.copy(
                        offsetXNorm = (b.offsetXNorm + dx).coerceIn(xRange.start, xRange.endInclusive),
                        offsetYNorm = (b.offsetYNorm + dy).coerceIn(yRange.start, yRange.endInclusive),
                      )
                    }
                    isStdBoneTarget -> updateStandardBoneOffset(selectedBoneId, dx = dx, dy = dy, recordUndo = true)
                    isPivotTarget -> updatePart(activeSlot, recordUndo = true) { p ->
                      p.copy(
                        pivotX = (p.pivotX + dx).coerceIn(0f, 1f),
                        pivotY = (p.pivotY + dy).coerceIn(0f, 1f),
                      )
                    }
                    else -> updatePart(activeSlot, recordUndo = true) { p ->
                      p.copy(
                        offsetXNorm = (p.offsetXNorm + dx).coerceIn(-2.5f, 2.5f),
                        offsetYNorm = (p.offsetYNorm + dy).coerceIn(-2.5f, 2.5f),
                      )
                    }
                  }
                },
                onReset = {
                  when {
                    cb != null -> updateCustomBone(cb.id, recordUndo = true) { b ->
                      b.copy(offsetXNorm = 0f, offsetYNorm = 0f)
                    }
                    isStdBoneTarget -> resetStandardBoneOffset(selectedBoneId)
                    isPivotTarget -> updatePart(activeSlot, recordUndo = true) { p ->
                      p.copy(pivotX = 0.5f, pivotY = 0.5f)
                    }
                    else -> updatePart(activeSlot, recordUndo = true) { p ->
                      p.copy(offsetXNorm = 0f, offsetYNorm = 0f)
                    }
                  }
                },
              )
            }

            androidx.compose.animation.AnimatedVisibility(
              visible = statusToast != null,
              enter = fadeIn(spring()),
              exit = fadeOut(spring()),
              modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp),
            ) {
              Surface(color = EmeraldAudio, shape = RoundedCornerShape(20.dp)) {
                Text(
                  statusToast.orEmpty(),
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = StudioVoid,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
              }
            }
          }

          // Compact Pose Preview Strip (Idle / Walk / Wave / Talk)
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            CreatorPreviewPose.entries.forEach { pose ->
              FilterChip(
                selected = previewPose == pose,
                onClick = { previewPose = pose },
                label = { Text(pose.label, fontSize = 10.sp) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = CyanElectric,
                  selectedLabelColor = StudioVoid,
                ),
                modifier = Modifier.weight(1f).testTag("creator_pose_${pose.name.lowercase()}"),
              )
            }
          }
        }

        // Scrim + Slide-in Parts & Base Template Drawer (opened by ≡, closed by ✕ or tap)
        androidx.compose.animation.AnimatedVisibility(
          visible = isPartsDrawerOpen,
          enter = fadeIn(),
          exit = fadeOut(),
        ) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(Color.Black.copy(alpha = 0.52f))
              .clickable { isPartsDrawerOpen = false },
          )
        }
        androidx.compose.animation.AnimatedVisibility(
          visible = isPartsDrawerOpen,
          enter = slideInHorizontally(spring()) { -it },
          exit = slideOutHorizontally(spring()) { -it },
        ) {
          Surface(
            color = StudioSurface,
            tonalElevation = 8.dp,
            shape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp),
            modifier = Modifier.width(250.dp).fillMaxHeight(),
          ) {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text("Base Template", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = VioletRig)
              baseChoices.chunked(2).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                  rowItems.forEach { choice ->
                    FilterChip(
                      selected = draft.baseTemplateId == choice.presetId,
                      onClick = {
                        pushHistory(draft.copy(baseTemplateId = choice.presetId))
                        isPartsDrawerOpen = false
                      },
                      label = { Text(choice.label, fontSize = 10.sp, maxLines = 1) },
                      colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VioletRig,
                        selectedLabelColor = StudioVoid,
                      ),
                      modifier = Modifier.weight(1f),
                    )
                  }
                  if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                }
              }

              HorizontalDivider(color = StudioSurfaceHighest)
              Text("Select Body Part", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CyanElectric)

              listOf("Head & Face", "Body", "Arms", "Legs").forEach { group ->
                Text(group, fontSize = 10.sp, color = TextSecondary, modifier = Modifier.padding(top = 4.dp))
                SpriteSlot.entries.filter { it.groupLabel == group }.forEach { slot ->
                  val p = partFor(slot)
                  val isSel = activeSlot == slot
                  val dotColor = when {
                    !p.visible -> RoseAlert
                    p.hasCustomPng() -> CyanElectric
                    else -> TextSecondary.copy(alpha = 0.45f)
                  }
                  Surface(
                    color = if (isSel) StudioSurfaceHighest else StudioSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                      .fillMaxWidth()
                      .clickable {
                        activeSlot = slot
                        isPartsDrawerOpen = false
                      }
                      .testTag("creator_slot_${slot.name.lowercase()}"),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dotColor))
                        Text(
                          slot.label,
                          fontSize = 12.sp,
                          color = if (isSel) CyanElectric else TextPrimary,
                          fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                        )
                      }
                      Text(
                        when {
                          !p.visible -> "Hidden"
                          p.hasCustomPng() -> "PNG"
                          else -> "Base"
                        },
                        fontSize = 9.sp,
                        color = dotColor,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      // ─── Fixed Zero-Scroll Bottom Control Bar (4 Tabs + Direct Import PNG) ──
      Surface(color = StudioSurface, tonalElevation = 6.dp) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          // Compact Tab Row + Quick Import PNG button
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Row(
              modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              CreatorControlTab.entries.forEach { tab ->
                FilterChip(
                  selected = isBottomExpanded && activeTab == tab,
                  onClick = {
                    activeTab = tab
                    isBottomExpanded = true
                  },
                  label = { Text(tab.label, fontSize = 10.sp, maxLines = 1, softWrap = false) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = if (tab == CreatorControlTab.BONES) VioletRig else CyanElectric,
                    selectedLabelColor = StudioVoid,
                  ),
                  modifier = Modifier.testTag("creator_tab_${tab.name.lowercase()}"),
                )
              }
            }
            IconButton(
              onClick = { isBottomExpanded = !isBottomExpanded },
              modifier = Modifier.testTag("creator_panel_toggle"),
            ) {
              Icon(
                if (isBottomExpanded) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                contentDescription = if (isBottomExpanded) "Collapse controls" else "Expand controls",
                tint = TextSecondary,
                modifier = Modifier.size(20.dp),
              )
            }
            IconButton(
              onClick = {
                val request = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                if (isBoneEditMode && selectedCustomBoneId != null) {
                  customBonePhotoPicker.launch(request)
                } else {
                  photoPicker.launch(request)
                }
              },
              modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(EmeraldAudio)
                .testTag("creator_import_part_png"),
            ) {
              Icon(
                Icons.Default.AddPhotoAlternate,
                contentDescription = if (isBoneEditMode && selectedCustomBoneId != null) "Import Custom Bone PNG" else "Import Part PNG",
                tint = StudioVoid,
                modifier = Modifier.size(20.dp),
              )
            }
          }

          // Active Tab Controls (one compact function visible at a time)
          if (isBottomExpanded) when (activeTab) {
            CreatorControlTab.MOVE -> {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  CreatorCompactSlider("X", "${(activePart.offsetXNorm * 100).roundToInt()}", activePart.offsetXNorm, -2.5f..2.5f) {
                    updatePart(activeSlot, recordUndo = false) { p -> p.copy(offsetXNorm = it) }
                  }
                  CreatorCompactSlider("Y", "${(activePart.offsetYNorm * 100).roundToInt()}", activePart.offsetYNorm, -2.5f..2.5f) {
                    updatePart(activeSlot, recordUndo = false) { p -> p.copy(offsetYNorm = it) }
                  }
                }
                // Precision nudge buttons
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  IconButton(onClick = { updatePart(activeSlot) { it.copy(offsetYNorm = (it.offsetYNorm - 0.02f).coerceIn(-2.5f, 2.5f)) } }) {
                    Icon(Icons.Default.ArrowUpward, contentDescription = "Move Up", tint = TextPrimary, modifier = Modifier.size(18.dp))
                  }
                  Row {
                    IconButton(onClick = { updatePart(activeSlot) { it.copy(offsetXNorm = (it.offsetXNorm - 0.02f).coerceIn(-2.5f, 2.5f)) } }) {
                      Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Move Left", tint = TextPrimary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { updatePart(activeSlot) { it.copy(offsetXNorm = (it.offsetXNorm + 0.02f).coerceIn(-2.5f, 2.5f)) } }) {
                      Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Move Right", tint = TextPrimary, modifier = Modifier.size(18.dp))
                    }
                  }
                  IconButton(onClick = { updatePart(activeSlot) { it.copy(offsetYNorm = (it.offsetYNorm + 0.02f).coerceIn(-2.5f, 2.5f)) } }) {
                    Icon(Icons.Default.ArrowDownward, contentDescription = "Move Down", tint = TextPrimary, modifier = Modifier.size(18.dp))
                  }
                }
              }
            }
            CreatorControlTab.SIZE -> {
              CreatorCompactSlider("Scale", "${"%.2f".format(activePart.scale)}x", activePart.scale, 0.15f..12.0f) {
                updatePart(activeSlot, recordUndo = false) { p -> p.copy(scale = it) }
              }
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                  CreatorCompactSlider("Rotate", "${activePart.rotationDeg.roundToInt()}°", activePart.rotationDeg, -180f..180f) {
                    updatePart(activeSlot, recordUndo = false) { p -> p.copy(rotationDeg = it) }
                  }
                }
                FilterChip(
                  selected = activePart.flipH,
                  onClick = { updatePart(activeSlot) { it.copy(flipH = !it.flipH) } },
                  label = { Text("Flip H", fontSize = 10.sp) },
                  modifier = Modifier.testTag("creator_flip_part_h"),
                )
              }
            }
            CreatorControlTab.PIVOT -> {
              CreatorCompactSlider("Pivot X", "${"%.2f".format(activePart.pivotX)}", activePart.pivotX, 0f..1f) {
                updatePart(activeSlot, recordUndo = false) { p -> p.copy(pivotX = it) }
              }
              CreatorCompactSlider("Pivot Y", "${"%.2f".format(activePart.pivotY)}", activePart.pivotY, 0f..1f) {
                updatePart(activeSlot, recordUndo = false) { p -> p.copy(pivotY = it) }
              }
            }
            CreatorControlTab.LAYER -> {
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                  selected = activePart.layerOffset < 0,
                  onClick = { updatePart(activeSlot) { it.copy(layerOffset = -2) } },
                  label = { Text("Behind", fontSize = 10.sp) },
                  modifier = Modifier.weight(1f),
                )
                FilterChip(
                  selected = activePart.layerOffset == 0,
                  onClick = { updatePart(activeSlot) { it.copy(layerOffset = 0) } },
                  label = { Text("Default", fontSize = 10.sp) },
                  modifier = Modifier.weight(1f),
                )
                FilterChip(
                  selected = activePart.layerOffset > 0,
                  onClick = { updatePart(activeSlot) { it.copy(layerOffset = 3) } },
                  label = { Text("Front (+3)", fontSize = 10.sp) },
                  modifier = Modifier.weight(1f),
                )
              }
              CreatorCompactSlider("Order", "${activePart.layerOffset}", activePart.layerOffset.toFloat(), -4f..4f, steps = 7) {
                updatePart(activeSlot, recordUndo = false) { p -> p.copy(layerOffset = it.roundToInt()) }
              }
            }
            CreatorControlTab.BONES -> {
              // Row 1: Compact Bone Selector dropdown + Single-function pills (Move / Rotate / Part)
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Box {
                  FilterChip(
                    selected = false,
                    onClick = { showBoneMenu = true },
                    label = {
                      val labelTxt = activeCustomBone?.name ?: selectedBoneId.label
                      Text(
                        "$labelTxt ▾",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (activeCustomBone != null) AmberKeyframe else VioletRig,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    },
                    modifier = Modifier.testTag("creator_bone_selector"),
                  )
                  DropdownMenu(
                    expanded = showBoneMenu,
                    onDismissRequest = { showBoneMenu = false },
                    containerColor = StudioSurfaceElevated,
                  ) {
                    DropdownMenuItem(
                      text = { Text("+ Add Custom Bone", color = EmeraldAudio, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                      onClick = {
                        showBoneMenu = false
                        newBoneName = "Bone ${draft.customBones.size + 1}"
                        newBoneParent = selectedBoneId
                        showAddCustomBoneDialog = true
                      },
                    )
                    if (draft.customBones.isNotEmpty()) {
                      HorizontalDivider()
                      draft.customBones.forEach { cb ->
                        DropdownMenuItem(
                          text = {
                            Text(
                              "★ ${cb.name}",
                              color = if (selectedCustomBoneId == cb.id) AmberKeyframe else TextPrimary,
                              fontSize = 12.sp,
                              fontWeight = if (selectedCustomBoneId == cb.id) FontWeight.Bold else FontWeight.Normal,
                            )
                          },
                          onClick = {
                            selectedCustomBoneId = cb.id
                            showBoneMenu = false
                          },
                        )
                      }
                    }
                    HorizontalDivider()
                    BoneId.entries.forEach { bone ->
                      DropdownMenuItem(
                        text = {
                          Text(
                            bone.label,
                            color = if (selectedCustomBoneId == null && selectedBoneId == bone) VioletRig else TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = if (selectedCustomBoneId == null && selectedBoneId == bone) FontWeight.Bold else FontWeight.Normal,
                          )
                        },
                        onClick = {
                          selectedCustomBoneId = null
                          selectedBoneId = bone
                          showBoneMenu = false
                        },
                      )
                    }
                  }
                }

                IconButton(
                  onClick = {
                    newBoneName = "Bone ${draft.customBones.size + 1}"
                    newBoneParent = selectedBoneId
                    showAddCustomBoneDialog = true
                  },
                  modifier = Modifier.testTag("creator_add_custom_bone"),
                ) {
                  Icon(Icons.Default.Add, contentDescription = "Add custom bone", tint = EmeraldAudio, modifier = Modifier.size(18.dp))
                }

                Row(
                  modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  CreatorBoneSubTool.entries.forEach { sub ->
                    FilterChip(
                      selected = boneSubTool == sub,
                      onClick = { boneSubTool = sub },
                      label = { Text(sub.label, fontSize = 10.sp, maxLines = 1) },
                      colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (activeCustomBone != null) AmberKeyframe else VioletRig,
                        selectedLabelColor = StudioVoid,
                      ),
                      modifier = Modifier.testTag("creator_bone_sub_${sub.name.lowercase()}"),
                    )
                  }
                }
              }

              // Row 2: ONLY the active bone function (compact single row!)
              when (boneSubTool) {
                CreatorBoneSubTool.MOVE -> {
                  val curX = activeCustomBone?.offsetXNorm ?: (draft.boneXOffsets[selectedBoneId] ?: 0f)
                  val curY = activeCustomBone?.offsetYNorm ?: (draft.boneYOffsets[selectedBoneId] ?: 0f)
                  val step = 0.015f
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                  ) {
                    IconButton(
                      onClick = {
                        if (activeCustomBone != null) {
                          updateCustomBone(activeCustomBone.id) { b -> b.copy(offsetXNorm = (b.offsetXNorm - step).coerceIn(-0.6f, 0.6f)) }
                        } else updateStandardBoneOffset(selectedBoneId, dx = -step)
                      },
                      modifier = Modifier.testTag("creator_bone_left"),
                    ) {
                      Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Bone Left", tint = VioletRig, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                      onClick = {
                        if (activeCustomBone != null) {
                          updateCustomBone(activeCustomBone.id) { b -> b.copy(offsetYNorm = (b.offsetYNorm - step).coerceIn(-0.6f, 0.6f)) }
                        } else updateStandardBoneOffset(selectedBoneId, dy = -step)
                      },
                      modifier = Modifier.testTag("creator_bone_up"),
                    ) {
                      Icon(Icons.Default.ArrowUpward, contentDescription = "Bone Up", tint = VioletRig, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                      onClick = {
                        if (activeCustomBone != null) {
                          updateCustomBone(activeCustomBone.id) { b -> b.copy(offsetYNorm = (b.offsetYNorm + step).coerceIn(-0.6f, 0.6f)) }
                        } else updateStandardBoneOffset(selectedBoneId, dy = step)
                      },
                      modifier = Modifier.testTag("creator_bone_down"),
                    ) {
                      Icon(Icons.Default.ArrowDownward, contentDescription = "Bone Down", tint = VioletRig, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                      onClick = {
                        if (activeCustomBone != null) {
                          updateCustomBone(activeCustomBone.id) { b -> b.copy(offsetXNorm = (b.offsetXNorm + step).coerceIn(-0.6f, 0.6f)) }
                        } else updateStandardBoneOffset(selectedBoneId, dx = step)
                      },
                      modifier = Modifier.testTag("creator_bone_right"),
                    ) {
                      Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Bone Right", tint = VioletRig, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                      onClick = {
                        if (activeCustomBone != null) {
                          updateCustomBone(activeCustomBone.id) { b -> b.copy(offsetXNorm = 0f, offsetYNorm = 0f) }
                        } else resetStandardBoneOffset(selectedBoneId)
                      },
                      modifier = Modifier.testTag("creator_bone_reset"),
                    ) {
                      Icon(Icons.Default.Refresh, contentDescription = "Reset Bone", tint = TextPrimary, modifier = Modifier.size(16.dp))
                    }
                    FilterChip(
                      selected = !boneAxisIsY,
                      onClick = { boneAxisIsY = false },
                      label = { Text("X", fontSize = 10.sp) },
                    )
                    FilterChip(
                      selected = boneAxisIsY,
                      onClick = { boneAxisIsY = true },
                      label = { Text("Y", fontSize = 10.sp) },
                    )
                    val axisVal = if (boneAxisIsY) curY else curX
                    Slider(
                      value = axisVal.coerceIn(-0.45f, 0.45f),
                      onValueChange = { next ->
                        if (activeCustomBone != null) {
                          updateCustomBone(activeCustomBone.id, recordUndo = false) { b ->
                            if (boneAxisIsY) b.copy(offsetYNorm = next) else b.copy(offsetXNorm = next)
                          }
                        } else {
                          if (boneAxisIsY) updateStandardBoneOffset(selectedBoneId, dy = next - curY, recordUndo = false)
                          else updateStandardBoneOffset(selectedBoneId, dx = next - curX, recordUndo = false)
                        }
                      },
                      valueRange = -0.45f..0.45f,
                      colors = SliderDefaults.colors(thumbColor = VioletRig, activeTrackColor = VioletRig),
                      modifier = Modifier.weight(1f),
                    )
                  }
                }

                CreatorBoneSubTool.ROTATE -> {
                  val targetSlot = matchingSlotForBone(selectedBoneId)
                  val curDeg = if (activeCustomBone != null) {
                    activeCustomBone.angleDeg
                  } else if (targetSlot != null) {
                    partFor(targetSlot).rotationDeg
                  } else 0f
                  fun applyDeg(nextDeg: Float, recordUndo: Boolean) {
                    val wrapped = com.example.studio.rig.CustomRigEngine.wrapDeg(nextDeg)
                    if (activeCustomBone != null) {
                      updateCustomBone(activeCustomBone.id, recordUndo = recordUndo) { b -> b.copy(angleDeg = wrapped) }
                    } else if (targetSlot != null) {
                      updatePart(targetSlot, recordUndo = recordUndo) { p -> p.copy(rotationDeg = wrapped) }
                    }
                  }
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                  ) {
                    TextButton(onClick = { applyDeg(curDeg - 15f, true) }) {
                      Text("-15°", color = CyanElectric, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { applyDeg(curDeg - 1f, true) }) {
                      Text("-1°", color = TextPrimary, fontSize = 11.sp)
                    }
                    Slider(
                      value = curDeg.coerceIn(-180f, 180f),
                      onValueChange = { applyDeg(it, false) },
                      valueRange = -180f..180f,
                      colors = SliderDefaults.colors(thumbColor = AmberKeyframe, activeTrackColor = AmberKeyframe),
                      modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { applyDeg(curDeg + 1f, true) }) {
                      Text("+1°", color = TextPrimary, fontSize = 11.sp)
                    }
                    TextButton(onClick = { applyDeg(curDeg + 15f, true) }) {
                      Text("+15°", color = CyanElectric, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                  }
                }

                CreatorBoneSubTool.PART -> {
                  if (activeCustomBone != null) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                      IconButton(
                        onClick = { customBonePhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.testTag("creator_custom_bone_png"),
                      ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Bone PNG", tint = EmeraldAudio, modifier = Modifier.size(18.dp))
                      }
                      IconButton(onClick = { updateCustomBone(activeCustomBone.id) { b -> b.copy(flipH = !b.flipH) } }) {
                        Icon(Icons.Default.Flip, contentDescription = "Flip bone PNG", tint = TextPrimary, modifier = Modifier.size(18.dp))
                      }
                      IconButton(onClick = { updateCustomBone(activeCustomBone.id) { b -> b.copy(visible = !b.visible) } }) {
                        Icon(
                          if (activeCustomBone.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                          contentDescription = "Toggle bone visibility",
                          tint = CyanElectric,
                          modifier = Modifier.size(18.dp),
                        )
                      }
                      IconButton(onClick = { updateCustomBone(activeCustomBone.id) { b -> b.copy(layerOffset = if (b.layerOffset < 0) 1 else -1) } }) {
                        Icon(Icons.Default.Layers, contentDescription = "Front/Behind", tint = AmberKeyframe, modifier = Modifier.size(18.dp))
                      }
                      IconButton(
                        onClick = {
                          pushHistory(draft.copy(customBones = draft.customBones.filterNot { it.id == activeCustomBone.id }))
                          selectedCustomBoneId = null
                          statusToast = "Custom bone removed"
                        },
                        modifier = Modifier.testTag("creator_delete_custom_bone"),
                      ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete custom bone", tint = RoseAlert, modifier = Modifier.size(18.dp))
                      }
                      FilterChip(
                        selected = !customBoneSizeIsScale,
                        onClick = { customBoneSizeIsScale = false },
                        label = { Text("Len", fontSize = 10.sp) },
                      )
                      FilterChip(
                        selected = customBoneSizeIsScale,
                        onClick = { customBoneSizeIsScale = true },
                        label = { Text("Size", fontSize = 10.sp) },
                      )
                      if (customBoneSizeIsScale) {
                        Slider(
                          value = activeCustomBone.scale.coerceIn(0.15f, 12.0f),
                          onValueChange = { v -> updateCustomBone(activeCustomBone.id, recordUndo = false) { b -> b.copy(scale = v) } },
                          valueRange = 0.15f..12.0f,
                          modifier = Modifier.weight(1f),
                        )
                      } else {
                        Slider(
                          value = activeCustomBone.lengthNorm.coerceIn(0.03f, 1.2f),
                          onValueChange = { v -> updateCustomBone(activeCustomBone.id, recordUndo = false) { b -> b.copy(lengthNorm = v) } },
                          valueRange = 0.03f..1.2f,
                          modifier = Modifier.weight(1f),
                        )
                      }
                    }
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Box(modifier = Modifier.weight(1f)) {
                        CreatorCompactSlider("Sway°", "${activeCustomBone.swayAmountDeg.roundToInt()}°", activeCustomBone.swayAmountDeg, 0f..35f) { v ->
                          updateCustomBone(activeCustomBone.id, recordUndo = false) { b -> b.copy(swayAmountDeg = v) }
                        }
                      }
                      Box(modifier = Modifier.weight(1f)) {
                        CreatorCompactSlider("Speed", "${"%.1f".format(activeCustomBone.swaySpeed)}x", activeCustomBone.swaySpeed, 0f..3f) { v ->
                          updateCustomBone(activeCustomBone.id, recordUndo = false) { b -> b.copy(swaySpeed = v) }
                        }
                      }
                    }
                  } else {
                    val slot = matchingSlotForBone(selectedBoneId)
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Text(
                        if (slot != null) "Attached slot: ${slot.label}" else "Standard joint",
                        fontSize = 10.sp,
                        color = TextSecondary,
                        modifier = Modifier.weight(1f),
                      )
                      if (slot != null) {
                        FilterChip(
                          selected = false,
                          onClick = {
                            activeSlot = slot
                            activeTab = CreatorControlTab.SIZE
                          },
                          label = { Text("Edit Part", fontSize = 10.sp) },
                          colors = FilterChipDefaults.filterChipColors(containerColor = CyanElectric.copy(alpha = 0.2f), labelColor = CyanElectric),
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showSaveDialog) {
    AlertDialog(
      onDismissRequest = { showSaveDialog = false },
      title = { Text("Save Custom ${draft.categoryKind.label}", fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = saveName,
            onValueChange = { saveName = it },
            label = { Text("Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("creator_save_name_input"),
          )
          OutlinedTextField(
            value = saveRole,
            onValueChange = { saveRole = it },
            label = { Text("Role Tag (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val cleaned = draft.copy(
              name = saveName.trim().ifBlank { "Custom ${draft.categoryKind.label}" },
              roleTag = saveRole.trim().ifBlank { draft.categoryKind.label },
            )
            showSaveDialog = false
            onSaveAndImport(cleaned, true)
          },
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldAudio, contentColor = StudioVoid),
          modifier = Modifier.testTag("creator_confirm_save_import"),
        ) {
          Text("Save & Add")
        }
      },
      dismissButton = {
        TextButton(
          onClick = {
            val cleaned = draft.copy(
              name = saveName.trim().ifBlank { "Custom ${draft.categoryKind.label}" },
              roleTag = saveRole.trim().ifBlank { draft.categoryKind.label },
            )
            showSaveDialog = false
            onSaveAndImport(cleaned, false)
          },
        ) {
          Text("Save Only")
        }
      },
    )
  }

  if (showAddCustomBoneDialog) {
    AlertDialog(
      onDismissRequest = { showAddCustomBoneDialog = false },
      title = { Text("Add Custom Bone", fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = newBoneName,
            onValueChange = { newBoneName = it },
            label = { Text("Bone Name (e.g., Tail, Wing, Horn)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("creator_new_bone_name"),
          )
          Text("Attach to Parent Bone:", fontSize = 11.sp, color = TextSecondary)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            BoneId.entries.forEach { bone ->
              FilterChip(
                selected = newBoneParent == bone,
                onClick = { newBoneParent = bone },
                label = { Text(bone.label, fontSize = 10.sp) },
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val created = CustomBoneAttachment(
              name = newBoneName.trim().ifBlank { "Bone ${draft.customBones.size + 1}" },
              parentBone = newBoneParent,
            )
            pushHistory(draft.copy(customBones = draft.customBones + created), recordUndo = true)
            selectedCustomBoneId = created.id
            showBones = true
            showAddCustomBoneDialog = false
            statusToast = "${created.name} bone added"
          },
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldAudio, contentColor = StudioVoid),
          modifier = Modifier.testTag("creator_confirm_add_bone"),
        ) {
          Text("Add")
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddCustomBoneDialog = false }) {
          Text("Cancel")
        }
      },
    )
  }

  if (showDiscardDialog) {
    AlertDialog(
      onDismissRequest = { showDiscardDialog = false },
      title = { Text("Discard Changes?") },
      text = { Text("You have unsaved changes on this custom character.") },
      confirmButton = {
        TextButton(onClick = { showDiscardDialog = false; onDismiss() }) {
          Text("Discard", color = RoseAlert)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDiscardDialog = false }) {
          Text("Keep Editing")
        }
      },
    )
  }
}

@Composable
private fun CreatorCompactSlider(
  label: String,
  valueText: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  steps: Int = 0,
  onChange: (Float) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(label, fontSize = 10.sp, color = TextSecondary, modifier = Modifier.width(42.dp))
    Slider(
      value = value.coerceIn(range.start, range.endInclusive),
      onValueChange = onChange,
      valueRange = range,
      steps = steps,
      colors = SliderDefaults.colors(
        thumbColor = CyanElectric,
        activeTrackColor = CyanElectric,
        inactiveTrackColor = StudioSurfaceHighest,
      ),
      modifier = Modifier.weight(1f),
    )
    Text(
      valueText,
      fontSize = 10.sp,
      fontWeight = FontWeight.SemiBold,
      color = CyanElectric,
      modifier = Modifier.width(38.dp),
    )
  }
}
