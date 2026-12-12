# Lifeline

**A personal life-tracker for Android.** Log sleep, food, workouts, study and custom
activities; track progress against goals; plan your days; and reflect on how it all went.

![CI](https://github.com/GovnocoderAI/Lifeline/actions/workflows/ci.yml/badge.svg)
![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)
![Kotlin](https://img.shields.io/badge/Kotlin-2.1-7F52FF?logo=kotlin&logoColor=white)
![minSdk](https://img.shields.io/badge/minSdk-26-green)

Lifeline is a portfolio-grade open-source Android app built with Kotlin, Jetpack Compose and
Material 3. It focuses on a clean architecture, a polished UX and a maintainable codebase.

## Features

- **Today** — running-activity hero card with a live timer, one-tap quick start, a colour-coded
  timeline and swipe-to-delete with Undo.
- **Logging** — start/stop a timer backed by a foreground service and an ongoing notification, or
  add/edit entries manually (date/time pickers, overlap validation, category-specific forms).
- **History** — month calendar with entry markers, day-grouped list, category filters, and
  search across notes and tags.
- **Statistics** — week/month/year switch, tracked-time bar chart, rating trend line, category
  donut, average sleep, workouts/week, study time, streaks, goal completion and text insights.
- **Goals & plans** — per-category goals with progress bars, a daily planner, recurring plans,
  checklists, done/skip status and "convert plan to entry".
- **Reflection** — an end-of-day note (what went well / what to improve / day score).
- **Settings** — theme + dynamic color, first day of week, 24-hour time, reminders (sleep,
  evening reflection, daily plan), category management (add/edit/archive/reorder, icon + color).
- **Data tools** — full JSON backup export/import and CSV export via the Storage Access
  Framework, plus demo data and "delete all data".
- **Extras** — 3-screen onboarding, a Glance home-screen widget, English + Russian localization,
  edge-to-edge UI and predictive back.

## Tech stack

| Area | Choice |
| --- | --- |
| Language / UI | Kotlin, Jetpack Compose, Material 3 (dynamic color) |
| Architecture | Clean-ish MVVM + UDF (`ui → domain → data`) |
| DI | Hilt (KSP) |
| Local data | Room (exported schemas), DataStore Preferences |
| Async | Coroutines, Flow, `StateFlow`, `Channel` |
| Navigation | Navigation Compose with type-safe routes (Kotlin Serialization) |
| Background | WorkManager (reminders), Foreground Service (timer) |
| Charts | Vico 2.0 |
| Widget | Jetpack Glance |
| Date/time | `java.time` |
| Quality | ktlint, JUnit, Turbine, Robolectric, Compose UI tests, GitHub Actions |

## Architecture

```mermaid
flowchart TB
    UI["UI · Compose screens"] --> VM["ViewModels · UiState + StateFlow"]
    VM --> UC["Domain · models + use cases"]
    UC --> REPO["Repository interfaces"]
    REPO -. "Hilt @Binds" .-> DATA["Data · Room · DataStore · WorkManager · Glance"]
    DATA --> DB[("Room")]
    DATA --> DS[("DataStore")]
    DATA --> WM["WorkManager"]
```

Key ideas:

- Immutable `UiState` data classes exposed as `StateFlow`; one-off events via `Channel`.
- Room entities are mapped to domain models in `data/mapper`; no Room types leak upward.
- Category-specific activity details are stored as a typed JSON payload (kotlinx.serialization).
- Type-safe navigation routes; single Gradle module with clean packages under
  `com.lifeline.app`.

### Project structure

```
app/src/main/java/com/lifeline/app/
  core/        # design system, navigation, serialization, util, settings CompositionLocal
  domain/      # models, pure logic, use cases, repository contracts
  data/        # Room, DataStore, repositories, timer service, reminders, widget, backup
  feature/     # today, history, stats, plans, entry, reflection, categories, settings, onboarding
  di/          # Hilt modules
```

See [`AGENTS.md`](AGENTS.md) for the full architecture and conventions.

## Screenshots

Generated from the built-in demo data set (**Settings → Load demo data**). Add images to
[`docs/screenshots`](docs/screenshots) using the names below and reference them here.

| Today | History | Statistics |
| --- | --- | --- |
| _today.png_ | _history.png_ | _stats.png_ |

| Plans | Settings |
| --- | --- |
| _plans.png_ | _settings.png_ |

## Build & run

Requirements:

- JDK 17+ (the project was developed against JDK 21)
- Android SDK Platform 35 and Build-Tools 35.0.0
- Android Studio (Ladybug or newer recommended)

The project **must live on an ASCII path** (the Android Gradle Plugin rejects non-ASCII project
paths).

```bash
# Debug build
./gradlew assembleDebug

# Unit tests + Android lint + ktlint
./gradlew testDebugUnitTest lintDebug ktlintCheck

# Release build with R8 + resource shrinking
./gradlew assembleRelease
```

On Windows use `gradlew.bat`. The debug APK is written to
`app/build/outputs/apk/debug/app-debug.apk`.

## Testing & CI

- Unit tests (JUnit, Turbine, Robolectric) live in `app/src/test`.
- Instrumented Compose UI tests live in `app/src/androidTest`.
- GitHub Actions:
  - [`ci.yml`](.github/workflows/ci.yml) runs ktlint, assemble, AndroidTest compile, unit tests
    and lint on every push/PR to `main`.
  - [`release.yml`](.github/workflows/release.yml) builds the release APK and publishes a GitHub
    Release for `v*` tags. Signing is optional via repository secrets.

## Roadmap

- [x] Phase 0 — Project skeleton, theme, navigation shell
- [x] Phase 1 — Data layer (Room, repositories, seeding)
- [x] Phase 2 — Logging (timer service, entry editor, Today)
- [x] Phase 3 — History (calendar, search, filters, delete/undo)
- [x] Phase 4 — Goals & plans
- [x] Phase 5 — Statistics (charts, streaks, insights)
- [x] Phase 6 — Reflection, reminders, settings, categories
- [x] Phase 7 — Export/import, demo data, onboarding, widget, localization
- [x] Phase 8 — Polish (accessibility, animations, R8, icon)
- [x] Phase 9 — Tests & CI
- [x] Phase 10 — Release readiness (docs, license, templates)
- [ ] Future — more chart types, tags management, health integrations (Health Connect)

## Contributing

Contributions are welcome. Please read [`CONTRIBUTING.md`](CONTRIBUTING.md) first.

## License

Released under the [MIT License](LICENSE).
