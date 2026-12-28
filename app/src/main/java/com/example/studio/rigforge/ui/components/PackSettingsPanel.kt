package com.example.studio.rigforge.ui.components
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.studio.rigforge.data.ZipPackManager
import com.example.studio.rigforge.model.CharacterProject
import com.example.studio.rigforge.model.RigTemplates
import com.example.studio.rigforge.model.SceneConfig
import com.example.studio.rigforge.model.TemplatePreset
import com.example.studio.rigforge.ui.theme.BoneCyan
import com.example.studio.rigforge.ui.theme.PartAmber
import com.example.studio.rigforge.ui.theme.StatusCoral
import com.example.studio.rigforge.ui.theme.StatusEmerald
import com.example.studio.rigforge.ui.theme.StudioObsidian
import com.example.studio.rigforge.ui.theme.StudioOutline
import com.example.studio.rigforge.ui.theme.StudioSurfaceElevated
import com.example.studio.rigforge.ui.theme.StudioSurfaceHigh
import com.example.studio.rigforge.ui.theme.StudioTextPrimary
import com.example.studio.rigforge.ui.theme.StudioTextSecondary

@Composable
fun PackSettingsPanel(
    project: CharacterProject,
    scene: SceneConfig,
    estimatedBytes: Long,
    onUpdateMeta: (
        name: String?,
        roleTag: String?,
        defaultFrontView: Boolean?,
        skinColorHex: Long?,
        shirtColorHex: Long?,
        pantsColorHex: Long?,
        hairColorHex: Long?,
    ) -> Unit,
    onApplyTemplate: (TemplatePreset) -> Unit,
    onMirrorView: () -> Unit,
    onExportCharacterZip: () -> Unit,
    onShareCharacterZip: () -> Unit,
    onImportZip: () -> Unit,
    onPreviewManifest: () -> Unit,
    onUpdateScene: ((SceneConfig) -> SceneConfig) -> Unit,
    onUploadSceneBg: () -> Unit,
    onExportSceneZip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val mb = estimatedBytes / (1024.0 * 1024.0)
    val fraction = (estimatedBytes.toFloat() / ZipPackManager.MAX_UNCOMPRESSED_BYTES.toFloat()).coerceIn(0f, 1f)
    val overLimit = estimatedBytes >= ZipPackManager.MAX_UNCOMPRESSED_BYTES
    val sizeColor = if (overLimit) StatusCoral else StatusEmerald

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // ZIP v4 Export Card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = StudioSurfaceElevated,
            border = BorderStroke(1.dp, sizeColor.copy(alpha = 0.55f)),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("ZIP v4 Pack Ready", style = MaterialTheme.typography.titleSmall, color = sizeColor)
                    Text(
                        text = String.format("%.2f / 40.0 MB", mb),
                        style = MaterialTheme.typography.labelSmall,
                        color = sizeColor,
                        fontWeight = FontWeight.Bold,
                    )
                }
                LinearProgressIndicator(
                    progress = { fraction },
                    color = sizeColor,
                    trackColor = StudioSurfaceHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                )
                Button(
                    onClick = onExportCharacterZip,
                    enabled = !overLimit,
                    colors = ButtonDefaults.buttonColors(containerColor = StatusEmerald, contentColor = StudioObsidian),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("export_character_zip_button"),
                ) {
                    Icon(Icons.Filled.Archive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Export Character ZIP v4")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onShareCharacterZip,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share")
                    }
                    OutlinedButton(
                        onClick = onImportZip,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("import_zip_button"),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(Icons.Filled.FileOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Import")
                    }
                }
                OutlinedButton(
                    onClick = onPreviewManifest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("preview_manifest_button"),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(Icons.Filled.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Inspect manifest.json (v4)")
                }
            }
        }

        // Metadata & Default View
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = StudioSurfaceElevated,
            border = BorderStroke(1.dp, StudioOutline),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = project.name,
                        onValueChange = { onUpdateMeta(it, null, null, null, null, null, null) },
                        label = { Text(stringResource(R.string.label_character_name)) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("character_name_input"),
                    )
                    OutlinedTextField(
                        value = project.roleTag,
                        onValueChange = { onUpdateMeta(null, it, null, null, null, null, null) },
                        label = { Text(stringResource(R.string.label_role_tag)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                Text(stringResource(R.string.label_base_template), style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(RigTemplates.templatesFor(project.category)) { preset ->
                        StudioTogglePill(
                            label = preset.label,
                            checked = project.primaryViewData().baseTemplateId == preset.id,
                            accent = BoneCyan,
                            onToggle = { onApplyTemplate(preset) },
                        )
                    }
                }
            }
        }

        // Color Palette
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = StudioSurfaceElevated,
            border = BorderStroke(1.dp, StudioOutline),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Vector Fallback Colors (ARGB)", style = MaterialTheme.typography.titleSmall, color = StudioTextPrimary)
                ColorSwatchRow(stringResource(R.string.label_skin_color), project.skinColorHex) {
                    onUpdateMeta(null, null, null, it, null, null, null)
                }
                ColorSwatchRow(stringResource(R.string.label_shirt_color), project.shirtColorHex) {
                    onUpdateMeta(null, null, null, null, it, null, null)
                }
                ColorSwatchRow(stringResource(R.string.label_pants_color), project.pantsColorHex) {
                    onUpdateMeta(null, null, null, null, null, it, null)
                }
                ColorSwatchRow(stringResource(R.string.label_hair_color), project.hairColorHex) {
                    onUpdateMeta(null, null, null, null, null, null, it)
                }
            }
        }

        // Optional Scene ZIP v1 Exporter
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = StudioSurfaceElevated,
            border = BorderStroke(1.dp, PartAmber.copy(alpha = 0.4f)),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Landscape, contentDescription = null, tint = PartAmber, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Optional Scene ZIP Export (v1)", style = MaterialTheme.typography.titleSmall, color = PartAmber)
                }
                OutlinedTextField(
                    value = scene.name,
                    onValueChange = { txt -> onUpdateScene { it.copy(name = txt) } },
                    label = { Text("Scene Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = onUploadSceneBg,
                    colors = ButtonDefaults.buttonColors(containerColor = PartAmber, contentColor = StudioObsidian),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (scene.localAssetId != null) "Replace assets/scene_bg.png" else "Pick Scene Background PNG")
                }
                ColorSwatchRow("bgColorHex", scene.bgColorHex) { hex -> onUpdateScene { it.copy(bgColorHex = hex) } }
                StudioSliderRow("zoom", scene.zoom, 0.25f..3.0f, String.format("%.2fx", scene.zoom), PartAmber, onValueChange = { v -> onUpdateScene { it.copy(zoom = v) } })
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        StudioSliderRow("offsetX", scene.offsetX, -1f..1f, String.format("%+.2f", scene.offsetX), PartAmber, onValueChange = { v -> onUpdateScene { it.copy(offsetX = v) } })
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        StudioSliderRow("offsetY", scene.offsetY, -1f..1f, String.format("%+.2f", scene.offsetY), PartAmber, onValueChange = { v -> onUpdateScene { it.copy(offsetY = v) } })
                    }
                }
                OutlinedButton(
                    onClick = onExportSceneZip,
                    border = BorderStroke(1.dp, PartAmber),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("export_scene_zip_button"),
                ) {
                    Icon(Icons.Filled.Archive, contentDescription = null, tint = PartAmber, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Export Scene ZIP v1", color = PartAmber)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
