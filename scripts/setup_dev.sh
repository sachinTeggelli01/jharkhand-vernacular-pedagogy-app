#!/usr/bin/env bash
set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$REPO_ROOT"

echo "[1/4] Compiling SQLite FTS5 NIPUN Bharat FLN Database (palash_fln.db)..."
PYTHONIOENCODING=utf-8 python3 ml-pipeline/build_curriculum_db.py

echo "[2/4] Packaging Model Manifest & Bundling NotoSansOlChiki-Regular.ttf..."
python3 ml-pipeline/prepare_asr_tts_models.py --generate-manifest --fetch-font

echo "[3/4] Running Automated Offline Pipeline Benchmark & Verifier..."
python3 ml-pipeline/benchmark_offline_pipeline.py

echo "[4/4] Inspecting Tier-2 IndicTrans2 INT8 ONNX Quantization Budget..."
python3 ml-pipeline/quantize_indictrans2_onnx.py --dry-run-budget

echo ""
echo "Bootstrap complete! Open 'android-app/' in Android Studio (JDK 17, MinSDK 28)."
