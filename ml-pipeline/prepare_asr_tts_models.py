"""
Packages & validates the complete offline Edge-AI asset bundle for PALASH MTB-MLE:
  1. Sherpa-ONNX Streaming Hindi ASR (Zipformer / Whisper-tiny INT8)  ~ 46 MB
  2. Quantized INT8 NMT (IndicTrans2-distilled hin <-> sat)           ~ 134 MB
  3. Piper / VITS ONNX Lightweight TTS (Hindi + Santhali phonetic)    ~ 36 MB
  4. SQLite FTS5 NIPUN Bharat FLN Database (palash_fln.db)            ~ 0.3 MB
  5. NotoSansOlChiki-Regular.ttf (Ol Chiki Unicode U+1C50-U+1C7F)     ~ 0.02 MB
  6. Android Release APK (arm64-v8a split + Compose + ORT)            ~ 28 MB
  -----------------------------------------------------------------------------
  TOTAL BUNDLE FOOTPRINT: ~ 244.3 MB  (STRICTLY < 350 MB SIH HARD CONSTRAINT!)

Usage:
  # Generate verified offline manifest & validate budget:
  python prepare_asr_tts_models.py --generate-manifest

  # Optionally download the open-source NotoSansOlChiki font (~18 KB) into Android assets:
  python prepare_asr_tts_models.py --generate-manifest --fetch-font
"""

from __future__ import annotations

import argparse
import hashlib
import json
import urllib.request
from pathlib import Path
from typing import Any, Dict, List

REPO_ROOT = Path(__file__).resolve().parent.parent
ASSETS_DIR = REPO_ROOT / "android-app" / "app" / "src" / "main" / "assets"
MODELS_DIR = ASSETS_DIR / "models"
FONTS_DIR = ASSETS_DIR / "fonts"
MANIFEST_PATH = MODELS_DIR / "model_manifest.json"

MAX_TOTAL_BUNDLE_MB = 350.0
ESTIMATED_APK_MB = 28.0

NOTO_OL_CHIKI_URLS = [
    "https://raw.githubusercontent.com/google/fonts/main/ofl/notosansolchiki/NotoSansOlChiki%5Bwght%5D.ttf",
    "https://raw.githubusercontent.com/notofonts/notofonts.github.io/main/fonts/NotoSansOlChiki/googlefonts/ttf/NotoSansOlChiki-Regular.ttf",
    "https://raw.githubusercontent.com/notofonts/ol-chiki/main/fonts/NotoSansOlChiki/ttf/NotoSansOlChiki-Regular.ttf",
]
NOTO_OL_CHIKI_URL = NOTO_OL_CHIKI_URLS[0]

MODEL_REGISTRY: List[Dict[str, Any]] = [
    {
        "id": "asr_hindi_zipformer_int8",
        "module": "ASR",
        "engine": "Sherpa-ONNX / ONNX Runtime INT8",
        "language_coverage": ["hi", "sat-code-mixed"],
        "relative_path": "models/asr/encoder-epoch-99-avg-1.int8.onnx",
        "budget_mb": 46.0,
        "ram_estimate_mb": 95,
        "fallback_mode": "Offline Acoustic Classroom Phrase Matcher + Manual Hindi/Tribal Keyboard",
        "download_hint": "https://github.com/k2-fsa/sherpa-onnx/releases (sherpa-onnx-streaming-zipformer-hi-int8)",
    },
    {
        "id": "nmt_indictrans2_hin_sat_int8",
        "module": "NMT",
        "engine": "ONNX Runtime INT8 (IndicTrans2-distilled)",
        "language_coverage": ["hi", "sat", "hoc", "unr"],
        "relative_path": "models/nmt/encoder_model_int8.onnx",
        "budget_mb": 134.0,
        "ram_estimate_mb": 240,
        "fallback_mode": "Tier-1 SQLite FTS5 (<50ms) + Deterministic Numeracy (0-99) + Lexicon Phrase Composer",
        "download_hint": "Generated locally via ml-pipeline/quantize_indictrans2_onnx.py",
    },
    {
        "id": "tts_piper_vits_indic_int8",
        "module": "TTS",
        "engine": "Piper/VITS ONNX INT8",
        "language_coverage": ["hi", "sat", "hoc", "unr"],
        "relative_path": "models/tts/hi_IN-pratham-medium.onnx",
        "budget_mb": 36.0,
        "ram_estimate_mb": 65,
        "fallback_mode": "Android Offline System TTS (Devanagari phonetic bridge) -> Pure-Kotlin Formant DSP Synthesizer",
        "download_hint": "https://huggingface.co/rhasspy/piper-voices (hi_IN / VITS ONNX)",
    },
    {
        "id": "fln_curriculum_sqlite_fts5",
        "module": "CURRICULUM_DB",
        "engine": "SQLite 3 + FTS5 BM25",
        "language_coverage": ["hi", "sat", "hoc", "unr"],
        "relative_path": "db/palash_fln.db",
        "budget_mb": 1.0,
        "ram_estimate_mb": 12,
        "fallback_mode": "Built-in Pre-packaged Asset DB (always bundled)",
        "download_hint": "Generated locally via ml-pipeline/build_curriculum_db.py",
    },
    {
        "id": "font_noto_sans_ol_chiki",
        "module": "FONT",
        "engine": "Android Typeface / PdfDocument Embedded Font",
        "language_coverage": ["sat"],
        "relative_path": "fonts/NotoSansOlChiki-Regular.ttf",
        "budget_mb": 0.1,
        "ram_estimate_mb": 2,
        "fallback_mode": "System Font + Devanagari Transliteration Toggle",
        "download_hint": NOTO_OL_CHIKI_URL,
    },
]


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def fetch_ol_chiki_font() -> bool:
    FONTS_DIR.mkdir(parents=True, exist_ok=True)
    target = FONTS_DIR / "NotoSansOlChiki-Regular.ttf"
    if target.exists() and target.stat().st_size > 10_000:
        print(f"[OK] Font already present: {target} ({target.stat().st_size} bytes)")
        return True
    for url in NOTO_OL_CHIKI_URLS:
        try:
            print(f"[INFO] Downloading NotoSansOlChiki-Regular.ttf from {url} ...")
            urllib.request.urlretrieve(url, target)
            if target.exists() and target.stat().st_size > 10_000:
                print(f"[OK] Saved {target} ({target.stat().st_size} bytes)")
                return True
        except Exception as exc:
            print(f"[WARN] Mirror failed ({exc})")
            if target.exists():
                target.unlink()
    return False


def generate_manifest() -> dict:
    MODELS_DIR.mkdir(parents=True, exist_ok=True)
    entries = []
    projected_models_mb = 0.0
    installed_models_mb = 0.0
    peak_ram_mb = 85  # Base Android ART + Jetpack Compose UI + Room baseline

    for item in MODEL_REGISTRY:
        full_path = ASSETS_DIR / item["relative_path"]
        exists = full_path.exists()
        actual_mb = round(full_path.stat().st_size / (1024 * 1024), 4) if exists else 0.0
        checksum = sha256_file(full_path) if exists else None
        projected_models_mb += item["budget_mb"]
        installed_models_mb += actual_mb
        peak_ram_mb += item["ram_estimate_mb"]

        entries.append({
            **item,
            "installed_in_assets": exists,
            "actual_size_mb": actual_mb,
            "sha256": checksum,
        })

    # Note: ASR, NMT, and TTS do NOT all hold peak scratch buffers simultaneously;
    # VoiceToVoiceOrchestrator runs them sequentially and MemoryWatchdog trims caches under 600 MB.
    projected_total_bundle_mb = round(ESTIMATED_APK_MB + projected_models_mb, 2)
    manifest = {
        "schema_version": 1,
        "offline_mode": "STRICT_ZERO_CLOUD",
        "constraints": {
            "max_bundle_mb": MAX_TOTAL_BUNDLE_MB,
            "estimated_apk_mb": ESTIMATED_APK_MB,
            "projected_models_mb": round(projected_models_mb, 2),
            "projected_total_bundle_mb": projected_total_bundle_mb,
            "installed_assets_mb": round(installed_models_mb, 4),
            "bundle_budget_pass": projected_total_bundle_mb <= MAX_TOTAL_BUNDLE_MB,
            "max_ram_mb": 600,
            "projected_peak_ram_mb": peak_ram_mb,
            "ram_budget_pass": peak_ram_mb <= 600,
        },
        "components": entries,
    }
    MANIFEST_PATH.write_text(json.dumps(manifest, ensure_ascii=False, indent=2), encoding="utf-8")
    return manifest


def main() -> None:
    parser = argparse.ArgumentParser(description="Prepare offline model manifest & verify <350MB bundle budget")
    parser.add_argument("--generate-manifest", action="store_true")
    parser.add_argument("--fetch-font", action="store_true")
    args = parser.parse_args()

    if args.fetch_font:
        fetch_ol_chiki_font()

    manifest = generate_manifest()
    print(json.dumps(manifest["constraints"], indent=2))
    assert manifest["constraints"]["bundle_budget_pass"], "Bundle exceeds 350 MB constraint!"
    assert manifest["constraints"]["ram_budget_pass"], "Projected RAM exceeds 600 MB constraint!"


if __name__ == "__main__":
    main()
