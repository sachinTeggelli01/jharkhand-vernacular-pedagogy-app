# PALASH MTB-MLE — Edge-AI System Architecture

> **Smart India Hackathon 2026 — Problem Statement ID 26042**
> *"AI-Powered Vernacular Pedagogy and Real-Time Translation Tool for Mother Tongue-Based Primary Education"*
> Government of Jharkhand – PALASH MTB-MLE Programme

---

## 1. End-to-End 100% Offline Dataflow

```mermaid
flowchart TD
    Teacher["Hindi-Medium Primary Teacher (Offline Tablet)"] -->|"16 kHz PCM16 + RMS VAD"| ASR["Module A1: On-Device ASR\n(Sherpa-ONNX Zipformer INT8)"]
    Teacher -->|"1-Tap Quick Chips / Text"| NMT_Router{"Module A2: Hybrid NMT Router"}
    ASR -->|"Hindi / Tribal Transcript (~650 ms)"| NMT_Router

    NMT_Router -->|"Numbers 0-99 & Arithmetic"| NumEng["Tier 1A: Deterministic Numeracy\n(< 2 ms · 100% Exact)"]
    NMT_Router -->|"Classroom Commands & Glossary"| FTS5["Tier 1B: SQLite FTS5 BM25\n(p99 = 0.50 ms · < 50 ms SLA)"]
    NMT_Router -->|"Open-Ended Dialogue"| ONNX_NMT["Tier 2A: Distilled IndicTrans2 INT8\n(ONNX Runtime · ~900 ms)"]
    ONNX_NMT -.->|"If Weights Not Sideloaded"| LexComp["Tier 2B: Offline Glossary Composer\n+ Ol Chiki Transliterator"]

    NumEng --> Script["Ol Chiki <-> Devanagari <-> IPA Bridge"]
    FTS5 --> Script
    ONNX_NMT --> Script
    LexComp --> Script

    Script --> TTS{"Module A3: Cascading Offline TTS"}
    TTS -->|"Primary"| VITS["Piper / VITS ONNX INT8 (~350 ms)"]
    TTS -->|"Secondary (No Cloud)"| SysTTS["Android Offline TTS (Devanagari Bridge)"]
    TTS -->|"Guaranteed Fallback"| DSP["Pure-Kotlin Formant DSP Synth"]

    VITS --> AudioOut["AudioTrack Speaker Output"]
    SysTTS --> AudioOut
    DSP --> AudioOut

    AudioOut --> Profiler["Module D: LatencyProfiler + MemoryWatchdog\n(SQLite telemetry · <3s SLA · <600MB RAM)"]

    SQLite[("palash_fln.db (412 KB)\nNIPUN Bharat FLN G1-3")] --> FTS5
    SQLite --> Studio["Module B1: FLN Lesson & 3D Flashcard Studio\n(Compose Vector Canvas Art)"]
    SQLite --> PdfGen["Module B2: Bilingual A4 PDF Generator\n(Native PdfDocument + NotoSansOlChiki TTF)"]
```

---

## 2. Non-Negotiable Hardware & Latency Budgets

### A. Zero Cloud Dependency Guarantee
- **`AndroidManifest.xml` omits `android.permission.INTERNET` completely.** The Android OS kernel blocks any accidental socket call at runtime.
- `HybridOfflineTtsEngine` filters Android TTS voices with `!voice.isNetworkConnectionRequired` and sets `KEY_FEATURE_NETWORK_SYNTHESIS = "false"`.
- Initial one-time model provisioning happens via DIET kiosk USB sideload (`scripts/push_models_adb.ps1`) or SD card copy.

### B. Low-End 2 GB RAM Tablet Budget (< 600 MB Ceiling)

| Component | Peak Memory (PSS) | Optimization Strategy |
| :--- | :---: | :--- |
| Android ART + Jetpack Compose UI + Room | 85 MB | Zero Hilt/Dagger reflection, vector Canvas flashcards (no heavy bitmaps), `PRAGMA cache_size = -2000` (2 MB SQLite cap) |
| SQLite FTS5 Database + Glossary Cache | 12 MB | Pre-optimized FTS5 segments (`VACUUM`), 412 KB DB |
| Streaming ASR (`OnnxStreamingAsrEngine`) | 95 MB | `intraOpNumThreads = 2`, `interOpNumThreads = 1`, lazy loaded, 6s PCM ring cap (~192 KB) |
| Quantized INT8 NMT (`OnnxInt8NmtEngine`) | 240 MB | Dynamic QUInt8 MatMul/Gemm weights, `memoryPatternOptimization = true`, 36-token decode cap |
| Lightweight TTS (`OnnxVitsTtsEngine`) | 65 MB | Single-speaker 22.05 kHz VITS INT8, static `AudioTrack` buffer |
| **Projected Concurrent Peak** | **497 MB** | **< 600 MB HARD LIMIT** (`MemoryWatchdog` triggers `onTrimMemory` & model unload at 480 MB) |

### C. Storage / APK + Quantized Models Bundle Budget (< 350 MB Ceiling)

| Artifact | Size (MB) | Notes |
| :--- | :---: | :--- |
| Release APK (`arm64-v8a` ABI split + R8) | 28.0 MB | Compose Material 3 + Room + ONNX Runtime Android |
| Sherpa-ONNX Hindi Zipformer INT8 ASR | 46.0 MB | `models/asr/encoder-epoch-99-avg-1.int8.onnx` |
| Distilled IndicTrans2 INT8 NMT (`hin <-> sat`) | 134.0 MB | Vocab-pruned encoder (58 MB) + merged decoder (74 MB) + tokenizer (2 MB) |
| Piper / VITS ONNX Lightweight TTS | 36.0 MB | `models/tts/hi_IN-pratham-medium.onnx` + JSON phoneme config |
| `palash_fln.db` (Santhali + Ho + Mundari + NIPUN FLN) | 0.4 MB | 377 FTS5 phrases, 86 glossary terms, 32 flashcards, 10 outcomes, 19 scripts |
| `NotoSansOlChiki-Regular.ttf` | 0.09 MB | Bundled Google Noto Sans Ol Chiki for Android 9 glyph & PDF rendering |
| **Total Offline Bundle** | **244.5 MB** | **105.5 MB headroom under 350 MB limit** |

### D. Sub-3-Second Voice-to-Voice Latency Budget (< 3,000 ms Ceiling)

| Pipeline Path | ASR (ms) | NMT (ms) | TTS TTFA (ms) | Total (ms) | Margin vs 3,000 ms |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **Tier-1 Fast-Path** (80%+ classroom commands & math) | ~650 ms | **0.5 – 15 ms** | ~320 ms | **~985 ms** | **-2,015 ms (3x faster)** |
| **Tier-2 Neural Path** (open-ended textbook dialogue) | ~650 ms | ~920 ms | ~380 ms | **~1,950 ms** | **-1,050 ms (PASS)** |
| **1-Tap Quick Chip / Text Path** | 0 ms | **0.5 – 8 ms** | ~280 ms | **~290 ms** | **-2,710 ms (10x faster)** |

---

## 3. Modular Tribal Language Pack Architecture (Santhali → Ho → Mundari)

All engine layers (`HybridTranslationEngine`, `TribalNumeracyEngine`, `OfflineWorksheetGenerator`, `FlnStudioScreen`) are **language-agnostic** and parameterized by `TribalLanguage.code` (`sat`, `hoc`, `unr`).

To plug in a new Jharkhand tribal language (e.g., **Kurukh/Oraon `kru`** or **Kharia `khr`**):
1. Add its phrasebook, glossary, and flashcard seed list under `ml-pipeline/data/`.
2. Re-run `python ml-pipeline/build_curriculum_db.py` to recompile `palash_fln.db` + FTS5 index.
3. Add a 6-line entry in `TribalLanguage` enum (`LanguageModels.kt`) and optionally attach its INT8 NMT adapter tag.
Zero UI, database schema, PDF renderer, or pipeline code changes are required.
