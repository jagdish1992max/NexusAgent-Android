package com.nexus.agent.agent

import android.content.Context
import android.speech.SpeechRecognizer
import com.nexus.agent.ai.GeminiProvider
import com.nexus.agent.ai.LlmMessage
import com.nexus.agent.ai.LlmRole
import com.nexus.agent.data.AgentConfig
import com.nexus.agent.data.SettingsStore
import com.nexus.agent.service.AgentAccessibilityService
import com.nexus.agent.service.AgentForegroundService
import com.nexus.agent.service.FloatingOverlayService
import com.nexus.agent.ui.ChatMessageItem
import com.nexus.agent.voice.VoiceManager
import com.nexus.agent.voice.WakeWordManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject

data class PendingActionApproval(
    val id: Long,
    val toolName: String,
    val title: String,
    val detail: String
)

class AgentRuntime private constructor(private val appContext: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val settingsStore = SettingsStore(appContext)
    val toolRegistry = ToolRegistry(appContext, settingsStore)
    val agentEngine = AgentEngine(appContext, settingsStore, toolRegistry)
    val voiceManager = VoiceManager(appContext)
    private val wakeWordManager = WakeWordManager(appContext)

    val config: StateFlow<AgentConfig> = settingsStore.configFlow
        .stateIn(scope, SharingStarted.Eagerly, AgentConfig())

    val memories: StateFlow<Map<String, String>> = settingsStore.memoriesFlow
        .stateIn(scope, SharingStarted.Eagerly, emptyMap())

    val accessibilityConnected: StateFlow<Boolean> = AgentAccessibilityService.instance
        .map { it != null }
        .stateIn(scope, SharingStarted.Eagerly, false)

    val isListening = voiceManager.isListening
    val partialVoiceText = voiceManager.partialText
    val voiceError = voiceManager.voiceError
    val ttsStatus = voiceManager.ttsStatus

    private val _wakeWordListening = MutableStateFlow(false)
    val wakeWordListening = _wakeWordListening.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessageItem>>(emptyList())
    val messages = _messages.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning = _isRunning.asStateFlow()

    private val _liveStatus = MutableStateFlow("")
    val liveStatus = _liveStatus.asStateFlow()

    private val _liveSteps = MutableStateFlow<List<AgentStepTrace>>(emptyList())
    val liveSteps = _liveSteps.asStateFlow()

    private val _jarvisLoopActive = MutableStateFlow(false)
    val jarvisLoopActive = _jarvisLoopActive.asStateFlow()

    private val _pendingActionApproval = MutableStateFlow<PendingActionApproval?>(null)
    val pendingActionApproval = _pendingActionApproval.asStateFlow()

    private val _orbActive = MutableStateFlow(false)
    val orbActive = _orbActive.asStateFlow()

    private val _availableModels = MutableStateFlow<List<String>>(emptyList())
    val availableModels = _availableModels.asStateFlow()

    private val _modelsFetchStatus = MutableStateFlow<String?>(null)
    val modelsFetchStatus = _modelsFetchStatus.asStateFlow()

    private var activeJob: Job? = null
    private var voiceRetryJob: Job? = null
    private var consecutiveVoiceRetries = 0
    private var dialogFallbackHandler: (() -> Unit)? = null
    private var onNextLoopCommandCaptured: (() -> Unit)? = null
    private var activeApproval: CompletableDeferred<Boolean>? = null

    init {
        scope.launch {
            AgentForegroundService.stopSignal.drop(1).collect {
                stopAll()
            }
        }
        scope.launch {
            FloatingOverlayService.stopRequested.drop(1).collect {
                stopAll()
            }
        }
    }

    fun registerVoiceDialogFallback(handler: (() -> Unit)?) {
        dialogFallbackHandler = handler
    }

    fun setOrbEnabled(enabled: Boolean) {
        _orbActive.value = enabled
        if (enabled) {
            FloatingOverlayService.showIdleOrb(appContext)
        } else {
            FloatingOverlayService.hide(appContext)
        }
    }

    fun submitTask(rawText: String, fromVoiceLoop: Boolean = false) {
        val goal = rawText.trim()
        if (goal.isBlank() || _isRunning.value) return

        if (fromVoiceLoop && isJarvisExitCommand(goal)) {
            _jarvisLoopActive.value = false
            voiceManager.stopListening()
            val bye = "Okay Boss, Jarvis standby par hai."
            _messages.value = _messages.value +
                ChatMessageItem(isUser = true, text = goal) +
                ChatMessageItem(isUser = false, text = bye, providerUsed = "Jarvis Voice")
            if (config.value.voiceOutputEnabled) {
                voiceManager.speak(bye, config.value) {
                    AgentForegroundService.stopJarvis(appContext)
                }
            } else {
                AgentForegroundService.stopJarvis(appContext)
            }
            return
        }

        voiceManager.stopSpeaking()
        val historySnapshot = _messages.value.takeLast(8).map { item ->
            LlmMessage(
                role = if (item.isUser) LlmRole.USER else LlmRole.ASSISTANT,
                content = item.text
            )
        }

        _messages.value = _messages.value + ChatMessageItem(isUser = true, text = goal)
        _isRunning.value = true
        _liveSteps.value = emptyList()
        _liveStatus.value = "Starting NexusAgent..."

        if (fromVoiceLoop) AgentForegroundService.updateStatus(appContext, "Processing your command...")
        activeJob = scope.launch {
            try {
                val result = agentEngine.runTask(
                    userGoal = goal,
                    recentHistory = historySnapshot,
                    onStepUpdate = { trace ->
                        _liveSteps.value = _liveSteps.value + trace
                    },
                    onStatusText = { status ->
                        _liveStatus.value = status
                    },
                    onActionApproval = { toolName, title, args ->
                        awaitActionApproval(toolName, title, args, fromVoiceLoop)
                    }
                )
                _messages.value = _messages.value + ChatMessageItem(
                    isUser = false,
                    text = result.finalAnswer,
                    steps = result.steps,
                    providerUsed = result.providerUsed
                )

                val shouldContinueLoop = _jarvisLoopActive.value && !result.cancelled
                if (!result.cancelled && config.value.voiceOutputEnabled) {
                    if (_jarvisLoopActive.value) {
                        AgentForegroundService.updateStatus(appContext, "Speaking Jarvis response...")
                    }
                    voiceManager.speak(result.finalAnswer, config.value) {
                        if (shouldContinueLoop && _jarvisLoopActive.value && !_isRunning.value) {
                            scope.launch {
                                delay(350L)
                                if (_jarvisLoopActive.value && !_isRunning.value) {
                                    startListeningForNextTurn()
                                }
                            }
                        }
                    }
                } else if (shouldContinueLoop) {
                    delay(350L)
                    if (_jarvisLoopActive.value && !_isRunning.value) {
                        startListeningForNextTurn()
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _messages.value = _messages.value + ChatMessageItem(
                    isUser = false,
                    text = "Error: ${e.message ?: "Unknown failure"}",
                    steps = _liveSteps.value,
                    isError = true
                )
                if (_jarvisLoopActive.value) {
                    scope.launch {
                        delay(700L)
                        if (_jarvisLoopActive.value && !_isRunning.value) {
                            startListeningForNextTurn()
                        }
                    }
                }
            } finally {
                _isRunning.value = false
                _liveStatus.value = ""
                _liveSteps.value = emptyList()
                activeJob = null
                if (_orbActive.value) {
                    FloatingOverlayService.showIdleOrb(appContext)
                }
            }
        }
    }

    fun startJarvisMode(continuousLoop: Boolean, onCommandCaptured: (() -> Unit)? = null) {
        voiceRetryJob?.cancel()
        voiceRetryJob = null
        _jarvisLoopActive.value = continuousLoop
        onNextLoopCommandCaptured = onCommandCaptured
        consecutiveVoiceRetries = 0
        voiceManager.stopSpeaking()
        if (continuousLoop) AgentForegroundService.startJarvis(appContext)
        if (continuousLoop) startListeningForNextTurn()
        else startVoiceListeningInternal(loopMode = false)
    }

    fun toggleVoiceInput(continuousLoop: Boolean = _jarvisLoopActive.value) {
        if (isListening.value || _jarvisLoopActive.value) {
            _jarvisLoopActive.value = false
            voiceRetryJob?.cancel()
            voiceRetryJob = null
            voiceManager.stopListening()
            stopWakeWordListening()
            AgentForegroundService.stopJarvis(appContext)
        } else {
            startJarvisMode(continuousLoop = continuousLoop)
        }
    }

    fun setJarvisLoopEnabled(enabled: Boolean) {
        _jarvisLoopActive.value = enabled
        if (!enabled) {
            voiceRetryJob?.cancel()
            voiceRetryJob = null
            voiceManager.stopListening()
            stopWakeWordListening()
            AgentForegroundService.stopJarvis(appContext)
        } else if (!_isRunning.value && !isListening.value) {
            startJarvisMode(continuousLoop = true)
        }
    }

    private fun startListeningForNextTurn(
        wakeWordEnabled: Boolean = config.value.wakeWordEnabled,
        accessKey: String = config.value.picovoiceAccessKey,
        customModelPath: String = config.value.customWakeWordModelPath
    ) {
        if (!_jarvisLoopActive.value || _isRunning.value) return
        if (wakeWordEnabled) {
            val wakePhrase = customModelPath.takeIf { it.isNotBlank() }
                ?.substringAfterLast('/')?.substringBeforeLast('.')
                ?.replace('_', ' ')
                ?.takeIf { it.isNotBlank() }
                ?: "Jarvis"
            AgentForegroundService.updateStatus(appContext, "Wake word active — say $wakePhrase")
            startWakeWordListening(accessKey, customModelPath)
        } else {
            AgentForegroundService.updateStatus(appContext, "Listening for your command...")
            startVoiceListeningInternal(loopMode = true)
        }
    }

    private fun startWakeWordListening(
        accessKey: String = config.value.picovoiceAccessKey,
        customModelPath: String = config.value.customWakeWordModelPath
    ) {
        voiceManager.stopListening()
        val error = wakeWordManager.start(accessKey, {
            scope.launch {
                if (!_jarvisLoopActive.value) return@launch
                _wakeWordListening.value = false
                wakeWordManager.stop()
                AgentForegroundService.updateStatus(appContext, "Jarvis heard you — listening for command...")
                val listenForCommand = { startVoiceListeningInternal(loopMode = true) }
                if (config.value.voiceOutputEnabled) {
                    voiceManager.speak("Yes, Boss?", config.value) { listenForCommand() }
                } else {
                    listenForCommand()
                }
            }
        }, onError = { message ->
            scope.launch {
                if (_jarvisLoopActive.value) {
                    stopWakeWordListening()
                    voiceManager.setError("Wake word stopped: $message")
                    _jarvisLoopActive.value = false
                    AgentForegroundService.stopJarvis(appContext)
                }
            }
        }, customModelPath = customModelPath)
        if (error == null) {
            _wakeWordListening.value = true
            voiceManager.clearError()
        } else {
            _wakeWordListening.value = false
            voiceManager.setError(error)
            _jarvisLoopActive.value = false
            AgentForegroundService.stopJarvis(appContext)
        }
    }

    private fun stopWakeWordListening() {
        wakeWordManager.stop()
        _wakeWordListening.value = false
    }

    private fun startVoiceListeningInternal(loopMode: Boolean) {
        voiceManager.startListening(
            languageTag = config.value.voiceLanguage,
            onFinalResult = { spoken ->
                consecutiveVoiceRetries = 0
                submitTask(spoken, fromVoiceLoop = loopMode)
                if (loopMode) {
                    onNextLoopCommandCaptured?.invoke()
                    onNextLoopCommandCaptured = null
                }
            },
            onListeningError = { errorCode, _ ->
                val retryable = errorCode != SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS
                if (loopMode && _jarvisLoopActive.value && retryable) {
                    consecutiveVoiceRetries++
                    voiceRetryJob?.cancel()
                    AgentForegroundService.updateStatus(appContext, "Voice input paused — retrying...")
                    voiceRetryJob = scope.launch {
                        delay((450L * (1 shl (consecutiveVoiceRetries - 1).coerceAtMost(3))).coerceAtMost(3600L))
                        voiceRetryJob = null
                        if (_jarvisLoopActive.value && !_isRunning.value) {
                            startListeningForNextTurn()
                        }
                    }
                } else if (loopMode && errorCode == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                    _jarvisLoopActive.value = false
                    stopWakeWordListening()
                    AgentForegroundService.stopJarvis(appContext)
                }
            },
            onNeedSystemDialogFallback = {
                _jarvisLoopActive.value = false
                stopWakeWordListening()
                AgentForegroundService.stopJarvis(appContext)
                dialogFallbackHandler?.invoke()
            },
            allowSystemDialogFallback = !loopMode
        )
    }

    fun stopAll() {
        _jarvisLoopActive.value = false
        voiceRetryJob?.cancel()
        voiceRetryJob = null
        voiceManager.stopListening()
        stopWakeWordListening()
        voiceManager.stopSpeaking()
        AgentForegroundService.stopJarvis(appContext)
        activeJob?.cancel()
        activeJob = null
        activeApproval?.cancel()
        activeApproval = null
        _pendingActionApproval.value = null
    }

    fun resolveActionApproval(approved: Boolean) {
        activeApproval?.complete(approved)
    }

    private suspend fun awaitActionApproval(
        toolName: String,
        title: String,
        args: JSONObject,
        fromVoiceLoop: Boolean
    ): Boolean {
        val detail = toolRegistry.communicationApproval(toolName, args)?.second.orEmpty()
        val deferred = CompletableDeferred<Boolean>()
        activeApproval = deferred
        _pendingActionApproval.value = PendingActionApproval(System.nanoTime(), toolName, title, detail)
        AgentForegroundService.updateStatus(appContext, "Approval needed: ${title.take(40)}")
        if (fromVoiceLoop && config.value.voiceOutputEnabled) {
            voiceManager.stopListening()
            voiceManager.speak("This action needs your approval. Open NexusAgent and choose approve or reject.", config.value)
        }
        return try {
            withTimeoutOrNull(120_000L) { deferred.await() } ?: false
        } finally {
            if (activeApproval === deferred) activeApproval = null
            _pendingActionApproval.value = null
        }
    }

    fun stopSpeaking() {
        voiceManager.stopSpeaking()
    }

    fun clearChat() {
        if (!_isRunning.value) {
            _messages.value = emptyList()
        }
    }

    fun saveConfig(updated: AgentConfig) {
        scope.launch {
            val wakeSettingChanged = config.value.wakeWordEnabled != updated.wakeWordEnabled ||
                config.value.picovoiceAccessKey != updated.picovoiceAccessKey ||
                config.value.customWakeWordModelPath != updated.customWakeWordModelPath
            settingsStore.saveConfig(updated)
            if (wakeSettingChanged && _jarvisLoopActive.value && !_isRunning.value) {
                voiceManager.stopListening()
                stopWakeWordListening()
                startListeningForNextTurn(
                    updated.wakeWordEnabled,
                    updated.picovoiceAccessKey,
                    updated.customWakeWordModelPath
                )
            }
        }
    }

    fun testVoice(previewConfig: AgentConfig) {
        val sample = when (previewConfig.voiceLanguage.substringBefore('-').lowercase()) {
            "hi" -> "Namaste Boss! Main Jarvis hoon, aapki har command ke liye ready."
            "bn" -> "Namaskar Boss! Ami Jarvis, apnar protiti command-er jonno prosto."
            "gu" -> "Namaste Boss! Hu Jarvis, tamari badhi command mate taiyar chu."
            "kn" -> "Namaskara Boss! Naanu Jarvis, nimma commandgalige siddhanagiddene."
            "ml" -> "Namaskaram Boss! Njan Jarvis aanu, ningalude commandukalkku thayyar aanu."
            "mr" -> "Namaskar Boss! Mi Jarvis aahe, tumchya pratyek commandasathi tayyar aahe."
            "pa" -> "Sat Sri Akal Boss! Main Jarvis haan, tuhadi har command layi taiyaar."
            "ta" -> "Vanakkam Boss! Naan Jarvis, ungal kattalaikku thayyar."
            "te" -> "Namaskaram Boss! Nenu Jarvis, mee prati commandku siddhanganunnanu."
            "ur" -> "السلام علیکم باس! میں جاروس ہوں، آپ کے ہر حکم کے لیے تیار ہوں۔"
            else -> "Systems online, Boss. Jarvis is ready for your command."
        }
        voiceManager.speak(sample, previewConfig)
    }

    fun fetchGeminiModels(apiKey: String) {
        scope.launch {
            _modelsFetchStatus.value = "Fetching models..."
            try {
                val models = GeminiProvider.fetchAvailableModels(apiKey.trim())
                _availableModels.value = models
                _modelsFetchStatus.value = "Found ${models.size} active Gemini models."
            } catch (e: Exception) {
                _modelsFetchStatus.value = "Failed: ${e.message}"
            }
        }
    }

    fun deleteMemory(key: String) {
        scope.launch { settingsStore.deleteMemory(key) }
    }

    fun clearMemories() {
        scope.launch { settingsStore.clearMemories() }
    }

    private fun isJarvisExitCommand(text: String): Boolean {
        val lower = text.lowercase().trim()
        return lower in setOf(
            "stop", "stop jarvis", "exit jarvis", "bye jarvis",
            "band karo", "jarvis band karo", "chup ho jao", "stop listening",
            "रुक जाओ", "रोक दो", "बंद हो जाओ", "जार्विस बंद करो",
            "থামুন", "বন্ধ করুন", "બંધ કરો", "ಮುಚ್ಚಿ", "ಮುಗಿಸು",
            "നിർത്തുക", "അടയ്ക്കുക", "थांबा", "बंद करा", "ਰੋਕੋ", "ਬੰਦ ਕਰੋ",
            "நிறுத்து", "மூடு", "ఆగు", "మూసివేయి", "رک جائیں", "بند کریں"
        )
    }

    companion object {
        @Volatile
        private var instance: AgentRuntime? = null

        fun get(context: Context): AgentRuntime {
            return instance ?: synchronized(this) {
                instance ?: AgentRuntime(context.applicationContext).also { instance = it }
            }
        }
    }
}
