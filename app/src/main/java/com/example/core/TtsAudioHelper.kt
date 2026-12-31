package com.example.core

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

sealed interface AudioPlaybackState {
    data object Idle : AudioPlaybackState
    data class Loading(val key: String) : AudioPlaybackState
    data class Playing(val key: String) : AudioPlaybackState
    data class Paused(val key: String) : AudioPlaybackState
    data class Error(val message: String) : AudioPlaybackState
}

/**
 * Offline Text-to-Speech recitation helper for Quran ayat and Duas.
 * - Uses explicit SPEECH AudioAttributes (no distorting filters altering recitation).
 * - Enforces single-instance playback with AudioFocus (phone calls / other apps).
 * - Stops/pauses automatically when headphones or Bluetooth audio disconnect (BECOMING_NOISY).
 * - Exposes Loading, Playing, Paused, and Error states while keeping playingKey backwards compatible.
 * - Note: Android TextToSpeech does not support millisecond seeking or streamed MP3 buffering.
 */
class TtsAudioHelper(context: Context) {

    private data class PendingUtterance(
        val key: String,
        val arabicText: String,
        val fallbackEnglish: String
    )

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private val speechAudioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private var tts: TextToSpeech? = null
    @Volatile
    private var isReady = false
    @Volatile
    private var initFailed = false
    @Volatile
    private var onCompletedCallback: ((String) -> Unit)? = null
    @Volatile
    private var stopRequested = false
    @Volatile
    private var pausedByTransientFocusLoss = false

    private var lastUtterance: PendingUtterance? = null
    private var pendingStartUtterance: PendingUtterance? = null

    private var focusRequest: AudioFocusRequest? = null
    private var hasAudioFocus = false
    private var noisyReceiverRegistered = false

    private val _playingKey = MutableStateFlow<String?>(null)
    val playingKey: StateFlow<String?> = _playingKey.asStateFlow()

    private val _playbackState = MutableStateFlow<AudioPlaybackState>(AudioPlaybackState.Idle)
    val playbackState: StateFlow<AudioPlaybackState> = _playbackState.asStateFlow()

    private val becomingNoisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                mainHandler.post { pause() }
            }
        }
    }

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        mainHandler.post {
            when (focusChange) {
                AudioManager.AUDIOFOCUS_LOSS -> {
                    pausedByTransientFocusLoss = false
                    stop()
                }
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                    if (_playingKey.value != null) {
                        pausedByTransientFocusLoss = true
                        pauseInternal(keepFocus = true)
                    }
                }
                AudioManager.AUDIOFOCUS_GAIN -> {
                    if (pausedByTransientFocusLoss) {
                        pausedByTransientFocusLoss = false
                        resume()
                    }
                }
            }
        }
    }

    init {
        initTtsEngine()
    }

    private fun initTtsEngine() {
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                mainHandler.post {
                    if (status == TextToSpeech.SUCCESS) {
                        isReady = true
                        initFailed = false
                        tts?.setAudioAttributes(speechAudioAttributes)
                        tts?.setPitch(1.0f)
                        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                if (utteranceId == null) return
                                mainHandler.post {
                                    if (_playingKey.value == utteranceId) {
                                        _playbackState.value = AudioPlaybackState.Playing(utteranceId)
                                    }
                                }
                            }

                            override fun onDone(utteranceId: String?) {
                                if (utteranceId == null) return
                                mainHandler.post {
                                    if (_playingKey.value == utteranceId) {
                                        val shouldAdvance = !stopRequested
                                        _playingKey.value = null
                                        if (shouldAdvance) {
                                            val next = onCompletedCallback
                                            if (next != null) {
                                                _playbackState.value = AudioPlaybackState.Idle
                                                next.invoke(utteranceId)
                                            } else {
                                                abandonFocusAndUnregisterNoisy()
                                                _playbackState.value = AudioPlaybackState.Idle
                                            }
                                        } else {
                                            abandonFocusAndUnregisterNoisy()
                                            _playbackState.value = AudioPlaybackState.Idle
                                        }
                                    }
                                }
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                handleUtteranceError(utteranceId, "Audio playback failed on this device.")
                            }

                            override fun onError(utteranceId: String?, errorCode: Int) {
                                handleUtteranceError(utteranceId, "Audio playback error (code $errorCode).")
                            }
                        })

                        pendingStartUtterance?.let { queued ->
                            pendingStartUtterance = null
                            speakInternal(queued)
                        }
                    } else {
                        isReady = false
                        initFailed = true
                        pendingStartUtterance = null
                        _playingKey.value = null
                        _playbackState.value = AudioPlaybackState.Error(
                            "Speech engine is unavailable on this device."
                        )
                    }
                }
            }
        }.onFailure {
            initFailed = true
            _playbackState.value = AudioPlaybackState.Error("Unable to initialize speech engine.")
        }
    }

    private fun handleUtteranceError(utteranceId: String?, message: String) {
        mainHandler.post {
            if (_playingKey.value == utteranceId) {
                _playingKey.value = null
                abandonFocusAndUnregisterNoisy()
                _playbackState.value = AudioPlaybackState.Error(message)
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
        val utterance = PendingUtterance(key, arabicText, fallbackEnglish)
        lastUtterance = utterance
        stopRequested = false
        pausedByTransientFocusLoss = false

        if (initFailed || tts == null) {
            _playbackState.value = AudioPlaybackState.Error("Speech engine is unavailable on this device.")
            return
        }
        if (!isReady) {
            pendingStartUtterance = utterance
            _playbackState.value = AudioPlaybackState.Loading(key)
            return
        }
        speakInternal(utterance)
    }

    private fun speakInternal(utterance: PendingUtterance) {
        val engine = tts ?: return
        if (!requestAudioFocus()) {
            _playingKey.value = null
            _playbackState.value = AudioPlaybackState.Error("Audio focus denied (another call or app is active).")
            return
        }
        registerNoisyReceiverIfNeeded()

        val arResult = runCatching {
            engine.setLanguage(Locale.forLanguageTag("ar"))
        }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)

        val textToSpeak = if (arResult != TextToSpeech.LANG_MISSING_DATA &&
            arResult != TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            engine.setSpeechRate(0.85f)
            utterance.arabicText
        } else {
            engine.setLanguage(Locale.ENGLISH)
            engine.setSpeechRate(0.95f)
            utterance.fallbackEnglish.ifBlank { utterance.arabicText }
        }

        _playingKey.value = utterance.key
        _playbackState.value = AudioPlaybackState.Loading(utterance.key)

        val status = runCatching {
            engine.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, utterance.key)
        }.getOrDefault(TextToSpeech.ERROR)

        if (status == TextToSpeech.ERROR) {
            _playingKey.value = null
            abandonFocusAndUnregisterNoisy()
            _playbackState.value = AudioPlaybackState.Error("Unable to start recitation audio.")
        }
    }

    fun pause() {
        pausedByTransientFocusLoss = false
        pauseInternal(keepFocus = false)
    }

    private fun pauseInternal(keepFocus: Boolean) {
        val activeKey = _playingKey.value ?: return
        stopRequested = true
        mainHandler.removeCallbacksAndMessages(null)
        runCatching { tts?.stop() }
        _playingKey.value = null
        _playbackState.value = AudioPlaybackState.Paused(activeKey)
        if (!keepFocus) {
            abandonFocusAndUnregisterNoisy()
        }
    }

    fun resume() {
        val saved = lastUtterance ?: return
        if (_playingKey.value != null) return
        stopRequested = false
        pausedByTransientFocusLoss = false
        if (isReady && tts != null) {
            speakInternal(saved)
        }
    }

    fun stop() {
        stopRequested = true
        pausedByTransientFocusLoss = false
        pendingStartUtterance = null
        onCompletedCallback = null
        mainHandler.removeCallbacksAndMessages(null)
        runCatching { tts?.stop() }
        _playingKey.value = null
        _playbackState.value = AudioPlaybackState.Idle
        abandonFocusAndUnregisterNoisy()
    }

    fun shutdown() {
        stop()
        lastUtterance = null
        isReady = false
        runCatching { tts?.shutdown() }
        tts = null
    }

    private fun requestAudioFocus(): Boolean {
        val am = audioManager ?: return true
        if (hasAudioFocus) return true
        val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(speechAudioAttributes)
                .setAcceptsDelayedFocusGain(false)
                .setOnAudioFocusChangeListener(focusChangeListener)
                .build()
                .also { focusRequest = it }
            am.requestAudioFocus(req)
        } else {
            @Suppress("DEPRECATION")
            am.requestAudioFocus(
                focusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
            )
        }
        hasAudioFocus = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        return hasAudioFocus
    }

    private fun abandonFocusAndUnregisterNoisy() {
        if (noisyReceiverRegistered) {
            runCatching { appContext.unregisterReceiver(becomingNoisyReceiver) }
            noisyReceiverRegistered = false
        }
        val am = audioManager ?: return
        if (!hasAudioFocus) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { am.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(focusChangeListener)
            }
        }
        hasAudioFocus = false
    }

    private fun registerNoisyReceiverIfNeeded() {
        if (noisyReceiverRegistered) return
        runCatching {
            val filter = IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
            ContextCompat.registerReceiver(
                appContext,
                becomingNoisyReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            noisyReceiverRegistered = true
        }
    }
}
