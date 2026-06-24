package com.pragma.agent.ui.splash

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pragma.agent.R
import com.pragma.agent.ui.components.GlowingText
import com.pragma.agent.ui.components.ScifiBackground
import com.pragma.agent.ui.components.TypewriterText
import com.pragma.agent.ui.dashboard.VelocityArc
import com.pragma.agent.ui.theme.PragmaNeonCyan
import com.pragma.agent.ui.theme.PragmaNeonGreen
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var showArc by remember { mutableStateOf(false) }
    var showTitle by remember { mutableStateOf(false) }
    var showSubtitle by remember { mutableStateOf(false) }
    var showInit by remember { mutableStateOf(false) }

    val arcAlpha by animateFloatAsState(
        targetValue = if (showArc) 1f else 0f,
        animationSpec = tween(800)
    )
    val titleScale by animateFloatAsState(
        targetValue = if (showTitle) 1f else 0.6f,
        animationSpec = tween(600)
    )

    LaunchedEffect(Unit) {
        showArc = true
        delay(600)
        showTitle = true
        delay(500)
        showSubtitle = true
        delay(700)
        showInit = true
        delay(3000)
        onFinished()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        ScifiBackground()

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(arcAlpha)
            ) {
                VelocityArc(
                    size = 120.dp,
                    progress = 0.85f,
                    accentColor = PragmaNeonCyan,
                    trackColor = Color(0xFF222222),
                    glowColor = PragmaNeonCyan.copy(alpha = 0.3f)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            if (showTitle) {
                Image(
                    painter = painterResource(R.drawable.logo_nobg),
                    contentDescription = "pragma",
                    modifier = Modifier
                        .scale(titleScale)
                        .height(72.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (showSubtitle) {
                GlowingText(
                    text = "system agent",
                    glowColor = PragmaNeonCyan,
                    textColor = PragmaNeonCyan.copy(alpha = 0.6f),
                    size = 14.sp,
                    center = true
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            if (showInit) {
                TypewriterText(
                    text = "> initializing subsystems...",
                    dimmed = true,
                    size = 11.sp,
                    delayMs = 40
                )
            }
        }
    }
}
