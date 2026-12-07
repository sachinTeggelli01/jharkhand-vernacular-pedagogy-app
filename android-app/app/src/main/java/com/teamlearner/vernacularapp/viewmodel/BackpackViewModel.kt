package com.teamlearner.vernacularapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.teamlearner.vernacularapp.data.local.CustomWordEntity
import com.teamlearner.vernacularapp.data.local.FlashcardEntity
import com.teamlearner.vernacularapp.data.local.UserProfileEntity
import com.teamlearner.vernacularapp.data.local.WorksheetEntity
import com.teamlearner.vernacularapp.data.repository.OfflineRepository
import com.teamlearner.vernacularapp.model.OfflinePackStatus
import com.teamlearner.vernacularapp.model.StarBadge
import com.teamlearner.vernacularapp.model.SupportedLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BackpackUiState(
    val profile: UserProfileEntity = UserProfileEntity(),
    val worksheets: List<WorksheetEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedGradeFilter: Int? = null,
    val flashcards: List<FlashcardEntity> = emptyList(),
    val deckNames: List<String> = emptyList(),
    val selectedDeck: String? = null,
    val masteredCardsCount: Int = 0,
    val customVillageWords: List<CustomWordEntity> = emptyList(),
    val badges: List<StarBadge> = emptyList(),
    val languagePacks: List<OfflinePackStatus> = emptyList(),
    val packMessage: String? = null,
    val isSlowTts: Boolean = false
) {
    val isTeacherMode: Boolean get() = profile.role.equals("teacher", ignoreCase = true)

    val filteredWorksheets: List<WorksheetEntity>
        get() = worksheets.filter { sheet ->
            val okGrade = selectedGradeFilter == null || sheet.grade == selectedGradeFilter
            val q = searchQuery.trim()
            val okQuery = q.isEmpty() ||
                sheet.topic.contains(q, ignoreCase = true) ||
                sheet.titleSource.contains(q, ignoreCase = true) ||
                sheet.titleTarget.contains(q, ignoreCase = true)
            okGrade && okQuery
        }

    val visibleFlashcards: List<FlashcardEntity>
        get() = if (selectedDeck.isNullOrBlank()) flashcards
        else flashcards.filter { it.deckName == selectedDeck }
}

class BackpackViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = OfflineRepository.getInstance(application)

    private val _searchQuery = MutableStateFlow("")
    private val _gradeFilter = MutableStateFlow<Int?>(null)
    private val _selectedDeck = MutableStateFlow<String?>(null)
    private val _languagePacks = MutableStateFlow<List<OfflinePackStatus>>(emptyList())
    private val _downloadingCodes = MutableStateFlow<Set<String>>(emptySet())
    private val _packMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<BackpackUiState> = combine(
        combine(
            repository.observeProfile(),
            repository.observeAllWorksheets(),
            repository.observeAllFlashcards(),
            repository.observeDeckNames(),
            repository.observeMasteredCardCount()
        ) { prof, sheets, cards, decks, mastered ->
            RoomSnap(prof ?: UserProfileEntity(), sheets, cards, decks, mastered)
        },
        combine(
            repository.observeCustomVillageWords(),
            _searchQuery,
            _gradeFilter,
            _selectedDeck
        ) { custom, q, g, deck -> Quad(custom, q, g, deck) },
        combine(
            _languagePacks,
            _downloadingCodes,
            _packMessage,
            repository.ttsManager.isSlowMode
        ) { packs, dl, msg, slow -> Quad(packs, dl, msg, slow) }
    ) { room, mid, tail ->
        val mergedPacks = tail.v1.map { st -> st.copy(isDownloading = st.language.code in tail.v2) }
        BackpackUiState(
            profile = room.profile,
            worksheets = room.sheets,
            flashcards = room.cards,
            deckNames = room.decks,
            masteredCardsCount = room.mastered,
            customVillageWords = mid.v1,
            searchQuery = mid.v2,
            selectedGradeFilter = mid.v3,
            selectedDeck = mid.v4,
            badges = repository.computeBadges(room.profile, room.mastered, room.sheets.size, mid.v1.size),
            languagePacks = mergedPacks,
            packMessage = tail.v3,
            isSlowTts = tail.v4
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BackpackUiState()
    )

    init {
        refreshLanguagePacks()
    }

    fun onSearchQueryChanged(q: String) { _searchQuery.value = q }
    fun setGradeFilter(g: Int?) { _gradeFilter.value = if (_gradeFilter.value == g) null else g }
    fun selectDeck(deck: String?) { _selectedDeck.value = deck }

    fun toggleWorksheetFavorite(sheet: WorksheetEntity) {
        viewModelScope.launch { repository.toggleWorksheetFavorite(sheet.sheetId, !sheet.isFavorite) }
    }

    fun deleteWorksheet(sheetId: Long) {
        viewModelScope.launch { repository.deleteWorksheet(sheetId) }
    }

    fun addCustomFlashcard(
        deckName: String,
        frontText: String,
        backText: String,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage
    ) {
        if (frontText.isBlank() || backText.isBlank()) return
        viewModelScope.launch {
            repository.addCustomFlashcard(deckName, frontText, backText, sourceLang, targetLang)
        }
    }

    fun markCardMastered(cardId: Long, mastered: Boolean) {
        viewModelScope.launch { repository.setFlashcardMastered(cardId, mastered) }
    }

    fun deleteFlashcard(cardId: Long) {
        viewModelScope.launch { repository.deleteFlashcard(cardId) }
    }

    // -------------------------------------------------------------------------
    // Teacher Village Wordbook (Custom Local Dialect CRUD)
    // -------------------------------------------------------------------------

    fun saveVillageWord(
        wordId: Long = 0L,
        language: SupportedLanguage,
        hindiTerm: String,
        englishTerm: String,
        tribalDeva: String,
        tribalNativeScript: String,
        romanPhonetic: String,
        category: String,
        emoji: String,
        exampleSentence: String,
        blockDialect: String
    ) {
        if (hindiTerm.isBlank() || tribalDeva.isBlank()) return
        viewModelScope.launch {
            repository.saveCustomVillageWord(
                wordId = wordId,
                language = language,
                hindiTerm = hindiTerm,
                englishTerm = englishTerm,
                tribalDeva = tribalDeva,
                tribalNativeScript = tribalNativeScript,
                romanPhonetic = romanPhonetic,
                category = category,
                emoji = emoji,
                exampleSentence = exampleSentence,
                blockDialect = blockDialect
            )
        }
    }

    fun deleteVillageWord(wordId: Long) {
        viewModelScope.launch { repository.deleteCustomVillageWord(wordId) }
    }

    // -------------------------------------------------------------------------
    // Offline Pack Manager & TTS
    // -------------------------------------------------------------------------

    fun refreshLanguagePacks() {
        viewModelScope.launch { _languagePacks.value = repository.getLanguagePackStatuses() }
    }

    fun downloadLanguagePack(lang: SupportedLanguage) {
        if (lang.isJharkhandTribal || lang.code in _downloadingCodes.value) return
        viewModelScope.launch {
            _downloadingCodes.update { it + lang.code }
            _packMessage.value = "Downloading ${lang.englishName} (~30 MB) for offline AI..."
            val res = repository.downloadLanguagePack(lang)
            _downloadingCodes.update { it - lang.code }
            refreshLanguagePacks()
            _packMessage.value = if (res.isSuccess) {
                "${lang.fullDisplayLabel()} is saved on your phone for Airplane Mode!"
            } else {
                "Connect to Wi-Fi/data once to download ${lang.englishName}. Glossary & Tribal Engine still work offline!"
            }
        }
    }

    fun deleteLanguagePack(lang: SupportedLanguage) {
        if (lang.isJharkhandTribal) return
        viewModelScope.launch {
            val res = repository.deleteLanguagePack(lang)
            refreshLanguagePacks()
            if (res.isSuccess) _packMessage.value = "Removed ${lang.englishName} pack (~30 MB freed)."
        }
    }

    fun speak(text: String, langCode: String, devaTtsOverride: String? = null) {
        repository.ttsManager.speak(
            text = text,
            language = SupportedLanguage.fromCode(langCode),
            devanagariPhoneticOverride = devaTtsOverride
        )
    }

    fun toggleTtsSpeed() = repository.ttsManager.toggleSlowMode()

    private data class RoomSnap(
        val profile: UserProfileEntity,
        val sheets: List<WorksheetEntity>,
        val cards: List<FlashcardEntity>,
        val decks: List<String>,
        val mastered: Int
    )

    private data class Quad<A, B, C, D>(val v1: A, val v2: B, val v3: C, val v4: D)
}
