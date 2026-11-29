package dev.kometa.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import dev.kometa.launcher.designsystem.KometaTheme
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SpeedGauge(speedKmh: Int?, modifier: Modifier = Modifier) {
    val colors = KometaTheme.colors
    val type = KometaTheme.type
    Box(modifier) {
        Canvas(Modifier.fillMaxSize().padding(6.dp)) {
            val stroke = 11.dp.toPx()
            val pad = 18.dp.toPx()
            val diameter = size.minDimension - pad * 2
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)
            val start = 140f
            val sweep = 260f
            drawArc(
                color = colors.line,
                startAngle = start,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            val fraction = ((speedKmh ?: 0) / 220f).coerceIn(0f, 1f)
            if (speedKmh != null && fraction > 0f) {
                drawArc(
                    color = colors.amber,
                    startAngle = start,
                    sweepAngle = sweep * fraction,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
            val center = Offset(topLeft.x + diameter / 2f, topLeft.y + diameter / 2f)
            val radius = diameter / 2f
            repeat(11) { index ->
                val t = index / 10f
                val angle = Math.toRadians((start + sweep * t).toDouble())
                val inner = radius - 26.dp.toPx()
                val outer = radius - 10.dp.toPx()
                val cosA = cos(angle).toFloat()
                val sinA = sin(angle).toFloat()
                val lit = speedKmh != null && t <= fraction
                drawLine(
                    color = if (lit) colors.amber else colors.muted.copy(alpha = 0.35f),
                    start = Offset(center.x + cosA * inner, center.y + sinA * inner),
                    end = Offset(center.x + cosA * outer, center.y + sinA * outer),
                    strokeWidth = if (index % 2 == 0) 2.4.dp.toPx() else 1.4.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = speedKmh?.toString() ?: "—",
                style = type.gauge,
                color = colors.ink,
            )
            Text(text = Copy.KMH, style = type.eyebrow, color = colors.muted)
        }
    }
}
