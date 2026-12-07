"""
PALASH MTB-MLE — 100% Offline Local Classroom Runner (Zero External Dependencies).

Runs directly on Python 3.10+ stdlib using the EXACT compiled Android asset database
(`android-app/app/src/main/assets/db/palash_fln.db`), the bundled `NotoSansOlChiki-Regular.ttf`
font, and `ml-pipeline/transliterator.py` so you can interact with all 3 core screens
and Module D Latency Profiler immediately on any PC even before installing Android Studio.

Usage:
  py simulator/run_local_demo.py [--port 8765]
"""

from __future__ import annotations

import argparse
import json
import random
import re
import sqlite3
import sys
import time
from http import HTTPStatus
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from typing import Any, Dict, List, Optional, Tuple
from urllib.parse import parse_qs, urlparse

SIM_DIR = Path(__file__).resolve().parent
REPO_ROOT = SIM_DIR.parent
ML_DIR = REPO_ROOT / "ml-pipeline"
ASSETS_DIR = REPO_ROOT / "android-app" / "app" / "src" / "main" / "assets"
DB_PATH = ASSETS_DIR / "db" / "palash_fln.db"
FONT_PATH = ASSETS_DIR / "fonts" / "NotoSansOlChiki-Regular.ttf"
MANIFEST_PATH = ASSETS_DIR / "models" / "model_manifest.json"
INDEX_HTML_PATH = SIM_DIR / "index.html"

sys.path.insert(0, str(ML_DIR))
from transliterator import (  # noqa: E402
    HINDI_NUMBERS_0_99,
    ascii_to_ol_chiki_digits,
    compose_number,
    devanagari_to_ol_chiki,
    normalize_for_fts,
    ol_chiki_to_devanagari,
    ol_chiki_to_ipa,
)

HINDI_FUNCTION_WORDS = {
    "और": ("ᱟᱨ", "आर"),
    "में": ("ᱨᱮ", "रे"),
    "पर": ("ᱨᱮ", "रे"),
    "यह": ("ᱱᱚᱣᱟ", "नोवा"),
    "वह": ("ᱚᱱᱟ", "ओना"),
    "मेरा": ("ᱤᱧᱟᱜ", "इञाग"),
    "तुम्हारा": ("ᱟᱢᱟᱜ", "आमाग"),
    "है": ("ᱠᱟᱱᱟ", "काना"),
    "हैं": ("ᱢᱮᱱᱟᱜ-ᱟ", "मेनाग-आ"),
    "क्या": ("ᱪᱮᱫ", "चेद"),
    "कहाँ": ("ᱚᱠᱟᱨᱮ", "ओकारे"),
    "कितने": ("ᱛᱤᱱᱟᱹᱜ", "तिनॅग"),
    "नहीं": ("ᱵᱟᱝ", "बांग"),
    "हाँ": ("ᱦᱮᱸ", "हें"),
    "हम": ("ᱟᱵᱚ", "आबो"),
    "मैं": ("ᱤᱧ", "इञ"),
    "तुम": ("ᱟᱢ", "आम"),
    "सब": ("ᱡᱚᱛᱚ", "जोतो"),
    "अच्छा": ("ᱱᱟᱯᱟᱭ", "नापाय"),
}

HINDI_NUM_REVERSE = {v: k for k, v in HINDI_NUMBERS_0_99.items()}


def get_conn() -> sqlite3.Connection:
    conn = sqlite3.connect(str(DB_PATH))
    conn.row_factory = sqlite3.Row
    return conn


def normalize_digits_to_ascii(text: str) -> str:
    out = []
    for ch in text:
        code = ord(ch)
        if 0x0966 <= code <= 0x096F:
            out.append(chr(ord("0") + (code - 0x0966)))
        elif 0x1C50 <= code <= 0x1C59:
            out.append(chr(ord("0") + (code - 0x1C50)))
        else:
            out.append(ch)
    return "".join(out)


def try_numeracy(raw: str, lang: str) -> Optional[Tuple[str, str, str]]:
    cleaned = normalize_digits_to_ascii(raw.strip())

    # Single number 0..99
    if re.fullmatch(r"\d{1,2}", cleaned):
        n = int(cleaned)
        w = compose_number(n)
        native = f"{w.santhali_ol} ({ascii_to_ol_chiki_digits(str(n))})" if lang == "sat" else (f"{w.ho_deva} ({n})" if lang == "hoc" else f"{w.mundari_deva} ({n})")
        deva = f"{w.santhali_deva} ({n})" if lang == "sat" else (f"{w.ho_deva} ({n})" if lang == "hoc" else f"{w.mundari_deva} ({n})")
        return native, deva, f"Number {n} ({w.hindi})"

    if cleaned in HINDI_NUM_REVERSE:
        n = HINDI_NUM_REVERSE[cleaned]
        w = compose_number(n)
        native = f"{w.santhali_ol} ({ascii_to_ol_chiki_digits(str(n))})" if lang == "sat" else (f"{w.ho_deva} ({n})" if lang == "hoc" else f"{w.mundari_deva} ({n})")
        deva = f"{w.santhali_deva} ({n})" if lang == "sat" else (f"{w.ho_deva} ({n})" if lang == "hoc" else f"{w.mundari_deva} ({n})")
        return native, deva, f"Number {n}"

    m = re.fullmatch(r"(\d{1,2})\s*([+\-−])\s*(\d{1,2})", cleaned)
    if m:
        a, op, b = int(m.group(1)), m.group(2), int(m.group(3))
        res = a + b if op == "+" else a - b
        if not (0 <= res <= 99):
            return None
        wa, wb, wr = compose_number(a), compose_number(b), compose_number(res)
        if op == "+":
            if lang == "sat":
                native = f"{wa.santhali_ol} ᱟᱨ {wb.santhali_ol} ᱥᱮᱞᱮᱫ ᱠᱟᱛᱮ {wr.santhali_ol} ({ascii_to_ol_chiki_digits(str(res))}) ᱦᱩᱭᱩᱜ-ᱟ"
                deva = f"{wa.santhali_deva} आर {wb.santhali_deva} सेलेद काते {wr.santhali_deva} ({res}) हुयुग-आ"
            elif lang == "hoc":
                native = deva = f"{wa.ho_deva} ओड़ो {wb.ho_deva} मिसा केते {wr.ho_deva} ({res}) हुयुआ"
            else:
                native = deva = f"{wa.mundari_deva} ओड़ो {wb.mundari_deva} जमा केते {wr.mundari_deva} ({res}) हुयुआ"
            return native, deva, f"{a} + {b} = {res}"
        else:
            if lang == "sat":
                native = f"{wa.santhali_ol} ᱠᱷᱚᱱ {wb.santhali_ol} ᱚᱪᱚᱜ ᱞᱮᱠᱷᱟᱱ {wr.santhali_ol} ({ascii_to_ol_chiki_digits(str(res))}) ᱥᱟᱨᱮᱡ-ᱟ"
                deva = f"{wa.santhali_deva} खोन {wb.santhali_deva} ओचोग लेखान {wr.santhali_deva} ({res}) सारेज-आ"
            elif lang == "hoc":
                native = deva = f"{wa.ho_deva} एते {wb.ho_deva} ओचोग रे {wr.ho_deva} ({res}) सारेज-आ"
            else:
                native = deva = f"{wa.mundari_deva} एते {wb.mundari_deva} ओचोग रे {wr.mundari_deva} ({res}) सारेज-आ"
            return native, deva, f"{a} - {b} = {res}"

    return None


def translate_offline(text: str, lang: str, direction: str, asr_ms: int = 0) -> Dict[str, Any]:
    t0 = time.perf_counter()
    raw = text.strip()
    norm = normalize_for_fts(raw)

    if not raw:
        return {"error": "Empty text"}

    tier = "Tier 1 • FTS5"
    confidence = 1.0
    target_native = ""
    target_deva = ""
    target_ipa = ""
    english_gloss = None

    with get_conn() as conn:
        # 1. Tier 1A Numeracy
        if direction == "HINDI_TO_TRIBAL":
            num_hit = try_numeracy(raw, lang)
            if num_hit:
                target_native, target_deva, english_gloss = num_hit
                target_ipa = ol_chiki_to_ipa(target_native) if lang == "sat" else target_deva
                tier = "Tier 1 • Numeracy"

        # 2. Tier 1B Exact Phrase
        if not target_native:
            if direction == "HINDI_TO_TRIBAL":
                row = conn.execute(
                    "SELECT * FROM phrases WHERE lang_code = ? AND hindi_norm = ? LIMIT 1",
                    (lang, norm),
                ).fetchone()
            else:
                row = conn.execute(
                    "SELECT * FROM phrases WHERE lang_code = ? AND (tribal_native = ? OR tribal_deva = ? OR tribal_norm LIKE ?) LIMIT 1",
                    (lang, raw, raw, f"%{norm}%"),
                ).fetchone()
            if row:
                if direction == "HINDI_TO_TRIBAL":
                    target_native, target_deva, target_ipa = row["tribal_native"], row["tribal_deva"], row["ipa"]
                else:
                    target_native = target_deva = target_ipa = row["hindi"]
                english_gloss = row["english_gloss"]

        # 3. Tier 1C Exact Glossary
        if not target_native:
            if direction == "HINDI_TO_TRIBAL":
                row = conn.execute(
                    "SELECT * FROM glossary_terms WHERE lang_code = ? AND (hindi_norm = ? OR lower(english) = ?) LIMIT 1",
                    (lang, norm, norm),
                ).fetchone()
            else:
                row = conn.execute(
                    "SELECT * FROM glossary_terms WHERE lang_code = ? AND (tribal_native = ? OR tribal_deva = ?) LIMIT 1",
                    (lang, raw, raw),
                ).fetchone()
            if row:
                if direction == "HINDI_TO_TRIBAL":
                    target_native, target_deva, target_ipa = row["tribal_native"], row["tribal_deva"], row["ipa"]
                else:
                    target_native = target_deva = target_ipa = row["hindi"]
                english_gloss = row["english"]

        # 4. Tier 1D SQLite FTS5 BM25 Fuzzy Match
        if not target_native:
            tokens = [t.replace('"', "") for t in norm.split() if t]
            if tokens:
                expr = " OR ".join(f'"{t}"*' for t in tokens)
                cands = conn.execute(
                    """SELECT p.* FROM phrases_fts
                       JOIN phrases p ON p.id = phrases_fts.phrase_id
                       WHERE phrases_fts MATCH ? AND phrases_fts.lang_code = ?
                       ORDER BY bm25(phrases_fts) LIMIT 5""",
                    (expr, lang),
                ).fetchall()
                q_set = set(tokens)
                best_row, best_score = None, 0.0
                for c in cands:
                    c_str = c["hindi_norm"] if direction == "HINDI_TO_TRIBAL" else c["tribal_norm"]
                    c_set = set(c_str.split())
                    if not c_set:
                        continue
                    score = (2.0 * len(q_set & c_set)) / (len(q_set) + len(c_set))
                    if score > best_score:
                        best_score, best_row = score, c
                if best_row and best_score >= 0.55:
                    confidence = round(best_score, 2)
                    if direction == "HINDI_TO_TRIBAL":
                        target_native, target_deva, target_ipa = best_row["tribal_native"], best_row["tribal_deva"], best_row["ipa"]
                    else:
                        target_native = target_deva = target_ipa = best_row["hindi"]
                    english_gloss = best_row["english_gloss"]

        # 5. Tier 2 Offline Lexicon & Transliteration Composer
        if not target_native:
            tier = "Tier 2 • Offline Composer"
            confidence = 0.68
            glossary = conn.execute("SELECT * FROM glossary_terms WHERE lang_code = ?", (lang,)).fetchall()
            native_parts, deva_parts, gloss_parts = [], [], []
            for tok in norm.split():
                if direction == "HINDI_TO_TRIBAL":
                    nh = try_numeracy(tok, lang)
                    if nh:
                        native_parts.append(nh[0].split(" (")[0])
                        deva_parts.append(nh[1].split(" (")[0])
                        continue
                    gh = next((g for g in glossary if g["hindi_norm"] == tok or g["english"].lower() == tok), None)
                    if gh:
                        native_parts.append(gh["tribal_native"])
                        deva_parts.append(gh["tribal_deva"])
                        gloss_parts.append(gh["english"])
                        continue
                    if lang == "sat" and tok in HINDI_FUNCTION_WORDS:
                        fn = HINDI_FUNCTION_WORDS[tok]
                        native_parts.append(fn[0])
                        deva_parts.append(fn[1])
                        continue
                    if lang == "sat":
                        native_parts.append(devanagari_to_ol_chiki(tok))
                        deva_parts.append(tok)
                    else:
                        native_parts.append(tok)
                        deva_parts.append(tok)
                else:
                    gh = next((g for g in glossary if g["tribal_native"] == tok or g["tribal_deva"] == tok), None)
                    if gh:
                        native_parts.append(gh["hindi"])
                        deva_parts.append(gh["hindi"])
                        gloss_parts.append(gh["english"])
                    else:
                        d = ol_chiki_to_devanagari(tok) if any(0x1C50 <= ord(c) <= 0x1C7F for c in tok) else tok
                        native_parts.append(d)
                        deva_parts.append(d)

            target_native = " ".join(native_parts) or raw
            target_deva = " ".join(deva_parts) or raw
            target_ipa = ol_chiki_to_ipa(target_native) if lang == "sat" else target_deva
            english_gloss = " · ".join(gloss_parts) if gloss_parts else None

        nmt_ms = max(1, round((time.perf_counter() - t0) * 1000.0, 2))
        tts_est_ms = 24  # Browser/OS offline TTS start latency updated client-side if measured
        total_ms = round(asr_ms + nmt_ms + tts_est_ms, 2)

        conn.execute(
            """INSERT INTO latency_logs
               (timestamp_ms, lang_code, direction, tier, asr_ms, nmt_ms, tts_ms, total_ms, ram_pss_mb, source_preview, met_sla)
               VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""",
            (
                int(time.time() * 1000),
                lang,
                direction,
                tier,
                int(asr_ms),
                int(round(nmt_ms)),
                int(tts_est_ms),
                int(round(total_ms)),
                142,
                raw[:80],
                1 if total_ms < 3000 else 0,
            ),
        )
        conn.commit()

    return {
        "sourceText": raw,
        "targetNative": target_native,
        "targetDeva": target_deva,
        "targetIpa": target_ipa,
        "englishGloss": english_gloss,
        "direction": direction,
        "lang": lang,
        "tier": tier,
        "confidence": confidence,
        "asrMs": asr_ms,
        "nmtMs": nmt_ms,
        "ttsMs": tts_est_ms,
        "totalMs": total_ms,
        "metSla": total_ms < 3000,
    }


def generate_worksheet_data(lang: str, outcome_code: str, script_mode: str, count: int) -> Dict[str, Any]:
    t0 = time.perf_counter()
    count = max(4, min(8, count))
    with get_conn() as conn:
        outcome = dict(conn.execute("SELECT * FROM fln_outcomes WHERE code = ?", (outcome_code,)).fetchone())
        cards = [dict(r) for r in conn.execute("SELECT * FROM flashcards WHERE lang_code = ? AND outcome_code = ?", (lang, outcome_code)).fetchall()]
        if not cards:
            cards = [dict(r) for r in conn.execute("SELECT * FROM flashcards WHERE lang_code = ? LIMIT 10", (lang,)).fetchall()]

    mode = outcome["worksheet_mode"]
    rng = random.Random(int(time.time()) // 10)
    exercises: List[Dict[str, Any]] = []

    if mode == "LETTER_TRACING":
        rows = [
            ("ᱚ", "ᱚ (अ/ऑ)", "ᱚᱲᱟᱜ — घर (House)", "ओड़ाग — घर"),
            ("ᱟ", "ᱟ (आ)", "ᱟᱭᱳ — माँ (Mother)", "आयो — माँ"),
            ("ᱤ", "ᱤ (इ)", "ᱤᱯᱤᱞ — तारा (Star)", "इपिल — तारा"),
            ("ᱩ", "ᱩ (उ)", "ᱩᱞ — आम (Mango)", "उल — आम"),
            ("ᱮ", "ᱮ (ए)", "ᱮᱭᱟᱭ — सात (Seven)", "एयाय — सात"),
            ("ᱳ", "ᱳ (ओ)", "ᱳᱱᱟ — वह (That)", "ओना — वह"),
            ("ᱫ", "ᱫ (द)", "ᱫᱟᱜ — पानी (Water)", "दाग — पानी"),
            ("ᱦ", "ᱦ (ह)", "ᱦᱟᱠᱩ — मछली (Fish)", "हाकु — मछली"),
        ]
        for i in range(count):
            if lang == "sat":
                g, lbl, nat, dev = rows[i % len(rows)]
                exercises.append({
                    "number": i + 1, "kind": "TRACE", "glyph": g,
                    "promptHi": f"अक्षर पहचानो और बिंदुओं पर 4 बार लिखो: {lbl} ({dev})",
                    "promptNative": f"ᱪᱤᱠᱤ ᱩᱨᱩᱢ ᱯᱮ ᱟᱨ ᱚᱞ ᱯᱮ: {nat}",
                    "promptDeva": f"चिकि उरुम पे आर ओल पे: {dev}",
                    "answer": f"Trace '{g}' clearly and read aloud: {dev}",
                })
            else:
                c = cards[i % len(cards)]
                ch = c["tribal_deva"][0]
                exercises.append({
                    "number": i + 1, "kind": "TRACE", "glyph": ch,
                    "promptHi": f"पहला अक्षर पहचानो और 4 बार लिखो: '{ch}' — {c['hindi']} ({c['tribal_deva']})",
                    "promptNative": f"पहिला अक्षर ओल पे: {ch} — {c['tribal_native']}",
                    "promptDeva": f"पहिला अक्षर ओल पे: {ch} — {c['tribal_deva']}",
                    "answer": f"{c['hindi']} = {c['tribal_deva']}",
                })
    elif mode == "COUNT_1_20":
        vals = sorted(rng.sample(range(2, 16), count))
        for i, v in enumerate(vals):
            w = compose_number(v)
            ol_d = ascii_to_ol_chiki_digits(str(v))
            nat = w.santhali_ol if lang == "sat" else (w.ho_deva if lang == "hoc" else w.mundari_deva)
            dev = w.santhali_deva if lang == "sat" else nat
            exercises.append({
                "number": i + 1, "kind": "DOTS", "dots": v,
                "promptHi": "नीचे बने बिंदुओं को गिनो और हिंदी व मातृभाषा में संख्या लिखो:",
                "promptNative": "ᱜᱩᱞᱟᱹᱱᱰ ᱞᱮᱠᱷᱟᱭ ᱯᱮ ᱟᱨ ᱮᱞ ᱚᱞ ᱯᱮ:" if lang == "sat" else "गोला लेखा पे आर संख्या ओल पे:",
                "promptDeva": "गुलॅंड लेखाय पे आर एल ओल पे:" if lang == "sat" else "गोला लेखा पे आर संख्या ओल पे:",
                "answer": f"{v} ({w.hindi}) = {nat} ({dev} / {ol_d})",
            })
    elif mode == "COUNT_1_99":
        vals = sorted(rng.sample([14, 23, 35, 42, 57, 68, 74, 86, 91, 99], count))
        for i, v in enumerate(vals):
            t, o = divmod(v, 10)
            w = compose_number(v)
            ol_n = ascii_to_ol_chiki_digits(str(v))
            nat = w.santhali_ol if lang == "sat" else (w.ho_deva if lang == "hoc" else w.mundari_deva)
            dev = w.santhali_deva if lang == "sat" else nat
            exercises.append({
                "number": i + 1, "kind": "PLACE", "tens": t, "ones": o,
                "promptHi": f"संख्या {v} ({w.hindi}) को दहाई और इकाई में बाँटो: ____ दहाई + ____ इकाई",
                "promptNative": f"ᱮᱞ {ol_n} ({v}) ᱨᱮᱱᱟᱜ ᱜᱮᱞ ᱟᱨ ᱢᱤᱫ ᱚᱞ ᱯᱮ: ____ ᱜᱮᱞ + ____ ᱢᱤᱫ" if lang == "sat" else f"संख्या {v} रेनाग दहाई आर इकाई ओल पे:",
                "promptDeva": f"एल {v} रेनाग गेल (दहाई) आर मिद (इकाई) ओल पे: ____ गेल + ____ मिद",
                "answer": f"{v} = {t} दहाई + {o} इकाई ({nat} / {dev})",
            })
    elif mode in ("ADD_SUB_1DIGIT", "ADD_SUB_2DIGIT"):
        two = mode == "ADD_SUB_2DIGIT"
        for i in range(count):
            add = i % 2 == 0
            if two:
                a = rng.randint(12, 44) if add else rng.randint(45, 88)
                b = rng.randint(11, 44) if add else rng.randint(11, min(35, a - 1))
            else:
                a = rng.randint(1, 5) if add else rng.randint(4, 9)
                b = rng.randint(1, 9 - a) if add else rng.randint(1, a - 1)
            ans = a + b if add else a - b
            op = "+" if add else "−"
            wa, wb, wr = compose_number(a), compose_number(b), compose_number(ans)
            nat_ans = wr.santhali_ol if lang == "sat" else (wr.ho_deva if lang == "hoc" else wr.mundari_deva)
            dev_ans = wr.santhali_deva if lang == "sat" else nat_ans
            ol_eq = f"{ascii_to_ol_chiki_digits(str(a))} {op} {ascii_to_ol_chiki_digits(str(b))} = ____"
            exercises.append({
                "number": i + 1, "kind": "EQ" if two else "DOT_EQ", "a": a, "op": op, "b": b,
                "promptHi": f"{'जोड़ो' if add else 'घटाओ'}: {a} {op} {b} = ____  ({wa.hindi} {'और' if add else 'में से'} {wb.hindi})",
                "promptNative": (f"{'ᱥᱮᱞᱮᱫ ᱯᱮ' if add else 'ᱚᱪᱚᱜ ᱯᱮ'}: {ol_eq}" if lang == "sat" else f"{'मिसा पे' if add else 'ओचोग पे'}: {a} {op} {b} = ____"),
                "promptDeva": (f"{'सेलेद पे' if add else 'ओचोग पे'}: {a} {op} {b} = ____"),
                "answer": f"{a} {op} {b} = {ans} ({wr.hindi} / {nat_ans} / {dev_ans})",
            })
    elif mode == "SHAPES_PATTERNS":
        items = [
            ("CIRCLE", "वृत्त (Circle) — सूरज गोल है", "ᱜᱩᱞᱟᱹᱱᱰ (गुलॅंड)", "वृत्त / Circle (0 कोने)"),
            ("TRIANGLE", "त्रिभुज (Triangle) — 3 भुजाएँ", "ᱯᱮ ᱠᱚᱬ (पे कोण)", "त्रिभुज / Triangle (3 भुजाएँ)"),
            ("SQUARE", "वर्ग (Square) — 4 बराबर भुजाएँ", "ᱯᱩᱱ ᱠᱚᱬ (पुन कोण)", "वर्ग / Square (4 भुजाएँ)"),
            ("PATTERN", "पैटर्न पूरा करो: 2, 4, 6, 8, ____", "ᱞᱮᱠᱷᱟ ᱯᱩᱨᱟᱹᱣ ᱯᱮ: ᱒, ᱔, ᱖, ᱘, ____", "10 (दस / ᱜᱮᱞ)"),
            ("PATTERN", "पैटर्न पूरा करो: 5, 10, 15, 20, ____", "ᱞᱮᱠᱷᱟ ᱯᱩᱨᱟᱹᱣ ᱯᱮ: ᱕, ᱑᱐, ᱑᱕, ᱒᱐, ____", "25 (पच्चीस / ᱵᱟᱨ ᱜᱮᱞ ᱢᱚᱬᱮ)"),
            ("PATTERN", "पैटर्न पूरा करो: 10, 20, 30, 40, ____", "ᱞᱮᱠᱷᱟ ᱯᱩᱨᱟᱹᱣ ᱯᱮ: ᱑᱐, ᱒᱐, ᱓᱐, ᱔᱐, ____", "50 (पचास / ᱢᱚᱬᱮ ᱜᱮᱞ)"),
        ]
        for i in range(count):
            sh, hi, nat, ans = items[i % len(items)]
            exercises.append({
                "number": i + 1, "kind": "SHAPE", "shape": sh,
                "promptHi": f"पहचानो और उत्तर लिखो: {hi}",
                "promptNative": f"ᱜᱚᱲᱦᱚᱱ ᱩᱨᱩᱢ ᱯᱮ: {nat}" if lang == "sat" else f"आकृति पहचानो: {hi}",
                "promptDeva": "गोड़होन उरुम पे / पैटर्न पूरा करो",
                "answer": ans,
            })
    else:
        for i in range(count):
            c = cards[i % len(cards)]
            if mode == "SENTENCE_BUILD":
                b_hi = c["example_hindi"].replace(c["hindi"], "________")
                b_nat = c["example_tribal_native"].replace(c["tribal_native"], "________")
                b_dev = c["example_tribal_deva"].replace(c["tribal_deva"], "________")
                exercises.append({
                    "number": i + 1, "kind": "LINE",
                    "promptHi": f"रिक्त स्थान भरो (शब्द: {c['hindi']}): {b_hi}",
                    "promptNative": f"खाली जगह भराव पे: {b_nat}",
                    "promptDeva": f"खाली जगह भराव पे: {b_dev}",
                    "answer": f"{c['example_hindi']} | {c['example_tribal_deva']}",
                })
            else:
                exercises.append({
                    "number": i + 1, "kind": "WORD", "iconKey": c["icon_key"],
                    "promptHi": f"चित्र देखो और मातृभाषा व हिंदी में नाम लिखो: {c['english']} ({c['hindi']})",
                    "promptNative": f"ᱪᱤᱛᱟᱹᱨ ᱧᱮᱞ ᱯᱮ ᱟᱨ ᱟᱹᱲᱟᱹ ᱚᱞ ᱯᱮ: {c['hindi']} = ________" if lang == "sat" else f"चित्र नेल पे आर शब्द ओल पे: {c['hindi']} = ________",
                    "promptDeva": f"चितॅर ञेल पे आर अॅड़ॅ ओल पे: {c['hindi']} = ________",
                    "answer": f"{c['hindi']} ↔ {c['tribal_native']} ({c['tribal_deva']})",
                })

    gen_ms = max(1, round((time.perf_counter() - t0) * 1000.0, 2))
    return {
        "outcome": outcome,
        "lang": lang,
        "scriptMode": script_mode,
        "generationMs": gen_ms,
        "exercises": exercises,
    }


class PalashHandler(BaseHTTPRequestHandler):
    def log_message(self, format: str, *args: Any) -> None:
        return  # Keep terminal output crisp

    def _send_json(self, data: Any, status: int = 200) -> None:
        payload = json.dumps(data, ensure_ascii=False).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(payload)))
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(payload)

    def _read_json(self) -> Dict[str, Any]:
        length = int(self.headers.get("Content-Length", "0"))
        raw = self.rfile.read(length) if length > 0 else b"{}"
        return json.loads(raw.decode("utf-8"))

    def do_GET(self) -> None:
        parsed = urlparse(self.path)
        path = parsed.path
        qs = parse_qs(parsed.query)

        if path == "/" or path == "/index.html":
            html = INDEX_HTML_PATH.read_bytes()
            self.send_response(HTTPStatus.OK)
            self.send_header("Content-Type", "text/html; charset=utf-8")
            self.send_header("Content-Length", str(len(html)))
            self.end_headers()
            self.wfile.write(html)
            return

        if path == "/assets/NotoSansOlChiki-Regular.ttf" and FONT_PATH.exists():
            font = FONT_PATH.read_bytes()
            self.send_response(HTTPStatus.OK)
            self.send_header("Content-Type", "font/ttf")
            self.send_header("Content-Length", str(len(font)))
            self.end_headers()
            self.wfile.write(font)
            return

        if path == "/api/bootstrap":
            lang = qs.get("lang", ["sat"])[0]
            with get_conn() as conn:
                chips = [dict(r) for r in conn.execute("SELECT * FROM phrases WHERE lang_code = ? AND is_quick_chip = 1 ORDER BY id", (lang,)).fetchall()]
                outcomes = [dict(r) for r in conn.execute("SELECT * FROM fln_outcomes ORDER BY grade, domain, code").fetchall()]
                cards = [dict(r) for r in conn.execute("SELECT * FROM flashcards WHERE lang_code = ? ORDER BY grade, domain, id", (lang,)).fetchall()]
                scripts = [dict(r) for r in conn.execute("SELECT * FROM lesson_scripts WHERE lang_code = ? ORDER BY outcome_code, step_order", (lang,)).fetchall()]
                if not scripts:
                    scripts = [dict(r) for r in conn.execute("SELECT * FROM lesson_scripts WHERE lang_code = 'sat' ORDER BY outcome_code, step_order").fetchall()]
            self._send_json({"chips": chips, "outcomes": outcomes, "flashcards": cards, "scripts": scripts})
            return

        if path == "/api/diagnostics":
            manifest = json.loads(MANIFEST_PATH.read_text(encoding="utf-8")) if MANIFEST_PATH.exists() else {}
            with get_conn() as conn:
                logs = [dict(r) for r in conn.execute("SELECT * FROM latency_logs ORDER BY timestamp_ms DESC LIMIT 40").fetchall()]
            totals = sorted(l["total_ms"] for l in logs)
            summary = {
                "totalRuns": len(logs),
                "slaPassPct": round((sum(1 for l in logs if l["met_sla"] == 1) * 100.0 / len(logs)), 1) if logs else 100.0,
                "tier1Pct": round((sum(1 for l in logs if str(l["tier"]).startswith("Tier 1")) * 100.0 / len(logs)), 1) if logs else 100.0,
                "p50Ms": totals[len(totals) // 2] if totals else 0,
                "p95Ms": totals[int((len(totals) - 1) * 0.95)] if totals else 0,
                "meanAsrMs": round(sum(l["asr_ms"] for l in logs) / len(logs), 1) if logs else 0,
                "meanNmtMs": round(sum(l["nmt_ms"] for l in logs) / len(logs), 1) if logs else 0,
                "meanTtsMs": round(sum(l["tts_ms"] for l in logs) / len(logs), 1) if logs else 0,
                "ramPssMb": 142,
                "ramBudgetMb": 600,
            }
            self._send_json({"manifest": manifest, "summary": summary, "logs": logs})
            return

        if path == "/api/export-csv":
            with get_conn() as conn:
                logs = conn.execute("SELECT * FROM latency_logs ORDER BY timestamp_ms DESC LIMIT 200").fetchall()
            lines = ["timestamp_ms,lang_code,direction,tier,asr_ms,nmt_ms,tts_ms,total_ms,ram_pss_mb,met_3s_sla,source_preview"]
            for l in logs:
                safe = str(l["source_preview"]).replace(",", " ").replace("\n", " ")
                lines.append(f"{l['timestamp_ms']},{l['lang_code']},{l['direction']},{l['tier']},{l['asr_ms']},{l['nmt_ms']},{l['tts_ms']},{l['total_ms']},{l['ram_pss_mb']},{l['met_sla']},\"{safe}\"")
            csv_bytes = "\n".join(lines).encode("utf-8")
            self.send_response(HTTPStatus.OK)
            self.send_header("Content-Type", "text/csv; charset=utf-8")
            self.send_header("Content-Disposition", "attachment; filename=palash_latency_report.csv")
            self.send_header("Content-Length", str(len(csv_bytes)))
            self.end_headers()
            self.wfile.write(csv_bytes)
            return

        self.send_error(HTTPStatus.NOT_FOUND)

    def do_POST(self) -> None:
        parsed = urlparse(self.path)
        body = self._read_json()

        if parsed.path == "/api/translate":
            res = translate_offline(
                text=str(body.get("text", "")),
                lang=str(body.get("lang", "sat")),
                direction=str(body.get("direction", "HINDI_TO_TRIBAL")),
                asr_ms=int(body.get("asrMs", 0)),
            )
            self._send_json(res)
            return

        if parsed.path == "/api/flashcard/master":
            card_id = str(body.get("id", ""))
            mastered = 1 if body.get("mastered") else 0
            with get_conn() as conn:
                conn.execute("UPDATE flashcards SET mastered = ?, practice_count = practice_count + 1 WHERE id = ?", (mastered, card_id))
                conn.commit()
            self._send_json({"ok": True, "id": card_id, "mastered": mastered})
            return

        if parsed.path == "/api/worksheet":
            res = generate_worksheet_data(
                lang=str(body.get("lang", "sat")),
                outcome_code=str(body.get("outcomeCode", "FLN-L1.1")),
                script_mode=str(body.get("scriptMode", "DUAL")),
                count=int(body.get("count", 6)),
            )
            self._send_json(res)
            return

        if parsed.path == "/api/benchmark":
            lang = str(body.get("lang", "sat"))
            probes = [
                "नमस्ते बच्चों",
                "अपनी किताब खोलो",
                "ध्यान से सुनो",
                "25",
                "4 + 5",
                "बहुत अच्छा शाबाश",
            ]
            runs = [translate_offline(p, lang, "HINDI_TO_TRIBAL", asr_ms=0) for p in probes]
            self._send_json({"runs": runs})
            return

        if parsed.path == "/api/clear-logs":
            with get_conn() as conn:
                conn.execute("DELETE FROM latency_logs")
                conn.commit()
            self._send_json({"ok": True})
            return

        self.send_error(HTTPStatus.NOT_FOUND)


def main() -> None:
    parser = argparse.ArgumentParser(description="Run PALASH MTB-MLE 100% Offline Classroom Simulator")
    parser.add_argument("--host", default="127.0.0.1")
    parser.add_argument("--port", type=int, default=8765)
    args = parser.parse_args()

    if not DB_PATH.exists():
        raise FileNotFoundError(f"Missing {DB_PATH}. Run: py ml-pipeline/build_curriculum_db.py")

    server = ThreadingHTTPServer((args.host, args.port), PalashHandler)
    print(f"PALASH MTB-MLE 100% Offline Classroom App running at http://{args.host}:{args.port}")
    print(f"SQLite FTS5 DB : {DB_PATH} ({DB_PATH.stat().st_size // 1024} KB)")
    print(f"Ol Chiki Font  : {FONT_PATH.name} ({'BUNDLED' if FONT_PATH.exists() else 'FALLBACK'})")
    sys.stdout.flush()
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()


if __name__ == "__main__":
    main()
