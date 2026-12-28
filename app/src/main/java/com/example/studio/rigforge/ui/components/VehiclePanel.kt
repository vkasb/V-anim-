package com.example.studio.rigforge.ui.components
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.studio.rigforge.model.VehicleProject
import com.example.studio.rigforge.model.WheelConfig
import com.example.studio.rigforge.model.WheelStyle
import com.example.studio.rigforge.ui.VehicleTab
import com.example.studio.rigforge.ui.theme.BoneCyan
import com.example.studio.rigforge.ui.theme.PartAmber
import com.example.studio.rigforge.ui.theme.StatusCoral
import com.example.studio.rigforge.ui.theme.StatusEmerald
import com.example.studio.rigforge.ui.theme.StudioObsidian
import com.example.studio.rigforge.ui.theme.StudioOutline
import com.example.studio.rigforge.ui.theme.StudioSurfaceElevated
import com.example.studio.rigforge.ui.theme.StudioTextPrimary
import com.example.studio.rigforge.ui.theme.StudioTextSecondary

@Composable
fun VehicleWorkbenchPanel(
    vehicle: VehicleProject,
    activeTab: VehicleTab,
    selectedWheel: WheelConfig?,
    driveSpeed: Float,
    estimatedBytes: Long,
    onSelectTab: (VehicleTab) -> Unit,
    onUpdateName: (String) -> Unit,
    onUploadBodyPng: () -> Unit,
    onClearBodyPng: () -> Unit,
    onUploadRotorPng: () -> Unit,
    onClearRotorPng: () -> Unit,
    onUpdateRotor: (xNorm: Float?, yNorm: Float?, scale: Float?, spinSpeed: Float?) -> Unit,
    onAddWheel: () -> Unit,
    onSelectWheel: (String) -> Unit,
    onUpdateWheel: (id: String, (WheelConfig) -> WheelConfig) -> Unit,
    onDeleteWheel: (String) -> Unit,
    onUploadWheelCustomPng: () -> Unit,
    onSetDriveSpeed: (Float) -> Unit,
    onExportZip: () -> Unit,
    onShareZip: () -> Unit,
    onImportZip: () -> Unit,
    onPreviewJson: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            VehicleTab.entries.forEach { tab ->
                StudioTogglePill(
                    label = tab.label,
                    checked = activeTab == tab,
                    accent = BoneCyan,
                    onToggle = { onSelectTab(tab) },
                    testTag = "vehicle_tab_${tab.name.lowercase()}",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            when (activeTab) {
                VehicleTab.BODY -> {
                    OutlinedTextField(
                        value = vehicle.name,
                        onValueChange = onUpdateName,
                        label = { Text("Vehicle Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vehicle_name_input"),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onUploadBodyPng,
                            colors = ButtonDefaults.buttonColors(containerColor = PartAmber, contentColor = StudioObsidian),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("upload_vehicle_body_button"),
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (vehicle.bodyAssetId != null) "Replace Body PNG" else "Upload Body PNG")
                        }
                        if (vehicle.bodyAssetId != null) {
                            OutlinedButton(onClick = onClearBodyPng, shape = RoundedCornerShape(10.dp)) {
                                Text("Clear", color = StatusCoral)
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StudioSurfaceElevated,
                        border = BorderStroke(1.dp, StudioOutline),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            StudioSliderRow(
                                label = "Preview Drive Speed",
                                value = driveSpeed,
                                valueRange = 0f..3f,
                                formattedValue = String.format("%.1fx", driveSpeed),
                                accent = BoneCyan,
                                onValueChange = onSetDriveSpeed,
                            )
                        }
                    }
                }

                VehicleTab.WHEELS -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Wheels (${vehicle.wheels.size})", style = MaterialTheme.typography.titleSmall, color = StudioTextPrimary)
                        Button(
                            onClick = onAddWheel,
                            colors = ButtonDefaults.buttonColors(containerColor = PartAmber, contentColor = StudioObsidian),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("add_wheel_button"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.label_add_wheel))
                        }
                    }
                    vehicle.wheels.forEach { w ->
                        val selected = selectedWheel?.id == w.id
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) PartAmber.copy(alpha = 0.16f) else StudioSurfaceElevated,
                            border = BorderStroke(1.dp, if (selected) PartAmber else StudioOutline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectWheel(w.id) },
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(w.label, style = MaterialTheme.typography.bodyMedium, color = StudioTextPrimary, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${w.style.label} · (${String.format("%.2f, %.2f", w.xNorm, w.yNorm)}) · r=${String.format("%.2f", w.radiusNorm)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StudioTextSecondary,
                                    )
                                }
                                IconButton(onClick = { onDeleteWheel(w.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.cd_delete_wheel), tint = StatusCoral, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    if (selectedWheel != null) {
                        OutlinedTextField(
                            value = selectedWheel.label,
                            onValueChange = { txt -> onUpdateWheel(selectedWheel.id) { it.copy(label = txt) } },
                            label = { Text("Wheel Label") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(WheelStyle.entries) { style ->
                                StudioTogglePill(
                                    label = style.label,
                                    checked = selectedWheel.style == style,
                                    accent = PartAmber,
                                    onToggle = { onUpdateWheel(selectedWheel.id) { it.copy(style = style) } },
                                )
                            }
                        }
                        if (selectedWheel.style == WheelStyle.CUSTOM_PNG) {
                            Button(
                                onClick = onUploadWheelCustomPng,
                                colors = ButtonDefaults.buttonColors(containerColor = PartAmber, contentColor = StudioObsidian),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (selectedWheel.customImageAssetId != null) "Replace Wheel PNG" else "Upload Wheel PNG")
                            }
                        }
                        StudioTogglePill(
                            label = "In Front of Body",
                            checked = selectedWheel.inFrontOfBody,
                            accent = BoneCyan,
                            onToggle = { onUpdateWheel(selectedWheel.id) { it.copy(inFrontOfBody = !it.inFrontOfBody) } },
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StudioSurfaceElevated,
                            border = BorderStroke(1.dp, StudioOutline),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                StudioSliderRow("xNorm", selectedWheel.xNorm, 0f..1f, String.format("%.3f", selectedWheel.xNorm), PartAmber, { v -> onUpdateWheel(selectedWheel.id) { it.copy(xNorm = v) } })
                                StudioSliderRow("yNorm", selectedWheel.yNorm, 0f..1f, String.format("%.3f", selectedWheel.yNorm), PartAmber, { v -> onUpdateWheel(selectedWheel.id) { it.copy(yNorm = v) } })
                                StudioSliderRow("radiusNorm", selectedWheel.radiusNorm, 0.05f..0.6f, String.format("%.3f", selectedWheel.radiusNorm), PartAmber, { v -> onUpdateWheel(selectedWheel.id) { it.copy(radiusNorm = v) } })
                                StudioSliderRow("spinMultiplier", selectedWheel.spinMultiplier, -3f..3f, String.format("%.2fx", selectedWheel.spinMultiplier), BoneCyan, { v -> onUpdateWheel(selectedWheel.id) { it.copy(spinMultiplier = v) } })
                            }
                        }
                    }
                }

                VehicleTab.ROTOR -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onUploadRotorPng,
                            colors = ButtonDefaults.buttonColors(containerColor = BoneCyan, contentColor = StudioObsidian),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (vehicle.rotorAssetId != null) "Replace Rotor PNG" else "Upload Rotor PNG")
                        }
                        if (vehicle.rotorAssetId != null) {
                            OutlinedButton(onClick = onClearRotorPng, shape = RoundedCornerShape(10.dp)) {
                                Text("Clear", color = StatusCoral)
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StudioSurfaceElevated,
                        border = BorderStroke(1.dp, StudioOutline),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            StudioSliderRow("rotorXNorm", vehicle.rotorXNorm, 0f..1f, String.format("%.3f", vehicle.rotorXNorm), BoneCyan, { onUpdateRotor(it, null, null, null) })
                            StudioSliderRow("rotorYNorm", vehicle.rotorYNorm, 0f..1f, String.format("%.3f", vehicle.rotorYNorm), BoneCyan, { onUpdateRotor(null, it, null, null) })
                            StudioSliderRow("rotorScale", vehicle.rotorScale, 0.2f..3.0f, String.format("%.2fx", vehicle.rotorScale), BoneCyan, { onUpdateRotor(null, null, it, null) })
                            StudioSliderRow("rotorSpinSpeed", vehicle.rotorSpinSpeed, -12f..12f, String.format("%.1f", vehicle.rotorSpinSpeed), PartAmber, { onUpdateRotor(null, null, null, it) })
                        }
                    }
                }

                VehicleTab.PACK -> {
                    val mb = estimatedBytes / (1024.0 * 1024.0)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StudioSurfaceElevated,
                        border = BorderStroke(1.dp, StatusEmerald.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Vehicle ZIP Pack", style = MaterialTheme.typography.titleSmall, color = StatusEmerald)
                            Text(
                                "Contains body.png, rotor.png, wheel_N.png, and vehicle_config.json.",
                                style = MaterialTheme.typography.bodySmall,
                                color = StudioTextSecondary,
                            )
                            Text(
                                text = String.format("Estimated size: %.2f MB / 40.0 MB", mb),
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioTextPrimary,
                            )
                        }
                    }
                    Button(
                        onClick = onExportZip,
                        colors = ButtonDefaults.buttonColors(containerColor = StatusEmerald, contentColor = StudioObsidian),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("export_vehicle_zip_button"),
                    ) {
                        Icon(Icons.Filled.Archive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Export Vehicle ZIP")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onShareZip, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Share")
                        }
                        OutlinedButton(onClick = onImportZip, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                            Icon(Icons.Filled.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Import")
                        }
                    }
                    OutlinedButton(onClick = onPreviewJson, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Filled.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Inspect vehicle_config.json")
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
