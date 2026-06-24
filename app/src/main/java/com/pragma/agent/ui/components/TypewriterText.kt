package com.pragma.agent.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun TypewriterText(
    text: String,
    modifier: Modifier = Modifier,
    dimmed: Boolean = false,
    size: TextUnit = 14.sp,
    delayMs: Long = 15,
    onComplete: () -> Unit = {}
) {
    var visibleChars by remember(text) { mutableStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(text) {
        visibleChars = 0
        finished = false
        for (i in text.indices) {
            visibleChars = i + 1
            delay(delayMs)
        }
        finished = true
        onComplete()
    }

    TerminalText(
        text = text.take(visibleChars) + if (!finished) "▌" else "",
        dimmed = dimmed,
        size = size,
        modifier = modifier
    )
}
