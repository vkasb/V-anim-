package com.example.studio.rigforge.ui.components
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FlutterDash
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.studio.rigforge.model.StudioCategory
import com.example.studio.rigforge.ui.theme.BoneCyan
import com.example.studio.rigforge.ui.theme.PartAmber
import com.example.studio.rigforge.ui.theme.StatusEmerald
import com.example.studio.rigforge.ui.theme.StatusViolet
import com.example.studio.rigforge.ui.theme.StudioOutline
import com.example.studio.rigforge.ui.theme.StudioSurface
import com.example.studio.rigforge.ui.theme.StudioSurfaceElevated
import com.example.studio.rigforge.ui.theme.StudioTextPrimary
import com.example.studio.rigforge.ui.theme.StudioTextSecondary

@Composable
fun CategoryPickerDialog(
    currentCategory: StudioCategory,
    onSelectCategory: (StudioCategory) -> Unit,
    onDismiss: () -> Unit,
    onOpenDrafts: (() -> Unit)? = null,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = StudioSurface,
            border = BorderStroke(1.dp, StudioOutline),
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("category_picker_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = BoneCyan.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, BoneCyan.copy(alpha = 0.4f)),
                ) {
                    Text(
                        text = "RIGFORGE STUDIO",
                        style = MaterialTheme.typography.labelSmall,
                        color = BoneCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Select Rig Type",
                    style = MaterialTheme.typography.titleLarge,
                    color = StudioTextPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PickerCard(
                        category = StudioCategory.HUMAN,
                        subtitle = "Aadmi, Aurat, Kid",
                        icon = Icons.Filled.Person,
                        accent = BoneCyan,
                        selected = currentCategory == StudioCategory.HUMAN,
                        onClick = { onSelectCategory(StudioCategory.HUMAN) },
                        modifier = Modifier.weight(1f),
                    )
                    PickerCard(
                        category = StudioCategory.ANIMAL,
                        subtitle = "Cow, Dog, Horse",
                        icon = Icons.Filled.Pets,
                        accent = PartAmber,
                        selected = currentCategory == StudioCategory.ANIMAL,
                        onClick = { onSelectCategory(StudioCategory.ANIMAL) },
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PickerCard(
                        category = StudioCategory.BIRD,
                        subtitle = "Sparrow, Peacock",
                        icon = Icons.Filled.FlutterDash,
                        accent = StatusViolet,
                        selected = currentCategory == StudioCategory.BIRD,
                        onClick = { onSelectCategory(StudioCategory.BIRD) },
                        modifier = Modifier.weight(1f),
                    )
                    PickerCard(
                        category = StudioCategory.VEHICLE,
                        subtitle = "Body, Wheels, Rotor",
                        icon = Icons.Filled.DirectionsCar,
                        accent = StatusEmerald,
                        selected = currentCategory == StudioCategory.VEHICLE,
                        onClick = { onSelectCategory(StudioCategory.VEHICLE) },
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (onOpenDrafts != null) Arrangement.SpaceBetween else Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onOpenDrafts != null) {
                        TextButton(
                            onClick = onOpenDrafts,
                            modifier = Modifier.testTag("picker_open_drafts_button"),
                        ) {
                            Text("Saved Drafts", color = BoneCyan, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Continue current", color = StudioTextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun PickerCard(
    category: StudioCategory,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.14f) else StudioSurfaceElevated,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accent else StudioOutline,
        ),
        modifier = modifier.testTag("picker_card_${category.name.lowercase()}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f)),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = category.label,
                    tint = accent,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = category.label,
                style = MaterialTheme.typography.titleMedium,
                color = StudioTextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = StudioTextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}
