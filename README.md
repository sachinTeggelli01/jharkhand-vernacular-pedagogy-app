# Learn in Your Own Language — Jharkhand Tribal & Vernacular Edition

**100% Offline, Zero-Server, Zero-API-Key Vernacular Pedagogy, Real-Time Translation, Textbook OCR & Interactive Worksheet Suite**  
Built for Indian primary school children (Grades 1–5) and rural teachers in Jharkhand (**Santali**, **Ho**, **Mundari**) and across India (**Hindi**, **English**, **Marathi**, **Bengali**, **Gujarati**, **Tamil**, **Telugu**, **Kannada**, **Urdu**).

---

## Highlights

### 1. 100% Offline Android App (`android-app/` — `com.teamlearner.vernacularapp`)
- **Jharkhand Tribal Offline Engine (Zero Downloads Needed):**
  - **Santali (`sat`)** — Dual Script: **Ol Chiki (`ᱥᱟᱱᱛᱟᱲᱤ`)** + **Devanagari (`संताली`)** + Roman phonetics
  - **Ho (`hoc`)** — Dual Script: **Warang Citi (`𑢹𑣉𑣉`)** + **Devanagari (`हो`)** + Roman phonetics
  - **Mundari (`unr`)** — **Devanagari (`मुंडारी`)** + Roman phonetics
  - Powered by a seeded Room SQLite dataset of **373 primary-school Munda concepts** (`jharkhand_lexicon.json`), **50 daily classroom phrases** (`jharkhand_phrases.json`), and **8 Jharkhand thematic packs** (`jharkhand_packs.json`).
- **12-Language Universal Offline Translator (`UniversalOfflineTranslator`):**
  - Direct offline translation among Santali / Ho / Mundari / Hindi / English.
  - Automatic offline pivot routing (e.g. Marathi / Tamil → Hindi → Santali / Ho / Mundari).
  - On-device **Google ML Kit Translate (`17.0.3`)** + **391-term cold-start glossary** (`offline_dictionary.json`) for 9 major Indian & English languages + built-in **Offline Language Pack Manager**.
- **Any-Language Offline Cross-Lingual Worksheet Engine (`OfflineWorksheetEngine`):**
  - 4 kid-friendly input modes: **1-Tap Visual Topic Chips**, **Type/Paste**, **Offline Voice Input**, and **CameraX + ML Kit Textbook OCR** (Latin + Devanagari).
  - Generates interactive **Lesson Card**, **Emoji Picture-Word Bridge**, **MCQs**, **Tap-to-Fill Blanks**, **Tap-to-Connect Match Pairs**, **True/False**, and **Grapheme-Safe Word Builder** + **Confetti Star Celebration**.
- **Offline Tribal Voice Playback (`OfflineTtsManager`):**
  - Routes Devanagari phonetic spellings of Santali, Ho, and Mundari cleanly into Android's offline `hi-IN` TTS engine with Kid Speed Toggle (`🐢 Slow 0.72x` vs `🐇 Normal 0.95x`) and optional `assets/audio/{lang}_{concept_id}.mp3` clip support.
- **Village Wordbook / Teacher Dictionary Studio (`VillageWordbookScreen`):**
  - Teachers in Teacher Mode (hold 1.5s to unlock) can add/edit local block dialect words (Dumka, Chaibasa, Khunti, Gumla) in Room DB — immediately picked up by both the translator and worksheet generator.
- **Native A4 Printable PDF Export (`OfflinePdfExporter`):**
  - Uses Android `PdfDocument` + `StaticLayout` + `FileProvider` with optional Teacher Answer Key page.

### 2. Additional Project Modules
- **`backend/`** — Optional FastAPI reference service (Pydantic v2, SQLAlchemy/SQLite, cross-lingual worksheet & translation endpoints).
- **`ml-pipeline/`** — Offline curriculum SQLite compiler, Ol Chiki transliterator, INT8 ONNX quantization scripts & latency benchmarks.
- **`simulator/`** — Interactive classroom web simulator prototype.
- **`tests/`** — Automated `pytest` validation suite.
- **`docs/`** — System architecture, NIPUN Bharat FLN mapping, demo scripts & benchmark reports.

---

## Docker Deployment (GitHub Container Registry)

Run both the **FastAPI Vernacular Pedagogy Backend** (`http://localhost:8000/docs`) and the **100% Offline Jharkhand Classroom Simulator** (`http://localhost:8765`) in a single container:

```bash
docker pull ghcr.io/sachinteggelli01/jharkhand-vernacular-pedagogy-app:latest
docker run -p 8000:8000 -p 8765:8765 ghcr.io/sachinteggelli01/jharkhand-vernacular-pedagogy-app:latest
```

Or launch as separate services using Docker Compose:

```bash
docker compose up --build
```

---

## Building the Android App

Requirements: **JDK 17**, **Android Studio Ladybug+** (or Gradle wrapper with Android SDK 34).

```bash
cd android-app
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

### Optional Tribal Fonts (Zero-Tofu Native Script Support)
To render Ol Chiki (`ᱥᱟᱱᱛᱟᱲᱤ`) and Warang Citi (`𑢹𑣉𑣉`) on older Android devices that lack system tribal fonts, drop Google Noto font files into `android-app/app/src/main/res/font/`:
- `noto_sans_ol_chiki.ttf`
- `noto_sans_warang_citi.ttf`
- `noto_sans_devanagari.ttf`

`TribalFontHelper` loads them automatically if present and falls back cleanly to system fonts (with Devanagari always toggleable in 1 tap).
