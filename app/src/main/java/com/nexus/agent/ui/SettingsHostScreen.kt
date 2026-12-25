package com.nexus.agent.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexus.agent.ui.theme.CyberGridBackground
import com.nexus.agent.ui.theme.GlassFill
import com.nexus.agent.ui.theme.GlassInkMuted
import com.nexus.agent.ui.theme.GlassPillShape
import com.nexus.agent.ui.theme.GlassStroke
import com.nexus.agent.ui.theme.NeonCyan
import com.nexus.agent.ui.theme.glassFinish

/**
 * Everything that used to sit on the home screen now lives behind the
 * "settings" link: Chat (messages, input, Jarvis HUD, quick actions),
 * Modules (permissions & tools) and Settings (config), switched with a
 * glass segmented pill at the top. Back returns to the minimal orb home.
 */
@Composable
fun SettingsHostScreen(
    viewModel: AgentViewModel,
    hasMicPermission: () -> Boolean,
    onRequestMicPermission: () -> Unit,
    onLaunchSystemVoicePopup: () -> Unit,
    onRequestAllRuntimePermissions: () -> Unit,
    onBackHome: () -> Unit
) {
    // Segment indices: 0 = chat, 1 = modules, 2 = settings (default).
    var segment by rememberSaveable { mutableIntStateOf(2) }

    BackHandler { onBackHome() }

    CyberGridBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "‹ home",
                    fontSize = 13.sp,
                    letterSpacing = 3.sp,
                    color = Color.White.copy(alpha = 0.78f),
                    modifier = Modifier
                        .clickable(onClick = onBackHome)
                        .padding(horizontal = 6.dp, vertical = 8.dp)
                )

                Surface(
                    shape = GlassPillShape,
                    color = Color.Transparent,
                    border = BorderStroke(0.8.dp, GlassStroke),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .weight(1f)
                        .glassFinish(shape = GlassPillShape, tint = GlassFill)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(5.dp)
                    ) {
                        listOf("chat", "modules", "settings").forEachIndexed { index, label ->
                            val selected = segment == index
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { segment = index }
                                    .background(
                                        if (selected) NeonCyan.copy(alpha = 0.92f) else Color.Transparent,
                                        GlassPillShape
                                    )
                                    .border(
                                        0.8.dp,
                                        if (selected) Color.White.copy(alpha = 0.50f) else Color.Transparent,
                                        GlassPillShape
                                    )
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) Color.White else GlassInkMuted
                                )
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (segment) {
                    0 -> ChatScreen(
                        viewModel = viewModel,
                        onRequestMicPermission = onRequestMicPermission,
                        hasMicPermission = hasMicPermission,
                        onLaunchSystemVoicePopup = onLaunchSystemVoicePopup,
                        onNavigateToSetup = { segment = 1 }
                    )
                    1 -> ToolsSetupScreen(
                        viewModel = viewModel,
                        onRequestAllRuntimePermissions = onRequestAllRuntimePermissions
                    )
                    else -> SettingsScreen(viewModel = viewModel)
                }
            }
        }
    }
}
