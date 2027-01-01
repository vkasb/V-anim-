package com.example.studio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studio.export.VideoExporter
import com.example.studio.model.BottomMenuCategory
import com.example.studio.model.BottomSubTool
import com.example.studio.model.CustomCharacterTemplate
import com.example.studio.model.CustomSceneTemplate
import com.example.studio.model.ExportFrameRate
import com.example.studio.model.ExportResolution
import com.example.studio.model.VoiceEffect
import com.example.ui.theme.CoralAccent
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

@Composable
fun StudioExpandableDrawer(
  activeCategory: BottomMenuCategory,
  activeSubTool: BottomSubTool,
  uiState: StudioUiState,
  vm: StudioViewModel,
  onPickImage: (targetMode: String, useFilePicker: Boolean) -> Unit,
  onPickVideo: (useFilePicker: Boolean) -> Unit,
  onPickLocalAudio: (VoiceEffect) -> Unit,
  onRequestMicAndRecord: (VoiceEffect) -> Unit,
  modifier: Modifier = Modifier,
) {
  val subTools = remember(activeCategory) {
    BottomSubTool.entries.filter { it.category == activeCategory }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(StudioSurface)
      .border(1.dp, StudioBorder),
  ) {
    // Expandable Sub-Tool Strip inside selected bottom menu category + Close button (omitted for TIMELINE since Timeline has its own compact fixed header)
    if (activeCategory != BottomMenuCategory.TIMELINE) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(StudioSurfaceElevated)
          .padding(start = 6.dp, end = 4.dp, top = 3.dp, bottom = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier
            .weight(1f)
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(5.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          subTools.forEach { tool ->
            val isSelected = tool == activeSubTool
            Surface(
              shape = RoundedCornerShape(99.dp),
              color = if (isSelected) CyanElectric else StudioSurfaceHighest,
              modifier = Modifier
                .clip(RoundedCornerShape(99.dp))
                .testTag("subtool_${tool.name.lowercase()}")
                .clickable { vm.selectSubTool(tool) },
            ) {
              Text(
                text = tool.label,
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) StudioVoid else TextPrimary,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
              )
            }
          }
        }
        IconButton(
          onClick = vm::closeMenuDrawer,
          modifier = Modifier.size(32.dp).testTag("btn_close_drawer"),
        ) {
          Icon(Icons.Default.Close, contentDescription = "Close drawer", tint = TextSecondary, modifier = Modifier.size(16.dp))
        }
      }
    }

    if (activeCategory == BottomMenuCategory.TIMELINE) {
      TimelineEditorPanel(
        uiState = uiState,
        vm = vm,
        onCloseDrawer = vm::closeMenuDrawer,
        modifier = Modifier.fillMaxWidth().weight(1f),
      )
    } else {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 10.dp, vertical = 8.dp),
      ) {
        when (activeSubTool) {
          BottomSubTool.CHARACTERS -> CharactersToolPanel(
            uiState = uiState,
            vm = vm,
          )
          BottomSubTool.VEHICLES -> VehiclesToolPanel(uiState, vm)
          BottomSubTool.DAILY_PROPS -> DailyPropsToolPanel(
            uiState = uiState,
            vm = vm,
          )
          BottomSubTool.NATURE_FX -> NatureFxToolPanel(uiState, vm)
          BottomSubTool.SCENES -> ScenesToolPanel(
            uiState = uiState,
            vm = vm,
          )
          BottomSubTool.MEDIA_IMPORT -> CompleteImportHubPanel(
            uiState = uiState,
            vm = vm,
            onPickImage = onPickImage,
            onPickVideo = onPickVideo,
            onPickLocalAudio = { onPickLocalAudio(VoiceEffect.NORMAL) },
          )
          BottomSubTool.FULL_ACTIONS -> FullPresetsToolPanel(uiState, vm)
          BottomSubTool.HAND_ACTIONS -> HandActionsToolPanel(uiState, vm)
          BottomSubTool.LEG_ACTIONS -> LegActionsToolPanel(uiState, vm)
          BottomSubTool.IK_POSE -> IkAndTransformToolPanel(uiState, vm)
          BottomSubTool.FACE_BLINK -> FaceBlinkToolPanel(uiState, vm)
          BottomSubTool.LOOK_WARDROBE -> LookWardrobeToolPanel(uiState, vm)
          BottomSubTool.ATTACH_LINK -> AttachLinkToolPanel(uiState, vm)
          BottomSubTool.PARTICLES -> ParticlesToolPanel(
            vm = vm,
          )
          BottomSubTool.TRANSITIONS -> TransitionsToolPanel(uiState, vm)
          BottomSubTool.FILTERS_OVERLAYS -> FiltersAndOverlaysToolPanel(uiState, vm)
          BottomSubTool.STICKERS -> StickersToolPanel(uiState, vm)
          BottomSubTool.TEXT_TITLES -> TextTitlesToolPanel(uiState, vm)
          BottomSubTool.CAMERA_MOTION -> CameraMotionToolPanel(uiState, vm)
          BottomSubTool.MIC_VOICE,
          BottomSubTool.AUDIO_FILES,
          BottomSubTool.AUDIO_MIX -> VoiceAndAudioToolPanel(
            subTool = activeSubTool,
            uiState = uiState,
            vm = vm,
            onPickLocalAudio = onPickLocalAudio,
            onRequestMicAndRecord = onRequestMicAndRecord,
          )
          BottomSubTool.MULTI_TRACK,
          BottomSubTool.KEYFRAME_EDITOR -> Unit
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyProjectsSheet(
  uiState: StudioUiState,
  vm: StudioViewModel,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var renameText by remember(uiState.project.id) { mutableStateOf(uiState.project.title) }
  var newTitleText by remember { mutableStateOf("Nayi Kahani") }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = StudioSurface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("My Offline Projects", style = MaterialTheme.typography.titleMedium, color = TextPrimary)

      SectionCard("Current Project") {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = renameText,
            onValueChange = { renameText = it },
            label = { Text("Project Name") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          Button(onClick = { vm.renameCurrentProject(renameText) }) {
            Text("Rename")
          }
        }
        OutlinedButton(onClick = vm::duplicateCurrentProject, modifier = Modifier.fillMaxWidth()) {
          Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Duplicate Project")
        }
      }

      SectionCard("Create New Project") {
        OutlinedTextField(
          value = newTitleText,
          onValueChange = { newTitleText = it },
          label = { Text("Project Title") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          Button(
            onClick = { vm.createNewProject(newTitleText) },
            colors = ButtonDefaults.buttonColors(containerColor = CyanElectric, contentColor = StudioVoid),
            modifier = Modifier.weight(1f).testTag("btn_new_cartoon_project"),
          ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Cartoon Scene")
          }
          Button(
            onClick = { vm.createNewVideoEditProject(newTitleText) },
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAudio, contentColor = StudioVoid),
            modifier = Modifier.weight(1f).testTag("btn_new_video_editor_project"),
          ) {
            Icon(Icons.Default.VideoFile, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Video/Photo Edit")
          }
        }
      }

      SectionCard("Saved Projects (${uiState.projectSummaries.size})") {
        uiState.projectSummaries.forEach { summary ->
          val isCurrent = summary.id == uiState.project.id
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .background(if (isCurrent) StudioSurfaceHighest else StudioSurface)
              .border(1.dp, if (isCurrent) CyanElectric else StudioBorder, RoundedCornerShape(8.dp))
              .clickable { vm.openProject(summary.id) }
              .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Icon(Icons.Default.FolderOpen, contentDescription = null, tint = if (isCurrent) CyanElectric else TextSecondary, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Column {
                Text(summary.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text("${summary.durationMs / 1000}s • ${summary.aspectRatio.label}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
              }
            }
            IconButton(onClick = { vm.deleteProjectById(summary.id) }) {
              Icon(Icons.Default.Delete, contentDescription = "Delete project", tint = RoseAlert, modifier = Modifier.size(18.dp))
            }
          }
        }
      }
      Spacer(Modifier.height(16.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExportMp4Sheet(
  uiState: StudioUiState,
  vm: StudioViewModel,
  onShareExportedMp4: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = StudioSurface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("Export Video (MP4 Gallery Ready)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
      Text(
        "Export Length: ${formatTimecode(uiState.project.effectiveContentDurationMs())} (ends at last timeline object/character)",
        style = MaterialTheme.typography.bodySmall,
        color = CyanElectric,
        modifier = Modifier.testTag("export_auto_duration"),
      )

      Text("Video Quality", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        ExportResolution.entries.forEach { res ->
          FilterChip(
            selected = uiState.exportResolution == res,
            onClick = { vm.setExportResolution(res) },
            label = { Text(res.label) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CoralAccent, selectedLabelColor = StudioVoid),
            modifier = Modifier.testTag("export_res_${res.name.lowercase()}"),
          )
        }
      }

      Text("Frame Rate (FPS)", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ExportFrameRate.entries.forEach { fps ->
          FilterChip(
            selected = uiState.exportFrameRate == fps,
            onClick = { vm.setExportFrameRate(fps) },
            label = { Text(fps.label) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanElectric, selectedLabelColor = StudioVoid),
          )
        }
      }

      val (estW, estH) = remember(uiState.project.aspectRatio, uiState.exportResolution) {
        VideoExporter.computeDimensions(uiState.project, uiState.exportResolution)
      }
      val estBytes = remember(
        uiState.project.elements,
        uiState.project.audioTracks,
        uiState.project.durationMs,
        uiState.exportResolution,
        uiState.exportFrameRate,
      ) {
        VideoExporter.estimateFileSizeBytes(uiState.project, uiState.exportResolution, uiState.exportFrameRate)
      }
      val estSizeText = remember(estBytes) { VideoExporter.formatFileSizeMb(estBytes) }
      Surface(
        color = StudioSurfaceHighest,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, CyanElectric.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
          .testTag("export_size_estimate"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${estW}x${estH} • ${uiState.exportFrameRate.fps} FPS",
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
          )
          Text(
            text = "Est. Size: ~$estSizeText",
            style = MaterialTheme.typography.titleSmall,
            color = CyanElectric,
          )
        }
      }

      when (val st = uiState.exportState) {
        is ExportUiState.Idle -> {
          Button(
            onClick = vm::startMp4Export,
            colors = ButtonDefaults.buttonColors(containerColor = CoralAccent, contentColor = StudioVoid),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_export_mp4"),
          ) {
            Icon(Icons.Default.Movie, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Export ${uiState.exportResolution.label} MP4 to Gallery")
          }
        }
        is ExportUiState.Exporting -> {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(st.status, style = MaterialTheme.typography.bodyMedium, color = CyanElectric)
            LinearProgressIndicator(
              progress = { st.progress },
              modifier = Modifier.fillMaxWidth().height(8.dp),
              color = CyanElectric,
            )
            OutlinedButton(
              onClick = vm::cancelMp4Export,
              colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseAlert),
              modifier = Modifier.fillMaxWidth().testTag("btn_cancel_export"),
            ) {
              Text("Cancel Export")
            }
          }
        }
        is ExportUiState.Success -> {
          Surface(color = StudioSurfaceHighest, shape = RoundedCornerShape(10.dp)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldAudio)
                Spacer(Modifier.width(8.dp))
                Text("Ready (${st.result.width}x${st.result.height} • ${st.result.durationMs / 1000.0}s)", style = MaterialTheme.typography.titleSmall, color = EmeraldAudio)
              }
              Text("Saved to Gallery -> Movies/VectorAnimStudio", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onShareExportedMp4(st.result.filePath) }, modifier = Modifier.weight(1f)) {
                  Text("Play / Share")
                }
                OutlinedButton(onClick = vm::resetExportState, modifier = Modifier.weight(1f)) {
                  Text("Done")
                }
              }
            }
          }
        }
        is ExportUiState.Error -> {
          Text(st.message, style = MaterialTheme.typography.bodyMedium, color = RoseAlert)
          OutlinedButton(onClick = vm::resetExportState) {
            Text("Dismiss")
          }
        }
      }
      Spacer(Modifier.height(16.dp))
    }
  }
}
