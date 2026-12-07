package com.teamlearner.vernacularapp.engine

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.teamlearner.vernacularapp.data.local.CustomWordDao
import com.teamlearner.vernacularapp.data.local.CustomWordEntity
import com.teamlearner.vernacularapp.data.local.LexiconDao
import com.teamlearner.vernacularapp.data.local.LexiconEntryEntity
import com.teamlearner.vernacularapp.model.JharkhandLexiconJsonItem
import com.teamlearner.vernacularapp.model.JharkhandPhraseJsonItem
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.model.TribalScriptMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.Locale

data class TribalTranslationOutput(
    val displayText: String,
    val devanagariTtsText: String,
    val romanPhonetic: String,
    val matchedTokenCount: Int,
    val usedCustomTeacherWord: Boolean = false
)

/**
 * 100% Built-In Offline Jharkhand Tribal Language Engine (Santali, Ho, Mundari).
 *
 * Works immediately out-of-the-box in Airplane Mode with ZERO downloads:
 * 1. Live Teacher Village Wordbook overrides (Room CustomWordDao) checked FIRST.
 * 2. 50 curated Jharkhand classroom & village phrases (`jharkhand_phrases.json`).
 * 3. 373-concept Munda primary-school lexicon seeded in Room DB (`jharkhand_lexicon.json`).
 * 4. Longest-match phrase replacement + Hindi/Munda morphological suffix stripping.
 * 5. Dual-script rendering (Devanagari vs Ol Chiki / Warang Citi) + Devanagari TTS routing.
 */
class JharkhandTribalEngine(
    private val context: Context,
    private val lexiconDao: LexiconDao,
    private val customWordDao: CustomWordDao,
    private val gson: Gson = Gson()
) {
    private val seedMutex = Mutex()

    @Volatile
    private var cachedLexicon: List<LexiconEntryEntity>? = null

    @Volatile
    private var cachedPhrases: List<JharkhandPhraseJsonItem>? = null

    private val hindiParticlesToTribal: Map<String, Triple<String, String, String>> = mapOf(
        // Hindi particle -> (Santali Deva, Ho Deva, Mundari Deva)
        "और" to Triple("आर", "ओड़ोः", "ओड़ोः"),
        "में" to Triple("रे", "रे", "रे"),
        "पर" to Triple("रे", "रे", "रे"),
        "से" to Triple("खोन", "एते", "एते"),
        "को" to Triple("के", "के", "के"),
        "का" to Triple("रेयाक्", "रेयाः", "रेयाः"),
        "के" to Triple("रेयाक्", "रेयाः", "रेयाः"),
        "की" to Triple("रेयाक्", "रेयाः", "रेयाः"),
        "है" to Triple("काना", "तनाः", "तनाः"),
        "हैं" to Triple("काना को", "तनाः को", "तनाः को"),
        "हूँ" to Triple("कानाञ", "तनाइङ", "तनाइङ"),
        "मेरा" to Triple("इञाक्", "अइङाः", "अइङाः"),
        "मेरी" to Triple("इञाक्", "अइङाः", "अइङाः"),
        "हमारा" to Triple("आबोवाक्", "अबुवाः", "अबुवाः"),
        "हमारी" to Triple("आबोवाक्", "अबुवाः", "अबुवाः"),
        "तुम्हारा" to Triple("आमाक्", "अमाः", "अमाः"),
        "अपना" to Triple("निजराक्", "निजराः", "निजराः"),
        "अपनी" to Triple("निजराक्", "निजराः", "निजराः"),
        "एक" to Triple("मित्", "मियद्", "मियद्"),
        "हमें" to Triple("आबो", "अबु के", "अबु के"),
        "चाहिए" to Triple("दोरकार", "दोरकार", "दोरकार")
    )

    private val tribalParticlesToHindi: Map<String, String> = mapOf(
        "आर" to "और", "ओड़ोः" to "और", "रे" to "में", "खोन" to "से", "एते" to "से",
        "काना" to "है", "तनाः" to "है", "मेनाक्" to "है", "मेनाः" to "है",
        "इञाक्" to "मेरा", "अइङाः" to "मेरा", "आबोवाक्" to "हमारा", "अबुवाः" to "हमारा",
        "आमाक्" to "तुम्हारा", "अमाः" to "तुम्हारा", "दो" to "", "को" to "", "दोरकार" to "चाहिए"
    )

    private val hindiSuffixes = listOf("ियों", "ियाँ", "ओं", "याँ", "एँ", "े", "ी", "ों")
    private val mundaSuffixes = listOf("को", "रे", "ते", "आक्", "आः", "खोन", "एते", "ko", "re", "te")

    /**
     * Seeds Room DB `jharkhand_lexicon` from `assets/jharkhand_lexicon.json` on first run.
     */
    suspend fun ensureSeeded() {
        if (cachedLexicon != null && cachedPhrases != null) return
        seedMutex.withLock {
            withContext(Dispatchers.IO) {
                if (lexiconDao.count() == 0) {
                    val items = loadLexiconAsset()
                    val entities = items.map { item ->
                        LexiconEntryEntity(
                            conceptId = item.conceptId,
                            category = item.category,
                            emoji = item.emoji,
                            en = item.en,
                            hi = item.hi,
                            satDeva = item.satDeva,
                            satOlchiki = item.satOlchiki,
                            satRoman = item.satRoman,
                            hocDeva = item.hocDeva,
                            hocWarang = item.hocWarang,
                            hocRoman = item.hocRoman,
                            unrDeva = item.unrDeva,
                            unrRoman = item.unrRoman,
                            exampleHi = item.exampleHi,
                            exampleSatDeva = item.exampleSatDeva,
                            exampleHocDeva = item.exampleHocDeva,
                            exampleUnrDeva = item.exampleUnrDeva
                        )
                    }
                    if (entities.isNotEmpty()) {
                        lexiconDao.upsertAll(entities)
                    }
                }
                cachedLexicon = lexiconDao.getAll()
                if (cachedPhrases == null) {
                    cachedPhrases = loadPhrasesAsset()
                }
            }
        }
    }

    suspend fun getAllLexicon(): List<LexiconEntryEntity> {
        ensureSeeded()
        return cachedLexicon.orEmpty()
    }

    suspend fun getLexiconByCategory(category: String): List<LexiconEntryEntity> {
        ensureSeeded()
        return withContext(Dispatchers.IO) { lexiconDao.getByCategory(category) }
    }

    suspend fun getLexiconByConceptIds(ids: List<String>): List<LexiconEntryEntity> {
        ensureSeeded()
        if (ids.isEmpty()) return emptyList()
        return withContext(Dispatchers.IO) { lexiconDao.getByConceptIds(ids) }
    }

    suspend fun getCuratedPhrases(): List<JharkhandPhraseJsonItem> {
        ensureSeeded()
        return cachedPhrases.orEmpty()
    }

    /**
     * Direct offline translation among {Hindi, English, Santali, Ho, Mundari}.
     * Always checks Teacher Village Wordbook (`CustomWordDao`) first!
     */
    suspend fun translateDirect(
        text: String,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage,
        scriptMode: TribalScriptMode = TribalScriptMode.DEVANAGARI
    ): TribalTranslationOutput {
        ensureSeeded()
        val trimmed = text.trim()
        if (trimmed.isEmpty() || sourceLang == targetLang) {
            return TribalTranslationOutput(trimmed, trimmed, ScriptDetector.buildPronunciationHint(trimmed, targetLang), 0)
        }

        val normInput = normalize(trimmed)
        val customWords = withContext(Dispatchers.IO) { customWordDao.getAllOnce() }

        // 1. Live Teacher Village Wordbook exact match (highest priority!)
        findCustomExactMatch(normInput, sourceLang, targetLang, customWords, scriptMode)?.let {
            return it
        }

        // 2. Curated Jharkhand Classroom Phrases exact match (50 phrases)
        val phrases = cachedPhrases.orEmpty()
        for (p in phrases) {
            if (matchesPhrase(p, normInput, sourceLang)) {
                val disp = phraseDisplay(p, targetLang, scriptMode)
                val tts = phraseDevaTts(p, targetLang)
                val roman = phraseRoman(p, targetLang)
                if (disp.isNotBlank()) {
                    return TribalTranslationOutput(disp, tts, roman, 3)
                }
            }
        }

        // 3. Exact single/multi-word lexicon match (373 concepts)
        val lexicon = cachedLexicon.orEmpty()
        findLexiconExact(normInput, sourceLang, lexicon)?.let { entry ->
            return TribalTranslationOutput(
                displayText = lexiconDisplay(entry, targetLang, scriptMode),
                devanagariTtsText = lexiconDevaTts(entry, targetLang),
                romanPhonetic = lexiconRoman(entry, targetLang),
                matchedTokenCount = 1
            )
        }

        // 4. Sentence-level translation: multi-word phrases + custom teacher terms + stemmed words
        return translateSentenceTokenByToken(
            text = trimmed,
            sourceLang = sourceLang,
            targetLang = targetLang,
            scriptMode = scriptMode,
            lexicon = lexicon,
            phrases = phrases,
            customWords = customWords
        )
    }

    private fun translateSentenceTokenByToken(
        text: String,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage,
        scriptMode: TribalScriptMode,
        lexicon: List<LexiconEntryEntity>,
        phrases: List<JharkhandPhraseJsonItem>,
        customWords: List<CustomWordEntity>
    ): TribalTranslationOutput {
        var workingDisp = text
        var workingTts = text
        var workingRoman = text
        var matches = 0
        var usedCustom = false

        // 4a. Substitute matching curated phrases inside longer passages
        val phrasePairs = phrases
            .mapNotNull { p ->
                val src = phraseSourceForms(p, sourceLang).firstOrNull { it.length >= 4 } ?: return@mapNotNull null
                val d = phraseDisplay(p, targetLang, scriptMode)
                val t = phraseDevaTts(p, targetLang)
                val r = phraseRoman(p, targetLang)
                if (d.isNotBlank()) Quad(src, d, t, r) else null
            }
            .sortedByDescending { it.a.length }

        for ((src, disp, tts, rom) in phrasePairs) {
            val rx = Regex(Regex.escape(src), RegexOption.IGNORE_CASE)
            if (rx.containsMatchIn(workingDisp)) {
                workingDisp = rx.replace(workingDisp, Regex.escapeReplacement(disp))
                workingTts = rx.replace(workingTts, Regex.escapeReplacement(tts))
                workingRoman = rx.replace(workingRoman, Regex.escapeReplacement(rom))
                matches += 2
            }
        }

        // 4b. Tokenize preserving punctuation & translate word-by-word
        val dispSb = StringBuilder()
        val ttsSb = StringBuilder()
        val romSb = StringBuilder()
        val tokenBuf = StringBuilder()

        fun flushToken() {
            if (tokenBuf.isEmpty()) return
            val rawWord = tokenBuf.toString()
            tokenBuf.setLength(0)
            val norm = normalize(rawWord)

            // Check Teacher custom words first
            val customHit = findCustomExactMatch(norm, sourceLang, targetLang, customWords, scriptMode)
            if (customHit != null) {
                dispSb.append(customHit.displayText)
                ttsSb.append(customHit.devanagariTtsText)
                romSb.append(customHit.romanPhonetic)
                matches++
                usedCustom = true
                return
            }

            // Check Lexicon exact or stemmed
            val lexHit = findLexiconExact(norm, sourceLang, lexicon)
                ?: findLexiconStemmed(norm, sourceLang, lexicon)
            if (lexHit != null) {
                dispSb.append(lexiconDisplay(lexHit, targetLang, scriptMode))
                ttsSb.append(lexiconDevaTts(lexHit, targetLang))
                romSb.append(lexiconRoman(lexHit, targetLang))
                matches++
                return
            }

            // Check Hindi <-> Tribal grammar particles
            if (sourceLang == SupportedLanguage.HINDI && targetLang.isJharkhandTribal) {
                hindiParticlesToTribal[norm]?.let { (sat, hoc, unr) ->
                    val chosenDeva = when (targetLang) {
                        SupportedLanguage.SANTALI -> sat
                        SupportedLanguage.HO -> hoc
                        else -> unr
                    }
                    val chosenDisp = if (scriptMode == TribalScriptMode.NATIVE_SCRIPT) {
                        transliterateToNativeTribal(chosenDeva, targetLang)
                    } else chosenDeva
                    dispSb.append(chosenDisp)
                    ttsSb.append(chosenDeva)
                    romSb.append(ScriptDetector.buildPronunciationHint(chosenDeva, targetLang))
                    matches++
                    return
                }
            } else if (sourceLang.isJharkhandTribal && targetLang == SupportedLanguage.HINDI) {
                tribalParticlesToHindi[norm]?.let { hiParticle ->
                    if (hiParticle.isNotEmpty()) {
                        dispSb.append(hiParticle)
                        ttsSb.append(hiParticle)
                        romSb.append(ScriptDetector.buildPronunciationHint(hiParticle, SupportedLanguage.HINDI))
                    }
                    matches++
                    return
                }
            }

            // Unknown proper noun or word -> preserve cleanly without crash/blank
            dispSb.append(rawWord)
            ttsSb.append(rawWord)
            romSb.append(ScriptDetector.buildPronunciationHint(rawWord, targetLang))
        }

        var idx = 0
        while (idx < workingDisp.length) {
            val cp = Character.codePointAt(workingDisp, idx)
            val count = Character.charCount(cp)
            val type = Character.getType(cp)
            val isWord = Character.isLetter(cp) ||
                type == Character.NON_SPACING_MARK.toInt() ||
                type == Character.COMBINING_SPACING_MARK.toInt() ||
                cp in 0x1C50..0x1C7F ||
                cp in 0x118A0..0x118FF
            if (isWord) {
                tokenBuf.appendCodePoint(cp)
            } else {
                flushToken()
                dispSb.appendCodePoint(cp)
                ttsSb.appendCodePoint(cp)
                romSb.appendCodePoint(cp)
            }
            idx += count
        }
        flushToken()

        val cleanDisp = dispSb.toString().replace(Regex("\\s{2,}"), " ").trim()
        val cleanTts = ttsSb.toString().replace(Regex("\\s{2,}"), " ").trim()
        val cleanRom = romSb.toString().replace(Regex("\\s{2,}"), " ").trim()
        return TribalTranslationOutput(cleanDisp, cleanTts, cleanRom, matches, usedCustom)
    }

    suspend fun findMatchingConceptsInText(
        text: String,
        sourceLang: SupportedLanguage,
        limit: Int = 8
    ): List<LexiconEntryEntity> {
        val lexicon = getAllLexicon()
        if (lexicon.isEmpty() || text.isBlank()) return emptyList()

        val normText = normalize(text)
        val tokens = ScriptDetector.tokenizeWords(text).map { normalize(it) }.toSet()
        val hits = LinkedHashMap<String, LexiconEntryEntity>()

        for (entry in lexicon) {
            for (form in lexiconSourceForms(entry, sourceLang)) {
                val nf = normalize(form)
                if (nf.length >= 2 && (nf in tokens || (nf.contains(' ') && normText.contains(nf)))) {
                    hits.putIfAbsent(entry.conceptId, entry)
                    if (hits.size >= limit) return hits.values.toList()
                }
            }
        }
        // Stemmed fallback matching
        for (tok in tokens) {
            if (hits.size >= limit) break
            findLexiconStemmed(tok, sourceLang, lexicon)?.let {
                hits.putIfAbsent(it.conceptId, it)
            }
        }
        return hits.values.toList()
    }

    fun lexiconDisplay(
        entry: LexiconEntryEntity,
        lang: SupportedLanguage,
        scriptMode: TribalScriptMode
    ): String = when (lang) {
        SupportedLanguage.SANTALI ->
            if (scriptMode == TribalScriptMode.NATIVE_SCRIPT) entry.satOlchiki.ifBlank { entry.satDeva }
            else entry.satDeva
        SupportedLanguage.HO ->
            if (scriptMode == TribalScriptMode.NATIVE_SCRIPT) entry.hocWarang.ifBlank { entry.hocDeva }
            else entry.hocDeva
        SupportedLanguage.MUNDARI -> entry.unrDeva
        SupportedLanguage.HINDI -> entry.hi
        else -> entry.en
    }

    fun lexiconDevaTts(entry: LexiconEntryEntity, lang: SupportedLanguage): String = when (lang) {
        SupportedLanguage.SANTALI -> entry.satDeva
        SupportedLanguage.HO -> entry.hocDeva
        SupportedLanguage.MUNDARI -> entry.unrDeva
        SupportedLanguage.HINDI -> entry.hi
        else -> entry.en
    }

    fun lexiconRoman(entry: LexiconEntryEntity, lang: SupportedLanguage): String = when (lang) {
        SupportedLanguage.SANTALI -> entry.satRoman
        SupportedLanguage.HO -> entry.hocRoman
        SupportedLanguage.MUNDARI -> entry.unrRoman
        SupportedLanguage.HINDI -> ScriptDetector.buildPronunciationHint(entry.hi, SupportedLanguage.HINDI)
        else -> entry.en
    }

    fun phraseDisplay(
        p: JharkhandPhraseJsonItem,
        lang: SupportedLanguage,
        scriptMode: TribalScriptMode
    ): String = when (lang) {
        SupportedLanguage.SANTALI ->
            if (scriptMode == TribalScriptMode.NATIVE_SCRIPT) p.satOlchiki.ifBlank { p.satDeva } else p.satDeva
        SupportedLanguage.HO ->
            if (scriptMode == TribalScriptMode.NATIVE_SCRIPT) p.hocWarang.ifBlank { p.hocDeva } else p.hocDeva
        SupportedLanguage.MUNDARI -> p.unrDeva
        SupportedLanguage.HINDI -> p.hi
        else -> p.en
    }

    fun phraseDevaTts(p: JharkhandPhraseJsonItem, lang: SupportedLanguage): String = when (lang) {
        SupportedLanguage.SANTALI -> p.satDeva
        SupportedLanguage.HO -> p.hocDeva
        SupportedLanguage.MUNDARI -> p.unrDeva
        SupportedLanguage.HINDI -> p.hi
        else -> p.en
    }

    fun phraseRoman(p: JharkhandPhraseJsonItem, lang: SupportedLanguage): String = when (lang) {
        SupportedLanguage.SANTALI -> p.satRoman
        SupportedLanguage.HO -> p.hocRoman
        SupportedLanguage.MUNDARI -> p.unrRoman
        SupportedLanguage.HINDI -> ScriptDetector.buildPronunciationHint(p.hi, SupportedLanguage.HINDI)
        else -> p.en
    }

    private fun findCustomExactMatch(
        normInput: String,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage,
        customWords: List<CustomWordEntity>,
        scriptMode: TribalScriptMode
    ): TribalTranslationOutput? {
        if (customWords.isEmpty()) return null
        for (cw in customWords) {
            val langMatchesTarget = cw.languageCode.equals(targetLang.code, ignoreCase = true)
            val langMatchesSource = cw.languageCode.equals(sourceLang.code, ignoreCase = true)

            if (langMatchesTarget) {
                val srcHit = (sourceLang == SupportedLanguage.HINDI && normalize(cw.hindiTerm) == normInput) ||
                    (sourceLang == SupportedLanguage.ENGLISH && normalize(cw.englishTerm) == normInput)
                if (srcHit) {
                    val disp = if (scriptMode == TribalScriptMode.NATIVE_SCRIPT && cw.tribalNativeScript.isNotBlank()) {
                        cw.tribalNativeScript
                    } else cw.tribalDeva
                    return TribalTranslationOutput(
                        displayText = disp,
                        devanagariTtsText = cw.tribalDeva,
                        romanPhonetic = cw.romanPhonetic.ifBlank { ScriptDetector.buildPronunciationHint(cw.tribalDeva, targetLang) },
                        matchedTokenCount = 1,
                        usedCustomTeacherWord = true
                    )
                }
            }
            if (langMatchesSource) {
                val tribalHit = normalize(cw.tribalDeva) == normInput ||
                    (cw.tribalNativeScript.isNotBlank() && normalize(cw.tribalNativeScript) == normInput) ||
                    (cw.romanPhonetic.isNotBlank() && normalize(cw.romanPhonetic) == normInput)
                if (tribalHit) {
                    val out = when (targetLang) {
                        SupportedLanguage.HINDI -> cw.hindiTerm
                        SupportedLanguage.ENGLISH -> cw.englishTerm.ifBlank { cw.hindiTerm }
                        else -> cw.hindiTerm
                    }
                    if (out.isNotBlank()) {
                        return TribalTranslationOutput(
                            displayText = out,
                            devanagariTtsText = out,
                            romanPhonetic = ScriptDetector.buildPronunciationHint(out, targetLang),
                            matchedTokenCount = 1,
                            usedCustomTeacherWord = true
                        )
                    }
                }
            }
        }
        return null
    }

    private fun findLexiconExact(
        normInput: String,
        sourceLang: SupportedLanguage,
        lexicon: List<LexiconEntryEntity>
    ): LexiconEntryEntity? {
        for (entry in lexicon) {
            if (lexiconSourceForms(entry, sourceLang).any { normalize(it) == normInput }) {
                return entry
            }
        }
        return null
    }

    private fun findLexiconStemmed(
        normWord: String,
        sourceLang: SupportedLanguage,
        lexicon: List<LexiconEntryEntity>
    ): LexiconEntryEntity? {
        if (normWord.length < 3) return null
        val candidates = mutableListOf<String>()
        when {
            sourceLang == SupportedLanguage.ENGLISH -> {
                if (normWord.endsWith("ies")) candidates.add(normWord.dropLast(3) + "y")
                if (normWord.endsWith("es")) candidates.add(normWord.dropLast(2))
                if (normWord.endsWith("s")) candidates.add(normWord.dropLast(1))
                if (normWord.endsWith("ing") && normWord.length > 5) candidates.add(normWord.dropLast(3))
            }
            sourceLang == SupportedLanguage.HINDI -> {
                for (suf in hindiSuffixes) {
                    if (normWord.endsWith(suf) && normWord.length > suf.length + 1) {
                        candidates.add(normWord.dropLast(suf.length))
                        candidates.add(normWord.dropLast(suf.length) + "ा")
                    }
                }
            }
            sourceLang.isJharkhandTribal -> {
                for (suf in mundaSuffixes) {
                    if (normWord.endsWith(suf) && normWord.length > suf.length + 1) {
                        candidates.add(normWord.dropLast(suf.length))
                    }
                }
            }
        }
        for (cand in candidates) {
            findLexiconExact(cand, sourceLang, lexicon)?.let { return it }
        }
        return null
    }

    private fun lexiconSourceForms(entry: LexiconEntryEntity, lang: SupportedLanguage): List<String> = when (lang) {
        SupportedLanguage.SANTALI -> listOf(entry.satDeva, entry.satOlchiki, entry.satRoman)
        SupportedLanguage.HO -> listOf(entry.hocDeva, entry.hocWarang, entry.hocRoman)
        SupportedLanguage.MUNDARI -> listOf(entry.unrDeva, entry.unrRoman)
        SupportedLanguage.HINDI -> listOf(entry.hi)
        else -> listOf(entry.en)
    }.filter { it.isNotBlank() }

    private fun phraseSourceForms(p: JharkhandPhraseJsonItem, lang: SupportedLanguage): List<String> = when (lang) {
        SupportedLanguage.SANTALI -> listOf(p.satDeva, p.satOlchiki, p.satRoman)
        SupportedLanguage.HO -> listOf(p.hocDeva, p.hocWarang, p.hocRoman)
        SupportedLanguage.MUNDARI -> listOf(p.unrDeva, p.unrRoman)
        SupportedLanguage.HINDI -> listOf(p.hi)
        else -> listOf(p.en)
    }.filter { it.isNotBlank() }

    private fun matchesPhrase(p: JharkhandPhraseJsonItem, normInput: String, lang: SupportedLanguage): Boolean =
        phraseSourceForms(p, lang).any { normalize(it) == normInput }

    private fun transliterateToNativeTribal(deva: String, targetLang: SupportedLanguage): String {
        // Keep clean Devanagari if not Ol Chiki/Warang Citi; otherwise convert romanized phonetics
        val rom = ScriptDetector.buildPronunciationHint(deva, targetLang)
        return when (targetLang) {
            SupportedLanguage.SANTALI -> romanToOlChiki(rom)
            SupportedLanguage.HO -> romanToWarangCiti(rom)
            else -> deva
        }
    }

    fun romanToOlChiki(input: String): String {
        val s = input.lowercase(Locale.ROOT)
        val singles = mapOf(
            'a' to "\u1C5F", 'o' to "\u1C5A", 'i' to "\u1C64", 'u' to "\u1C69", 'e' to "\u1C6E",
            'k' to "\u1C60", 'g' to "\u1C5C", 'c' to "\u1C6A", 'j' to "\u1C61", 't' to "\u1C5B",
            'd' to "\u1C6B", 'n' to "\u1C71", 'p' to "\u1C6F", 'b' to "\u1C75", 'm' to "\u1C62",
            'y' to "\u1C6D", 'r' to "\u1C68", 'l' to "\u1C5E", 'w' to "\u1C63", 'v' to "\u1C63",
            's' to "\u1C65", 'h' to "\u1C66", ' ' to " "
        )
        return buildString {
            for (ch in s) append(singles[ch] ?: ch)
        }
    }

    fun romanToWarangCiti(input: String): String {
        val s = input.lowercase(Locale.ROOT)
        val singles = mapOf(
            'a' to "\uD806\uDCC1", 'i' to "\uD806\uDCC2", 'u' to "\uD806\uDCC3", 'e' to "\uD806\uDCC8",
            'o' to "\uD806\uDCC9", 'k' to "\uD806\uDCCC", 'g' to "\uD806\uDCCB", 'j' to "\uD806\uDCCE",
            'c' to "\uD806\uDCCF", 't' to "\uD806\uDCD5", 'd' to "\uD806\uDCD4", 'n' to "\uD806\uDCD3",
            'p' to "\uD806\uDCD8", 'b' to "\uD806\uDCD7", 'm' to "\uD806\uDCD6", 'y' to "\uD806\uDCC4",
            'r' to "\uD806\uDCDC", 'l' to "\uD806\uDCDA", 'w' to "\uD806\uDCDF", 'v' to "\uD806\uDCDF",
            's' to "\uD806\uDCDE", 'h' to "\uD806\uDCD9", ' ' to " "
        )
        return buildString {
            for (ch in s) append(singles[ch] ?: ch)
        }
    }

    private fun loadLexiconAsset(): List<JharkhandLexiconJsonItem> = runCatching {
        context.assets.open("jharkhand_lexicon.json").bufferedReader(Charsets.UTF_8).use { reader ->
            val type = object : TypeToken<List<JharkhandLexiconJsonItem>>() {}.type
            gson.fromJson<List<JharkhandLexiconJsonItem>>(reader, type) ?: emptyList()
        }
    }.getOrDefault(emptyList())

    private fun loadPhrasesAsset(): List<JharkhandPhraseJsonItem> = runCatching {
        context.assets.open("jharkhand_phrases.json").bufferedReader(Charsets.UTF_8).use { reader ->
            val type = object : TypeToken<List<JharkhandPhraseJsonItem>>() {}.type
            gson.fromJson<List<JharkhandPhraseJsonItem>>(reader, type) ?: emptyList()
        }
    }.getOrDefault(emptyList())

    private fun normalize(text: String): String =
        text.trim()
            .lowercase(Locale.ROOT)
            .replace(Regex("[.,?!।॥\u1C7E;:\"'()\\[\\]]"), "")
            .replace(Regex("\\s+"), " ")

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
}
