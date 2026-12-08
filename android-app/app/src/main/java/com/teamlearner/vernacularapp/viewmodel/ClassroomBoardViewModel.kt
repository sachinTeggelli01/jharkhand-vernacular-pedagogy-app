package com.teamlearner.vernacularapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.teamlearner.vernacularapp.data.local.LexiconEntryEntity
import com.teamlearner.vernacularapp.data.local.StudentProgressEntity
import com.teamlearner.vernacularapp.data.repository.OfflineRepository
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.model.TribalScriptMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NumberSenseItem(
    val number: Int,
    val hi: String,
    val satDeva: String,
    val satOlchiki: String,
    val hocDeva: String,
    val unrDeva: String,
    val isLakshyaMilestone: Boolean = false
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

data class ClassroomBoardUiState(
    val selectedLang: SupportedLanguage = SupportedLanguage.SANTALI,
    val scriptMode: TribalScriptMode = TribalScriptMode.DEVANAGARI,
    val selectedCategory: String = "numbers",
    val lexiconEntries: List<LexiconEntryEntity> = emptyList(),
    val numberItems: List<NumberSenseItem> = DEFAULT_NUMBER_SENSE_ITEMS,
    val lastSpokenTitle: String = "",
    val lastSpokenTribal: String = "",
    val lastSpokenDeva: String = "",
    val isSlowTts: Boolean = false,
    val students: List<StudentProgressEntity> = emptyList(),
    val selectedGradeFilter: Int = -1, // -1 = All, 0 = Balvatika, 1..3 = Class 1..3
    val syncToast: String? = null
)

val DEFAULT_NUMBER_SENSE_ITEMS: List<NumberSenseItem> = listOf(
    NumberSenseItem(1, "एक", "मित्", "ᱢᱤᱫ", "मियाद", "मियाद"),
    NumberSenseItem(2, "दो", "बार", "ᱵᱟᱨ", "बारिया", "बारिया"),
    NumberSenseItem(3, "तीन", "पे", "ᱯᱮ", "अपिया", "अपिया"),
    NumberSenseItem(4, "चार", "पोन", "ᱯᱩᱱ", "उपुनिया", "उपुनिया"),
    NumberSenseItem(5, "पाँच", "मोणे", "ᱢᱚᱬᱮ", "मोनेया", "मोनेया"),
    NumberSenseItem(6, "छह", "तुरुय", "ᱛᱩᱨᱩᱭ", "तुरिया", "तुरिया"),
    NumberSenseItem(7, "सात", "एयाय", "ᱮᱭᱟᱭ", "अया", "अया"),
    NumberSenseItem(8, "आठ", "इराल", "ᱤᱨᱟᱹᱞ", "इरिल", "इरिल"),
    NumberSenseItem(9, "नौ", "आरे", "ᱟᱨᱮ", "अरेया", "अरेया"),
    NumberSenseItem(10, "दस", "गेल", "ᱜᱮᱞ", "गेलेया", "गेलेया"),
    NumberSenseItem(11, "ग्यारह", "गेल मित्", "ᱜᱮᱞ ᱢᱤᱫ", "गेल मियाद", "गेल मियाद"),
    NumberSenseItem(12, "बारह", "गेल बार", "ᱜᱮᱞ ᱵᱟᱨ", "गेल बारिया", "गेल बारिया"),
    NumberSenseItem(13, "तेरह", "गेल पे", "ᱜᱮᱞ ᱯᱮ", "गेल अपिया", "गेल अपिया"),
    NumberSenseItem(14, "चौदह", "गेल पोन", "ᱜᱮᱞ ᱯᱩᱱ", "गेल उपुनिया", "गेल उपुनिया"),
    NumberSenseItem(15, "पंद्रह", "गेल मोणे", "ᱜᱮᱞ ᱢᱚᱬᱮ", "गेल मोनेया", "गेल मोनेया"),
    NumberSenseItem(16, "सोलह", "गेल तुरुय", "ᱜᱮᱞ ᱛᱩᱨᱩᱭ", "गेल तुरिया", "गेल तुरिया"),
    NumberSenseItem(17, "सत्रह", "गेल एयाय", "ᱜᱮᱞ ᱮᱭᱟᱭ", "गेल अया", "गेल अया"),
    NumberSenseItem(18, "अठारह", "गेल इराल", "ᱜᱮᱞ ᱤᱨᱟᱹᱞ", "गेल इरिल", "गेल इरिल"),
    NumberSenseItem(19, "उन्नीस", "गेल आरे", "ᱜᱮᱞ ᱟᱨᱮ", "गेल अरेया", "गेल अरेया"),
    NumberSenseItem(20, "बीस", "इशी", "ᱤᱥᱤ", "हिसी", "हिसी"),
    NumberSenseItem(100, "सौ (100)", "मोणे इशी / साय", "ᱥᱟᱭ", "मोने हिसी / सय", "मोने हिसी / सय", isLakshyaMilestone = true),
    NumberSenseItem(1000, "हज़ार (1,000)", "गेल साय / हाजार", "ᱦᱟᱡᱟᱨ", "हजार", "हजार", isLakshyaMilestone = true),
    NumberSenseItem(9999, "नौ हज़ार नौ सौ निन्यानवे (Grade 3 Lakshya)", "आरे हाजार आरे साय आरे गेल आरे", "ᱟᱨᱮ ᱦᱟᱡᱟᱨ ᱟᱨᱮ ᱥᱟᱭ", "अरे हजार अरे सय अरे गेल अरे", "अरे हजार अरे सय अरे गेल अरे", isLakshyaMilestone = true)
)

class ClassroomBoardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = OfflineRepository.getInstance(application)

    private val _selectedLang = MutableStateFlow(SupportedLanguage.SANTALI)
    private val _scriptMode = MutableStateFlow(TribalScriptMode.DEVANAGARI)
    private val _selectedCategory = MutableStateFlow("numbers")
    private val _lexicon = MutableStateFlow<List<LexiconEntryEntity>>(emptyList())
    private val _spokenBanner = MutableStateFlow(Triple("", "", ""))
    private val _gradeFilter = MutableStateFlow(-1)
    private val _syncToast = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ClassroomBoardUiState> = combine(
        combine(_selectedLang, _scriptMode, _selectedCategory, _lexicon) { l, sm, cat, lex ->
            Q4(l, sm, cat, lex)
        },
        combine(
            _spokenBanner,
            repository.ttsManager.isSlowMode,
            repository.observeStudentProgress(),
            _gradeFilter,
            _syncToast
        ) { sp, slow, studs, gf, toast ->
            Q5(sp, slow, studs, gf, toast)
        }
    ) { a, b ->
        ClassroomBoardUiState(
            selectedLang = a.v1,
            scriptMode = a.v2,
            selectedCategory = a.v3,
            lexiconEntries = a.v4,
            lastSpokenTitle = b.v1.first,
            lastSpokenTribal = b.v1.second,
            lastSpokenDeva = b.v1.third,
            isSlowTts = b.v2,
            students = b.v3,
            selectedGradeFilter = b.v4,
            syncToast = b.v5
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ClassroomBoardUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            _lexicon.value = repository.getAllLexiconEntries()
        }
        viewModelScope.launch {
            repository.observeProfile().collect { prof ->
                if (prof != null) {
                    val pref = SupportedLanguage.fromCode(prof.motherTongue)
                    if (pref.isJharkhandTribal) _selectedLang.value = pref
                    _scriptMode.value = TribalScriptMode.fromCode(prof.tribalScriptMode)
                }
            }
        }
    }

    fun selectLanguage(lang: SupportedLanguage) {
        _selectedLang.value = lang
    }

    fun toggleScriptMode() {
        val next = if (_scriptMode.value == TribalScriptMode.DEVANAGARI) {
            TribalScriptMode.NATIVE_SCRIPT
        } else TribalScriptMode.DEVANAGARI
        _scriptMode.value = next
        viewModelScope.launch { repository.updateTribalScriptMode(next) }
    }

    fun selectCategory(cat: String) {
        _selectedCategory.value = cat
    }

    fun toggleSlowTts() = repository.ttsManager.toggleSlowMode()

    /** Simultaneous Hindi + Tribal Tap-to-Hear audio for early visual learners. */
    fun speakNumberItem(item: NumberSenseItem) {
        val lang = _selectedLang.value
        val mode = _scriptMode.value
        val tribalDisplay = item.displayFor(lang, mode)
        val tribalDeva = item.devaFor(lang)
        _spokenBanner.value = Triple("${item.number} • ${item.hi}", tribalDisplay, tribalDeva)
        val combinedDeva = "${item.hi}. $tribalDeva"
        repository.ttsManager.speak(combinedDeva, lang, combinedDeva)
    }

    fun speakLexiconEntry(entry: LexiconEntryEntity) {
        val lang = _selectedLang.value
        val mode = _scriptMode.value
        val tribalDisplay = when (lang) {
            SupportedLanguage.SANTALI -> if (mode == TribalScriptMode.NATIVE_SCRIPT) entry.satOlchiki else entry.satDeva
            SupportedLanguage.HO -> if (mode == TribalScriptMode.NATIVE_SCRIPT) entry.hocWarang else entry.hocDeva
            SupportedLanguage.MUNDARI -> entry.unrDeva
            else -> entry.satDeva
        }
        val tribalDeva = when (lang) {
            SupportedLanguage.SANTALI -> entry.satDeva
            SupportedLanguage.HO -> entry.hocDeva
            SupportedLanguage.MUNDARI -> entry.unrDeva
            else -> entry.satDeva
        }
        _spokenBanner.value = Triple("${entry.emoji} ${entry.hi} (${entry.en})", tribalDisplay, tribalDeva)
        val combinedDeva = "${entry.hi}. $tribalDeva"
        repository.ttsManager.speak(combinedDeva, lang, combinedDeva)
    }

    // Student Pulse & ORF Tracker actions
    fun selectGradeFilter(grade: Int) {
        _gradeFilter.value = grade
    }

    fun addStudent(name: String, grade: Int, motherTongue: String) {
        viewModelScope.launch {
            repository.addStudent(name, grade, motherTongue)
        }
    }

    fun cycleGoalStatus(student: StudentProgressEntity, goal: String) {
        val current = when (goal) {
            "HW" -> student.hwStatus
            "EC" -> student.ecStatus
            else -> student.ilStatus
        }
        val next = when (current) {
            "NEEDS_SUPPORT" -> "DEVELOPING"
            "DEVELOPING" -> "NIPUN_READY"
            else -> "NEEDS_SUPPORT"
        }
        viewModelScope.launch {
            repository.updateStudentGoal(student.studentId, goal, next)
        }
    }

    fun saveStudentOrfWpm(studentId: Long, wpm: Int) {
        viewModelScope.launch {
            repository.recordStudentOrfWpm(studentId, wpm)
            if (wpm >= 60) {
                repository.updateStudentGoal(studentId, "EC", "NIPUN_READY")
            }
            showToast("Saved ORF Fluency: $wpm WPM ${if (wpm >= 60) "— NIPUN Lakshya Achieved! 🏆" else ""}")
        }
    }

    fun deleteStudent(studentId: Long) {
        viewModelScope.launch { repository.deleteStudent(studentId) }
    }

    fun prepareDikshaSyncBundle() {
        viewModelScope.launch {
            val json = repository.buildDikshaSyncPayloadJson()
            repository.markPulseSyncedToDiksha()
            val kb = (json.toByteArray().size / 1024.0).coerceAtLeast(0.5)
            showToast("PALASH/DIKSHA Sync Ready (${String.format("%.1f", kb)} KB offline JSON packed ✓)")
        }
    }

    private fun showToast(msg: String) {
        viewModelScope.launch {
            _syncToast.value = msg
            delay(3500L)
            _syncToast.value = null
        }
    }

    private data class Q4<A, B, C, D>(val v1: A, val v2: B, val v3: C, val v4: D)
    private data class Q5<A, B, C, D, E>(val v1: A, val v2: B, val v3: C, val v4: D, val v5: E)
}
