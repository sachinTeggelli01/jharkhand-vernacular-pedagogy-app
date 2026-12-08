package com.teamlearner.vernacularapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {

    @Query("SELECT * FROM user_profiles WHERE user_id = 1 LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE user_id = 1 LIMIT 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfileEntity)

    @Query("UPDATE user_profiles SET stars_count = stars_count + :delta WHERE user_id = 1")
    suspend fun addStars(delta: Int)

    @Query("UPDATE user_profiles SET worksheets_completed = worksheets_completed + 1 WHERE user_id = 1")
    suspend fun incrementCompletedWorksheets()

    @Query("UPDATE user_profiles SET source_lang = :src, mother_tongue = :tgt WHERE user_id = 1")
    suspend fun updateLanguagePair(src: String, tgt: String)

    @Query("UPDATE user_profiles SET tribal_script_mode = :mode WHERE user_id = 1")
    suspend fun updateTribalScriptMode(mode: String)

    @Query("UPDATE user_profiles SET streak_days = :streak, last_active_day = :day WHERE user_id = 1")
    suspend fun updateStreak(streak: Int, day: String)

    @Query("UPDATE user_profiles SET grade = :grade WHERE user_id = 1")
    suspend fun updateGrade(grade: Int)
}

@Dao
interface TranslationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TranslationEntity): Long

    @Query("SELECT * FROM translations ORDER BY created_at_ms DESC LIMIT 80")
    fun observeRecent(): Flow<List<TranslationEntity>>

    @Query("SELECT * FROM translations WHERE is_saved_wordbook = 1 ORDER BY created_at_ms DESC")
    fun observeSavedWordbook(): Flow<List<TranslationEntity>>

    @Query("UPDATE translations SET is_saved_wordbook = :saved WHERE trans_id = :transId")
    suspend fun setWordbookSaved(transId: Long, saved: Boolean)

    @Query("DELETE FROM translations WHERE trans_id = :transId")
    suspend fun deleteById(transId: Long)
}

@Dao
interface WorksheetDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: WorksheetEntity): Long

    @Query("SELECT * FROM worksheets ORDER BY created_at_ms DESC")
    fun observeAll(): Flow<List<WorksheetEntity>>

    @Query("SELECT * FROM worksheets ORDER BY created_at_ms DESC LIMIT :limit")
    fun observeRecent(limit: Int = 3): Flow<List<WorksheetEntity>>

    @Query("SELECT * FROM worksheets WHERE sheet_id = :sheetId LIMIT 1")
    suspend fun findById(sheetId: Long): WorksheetEntity?

    @Query("UPDATE worksheets SET best_score_pct = MAX(COALESCE(best_score_pct, 0), :scorePct) WHERE sheet_id = :sheetId")
    suspend fun updateBestScore(sheetId: Long, scorePct: Int)

    @Query("UPDATE worksheets SET is_favorite = :favorite WHERE sheet_id = :sheetId")
    suspend fun updateFavorite(sheetId: Long, favorite: Boolean)

    @Query("DELETE FROM worksheets WHERE sheet_id = :sheetId")
    suspend fun deleteById(sheetId: Long)
}

@Dao
interface FlashcardDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cards: List<FlashcardEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: FlashcardEntity): Long

    @Query("SELECT * FROM flashcards ORDER BY created_at_ms DESC")
    fun observeAll(): Flow<List<FlashcardEntity>>

    @Query("SELECT DISTINCT deck_name FROM flashcards ORDER BY deck_name ASC")
    fun observeDeckNames(): Flow<List<String>>

    @Query("UPDATE flashcards SET is_mastered = :mastered, review_count = review_count + 1 WHERE card_id = :cardId")
    suspend fun updateMastery(cardId: Long, mastered: Boolean)

    @Query("SELECT COUNT(*) FROM flashcards WHERE is_mastered = 1")
    fun observeMasteredCount(): Flow<Int>

    @Query("DELETE FROM flashcards WHERE card_id = :cardId")
    suspend fun deleteById(cardId: Long)
}

@Dao
interface LexiconDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entries: List<LexiconEntryEntity>)

    @Query("SELECT COUNT(*) FROM jharkhand_lexicon")
    suspend fun count(): Int

    @Query("SELECT * FROM jharkhand_lexicon ORDER BY category ASC, concept_id ASC")
    suspend fun getAll(): List<LexiconEntryEntity>

    @Query("SELECT * FROM jharkhand_lexicon WHERE category = :category ORDER BY concept_id ASC")
    suspend fun getByCategory(category: String): List<LexiconEntryEntity>

    @Query("SELECT * FROM jharkhand_lexicon WHERE concept_id IN (:ids)")
    suspend fun getByConceptIds(ids: List<String>): List<LexiconEntryEntity>
}

@Dao
interface CustomWordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(word: CustomWordEntity): Long

    @Query("SELECT * FROM custom_village_words ORDER BY updated_at_ms DESC")
    fun observeAll(): Flow<List<CustomWordEntity>>

    @Query("SELECT * FROM custom_village_words ORDER BY updated_at_ms DESC")
    suspend fun getAllOnce(): List<CustomWordEntity>

    @Query("SELECT * FROM custom_village_words WHERE language_code = :langCode ORDER BY updated_at_ms DESC")
    fun observeByLanguage(langCode: String): Flow<List<CustomWordEntity>>

    @Query("DELETE FROM custom_village_words WHERE word_id = :wordId")
    suspend fun deleteById(wordId: Long)
}

@Dao
interface StudentProgressDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(student: StudentProgressEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(students: List<StudentProgressEntity>)

    @Query("SELECT COUNT(*) FROM student_progress")
    suspend fun count(): Int

    @Query("SELECT * FROM student_progress ORDER BY grade ASC, student_name ASC")
    fun observeAll(): Flow<List<StudentProgressEntity>>

    @Query("SELECT * FROM student_progress ORDER BY grade ASC, student_name ASC")
    suspend fun getAllOnce(): List<StudentProgressEntity>

    @Query("UPDATE student_progress SET hw_status = :status, synced_to_diksha = 0, updated_at_ms = :now WHERE student_id = :id")
    suspend fun updateHwStatus(id: Long, status: String, now: Long = System.currentTimeMillis())

    @Query("UPDATE student_progress SET ec_status = :status, synced_to_diksha = 0, updated_at_ms = :now WHERE student_id = :id")
    suspend fun updateEcStatus(id: Long, status: String, now: Long = System.currentTimeMillis())

    @Query("UPDATE student_progress SET il_status = :status, synced_to_diksha = 0, updated_at_ms = :now WHERE student_id = :id")
    suspend fun updateIlStatus(id: Long, status: String, now: Long = System.currentTimeMillis())

    @Query("UPDATE student_progress SET last_orf_wpm = :wpm, synced_to_diksha = 0, updated_at_ms = :now WHERE student_id = :id")
    suspend fun updateOrfWpm(id: Long, wpm: Int, now: Long = System.currentTimeMillis())

    @Query("UPDATE student_progress SET synced_to_diksha = 1 WHERE synced_to_diksha = 0")
    suspend fun markAllSynced()

    @Query("DELETE FROM student_progress WHERE student_id = :id")
    suspend fun deleteById(id: Long)
}
