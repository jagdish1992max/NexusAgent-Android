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

class GeminiProvider(
    private val apiKey: String,
    private val model: String,
    private val client: OkHttpClient = defaultClient
) : LlmProvider {

    override val name: String = "Gemini ($model)"

    override suspend fun decide(
        systemPrompt: String,
        messages: List<LlmMessage>
    ): AgentDecision = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            throw IllegalStateException("Gemini API key is not configured.")
        }

        val contents = JSONArray()
        for (msg in messages) {
            if (msg.role == LlmRole.SYSTEM) continue
            val role = if (msg.role == LlmRole.ASSISTANT) "model" else "user"
            val parts = JSONArray().apply {
                put(JSONObject().put("text", msg.content))
                if (!msg.imageBase64Jpeg.isNullOrBlank()) {
                    put(
                        JSONObject().put(
                            "inline_data",
                            JSONObject()
                                .put("mime_type", "image/jpeg")
                                .put("data", msg.imageBase64Jpeg)
                        )
                    )
                }
            }
            contents.put(
                JSONObject()
                    .put("role", role)
                    .put("parts", parts)
            )
        }

        val payload = JSONObject()
            .put(
                "system_instruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", systemPrompt))
                )
            )
            .put("contents", contents)
            .put(
                "generationConfig",
                JSONObject()
                    .put("temperature", 0.2)
                    .put("responseMimeType", "application/json")
            )

        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
        val request = Request.Builder()
            .url(url)
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
            val bodyText = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val errMsg = try {
                    JSONObject(bodyText).optJSONObject("error")?.optString("message")
                } catch (_: Exception) {
                    null
                } ?: "HTTP ${response.code}"
                throw IllegalStateException("Gemini API error: $errMsg")
            }

            val root = JSONObject(bodyText)
            val candidates = root.optJSONArray("candidates")
                ?: throw IllegalStateException("Gemini returned no candidates.")
            val first = candidates.optJSONObject(0)
                ?: throw IllegalStateException("Gemini candidate list empty.")
            val parts = first.optJSONObject("content")?.optJSONArray("parts")
            val text = buildString {
                if (parts != null) {
                    for (i in 0 until parts.length()) {
                        append(parts.optJSONObject(i)?.optString("text").orEmpty())
                    }
                }
            }
            AgentPromptAndParser.parseDecision(text, name)
        }
    }

    companion object {
        private val defaultClient = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()

        suspend fun fetchAvailableModels(apiKey: String): List<String> = withContext(Dispatchers.IO) {
            if (apiKey.isBlank()) throw IllegalStateException("Enter Gemini API key first.")
            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models?key=$apiKey")
                .get()
                .build()
            defaultClient.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IllegalStateException("HTTP ${response.code}: ${body.take(200)}")
                }
                val modelsArr = JSONObject(body).optJSONArray("models") ?: return@withContext emptyList()
                val result = mutableListOf<String>()
                for (i in 0 until modelsArr.length()) {
                    val obj = modelsArr.optJSONObject(i) ?: continue
                    val name = obj.optString("name", "").removePrefix("models/")
                    val methods = obj.optJSONArray("supportedGenerationMethods")
                    var supportsGen = false
                    if (methods != null) {
                        for (j in 0 until methods.length()) {
                            if (methods.optString(j) == "generateContent") {
                                supportsGen = true
                                break
                            }
                        }
                    }
                    if (name.isNotBlank() && supportsGen) {
                        result.add(name)
                    }
                }
                result
            }
        }
    }
}
