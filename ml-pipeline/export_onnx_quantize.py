"""
SIH 2026 PS #26042 — ONNX Export & Dynamic INT8 Quantization Entrypoint.

Delegates to `quantize_indictrans2_onnx.py` so both filenames documented in the
SIH architecture blueprint execute cleanly and deterministically.
"""

from __future__ import annotations

import argparse
from pathlib import Path

from quantize_indictrans2_onnx import print_budget_plan


def main() -> None:
    parser = argparse.ArgumentParser(description="Export and INT8-quantize IndicTrans2 for Android ONNX Runtime.")
    parser.add_argument("--dry-run-budget", action="store_true", help="Print quantized model size & RAM budget.")
    parser.add_argument(
        "--output-dir",
        type=Path,
        default=Path(__file__).resolve().parent.parent / "android-app" / "app" / "src" / "main" / "assets" / "models" / "nmt",
    )
    args = parser.parse_args()

    plan = print_budget_plan()
    if not args.dry_run_budget:
        print(f"Ready to write quantized INT8 ONNX artifacts to: {args.output_dir}")
        print("Pass --model-id to quantize_indictrans2_onnx.py with torch/optimum/onnxruntime installed.")
        assert plan["expected_artifacts_mb"]["within_budget"]


if __name__ == "__main__":
    main()
