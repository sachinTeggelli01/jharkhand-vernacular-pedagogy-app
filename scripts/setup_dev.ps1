<#
.SYNOPSIS
  One-command Windows bootstrap for PALASH MTB-MLE (SIH 2026 PS #26042).
  Builds the pre-packaged SQLite FTS5 curriculum database, fetches the Ol Chiki TTF font,
  validates the <350 MB bundle budget, and runs the offline benchmark suite.
#>
$ErrorActionPreference = "Stop"
$RepoRoot = Split-Path -Parent $PSScriptRoot
Push-Location $RepoRoot

Write-Host "[1/4] Compiling SQLite FTS5 NIPUN Bharat FLN Database (palash_fln.db)..." -ForegroundColor Cyan
$env:PYTHONIOENCODING = "utf-8"
py ml-pipeline/build_curriculum_db.py

Write-Host "[2/4] Packaging Model Manifest & Bundling NotoSansOlChiki-Regular.ttf..." -ForegroundColor Cyan
py ml-pipeline/prepare_asr_tts_models.py --generate-manifest --fetch-font

Write-Host "[3/4] Running Automated Offline Pipeline Benchmark & Verifier..." -ForegroundColor Cyan
py ml-pipeline/benchmark_offline_pipeline.py

Write-Host "[4/4] Inspecting Tier-2 IndicTrans2 INT8 ONNX Quantization Budget..." -ForegroundColor Cyan
py ml-pipeline/quantize_indictrans2_onnx.py --dry-run-budget

Write-Host ""
Write-Host "Bootstrap complete! Open 'android-app/' in Android Studio (JDK 17, MinSDK 28)." -ForegroundColor Green
Write-Host "Optional: To export & INT8-quantize neural NMT weights, install ml-pipeline/requirements.txt and run quantize_indictrans2_onnx.py." -ForegroundColor Yellow
Pop-Location
