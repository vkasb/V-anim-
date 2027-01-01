package com.example.studio.model

import androidx.compose.runtime.Immutable
import java.util.UUID

enum class AspectRatioPreset(
  val label: String,
  val shortTag: String,
  val ratio: Float,
  val widthUnit: Int,
  val heightUnit: Int,
) {
  YOUTUBE_16_9("16:9 YouTube", "16:9 YT", 16f / 9f, 16, 9),
  SHORTS_9_16("9:16 Reels/Shorts", "9:16 Reels", 9f / 16f, 9, 16),
  INSTA_4_5("4:5 Instagram", "4:5 Insta", 4f / 5f, 4, 5),
  SQUARE_1_1("1:1 Facebook/Sq", "1:1 FB", 1f, 1, 1),
  CLASSIC_4_3("4:3 Classic", "4:3 TV", 4f / 3f, 4, 3),
  CINEMA_21_9("21:9 Cinema", "21:9 Wide", 21f / 9f, 21, 9),
}

enum class ExportResolution(val label: String, val shortSide: Int, val bitrateBps: Int) {
  SD_240P("240p", 240, 650_000),
  SD_360P("360p", 360, 1_150_000),
  SD_480P("480p", 480, 2_100_000),
  HD_720P("720p HD", 720, 4_200_000),
  FHD_1080P("1080p FHD", 1080, 8_000_000),
  UHD_4K("4K UHD", 2160, 18_000_000),
}

enum class ExportFrameRate(val label: String, val fps: Int) {
  FPS_24("24 fps", 24),
  FPS_30("30 fps", 30),
  FPS_60("60 fps", 60),
}

enum class InterpolationCurve(val label: String) {
  LINEAR("Linear"),
  EASE_IN("Ease In"),
  EASE_OUT("Ease Out"),
  EASE_IN_OUT("Ease In-Out"),
  CUSTOM_BEZIER("Bezier"),
}

enum class CharacterAction(
  val label: String,
  val isLooping: Boolean,
  val cycleMs: Long = 900L,
) {
  IDLE("Idle", true, 1800L),
  WALK("Walk", true, 800L),
  RUN("Run", true, 520L),
  SIT("Sit", true, 1600L),
  JUMP("Jump", false, 700L),
  FALL_DOWN("Fall Down", false, 850L),
  PUNCH("Punch", false, 520L),
  KICK("Kick", false, 560L),
  DANCE("Dance", true, 900L),
  WAVE("Wave", true, 750L),
  POINT("Point", true, 1100L),
  LAUGH("Laugh", true, 650L),
  CRY("Cry", true, 950L),
  ANGRY_SHOUT("Angry", true, 700L),
  THINKING("Thinking", true, 1400L),
  SCARED("Scared", true, 600L),
  DRIVING_PUSHING("Drive/Push", true, 850L),
  TALKING("Talking", true, 1600L),
  SHOCKED("Shocked", true, 650L),
  LIE_DOWN("Lying Down", true, 1800L),
}

enum class UpperBodyAction(
  val label: String,
  val isLooping: Boolean,
  val cycleMs: Long = 900L,
) {
  INHERIT_FULL("Follow Full Action", true, 900L),
  IDLE_REST("Hands Rest", true, 1800L),
  WAVE_HELLO("Wave Hello", true, 750L),
  NAMASTE("Namaste", true, 1400L),
  POINT_FORWARD("Point Finger", true, 1000L),
  CLAP_HANDS("Clap Hands", true, 520L),
  THUMBS_UP("Thumbs Up", true, 1100L),
  SALUTE("Salute", true, 1200L),
  PHONE_CALL("Phone Call", true, 1500L),
  DRINK_CUP("Drink / Cup", true, 1300L),
  EAT_FOOD("Eat Food", true, 1050L),
  READ_WRITE("Read / Write", true, 1100L),
  CARRY_BASKET("Carry Basket/Load", true, 1200L),
  PUSH_DRIVE("Push / Steer", true, 850L),
  HOLD_LATHI_UP("Hold Stick Up", true, 1000L),
  AIM_GUN("Aim Banduk/Gun", true, 1200L),
  SWORD_STRIKE("Talwar Strike", false, 600L),
  PUNCH("Punch", false, 500L),
  SLAP("Slap", false, 480L),
  CROSS_ARMS("Cross Arms", true, 1500L),
  RAISE_BOTH_CHEER("Hands Up Cheer", true, 800L),
  THINK_CHIN("Think (Chin)", true, 1300L),
  COVER_FACE_CRY("Cover Face/Cry", true, 900L),
  SWEEP_HAMMER("Sweep / Hammer", true, 680L),
  WIPE_SWEAT("Wipe Forehead", true, 1100L),
  SHRUG("Shrug Hands", true, 1000L),
}

enum class LowerBodyAction(
  val label: String,
  val isLooping: Boolean,
  val cycleMs: Long = 900L,
) {
  INHERIT_FULL("Follow Full Action", true, 900L),
  STAND_STEADY("Stand Steady", true, 1800L),
  WALK("Walk", true, 800L),
  BRISK_WALK("Brisk Walk", true, 640L),
  RUN("Run / Sprint", true, 500L),
  SIT_CHAIR("Sit Chair/Seat", true, 1600L),
  SIT_PALTHI("Sit Cross-Legged", true, 1600L),
  SQUAT_CROUCH("Squat / Crouch", true, 1400L),
  JUMP("Jump", false, 700L),
  HIGH_KICK("High Kick", false, 560L),
  KNEEL("Kneel Down", true, 1400L),
  TIP_TOE("Tip-Toe Sneak", true, 920L),
  CLIMB_STAIRS("Climb Steps", true, 780L),
  CYCLE_PEDAL("Cycle Pedal", true, 640L),
  DANCE_STEP("Dance Step", true, 820L),
  STUMBLE_FALL("Fall Down", false, 850L),
  LIE_DOWN("Lie Down / Sleep", true, 1800L),
}

enum class BodyBuild(val label: String, val torsoScaleX: Float, val limbScale: Float) {
  STANDARD("Standard", 1.0f, 1.0f),
  SLIM("Slim", 0.85f, 0.88f),
  HEAVY("Stout/Heavy", 1.24f, 1.16f),
  MUSCULAR("Broad Hero", 1.15f, 1.12f),
  KID("Child", 0.90f, 0.84f),
  CHUBBY("Chubby", 1.38f, 1.24f),
  STICKMAN("Stickman", 0.34f, 0.34f),
  TALL_LEAN("Tall Lean", 0.80f, 0.82f),
  TINY_CHIBI("Chibi Mini", 1.12f, 0.90f),
}

enum class CharacterArtStyle(val label: String) {
  COMIC_CLASSIC("Classic Comic"),
  CHUBBY_ROUND("Chubby Soft"),
  STICKMAN("Stickman"),
  HAND_DRAWN_SKETCH("Hand Drawing"),
  ANIME_MANGA("Anime / Manga"),
  BLOCKY_TOY("Blocky / Toy"),
  RETRO_RUBBER("Rubber-Hose"),
  FLAT_VECTOR("Flat Vector"),
  BOLD_MARKER("Bold Marker"),
  TRIBE_STICK("Tribe Stick"),
  CHIBI_PARK("Chibi Park"),
}

enum class FaceStyle(val label: String) {
  DEFAULT_CARTOON("Classic"),
  CHUBBY_CUTE("Chubby Cute"),
  STICKMAN_SIMPLE("Stickman"),
  HAND_DRAWN("Sketchy Ink"),
  ANIME_EYES("Anime Big"),
  CHIBI_KAWAII("Chibi Sparkle"),
  RETRO_PIE("Retro Pie-Cut"),
  BOLD_COMIC("Comic Bold"),
  MINIMAL_FLAT("Minimal Dot"),
}

enum class FacialExpression(val label: String) {
  IDLE("Idle"),
  HAPPY("Happy"),
  ANGRY("Angry"),
  SAD("Sad"),
  SURPRISED("Surprised"),
  TALKING("Talking"),
}

enum class MouthShape {
  CLOSED,
  SMALL_OPEN,
  WIDE_OPEN,
  ROUND_O,
  SMILE_E,
}

enum class BoneId(val label: String) {
  TORSO("Torso"),
  NECK("Neck"),
  HEAD("Head"),
  UPPER_ARM_L("L Upper Arm"),
  LOWER_ARM_L("L Forearm"),
  HAND_L("L Hand"),
  UPPER_ARM_R("R Upper Arm"),
  LOWER_ARM_R("R Forearm"),
  HAND_R("R Hand"),
  UPPER_LEG_L("L Thigh"),
  LOWER_LEG_L("L Shin"),
  FOOT_L("L Foot"),
  UPPER_LEG_R("R Thigh"),
  LOWER_LEG_R("R Shin"),
  FOOT_R("R Foot"),
}

enum class SpriteSlot(val label: String, val boneId: BoneId?, val groupLabel: String) {
  HEAD("Head / Face", BoneId.HEAD, "Head & Face"),
  HAIR("Hair / Baal", BoneId.HEAD, "Head & Face"),
  EYES("Eyes", null, "Head & Face"),
  MOUTH("Mouth", null, "Head & Face"),
  NECK("Neck / Gardan", BoneId.NECK, "Body"),
  TORSO("Torso / Dhad", BoneId.TORSO, "Body"),
  UPPER_ARM_L("L Upper Arm", BoneId.UPPER_ARM_L, "Arms"),
  LOWER_ARM_L("L Forearm", BoneId.LOWER_ARM_L, "Arms"),
  HAND_L("L Hand", BoneId.HAND_L, "Arms"),
  FULL_ARM_L("L Full Arm (Mesh)", BoneId.UPPER_ARM_L, "Arms"),
  UPPER_ARM_R("R Upper Arm", BoneId.UPPER_ARM_R, "Arms"),
  LOWER_ARM_R("R Forearm", BoneId.LOWER_ARM_R, "Arms"),
  HAND_R("R Hand", BoneId.HAND_R, "Arms"),
  FULL_ARM_R("R Full Arm (Mesh)", BoneId.UPPER_ARM_R, "Arms"),
  JOINED_ARMS("Both Arms / Shawl", null, "Arms"),
  UPPER_LEG_L("L Thigh", BoneId.UPPER_LEG_L, "Legs"),
  LOWER_LEG_L("L Shin", BoneId.LOWER_LEG_L, "Legs"),
  FOOT_L("L Foot", BoneId.FOOT_L, "Legs"),
  FULL_LEG_L("L Full Leg (Mesh)", BoneId.UPPER_LEG_L, "Legs"),
  UPPER_LEG_R("R Thigh", BoneId.UPPER_LEG_R, "Legs"),
  LOWER_LEG_R("R Shin", BoneId.LOWER_LEG_R, "Legs"),
  FOOT_R("R Foot", BoneId.FOOT_R, "Legs"),
  FULL_LEG_R("R Full Leg (Mesh)", BoneId.UPPER_LEG_R, "Legs"),
  DHOTI_LEGS("Dhoti / Joined Legs", null, "Legs"),
  DHOTI_LEGS_SEATED("Seated Palthi Dhoti", null, "Legs"),
  ;

  fun oppositeSide(): SpriteSlot? = when (this) {
    UPPER_ARM_L -> UPPER_ARM_R
    UPPER_ARM_R -> UPPER_ARM_L
    LOWER_ARM_L -> LOWER_ARM_R
    LOWER_ARM_R -> LOWER_ARM_L
    HAND_L -> HAND_R
    HAND_R -> HAND_L
    FULL_ARM_L -> FULL_ARM_R
    FULL_ARM_R -> FULL_ARM_L
    UPPER_LEG_L -> UPPER_LEG_R
    UPPER_LEG_R -> UPPER_LEG_L
    LOWER_LEG_L -> LOWER_LEG_R
    LOWER_LEG_R -> LOWER_LEG_L
    FOOT_L -> FOOT_R
    FOOT_R -> FOOT_L
    FULL_LEG_L -> FULL_LEG_R
    FULL_LEG_R -> FULL_LEG_L
    else -> null
  }

  fun isUpwardBone(): Boolean = this == HEAD || this == HAIR || this == NECK || this == TORSO

  fun defaultPivot(): Pair<Float, Float> = when (this) {
    HEAD -> 0.50f to 0.85f
    HAIR -> 0.50f to 0.45f
    EYES, MOUTH -> 0.50f to 0.50f
    NECK -> 0.50f to 0.88f
    TORSO -> 0.50f to 0.88f
    JOINED_ARMS -> 0.50f to 0.14f
    DHOTI_LEGS -> 0.50f to 0.08f
    DHOTI_LEGS_SEATED -> 0.50f to 0.18f
    FULL_ARM_L, FULL_ARM_R, FULL_LEG_L, FULL_LEG_R -> 0.50f to 0.06f
    FOOT_L, FOOT_R -> 0.35f to 0.45f
    HAND_L, HAND_R -> 0.50f to 0.20f
    else -> 0.50f to 0.14f
  }
}

@Immutable
data class SpritePartCrop(
  val slot: SpriteSlot,
  val xNorm: Float,
  val yNorm: Float,
  val wNorm: Float,
  val hNorm: Float,
  val pivotX: Float = 0.5f,
  val pivotY: Float = 0.15f,
)

/**
 * Independent per-part custom PNG attachment that anchors cleanly onto a skeleton bone.
 * Empty [imagePath] means the slot uses either the base vector rig ([useVectorFallback] = true)
 * or remains hidden ([useVectorFallback] = false).
 */
@Immutable
data class CustomPartAttachment(
  val slot: SpriteSlot,
  val imagePath: String? = null,
  val useVectorFallback: Boolean = true,
  val visible: Boolean = true,
  val scale: Float = 1.0f,
  val rotationDeg: Float = 0f,
  val offsetXNorm: Float = 0f,
  val offsetYNorm: Float = 0f,
  val pivotX: Float = slot.defaultPivot().first,
  val pivotY: Float = slot.defaultPivot().second,
  val flipH: Boolean = false,
  val layerOffset: Int = 0, // < 0 renders behind base bone, > 0 renders in front
) {
  fun hasCustomPng(): Boolean = !imagePath.isNullOrBlank()

  fun mirroredFor(target: SpriteSlot): CustomPartAttachment = copy(
    slot = target,
    rotationDeg = -rotationDeg,
    offsetXNorm = -offsetXNorm,
    pivotX = (1f - pivotX).coerceIn(0f, 1f),
    flipH = !flipH,
  )
}

enum class CustomCreatorKind(val label: String, val defaultPresetId: String?) {
  HUMAN("Human", "aadmi"),
  ANIMAL("Animal", "wild_lion"),
  BIRD("Bird", "bird_peacock"),
  SCENE("Scene", null),
}

@Immutable
data class CustomSceneTemplate(
  val id: String = UUID.randomUUID().toString(),
  val name: String,
  val imagePath: String? = null,
  val bgColorHex: Long = 0xFF1E293B,
  val zoom: Float = 1.0f,
  val offsetX: Float = 0f,
  val offsetY: Float = 0f,
  val createdAtMs: Long = System.currentTimeMillis(),
)

@Immutable
data class CustomPropTemplate(
  val id: String = UUID.randomUUID().toString(),
  val name: String,
  val imagePath: String,
  val createdAtMs: Long = System.currentTimeMillis(),
)

fun isAnimatedGifPath(path: String?): Boolean =
  !path.isNullOrBlank() && path.trim().lowercase().endsWith(".gif")

enum class BuiltInWheelStyle(val label: String) {
  CAR("Car"),
  BIKE_SPOKE("Bike Spoke"),
  TRUCK("Truck"),
  TRACTOR("Tractor"),
  AUTO_SCOOTER("Auto / Scooter"),
  CART_WOOD("Wooden Cart"),
  CUSTOM_PNG("Custom PNG"),
}

@Immutable
data class CustomWheelAttachment(
  val id: String = UUID.randomUUID().toString(),
  val label: String = "Wheel",
  val xNorm: Float = 0.28f, // 0..1 relative to vehicle body width
  val yNorm: Float = 0.84f, // 0..1 relative to vehicle body height (top=0, bottom=1)
  val radiusNorm: Float = 0.16f, // fraction of body height
  val style: BuiltInWheelStyle = BuiltInWheelStyle.CAR,
  val customImagePath: String? = null,
  val inFrontOfBody: Boolean = true,
  val spinMultiplier: Float = 1.0f,
)

@Immutable
data class CustomVehicleTemplate(
  val id: String = UUID.randomUUID().toString(),
  val name: String,
  val bodyImagePath: String,
  val bodyScale: Float = 1.0f,
  val defaultAutoSpinSpeed: Float = 0f,
  val rotorImagePath: String? = null,
  val rotorXNorm: Float = 0.50f,
  val rotorYNorm: Float = 0.16f,
  val rotorScale: Float = 0.45f,
  val rotorSpinSpeed: Float = 1.4f,
  val wheels: List<CustomWheelAttachment> = emptyList(),
  val createdAtMs: Long = System.currentTimeMillis(),
)

@Immutable
data class TimelineGroup(
  val id: String = UUID.randomUUID().toString(),
  val name: String,
  val elementIds: List<String> = emptyList(),
  val audioTrackIds: List<String> = emptyList(),
  val collapsed: Boolean = true,
  val accentColorHex: Long = 0xFF38BDF8,
  val createdAtMs: Long = System.currentTimeMillis(),
)

@Immutable
data class SavedSceneGroup(
  val id: String = UUID.randomUUID().toString(),
  val name: String,
  val durationMs: Long = 3_000L,
  val elements: List<StageElement> = emptyList(),
  val audioTracks: List<AudioClipTrack> = emptyList(),
  val accentColorHex: Long = 0xFF38BDF8,
  val createdAtMs: Long = System.currentTimeMillis(),
)

/**
 * User-defined extra bone attached to any standard skeleton [parentBone] (e.g., tail, wing, horn,
 * extra arm, braid, ear, ribbon). Supports direct position/length/angle adjustment plus optional
 * transparent PNG artwork.
 */
@Immutable
data class CustomBoneAttachment(
  val id: String = UUID.randomUUID().toString(),
  val name: String,
  val parentBone: BoneId = BoneId.TORSO,
  val offsetXNorm: Float = 0f,
  val offsetYNorm: Float = 0f,
  val lengthNorm: Float = 0.14f,
  val angleDeg: Float = 0f,
  val imagePath: String? = null,
  val scale: Float = 1.0f,
  val pivotX: Float = 0.5f,
  val pivotY: Float = 0.1f,
  val flipH: Boolean = false,
  val layerOffset: Int = 1, // < 0 behind parent, >= 0 in front
  val visible: Boolean = true,
  val swayAmountDeg: Float = 0f,
  val swaySpeed: Float = 1.0f,
  val parentCustomBoneId: String? = null,
  val attachToParentEnd: Boolean = false,
) {
  fun hasCustomPng(): Boolean = !imagePath.isNullOrBlank()
}

enum class CustomRigMode(val label: String) {
  FULL_BODY("Full Body"),
  MULTI_PART("Multi-Part"),
}

/**
 * Node in a user-authored freeform bone hierarchy created in the Custom Rig Editor.
 * Supports both Full-Body single-PNG smooth mesh skinning (via [influenceNorm]) and
 * Multi-Part PNG attachment per bone (via [partImagePath]).
 */
@Immutable
data class RigBoneNode(
  val id: String = UUID.randomUUID().toString(),
  val name: String,
  val parentId: String? = null,
  val startXNorm: Float = 0.50f,
  val startYNorm: Float = 0.55f,
  val endXNorm: Float = 0.50f,
  val endYNorm: Float = 0.38f,
  val influenceNorm: Float = 0.22f,
  val partImagePath: String? = null,
  val partScale: Float = 1.0f,
  val partRotationDeg: Float = 0f,
  val partOffsetXNorm: Float = 0f,
  val partOffsetYNorm: Float = 0f,
  val partPivotX: Float = 0.5f,
  val partPivotY: Float = 0.12f,
  val partFlipH: Boolean = false,
  val layerOrder: Int = 0,
  val visible: Boolean = true,
  val standardRole: BoneId? = null,
  val connectedToParent: Boolean = true,
  val swayAmountDeg: Float = 0f,
  val swaySpeed: Float = 1.0f,
  val pngAnchorXNorm: Float? = null,
  val pngAnchorYNorm: Float? = null,
  val pngBaseAngleDeg: Float? = null,
) {
  fun hasPartPng(): Boolean = !partImagePath.isNullOrBlank()
}

@Immutable
data class CustomRigDefinition(
  val mode: CustomRigMode = CustomRigMode.FULL_BODY,
  val fullBodyImagePath: String? = null,
  val meshCols: Int = 14,
  val meshRows: Int = 18,
  val bones: List<RigBoneNode> = emptyList(),
) {
  fun isActive(): Boolean = bones.isNotEmpty() &&
    (!fullBodyImagePath.isNullOrBlank() || bones.any { it.hasPartPng() })
}

@Immutable
data class CharacterViewData(
  val baseTemplateId: String? = "aadmi",
  val parts: List<CustomPartAttachment> = emptyList(),
  val boneXOffsets: Map<BoneId, Float> = emptyMap(),
  val boneYOffsets: Map<BoneId, Float> = emptyMap(),
  val boneScales: Map<BoneId, Float> = emptyMap(),
  val boneRotations: Map<BoneId, Float> = emptyMap(),
  val extraBoneXOffsets: Map<String, Float> = emptyMap(),
  val extraBoneYOffsets: Map<String, Float> = emptyMap(),
  val extraBoneScales: Map<String, Float> = emptyMap(),
  val extraBoneRotations: Map<String, Float> = emptyMap(),
  val useCreatorExactRig: Boolean = false,
  val customBones: List<CustomBoneAttachment> = emptyList(),
  val customRig: CustomRigDefinition? = null,
) {
  fun allImagePaths(): List<String> =
    parts.mapNotNull { it.imagePath } +
      customBones.mapNotNull { it.imagePath } +
      listOfNotNull(customRig?.fullBodyImagePath) +
      customRig?.bones?.mapNotNull { it.partImagePath }.orEmpty()
}

@Immutable
data class CustomCharacterTemplate(
  val id: String = UUID.randomUUID().toString(),
  val name: String,
  val roleTag: String = "Custom",
  val categoryKind: CustomCreatorKind = CustomCreatorKind.HUMAN,
  val baseTemplateId: String? = "aadmi", // null => Blank skeleton (PNG-only)
  val parts: List<CustomPartAttachment> = emptyList(),
  val boneXOffsets: Map<BoneId, Float> = emptyMap(),
  val boneYOffsets: Map<BoneId, Float> = emptyMap(),
  val boneScales: Map<BoneId, Float> = emptyMap(),
  val boneRotations: Map<BoneId, Float> = emptyMap(),
  val extraBoneXOffsets: Map<String, Float> = emptyMap(),
  val extraBoneYOffsets: Map<String, Float> = emptyMap(),
  val extraBoneScales: Map<String, Float> = emptyMap(),
  val extraBoneRotations: Map<String, Float> = emptyMap(),
  val useCreatorExactRig: Boolean = false,
  val customBones: List<CustomBoneAttachment> = emptyList(),
  val customRig: CustomRigDefinition? = null,
  val frontViewData: CharacterViewData? = null,
  val sideViewData: CharacterViewData? = null,
  val skinColorHex: Long = 0xFFE2AB83,
  val shirtColorHex: Long = 0xFF3B82F6,
  val pantsColorHex: Long = 0xFF1E293B,
  val hairColorHex: Long = 0xFF1C1917,
  val defaultFrontView: Boolean = false,
  val createdAtMs: Long = System.currentTimeMillis(),
) {
  fun hasExplicitDualViews(): Boolean = frontViewData != null || sideViewData != null

  fun supportsView(front: Boolean): Boolean = if (hasExplicitDualViews()) {
    if (front) frontViewData != null else sideViewData != null
  } else {
    front == defaultFrontView
  }

  fun availableViewLabel(): String = when {
    supportsView(true) && supportsView(false) -> "Front + Side"
    supportsView(true) -> "Front"
    else -> "Side / 3/4"
  }

  fun viewDataFor(front: Boolean): CharacterViewData {
    val explicit = if (front) frontViewData else sideViewData
    if (explicit != null) return explicit
    return CharacterViewData(
      baseTemplateId = baseTemplateId,
      parts = parts,
      boneXOffsets = boneXOffsets,
      boneYOffsets = boneYOffsets,
      boneScales = boneScales,
      boneRotations = boneRotations,
      extraBoneXOffsets = extraBoneXOffsets,
      extraBoneYOffsets = extraBoneYOffsets,
      extraBoneScales = extraBoneScales,
      extraBoneRotations = extraBoneRotations,
      useCreatorExactRig = useCreatorExactRig,
      customBones = customBones,
      customRig = customRig,
    )
  }

  fun withViewData(front: Boolean, data: CharacterViewData, makeDefault: Boolean = false): CustomCharacterTemplate {
    val nextFront = if (front) data else frontViewData
    val nextSide = if (!front) data else sideViewData
    val useAsPrimary = makeDefault || (!front && nextFront == null) || (front && nextSide == null) || defaultFrontView == front
    return if (useAsPrimary) {
      copy(
        baseTemplateId = data.baseTemplateId,
        parts = data.parts,
        boneXOffsets = data.boneXOffsets,
        boneYOffsets = data.boneYOffsets,
        boneScales = data.boneScales,
        boneRotations = data.boneRotations,
        extraBoneXOffsets = data.extraBoneXOffsets,
        extraBoneYOffsets = data.extraBoneYOffsets,
        extraBoneScales = data.extraBoneScales,
        extraBoneRotations = data.extraBoneRotations,
        useCreatorExactRig = data.useCreatorExactRig,
        customBones = data.customBones,
        customRig = data.customRig,
        frontViewData = nextFront,
        sideViewData = nextSide,
        defaultFrontView = front,
      )
    } else {
      copy(frontViewData = nextFront, sideViewData = nextSide)
    }
  }

  fun allImagePaths(): Set<String> = buildSet {
    addAll(parts.mapNotNull { it.imagePath })
    addAll(customBones.mapNotNull { it.imagePath })
    customRig?.fullBodyImagePath?.let { add(it) }
    customRig?.bones?.mapNotNull { it.partImagePath }?.let { addAll(it) }
    frontViewData?.allImagePaths()?.let { addAll(it) }
    sideViewData?.allImagePaths()?.let { addAll(it) }
  }

  fun toRigStyle(isFront: Boolean = defaultFrontView): CharacterRigStyle {
    // Imported Creator characters use their exact single view (sideViewData preferred) with zero front-view override
    val vd = sideViewData ?: viewDataFor(defaultFrontView)
    val base = if (!vd.baseTemplateId.isNullOrBlank()) {
      com.example.studio.rig.CharacterPresetCatalog.byId(vd.baseTemplateId).style
    } else {
      CharacterRigStyle(
        presetId = "custom_blank",
        hairStyle = HairStyle.BALD,
        hasCheekBlush = false,
      )
    }
    val exactRig = vd.useCreatorExactRig || useCreatorExactRig ||
      vd.extraBoneXOffsets.isNotEmpty() || vd.extraBoneYOffsets.isNotEmpty() ||
      vd.extraBoneScales.isNotEmpty() || vd.extraBoneRotations.isNotEmpty() ||
      vd.parts.any { it.hasCustomPng() }
    return base.copy(
      presetId = "custom_$id",
      customCharacterId = id,
      customParts = vd.parts,
      customBoneXOffsets = vd.boneXOffsets,
      customBoneYOffsets = vd.boneYOffsets,
      customBoneScales = vd.boneScales,
      customBoneRotations = vd.boneRotations,
      customExtraBoneXOffsets = vd.extraBoneXOffsets,
      customExtraBoneYOffsets = vd.extraBoneYOffsets,
      customExtraBoneScales = vd.extraBoneScales,
      customExtraBoneRotations = vd.extraBoneRotations,
      useCreatorExactRig = exactRig,
      customBones = vd.customBones,
      customRig = vd.customRig,
      customHideUnassignedBase = vd.baseTemplateId.isNullOrBlank() || (vd.customRig?.isActive() == true),
      customSpriteSheetPath = null,
      customPngAsSingleBody = false,
      customSpriteCrops = emptyList(),
      isFrontView = false,
    )
  }
}

enum class AttachBone(val label: String) {
  NONE("Detached"),
  HAND_L("Left Hand"),
  HAND_R("Right Hand"),
  HEAD("Head"),
  TORSO("Torso"),
  VEHICLE_SEAT("Vehicle Seat"),
  VEHICLE_PUSH_HANDS("Push Handle"),
  VEHICLE_HITCH("Trolley Hitch"),
}

enum class PropGroup(val label: String) {
  FRUITS_VEG("Fal & Sabzi"),
  BAGS_CONTAINERS("Jhola, Thaila & Balti"),
  WEAPONS_TOOLS("Lathi, Banduk & Tools"),
  KITCHEN_DAILY("Thali, Cup & Daily"),
  MIC_CAMERA("Mic & Camera"),
  HOME_NATURE("Ghar, Building & Nature"),
}

enum class PropCategory(
  val label: String,
  val isVehicle: Boolean = false,
  val defaultWheelRadius: Float = 0f,
  val isAircraft: Boolean = false,
  val propGroup: PropGroup = PropGroup.KITCHEN_DAILY,
) {
  // 1. Fruits & Vegetables (Fal / Sabzi) - 12 items
  AAM_MANGO("Mango (Aam)", propGroup = PropGroup.FRUITS_VEG),
  KELA_BANANA("Banana Bunch (Kela)", propGroup = PropGroup.FRUITS_VEG),
  SEB_APPLE("Apple (Seb)", propGroup = PropGroup.FRUITS_VEG),
  TARBOOZ_WATERMELON("Watermelon (Tarbooz)", propGroup = PropGroup.FRUITS_VEG),
  SABZI_BASKET("Sabzi Tokri (Basket)", propGroup = PropGroup.FRUITS_VEG),
  SABZI_CRATE("Tomato/Veg Crate", propGroup = PropGroup.FRUITS_VEG),
  SANTRA_ORANGE("Orange (Santra)", propGroup = PropGroup.FRUITS_VEG),
  ANGUR_GRAPES("Grapes (Angur)", propGroup = PropGroup.FRUITS_VEG),
  ANAAR_POMEGRANATE("Pomegranate (Anaar)", propGroup = PropGroup.FRUITS_VEG),
  ANANNAS_PINEAPPLE("Pineapple (Anannas)", propGroup = PropGroup.FRUITS_VEG),
  GAJAR_CARROT("Carrot (Gajar)", propGroup = PropGroup.FRUITS_VEG),
  BHUTTA_CORN("Roasted Corn (Bhutta)", propGroup = PropGroup.FRUITS_VEG),

  // 2. Bags & Containers (Jhola, Thaila, Balti, Dibba, Matka) - 18 items
  JHOLA_BAG("Cloth Jhola", propGroup = PropGroup.BAGS_CONTAINERS),
  THAILA_BAG("Market Thaila", propGroup = PropGroup.BAGS_CONTAINERS),
  SCHOOL_BAG("School Bag", propGroup = PropGroup.BAGS_CONTAINERS),
  BRIEFCASE("Briefcase", propGroup = PropGroup.BAGS_CONTAINERS),
  SUITCASE("Suitcase", propGroup = PropGroup.BAGS_CONTAINERS),
  BALTI_BUCKET("Balti (Bucket)", propGroup = PropGroup.BAGS_CONTAINERS),
  STEEL_DIBBA("Steel Dibba (Box)", propGroup = PropGroup.BAGS_CONTAINERS),
  CLAY_MATKA("Clay Matka (Pot)", propGroup = PropGroup.BAGS_CONTAINERS),
  MILK_CAN("Doodh Can", propGroup = PropGroup.BAGS_CONTAINERS),
  POTLI_POUCH("Potli Pouch", propGroup = PropGroup.BAGS_CONTAINERS),
  BACKPACK("Travel Backpack", propGroup = PropGroup.BAGS_CONTAINERS),
  TIFFIN_BOX("Tiffin Dabba", propGroup = PropGroup.BAGS_CONTAINERS),
  PICNIC_BASKET("Picnic Basket", propGroup = PropGroup.BAGS_CONTAINERS),
  GHEE_POT("Ghee Handi", propGroup = PropGroup.BAGS_CONTAINERS),
  JERRYCAN("Fuel Jerrycan", propGroup = PropGroup.BAGS_CONTAINERS),
  BORI_SACK("Grain Bori (Sack)", propGroup = PropGroup.BAGS_CONTAINERS),
  TRUNK_BOX("Steel Sandook", propGroup = PropGroup.BAGS_CONTAINERS),
  GIFT_BOX("Gift Box", propGroup = PropGroup.BAGS_CONTAINERS),

  // 3. Tools & Weapons (Lathi, Danda, Banduk, Talwar, Tools) - 20 items
  LATHI_STICK("Lathi / Danda", propGroup = PropGroup.WEAPONS_TOOLS),
  BANDUK_RIFLE("Banduk (Rifle)", propGroup = PropGroup.WEAPONS_TOOLS),
  PISTOL_GUN("Pistol", propGroup = PropGroup.WEAPONS_TOOLS),
  TALWAR_SWORD("Talwar (Sword)", propGroup = PropGroup.WEAPONS_TOOLS),
  DHAL_SHIELD("Dhal (Shield)", propGroup = PropGroup.WEAPONS_TOOLS),
  HAMMER("Hammer (Hathoda)", propGroup = PropGroup.WEAPONS_TOOLS),
  AXE_KULHADI("Kulhadi (Axe)", propGroup = PropGroup.WEAPONS_TOOLS),
  JHADU_BROOM("Jhadu (Broom)", propGroup = PropGroup.WEAPONS_TOOLS),
  DARATI_SICKLE("Darati (Sickle)", propGroup = PropGroup.WEAPONS_TOOLS),
  UMBRELLA("Umbrella (Chhata)", propGroup = PropGroup.WEAPONS_TOOLS),
  TRISHUL("Trishul", propGroup = PropGroup.WEAPONS_TOOLS),
  GADA_MACE("Gada (Mace)", propGroup = PropGroup.WEAPONS_TOOLS),
  DHANUSH_BOW("Dhanush (Bow)", propGroup = PropGroup.WEAPONS_TOOLS),
  TIR_ARROW("Tir (Arrow)", propGroup = PropGroup.WEAPONS_TOOLS),
  CHAKRA_DISC("Sudarshan Chakra", propGroup = PropGroup.WEAPONS_TOOLS),
  BELCHA_SHOVEL("Belcha (Shovel)", propGroup = PropGroup.WEAPONS_TOOLS),
  FAWDA_SPADE("Fawda (Spade)", propGroup = PropGroup.WEAPONS_TOOLS),
  WRENCH("Pana (Wrench)", propGroup = PropGroup.WEAPONS_TOOLS),
  SAW_AARI("Aari (Hand Saw)", propGroup = PropGroup.WEAPONS_TOOLS),
  MAGNIFIER("Detective Glass", propGroup = PropGroup.WEAPONS_TOOLS),

  // 4. Kitchen, Park & Daily Life Items - 26 items
  STEEL_THALI("Steel Plate (Thali)", propGroup = PropGroup.KITCHEN_DAILY),
  TEA_CUP("Tea Cup", propGroup = PropGroup.KITCHEN_DAILY),
  TEA_KETTLE("Chai Kettle", propGroup = PropGroup.KITCHEN_DAILY),
  WATER_BOTTLE("Water Bottle", propGroup = PropGroup.KITCHEN_DAILY),
  PHONE("Smartphone", propGroup = PropGroup.KITCHEN_DAILY),
  BOOKS("Books", propGroup = PropGroup.KITCHEN_DAILY),
  STETHOSCOPE("Stethoscope", propGroup = PropGroup.KITCHEN_DAILY),
  JUDGE_GAVEL("Judge Gavel", propGroup = PropGroup.KITCHEN_DAILY),
  LALTEN_LANTERN("Lalten (Lantern)", propGroup = PropGroup.KITCHEN_DAILY),
  TORCH_LIGHT("Torch", propGroup = PropGroup.KITCHEN_DAILY),
  FLOWER_MALA("Flower Mala", propGroup = PropGroup.KITCHEN_DAILY),
  HAND_MIC("Hand / Reporter Mic", propGroup = PropGroup.MIC_CAMERA),
  STANDING_MIC("Standing Stage Mic", propGroup = PropGroup.MIC_CAMERA),
  TABLE_MIC("Table / Podcast Mic", propGroup = PropGroup.MIC_CAMERA),
  PODIUM_MIC("Podium / Goose Mic", propGroup = PropGroup.MIC_CAMERA),
  BOOM_STUDIO_MIC("Boom Studio Mic", propGroup = PropGroup.MIC_CAMERA),
  CRICKET_BAT("Cricket Bat", propGroup = PropGroup.KITCHEN_DAILY),
  PICNIC_MAT("Picnic Chatai (Mat)", propGroup = PropGroup.KITCHEN_DAILY),
  GREEN_GLASS_BOTTLE("Green Glass Bottle", propGroup = PropGroup.KITCHEN_DAILY),
  MINERAL_WATER_BOTTLE("Clear Water Bottle", propGroup = PropGroup.KITCHEN_DAILY),
  LOTA_TUMBLER("Steel Lota / Glass", propGroup = PropGroup.KITCHEN_DAILY),
  TAWA_PAN("Frying Pan (Tawa)", propGroup = PropGroup.KITCHEN_DAILY),
  BELAN_ROLLING("Chakla Belan", propGroup = PropGroup.KITCHEN_DAILY),
  GUITAR("Acoustic Guitar", propGroup = PropGroup.KITCHEN_DAILY),
  DHOLAK("Dholak Drum", propGroup = PropGroup.KITCHEN_DAILY),
  CAMERA_DSLR("DSLR Camera", propGroup = PropGroup.MIC_CAMERA),
  VIDEO_CAMERA("Video Camcorder", propGroup = PropGroup.MIC_CAMERA),
  TRIPOD_CAMERA("Tripod Studio Camera", propGroup = PropGroup.MIC_CAMERA),
  VLOG_ACTION_CAM("Vlog / Action Cam", propGroup = PropGroup.MIC_CAMERA),
  VINTAGE_FILM_CAMERA("Retro Cinema Camera", propGroup = PropGroup.MIC_CAMERA),
  LAPTOP("Laptop", propGroup = PropGroup.KITCHEN_DAILY),
  TROPHY_CUP("Winner Trophy", propGroup = PropGroup.KITCHEN_DAILY),
  NEWSPAPER("Akhbar (Newspaper)", propGroup = PropGroup.KITCHEN_DAILY),
  DIYA_LAMP("Lit Diya Lamp", propGroup = PropGroup.KITCHEN_DAILY),
  CUSTOM_PNG("Custom PNG Prop", propGroup = PropGroup.KITCHEN_DAILY),

  // 5. Furniture, Houses (5), Huts (5), Urban Buildings (5) & Nature Essentials - 25 items
  CHAIR_KURSI("Kursi (Chair)", propGroup = PropGroup.HOME_NATURE),
  TABLE_MEJ("Mej (Table)", propGroup = PropGroup.HOME_NATURE),
  CHARPAI_COT("Charpai (Cot)", propGroup = PropGroup.HOME_NATURE),
  HOUSE_MAKAAN("Pakka Ghar (House)", propGroup = PropGroup.HOME_NATURE),
  HOUSE_DOUBLE_VILLA("2-Manzil Villa", propGroup = PropGroup.HOME_NATURE),
  HOUSE_COTTAGE("Wood Cottage Ghar", propGroup = PropGroup.HOME_NATURE),
  HOUSE_VILLAGE_HAVELI("Gaon Haveli / Veranda", propGroup = PropGroup.HOME_NATURE),
  HOUSE_KACHCHA("Kachcha Mitti Ghar", propGroup = PropGroup.HOME_NATURE),
  JHOPDI_HUT("Gaon Jhopdi (Hut)", propGroup = PropGroup.HOME_NATURE),
  JHOPDI_BAMBOO("Bans (Bamboo) Jhopdi", propGroup = PropGroup.HOME_NATURE),
  JHOPDI_DOME("Gol Khopdi / Round Hut", propGroup = PropGroup.HOME_NATURE),
  JHOPDI_RIVER_CABIN("Nadi Kinare Hut", propGroup = PropGroup.HOME_NATURE),
  JHOPDI_TENT_CAMP("A-Frame Jungle Hut", propGroup = PropGroup.HOME_NATURE),
  BUILDING_APARTMENT("Shahri Flat Building", propGroup = PropGroup.HOME_NATURE),
  BUILDING_GLASS_TOWER("Glass Office Tower", propGroup = PropGroup.HOME_NATURE),
  BUILDING_MARKET_SHOP("Bazaar Dukaan Building", propGroup = PropGroup.HOME_NATURE),
  BUILDING_SKYSCRAPER("Metro Skyscraper", propGroup = PropGroup.HOME_NATURE),
  BUILDING_SCHOOL_HOSPITAL("City Public Building", propGroup = PropGroup.HOME_NATURE),
  PED_TREE("Ped (Tree)", propGroup = PropGroup.HOME_NATURE),
  GHAS_GRASS("Ghas (Grass)", propGroup = PropGroup.HOME_NATURE),
  LIGHT_BULB("Light Bulb", propGroup = PropGroup.HOME_NATURE),
  CHULHA_STOVE("Chulha (Stove)", propGroup = PropGroup.HOME_NATURE),
  ROTI_BREAD("Roti / Chapati", propGroup = PropGroup.HOME_NATURE),
  FIRE_AAG("Aag (Fire)", propGroup = PropGroup.HOME_NATURE),
  WOOD_LAKADI("Lakadi (Wood)", propGroup = PropGroup.HOME_NATURE),

  // 62 Rigged Vehicles & Aircraft
  TRACTOR("Tractor", isVehicle = true, defaultWheelRadius = 0.075f),
  TROLLEY("Tractor Trolley", isVehicle = true, defaultWheelRadius = 0.052f),
  BAILGADI("Bailgadi Cart", isVehicle = true, defaultWheelRadius = 0.078f),
  HORSE_TONGA("Horse Tonga", isVehicle = true, defaultWheelRadius = 0.074f),
  THELA_CART("Thela Pushcart", isVehicle = true, defaultWheelRadius = 0.054f),
  CYCLE_RICKSHAW("Cycle Rickshaw", isVehicle = true, defaultWheelRadius = 0.056f),
  AUTO_RICKSHAW("Auto-Rickshaw", isVehicle = true, defaultWheelRadius = 0.048f),
  E_RICKSHAW("E-Rickshaw", isVehicle = true, defaultWheelRadius = 0.048f),
  BICYCLE("Bicycle", isVehicle = true, defaultWheelRadius = 0.058f),
  SCOOTER("Scooter", isVehicle = true, defaultWheelRadius = 0.048f),
  MOTORBIKE("Motorbike", isVehicle = true, defaultWheelRadius = 0.056f),
  SPORTS_BIKE("Sports Bike", isVehicle = true, defaultWheelRadius = 0.056f),
  CAR("Sedan Car", isVehicle = true, defaultWheelRadius = 0.055f),
  SPORTS_CAR("Sports Car", isVehicle = true, defaultWheelRadius = 0.054f),
  TAXI_CAB("Taxi / Cab", isVehicle = true, defaultWheelRadius = 0.055f),
  SUV_JEEP("SUV / Jeep", isVehicle = true, defaultWheelRadius = 0.060f),
  POLICE_JEEP("Police Jeep", isVehicle = true, defaultWheelRadius = 0.060f),
  AMBULANCE("Ambulance", isVehicle = true, defaultWheelRadius = 0.058f),
  FIRE_TRUCK("Fire Truck", isVehicle = true, defaultWheelRadius = 0.064f),
  DELIVERY_VAN("Delivery Van", isVehicle = true, defaultWheelRadius = 0.058f),
  PICKUP_TEMPO("Pickup Tempo", isVehicle = true, defaultWheelRadius = 0.056f),
  MILK_TANKER("Milk Tanker", isVehicle = true, defaultWheelRadius = 0.062f),
  SCHOOL_BUS("School Bus", isVehicle = true, defaultWheelRadius = 0.062f),
  BUS("City Bus", isVehicle = true, defaultWheelRadius = 0.062f),
  TRUCK("Highway Truck", isVehicle = true, defaultWheelRadius = 0.064f),
  DUMP_TRUCK("Dump Truck", isVehicle = true, defaultWheelRadius = 0.066f),
  TRAIN_ENGINE("Train Engine", isVehicle = true, defaultWheelRadius = 0.068f),
  NAAV_BOAT("Naav (Boat)", isVehicle = true, defaultWheelRadius = 0.05f),
  SPEED_BOAT("Speed Boat", isVehicle = true, defaultWheelRadius = 0.05f),
  AIRPLANE("Hawai Jahaj", isVehicle = true, defaultWheelRadius = 0.045f, isAircraft = true),
  HELICOPTER("Helicopter", isVehicle = true, defaultWheelRadius = 0.055f, isAircraft = true),
  // +31 New Rigged Vehicles
  JEEP_OPEN("Open Thar Jeep", isVehicle = true, defaultWheelRadius = 0.062f),
  BULLDOZER("JCB Bulldozer", isVehicle = true, defaultWheelRadius = 0.064f),
  CRANE_TRUCK("Crane Truck", isVehicle = true, defaultWheelRadius = 0.064f),
  METRO_TRAIN("Metro Train", isVehicle = true, defaultWheelRadius = 0.052f),
  PASSENGER_COACH("Train Bogie", isVehicle = true, defaultWheelRadius = 0.055f),
  FERRY_SHIP("Ferry Ship", isVehicle = true, defaultWheelRadius = 0.05f),
  SUBMARINE("Submarine", isVehicle = true, defaultWheelRadius = 0.05f),
  SPACE_ROCKET("Space Rocket", isVehicle = true, defaultWheelRadius = 0.045f, isAircraft = true),
  HOT_AIR_BALLOON("Hot Air Balloon", isVehicle = true, defaultWheelRadius = 0.045f, isAircraft = true),
  GLIDER_PLANE("Glider Plane", isVehicle = true, defaultWheelRadius = 0.045f, isAircraft = true),
  JET_FIGHTER("Fighter Jet", isVehicle = true, defaultWheelRadius = 0.045f, isAircraft = true),
  CARGO_PLANE("Cargo Plane", isVehicle = true, defaultWheelRadius = 0.048f, isAircraft = true),
  HARVESTER("Crop Harvester", isVehicle = true, defaultWheelRadius = 0.072f),
  ROAD_ROLLER("Road Roller", isVehicle = true, defaultWheelRadius = 0.068f),
  AMBULANCE_VAN("ICU Van", isVehicle = true, defaultWheelRadius = 0.058f),
  FIRE_LADDER("Fire Ladder Van", isVehicle = true, defaultWheelRadius = 0.064f),
  CARGO_RICKSHAW("Loader Rickshaw", isVehicle = true, defaultWheelRadius = 0.048f),
  SKATEBOARD("Skateboard", isVehicle = true, defaultWheelRadius = 0.036f),
  SCOOTY_PINK("Pink Scooty", isVehicle = true, defaultWheelRadius = 0.048f),
  CRUISER_BIKE("Cruiser Bike", isVehicle = true, defaultWheelRadius = 0.056f),
  BULLET_BIKE("Bullet Bike", isVehicle = true, defaultWheelRadius = 0.058f),
  DOUBLE_DECKER_BUS("Double Bus", isVehicle = true, defaultWheelRadius = 0.062f),
  GARBAGE_TRUCK("Kachra Gaadi", isVehicle = true, defaultWheelRadius = 0.062f),
  CEMENT_MIXER("Cement Mixer", isVehicle = true, defaultWheelRadius = 0.064f),
  WATER_TANKER("Water Tanker", isVehicle = true, defaultWheelRadius = 0.062f),
  OIL_TANKER("Petrol Tanker", isVehicle = true, defaultWheelRadius = 0.064f),
  ARMY_TANK("Army Tank", isVehicle = true, defaultWheelRadius = 0.058f),
  CABLE_CAR("Ropeway Cabin", isVehicle = true, defaultWheelRadius = 0.042f, isAircraft = true),
  KAYAK_CANOE("Kayak Boat", isVehicle = true, defaultWheelRadius = 0.05f),
  CRUISE_SHIP("Cruise Ship", isVehicle = true, defaultWheelRadius = 0.05f),
  UFO_SAUCER("UFO Flying Saucer", isVehicle = true, defaultWheelRadius = 0.045f, isAircraft = true),
}

enum class HairStyle(val label: String) {
  BALD("No Cap / Bald"),
  SHORT_CROP("Short"),
  SIDE_PART("Classic"),
  SPIKY_STANDING("Spiky (Khade)"),
  MESSY_TOUSLED("Messy (Bikhre)"),
  TIED_HAIR("Tied (Bandhe)"),
  SWEPT_SIDE_HAIR("Swept Side"),
  MOHAWK_HERO("Hero Spike"),
  MESSY_KID("Messy Kid"),
  LONG_WAVY("Long"),
  LONG_STRAIGHT("Silky Long"),
  BRAID_BUN("Bun"),
  PONYTAIL("Ponytail"),
  WOMAN_LONG_CURLY("Lady Curly"),
  WOMAN_BRAID_GAJRA("Choti & Gajra"),
  WOMAN_HIGH_BUN("High Jooda"),
  HIJAB_DUPATTA("Dupatta"),
  SHIKHA_BALD("Pandit"),
  SILVER_ELDER("Elder"),
  BALD_SIDE_TUFTS("Bald + Tufts"),
  REAL_BASEBALL_CAP("Real Cap"),
  TURBAN_PAGRI("Pagri"),
  REAL_GAMCHA_SAFA("Real Gamcha"),
  SAFA_GROOM("Groom Safa"),
  POLICE_CAP("Police Cap"),
  ARMY_HELMET("Army Helmet"),
  GANDHI_CAP("Topi"),
  CROWN_RAJA("Crown"),
  COWBOY_HAT("Cowboy Hat"),
  WINTER_BEANIE("Winter Cap"),
  FLUFFY_BOB("Fluffy Bob"),
  AFRO_CURLS("Afro Curls"),
  CHEF_TOQUE("Chef Hat / Scarf"),
  JESTER_HAT("Jester Hat"),
  KNIGHT_HELMET("Knight Helmet"),
  SUPERHERO_MASK("Hero Mask"),
  CAVEMAN_SHAG("Caveman Shag"),
  SCIENTIST_WILD("Mad Scientist"),
  TRIBE_SPIKY_BLACK("Tribe Spiky"),
  TRIBE_MESSY_GREY("Tribe Messy"),
  TRIBE_SHAGGY_FULL("Tribe Shaggy"),
  TRIBE_KID_TUFTS("Tribe Kid Tufts"),
  PARK_CURTAIN_SWEEP("Curtain Sweep"),
  PARK_LONG_SIDE_SWEEP("Long Side Sweep"),
}

enum class CharacterOutfit(val label: String) {
  CASUAL("Casual"),
  KURTA_DHOTI("Kurta-Dhoti"),
  DOCTOR_COAT("Doctor Coat"),
  TEACHER_FORMAL("Teacher"),
  VAKIL_COAT("Vakil Coat"),
  JUDGE_ROBE("Judge Robe"),
  POLICE_DAROGA("Daroga"),
  POLICE_SIPAHI("Sipahi"),
  NETAJI_JACKET("Netaji Jacket"),
  DUKANDAR_APRON("Dukandar"),
  DRIVER_UNIFORM("Driver"),
  PUJARI_ANGAVASTRAM("Pandit"),
  SAREE_TRADITIONAL("Saree"),
  FAUJI_CAMO("Fauji Camo"),
  CHEF_APRON("Chef Uniform"),
  MECHANIC_DUNGAREE("Mechanic"),
  NURSE_SCRUBS("Nurse Scrubs"),
  SPORTS_JERSEY("Sports Kit"),
  GROOM_SHERWANI("Sherwani"),
  BRIDE_LEHENGA("Lehenga"),
  RAJA_ROYAL("Royal Robe"),
  DACOIT_VEST("Dacoit Vest"),
  SUPERHERO_SUIT("Hero Suit"),
  SADHU_SAFFRON("Sadhu Robe"),
  WORKER_VEST("Safety Vest"),
  CHECK_SHIRT("Check Shirt"),
  PARTY_DRESS("Ribbon Dress"),
  VEST_LUNGI("Vest-Lungi"),
  GAMCHA_KURTA("Kurta & Gamcha"),
  SALWAR_KAMEEZ("Salwar-Kameez"),
  FROCK_DRESS("Frock"),
  TSHIRT_SHORTS("T-Shirt & Shorts"),
  SCHOOL_UNIFORM("School Uniform"),
  WIDE_GOWN("Wide Flared Gown"),
  ANKLE_MAXI("Ankle Maxi Dress"),
  MINI_SHORTS_CROP("Short Crop Outfit"),
  BEACHWEAR_TWO_PIECE("Beach 2-Piece"),
  MODERN_HOODIE("Modern Hoodie"),
  DENIM_JACKET("Denim Jacket"),
  CAVEMAN_PELT("Caveman Pelt"),
  JESTER_MOTLEY("Jester Motley"),
  KNIGHT_ARMOR("Knight Armor"),
  CAFE_APRON("Cafe / Pizza Apron"),
  PRIEST_CASSOCK("Priest Cassock"),
  BLAZER_SKIRT("Blazer & Skirt"),
  HERO_CAPE_SUIT("Cape Hero Suit"),
  TRENCHCOAT("Trenchcoat"),
  STRIPED_TEE("Striped Top"),
  TRIBE_FUR_PELT("Tribe Fur Pelt"),
  PARK_PLAID_OPEN("Open Check Shirt"),
  PARK_SASH_DRESS("Ribbon Sash Dress"),
}

enum class BackgroundPreset(val label: String, val category: String) {
  // Gaon / Village (10 types)
  GAON_KHET("1. Gaon ka Khet", "Gaon"),
  GAON_CHAUPAL("2. Sadak & Chaupal", "Gaon"),
  GAON_KUAN_TALAB("3. Gaon Kuan & Talab", "Gaon"),
  GAON_MELA("4. Gaon Mela Manch", "Gaon"),
  RAAT_GAON("5. Raat ka Gaon", "Gaon"),
  GAON_BAGICHA("6. Aam ka Bagicha", "Gaon"),
  GAON_NAHAR("7. Gaon Nahar Pul", "Gaon"),
  GAON_PANCHAYAT("8. Gram Panchayat", "Gaon"),
  GAON_HAVELI("9. Purani Haveli", "Gaon"),
  GAON_CHAI_STALL("10. Chai Tapri", "Gaon"),

  // Shahar / City & Bazaar (10 types)
  CITY_HIGHWAY("11. Shahar Highway", "Shahar"),
  CITY_DAYLIGHT_STREET("12. Shahar Market Rd", "Shahar"),
  CITY_SKYLINE_PARK("13. Shahar Park", "Shahar"),
  BAZAAR_MANDI("14. Sabzi Bazaar", "Shahar"),
  MEDICAL_STORE_BAZAAR("15. Medical & Chowk", "Shahar"),
  PARK_PICNIC_TREE("16. Picnic Park Tree", "Shahar"),
  CITY_MALL_PLAZA("17. Shopping Mall", "Shahar"),
  CITY_METRO_STATION("18. Metro Station", "Shahar"),
  CITY_CAFE_STREET("19. City Cafe Street", "Shahar"),
  CITY_NIGHT_BRIDGE("20. Night City Bridge", "Shahar"),

  // Nature & Terrain (12 types)
  NADI_KINARA("21. Nadi ka Kinara", "Nature"),
  PAHAD_VALLEY("22. Pahad & Jharna", "Nature"),
  DESERT_DUNES("23. Registan Desert", "Nature"),
  JUNGLE_PATH("24. Jungle Path", "Nature"),
  KHAI_KHADDA("25. Gehri Khai Khadda", "Nature"),
  KHULA_AASMAN("26. Khula Aasman", "Nature"),
  SNOW_GLACIER("27. Barf Pahad Snow", "Nature"),
  BEACH_OCEAN("28. Samundar Beach", "Nature"),
  WATERFALL_FOREST("29. Jungle Waterfall", "Nature"),
  CAVE_GUPHA("30. Gupha (Cave)", "Nature"),
  SUNSET_MEADOW("31. Shaam Meadow", "Nature"),
  AUTUMN_WOODS("32. Patjhad Forest", "Nature"),

  // Camp, Basti, Mandir & Public (12 types)
  JHOPDI_JHUGGI("33. Jhopdi Basti", "Camp/Public"),
  ARMY_CAMP("34. Army Camp", "Camp/Public"),
  POLICE_THANA("35. Police Thana", "Camp/Public"),
  COURTROOM_KACHAHRI("36. Courtroom", "Camp/Public"),
  SARKARI_DAFTAR("37. Sarkari Daftar", "Camp/Public"),
  MANDIR_TEMPLE("38. Mandir Courtyard", "Camp/Public"),
  CIRCUS_TENT("39. Circus Tent", "Camp/Public"),
  STADIUM_CRICKET("40. Cricket Stadium", "Camp/Public"),
  BANK_COUNTER("41. Bank Counter", "Camp/Public"),
  FIRE_STATION("42. Fire Station", "Camp/Public"),
  POST_OFFICE("43. Post Office", "Camp/Public"),
  MASJID_COURTYARD("44. Prayer Courtyard", "Camp/Public"),

  // School & Medical (6 types)
  HOSPITAL_WARD("45. Aspataal Ward", "School/Med"),
  SCHOOL_CLASSROOM("46. School Class", "School/Med"),
  SCHOOL_PLAYGROUND("47. School Ground", "School/Med"),
  LIBRARY_HALL("48. Pustakalay Hall", "School/Med"),
  SCIENCE_LAB("49. Science Lab", "School/Med"),
  DENTAL_CLINIC("50. Doctor Clinic", "School/Med"),

  // Home & Transport (10 types)
  LIVING_ROOM("51. Living Room", "Home/Travel"),
  AANGAN_RASOI("52. Aangan & Rasoi", "Home/Travel"),
  RAILWAY_STATION("53. Railway Station", "Home/Travel"),
  BUS_STAND("54. Bus Stand", "Home/Travel"),
  AIRPORT_RUNWAY("55. Airport Runway", "Home/Travel"),
  KIDS_BEDROOM("56. Kids Bedroom", "Home/Travel"),
  ROOFTOP_TERRACE("57. Chhat Terrace", "Home/Travel"),
  GARAGE_WORKSHOP("58. Motor Garage", "Home/Travel"),
  PETROL_PUMP("59. Petrol Pump", "Home/Travel"),
  HARBOR_DOCK("60. Ship Harbor", "Home/Travel"),
  CUSTOM_IMAGE("Custom Image", "Custom"),
}

enum class ParticlePreset(val label: String) {
  RAIN("Rain (Baarish)"),
  SNOW("Snowfall"),
  LEAVES("Autumn Leaves"),
  CONFETTI("Confetti Party"),
  SPARKLES("Golden Sparkles"),
  HEARTS("Floating Hearts"),
  FIRE_EMBERS("Fire Embers"),
  SMOKE_MIST("Smoke / Fog"),
  DUST_WIND("Wind & Dust"),
  SPEED_LINES("Anime Speed Lines"),
}

enum class StickerPreset(val label: String, val drawableName: String? = null) {
  SPEECH_BUBBLE("Speech Bubble"),
  THOUGHT_CLOUD("Thought Cloud"),
  COMIC_POW("POW!"),
  COMIC_WOW("WOW!"),
  ARROW_POINTER("Arrow"),
  STAR_BADGE("Star"),
  HEART_BADGE("Heart"),
  CROWN_KING("Crown"),
  LAUGH_EMOJI("Haha!"),
  SUBSCRIBE_BELL("Like & Bell"),
  BUILDING("Building PNG", "sticker_building"),
  VILLAGE_HUT("Hut / Jhopdi", "sticker_hut"),
  SHOP_DUKAAN("Shop / Dukaan", "sticker_shop"),
  HOUSE_MAKAAN("House / Makaan", "sticker_house"),
  TREE_GREEN("Tree / Ped", "sticker_tree"),
  GRASS_PATCH("Grass / Ghas", "sticker_grass"),
  BRICK_WALL("Wall / Deewar", "sticker_wall"),
  CHAIR_WOOD("Chair / Kursi", "sticker_chair"),
  PARK_BENCH("Bench PNG", "sticker_bench"),
  CHARPAI_COT("Charpai PNG", "sticker_charpai"),
}

enum class TransitionType(val label: String) {
  NONE("Hard Cut"),
  CROSSFADE("Crossfade"),
  WIPE_LEFT("Wipe Left"),
  WIPE_RIGHT("Wipe Right"),
  SLIDE_UP("Slide Up"),
  ZOOM_IN("Zoom In"),
  ZOOM_OUT("Zoom Out"),
  FLASH_WHITE("White Flash"),
  DIP_BLACK("Dip Black"),
  WHIP_SPIN("Whip Spin"),
}

enum class ColorFilterPreset(val label: String) {
  NORMAL("Original"),
  WARM_GOLDEN("Golden Hour"),
  COOL_NIGHT("Night Blue"),
  VINTAGE_SEPIA("Sepia"),
  NOIR_BW("Noir B&W"),
  CARTOON_POP("Cartoon Pop"),
  SUNSET_GLOW("Sunset Warm"),
}

enum class OverlayEffectPreset(val label: String) {
  NONE("No Overlay"),
  VIGNETTE("Vignette"),
  CINEMA_BARS("Cinema Bars"),
  FILM_GRAIN("Film Grain"),
  SUNBEAM("Sunbeam Leak"),
  LIGHTNING_FLASH("Lightning Flash"),
  SPOTLIGHT("Spotlight"),
}

enum class FootwearStyle(val label: String) {
  SHOES("Shoes"),
  CHAPPAL("Chappal"),
  BOOTS("Boots"),
  BAREFOOT("Barefoot"),
}

enum class HandHeldProp(val label: String) {
  NONE("None"),
  WALKING_STICK("Chhadi / Stick"),
  BANDUK_RIFLE("Banduk (Gun)"),
  TEER_KAMAN("Teer-Kaman"),
  THAILA_BAG("Thaila (Bag)"),
  TALWAR_SWORD("Talwar (Sword)"),
  UMBRELLA("Chhata (Umbrella)"),
  CHAI_CUP("Chai Cup"),
  LALTAIN_LANTERN("Lalten (Lamp)"),
  MICROPHONE("Mic"),
  KITAB_BOOK("Kitab (Book)"),
  TRISHUL("Trishul"),
  SPEAR_BHALA("Spear / Bhala"),
  AXE_KULHADI("Axe / Kulhadi"),
  WRENCH_PANA("Wrench / Pana"),
  PHONE_MOBILE("Smartphone"),
  WOOD_CLUB("Cave Club"),
}

enum class LiveNatureFx(val label: String, val category: String = "Aag & Pani") {
  // ===== Aag & Pani / Weather (24 items, keeping first 6 intact for saved projects) =====
  FIRE_FLAME("Aag (Fire)", "Aag & Pani"),
  FLOWING_WATER("Bahta Pani", "Aag & Pani"),
  BLOWING_WIND("Hawa (Wind)", "Aag & Pani"),
  FALLING_RAIN("Baarish (Rain)", "Aag & Pani"),
  DRIFTING_CLOUD("Badal (Cloud)", "Aag & Pani"),
  RISING_SMOKE("Dhuan (Smoke)", "Aag & Pani"),
  CAMPFIRE_WOOD("Campfire", "Aag & Pani"),
  CANDLE_GLOW("Mombatti (Candle)", "Aag & Pani"),
  DIYA_LAMP("Mitti Diya", "Aag & Pani"),
  GAS_BURNER_FLAME("Gas Chulha Aag", "Aag & Pani"),
  HOT_TEA_STEAM("Garam Chai Steam", "Aag & Pani"),
  BOILING_POT("Ubalta Patila", "Aag & Pani"),
  TORCH_FLAME("Mashal (Torch)", "Aag & Pani"),
  INCENSE_SMOKE("Agarbatti Dhuan", "Aag & Pani"),
  WATERFALL_STREAM("Jharna (Waterfall)", "Aag & Pani"),
  WATER_FOUNTAIN("Fawara (Fountain)", "Aag & Pani"),
  OCEAN_WAVES("Samundar Lehar", "Aag & Pani"),
  DRIPPING_TAP("Tapakta Nal", "Aag & Pani"),
  RAIN_PUDDLE("Pani Splash", "Aag & Pani"),
  LIGHTNING_BOLT("Bijli Chamak", "Aag & Pani"),
  SHINING_SUN("Suraj (Sun)", "Aag & Pani"),
  CRESCENT_MOON("Chand (Moon)", "Aag & Pani"),
  TWINKLE_STARS("Taare (Stars)", "Aag & Pani"),
  RAINBOW_ARC("Indradhanush", "Aag & Pani"),

  // ===== Dil & Mood (12 items) =====
  BEATING_HEART("Dhadakta Dil", "Dil & Mood"),
  FLOATING_HEARTS("Udte Dil", "Dil & Mood"),
  BROKEN_HEART("Toota Dil", "Dil & Mood"),
  CRYING_TEARS("Aansu (Tears)", "Dil & Mood"),
  SWEAT_DROP("Pasina Boond", "Dil & Mood"),
  ANGER_STEAM("Gussa Bhap", "Dil & Mood"),
  IDEA_BULB("Idea Bulb", "Dil & Mood"),
  SLEEP_ZZZ("Neend (Zzz)", "Dil & Mood"),
  QUESTION_BUBBLE("Sawaal (?)", "Dil & Mood"),
  SHOCK_SPARKS("Jhatka / Shock", "Dil & Mood"),
  MUSIC_NOTES("Sangeet Notes", "Dil & Mood"),
  LAUGH_WAVES("Hasi Waves", "Dil & Mood"),

  // ===== Daily Life (18 items) =====
  CEILING_FAN("Chhat Pankha", "Daily Life"),
  TABLE_FAN("Table Fan", "Daily Life"),
  WALL_CLOCK("Diwar Ghadi", "Daily Life"),
  GLOWING_BULB("Jalata Bulb", "Daily Life"),
  TUBE_LIGHT("Tube Light", "Daily Life"),
  STREET_LAMP("Street Light", "Daily Life"),
  TRAFFIC_SIGNAL("Traffic Light", "Daily Life"),
  POLICE_SIREN("Police Siren", "Daily Life"),
  TV_SCREEN("Live TV Screen", "Daily Life"),
  SPEAKER_BASS("DJ Speaker Bass", "Daily Life"),
  WIFI_SIGNAL("Wi-Fi Signal", "Daily Life"),
  RINGING_PHONE("Phone Ring", "Daily Life"),
  TEMPLE_BELL("Mandir Ghanti", "Daily Life"),
  SPINNING_GEAR("Machine Gear", "Daily Life"),
  PENDULUM_SWING("Ghadi Pendulum", "Daily Life"),
  STEAM_IRON("Press / Iron", "Daily Life"),
  WASHING_DRUM("Washing Machine", "Daily Life"),
  CCTV_CAMERA("CCTV Camera", "Daily Life"),
  BROOM_SWEEP("Jhadu Safai", "Daily Life"),
  VEG_CHOP_TADKA("Sabzi Tadka", "Daily Life"),
  MONEY_FLYING("Udte Paise", "Daily Life"),
  HAMMER_NAIL("Hathoda Hit", "Daily Life"),
  PLANT_WATERING("Paudhe Pani", "Daily Life"),
  DOOR_KNOCK("Darwaza Knock", "Daily Life"),

  // ===== Action & Combat FX =====
  BLOOD_FLOW("Khoon Flow", "Action & FX"),
  BULLET_BLOOD("Goli + Blood", "Action & FX"),
  KNIFE_CUT_BLOOD("Chaku / Talwar Cut", "Action & FX"),

  // ===== Celebration & Nature Life (14 items) =====
  FLYING_BIRD_FLOCK("Udte Pakshi", "Celebration"),
  FLUTTER_BUTTERFLY("Titli (Butterfly)", "Celebration"),
  SWIMMING_FISH("Tairti Machhli", "Celebration"),
  BUZZING_BEE("Madhumakkhi", "Celebration"),
  GLOWING_FIREFLY("Jugnu (Firefly)", "Celebration"),
  BLOOMING_ROSE("Khilta Gulab", "Celebration"),
  FALLING_PETALS("Phool Barsat", "Celebration"),
  SWAYING_GRASS("Hawa Ghaas", "Celebration"),
  SOAP_BUBBLES("Sabun Bulbulay", "Celebration"),
  PARTY_BALLOONS("Udte Gubbare", "Celebration"),
  FLYING_KITE("Patang (Kite)", "Celebration"),
  WAVING_FLAG("Tiranga Flag", "Celebration"),
  SPARKLER_PHULJHARI("Phuljhari", "Celebration"),
  FIREWORK_BURST("Patakha Burst", "Celebration"),
}

enum class StageElementType(val label: String) {
  CHARACTER("Character"),
  PROP_VEHICLE("Vehicle / Prop"),
  BACKGROUND("Scene"),
  IMAGE_PNG("Photo / PNG"),
  VIDEO_CLIP("Video Clip"),
  TEXT_OVERLAY("Text"),
  PARTICLE_FX("Particle FX"),
  STICKER("Sticker"),
  LIVE_FX("Nature FX"),
}

enum class RigBodyForm(val label: String) {
  HUMAN("Human"),
  QUADRUPED("4-Leg Animal"),
  BIRD("Bird / Pakshi"),
  INSECT("Insect / Bug"),
}

enum class CreatureSpecies(val label: String) {
  NONE("Human"),
  // 20 Jungli Janwar (Wild Animals)
  LION("Lion (Sher)"),
  TIGER("Tiger (Bagh)"),
  ELEPHANT("Elephant (Hathi)"),
  BEAR("Bear (Bhalu)"),
  WOLF("Wolf (Bhediya)"),
  FOX("Fox (Lomdi)"),
  DEER("Deer (Hiran)"),
  MONKEY("Monkey (Bandar)"),
  ZEBRA("Zebra"),
  GIRAFFE("Giraffe"),
  LEOPARD("Leopard (Tendua)"),
  CHEETAH("Cheetah"),
  RHINO("Rhino (Genda)"),
  HIPPO("Hippo (Dariyai Ghoda)"),
  KANGAROO("Kangaroo"),
  GORILLA("Gorilla"),
  CROCODILE("Crocodile (Magarmach)"),
  HYENA("Hyena (Lakkadbaggha)"),
  BOAR("Wild Boar (Jangli Suar)"),
  PANDA("Giant Panda"),
  // 20 Paaltu Janwar / Pashu (Domestic & Farm Animals)
  COW("Cow (Gaay)"),
  BUFFALO("Buffalo (Bhains)"),
  DOG("Dog (Kutta)"),
  CAT("Cat (Billi)"),
  HORSE("Horse (Ghoda)"),
  GOAT("Goat (Bakri)"),
  OX("Ox / Bull (Bail)"),
  CAMEL("Camel (Oont)"),
  SHEEP("Sheep (Bhed)"),
  RABBIT("Rabbit (Khargosh)"),
  DONKEY("Donkey (Gadha)"),
  MULE("Mule (Khachchar)"),
  CALF("Calf (Bachhda)"),
  PUPPY("Puppy (Pilla)"),
  KITTEN("Kitten (Billi Baccha)"),
  PIG("Pig (Suar)"),
  YAK("Mountain Yak"),
  BULLOCK("White Bullock"),
  LLAMA("Alpaca / Llama"),
  HEDGEHOG("Hedgehog (Sahi)"),
  // 20 Pakshi (Birds)
  PEACOCK("Peacock (Mor)"),
  EAGLE("Eagle (Baaj)"),
  PARROT("Parrot (Tota)"),
  CROW("Crow (Kauwa)"),
  PIGEON("Pigeon (Kabutar)"),
  SPARROW("Sparrow (Chidiya)"),
  OWL("Owl (Ullu)"),
  DUCK("Duck (Battakh)"),
  ROOSTER("Rooster (Murga)"),
  CRANE("Crane (Bagula)"),
  SWAN("Swan (Hans)"),
  FLAMINGO("Flamingo"),
  KINGFISHER("Kingfisher"),
  WOODPECKER("Woodpecker"),
  VULTURE("Vulture (Giddh)"),
  PENGUIN("Penguin"),
  OSTRICH("Ostrich (Shuturmurg)"),
  DOVE("White Dove"),
  MYNA("Myna Bird"),
  KOEL("Koel (Cuckoo)"),
  // 20 Kida Makode (Insects & Bugs)
  BUTTERFLY("Butterfly (Titli)"),
  HONEYBEE("Honeybee (Madhumakkhi)"),
  ANT("Ant (Chinti)"),
  GRASSHOPPER("Grasshopper (Tidda)"),
  LADYBUG("Ladybug (Bhring)"),
  SPIDER("Spider (Makdi)"),
  DRAGONFLY("Dragonfly (Patanga)"),
  MOSQUITO("Mosquito (Machhar)"),
  CATERPILLAR("Caterpillar (Illi)"),
  SCORPION("Scorpion (Bichhu)"),
  FIREFLY("Firefly (Jugnu)"),
  CRICKET("Cricket (Jhingur)"),
  BEETLE("Beetle (Gubraila)"),
  COCKROACH("Cockroach (Tilchatta)"),
  MOTH("Night Moth (Patanga)"),
  WASP("Wasp (Tataiya)"),
  CENTIPEDE("Centipede (Kankhajura)"),
  SNAIL("Snail (Ghongha)"),
  MANTIS("Praying Mantis"),
  SILKWORM("Silkworm (Resham)"),
}

enum class CharacterCategory(val label: String) {
  VILLAGE("Village"),
  ROLES("Roles"),
  WILD_ANIMALS("Wild Animals"),
  DOMESTIC_ANIMALS("Pashu / Pets"),
  BIRDS("Pakshi / Birds"),
  INSECTS("Kida / Insects"),
  LEADERS("Leaders"),
  DEVI_DEVTA("Devi-Devta"),
  CUTE("Cute"),
  PRIMITIVE_TRIBE("Tribe"),
  CHIBI_PARK("Chibi Park"),
}

enum class VoiceEffect(val label: String, val pitchMultiplier: Float, val speedMultiplier: Float) {
  NORMAL("Normal", 1.0f, 1.0f),
  GIRL("Ladki (Girl)", 1.32f, 1.02f),
  CHILD("Baccha (Child)", 1.56f, 1.06f),
  MAN("Aadami (Man)", 0.80f, 0.98f),
  OLD_MAN("Budha (Old)", 0.74f, 0.92f),
  ROBOT("Robot", 1.0f, 1.0f),
  GHOST("Bhoot (Ghost)", 0.66f, 0.90f),
}

@Immutable
data class TransformKeyframe(
  val id: String = UUID.randomUUID().toString(),
  val timeMs: Long,
  val x: Float = 0.5f,
  val y: Float = 0.68f,
  val scale: Float = 1.0f,
  val rotationDeg: Float = 0f,
  val opacity: Float = 1.0f,
  val curve: InterpolationCurve = InterpolationCurve.LINEAR,
  val flipX: Boolean? = null,
)

@Immutable
data class ActionKeyframe(
  val id: String = UUID.randomUUID().toString(),
  val timeMs: Long,
  val action: CharacterAction,
  val phaseOffsetMs: Long = 0L,
)

@Immutable
data class UpperActionKeyframe(
  val id: String = UUID.randomUUID().toString(),
  val timeMs: Long,
  val action: UpperBodyAction,
  val phaseOffsetMs: Long = 0L,
)

@Immutable
data class LowerActionKeyframe(
  val id: String = UUID.randomUUID().toString(),
  val timeMs: Long,
  val action: LowerBodyAction,
  val phaseOffsetMs: Long = 0L,
)

@Immutable
data class ExpressionKeyframe(
  val id: String = UUID.randomUUID().toString(),
  val timeMs: Long,
  val expression: FacialExpression,
)

@Immutable
data class PoseKeyframe(
  val id: String = UUID.randomUUID().toString(),
  val timeMs: Long,
  val boneAngles: Map<BoneId, Float> = emptyMap(),
  val hipOffsetX: Float = 0f,
  val hipOffsetY: Float = 0f,
  val curve: InterpolationCurve = InterpolationCurve.LINEAR,
)

@Immutable
data class LinkKeyframe(
  val id: String = UUID.randomUUID().toString(),
  val timeMs: Long,
  val parentId: String? = null,
  val attachBone: AttachBone = AttachBone.NONE,
  val offsetX: Float = 0f,
  val offsetY: Float = 0f,
  val offsetRotationDeg: Float = 0f,
  val offsetScale: Float = 1f,
)

@Immutable
data class CameraKeyframe(
  val id: String = UUID.randomUUID().toString(),
  val timeMs: Long,
  val panX: Float = 0f,
  val panY: Float = 0f,
  val zoom: Float = 1.0f,
  val rotationDeg: Float = 0f,
  val shakeIntensity: Float = 0f,
  val curve: InterpolationCurve = InterpolationCurve.LINEAR,
)

@Immutable
data class VolumeKeyframe(
  val id: String = UUID.randomUUID().toString(),
  val timeMs: Long,
  val volume: Float = 1.0f,
)

enum class ClothPattern(val label: String) {
  NONE("Plain"),
  CLASSIC_CHECK("Classic Check"),
  BLACK_RED_CHECK("Black-Red Check"),
  BLACK_WHITE_CHECK("Black-White Check"),
  MULTICOLOR_CHECK("Multi Check"),
  BLACK_RED_STRIPES("Black-Red Line"),
  BLACK_WHITE_STRIPES("Black-White Line"),
  MULTICOLOR_STRIPES("Multi Line"),
  FLORAL_PRINT("Floral Print"),
  POLKA_DOTS("Polka Dots"),
  ZIGZAG_CHEVRON("Zigzag"),
}

enum class GarmentCutStyle(val label: String) {
  NONE("None"),
  SIDE_SLIT("Side Cut"),
  DOUBLE_SLIT("Double Cut"),
  CURVED_HEM("Curved"),
  CENTER_SPLIT("Center Cut"),
}

@Immutable
data class CharacterRigStyle(
  val presetId: String = "kisan",
  val skinColorHex: Long = 0xFFE2AB83,
  val shirtColorHex: Long = 0xFFF8FAFC,
  val pantsColorHex: Long = 0xFFE2E8F0,
  val hairColorHex: Long = 0xFF1C1917,
  val accentColorHex: Long = 0xFFDC2626,
  val shoeColorHex: Long = 0xFF1E293B,
  val hairStyle: HairStyle = HairStyle.TURBAN_PAGRI,
  val outfit: CharacterOutfit = CharacterOutfit.KURTA_DHOTI,
  val bodyBuild: BodyBuild = BodyBuild.STANDARD,
  val footwearStyle: FootwearStyle = FootwearStyle.SHOES,
  val hasGlasses: Boolean = false,
  val hasMoustache: Boolean = false,
  val hasBeard: Boolean = false,
  val hasBindi: Boolean = false,
  val hasTilak: Boolean = false,
  val hasHalo: Boolean = false,
  val hasSunglasses: Boolean = false,
  val hasNeckChain: Boolean = false,
  val hasCheckPattern: Boolean = false,
  val clothPattern: ClothPattern = ClothPattern.NONE,
  val hasDressRibbon: Boolean = false,
  val hasCheekBlush: Boolean = true,
  val hasWrinkles: Boolean = false,
  val hasWalkingStick: Boolean = false,
  val hasGamcha: Boolean = false,
  val heightFactor: Float = 1.0f,
  val widthFactor: Float = 1.0f,
  val bodyForm: RigBodyForm = RigBodyForm.HUMAN,
  val creatureSpecies: CreatureSpecies = CreatureSpecies.NONE,
  val customSpriteSheetPath: String? = null,
  val customPngAsSingleBody: Boolean = false,
  val customSpriteCrops: List<SpritePartCrop> = emptyList(),
  val customCharacterId: String? = null,
  val customParts: List<CustomPartAttachment> = emptyList(),
  val customBoneXOffsets: Map<BoneId, Float> = emptyMap(),
  val customBoneYOffsets: Map<BoneId, Float> = emptyMap(),
  val customBoneScales: Map<BoneId, Float> = emptyMap(),
  val customBoneRotations: Map<BoneId, Float> = emptyMap(),
  val customExtraBoneXOffsets: Map<String, Float> = emptyMap(),
  val customExtraBoneYOffsets: Map<String, Float> = emptyMap(),
  val customExtraBoneScales: Map<String, Float> = emptyMap(),
  val customExtraBoneRotations: Map<String, Float> = emptyMap(),
  val useCreatorExactRig: Boolean = false,
  val customBones: List<CustomBoneAttachment> = emptyList(),
  val customRig: CustomRigDefinition? = null,
  val customHideUnassignedBase: Boolean = false,
  val handProp: HandHeldProp = HandHeldProp.NONE,
  val isFrontView: Boolean = false,
  val artStyle: CharacterArtStyle = CharacterArtStyle.COMIC_CLASSIC,
  val faceStyle: FaceStyle = FaceStyle.DEFAULT_CARTOON,
  val showOutline: Boolean = true,
  val garmentCut: GarmentCutStyle = GarmentCutStyle.SIDE_SLIT,
  val garmentCutDepth: Float = 0.28f,
) {
  fun hasCustomPartOverrides(): Boolean =
    customParts.any { it.hasCustomPng() || !it.visible } || customHideUnassignedBase || (customRig?.isActive() == true)

  fun resolvedHandProp(): HandHeldProp = when {
    handProp != HandHeldProp.NONE -> handProp
    hasWalkingStick -> HandHeldProp.WALKING_STICK
    else -> HandHeldProp.NONE
  }

  fun resolvedClothPattern(): ClothPattern = when {
    clothPattern != ClothPattern.NONE -> clothPattern
    hasCheckPattern -> ClothPattern.CLASSIC_CHECK
    else -> ClothPattern.NONE
  }
}

@Immutable
data class StageElement(
  val id: String = UUID.randomUUID().toString(),
  val name: String,
  val type: StageElementType,
  val zOrder: Int = 0,
  val timelineLane: Int = -1,
  val boneZOffsets: Map<BoneId, Int> = emptyMap(),
  val boneXOffsets: Map<BoneId, Float> = emptyMap(),
  val boneYOffsets: Map<BoneId, Float> = emptyMap(),
  val startMs: Long = 0L,
  val endMs: Long = 10_000L,
  val sourceStartMs: Long = 0L,
  val speed: Float = 1.0f,
  val visible: Boolean = true,
  val locked: Boolean = false,
  val flipX: Boolean = false,
  val flipY: Boolean = false,
  val autoBlink: Boolean = true,
  val manualBlinkUntilMs: Long = 0L,
  val rigStyle: CharacterRigStyle = CharacterRigStyle(),
  val propCategory: PropCategory = PropCategory.TEA_CUP,
  val backgroundPreset: BackgroundPreset = BackgroundPreset.GAON_CHAUPAL,
  val particlePreset: ParticlePreset = ParticlePreset.RAIN,
  val particleIntensity: Float = 0.7f,
  val liveNatureFx: LiveNatureFx = LiveNatureFx.FIRE_FLAME,
  val fxIntensity: Float = 0.85f,
  val stickerPreset: StickerPreset = StickerPreset.SPEECH_BUBBLE,
  val inTransition: TransitionType = TransitionType.NONE,
  val outTransition: TransitionType = TransitionType.NONE,
  val transitionDurationMs: Long = 500L,
  val mediaPath: String? = null,
  val textContent: String = "VectorAnim Studio",
  val textColorHex: Long = 0xFFFFFFFF,
  val textBgHex: Long = 0xAA0F172A,
  val textOutlineHex: Long = 0xFF0F172A,
  val textSizeSp: Float = 24f,
  val autoWheelSpinSpeed: Float = 0f,
  val isFrontView: Boolean = false,
  val colorTintHex: Long = 0L,
  val customVehicleId: String? = null,
  val groupId: String? = null,
  val transformKeyframes: List<TransformKeyframe> = listOf(TransformKeyframe(timeMs = 0L)),
  val actionKeyframes: List<ActionKeyframe> = listOf(ActionKeyframe(timeMs = 0L, action = CharacterAction.IDLE)),
  val upperActionKeyframes: List<UpperActionKeyframe> = emptyList(),
  val lowerActionKeyframes: List<LowerActionKeyframe> = emptyList(),
  val expressionKeyframes: List<ExpressionKeyframe> = listOf(ExpressionKeyframe(timeMs = 0L, expression = FacialExpression.IDLE)),
  val poseKeyframes: List<PoseKeyframe> = emptyList(),
  val linkKeyframes: List<LinkKeyframe> = emptyList(),
)

@Immutable
data class AudioClipTrack(
  val id: String = UUID.randomUUID().toString(),
  val name: String,
  val filePath: String,
  val rawFilePath: String = filePath,
  val voiceEffect: VoiceEffect = VoiceEffect.NORMAL,
  val pitchSemitones: Float = 0f,
  val dspSpeedApplied: Float = 1.0f,
  val boundCharacterId: String? = null,
  val timelineLane: Int = -1,
  val startMs: Long = 0L,
  val durationMs: Long = 3000L,
  val trimStartMs: Long = 0L,
  val trimEndMs: Long = 3000L,
  val speed: Float = 1.0f,
  val volume: Float = 1.0f,
  val muted: Boolean = false,
  val sourceLabel: String = "Offline Audio",
  val amplitudeEnvelope: List<Float> = emptyList(),
  val volumeEnvelope: List<VolumeKeyframe> = emptyList(),
  val groupId: String? = null,
) {
  val effectiveDurationMs: Long
    get() = (((trimEndMs - trimStartMs).coerceAtLeast(100L)) * dspSpeedApplied.coerceIn(0.25f, 4f) / speed.coerceIn(0.25f, 4f)).toLong().coerceAtLeast(100L)
  val endMs: Long
    get() = startMs + effectiveDurationMs
}

@Immutable
data class SavedImageAsset(
  val id: String = UUID.randomUUID().toString(),
  val filePath: String,
  val label: String,
  val addedAtMs: Long = System.currentTimeMillis(),
)

@Immutable
data class StudioProject(
  val id: String = UUID.randomUUID().toString(),
  val title: String = "Gaon Chai Story",
  val durationMs: Long = 8_000L,
  val aspectRatio: AspectRatioPreset = AspectRatioPreset.YOUTUBE_16_9,
  val colorFilter: ColorFilterPreset = ColorFilterPreset.NORMAL,
  val overlayEffect: OverlayEffectPreset = OverlayEffectPreset.NONE,
  val overlayIntensity: Float = 0.65f,
  val updatedAtMs: Long = System.currentTimeMillis(),
  val elements: List<StageElement> = emptyList(),
  val cameraKeyframes: List<CameraKeyframe> = listOf(CameraKeyframe(timeMs = 0L)),
  val audioTracks: List<AudioClipTrack> = emptyList(),
  val timelineGroups: List<TimelineGroup> = emptyList(),
  val savedSceneGroups: List<SavedSceneGroup> = emptyList(),
) {
  fun effectiveContentDurationMs(): Long {
    val maxElEnd = elements.maxOfOrNull { it.endMs } ?: 0L
    val maxAudioEnd = audioTracks.maxOfOrNull { it.endMs } ?: 0L
    return maxOf(maxElEnd, maxAudioEnd, 1_000L).coerceAtMost(3_600_000L)
  }
}

enum class BottomMenuCategory(val label: String) {
  CREATE("Add"),
  ANIMATE("Animate"),
  EDITOR_FX("Editor FX"),
  VOICE("Voice"),
  TIMELINE("Timeline"),
}

enum class BottomSubTool(val label: String, val category: BottomMenuCategory) {
  // Create
  CHARACTERS("Chars", BottomMenuCategory.CREATE),
  VEHICLES("Vehicles", BottomMenuCategory.CREATE),
  DAILY_PROPS("Props", BottomMenuCategory.CREATE),
  NATURE_FX("Live FX", BottomMenuCategory.CREATE),
  SCENES("Scenes", BottomMenuCategory.CREATE),
  MEDIA_IMPORT("Import", BottomMenuCategory.CREATE),

  // Animate
  FULL_ACTIONS("Actions", BottomMenuCategory.ANIMATE),
  HAND_ACTIONS("Hands", BottomMenuCategory.ANIMATE),
  LEG_ACTIONS("Legs", BottomMenuCategory.ANIMATE),
  IK_POSE("Edit", BottomMenuCategory.ANIMATE),
  FACE_BLINK("Face", BottomMenuCategory.ANIMATE),
  LOOK_WARDROBE("Look", BottomMenuCategory.ANIMATE),
  ATTACH_LINK("Link", BottomMenuCategory.ANIMATE),

  // Editor FX
  PARTICLES("Particles", BottomMenuCategory.EDITOR_FX),
  TRANSITIONS("Cut FX", BottomMenuCategory.EDITOR_FX),
  FILTERS_OVERLAYS("Filters", BottomMenuCategory.EDITOR_FX),
  STICKERS("Stickers", BottomMenuCategory.EDITOR_FX),
  TEXT_TITLES("Text", BottomMenuCategory.EDITOR_FX),
  CAMERA_MOTION("Camera", BottomMenuCategory.EDITOR_FX),

  // Voice (Mic + Import + 7 Voice FX + Lip-Sync — TTS removed)
  MIC_VOICE("Mic Record", BottomMenuCategory.VOICE),
  AUDIO_FILES("Import Audio", BottomMenuCategory.VOICE),
  AUDIO_MIX("Voice FX & Mix", BottomMenuCategory.VOICE),

  // Timeline
  MULTI_TRACK("Tracks", BottomMenuCategory.TIMELINE),
  KEYFRAME_EDITOR("Keyframes", BottomMenuCategory.TIMELINE),
}
