<div align="center">

<img src="docs/images/hero.jpg" alt="DeskBridge — your phone as a wireless keyboard and touchpad" width="100%" />

# DeskBridge

**Turn your Android phone into a wireless keyboard, precision touchpad, media remote, and macro pad for your computer.**

[![Android CI](https://github.com/npeersab/deskbridge/actions/workflows/android.yml/badge.svg)](https://github.com/npeersab/deskbridge/actions/workflows/android.yml)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%209%2B-3DDC84?logo=android&logoColor=white)](#requirements)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)

</div>

---

DeskBridge uses the standard Bluetooth HID profile built into Android, so it works without installing anything on the host computer. Pair once, then control your PC from your phone — no companion app, no network, no account, no ads.

## Features

- **Precision touchpad** — pointer movement, tap-to-click, left/right click, two-finger scrolling, and an optional right-edge scroll strip.
- **Full keyboard** — modifiers (Ctrl, Alt, Shift, Meta), function keys, navigation keys, clipboard shortcuts, and a phone IME bridge for sending text to the host.
- **Media & macro pad** — play/pause, track skip, volume, mute, brightness, browser launchers, and custom keyboard-shortcut macros.
- **Custom macros** — build shortcuts with a key picker, assign icons and labels, and pin your favourites to the touchpad.
- **Host LED feedback** — Caps Lock, Num Lock, and Scroll Lock state reported back from the computer.
- **Connection diagnostics** — live Bluetooth status, HID registration state, and reset tools when a stale pairing gets stuck.
- **Material You theming** — dynamic colour on Android 12+, plus light/dark/system modes, haptics, sensitivity, and screen-awake controls.
- **Responsive layout** — a split "desk" view on tablets and landscape, bottom navigation on phones.
- **Offline by design** — no `INTERNET` permission, no telemetry, no third-party analytics.

## How it works

DeskBridge registers a **Bluetooth HID Device** profile with Android and advertises a composite HID descriptor containing three reports:

| Report | Purpose |
|---|---|
| `1` | Boot-compatible 8-byte keyboard report with modifier byte and up to six keycodes, plus a host LED output report |
| `2` | 5-byte relative mouse report (buttons, X, Y, vertical wheel, horizontal pan) |
| `3` | 2-byte consumer-control report (media, volume, brightness, launchers) |

The host operating system treats the phone exactly like a USB/Bluetooth keyboard and mouse. All encoding happens locally in [`HidReportEncoder`](app/src/main/java/io/github/npeersab/deskbridge/hid/HidReportEncoder.kt).

## Requirements

- **Android 9 (API 28) or newer** for Bluetooth HID. The app installs on Android 7.0 (API 24) but shows an "Android 9+ Required" message on older devices.
- A computer or other host that supports Bluetooth HID keyboards (Windows, macOS, Linux, ChromeOS, and most Android/iOS devices).
- Bluetooth must be enabled, and the phone must grant the **Nearby Devices** permission on Android 12+.

## Install

### From source

```bash
git clone https://github.com/npeersab/deskbridge.git
cd deskbridge
./gradlew :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

### With Android Studio

1. Open the project in Android Studio (Ladybug or newer).
2. Let Gradle sync and install any missing SDK components.
3. Select a physical device and press **Run**.

> Bluetooth HID cannot be tested on a standard emulator because it has no Bluetooth stack. Use a real phone and a real computer.

## Usage

1. Open DeskBridge and tap the connection bar.
2. Make sure Bluetooth is on and grant the Nearby Devices permission if prompted.
3. Put your computer in Bluetooth pairing mode.
4. Tap **Scan PCs**, then select your computer.
5. Accept the pairing prompt on both devices.
6. Switch between **Touchpad**, **Keyboard**, and **Media & Macros** from the bottom bar.

If a connection gets stuck after changing devices or clearing Bluetooth settings, open the connection sheet and use **Reset HID** before pairing again.

## Build & test

```bash
./gradlew lintDebug             # Android lint
./gradlew testDebugUnitTest     # JVM unit tests
./gradlew :app:assembleDebug    # Debug APK
./gradlew :app:assembleRelease  # Minified release APK (requires signing config)
```

The project uses:

- Kotlin 2.2 and Jetpack Compose (Material 3)
- Room for macros, DataStore for preferences
- AGP 9.1 with the Gradle 9.3 wrapper
- `minSdk 24`, `targetSdk 36`, `compileSdk 36.1`

### Release signing

Create an untracked `keystore.properties` in the project root:

```properties
storeFile=/absolute/path/to/upload-keystore.jks
storePassword=********
keyAlias=deskbridge
keyPassword=********
```

Then run `./gradlew :app:assembleRelease`. Without this file, release builds are produced unsigned. See [`keystore.properties.example`](keystore.properties.example).

## Project structure

```
app/src/main/java/io/github/npeersab/deskbridge/
├── MainActivity.kt              # Compose entry point, window flags
├── data/                        # Room entities/DAO/repository + DataStore settings
├── hid/                         # Bluetooth HID profile, descriptor, report encoder
└── ui/
    ├── DeskBridgeApp.kt         # Adaptive navigation shell
    ├── DeskBridgeViewModel.kt   # Connection + macro state
    ├── components/              # Top bar, icon mapping
    ├── screens/                 # Touchpad, keyboard, media/macros
    ├── sheets/                  # Pairing, macro editor, settings
    └── theme/                   # Colour, type, theme
```

More detail is in [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

## Privacy

DeskBridge has no network permission and does not collect, transmit, or sell any data. Macros and settings stay on your device. Read the full [privacy statement](docs/PRIVACY.md).

## Contributing

Bug reports, feature ideas, and pull requests are welcome. Please read [`CONTRIBUTING.md`](CONTRIBUTING.md) and the [`CODE_OF_CONDUCT.md`](CODE_OF_CONDUCT.md) first.

- Report a bug: [open an issue](https://github.com/npeersab/deskbridge/issues/new/choose)
- Security issue: see [`SECURITY.md`](SECURITY.md)
- Changelog: [`CHANGELOG.md`](CHANGELOG.md)

## License

DeskBridge is free software licensed under the **GNU General Public License v3.0**. See [`LICENSE`](LICENSE) for the full text.

Bundled fonts are licensed under the SIL Open Font License; see [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).

---

<div align="center">
Made with Kotlin, Compose, and the Android Bluetooth HID profile.
</div>
