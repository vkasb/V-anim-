package com.example.studio.rigforge.model
data class TemplatePreset(
    val id: String,
    val label: String,
    val skinColorHex: Long,
    val shirtColorHex: Long,
    val pantsColorHex: Long,
    val hairColorHex: Long,
    val roleTag: String,
    val defaultCustomBones: List<CustomBoneConfig> = emptyList(),
)

object RigTemplates {
    val humanTemplates = listOf(
        TemplatePreset(
            id = "aadmi",
            label = "Aadmi",
            skinColorHex = 0xFFE2AB83L,
            shirtColorHex = 0xFF3A7CD6L,
            pantsColorHex = 0xFF1F2D3DL,
            hairColorHex = 0xFF1C1717L,
            roleTag = "Hero",
        ),
        TemplatePreset(
            id = "aurat",
            label = "Aurat",
            skinColorHex = 0xFFEAB996L,
            shirtColorHex = 0xFFD9466EL,
            pantsColorHex = 0xFF7C2D5AL,
            hairColorHex = 0xFF181414L,
            roleTag = "Lead",
            defaultCustomBones = listOf(
                CustomBoneConfig(
                    id = "braid_0",
                    name = "Braid",
                    parentBone = BoneId.HEAD,
                    offsetXNorm = -0.06f,
                    offsetYNorm = 0.04f,
                    lengthNorm = 0.19f,
                    angleDeg = 12f,
                    pivotX = 0.5f,
                    pivotY = 0.1f,
                    layerOffset = -2,
                    swayAmountDeg = 7f,
                    swaySpeed = 1.1f,
                )
            ),
        ),
        TemplatePreset(
            id = "baccha",
            label = "Baccha",
            skinColorHex = 0xFFF0C4A0L,
            shirtColorHex = 0xFF10B981L,
            pantsColorHex = 0xFF334155L,
            hairColorHex = 0xFF292524L,
            roleTag = "Kid",
        ),
        TemplatePreset(
            id = "elder",
            label = "Elder",
            skinColorHex = 0xFFD49E78L,
            shirtColorHex = 0xFFF5E6C8L,
            pantsColorHex = 0xFF6B5344L,
            hairColorHex = 0xFFCBD5E1L,
            roleTag = "Wise",
        ),
    )

    val animalTemplates = listOf(
        TemplatePreset(
            id = "cow",
            label = "Cow",
            skinColorHex = 0xFFF1ECE1L,
            shirtColorHex = 0xFF8C583AL,
            pantsColorHex = 0xFF4B372BL,
            hairColorHex = 0xFF2F231CL,
            roleTag = "Farm",
            defaultCustomBones = listOf(
                CustomBoneConfig(
                    id = "tail_cow",
                    name = "Tail",
                    parentBone = BoneId.ROOT,
                    offsetXNorm = -0.18f,
                    offsetYNorm = -0.02f,
                    lengthNorm = 0.18f,
                    angleDeg = 28f,
                    pivotX = 0.5f,
                    pivotY = 0.08f,
                    layerOffset = -1,
                    swayAmountDeg = 14f,
                    swaySpeed = 1.3f,
                )
            ),
        ),
        TemplatePreset(
            id = "dog",
            label = "Dog",
            skinColorHex = 0xFFC88A52L,
            shirtColorHex = 0xFFE5B883L,
            pantsColorHex = 0xFF6E4726L,
            hairColorHex = 0xFF2B1D12L,
            roleTag = "Pet",
            defaultCustomBones = listOf(
                CustomBoneConfig(
                    id = "tail_dog",
                    name = "Tail",
                    parentBone = BoneId.ROOT,
                    offsetXNorm = -0.16f,
                    offsetYNorm = -0.04f,
                    lengthNorm = 0.14f,
                    angleDeg = -36f,
                    pivotX = 0.5f,
                    pivotY = 0.9f,
                    layerOffset = -1,
                    swayAmountDeg = 22f,
                    swaySpeed = 2.6f,
                )
            ),
        ),
        TemplatePreset(
            id = "horse",
            label = "Horse",
            skinColorHex = 0xFF7B4B2AL,
            shirtColorHex = 0xFF9C6639L,
            pantsColorHex = 0xFF3E2723L,
            hairColorHex = 0xFF1F1612L,
            roleTag = "Steed",
            defaultCustomBones = listOf(
                CustomBoneConfig(
                    id = "tail_horse",
                    name = "Tail",
                    parentBone = BoneId.ROOT,
                    offsetXNorm = -0.2f,
                    offsetYNorm = -0.02f,
                    lengthNorm = 0.22f,
                    angleDeg = 22f,
                    pivotX = 0.5f,
                    pivotY = 0.08f,
                    layerOffset = -1,
                    swayAmountDeg = 12f,
                    swaySpeed = 1.4f,
                )
            ),
        ),
        TemplatePreset(
            id = "elephant",
            label = "Elephant",
            skinColorHex = 0xFF8C97A4L,
            shirtColorHex = 0xFF6C7684L,
            pantsColorHex = 0xFF475569L,
            hairColorHex = 0xFFCBD5E1L,
            roleTag = "Wild",
            defaultCustomBones = listOf(
                CustomBoneConfig(
                    id = "trunk_0",
                    name = "Trunk",
                    parentBone = BoneId.HEAD,
                    offsetXNorm = 0.09f,
                    offsetYNorm = 0.03f,
                    lengthNorm = 0.22f,
                    angleDeg = 18f,
                    pivotX = 0.5f,
                    pivotY = 0.08f,
                    layerOffset = 6,
                    swayAmountDeg = 10f,
                    swaySpeed = 0.9f,
                )
            ),
        ),
    )

    val birdTemplates = listOf(
        TemplatePreset(
            id = "sparrow",
            label = "Sparrow",
            skinColorHex = 0xFF9B714CL,
            shirtColorHex = 0xFFD9C2A3L,
            pantsColorHex = 0xFF5D4037L,
            hairColorHex = 0xFF3E2723L,
            roleTag = "Songbird",
            defaultCustomBones = listOf(
                CustomBoneConfig(
                    id = "tail_sparrow",
                    name = "Tail Feather",
                    parentBone = BoneId.TORSO,
                    offsetXNorm = -0.11f,
                    offsetYNorm = 0.03f,
                    lengthNorm = 0.16f,
                    angleDeg = 20f,
                    pivotX = 0.5f,
                    pivotY = 0.1f,
                    layerOffset = -2,
                    swayAmountDeg = 8f,
                    swaySpeed = 1.6f,
                )
            ),
        ),
        TemplatePreset(
            id = "peacock",
            label = "Peacock",
            skinColorHex = 0xFF0E7490L,
            shirtColorHex = 0xFF0284C7L,
            pantsColorHex = 0xFF0F766EL,
            hairColorHex = 0xFFF59E0BL,
            roleTag = "Royal",
            defaultCustomBones = listOf(
                CustomBoneConfig(
                    id = "plume_peacock",
                    name = "Tail Plume",
                    parentBone = BoneId.TORSO,
                    offsetXNorm = -0.14f,
                    offsetYNorm = 0.05f,
                    lengthNorm = 0.28f,
                    angleDeg = 28f,
                    pivotX = 0.5f,
                    pivotY = 0.1f,
                    layerOffset = -3,
                    swayAmountDeg = 9f,
                    swaySpeed = 0.9f,
                )
            ),
        ),
        TemplatePreset(
            id = "parrot",
            label = "Parrot",
            skinColorHex = 0xFF16A34AL,
            shirtColorHex = 0xFF22C55EL,
            pantsColorHex = 0xFFEF4444L,
            hairColorHex = 0xFFFACC15L,
            roleTag = "Tropical",
            defaultCustomBones = listOf(
                CustomBoneConfig(
                    id = "tail_parrot",
                    name = "Tail",
                    parentBone = BoneId.TORSO,
                    offsetXNorm = -0.12f,
                    offsetYNorm = 0.04f,
                    lengthNorm = 0.20f,
                    angleDeg = 24f,
                    pivotX = 0.5f,
                    pivotY = 0.1f,
                    layerOffset = -2,
                    swayAmountDeg = 7f,
                    swaySpeed = 1.2f,
                )
            ),
        ),
        TemplatePreset(
            id = "crow",
            label = "Crow",
            skinColorHex = 0xFF1E293BL,
            shirtColorHex = 0xFF0F172AL,
            pantsColorHex = 0xFF334155L,
            hairColorHex = 0xFF475569L,
            roleTag = "Flier",
        ),
    )

    fun templatesFor(category: StudioCategory): List<TemplatePreset> = when (category) {
        StudioCategory.HUMAN -> humanTemplates
        StudioCategory.ANIMAL -> animalTemplates
        StudioCategory.BIRD -> birdTemplates
        StudioCategory.VEHICLE -> emptyList()
    }

    fun defaultParts(category: StudioCategory): List<PartConfig> {
        val visibleCoreAndSplit = setOf(
            PartSlot.HEAD,
            PartSlot.HAIR,
            PartSlot.EYES,
            PartSlot.MOUTH,
            PartSlot.NECK,
            PartSlot.TORSO,
            PartSlot.UPPER_ARM_L,
            PartSlot.LOWER_ARM_L,
            PartSlot.HAND_L,
            PartSlot.UPPER_ARM_R,
            PartSlot.LOWER_ARM_R,
            PartSlot.HAND_R,
            PartSlot.UPPER_LEG_L,
            PartSlot.LOWER_LEG_L,
            PartSlot.FOOT_L,
            PartSlot.UPPER_LEG_R,
            PartSlot.LOWER_LEG_R,
            PartSlot.FOOT_R,
        )
        return PartSlot.entries.map { slot ->
            val enabled = when (category) {
                StudioCategory.HUMAN -> slot in visibleCoreAndSplit
                StudioCategory.ANIMAL -> slot in visibleCoreAndSplit && slot != PartSlot.HAIR && slot != PartSlot.HAND_L && slot != PartSlot.HAND_R
                StudioCategory.BIRD -> slot in setOf(
                    PartSlot.HEAD, PartSlot.EYES, PartSlot.MOUTH, PartSlot.NECK, PartSlot.TORSO,
                    PartSlot.FULL_ARM_L, PartSlot.FULL_ARM_R,
                    PartSlot.UPPER_LEG_L, PartSlot.LOWER_LEG_L, PartSlot.FOOT_L,
                    PartSlot.UPPER_LEG_R, PartSlot.LOWER_LEG_R, PartSlot.FOOT_R,
                )
                StudioCategory.VEHICLE -> false
            }
            val (defaultOx, defaultOy) = defaultSlotOffset(category, slot)
            PartConfig(
                slot = slot,
                useVectorFallback = true,
                visible = enabled,
                offsetXNorm = defaultOx,
                offsetYNorm = defaultOy,
                pivotX = slot.defaultPivotX,
                pivotY = slot.defaultPivotY,
            )
        }
    }

    fun defaultSlotOffset(category: StudioCategory, slot: PartSlot): Pair<Float, Float> {
        return 0.0f to 0.0f
    }

    fun createProject(category: StudioCategory, preset: TemplatePreset? = null): CharacterProject {
        val chosen = preset ?: templatesFor(category).firstOrNull() ?: humanTemplates.first()
        val parts = defaultParts(category)
        val sideRig = ViewRigData(
            baseTemplateId = chosen.id,
            parts = parts,
            customBones = chosen.defaultCustomBones,
        )
        val frontRig = ViewRigData(
            baseTemplateId = chosen.id,
            parts = parts.map { it.copy() },
            customBones = chosen.defaultCustomBones.map { it.copy() },
        )
        return CharacterProject(
            name = if (category == StudioCategory.HUMAN) "My Character" else "My ${chosen.label}",
            roleTag = chosen.roleTag,
            category = category,
            skinColorHex = chosen.skinColorHex,
            shirtColorHex = chosen.shirtColorHex,
            pantsColorHex = chosen.pantsColorHex,
            hairColorHex = chosen.hairColorHex,
            defaultFrontView = false,
            sideView = sideRig,
            frontView = frontRig,
        )
    }

    val colorSwatches: List<Long> = listOf(
        0xFFE2AB83L, 0xFFF0C4A0L, 0xFFC68642L, 0xFF8D5524L, 0xFFF1ECE1L, 0xFF8C97A4L,
        0xFF3A7CD6L, 0xFF0EA5E9L, 0xFF10B981L, 0xFFF59E0BL, 0xFFD9466EL, 0xFFEF4444L,
        0xFF8B5CF6L, 0xFF1F2D3DL, 0xFF334155L, 0xFF6B5344L, 0xFF1C1717L, 0xFFCBD5E1L,
    )
}
