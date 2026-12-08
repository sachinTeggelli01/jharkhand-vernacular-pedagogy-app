"""
SIH 2026 PS #26042 — Step 03: Export Shared-Weight ONNX & Dynamic INT8 Quantization
(<= 145 MB NMT bundle, <= 420 MB total mobile RAM ceiling).
"""

from __future__ import annotations

import sys
from export_onnx_quantize import main

if __name__ == "__main__":
    if len(sys.argv) == 1:
        sys.argv.append("--dry-run-budget")
    main()
