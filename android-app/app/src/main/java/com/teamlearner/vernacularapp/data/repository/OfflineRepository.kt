package com.teamlearner.vernacularapp.data.repository

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.teamlearner.vernacularapp.data.local.AppDatabase
import com.teamlearner.vernacularapp.data.local.CustomWordEntity
import com.teamlearner.vernacularapp.data.local.FlashcardEntity
import com.teamlearner.vernacularapp.data.local.LexiconEntryEntity
import com.teamlearner.vernacularapp.data.local.StudentProgressEntity
import com.teamlearner.vernacularapp.data.local.TranslationEntity
import com.teamlearner.vernacularapp.data.local.UserProfileEntity
import com.teamlearner.vernacularapp.data.local.WorksheetEntity
import com.teamlearner.vernacularapp.engine.JharkhandTribalEngine
import com.teamlearner.vernacularapp.engine.OcrResult
import com.teamlearner.vernacularapp.engine.OfflineOcrHelper
import com.teamlearner.vernacularapp.engine.OfflineWorksheetEngine
import com.teamlearner.vernacularapp.engine.ScriptDetector
import com.teamlearner.vernacularapp.engine.UniversalOfflineTranslator
import com.teamlearner.vernacularapp.engine.UniversalTranslationResult
import com.teamlearner.vernacularapp.model.DifficultyLevel
import com.teamlearner.vernacularapp.model.GradeScoreResult
import com.teamlearner.vernacularapp.model.JharkhandPackTemplate
import com.teamlearner.vernacularapp.model.JharkhandPhraseJsonItem
import com.teamlearner.vernacularapp.model.OfflinePackStatus
import com.teamlearner.vernacularapp.model.StarBadge
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.model.TopicPictureChip
import com.teamlearner.vernacularapp.model.TribalScriptMode
import com.teamlearner.vernacularapp.model.WorksheetData
import com.teamlearner.vernacularapp.model.WorksheetDisplayMode
import com.teamlearner.vernacularapp.util.ExportedPdfResult
import com.teamlearner.vernacularapp.util.OfflinePdfExporter
import com.teamlearner.vernacularapp.util.OfflineTtsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * Single 100% Offline Repository connecting Room SQLite (6 tables), JharkhandTribalEngine
 * (Santali, Ho, Mundari), UniversalOfflineTranslator (12 languages), OfflineWorksheetEngine,
 * Camera OCR, Devanagari-routed Tribal TTS, PDF Export, and Village Wordbook Editor.
 */
class OfflineRepository private constructor(private val appContext: Context) {

    val gson: Gson = GsonBuilder().disableHtmlEscaping().create()
    val database: AppDatabase = AppDatabase.getInstance(appContext)

    private val profileDao = database.userProfileDao()
    private val translationDao = database.translationDao()
    private val worksheetDao = database.worksheetDao()
    private val flashcardDao = database.flashcardDao()
    private val lexiconDao = database.lexiconDao()
    private val customWordDao = database.customWordDao()
    private val studentProgressDao = database.studentProgressDao()

    val tribalEngine: JharkhandTribalEngine = JharkhandTribalEngine(appContext, lexiconDao, customWordDao, gson)
    val translator: UniversalOfflineTranslator = UniversalOfflineTranslator(appContext, tribalEngine, gson)
    val worksheetEngine: OfflineWorksheetEngine = OfflineWorksheetEngine(appContext, translator, gson)
    val ocrHelper: OfflineOcrHelper = OfflineOcrHelper()
    val pdfExporter: OfflinePdfExporter = OfflinePdfExporter(appContext)
    val ttsManager: OfflineTtsManager = OfflineTtsManager(appContext)

    // Reactive Streams
    fun observeProfile(): Flow<UserProfileEntity?> = profileDao.observeProfile()
    fun observeRecentTranslations(): Flow<List<TranslationEntity>> = translationDao.observeRecent()
    fun observeSavedWordbook(): Flow<List<TranslationEntity>> = translationDao.observeSavedWordbook()
    fun observeAllWorksheets(): Flow<List<WorksheetEntity>> = worksheetDao.observeAll()
    fun observeRecentWorksheets(limit: Int = 3): Flow<List<WorksheetEntity>> = worksheetDao.observeRecent(limit)
    fun observeAllFlashcards(): Flow<List<FlashcardEntity>> = flashcardDao.observeAll()
    fun observeDeckNames(): Flow<List<String>> = flashcardDao.observeDeckNames()
    fun observeMasteredCardCount(): Flow<Int> = flashcardDao.observeMasteredCount()
    fun observeCustomVillageWords(): Flow<List<CustomWordEntity>> = customWordDao.observeAll()
    fun observeStudentProgress(): Flow<List<StudentProgressEntity>> = studentProgressDao.observeAll()

    fun getTopicPictureChips(): List<TopicPictureChip> = worksheetEngine.topicPictureChips
    suspend fun getBundledPacks(): List<JharkhandPackTemplate> = worksheetEngine.getBundledPacks()
    suspend fun getCuratedPhrases(): List<JharkhandPhraseJsonItem> = tribalEngine.getCuratedPhrases()
    suspend fun getAllLexiconEntries(): List<LexiconEntryEntity> = withContext(Dispatchers.IO) {
        tribalEngine.ensureSeeded()
        lexiconDao.getAll()
    }

    /**
     * Seeds Room DB with the 373-concept Jharkhand Munda lexicon, default student profile,
     * daily streak update, and starter Santali/Ho/Mundari flashcards completely offline.
     */
    suspend fun ensureInitialized() = withContext(Dispatchers.IO) {
        tribalEngine.ensureSeeded()
        val today = LocalDate.now().toString()
        val existing = profileDao.getProfileOnce()
        if (existing == null) {
            profileDao.upsert(
                UserProfileEntity(
                    userId = 1,
                    name = "Birsa",
                    avatarEmoji = "🦉",
                    role = "student",
                    sourceLang = SupportedLanguage.HINDI.code,
                    motherTongue = SupportedLanguage.SANTALI.code,
                    tribalScriptMode = TribalScriptMode.DEVANAGARI.code,
                    grade = 3,
                    starsCount = 15,
                    streakDays = 1,
                    lastActiveDay = today,
                    worksheetsCompleted = 0,
                    onboardingDone = false
                )
            )
        } else if (existing.lastActiveDay != today) {
            val yesterday = LocalDate.now().minusDays(1).toString()
            val streak = if (existing.lastActiveDay == yesterday) existing.streakDays + 1 else 1
            profileDao.updateStreak(streak, today)
        }

        val existingCards = flashcardDao.observeAll().firstOrNull().orEmpty()
        if (existingCards.isEmpty()) {
            flashcardDao.insertAll(defaultJharkhandStarterFlashcards())
        }

        if (studentProgressDao.count() == 0) {
            studentProgressDao.upsertAll(defaultJharkhandStudents())
        }
    }

    suspend fun saveOnboardingProfile(
        name: String,
        avatarEmoji: String,
        role: String,
        grade: Int,
        sourceLang: SupportedLanguage,
        motherTongue: SupportedLanguage,
        scriptMode: TribalScriptMode
    ) = withContext(Dispatchers.IO) {
        val current = profileDao.getProfileOnce() ?: UserProfileEntity()
        profileDao.upsert(
            current.copy(
                name = name.trim().ifBlank { "Birsa" },
                avatarEmoji = avatarEmoji,
                role = role,
                grade = grade.coerceIn(1, 5),
                sourceLang = sourceLang.code,
                motherTongue = motherTongue.code,
                tribalScriptMode = scriptMode.code,
                lastActiveDay = LocalDate.now().toString(),
                onboardingDone = true
            )
        )
    }

    suspend fun updateRole(role: String) = withContext(Dispatchers.IO) {
        val current = profileDao.getProfileOnce() ?: UserProfileEntity()
        profileDao.upsert(current.copy(role = role))
    }

    suspend fun updateLanguagePair(src: SupportedLanguage, tgt: SupportedLanguage) =
        withContext(Dispatchers.IO) {
            profileDao.updateLanguagePair(src.code, tgt.code)
        }

    suspend fun updateTribalScriptMode(mode: TribalScriptMode) =
        withContext(Dispatchers.IO) {
            profileDao.updateTribalScriptMode(mode.code)
        }

    suspend fun updateGrade(grade: Int) = withContext(Dispatchers.IO) {
        profileDao.updateGrade(grade.coerceIn(0, 5))
    }

    suspend fun addStudent(name: String, grade: Int, motherTongue: String, avatarEmoji: String = "🧒") =
        withContext(Dispatchers.IO) {
            if (name.isBlank()) return@withContext
            studentProgressDao.upsert(
                StudentProgressEntity(
                    studentName = name.trim(),
                    avatarEmoji = avatarEmoji,
                    grade = grade.coerceIn(0, 3),
                    motherTongue = motherTongue
                )
            )
        }

    suspend fun updateStudentGoal(studentId: Long, goal: String, nextStatus: String) =
        withContext(Dispatchers.IO) {
            when (goal) {
                "HW" -> studentProgressDao.updateHwStatus(studentId, nextStatus)
                "EC" -> studentProgressDao.updateEcStatus(studentId, nextStatus)
                "IL" -> studentProgressDao.updateIlStatus(studentId, nextStatus)
            }
        }

    suspend fun recordStudentOrfWpm(studentId: Long, wpm: Int) = withContext(Dispatchers.IO) {
        studentProgressDao.updateOrfWpm(studentId, wpm.coerceIn(0, 200))
    }

    suspend fun deleteStudent(studentId: Long) = withContext(Dispatchers.IO) {
        studentProgressDao.deleteById(studentId)
    }

    suspend fun markPulseSyncedToDiksha() = withContext(Dispatchers.IO) {
        studentProgressDao.markAllSynced()
    }

    suspend fun buildDikshaSyncPayloadJson(): String = withContext(Dispatchers.IO) {
        val students = studentProgressDao.getAllOnce()
        val payload = mapOf(
            "programme" to "PALASH MTB-MLE Jharkhand (NIPUN Bharat)",
            "generated_offline_at" to System.currentTimeMillis(),
            "student_count" to students.size,
            "nipun_ready_students" to students.count {
                it.hwStatus == "NIPUN_READY" && it.ecStatus == "NIPUN_READY" && it.ilStatus == "NIPUN_READY"
            },
            "avg_orf_wpm" to if (students.isEmpty()) 0 else students.map { it.lastOrfWpm }.average().toInt(),
            "records" to students
        )
        gson.toJson(payload)
    }

    private fun defaultJharkhandStudents(): List<StudentProgressEntity> = listOf(
        StudentProgressEntity(studentName = "Birsa Munda", avatarEmoji = "🦁", grade = 3, motherTongue = "unr", hwStatus = "NIPUN_READY", ecStatus = "NIPUN_READY", ilStatus = "DEVELOPING", lastOrfWpm = 62),
        StudentProgressEntity(studentName = "Phulo Murmu", avatarEmoji = "🌺", grade = 2, motherTongue = "sat", hwStatus = "NIPUN_READY", ecStatus = "DEVELOPING", ilStatus = "NIPUN_READY", lastOrfWpm = 48),
        StudentProgressEntity(studentName = "Sido Soren", avatarEmoji = "🦜", grade = 1, motherTongue = "sat", hwStatus = "DEVELOPING", ecStatus = "DEVELOPING", ilStatus = "NEEDS_SUPPORT", lastOrfWpm = 24),
        StudentProgressEntity(studentName = "Baha Hansda", avatarEmoji = "🦋", grade = 0, motherTongue = "sat", hwStatus = "NIPUN_READY", ecStatus = "DEVELOPING", ilStatus = "DEVELOPING", lastOrfWpm = 14),
        StudentProgressEntity(studentName = "Rohan Sinku", avatarEmoji = "🐘", grade = 3, motherTongue = "hoc", hwStatus = "NIPUN_READY", ecStatus = "DEVELOPING", ilStatus = "NIPUN_READY", lastOrfWpm = 58),
        StudentProgressEntity(studentName = "Sita Tudu", avatarEmoji = "🌼", grade = 2, motherTongue = "hoc", hwStatus = "DEVELOPING", ecStatus = "NEEDS_SUPPORT", ilStatus = "DEVELOPING", lastOrfWpm = 31)
    )

    suspend fun awardStars(delta: Int) = withContext(Dispatchers.IO) {
        if (delta > 0) profileDao.addStars(delta)
    }

    // -------------------------------------------------------------------------
    // Universal Offline Translation & Wordbook
    // -------------------------------------------------------------------------

    suspend fun translateAndSave(
        text: String,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage,
        scriptMode: TribalScriptMode
    ): UniversalTranslationResult {
        val result = translator.translate(text, sourceLang, targetLang, scriptMode)
        if (text.isNotBlank() && result.translatedText.isNotBlank()) {
            withContext(Dispatchers.IO) {
                translationDao.insert(
                    TranslationEntity(
                        sourceText = text.trim(),
                        targetText = result.translatedText,
                        targetDevaTts = result.ttsDevanagariText,
                        phoneticGuide = result.phoneticGuide,
                        sourceLang = sourceLang.code,
                        targetLang = targetLang.code,
                        engineUsed = result.engineUsed
                    )
                )
            }
        }
        return result
    }

    suspend fun toggleWordbook(transId: Long, saved: Boolean) = withContext(Dispatchers.IO) {
        translationDao.setWordbookSaved(transId, saved)
    }

    suspend fun deleteTranslation(transId: Long) = withContext(Dispatchers.IO) {
        translationDao.deleteById(transId)
    }

    // -------------------------------------------------------------------------
    // Teacher Village Wordbook (Custom Local Dialect Dictionary in Room DB)
    // -------------------------------------------------------------------------

    suspend fun saveCustomVillageWord(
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
    ) = withContext(Dispatchers.IO) {
        val cleanDeva = tribalDeva.trim()
        val autoRoman = romanPhonetic.trim().ifBlank {
            ScriptDetector.buildPronunciationHint(cleanDeva, language)
        }
        val autoNative = tribalNativeScript.trim().ifBlank {
            when (language) {
                SupportedLanguage.SANTALI -> tribalEngine.romanToOlChiki(autoRoman)
                SupportedLanguage.HO -> tribalEngine.romanToWarangCiti(autoRoman)
                else -> cleanDeva
            }
        }
        customWordDao.upsert(
            CustomWordEntity(
                wordId = wordId,
                languageCode = language.code,
                hindiTerm = hindiTerm.trim(),
                englishTerm = englishTerm.trim(),
                tribalDeva = cleanDeva,
                tribalNativeScript = autoNative,
                romanPhonetic = autoRoman,
                category = category.trim().ifBlank { "village" },
                emoji = emoji.trim().ifBlank { "🏡" },
                exampleSentence = exampleSentence.trim(),
                blockDialect = blockDialect.trim().ifBlank { "Jharkhand Block" },
                updatedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteCustomVillageWord(wordId: Long) = withContext(Dispatchers.IO) {
        customWordDao.deleteById(wordId)
    }

    // -------------------------------------------------------------------------
    // Offline Language Pack Manager
    // -------------------------------------------------------------------------

    suspend fun getLanguagePackStatuses(): List<OfflinePackStatus> = translator.getPackStatuses()
    suspend fun downloadLanguagePack(language: SupportedLanguage): Result<Unit> = translator.downloadLanguagePack(language)
    suspend fun deleteLanguagePack(language: SupportedLanguage): Result<Unit> = translator.deleteLanguagePack(language)

    // -------------------------------------------------------------------------
    // Worksheets & Interactive Persistence
    // -------------------------------------------------------------------------

    suspend fun generateAndSaveWorksheet(
        inputText: String,
        sourceLang: SupportedLanguage?,
        targetLang: SupportedLanguage,
        scriptMode: TribalScriptMode,
        grade: Int,
        difficulty: DifficultyLevel,
        autoDetectSource: Boolean = true
    ): Pair<Long, WorksheetData> {
        val ws = worksheetEngine.generateFromInput(
            rawInput = inputText,
            requestedSourceLang = sourceLang,
            targetLang = targetLang,
            scriptMode = scriptMode,
            grade = grade,
            difficulty = difficulty,
            autoDetectSource = autoDetectSource
        )
        val id = saveWorksheetToRoom(ws, inputText.take(60))
        return id to ws
    }

    suspend fun generatePackAndSave(
        packId: String,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage,
        scriptMode: TribalScriptMode,
        grade: Int,
        difficulty: DifficultyLevel
    ): Pair<Long, WorksheetData> {
        val ws = worksheetEngine.generateFromPack(
            packId = packId,
            sourceLang = sourceLang,
            targetLang = targetLang,
            scriptMode = scriptMode,
            grade = grade,
            difficulty = difficulty
        )
        val id = saveWorksheetToRoom(ws, ws.metadata.titleSource)
        return id to ws
    }

    private suspend fun saveWorksheetToRoom(ws: WorksheetData, topic: String): Long =
        withContext(Dispatchers.IO) {
            worksheetDao.upsert(
                WorksheetEntity(
                    topic = topic.ifBlank { ws.metadata.titleSource },
                    emoji = ws.metadata.emoji,
                    titleSource = ws.metadata.titleSource,
                    titleTarget = ws.metadata.titleTarget,
                    sourceLang = ws.metadata.sourceLang,
                    targetLang = ws.metadata.targetLang,
                    grade = ws.metadata.grade,
                    difficulty = ws.metadata.difficulty,
                    engineMode = ws.metadata.engineMode,
                    worksheetJson = gson.toJson(ws)
                )
            )
        }

    suspend fun getWorksheetEntity(sheetId: Long): WorksheetEntity? = withContext(Dispatchers.IO) {
        worksheetDao.findById(sheetId)
    }

    fun parseWorksheetJson(json: String): WorksheetData? =
        runCatching { gson.fromJson(json, WorksheetData::class.java) }.getOrNull()

    suspend fun recordWorksheetCompletion(sheetId: Long, result: GradeScoreResult) =
        withContext(Dispatchers.IO) {
            worksheetDao.updateBestScore(sheetId, result.percentage)
            profileDao.addStars(result.starsEarned)
            profileDao.incrementCompletedWorksheets()
        }

    suspend fun toggleWorksheetFavorite(sheetId: Long, fav: Boolean) = withContext(Dispatchers.IO) {
        worksheetDao.updateFavorite(sheetId, fav)
    }

    suspend fun deleteWorksheet(sheetId: Long) = withContext(Dispatchers.IO) {
        worksheetDao.deleteById(sheetId)
    }

    // -------------------------------------------------------------------------
    // Flashcards
    // -------------------------------------------------------------------------

    suspend fun saveWorksheetVocabAsFlashcards(ws: WorksheetData): Int = withContext(Dispatchers.IO) {
        val deck = ws.metadata.titleSource.ifBlank { ws.metadata.titleTarget }
        val cards = ws.vocabulary.map { v ->
            FlashcardEntity(
                deckName = deck,
                iconEmoji = v.iconEmoji,
                frontText = v.termSource,
                backText = v.termTarget,
                backDevaTts = v.termTargetTts.ifBlank { v.termTarget },
                pronunciationHint = v.pronunciationHint,
                exampleText = v.simpleMeaningTarget,
                sourceLang = ws.metadata.sourceLang,
                targetLang = ws.metadata.targetLang
            )
        }
        if (cards.isNotEmpty()) flashcardDao.insertAll(cards)
        cards.size
    }

    suspend fun addCustomFlashcard(
        deckName: String,
        frontText: String,
        backText: String,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage
    ) = withContext(Dispatchers.IO) {
        flashcardDao.insert(
            FlashcardEntity(
                deckName = deckName.trim().ifBlank { "My Words" },
                iconEmoji = "🌿",
                frontText = frontText.trim(),
                backText = backText.trim(),
                backDevaTts = backText.trim(),
                pronunciationHint = ScriptDetector.buildPronunciationHint(backText, targetLang),
                sourceLang = sourceLang.code,
                targetLang = targetLang.code
            )
        )
    }

    suspend fun setFlashcardMastered(cardId: Long, mastered: Boolean) = withContext(Dispatchers.IO) {
        flashcardDao.updateMastery(cardId, mastered)
        if (mastered) profileDao.addStars(2)
    }

    suspend fun deleteFlashcard(cardId: Long) = withContext(Dispatchers.IO) {
        flashcardDao.deleteById(cardId)
    }

    // -------------------------------------------------------------------------
    // OCR & PDF Export
    // -------------------------------------------------------------------------

    suspend fun scanTextbookBitmap(bitmap: Bitmap, rotationDegrees: Int = 0): Result<OcrResult> =
        ocrHelper.recognizeFromBitmap(bitmap, rotationDegrees)

    suspend fun scanTextbookUri(uri: Uri): Result<OcrResult> =
        ocrHelper.recognizeFromUri(appContext, uri)

    suspend fun exportWorksheetPdf(
        worksheet: WorksheetData,
        displayMode: WorksheetDisplayMode,
        includeAnswerKey: Boolean
    ): Result<ExportedPdfResult> =
        pdfExporter.exportWorksheet(worksheet, displayMode, includeAnswerKey)

    fun createPdfShareIntent(uri: Uri, title: String): Intent =
        pdfExporter.createShareIntent(uri, title)

    // -------------------------------------------------------------------------
    // Gamification Badges
    // -------------------------------------------------------------------------

    fun computeBadges(
        profile: UserProfileEntity,
        masteredCards: Int,
        savedSheets: Int,
        customWordsCount: Int
    ): List<StarBadge> = listOf(
        StarBadge("johar_spark", "🦉", "Johar Welcome!", "Started learning with Birsa the Owl", profile.starsCount >= 10),
        StarBadge("sarna_explorer", "🌳", "Sarna Explorer", "Created your first bilingual worksheet", savedSheets >= 1),
        StarBadge("quiz_champion", "🏆", "Quiz Champion", "Completed 3 offline worksheets", profile.worksheetsCompleted >= 3),
        StarBadge("word_builder", "🃏", "Word Collector", "Mastered 5 bilingual flashcards", masteredCards >= 5),
        StarBadge("streak_fire", "🔥", "3-Day Learner", "Learned 3 days in a row", profile.streakDays >= 3),
        StarBadge("village_keeper", "🏡", "Dialect Keeper", "Added a custom word to Village Wordbook", customWordsCount >= 1)
    )

    private fun defaultJharkhandStarterFlashcards(): List<FlashcardEntity> = listOf(
        FlashcardEntity(
            deckName = "Santali Starter (संताली)",
            iconEmoji = "🙏",
            frontText = "नमस्ते (Hello)",
            backText = "जोहार • ᱡᱚᱦᱟᱨ",
            backDevaTts = "जोहार",
            pronunciationHint = "johar",
            exampleText = "सेताक् जोहार! (Good morning!)",
            sourceLang = "hi",
            targetLang = "sat"
        ),
        FlashcardEntity(
            deckName = "Santali Starter (संताली)",
            iconEmoji = "💧",
            frontText = "पानी (Water)",
            backText = "दाक् • ᱫᱟᱜ",
            backDevaTts = "दाक्",
            pronunciationHint = "dag",
            exampleText = "दाक् बांचाव मे (Save water)",
            sourceLang = "hi",
            targetLang = "sat"
        ),
        FlashcardEntity(
            deckName = "Santali Starter (संताली)",
            iconEmoji = "🌳",
            frontText = "पेड़ (Tree)",
            backText = "दारे • ᱫᱟᱨᱮ",
            backDevaTts = "दारे",
            pronunciationHint = "dare",
            exampleText = "सरजोम दारे (Sal tree)",
            sourceLang = "hi",
            targetLang = "sat"
        ),
        FlashcardEntity(
            deckName = "Ho & Mundari Starter",
            iconEmoji = "☀️",
            frontText = "सूरज (Sun)",
            backText = "सिंगी",
            backDevaTts = "सिंगी",
            pronunciationHint = "singi",
            exampleText = "सिंगी मरसल ओमआ (Sun gives light)",
            sourceLang = "hi",
            targetLang = "hoc"
        ),
        FlashcardEntity(
            deckName = "Ho & Mundari Starter",
            iconEmoji = "⭐",
            frontText = "तारा (Star)",
            backText = "इपिल",
            backDevaTts = "इपिल",
            pronunciationHint = "ipil",
            exampleText = "निदा रे इपिल नेलोःआ (Stars shine at night)",
            sourceLang = "hi",
            targetLang = "unr"
        ),
        FlashcardEntity(
            deckName = "Ho & Mundari Starter",
            iconEmoji = "🏫",
            frontText = "विद्यालय (School)",
            backText = "इतुन ओड़ाः",
            backDevaTts = "इतुन ओड़ाः",
            pronunciationHint = "itun ora",
            exampleText = "अइङ इतुन ओड़ाः ते सेनोःआ",
            sourceLang = "hi",
            targetLang = "unr"
        )
    )

    companion object {
        @Volatile
        private var INSTANCE: OfflineRepository? = null

        fun getInstance(context: Context): OfflineRepository =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: OfflineRepository(context.applicationContext).also { INSTANCE = it }
            }
    }
}
