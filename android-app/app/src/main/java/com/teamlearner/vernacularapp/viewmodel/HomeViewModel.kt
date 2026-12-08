package com.teamlearner.vernacularapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.teamlearner.vernacularapp.data.local.UserProfileEntity
import com.teamlearner.vernacularapp.data.local.WorksheetEntity
import com.teamlearner.vernacularapp.data.repository.OfflineRepository
import com.teamlearner.vernacularapp.model.DifficultyLevel
import com.teamlearner.vernacularapp.model.JharkhandPackTemplate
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
import kotlinx.coroutines.launch

data class HomeUiState(
    val profile: UserProfileEntity = UserProfileEntity(),
    val recentWorksheets: List<WorksheetEntity> = emptyList(),
    val bundledPacks: List<JharkhandPackTemplate> = emptyList(),
    val downloadedLangCodes: Set<String> = emptySet(),
    val masteredCards: Int = 0,
    val isSlowTts: Boolean = false,
    val isLaunchingPackId: String? = null,
    val isInitialized: Boolean = false,
    val isOnline: Boolean = false,
    val ramSnapshot: RamSnapshot = RamSnapshot()
) {
    val sourceLanguage: SupportedLanguage get() = SupportedLanguage.fromCode(profile.sourceLang)
    val targetLanguage: SupportedLanguage get() = SupportedLanguage.fromCode(profile.motherTongue)
    val scriptMode: TribalScriptMode get() = TribalScriptMode.fromCode(profile.tribalScriptMode)
    val isTeacherMode: Boolean get() = profile.role.equals("teacher", ignoreCase = true)
    val showOnboarding: Boolean get() = isInitialized && !profile.onboardingDone
}

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = OfflineRepository.getInstance(application)
    private val ramMonitor = DeviceRamMonitor(application)
    private val networkMonitor = NetworkStatusMonitor(application)

    private val _bundledPacks = MutableStateFlow<List<JharkhandPackTemplate>>(emptyList())
    private val _downloadedCodes = MutableStateFlow<Set<String>>(emptySet())
    private val _launchingPackId = MutableStateFlow<String?>(null)
    private val _isInitialized = MutableStateFlow(false)

    val uiState: StateFlow<HomeUiState> = combine(
        combine(
            repository.observeProfile(),
            repository.observeRecentWorksheets(3),
            repository.observeMasteredCardCount(),
            repository.ttsManager.isSlowMode
        ) { profile, recent, mastered, slow ->
            Quad(profile, recent, mastered, slow)
        },
        combine(
            _bundledPacks,
            _downloadedCodes,
            _launchingPackId,
            _isInitialized
        ) { packs, codes, launching, ready ->
            Quad(packs, codes, launching, ready)
        },
        combine(
            networkMonitor.observeIsOnline(),
            ramMonitor.observeRam()
        ) { online, ram ->
            Pair(online, ram)
        }
    ) { a, b, telemetry ->
        HomeUiState(
            profile = a.v1 ?: UserProfileEntity(),
            recentWorksheets = a.v2,
            masteredCards = a.v3,
            isSlowTts = a.v4,
            bundledPacks = b.v1,
            downloadedLangCodes = b.v2,
            isLaunchingPackId = b.v3,
            isInitialized = b.v4,
            isOnline = telemetry.first,
            ramSnapshot = telemetry.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            _bundledPacks.value = repository.getBundledPacks()
            _isInitialized.value = true
            refreshDownloadedPacks()
        }
    }

    fun refreshDownloadedPacks() {
        viewModelScope.launch {
            val statuses = repository.getLanguagePackStatuses()
            _downloadedCodes.value = statuses.filter { it.isDownloaded }.map { it.language.code }.toSet()
        }
    }

    fun completeOnboarding(
        name: String,
        avatarEmoji: String,
        role: String,
        grade: Int,
        sourceLang: SupportedLanguage,
        motherTongue: SupportedLanguage,
        scriptMode: TribalScriptMode
    ) {
        viewModelScope.launch {
            repository.saveOnboardingProfile(name, avatarEmoji, role, grade, sourceLang, motherTongue, scriptMode)
        }
    }

    fun updateLanguagePair(source: SupportedLanguage, target: SupportedLanguage) {
        viewModelScope.launch { repository.updateLanguagePair(source, target) }
    }

    fun swapLanguages() {
        val st = uiState.value
        updateLanguagePair(st.targetLanguage, st.sourceLanguage)
    }

    fun toggleTribalScriptMode() {
        val next = if (uiState.value.scriptMode == TribalScriptMode.DEVANAGARI) {
            TribalScriptMode.NATIVE_SCRIPT
        } else TribalScriptMode.DEVANAGARI
        viewModelScope.launch { repository.updateTribalScriptMode(next) }
    }

    fun toggleRoleMode() {
        val nextRole = if (uiState.value.isTeacherMode) "student" else "teacher"
        viewModelScope.launch { repository.updateRole(nextRole) }
    }

    fun selectGrade(grade: Int) {
        viewModelScope.launch { repository.updateGrade(grade.coerceIn(0, 5)) }
    }

    fun toggleTtsSpeed() = repository.ttsManager.toggleSlowMode()

    fun speakBirsaGreeting() {
        val st = uiState.value
        val (display, devaTts) = when (st.targetLanguage) {
            SupportedLanguage.SANTALI -> "जोहार ${st.profile.name}! देला मित् तेबोन चेत् आ।" to "जोहार ${st.profile.name}! देला मित् तेबोन चेत् आ।"
            SupportedLanguage.HO, SupportedLanguage.MUNDARI -> "जोहार ${st.profile.name}! दोलबु मिद ते इतुनआ।" to "जोहार ${st.profile.name}! दोलबु मिद ते इतुनआ।"
            SupportedLanguage.HINDI -> "नमस्ते ${st.profile.name}! आज हम खेलते हुए नया पाठ सीखेंगे।" to "नमस्ते ${st.profile.name}! आज हम खेलते हुए नया पाठ सीखेंगे।"
            else -> "Johar ${st.profile.name}! Tap any picture to start learning offline!" to ""
        }
        repository.ttsManager.speak(display, st.targetLanguage, devaTts)
    }

    fun launchPack(
        packId: String,
        overrideTargetLang: SupportedLanguage? = null,
        onSheetCreated: (Long) -> Unit
    ) {
        if (_launchingPackId.value != null) return
        val st = uiState.value
        val target = overrideTargetLang ?: st.targetLanguage
        viewModelScope.launch {
            _launchingPackId.value = packId
            runCatching {
                val (sheetId, _) = repository.generatePackAndSave(
                    packId = packId,
                    sourceLang = st.sourceLanguage,
                    targetLang = target,
                    scriptMode = st.scriptMode,
                    grade = st.profile.grade,
                    difficulty = DifficultyLevel.MEDIUM
                )
                sheetId
            }.onSuccess { id ->
                _launchingPackId.value = null
                onSheetCreated(id)
            }.onFailure {
                _launchingPackId.value = null
            }
        }
    }

    private data class Quad<A, B, C, D>(val v1: A, val v2: B, val v3: C, val v4: D)
}
