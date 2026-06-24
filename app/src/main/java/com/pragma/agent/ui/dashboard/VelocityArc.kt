package com.pragma.agent.ui.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VelocityArc(
    modifier: Modifier = Modifier,
    size: Dp = 200.dp,
    progress: Float = 0.72f,
    accentColor: Color = Color(0xFF00FF9D),
    trackColor: Color = Color(0xFF444444),
    glowColor: Color = Color(0x4400FF9D)
) {
    Canvas(
        modifier = modifier.size(size)
    ) {
        val strokeWidth = size.toPx() * 0.08f
        val radius = (size.toPx() - strokeWidth) / 2f
        val center = Offset(size.toPx() / 2f, size.toPx() / 2f)
        val sweepAngle = 270f
        val startAngle = 135f
        val currentAngle = startAngle + sweepAngle * progress

        drawCircle(
            color = trackColor,
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        drawArc(
            color = accentColor,
            startAngle = startAngle,
            sweepAngle = sweepAngle * progress,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        drawCircle(
            color = glowColor,
            radius = strokeWidth * 1.5f,
            center = Offset(
                center.x + radius * cos((currentAngle - 90) * PI / 180f).toFloat(),
                center.y + radius * sin((currentAngle - 90) * PI / 180f).toFloat()
            )
        )
    }
}
