# 🎵 MusicApp - Modern Open & Offline Music Player for Android

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9+-7F52FF.svg?style=flat&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Android SDK](https://img.shields.io/badge/Min%20SDK-24-3DDC84.svg?style=flat&logo=android&logoColor=white)](https://developer.android.com)
[![Clean Architecture](https://img.shields.io/badge/Architecture-Clean%20%2B%20Multi--Module-blue.svg)](https://developer.android.com/topic/architecture)
[![Media3 ExoPlayer](https://img.shields.io/badge/Audio%20Engine-AndroidX%20Media3-orange.svg)](https://developer.android.com/media/media3)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

**MusicApp** is a modern, feature-rich online and offline music player app for Android. Built using modern **Clean Architecture** with a **Multi-Module** structure, it leverages the latest Android Jetpack libraries (**AndroidX Media3 ExoPlayer**, **Dagger Hilt**, **Ktor Client**, **ViewBinding**, **Paging 3**) to deliver a seamless and high-performance audio experience.

---

## 🚀 Modes & Key Features

### 🎧 1. Music Player Mode
The core feature of **MusicApp**, offering a high-fidelity audio playback experience with comprehensive controls:

- **Mini Player**: Stays pinned at the bottom of the screen, allowing users to control playback (Play/Pause, Next) while browsing other sections of the app.
- **Fullscreen Player Bottom Sheet**: Swipe or tap to reveal the full playback screen featuring:
  - Rotating Album Artwork / high-resolution cover art.
  - Interactive audio seekbar with precise duration tracking.
  - Complete playback controls: Play/Pause, Next, Previous, Shuffle, and Repeat mode.
- **Background Playback & Notification**: Keeps music playing when the app is minimized, screen is locked, or when switching to other apps via `MediaSessionService`.
- **Hardware Integration**: Fully compatible with Bluetooth headsets, system lock screen controls, and Android media notifications.

---

### 📋 2. Song Options Menu Mode
Quickly open a contextual bottom sheet via the 3-dots action button on any song:
- Add songs to **Liked Songs** / Favorites.
- Add songs to custom **Playlists**.
- View details for the corresponding Album or Artist.
- Share songs directly across platforms.

---

### 🔍 3. Discovery & Search Mode
- **Home Feed**: Browse curated playlists, new album releases, and top artists.
- **Instant Search**: Search across songs, artists, albums, and playlists seamlessly powered by AndroidX Paging 3.

---

### 📚 4. Library & History Mode
- **Personal Library**: Manage custom playlists, saved albums, and favorited songs.
- **Listening History**: Automatically tracks recently played tracks so you can easily rediscover your music.

---

### 🔐 5. Authentication & Account Mode
- **User Authentication**: Secure sign-in, sign-up, and session management.
- **User Profile**: Manage account details and music preferences.
- **Premium Subscription**: Explore and manage Premium plan options.

---

## 🏗️ Architecture & Multi-Module Setup

The codebase strictly adheres to **Clean Architecture** principles separated across independent **Gradle Modules**:

```
MusicApp/
├── app/                        # Main Application module (Navigation Host & DI Root)
├── core/                       # Shared Utilities, Base Classes, Custom Views, Theme
├── domain/                     # Pure Business Logic, Entities, Use Cases & Repository Interfaces
├── data/                       # Ktor API Services, Repository Implementations, Data Sources
└── feature-*/                  # Isolated Feature Modules
    ├── feature-auth/           # Authentication (Login / Register)
    ├── feature-home/           # Home Screen, Album, Artist Detail
    ├── feature-player/         # Music Service, Player Bottom Sheet, Song Options Menu
    ├── feature-search/         # Song & Artist Search
    ├── feature-library/        # Library & Playlist Management
    ├── feature-listeninghistory/# Recent Listening History
    ├── feature-premium/        # Premium Subscription UI
    ├── feature-profile/        # User Profile Management
    └── feature-settings/       # Application Settings
```

---

## ⚡ Performance & Audio Engine

- **Audio Engine**: Utilizes the latest **AndroidX Media3 ExoPlayer**, providing audio buffering optimizations, low latency playback transitions, and power efficiency.
- **Image & Memory Cache**: High-performance image loading and caching using Coil.
- **Asynchronous Execution**: Fully powered by **Kotlin Coroutines & Flow** to handle background I/O operations without blocking the UI thread.

---

## 🛠️ Tech Stack & Dependencies

| Category / Component | Technology / Library | License |
|---|---|---|
| **Audio Playback** | [AndroidX Media3 ExoPlayer](https://developer.android.com/media/media3) (MediaSession, Service) | Apache-2.0 |
| **Dependency Injection** | [Dagger Hilt](https://dagger.dev/hilt/) (via KSP) | Apache-2.0 |
| **Networking** | [Ktor Client](https://ktor.io/) (OkHttp Engine, Content Negotiation) | Apache-2.0 |
| **Image Loading** | [Coil](https://coil-kt.github.io/coil/) | Apache-2.0 |
| **Pagination** | [AndroidX Paging 3](https://developer.android.com/topic/libraries/architecture/paging/v3-overview) | Apache-2.0 |
| **UI Framework** | ViewBinding, Material Design 3, Jetpack Navigation | Apache-2.0 |

---

## 📋 System Requirements

To ensure optimal performance and background playback:
- **Operating System**: Android 7.0 (API level 24) or higher.
- **RAM**: Minimum 2 GB RAM (4 GB RAM recommended for background service performance).
- **Storage**: Minimum 100 MB free space for audio caching and images.

---

## 🔐 Privacy

**MusicApp** respects user privacy:
- No unauthorized collection of personal sensitive data.
- Auth tokens and listening history are stored securely on the device and encrypted backend endpoints.

---

## 📥 Download & Installation

Download the official APK release:
👉 **[GitHub Releases](https://github.com/dangscar/music_app_mobile/releases)**

### Build from Source:
```bash
# Clone the repository
git clone https://github.com/dangscar/music_app_mobile.git
cd music_app_mobile

# Build the Debug APK using Gradle
gradlew.bat app:assembleDebug   # On Windows
./gradlew app:assembleDebug     # On Linux / macOS
```

The compiled APK file will be available at:
`app/build/outputs/apk/debug/app-debug.apk`

---

## 🤝 Contribution & License

Contributions, bug reports, and pull requests are welcome!
This project is licensed under the **MIT License**.
