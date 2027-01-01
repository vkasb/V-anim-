package com.example.studio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.LastPage
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studio.model.AudioClipTrack
import com.example.studio.model.BottomSubTool
import com.example.studio.model.InterpolationCurve
import com.example.studio.model.StageElement
import com.example.studio.model.StageElementType
import com.example.studio.model.TransitionType
import com.example.studio.timeline.TimelineLanePlanner
import com.example.ui.theme.AmberKeyframe
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldAudio
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHighest
import com.example.ui.theme.StudioVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletRig
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

fun formatTimecode(ms: Long): String {
  val clamped = ms.coerceAtLeast(0L)
  val totalSec = clamped / 1000L
  val mins = totalSec / 60L
  val secs = totalSec % 60L
  val cs = (clamped % 1000L) / 10L
  return "%02d:%02d.%02d".format(mins, secs, cs)
}

private fun formatRulerTick(sec: Int): String {
  return if (sec < 60) {
    "${sec}s"
  } else {
    val m = sec / 60
    val s = sec % 60
    "%d:%02d".format(m, s)
  }
}

@Composable
fun TimelineEditorPanel(
  uiState: StudioUiState,
  vm: StudioViewModel,
  onCloseDrawer: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val project = uiState.project
  val pxPerSec = uiState.timelineZoomPxPerSec
  val density = LocalDensity.current
  val effectiveEndMs = project.effectiveContentDurationMs()

  // Auto-expanding unlimited timeline horizon (grows seamlessly past 8s up to 60 minutes as user scrolls or adds clips)
  var horizonMs by remember(project.id) {
    mutableLongStateOf(maxOf(effectiveEndMs + 35_000L, 60_000L))
  }
  LaunchedEffect(effectiveEndMs, uiState.playheadMs) {
    val needed = maxOf(effectiveEndMs, uiState.playheadMs) + 30_000L
    if (needed > horizonMs && horizonMs < StudioViewModel.MAX_PROJECT_DURATION_MS) {
      horizonMs = needed.coerceAtMost(StudioViewModel.MAX_PROJECT_DURATION_MS)
    }
  }

  val timelineWidthDp = ((horizonMs / 1000f) * pxPerSec).coerceAtLeast(420f).dp
  val hScroll = rememberScrollState()
  val vScroll = rememberScrollState()
  var showAddMenu by remember { mutableStateOf(false) }
  var timeDialogMode by remember { mutableStateOf<String?>(null) } // "START" or "END"
  var manualTimeSecInput by remember { mutableStateOf("") }
  var manualTimeError by remember { mutableStateOf<String?>(null) }
  var groupNameInput by remember { mutableStateOf("") }
  var showSavedGroupsShelf by remember { mutableStateOf(false) }

  val selectedEl = project.elements.firstOrNull { it.id == uiState.selectedElementId }
  val selectedAudio = project.audioTracks.firstOrNull { it.id == uiState.selectedAudioTrackId }
  val elementLaneMap = remember(project.elements) { TimelineLanePlanner.resolveElementLanes(project.elements) }
  val maxVisualLane = remember(elementLaneMap) { elementLaneMap.values.maxOrNull() ?: -1 }
  val elementsByLane = remember(project.elements, elementLaneMap) {
    (0..maxVisualLane).map { laneIdx ->
      laneIdx to project.elements.filter { elementLaneMap[it.id] == laneIdx }.sortedBy { it.startMs }
    }
  }
  val audioLaneMap = remember(project.audioTracks) { TimelineLanePlanner.resolveAudioLanes(project.audioTracks) }
  val maxAudioLane = remember(audioLaneMap) { audioLaneMap.values.maxOrNull() ?: -1 }
  val audioByLane = remember(project.audioTracks, audioLaneMap) {
    (0..maxAudioLane).map { laneIdx ->
      laneIdx to project.audioTracks.filter { audioLaneMap[it.id] == laneIdx }.sortedBy { it.startMs }
    }
  }
  val laneHeightPx = with(density) { 38.dp.toPx() }.coerceAtLeast(1f)

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(StudioSurface),
  ) {
    // 1. Compact, Non-Scrolling Timeline Toolbars (maximizes vertical room for multi-track lanes):
    // Row 1 = Transport + Timecode + Zoom + Close
    // Row 2 = Fixed Keyframe Bar (always anchored below Row 1, zero wrapping/blinking)
    // Row 3 = Compact Non-Scrolling 2-Row Clip Controls
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(StudioSurfaceElevated)
        .padding(horizontal = 4.dp, vertical = 3.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      // ROW 1: Compact Non-Scrolling Transport, Timecode, Zoom & Close (Add button moved below layers)
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Surface(
          shape = CircleShape,
          color = StudioSurfaceHighest,
          modifier = Modifier
            .size(26.dp)
            .border(1.dp, StudioBorder, CircleShape)
            .clip(CircleShape)
            .testTag("timeline_prev_frame")
            .clickable { vm.stepFrame(-1) },
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Default.FastRewind, contentDescription = "Previous frame", tint = TextPrimary, modifier = Modifier.size(14.dp))
          }
        }
        Surface(
          shape = CircleShape,
          color = if (uiState.isPlaying) CoralAccent else CyanElectric,
          modifier = Modifier
            .size(28.dp)
            .testTag("timeline_play_pause")
            .clickable { vm.togglePlayPause() },
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = if (uiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
              contentDescription = if (uiState.isPlaying) "Pause" else "Play",
              tint = StudioVoid,
              modifier = Modifier.size(16.dp),
            )
          }
        }
        Surface(
          shape = CircleShape,
          color = StudioSurfaceHighest,
          modifier = Modifier
            .size(26.dp)
            .border(1.dp, StudioBorder, CircleShape)
            .clip(CircleShape)
            .testTag("timeline_next_frame")
            .clickable { vm.stepFrame(1) },
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Default.FastForward, contentDescription = "Next frame", tint = TextPrimary, modifier = Modifier.size(14.dp))
          }
        }

        Surface(
          shape = RoundedCornerShape(6.dp),
          color = StudioSurfaceHighest,
          modifier = Modifier
            .weight(1f)
            .height(26.dp)
            .border(0.8.dp, CyanElectric.copy(alpha = 0.45f), RoundedCornerShape(6.dp)),
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
              text = "${formatTimecode(uiState.playheadMs)} / ${formatTimecode(effectiveEndMs)}",
              fontSize = 9.5.sp,
              fontWeight = FontWeight.Bold,
              color = CyanElectric,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Surface(
          shape = CircleShape,
          color = StudioSurfaceHighest,
          modifier = Modifier
            .size(26.dp)
            .border(1.dp, StudioBorder, CircleShape)
            .clip(CircleShape)
            .testTag("timeline_zoom_out")
            .clickable { vm.setTimelineZoom(pxPerSec * 0.72f) },
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Default.ZoomOut, contentDescription = "Zoom out timeline", tint = TextPrimary, modifier = Modifier.size(14.dp))
          }
        }
        Surface(
          shape = CircleShape,
          color = StudioSurfaceHighest,
          modifier = Modifier
            .size(26.dp)
            .border(1.dp, StudioBorder, CircleShape)
            .clip(CircleShape)
            .testTag("timeline_zoom_in")
            .clickable { vm.setTimelineZoom(pxPerSec * 1.35f) },
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Default.ZoomIn, contentDescription = "Zoom in timeline", tint = TextPrimary, modifier = Modifier.size(14.dp))
          }
        }

        if (onCloseDrawer != null) {
          Surface(
            shape = CircleShape,
            color = StudioSurfaceHighest,
            modifier = Modifier
              .size(26.dp)
              .border(1.dp, StudioBorder, CircleShape)
              .clip(CircleShape)
              .testTag("btn_close_drawer")
              .clickable { onCloseDrawer() },
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Default.Close, contentDescription = "Close timeline", tint = TextPrimary, modifier = Modifier.size(14.dp))
            }
          }
        }
      }

      // ROW 2: Fixed Non-Scrolling Keyframe Bar permanently below Row 1 (never blinks or wraps)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(StudioSurface.copy(alpha = 0.72f), RoundedCornerShape(7.dp))
          .border(0.8.dp, AmberKeyframe.copy(alpha = 0.28f), RoundedCornerShape(7.dp))
          .padding(horizontal = 3.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        ClipPillAction(
          label = if (uiState.autoKeyframe) "Auto" else "Manual",
          icon = Icons.Default.Diamond,
          tint = if (uiState.autoKeyframe) AmberKeyframe else TextMuted,
          modifier = Modifier.weight(1f),
          onClick = vm::toggleAutoKeyframe,
        )
        ClipPillAction(
          label = "Prev",
          icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
          tint = AmberKeyframe,
          testTag = "btn_prev_kf",
          modifier = Modifier.weight(1f),
          onClick = vm::jumpToPrevKeyframe,
        )
        Surface(
          shape = RoundedCornerShape(99.dp),
          color = AmberKeyframe.copy(alpha = 0.22f),
          modifier = Modifier
            .weight(1f)
            .height(26.dp)
            .border(1.dp, AmberKeyframe.copy(alpha = 0.85f), RoundedCornerShape(99.dp))
            .clip(RoundedCornerShape(99.dp))
            .testTag("btn_add_kf")
            .clickable { vm.addTransformKeyframeAtPlayhead() },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(Icons.Default.Diamond, contentDescription = "Add keyframe", tint = AmberKeyframe, modifier = Modifier.size(11.dp))
            Spacer(Modifier.width(2.dp))
            Text("+Key", fontSize = 9.5.sp, color = AmberKeyframe, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
          }
        }
        ClipPillAction(
          label = "Next",
          icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
          tint = AmberKeyframe,
          testTag = "btn_next_kf",
          modifier = Modifier.weight(1f),
          onClick = vm::jumpToNextKeyframe,
        )
        if (uiState.copiedTransformKeyframe != null) {
          ClipPillAction(
            label = "Paste",
            icon = Icons.Default.ContentPaste,
            tint = CyanElectric,
            testTag = "btn_paste_kf",
            modifier = Modifier.weight(1f),
            onClick = vm::pasteTransformKeyframeAtPlayhead,
          )
        } else {
          ClipPillAction(
            label = "Copy",
            icon = Icons.Default.ContentCopy,
            tint = AmberKeyframe,
            testTag = "btn_copy_kf",
            modifier = Modifier.weight(1f),
            onClick = vm::copyTransformKeyframeAtPlayhead,
          )
        }
        val hasDeletableKf = vm.hasDeletableKeyframeAtPlayhead(uiState)
        Surface(
          shape = RoundedCornerShape(99.dp),
          color = if (hasDeletableKf) RoseAlert.copy(alpha = 0.28f) else CoralAccent.copy(alpha = 0.14f),
          modifier = Modifier
            .weight(1f)
            .height(26.dp)
            .border(
              width = if (hasDeletableKf) 1.2.dp else 0.8.dp,
              color = if (hasDeletableKf) RoseAlert else CoralAccent.copy(alpha = 0.65f),
              shape = RoundedCornerShape(99.dp),
            )
            .clip(RoundedCornerShape(99.dp))
            .testTag("btn_del_kf")
            .clickable { vm.deleteKeyframeNearPlayhead() },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              Icons.Default.DeleteOutline,
              contentDescription = "Delete keyframe",
              tint = if (hasDeletableKf) RoseAlert else CoralAccent,
              modifier = Modifier.size(11.dp),
            )
            Spacer(Modifier.width(2.dp))
            Text(
              "-Key",
              fontSize = 9.5.sp,
              color = if (hasDeletableKf) RoseAlert else CoralAccent,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              softWrap = false,
            )
          }
        }
      }

      // SCENE GROUPING BAR: Multi-select Characters, Backgrounds, Music, Props, GIFs, FX -> reusable Scene Group

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(99.dp),
          color = if (uiState.isTimelineGroupMode) VioletRig.copy(alpha = 0.32f) else StudioSurfaceHighest,
          modifier = Modifier
            .height(26.dp)
            .border(1.dp, if (uiState.isTimelineGroupMode) VioletRig else StudioBorder, RoundedCornerShape(99.dp))
            .clip(RoundedCornerShape(99.dp))
            .testTag("btn_timeline_group_mode")
            .clickable { vm.toggleTimelineGroupMode() },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Icon(Icons.Default.AutoFixHigh, contentDescription = "Group items", tint = VioletRig, modifier = Modifier.size(12.dp))
            Text(
              if (uiState.isTimelineGroupMode) "Cancel Group" else "Group (${uiState.project.timelineGroups.size})",
              fontSize = 9.5.sp,
              color = TextPrimary,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
          }
        }
        if (uiState.project.savedSceneGroups.isNotEmpty()) {
          Surface(
            shape = RoundedCornerShape(99.dp),
            color = if (showSavedGroupsShelf) EmeraldAudio.copy(alpha = 0.28f) else StudioSurfaceHighest,
            modifier = Modifier
              .height(26.dp)
              .border(1.dp, if (showSavedGroupsShelf) EmeraldAudio else StudioBorder, RoundedCornerShape(99.dp))
              .clip(RoundedCornerShape(99.dp))
              .testTag("btn_saved_groups_shelf")
              .clickable { showSavedGroupsShelf = !showSavedGroupsShelf },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                "Saved Scenes (${uiState.project.savedSceneGroups.size})",
                fontSize = 9.5.sp,
                color = EmeraldAudio,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
              )
            }
          }
        }
        // Active Scene Groups in timeline (Tap name -> Jump playhead / Move whole group / Copy @ Playhead / Ungroup)
        uiState.project.timelineGroups.forEach { g ->
          val accent = Color(g.accentColorHex)
          val gEls = uiState.project.elements.filter { it.id in g.elementIds }
          val gAuds = uiState.project.audioTracks.filter { it.id in g.audioTrackIds }
          val count = gEls.size + gAuds.size
          val gStartMs = minOf(
            gEls.minOfOrNull { it.startMs } ?: Long.MAX_VALUE,
            gAuds.minOfOrNull { it.startMs } ?: Long.MAX_VALUE,
          ).takeIf { it != Long.MAX_VALUE } ?: 0L
          val gEndMs = maxOf(
            gEls.maxOfOrNull { it.endMs } ?: 0L,
            gAuds.maxOfOrNull { it.endMs } ?: 0L,
          ).coerceAtLeast(gStartMs)
          val rangeLabel = "${"%.1f".format(gStartMs / 1000f)}–${"%.1f".format(gEndMs / 1000f)}s"
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = accent.copy(alpha = 0.16f),
            modifier = Modifier
              .height(28.dp)
              .border(1.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(8.dp)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Text(
                "${g.name} ($count) $rangeLabel",
                fontSize = 9.5.sp,
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                modifier = Modifier
                  .clip(RoundedCornerShape(4.dp))
                  .clickable { vm.seekTo(gStartMs) }
                  .padding(horizontal = 2.dp),
              )
              Text(
                "◀",
                fontSize = 10.sp,
                color = CyanElectric,
                modifier = Modifier
                  .clickable { vm.moveTimelineGroupBy(g.id, -1000L) }
                  .padding(horizontal = 3.dp),
              )
              Text(
                "▶",
                fontSize = 10.sp,
                color = CyanElectric,
                modifier = Modifier
                  .clickable { vm.moveTimelineGroupBy(g.id, 1000L) }
                  .padding(horizontal = 3.dp),
              )
              Icon(
                Icons.Default.ContentCopy,
                contentDescription = "Copy group to playhead",
                tint = EmeraldAudio,
                modifier = Modifier
                  .size(14.dp)
                  .testTag("btn_dup_group_${g.id}")
                  .clickable { vm.duplicateTimelineGroupAtPlayhead(g.id) },
              )
              Icon(
                Icons.Default.Close,
                contentDescription = "Ungroup",
                tint = RoseAlert,
                modifier = Modifier
                  .size(14.dp)
                  .testTag("btn_ungroup_${g.id}")
                  .clickable { vm.ungroupTimelineGroup(g.id) },
              )
            }
          }
        }
      }

      if (showSavedGroupsShelf && uiState.project.savedSceneGroups.isNotEmpty()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .background(StudioSurface.copy(alpha = 0.85f), RoundedCornerShape(7.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Insert @ Playhead:", fontSize = 9.5.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
          uiState.project.savedSceneGroups.forEach { sg ->
            val accent = Color(sg.accentColorHex)
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = accent.copy(alpha = 0.18f),
              modifier = Modifier
                .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
                .clickable { vm.insertSavedSceneGroupAtPlayhead(sg.id) },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = accent, modifier = Modifier.size(12.dp))
                Text("${sg.name} (${"%.1f".format(sg.durationMs / 1000f)}s)", fontSize = 9.5.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Icon(
                  Icons.Default.DeleteOutline,
                  contentDescription = "Delete saved group",
                  tint = RoseAlert,
                  modifier = Modifier
                    .size(12.dp)
                    .clickable { vm.deleteSavedSceneGroup(sg.id) },
                )
              }
            }
          }
        }
      }

      if (uiState.isTimelineGroupMode) {
        val totalSelected = uiState.timelineGroupSelectedElementIds.size + uiState.timelineGroupSelectedAudioIds.size
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .background(VioletRig.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
            .border(1.dp, VioletRig.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .padding(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            OutlinedTextField(
              value = groupNameInput,
              onValueChange = { groupNameInput = it },
              placeholder = { Text("Scene name ($totalSelected)", fontSize = 10.sp) },
              singleLine = true,
              textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp, color = TextPrimary),
              modifier = Modifier.weight(1f).testTag("input_group_name"),
            )
            Text(
              "All",
              fontSize = 10.sp,
              color = CyanElectric,
              fontWeight = FontWeight.Bold,
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .clickable { vm.selectAllForTimelineGroup() }
                .padding(horizontal = 6.dp, vertical = 4.dp),
            )
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = if (totalSelected > 0) EmeraldAudio else StudioSurfaceHighest,
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .testTag("btn_confirm_create_group")
                .clickable(enabled = totalSelected > 0) {
                  vm.createTimelineGroupFromSelection(groupNameInput, saveToShelf = true)
                  groupNameInput = ""
                },
            ) {
              Text(
                "Create",
                fontSize = 10.sp,
                color = if (totalSelected > 0) StudioVoid else TextMuted,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
              )
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            uiState.project.elements.forEach { el ->
              val checked = el.id in uiState.timelineGroupSelectedElementIds
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (checked) CyanElectric.copy(alpha = 0.28f) else StudioSurfaceHighest,
                modifier = Modifier
                  .border(1.dp, if (checked) CyanElectric else StudioBorder, RoundedCornerShape(6.dp))
                  .clip(RoundedCornerShape(6.dp))
                  .clickable { vm.toggleElementInGroupSelection(el.id) },
              ) {
                Text(
                  text = (if (checked) "✓ " else "") + el.name,
                  fontSize = 9.5.sp,
                  color = if (checked) CyanElectric else TextPrimary,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                  maxLines = 1,
                )
              }
            }
            uiState.project.audioTracks.forEach { tr ->
              val checked = tr.id in uiState.timelineGroupSelectedAudioIds
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (checked) EmeraldAudio.copy(alpha = 0.28f) else StudioSurfaceHighest,
                modifier = Modifier
                  .border(1.dp, if (checked) EmeraldAudio else StudioBorder, RoundedCornerShape(6.dp))
                  .clip(RoundedCornerShape(6.dp))
                  .clickable { vm.toggleAudioInGroupSelection(tr.id) },
              ) {
                Text(
                  text = (if (checked) "✓ ♪ " else "♪ ") + tr.name,
                  fontSize = 9.5.sp,
                  color = if (checked) EmeraldAudio else TextPrimary,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                  maxLines = 1,
                )
              }
            }
          }
        }
      }

      // ROW 3: Exact 5-Column × 2-Row Toolbar per user sketch:
      // Col1: ←1s / 1s→ | Col2: Pose / Split | Col3: Extend / Delete | Col4: Start / End | Col5: Undo / Redo
      if (selectedEl != null || selectedAudio != null) {
        val isAudioOnly = selectedAudio != null && selectedEl == null
        val curStartMs = if (isAudioOnly) (selectedAudio?.startMs ?: 0L) else (selectedEl?.startMs ?: 0L)
        val curEndMs = if (isAudioOnly) (selectedAudio?.endMs ?: 0L) else (selectedEl?.endMs ?: 0L)
        val hasKfAtHead = !isAudioOnly && vm.hasDeletableKeyframeAtPlayhead(uiState)
        val canPose = selectedEl != null && selectedEl.type != StageElementType.BACKGROUND

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(StudioSurfaceHighest.copy(alpha = 0.78f), RoundedCornerShape(8.dp))
            .padding(horizontal = 3.dp, vertical = 3.dp),
          horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          // Col 1: Move Layer ←1s / 1s→
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            ClipPillAction("←1s", Icons.AutoMirrored.Filled.KeyboardArrowLeft, CyanElectric, "clip_move_left", Modifier.fillMaxWidth()) {
              vm.moveSelectedClipBy(-1000L)
            }
            ClipPillAction("1s→", Icons.AutoMirrored.Filled.KeyboardArrowRight, CyanElectric, "clip_move_right", Modifier.fillMaxWidth()) {
              vm.moveSelectedClipBy(1000L)
            }
          }
          // Col 2: Pose / Split
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            ClipPillAction(
              label = "Pose",
              icon = Icons.Default.Tune,
              tint = if (canPose) VioletRig else TextMuted,
              testTag = "clip_pose",
              modifier = Modifier.fillMaxWidth(),
              enabled = canPose,
            ) {
              vm.selectSubTool(BottomSubTool.IK_POSE)
            }
            ClipPillAction("Split", Icons.Default.ContentCut, CyanElectric, "clip_split", Modifier.fillMaxWidth()) {
              val aud = selectedAudio
              if (isAudioOnly && aud != null) vm.splitAudioTrackAtPlayhead(aud.id)
              else vm.splitSelectedAtPlayhead()
            }
          }
          // Col 3: Extend / Delete
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            ClipPillAction(
              label = "Extend",
              icon = Icons.Default.MoreTime,
              tint = EmeraldAudio,
              testTag = "clip_extend",
              modifier = Modifier.fillMaxWidth(),
            ) {
              vm.extendSelectedElement(2000L)
            }
            ClipPillAction(
              label = if (hasKfAtHead) "Del K" else "Delete",
              icon = Icons.Default.DeleteOutline,
              tint = RoseAlert,
              testTag = "clip_delete",
              modifier = Modifier.fillMaxWidth(),
            ) {
              val aud = selectedAudio
              if (isAudioOnly && aud != null) vm.deleteAudioTrack(aud.id)
              else vm.deleteSelectedKeyframeOrElement()
            }
          }
          // Col 4: Manual Start / End time
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            ClipPillAction(
              label = "Start",
              icon = Icons.Default.FirstPage,
              tint = AmberKeyframe,
              testTag = "clip_manual_start",
              modifier = Modifier.fillMaxWidth(),
            ) {
              manualTimeSecInput = "%.2f".format(curStartMs / 1000.0)
              manualTimeError = null
              timeDialogMode = "START"
            }
            ClipPillAction(
              label = "End",
              icon = Icons.Default.LastPage,
              tint = AmberKeyframe,
              testTag = "clip_manual_end",
              modifier = Modifier.fillMaxWidth(),
            ) {
              manualTimeSecInput = "%.2f".format(curEndMs / 1000.0)
              manualTimeError = null
              timeDialogMode = "END"
            }
          }
          // Col 5: Undo / Redo
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            ClipPillAction(
              label = "Undo",
              icon = Icons.AutoMirrored.Filled.Undo,
              tint = if (uiState.canUndo) CyanElectric else TextMuted,
              testTag = "timeline_undo",
              modifier = Modifier.fillMaxWidth(),
              enabled = uiState.canUndo,
              onClick = vm::undo,
            )
            ClipPillAction(
              label = "Redo",
              icon = Icons.AutoMirrored.Filled.Redo,
              tint = if (uiState.canRedo) AmberKeyframe else TextMuted,
              testTag = "timeline_redo",
              modifier = Modifier.fillMaxWidth(),
              enabled = uiState.canRedo,
              onClick = vm::redo,
            )
          }
        }
      }
    }

    // 3. Multi-Track Timeline Canvas (More Vertical Room + Slim Lock/Hide Headers + Fixed-Center Playhead)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f)
        .background(StudioVoid),
    ) {
      Column(
        modifier = Modifier
          .width(80.dp)
          .fillMaxHeight()
          .background(StudioSurface)
          .verticalScroll(vScroll),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(18.dp)
            .background(StudioSurfaceElevated)
            .padding(horizontal = 5.dp),
          contentAlignment = Alignment.CenterStart,
        ) {
          Text("LAYERS", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = TextMuted)
        }
        TrackHeaderCell(
          title = "Cam",
          accentColor = AmberKeyframe,
          isSelected = uiState.selectedElementId == null && uiState.selectedAudioTrackId == null,
          heightDp = 30.dp,
          trailing = { Icon(Icons.Default.Videocam, contentDescription = null, tint = AmberKeyframe, modifier = Modifier.size(11.dp)) },
          onClick = {
            vm.selectElement(null)
            vm.selectAudioTrack(null)
            vm.selectSubTool(BottomSubTool.CAMERA_MOTION)
          },
        )
        elementsByLane.forEach { (laneIdx, laneElements) ->
          val activeEl = laneElements.firstOrNull { it.id == uiState.selectedElementId }
            ?: laneElements.firstOrNull { uiState.playheadMs in it.startMs..it.endMs }
            ?: laneElements.firstOrNull()
          val accent = activeEl?.let { elementTrackColor(it.type) } ?: TextMuted
          val titlePrefix = if (activeEl?.type == StageElementType.BACKGROUND) "BG: " else ""
          val headerTitle = if (activeEl != null) {
            val extra = if (laneElements.size > 1) " (${laneElements.size})" else ""
            "$titlePrefix${activeEl.name}$extra"
          } else {
            "Row ${laneIdx + 1}"
          }
          TrackHeaderCell(
            title = headerTitle,
            accentColor = accent,
            isSelected = (activeEl != null && activeEl.id == uiState.selectedElementId) || uiState.selectedTimelineLane == laneIdx,
            dimmed = activeEl != null && !activeEl.visible,
            heightDp = 38.dp,
            trailing = {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(1.dp),
              ) {
                Box(
                  modifier = Modifier
                    .width(14.dp)
                    .height(26.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .testTag("track_delete_${laneIdx}")
                    .clickable { vm.deleteTimelineVisualLane(laneIdx) },
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete lane",
                    tint = RoseAlert,
                    modifier = Modifier.size(11.dp),
                  )
                }
                if (activeEl != null) {
                  Box(
                    modifier = Modifier
                      .width(15.dp)
                      .height(26.dp)
                      .clip(RoundedCornerShape(3.dp))
                      .testTag("track_lock_${activeEl.id}")
                      .clickable { vm.toggleElementLock(activeEl.id) },
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = if (activeEl.locked) Icons.Default.Lock else Icons.Default.LockOpen,
                      contentDescription = if (activeEl.locked) "Unlock layer" else "Lock layer",
                      tint = if (activeEl.locked) AmberKeyframe else TextMuted.copy(alpha = 0.7f),
                      modifier = Modifier.size(11.dp),
                    )
                  }
                  Box(
                    modifier = Modifier
                      .width(15.dp)
                      .height(26.dp)
                      .clip(RoundedCornerShape(3.dp))
                      .testTag("track_hide_${activeEl.id}")
                      .clickable { vm.toggleElementVisibility(activeEl.id) },
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = if (activeEl.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                      contentDescription = if (activeEl.visible) "Hide layer" else "Show layer",
                      tint = if (activeEl.visible) TextSecondary else CoralAccent,
                      modifier = Modifier.size(11.dp),
                    )
                  }
                }
              }
            },
            onClick = { vm.selectTimelineLane(laneIdx) },
          )
        }
        audioByLane.forEach { (audioLaneIdx, laneTracks) ->
          val activeTr = laneTracks.firstOrNull { it.id == uiState.selectedAudioTrackId }
            ?: laneTracks.firstOrNull { uiState.playheadMs in it.startMs..it.endMs }
            ?: laneTracks.firstOrNull()
          val headerTitle = if (activeTr != null) {
            val extra = if (laneTracks.size > 1) " (${laneTracks.size})" else ""
            "${activeTr.name}$extra"
          } else {
            "Audio ${audioLaneIdx + 1}"
          }
          TrackHeaderCell(
            title = headerTitle,
            accentColor = EmeraldAudio,
            isSelected = ((activeTr != null && activeTr.id == uiState.selectedAudioTrackId) || uiState.selectedAudioLane == audioLaneIdx) && uiState.selectedElementId == null,
            dimmed = activeTr?.muted == true,
            heightDp = 38.dp,
            trailing = {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(1.dp),
              ) {
                Box(
                  modifier = Modifier
                    .width(14.dp)
                    .height(26.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .testTag("audio_track_delete_${audioLaneIdx}")
                    .clickable { vm.deleteTimelineAudioLane(audioLaneIdx) },
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete audio lane",
                    tint = RoseAlert,
                    modifier = Modifier.size(11.dp),
                  )
                }
                if (activeTr != null) {
                  Box(
                    modifier = Modifier
                      .width(15.dp)
                      .height(26.dp)
                      .clip(RoundedCornerShape(3.dp))
                      .clickable { vm.updateAudioTrackControls(activeTr.id, muted = !activeTr.muted) },
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = if (activeTr.muted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                      contentDescription = "Mute toggle",
                      tint = if (activeTr.muted) CoralAccent else EmeraldAudio,
                      modifier = Modifier.size(11.dp),
                    )
                  }
                }
              }
            },
            onClick = {
              vm.selectElement(null)
              vm.selectAudioLane(audioLaneIdx)
            },
          )
        }
      }

      BoxWithConstraints(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      ) {
        val vpWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val halfVpDp = with(density) { (vpWidthPx / 2f).toDp() }
        val pxPerSecFloat = with(density) { pxPerSec.dp.toPx() }.coerceAtLeast(1f)
        var isProgrammaticScroll by remember { mutableStateOf(false) }

        LaunchedEffect(uiState.playheadMs, pxPerSecFloat, hScroll.maxValue) {
          if (!hScroll.isScrollInProgress) {
            val target = ((uiState.playheadMs / 1000f) * pxPerSecFloat).roundToInt().coerceIn(0, hScroll.maxValue)
            if (abs(hScroll.value - target) > 1) {
              isProgrammaticScroll = true
              try {
                hScroll.scrollTo(target)
              } finally {
                isProgrammaticScroll = false
              }
            }
          }
        }

        LaunchedEffect(pxPerSecFloat) {
          snapshotFlow { Triple(hScroll.value, hScroll.maxValue, hScroll.isScrollInProgress) }.collect { (v, maxV, inProg) ->
            if (inProg && !isProgrammaticScroll && !uiState.isPlaying) {
              val ms = ((v / pxPerSecFloat) * 1000f).roundToLong()
              vm.seekTo(ms)
              // Dynamically expand right-side runway whenever user scrolls near current right edge
              if (maxV > 0 && v >= maxV - vpWidthPx * 0.75f && horizonMs < StudioViewModel.MAX_PROJECT_DURATION_MS) {
                horizonMs = (horizonMs + 45_000L).coerceAtMost(StudioViewModel.MAX_PROJECT_DURATION_MS)
              }
            }
          }
        }

        val latestPxPerSec by rememberUpdatedState(pxPerSec)
        Box(
          modifier = Modifier
            .fillMaxSize()
            .pointerInput(vm) {
              awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                while (true) {
                  val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                  val pressed = event.changes.filter { it.pressed }
                  if (pressed.isEmpty()) break
                  if (pressed.size >= 2) {
                    val zoom = event.calculateZoom()
                    if (zoom.isFinite() && abs(zoom - 1f) > 0.008f) {
                      vm.setTimelineZoom(latestPxPerSec * zoom)
                    }
                    event.changes.forEach { it.consume() }
                  }
                }
              }
            }
            .horizontalScroll(hScroll),
        ) {
          Row(modifier = Modifier.verticalScroll(vScroll)) {
            Spacer(Modifier.width(halfVpDp))
            Column(modifier = Modifier.width(timelineWidthDp)) {
              // Viewport-culled Crisp Time Ruler (fast even at 20+ minutes!)
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(18.dp)
                  .background(StudioSurfaceElevated)
                  .pointerInput(horizonMs, pxPerSecFloat) {
                    detectTapGestures { pos ->
                      val ms = ((pos.x / pxPerSecFloat) * 1000f).roundToLong()
                      vm.seekTo(ms)
                    }
                  },
              ) {
                val labelPaint = remember {
                  android.graphics.Paint().apply {
                    isAntiAlias = true
                    textSize = 18f
                    color = TextMuted.toArgb()
                  }
                }
                Canvas(modifier = Modifier.fillMaxWidth().height(18.dp)) {
                  val maxSec = (horizonMs / 1000L).toInt()
                  val visibleFirstSec = ((hScroll.value - vpWidthPx) / pxPerSecFloat).toInt().coerceAtLeast(0)
                  val visibleLastSec = ((hScroll.value + vpWidthPx * 2f) / pxPerSecFloat).toInt().coerceAtMost(maxSec)
                  val labelStepSec = when {
                    pxPerSecFloat >= 85f -> 1
                    pxPerSecFloat >= 42f -> 2
                    pxPerSecFloat >= 20f -> 5
                    else -> 15
                  }
                  for (s in visibleFirstSec..visibleLastSec) {
                    val x = s * pxPerSecFloat
                    val isMajor = s % labelStepSec == 0
                    if (isMajor) {
                      drawLine(TextMuted.copy(alpha = 0.78f), Offset(x, size.height * 0.44f), Offset(x, size.height), strokeWidth = 1.2f)
                      drawIntoCanvas { c ->
                        c.nativeCanvas.drawText(formatRulerTick(s), x + 3f, size.height * 0.42f, labelPaint)
                      }
                    } else if (pxPerSecFloat >= 35f) {
                      drawLine(StudioBorder.copy(alpha = 0.5f), Offset(x, size.height * 0.68f), Offset(x, size.height), strokeWidth = 0.8f)
                    }
                  }
                }
              }

              // Camera Keyframes Lane
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(30.dp)
                  .background(StudioSurface.copy(alpha = 0.55f))
                  .border(0.5.dp, StudioBorder.copy(alpha = 0.3f)),
              ) {
                project.cameraKeyframes.forEach { kf ->
                  val isSelKf = uiState.selectedElementId == null && uiState.selectedKeyframeTimeMs != null && abs(uiState.selectedKeyframeTimeMs - kf.timeMs) <= 20L
                  KeyframeDiamondMarker(
                    offsetX = ((kf.timeMs / 1000f) * pxPerSec).dp,
                    color = AmberKeyframe,
                    laneHeightDp = 30.dp,
                    selected = isSelKf,
                  ) { vm.selectKeyframeAt(null, kf.timeMs) }
                }
              }

              // Grouped Multi-Clip Visual Lanes (supports split/create on same row + hold & drag across rows)
              elementsByLane.forEach { (laneIdx, laneElements) ->
                MultiClipElementLane(
                  laneIdx = laneIdx,
                  maxLane = maxVisualLane.coerceAtLeast(0),
                  elements = laneElements,
                  selectedElementId = uiState.selectedElementId,
                  selectedKeyframeTimeMs = uiState.selectedKeyframeTimeMs,
                  isLaneSelected = uiState.selectedTimelineLane == laneIdx,
                  pxPerSec = pxPerSec,
                  pxPerSecFloat = pxPerSecFloat,
                  laneHeightPx = laneHeightPx,
                  onSelectLane = { vm.selectTimelineLane(laneIdx) },
                  onSelectElement = { vm.selectElement(it) },
                  onSelectKeyframe = { elId, tMs -> vm.selectKeyframeAt(elId, tMs) },
                  onTrim = { id, newStart, newEnd -> vm.updateElementTiming(id, newStart, newEnd) },
                  onMoveToLane = { id, nextLane -> vm.moveElementToLane(id, nextLane) },
                  onTapTransitionBadge = { id ->
                    vm.selectElement(id)
                    vm.selectSubTool(BottomSubTool.TRANSITIONS)
                  },
                )
              }

              // Grouped Multi-Clip Audio Waveform Lanes (supports split on same row + hold & drag across rows)
              audioByLane.forEach { (audioLaneIdx, laneTracks) ->
                MultiClipAudioLane(
                  laneIdx = audioLaneIdx,
                  maxLane = maxAudioLane.coerceAtLeast(0),
                  tracks = laneTracks,
                  selectedAudioId = if (uiState.selectedElementId == null) uiState.selectedAudioTrackId else null,
                  isLaneSelected = uiState.selectedAudioLane == audioLaneIdx && uiState.selectedElementId == null,
                  pxPerSec = pxPerSec,
                  pxPerSecFloat = pxPerSecFloat,
                  laneHeightPx = laneHeightPx,
                  onSelectLane = {
                    vm.selectElement(null)
                    vm.selectAudioLane(audioLaneIdx)
                  },
                  onSelectTrack = { id ->
                    vm.selectElement(null)
                    vm.selectAudioTrack(id)
                  },
                  onTrim = { id, newStart, newTrimStart, newTrimEnd ->
                    vm.trimAudioTrack(id, newStart, newTrimStart, newTrimEnd)
                  },
                  onMoveToLane = { id, nextLane -> vm.moveAudioTrackToLane(id, nextLane) },
                )
              }
            }
            Spacer(Modifier.width(halfVpDp))
          }
        }

        // Fixed-Center Playhead anchored permanently in the center of the track viewport
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier
            .align(Alignment.TopCenter)
            .fillMaxHeight()
            .testTag("timeline_center_playhead"),
        ) {
          Box(
            modifier = Modifier
              .size(9.dp)
              .rotate(45f)
              .background(CyanElectric)
              .border(1.dp, StudioVoid),
          )
          Box(
            modifier = Modifier
              .width(2.dp)
              .weight(1f)
              .background(CyanElectric),
          )
        }
      }
    }

    // Add Button docked BELOW timeline layers (as requested)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(StudioSurfaceElevated)
        .border(0.5.dp, StudioBorder)
        .padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Start,
    ) {
      Box {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = CyanElectric,
          modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .testTag("timeline_add_button")
            .clickable { showAddMenu = true },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Default.Add, contentDescription = "Add layer", tint = StudioVoid, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Add Layer", fontSize = 11.sp, color = StudioVoid, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
          }
        }
        DropdownMenu(
          expanded = showAddMenu,
          onDismissRequest = { showAddMenu = false },
          containerColor = StudioSurfaceElevated,
        ) {
          DropdownMenuItem(text = { Text("Add Scene / Background (60)", fontSize = 12.sp, color = VioletRig) }, onClick = { showAddMenu = false; vm.selectSubTool(BottomSubTool.SCENES) })
          DropdownMenuItem(text = { Text("Add Character / Animal (216+)", fontSize = 12.sp, color = TextPrimary) }, onClick = { showAddMenu = false; vm.selectSubTool(BottomSubTool.CHARACTERS) })
          DropdownMenuItem(text = { Text("Add Vehicle (62)", fontSize = 12.sp, color = TextPrimary) }, onClick = { showAddMenu = false; vm.selectSubTool(BottomSubTool.VEHICLES) })
          DropdownMenuItem(text = { Text("Add Daily Prop (76+)", fontSize = 12.sp, color = TextPrimary) }, onClick = { showAddMenu = false; vm.selectSubTool(BottomSubTool.DAILY_PROPS) })
          DropdownMenuItem(text = { Text("Import Video / Photo / Audio", fontSize = 12.sp, color = TextPrimary) }, onClick = { showAddMenu = false; vm.selectSubTool(BottomSubTool.MEDIA_IMPORT) })
          DropdownMenuItem(text = { Text("Add Live Props (${com.example.studio.model.LiveNatureFx.entries.size} Live)", fontSize = 12.sp, color = TextPrimary) }, onClick = { showAddMenu = false; vm.selectSubTool(BottomSubTool.NATURE_FX) })
          DropdownMenuItem(text = { Text("Add Particle FX (10)", fontSize = 12.sp, color = TextPrimary) }, onClick = { showAddMenu = false; vm.selectSubTool(BottomSubTool.PARTICLES) })
          DropdownMenuItem(text = { Text("Add Sticker & PNG (${com.example.studio.model.StickerPreset.entries.size})", fontSize = 12.sp, color = TextPrimary) }, onClick = { showAddMenu = false; vm.selectSubTool(BottomSubTool.STICKERS) })
          DropdownMenuItem(text = { Text("Add Text / Title", fontSize = 12.sp, color = TextPrimary) }, onClick = { showAddMenu = false; vm.selectSubTool(BottomSubTool.TEXT_TITLES) })
          DropdownMenuItem(text = { Text("Add Voice / Audio", fontSize = 12.sp, color = TextPrimary) }, onClick = { showAddMenu = false; vm.selectSubTool(BottomSubTool.MIC_VOICE) })
        }
      }
    }
  }

  // Manual Start / End Time Dialog
  val activeTimeMode = timeDialogMode
  if (activeTimeMode != null) {
    val isStart = activeTimeMode == "START"
    AlertDialog(
      onDismissRequest = { timeDialogMode = null },
      containerColor = StudioSurfaceElevated,
      title = {
        Text(
          text = if (isStart) "Set Layer Start Time" else "Set Layer End Time",
          color = TextPrimary,
          fontWeight = FontWeight.Bold,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Time seconds mein dalein (jaise 2.5 ya 12):",
            fontSize = 12.sp,
            color = TextSecondary,
          )
          OutlinedTextField(
            value = manualTimeSecInput,
            onValueChange = {
              manualTimeSecInput = it
              manualTimeError = null
            },
            label = { Text(if (isStart) "Start (seconds)" else "End (seconds)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("manual_time_input"),
          )
          manualTimeError?.let { err ->
            Text(err, color = RoseAlert, fontSize = 11.sp)
          }
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            val sec = manualTimeSecInput.trim().replace(',', '.').toDoubleOrNull()
            if (sec == null || sec < 0.0) {
              manualTimeError = "Sahi number dalein (0 ya usse bada)."
            } else {
              val ms = (sec * 1000.0).roundToLong()
              if (isStart) vm.setSelectedClipStartMs(ms) else vm.setSelectedClipEndMs(ms)
              timeDialogMode = null
            }
          },
          modifier = Modifier.testTag("manual_time_apply"),
        ) {
          Text("Set", color = CyanElectric, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { timeDialogMode = null }) {
          Text("Cancel", color = TextSecondary)
        }
      },
    )
  }
}

@Composable
private fun ClipPillAction(
  label: String,
  icon: ImageVector,
  tint: Color,
  testTag: String? = null,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  onClick: () -> Unit,
) {
  val m = if (testTag != null) modifier.testTag(testTag) else modifier
  Surface(
    shape = RoundedCornerShape(99.dp),
    color = StudioSurfaceElevated,
    modifier = m
      .height(28.dp)
      .alpha(if (enabled) 1f else 0.45f)
      .border(1.dp, tint.copy(alpha = 0.62f), RoundedCornerShape(99.dp))
      .clip(RoundedCornerShape(99.dp))
      .clickable(enabled = enabled) { onClick() },
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(11.dp))
      Spacer(Modifier.width(2.dp))
      Text(
        text = label,
        fontSize = 9.5.sp,
        color = tint,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        softWrap = false,
      )
    }
  }
}

@Composable
private fun TrackHeaderCell(
  title: String,
  accentColor: Color,
  isSelected: Boolean,
  dimmed: Boolean = false,
  heightDp: Dp = 38.dp,
  trailing: (@Composable () -> Unit)? = null,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(heightDp)
      .background(if (isSelected) StudioSurfaceHighest else StudioSurface)
      .border(0.5.dp, if (isSelected) CyanElectric.copy(alpha = 0.6f) else StudioBorder.copy(alpha = 0.3f))
      .clickable { onClick() }
      .padding(start = 2.dp, end = 1.dp)
      .alpha(if (dimmed) 0.45f else 1f),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier
        .size(3.5.dp)
        .clip(CircleShape)
        .background(accentColor),
    )
    Spacer(Modifier.width(2.dp))
    Text(
      text = title,
      fontSize = 8.5.sp,
      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
      color = if (isSelected) TextPrimary else TextSecondary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
    if (trailing != null) {
      Spacer(Modifier.width(1.dp))
      trailing()
    }
  }
}

@Composable
private fun MultiClipElementLane(
  laneIdx: Int,
  maxLane: Int,
  elements: List<StageElement>,
  selectedElementId: String?,
  selectedKeyframeTimeMs: Long?,
  isLaneSelected: Boolean,
  pxPerSec: Float,
  pxPerSecFloat: Float,
  laneHeightPx: Float,
  onSelectLane: () -> Unit,
  onSelectElement: (String) -> Unit,
  onSelectKeyframe: (String, Long) -> Unit,
  onTrim: (String, Long, Long) -> Unit,
  onMoveToLane: (String, Int) -> Unit,
  onTapTransitionBadge: (String) -> Unit,
) {
  val haptic = LocalHapticFeedback.current
  val latestLaneIdx by rememberUpdatedState(laneIdx)
  val latestMaxLane by rememberUpdatedState(maxLane)

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(38.dp)
      .background(if (isLaneSelected) CyanElectric.copy(alpha = 0.06f) else Color.Transparent)
      .border(0.5.dp, if (isLaneSelected) CyanElectric.copy(alpha = 0.45f) else StudioBorder.copy(alpha = 0.25f))
      .pointerInput(laneIdx) {
        detectTapGestures(onTap = { onSelectLane() })
      },
  ) {
    elements.forEachIndexed { idx, element ->
      androidx.compose.runtime.key(element.id) {
      val accent = elementTrackColor(element.type)
      val isSelected = element.id == selectedElementId
      val startDp = ((element.startMs / 1000f) * pxPerSec).dp
      val widthDp = (((element.endMs - element.startMs).coerceAtLeast(250L) / 1000f) * pxPerSec).coerceAtLeast(38f).dp
      var isHoldingMove by remember(element.id) { mutableStateOf(false) }
      var accumDragY by remember(element.id) { mutableFloatStateOf(0f) }

      val latestStartMs by rememberUpdatedState(element.startMs)
      val latestEndMs by rememberUpdatedState(element.endMs)
      val latestLocked by rememberUpdatedState(element.locked)
      val latestPxPerSec by rememberUpdatedState(pxPerSecFloat)

      Row(
        modifier = Modifier
          .offset(x = startDp)
          .width(widthDp)
          .height(32.dp)
          .align(Alignment.CenterStart)
          .clip(RoundedCornerShape(6.dp))
          .background(accent.copy(alpha = if (isHoldingMove) 0.52f else if (isSelected) 0.36f else 0.18f))
          .border(
            width = if (isHoldingMove) 2.dp else if (isSelected) 1.5.dp else 1.dp,
            color = if (isHoldingMove) AmberKeyframe else if (isSelected) CyanElectric else accent.copy(alpha = 0.7f),
            shape = RoundedCornerShape(6.dp),
          )
          .alpha(if (element.visible) 1f else 0.40f)
          .testTag("timeline_clip_${element.id}"),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .width(15.dp)
            .fillMaxHeight()
            .background(accent.copy(alpha = 0.90f))
            .testTag("trim_left_${element.id}")
            .pointerInput(element.id) {
              detectDragGestures { change, drag ->
                change.consume()
                if (latestLocked) return@detectDragGestures
                val dMs = ((drag.x / latestPxPerSec) * 1000f).roundToLong()
                onTrim(element.id, latestStartMs + dMs, latestEndMs)
              }
            },
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier
              .width(2.5.dp)
              .height(14.dp)
              .clip(RoundedCornerShape(99.dp))
              .background(StudioVoid.copy(alpha = 0.8f)),
          )
        }

        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .pointerInput(element.id) {
              detectTapGestures(onTap = { onSelectElement(element.id) })
            }
            .pointerInput(element.id) {
              detectDragGesturesAfterLongPress(
                onDragStart = {
                  onSelectElement(element.id)
                  accumDragY = 0f
                  if (!latestLocked) {
                    isHoldingMove = true
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                  }
                },
                onDragEnd = {
                  isHoldingMove = false
                  accumDragY = 0f
                },
                onDragCancel = {
                  isHoldingMove = false
                  accumDragY = 0f
                },
              ) { change, drag ->
                change.consume()
                if (latestLocked) return@detectDragGesturesAfterLongPress
                val dMs = ((drag.x / latestPxPerSec) * 1000f).roundToLong()
                val span = (latestEndMs - latestStartMs).coerceAtLeast(200L)
                val newStart = (latestStartMs + dMs).coerceAtLeast(0L)
                onTrim(element.id, newStart, newStart + span)

                accumDragY += drag.y
                val threshold = laneHeightPx * 0.72f
                if (abs(accumDragY) >= threshold) {
                  val step = if (accumDragY > 0f) 1 else -1
                  val nextLane = (latestLaneIdx + step).coerceIn(0, latestMaxLane + 1)
                  if (nextLane != latestLaneIdx) {
                    onMoveToLane(element.id, nextLane)
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  }
                  accumDragY -= step * laneHeightPx
                }
              }
            }
            .padding(horizontal = 4.dp),
          contentAlignment = Alignment.CenterStart,
        ) {
          val prefix = if (element.type == StageElementType.BACKGROUND) "BG • " else ""
          Text(
            text = "$prefix${element.name}",
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Box(
          modifier = Modifier
            .width(15.dp)
            .fillMaxHeight()
            .background(accent.copy(alpha = 0.90f))
            .testTag("trim_right_${element.id}")
            .pointerInput(element.id) {
              detectDragGestures { change, drag ->
                change.consume()
                if (latestLocked) return@detectDragGestures
                val dMs = ((drag.x / latestPxPerSec) * 1000f).roundToLong()
                onTrim(element.id, latestStartMs, latestEndMs + dMs)
              }
            },
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier
              .width(2.5.dp)
              .height(14.dp)
              .clip(RoundedCornerShape(99.dp))
              .background(StudioVoid.copy(alpha = 0.8f)),
          )
        }
      }

      val prevClip = if (idx > 0) elements[idx - 1] else null
      val hasAdjLeft = element.type != StageElementType.BACKGROUND && prevClip != null && abs(prevClip.endMs - element.startMs) <= 160L
      if (hasAdjLeft) {
        val hasTransition = element.inTransition != TransitionType.NONE
        Surface(
          shape = RoundedCornerShape(4.dp),
          color = if (hasTransition) AmberKeyframe else StudioSurfaceElevated,
          modifier = Modifier
            .offset(x = (startDp - 11.dp).coerceAtLeast(0.dp), y = 9.dp)
            .size(22.dp, 20.dp)
            .border(1.dp, if (hasTransition) StudioVoid else CyanElectric, RoundedCornerShape(4.dp))
            .clip(RoundedCornerShape(4.dp))
            .testTag("transition_badge_${element.id}")
            .clickable { onTapTransitionBadge(element.id) },
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Default.SwapHoriz,
              contentDescription = "Clip transition",
              tint = if (hasTransition) StudioVoid else CyanElectric,
              modifier = Modifier.size(13.dp),
            )
          }
        }
      }

      fun isKfSel(timeMs: Long): Boolean =
        selectedElementId == element.id && selectedKeyframeTimeMs != null && abs(selectedKeyframeTimeMs - timeMs) <= 20L

      element.transformKeyframes.forEach { kf ->
        KeyframeDiamondMarker(((kf.timeMs / 1000f) * pxPerSec).dp, AmberKeyframe, selected = isKfSel(kf.timeMs)) {
          onSelectKeyframe(element.id, kf.timeMs)
        }
      }
      element.actionKeyframes.forEach { kf ->
        KeyframeDiamondMarker(((kf.timeMs / 1000f) * pxPerSec).dp, CyanElectric, selected = isKfSel(kf.timeMs)) {
          onSelectKeyframe(element.id, kf.timeMs)
        }
      }
      element.upperActionKeyframes.forEach { kf ->
        KeyframeDiamondMarker(((kf.timeMs / 1000f) * pxPerSec).dp, EmeraldAudio, selected = isKfSel(kf.timeMs)) {
          onSelectKeyframe(element.id, kf.timeMs)
        }
      }
      element.lowerActionKeyframes.forEach { kf ->
        KeyframeDiamondMarker(((kf.timeMs / 1000f) * pxPerSec).dp, Color(0xFFF59E0B), selected = isKfSel(kf.timeMs)) {
          onSelectKeyframe(element.id, kf.timeMs)
        }
      }
      element.poseKeyframes.forEach { kf ->
        KeyframeDiamondMarker(((kf.timeMs / 1000f) * pxPerSec).dp, VioletRig, selected = isKfSel(kf.timeMs)) {
          onSelectKeyframe(element.id, kf.timeMs)
        }
      }
      element.linkKeyframes.forEach { kf ->
        KeyframeDiamondMarker(((kf.timeMs / 1000f) * pxPerSec).dp, CoralAccent, selected = isKfSel(kf.timeMs)) {
          onSelectKeyframe(element.id, kf.timeMs)
        }
      }
      element.expressionKeyframes.forEach { kf ->
        KeyframeDiamondMarker(((kf.timeMs / 1000f) * pxPerSec).dp, Color(0xFFF472B6), selected = isKfSel(kf.timeMs)) {
          onSelectKeyframe(element.id, kf.timeMs)
        }
      }
      }
    }
  }

}

@Composable
private fun MultiClipAudioLane(
  laneIdx: Int,
  maxLane: Int,
  tracks: List<AudioClipTrack>,
  selectedAudioId: String?,
  isLaneSelected: Boolean,
  pxPerSec: Float,
  pxPerSecFloat: Float,
  laneHeightPx: Float,
  onSelectLane: () -> Unit,
  onSelectTrack: (String) -> Unit,
  onTrim: (trackId: String, newStartMs: Long, newTrimStartMs: Long, newTrimEndMs: Long) -> Unit,
  onMoveToLane: (trackId: String, targetLane: Int) -> Unit,
) {
  val haptic = LocalHapticFeedback.current
  val latestLaneIdx by rememberUpdatedState(laneIdx)
  val latestMaxLane by rememberUpdatedState(maxLane)

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(38.dp)
      .background(if (isLaneSelected) EmeraldAudio.copy(alpha = 0.07f) else Color.Transparent)
      .border(0.5.dp, if (isLaneSelected) EmeraldAudio.copy(alpha = 0.45f) else StudioBorder.copy(alpha = 0.25f))
      .pointerInput(laneIdx) {
        detectTapGestures(onTap = { onSelectLane() })
      },
  ) {
    tracks.forEach { track ->
      androidx.compose.runtime.key(track.id) {
      val isSelected = track.id == selectedAudioId
      val startDp = ((track.startMs / 1000f) * pxPerSec).dp
      val widthDp = ((track.effectiveDurationMs.coerceAtLeast(300L) / 1000f) * pxPerSec).coerceAtLeast(38f).dp
      var isHoldingMove by remember(track.id) { mutableStateOf(false) }
      var accumDragY by remember(track.id) { mutableFloatStateOf(0f) }

      val latestStartMs by rememberUpdatedState(track.startMs)
      val latestTrimStartMs by rememberUpdatedState(track.trimStartMs)
      val latestTrimEndMs by rememberUpdatedState(track.trimEndMs)
      val latestSpeed by rememberUpdatedState(track.speed)
      val latestDurationMs by rememberUpdatedState(track.durationMs)
      val latestPxPerSec by rememberUpdatedState(pxPerSecFloat)

      Row(
        modifier = Modifier
          .offset(x = startDp)
          .width(widthDp)
          .height(32.dp)
          .align(Alignment.CenterStart)
          .clip(RoundedCornerShape(6.dp))
          .background(EmeraldAudio.copy(alpha = if (track.muted) 0.10f else if (isHoldingMove) 0.48f else if (isSelected) 0.32f else 0.18f))
          .border(
            width = if (isHoldingMove) 2.dp else if (isSelected) 1.5.dp else 1.dp,
            color = if (isHoldingMove) AmberKeyframe else if (isSelected) CyanElectric else EmeraldAudio,
            shape = RoundedCornerShape(6.dp),
          )
          .testTag("audio_clip_${track.id}"),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .width(14.dp)
            .fillMaxHeight()
            .background(EmeraldAudio.copy(alpha = 0.85f))
            .testTag("audio_trim_left_${track.id}")
            .pointerInput(track.id) {
              detectDragGestures { change, drag ->
                change.consume()
                val dMs = ((drag.x / latestPxPerSec) * 1000f).roundToLong()
                val dSrc = (dMs * latestSpeed).roundToLong()
                val newTrimStart = (latestTrimStartMs + dSrc).coerceIn(0L, (latestTrimEndMs - 200L).coerceAtLeast(0L))
                val actualDelta = ((newTrimStart - latestTrimStartMs) / latestSpeed).roundToLong()
                onTrim(track.id, (latestStartMs + actualDelta).coerceAtLeast(0L), newTrimStart, latestTrimEndMs)
              }
            },
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier
              .width(2.5.dp)
              .height(14.dp)
              .clip(RoundedCornerShape(99.dp))
              .background(StudioVoid.copy(alpha = 0.8f)),
          )
        }

        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .pointerInput(track.id) {
              detectTapGestures(onTap = { onSelectTrack(track.id) })
            }
            .pointerInput(track.id) {
              detectDragGesturesAfterLongPress(
                onDragStart = {
                  onSelectTrack(track.id)
                  accumDragY = 0f
                  isHoldingMove = true
                  haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                },
                onDragEnd = {
                  isHoldingMove = false
                  accumDragY = 0f
                },
                onDragCancel = {
                  isHoldingMove = false
                  accumDragY = 0f
                },
              ) { change, drag ->
                change.consume()
                val dMs = ((drag.x / latestPxPerSec) * 1000f).roundToLong()
                onTrim(track.id, (latestStartMs + dMs).coerceAtLeast(0L), latestTrimStartMs, latestTrimEndMs)

                accumDragY += drag.y
                val threshold = laneHeightPx * 0.72f
                if (abs(accumDragY) >= threshold) {
                  val step = if (accumDragY > 0f) 1 else -1
                  val nextLane = (latestLaneIdx + step).coerceIn(0, latestMaxLane + 1)
                  if (nextLane != latestLaneIdx) {
                    onMoveToLane(track.id, nextLane)
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  }
                  accumDragY -= step * laneHeightPx
                }
              }
            },
        ) {
          Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 4.dp)) {
            val env = track.amplitudeEnvelope
            if (env.isNotEmpty()) {
              val bars = (size.width / 3f).toInt().coerceIn(8, 120)
              val step = size.width / bars
              for (i in 0 until bars) {
                val envIdx = ((i.toFloat() / bars) * env.size).toInt().coerceIn(0, env.lastIndex)
                val h = (env[envIdx] * size.height).coerceAtLeast(2f)
                val yTop = (size.height - h) * 0.5f
                drawLine(
                  color = if (track.muted) TextMuted else EmeraldAudio,
                  start = Offset(i * step, yTop),
                  end = Offset(i * step, yTop + h),
                  strokeWidth = 2f,
                )
              }
            }
          }
        }

        Box(
          modifier = Modifier
            .width(14.dp)
            .fillMaxHeight()
            .background(EmeraldAudio.copy(alpha = 0.85f))
            .testTag("audio_trim_right_${track.id}")
            .pointerInput(track.id) {
              detectDragGestures { change, drag ->
                change.consume()
                val dMs = ((drag.x / latestPxPerSec) * 1000f).roundToLong()
                val dSrc = (dMs * latestSpeed).roundToLong()
                val newTrimEnd = (latestTrimEndMs + dSrc).coerceIn((latestTrimStartMs + 200L).coerceAtMost(latestDurationMs), latestDurationMs)
                onTrim(track.id, latestStartMs, latestTrimStartMs, newTrimEnd)
              }
            },
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier
              .width(2.5.dp)
              .height(14.dp)
              .clip(RoundedCornerShape(99.dp))
              .background(StudioVoid.copy(alpha = 0.8f)),
          )
        }
      }
      }
    }
  }
}

@Composable
private fun KeyframeDiamondMarker(
  offsetX: Dp,
  color: Color,
  laneHeightDp: Dp = 38.dp,
  selected: Boolean = false,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .offset(x = offsetX - 14.dp, y = 0.dp)
      .size(28.dp, laneHeightDp)
      .clickable { onClick() },
    contentAlignment = Alignment.Center,
  ) {
    if (selected) {
      Box(
        modifier = Modifier
          .size(18.dp)
          .background(Color.White.copy(alpha = 0.22f), CircleShape)
          .border(1.5.dp, Color.White, CircleShape),
      )
    }
    Icon(
      imageVector = Icons.Default.Diamond,
      contentDescription = "Keyframe",
      tint = if (selected) Color.White else color,
      modifier = Modifier.size(if (selected) 13.dp else 11.dp),
    )
  }
}

private fun elementTrackColor(type: StageElementType): Color = when (type) {
  StageElementType.CHARACTER -> CyanElectric
  StageElementType.PROP_VEHICLE -> CoralAccent
  StageElementType.BACKGROUND -> VioletRig
  StageElementType.IMAGE_PNG -> Color(0xFF60A5FA)
  StageElementType.VIDEO_CLIP -> Color(0xFFF472B6)
  StageElementType.TEXT_OVERLAY -> AmberKeyframe
  StageElementType.PARTICLE_FX -> Color(0xFF38BDF8)
  StageElementType.STICKER -> Color(0xFFA78BFA)
  StageElementType.LIVE_FX -> Color(0xFFFB923C)
}
