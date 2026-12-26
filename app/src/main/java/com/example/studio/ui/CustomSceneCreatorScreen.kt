package com.example.studio.ui

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studio.data.CustomSceneRepository
import com.example.studio.model.CustomSceneTemplate
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldAudio
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHighest
import com.example.ui.theme.StudioVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private val SCENE_COLOR_SWATCHES = listOf(
  0xFF0F172AL, 0xFF1E3A5FL, 0xFF14532DL, 0xFF7C2D12L, 0xFF4C1D95L, 0xFF334155L, 0xFF881337L,
)

/**
 * Compact No-Scroll Custom Scene Creator allowing users to create, frame, tint,
 * save, edit, delete, and export custom background scenes.
 */
@Composable
fun CustomSceneCreatorScreen(
  initialScene: CustomSceneTemplate?,
  onSaveScene: (CustomSceneTemplate, Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var draft by remember(initialScene?.id) {
    mutableStateOf(initialScene ?: CustomSceneTemplate(name = "My Scene"))
  }

  val imgBitmap = remember(draft.imagePath) {
    val p = draft.imagePath
    if (!p.isNullOrBlank() && File(p).exists()) {
      BitmapFactory.decodeFile(p)?.asImageBitmap()
    } else null
  }

  val picker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      scope.launch {
        val saved = withContext(Dispatchers.IO) {
          CustomSceneRepository.importSceneImage(context, uri)
        }
        if (saved != null) {
          draft = draft.copy(imagePath = saved)
        }
      }
    }
  }

  BackHandler { onDismiss() }

  Surface(
    color = StudioVoid,
    modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      Surface(color = StudioSurface, tonalElevation = 4.dp) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(onClick = onDismiss, modifier = Modifier.testTag("scene_creator_close")) {
            Icon(Icons.Default.Close, contentDescription = "Close Scene Creator", tint = RoseAlert)
          }
          Text(
            "Custom Scene Creator",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.weight(1f),
          )
          Button(
            onClick = {
              onSaveScene(draft.copy(name = draft.name.trim().ifBlank { "Custom Scene" }), true)
            },
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAudio, contentColor = StudioVoid),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.padding(end = 6.dp).testTag("scene_creator_save"),
          ) {
            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Save", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      }

      // Live 16:9 Scene Preview Canvas
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .padding(12.dp),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(draft.bgColorHex))
            .border(1.dp, StudioSurfaceHighest, RoundedCornerShape(14.dp))
            .pointerInput(Unit) {
              detectTransformGestures { _, pan, zoom, _ ->
                val w = size.width.coerceAtLeast(1).toFloat()
                val h = size.height.coerceAtLeast(1).toFloat()
                draft = draft.copy(
                  zoom = (draft.zoom * zoom).coerceIn(0.6f, 2.5f),
                  offsetX = (draft.offsetX + pan.x / w).coerceIn(-0.6f, 0.6f),
                  offsetY = (draft.offsetY + pan.y / h).coerceIn(-0.6f, 0.6f),
                )
              }
            },
          contentAlignment = Alignment.Center,
        ) {
          if (imgBitmap != null) {
            Image(
              bitmap = imgBitmap,
              contentDescription = draft.name,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                  scaleX = draft.zoom
                  scaleY = draft.zoom
                  translationX = draft.offsetX * size.width
                  translationY = draft.offsetY * size.height
                },
            )
          } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = CyanElectric, modifier = Modifier.size(32.dp))
              Text("Tap 'Pick Image' or choose a background color", fontSize = 11.sp, color = TextSecondary)
            }
          }
        }

        CanvasPositionControlsOverlay(
          targetLabel = "Scene",
          xValue = draft.offsetX,
          yValue = draft.offsetY,
          xRange = -0.6f..0.6f,
          yRange = -0.6f..0.6f,
          accentColor = CyanElectric,
          stepPresets = listOf("S" to 0.01f, "M" to 0.03f, "L" to 0.06f),
          testTagPrefix = "scene_canvas",
          onSetX = { nx -> draft = draft.copy(offsetX = nx.coerceIn(-0.6f, 0.6f)) },
          onSetY = { ny -> draft = draft.copy(offsetY = ny.coerceIn(-0.6f, 0.6f)) },
          onNudge = { dx, dy ->
            draft = draft.copy(
              offsetX = (draft.offsetX + dx).coerceIn(-0.6f, 0.6f),
              offsetY = (draft.offsetY + dy).coerceIn(-0.6f, 0.6f),
            )
          },
          onReset = { draft = draft.copy(offsetX = 0f, offsetY = 0f) },
        )
      }

      // Compact No-Scroll Bottom Controls
      Surface(color = StudioSurface, tonalElevation = 6.dp) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = draft.name,
            onValueChange = { draft = draft.copy(name = it) },
            label = { Text("Scene Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("scene_creator_name_input"),
          )

          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(
              onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
              colors = ButtonDefaults.buttonColors(containerColor = CyanElectric, contentColor = StudioVoid),
              modifier = Modifier.weight(1f).testTag("scene_creator_pick_image"),
            ) {
              Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(5.dp))
              Text(if (imgBitmap != null) "Change Image" else "Pick Image", fontSize = 11.sp)
            }
            if (imgBitmap != null) {
              IconButton(onClick = { draft = draft.copy(imagePath = null) }) {
                Icon(Icons.Default.Delete, contentDescription = "Remove Image", tint = RoseAlert)
              }
            }
            OutlinedButton(onClick = { draft = draft.copy(zoom = 1f, offsetX = 0f, offsetY = 0f) }) {
              Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
              Spacer(Modifier.width(4.dp))
              Text("Reset", fontSize = 10.sp)
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Color", fontSize = 10.sp, color = TextSecondary)
            SCENE_COLOR_SWATCHES.forEach { hex ->
              val sel = draft.bgColorHex == hex
              Box(
                modifier = Modifier
                  .size(if (sel) 28.dp else 24.dp)
                  .clip(CircleShape)
                  .background(Color(hex))
                  .border(if (sel) 2.dp else 1.dp, if (sel) CyanElectric else StudioSurfaceHighest, CircleShape)
                  .clickable { draft = draft.copy(bgColorHex = hex) },
              )
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Zoom", fontSize = 10.sp, color = TextSecondary, modifier = Modifier.width(36.dp))
            Slider(
              value = draft.zoom,
              onValueChange = { draft = draft.copy(zoom = it) },
              valueRange = 0.6f..2.5f,
              colors = SliderDefaults.colors(thumbColor = CyanElectric, activeTrackColor = CyanElectric),
              modifier = Modifier.weight(1f),
            )
            Text("${"%.2f".format(draft.zoom)}x", fontSize = 10.sp, color = CyanElectric, modifier = Modifier.width(36.dp))
          }
        }
      }
    }
  }
}
