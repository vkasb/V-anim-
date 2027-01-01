package com.example.studio.rigforge

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studio.model.CustomCharacterTemplate
import com.example.studio.rigforge.ui.PendingImageTarget
import com.example.studio.rigforge.ui.StudioEvent
import com.example.studio.rigforge.ui.StudioScreen
import com.example.studio.rigforge.ui.StudioViewModel
import com.example.studio.rigforge.ui.theme.RigForgeTheme

@Composable
fun RigForgeHost(
    onExitToStudio: () -> Unit,
    editingTemplate: CustomCharacterTemplate? = null,
    onSaveToScene: ((CustomCharacterTemplate, Boolean) -> Unit)? = null,
    vm: StudioViewModel = viewModel(),
) {
    val context = LocalContext.current
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var manifestPreview by remember { mutableStateOf<Pair<String, String>?>(null) }
    var pendingSceneExport by remember { mutableStateOf(false) }

    // Open Category Picker for new character, or preload exact character when editing from Timeline
    LaunchedEffect(editingTemplate?.id) {
        if (editingTemplate != null) {
            vm.loadExistingStudioCharacter(editingTemplate)
        } else {
            vm.clearEditingStudioTemplate()
            vm.openCategoryPicker()
        }
    }

    // Zero-permission SAF image picker supporting transparent PNG files cleanly
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            vm.handlePickedImage(uri)
        }
    }

    // Zero-permission SAF ZIP export launcher
    val exportZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri ->
        if (uri != null) {
            vm.exportCurrentPackToUri(uri, isScene = pendingSceneExport)
        }
    }

    // Zero-permission SAF ZIP import launcher
    val importZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            vm.importPackFromUri(uri)
        }
    }

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is StudioEvent.Toast -> snackbarHostState.showSnackbar(event.message)
                is StudioEvent.ShowManifestPreview -> manifestPreview = event.title to event.json
                is StudioEvent.ShareZipFile -> {
                    val contentUri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        event.file,
                    )
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/zip"
                        putExtra(Intent.EXTRA_STREAM, contentUri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share ${event.title}"))
                }
            }
        }
    }

    BackHandler {
        when {
            manifestPreview != null -> manifestPreview = null
            state.showDraftsDialog -> vm.dismissDraftsDialog()
            state.showBgColorDialog -> vm.dismissBgColorDialog()
            state.showExportDialog -> vm.dismissExportDialog()
            state.showPartsSheet -> vm.dismissPartsSheet()
            state.showAddBoneDialog -> vm.dismissAddBoneDialog()
            state.showCategoryPicker -> onExitToStudio()
            else -> onExitToStudio()
        }
    }

    RigForgeTheme {
        StudioScreen(
            state = state,
            assetStore = vm.assetStore,
            snackbarHostState = snackbarHostState,
            manifestPreview = manifestPreview,
            onDismissManifestPreview = { manifestPreview = null },
            viewModel = vm,
            onExitToStudio = onExitToStudio,
            onSaveToScene = onSaveToScene?.let { callback ->
                { vm.saveCurrentCharacterToScene(addToStageNow = true, onSaved = callback) }
            },
            onPickImage = { target: PendingImageTarget ->
                vm.setPendingImageTarget(target)
                imagePickerLauncher.launch(arrayOf("image/png", "image/*"))
            },
            onExportZip = { isScene ->
                pendingSceneExport = isScene
                exportZipLauncher.launch(vm.suggestedExportFileName(isScene))
            },
            onShareZip = { isScene ->
                vm.shareCurrentPack(isScene)
            },
            onImportZip = {
                importZipLauncher.launch(arrayOf("application/zip", "application/octet-stream"))
            },
        )
    }
}
