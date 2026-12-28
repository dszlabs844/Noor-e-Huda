package com.example.core

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * Offline Text-to-Speech recitation helper for Quran ayat and Duas.
 * Attempts Arabic voice first, gracefully falling back to English translation if Arabic TTS data is absent.
 * Emits natural-completion callbacks on the main thread to power continuous ayah auto-play.
 */
class TtsAudioHelper(context: Context) {

    private var tts: TextToSpeech? = null
    private var isReady = false
    private val mainHandler = Handler(Looper.getMainLooper())
    private var onCompletedCallback: ((String) -> Unit)? = null
    @Volatile
    private var stopRequested = false

    private val _playingKey = MutableStateFlow<String?>(null)
    val playingKey: StateFlow<String?> = _playingKey.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isReady = true
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit

                    override fun onDone(utteranceId: String?) {
                        if (utteranceId == null) return
                        mainHandler.post {
                            if (_playingKey.value == utteranceId) {
                                _playingKey.value = null
                                if (!stopRequested) {
                                    onCompletedCallback?.invoke(utteranceId)
                                }
                            }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        mainHandler.post {
                            if (_playingKey.value == utteranceId) {
                                _playingKey.value = null
                            }
                        }
                    }
                })
            }
        }
    }

    fun setOnUtteranceCompleted(callback: ((String) -> Unit)?) {
        onCompletedCallback = callback
    }

    fun togglePlay(key: String, arabicText: String, fallbackEnglish: String) {
        if (_playingKey.value == key) {
            stop()
            return
        }
        play(key, arabicText, fallbackEnglish)
    }

    fun play(key: String, arabicText: String, fallbackEnglish: String) {
        val engine = tts ?: return
        if (!isReady) return
        stopRequested = false

        val arResult = engine.setLanguage(Locale.forLanguageTag("ar"))
        val textToSpeak = if (arResult != TextToSpeech.LANG_MISSING_DATA &&
            arResult != TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            engine.setSpeechRate(0.85f)
            arabicText
        } else {
            engine.setLanguage(Locale.ENGLISH)
            engine.setSpeechRate(0.95f)
            fallbackEnglish.ifBlank { arabicText }
        }
        _playingKey.value = key
        engine.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, key)
    }

    fun stop() {
        stopRequested = true
        onCompletedCallback = null
        mainHandler.removeCallbacksAndMessages(null)
        runCatching { tts?.stop() }
        _playingKey.value = null
    }

    fun shutdown() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
    }
}
