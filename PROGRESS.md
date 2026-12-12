# PROGRESS

Living checklist for the Lifeline build. Update after every phase.

## Phase status

- [x] **Phase 0 — Plan & setup**
  - [x] Gradle Kotlin DSL skeleton + version catalog (`gradle/libs.versions.toml`)
  - [x] Hilt application + `@AndroidEntryPoint` activity
  - [x] Material 3 theme with dynamic color, light/dark
  - [x] Navigation shell with bottom bar (Today / History / Statistics / Plans / Settings),
        type-safe routes
  - [x] Design system skeleton (color / type / shape / spacing / `EmptyState`)
  - [x] `.gitignore`, `AGENTS.md`, `PROGRESS.md`
  - [x] ktlint configured
  - [x] Unit test for `formatDuration`
  - [x] Build green: `assembleDebug testDebugUnitTest lintDebug`
- [x] **Phase 1 — Data layer**
  - [x] Domain models: `Category`, `ActivityEntry` (+ sealed `ActivityDetails`),
        `Goal`, `PlannedItem`, `Reflection`
  - [x] Repository contracts in `domain/repository`
  - [x] Room entities + DAOs for all five models, FK/indexes
  - [x] `LifelineDatabase` with exported schema (`app/schemas/.../1.json`)
  - [x] `Converters` for Instant / LocalDate / LocalTime / enums
  - [x] JSON persistence for details, tags, checklists (`LifelineJson`)
  - [x] Entity ↔ domain mappers and repository implementations
  - [x] Hilt modules: database, repositories, application scope
  - [x] Default categories seeder wired into `LifelineApplication`
  - [x] Tests: Category/Activity DAO, Category repo + seeding, JSON round-trip (14 total)
  - [x] Build green: `ktlintCheck assembleDebug testDebugUnitTest lintDebug`
- [x] **Phase 2 — Logging**
  - [x] Use cases: start (auto-stops previous), stop, save (overlap + range validation),
        delete/restore, observe running/day/categories
  - [x] `TimerService` foreground service (type `specialUse`) with live chronometer
        notification, Stop action, survives app kill; `TimerManager` orchestration
  - [x] POST_NOTIFICATIONS permission request, notification channel + icon
  - [x] Today screen: running hero card (live timer + Stop), quick-start grid,
        timeline with swipe-to-delete + Undo, empty/loading states, FAB
  - [x] Entry editor: date/time pickers, category selector, per-category forms
        (sleep/food/workout incl. exercises/study/custom), note, rating/energy/mood, tags
  - [x] Overlap + invalid-range validation surfaced as snackbars
  - [x] Editor route added; top/bottom bars hidden for non-top-level destinations
  - [x] Tests: start/stop, overlap, invalid range, valid persist (19 total)
  - [x] Build green: `ktlintCheck assembleDebug testDebugUnitTest lintDebug`
- [x] **Phase 3 — History**
  - [x] Month calendar with entry dots, month navigation, today/selection states
  - [x] Day-grouped list with per-day totals; tap a day to focus, "Whole month" clears
  - [x] Category filter chips + case-insensitive search over notes and tags
  - [x] Tap entry → edit; swipe-to-delete with Undo snackbar
  - [x] Shared `ActivityEntryCard` / `SwipeToDeleteEntry` reused by Today and History
  - [x] Pure filter/group helpers with unit tests + month use-case test (25 total)
  - [x] Robolectric uses a plain `Application` (no real DB seeding during tests)
  - [x] Build green: `ktlintCheck assembleDebug testDebugUnitTest lintDebug`
- [x] **Phase 4 — Goals & Plans**
  - [x] Goals tab: list with per-goal progress bars (bounded by current period)
  - [x] Goal editor: category, metric (duration/count/sessions), target, period, active
  - [x] Progress calculator (day/week/month) with unit tests
  - [x] Planner tab: day navigation, adherence summary, planned item list
  - [x] Plan editor: title, optional category/time, duration, checklist, recurrence
  - [x] Recurring plans materialized over a horizon (daily/weekdays/weekly) + tests
  - [x] Mark done / skip / delete and "convert plan to entry" (overlap-safe, linked)
  - [x] New routes: goal editor + plan editor; bars hidden for non-top-level screens
  - [x] Build green: `ktlintCheck assembleDebug testDebugUnitTest lintDebug`
- [x] **Phase 5 — Statistics**
  - [x] Period switch: Week / Month / Year
  - [x] Vico column chart of tracked time per bucket (day/month)
  - [x] Category distribution donut + legend
  - [x] Rating trend line chart
  - [x] Scalar metrics: avg sleep, workouts/week, study time, current/best streak, goals met
  - [x] Previous-period comparison + text insights (best day/month, top category)
  - [x] Pure `computeStats` calculator with unit tests (39 total)
  - [x] Build green: `ktlintCheck assembleDebug testDebugUnitTest lintDebug`
- [x] **Phase 6 — Reflection, reminders, settings, categories**
  - [x] DataStore-backed settings; theme mode + dynamic color applied app-wide
  - [x] 24h time format in time fields/cards; first day of week in History/Stats/Goals
  - [x] WorkManager reminders (sleep, evening reflection, daily plan) via Hilt worker
  - [x] Reflection editor (what went well / to improve / day score), one per day
  - [x] Category management: add/edit, icon picker, color palette, archive, reorder
  - [x] Settings screen: appearance, reminders, categories and reflection entry points
  - [x] Next-occurrence unit tests (42 total)
  - [x] Build green: `ktlintCheck assembleDebug testDebugUnitTest lintDebug`
- [x] **Phase 7 — Export/import, demo data, onboarding, widget, localization**
  - [x] JSON full backup export/import + CSV entries export via SAF
  - [x] Load demo data + delete all data (user data cleared, categories kept)
  - [x] 3-page onboarding gated by a DataStore flag
  - [x] Glance home-screen widget (running activity + today's total)
  - [x] English + Russian string resources
  - [x] Build green: `ktlintCheck assembleDebug testDebugUnitTest lintDebug`
- [x] **Phase 8 — Polish**
  - [x] R8 + resource shrinking enabled; ProGuard rules for serialization; release APK ~3 MB
  - [x] Accessibility: selectable score groups (48dp), calendar day descriptions, menu labels
  - [x] Light animations (`animateContentSize`) and stable lazy-list keys
  - [x] Categories empty state; loading/empty/error states verified across screens
  - [x] Adaptive vector app icon (with monochrome)
  - [x] Build green: `ktlintCheck assembleDebug testDebugUnitTest lintDebug` + `assembleRelease`
- [x] **Phase 9 — Tests & CI**
  - [x] In-memory repository fakes for JVM tests
  - [x] Use-case tests: recurring plan expansion, plan→entry conversion (success / no category / overlap)
  - [x] ViewModel tests: EntryEditor (save / overlap / invalid time), GoalEditor, Reflection
  - [x] Compose UI tests (instrumented): ScoreSelector, EmptyState
  - [x] CI workflow: ktlint + assemble + AndroidTest compile + unit tests + lint on push/PR
  - [x] Release workflow: tagged `v*` builds the release APK and creates a GitHub Release
  - [x] Tests: 54 total; build green
- [x] **Phase 10 — GitHub release readiness**
  - [x] Professional README (badges, features, tech stack, Mermaid architecture, build/test, roadmap)
  - [x] MIT LICENSE
  - [x] CHANGELOG (Keep a Changelog) and CONTRIBUTING
  - [x] Issue templates + pull request template
  - [x] `docs/screenshots` placeholders documented
  - [x] Build green

## Known issues

- None yet.

## Environment notes

- Project path is ASCII by necessity: `C:\Lifeline` (AGP rejects non-ASCII project paths;
  the Windows user folder contains Cyrillic characters).
- JDK 21: `C:\Android\jdk-21`
- Android SDK: `C:\Android\Sdk` (platform 35, build-tools 35.0.0)
- Gradle home / cache: `C:\Android\gradle-home`
- TLS downloads on this machine require `curl --ssl-no-revoke` (revocation offline).
