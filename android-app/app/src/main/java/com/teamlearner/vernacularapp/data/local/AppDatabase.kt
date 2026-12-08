package com.teamlearner.vernacularapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken

class AppTypeConverters {
    private val gson: Gson = GsonBuilder().disableHtmlEscaping().create()

    @TypeConverter
    fun fromStringList(list: List<String>?): String = gson.toJson(list ?: emptyList<String>())

    @TypeConverter
    fun toStringList(json: String?): List<String> {
        if (json.isNullOrBlank()) return emptyList()
        val type = object : TypeToken<List<String>>() {}.type
        return runCatching { gson.fromJson<List<String>>(json, type) }.getOrDefault(emptyList())
    }
}

@Database(
    entities = [
        UserProfileEntity::class,
        TranslationEntity::class,
        WorksheetEntity::class,
        FlashcardEntity::class,
        LexiconEntryEntity::class,
        CustomWordEntity::class,
        StudentProgressEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(AppTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userProfileDao(): UserProfileDao
    abstract fun translationDao(): TranslationDao
    abstract fun worksheetDao(): WorksheetDao
    abstract fun flashcardDao(): FlashcardDao
    abstract fun lexiconDao(): LexiconDao
    abstract fun customWordDao(): CustomWordDao
    abstract fun studentProgressDao(): StudentProgressDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "learn_vernacular_jharkhand_v4.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
