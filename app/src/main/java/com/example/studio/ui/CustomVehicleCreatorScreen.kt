package com.example.studio.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studio.model.BuiltInWheelStyle
import com.example.studio.model.CustomCreatorKind
import com.example.studio.model.CustomVehicleTemplate
import com.example.studio.model.CustomWheelAttachment
import com.example.studio.render.CustomVehicleRenderer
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
import kotlinx.coroutines.delay
import java.util.UUID
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class VehicleEditorTab(val label: String) {
  BODY("Body"),
  WHEELS("Wheels"),
  ROTOR("Rotor"),
  DRIVE("Drive"),
}

@Composable
fun CustomVehicleCreatorScreen(
  initialVehicle: CustomVehicleTemplate? = null,
  onImportImage: (Uri, String) -> String?,
  onSave: (CustomVehicleTemplate) -> Unit,
  onSwitchToCharacterKind: ((CustomCreatorKind) -> Unit)? = null,
  onClose: () -> Unit,
) {
  BackHandler { onClose() }

  var vehicle by remember(initialVehicle?.id) {
    mutableStateOf(
      initialVehicle ?: CustomVehicleTemplate(
        name = "My Vehicle",
        bodyImagePath = "",
        wheels = listOf(
          CustomWheelAttachment(label = "Front", xNorm = 0.76f, yNorm = 0.86f, radiusNorm = 0.17f, style = BuiltInWheelStyle.CAR),
          CustomWheelAttachment(label = "Back", xNorm = 0.24f, yNorm = 0.86f, radiusNorm = 0.17f, style = BuiltInWheelStyle.CAR),
        ),
      ),
    )
  }
  var activeTab by remember { mutableStateOf(VehicleEditorTab.BODY) }
  var selectedWheelId by remember(initialVehicle?.id) { mutableStateOf(vehicle.wheels.firstOrNull()?.id) }
  var isTestDriving by remember { mutableStateOf(false) }
  var testDriveSpeed by remember { mutableFloatStateOf(1.0f) }
  var animTimeMs by remember { mutableLongStateOf(0L) }
  var toastMsg by remember { mutableStateOf<String?>(null) }

  val selectedWheel = vehicle.wheels.firstOrNull { it.id == selectedWheelId } ?: vehicle.wheels.firstOrNull()

  val scope = rememberCoroutineScope()
  val bodyPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      scope.launch {
        val path = withContext(Dispatchers.IO) { onImportImage(uri, "veh_body") }
        if (path != null) {
          vehicle = vehicle.copy(bodyImagePath = path)
          toastMsg = "Body image loaded"
        } else {
          toastMsg = "Could not load body image"
        }
      }
    }
  }

  val wheelPngPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    val targetWheelId = selectedWheel?.id
    if (uri != null && targetWheelId != null) {
      scope.launch {
        val path = withContext(Dispatchers.IO) { onImportImage(uri, "veh_wheel") }
        if (path != null) {
          vehicle = vehicle.copy(
            wheels = vehicle.wheels.map {
              if (it.id == targetWheelId) it.copy(style = BuiltInWheelStyle.CUSTOM_PNG, customImagePath = path) else it
            },
          )
          toastMsg = "Custom wheel PNG attached"
        } else {
          toastMsg = "Could not load wheel image"
        }
      }
    }
  }

  val rotorPngPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      scope.launch {
        val path = withContext(Dispatchers.IO) { onImportImage(uri, "veh_rotor") }
        if (path != null) {
          vehicle = vehicle.copy(rotorImagePath = path)
          toastMsg = "Rotor PNG attached"
        } else {
          toastMsg = "Could not load rotor image"
        }
      }
    }
  }

  LaunchedEffect(isTestDriving) {
    val start = System.currentTimeMillis()
    while (true) {
      if (isTestDriving) {
        animTimeMs = System.currentTimeMillis() - start
        delay(24L)
      } else {
        animTimeMs = 0L
        delay(180L)
      }
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(StudioVoid)
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars),
  ) {
    // Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(StudioSurface)
        .padding(horizontal = 6.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      IconButton(onClick = onClose, modifier = Modifier.testTag("veh_close_btn")) {
        Icon(Icons.Default.Close, contentDescription = "Close Vehicle Creator", tint = TextPrimary)
      }
      Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = CyanElectric, modifier = Modifier.size(18.dp))
      Text("Vehicle Creator", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.weight(1f))
      FilterChip(
        selected = isTestDriving,
        onClick = { isTestDriving = !isTestDriving },
        leadingIcon = {
          Icon(
            if (isTestDriving) Icons.Default.Stop else Icons.Default.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
        },
        label = { Text(if (isTestDriving) "Stop" else "Test Drive", fontSize = 11.sp) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AmberKeyframe.copy(alpha = 0.28f), selectedLabelColor = AmberKeyframe),
        modifier = Modifier.testTag("veh_test_drive_btn"),
      )
      Button(
        onClick = {
          if (vehicle.bodyImagePath.isBlank()) {
            toastMsg = "Please upload a vehicle Body PNG first"
          } else {
            onSave(vehicle.copy(name = vehicle.name.trim().ifBlank { "Custom Vehicle" }))
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAudio, contentColor = StudioVoid),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.testTag("veh_save_btn"),
      ) {
        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text("Save", fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }
    }

    if (onSwitchToCharacterKind != null) {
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
          FilterChip(
            selected = false,
            onClick = { onSwitchToCharacterKind(kind) },
            label = { Text(label, fontSize = 10.sp, maxLines = 1) },
            modifier = Modifier.testTag("creator_mode_${kind.name.lowercase()}"),
          )
        }
        FilterChip(
          selected = true,
          onClick = {},
          label = { Text("Vehicle", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = AmberKeyframe,
            selectedLabelColor = StudioVoid,
          ),
          modifier = Modifier.testTag("creator_mode_vehicle"),
        )
      }
    }

    // Live Preview Stage
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f)
        .background(Color(0xFF0F172A)),
    ) {
      ComposeCanvas(modifier = Modifier.fillMaxSize()) {
        // Subtle checkerboard + road line
        val tile = 26f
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
        val roadY = size.height * 0.78f
        drawRect(
          color = Color(0xFF334155),
          topLeft = Offset(0f, roadY),
          size = Size(size.width, size.height - roadY),
        )
        drawLine(Color(0xFFFACC15), Offset(0f, roadY + 12f), Offset(size.width, roadY + 12f), strokeWidth = 3f)

        val driveOffsetPx = if (isTestDriving) {
          sin(animTimeMs * 0.0014f * testDriveSpeed) * (size.width * 0.24f)
        } else 0f
        val wheelRadiusPx = (size.height * 0.08f).coerceAtLeast(16f)
        val dispSpinDeg = (driveOffsetPx / wheelRadiusPx) * (180f / PI.toFloat())
        val autoSpinDeg = if (isTestDriving) animTimeMs * vehicle.defaultAutoSpinSpeed * 0.36f else 0f
        val rotorSpin = if (isTestDriving) animTimeMs * testDriveSpeed * 1.4f else 0f

        val nc = drawContext.canvas.nativeCanvas
        nc.save()
        nc.translate(size.width * 0.5f + driveOffsetPx, roadY)
        CustomVehicleRenderer.drawCustomVehicle(
          canvas = nc,
          vehicle = vehicle,
          baseUnitPx = minOf(size.width, size.height) * 0.34f,
          wheelSpinDeg = dispSpinDeg + autoSpinDeg,
          rotorSpinDeg = rotorSpin,
          opacity = 1f,
          timeMs = animTimeMs,
          highlightWheelId = selectedWheel?.id,
          showGuides = !isTestDriving,
        )
        nc.restore()
      }

      if (vehicle.bodyImagePath.isBlank()) {
        Surface(
          color = StudioVoid.copy(alpha = 0.82f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.align(Alignment.Center).padding(16.dp),
        ) {
          Text(
            "Upload Vehicle Body PNG below,\nthen position rotating wheels!",
            color = TextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          )
        }
      }
      // Sleek Slim Top X & Right Y Sliders for Wheel / Rotor (matches Animation Stage style)
      run {
        val isRotorTarget = activeTab == VehicleEditorTab.ROTOR && !vehicle.rotorImagePath.isNullOrBlank()
        val targetWheel = if (!isRotorTarget) selectedWheel else null
        if (isRotorTarget) {
          CanvasPositionControlsOverlay(
            xValue = vehicle.rotorXNorm,
            yValue = vehicle.rotorYNorm,
            xRange = 0f..1f,
            yRange = -0.4f..1f,
            accentColor = VioletRig,
            testTagPrefix = "veh_canvas",
            onSetX = { nx -> vehicle = vehicle.copy(rotorXNorm = nx.coerceIn(0f, 1f)) },
            onSetY = { ny -> vehicle = vehicle.copy(rotorYNorm = ny.coerceIn(-0.4f, 1f)) },
          )
        } else if (targetWheel != null) {
          CanvasPositionControlsOverlay(
            xValue = targetWheel.xNorm,
            yValue = targetWheel.yNorm,
            xRange = -0.2f..1.2f,
            yRange = 0.1f..1.2f,
            accentColor = AmberKeyframe,
            testTagPrefix = "veh_canvas",
            onSetX = { nx ->
              vehicle = vehicle.copy(
                wheels = vehicle.wheels.map { if (it.id == targetWheel.id) it.copy(xNorm = nx.coerceIn(-0.2f, 1.2f)) else it },
              )
            },
            onSetY = { ny ->
              vehicle = vehicle.copy(
                wheels = vehicle.wheels.map { if (it.id == targetWheel.id) it.copy(yNorm = ny.coerceIn(0.1f, 1.2f)) else it },
              )
            },
          )
        }
      }

      toastMsg?.let { msg ->
        Surface(
          color = StudioSurfaceElevated.copy(alpha = 0.94f),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.align(Alignment.TopCenter).padding(top = 34.dp),
        ) {
          Text(msg, color = CyanElectric, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
        }
      }
    }

    // Bottom Compact Single-Function Panel
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(StudioSurface)
        .border(1.dp, StudioBorder)
        .padding(horizontal = 10.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        VehicleEditorTab.entries.forEach { tab ->
          FilterChip(
            selected = activeTab == tab,
            onClick = { activeTab = tab },
            label = { Text(tab.label, fontSize = 11.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = VioletRig, selectedLabelColor = TextPrimary),
            modifier = Modifier.testTag("veh_tab_${tab.name.lowercase()}"),
          )
        }
      }

      when (activeTab) {
        VehicleEditorTab.BODY -> {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = vehicle.name,
              onValueChange = { vehicle = vehicle.copy(name = it) },
              label = { Text("Vehicle Name", fontSize = 11.sp) },
              singleLine = true,
              modifier = Modifier.weight(1f).testTag("veh_name_input"),
            )
            Button(
              onClick = { bodyPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
              colors = ButtonDefaults.buttonColors(containerColor = CyanElectric, contentColor = StudioVoid),
              modifier = Modifier.testTag("veh_upload_body_btn"),
            ) {
              Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(if (vehicle.bodyImagePath.isBlank()) "Body PNG" else "Replace", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
          }
          VehicleCompactSlider("Body Scale", "${"%.2f".format(vehicle.bodyScale)}x", vehicle.bodyScale, 0.5f..2.2f) {
            vehicle = vehicle.copy(bodyScale = it)
          }
          VehicleCompactSlider("Auto Wheel Spin", "${"%.1f".format(vehicle.defaultAutoSpinSpeed)}x", vehicle.defaultAutoSpinSpeed, -3f..3f) {
            vehicle = vehicle.copy(defaultAutoSpinSpeed = it)
          }
        }

        VehicleEditorTab.WHEELS -> {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            vehicle.wheels.forEachIndexed { i, w ->
              FilterChip(
                selected = selectedWheel?.id == w.id,
                onClick = { selectedWheelId = w.id },
                label = { Text("${i + 1}: ${w.label}", fontSize = 10.sp) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AmberKeyframe.copy(alpha = 0.28f), selectedLabelColor = AmberKeyframe),
              )
            }
            IconButton(
              onClick = {
                val id = UUID.randomUUID().toString()
                val nw = CustomWheelAttachment(
                  id = id,
                  label = "W${vehicle.wheels.size + 1}",
                  xNorm = 0.50f,
                  yNorm = 0.86f,
                  radiusNorm = 0.16f,
                  style = selectedWheel?.style ?: BuiltInWheelStyle.CAR,
                )
                vehicle = vehicle.copy(wheels = vehicle.wheels + nw)
                selectedWheelId = id
              },
              modifier = Modifier.testTag("veh_add_wheel"),
            ) {
              Icon(Icons.Default.Add, contentDescription = "Add wheel", tint = EmeraldAudio)
            }
            if (selectedWheel != null) {
              IconButton(
                onClick = {
                  val rem = vehicle.wheels.filterNot { it.id == selectedWheel.id }
                  vehicle = vehicle.copy(wheels = rem)
                  selectedWheelId = rem.firstOrNull()?.id
                },
                modifier = Modifier.testTag("veh_delete_wheel"),
              ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete selected wheel", tint = RoseAlert)
              }
            }
          }

          if (selectedWheel != null) {
            // Built-in wheel style chips + custom PNG option
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              BuiltInWheelStyle.entries.forEach { st ->
                FilterChip(
                  selected = selectedWheel.style == st,
                  onClick = {
                    if (st == BuiltInWheelStyle.CUSTOM_PNG && selectedWheel.customImagePath.isNullOrBlank()) {
                      wheelPngPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    } else {
                      vehicle = vehicle.copy(
                        wheels = vehicle.wheels.map { if (it.id == selectedWheel.id) it.copy(style = st) else it },
                      )
                    }
                  },
                  label = { Text(st.label, fontSize = 10.sp) },
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              // 4-Way Nudge for selected wheel
              IconButton(onClick = {
                vehicle = vehicle.copy(wheels = vehicle.wheels.map { if (it.id == selectedWheel.id) it.copy(xNorm = (it.xNorm - 0.02f).coerceIn(-0.2f, 1.2f)) else it })
              }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wheel left", tint = CyanElectric, modifier = Modifier.size(18.dp)) }
              IconButton(onClick = {
                vehicle = vehicle.copy(wheels = vehicle.wheels.map { if (it.id == selectedWheel.id) it.copy(yNorm = (it.yNorm - 0.02f).coerceIn(0.1f, 1.2f)) else it })
              }) { Icon(Icons.Default.ArrowUpward, contentDescription = "Wheel up", tint = CyanElectric, modifier = Modifier.size(18.dp)) }
              IconButton(onClick = {
                vehicle = vehicle.copy(wheels = vehicle.wheels.map { if (it.id == selectedWheel.id) it.copy(yNorm = (it.yNorm + 0.02f).coerceIn(0.1f, 1.2f)) else it })
              }) { Icon(Icons.Default.ArrowDownward, contentDescription = "Wheel down", tint = CyanElectric, modifier = Modifier.size(18.dp)) }
              IconButton(onClick = {
                vehicle = vehicle.copy(wheels = vehicle.wheels.map { if (it.id == selectedWheel.id) it.copy(xNorm = (it.xNorm + 0.02f).coerceIn(-0.2f, 1.2f)) else it })
              }) { Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Wheel right", tint = CyanElectric, modifier = Modifier.size(18.dp)) }

              FilterChip(
                selected = selectedWheel.inFrontOfBody,
                onClick = {
                  vehicle = vehicle.copy(wheels = vehicle.wheels.map { if (it.id == selectedWheel.id) it.copy(inFrontOfBody = !it.inFrontOfBody) else it })
                },
                label = { Text(if (selectedWheel.inFrontOfBody) "Front" else "Behind", fontSize = 10.sp) },
              )
            }

            VehicleCompactSlider("Wheel Size", "${(selectedWheel.radiusNorm * 100).roundToInt()}%", selectedWheel.radiusNorm, 0.06f..0.45f) { r ->
              vehicle = vehicle.copy(wheels = vehicle.wheels.map { if (it.id == selectedWheel.id) it.copy(radiusNorm = r) else it })
            }
          }
        }

        VehicleEditorTab.ROTOR -> {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = { rotorPngPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
              colors = ButtonDefaults.buttonColors(containerColor = VioletRig, contentColor = TextPrimary),
              modifier = Modifier.weight(1f).testTag("veh_rotor_pick_btn"),
            ) {
              Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(if (vehicle.rotorImagePath.isNullOrBlank()) "Add Rotor / Fan PNG" else "Replace Rotor", fontSize = 11.sp, maxLines = 1)
            }
            if (!vehicle.rotorImagePath.isNullOrBlank()) {
              IconButton(
                onClick = { vehicle = vehicle.copy(rotorImagePath = null) },
                modifier = Modifier.testTag("veh_rotor_remove_btn"),
              ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Remove rotor", tint = RoseAlert)
              }
            }
          }
          if (!vehicle.rotorImagePath.isNullOrBlank()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
              IconButton(
                onClick = { vehicle = vehicle.copy(rotorXNorm = (vehicle.rotorXNorm - 0.03f).coerceIn(0f, 1f)) },
                modifier = Modifier.testTag("veh_rotor_left"),
              ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Rotor left", tint = CyanElectric, modifier = Modifier.size(20.dp))
              }
              IconButton(
                onClick = { vehicle = vehicle.copy(rotorYNorm = (vehicle.rotorYNorm - 0.03f).coerceIn(-0.4f, 1f)) },
                modifier = Modifier.testTag("veh_rotor_up"),
              ) {
                Icon(Icons.Default.ArrowUpward, contentDescription = "Rotor up", tint = CyanElectric, modifier = Modifier.size(20.dp))
              }
              IconButton(
                onClick = { vehicle = vehicle.copy(rotorYNorm = (vehicle.rotorYNorm + 0.03f).coerceIn(-0.4f, 1f)) },
                modifier = Modifier.testTag("veh_rotor_down"),
              ) {
                Icon(Icons.Default.ArrowDownward, contentDescription = "Rotor down", tint = CyanElectric, modifier = Modifier.size(20.dp))
              }
              IconButton(
                onClick = { vehicle = vehicle.copy(rotorXNorm = (vehicle.rotorXNorm + 0.03f).coerceIn(0f, 1f)) },
                modifier = Modifier.testTag("veh_rotor_right"),
              ) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Rotor right", tint = CyanElectric, modifier = Modifier.size(20.dp))
              }
            }
            VehicleCompactSlider("Rotor Size", "${"%.2f".format(vehicle.rotorScale)}x", vehicle.rotorScale, 0.15f..1.8f) {
              vehicle = vehicle.copy(rotorScale = it)
            }
            VehicleCompactSlider("Rotor Speed", "${"%.1f".format(vehicle.rotorSpinSpeed)}x", vehicle.rotorSpinSpeed, -3f..4f) {
              vehicle = vehicle.copy(rotorSpinSpeed = it)
            }
          }
        }

        VehicleEditorTab.DRIVE -> {
          VehicleCompactSlider("Test Drive Speed", "${"%.1f".format(testDriveSpeed)}x", testDriveSpeed, 0.25f..3.0f) {
            testDriveSpeed = it
          }
          Text(
            "Stage par vehicle move hone par sabhi wheels distance ke hisaab se automatic ghoomenge (aage/piche dono disha mein).",
            color = TextSecondary,
            fontSize = 11.sp,
          )
        }
      }
    }
  }
}

@Composable
private fun VehicleCompactSlider(
  label: String,
  valueText: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().height(34.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(label, color = TextSecondary, fontSize = 11.sp, modifier = Modifier.width(86.dp))
    Slider(
      value = value.coerceIn(range.start, range.endInclusive),
      onValueChange = onValueChange,
      valueRange = range,
      colors = SliderDefaults.colors(thumbColor = CyanElectric, activeTrackColor = CyanElectric),
      modifier = Modifier.weight(1f),
    )
    Text(valueText, color = CyanElectric, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(44.dp))
  }
}
