# Changelog

All notable changes to DeskBridge are documented here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project adheres to [Semantic Versioning](https://semver.org/).

## [Unreleased]

### Added

- Open-source project scaffolding: CI workflow, contribution guides, issue/PR templates, and Dependabot.
- Optional release signing through an untracked `keystore.properties`.
- R8 code shrinking and resource shrinking for release builds.

### Changed

- Renamed the application package to `io.github.npeersab.deskbridge`.
- Rewrote the README and added architecture and privacy documentation.
- Replaced placeholder tests with tests that exercise the HID report encoder and the Compose shell.

### Removed

- Unused cloud-backend and AI-service build scaffolding, so the app is fully self-contained.

## [1.0.0] - 2026-12-05

### Added

- Precision touchpad with tap-to-click, right/left click, two-finger scrolling, and an optional edge scroll strip.
- Full HID keyboard with modifier keys, function keys, navigation, and clipboard shortcuts.
- Phone IME text bridge for sending typed text to the host.
- Media, volume, brightness, and browser-launcher consumer controls.
- Custom keyboard-shortcut macros with labels, icons, and pinning.
- Host LED feedback for Caps Lock, Num Lock, and Scroll Lock.
- Bluetooth pairing flow with discovery, stale-pairing detection, diagnostics, and HID reset.
- Material You dynamic colour, light/dark/system themes, haptics, and sensitivity settings.
- Responsive phone and tablet layouts, including a split desk view.
- Local persistence with Room (macros) and DataStore (settings).

[Unreleased]: https://github.com/npeersab/deskbridge/compare/v1.0.0...HEAD
[1.0.0]: https://github.com/npeersab/deskbridge/releases/tag/v1.0.0
