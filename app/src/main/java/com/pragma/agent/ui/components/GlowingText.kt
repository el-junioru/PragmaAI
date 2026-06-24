package com.pragma.agent.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Modifier
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign

@Composable
fun GlowingText(
    text: String,
    modifier: Modifier = Modifier,
    glowColor: Color = Color(0xFF00FF9D),
    textColor: Color = Color(0xFF00FF9D),
    size: TextUnit = 24.sp,
    mono: Boolean = true,
    center: Boolean = false
) {
    Text(
        text = text,
        modifier = modifier,
        style = TextStyle(
            fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
            fontSize = size,
            color = textColor,
            textAlign = if (center) TextAlign.Center else TextAlign.Start,
            shadow = androidx.compose.ui.graphics.Shadow(
                color = glowColor.copy(alpha = 0.6f),
                offset = androidx.compose.ui.geometry.Offset(0f, 0f),
                blurRadius = 20f
            )
        )
    )
}
