package com.teamlearner.vernacularapp.engine

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.teamlearner.vernacularapp.data.local.LexiconEntryEntity
import com.teamlearner.vernacularapp.model.BilingualLessonCard
import com.teamlearner.vernacularapp.model.DifficultyLevel
import com.teamlearner.vernacularapp.model.FillBlankItem
import com.teamlearner.vernacularapp.model.GradeScoreResult
import com.teamlearner.vernacularapp.model.JharkhandPackTemplate
import com.teamlearner.vernacularapp.model.MatchPairItem
import com.teamlearner.vernacularapp.model.McqItem
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.model.TopicPictureChip
import com.teamlearner.vernacularapp.model.TribalScriptMode
import com.teamlearner.vernacularapp.model.TrueFalseItem
import com.teamlearner.vernacularapp.model.VocabBridgeItem
import com.teamlearner.vernacularapp.model.WordScrambleItem
import com.teamlearner.vernacularapp.model.WorksheetData
import com.teamlearner.vernacularapp.model.WorksheetMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.random.Random

/**
 * Universal 100% On-Device Cross-Lingual Worksheet Engine.
 *
 * Accepts ANY input (typed topic, 1-tap picture chip, spoken Hindi/English, or Camera OCR passage)
 * in ANY of the 12 languages (including Santali, Ho, and Mundari) and deterministically generates
 * a complete, interactive 7-activity bilingual worksheet in ANY target language completely offline.
 */
class OfflineWorksheetEngine(
    private val context: Context,
    private val translator: UniversalOfflineTranslator,
    private val gson: Gson = Gson()
) {
    private val packMutex = Mutex()

    @Volatile
    private var cachedPacks: List<JharkhandPackTemplate>? = null

    val topicPictureChips: List<TopicPictureChip> = listOf(
        TopicPictureChip("jh_pack_forest", "🌳", "Forest & Trees", "जंगल और पेड़", "nature", "#DCFCE7"),
        TopicPictureChip("jh_pack_water", "💧", "Water & Rivers", "पानी और नदियाँ", "nature", "#E0F2FE"),
        TopicPictureChip("jh_pack_sky", "☀️", "Sun & Sky", "सूरज और आकाश", "nature", "#FEF3C7"),
        TopicPictureChip("jh_pack_animals", "🐘", "Animals", "जानवर और पक्षी", "animals", "#FFEDD5"),
        TopicPictureChip("jh_pack_body", "🧍", "My Body", "मेरा शरीर", "body", "#EDE9FE"),
        TopicPictureChip("jh_pack_numbers", "🔢", "Numbers 1–10", "संख्याएँ 1–10", "math", "#FEF3C7"),
        TopicPictureChip("jh_pack_family", "🏠", "Family & Home", "परिवार और घर", "family", "#FCE7F3"),
        TopicPictureChip("jh_pack_food", "🍎", "Food & Farm", "भोजन और खेती", "food", "#DCFCE7")
    )

    private val stopWords = setOf(
        "the", "is", "am", "are", "was", "were", "a", "an", "and", "or", "in", "on", "to", "for",
        "of", "with", "from", "this", "that", "it", "we", "our", "you", "they", "have", "has",
        "है", "हैं", "था", "थी", "थे", "का", "की", "के", "को", "में", "पर", "से", "और", "या",
        "यह", "वह", "एक", "भी", "ही", "तो", "ने", "हम", "तुम", "आप", "करते", "होता", "होती",
        "दो", "को", "रे", "ते", "आर", "ओड़ोः", "काना", "तनाः", "मेनाक्", "मेनाः", "आबो", "अबु",
        "आहे", "आणि", "मध्ये", "पासून", "மற்றும்", "మరియు", "ಮತ್ತು", "এবং", "અને", "اور"
    )

    private val packKeywords: Map<String, List<String>> = mapOf(
        "jh_pack_forest" to listOf("forest", "tree", "plant", "sal", "sarna", "leaf", "जंगल", "पेड़", "पौधा", "पौधे", "सरना", "साल", "बीर", "दारे", "दरु", "सरजोम"),
        "jh_pack_water" to listOf("water", "rain", "river", "pond", "cloud", "जल", "पानी", "बारिश", "नदी", "तालाब", "दाक्", "दाअ्", "जापुद्", "गामा", "गाड़ा"),
        "jh_pack_sky" to listOf("sun", "moon", "star", "sky", "sunlight", "सूरज", "चाँद", "तारा", "आकाश", "धूप", "सिंगी", "चांदो", "चंदु", "इपिल", "सेरमा"),
        "jh_pack_animals" to listOf("animal", "bird", "elephant", "tiger", "cow", "fish", "जानवर", "पक्षी", "हाथी", "बाघ", "गाय", "मछली", "चेणे", "हाकू", "कुल"),
        "jh_pack_body" to listOf("body", "eye", "hand", "hygiene", "clean", "soap", "शरीर", "आँख", "हाथ", "स्वच्छता", "साफ़", "होमो", "मेत्", "मेद्", "ती"),
        "jh_pack_numbers" to listOf("number", "count", "math", "one", "ten", "संख्या", "गिनती", "गणित", "एक", "दस", "लेखा", "मित्", "मियद्", "गेल"),
        "jh_pack_family" to listOf("family", "mother", "father", "village", "house", "परिवार", "माँ", "पिता", "गाँव", "घर", "घारोंज", "आयो", "एंगा", "आतो", "हातु"),
        "jh_pack_food" to listOf("food", "rice", "farm", "paddy", "mango", "milk", "भोजन", "खेती", "भात", "धान", "आम", "दूध", "जोमाक्", "दाका", "मंडी", "होड़ो")
    )

    suspend fun getBundledPacks(): List<JharkhandPackTemplate> {
        cachedPacks?.let { return it }
        return packMutex.withLock {
            cachedPacks?.let { return it }
            val loaded = withContext(Dispatchers.IO) {
                runCatching {
                    context.assets.open("jharkhand_packs.json").bufferedReader(Charsets.UTF_8).use { reader ->
                        val type = object : TypeToken<List<JharkhandPackTemplate>>() {}.type
                        gson.fromJson<List<JharkhandPackTemplate>>(reader, type) ?: emptyList()
                    }
                }.getOrDefault(emptyList())
            }
            cachedPacks = loaded
            loaded
        }
    }

    /**
     * Generates a rich playable worksheet from any of the 8 Jharkhand thematic packs
     * in ANY (sourceLang -> targetLang) combination across all 12 offline languages!
     */
    suspend fun generateFromPack(
        packId: String,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage,
        scriptMode: TribalScriptMode,
        grade: Int,
        difficulty: DifficultyLevel
    ): WorksheetData = withContext(Dispatchers.Default) {
        val pack = getBundledPacks().firstOrNull { it.packId == packId }
            ?: return@withContext generateFromInput(
                rawInput = "पेड़, पानी और सूरज",
                requestedSourceLang = sourceLang,
                targetLang = targetLang,
                scriptMode = scriptMode,
                grade = grade,
                difficulty = difficulty,
                autoDetectSource = false
            )

        val concepts = translator.tribalEngine.getLexiconByConceptIds(pack.conceptIds)
        val titleSrc = resolvePackTitle(pack, sourceLang, scriptMode)
        val titleTgt = resolvePackTitle(pack, targetLang, scriptMode)
        val titleTgtTts = resolvePackTitle(pack, targetLang, TribalScriptMode.DEVANAGARI)

        val storySrc = resolvePackStory(pack, sourceLang, scriptMode)
        val storyTgt = resolvePackStory(pack, targetLang, scriptMode)
        val storyTgtTts = resolvePackStory(pack, targetLang, TribalScriptMode.DEVANAGARI)

        val funFactRaw = if (targetLang == SupportedLanguage.ENGLISH) pack.funFactEn else pack.funFactHi
        val funFactTgt = if (targetLang in setOf(SupportedLanguage.HINDI, SupportedLanguage.ENGLISH)) {
            funFactRaw
        } else {
            translator.translate(funFactRaw, SupportedLanguage.HINDI, targetLang, scriptMode).translatedText
        }

        val vocabItems = buildVocabFromLexicon(concepts, sourceLang, targetLang, scriptMode)
        val srcSentences = ScriptDetector.splitSentences(storySrc)
        val tgtSentences = ScriptDetector.splitSentences(storyTgt)
        val tgtTtsSentences = ScriptDetector.splitSentences(storyTgtTts)

        val seed = (packId.hashCode() xor targetLang.code.hashCode()).toLong()

        val worksheet = assembleWorksheet(
            titleSource = titleSrc,
            titleTarget = titleTgt,
            titleTargetTts = titleTgtTts,
            emoji = pack.emoji,
            category = pack.category,
            sourceLang = sourceLang,
            targetLang = targetLang,
            scriptMode = scriptMode,
            grade = grade,
            difficulty = difficulty,
            engineMode = if (targetLang.isJharkhandTribal || sourceLang.isJharkhandTribal) {
                "jharkhand_pack_offline"
            } else "offline_pack",
            summarySource = storySrc,
            summaryTarget = storyTgt,
            summaryTargetTts = storyTgtTts,
            funFactTarget = funFactTgt,
            srcSentences = srcSentences,
            tgtSentences = tgtSentences,
            tgtTtsSentences = tgtTtsSentences,
            vocabItems = vocabItems,
            seed = seed
        )
        trimByDifficulty(worksheet, difficulty)
    }

    /**
     * Generates a complete playable worksheet from ANY typed, spoken, or OCR-scanned
     * topic or textbook paragraph in ANY of the 12 languages -> ANY target language.
     */
    suspend fun generateFromInput(
        rawInput: String,
        requestedSourceLang: SupportedLanguage?,
        targetLang: SupportedLanguage,
        scriptMode: TribalScriptMode,
        grade: Int,
        difficulty: DifficultyLevel,
        autoDetectSource: Boolean = true
    ): WorksheetData = withContext(Dispatchers.Default) {
        val cleaned = rawInput.trim()
        val effectiveSource = if (autoDetectSource && cleaned.isNotEmpty()) {
            ScriptDetector.detectLanguage(
                cleaned,
                preferredDevanagari = requestedSourceLang ?: SupportedLanguage.HINDI
            )
        } else {
            requestedSourceLang ?: SupportedLanguage.HINDI
        }

        // Smart Input Mode: 1–4 word Topic Query -> check thematic packs first!
        val tokens = ScriptDetector.tokenizeWords(cleaned)
        if (tokens.size <= 4) {
            val matchedPack = detectPackByKeywords(cleaned)
            if (matchedPack != null) {
                return@withContext generateFromPack(
                    packId = matchedPack,
                    sourceLang = effectiveSource,
                    targetLang = targetLang,
                    scriptMode = scriptMode,
                    grade = grade,
                    difficulty = difficulty
                )
            }
        }

        // Paragraph / Custom Topic Mode
        val rawSentences = ScriptDetector.splitSentences(cleaned)
        val matchedConcepts = translator.tribalEngine.findMatchingConceptsInText(cleaned, effectiveSource, limit = 6)

        val workingSentences = if (rawSentences.size >= 2) {
            rawSentences.take(6)
        } else {
            expandShortTopicSentences(cleaned, effectiveSource, matchedConcepts, scriptMode)
        }

        val translatedList = workingSentences.map { s ->
            translator.translate(s, effectiveSource, targetLang, scriptMode)
        }
        val tgtSentences = translatedList.map { it.translatedText }
        val tgtTtsSentences = translatedList.map { it.ttsDevanagariText.ifBlank { it.translatedText } }

        val vocabItems = buildVocabFromInput(
            sentences = workingSentences,
            matchedConcepts = matchedConcepts,
            sourceLang = effectiveSource,
            targetLang = targetLang,
            scriptMode = scriptMode
        )

        val titleSrc = buildConciseTitle(cleaned)
        val titleTrans = translator.translate(titleSrc, effectiveSource, targetLang, scriptMode)
        val topicEmoji = matchedConcepts.firstOrNull()?.emoji ?: "🌿"
        val category = matchedConcepts.firstOrNull()?.category ?: "nature"
        val seed = (cleaned.hashCode() xor targetLang.code.hashCode()).toLong()

        val engineMode = when {
            translatedList.any { it.usedCustomTeacherWord } -> "village_wordbook"
            sourceLangOrTargetIsTribal(effectiveSource, targetLang) -> "jharkhand_offline"
            translatedList.any { it.engineUsed == "offline_mlkit" } -> "offline_mlkit"
            else -> "offline_glossary"
        }

        val funFact = buildFunFact(vocabItems.firstOrNull(), targetLang)

        val worksheet = assembleWorksheet(
            titleSource = titleSrc,
            titleTarget = titleTrans.translatedText.ifBlank { titleSrc },
            titleTargetTts = titleTrans.ttsDevanagariText.ifBlank { titleTrans.translatedText },
            emoji = topicEmoji,
            category = category,
            sourceLang = effectiveSource,
            targetLang = targetLang,
            scriptMode = scriptMode,
            grade = grade,
            difficulty = difficulty,
            engineMode = engineMode,
            summarySource = workingSentences.take(3).joinToString(" "),
            summaryTarget = tgtSentences.take(3).joinToString(" "),
            summaryTargetTts = tgtTtsSentences.take(3).joinToString(" "),
            funFactTarget = funFact,
            srcSentences = workingSentences,
            tgtSentences = tgtSentences,
            tgtTtsSentences = tgtTtsSentences,
            vocabItems = vocabItems,
            seed = seed
        )
        trimByDifficulty(worksheet, difficulty)
    }

    fun gradeWorksheet(
        worksheet: WorksheetData,
        mcqAnswers: Map<String, Int>,
        fillAnswers: Map<String, String>,
        matchedPairIds: Set<String>,
        trueFalseAnswers: Map<String, Boolean>,
        scrambleAnswers: Map<String, String>
    ): GradeScoreResult {
        var total = 0
        var correct = 0

        for (mcq in worksheet.mcqs) {
            total++
            if (mcqAnswers[mcq.id] == mcq.correctIndex) correct++
        }
        for (fb in worksheet.fillBlanks) {
            total++
            val picked = fillAnswers[fb.id]?.trim().orEmpty()
            if (picked.equals(fb.answerTarget.trim(), ignoreCase = true) ||
                picked.equals(fb.answerSource.trim(), ignoreCase = true)
            ) correct++
        }
        if (worksheet.matchPairs.isNotEmpty()) {
            total += worksheet.matchPairs.size
            correct += matchedPairIds.size.coerceAtMost(worksheet.matchPairs.size)
        }
        for (tf in worksheet.trueFalse) {
            total++
            if (trueFalseAnswers[tf.id] == tf.isTrue) correct++
        }
        for (scr in worksheet.wordScrambles) {
            total++
            val attempt = scrambleAnswers[scr.id]?.replace(" ", "").orEmpty()
            val expected = scr.answerTarget.replace(" ", "")
            if (attempt.equals(expected, ignoreCase = true)) correct++
        }

        val pct = if (total == 0) 100 else ((correct * 100f) / total).toInt().coerceIn(0, 100)
        val stars = when {
            pct >= 90 -> 20
            pct >= 75 -> 15
            pct >= 50 -> 10
            else -> 5
        }
        val (title, subtitle) = when {
            pct >= 90 -> "Shabash! Superstar! 🌟" to "Birsa the Owl is dancing with joy — +$stars Stars!"
            pct >= 75 -> "Johar! Great Explorer! 🎉" to "Almost every answer is right — keep shining!"
            pct >= 50 -> "Nice Going! 🌱" to "You're growing stronger in both languages!"
            else -> "Good Try! 🦉" to "Tap the speaker buttons and try again for 20 Stars!"
        }

        return GradeScoreResult(
            correctCount = correct,
            totalCount = total,
            percentage = pct,
            starsEarned = stars,
            celebrationTitle = title,
            celebrationSubtitle = subtitle
        )
    }

    private suspend fun assembleWorksheet(
        titleSource: String,
        titleTarget: String,
        titleTargetTts: String,
        emoji: String,
        category: String,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage,
        scriptMode: TribalScriptMode,
        grade: Int,
        difficulty: DifficultyLevel,
        engineMode: String,
        summarySource: String,
        summaryTarget: String,
        summaryTargetTts: String,
        funFactTarget: String,
        srcSentences: List<String>,
        tgtSentences: List<String>,
        tgtTtsSentences: List<String>,
        vocabItems: List<VocabBridgeItem>,
        seed: Long
    ): WorksheetData {
        val rng = Random(seed)
        val mcqs = mutableListOf<McqItem>()

        for ((idx, v) in vocabItems.take(4).withIndex()) {
            val distractorsTgt = (
                vocabItems.filter { it.id != v.id }.map { it.termTarget } +
                    translator.getDistractorsForTarget(v.termTarget, category, targetLang, scriptMode, 4)
                ).map { it.trim() }
                .filter { it.isNotEmpty() && !it.equals(v.termTarget.trim(), ignoreCase = true) }
                .distinct()
                .take(3)

            val distractorsSrc = (
                vocabItems.filter { it.id != v.id }.map { it.termSource } +
                    translator.getDistractorsForTarget(v.termSource, category, sourceLang, scriptMode, 4)
                ).map { it.trim() }
                .filter { it.isNotEmpty() && !it.equals(v.termSource.trim(), ignoreCase = true) }
                .distinct()
                .take(3)

            if (distractorsTgt.size < 3) continue
            val paddedSrc = if (distractorsSrc.size >= 3) distractorsSrc else distractorsTgt
            val paired = (listOf(v.termSource to v.termTarget) + paddedSrc.zip(distractorsTgt)).shuffled(rng)
            val correctIdx = paired.indexOfFirst { it.second == v.termTarget }.coerceAtLeast(0)

            val qSrc = localizedMeaningQuestion(v.termSource, targetLang, sourceLang, scriptMode)
            val qTgt = localizedMeaningQuestion(v.termSource, targetLang, targetLang, scriptMode)
            val qTgtTts = localizedMeaningQuestion(v.termSource, targetLang, targetLang, TribalScriptMode.DEVANAGARI)

            mcqs.add(
                McqItem(
                    id = "mcq_${idx + 1}",
                    questionSource = qSrc,
                    questionTarget = qTgt,
                    questionTargetTts = qTgtTts,
                    optionsSource = paired.map { it.first },
                    optionsTarget = paired.map { it.second },
                    correctIndex = correctIdx,
                    explanationSource = "${v.iconEmoji} ${v.termSource} = ${v.termTarget} (${v.pronunciationHint})",
                    explanationTarget = "${v.iconEmoji} ${v.termSource} → ${v.termTarget} [${v.pronunciationHint}]"
                )
            )
        }

        // Fill in the Blanks with Tappable Word Chips
        val fillBlanks = vocabItems.take(3).mapIndexed { idx, v ->
            val sentIdx = srcSentences.indexOfFirst { it.contains(v.termSource, ignoreCase = true) }
            val sSrc = if (sentIdx >= 0) {
                srcSentences[sentIdx].replaceFirst(v.termSource, "_____", ignoreCase = true)
            } else {
                "${v.iconEmoji} _____ (${v.termSource})"
            }
            val rawTgt = tgtSentences.getOrElse(sentIdx) { "" }
            val sTgt = if (sentIdx >= 0 && rawTgt.contains(v.termTarget, ignoreCase = true)) {
                rawTgt.replaceFirst(v.termTarget, "_____", ignoreCase = true)
            } else {
                "${v.iconEmoji} ${v.termSource} → _____"
            }
            val sTgtTts = if (sentIdx >= 0) tgtTtsSentences.getOrElse(sentIdx) { v.termTargetTts } else v.termTargetTts

            val chips = (listOf(v.termTarget) +
                vocabItems.filter { it.id != v.id }.map { it.termTarget } +
                translator.getDistractorsForTarget(v.termTarget, category, targetLang, scriptMode, 3))
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(4)
                .shuffled(rng)

            FillBlankItem(
                id = "fb_${idx + 1}",
                sentenceSource = sSrc,
                sentenceTarget = sTgt,
                sentenceTargetTts = sTgtTts,
                answerSource = v.termSource,
                answerTarget = v.termTarget,
                wordChips = chips
            )
        }

        // Match Pairs
        val matchPairs = vocabItems.take(4).mapIndexed { idx, v ->
            MatchPairItem(
                id = "mp_${idx + 1}",
                leftSource = "${v.iconEmoji} ${v.termSource}",
                rightTarget = v.termTarget
            )
        }

        // True or False
        val trueFalse = mutableListOf<TrueFalseItem>()
        if (srcSentences.isNotEmpty()) {
            trueFalse.add(
                TrueFalseItem(
                    id = "tf_1",
                    statementSource = srcSentences[0],
                    statementTarget = tgtSentences.getOrElse(0) { srcSentences[0] },
                    statementTargetTts = tgtTtsSentences.getOrElse(0) { srcSentences[0] },
                    isTrue = true,
                    explanationTarget = "✓ Correct! This comes directly from our lesson."
                )
            )
        }
        if (vocabItems.size >= 2) {
            val a = vocabItems[0]
            val b = vocabItems[1]
            trueFalse.add(
                TrueFalseItem(
                    id = "tf_2",
                    statementSource = "'${a.termSource}' = '${b.termTarget}'.",
                    statementTarget = "'${a.termSource}' → '${b.termTarget}'.",
                    statementTargetTts = "${a.termSource} ${b.termTargetTts}",
                    isTrue = false,
                    explanationTarget = "✕ '${a.termSource}' means '${a.termTarget}', not '${b.termTarget}'."
                )
            )
        }
        if (srcSentences.size >= 2) {
            trueFalse.add(
                TrueFalseItem(
                    id = "tf_3",
                    statementSource = srcSentences[1],
                    statementTarget = tgtSentences.getOrElse(1) { srcSentences[1] },
                    statementTargetTts = tgtTtsSentences.getOrElse(1) { srcSentences[1] },
                    isTrue = true,
                    explanationTarget = "✓ True! Well remembered!"
                )
            )
        }

        // Word Builder / Jumbled Tiles (grapheme & surrogate-pair safe!)
        val scrambles = vocabItems
            .filter { ScriptDetector.splitIndicGraphemes(it.termTarget.replace(" ", "")).size >= 2 }
            .take(3)
            .mapIndexed { idx, v ->
                WordScrambleItem(
                    id = "ws_${idx + 1}",
                    clueSource = v.termSource,
                    clueEmoji = v.iconEmoji,
                    answerTarget = v.termTarget,
                    answerTargetTts = v.termTargetTts,
                    scrambledTokens = scrambleSafely(v.termTarget, seed + idx * 37L)
                )
            }

        return WorksheetData(
            metadata = WorksheetMetadata(
                titleSource = titleSource,
                titleTarget = titleTarget,
                titleTargetTts = titleTargetTts,
                sourceLang = sourceLang.code,
                targetLang = targetLang.code,
                scriptMode = scriptMode.code,
                grade = grade.coerceIn(1, 5),
                difficulty = difficulty.code,
                estimatedMinutes = when (difficulty) {
                    DifficultyLevel.EASY -> 6
                    DifficultyLevel.MEDIUM -> 10
                    DifficultyLevel.CHALLENGE -> 15
                },
                emoji = emoji,
                engineMode = engineMode
            ),
            lessonCard = BilingualLessonCard(
                summarySource = summarySource,
                summaryTarget = summaryTarget,
                summaryTargetTts = summaryTargetTts,
                phoneticGuide = ScriptDetector.buildPronunciationHint(summaryTargetTts, targetLang),
                funFactTarget = funFactTarget
            ),
            vocabulary = vocabItems,
            mcqs = mcqs,
            fillBlanks = fillBlanks,
            matchPairs = matchPairs,
            trueFalse = trueFalse,
            wordScrambles = scrambles
        )
    }

    private suspend fun buildVocabFromLexicon(
        concepts: List<LexiconEntryEntity>,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage,
        scriptMode: TribalScriptMode
    ): List<VocabBridgeItem> {
        val tribal = translator.tribalEngine
        return concepts.take(6).mapIndexed { idx, entry ->
            val srcWord = if (sourceLang in setOf(
                    SupportedLanguage.HINDI, SupportedLanguage.ENGLISH,
                    SupportedLanguage.SANTALI, SupportedLanguage.HO, SupportedLanguage.MUNDARI
                )
            ) {
                tribal.lexiconDisplay(entry, sourceLang, scriptMode)
            } else {
                translator.translate(entry.hi, SupportedLanguage.HINDI, sourceLang, scriptMode).translatedText
            }

            val tgtWord = if (targetLang in setOf(
                    SupportedLanguage.HINDI, SupportedLanguage.ENGLISH,
                    SupportedLanguage.SANTALI, SupportedLanguage.HO, SupportedLanguage.MUNDARI
                )
            ) {
                tribal.lexiconDisplay(entry, targetLang, scriptMode)
            } else {
                translator.translate(entry.hi, SupportedLanguage.HINDI, targetLang, scriptMode).translatedText
            }

            val tgtTts = if (targetLang.isJharkhandTribal) {
                tribal.lexiconDevaTts(entry, targetLang)
            } else tgtWord

            val pron = if (targetLang.isJharkhandTribal) {
                tribal.lexiconRoman(entry, targetLang)
            } else ScriptDetector.buildPronunciationHint(tgtWord, targetLang)

            val example = when (targetLang) {
                SupportedLanguage.SANTALI -> entry.exampleSatDeva
                SupportedLanguage.HO -> entry.exampleHocDeva
                SupportedLanguage.MUNDARI -> entry.exampleUnrDeva
                SupportedLanguage.HINDI -> entry.exampleHi
                else -> "${entry.emoji} $srcWord = $tgtWord"
            }

            VocabBridgeItem(
                id = "v_${idx + 1}",
                conceptId = entry.conceptId,
                iconEmoji = entry.emoji,
                termSource = srcWord,
                termTarget = tgtWord,
                termTargetTts = tgtTts,
                pronunciationHint = pron,
                simpleMeaningTarget = example
            )
        }
    }

    private suspend fun buildVocabFromInput(
        sentences: List<String>,
        matchedConcepts: List<LexiconEntryEntity>,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage,
        scriptMode: TribalScriptMode
    ): List<VocabBridgeItem> {
        val result = buildVocabFromLexicon(matchedConcepts, sourceLang, targetLang, scriptMode).toMutableList()

        // Extract additional content words from the user's exact paragraph
        val freq = linkedMapOf<String, Int>()
        val original = mutableMapOf<String, String>()
        for (s in sentences) {
            for (tok in ScriptDetector.tokenizeWords(s)) {
                val low = tok.lowercase(Locale.ROOT)
                if (low.length < 3 || low in stopWords) continue
                freq[low] = (freq[low] ?: 0) + 1
                original.putIfAbsent(low, tok)
            }
        }
        val extraWords = freq.entries
            .sortedByDescending { it.value * 5 + it.key.length }
            .mapNotNull { original[it.key] }

        for (w in extraWords) {
            if (result.size >= 6) break
            if (result.any { it.termSource.equals(w, ignoreCase = true) }) continue
            val tr = translator.translate(w, sourceLang, targetLang, scriptMode)
            result.add(
                VocabBridgeItem(
                    id = "v_${result.size + 1}",
                    iconEmoji = matchedConcepts.firstOrNull()?.emoji ?: "🔤",
                    termSource = w,
                    termTarget = tr.translatedText.ifBlank { w },
                    termTargetTts = tr.ttsDevanagariText.ifBlank { tr.translatedText },
                    pronunciationHint = tr.phoneticGuide,
                    simpleMeaningTarget = "$w → ${tr.translatedText}"
                )
            )
        }

        // Pad to at least 4 items using Jharkhand lexicon so Match Pairs & MCQs are always rich
        if (result.size < 4) {
            val cat = matchedConcepts.firstOrNull()?.category ?: "nature"
            val extras = translator.tribalEngine.getLexiconByCategory(cat)
                .ifEmpty { translator.tribalEngine.getAllLexicon() }
            val extraVocabs = buildVocabFromLexicon(extras, sourceLang, targetLang, scriptMode)
            for (ev in extraVocabs) {
                if (result.size >= 4) break
                if (result.none { it.termSource.equals(ev.termSource, ignoreCase = true) }) {
                    result.add(ev.copy(id = "v_${result.size + 1}"))
                }
            }
        }
        return result
    }

    private suspend fun resolvePackTitle(
        pack: JharkhandPackTemplate,
        lang: SupportedLanguage,
        scriptMode: TribalScriptMode
    ): String = when (lang) {
        SupportedLanguage.HINDI -> pack.topicHi
        SupportedLanguage.ENGLISH -> pack.topicEn
        SupportedLanguage.SANTALI ->
            if (scriptMode == TribalScriptMode.NATIVE_SCRIPT) translator.tribalEngine.romanToOlChiki(
                ScriptDetector.buildPronunciationHint(pack.topicSatDeva, SupportedLanguage.SANTALI)
            ) else pack.topicSatDeva
        SupportedLanguage.HO ->
            if (scriptMode == TribalScriptMode.NATIVE_SCRIPT) translator.tribalEngine.romanToWarangCiti(
                ScriptDetector.buildPronunciationHint(pack.topicHocDeva, SupportedLanguage.HO)
            ) else pack.topicHocDeva
        SupportedLanguage.MUNDARI -> pack.topicUnrDeva
        else -> translator.translate(pack.topicHi, SupportedLanguage.HINDI, lang, scriptMode).translatedText
    }

    private suspend fun resolvePackStory(
        pack: JharkhandPackTemplate,
        lang: SupportedLanguage,
        scriptMode: TribalScriptMode
    ): String = when (lang) {
        SupportedLanguage.HINDI -> pack.storyHi
        SupportedLanguage.ENGLISH -> pack.storyEn
        SupportedLanguage.SANTALI ->
            if (scriptMode == TribalScriptMode.NATIVE_SCRIPT && pack.storySatOlchiki.isNotBlank()) pack.storySatOlchiki
            else pack.storySatDeva
        SupportedLanguage.HO ->
            if (scriptMode == TribalScriptMode.NATIVE_SCRIPT && pack.storyHocWarang.isNotBlank()) pack.storyHocWarang
            else pack.storyHocDeva
        SupportedLanguage.MUNDARI -> pack.storyUnrDeva
        else -> translator.translate(pack.storyHi, SupportedLanguage.HINDI, lang, scriptMode).translatedText
    }

    private fun expandShortTopicSentences(
        topic: String,
        sourceLang: SupportedLanguage,
        concepts: List<LexiconEntryEntity>,
        scriptMode: TribalScriptMode
    ): List<String> {
        val clean = topic.ifBlank { "प्रकृति" }
        val wordList = concepts.take(3).joinToString(", ") {
            translator.tribalEngine.lexiconDisplay(it, sourceLang, scriptMode)
        }
        return when (sourceLang) {
            SupportedLanguage.HINDI -> listOf(
                "$clean हमारे जीवन और पर्यावरण का महत्वपूर्ण हिस्सा है।",
                if (wordList.isNotBlank()) "आज के पाठ में हम $wordList के बारे में सीखेंगे।"
                else "आओ मिलकर $clean के नए शब्द सीखें।",
                "अपनी मातृभाषा में पढ़ने से पाठ जल्दी समझ आता है।"
            )
            SupportedLanguage.SANTALI -> listOf(
                "$clean दो आबोवाक् पाठ काना।",
                if (wordList.isNotBlank()) "तेहेञ आबो $wordList बाबत तेबोन चेत् आ।"
                else "देला मित् तेबोन चेत् आ।"
            )
            SupportedLanguage.HO, SupportedLanguage.MUNDARI -> listOf(
                "$clean दो अबुवाः पड़हाव तनाः।",
                if (wordList.isNotBlank()) "तिसिङ अबु $wordList रेयाः इतुनआ।"
                else "दोलबु मिद ते इतुनआ।"
            )
            else -> listOf(
                "$clean is a wonderful topic in our primary classroom.",
                if (wordList.isNotBlank()) "In this lesson we learn words like $wordList."
                else "Let us explore the key words of $clean together.",
                "Learning in our mother tongue makes every idea crystal clear!"
            )
        }
    }

    private fun detectPackByKeywords(input: String): String? {
        val low = input.lowercase(Locale.ROOT)
        for ((packId, words) in packKeywords) {
            if (words.any { low.contains(it.lowercase(Locale.ROOT)) }) return packId
        }
        return null
    }

    private fun trimByDifficulty(data: WorksheetData, difficulty: DifficultyLevel): WorksheetData =
        when (difficulty) {
            DifficultyLevel.EASY -> data.copy(
                vocabulary = data.vocabulary.take(4),
                mcqs = data.mcqs.take(3),
                fillBlanks = data.fillBlanks.take(2),
                matchPairs = data.matchPairs.take(4),
                trueFalse = data.trueFalse.take(2),
                wordScrambles = data.wordScrambles.take(2)
            )
            DifficultyLevel.MEDIUM -> data.copy(
                vocabulary = data.vocabulary.take(5),
                mcqs = data.mcqs.take(4),
                fillBlanks = data.fillBlanks.take(2),
                matchPairs = data.matchPairs.take(4),
                trueFalse = data.trueFalse.take(2),
                wordScrambles = data.wordScrambles.take(2)
            )
            DifficultyLevel.CHALLENGE -> data.copy(
                vocabulary = data.vocabulary.take(6),
                mcqs = data.mcqs.take(4),
                fillBlanks = data.fillBlanks.take(3),
                matchPairs = data.matchPairs.take(4),
                trueFalse = data.trueFalse.take(3),
                wordScrambles = data.wordScrambles.take(3)
            )
        }

    private fun scrambleSafely(word: String, seed: Long): List<String> {
        val tiles = ScriptDetector.splitIndicGraphemes(word.replace(" ", ""))
        if (tiles.size <= 1) return tiles
        val rng = Random(seed)
        var shuffled = tiles.shuffled(rng)
        if (shuffled == tiles) shuffled = tiles.reversed()
        return shuffled
    }

    private fun buildConciseTitle(rawInput: String): String {
        val firstLine = rawInput.lineSequence().firstOrNull()?.trim().orEmpty()
        val words = firstLine.split(Regex("\\s+")).filter { it.isNotBlank() }
        return if (words.size <= 5) firstLine.trimEnd('.', '।', '?', '!')
        else words.take(5).joinToString(" ").trimEnd('.', '।', ',')
    }

    private fun buildFunFact(firstVocab: VocabBridgeItem?, targetLang: SupportedLanguage): String {
        val word = firstVocab?.termTarget ?: "जोहार"
        return when {
            targetLang.isJharkhandTribal -> "🦉 Birsa Tip: Tap 🔊 to hear '$word' (${firstVocab?.pronunciationHint.orEmpty()}) and say it aloud twice!"
            targetLang == SupportedLanguage.HINDI -> "🦉 बिरसा की टिप: '$word' को ज़ोर से बोलकर दोहराएँ!"
            else -> "🦉 Birsa Tip: Tap 🔊 on '$word' and practice saying it aloud!"
        }
    }

    private fun localizedMeaningQuestion(
        sourceWord: String,
        targetLang: SupportedLanguage,
        promptLang: SupportedLanguage,
        scriptMode: TribalScriptMode
    ): String {
        val tgtName = targetLang.preferredDisplayName(scriptMode)
        return when (promptLang) {
            SupportedLanguage.HINDI -> "'$sourceWord' को $tgtName में क्या कहते हैं?"
            SupportedLanguage.SANTALI -> "'$sourceWord' दो $tgtName ते चेत् को मेताक् आ?"
            SupportedLanguage.HO, SupportedLanguage.MUNDARI -> "'$sourceWord' के $tgtName रे चिकानाः को मेताः?"
            SupportedLanguage.MARATHI -> "'$sourceWord' ला $tgtName मध्ये काय म्हणतात?"
            else -> "What is '$sourceWord' called in ${targetLang.englishName}?"
        }
    }

    private fun sourceLangOrTargetIsTribal(s: SupportedLanguage, t: SupportedLanguage): Boolean =
        s.isJharkhandTribal || t.isJharkhandTribal
}
