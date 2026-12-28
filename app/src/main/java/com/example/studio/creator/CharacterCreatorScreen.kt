package com.example.studio.creator

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studio.model.BuiltInWheelStyle
import com.example.studio.model.CustomWheelAttachment
import com.example.studio.model.SpriteSlot
import com.example.studio.render.CustomVehicleRenderer
import com.example.ui.theme.AmberKeyframe
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldAudio
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletRig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.math.hypot
import kotlin.math.roundToInt

private val PillDark = Color(0xE8242A36)
private val DockBg = Color(0xFF0E131B)
private val BtnDark = Color(0xFF2B313E)

@Composable
fun CharacterCreatorScreen(
  initialCategory: CreatorCategory,
  importedDraftOverride: CreatorDraft? = null,
  onZipExported: (name: String, isVehicle: Boolean) -> Unit = { _, _ -> },
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val isVehicle = (importedDraftOverride?.category ?: initialCategory) == CreatorCategory.VEHICLE

  var draft by remember(initialCategory, importedDraftOverride) {
    mutableStateOf(importedDraftOverride ?: CreatorStorage.loadDraft(context, initialCategory))
  }
  val history = remember(initialCategory) { CreatorHistoryStack<CreatorDraft>(25) }
  var historyTick by remember { mutableIntStateOf(0) }

  var editMode by remember { mutableStateOf(CreatorEditMode.PNGS) }
  var activeTool by remember { mutableStateOf(CreatorTool.SIZE) }
  var nudgeStep by remember { mutableIntStateOf(1) }
  var animPreset by remember { mutableStateOf(CreatorAnimPreset.IDLE) }
  var isPlaying by remember { mutableStateOf(true) }
  var animTimeMs by remember { mutableLongStateOf(0L) }

  var showSkeleton by remember { mutableStateOf(true) }
  var showPngs by remember { mutableStateOf(true) }
  var showBaseSheet by remember { mutableStateOf(false) }
  var showAddBoneDialog by remember { mutableStateOf(false) }
  var showBgDialog by remember { mutableStateOf(false) }
  var showExportDialog by remember { mutableStateOf(false) }
  var pendingExportName by remember { mutableStateOf(draft.name) }
  var pendingExportFaceHasEyes by remember { mutableStateOf(draft.faceAlreadyHasEyes) }

  var selection by remember(initialCategory) {
    mutableStateOf<CreatorSelection>(
      if (isVehicle) CreatorSelection.Body else CreatorSelection.Part(SpriteSlot.HEAD),
    )
  }

  // Camera zoom & pan state (0.4x - 4.0x)
  var camZoom by remember { mutableFloatStateOf(1.0f) }
  var camPan by remember { mutableStateOf(Offset.Zero) }
  var canvasSize by remember { mutableStateOf(IntSize(1080, 1400)) }

  fun commitDraft(next: CreatorDraft, recordUndo: Boolean = true) {
    if (next == draft) return
    if (recordUndo) {
      history.push(draft)
      historyTick++
    }
    draft = next
  }

  // Auto-save local draft per category
  LaunchedEffect(draft) {
    delay(260L)
    withContext(Dispatchers.IO) { CreatorStorage.saveDraft(context, draft) }
  }

  // Animation clock
  LaunchedEffect(isPlaying) {
    val start = System.currentTimeMillis() - animTimeMs
    while (isPlaying) {
      animTimeMs = System.currentTimeMillis() - start
      delay(24L)
    }
  }

  val exportZipLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/zip"),
  ) { uri: Uri? ->
    if (uri == null) return@rememberLauncherForActivityResult
    val name = pendingExportName
    val hideEyes = pendingExportFaceHasEyes
    scope.launch {
      val result = withContext(Dispatchers.IO) {
        context.contentResolver.openOutputStream(uri)?.use { os ->
          if (draft.category == CreatorCategory.VEHICLE) {
            CreatorStorage.exportVehicleZip(draft.vehicle, name, os)
          } else {
            CreatorStorage.exportCharacterZipV4(draft, name, hideEyes, os)
          }
        } ?: Result.failure(IllegalStateException("Could not open output file."))
      }
      result.onSuccess {
        Toast.makeText(context, "Exported: $name.zip", Toast.LENGTH_SHORT).show()
        onZipExported(name, draft.category == CreatorCategory.VEHICLE)
      }.onFailure { err ->
        Toast.makeText(context, err.message ?: "Export failed", Toast.LENGTH_LONG).show()
      }
    }
  }

  // Zero-permission Photo Picker for uploading transparent PNGs
  val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri == null) return@rememberLauncherForActivityResult
    scope.launch {
      val path = withContext(Dispatchers.IO) { CreatorStorage.importImageFromUri(context, uri, "cr") }
      if (path == null) {
        Toast.makeText(context, "Could not load PNG", Toast.LENGTH_SHORT).show()
        return@launch
      }
      when (val sel = selection) {
        is CreatorSelection.Part -> commitDraft(draft.withUpdatedPart(sel.slot) { it.copy(imagePath = path, visible = true) })
        is CreatorSelection.CustomBone -> commitDraft(
          draft.copy(customBones = draft.customBones.map { if (it.id == sel.id) it.copy(imagePath = path, visible = true) else it }),
        )
        is CreatorSelection.Body -> commitDraft(draft.copy(vehicle = draft.vehicle.copy(bodyImagePath = path)))
        is CreatorSelection.Rotor -> commitDraft(draft.copy(vehicle = draft.vehicle.copy(rotorImagePath = path)))
        is CreatorSelection.Wheel -> commitDraft(
          draft.copy(
            vehicle = draft.vehicle.copy(
              wheels = draft.vehicle.wheels.map { if (it.id == sel.id) it.copy(style = BuiltInWheelStyle.CUSTOM_PNG, customImagePath = path) else it },
            ),
          ),
        )
        is CreatorSelection.Bone -> {
          val slot = sel.bone.standardBoneId?.let { b -> draft.activeSlots().firstOrNull { it.boneId == b } }
          if (slot != null) {
            commitDraft(draft.withUpdatedPart(slot) { it.copy(imagePath = path, visible = true) })
            selection = CreatorSelection.Part(slot)
          }
        }
      }
    }
  }

  BackHandler { onDismiss() }

  // Readout values for X/Y overlaid sliders
  val xValInt: Int = when (val sel = selection) {
    is CreatorSelection.Part -> {
      val p = draft.partFor(sel.slot)
      if (activeTool == CreatorTool.PIVOT) ((p.pivotX - 0.5f) * 100f).roundToInt() else (p.offsetXNorm * 100f).roundToInt()
    }
    is CreatorSelection.Bone -> (draft.boneRotations[sel.bone] ?: 0f).roundToInt()
    is CreatorSelection.CustomBone -> ((draft.customBones.firstOrNull { it.id == sel.id }?.offsetXNorm ?: 0f) * 100f).roundToInt()
    is CreatorSelection.Wheel -> ((draft.vehicle.wheels.firstOrNull { it.id == sel.id }?.xNorm ?: 0.5f) * 100f - 50f).roundToInt()
    is CreatorSelection.Rotor -> (draft.vehicle.rotorXNorm * 100f - 50f).roundToInt()
    is CreatorSelection.Body -> 0
  }
  val yValInt: Int = when (val sel = selection) {
    is CreatorSelection.Part -> {
      val p = draft.partFor(sel.slot)
      if (activeTool == CreatorTool.PIVOT) ((p.pivotY - 0.5f) * 100f).roundToInt() else (p.offsetYNorm * 100f).roundToInt()
    }
    is CreatorSelection.Bone -> (((draft.boneScales[sel.bone] ?: 1.0f) - 1.0f) * 100f).roundToInt()
    is CreatorSelection.CustomBone -> ((draft.customBones.firstOrNull { it.id == sel.id }?.offsetYNorm ?: 0f) * 100f).roundToInt()
    is CreatorSelection.Wheel -> ((draft.vehicle.wheels.firstOrNull { it.id == sel.id }?.yNorm ?: 0.85f) * 100f - 50f).roundToInt()
    is CreatorSelection.Rotor -> (draft.vehicle.rotorYNorm * 100f - 50f).roundToInt()
    is CreatorSelection.Body -> 0
  }

  fun nudgeActive(dxUnits: Int, dyUnits: Int) {
    val s = nudgeStep.toFloat()
    val dNorm = 0.004f * s
    when (val sel = selection) {
      is CreatorSelection.Part -> commitDraft(
        draft.withUpdatedPart(sel.slot) { p ->
          when (activeTool) {
            CreatorTool.PIVOT -> p.copy(
              pivotX = (p.pivotX + dxUnits * 0.01f * s).coerceIn(0f, 1f),
              pivotY = (p.pivotY + dyUnits * 0.01f * s).coerceIn(0f, 1f),
            )
            CreatorTool.SIZE -> p.copy(scale = (p.scale + (dxUnits - dyUnits) * 0.02f * s).coerceIn(0.15f, 12f))
            CreatorTool.ROTATE -> p.copy(rotationDeg = wrapCreatorDeg(p.rotationDeg + (dxUnits - dyUnits) * s))
            CreatorTool.LAYER -> p.copy(layerOffset = (p.layerOffset + (dxUnits - dyUnits)).coerceIn(-30, 30))
            CreatorTool.MOVE -> p.copy(offsetXNorm = p.offsetXNorm + dxUnits * dNorm, offsetYNorm = p.offsetYNorm + dyUnits * dNorm)
          }
        },
      )
      is CreatorSelection.Bone -> {
        val next = draft
          .withBoneRotation(sel.bone, (draft.boneRotations[sel.bone] ?: 0f) + dxUnits * s)
          .withBoneScale(sel.bone, (draft.boneScales[sel.bone] ?: 1f) - dyUnits * 0.015f * s)
        commitDraft(next)
      }
      is CreatorSelection.CustomBone -> commitDraft(
        draft.copy(
          customBones = draft.customBones.map { cb ->
            if (cb.id != sel.id) cb else cb.copy(
              offsetXNorm = cb.offsetXNorm + dxUnits * dNorm,
              offsetYNorm = cb.offsetYNorm + dyUnits * dNorm,
            )
          },
        ),
      )
      is CreatorSelection.Wheel -> commitDraft(
        draft.copy(
          vehicle = draft.vehicle.copy(
            wheels = draft.vehicle.wheels.map { w ->
              if (w.id != sel.id) w else w.copy(
                xNorm = (w.xNorm + dxUnits * 0.005f * s).coerceIn(0f, 1f),
                yNorm = (w.yNorm + dyUnits * 0.005f * s).coerceIn(0f, 1f),
              )
            },
          ),
        ),
      )
      is CreatorSelection.Rotor -> commitDraft(
        draft.copy(
          vehicle = draft.vehicle.copy(
            rotorXNorm = (draft.vehicle.rotorXNorm + dxUnits * 0.005f * s).coerceIn(0f, 1f),
            rotorYNorm = (draft.vehicle.rotorYNorm + dyUnits * 0.005f * s).coerceIn(0f, 1f),
          ),
        ),
      )
      is CreatorSelection.Body -> Unit
    }
  }

  fun resetActive() {
    when (val sel = selection) {
      is CreatorSelection.Part -> {
        val (dx, dy) = sel.slot.defaultPivot()
        commitDraft(
          draft.withUpdatedPart(sel.slot) {
            it.copy(offsetXNorm = 0f, offsetYNorm = 0f, scale = 1f, rotationDeg = 0f, pivotX = dx, pivotY = dy, layerOffset = 0, flipH = false)
          },
        )
      }
      is CreatorSelection.Bone -> commitDraft(draft.withBoneScale(sel.bone, 1f).withBoneRotation(sel.bone, 0f))
      is CreatorSelection.CustomBone -> commitDraft(
        draft.copy(customBones = draft.customBones.map { if (it.id == sel.id) it.copy(offsetXNorm = 0f, offsetYNorm = 0f, scale = 1f, angleDeg = 0f) else it }),
      )
      is CreatorSelection.Body -> commitDraft(draft.copy(vehicle = draft.vehicle.copy(bodyScale = 1f)))
      is CreatorSelection.Rotor -> commitDraft(draft.copy(vehicle = draft.vehicle.copy(rotorXNorm = 0.5f, rotorYNorm = 0.16f, rotorScale = 0.45f)))
      is CreatorSelection.Wheel -> commitDraft(draft.copy(vehicle = draft.vehicle.copy(wheels = draft.vehicle.wheels.map { if (it.id == sel.id) it.copy(radiusNorm = 0.16f, spinMultiplier = 1f) else it })))
    }
  }

  val bgColor = Color(draft.bgColorHex)
  val charHeightPx = (canvasSize.height * 0.64f).coerceAtLeast(220f)
  val baseAnchorX = canvasSize.width * 0.5f
  val baseAnchorY = canvasSize.height * 0.86f
  val solvedRig = remember(draft, animPreset, animTimeMs, canvasSize) {
    CreatorRigMath.solveRig(draft, baseAnchorX, baseAnchorY, charHeightPx, animPreset, animTimeMs)
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(DockBg)
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars),
  ) {
    // ===== FULL-HEIGHT LIVE PREVIEW CANVAS =====
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f)
        .background(if (draft.bgMode == CreatorBgMode.SOLID) bgColor else Color(0xFF1E293B))
        .onSizeChanged { canvasSize = it },
    ) {
      Canvas(
        modifier = Modifier
          .fillMaxSize()
          .testTag("creator_live_canvas")
          .pointerInput(draft.category, editMode, activeTool, camZoom, camPan, solvedRig) {
            awaitEachGesture {
              awaitFirstDown(requireUnconsumed = false)
              var pushedUndo = false
              do {
                val event = awaitPointerEvent()
                val pressed = event.changes.filter { it.pressed }
                if (pressed.size >= 2) {
                  val z = event.calculateZoom()
                  val p = event.calculatePan()
                  if (z != 1f || p != Offset.Zero) {
                    camZoom = (camZoom * z).coerceIn(0.4f, 4.0f)
                    camPan += p
                    event.changes.forEach { it.consume() }
                  }
                } else if (pressed.size == 1) {
                  val ch = pressed[0]
                  val screenDelta = ch.position - ch.previousPosition
                  if (screenDelta == Offset.Zero) continue
                  val cx = size.width / 2f
                  val cy = size.height / 2f
                  val wx = (ch.position.x - cx - camPan.x) / camZoom + cx
                  val wy = (ch.position.y - cy - camPan.y) / camZoom + cy
                  val dwx = screenDelta.x / camZoom
                  val dwy = screenDelta.y / camZoom

                  if (!pushedUndo) {
                    history.push(draft)
                    historyTick++
                    pushedUndo = true
                  }
                  if (draft.category == CreatorCategory.VEHICLE) {
                    when (val sel = selection) {
                      is CreatorSelection.Wheel -> draft = draft.copy(
                        vehicle = draft.vehicle.copy(
                          wheels = draft.vehicle.wheels.map { w ->
                            if (w.id != sel.id) w else w.copy(
                              xNorm = (w.xNorm + dwx / (canvasSize.width * 0.6f).coerceAtLeast(1f)).coerceIn(0f, 1f),
                              yNorm = (w.yNorm + dwy / (canvasSize.height * 0.45f).coerceAtLeast(1f)).coerceIn(0f, 1f),
                            )
                          },
                        ),
                      )
                      is CreatorSelection.Rotor -> draft = draft.copy(
                        vehicle = draft.vehicle.copy(
                          rotorXNorm = (draft.vehicle.rotorXNorm + dwx / (canvasSize.width * 0.6f).coerceAtLeast(1f)).coerceIn(0f, 1f),
                          rotorYNorm = (draft.vehicle.rotorYNorm + dwy / (canvasSize.height * 0.45f).coerceAtLeast(1f)).coerceIn(0f, 1f),
                        ),
                      )
                      else -> Unit
                    }
                  } else {
                    when (val sel = selection) {
                      is CreatorSelection.Bone -> {
                        val b = solvedRig.bones[sel.bone]
                        if (b != null) {
                          draft = CreatorRigMath.solveBoneFromEndpoint(draft, sel.bone, solvedRig, wx, wy)
                        }
                      }
                      is CreatorSelection.CustomBone -> {
                        val bw = solvedRig.customBones[sel.id]
                        if (bw != null) {
                          val newLen = (hypot(wx - bw.startX, wy - bw.startY) / charHeightPx).coerceIn(0.05f, 0.65f)
                          val newAng = Math.toDegrees(kotlin.math.atan2((wx - bw.startX).toDouble(), (wy - bw.startY).toDouble())).toFloat()
                          draft = draft.copy(
                            customBones = draft.customBones.map { if (it.id == sel.id) it.copy(lengthNorm = newLen, angleDeg = newAng) else it },
                          )
                        }
                      }
                      is CreatorSelection.Part -> {
                        draft = draft.withUpdatedPart(sel.slot) { p ->
                          if (activeTool == CreatorTool.PIVOT) {
                            p.copy(
                              pivotX = (p.pivotX + dwx / (charHeightPx * 0.35f)).coerceIn(0f, 1f),
                              pivotY = (p.pivotY + dwy / (charHeightPx * 0.35f)).coerceIn(0f, 1f),
                            )
                          } else {
                            p.copy(
                              offsetXNorm = p.offsetXNorm + dwx / (charHeightPx * 0.45f),
                              offsetYNorm = p.offsetYNorm + dwy / (charHeightPx * 0.45f),
                            )
                          }
                        }
                      }
                      else -> Unit
                    }
                  }
                  ch.consume()
                }
              } while (event.changes.any { it.pressed })
            }
          }
          .pointerInput(draft, editMode, camZoom, camPan, solvedRig) {
            detectTapGestures { pos ->
              if (draft.category == CreatorCategory.VEHICLE) return@detectTapGestures
              val cx = size.width / 2f
              val cy = size.height / 2f
              val wx = (pos.x - cx - camPan.x) / camZoom + cx
              val wy = (pos.y - cy - camPan.y) / camZoom + cy
              if (editMode == CreatorEditMode.BONES) {
                CreatorRigMath.hitTestBone(solvedRig, wx, wy, 36f / camZoom)?.let { selection = it }
              } else {
                CreatorRigMath.hitTestPart(draft, solvedRig, wx, wy)?.let { selection = CreatorSelection.Part(it) }
              }
            }
          },
      ) {
        // Optional transparency checkerboards
        if (draft.bgMode == CreatorBgMode.CHECKER_DARK || draft.bgMode == CreatorBgMode.CHECKER_LIGHT) {
          val cell = 28f
          val c1 = if (draft.bgMode == CreatorBgMode.CHECKER_DARK) Color(0xFF1E293B) else Color(0xFFE2E8F0)
          val c2 = if (draft.bgMode == CreatorBgMode.CHECKER_DARK) Color(0xFF0F172A) else Color(0xFFFFFFFF)
          val cols = (size.width / cell).toInt() + 1
          val rows = (size.height / cell).toInt() + 1
          for (r in 0..rows) for (c in 0..cols) {
            drawRect(if ((r + c) % 2 == 0) c1 else c2, Offset(c * cell, r * cell), Size(cell, cell))
          }
        }

        val nc = drawContext.canvas.nativeCanvas
        nc.save()
        val cx = size.width / 2f
        val cy = size.height / 2f
        nc.translate(cx + camPan.x, cy + camPan.y)
        nc.scale(camZoom, camZoom)
        nc.translate(-cx, -cy)

        if (draft.category == CreatorCategory.VEHICLE) {
          nc.translate(size.width * 0.5f, size.height * 0.72f)
          val spin = if (isPlaying) animTimeMs * 0.28f else 0f
          CustomVehicleRenderer.drawCustomVehicle(
            canvas = nc,
            vehicle = draft.vehicle,
            baseUnitPx = size.height * 0.26f,
            wheelSpinDeg = spin,
            rotorSpinDeg = spin * 1.4f,
            timeMs = animTimeMs,
            highlightWheelId = (selection as? CreatorSelection.Wheel)?.id,
            showGuides = showSkeleton,
          )
        } else {
          CreatorRigMath.drawRigAndParts(
            canvas = nc,
            draft = draft,
            rig = solvedRig,
            showPngs = showPngs,
            showSkeleton = showSkeleton,
            selection = selection,
          )
        }
        nc.restore()
      }

      // ===== TOP HORIZONTAL X SLIDER (MATCHES SCREENSHOT) =====
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = PillDark,
        modifier = Modifier
          .align(Alignment.TopCenter)
          .padding(horizontal = 14.dp, vertical = 10.dp)
          .fillMaxWidth()
          .height(44.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text("X", color = AmberKeyframe, fontSize = 14.sp, fontWeight = FontWeight.Bold)
          AmberAxisTrack(
            value = xValInt.coerceIn(-100, 100) / 100f,
            horizontal = true,
            onDelta = { delta ->
              val step = (delta * 80f).roundToInt()
              if (step != 0) nudgeActive(step, 0)
            },
            modifier = Modifier.weight(1f).fillMaxHeight(),
          )
          Text(xValInt.toString(), color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(34.dp))
        }
      }

      // ===== RIGHT VERTICAL Y SLIDER (MATCHES SCREENSHOT) =====
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = PillDark,
        modifier = Modifier
          .align(Alignment.CenterEnd)
          .padding(end = 10.dp, top = 62.dp, bottom = 14.dp)
          .width(44.dp)
          .fillMaxHeight(),
      ) {
        Column(
          modifier = Modifier.fillMaxSize().padding(vertical = 12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text("Y", color = AmberKeyframe, fontSize = 14.sp, fontWeight = FontWeight.Bold)
          AmberAxisTrack(
            value = yValInt.coerceIn(-100, 100) / 100f,
            horizontal = false,
            onDelta = { delta ->
              val step = (delta * 80f).roundToInt()
              if (step != 0) nudgeActive(0, step)
            },
            modifier = Modifier.weight(1f).fillMaxWidth(),
          )
          Text(yValInt.toString(), color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
      }

      // ===== LEFT ICON-ONLY FLOATING TOOLBAR (6 BUTTONS MATCHING SCREENSHOT) =====
      Column(
        modifier = Modifier
          .align(Alignment.CenterStart)
          .padding(start = 10.dp, top = 60.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        FloatingToolIcon(
          icon = Icons.Default.Hub,
          contentDescription = "Toggle Skeleton",
          tint = if (showSkeleton) CyanElectric else TextSecondary,
          borderColor = if (showSkeleton) CyanElectric else StudioBorder,
          testTag = "creator_toggle_skeleton",
        ) { showSkeleton = !showSkeleton }

        FloatingToolIcon(
          icon = Icons.Default.Image,
          contentDescription = "Toggle PNGs",
          tint = if (showPngs) AmberKeyframe else TextSecondary,
          borderColor = if (showPngs) AmberKeyframe else StudioBorder,
          testTag = "creator_toggle_pngs",
        ) { showPngs = !showPngs }

        val canUndo = historyTick >= 0 && history.canUndo
        FloatingToolIcon(
          icon = Icons.AutoMirrored.Filled.Undo,
          contentDescription = "Undo",
          tint = if (canUndo) TextPrimary else TextSecondary.copy(alpha = 0.4f),
          borderColor = StudioBorder,
          testTag = "creator_undo",
        ) {
          history.undo(draft)?.let { draft = it; historyTick++ }
        }

        val canRedo = historyTick >= 0 && history.canRedo
        FloatingToolIcon(
          icon = Icons.AutoMirrored.Filled.Redo,
          contentDescription = "Redo",
          tint = if (canRedo) TextPrimary else TextSecondary.copy(alpha = 0.4f),
          borderColor = StudioBorder,
          testTag = "creator_redo",
        ) {
          history.redo(draft)?.let { draft = it; historyTick++ }
        }

        FloatingToolIcon(
          icon = Icons.Default.Palette,
          contentDescription = "Background Color",
          tint = TextPrimary,
          borderColor = StudioBorder,
          testTag = "creator_bg_picker",
        ) { showBgDialog = true }

        FloatingToolIcon(
          icon = Icons.Default.Archive,
          contentDescription = "Export ZIP",
          tint = EmeraldAudio,
          borderColor = EmeraldAudio,
          testTag = "creator_export_zip",
        ) {
          pendingExportName = draft.name
          pendingExportFaceHasEyes = draft.faceAlreadyHasEyes
          showExportDialog = true
        }
      }

      // Subtle close button (top-left under X pill if needed — compact pill)
      Surface(
        shape = CircleShape,
        color = PillDark,
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(start = 10.dp, top = 62.dp)
          .minimumInteractiveComponentSize()
          .size(34.dp)
          .clip(CircleShape)
          .testTag("creator_close_btn")
          .clickable { onDismiss() },
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(Icons.Default.Close, contentDescription = "Close Creator", tint = TextSecondary, modifier = Modifier.size(16.dp))
        }
      }
    }

    // ===== BOTTOM DOCK (MATCHES SCREENSHOT) =====
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(DockBg)
        .padding(horizontal = 8.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // Contextual Warning Toggle when HEAD has a PNG
      if (!isVehicle && draft.headHasPng()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(AmberKeyframe.copy(alpha = 0.14f))
            .border(1.dp, AmberKeyframe.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            "Face already has eyes — hide separate EYES slot",
            color = AmberKeyframe,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
          )
          Switch(
            checked = draft.faceAlreadyHasEyes,
            onCheckedChange = { commitDraft(draft.copy(faceAlreadyHasEyes = it)) },
            modifier = Modifier.testTag("creator_face_has_eyes_toggle"),
          )
        }
      }

      // Row 1: Play/Pause + Live Animation Chips
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        IconButton(onClick = { isPlaying = !isPlaying }, modifier = Modifier.testTag("creator_play_toggle")) {
          Icon(
            if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = if (isPlaying) "Pause" else "Play",
            tint = EmeraldAudio,
            modifier = Modifier.size(22.dp),
          )
        }
        if (isVehicle) {
          DockPill("Drive", active = isPlaying, accent = EmeraldAudio) { isPlaying = !isPlaying }
          DockPill("Reset View", active = false, accent = CyanElectric) { camZoom = 1f; camPan = Offset.Zero }
        } else {
          CreatorAnimPreset.entries.forEach { preset ->
            DockPill(
              label = preset.label,
              active = animPreset == preset,
              accent = EmeraldAudio,
              testTag = "creator_anim_${preset.name.lowercase()}",
            ) { animPreset = preset }
          }
        }
      }

      // Row 2: Selector Strip (Base, +Bone, Bones/PNGs toggle, Chips)
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        if (isVehicle) {
          DockPill("Body", active = selection is CreatorSelection.Body, accent = CyanElectric) { selection = CreatorSelection.Body }
          DockPill("Rotor", active = selection is CreatorSelection.Rotor, accent = VioletRig) { selection = CreatorSelection.Rotor }
          DockPill("+ Wheel", active = false, accent = EmeraldAudio, icon = Icons.Default.Add) {
            val w = CustomWheelAttachment(label = "W${draft.vehicle.wheels.size + 1}", xNorm = 0.5f, yNorm = 0.85f, radiusNorm = 0.16f)
            commitDraft(draft.copy(vehicle = draft.vehicle.copy(wheels = draft.vehicle.wheels + w)))
            selection = CreatorSelection.Wheel(w.id)
          }
          draft.vehicle.wheels.forEach { w ->
            DockPill(w.label, active = (selection as? CreatorSelection.Wheel)?.id == w.id, accent = AmberKeyframe) {
              selection = CreatorSelection.Wheel(w.id)
            }
          }
        } else {
          DockPill("Base", active = showBaseSheet, accent = CyanElectric, icon = Icons.Default.Tune, testTag = "creator_base_btn") { showBaseSheet = true }
          DockPill("+ Bone", active = false, accent = VioletRig, icon = Icons.Default.Add, testTag = "creator_add_bone_btn") { showAddBoneDialog = true }
          DockPill(
            label = if (editMode == CreatorEditMode.BONES) "PNGs" else "Bones",
            active = editMode == CreatorEditMode.BONES,
            accent = CyanElectric,
            testTag = "creator_mode_toggle",
          ) {
            editMode = if (editMode == CreatorEditMode.BONES) CreatorEditMode.PNGS else CreatorEditMode.BONES
            if (editMode == CreatorEditMode.BONES) selection = CreatorSelection.Bone(CreatorBoneKey.HEAD)
            else selection = CreatorSelection.Part(SpriteSlot.HEAD)
          }
          if (editMode == CreatorEditMode.BONES) {
            CreatorBoneKey.entries.forEach { bk ->
              DockPill(bk.label, active = (selection as? CreatorSelection.Bone)?.bone == bk, accent = CyanElectric) {
                selection = CreatorSelection.Bone(bk)
              }
            }
          } else {
            draft.activeSlots().forEach { slot ->
              DockPill(
                label = slot.label.substringBefore(" /").substringBefore(" ("),
                active = (selection as? CreatorSelection.Part)?.slot == slot,
                accent = AmberKeyframe,
              ) { selection = CreatorSelection.Part(slot) }
            }
          }
          draft.customBones.forEach { cb ->
            DockPill("★ ${cb.name}", active = (selection as? CreatorSelection.CustomBone)?.id == cb.id, accent = VioletRig) {
              selection = CreatorSelection.CustomBone(cb.id)
            }
          }
        }
      }

      if (isVehicle) {
        when (val sel = selection) {
          is CreatorSelection.Wheel -> {
            val wheel = draft.vehicle.wheels.firstOrNull { it.id == sel.id }
            if (wheel != null) {
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                BuiltInWheelStyle.entries.forEach { st ->
                  DockPill(
                    label = st.label,
                    active = wheel.style == st,
                    accent = AmberKeyframe,
                    testTag = "creator_wheel_style_${st.name.lowercase()}",
                  ) {
                    commitDraft(
                      draft.copy(
                        vehicle = draft.vehicle.copy(
                          wheels = draft.vehicle.wheels.map { if (it.id == wheel.id) it.copy(style = st) else it },
                        ),
                      ),
                    )
                  }
                }
                DockPill(
                  label = if (wheel.inFrontOfBody) "Front" else "Behind",
                  active = !wheel.inFrontOfBody,
                  accent = CyanElectric,
                  testTag = "creator_wheel_layer_toggle",
                ) {
                  commitDraft(
                    draft.copy(
                      vehicle = draft.vehicle.copy(
                        wheels = draft.vehicle.wheels.map { if (it.id == wheel.id) it.copy(inFrontOfBody = !it.inFrontOfBody) else it },
                      ),
                    ),
                  )
                }
                DockPill(
                  label = "Spin ${String.format("%.1fx", wheel.spinMultiplier)}",
                  active = false,
                  accent = VioletRig,
                  testTag = "creator_wheel_spin_btn",
                ) {
                  val steps = listOf(0.5f, 1.0f, 1.5f, 2.0f, 3.0f, -1.0f)
                  val nextIdx = (steps.indexOfFirst { kotlin.math.abs(it - wheel.spinMultiplier) < 0.05f } + 1) % steps.size
                  commitDraft(
                    draft.copy(
                      vehicle = draft.vehicle.copy(
                        wheels = draft.vehicle.wheels.map { if (it.id == wheel.id) it.copy(spinMultiplier = steps[nextIdx]) else it },
                      ),
                    ),
                  )
                }
              }
            }
          }
          is CreatorSelection.Rotor -> {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              DockPill(
                label = "Rotor Spin ${String.format("%.1fx", draft.vehicle.rotorSpinSpeed)}",
                active = draft.vehicle.rotorSpinSpeed != 0f,
                accent = VioletRig,
                testTag = "creator_rotor_spin_btn",
              ) {
                val steps = listOf(0f, 0.5f, 1.0f, 1.5f, 2.5f, 4.0f)
                val nextIdx = (steps.indexOfFirst { kotlin.math.abs(it - draft.vehicle.rotorSpinSpeed) < 0.05f } + 1) % steps.size
                commitDraft(draft.copy(vehicle = draft.vehicle.copy(rotorSpinSpeed = steps[nextIdx])))
              }
            }
          }
          else -> Unit
        }
      }

      // Row 3: Thick Amber Active-Tool Slider (MATCHES SCREENSHOT)
      val (sliderNorm, sliderReadout, onSliderChange) = buildToolSliderSpec(draft, selection, activeTool) { next ->
        commitDraft(next, recordUndo = false)
      }
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(38.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(Color(0xFF1A1F2B))
          .border(1.2.dp, AmberKeyframe, RoundedCornerShape(10.dp))
          .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        AmberBarSlider(value = sliderNorm, onChange = onSliderChange, modifier = Modifier.weight(1f).fillMaxHeight())
        Text(sliderReadout, color = AmberKeyframe, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(50.dp))
      }

      // Row 4: Tool Pills + Fixed Emerald Upload PNG Button
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          DockPill("${nudgeStep}x", active = false, accent = CyanElectric, testTag = "creator_nudge_step") {
            nudgeStep = when (nudgeStep) { 1 -> 5; 5 -> 10; else -> 1 }
          }
          CreatorTool.entries.forEach { tool ->
            DockPill(
              label = tool.label,
              active = activeTool == tool,
              accent = AmberKeyframe,
              testTag = "creator_tool_${tool.name.lowercase()}",
            ) { activeTool = tool }
          }
          // Flip H
          DockPill("Flip H", active = false, accent = CyanElectric, icon = Icons.Default.Flip) {
            when (val sel = selection) {
              is CreatorSelection.Part -> commitDraft(draft.withUpdatedPart(sel.slot) { it.copy(flipH = !it.flipH) })
              is CreatorSelection.CustomBone -> commitDraft(draft.copy(customBones = draft.customBones.map { if (it.id == sel.id) it.copy(flipH = !it.flipH) else it }))
              else -> Unit
            }
          }
          // Visibility Toggle
          val selVis = when (val sel = selection) {
            is CreatorSelection.Part -> draft.partFor(sel.slot).visible
            is CreatorSelection.CustomBone -> draft.customBones.firstOrNull { it.id == sel.id }?.visible ?: true
            else -> true
          }
          DockPill(
            label = if (selVis) "Hide" else "Show",
            active = !selVis,
            accent = CyanElectric,
            icon = if (selVis) Icons.Default.VisibilityOff else Icons.Default.Visibility,
          ) {
            when (val sel = selection) {
              is CreatorSelection.Part -> commitDraft(draft.withUpdatedPart(sel.slot) { it.copy(visible = !it.visible) })
              is CreatorSelection.CustomBone -> commitDraft(draft.copy(customBones = draft.customBones.map { if (it.id == sel.id) it.copy(visible = !it.visible) else it }))
              else -> Unit
            }
          }
          // Clear PNG / Delete Wheel
          DockPill(
            label = if (selection is CreatorSelection.Wheel) "Del Wheel" else "Clear PNG",
            active = false,
            accent = RoseAlert,
            icon = Icons.Default.DeleteOutline,
          ) {
            when (val sel = selection) {
              is CreatorSelection.Part -> commitDraft(draft.withUpdatedPart(sel.slot) { it.copy(imagePath = null) })
              is CreatorSelection.CustomBone -> commitDraft(draft.copy(customBones = draft.customBones.map { if (it.id == sel.id) it.copy(imagePath = null) else it }))
              is CreatorSelection.Body -> commitDraft(draft.copy(vehicle = draft.vehicle.copy(bodyImagePath = "")))
              is CreatorSelection.Rotor -> commitDraft(draft.copy(vehicle = draft.vehicle.copy(rotorImagePath = null)))
              is CreatorSelection.Wheel -> {
                commitDraft(draft.copy(vehicle = draft.vehicle.copy(wheels = draft.vehicle.wheels.filterNot { it.id == sel.id })))
                selection = CreatorSelection.Body
              }
              else -> Unit
            }
          }
        }
        // Emerald Upload PNG CTA
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(EmeraldAudio)
            .testTag("creator_upload_png_btn")
            .clickable { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        ) {
          Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Upload PNG", tint = StudioVoid, modifier = Modifier.size(22.dp))
        }
      }

      // Row 5: Icon-Only Fine Nudge Bar (Left, Up, Down, Right, Reset)
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = { nudgeActive(-1, 0) }, modifier = Modifier.testTag("nudge_left")) {
          Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Left", tint = CyanElectric, modifier = Modifier.size(26.dp))
        }
        IconButton(onClick = { nudgeActive(0, -1) }, modifier = Modifier.testTag("nudge_up")) {
          Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up", tint = CyanElectric, modifier = Modifier.size(26.dp))
        }
        IconButton(onClick = { nudgeActive(0, 1) }, modifier = Modifier.testTag("nudge_down")) {
          Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down", tint = CyanElectric, modifier = Modifier.size(26.dp))
        }
        IconButton(onClick = { nudgeActive(1, 0) }, modifier = Modifier.testTag("nudge_right")) {
          Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Right", tint = CyanElectric, modifier = Modifier.size(26.dp))
        }
        IconButton(onClick = { resetActive() }, modifier = Modifier.testTag("nudge_reset")) {
          Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = TextPrimary, modifier = Modifier.size(22.dp))
        }
      }
    }
  }

  if (showBaseSheet) {
    CreatorBaseSheet(
      draft = draft,
      onSelectPart = { selection = CreatorSelection.Part(it); editMode = CreatorEditMode.PNGS },
      onToggleVisibility = { s -> commitDraft(draft.withUpdatedPart(s) { it.copy(visible = !it.visible) }) },
      onToggleFullArmL = { commitDraft(draft.withFullArmL(it)) },
      onToggleFullArmR = { commitDraft(draft.withFullArmR(it)) },
      onToggleFullLegL = { commitDraft(draft.withFullLegL(it)) },
      onToggleFullLegR = { commitDraft(draft.withFullLegR(it)) },
      onSelectCustomBone = { id -> selection = CreatorSelection.CustomBone(id) },
      onDeleteCustomBone = { id ->
        commitDraft(draft.deleteCustomBoneSafe(id))
        if ((selection as? CreatorSelection.CustomBone)?.id == id) selection = CreatorSelection.Part(SpriteSlot.HEAD)
      },
      onOpenAddBone = { showBaseSheet = false; showAddBoneDialog = true },
      onDismiss = { showBaseSheet = false },
    )
  }

  if (showAddBoneDialog) {
    CreatorAddBoneDialog(
      existingCustomBones = draft.customBones,
      onAdd = { cb ->
        commitDraft(draft.copy(customBones = draft.customBones + cb))
        selection = CreatorSelection.CustomBone(cb.id)
        showAddBoneDialog = false
      },
      onDismiss = { showAddBoneDialog = false },
    )
  }

  if (showBgDialog) {
    CreatorBackgroundDialog(
      currentMode = draft.bgMode,
      currentColorHex = draft.bgColorHex,
      onApply = { m, hex -> commitDraft(draft.copy(bgMode = m, bgColorHex = hex)); showBgDialog = false },
      onDismiss = { showBgDialog = false },
    )
  }

  if (showExportDialog) {
    CreatorExportDialog(
      initialName = draft.name,
      isVehicle = draft.category == CreatorCategory.VEHICLE,
      headHasPng = draft.headHasPng(),
      initialFaceHasEyes = draft.faceAlreadyHasEyes,
      onConfirmExport = { name, hideEyes ->
        pendingExportName = name
        pendingExportFaceHasEyes = hideEyes
        commitDraft(draft.copy(name = name, faceAlreadyHasEyes = hideEyes))
        showExportDialog = false
        val safe = name.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "pack" }
        exportZipLauncher.launch("${safe}.zip")
      },
      onDismiss = { showExportDialog = false },
    )
  }
}

private data class ToolSliderSpec(val norm: Float, val readout: String, val onChange: (Float) -> Unit)

private fun buildToolSliderSpec(
  draft: CreatorDraft,
  selection: CreatorSelection,
  tool: CreatorTool,
  update: (CreatorDraft) -> Unit,
): ToolSliderSpec = when (selection) {
  is CreatorSelection.Part -> {
    val p = draft.partFor(selection.slot)
    when (tool) {
      CreatorTool.SIZE -> ToolSliderSpec(
        norm = ((p.scale - 0.15f) / 3.85f).coerceIn(0f, 1f),
        readout = String.format("%.2fx", p.scale),
        onChange = { v -> update(draft.withUpdatedPart(selection.slot) { it.copy(scale = 0.15f + v * 3.85f) }) },
      )
      CreatorTool.ROTATE -> ToolSliderSpec(
        norm = ((p.rotationDeg + 180f) / 360f).coerceIn(0f, 1f),
        readout = "${p.rotationDeg.roundToInt()}°",
        onChange = { v -> update(draft.withUpdatedPart(selection.slot) { it.copy(rotationDeg = v * 360f - 180f) }) },
      )
      CreatorTool.LAYER -> ToolSliderSpec(
        norm = ((p.layerOffset + 20) / 40f).coerceIn(0f, 1f),
        readout = "L ${p.layerOffset}",
        onChange = { v -> update(draft.withUpdatedPart(selection.slot) { it.copy(layerOffset = (v * 40f - 20f).roundToInt()) }) },
      )
      CreatorTool.PIVOT -> ToolSliderSpec(
        norm = p.pivotY.coerceIn(0f, 1f),
        readout = "${(p.pivotY * 100).roundToInt()}%",
        onChange = { v -> update(draft.withUpdatedPart(selection.slot) { it.copy(pivotY = v) }) },
      )
      CreatorTool.MOVE -> ToolSliderSpec(
        norm = ((p.offsetXNorm + 0.5f)).coerceIn(0f, 1f),
        readout = "${(p.offsetXNorm * 100).roundToInt()}",
        onChange = { v -> update(draft.withUpdatedPart(selection.slot) { it.copy(offsetXNorm = v - 0.5f) }) },
      )
    }
  }
  is CreatorSelection.Bone -> {
    val sc = draft.boneScales[selection.bone] ?: 1f
    val rot = draft.boneRotations[selection.bone] ?: 0f
    if (tool == CreatorTool.ROTATE) {
      ToolSliderSpec(((rot + 180f) / 360f).coerceIn(0f, 1f), "${rot.roundToInt()}°") { v ->
        update(draft.withBoneRotation(selection.bone, v * 360f - 180f))
      }
    } else {
      ToolSliderSpec(((sc - 0.35f) / 2.65f).coerceIn(0f, 1f), String.format("%.2fx", sc)) { v ->
        update(draft.withBoneScale(selection.bone, 0.35f + v * 2.65f))
      }
    }
  }
  is CreatorSelection.CustomBone -> {
    val cb = draft.customBones.firstOrNull { it.id == selection.id }
    val sc = cb?.scale ?: 1f
    ToolSliderSpec(((sc - 0.2f) / 2.8f).coerceIn(0f, 1f), String.format("%.2fx", sc)) { v ->
      update(draft.copy(customBones = draft.customBones.map { if (it.id == selection.id) it.copy(scale = 0.2f + v * 2.8f) else it }))
    }
  }
  is CreatorSelection.Body -> ToolSliderSpec(
    ((draft.vehicle.bodyScale - 0.35f) / 2.65f).coerceIn(0f, 1f),
    String.format("%.2fx", draft.vehicle.bodyScale),
  ) { v -> update(draft.copy(vehicle = draft.vehicle.copy(bodyScale = 0.35f + v * 2.65f))) }
  is CreatorSelection.Rotor -> ToolSliderSpec(
    ((draft.vehicle.rotorScale - 0.1f) / 1.9f).coerceIn(0f, 1f),
    String.format("%.2fx", draft.vehicle.rotorScale),
  ) { v -> update(draft.copy(vehicle = draft.vehicle.copy(rotorScale = 0.1f + v * 1.9f))) }
  is CreatorSelection.Wheel -> {
    val w = draft.vehicle.wheels.firstOrNull { it.id == selection.id }
    val rad = w?.radiusNorm ?: 0.16f
    ToolSliderSpec(((rad - 0.05f) / 0.45f).coerceIn(0f, 1f), "${(rad * 100).roundToInt()}%") { v ->
      update(draft.copy(vehicle = draft.vehicle.copy(wheels = draft.vehicle.wheels.map { if (it.id == selection.id) it.copy(radiusNorm = 0.05f + v * 0.45f) else it })))
    }
  }
}

@Composable
private fun FloatingToolIcon(
  icon: ImageVector,
  contentDescription: String,
  tint: Color,
  borderColor: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .size(46.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(BtnDark.copy(alpha = 0.92f))
      .border(1.4.dp, borderColor.copy(alpha = 0.85f), RoundedCornerShape(14.dp))
      .testTag(testTag)
      .clickable(onClick = onClick),
  ) {
    Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(22.dp))
  }
}

@Composable
private fun DockPill(
  label: String,
  active: Boolean,
  accent: Color,
  icon: ImageVector? = null,
  testTag: String? = null,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = if (active) accent.copy(alpha = 0.22f) else BtnDark,
    modifier = Modifier
      .height(34.dp)
      .border(1.2.dp, if (active) accent else StudioBorder, RoundedCornerShape(10.dp))
      .clip(RoundedCornerShape(10.dp))
      .let { m -> if (testTag != null) m.testTag(testTag) else m }
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      if (icon != null) Icon(icon, contentDescription = null, tint = if (active) accent else TextPrimary, modifier = Modifier.size(14.dp))
      Text(label, color = if (active) accent else TextPrimary, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
    }
  }
}

@Composable
private fun AmberAxisTrack(
  value: Float,
  horizontal: Boolean,
  onDelta: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val mod = if (horizontal) {
    modifier.pointerInput(Unit) {
      detectHorizontalDragGestures { ch, drag -> ch.consume(); onDelta(drag / size.width.coerceAtLeast(1)) }
    }
  } else {
    modifier.pointerInput(Unit) {
      detectVerticalDragGestures { ch, drag -> ch.consume(); onDelta(drag / size.height.coerceAtLeast(1)) }
    }
  }
  Canvas(modifier = mod) {
    val trackColor = Color(0xFF3E4658)
    val thumbColor = AmberKeyframe
    if (horizontal) {
      val cy = size.height / 2f
      drawLine(trackColor, Offset(0f, cy), Offset(size.width, cy), strokeWidth = 8f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
      drawLine(TextSecondary, Offset(size.width / 2f, cy - 12f), Offset(size.width / 2f, cy + 12f), strokeWidth = 3f)
      val tx = (size.width * ((value + 1f) * 0.5f)).coerceIn(10f, size.width - 10f)
      drawCircle(thumbColor, radius = 15f, center = Offset(tx, cy))
      drawCircle(Color(0xFF1F2430), radius = 6f, center = Offset(tx, cy))
    } else {
      val cx = size.width / 2f
      drawLine(trackColor, Offset(cx, 0f), Offset(cx, size.height), strokeWidth = 8f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
      drawLine(TextSecondary, Offset(cx - 12f, size.height / 2f), Offset(cx + 12f, size.height / 2f), strokeWidth = 3f)
      val ty = (size.height * ((value + 1f) * 0.5f)).coerceIn(10f, size.height - 10f)
      drawCircle(thumbColor, radius = 15f, center = Offset(cx, ty))
      drawCircle(Color(0xFF1F2430), radius = 6f, center = Offset(cx, ty))
    }
  }
}

@Composable
private fun AmberBarSlider(
  value: Float,
  onChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  Canvas(
    modifier = modifier
      .pointerInput(Unit) {
        detectTapGestures { pos -> onChange((pos.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)) }
      }
      .pointerInput(Unit) {
        detectHorizontalDragGestures { ch, _ ->
          ch.consume()
          onChange((ch.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f))
        }
      },
  ) {
    val cy = size.height / 2f
    val barH = size.height * 0.56f
    val top = cy - barH / 2f
    val v = value.coerceIn(0f, 1f)
    val fillW = (size.width * v).coerceAtLeast(6f)
    drawRoundRect(Color(0xFF2B3242), Offset(0f, top), Size(size.width, barH), androidx.compose.ui.geometry.CornerRadius(10f, 10f))
    drawRoundRect(AmberKeyframe, Offset(0f, top), Size(fillW, barH), androidx.compose.ui.geometry.CornerRadius(10f, 10f))
    val handleX = (size.width * v).coerceIn(4f, size.width - 4f)
    drawRoundRect(AmberKeyframe, Offset(handleX - 4f, top - 6f), Size(8f, barH + 12f), androidx.compose.ui.geometry.CornerRadius(4f, 4f))
  }
}
