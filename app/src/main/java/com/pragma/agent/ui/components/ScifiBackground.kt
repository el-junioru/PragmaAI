package com.pragma.agent.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

private class Star(
    var x: Float,
    var y: Float,
    val speed: Float,
    val brightness: Float,
    val size: Float,
    var phase: Float
)

@Composable
fun ScifiBackground(
    modifier: Modifier = Modifier,
    starCount: Int = 40
) {
    val stars = remember(starCount) {
        List(starCount) {
            Star(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                speed = 0.02f + Random.nextFloat() * 0.03f,
                brightness = 0.3f + Random.nextFloat() * 0.5f,
                size = 0.5f + Random.nextFloat() * 1.2f,
                phase = Random.nextFloat() * 100f
            )
        }
    }

    val starColor = Color(0xFFCCCCCC)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        for (star in stars) {
            star.y += star.speed / h
            star.x += (star.speed * 0.02f) / w
            if (star.y > 1f) {
                star.y = 0f
                star.x = Random.nextFloat()
            }
            if (star.x > 1f) star.x = 0f
            if (star.x < 0f) star.x = 1f

            star.phase += 0.04f
            val twinkle = ((kotlin.math.sin(star.phase) + 1f) / 2f) * 0.4f + 0.6f

            drawCircle(
                color = starColor.copy(alpha = star.brightness * twinkle),
                radius = star.size,
                center = Offset(star.x * w, star.y * h)
            )
        }
    }
}
