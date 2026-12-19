package com.nexus.agent.ai

import org.json.JSONObject

enum class LlmRole {
    SYSTEM,
    USER,
    ASSISTANT
}

data class LlmMessage(
    val role: LlmRole,
    val content: String,
    val imageBase64Jpeg: String? = null
)

sealed interface AgentDecision {
    val thought: String
    val providerUsed: String

    data class ToolAction(
        override val thought: String,
        val toolName: String,
        val args: JSONObject,
        override val providerUsed: String = ""
    ) : AgentDecision

    data class FinalResponse(
        override val thought: String,
        val message: String,
        override val providerUsed: String = ""
    ) : AgentDecision
}

interface LlmProvider {
    val name: String
    suspend fun decide(
        systemPrompt: String,
        messages: List<LlmMessage>
    ): AgentDecision
}
