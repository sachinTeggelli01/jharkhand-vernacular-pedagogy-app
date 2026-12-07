"""
Modular Language Packs for Ho (hoc) and Mundari (unr) — Kherwarian Munda
languages under Government of Jharkhand's PALASH MTB-MLE Programme.

Demonstrates plug-and-play extensibility without modifying app engine code.
"""

from __future__ import annotations

from typing import List

from data.santhali_fln_corpus import FlashcardSeed, GlossaryEntry, PhraseEntry

HO_PHRASES: List[PhraseEntry] = [
    {
        "id": "hoc_p_001", "lang_code": "hoc", "category": "greeting", "grade": 0,
        "hindi": "नमस्ते बच्चों", "english_gloss": "Hello children",
        "tribal_native": "जोहार होन को", "tribal_deva": "जोहार होन को",
        "is_quick_chip": True,
    },
    {
        "id": "hoc_p_002", "lang_code": "hoc", "category": "command", "grade": 0,
        "hindi": "बैठ जाओ", "english_gloss": "Sit down",
        "tribal_native": "दुब पे", "tribal_deva": "दुब पे",
        "is_quick_chip": True,
    },
    {
        "id": "hoc_p_003", "lang_code": "hoc", "category": "command", "grade": 0,
        "hindi": "खड़े हो जाओ", "english_gloss": "Stand up",
        "tribal_native": "तिंगुन पे", "tribal_deva": "तिंगुन पे",
        "is_quick_chip": True,
    },
    {
        "id": "hoc_p_004", "lang_code": "hoc", "category": "command", "grade": 0,
        "hindi": "ध्यान से सुनो", "english_gloss": "Listen carefully",
        "tribal_native": "बुगीन ते आयूम पे", "tribal_deva": "बुगीन ते आयूम पे",
        "is_quick_chip": True,
    },
    {
        "id": "hoc_p_005", "lang_code": "hoc", "category": "command", "grade": 0,
        "hindi": "अपनी किताब खोलो", "english_gloss": "Open your book",
        "tribal_native": "अपेया पुथी नीअ पे", "tribal_deva": "अपेया पुथी नीअ पे",
        "is_quick_chip": True,
    },
    {
        "id": "hoc_p_006", "lang_code": "hoc", "category": "command", "grade": 0,
        "hindi": "कॉपी में लिखो", "english_gloss": "Write in your notebook",
        "tribal_native": "कापी रे ओल पे", "tribal_deva": "कापी रे ओल पे",
        "is_quick_chip": True,
    },
    {
        "id": "hoc_p_007", "lang_code": "hoc", "category": "comprehension", "grade": 0,
        "hindi": "क्या तुम समझ गए", "english_gloss": "Did you understand?",
        "tribal_native": "चिका अपे बुझाव केदा?", "tribal_deva": "चिका अपे बुझाव केदा?",
        "is_quick_chip": True,
    },
    {
        "id": "hoc_p_008", "lang_code": "hoc", "category": "praise", "grade": 0,
        "hindi": "बहुत अच्छा शाबाश", "english_gloss": "Very good! Well done!",
        "tribal_native": "एसु बुगीन!", "tribal_deva": "एसु बुगीन!",
        "is_quick_chip": True,
    },
    {
        "id": "hoc_p_009", "lang_code": "hoc", "category": "numeracy", "grade": 1,
        "hindi": "चलो गिनती करते हैं", "english_gloss": "Let us count",
        "tribal_native": "दोला लेखाया बु", "tribal_deva": "दोला लेखाया बु",
        "is_quick_chip": True,
    },
    {
        "id": "hoc_p_010", "lang_code": "hoc", "category": "greeting", "grade": 1,
        "hindi": "तुम्हारा नाम क्या है", "english_gloss": "What is your name?",
        "tribal_native": "अमा नुतुम चिका?", "tribal_deva": "अमा नुतुम चिका?",
        "is_quick_chip": False,
    },
    {
        "id": "hoc_p_011", "lang_code": "hoc", "category": "command", "grade": 0,
        "hindi": "शांत रहो", "english_gloss": "Stay quiet",
        "tribal_native": "हापा कान पे", "tribal_deva": "हापा कान पे",
        "is_quick_chip": False,
    },
    {
        "id": "hoc_p_012", "lang_code": "hoc", "category": "command", "grade": 0,
        "hindi": "बोर्ड की तरफ देखो", "english_gloss": "Look at the board",
        "tribal_native": "बोर्ड सअ नेल पे", "tribal_deva": "बोर्ड सअ नेल पे",
        "is_quick_chip": False,
    },
]

HO_GLOSSARY: List[GlossaryEntry] = [
    {"id": "hoc_g_001", "lang_code": "hoc", "domain": "nature", "hindi": "आम", "english": "Mango", "tribal_native": "उली", "tribal_deva": "उली", "pos": "noun"},
    {"id": "hoc_g_002", "lang_code": "hoc", "domain": "nature", "hindi": "सूरज", "english": "Sun", "tribal_native": "सिंगी", "tribal_deva": "सिंगी", "pos": "noun"},
    {"id": "hoc_g_003", "lang_code": "hoc", "domain": "nature", "hindi": "पानी", "english": "Water", "tribal_native": "दाअ", "tribal_deva": "दाअ", "pos": "noun"},
    {"id": "hoc_g_004", "lang_code": "hoc", "domain": "nature", "hindi": "पेड़", "english": "Tree", "tribal_native": "दारु", "tribal_deva": "दारु", "pos": "noun"},
    {"id": "hoc_g_005", "lang_code": "hoc", "domain": "nature", "hindi": "फूल", "english": "Flower", "tribal_native": "बा", "tribal_deva": "बा", "pos": "noun"},
    {"id": "hoc_g_006", "lang_code": "hoc", "domain": "classroom", "hindi": "घर", "english": "House", "tribal_native": "ओवा", "tribal_deva": "ओवा", "pos": "noun"},
    {"id": "hoc_g_007", "lang_code": "hoc", "domain": "classroom", "hindi": "किताब", "english": "Book", "tribal_native": "पुथी", "tribal_deva": "पुथी", "pos": "noun"},
    {"id": "hoc_g_008", "lang_code": "hoc", "domain": "animal", "hindi": "मछली", "english": "Fish", "tribal_native": "हाकु", "tribal_deva": "हाकु", "pos": "noun"},
    {"id": "hoc_g_009", "lang_code": "hoc", "domain": "animal", "hindi": "चिड़िया", "english": "Bird", "tribal_native": "ओए", "tribal_deva": "ओए", "pos": "noun"},
    {"id": "hoc_g_010", "lang_code": "hoc", "domain": "family", "hindi": "माँ", "english": "Mother", "tribal_native": "एंगा", "tribal_deva": "एंगा", "pos": "noun"},
    {"id": "hoc_g_011", "lang_code": "hoc", "domain": "family", "hindi": "पिता", "english": "Father", "tribal_native": "आपु", "tribal_deva": "आपु", "pos": "noun"},
    {"id": "hoc_g_012", "lang_code": "hoc", "domain": "numeracy", "hindi": "जोड़", "english": "Addition", "tribal_native": "मिसा", "tribal_deva": "मिसा", "pos": "noun"},
    {"id": "hoc_g_013", "lang_code": "hoc", "domain": "numeracy", "hindi": "घटाव", "english": "Subtraction", "tribal_native": "ओचोग", "tribal_deva": "ओचोग", "pos": "noun"},
]

HO_FLASHCARDS: List[FlashcardSeed] = [
    {
        "id": "hoc_fc_001", "lang_code": "hoc", "outcome_code": "FLN-L1.1", "grade": 1, "domain": "LITERACY",
        "icon_key": "mango", "hindi": "आम", "english": "Mango",
        "tribal_native": "उली", "tribal_deva": "उली",
        "example_hindi": "यह मीठा आम है।",
        "example_tribal_native": "नेना सिबिल उली ताना।", "example_tribal_deva": "नेना सिबिल उली ताना।",
    },
    {
        "id": "hoc_fc_002", "lang_code": "hoc", "outcome_code": "FLN-L1.1", "grade": 1, "domain": "LITERACY",
        "icon_key": "water", "hindi": "पानी", "english": "Water",
        "tribal_native": "दाअ", "tribal_deva": "दाअ",
        "example_hindi": "साफ पानी पियो।",
        "example_tribal_native": "सफा दाअ नु में।", "example_tribal_deva": "सफा दाअ नु में।",
    },
    {
        "id": "hoc_fc_003", "lang_code": "hoc", "outcome_code": "FLN-L1.2", "grade": 1, "domain": "LITERACY",
        "icon_key": "tree", "hindi": "पेड़", "english": "Tree",
        "tribal_native": "दारु", "tribal_deva": "दारु",
        "example_hindi": "पेड़ हमें छाया देते हैं।",
        "example_tribal_native": "दारु उमुल एमबुआ।", "example_tribal_deva": "दारु उमुल एमबुआ।",
    },
    {
        "id": "hoc_fc_004", "lang_code": "hoc", "outcome_code": "FLN-N1.1", "grade": 1, "domain": "NUMERACY",
        "icon_key": "dots_1", "hindi": "एक (1)", "english": "One (1)",
        "tribal_native": "मियाद (१)", "tribal_deva": "मियाद (१)",
        "example_hindi": "आकाश में एक सूरज है।",
        "example_tribal_native": "सिरमा रे मियाद सिंगी मेनाइया।", "example_tribal_deva": "सिरमा रे मियाद सिंगी मेनाइया।",
    },
    {
        "id": "hoc_fc_005", "lang_code": "hoc", "outcome_code": "FLN-N1.1", "grade": 1, "domain": "NUMERACY",
        "icon_key": "dots_5", "hindi": "पाँच (5)", "english": "Five (5)",
        "tribal_native": "मोया (५)", "tribal_deva": "मोया (५)",
        "example_hindi": "एक हाथ में पाँच उँगलियाँ हैं।",
        "example_tribal_native": "मियाद ति रे मोया गंदा मेना।", "example_tribal_deva": "मियाद ति रे मोया गंदा मेना।",
    },
]

MUNDARI_PHRASES: List[PhraseEntry] = [
    {
        "id": "unr_p_001", "lang_code": "unr", "category": "greeting", "grade": 0,
        "hindi": "नमस्ते बच्चों", "english_gloss": "Hello children",
        "tribal_native": "जोहार होन को", "tribal_deva": "जोहार होन को",
        "is_quick_chip": True,
    },
    {
        "id": "unr_p_002", "lang_code": "unr", "category": "command", "grade": 0,
        "hindi": "बैठ जाओ", "english_gloss": "Sit down",
        "tribal_native": "दुब पे", "tribal_deva": "दुब पे",
        "is_quick_chip": True,
    },
    {
        "id": "unr_p_003", "lang_code": "unr", "category": "command", "grade": 0,
        "hindi": "खड़े हो जाओ", "english_gloss": "Stand up",
        "tribal_native": "तिंगुन पे", "tribal_deva": "तिंगुन पे",
        "is_quick_chip": True,
    },
    {
        "id": "unr_p_004", "lang_code": "unr", "category": "command", "grade": 0,
        "hindi": "ध्यान से सुनो", "english_gloss": "Listen carefully",
        "tribal_native": "बुगीन ते आयूम पे", "tribal_deva": "बुगीन ते आयूम पे",
        "is_quick_chip": True,
    },
    {
        "id": "unr_p_005", "lang_code": "unr", "category": "command", "grade": 0,
        "hindi": "अपनी किताब खोलो", "english_gloss": "Open your book",
        "tribal_native": "अपेया पुथी राड़ा पे", "tribal_deva": "अपेया पुथी राड़ा पे",
        "is_quick_chip": True,
    },
    {
        "id": "unr_p_006", "lang_code": "unr", "category": "command", "grade": 0,
        "hindi": "कॉपी में लिखो", "english_gloss": "Write in your notebook",
        "tribal_native": "कापी रे ओल पे", "tribal_deva": "कापी रे ओल पे",
        "is_quick_chip": True,
    },
    {
        "id": "unr_p_007", "lang_code": "unr", "category": "comprehension", "grade": 0,
        "hindi": "क्या तुम समझ गए", "english_gloss": "Did you understand?",
        "tribal_native": "चिका अपे बुझाव केदा?", "tribal_deva": "चिका अपे बुझाव केदा?",
        "is_quick_chip": True,
    },
    {
        "id": "unr_p_008", "lang_code": "unr", "category": "praise", "grade": 0,
        "hindi": "बहुत अच्छा शाबाश", "english_gloss": "Very good! Well done!",
        "tribal_native": "इंसु बुगीन!", "tribal_deva": "इंसु बुगीन!",
        "is_quick_chip": True,
    },
    {
        "id": "unr_p_009", "lang_code": "unr", "category": "numeracy", "grade": 1,
        "hindi": "चलो गिनती करते हैं", "english_gloss": "Let us count",
        "tribal_native": "दोला लेखाया बु", "tribal_deva": "दोला लेखाया बु",
        "is_quick_chip": True,
    },
    {
        "id": "unr_p_010", "lang_code": "unr", "category": "greeting", "grade": 1,
        "hindi": "तुम्हारा नाम क्या है", "english_gloss": "What is your name?",
        "tribal_native": "अमा नुतुम चिकाना?", "tribal_deva": "अमा नुतुम चिकाना?",
        "is_quick_chip": False,
    },
]

MUNDARI_GLOSSARY: List[GlossaryEntry] = [
    {"id": "unr_g_001", "lang_code": "unr", "domain": "nature", "hindi": "आम", "english": "Mango", "tribal_native": "उली", "tribal_deva": "उली", "pos": "noun"},
    {"id": "unr_g_002", "lang_code": "unr", "domain": "nature", "hindi": "सूरज", "english": "Sun", "tribal_native": "सिंगी", "tribal_deva": "सिंगी", "pos": "noun"},
    {"id": "unr_g_003", "lang_code": "unr", "domain": "nature", "hindi": "पानी", "english": "Water", "tribal_native": "दाअ", "tribal_deva": "दाअ", "pos": "noun"},
    {"id": "unr_g_004", "lang_code": "unr", "domain": "nature", "hindi": "पेड़", "english": "Tree", "tribal_native": "दारु", "tribal_deva": "दारु", "pos": "noun"},
    {"id": "unr_g_005", "lang_code": "unr", "domain": "nature", "hindi": "फूल", "english": "Flower", "tribal_native": "बा", "tribal_deva": "बा", "pos": "noun"},
    {"id": "unr_g_006", "lang_code": "unr", "domain": "classroom", "hindi": "घर", "english": "House", "tribal_native": "ओड़ाअ", "tribal_deva": "ओड़ाअ", "pos": "noun"},
    {"id": "unr_g_007", "lang_code": "unr", "domain": "classroom", "hindi": "किताब", "english": "Book", "tribal_native": "पुथी", "tribal_deva": "पुथी", "pos": "noun"},
    {"id": "unr_g_008", "lang_code": "unr", "domain": "animal", "hindi": "मछली", "english": "Fish", "tribal_native": "हाकु", "tribal_deva": "हाकु", "pos": "noun"},
    {"id": "unr_g_009", "lang_code": "unr", "domain": "animal", "hindi": "चिड़िया", "english": "Bird", "tribal_native": "ओरे", "tribal_deva": "ओरे", "pos": "noun"},
    {"id": "unr_g_010", "lang_code": "unr", "domain": "family", "hindi": "माँ", "english": "Mother", "tribal_native": "एंगा", "tribal_deva": "एंगा", "pos": "noun"},
    {"id": "unr_g_011", "lang_code": "unr", "domain": "family", "hindi": "पिता", "english": "Father", "tribal_native": "आपु", "tribal_deva": "आपु", "pos": "noun"},
    {"id": "unr_g_012", "lang_code": "unr", "domain": "numeracy", "hindi": "जोड़", "english": "Addition", "tribal_native": "जमा", "tribal_deva": "जमा", "pos": "noun"},
    {"id": "unr_g_013", "lang_code": "unr", "domain": "numeracy", "hindi": "घटाव", "english": "Subtraction", "tribal_native": "ओचोग", "tribal_deva": "ओचोग", "pos": "noun"},
]

MUNDARI_FLASHCARDS: List[FlashcardSeed] = [
    {
        "id": "unr_fc_001", "lang_code": "unr", "outcome_code": "FLN-L1.1", "grade": 1, "domain": "LITERACY",
        "icon_key": "mango", "hindi": "आम", "english": "Mango",
        "tribal_native": "उली", "tribal_deva": "उली",
        "example_hindi": "यह मीठा आम है।",
        "example_tribal_native": "नेना सिबिल उली ताना।", "example_tribal_deva": "नेना सिबिल उली ताना।",
    },
    {
        "id": "unr_fc_002", "lang_code": "unr", "outcome_code": "FLN-L1.1", "grade": 1, "domain": "LITERACY",
        "icon_key": "house", "hindi": "घर", "english": "House",
        "tribal_native": "ओड़ाअ", "tribal_deva": "ओड़ाअ",
        "example_hindi": "यह मेरा घर है।",
        "example_tribal_native": "नेना अञा ओड़ाअ ताना।", "example_tribal_deva": "नेना अञा ओड़ाअ ताना।",
    },
    {
        "id": "unr_fc_003", "lang_code": "unr", "outcome_code": "FLN-L1.2", "grade": 1, "domain": "LITERACY",
        "icon_key": "bird", "hindi": "चिड़िया", "english": "Bird",
        "tribal_native": "ओरे", "tribal_deva": "ओरे",
        "example_hindi": "चिड़िया आकाश में उड़ती है।",
        "example_tribal_native": "ओरे सिरमा रे अपिर ताना।", "example_tribal_deva": "ओरे सिरमा रे अपिर ताना।",
    },
    {
        "id": "unr_fc_004", "lang_code": "unr", "outcome_code": "FLN-N1.1", "grade": 1, "domain": "NUMERACY",
        "icon_key": "dots_2", "hindi": "दो (2)", "english": "Two (2)",
        "tribal_native": "बारिया (२)", "tribal_deva": "बारिया (२)",
        "example_hindi": "हमारी दो आँखें हैं।",
        "example_tribal_native": "अलेया बारिया मेद मेना।", "example_tribal_deva": "अलेया बारिया मेद मेना।",
    },
    {
        "id": "unr_fc_005", "lang_code": "unr", "outcome_code": "FLN-N1.1", "grade": 1, "domain": "NUMERACY",
        "icon_key": "dots_5", "hindi": "पाँच (5)", "english": "Five (5)",
        "tribal_native": "मोड़ेया (५)", "tribal_deva": "मोड़ेया (५)",
        "example_hindi": "एक हाथ में पाँच उँगलियाँ हैं।",
        "example_tribal_native": "मियाद ति रे मोड़ेया गंदा मेना।", "example_tribal_deva": "मियाद ति रे मोड़ेया गंदा मेना।",
    },
]
