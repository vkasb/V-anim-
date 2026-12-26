package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.FlutterDash
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RotateLeft
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.ViewTimeline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studio.audio.VoiceToAnimationEngine
import com.example.studio.data.AppPreferences
import com.example.studio.data.AppSettings
import com.example.studio.license.ActivationScreen
import com.example.studio.license.LicenseInfoDialog
import com.example.studio.license.LicenseStatus
import com.example.studio.license.OfflineLicenseStore
import com.example.studio.ui.StudioSettingsDialog
import com.example.studio.model.AspectRatioPreset
import com.example.studio.model.BottomMenuCategory
import com.example.studio.model.BottomSubTool
import com.example.studio.model.CustomCharacterTemplate
import com.example.studio.model.CustomCreatorKind
import com.example.studio.model.CustomSceneTemplate
import com.example.studio.model.StageElementType
import com.example.studio.model.VoiceEffect
import com.example.studio.render.StageHitTarget
import com.example.studio.render.StudioStageRenderer
import com.example.studio.timeline.EvaluatedCamera
import com.example.studio.timeline.EvaluatedElementState
import com.example.studio.timeline.TimelineAndCameraMath
import com.example.studio.ui.CustomCharacterCreatorScreen
import com.example.studio.ui.CustomVehicleCreatorScreen
import com.example.studio.ui.CustomRigEditorScreen
import com.example.studio.ui.CustomSceneCreatorScreen
import com.example.studio.ui.ExportMp4Sheet
import com.example.studio.ui.ExportUiState
import com.example.studio.ui.MyProjectsSheet
import com.example.studio.ui.SpriteSheetEditorSheet
import com.example.studio.ui.StudioExpandableDrawer
import com.example.studio.ui.StudioUiState
import com.example.studio.ui.StudioViewModel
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
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VectorAnimTheme
import com.example.ui.theme.VioletRig
import kotlin.math.hypot

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val initialSettings = AppPreferences.load(this)
    requestedOrientation = initialSettings.orientationMode.activityInfo
    setContent {
      var appSettings by remember { mutableStateOf(initialSettings) }
      LaunchedEffect(appSettings.orientationMode) {
        requestedOrientation = appSettings.orientationMode.activityInfo
      }
      VectorAnimTheme(isLightMode = appSettings.isLightMode) {
        OfflineLicenseGate(
          appSettings = appSettings,
          onUpdateSettings = { updated ->
            appSettings = updated
            AppPreferences.save(this@MainActivity, updated)
          },
        )
      }
    }
  }
}

@Composable
private fun OfflineLicenseGate(
  appSettings: AppSettings,
  onUpdateSettings: (AppSettings) -> Unit,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val store = remember(context) { OfflineLicenseStore(context.applicationContext) }
  var licenseStatus by remember { mutableStateOf(store.checkStatus()) }
  var activationError by remember { mutableStateOf<String?>(null) }
  var showLicenseDialog by remember { mutableStateOf(false) }
  var showSettingsDialog by remember { mutableStateOf(false) }

  // Re-verify clock & expiry every time the app returns to foreground.
  DisposableEffect(lifecycleOwner, store) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        licenseStatus = store.checkStatus()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  // Live anti-rollback & expiry guard while the app stays open.
  LaunchedEffect(licenseStatus is LicenseStatus.Activated, store) {
    while (licenseStatus is LicenseStatus.Activated) {
      delay(30_000L)
      licenseStatus = store.checkStatus()
    }
  }

  val currentStatus = licenseStatus
  if (currentStatus is LicenseStatus.Activated) {
    VectorAnimStudioApp(
      licenseStatus = currentStatus,
      onOpenLicenseInfo = { showLicenseDialog = true },
      onOpenSettings = { showSettingsDialog = true },
    )
    if (showSettingsDialog) {
      StudioSettingsDialog(
        settings = appSettings,
        licenseLabel = currentStatus.planLabel,
        onUpdateSettings = onUpdateSettings,
        onOpenLicenseInfo = { showLicenseDialog = true },
        onDismiss = { showSettingsDialog = false },
      )
    }
    if (showLicenseDialog) {
      LicenseInfoDialog(
        status = currentStatus,
        onRenewKey = { newKey ->
          val (updatedStatus, err) = store.activate(newKey)
          if (err == null && updatedStatus is LicenseStatus.Activated) {
            licenseStatus = updatedStatus
            activationError = null
            true to null
          } else {
            false to (err ?: "Key apply nahi ho saki.")
          }
        },
        onDismiss = { showLicenseDialog = false },
      )
    }
  } else {
    ActivationScreen(
      status = currentStatus,
      errorMessage = activationError,
      onActivate = { rawKey ->
        val (updatedStatus, err) = store.activate(rawKey)
        licenseStatus = updatedStatus
        activationError = err
        if (err == null && updatedStatus is LicenseStatus.Activated) {
          Toast.makeText(context, "App Activated!", Toast.LENGTH_SHORT).show()
        }
      },
      onRecheckClock = {
        val checked = store.checkStatus()
        licenseStatus = checked
        activationError = null
      },
    )
  }
}

@Composable
fun VectorAnimStudioApp(
  licenseStatus: LicenseStatus.Activated,
  onOpenLicenseInfo: () -> Unit,
  onOpenSettings: () -> Unit,
  vm: StudioViewModel = viewModel(),
) {
  val uiState by vm.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current

  var pendingImageMode by remember { mutableStateOf("PNG_LAYER") }
  var pendingVoiceEffect by remember { mutableStateOf(VoiceEffect.NORMAL) }
  var pendingExportChar by remember { mutableStateOf<CustomCharacterTemplate?>(null) }
  var pendingExportScene by remember { mutableStateOf<CustomSceneTemplate?>(null) }

  val exportZipLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/zip"),
  ) { uri ->
    val ch = pendingExportChar
    val sc = pendingExportScene
    pendingExportChar = null
    pendingExportScene = null
    if (uri != null) {
      when {
        ch != null -> vm.exportCharacterPackToUri(ch, uri)
        sc != null -> vm.exportScenePackToUri(sc, uri)
      }
    }
  }

  val importZipLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    uri?.let { vm.importCustomPackUri(it) }
  }

  fun launchExportCharacterPack(template: CustomCharacterTemplate) {
    pendingExportChar = template
    pendingExportScene = null
    val safeName = template.name.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "character" }
    exportZipLauncher.launch("${safeName}_character.zip")
  }

  fun launchExportScenePack(scene: CustomSceneTemplate) {
    pendingExportScene = scene
    pendingExportChar = null
    val safeName = scene.name.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "scene" }
    exportZipLauncher.launch("${safeName}_scene.zip")
  }

  fun launchImportCustomPack() {
    vm.closeMainMenu()
    importZipLauncher.launch(arrayOf("application/zip", "application/octet-stream", "*/*"))
  }

  LaunchedEffect(uiState.statusBannerMessage) {
    if (uiState.statusBannerMessage != null) {
      delay(2600L)
      vm.clearStatusBanner()
    }
  }

  val galleryImagePicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    uri?.let { vm.importLocalImage(it, pendingImageMode) }
  }

  val fileImagePicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    uri?.let { vm.importLocalImage(it, pendingImageMode) }
  }

  val galleryVideoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    uri?.let { vm.importLocalVideo(it) }
  }

  val fileVideoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    uri?.let { vm.importLocalVideo(it) }
  }

  val audioPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    uri?.let { vm.importLocalAudio(it, pendingVoiceEffect) }
  }

  val micPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    if (granted) {
      vm.toggleMicRecording(pendingVoiceEffect)
    } else {
      Toast.makeText(context, context.getString(R.string.mic_permission_needed), Toast.LENGTH_SHORT).show()
    }
  }

  fun launchImagePicker(mode: String, useFilePicker: Boolean) {
    pendingImageMode = mode
    if (useFilePicker) {
      fileImagePicker.launch(arrayOf("image/*"))
    } else {
      galleryImagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
  }

  fun launchVideoPicker(useFilePicker: Boolean) {
    if (useFilePicker) {
      fileVideoPicker.launch(arrayOf("video/*"))
    } else {
      galleryVideoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
    }
  }

  fun handleMicClick(effect: VoiceEffect) {
    pendingVoiceEffect = effect
    val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    if (hasPerm) {
      vm.toggleMicRecording(effect)
    } else {
      micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }
  }

  fun shareOrOpenExportedVideo(filePath: String) {
    val uri = (uiState.exportState as? ExportUiState.Success)?.result?.mediaStoreUri
    if (uri != null) {
      val share = Intent(Intent.ACTION_SEND).apply {
        type = "video/mp4"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
      context.startActivity(Intent.createChooser(share, "Share Exported Video"))
    } else {
      Toast.makeText(context, "Saved at: $filePath", Toast.LENGTH_LONG).show()
    }
  }

  BackHandler(
    enabled = !uiState.showHomeScreen ||
      uiState.isMainMenuOpen ||
      uiState.activeSubMenuCategory != null ||
      uiState.showEditModeDialog ||
      uiState.showCreateKindDialog ||
      uiState.showCustomCharacterCreator ||
      uiState.showCustomRigEditor ||
      uiState.showCustomSceneCreator ||
      uiState.showCustomVehicleCreator ||
      uiState.isFullscreenPreview ||
      uiState.activeCategory != null ||
      uiState.showProjectsSheet ||
      uiState.showExportSheet ||
      uiState.spriteEditorElementId != null,
  ) {
    when {
      uiState.showCreateKindDialog -> vm.closeCreateKindDialog()
      uiState.showEditModeDialog -> vm.closeEditMode()
      uiState.activeSubMenuCategory != null -> vm.closeSubMenuDialog()
      uiState.isMainMenuOpen -> vm.closeMainMenu()
      uiState.showCustomVehicleCreator -> vm.closeCustomVehicleCreator()
      uiState.showCustomSceneCreator -> vm.closeCustomSceneCreator()
      uiState.showCustomRigEditor -> vm.closeCustomRigEditor()
      uiState.showCustomCharacterCreator -> vm.closeCustomCharacterCreator()
      uiState.spriteEditorElementId != null -> vm.closeSpriteSheetEditor()
      uiState.showExportSheet -> vm.closeExportSheet()
      uiState.showProjectsSheet -> vm.closeProjectsSheet()
      uiState.isFullscreenPreview -> vm.toggleFullscreenPreview()
      uiState.activeCategory != null -> vm.closeMenuDrawer()
      !uiState.showHomeScreen -> vm.openHomeScreen()
    }
  }

  Scaffold(
    containerColor = StudioVoid,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize()) {
      if (uiState.showCustomRigEditor) {
        CustomRigEditorScreen(
          initialTemplate = uiState.editingRigCharacter,
          onSaveAndImport = { template, addToStage ->
            vm.saveCustomCharacter(template, addToStage)
          },
          onDismiss = vm::closeCustomRigEditor,
        )
      } else if (uiState.showCustomCharacterCreator) {
        CustomCharacterCreatorScreen(
          initialTemplate = uiState.editingCustomCharacter,
          initialKind = uiState.creatorInitialKind,
          onSaveAndImport = { template, addToStage ->
            vm.saveCustomCharacter(template, addToStage)
          },
          onDismiss = vm::closeCustomCharacterCreator,
        )
      } else if (uiState.showCustomVehicleCreator) {
        CustomVehicleCreatorScreen(
          initialVehicle = uiState.editingCustomVehicle,
          onImportImage = { uri, prefix -> vm.importVehicleImageUri(uri, prefix) },
          onSave = { vehicle -> vm.saveCustomVehicle(vehicle, addToStageNow = true) },
          onClose = vm::closeCustomVehicleCreator,
        )
      } else if (uiState.showCustomSceneCreator) {
        CustomSceneCreatorScreen(
          initialScene = uiState.editingCustomScene,
          onSaveScene = { scene, applyToStage ->
            vm.saveCustomScene(scene, applyToStage)
          },
          onDismiss = vm::closeCustomSceneCreator,
        )
      } else if (uiState.showHomeScreen) {
        StudioHomeScreen(
          uiState = uiState,
          vm = vm,
          onOpenSettings = onOpenSettings,
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        )
      } else {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        // 1. Zero-Gap Stage + Full-Reclaimed-Height Expandable Drawer / Timeline
        BoxWithConstraints(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
        ) {
          val boxW = maxWidth
          val boxH = maxHeight
          val isLandscape = boxW > boxH * 1.15f
          val drawerOpen = !uiState.isFullscreenPreview && uiState.activeCategory != null && uiState.activeSubTool != null

          if (isLandscape && drawerOpen) {
            Row(modifier = Modifier.fillMaxSize()) {
              Column(
                modifier = Modifier
                  .weight(0.47f)
                  .fillMaxHeight(),
              ) {
                StageViewport(
                  uiState = uiState,
                  vm = vm,
                  modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                )
                StudioStageQuickDock(
                  uiState = uiState,
                  vm = vm,
                  compact = true,
                )
              }
              val cat = uiState.activeCategory
              val sub = uiState.activeSubTool
              if (cat != null && sub != null) {
                StudioExpandableDrawer(
                  activeCategory = cat,
                  activeSubTool = sub,
                  uiState = uiState,
                  vm = vm,
                  onPickImage = ::launchImagePicker,
                  onPickVideo = ::launchVideoPicker,
                  onPickLocalAudio = { eff ->
                    pendingVoiceEffect = eff
                    audioPicker.launch(arrayOf("audio/*"))
                  },
                  onRequestMicAndRecord = ::handleMicClick,
                  modifier = Modifier
                    .weight(0.53f)
                    .fillMaxHeight(),
                )
              }
            }
          } else {
            Column(modifier = Modifier.fillMaxSize()) {
              val isTimelineOpen = drawerOpen && uiState.activeCategory == BottomMenuCategory.TIMELINE
              if (drawerOpen) {
                val maxStageH = if (isTimelineOpen) boxH * 0.25f else boxH * 0.36f
                val pad = 4.dp
                val availW = (boxW - pad).coerceAtLeast(120.dp)
                val availH = (maxStageH - pad).coerceAtLeast(80.dp)
                val ratio = uiState.project.aspectRatio.ratio.coerceAtLeast(0.2f)
                val idealHForW = availW / ratio
                val stageContainerH = (if (idealHForW <= availH) idealHForW else availH) + pad

                StageViewport(
                  uiState = uiState,
                  vm = vm,
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(stageContainerH),
                )
              } else {
                StageViewport(
                  uiState = uiState,
                  vm = vm,
                  modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                )
              }

              // Docked below preview stage canvas so it NEVER overlaps the video preview frame
              StudioStageQuickDock(
                uiState = uiState,
                vm = vm,
                compact = drawerOpen,
              )

              AnimatedVisibility(
                visible = drawerOpen,
                enter = expandVertically(),
                exit = shrinkVertically(),
                modifier = if (drawerOpen) Modifier.fillMaxWidth().weight(1f) else Modifier.fillMaxWidth(),
              ) {
                val cat = uiState.activeCategory
                val sub = uiState.activeSubTool
                if (cat != null && sub != null) {
                  StudioExpandableDrawer(
                    activeCategory = cat,
                    activeSubTool = sub,
                    uiState = uiState,
                    vm = vm,
                    onPickImage = ::launchImagePicker,
                    onPickVideo = ::launchVideoPicker,
                    onPickLocalAudio = { eff ->
                      pendingVoiceEffect = eff
                      audioPicker.launch(arrayOf("audio/*"))
                    },
                    onRequestMicAndRecord = ::handleMicClick,
                    modifier = Modifier.fillMaxSize(),
                  )
                }
              }
            }
          }
      }

      // 2. Classic 5-Tab Bottom Bar with Three-Dot Menu (Create, Import, Edit/Export, Home, Undo, Redo, Fullscreen)
      if (!uiState.isFullscreenPreview) {
        StudioBottomNavBar(
          uiState = uiState,
          licenseLabel = licenseStatus.planLabel,
          onCategoryClick = vm::selectMenuCategory,
          onOpenCreate = vm::openCreateKindDialog,
          onOpenRigEditor = { vm.openCustomRigEditor(null) },
          onOpenVehicleCreator = { vm.openCustomVehicleCreator(null) },
          onImportPack = ::launchImportCustomPack,
          onOpenEditMode = vm::openEditMode,
          onOpenHome = vm::openHomeScreen,
          onOpenLicenseInfo = onOpenLicenseInfo,
          onSelectAspectRatio = vm::updateAspectRatio,
          onUndo = vm::undo,
          onRedo = vm::redo,
          onTogglePlay = vm::togglePlayPause,
          onToggleFullscreen = vm::toggleFullscreenPreview,
          onOpenExport = vm::openExportSheet,
        )
      }
      }
      }

      // Floating status banner for save / delete / export / import feedback
      AnimatedVisibility(
        visible = uiState.statusBannerMessage != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier
          .align(Alignment.TopCenter)
          .padding(innerPadding)
          .padding(top = 10.dp, start = 16.dp, end = 16.dp),
      ) {
        uiState.statusBannerMessage?.let { msg ->
          Surface(
            shape = RoundedCornerShape(99.dp),
            color = StudioSurfaceElevated,
            shadowElevation = 6.dp,
            modifier = Modifier
              .border(1.dp, CyanElectric.copy(alpha = 0.7f), RoundedCornerShape(99.dp))
              .clickable { vm.clearStatusBanner() }
              .testTag("status_banner"),
          ) {
            Text(
              text = msg,
              color = TextPrimary,
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
            )
          }
        }
      }
    }
  }

  if (uiState.showEditModeDialog) {
    CustomEditModeDialog(
      uiState = uiState,
      onEditCharacter = { tpl ->
        if (tpl.customRig != null) vm.openCustomRigEditor(tpl) else vm.openCustomCharacterCreator(tpl, tpl.categoryKind)
      },
      onExportCharacter = ::launchExportCharacterPack,
      onDuplicateCharacter = vm::duplicateCustomCharacter,
      onDeleteCharacter = vm::deleteCustomCharacter,
      onEditScene = { sc -> vm.openCustomSceneCreator(sc) },
      onExportScene = ::launchExportScenePack,
      onDuplicateScene = vm::duplicateCustomScene,
      onDeleteScene = vm::deleteCustomScene,
      onDismiss = vm::closeEditMode,
    )
  }

  if (uiState.showCreateKindDialog) {
    CreateKindDialog(
      onPickKind = { kind ->
        if (kind == CustomCreatorKind.SCENE) {
          vm.openCustomSceneCreator(null)
        } else {
          vm.openCustomCharacterCreator(template = null, kind = kind)
        }
      },
      onPickVehicle = { vm.openCustomVehicleCreator(null) },
      onDismiss = vm::closeCreateKindDialog,
    )
  }

  if (uiState.showProjectsSheet) {
    MyProjectsSheet(
      uiState = uiState,
      vm = vm,
      onDismiss = vm::closeProjectsSheet,
    )
  }

  if (uiState.showExportSheet) {
    ExportMp4Sheet(
      uiState = uiState,
      vm = vm,
      onShareExportedMp4 = ::shareOrOpenExportedVideo,
      onDismiss = vm::closeExportSheet,
    )
  }

  uiState.spriteEditorElementId?.let { editId ->
    val targetEl = uiState.project.elements.firstOrNull { it.id == editId }
    if (targetEl != null) {
      SpriteSheetEditorSheet(
        element = targetEl,
        onSaveCrops = { crops ->
          vm.updateCharacterSpriteCrops(targetEl.id, crops)
          vm.closeSpriteSheetEditor()
        },
        onDismiss = vm::closeSpriteSheetEditor,
      )
    }
  }
}

@Composable
private fun StageViewport(
  uiState: StudioUiState,
  vm: StudioViewModel,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var lastEvaluatedStates by remember { mutableStateOf<List<EvaluatedElementState>>(emptyList()) }
  var lastEvaluatedCamera by remember { mutableStateOf(EvaluatedCamera(0f, 0f, 1f, 0f, 0f, 0f)) }
  var stageSizePx by remember { mutableStateOf(Pair(1f, 1f)) }

  var previewZoom by remember { mutableFloatStateOf(1f) }
  var previewPan by remember { mutableStateOf(Offset.Zero) }

  val latestUiState by rememberUpdatedState(uiState)
  val latestStates by rememberUpdatedState(lastEvaluatedStates)
  val latestCamera by rememberUpdatedState(lastEvaluatedCamera)

  fun screenToStage(pos: Offset): Offset {
    val cx = stageSizePx.first * 0.5f
    val cy = stageSizePx.second * 0.5f
    val z = previewZoom.coerceAtLeast(0.4f)
    return Offset(
      x = cx + (pos.x - previewPan.x - cx) / z,
      y = cy + (pos.y - previewPan.y - cy) / z,
    )
  }

  val selectedEl = uiState.project.elements.firstOrNull { it.id == uiState.selectedElementId }
  val showStageSliders = !uiState.isPlaying && !uiState.isFullscreenPreview && selectedEl != null

  Box(
    modifier = modifier
      .background(StudioVoid)
      .padding(horizontal = 4.dp, vertical = 2.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      // Top Horizontal X-Position Slider (moves any selected object/character along X, or linked offset X)
      if (showStageSliders && selectedEl != null) {
        val defaultY = if (selectedEl.type == StageElementType.BACKGROUND) 0.5f else 0.68f
        val activeLink = TimelineAndCameraMath.evaluateLinkAtTime(selectedEl.linkKeyframes, uiState.playheadMs)
        val isLinked = activeLink?.parentId != null
        val tf = TimelineAndCameraMath.evaluateTransform(selectedEl.transformKeyframes, uiState.playheadMs, defaultY = defaultY)
        val xVal = if (isLinked) activeLink!!.offsetX.coerceIn(-0.85f, 0.85f) else tf.x.coerceIn(-0.65f, 1.65f)
        val xRange = if (isLinked) -0.85f..0.85f else -0.65f..1.65f
        Row(
          modifier = Modifier
            .fillMaxWidth(0.88f)
            .height(22.dp)
            .background(StudioSurfaceElevated.copy(alpha = 0.88f), RoundedCornerShape(99.dp))
            .border(0.8.dp, if (isLinked) AmberKeyframe else StudioBorder, RoundedCornerShape(99.dp))
            .padding(horizontal = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(if (isLinked) "ΔX" else "X", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (isLinked) AmberKeyframe else CyanElectric)
          Slider(
            value = xVal,
            onValueChange = {
              if (isLinked) vm.setSelectedLinkedOffset(offsetX = it)
              else vm.setSelectedStagePosition(xNorm = it)
            },
            valueRange = xRange,
            colors = SliderDefaults.colors(
              thumbColor = if (isLinked) AmberKeyframe else CyanElectric,
              activeTrackColor = if (isLinked) AmberKeyframe else CyanElectric,
              inactiveTrackColor = StudioBorder,
            ),
            modifier = Modifier
              .weight(1f)
              .height(20.dp)
              .testTag("stage_pos_x_slider"),
          )
        }
        Spacer(Modifier.height(2.dp))
      }

      Row(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier
              .aspectRatio(uiState.project.aspectRatio.ratio, matchHeightConstraintsFirst = true)
              .clip(RoundedCornerShape(10.dp))
              .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
              .testTag("stage_canvas")
        .pointerInput(vm) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val downPos = down.position
            var wasMultiTouch = false
            var dragStarted = false
            var activeDragTarget: StageHitTarget? = null
            var lastPos = downPos
            var activePinchScale: Float? = null
            var activePinchRot: Float? = null
            var pinchRotAccum = 0f

            while (true) {
              val event = awaitPointerEvent()
              val pressed = event.changes.filter { it.pressed }
              if (pressed.isEmpty()) break

              if (pressed.size >= 2) {
                wasMultiTouch = true
                val zoomChange = event.calculateZoom()
                val panChange = event.calculatePan()
                val rotChange = event.calculateRotation()
                val selectedId = latestUiState.selectedElementId
                val selectedState = if (selectedId != null) {
                  latestStates.firstOrNull { it.element.id == selectedId }
                } else null
                if (selectedId != null && selectedState != null) {
                  val w = stageSizePx.first.coerceAtLeast(1f)
                  val h = stageSizePx.second.coerceAtLeast(1f)
                  val totalZoom = (previewZoom * latestCamera.zoom).coerceAtLeast(0.4f)
                  if (zoomChange != 1f) {
                    val baseScale = activePinchScale ?: selectedState.worldScale
                    val nextScale = (baseScale * zoomChange).coerceIn(0.05f, 12.0f)
                    activePinchScale = nextScale
                    vm.updateSelectedTransform(scale = nextScale, recordUndo = false)
                  }
                  if (rotChange != 0f) {
                    pinchRotAccum += rotChange
                    if (activePinchRot != null || kotlin.math.abs(pinchRotAccum) > 6f) {
                      val baseRot = activePinchRot ?: selectedState.worldRotationDeg
                      var nextRot = baseRot + rotChange
                      while (nextRot > 180f) nextRot -= 360f
                      while (nextRot < -180f) nextRot += 360f
                      activePinchRot = nextRot
                      vm.updateSelectedTransform(rotationDeg = nextRot, recordUndo = false)
                    }
                  }
                  if (panChange != Offset.Zero) {
                    val dxStage = panChange.x / totalZoom
                    val dyStage = panChange.y / totalZoom
                    val parentId = selectedState.activeLink?.parentId
                    val parentState = if (parentId != null) latestStates.firstOrNull { it.element.id == parentId } else null
                    if (parentState != null) {
                      vm.moveLinkedElementOffsetByStageDelta(dxStage, dyStage, parentState, h)
                    } else {
                      vm.moveSelectedElementByNormDelta(dxStage / w, dyStage / h, recordUndo = false)
                      vm.updateProximityLinkCandidate(latestStates, h)
                    }
                  }
                } else {
                  previewZoom = (previewZoom * zoomChange).coerceIn(0.6f, 3.0f)
                  previewPan = Offset(
                    x = (previewPan.x + panChange.x).coerceIn(-650f, 650f),
                    y = (previewPan.y + panChange.y).coerceIn(-500f, 500f),
                  )
                }
                event.changes.forEach { it.consume() }
              } else if (!wasMultiTouch) {
                val change = pressed.first()
                val curPos = change.position
                val delta = curPos - lastPos
                lastPos = curPos

                if (!dragStarted && hypot(curPos.x - downPos.x, curPos.y - downPos.y) > 8f) {
                  dragStarted = true
                  val stageStart = screenToStage(downPos)
                  val hit = StudioStageRenderer.hitTestStage(
                    touchX = stageStart.x,
                    touchY = stageStart.y,
                    widthPx = stageSizePx.first,
                    heightPx = stageSizePx.second,
                    states = latestStates,
                    camera = latestCamera,
                    selectedElementId = latestUiState.selectedElementId,
                    ikEnabled = latestUiState.ikEditMode,
                  )
                  activeDragTarget = hit
                  when (hit) {
                    is StageHitTarget.BoneHandle -> {
                      vm.selectElement(hit.elementId)
                      vm.selectBone(hit.boneId)
                    }
                    is StageHitTarget.ElementBody -> {
                      vm.selectElement(hit.elementId)
                      vm.selectBone(null)
                    }
                    null -> Unit
                  }
                }

                if (dragStarted) {
                  change.consume()
                  val w = stageSizePx.first.coerceAtLeast(1f)
                  val h = stageSizePx.second.coerceAtLeast(1f)
                  val totalZoom = (previewZoom * latestCamera.zoom).coerceAtLeast(0.4f)
                  val dxStage = delta.x / totalZoom
                  val dyStage = delta.y / totalZoom

                  when (val target = activeDragTarget) {
                    is StageHitTarget.BoneHandle -> {
                      val state = latestStates.firstOrNull { it.element.id == target.elementId }
                      val pose = state?.basePose
                      val rig = state?.evaluatedRig
                      if (pose != null && rig != null) {
                        vm.dragCharacterBoneIK(
                          elementId = target.elementId,
                          boneId = target.boneId,
                          dxPx = dxStage,
                          dyPx = dyStage,
                          charHeightPx = h * 0.46f * state.worldScale * state.element.rigStyle.heightFactor,
                          currentPose = pose,
                          rigWorld = rig,
                        )
                      }
                    }
                    is StageHitTarget.ElementBody -> {
                      val draggedState = latestStates.firstOrNull { it.element.id == target.elementId }
                      val parentId = draggedState?.activeLink?.parentId
                      val parentState = if (parentId != null) latestStates.firstOrNull { it.element.id == parentId } else null
                      if (parentState != null) {
                        vm.moveLinkedElementOffsetByStageDelta(dxStage, dyStage, parentState, h)
                      } else {
                        vm.moveSelectedElementByNormDelta(dxStage / w, dyStage / h, recordUndo = false)
                        vm.updateProximityLinkCandidate(latestStates, h)
                      }
                    }
                    null -> {
                      val selectedId = latestUiState.selectedElementId
                      val selectedState = if (selectedId != null) {
                        latestStates.firstOrNull { it.element.id == selectedId }
                      } else null
                      if (selectedId != null && selectedState != null) {
                        val parentId = selectedState.activeLink?.parentId
                        val parentState = if (parentId != null) latestStates.firstOrNull { it.element.id == parentId } else null
                        if (parentState != null) {
                          vm.moveLinkedElementOffsetByStageDelta(dxStage, dyStage, parentState, h)
                        } else {
                          vm.moveSelectedElementByNormDelta(dxStage / w, dyStage / h, recordUndo = false)
                          vm.updateProximityLinkCandidate(latestStates, h)
                        }
                      } else if (previewZoom > 1.04f) {
                        previewPan = Offset(
                          x = (previewPan.x + delta.x).coerceIn(-650f, 650f),
                          y = (previewPan.y + delta.y).coerceIn(-500f, 500f),
                        )
                      }
                    }
                  }
                }
              }
            }

            if (!wasMultiTouch && !dragStarted) {
              val stageTap = screenToStage(downPos)
              val hit = StudioStageRenderer.hitTestStage(
                touchX = stageTap.x,
                touchY = stageTap.y,
                widthPx = stageSizePx.first,
                heightPx = stageSizePx.second,
                states = latestStates,
                camera = latestCamera,
                selectedElementId = latestUiState.selectedElementId,
                ikEnabled = latestUiState.ikEditMode,
              )
              when (hit) {
                is StageHitTarget.BoneHandle -> {
                  vm.selectElement(hit.elementId)
                  vm.selectBone(hit.boneId)
                }
                is StageHitTarget.ElementBody -> vm.selectElement(hit.elementId)
                null -> {
                  if (latestUiState.selectedBone != null) vm.selectBone(null)
                  else vm.deselectAll()
                }
              }
            }
          }
        },
    ) {
      Canvas(
        modifier = Modifier
          .fillMaxSize()
          .graphicsLayer {
            scaleX = previewZoom
            scaleY = previewZoom
            translationX = previewPan.x
            translationY = previewPan.y
          },
      ) {
        stageSizePx = size.width to size.height
        drawIntoCanvas { canvas ->
          val (states, cam) = StudioStageRenderer.renderStageToCanvas(
            context = context,
            canvas = canvas.nativeCanvas,
            widthPx = size.width,
            heightPx = size.height,
            project = uiState.project,
            timeMs = uiState.playheadMs,
            selectedElementId = uiState.selectedElementId,
            selectedBone = uiState.selectedBone,
            showEditorOverlays = !uiState.isPlaying && !uiState.isFullscreenPreview,
            ikEditMode = uiState.ikEditMode,
            proximityCandidate = uiState.proximityLinkCandidate,
            speechSampler = { charId, tMs ->
              VoiceToAnimationEngine.sampleLipSync(uiState.project.audioTracks, charId, tMs)
            },
          )
          lastEvaluatedStates = states
          lastEvaluatedCamera = cam
        }
      }

        if (previewZoom != 1f || previewPan != Offset.Zero) {
          Surface(
            color = StudioSurfaceHighest.copy(alpha = 0.92f),
            shape = RoundedCornerShape(99.dp),
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(6.dp)
              .clip(RoundedCornerShape(99.dp))
              .clickable {
                previewZoom = 1f
                previewPan = Offset.Zero
              },
          ) {
            Text(
              text = "${"%.1f".format(previewZoom)}x Reset",
              style = MaterialTheme.typography.labelSmall,
              color = CyanElectric,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }
        }

        // Right-Side Vertical Y-Position Slider (moves any selected object/character/BG up/down along Y, or linked offset Y)
        if (showStageSliders && selectedEl != null) {
          val isBg = selectedEl.type == StageElementType.BACKGROUND
          val activeLink = TimelineAndCameraMath.evaluateLinkAtTime(selectedEl.linkKeyframes, uiState.playheadMs)
          val isLinked = activeLink?.parentId != null
          val defaultY = if (isBg) 0.5f else 0.68f
          val minY = if (isLinked) -0.85f else if (isBg) -0.5f else -0.15f
          val maxY = if (isLinked) 0.85f else if (isBg) 1.5f else 1.25f
          val tf = TimelineAndCameraMath.evaluateTransform(selectedEl.transformKeyframes, uiState.playheadMs, defaultY = defaultY)
          val yVal = if (isLinked) activeLink!!.offsetY.coerceIn(minY, maxY) else tf.y.coerceIn(minY, maxY)
          VerticalStageYSlider(
            value = yVal,
            minY = minY,
            maxY = maxY,
            onValueChange = {
              if (isLinked) vm.setSelectedLinkedOffset(offsetY = it)
              else vm.setSelectedStagePosition(yNorm = it)
            },
            modifier = Modifier
              .padding(start = 4.dp)
              .width(24.dp)
              .fillMaxHeight(0.90f)
              .testTag("stage_pos_y_slider"),
          )
        }
      }
    }

    if (!uiState.isFullscreenPreview && uiState.selectedElementId != null) {
      var showStageNudge by remember { mutableStateOf(false) }
      var nudgeStepIdx by remember { mutableStateOf(1) } // 0=Fine(0.008), 1=Norm(0.025), 2=Big(0.06)
      val nudgeStep = when (nudgeStepIdx) { 0 -> 0.008f; 2 -> 0.06f; else -> 0.025f }
      val nudgeStepLabel = when (nudgeStepIdx) { 0 -> "Fine"; 2 -> "Big"; else -> "Norm" }

      Column(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(start = 8.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        if (showStageNudge) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = StudioSurfaceElevated.copy(alpha = 0.94f),
            modifier = Modifier
              .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
              .testTag("stage_nudge_pad"),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 4.dp),
              ) {
                Text(
                  text = if (uiState.autoKeyframe) "AUTO KEY" else "MANUAL",
                  color = if (uiState.autoKeyframe) AmberKeyframe else TextSecondary,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                )
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = StudioSurfaceHighest,
                  modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { nudgeStepIdx = (nudgeStepIdx + 1) % 3 },
                ) {
                  Text(nudgeStepLabel, color = CyanElectric, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
              }
              IconButton(
                onClick = { vm.moveSelectedElementByNormDelta(0f, -nudgeStep, recordUndo = true) },
                modifier = Modifier.testTag("stage_nudge_up"),
              ) {
                Icon(Icons.Default.ArrowUpward, contentDescription = "Nudge up", tint = CyanElectric, modifier = Modifier.size(18.dp))
              }
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                  onClick = { vm.moveSelectedElementByNormDelta(-nudgeStep, 0f, recordUndo = true) },
                  modifier = Modifier.testTag("stage_nudge_left"),
                ) {
                  Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Nudge left", tint = CyanElectric, modifier = Modifier.size(18.dp))
                }
                IconButton(
                  onClick = { vm.moveSelectedElementByNormDelta(0f, nudgeStep, recordUndo = true) },
                  modifier = Modifier.testTag("stage_nudge_down"),
                ) {
                  Icon(Icons.Default.ArrowDownward, contentDescription = "Nudge down", tint = CyanElectric, modifier = Modifier.size(18.dp))
                }
                IconButton(
                  onClick = { vm.moveSelectedElementByNormDelta(nudgeStep, 0f, recordUndo = true) },
                  modifier = Modifier.testTag("stage_nudge_right"),
                ) {
                  Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Nudge right", tint = CyanElectric, modifier = Modifier.size(18.dp))
                }
              }
            }
          }
        }
        Surface(
          shape = RoundedCornerShape(99.dp),
          color = if (showStageNudge) CyanElectric.copy(alpha = 0.28f) else StudioSurfaceElevated.copy(alpha = 0.88f),
          modifier = Modifier
            .border(1.dp, if (showStageNudge) CyanElectric else StudioBorder, RoundedCornerShape(99.dp))
            .clip(RoundedCornerShape(99.dp))
            .testTag("btn_toggle_stage_nudge")
            .clickable { showStageNudge = !showStageNudge },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(Icons.Default.OpenWith, contentDescription = "Toggle 4-way nudge", tint = CyanElectric, modifier = Modifier.size(15.dp))
            Text(if (showStageNudge) "Hide" else "Move", fontSize = 10.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
          }
        }
      }
    }

    if (uiState.isFullscreenPreview) {
      Row(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(99.dp),
          color = StudioSurfaceElevated.copy(alpha = 0.9f),
          modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .clickable { vm.togglePlayPause() },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              if (uiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
              contentDescription = "Play or Pause",
              tint = EmeraldAudio,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(if (uiState.isPlaying) "Pause" else "Play", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
          }
        }
        Surface(
          shape = RoundedCornerShape(99.dp),
          color = StudioSurfaceElevated.copy(alpha = 0.9f),
          modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .testTag("btn_exit_fullscreen")
            .clickable { vm.toggleFullscreenPreview() },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Default.FullscreenExit, contentDescription = "Exit Fullscreen", tint = CyanElectric, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Exit", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
          }
        }
      }
    }
  }
}

@Composable
private fun VerticalStageYSlider(
  value: Float,
  minY: Float = -0.15f,
  maxY: Float = 1.25f,
  onValueChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val latestOnChange by rememberUpdatedState(onValueChange)
  val latestMinY by rememberUpdatedState(minY)
  val latestMaxY by rememberUpdatedState(maxY)
  Column(
    modifier = modifier
      .background(StudioSurfaceElevated.copy(alpha = 0.90f), RoundedCornerShape(99.dp))
      .border(0.8.dp, StudioBorder, RoundedCornerShape(99.dp))
      .padding(vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text("Y", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = CoralAccent)
    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .pointerInput(Unit) {
          detectTapGestures { offset ->
            val frac = (offset.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
            val span = (latestMaxY - latestMinY).coerceAtLeast(0.01f)
            latestOnChange((latestMinY + frac * span).coerceIn(latestMinY, latestMaxY))
          }
        }
        .pointerInput(Unit) {
          detectDragGestures { change, _ ->
            change.consume()
            val frac = (change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
            val span = (latestMaxY - latestMinY).coerceAtLeast(0.01f)
            latestOnChange((latestMinY + frac * span).coerceIn(latestMinY, latestMaxY))
          }
        },
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width * 0.5f
        val pad = 7f
        val trackTop = pad
        val trackBot = (size.height - pad).coerceAtLeast(trackTop + 1f)
        val span = (maxY - minY).coerceAtLeast(0.01f)
        val frac = ((value - minY) / span).coerceIn(0f, 1f)
        val thumbY = trackTop + frac * (trackBot - trackTop)

        drawLine(
          color = StudioBorder,
          start = Offset(cx, trackTop),
          end = Offset(cx, trackBot),
          strokeWidth = 4f,
        )
        drawLine(
          color = CoralAccent,
          start = Offset(cx, trackTop),
          end = Offset(cx, thumbY),
          strokeWidth = 4f,
        )
        drawCircle(
          color = CoralAccent,
          radius = 7.5f,
          center = Offset(cx, thumbY),
        )
        drawCircle(
          color = StudioVoid,
          radius = 3f,
          center = Offset(cx, thumbY),
        )
      }
    }
  }
}

@Composable
private fun StudioStageQuickDock(
  uiState: StudioUiState,
  vm: StudioViewModel,
  compact: Boolean = false,
) {
  val selectedEl = uiState.project.elements.firstOrNull { it.id == uiState.selectedElementId }
  if (uiState.isPlaying || uiState.isFullscreenPreview || selectedEl == null) return

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(StudioSurface.copy(alpha = 0.95f))
      .border(0.5.dp, StudioBorder)
      .padding(horizontal = 4.dp, vertical = if (compact) 2.dp else 3.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    uiState.proximityLinkCandidate?.let { cand ->
      Surface(
        shape = RoundedCornerShape(99.dp),
        color = AmberKeyframe,
        modifier = Modifier
          .border(1.dp, StudioVoid, RoundedCornerShape(99.dp))
          .clip(RoundedCornerShape(99.dp))
          .testTag("btn_snap_link")
          .clickable { vm.snapSelectedToProximityBone() },
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(Icons.Default.Link, contentDescription = "Snap link", tint = StudioVoid, modifier = Modifier.size(12.dp))
          Text(
            text = "Snap Link -> ${cand.parentName} (${cand.attachBone.label})",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = StudioVoid,
          )
        }
      }
    }

    // Bottom Bone Rotation + Left/Right Step + Per-Bone Z-Order Bar shown whenever a character bone is selected in IK mode
    val selectedBone = uiState.selectedBone
    if (selectedEl.type == StageElementType.CHARACTER && uiState.ikEditMode && selectedBone != null) {
      val currentAngle = TimelineAndCameraMath.evaluateCharacterBoneAngle(selectedEl, uiState.playheadMs, selectedBone)
        .coerceIn(-180f, 180f)
      val boneZ = selectedEl.boneZOffsets[selectedBone] ?: 0
      val boneX = selectedEl.boneXOffsets[selectedBone] ?: 0f
      val boneXPct = kotlin.math.round(boneX * 100f).toInt()
      val boneY = selectedEl.boneYOffsets[selectedBone] ?: 0f
      val boneYPct = kotlin.math.round(boneY * 100f).toInt()
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(StudioSurfaceHighest, RoundedCornerShape(8.dp))
          .border(0.8.dp, VioletRig.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
          .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(Icons.Default.RotateRight, contentDescription = "Rotate bone", tint = VioletRig, modifier = Modifier.size(14.dp))
          Text(
            text = "${selectedBone.label}: ${currentAngle.toInt()}°",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = VioletRig,
          )
          Slider(
            value = currentAngle,
            onValueChange = { vm.setSelectedBoneRotationDeg(it) },
            valueRange = -180f..180f,
            colors = SliderDefaults.colors(
              thumbColor = VioletRig,
              activeTrackColor = VioletRig,
              inactiveTrackColor = StudioBorder,
            ),
            modifier = Modifier
              .weight(1f)
              .height(22.dp)
              .testTag("bone_rotate_slider"),
          )
          Surface(
            shape = RoundedCornerShape(99.dp),
            color = StudioSurfaceElevated,
            modifier = Modifier
              .border(0.8.dp, VioletRig.copy(alpha = 0.5f), RoundedCornerShape(99.dp))
              .clip(RoundedCornerShape(99.dp))
              .clickable { vm.setSelectedBoneRotationDeg(0f) },
          ) {
            Text("0°", fontSize = 9.sp, color = TextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(99.dp),
            color = StudioSurfaceElevated,
            modifier = Modifier
              .border(0.8.dp, VioletRig.copy(alpha = 0.6f), RoundedCornerShape(99.dp))
              .clip(RoundedCornerShape(99.dp))
              .testTag("btn_bone_left")
              .clickable { vm.nudgeSelectedBonePositionX(moveRight = false) },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(1.dp),
            ) {
              Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Shift bone left",
                tint = VioletRig,
                modifier = Modifier.size(13.dp),
              )
              Text("L", fontSize = 9.sp, color = VioletRig, fontWeight = FontWeight.Bold)
            }
          }
          Surface(
            shape = RoundedCornerShape(99.dp),
            color = if (boneXPct != 0) VioletRig.copy(alpha = 0.18f) else StudioSurfaceElevated,
            modifier = Modifier
              .border(0.8.dp, VioletRig.copy(alpha = 0.5f), RoundedCornerShape(99.dp))
              .clip(RoundedCornerShape(99.dp))
              .testTag("btn_bone_x_reset")
              .clickable { vm.resetSelectedBonePositionX() },
          ) {
            Text(
              text = "X:${if (boneXPct > 0) "+$boneXPct" else "$boneXPct"}",
              fontSize = 9.sp,
              color = VioletRig,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
            )
          }
          Surface(
            shape = RoundedCornerShape(99.dp),
            color = StudioSurfaceElevated,
            modifier = Modifier
              .border(0.8.dp, VioletRig.copy(alpha = 0.6f), RoundedCornerShape(99.dp))
              .clip(RoundedCornerShape(99.dp))
              .testTag("btn_bone_right")
              .clickable { vm.nudgeSelectedBonePositionX(moveRight = true) },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(1.dp),
            ) {
              Text("R", fontSize = 9.sp, color = VioletRig, fontWeight = FontWeight.Bold)
              Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Shift bone right",
                tint = VioletRig,
                modifier = Modifier.size(13.dp),
              )
            }
          }
          Surface(
            shape = RoundedCornerShape(99.dp),
            color = StudioSurfaceElevated,
            modifier = Modifier
              .border(0.8.dp, VioletRig.copy(alpha = 0.6f), RoundedCornerShape(99.dp))
              .clip(RoundedCornerShape(99.dp))
              .testTag("btn_bone_up")
              .clickable { vm.nudgeSelectedBonePositionY(moveDown = false) },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(1.dp),
            ) {
              Icon(
                Icons.Default.KeyboardArrowUp,
                contentDescription = "Shift bone up",
                tint = VioletRig,
                modifier = Modifier.size(13.dp),
              )
              Text("U", fontSize = 9.sp, color = VioletRig, fontWeight = FontWeight.Bold)
            }
          }
          Surface(
            shape = RoundedCornerShape(99.dp),
            color = if (boneYPct != 0) VioletRig.copy(alpha = 0.18f) else StudioSurfaceElevated,
            modifier = Modifier
              .border(0.8.dp, VioletRig.copy(alpha = 0.5f), RoundedCornerShape(99.dp))
              .clip(RoundedCornerShape(99.dp))
              .testTag("btn_bone_y_reset")
              .clickable { vm.resetSelectedBonePositionY() },
          ) {
            Text(
              text = "Y:${if (boneYPct > 0) "+$boneYPct" else "$boneYPct"}",
              fontSize = 9.sp,
              color = VioletRig,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
            )
          }
          Surface(
            shape = RoundedCornerShape(99.dp),
            color = StudioSurfaceElevated,
            modifier = Modifier
              .border(0.8.dp, VioletRig.copy(alpha = 0.6f), RoundedCornerShape(99.dp))
              .clip(RoundedCornerShape(99.dp))
              .testTag("btn_bone_down")
              .clickable { vm.nudgeSelectedBonePositionY(moveDown = true) },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(1.dp),
            ) {
              Text("D", fontSize = 9.sp, color = VioletRig, fontWeight = FontWeight.Bold)
              Icon(
                Icons.Default.KeyboardArrowDown,
                contentDescription = "Shift bone down",
                tint = VioletRig,
                modifier = Modifier.size(13.dp),
              )
            }
          }
          Spacer(Modifier.weight(1f))
          Surface(
            shape = RoundedCornerShape(99.dp),
            color = StudioSurfaceElevated,
            modifier = Modifier
              .border(0.8.dp, CyanElectric.copy(alpha = 0.5f), RoundedCornerShape(99.dp))
              .clip(RoundedCornerShape(99.dp))
              .testTag("btn_bone_z_down")
              .clickable { vm.changeSelectedBoneZOrder(-1) },
          ) {
            Text("Z-", fontSize = 9.sp, color = CyanElectric, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
          }
          Surface(
            shape = RoundedCornerShape(99.dp),
            color = if (boneZ != 0) CyanElectric.copy(alpha = 0.16f) else StudioSurfaceElevated,
            modifier = Modifier
              .border(0.8.dp, CyanElectric.copy(alpha = 0.5f), RoundedCornerShape(99.dp))
              .clip(RoundedCornerShape(99.dp))
              .testTag("btn_bone_z_reset")
              .clickable { vm.resetSelectedBoneZOrder() },
          ) {
            Text(
              text = "Z:${if (boneZ > 0) "+$boneZ" else "$boneZ"}",
              fontSize = 9.sp,
              color = CyanElectric,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
            )
          }
          Surface(
            shape = RoundedCornerShape(99.dp),
            color = StudioSurfaceElevated,
            modifier = Modifier
              .border(0.8.dp, CyanElectric.copy(alpha = 0.5f), RoundedCornerShape(99.dp))
              .clip(RoundedCornerShape(99.dp))
              .testTag("btn_bone_z_up")
              .clickable { vm.changeSelectedBoneZOrder(1) },
          ) {
            Text("Z+", fontSize = 9.sp, color = CyanElectric, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
          }
        }
      }
    }

    Surface(
      shape = RoundedCornerShape(9.dp),
      color = StudioSurfaceElevated,
      modifier = Modifier
        .fillMaxWidth()
        .border(0.8.dp, StudioBorder, RoundedCornerShape(9.dp)),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(1.dp),
      ) {
        if (selectedEl.type == StageElementType.CHARACTER) {
          FloatingPillAction(
            icon = Icons.Default.AccessibilityNew,
            label = if (uiState.ikEditMode) "IK ON" else "IK",
            tint = if (uiState.ikEditMode) VioletRig else TextSecondary,
            tag = "pill_ik_mode",
            compact = compact,
            modifier = Modifier.weight(1f),
            onClick = vm::toggleIkEditMode,
          )
        }
        if (selectedEl.type == StageElementType.CHARACTER || selectedEl.type == StageElementType.PROP_VEHICLE) {
          val isFront = if (selectedEl.type == StageElementType.CHARACTER) selectedEl.rigStyle.isFrontView else selectedEl.isFrontView
          FloatingPillAction(
            icon = Icons.Default.SwapHoriz,
            label = if (isFront) "Front" else "3/4",
            tint = if (isFront) VioletRig else CyanElectric,
            tag = "pill_front_view",
            compact = compact,
            modifier = Modifier.weight(1f),
            onClick = { vm.setSelectedFrontView() },
          )
        }
        FloatingPillAction(
          icon = Icons.Default.RotateLeft,
          label = "-15°",
          tint = VioletRig,
          tag = "pill_rot_left",
          compact = compact,
          modifier = Modifier.weight(1f),
          onClick = { vm.rotateSelectedElementBy(-15f) },
        )
        FloatingPillAction(
          icon = Icons.Default.RotateRight,
          label = "+15°",
          tint = VioletRig,
          tag = "pill_rot_right",
          compact = compact,
          modifier = Modifier.weight(1f),
          onClick = { vm.rotateSelectedElementBy(15f) },
        )
        FloatingPillAction(
          icon = Icons.Default.Flip,
          label = "Flip",
          tint = CyanElectric,
          tag = "pill_flip",
          compact = compact,
          modifier = Modifier.weight(1f),
          onClick = vm::toggleFlipX,
        )
        FloatingPillAction(
          icon = Icons.Default.ArrowUpward,
          label = "Up",
          tint = TextPrimary,
          tag = "pill_layer_up",
          compact = compact,
          modifier = Modifier.weight(1f),
          onClick = { vm.changeZOrder(1) },
        )
        FloatingPillAction(
          icon = Icons.Default.ArrowDownward,
          label = "Down",
          tint = TextPrimary,
          tag = "pill_layer_down",
          compact = compact,
          modifier = Modifier.weight(1f),
          onClick = { vm.changeZOrder(-1) },
        )
        FloatingPillAction(
          icon = Icons.Default.Diamond,
          label = "Key",
          tint = AmberKeyframe,
          tag = "pill_keyframe",
          compact = compact,
          modifier = Modifier.weight(1f),
          onClick = vm::addTransformKeyframeAtPlayhead,
        )
        FloatingPillAction(
          icon = Icons.Default.Close,
          label = "Desel",
          tint = TextPrimary,
          tag = "pill_deselect",
          compact = compact,
          modifier = Modifier.weight(1f),
          onClick = vm::deselectAll,
        )
        FloatingPillAction(
          icon = Icons.Default.DeleteOutline,
          label = "Del",
          tint = RoseAlert,
          tag = "pill_delete",
          compact = compact,
          modifier = Modifier.weight(1f),
          onClick = vm::deleteSelectedElement,
        )
      }
    }
  }
}

@Composable
private fun FloatingPillAction(
  icon: ImageVector,
  label: String,
  tint: Color,
  tag: String,
  compact: Boolean = false,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
    modifier = modifier
      .height(if (compact) 36.dp else 42.dp)
      .clip(RoundedCornerShape(7.dp))
      .testTag(tag)
      .clickable { onClick() }
      .padding(horizontal = 1.dp, vertical = 2.dp),
  ) {
    Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(if (compact) 14.dp else 15.dp))
    Text(
      text = label,
      fontSize = if (compact) 8.sp else 8.5.sp,
      lineHeight = 10.sp,
      color = TextSecondary,
      maxLines = 1,
      softWrap = false,
    )
  }
}

@Composable
private fun CustomEditModeDialog(
  uiState: StudioUiState,
  onEditCharacter: (CustomCharacterTemplate) -> Unit,
  onExportCharacter: (CustomCharacterTemplate) -> Unit,
  onDuplicateCharacter: (String) -> Unit,
  onDeleteCharacter: (String) -> Unit,
  onEditScene: (CustomSceneTemplate) -> Unit,
  onExportScene: (CustomSceneTemplate) -> Unit,
  onDuplicateScene: (String) -> Unit,
  onDeleteScene: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = StudioSurfaceElevated,
    title = {
      Text(
        text = "Edit Mode — Custom Items",
        color = TextPrimary,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      val chars = uiState.customCharacters
      val scenes = uiState.customScenes
      if (chars.isEmpty() && scenes.isEmpty()) {
        Text(
          text = "No custom characters or scenes saved yet. Use Create or Import (.zip) from the ≡ menu.",
          color = TextSecondary,
          fontSize = 12.sp,
        )
      } else {
        Column(
          modifier = Modifier.verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (chars.isNotEmpty()) {
            Text("Custom Characters (${chars.size})", color = EmeraldAudio, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            chars.forEach { tpl ->
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = StudioSurfaceHighest,
                modifier = Modifier
                  .fillMaxWidth()
                  .border(1.dp, StudioBorder, RoundedCornerShape(10.dp)),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(tpl.name, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(tpl.categoryKind.label, color = TextSecondary, fontSize = 10.sp)
                  }
                  IconButton(onClick = { onEditCharacter(tpl) }, modifier = Modifier.testTag("edit_mode_edit_char_${tpl.id}")) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit ${tpl.name}", tint = CyanElectric, modifier = Modifier.size(18.dp))
                  }
                  IconButton(onClick = { onExportCharacter(tpl) }, modifier = Modifier.testTag("edit_mode_export_char_${tpl.id}")) {
                    Icon(Icons.Default.FileUpload, contentDescription = "Export ${tpl.name}", tint = EmeraldAudio, modifier = Modifier.size(18.dp))
                  }
                  IconButton(onClick = { onDuplicateCharacter(tpl.id) }, modifier = Modifier.testTag("edit_mode_copy_char_${tpl.id}")) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy ${tpl.name}", tint = TextPrimary, modifier = Modifier.size(18.dp))
                  }
                  IconButton(onClick = { onDeleteCharacter(tpl.id) }, modifier = Modifier.testTag("edit_mode_delete_char_${tpl.id}")) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete ${tpl.name}", tint = RoseAlert, modifier = Modifier.size(18.dp))
                  }
                }
              }
            }
          }

          if (scenes.isNotEmpty()) {
            Text("Custom Scenes (${scenes.size})", color = CyanElectric, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            scenes.forEach { scene ->
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = StudioSurfaceHighest,
                modifier = Modifier
                  .fillMaxWidth()
                  .border(1.dp, StudioBorder, RoundedCornerShape(10.dp)),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(scene.name, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Scene", color = TextSecondary, fontSize = 10.sp)
                  }
                  IconButton(onClick = { onEditScene(scene) }, modifier = Modifier.testTag("edit_mode_edit_scene_${scene.id}")) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit ${scene.name}", tint = CyanElectric, modifier = Modifier.size(18.dp))
                  }
                  IconButton(onClick = { onExportScene(scene) }, modifier = Modifier.testTag("edit_mode_export_scene_${scene.id}")) {
                    Icon(Icons.Default.FileUpload, contentDescription = "Export ${scene.name}", tint = EmeraldAudio, modifier = Modifier.size(18.dp))
                  }
                  IconButton(onClick = { onDuplicateScene(scene.id) }, modifier = Modifier.testTag("edit_mode_copy_scene_${scene.id}")) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy ${scene.name}", tint = TextPrimary, modifier = Modifier.size(18.dp))
                  }
                  IconButton(onClick = { onDeleteScene(scene.id) }, modifier = Modifier.testTag("edit_mode_delete_scene_${scene.id}")) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete ${scene.name}", tint = RoseAlert, modifier = Modifier.size(18.dp))
                  }
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("Close", color = CyanElectric, fontWeight = FontWeight.Bold)
      }
    },
  )
}

@Composable
private fun CreateKindDialog(
  onPickKind: (CustomCreatorKind) -> Unit,
  onPickVehicle: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = StudioSurfaceElevated,
    title = {
      Text(
        text = "Create Custom",
        color = TextPrimary,
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Select what you want to create and save into Custom:",
          color = TextSecondary,
          fontSize = 12.sp,
        )
        val entries = listOf(
          Triple(CustomCreatorKind.HUMAN, "Human Character", Icons.Default.Person),
          Triple(CustomCreatorKind.ANIMAL, "Animal Character", Icons.Default.Pets),
          Triple(CustomCreatorKind.BIRD, "Bird Character", Icons.Default.FlutterDash),
          Triple(CustomCreatorKind.SCENE, "Custom Scene", Icons.Default.Landscape),
        )
        entries.forEach { (kind, label, icon) ->
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = StudioSurfaceHighest,
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
              .clip(RoundedCornerShape(10.dp))
              .testTag("create_kind_${kind.name.lowercase()}")
              .clickable { onPickKind(kind) },
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(icon, contentDescription = null, tint = CyanElectric, modifier = Modifier.size(22.dp))
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(label, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(
                  text = if (kind == CustomCreatorKind.SCENE) "Photo background, tint, framing" else "PNG parts, bones, pivot & pose test",
                  color = TextSecondary,
                  fontSize = 10.sp,
                )
              }
            }
          }
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = StudioSurfaceHighest,
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .testTag("create_kind_vehicle")
            .clickable { onPickVehicle() },
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = AmberKeyframe, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text("Custom Vehicle", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
              Text(
                text = "Body PNG, selectable auto-rotating wheels & rotor",
                color = TextSecondary,
                fontSize = 10.sp,
              )
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel", color = TextSecondary)
      }
    },
  )
}

@Composable
private fun StudioBottomNavBar(
  uiState: StudioUiState,
  licenseLabel: String,
  onCategoryClick: (BottomMenuCategory) -> Unit,
  onOpenCreate: () -> Unit,
  onOpenRigEditor: () -> Unit,
  onOpenVehicleCreator: () -> Unit,
  onImportPack: () -> Unit,
  onOpenEditMode: () -> Unit,
  onOpenHome: () -> Unit,
  onOpenLicenseInfo: () -> Unit,
  onSelectAspectRatio: (AspectRatioPreset) -> Unit,
  onUndo: () -> Unit,
  onRedo: () -> Unit,
  onTogglePlay: () -> Unit,
  onToggleFullscreen: () -> Unit,
  onOpenExport: () -> Unit,
) {
  var showStudioMenu by remember { mutableStateOf(false) }
  var showRatioMenu by remember { mutableStateOf(false) }
  val customCount = uiState.customCharacters.size + uiState.customScenes.size

  Surface(
    color = StudioSurface,
    modifier = Modifier
      .fillMaxWidth()
      .border(0.5.dp, StudioBorder),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(50.dp)
        .padding(horizontal = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      // Three-Dot Studio Menu (Create, Import, Edit/Export, Home, Undo, Redo, Fullscreen)
      Box {
        IconButton(
          onClick = { showStudioMenu = true },
          modifier = Modifier.testTag("bottom_studio_menu"),
        ) {
          Icon(
            Icons.Default.MoreVert,
            contentDescription = "Create, import, edit and studio menu",
            tint = TextPrimary,
            modifier = Modifier.size(20.dp),
          )
        }
        DropdownMenu(
          expanded = showStudioMenu,
          onDismissRequest = { showStudioMenu = false },
          containerColor = StudioSurfaceElevated,
        ) {
          DropdownMenuItem(
            text = { Text("Create (Character / Scene / Vehicle)", fontSize = 12.sp, color = VioletRig, fontWeight = FontWeight.Bold) },
            leadingIcon = { Icon(Icons.Default.AddCircleOutline, contentDescription = null, tint = VioletRig, modifier = Modifier.size(18.dp)) },
            onClick = { showStudioMenu = false; onOpenCreate() },
            modifier = Modifier.testTag("menu_create_button"),
          )
          DropdownMenuItem(
            text = { Text("Custom Rig Editor (Full Body / Parts)", fontSize = 12.sp, color = AmberKeyframe, fontWeight = FontWeight.Bold) },
            leadingIcon = { Icon(Icons.Default.AccountTree, contentDescription = null, tint = AmberKeyframe, modifier = Modifier.size(18.dp)) },
            onClick = { showStudioMenu = false; onOpenRigEditor() },
            modifier = Modifier.testTag("menu_custom_rig_editor"),
          )
          DropdownMenuItem(
            text = { Text("Custom Vehicle Creator (Wheels & Rotor)", fontSize = 12.sp, color = CyanElectric, fontWeight = FontWeight.Bold) },
            leadingIcon = { Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = CyanElectric, modifier = Modifier.size(18.dp)) },
            onClick = { showStudioMenu = false; onOpenVehicleCreator() },
            modifier = Modifier.testTag("menu_custom_vehicle_creator"),
          )
          DropdownMenuItem(
            text = { Text("Import Custom Pack (.zip)", fontSize = 12.sp, color = EmeraldAudio, fontWeight = FontWeight.SemiBold) },
            leadingIcon = { Icon(Icons.Default.FileDownload, contentDescription = null, tint = EmeraldAudio, modifier = Modifier.size(18.dp)) },
            onClick = { showStudioMenu = false; onImportPack() },
            modifier = Modifier.testTag("menu_import_button"),
          )
          DropdownMenuItem(
            text = { Text(if (customCount > 0) "Edit / Export Custom ($customCount)" else "Edit / Export Custom", fontSize = 12.sp, color = CyanElectric, fontWeight = FontWeight.SemiBold) },
            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, tint = CyanElectric, modifier = Modifier.size(18.dp)) },
            onClick = { showStudioMenu = false; onOpenEditMode() },
            modifier = Modifier.testTag("menu_edit_mode_button"),
          )
          HorizontalDivider(color = StudioBorder)
          DropdownMenuItem(
            text = { Text("Home / Main Screen", fontSize = 12.sp, color = TextPrimary) },
            leadingIcon = { Icon(Icons.Default.Home, contentDescription = null, tint = CyanElectric, modifier = Modifier.size(16.dp)) },
            onClick = { showStudioMenu = false; onOpenHome() },
            modifier = Modifier.testTag("menu_home_screen"),
          )
          DropdownMenuItem(
            text = { Text(stringResource(R.string.action_undo), fontSize = 12.sp, color = if (uiState.canUndo) TextPrimary else TextSecondary) },
            leadingIcon = { Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, tint = if (uiState.canUndo) TextPrimary else TextSecondary, modifier = Modifier.size(16.dp)) },
            enabled = uiState.canUndo,
            onClick = { showStudioMenu = false; onUndo() },
            modifier = Modifier.testTag("btn_undo"),
          )
          DropdownMenuItem(
            text = { Text(stringResource(R.string.action_redo), fontSize = 12.sp, color = if (uiState.canRedo) TextPrimary else TextSecondary) },
            leadingIcon = { Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = null, tint = if (uiState.canRedo) TextPrimary else TextSecondary, modifier = Modifier.size(16.dp)) },
            enabled = uiState.canRedo,
            onClick = { showStudioMenu = false; onRedo() },
            modifier = Modifier.testTag("btn_redo"),
          )
          DropdownMenuItem(
            text = { Text("Fullscreen Preview", fontSize = 12.sp, color = TextPrimary) },
            leadingIcon = { Icon(Icons.Default.Fullscreen, contentDescription = null, tint = CyanElectric, modifier = Modifier.size(16.dp)) },
            onClick = { showStudioMenu = false; onToggleFullscreen() },
            modifier = Modifier.testTag("btn_fullscreen_toggle"),
          )
          HorizontalDivider(color = StudioBorder)
          DropdownMenuItem(
            text = { Text("License ($licenseLabel)", fontSize = 12.sp, color = EmeraldAudio, fontWeight = FontWeight.SemiBold) },
            leadingIcon = { Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = EmeraldAudio, modifier = Modifier.size(16.dp)) },
            onClick = { showStudioMenu = false; onOpenLicenseInfo() },
            modifier = Modifier.testTag("menu_license_info"),
          )
        }
      }

      // Compact Screen Ratio Picker
      Box {
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = StudioSurfaceHighest,
          modifier = Modifier
            .height(36.dp)
            .border(0.8.dp, CyanElectric.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
            .clip(RoundedCornerShape(6.dp))
            .testTag("bottom_ratio_picker")
            .clickable { showRatioMenu = true },
        ) {
          Box(
            modifier = Modifier.padding(horizontal = 5.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "${uiState.project.aspectRatio.widthUnit}:${uiState.project.aspectRatio.heightUnit}",
              fontSize = 9.sp,
              fontWeight = FontWeight.Bold,
              color = CyanElectric,
              maxLines = 1,
              softWrap = false,
            )
          }
        }
        DropdownMenu(
          expanded = showRatioMenu,
          onDismissRequest = { showRatioMenu = false },
          containerColor = StudioSurfaceElevated,
        ) {
          AspectRatioPreset.entries.forEach { preset ->
            val active = preset == uiState.project.aspectRatio
            DropdownMenuItem(
              text = {
                Text(
                  text = preset.label,
                  fontSize = 12.sp,
                  color = if (active) CyanElectric else TextPrimary,
                  fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                )
              },
              onClick = {
                showRatioMenu = false
                onSelectAspectRatio(preset)
              },
            )
          }
        }
      }

      // Classic 5 Workspace Tabs
      BottomMenuCategory.entries.forEach { category ->
        val selected = uiState.activeCategory == category
        val icon = when (category) {
          BottomMenuCategory.CREATE -> Icons.Default.AddCircleOutline
          BottomMenuCategory.ANIMATE -> Icons.AutoMirrored.Filled.DirectionsRun
          BottomMenuCategory.EDITOR_FX -> Icons.Default.AutoFixHigh
          BottomMenuCategory.VOICE -> Icons.Default.Mic
          BottomMenuCategory.TIMELINE -> Icons.Default.ViewTimeline
        }
        val shortLabel = when (category) {
          BottomMenuCategory.CREATE -> "Add"
          BottomMenuCategory.ANIMATE -> stringResource(R.string.tab_animate)
          BottomMenuCategory.EDITOR_FX -> "FX"
          BottomMenuCategory.VOICE -> stringResource(R.string.tab_voice)
          BottomMenuCategory.TIMELINE -> "Time"
        }
        val testKey = "nav_${category.name.lowercase()}"

        Column(
          modifier = Modifier
            .weight(1f)
            .height(44.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(if (selected) StudioSurfaceHighest else StudioSurface)
            .testTag(testKey)
            .clickable { onCategoryClick(category) }
            .padding(vertical = 3.dp, horizontal = 1.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = category.label,
            tint = if (selected) CyanElectric else TextSecondary,
            modifier = Modifier.size(17.dp),
          )
          Text(
            text = shortLabel,
            fontSize = 9.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) CyanElectric else TextSecondary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      // Play / Pause
      IconButton(
        onClick = onTogglePlay,
        modifier = Modifier.testTag("bottom_play_pause"),
      ) {
        Icon(
          if (uiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
          contentDescription = stringResource(if (uiState.isPlaying) R.string.action_pause else R.string.action_play),
          tint = EmeraldAudio,
          modifier = Modifier.size(21.dp),
        )
      }

      // Export MP4
      Surface(
        shape = RoundedCornerShape(7.dp),
        color = CoralAccent,
        modifier = Modifier
          .height(36.dp)
          .clip(RoundedCornerShape(7.dp))
          .testTag("bottom_export_button")
          .clickable { onOpenExport() },
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Default.Movie, contentDescription = "Export MP4", tint = StudioVoid, modifier = Modifier.size(13.dp))
          Spacer(Modifier.width(2.dp))
          Text(
            text = "Exp",
            fontSize = 9.sp,
            color = StudioVoid,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
          )
        }
      }
    }
  }
}

@Composable
private fun StudioHomeScreen(
  uiState: StudioUiState,
  vm: StudioViewModel,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var projectTitle by remember(uiState.projectSummaries.size) {
    mutableStateOf("Story ${uiState.projectSummaries.size + 1}")
  }

  Column(
    modifier = modifier
      .background(StudioVoid)
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 14.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // 1. Clean Studio Header with Settings button
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.ExtraBold,
          color = TextPrimary,
        )
        Text(
          text = "Offline 2D Cartoon & Voice Studio",
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
        )
      }
      Surface(
        shape = RoundedCornerShape(99.dp),
        color = StudioSurfaceElevated,
        modifier = Modifier
          .border(1.dp, StudioBorder, RoundedCornerShape(99.dp))
          .clip(RoundedCornerShape(99.dp))
          .testTag("home_settings_button")
          .clickable { onOpenSettings() },
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = "Settings",
            tint = CyanElectric,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "Settings",
            color = TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }

    // 2. Create New Project — Left-Right Scrollable Aspect Ratio Cards
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(StudioSurface)
        .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
        .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "Create New Project",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = TextPrimary,
      )

      OutlinedTextField(
        value = projectTitle,
        onValueChange = { projectTitle = it },
        label = { Text("Project Name") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("home_project_title_input"),
      )

      LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
      ) {
        items(AspectRatioPreset.entries, key = { it.name }) { preset ->
          val maxW = 58f
          val maxH = 44f
          val scale = minOf(maxW / preset.widthUnit.toFloat(), maxH / preset.heightUnit.toFloat())
          val boxW = (preset.widthUnit * scale).coerceAtLeast(16f).dp
          val boxH = (preset.heightUnit * scale).coerceAtLeast(16f).dp
          val subtitle = preset.label.substringAfter(" ").trim().ifBlank { preset.label }

          Surface(
            shape = RoundedCornerShape(14.dp),
            color = StudioSurfaceElevated,
            modifier = Modifier
              .width(114.dp)
              .border(1.dp, CyanElectric.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
              .clip(RoundedCornerShape(14.dp))
              .testTag("home_ratio_${preset.name.lowercase()}")
              .clickable {
                vm.createNewProjectWithRatio(
                  title = projectTitle.ifBlank { "Story ${uiState.projectSummaries.size + 1}" },
                  ratio = preset,
                  isVideoEditor = false,
                )
              },
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
              Box(
                modifier = Modifier.size(width = 62.dp, height = 46.dp),
                contentAlignment = Alignment.Center,
              ) {
                Box(
                  modifier = Modifier
                    .size(width = boxW, height = boxH)
                    .clip(RoundedCornerShape(5.dp))
                    .background(CyanElectric.copy(alpha = 0.22f))
                    .border(1.6.dp, CyanElectric, RoundedCornerShape(5.dp)),
                )
              }
              Text(
                text = "${preset.widthUnit}:${preset.heightUnit}",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
              )
              Text(
                text = subtitle,
                fontSize = 11.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Surface(
                shape = RoundedCornerShape(99.dp),
                color = CyanElectric.copy(alpha = 0.14f),
              ) {
                Text(
                  text = "+ Create",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = CyanElectric,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
              }
            }
          }
        }
      }

      Button(
        onClick = {
          vm.createNewProjectWithRatio(
            title = projectTitle.ifBlank { "Reel ${uiState.projectSummaries.size + 1}" },
            ratio = AspectRatioPreset.SHORTS_9_16,
            isVideoEditor = true,
          )
        },
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAudio, contentColor = StudioVoid),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("home_new_video_edit"),
      ) {
        Icon(Icons.Default.VideoFile, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("New Video / Photo Edit (9:16)", fontWeight = FontWeight.Bold)
      }
    }

    // 3. Saved Projects List (All projects deletable)
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(StudioSurface)
        .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
        .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = "Saved Projects (${uiState.projectSummaries.size})",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = TextPrimary,
      )

      if (uiState.projectSummaries.isEmpty()) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            Icons.Default.FolderOpen,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(28.dp),
          )
          Text(
            text = "No saved projects yet. Tap any ratio card above to start!",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
        }
      } else {
        uiState.projectSummaries.forEach { summary ->
          val isCurrent = summary.id == uiState.project.id
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(if (isCurrent) StudioSurfaceHighest else StudioSurfaceElevated)
              .border(1.dp, if (isCurrent) CyanElectric else StudioBorder, RoundedCornerShape(10.dp))
              .testTag("home_proj_${summary.id}")
              .clickable { vm.openProject(summary.id) }
              .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                Icons.Default.FolderOpen,
                contentDescription = "Open ${summary.title}",
                tint = if (isCurrent) CyanElectric else TextSecondary,
                modifier = Modifier.size(20.dp),
              )
              Spacer(Modifier.width(10.dp))
              Column {
                Text(
                  text = summary.title,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = TextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${summary.durationMs / 1000}s • ${summary.aspectRatio.label}" + if (isCurrent) " • Active" else "",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (isCurrent) CyanElectric else TextSecondary,
                )
              }
            }
            IconButton(
              onClick = { vm.deleteProjectById(summary.id) },
              modifier = Modifier
                .size(48.dp)
                .testTag("home_delete_${summary.id}"),
            ) {
              Icon(
                Icons.Default.Delete,
                contentDescription = "Delete ${summary.title}",
                tint = RoseAlert,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }
    Spacer(Modifier.height(12.dp))
  }
}
