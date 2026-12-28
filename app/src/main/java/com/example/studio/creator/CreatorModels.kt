package com.example.studio.creator

import com.example.studio.model.BoneId
import com.example.studio.model.CustomCreatorKind
import com.example.studio.model.CustomVehicleTemplate
import com.example.studio.model.SpriteSlot
import java.util.UUID

enum class CreatorCategory(val label: String, val templateId: String?) {
  HUMAN("Human", "aadmi"),
  ANIMAL("Animal", "wild_lion"),
  BIRD("Bird", "bird_peacock"),
  VEHICLE("Vehicle", null);

  fun toCreatorKind(): CustomCreatorKind = when (this) {
    HUMAN -> CustomCreatorKind.HUMAN
    ANIMAL -> CustomCreatorKind.ANIMAL
    BIRD -> CustomCreatorKind.BIRD
    VEHICLE -> CustomCreatorKind.HUMAN
  }
}

enum class CreatorAnimPreset(val label: String) {
  IDLE("Idle"),
  WALK("Walk"),
  RUN("Run"),
  SIT("Sit"),
  WAVE("Wave"),
  TALK("Talk"),
  DANCE("Dance"),
}

enum class CreatorEditMode(val label: String) {
  PNGS("PNGs"),
  BONES("Bones"),
}

enum class CreatorTool(val label: String) {
  MOVE("Move"),
  SIZE("Size"),
  PIVOT("Pivot"),
  LAYER("Layer"),
  ROTATE("Rotate"),
}

enum class CreatorBgMode(val label: String) {
  SOLID("Solid"),
  CHECKER_DARK("Dark Grid"),
  CHECKER_LIGHT("Light Grid"),
}

enum class CreatorBoneKey(val label: String, val standardBoneId: BoneId? = null) {
  TORSO("Torso", BoneId.TORSO),
  NECK("Neck", BoneId.NECK),
  HEAD("Head", BoneId.HEAD),
  CLAVICLE_L("L Collar"),
  UPPER_ARM_L("L Upper Arm", BoneId.UPPER_ARM_L),
  LOWER_ARM_L("L Forearm", BoneId.LOWER_ARM_L),
  HAND_L("L Hand", BoneId.HAND_L),
  CLAVICLE_R("R Collar"),
  UPPER_ARM_R("R Upper Arm", BoneId.UPPER_ARM_R),
  LOWER_ARM_R("R Forearm", BoneId.LOWER_ARM_R),
  HAND_R("R Hand", BoneId.HAND_R),
  HIP_L("L Hip"),
  UPPER_LEG_L("L Thigh", BoneId.UPPER_LEG_L),
  LOWER_LEG_L("L Shin", BoneId.LOWER_LEG_L),
  FOOT_L("L Foot", BoneId.FOOT_L),
  HIP_R("R Hip"),
  UPPER_LEG_R("R Thigh", BoneId.UPPER_LEG_R),
  LOWER_LEG_R("R Shin", BoneId.LOWER_LEG_R),
  FOOT_R("R Foot", BoneId.FOOT_R);

  fun isConnector(): Boolean = this == CLAVICLE_L || this == CLAVICLE_R || this == HIP_L || this == HIP_R

  companion object {
    fun fromBoneId(boneId: BoneId): CreatorBoneKey = entries.first { it.standardBoneId == boneId }
  }
}

data class CreatorPartState(
  val slot: SpriteSlot,
  val imagePath: String? = null,
  val visible: Boolean = true,
  val scale: Float = 1.0f,
  val rotationDeg: Float = 0f,
  val offsetXNorm: Float = 0f,
  val offsetYNorm: Float = 0f,
  val pivotX: Float = slot.defaultPivot().first,
  val pivotY: Float = slot.defaultPivot().second,
  val flipH: Boolean = false,
  val layerOffset: Int = 0,
  val useVectorFallback: Boolean = true,
) {
  fun hasPng(): Boolean = !imagePath.isNullOrBlank()
}

data class CreatorCustomBone(
  val id: String = UUID.randomUUID().toString(),
  val name: String,
  val parentBone: BoneId = BoneId.TORSO,
  val parentCustomBoneId: String? = null,
  val attachToParentEnd: Boolean = true,
  val offsetXNorm: Float = 0f,
  val offsetYNorm: Float = 0f,
  val lengthNorm: Float = 0.14f,
  val angleDeg: Float = 0f,
  val imagePath: String? = null,
  val scale: Float = 1.0f,
  val pivotX: Float = 0.5f,
  val pivotY: Float = 0.12f,
  val flipH: Boolean = false,
  val layerOffset: Int = 1,
  val visible: Boolean = true,
  val swayAmountDeg: Float = 0f,
  val swaySpeed: Float = 1.0f,
) {
  fun hasPng(): Boolean = !imagePath.isNullOrBlank()
}

data class CreatorDraft(
  val category: CreatorCategory = CreatorCategory.HUMAN,
  val name: String = "My Character",
  val faceAlreadyHasEyes: Boolean = false,
  val parts: Map<SpriteSlot, CreatorPartState> = defaultCreatorParts(),
  val useFullArmL: Boolean = false,
  val useFullArmR: Boolean = false,
  val useFullLegL: Boolean = false,
  val useFullLegR: Boolean = false,
  val boneScales: Map<CreatorBoneKey, Float> = emptyMap(),
  val boneRotations: Map<CreatorBoneKey, Float> = emptyMap(),
  val customBones: List<CreatorCustomBone> = emptyList(),
  val bgMode: CreatorBgMode = CreatorBgMode.SOLID,
  val bgColorHex: Long = 0xFFFFF8DC,
  val vehicle: CustomVehicleTemplate = CustomVehicleTemplate(
    name = "My Vehicle",
    bodyImagePath = "",
    wheels = listOf(
      com.example.studio.model.CustomWheelAttachment(label = "Back", xNorm = 0.24f, yNorm = 0.86f, radiusNorm = 0.17f),
      com.example.studio.model.CustomWheelAttachment(label = "Front", xNorm = 0.76f, yNorm = 0.86f, radiusNorm = 0.17f),
    ),
  ),
) {
  fun partFor(slot: SpriteSlot): CreatorPartState = parts[slot] ?: CreatorPartState(slot = slot)

  fun headHasPng(): Boolean = partFor(SpriteSlot.HEAD).hasPng()

  fun isSlotSuppressedByOverlap(slot: SpriteSlot): Boolean = when (slot) {
    SpriteSlot.UPPER_ARM_L, SpriteSlot.LOWER_ARM_L, SpriteSlot.HAND_L -> useFullArmL
    SpriteSlot.FULL_ARM_L -> !useFullArmL
    SpriteSlot.UPPER_ARM_R, SpriteSlot.LOWER_ARM_R, SpriteSlot.HAND_R -> useFullArmR
    SpriteSlot.FULL_ARM_R -> !useFullArmR
    SpriteSlot.UPPER_LEG_L, SpriteSlot.LOWER_LEG_L, SpriteSlot.FOOT_L -> useFullLegL
    SpriteSlot.FULL_LEG_L -> !useFullLegL
    SpriteSlot.UPPER_LEG_R, SpriteSlot.LOWER_LEG_R, SpriteSlot.FOOT_R -> useFullLegR
    SpriteSlot.FULL_LEG_R -> !useFullLegR
    SpriteSlot.EYES -> faceAlreadyHasEyes && headHasPng()
    else -> false
  }

  fun activeSlots(): List<SpriteSlot> = ORDERED_CREATOR_SLOTS.filterNot { isSlotSuppressedByOverlap(it) }

  fun withUpdatedPart(slot: SpriteSlot, transform: (CreatorPartState) -> CreatorPartState): CreatorDraft {
    val updated = transform(partFor(slot))
    return copy(parts = parts + (slot to updated))
  }

  fun withFullArmL(full: Boolean): CreatorDraft = copy(useFullArmL = full)
  fun withFullArmR(full: Boolean): CreatorDraft = copy(useFullArmR = full)
  fun withFullLegL(full: Boolean): CreatorDraft = copy(useFullLegL = full)
  fun withFullLegR(full: Boolean): CreatorDraft = copy(useFullLegR = full)

  fun withBoneScale(key: CreatorBoneKey, value: Float): CreatorDraft =
    copy(boneScales = boneScales + (key to value.coerceIn(0.35f, 3.0f)))

  fun withBoneRotation(key: CreatorBoneKey, deg: Float): CreatorDraft =
    copy(boneRotations = boneRotations + (key to wrapCreatorDeg(deg)))

  fun deleteCustomBoneSafe(boneId: String): CreatorDraft {
    val removed = customBones.firstOrNull { it.id == boneId } ?: return this
    val remaining = customBones
      .filterNot { it.id == boneId }
      .map { cb ->
        if (cb.parentCustomBoneId == boneId) {
          cb.copy(
            parentCustomBoneId = removed.parentCustomBoneId,
            parentBone = removed.parentBone,
            attachToParentEnd = removed.attachToParentEnd,
          )
        } else cb
      }
    return copy(customBones = remaining)
  }
}

val ORDERED_CREATOR_SLOTS: List<SpriteSlot> = listOf(
  SpriteSlot.HEAD,
  SpriteSlot.HAIR,
  SpriteSlot.EYES,
  SpriteSlot.MOUTH,
  SpriteSlot.NECK,
  SpriteSlot.TORSO,
  SpriteSlot.UPPER_ARM_L,
  SpriteSlot.LOWER_ARM_L,
  SpriteSlot.HAND_L,
  SpriteSlot.FULL_ARM_L,
  SpriteSlot.UPPER_ARM_R,
  SpriteSlot.LOWER_ARM_R,
  SpriteSlot.HAND_R,
  SpriteSlot.FULL_ARM_R,
  SpriteSlot.JOINED_ARMS,
  SpriteSlot.UPPER_LEG_L,
  SpriteSlot.LOWER_LEG_L,
  SpriteSlot.FOOT_L,
  SpriteSlot.FULL_LEG_L,
  SpriteSlot.UPPER_LEG_R,
  SpriteSlot.LOWER_LEG_R,
  SpriteSlot.FOOT_R,
  SpriteSlot.FULL_LEG_R,
  SpriteSlot.DHOTI_LEGS,
  SpriteSlot.DHOTI_LEGS_SEATED,
)

fun defaultCreatorParts(): Map<SpriteSlot, CreatorPartState> =
  ORDERED_CREATOR_SLOTS.associateWith { CreatorPartState(slot = it) }

/** Strict Z-index order matching the spec (back to front). */
fun creatorSlotZIndex(slot: SpriteSlot): Int = when (slot) {
  SpriteSlot.UPPER_ARM_L -> -10
  SpriteSlot.LOWER_ARM_L, SpriteSlot.FULL_ARM_L -> -9
  SpriteSlot.HAND_L -> -8
  SpriteSlot.UPPER_LEG_L -> -5
  SpriteSlot.LOWER_LEG_L, SpriteSlot.FULL_LEG_L -> -4
  SpriteSlot.FOOT_L -> -3
  SpriteSlot.UPPER_LEG_R -> 1
  SpriteSlot.LOWER_LEG_R, SpriteSlot.FULL_LEG_R -> 2
  SpriteSlot.FOOT_R -> 3
  SpriteSlot.DHOTI_LEGS, SpriteSlot.DHOTI_LEGS_SEATED -> 3
  SpriteSlot.TORSO -> 4
  SpriteSlot.NECK -> 5
  SpriteSlot.HEAD -> 10
  SpriteSlot.EYES, SpriteSlot.MOUTH -> 12
  SpriteSlot.HAIR -> 14
  SpriteSlot.UPPER_ARM_R -> 15
  SpriteSlot.LOWER_ARM_R, SpriteSlot.FULL_ARM_R -> 16
  SpriteSlot.HAND_R -> 17
  SpriteSlot.JOINED_ARMS -> 18
}

fun wrapCreatorDeg(deg: Float): Float {
  var d = deg % 360f
  if (d > 180f) d -= 360f
  if (d < -180f) d += 360f
  return d
}

/** 25-step immutable undo/redo history stack per category. */
class CreatorHistoryStack<T>(private val maxSteps: Int = 25) {
  private val past = ArrayDeque<T>()
  private val future = ArrayDeque<T>()

  val canUndo: Boolean get() = past.isNotEmpty()
  val canRedo: Boolean get() = future.isNotEmpty()

  fun push(previous: T) {
    if (past.size >= maxSteps) past.removeFirst()
    past.addLast(previous)
    future.clear()
  }

  fun undo(current: T): T? {
    if (past.isEmpty()) return null
    future.addLast(current)
    return past.removeLast()
  }

  fun redo(current: T): T? {
    if (future.isEmpty()) return null
    past.addLast(current)
    return future.removeLast()
  }

  fun clear() {
    past.clear()
    future.clear()
  }
}

sealed interface CreatorSelection {
  data class Part(val slot: SpriteSlot) : CreatorSelection
  data class Bone(val bone: CreatorBoneKey) : CreatorSelection
  data class CustomBone(val id: String) : CreatorSelection
  data class Wheel(val id: String) : CreatorSelection
  data object Rotor : CreatorSelection
  data object Body : CreatorSelection
}
