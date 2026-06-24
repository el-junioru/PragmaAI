package com.pragma.agent.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pragma.agent.ui.theme.PragmaDarkPanel
import com.pragma.agent.ui.theme.PragmaNeonCyan

@Composable
fun SpeechBubble(
    text: String,
    modifier: Modifier = Modifier,
    tailAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    bubbleColor: Color = PragmaDarkPanel,
    borderColor: Color = PragmaNeonCyan.copy(alpha = 0.25f),
    maxLines: Int = 8
) {
    Surface(
        modifier = modifier
            .drawBehind {
                val tailSize = size.width * 0.06f
                val tailX = when (tailAlignment) {
                    Alignment.Start -> size.width * 0.2f
                    Alignment.End -> size.width * 0.8f
                    else -> size.width * 0.5f
                }
                val path = Path().apply {
                    moveTo(tailX - tailSize, size.height)
                    lineTo(tailX, size.height + tailSize * 1.4f)
                    lineTo(tailX + tailSize, size.height)
                    close()
                }
                drawPath(path, bubbleColor)
                drawPath(path, borderColor, style = Stroke(width = 1f))
            },
        shape = RoundedCornerShape(10.dp, 10.dp, 10.dp, 10.dp),
        color = bubbleColor,
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            TypewriterText(
                text = text,
                size = 12.sp,
                dimmed = false,
                delayMs = 10
            )
        }
    }
}
