package com.nexus.agent.agent

import android.content.Context
import com.nexus.agent.ai.AgentDecision
import com.nexus.agent.ai.AgentPromptAndParser
import com.nexus.agent.ai.HybridLlmRouter
import com.nexus.agent.ai.LlmMessage
import com.nexus.agent.ai.LlmRole
import com.nexus.agent.data.SettingsStore
import com.nexus.agent.service.AgentAccessibilityService
import com.nexus.agent.service.AgentForegroundService
import com.nexus.agent.service.FloatingOverlayService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import org.json.JSONObject

data class AgentStepTrace(
    val stepNumber: Int,
    val thought: String,
    val action: String,
    val observation: String,
    val provider: String
)

data class AgentRunResult(
    val finalAnswer: String,
    val steps: List<AgentStepTrace>,
    val providerUsed: String,
    val cancelled: Boolean = false
)

class AgentEngine(
    private val context: Context,
    private val settingsStore: SettingsStore,
    private val toolRegistry: ToolRegistry
) {

    suspend fun runTask(
        userGoal: String,
        recentHistory: List<LlmMessage>,
        onStepUpdate: (AgentStepTrace) -> Unit,
        onStatusText: (String) -> Unit,
        onActionApproval: suspend (String, String, JSONObject) -> Boolean
    ): AgentRunResult {
        val config = settingsStore.getConfig()
        val memories = settingsStore.getMemories()
        val accessibilityEnabled = AgentAccessibilityService.instance.value != null

        val systemPrompt = AgentPromptAndParser.buildSystemPrompt(
            toolCatalogText = toolRegistry.catalogForPrompt(),
            memories = memories,
            accessibilityEnabled = accessibilityEnabled,
            responseLanguageTag = config.voiceLanguage
        )

        val router = HybridLlmRouter(config)
        val workingMessages = recentHistory.toMutableList()
        workingMessages.add(LlmMessage(LlmRole.USER, userGoal))

        val traces = mutableListOf<AgentStepTrace>()
        var lastProvider = ""

        AgentForegroundService.start(context, "Thinking: ${userGoal.take(32)}")
        if (config.overlayEnabled) {
            FloatingOverlayService.showOrUpdate(context, "Thinking...")
        }

        try {
            for (step in 1..config.maxSteps) {
                onStatusText("Step $step/${config.maxSteps}: Thinking...")
                if (config.overlayEnabled) {
                    FloatingOverlayService.showOrUpdate(context, "Step $step: Thinking...")
                }

                val decision = router.decide(systemPrompt, workingMessages)
                lastProvider = decision.providerUsed

                when (decision) {
                    is AgentDecision.FinalResponse -> {
                        val trace = AgentStepTrace(
                            stepNumber = step,
                            thought = decision.thought,
                            action = "finish",
                            observation = decision.message,
                            provider = decision.providerUsed
                        )
                        traces.add(trace)
                        onStepUpdate(trace)
                        return AgentRunResult(
                            finalAnswer = decision.message,
                            steps = traces,
                            providerUsed = decision.providerUsed
                        )
                    }

                    is AgentDecision.ToolAction -> {
                        val actionSummary = "${decision.toolName}(${decision.args})"
                        onStatusText("Step $step: ${decision.toolName}...")
                        AgentForegroundService.updateStatus(context, "Running ${decision.toolName}")
                        if (config.overlayEnabled) {
                            FloatingOverlayService.showOrUpdate(context, "Step $step: ${decision.toolName}")
                        }

                        val approval = toolRegistry.communicationApproval(decision.toolName, decision.args)
                        val result = if (approval != null) {
                            onStatusText("Waiting for your approval...")
                            val approved = onActionApproval(decision.toolName, approval.first, decision.args)
                            if (approved) toolRegistry.execute(decision.toolName, decision.args)
                            else ToolExecutionResult("User declined this action. Do not retry unless the user asks again.")
                        } else {
                            toolRegistry.execute(decision.toolName, decision.args)
                        }
                        // Small settle pause after UI/app-launch actions so next screen dump sees updated UI
                        if (decision.toolName in UI_SETTLE_TOOLS) {
                            delay(650L)
                        }

                        val trace = AgentStepTrace(
                            stepNumber = step,
                            thought = decision.thought,
                            action = actionSummary,
                            observation = result.output.take(500),
                            provider = decision.providerUsed
                        )
                        traces.add(trace)
                        onStepUpdate(trace)

                        workingMessages.add(
                            LlmMessage(
                                role = LlmRole.ASSISTANT,
                                content = """{"thought":${org.json.JSONObject.quote(decision.thought)},"action":${org.json.JSONObject.quote(decision.toolName)},"args":${decision.args}}"""
                            )
                        )
                        workingMessages.add(
                            LlmMessage(
                                role = LlmRole.USER,
                                content = "OBSERVATION (${decision.toolName}):\n${result.output}",
                                imageBase64Jpeg = result.screenshotBase64
                            )
                        )
                    }
                }
            }

            return AgentRunResult(
                finalAnswer = "Max steps (${config.maxSteps}) poore ho gaye. Aap last steps dekh sakte hain ya dobara try karein.",
                steps = traces,
                providerUsed = lastProvider
            )
        } catch (ce: CancellationException) {
            return AgentRunResult(
                finalAnswer = "Task stop kar diya gaya.",
                steps = traces,
                providerUsed = lastProvider,
                cancelled = true
            )
        } finally {
            AgentForegroundService.taskFinished(context)
        }
    }

    companion object {
        private val UI_SETTLE_TOOLS = setOf(
            "open_app", "click_node", "click_text", "tap", "type_text", "scroll", "swipe", "press_back", "press_home"
        )
    }
}
