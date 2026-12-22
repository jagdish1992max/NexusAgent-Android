package com.nexus.agent

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.nexus.agent.agent.AgentRuntime
import com.nexus.agent.data.UiStrings
import com.nexus.agent.ui.theme.CyberCardShape
import com.nexus.agent.ui.theme.CyberPanel
import com.nexus.agent.ui.theme.CyberSmallShape
import com.nexus.agent.ui.theme.NeonCyan
import com.nexus.agent.ui.theme.NeonMagenta
import com.nexus.agent.ui.theme.NexusAgentTheme

class JarvisVoiceActivity : ComponentActivity() {

    private lateinit var runtime: AgentRuntime

    private val micPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            beginListening()
        } else {
            finish()
        }
    }

    private val systemSpeechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val text = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            .orEmpty()
            .trim()
        if (text.isNotEmpty()) {
            runtime.submitTask(text)
        }
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runtime = AgentRuntime.get(this)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            == PackageManager.PERMISSION_GRANTED
        ) {
            beginListening()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }

        setContent {
            NexusAgentTheme {
                val isListening by runtime.isListening.collectAsState()
                val partialText by runtime.partialVoiceText.collectAsState()
                val voiceError by runtime.voiceError.collectAsState()
                val config by runtime.config.collectAsState()
                val t = UiStrings.translator(config.uiLanguage, config.voiceLanguage)

                val pulse = rememberInfiniteTransition(label = "jarvis_pulse")
                val scale by pulse.animateFloat(
                    initialValue = 0.95f,
                    targetValue = 1.15f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(650),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "orb_scale"
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            runtime.voiceManager.stopListening()
                            finish()
                        },
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Surface(
                        color = CyberPanel,
                        shape = CyberCardShape,
                        border = BorderStroke(1.dp, NeonCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { /* consume click */ }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "// JARVIS_RX_TERMINAL",
                                    fontFamily = FontFamily.Monospace,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonCyan
                                )
                                IconButton(onClick = {
                                    runtime.voiceManager.stopListening()
                                    finish()
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = t("Close"))
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .scale(if (isListening) scale else 1f)
                                    .clip(CircleShape)
                                    .background(if (isListening) NeonCyan.copy(alpha = 0.22f) else NeonMagenta.copy(alpha = 0.16f))
                                    .clickable { beginListening() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = t("Mic"),
                                    tint = if (isListening) NeonCyan else NeonMagenta,
                                    modifier = Modifier.size(36.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = when {
                                    partialText.isNotBlank() -> "> \"$partialText\""
                                    isListening -> t("> LISTENING // BOLIYE BOSS")
                                    !voiceError.isNullOrBlank() -> "! ${voiceError.orEmpty()}"
                                    else -> t("> TAP MIC TO SPEAK")
                                },
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (!voiceError.isNullOrBlank() && !isListening) NeonMagenta else Color.White
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedButton(shape = CyberSmallShape, onClick = { launchSystemVoiceDialog() }) {
                                Text(t("SYSTEM VOICE POPUP"), fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun beginListening() {
        runtime.startJarvisMode(continuousLoop = true, onCommandCaptured = { finish() })
    }

    private fun launchSystemVoiceDialog() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, runtime.config.value.voiceLanguage)
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                UiStrings.translator(
                    runtime.config.value.uiLanguage,
                    runtime.config.value.voiceLanguage
                )("Jarvis listening...")
            )
        }
        try {
            systemSpeechLauncher.launch(intent)
        } catch (_: Exception) {
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (!runtime.jarvisLoopActive.value) runtime.voiceManager.stopListening()
    }
}
