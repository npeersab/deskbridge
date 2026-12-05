# Contributing to DeskBridge

Thanks for taking the time to contribute! This document explains how to report issues, propose changes, and get a pull request merged.

## Code of conduct

By participating you agree to follow the [Code of Conduct](CODE_OF_CONDUCT.md). Be respectful and constructive.

## Before you start

- Search [existing issues](https://github.com/npeersab/deskbridge/issues) and pull requests to avoid duplicates.
- For anything larger than a small fix, open an issue first so we can agree on the approach.
- Never report security vulnerabilities in a public issue. See [SECURITY.md](SECURITY.md).

## Development setup

1. Install **JDK 17** and **Android Studio** (Ladybug or newer).
2. Clone the repository and open it in Android Studio.
3. Let Gradle download the SDK components it needs.
4. Build and test from the command line:

   ```bash
   ./gradlew :app:assembleDebug
   ./gradlew :app:testDebugUnitTest
   ./gradlew :app:lintDebug
   ```

Bluetooth HID requires a physical Android 9+ device and a Bluetooth-capable host. Emulators cannot exercise the HID profile.

## Making changes

- Create a topic branch from `main`:

  ```bash
  git switch -c fix/touchpad-scroll
  ```

- Keep commits focused and write clear messages in the imperative mood (for example, `Fix scroll direction on RTL layouts`).
- Match the existing Kotlin style, Compose patterns, and package layout.
- Add or update tests when you change pure logic (encoders, key mapping, repositories).
- Update `CHANGELOG.md` under **Unreleased** for user-visible changes.
- Update documentation when behaviour or setup changes.

## Pull requests

A good pull request:

- Describes the problem and the chosen solution.
- Links the related issue (`Closes #123`).
- Includes screenshots or a short recording for UI changes.
- Keeps unrelated refactors out of the diff.
- Passes CI (`lintDebug`, `testDebugUnitTest`, `assembleDebug`).

Maintainers may ask for changes or close stale pull requests. By submitting a pull request you agree that your contribution is licensed under the project's [GPL-3.0 license](LICENSE).

## Reporting bugs

Use the bug report template and include:

- Phone model, Android version, and app version.
- Host operating system and Bluetooth adapter.
- Steps to reproduce, expected behaviour, and actual behaviour.
- Logcat output around the failure, if available (`adb logcat`).

## Feature requests

Use the feature request template and explain the use case, not just the implementation. Concrete examples help prioritise work.

Thank you for helping make DeskBridge better!
