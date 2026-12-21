package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StretchAccuracy
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalOmrColors
import java.util.Locale

@Composable
fun AccuracyDonutChart(
    correct: Int,
    incorrect: Int,
    unattempted: Int,
    centerLabel: String,
    centerSublabel: String,
    modifier: Modifier = Modifier
) {
    val omrColors = LocalOmrColors.current
    val total = (correct + incorrect + unattempted).coerceAtLeast(1).toFloat()
    val correctSweep by animateFloatAsState(
        targetValue = (correct / total) * 360f,
        animationSpec = tween(700),
        label = "correctSweep"
    )
    val wrongSweep by animateFloatAsState(
        targetValue = (incorrect / total) * 360f,
        animationSpec = tween(700),
        label = "wrongSweep"
    )
    val skippedColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)

    Box(modifier = modifier.size(136.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(124.dp)) {
            val strokeW = 14.dp.toPx()
            val inset = strokeW / 2f
            val arcSize = Size(size.width - strokeW, size.height - strokeW)
            val topLeft = Offset(inset, inset)

            // Base ring (unattempted)
            drawArc(
                color = skippedColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeW)
            )
            if (correctSweep > 0.5f) {
                drawArc(
                    color = omrColors.correct,
                    startAngle = -90f,
                    sweepAngle = correctSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                )
            }
            if (wrongSweep > 0.5f) {
                drawArc(
                    color = omrColors.wrong,
                    startAngle = -90f + correctSweep,
                    sweepAngle = wrongSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerLabel,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = centerSublabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun StretchBreakdownBars(
    stretches: List<StretchAccuracy>,
    modifier: Modifier = Modifier
) {
    val omrColors = LocalOmrColors.current
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        stretches.forEach { s ->
            val total = (s.correct + s.incorrect + s.unattempted).coerceAtLeast(1).toFloat()
            val cFrac = s.correct / total
            val wFrac = s.incorrect / total
            val uFrac = s.unattempted / total
            val badgeColor = when {
                s.correct + s.incorrect == 0 -> MaterialTheme.colorScheme.onSurfaceVariant
                s.accuracyPercent >= 75.0 -> omrColors.correct
                s.accuracyPercent >= 50.0 -> omrColors.review
                else -> omrColors.wrong
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = s.label,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.width(58.dp)
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(omrColors.subtleSurface)
                ) {
                    if (cFrac > 0f) {
                        Box(
                            modifier = Modifier
                                .weight(cFrac)
                                .height(12.dp)
                                .background(omrColors.correct)
                        )
                    }
                    if (wFrac > 0f) {
                        Box(
                            modifier = Modifier
                                .weight(wFrac)
                                .height(12.dp)
                                .background(omrColors.wrong)
                        )
                    }
                    if (uFrac > 0f) {
                        Box(
                            modifier = Modifier
                                .weight(uFrac)
                                .height(12.dp)
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                        )
                    }
                }
                Text(
                    text = if (s.correct + s.incorrect == 0) "—"
                    else String.format(Locale.US, "%.0f%%", s.accuracyPercent),
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = badgeColor,
                    modifier = Modifier.width(36.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot("Correct", omrColors.correct)
            LegendDot("Wrong", omrColors.wrong)
            LegendDot("Skipped", MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
