package com.nexus.agent.voice

import android.content.Context
import ai.picovoice.porcupine.Porcupine
import ai.picovoice.porcupine.PorcupineManager
import ai.picovoice.porcupine.PorcupineManagerCallback
import java.util.concurrent.atomic.AtomicBoolean

/** On-device "Jarvis" detector. Speech recognition is started separately after the wake word. */
class WakeWordManager(context: Context) {

    private val appContext = context.applicationContext
    private var manager: PorcupineManager? = null

    @Synchronized
    fun start(
        accessKey: String,
        onWakeWord: () -> Unit,
        onError: (String) -> Unit,
        customModelPath: String = ""
    ): String? {
        stop()
        if (accessKey.isBlank()) return "Add a Picovoice AccessKey in Settings to use the wake phrase."

        return try {
            val detected = AtomicBoolean(false)
            val builder = PorcupineManager.Builder()
                .setAccessKey(accessKey.trim())
                .setSensitivity(0.65f)
                .setErrorCallback { error -> onError(error.message ?: "Local wake-word audio error.") }
            if (customModelPath.isBlank()) {
                builder.setKeyword(Porcupine.BuiltInKeyword.JARVIS)
            } else {
                builder.setKeywordPath(customModelPath)
            }
            val created = builder.build(appContext, PorcupineManagerCallback {
                    if (detected.compareAndSet(false, true)) onWakeWord()
                })
            manager = created
            created.start()
            null
        } catch (e: Exception) {
            stop()
            e.message?.takeIf { it.isNotBlank() } ?: "Could not start the local wake-word detector."
        }
    }

    @Synchronized
    fun stop() {
        val current = manager ?: return
        manager = null
        try {
            current.stop()
        } catch (_: Exception) {
        }
        try {
            current.delete()
        } catch (_: Exception) {
        }
    }
}
