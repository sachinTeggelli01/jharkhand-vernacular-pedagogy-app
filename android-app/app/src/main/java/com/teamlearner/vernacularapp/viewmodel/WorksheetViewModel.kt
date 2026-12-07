package com.teamlearner.vernacularapp.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.teamlearner.vernacularapp.data.repository.OfflineRepository
import com.teamlearner.vernacularapp.engine.ScriptDetector
import com.teamlearner.vernacularapp.model.DifficultyLevel
import com.teamlearner.vernacularapp.model.GradeScoreResult
import com.teamlearner.vernacularapp.model.JharkhandPackTemplate
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.model.TopicPictureChip
import com.teamlearner.vernacularapp.model.TribalScriptMode
import com.teamlearner.vernacularapp.model.WorksheetData
import com.teamlearner.vernacularapp.model.WorksheetDisplayMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WorksheetCreatorUiState(
    val inputText: String = "",
    val sourceLang: SupportedLanguage = SupportedLanguage.HINDI,
    val targetLang: SupportedLanguage = SupportedLanguage.SANTALI,
    val scriptMode: TribalScriptMode = TribalScriptMode.DEVANAGARI,
    val autoDetectSource: Boolean = true,
    val grade: Int = 3,
    val difficulty: DifficultyLevel = DifficultyLevel.MEDIUM,
    val topicChips: List<TopicPictureChip> = emptyList(),
    val bundledPacks: List<JharkhandPackTemplate> = emptyList(),
    val downloadedLangCodes: Set<String> = emptySet(),
    val isGenerating: Boolean = false,
    val errorMessage: String? = null
)

data class WorksheetPlayUiState(
    val sheetId: Long = 0L,
    val worksheet: WorksheetData? = null,
    val isFavorite: Boolean = false,
    val isTeacherMode: Boolean = false,
    val isSlowTts: Boolean = false,
    val scriptMode: TribalScriptMode = TribalScriptMode.DEVANAGARI,
    val displayMode: WorksheetDisplayMode = WorksheetDisplayMode.BILINGUAL,
    val mcqAnswers: Map<String, Int> = emptyMap(),
    val fillAnswers: Map<String, String> = emptyMap(),
    val selectedMatchLeftId: String? = null,
    val matchedPairIds: Set<String> = emptySet(),
    val matchWrongMessage: String? = null,
    val trueFalseAnswers: Map<String, Boolean> = emptyMap(),
    val scramblePickedIndices: Map<String, List<Int>> = emptyMap(),
    val gradeResult: GradeScoreResult? = null,
    val showConfettiDialog: Boolean = false,
    val isExportingPdf: Boolean = false,
    val toastMessage: String? = null
) {
    val progressFraction: Float
        get() {
            val ws = worksheet ?: return 0f
            val total = ws.mcqs.size + ws.fillBlanks.size + ws.matchPairs.size + ws.trueFalse.size + ws.wordScrambles.size
            if (total == 0) return 1f
            val answered = mcqAnswers.size + fillAnswers.size + matchedPairIds.size +
                trueFalseAnswers.size + scramblePickedIndices.count { it.value.isNotEmpty() }
            return (answered.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        }
}

class WorksheetViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = OfflineRepository.getInstance(application)

    private val _creatorState = MutableStateFlow(
        WorksheetCreatorUiState(topicChips = repository.getTopicPictureChips())
    )
    val creatorState: StateFlow<WorksheetCreatorUiState> = _creatorState.asStateFlow()

    private val _playState = MutableStateFlow(WorksheetPlayUiState())
    val playState: StateFlow<WorksheetPlayUiState> = _playState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            val packs = repository.getBundledPacks()
            _creatorState.update { it.copy(bundledPacks = packs) }
            refreshDownloadedPacks()
        }
        viewModelScope.launch {
            repository.observeProfile().collect { profile ->
                if (profile != null) {
                    val mode = TribalScriptMode.fromCode(profile.tribalScriptMode)
                    _creatorState.update { curr ->
                        if (curr.inputText.isBlank()) {
                            curr.copy(
                                sourceLang = SupportedLanguage.fromCode(profile.sourceLang),
                                targetLang = SupportedLanguage.fromCode(profile.motherTongue),
                                scriptMode = mode,
                                grade = profile.grade
                            )
                        } else curr.copy(scriptMode = mode)
                    }
                    _playState.update {
                        it.copy(
                            isTeacherMode = profile.role.equals("teacher", ignoreCase = true),
                            scriptMode = mode
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            repository.ttsManager.isSlowMode.collect { slow ->
                _playState.update { it.copy(isSlowTts = slow) }
            }
        }
    }

    fun refreshDownloadedPacks() {
        viewModelScope.launch {
            val codes = repository.getLanguagePackStatuses()
                .filter { it.isDownloaded }.map { it.language.code }.toSet()
            _creatorState.update { it.copy(downloadedLangCodes = codes) }
        }
    }

    fun onInputTextChanged(text: String) {
        _creatorState.update { st ->
            val detected = if (st.autoDetectSource && text.trim().length >= 2) {
                ScriptDetector.detectLanguage(text, preferredDevanagari = st.sourceLang)
            } else st.sourceLang
            st.copy(inputText = text, sourceLang = detected, errorMessage = null)
        }
    }

    fun applyScannedTextToCreator(text: String, detectedLang: SupportedLanguage) {
        _creatorState.update {
            it.copy(inputText = text, sourceLang = detectedLang, autoDetectSource = true, errorMessage = null)
        }
    }

    fun setCreatorSourceLang(lang: SupportedLanguage) {
        _creatorState.update { it.copy(sourceLang = lang, autoDetectSource = false) }
    }

    fun setCreatorTargetLang(lang: SupportedLanguage) {
        _creatorState.update { it.copy(targetLang = lang) }
    }

    fun swapCreatorLanguages() {
        _creatorState.update {
            it.copy(sourceLang = it.targetLang, targetLang = it.sourceLang, autoDetectSource = false)
        }
    }

    fun toggleScriptMode() {
        val next = if (_creatorState.value.scriptMode == TribalScriptMode.DEVANAGARI) {
            TribalScriptMode.NATIVE_SCRIPT
        } else TribalScriptMode.DEVANAGARI
        _creatorState.update { it.copy(scriptMode = next) }
        viewModelScope.launch { repository.updateTribalScriptMode(next) }
    }

    fun setGrade(grade: Int) {
        _creatorState.update { it.copy(grade = grade.coerceIn(1, 5)) }
    }

    fun setDifficulty(level: DifficultyLevel) {
        _creatorState.update { it.copy(difficulty = level) }
    }

    fun generateWorksheetFromInput(onCreated: (Long) -> Unit) {
        val st = _creatorState.value
        val text = st.inputText.trim()
        if (text.length < 2) {
            _creatorState.update { it.copy(errorMessage = "Tap any picture chip, speak, scan a textbook, or type a topic!") }
            return
        }
        if (st.isGenerating) return
        viewModelScope.launch {
            _creatorState.update { it.copy(isGenerating = true, errorMessage = null) }
            runCatching {
                repository.generateAndSaveWorksheet(
                    inputText = text,
                    sourceLang = st.sourceLang,
                    targetLang = st.targetLang,
                    scriptMode = st.scriptMode,
                    grade = st.grade,
                    difficulty = st.difficulty,
                    autoDetectSource = st.autoDetectSource
                )
            }.onSuccess { (sheetId, ws) ->
                _creatorState.update { it.copy(isGenerating = false) }
                setActiveWorksheet(sheetId, ws, isFavorite = false)
                onCreated(sheetId)
            }.onFailure { err ->
                _creatorState.update {
                    it.copy(isGenerating = false, errorMessage = err.message ?: "Could not generate worksheet.")
                }
            }
        }
    }

    fun generateFromPack(packId: String, onCreated: (Long) -> Unit) {
        val st = _creatorState.value
        if (st.isGenerating) return
        viewModelScope.launch {
            _creatorState.update { it.copy(isGenerating = true, errorMessage = null) }
            runCatching {
                repository.generatePackAndSave(
                    packId = packId,
                    sourceLang = st.sourceLang,
                    targetLang = st.targetLang,
                    scriptMode = st.scriptMode,
                    grade = st.grade,
                    difficulty = st.difficulty
                )
            }.onSuccess { (sheetId, ws) ->
                _creatorState.update { it.copy(isGenerating = false) }
                setActiveWorksheet(sheetId, ws, isFavorite = false)
                onCreated(sheetId)
            }.onFailure { err ->
                _creatorState.update {
                    it.copy(isGenerating = false, errorMessage = err.message ?: "Could not open pack.")
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Interactive Play Screen Actions
    // -------------------------------------------------------------------------

    fun loadWorksheetById(sheetId: Long) {
        if (_playState.value.sheetId == sheetId && _playState.value.worksheet != null) return
        viewModelScope.launch {
            val entity = repository.getWorksheetEntity(sheetId) ?: return@launch
            val parsed = repository.parseWorksheetJson(entity.worksheetJson) ?: return@launch
            setActiveWorksheet(entity.sheetId, parsed, entity.isFavorite)
        }
    }

    private fun setActiveWorksheet(sheetId: Long, ws: WorksheetData, isFavorite: Boolean) {
        _playState.update { prev ->
            WorksheetPlayUiState(
                sheetId = sheetId,
                worksheet = ws,
                isFavorite = isFavorite,
                isTeacherMode = prev.isTeacherMode,
                isSlowTts = prev.isSlowTts,
                scriptMode = TribalScriptMode.fromCode(ws.metadata.scriptMode),
                displayMode = WorksheetDisplayMode.BILINGUAL
            )
        }
    }

    fun setDisplayMode(mode: WorksheetDisplayMode) {
        _playState.update { it.copy(displayMode = mode) }
    }

    fun togglePlayScriptMode() {
        val ws = _playState.value.worksheet ?: return
        val next = if (_playState.value.scriptMode == TribalScriptMode.DEVANAGARI) {
            TribalScriptMode.NATIVE_SCRIPT
        } else TribalScriptMode.DEVANAGARI
        val src = SupportedLanguage.fromCode(ws.metadata.sourceLang)
        val tgt = SupportedLanguage.fromCode(ws.metadata.targetLang)
        viewModelScope.launch {
            repository.updateTribalScriptMode(next)
            val regenerated = repository.worksheetEngine.generateFromInput(
                rawInput = ws.lessonCard.summarySource.ifBlank { ws.metadata.titleSource },
                requestedSourceLang = src,
                targetLang = tgt,
                scriptMode = next,
                grade = ws.metadata.grade,
                difficulty = DifficultyLevel.fromCode(ws.metadata.difficulty),
                autoDetectSource = false
            )
            _playState.update { it.copy(worksheet = regenerated, scriptMode = next) }
        }
    }

    fun selectMcqOption(mcqId: String, index: Int) {
        if (_playState.value.gradeResult != null) return
        _playState.update { it.copy(mcqAnswers = it.mcqAnswers + (mcqId to index)) }
    }

    fun selectFillChip(fbId: String, word: String) {
        if (_playState.value.gradeResult != null) return
        _playState.update { it.copy(fillAnswers = it.fillAnswers + (fbId to word)) }
    }

    fun tapMatchLeft(pairId: String) {
        val st = _playState.value
        if (st.gradeResult != null || pairId in st.matchedPairIds) return
        _playState.update { it.copy(selectedMatchLeftId = pairId, matchWrongMessage = null) }
    }

    fun tapMatchRight(pairId: String) {
        val st = _playState.value
        if (st.gradeResult != null || pairId in st.matchedPairIds) return
        val left = st.selectedMatchLeftId ?: return
        if (left == pairId) {
            _playState.update {
                it.copy(matchedPairIds = it.matchedPairIds + pairId, selectedMatchLeftId = null, matchWrongMessage = null)
            }
        } else {
            _playState.update {
                it.copy(selectedMatchLeftId = null, matchWrongMessage = "Try another pair — you've got this! 🦉")
            }
        }
    }

    fun selectTrueFalse(tfId: String, value: Boolean) {
        if (_playState.value.gradeResult != null) return
        _playState.update { it.copy(trueFalseAnswers = it.trueFalseAnswers + (tfId to value)) }
    }

    fun tapScrambleTile(scrId: String, tileIndex: Int) {
        if (_playState.value.gradeResult != null) return
        _playState.update { st ->
            val current = st.scramblePickedIndices[scrId].orEmpty()
            val updated = if (tileIndex in current) current.filterNot { it == tileIndex } else current + tileIndex
            st.copy(scramblePickedIndices = st.scramblePickedIndices + (scrId to updated))
        }
    }

    fun clearScramble(scrId: String) {
        if (_playState.value.gradeResult != null) return
        _playState.update { it.copy(scramblePickedIndices = it.scramblePickedIndices - scrId) }
    }

    fun checkMyAnswers() {
        val st = _playState.value
        val ws = st.worksheet ?: return
        val assembled = ws.wordScrambles.associate { scr ->
            val picked = st.scramblePickedIndices[scr.id].orEmpty()
            scr.id to picked.mapNotNull { scr.scrambledTokens.getOrNull(it) }.joinToString("")
        }
        val result = repository.worksheetEngine.gradeWorksheet(
            worksheet = ws,
            mcqAnswers = st.mcqAnswers,
            fillAnswers = st.fillAnswers,
            matchedPairIds = st.matchedPairIds,
            trueFalseAnswers = st.trueFalseAnswers,
            scrambleAnswers = assembled
        )
        _playState.update { it.copy(gradeResult = result, showConfettiDialog = true) }
        viewModelScope.launch {
            if (st.sheetId > 0L) repository.recordWorksheetCompletion(st.sheetId, result)
            else repository.awardStars(result.starsEarned)
        }
    }

    fun dismissConfettiDialog() {
        _playState.update { it.copy(showConfettiDialog = false) }
    }

    fun resetAnswersForReplay() {
        _playState.update {
            it.copy(
                mcqAnswers = emptyMap(),
                fillAnswers = emptyMap(),
                selectedMatchLeftId = null,
                matchedPairIds = emptySet(),
                matchWrongMessage = null,
                trueFalseAnswers = emptyMap(),
                scramblePickedIndices = emptyMap(),
                gradeResult = null,
                showConfettiDialog = false
            )
        }
    }

    fun toggleFavorite() {
        val st = _playState.value
        if (st.sheetId <= 0L) return
        val next = !st.isFavorite
        _playState.update { it.copy(isFavorite = next) }
        viewModelScope.launch { repository.toggleWorksheetFavorite(st.sheetId, next) }
    }

    fun saveVocabToFlashcards() {
        val ws = _playState.value.worksheet ?: return
        viewModelScope.launch {
            val count = repository.saveWorksheetVocabAsFlashcards(ws)
            _playState.update { it.copy(toastMessage = "Saved $count flashcards to My Backpack! 🃏") }
        }
    }

    fun exportPdf(includeAnswerKey: Boolean, onShareReady: (Intent) -> Unit) {
        val st = _playState.value
        val ws = st.worksheet ?: return
        if (st.isExportingPdf) return
        viewModelScope.launch {
            _playState.update { it.copy(isExportingPdf = true) }
            val res = repository.exportWorksheetPdf(ws, st.displayMode, includeAnswerKey)
            _playState.update { it.copy(isExportingPdf = false) }
            res.onSuccess { exported ->
                _playState.update { it.copy(toastMessage = "A4 Offline PDF created!") }
                onShareReady(repository.createPdfShareIntent(exported.uri, ws.metadata.titleSource))
            }.onFailure { err ->
                _playState.update { it.copy(toastMessage = "PDF failed: ${err.message}") }
            }
        }
    }

    fun clearToast() {
        _playState.update { it.copy(toastMessage = null) }
    }

    fun speak(
        displayText: String,
        langCode: String,
        devaTtsOverride: String? = null,
        conceptId: String? = null
    ) {
        repository.ttsManager.speak(
            text = displayText,
            language = SupportedLanguage.fromCode(langCode),
            devanagariPhoneticOverride = devaTtsOverride,
            conceptId = conceptId
        )
    }

    fun toggleTtsSpeed() = repository.ttsManager.toggleSlowMode()
}
