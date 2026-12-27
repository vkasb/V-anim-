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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Refresh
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
import com.example.studio.rig.CustomRigEngine
import com.example.studio.rig.EvaluatedRigWorld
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
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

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
  PART("Scale/Part"),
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
    BaseRigChoice("Blank", null),
  )
  CustomCreatorKind.BIRD -> listOf(
    BaseRigChoice("Peacock", "bird_peacock"),
    BaseRigChoice("Parrot", "bird_parrot"),
    BaseRigChoice("Eagle", "bird_eagle"),
    BaseRigChoice("Crow", "bird_crow"),
    BaseRigChoice("Duck", "bird_duck"),
    BaseRigChoice("Blank", null),
  )
  else -> listOf(
    BaseRigChoice("Standard", "aadmi"),
    BaseRigChoice("Woman", "mahila"),
    BaseRigChoice("Kid", "ladka"),
    BaseRigChoice("Tribe", "tribe_spiky"),
    BaseRigChoice("Chibi", "park_aarav"),
    BaseRigChoice("Blank", null),
  )
}

private fun pointToSegmentDistPx(px: Float, py: Float, ax: Float, ay: Float, bx: Float, by: Float): Float {
  val dx = bx - ax
  val dy = by - ay
  val lenSq = dx * dx + dy * dy
  if (lenSq < 0.0001f) return hypot(px - ax, py - ay)
  val t = (((px - ax) * dx + (py - ay) * dy) / lenSq).coerceIn(0f, 1f)
  return hypot(px - (ax + t * dx), py - (ay + t * dy))
}

private fun hitTestCreatorBone(
  touchX: Float,
  touchY: Float,
  rig: EvaluatedRigWorld?,
  customBones: List<CustomBoneAttachment>,
  charHeightPx: Float,
): Pair<BoneId?, String?> {
  if (rig == null) return null to null
  val hitRadius = (charHeightPx * 0.068f).coerceIn(28f, 52f)
  var bestDist = hitRadius
  var hitStd: BoneId? = null
  var hitCustom: String? = null

  // 1. Prefer custom bones first so user-added bones are easy to tap
  customBones.forEach { cb ->
    val parent = rig.bones[cb.parentBone] ?: return@forEach
    val parentAngle = atan2(parent.endY - parent.startY, parent.endX - parent.startX)
    val upward = cb.parentBone == BoneId.TORSO || cb.parentBone == BoneId.NECK || cb.parentBone == BoneId.HEAD
    val frameDeg = if (upward) parentAngle * (180f / PI.toFloat()) + 90f else parentAngle * (180f / PI.toFloat()) - 90f
    val rad = frameDeg * (PI.toFloat() / 180f)
    val c = cos(rad); val s = sin(rad)
    val sx = cb.offsetXNorm * charHeightPx * 0.45f * (if (rig.flipX) -1f else 1f)
    val sy = cb.offsetYNorm * charHeightPx * 0.45f
    val rootX = parent.startX + sx * c - sy * s
    val rootY = parent.startY + sx * s + sy * c
    val boneRad = (frameDeg + cb.angleDeg * (if (rig.flipX) -1f else 1f)) * (PI.toFloat() / 180f)
    val lenPx = (cb.lengthNorm * charHeightPx).coerceAtLeast(12f)
    val tipX = rootX + sin(boneRad) * lenPx
    val tipY = rootY - cos(boneRad) * lenPx
    val d = minOf(
      hypot(touchX - rootX, touchY - rootY),
      pointToSegmentDistPx(touchX, touchY, rootX, rootY, tipX, tipY),
    )
    if (d < bestDist) {
      bestDist = d
      hitCustom = cb.id
      hitStd = null
    }
  }

  // 2. Standard bones (joints + shafts)
  rig.bones.forEach { (id, b) ->
    val dJoint = hypot(touchX - b.startX, touchY - b.startY)
    val dLine = pointToSegmentDistPx(touchX, touchY, b.startX, b.startY, b.endX, b.endY)
    val d = minOf(dJoint * 0.9f, dLine)
    if (d < bestDist) {
      bestDist = d
      hitStd = id
      hitCustom = null
    }
  }
  return hitStd to hitCustom
}

/**
 * Custom Character Creator with:
 * - Slim top/right canvas X/Y sliders (no redundant bottom X/Y sliders).
 * - Single-line 1-point step arrows (`← ↑ ↓ →` + Reset) for fine positioning.
 * - Scrollable compact 2-row bottom toolbar (Parts/Base row + Function Tabs row) replacing the old ≡ drawer.
 * - Direct canvas tap hit-testing to select bones, plus drag/pinch/rotate to move, scale, and rotate bones.
 * - Dual-View (Side / 3/4 + Front) authoring and unique-name saving into one character template.
 */
@Composable
fun CustomCharacterCreatorScreen(
  initialTemplate: CustomCharacterTemplate?,
  initialKind: CustomCreatorKind = CustomCreatorKind.HUMAN,
  existingCharacters: List<CustomCharacterTemplate> = emptyList(),
  onSwitchToVehicle: (() -> Unit)? = null,
  onSaveAndImport: (CustomCharacterTemplate, Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var activeIsFront by remember(initialTemplate?.id) {
    mutableStateOf(
      if (initialTemplate != null) {
        when {
          initialTemplate.supportsView(false) -> false
          initialTemplate.supportsView(true) -> true
          else -> initialTemplate.defaultFrontView
        }
      } else false,
    )
  }

  var sideEnabled by remember(initialTemplate?.id) {
    mutableStateOf(initialTemplate?.supportsView(false) ?: true)
  }
  var frontEnabled by remember(initialTemplate?.id) {
    mutableStateOf(initialTemplate?.supportsView(true) ?: false)
  }

  var sideViewDraft by remember(initialTemplate?.id, initialKind) {
    mutableStateOf(
      initialTemplate?.let {
        if (it.supportsView(false)) it.viewDataFor(false)
        else CharacterViewData(baseTemplateId = it.baseTemplateId ?: initialKind.defaultPresetId)
      } ?: CharacterViewData(baseTemplateId = initialKind.defaultPresetId),
    )
  }
  var frontViewDraft by remember(initialTemplate?.id, initialKind) {
    mutableStateOf(
      initialTemplate?.let {
        if (it.supportsView(true)) it.viewDataFor(true)
        else CharacterViewData(baseTemplateId = it.baseTemplateId ?: initialKind.defaultPresetId)
      } ?: CharacterViewData(baseTemplateId = initialKind.defaultPresetId),
    )
  }

  val baseId = remember(initialTemplate?.id) { initialTemplate?.id }
  var charName by remember(initialTemplate?.id, initialKind) {
    mutableStateOf(initialTemplate?.name ?: "My ${initialKind.label}")
  }
  var charRole by remember(initialTemplate?.id, initialKind) {
    mutableStateOf(initialTemplate?.roleTag ?: initialKind.label)
  }
  var categoryKind by remember(initialTemplate?.id, initialKind) {
    mutableStateOf(initialTemplate?.categoryKind ?: initialKind)
  }

  var draft by remember(initialTemplate?.id, initialKind) {
    val activeVd = if (activeIsFront) frontViewDraft else sideViewDraft
    mutableStateOf(
      (initialTemplate ?: CustomCharacterTemplate(
        name = charName,
        roleTag = charRole,
        categoryKind = categoryKind,
        baseTemplateId = activeVd.baseTemplateId,
      )).copy(
        baseTemplateId = activeVd.baseTemplateId,
        parts = activeVd.parts,
        boneXOffsets = activeVd.boneXOffsets,
        boneYOffsets = activeVd.boneYOffsets,
        boneScales = activeVd.boneScales,
        boneRotations = activeVd.boneRotations,
        customBones = activeVd.customBones,
        customRig = activeVd.customRig,
        defaultFrontView = activeIsFront,
      ),
    )
  }

  fun currentViewData(): CharacterViewData = CharacterViewData(
    baseTemplateId = draft.baseTemplateId,
    parts = draft.parts,
    boneXOffsets = draft.boneXOffsets,
    boneYOffsets = draft.boneYOffsets,
    boneScales = draft.boneScales,
    boneRotations = draft.boneRotations,
    customBones = draft.customBones,
    customRig = draft.customRig,
  )

  fun switchCreatorView(toFront: Boolean) {
    if (toFront == activeIsFront) return
    // Store current view state before switching
    val curVd = currentViewData()
    if (activeIsFront) frontViewDraft = curVd else sideViewDraft = curVd
    if (toFront) frontEnabled = true else sideEnabled = true
    activeIsFront = toFront
    val targetVd = if (toFront) frontViewDraft else sideViewDraft
    draft = draft.copy(
      baseTemplateId = targetVd.baseTemplateId,
      parts = targetVd.parts,
      boneXOffsets = targetVd.boneXOffsets,
      boneYOffsets = targetVd.boneYOffsets,
      boneScales = targetVd.boneScales,
      boneRotations = targetVd.boneRotations,
      customBones = targetVd.customBones,
      customRig = targetVd.customRig,
      defaultFrontView = toFront,
    )
  }

  val undoStack = remember { mutableStateListOf<CustomCharacterTemplate>() }
  val redoStack = remember { mutableStateListOf<CustomCharacterTemplate>() }
  var isDirty by remember { mutableStateOf(false) }

  var showOverflowMenu by remember { mutableStateOf(false) }
  var activeSlot by remember { mutableStateOf(SpriteSlot.HEAD) }
  var activeTab by remember { mutableStateOf(CreatorControlTab.MOVE) }
  var isBottomExpanded by remember { mutableStateOf(true) }
  var boneSubTool by remember { mutableStateOf(CreatorBoneSubTool.MOVE) }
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
  var saveName by remember(draft.id) { mutableStateOf(charName) }
  var saveRole by remember(draft.id) { mutableStateOf(charRole) }
  var statusToast by remember { mutableStateOf<String?>(null) }
  var showBasePickerInBar by remember { mutableStateOf(false) }

  var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }
  var lastRigWorld by remember { mutableStateOf<EvaluatedRigWorld?>(null) }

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
      delay(2000L)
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
    if (activeIsFront) frontViewDraft = currentViewData() else sideViewDraft = currentViewData()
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
      if (abs(nextX) < 0.002f) remove(bone) else put(bone, nextX)
    }
    val mapY = draft.boneYOffsets.toMutableMap().apply {
      if (abs(nextY) < 0.002f) remove(bone) else put(bone, nextY)
    }
    pushHistory(draft.copy(boneXOffsets = mapX, boneYOffsets = mapY), recordUndo = recordUndo)
  }

  fun updateStandardBoneScale(bone: BoneId, scale: Float, recordUndo: Boolean = true) {
    val clamped = scale.coerceIn(0.35f, 2.5f)
    val map = draft.boneScales.toMutableMap().apply {
      if (abs(clamped - 1f) < 0.01f) remove(bone) else put(bone, clamped)
    }
    pushHistory(draft.copy(boneScales = map), recordUndo = recordUndo)
  }

  fun updateStandardBoneRotation(bone: BoneId, deg: Float, recordUndo: Boolean = true) {
    val wrapped = CustomRigEngine.wrapDeg(deg)
    val map = draft.boneRotations.toMutableMap().apply {
      if (abs(wrapped) < 0.25f) remove(bone) else put(bone, wrapped)
    }
    pushHistory(draft.copy(boneRotations = map), recordUndo = recordUndo)
  }

  fun resetStandardBoneTransform(bone: BoneId) {
    pushHistory(
      draft.copy(
        boneXOffsets = draft.boneXOffsets - bone,
        boneYOffsets = draft.boneYOffsets - bone,
        boneScales = draft.boneScales - bone,
        boneRotations = draft.boneRotations - bone,
      ),
      recordUndo = true,
    )
  }

  val latestDraft by rememberUpdatedState(draft)
  val latestActiveTab by rememberUpdatedState(activeTab)
  val latestActiveSlot by rememberUpdatedState(activeSlot)
  val latestSelectedBoneId by rememberUpdatedState(selectedBoneId)
  val latestSelectedCustomBoneId by rememberUpdatedState(selectedCustomBoneId)
  val latestShowBones by rememberUpdatedState(showBones)
  val latestRigWorld by rememberUpdatedState(lastRigWorld)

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
          val path = CustomCharacterRepository.importPartPng(context, uri, slotToBind)
          if (path != null && com.example.studio.rig.CustomSpriteSheetCache.loadPartBitmap(path) != null) path else null
        }
        if (savedPath != null) {
          val conflictSlots: Set<SpriteSlot> = when (slotToBind) {
            SpriteSlot.FULL_ARM_L -> setOf(SpriteSlot.UPPER_ARM_L, SpriteSlot.LOWER_ARM_L, SpriteSlot.HAND_L)
            SpriteSlot.UPPER_ARM_L, SpriteSlot.LOWER_ARM_L, SpriteSlot.HAND_L -> setOf(SpriteSlot.FULL_ARM_L)
            SpriteSlot.FULL_ARM_R -> setOf(SpriteSlot.UPPER_ARM_R, SpriteSlot.LOWER_ARM_R, SpriteSlot.HAND_R)
            SpriteSlot.UPPER_ARM_R, SpriteSlot.LOWER_ARM_R, SpriteSlot.HAND_R -> setOf(SpriteSlot.FULL_ARM_R)
            SpriteSlot.FULL_LEG_L -> setOf(SpriteSlot.UPPER_LEG_L, SpriteSlot.LOWER_LEG_L, SpriteSlot.FOOT_L)
            SpriteSlot.UPPER_LEG_L, SpriteSlot.LOWER_LEG_L, SpriteSlot.FOOT_L -> setOf(SpriteSlot.FULL_LEG_L)
            SpriteSlot.FULL_LEG_R -> setOf(SpriteSlot.UPPER_LEG_R, SpriteSlot.LOWER_LEG_R, SpriteSlot.FOOT_R)
            SpriteSlot.UPPER_LEG_R, SpriteSlot.LOWER_LEG_R, SpriteSlot.FOOT_R -> setOf(SpriteSlot.FULL_LEG_R)
            else -> emptySet()
          }
          val updatedParts = draft.parts
            .filterNot { it.slot == slotToBind }
            .map { p -> if (p.slot in conflictSlots) p.copy(visible = false) else p } +
            partFor(slotToBind).copy(imagePath = savedPath, visible = true)
          pushHistory(draft.copy(parts = updatedParts), recordUndo = true)
          statusToast = if (conflictSlots.isNotEmpty() && draft.parts.any { it.slot in conflictSlots && it.visible && it.hasCustomPng() }) {
            "${slotToBind.label} imported (conflicting parts hidden)"
          } else {
            "${slotToBind.label} PNG imported"
          }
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
          val path = CustomCharacterRepository.importCustomBonePng(context, uri, targetId)
          if (path != null && com.example.studio.rig.CustomSpriteSheetCache.loadPartBitmap(path) != null) path else null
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
    if (isDirty) showDiscardDialog = true else onDismiss()
  }

  BackHandler { handleBack() }

  fun buildFinalTemplate(nameInput: String, roleInput: String, includeSide: Boolean, includeFront: Boolean): CustomCharacterTemplate {
    val curVd = currentViewData()
    val finalSide = if (activeIsFront) sideViewDraft else curVd
    val finalFront = if (activeIsFront) curVd else frontViewDraft
    val keepSide = includeSide || !includeFront
    val keepFront = includeFront
    val primaryFront = when {
      activeIsFront && keepFront -> true
      !activeIsFront && keepSide -> false
      keepSide -> false
      else -> true
    }
    val primaryVd = if (primaryFront) finalFront else finalSide
    return draft.copy(
      id = baseId ?: draft.id,
      name = nameInput.trim().ifBlank { "Custom ${categoryKind.label}" },
      roleTag = roleInput.trim().ifBlank { categoryKind.label },
      categoryKind = categoryKind,
      baseTemplateId = primaryVd.baseTemplateId,
      parts = primaryVd.parts,
      boneXOffsets = primaryVd.boneXOffsets,
      boneYOffsets = primaryVd.boneYOffsets,
      boneScales = primaryVd.boneScales,
      boneRotations = primaryVd.boneRotations,
      customBones = primaryVd.customBones,
      customRig = primaryVd.customRig,
      frontViewData = if (keepFront) finalFront else null,
      sideViewData = if (keepSide) finalSide else null,
      defaultFrontView = primaryFront,
    )
  }

  Surface(
    color = StudioVoid,
    modifier = Modifier
      .fillMaxSize()
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // ─── Slim Top Bar (Close ✕ + Title/View Pills + Undo/Redo + Save + ⋮) ──
      Surface(color = StudioSurface, tonalElevation = 4.dp) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = { handleBack() },
            modifier = Modifier.testTag("creator_close_button"),
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close Creator", tint = RoseAlert, modifier = Modifier.size(22.dp))
          }

          Column(modifier = Modifier.weight(1f)) {
            Text(
              charName.ifBlank { "${categoryKind.label} Creator" },
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              if (isBoneEditMode) "Bone: ${activeCustomBone?.name ?: selectedBoneId.label}" else "Part: ${activeSlot.label}",
              fontSize = 10.sp,
              color = if (isBoneEditMode) VioletRig else AmberKeyframe,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          // Compact Dual-View Switcher (Side / Front)
          Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
            FilterChip(
              selected = !activeIsFront,
              onClick = { switchCreatorView(false) },
              label = { Text(if (sideEnabled) "Side ●" else "Side", fontSize = 10.sp, maxLines = 1) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = CyanElectric,
                selectedLabelColor = StudioVoid,
              ),
              modifier = Modifier.testTag("creator_view_side"),
            )
            FilterChip(
              selected = activeIsFront,
              onClick = { switchCreatorView(true) },
              label = { Text(if (frontEnabled) "Front ●" else "Front", fontSize = 10.sp, maxLines = 1) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = VioletRig,
                selectedLabelColor = StudioVoid,
              ),
              modifier = Modifier.testTag("creator_view_front"),
            )
          }

          IconButton(
            onClick = {
              if (undoStack.isNotEmpty()) {
                redoStack.add(draft)
                draft = undoStack.removeAt(undoStack.lastIndex)
                if (activeIsFront) frontViewDraft = currentViewData() else sideViewDraft = currentViewData()
              }
            },
            enabled = undoStack.isNotEmpty(),
            modifier = Modifier.testTag("creator_undo_button"),
          ) {
            Icon(
              Icons.AutoMirrored.Filled.Undo,
              contentDescription = "Undo",
              tint = if (undoStack.isNotEmpty()) TextPrimary else TextSecondary.copy(alpha = 0.35f),
              modifier = Modifier.size(18.dp),
            )
          }
          IconButton(
            onClick = {
              if (redoStack.isNotEmpty()) {
                undoStack.add(draft)
                draft = redoStack.removeAt(redoStack.lastIndex)
                if (activeIsFront) frontViewDraft = currentViewData() else sideViewDraft = currentViewData()
              }
            },
            enabled = redoStack.isNotEmpty(),
            modifier = Modifier.testTag("creator_redo_button"),
          ) {
            Icon(
              Icons.AutoMirrored.Filled.Redo,
              contentDescription = "Redo",
              tint = if (redoStack.isNotEmpty()) TextPrimary else TextSecondary.copy(alpha = 0.35f),
              modifier = Modifier.size(18.dp),
            )
          }

          Button(
            onClick = {
              saveName = charName
              saveRole = charRole
              showSaveDialog = true
            },
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAudio, contentColor = StudioVoid),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            modifier = Modifier.testTag("creator_save_button"),
          ) {
            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(2.dp))
            Text("Save", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }

          Box {
            IconButton(
              onClick = { showOverflowMenu = true },
              modifier = Modifier.testTag("creator_overflow_menu"),
            ) {
              Icon(Icons.Default.MoreVert, contentDescription = "More Options", tint = TextPrimary, modifier = Modifier.size(20.dp))
            }
            DropdownMenu(
              expanded = showOverflowMenu,
              onDismissRequest = { showOverflowMenu = false },
            ) {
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
            }
          }
        }
      }

      // Unified Creator Mode Bar: Human | Animal | Bird | Vehicle
      if (initialTemplate == null || onSwitchToVehicle != null) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(StudioSurface)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 6.dp, vertical = 2.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          listOf(
            CustomCreatorKind.HUMAN to "Human",
            CustomCreatorKind.ANIMAL to "Animal",
            CustomCreatorKind.BIRD to "Bird",
          ).forEach { (kind, label) ->
            val selected = categoryKind == kind
            FilterChip(
              selected = selected,
              onClick = {
                if (categoryKind != kind) {
                  categoryKind = kind
                  val defaultBase = kind.defaultPresetId
                  pushHistory(draft.copy(categoryKind = kind, baseTemplateId = defaultBase))
                  statusToast = "Switched to $label"
                }
              },
              label = { Text(label, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, maxLines = 1) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = VioletRig,
                selectedLabelColor = StudioVoid,
              ),
              modifier = Modifier.testTag("creator_mode_${kind.name.lowercase()}"),
            )
          }
          if (onSwitchToVehicle != null) {
            FilterChip(
              selected = false,
              onClick = onSwitchToVehicle,
              label = { Text("Vehicle", fontSize = 10.sp, maxLines = 1) },
              modifier = Modifier.testTag("creator_mode_vehicle"),
            )
          }
        }
      }

      // ─── Central Live Preview Stage (Direct Bone Tap + Transform Gestures) ──
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .padding(6.dp)
          .clip(RoundedCornerShape(14.dp))
          .border(1.dp, if (isBoneEditMode) VioletRig.copy(alpha = 0.7f) else StudioSurfaceHighest, RoundedCornerShape(14.dp))
          .onSizeChanged { canvasSize = it }
          .pointerInput(Unit) {
            awaitEachGesture {
              val down = awaitFirstDown(requireUnconsumed = false)
              val downPos = down.position
              var moved = false
              var multi = false
              var undoSaved = false

              while (true) {
                val ev = awaitPointerEvent()
                val pressed = ev.changes.filter { it.pressed }
                if (pressed.isEmpty()) {
                  // Single tap -> hit-test bones directly on canvas!
                  if (!moved && !multi && (latestActiveTab == CreatorControlTab.BONES || latestShowBones)) {
                    val charH = canvasSize.height.coerceAtLeast(1) * 0.80f
                    val (hitStd, hitCustom) = hitTestCreatorBone(
                      touchX = downPos.x,
                      touchY = downPos.y,
                      rig = latestRigWorld,
                      customBones = latestDraft.customBones,
                      charHeightPx = charH,
                    )
                    if (hitCustom != null) {
                      selectedCustomBoneId = hitCustom
                      activeTab = CreatorControlTab.BONES
                      val nm = latestDraft.customBones.firstOrNull { it.id == hitCustom }?.name ?: "Custom Bone"
                      statusToast = "Selected bone: $nm"
                    } else if (hitStd != null && latestActiveTab == CreatorControlTab.BONES) {
                      selectedCustomBoneId = null
                      selectedBoneId = hitStd
                      statusToast = "Selected bone: ${hitStd.label}"
                    }
                  }
                  break
                }

                val pan = ev.calculatePan()
                val zoom = ev.calculateZoom()
                val rotation = ev.calculateRotation()
                if (pressed.size >= 2) multi = true
                if (hypot(pan.x, pan.y) > 1.5f || abs(zoom - 1f) > 0.004f || abs(rotation) > 0.25f) {
                  moved = true
                }
                if (!moved) continue

                val canvasH = canvasSize.height.coerceAtLeast(1).toFloat()
                val curDraft = latestDraft
                if (!undoSaved) {
                  undoSaved = true
                  if (undoStack.size >= 30) undoStack.removeAt(0)
                  undoStack.add(curDraft)
                  redoStack.clear()
                }

                if (latestActiveTab == CreatorControlTab.BONES) {
                  val cbId = latestSelectedCustomBoneId
                  if (cbId != null) {
                    val boneNormDiv = canvasH * 0.36f
                    val updatedBones = curDraft.customBones.map { cb ->
                      if (cb.id != cbId) cb else {
                        cb.copy(
                          offsetXNorm = (cb.offsetXNorm + pan.x / boneNormDiv).coerceIn(-2.5f, 2.5f),
                          offsetYNorm = (cb.offsetYNorm + pan.y / boneNormDiv).coerceIn(-2.5f, 2.5f),
                          lengthNorm = (cb.lengthNorm * zoom).coerceIn(0.03f, 1.2f),
                          scale = if (cb.hasCustomPng()) (cb.scale * zoom).coerceIn(0.15f, 12.0f) else cb.scale,
                          angleDeg = CustomRigEngine.wrapDeg(cb.angleDeg + rotation),
                        )
                      }
                    }
                    pushHistory(curDraft.copy(customBones = updatedBones), recordUndo = false)
                  } else {
                    val bone = latestSelectedBoneId
                    val charH = canvasH * 0.80f
                    val nextX = ((curDraft.boneXOffsets[bone] ?: 0f) + pan.x / charH).coerceIn(-0.45f, 0.45f)
                    val nextY = ((curDraft.boneYOffsets[bone] ?: 0f) + pan.y / charH).coerceIn(-0.45f, 0.45f)
                    val mapX = curDraft.boneXOffsets.toMutableMap().apply {
                      if (abs(nextX) < 0.002f) remove(bone) else put(bone, nextX)
                    }
                    val mapY = curDraft.boneYOffsets.toMutableMap().apply {
                      if (abs(nextY) < 0.002f) remove(bone) else put(bone, nextY)
                    }
                    val mapS = curDraft.boneScales.toMutableMap().apply {
                      if (abs(zoom - 1f) > 0.002f) {
                        val ns = ((get(bone) ?: 1f) * zoom).coerceIn(0.35f, 2.5f)
                        if (abs(ns - 1f) < 0.01f) remove(bone) else put(bone, ns)
                      }
                    }
                    val mapR = curDraft.boneRotations.toMutableMap().apply {
                      if (abs(rotation) > 0.05f) {
                        val nr = CustomRigEngine.wrapDeg((get(bone) ?: 0f) + rotation)
                        if (abs(nr) < 0.25f) remove(bone) else put(bone, nr)
                      }
                    }
                    pushHistory(
                      curDraft.copy(boneXOffsets = mapX, boneYOffsets = mapY, boneScales = mapS, boneRotations = mapR),
                      recordUndo = false,
                    )
                  }
                } else {
                  val normDiv = canvasH * 0.38f
                  val slot = latestActiveSlot
                  val curPart = curDraft.parts.firstOrNull { it.slot == slot } ?: CustomPartAttachment(slot = slot)
                  val upd = curPart.copy(
                    offsetXNorm = (curPart.offsetXNorm + pan.x / normDiv).coerceIn(-2.5f, 2.5f),
                    offsetYNorm = (curPart.offsetYNorm + pan.y / normDiv).coerceIn(-2.5f, 2.5f),
                    scale = (curPart.scale * zoom).coerceIn(0.15f, 12.0f),
                    rotationDeg = CustomRigEngine.wrapDeg(curPart.rotationDeg + rotation),
                  )
                  pushHistory(curDraft.copy(parts = curDraft.parts.filterNot { it.slot == slot } + upd), recordUndo = false)
                }
                ev.changes.forEach { it.consume() }
              }
            }
          },
      ) {
        val style = remember(draft) { draft.toRigStyle(isFront = activeIsFront) }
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
              isFrontView = activeIsFront,
            )
          } else {
            ChromaToonsRigEngine.evaluateProceduralPose(
              action = previewPose.action,
              elapsedInActionMs = animTimeMs,
              speakingEnergy = 0f,
              isFrontView = activeIsFront,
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
            isFrontView = activeIsFront,
            widthFactor = style.widthFactor,
            enableSecondarySway = previewPose != CreatorPreviewPose.IDLE,
            isSeatedPalthi = previewPose == CreatorPreviewPose.PALTHI,
            boneScales = draft.boneScales,
            boneRotations = draft.boneRotations,
          )
          // Single source of truth: IDLE, WALK, PALTHI, WAVE, TALK, Stage & Export all render the EXACT same rig!
          lastRigWorld = rig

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

        // Sleek Slim Top X & Right Y Sliders on preview screen (NO duplicate sliders below!)
        run {
          val cb = if (isBoneEditMode) activeCustomBone else null
          val isCustomBoneTarget = cb != null
          val isStdBoneTarget = isBoneEditMode && cb == null
          val isPivotTarget = !isBoneEditMode && activeTab == CreatorControlTab.PIVOT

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
          val accent = if (isCustomBoneTarget) AmberKeyframe else if (isStdBoneTarget) VioletRig else CyanElectric

          CanvasPositionControlsOverlay(
            xValue = curX,
            yValue = curY,
            xRange = xRange,
            yRange = xRange,
            accentColor = accent,
            testTagPrefix = "creator_canvas",
            onSetX = { nx ->
              when {
                cb != null -> updateCustomBone(cb.id, recordUndo = false) { b -> b.copy(offsetXNorm = nx.coerceIn(xRange.start, xRange.endInclusive)) }
                isStdBoneTarget -> updateStandardBoneOffset(selectedBoneId, dx = nx - (draft.boneXOffsets[selectedBoneId] ?: 0f), recordUndo = false)
                isPivotTarget -> updatePart(activeSlot, recordUndo = false) { p -> p.copy(pivotX = nx.coerceIn(0f, 1f)) }
                else -> updatePart(activeSlot, recordUndo = false) { p -> p.copy(offsetXNorm = nx.coerceIn(-2.5f, 2.5f)) }
              }
            },
            onSetY = { ny ->
              when {
                cb != null -> updateCustomBone(cb.id, recordUndo = false) { b -> b.copy(offsetYNorm = ny.coerceIn(xRange.start, xRange.endInclusive)) }
                isStdBoneTarget -> updateStandardBoneOffset(selectedBoneId, dy = ny - (draft.boneYOffsets[selectedBoneId] ?: 0f), recordUndo = false)
                isPivotTarget -> updatePart(activeSlot, recordUndo = false) { p -> p.copy(pivotY = ny.coerceIn(0f, 1f)) }
                else -> updatePart(activeSlot, recordUndo = false) { p -> p.copy(offsetYNorm = ny.coerceIn(-2.5f, 2.5f)) }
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

      // Compact Pose Preview Strip (Idle / Walk / Palthi / Wave / Talk)
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 1.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        CreatorPreviewPose.entries.forEach { pose ->
          FilterChip(
            selected = previewPose == pose,
            onClick = { previewPose = pose },
            label = { Text(pose.label, fontSize = 10.sp, maxLines = 1) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = CyanElectric,
              selectedLabelColor = StudioVoid,
            ),
            modifier = Modifier.weight(1f).testTag("creator_pose_${pose.name.lowercase()}"),
          )
        }
      }

      // ─── Bottom 2-Toolbar Workspace (replaces old ≡ drawer; tight horizontal spacing!) ──
      Surface(color = StudioSurface, tonalElevation = 6.dp) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 4.dp),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          // TOOLBAR 1: Scrollable Base Template / Body Parts strip (replaces ≡ menu)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            FilterChip(
              selected = showBasePickerInBar,
              onClick = { showBasePickerInBar = !showBasePickerInBar },
              label = { Text(if (showBasePickerInBar) "Parts ▸" else "Base ▾", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = VioletRig,
                selectedLabelColor = StudioVoid,
              ),
              modifier = Modifier.testTag("creator_toggle_base_parts"),
            )
            if (showBasePickerInBar) {
              baseChoices.forEach { choice ->
                FilterChip(
                  selected = draft.baseTemplateId == choice.presetId,
                  onClick = {
                    pushHistory(draft.copy(baseTemplateId = choice.presetId))
                    statusToast = "Base: ${choice.label}"
                  },
                  label = { Text(choice.label, fontSize = 10.sp, maxLines = 1) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = VioletRig,
                    selectedLabelColor = StudioVoid,
                  ),
                )
              }
            } else {
              val allOrderedSlots = listOf(
                SpriteSlot.HEAD,
                SpriteSlot.HAIR,
                SpriteSlot.EYES,
                SpriteSlot.MOUTH,
                SpriteSlot.NECK,
                SpriteSlot.TORSO,
                SpriteSlot.FULL_ARM_L,
                SpriteSlot.UPPER_ARM_L,
                SpriteSlot.LOWER_ARM_L,
                SpriteSlot.HAND_L,
                SpriteSlot.FULL_ARM_R,
                SpriteSlot.UPPER_ARM_R,
                SpriteSlot.LOWER_ARM_R,
                SpriteSlot.HAND_R,
                SpriteSlot.FULL_LEG_L,
                SpriteSlot.UPPER_LEG_L,
                SpriteSlot.LOWER_LEG_L,
                SpriteSlot.FOOT_L,
                SpriteSlot.FULL_LEG_R,
                SpriteSlot.UPPER_LEG_R,
                SpriteSlot.LOWER_LEG_R,
                SpriteSlot.FOOT_R,
                SpriteSlot.JOINED_ARMS,
                SpriteSlot.DHOTI_LEGS,
                SpriteSlot.DHOTI_LEGS_SEATED,
              )
              allOrderedSlots.forEach { slot ->
                val p = partFor(slot)
                val isSel = !isBoneEditMode && activeSlot == slot
                val dotColor = when {
                  !p.visible -> RoseAlert
                  p.hasCustomPng() -> EmeraldAudio
                  else -> null
                }
                val displayLabel = when (slot) {
                  SpriteSlot.HEAD -> "Head"
                  SpriteSlot.HAIR -> "Hair"
                  SpriteSlot.EYES -> "Eyes"
                  SpriteSlot.MOUTH -> "Lip / Mouth"
                  SpriteSlot.NECK -> "Neck"
                  SpriteSlot.TORSO -> "Torso"
                  SpriteSlot.FULL_ARM_L -> "Full Arm L"
                  SpriteSlot.UPPER_ARM_L -> "L Upper Arm"
                  SpriteSlot.LOWER_ARM_L -> "L Forearm"
                  SpriteSlot.HAND_L -> "L Hand/Palm"
                  SpriteSlot.FULL_ARM_R -> "Full Arm R"
                  SpriteSlot.UPPER_ARM_R -> "R Upper Arm"
                  SpriteSlot.LOWER_ARM_R -> "R Forearm"
                  SpriteSlot.HAND_R -> "R Hand/Palm"
                  SpriteSlot.FULL_LEG_L -> "Full Leg L"
                  SpriteSlot.UPPER_LEG_L -> "L Thigh"
                  SpriteSlot.LOWER_LEG_L -> "L Shin"
                  SpriteSlot.FOOT_L -> "L Foot"
                  SpriteSlot.FULL_LEG_R -> "Full Leg R"
                  SpriteSlot.UPPER_LEG_R -> "R Thigh"
                  SpriteSlot.LOWER_LEG_R -> "R Shin"
                  SpriteSlot.FOOT_R -> "R Foot"
                  SpriteSlot.JOINED_ARMS -> "Both Arms"
                  SpriteSlot.DHOTI_LEGS -> "Dhoti Legs"
                  SpriteSlot.DHOTI_LEGS_SEATED -> "Seated Dhoti"
                }
                FilterChip(
                  selected = isSel,
                  onClick = {
                    activeSlot = slot
                    if (isBoneEditMode) activeTab = CreatorControlTab.MOVE
                  },
                  leadingIcon = if (dotColor != null) {
                    { Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(dotColor)) }
                  } else null,
                  label = { Text(displayLabel, fontSize = 10.sp, maxLines = 1) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CyanElectric,
                    selectedLabelColor = StudioVoid,
                  ),
                  modifier = Modifier.testTag("creator_slot_${slot.name.lowercase()}"),
                )
              }
            }
          }

          // TOOLBAR 2: Function Tabs (Move / Size / Pivot / Layer / Bones) + Collapse + Import PNG
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Row(
              modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(2.dp),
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

          // Active Tab Panel (NO redundant X/Y sliders — single-line 1-pt arrows!)
          if (isBottomExpanded) when (activeTab) {
            CreatorControlTab.MOVE -> {
              val step = 0.01f
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
              ) {
                IconButton(
                  onClick = { updatePart(activeSlot) { it.copy(offsetXNorm = (it.offsetXNorm - step).coerceIn(-2.5f, 2.5f)) } },
                  modifier = Modifier.testTag("creator_move_left"),
                ) {
                  Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Move Left 1pt", tint = CyanElectric, modifier = Modifier.size(22.dp))
                }
                IconButton(
                  onClick = { updatePart(activeSlot) { it.copy(offsetYNorm = (it.offsetYNorm - step).coerceIn(-2.5f, 2.5f)) } },
                  modifier = Modifier.testTag("creator_move_up"),
                ) {
                  Icon(Icons.Default.ArrowUpward, contentDescription = "Move Up 1pt", tint = CyanElectric, modifier = Modifier.size(22.dp))
                }
                IconButton(
                  onClick = { updatePart(activeSlot) { it.copy(offsetYNorm = (it.offsetYNorm + step).coerceIn(-2.5f, 2.5f)) } },
                  modifier = Modifier.testTag("creator_move_down"),
                ) {
                  Icon(Icons.Default.ArrowDownward, contentDescription = "Move Down 1pt", tint = CyanElectric, modifier = Modifier.size(22.dp))
                }
                IconButton(
                  onClick = { updatePart(activeSlot) { it.copy(offsetXNorm = (it.offsetXNorm + step).coerceIn(-2.5f, 2.5f)) } },
                  modifier = Modifier.testTag("creator_move_right"),
                ) {
                  Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Move Right 1pt", tint = CyanElectric, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(6.dp))
                IconButton(
                  onClick = { updatePart(activeSlot) { it.copy(offsetXNorm = 0f, offsetYNorm = 0f) } },
                  modifier = Modifier.testTag("creator_move_reset"),
                ) {
                  Icon(Icons.Default.Refresh, contentDescription = "Reset Part Position", tint = TextPrimary, modifier = Modifier.size(18.dp))
                }
              }
            }
            CreatorControlTab.SIZE -> {
              CreatorCompactSlider("Scale", "${"%.2f".format(activePart.scale)}x", activePart.scale, 0.15f..12.0f) {
                updatePart(activeSlot, recordUndo = false) { p -> p.copy(scale = it) }
              }
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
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
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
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
                  horizontalArrangement = Arrangement.spacedBy(2.dp),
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

              when (boneSubTool) {
                CreatorBoneSubTool.MOVE -> {
                  // Single-line 1-point step arrows ONLY (X/Y sliders are already on preview edges!)
                  val step = 0.01f
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                  ) {
                    IconButton(
                      onClick = {
                        if (activeCustomBone != null) {
                          updateCustomBone(activeCustomBone.id) { b -> b.copy(offsetXNorm = (b.offsetXNorm - step).coerceIn(-0.6f, 0.6f)) }
                        } else updateStandardBoneOffset(selectedBoneId, dx = -step)
                      },
                      modifier = Modifier.testTag("creator_bone_left"),
                    ) {
                      Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Bone Left 1pt", tint = VioletRig, modifier = Modifier.size(22.dp))
                    }
                    IconButton(
                      onClick = {
                        if (activeCustomBone != null) {
                          updateCustomBone(activeCustomBone.id) { b -> b.copy(offsetYNorm = (b.offsetYNorm - step).coerceIn(-0.6f, 0.6f)) }
                        } else updateStandardBoneOffset(selectedBoneId, dy = -step)
                      },
                      modifier = Modifier.testTag("creator_bone_up"),
                    ) {
                      Icon(Icons.Default.ArrowUpward, contentDescription = "Bone Up 1pt", tint = VioletRig, modifier = Modifier.size(22.dp))
                    }
                    IconButton(
                      onClick = {
                        if (activeCustomBone != null) {
                          updateCustomBone(activeCustomBone.id) { b -> b.copy(offsetYNorm = (b.offsetYNorm + step).coerceIn(-0.6f, 0.6f)) }
                        } else updateStandardBoneOffset(selectedBoneId, dy = step)
                      },
                      modifier = Modifier.testTag("creator_bone_down"),
                    ) {
                      Icon(Icons.Default.ArrowDownward, contentDescription = "Bone Down 1pt", tint = VioletRig, modifier = Modifier.size(22.dp))
                    }
                    IconButton(
                      onClick = {
                        if (activeCustomBone != null) {
                          updateCustomBone(activeCustomBone.id) { b -> b.copy(offsetXNorm = (b.offsetXNorm + step).coerceIn(-0.6f, 0.6f)) }
                        } else updateStandardBoneOffset(selectedBoneId, dx = step)
                      },
                      modifier = Modifier.testTag("creator_bone_right"),
                    ) {
                      Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Bone Right 1pt", tint = VioletRig, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    IconButton(
                      onClick = {
                        if (activeCustomBone != null) {
                          updateCustomBone(activeCustomBone.id) { b -> b.copy(offsetXNorm = 0f, offsetYNorm = 0f, angleDeg = 0f) }
                        } else resetStandardBoneTransform(selectedBoneId)
                      },
                      modifier = Modifier.testTag("creator_bone_reset"),
                    ) {
                      Icon(Icons.Default.Refresh, contentDescription = "Reset Bone", tint = TextPrimary, modifier = Modifier.size(18.dp))
                    }
                  }
                }

                CreatorBoneSubTool.ROTATE -> {
                  val curDeg = activeCustomBone?.angleDeg ?: (draft.boneRotations[selectedBoneId] ?: 0f)
                  fun applyDeg(nextDeg: Float, recordUndo: Boolean) {
                    if (activeCustomBone != null) {
                      updateCustomBone(activeCustomBone.id, recordUndo = recordUndo) { b ->
                        b.copy(angleDeg = CustomRigEngine.wrapDeg(nextDeg))
                      }
                    } else {
                      updateStandardBoneRotation(selectedBoneId, nextDeg, recordUndo = recordUndo)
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
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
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
                    val curScale = draft.boneScales[selectedBoneId] ?: 1.0f
                    val slot = matchingSlotForBone(selectedBoneId)
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Box(modifier = Modifier.weight(1f)) {
                        CreatorCompactSlider("Scale", "${"%.2f".format(curScale)}x", curScale, 0.35f..2.5f) { v ->
                          updateStandardBoneScale(selectedBoneId, v, recordUndo = false)
                        }
                      }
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
    val conflict = CustomCharacterRepository.hasNameConflict(existingCharacters, saveName, excludeId = baseId)
    AlertDialog(
      onDismissRequest = { showSaveDialog = false },
      title = { Text("Save Custom ${categoryKind.label}", fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = saveName,
            onValueChange = { saveName = it },
            label = { Text("Unique Name (e.g. Aadmi 1)") },
            singleLine = true,
            isError = conflict,
            modifier = Modifier.fillMaxWidth().testTag("creator_save_name_input"),
          )
          if (conflict) {
            Text(
              "Name already used! Choose a unique name.",
              color = RoseAlert,
              fontSize = 11.sp,
            )
          }
          OutlinedTextField(
            value = saveRole,
            onValueChange = { saveRole = it },
            label = { Text("Role Tag (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          Text("Include Views:", fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.SemiBold)
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
              selected = sideEnabled,
              onClick = { if (!sideEnabled || frontEnabled) sideEnabled = !sideEnabled },
              label = { Text("Side / 3/4", fontSize = 11.sp) },
              colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanElectric, selectedLabelColor = StudioVoid),
              modifier = Modifier.testTag("creator_save_include_side"),
            )
            FilterChip(
              selected = frontEnabled,
              onClick = { if (!frontEnabled || sideEnabled) frontEnabled = !frontEnabled },
              label = { Text("Front View", fontSize = 11.sp) },
              colors = FilterChipDefaults.filterChipColors(selectedContainerColor = VioletRig, selectedLabelColor = StudioVoid),
              modifier = Modifier.testTag("creator_save_include_front"),
            )
          }
        }
      },
      confirmButton = {
        Button(
          enabled = !conflict,
          onClick = {
            charName = saveName.trim().ifBlank { "Custom ${categoryKind.label}" }
            charRole = saveRole.trim().ifBlank { categoryKind.label }
            val cleaned = buildFinalTemplate(charName, charRole, sideEnabled, frontEnabled)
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
          enabled = !conflict,
          onClick = {
            charName = saveName.trim().ifBlank { "Custom ${categoryKind.label}" }
            charRole = saveRole.trim().ifBlank { categoryKind.label }
            val cleaned = buildFinalTemplate(charName, charRole, sideEnabled, frontEnabled)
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
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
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
        TextButton(onClick = { showAddCustomBoneDialog = false }) { Text("Cancel") }
      },
    )
  }

  if (showDiscardDialog) {
    AlertDialog(
      onDismissRequest = { showDiscardDialog = false },
      title = { Text("Discard Changes?") },
      text = { Text("You have unsaved changes on this custom character.") },
      confirmButton = {
        TextButton(onClick = { showDiscardDialog = false; onDismiss() }) { Text("Discard", color = RoseAlert) }
      },
      dismissButton = {
        TextButton(onClick = { showDiscardDialog = false }) { Text("Keep Editing") }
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
    horizontalArrangement = Arrangement.spacedBy(4.dp),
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
