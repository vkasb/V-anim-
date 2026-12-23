package com.example.studio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.studio.model.SpritePartCrop
import com.example.studio.model.SpriteSlot
import com.example.studio.model.StageElement
import com.example.studio.rig.CustomSpriteSheetCache
import com.example.ui.theme.AmberKeyframe
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHighest
import com.example.ui.theme.StudioVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpriteSheetEditorSheet(
  element: StageElement,
  onSaveCrops: (List<SpritePartCrop>) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val bmp = remember(element.rigStyle.customSpriteSheetPath) {
    CustomSpriteSheetCache.loadSourceBitmap(element.rigStyle.customSpriteSheetPath)
  }
  var crops by remember(element.id, element.rigStyle.customSpriteCrops) {
    mutableStateOf(
      element.rigStyle.customSpriteCrops.ifEmpty { CustomSpriteSheetCache.defaultGrid4x4Crops() }
        .associateBy { it.slot }
        .toMutableMap(),
    )
  }
  var activeSlot by remember { mutableStateOf(SpriteSlot.HEAD) }
  val activeCrop = crops[activeSlot] ?: SpritePartCrop(activeSlot, 0f, 0f, 0.25f, 0.25f, 0.5f, 0.2f)

  fun updateActive(transform: (SpritePartCrop) -> SpritePartCrop) {
    val updated = transform(activeCrop)
    val nextMap = crops.toMutableMap()
    nextMap[activeSlot] = updated
    crops = nextMap
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = StudioSurface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text("Part Slicer & Joint Pivot Editor", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
          Text("Map Head, Eyes, Mouth, Limbs & Joint Pivots", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedButton(onClick = { crops = CustomSpriteSheetCache.defaultGrid4x4Crops().associateBy { it.slot }.toMutableMap() }) {
            Text("4x4 Grid")
          }
          OutlinedButton(onClick = { crops = CustomSpriteSheetCache.chromaGrid3x5Crops().associateBy { it.slot }.toMutableMap() }) {
            Text("3x5 Sheet")
          }
        }
      }

      // Interactive Sprite Sheet Preview with active crop box & joint pivot crosshair
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(210.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(StudioVoid)
          .border(1.dp, StudioBorder, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
      ) {
        if (bmp != null) {
          val imgBmp = remember(bmp) { bmp.asImageBitmap() }
          val aspect = bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()
          Canvas(
            modifier = Modifier
              .aspectRatio(aspect, matchHeightConstraintsFirst = true)
              .fillMaxWidth(),
          ) {
            drawImage(
              image = imgBmp,
              dstOffset = IntOffset.Zero,
              dstSize = IntSize(size.width.toInt(), size.height.toInt()),
            )
            // Draw faint outlines for all mapped slots
            crops.values.forEach { c ->
              val isSel = c.slot == activeSlot
              val rx = c.xNorm * size.width
              val ry = c.yNorm * size.height
              val rw = c.wNorm * size.width
              val rh = c.hNorm * size.height
              drawRect(
                color = if (isSel) CyanElectric else Color.White.copy(alpha = 0.35f),
                topLeft = Offset(rx, ry),
                size = Size(rw, rh),
                style = Stroke(width = if (isSel) 4f else 1.5f),
              )
              if (isSel) {
                val px = rx + c.pivotX * rw
                val py = ry + c.pivotY * rh
                drawCircle(AmberKeyframe, radius = 9f, center = Offset(px, py))
                drawLine(AmberKeyframe, Offset(px - 14f, py), Offset(px + 14f, py), strokeWidth = 2.5f)
                drawLine(AmberKeyframe, Offset(px, py - 14f), Offset(px, py + 14f), strokeWidth = 2.5f)
              }
            }
          }
        } else {
          Text("No sprite sheet loaded", color = TextSecondary)
        }
      }

      // Slot Selector Row
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        SpriteSlot.entries.filter { it != SpriteSlot.HAIR }.forEach { slot ->
          FilterChip(
            selected = activeSlot == slot,
            onClick = { activeSlot = slot },
            label = { Text(slot.label) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = CyanElectric,
              selectedLabelColor = StudioVoid,
            ),
          )
        }
      }

      // Crop & Joint Pivot Controls
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(StudioSurfaceElevated)
          .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text("${activeSlot.label} Region & Joint Pivot", style = MaterialTheme.typography.titleSmall, color = AmberKeyframe)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(Modifier.weight(1f)) {
            CompactPivotSlider("X: ${(activeCrop.xNorm * 100).toInt()}%", activeCrop.xNorm, 0f..0.95f) { v ->
              updateActive { it.copy(xNorm = v) }
            }
          }
          Box(Modifier.weight(1f)) {
            CompactPivotSlider("Y: ${(activeCrop.yNorm * 100).toInt()}%", activeCrop.yNorm, 0f..0.95f) { v ->
              updateActive { it.copy(yNorm = v) }
            }
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(Modifier.weight(1f)) {
            CompactPivotSlider("W: ${(activeCrop.wNorm * 100).toInt()}%", activeCrop.wNorm, 0.05f..1.0f) { v ->
              updateActive { it.copy(wNorm = v) }
            }
          }
          Box(Modifier.weight(1f)) {
            CompactPivotSlider("H: ${(activeCrop.hNorm * 100).toInt()}%", activeCrop.hNorm, 0.05f..1.0f) { v ->
              updateActive { it.copy(hNorm = v) }
            }
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(Modifier.weight(1f)) {
            CompactPivotSlider("Pivot X: ${(activeCrop.pivotX * 100).toInt()}%", activeCrop.pivotX, 0f..1f) { v ->
              updateActive { it.copy(pivotX = v) }
            }
          }
          Box(Modifier.weight(1f)) {
            CompactPivotSlider("Pivot Y: ${(activeCrop.pivotY * 100).toInt()}%", activeCrop.pivotY, 0f..1f) { v ->
              updateActive { it.copy(pivotY = v) }
            }
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
          Text("Cancel")
        }
        Button(
          onClick = {
            onSaveCrops(crops.values.toList())
            onDismiss()
          },
          colors = ButtonDefaults.buttonColors(containerColor = CyanElectric, contentColor = StudioVoid),
          modifier = Modifier.weight(1f).testTag("btn_save_sprite_crops"),
        ) {
          Text("Apply Rig Mapping")
        }
      }
      Spacer(Modifier.height(12.dp))
    }
  }
}

@Composable
private fun CompactPivotSlider(
  label: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  onChange: (Float) -> Unit,
) {
  Column {
    Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    Slider(
      value = value.coerceIn(range.start, range.endInclusive),
      onValueChange = onChange,
      valueRange = range,
      colors = SliderDefaults.colors(
        thumbColor = CyanElectric,
        activeTrackColor = CyanElectric,
        inactiveTrackColor = StudioSurfaceHighest,
      ),
    )
  }
}
