package com.teamlearner.vernacularapp.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey
    @ColumnInfo(name = "user_id") val userId: Int = 1,
    @ColumnInfo(name = "name") val name: String = "Birsa",
    @ColumnInfo(name = "avatar_emoji") val avatarEmoji: String = "🦉",
    @ColumnInfo(name = "role") val role: String = "student", // "student" | "teacher"
    @ColumnInfo(name = "source_lang") val sourceLang: String = "hi",
    @ColumnInfo(name = "mother_tongue") val motherTongue: String = "sat",
    @ColumnInfo(name = "tribal_script_mode") val tribalScriptMode: String = "devanagari", // "devanagari" | "native"
    @ColumnInfo(name = "grade") val grade: Int = 3,
    @ColumnInfo(name = "stars_count") val starsCount: Int = 15,
    @ColumnInfo(name = "streak_days") val streakDays: Int = 1,
    @ColumnInfo(name = "last_active_day") val lastActiveDay: String = "",
    @ColumnInfo(name = "worksheets_completed") val worksheetsCompleted: Int = 0,
    @ColumnInfo(name = "onboarding_done") val onboardingDone: Boolean = false
)

@Entity(
    tableName = "translations",
    indices = [Index(value = ["created_at_ms"])]
)
data class TranslationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "trans_id") val transId: Long = 0L,
    @ColumnInfo(name = "source_text") val sourceText: String,
    @ColumnInfo(name = "target_text") val targetText: String,
    @ColumnInfo(name = "target_deva_tts") val targetDevaTts: String = "",
    @ColumnInfo(name = "phonetic_guide") val phoneticGuide: String = "",
    @ColumnInfo(name = "source_lang") val sourceLang: String,
    @ColumnInfo(name = "target_lang") val targetLang: String,
    @ColumnInfo(name = "engine_used") val engineUsed: String = "jharkhand_tribal",
    @ColumnInfo(name = "is_saved_wordbook") val isSavedWordbook: Boolean = false,
    @ColumnInfo(name = "created_at_ms") val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "worksheets",
    indices = [
        Index(value = ["created_at_ms"]),
        Index(value = ["grade", "target_lang"])
    ]
)
data class WorksheetEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "sheet_id") val sheetId: Long = 0L,
    @ColumnInfo(name = "topic") val topic: String,
    @ColumnInfo(name = "emoji") val emoji: String = "🌳",
    @ColumnInfo(name = "title_source") val titleSource: String,
    @ColumnInfo(name = "title_target") val titleTarget: String,
    @ColumnInfo(name = "source_lang") val sourceLang: String,
    @ColumnInfo(name = "target_lang") val targetLang: String,
    @ColumnInfo(name = "grade") val grade: Int,
    @ColumnInfo(name = "difficulty") val difficulty: String,
    @ColumnInfo(name = "engine_mode") val engineMode: String,
    @ColumnInfo(name = "worksheet_json") val worksheetJson: String,
    @ColumnInfo(name = "best_score_pct") val bestScorePct: Int? = null,
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean = false,
    @ColumnInfo(name = "created_at_ms") val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "flashcards",
    indices = [
        Index(value = ["deck_name"]),
        Index(value = ["created_at_ms"])
    ]
)
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "card_id") val cardId: Long = 0L,
    @ColumnInfo(name = "deck_name") val deckName: String,
    @ColumnInfo(name = "icon_emoji") val iconEmoji: String = "🃏",
    @ColumnInfo(name = "front_text") val frontText: String,
    @ColumnInfo(name = "back_text") val backText: String,
    @ColumnInfo(name = "back_deva_tts") val backDevaTts: String = "",
    @ColumnInfo(name = "pronunciation_hint") val pronunciationHint: String = "",
    @ColumnInfo(name = "example_text") val exampleText: String = "",
    @ColumnInfo(name = "source_lang") val sourceLang: String,
    @ColumnInfo(name = "target_lang") val targetLang: String,
    @ColumnInfo(name = "is_mastered") val isMastered: Boolean = false,
    @ColumnInfo(name = "review_count") val reviewCount: Int = 0,
    @ColumnInfo(name = "created_at_ms") val createdAtMs: Long = System.currentTimeMillis()
)

/**
 * Seeded from `assets/jharkhand_lexicon.json` on first launch — powers 100% offline
 * Santali, Ho, and Mundari translation, picture-word bridges, and cross-lingual worksheets.
 */
@Entity(
    tableName = "jharkhand_lexicon",
    indices = [
        Index(value = ["category"]),
        Index(value = ["en"]),
        Index(value = ["hi"])
    ]
)
data class LexiconEntryEntity(
    @PrimaryKey
    @ColumnInfo(name = "concept_id") val conceptId: String,
    @ColumnInfo(name = "category") val category: String,
    @ColumnInfo(name = "emoji") val emoji: String,
    @ColumnInfo(name = "en") val en: String,
    @ColumnInfo(name = "hi") val hi: String,
    @ColumnInfo(name = "sat_deva") val satDeva: String,
    @ColumnInfo(name = "sat_olchiki") val satOlchiki: String,
    @ColumnInfo(name = "sat_roman") val satRoman: String,
    @ColumnInfo(name = "hoc_deva") val hocDeva: String,
    @ColumnInfo(name = "hoc_warang") val hocWarang: String,
    @ColumnInfo(name = "hoc_roman") val hocRoman: String,
    @ColumnInfo(name = "unr_deva") val unrDeva: String,
    @ColumnInfo(name = "unr_roman") val unrRoman: String,
    @ColumnInfo(name = "example_hi") val exampleHi: String = "",
    @ColumnInfo(name = "example_sat_deva") val exampleSatDeva: String = "",
    @ColumnInfo(name = "example_hoc_deva") val exampleHocDeva: String = "",
    @ColumnInfo(name = "example_unr_deva") val exampleUnrDeva: String = ""
)

/**
 * Village Wordbook / Teacher Dictionary Studio:
 * Allows rural Jharkhand teachers (Dumka, Chaibasa, Khunti, Gumla, Simdega, etc.)
 * to add or override local dialect words & classroom phrases directly in Room DB.
 * Picked up immediately by JharkhandTribalEngine & OfflineWorksheetEngine.
 */
@Entity(
    tableName = "custom_village_words",
    indices = [
        Index(value = ["language_code"]),
        Index(value = ["hindi_term"]),
        Index(value = ["english_term"])
    ]
)
data class CustomWordEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "word_id") val wordId: Long = 0L,
    @ColumnInfo(name = "language_code") val languageCode: String, // "sat" | "hoc" | "unr"
    @ColumnInfo(name = "hindi_term") val hindiTerm: String,
    @ColumnInfo(name = "english_term") val englishTerm: String = "",
    @ColumnInfo(name = "tribal_deva") val tribalDeva: String,
    @ColumnInfo(name = "tribal_native_script") val tribalNativeScript: String = "",
    @ColumnInfo(name = "roman_phonetic") val romanPhonetic: String = "",
    @ColumnInfo(name = "category") val category: String = "village",
    @ColumnInfo(name = "emoji") val emoji: String = "🏡",
    @ColumnInfo(name = "example_sentence") val exampleSentence: String = "",
    @ColumnInfo(name = "block_dialect") val blockDialect: String = "Local Block",
    @ColumnInfo(name = "updated_at_ms") val updatedAtMs: Long = System.currentTimeMillis()
)

/**
 * Offline Oral Reading Fluency (ORF) & NIPUN Bharat 3-Goal Student Pulse Tracker:
 * Tracks Balvatika..Class 3 students across Goal 1 (HW: Health & Wellbeing),
 * Goal 2 (EC: Effective Communicators), Goal 3 (IL: Involved Learners),
 * and Grade 3 Lakshya Oral Reading Fluency (60 WPM target).
 */
@Entity(
    tableName = "student_progress",
    indices = [Index(value = ["grade"]), Index(value = ["updated_at_ms"])]
)
data class StudentProgressEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "student_id") val studentId: Long = 0L,
    @ColumnInfo(name = "student_name") val studentName: String,
    @ColumnInfo(name = "avatar_emoji") val avatarEmoji: String = "🧒",
    @ColumnInfo(name = "grade") val grade: Int = 1, // 0 = Balvatika, 1..3 = Class 1..3
    @ColumnInfo(name = "mother_tongue") val motherTongue: String = "sat",
    @ColumnInfo(name = "hw_status") val hwStatus: String = "DEVELOPING", // NEEDS_SUPPORT | DEVELOPING | NIPUN_READY
    @ColumnInfo(name = "ec_status") val ecStatus: String = "DEVELOPING",
    @ColumnInfo(name = "il_status") val ilStatus: String = "DEVELOPING",
    @ColumnInfo(name = "last_orf_wpm") val lastOrfWpm: Int = 0,
    @ColumnInfo(name = "synced_to_diksha") val syncedToDiksha: Boolean = false,
    @ColumnInfo(name = "updated_at_ms") val updatedAtMs: Long = System.currentTimeMillis()
)
