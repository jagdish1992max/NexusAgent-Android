package com.nexus.agent.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class OpenAiCompatibleProvider(
    private val baseUrl: String,
    private val model: String,
    private val apiKey: String = "",
    private val client: OkHttpClient = defaultClient
) : LlmProvider {

    override val name: String = "Local/OAI ($model)"

    override suspend fun decide(
        systemPrompt: String,
        messages: List<LlmMessage>
    ): AgentDecision = withContext(Dispatchers.IO) {
        if (baseUrl.isBlank()) {
            throw IllegalStateException("Local/OpenAI endpoint URL is blank.")
        }

        val normalizedUrl = normalizeCompletionsUrl(baseUrl)
        val msgArray = JSONArray().apply {
            put(
                JSONObject()
                    .put("role", "system")
                    .put("content", systemPrompt)
            )
            for (msg in messages) {
                if (msg.role == LlmRole.SYSTEM) continue
                val role = if (msg.role == LlmRole.ASSISTANT) "assistant" else "user"
                put(
                    JSONObject()
                        .put("role", role)
                        .put("content", msg.content)
                )
            }
        }

        val payload = JSONObject()
            .put("model", model)
            .put("temperature", 0.2)
            .put("messages", msgArray)

        val requestBuilder = Request.Builder()
            .url(normalizedUrl)
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))

        if (apiKey.isNotBlank()) {
            requestBuilder.header("Authorization", "Bearer $apiKey")
        }

        client.newCall(requestBuilder.build()).execute().use { response ->
            val bodyText = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException("Local/OAI HTTP ${response.code}: ${bodyText.take(240)}")
            }

            val root = JSONObject(bodyText)
            val choices = root.optJSONArray("choices")
                ?: throw IllegalStateException("Local/OAI returned no choices.")
            val messageObj = choices.optJSONObject(0)?.optJSONObject("message")
                ?: throw IllegalStateException("Local/OAI response missing message.")
            val content = messageObj.optString("content", "")
            AgentPromptAndParser.parseDecision(content, name)
        }
    }

    private fun normalizeCompletionsUrl(raw: String): String {
        val trimmed = raw.trim().trimEnd('/')
        return when {
            trimmed.endsWith("/chat/completions") -> trimmed
            trimmed.endsWith("/v1") -> "$trimmed/chat/completions"
            else -> "$trimmed/v1/chat/completions"
        }
    }

    companion object {
        private val defaultClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }
}
