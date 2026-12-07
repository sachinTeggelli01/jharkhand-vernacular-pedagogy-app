package com.teamlearner.vernacularapp.model

import com.google.gson.annotations.SerializedName

enum class WorksheetDisplayMode(val label: String) {
    BILINGUAL("Bilingual"),
    TARGET_ONLY("Target Only"),
    SOURCE_ONLY("Source Only")
}

enum class DifficultyLevel(val code: String, val label: String, val emoji: String) {
    EASY("easy", "Easy", "🌱"),
    MEDIUM("medium", "Medium", "⭐"),
    CHALLENGE("challenge", "Challenge", "🚀");

    companion object {
        fun fromCode(code: String?): DifficultyLevel =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MEDIUM
    }
}

data class TopicPictureChip(
    val id: String,
    val emoji: String,
    val titleEn: String,
    val titleHi: String,
    val categoryKey: String,
    val tintHex: String
)

data class WorksheetMetadata(
    @SerializedName("title_source") val titleSource: String = "",
    @SerializedName("title_target") val titleTarget: String = "",
    @SerializedName("title_target_tts") val titleTargetTts: String = "",
    @SerializedName("source_lang") val sourceLang: String = "hi",
    @SerializedName("target_lang") val targetLang: String = "sat",
    @SerializedName("script_mode") val scriptMode: String = "devanagari",
    @SerializedName("grade") val grade: Int = 3,
    @SerializedName("difficulty") val difficulty: String = "medium",
    @SerializedName("estimated_minutes") val estimatedMinutes: Int = 10,
    @SerializedName("emoji") val emoji: String = "🌳",
    @SerializedName("engine_mode") val engineMode: String = "jharkhand_offline"
)

data class BilingualLessonCard(
    @SerializedName("summary_source") val summarySource: String = "",
    @SerializedName("summary_target") val summaryTarget: String = "",
    @SerializedName("summary_target_tts") val summaryTargetTts: String = "",
    @SerializedName("phonetic_guide") val phoneticGuide: String = "",
    @SerializedName("fun_fact_target") val funFactTarget: String = ""
)

data class VocabBridgeItem(
    @SerializedName("id") val id: String = "",
    @SerializedName("concept_id") val conceptId: String = "",
    @SerializedName("icon_emoji") val iconEmoji: String = "🌿",
    @SerializedName("term_source") val termSource: String = "",
    @SerializedName("term_target") val termTarget: String = "",
    @SerializedName("term_target_tts") val termTargetTts: String = "",
    @SerializedName("pronunciation_hint") val pronunciationHint: String = "",
    @SerializedName("simple_meaning_target") val simpleMeaningTarget: String = ""
)

data class McqItem(
    @SerializedName("id") val id: String = "",
    @SerializedName("question_source") val questionSource: String = "",
    @SerializedName("question_target") val questionTarget: String = "",
    @SerializedName("question_target_tts") val questionTargetTts: String = "",
    @SerializedName("options_source") val optionsSource: List<String> = emptyList(),
    @SerializedName("options_target") val optionsTarget: List<String> = emptyList(),
    @SerializedName("correct_index") val correctIndex: Int = 0,
    @SerializedName("explanation_source") val explanationSource: String = "",
    @SerializedName("explanation_target") val explanationTarget: String = ""
)

data class FillBlankItem(
    @SerializedName("id") val id: String = "",
    @SerializedName("sentence_source") val sentenceSource: String = "",
    @SerializedName("sentence_target") val sentenceTarget: String = "",
    @SerializedName("sentence_target_tts") val sentenceTargetTts: String = "",
    @SerializedName("answer_source") val answerSource: String = "",
    @SerializedName("answer_target") val answerTarget: String = "",
    @SerializedName("word_chips") val wordChips: List<String> = emptyList()
)

data class MatchPairItem(
    @SerializedName("id") val id: String = "",
    @SerializedName("left_source") val leftSource: String = "",
    @SerializedName("right_target") val rightTarget: String = ""
)

data class TrueFalseItem(
    @SerializedName("id") val id: String = "",
    @SerializedName("statement_source") val statementSource: String = "",
    @SerializedName("statement_target") val statementTarget: String = "",
    @SerializedName("statement_target_tts") val statementTargetTts: String = "",
    @SerializedName("is_true") val isTrue: Boolean = true,
    @SerializedName("explanation_target") val explanationTarget: String = ""
)

data class WordScrambleItem(
    @SerializedName("id") val id: String = "",
    @SerializedName("clue_source") val clueSource: String = "",
    @SerializedName("clue_emoji") val clueEmoji: String = "🧩",
    @SerializedName("answer_target") val answerTarget: String = "",
    @SerializedName("answer_target_tts") val answerTargetTts: String = "",
    @SerializedName("scrambled_tokens") val scrambledTokens: List<String> = emptyList()
)

data class WorksheetData(
    @SerializedName("metadata") val metadata: WorksheetMetadata = WorksheetMetadata(),
    @SerializedName("lesson_card") val lessonCard: BilingualLessonCard = BilingualLessonCard(),
    @SerializedName("vocabulary") val vocabulary: List<VocabBridgeItem> = emptyList(),
    @SerializedName("mcqs") val mcqs: List<McqItem> = emptyList(),
    @SerializedName("fill_blanks") val fillBlanks: List<FillBlankItem> = emptyList(),
    @SerializedName("match_pairs") val matchPairs: List<MatchPairItem> = emptyList(),
    @SerializedName("true_false") val trueFalse: List<TrueFalseItem> = emptyList(),
    @SerializedName("word_scrambles") val wordScrambles: List<WordScrambleItem> = emptyList()
)

data class GradeScoreResult(
    val correctCount: Int,
    val totalCount: Int,
    val percentage: Int,
    val starsEarned: Int,
    val celebrationTitle: String,
    val celebrationSubtitle: String
)

// ---------------------------------------------------------------------------
// Offline Asset Models (`jharkhand_lexicon.json`, `jharkhand_phrases.json`,
// `jharkhand_packs.json`, and major-language `offline_dictionary.json`)
// ---------------------------------------------------------------------------

data class JharkhandLexiconJsonItem(
    @SerializedName("concept_id") val conceptId: String = "",
    @SerializedName("category") val category: String = "general",
    @SerializedName("emoji") val emoji: String = "🌿",
    @SerializedName("en") val en: String = "",
    @SerializedName("hi") val hi: String = "",
    @SerializedName("sat_deva") val satDeva: String = "",
    @SerializedName("sat_olchiki") val satOlchiki: String = "",
    @SerializedName("sat_roman") val satRoman: String = "",
    @SerializedName("hoc_deva") val hocDeva: String = "",
    @SerializedName("hoc_warang") val hocWarang: String = "",
    @SerializedName("hoc_roman") val hocRoman: String = "",
    @SerializedName("unr_deva") val unrDeva: String = "",
    @SerializedName("unr_roman") val unrRoman: String = "",
    @SerializedName("example_hi") val exampleHi: String = "",
    @SerializedName("example_sat_deva") val exampleSatDeva: String = "",
    @SerializedName("example_hoc_deva") val exampleHocDeva: String = "",
    @SerializedName("example_unr_deva") val exampleUnrDeva: String = ""
)

data class JharkhandPhraseJsonItem(
    @SerializedName("phrase_id") val phraseId: String = "",
    @SerializedName("category") val category: String = "classroom",
    @SerializedName("emoji") val emoji: String = "💬",
    @SerializedName("en") val en: String = "",
    @SerializedName("hi") val hi: String = "",
    @SerializedName("sat_deva") val satDeva: String = "",
    @SerializedName("sat_olchiki") val satOlchiki: String = "",
    @SerializedName("sat_roman") val satRoman: String = "",
    @SerializedName("hoc_deva") val hocDeva: String = "",
    @SerializedName("hoc_warang") val hocWarang: String = "",
    @SerializedName("hoc_roman") val hocRoman: String = "",
    @SerializedName("unr_deva") val unrDeva: String = "",
    @SerializedName("unr_roman") val unrRoman: String = ""
)

data class JharkhandPackTemplate(
    @SerializedName("pack_id") val packId: String = "",
    @SerializedName("category") val category: String = "nature",
    @SerializedName("emoji") val emoji: String = "🌳",
    @SerializedName("topic_en") val topicEn: String = "",
    @SerializedName("topic_hi") val topicHi: String = "",
    @SerializedName("topic_sat_deva") val topicSatDeva: String = "",
    @SerializedName("topic_hoc_deva") val topicHocDeva: String = "",
    @SerializedName("topic_unr_deva") val topicUnrDeva: String = "",
    @SerializedName("grade") val grade: Int = 2,
    @SerializedName("subject") val subject: String = "EVS",
    @SerializedName("card_tint_hex") val cardTintHex: String = "#DCFCE7",
    @SerializedName("concept_ids") val conceptIds: List<String> = emptyList(),
    @SerializedName("story_hi") val storyHi: String = "",
    @SerializedName("story_en") val storyEn: String = "",
    @SerializedName("story_sat_deva") val storySatDeva: String = "",
    @SerializedName("story_sat_olchiki") val storySatOlchiki: String = "",
    @SerializedName("story_hoc_deva") val storyHocDeva: String = "",
    @SerializedName("story_hoc_warang") val storyHocWarang: String = "",
    @SerializedName("story_unr_deva") val storyUnrDeva: String = "",
    @SerializedName("fun_fact_hi") val funFactHi: String = "",
    @SerializedName("fun_fact_en") val funFactEn: String = ""
)

data class DictionaryEntry(
    @SerializedName("cat") val category: String = "general",
    @SerializedName("icon") val icon: String = "📘",
    @SerializedName("en") val en: String = "",
    @SerializedName("hi") val hi: String = "",
    @SerializedName("mr") val mr: String = "",
    @SerializedName("ta") val ta: String = "",
    @SerializedName("te") val te: String = "",
    @SerializedName("kn") val kn: String = "",
    @SerializedName("bn") val bn: String = "",
    @SerializedName("gu") val gu: String = "",
    @SerializedName("ur") val ur: String = ""
) {
    fun wordFor(langCode: String): String = when (langCode.lowercase()) {
        "en" -> en
        "hi" -> hi
        "mr" -> mr
        "ta" -> ta
        "te" -> te
        "kn" -> kn
        "bn" -> bn
        "gu" -> gu.ifBlank { hi }
        "ur" -> ur.ifBlank { hi }
        else -> en
    }
}

data class StarBadge(
    val id: String,
    val emoji: String,
    val title: String,
    val description: String,
    val isUnlocked: Boolean
)
