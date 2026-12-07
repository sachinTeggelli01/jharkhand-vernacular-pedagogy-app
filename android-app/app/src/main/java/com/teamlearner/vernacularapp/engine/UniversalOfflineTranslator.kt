package com.teamlearner.vernacularapp.engine

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import com.teamlearner.vernacularapp.model.DictionaryEntry
import com.teamlearner.vernacularapp.model.OfflinePackStatus
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.model.TribalScriptMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

data class UniversalTranslationResult(
    val translatedText: String,
    val ttsDevanagariText: String,
    val phoneticGuide: String,
    val engineUsed: String, // "jharkhand_tribal" | "village_wordbook" | "offline_pivot" | "offline_mlkit" | "offline_glossary" | "same_language"
    val isMlKitModelMissing: Boolean = false,
    val usedCustomTeacherWord: Boolean = false
)

/**
 * 12-Language Universal Offline Translation Router.
 *
 * - Direct Tribal Path: Hindi / English / Santali / Ho / Mundari <-> Santali / Ho / Mundari
 *   via JharkhandTribalEngine (100% built-in offline, zero downloads!).
 * - Offline Pivot Path: Any major Indian language (Marathi, Tamil, Bengali, Telugu, etc.)
 *   <-> Santali / Ho / Mundari pivots offline through Hindi (ML Kit or bundled glossary).
 * - Major-to-Major Path: ML Kit On-Device (17.0.3) + 391-term cold-start `offline_dictionary.json`.
 */
class UniversalOfflineTranslator(
    private val context: Context,
    val tribalEngine: JharkhandTribalEngine,
    private val gson: Gson = Gson()
) {
    private val modelManager: RemoteModelManager by lazy { RemoteModelManager.getInstance() }
    private val translatorCache = ConcurrentHashMap<String, Translator>()
    private val dictMutex = Mutex()

    @Volatile
    private var cachedMajorDict: List<DictionaryEntry>? = null

    @Volatile
    private var indexedMajorDict: Map<String, Map<String, DictionaryEntry>>? = null

    private val directTribalSupported = setOf(
        SupportedLanguage.SANTALI,
        SupportedLanguage.HO,
        SupportedLanguage.MUNDARI,
        SupportedLanguage.HINDI,
        SupportedLanguage.ENGLISH
    )

    suspend fun translate(
        text: String,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage,
        scriptMode: TribalScriptMode = TribalScriptMode.DEVANAGARI
    ): UniversalTranslationResult {
        val clean = text.trim()
        if (clean.isEmpty()) return UniversalTranslationResult("", "", "", "same_language")
        if (sourceLang == targetLang) {
            return UniversalTranslationResult(
                translatedText = clean,
                ttsDevanagariText = clean,
                phoneticGuide = ScriptDetector.buildPronunciationHint(clean, targetLang),
                engineUsed = "same_language"
            )
        }

        // Case 1: Direct Jharkhand Tribal Path (zero downloads required!)
        if ((sourceLang.isJharkhandTribal || targetLang.isJharkhandTribal) &&
            sourceLang in directTribalSupported && targetLang in directTribalSupported
        ) {
            val out = tribalEngine.translateDirect(clean, sourceLang, targetLang, scriptMode)
            return UniversalTranslationResult(
                translatedText = out.displayText,
                ttsDevanagariText = out.devanagariTtsText,
                phoneticGuide = out.romanPhonetic,
                engineUsed = if (out.usedCustomTeacherWord) "village_wordbook" else "jharkhand_tribal",
                isMlKitModelMissing = false,
                usedCustomTeacherWord = out.usedCustomTeacherWord
            )
        }

        // Case 2: Offline Pivot Path — Major Indian (e.g. Marathi/Tamil/Bengali) -> Tribal (Santali/Ho/Mundari)
        if (!sourceLang.isJharkhandTribal && targetLang.isJharkhandTribal) {
            val pivotHi = translateMajorPair(clean, sourceLang, SupportedLanguage.HINDI)
            val tribalOut = tribalEngine.translateDirect(
                text = pivotHi.translatedText,
                sourceLang = SupportedLanguage.HINDI,
                targetLang = targetLang,
                scriptMode = scriptMode
            )
            return UniversalTranslationResult(
                translatedText = tribalOut.displayText,
                ttsDevanagariText = tribalOut.devanagariTtsText,
                phoneticGuide = tribalOut.romanPhonetic,
                engineUsed = if (tribalOut.usedCustomTeacherWord) "village_wordbook" else "offline_pivot",
                isMlKitModelMissing = pivotHi.isMlKitModelMissing,
                usedCustomTeacherWord = tribalOut.usedCustomTeacherWord
            )
        }

        // Case 3: Offline Pivot Path — Tribal (Santali/Ho/Mundari) -> Major Indian (Marathi/Tamil/Bengali)
        if (sourceLang.isJharkhandTribal && !targetLang.isJharkhandTribal) {
            val toHindi = tribalEngine.translateDirect(
                text = clean,
                sourceLang = sourceLang,
                targetLang = SupportedLanguage.HINDI,
                scriptMode = TribalScriptMode.DEVANAGARI
            )
            val finalMajor = translateMajorPair(toHindi.displayText, SupportedLanguage.HINDI, targetLang)
            return UniversalTranslationResult(
                translatedText = finalMajor.translatedText,
                ttsDevanagariText = finalMajor.translatedText,
                phoneticGuide = ScriptDetector.buildPronunciationHint(finalMajor.translatedText, targetLang),
                engineUsed = "offline_pivot",
                isMlKitModelMissing = finalMajor.isMlKitModelMissing,
                usedCustomTeacherWord = toHindi.usedCustomTeacherWord
            )
        }

        // Case 4: Major <-> Major Indian / English pair
        return translateMajorPair(clean, sourceLang, targetLang)
    }

    private suspend fun translateMajorPair(
        text: String,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage
    ): UniversalTranslationResult {
        if (sourceLang == targetLang) {
            return UniversalTranslationResult(text, text, ScriptDetector.buildPronunciationHint(text, targetLang), "same_language")
        }

        // Fast exact glossary check
        lookupMajorEntry(text, sourceLang)?.let { entry ->
            val mapped = entry.wordFor(targetLang.code).trim()
            if (mapped.isNotEmpty()) {
                return UniversalTranslationResult(
                    translatedText = mapped,
                    ttsDevanagariText = mapped,
                    phoneticGuide = ScriptDetector.buildPronunciationHint(mapped, targetLang),
                    engineUsed = "offline_glossary",
                    isMlKitModelMissing = false
                )
            }
        }

        // On-device ML Kit translation if packs are stored locally
        val mlReady = isMlKitPairReady(sourceLang, targetLang)
        if (mlReady) {
            val mlOut = withContext(Dispatchers.IO) {
                runCatching {
                    getOrCreateTranslator(sourceLang, targetLang)?.translate(text)?.await()
                }.getOrNull()
            }
            if (!mlOut.isNullOrBlank()) {
                val cleanOut = mlOut.trim()
                return UniversalTranslationResult(
                    translatedText = cleanOut,
                    ttsDevanagariText = cleanOut,
                    phoneticGuide = ScriptDetector.buildPronunciationHint(cleanOut, targetLang),
                    engineUsed = "offline_mlkit",
                    isMlKitModelMissing = false
                )
            }
        }

        // Cold-start offline major glossary bridge (works in Airplane Mode!)
        val bridged = bridgeWithMajorDictionary(text, sourceLang, targetLang)
        return UniversalTranslationResult(
            translatedText = bridged,
            ttsDevanagariText = bridged,
            phoneticGuide = ScriptDetector.buildPronunciationHint(bridged, targetLang),
            engineUsed = "offline_glossary",
            isMlKitModelMissing = !mlReady
        )
    }

    // -------------------------------------------------------------------------
    // Offline Language Pack Manager (12 Languages)
    // -------------------------------------------------------------------------

    suspend fun getPackStatuses(): List<OfflinePackStatus> = withContext(Dispatchers.IO) {
        SupportedLanguage.entries.map { lang ->
            if (lang.isJharkhandTribal) {
                OfflinePackStatus(
                    language = lang,
                    isDownloaded = true,
                    isDownloading = false,
                    isBuiltIn = true,
                    estimatedSizeMb = 0
                )
            } else {
                OfflinePackStatus(
                    language = lang,
                    isDownloaded = isMlKitModelDownloaded(lang),
                    isDownloading = false,
                    isBuiltIn = false,
                    estimatedSizeMb = if (lang == SupportedLanguage.ENGLISH) 28 else 30
                )
            }
        }
    }

    suspend fun isMlKitModelDownloaded(lang: SupportedLanguage): Boolean = withContext(Dispatchers.IO) {
        val code = lang.mlKitCode ?: return@withContext true
        runCatching {
            val model = TranslateRemoteModel.Builder(code).build()
            modelManager.isModelDownloaded(model).await()
        }.getOrDefault(false)
    }

    suspend fun isMlKitPairReady(source: SupportedLanguage, target: SupportedLanguage): Boolean {
        if (source == target) return true
        if (source.mlKitCode == null || target.mlKitCode == null) return false
        val srcOk = isMlKitModelDownloaded(source)
        val tgtOk = isMlKitModelDownloaded(target)
        val enOk = if (source == SupportedLanguage.ENGLISH || target == SupportedLanguage.ENGLISH) {
            true
        } else {
            isMlKitModelDownloaded(SupportedLanguage.ENGLISH)
        }
        return srcOk && tgtOk && enOk
    }

    suspend fun downloadLanguagePack(lang: SupportedLanguage): Result<Unit> = withContext(Dispatchers.IO) {
        val code = lang.mlKitCode ?: return@withContext Result.success(Unit)
        runCatching {
            val conditions = DownloadConditions.Builder().build()
            val model = TranslateRemoteModel.Builder(code).build()
            modelManager.download(model, conditions).await()
            if (lang != SupportedLanguage.ENGLISH) {
                val enModel = TranslateRemoteModel.Builder(TranslateLanguage.ENGLISH).build()
                val enReady = runCatching { modelManager.isModelDownloaded(enModel).await() }.getOrDefault(false)
                if (!enReady) {
                    modelManager.download(enModel, conditions).await()
                }
            }
            Unit
        }
    }

    suspend fun deleteLanguagePack(lang: SupportedLanguage): Result<Unit> = withContext(Dispatchers.IO) {
        val code = lang.mlKitCode ?: return@withContext Result.success(Unit)
        runCatching {
            val model = TranslateRemoteModel.Builder(code).build()
            modelManager.deleteDownloadedModel(model).await()
            val staleKeys = translatorCache.keys.filter {
                it.startsWith("${lang.code}->") || it.endsWith("->${lang.code}")
            }
            for (k in staleKeys) translatorCache.remove(k)?.close()
            Unit
        }
    }

    // -------------------------------------------------------------------------
    // Major Dictionary Helpers (Cold-start fallback + Distractor Pool)
    // -------------------------------------------------------------------------

    suspend fun getMajorDictionary(): List<DictionaryEntry> {
        cachedMajorDict?.let { return it }
        return dictMutex.withLock {
            cachedMajorDict?.let { return it }
            val loaded = withContext(Dispatchers.IO) {
                runCatching {
                    context.assets.open("offline_dictionary.json").bufferedReader(Charsets.UTF_8).use { reader ->
                        val type = object : TypeToken<List<DictionaryEntry>>() {}.type
                        gson.fromJson<List<DictionaryEntry>>(reader, type) ?: emptyList()
                    }
                }.getOrDefault(emptyList())
            }
            val map = mutableMapOf<String, MutableMap<String, DictionaryEntry>>()
            for (lang in SupportedLanguage.majorIndianLanguages) {
                map[lang.code] = mutableMapOf()
            }
            for (entry in loaded) {
                for (lang in SupportedLanguage.majorIndianLanguages) {
                    val key = normalizeKey(entry.wordFor(lang.code))
                    if (key.isNotEmpty()) map[lang.code]?.putIfAbsent(key, entry)
                }
            }
            cachedMajorDict = loaded
            indexedMajorDict = map
            loaded
        }
    }

    suspend fun lookupMajorEntry(term: String, lang: SupportedLanguage): DictionaryEntry? {
        if (lang.isJharkhandTribal) return null
        getMajorDictionary()
        val key = normalizeKey(term)
        if (key.isEmpty()) return null
        val exact = indexedMajorDict?.get(lang.code)?.get(key)
        if (exact != null) return exact
        if (lang == SupportedLanguage.ENGLISH && key.length > 3 && key.endsWith("s")) {
            return indexedMajorDict?.get("en")?.get(key.dropLast(1))
        }
        return null
    }

    suspend fun getDistractorsForTarget(
        correctWord: String,
        category: String?,
        targetLang: SupportedLanguage,
        scriptMode: TribalScriptMode,
        count: Int = 3
    ): List<String> {
        val normCorrect = normalizeKey(correctWord)
        if (targetLang.isJharkhandTribal) {
            val allLex = tribalEngine.getAllLexicon()
            val sameCat = allLex
                .filter { category != null && it.category.equals(category, ignoreCase = true) }
                .map { tribalEngine.lexiconDisplay(it, targetLang, scriptMode) }
                .filter { it.isNotBlank() && normalizeKey(it) != normCorrect }
                .distinct()
            val pool = if (sameCat.size >= count) sameCat else {
                (sameCat + allLex.map { tribalEngine.lexiconDisplay(it, targetLang, scriptMode) })
                    .filter { it.isNotBlank() && normalizeKey(it) != normCorrect }
                    .distinct()
            }
            return pool.take(count)
        }
        val entries = getMajorDictionary()
        val sameCat = entries
            .filter { category != null && it.category.equals(category, ignoreCase = true) }
            .map { it.wordFor(targetLang.code).trim() }
            .filter { it.isNotEmpty() && normalizeKey(it) != normCorrect }
            .distinct()
        val pool = if (sameCat.size >= count) sameCat else {
            (sameCat + entries.map { it.wordFor(targetLang.code).trim() })
                .filter { it.isNotEmpty() && normalizeKey(it) != normCorrect }
                .distinct()
        }
        return pool.take(count)
    }

    private suspend fun bridgeWithMajorDictionary(
        text: String,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage
    ): String {
        val entries = getMajorDictionary()
        if (entries.isEmpty()) return text
        var working = text
        var hits = 0

        val phrases = entries
            .mapNotNull { e ->
                val s = e.wordFor(sourceLang.code).trim()
                val t = e.wordFor(targetLang.code).trim()
                if (s.contains(' ') && s.length >= 4 && t.isNotEmpty()) Triple(s, t, s.length) else null
            }
            .sortedByDescending { it.third }

        for ((s, t, _) in phrases) {
            val rx = Regex(Regex.escape(s), RegexOption.IGNORE_CASE)
            if (rx.containsMatchIn(working)) {
                working = rx.replace(working, Regex.escapeReplacement(t))
                hits++
            }
        }

        val sb = StringBuilder()
        val buf = StringBuilder()

        suspend fun flush() {
            if (buf.isEmpty()) return
            val w = buf.toString()
            buf.setLength(0)
            val entry = lookupMajorEntry(w, sourceLang)
            val mapped = entry?.wordFor(targetLang.code)?.trim()
            if (!mapped.isNullOrEmpty()) {
                sb.append(mapped)
                hits++
            } else {
                sb.append(w)
            }
        }

        for (ch in working) {
            val type = Character.getType(ch)
            val isWord = Character.isLetter(ch) ||
                type == Character.NON_SPACING_MARK.toInt() ||
                type == Character.COMBINING_SPACING_MARK.toInt()
            if (isWord) buf.append(ch) else {
                flush()
                sb.append(ch)
            }
        }
        flush()
        return if (hits > 0) sb.toString().trim() else text
    }

    private fun getOrCreateTranslator(
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage
    ): Translator? {
        val srcCode = sourceLang.mlKitCode ?: return null
        val tgtCode = targetLang.mlKitCode ?: return null
        val key = "${sourceLang.code}->${targetLang.code}"
        return translatorCache.computeIfAbsent(key) {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(srcCode)
                .setTargetLanguage(tgtCode)
                .build()
            Translation.getClient(options)
        }
    }

    private fun normalizeKey(input: String): String =
        input.trim()
            .lowercase(Locale.ROOT)
            .replace(Regex("[.,?!।॥\u1C7E;:\"'()\\[\\]]"), "")
            .replace(Regex("\\s+"), " ")

    fun close() {
        translatorCache.values.forEach { runCatching { it.close() } }
        translatorCache.clear()
    }
}
