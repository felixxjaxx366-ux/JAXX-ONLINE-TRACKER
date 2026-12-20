package com.jaxx.onlinetracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jaxx.onlinetracker.ui.theme.JaxxNeonPurple
import com.jaxx.onlinetracker.ui.theme.JaxxNeonPurpleBright
import com.jaxx.onlinetracker.ui.theme.JaxxWhite
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun JaxxLogo(
    modifier: Modifier = Modifier,
    iconSize: Dp = 36.dp,
    showWordmark: Boolean = true
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Canvas(modifier = Modifier.size(iconSize)) {
            val radius = size.minDimension * 0.44f
            val center = Offset(size.width / 2f, size.height / 2f)
            val hexPath = Path().apply {
                for (i in 0 until 6) {
                    val angle = Math.toRadians((60 * i - 90).toDouble())
                    val x = center.x + radius * cos(angle).toFloat()
                    val y = center.y + radius * sin(angle).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            drawPath(
                path = hexPath,
                color = JaxxNeonPurple,
                style = Stroke(width = size.minDimension * 0.08f, join = StrokeJoin.Round)
            )
            // Monograma geométrico "J"
            val jPath = Path().apply {
                moveTo(center.x + radius * 0.22f, center.y - radius * 0.36f)
                lineTo(center.x + radius * 0.22f, center.y + radius * 0.14f)
                cubicTo(
                    center.x + radius * 0.22f, center.y + radius * 0.44f,
                    center.x - radius * 0.28f, center.y + radius * 0.46f,
                    center.x - radius * 0.30f, center.y + radius * 0.16f
                )
            }
            drawPath(
                path = jPath,
                color = JaxxWhite,
                style = Stroke(
                    width = size.minDimension * 0.10f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
            drawRect(
                color = JaxxNeonPurpleBright,
                topLeft = Offset(center.x - radius * 0.30f, center.y - radius * 0.34f),
                size = Size(radius * 0.24f, radius * 0.24f)
            )
        }
        if (showWordmark) {
            Text(
                text = "JAXX",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = JaxxWhite
                )
            )
        }
    }
}
