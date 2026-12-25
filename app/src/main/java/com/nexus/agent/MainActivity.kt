package com.nexus.agent

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nexus.agent.agent.AgentRuntime
import com.nexus.agent.data.UiStrings
import com.nexus.agent.ui.AgentViewModel
import com.nexus.agent.ui.ChatScreen
import com.nexus.agent.ui.SettingsScreen
import com.nexus.agent.ui.ToolsSetupScreen
import com.nexus.agent.ui.theme.GlassBase
import com.nexus.agent.ui.theme.GlassFill
import com.nexus.agent.ui.theme.GlassInkMuted
import com.nexus.agent.ui.theme.GlassPillShape
import com.nexus.agent.ui.theme.GlassStroke
import com.nexus.agent.ui.theme.NeonCyan
import com.nexus.agent.ui.theme.NexusAgentTheme
import com.nexus.agent.ui.theme.glassFinish

class MainActivity : ComponentActivity() {

    private var assistTriggerToken by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent?.action == Intent.ACTION_ASSIST) {
            assistTriggerToken++
        }
        setContent {
            NexusAgentTheme {
                NexusAgentRoot(assistTriggerToken = assistTriggerToken)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == Intent.ACTION_ASSIST) {
            assistTriggerToken++
        }
    }
}

@Composable
private fun NexusAgentRoot(
    assistTriggerToken: Int,
    viewModel: AgentViewModel = viewModel()
) {
    val context = LocalContext.current
    val config by viewModel.config.collectAsState()
    val t = UiStrings.translator(config.uiLanguage, config.voiceLanguage)
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var pendingAssistMic by rememberSaveable { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.toggleVoiceInput()
        }
        pendingAssistMic = false
    }

    val systemSpeechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val text = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            .orEmpty()
            .trim()
        if (text.isNotEmpty()) {
            viewModel.submitTask(text)
        }
    }

    fun launchSystemVoiceDialog() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, viewModel.config.value.voiceLanguage)
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                UiStrings.translator(
                    viewModel.config.value.uiLanguage,
                    viewModel.config.value.voiceLanguage
                )("Jarvis listening...")
            )
        }
        try {
            systemSpeechLauncher.launch(intent)
        } catch (_: Exception) {
        }
    }

    DisposableEffect(Unit) {
        val runtime = AgentRuntime.get(context)
        runtime.registerVoiceDialogFallback { launchSystemVoiceDialog() }
        onDispose {
            runtime.registerVoiceDialogFallback(null)
        }
    }

    LaunchedEffect(assistTriggerToken) {
        if (assistTriggerToken > 0) {
            selectedTab = 0
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                viewModel.setJarvisLoopEnabled(true)
            } else {
                pendingAssistMic = true
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    val allPermissionsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    val runtimePermissions = buildList {
        add(Manifest.permission.RECORD_AUDIO)
        add(Manifest.permission.READ_CONTACTS)
        add(Manifest.permission.CALL_PHONE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.POST_NOTIFICATIONS)
        }
    }.toTypedArray()

    Scaffold(
        containerColor = GlassBase,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Surface(
                    shape = GlassPillShape,
                    color = Color.Transparent,
                    border = BorderStroke(0.8.dp, GlassStroke),
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassFinish(GlassPillShape, GlassFill)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val tabs = listOf(
                            Triple(0, Icons.Default.SmartToy, t("JARVIS")),
                            Triple(1, Icons.Default.Build, t("MODULES")),
                            Triple(2, Icons.Default.Settings, t("CONFIG"))
                        )
                        tabs.forEach { (index, icon, label) ->
                            val active = selectedTab == index
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedTab = index }
                                    .background(
                                        if (active) NeonCyan.copy(alpha = 0.92f) else Color.Transparent,
                                        GlassPillShape
                                    )
                                    .border(
                                        0.8.dp,
                                        if (active) Color.White.copy(alpha = 0.50f) else Color.Transparent,
                                        GlassPillShape
                                    )
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    icon,
                                    contentDescription = label,
                                    tint = if (active) Color.White else GlassInkMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    label,
                                    fontSize = 10.sp,
                                    color = if (active) Color.White else GlassInkMuted,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> ChatScreen(
                    viewModel = viewModel,
                    hasMicPermission = {
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                    },
                    onRequestMicPermission = {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    onLaunchSystemVoicePopup = { launchSystemVoiceDialog() },
                    onNavigateToSetup = { selectedTab = 1 }
                )
                1 -> ToolsSetupScreen(
                    viewModel = viewModel,
                    onRequestAllRuntimePermissions = {
                        allPermissionsLauncher.launch(runtimePermissions)
                    }
                )
                2 -> SettingsScreen(viewModel = viewModel)
            }
        }
    }
}
