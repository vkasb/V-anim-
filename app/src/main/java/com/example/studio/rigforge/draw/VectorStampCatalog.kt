package com.example.studio.rigforge.draw

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class StampCategory(val label: String) {
    MOUTH("Lips / Mouth"),
    EYES("Eyes / Brows"),
    EARS("Ears"),
    HANDS_LEGS("Hands & Legs"),
    ACCESSORIES("Glasses & Jewelry"),
    SHAPES("Shapes"),
}

data class VectorStampDef(
    val id: String,
    val label: String,
    val category: StampCategory,
    val defaultFillArgb: Int = 0xFF3B82F6.toInt(),
    val defaultOutlineArgb: Int = 0xFF111827.toInt(),
)

/**
 * 64 crisp offline vector stamps across 6 categories.
 * Every stamp supports custom Fill color, Outline color, Outline width,
 * Fill texture (Solid / Spray / Scratched), scale, rotation, and flip.
 */
object VectorStampCatalog {

    val allStamps: List<VectorStampDef> = buildList {
        // 12 Mouths / Lips
        add(VectorStampDef("mouth_smile", "Smile", StampCategory.MOUTH, 0xFFE11D48.toInt()))
        add(VectorStampDef("mouth_laugh", "Big Laugh", StampCategory.MOUTH, 0xFFBE123C.toInt()))
        add(VectorStampDef("mouth_sad", "Sad", StampCategory.MOUTH, 0xFFDC2626.toInt()))
        add(VectorStampDef("mouth_angry", "Angry", StampCategory.MOUTH, 0xFF991B1B.toInt()))
        add(VectorStampDef("mouth_surprise", "Surprise", StampCategory.MOUTH, 0xFF7F1D1D.toInt()))
        add(VectorStampDef("mouth_whistle", "Whistle", StampCategory.MOUTH, 0xFFF43F5E.toInt()))
        add(VectorStampDef("mouth_open", "Open Talk", StampCategory.MOUTH, 0xFF9F1239.toInt()))
        add(VectorStampDef("mouth_o", "O-Shape", StampCategory.MOUTH, 0xFFBE123C.toInt()))
        add(VectorStampDef("mouth_smirk", "Smirk", StampCategory.MOUTH, 0xFFFB7185.toInt()))
        add(VectorStampDef("mouth_grin", "Wide Grin", StampCategory.MOUTH, 0xFFFFFFFF.toInt()))
        add(VectorStampDef("mouth_pout", "Pout Lips", StampCategory.MOUTH, 0xFFEC4899.toInt()))
        add(VectorStampDef("mouth_tongue", "Tongue", StampCategory.MOUTH, 0xFFF43F5E.toInt()))

        // 12 Eyes / Brows
        add(VectorStampDef("eye_normal", "Normal", StampCategory.EYES, 0xFFFFFFFF.toInt()))
        add(VectorStampDef("eye_cute", "Cute Big", StampCategory.EYES, 0xFFFFFFFF.toInt()))
        add(VectorStampDef("eye_cartoon", "Cartoon", StampCategory.EYES, 0xFFFFFFFF.toInt()))
        add(VectorStampDef("eye_angry", "Angry", StampCategory.EYES, 0xFFFFFFFF.toInt()))
        add(VectorStampDef("eye_blink", "Blink", StampCategory.EYES, 0xFF111827.toInt()))
        add(VectorStampDef("eye_wink", "Wink", StampCategory.EYES, 0xFFFFFFFF.toInt()))
        add(VectorStampDef("eye_sad", "Sad", StampCategory.EYES, 0xFFFFFFFF.toInt()))
        add(VectorStampDef("eye_clever", "Clever", StampCategory.EYES, 0xFFFFFFFF.toInt()))
        add(VectorStampDef("eye_happy", "Happy Arc", StampCategory.EYES, 0xFF111827.toInt()))
        add(VectorStampDef("eye_sleepy", "Sleepy", StampCategory.EYES, 0xFFE5E7EB.toInt()))
        add(VectorStampDef("eye_heart", "Heart Eyes", StampCategory.EYES, 0xFFEF4444.toInt()))
        add(VectorStampDef("eye_star", "Star Eyes", StampCategory.EYES, 0xFFFACC15.toInt()))

        // 6 Ears
        add(VectorStampDef("ear_round", "Round", StampCategory.EARS, 0xFFE2AB83.toInt()))
        add(VectorStampDef("ear_small", "Small", StampCategory.EARS, 0xFFE2AB83.toInt()))
        add(VectorStampDef("ear_large", "Large", StampCategory.EARS, 0xFFE2AB83.toInt()))
        add(VectorStampDef("ear_pointed", "Pointed", StampCategory.EARS, 0xFFE2AB83.toInt()))
        add(VectorStampDef("ear_hoop", "Hoop Ear", StampCategory.EARS, 0xFFE2AB83.toInt()))
        add(VectorStampDef("ear_jhumka", "Jhumka Ear", StampCategory.EARS, 0xFFE2AB83.toInt()))

        // 10 Hands & Legs
        add(VectorStampDef("hand_open", "Open Palm", StampCategory.HANDS_LEGS, 0xFFE2AB83.toInt()))
        add(VectorStampDef("hand_fist", "Fist", StampCategory.HANDS_LEGS, 0xFFE2AB83.toInt()))
        add(VectorStampDef("hand_point", "Point", StampCategory.HANDS_LEGS, 0xFFE2AB83.toInt()))
        add(VectorStampDef("hand_thumb", "Thumbs Up", StampCategory.HANDS_LEGS, 0xFFE2AB83.toInt()))
        add(VectorStampDef("hand_victory", "Victory", StampCategory.HANDS_LEGS, 0xFFE2AB83.toInt()))
        add(VectorStampDef("hand_wave", "Wave", StampCategory.HANDS_LEGS, 0xFFE2AB83.toInt()))
        add(VectorStampDef("hand_namaste", "Namaste", StampCategory.HANDS_LEGS, 0xFFE2AB83.toInt()))
        add(VectorStampDef("leg_straight", "Leg Straight", StampCategory.HANDS_LEGS, 0xFF3B82F6.toInt()))
        add(VectorStampDef("leg_bent", "Leg Bent", StampCategory.HANDS_LEGS, 0xFF3B82F6.toInt()))
        add(VectorStampDef("foot_shoe", "Shoe Pose", StampCategory.HANDS_LEGS, 0xFF78350F.toInt()))

        // 12 Glasses / Watch / Jewelry
        add(VectorStampDef("acc_glasses_round", "Round Glass", StampCategory.ACCESSORIES, 0xFF93C5FD.toInt()))
        add(VectorStampDef("acc_glasses_square", "Square Glass", StampCategory.ACCESSORIES, 0xFFBFDBFE.toInt()))
        add(VectorStampDef("acc_sunglasses", "Shades", StampCategory.ACCESSORIES, 0xFF1F2937.toInt()))
        add(VectorStampDef("acc_watch", "Watch", StampCategory.ACCESSORIES, 0xFFFACC15.toInt()))
        add(VectorStampDef("acc_necklace", "Necklace", StampCategory.ACCESSORIES, 0xFFF59E0B.toInt()))
        add(VectorStampDef("acc_bangles", "Bangles", StampCategory.ACCESSORIES, 0xFFEF4444.toInt()))
        add(VectorStampDef("acc_earrings", "Earrings", StampCategory.ACCESSORIES, 0xFFFACC15.toInt()))
        add(VectorStampDef("acc_crown", "Crown", StampCategory.ACCESSORIES, 0xFFFACC15.toInt()))
        add(VectorStampDef("acc_tilak", "Tilak", StampCategory.ACCESSORIES, 0xFFEF4444.toInt()))
        add(VectorStampDef("acc_bindi", "Bindi", StampCategory.ACCESSORIES, 0xFFDC2626.toInt()))
        add(VectorStampDef("acc_pendant", "Pendant", StampCategory.ACCESSORIES, 0xFF06B6D4.toInt()))
        add(VectorStampDef("acc_ring", "Ring", StampCategory.ACCESSORIES, 0xFFFBBF24.toInt()))

        // 12 Basic & Decorative Shapes
        add(VectorStampDef("shape_heart", "Heart", StampCategory.SHAPES, 0xFFEF4444.toInt()))
        add(VectorStampDef("shape_star", "Star", StampCategory.SHAPES, 0xFFFACC15.toInt()))
        add(VectorStampDef("shape_cloud", "Cloud", StampCategory.SHAPES, 0xFFE0F2FE.toInt()))
        add(VectorStampDef("shape_bolt", "Bolt", StampCategory.SHAPES, 0xFFFDE047.toInt()))
        add(VectorStampDef("shape_flower", "Flower", StampCategory.SHAPES, 0xFFEC4899.toInt()))
        add(VectorStampDef("shape_leaf", "Leaf", StampCategory.SHAPES, 0xFF22C55E.toInt()))
        add(VectorStampDef("shape_burst", "Burst", StampCategory.SHAPES, 0xFFF97316.toInt()))
        add(VectorStampDef("shape_arrow", "Arrow", StampCategory.SHAPES, 0xFF06B6D4.toInt()))
        add(VectorStampDef("shape_diamond", "Diamond", StampCategory.SHAPES, 0xFF38BDF8.toInt()))
        add(VectorStampDef("shape_moon", "Moon", StampCategory.SHAPES, 0xFFFEF08A.toInt()))
        add(VectorStampDef("shape_badge", "Shield", StampCategory.SHAPES, 0xFF8B5CF6.toInt()))
        add(VectorStampDef("shape_speech", "Bubble", StampCategory.SHAPES, 0xFFFFFFFF.toInt()))
    }

    fun byId(id: String): VectorStampDef? = allStamps.firstOrNull { it.id == id }

    fun byCategory(category: StampCategory): List<VectorStampDef> =
        allStamps.filter { it.category == category }

    fun renderThumbnail(stamp: VectorStampDef, sizePx: Int = 96): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        drawStamp(
            canvas = c,
            placed = PlacedStamp(
                stampId = stamp.id,
                centerX = sizePx * 0.5f,
                centerY = sizePx * 0.5f,
                scale = (sizePx / 160f).coerceAtLeast(0.45f),
                fillArgb = stamp.defaultFillArgb,
                outlineArgb = stamp.defaultOutlineArgb,
                outlineWidthPx = 4f,
            ),
        )
        return bmp
    }

    fun drawStamp(canvas: Canvas, placed: PlacedStamp) {
        canvas.save()
        canvas.translate(placed.centerX, placed.centerY)
        canvas.rotate(placed.rotationDeg)
        val sx = if (placed.flipH) -placed.scale else placed.scale
        canvas.scale(sx, placed.scale)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = placed.fillArgb
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = placed.outlineArgb
            strokeWidth = placed.outlineWidthPx.coerceAtLeast(0f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val darkDetail = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = 0xFF111827.toInt()
        }
        val whiteDetail = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = 0xFFFFFFFF.toInt()
        }

        fun paintPath(path: Path, drawFill: Boolean = true, drawStroke: Boolean = true) {
            if (drawFill && ((placed.fillArgb ushr 24) and 0xFF) > 0) {
                drawTexturedFillPath(canvas, path, placed.fillArgb, placed.fillTexture, fillPaint)
            }
            if (drawStroke && placed.outlineWidthPx > 0.2f && ((placed.outlineArgb ushr 24) and 0xFF) > 0) {
                canvas.drawPath(path, strokePaint)
            }
        }

        fun paintOval(l: Float, t: Float, r: Float, b: Float, drawFill: Boolean = true) {
            val p = Path().apply { addOval(RectF(l, t, r, b), Path.Direction.CW) }
            paintPath(p, drawFill = drawFill)
        }

        fun paintCircle(cx: Float, cy: Float, rad: Float, drawFill: Boolean = true) {
            val p = Path().apply { addCircle(cx, cy, rad, Path.Direction.CW) }
            paintPath(p, drawFill = drawFill)
        }

        fun paintRect(l: Float, t: Float, r: Float, b: Float, rx: Float = 8f) {
            val p = Path().apply { addRoundRect(RectF(l, t, r, b), rx, rx, Path.Direction.CW) }
            paintPath(p)
        }

        when (placed.stampId) {
            // ── Mouths / Lips ──────────────────────────────────────────────
            "mouth_smile" -> {
                val p = Path().apply {
                    moveTo(-42f, -10f)
                    quadTo(0f, 34f, 42f, -10f)
                    quadTo(0f, 8f, -42f, -10f)
                    close()
                }
                paintPath(p)
            }
            "mouth_laugh" -> {
                val p = Path().apply {
                    moveTo(-48f, -18f)
                    quadTo(0f, -6f, 48f, -18f)
                    quadTo(44f, 38f, 0f, 38f)
                    quadTo(-44f, 38f, -48f, -18f)
                    close()
                }
                paintPath(p)
                canvas.drawRoundRect(RectF(-34f, -14f, 34f, 0f), 4f, 4f, whiteDetail)
            }
            "mouth_sad" -> {
                val p = Path().apply {
                    moveTo(-38f, 18f)
                    quadTo(0f, -24f, 38f, 18f)
                    quadTo(0f, -6f, -38f, 18f)
                    close()
                }
                paintPath(p)
            }
            "mouth_angry" -> {
                val p = Path().apply {
                    moveTo(-40f, 12f)
                    lineTo(-20f, -12f)
                    lineTo(0f, 2f)
                    lineTo(20f, -12f)
                    lineTo(40f, 12f)
                    quadTo(0f, 22f, -40f, 12f)
                    close()
                }
                paintPath(p)
            }
            "mouth_surprise" -> paintOval(-22f, -30f, 22f, 30f)
            "mouth_whistle" -> paintCircle(8f, 2f, 14f)
            "mouth_open" -> {
                val p = Path().apply {
                    moveTo(-32f, -16f)
                    lineTo(32f, -16f)
                    quadTo(34f, 28f, 0f, 28f)
                    quadTo(-34f, 28f, -32f, -16f)
                    close()
                }
                paintPath(p)
                canvas.drawRect(-22f, -14f, 22f, -4f, whiteDetail)
            }
            "mouth_o" -> paintOval(-18f, -22f, 18f, 22f)
            "mouth_smirk" -> {
                val p = Path().apply {
                    moveTo(-32f, 10f)
                    quadTo(8f, 14f, 36f, -16f)
                }
                paintPath(p, drawFill = false)
            }
            "mouth_grin" -> {
                paintRect(-44f, -18f, 44f, 18f, 16f)
                canvas.drawLine(-40f, 0f, 40f, 0f, strokePaint)
                canvas.drawLine(-15f, -16f, -15f, 16f, strokePaint)
                canvas.drawLine(15f, -16f, 15f, 16f, strokePaint)
            }
            "mouth_pout" -> {
                val top = Path().apply {
                    moveTo(-40f, 0f)
                    quadTo(-16f, -22f, 0f, -10f)
                    quadTo(16f, -22f, 40f, 0f)
                    close()
                }
                val bot = Path().apply {
                    moveTo(-38f, 2f)
                    quadTo(0f, 32f, 38f, 2f)
                    close()
                }
                paintPath(top)
                paintPath(bot)
            }
            "mouth_tongue" -> {
                paintOval(-34f, -18f, 34f, 16f)
                val tongue = Path().apply {
                    addRoundRect(RectF(-16f, 0f, 16f, 34f), 14f, 14f, Path.Direction.CW)
                }
                paintPath(tongue)
            }

            // ── Eyes / Brows ───────────────────────────────────────────────
            "eye_normal" -> {
                paintOval(-32f, -20f, 32f, 20f)
                canvas.drawCircle(0f, 0f, 10f, darkDetail)
                canvas.drawCircle(-3f, -4f, 3f, whiteDetail)
            }
            "eye_cute" -> {
                paintCircle(0f, 0f, 28f)
                canvas.drawCircle(0f, 2f, 16f, darkDetail)
                canvas.drawCircle(-6f, -6f, 6f, whiteDetail)
                canvas.drawCircle(6f, 7f, 3f, whiteDetail)
            }
            "eye_cartoon" -> {
                paintOval(-42f, -22f, -4f, 22f)
                paintOval(4f, -22f, 42f, 22f)
                canvas.drawCircle(-18f, 2f, 9f, darkDetail)
                canvas.drawCircle(18f, 2f, 9f, darkDetail)
                canvas.drawCircle(-21f, -2f, 3f, whiteDetail)
                canvas.drawCircle(15f, -2f, 3f, whiteDetail)
            }
            "eye_angry" -> {
                paintOval(-28f, -12f, 28f, 18f)
                canvas.drawCircle(0f, 3f, 8f, darkDetail)
                val brow = Path().apply { moveTo(-34f, -22f); lineTo(34f, -6f) }
                paintPath(brow, drawFill = false)
            }
            "eye_blink" -> {
                val p = Path().apply { moveTo(-32f, 0f); quadTo(0f, 20f, 32f, 0f) }
                paintPath(p, drawFill = false)
            }
            "eye_wink" -> {
                paintOval(-42f, -18f, -8f, 18f)
                canvas.drawCircle(-24f, 0f, 8f, darkDetail)
                val wink = Path().apply { moveTo(8f, 4f); quadTo(25f, -16f, 42f, 4f) }
                paintPath(wink, drawFill = false)
            }
            "eye_sad" -> {
                paintOval(-28f, -14f, 28f, 18f)
                canvas.drawCircle(0f, 3f, 9f, darkDetail)
                val brow = Path().apply { moveTo(-32f, -6f); lineTo(32f, -22f) }
                paintPath(brow, drawFill = false)
                canvas.drawCircle(-16f, 26f, 5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF38BDF8.toInt() })
            }
            "eye_clever" -> {
                paintOval(-30f, -8f, 30f, 16f)
                canvas.drawCircle(10f, 4f, 8f, darkDetail)
                val brow = Path().apply { moveTo(-34f, -20f); quadTo(0f, -30f, 34f, -14f) }
                paintPath(brow, drawFill = false)
            }
            "eye_happy" -> {
                val l = Path().apply { moveTo(-38f, 8f); quadTo(-22f, -20f, -6f, 8f) }
                val r = Path().apply { moveTo(6f, 8f); quadTo(22f, -20f, 38f, 8f) }
                paintPath(l, drawFill = false)
                paintPath(r, drawFill = false)
            }
            "eye_sleepy" -> {
                paintOval(-30f, -14f, 30f, 14f)
                val lid = Path().apply { moveTo(-30f, 0f); quadTo(0f, 10f, 30f, 0f) }
                paintPath(lid, drawFill = false)
            }
            "eye_heart" -> {
                val h = heartPath(28f)
                paintPath(h)
            }
            "eye_star" -> {
                paintPath(starPath(32f, 14f, 5))
            }

            // ── Ears ───────────────────────────────────────────────────────
            "ear_round" -> {
                paintOval(-22f, -30f, 22f, 30f)
                val inner = Path().apply { addArc(RectF(-10f, -14f, 10f, 14f), -90f, 180f) }
                paintPath(inner, drawFill = false)
            }
            "ear_small" -> paintOval(-16f, -22f, 16f, 22f)
            "ear_large" -> paintOval(-30f, -38f, 30f, 38f)
            "ear_pointed" -> {
                val p = Path().apply {
                    moveTo(-16f, 28f)
                    quadTo(-26f, -10f, 12f, -36f)
                    quadTo(26f, -2f, 14f, 28f)
                    close()
                }
                paintPath(p)
            }
            "ear_hoop" -> {
                paintOval(-20f, -28f, 20f, 24f)
                canvas.drawCircle(0f, 30f, 12f, strokePaint)
            }
            "ear_jhumka" -> {
                paintOval(-20f, -28f, 20f, 20f)
                val j = Path().apply {
                    moveTo(0f, 18f); lineTo(-14f, 40f); lineTo(14f, 40f); close()
                }
                canvas.drawPath(j, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFACC15.toInt() })
                canvas.drawPath(j, strokePaint)
            }

            // ── Hands & Legs ───────────────────────────────────────────────
            "hand_open" -> {
                paintRect(-22f, -6f, 22f, 32f, 14f)
                for (i in -2..1) {
                    val fx = i * 11f + 5f
                    paintRect(fx - 4f, -36f, fx + 4f, 0f, 4f)
                }
                paintRect(-34f, 2f, -16f, 18f, 6f)
            }
            "hand_fist" -> {
                paintRect(-26f, -18f, 26f, 26f, 14f)
                canvas.drawLine(-10f, -16f, -10f, 2f, strokePaint)
                canvas.drawLine(4f, -16f, 4f, 2f, strokePaint)
            }
            "hand_point" -> {
                paintRect(-20f, 0f, 20f, 32f, 12f)
                paintRect(-8f, -40f, 8f, 4f, 7f)
            }
            "hand_thumb" -> {
                paintRect(-18f, -2f, 22f, 30f, 10f)
                paintRect(-24f, -36f, -8f, 4f, 7f)
            }
            "hand_victory" -> {
                paintRect(-20f, 4f, 20f, 34f, 12f)
                canvas.save(); canvas.rotate(-16f); paintRect(-14f, -38f, -2f, 8f, 6f); canvas.restore()
                canvas.save(); canvas.rotate(16f); paintRect(2f, -38f, 14f, 8f, 6f); canvas.restore()
            }
            "hand_wave" -> {
                paintRect(-20f, -4f, 20f, 30f, 12f)
                for (i in -2..1) {
                    val fx = i * 10f + 5f
                    paintRect(fx - 4f, -32f, fx + 4f, 0f, 4f)
                }
                canvas.drawArc(RectF(-44f, -26f, -24f, 4f), 110f, 140f, false, strokePaint)
                canvas.drawArc(RectF(24f, -26f, 44f, 4f), -70f, 140f, false, strokePaint)
            }
            "hand_namaste" -> {
                val p = Path().apply {
                    moveTo(0f, -40f)
                    quadTo(-26f, 0f, -18f, 32f)
                    lineTo(18f, 32f)
                    quadTo(26f, 0f, 0f, -40f)
                    close()
                }
                paintPath(p)
                canvas.drawLine(0f, -38f, 0f, 30f, strokePaint)
            }
            "leg_straight" -> {
                paintRect(-14f, -44f, 14f, -2f, 8f)
                paintRect(-12f, -4f, 12f, 36f, 7f)
                paintRect(-12f, 30f, 28f, 44f, 6f)
            }
            "leg_bent" -> {
                val thigh = Path().apply {
                    moveTo(-14f, -40f); lineTo(12f, -40f); lineTo(24f, 2f); lineTo(-2f, 6f); close()
                }
                paintPath(thigh)
                paintRect(-4f, 2f, 18f, 38f, 7f)
                paintRect(-4f, 32f, 32f, 44f, 6f)
            }
            "foot_shoe" -> {
                val shoe = Path().apply {
                    moveTo(-34f, -14f)
                    lineTo(-8f, -14f)
                    lineTo(8f, 2f)
                    quadTo(38f, 0f, 40f, 18f)
                    lineTo(-34f, 18f)
                    close()
                }
                paintPath(shoe)
            }

            // ── Glasses, Watch, Jewelry ────────────────────────────────────
            "acc_glasses_round" -> {
                paintCircle(-26f, 0f, 20f)
                paintCircle(26f, 0f, 20f)
                canvas.drawLine(-6f, 0f, 6f, 0f, strokePaint)
            }
            "acc_glasses_square" -> {
                paintRect(-46f, -16f, -6f, 16f, 6f)
                paintRect(6f, -16f, 46f, 16f, 6f)
                canvas.drawLine(-6f, -4f, 6f, -4f, strokePaint)
            }
            "acc_sunglasses" -> {
                paintRect(-48f, -16f, -4f, 16f, 10f)
                paintRect(4f, -16f, 48f, 16f, 10f)
                canvas.drawLine(-4f, -8f, 4f, -8f, strokePaint)
            }
            "acc_watch" -> {
                paintRect(-14f, -42f, 14f, 42f, 6f)
                paintCircle(0f, 0f, 22f)
                canvas.drawLine(0f, 0f, 0f, -12f, strokePaint)
                canvas.drawLine(0f, 0f, 10f, 0f, strokePaint)
            }
            "acc_necklace" -> {
                val p = Path().apply {
                    moveTo(-40f, -24f)
                    quadTo(0f, 38f, 40f, -24f)
                }
                paintPath(p, drawFill = false)
                paintCircle(0f, 18f, 10f)
                paintCircle(-20f, 8f, 6f)
                paintCircle(20f, 8f, 6f)
            }
            "acc_bangles" -> {
                paintOval(-32f, -18f, 32f, 4f)
                paintOval(-32f, -6f, 32f, 16f)
                paintOval(-32f, 6f, 32f, 28f)
            }
            "acc_earrings" -> {
                paintCircle(-22f, -24f, 8f)
                paintOval(-30f, -12f, -14f, 24f)
                paintCircle(22f, -24f, 8f)
                paintOval(14f, -12f, 30f, 24f)
            }
            "acc_crown" -> {
                val p = Path().apply {
                    moveTo(-42f, 22f)
                    lineTo(-42f, -16f)
                    lineTo(-16f, 2f)
                    lineTo(0f, -30f)
                    lineTo(16f, 2f)
                    lineTo(42f, -16f)
                    lineTo(42f, 22f)
                    close()
                }
                paintPath(p)
            }
            "acc_tilak" -> {
                val p = Path().apply {
                    moveTo(0f, -32f)
                    quadTo(16f, 0f, 0f, 30f)
                    quadTo(-16f, 0f, 0f, -32f)
                    close()
                }
                paintPath(p)
            }
            "acc_bindi" -> paintCircle(0f, 0f, 18f)
            "acc_pendant" -> {
                val p = Path().apply {
                    moveTo(0f, -32f)
                    lineTo(24f, 0f)
                    lineTo(0f, 34f)
                    lineTo(-24f, 0f)
                    close()
                }
                paintPath(p)
            }
            "acc_ring" -> {
                paintCircle(0f, 6f, 24f, drawFill = false)
                val gem = Path().apply {
                    moveTo(0f, -36f); lineTo(14f, -20f); lineTo(0f, -10f); lineTo(-14f, -20f); close()
                }
                paintPath(gem)
            }

            // ── Basic & Decorative Shapes ──────────────────────────────────
            "shape_heart" -> paintPath(heartPath(38f))
            "shape_star" -> paintPath(starPath(42f, 18f, 5))
            "shape_cloud" -> {
                val p = Path().apply {
                    addCircle(-20f, 4f, 18f, Path.Direction.CW)
                    addCircle(0f, -8f, 22f, Path.Direction.CW)
                    addCircle(22f, 4f, 18f, Path.Direction.CW)
                    addRect(RectF(-22f, 2f, 22f, 22f), Path.Direction.CW)
                }
                paintPath(p)
            }
            "shape_bolt" -> {
                val p = Path().apply {
                    moveTo(8f, -42f)
                    lineTo(-24f, 4f)
                    lineTo(-2f, 4f)
                    lineTo(-10f, 42f)
                    lineTo(26f, -6f)
                    lineTo(4f, -6f)
                    close()
                }
                paintPath(p)
            }
            "shape_flower" -> {
                for (i in 0 until 6) {
                    val a = i * 60.0 * PI / 180.0
                    paintCircle((cos(a) * 20f).toFloat(), (sin(a) * 20f).toFloat(), 14f)
                }
                canvas.drawCircle(0f, 0f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFACC15.toInt() })
            }
            "shape_leaf" -> {
                val p = Path().apply {
                    moveTo(-34f, 26f)
                    quadTo(-30f, -34f, 34f, -26f)
                    quadTo(30f, 34f, -34f, 26f)
                    close()
                }
                paintPath(p)
                canvas.drawLine(-28f, 22f, 24f, -18f, strokePaint)
            }
            "shape_burst" -> paintPath(starPath(44f, 26f, 10))
            "shape_arrow" -> {
                val p = Path().apply {
                    moveTo(-40f, -12f); lineTo(8f, -12f); lineTo(8f, -28f)
                    lineTo(42f, 0f); lineTo(8f, 28f); lineTo(8f, 12f)
                    lineTo(-40f, 12f); close()
                }
                paintPath(p)
            }
            "shape_diamond" -> {
                val p = Path().apply {
                    moveTo(0f, -40f); lineTo(34f, 0f); lineTo(0f, 40f); lineTo(-34f, 0f); close()
                }
                paintPath(p)
            }
            "shape_moon" -> {
                val p = Path().apply {
                    addCircle(0f, 0f, 34f, Path.Direction.CW)
                }
                paintPath(p)
                val cutout = Paint(Paint.ANTI_ALIAS_FLAG).apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR) }
                canvas.drawCircle(14f, -8f, 28f, cutout)
            }
            "shape_badge" -> {
                val p = Path().apply {
                    moveTo(0f, -40f)
                    lineTo(34f, -24f)
                    lineTo(28f, 14f)
                    quadTo(0f, 42f, 0f, 42f)
                    quadTo(-28f, 14f, -28f, 14f)
                    lineTo(-34f, -24f)
                    close()
                }
                paintPath(p)
            }
            "shape_speech" -> {
                val p = Path().apply {
                    addRoundRect(RectF(-40f, -30f, 40f, 16f), 18f, 18f, Path.Direction.CW)
                    moveTo(-16f, 14f); lineTo(-28f, 38f); lineTo(4f, 14f); close()
                }
                paintPath(p)
            }
            else -> paintCircle(0f, 0f, 30f)
        }
        canvas.restore()
    }

    fun drawTexturedFillPath(
        canvas: Canvas,
        path: Path,
        fillArgb: Int,
        texture: FillTexture,
        baseFillPaint: Paint,
    ) {
        when (texture) {
            FillTexture.SOLID -> {
                baseFillPaint.color = fillArgb
                canvas.drawPath(path, baseFillPaint)
            }
            FillTexture.SPRAY -> {
                baseFillPaint.color = ColorHexUtil.applyAlpha(fillArgb, 0.72f)
                canvas.drawPath(path, baseFillPaint)
                val bounds = RectF()
                path.computeBounds(bounds, true)
                canvas.save()
                canvas.clipPath(path)
                val rnd = Random(42)
                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = ColorHexUtil.applyAlpha(0xFFFFFFFF.toInt(), 0.25f)
                }
                val count = 120
                for (i in 0 until count) {
                    val x = bounds.left + rnd.nextFloat() * bounds.width().coerceAtLeast(1f)
                    val y = bounds.top + rnd.nextFloat() * bounds.height().coerceAtLeast(1f)
                    canvas.drawCircle(x, y, 0.8f + rnd.nextFloat() * 1.8f, dotPaint)
                }
                canvas.restore()
            }
            FillTexture.SCRATCHED -> {
                baseFillPaint.color = fillArgb
                canvas.drawPath(path, baseFillPaint)
                val bounds = RectF()
                path.computeBounds(bounds, true)
                canvas.save()
                canvas.clipPath(path)
                val rnd = Random(99)
                val scratchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = ColorHexUtil.applyAlpha(0xFFFFFFFF.toInt(), 0.28f)
                    strokeWidth = 1.6f
                    style = Paint.Style.STROKE
                }
                for (i in 0 until 26) {
                    val x1 = bounds.left + rnd.nextFloat() * bounds.width().coerceAtLeast(1f)
                    val y1 = bounds.top + rnd.nextFloat() * bounds.height().coerceAtLeast(1f)
                    val len = 10f + rnd.nextFloat() * 24f
                    canvas.drawLine(x1, y1, x1 + len, y1 - len * 0.45f, scratchPaint)
                }
                canvas.restore()
            }
        }
    }

    private fun heartPath(size: Float): Path = Path().apply {
        moveTo(0f, size * 0.85f)
        cubicTo(-size * 1.2f, size * 0.1f, -size * 1.1f, -size * 0.85f, 0f, -size * 0.25f)
        cubicTo(size * 1.1f, -size * 0.85f, size * 1.2f, size * 0.1f, 0f, size * 0.85f)
        close()
    }

    private fun starPath(outerR: Float, innerR: Float, points: Int): Path = Path().apply {
        val total = points * 2
        for (i in 0 until total) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = -PI / 2.0 + i * PI / points
            val x = (cos(angle) * r).toFloat()
            val y = (sin(angle) * r).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}
