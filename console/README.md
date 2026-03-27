# FitFlow Console

Web-based routine creator for FitFlow Android app.

## Features

- ✅ Create routines with movements + rest periods
- ✅ Add media (images/GIFs/videos) to movements
- ✅ Real-time preview
- ✅ Export to `.routine` format (ZIP)
- ✅ Import existing routines to edit
- ✅ Drag-and-drop reordering
- ✅ TTS audio label configuration

## Usage

### 1. Open the Console

**Option A: Local file**
```bash
open /Users/lobsterrrr/Documents/Projects/FitFlow/console/index.html
```

**Option B: Simple HTTP server** (recommended for media upload)
```bash
cd /Users/lobsterrrr/Documents/Projects/FitFlow/console
python3 -m http.server 8000
```
Then open: http://localhost:8000

### 2. Create a Routine

1. **Enter routine info:**
   - Name (e.g., "Energy Boost HIIT")
   - Description

2. **Add sessions:**
   - Click "Add Session" button
   - Choose "Movement" or "Rest"
   - Fill in details:
     - Name
     - Duration (optional for movements)
     - Rest after
     - Audio label (what TTS will say)
     - Media (optional)

3. **Reorder sessions:**
   - Use up/down arrows
   - Sessions are numbered automatically

4. **Preview:**
   - See real-time preview on the right
   - Stats show total sessions, time, movements

### 3. Export

Click **"Export Routine"** → Downloads `.routine` file

The `.routine` file is a ZIP containing:
```
my-routine.routine/
├── manifest.json       # Routine structure
└── media/              # Attached media files
    ├── session-0-media.png
    └── session-2-media.gif
```

### 4. Import to Android App

**Transfer the `.routine` file to your phone:**
- Google Drive / Dropbox
- USB transfer
- Email to yourself
- Local network share

**In the FitFlow app:**
- The app currently has mock routines built-in
- To add import functionality, we'll need to add file picker support

## Example Routines

### Quick HIIT
```
Name: Energy Boost HIIT
Description: 20-minute high intensity workout

Sessions:
1. Squat Jumps - 45s, 15s rest
2. Burpees - 45s, 15s rest
3. Mountain Climbers - 45s, 30s rest
4. High Knees - 45s, 15s rest
5. Jumping Lunges - 45s, 0s rest
```

### Yoga Flow
```
Name: Morning Yoga Flow
Description: Gentle morning stretches

Sessions:
1. Sun Salutation A - 60s, 10s rest
2. Downward Dog - 45s, 10s rest
3. Warrior I Flow - 60s, 10s rest
4. Child's Pose - 45s, 10s rest
5. Seated Forward Fold - 60s, 0s rest
```

## Technical Details

### Dependencies
- **Tailwind CSS** (CDN) - Styling
- **JSZip** - ZIP file creation
- **FileSaver.js** - File download
- **Google Fonts** - Plus Jakarta Sans, Manrope
- **Material Symbols** - Icons

### File Format

**manifest.json structure:**
```json
{
  "version": "1.0",
  "routine": {
    "id": "unique-uuid",
    "name": "Routine Name",
    "description": "Description",
    "createdAt": 1234567890,
    "updatedAt": 1234567890,
    "coverMediaPath": null,
    "sessions": [
      {
        "id": "session-0",
        "type": "movement",
        "name": "Squat Jumps",
        "duration": 45,
        "restAfter": 15,
        "mediaPath": "media/session-0-media.png",
        "mediaType": "image",
        "audioLabel": "Squat Jumps",
        "order": 0
      }
    ]
  }
}
```

## Future Enhancements

- [ ] Direct Android app integration (WiFi transfer)
- [ ] Cloud sync (Google Drive, Dropbox)
- [ ] Routine sharing/community
- [ ] Template library
- [ ] Advanced media editing
- [ ] Workout analytics preview

---

**Built with 🦞 by Lobster**
