from __future__ import annotations

from typing import Dict, Set

# All 22 Scheduled Indian Languages + English (Bhashini / IndicTrans2 ISO-639 codes)
SUPPORTED_LANGUAGES: Dict[str, Dict[str, str]] = {
    "en": {"name": "English", "native_name": "English", "script": "Latin", "bcp47": "en-IN"},
    "hi": {"name": "Hindi", "native_name": "हिन्दी", "script": "Devanagari", "bcp47": "hi-IN"},
    "mr": {"name": "Marathi", "native_name": "मराठी", "script": "Devanagari", "bcp47": "mr-IN"},
    "ta": {"name": "Tamil", "native_name": "தமிழ்", "script": "Tamil", "bcp47": "ta-IN"},
    "te": {"name": "Telugu", "native_name": "తెలుగు", "script": "Telugu", "bcp47": "te-IN"},
    "kn": {"name": "Kannada", "native_name": "ಕನ್ನಡ", "script": "Kannada", "bcp47": "kn-IN"},
    "ml": {"name": "Malayalam", "native_name": "മലയാളം", "script": "Malayalam", "bcp47": "ml-IN"},
    "bn": {"name": "Bengali", "native_name": "বাংলা", "script": "Bengali", "bcp47": "bn-IN"},
    "gu": {"name": "Gujarati", "native_name": "ગુજરાતી", "script": "Gujarati", "bcp47": "gu-IN"},
    "pa": {"name": "Punjabi", "native_name": "ਪੰਜਾਬੀ", "script": "Gurmukhi", "bcp47": "pa-IN"},
    "or": {"name": "Odia", "native_name": "ଓଡ଼ିଆ", "script": "Odia", "bcp47": "or-IN"},
    "as": {"name": "Assamese", "native_name": "অসমীয়া", "script": "Bengali-Assamese", "bcp47": "as-IN"},
    "ur": {"name": "Urdu", "native_name": "اردو", "script": "Perso-Arabic", "bcp47": "ur-IN"},
    "ks": {"name": "Kashmiri", "native_name": "कॉशुर / کٲشُر", "script": "Perso-Arabic / Devanagari", "bcp47": "ks-IN"},
    "sd": {"name": "Sindhi", "native_name": "सिंधी / سنڌي", "script": "Devanagari / Perso-Arabic", "bcp47": "sd-IN"},
    "mni": {"name": "Manipuri", "native_name": "মৈতৈলোন্", "script": "Bengali / Meitei Mayek", "bcp47": "mni-IN"},
    "ne": {"name": "Nepali", "native_name": "नेपाली", "script": "Devanagari", "bcp47": "ne-NP"},
    "kok": {"name": "Konkani", "native_name": "कोंकणी", "script": "Devanagari", "bcp47": "kok-IN"},
    "mai": {"name": "Maithili", "native_name": "मैथिली", "script": "Devanagari", "bcp47": "mai-IN"},
    "doi": {"name": "Dogri", "native_name": "डोगरी", "script": "Devanagari", "bcp47": "doi-IN"},
    "brx": {"name": "Bodo", "native_name": "बड़ो", "script": "Devanagari", "bcp47": "brx-IN"},
    "sat": {"name": "Santali", "native_name": "ᱥᱟᱱᱛᱟᱲᱤ", "script": "Ol Chiki", "bcp47": "sat-IN"},
    "sa": {"name": "Sanskrit", "native_name": "संस्कृतम्", "script": "Devanagari", "bcp47": "sa-IN"},
}

LOW_RESOURCE_LANGUAGES: Set[str] = {"ks", "mni", "sd", "doi", "mai", "sat", "brx", "kok"}


def format_language_descriptor(code: str) -> str:
    meta = SUPPORTED_LANGUAGES.get(code, {"name": code, "native_name": code, "script": "Native"})
    return f"{meta['name']} ({meta['native_name']}, Script: {meta['script']}, ISO: {code})"


def detect_language_code(text: str) -> str:
    """
    Deterministic, zero-latency Unicode script & lexical detector for `source_language='auto'`.
    Handles Devanagari (Hindi / Marathi / Nepali / Sanskrit), Tamil, Telugu, Kannada, Malayalam,
    Bengali/Assamese, Gujarati, Gurmukhi (Punjabi), Odia, Perso-Arabic (Urdu), Ol Chiki (Santali),
    Meitei Mayek (Manipuri), and Latin (English).
    """
    buckets: Dict[str, int] = {
        "deva": 0,
        "ta": 0,
        "te": 0,
        "kn": 0,
        "ml": 0,
        "bn_as": 0,
        "gu": 0,
        "pa": 0,
        "or": 0,
        "ur": 0,
        "sat": 0,
        "mni": 0,
        "en": 0,
    }

    for ch in text:
        cp = ord(ch)
        if 0x0900 <= cp <= 0x097F:
            buckets["deva"] += 1
        elif 0x0B80 <= cp <= 0x0BFF:
            buckets["ta"] += 1
        elif 0x0C00 <= cp <= 0x0C7F:
            buckets["te"] += 1
        elif 0x0C80 <= cp <= 0x0CFF:
            buckets["kn"] += 1
        elif 0x0D00 <= cp <= 0x0D7F:
            buckets["ml"] += 1
        elif 0x0980 <= cp <= 0x09FF:
            buckets["bn_as"] += 1
        elif 0x0A80 <= cp <= 0x0AFF:
            buckets["gu"] += 1
        elif 0x0A00 <= cp <= 0x0A7F:
            buckets["pa"] += 1
        elif 0x0B00 <= cp <= 0x0B7F:
            buckets["or"] += 1
        elif 0x0600 <= cp <= 0x06FF:
            buckets["ur"] += 1
        elif 0x1C50 <= cp <= 0x1C7F:
            buckets["sat"] += 1
        elif 0xABC0 <= cp <= 0xABFF:
            buckets["mni"] += 1
        elif ("A" <= ch <= "Z") or ("a" <= ch <= "z"):
            buckets["en"] += 1

    dominant, top_count = max(buckets.items(), key=lambda kv: kv[1])
    if top_count == 0 or dominant == "en":
        return "en"

    if dominant == "bn_as":
        # Assamese uses 'ৰ' (U+09F0) and 'ৱ' (U+09F1)
        if "\u09F0" in text or "\u09F1" in text:
            return "as"
        return "bn"

    if dominant == "deva":
        marathi_markers = ("ळ", "आहे", "आहेत", "कसे", "कसा", "कशी", "म्हणजे", "वनस्पती", "मध्ये", "पासून", "तयार")
        if any(marker in text for marker in marathi_markers):
            return "mr"
        nepali_markers = ("छैन", "हुन्छ", "गर्छ", "हाम्रो", "तपाईं")
        if any(marker in text for marker in nepali_markers):
            return "ne"
        sanskrit_markers = ("अस्ति", "सन्ति", "भवति", "किम्", "गच्छति")
        if any(marker in text for marker in sanskrit_markers):
            return "sa"
        return "hi"

    return dominant
