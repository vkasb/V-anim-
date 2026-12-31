package com.example.studio.data

import com.example.studio.model.StageElement
import com.example.studio.rigforge.draw.PlacedStamp
import com.example.studio.rigforge.model.CustomBoneConfig
import com.example.studio.rigforge.model.PartConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Shared 100% offline in-memory Cut / Copy / Paste clipboard across:
 * - Drawing Studio (stamps & shapes)
 * - Character Creator (layers, body-part style/asset, custom extra bones)
 * - Animator (characters, props, vehicles, text, stickers across scenes)
 */
object StudioClipboard {

    private val _stampClip = MutableStateFlow<PlacedStamp?>(null)
    val stampClip: StateFlow<PlacedStamp?> = _stampClip.asStateFlow()

    private val _customBoneClip = MutableStateFlow<CustomBoneConfig?>(null)
    val customBoneClip: StateFlow<CustomBoneConfig?> = _customBoneClip.asStateFlow()

    private val _partLayerClip = MutableStateFlow<PartConfig?>(null)
    val partLayerClip: StateFlow<PartConfig?> = _partLayerClip.asStateFlow()

    private val _stageElementClip = MutableStateFlow<StageElement?>(null)
    val stageElementClip: StateFlow<StageElement?> = _stageElementClip.asStateFlow()

    fun copyStamp(stamp: PlacedStamp) {
        _stampClip.value = stamp.copy()
    }

    fun pasteStamp(offsetPx: Float = 24f): PlacedStamp? {
        val src = _stampClip.value ?: return null
        return src.copy(
            instanceId = "${src.stampId}_${System.nanoTime()}",
            centerX = (src.centerX + offsetPx).coerceIn(32f, 480f),
            centerY = (src.centerY + offsetPx).coerceIn(32f, 480f),
        )
    }

    fun copyCustomBone(bone: CustomBoneConfig) {
        _customBoneClip.value = bone.copy()
    }

    fun pasteCustomBone(newId: String, offsetNorm: Float = 0.04f): CustomBoneConfig? {
        val src = _customBoneClip.value ?: return null
        return src.copy(
            id = newId,
            name = "${src.name} Copy",
            offsetXNorm = (src.offsetXNorm + offsetNorm).coerceIn(-0.6f, 0.6f),
            offsetYNorm = (src.offsetYNorm + offsetNorm).coerceIn(-0.6f, 0.6f),
        )
    }

    fun copyPartLayer(part: PartConfig) {
        _partLayerClip.value = part.copy()
    }

    fun peekPartLayer(): PartConfig? = _partLayerClip.value

    fun copyStageElement(element: StageElement) {
        _stageElementClip.value = element.copy(
            transformKeyframes = element.transformKeyframes.map { it.copy() },
            poseKeyframes = element.poseKeyframes.map { it.copy(boneAngles = it.boneAngles.toMap()) },
            expressionKeyframes = element.expressionKeyframes.map { it.copy() },
            actionKeyframes = element.actionKeyframes.map { it.copy() },
            upperActionKeyframes = element.upperActionKeyframes.map { it.copy() },
            lowerActionKeyframes = element.lowerActionKeyframes.map { it.copy() },
            linkKeyframes = element.linkKeyframes.map { it.copy() },
        )
    }

    fun pasteStageElement(
        newId: String,
        targetStartMs: Long,
        offsetX: Float = 0.06f,
        offsetY: Float = 0.03f,
    ): StageElement? {
        val src = _stageElementClip.value ?: return null
        val duration = (src.endMs - src.startMs).coerceAtLeast(1000L)
        val deltaMs = targetStartMs - src.startMs
        return src.copy(
            id = newId,
            name = if (src.name.endsWith(" Copy")) src.name else "${src.name} Copy",
            startMs = targetStartMs.coerceAtLeast(0L),
            endMs = (targetStartMs + duration).coerceAtLeast(1000L),
            transformKeyframes = src.transformKeyframes.map { kf ->
                kf.copy(
                    id = "${newId}_tk_${System.nanoTime()}",
                    timeMs = (kf.timeMs + deltaMs).coerceAtLeast(0L),
                    x = (kf.x + offsetX).coerceIn(0.05f, 0.95f),
                    y = (kf.y + offsetY).coerceIn(0.05f, 0.95f),
                )
            },
            poseKeyframes = src.poseKeyframes.map { pk ->
                pk.copy(
                    id = "${newId}_pk_${System.nanoTime()}",
                    timeMs = (pk.timeMs + deltaMs).coerceAtLeast(0L),
                    boneAngles = pk.boneAngles.toMap(),
                )
            },
            expressionKeyframes = src.expressionKeyframes.map { ek ->
                ek.copy(
                    id = "${newId}_ek_${System.nanoTime()}",
                    timeMs = (ek.timeMs + deltaMs).coerceAtLeast(0L),
                )
            },
            actionKeyframes = src.actionKeyframes.map { ak ->
                ak.copy(
                    id = "${newId}_ak_${System.nanoTime()}",
                    timeMs = (ak.timeMs + deltaMs).coerceAtLeast(0L),
                )
            },
            upperActionKeyframes = src.upperActionKeyframes.map { uk ->
                uk.copy(
                    id = "${newId}_uk_${System.nanoTime()}",
                    timeMs = (uk.timeMs + deltaMs).coerceAtLeast(0L),
                )
            },
            lowerActionKeyframes = src.lowerActionKeyframes.map { lk ->
                lk.copy(
                    id = "${newId}_lk_${System.nanoTime()}",
                    timeMs = (lk.timeMs + deltaMs).coerceAtLeast(0L),
                )
            },
            linkKeyframes = src.linkKeyframes.map { lnk ->
                lnk.copy(
                    id = "${newId}_lnk_${System.nanoTime()}",
                    timeMs = (lnk.timeMs + deltaMs).coerceAtLeast(0L),
                )
            },
        )
    }

    fun clearAll() {
        _stampClip.value = null
        _customBoneClip.value = null
        _partLayerClip.value = null
        _stageElementClip.value = null
    }
}
