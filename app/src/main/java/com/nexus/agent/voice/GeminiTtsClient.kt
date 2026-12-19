package com.nexus.agent.voice

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class PcmAudioClip(
    val pcmBytes: ByteArray,
    val sampleRateHz: Int
)

class GeminiTtsClient(
    private val client: OkHttpClient = defaultClient
) {

    suspend fun synthesize(
        apiKey: String,
        ttsModel: String,
        voiceName: String,
        text: String
    ): PcmAudioClip = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) throw IllegalStateException("Gemini API key missing.")
        val cleanText = text.trim().take(600)
        if (cleanText.isEmpty()) throw IllegalArgumentException("Empty text.")

        val payload = JSONObject()
            .put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", cleanText))
                    )
                )
            )
            .put(
                "generationConfig",
                JSONObject()
                    .put("responseModalities", JSONArray().put("AUDIO"))
                    .put(
                        "speechConfig",
                        JSONObject().put(
                            "voiceConfig",
                            JSONObject().put(
                                "prebuiltVoiceConfig",
                                JSONObject().put("voiceName", voiceName)
                            )
                        )
                    )
            )

        val url = "https://generativelanguage.googleapis.com/v1beta/models/$ttsModel:generateContent?key=$apiKey"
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
                throw IllegalStateException("Gemini TTS error: $errMsg")
            }

            val root = JSONObject(bodyText)
            val parts = root.optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?: throw IllegalStateException("Gemini TTS returned no audio parts.")

            for (i in 0 until parts.length()) {
                val part = parts.optJSONObject(i) ?: continue
                val inlineData = part.optJSONObject("inlineData") ?: part.optJSONObject("inline_data") ?: continue
                val base64 = inlineData.optString("data", "")
                if (base64.isBlank()) continue
                val mimeType = inlineData.optString("mimeType", inlineData.optString("mime_type", ""))
                val rawBytes = Base64.decode(base64, Base64.DEFAULT)
                return@withContext parseAudioBytes(rawBytes, mimeType)
            }

            throw IllegalStateException("No inline audio data found in Gemini TTS response.")
        }
    }

    internal fun parseAudioBytes(rawBytes: ByteArray, mimeType: String): PcmAudioClip {
        // Strip RIFF/WAV 44-byte header if API wrapped PCM in WAV
        if (rawBytes.size > 44 &&
            rawBytes[0] == 'R'.code.toByte() &&
            rawBytes[1] == 'I'.code.toByte() &&
            rawBytes[2] == 'F'.code.toByte() &&
            rawBytes[3] == 'F'.code.toByte()
        ) {
            val sampleRate = (rawBytes[24].toInt() and 0xFF) or
                ((rawBytes[25].toInt() and 0xFF) shl 8) or
                ((rawBytes[26].toInt() and 0xFF) shl 16) or
                ((rawBytes[27].toInt() and 0xFF) shl 24)
            return PcmAudioClip(
                pcmBytes = rawBytes.copyOfRange(44, rawBytes.size),
                sampleRateHz = if (sampleRate in 8000..48000) sampleRate else 24000
            )
        }

        val rateMatch = Regex("rate=(\\d+)").find(mimeType)
        val rate = rateMatch?.groupValues?.getOrNull(1)?.toIntOrNull()?.takeIf { it in 8000..48000 } ?: 24000
        return PcmAudioClip(pcmBytes = rawBytes, sampleRateHz = rate)
    }

    companion object {
        private val defaultClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }
}
