package com.nexus.agent.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.nexus.agent.agent.AgentRuntime
import com.nexus.agent.agent.AgentStepTrace
import com.nexus.agent.agent.ToolSpec
import com.nexus.agent.data.AgentConfig

data class ChatMessageItem(
    val id: Long = System.nanoTime(),
    val isUser: Boolean,
    val text: String,
    val steps: List<AgentStepTrace> = emptyList(),
    val providerUsed: String = "",
    val isError: Boolean = false
)

class AgentViewModel(application: Application) : AndroidViewModel(application) {

    val runtime = AgentRuntime.get(application)

    val config = runtime.config
    val memories = runtime.memories
    val accessibilityConnected = runtime.accessibilityConnected
    val isListening = runtime.isListening
    val partialVoiceText = runtime.partialVoiceText
    val voiceError = runtime.voiceError
    val ttsStatus = runtime.ttsStatus
    val messages = runtime.messages
    val isRunning = runtime.isRunning
    val liveStatus = runtime.liveStatus
    val liveSteps = runtime.liveSteps
    val jarvisLoopActive = runtime.jarvisLoopActive
    val wakeWordListening = runtime.wakeWordListening
    val pendingActionApproval = runtime.pendingActionApproval
    val orbActive = runtime.orbActive
    val availableModels = runtime.availableModels
    val modelsFetchStatus = runtime.modelsFetchStatus

    val toolSpecs: List<ToolSpec> = runtime.toolRegistry.specs

    fun submitTask(rawText: String) = runtime.submitTask(rawText, fromVoiceLoop = false)

    fun stopCurrentTask() = runtime.stopAll()

    fun resolveActionApproval(approved: Boolean) = runtime.resolveActionApproval(approved)

    fun toggleVoiceInput() = runtime.toggleVoiceInput(continuousLoop = true)

    fun setJarvisLoopEnabled(enabled: Boolean) = runtime.setJarvisLoopEnabled(enabled)

    fun setOrbEnabled(enabled: Boolean) = runtime.setOrbEnabled(enabled)

    fun stopSpeaking() = runtime.stopSpeaking()

    fun clearChat() = runtime.clearChat()

    fun saveConfig(updated: AgentConfig) = runtime.saveConfig(updated)

    fun testVoice(previewConfig: AgentConfig) = runtime.testVoice(previewConfig)

    fun fetchGeminiModels(apiKey: String) = runtime.fetchGeminiModels(apiKey)

    fun deleteMemory(key: String) = runtime.deleteMemory(key)

    fun clearMemories() = runtime.clearMemories()
}
