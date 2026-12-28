package com.example.studio.rigforge.rig
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.studio.rigforge.model.WheelStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object VehicleRenderer {

    fun DrawScope.drawProceduralBodyPlaceholder(bodyRect: Size, origin: Offset) {
        val w = bodyRect.width
        val h = bodyRect.height
        val x = origin.x
        val y = origin.y

        // Lower chassis
        drawRoundRect(
            color = Color(0xFF2563EB),
            topLeft = Offset(x + w * 0.04f, y + h * 0.42f),
            size = Size(w * 0.92f, h * 0.40f),
            cornerRadius = CornerRadius(h * 0.14f, h * 0.14f),
        )
        // Upper cabin
        drawRoundRect(
            color = Color(0xFF1D4ED8),
            topLeft = Offset(x + w * 0.22f, y + h * 0.12f),
            size = Size(w * 0.50f, h * 0.36f),
            cornerRadius = CornerRadius(h * 0.14f, h * 0.14f),
        )
        // Windows
        drawRoundRect(
            color = Color(0xFF93C5FD).copy(alpha = 0.72f),
            topLeft = Offset(x + w * 0.27f, y + h * 0.18f),
            size = Size(w * 0.18f, h * 0.20f),
            cornerRadius = CornerRadius(h * 0.05f, h * 0.05f),
        )
        drawRoundRect(
            color = Color(0xFF93C5FD).copy(alpha = 0.72f),
            topLeft = Offset(x + w * 0.48f, y + h * 0.18f),
            size = Size(w * 0.19f, h * 0.20f),
            cornerRadius = CornerRadius(h * 0.05f, h * 0.05f),
        )
        // Headlight & tail light
        drawRoundRect(
            color = Color(0xFFFDE047),
            topLeft = Offset(x + w * 0.90f, y + h * 0.50f),
            size = Size(w * 0.06f, h * 0.11f),
            cornerRadius = CornerRadius(6f, 6f),
        )
        drawRoundRect(
            color = Color(0xFFF43F5E),
            topLeft = Offset(x + w * 0.04f, y + h * 0.50f),
            size = Size(w * 0.04f, h * 0.11f),
            cornerRadius = CornerRadius(6f, 6f),
        )
        // Subtle body outline
        drawRoundRect(
            color = Color.White.copy(alpha = 0.18f),
            topLeft = Offset(x + w * 0.04f, y + h * 0.42f),
            size = Size(w * 0.92f, h * 0.40f),
            cornerRadius = CornerRadius(h * 0.14f, h * 0.14f),
            style = Stroke(2f),
        )
    }

    fun DrawScope.drawProceduralWheel(
        center: Offset,
        radius: Float,
        style: WheelStyle,
        angleDeg: Float,
    ) {
        withTransform({
            rotate(degrees = angleDeg, pivot = center)
        }) {
            val tireColor = when (style) {
                WheelStyle.CART_WOOD -> Color(0xFF6B3E26)
                else -> Color(0xFF181C24)
            }
            val rimColor = when (style) {
                WheelStyle.TRACTOR -> Color(0xFFF59E0B)
                WheelStyle.AUTO_SCOOTER -> Color(0xFF94A3B8)
                WheelStyle.CART_WOOD -> Color(0xFF925A34)
                else -> Color(0xFFCBD5E1)
            }
            val spokeCount = when (style) {
                WheelStyle.BIKE_SPOKE -> 12
                WheelStyle.CART_WOOD -> 8
                WheelStyle.TRUCK -> 6
                WheelStyle.TRACTOR -> 6
                WheelStyle.AUTO_SCOOTER -> 4
                else -> 5
            }

            // Tire
            drawCircle(tireColor, radius, center)
            // Tractor tread notches
            if (style == WheelStyle.TRACTOR) {
                for (i in 0 until 12) {
                    val rad = i * (2f * PI / 12f)
                    val p1 = Offset(
                        center.x + cos(rad).toFloat() * (radius * 0.88f),
                        center.y + sin(rad).toFloat() * (radius * 0.88f),
                    )
                    val p2 = Offset(
                        center.x + cos(rad).toFloat() * (radius * 1.06f),
                        center.y + sin(rad).toFloat() * (radius * 1.06f),
                    )
                    drawLine(tireColor, p1, p2, strokeWidth = (radius * 0.16f).coerceAtLeast(3f))
                }
            }
            // Rim circle
            drawCircle(
                color = rimColor,
                radius = radius * (if (style == WheelStyle.BIKE_SPOKE) 0.78f else 0.62f),
                center = center,
                style = Stroke(width = (radius * if (style == WheelStyle.CART_WOOD) 0.18f else 0.12f).coerceAtLeast(2f)),
            )
            if (style != WheelStyle.BIKE_SPOKE && style != WheelStyle.CART_WOOD) {
                drawCircle(Color(0xFF283142), radius * 0.56f, center)
            }
            // Spokes
            for (i in 0 until spokeCount) {
                val rad = i * (2f * PI / spokeCount)
                val inner = Offset(
                    center.x + cos(rad).toFloat() * (radius * 0.15f),
                    center.y + sin(rad).toFloat() * (radius * 0.15f),
                )
                val outer = Offset(
                    center.x + cos(rad).toFloat() * (radius * if (style == WheelStyle.BIKE_SPOKE) 0.76f else 0.56f),
                    center.y + sin(rad).toFloat() * (radius * if (style == WheelStyle.BIKE_SPOKE) 0.76f else 0.56f),
                )
                drawLine(
                    color = rimColor,
                    start = inner,
                    end = outer,
                    strokeWidth = (radius * if (style == WheelStyle.BIKE_SPOKE) 0.045f else 0.11f).coerceAtLeast(1.5f),
                )
            }
            // Hub cap
            drawCircle(rimColor, radius * 0.2f, center)
            drawCircle(Color(0xFF0F172A), radius * 0.08f, center)
            // Outer rim highlight
            drawCircle(Color.White.copy(alpha = 0.2f), radius, center, style = Stroke(1.5f))
        }
    }

    fun DrawScope.drawProceduralRotor(center: Offset, radius: Float, angleDeg: Float) {
        withTransform({
            rotate(degrees = angleDeg, pivot = center)
        }) {
            drawRoundRect(
                color = Color(0xFF38BDF8).copy(alpha = 0.85f),
                topLeft = Offset(center.x - radius, center.y - radius * 0.09f),
                size = Size(radius * 2f, radius * 0.18f),
                cornerRadius = CornerRadius(radius * 0.09f, radius * 0.09f),
            )
            drawRoundRect(
                color = Color(0xFF38BDF8).copy(alpha = 0.45f),
                topLeft = Offset(center.x - radius * 0.09f, center.y - radius * 0.65f),
                size = Size(radius * 0.18f, radius * 1.3f),
                cornerRadius = CornerRadius(radius * 0.09f, radius * 0.09f),
            )
            drawCircle(Color(0xFFF59E0B), radius * 0.14f, center)
        }
    }
}
