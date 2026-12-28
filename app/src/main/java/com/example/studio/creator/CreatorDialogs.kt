package com.example.studio.creator

import android.graphics.Color as AColor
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.FlutterDash
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studio.model.BoneId
import com.example.studio.model.SpriteSlot
import com.example.ui.theme.AmberKeyframe
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldAudio
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletRig
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun CreatorCategoryPickerDialog(
  onPick: (CreatorCategory) -> Unit,
  onReimportZip: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = StudioSurfaceElevated,
    title = { Text("Character Creator", color = TextPrimary, fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val items = listOf(
          Triple(CreatorCategory.HUMAN, Icons.Default.Person, CyanElectric),
          Triple(CreatorCategory.ANIMAL, Icons.Default.Pets, AmberKeyframe),
          Triple(CreatorCategory.BIRD, Icons.Default.FlutterDash, VioletRig),
          Triple(CreatorCategory.VEHICLE, Icons.Default.DirectionsCar, EmeraldAudio),
        )
        items.chunked(2).forEach { pair ->
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            pair.forEach { (cat, icon, accent) ->
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = StudioSurface,
                modifier = Modifier
                  .weight(1f)
                  .height(84.dp)
                  .border(1.2.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                  .clip(RoundedCornerShape(14.dp))
                  .testTag("creator_pick_${cat.name.lowercase()}")
                  .clickable { onPick(cat) },
              ) {
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Center,
                  modifier = Modifier.padding(8.dp),
                ) {
                  Icon(icon, contentDescription = cat.label, tint = accent, modifier = Modifier.size(28.dp))
                  Spacer(Modifier.height(6.dp))
                  Text(cat.label, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = StudioSurface,
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, EmeraldAudio.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .testTag("creator_reimport_zip")
            .clickable { onReimportZip() },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(Icons.Default.FileUpload, contentDescription = null, tint = EmeraldAudio, modifier = Modifier.size(20.dp))
            Text("Re-import ZIP Pack", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("Close", color = TextSecondary) }
    },
  )
}

@Composable
fun CreatorBackgroundDialog(
  currentMode: CreatorBgMode,
  currentColorHex: Long,
  onApply: (CreatorBgMode, Long) -> Unit,
  onDismiss: () -> Unit,
) {
  val initialHsv = remember(currentColorHex) {
    val arr = FloatArray(3)
    AColor.colorToHSV(currentColorHex.toInt(), arr)
    arr
  }
  var hue by remember { mutableFloatStateOf(initialHsv[0]) }
  var sat by remember { mutableFloatStateOf(initialHsv[1]) }
  var brightness by remember { mutableFloatStateOf(initialHsv[2]) }
  var mode by remember { mutableStateOf(currentMode) }

  val pickedInt = AColor.HSVToColor(floatArrayOf(hue, sat, brightness))
  val pickedLong = pickedInt.toLong() and 0xFFFFFFFFL
  val hexText = String.format("#%06X", pickedInt and 0xFFFFFF)

  val presets = listOf(0xFFFFF8DC, 0xFFFFFFFF, 0xFF0F172A, 0xFF38BDF8, 0xFF22C55E, 0xFFEC4899, 0xFFE2E8F0)

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = StudioSurfaceElevated,
    title = { Text("Background", color = TextPrimary, fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
          listOf(
            CreatorBgMode.SOLID to "Solid",
            CreatorBgMode.CHECKER_DARK to "Dark Grid",
            CreatorBgMode.CHECKER_LIGHT to "Light Grid",
          ).forEach { (m, label) ->
            FilterChip(
              selected = mode == m,
              onClick = { mode = m },
              label = { Text(label, fontSize = 10.sp) },
              colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanElectric, selectedLabelColor = StudioVoid),
              modifier = Modifier.weight(1f).testTag("bg_mode_${m.name.lowercase()}"),
            )
          }
        }
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        ) {
          presets.forEach { preset ->
            Box(
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(preset))
                .border(if (mode == CreatorBgMode.SOLID && pickedLong == preset) 2.5.dp else 1.dp, AmberKeyframe.copy(alpha = if (pickedLong == preset) 1f else 0.35f), CircleShape)
                .clickable {
                  mode = CreatorBgMode.SOLID
                  val hsv = FloatArray(3)
                  AColor.colorToHSV(preset.toInt(), hsv)
                  hue = hsv[0]; sat = hsv[1]; brightness = hsv[2]
                },
            )
          }
        }
        // Interactive HSV Color Wheel
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().height(168.dp)) {
          Canvas(
            modifier = Modifier
              .size(160.dp)
              .pointerInput(Unit) {
                fun update(pos: Offset) {
                  val cx = size.width / 2f
                  val cy = size.height / 2f
                  val r = minOf(cx, cy)
                  val dx = pos.x - cx
                  val dy = pos.y - cy
                  val dist = hypot(dx, dy).coerceAtMost(r)
                  var ang = (atan2(dy, dx) * 180f / PI.toFloat())
                  if (ang < 0f) ang += 360f
                  hue = ang
                  sat = (dist / r).coerceIn(0f, 1f)
                  mode = CreatorBgMode.SOLID
                }
                detectTapGestures { update(it) }
              }
              .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                  change.consume()
                  val cx = size.width / 2f
                  val cy = size.height / 2f
                  val r = minOf(cx, cy)
                  val dx = change.position.x - cx
                  val dy = change.position.y - cy
                  val dist = hypot(dx, dy).coerceAtMost(r)
                  var ang = (atan2(dy, dx) * 180f / PI.toFloat())
                  if (ang < 0f) ang += 360f
                  hue = ang
                  sat = (dist / r).coerceIn(0f, 1f)
                  mode = CreatorBgMode.SOLID
                }
              },
          ) {
            val r = minOf(size.width, size.height) / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val hueColors = (0..360 step 30).map { Color(AColor.HSVToColor(floatArrayOf(it.toFloat(), 1f, brightness))) }
            drawCircle(brush = Brush.sweepGradient(hueColors, center), radius = r, center = center)
            drawCircle(
              brush = Brush.radialGradient(listOf(Color(AColor.HSVToColor(floatArrayOf(0f, 0f, brightness))), Color.Transparent), center, r),
              radius = r,
              center = center,
            )
            val rad = hue * (PI.toFloat() / 180f)
            val kx = center.x + cos(rad) * (sat * r)
            val ky = center.y + sin(rad) * (sat * r)
            drawCircle(Color.White, radius = 9f, center = Offset(kx, ky), style = Stroke(width = 3f))
            drawCircle(Color(pickedInt), radius = 7f, center = Offset(kx, ky))
          }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Box(modifier = Modifier.size(26.dp).clip(RoundedCornerShape(6.dp)).background(Color(pickedInt)).border(1.dp, StudioBorder, RoundedCornerShape(6.dp)))
          Text(hexText, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          Slider(
            value = brightness,
            onValueChange = { brightness = it; mode = CreatorBgMode.SOLID },
            valueRange = 0.08f..1f,
            colors = SliderDefaults.colors(thumbColor = AmberKeyframe, activeTrackColor = AmberKeyframe),
            modifier = Modifier.weight(1f),
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onApply(mode, pickedLong) },
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAudio, contentColor = StudioVoid),
      ) { Text("Apply", fontWeight = FontWeight.Bold) }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatorBaseSheet(
  draft: CreatorDraft,
  onSelectPart: (SpriteSlot) -> Unit,
  onToggleVisibility: (SpriteSlot) -> Unit,
  onToggleFullArmL: (Boolean) -> Unit,
  onToggleFullArmR: (Boolean) -> Unit,
  onToggleFullLegL: (Boolean) -> Unit,
  onToggleFullLegR: (Boolean) -> Unit,
  onSelectCustomBone: (String) -> Unit,
  onDeleteCustomBone: (String) -> Unit,
  onOpenAddBone: () -> Unit,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = StudioSurfaceElevated,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp)
        .padding(bottom = 22.dp)
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text("Smart Overlap (Full vs Split)", color = AmberKeyframe, fontSize = 12.sp, fontWeight = FontWeight.Bold)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OverlapToggleRow("L Arm Full", draft.useFullArmL, onToggleFullArmL, Modifier.weight(1f))
        OverlapToggleRow("R Arm Full", draft.useFullArmR, onToggleFullArmR, Modifier.weight(1f))
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OverlapToggleRow("L Leg Full", draft.useFullLegL, onToggleFullLegL, Modifier.weight(1f))
        OverlapToggleRow("R Leg Full", draft.useFullLegR, onToggleFullLegR, Modifier.weight(1f))
      }
      HorizontalDivider(color = StudioBorder)
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text("Extra Bones (${draft.customBones.size})", color = VioletRig, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        TextButton(onClick = onOpenAddBone) {
          Icon(Icons.Default.Add, contentDescription = null, tint = VioletRig, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(3.dp))
          Text("Add Bone", color = VioletRig, fontSize = 12.sp)
        }
      }
      draft.customBones.forEach { cb ->
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = StudioSurface,
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelectCustomBone(cb.id); onDismiss() },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(cb.name, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
              val parentLabel = if (!cb.parentCustomBoneId.isNullOrBlank()) {
                draft.customBones.firstOrNull { it.id == cb.parentCustomBoneId }?.name ?: "Extra Bone"
              } else cb.parentBone.label
              Text("Parent: $parentLabel", color = TextSecondary, fontSize = 10.sp)
            }
            IconButton(onClick = { onDeleteCustomBone(cb.id) }) {
              Icon(Icons.Default.Delete, contentDescription = "Delete ${cb.name}", tint = RoseAlert, modifier = Modifier.size(18.dp))
            }
          }
        }
      }
      HorizontalDivider(color = StudioBorder)
      Text("Parts (${draft.activeSlots().size})", color = CyanElectric, fontSize = 12.sp, fontWeight = FontWeight.Bold)
      draft.activeSlots().forEach { slot ->
        val p = draft.partFor(slot)
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = StudioSurface,
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelectPart(slot); onDismiss() },
        ) {
          Row(
            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (p.hasPng()) EmeraldAudio else TextSecondary.copy(alpha = 0.4f)),
            )
            Spacer(Modifier.width(8.dp))
            Text(slot.label, color = TextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
            IconButton(onClick = { onToggleVisibility(slot) }) {
              Icon(
                if (p.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                contentDescription = "Toggle ${slot.label}",
                tint = if (p.visible) CyanElectric else TextSecondary,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun OverlapToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
  Surface(shape = RoundedCornerShape(10.dp), color = StudioSurface, modifier = modifier) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(label, color = TextPrimary, fontSize = 11.sp, modifier = Modifier.weight(1f))
      Switch(checked = checked, onCheckedChange = onChange)
    }
  }
}

@Composable
fun CreatorAddBoneDialog(
  existingCustomBones: List<CreatorCustomBone>,
  onAdd: (CreatorCustomBone) -> Unit,
  onDismiss: () -> Unit,
) {
  var name by remember { mutableStateOf("Extra Bone") }
  var selectedStd by remember { mutableStateOf(BoneId.TORSO) }
  var selectedCustomParentId by remember { mutableStateOf<String?>(null) }
  var lengthNorm by remember { mutableFloatStateOf(0.14f) }
  var angleDeg by remember { mutableFloatStateOf(0f) }
  var swayDeg by remember { mutableFloatStateOf(0f) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = StudioSurfaceElevated,
    title = { Text("Add Extra Bone", color = TextPrimary, fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Bone Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("add_bone_name_input"),
        )
        Text("Attach To Parent End:", color = TextSecondary, fontSize = 11.sp)
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
          BoneId.entries.forEach { b ->
            FilterChip(
              selected = selectedCustomParentId == null && selectedStd == b,
              onClick = { selectedStd = b; selectedCustomParentId = null },
              label = { Text(b.label, fontSize = 10.sp) },
            )
          }
          existingCustomBones.forEach { cb ->
            FilterChip(
              selected = selectedCustomParentId == cb.id,
              onClick = { selectedCustomParentId = cb.id },
              label = { Text("★ ${cb.name}", fontSize = 10.sp) },
              colors = FilterChipDefaults.filterChipColors(selectedContainerColor = VioletRig, selectedLabelColor = StudioVoid),
            )
          }
        }
        Text("Length: ${(lengthNorm * 100).toInt()}%", color = TextSecondary, fontSize = 11.sp)
        Slider(value = lengthNorm, onValueChange = { lengthNorm = it }, valueRange = 0.05f..0.40f)
        Text("Angle: ${angleDeg.toInt()}°", color = TextSecondary, fontSize = 11.sp)
        Slider(value = angleDeg, onValueChange = { angleDeg = it }, valueRange = -180f..180f)
        Text("Wind Sway: ${swayDeg.toInt()}°", color = TextSecondary, fontSize = 11.sp)
        Slider(value = swayDeg, onValueChange = { swayDeg = it }, valueRange = 0f..35f)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onAdd(
            CreatorCustomBone(
              name = name.trim().ifBlank { "Extra Bone" },
              parentBone = selectedStd,
              parentCustomBoneId = selectedCustomParentId,
              attachToParentEnd = true,
              lengthNorm = lengthNorm,
              angleDeg = angleDeg,
              swayAmountDeg = swayDeg,
            ),
          )
        },
        colors = ButtonDefaults.buttonColors(containerColor = VioletRig, contentColor = StudioVoid),
        modifier = Modifier.testTag("add_bone_confirm"),
      ) { Text("Add", fontWeight = FontWeight.Bold) }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } },
  )
}

@Composable
fun CreatorExportDialog(
  initialName: String,
  isVehicle: Boolean,
  headHasPng: Boolean,
  initialFaceHasEyes: Boolean,
  onConfirmExport: (name: String, faceHasEyes: Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  var name by remember { mutableStateOf(initialName) }
  var faceHasEyes by remember { mutableStateOf(initialFaceHasEyes) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = StudioSurfaceElevated,
    icon = { Icon(Icons.Default.FileDownload, contentDescription = null, tint = EmeraldAudio) },
    title = { Text(if (isVehicle) "Export Vehicle ZIP" else "Export Character ZIP", color = TextPrimary, fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("export_name_input"),
        )
        if (!isVehicle && headHasPng) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(StudioSurface)
              .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              "Face already has eyes — hide EYES slot",
              color = AmberKeyframe,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.weight(1f),
            )
            Switch(checked = faceHasEyes, onCheckedChange = { faceHasEyes = it })
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirmExport(name.trim().ifBlank { if (isVehicle) "Vehicle" else "Character" }, faceHasEyes) },
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAudio, contentColor = StudioVoid),
        modifier = Modifier.testTag("export_confirm_btn"),
      ) { Text("Export ZIP", fontWeight = FontWeight.Bold) }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } },
  )
}
