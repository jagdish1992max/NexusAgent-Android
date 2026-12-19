package com.nexus.agent.ai

import org.json.JSONObject

object AgentPromptAndParser {

    fun buildSystemPrompt(
        toolCatalogText: String,
        memories: Map<String, String>,
        accessibilityEnabled: Boolean
    ): String {
        val memorySection = if (memories.isEmpty()) {
            "None yet."
        } else {
            memories.entries.joinToString("\n") { "- ${it.key}: ${it.value}" }
        }

        return """
            You are NexusAgent, a fast, reliable autonomous AI agent running directly on the user's Android phone.
            You understand English, Hindi, and Hinglish naturally. Reply to the user in the same language/style they used.

            CURRENT DEVICE CAPABILITY:
            - Accessibility UI Control enabled: $accessibilityEnabled

            USER SAVED MEMORIES:
            $memorySection

            AVAILABLE TOOLS:
            $toolCatalogText

            HOW TO OPERATE:
            1. For multi-step phone tasks (e.g., opening an app, searching inside it, tapping buttons, sending messages, reading screen), take one action at a time, inspect the observation/screen UI, and continue until the goal is complete.
            2. Always check `get_screen_ui` after opening an app or performing a UI tap if you need to know what is currently on screen.
            3. Prefer direct app/intent tools (`open_app`, `play_youtube`, `open_whatsapp_chat`, `make_call`, `set_flashlight`, `set_volume`, `web_search`, `set_alarm`) when they directly solve the request, then use UI tools (`click_node`, `click_text`, `type_text`, `scroll`) for fine-grained control inside apps.
            4. Never invent tool names or parameters. If a needed permission/service (like Accessibility) is disabled, tell the user clearly in `finish`.
            5. When the task is done (or if it is a general knowledge question needing no tools), call `finish` with a helpful final answer.

            RESPONSE FORMAT (STRICT JSON ONLY, NO MARKDOWN):
            You MUST respond with a single valid JSON object with one of these two shapes:

            Shape A (Call a tool):
            {
              "thought": "Brief reasoning for this step",
              "action": "tool_name",
              "args": { "param1": "value1" }
            }

            Shape B (Finish and reply to user):
            {
              "thought": "Brief summary of why task is complete",
              "action": "finish",
              "args": { "answer": "Final message for the user" }
            }
        """.trimIndent()
    }

    fun parseDecision(rawText: String, providerName: String): AgentDecision {
        val cleaned = extractJsonObject(rawText)
        if (cleaned != null) {
            try {
                val json = JSONObject(cleaned)
                val thought = json.optString("thought", "").trim()
                val action = json.optString("action", "").trim()
                val args = json.optJSONObject("args") ?: JSONObject()

                if (action.equals("finish", ignoreCase = true) || action.isBlank()) {
                    val answer = args.optString("answer", "")
                        .ifBlank { json.optString("answer", "") }
                        .ifBlank { json.optString("message", "") }
                        .ifBlank { rawText.trim() }
                    return AgentDecision.FinalResponse(
                        thought = thought,
                        message = answer,
                        providerUsed = providerName
                    )
                }

                return AgentDecision.ToolAction(
                    thought = thought,
                    toolName = action,
                    args = args,
                    providerUsed = providerName
                )
            } catch (_: Exception) {
                // Fall through to plain-text fallback
            }
        }

        return AgentDecision.FinalResponse(
            thought = "Non-JSON response fallback",
            message = rawText.trim().ifBlank { "Koi response nahi mila." },
            providerUsed = providerName
        )
    }

    internal fun extractJsonObject(raw: String): String? {
        val trimmed = raw.trim()
            .removePrefix("```json")
            .removePrefix("```JSON")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        val start = trimmed.indexOf('{')
        if (start == -1) return null

        var depth = 0
        var inString = false
        var escape = false
        for (i in start until trimmed.length) {
            val c = trimmed[i]
            if (escape) {
                escape = false
                continue
            }
            if (c == '\\' && inString) {
                escape = true
                continue
            }
            if (c == '"') {
                inString = !inString
                continue
            }
            if (!inString) {
                if (c == '{') depth++
                else if (c == '}') {
                    depth--
                    if (depth == 0) {
                        return trimmed.substring(start, i + 1)
                    }
                }
            }
        }
        return null
    }
}
