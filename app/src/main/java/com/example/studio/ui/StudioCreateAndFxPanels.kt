package com.example.studio.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studio.model.BackgroundPreset
import com.example.studio.model.BottomSubTool
import com.example.studio.model.CharacterCategory
import com.example.studio.model.ColorFilterPreset
import com.example.studio.model.CustomCharacterTemplate
import com.example.studio.model.CustomSceneTemplate
import com.example.studio.model.CustomVehicleTemplate
import com.example.studio.model.OverlayEffectPreset
import com.example.studio.model.ParticlePreset
import com.example.studio.model.PropCategory
import com.example.studio.model.PropGroup
import com.example.studio.model.RigBodyForm
import com.example.studio.model.StageElementType
import com.example.studio.model.StickerPreset
import com.example.studio.model.TransitionType
import com.example.studio.render.StudioItemPreviewCache
import com.example.studio.render.rememberItemPreviewBitmap
import com.example.studio.rig.CharacterPresetCatalog
import com.example.studio.timeline.TimelineAndCameraMath
import com.example.ui.theme.AmberKeyframe
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldAudio
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHighest
import com.example.ui.theme.StudioVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletRig
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CharactersToolPanel(
  uiState: StudioUiState,
  vm: StudioViewModel,
) {
  var selectedCategory by remember { mutableStateOf<CharacterCategory?>(null) }
  var showCustomTab by remember { mutableStateOf(false) }
  var showImportCharDialog by remember { mutableStateOf(false) }
  val allPresets = CharacterPresetCatalog.presets
  val customChars = uiState.customCharacters
  val customScenes = uiState.customScenes
  val totalCustomCount = customChars.size + customScenes.size

  val charZipPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    uri?.let { vm.importCustomPackUri(it) }
  }
  val charPngPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    uri?.let { vm.importCustomCharacterPngUri(it) }
  }

  LaunchedEffect(uiState.openCustomListSignal) {
    if (uiState.openCustomListSignal > 0) {
      showCustomTab = true
      selectedCategory = null
    }
  }

  val filtered = remember(selectedCategory) {
    if (selectedCategory == null) allPresets else allPresets.filter { it.category == selectedCategory }
  }
  val selected = uiState.project.elements.firstOrNull { it.id == uiState.selectedElementId }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

    Row(
      horizontalArrangement = Arrangement.spacedBy(5.dp),
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    ) {
      FilterChip(
        selected = showCustomTab,
        onClick = {
          showCustomTab = true
          selectedCategory = null
        },
        label = { Text("Custom ($totalCustomCount)", fontSize = 10.sp) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldAudio, selectedLabelColor = StudioVoid),
        modifier = Modifier.testTag("char_tab_custom"),
      )
      FilterChip(
        selected = !showCustomTab && selectedCategory == null,
        onClick = {
          showCustomTab = false
          selectedCategory = null
        },
        label = { Text("All (${allPresets.size})", fontSize = 10.sp) },
        modifier = Modifier.testTag("char_tab_all"),
      )
      CharacterCategory.entries.forEach { cat ->
        val count = remember(allPresets, cat) { allPresets.count { it.category == cat } }
        FilterChip(
          selected = !showCustomTab && selectedCategory == cat,
          onClick = {
            showCustomTab = false
            selectedCategory = cat
          },
          label = { Text("${cat.label} ($count)", fontSize = 10.sp) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanElectric, selectedLabelColor = StudioVoid),
          modifier = Modifier.testTag("char_tab_${cat.name.lowercase()}"),
        )
      }
    }

    if (showCustomTab) {
      Text("Custom Characters (${customChars.size})", fontSize = 10.sp, color = EmeraldAudio)
      LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxWidth().height(165.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        items(customChars, key = { it.id }) { tpl ->
          val thumb = rememberItemPreviewBitmap(
            key = "custom_char_${tpl.id}",
            darkBackdrop = false,
            renderer = remember(tpl) { StudioItemPreviewCache.customCharacterRenderer(tpl) },
          )
          SquarePreviewGridTile(
            label = tpl.name,
            bitmap = thumb,
            accent = EmeraldAudio,
            selected = selected?.rigStyle?.customCharacterId == tpl.id,
            testTag = "add_custom_char_${tpl.id}",
            onDelete = { vm.deleteCustomCharacter(tpl.id) },
            onClick = { vm.addCustomCharacterToStage(tpl) },
          )
        }
        item(key = "import_char_custom_tile") {
          AddImportGridTile(
            label = "Import",
            accent = EmeraldAudio,
            testTag = "btn_import_character_tile",
            onClick = { showImportCharDialog = true },
          )
        }
      }

      if (customScenes.isNotEmpty()) {
        Text("Custom Scenes (${customScenes.size})", fontSize = 10.sp, color = CyanElectric)
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        ) {
          customScenes.forEach { scene ->
            Surface(
              color = StudioSurfaceElevated,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .width(120.dp)
                .testTag("add_custom_scene_${scene.id}"),
              onClick = { vm.applyCustomSceneToStage(scene) },
            ) {
              Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(Icons.Default.Landscape, contentDescription = null, tint = CyanElectric, modifier = Modifier.size(18.dp))
                Text(scene.name, fontSize = 10.sp, color = TextPrimary, maxLines = 1)
              }
            }
          }
        }
      }
      Text(
        "Tap + Import to save characters permanently. Tap trash icon to delete.",
        fontSize = 10.sp,
        color = TextSecondary,
      )
    } else {
      LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxWidth().height(235.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        items(filtered, key = { it.id }) { preset ->
          val thumb = rememberItemPreviewBitmap(
            key = "char_${preset.id}",
            darkBackdrop = false,
            renderer = remember(preset.id) { StudioItemPreviewCache.characterRenderer(preset) },
          )
          SquarePreviewGridTile(
            label = preset.name,
            bitmap = thumb,
            accent = CyanElectric,
            selected = selected?.rigStyle?.presetId == preset.id,
            testTag = "add_char_${preset.id}",
            onClick = { vm.addCharacter(preset) },
          )
        }
        if (selectedCategory == null) {
          items(customChars, key = { "all_cc_${it.id}" }) { tpl ->
            val thumb = rememberItemPreviewBitmap(
              key = "custom_char_${tpl.id}",
              darkBackdrop = false,
              renderer = remember(tpl) { StudioItemPreviewCache.customCharacterRenderer(tpl) },
            )
            SquarePreviewGridTile(
              label = tpl.name,
              bitmap = thumb,
              accent = EmeraldAudio,
              selected = selected?.rigStyle?.customCharacterId == tpl.id,
              testTag = "add_all_custom_char_${tpl.id}",
              onDelete = { vm.deleteCustomCharacter(tpl.id) },
              onClick = { vm.addCustomCharacterToStage(tpl) },
            )
          }
        }
        item(key = "import_char_all_tile") {
          AddImportGridTile(
            label = "Import",
            accent = EmeraldAudio,
            testTag = "btn_import_character_all_tile",
            onClick = { showImportCharDialog = true },
          )
        }
      }
    }

    if (showImportCharDialog) {
      AlertDialog(
        onDismissRequest = { showImportCharDialog = false },
        containerColor = StudioSurfaceElevated,
        title = { Text("Import Character", color = TextPrimary, fontSize = 15.sp) },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = {
                showImportCharDialog = false
                charZipPicker.launch(arrayOf("application/zip", "application/octet-stream", "*/*"))
              },
              colors = ButtonDefaults.buttonColors(containerColor = EmeraldAudio, contentColor = StudioVoid),
              modifier = Modifier.fillMaxWidth().testTag("btn_import_char_zip"),
            ) {
              Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Import Character Pack (.zip)", fontSize = 12.sp)
            }
            OutlinedButton(
              onClick = {
                showImportCharDialog = false
                charPngPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
              },
              modifier = Modifier.fillMaxWidth().testTag("btn_import_char_png"),
            ) {
              Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Import Full-Body PNG", fontSize = 12.sp)
            }
          }
        },
        confirmButton = {},
        dismissButton = {
          TextButton(onClick = { showImportCharDialog = false }) { Text("Cancel", color = TextSecondary) }
        },
      )
    }

    if (selected != null && selected.type == StageElementType.CHARACTER) {
      SectionCard("Selected: ${selected.name}") {
        Button(
          onClick = { vm.selectSubTool(BottomSubTool.LOOK_WARDROBE) },
          colors = ButtonDefaults.buttonColors(containerColor = CyanElectric, contentColor = StudioVoid),
          modifier = Modifier.fillMaxWidth().testTag("btn_open_wardrobe"),
        ) {
          Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(15.dp))
          Spacer(Modifier.width(6.dp))
          Text(
            if (selected.rigStyle.bodyForm == RigBodyForm.HUMAN) "Edit Colors, Shoes, Beard & Dress" else "Edit Creature Colors & Size",
            fontSize = 11.sp,
          )
        }
        if (!selected.rigStyle.customSpriteSheetPath.isNullOrBlank()) {
          Text("Custom PNG Mode (Auto-Trimmed)", fontSize = 10.sp, color = AmberKeyframe)
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
              selected = selected.rigStyle.customPngAsSingleBody,
              onClick = { vm.setCustomPngMode(selected.id, singleBody = true) },
              label = { Text("Full Body", fontSize = 10.sp) },
              colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanElectric, selectedLabelColor = StudioVoid),
            )
            FilterChip(
              selected = !selected.rigStyle.customPngAsSingleBody,
              onClick = { vm.setCustomPngMode(selected.id, singleBody = false) },
              label = { Text("Sprite Sheet", fontSize = 10.sp) },
              colors = FilterChipDefaults.filterChipColors(selectedContainerColor = VioletRig, selectedLabelColor = StudioVoid),
            )
          }
          if (!selected.rigStyle.customPngAsSingleBody) {
            Button(
              onClick = { vm.openSpriteSheetEditor(selected.id) },
              colors = ButtonDefaults.buttonColors(containerColor = AmberKeyframe, contentColor = StudioVoid),
              modifier = Modifier.fillMaxWidth().testTag("btn_open_sprite_slicer"),
            ) {
              Icon(Icons.Default.Crop, contentDescription = null, modifier = Modifier.size(15.dp))
              Spacer(Modifier.width(5.dp))
              Text("Open Sprite Sheet Slicer", fontSize = 11.sp)
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VehiclesToolPanel(uiState: StudioUiState, vm: StudioViewModel) {
  val vehicles = remember { PropCategory.entries.filter { it.isVehicle } }
  val selected = uiState.project.elements.firstOrNull {
    it.id == uiState.selectedElementId && it.type == StageElementType.PROP_VEHICLE && it.propCategory.isVehicle
  }
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Button(
      onClick = { vm.openCustomVehicleCreator(null) },
      colors = ButtonDefaults.buttonColors(containerColor = CyanElectric, contentColor = StudioVoid),
      modifier = Modifier.fillMaxWidth().testTag("btn_create_vehicle_top"),
    ) {
      Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
      Spacer(Modifier.width(5.dp))
      Text("Create Custom Vehicle (Wheels & Rotor)", fontSize = 11.sp)
    }
    Text("${vehicles.size} Rigged Vehicles (Auto-Spinning Wheels + Rotors)", fontSize = 10.sp, color = CyanElectric)
    if (selected != null) {
      SectionCard("View, Tint, Wheel Spin & Keyframes: ${selected.name}") {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
          FilterChip(
            selected = !selected.isFrontView,
            onClick = { vm.setSelectedFrontView(false) },
            label = { Text("3/4 View", fontSize = 10.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanElectric, selectedLabelColor = StudioVoid),
            modifier = Modifier.weight(1f).testTag("vehicle_view_3_4"),
          )
          FilterChip(
            selected = selected.isFrontView,
            onClick = { vm.setSelectedFrontView(true) },
            label = { Text("Front View", fontSize = 10.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = VioletRig, selectedLabelColor = StudioVoid),
            modifier = Modifier.weight(1f).testTag("vehicle_view_front"),
          )
        }
        ColorPattiPickerRow("Tint", selected.colorTintHex, "vehicle_tint", allowReset = true) {
          vm.updateSelectedTintColor(it)
        }
        LabeledSlider("Wheel Spin Speed (${"%.1f".format(selected.autoWheelSpinSpeed)}x)", selected.autoWheelSpinSpeed, -3f..3f) {
          vm.updateAutoWheelSpinSpeed(it)
        }
        KeyframeBarActionStrip(
          timeMs = uiState.playheadMs,
          onPrev = vm::jumpToPrevKeyframe,
          onAdd = vm::addTransformKeyframeAtPlayhead,
          onDelete = vm::deleteKeyframeNearPlayhead,
          onNext = vm::jumpToNextKeyframe,
        )
      }
    }
    LazyVerticalGrid(
      columns = GridCells.Fixed(3),
      modifier = Modifier.fillMaxWidth().height(235.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      items(vehicles, key = { it.name }) { cat ->
        val thumb = rememberItemPreviewBitmap(
          key = "prop_${cat.name}",
          darkBackdrop = false,
          renderer = remember(cat) { StudioItemPreviewCache.propRenderer(cat) },
        )
        SquarePreviewGridTile(
          label = cat.label,
          bitmap = thumb,
          accent = CyanElectric,
          selected = selected?.customVehicleId == null && selected?.propCategory == cat,
          testTag = "add_vehicle_${cat.name.lowercase()}",
          onClick = { vm.addPropOrVehicle(cat) },
        )
      }
      items(uiState.customVehicles, key = { "cv_${it.id}" }) { cv ->
        val thumb = rememberItemPreviewBitmap(
          key = "custom_veh_${cv.id}",
          darkBackdrop = false,
          renderer = remember(cv) { StudioItemPreviewCache.customVehicleRenderer(cv) },
        )
        SquarePreviewGridTile(
          label = cv.name,
          bitmap = thumb,
          accent = EmeraldAudio,
          selected = selected?.customVehicleId == cv.id,
          testTag = "add_custom_vehicle_${cv.id}",
          onDelete = { vm.deleteCustomVehicle(cv.id) },
          onClick = { vm.addCustomVehicleToStage(cv) },
        )
      }
      item(key = "create_vehicle_tile") {
        AddImportGridTile(
          label = "Create Vehicle",
          accent = CyanElectric,
          testTag = "btn_create_vehicle_tile",
          onClick = { vm.openCustomVehicleCreator(null) },
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyPropsToolPanel(
  uiState: StudioUiState,
  vm: StudioViewModel,
) {
  var selectedGroup by remember { mutableStateOf<PropGroup?>(null) }
  var showCustomPropsOnly by remember { mutableStateOf(false) }
  val propPngPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    uri?.let { vm.importCustomPropUri(it) }
  }
  val selectedProp = uiState.project.elements.firstOrNull {
    it.id == uiState.selectedElementId && it.type == StageElementType.PROP_VEHICLE && !it.propCategory.isVehicle
  }
  val dailyProps = remember(selectedGroup, showCustomPropsOnly) {
    if (showCustomPropsOnly) emptyList()
    else PropCategory.entries.filter {
      !it.isVehicle && it != PropCategory.CUSTOM_PNG && (selectedGroup == null || it.propGroup == selectedGroup)
    }
  }
  val customProps = uiState.customProps

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

    if (selectedProp != null) {
      SectionCard("Selected Prop: ${selectedProp.name}") {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
          FilterChip(
            selected = !selectedProp.isFrontView,
            onClick = { vm.setSelectedFrontView(false) },
            label = { Text("3/4 View", fontSize = 10.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanElectric, selectedLabelColor = StudioVoid),
            modifier = Modifier.weight(1f).testTag("prop_view_3_4"),
          )
          FilterChip(
            selected = selectedProp.isFrontView,
            onClick = { vm.setSelectedFrontView(true) },
            label = { Text("Front View", fontSize = 10.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = VioletRig, selectedLabelColor = StudioVoid),
            modifier = Modifier.weight(1f).testTag("prop_view_front"),
          )
        }
        ColorPattiPickerRow("Tint", selectedProp.colorTintHex, "prop_tint", allowReset = true) {
          vm.updateSelectedTintColor(it)
        }
      }
    }

    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
      FilterChip(
        selected = !showCustomPropsOnly && selectedGroup == null,
        onClick = { showCustomPropsOnly = false; selectedGroup = null },
        label = { Text("All (${PropCategory.entries.count { !it.isVehicle && it != PropCategory.CUSTOM_PNG } + customProps.size})", fontSize = 10.sp) },
      )
      FilterChip(
        selected = showCustomPropsOnly,
        onClick = { showCustomPropsOnly = true; selectedGroup = null },
        label = { Text("Custom (${customProps.size})", fontSize = 10.sp) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldAudio, selectedLabelColor = StudioVoid),
        modifier = Modifier.testTag("prop_group_custom"),
      )
      PropGroup.entries.forEach { grp ->
        FilterChip(
          selected = !showCustomPropsOnly && selectedGroup == grp,
          onClick = { showCustomPropsOnly = false; selectedGroup = grp },
          label = { Text(grp.label, fontSize = 10.sp) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AmberKeyframe, selectedLabelColor = StudioVoid),
          modifier = Modifier.testTag("prop_group_${grp.name.lowercase()}"),
        )
      }
    }

    LazyVerticalGrid(
      columns = GridCells.Fixed(3),
      modifier = Modifier.fillMaxWidth().height(235.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      items(dailyProps, key = { it.name }) { cat ->
        val thumb = rememberItemPreviewBitmap(
          key = "prop_${cat.name}",
          darkBackdrop = false,
          renderer = remember(cat) { StudioItemPreviewCache.propRenderer(cat) },
        )
        SquarePreviewGridTile(
          label = cat.label,
          bitmap = thumb,
          accent = AmberKeyframe,
          selected = selectedProp?.propCategory == cat,
          testTag = "add_prop_${cat.name.lowercase()}",
          onClick = { vm.addPropOrVehicle(cat) },
        )
      }
      if (showCustomPropsOnly || selectedGroup == null) {
        items(customProps, key = { "cp_${it.id}" }) { prop ->
          val thumb = rememberItemPreviewBitmap(
            key = "custom_prop_${prop.id}",
            darkBackdrop = false,
            renderer = remember(prop.imagePath) { StudioItemPreviewCache.customPropRenderer(prop.imagePath) },
          )
          SquarePreviewGridTile(
            label = if (com.example.studio.model.isAnimatedGifPath(prop.imagePath)) "${prop.name} [GIF]" else prop.name,
            bitmap = thumb,
            accent = if (com.example.studio.model.isAnimatedGifPath(prop.imagePath)) VioletRig else EmeraldAudio,
            selected = selectedProp?.mediaPath == prop.imagePath,
            testTag = "add_custom_prop_${prop.id}",
            onDelete = { vm.deleteCustomProp(prop.id) },
            onClick = { vm.addCustomPropToStage(prop) },
          )
        }
      }
      item(key = "import_prop_tile") {
        AddImportGridTile(
          label = "Import PNG/GIF",
          accent = AmberKeyframe,
          testTag = "btn_import_prop_tile",
          onClick = {
            propPngPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
          },
        )
      }
    }
  }
}

private val BG_CATEGORIES = listOf("All", "Custom", "Gaon", "Shahar", "Nature", "Camp/Public", "School/Med", "Home/Travel")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScenesToolPanel(
  uiState: StudioUiState,
  vm: StudioViewModel,
) {
  var selectedCat by remember { mutableStateOf("All") }
  var addNewAtPlayhead by remember { mutableStateOf(true) }
  var showImportSceneDialog by remember { mutableStateOf(false) }

  val sceneImagePicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    uri?.let { vm.importCustomSceneImageUri(it) }
  }
  val sceneZipPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    uri?.let { vm.importCustomPackUri(it) }
  }

  val t = uiState.playheadMs
  val activeBgEl = uiState.project.elements.lastOrNull {
    it.type == StageElementType.BACKGROUND && t in it.startMs..it.endMs
  }
  val activeBg = activeBgEl?.backgroundPreset
  val selectedBgEl = uiState.project.elements.firstOrNull {
    it.id == uiState.selectedElementId && it.type == StageElementType.BACKGROUND
  }
  val builtInScenes = remember(selectedCat) {
    if (selectedCat == "Custom") emptyList()
    else BackgroundPreset.entries.filter { preset ->
      preset != BackgroundPreset.CUSTOM_IMAGE && (selectedCat == "All" || preset.category == selectedCat)
    }
  }
  val customScenes = uiState.customScenes

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
      FilterChip(
        selected = addNewAtPlayhead,
        onClick = { addNewAtPlayhead = true },
        label = { Text("+ Add at Playhead", fontSize = 10.sp) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldAudio, selectedLabelColor = StudioVoid),
        modifier = Modifier.testTag("bg_mode_add"),
      )
      FilterChip(
        selected = !addNewAtPlayhead,
        onClick = { addNewAtPlayhead = false },
        label = { Text("Swap Current", fontSize = 10.sp) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanElectric, selectedLabelColor = StudioVoid),
        modifier = Modifier.testTag("bg_mode_swap"),
      )
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(5.dp),
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    ) {
      BG_CATEGORIES.forEach { cat ->
        val count = when (cat) {
          "All" -> BackgroundPreset.entries.count { it != BackgroundPreset.CUSTOM_IMAGE } + customScenes.size
          "Custom" -> customScenes.size
          else -> BackgroundPreset.entries.count { it.category == cat }
        }
        FilterChip(
          selected = selectedCat == cat,
          onClick = { selectedCat = cat },
          label = { Text("$cat ($count)", fontSize = 10.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = if (cat == "Custom") EmeraldAudio else AmberKeyframe,
            selectedLabelColor = StudioVoid,
          ),
          modifier = Modifier.testTag("bg_cat_${cat.lowercase().replace("/", "_")}"),
        )
      }
    }

    LazyVerticalGrid(
      columns = GridCells.Fixed(3),
      modifier = Modifier.fillMaxWidth().height(235.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      items(builtInScenes, key = { it.name }) { preset ->
        val thumb = rememberItemPreviewBitmap(
          key = "bg_${preset.name}",
          darkBackdrop = false,
          renderer = remember(preset) { StudioItemPreviewCache.backgroundRenderer(preset) },
        )
        SquarePreviewGridTile(
          label = preset.label,
          bitmap = thumb,
          accent = CyanElectric,
          selected = activeBg == preset,
          cropImage = true,
          testTag = "bg_preset_${preset.name.lowercase()}",
          onClick = { vm.setBackgroundPreset(preset, addNewClip = addNewAtPlayhead) },
        )
      }
      if (selectedCat == "All" || selectedCat == "Custom") {
        items(customScenes, key = { "cs_${it.id}" }) { scene ->
          val thumb = rememberItemPreviewBitmap(
            key = "custom_scene_${scene.id}",
            darkBackdrop = false,
            renderer = remember(scene) { StudioItemPreviewCache.customSceneRenderer(scene) },
          )
          SquarePreviewGridTile(
            label = scene.name,
            bitmap = thumb,
            accent = EmeraldAudio,
            selected = activeBg == BackgroundPreset.CUSTOM_IMAGE && activeBgEl?.mediaPath == scene.imagePath,
            cropImage = true,
            fallbackIcon = Icons.Default.Landscape,
            testTag = "bg_custom_${scene.id}",
            onDelete = { vm.deleteCustomScene(scene.id) },
            onClick = {
              if (addNewAtPlayhead) {
                vm.setBackgroundPreset(BackgroundPreset.CUSTOM_IMAGE, customPath = scene.imagePath, addNewClip = true)
              } else {
                vm.applyCustomSceneToStage(scene)
              }
            },
          )
        }
      }
      item(key = "import_scene_tile") {
        AddImportGridTile(
          label = "Import",
          accent = CyanElectric,
          testTag = "btn_import_scene_tile",
          onClick = { showImportSceneDialog = true },
        )
      }
    }

    if (showImportSceneDialog) {
      AlertDialog(
        onDismissRequest = { showImportSceneDialog = false },
        containerColor = StudioSurfaceElevated,
        title = { Text("Import Scene / Background", color = TextPrimary, fontSize = 15.sp) },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = {
                showImportSceneDialog = false
                sceneImagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
              },
              colors = ButtonDefaults.buttonColors(containerColor = CyanElectric, contentColor = StudioVoid),
              modifier = Modifier.fillMaxWidth().testTag("btn_import_scene_img"),
            ) {
              Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Import Background Photo / PNG", fontSize = 12.sp)
            }
            OutlinedButton(
              onClick = {
                showImportSceneDialog = false
                sceneZipPicker.launch(arrayOf("application/zip", "application/octet-stream", "*/*"))
              },
              modifier = Modifier.fillMaxWidth().testTag("btn_import_scene_zip"),
            ) {
              Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Import Scene Pack (.zip)", fontSize = 12.sp)
            }
          }
        },
        confirmButton = {},
        dismissButton = {
          TextButton(onClick = { showImportSceneDialog = false }) { Text("Cancel", color = TextSecondary) }
        },
      )
    }

    if (selectedBgEl != null) {
      val bgTf = TimelineAndCameraMath.evaluateTransform(selectedBgEl.transformKeyframes, uiState.playheadMs, defaultY = 0.5f)
      SectionCard("Selected BG: ${selectedBgEl.name} (${formatTimecode(selectedBgEl.startMs)} - ${formatTimecode(selectedBgEl.endMs)})") {
        KeyframeBarActionStrip(
          timeMs = uiState.playheadMs,
          onPrev = vm::jumpToPrevKeyframe,
          onAdd = vm::addTransformKeyframeAtPlayhead,
          onDelete = vm::deleteKeyframeNearPlayhead,
          onNext = vm::jumpToNextKeyframe,
        )
        LabeledSlider("BG Zoom (${"%.2f".format(bgTf.scale)}x)", bgTf.scale.coerceIn(0.5f, 4.0f), 0.5f..4.0f) {
          vm.updateSelectedTransform(scale = it)
        }
        LabeledSlider("BG Scroll X (${"%.2f".format(bgTf.x)})", bgTf.x.coerceIn(-0.5f, 1.5f), -0.5f..1.5f) {
          vm.setSelectedStagePosition(xNorm = it)
        }
        LabeledSlider("BG Scroll Y (${"%.2f".format(bgTf.y)})", bgTf.y.coerceIn(-0.5f, 1.5f), -0.5f..1.5f) {
          vm.setSelectedStagePosition(yNorm = it)
        }
        ColorPattiPickerRow("BG Tint", selectedBgEl.colorTintHex, "bg_tint", allowReset = true) {
          vm.updateSelectedTintColor(it)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          OutlinedButton(onClick = { vm.selectSubTool(BottomSubTool.TRANSITIONS) }, modifier = Modifier.testTag("bg_open_transitions")) {
            Icon(Icons.Default.SwapHoriz, contentDescription = "BG Transitions", modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(3.dp))
            Text("Transitions", fontSize = 10.sp)
          }
          OutlinedButton(onClick = { vm.moveSelectedClipBy(-1000L) }, modifier = Modifier.testTag("bg_move_left")) {
            Icon(Icons.Default.FastRewind, contentDescription = "Move BG left", modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(3.dp))
            Text("-1s", fontSize = 10.sp)
          }
          OutlinedButton(onClick = { vm.moveSelectedClipBy(1000L) }, modifier = Modifier.testTag("bg_move_right")) {
            Icon(Icons.Default.FastForward, contentDescription = "Move BG right", modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(3.dp))
            Text("+1s", fontSize = 10.sp)
          }
          OutlinedButton(onClick = { vm.adjustSelectedClipDurationBy(-1000L) }, modifier = Modifier.testTag("bg_dur_minus")) {
            Text("-1s Len", fontSize = 10.sp)
          }
          OutlinedButton(onClick = { vm.adjustSelectedClipDurationBy(5000L) }, modifier = Modifier.testTag("bg_dur_plus")) {
            Text("+5s Len", fontSize = 10.sp)
          }
          OutlinedButton(
            onClick = vm::deleteSelectedElement,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseAlert),
            modifier = Modifier.testTag("bg_delete_scene"),
          ) {
            Icon(Icons.Default.Delete, contentDescription = "Delete Background", modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(3.dp))
            Text("Delete BG", fontSize = 10.sp)
          }
        }
      }
    }

    Surface(
      color = StudioSurfaceElevated,
      shape = RoundedCornerShape(8.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(
        text = "Auto Export Length: ${formatTimecode(uiState.project.effectiveContentDurationMs())} (till last object/scene on unlimited timeline)",
        fontSize = 10.sp,
        color = CyanElectric,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParticlesToolPanel(
  vm: StudioViewModel,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    LazyVerticalGrid(
      columns = GridCells.Fixed(3),
      modifier = Modifier.fillMaxWidth().height(235.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      items(ParticlePreset.entries, key = { it.name }) { preset ->
        val thumb = rememberItemPreviewBitmap(
          key = "part_${preset.name}",
          darkBackdrop = true,
          renderer = remember(preset) { StudioItemPreviewCache.particleRenderer(preset) },
        )
        SquarePreviewGridTile(
          label = preset.label,
          bitmap = thumb,
          accent = AmberKeyframe,
          cropImage = true,
          fallbackIcon = Icons.Default.AutoAwesome,
          testTag = "add_particle_${preset.name.lowercase()}",
          onClick = { vm.addParticleLayer(preset) },
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TransitionsToolPanel(uiState: StudioUiState, vm: StudioViewModel) {
  val selected = uiState.project.elements.firstOrNull { it.id == uiState.selectedElementId }
  val bgClips = remember(uiState.project.elements) {
    uiState.project.elements.filter { it.type == StageElementType.BACKGROUND }.sortedBy { it.startMs }
  }
  val fgClips = remember(uiState.project.elements) {
    uiState.project.elements.filter { it.type != StageElementType.BACKGROUND }.sortedBy { it.startMs }
  }
  val adjacentPairs = remember(bgClips, fgClips) {
    bgClips.zipWithNext().filter { (a, b) -> abs(a.endMs - b.startMs) <= 220L } +
      fgClips.zipWithNext().filter { (a, b) -> abs(a.endMs - b.startMs) <= 220L }
  }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    if (adjacentPairs.isNotEmpty()) {
      SectionCard("Between Adjacent Clips [◧]") {
        adjacentPairs.forEach { (leftClip, rightClip) ->
          Text("${leftClip.name}  [◧]  ${rightClip.name}", fontSize = 10.sp, color = CyanElectric)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            TransitionType.entries.take(6).forEach { tr ->
              FilterChip(
                selected = rightClip.inTransition == tr,
                onClick = { vm.setBetweenClipsTransition(leftClip.id, rightClip.id, tr, rightClip.transitionDurationMs) },
                leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(12.dp)) },
                label = { Text(tr.label, fontSize = 10.sp) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AmberKeyframe, selectedLabelColor = StudioVoid),
              )
            }
          }
        }
      }
    }

    if (selected == null) {
      Text("Select any clip on stage/timeline or tap [◧] between clips to set transitions.", fontSize = 11.sp, color = TextSecondary)
      return
    }
    SectionCard("In Transition (${selected.name})") {
      FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        TransitionType.entries.forEach { tr ->
          FilterChip(
            selected = selected.inTransition == tr,
            onClick = { vm.updateSelectedTransitions(inTransition = tr) },
            label = { Text(tr.label, fontSize = 10.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanElectric, selectedLabelColor = StudioVoid),
          )
        }
      }
    }
    SectionCard("Out Transition") {
      FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        TransitionType.entries.forEach { tr ->
          FilterChip(
            selected = selected.outTransition == tr,
            onClick = { vm.updateSelectedTransitions(outTransition = tr) },
            label = { Text(tr.label, fontSize = 10.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CoralAccent, selectedLabelColor = StudioVoid),
          )
        }
      }
    }
    LabeledSlider("Transition Duration (${selected.transitionDurationMs}ms)", selected.transitionDurationMs.toFloat(), 150f..2000f) {
      vm.updateSelectedTransitions(durationMs = it.toLong())
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FiltersAndOverlaysToolPanel(uiState: StudioUiState, vm: StudioViewModel) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    SectionCard("Color Grading Filter") {
      FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ColorFilterPreset.entries.forEach { f ->
          FilterChip(
            selected = uiState.project.colorFilter == f,
            onClick = { vm.updateColorFilter(f) },
            label = { Text(f.label, fontSize = 10.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanElectric, selectedLabelColor = StudioVoid),
          )
        }
      }
    }
    SectionCard("Screen Overlay FX") {
      FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OverlayEffectPreset.entries.forEach { ov ->
          FilterChip(
            selected = uiState.project.overlayEffect == ov,
            onClick = { vm.updateOverlayEffect(ov) },
            label = { Text(ov.label, fontSize = 10.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AmberKeyframe, selectedLabelColor = StudioVoid),
          )
        }
      }
      LabeledSlider("Overlay Intensity (${(uiState.project.overlayIntensity * 100).toInt()}%)", uiState.project.overlayIntensity, 0f..1f) {
        vm.updateOverlayEffect(uiState.project.overlayEffect, it)
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StickersToolPanel(uiState: StudioUiState, vm: StudioViewModel) {
  var bubbleText by remember { mutableStateOf("Arre Waah!") }
  val selected = uiState.project.elements.firstOrNull { it.id == uiState.selectedElementId }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text("20 Comic Stickers & Transparent PNG Props (Building, Tree, House, Charpai…)", fontSize = 10.sp, color = CyanElectric)
    OutlinedTextField(
      value = if (selected?.type == StageElementType.STICKER) selected.textContent else bubbleText,
      onValueChange = {
        bubbleText = it
        if (selected?.type == StageElementType.STICKER) vm.updateTextContent(it)
      },
      label = { Text("Speech Bubble Text", fontSize = 10.sp) },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
    )
    val ctx = LocalContext.current
    LazyVerticalGrid(
      columns = GridCells.Fixed(3),
      modifier = Modifier.fillMaxWidth().height(235.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      items(StickerPreset.entries, key = { it.name }) { st ->
        val thumb = rememberItemPreviewBitmap(
          key = "st_${st.name}",
          darkBackdrop = false,
          renderer = remember(st) { StudioItemPreviewCache.stickerRenderer(ctx, st) },
        )
        SquarePreviewGridTile(
          label = st.label,
          bitmap = thumb,
          accent = CyanElectric,
          selected = selected?.type == StageElementType.STICKER && selected.stickerPreset == st,
          testTag = "add_sticker_${st.name.lowercase()}",
          onClick = { vm.addStickerLayer(st, bubbleText) },
        )
      }
    }
  }
}

@Composable
fun TextTitlesToolPanel(uiState: StudioUiState, vm: StudioViewModel) {
  var textInput by remember { mutableStateOf("Gaon ki Kahani") }
  val selectedEl = uiState.project.elements.firstOrNull { it.id == uiState.selectedElementId }
  val isTextSelected = selectedEl?.type == StageElementType.TEXT_OVERLAY || selectedEl?.type == StageElementType.STICKER

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      OutlinedTextField(
        value = if (isTextSelected && selectedEl != null) selectedEl.textContent else textInput,
        onValueChange = {
          textInput = it
          if (isTextSelected) vm.updateTextContent(it)
        },
        label = { Text("Title / Subtitle Text", fontSize = 10.sp) },
        singleLine = true,
        modifier = Modifier.weight(1f),
      )
      Button(
        onClick = { vm.addTextOverlay(textInput) },
        colors = ButtonDefaults.buttonColors(containerColor = AmberKeyframe, contentColor = StudioVoid),
      ) {
        Icon(Icons.Default.TextFields, contentDescription = null, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(3.dp))
        Text("Add", fontSize = 11.sp)
      }
    }

    if (isTextSelected && selectedEl != null) {
      SectionCard("Colorful Text & Motion Keyframes") {
        ColorPattiPickerRow("Fill", selectedEl.textColorHex, "txt_fill") {
          vm.updateTextStyle(textColorHex = it)
        }
        ColorPattiPickerRow("Pill Bg", selectedEl.textBgHex, "txt_bg", allowAlpha = true) {
          vm.updateTextStyle(textBgHex = it)
        }
        ColorPattiPickerRow("Outline", selectedEl.textOutlineHex, "txt_out") {
          vm.updateTextStyle(textOutlineHex = it)
        }
        LabeledSlider("Text Size (${selectedEl.textSizeSp.toInt()}sp)", selectedEl.textSizeSp, 14f..48f) {
          vm.updateTextStyle(textSizeSp = it)
        }
        KeyframeBarActionStrip(
          timeMs = uiState.playheadMs,
          onPrev = vm::jumpToPrevKeyframe,
          onAdd = vm::addTransformKeyframeAtPlayhead,
          onDelete = vm::deleteKeyframeNearPlayhead,
          onNext = vm::jumpToNextKeyframe,
        )
      }
    }
  }
}

@Composable
fun CameraMotionToolPanel(uiState: StudioUiState, vm: StudioViewModel) {
  val cam = TimelineAndCameraMath.evaluateCamera(uiState.project.cameraKeyframes, uiState.playheadMs)
  SectionCard("2D Camera Keyframe @ ${formatTimecode(uiState.playheadMs)}") {
    KeyframeBarActionStrip(
      timeMs = uiState.playheadMs,
      onPrev = vm::jumpToPrevKeyframe,
      onAdd = vm::addTransformKeyframeAtPlayhead,
      onDelete = vm::deleteKeyframeNearPlayhead,
      onNext = vm::jumpToNextKeyframe,
    )
    LabeledSlider("Camera Zoom (${"%.2f".format(cam.zoom)}x)", cam.zoom, 0.55f..2.6f) {
      vm.updateCameraKeyframeAtPlayhead(zoom = it)
    }
    LabeledSlider("Pan X (${"%.2f".format(cam.panX)})", cam.panX, -0.45f..0.45f) {
      vm.updateCameraKeyframeAtPlayhead(panX = it)
    }
    LabeledSlider("Pan Y (${"%.2f".format(cam.panY)})", cam.panY, -0.45f..0.45f) {
      vm.updateCameraKeyframeAtPlayhead(panY = it)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedButton(onClick = { vm.updateCameraKeyframeAtPlayhead(shake = 0.6f) }, modifier = Modifier.weight(1f)) {
        Text("Shake Burst", fontSize = 11.sp)
      }
      OutlinedButton(onClick = { vm.updateCameraKeyframeAtPlayhead(panX = 0f, panY = 0f, zoom = 1f, shake = 0f) }, modifier = Modifier.weight(1f)) {
        Text("Reset Camera", fontSize = 11.sp)
      }
    }
  }
}
