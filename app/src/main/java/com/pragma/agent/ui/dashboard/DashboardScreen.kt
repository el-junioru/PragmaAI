package com.pragma.agent.ui.dashboard

import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pragma.agent.R
import com.pragma.agent.agent.AgentEngine
import com.pragma.agent.agent.AiBackend
import com.pragma.agent.storage.ConfigDataStore
import com.pragma.agent.ui.components.GlowingText
import com.pragma.agent.ui.components.RobotView3D
import com.pragma.agent.ui.components.ScifiBackground
import com.pragma.agent.ui.components.SpeechBubble
import com.pragma.agent.ui.components.TerminalText
import com.pragma.agent.ui.theme.PragmaNeonCyan
import com.pragma.agent.ui.theme.PragmaNeonGreen

@Composable
fun DashboardScreen(onSettings: () -> Unit = {}) {
    var input by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    var showResponse by remember { mutableStateOf(false) }
    var bubbleKey by remember { mutableStateOf(0) }
    val context = LocalContext.current

    var starCount by remember { mutableIntStateOf(40) }
    var autoRotate by remember { mutableStateOf(true) }
    var activeBackend by remember { mutableStateOf(AiBackend.NONE) }

    LaunchedEffect(Unit) {
        starCount = ConfigDataStore.getStarDensity(context)
        autoRotate = ConfigDataStore.getRobotAutoRotate(context)
        activeBackend = AgentEngine.getActiveBackend(context)
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()?.let { input = it }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ScifiBackground(starCount = starCount)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.logo_nobg),
                    contentDescription = "pragma",
                    modifier = Modifier.height(32.dp)
                )
                IconButton(onClick = onSettings) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = PragmaNeonCyan.copy(alpha = 0.5f)
                    )
                }
            }

            if (activeBackend != AiBackend.NONE) {
                GlowingText(
                    text = "AI: ${activeBackend.label}",
                    size = 9.sp,
                    glowColor = PragmaNeonGreen,
                    textColor = PragmaNeonGreen.copy(alpha = 0.6f),
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 2.dp)
                )
            } else {
                TerminalText(
                    text = "AI: not configured — open Settings",
                    dimmed = true,
                    size = 9.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 2.dp)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (showResponse && output.isNotBlank()) {
                    androidx.compose.runtime.key(bubbleKey) {
                        SpeechBubble(
                            text = output,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth(0.9f)
                                .padding(top = 16.dp),
                            tailAlignment = Alignment.CenterHorizontally
                        )
                    }
                }
                RobotView3D(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxSize(0.55f),
                    autoRotate = autoRotate
                )
                TerminalText(
                    text = "drag to rotate",
                    dimmed = true,
                    size = 8.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp)
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color(0x0FFFFFFF)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    TextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            if (input.isEmpty()) {
                                TerminalText(
                                    text = "ask or command...",
                                    dimmed = true,
                                    size = 13.sp
                                )
                            }
                        },
                        textStyle = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xBBFFFFFF),
                            fontSize = 13.sp
                        ),
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedContainerColor = Color(0x08000000),
                            unfocusedContainerColor = Color(0x08000000),
                            cursorColor = PragmaNeonCyan
                        ),
                        singleLine = true,
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        if (input.isNotBlank()) {
                                            showResponse = false
                                            bubbleKey++
                                            output = AgentEngine.process(input.trim(), context)
                                            input = ""
                                            showResponse = true
                                        }
                                    },
                                    modifier = Modifier.size(32.dp),
                                    colors = IconButtonDefaults.iconButtonColors(
                                        containerColor = PragmaNeonGreen.copy(alpha = 0.12f),
                                        contentColor = PragmaNeonGreen
                                    )
                                ) {
                                    TerminalText(text = "►", mono = false, size = 13.sp)
                                }
                                Spacer(modifier = Modifier.width(2.dp))
                                IconButton(
                                    onClick = {
                                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                            putExtra(RecognizerIntent.EXTRA_PROMPT, "pragma agent listening")
                                        }
                                        speechLauncher.launch(intent)
                                    },
                                    modifier = Modifier.size(32.dp),
                                    colors = IconButtonDefaults.iconButtonColors(
                                        containerColor = PragmaNeonCyan.copy(alpha = 0.08f),
                                        contentColor = PragmaNeonCyan
                                    )
                                ) {
                                    Icon(
                                        Icons.Default.Mic,
                                        contentDescription = "Voice",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
