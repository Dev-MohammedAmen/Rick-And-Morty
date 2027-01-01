<div align="center">

<a href="#-see-it-move"><img src="docs/showcase/hero.webp" width="100%" alt="Rick & Morty for Android: three phones in front of a living portal that changes colour with the character on screen" /></a>

### A character explorer where every character is a portal into their own dimension

[![Kotlin](https://img.shields.io/badge/Kotlin-2.3.20-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-2026.03-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![License](https://img.shields.io/badge/License-MIT-FFD84D?style=for-the-badge)](#-license)

[See it move](#-see-it-move) · [Features](#-features) · [Gallery](#-gallery) · [Architecture](#️-architecture) · [Effects](#-effects) · [Run it](#-getting-started)

</div>

The portals are a live GPU shader, not a video. The colours are read from each portrait as it loads.
The dossier draws a heartbeat, a wormhole between two planets and a map of all 51 episodes. Underneath
sits an offline-capable app in Kotlin, Jetpack Compose and MVI.

---

## 🌀 See it move

<table>
<tr>
<td width="320"><img src="docs/screenshots/tour.gif" width="300" alt="Recording from a phone: the portal intro, the carousel, and Morty opening into his dossier" /></td>
<td>

**The intro.** A portal tears open, swallows the camera and burns away to reveal the app.

**The carousel.** Cards stand around you like the walls of a round room. The whole screen takes on the
colour of whoever is in front: blue for Rick, yellow for Morty.

**The jump.** The portrait melts from a card into a circle hanging in the mouth of a portal, while the
name decodes letter by letter.

**The dossier.** Vital signs beat, a traveller flies from origin to last known location, and the
episode map lights up.

*Recorded on an Infinix X6531, an entry-level phone.*

</td>
</tr>
</table>

### Light enough for entry-level phones

| | First version of the redesign | Optimised release |
| :--- | :---: | :---: |
| Cold start | 2.6 s | **0.66 s** |
| Janky frames, intro | 34% | **3%** |
| Janky frames, opening a character and back | 11% | **2.5%** |
| Janky frames, fast scrolling | 7.8% | 8.5% |
| APK size | 14.4 MB | **1.9 MB** |

Measured with `dumpsys gfxinfo` on the phone above (Android 14). The first column is a debug build and
the second a release build, so the gain comes from both the lighter drawing and the R8 build.

---

## ✨ Features

| | |
|---|---|
| 🎨 **Living colour** | Each character's accent comes from their portrait and tints the portal, background and panels, corrected until text stays legible. |
| 📱 **Tilt depth** | Stars, artwork and portraits shift as the phone leans. |
| 🔎 **Search and filter** | Debounced live search with alive, dead and unknown filters. |
| 🎲 **Surprise me** | One tap jumps to a random character out of all 826. |
| ♾️ **Infinite scroll** | Paged loading, guarded against duplicate and stale requests. |
| 💾 **Works offline** | Network first, with a Room cache behind it for browsing, search and filters. |
| 💀 **Graceful states** | Light-swept skeletons, and chibi mascots leaning out of a portal when something is empty or broken. |
| 🌗 **Light and dark** | Deep space and daylight palettes that follow the system. |
| ♿ **Considerate** | Decorative motion stops when system animations are off, and status is never shown by colour alone. |

---

## 📸 Gallery

<div align="center">

<img src="docs/screenshots/device-home.png" width="250" alt="Home on a phone" /> <img src="docs/screenshots/device-grid.png" width="250" alt="Character grid on a phone" /> <img src="docs/screenshots/device-dossier.png" width="250" alt="Dossier on a phone" />

</div>

<details>
<summary><b>Every screen, in dark and light</b></summary>

<br />

| Screen | 🌙 Dark | ☀️ Light |
| :--- | :---: | :---: |
| **Home** | <img src="docs/screenshots/home-dark.png" width="220" alt="Home, dark theme" /> | <img src="docs/screenshots/home-light.png" width="220" alt="Home, light theme" /> |
| **Grid** | <img src="docs/screenshots/grid-dark.png" width="220" alt="Grid, dark theme" /> | <img src="docs/screenshots/grid-light.png" width="220" alt="Grid, light theme" /> |
| **Character** | <img src="docs/screenshots/detail-dark.png" width="220" alt="Character, dark theme" /> | <img src="docs/screenshots/detail-light.png" width="220" alt="Character, light theme" /> |
| **Dossier** | <img src="docs/screenshots/dossier-dark.png" width="220" alt="Dossier, dark theme" /> | <img src="docs/screenshots/dossier-light.png" width="220" alt="Dossier, light theme" /> |
| **Search and filter** | <img src="docs/screenshots/search-dark.png" width="220" alt="Search and filter, dark theme" /> | <img src="docs/screenshots/search-light.png" width="220" alt="Search and filter, light theme" /> |
| **Loading** | <img src="docs/screenshots/loading-dark.png" width="220" alt="Loading, dark theme" /> | <img src="docs/screenshots/loading-light.png" width="220" alt="Loading, light theme" /> |
| **Offline** | <img src="docs/screenshots/error-dark.png" width="220" alt="Offline, dark theme" /> | <img src="docs/screenshots/error-light.png" width="220" alt="Offline, light theme" /> |

</details>

---

## 🧰 Tech Stack

| Category | Technology | Version |
| :--- | :--- | :--- |
| **Language** | Kotlin | `2.3.20` |
| **UI** | Jetpack Compose · Material 3 | BOM `2026.03.01` |
| **Architecture** | Clean Architecture + MVI | — |
| **DI** | Hilt (Dagger) | `2.59.2` |
| **Async** | Kotlin Coroutines + Flow | — |
| **Networking** | Retrofit · OkHttp Logging | `3.0.0` · `5.3.2` |
| **Serialization** | Gson · kotlinx.serialization | `3.0.0` · `1.10.0` |
| **Persistence** | Room | `2.8.4` |
| **Images** | Coil 3 | `3.4.0` |
| **Navigation** | Navigation Compose (type-safe) | `2.9.0` |
| **Build** | AGP · Gradle · KSP | `9.0.1` · `9.1.0` · `2.3.12` |
| **SDK** | min / target / compile | `26` / `36` / `36` |
| **Toolchain** | JDK / JVM target | `21` / `11` |

---

## 🏗️ Architecture

The app follows **Clean Architecture** with an **MVI** presentation layer. Dependencies point inward:
the UI knows only about state and actions, the repository hides where data comes from, and the data
sources are swappable.

```mermaid
flowchart TD
    subgraph Presentation
        UI["Compose Screen<br/>(Stateless Content)"]
        VM["ViewModel (MVI)<br/>State · Action"]
    end
    subgraph Data
        REPO["Repository<br/>network-first + cache fallback"]
        REMOTE["Remote — Retrofit API<br/>RickAndMortyAPI"]
        LOCAL["Local — Room DB<br/>CharacterDao · Converters"]
    end

    UI -- "onAction(Action)" --> VM
    VM -- "State (StateFlow)" --> UI
    VM --> REPO
    REPO --> REMOTE
    REPO --> LOCAL
```

**MVI loop** — every user intent is an `Action`, transformed into an immutable `State`:

```mermaid
sequenceDiagram
    participant U as User
    participant S as Screen
    participant V as ViewModel
    participant R as Repository
    U->>S: types "rick"
    S->>V: onAction(OnSearchChanged("rick"))
    V->>V: debounce(450ms) · distinctUntilChanged
    V->>R: getCharactersByName(page, "rick")
    R-->>V: Result.Success(characters)
    V-->>S: State(characters, loading = false)
    S-->>U: recomposes the list
```

**Layers**

- **Presentation** — `list/` & `detail/` each expose a stateless `*Content` composable (previewable)
  plus a stateful screen, `State`, `Action` and a Hilt `ViewModel`.
- **Data** — `repository/` orchestrates `data_source/` (Retrofit + Room) and `mappers/` convert DTOs
  to Room entities. `util/` holds the `Result<T, Error>` sealed types.
- **DI** — `di/RickAndMortyModule.kt` provides the API, database and repository singletons.

---

## 🔄 Data Flow

1. The user types in the search field → `OnSearchChanged` updates state.
2. The ViewModel debounces the query, then calls `Repository.getCharactersByName(page, name)`.
3. The repository hits the **network first**; on failure it **falls back to Room** cache.
4. Network results are **upserted** into Room and emitted back as `State`.
5. The list recomposes; scrolling near the end emits `OnNextPageRequested` for the next page.

---

## 📂 Project Structure

<details>
<summary><b>Expand the module tree</b></summary>

```text
app/src
├── debug/java/…/presentation/preview/ScreenPreviews.kt   # Light & dark previews for all states
└── main/java/com/mohammed/rickandmorty
    ├── MainActivity.kt                                   # SharedTransitionLayout + NavHost
    ├── RickAndMortyApp.kt                                # @HiltAndroidApp
    ├── ui/theme/                                         # Color · Shape · Theme · Type
    └── fueature/rick_and_morty
        ├── data
        │   ├── data_source
        │   │   ├── local/db                              # RoomDatabase · Converters
        │   │   │   ├── dao/CharacterDao.kt
        │   │   │   ├── entity/Character.kt
        │   │   │   ├── Converters.kt
        │   │   │   └── RickAndMortyDB.kt
        │   │   └── remote/rick_and_morty_api             # Retrofit service + DTOs
        │   │       ├── RickAndMortyAPI.kt
        │   │       └── dto/ (Character, CharactersDto, Info, Location, Origin)
        │   ├── mappers/RickAndMortyMappers.kt
        │   ├── repository/RickAndMortyRepository.kt
        │   └── util/ (Error.kt, Result.kt)
        ├── di/RickAndMortyModule.kt
        └── presentation
            ├── components/                               # CharacterCard, VitalSigns, GlassPanel, Mascot, …
            ├── effects/                                  # Portal shader, background, intro, tilt, accents
            ├── detail/                                   # Character detail (Screen · State · Action · VM)
            ├── list/                                     # Character list (Screen · State · Action · VM)
            └── navigation/                               # Type-safe Routes + NavHost
```

</details>

---

## 🎨 Design System

A Rick & Morty–inspired palette that adapts to light and dark.

| Swatch | Token | Hex | Usage |
| :---: | :--- | :--- | :--- |
| ![Void](https://img.shields.io/badge/-0D0B1E-0D0B1E?style=flat-square) | `Void` | `#0D0B1E` | App background (dark) |
| ![Nebula](https://img.shields.io/badge/-1A1733-1A1733?style=flat-square) | `Nebula` | `#1A1733` | Panels (dark) |
| ![Daylight](https://img.shields.io/badge/-F1EFFA-F1EFFA?style=flat-square) | `Daylight` | `#F1EFFA` | App background (light) |
| ![PortalGreen](https://img.shields.io/badge/-7FE040-7FE040?style=flat-square) | `PortalGreen` | `#7FE040` | Primary accent, alive |
| ![PortalGlow](https://img.shields.io/badge/-EDFFB0-EDFFB0?style=flat-square) | `PortalGlow` | `#EDFFB0` | Portal core and rim |
| ![PlasmaCyan](https://img.shields.io/badge/-45DDE8-45DDE8?style=flat-square) | `PlasmaCyan` | `#45DDE8` | Secondary accent |
| ![PlasmaPink](https://img.shields.io/badge/-FF6FA8-FF6FA8?style=flat-square) | `PlasmaPink` | `#FF6FA8` | Tertiary accent |
| ![StatusDead](https://img.shields.io/badge/-FF6B5E-FF6B5E?style=flat-square) | `StatusDead` | `#FF6B5E` | Dead characters |
| ![StatusUnknown](https://img.shields.io/badge/-FFD84D-FFD84D?style=flat-square) | `StatusUnknown` | `#FFD84D` | Status unknown |

On top of these, `effects/Accent.kt` reads each portrait's dominant colour at runtime and corrects it
until text drawn in it stays legible. Type is set in **Space Grotesk** (SIL Open Font License).

### 🌀 Effects

Everything that moves lives in `presentation/effects`:

| File | What it does |
| :--- | :--- |
| `Portal.kt` | AGSL shader portal on Android 13+, with a layered canvas version for API 26–32 |
| `CosmicBackground.kt` | Drifting nebula light and a star field with depth |
| `PortalIntro.kt` | The opening sequence |
| `SharedPortrait.kt` | Card-to-circle portrait transition |
| `DecodingText.kt` | Scrambled text that locks on letter by letter |
| `DeviceTilt.kt` | Smoothed gravity sensor, active only while the app is in front |

Clocks are read only while drawing, so continuous effects redraw without recomposing. Soft shapes
(nebula, portal) render at reduced resolution through `LowResolution.kt`, which keeps entry-level GPUs
comfortable. On an Infinix X6531 (Android 14) the release build cold-starts in about 0.7 s.

### 🪐 Branding & Mascots

The **portal ring + core** (`ic_launcher_foreground`) doubles as the adaptive launcher icon, the splash
screen background (`splash_background`), and the same portal comes alive in the intro and the header.

Hand-drawn kawaii chibi mascots in `res/drawable` fill the app's non-content moments:

| Mascot | Drawable | Where |
| :---: | :--- | :--- |
| Morty 😊 | `ic_chibi_morty` | Loading a character |
| Morty 😲 | `ic_chibi_morty_wow` | Empty state — "Nobody's home, Morty" |
| Rick 😏 | `ic_chibi_rick` | Error state — "Aw jeez… something broke." |

They're driven by the reusable `Mascot()` composable (`presentation/components/Mascot.kt`) — an idle
bob animation in front of a live portal. Loading/empty/error
are all vector-drawn (zero image assets), and errors resolve to in-character copy via
`Error.toDisplayMessage()` — e.g. *"No portal signal. Check your internet and try again, Morty."* or
*"The Citadel's servers are having a rough day. Try again shortly."*

---

## 🚀 Getting Started

**Prerequisites**

- Android Studio (latest stable) with **JDK 21**
- Android SDK with **API 36** platform & build-tools
- An internet connection (the app talks to `rickandmortyapi.com`)

**Clone & run**

```bash
git clone https://github.com/Dev-MohammedAmen/Rick-And-Morty.git
cd Rick-And-Morty
```

Open the project in Android Studio and hit **Run ▶**, or from the CLI:

```bash
# Build a debug APK
./gradlew :app:assembleDebug

# Build & install on a connected device/emulator
./gradlew :app:installDebug
```

> The debug APK is written to `app/build/outputs/apk/debug/`.

---

## 🧪 Testing

```bash
# Unit tests
./gradlew test

# Instrumented tests (requires a device/emulator)
./gradlew connectedAndroidTest
```

Re-render the screenshot gallery on the JVM, without a device:

```bash
./gradlew :app:testDebugUnitTest --tests "*ScreenshotGenerator" -Pscreenshots
```

Compose previews live in `app/src/debug/…/presentation/preview/ScreenPreviews.kt` and cover the list
and detail screens in **loading, content, empty, pagination and error** states — in **both** light and
dark mode.

---

## 🗺️ Roadmap

- [ ] Paging 3 integration for the character list
- [ ] Offline-first single source of truth (Flow from Room)
- [x] Status filter
- [ ] Species and gender filters
- [ ] Episodes & locations browsing tabs
- [x] Screenshot rendering on the JVM
- [x] Animated splash with a portal-birth entrance animation

---

## 📄 License

Released under the **MIT License**. See [LICENSE](LICENSE) for details.

```
MIT License · Copyright (c) 2026 mohammed-amin20
```

---

## 👤 Author

<div align="center">

**Mohammed Amen** — [@Dev-MohammedAmen](https://github.com/Dev-MohammedAmen)

This is an unofficial fan project, not affiliated with or endorsed by the makers of Rick and Morty.

Made with 🛸 & ☕ — powered by [The Rick and Morty API](https://rickandmortyapi.com)

</div>
