"""
Structured NIPUN Bharat Foundational Literacy & Numeracy (FLN) Outcomes (Grades 1–3)
and Bilingual Teacher Classroom Lesson Scripts for PALASH MTB-MLE.
"""

from __future__ import annotations

from typing import List, TypedDict


class FlnOutcomeSeed(TypedDict):
    code: str
    grade: int
    domain: str               # "LITERACY" | "NUMERACY"
    nipun_lakshya_ref: str
    title_en: str
    title_hi: str
    description_en: str
    description_hi: str
    worksheet_mode: str       # "LETTER_TRACING" | "WORD_MATCHING" | "SENTENCE_BUILD" | "COUNT_1_20" | "COUNT_1_99" | "ADD_SUB_1DIGIT" | "ADD_SUB_2DIGIT" | "SHAPES_PATTERNS"


class LessonScriptSeed(TypedDict):
    id: str
    outcome_code: str
    lang_code: str
    step_order: int
    teacher_prompt_hi: str
    tribal_native: str
    tribal_deva: str
    pedagogy_tip: str


NIPUN_BHARAT_OUTCOMES: List[FlnOutcomeSeed] = [
    # --- LITERACY (Grades 1–3) ---
    {
        "code": "FLN-L1.1", "grade": 1, "domain": "LITERACY",
        "nipun_lakshya_ref": "NIPUN-L1-OR1 / ECL1-4.1",
        "title_en": "Letter & Sound Recognition (Vowels & Familiar Objects)",
        "title_hi": "अक्षर एवं ध्वनि पहचान (स्वर व परिचित वस्तुएँ)",
        "description_en": "Recognizes basic Devanagari & Ol Chiki vowel/consonant sounds linked to familiar rural objects.",
        "description_hi": "परिचित वस्तुओं के चित्रों से जुड़कर मूल ध्वनियों व अक्षरों की पहचान करना।",
        "worksheet_mode": "LETTER_TRACING",
    },
    {
        "code": "FLN-L1.2", "grade": 1, "domain": "LITERACY",
        "nipun_lakshya_ref": "NIPUN-L1-RD1 / ECL1-4.3",
        "title_en": "Two- & Three-Letter Word Formation",
        "title_hi": "दो व तीन अक्षर के सरल शब्द निर्माण",
        "description_en": "Blends phonemes to read and match simple familiar words (mango, fish, bird, tree, water).",
        "description_hi": "अक्षरों को जोड़कर सरल परिचित शब्द पढ़ना व चित्र से मिलान करना।",
        "worksheet_mode": "WORD_MATCHING",
    },
    {
        "code": "FLN-L2.1", "grade": 2, "domain": "LITERACY",
        "nipun_lakshya_ref": "NIPUN-L2-RD1 / ECL2-5.1",
        "title_en": "Reading Short Sentences with Fluency (45+ WPM)",
        "title_hi": "सरल वाक्यों का धाराप्रवाह पठन",
        "description_en": "Reads 4–5 word age-appropriate bilingual sentences about school, family, and village nature.",
        "description_hi": "विद्यालय, परिवार व गाँव के परिवेश पर आधारित सरल वाक्य पढ़ना और समझना।",
        "worksheet_mode": "SENTENCE_BUILD",
    },
    {
        "code": "FLN-L2.2", "grade": 2, "domain": "LITERACY",
        "nipun_lakshya_ref": "NIPUN-L2-WR1 / ECL2-5.4",
        "title_en": "Guided Picture-to-Sentence Writing",
        "title_hi": "चित्र देखकर सरल वाक्य लेखन",
        "description_en": "Completes short fill-in-the-blank bilingual sentences using visual prompts and village vocabulary.",
        "description_hi": "चित्र देखकर रिक्त स्थान भरना और सरल द्विभाषी वाक्य लिखना।",
        "worksheet_mode": "WORD_MATCHING",
    },
    {
        "code": "FLN-L3.1", "grade": 3, "domain": "LITERACY",
        "nipun_lakshya_ref": "NIPUN-L3-RC1 / ECL3-6.2",
        "title_en": "Reading Comprehension & Oral Retelling (60+ WPM)",
        "title_hi": "अनुच्छेद पठन, बोध एवं मौखिक अभिव्यक्ति",
        "description_en": "Reads short bilingual nature passages and answers factual comprehension questions in mother tongue & Hindi.",
        "description_hi": "छोटे अनुच्छेद पढ़कर मुख्य भाव समझना और सरल प्रश्नों के उत्तर देना।",
        "worksheet_mode": "SENTENCE_BUILD",
    },
    # --- NUMERACY (Grades 1–3) ---
    {
        "code": "FLN-N1.1", "grade": 1, "domain": "NUMERACY",
        "nipun_lakshya_ref": "NIPUN-N1-NS1 / ECN1-4.1",
        "title_en": "Counting Objects & Number Names (1–20)",
        "title_hi": "वस्तुओं की गिनती एवं संख्या नाम (1–20)",
        "description_en": "Counts concrete objects 1–20 and maps numerals to Hindi and mother-tongue number words.",
        "description_hi": "1 से 20 तक वस्तुओं की गिनती करना और हिंदी व मातृभाषा में संख्या पहचानना।",
        "worksheet_mode": "COUNT_1_20",
    },
    {
        "code": "FLN-N1.2", "grade": 1, "domain": "NUMERACY",
        "nipun_lakshya_ref": "NIPUN-N1-OP1 / ECN1-4.3",
        "title_en": "Single-Digit Addition & Subtraction (up to 10)",
        "title_hi": "एक अंकीय जोड़ व घटाव (10 तक)",
        "description_en": "Performs visual picture-supported addition and subtraction within 10 using concrete dots/fruits.",
        "description_hi": "चित्रों व बिंदुओं की सहायता से 10 तक जोड़ और घटाव हल करना।",
        "worksheet_mode": "ADD_SUB_1DIGIT",
    },
    {
        "code": "FLN-N2.1", "grade": 2, "domain": "NUMERACY",
        "nipun_lakshya_ref": "NIPUN-N2-NS1 / ECN2-5.1",
        "title_en": "Numbers 1–99 & Place Value (Tens & Ones)",
        "title_hi": "संख्याएँ 1–99 एवं स्थानीय मान (दहाई–इकाई)",
        "description_en": "Reads, writes, and compares numbers up to 99 in Hindi & Santhali decimal tens-ones composition.",
        "description_hi": "99 तक संख्याओं की पहचान, तुलना और दहाई-इकाई की समझ।",
        "worksheet_mode": "COUNT_1_99",
    },
    {
        "code": "FLN-N2.2", "grade": 2, "domain": "NUMERACY",
        "nipun_lakshya_ref": "NIPUN-N2-OP1 / ECN2-5.2",
        "title_en": "Two-Digit Addition & Subtraction (up to 99)",
        "title_hi": "दो अंकीय जोड़ व घटाव (99 तक)",
        "description_en": "Solves everyday bazaar/village two-digit addition and subtraction problems without regrouping.",
        "description_hi": "दैनिक जीवन पर आधारित 99 तक के सरल जोड़ और घटाव के प्रश्न हल करना।",
        "worksheet_mode": "ADD_SUB_2DIGIT",
    },
    {
        "code": "FLN-N3.1", "grade": 3, "domain": "NUMERACY",
        "nipun_lakshya_ref": "NIPUN-N3-GM1 / ECN3-6.4",
        "title_en": "2D Shapes, Number Patterns & Word Problems",
        "title_hi": "आकृतियाँ, संख्या पैटर्न एवं इबारती प्रश्न",
        "description_en": "Identifies circles, triangles, squares, completes skip-counting patterns, and solves bilingual word problems.",
        "description_hi": "बुनियादी आकृतियों की पहचान, संख्या पैटर्न पूरा करना और इबारती प्रश्न हल करना।",
        "worksheet_mode": "SHAPES_PATTERNS",
    },
]

LESSON_SCRIPTS: List[LessonScriptSeed] = [
    # FLN-L1.1 Santhali
    {
        "id": "ls_sat_l11_1", "outcome_code": "FLN-L1.1", "lang_code": "sat", "step_order": 1,
        "teacher_prompt_hi": "बच्चों, आज हम परिचित वस्तुओं के पहले अक्षर और उनकी ध्वनि सीखेंगे।",
        "tribal_native": "ᱜᱤᱫᱽᱨᱟᱹ ᱠᱚ, ᱛᱮᱦᱮᱧ ᱵᱚᱱ ᱩᱨᱩᱢ ᱡᱤᱱᱤᱥ ᱨᱮᱱᱟᱜ ᱯᱩᱭᱞᱩ ᱪᱤᱠᱤ ᱵᱚᱱ ᱪᱮᱫᱟ᱾",
        "tribal_deva": "गिदरॅ को, तेहेञ बोन उरुम जिनिस रेनाग पुयलु चिकि बोन चेदा।",
        "pedagogy_tip": "Hold up the Mango / Sun flashcard first so children anchor sounds to familiar village imagery.",
    },
    {
        "id": "ls_sat_l11_2", "outcome_code": "FLN-L1.1", "lang_code": "sat", "step_order": 2,
        "teacher_prompt_hi": "तस्वीर देखो — यह आम है। संताली में इसे 'उल' कहते हैं। मेरे बाद बोलो: उल!",
        "tribal_native": "ᱪᱤᱛᱟᱹᱨ ᱧᱮᱞ ᱯᱮ — ᱱᱚᱣᱟ ᱫᱚ ᱩᱞ ᱠᱟᱱᱟ᱾ ᱤᱧ ᱛᱟᱭᱚᱢ ᱨᱚᱲ ᱯᱮ: ᱩᱞ!",
        "tribal_deva": "चितॅर ञेल पे — नोवा दो उल काना। इञ तायोम रोड़ पे: उल!",
        "pedagogy_tip": "Ask 3 students to point at the first vowel glyph 'ᱩ' and repeat aloud together.",
    },
    {
        "id": "ls_sat_l11_3", "outcome_code": "FLN-L1.1", "lang_code": "sat", "step_order": 3,
        "teacher_prompt_hi": "बहुत अच्छा! अब अपनी स्लेट या कॉपी में इस अक्षर पर उँगली चलाओ।",
        "tribal_native": "ᱟᱹᱰᱤ ᱱᱟᱯᱟᱭ! ᱱᱤᱛᱚᱜ ᱠᱟᱯᱤ ᱨᱮ ᱱᱚᱣᱟ ᱪᱤᱠᱤ ᱚᱞ ᱯᱮ᱾",
        "tribal_deva": "अॅडी नापाय! नितोग कापी रे नोवा चिकि ओल पे।",
        "pedagogy_tip": "Follow up with the FLN-L1.1 printable tracing worksheet generated offline.",
    },
    # FLN-L1.2 Santhali
    {
        "id": "ls_sat_l12_1", "outcome_code": "FLN-L1.2", "lang_code": "sat", "step_order": 1,
        "teacher_prompt_hi": "अब हम अक्षरों को जोड़कर शब्द बनाना सीखेंगे: द-ा-ग = दाग (पानी)।",
        "tribal_native": "ᱱᱤᱛᱚᱜ ᱵᱚᱱ ᱪᱤᱠᱤ ᱥᱮᱞᱮᱫ ᱠᱟᱛᱮ ᱟᱹᱲᱟᱹ ᱵᱮᱱᱟᱣ ᱵᱚᱱ ᱪᱮᱫᱟ: ᱫ + ᱟ + ᱜ = ᱫᱟᱜ᱾",
        "tribal_deva": "नितोग बोन चिकि सेलेद काते अॅड़ॅ बेनाव बोन चेदा: द + आ + ग = दाग।",
        "pedagogy_tip": "Clap once for each phoneme as students blend letters into words.",
    },
    {
        "id": "ls_sat_l12_2", "outcome_code": "FLN-L1.2", "lang_code": "sat", "step_order": 2,
        "teacher_prompt_hi": "तस्वीर देखो और बताओ: मछली को संताली में क्या कहते हैं? — हाकु!",
        "tribal_native": "ᱪᱤᱛᱟᱹᱨ ᱧᱮᱞ ᱯᱮ ᱟᱨ ᱞᱟᱹᱭ ᱯᱮ: ᱢᱟᱪᱷᱞᱤ ᱫᱚ ᱥᱟᱱᱛᱟᱲᱤ ᱛᱮ ᱪᱮᱫ ᱠᱚ ᱢᱮᱛᱟᱜ-ᱟ? — ᱦᱟᱠᱩ!",
        "tribal_deva": "चितॅर ञेल पे आर लॅय पे: मछली दो संताली ते चेद को मेताग-आ? — हाकु!",
        "pedagogy_tip": "Use the Flashcard flip gesture to reveal the Hindi bridge word after students answer in Santhali.",
    },
    # FLN-L2.1 Santhali
    {
        "id": "ls_sat_l21_1", "outcome_code": "FLN-L2.1", "lang_code": "sat", "step_order": 1,
        "teacher_prompt_hi": "बच्चों, किताब खोलो। आज हम छोटे-छोटे वाक्य पढ़ेंगे।",
        "tribal_native": "ᱜᱤᱫᱽᱨᱟᱹ ᱠᱚ, ᱯᱚᱛᱚᱵ ᱡᱷᱤᱡᱽ ᱯᱮ᱾ ᱛᱮᱦᱮᱧ ᱵᱚᱱ ᱦᱩᱰᱤᱧ ᱟᱹᱭᱟᱹᱛ ᱵᱚᱱ ᱯᱟᱲᱦᱟᱣᱟ᱾",
        "tribal_deva": "गिदरॅ को, पोतोब झिज पे। तेहेञ बोन हुडिञ अॅयॅत बोन पाड़हावा।",
        "pedagogy_tip": "Model fluent reading first in mother tongue, then bridge to the Hindi sentence.",
    },
    {
        "id": "ls_sat_l21_2", "outcome_code": "FLN-L2.1", "lang_code": "sat", "step_order": 2,
        "teacher_prompt_hi": "मेरे बाद पढ़ो: हम सब विद्यालय जाते हैं।",
        "tribal_native": "ᱤᱧ ᱛᱟᱭᱚᱢ ᱯᱟᱲᱦᱟᱣ ᱯᱮ: ᱟᱵᱚ ᱡᱚᱛᱚ ᱟᱥᱲᱟ ᱵᱚᱱ ᱪᱟᱞᱟᱜ-ᱟ᱾",
        "tribal_deva": "इञ तायोम पाड़हाव पे: आबो जोतो आसड़ा बोन चालाग-आ।",
        "pedagogy_tip": "Have pairs of students read the sentence to each other.",
    },
    # FLN-L3.1 Santhali
    {
        "id": "ls_sat_l31_1", "outcome_code": "FLN-L3.1", "lang_code": "sat", "step_order": 1,
        "teacher_prompt_hi": "ध्यान से सुनो: हमारे गाँव के पास नदी बहती है और पहाड़ पर हरे पेड़ हैं।",
        "tribal_native": "ᱱᱟᱯᱟᱭ ᱛᱮ ᱟᱸᱡᱚᱢ ᱯᱮ: ᱟᱵᱚ ᱟᱹᱛᱩ ᱥᱩᱨ ᱨᱮ ᱜᱟᱰᱟ ᱞᱤᱸᱜᱤᱱ ᱠᱟᱱᱟ ᱟᱨ ᱵᱩᱨᱩ ᱨᱮ ᱦᱟᱹᱨᱤᱭᱟᱹᱲ ᱫᱟᱨᱮ ᱢᱮᱱᱟᱜ-ᱟ᱾",
        "tribal_deva": "नापाय ते आंजोम पे: आबो अॅतु सुर रे गाडा लिंगिन काना आर बुरु रे हॅरियॅड़ दारे मेनाग-आ।",
        "pedagogy_tip": "Ask students to retell the sentence in their own words before translating to Hindi.",
    },
    # FLN-N1.1 Santhali
    {
        "id": "ls_sat_n11_1", "outcome_code": "FLN-N1.1", "lang_code": "sat", "step_order": 1,
        "teacher_prompt_hi": "चलो उँगलियों पर एक से दस तक गिनती करते हैं!",
        "tribal_native": "ᱫᱮᱞᱟ ᱠᱟᱹᱴᱩᱵ ᱨᱮ ᱢᱤᱫ ᱠᱷᱚᱱ ᱜᱮᱞ ᱫᱷᱟᱹᱵᱤᱡ ᱵᱚᱱ ᱞᱮᱠᱷᱟᱭᱟ!",
        "tribal_deva": "देला कॅटुब रे मिद खोन गेल धॅबिज बोन लेखायआ!",
        "pedagogy_tip": "Count aloud with fingers raised: 1 मिद, 2 बार, 3 पे, 4 पुन, 5 मोणे.",
    },
    {
        "id": "ls_sat_n11_2", "outcome_code": "FLN-N1.1", "lang_code": "sat", "step_order": 2,
        "teacher_prompt_hi": "एक, दो, तीन, चार, पाँच — मिद, बार, पे, पुन, मोणे!",
        "tribal_native": "ᱢᱤᱫ, ᱵᱟᱨ, ᱯᱮ, ᱯᱩᱱ, ᱢᱚᱬᱮ!",
        "tribal_deva": "मिद, बार, पे, पुन, मोणे!",
        "pedagogy_tip": "Use local pebbles or tamarind seeds on desks to practice one-to-one correspondence.",
    },
    # FLN-N1.2 Santhali
    {
        "id": "ls_sat_n12_1", "outcome_code": "FLN-N1.2", "lang_code": "sat", "step_order": 1,
        "teacher_prompt_hi": "अगर तुम्हारे पास दो आम हैं और माँ ने तीन आम और दिए, तो कुल कितने आम हुए?",
        "tribal_native": "ᱡᱩᱫᱤ ᱟᱢ ᱴᱷᱮᱱ ᱵᱟᱨ ᱩᱞ ᱢᱮᱱᱟᱜ-ᱟ ᱟᱨ ᱟᱭᱳ ᱯᱮ ᱩᱞ ᱮ ᱮᱢᱟᱫ ᱢᱮᱭᱟ, ᱛᱚᱵᱮ ᱛᱤᱱᱟᱹᱜ ᱩᱞ ᱦᱩᱭ ᱮᱱᱟ?",
        "tribal_deva": "जुदि आम ठेन बार उल मेनाग-आ आर आयो पे उल ए एमाद मेया, तोबे तिनॅग उल हुय एना?",
        "pedagogy_tip": "Concrete story problems in mother tongue dramatically lower math anxiety in Grade 1.",
    },
    {
        "id": "ls_sat_n12_2", "outcome_code": "FLN-N1.2", "lang_code": "sat", "step_order": 2,
        "teacher_prompt_hi": "दो और तीन जोड़ने पर पाँच होते हैं!",
        "tribal_native": "ᱵᱟᱨ ᱟᱨ ᱯᱮ ᱥᱮᱞᱮᱫ ᱠᱟᱛᱮ ᱢᱚᱬᱮ ᱦᱩᱭᱩᱜ-ᱟ!",
        "tribal_deva": "बार आर पे सेलेद काते मोणे हुयुग-आ!",
        "pedagogy_tip": "Write 2 + 3 = 5 (᱒ + ᱓ = ᱕) on the blackboard simultaneously.",
    },
    # FLN-N2.1 Santhali
    {
        "id": "ls_sat_n21_1", "outcome_code": "FLN-N2.1", "lang_code": "sat", "step_order": 1,
        "teacher_prompt_hi": "आज हम दहाई और इकाई सीखेंगे। दो दहाई और पाँच इकाई बराबर पच्चीस।",
        "tribal_native": "ᱛᱮᱦᱮᱧ ᱵᱚᱱ ᱜᱮᱞ ᱟᱨ ᱢᱤᱫ ᱴᱷᱟᱶ ᱵᱚᱱ ᱪᱮᱫᱟ᱾ ᱵᱟᱨ ᱜᱮᱞ ᱟᱨ ᱢᱚᱬᱮ ᱥᱚᱢᱟᱱ ᱵᱟᱨ ᱜᱮᱞ ᱢᱚᱬᱮ (᱒᱕)᱾",
        "tribal_deva": "तेहेञ बोन गेल आर मिद ठाँव बोन चेदा। बार गेल आर मोणे सोमान बार गेल मोणे (२५)।",
        "pedagogy_tip": "Santhali number names (bar gel mone = 2 tens 5) are transparent for place value — leverage this!",
    },
    # FLN-N2.2 Santhali
    {
        "id": "ls_sat_n22_1", "outcome_code": "FLN-N2.2", "lang_code": "sat", "step_order": 1,
        "teacher_prompt_hi": "बाज़ार में चौबीस आम और बारह आम मिलाकर छत्तीस आम होते हैं।",
        "tribal_native": "ᱦᱟᱴ ᱨᱮ ᱵᱟᱨ ᱜᱮᱞ ᱯᱩᱱ ᱩᱞ ᱟᱨ ᱜᱮᱞ ᱵᱟᱨ ᱩᱞ ᱥᱮᱞᱮᱫ ᱠᱟᱛᱮ ᱯᱮ ᱜᱮᱞ ᱛᱩᱨᱩᱭ (᱓᱖) ᱩᱞ ᱦᱩᱭᱩᱜ-ᱟ᱾",
        "tribal_deva": "हाट रे बार गेल पुन उल आर गेल बार उल सेलेद काते पे गेल तुरुय (३६) उल हुयुग-आ।",
        "pedagogy_tip": "Add ones first (4+2=6), then tens (2+1=3).",
    },
    # FLN-N3.1 Santhali
    {
        "id": "ls_sat_n31_1", "outcome_code": "FLN-N3.1", "lang_code": "sat", "step_order": 1,
        "teacher_prompt_hi": "देखो बच्चों — सूरज गोल (वृत्त) है और किताब आयत की तरह होती है।",
        "tribal_native": "ᱧᱮᱞ ᱯᱮ ᱜᱤᱫᱽᱨᱟᱹ ᱠᱚ — ᱥᱤᱸᱜᱤ ᱫᱚ ᱜᱩᱞᱟᱹᱱᱰ ᱜᱮᱭᱟ ᱟᱨ ᱯᱚᱛᱚᱵ ᱫᱚ ᱯᱩᱱ ᱠᱚᱬ ᱞᱮᱠᱟ ᱛᱟᱦᱮᱸᱱᱟ᱾",
        "tribal_deva": "ञेल पे गिदरॅ को — सिंगी दो गुलॅंड गेया आर पोतोब दो पुन कोण लेका ताहेंना।",
        "pedagogy_tip": "Let students find circles, triangles, and rectangles inside the classroom.",
    },
    # Ho & Mundari sample lesson scripts (Modular Language Pack demonstration)
    {
        "id": "ls_hoc_l11_1", "outcome_code": "FLN-L1.1", "lang_code": "hoc", "step_order": 1,
        "teacher_prompt_hi": "बच्चों, तस्वीर देखो — यह आम है। हो भाषा में इसे 'उली' कहते हैं।",
        "tribal_native": "होन को, चित्र नेल पे — नेना उली ताना। हो काजी ते उली को मेता।",
        "tribal_deva": "होन को, चित्र नेल पे — नेना उली ताना। हो काजी ते उली को मेता।",
        "pedagogy_tip": "Connect Ho oral vocabulary ('uli', 'da', 'daru') to Devanagari print awareness.",
    },
    {
        "id": "ls_hoc_n11_1", "outcome_code": "FLN-N1.1", "lang_code": "hoc", "step_order": 1,
        "teacher_prompt_hi": "चलो हो भाषा में एक से पाँच तक गिनते हैं: मियाद, बारिया, आपिया, उपुनिया, मोया!",
        "tribal_native": "दोला हो काजी ते लेखाया बु: मियाद, बारिया, आपिया, उपुनिया, मोया!",
        "tribal_deva": "दोला हो काजी ते लेखाया बु: मियाद, बारिया, आपिया, उपुनिया, मोया!",
        "pedagogy_tip": "Use fingers or stones to pair each Ho number word with its written numeral.",
    },
    {
        "id": "ls_unr_l11_1", "outcome_code": "FLN-L1.1", "lang_code": "unr", "step_order": 1,
        "teacher_prompt_hi": "बच्चों, तस्वीर देखो — यह घर है। मुंडारी में इसे 'ओड़ाअ' कहते हैं।",
        "tribal_native": "होन को, चित्र नेल पे — नेना ओड़ाअ ताना। मुंडारी ते ओड़ाअ को मेता।",
        "tribal_deva": "होन को, चित्र नेल पे — नेना ओड़ाअ ताना। मुंडारी ते ओड़ाअ को मेता।",
        "pedagogy_tip": "Encourage children to share words for objects inside their home in Mundari first.",
    },
    {
        "id": "ls_unr_n11_1", "outcome_code": "FLN-N1.1", "lang_code": "unr", "step_order": 1,
        "teacher_prompt_hi": "चलो मुंडारी में एक से पाँच तक गिनते हैं: मियाद, बारिया, आपिया, उपुनिया, मोड़ेया!",
        "tribal_native": "दोला मुंडारी ते लेखाया बु: मियाद, बारिया, आपिया, उपुनिया, मोड़ेया!",
        "tribal_deva": "दोला मुंडारी ते लेखाया बु: मियाद, बारिया, आपिया, उपुनिया, मोड़ेया!",
        "pedagogy_tip": "Reinforce counting with rhythmic clapping in Mundari and Hindi.",
    },
]
