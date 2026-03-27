# FitFlow 🦞

A minimal, amiable fitness routine timer app for Android.

## Overview

FitFlow lets you follow along with pre-built fitness routines featuring timed movements, rest periods, audio cues, and media (images/GIFs/videos).

**Note:** This is the **player app** only. Routines are created via a separate console tool.

## Features

- **Pre-loaded routines** - 5 built-in workouts (HIIT, Yoga, Strength, Stretch, Recovery)
- **Timer engine** with movement + rest transitions
- **Audio cues** (TTS) for movement names
- **Media support** (PNG, GIF, Video) for each session
- **Manual navigation** (skip/previous)
- **Offline-first** (no sync needed)
- **Minimal, encouraging design** (KEEP-style)

## Project Structure

```
FitFlow/
├── app/
│   ├── src/main/
│   │   ├── java/com/lobster/fitflow/
│   │   │   ├── data/
│   │   │   │   ├── local/         # Room database
│   │   │   │   ├── model/         # Data models
│   │   │   │   ├── MockData.kt    # Built-in routines
│   │   │   │   └── RoutineRepository.kt
│   │   │   ├── ui/
│   │   │   │   ├── screens/       # Compose screens
│   │   │   │   └── theme/         # Theme, colors, typography
│   │   │   └── MainActivity.kt
│   │   └── res/                   # Resources
│   └── build.gradle.kts
├── build.gradle.kts
└── settings.gradle.kts
```

## Built-in Routines

1. **Energy Boost HIIT** - 20 mins, high intensity
2. **Morning Yoga Flow** - Gentle morning stretches
3. **Butt Shaping** - Lower body toning
4. **Stretch & Recovery** - Post-workout recovery
5. **Arch Strengthening** - Core and foot stability

## Building

1. Open in Android Studio
2. Sync Gradle
3. Build & run

```bash
./gradlew assembleDebug
```

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose
- **Database:** Room (SQLite)
- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** 34 (Android 14)

## UI Design

Based on HTML reference design with:
- Sage green color palette (`#4a655a`)
- Hero cards (16:9 aspect ratio)
- Progress bar during workouts
- Next Up preview during rest
- Large, clear typography

## Phase Status

### ✅ Phase 1 & 2: Core App + Media
- Project structure
- Data models
- Mock routines
- Room database
- Routine list screen (hero cards)
- Workout screen with timer
- TTS for movement names
- Manual skip/navigation
- Media display (Coil + ExoPlayer)

### ✅ UI Redesign: HTML Reference Match
- Home Screen — Hero cards (16:9), gradient overlays, floating play buttons
- Progress Bar — Fixed top bar with % complete
- Active Movement Screen — Large media card (4:3), form preview badge
- Rest Screen — Large timer, "Take a breath" messaging, Skip Rest button
- Next Up Preview — Card showing next movement
- Completion Screen — Celebration UI

### ⏳ Phase 3: Console (Separate Tool)
Web-based routine creator (not part of this app):
- Visual routine builder
- Drag-drop media upload
- Export to `.routine` format
- Sync to app (future)

### ⏳ Phase 4: Polish
- Custom fonts (Plus Jakarta Sans + Manrope)
- Animations (screen transitions)
- Haptic feedback
- Workout history
- Cover images for routines

---

Built with 🦞 by Lobster
