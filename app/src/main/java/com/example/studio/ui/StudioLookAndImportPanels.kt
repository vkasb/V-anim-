package com.example.studio.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Water
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studio.model.BodyBuild
import com.example.studio.model.CharacterArtStyle
import com.example.studio.model.CharacterOutfit
import com.example.studio.model.ClothPattern
import com.example.studio.model.FaceStyle
import com.example.studio.model.FootwearStyle
import com.example.studio.model.HairStyle
import com.example.studio.model.HandHeldProp
import com.example.studio.model.LiveNatureFx
import com.example.studio.model.RigBodyForm
import com.example.studio.model.StageElementType
import com.example.studio.render.StudioItemPreviewCache
import com.example.studio.render.rememberItemPreviewBitmap
import com.example.studio.timeline.TimelineAndCameraMath
import com.example.ui.theme.AmberKeyframe
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldAudio
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletRig

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LookWardrobeToolPanel(uiState: StudioUiState, vm: StudioViewModel) {
  val selected = uiState.project.elements.firstOrNull {
    it.id == uiState.selectedElementId && it.type == StageElementType.CHARACTER
  }
  if (selected == null) {
    Text("Select any character or creature on stage to edit colors, look & size.", fontSize = 11.sp, color = TextSecondary)
    return
  }
  val style = selected.rigStyle
  val isHuman = style.bodyForm == RigBodyForm.HUMAN

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    SectionCard("Perspective (${selected.name})") {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        FilterChip(
          selected = !style.isFrontView,
          onClick = { vm.updateCharacterStyle(selected.id, style.copy(isFrontView = false)) },
          label = { Text("3/4 Side View", fontSize = 11.sp) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanElectric, selectedLabelColor = StudioVoid),
          modifier = Modifier.weight(1f).testTag("rig_view_toggle_3_4"),
        )
        FilterChip(
          selected = style.isFrontView,
          onClick = { vm.updateCharacterStyle(selected.id, style.copy(isFrontView = true)) },
          label = { Text("Front View", fontSize = 11.sp) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = VioletRig, selectedLabelColor = StudioVoid),
          modifier = Modifier.weight(1f).testTag("rig_view_toggle_front"),
        )
      }
    }

    SectionCard("${selected.name} • Live Colors (Color Boxes & Wheel)") {
      ColorPattiPickerRow(if (isHuman) "Skin" else "Body", style.skinColorHex, "skin_patti") {
        vm.updateCharacterStyle(selected.id, style.copy(skinColorHex = it))
      }
      ColorPattiPickerRow(if (isHuman) "Shirt" else "Belly", style.shirtColorHex, "shirt_patti") {
        vm.updateCharacterStyle(selected.id, style.copy(shirtColorHex = it))
      }
      ColorPattiPickerRow(if (isHuman) "Pants" else "Pattern", style.pantsColorHex, "pants_patti") {
        vm.updateCharacterStyle(selected.id, style.copy(pantsColorHex = it))
      }
      ColorPattiPickerRow(if (isHuman) "Hair/Cap" else "Crest", style.hairColorHex, "hair_patti") {
        vm.updateCharacterStyle(selected.id, style.copy(hairColorHex = it))
      }
      ColorPattiPickerRow(if (isHuman) "Accent" else "Spots", style.accentColorHex, "accent_patti") {
        vm.updateCharacterStyle(selected.id, style.copy(accentColorHex = it))
      }
      ColorPattiPickerRow(if (isHuman) "Shoes" else "Paws", style.shoeColorHex, "shoe_patti") {
        vm.updateCharacterStyle(selected.id, style.copy(shoeColorHex = it))
      }
    }

    if (isHuman) {
      SectionCard("Footwear & Face Accessories") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          FootwearStyle.entries.forEach { fw ->
            FilterChip(
              selected = style.footwearStyle == fw,
              onClick = { vm.updateCharacterStyle(selected.id, style.copy(footwearStyle = fw)) },
              label = { Text(fw.label, fontSize = 10.sp) },
              colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AmberKeyframe, selectedLabelColor = StudioVoid),
              modifier = Modifier.testTag("fw_${fw.name.lowercase()}"),
            )
          }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          FilterChip(
            selected = style.hasGlasses,
            onClick = { vm.updateCharacterStyle(selected.id, style.copy(hasGlasses = !style.hasGlasses)) },
            label = { Text("Glasses", fontSize = 10.sp) },
            modifier = Modifier.testTag("toggle_glasses"),
          )
          FilterChip(
            selected = style.hasMoustache,
            onClick = { vm.updateCharacterStyle(selected.id, style.copy(hasMoustache = !style.hasMoustache)) },
            label = { Text("Moustache", fontSize = 10.sp) },
            modifier = Modifier.testTag("toggle_moustache"),
          )
          FilterChip(
            selected = style.hasBeard,
            onClick = { vm.updateCharacterStyle(selected.id, style.copy(hasBeard = !style.hasBeard)) },
            label = { Text("Beard", fontSize = 10.sp) },
            modifier = Modifier.testTag("toggle_beard"),
          )
          FilterChip(
            selected = style.hasBindi,
            onClick = { vm.updateCharacterStyle(selected.id, style.copy(hasBindi = !style.hasBindi)) },
            label = { Text("Bindi", fontSize = 10.sp) },
            modifier = Modifier.testTag("toggle_bindi"),
          )
          FilterChip(
            selected = style.hasTilak,
            onClick = { vm.updateCharacterStyle(selected.id, style.copy(hasTilak = !style.hasTilak)) },
            label = { Text("Tilak", fontSize = 10.sp) },
            modifier = Modifier.testTag("toggle_tilak"),
          )
          FilterChip(
            selected = style.hasHalo,
            onClick = { vm.updateCharacterStyle(selected.id, style.copy(hasHalo = !style.hasHalo)) },
            label = { Text("Halo", fontSize = 10.sp) },
            modifier = Modifier.testTag("toggle_halo"),
          )
          FilterChip(
            selected = style.hasSunglasses,
            onClick = { vm.updateCharacterStyle(selected.id, style.copy(hasSunglasses = !style.hasSunglasses)) },
            label = { Text("Shades", fontSize = 10.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanElectric, selectedLabelColor = StudioVoid),
            modifier = Modifier.testTag("toggle_sunglasses"),
          )
          FilterChip(
            selected = style.hasNeckChain,
            onClick = { vm.updateCharacterStyle(selected.id, style.copy(hasNeckChain = !style.hasNeckChain)) },
            label = { Text("Chain", fontSize = 10.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AmberKeyframe, selectedLabelColor = StudioVoid),
            modifier = Modifier.testTag("toggle_neck_chain"),
          )
          FilterChip(
            selected = style.hasDressRibbon,
            onClick = { vm.updateCharacterStyle(selected.id, style.copy(hasDressRibbon = !style.hasDressRibbon)) },
            label = { Text("Ribbon", fontSize = 10.sp) },
            modifier = Modifier.testTag("toggle_dress_ribbon"),
          )
          FilterChip(
            selected = style.hasCheekBlush,
            onClick = { vm.updateCharacterStyle(selected.id, style.copy(hasCheekBlush = !style.hasCheekBlush)) },
            label = { Text("Blush", fontSize = 10.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CoralAccent, selectedLabelColor = StudioVoid),
            modifier = Modifier.testTag("toggle_cheek_blush"),
          )
          FilterChip(
            selected = style.hasWrinkles,
            onClick = { vm.updateCharacterStyle(selected.id, style.copy(hasWrinkles = !style.hasWrinkles)) },
            label = { Text("Wrinkles", fontSize = 10.sp) },
            modifier = Modifier.testTag("toggle_wrinkles"),
          )
          FilterChip(
            selected = style.resolvedHandProp() == HandHeldProp.WALKING_STICK,
            onClick = {
              val nextOn = style.resolvedHandProp() != HandHeldProp.WALKING_STICK
              vm.updateCharacterStyle(
                selected.id,
                style.copy(
                  hasWalkingStick = nextOn,
                  handProp = if (nextOn) HandHeldProp.WALKING_STICK else HandHeldProp.NONE,
                ),
              )
            },
            label = { Text("Stick", fontSize = 10.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AmberKeyframe, selectedLabelColor = StudioVoid),
            modifier = Modifier.testTag("toggle_walking_stick"),
          )
          FilterChip(
            selected = style.hasGamcha,
            onClick = { vm.updateCharacterStyle(selected.id, style.copy(hasGamcha = !style.hasGamcha)) },
            label = { Text("Gamcha", fontSize = 10.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CoralAccent, selectedLabelColor = StudioVoid),
            modifier = Modifier.testTag("toggle_gamcha"),
          )
        }
      }

      SectionCard("Hand Object (Hath Me)") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          HandHeldProp.entries.forEach { prop ->
            FilterChip(
              selected = style.resolvedHandProp() == prop,
              onClick = {
                vm.updateCharacterStyle(
                  selected.id,
                  style.copy(
                    handProp = prop,
                    hasWalkingStick = prop == HandHeldProp.WALKING_STICK,
                  ),
                )
              },
              label = { Text(prop.label, fontSize = 10.sp) },
              colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanElectric, selectedLabelColor = StudioVoid),
              modifier = Modifier.testTag("handprop_${prop.name.lowercase()}"),
            )
          }
        }
      }
    }

    SectionCard("Body & Art Style (Drawing Style)") {
      FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        CharacterArtStyle.entries.forEach { art ->
          FilterChip(
            selected = style.artStyle == art,
            onClick = {
              val nextBuild = if (art == CharacterArtStyle.STICKMAN) BodyBuild.STICKMAN
              else if (style.bodyBuild == BodyBuild.STICKMAN) BodyBuild.STANDARD
              else style.bodyBuild
              val nextFace = if (art == CharacterArtStyle.STICKMAN && style.faceStyle == FaceStyle.DEFAULT_CARTOON) FaceStyle.STICKMAN_SIMPLE
              else if (art == CharacterArtStyle.HAND_DRAWN_SKETCH && style.faceStyle == FaceStyle.DEFAULT_CARTOON) FaceStyle.HAND_DRAWN
              else if (art == CharacterArtStyle.CHUBBY_ROUND && style.faceStyle == FaceStyle.DEFAULT_CARTOON) FaceStyle.CHUBBY_CUTE
              else if (art == CharacterArtStyle.ANIME_MANGA && style.faceStyle == FaceStyle.DEFAULT_CARTOON) FaceStyle.ANIME_EYES
              else if (art == CharacterArtStyle.RETRO_RUBBER && style.faceStyle == FaceStyle.DEFAULT_CARTOON) FaceStyle.RETRO_PIE
              else if (art == CharacterArtStyle.BOLD_MARKER && style.faceStyle == FaceStyle.DEFAULT_CARTOON) FaceStyle.BOLD_COMIC
              else if (art == CharacterArtStyle.FLAT_VECTOR && style.faceStyle == FaceStyle.DEFAULT_CARTOON) FaceStyle.MINIMAL_FLAT
              else style.faceStyle
              vm.updateCharacterStyle(selected.id, style.copy(artStyle = art, bodyBuild = nextBuild, faceStyle = nextFace))
            },
            label = { Text(art.label, fontSize = 10.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = VioletRig, selectedLabelColor = StudioVoid),
            modifier = Modifier.testTag("art_style_${art.name.lowercase()}"),
          )
        }
      }
    }

    SectionCard("Face Style (Chehra Style)") {
      FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FaceStyle.entries.forEach { fs ->
          FilterChip(
            selected = style.faceStyle == fs,
            onClick = { vm.updateCharacterStyle(selected.id, style.copy(faceStyle = fs)) },
            label = { Text(fs.label, fontSize = 10.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CoralAccent, selectedLabelColor = StudioVoid),
            modifier = Modifier.testTag("face_style_${fs.name.lowercase()}"),
          )
        }
      }
    }

    SectionCard("Body Build & Size (Motai & Unchai)") {
      FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        BodyBuild.entries.forEach { b ->
          FilterChip(
            selected = style.bodyBuild == b,
            onClick = { vm.updateCharacterStyle(selected.id, style.copy(bodyBuild = b)) },
            label = { Text(b.label, fontSize = 10.sp) },
            modifier = Modifier.testTag("build_${b.name.lowercase()}"),
          )
        }
      }
      LabeledSlider("Width / Motai (${"%.2f".format(style.widthFactor)}x)", style.widthFactor, 0.60f..1.65f) {
        vm.updateCharacterStyle(selected.id, style.copy(widthFactor = it))
      }
      LabeledSlider("Height / Unchai (${"%.2f".format(style.heightFactor)}x)", style.heightFactor, 0.50f..1.60f) {
        vm.updateCharacterStyle(selected.id, style.copy(heightFactor = it))
      }
    }

    if (isHuman) {
      SectionCard("Hair / Cap / Pagri") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          HairStyle.entries.forEach { hair ->
            FilterChip(
              selected = style.hairStyle == hair,
              onClick = { vm.updateCharacterStyle(selected.id, style.copy(hairStyle = hair)) },
              label = { Text(hair.label, fontSize = 10.sp) },
              modifier = Modifier.testTag("hair_${hair.name.lowercase()}"),
            )
          }
        }
      }

      SectionCard("Cloth Design / Pattern") {
        val activePattern = style.resolvedClothPattern()
        FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          ClothPattern.entries.forEach { pat ->
            FilterChip(
              selected = activePattern == pat,
              onClick = {
                vm.updateCharacterStyle(
                  selected.id,
                  style.copy(
                    clothPattern = pat,
                    hasCheckPattern = pat == ClothPattern.CLASSIC_CHECK,
                  ),
                )
              },
              label = { Text(pat.label, fontSize = 10.sp) },
              colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanElectric, selectedLabelColor = StudioVoid),
              modifier = Modifier.testTag("cloth_pattern_${pat.name.lowercase()}"),
            )
          }
        }
      }

      SectionCard("Outfit / Dress") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          CharacterOutfit.entries.forEach { outfit ->
            FilterChip(
              selected = style.outfit == outfit,
              onClick = { vm.updateCharacterStyle(selected.id, style.copy(outfit = outfit)) },
              label = { Text(outfit.label, fontSize = 10.sp) },
              modifier = Modifier.testTag("outfit_${outfit.name.lowercase()}"),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NatureFxToolPanel(uiState: StudioUiState, vm: StudioViewModel) {
  val selectedFx = uiState.project.elements.firstOrNull {
    it.id == uiState.selectedElementId && it.type == StageElementType.LIVE_FX
  }
  val categories = remember { listOf("All", "Aag & Pani", "Dil & Mood", "Daily Life", "Action & FX", "Celebration") }
  var selectedCat by remember { mutableStateOf("All") }
  val shownFx = remember(selectedCat) {
    if (selectedCat == "All") LiveNatureFx.entries else LiveNatureFx.entries.filter { it.category == selectedCat }
  }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text("Place ${LiveNatureFx.entries.size} Live Animated Props & FX (Drag & Keyframe Anywhere)", fontSize = 10.sp, color = CyanElectric)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      categories.forEach { cat ->
        val count = if (cat == "All") LiveNatureFx.entries.size else LiveNatureFx.entries.count { it.category == cat }
        FilterChip(
          selected = selectedCat == cat,
          onClick = { selectedCat = cat },
          label = { Text("$cat ($count)", fontSize = 10.sp) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanElectric, selectedLabelColor = StudioVoid),
          modifier = Modifier.testTag("nature_cat_${cat.lowercase().replace(" ", "_")}"),
        )
      }
    }
    LazyVerticalGrid(
      columns = GridCells.Fixed(3),
      modifier = Modifier.fillMaxWidth().height(235.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      items(shownFx, key = { it.name }) { fx ->
        val (icon, accent) = when (fx) {
          LiveNatureFx.FIRE_FLAME, LiveNatureFx.CAMPFIRE_WOOD, LiveNatureFx.CANDLE_GLOW,
          LiveNatureFx.DIYA_LAMP, LiveNatureFx.TORCH_FLAME -> Icons.Default.LocalFireDepartment to CoralAccent
          LiveNatureFx.GAS_BURNER_FLAME -> Icons.Default.LocalFireDepartment to CyanElectric
          LiveNatureFx.FLOWING_WATER, LiveNatureFx.WATERFALL_STREAM, LiveNatureFx.OCEAN_WAVES -> Icons.Default.Waves to CyanElectric
          LiveNatureFx.FALLING_RAIN, LiveNatureFx.DRIPPING_TAP, LiveNatureFx.RAIN_PUDDLE,
          LiveNatureFx.WATER_FOUNTAIN, LiveNatureFx.CRYING_TEARS, LiveNatureFx.SWEAT_DROP -> Icons.Default.WaterDrop to Color(0xFF60A5FA)
          LiveNatureFx.BLOWING_WIND -> Icons.Default.Air to EmeraldAudio
          LiveNatureFx.DRIFTING_CLOUD -> Icons.Default.Cloud to Color(0xFFE2E8F0)
          LiveNatureFx.RISING_SMOKE, LiveNatureFx.HOT_TEA_STEAM, LiveNatureFx.BOILING_POT,
          LiveNatureFx.INCENSE_SMOKE -> Icons.Default.Water to AmberKeyframe
          LiveNatureFx.LIGHTNING_BOLT, LiveNatureFx.SHOCK_SPARKS -> Icons.Default.Bolt to AmberKeyframe
          LiveNatureFx.SHINING_SUN -> Icons.Default.WbSunny to AmberKeyframe
          LiveNatureFx.CRESCENT_MOON, LiveNatureFx.SLEEP_ZZZ -> Icons.Default.Bedtime to Color(0xFF93C5FD)
          LiveNatureFx.TWINKLE_STARS, LiveNatureFx.GLOWING_FIREFLY -> Icons.Default.Star to AmberKeyframe
          LiveNatureFx.RAINBOW_ARC -> Icons.Default.AutoAwesome to VioletRig
          LiveNatureFx.BEATING_HEART, LiveNatureFx.FLOATING_HEARTS, LiveNatureFx.BROKEN_HEART -> Icons.Default.Favorite to RoseAlert
          LiveNatureFx.ANGER_STEAM -> Icons.Default.LocalFireDepartment to RoseAlert
          LiveNatureFx.IDEA_BULB, LiveNatureFx.GLOWING_BULB, LiveNatureFx.TUBE_LIGHT,
          LiveNatureFx.STREET_LAMP -> Icons.Default.Lightbulb to AmberKeyframe
          LiveNatureFx.MUSIC_NOTES -> Icons.Default.MusicNote to VioletRig
          LiveNatureFx.LAUGH_WAVES, LiveNatureFx.QUESTION_BUBBLE -> Icons.Default.AutoAwesome to CyanElectric
          LiveNatureFx.CEILING_FAN, LiveNatureFx.TABLE_FAN, LiveNatureFx.SPINNING_GEAR,
          LiveNatureFx.WASHING_DRUM, LiveNatureFx.STEAM_IRON -> Icons.Default.Settings to CyanElectric
          LiveNatureFx.WALL_CLOCK, LiveNatureFx.PENDULUM_SWING -> Icons.Default.Schedule to AmberKeyframe
          LiveNatureFx.TRAFFIC_SIGNAL -> Icons.Default.Lightbulb to EmeraldAudio
          LiveNatureFx.POLICE_SIREN -> Icons.Default.NotificationsActive to RoseAlert
          LiveNatureFx.TV_SCREEN -> Icons.Default.Tv to CyanElectric
          LiveNatureFx.SPEAKER_BASS -> Icons.Default.Speaker to VioletRig
          LiveNatureFx.WIFI_SIGNAL -> Icons.Default.Wifi to CyanElectric
          LiveNatureFx.RINGING_PHONE -> Icons.Default.NotificationsActive to EmeraldAudio
          LiveNatureFx.TEMPLE_BELL -> Icons.Default.NotificationsActive to AmberKeyframe
          LiveNatureFx.CCTV_CAMERA -> Icons.Default.Videocam to TextSecondary
          LiveNatureFx.WAVING_FLAG -> Icons.Default.Flag to CoralAccent
          LiveNatureFx.BLOOMING_ROSE, LiveNatureFx.FALLING_PETALS, LiveNatureFx.SWAYING_GRASS, LiveNatureFx.PLANT_WATERING -> Icons.Default.LocalFlorist to EmeraldAudio
          LiveNatureFx.BROOM_SWEEP, LiveNatureFx.HAMMER_NAIL, LiveNatureFx.DOOR_KNOCK -> Icons.Default.Handyman to AmberKeyframe
          LiveNatureFx.VEG_CHOP_TADKA -> Icons.Default.LocalFireDepartment to CoralAccent
          LiveNatureFx.MONEY_FLYING -> Icons.Default.Star to EmeraldAudio
          LiveNatureFx.BLOOD_FLOW, LiveNatureFx.BULLET_BLOOD, LiveNatureFx.KNIFE_CUT_BLOOD -> Icons.Default.WaterDrop to RoseAlert
          LiveNatureFx.SPARKLER_PHULJHARI, LiveNatureFx.FIREWORK_BURST, LiveNatureFx.PARTY_BALLOONS -> Icons.Default.Celebration to AmberKeyframe
          else -> Icons.Default.AutoAwesome to EmeraldAudio
        }
        val thumb = rememberItemPreviewBitmap(
          key = "fx_${fx.name}",
          darkBackdrop = true,
          renderer = remember(fx) { StudioItemPreviewCache.natureFxRenderer(fx) },
        )
        SquarePreviewGridTile(
          label = fx.label,
          bitmap = thumb,
          accent = accent,
          selected = selectedFx?.liveNatureFx == fx,
          cropImage = true,
          fallbackIcon = icon,
          testTag = "add_nature_${fx.name.lowercase()}",
          onClick = { vm.addLiveNatureFx(fx) },
        )
      }
    }

    if (selectedFx != null) {
      SectionCard("Active Live Prop: ${selectedFx.name}") {
        LabeledSlider("Live FX Intensity (${(selectedFx.fxIntensity * 100).toInt()}%)", selectedFx.fxIntensity, 0.25f..1.5f) {
          vm.updateLiveNatureFxIntensity(it)
        }
        KeyframeBarActionStrip(
          timeMs = uiState.playheadMs,
          onPrev = vm::jumpToPrevKeyframe,
          onAdd = vm::addTransformKeyframeAtPlayhead,
          onDelete = vm::deleteKeyframeNearPlayhead,
          onNext = vm::jumpToNextKeyframe,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompleteImportHubPanel(
  uiState: StudioUiState,
  vm: StudioViewModel,
  onPickImage: (targetMode: String, useFilePicker: Boolean) -> Unit,
  onPickVideo: (useFilePicker: Boolean) -> Unit,
  onPickLocalAudio: () -> Unit,
) {
  val selected = uiState.project.elements.firstOrNull { it.id == uiState.selectedElementId }
  val eval = selected?.let { TimelineAndCameraMath.evaluateTransform(it.transformKeyframes, uiState.playheadMs) }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    SectionCard("Import From Gallery or Device Files") {
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        CompactGraphicTile("Char Gallery", Icons.Default.AccessibilityNew, VioletRig, testTag = "imp_char_gal") {
          onPickImage("SPRITE_SHEET", false)
        }
        CompactGraphicTile("Char Files", Icons.Default.FolderOpen, VioletRig, testTag = "imp_char_file") {
          onPickImage("SPRITE_SHEET", true)
        }
        CompactGraphicTile("Prop Gallery", Icons.Default.Handyman, CoralAccent, testTag = "imp_prop_gal") {
          onPickImage("PNG_PROP", false)
        }
        CompactGraphicTile("Prop Files", Icons.Default.FolderOpen, CoralAccent, testTag = "imp_prop_file") {
          onPickImage("PNG_PROP", true)
        }
        CompactGraphicTile("Scene Gallery", Icons.Default.Landscape, CyanElectric, testTag = "imp_bg_gal") {
          onPickImage("BACKGROUND", false)
        }
        CompactGraphicTile("Scene Files", Icons.Default.FolderOpen, CyanElectric, testTag = "imp_bg_file") {
          onPickImage("BACKGROUND", true)
        }
        CompactGraphicTile("Particle PNG", Icons.Default.AutoAwesome, AmberKeyframe, testTag = "imp_particle_gal") {
          onPickImage("PARTICLE_PNG", false)
        }
        CompactGraphicTile("Particle File", Icons.Default.FolderOpen, AmberKeyframe, testTag = "imp_particle_file") {
          onPickImage("PARTICLE_PNG", true)
        }
        CompactGraphicTile("Photo Gallery", Icons.Default.Image, EmeraldAudio, testTag = "btn_import_photo_gallery") {
          onPickImage("PNG_LAYER", false)
        }
        CompactGraphicTile("Photo Files", Icons.Default.PhotoLibrary, EmeraldAudio, testTag = "btn_import_photo_file") {
          onPickImage("PNG_LAYER", true)
        }
        CompactGraphicTile("Video Gallery", Icons.Default.VideoFile, CyanElectric, testTag = "btn_import_video_gallery") {
          onPickVideo(false)
        }
        CompactGraphicTile("Video Files", Icons.Default.FolderOpen, CyanElectric, testTag = "btn_import_video_file") {
          onPickVideo(true)
        }
        CompactGraphicTile("Audio File", Icons.Default.AudioFile, EmeraldAudio, testTag = "imp_audio_file") {
          onPickLocalAudio()
        }
      }
    }

    if (uiState.savedImages.isNotEmpty()) {
      SectionCard("Saved Imported Images (${uiState.savedImages.size})") {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          uiState.savedImages.forEach { asset ->
            val thumbBmp = remember(asset.filePath) {
              runCatching {
                val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                BitmapFactory.decodeFile(asset.filePath, opts)?.asImageBitmap()
              }.getOrNull()
            }
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(StudioSurface)
                .border(0.75.dp, StudioBorder, RoundedCornerShape(8.dp))
                .padding(6.dp),
              verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(StudioSurfaceElevated)
                    .border(0.75.dp, StudioBorder, RoundedCornerShape(6.dp)),
                  contentAlignment = Alignment.Center,
                ) {
                  if (thumbBmp != null) {
                    Image(
                      bitmap = thumbBmp,
                      contentDescription = asset.label,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.size(42.dp),
                    )
                  } else {
                    Icon(Icons.Default.Image, contentDescription = asset.label, tint = TextSecondary, modifier = Modifier.size(20.dp))
                  }
                }
                Text(
                  text = asset.label,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = TextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f),
                )
                IconButton(
                  onClick = { vm.deleteSavedImage(asset.id) },
                  modifier = Modifier.size(48.dp).testTag("del_saved_img_${asset.id}"),
                ) {
                  Icon(Icons.Default.Delete, contentDescription = "Delete saved image ${asset.label}", tint = RoseAlert, modifier = Modifier.size(18.dp))
                }
              }
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                OutlinedButton(
                  onClick = { vm.reuseSavedImage(asset, "PNG_LAYER") },
                  modifier = Modifier.testTag("reuse_photo_${asset.id}"),
                ) {
                  Text("+ Photo", fontSize = 10.sp)
                }
                OutlinedButton(
                  onClick = { vm.reuseSavedImage(asset, "PNG_PROP") },
                  modifier = Modifier.testTag("reuse_prop_${asset.id}"),
                ) {
                  Text("+ Prop", fontSize = 10.sp)
                }
                OutlinedButton(
                  onClick = { vm.reuseSavedImage(asset, "BACKGROUND") },
                  modifier = Modifier.testTag("reuse_bg_${asset.id}"),
                ) {
                  Text("+ BG", fontSize = 10.sp)
                }
                OutlinedButton(
                  onClick = { vm.reuseSavedImage(asset, "SPRITE_SHEET") },
                  modifier = Modifier.testTag("reuse_char_${asset.id}"),
                ) {
                  Text("+ Char", fontSize = 10.sp)
                }
              }
            }
          }
        }
      }
    }

    if (selected != null && eval != null) {
      SectionCard("Clip Cut, Extend, Scale & Keyframes: ${selected.name}") {
        KeyframeBarActionStrip(
          timeMs = uiState.playheadMs,
          onPrev = vm::jumpToPrevKeyframe,
          onAdd = vm::addTransformKeyframeAtPlayhead,
          onDelete = vm::deleteKeyframeNearPlayhead,
          onNext = vm::jumpToNextKeyframe,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(onClick = vm::splitSelectedAtPlayhead, modifier = Modifier.weight(1f)) {
            Icon(Icons.Default.ContentCut, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(3.dp))
            Text("Split", fontSize = 11.sp)
          }
          OutlinedButton(onClick = { vm.extendSelectedElement(2000L) }, modifier = Modifier.weight(1f)) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(3.dp))
            Text("Ext +2s", fontSize = 11.sp)
          }
          OutlinedButton(
            onClick = vm::deleteSelectedElement,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseAlert),
            modifier = Modifier.weight(1f),
          ) {
            Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(3.dp))
            Text("Del", fontSize = 11.sp)
          }
        }
        LabeledSlider("Scale (${"%.2f".format(eval.scale)}x)", eval.scale.coerceIn(0.05f, 12.0f), 0.05f..12.0f) {
          vm.updateSelectedTransform(scale = it)
        }
        LabeledSlider("Rotate (${eval.rotationDeg.toInt()}°)", eval.rotationDeg, -180f..180f) {
          vm.updateSelectedTransform(rotationDeg = it)
        }
        LabeledSlider("Opacity (${(eval.opacity * 100).toInt()}%)", eval.opacity, 0f..1f) {
          vm.updateSelectedTransform(opacity = it)
        }
        if (selected.type == StageElementType.PROP_VEHICLE && selected.propCategory.isVehicle) {
          LabeledSlider("Auto Wheel Spin (${"%.1f".format(selected.autoWheelSpinSpeed)}x)", selected.autoWheelSpinSpeed, -3f..3f) {
            vm.updateAutoWheelSpinSpeed(it)
          }
        }
      }
    }
  }
}
