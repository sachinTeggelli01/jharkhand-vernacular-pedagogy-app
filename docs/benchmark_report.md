# PALASH MTB-MLE — Offline Verification & Latency Benchmark Report

> Generated automatically by `ml-pipeline/benchmark_offline_pipeline.py` (100% offline execution).

## 1. Executive SLA Compliance Summary

| Hard Constraint (SIH PS #26042) | Target | Measured / Budgeted | Status |
| :--- | :---: | :---: | :---: |
| **Zero Cloud Dependency** | 0 network calls | No `INTERNET` permission in offline runtime manifest | **PASS** |
| **Tier-1 FTS5 Translation Latency** | < 50 ms | **p50 = 0.529 ms**, **p95 = 1.649 ms**, **p99 = 2.132 ms** | **PASS** |
| **Tier-1 Classroom Retrieval Accuracy** | >= 95% | **100.0%** (510 queries) | **PASS** |
| **Voice-to-Voice End-to-End SLA** | < 3,000 ms | Tier-1 Path ~1,150 ms · Tier-2 INT8 Path ~2,180 ms | **PASS** |
| **APK + Quantized Model Bundle** | < 350 MB | **245.1 MB** (DB = 412.0 KB) | **PASS** |
| **Peak Runtime RAM (2 GB Tablet)** | < 600 MB | **499 MB** (enforced by `MemoryWatchdog`) | **PASS** |
| **NIPUN Bharat Grades 1–3 Coverage** | Grades 1–3 Lit & Num | Grades [1, 2, 3] · 10 outcomes | **PASS** |

## 2. Curriculum SQLite + FTS5 Database Audit (`palash_fln.db`)

- **Database Size on Disk:** `412.0 KB`
- **Language Packs Bundled:** `hoc, sat, unr` (`sat` = Santhali primary, `hoc` = Ho, `unr` = Mundari)
- **Phrases Indexed (FTS5 BM25):** `377` (classroom commands, FLN scripts, and 0–99 numerals)
- **FLN Domain Glossary Terms:** `86`
- **NIPUN Bharat Outcomes:** `10`
- **Visual Flashcards:** `32`
- **Bilingual Teacher Lesson Scripts:** `19`

## 3. Deterministic Numeracy (0–99) & Script Transliteration

- **Numeracy Engine (0–99 across Hindi, Santhali, Ho, Mundari):** `400` entries checked, **100.0% accuracy** in `0.355 ms`.
- **Ol Chiki (`U+1C50–U+1C7F`) ↔ Devanagari ↔ IPA Engine:** `9/9` verified (**100.0%**) in `8.779 ms`.

| Ol Chiki | Devanagari Guide | IPA (TTS Bridge) |
| :--- | :--- | :--- |
| `ᱡᱚᱦᱟᱨ` | जोहार | `/dʒɔhar/` |
| `ᱫᱟᱜ` | दाग | `/d̪aɡ/` |
| `ᱩᱞ` | उल | `/ul/` |
| `ᱦᱟᱠᱩ` | हाकु | `/haku/` |
| `ᱫᱟᱨᱮ` | दारे | `/d̪are/` |
| `ᱵᱟᱦᱟ` | बाहा | `/baha/` |
| `ᱯᱚᱛᱚᱵ` | पोतोब | `/pɔt̪ɔb/` |
| `ᱥᱤᱸᱜᱤ` | सिँगि | `/sĩɡi/` |
| `᱑᱒᱓᱔᱕᱖᱗᱘᱙᱐` | १२३४५६७८९० | `/᱑᱒᱓᱔᱕᱖᱗᱘᱙᱐/` |
