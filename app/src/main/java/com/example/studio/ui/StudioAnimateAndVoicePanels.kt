package com.example.studio.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.studio.model.AttachBone
import com.example.studio.model.BottomSubTool
import com.example.studio.model.CharacterAction
import com.example.studio.model.FacialExpression
import com.example.studio.model.InterpolationCurve
import com.example.studio.model.LowerBodyAction
import com.example.studio.model.MouthShape
import com.example.studio.model.StageElementType
import com.example.studio.model.UpperBodyAction
import com.example.studio.model.VoiceEffect
import com.example.studio.timeline.TimelineAndCameraMath
import com.example.ui.theme.AmberKeyframe
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldAudio
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHighest
import com.example.ui.theme.StudioVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletRig

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FullPresetsToolPanel(uiState: StudioUiState, vm: StudioViewModel) {
  val selected = uiState.project.elements.firstOrNull { it.id == uiState.selectedElementId }
  if (selected == null || selected.type != StageElementType.CHARACTER) {
    Text("Select any character on stage first to apply full presets.", color = TextSecondary)
    return
  }
  val activeAction = TimelineAndCameraMath.evaluateActionTransition(
    selected.actionKeyframes,
    uiState.playheadMs,
    selected.speed,
  ).first.action

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    KeyframeBarActionStrip(
      timeMs = uiState.playheadMs,
      onPrev = vm::jumpToPrevKeyframe,
      onAdd = vm::addTransformKeyframeAtPlayhead,
      onDelete = vm::deleteKeyframeNearPlayhead,
      onNext = vm::jumpToNextKeyframe,
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text("${selected.name} • ${CharacterAction.entries.size} Full Actions", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
      SmallIconChip(Icons.Default.Refresh, "Reset IK", CoralAccent, onClick = vm::clearCustomIkPoseAtPlayhead)
    }
    LabeledSlider("Animation Speed (${"%.2f".format(selected.speed)}x)", selected.speed, 0.25f..4.0f) {
      vm.updateSelectedSpeed(it)
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
      CharacterAction.entries.forEach { action ->
        val isActive = action == activeAction
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (isActive) CyanElectric else StudioSurfaceElevated,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .border(1.dp, if (isActive) CyanElectric else StudioBorder, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .testTag("action_${action.name.lowercase()}")
            .clickable { vm.applyCharacterAction(action) },
        ) {
          Text(
            text = action.label,
            fontSize = 10.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            color = if (isActive) StudioVoid else TextPrimary,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HandActionsToolPanel(uiState: StudioUiState, vm: StudioViewModel) {
  val selected = uiState.project.elements.firstOrNull { it.id == uiState.selectedElementId }
  if (selected == null || selected.type != StageElementType.CHARACTER) {
    Text("Select a character to set Hands/Arms separately from Legs!", fontSize = 11.sp, color = TextSecondary)
    return
  }
  val activeUpper = TimelineAndCameraMath.evaluateUpperActionTransition(
    selected.upperActionKeyframes,
    uiState.playheadMs,
    selected.speed,
  ).first.action

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    KeyframeBarActionStrip(
      timeMs = uiState.playheadMs,
      onPrev = vm::jumpToPrevKeyframe,
      onAdd = vm::addTransformKeyframeAtPlayhead,
      onDelete = vm::deleteKeyframeNearPlayhead,
      onNext = vm::jumpToNextKeyframe,
    )
    Text("Upper Body / Hands (Combines Live With Any Leg Action)", fontSize = 10.sp, color = CyanElectric)
    LabeledSlider("Hand Speed (${"%.2f".format(selected.speed)}x)", selected.speed, 0.25f..4.0f) {
      vm.updateSelectedSpeed(it)
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
      UpperBodyAction.entries.forEach { upper ->
        val active = upper == activeUpper
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (active) CyanElectric else StudioSurfaceElevated,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .border(1.dp, if (active) CyanElectric else StudioBorder, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .testTag("upper_${upper.name.lowercase()}")
            .clickable { vm.setUpperBodyAction(upper) },
        ) {
          Text(
            text = upper.label,
            fontSize = 10.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            color = if (active) StudioVoid else TextPrimary,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LegActionsToolPanel(uiState: StudioUiState, vm: StudioViewModel) {
  val selected = uiState.project.elements.firstOrNull { it.id == uiState.selectedElementId }
  if (selected == null || selected.type != StageElementType.CHARACTER) {
    Text("Select a character to set Legs/Feet separately from Hands!", fontSize = 11.sp, color = TextSecondary)
    return
  }
  val activeLower = TimelineAndCameraMath.evaluateLowerActionTransition(
    selected.lowerActionKeyframes,
    uiState.playheadMs,
    selected.speed,
  ).first.action

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    KeyframeBarActionStrip(
      timeMs = uiState.playheadMs,
      onPrev = vm::jumpToPrevKeyframe,
      onAdd = vm::addTransformKeyframeAtPlayhead,
      onDelete = vm::deleteKeyframeNearPlayhead,
      onNext = vm::jumpToNextKeyframe,
    )
    Text("Lower Body / Legs (Combines Live With Any Hand Action)", fontSize = 10.sp, color = AmberKeyframe)
    LabeledSlider("Leg Speed (${"%.2f".format(selected.speed)}x)", selected.speed, 0.25f..4.0f) {
      vm.updateSelectedSpeed(it)
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
      LowerBodyAction.entries.forEach { lower ->
        val active = lower == activeLower
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (active) AmberKeyframe else StudioSurfaceElevated,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .border(1.dp, if (active) AmberKeyframe else StudioBorder, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .testTag("lower_${lower.name.lowercase()}")
            .clickable { vm.setLowerBodyAction(lower) },
        ) {
          Text(
            text = lower.label,
            fontSize = 10.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            color = if (active) StudioVoid else TextPrimary,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IkAndTransformToolPanel(uiState: StudioUiState, vm: StudioViewModel) {
  val selected = uiState.project.elements.firstOrNull { it.id == uiState.selectedElementId }
  if (selected == null) {
    Text("Tap any character, vehicle, prop, video, or photo on stage.", fontSize = 11.sp, color = TextSecondary)
    return
  }
  val evalTransform = TimelineAndCameraMath.evaluateTransform(selected.transformKeyframes, uiState.playheadMs)
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    SectionCard("Transform & IK Pose (${selected.name})") {
      KeyframeBarActionStrip(
        timeMs = uiState.playheadMs,
        onPrev = vm::jumpToPrevKeyframe,
        onAdd = vm::addTransformKeyframeAtPlayhead,
        onDelete = vm::deleteKeyframeNearPlayhead,
        onNext = vm::jumpToNextKeyframe,
      )
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        OutlinedButton(onClick = vm::toggleFlipX, modifier = Modifier.weight(1f).testTag("btn_flip_x")) {
          Icon(Icons.Default.Flip, contentDescription = null, modifier = Modifier.size(14.dp))
          Spacer(Modifier.width(3.dp))
          val evalFlipX = TimelineAndCameraMath.evaluateFlipX(selected.transformKeyframes, uiState.playheadMs, selected.flipX)
          Text(if (evalFlipX) "Flipped" else "Flip", fontSize = 10.sp)
        }
        OutlinedButton(onClick = { vm.changeZOrder(1) }, modifier = Modifier.weight(1f).testTag("btn_z_front")) {
          Icon(Icons.Default.ArrowUpward, contentDescription = null, modifier = Modifier.size(14.dp))
          Spacer(Modifier.width(2.dp))
          Text("Up", fontSize = 10.sp)
        }
        OutlinedButton(onClick = { vm.changeZOrder(-1) }, modifier = Modifier.weight(1f).testTag("btn_z_back")) {
          Icon(Icons.Default.ArrowDownward, contentDescription = null, modifier = Modifier.size(14.dp))
          Spacer(Modifier.width(2.dp))
          Text("Down", fontSize = 10.sp)
        }
      }
      if (selected.type == StageElementType.CHARACTER || selected.type == StageElementType.PROP_VEHICLE) {
        val isFront = if (selected.type == StageElementType.CHARACTER) selected.rigStyle.isFrontView else selected.isFrontView
        val customTpl = if (selected.type == StageElementType.CHARACTER && selected.rigStyle.customCharacterId != null) {
          uiState.customCharacters.firstOrNull { it.id == selected.rigStyle.customCharacterId }
        } else null
        val sideAvailable = customTpl?.supportsView(false) ?: true
        val frontAvailable = customTpl?.supportsView(true) ?: true
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
          FilterChip(
            selected = !isFront,
            onClick = { vm.setSelectedFrontView(false) },
            label = {
              Text(
                if (sideAvailable) "3/4 View" else "3/4 (N/A)",
                fontSize = 10.sp,
                color = if (!sideAvailable) TextSecondary else if (!isFront) StudioVoid else TextPrimary,
              )
            },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanElectric, selectedLabelColor = StudioVoid),
            modifier = Modifier.weight(1f).testTag("ik_view_3_4"),
          )
          FilterChip(
            selected = isFront,
            onClick = { vm.setSelectedFrontView(true) },
            label = {
              Text(
                if (frontAvailable) "Front View" else "Front (N/A)",
                fontSize = 10.sp,
                color = if (!frontAvailable) TextSecondary else if (isFront) StudioVoid else TextPrimary,
              )
            },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = VioletRig, selectedLabelColor = StudioVoid),
            modifier = Modifier.weight(1f).testTag("ik_view_front"),
          )
        }
      }
      if (selected.type == StageElementType.CHARACTER) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
          Button(
            onClick = vm::toggleIkEditMode,
            colors = ButtonDefaults.buttonColors(
              containerColor = if (uiState.ikEditMode) VioletRig else StudioSurfaceHighest,
              contentColor = if (uiState.ikEditMode) StudioVoid else TextPrimary,
            ),
            modifier = Modifier.weight(1f).testTag("btn_ik_mode_panel"),
          ) {
            Icon(Icons.Default.AccessibilityNew, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(if (uiState.ikEditMode) "IK Mode ON" else "Enable Bone IK", fontSize = 10.sp)
          }
          OutlinedButton(onClick = vm::clearCustomIkPoseAtPlayhead, modifier = Modifier.weight(1f)) {
            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(3.dp))
            Text("Reset IK", fontSize = 10.sp)
          }
        }
      }
      LabeledSlider("Scale (${"%.2f".format(evalTransform.scale)}x)", evalTransform.scale.coerceIn(0.05f, 12.0f), 0.05f..12.0f) {
        vm.updateSelectedTransform(scale = it)
      }
      LabeledSlider("Rotate (${evalTransform.rotationDeg.toInt()}°)", evalTransform.rotationDeg, -180f..180f) {
        vm.updateSelectedTransform(rotationDeg = it)
      }
      LabeledSlider("Opacity (${(evalTransform.opacity * 100).toInt()}%)", evalTransform.opacity, 0f..1f) {
        vm.updateSelectedTransform(opacity = it)
      }
      LabeledSlider("Playback Speed (${"%.2f".format(selected.speed)}x)", selected.speed, 0.25f..4.0f) {
        vm.updateSelectedSpeed(it)
      }
      if (selected.type == StageElementType.PROP_VEHICLE && (selected.propCategory.isVehicle || !selected.customVehicleId.isNullOrBlank())) {
        LabeledSlider("Wheel Spin (${"%.1f".format(selected.autoWheelSpinSpeed)}x)", selected.autoWheelSpinSpeed, -3f..3f) {
          vm.updateAutoWheelSpinSpeed(it)
        }
      }
      FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        InterpolationCurve.entries.forEach { curve ->
          FilterChip(
            selected = uiState.selectedCurve == curve,
            onClick = { vm.updateSelectedCurve(curve) },
            label = { Text(curve.label, fontSize = 10.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanElectric, selectedLabelColor = StudioVoid),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FaceBlinkToolPanel(uiState: StudioUiState, vm: StudioViewModel) {
  val selected = uiState.project.elements.firstOrNull {
    it.id == uiState.selectedElementId && it.type == StageElementType.CHARACTER
  }
  if (selected == null) {
    Text("Select a character to switch expressions or eye blink.", color = TextSecondary)
    return
  }
  val currentExpr = TimelineAndCameraMath.evaluateExpression(selected.expressionKeyframes, uiState.playheadMs)
  SectionCard("Expression & Auto Eye Blink: ${selected.name}") {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      FacialExpression.entries.forEach { expr ->
        FilterChip(
          selected = currentExpr == expr,
          onClick = { vm.applyCharacterExpression(expr) },
          label = { Text(expr.label) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CoralAccent, selectedLabelColor = StudioVoid),
        )
      }
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Auto Eye Blink", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        Spacer(Modifier.width(8.dp))
        Switch(checked = selected.autoBlink, onCheckedChange = { vm.toggleAutoBlink() })
      }
      Button(
        onClick = vm::triggerManualBlink,
        colors = ButtonDefaults.buttonColors(containerColor = StudioSurfaceHighest, contentColor = CyanElectric),
      ) {
        Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text("Blink Now")
      }
    }
    LabeledSlider("Talking & Blink Speed (${"%.2f".format(selected.speed)}x)", selected.speed, 0.25f..4.0f) {
      vm.updateSelectedSpeed(it)
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AttachLinkToolPanel(uiState: StudioUiState, vm: StudioViewModel) {
  val selected = uiState.project.elements.firstOrNull { it.id == uiState.selectedElementId }
  if (selected == null) {
    Text("Select any Prop (e.g. Lathi, Cup, Jhola, Banduk) or Character to attach it.", color = TextSecondary)
    return
  }
  val activeLink = TimelineAndCameraMath.evaluateLinkAtTime(selected.linkKeyframes, uiState.playheadMs)
  var offsetX by remember(selected.id, activeLink?.id, activeLink?.parentId, activeLink?.offsetX) { mutableFloatStateOf(activeLink?.offsetX ?: 0f) }
  var offsetY by remember(selected.id, activeLink?.id, activeLink?.parentId, activeLink?.offsetY) { mutableFloatStateOf(activeLink?.offsetY ?: 0f) }
  var offsetRot by remember(selected.id, activeLink?.id, activeLink?.parentId, activeLink?.offsetRotationDeg) { mutableFloatStateOf(activeLink?.offsetRotationDeg ?: 0f) }
  var offsetScale by remember(selected.id, activeLink?.id, activeLink?.parentId, activeLink?.offsetScale) { mutableFloatStateOf(activeLink?.offsetScale ?: 1f) }
  var wholeClip by remember { mutableStateOf(true) }

  val candidates = uiState.project.elements.filter {
    it.id != selected.id && (it.type == StageElementType.CHARACTER || it.type == StageElementType.PROP_VEHICLE)
  }

  SectionCard("Attach '${selected.name}' @ ${formatTimecode(uiState.playheadMs)}") {
    KeyframeBarActionStrip(
      timeMs = uiState.playheadMs,
      onPrev = vm::jumpToPrevKeyframe,
      onAdd = vm::addTransformKeyframeAtPlayhead,
      onDelete = vm::deleteKeyframeNearPlayhead,
      onNext = vm::jumpToNextKeyframe,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      FilterChip(
        selected = wholeClip,
        onClick = { wholeClip = true },
        label = { Text("Whole Clip", fontSize = 10.sp) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanElectric, selectedLabelColor = StudioVoid),
        modifier = Modifier.testTag("link_scope_whole"),
      )
      FilterChip(
        selected = !wholeClip,
        onClick = { wholeClip = false },
        label = { Text("At Playhead", fontSize = 10.sp) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AmberKeyframe, selectedLabelColor = StudioVoid),
        modifier = Modifier.testTag("link_scope_playhead"),
      )
    }

    uiState.proximityLinkCandidate?.let { cand ->
      Button(
        onClick = vm::snapSelectedToProximityBone,
        colors = ButtonDefaults.buttonColors(containerColor = AmberKeyframe, contentColor = StudioVoid),
        modifier = Modifier.fillMaxWidth().testTag("btn_snap_link_panel"),
      ) {
        Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(5.dp))
        Text("Snap Link -> ${cand.parentName} (${cand.attachBone.label})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
      }
    }

    if (activeLink?.parentId != null) {
      val parentName = uiState.project.elements.firstOrNull { it.id == activeLink.parentId }?.name ?: "Parent"
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Linked -> $parentName (${activeLink.attachBone.label})", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AmberKeyframe)
        OutlinedButton(
          onClick = {
            val curState = TimelineAndCameraMath.resolveStageAtTime(
              uiState.project, uiState.playheadMs, 1280f, 720f,
            ) { _, _ -> MouthShape.CLOSED to 0f }.firstOrNull { it.element.id == selected.id }
            vm.setLinkAtPlayhead(
              parentId = null,
              attachBone = AttachBone.NONE,
              wholeClip = wholeClip,
              bakeWorldXNorm = curState?.let { it.worldX / 1280f },
              bakeWorldYNorm = curState?.let { it.worldY / 720f },
              bakeWorldScale = curState?.worldScale,
            )
          },
          modifier = Modifier.testTag("btn_detach_link"),
        ) {
          Icon(Icons.Default.LinkOff, contentDescription = null, modifier = Modifier.size(14.dp))
          Spacer(Modifier.width(4.dp))
          Text("Detach", fontSize = 10.sp)
        }
      }
    }

    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      candidates.forEach { parent ->
        val isLinkedToThis = activeLink?.parentId == parent.id
        FilterChip(
          selected = isLinkedToThis,
          onClick = {
            val defaultBone = if (parent.type == StageElementType.CHARACTER) AttachBone.HAND_R else AttachBone.VEHICLE_SEAT
            val selEval = TimelineAndCameraMath.evaluateTransform(selected.transformKeyframes, uiState.playheadMs)
            val parentEval = TimelineAndCameraMath.evaluateTransform(parent.transformKeyframes, uiState.playheadMs)
            val pHeight = if (parent.type == StageElementType.CHARACTER && defaultBone in setOf(AttachBone.HAND_L, AttachBone.HAND_R, AttachBone.HEAD, AttachBone.TORSO)) {
              parent.rigStyle.heightFactor.coerceIn(0.4f, 1.8f)
            } else 1f
            val effParentScale = (parentEval.scale * pHeight).coerceAtLeast(0.05f)
            val relScale = (selEval.scale / effParentScale).coerceIn(0.08f, 3.0f)
            offsetScale = relScale
            vm.setLinkAtPlayhead(parent.id, defaultBone, offsetX, offsetY, offsetRot, relScale, wholeClip = wholeClip)
          },
          label = { Text(parent.name, fontSize = 10.sp) },
          leadingIcon = { Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(13.dp)) },
        )
      }
    }

    if (activeLink?.parentId != null) {
      val parentIsChar = uiState.project.elements.firstOrNull { it.id == activeLink.parentId }?.type == StageElementType.CHARACTER
      val boneOptions = if (parentIsChar) {
        listOf(AttachBone.HAND_R, AttachBone.HAND_L, AttachBone.HEAD, AttachBone.TORSO)
      } else {
        listOf(AttachBone.VEHICLE_SEAT, AttachBone.VEHICLE_PUSH_HANDS, AttachBone.VEHICLE_HITCH)
      }
      FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        boneOptions.forEach { bone ->
          FilterChip(
            selected = activeLink.attachBone == bone,
            onClick = {
              vm.setLinkAtPlayhead(activeLink.parentId, bone, offsetX, offsetY, offsetRot, offsetScale, wholeClip = wholeClip)
            },
            label = { Text(bone.label, fontSize = 10.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AmberKeyframe, selectedLabelColor = StudioVoid),
          )
        }
      }
      LabeledSlider("Link Size / Scale (${"%.2f".format(offsetScale)}x)", offsetScale, 0.08f..3.0f) {
        offsetScale = it
        vm.setLinkAtPlayhead(activeLink.parentId, activeLink.attachBone, offsetX, offsetY, offsetRot, offsetScale, wholeClip = wholeClip)
      }
      LabeledSlider("Offset X (${"%.2f".format(offsetX)})", offsetX, -0.85f..0.85f) {
        offsetX = it
        vm.setLinkAtPlayhead(activeLink.parentId, activeLink.attachBone, offsetX, offsetY, offsetRot, offsetScale, wholeClip = wholeClip)
      }
      LabeledSlider("Offset Y (${"%.2f".format(offsetY)})", offsetY, -0.85f..0.85f) {
        offsetY = it
        vm.setLinkAtPlayhead(activeLink.parentId, activeLink.attachBone, offsetX, offsetY, offsetRot, offsetScale, wholeClip = wholeClip)
      }
      LabeledSlider("Angle (${offsetRot.toInt()}°)", offsetRot, -180f..180f) {
        offsetRot = it
        vm.setLinkAtPlayhead(activeLink.parentId, activeLink.attachBone, offsetX, offsetY, offsetRot, offsetScale, wholeClip = wholeClip)
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceAndAudioToolPanel(
  subTool: BottomSubTool,
  uiState: StudioUiState,
  vm: StudioViewModel,
  onPickLocalAudio: (VoiceEffect) -> Unit,
  onRequestMicAndRecord: (VoiceEffect) -> Unit,
) {
  val selectedChar = uiState.project.elements.firstOrNull {
    it.id == uiState.selectedElementId && it.type == StageElementType.CHARACTER
  }
  val selectedAudio = uiState.project.audioTracks.firstOrNull { it.id == uiState.selectedAudioTrackId }
  val characters = uiState.project.elements.filter { it.type == StageElementType.CHARACTER }

  var selectedEffect by remember(selectedAudio?.id, selectedAudio?.voiceEffect) {
    mutableStateOf(selectedAudio?.voiceEffect ?: VoiceEffect.NORMAL)
  }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = if (selectedChar != null) "Character Lip-Sync & Blink Target -> ${selectedChar.name}" else "Standalone Audio / Select a character to bind Lip-Sync",
      style = MaterialTheme.typography.titleSmall,
      color = CyanElectric,
    )

    uiState.voiceStatusMessage?.let { msg ->
      Surface(color = StudioSurfaceElevated, shape = RoundedCornerShape(8.dp)) {
        Text(
          text = msg,
          style = MaterialTheme.typography.bodyMedium,
          color = EmeraldAudio,
          modifier = Modifier.fillMaxWidth().padding(8.dp),
        )
      }
    }

    if (uiState.isProcessingAudio) {
      LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = CyanElectric)
    }

    when (subTool) {
      BottomSubTool.MIC_VOICE -> {
        SectionCard("Record Mic (44.1kHz)") {
          Button(
            onClick = { onRequestMicAndRecord(VoiceEffect.NORMAL) },
            colors = ButtonDefaults.buttonColors(
              containerColor = if (uiState.isRecordingMic) RoseAlert else CoralAccent,
              contentColor = StudioVoid,
            ),
            modifier = Modifier.fillMaxWidth().testTag("btn_mic_record"),
          ) {
            Icon(if (uiState.isRecordingMic) Icons.Default.Stop else Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (uiState.isRecordingMic) "Stop Recording" else "Record Mic Voice")
          }
          Text(
            text = "Adjust voice effects, pitch, speed, and lip-sync inside Voice FX & Mix.",
            fontSize = 10.sp,
            color = TextSecondary,
          )
        }
      }
      BottomSubTool.AUDIO_FILES -> {
        SectionCard("Import Voice / Music") {
          Button(
            onClick = { onPickLocalAudio(VoiceEffect.NORMAL) },
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAudio, contentColor = StudioVoid),
            modifier = Modifier.fillMaxWidth().testTag("btn_upload_audio"),
          ) {
            Icon(Icons.Default.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Choose MP3 / WAV / M4A Audio File")
          }
          Text(
            text = "Adjust voice effects, pitch, speed, and lip-sync inside Voice FX & Mix.",
            fontSize = 10.sp,
            color = TextSecondary,
          )
        }
      }
      else -> {
        if (selectedAudio == null) {
          Text("No audio track selected. Record Mic or Import an Audio File first.", color = TextSecondary)
        } else {
          SectionCard("Voice Effect & Lip-Sync: ${selectedAudio.name}") {
            Text("Switch Voice Character (Live DSP)", fontSize = 10.sp, color = CyanElectric)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              VoiceEffect.entries.forEach { eff ->
                FilterChip(
                  selected = selectedAudio.voiceEffect == eff,
                  onClick = {
                    selectedEffect = eff
                    vm.applyVoiceEffectToTrack(selectedAudio.id, eff)
                  },
                  label = { Text(eff.label, fontSize = 10.sp) },
                  colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldAudio, selectedLabelColor = StudioVoid),
                  modifier = Modifier.testTag("track_voice_fx_${eff.name.lowercase()}"),
                )
              }
            }
            if (characters.isNotEmpty()) {
              FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                  selected = selectedAudio.boundCharacterId == null,
                  onClick = { vm.updateAudioTrackControls(selectedAudio.id, boundCharacterId = null, updateBinding = true) },
                  label = { Text("BGM / No Lip-Sync") },
                )
                characters.forEach { ch ->
                  FilterChip(
                    selected = selectedAudio.boundCharacterId == ch.id,
                    onClick = { vm.updateAudioTrackControls(selectedAudio.id, boundCharacterId = ch.id, updateBinding = true) },
                    label = { Text(ch.name) },
                  )
                }
              }
            }
            LabeledSlider("Volume (${(selectedAudio.volume * 100).toInt()}%)", selectedAudio.volume, 0f..2f) {
              vm.updateAudioTrackControls(selectedAudio.id, volume = it)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Box(modifier = Modifier.weight(1f)) {
                LabeledSlider(
                  label = "Voice Pitch (${"%+.1f".format(selectedAudio.pitchSemitones)} st)",
                  value = selectedAudio.pitchSemitones.coerceIn(-12f, 12f),
                  range = -12f..12f,
                ) {
                  vm.updateAudioTrackPitchAndSpeed(selectedAudio.id, pitchSemitones = it)
                }
              }
              OutlinedButton(
                onClick = { vm.updateAudioTrackPitchAndSpeed(selectedAudio.id, pitchSemitones = 0f) },
                modifier = Modifier.testTag("btn_reset_voice_pitch"),
              ) {
                Text("0 st", fontSize = 10.sp)
              }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Box(modifier = Modifier.weight(1f)) {
                LabeledSlider(
                  label = "Voice Speed (${"%.2f".format(selectedAudio.speed)}x)",
                  value = selectedAudio.speed.coerceIn(0.25f, 4.0f),
                  range = 0.25f..4.0f,
                ) {
                  vm.updateAudioTrackPitchAndSpeed(selectedAudio.id, speed = it)
                }
              }
              OutlinedButton(
                onClick = { vm.updateAudioTrackPitchAndSpeed(selectedAudio.id, speed = 1.0f) },
                modifier = Modifier.testTag("btn_reset_voice_speed"),
              ) {
                Text("1.0x", fontSize = 10.sp)
              }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedButton(onClick = { vm.addAudioVolumeKeyframe(selectedAudio.id, selectedAudio.volume) }, modifier = Modifier.weight(1f)) {
                Text("Keyframe Vol")
              }
              OutlinedButton(
                onClick = { vm.deleteAudioTrack(selectedAudio.id) },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseAlert),
              ) {
                Icon(Icons.Default.Delete, contentDescription = "Delete audio", modifier = Modifier.size(16.dp))
              }
            }
          }
        }
      }
    }
  }
}
