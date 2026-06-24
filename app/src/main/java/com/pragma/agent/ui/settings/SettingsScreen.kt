package com.pragma.agent.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pragma.agent.agent.AiProvider
import com.pragma.agent.agent.ModelManager
import com.pragma.agent.agent.ModelState
import com.pragma.agent.storage.ConfigDataStore
import com.pragma.agent.ui.components.GlowingText
import com.pragma.agent.ui.components.TerminalText
import com.pragma.agent.ui.theme.PragmaDarkPanel
import com.pragma.agent.ui.theme.PragmaNeonCyan
import com.pragma.agent.ui.theme.PragmaNeonGreen
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var apiKey by remember { mutableStateOf("") }
    var openRouterKey by remember { mutableStateOf("") }
    var selectedProvider by remember { mutableStateOf(AiProvider.LOCAL) }
    var autoRotate by remember { mutableStateOf(true) }
    var starDensity by remember { mutableIntStateOf(60) }
    var modelState by remember { mutableStateOf(ModelState.NOT_DOWNLOADED) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var isDownloading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        apiKey = ConfigDataStore.getApiKey(context) ?: ""
        openRouterKey = ConfigDataStore.getOpenRouterKey(context) ?: ""
        selectedProvider = ConfigDataStore.getAiProvider(context)
        autoRotate = ConfigDataStore.getRobotAutoRotate(context)
        starDensity = ConfigDataStore.getStarDensity(context)
        val model = ModelManager.getModels().first()
        modelState = ModelManager.getModelState(context, model)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = PragmaNeonCyan.copy(alpha = 0.6f)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                GlowingText(
                    text = "settings",
                    size = 16.sp,
                    glowColor = PragmaNeonGreen,
                    textColor = PragmaNeonGreen
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // On-device LLM Model
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = PragmaDarkPanel
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    TerminalText(text = "on-device ai model", dimmed = true, size = 10.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    val model = ModelManager.getModels().first()
                    TerminalText(
                        text = model.displayName,
                        dimmed = false,
                        size = 13.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val stateText = when (modelState) {
                        ModelState.NOT_DOWNLOADED -> "not downloaded (${model.sizeMb}MB)"
                        ModelState.DOWNLOADING -> "downloading..."
                        ModelState.READY -> "ready"
                        ModelState.ERROR -> "error — re-download required"
                    }
                    TerminalText(
                        text = stateText,
                        dimmed = true,
                        size = 9.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (isDownloading) {
                        LinearProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier.fillMaxWidth(),
                            color = PragmaNeonCyan,
                            trackColor = Color(0xFF222222),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    if (modelState != ModelState.READY && !isDownloading) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    isDownloading = true
                                    scope.launch {
                                        val result = ModelManager.downloadModel(
                                            context = context,
                                            model = model,
                                            onProgress = { downloadProgress = it }
                                        )
                                        isDownloading = false
                                        modelState = if (result.isSuccess) ModelState.READY
                                        else ModelState.ERROR
                                    }
                                },
                            shape = RoundedCornerShape(6.dp),
                            color = PragmaNeonCyan.copy(alpha = 0.12f)
                        ) {
                            TerminalText(
                                text = "download model",
                                size = 12.sp,
                                modifier = Modifier.padding(vertical = 10.dp),
                                center = true
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // AI Provider
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = PragmaDarkPanel
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    TerminalText(text = "cloud ai provider", dimmed = true, size = 10.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    AiProvider.entries.forEach { provider ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedProvider = provider }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(18.dp),
                                shape = RoundedCornerShape(9.dp),
                                color = if (selectedProvider == provider) PragmaNeonGreen
                                        else Color(0xFF333333)
                            ) {}
                            Spacer(modifier = Modifier.width(10.dp))
                            TerminalText(
                                text = provider.displayName,
                                dimmed = selectedProvider != provider,
                                size = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // API Key
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = PragmaDarkPanel
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val keyLabel = when (selectedProvider) {
                        AiProvider.GEMINI -> "gemini api key"
                        AiProvider.OPENROUTER -> "openrouter api key"
                        AiProvider.LOCAL -> "no api key needed"
                    }
                    val keyHint = when (selectedProvider) {
                        AiProvider.GEMINI -> "paste your Gemini API key"
                        AiProvider.OPENROUTER -> "paste your OpenRouter API key"
                        AiProvider.LOCAL -> "using local pattern engine"
                    }
                    val keyHelp = when (selectedProvider) {
                        AiProvider.GEMINI -> "Get a free key at aistudio.google.com"
                        AiProvider.OPENROUTER -> "Get a key at openrouter.ai/keys"
                        AiProvider.LOCAL -> "Pattern-based responses, no API call needed"
                    }

                    TerminalText(text = keyLabel, dimmed = true, size = 10.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = when (selectedProvider) {
                            AiProvider.GEMINI -> apiKey
                            AiProvider.OPENROUTER -> openRouterKey
                            AiProvider.LOCAL -> ""
                        },
                        onValueChange = {
                            when (selectedProvider) {
                                AiProvider.GEMINI -> apiKey = it
                                AiProvider.OPENROUTER -> openRouterKey = it
                                AiProvider.LOCAL -> {}
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = selectedProvider != AiProvider.LOCAL,
                        placeholder = {
                            TerminalText(text = keyHint, dimmed = true, size = 12.sp)
                        },
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                            color = PragmaNeonCyan.copy(alpha = 0.7f)
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PragmaNeonCyan.copy(alpha = 0.4f),
                            unfocusedBorderColor = Color(0xFF333333),
                            cursorColor = PragmaNeonCyan,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledBorderColor = Color(0xFF222222),
                            disabledTextColor = Color(0xFF444444),
                            disabledContainerColor = Color.Transparent
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TerminalText(text = keyHelp, dimmed = true, size = 9.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Robot auto-rotate
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = PragmaDarkPanel
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        TerminalText(text = "robot auto-rotate", dimmed = false, size = 13.sp)
                        TerminalText(text = if (autoRotate) "Robot spins slowly" else "Fixed position", dimmed = true, size = 9.sp)
                    }
                    Switch(
                        checked = autoRotate,
                        onCheckedChange = { autoRotate = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PragmaNeonGreen,
                            checkedTrackColor = PragmaNeonGreen.copy(alpha = 0.3f),
                            uncheckedThumbColor = Color(0xFF666666),
                            uncheckedTrackColor = Color(0xFF222222)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Star density
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = PragmaDarkPanel
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    TerminalText(text = "background stars", dimmed = false, size = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf(30 to "low", 60 to "medium", 120 to "high").forEach { (count, label) ->
                            Surface(
                                modifier = Modifier
                                    .width(90.dp)
                                    .padding(horizontal = 2.dp)
                                    .clickable { starDensity = count },
                                shape = RoundedCornerShape(6.dp),
                                color = if (starDensity == count) PragmaNeonGreen.copy(alpha = 0.15f)
                                        else Color(0xFF1A1A1A)
                            ) {
                                TerminalText(
                                    text = label,
                                    dimmed = starDensity != count,
                                    size = 11.sp,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    center = true
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Save button
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        scope.launch {
                            ConfigDataStore.saveApiKey(context, apiKey)
                            ConfigDataStore.saveOpenRouterKey(context, openRouterKey)
                            ConfigDataStore.saveAiProvider(context, selectedProvider)
                            ConfigDataStore.saveRobotAutoRotate(context, autoRotate)
                            ConfigDataStore.saveStarDensity(context, starDensity)
                        }
                        onBack()
                    },
                shape = RoundedCornerShape(8.dp),
                color = PragmaNeonGreen.copy(alpha = 0.15f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TerminalText(text = "save & return", mono = false, size = 14.sp)
                }
            }
        }
    }
}
