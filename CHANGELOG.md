# Changelog

All notable changes to this project are documented here. The format is based on
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and this project adheres to
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.1.0] - 2026-12-12

### Added

- Project skeleton with Jetpack Compose, Material 3, Hilt, type-safe Navigation Compose,
  a design-system package and a bottom-navigation shell.
- Room data layer with exported schemas, type converters, JSON-backed activity details,
  repositories and Hilt modules; default categories seeded on first launch.
- Activity logging: foreground timer service with an ongoing chronometer notification,
  manual add/edit with overlap validation, category-specific forms, and the Today screen
  (running card, quick start, timeline with swipe-to-delete + Undo).
- History: month calendar with entry markers, day-grouped list, category filters, note/tag
  search, edit and delete/undo.
- Goals and planner: per-category goals with period progress, daily planner, recurring plans,
  checklists, done/skip status and "convert plan to entry".
- Statistics: week/month/year periods, Vico column and line charts, category donut, streaks,
  goal completion, previous-period comparison and text insights.
- Settings, reminders and reflection: DataStore-backed preferences (theme, dynamic color,
  first day of week, 24h time), WorkManager reminders via a Hilt worker, category management
  (add/edit, icon/color, archive, reorder) and a daily reflection screen.
- Data tools and extras: JSON backup export/import and CSV export via SAF, demo data,
  "delete all data", 3-screen onboarding, a Glance home-screen widget and English + Russian
  localization.
- Polish and release: accessibility improvements, light animations, R8 + resource shrinking
  with ProGuard rules, and an adaptive vector app icon.
- Tests and CI: 54 JVM tests (repositories, use cases, ViewModels, pure calculators), two
  instrumented Compose UI tests, and GitHub Actions workflows for CI and tagged releases.

[Unreleased]: https://github.com/GovnocoderAI/Lifeline/compare/v0.1.0...HEAD
[0.1.0]: https://github.com/GovnocoderAI/Lifeline/releases/tag/v0.1.0
