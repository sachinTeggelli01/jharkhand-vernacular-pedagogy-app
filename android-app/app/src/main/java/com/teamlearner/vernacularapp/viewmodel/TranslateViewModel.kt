package com.teamlearner.vernacularapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.teamlearner.vernacularapp.data.local.TranslationEntity
import com.teamlearner.vernacularapp.data.repository.OfflineRepository
import com.teamlearner.vernacularapp.engine.ScriptDetector
import com.teamlearner.vernacularapp.model.JharkhandPhraseJsonItem
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.model.TribalScriptMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TranslateUiState(
    val inputText: String = "",
    val translatedText: String = "",
    val ttsDevanagariText: String = "",
    val phoneticGuide: String = "",
    val sourceLang: SupportedLanguage = SupportedLanguage.HINDI,
    val targetLang: SupportedLanguage = SupportedLanguage.SANTALI,
    val scriptMode: TribalScriptMode = TribalScriptMode.DEVANAGARI,
    val engineUsed: String = "",
    val usedCustomTeacherWord: Boolean = false,
    val isMlKitModelMissing: Boolean = false,
    val isTranslating: Boolean = false,
    val isDownloadingPacks: Boolean = false,
    val isSlowTts: Boolean = false,
    val downloadedLangCodes: Set<String> = emptySet(),
    val quickPhrases: List<JharkhandPhraseJsonItem> = emptyList(),
    val recentHistory: List<TranslationEntity> = emptyList(),
    val savedWordbook: List<TranslationEntity> = emptyList(),
    val statusBanner: String? = null
) {
    val showDualScriptToggle: Boolean
        get() = sourceLang.supportsDualScript || targetLang.supportsDualScript
}

class TranslateViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = OfflineRepository.getInstance(application)

    private val _inputText = MutableStateFlow("")
    private val _translatedText = MutableStateFlow("")
    private val _ttsDeva = MutableStateFlow("")
    private val _phonetic = MutableStateFlow("")
    private val _sourceLang = MutableStateFlow(SupportedLanguage.HINDI)
    private val _targetLang = MutableStateFlow(SupportedLanguage.SANTALI)
    private val _scriptMode = MutableStateFlow(TribalScriptMode.DEVANAGARI)
    private val _autoDetect = MutableStateFlow(true)
    private val _engineUsed = MutableStateFlow("")
    private val _usedCustom = MutableStateFlow(false)
    private val _mlMissing = MutableStateFlow(false)
    private val _isTranslating = MutableStateFlow(false)
    private val _isDownloading = MutableStateFlow(false)
    private val _downloadedCodes = MutableStateFlow<Set<String>>(emptySet())
    private val _phrases = MutableStateFlow<List<JharkhandPhraseJsonItem>>(emptyList())
    private val _statusBanner = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TranslateUiState> = combine(
        combine(_inputText, _translatedText, _ttsDeva, _phonetic, _scriptMode) { inp, out, tts, pho, sm ->
            T5(inp, out, tts, pho, sm)
        },
        combine(_sourceLang, _targetLang, _engineUsed, _usedCustom, _mlMissing) { src, tgt, eng, cust, miss ->
            T5(src, tgt, eng, cust, miss)
        },
        combine(_isTranslating, _isDownloading, _downloadedCodes, _phrases, _statusBanner) { busy, dl, codes, ph, msg ->
            T5(busy, dl, codes, ph, msg)
        },
        combine(
            repository.observeRecentTranslations(),
            repository.observeSavedWordbook(),
            repository.ttsManager.isSlowMode
        ) { hist, wb, slow -> Triple(hist, wb, slow) }
    ) { a, b, c, d ->
        TranslateUiState(
            inputText = a.v1,
            translatedText = a.v2,
            ttsDevanagariText = a.v3,
            phoneticGuide = a.v4,
            scriptMode = a.v5,
            sourceLang = b.v1,
            targetLang = b.v2,
            engineUsed = b.v3,
            usedCustomTeacherWord = b.v4,
            isMlKitModelMissing = b.v5,
            isTranslating = c.v1,
            isDownloadingPacks = c.v2,
            downloadedLangCodes = c.v3,
            quickPhrases = c.v4,
            statusBanner = c.v5,
            recentHistory = d.first,
            savedWordbook = d.second,
            isSlowTts = d.third
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TranslateUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            _phrases.value = repository.getCuratedPhrases().take(8)
            refreshDownloadedPacks()
        }
        viewModelScope.launch {
            repository.observeProfile().collect { profile ->
                if (profile != null) {
                    _scriptMode.value = TribalScriptMode.fromCode(profile.tribalScriptMode)
                    if (_inputText.value.isBlank()) {
                        _sourceLang.value = SupportedLanguage.fromCode(profile.sourceLang)
                        _targetLang.value = SupportedLanguage.fromCode(profile.motherTongue)
                    }
                }
            }
        }
    }

    fun refreshDownloadedPacks() {
        viewModelScope.launch {
            val statuses = repository.getLanguagePackStatuses()
            _downloadedCodes.value = statuses.filter { it.isDownloaded }.map { it.language.code }.toSet()
        }
    }

    fun onInputTextChanged(text: String) {
        _inputText.value = text
        _statusBanner.value = null
        if (_autoDetect.value && text.trim().length >= 2) {
            _sourceLang.value = ScriptDetector.detectLanguage(text, preferredDevanagari = _sourceLang.value)
        }
    }

    fun setSourceLang(lang: SupportedLanguage) {
        _sourceLang.value = lang
        _autoDetect.value = false
    }

    fun setTargetLang(lang: SupportedLanguage) {
        _targetLang.value = lang
        viewModelScope.launch { repository.updateLanguagePair(_sourceLang.value, lang) }
        if (_inputText.value.isNotBlank()) translateNow(autoSpeak = false)
    }

    fun swapLanguages() {
        val oldSrc = _sourceLang.value
        val oldTgt = _targetLang.value
        _sourceLang.value = oldTgt
        _targetLang.value = oldSrc
        _autoDetect.value = false
        if (_translatedText.value.isNotBlank()) {
            _inputText.value = _translatedText.value
            _translatedText.value = ""
        }
    }

    fun toggleTribalScriptMode() {
        val next = if (_scriptMode.value == TribalScriptMode.DEVANAGARI) {
            TribalScriptMode.NATIVE_SCRIPT
        } else TribalScriptMode.DEVANAGARI
        _scriptMode.value = next
        viewModelScope.launch { repository.updateTribalScriptMode(next) }
        if (_inputText.value.isNotBlank()) translateNow(autoSpeak = false)
    }

    fun applyQuickPhrase(phrase: JharkhandPhraseJsonItem) {
        val src = if (_sourceLang.value == SupportedLanguage.ENGLISH) {
            SupportedLanguage.ENGLISH
        } else SupportedLanguage.HINDI
        _sourceLang.value = src
        _inputText.value = if (src == SupportedLanguage.ENGLISH) phrase.en else phrase.hi
        translateNow(autoSpeak = true)
    }

    fun applyScannedText(text: String, detectedLang: SupportedLanguage) {
        _sourceLang.value = detectedLang
        _inputText.value = text
        translateNow(autoSpeak = false)
    }

    fun translateNow(autoSpeak: Boolean = false) {
        val query = _inputText.value.trim()
        if (query.isEmpty()) return
        val src = if (_autoDetect.value) {
            ScriptDetector.detectLanguage(query, preferredDevanagari = _sourceLang.value)
        } else _sourceLang.value
        _sourceLang.value = src
        val tgt = _targetLang.value
        val mode = _scriptMode.value

        viewModelScope.launch {
            _isTranslating.value = true
            _statusBanner.value = null
            val res = repository.translateAndSave(query, src, tgt, mode)
            _translatedText.value = res.translatedText
            _ttsDeva.value = res.ttsDevanagariText
            _phonetic.value = res.phoneticGuide
            _engineUsed.value = res.engineUsed
            _usedCustom.value = res.usedCustomTeacherWord
            _mlMissing.value = res.isMlKitModelMissing
            _isTranslating.value = false

            if (autoSpeak && res.translatedText.isNotBlank()) {
                repository.ttsManager.speak(
                    text = res.translatedText,
                    language = tgt,
                    devanagariPhoneticOverride = res.ttsDevanagariText
                )
            }
        }
    }

    fun downloadMissingPacksForCurrentPair() {
        if (_isDownloading.value) return
        val src = _sourceLang.value
        val tgt = _targetLang.value
        viewModelScope.launch {
            _isDownloading.value = true
            _statusBanner.value = "Downloading ~30 MB offline ML Kit pack..."
            val r1 = repository.downloadLanguagePack(src)
            val r2 = repository.downloadLanguagePack(tgt)
            _isDownloading.value = false
            refreshDownloadedPacks()
            if (r1.isSuccess && r2.isSuccess) {
                _mlMissing.value = false
                _statusBanner.value = "Offline pack ready! Re-translating on-device..."
                translateNow(autoSpeak = false)
            } else {
                _statusBanner.value = "No internet right now — Built-in Glossary & Tribal Engine still work 100% offline!"
            }
        }
    }

    fun speakSource() {
        val text = _inputText.value.trim()
        if (text.isNotEmpty()) {
            repository.ttsManager.speak(text, _sourceLang.value, text)
        }
    }

    fun speakTarget() {
        val text = _translatedText.value.trim()
        if (text.isNotEmpty()) {
            repository.ttsManager.speak(text, _targetLang.value, _ttsDeva.value)
        }
    }

    fun speakHistoryItem(item: TranslationEntity) {
        repository.ttsManager.speak(
            text = item.targetText,
            language = SupportedLanguage.fromCode(item.targetLang),
            devanagariPhoneticOverride = item.targetDevaTts.ifBlank { item.targetText }
        )
    }

    fun toggleTtsSpeed() = repository.ttsManager.toggleSlowMode()

    fun toggleWordbook(entity: TranslationEntity) {
        viewModelScope.launch { repository.toggleWordbook(entity.transId, !entity.isSavedWordbook) }
    }

    fun deleteHistoryItem(transId: Long) {
        viewModelScope.launch { repository.deleteTranslation(transId) }
    }

    fun clearInput() {
        _inputText.value = ""
        _translatedText.value = ""
        _ttsDeva.value = ""
        _phonetic.value = ""
        _engineUsed.value = ""
        _usedCustom.value = false
        _mlMissing.value = false
        _statusBanner.value = null
    }

    private data class T5<A, B, C, D, E>(val v1: A, val v2: B, val v3: C, val v4: D, val v5: E)
}
