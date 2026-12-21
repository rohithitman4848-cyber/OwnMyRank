package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val BrandNavy = Color(0xFF10243E)
val BrandSaffron = Color(0xFFF97316)

/**
 * Clean vector emblem for "Own My Rank" (no text inside the mark):
 * - Dark navy open arc/ring
 * - Saffron-orange fountain pen nib filling the ring
 * - 5 small curved dots underneath representing options A, B, C, D, E
 */
@Composable
fun OwnMyRankLogo(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    arcColor: Color = BrandNavy,
    nibColor: Color = BrandSaffron,
    dotColor: Color = BrandNavy
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Own My Rank logo emblem" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.44f
        val ringR = minOf(w, h) * 0.34f
        val strokeW = minOf(w, h) * 0.095f

        // 1. Open dark navy arc framing the fountain pen nib
        drawArc(
            color = arcColor,
            startAngle = 140f,
            sweepAngle = 260f,
            useCenter = false,
            topLeft = Offset(cx - ringR, cy - ringR),
            size = Size(ringR * 2f, ringR * 2f),
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )

        // 2. Crisp saffron-orange fountain pen nib filling the ring
        val nibTopY = cy - ringR * 0.88f
        val nibMidY = cy + ringR * 0.08f
        val nibBaseY = cy + ringR * 0.72f
        val nibShoulderHalfW = ringR * 0.50f
        val nibBaseHalfW = ringR * 0.25f

        val nibPath = Path().apply {
            moveTo(cx, nibTopY)
            lineTo(cx + nibShoulderHalfW, nibMidY)
            lineTo(cx + nibBaseHalfW, nibBaseY)
            lineTo(cx - nibBaseHalfW, nibBaseY)
            lineTo(cx - nibShoulderHalfW, nibMidY)
            close()
        }
        drawPath(path = nibPath, color = nibColor)

        // Thin white nib slit + ink breather hole
        val slitStroke = (minOf(w, h) * 0.036f).coerceAtLeast(1.2f)
        drawLine(
            color = Color.White,
            start = Offset(cx, nibTopY + ringR * 0.14f),
            end = Offset(cx, cy + ringR * 0.06f),
            strokeWidth = slitStroke,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = Color.White,
            radius = ringR * 0.115f,
            center = Offset(cx, cy + ringR * 0.10f)
        )

        // Small navy collar bar at base of nib
        drawLine(
            color = arcColor,
            start = Offset(cx - nibBaseHalfW * 1.15f, nibBaseY + strokeW * 0.15f),
            end = Offset(cx + nibBaseHalfW * 1.15f, nibBaseY + strokeW * 0.15f),
            strokeWidth = strokeW * 0.55f,
            cap = StrokeCap.Round
        )

        // 3. Five curved dots underneath representing A, B, C, D, E
        val dotArcR = ringR * 1.24f
        val dotR = minOf(w, h) * 0.044f
        val anglesDeg = listOf(122f, 106f, 90f, 74f, 58f)
        anglesDeg.forEachIndexed { idx, deg ->
            val rad = deg * (PI / 180.0)
            val dx = cx + cos(rad).toFloat() * dotArcR
            val dy = cy + sin(rad).toFloat() * dotArcR
            drawCircle(
                color = if (idx == 4) nibColor else dotColor,
                radius = dotR,
                center = Offset(dx, dy)
            )
        }
    }
}
