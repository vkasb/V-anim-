package com.example.studio.rigforge.model
import java.util.UUID

enum class StudioCategory(val label: String) {
    HUMAN("Human"),
    ANIMAL("Animal"),
    BIRD("Bird"),
    VEHICLE("Vehicle");

    val isCharacter: Boolean get() = this != VEHICLE

    fun toCategoryKind(): String = when (this) {
        HUMAN -> "HUMAN"
        ANIMAL -> "ANIMAL"
        BIRD -> "BIRD"
        VEHICLE -> "VEHICLE"
    }
}

enum class ViewSide(val label: String, val folderName: String, val apiKey: String) {
    SIDE("Side / 3/4", "side", "SIDE"),
    FRONT("Front", "front", "FRONT"),
}

enum class EditMode(val label: String) {
    PART_PNG("Part PNG"),
    BONE("Bone"),
}

enum class PreviewAnim(val label: String) {
    IDLE("IDLE"),
    WALK("WALK"),
    RUN("RUN"),
    SIT("SIT"),
    WAVE("WAVE"),
    TALK("TALK"),
    DANCE("DANCE"),
}

enum class BoneId(
    val displayName: String,
    val parent: BoneId?,
    val shortCode: String,
) {
    ROOT("Root", null, "ROOT"),
    TORSO("Torso", ROOT, "TRS"),
    NECK("Neck", TORSO, "NCK"),
    HEAD("Head", NECK, "HD"),
    CLAVICLE_L("Shoulder R", TORSO, "SHR"),
    UPPER_ARM_L("Upper Arm R", CLAVICLE_L, "UAR"),
    LOWER_ARM_L("Lower Arm R", UPPER_ARM_L, "LAR"),
    HAND_L("Hand R", LOWER_ARM_L, "HNDR"),
    CLAVICLE_R("Shoulder L", TORSO, "SHL"),
    UPPER_ARM_R("Upper Arm L", CLAVICLE_R, "UAL"),
    LOWER_ARM_R("Lower Arm L", UPPER_ARM_R, "LAL"),
    HAND_R("Hand L", LOWER_ARM_R, "HNDL"),
    HIP_L("Hip R", ROOT, "HPR"),
    UPPER_LEG_L("Upper Leg R", HIP_L, "ULR"),
    LOWER_LEG_L("Lower Leg R", UPPER_LEG_L, "LLR"),
    FOOT_L("Foot R", LOWER_LEG_L, "FTR"),
    HIP_R("Hip L", ROOT, "HPL"),
    UPPER_LEG_R("Upper Leg L", HIP_R, "ULL"),
    LOWER_LEG_R("Lower Leg L", UPPER_LEG_R, "LLL"),
    FOOT_R("Foot L", LOWER_LEG_R, "FTL"),
}

enum class PartGroup(val label: String) {
    CORE("Core"),
    ARM_L("Arm R"),
    ARM_R("Arm L"),
    LEG_L("Leg R"),
    LEG_R("Leg L"),
    SPECIAL("Special"),
}

enum class PartSlot(
    val displayName: String,
    val group: PartGroup,
    val attachedBone: BoneId,
    val defaultPivotX: Float,
    val defaultPivotY: Float,
    val defaultLayer: Int,
    val isFullLimb: Boolean = false,
) {
    HEAD("Head", PartGroup.CORE, BoneId.HEAD, 0.50f, 0.85f, 10),
    HAIR("Hair", PartGroup.CORE, BoneId.HEAD, 0.50f, 0.45f, 14),
    EYES("Eyes", PartGroup.CORE, BoneId.HEAD, 0.50f, 0.50f, 12),
    MOUTH("Mouth", PartGroup.CORE, BoneId.HEAD, 0.50f, 0.50f, 12),
    NECK("Neck", PartGroup.CORE, BoneId.NECK, 0.50f, 0.88f, 5),
    TORSO("Torso", PartGroup.CORE, BoneId.TORSO, 0.50f, 0.88f, 4),

    // Near arm (displayed as Right Arm) in front of torso
    FULL_ARM_L("Full Arm R", PartGroup.ARM_L, BoneId.UPPER_ARM_L, 0.50f, 0.06f, 16, isFullLimb = true),
    UPPER_ARM_L("Upper Arm R", PartGroup.ARM_L, BoneId.UPPER_ARM_L, 0.50f, 0.14f, 15),
    LOWER_ARM_L("Lower Arm R", PartGroup.ARM_L, BoneId.LOWER_ARM_L, 0.50f, 0.14f, 16),
    HAND_L("Hand R", PartGroup.ARM_L, BoneId.HAND_L, 0.50f, 0.20f, 17),

    // Far arm (displayed as Left Arm) strictly behind ALL legs and torso
    FULL_ARM_R("Full Arm L", PartGroup.ARM_R, BoneId.UPPER_ARM_R, 0.50f, 0.06f, -9, isFullLimb = true),
    UPPER_ARM_R("Upper Arm L", PartGroup.ARM_R, BoneId.UPPER_ARM_R, 0.50f, 0.14f, -10),
    LOWER_ARM_R("Lower Arm L", PartGroup.ARM_R, BoneId.LOWER_ARM_R, 0.50f, 0.14f, -9),
    HAND_R("Hand L", PartGroup.ARM_R, BoneId.HAND_R, 0.50f, 0.20f, -8),

    // Near leg (displayed as Right Leg) in front of far leg, behind torso
    FULL_LEG_L("Full Leg R", PartGroup.LEG_L, BoneId.UPPER_LEG_L, 0.50f, 0.06f, 2, isFullLimb = true),
    UPPER_LEG_L("Upper Leg R", PartGroup.LEG_L, BoneId.UPPER_LEG_L, 0.50f, 0.14f, 1),
    LOWER_LEG_L("Lower Leg R", PartGroup.LEG_L, BoneId.LOWER_LEG_L, 0.50f, 0.14f, 2),
    FOOT_L("Foot R", PartGroup.LEG_L, BoneId.FOOT_L, 0.35f, 0.45f, 3),

    // Far leg (displayed as Left Leg) strictly behind near leg and torso, in front of far arm
    FULL_LEG_R("Full Leg L", PartGroup.LEG_R, BoneId.UPPER_LEG_R, 0.50f, 0.06f, -4, isFullLimb = true),
    UPPER_LEG_R("Upper Leg L", PartGroup.LEG_R, BoneId.UPPER_LEG_R, 0.50f, 0.14f, -5),
    LOWER_LEG_R("Lower Leg L", PartGroup.LEG_R, BoneId.LOWER_LEG_R, 0.50f, 0.14f, -4),
    FOOT_R("Foot L", PartGroup.LEG_R, BoneId.FOOT_R, 0.35f, 0.45f, -3),

    JOINED_ARMS("Joined Arms", PartGroup.SPECIAL, BoneId.TORSO, 0.50f, 0.18f, 18),
    DHOTI_LEGS("Dhoti Legs", PartGroup.SPECIAL, BoneId.ROOT, 0.50f, 0.08f, 3),
    DHOTI_LEGS_SEATED("Dhoti Seated", PartGroup.SPECIAL, BoneId.ROOT, 0.50f, 0.18f, 3);

    val lowerName: String get() = name.lowercase()

    companion object {
        fun fromName(raw: String): PartSlot? = entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
    }
}

data class PartConfig(
    val slot: PartSlot,
    val localAssetId: String? = null,
    val useVectorFallback: Boolean = true,
    val visible: Boolean = true,
    val scale: Float = 1.0f,
    val rotationDeg: Float = 0.0f,
    val offsetXNorm: Float = 0.0f,
    val offsetYNorm: Float = 0.0f,
    val pivotX: Float = slot.defaultPivotX,
    val pivotY: Float = slot.defaultPivotY,
    val flipH: Boolean = false,
    val layerOffset: Int = 0,
)

data class CustomBoneConfig(
    val id: String = UUID.randomUUID().toString().take(8),
    val name: String = "Tail",
    val parentBone: BoneId = BoneId.TORSO,
    /** When non-null, attaches directly to this extra/custom bone instead of a standard BoneId. */
    val parentCustomBoneId: String? = null,
    /** When true, origin locks directly to parent's END point (tip) so chained bones never detach. */
    val attachToParentEnd: Boolean = false,
    val offsetXNorm: Float = 0.0f,
    val offsetYNorm: Float = 0.0f,
    val lengthNorm: Float = 0.14f,
    val angleDeg: Float = 0.0f,
    val localAssetId: String? = null,
    val scale: Float = 1.0f,
    val pivotX: Float = 0.5f,
    val pivotY: Float = 0.1f,
    val flipH: Boolean = false,
    val layerOffset: Int = 1,
    val visible: Boolean = true,
    val swayAmountDeg: Float = 0.0f,
    val swaySpeed: Float = 1.0f,
)

data class ViewRigData(
    val baseTemplateId: String,
    val parts: List<PartConfig>,
    val boneXOffsets: Map<BoneId, Float> = emptyMap(),
    val boneYOffsets: Map<BoneId, Float> = emptyMap(),
    val boneScales: Map<BoneId, Float> = emptyMap(),
    val boneRotations: Map<BoneId, Float> = emptyMap(),
    val customBones: List<CustomBoneConfig> = emptyList(),
) {
    fun getPart(slot: PartSlot): PartConfig {
        return parts.firstOrNull { it.slot == slot } ?: PartConfig(slot = slot, visible = false)
    }

    fun updatePart(slot: PartSlot, transform: (PartConfig) -> PartConfig): ViewRigData {
        val currentList = parts.toMutableList()
        val idx = currentList.indexOfFirst { it.slot == slot }
        val updated = if (idx >= 0) {
            val next = transform(currentList[idx])
            currentList[idx] = next
            next
        } else {
            val next = transform(PartConfig(slot = slot, visible = false))
            currentList.add(next)
            next
        }
        val overlapped = applySmartOverlap(currentList, slot, updated.visible)
        return copy(parts = overlapped)
    }

    fun setBoneOffset(bone: BoneId, x: Float, y: Float): ViewRigData {
        return copy(
            boneXOffsets = boneXOffsets + (bone to x.coerceIn(-1.2f, 1.2f)),
            boneYOffsets = boneYOffsets + (bone to y.coerceIn(-1.2f, 1.2f)),
        )
    }

    fun setBoneScale(bone: BoneId, scale: Float): ViewRigData {
        return copy(boneScales = boneScales + (bone to scale.coerceIn(MIN_BONE_SCALE, MAX_BONE_SCALE)))
    }

    fun setBoneRotation(bone: BoneId, deg: Float): ViewRigData {
        return copy(boneRotations = boneRotations + (bone to deg.coerceIn(-180f, 180f)))
    }

    companion object {
        const val MIN_BONE_SCALE = 0.35f
        const val MAX_BONE_SCALE = 3.0f
    }
}

data class CharacterProject(
    val name: String = "My Character",
    val roleTag: String = "Custom",
    val category: StudioCategory = StudioCategory.HUMAN,
    val skinColorHex: Long = 0xFFE2AB83L,
    val shirtColorHex: Long = 0xFF3B82F6L,
    val pantsColorHex: Long = 0xFF1E293BL,
    val hairColorHex: Long = 0xFF1C1917L,
    val defaultFrontView: Boolean = false,
    /** When true, the uploaded HEAD PNG already includes eyes; separate EYES overlay is hidden & never exported. */
    val headIncludesEyes: Boolean = false,
    val sideView: ViewRigData,
    val frontView: ViewRigData,
) {
    fun viewData(side: ViewSide): ViewRigData = if (side == ViewSide.FRONT) frontView else sideView

    fun updateView(side: ViewSide, transform: (ViewRigData) -> ViewRigData): CharacterProject {
        return if (side == ViewSide.FRONT) {
            copy(frontView = transform(frontView))
        } else {
            copy(sideView = transform(sideView))
        }
    }

    fun primaryViewSide(): ViewSide = if (defaultFrontView) ViewSide.FRONT else ViewSide.SIDE
    fun primaryViewData(): ViewRigData = viewData(primaryViewSide())
}

enum class WheelStyle(val label: String) {
    CAR("Car"),
    BIKE_SPOKE("Bike Spoke"),
    TRUCK("Truck"),
    TRACTOR("Tractor"),
    AUTO_SCOOTER("Auto Scooter"),
    CART_WOOD("Cart Wood"),
    CUSTOM_PNG("Custom PNG");

    companion object {
        fun fromName(raw: String): WheelStyle = entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: CAR
    }
}

data class WheelConfig(
    val id: String = UUID.randomUUID().toString().take(8),
    val label: String = "Wheel 1",
    val xNorm: Float = 0.28f,
    val yNorm: Float = 0.78f,
    val radiusNorm: Float = 0.22f,
    val style: WheelStyle = WheelStyle.CAR,
    val customImageAssetId: String? = null,
    val inFrontOfBody: Boolean = true,
    val spinMultiplier: Float = 1.0f,
)

data class VehicleProject(
    val name: String = "Roadster Rig",
    val bodyAssetId: String? = null,
    val rotorAssetId: String? = null,
    val rotorXNorm: Float = 0.5f,
    val rotorYNorm: Float = 0.14f,
    val rotorScale: Float = 1.0f,
    val rotorSpinSpeed: Float = 0.0f,
    val wheels: List<WheelConfig> = listOf(
        WheelConfig(label = "Front Wheel", xNorm = 0.72f, yNorm = 0.77f, radiusNorm = 0.22f, style = WheelStyle.CAR),
        WheelConfig(label = "Rear Wheel", xNorm = 0.27f, yNorm = 0.77f, radiusNorm = 0.22f, style = WheelStyle.CAR),
    ),
)

data class SceneConfig(
    val name: String = "Village Stage",
    val localAssetId: String? = null,
    val bgColorHex: Long = 0xFF1E293BL,
    val zoom: Float = 1.0f,
    val offsetX: Float = 0.0f,
    val offsetY: Float = 0.0f,
)

object SmartOverlap {
    val splitArmL = setOf(PartSlot.UPPER_ARM_L, PartSlot.LOWER_ARM_L, PartSlot.HAND_L)
    val splitArmR = setOf(PartSlot.UPPER_ARM_R, PartSlot.LOWER_ARM_R, PartSlot.HAND_R)
    val splitLegL = setOf(PartSlot.UPPER_LEG_L, PartSlot.LOWER_LEG_L, PartSlot.FOOT_L)
    val splitLegR = setOf(PartSlot.UPPER_LEG_R, PartSlot.LOWER_LEG_R, PartSlot.FOOT_R)

    fun isFullMode(parts: List<PartConfig>, group: PartGroup): Boolean {
        val fullSlot = when (group) {
            PartGroup.ARM_L -> PartSlot.FULL_ARM_L
            PartGroup.ARM_R -> PartSlot.FULL_ARM_R
            PartGroup.LEG_L -> PartSlot.FULL_LEG_L
            PartGroup.LEG_R -> PartSlot.FULL_LEG_R
            else -> return false
        }
        return parts.firstOrNull { it.slot == fullSlot }?.visible == true
    }

    fun applySmartOverlap(
        parts: List<PartConfig>,
        changedSlot: PartSlot,
        isNowVisible: Boolean,
    ): List<PartConfig> {
        if (!isNowVisible) return parts
        val slotsToHide: Set<PartSlot> = when (changedSlot) {
            PartSlot.FULL_ARM_L -> splitArmL
            PartSlot.FULL_ARM_R -> splitArmR
            PartSlot.FULL_LEG_L -> splitLegL
            PartSlot.FULL_LEG_R -> splitLegR
            in splitArmL -> setOf(PartSlot.FULL_ARM_L)
            in splitArmR -> setOf(PartSlot.FULL_ARM_R)
            in splitLegL -> setOf(PartSlot.FULL_LEG_L)
            in splitLegR -> setOf(PartSlot.FULL_LEG_R)
            else -> return parts
        }
        return parts.map { part ->
            if (part.slot in slotsToHide && part.visible) part.copy(visible = false) else part
        }
    }

    fun switchLimbMode(parts: List<PartConfig>, group: PartGroup, useFull: Boolean): List<PartConfig> {
        val (fullSlot, splitSlots) = when (group) {
            PartGroup.ARM_L -> PartSlot.FULL_ARM_L to splitArmL
            PartGroup.ARM_R -> PartSlot.FULL_ARM_R to splitArmR
            PartGroup.LEG_L -> PartSlot.FULL_LEG_L to splitLegL
            PartGroup.LEG_R -> PartSlot.FULL_LEG_R to splitLegR
            else -> return parts
        }
        return parts.map { part ->
            when {
                part.slot == fullSlot -> part.copy(visible = useFull)
                part.slot in splitSlots -> part.copy(visible = !useFull)
                else -> part
            }
        }
    }
}

fun applySmartOverlap(
    parts: List<PartConfig>,
    changedSlot: PartSlot,
    isNowVisible: Boolean,
): List<PartConfig> = SmartOverlap.applySmartOverlap(parts, changedSlot, isNowVisible)
