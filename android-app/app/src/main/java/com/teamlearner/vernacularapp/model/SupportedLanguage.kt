package com.teamlearner.vernacularapp.model

import com.google.mlkit.nl.translate.TranslateLanguage
import java.util.Locale

/**
 * Dual-script preference for Jharkhand tribal languages that use both an indigenous script
 * (Ol Chiki for Santali, Warang Citi for Ho) and easy-to-read Devanagari.
 */
enum class TribalScriptMode(val code: String, val label: String, val shortLabel: String) {
    DEVANAGARI("devanagari", "Devanagari (Easy to Read)", "देवनागरी"),
    NATIVE_SCRIPT("native", "Native Script (Ol Chiki / Warang Citi)", "Native");

    companion object {
        fun fromCode(code: String?): TribalScriptMode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DEVANAGARI
    }
}

/**
 * All 12 100% offline languages supported by the Jharkhand Tribal & Vernacular Edition:
 * - 3 Jharkhand Tribal Languages (Santali, Ho, Mundari): built-in Room lexicon + phrase engine
 *   that works immediately in Airplane Mode with ZERO downloads.
 * - 9 Major Indian & Link Languages: ML Kit On-Device + 391-term cold-start offline glossary.
 */
enum class SupportedLanguage(
    val code: String,
    val mlKitCode: String?,
    val englishName: String,
    val nativeDevanagariName: String,
    val nativeScriptName: String,
    val nativeScriptLabel: String,
    val scriptGlyph: String,
    val bcp47Tag: String,
    val isJharkhandTribal: Boolean = false,
    val supportsDualScript: Boolean = false,
    val isRtl: Boolean = false
) {
    // --- Tier 1: Jharkhand Tribal Languages (100% Built-in Offline) ---
    SANTALI(
        code = "sat",
        mlKitCode = null,
        englishName = "Santali",
        nativeDevanagariName = "संताली",
        nativeScriptName = "ᱥᱟᱱᱛᱟᱲᱤ",
        nativeScriptLabel = "Ol Chiki",
        scriptGlyph = "ᱥ",
        bcp47Tag = "hi-IN",
        isJharkhandTribal = true,
        supportsDualScript = true
    ),
    HO(
        code = "hoc",
        mlKitCode = null,
        englishName = "Ho",
        nativeDevanagariName = "हो",
        nativeScriptName = "𑢹𑣉𑣉",
        nativeScriptLabel = "Warang Citi",
        scriptGlyph = "𑢹",
        bcp47Tag = "hi-IN",
        isJharkhandTribal = true,
        supportsDualScript = true
    ),
    MUNDARI(
        code = "unr",
        mlKitCode = null,
        englishName = "Mundari",
        nativeDevanagariName = "मुंडारी",
        nativeScriptName = "मुंडारी",
        nativeScriptLabel = "Devanagari",
        scriptGlyph = "मु",
        bcp47Tag = "hi-IN",
        isJharkhandTribal = true,
        supportsDualScript = false
    ),

    // --- Tier 2: Major Indian & Link Languages (ML Kit On-Device + Bundled Dictionary) ---
    HINDI("hi", TranslateLanguage.HINDI, "Hindi", "हिन्दी", "हिन्दी", "Devanagari", "अ", "hi-IN"),
    ENGLISH("en", TranslateLanguage.ENGLISH, "English", "English", "English", "Latin", "A", "en-IN"),
    MARATHI("mr", TranslateLanguage.MARATHI, "Marathi", "मराठी", "मराठी", "Devanagari", "म", "mr-IN"),
    BENGALI("bn", TranslateLanguage.BENGALI, "Bengali", "বাংলা", "বাংলা", "Bengali", "ব", "bn-IN"),
    GUJARATI("gu", TranslateLanguage.GUJARATI, "Gujarati", "ગુજરાતી", "ગુજરાતી", "Gujarati", "ગ", "gu-IN"),
    TAMIL("ta", TranslateLanguage.TAMIL, "Tamil", "தமிழ்", "தமிழ்", "Tamil", "த", "ta-IN"),
    TELUGU("te", TranslateLanguage.TELUGU, "Telugu", "తెలుగు", "తెలుగు", "Telugu", "తె", "te-IN"),
    KANNADA("kn", TranslateLanguage.KANNADA, "Kannada", "ಕನ್ನಡ", "ಕನ್ನಡ", "Kannada", "ಕ", "kn-IN"),
    URDU("ur", TranslateLanguage.URDU, "Urdu", "اردو", "اردو", "Perso-Arabic", "ا", "ur-IN", isRtl = true);

    fun preferredDisplayName(scriptMode: TribalScriptMode = TribalScriptMode.DEVANAGARI): String {
        return if (supportsDualScript && scriptMode == TribalScriptMode.NATIVE_SCRIPT) {
            nativeScriptName
        } else {
            nativeDevanagariName
        }
    }

    fun fullDisplayLabel(scriptMode: TribalScriptMode = TribalScriptMode.DEVANAGARI): String {
        val local = preferredDisplayName(scriptMode)
        return if (local.equals(englishName, ignoreCase = true)) {
            englishName
        } else {
            "$local ($englishName)"
        }
    }

    fun toTtsLocale(): Locale = Locale.forLanguageTag(bcp47Tag)

    companion object {
        val jharkhandTribalLanguages: List<SupportedLanguage> =
            entries.filter { it.isJharkhandTribal }

        val majorIndianLanguages: List<SupportedLanguage> =
            entries.filterNot { it.isJharkhandTribal }

        fun fromCode(code: String?): SupportedLanguage {
            val clean = code?.trim()?.lowercase(Locale.ROOT) ?: return HINDI
            return entries.firstOrNull {
                it.code == clean || (it.mlKitCode != null && it.mlKitCode == clean)
            } ?: HINDI
        }
    }
}

data class OfflinePackStatus(
    val language: SupportedLanguage,
    val isDownloaded: Boolean,
    val isDownloading: Boolean = false,
    val isBuiltIn: Boolean = false,
    val estimatedSizeMb: Int = 30
)
