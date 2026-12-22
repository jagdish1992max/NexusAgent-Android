package com.nexus.agent.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nexus_agent_prefs")

enum class AiMode(val label: String) {
    HYBRID("Hybrid (Gemini + Local Fallback)"),
    GEMINI_ONLY("Gemini Cloud Only"),
    LOCAL_ONLY("Local / OpenAI-Compatible Only")
}

enum class VoiceEngine(val label: String) {
    GEMINI_CLOUD_TTS("Cloud AI Voice (Gemini Natural)"),
    SYSTEM_TTS("Offline Phone TTS (System)")
}

data class GeminiVoicePreset(
    val name: String,
    val style: String
)

val GEMINI_VOICE_PRESETS = listOf(
    GeminiVoicePreset("Charon", "Male • Deep & Calm (Jarvis style)"),
    GeminiVoicePreset("Fenrir", "Male • Strong & Confident"),
    GeminiVoicePreset("Orus", "Male • Firm & Crisp"),
    GeminiVoicePreset("Puck", "Male • Energetic"),
    GeminiVoicePreset("Kore", "Female • Clear & Neutral"),
    GeminiVoicePreset("Aoede", "Female • Warm & Natural")
)

data class AgentConfig(
    val aiMode: AiMode = AiMode.HYBRID,
    val geminiApiKey: String = "",
    val geminiModel: String = "gemini-3.5-flash-lite",
    val localBaseUrl: String = "http://127.0.0.1:11434/v1/chat/completions",
    val localModel: String = "qwen2.5:3b",
    val localApiKey: String = "",
    val voiceOutputEnabled: Boolean = true,
    val voiceLanguage: String = "en-IN",
    val uiLanguage: String = "auto",
    val voiceEngine: VoiceEngine = VoiceEngine.GEMINI_CLOUD_TTS,
    val geminiTtsModel: String = "gemini-3.8-flash-lite-tts",
    val geminiVoiceName: String = "Charon",
    val systemVoicePitch: Float = 0.88f,
    val systemVoiceSpeed: Float = 1.0f,
    val maxSteps: Int = 12,
    val overlayEnabled: Boolean = true,
    val wakeWordEnabled: Boolean = false,
    val picovoiceAccessKey: String = "",
    val customWakeWordModelPath: String = ""
)

class SettingsStore(private val context: Context) {

    private object Keys {
        val AI_MODE = stringPreferencesKey("ai_mode")
        val GEMINI_API_KEY = stringPreferencesKey("gemini_api_key")
        val GEMINI_MODEL = stringPreferencesKey("gemini_model")
        val LOCAL_BASE_URL = stringPreferencesKey("local_base_url")
        val LOCAL_MODEL = stringPreferencesKey("local_model")
        val LOCAL_API_KEY = stringPreferencesKey("local_api_key")
        val VOICE_OUTPUT = booleanPreferencesKey("voice_output")
        val VOICE_LANG = stringPreferencesKey("voice_lang")
        val UI_LANG = stringPreferencesKey("ui_lang")
        val VOICE_ENGINE = stringPreferencesKey("voice_engine")
        val GEMINI_TTS_MODEL = stringPreferencesKey("gemini_tts_model")
        val GEMINI_VOICE_NAME = stringPreferencesKey("gemini_voice_name")
        val SYSTEM_VOICE_PITCH = floatPreferencesKey("system_voice_pitch")
        val SYSTEM_VOICE_SPEED = floatPreferencesKey("system_voice_speed")
        val MAX_STEPS = intPreferencesKey("max_steps")
        val OVERLAY_ENABLED = booleanPreferencesKey("overlay_enabled")
        val WAKE_WORD_ENABLED = booleanPreferencesKey("wake_word_enabled")
        val PICOVOICE_ACCESS_KEY = stringPreferencesKey("picovoice_access_key")
        val CUSTOM_WAKE_WORD_MODEL_PATH = stringPreferencesKey("custom_wake_word_model_path")
        val MEMORIES_JSON = stringPreferencesKey("memories_json")
    }

    val configFlow: Flow<AgentConfig> = context.dataStore.data.map { prefs ->
        val mode = prefs[Keys.AI_MODE]?.let { name ->
            AiMode.entries.firstOrNull { it.name == name }
        } ?: AiMode.HYBRID

        val voiceEngine = prefs[Keys.VOICE_ENGINE]?.let { name ->
            VoiceEngine.entries.firstOrNull { it.name == name }
        } ?: VoiceEngine.GEMINI_CLOUD_TTS

        val storedModel = prefs[Keys.GEMINI_MODEL]?.trim().orEmpty()
        val effectiveModel = if (storedModel.isBlank() || storedModel == "gemini-2.5-flash") {
            "gemini-3.5-flash-lite"
        } else {
            storedModel
        }

        AgentConfig(
            aiMode = mode,
            geminiApiKey = prefs[Keys.GEMINI_API_KEY] ?: "",
            geminiModel = effectiveModel,
            localBaseUrl = prefs[Keys.LOCAL_BASE_URL]?.ifBlank { null }
                ?: "http://127.0.0.1:11434/v1/chat/completions",
            localModel = prefs[Keys.LOCAL_MODEL]?.ifBlank { null } ?: "qwen2.5:3b",
            localApiKey = prefs[Keys.LOCAL_API_KEY] ?: "",
            voiceOutputEnabled = prefs[Keys.VOICE_OUTPUT] ?: true,
            voiceLanguage = prefs[Keys.VOICE_LANG]?.ifBlank { null } ?: "en-IN",
            uiLanguage = prefs[Keys.UI_LANG]?.ifBlank { null } ?: "auto",
            voiceEngine = voiceEngine,
            geminiTtsModel = prefs[Keys.GEMINI_TTS_MODEL]?.ifBlank { null }
                ?: "gemini-3.8-flash-lite-tts",
            geminiVoiceName = prefs[Keys.GEMINI_VOICE_NAME]?.ifBlank { null } ?: "Charon",
            systemVoicePitch = (prefs[Keys.SYSTEM_VOICE_PITCH] ?: 0.88f).coerceIn(0.6f, 1.4f),
            systemVoiceSpeed = (prefs[Keys.SYSTEM_VOICE_SPEED] ?: 1.0f).coerceIn(0.7f, 1.5f),
            maxSteps = (prefs[Keys.MAX_STEPS] ?: 12).coerceIn(3, 30),
            overlayEnabled = prefs[Keys.OVERLAY_ENABLED] ?: true,
            wakeWordEnabled = prefs[Keys.WAKE_WORD_ENABLED] ?: false,
            picovoiceAccessKey = prefs[Keys.PICOVOICE_ACCESS_KEY] ?: "",
            customWakeWordModelPath = prefs[Keys.CUSTOM_WAKE_WORD_MODEL_PATH] ?: ""
        )
    }

    val memoriesFlow: Flow<Map<String, String>> = context.dataStore.data.map { prefs ->
        parseMemories(prefs[Keys.MEMORIES_JSON] ?: "{}")
    }

    suspend fun getConfig(): AgentConfig = configFlow.first()

    suspend fun saveConfig(config: AgentConfig) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AI_MODE] = config.aiMode.name
            prefs[Keys.GEMINI_API_KEY] = config.geminiApiKey.trim()
            prefs[Keys.GEMINI_MODEL] = config.geminiModel.trim().ifBlank { "gemini-3.5-flash-lite" }
            prefs[Keys.LOCAL_BASE_URL] = config.localBaseUrl.trim()
                .ifBlank { "http://127.0.0.1:11434/v1/chat/completions" }
            prefs[Keys.LOCAL_MODEL] = config.localModel.trim().ifBlank { "qwen2.5:3b" }
            prefs[Keys.LOCAL_API_KEY] = config.localApiKey.trim()
            prefs[Keys.VOICE_OUTPUT] = config.voiceOutputEnabled
            prefs[Keys.VOICE_LANG] = config.voiceLanguage
            prefs[Keys.UI_LANG] = config.uiLanguage.ifBlank { "auto" }
            prefs[Keys.VOICE_ENGINE] = config.voiceEngine.name
            prefs[Keys.GEMINI_TTS_MODEL] = config.geminiTtsModel.trim().ifBlank { "gemini-3.8-flash-lite-tts" }
            prefs[Keys.GEMINI_VOICE_NAME] = config.geminiVoiceName.trim().ifBlank { "Charon" }
            prefs[Keys.SYSTEM_VOICE_PITCH] = config.systemVoicePitch.coerceIn(0.6f, 1.4f)
            prefs[Keys.SYSTEM_VOICE_SPEED] = config.systemVoiceSpeed.coerceIn(0.7f, 1.5f)
            prefs[Keys.MAX_STEPS] = config.maxSteps.coerceIn(3, 30)
            prefs[Keys.OVERLAY_ENABLED] = config.overlayEnabled
            prefs[Keys.WAKE_WORD_ENABLED] = config.wakeWordEnabled
            prefs[Keys.PICOVOICE_ACCESS_KEY] = config.picovoiceAccessKey.trim()
            prefs[Keys.CUSTOM_WAKE_WORD_MODEL_PATH] = config.customWakeWordModelPath.trim()
        }
    }

    suspend fun saveMemory(key: String, value: String) {
        context.dataStore.edit { prefs ->
            val map = parseMemories(prefs[Keys.MEMORIES_JSON] ?: "{}").toMutableMap()
            map[key.trim()] = value.trim()
            prefs[Keys.MEMORIES_JSON] = JSONObject(map as Map<*, *>).toString()
        }
    }

    suspend fun getMemories(): Map<String, String> = memoriesFlow.first()

    suspend fun deleteMemory(key: String) {
        context.dataStore.edit { prefs ->
            val map = parseMemories(prefs[Keys.MEMORIES_JSON] ?: "{}").toMutableMap()
            map.remove(key)
            prefs[Keys.MEMORIES_JSON] = JSONObject(map as Map<*, *>).toString()
        }
    }

    suspend fun clearMemories() {
        context.dataStore.edit { prefs ->
            prefs[Keys.MEMORIES_JSON] = "{}"
        }
    }

    private fun parseMemories(raw: String): Map<String, String> {
        return try {
            val obj = JSONObject(raw)
            val result = linkedMapOf<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                result[k] = obj.optString(k, "")
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }
}
