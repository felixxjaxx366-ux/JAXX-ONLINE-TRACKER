package com.jaxx.onlinetracker.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jaxx.onlinetracker.ui.theme.JaxxHairline
import com.jaxx.onlinetracker.ui.theme.JaxxNeonPurple
import com.jaxx.onlinetracker.ui.theme.JaxxNeonPurpleBright
import com.jaxx.onlinetracker.ui.theme.JaxxTextMuted
import com.jaxx.onlinetracker.ui.theme.JaxxTextSubtle

data class ChartBarPoint(
    val label: String,
    val value: Int
)

@Composable
fun ActivityBarChart(
    points: List<ChartBarPoint>,
    modifier: Modifier = Modifier,
    highlightMax: Boolean = true
) {
    val maxVal = (points.maxOfOrNull { it.value } ?: 0).coerceAtLeast(1)
    val animatedProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "barChartProgress"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
        ) {
            if (points.isEmpty()) return@Canvas

            val slotWidth = size.width / points.size
            val barWidth = (slotWidth * 0.56f).coerceAtMost(28.dp.toPx())
            val baseline = size.height - 6.dp.toPx()

            drawLine(
                color = JaxxHairline,
                start = Offset(0f, baseline),
                end = Offset(size.width, baseline),
                strokeWidth = 1.dp.toPx()
            )

            points.forEachIndexed { index, point ->
                val ratio = (point.value.toFloat() / maxVal.toFloat()) * animatedProgress
                val barHeight = if (point.value > 0) (ratio * (baseline - 8.dp.toPx())).coerceAtLeast(6.dp.toPx()) else 2.dp.toPx()
                val left = index * slotWidth + (slotWidth - barWidth) / 2f
                val color = when {
                    point.value == 0 -> JaxxHairline
                    highlightMax && point.value == maxVal -> JaxxNeonPurpleBright
                    else -> JaxxNeonPurple
                }
                drawRoundRect(
                    color = color,
                    topLeft = Offset(left, baseline - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEach { point ->
                Text(
                    text = point.label,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (point.value > 0) JaxxTextMuted else JaxxTextSubtle
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
            }
        }
    }
}
