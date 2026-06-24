package com.pragma.agent.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PragmaBlack = Color(0xFF000000)
val PragmaDark = Color(0xFF0A0A0A)
val PragmaDarkPanel = Color(0xFF111111)
val PragmaGreyDim = Color(0xFF444444)
val PragmaGreyMid = Color(0xFF888888)
val PragmaGreyBright = Color(0xFFBBBBBB)
val PragmaNeonCyan = Color(0xFF00F0FF)
val PragmaNeonGreen = Color(0xFF00FF9D)
val PragmaNeonPurple = Color(0xFFBB00FF)
val PragmaNeonBlue = Color(0xFF0066FF)
val PragmaAccentDim = Color(0x1A00FF9D)
val PragmaCyanDim = Color(0x1A00F0FF)

private val PragmaColorScheme = darkColorScheme(
    primary = PragmaNeonGreen,
    onPrimary = PragmaBlack,
    primaryContainer = PragmaAccentDim,
    onPrimaryContainer = PragmaNeonGreen,
    secondary = PragmaNeonCyan,
    onSecondary = PragmaBlack,
    secondaryContainer = PragmaCyanDim,
    onSecondaryContainer = PragmaNeonCyan,
    tertiary = PragmaGreyBright,
    onTertiary = PragmaBlack,
    background = PragmaBlack,
    onBackground = PragmaGreyBright,
    surface = PragmaBlack,
    onSurface = PragmaGreyBright,
    surfaceVariant = PragmaDarkPanel,
    onSurfaceVariant = PragmaGreyMid,
    outline = PragmaGreyDim,
    outlineVariant = PragmaDark,
)

@Composable
fun PragmaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PragmaColorScheme,
        content = content
    )
}
