package com.nexus.agent.ai

import com.nexus.agent.data.AgentConfig
import com.nexus.agent.data.AiMode

class HybridLlmRouter(private val config: AgentConfig) {

    suspend fun decide(
        systemPrompt: String,
        messages: List<LlmMessage>
    ): AgentDecision {
        val gemini = GeminiProvider(
            apiKey = config.geminiApiKey,
            model = config.geminiModel
        )
        val local = OpenAiCompatibleProvider(
            baseUrl = config.localBaseUrl,
            model = config.localModel,
            apiKey = config.localApiKey
        )

        return when (config.aiMode) {
            AiMode.GEMINI_ONLY -> gemini.decide(systemPrompt, messages)
            AiMode.LOCAL_ONLY -> local.decide(systemPrompt, messages)
            AiMode.HYBRID -> {
                if (config.geminiApiKey.isBlank()) {
                    return try {
                        local.decide(systemPrompt, messages)
                    } catch (localErr: Exception) {
                        throw IllegalStateException(
                            "Gemini API key missing hai aur Local LLM (${config.localBaseUrl}) bhi connect nahi hua: ${localErr.message}"
                        )
                    }
                }
                try {
                    gemini.decide(systemPrompt, messages)
                } catch (cloudErr: Exception) {
                    try {
                        val fallback = local.decide(systemPrompt, messages)
                        when (fallback) {
                            is AgentDecision.ToolAction -> fallback.copy(
                                providerUsed = "${fallback.providerUsed} [Fallback]"
                            )
                            is AgentDecision.FinalResponse -> fallback.copy(
                                providerUsed = "${fallback.providerUsed} [Fallback]"
                            )
                        }
                    } catch (localErr: Exception) {
                        throw IllegalStateException(
                            "Cloud (${cloudErr.message}) aur Local fallback (${localErr.message}) dono fail ho gaye."
                        )
                    }
                }
            }
        }
    }
}
