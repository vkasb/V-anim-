package com.example.studio.rigforge.rig
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.studio.rigforge.model.CharacterProject
import com.example.studio.rigforge.model.CustomBoneConfig
import com.example.studio.rigforge.model.PartSlot
import com.example.studio.rigforge.model.StudioCategory
import com.example.studio.rigforge.model.ViewSide

object VectorPartRenderer {

    fun DrawScope.drawVectorPart(
        slot: PartSlot,
        project: CharacterProject,
        viewSide: ViewSide,
        boxW: Float,
        boxH: Float,
        pivotPx: Offset,
        animPose: AnimPose,
    ) {
        val skin = Color(project.skinColorHex)
        val shirt = Color(project.shirtColorHex)
        val pants = Color(project.pantsColorHex)
        val hair = Color(project.hairColorHex)
        val outline = Color(0xFF0A0D12).copy(alpha = 0.55f)
        val strokeW = (boxW.coerceAtLeast(boxH) * 0.032f).coerceIn(1.2f, 3.2f)

        val left = -pivotPx.x
        val top = -pivotPx.y
        val cx = left + boxW * 0.5f
        val cy = top + boxH * 0.5f
        val isFront = viewSide == ViewSide.FRONT

        when (project.category) {
            StudioCategory.HUMAN -> drawHumanPart(
                slot, skin, shirt, pants, hair, outline, strokeW,
                left, top, boxW, boxH, cx, cy, isFront, animPose,
            )

            StudioCategory.ANIMAL -> drawAnimalPart(
                slot, skin, shirt, pants, hair, outline, strokeW,
                left, top, boxW, boxH, cx, cy, isFront, animPose,
            )

            StudioCategory.BIRD -> drawBirdPart(
                slot, skin, shirt, pants, hair, outline, strokeW,
                left, top, boxW, boxH, cx, cy, isFront, animPose,
            )

            StudioCategory.VEHICLE -> Unit
        }
    }

    private fun DrawScope.drawHumanPart(
        slot: PartSlot,
        skin: Color,
        shirt: Color,
        pants: Color,
        hair: Color,
        outline: Color,
        strokeW: Float,
        left: Float,
        top: Float,
        w: Float,
        h: Float,
        cx: Float,
        cy: Float,
        isFront: Boolean,
        animPose: AnimPose,
    ) {
        when (slot) {
            PartSlot.HEAD -> {
                drawOval(skin, Offset(left + w * 0.08f, top + h * 0.04f), Size(w * 0.84f, h * 0.90f))
                drawOval(outline, Offset(left + w * 0.08f, top + h * 0.04f), Size(w * 0.84f, h * 0.90f), style = Stroke(strokeW))
                // Subtle ear(s)
                if (isFront) {
                    drawOval(skin, Offset(left + w * 0.01f, cy - h * 0.08f), Size(w * 0.14f, h * 0.22f))
                    drawOval(skin, Offset(left + w * 0.85f, cy - h * 0.08f), Size(w * 0.14f, h * 0.22f))
                } else {
                    drawOval(skin, Offset(left + w * 0.16f, cy - h * 0.07f), Size(w * 0.15f, h * 0.22f))
                    drawOval(outline, Offset(left + w * 0.16f, cy - h * 0.07f), Size(w * 0.15f, h * 0.22f), style = Stroke(strokeW * 0.8f))
                }
            }

            PartSlot.HAIR -> {
                // Vector hair cap aligned to sit cleanly across the crown of the head (uploaded PNGs use exact box bounds)
                val crownTop = top - h * 0.23f
                val capH = h * 0.34f
                val path = Path().apply {
                    moveTo(left + w * 0.14f, crownTop + capH * 0.92f)
                    cubicTo(
                        left + w * 0.12f, crownTop + capH * 0.04f,
                        left + w * 0.88f, crownTop + capH * 0.04f,
                        left + w * 0.84f, crownTop + capH * 0.66f,
                    )
                    if (isFront) {
                        cubicTo(
                            left + w * 0.68f, crownTop + capH * 0.42f,
                            left + w * 0.32f, crownTop + capH * 0.42f,
                            left + w * 0.14f, crownTop + capH * 0.92f,
                        )
                    } else {
                        cubicTo(
                            left + w * 0.68f, crownTop + capH * 0.40f,
                            left + w * 0.36f, crownTop + capH * 0.50f,
                            left + w * 0.24f, crownTop + capH * 1.15f,
                        )
                        lineTo(left + w * 0.14f, crownTop + capH * 0.92f)
                    }
                    close()
                }
                drawPath(path, hair)
                drawPath(path, outline, style = Stroke(strokeW * 0.8f))
            }

            PartSlot.EYES -> {
                val eyeScaleY = (1f - animPose.blinkAmount * 0.88f).coerceAtLeast(0.12f)
                val eyeH = h * 0.28f * eyeScaleY
                val eyeY = cy - eyeH * 0.5f
                val gazeShift = animPose.eyeGazeX * w * 0.032f
                if (isFront) {
                    val ew = w * 0.14f
                    drawOval(Color.White, Offset(cx - w * 0.20f, eyeY), Size(ew, eyeH))
                    drawOval(outline, Offset(cx - w * 0.20f, eyeY), Size(ew, eyeH), style = Stroke(strokeW * 0.45f))
                    drawOval(Color.White, Offset(cx + w * 0.06f, eyeY), Size(ew, eyeH))
                    drawOval(outline, Offset(cx + w * 0.06f, eyeY), Size(ew, eyeH), style = Stroke(strokeW * 0.45f))
                    val pSize = (ew * 0.56f).coerceAtMost(eyeH)
                    drawCircle(Color(0xFF0F172A), pSize * 0.5f, Offset(cx - w * 0.13f + gazeShift, cy))
                    drawCircle(Color(0xFF0F172A), pSize * 0.5f, Offset(cx + w * 0.13f + gazeShift, cy))
                } else {
                    val ew = w * 0.16f
                    drawOval(Color.White, Offset(cx + w * 0.01f, eyeY), Size(ew, eyeH))
                    drawOval(outline, Offset(cx + w * 0.01f, eyeY), Size(ew, eyeH), style = Stroke(strokeW * 0.45f))
                    val pSize = (ew * 0.56f).coerceAtMost(eyeH)
                    drawCircle(Color(0xFF0F172A), pSize * 0.5f, Offset(cx + w * 0.12f + gazeShift, cy))
                }
            }

            PartSlot.MOUTH -> {
                val open = animPose.talkMouthOpen
                val sx = cx + if (isFront) 0f else w * 0.08f
                if (open > 0.08f) {
                    val mh = h * (0.14f + 0.34f * open)
                    val mw = w * (0.30f + 0.08f * (1f - open))
                    drawOval(
                        Color(0xFF7F1D1D),
                        Offset(sx - mw * 0.5f, cy - mh * 0.5f),
                        Size(mw, mh),
                    )
                    if (open > 0.35f) {
                        drawRoundRect(
                            Color(0xFFF8FAFC),
                            Offset(sx - mw * 0.34f, cy - mh * 0.42f),
                            Size(mw * 0.68f, mh * 0.24f),
                            CornerRadius(mw * 0.08f, mw * 0.08f),
                        )
                    }
                    drawOval(
                        Color(0xFF450A0A),
                        Offset(sx - mw * 0.5f, cy - mh * 0.5f),
                        Size(mw, mh),
                        style = Stroke(strokeW * 0.7f),
                    )
                } else {
                    val smile = Path().apply {
                        moveTo(sx - w * 0.16f, cy - h * 0.05f)
                        quadraticTo(sx, cy + h * 0.18f, sx + w * 0.16f, cy - h * 0.05f)
                    }
                    drawPath(smile, Color(0xFF7C2D12), style = Stroke(strokeW * 1.15f))
                }
            }

            PartSlot.NECK -> {
                drawRoundRect(
                    skin,
                    Offset(left + w * 0.18f, top + h * 0.08f),
                    Size(w * 0.64f, h * 0.90f),
                    CornerRadius(w * 0.25f, w * 0.25f),
                )
            }

            PartSlot.TORSO -> {
                val shirtPath = Path().apply {
                    moveTo(left + w * 0.16f, top + h * 0.14f)
                    quadraticTo(left + w * 0.50f, top + h * 0.02f, left + w * 0.84f, top + h * 0.14f)
                    quadraticTo(left + w * 0.94f, top + h * 0.18f, left + w * 0.86f, top + h * 0.94f)
                    lineTo(left + w * 0.14f, top + h * 0.94f)
                    quadraticTo(left + w * 0.06f, top + h * 0.18f, left + w * 0.16f, top + h * 0.14f)
                    close()
                }
                drawPath(shirtPath, shirt)
                drawPath(shirtPath, outline, style = Stroke(strokeW))
                // Collar highlight
                drawRoundRect(
                    Color.White.copy(alpha = 0.22f),
                    Offset(cx - w * 0.18f, top + h * 0.09f),
                    Size(w * 0.36f, h * 0.10f),
                    CornerRadius(w * 0.12f, w * 0.12f),
                )
                // Belt strip
                drawRoundRect(
                    pants.copy(alpha = 0.95f),
                    Offset(left + w * 0.14f, top + h * 0.82f),
                    Size(w * 0.72f, h * 0.13f),
                    CornerRadius(w * 0.06f, w * 0.06f),
                )
            }

            PartSlot.UPPER_ARM_L, PartSlot.UPPER_ARM_R -> {
                drawRoundRect(shirt, Offset(left + w * 0.12f, top), Size(w * 0.76f, h * 0.96f), CornerRadius(w * 0.36f, w * 0.36f))
                drawRoundRect(outline, Offset(left + w * 0.12f, top), Size(w * 0.76f, h * 0.96f), CornerRadius(w * 0.36f, w * 0.36f), style = Stroke(strokeW))
            }

            PartSlot.LOWER_ARM_L, PartSlot.LOWER_ARM_R -> {
                drawRoundRect(skin, Offset(left + w * 0.16f, top), Size(w * 0.68f, h * 0.96f), CornerRadius(w * 0.32f, w * 0.32f))
                drawRoundRect(outline, Offset(left + w * 0.16f, top), Size(w * 0.68f, h * 0.96f), CornerRadius(w * 0.32f, w * 0.32f), style = Stroke(strokeW))
            }

            PartSlot.HAND_L, PartSlot.HAND_R -> {
                drawOval(skin, Offset(left + w * 0.14f, top + h * 0.05f), Size(w * 0.72f, h * 0.82f))
                drawOval(outline, Offset(left + w * 0.14f, top + h * 0.05f), Size(w * 0.72f, h * 0.82f), style = Stroke(strokeW * 0.8f))
            }

            PartSlot.FULL_ARM_L, PartSlot.FULL_ARM_R -> {
                // Upper sleeve + lower forearm in one mesh
                drawRoundRect(shirt, Offset(left + w * 0.14f, top), Size(w * 0.72f, h * 0.48f), CornerRadius(w * 0.32f, w * 0.32f))
                drawRoundRect(skin, Offset(left + w * 0.20f, top + h * 0.40f), Size(w * 0.60f, h * 0.56f), CornerRadius(w * 0.28f, w * 0.28f))
                drawRoundRect(outline, Offset(left + w * 0.14f, top), Size(w * 0.72f, h * 0.48f), CornerRadius(w * 0.32f, w * 0.32f), style = Stroke(strokeW))
            }

            PartSlot.UPPER_LEG_L, PartSlot.UPPER_LEG_R -> {
                drawRoundRect(pants, Offset(left + w * 0.10f, top), Size(w * 0.80f, h * 0.96f), CornerRadius(w * 0.34f, w * 0.34f))
                drawRoundRect(outline, Offset(left + w * 0.10f, top), Size(w * 0.80f, h * 0.96f), CornerRadius(w * 0.34f, w * 0.34f), style = Stroke(strokeW))
            }

            PartSlot.LOWER_LEG_L, PartSlot.LOWER_LEG_R -> {
                drawRoundRect(pants, Offset(left + w * 0.14f, top), Size(w * 0.72f, h * 0.96f), CornerRadius(w * 0.30f, w * 0.30f))
                drawRoundRect(outline, Offset(left + w * 0.14f, top), Size(w * 0.72f, h * 0.96f), CornerRadius(w * 0.30f, w * 0.30f), style = Stroke(strokeW))
            }

            PartSlot.FOOT_L, PartSlot.FOOT_R -> {
                // Local +Y aligns forward along FOOT bone (ankle -> toe) after boneAngleDeg - 90°
                drawRoundRect(hair, Offset(left + w * 0.22f, top + h * 0.08f), Size(w * 0.56f, h * 0.84f), CornerRadius(w * 0.26f, w * 0.26f))
                drawRoundRect(outline, Offset(left + w * 0.22f, top + h * 0.08f), Size(w * 0.56f, h * 0.84f), CornerRadius(w * 0.26f, w * 0.26f), style = Stroke(strokeW * 0.8f))
            }

            PartSlot.FULL_LEG_L, PartSlot.FULL_LEG_R -> {
                drawRoundRect(pants, Offset(left + w * 0.16f, top), Size(w * 0.68f, h * 0.88f), CornerRadius(w * 0.3f, w * 0.3f))
                drawRoundRect(hair, Offset(left + w * 0.10f, top + h * 0.84f), Size(w * 0.86f, h * 0.14f), CornerRadius(w * 0.18f, w * 0.18f))
                drawRoundRect(outline, Offset(left + w * 0.16f, top), Size(w * 0.68f, h * 0.88f), CornerRadius(w * 0.3f, w * 0.3f), style = Stroke(strokeW))
            }

            PartSlot.JOINED_ARMS -> {
                drawRoundRect(shirt, Offset(left, top + h * 0.2f), Size(w, h * 0.56f), CornerRadius(h * 0.25f, h * 0.25f))
                drawOval(skin, Offset(cx - w * 0.12f, top + h * 0.25f), Size(w * 0.24f, h * 0.45f))
                drawRoundRect(outline, Offset(left, top + h * 0.2f), Size(w, h * 0.56f), CornerRadius(h * 0.25f, h * 0.25f), style = Stroke(strokeW))
            }

            PartSlot.DHOTI_LEGS -> {
                val p = Path().apply {
                    moveTo(left + w * 0.18f, top)
                    lineTo(left + w * 0.82f, top)
                    lineTo(left + w * 0.96f, top + h * 0.95f)
                    lineTo(left + w * 0.04f, top + h * 0.95f)
                    close()
                }
                drawPath(p, Color(0xFFF5F0E1))
                drawLine(pants, Offset(cx, top + h * 0.08f), Offset(cx, top + h * 0.92f), strokeWidth = strokeW * 1.4f)
                drawPath(p, outline, style = Stroke(strokeW))
            }

            PartSlot.DHOTI_LEGS_SEATED -> {
                drawRoundRect(Color(0xFFF5F0E1), Offset(left, top + h * 0.08f), Size(w, h * 0.84f), CornerRadius(w * 0.25f, w * 0.25f))
                drawRoundRect(outline, Offset(left, top + h * 0.08f), Size(w, h * 0.84f), CornerRadius(w * 0.25f, w * 0.25f), style = Stroke(strokeW))
            }
        }
    }

    private fun DrawScope.drawAnimalPart(
        slot: PartSlot,
        skin: Color,
        shirt: Color,
        pants: Color,
        hair: Color,
        outline: Color,
        strokeW: Float,
        left: Float,
        top: Float,
        w: Float,
        h: Float,
        cx: Float,
        cy: Float,
        isFront: Boolean,
        animPose: AnimPose,
    ) {
        when (slot) {
            PartSlot.TORSO -> {
                drawRoundRect(skin, Offset(left + w * 0.05f, top + h * 0.15f), Size(w * 0.90f, h * 0.72f), CornerRadius(h * 0.34f, h * 0.34f))
                // Markings / patch
                drawOval(shirt, Offset(left + w * 0.24f, top + h * 0.22f), Size(w * 0.34f, h * 0.42f))
                drawRoundRect(outline, Offset(left + w * 0.05f, top + h * 0.15f), Size(w * 0.90f, h * 0.72f), CornerRadius(h * 0.34f, h * 0.34f), style = Stroke(strokeW))
            }

            PartSlot.NECK -> {
                drawRoundRect(skin, Offset(left + w * 0.18f, top + h * 0.05f), Size(w * 0.64f, h * 0.90f), CornerRadius(w * 0.28f, w * 0.28f))
                drawRoundRect(outline, Offset(left + w * 0.18f, top + h * 0.05f), Size(w * 0.64f, h * 0.90f), CornerRadius(w * 0.28f, w * 0.28f), style = Stroke(strokeW * 0.8f))
            }

            PartSlot.HEAD -> {
                drawOval(skin, Offset(left + w * 0.06f, top + h * 0.12f), Size(w * 0.88f, h * 0.78f))
                // Snout
                val snoutX = if (isFront) cx - w * 0.24f else left + w * 0.56f
                drawOval(shirt.copy(alpha = 0.85f), Offset(snoutX, top + h * 0.46f), Size(w * 0.44f, h * 0.36f))
                // Ears
                drawOval(hair, Offset(left + w * 0.10f, top + h * 0.02f), Size(w * 0.22f, h * 0.36f))
                if (isFront) {
                    drawOval(hair, Offset(left + w * 0.68f, top + h * 0.02f), Size(w * 0.22f, h * 0.36f))
                }
                drawOval(outline, Offset(left + w * 0.06f, top + h * 0.12f), Size(w * 0.88f, h * 0.78f), style = Stroke(strokeW))
            }

            PartSlot.EYES -> {
                val eyeScale = (1f - animPose.blinkAmount * 0.88f).coerceAtLeast(0.12f)
                val ey = top + h * 0.15f
                if (isFront) {
                    drawOval(Color(0xFF0F172A), Offset(cx - w * 0.32f, ey), Size(w * 0.20f, h * 0.7f * eyeScale))
                    drawOval(Color(0xFF0F172A), Offset(cx + w * 0.12f, ey), Size(w * 0.20f, h * 0.7f * eyeScale))
                } else {
                    drawOval(Color(0xFF0F172A), Offset(cx + w * 0.05f, ey), Size(w * 0.24f, h * 0.75f * eyeScale))
                }
            }

            PartSlot.MOUTH -> {
                drawCircle(hair, w * 0.09f, Offset(if (isFront) cx else cx + w * 0.28f, top + h * 0.9f))
            }

            PartSlot.FOOT_L, PartSlot.FOOT_R, PartSlot.HAND_L, PartSlot.HAND_R -> {
                drawRoundRect(hair, Offset(left + w * 0.12f, top), Size(w * 0.76f, h * 0.85f), CornerRadius(w * 0.22f, w * 0.22f))
            }

            else -> {
                drawRoundRect(pants, Offset(left + w * 0.18f, top), Size(w * 0.64f, h * 0.96f), CornerRadius(w * 0.26f, w * 0.26f))
                drawRoundRect(outline, Offset(left + w * 0.18f, top), Size(w * 0.64f, h * 0.96f), CornerRadius(w * 0.26f, w * 0.26f), style = Stroke(strokeW * 0.8f))
            }
        }
    }

    private fun DrawScope.drawBirdPart(
        slot: PartSlot,
        skin: Color,
        shirt: Color,
        pants: Color,
        hair: Color,
        outline: Color,
        strokeW: Float,
        left: Float,
        top: Float,
        w: Float,
        h: Float,
        cx: Float,
        cy: Float,
        isFront: Boolean,
        animPose: AnimPose,
    ) {
        when (slot) {
            PartSlot.TORSO -> {
                drawOval(skin, Offset(left + w * 0.05f, top + h * 0.08f), Size(w * 0.90f, h * 0.86f))
                // Belly patch
                drawOval(shirt, Offset(left + w * 0.22f, top + h * 0.26f), Size(w * 0.56f, h * 0.58f))
                drawOval(outline, Offset(left + w * 0.05f, top + h * 0.08f), Size(w * 0.90f, h * 0.86f), style = Stroke(strokeW))
            }

            PartSlot.HEAD -> {
                drawOval(skin, Offset(left + w * 0.08f, top + h * 0.08f), Size(w * 0.84f, h * 0.84f))
                drawOval(outline, Offset(left + w * 0.08f, top + h * 0.08f), Size(w * 0.84f, h * 0.84f), style = Stroke(strokeW))
            }

            PartSlot.EYES -> {
                val eyeScale = (1f - animPose.blinkAmount * 0.88f).coerceAtLeast(0.12f)
                if (isFront) {
                    drawOval(Color(0xFF0F172A), Offset(cx - w * 0.34f, cy - h * 0.4f), Size(w * 0.24f, h * 0.8f * eyeScale))
                    drawOval(Color(0xFF0F172A), Offset(cx + w * 0.10f, cy - h * 0.4f), Size(w * 0.24f, h * 0.8f * eyeScale))
                } else {
                    drawOval(Color(0xFF0F172A), Offset(cx + w * 0.05f, cy - h * 0.4f), Size(w * 0.28f, h * 0.8f * eyeScale))
                    drawCircle(Color.White, w * 0.06f, Offset(cx + w * 0.22f, cy - h * 0.12f))
                }
            }

            PartSlot.MOUTH -> {
                // Beak
                val open = animPose.talkMouthOpen * h * 0.38f
                val beakPath = Path().apply {
                    moveTo(cx + w * 0.15f, cy - h * 0.32f)
                    lineTo(cx + w * 0.92f, cy)
                    lineTo(cx + w * 0.15f, cy + h * 0.32f + open)
                    close()
                }
                drawPath(beakPath, Color(0xFFF59E0B))
                drawPath(beakPath, outline, style = Stroke(strokeW * 0.8f))
            }

            PartSlot.FULL_ARM_L, PartSlot.FULL_ARM_R -> {
                val wing = Path().apply {
                    moveTo(cx, top)
                    cubicTo(left + w * 1.1f, top + h * 0.3f, left + w * 0.95f, top + h * 0.88f, cx, top + h)
                    cubicTo(left + w * 0.05f, top + h * 0.72f, left, top + h * 0.2f, cx, top)
                    close()
                }
                drawPath(wing, pants)
                drawPath(wing, outline, style = Stroke(strokeW))
            }

            PartSlot.NECK -> {
                drawOval(skin, Offset(left + w * 0.15f, top), Size(w * 0.7f, h * 0.95f))
            }

            PartSlot.FOOT_L, PartSlot.FOOT_R -> {
                drawLine(Color(0xFFF59E0B), Offset(left + w * 0.2f, cy), Offset(left + w * 0.9f, cy), strokeWidth = strokeW * 1.8f)
                drawLine(Color(0xFFF59E0B), Offset(left + w * 0.2f, cy), Offset(left + w * 0.75f, cy + h * 0.3f), strokeWidth = strokeW * 1.4f)
            }

            else -> {
                drawLine(Color(0xFFF59E0B), Offset(cx, top), Offset(cx, top + h), strokeWidth = strokeW * 2.2f)
            }
        }
    }

    fun DrawScope.drawCustomBoneFallback(
        cb: CustomBoneConfig,
        lengthPx: Float,
        accentHex: Long,
        outline: Color,
    ) {
        val w = (lengthPx * 0.28f).coerceAtLeast(10f)
        val col = Color(accentHex)
        val path = Path().apply {
            moveTo(0f, 0f)
            cubicTo(w * 0.9f, lengthPx * 0.3f, w * 0.7f, lengthPx * 0.75f, 0f, lengthPx)
            cubicTo(-w * 0.7f, lengthPx * 0.75f, -w * 0.9f, lengthPx * 0.3f, 0f, 0f)
            close()
        }
        drawPath(path, col.copy(alpha = 0.85f))
        drawPath(path, outline, style = Stroke(2f))
    }
}
