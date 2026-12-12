# AGENTS.md

Project-wide facts and conventions for anyone (human or AI) working on **Lifeline**.

## What this is

Lifeline is a personal life-tracker for Android. It logs everything you do during a
day (sleep, food, workouts, study, custom activities), tracks progress against goals,
lets you plan ahead, and helps you reflect on how each activity went.

The app is built as a portfolio-grade open-source project, so architecture, UX polish,
tests and documentation are first-class requirements.

## Architecture

Clean-ish MVVM with unidirectional data flow:

```
ui (Compose + ViewModel)  ->  domain (models + use cases)  ->  data (repositories, Room, DataStore)
```

- `ui` holds immutable `UiState` data classes exposed as `StateFlow` from ViewModels.
- One-off events (navigation, snackbars) are delivered via `Channel` / `SharedFlow`.
- `domain` contains pure Kotlin models, use cases and repository interfaces. No Android
  framework types leak into this layer.
- `data` implements repository interfaces on top of Room and DataStore.
- Dependency injection is Hilt. ViewModels are `@HiltViewModel`.

Single Gradle module (`:app`) with clean packages under `com.lifeline.app`:

```
core/            # cross-cutting: designsystem, navigation, util
data/            # repositories, Room, DataStore (added in Phase 1)
domain/          # models, use cases, repository contracts (added in Phase 1)
feature/         # one package per screen group (today, history, stats, plans, settings, ...)
```

Do not split into many Gradle modules until there is a concrete need.

## Tech stack

- Kotlin, Jetpack Compose, Material 3, dynamic color on Android 12+, light/dark theme
- Navigation Compose with type-safe routes (Kotlin Serialization)
- Hilt (KSP) for DI
- Room + Kotlin Coroutines/Flow (Phase 1)
- DataStore Preferences for settings (Phase 6)
- WorkManager for reminders, foreground service for the running timer (Phases 2/6)
- Vico for charts (Phase 5), Glance for the widget (Phase 7)
- `java.time` for all date/time work
- Latest stable versions are pinned in `gradle/libs.versions.toml`

## Design system

Tokens and reusable components live in `core/designsystem`:

- `theme/Color.kt` – brand palette plus one accent per activity category
- `theme/Type.kt` – typography scale
- `theme/Shape.kt` – corner radius scale
- `theme/Spacing.kt` – 4/8 dp spacing tokens (use these, not raw dp)
- `theme/Theme.kt` – `LifelineTheme` entry point
- `component/` – reusable widgets (e.g. `EmptyState`)

Main components should ship with `@Preview`s (light and dark where relevant).

## Build commands

On Windows the project **must live on an ASCII path** (AGP rejects non-ASCII project
paths; the user profile here contains Cyrillic characters). This checkout lives at
`C:\Lifeline`. The toolchain and Gradle cache are also on ASCII paths. Set the
environment before building:

```powershell
$env:JAVA_HOME = "C:\Android\jdk-21"
$env:ANDROID_HOME = "C:\Android\Sdk"
$env:GRADLE_USER_HOME = "C:\Android\gradle-home"
```

Then, from the project root:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
.\gradlew.bat ktlintCheck      # code style
```

Requirements: JDK 17+ (21 used here), Android SDK platform 35, build-tools 35.0.0.

## Conventions

- No hardcoded user-facing strings – everything goes through `strings.xml`.
- No `// TODO implement` or stub screens in a finished phase.
- Small, focused files (aim < ~400 lines). No God-ViewModels.
- Immutable `UiState`, `StateFlow` in ViewModels, events via `Channel`/`SharedFlow`.
- Follow the existing package structure; new screens get a `feature/<name>` package.
- Keep `PROGRESS.md` current. Commit after every phase with a Conventional Commit.

## Data layer

- Room 2.6.1 via KSP; schemas are exported to `app/schemas` and committed. When the schema
  changes, bump `version` and add a migration (no destructive fallback).
- Entities live in `data/local/entity`, DAOs in `data/local/dao`.
- `Converters` handle `Instant`, `LocalDate`, `LocalTime` and persisted enums. Rich
  payloads (activity details, tags, checklists) are stored as JSON strings built with
  `LifelineJson` in the mappers.
- `data/mapper` converts entities to/from domain models so no Room types leak upward.
- Repository implementations live in `data/repository` and are bound in
  `di/RepositoryModule`. DAOs and the database are provided in `di/DatabaseModule`.
- Default categories are seeded on first launch by `data/seed/CategorySeeder` (names come
  from `strings.xml`), triggered from `LifelineApplication` on an application scope.
- DAO/repository tests run on the JVM with Robolectric and an in-memory Room database.

## Logging & timer

- The running activity is persisted as an `ActivityEntry` with `endTime == null`; the DB
  is the single source of truth.
- `data/timer/TimerService` is a foreground service (`specialUse` type) that observes the
  running entry and shows an ongoing notification with a live chronometer and a Stop
  action. `TimerManager` starts/stops both the entry and the service. It survives the app
  being killed (the entry stays in Room; the service restarts sticky).
- Starting a new activity auto-stops the previous running one at the same instant.
- Manual entries go through `SaveEntryUseCase`, which rejects invalid ranges and overlaps
  (`ActivityRepository.findOverlapping`).
- The `Today` screen: hero running card with a local 1s ticker, quick-start grid, and a
  timeline with swipe-to-delete + Undo. The entry editor is a separate nav destination;
  the app scaffold hides its top/bottom bars there.
- Plain UI formatting helpers live in `core/util` (clock, localized date, durations).

## History

- `HistoryViewModel` combines month navigation, the selected day, the category filter and
  the search query with that month's entries (`ObserveMonthEntriesUseCase`).
- Filtering/grouping is pure and unit-tested in `feature/history/HistoryFilter.kt`
  (category, selected day, case-insensitive search over notes + tags; grouping by day with
  duration totals).
- `MonthCalendar` marks days that have entries. The day-grouped list reuses the shared
  `ActivityEntryCard` / `SwipeToDeleteEntry` design-system components (also used by Today).
- Unit tests use a plain `Application` via `src/test/resources/robolectric.properties` so
  the real app's DB seeding does not run during Robolectric tests.

## Goals & plans

- Goals live in the Plans tab (Goals sub-tab). Progress is computed by the pure
  `calculateGoalProgress` for the current day/week/month (DURATION = minutes,
  COUNT = entries, SESSIONS = distinct days).
- Planner is the second sub-tab: day navigation, an adherence summary, per-item status
  (done / skipped / planned), checklists, and "convert to entry".
- Recurring plans are materialized into concrete occurrences over a 30-day horizon by
  `SavePlanItemUseCase` (`domain/logic/Recurrence.kt`), so each occurrence can be
  completed independently. Editing only touches the selected occurrence.
- Converting a plan to an entry goes through `ConvertPlanToEntryUseCase` (validates
  overlap via `SaveEntryUseCase`) and links the created entry back to the plan
  (`linkedEntryId`, status DONE).

## Statistics

- The Statistics tab combines all entries, categories and goals.
- `feature/stats/StatisticsCalculator.kt` is pure and unit-tested: bucketed totals for the
  selected period (week/month/year), category distribution, rating averages, sleep/workout/
  study aggregates, all-time streaks, active-goal completion, and the previous-period delta.
- Charts use Vico 2.0.0 (`com.patrykandpatrick.vico:compose-m3`): a column chart for tracked
  time and a line chart for ratings. The category donut is a small custom `Canvas` (the
  Vico pie API isn't needed here).
- Vico is intentionally pinned to 2.0.0 because it targets Kotlin 2.1 / AndroidX Compose,
  matching this project (Vico 3.x is built against Kotlin 2.3+).

## Settings, reminders & reflection

- Settings are persisted in DataStore (`data/settings/SettingsRepositoryImpl`) and exposed via
  `SettingsRepository.observe()`. `RootViewModel` applies the theme mode + dynamic color at the
  root, and `LocalAppSettings` provides first-day-of-week / 24h formatting to the Compose tree.
- Reminders use WorkManager. `ReminderScheduler` enqueues one unique periodic work per enabled
  reminder with an initial delay to the next occurrence (`nextOccurrenceInstant`).
  `ReminderWorker` (Hilt-Worker) posts the notification. The default WorkManager initializer is
  removed; `LifelineApplication` supplies the `HiltWorkerFactory` configuration.
- Categories: add/edit, archive and reorder. Icon keys map to vectors via `iconForKey`; colors
  come from `CategoryColorPalette`.
- Reflection: at most one per day, edited in `ReflectionScreen` and stored via
  `ReflectionRepository`.

## Data transfer, onboarding & widget

- Backup/import/demo data live in `data/backup/BackupRepositoryImpl` (uses `BackupDao` and
  `LifelineDatabase.withTransaction`). The JSON backup includes categories, entries, goals,
  planned items and reflections (versioned `BackupDto`); CSV export covers entries only.
  Import replaces all data in a transaction. Demo data creates 14 days of entries plus
  goals/plans/a reflection; "delete all data" clears user data but keeps categories.
- Settings uses Storage Access Framework launchers (`CreateDocument` / `OpenDocument`); the
  view model streams file contents through the content resolver.
- Onboarding is a three-page pager shown until `onboardingCompleted` is set in DataStore.
- Home-screen widget: `data/widget/LifelineWidget` (Glance) shows the running activity and
  today's total. It is refreshed on app start and on timer start/stop, and reads data through
  a Hilt `WidgetEntryPoint`.
- Localization: English in `values/strings.xml`, Russian in `values-ru/strings.xml`.

## Polish & release

- Release builds enable R8 (`isMinifyEnabled` / `isShrinkResources`); `proguard-rules.pro` keeps
  kotlinx.serialization serializers/companions and enum reflection used by navigation/backups.
  The R8 release APK is ~3 MB versus ~21 MB for debug.
- Accessibility: score selectors use `selectable`/`selectableGroup` with 48dp targets, calendar
  days expose a full-date content description, and menu icons have descriptions.
- Small motion (`animateContentSize`) and stable lazy-list keys; loading/empty/error states exist
  across the main screens.
- App icon is an adaptive vector (with monochrome) under `mipmap-anydpi-v26`.

## Testing & CI

- JVM tests use in-memory repository fakes (`src/test/.../testutil/Fakes.kt`) and a
  `StandardTestDispatcher` for ViewModels; Room/Robolectric tests cover DAOs. Pure calculators
  (goals, recurrence, statistics, next occurrence) are unit-tested.
- Instrumented Compose UI tests live in `androidTest` (ScoreSelector, EmptyState). CI compiles
  them with `assembleDebugAndroidTest` but does not run them (no emulator).
- GitHub Actions:
  - `ci.yml`: on push/PR → `ktlintCheck assembleDebug assembleDebugAndroidTest
    testDebugUnitTest lintDebug`.
  - `release.yml`: on tag `v*` → `assembleRelease`, uploads the APK and creates a GitHub
    Release. Signing is optional via `KEYSTORE_BASE64` / `KEYSTORE_PASSWORD` / `KEY_ALIAS` /
    `KEY_PASSWORD` secrets; without them the APK is unsigned.

## Docs & release

- `README.md` covers features, tech stack, a Mermaid architecture diagram, build/test commands
  and the roadmap. Keep it in sync with major changes.
- `CHANGELOG.md` follows Keep a Changelog + SemVer; `LICENSE` is MIT.
- `CONTRIBUTING.md` describes setup, style, tests and PR expectations.
- Issue templates and a PR template live under `.github/`.
- Screenshots belong in `docs/screenshots` (naming documented there).

## Key decisions

- **Category-specific activity details** are persisted as a typed JSON payload
  (`ActivityDetails` sealed hierarchy serialized with kotlinx.serialization) in one TEXT
  column, built and parsed in the data mappers. This keeps the Room schema stable while
  letting each category carry its own detail shape (sleep, food, workout, study, custom).
  Rationale: fewer tables and migrations now, easy to evolve the payload. Plain scalars
  (times, enums) still use Room `TypeConverter`s.
- **Navigation** uses type-safe Kotlin Serialization routes (`@Serializable data object`)
  rather than string routes.
- **Module layout** stays single-module with clean packages to avoid over-engineering.

## Git

- Conventional Commits: `feat:`, `fix:`, `chore:`, `docs:`, `test:`, `refactor:`.
- One commit per completed phase (minimum).
