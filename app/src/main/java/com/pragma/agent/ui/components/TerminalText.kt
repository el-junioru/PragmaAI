package com.pragma.agent.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

@Composable
fun TerminalText(
    text: String,
    modifier: Modifier = Modifier,
    dimmed: Boolean = false,
    mono: Boolean = true,
    size: TextUnit = 14.sp,
    center: Boolean = false
) {
    Text(
        text = text,
        modifier = modifier,
        fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
        fontSize = size,
        color = if (dimmed) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        textAlign = if (center) TextAlign.Center else TextAlign.Start
    )
}
