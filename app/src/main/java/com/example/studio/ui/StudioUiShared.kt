package com.example.studio.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.AmberKeyframe
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHighest
import com.example.ui.theme.StudioVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
internal fun SectionCard(title: String, content: @Composable () -> Unit) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(10.dp))
      .background(StudioSurfaceElevated)
      .border(0.75.dp, StudioBorder, RoundedCornerShape(10.dp))
      .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(
      text = title,
      fontSize = 11.sp,
      lineHeight = 14.sp,
      color = TextPrimary,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    content()
  }
}

@Composable
internal fun LabeledSlider(
  label: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
) {
  Column {
    Text(label, fontSize = 10.sp, lineHeight = 12.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
    Slider(
      value = value.coerceIn(range.start, range.endInclusive),
      onValueChange = onValueChange,
      valueRange = range,
      modifier = Modifier.height(30.dp),
      colors = SliderDefaults.colors(
        thumbColor = CyanElectric,
        activeTrackColor = CyanElectric,
        inactiveTrackColor = StudioSurfaceHighest,
      ),
    )
  }
}

@Composable
internal fun CompactGraphicTile(
  label: String,
  icon: ImageVector,
  accent: Color,
  selected: Boolean = false,
  testTag: String? = null,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val baseMod = if (testTag != null) modifier.testTag(testTag) else modifier
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = if (selected) accent.copy(alpha = 0.22f) else StudioSurfaceElevated,
    modifier = baseMod
      .heightIn(min = 48.dp)
      .border(1.dp, if (selected) accent else StudioBorder, RoundedCornerShape(10.dp))
      .clip(RoundedCornerShape(10.dp))
      .clickable { onClick() },
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(17.dp))
      Spacer(Modifier.height(2.dp))
      Text(
        text = label,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = if (selected) TextPrimary else TextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
internal fun ColorSwatchRow(
  label: String,
  colors: List<Long>,
  selectedHex: Long,
  testTagPrefix: String = "swatch",
  onSelect: (Long) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(
      text = label,
      fontSize = 10.sp,
      fontWeight = FontWeight.SemiBold,
      color = TextSecondary,
      modifier = Modifier.width(52.dp),
      maxLines = 1,
    )
    Row(
      modifier = Modifier.weight(1f),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      colors.forEachIndexed { idx, hex ->
        val selected = hex == selectedHex
        val c = Color(hex.toInt())
        Box(
          modifier = Modifier
            .weight(1f)
            .height(26.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(c)
            .border(if (selected) 2.dp else 1.dp, if (selected) CyanElectric else StudioBorder, RoundedCornerShape(5.dp))
            .testTag("${testTagPrefix}_$idx")
            .clickable { onSelect(hex) },
          contentAlignment = Alignment.Center,
        ) {
          if (selected) {
            val checkTint = if (((hex shr 16) and 0xFF) * 0.3 + ((hex shr 8) and 0xFF) * 0.59 + (hex and 0xFF) * 0.11 > 160) StudioVoid else Color.White
            Icon(Icons.Default.Check, contentDescription = null, tint = checkTint, modifier = Modifier.size(13.dp))
          }
        }
      }
    }
  }
}

private val FIXED_COLOR_BOX_ROWS: List<List<Long>> = listOf(
  listOf(
    0xFFF8FAFC, 0xFF94A3B8, 0xFF1E293B, 0xFFF7CEAE,
    0xFFE8B994, 0xFFC68652, 0xFF8D5524, 0xFF451A03,
  ),
  listOf(
    0xFFDC2626, 0xFFEA580C, 0xFFFACC15, 0xFF16A34A,
    0xFF06B6D4, 0xFF2563EB, 0xFF7C3AED, 0xFFEC4899,
  ),
)

@Composable
internal fun ColorPattiPickerRow(
  label: String,
  selectedColorHex: Long,
  testTagPrefix: String = "color_patti",
  allowReset: Boolean = false,
  allowAlpha: Boolean = false,
  onSelectColor: (Long) -> Unit,
) {
  var showWheelDialog by remember { mutableStateOf(false) }
  val isOriginal = allowReset && selectedColorHex == 0L
  val previewColor = if (isOriginal) Color.Transparent else Color(selectedColorHex.toInt())
  val latestOnSelect by rememberUpdatedState(onSelectColor)

  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Column(modifier = Modifier.width(56.dp)) {
      Text(
        text = label,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(Modifier.height(2.dp))
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
          modifier = Modifier
            .size(18.dp)
            .clip(CircleShape)
            .background(if (isOriginal) StudioSurfaceHighest else previewColor)
            .border(1.2.dp, CyanElectric, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          if (isOriginal) {
            Text("0", fontSize = 8.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
          }
        }
        if (allowReset && !isOriginal) {
          Icon(
            Icons.Default.Refresh,
            contentDescription = "Reset $label",
            tint = TextSecondary,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .size(16.dp)
              .clickable { latestOnSelect(0L) },
          )
        }
      }
    }

    Column(
      modifier = Modifier
        .weight(1f)
        .testTag("${testTagPrefix}_strip"),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      FIXED_COLOR_BOX_ROWS.forEachIndexed { rowIdx, rowColors ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          rowColors.forEachIndexed { colIdx, baseHex ->
            val rgb24 = baseHex and 0xFFFFFFL
            val selected = !isOriginal && (selectedColorHex and 0xFFFFFFL) == rgb24
            val boxColor = Color(baseHex.toInt())
            Box(
              modifier = Modifier
                .weight(1f)
                .height(20.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(boxColor)
                .border(
                  width = if (selected) 2.dp else 0.9.dp,
                  color = if (selected) CyanElectric else StudioBorder,
                  shape = RoundedCornerShape(4.dp),
                )
                .testTag("${testTagPrefix}_box_${rowIdx}_$colIdx")
                .clickable {
                  val alphaByte = if (allowAlpha) {
                    val curA = ((selectedColorHex ushr 24) and 0xFFL).toInt()
                    if (curA == 0) 0xCC else curA
                  } else 0xFF
                  val picked = ((alphaByte.toLong() and 0xFFL) shl 24) or rgb24
                  latestOnSelect(picked)
                },
              contentAlignment = Alignment.Center,
            ) {
              if (selected) {
                val r = ((rgb24 shr 16) and 0xFF).toInt()
                val g = ((rgb24 shr 8) and 0xFF).toInt()
                val b = (rgb24 and 0xFF).toInt()
                val checkTint = if (r * 0.3 + g * 0.59 + b * 0.11 > 160) StudioVoid else Color.White
                Icon(Icons.Default.Check, contentDescription = null, tint = checkTint, modifier = Modifier.size(12.dp))
              }
            }
          }
        }
      }
    }

    IconButton(
      onClick = { showWheelDialog = true },
      modifier = Modifier
        .size(48.dp)
        .testTag("${testTagPrefix}_wheel_btn"),
    ) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(CircleShape)
          .background(
            Brush.sweepGradient(
              listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red),
            ),
          )
          .border(1.5.dp, TextPrimary, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(Icons.Default.Palette, contentDescription = "Open Color Wheel for $label", tint = StudioVoid, modifier = Modifier.size(16.dp))
      }
    }
  }

  if (showWheelDialog) {
    ColorWheelPickerDialog(
      title = "$label Color Wheel & Plate",
      initialColorHex = selectedColorHex,
      allowReset = allowReset,
      allowAlpha = allowAlpha,
      onSelectColor = { hex ->
        onSelectColor(hex)
        showWheelDialog = false
      },
      onDismiss = { showWheelDialog = false },
    )
  }
}

@Composable
internal fun ColorWheelPickerDialog(
  title: String,
  initialColorHex: Long,
  allowReset: Boolean = false,
  allowAlpha: Boolean = false,
  onSelectColor: (Long) -> Unit,
  onDismiss: () -> Unit,
) {
  val initArgb = if (initialColorHex == 0L) 0xFF38BDF8.toInt() else initialColorHex.toInt()
  val initHsv = remember(initArgb) {
    FloatArray(3).also { android.graphics.Color.colorToHSV(initArgb, it) }
  }
  var hue by remember { mutableFloatStateOf(initHsv[0]) }
  var sat by remember { mutableFloatStateOf(initHsv[1].coerceAtLeast(0.15f)) }
  var value by remember { mutableFloatStateOf(initHsv[2].coerceAtLeast(0.25f)) }
  var alpha by remember {
    mutableFloatStateOf(
      if (allowAlpha) (((initialColorHex ushr 24) and 0xFFL).toFloat() / 255f).coerceIn(0f, 1f) else 1f,
    )
  }

  val previewArgb = android.graphics.Color.HSVToColor((alpha * 255f).toInt().coerceIn(0, 255), floatArrayOf(hue, sat, value))
  val previewLong = previewArgb.toLong() and 0xFFFFFFFFL

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = StudioSurface,
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, CyanElectric.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

        // Large Interactive HSV Color Wheel
        Canvas(
          modifier = Modifier
            .size(176.dp)
            .testTag("color_wheel_canvas")
            .pointerInput(Unit) {
              detectTapGestures { offset ->
                val cx = size.width * 0.5f
                val cy = size.height * 0.5f
                val r = minOf(cx, cy).coerceAtLeast(1f)
                val dx = offset.x - cx
                val dy = offset.y - cy
                hue = ((Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 360.0) % 360.0).toFloat()
                sat = (hypot(dx, dy) / r).coerceIn(0f, 1f)
              }
            }
            .pointerInput(Unit) {
              detectDragGestures { change, _ ->
                change.consume()
                val cx = size.width * 0.5f
                val cy = size.height * 0.5f
                val r = minOf(cx, cy).coerceAtLeast(1f)
                val dx = change.position.x - cx
                val dy = change.position.y - cy
                hue = ((Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 360.0) % 360.0).toFloat()
                sat = (hypot(dx, dy) / r).coerceIn(0f, 1f)
              }
            },
        ) {
          val radius = minOf(size.width, size.height) * 0.5f
          val center = Offset(size.width * 0.5f, size.height * 0.5f)
          drawCircle(
            brush = Brush.sweepGradient(
              listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red),
              center = center,
            ),
            radius = radius,
            center = center,
          )
          drawCircle(
            brush = Brush.radialGradient(
              listOf(Color.White, Color.Transparent),
              center = center,
              radius = radius,
            ),
            radius = radius,
            center = center,
          )
          val rad = hue * PI.toFloat() / 180f
          val selR = sat * radius
          val sx = center.x + cos(rad) * selR
          val sy = center.y + sin(rad) * selR
          drawCircle(color = StudioVoid, radius = 9f, center = Offset(sx, sy), style = Stroke(width = 3f))
          drawCircle(color = Color.White, radius = 7f, center = Offset(sx, sy), style = Stroke(width = 2f))
        }

        // Large Interactive Saturation x Brightness Color Plate
        Canvas(
          modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
            .testTag("color_plate_canvas")
            .pointerInput(Unit) {
              detectTapGestures { offset ->
                sat = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                value = (1f - offset.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
              }
            }
            .pointerInput(Unit) {
              detectDragGestures { change, _ ->
                change.consume()
                sat = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                value = (1f - change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
              }
            },
        ) {
          drawRect(color = Color.hsv(hue.coerceIn(0f, 359.9f), 1f, 1f))
          drawRect(brush = Brush.horizontalGradient(listOf(Color.White, Color.Transparent)))
          drawRect(brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
          val px = sat * size.width
          val py = (1f - value) * size.height
          drawCircle(color = StudioVoid, radius = 9f, center = Offset(px, py), style = Stroke(width = 3f))
          drawCircle(color = Color.White, radius = 7f, center = Offset(px, py), style = Stroke(width = 2f))
        }

        if (allowAlpha) {
          LabeledSlider("Opacity (${(alpha * 100).toInt()}%)", alpha, 0f..1f) { alpha = it }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(Color(previewArgb))
              .border(1.5.dp, CyanElectric, RoundedCornerShape(8.dp)),
          )
          Text(
            text = "#%08X".format(previewLong),
            fontSize = 12.sp,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
          )
          if (allowReset) {
            OutlinedButton(
              onClick = { onSelectColor(0L) },
              modifier = Modifier.testTag("color_wheel_reset"),
            ) {
              Text("Original", fontSize = 11.sp)
            }
          }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
            Text("Cancel", fontSize = 12.sp)
          }
          Button(
            onClick = { onSelectColor(previewLong) },
            colors = ButtonDefaults.buttonColors(containerColor = CyanElectric, contentColor = StudioVoid),
            modifier = Modifier.weight(1f).testTag("color_wheel_apply"),
          ) {
            Text("Apply Color", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
internal fun KeyframeBarActionStrip(
  timeMs: Long,
  onPrev: () -> Unit,
  onAdd: () -> Unit,
  onDelete: () -> Unit,
  onNext: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(8.dp))
      .background(StudioSurfaceHighest.copy(alpha = 0.75f))
      .border(0.75.dp, StudioBorder, RoundedCornerShape(8.dp))
      .padding(horizontal = 6.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = "@ ${formatTimecode(timeMs)}",
      fontSize = 10.sp,
      color = CyanElectric,
      fontWeight = FontWeight.Bold,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
      SmallIconChip(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "<", AmberKeyframe, onClick = onPrev)
      SmallIconChip(Icons.Default.Diamond, "+◆ Key", AmberKeyframe, testTag = "strip_add_kf", onClick = onAdd)
      SmallIconChip(Icons.Default.DeleteOutline, "-◆ Del", RoseAlert, testTag = "strip_del_kf", onClick = onDelete)
      SmallIconChip(Icons.AutoMirrored.Filled.KeyboardArrowRight, ">", AmberKeyframe, onClick = onNext)
    }
  }
}

@Composable
internal fun SmallIconChip(
  icon: ImageVector,
  label: String,
  tint: Color,
  testTag: String? = null,
  onClick: () -> Unit,
) {
  val m = if (testTag != null) Modifier.testTag(testTag) else Modifier
  Surface(
    shape = RoundedCornerShape(99.dp),
    color = StudioSurfaceElevated,
    modifier = m
      .border(0.8.dp, tint.copy(alpha = 0.5f), RoundedCornerShape(99.dp))
      .clip(RoundedCornerShape(99.dp))
      .clickable { onClick() },
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(12.dp))
      if (label.isNotBlank()) {
        Text(label, fontSize = 10.sp, color = tint, fontWeight = FontWeight.SemiBold)
      }
    }
  }
}

@Composable
internal fun SquarePreviewGridTile(
  label: String,
  bitmap: ImageBitmap?,
  accent: Color = CyanElectric,
  selected: Boolean = false,
  cropImage: Boolean = false,
  fallbackIcon: ImageVector? = null,
  testTag: String? = null,
  onDelete: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val baseMod = if (testTag != null) modifier.testTag(testTag) else modifier
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = if (selected) accent.copy(alpha = 0.22f) else StudioSurfaceHighest,
    modifier = baseMod
      .fillMaxWidth()
      .aspectRatio(1f)
      .border(
        width = if (selected) 1.6.dp else 0.9.dp,
        color = if (selected) accent else StudioBorder,
        shape = RoundedCornerShape(10.dp),
      )
      .clip(RoundedCornerShape(10.dp))
      .clickable { onClick() },
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      if (bitmap != null) {
        Image(
          bitmap = bitmap,
          contentDescription = label,
          contentScale = if (cropImage) ContentScale.Crop else ContentScale.Fit,
          modifier = Modifier
            .fillMaxSize()
            .padding(
              start = if (cropImage) 0.dp else 4.dp,
              end = if (cropImage) 0.dp else 4.dp,
              top = if (cropImage) 0.dp else 4.dp,
              bottom = if (cropImage) 0.dp else 20.dp,
            ),
        )
      } else if (fallbackIcon != null) {
        Icon(
          imageVector = fallbackIcon,
          contentDescription = label,
          tint = accent,
          modifier = Modifier
            .size(26.dp)
            .align(Alignment.Center)
            .padding(bottom = 8.dp),
        )
      }
      if (onDelete != null) {
        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .minimumInteractiveComponentSize()
            .clickable { onDelete() }
            .padding(3.dp),
          contentAlignment = Alignment.TopEnd,
        ) {
          Box(
            modifier = Modifier
              .size(22.dp)
              .clip(CircleShape)
              .background(StudioVoid.copy(alpha = 0.85f))
              .border(0.8.dp, RoseAlert.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              Icons.Default.DeleteOutline,
              contentDescription = "Delete $label",
              tint = RoseAlert,
              modifier = Modifier.size(13.dp),
            )
          }
        }
      }
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .align(Alignment.BottomCenter)
          .background(StudioVoid.copy(alpha = 0.84f))
          .padding(horizontal = 4.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = label,
          fontSize = 8.5.sp,
          lineHeight = 10.sp,
          fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
          color = if (selected) accent else TextPrimary,
          textAlign = TextAlign.Center,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
internal fun AddImportGridTile(
  label: String = "+ Import",
  accent: Color = CyanElectric,
  testTag: String,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = accent.copy(alpha = 0.12f),
    modifier = modifier
      .fillMaxWidth()
      .aspectRatio(1f)
      .border(1.4.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
      .clip(RoundedCornerShape(10.dp))
      .testTag(testTag)
      .clickable { onClick() },
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Icon(
        Icons.Default.Add,
        contentDescription = label,
        tint = accent,
        modifier = Modifier.size(30.dp),
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = label,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        fontWeight = FontWeight.Bold,
        color = accent,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

/**
 * Ultra-slim horizontal X-position slider rendered directly on Canvas (matches Stage Preview).
 * Takes minimal vertical space (22.dp) so it never covers preview artwork.
 */
@Composable
internal fun SlimHorizontalXSlider(
  label: String,
  value: Float,
  minX: Float,
  maxX: Float,
  accentColor: Color = CyanElectric,
  showReadout: Boolean = true,
  onValueChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val latestOnChange by rememberUpdatedState(onValueChange)
  val latestMin by rememberUpdatedState(minX)
  val latestMax by rememberUpdatedState(maxX)
  val readout = (value * 100f).roundToInt()

  Row(
    modifier = modifier
      .height(22.dp)
      .background(StudioSurfaceElevated.copy(alpha = 0.88f), RoundedCornerShape(99.dp))
      .border(0.8.dp, StudioBorder, RoundedCornerShape(99.dp))
      .padding(horizontal = 7.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Text(
      text = label,
      fontSize = 8.sp,
      fontWeight = FontWeight.Bold,
      color = accentColor,
      maxLines = 1,
    )
    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxHeight()
        .pointerInput(Unit) {
          detectTapGestures { offset ->
            val pad = 7f
            val spanPx = (size.width - pad * 2f).coerceAtLeast(1f)
            val frac = ((offset.x - pad) / spanPx).coerceIn(0f, 1f)
            val span = (latestMax - latestMin).coerceAtLeast(0.01f)
            latestOnChange((latestMin + frac * span).coerceIn(latestMin, latestMax))
          }
        }
        .pointerInput(Unit) {
          detectDragGestures { change, _ ->
            change.consume()
            val pad = 7f
            val spanPx = (size.width - pad * 2f).coerceAtLeast(1f)
            val frac = ((change.position.x - pad) / spanPx).coerceIn(0f, 1f)
            val span = (latestMax - latestMin).coerceAtLeast(0.01f)
            latestOnChange((latestMin + frac * span).coerceIn(latestMin, latestMax))
          }
        },
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val cy = size.height * 0.5f
        val pad = 7f
        val trackLeft = pad
        val trackRight = (size.width - pad).coerceAtLeast(trackLeft + 1f)
        val span = (maxX - minX).coerceAtLeast(0.01f)
        val frac = ((value - minX) / span).coerceIn(0f, 1f)
        val thumbX = trackLeft + frac * (trackRight - trackLeft)

        drawLine(
          color = StudioBorder,
          start = Offset(trackLeft, cy),
          end = Offset(trackRight, cy),
          strokeWidth = 4f,
        )
        drawLine(
          color = accentColor,
          start = Offset(trackLeft, cy),
          end = Offset(thumbX, cy),
          strokeWidth = 4f,
        )
        drawCircle(
          color = accentColor,
          radius = 7.5f,
          center = Offset(thumbX, cy),
        )
        drawCircle(
          color = StudioVoid,
          radius = 3f,
          center = Offset(thumbX, cy),
        )
      }
    }
    if (showReadout) {
      Text(
        text = if (readout >= 0) "+$readout" else "$readout",
        fontSize = 8.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextSecondary,
        textAlign = TextAlign.End,
        maxLines = 1,
        modifier = Modifier.width(24.dp),
      )
    }
  }
}

/**
 * Ultra-slim vertical Y-position slider rendered directly on Canvas (matches Stage Preview).
 * Takes minimal horizontal space (22.dp) on the right edge of the canvas.
 */
@Composable
internal fun SlimVerticalYSlider(
  label: String = "Y",
  value: Float,
  minY: Float = -0.15f,
  maxY: Float = 1.25f,
  accentColor: Color = CyanElectric,
  onValueChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val latestOnChange by rememberUpdatedState(onValueChange)
  val latestMinY by rememberUpdatedState(minY)
  val latestMaxY by rememberUpdatedState(maxY)

  Column(
    modifier = modifier
      .width(22.dp)
      .background(StudioSurfaceElevated.copy(alpha = 0.88f), RoundedCornerShape(99.dp))
      .border(0.8.dp, StudioBorder, RoundedCornerShape(99.dp))
      .padding(vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = label,
      fontSize = 8.sp,
      fontWeight = FontWeight.Bold,
      color = accentColor,
      maxLines = 1,
    )
    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .pointerInput(Unit) {
          detectTapGestures { offset ->
            val pad = 7f
            val spanPx = (size.height - pad * 2f).coerceAtLeast(1f)
            val frac = ((offset.y - pad) / spanPx).coerceIn(0f, 1f)
            val span = (latestMaxY - latestMinY).coerceAtLeast(0.01f)
            latestOnChange((latestMinY + frac * span).coerceIn(latestMinY, latestMaxY))
          }
        }
        .pointerInput(Unit) {
          detectDragGestures { change, _ ->
            change.consume()
            val pad = 7f
            val spanPx = (size.height - pad * 2f).coerceAtLeast(1f)
            val frac = ((change.position.y - pad) / spanPx).coerceIn(0f, 1f)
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
          color = accentColor,
          start = Offset(cx, trackTop),
          end = Offset(cx, thumbY),
          strokeWidth = 4f,
        )
        drawCircle(
          color = accentColor,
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

/**
 * Shared sleek edge sliders overlay for Creator preview canvases:
 * - Top edge: ultra-slim horizontal X slider
 * - Right edge: ultra-slim vertical Y slider
 * Matches the Animation App Stage Preview slider design without covering artwork.
 */
@Composable
internal fun CanvasPositionControlsOverlay(
  xValue: Float,
  yValue: Float,
  xRange: ClosedFloatingPointRange<Float>,
  yRange: ClosedFloatingPointRange<Float>,
  onSetX: (Float) -> Unit,
  onSetY: (Float) -> Unit,
  accentColor: Color = CyanElectric,
  testTagPrefix: String = "canvas_pos",
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize()) {
    SlimHorizontalXSlider(
      label = "X",
      value = xValue.coerceIn(xRange.start, xRange.endInclusive),
      minX = xRange.start,
      maxX = xRange.endInclusive,
      accentColor = accentColor,
      onValueChange = { onSetX(it.coerceIn(xRange.start, xRange.endInclusive)) },
      modifier = Modifier
        .align(Alignment.TopCenter)
        .fillMaxWidth()
        .padding(start = 6.dp, end = 28.dp, top = 5.dp)
        .testTag("${testTagPrefix}_x_slider"),
    )

    SlimVerticalYSlider(
      label = "Y",
      value = yValue.coerceIn(yRange.start, yRange.endInclusive),
      minY = yRange.start,
      maxY = yRange.endInclusive,
      accentColor = accentColor,
      onValueChange = { onSetY(it.coerceIn(yRange.start, yRange.endInclusive)) },
      modifier = Modifier
        .align(Alignment.CenterEnd)
        .fillMaxHeight()
        .padding(end = 4.dp, top = 30.dp, bottom = 8.dp)
        .testTag("${testTagPrefix}_y_slider"),
    )
  }
}
