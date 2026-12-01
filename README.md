# Tunelist

[![CI](https://github.com/GnesnyDmitry/tunelist/actions/workflows/ci.yml/badge.svg)](https://github.com/GnesnyDmitry/tunelist/actions/workflows/ci.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9-7F52FF?logo=kotlin&logoColor=white)
![minSdk](https://img.shields.io/badge/minSdk-29-3DDC84?logo=android&logoColor=white)

An Android music app: search the iTunes catalog, play 30-second previews in a background service, keep favorites and build your own playlists, all stored offline in Room.

<p align="center">
  <img src="docs/search.png" width="30%" alt="Search results" />
  <img src="docs/player.png" width="30%" alt="Player tinted with colours from the album art" />
  <img src="docs/library.png" width="30%" alt="Playlists as a cover grid" />
</p>
<p align="center">
  <img src="docs/playlist.png" width="30%" alt="Playlist details" />
  <img src="docs/player-dark.png" width="30%" alt="Player in the dark theme" />
  <img src="docs/settings-dark.png" width="30%" alt="Settings with a visual theme picker" />
</p>
<p align="center">
  <img src="docs/demo.gif" width="30%" alt="Demo: open a playlist, start a track, the player picks up the cover colours" />
</p>

## Features

- Debounced search against the iTunes Search API, with history, shimmer loading, empty and offline states (with retry)
- Player whose accent and backdrop are extracted from the cover art with `androidx.palette`, a seek bar and a custom-drawn play/pause glyph that morphs between shapes
- Playback in a foreground service with a notification while the app is in the background
- Favorites and user playlists (create, edit, share, delete) persisted with Room; playlists without a custom cover get a 2x2 mosaic of their tracks' artwork
- Own Material 3 theme: tangerine-on-paper light and ink dark palettes, Space Grotesk display type, rounded shapes, light and dark themes, edge-to-edge
- English and Russian localization

## Design

The UI is 100% Jetpack Compose with Material 3. Colours, type and shapes live in `theme/` (`Color.kt`, `Type.kt`, `Shape.kt`); shared building blocks such as `Artwork`, `PlaylistCover`, `TrackRow`, `EmptyState` and the shimmer placeholder are in `ui/components/`, with `@Preview`s for the key composables. Display type is Space Grotesk (SIL Open Font License), bundled as a variable font. Motion is kept cheap and purposeful: animated content swaps between search states, a pager-synced segmented control, spring-scaled artwork that breathes with playback, colour transitions when the palette resolves, and slide/fade navigation transitions.

## Architecture

Clean-ish layering per feature (`ui` -> `presentation` -> `domain` <- `data`), with Koin wiring everything together.

```mermaid
flowchart LR
    UI["UI: Jetpack Compose"] --> VM["ViewModel (state flows)"]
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
| `search`, `player`, `media`, `playlist`, `playlisteditor`, `settings` | Feature slices, each with `ui`, `presentation`, `domain`, `data` as needed |
| `db` | Room databases, DAOs, entities, converters |
| `domain` | Shared models and interactors |
| `theme`, `ui/components` | Material 3 theme and reusable composables |
| `di` | Koin modules, one per feature |
| `main` | Single-activity host: Navigation Compose graph and bottom bar |
| `util` | Extensions, debouncer, constants |

UI state is modelled as sealed interfaces and immutable data classes (`SearchViewState`, `PlaylistUiState`, `PlaybackState`, `ResponseState`); one-off events such as "playlist saved" travel through channels, and screens are split into a stateful route and a stateless, previewable content composable.

## Tech stack

Kotlin, Coroutines and Flow, Jetpack Compose (Material 3, Navigation Compose), androidx.palette, ViewModel, Koin, Retrofit + Gson, Room (KSP), Coil. Quality: ktlint, detekt, JUnit, MockK, coroutines-test, GitHub Actions.

## Run it

```bash
./gradlew assembleDebug          # APK in app/build/outputs/apk/debug
./gradlew testDebugUnitTest      # unit tests
./gradlew ktlintCheck detekt     # style and static analysis
```

JDK 17 and the Android SDK are required. Open the project in Android Studio to run it on a device or emulator (it needs internet access for search).

## What I would improve next

- Move `MediaPlayer` behind Media3/ExoPlayer and a `MediaSession`
- Replace Gson with kotlinx.serialization and the SharedPreferences history with DataStore
- Add Roborazzi screenshot tests and instrumented Room tests
- Shared-element transition from list artwork into the player once it lives in the same navigation graph
- Split features into Gradle modules with convention plugins for build logic
