# Grama Waste Tracker

A Smart Waste Collection Android App for Rural Areas — built with Kotlin + Jetpack Compose.
**Zero API keys required.** Works out of the box.

## Features

- **Live Map** — Real-time OpenStreetMap view of the collection tractor with smooth marker animation
- **Arrival Alert** — Proximity-based notifications when tractor is active
- **Blackspot Report** — Report illegal dumping with camera photo + GPS coordinates (saved locally)
- **Waste Guide** — Visual guide for Dry/Wet waste segregation with examples
- **Admin Panel** — Map with blackspot pins + report cards to manage (mark resolved)
- **Kannada Support** — Full UI available in Kannada language
- **No API Keys** — Uses free OpenStreetMap tiles and local storage

## Tech Stack

- **Language:** Kotlin 2.0.21
- **UI:** Jetpack Compose + Material 3
- **Maps:** OSMDroid (OpenStreetMap, free tiles, no API key)
- **Storage:** SharedPreferences (JSON) + local file system
- **Location:** Fused Location Provider (Google Play Services)
- **Navigation:** Jetpack Navigation Compose
- **Images:** Coil (photo loading)

## Setup Instructions

### 1. Clone & Open

1. Clone this repository
2. Open in Android Studio (Hedgehog or later)
3. Wait for Gradle sync to complete

### 2. Run

1. Connect a device or start an emulator (with Google Play Services and internet)
2. Click **Run** (or `./gradlew installDebug`)

**That's it. No API keys, no Firebase project, no configuration needed.**

## How It Works

### Tracking Flow (Tractor Driver)
1. Tap **Start Tracking** on the Live Map screen
2. The foreground service broadcasts the device's GPS to local storage every 10s
3. All app screens see the tractor's position in real-time
4. The tractor icon animates smoothly on the map
5. Tap **Stop Tracking** to end the session

### Resident Flow
1. Open the app → Live Map shows the tractor's real-time position on OpenStreetMap
2. When tracking is active, a notification confirms the tractor is on its route
3. Use **Waste Guide** to check segregation rules
4. Use **Blackspot** to report uncleared garbage with camera photo

### Admin Flow
1. Switch to **Admin** tab
2. View all blackspot reports on the map
3. Scroll through report cards with descriptions + timestamps
4. Tap **Mark as Resolved** to close reports

## Project Structure

```
com.example.gramawastetracker/
├── data/
│   ├── model/           # Data classes (TractorLocation, BlackspotReport, WasteGuideItem)
│   └── repository/
│       ├── AppRepository.kt        # SharedPreferences + local file storage (replaces Firebase)
│       └── LocationRepository.kt   # GPS location via FusedLocationProviderClient
├── service/
│   ├── TractorTrackingService.kt   # Foreground GPS service (no API keys needed)
│   ├── NotificationHelper.kt       # Notification channels
│   └── GeocoderHelper.kt           # Reverse geocoding (Android built-in)
├── ui/
│   ├── component/       # BottomNavBar
│   ├── screen/          # LiveMap, Blackspot, WasteGuide, AdminMap, Home
│   └── theme/           # Green color scheme, Material3 theme
├── util/
│   ├── MarkerAnimation.kt   # Smooth marker movement (Google Maps + OSMDroid)
│   └── ProximityHelper.kt   # Distance calculation
├── GramaWasteTrackerApp.kt
└── MainActivity.kt
```

## Data Storage

All data is stored locally on the device — no cloud services required:

| Data | Storage Method |
|---|---|
| Tractor Location | In-memory (lost when app stops) |
| Blackspot Reports | SharedPreferences as JSON |
| Blackspot Photos | `filesDir/blackspot_photos/` |

## Maps

Uses **OSMDroid** with **OpenStreetMap** tile servers:
- Tile source: `MAPNIK` (free, no API key)
- Supports pinch-to-zoom, compass, multi-touch
- Requires internet for tile loading (tiles cache locally)

## Permissions Required

- `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` — Map + tracking
- `ACCESS_BACKGROUND_LOCATION` — Background tracking (Android 10+)
- `CAMERA` — Blackspot photos
- `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_LOCATION` — Tracking service
- `POST_NOTIFICATIONS` — Arrival alerts (Android 13+)
- `INTERNET` — OpenStreetMap tile loading

## Requirements Fulfilled

- [x] Live map with real-time tractor location (OpenStreetMap, no API key)
- [x] Smooth marker animation (not jumpy)
- [x] Arrival alerts with notification
- [x] Blackspot reporting (photo + GPS) stored locally
- [x] Admin map with blackspot pins
- [x] Waste segregation guide (Dry/Wet)
- [x] Kannada language support
- [x] Clean Material 3 UI
- [x] **Zero API keys required**
