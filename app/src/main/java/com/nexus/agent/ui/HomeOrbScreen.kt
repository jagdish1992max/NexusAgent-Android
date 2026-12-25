package com.nexus.agent.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexus.agent.data.UiStrings
import com.nexus.agent.ui.theme.CyberCardShape
import com.nexus.agent.ui.theme.GlassFillStrong
import com.nexus.agent.ui.theme.NeonAmber
import com.nexus.agent.ui.theme.NeonCyan
import com.nexus.agent.ui.theme.NeonMagenta
import com.nexus.agent.ui.theme.NeonMatrix
import com.nexus.agent.ui.theme.glassFinish
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Minimal home screen: nothing but the animated dotted sphere, one small
 * status line under it, and a quiet "settings" text link at the top right.
 * Everything else (chat, modules, config) lives inside Settings. The only
 * exception is a pending action approval, which is shown here so the agent
 * never sits silently blocked waiting for a tap the user cannot see.
 */
@Composable
fun HomeOrbScreen(
    viewModel: AgentViewModel,
    hasMicPermission: () -> Boolean,
    onRequestMicPermission: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val isListening by viewModel.isListening.collectAsState()
    val isRunning by viewModel.isRunning.collectAsState()
    val liveStatus by viewModel.liveStatus.collectAsState()
    val partialVoice by viewModel.partialVoiceText.collectAsState()
    val voiceError by viewModel.voiceError.collectAsState()
    val ttsStatus by viewModel.ttsStatus.collectAsState()
    val jarvisLoopActive by viewModel.jarvisLoopActive.collectAsState()
    val wakeWordListening by viewModel.wakeWordListening.collectAsState()
    val pendingApproval by viewModel.pendingActionApproval.collectAsState()
    val accessibilityOk by viewModel.accessibilityConnected.collectAsState()
    val config by viewModel.config.collectAsState()
    val t = UiStrings.translator(config.uiLanguage, config.voiceLanguage)
    val wakePhraseLabel = config.customWakeWordModelPath.takeIf { it.isNotBlank() }
        ?.substringAfterLast('/')?.substringBeforeLast('.')
        ?.replace('_', ' ')
        ?.uppercase()
        ?.takeIf { it.isNotBlank() }
        ?: "JARVIS"

    val isSpeaking = !ttsStatus.isNullOrBlank()
    val dotColor = when {
        isListening -> NeonMagenta
        wakeWordListening -> NeonCyan
        isRunning -> NeonAmber
        isSpeaking -> NeonMatrix
        jarvisLoopActive -> NeonCyan
        else -> Color(0xFFF2F6FF)
    }
    val active = isListening || isRunning || isSpeaking || wakeWordListening
    val hasError = !voiceError.isNullOrBlank() && !isListening && !wakeWordListening && !isRunning

    val statusText = when {
        wakeWordListening -> "wake word ready — say ‘$wakePhraseLabel’"
        isListening && partialVoice.isNotBlank() -> "\"$partialVoice\""
        isListening -> t("Listening…").lowercase(Locale.US)
        isSpeaking -> ttsStatus.orEmpty()
        isRunning -> liveStatus.ifBlank { "working…" }
        hasError -> voiceError.orEmpty()
        jarvisLoopActive -> "voice loop on — ready"
        accessibilityOk -> "tap the sphere to talk to jarvis"
        else -> "accessibility off — enable in settings"
    }

    fun onSphereTap() {
        when {
            isRunning -> viewModel.stopCurrentTask()
            isSpeaking -> viewModel.stopSpeaking()
            hasMicPermission() -> viewModel.toggleVoiceInput()
            else -> onRequestMicPermission()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "settings",
                    fontSize = 13.sp,
                    letterSpacing = 4.sp,
                    color = Color.White.copy(alpha = 0.78f),
                    modifier = Modifier
                        .clickable(onClick = onOpenSettings)
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                DotSphere(
                    dotColor = dotColor,
                    active = active,
                    modifier = Modifier
                        .size(300.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSphereTap() }
                        )
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = statusText,
                fontSize = 13.sp,
                letterSpacing = 3.sp,
                color = if (hasError) NeonMagenta else Color.White.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.weight(1.35f))
        }

        pendingApproval?.let { approval ->
            Surface(
                color = Color.Transparent,
                shape = CyberCardShape,
                border = BorderStroke(1.5.dp, NeonAmber),
                shadowElevation = 16.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .fillMaxWidth()
                    .glassFinish(shape = CyberCardShape, tint = GlassFillStrong)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = t("CONFIRM BEFORE CONTINUING"),
                        fontWeight = FontWeight.Bold,
                        color = NeonAmber
                    )
                    Text(approval.title, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(
                        approval.detail,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { viewModel.resolveActionApproval(true) },
                            modifier = Modifier.weight(1f)
                        ) { Text(t("APPROVE")) }
                        Button(
                            onClick = { viewModel.resolveActionApproval(false) },
                            modifier = Modifier.weight(1f)
                        ) { Text(t("REJECT")) }
                    }
                }
            }
        }
    }
}

/**
 * A sphere made of ~420 dots (Fibonacci distribution) rotating slowly.
 * Front dots are larger and brighter, back dots smaller and fainter, so the
 * ball reads as a real 3D globe of light. While Jarvis is active the spin
 * speeds up and the sphere gently pulses.
 */
@Composable
private fun DotSphere(
    dotColor: Color,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "dot_sphere")
    val rotationPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (active) 5000 else 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sphere_rotation"
    )

    val points = remember {
        val n = 420
        val goldenAngle = PI * (3.0 - sqrt(5.0))
        List(n) { i ->
            val y = 1.0 - (i.toFloat() / (n - 1)) * 2.0
            val radius = sqrt(1.0 - y * y)
            val theta = goldenAngle * i
            Triple(
                (cos(theta) * radius).toFloat(),
                y.toFloat(),
                (sin(theta) * radius).toFloat()
            )
        }
    }

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val phase = rotationPhase.toDouble()
        val rotY = phase * 2.0 * PI + 0.6
        val tiltX = 0.42 + 0.10 * sin(rotY * 0.5)
        val pulse = if (active) {
            1.0 + 0.045 * sin(phase * 2.0 * PI * 6.0)
        } else {
            1.0 + 0.015 * sin(phase * 2.0 * PI * 2.0)
        }
        val rSphere = (size.minDimension * 0.38f * pulse).toFloat()
        val cosY = cos(rotY).toFloat()
        val sinY = sin(rotY).toFloat()
        val cosX = cos(tiltX).toFloat()
        val sinX = sin(tiltX).toFloat()

        // Soft glow behind the sphere.
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    dotColor.copy(alpha = if (active) 0.20f else 0.11f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = rSphere * 1.35f
            ),
            radius = rSphere * 1.35f,
            center = Offset(cx, cy)
        )

        val projected = points.map { (x, y, z) ->
            val x1 = x * cosY + z * sinY
            val z1 = -x * sinY + z * cosY
            val y2 = y * cosX - z1 * sinX
            val z2 = y * sinX + z1 * cosX
            Triple(x1, y2, (z2 + 1f) / 2f)
        }.sortedBy { it.third }

        projected.forEach { (x, y, depth) ->
            val dotRadius = size.minDimension * (0.0038f + 0.0072f * depth)
            drawCircle(
                color = dotColor.copy(alpha = 0.16f + 0.82f * depth),
                radius = dotRadius,
                center = Offset(cx + x * rSphere, cy + y * rSphere)
            )
        }
    }
}
