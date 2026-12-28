package com.example.studio.rigforge.ui.components
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.studio.rigforge.model.RigTemplates
import com.example.studio.rigforge.ui.theme.BoneCyan
import com.example.studio.rigforge.ui.theme.PartAmber
import com.example.studio.rigforge.ui.theme.StudioOutline
import com.example.studio.rigforge.ui.theme.StudioSurfaceElevated
import com.example.studio.rigforge.ui.theme.StudioSurfaceHigh
import com.example.studio.rigforge.ui.theme.StudioTextPrimary
import com.example.studio.rigforge.ui.theme.StudioTextSecondary

@Composable
fun StudioSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    formattedValue: String,
    accent: Color = BoneCyan,
    onValueChange: (Float) -> Unit,
    testTag: String? = null,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = StudioTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = formattedValue,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = StudioSurfaceHigh,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .let { if (testTag != null) it.testTag(testTag) else it },
        )
    }
}

@Composable
fun StudioTogglePill(
    label: String,
    checked: Boolean,
    accent: Color = BoneCyan,
    onToggle: () -> Unit,
    testTag: String? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(10.dp),
        color = if (checked) accent.copy(alpha = 0.2f) else StudioSurfaceElevated,
        border = BorderStroke(1.dp, if (checked) accent else StudioOutline),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .let { if (testTag != null) it.testTag(testTag) else it },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (checked) accent else StudioTextSecondary,
                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Compact single-row arrow nudge bar (Up/Down/Left/Right fine 1-step adjustment) + step multiplier + Reset.
 */
@Composable
fun ArrowNudgeRow(
    targetLabel: String,
    accent: Color,
    multiplier: Int,
    onCycleMultiplier: () -> Unit,
    onNudge: (dx: Int, dy: Int) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = StudioSurfaceElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = targetLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = onCycleMultiplier,
                    shape = RoundedCornerShape(8.dp),
                    color = StudioSurfaceHigh,
                    border = BorderStroke(1.dp, StudioOutline),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("nudge_step_button"),
                ) {
                    Text(
                        text = "${multiplier}x",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                IconButton(
                    onClick = { onNudge(-1, 0) },
                    modifier = Modifier.testTag("nudge_left"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.cd_nudge_left),
                        tint = StudioTextPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                IconButton(
                    onClick = { onNudge(0, -1) },
                    modifier = Modifier.testTag("nudge_up"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowUp,
                        contentDescription = stringResource(R.string.cd_nudge_up),
                        tint = StudioTextPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                IconButton(
                    onClick = { onNudge(0, 1) },
                    modifier = Modifier.testTag("nudge_down"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.cd_nudge_down),
                        tint = StudioTextPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                IconButton(
                    onClick = { onNudge(1, 0) },
                    modifier = Modifier.testTag("nudge_right"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.cd_nudge_right),
                        tint = StudioTextPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                IconButton(
                    onClick = onReset,
                    modifier = Modifier.testTag("nudge_reset"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.RestartAlt,
                        contentDescription = stringResource(R.string.action_reset),
                        tint = PartAmber,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun ColorSwatchRow(
    label: String,
    selectedHex: Long,
    onSelect: (Long) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
            Text(
                text = "#${(selectedHex and 0xFFFFFFL).toString(16).padStart(6, '0').uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = StudioTextPrimary,
            )
        }
        Spacer(Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(RigTemplates.colorSwatches) { hex ->
                val isSelected = (hex and 0xFFFFFFL) == (selectedHex and 0xFFFFFFL)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) Color.White else StudioOutline,
                            shape = CircleShape,
                        )
                        .clickable { onSelect(hex) },
                )
            }
        }
    }
}
