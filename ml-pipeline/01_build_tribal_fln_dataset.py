"""
SIH 2026 PS #26042 — Step 01: Build Unified Tribal FLN Dataset
(Combines PALASH MTB-MLE seed corpus + Jharkhand Munda lexicon with NFKC normalization).
"""

from __future__ import annotations

import json
import unicodedata
from pathlib import Path

from dataset_builder import build_parallel_records

REPO_ROOT = Path(__file__).resolve().parent.parent
PALASH_SEED = REPO_ROOT / "datasets" / "palash_fln_seed.json"


def nfkc(text: str) -> str:
    return unicodedata.normalize("NFKC", (text or "").strip())


def main() -> None:
    records = build_parallel_records()
    seen = {(r["src_text"], r["tgt_lang"], r["tgt_text"]) for r in records}

    if PALASH_SEED.exists():
        seed = json.loads(PALASH_SEED.read_text(encoding="utf-8"))
        for p in seed.get("phrases", []):
            hi = nfkc(p.get("hi", ""))
            for lang, key in [("sat_Olck", "sat_olchiki"), ("sat_Deva", "sat_deva"), ("hoc_Deva", "hoc_deva"), ("unr_Deva", "unr_deva")]:
                tgt = nfkc(p.get(key, ""))
                if hi and tgt and (hi, lang, tgt) not in seen:
                    seen.add((hi, lang, tgt))
                    records.append(
                        {
                            "src_lang": "hin_Deva",
                            "tgt_lang": lang,
                            "src_text": hi,
                            "tgt_text": tgt,
                            "nipun_code": f"NIPUN-{p.get('goal', 'EC')}",
                            "grade": str(p.get("grade", 1)),
                        }
                    )

    out_dir = Path(__file__).resolve().parent / "data" / "processed"
    out_dir.mkdir(parents=True, exist_ok=True)
    n = len(records)
    for name, chunk in [("train.jsonl", records[: int(n * 0.8)]), ("val.jsonl", records[int(n * 0.8) : int(n * 0.9)]), ("test.jsonl", records[int(n * 0.9) :])]:
        with (out_dir / name).open("w", encoding="utf-8") as fh:
            for item in chunk:
                fh.write(json.dumps(item, ensure_ascii=False) + "\n")

    print(json.dumps({"pipeline": "01_build_tribal_fln_dataset", "total_pairs": n, "out_dir": str(out_dir)}, indent=2))


if __name__ == "__main__":
    main()
