package com.nexus.agent.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexus.agent.data.UiStrings
import com.nexus.agent.ui.theme.CyberCardShape
import com.nexus.agent.ui.theme.CyberGridBackground
import com.nexus.agent.ui.theme.CyberGridLine
import com.nexus.agent.ui.theme.CyberPanel
import com.nexus.agent.ui.theme.CyberSmallShape
import com.nexus.agent.ui.theme.NeonCyan
import com.nexus.agent.ui.theme.NeonMagenta
import com.nexus.agent.ui.theme.NeonMatrix

@Composable
fun ToolsSetupScreen(
    viewModel: AgentViewModel,
    onRequestAllRuntimePermissions: () -> Unit
) {
    val context = LocalContext.current
    val accessibilityOk by viewModel.accessibilityConnected.collectAsState()
    val memories by viewModel.memories.collectAsState()
    val orbActive by viewModel.orbActive.collectAsState()
    val config by viewModel.config.collectAsState()
    val t = UiStrings.translator(config.uiLanguage, config.voiceLanguage)
    val overlayOk = Settings.canDrawOverlays(context)
    val groupedTools = viewModel.toolSpecs.groupBy { it.category }
    var showAccessibilityDisclosure by remember { mutableStateOf(false) }

    CyberGridBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "// SYSTEM_PERMISSIONS & MODULES",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonCyan
                )
            }

            item {
                Surface(
                    color = CyberPanel.copy(alpha = 0.94f),
                    shape = CyberCardShape,
                    border = BorderStroke(1.dp, if (accessibilityOk) NeonMatrix else NeonMagenta),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            "[01] ACCESSIBILITY_SERVICE",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonCyan
                        )
                        Text(
                            t("When enabled, NexusAgent can inspect the visible screen and use taps, typing, scrolling, and navigation for tasks you request. Screen text or screenshots may be sent to the AI provider selected in Settings. Disable this service at any time in Android Settings."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            t(if (accessibilityOk) "STATUS: CONNECTED & READY"
                            else "STATUS: OFFLINE — Enable 'NexusAgent' in Accessibility"),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = if (accessibilityOk) NeonMatrix else NeonMagenta
                        )
                        if (!accessibilityOk) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Android 13+ tip: If 'Restricted setting' appears, tap App Info → ⋮ (top-right) → Allow restricted settings, then enable Accessibility.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                shape = CyberSmallShape,
                                onClick = { showAccessibilityDisclosure = true }
                            ) {
                                Text(t("Accessibility"), fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                            }
                            OutlinedButton(
                                shape = CyberSmallShape,
                                onClick = {
                                    context.startActivity(
                                        Intent(
                                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                            Uri.parse("package:${context.packageName}")
                                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            ) {
                                Text(t("Open App Info"), fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    color = CyberPanel.copy(alpha = 0.94f),
                    shape = CyberCardShape,
                    border = BorderStroke(1.dp, CyberGridLine),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            "[04] BACKGROUND_LISTENING",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonCyan
                        )
                        Text(
                            t("Continuous listening stays active only after you start Jarvis and while its foreground notification is present. Some phone makers apply extra battery limits; if listening stops after screen-off, check NexusAgent's app battery/background settings in Android Settings. Menu names differ by device."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Surface(
                    color = CyberPanel.copy(alpha = 0.94f),
                    shape = CyberCardShape,
                    border = BorderStroke(1.dp, if (overlayOk) NeonCyan else CyberGridLine),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            "[02] FLOATING_JARVIS_ORB & ASSIST",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonCyan
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            t(if (overlayOk) "STATUS: ALLOWED — Tap Orb anywhere on phone to talk"
                            else "STATUS: DISABLED — Grant overlay permission"),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = if (overlayOk) NeonMatrix else NeonMagenta
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (overlayOk) {
                                Button(
                                    shape = CyberSmallShape,
                                    onClick = { viewModel.setOrbEnabled(!orbActive) }
                                ) {
                                    Text(
                                        t(if (orbActive) "Hide Floating Orb" else "Show Floating Orb"),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp
                                    )
                                }
                            } else {
                                OutlinedButton(
                                    shape = CyberSmallShape,
                                    onClick = {
                                        context.startActivity(
                                            Intent(
                                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                                Uri.parse("package:${context.packageName}")
                                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                ) {
                                    Text(t("Grant Overlay"), fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                                }
                            }
                            OutlinedButton(
                                shape = CyberSmallShape,
                                onClick = {
                                    context.startActivity(
                                        Intent(Settings.ACTION_VOICE_INPUT_SETTINGS)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            ) {
                                Text(t("Default Assistant"), fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    color = CyberPanel.copy(alpha = 0.94f),
                    shape = CyberCardShape,
                    border = BorderStroke(1.dp, CyberGridLine),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            "[03] RUNTIME_PERMISSIONS (MIC / CONTACTS / CALL)",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonCyan
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            shape = CyberSmallShape,
                            onClick = onRequestAllRuntimePermissions
                        ) {
                            Text(t("Grant Runtime Permissions"), fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "// AGENT_MEMORY (${memories.size})",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonMatrix
                    )
                    if (memories.isNotEmpty()) {
                        OutlinedButton(shape = CyberSmallShape, onClick = { viewModel.clearMemories() }) {
                            Text(t("PURGE"), fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                        }
                    }
                }
            }

            if (memories.isEmpty()) {
                item {
                    Text(
                        t("> No stored memory entries."),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(memories.entries.toList(), key = { it.key }) { (k, v) ->
                    Surface(
                        color = CyberPanel.copy(alpha = 0.94f),
                        shape = CyberSmallShape,
                        border = BorderStroke(1.dp, CyberGridLine),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(k, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = NeonCyan)
                                Text(v, style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { viewModel.deleteMemory(k) }) {
                                Icon(Icons.Default.Delete, contentDescription = t("Delete Memory"), tint = NeonMagenta)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "// TOOL_CATALOG (${viewModel.toolSpecs.size})",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonCyan
                )
            }

            groupedTools.forEach { (category, tools) ->
                item {
                    Surface(
                        color = CyberPanel.copy(alpha = 0.94f),
                        shape = CyberCardShape,
                        border = BorderStroke(1.dp, CyberGridLine),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                "[${category.uppercase()}]",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonMatrix
                            )
                            tools.forEach { tool ->
                                Text(
                                    "> ${tool.name}: ${tool.description}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAccessibilityDisclosure) {
        AlertDialog(
            onDismissRequest = { showAccessibilityDisclosure = false },
            title = { Text(t("Accessibility access")) },
            text = {
                Text(
                    t("NexusAgent can read visible screen content and use UI controls to carry out tasks you request. Content used by the AI may be sent to the provider you configured. Android provides the service toggle; NexusAgent cannot enable it on your behalf. Continue to Android Accessibility settings?")
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showAccessibilityDisclosure = false
                    context.startActivity(
                        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }) { Text(t("Continue")) }
            },
            dismissButton = {
                TextButton(onClick = { showAccessibilityDisclosure = false }) { Text(t("Cancel")) }
            }
        )
    }
}
