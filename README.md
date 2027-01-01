<div align="center">

<img src="docs/screenshots/portal-logo.svg" width="92" alt="Rick & Morty portal logo" />

# 🛸 Rick & Morty — Android

### Explore the multiverse — a modern Android showcase built with Jetpack Compose, Clean Architecture & MVI

[![Kotlin](https://img.shields.io/badge/Kotlin-2.3.20-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.03.01-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-UI-6750A4?logo=materialdesign&logoColor=white)](https://m3.material.io)
[![AGP](https://img.shields.io/badge/AGP-9.0.1-3DDC84?logo=androidstudio&logoColor=white)](https://developer.android.com/build)
[![API](https://img.shields.io/badge/API-26%2B-brightgreen?logo=android)](https://developer.android.com)
[![Architecture](https://img.shields.io/badge/Architecture-Clean%20%2B%20MVI-blueviolet)](#-architecture)
[![Room](https://img.shields.io/badge/Room-2.8.4-orange)](https://developer.android.com/training/data-storage/room)
[![Coil](https://img.shields.io/badge/Coil-3.4.0-6E4AFF)](https://coil-kt.github.io/coil/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](#-license)

A sleek Android client for [**The Rick and Morty API**](https://rickandmortyapi.com), built
around one idea: every character is a portal into their own dimension. GPU-shaded portals, a 3D
carousel, colours read live from each portrait and an animated dossier, with offline caching
underneath, in both light **and** dark mode.

</div>

---

## 📖 Table of Contents

- [✨ Features](#-features)
- [📸 Screenshots](#-screenshots)
- [🧰 Tech Stack](#-tech-stack)
- [🏗️ Architecture](#️-architecture)
- [🔄 Data Flow](#-data-flow)
- [📂 Project Structure](#-project-structure)
- [🎨 Design System](#-design-system)
- [🚀 Getting Started](#-getting-started)
- [🧪 Testing](#-testing)
- [🗺️ Roadmap](#️-roadmap)
- [📄 License](#-license)
- [👤 Author](#-author)

---

## ✨ Features

| | |
|---|---|
| 🌀 **Portal intro** | A portal tears open, swallows the camera and burns away to reveal the app. Tap to skip. |
| 🎠 **3D carousel** | Featured characters stand around you like the walls of a round room, with parallax artwork behind each card. |
| 🎨 **Living colour** | Every character's accent is read from their portrait and tints the portal, the background and the panels. |
| 📱 **Tilt depth** | Stars, artwork and portraits shift as the phone leans. |
| ♾️ **Infinite scroll** | Paged loading driven by `LazyGridState`, guarded against duplicate and stale requests. |
| 🔎 **Search & filter** | Debounced live search plus alive / dead / unknown filters, both backed by the API and the offline cache. |
| 🎲 **Surprise me** | One tap jumps to a random character out of all 826. |
| 🪄 **Shared-element morph** | The portrait melts from a card into a circle hanging in the mouth of a portal, while the name decodes letter by letter. |
| 🧬 **Living dossier** | A heart monitor for vital signs, a wormhole from origin to last known location, and a map of all 51 episodes that lights up. |
| 💀 **Graceful states** | Light-swept skeletons, a portal loader, and chibi mascots leaning out of a portal for empty and error states. |
| 🪐 **Portal branding** | Custom adaptive launcher icon, splash screen and in-app header logo drawn from the portal ring + core. |
| 💾 **Offline cache** | Room-backed cache with network-first strategy and transparent fallback. |
| 🌗 **Light & dark** | Deep space and daylight palettes, following the system setting. |
| 🏛️ **Clean + MVI** | Clear layer separation with a unidirectional `Action → State` flow. |
| 👁️ **Previewable** | Compose previews for **every** screen state in **both** light and dark. |
| ♿ **Considerate** | Decorative motion stops when system animations are off; status is never shown by colour alone. |

---

## 📸 Screenshots

<div align="center">

<img src="docs/screenshots/portal-logo.svg" width="56" alt="Portal logo" title="Wubba lubba dub dub!" />

**A ticket across the multiverse** — every screen, in light & dark.

<img src="docs/screenshots/tour.gif" width="300" alt="Portal intro, carousel and character dossier in motion" />

#### 📱 On a real phone

<img src="docs/screenshots/device-home.png" width="240" alt="Home on a phone" /> <img src="docs/screenshots/device-grid.png" width="240" alt="Character grid on a phone" /> <img src="docs/screenshots/device-dossier.png" width="240" alt="Dossier on a phone" />

</div>

| Screen | 🌙 Dark | ☀️ Light |
| :--- | :---: | :---: |
| **Home** | <img src="docs/screenshots/home-dark.png" width="240" alt="Home · dark" /> | <img src="docs/screenshots/home-light.png" width="240" alt="Home · light" /> |
| **Multiverse grid** | <img src="docs/screenshots/grid-dark.png" width="240" alt="Multiverse grid · dark" /> | <img src="docs/screenshots/grid-light.png" width="240" alt="Multiverse grid · light" /> |
| **Portal hero** | <img src="docs/screenshots/detail-dark.png" width="240" alt="Portal hero · dark" /> | <img src="docs/screenshots/detail-light.png" width="240" alt="Portal hero · light" /> |
| **Dossier** | <img src="docs/screenshots/dossier-dark.png" width="240" alt="Dossier · dark" /> | <img src="docs/screenshots/dossier-light.png" width="240" alt="Dossier · light" /> |
| **Search & filter** | <img src="docs/screenshots/search-dark.png" width="240" alt="Search & filter · dark" /> | <img src="docs/screenshots/search-light.png" width="240" alt="Search & filter · light" /> |
| **Loading** | <img src="docs/screenshots/loading-dark.png" width="240" alt="Loading · dark" /> | <img src="docs/screenshots/loading-light.png" width="240" alt="Loading · light" /> |
| **Offline** | <img src="docs/screenshots/error-dark.png" width="240" alt="Offline · dark" /> | <img src="docs/screenshots/error-light.png" width="240" alt="Offline · light" /> |

> All captures live in [`docs/screenshots/`](docs/screenshots).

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
git clone https://github.com/mohammed-amin20/Rick-And-Morty.git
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
- [ ] UI snapshot tests for the preview states
- [x] Animated splash with a portal-birth entrance animation
- [ ] Downloadable Rick & Morty font

---

## 📄 License

Released under the **MIT License**. See [LICENSE](LICENSE) for details.

```
MIT License · Copyright (c) 2026 mohammed-amin20
```

---

## 👤 Author

<div align="center">

**Mohammed Amen** — [@mohammed-amin20](https://github.com/mohammed-amin20)

Made with 🛸 & ☕ — powered by [The Rick and Morty API](https://rickandmortyapi.com)

</div>
