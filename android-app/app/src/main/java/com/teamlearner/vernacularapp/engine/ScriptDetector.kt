package com.teamlearner.vernacularapp.engine

import com.teamlearner.vernacularapp.model.SupportedLanguage
import java.text.BreakIterator
import java.util.Locale

/**
 * 100% offline Unicode script auto-detector supporting Ol Chiki (Santali),
 * Warang Citi (Ho — supplementary plane U+118A0..U+118FF), Devanagari
 * (Hindi / Marathi / Santali / Ho / Mundari disambiguation), Bengali, Gujarati,
 * Tamil, Telugu, Kannada, Urdu, and Latin.
 */
object ScriptDetector {

    private val santaliDevaMarkers = setOf(
        "दाक्", "दारे", "सिंगी", "चांदो", "बाहा", "साकाम", "जोहार", "आयो", "गिदरा",
        "आसड़ा", "पुथी", "चेणे", "ओड़ाक्", "काना", "मेनाक्", "आबो", "इञ", "नापाय",
        "जापुद्", "सेरमा", "रिमिल", "हाकू", "बीर", "गाते", "माचेत्", "ताहेना", "एनेच्"
    )

    private val hoMundariDevaMarkers = setOf(
        "दाअ्", "दरु", "ओवाः", "ओड़ाः", "एंगा", "अपु", "होन", "हातु", "तनाः", "मेनाः",
        "अबु", "अइङ", "बुगिन", "गामा", "सिरमा", "ओए", "ओरे", "इतुन", "मियद्", "बरिया",
        "अपिया", "उपुनिया", "तइना", "ओड़ोः", "दोलबु", "चिकानाः", "फरचा"
    )

    private val marathiUniqueChars = setOf('ळ', 'ऱ', 'ॲ', 'ऑ', 'ॅ')

    private val marathiMarkers = setOf(
        "आहे", "आहेत", "नाही", "आणि", "म्हणजे", "मध्ये", "पासून", "करतात",
        "पाणी", "झाड", "झाडे", "शाळा", "तुमचे", "आपण", "येथे", "होते"
    )

    private val hindiMarkers = setOf(
        "है", "हैं", "नहीं", "और", "कैसे", "में", "से", "करते", "करता",
        "पौधे", "पौधा", "पानी", "पेड़", "किताब", "तुम्हारा", "हमारा", "यहाँ", "कहते"
    )

    private val indicViramas = setOf(
        '\u094D', // Devanagari Halant
        '\u09CD', // Bengali Hasanta
        '\u0ACD', // Gujarati Virama
        '\u0BCD', // Tamil Pulli
        '\u0C4D', // Telugu Virama
        '\u0CCD'  // Kannada Virama
    )

    private val devanagariConsonants = mapOf(
        'क' to "k", 'ख' to "kh", 'ग' to "g", 'घ' to "gh", 'ङ' to "ng",
        'च' to "ch", 'छ' to "chh", 'ज' to "j", 'झ' to "jh", 'ञ' to "ny",
        'ट' to "t", 'ठ' to "th", 'ड' to "d", 'ढ' to "dh", 'ण' to "n",
        'त' to "t", 'थ' to "th", 'द' to "d", 'ध' to "dh", 'न' to "n",
        'प' to "p", 'फ' to "ph", 'ब' to "b", 'भ' to "bh", 'म' to "m",
        'य' to "y", 'र' to "r", 'ल' to "l", 'ळ' to "l", 'व' to "w",
        'श' to "sh", 'ष' to "sh", 'स' to "s", 'ह' to "h", '\u095C' to "d", '\u095D' to "dh"
    )

    private val devanagariVowels = mapOf(
        'अ' to "a", 'आ' to "aa", 'इ' to "i", 'ई' to "ee", 'उ' to "u", 'ऊ' to "oo",
        'ऋ' to "ri", 'ए' to "e", 'ऐ' to "ai", 'ओ' to "o", 'औ' to "au",
        'ॲ' to "ae", 'ऑ' to "aw"
    )

    private val devanagariMatras = mapOf(
        'ा' to "a", 'ि' to "i", 'ी' to "ee", 'ु' to "u", 'ू' to "oo",
        'ृ' to "ri", 'े' to "e", 'ै' to "ai", 'ो' to "o", 'ौ' to "au",
        'ॅ' to "ae", 'ॉ' to "aw"
    )

    /**
     * Detects the dominant script & language using full Unicode code points (safe for
     * supplementary plane Warang Citi U+118A0..U+118FF as well as Ol Chiki U+1C50..U+1C7F).
     */
    fun detectLanguage(
        text: String,
        preferredDevanagari: SupportedLanguage = SupportedLanguage.HINDI
    ): SupportedLanguage {
        if (text.isBlank()) return preferredDevanagari

        var olChiki = 0
        var warangCiti = 0
        var devanagari = 0
        var bengali = 0
        var gujarati = 0
        var tamil = 0
        var telugu = 0
        var kannada = 0
        var urdu = 0
        var latin = 0
        var marathiGlyphHits = 0

        var idx = 0
        while (idx < text.length) {
            val cp = Character.codePointAt(text, idx)
            idx += Character.charCount(cp)
            when (cp) {
                in 0x1C50..0x1C7F -> olChiki++
                in 0x118A0..0x118FF -> warangCiti++
                in 0x0900..0x097F -> {
                    devanagari++
                    if (cp <= 0xFFFF && cp.toChar() in marathiUniqueChars) marathiGlyphHits += 2
                }
                in 0x0980..0x09FF -> bengali++
                in 0x0A80..0x0AFF -> gujarati++
                in 0x0B80..0x0BFF -> tamil++
                in 0x0C00..0x0C7F -> telugu++
                in 0x0C80..0x0CFF -> kannada++
                in 0x0600..0x06FF, in 0x0750..0x077F, in 0xFB50..0xFDFF, in 0xFE70..0xFEFF -> urdu++
                in 'A'.code..'Z'.code, in 'a'.code..'z'.code -> latin++
            }
        }

        // Indigenous tribal scripts immediately identify Santali / Ho
        if (olChiki > 0 && olChiki >= devanagari / 2) return SupportedLanguage.SANTALI
        if (warangCiti > 0 && warangCiti >= devanagari / 2) return SupportedLanguage.HO

        val scores = listOf(
            SupportedLanguage.HINDI to devanagari,
            SupportedLanguage.BENGALI to bengali,
            SupportedLanguage.GUJARATI to gujarati,
            SupportedLanguage.TAMIL to tamil,
            SupportedLanguage.TELUGU to telugu,
            SupportedLanguage.KANNADA to kannada,
            SupportedLanguage.URDU to urdu,
            SupportedLanguage.ENGLISH to latin
        )

        val winner = scores.maxByOrNull { it.second }
        if (winner == null || winner.second == 0) return preferredDevanagari
        if (winner.first != SupportedLanguage.HINDI) return winner.first

        // Disambiguate Devanagari: Santali vs Ho/Mundari vs Marathi vs Hindi
        val tokens = tokenizeWords(text)
        var satScore = 0
        var hmScore = 0
        var mrScore = marathiGlyphHits
        var hiScore = 0

        for (tok in tokens) {
            if (tok in santaliDevaMarkers) satScore += 4
            if (tok in hoMundariDevaMarkers) hmScore += 4
            if (tok in marathiMarkers) mrScore += 3
            if (tok in hindiMarkers) hiScore += 3
            if (tok.endsWith("क्") || tok.endsWith("च्")) satScore += 2
            if (tok.endsWith("ः") || tok.endsWith("अ्")) hmScore += 2
        }

        val maxDeva = maxOf(satScore, hmScore, mrScore, hiScore)
        if (maxDeva == 0) {
            return if (preferredDevanagari in setOf(
                    SupportedLanguage.HINDI,
                    SupportedLanguage.MARATHI,
                    SupportedLanguage.SANTALI,
                    SupportedLanguage.HO,
                    SupportedLanguage.MUNDARI
                )
            ) preferredDevanagari else SupportedLanguage.HINDI
        }

        return when (maxDeva) {
            satScore -> SupportedLanguage.SANTALI
            hmScore -> if (preferredDevanagari == SupportedLanguage.MUNDARI) {
                SupportedLanguage.MUNDARI
            } else {
                SupportedLanguage.HO
            }
            mrScore -> SupportedLanguage.MARATHI
            else -> SupportedLanguage.HINDI
        }
    }

    /**
     * Splits text on Indic Purna Viram (।, ॥), Ol Chiki Mucaaad (᱾), Urdu full stop (۔),
     * standard punctuation (. ? !), and newlines.
     */
    fun splitSentences(text: String): List<String> {
        if (text.isBlank()) return emptyList()
        val normalized = text
            .replace("\r\n", "\n")
            .replace("॥", "।")
            .replace(Regex("[ \\t]+"), " ")
            .trim()
        return normalized
            .split(Regex("(?<=[।.?!۔\u1C7E])\\s+|\\n+"))
            .map { it.trim().trim('•', '-', '*') }
            .filter { it.length >= 2 }
    }

    /**
     * Surrogate-pair-safe & combining-mark-safe Unicode word tokenizer.
     */
    fun tokenizeWords(text: String): List<String> {
        if (text.isBlank()) return emptyList()
        val words = mutableListOf<String>()
        val buf = StringBuilder()
        var idx = 0
        while (idx < text.length) {
            val cp = Character.codePointAt(text, idx)
            val charCount = Character.charCount(cp)
            val type = Character.getType(cp)
            val isWordCodePoint = Character.isLetter(cp) ||
                type == Character.NON_SPACING_MARK.toInt() ||
                type == Character.COMBINING_SPACING_MARK.toInt() ||
                type == Character.ENCLOSING_MARK.toInt() ||
                cp == 0x200D ||
                cp in 0x1C50..0x1C7F ||
                cp in 0x118A0..0x118FF ||
                cp == '\''.code

            if (isWordCodePoint) {
                buf.appendCodePoint(cp)
            } else if (buf.isNotEmpty()) {
                words.add(buf.toString())
                buf.setLength(0)
            }
            idx += charCount
        }
        if (buf.isNotEmpty()) words.add(buf.toString())
        return words
    }

    /**
     * Splits any word into intact grapheme/akshara tiles so Devanagari matras, conjuncts,
     * Ol Chiki letters, and Warang Citi surrogate pairs are NEVER broken apart.
     */
    fun splitIndicGraphemes(word: String): List<String> {
        val clean = word.trim()
        if (clean.isEmpty()) return emptyList()

        val iterator = BreakIterator.getCharacterInstance(Locale.ROOT)
        iterator.setText(clean)

        val baseClusters = mutableListOf<String>()
        var start = iterator.first()
        var end = iterator.next()
        while (end != BreakIterator.DONE) {
            val cluster = clean.substring(start, end)
            if (cluster.isNotBlank()) baseClusters.add(cluster)
            start = end
            end = iterator.next()
        }

        val merged = mutableListOf<String>()
        var i = 0
        while (i < baseClusters.size) {
            val sb = StringBuilder(baseClusters[i])
            while (sb.isNotEmpty() && sb.last() in indicViramas && i + 1 < baseClusters.size) {
                i++
                sb.append(baseClusters[i])
            }
            merged.add(sb.toString())
            i++
        }
        return merged
    }

    fun buildPronunciationHint(text: String, language: SupportedLanguage): String {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return ""
        if (language == SupportedLanguage.ENGLISH) return trimmed.lowercase(Locale.ROOT)
        if (containsDevanagari(trimmed)) return transliterateDevanagari(trimmed)
        val graphemes = splitIndicGraphemes(trimmed)
        return if (graphemes.size in 2..8) graphemes.joinToString(" · ") else trimmed
    }

    fun containsDevanagari(text: String): Boolean =
        text.any { it.code in 0x0900..0x097F }

    private fun transliterateDevanagari(input: String): String {
        val sb = StringBuilder()
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            when {
                ch.isWhitespace() -> sb.append(' ')
                ch in devanagariVowels -> sb.append(devanagariVowels[ch])
                ch in devanagariConsonants -> {
                    sb.append(devanagariConsonants[ch])
                    val next = input.getOrNull(i + 1)
                    when {
                        next == '\u094D' -> i++
                        next != null && next in devanagariMatras -> {
                            sb.append(devanagariMatras[next])
                            i++
                        }
                        else -> {
                            if (next != null && !next.isWhitespace()) sb.append('a')
                        }
                    }
                }
                ch == 'ं' || ch == 'ँ' -> sb.append('n')
                ch == 'ः' -> sb.append("'")
                ch == '़' -> Unit
                ch.isLetterOrDigit() -> sb.append(ch)
            }
            i++
        }
        return sb.toString().replace(Regex("\\s+"), " ").trim()
    }
}
