package com.teamlearner.vernacularapp.util

import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.teamlearner.vernacularapp.model.SupportedLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

/**
 * 100% Offline Audio & TTS Engine engineered specifically for Jharkhand Tribal & Indic languages:
 *
 * 1. First checks for optional authentic bundled voice clips in `assets/audio/{lang}_{conceptId}.mp3`.
 * 2. For Santali (`sat`), Ho (`hoc`), and Mundari (`unr`), automatically routes their Devanagari
 *    phonetic spelling into Android's offline Hindi (`hi-IN`) TTS voice at Kid Speed
 *    (🐢 Slow 0.72x vs 🐇 Normal 0.95x) so every tribal word & question speaks out loud cleanly!
 * 3. For all 9 major languages, uses native BCP-47 locale with safe fallback.
 */
class OfflineTtsManager(private val context: Context) {

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isSlowMode = MutableStateFlow(false)
    val isSlowMode: StateFlow<Boolean> = _isSlowMode.asStateFlow()

    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _isSpeaking.value = false
                    }
                })
                _isReady.value = true
            }
        }
    }

    fun setSlowMode(slow: Boolean) {
        _isSlowMode.value = slow
        tts?.setSpeechRate(if (slow) SLOW_RATE else NORMAL_RATE)
    }

    fun toggleSlowMode() = setSlowMode(!_isSlowMode.value)

    /**
     * Speaks any word or sentence offline.
     * Pass [devanagariPhoneticOverride] whenever speaking Santali/Ho/Mundari text that may be
     * displayed in Ol Chiki or Warang Citi so `hi-IN` TTS pronounces it clearly!
     */
    fun speak(
        text: String,
        language: SupportedLanguage,
        devanagariPhoneticOverride: String? = null,
        conceptId: String? = null
    ) {
        stop()

        // 1. Check optional bundled voice recording `assets/audio/{lang}_{conceptId}.mp3`
        if (!conceptId.isNullOrBlank() && tryPlayBundledClip(language.code, conceptId)) {
            return
        }

        val engine = tts ?: return
        if (!_isReady.value) return

        val spokenText = if (language.isJharkhandTribal) {
            devanagariPhoneticOverride?.trim().takeUnless { it.isNullOrBlank() } ?: text.trim()
        } else {
            text.trim()
        }
        if (spokenText.isEmpty()) return

        // Route Santali, Ho, and Mundari cleanly through offline Hindi (`hi-IN`) TTS
        val targetLocale = if (language.isJharkhandTribal) {
            Locale.forLanguageTag("hi-IN")
        } else {
            language.toTtsLocale()
        }

        val avail = engine.setLanguage(targetLocale)
        if (avail == TextToSpeech.LANG_MISSING_DATA || avail == TextToSpeech.LANG_NOT_SUPPORTED) {
            val fallback = if (language == SupportedLanguage.ENGLISH) {
                Locale.forLanguageTag("en-IN")
            } else {
                Locale.forLanguageTag("hi-IN")
            }
            val fbAvail = engine.setLanguage(fallback)
            if (fbAvail == TextToSpeech.LANG_MISSING_DATA || fbAvail == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.language = Locale.getDefault()
            }
        }

        engine.setPitch(1.03f)
        engine.setSpeechRate(if (_isSlowMode.value) SLOW_RATE else NORMAL_RATE)
        engine.speak(spokenText, TextToSpeech.QUEUE_FLUSH, null, "birsa_${UUID.randomUUID()}")
    }

    private fun tryPlayBundledClip(langCode: String, conceptId: String): Boolean {
        val assetPath = "audio/${langCode}_${conceptId}.mp3"
        return runCatching {
            val afd = context.assets.openFd(assetPath)
            val mp = MediaPlayer()
            mediaPlayer = mp
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            mp.setOnCompletionListener {
                _isSpeaking.value = false
                runCatching { it.release() }
                mediaPlayer = null
            }
            mp.setOnErrorListener { player, _, _ ->
                _isSpeaking.value = false
                runCatching { player.release() }
                mediaPlayer = null
                true
            }
            mp.prepare()
            _isSpeaking.value = true
            mp.start()
            true
        }.getOrDefault(false)
    }

    fun stop() {
        runCatching { tts?.stop() }
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        _isSpeaking.value = false
    }

    fun shutdown() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
        _isReady.value = false
    }

    companion object {
        const val SLOW_RATE = 0.72f
        const val NORMAL_RATE = 0.95f
    }
}
