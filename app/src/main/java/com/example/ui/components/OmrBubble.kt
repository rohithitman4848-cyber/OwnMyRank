package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BubbleGraphiteCore
import com.example.ui.theme.BubbleGraphiteLight
import com.example.ui.theme.BubbleGraphiteMid
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalOmrColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive OMR option bubble with a realistic 480ms radial/spiral pen-or-pencil fill animation.
 * Reserves a minimum 48.dp touch target when interactive while keeping the drawn circle crisp.
 */
@Composable
fun OmrBubble(
    optionLabel: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    questionNumber: Int = 0,
    enabled: Boolean = true,
    bubbleSize: Dp = 32.dp,
    enforceMinTouchTarget: Boolean = true,
    ringColorOverride: Color? = null,
    fillColorOverride: Color? = null,
    testTagValue: String? = null
) {
    val omrColors = LocalOmrColors.current
    val ringColor = ringColorOverride ?: omrColors.bubbleRing
    val fillCore = fillColorOverride ?: BubbleGraphiteCore
    val fillMid = fillColorOverride?.copy(alpha = 0.88f) ?: BubbleGraphiteMid
    val fillLight = fillColorOverride?.copy(alpha = 0.72f) ?: BubbleGraphiteLight
    val textMeasurer = rememberTextMeasurer()

    // Animates 0f -> 1f with a smooth hand-drawn spiral shading curve
    val fillProgress = remember { Animatable(if (isSelected) 1f else 0f) }

    LaunchedEffect(isSelected) {
        if (isSelected) {
            fillProgress.snapTo(0f)
            fillProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 480,
                    easing = CubicBezierEasing(0.22f, 0.8f, 0.28f, 1f)
                )
            )
        } else {
            fillProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 160)
            )
        }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val sizeMod = if (enforceMinTouchTarget) {
        modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
    } else {
        modifier.size(bubbleSize + 8.dp)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = sizeMod
            .clip(CircleShape)
            .then(if (testTagValue != null) Modifier.testTag(testTagValue) else Modifier)
            .semantics {
                contentDescription = if (questionNumber > 0) {
                    "Question $questionNumber option $optionLabel"
                } else {
                    "Option $optionLabel"
                }
                selected = isSelected
            }
            .clickable(
                enabled = enabled,
                role = Role.RadioButton,
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 22.dp, color = ringColor),
                onClick = onClick
            )
    ) {
        Canvas(modifier = Modifier.size(bubbleSize)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val outerR = (minOf(w, h) / 2f) - 1.5.dp.toPx()
            val p = fillProgress.value

            // Unfilled subtle interior background
            drawCircle(
                color = if (omrColors.isDark) Color(0xFF1D2330) else Color.White,
                radius = outerR,
                center = Offset(cx, cy)
            )

            // Outer printed theme ring
            drawCircle(
                color = ringColor.copy(alpha = if (p > 0.7f) 0.9f else 0.78f),
                radius = outerR,
                center = Offset(cx, cy),
                style = Stroke(width = 1.6.dp.toPx())
            )

            if (p > 0.01f) {
                // Phase 1: Outer sweeping conic pencil ring (0.0 -> 0.55)
                val ringSweep = ((p / 0.55f).coerceIn(0f, 1f)) * 360f
                drawArc(
                    color = fillMid.copy(alpha = 0.85f),
                    startAngle = -90f,
                    sweepAngle = ringSweep,
                    useCenter = false,
                    topLeft = Offset(cx - outerR * 0.76f, cy - outerR * 0.76f),
                    size = Size(outerR * 1.52f, outerR * 1.52f),
                    style = Stroke(width = outerR * 0.42f, cap = StrokeCap.Round)
                )

                // Phase 2: Realistic swirling spiral pencil shading moving inward
                val spiralTurns = 3.2f
                val maxSteps = 96
                val currentSteps = (maxSteps * p).toInt().coerceAtLeast(2)
                val spiralPath = Path()
                for (i in 0..currentSteps) {
                    val t = i.toFloat() / maxSteps
                    val angle = (-PI / 2.0) + (t * spiralTurns * 2.0 * PI)
                    // Subtle organic pencil wobble
                    val wobble = sin(t * 28.0).toFloat() * (outerR * 0.03f)
                    val radius = (outerR * 0.84f * (1f - t * 0.94f)) + wobble
                    val x = cx + cos(angle).toFloat() * radius
                    val y = cy + sin(angle).toFloat() * radius
                    if (i == 0) spiralPath.moveTo(x, y) else spiralPath.lineTo(x, y)
                }
                drawPath(
                    path = spiralPath,
                    color = if (fillColorOverride != null) fillCore else if (omrColors.isDark) Color(0xFF0A0C10) else fillCore,
                    style = Stroke(width = outerR * 0.46f, cap = StrokeCap.Round)
                )

                // Phase 3: Blend into lush velvety solid charcoal graphite core
                val coreAlpha = ((p - 0.52f) / 0.48f).coerceIn(0f, 1f)
                if (coreAlpha > 0f) {
                    val graphiteBrush = Brush.radialGradient(
                        colors = listOf(
                            fillLight.copy(alpha = coreAlpha * 0.95f),
                            fillMid.copy(alpha = coreAlpha),
                            fillCore.copy(alpha = coreAlpha)
                        ),
                        center = Offset(cx - outerR * 0.25f, cy - outerR * 0.25f),
                        radius = outerR * 1.45f
                    )
                    drawCircle(
                        brush = graphiteBrush,
                        radius = outerR - 0.6.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                }
            }

            // Crisp centered letter inside bubble
            val letterColor = if (p > 0.45f) {
                Color.White.copy(alpha = 0.95f)
            } else {
                ringColor
            }
            val textResult = textMeasurer.measure(
                text = optionLabel,
                style = TextStyle(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = letterColor
                )
            )
            drawText(
                textLayoutResult = textResult,
                topLeft = Offset(
                    x = cx - textResult.size.width / 2f,
                    y = cy - textResult.size.height / 2f
                )
            )
        }
    }
}

/**
 * Compact static bubble badge used in Result review & Theme swatch previews.
 */
@Composable
fun StaticBubbleSwatch(
    label: String,
    fillColor: Color,
    borderColor: Color,
    textColor: Color,
    size: Dp = 26.dp,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = (minOf(this.size.width, this.size.height) / 2f) - 1.dp.toPx()
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            drawCircle(color = fillColor, radius = r, center = c)
            drawCircle(color = borderColor, radius = r, center = c, style = Stroke(1.5.dp.toPx()))
            val measured = textMeasurer.measure(
                text = label,
                style = TextStyle(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = textColor
                )
            )
            drawText(
                measured,
                topLeft = Offset(c.x - measured.size.width / 2f, c.y - measured.size.height / 2f)
            )
        }
    }
}
