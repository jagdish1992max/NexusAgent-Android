package com.nexus.agent.ui

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexus.agent.agent.AgentStepTrace
import com.nexus.agent.data.UiStrings
import com.nexus.agent.ui.theme.CyberCardShape
import com.nexus.agent.ui.theme.CyberGridBackground
import com.nexus.agent.ui.theme.GlassFill
import com.nexus.agent.ui.theme.GlassFillSoft
import com.nexus.agent.ui.theme.GlassFillStrong
import com.nexus.agent.ui.theme.GlassPillShape
import com.nexus.agent.ui.theme.GlassStroke
import com.nexus.agent.ui.theme.glassFinish
import com.nexus.agent.ui.theme.CyberSmallShape
import com.nexus.agent.ui.theme.NeonAmber
import com.nexus.agent.ui.theme.NeonCyan
import com.nexus.agent.ui.theme.NeonMagenta
import com.nexus.agent.ui.theme.NeonMatrix
import kotlin.math.sin

@Composable
fun ChatScreen(
    viewModel: AgentViewModel,
    onRequestMicPermission: () -> Unit,
    hasMicPermission: () -> Boolean,
    onLaunchSystemVoicePopup: () -> Unit,
    onNavigateToSetup: () -> Unit
) {
    val context = LocalContext.current
    val messages by viewModel.messages.collectAsState()
    val isRunning by viewModel.isRunning.collectAsState()
    val liveStatus by viewModel.liveStatus.collectAsState()
    val liveSteps by viewModel.liveSteps.collectAsState()
    val isListening by viewModel.isListening.collectAsState()
    val partialVoice by viewModel.partialVoiceText.collectAsState()
    val voiceError by viewModel.voiceError.collectAsState()
    val ttsStatus by viewModel.ttsStatus.collectAsState()
    val jarvisLoopActive by viewModel.jarvisLoopActive.collectAsState()
    val wakeWordListening by viewModel.wakeWordListening.collectAsState()
    val pendingApproval by viewModel.pendingActionApproval.collectAsState()
    val orbActive by viewModel.orbActive.collectAsState()
    val accessibilityOk by viewModel.accessibilityConnected.collectAsState()
    val config by viewModel.config.collectAsState()
    val t = UiStrings.translator(config.uiLanguage, config.voiceLanguage)
    val wakePhraseLabel = config.customWakeWordModelPath.takeIf { it.isNotBlank() }
        ?.substringAfterLast('/')?.substringBeforeLast('.')
        ?.replace('_', ' ')
        ?.uppercase()
        ?.takeIf { it.isNotBlank() }
        ?: "JARVIS"

    var inputText by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, liveSteps.size, pendingApproval?.id) {
        if (pendingApproval != null) {
            listState.animateScrollToItem(1)
        } else {
            val total = messages.size + if (isRunning) 1 else 0
            if (total > 0) listState.animateScrollToItem(total - 1)
        }
    }

    CyberGridBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Cyberpunk Telemetry HUD Bar
            Surface(
                color = Color.Transparent,
                border = BorderStroke(0.8.dp, GlassStroke),
                shadowElevation = 10.dp,
                modifier = Modifier.glassFinish(
                    shape = androidx.compose.ui.graphics.RectangleShape,
                    tint = GlassFillStrong
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Nexus Agent",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonCyan
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (accessibilityOk) NeonMatrix else NeonMagenta)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${if (accessibilityOk) "Ready" else "Accessibility off"} • ${config.aiMode.name} • ${config.geminiVoiceName.uppercase()}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(onClick = {
                        if (Settings.canDrawOverlays(context)) {
                            viewModel.setOrbEnabled(!orbActive)
                        } else {
                            onNavigateToSetup()
                        }
                    }) {
                        Icon(
                            Icons.Default.BubbleChart,
                            contentDescription = t("Floating Jarvis Orb"),
                            tint = if (orbActive) NeonMatrix else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(onClick = { viewModel.clearChat() }, enabled = !isRunning) {
                        Icon(
                            Icons.Default.DeleteSweep,
                            contentDescription = t("Clear Terminal"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Main Voice-First Jarvis HUD + Terminal Chat Log
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Voice-First Jarvis Core Hero Card (always top, compact when chat grows)
                item(key = "jarvis_hero_hud") {
                    JarvisCoreHudPanel(
                        isListening = isListening,
                        wakeWordListening = wakeWordListening,
                        isRunning = isRunning,
                        isSpeaking = !ttsStatus.isNullOrBlank(),
                        jarvisLoopActive = jarvisLoopActive,
                        compact = messages.size > 2,
                        tr = t,
                        telemetryText = when {
                            wakeWordListening -> "Wake word ready — say ‘$wakePhraseLabel’"
                            isListening && partialVoice.isNotBlank() -> "\"$partialVoice\""
                            isListening -> t("Listening…")
                            !ttsStatus.isNullOrBlank() -> ttsStatus.orEmpty()
                            isRunning -> liveStatus.ifBlank { "Working…" }
                            !voiceError.isNullOrBlank() -> voiceError.orEmpty()
                            jarvisLoopActive -> "Voice loop on — ready"
                            else -> "Tap the orb to talk to Jarvis"
                        },
                        hasError = !voiceError.isNullOrBlank() && !isListening && !wakeWordListening && !isRunning,
                        onCoreTap = {
                            if (isRunning) {
                                viewModel.stopCurrentTask()
                            } else if (!ttsStatus.isNullOrBlank()) {
                                viewModel.stopSpeaking()
                            } else if (hasMicPermission()) {
                                viewModel.toggleVoiceInput()
                            } else {
                                onRequestMicPermission()
                            }
                        },
                        onToggleLoop = {
                            if (hasMicPermission()) {
                                viewModel.setJarvisLoopEnabled(!jarvisLoopActive)
                            } else {
                                onRequestMicPermission()
                            }
                        },
                        onVoicePopup = onLaunchSystemVoicePopup
                    )
                }

                // 2x2 Quick Action Cyber Tiles when chat is empty
                if (messages.isEmpty() && !isRunning) {
                    item(key = "quick_action_grid") {
                        QuickActionCyberGrid(
                            tr = t,
                            onRunPrompt = { prompt ->
                                if (!isRunning) viewModel.submitTask(prompt)
                            }
                        )
                    }
                }

                pendingApproval?.let { approval ->
                    item(key = "action_approval_${approval.id}") {
                        Surface(
                            color = Color.Transparent,
                            shape = CyberCardShape,
                            border = BorderStroke(2.dp, NeonAmber),
                            shadowElevation = 12.dp,
                            modifier = Modifier.fillMaxWidth()
                                .glassFinish(shape = CyberCardShape, tint = GlassFillStrong)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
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

                items(messages, key = { it.id }) { item ->
                    TerminalChatBubble(item)
                }

                if (isRunning) {
                    item(key = "live_runner") {
                        TerminalExecutionCard(status = liveStatus, steps = liveSteps)
                    }
                }
            }

            // Compact quick actions strip once conversation starts
            if (messages.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "READ SCREEN" to "Screen padho aur batao kya khula hai",
                        "BATTERY/TIME" to "Battery aur time check karo",
                        "YT MUSIC" to "YouTube par lofi music chalao",
                        "TORCH ON" to "Flashlight on karo"
                    ).forEach { (label, prompt) ->
                        Surface(
                            color = Color.Transparent,
                            shape = GlassPillShape,
                            border = BorderStroke(0.8.dp, GlassStroke),
                            shadowElevation = 6.dp,
                            modifier = Modifier.clickable {
                                if (!isRunning) viewModel.submitTask(prompt)
                            }.glassFinish(shape = GlassPillShape, tint = GlassFill)
                        ) {
                            Text(
                                text = t(label),
                                fontSize = 10.sp,
                                color = NeonCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Cyberpunk Terminal Command Bar
            Surface(
                color = Color.Transparent,
                border = BorderStroke(0.8.dp, GlassStroke),
                shadowElevation = 10.dp,
                modifier = Modifier.glassFinish(
                    shape = androidx.compose.ui.graphics.RectangleShape,
                    tint = GlassFillStrong
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (hasMicPermission()) {
                                viewModel.toggleVoiceInput()
                            } else {
                                onRequestMicPermission()
                            }
                        },
                        enabled = !isRunning
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = t("Voice Command"),
                            tint = if (isListening || jarvisLoopActive) NeonMagenta else NeonCyan
                        )
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier.weight(1f),
                        shape = CyberSmallShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = GlassStroke,
                            focusedContainerColor = GlassFillStrong,
                            unfocusedContainerColor = GlassFillStrong
                        ),
                        placeholder = {
                            Text(
                                t("Enter command or speak..."),
                                fontSize = 12.sp
                            )
                        },
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        color = Color.Transparent,
                        shape = GlassPillShape,
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .size(46.dp)
                            .glassFinish(shape = GlassPillShape, tint = if (isRunning) NeonMagenta else NeonCyan)
                            .clickable {
                                if (isRunning) {
                                    viewModel.stopCurrentTask()
                                } else {
                                    val text = inputText.trim()
                                    if (text.isNotEmpty()) {
                                        inputText = ""
                                        viewModel.submitTask(text)
                                    }
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isRunning) Icons.Default.Stop else Icons.AutoMirrored.Filled.Send,
                                contentDescription = if (isRunning) t("Abort") else t("Execute"),
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JarvisCoreHudPanel(
    isListening: Boolean,
    wakeWordListening: Boolean,
    isRunning: Boolean,
    isSpeaking: Boolean,
    jarvisLoopActive: Boolean,
    compact: Boolean,
    tr: (String) -> String,
    telemetryText: String,
    hasError: Boolean,
    onCoreTap: () -> Unit,
    onToggleLoop: () -> Unit,
    onVoicePopup: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "cyber_orb")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(if (isListening || isRunning) 2800 else 9000, easing = LinearEasing)),
        label = "ring_rot"
    )
    val wavePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "wave"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "core_pulse"
    )

    val coreColor = when {
        isListening -> NeonMagenta
        wakeWordListening -> NeonCyan
        isRunning -> NeonAmber
        isSpeaking -> NeonMatrix
        jarvisLoopActive -> NeonCyan
        else -> NeonCyan
    }

    val orbSize = if (compact) 84.dp else 138.dp

    Surface(
        color = Color.Transparent,
        shape = CyberCardShape,
        border = BorderStroke(1.dp, coreColor.copy(alpha = 0.55f)),
        shadowElevation = 14.dp,
        modifier = Modifier.fillMaxWidth()
            .glassFinish(shape = CyberCardShape, tint = GlassFill)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = if (compact) 10.dp else 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Jarvis",
                    fontSize = 10.sp,
                    color = coreColor
                )
                Text(
                    text = when {
                        isListening -> tr("Listening")
                        isSpeaking -> tr("Speaking")
                        isRunning -> tr("Working")
                        else -> tr("Ready")
                    },
                    fontSize = 10.sp,
                    color = NeonMatrix
                )
            }

            Spacer(modifier = Modifier.height(if (compact) 6.dp else 10.dp))

            // Animated Cyberpunk Reactor Orb
            Box(
                modifier = Modifier
                    .size(orbSize)
                    .clickable(onClick = onCoreTap),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val r = size.minDimension / 2f
                    val c = Offset(size.width / 2f, size.height / 2f)

                    // Outer segmented HUD ring
                    for (seg in 0 until 4) {
                        drawArc(
                            color = coreColor.copy(alpha = 0.75f),
                            startAngle = rotation + seg * 90f,
                            sweepAngle = 58f,
                            useCenter = false,
                            topLeft = Offset(c.x - r * 0.94f, c.y - r * 0.94f),
                            size = Size(r * 1.88f, r * 1.88f),
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Butt)
                        )
                    }

                    // Counter-rotating inner telemetry ring
                    for (seg in 0 until 6) {
                        drawArc(
                            color = NeonMatrix.copy(alpha = 0.45f),
                            startAngle = -rotation * 1.4f + seg * 60f,
                            sweepAngle = 32f,
                            useCenter = false,
                            topLeft = Offset(c.x - r * 0.74f, c.y - r * 0.74f),
                            size = Size(r * 1.48f, r * 1.48f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }

                    // Inner glow disc
                    val innerR = r * 0.56f * (if (isListening || isSpeaking || isRunning) pulse else 1f)
                    drawCircle(
                        color = coreColor.copy(alpha = 0.16f),
                        radius = innerR,
                        center = c
                    )
                    drawCircle(
                        color = coreColor,
                        radius = innerR,
                        center = c,
                        style = Stroke(width = 2.dp.toPx())
                    )

                    // Audio-reactive bars when active
                    if (isListening || isSpeaking || isRunning) {
                        val bars = 7
                        val spacing = (innerR * 1.15f) / bars
                        val startX = c.x - ((bars - 1) * spacing) / 2f
                        for (i in 0 until bars) {
                            val amp = (0.35f + 0.65f * kotlin.math.abs(sin(wavePhase + i * 0.9f)))
                            val halfH = innerR * 0.45f * amp
                            val bx = startX + i * spacing
                            drawLine(
                                color = coreColor,
                                start = Offset(bx, c.y - halfH),
                                end = Offset(bx, c.y + halfH),
                                strokeWidth = 2.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                if (!isListening && !isSpeaking && !isRunning) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = tr("Engage Jarvis"),
                        tint = coreColor,
                        modifier = Modifier.size(if (compact) 26.dp else 34.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (compact) 6.dp else 10.dp))

            Text(
                text = telemetryText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (hasError) NeonMagenta else coreColor,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Cyber Control Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CyberPillButton(
                    label = if (jarvisLoopActive) tr("LOOP: ON") else tr("LOOP: OFF"),
                    accent = if (jarvisLoopActive) NeonMatrix else NeonCyan,
                    filled = jarvisLoopActive,
                    icon = Icons.Default.GraphicEq,
                    onClick = onToggleLoop
                )
                CyberPillButton(
                    label = tr("SYS VOICE"),
                    accent = NeonCyan,
                    filled = false,
                    icon = Icons.Default.Mic,
                    onClick = onVoicePopup
                )
                if (isRunning || isListening || isSpeaking) {
                    CyberPillButton(
                        label = tr("ABORT"),
                        accent = NeonMagenta,
                        filled = true,
                        icon = Icons.Default.Stop,
                        onClick = onCoreTap
                    )
                }
            }
        }
    }
}

@Composable
private fun CyberPillButton(
    label: String,
    accent: Color,
    filled: Boolean,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        color = Color.Transparent,
        shape = GlassPillShape,
        border = BorderStroke(0.8.dp, accent),
        shadowElevation = 6.dp,
        modifier = Modifier.clickable(onClick = onClick)
            .glassFinish(shape = GlassPillShape, tint = if (filled) accent.copy(alpha = 0.38f) else GlassFillSoft)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}

@Composable
private fun QuickActionCyberGrid(
    tr: (String) -> String,
    onRunPrompt: (String) -> Unit
) {
    val tiles = listOf(
        Triple(tr("READ SCREEN"), Icons.Default.Visibility, "Screen padho aur batao kya khula hai"),
        Triple(tr("SYS / BATTERY"), Icons.Default.BatteryChargingFull, "Battery aur time check karo"),
        Triple(tr("YOUTUBE PLAY"), Icons.Default.PlayArrow, "YouTube par lofi music chalao"),
        Triple(tr("TORCH ON"), Icons.Default.FlashlightOn, "Flashlight on karo")
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = tr("Quick actions"),
            fontSize = 11.sp,
            color = NeonMatrix
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickTile(tiles[0], Modifier.weight(1f), onRunPrompt)
            QuickTile(tiles[1], Modifier.weight(1f), onRunPrompt)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickTile(tiles[2], Modifier.weight(1f), onRunPrompt)
            QuickTile(tiles[3], Modifier.weight(1f), onRunPrompt)
        }
    }
}

@Composable
private fun QuickTile(
    spec: Triple<String, ImageVector, String>,
    modifier: Modifier,
    onRunPrompt: (String) -> Unit
) {
    Surface(
        color = Color.Transparent,
        shape = CyberCardShape,
        border = BorderStroke(0.8.dp, GlassStroke),
        shadowElevation = 10.dp,
        modifier = modifier.clickable { onRunPrompt(spec.third) }
            .glassFinish(shape = CyberCardShape, tint = GlassFill)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(spec.second, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = spec.first,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun TerminalChatBubble(item: ChatMessageItem) {
    var expanded by remember { mutableStateOf(false) }
    val borderColor = when {
        item.isUser -> NeonCyan
        item.isError -> NeonMagenta
        else -> NeonMatrix
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (item.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = Color.Transparent,
            shape = CyberCardShape,
            border = BorderStroke(0.8.dp, if (item.isUser) Color.White.copy(alpha = 0.45f) else GlassStroke),
            shadowElevation = 10.dp,
            modifier = Modifier.widthIn(max = 335.dp)
                .glassFinish(shape = CyberCardShape, tint = if (item.isUser) NeonCyan else GlassFill)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = if (item.isUser) "You" else "Nexus Agent",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (item.isUser) Color.White else borderColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.text,
                    style = MaterialTheme.typography.bodyMedium
                )
                if (!item.isUser && (item.steps.isNotEmpty() || item.providerUsed.isNotBlank())) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.8.dp, GlassStroke, CyberSmallShape)
                            .clickable { expanded = !expanded }
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${item.steps.size} steps • ${item.providerUsed.ifBlank { "Agent" }}",
                            fontSize = 10.sp,
                            color = NeonCyan
                        )
                        if (item.steps.isNotEmpty()) {
                            Icon(
                                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Toggle Steps",
                                tint = NeonCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    AnimatedVisibility(visible = expanded) {
                        Column(
                            modifier = Modifier.padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item.steps.forEach { StepRow(it) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TerminalExecutionCard(status: String, steps: List<AgentStepTrace>) {
    Surface(
        color = Color.Transparent,
        shape = CyberCardShape,
        border = BorderStroke(1.dp, NeonAmber),
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth()
            .glassFinish(shape = CyberCardShape, tint = GlassFillStrong)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    modifier = Modifier.size(15.dp),
                    strokeWidth = 2.dp,
                    color = NeonAmber
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${status.ifBlank { "Working…" }}",
                    fontSize = 11.sp,
                    color = NeonAmber,
                    fontWeight = FontWeight.Bold
                )
            }
            if (steps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                steps.takeLast(4).forEach { StepRow(it) }
            }
        }
    }
}

@Composable
private fun StepRow(step: AgentStepTrace) {
    Surface(
        color = Color.Transparent,
        shape = CyberSmallShape,
        border = BorderStroke(0.8.dp, GlassStroke),
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
            .glassFinish(shape = CyberSmallShape, tint = GlassFill)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = "Step ${step.stepNumber} · ${step.action}",
                fontSize = 10.sp,
                color = NeonCyan,
                fontWeight = FontWeight.Bold
            )
            if (step.thought.isNotBlank()) {
                Text(
                    text = "Thought: ${step.thought}",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "Result: ${step.observation}",
                fontSize = 10.sp,
                color = NeonMatrix
            )
        }
    }
}
