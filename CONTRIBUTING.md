# Contributing to Lifeline

Thanks for your interest! Here is how to build, test and submit changes.

## Getting started

1. Install JDK 17+ (JDK 21 recommended) and the Android SDK (Platform 35, Build-Tools 35.0.0).
2. Clone the repository to an **ASCII path** — the Android Gradle Plugin rejects non-ASCII
   project paths.
3. Open the project in Android Studio or build from the command line.

```bash
./gradlew assembleDebug
```

## Code style

- Kotlin code is formatted and checked with [ktlint](https://github.com/pinterest/ktlint):

  ```bash
  ./gradlew ktlintCheck
  ./gradlew ktlintFormat   # auto-fix
  ```

- Follow the architecture described in [`AGENTS.md`](AGENTS.md): UI → domain → data, immutable
  `UiState`, `StateFlow` + one-off events via `Channel`.
- All user-facing strings belong in `res/values/strings.xml` and `res/values-ru/strings.xml`.
- Keep files small and focused; avoid God-ViewModels.

## Testing

Run the full local verification before opening a PR:

```bash
./gradlew ktlintCheck assembleDebug testDebugUnitTest lintDebug
```

- Unit tests: `app/src/test` (JUnit, Turbine, Robolectric, in-memory fakes in `testutil`).
- Compose UI tests: `app/src/androidTest` (run on a device/emulator).

## Commits

Use [Conventional Commits](https://www.conventionalcommits.org/):

```
feat: add a new feature
fix: correct a bug
chore: maintenance
docs: documentation only
test: tests only
refactor: no behaviour change
```

## Pull requests

- Keep PRs focused and describe the change and how to verify it.
- Make sure CI (ktlint, build, unit tests, lint) is green.
- Update `PROGRESS.md` / `CHANGELOG.md` when appropriate.
- Add or update tests for new behaviour.

## Reporting issues

Use the issue templates under `.github/ISSUE_TEMPLATE`. Please include device/OS details,
steps to reproduce, and logs or screenshots when possible.
