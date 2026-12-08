"""
SIH 2026 PS #26042 — PALASH MTB-MLE Dataset Builder & Cleaner.

Validates, deduplicates, normalizes Unicode (NFC), and exports train/val/test JSONL
splits for Hindi <-> Santhali (sat), Ho (hoc), and Mundari (unr) primary FLN pedagogy.
"""

from __future__ import annotations

import argparse
import json
import unicodedata
from pathlib import Path
from typing import Dict, List

REPO_ROOT = Path(__file__).resolve().parent.parent
DEFAULT_CORPUS = REPO_ROOT / "datasets" / "sample_fln_corpus.json"
ASSETS_DIR = REPO_ROOT / "android-app" / "app" / "src" / "main" / "assets"


def nfc(text: str) -> str:
    return unicodedata.normalize("NFC", (text or "").strip())


def build_parallel_records() -> List[Dict[str, str]]:
    records: List[Dict[str, str]] = []
    seen: set[tuple[str, str, str]] = set()

    if DEFAULT_CORPUS.exists():
        raw = json.loads(DEFAULT_CORPUS.read_text(encoding="utf-8"))
        for row in raw.get("records", []):
            hi = nfc(row.get("hi", ""))
            for lang, key in [("sat_Olck", "sat_olchiki"), ("sat_Deva", "sat_deva"), ("hoc_Deva", "hoc_deva"), ("unr_Deva", "unr_deva")]:
                tgt = nfc(row.get(key, ""))
                if hi and tgt and (hi, lang, tgt) not in seen:
                    seen.add((hi, lang, tgt))
                    records.append(
                        {
                            "src_lang": "hin_Deva",
                            "tgt_lang": lang,
                            "src_text": hi,
                            "tgt_text": tgt,
                            "nipun_code": row.get("nipun_code", "FLN-L1.1"),
                            "grade": str(row.get("grade", 1)),
                        }
                    )

    lexicon_path = ASSETS_DIR / "jharkhand_lexicon.json"
    if lexicon_path.exists():
        lex = json.loads(lexicon_path.read_text(encoding="utf-8"))
        for row in lex:
            hi = nfc(row.get("hi", ""))
            for lang, key in [("sat_Olck", "sat_olchiki"), ("sat_Deva", "sat_deva"), ("hoc_Deva", "hoc_deva"), ("unr_Deva", "unr_deva")]:
                tgt = nfc(row.get(key, ""))
                if hi and tgt and (hi, lang, tgt) not in seen:
                    seen.add((hi, lang, tgt))
                    records.append(
                        {
                            "src_lang": "hin_Deva",
                            "tgt_lang": lang,
                            "src_text": hi,
                            "tgt_text": tgt,
                            "nipun_code": "FLN-VOCAB",
                            "grade": "1",
                        }
                    )

    return records


def main() -> None:
    parser = argparse.ArgumentParser(description="Build cleaned Hindi <-> Jharkhand Tribal FLN parallel splits.")
    parser.add_argument("--out-dir", type=Path, default=Path(__file__).resolve().parent / "data" / "processed")
    args = parser.parse_args()

    records = build_parallel_records()
    args.out_dir.mkdir(parents=True, exist_ok=True)

    n = len(records)
    train_end = int(n * 0.8)
    val_end = int(n * 0.9)
    splits = {
        "train.jsonl": records[:train_end],
        "val.jsonl": records[train_end:val_end],
        "test.jsonl": records[val_end:],
    }
    for name, rows in splits.items():
        out_path = args.out_dir / name
        with out_path.open("w", encoding="utf-8") as fh:
            for item in rows:
                fh.write(json.dumps(item, ensure_ascii=False) + "\n")

    summary = {
        "total_parallel_pairs": n,
        "train": len(splits["train.jsonl"]),
        "val": len(splits["val.jsonl"]),
        "test": len(splits["test.jsonl"]),
        "output_dir": str(args.out_dir),
    }
    print(json.dumps(summary, indent=2, ensure_ascii=False))


if __name__ == "__main__":
    main()
