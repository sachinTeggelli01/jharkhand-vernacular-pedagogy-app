"""
SIH 2026 PS #26042 — Step 02: LoRA Fine-Tune IndicTrans2 (r=16, alpha=32)
on Jharkhand PALASH MTB-MLE FLN Corpora (Hindi <-> Santhali, Mundari, Ho).
"""

from __future__ import annotations

import sys
from train_lora_indictrans2 import main

if __name__ == "__main__":
    if len(sys.argv) == 1:
        sys.argv.append("--dry-run")
    main()
