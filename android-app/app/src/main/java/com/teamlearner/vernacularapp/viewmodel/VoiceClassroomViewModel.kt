package com.teamlearner.vernacularapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.teamlearner.vernacularapp.data.repository.OfflineRepository
import com.teamlearner.vernacularapp.engine.DialogueTurn
import com.teamlearner.vernacularapp.engine.VoicePipelineManager
import com.teamlearner.vernacularapp.model.JharkhandPhraseJsonItem
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.model.TribalScriptMode
import com.teamlearner.vernacularapp.util.DeviceRamMonitor
import com.teamlearner.vernacularapp.util.NetworkStatusMonitor
import com.teamlearner.vernacularapp.util.RamSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StudentReplyChip(
    val id: String,
    val emoji: String,
    val satDeva: String,
    val satOlchiki: String,
    val hocDeva: String,
    val unrDeva: String,
    val meaningHi: String,
    val meaningEn: String
) {
    fun displayFor(lang: SupportedLanguage, mode: TribalScriptMode): String = when (lang) {
        SupportedLanguage.SANTALI -> if (mode == TribalScriptMode.NATIVE_SCRIPT) satOlchiki else satDeva
        SupportedLanguage.HO -> hocDeva
        SupportedLanguage.MUNDARI -> unrDeva
        else -> satDeva
    }

    fun devaFor(lang: SupportedLanguage): String = when (lang) {
        SupportedLanguage.SANTALI -> satDeva
        SupportedLanguage.HO -> hocDeva
        SupportedLanguage.MUNDARI -> unrDeva
        else -> satDeva
    }
}

data class VoiceClassroomUiState(
    val turns: List<DialogueTurn> = emptyList(),
    val teacherLang: SupportedLanguage = SupportedLanguage.HINDI,
    val studentLang: SupportedLanguage = SupportedLanguage.SANTALI,
    val scriptMode: TribalScriptMode = TribalScriptMode.DEVANAGARI,
    val isTeacherToStudent: Boolean = true,
    val autoPlayTts: Boolean = true,
    val isSlowTts: Boolean = false,
    val isListening: Boolean = false,
    val isProcessing: Boolean = false,
    val rmsLevel: Float = 0f,
    val partialTranscript: String = "",
    val typedInput: String = "",
    val soundboardPhrases: List<JharkhandPhraseJsonItem> = emptyList(),
    val studentReplyChips: List<StudentReplyChip> = DEFAULT_STUDENT_REPLY_CHIPS,
    val isOnline: Boolean = false,
    val ramSnapshot: RamSnapshot = RamSnapshot(),
    val statusHint: String? = null,
    val activeGrade: Int = 1
) {
    val activeSourceLang: SupportedLanguage get() = if (isTeacherToStudent) teacherLang else studentLang
    val activeTargetLang: SupportedLanguage get() = if (isTeacherToStudent) studentLang else teacherLang
    val lastTurn: DialogueTurn? get() = turns.lastOrNull()
    val latestLatencyMs: Long get() = lastTurn?.totalMs ?: 0L
}

val DEFAULT_STUDENT_REPLY_CHIPS: List<StudentReplyChip> = listOf(
    StudentReplyChip("sr_1", "🙏", "जोहार गुरुजी", "ᱡᱚᱦᱟᱨ ᱜᱩᱨᱩᱡᱤ", "जोहार गुरुजी", "जोहार गुरुजी", "नमस्ते गुरुजी!", "Hello Teacher!"),
    StudentReplyChip("sr_2", "👍", "होय, इञ बुझाव केदा", "ᱦᱚᱭ, ᱤᱧ ᱵᱩᱡᱷᱟᱹᱣ ᱠᱮᱫᱟ", "हें, अइङ बुझाव केदा", "हें, अइङ बुझाव केदा", "हाँ, मैं समझ गया/गई", "Yes, I understood"),
    StudentReplyChip("sr_3", "🔁", "आरो मिद धाव लाय मे", "ᱟᱨᱦᱚᱸ ᱢᱤᱫ ᱫᱷᱟᱣ ᱞᱟᱹᱭ ᱢᱮ", "आरो मिद धाव काजि मे", "आरो मिद धाव काजि मे", "कृपया एक बार फिर बताइए", "Please repeat again"),
    StudentReplyChip("sr_4", "💧", "इञ दाक् ञु सानाञा", "ᱤᱧ ᱫᱟᱜ ᱧᱩ ᱥᱟᱱᱟᱧᱟ", "अइङ दाअ् नु सनाइङा", "अइङ दाअ् नु सनाइङा", "मुझे पानी पीना है", "May I drink water?"),
    StudentReplyChip("sr_5", "✋", "इञ बाड़ाय आ", "ᱤᱧ ᱵᱟᱲᱟᱭ ᱟ", "अइङ सड़ी तना", "अइङ सड़ी तना", "मुझे उत्तर पता है!", "I know the answer!"),
    StudentReplyChip("sr_6", "❓", "इञ बाङ बुझाव केदा", "ᱤᱧ ᱵᱟᱝ ᱵᱩᱡᱷᱟᱹᱣ ᱠᱮᱫᱟ", "अइङ का बुझाव केदा", "अइङ का बुझाव केदा", "मुझे समझ नहीं आया", "I did not understand"),
    StudentReplyChip("sr_7", "📖", "इञ ओल केदा", "ᱤᱧ ᱚᱞ ᱠᱮᱫᱟ", "अइङ ओल केदा", "अइङ ओल केदा", "मैंने लिख लिया है", "I finished writing"),
    StudentReplyChip("sr_8", "🌟", "आयमा सारहाव", "ᱟᱭᱢᱟ ᱥᱟᱨᱦᱟᱣ", "एसु जोहार", "एसु जोहार", "बहुत धन्यवाद!", "Thank you very much!")
)

class VoiceClassroomViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = OfflineRepository.getInstance(application)
    private val ramMonitor = DeviceRamMonitor(application)
    private val networkMonitor = NetworkStatusMonitor(application)
    private val voicePipeline = VoicePipelineManager(
        context = application,
        translator = repository.translator,
        ttsManager = repository.ttsManager,
        scope = viewModelScope
    )

    private val _turns = MutableStateFlow<List<DialogueTurn>>(emptyList())
    private val _studentLang = MutableStateFlow(SupportedLanguage.SANTALI)
    private val _scriptMode = MutableStateFlow(TribalScriptMode.DEVANAGARI)
    private val _isTeacherToStudent = MutableStateFlow(true)
    private val _autoPlayTts = MutableStateFlow(true)
    private val _typedInput = MutableStateFlow("")
    private val _soundboardPhrases = MutableStateFlow<List<JharkhandPhraseJsonItem>>(emptyList())
    private val _activeGrade = MutableStateFlow(1)

    val uiState: StateFlow<VoiceClassroomUiState> = combine(
        combine(_turns, _studentLang, _scriptMode, _isTeacherToStudent, _autoPlayTts) { t, sl, sm, dir, auto ->
            T5(t, sl, sm, dir, auto)
        },
        combine(
            voicePipeline.isListening,
            voicePipeline.isProcessing,
            voicePipeline.rmsLevel,
            voicePipeline.partialText,
            voicePipeline.statusHint
        ) { l, p, rms, part, hint -> T5(l, p, rms, part, hint) },
        combine(
            _typedInput,
            _soundboardPhrases,
            repository.ttsManager.isSlowMode,
            networkMonitor.observeIsOnline(),
            ramMonitor.observeRam()
        ) { inp, sb, slow, online, ram -> T5(inp, sb, slow, online, ram) },
        _activeGrade
    ) { a, b, c, grade ->
        VoiceClassroomUiState(
            turns = a.v1,
            studentLang = a.v2,
            scriptMode = a.v3,
            isTeacherToStudent = a.v4,
            autoPlayTts = a.v5,
            isListening = b.v1,
            isProcessing = b.v2,
            rmsLevel = b.v3,
            partialTranscript = b.v4,
            statusHint = b.v5,
            typedInput = c.v1,
            soundboardPhrases = c.v2,
            isSlowTts = c.v3,
            isOnline = c.v4,
            ramSnapshot = c.v5,
            activeGrade = grade
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = VoiceClassroomUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            val phrases = repository.getCuratedPhrases()
            _soundboardPhrases.value = phrases.take(24)

            if (_turns.value.isEmpty()) {
                val welcome = voicePipeline.executeTranslationTurn(
                    inputText = "नमस्ते",
                    sourceLang = SupportedLanguage.HINDI,
                    targetLang = _studentLang.value,
                    scriptMode = _scriptMode.value,
                    isTeacherToStudent = true,
                    asrMs = 0L,
                    autoPlayTts = false
                )
                _turns.value = listOf(welcome)
            }
        }
        viewModelScope.launch {
            repository.observeProfile().collect { prof ->
                if (prof != null) {
                    val pref = SupportedLanguage.fromCode(prof.motherTongue)
                    if (pref.isJharkhandTribal) _studentLang.value = pref
                    _scriptMode.value = TribalScriptMode.fromCode(prof.tribalScriptMode)
                    _activeGrade.value = prof.grade.coerceIn(0, 3)
                }
            }
        }
    }

    fun selectTribalLanguage(lang: SupportedLanguage) {
        _studentLang.value = lang
        viewModelScope.launch { repository.updateLanguagePair(SupportedLanguage.HINDI, lang) }
    }

    fun selectGrade(grade: Int) {
        _activeGrade.value = grade.coerceIn(0, 3)
        viewModelScope.launch { repository.updateGrade(grade.coerceIn(0, 5)) }
    }

    fun toggleScriptMode() {
        val next = if (_scriptMode.value == TribalScriptMode.DEVANAGARI) {
            TribalScriptMode.NATIVE_SCRIPT
        } else TribalScriptMode.DEVANAGARI
        _scriptMode.value = next
        viewModelScope.launch { repository.updateTribalScriptMode(next) }
    }

    fun toggleDirection() {
        _isTeacherToStudent.update { !it }
    }

    fun toggleAutoPlayTts() {
        _autoPlayTts.update { !it }
    }

    fun toggleTtsSpeed() = repository.ttsManager.toggleSlowMode()

    fun onTypedInputChanged(text: String) {
        _typedInput.value = text
    }

    fun toggleTeacherMic() {
        if (voicePipeline.isListening.value) {
            voicePipeline.stopListening()
            return
        }
        _isTeacherToStudent.value = true
        voicePipeline.startPushToTalk(
            sourceLang = SupportedLanguage.HINDI,
            onTranscriptReady = { transcript, asrMs ->
                submitDialogue(transcript, asrMs, teacherToStudent = true)
            }
        )
    }

    fun toggleStudentReplyMic() {
        if (voicePipeline.isListening.value) {
            voicePipeline.stopListening()
            return
        }
        _isTeacherToStudent.value = false
        voicePipeline.startPushToTalk(
            sourceLang = _studentLang.value,
            onTranscriptReady = { transcript, asrMs ->
                submitDialogue(transcript, asrMs, teacherToStudent = false)
            }
        )
    }

    fun togglePushToTalk() {
        if (_isTeacherToStudent.value) toggleTeacherMic() else toggleStudentReplyMic()
    }

    fun sendTypedDialogue() {
        val text = _typedInput.value.trim()
        if (text.isEmpty()) return
        _typedInput.value = ""
        submitDialogue(text, asrMs = 0L, teacherToStudent = _isTeacherToStudent.value)
    }

    /** Zero-latency (<10ms) Soundboard tile playback + dialogue log. */
    fun playSoundboardTile(phrase: JharkhandPhraseJsonItem) {
        val st = uiState.value
        val t0 = System.currentTimeMillis()
        val targetDisplay = repository.tribalEngine.phraseDisplay(phrase, st.studentLang, st.scriptMode)
        val targetDeva = repository.tribalEngine.phraseDevaTts(phrase, st.studentLang)
        val targetRoman = repository.tribalEngine.phraseRoman(phrase, st.studentLang)
        val mtMs = (System.currentTimeMillis() - t0).coerceAtLeast(1L)

        val ttsStart = System.currentTimeMillis()
        repository.ttsManager.speak(targetDisplay, st.studentLang, targetDeva)
        val ttsMs = (System.currentTimeMillis() - ttsStart).coerceAtLeast(1L)

        val turn = DialogueTurn(
            isTeacherToStudent = true,
            sourceLang = SupportedLanguage.HINDI,
            targetLang = st.studentLang,
            sourceText = "${phrase.emoji} ${phrase.hi} (${phrase.en})",
            targetText = targetDisplay,
            targetDevaTts = targetDeva,
            phoneticGuide = targetRoman,
            engineUsed = "Zero-Latency Soundboard (<10ms)",
            asrMs = 0L,
            mtMs = mtMs,
            ttsMs = ttsMs
        )
        _turns.update { (it + turn).takeLast(30) }
    }

    /** Student tribal quick-reply chip -> instant Hindi translation & audio for the teacher. */
    fun sendStudentReplyChip(chip: StudentReplyChip) {
        val st = uiState.value
        val t0 = System.currentTimeMillis()
        val tribalText = chip.displayFor(st.studentLang, st.scriptMode)
        val mtMs = (System.currentTimeMillis() - t0).coerceAtLeast(1L)

        val ttsStart = System.currentTimeMillis()
        if (st.autoPlayTts) {
            repository.ttsManager.speak(chip.meaningHi, SupportedLanguage.HINDI, chip.meaningHi)
        }
        val ttsMs = (System.currentTimeMillis() - ttsStart).coerceAtLeast(1L)

        val turn = DialogueTurn(
            isTeacherToStudent = false,
            sourceLang = st.studentLang,
            targetLang = SupportedLanguage.HINDI,
            sourceText = "${chip.emoji} $tribalText",
            targetText = chip.meaningHi,
            targetDevaTts = chip.meaningHi,
            phoneticGuide = chip.meaningEn,
            engineUsed = "Bidirectional Student Reply (<10ms)",
            asrMs = 0L,
            mtMs = mtMs,
            ttsMs = ttsMs
        )
        _turns.update { (it + turn).takeLast(30) }
    }

    fun phraseDisplayForTile(phrase: JharkhandPhraseJsonItem): String {
        val st = uiState.value
        return repository.tribalEngine.phraseDisplay(phrase, st.studentLang, st.scriptMode)
    }

    private fun submitDialogue(text: String, asrMs: Long, teacherToStudent: Boolean) {
        val st = uiState.value
        val src = if (teacherToStudent) st.teacherLang else st.studentLang
        val tgt = if (teacherToStudent) st.studentLang else st.teacherLang
        viewModelScope.launch {
            val turn = voicePipeline.executeTranslationTurn(
                inputText = text,
                sourceLang = src,
                targetLang = tgt,
                scriptMode = st.scriptMode,
                isTeacherToStudent = teacherToStudent,
                asrMs = asrMs,
                autoPlayTts = st.autoPlayTts
            )
            _turns.update { (it + turn).takeLast(30) }
        }
    }

    fun replayTurn(turn: DialogueTurn) {
        repository.ttsManager.speak(
            text = turn.targetText,
            language = turn.targetLang,
            devanagariPhoneticOverride = turn.targetDevaTts
        )
    }

    fun clearDialogue() {
        _turns.value = emptyList()
        voicePipeline.clearStatusHint()
    }

    override fun onCleared() {
        super.onCleared()
        voicePipeline.release()
    }

    private data class T5<A, B, C, D, E>(val v1: A, val v2: B, val v3: C, val v4: D, val v5: E)
}
