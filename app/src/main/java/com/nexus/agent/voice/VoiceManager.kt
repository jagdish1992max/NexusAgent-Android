package com.nexus.agent.voice

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.nexus.agent.data.AgentConfig
import com.nexus.agent.data.VoiceEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class VoiceManager(private val context: Context) : TextToSpeech.OnInitListener {

    private val _isListening = MutableStateFlow(false)
    val isListening = _isListening.asStateFlow()

    private val _partialText = MutableStateFlow("")
    val partialText = _partialText.asStateFlow()

    private val _voiceError = MutableStateFlow<String?>(null)
    val voiceError = _voiceError.asStateFlow()

    private val _ttsStatus = MutableStateFlow<String?>(null)
    val ttsStatus = _ttsStatus.asStateFlow()

    private val mainHandler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val geminiTtsClient = GeminiTtsClient()

    private var speechRecognizer: SpeechRecognizer? = null
    private var pendingStartRunnable: Runnable? = null
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var ttsReady = false
    private var activeSpeakJob: Job? = null
    private var activeAudioTrack: AudioTrack? = null
    private var activeSystemTtsDone: (() -> Unit)? = null

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true
            tts?.language = Locale.forLanguageTag("en-IN")
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    mainHandler.post {
                        _ttsStatus.value = null
                        val cb = activeSystemTtsDone
                        activeSystemTtsDone = null
                        cb?.invoke()
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    mainHandler.post {
                        _ttsStatus.value = null
                        val cb = activeSystemTtsDone
                        activeSystemTtsDone = null
                        cb?.invoke()
                    }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    mainHandler.post {
                        _ttsStatus.value = null
                        val cb = activeSystemTtsDone
                        activeSystemTtsDone = null
                        cb?.invoke()
                    }
                }
            })
        }
    }

    fun startListening(
        languageTag: String,
        onFinalResult: (String) -> Unit,
        onListeningError: ((Int, String) -> Unit)? = null,
        onNeedSystemDialogFallback: (() -> Unit)? = null,
        allowSystemDialogFallback: Boolean = true
    ) {
        mainHandler.post {
            if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                _voiceError.value = "Headless SpeechRecognizer unavailable — opening system voice dialog."
                if (allowSystemDialogFallback) onNeedSystemDialogFallback?.invoke()
                else onListeningError?.invoke(SpeechRecognizer.ERROR_SERVER, _voiceError.value.orEmpty())
                return@post
            }

            destroyRecognizerInternal()
            _voiceError.value = null
            _partialText.value = ""

            val startTask = Runnable {
                try {
                    val recognizer = SpeechRecognizer.createSpeechRecognizer(context.applicationContext)
                    speechRecognizer = recognizer

                    recognizer.setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            _isListening.value = true
                            _voiceError.value = null
                        }

                        override fun onBeginningOfSpeech() {}
                        override fun onRmsChanged(rmsdB: Float) {}
                        override fun onBufferReceived(buffer: ByteArray?) {}

                        override fun onEndOfSpeech() {
                            _isListening.value = false
                        }

                        override fun onError(error: Int) {
                            _isListening.value = false
                            val msg = when (error) {
                                SpeechRecognizer.ERROR_AUDIO -> "Mic audio error"
                                SpeechRecognizer.ERROR_CLIENT -> "Speech service client error"
                                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Mic permission required"
                                SpeechRecognizer.ERROR_NETWORK,
                                SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Voice network error"
                                SpeechRecognizer.ERROR_NO_MATCH -> "Kuch sunai nahi diya, dobara bolein"
                                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer busy, retrying..."
                                SpeechRecognizer.ERROR_SERVER -> "Speech server error"
                                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Awaaz nahi aayi (timeout)"
                                else -> "Voice input error ($error)"
                            }
                            _voiceError.value = msg
                            destroyRecognizerInternal()
                            if (error == SpeechRecognizer.ERROR_CLIENT && allowSystemDialogFallback && onNeedSystemDialogFallback != null) {
                                onNeedSystemDialogFallback.invoke()
                            } else {
                                onListeningError?.invoke(error, msg)
                            }
                        }

                        override fun onResults(results: Bundle?) {
                            _isListening.value = false
                            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            val text = matches?.firstOrNull().orEmpty().trim()
                            _partialText.value = ""
                            destroyRecognizerInternal()
                            if (text.isNotEmpty()) {
                                onFinalResult(text)
                            } else {
                                onListeningError?.invoke(SpeechRecognizer.ERROR_NO_MATCH, "Empty speech result")
                            }
                        }

                        override fun onPartialResults(partialResults: Bundle?) {
                            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            _partialText.value = matches?.firstOrNull().orEmpty()
                        }

                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    })

                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
                        putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
                        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 1500L)
                        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2200L)
                        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1800L)
                    }

                    _isListening.value = true
                    recognizer.startListening(intent)
                } catch (e: Exception) {
                    _isListening.value = false
                    _voiceError.value = "Voice init error: ${e.message}"
                    if (allowSystemDialogFallback) onNeedSystemDialogFallback?.invoke()
                    else onListeningError?.invoke(SpeechRecognizer.ERROR_CLIENT, _voiceError.value.orEmpty())
                }
            }

            pendingStartRunnable = startTask
            mainHandler.postDelayed(startTask, 150L)
        }
    }

    fun stopListening() {
        mainHandler.post {
            _isListening.value = false
            _partialText.value = ""
            destroyRecognizerInternal()
        }
    }

    private fun destroyRecognizerInternal() {
        pendingStartRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingStartRunnable = null
        try {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        }
        speechRecognizer = null
    }

    fun clearError() {
        _voiceError.value = null
    }

    fun setError(message: String?) {
        _voiceError.value = message
    }

    fun speak(text: String, config: AgentConfig, onDone: (() -> Unit)? = null) {
        val clean = text.trim()
        if (clean.isBlank()) {
            onDone?.invoke()
            return
        }
        stopSpeaking()

        if (config.voiceEngine == VoiceEngine.GEMINI_CLOUD_TTS && config.geminiApiKey.isNotBlank()) {
            activeSpeakJob = scope.launch {
                try {
                    _ttsStatus.value = "Synthesizing ${config.geminiVoiceName} voice..."
                    val clip = geminiTtsClient.synthesize(
                        apiKey = config.geminiApiKey,
                        ttsModel = config.geminiTtsModel,
                        voiceName = config.geminiVoiceName,
                        text = clean
                    )
                    _ttsStatus.value = "Speaking (${config.geminiVoiceName})"
                    playPcm(clip)
                    _ttsStatus.value = null
                    withContext(Dispatchers.Main) {
                        onDone?.invoke()
                    }
                } catch (e: Exception) {
                    _ttsStatus.value = "Cloud TTS fallback (${e.message?.take(50)})"
                    withContext(Dispatchers.Main) {
                        speakSystemTts(clean, config, onDone)
                    }
                }
            }
        } else {
            mainHandler.post {
                speakSystemTts(clean, config, onDone)
            }
        }
    }

    private fun playPcm(clip: PcmAudioClip) {
        if (clip.pcmBytes.isEmpty()) return
        val minBuf = AudioTrack.getMinBufferSize(
            clip.sampleRateHz,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(clip.sampleRateHz)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        activeAudioTrack = track
        try {
            track.play()
            var offset = 0
            while (offset < clip.pcmBytes.size && activeAudioTrack === track) {
                val len = (clip.pcmBytes.size - offset).coerceAtMost(minBuf)
                val written = track.write(clip.pcmBytes, offset, len)
                if (written <= 0) break
                offset += written
            }
            track.stop()
        } finally {
            try {
                track.release()
            } catch (_: Exception) {
            }
            if (activeAudioTrack === track) {
                activeAudioTrack = null
            }
        }
    }

    private fun speakSystemTts(text: String, config: AgentConfig, onDone: (() -> Unit)?) {
        if (!ttsReady) {
            _ttsStatus.value = null
            onDone?.invoke()
            return
        }
        val locale = Locale.forLanguageTag(config.voiceLanguage)
        val languageAvailability = tts?.setLanguage(locale) ?: TextToSpeech.LANG_NOT_SUPPORTED
        if (languageAvailability == TextToSpeech.LANG_NOT_SUPPORTED ||
            languageAvailability == TextToSpeech.LANG_MISSING_DATA
        ) {
            _voiceError.value = "System TTS voice for ${config.voiceLanguage} is not installed. Choose another locale or install its voice in Android settings."
            _ttsStatus.value = null
            onDone?.invoke()
            return
        }
        _voiceError.value = null
        tts?.setPitch(config.systemVoicePitch)
        tts?.setSpeechRate(config.systemVoiceSpeed)
        pickPreferredMaleVoice(locale)?.let { voice ->
            tts?.voice = voice
        }
        activeSystemTtsDone = onDone
        _ttsStatus.value = "Speaking (System)"
        val utteranceId = "nexus_${System.currentTimeMillis()}"
        val speakResult = tts?.speak(text.take(450), TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            ?: TextToSpeech.ERROR
        if (speakResult != TextToSpeech.SUCCESS) {
            _ttsStatus.value = null
            val cb = activeSystemTtsDone
            activeSystemTtsDone = null
            cb?.invoke()
        }
    }

    private fun pickPreferredMaleVoice(locale: Locale): Voice? {
        val voices = try {
            tts?.voices.orEmpty()
        } catch (_: Exception) {
            emptySet()
        }
        val langMatch = voices.filter { it.locale.language == locale.language && !it.isNetworkConnectionRequired }
        val pool = langMatch.ifEmpty { voices.filter { it.locale.language == locale.language } }
        return pool.firstOrNull { v ->
            val n = v.name.lowercase()
            n.contains("male") || n.contains("-end-") || n.contains("-ene-") ||
                n.contains("-hid-") || n.contains("-enm-") || n.contains("-ind-x-end")
        } ?: pool.firstOrNull()
    }

    fun stopSpeaking() {
        activeSpeakJob?.cancel()
        activeSpeakJob = null
        activeSystemTtsDone = null
        activeAudioTrack?.let { track ->
            activeAudioTrack = null
            try {
                track.pause()
                track.flush()
                track.release()
            } catch (_: Exception) {
            }
        }
        tts?.stop()
        _ttsStatus.value = null
    }

    fun release() {
        stopListening()
        stopSpeaking()
        scope.cancel()
        tts?.shutdown()
        tts = null
    }
}
