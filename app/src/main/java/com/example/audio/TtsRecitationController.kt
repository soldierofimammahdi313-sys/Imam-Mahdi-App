package com.example.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class RecitationState(
    val isPlaying: Boolean = false,
    val currentTitle: String = "",
    val activeAyahIndex: Int = -1,
    val playbackSpeed: Float = 1.0f,
    val isReady: Boolean = false
)

class TtsRecitationController(context: Context) {

    private var tts: TextToSpeech? = null
    private val _state = MutableStateFlow(RecitationState())
    val state: StateFlow<RecitationState> = _state.asStateFlow()

    private var queuedTexts: List<Pair<Int, String>> = emptyList()
    private var currentPos: Int = 0
    private var currentLocale: Locale = Locale.forLanguageTag("ar-SA")

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                _state.value = _state.value.copy(isReady = true)
            }
        }
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                if (_state.value.isPlaying) {
                    currentPos++
                    if (currentPos < queuedTexts.size) {
                        speakCurrent()
                    } else {
                        _state.value = _state.value.copy(isPlaying = false, activeAyahIndex = -1)
                    }
                }
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _state.value = _state.value.copy(isPlaying = false)
            }
        })
    }

    fun playSurahAyahs(title: String, items: List<Pair<Int, String>>, startIndex: Int = 0, languageTag: String = "ar") {
        if (items.isEmpty()) return
        queuedTexts = items
        currentPos = startIndex.coerceIn(0, items.lastIndex)
        currentLocale = when (languageTag) {
            "ur" -> Locale.forLanguageTag("ur-PK")
            "fa" -> Locale.forLanguageTag("fa-IR")
            "en" -> Locale.US
            else -> Locale.forLanguageTag("ar-SA")
        }
        _state.value = _state.value.copy(
            isPlaying = true,
            currentTitle = title,
            activeAyahIndex = items[currentPos].first
        )
        speakCurrent()
    }

    private fun speakCurrent() {
        val engine = tts ?: return
        if (currentPos !in queuedTexts.indices) return
        val (ayahNum, text) = queuedTexts[currentPos]
        _state.value = _state.value.copy(activeAyahIndex = ayahNum, isPlaying = true)
        val res = engine.setLanguage(currentLocale)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale.US)
        }
        engine.setSpeechRate(_state.value.playbackSpeed)
        val params = Bundle()
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, "ayah_$ayahNum")
    }

    fun togglePlayPause() {
        val s = _state.value
        if (s.isPlaying) {
            tts?.stop()
            _state.value = s.copy(isPlaying = false)
        } else if (queuedTexts.isNotEmpty()) {
            _state.value = s.copy(isPlaying = true)
            speakCurrent()
        }
    }

    fun cycleSpeed() {
        val next = when (_state.value.playbackSpeed) {
            0.75f -> 1.0f
            1.0f -> 1.25f
            else -> 0.75f
        }
        _state.value = _state.value.copy(playbackSpeed = next)
        tts?.setSpeechRate(next)
    }

    fun stop() {
        tts?.stop()
        _state.value = _state.value.copy(isPlaying = false, activeAyahIndex = -1)
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
