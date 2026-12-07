# PALASH MTB-MLE — 3-Minute SIH Grand Finale Demo Video Script

- **Problem Statement:** SIH 2026 PS #26042 — *AI-Powered Vernacular Pedagogy and Real-Time Translation Tool for Mother Tongue-Based Primary Education* (Govt. of Jharkhand – PALASH MTB-MLE)
- **Team:** Team Learner (Lead: Sachin Teggelli · Guide: Prof. Pawan Kumar · MIT Vishwaprayag University)
- **Total Runtime:** **180 seconds (3:00 exact)**
- **Demo Device Setup:** Android 9+ 2 GB RAM tablet with **Airplane Mode ON** (visible airplane icon in status bar from second 0:00!).

---

## [0:00 – 0:25] Hook & The Offline Reality Check (25s)
- **Visual:** Show rural Jharkhand primary classroom visual, then pan directly to the tablet status bar: **Airplane Mode ON, Wi-Fi OFF, Mobile Data OFF**. Open `PALASH MTB-MLE` showing the green **`100% OFFLINE`** lock pill.
- **Narration:**
  > *"Namaste Judges! In tribal-belt primary schools of Jharkhand, Hindi-medium teachers teach Grade 1 to 3 Santhali, Ho, and Mundari children—often with zero mobile connectivity and ₹6,000 2 GB RAM tablets. Earlier cloud prototypes failed the moment the internet dropped. Today, Team Learner presents **PALASH MTB-MLE**: a **100% offline** Edge-AI classroom companion whose Android manifest does not even request the `INTERNET` permission."*

## [0:25 – 1:15] Live Module A: Sub-3-Second Voice-to-Voice Translator (50s)
- **Visual:** Stay on Screen 1 (**Live Classroom Translator**).
  1. Tap **"अपनी किताब खोलो"** quick classroom command → Output renders instantly in crisp **Ol Chiki (`ᱟᱯᱮᱭᱟᱜ ᱯᱚᱛᱚᱵ ᱡᱷᱤᱡᱽ ᱯᱮ`)** + **Devanagari phonetic guide (`आपेयाग पोतोब झिज पे`)** and speaks aloud! Zoom in on the green latency badge: **`Tier 1 • FTS5` · NMT: 2 ms · Total < 350 ms**.
  2. Type **`4 + 5`** and hit Translate → Deterministic FLN numeracy engine composes **`ᱯᱩᱱ ᱟᱨ ᱢᱚᱬᱮ ᱥᱮᱞᱮᱫ ᱠᱟᱛᱮ ᱟᱨᱮ (᱙) ᱦᱩᱭᱩᱜ-ᱟ`** in < 3 ms and speaks aloud!
  3. Tap the **Push-to-Talk Microphone**, speak a Hindi classroom instruction, show the live RMS VAD waveform bar, and show the live **ASR | NMT | TTS** millisecond breakdown badge staying strictly green **< 3,000 ms**.
  4. Open the top-bar **Language Pack Dropdown** and switch from **Santhali (`ᱥᱟᱱᱛᱟᱲᱤ`)** to **Ho (`हो`)** and **Mundari (`मुंडारी`)** — tap **"बैठ जाओ"** to prove instant modular plug-and-play!
- **Narration:**
  > *"Our two-tier offline engine combines a sub-millisecond SQLite FTS5 BM25 fast-path for 80%+ classroom commands and 0–99 numeracy with an ONNX Runtime INT8 quantized IndicTrans2 fallback for open-ended dialogue—bridged via Ol Chiki to Devanagari phonetics so non-native teachers can both read and play clear Santhali speech in well under 3 seconds. Switching to Ho or Mundari takes one tap."*

## [1:15 – 1:55] Live Module B1: NIPUN Bharat FLN Studio & 3D Flashcards (40s)
- **Visual:** Switch to Bottom Tab 2 (**FLN Studio**).
  1. Show official NIPUN Bharat Grades 1–3 outcomes (`FLN-L1.1` through `FLN-N3.1`). Expand **`FLN-N1.2` (Addition/Subtraction)** and tap the speaker icon on a teacher lesson script.
  2. Switch to **Flashcard Deck**. Show the crisp vector illustration of **Mango (`ᱩᱞ` / उल)** and **Palash Flower (`ᱢᱩᱨᱩᱫ ᱵᱟᱦᱟ`)**. Tap the card for the smooth **3D flip** revealing Hindi + bilingual classroom sentence. Tap **Listen** and **Mark Done**, watching the mastery bar advance.
- **Narration:**
  > *"Every script and visual flashcard is strictly aligned to NIPUN Bharat FLN outcomes for Grades 1 to 3. All illustrations are lightweight Compose vector graphics—zero bloated images—paired with tap-to-play offline audio and mastery tracking."*

## [1:55 – 2:30] Live Module B2: One-Tap Offline Bilingual PDF Worksheet (35s)
- **Visual:** Switch to Bottom Tab 3 (**Worksheets**).
  1. Select **Grade 1 → `FLN-N1.1` (Counting 1–20)** or **`FLN-L1.1` (Ol Chiki Letter Tracing)**. Toggle Script Mode in the top bar (**Ol Chiki / Devanagari / Dual**).
  2. Tap **Generate Offline Bilingual PDF**.
  3. Within **< 200 ms**, scroll down to show the live A4 **Page 1 Student Worksheet** (bundled Google Noto Sans Ol Chiki font + visual counting dots / tracing boxes!) and **Page 2 Teacher Answer Key**. Tap **Print A4** / **Export PDF** to show zero-cloud local sharing.
- **Narration:**
  > *"With one tap, teachers generate print-ready A4 bilingual PDFs offline in under 200 milliseconds—with embedded Noto Sans Ol Chiki fonts so low-end Android 9 tablets never show broken boxes, complete with visual counting exercises and a Page-2 Teacher Answer Key."*

## [2:30 – 3:00] Live Module D: Judge Telemetry, Memory & Budget Proof (30s)
- **Visual:** Tap the **Speedometer Diagnostics Icon** in the top bar to open `DiagnosticsSheet`.
  1. Point to **Runtime RAM PSS Gauge** (well under **600 MB**).
  2. Point to **Offline Bundle Budget** (**244.5 MB < 350 MB**).
  3. Tap **Run 6x Benchmark** live → Show **100% < 3.0s SLA Pass Rate** with separated ASR / NMT / TTS averages, then tap **Export CSV Log**.
- **Narration:**
  > *"Finally, judges don't have to take our word for it: our built-in Module D Profiler proves live on-device that runtime memory stays well below 600 MB, the complete APK plus INT8 ONNX model bundle is 245 MB—under 350 MB—and every profiled utterance beats the 3-second SLA completely offline. Ready to empower Jharkhand's PALASH classrooms today. Johar—thank you!"*
