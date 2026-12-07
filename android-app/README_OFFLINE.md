# Learn in Your Own Language — 100% Offline Android App

Zero-server, zero-API-key vernacular learning, real-time offline translation, textbook camera OCR, and cross-lingual interactive worksheet Android app for Indian primary schools (Grades 1–5).

## 100% On-Device Stack
- **Package:** `com.teamlearner.vernacularapp` (`debug`: `com.teamlearner.vernacularapp.debug`)
- **UI:** Jetpack Compose (Material 3) — *"Storybook Play"* high-contrast classroom theme
- **On-Device Translation:** Google ML Kit Translate (`17.0.3`) across 9 Indian/English languages (`hi`, `mr`, `en`, `ta`, `te`, `kn`, `bn`, `gu`, `ur`) + 391-term cold-start `offline_dictionary.json`
- **On-Device Textbook Camera OCR:** CameraX (`1.4.0`) + ML Kit Latin & Devanagari Text Recognition (`16.0.1`)
- **Offline Worksheet Engine:** Deterministic `OfflineWorksheetEngine` + 8 ready-made curriculum packs (`offline_packs.json`) adapted across all 81 language pairs
- **Offline Voice:** Android `TextToSpeech` (Kid Speed Toggle: 🐢 Slow `0.75x` / 🐇 Normal `1.0x`) + offline `RecognizerIntent`
- **Local Persistence:** Room SQLite (`UserProfileEntity`, `TranslationEntity`, `WorksheetEntity`, `FlashcardEntity`)
- **Printable A4 PDF Export:** Native `PdfDocument` + `StaticLayout` with full Indic Unicode shaping & `FileProvider` sharing

## Build & Install (Windows PowerShell)
```powershell
$env:JAVA_HOME = "e:\workspace\projects\mini project\jdk17\jdk-17.0.12+7"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
Set-Location "e:\workspace\projects\mini project\android-app"
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --no-daemon
```
APK Output: `app/build/outputs/apk/debug/app-debug.apk`

## Airplane-Mode Verification Checklist
1. Open the app once and complete the **Vidya Onboarding Dialog** (name, avatar, class, Textbook Language → Mother Tongue).
2. *(Optional, one-time on Wi-Fi/data)* Open **Saved → 📦 Packs** and tap **Get** on Hindi, Marathi, or any target languages (~30 MB each) for full-sentence on-device ML Kit neural translation.
3. **Turn ON Airplane Mode** (disable Wi-Fi and Mobile Data completely).
4. **Test 1 — Bundled Offline Packs:** From **Learn**, tap **Plants** or **Water Cycle** → verify Lesson Card, Word Bridge, MCQs, Fill-in-the-Blanks, Match Pairs, True/False, and Word Scramble all load and grade with star rewards.
5. **Test 2 — Any-Language Custom Worksheet:** In **Sheets**, type or paste any Hindi/Marathi/English/Tamil paragraph → pick any target language → tap **Create Bilingual Worksheet** → play, toggle **Bilingual / Target Only / Source Only**, and tap **A4 PDF** to verify offline Unicode PDF export.
6. **Test 3 — Offline Camera OCR:** Tap **Scan Textbook** → snap any printed Hindi, Marathi, or English page (or pick a gallery photo) → verify offline extraction and 1-tap handoff to **Make Bilingual Worksheet** or **Translate & Listen**.
7. **Test 4 — Offline Voice & Flashcards:** In **Speak**, tap Quick Phrases and toggle `🐢 Slow 0.75x` vs `🐇 Normal 1.0x`; in **Flashcards**, flip cards and mark **I Know This!** (+2 ⭐).
