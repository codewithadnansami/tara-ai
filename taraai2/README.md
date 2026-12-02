# Tara – AI Marketing Studio

**Tara – AI Marketing Studio** is a complete, fully functional, zero-API-cost Android application built with Kotlin and Jetpack Compose. It automates web scraping of course/educational websites, detects newly published or updated courses, and renders 4 distinct, high-resolution social media ad posters locally on the device canvas.

---

## 🌟 Key Features

1. **Website Scanner (Jsoup Engine)**
   - Scans public educational websites (e.g. `https://vidyothiniedutech.com/student`).
   - Downloads and parses HTML using multi-strategy extractions:
     - Open Graph metadata (`og:title`, `og:description`, `og:image`)
     - Schema.org JSON-LD (`Course`, `EducationalOccupationalProgram`)
     - Heading hierarchy (`<h1>`, `<h2>`) & HTML course cards
     - Price regex extraction (`₹`, `Rs`, `$`, `Free`)
     - Duration & instructor detection
   - Detects client-side JavaScript-rendered websites and reports dynamic rendering status gracefully.
   - Shows live progress: pages discovered, courses extracted, failed pages.

2. **New Course Detection System**
   - Stores extracted course data locally in Room Database.
   - Compares incoming course URLs and descriptions against existing records.
   - Marks new courses with a `NEW` badge and tracks scan history.

3. **4-Poster Generation Canvas Engine**
   - Generates 4 completely distinct professional advertising designs locally on device Canvas:
     - **Design 1: Premium Technology** (Dark navy backdrop, electric blue lighting, glowing circuit grid lines, scientific/tech particle nodes).
     - **Design 2: Modern Gradient** (Multi-stop linear gradient, diagonal geometric translucent stripes, soft floating circles, promotional badges).
     - **Design 3: Professional Corporate** (Clean slate/white editorial layout, dark corporate header band, double border frame, clear CTA).
     - **Design 4: Creative 3D** (Deep space navy, glassmorphic semi-transparent cards, 3D dual-gradient specular spheres, floating cubes).
   - High-resolution target rendering (1080 × 1350 for 4:5 portrait, 1080 × 1080 for 1:1 square, 1080 × 1920 for 9:16 story, 1920 × 1080 for 16:9 thumbnail).
   - Dynamic auto-scaling typography and text wrapping.

4. **Multi-Platform Aspect Ratio Support**
   - Instagram Feed (4:5) & Square (1:1) & Story (9:16)
   - Facebook Feed (4:5)
   - LinkedIn Feed (4:5)
   - WhatsApp Status (9:16) & Shareable Attachment (4:5)
   - YouTube Community (1:1) & Thumbnail (16:9)

5. **Poster Editor**
   - Real-time live editing of promotional headlines, main title, description, price, duration, and CTA text.
   - Switch design family art directions on the fly and re-render poster canvas in milliseconds.
   - Native Android image sharing via FileProvider.

6. **Daily Auto-Pilot Automation (WorkManager)**
   - Persistent background monitoring using Android `WorkManager`.
   - Automatic web scan, new course detection, poster generation, and local system notification posting.
   - Configurable modes: `NEW_COURSE_MODE`, `DAILY_MODE`, `ROTATION_MODE`, `CUSTOM_MODE`.
   - Complete execution history log table.

7. **Design Asset Library & Studio Settings**
   - Bundled gradients, solid colors, tech/science vector motifs, and logo management.
   - Institute profile setup (Academy Name, Website URL, WhatsApp/Contact info).

---

## 🏗 Architecture & Tech Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose & Material 3
- **Local Persistence:** Room Database (SQLite)
- **Scraper Engine:** Jsoup HTML Parser & JSON-LD Parser
- **Graphics & Rendering:** Android Canvas, Paint, LinearGradient, RadialGradient, Path
- **Background Tasks:** Android WorkManager (`CoroutineWorker`)
- **Image Loading:** Coil Compose
- **Architecture Pattern:** Clean MVVM Architecture

```
com.adnan.tara
├── data/
│   ├── dao/
│   ├── database/
│   ├── entities/
│   └── repository/
├── domain/
│   └── models/
├── scanner/
│   ├── WebsiteScanner.kt
│   ├── CourseExtractor.kt
│   └── NewCourseDetector.kt
├── poster/
│   ├── PosterEngine.kt
│   ├── BackgroundEngine.kt
│   ├── TypographyEngine.kt
│   ├── AssetManager.kt
│   └── PosterRenderer.kt
├── automation/
│   ├── DailyWorker.kt
│   └── AutomationScheduler.kt
├── ui/
│   ├── dashboard/
│   ├── scanner/
│   ├── courses/
│   ├── generator/
│   ├── editor/
│   ├── gallery/
│   ├── assets/
│   ├── autopilot/
│   ├── settings/
│   ├── components/
│   └── theme/
└── MainActivity.kt
```

---

## 🚀 How to Run the App

1. Open **Android Studio** (2024.1+ or newer).
2. Select **Open** and choose the project directory `taraai2`.
3. Wait for Gradle Sync to complete.
4. Select an Android device or emulator running **Android 8.0 (API 26)** or higher.
5. Click **Run (`Shift + F10`)**.
