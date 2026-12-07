"""
Compiles the 100% offline SQLite + FTS5 database (`palash_fln.db`) and
deterministic JSON pack (`curriculum_seed.json`) directly into
`android-app/app/src/main/assets/`.

Zero third-party dependencies required (Python 3.10+ stdlib sqlite3).
"""

from __future__ import annotations

import hashlib
import json
import sqlite3
import sys
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parent
REPO_ROOT = ROOT.parent
sys.path.insert(0, str(ROOT))

from data.ho_mundari_packs import (
    HO_FLASHCARDS,
    HO_GLOSSARY,
    HO_PHRASES,
    MUNDARI_FLASHCARDS,
    MUNDARI_GLOSSARY,
    MUNDARI_PHRASES,
)
from data.nipun_bharat_outcomes import LESSON_SCRIPTS, NIPUN_BHARAT_OUTCOMES
from data.santhali_fln_corpus import (
    SANTHALI_FLASHCARDS,
    SANTHALI_GLOSSARY,
    SANTHALI_PHRASES,
)
from transliterator import (
    compose_number,
    normalize_for_fts,
    ol_chiki_to_ipa,
)

ASSETS_DB_PATH = REPO_ROOT / "android-app" / "app" / "src" / "main" / "assets" / "db" / "palash_fln.db"
ASSETS_JSON_PATH = REPO_ROOT / "android-app" / "app" / "src" / "main" / "assets" / "packs" / "curriculum_seed.json"


SCHEMA_SQL = """
PRAGMA journal_mode = DELETE;
PRAGMA synchronous = FULL;
PRAGMA user_version = 1;

CREATE TABLE IF NOT EXISTS phrases (
    id TEXT NOT NULL PRIMARY KEY,
    lang_code TEXT NOT NULL,
    category TEXT NOT NULL,
    grade INTEGER NOT NULL,
    hindi TEXT NOT NULL,
    hindi_norm TEXT NOT NULL,
    english_gloss TEXT NOT NULL,
    tribal_native TEXT NOT NULL,
    tribal_deva TEXT NOT NULL,
    tribal_norm TEXT NOT NULL,
    ipa TEXT NOT NULL,
    is_quick_chip INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS index_phrases_lang_code ON phrases(lang_code);
CREATE INDEX IF NOT EXISTS index_phrases_lang_code_category ON phrases(lang_code, category);

CREATE TABLE IF NOT EXISTS glossary_terms (
    id TEXT NOT NULL PRIMARY KEY,
    lang_code TEXT NOT NULL,
    domain TEXT NOT NULL,
    hindi TEXT NOT NULL,
    hindi_norm TEXT NOT NULL,
    english TEXT NOT NULL,
    tribal_native TEXT NOT NULL,
    tribal_deva TEXT NOT NULL,
    tribal_norm TEXT NOT NULL,
    ipa TEXT NOT NULL,
    pos TEXT NOT NULL
);
CREATE INDEX IF NOT EXISTS index_glossary_terms_lang_code_hindi_norm ON glossary_terms(lang_code, hindi_norm);

CREATE TABLE IF NOT EXISTS fln_outcomes (
    code TEXT NOT NULL PRIMARY KEY,
    grade INTEGER NOT NULL,
    domain TEXT NOT NULL,
    nipun_lakshya_ref TEXT NOT NULL,
    title_en TEXT NOT NULL,
    title_hi TEXT NOT NULL,
    description_en TEXT NOT NULL,
    description_hi TEXT NOT NULL,
    worksheet_mode TEXT NOT NULL
);
CREATE INDEX IF NOT EXISTS index_fln_outcomes_grade_domain ON fln_outcomes(grade, domain);

CREATE TABLE IF NOT EXISTS flashcards (
    id TEXT NOT NULL PRIMARY KEY,
    lang_code TEXT NOT NULL,
    outcome_code TEXT NOT NULL,
    grade INTEGER NOT NULL,
    domain TEXT NOT NULL,
    icon_key TEXT NOT NULL,
    hindi TEXT NOT NULL,
    english TEXT NOT NULL,
    tribal_native TEXT NOT NULL,
    tribal_deva TEXT NOT NULL,
    ipa TEXT NOT NULL,
    example_hindi TEXT NOT NULL,
    example_tribal_native TEXT NOT NULL,
    example_tribal_deva TEXT NOT NULL,
    mastered INTEGER NOT NULL,
    practice_count INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS index_flashcards_lang_code_outcome_code ON flashcards(lang_code, outcome_code);
CREATE INDEX IF NOT EXISTS index_flashcards_lang_code_grade ON flashcards(lang_code, grade);

CREATE TABLE IF NOT EXISTS lesson_scripts (
    id TEXT NOT NULL PRIMARY KEY,
    outcome_code TEXT NOT NULL,
    lang_code TEXT NOT NULL,
    step_order INTEGER NOT NULL,
    teacher_prompt_hi TEXT NOT NULL,
    tribal_native TEXT NOT NULL,
    tribal_deva TEXT NOT NULL,
    ipa TEXT NOT NULL,
    pedagogy_tip TEXT NOT NULL
);
CREATE INDEX IF NOT EXISTS index_lesson_scripts_outcome_code_lang_code ON lesson_scripts(outcome_code, lang_code);

CREATE TABLE IF NOT EXISTS generated_worksheets (
    id TEXT NOT NULL PRIMARY KEY,
    outcome_code TEXT NOT NULL,
    lang_code TEXT NOT NULL,
    grade INTEGER NOT NULL,
    script_mode TEXT NOT NULL,
    title TEXT NOT NULL,
    pdf_path TEXT NOT NULL,
    exercise_count INTEGER NOT NULL,
    created_at_ms INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS latency_logs (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    timestamp_ms INTEGER NOT NULL,
    lang_code TEXT NOT NULL,
    direction TEXT NOT NULL,
    tier TEXT NOT NULL,
    asr_ms INTEGER NOT NULL,
    nmt_ms INTEGER NOT NULL,
    tts_ms INTEGER NOT NULL,
    total_ms INTEGER NOT NULL,
    ram_pss_mb INTEGER NOT NULL,
    source_preview TEXT NOT NULL,
    met_sla INTEGER NOT NULL
);

-- SQLite FTS5 Virtual Tables for <50ms Tier 1 Deterministic Fast-Path
CREATE VIRTUAL TABLE IF NOT EXISTS phrases_fts USING fts5(
    phrase_id UNINDEXED,
    lang_code UNINDEXED,
    hindi_norm,
    tribal_norm,
    english_gloss,
    tokenize = 'unicode61'
);

CREATE VIRTUAL TABLE IF NOT EXISTS glossary_fts USING fts5(
    term_id UNINDEXED,
    lang_code UNINDEXED,
    hindi_norm,
    tribal_norm,
    english,
    tokenize = 'unicode61'
);
"""


def compute_ipa(lang_code: str, native: str, deva: str) -> str:
    if lang_code == "sat":
        return ol_chiki_to_ipa(native)
    return deva


def build_numeracy_phrases() -> list[dict]:
    """Generate deterministic 0–99 bilingual number phrases for Santhali, Ho, and Mundari."""
    rows = []
    for n in range(0, 100):
        num = compose_number(n)
        grade = 1 if n <= 20 else 2
        rows.append({
            "id": f"sat_num_{n:02d}", "lang_code": "sat", "category": "numeracy", "grade": grade,
            "hindi": f"{num.hindi} ({n})", "english_gloss": f"Number {n}",
            "tribal_native": num.santhali_ol, "tribal_deva": num.santhali_deva,
            "is_quick_chip": False,
        })
        rows.append({
            "id": f"hoc_num_{n:02d}", "lang_code": "hoc", "category": "numeracy", "grade": grade,
            "hindi": f"{num.hindi} ({n})", "english_gloss": f"Number {n}",
            "tribal_native": num.ho_deva, "tribal_deva": num.ho_deva,
            "is_quick_chip": False,
        })
        rows.append({
            "id": f"unr_num_{n:02d}", "lang_code": "unr", "category": "numeracy", "grade": grade,
            "hindi": f"{num.hindi} ({n})", "english_gloss": f"Number {n}",
            "tribal_native": num.mundari_deva, "tribal_deva": num.mundari_deva,
            "is_quick_chip": False,
        })
    return rows


def build_database(db_path: Path = ASSETS_DB_PATH, json_path: Path = ASSETS_JSON_PATH) -> dict:
    db_path.parent.mkdir(parents=True, exist_ok=True)
    json_path.parent.mkdir(parents=True, exist_ok=True)
    if db_path.exists():
        db_path.unlink()

    all_phrases = SANTHALI_PHRASES + HO_PHRASES + MUNDARI_PHRASES + build_numeracy_phrases()
    all_glossary = SANTHALI_GLOSSARY + HO_GLOSSARY + MUNDARI_GLOSSARY
    all_flashcards = SANTHALI_FLASHCARDS + HO_FLASHCARDS + MUNDARI_FLASHCARDS

    conn = sqlite3.connect(str(db_path))
    try:
        conn.executescript(SCHEMA_SQL)

        # Insert Phrases + FTS5
        for p in all_phrases:
            h_norm = normalize_for_fts(p["hindi"])
            t_norm = normalize_for_fts(f"{p['tribal_native']} {p['tribal_deva']}")
            ipa = compute_ipa(p["lang_code"], p["tribal_native"], p["tribal_deva"])
            conn.execute(
                """INSERT INTO phrases VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                (
                    p["id"], p["lang_code"], p["category"], p["grade"],
                    p["hindi"], h_norm, p["english_gloss"],
                    p["tribal_native"], p["tribal_deva"], t_norm,
                    ipa, 1 if p["is_quick_chip"] else 0,
                ),
            )
            conn.execute(
                """INSERT INTO phrases_fts (phrase_id, lang_code, hindi_norm, tribal_norm, english_gloss)
                   VALUES (?, ?, ?, ?, ?)""",
                (p["id"], p["lang_code"], h_norm, t_norm, normalize_for_fts(p["english_gloss"])),
            )

        # Insert Glossary + FTS5
        for g in all_glossary:
            h_norm = normalize_for_fts(g["hindi"])
            t_norm = normalize_for_fts(f"{g['tribal_native']} {g['tribal_deva']}")
            ipa = compute_ipa(g["lang_code"], g["tribal_native"], g["tribal_deva"])
            conn.execute(
                """INSERT INTO glossary_terms VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                (
                    g["id"], g["lang_code"], g["domain"],
                    g["hindi"], h_norm, g["english"],
                    g["tribal_native"], g["tribal_deva"], t_norm,
                    ipa, g["pos"],
                ),
            )
            conn.execute(
                """INSERT INTO glossary_fts (term_id, lang_code, hindi_norm, tribal_norm, english)
                   VALUES (?, ?, ?, ?, ?)""",
                (g["id"], g["lang_code"], h_norm, t_norm, normalize_for_fts(g["english"])),
            )

        # Insert NIPUN Bharat Outcomes
        for o in NIPUN_BHARAT_OUTCOMES:
            conn.execute(
                """INSERT INTO fln_outcomes VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                (
                    o["code"], o["grade"], o["domain"], o["nipun_lakshya_ref"],
                    o["title_en"], o["title_hi"],
                    o["description_en"], o["description_hi"],
                    o["worksheet_mode"],
                ),
            )

        # Insert Flashcards
        for f in all_flashcards:
            ipa = compute_ipa(f["lang_code"], f["tribal_native"], f["tribal_deva"])
            conn.execute(
                """INSERT INTO flashcards VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, 0)""",
                (
                    f["id"], f["lang_code"], f["outcome_code"], f["grade"], f["domain"],
                    f["icon_key"], f["hindi"], f["english"],
                    f["tribal_native"], f["tribal_deva"], ipa,
                    f["example_hindi"], f["example_tribal_native"], f["example_tribal_deva"],
                ),
            )

        # Insert Lesson Scripts
        for s in LESSON_SCRIPTS:
            ipa = compute_ipa(s["lang_code"], s["tribal_native"], s["tribal_deva"])
            conn.execute(
                """INSERT INTO lesson_scripts VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                (
                    s["id"], s["outcome_code"], s["lang_code"], s["step_order"],
                    s["teacher_prompt_hi"], s["tribal_native"], s["tribal_deva"],
                    ipa, s["pedagogy_tip"],
                ),
            )

        # Optimize FTS5 indexes & compact database for low-end tablet flash
        conn.execute("INSERT INTO phrases_fts(phrases_fts) VALUES('optimize')")
        conn.execute("INSERT INTO glossary_fts(glossary_fts) VALUES('optimize')")
        conn.commit()
        conn.execute("VACUUM")

        # Smoke test FTS5 BM25 query latency
        t0 = time.perf_counter()
        hit = conn.execute(
            """SELECT p.id, p.hindi, p.tribal_native, bm25(phrases_fts) AS rank
               FROM phrases_fts
               JOIN phrases p ON p.id = phrases_fts.phrase_id
               WHERE phrases_fts MATCH ? AND phrases_fts.lang_code = 'sat'
               ORDER BY rank LIMIT 1""",
            ("किताब खोलो",),
        ).fetchone()
        fts_ms = (time.perf_counter() - t0) * 1000.0
        assert hit is not None and hit[0] == "sat_p_012", f"Unexpected FTS5 smoke hit: {hit}"
    finally:
        conn.close()

    db_bytes = db_path.read_bytes()
    db_sha256 = hashlib.sha256(db_bytes).hexdigest()

    seed_manifest = {
        "schema_version": 1,
        "programme": "Government of Jharkhand - PALASH MTB-MLE (SIH 2026 PS #26042)",
        "languages": [
            {"code": "sat", "name": "Santhali", "native_name": "ᱥᱟᱱᱛᱟᱲᱤ", "script": "Ol Chiki / Devanagari", "status": "primary"},
            {"code": "hoc", "name": "Ho", "native_name": "हो", "script": "Devanagari (Warang Citi ready)", "status": "modular_pack"},
            {"code": "unr", "name": "Mundari", "native_name": "मुंडारी", "script": "Devanagari (Mundari Bani ready)", "status": "modular_pack"},
        ],
        "counts": {
            "phrases": len(all_phrases),
            "glossary_terms": len(all_glossary),
            "fln_outcomes": len(NIPUN_BHARAT_OUTCOMES),
            "flashcards": len(all_flashcards),
            "lesson_scripts": len(LESSON_SCRIPTS),
        },
        "db_file": "db/palash_fln.db",
        "db_size_bytes": len(db_bytes),
        "db_sha256": db_sha256,
        "fts5_smoke_query_ms": round(fts_ms, 3),
    }
    json_path.write_text(json.dumps(seed_manifest, ensure_ascii=False, indent=2), encoding="utf-8")
    return seed_manifest


if __name__ == "__main__":
    summary = build_database()
    print(json.dumps(summary, ensure_ascii=False, indent=2))
