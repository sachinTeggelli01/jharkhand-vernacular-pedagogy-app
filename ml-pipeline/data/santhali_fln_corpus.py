"""
Authentic Hindi <-> Santhali (Ol Chiki + Devanagari) Classroom & FLN Corpus
for Jharkhand PALASH MTB-MLE Primary Education (Grades 1-3).
"""

from __future__ import annotations

from typing import Dict, List, TypedDict


class PhraseEntry(TypedDict):
    id: str
    lang_code: str          # "sat" | "hoc" | "unr"
    category: str           # "greeting" | "command" | "comprehension" | "numeracy" | "literacy" | "praise" | "routine"
    grade: int              # 1, 2, or 3 (0 = all primary grades)
    hindi: str
    english_gloss: str
    tribal_native: str      # Ol Chiki for Santhali; Devanagari/native for Ho/Mundari
    tribal_deva: str        # Devanagari transliteration for Hindi-medium teachers
    is_quick_chip: bool     # Highlighted in Live Classroom Translator quick bar


class GlossaryEntry(TypedDict):
    id: str
    lang_code: str
    domain: str             # "nature" | "classroom" | "numeracy" | "family" | "animal" | "verb" | "color" | "body"
    hindi: str
    english: str
    tribal_native: str
    tribal_deva: str
    pos: str                # "noun" | "verb" | "adj" | "num" | "expr"


class FlashcardSeed(TypedDict):
    id: str
    lang_code: str
    outcome_code: str
    grade: int
    domain: str             # "LITERACY" | "NUMERACY"
    icon_key: str           # Maps to offline Compose VectorCanvas artwork
    hindi: str
    english: str
    tribal_native: str
    tribal_deva: str
    example_hindi: str
    example_tribal_native: str
    example_tribal_deva: str


SANTHALI_PHRASES: List[PhraseEntry] = [
    # --- Greetings & Classroom Opening ---
    {
        "id": "sat_p_001", "lang_code": "sat", "category": "greeting", "grade": 0,
        "hindi": "नमस्ते बच्चों", "english_gloss": "Hello children",
        "tribal_native": "ᱡᱚᱦᱟᱨ ᱜᱤᱫᱽᱨᱟᱹ ᱠᱚ", "tribal_deva": "जोहार गिदरॅ को",
        "is_quick_chip": True,
    },
    {
        "id": "sat_p_002", "lang_code": "sat", "category": "greeting", "grade": 0,
        "hindi": "सुप्रभात बच्चों", "english_gloss": "Good morning children",
        "tribal_native": "ᱥᱮᱛᱟᱜ ᱡᱚᱦᱟᱨ ᱜᱤᱫᱽᱨᱟᱹ ᱠᱚ", "tribal_deva": "सेताग जोहार गिदरॅ को",
        "is_quick_chip": True,
    },
    {
        "id": "sat_p_003", "lang_code": "sat", "category": "greeting", "grade": 0,
        "hindi": "आप कैसे हैं", "english_gloss": "How are you all?",
        "tribal_native": "ᱪᱮᱫ ᱞᱮᱠᱟ ᱢᱮᱱᱟᱜ ᱯᱮᱭᱟ?", "tribal_deva": "चेद लेका मेनाग पेया?",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_004", "lang_code": "sat", "category": "greeting", "grade": 0,
        "hindi": "मैं ठीक हूँ", "english_gloss": "I am fine",
        "tribal_native": "ᱤᱧ ᱫᱚ ᱱᱟᱯᱟᱭ ᱜᱮᱭᱟᱹᱧ", "tribal_deva": "इञ दो नापाय गेयॅञ",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_005", "lang_code": "sat", "category": "greeting", "grade": 1,
        "hindi": "तुम्हारा नाम क्या है", "english_gloss": "What is your name?",
        "tribal_native": "ᱟᱢᱟᱜ ᱧᱩᱛᱩᱢ ᱫᱚ ᱪᱮᱫ?", "tribal_deva": "आमाग ञुतुम दो चेद?",
        "is_quick_chip": True,
    },
    {
        "id": "sat_p_006", "lang_code": "sat", "category": "greeting", "grade": 1,
        "hindi": "मेरा नाम सोमा है", "english_gloss": "My name is Soma",
        "tribal_native": "ᱤᱧᱟᱜ ᱧᱩᱛᱩᱢ ᱫᱚ ᱥᱚᱢᱟ ᱠᱟᱱᱟ", "tribal_deva": "इञाग ञुतुम दो सोमा काना",
        "is_quick_chip": False,
    },
    # --- Classroom Management Commands ---
    {
        "id": "sat_p_007", "lang_code": "sat", "category": "command", "grade": 0,
        "hindi": "बैठ जाओ", "english_gloss": "Sit down (everyone)",
        "tribal_native": "ᱫᱩᱲᱩᱵ ᱯᱮ", "tribal_deva": "दुड़ुब पे",
        "is_quick_chip": True,
    },
    {
        "id": "sat_p_008", "lang_code": "sat", "category": "command", "grade": 0,
        "hindi": "खड़े हो जाओ", "english_gloss": "Stand up (everyone)",
        "tribal_native": "ᱛᱤᱸᱜᱩᱱ ᱯᱮ", "tribal_deva": "तिंगुन पे",
        "is_quick_chip": True,
    },
    {
        "id": "sat_p_009", "lang_code": "sat", "category": "command", "grade": 0,
        "hindi": "शांत रहो", "english_gloss": "Please stay quiet",
        "tribal_native": "ᱛᱷᱤᱨ ᱠᱚᱜ ᱯᱮ", "tribal_deva": "थिर कोग पे",
        "is_quick_chip": True,
    },
    {
        "id": "sat_p_010", "lang_code": "sat", "category": "command", "grade": 0,
        "hindi": "ध्यान से सुनो", "english_gloss": "Listen carefully",
        "tribal_native": "ᱱᱟᱯᱟᱭ ᱛᱮ ᱟᱸᱡᱚᱢ ᱯᱮ", "tribal_deva": "नापाय ते आंजोम पे",
        "is_quick_chip": True,
    },
    {
        "id": "sat_p_011", "lang_code": "sat", "category": "command", "grade": 0,
        "hindi": "बोर्ड की तरफ देखो", "english_gloss": "Look at the blackboard",
        "tribal_native": "ᱵᱚᱨᱰ ᱥᱮᱫ ᱧᱮᱞ ᱯᱮ", "tribal_deva": "बोर्ड सेद ञेल पे",
        "is_quick_chip": True,
    },
    {
        "id": "sat_p_012", "lang_code": "sat", "category": "command", "grade": 0,
        "hindi": "अपनी किताब खोलो", "english_gloss": "Open your book",
        "tribal_native": "ᱟᱯᱮᱭᱟᱜ ᱯᱚᱛᱚᱵ ᱡᱷᱤᱡᱽ ᱯᱮ", "tribal_deva": "आपेयाग पोतोब झिज पे",
        "is_quick_chip": True,
    },
    {
        "id": "sat_p_013", "lang_code": "sat", "category": "command", "grade": 0,
        "hindi": "कॉपी में लिखो", "english_gloss": "Write in your notebook",
        "tribal_native": "ᱠᱟᱯᱤ ᱨᱮ ᱚᱞ ᱯᱮ", "tribal_deva": "कापी रे ओल पे",
        "is_quick_chip": True,
    },
    {
        "id": "sat_p_014", "lang_code": "sat", "category": "command", "grade": 0,
        "hindi": "मेरे बाद दोहराओ", "english_gloss": "Repeat after me",
        "tribal_native": "ᱤᱧ ᱛᱟᱭᱚᱢ ᱨᱚᱲ ᱯᱮ", "tribal_deva": "इञ तायोम रोड़ पे",
        "is_quick_chip": True,
    },
    {
        "id": "sat_p_015", "lang_code": "sat", "category": "command", "grade": 0,
        "hindi": "हाथ उठाओ", "english_gloss": "Raise your hand",
        "tribal_native": "ᱛᱤ ᱛᱩᱞ ᱯᱮ", "tribal_deva": "ति तुल पे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_016", "lang_code": "sat", "category": "command", "grade": 0,
        "hindi": "यहाँ आओ", "english_gloss": "Come here",
        "tribal_native": "ᱱᱚᱰᱮ ᱦᱤᱡᱩᱜ ᱢᱮ", "tribal_deva": "नोडे हिजुग मे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_017", "lang_code": "sat", "category": "command", "grade": 0,
        "hindi": "एक लाइन में खड़े हो जाओ", "english_gloss": "Stand in a line",
        "tribal_native": "ᱢᱤᱫ ᱫᱷᱟᱹᱲ ᱨᱮ ᱛᱤᱸᱜᱩᱱ ᱯᱮ", "tribal_deva": "मिद धॅड़ रे तिंगुन पे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_018", "lang_code": "sat", "category": "command", "grade": 0,
        "hindi": "किताब बंद करो", "english_gloss": "Close your book",
        "tribal_native": "ᱯᱚᱛᱚᱵ ᱵᱚᱸᱫᱽ ᱯᱮ", "tribal_deva": "पोतोब बोंध पे",
        "is_quick_chip": False,
    },
    # --- Comprehension & Student Responses ---
    {
        "id": "sat_p_019", "lang_code": "sat", "category": "comprehension", "grade": 0,
        "hindi": "क्या तुम समझ गए", "english_gloss": "Did you understand?",
        "tribal_native": "ᱪᱮᱫ ᱟᱯᱮ ᱵᱩᱡᱷᱟᱹᱣ ᱠᱮᱫᱟ?", "tribal_deva": "चेद आपे बुझॅव केदा?",
        "is_quick_chip": True,
    },
    {
        "id": "sat_p_020", "lang_code": "sat", "category": "comprehension", "grade": 0,
        "hindi": "हाँ मैं समझ गया", "english_gloss": "Yes, I understood",
        "tribal_native": "ᱦᱮᱸ, ᱤᱧ ᱵᱩᱡᱷᱟᱹᱣ ᱠᱮᱫᱟ", "tribal_deva": "हें, इञ बुझॅव केदा",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_021", "lang_code": "sat", "category": "comprehension", "grade": 0,
        "hindi": "मुझे समझ नहीं आया", "english_gloss": "I did not understand",
        "tribal_native": "ᱤᱧ ᱵᱟᱹᱧ ᱵᱩᱡᱷᱟᱹᱣ ᱞᱮᱫᱟ", "tribal_deva": "इञ बॅञ बुझॅव लेदा",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_022", "lang_code": "sat", "category": "comprehension", "grade": 0,
        "hindi": "फिर से बताइए", "english_gloss": "Please explain again",
        "tribal_native": "ᱟᱨᱦᱚᱸ ᱞᱟᱹᱭ ᱢᱮ", "tribal_deva": "आरहों लॅय मे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_023", "lang_code": "sat", "category": "comprehension", "grade": 0,
        "hindi": "सही उत्तर बताओ", "english_gloss": "Tell the correct answer",
        "tribal_native": "ᱴᱷᱤᱠ ᱛᱮᱞᱟ ᱞᱟᱹᱭ ᱯᱮ", "tribal_deva": "ठीक तेला लॅय पे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_024", "lang_code": "sat", "category": "comprehension", "grade": 0,
        "hindi": "कोई सवाल है क्या", "english_gloss": "Do you have any question?",
        "tribal_native": "ᱪᱮᱫ ᱡᱟᱦᱟᱸ ᱠᱩᱠᱞᱤ ᱢᱮᱱᱟᱜ-ᱟ?", "tribal_deva": "चेद जाहाँ कुकली मेनाग-आ?",
        "is_quick_chip": False,
    },
    # --- Praise & Encouragement ---
    {
        "id": "sat_p_025", "lang_code": "sat", "category": "praise", "grade": 0,
        "hindi": "बहुत अच्छा शाबाश", "english_gloss": "Very good! Well done!",
        "tribal_native": "ᱟᱹᱰᱤ ᱱᱟᱯᱟᱭ!", "tribal_deva": "अॅडी नापाय!",
        "is_quick_chip": True,
    },
    {
        "id": "sat_p_026", "lang_code": "sat", "category": "praise", "grade": 0,
        "hindi": "बिल्कुल सही जवाब", "english_gloss": "Absolutely correct answer",
        "tribal_native": "ᱟᱹᱰᱤ ᱴᱷᱤᱠ ᱛᱮᱞᱟ", "tribal_deva": "अॅडी ठीक तेला",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_027", "lang_code": "sat", "category": "praise", "grade": 0,
        "hindi": "फिर से कोशिश करो", "english_gloss": "Try again, you can do it",
        "tribal_native": "ᱟᱨᱦᱚᱸ ᱠᱩᱨᱩᱢᱩᱴᱩᱭ ᱢᱮ", "tribal_deva": "आरहों कुरुमुटुय मे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_028", "lang_code": "sat", "category": "praise", "grade": 0,
        "hindi": "सभी बच्चे ताली बजाओ", "english_gloss": "Everyone clap your hands",
        "tribal_native": "ᱡᱚᱛᱚ ᱜᱤᱫᱽᱨᱟᱹ ᱛᱤ ᱛᱷᱟᱭᱟᱹ ᱯᱮ", "tribal_deva": "जोतो गिदरॅ ति थायॅ पे",
        "is_quick_chip": False,
    },
    # --- Literacy (FLN Grades 1-3) ---
    {
        "id": "sat_p_029", "lang_code": "sat", "category": "literacy", "grade": 1,
        "hindi": "यह अक्षर पहचानो", "english_gloss": "Recognize this letter",
        "tribal_native": "ᱱᱚᱣᱟ ᱚᱞ ᱪᱤᱠᱤ ᱩᱨᱩᱢ ᱯᱮ", "tribal_deva": "नोवा ओल चिकि उरुम पे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_030", "lang_code": "sat", "category": "literacy", "grade": 1,
        "hindi": "जोर से पढ़ो", "english_gloss": "Read aloud",
        "tribal_native": "ᱟᱸᱴ ᱛᱮ ᱯᱟᱲᱦᱟᱣ ᱯᱮ", "tribal_deva": "आँट ते पाड़हाव पे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_031", "lang_code": "sat", "category": "literacy", "grade": 1,
        "hindi": "तस्वीर देखो और नाम बताओ", "english_gloss": "Look at the picture and say its name",
        "tribal_native": "ᱪᱤᱛᱟᱹᱨ ᱧᱮᱞ ᱯᱮ ᱟᱨ ᱧᱩᱛᱩᱢ ᱞᱟᱹᱭ ᱯᱮ", "tribal_deva": "चितॅर ञेल पे आर ञुतुम लॅय पे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_032", "lang_code": "sat", "category": "literacy", "grade": 1,
        "hindi": "अक्षर जोड़कर शब्द बनाओ", "english_gloss": "Join letters to form a word",
        "tribal_native": "ᱪᱤᱠᱤ ᱥᱮᱞᱮᱫ ᱠᱟᱛᱮ ᱟᱹᱲᱟᱹ ᱵᱮᱱᱟᱣ ᱯᱮ", "tribal_deva": "चिकि सेलेद काते अॅड़ॅ बेनाव पे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_033", "lang_code": "sat", "category": "literacy", "grade": 2,
        "hindi": "यह वाक्य पढ़ो", "english_gloss": "Read this sentence",
        "tribal_native": "ᱱᱚᱣᱟ ᱟᱹᱭᱟᱹᱛ ᱯᱟᱲᱦᱟᱣ ᱯᱮ", "tribal_deva": "नोवा अॅयॅत पाड़हाव पे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_034", "lang_code": "sat", "category": "literacy", "grade": 2,
        "hindi": "आज हम एक कहानी सुनेंगे", "english_gloss": "Today we will listen to a story",
        "tribal_native": "ᱛᱮᱦᱮᱧ ᱵᱚᱱ ᱢᱤᱫ ᱠᱟᱹᱦᱱᱤ ᱟᱸᱡᱚᱢᱟ", "tribal_deva": "तेहेञ बोन मिद कॅहनी आंजोमा",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_035", "lang_code": "sat", "category": "literacy", "grade": 3,
        "hindi": "कहानी से तुमने क्या सीखा", "english_gloss": "What did you learn from the story?",
        "tribal_native": "ᱠᱟᱹᱦᱱᱤ ᱠᱷᱚᱱ ᱪᱮᱫ ᱯᱮ ᱪᱮᱫ ᱠᱮᱫᱟ?", "tribal_deva": "कॅहनी खोन चेद पे चेद केदा?",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_036", "lang_code": "sat", "category": "literacy", "grade": 1,
        "hindi": "सुंदर अक्षर में लिखो", "english_gloss": "Write in neat handwriting",
        "tribal_native": "ᱱᱟᱯᱟᱭ ᱚᱞ ᱛᱮ ᱚᱞ ᱯᱮ", "tribal_deva": "नापाय ओल ते ओल पे",
        "is_quick_chip": False,
    },
    # --- Numeracy (FLN Grades 1-3) ---
    {
        "id": "sat_p_037", "lang_code": "sat", "category": "numeracy", "grade": 1,
        "hindi": "चलो गिनती करते हैं", "english_gloss": "Let us count together",
        "tribal_native": "ᱫᱮᱞᱟ ᱵᱚᱱ ᱞᱮᱠᱷᱟᱭᱟ", "tribal_deva": "देला बोन लेखायआ",
        "is_quick_chip": True,
    },
    {
        "id": "sat_p_038", "lang_code": "sat", "category": "numeracy", "grade": 1,
        "hindi": "यहाँ कितने आम हैं", "english_gloss": "How many mangoes are here?",
        "tribal_native": "ᱱᱚᱰᱮ ᱛᱤᱱᱟᱹᱜ ᱩᱞ ᱢᱮᱱᱟᱜ-ᱟ?", "tribal_deva": "नोडे तिनॅग उल मेनाग-आ?",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_039", "lang_code": "sat", "category": "numeracy", "grade": 1,
        "hindi": "एक से दस तक गिनो", "english_gloss": "Count from one to ten",
        "tribal_native": "ᱢᱤᱫ ᱠᱷᱚᱱ ᱜᱮᱞ ᱫᱷᱟᱹᱵᱤᱡ ᱞᱮᱠᱷᱟᱭ ᱯᱮ", "tribal_deva": "मिद खोन गेल धॅबिज लेखाय पे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_040", "lang_code": "sat", "category": "numeracy", "grade": 1,
        "hindi": "इन्हें आपस में जोड़ो", "english_gloss": "Add these together",
        "tribal_native": "ᱱᱚᱣᱟ ᱠᱚ ᱥᱮᱞᱮᱫ ᱯᱮ", "tribal_deva": "नोवा को सेलेद पे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_041", "lang_code": "sat", "category": "numeracy", "grade": 1,
        "hindi": "इसमें से घटाओ", "english_gloss": "Subtract from this",
        "tribal_native": "ᱱᱚᱣᱟ ᱠᱷᱚᱱ ᱚᱪᱚᱜ ᱯᱮ", "tribal_deva": "नोवा खोन ओचोग पे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_042", "lang_code": "sat", "category": "numeracy", "grade": 2,
        "hindi": "कौन सी संख्या बड़ी है", "english_gloss": "Which number is bigger?",
        "tribal_native": "ᱚᱠᱟ ᱮᱞ ᱫᱚ ᱢᱟᱨᱟᱝ ᱜᱮᱭᱟ?", "tribal_deva": "ओका एल दो मारांग गेया?",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_043", "lang_code": "sat", "category": "numeracy", "grade": 2,
        "hindi": "कौन सी संख्या छोटी है", "english_gloss": "Which number is smaller?",
        "tribal_native": "ᱚᱠᱟ ᱮᱞ ᱫᱚ ᱦᱩᱰᱤᱧ ᱜᱮᱭᱟ?", "tribal_deva": "ओका एल दो हुडिञ गेया?",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_044", "lang_code": "sat", "category": "numeracy", "grade": 2,
        "hindi": "दहाई और इकाई बताओ", "english_gloss": "Tell the tens and ones place",
        "tribal_native": "ᱜᱮᱞ ᱟᱨ ᱢᱤᱫ ᱴᱷᱟᱶ ᱞᱟᱹᱭ ᱯᱮ", "tribal_deva": "गेल आर मिद ठाँव लॅय पे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_045", "lang_code": "sat", "category": "numeracy", "grade": 3,
        "hindi": "आकृति को पहचानो", "english_gloss": "Identify the shape",
        "tribal_native": "ᱜᱚᱲᱦᱚᱱ ᱩᱨᱩᱢ ᱯᱮ", "tribal_deva": "गोड़होन उरुम पे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_046", "lang_code": "sat", "category": "numeracy", "grade": 1,
        "hindi": "दो और तीन मिलाकर पाँच होते हैं", "english_gloss": "Two plus three makes five",
        "tribal_native": "ᱵᱟᱨ ᱟᱨ ᱯᱮ ᱥᱮᱞᱮᱫ ᱠᱟᱛᱮ ᱢᱚᱬᱮ ᱦᱩᱭᱩᱜ-ᱟ", "tribal_deva": "बार आर पे सेलेद काते मोणे हुयुग-आ",
        "is_quick_chip": False,
    },
    # --- Daily School Routine & Health ---
    {
        "id": "sat_p_047", "lang_code": "sat", "category": "routine", "grade": 0,
        "hindi": "क्या मैं पानी पीने जा सकता हूँ", "english_gloss": "May I go drink water?",
        "tribal_native": "ᱪᱮᱫ ᱤᱧ ᱫᱟᱜ ᱧᱩ ᱪᱟᱞᱟᱣ ᱫᱟᱲᱮᱭᱟᱜ-ᱟ?", "tribal_deva": "चेद इञ दाग ञु चालाव दाड़ेयाग-आ?",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_048", "lang_code": "sat", "category": "routine", "grade": 0,
        "hindi": "खाने से पहले हाथ धो लो", "english_gloss": "Wash your hands before eating",
        "tribal_native": "ᱡᱚᱢ ᱞᱟᱦᱟ ᱨᱮ ᱛᱤ ᱟᱹᱨᱩᱵ ᱯᱮ", "tribal_deva": "जोम लाहा रे ति अॅरुब पे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_049", "lang_code": "sat", "category": "routine", "grade": 0,
        "hindi": "अब घर जाओ", "english_gloss": "Go home now",
        "tribal_native": "ᱱᱤᱛᱚᱜ ᱚᱲᱟᱜ ᱪᱟᱞᱟᱜ ᱯᱮ", "tribal_deva": "नितोग ओड़ाग चालाग पे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_050", "lang_code": "sat", "category": "routine", "grade": 0,
        "hindi": "कल समय पर स्कूल आना", "english_gloss": "Come to school on time tomorrow",
        "tribal_native": "ᱜᱟᱯᱟ ᱚᱠᱛᱚ ᱨᱮ ᱟᱥᱲᱟ ᱦᱤᱡᱩᱜ ᱯᱮ", "tribal_deva": "गापा ओक्तो रे आसड़ा हिजुग पे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_051", "lang_code": "sat", "category": "routine", "grade": 0,
        "hindi": "कल फिर मिलेंगे", "english_gloss": "See you again tomorrow",
        "tribal_native": "ᱜᱟᱯᱟ ᱟᱨᱦᱚᱸ ᱵᱚᱱ ᱧᱟᱯᱟᱢᱟ", "tribal_deva": "गापा आरहों बोन ञापामा",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_052", "lang_code": "sat", "category": "routine", "grade": 0,
        "hindi": "पेंसिल और स्लेट निकालो", "english_gloss": "Take out your pencil and slate",
        "tribal_native": "ᱯᱮᱱᱥᱤᱞ ᱟᱨ ᱥᱞᱮᱴ ᱚᱰᱚᱠ ᱯᱮ", "tribal_deva": "पेन्सिल आर स्लेट ओडोक पे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_053", "lang_code": "sat", "category": "routine", "grade": 0,
        "hindi": "आज का गृहकार्य लिखो", "english_gloss": "Write down today's homework",
        "tribal_native": "ᱛᱮᱦᱮᱧᱟᱜ ᱚᱲᱟᱜ ᱠᱟᱹᱢᱤ ᱚᱞ ᱯᱮ", "tribal_deva": "तेहेञाग ओड़ाग कॅमी ओल पे",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_054", "lang_code": "sat", "category": "routine", "grade": 0,
        "hindi": "मिलकर खेलते हैं", "english_gloss": "Let us play together",
        "tribal_native": "ᱢᱤᱫ ᱥᱟᱶ ᱵᱚᱱ ᱠᱷᱮᱞᱟ", "tribal_deva": "मिद साँव बोन खेला",
        "is_quick_chip": False,
    },
    {
        "id": "sat_p_055", "lang_code": "sat", "category": "routine", "grade": 0,
        "hindi": "मध्याह्न भोजन का समय हो गया", "english_gloss": "It is time for mid-day meal",
        "tribal_native": "ᱛᱤᱠᱤᱱ ᱡᱚᱢ ᱚᱠᱛᱚ ᱦᱩᱭ ᱮᱱᱟ", "tribal_deva": "तिकिन जोम ओक्तो हुय एना",
        "is_quick_chip": False,
    },
]

SANTHALI_GLOSSARY: List[GlossaryEntry] = [
    # Nature & Jharkhand Ecology
    {"id": "sat_g_001", "lang_code": "sat", "domain": "nature", "hindi": "आम", "english": "Mango", "tribal_native": "ᱩᱞ", "tribal_deva": "उल", "pos": "noun"},
    {"id": "sat_g_002", "lang_code": "sat", "domain": "nature", "hindi": "सूरज", "english": "Sun", "tribal_native": "ᱥᱤᱸᱜᱤ", "tribal_deva": "सिंगी", "pos": "noun"},
    {"id": "sat_g_003", "lang_code": "sat", "domain": "nature", "hindi": "चाँद", "english": "Moon", "tribal_native": "ᱪᱟᱸᱫᱚ", "tribal_deva": "चाँदो", "pos": "noun"},
    {"id": "sat_g_004", "lang_code": "sat", "domain": "nature", "hindi": "तारा", "english": "Star", "tribal_native": "ᱤᱯᱤᱞ", "tribal_deva": "इपिल", "pos": "noun"},
    {"id": "sat_g_005", "lang_code": "sat", "domain": "nature", "hindi": "पानी", "english": "Water", "tribal_native": "ᱫᱟᱜ", "tribal_deva": "दाग", "pos": "noun"},
    {"id": "sat_g_006", "lang_code": "sat", "domain": "nature", "hindi": "पेड़", "english": "Tree", "tribal_native": "ᱫᱟᱨᱮ", "tribal_deva": "दारे", "pos": "noun"},
    {"id": "sat_g_007", "lang_code": "sat", "domain": "nature", "hindi": "फूल", "english": "Flower", "tribal_native": "ᱵᱟᱦᱟ", "tribal_deva": "बाहा", "pos": "noun"},
    {"id": "sat_g_008", "lang_code": "sat", "domain": "nature", "hindi": "पलाश", "english": "Palash flower", "tribal_native": "ᱢᱩᱨᱩᱫ ᱵᱟᱦᱟ", "tribal_deva": "मुरुद बाहा", "pos": "noun"},
    {"id": "sat_g_009", "lang_code": "sat", "domain": "nature", "hindi": "पत्ता", "english": "Leaf", "tribal_native": "ᱥᱟᱠᱟᱢ", "tribal_deva": "साकाम", "pos": "noun"},
    {"id": "sat_g_010", "lang_code": "sat", "domain": "nature", "hindi": "नदी", "english": "River", "tribal_native": "ᱜᱟᱰᱟ", "tribal_deva": "गाडा", "pos": "noun"},
    {"id": "sat_g_011", "lang_code": "sat", "domain": "nature", "hindi": "पहाड़", "english": "Mountain", "tribal_native": "ᱵᱩᱨᱩ", "tribal_deva": "बुरु", "pos": "noun"},
    {"id": "sat_g_012", "lang_code": "sat", "domain": "nature", "hindi": "आग", "english": "Fire", "tribal_native": "ᱥᱮᱸᱜᱮᱞ", "tribal_deva": "सेंगेल", "pos": "noun"},
    {"id": "sat_g_013", "lang_code": "sat", "domain": "nature", "hindi": "आकाश", "english": "Sky", "tribal_native": "ᱥᱮᱨᱢᱟ", "tribal_deva": "सेरमा", "pos": "noun"},
    {"id": "sat_g_014", "lang_code": "sat", "domain": "nature", "hindi": "बारिश", "english": "Rain", "tribal_native": "ᱡᱟᱹᱯᱩᱫ", "tribal_deva": "जॅपुद", "pos": "noun"},
    {"id": "sat_g_015", "lang_code": "sat", "domain": "nature", "hindi": "जंगल", "english": "Forest", "tribal_native": "ᱵᱤᱨ", "tribal_deva": "बिर", "pos": "noun"},
    # Animals
    {"id": "sat_g_016", "lang_code": "sat", "domain": "animal", "hindi": "मछली", "english": "Fish", "tribal_native": "ᱦᱟᱠᱩ", "tribal_deva": "हाकु", "pos": "noun"},
    {"id": "sat_g_017", "lang_code": "sat", "domain": "animal", "hindi": "चिड़िया", "english": "Bird", "tribal_native": "ᱪᱮᱬᱮ", "tribal_deva": "चेणे", "pos": "noun"},
    {"id": "sat_g_018", "lang_code": "sat", "domain": "animal", "hindi": "गाय", "english": "Cow", "tribal_native": "ᱜᱟᱹᱭ", "tribal_deva": "गॅय", "pos": "noun"},
    {"id": "sat_g_019", "lang_code": "sat", "domain": "animal", "hindi": "कुत्ता", "english": "Dog", "tribal_native": "ᱥᱮᱛᱟ", "tribal_deva": "सेता", "pos": "noun"},
    {"id": "sat_g_020", "lang_code": "sat", "domain": "animal", "hindi": "बिल्ली", "english": "Cat", "tribal_native": "ᱯᱩᱥᱤ", "tribal_deva": "पुसी", "pos": "noun"},
    {"id": "sat_g_021", "lang_code": "sat", "domain": "animal", "hindi": "बकरी", "english": "Goat", "tribal_native": "ᱢᱮᱨᱚᱢ", "tribal_deva": "मेरोम", "pos": "noun"},
    {"id": "sat_g_022", "lang_code": "sat", "domain": "animal", "hindi": "हाथी", "english": "Elephant", "tribal_native": "ᱦᱟᱹᱛᱤ", "tribal_deva": "हॅति", "pos": "noun"},
    # Classroom & Home
    {"id": "sat_g_023", "lang_code": "sat", "domain": "classroom", "hindi": "घर", "english": "House", "tribal_native": "ᱚᱲᱟᱜ", "tribal_deva": "ओड़ाग", "pos": "noun"},
    {"id": "sat_g_024", "lang_code": "sat", "domain": "classroom", "hindi": "किताब", "english": "Book", "tribal_native": "ᱯᱚᱛᱚᱵ", "tribal_deva": "पोतोब", "pos": "noun"},
    {"id": "sat_g_025", "lang_code": "sat", "domain": "classroom", "hindi": "स्कूल", "english": "School", "tribal_native": "ᱟᱥᱲᱟ", "tribal_deva": "आसड़ा", "pos": "noun"},
    {"id": "sat_g_026", "lang_code": "sat", "domain": "classroom", "hindi": "शिक्षक", "english": "Teacher", "tribal_native": "ᱢᱟᱪᱮᱛ", "tribal_deva": "माचेत", "pos": "noun"},
    {"id": "sat_g_027", "lang_code": "sat", "domain": "classroom", "hindi": "बच्चा", "english": "Child", "tribal_native": "ᱜᱤᱫᱽᱨᱟᱹ", "tribal_deva": "गिदरॅ", "pos": "noun"},
    {"id": "sat_g_028", "lang_code": "sat", "domain": "classroom", "hindi": "अक्षर", "english": "Letter", "tribal_native": "ᱪᱤᱠᱤ", "tribal_deva": "चिकि", "pos": "noun"},
    {"id": "sat_g_029", "lang_code": "sat", "domain": "classroom", "hindi": "शब्द", "english": "Word", "tribal_native": "ᱟᱹᱲᱟᱹ", "tribal_deva": "अॅड़ॅ", "pos": "noun"},
    {"id": "sat_g_030", "lang_code": "sat", "domain": "classroom", "hindi": "कहानी", "english": "Story", "tribal_native": "ᱠᱟᱹᱦᱱᱤ", "tribal_deva": "कॅहनी", "pos": "noun"},
    {"id": "sat_g_031", "lang_code": "sat", "domain": "classroom", "hindi": "तस्वीर", "english": "Picture", "tribal_native": "ᱪᱤᱛᱟᱹᱨ", "tribal_deva": "चितॅर", "pos": "noun"},
    {"id": "sat_g_032", "lang_code": "sat", "domain": "classroom", "hindi": "उत्तर", "english": "Answer", "tribal_native": "ᱛᱮᱞᱟ", "tribal_deva": "तेला", "pos": "noun"},
    # Family & Body
    {"id": "sat_g_033", "lang_code": "sat", "domain": "family", "hindi": "माँ", "english": "Mother", "tribal_native": "ᱟᱭᱳ", "tribal_deva": "आयो", "pos": "noun"},
    {"id": "sat_g_034", "lang_code": "sat", "domain": "family", "hindi": "पिता", "english": "Father", "tribal_native": "ᱵᱟᱵᱟ", "tribal_deva": "बाबा", "pos": "noun"},
    {"id": "sat_g_035", "lang_code": "sat", "domain": "family", "hindi": "दोस्त", "english": "Friend", "tribal_native": "ᱜᱟᱛᱮ", "tribal_deva": "गाते", "pos": "noun"},
    {"id": "sat_g_036", "lang_code": "sat", "domain": "body", "hindi": "हाथ", "english": "Hand", "tribal_native": "ᱛᱤ", "tribal_deva": "ति", "pos": "noun"},
    {"id": "sat_g_037", "lang_code": "sat", "domain": "body", "hindi": "आँख", "english": "Eye", "tribal_native": "ᱢᱮᱫ", "tribal_deva": "मेद", "pos": "noun"},
    {"id": "sat_g_038", "lang_code": "sat", "domain": "body", "hindi": "कान", "english": "Ear", "tribal_native": "ᱞᱩᱛᱩᱨ", "tribal_deva": "लुतुर", "pos": "noun"},
    {"id": "sat_g_039", "lang_code": "sat", "domain": "food", "hindi": "भात", "english": "Cooked rice", "tribal_native": "ᱫᱟᱠᱟ", "tribal_deva": "दाका", "pos": "noun"},
    {"id": "sat_g_040", "lang_code": "sat", "domain": "food", "hindi": "दूध", "english": "Milk", "tribal_native": "ᱛᱚᱣᱟ", "tribal_deva": "तोवा", "pos": "noun"},
    # Colors
    {"id": "sat_g_041", "lang_code": "sat", "domain": "color", "hindi": "लाल", "english": "Red", "tribal_native": "ᱟᱨᱟᱜ", "tribal_deva": "आराग", "pos": "adj"},
    {"id": "sat_g_042", "lang_code": "sat", "domain": "color", "hindi": "हरा", "english": "Green", "tribal_native": "ᱦᱟᱹᱨᱤᱭᱟᱹᱲ", "tribal_deva": "हॅरियॅड़", "pos": "adj"},
    {"id": "sat_g_043", "lang_code": "sat", "domain": "color", "hindi": "पीला", "english": "Yellow", "tribal_native": "ᱥᱟᱥᱟᱝ", "tribal_deva": "सासांग", "pos": "adj"},
    {"id": "sat_g_044", "lang_code": "sat", "domain": "color", "hindi": "सफेद", "english": "White", "tribal_native": "ᱯᱩᱸᱰ", "tribal_deva": "पुंड", "pos": "adj"},
    {"id": "sat_g_045", "lang_code": "sat", "domain": "color", "hindi": "काला", "english": "Black", "tribal_native": "ᱦᱮᱸᱫᱮ", "tribal_deva": "हेंदे", "pos": "adj"},
    # Numeracy & Math
    {"id": "sat_g_046", "lang_code": "sat", "domain": "numeracy", "hindi": "जोड़", "english": "Addition", "tribal_native": "ᱥᱮᱞᱮᱫ", "tribal_deva": "सेलेद", "pos": "noun"},
    {"id": "sat_g_047", "lang_code": "sat", "domain": "numeracy", "hindi": "घटाव", "english": "Subtraction", "tribal_native": "ᱚᱪᱚᱜ", "tribal_deva": "ओचोग", "pos": "noun"},
    {"id": "sat_g_048", "lang_code": "sat", "domain": "numeracy", "hindi": "बराबर", "english": "Equal", "tribal_native": "ᱥᱚᱢᱟᱱ", "tribal_deva": "सोमान", "pos": "adj"},
    {"id": "sat_g_049", "lang_code": "sat", "domain": "numeracy", "hindi": "गिनती", "english": "Counting", "tribal_native": "ᱞᱮᱠᱷᱟ", "tribal_deva": "लेखा", "pos": "noun"},
    {"id": "sat_g_050", "lang_code": "sat", "domain": "numeracy", "hindi": "बड़ा", "english": "Big", "tribal_native": "ᱢᱟᱨᱟᱝ", "tribal_deva": "मारांग", "pos": "adj"},
    {"id": "sat_g_051", "lang_code": "sat", "domain": "numeracy", "hindi": "छोटा", "english": "Small", "tribal_native": "ᱦᱩᱰᱤᱧ", "tribal_deva": "हुडिञ", "pos": "adj"},
    # Action Verbs
    {"id": "sat_g_052", "lang_code": "sat", "domain": "verb", "hindi": "पढ़ो", "english": "Read", "tribal_native": "ᱯᱟᱲᱦᱟᱣ", "tribal_deva": "पाड़हाव", "pos": "verb"},
    {"id": "sat_g_053", "lang_code": "sat", "domain": "verb", "hindi": "लिखो", "english": "Write", "tribal_native": "ᱚᱞ", "tribal_deva": "ओल", "pos": "verb"},
    {"id": "sat_g_054", "lang_code": "sat", "domain": "verb", "hindi": "सुनो", "english": "Listen", "tribal_native": "ᱟᱸᱡᱚᱢ", "tribal_deva": "आंजोम", "pos": "verb"},
    {"id": "sat_g_055", "lang_code": "sat", "domain": "verb", "hindi": "देखो", "english": "Look", "tribal_native": "ᱧᱮᱞ", "tribal_deva": "ञेल", "pos": "verb"},
    {"id": "sat_g_056", "lang_code": "sat", "domain": "verb", "hindi": "बोलो", "english": "Speak", "tribal_native": "ᱨᱚᱲ", "tribal_deva": "रोड़", "pos": "verb"},
    {"id": "sat_g_057", "lang_code": "sat", "domain": "verb", "hindi": "आओ", "english": "Come", "tribal_native": "ᱦᱤᱡᱩᱜ", "tribal_deva": "हिजुग", "pos": "verb"},
    {"id": "sat_g_058", "lang_code": "sat", "domain": "verb", "hindi": "जाओ", "english": "Go", "tribal_native": "ᱪᱟᱞᱟᱜ", "tribal_deva": "चालाग", "pos": "verb"},
    {"id": "sat_g_059", "lang_code": "sat", "domain": "verb", "hindi": "बैठो", "english": "Sit", "tribal_native": "ᱫᱩᱲᱩᱵ", "tribal_deva": "दुड़ुब", "pos": "verb"},
    {"id": "sat_g_060", "lang_code": "sat", "domain": "verb", "hindi": "खाओ", "english": "Eat", "tribal_native": "ᱡᱚᱢ", "tribal_deva": "जोम", "pos": "verb"},
]

SANTHALI_FLASHCARDS: List[FlashcardSeed] = [
    # Literacy Grade 1 — Core Ol Chiki Vowels & Foundational Words
    {
        "id": "sat_fc_001", "lang_code": "sat", "outcome_code": "FLN-L1.1", "grade": 1, "domain": "LITERACY",
        "icon_key": "mango", "hindi": "आम", "english": "Mango",
        "tribal_native": "ᱩᱞ", "tribal_deva": "उल",
        "example_hindi": "यह मीठा आम है।",
        "example_tribal_native": "ᱱᱚᱣᱟ ᱫᱚ ᱦᱮᱲᱮᱢ ᱩᱞ ᱠᱟᱱᱟ᱾",
        "example_tribal_deva": "नोवा दो हेड़ेम उल काना।",
    },
    {
        "id": "sat_fc_002", "lang_code": "sat", "outcome_code": "FLN-L1.1", "grade": 1, "domain": "LITERACY",
        "icon_key": "sun", "hindi": "सूरज", "english": "Sun",
        "tribal_native": "ᱥᱤᱸᱜᱤ", "tribal_deva": "सिंगी",
        "example_hindi": "सुबह सूरज निकलता है।",
        "example_tribal_native": "ᱥᱮᱛᱟᱜ ᱥᱤᱸᱜᱤ ᱨᱟᱠᱟᱵ-ᱟ᱾",
        "example_tribal_deva": "सेताग सिंगी राकाब-आ।",
    },
    {
        "id": "sat_fc_003", "lang_code": "sat", "outcome_code": "FLN-L1.1", "grade": 1, "domain": "LITERACY",
        "icon_key": "water", "hindi": "पानी", "english": "Water",
        "tribal_native": "ᱫᱟᱜ", "tribal_deva": "दाग",
        "example_hindi": "साफ पानी पियो।",
        "example_tribal_native": "ᱥᱟᱯᱷᱟ ᱫᱟᱜ ᱧᱩᱭ ᱢᱮ᱾",
        "example_tribal_deva": "साफा दाग ञुय मे।",
    },
    {
        "id": "sat_fc_004", "lang_code": "sat", "outcome_code": "FLN-L1.1", "grade": 1, "domain": "LITERACY",
        "icon_key": "house", "hindi": "घर", "english": "House",
        "tribal_native": "ᱚᱲᱟᱜ", "tribal_deva": "ओड़ाग",
        "example_hindi": "यह मेरा घर है।",
        "example_tribal_native": "ᱱᱚᱣᱟ ᱫᱚ ᱤᱧᱟᱜ ᱚᱲᱟᱜ ᱠᱟᱱᱟ᱾",
        "example_tribal_deva": "नोवा दो इञाग ओड़ाग काना।",
    },
    {
        "id": "sat_fc_005", "lang_code": "sat", "outcome_code": "FLN-L1.2", "grade": 1, "domain": "LITERACY",
        "icon_key": "fish", "hindi": "मछली", "english": "Fish",
        "tribal_native": "ᱦᱟᱠᱩ", "tribal_deva": "हाकु",
        "example_hindi": "मछली पानी में तैरती है।",
        "example_tribal_native": "ᱦᱟᱠᱩ ᱫᱚ ᱫᱟᱜ ᱨᱮᱭ ᱯᱟᱭᱨᱟᱜ-ᱟ᱾",
        "example_tribal_deva": "हाकु दो दाग रेय पायराग-आ।",
    },
    {
        "id": "sat_fc_006", "lang_code": "sat", "outcome_code": "FLN-L1.2", "grade": 1, "domain": "LITERACY",
        "icon_key": "bird", "hindi": "चिड़िया", "english": "Bird",
        "tribal_native": "ᱪᱮᱬᱮ", "tribal_deva": "चेणे",
        "example_hindi": "चिड़िया आकाश में उड़ती है।",
        "example_tribal_native": "ᱪᱮᱬᱮ ᱫᱚ ᱥᱮᱨᱢᱟ ᱨᱮᱭ ᱩᱰᱟᱹᱜ-ᱟ᱾",
        "example_tribal_deva": "चेणे दो सेरमा रेय उडॅग-आ।",
    },
    {
        "id": "sat_fc_007", "lang_code": "sat", "outcome_code": "FLN-L1.2", "grade": 1, "domain": "LITERACY",
        "icon_key": "tree", "hindi": "पेड़", "english": "Tree",
        "tribal_native": "ᱫᱟᱨᱮ", "tribal_deva": "दारे",
        "example_hindi": "पेड़ हमें छाया देते हैं।",
        "example_tribal_native": "ᱫᱟᱨᱮ ᱫᱚ ᱩᱢᱩᱞ ᱮ ᱮᱢᱟᱵᱚᱱᱟ᱾",
        "example_tribal_deva": "दारे दो उमुल ए एमाबोना।",
    },
    {
        "id": "sat_fc_008", "lang_code": "sat", "outcome_code": "FLN-L1.2", "grade": 1, "domain": "LITERACY",
        "icon_key": "palash", "hindi": "पलाश का फूल", "english": "Palash Flower",
        "tribal_native": "ᱢᱩᱨᱩᱫ ᱵᱟᱦᱟ", "tribal_deva": "मुरुद बाहा",
        "example_hindi": "पलाश का फूल लाल होता है।",
        "example_tribal_native": "ᱢᱩᱨᱩᱫ ᱵᱟᱦᱟ ᱫᱚ ᱟᱨᱟᱜ ᱜᱮᱭᱟ᱾",
        "example_tribal_deva": "मुरुद बाहा दो आराग गेया।",
    },
    # Literacy Grade 2 — Everyday School & Village Reading
    {
        "id": "sat_fc_009", "lang_code": "sat", "outcome_code": "FLN-L2.1", "grade": 2, "domain": "LITERACY",
        "icon_key": "book", "hindi": "किताब", "english": "Book",
        "tribal_native": "ᱯᱚᱛᱚᱵ", "tribal_deva": "पोतोब",
        "example_hindi": "मैं रोज़ किताब पढ़ता हूँ।",
        "example_tribal_native": "ᱤᱧ ᱫᱤᱱᱟᱹᱢ ᱯᱚᱛᱚᱵ ᱤᱧ ᱯᱟᱲᱦᱟᱣᱟ᱾",
        "example_tribal_deva": "इञ दिनॅम पोतोब इञ पाड़हावा।",
    },
    {
        "id": "sat_fc_010", "lang_code": "sat", "outcome_code": "FLN-L2.1", "grade": 2, "domain": "LITERACY",
        "icon_key": "school", "hindi": "विद्यालय", "english": "School",
        "tribal_native": "ᱟᱥᱲᱟ", "tribal_deva": "आसड़ा",
        "example_hindi": "हम सब विद्यालय जाते हैं।",
        "example_tribal_native": "ᱟᱵᱚ ᱡᱚᱛᱚ ᱟᱥᱲᱟ ᱵᱚᱱ ᱪᱟᱞᱟᱜ-ᱟ᱾",
        "example_tribal_deva": "आबो जोतो आसड़ा बोन चालाग-आ।",
    },
    {
        "id": "sat_fc_011", "lang_code": "sat", "outcome_code": "FLN-L2.1", "grade": 2, "domain": "LITERACY",
        "icon_key": "river", "hindi": "नदी", "english": "River",
        "tribal_native": "ᱜᱟᱰᱟ", "tribal_deva": "गाडा",
        "example_hindi": "गाँव के पास नदी बहती है।",
        "example_tribal_native": "ᱟᱹᱛᱩ ᱥᱩᱨ ᱨᱮ ᱜᱟᱰᱟ ᱞᱤᱸᱜᱤᱱ ᱠᱟᱱᱟ᱾",
        "example_tribal_deva": "अॅतु सुर रे गाडा लिंगिन काना।",
    },
    {
        "id": "sat_fc_012", "lang_code": "sat", "outcome_code": "FLN-L2.2", "grade": 2, "domain": "LITERACY",
        "icon_key": "mountain", "hindi": "पहाड़", "english": "Mountain",
        "tribal_native": "ᱵᱩᱨᱩ", "tribal_deva": "बुरु",
        "example_hindi": "झारखंड में सुंदर पहाड़ हैं।",
        "example_tribal_native": "ᱡᱷᱟᱨᱠᱷᱚᱸᱰ ᱨᱮ ᱱᱟᱯᱟᱭ ᱵᱩᱨᱩ ᱢᱮᱱᱟᱜ-ᱟ᱾",
        "example_tribal_deva": "झारखोंड रे नापाय बुरु मेनाग-आ।",
    },
    # Literacy Grade 3 — Comprehension & Nature Sentences
    {
        "id": "sat_fc_013", "lang_code": "sat", "outcome_code": "FLN-L3.1", "grade": 3, "domain": "LITERACY",
        "icon_key": "moon", "hindi": "चाँद", "english": "Moon",
        "tribal_native": "ᱪᱟᱸᱫᱚ", "tribal_deva": "चाँदो",
        "example_hindi": "रात में चाँद और तारे चमकते हैं।",
        "example_tribal_native": "ᱧᱤᱫᱟᱹ ᱪᱟᱸᱫᱚ ᱟᱨ ᱤᱯᱤᱞ ᱠᱚ ᱡᱷᱟᱞᱠᱟᱜ-ᱟ᱾",
        "example_tribal_deva": "ञिदॅ चाँदो आर इपिल को झलकाग-आ।",
    },
    {
        "id": "sat_fc_014", "lang_code": "sat", "outcome_code": "FLN-L3.1", "grade": 3, "domain": "LITERACY",
        "icon_key": "leaf", "hindi": "पत्ता", "english": "Leaf",
        "tribal_native": "ᱥᱟᱠᱟᱢ", "tribal_deva": "साकाम",
        "example_hindi": "साल के पत्ते हरे होते हैं।",
        "example_tribal_native": "ᱥᱟᱨᱡᱚᱢ ᱥᱟᱠᱟᱢ ᱫᱚ ᱦᱟᱹᱨᱤᱭᱟᱹᱲ ᱜᱮᱭᱟ᱾",
        "example_tribal_deva": "सारजोम साकाम दो हॅरियॅड़ गेया।",
    },
    # Numeracy Grades 1-3 Visual Flashcards
    {
        "id": "sat_fc_015", "lang_code": "sat", "outcome_code": "FLN-N1.1", "grade": 1, "domain": "NUMERACY",
        "icon_key": "dots_1", "hindi": "एक (1)", "english": "One (1)",
        "tribal_native": "ᱢᱤᱫ (᱑)", "tribal_deva": "मिद (१)",
        "example_hindi": "आकाश में एक सूरज है।",
        "example_tribal_native": "ᱥᱮᱨᱢᱟ ᱨᱮ ᱢᱤᱫ ᱥᱤᱸᱜᱤ ᱢᱮᱱᱟᱭᱟ᱾",
        "example_tribal_deva": "सेरमा रे मिद सिंगी मेनाया।",
    },
    {
        "id": "sat_fc_016", "lang_code": "sat", "outcome_code": "FLN-N1.1", "grade": 1, "domain": "NUMERACY",
        "icon_key": "dots_2", "hindi": "दो (2)", "english": "Two (2)",
        "tribal_native": "ᱵᱟᱨ (᱒)", "tribal_deva": "बार (२)",
        "example_hindi": "हमारी दो आँखें हैं।",
        "example_tribal_native": "ᱟᱵᱚᱣᱟᱜ ᱵᱟᱨ ᱢᱮᱫ ᱢᱮᱱᱟᱜ-ᱟ᱾",
        "example_tribal_deva": "आबोवाग बार मेद मेनाग-आ।",
    },
    {
        "id": "sat_fc_017", "lang_code": "sat", "outcome_code": "FLN-N1.1", "grade": 1, "domain": "NUMERACY",
        "icon_key": "dots_3", "hindi": "तीन (3)", "english": "Three (3)",
        "tribal_native": "ᱯᱮ (᱓)", "tribal_deva": "पे (३)",
        "example_hindi": "पेड़ पर तीन चिड़िया हैं।",
        "example_tribal_native": "ᱫᱟᱨᱮ ᱨᱮ ᱯᱮ ᱪᱮᱬᱮ ᱢᱮᱱᱟᱜ ᱠᱚᱣᱟ᱾",
        "example_tribal_deva": "दारे रे पे चेणे मेनाग कोवा।",
    },
    {
        "id": "sat_fc_018", "lang_code": "sat", "outcome_code": "FLN-N1.1", "grade": 1, "domain": "NUMERACY",
        "icon_key": "dots_5", "hindi": "पाँच (5)", "english": "Five (5)",
        "tribal_native": "ᱢᱚᱬᱮ (᱕)", "tribal_deva": "मोणे (५)",
        "example_hindi": "एक हाथ में पाँच उँगलियाँ हैं।",
        "example_tribal_native": "ᱢᱤᱫ ᱛᱤ ᱨᱮ ᱢᱚᱬᱮ ᱠᱟᱹᱴᱩᱵ ᱢᱮᱱᱟᱜ-ᱟ᱾",
        "example_tribal_deva": "मिद ति रे मोणे कॅटुब मेनाग-आ।",
    },
    {
        "id": "sat_fc_019", "lang_code": "sat", "outcome_code": "FLN-N1.2", "grade": 1, "domain": "NUMERACY",
        "icon_key": "dots_10", "hindi": "दस (10)", "english": "Ten (10)",
        "tribal_native": "ᱜᱮᱞ (᱑᱐)", "tribal_deva": "गेल (१०)",
        "example_hindi": "दोनों हाथों में दस उँगलियाँ हैं।",
        "example_tribal_native": "ᱵᱟᱱᱟᱨ ᱛᱤ ᱨᱮ ᱜᱮᱞ ᱠᱟᱹᱴᱩᱵ ᱢᱮᱱᱟᱜ-ᱟ᱾",
        "example_tribal_deva": "बानार ति रे गेल कॅटुब मेनाग-आ।",
    },
    {
        "id": "sat_fc_020", "lang_code": "sat", "outcome_code": "FLN-N2.1", "grade": 2, "domain": "NUMERACY",
        "icon_key": "addition", "hindi": "जोड़ (+)", "english": "Addition (+)",
        "tribal_native": "ᱥᱮᱞᱮᱫ (+)", "tribal_deva": "सेलेद (+)",
        "example_hindi": "तीन और चार मिलकर सात होते हैं।",
        "example_tribal_native": "ᱯᱮ ᱟᱨ ᱯᱩᱱ ᱥᱮᱞᱮᱫ ᱠᱟᱛᱮ ᱮᱭᱟᱭ ᱦᱩᱭᱩᱜ-ᱟ᱾",
        "example_tribal_deva": "पे आर पुन सेलेद काते एयाय हुयुग-आ।",
    },
    {
        "id": "sat_fc_021", "lang_code": "sat", "outcome_code": "FLN-N2.2", "grade": 2, "domain": "NUMERACY",
        "icon_key": "subtraction", "hindi": "घटाव (−)", "english": "Subtraction (−)",
        "tribal_native": "ᱚᱪᱚᱜ (−)", "tribal_deva": "ओचोग (−)",
        "example_hindi": "छह में से दो घटाने पर चार बचते हैं।",
        "example_tribal_native": "ᱛᱩᱨᱩᱭ ᱠᱷᱚᱱ ᱵᱟᱨ ᱚᱪᱚᱜ ᱞᱮᱠᱷᱟᱱ ᱯᱩᱱ ᱥᱟᱨᱮᱡ-ᱟ᱾",
        "example_tribal_deva": "तुरुय खोन बार ओचोग लेखान पुन सारेज-आ।",
    },
    {
        "id": "sat_fc_022", "lang_code": "sat", "outcome_code": "FLN-N3.1", "grade": 3, "domain": "NUMERACY",
        "icon_key": "shapes", "hindi": "आकृतियाँ", "english": "Basic Shapes",
        "tribal_native": "ᱜᱚᱲᱦᱚᱱ ᱠᱚ", "tribal_deva": "गोड़होन को",
        "example_hindi": "त्रिभुज की तीन भुजाएँ होती हैं।",
        "example_tribal_native": "ᱯᱮ ᱠᱚᱬ ᱨᱮᱱᱟᱜ ᱯᱮ ᱫᱷᱟᱨᱮ ᱛᱟᱦᱮᱸᱱᱟ᱾",
        "example_tribal_deva": "पे कोण रेनाग पे धारे ताहेंना।",
    },
]
