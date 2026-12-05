# Architecture

DeskBridge is a single-module Android app written in Kotlin with Jetpack Compose. This document describes how the pieces fit together.

## High-level layers

```
┌──────────────────────────────────────────────────────────┐
│                        UI (Compose)                       │
│  MainActivity → DeskBridgeTheme → DeskBridgeApp           │
│  screens/ · sheets/ · components/                         │
└───────────────────────────┬──────────────────────────────┘
                            │ StateFlow / events
┌───────────────────────────▼──────────────────────────────┐
│                  DeskBridgeViewModel                      │
│  connection state · discovery · macros · settings · LEDs  │
└───────────────┬───────────────────────────┬──────────────┘
                │                           │
┌───────────────▼─────────────┐  ┌──────────▼──────────────┐
│   BluetoothHidController    │  │  Repositories            │
│   profile proxy, SDP, I/O   │  │  MacroRepository (Room)  │
│   HidReportEncoder          │  │  SettingsRepository      │
│   HidConstants / KeyCodes   │  │  (DataStore)             │
└─────────────────────────────┘  └─────────────────────────┘
```

## Bluetooth HID flow

1. **Registration** — `BluetoothHidController` obtains the `BluetoothHidDevice` profile proxy from `BluetoothAdapter`, registers an SDP record, and calls `registerApp` with a composite HID descriptor and QoS settings.
2. **Discovery** — paired and discovered devices are filtered to computers, then exposed to the UI as `PairedHost` / `DiscoveredHost`.
3. **Connection** — the user selects a host; the controller calls `connect` and tracks `ConnectionState` (`Disconnected`, `Connecting`, `Connected`, `Error`).
4. **Input** — touch, key, and macro events call encoder functions that build report byte arrays:
   - `buildKeyboardReport` → report ID 1
   - `buildMouseReport` / `splitMouseDeltas` → report ID 2
   - `buildConsumerReport` → report ID 3
5. **Output** — the host may send LED output reports (Caps/Num/Scroll Lock). These are parsed into `HostLedState` and reflected in the UI.

`HidReportEncoder` is deliberately pure Kotlin so it can be unit-tested on the JVM without an Android device.

## Data

- **Room** stores `MacroEntity` rows: label, category, key codes, modifiers, media action, icon, and pin state. `MacroDao` exposes Flow-based queries; `MacroRepository` provides the app-facing API.
- **DataStore Preferences** stores `ControlSettings`: pointer/scroll sensitivity, natural scrolling, tap-to-click, edge scroll bar, haptics, keep-screen-on, theme mode, dynamic colour, and last host address.

## UI

- `DeskBridgeApp` is an adaptive shell. Below 600 dp it uses a `NavigationBar`; at or above 600 dp it uses a `NavigationRail` and a split "desk" view with touchpad and keyboard side by side.
- Tabs: **Touchpad**, **Keyboard**, **Media & Macros**.
- Sheets: Bluetooth pairing/diagnostics, macro editor, and settings.
- The theme supports Material You dynamic colour on Android 12+, with a slate-cobalt/amber fallback palette and three bundled variable fonts.

## Threading

The controller owns a `SupervisorJob` scope on `Dispatchers.Default` and a single-thread executor for HID writes, so report dispatch never blocks the main thread. ViewModel state is exposed as `StateFlow` and collected with `collectAsStateWithLifecycle`.

## Testing

- JVM unit tests cover the pure HID encoder logic (`HidReportEncoderTest`).
- Robolectric tests render the Compose shell and assert navigation between tabs (`DeskBridgeAppTest`).
- Instrumented tests verify the application ID on a device (`DeskBridgeInstrumentedTest`).

Bluetooth HID itself must be validated manually on a physical Android 9+ phone paired with a real computer.
