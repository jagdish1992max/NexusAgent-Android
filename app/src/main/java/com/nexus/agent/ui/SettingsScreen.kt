package com.nexus.agent.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexus.agent.data.AgentConfig
import com.nexus.agent.data.AiMode
import com.nexus.agent.data.GEMINI_VOICE_PRESETS
import com.nexus.agent.data.VoiceEngine
import com.nexus.agent.ui.theme.CyberCardShape
import com.nexus.agent.ui.theme.CyberGridBackground
import com.nexus.agent.ui.theme.CyberGridLine
import com.nexus.agent.ui.theme.CyberPanel
import com.nexus.agent.ui.theme.CyberPanelAlt
import com.nexus.agent.ui.theme.CyberSmallShape
import com.nexus.agent.ui.theme.NeonCyan
import com.nexus.agent.ui.theme.NeonMatrix
import java.util.Locale

@Composable
fun SettingsScreen(viewModel: AgentViewModel) {
    val savedConfig by viewModel.config.collectAsState()
    val availableModels by viewModel.availableModels.collectAsState()
    val modelsFetchStatus by viewModel.modelsFetchStatus.collectAsState()
    val ttsStatus by viewModel.ttsStatus.collectAsState()

    var aiMode by remember { mutableStateOf(savedConfig.aiMode) }
    var geminiKey by remember { mutableStateOf(savedConfig.geminiApiKey) }
    var geminiModel by remember { mutableStateOf(savedConfig.geminiModel) }
    var localUrl by remember { mutableStateOf(savedConfig.localBaseUrl) }
    var localModel by remember { mutableStateOf(savedConfig.localModel) }
    var localApiKey by remember { mutableStateOf(savedConfig.localApiKey) }
    var voiceOutput by remember { mutableStateOf(savedConfig.voiceOutputEnabled) }
    var voiceLang by remember { mutableStateOf(savedConfig.voiceLanguage) }
    var voiceEngine by remember { mutableStateOf(savedConfig.voiceEngine) }
    var geminiTtsModel by remember { mutableStateOf(savedConfig.geminiTtsModel) }
    var geminiVoiceName by remember { mutableStateOf(savedConfig.geminiVoiceName) }
    var systemPitch by remember { mutableFloatStateOf(savedConfig.systemVoicePitch) }
    var systemSpeed by remember { mutableFloatStateOf(savedConfig.systemVoiceSpeed) }
    var maxSteps by remember { mutableFloatStateOf(savedConfig.maxSteps.toFloat()) }
    var overlayEnabled by remember { mutableStateOf(savedConfig.overlayEnabled) }
    var wakeWordEnabled by remember { mutableStateOf(savedConfig.wakeWordEnabled) }
    var picovoiceAccessKey by remember { mutableStateOf(savedConfig.picovoiceAccessKey) }
    var savedBanner by remember { mutableStateOf(false) }

    LaunchedEffect(savedConfig) {
        aiMode = savedConfig.aiMode
        geminiKey = savedConfig.geminiApiKey
        geminiModel = savedConfig.geminiModel
        localUrl = savedConfig.localBaseUrl
        localModel = savedConfig.localModel
        localApiKey = savedConfig.localApiKey
        voiceOutput = savedConfig.voiceOutputEnabled
        voiceLang = savedConfig.voiceLanguage
        voiceEngine = savedConfig.voiceEngine
        geminiTtsModel = savedConfig.geminiTtsModel
        geminiVoiceName = savedConfig.geminiVoiceName
        systemPitch = savedConfig.systemVoicePitch
        systemSpeed = savedConfig.systemVoiceSpeed
        maxSteps = savedConfig.maxSteps.toFloat()
        overlayEnabled = savedConfig.overlayEnabled
        wakeWordEnabled = savedConfig.wakeWordEnabled
        picovoiceAccessKey = savedConfig.picovoiceAccessKey
    }

    fun currentDraftConfig() = AgentConfig(
        aiMode = aiMode,
        geminiApiKey = geminiKey,
        geminiModel = geminiModel,
        localBaseUrl = localUrl,
        localModel = localModel,
        localApiKey = localApiKey,
        voiceOutputEnabled = voiceOutput,
        voiceLanguage = voiceLang,
        voiceEngine = voiceEngine,
        geminiTtsModel = geminiTtsModel,
        geminiVoiceName = geminiVoiceName,
        systemVoicePitch = systemPitch,
        systemVoiceSpeed = systemSpeed,
        maxSteps = maxSteps.toInt(),
        overlayEnabled = overlayEnabled,
        wakeWordEnabled = wakeWordEnabled,
        picovoiceAccessKey = picovoiceAccessKey
    )

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NeonCyan,
        unfocusedBorderColor = CyberGridLine,
        focusedContainerColor = CyberPanelAlt,
        unfocusedContainerColor = CyberPanelAlt
    )

    CyberGridBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "// CORE_CONFIG & VOICE_SYNTH",
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NeonCyan
            )

            // AI Mode Card
            CyberSectionCard("[01] AI_ROUTING_MODE") {
                AiMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { aiMode = mode }
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = aiMode == mode, onClick = { aiMode = mode })
                        Text(mode.label, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // Gemini Cloud Card
            CyberSectionCard("[02] GEMINI_CLOUD_BRAIN") {
                OutlinedTextField(
                    value = geminiKey,
                    onValueChange = { geminiKey = it },
                    label = { Text("Gemini API Key") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = CyberSmallShape,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = geminiModel,
                    onValueChange = { geminiModel = it },
                    label = { Text("Gemini Model") },
                    singleLine = true,
                    shape = CyberSmallShape,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("gemini-3.5-flash-lite", "gemini-3.5-flash", "gemini-3-pro").forEach { m ->
                        CyberTagChip(label = m, selected = geminiModel == m) { geminiModel = m }
                    }
                }
                OutlinedButton(
                    shape = CyberSmallShape,
                    onClick = { viewModel.fetchGeminiModels(geminiKey) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("FETCH ACTIVE GEMINI MODELS", fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                }
                if (!modelsFetchStatus.isNullOrBlank()) {
                    Text(
                        modelsFetchStatus.orEmpty(),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = NeonMatrix
                    )
                }
                if (availableModels.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableModels.take(16).forEach { m ->
                            CyberTagChip(
                                label = m,
                                selected = geminiModel == m || geminiTtsModel == m
                            ) {
                                if (m.contains("tts", ignoreCase = true)) {
                                    geminiTtsModel = m
                                } else {
                                    geminiModel = m
                                }
                            }
                        }
                    }
                }
            }

            // Natural AI Voice Card
            CyberSectionCard("[03] JARVIS_VOICE_SYNTHESIS") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Voice Reply (TTS)", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = voiceOutput, onCheckedChange = { voiceOutput = it })
                }

                VoiceEngine.entries.forEach { engine ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { voiceEngine = engine }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = voiceEngine == engine, onClick = { voiceEngine = engine })
                        Text(engine.label, style = MaterialTheme.typography.bodySmall)
                    }
                }

                if (voiceEngine == VoiceEngine.GEMINI_CLOUD_TTS) {
                    OutlinedTextField(
                        value = geminiTtsModel,
                        onValueChange = { geminiTtsModel = it },
                        label = { Text("Gemini TTS Model") },
                        singleLine = true,
                        shape = CyberSmallShape,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("gemini-3.8-flash-lite-tts", "gemini-3.8-flash-tts").forEach { m ->
                            CyberTagChip(label = m, selected = geminiTtsModel == m) { geminiTtsModel = m }
                        }
                    }

                    Text(
                        "VOICE CHARACTER:",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = NeonMatrix
                    )
                    GEMINI_VOICE_PRESETS.forEach { preset ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { geminiVoiceName = preset.name }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = geminiVoiceName.equals(preset.name, ignoreCase = true),
                                onClick = { geminiVoiceName = preset.name }
                            )
                            Column {
                                Text(preset.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    preset.style,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Text(
                    String.format(Locale.US, "System Fallback Pitch: %.2f (lower = deeper male)", systemPitch),
                    style = MaterialTheme.typography.bodySmall
                )
                Slider(
                    value = systemPitch,
                    onValueChange = { systemPitch = it },
                    valueRange = 0.65f..1.35f
                )

                Text(
                    String.format(Locale.US, "System Fallback Speed: %.2fx", systemSpeed),
                    style = MaterialTheme.typography.bodySmall
                )
                Slider(
                    value = systemSpeed,
                    onValueChange = { systemSpeed = it },
                    valueRange = 0.75f..1.4f
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(shape = CyberSmallShape, onClick = { voiceLang = "en-IN" }) {
                        Text(if (voiceLang == "en-IN") "✓ English (IN)" else "English (IN)")
                    }
                    OutlinedButton(shape = CyberSmallShape, onClick = { voiceLang = "hi-IN" }) {
                        Text(if (voiceLang == "hi-IN") "✓ Hindi (IN)" else "Hindi (IN)")
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        shape = CyberSmallShape,
                        onClick = { viewModel.testVoice(currentDraftConfig()) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("TEST VOICE", fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                    }
                    OutlinedButton(shape = CyberSmallShape, onClick = { viewModel.stopSpeaking() }) {
                        Text("STOP", fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                    }
                }
                if (!ttsStatus.isNullOrBlank()) {
                    Text(ttsStatus.orEmpty(), fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = NeonCyan)
                }
            }

            // Local / Fallback Endpoint Card
            CyberSectionCard("[04] LOCAL_FALLBACK (OLLAMA / OAI)") {
                OutlinedTextField(
                    value = localUrl,
                    onValueChange = { localUrl = it },
                    label = { Text("Completions Endpoint URL") },
                    singleLine = true,
                    shape = CyberSmallShape,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(shape = CyberSmallShape, onClick = {
                        localUrl = "http://127.0.0.1:11434/v1/chat/completions"
                        localModel = "qwen2.5:3b"
                    }) {
                        Text("Ollama Preset", fontSize = 11.sp)
                    }
                    OutlinedButton(shape = CyberSmallShape, onClick = {
                        localUrl = "http://127.0.0.1:20128/v1/chat/completions"
                    }) {
                        Text("Local Proxy", fontSize = 11.sp)
                    }
                }
                OutlinedTextField(
                    value = localModel,
                    onValueChange = { localModel = it },
                    label = { Text("Local/Fallback Model") },
                    singleLine = true,
                    shape = CyberSmallShape,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = localApiKey,
                    onValueChange = { localApiKey = it },
                    label = { Text("Bearer Key (optional)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = CyberSmallShape,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Agent Behavior
            CyberSectionCard("[05] AGENT_EXECUTION") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Floating Stop Overlay Pill", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = overlayEnabled, onCheckedChange = { overlayEnabled = it })
                }

                Text("Max Agent Steps: ${maxSteps.toInt()}", style = MaterialTheme.typography.bodySmall)
                Slider(
                    value = maxSteps,
                    onValueChange = { maxSteps = it },
                    valueRange = 3f..25f
                )
            }

            CyberSectionCard("[06] LOCAL_WAKE_WORD") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable ‘Hey Jarvis’ wake phrase", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = wakeWordEnabled, onCheckedChange = { wakeWordEnabled = it })
                }
                Text(
                    "Optional, off by default. Wake detection runs on-device with Picovoice Porcupine. " +
                        "Say ‘Hey Jarvis’, wait for ‘Yes, Boss?’, then speak the command. Android's speech recognizer handles that command and may use network processing. " +
                        "Start Jarvis from the main screen to keep the foreground microphone service active.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = picovoiceAccessKey,
                    onValueChange = { picovoiceAccessKey = it },
                    label = { Text("Picovoice AccessKey") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = CyberSmallShape,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Get an AccessKey from console.picovoice.ai. It is stored in this app's local preferences; do not share it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                shape = CyberSmallShape,
                onClick = {
                    viewModel.saveConfig(currentDraftConfig())
                    savedBanner = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("SAVE CONFIGURATION", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }

            if (savedBanner) {
                Text(
                    "> CONFIGURATION SAVED.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = NeonMatrix
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun CyberSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        color = CyberPanel.copy(alpha = 0.94f),
        shape = CyberCardShape,
        border = BorderStroke(1.dp, CyberGridLine),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = NeonCyan
            )
            content()
        }
    }
}

@Composable
private fun CyberTagChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) NeonCyan.copy(alpha = 0.18f) else CyberPanelAlt,
        shape = CyberSmallShape,
        border = BorderStroke(1.dp, if (selected) NeonCyan else CyberGridLine),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = if (selected) NeonCyan else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}
