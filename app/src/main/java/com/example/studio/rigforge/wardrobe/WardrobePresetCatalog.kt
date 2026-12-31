package com.example.studio.rigforge.wardrobe

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.studio.rigforge.draw.FillTexture
import com.example.studio.rigforge.draw.VectorStampCatalog
import com.example.studio.rigforge.model.BoneId
import com.example.studio.rigforge.model.PartSlot

enum class WardrobeCategory(val label: String) {
    TORSO("Torso"),
    LOWER("Pants / Dhoti"),
    HEADGEAR("Caps & Hair"),
    FOOTWEAR("Shoes & Tamad"),
    JEWELRY("Jewelry"),
}

data class WardrobePreset(
    val id: String,
    val label: String,
    val category: WardrobeCategory,
    val targetBone: BoneId,
    val targetSlot: PartSlot? = null,
    val defaultLayerOffset: Int = 2,
    val defaultScale: Float = 1.0f,
    val defaultOffsetYNorm: Float = 0f,
    val defaultFillArgb: Int,
    val defaultOutlineArgb: Int = 0xFF111827.toInt(),
    val attachBothLegs: Boolean = false,
)

/**
 * 1-click fixed auto-layered wardrobe catalog (Indian traditional + modern casual).
 * Supports Fill Color, Outline Color, Outline Width, Size, and FillTexture (Solid / Spray / Scratched).
 * Lower garments and footwear automatically work with 2-part legs (Thigh above knee + Shin/Foot below knee).
 */
object WardrobePresetCatalog {

    val allPresets: List<WardrobePreset> = listOf(
        // ── Torso Clothes (9) ──────────────────────────────────────────────
        WardrobePreset("top_tshirt", "T-Shirt", WardrobeCategory.TORSO, BoneId.TORSO, PartSlot.TORSO, 2, 1.0f, 0f, 0xFF3B82F6.toInt()),
        WardrobePreset("top_shirt", "Shirt", WardrobeCategory.TORSO, BoneId.TORSO, PartSlot.TORSO, 2, 1.0f, 0f, 0xFFF8FAFC.toInt()),
        WardrobePreset("top_kurta", "Kurta", WardrobeCategory.TORSO, BoneId.TORSO, PartSlot.TORSO, 3, 1.16f, 0.04f, 0xFFF59E0B.toInt()),
        WardrobePreset("top_coat", "Coat / Blazer", WardrobeCategory.TORSO, BoneId.TORSO, PartSlot.TORSO, 4, 1.10f, 0.02f, 0xFF1E293B.toInt()),
        WardrobePreset("top_jacket", "Jacket", WardrobeCategory.TORSO, BoneId.TORSO, PartSlot.TORSO, 4, 1.08f, 0f, 0xFF7C2D12.toInt()),
        WardrobePreset("top_suit", "Suit + Tie", WardrobeCategory.TORSO, BoneId.TORSO, PartSlot.TORSO, 4, 1.10f, 0f, 0xFF0F172A.toInt()),
        WardrobePreset("top_salwar_kameez", "Salwar Kameez", WardrobeCategory.TORSO, BoneId.TORSO, PartSlot.TORSO, 3, 1.2f, 0.06f, 0xFFEC4899.toInt()),
        WardrobePreset("top_frock", "Frock", WardrobeCategory.TORSO, BoneId.TORSO, PartSlot.TORSO, 3, 1.24f, 0.08f, 0xFF8B5CF6.toInt()),
        WardrobePreset("top_saree", "Saree / Dupatta", WardrobeCategory.TORSO, BoneId.TORSO, PartSlot.TORSO, 5, 1.18f, 0.05f, 0xFFDC2626.toInt()),

        // ── Pants / Lower Wear (7 — aligned to 2-part legs) ────────────────
        WardrobePreset("bot_pants", "Pants", WardrobeCategory.LOWER, BoneId.UPPER_LEG_L, PartSlot.UPPER_LEG_L, 1, 1.0f, 0f, 0xFF334155.toInt(), attachBothLegs = true),
        WardrobePreset("bot_jeans", "Jeans", WardrobeCategory.LOWER, BoneId.UPPER_LEG_L, PartSlot.UPPER_LEG_L, 1, 1.0f, 0f, 0xFF1D4ED8.toInt(), attachBothLegs = true),
        WardrobePreset("bot_shorts", "Shorts", WardrobeCategory.LOWER, BoneId.UPPER_LEG_L, PartSlot.UPPER_LEG_L, 1, 0.85f, -0.02f, 0xFF475569.toInt(), attachBothLegs = true),
        WardrobePreset("bot_pajama", "Pajama", WardrobeCategory.LOWER, BoneId.UPPER_LEG_L, PartSlot.UPPER_LEG_L, 1, 1.06f, 0f, 0xFFE2E8F0.toInt(), attachBothLegs = true),
        WardrobePreset("bot_dhoti", "Dhoti", WardrobeCategory.LOWER, BoneId.ROOT, PartSlot.DHOTI_LEGS, 3, 1.12f, 0.04f, 0xFFFEF3C7.toInt()),
        WardrobePreset("bot_salwar", "Salwar", WardrobeCategory.LOWER, BoneId.UPPER_LEG_L, PartSlot.UPPER_LEG_L, 2, 1.15f, 0f, 0xFFFACC15.toInt(), attachBothLegs = true),
        WardrobePreset("bot_skirt", "Skirt", WardrobeCategory.LOWER, BoneId.ROOT, PartSlot.DHOTI_LEGS, 3, 1.0f, 0.02f, 0xFFDB2777.toInt()),

        // ── Caps / Hats / Hair (8) ─────────────────────────────────────────
        WardrobePreset("head_gandhi_cap", "Gandhi Cap", WardrobeCategory.HEADGEAR, BoneId.HEAD, null, 6, 0.92f, -0.09f, 0xFFFFFFFF.toInt()),
        WardrobePreset("head_cap", "Baseball Cap", WardrobeCategory.HEADGEAR, BoneId.HEAD, null, 6, 0.95f, -0.08f, 0xFFEF4444.toInt()),
        WardrobePreset("head_hat", "Sun Hat", WardrobeCategory.HEADGEAR, BoneId.HEAD, null, 6, 1.08f, -0.10f, 0xFF92400E.toInt()),
        WardrobePreset("head_pagdi", "Pagdi / Turban", WardrobeCategory.HEADGEAR, BoneId.HEAD, null, 7, 1.12f, -0.10f, 0xFFF97316.toInt()),
        WardrobePreset("head_crown", "Crown", WardrobeCategory.HEADGEAR, BoneId.HEAD, null, 7, 0.85f, -0.11f, 0xFFFACC15.toInt()),
        WardrobePreset("head_scarf", "Scarf / Hijab", WardrobeCategory.HEADGEAR, BoneId.HEAD, null, 6, 1.10f, 0.0f, 0xFF06B6D4.toInt()),
        WardrobePreset("head_hair_short", "Short Hair", WardrobeCategory.HEADGEAR, BoneId.HEAD, PartSlot.HAIR, 5, 1.0f, -0.02f, 0xFF1C1917.toInt()),
        WardrobePreset("head_hair_long", "Long Hair", WardrobeCategory.HEADGEAR, BoneId.HEAD, PartSlot.HAIR, 5, 1.15f, 0.04f, 0xFF1C1917.toInt()),

        // ── Footwear & Leg Ties / Tamad (7) ────────────────────────────────
        WardrobePreset("foot_shoes", "Shoes", WardrobeCategory.FOOTWEAR, BoneId.FOOT_L, PartSlot.FOOT_L, 3, 1.0f, 0f, 0xFF1F2937.toInt(), attachBothLegs = true),
        WardrobePreset("foot_boots", "Boots", WardrobeCategory.FOOTWEAR, BoneId.FOOT_L, PartSlot.FOOT_L, 3, 1.12f, -0.02f, 0xFF78350F.toInt(), attachBothLegs = true),
        WardrobePreset("foot_mojari", "Mojari", WardrobeCategory.FOOTWEAR, BoneId.FOOT_L, PartSlot.FOOT_L, 3, 1.06f, 0f, 0xFFDC2626.toInt(), attachBothLegs = true),
        WardrobePreset("foot_chappal", "Chappal", WardrobeCategory.FOOTWEAR, BoneId.FOOT_L, PartSlot.FOOT_L, 3, 0.96f, 0f, 0xFF92400E.toInt(), attachBothLegs = true),
        WardrobePreset("foot_sandal", "Sandal", WardrobeCategory.FOOTWEAR, BoneId.FOOT_L, PartSlot.FOOT_L, 3, 1.0f, 0f, 0xFFD97706.toInt(), attachBothLegs = true),
        WardrobePreset("foot_tamad", "Tamad / Dhaga", WardrobeCategory.FOOTWEAR, BoneId.LOWER_LEG_L, null, 4, 0.72f, 0.04f, 0xFF111827.toInt(), attachBothLegs = true),
        WardrobePreset("foot_payal", "Payal / Anklet", WardrobeCategory.FOOTWEAR, BoneId.LOWER_LEG_L, null, 4, 0.75f, 0.05f, 0xFFE2E8F0.toInt(), attachBothLegs = true),

        // ── Jewelry & Accessories (8) ──────────────────────────────────────
        WardrobePreset("jew_necklace", "Necklace", WardrobeCategory.JEWELRY, BoneId.TORSO, null, 6, 0.76f, -0.07f, 0xFFFACC15.toInt()),
        WardrobePreset("jew_haar", "Royal Haar", WardrobeCategory.JEWELRY, BoneId.TORSO, null, 6, 0.88f, -0.05f, 0xFFF59E0B.toInt()),
        WardrobePreset("jew_bangles", "Bangles", WardrobeCategory.JEWELRY, BoneId.LOWER_ARM_L, null, 6, 0.56f, 0.04f, 0xFFEF4444.toInt()),
        WardrobePreset("jew_watch", "Wristwatch", WardrobeCategory.JEWELRY, BoneId.LOWER_ARM_R, null, 6, 0.48f, 0.04f, 0xFF38BDF8.toInt()),
        WardrobePreset("jew_earrings", "Earrings", WardrobeCategory.JEWELRY, BoneId.HEAD, null, 5, 0.55f, 0.04f, 0xFFFACC15.toInt()),
        WardrobePreset("jew_glasses", "Glasses", WardrobeCategory.JEWELRY, BoneId.HEAD, null, 6, 0.62f, 0.0f, 0xFF93C5FD.toInt()),
        WardrobePreset("jew_sunglasses", "Sunglasses", WardrobeCategory.JEWELRY, BoneId.HEAD, null, 6, 0.62f, 0.0f, 0xFF1F2937.toInt()),
        WardrobePreset("jew_bindi", "Bindi / Tilak", WardrobeCategory.JEWELRY, BoneId.HEAD, null, 6, 0.30f, -0.03f, 0xFFDC2626.toInt()),
    )

    fun byCategory(category: WardrobeCategory): List<WardrobePreset> =
        allPresets.filter { it.category == category }

    fun renderPresetBitmap(
        preset: WardrobePreset,
        fillArgb: Int = preset.defaultFillArgb,
        outlineArgb: Int = preset.defaultOutlineArgb,
        outlineWidthPx: Float = 8f,
        fillTexture: FillTexture = FillTexture.SOLID,
        sizePx: Int = 512,
    ): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.save()
        c.translate(sizePx * 0.5f, sizePx * 0.5f)
        val s = sizePx / 512f
        c.scale(s, s)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = fillArgb
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = outlineArgb
            strokeWidth = outlineWidthPx.coerceAtLeast(0f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        fun paint(path: Path, withStroke: Boolean = true) {
            VectorStampCatalog.drawTexturedFillPath(c, path, fillArgb, fillTexture, fillPaint)
            if (withStroke && outlineWidthPx > 0.2f) {
                c.drawPath(path, strokePaint)
            }
        }

        when (preset.id) {
            "top_tshirt", "top_shirt" -> {
                val p = Path().apply {
                    moveTo(-125f, -190f); lineTo(125f, -190f)
                    lineTo(155f, -95f); lineTo(115f, -70f); lineTo(115f, 195f)
                    lineTo(-115f, 195f); lineTo(-115f, -70f); lineTo(-155f, -95f); close()
                }
                paint(p)
                if (preset.id == "top_shirt") {
                    c.drawLine(0f, -165f, 0f, 190f, strokePaint)
                    val collar = Path().apply { moveTo(-50f, -190f); lineTo(0f, -135f); lineTo(50f, -190f) }
                    c.drawPath(collar, strokePaint)
                }
            }
            "top_kurta", "top_salwar_kameez" -> {
                val p = Path().apply {
                    moveTo(-115f, -205f); lineTo(115f, -205f)
                    lineTo(145f, -95f); lineTo(105f, -75f); lineTo(140f, 225f)
                    lineTo(-140f, 225f); lineTo(-105f, -75f); lineTo(-145f, -95f); close()
                }
                paint(p)
                c.drawLine(0f, -190f, 0f, -35f, strokePaint)
                val hem = Path().apply { moveTo(-132f, 200f); lineTo(132f, 200f) }
                c.drawPath(hem, strokePaint)
            }
            "top_coat", "top_jacket", "top_suit" -> {
                val p = Path().apply {
                    moveTo(-120f, -200f); lineTo(120f, -200f)
                    lineTo(160f, -85f); lineTo(122f, -65f); lineTo(132f, 210f)
                    lineTo(-132f, 210f); lineTo(-122f, -65f); lineTo(-160f, -85f); close()
                }
                paint(p)
                val lapel = Path().apply {
                    moveTo(-60f, -200f); lineTo(0f, -40f); lineTo(60f, -200f)
                }
                c.drawPath(lapel, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })
                c.drawPath(lapel, strokePaint)
                if (preset.id == "top_suit") {
                    val tie = Path().apply {
                        moveTo(-14f, -175f); lineTo(14f, -175f); lineTo(22f, -55f); lineTo(0f, -20f); lineTo(-22f, -55f); close()
                    }
                    c.drawPath(tie, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFDC2626.toInt() })
                    c.drawPath(tie, strokePaint)
                }
            }
            "top_frock" -> {
                val p = Path().apply {
                    moveTo(-95f, -200f); lineTo(95f, -200f)
                    lineTo(115f, -80f); lineTo(190f, 215f)
                    quadTo(0f, 240f, -190f, 215f)
                    lineTo(-115f, -80f); close()
                }
                paint(p)
                c.drawLine(-106f, -50f, 106f, -50f, strokePaint)
            }
            "top_saree" -> {
                val blouse = Path().apply {
                    addRoundRect(RectF(-115f, -190f, 115f, -10f), 26f, 26f, Path.Direction.CW)
                }
                paint(blouse)
                val pallu = Path().apply {
                    moveTo(-115f, -190f); lineTo(-25f, -190f); lineTo(135f, 220f); lineTo(20f, 220f); close()
                }
                paint(pallu)
            }
            "bot_pants", "bot_jeans", "bot_pajama", "bot_salwar" -> {
                val w = if (preset.id == "bot_salwar") 105f else 78f
                val p = Path().apply {
                    moveTo(-w, -210f); lineTo(w, -210f)
                    lineTo(if (preset.id == "bot_salwar") w * 1.15f else w * 0.72f, 215f)
                    lineTo(if (preset.id == "bot_salwar") -w * 1.15f else -w * 0.72f, 215f)
                    close()
                }
                paint(p)
                if (preset.id == "bot_jeans") {
                    c.drawLine(-w * 0.7f, 175f, w * 0.7f, 175f, strokePaint)
                }
            }
            "bot_shorts" -> {
                val p = Path().apply {
                    addRoundRect(RectF(-90f, -180f, 90f, 80f), 22f, 22f, Path.Direction.CW)
                }
                paint(p)
            }
            "bot_dhoti", "bot_skirt" -> {
                val p = Path().apply {
                    moveTo(-125f, -185f); lineTo(125f, -185f)
                    lineTo(175f, 195f)
                    quadTo(0f, 230f, -175f, 195f); close()
                }
                paint(p)
                if (preset.id == "bot_dhoti") {
                    c.drawLine(-35f, -180f, -55f, 200f, strokePaint)
                    c.drawLine(35f, -180f, 55f, 200f, strokePaint)
                }
            }
            "head_gandhi_cap" -> {
                val p = Path().apply {
                    moveTo(-160f, 50f)
                    quadTo(-110f, -95f, 0f, -110f)
                    quadTo(110f, -95f, 160f, 50f)
                    quadTo(0f, 75f, -160f, 50f); close()
                }
                paint(p)
            }
            "head_cap" -> {
                val dome = Path().apply {
                    addArc(RectF(-150f, -110f, 150f, 120f), 180f, 180f)
                    lineTo(-150f, 5f); close()
                }
                paint(dome)
                val brim = Path().apply {
                    addRoundRect(RectF(-20f, -8f, 210f, 38f), 18f, 18f, Path.Direction.CW)
                }
                paint(brim)
            }
            "head_hat" -> {
                val brim = Path().apply { addOval(RectF(-215f, -10f, 215f, 62f), Path.Direction.CW) }
                paint(brim)
                val crown = Path().apply {
                    addRoundRect(RectF(-115f, -145f, 115f, 22f), 28f, 28f, Path.Direction.CW)
                }
                paint(crown)
            }
            "head_pagdi" -> {
                val p1 = Path().apply { addOval(RectF(-175f, -105f, 175f, 75f), Path.Direction.CW) }
                paint(p1)
                val p2 = Path().apply { addOval(RectF(-155f, -135f, 155f, 25f), Path.Direction.CW) }
                paint(p2)
                c.drawLine(-110f, -90f, 120f, 15f, strokePaint)
                c.drawLine(-120f, -20f, 115f, -85f, strokePaint)
            }
            "head_crown" -> {
                val p = Path().apply {
                    moveTo(-140f, 80f); lineTo(-140f, -60f); lineTo(-55f, 5f)
                    lineTo(0f, -120f); lineTo(55f, 5f); lineTo(140f, -60f); lineTo(140f, 80f); close()
                }
                paint(p)
            }
            "head_scarf" -> {
                val p = Path().apply {
                    moveTo(-175f, 170f)
                    quadTo(-190f, -140f, 0f, -150f)
                    quadTo(190f, -140f, 175f, 170f)
                    lineTo(100f, 170f)
                    quadTo(105f, -55f, 0f, -65f)
                    quadTo(-105f, -55f, -100f, 170f); close()
                }
                paint(p)
            }
            "head_hair_short" -> {
                val p = Path().apply {
                    moveTo(-155f, 25f)
                    quadTo(-165f, -145f, 0f, -145f)
                    quadTo(165f, -145f, 155f, 25f)
                    quadTo(80f, -45f, -10f, -35f)
                    quadTo(-95f, -45f, -155f, 25f); close()
                }
                paint(p)
            }
            "head_hair_long" -> {
                val p = Path().apply {
                    moveTo(-175f, 195f)
                    quadTo(-185f, -155f, 0f, -155f)
                    quadTo(185f, -155f, 175f, 195f)
                    lineTo(115f, 195f)
                    quadTo(105f, -40f, 0f, -40f)
                    quadTo(-105f, -40f, -115f, 195f); close()
                }
                paint(p)
            }
            "foot_shoes", "foot_boots" -> {
                val topY = if (preset.id == "foot_boots") -140f else -50f
                val p = Path().apply {
                    moveTo(-150f, topY); lineTo(-25f, topY); lineTo(15f, 10f)
                    quadTo(175f, 5f, 185f, 82f); lineTo(-150f, 82f); close()
                }
                paint(p)
                c.drawLine(-145f, 60f, 180f, 60f, strokePaint)
            }
            "foot_mojari" -> {
                val p = Path().apply {
                    moveTo(-145f, -30f); lineTo(-20f, -30f); lineTo(35f, 25f)
                    quadTo(160f, 15f, 185f, -35f)
                    quadTo(190f, 80f, 110f, 82f); lineTo(-145f, 82f); close()
                }
                paint(p)
            }
            "foot_chappal", "foot_sandal" -> {
                val sole = Path().apply {
                    addRoundRect(RectF(-155f, 35f, 175f, 82f), 20f, 20f, Path.Direction.CW)
                }
                paint(sole)
                val strap = Path().apply {
                    moveTo(-40f, 38f); quadTo(20f, -28f, 95f, 38f)
                }
                c.drawPath(strap, strokePaint)
                if (preset.id == "foot_sandal") {
                    val back = Path().apply { moveTo(-125f, 38f); lineTo(-110f, -28f); lineTo(-35f, 38f) }
                    c.drawPath(back, strokePaint)
                }
            }
            "foot_tamad" -> {
                // Sacred leg thread (तामद / काला धागा) with small tabeez amulet
                val band = Path().apply {
                    addRoundRect(RectF(-120f, -18f, 120f, 18f), 14f, 14f, Path.Direction.CW)
                }
                paint(band)
                val tabeez = Path().apply {
                    addRoundRect(RectF(-28f, 12f, 28f, 68f), 10f, 10f, Path.Direction.CW)
                }
                c.drawPath(tabeez, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD97706.toInt() })
                c.drawPath(tabeez, strokePaint)
            }
            "foot_payal" -> {
                val band = Path().apply {
                    addRoundRect(RectF(-120f, -16f, 120f, 16f), 12f, 12f, Path.Direction.CW)
                }
                paint(band)
                for (bx in listOf(-75f, -38f, 0f, 38f, 75f)) {
                    c.drawCircle(bx, 28f, 11f, fillPaint)
                    c.drawCircle(bx, 28f, 11f, strokePaint)
                }
            }
            "jew_necklace", "jew_haar" -> {
                val r = if (preset.id == "jew_haar") 145f else 110f
                val chain = Path().apply {
                    moveTo(-r, -90f); quadTo(0f, r, r, -90f)
                }
                c.drawPath(chain, strokePaint)
                c.drawCircle(0f, r * 0.42f, if (preset.id == "jew_haar") 36f else 22f, fillPaint)
                c.drawCircle(0f, r * 0.42f, if (preset.id == "jew_haar") 36f else 22f, strokePaint)
                if (preset.id == "jew_haar") {
                    for (px in listOf(-72f, 72f)) {
                        c.drawCircle(px, 16f, 18f, fillPaint)
                        c.drawCircle(px, 16f, 18f, strokePaint)
                    }
                }
            }
            "jew_bangles" -> {
                for (dy in listOf(-32f, 0f, 32f)) {
                    val b = Path().apply { addOval(RectF(-115f, dy - 16f, 115f, dy + 16f), Path.Direction.CW) }
                    paint(b)
                }
            }
            "jew_watch" -> {
                val strap = Path().apply { addRoundRect(RectF(-42f, -145f, 42f, 145f), 18f, 18f, Path.Direction.CW) }
                paint(strap)
                val dial = Path().apply { addCircle(0f, 0f, 74f, Path.Direction.CW) }
                c.drawPath(dial, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })
                c.drawPath(dial, strokePaint)
                c.drawLine(0f, 0f, 0f, -42f, strokePaint)
                c.drawLine(0f, 0f, 32f, 0f, strokePaint)
            }
            "jew_earrings" -> {
                for (dx in listOf(-95f, 95f)) {
                    val stud = Path().apply { addCircle(dx, -20f, 22f, Path.Direction.CW) }
                    paint(stud)
                    val bell = Path().apply { moveTo(dx, 2f); lineTo(dx - 32f, 70f); lineTo(dx + 32f, 70f); close() }
                    paint(bell)
                }
            }
            "jew_glasses", "jew_sunglasses" -> {
                val l = Path().apply {
                    if (preset.id == "jew_sunglasses") addRoundRect(RectF(-155f, -48f, -20f, 48f), 20f, 20f, Path.Direction.CW)
                    else addCircle(-85f, 0f, 64f, Path.Direction.CW)
                }
                val r = Path().apply {
                    if (preset.id == "jew_sunglasses") addRoundRect(RectF(20f, -48f, 155f, 48f), 20f, 20f, Path.Direction.CW)
                    else addCircle(85f, 0f, 64f, Path.Direction.CW)
                }
                paint(l)
                paint(r)
                c.drawLine(-20f, 0f, 20f, 0f, strokePaint)
            }
            "jew_bindi" -> {
                val bindi = Path().apply { addCircle(0f, 0f, 42f, Path.Direction.CW) }
                paint(bindi)
            }
        }
        c.restore()
        return bmp
    }
}
