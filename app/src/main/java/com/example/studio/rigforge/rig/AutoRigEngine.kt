package com.example.studio.rigforge.rig

import com.example.studio.rigforge.model.BoneId
import com.example.studio.rigforge.model.CustomBoneConfig
import com.example.studio.rigforge.model.PartGroup
import com.example.studio.rigforge.model.SmartOverlap
import com.example.studio.rigforge.model.ViewRigData

/**
 * Pure Kotlin 1-click Auto-Rig engine:
 * - Enforces 2-part legs (UPPER_LEG thigh above knee + LOWER_LEG shin + FOOT below knee)
 *   and split arms so joints bend naturally.
 * - Auto-attaches any custom layer/accessory bone to its matching skeleton bone based on name.
 * - Recomputes clean non-overlapping Z-Order offsets so layers stack correctly.
 */
object AutoRigEngine {

    fun autoRig(view: ViewRigData): ViewRigData {
        // 1. Always enforce split 2-part limbs (above knee thigh + below knee shin + foot)
        var parts = SmartOverlap.switchLimbMode(view.parts, PartGroup.LEG_L, useFull = false)
        parts = SmartOverlap.switchLimbMode(parts, PartGroup.LEG_R, useFull = false)
        parts = SmartOverlap.switchLimbMode(parts, PartGroup.ARM_L, useFull = false)
        parts = SmartOverlap.switchLimbMode(parts, PartGroup.ARM_R, useFull = false)

        // Reset unruly part layer offsets so base anatomy stacks cleanly
        parts = parts.map { it.copy(layerOffset = 0) }

        // 2. Match every custom layer/bone to its ideal parent bone and Z-Order
        val riggedCustomBones = view.customBones.map { cb ->
            val targetBone = guessBoneForLayerName(cb.name, cb.parentBone)
            val targetLayer = guessLayerOffsetForLayerName(cb.name, targetBone)
            cb.copy(
                parentBone = targetBone,
                layerOffset = targetLayer,
            )
        }

        return view.copy(parts = parts, customBones = riggedCustomBones)
    }

    fun guessBoneForLayerName(name: String, fallback: BoneId = BoneId.TORSO): BoneId {
        val n = name.lowercase()
        return when {
            listOf("cap", "hat", "pagdi", "turban", "crown", "hair", "scarf", "glass", "shades", "ear", "jhumka", "bindi", "tilak", "eye", "mouth", "lip", "head", "face").any { it in n } ->
                BoneId.HEAD
            listOf("neck", "haar", "necklace", "collar").any { it in n } ->
                BoneId.TORSO
            listOf("watch", "wrist", "bangle", "kangan").any { it in n } ->
                if ("right" in n || " r" in n) BoneId.LOWER_ARM_L else BoneId.LOWER_ARM_R
            listOf("hand", "palm", "glove", "ring").any { it in n } ->
                if ("left" in n || " l" in n) BoneId.HAND_R else BoneId.HAND_L
            listOf("shoe", "boot", "mojari", "chappal", "sandal", "foot").any { it in n } ->
                if ("left" in n || " l" in n) BoneId.FOOT_R else BoneId.FOOT_L
            listOf("tamad", "dhaga", "payal", "anklet", "shin", "lower leg").any { it in n } ->
                if ("left" in n || " l" in n) BoneId.LOWER_LEG_R else BoneId.LOWER_LEG_L
            listOf("pant", "jean", "short", "pajama", "salwar", "thigh", "upper leg").any { it in n } ->
                if ("left" in n || " l" in n) BoneId.UPPER_LEG_R else BoneId.UPPER_LEG_L
            listOf("dhoti", "skirt").any { it in n } ->
                BoneId.ROOT
            listOf("kurta", "shirt", "coat", "jacket", "suit", "frock", "saree", "dupatta", "torso", "vest").any { it in n } ->
                BoneId.TORSO
            else -> fallback
        }
    }

    fun guessLayerOffsetForLayerName(name: String, bone: BoneId): Int {
        val n = name.lowercase()
        return when {
            listOf("cap", "hat", "pagdi", "turban", "crown").any { it in n } -> 8
            listOf("glass", "shades", "bindi", "tilak", "ear", "jhumka").any { it in n } -> 7
            listOf("hair", "scarf").any { it in n } -> 6
            listOf("haar", "necklace").any { it in n } -> 6
            listOf("watch", "bangle", "kangan", "tamad", "dhaga", "payal").any { it in n } -> 5
            listOf("shoe", "boot", "mojari", "chappal", "sandal").any { it in n } -> 4
            listOf("kurta", "coat", "jacket", "suit", "saree", "frock", "salwar kameez").any { it in n } -> 3
            bone == BoneId.HEAD -> 5
            else -> 2
        }
    }
}
