# Tunelist

[![CI](https://github.com/GnesnyDmitry/Playlist/actions/workflows/ci.yml/badge.svg)](https://github.com/GnesnyDmitry/Playlist/actions/workflows/ci.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9-7F52FF?logo=kotlin&logoColor=white)
![minSdk](https://img.shields.io/badge/minSdk-29-3DDC84?logo=android&logoColor=white)

An Android music app: search the iTunes catalog, play 30-second previews in a background service, keep favorites and build your own playlists, all stored offline in Room.

<p align="center">
  <img src="docs/search.png" width="23%" alt="Search results" />
  <img src="docs/player.png" width="23%" alt="Player" />
  <img src="docs/library.png" width="23%" alt="Favorites" />
  <img src="docs/settings.png" width="23%" alt="Settings" />
</p>

## Features

- Debounced search against the iTunes Search API, with search history and loading, empty and error states
- Player with a custom-drawn play/pause button, foreground service and notification
- Favorites and user playlists (create, edit, share, delete) persisted with Room
- Light/dark theme switch, English and Russian localization
- Mixed UI on purpose: Jetpack Compose screens next to View-based screens, migrated step by step

## Architecture

Clean-ish layering per feature (`ui` -> `presentation` -> `domain` <- `data`), with Koin wiring everything together.

```mermaid
flowchart LR
    UI["UI: Compose / Fragments"] --> VM["ViewModel (state flows)"]
    VM --> UC["Interactors (domain)"]
    UC --> REPO["Repository interfaces"]
    REPO --> NET["Retrofit: iTunes API"]
    REPO --> DB["Room: favorites and playlists"]
    REPO --> PREFS["SharedPreferences: history, theme"]
    VM -. playback commands .-> SVC["MediaService (foreground)"]
```

Package layout (`app/src/main/java/dev/gnesny/tunelist`):

| Package | Responsibility |
| --- | --- |
| `search`, `player`, `media`, `playlist`, `createplaylist`, `editplaylist`, `settings` | Feature slices, each with `ui`, `presentation`, `domain`, `data` as needed |
| `db` | Room databases, DAOs, entities, converters |
| `domain` | Shared models and interactors |
| `di` | Koin modules, one per feature |
| `util` | Extensions, debouncer, constants |

UI state is modelled as sealed interfaces (`SearchViewState`, `PlayerViewState`, `ResponseState`) and mapped to immutable UI models before reaching Compose.

## Tech stack

Kotlin, Coroutines and Flow, Jetpack Compose, Navigation Component, ViewModel, Koin, Retrofit + Gson, Room (KSP), Glide and Coil, Material 3. Quality: ktlint, detekt, JUnit, MockK, coroutines-test, GitHub Actions.

## Run it

```bash
./gradlew assembleDebug          # APK in app/build/outputs/apk/debug
./gradlew testDebugUnitTest      # unit tests
./gradlew ktlintCheck detekt     # style and static analysis
```

JDK 17 and the Android SDK are required. Open the project in Android Studio to run it on a device or emulator (it needs internet access for search).

## What I would improve next

- Move the remaining View-based screens (player, playlist editor) to Compose and drop the XML navigation graph
- Move `MediaPlayer` behind Media3/ExoPlayer and a `MediaSession`
- Replace Gson with kotlinx.serialization and the SharedPreferences history with DataStore
- Add Roborazzi screenshot tests and instrumented Room tests
- Split features into Gradle modules and adopt a version catalog for build logic
