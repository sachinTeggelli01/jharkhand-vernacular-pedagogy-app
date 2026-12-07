"""
Deterministic Ol Chiki (U+1C50–U+1C7F) <-> Devanagari <-> IPA Transliterator
and Hindi <-> Santhali / Ho / Mundari Compositional Numeracy Engine (0–99).

Designed for 100% offline low-resource MTB-MLE pedagogy (Jharkhand PALASH / NIPUN Bharat).
"""

from __future__ import annotations

import re
from dataclasses import dataclass
from typing import Dict, List, Optional, Tuple

# ---------------------------------------------------------------------------
# Ol Chiki Unicode Constants (U+1C50 - U+1C7F)
# ---------------------------------------------------------------------------
OL_DIGITS = "᱐᱑᱒᱓᱔᱕᱖᱗᱘᱙"
DEV_DIGITS = "०१२३४५६७८९"
ASCII_DIGITS = "0123456789"

OL_OH = "\u1c77"          # ᱷ Aspiration modifier
OL_MU = "\u1c78"          # ᱸ MU TTUDDAG (nasalization)
OL_GAAHLAA = "\u1c79"     # ᱹ GAAHLAA TTUDDAAG (low vowel / schwa modifier)
OL_MU_GAAHLAA = "\u1c7a"  # ᱺ Combined nasal + low vowel
OL_RELAA = "\u1c7b"       # ᱻ Vowel lengthening
OL_PHAARKAA = "\u1c7c"    # ᱼ Syllable / check separator
OL_AHAD = "\u1c7d"        # ᱽ De-glottalizer
OL_MUCAAD = "\u1c7e"      # ᱾ Sentence stop
OL_DOUBLE_MUCAAD = "\u1c7f"  # ᱿ Section stop

# Independent vowels in Devanagari and their dependent matras
OL_VOWELS_INDEP: Dict[str, str] = {
    "ᱚ": "ऑ",
    "ᱟ": "आ",
    "ᱤ": "इ",
    "ᱩ": "उ",
    "ᱮ": "ए",
    "ᱳ": "ओ",
}

OL_VOWELS_MATRA: Dict[str, str] = {
    "ᱚ": "ॉ",     # Open-mid back rounded vowel [ɔ]
    "ᱟ": "ा",     # Open vowel [a]
    "ᱤ": "ि",     # Close front [i]
    "ᱩ": "ु",     # Close back [u]
    "ᱮ": "े",     # Mid front [e]
    "ᱳ": "ो",     # Mid back [o]
}

# GAAHLAA TTUDDAAG (ᱹ) lowers/centralizes vowels: ᱟᱹ -> ॅ/अॅ [ə], ᱚᱹ -> ॅ
OL_VOWELS_GAAHLAA_INDEP: Dict[str, str] = {
    "ᱟ": "अॅ",
    "ᱚ": "अॅ",
    "ᱮ": "ऍ",
    "ᱳ": "ऑ",
    "ᱤ": "इ",
    "ᱩ": "उ",
}

OL_VOWELS_GAAHLAA_MATRA: Dict[str, str] = {
    "ᱟ": "ॅ",
    "ᱚ": "ॅ",
    "ᱮ": "ॅ",
    "ᱳ": "ॉ",
    "ᱤ": "ि",
    "ᱩ": "ु",
}

# Ol Chiki consonants -> Devanagari base consonant (inherent vowel stripped with halant when clustered)
OL_CONSONANTS: Dict[str, str] = {
    "ᱛ": "त",
    "ᱜ": "ग",
    "ᱝ": "ङ",
    "ᱞ": "ल",
    "ᱠ": "क",
    "ᱡ": "ज",
    "ᱢ": "म",
    "ᱣ": "व",
    "ᱥ": "स",
    "ᱦ": "ह",
    "ᱧ": "ञ",
    "ᱨ": "र",
    "ᱪ": "च",
    "ᱫ": "द",
    "ᱬ": "ण",
    "ᱭ": "य",
    "ᱯ": "प",
    "ᱰ": "ड",
    "ᱱ": "न",
    "ᱲ": "ड़",
    "ᱴ": "ट",
    "ᱵ": "ब",
    "ᱶ": "वँ",
}

# Aspirated pairs (Consonant + ᱷ U+1C77)
OL_ASPIRATED: Dict[str, str] = {
    "ᱛ": "थ",
    "ᱜ": "घ",
    "ᱠ": "ख",
    "ᱡ": "झ",
    "ᱪ": "छ",
    "ᱫ": "ध",
    "ᱯ": "फ",
    "ᱰ": "ढ",
    "ᱴ": "ठ",
    "ᱵ": "भ",
}

# Ol Chiki -> IPA mapping for TTS phonetic bridge & phoneme synthesis
OL_TO_IPA: Dict[str, str] = {
    "ᱚ": "ɔ",
    "ᱟ": "a",
    "ᱤ": "i",
    "ᱩ": "u",
    "ᱮ": "e",
    "ᱳ": "o",
    "ᱛ": "t̪",
    "ᱜ": "ɡ",
    "ᱝ": "ŋ",
    "ᱞ": "l",
    "ᱠ": "k",
    "ᱡ": "dʒ",
    "ᱢ": "m",
    "ᱣ": "w",
    "ᱥ": "s",
    "ᱦ": "h",
    "ᱧ": "ɲ",
    "ᱨ": "r",
    "ᱪ": "tʃ",
    "ᱫ": "d̪",
    "ᱬ": "ɳ",
    "ᱭ": "j",
    "ᱯ": "p",
    "ᱰ": "ɖ",
    "ᱱ": "n",
    "ᱲ": "ɽ",
    "ᱴ": "ʈ",
    "ᱵ": "b",
    "ᱶ": "w̃",
    "ᱷ": "ʰ",
    "ᱸ": "̃",
    "ᱹ": "ə",
    "ᱺ": "ə̃",
    "ᱻ": "ː",
    "ᱼ": "",
    "ᱽ": "",
    "᱾": ".",
    "᱿": ".",
}

DEV_TO_OL_INDEP_VOWEL: Dict[str, str] = {
    "अ": "ᱚ",
    "ऑ": "ᱚ",
    "आ": "ᱟ",
    "इ": "ᱤ",
    "ई": "ᱤ",
    "उ": "ᱩ",
    "ऊ": "ᱩ",
    "ए": "ᱮ",
    "ऐ": "ᱮᱭ",
    "ओ": "ᱳ",
    "औ": "ᱳᱣ",
    "ऋ": "ᱨᱤ",
}

DEV_TO_OL_MATRA: Dict[str, str] = {
    "ा": "ᱟ",
    "ि": "ᱤ",
    "ी": "ᱤ",
    "ु": "ᱩ",
    "ू": "ᱩ",
    "े": "ᱮ",
    "ै": "ᱮᱭ",
    "ो": "ᱳ",
    "ौ": "ᱳᱣ",
    "ॉ": "ᱚ",
    "ॅ": "ᱟᱹ",
    "ृ": "ᱨᱤ",
}

DEV_TO_OL_CONSONANT: Dict[str, str] = {
    "क": "ᱠ",
    "ख": "ᱠᱷ",
    "ग": "ᱜ",
    "घ": "ᱜᱷ",
    "ङ": "ᱝ",
    "च": "ᱪ",
    "छ": "ᱪᱷ",
    "ज": "ᱡ",
    "झ": "ᱡᱷ",
    "ञ": "ᱧ",
    "ट": "ᱴ",
    "ठ": "ᱴᱷ",
    "ड": "ᱰ",
    "ढ": "ᱰᱷ",
    "ण": "ᱬ",
    "त": "ᱛ",
    "थ": "ᱛᱷ",
    "द": "ᱫ",
    "ध": "ᱫᱷ",
    "न": "ᱱ",
    "प": "ᱯ",
    "फ": "ᱯᱷ",
    "ब": "ᱵ",
    "भ": "ᱵᱷ",
    "म": "ᱢ",
    "य": "ᱭ",
    "र": "ᱨ",
    "ल": "ᱞ",
    "व": "ᱣ",
    "श": "ᱥ",
    "ष": "ᱥ",
    "स": "ᱥ",
    "ह": "ᱦ",
    "ड़": "ᱲ",
    "ढ़": "ᱲᱷ",
}


def ascii_to_ol_chiki_digits(text: str) -> str:
    """Convert ASCII/Devanagari digits into Ol Chiki digits."""
    table = str.maketrans(ASCII_DIGITS + DEV_DIGITS, OL_DIGITS + OL_DIGITS)
    return text.translate(table)


def ol_chiki_to_devanagari(text: str) -> str:
    """
    Deterministic Ol Chiki -> Devanagari phonetic transliterator.
    Produces classroom-readable Devanagari for Hindi-medium teachers
    who are still learning Ol Chiki script.
    """
    out: List[str] = []
    n = len(text)
    i = 0

    while i < n:
        ch = text[i]

        # Digits
        if ch in OL_DIGITS:
            out.append(DEV_DIGITS[OL_DIGITS.index(ch)])
            i += 1
            continue

        # Punctuation
        if ch == OL_MUCAAD:
            out.append("।")
            i += 1
            continue
        if ch == OL_DOUBLE_MUCAAD:
            out.append("॥")
            i += 1
            continue
        if ch in (OL_PHAARKAA, OL_AHAD, OL_RELAA):
            i += 1
            continue

        # Standalone Vowel
        if ch in OL_VOWELS_INDEP:
            nasal = ""
            gaahlaa = False
            j = i + 1
            while j < n and text[j] in (OL_GAAHLAA, OL_MU, OL_MU_GAAHLAA, OL_RELAA):
                if text[j] == OL_GAAHLAA:
                    gaahlaa = True
                elif text[j] == OL_MU:
                    nasal = "ँ"
                elif text[j] == OL_MU_GAAHLAA:
                    gaahlaa = True
                    nasal = "ँ"
                j += 1
            base = OL_VOWELS_GAAHLAA_INDEP[ch] if gaahlaa else OL_VOWELS_INDEP[ch]
            out.append(base + nasal)
            i = j
            continue

        # Consonant
        if ch in OL_CONSONANTS:
            j = i + 1
            if j < n and text[j] == OL_OH and ch in OL_ASPIRATED:
                cons = OL_ASPIRATED[ch]
                j += 1
            else:
                cons = OL_CONSONANTS[ch]

            # Skip AHAD if immediately after checked stop
            if j < n and text[j] == OL_AHAD:
                j += 1

            # Check if followed by a vowel
            if j < n and text[j] in OL_VOWELS_MATRA:
                v = text[j]
                j += 1
                nasal = ""
                gaahlaa = False
                while j < n and text[j] in (OL_GAAHLAA, OL_MU, OL_MU_GAAHLAA, OL_RELAA):
                    if text[j] == OL_GAAHLAA:
                        gaahlaa = True
                    elif text[j] == OL_MU:
                        nasal = "ँ"
                    elif text[j] == OL_MU_GAAHLAA:
                        gaahlaa = True
                        nasal = "ँ"
                    j += 1

                if gaahlaa:
                    matra = OL_VOWELS_GAAHLAA_MATRA[v]
                elif v == "ᱚ":
                    # In classroom Devanagari, inherent 'अ'/ऑ for Santhali 'ᱚ' reads cleanly as 'ो' or bare consonant
                    matra = "ो"
                else:
                    matra = OL_VOWELS_MATRA[v]

                out.append(cons + matra + nasal)
                i = j
            else:
                # Word-final or pre-consonantal bare consonant
                if j < n and text[j] in OL_CONSONANTS and ch not in ("ᱝ", "ᱧ"):
                    out.append(cons + "्")
                else:
                    out.append(cons)
                i = j
            continue

        # Stray nasalization or passthrough
        if ch == OL_MU:
            out.append("ं")
        else:
            out.append(ch)
        i += 1

    return "".join(out)


def devanagari_to_ol_chiki(text: str) -> str:
    """
    Deterministic Devanagari -> Ol Chiki transliterator for Santhali phonetic text.
    """
    # Normalize nukta-composed ड़ / ढ़ first
    normalized = text.replace("ड\u093c", "ड़").replace("ढ\u093c", "ढ़")
    out: List[str] = []
    n = len(normalized)
    i = 0

    while i < n:
        ch = normalized[i]

        if ch in DEV_DIGITS:
            out.append(OL_DIGITS[DEV_DIGITS.index(ch)])
            i += 1
            continue
        if ch in ASCII_DIGITS:
            out.append(OL_DIGITS[ASCII_DIGITS.index(ch)])
            i += 1
            continue
        if ch == "।":
            out.append(OL_MUCAAD)
            i += 1
            continue
        if ch == "॥":
            out.append(OL_DOUBLE_MUCAAD)
            i += 1
            continue

        if ch in DEV_TO_OL_INDEP_VOWEL:
            out.append(DEV_TO_OL_INDEP_VOWEL[ch])
            i += 1
            continue

        if ch in DEV_TO_OL_CONSONANT:
            out.append(DEV_TO_OL_CONSONANT[ch])
            j = i + 1
            if j < n and normalized[j] == "्":
                # Virama suppresses inherent vowel
                i = j + 1
            elif j < n and normalized[j] in DEV_TO_OL_MATRA:
                out.append(DEV_TO_OL_MATRA[normalized[j]])
                i = j + 1
            else:
                # Add inherent vowel if followed by another Devanagari letter (not word end)
                if j < n and (normalized[j] in DEV_TO_OL_CONSONANT or normalized[j] in ("ं", "ँ")):
                    out.append("ᱚ")
                i = j
            continue

        if ch in ("ं", "ँ"):
            out.append(OL_MU)
            i += 1
            continue

        out.append(ch)
        i += 1

    return "".join(out)


def ol_chiki_to_ipa(text: str) -> str:
    """Convert Ol Chiki text to clean IPA string for on-device VITS / formant TTS."""
    out: List[str] = []
    n = len(text)
    i = 0
    while i < n:
        ch = text[i]
        if ch in ("ᱟ", "ᱚ") and i + 1 < n and text[i + 1] == OL_GAAHLAA:
            out.append("ə")
            i += 2
            continue
        if ch in ("ᱟ", "ᱚ") and i + 1 < n and text[i + 1] == OL_MU_GAAHLAA:
            out.append("ə̃")
            i += 2
            continue
        out.append(OL_TO_IPA.get(ch, ch))
        i += 1
    return "".join(out)


# ---------------------------------------------------------------------------
# Deterministic Tribal Numeracy Engine (0–99) for NIPUN Bharat FLN
# ---------------------------------------------------------------------------
@dataclass(frozen=True)
class NumberEntry:
    value: int
    hindi: str
    santhali_ol: str
    santhali_deva: str
    ho_deva: str
    mundari_deva: str


SANTHALI_ONES_OL = {
    0: "ᱥᱩᱱ",
    1: "ᱢᱤᱫ",
    2: "ᱵᱟᱨ",
    3: "ᱯᱮ",
    4: "ᱯᱩᱱ",
    5: "ᱢᱚᱬᱮ",
    6: "ᱛᱩᱨᱩᱭ",
    7: "ᱮᱭᱟᱭ",
    8: "ᱤᱨᱟᱹᱞ",
    9: "ᱟᱨᱮ",
    10: "ᱜᱮᱞ",
}

SANTHALI_ONES_DEVA = {
    0: "सुन",
    1: "मिद",
    2: "बार",
    3: "पे",
    4: "पुन",
    5: "मोणे",
    6: "तुरुय",
    7: "एयाय",
    8: "इरॅल",
    9: "आरे",
    10: "गेल",
}

HO_ONES_DEVA = {
    0: "सुन",
    1: "मियाद",
    2: "बारिया",
    3: "आपिया",
    4: "उपुनिया",
    5: "मोया",
    6: "तुरिया",
    7: "आया",
    8: "इरिलिया",
    9: "आरेया",
    10: "गेलेया",
}

MUNDARI_ONES_DEVA = {
    0: "सुन",
    1: "मियाद",
    2: "बारिया",
    3: "आपिया",
    4: "उपुनिया",
    5: "मोड़ेया",
    6: "तुरिया",
    7: "एया",
    8: "इरालिया",
    9: "आरेया",
    10: "गेलेया",
}

HINDI_NUMBERS_0_99: Dict[int, str] = {
    0: "शून्य", 1: "एक", 2: "दो", 3: "तीन", 4: "चार",
    5: "पाँच", 6: "छह", 7: "सात", 8: "आठ", 9: "नौ",
    10: "दस", 11: "ग्यारह", 12: "बारह", 13: "तेरह", 14: "चौदह",
    15: "पंद्रह", 16: "सोलह", 17: "सत्रह", 18: "अठारह", 19: "उन्नीस",
    20: "बीस", 21: "इक्कीस", 22: "बाईस", 23: "तेईस", 24: "चौबीस",
    25: "पच्चीस", 26: "छब्बीस", 27: "सत्ताईस", 28: "अट्ठाईस", 29: "उनतीस",
    30: "तीस", 31: "इकतीस", 32: "बत्तीस", 33: "तैंतीस", 34: "चौंतीस",
    35: "पैंतीस", 36: "छत्तीस", 37: "सैंतीस", 38: "अड़तीस", 39: "उनतालीस",
    40: "चालीस", 41: "इकतालीस", 42: "बयालीस", 43: "तैंतालीस", 44: "चवालीस",
    45: "पैंतालीस", 46: "छियालीस", 47: "सैंतालीस", 48: "अड़तालीस", 49: "उनचास",
    50: "पचास", 51: "इक्यावन", 52: "बावन", 53: "तिरेपन", 54: "चौवन",
    55: "पचपन", 56: "छप्पन", 57: "सत्तावन", 58: "अट्ठावन", 59: "उनसठ",
    60: "साठ", 61: "इकसठ", 62: "बासठ", 63: "तिरेसठ", 64: "चौंसठ",
    65: "पैंसठ", 66: "छियासठ", 67: "सड़सठ", 68: "अड़सठ", 69: "उनहत्तर",
    70: "सत्तर", 71: "इकहत्तर", 72: "बहत्तर", 73: "तिहत्तर", 74: "चौहत्तर",
    75: "पचहत्तर", 76: "छिहत्तर", 77: "सतहत्तर", 78: "अठहत्तर", 79: "उनासी",
    80: "अस्सी", 81: "इक्यासी", 82: "बयासी", 83: "तिरासी", 84: "चौरासी",
    85: "पचासी", 86: "छियासी", 87: "सत्तासी", 88: "अट्ठासी", 89: "नवासी",
    90: "नब्बे", 91: "इक्यानवे", 92: "बानवे", 93: "तिरानवे", 94: "चौरानवे",
    95: "पचानवे", 96: "छियानवे", 97: "सत्तानवे", 98: "अट्ठानवे", 99: "निन्यानवे",
}


def compose_number(n: int) -> NumberEntry:
    """Deterministically compose any number 0..99 in Hindi, Santhali, Ho, and Mundari."""
    if not (0 <= n <= 99):
        raise ValueError(f"FLN numeracy range is 0..99, got {n}")

    if n <= 10:
        return NumberEntry(
            value=n,
            hindi=HINDI_NUMBERS_0_99[n],
            santhali_ol=SANTHALI_ONES_OL[n],
            santhali_deva=SANTHALI_ONES_DEVA[n],
            ho_deva=HO_ONES_DEVA[n],
            mundari_deva=MUNDARI_ONES_DEVA[n],
        )

    tens, ones = divmod(n, 10)
    if tens == 1:
        sat_ol = f"ᱜᱮᱞ {SANTHALI_ONES_OL[ones]}"
        sat_deva = f"गेल {SANTHALI_ONES_DEVA[ones]}"
        ho_deva = f"गेल {HO_ONES_DEVA[ones]}"
        unr_deva = f"गेल {MUNDARI_ONES_DEVA[ones]}"
    else:
        sat_tens_ol = f"{SANTHALI_ONES_OL[tens]} ᱜᱮᱞ"
        sat_tens_deva = f"{SANTHALI_ONES_DEVA[tens]} गेल"
        ho_tens = f"{HO_ONES_DEVA[tens]} गेल"
        unr_tens = f"{MUNDARI_ONES_DEVA[tens]} गेल"
        if ones == 0:
            sat_ol = sat_tens_ol
            sat_deva = sat_tens_deva
            ho_deva = ho_tens
            unr_deva = unr_tens
        else:
            sat_ol = f"{sat_tens_ol} {SANTHALI_ONES_OL[ones]}"
            sat_deva = f"{sat_tens_deva} {SANTHALI_ONES_DEVA[ones]}"
            ho_deva = f"{ho_tens} {HO_ONES_DEVA[ones]}"
            unr_deva = f"{unr_tens} {MUNDARI_ONES_DEVA[ones]}"

    return NumberEntry(
        value=n,
        hindi=HINDI_NUMBERS_0_99[n],
        santhali_ol=sat_ol,
        santhali_deva=sat_deva,
        ho_deva=ho_deva,
        mundari_deva=unr_deva,
    )


def normalize_for_fts(text: str) -> str:
    """Normalize Hindi/Santhali/English text for deterministic FTS5 indexing & lookup."""
    text = text.strip().lower()
    text = re.sub(r"[?!.,।॥᱾᱿\-–—\"'()\[\]{}:;]", " ", text)
    text = re.sub(r"\s+", " ", text).strip()
    return text
