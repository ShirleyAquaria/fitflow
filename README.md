# FitFlow 🦞

A minimal, amiable fitness routine timer app for Android.

## Overview

FitFlow lets you import custom fitness routines and follow along with timed movements, rest periods, audio cues, and media (images/GIFs/videos).

## Features

- **Import routines** via `.routine` files (ZIP format)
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
│   │   │   │   └── RoutineRepository.kt
│   │   │   ├── ui/
│   │   │   │   ├── screens/       # Compose screens
│   │   │   │   └── theme/         # Theme, colors, typography
│   │   │   ├── util/
│   │   │   │   └── RoutineImporter.kt
│   │   │   └── MainActivity.kt
│   │   └── res/                   # Resources
│   └── build.gradle.kts
├── build.gradle.kts
└── settings.gradle.kts
```

## .routine File Format

A `.routine` file is a ZIP archive with this structure:

```
my-routine.routine/
├── manifest.json
└── media/
    ├── pushups.gif
    ├── plank.png
    └── rest-timer.mp4
```

### manifest.json

```json
{
  "version": "1.0",
  "routine": {
    "id": "unique-uuid",
    "name": "Upper Body Strength",
    "description": "Quick upper body workout",
    "createdAt": 1234567890,
    "updatedAt": 1234567890,
    "coverMediaPath": "media/cover.png",
    "sessions": [
      {
        "id": "session-uuid",
        "type": "movement",
        "name": "Push-ups",
        "duration": null,
        "restAfter": 30,
        "mediaPath": "media/pushups.gif",
        "mediaType": "gif",
        "audioLabel": "Push-ups",
        "order": 0
      },
      {
        "id": "session-uuid-2",
        "type": "movement",
        "name": "Plank",
        "duration": 60,
        "restAfter": 45,
        "mediaPath": "media/plank.png",
        "mediaType": "image",
        "audioLabel": "Hold the plank",
        "order": 1
      }
    ]
  }
}
```

### Session Fields

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `id` | string | Yes | Unique session ID |
| `type` | string | Yes | `"movement"` or `"rest"` |
| `name` | string | Yes | Display name |
| `duration` | int\|null | Yes | Seconds (null = no timer, manual skip) |
| `restAfter` | int | Yes | Rest period after this session (seconds) |
| `mediaPath` | string\|null | No | Relative path to media file |
| `mediaType` | string\|null | No | `"image"`, `"gif"`, or `"video"` |
| `audioLabel` | string | Yes | Text for TTS announcement |
| `order` | int | Yes | Session order (0-indexed) |

## Building

1. Open in Android Studio
2. **If you get Gradle errors:**
   - Go to **File → Invalidate Caches → Invalidate and Restart**
   - Or run: `./gradlew --stop` then re-sync
3. Sync Gradle (File → Sync Project with Gradle Files)
4. Build & run

```bash
# Stop all Gradle daemons (if needed)
./gradlew --stop

# Build debug APK
./gradlew assembleDebug
```

## Creating Routines

### Option 1: Ask the AI (Recommended)

In Discord, tell the AI what routine you want:

> "Create a routine: 5 push-ups, 30s rest, 1 min plank, repeat 3 rounds"

The AI will generate the JSON and help you package it.

### Option 2: Manual

1. Create `manifest.json` with the structure above
2. Add media files to `media/` folder
3. ZIP everything and rename to `.routine`

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose
- **Database:** Room (SQLite)
- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** 34 (Android 14)

## Phase 1 & 2 Status

✅ Project structure  
✅ Data models  
✅ Room database  
✅ `.routine` import (ZIP)  
✅ Routine list screen  
✅ Workout screen with timer  
✅ TTS for movement names  
✅ Manual skip/navigation  
✅ **Media display** (Coil for images/GIFs, ExoPlayer for video)  

## UI Redesign (Based on HTML Reference)

✅ **Home Screen** — Hero cards (16:9), gradient overlays, floating play buttons  
✅ **Progress Bar** — Fixed top bar with % complete  
✅ **Active Movement Screen** — Large media card (4:3), form preview badge, instructions  
✅ **Rest Screen** — Large timer, "Take a breath" messaging, Skip Rest button  
✅ **Next Up Preview** — Card showing next movement with thumbnail, duration, round info  
✅ **Completion Screen** — Celebration UI with done button  
✅ **Routine Preview Dialog** — Movement sequence list before starting  

## Next Phases

**Phase 3:** Console (functional HTML for routine creation)  
**Phase 4:** Polish (animations, haptics, workout history)

---

Built with 🦞 by Lobster
