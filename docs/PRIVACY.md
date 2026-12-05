# Privacy Policy

**Last updated: 2026-12-05**

DeskBridge is designed to work entirely on your device. This page explains what the app does and does not do with your information.

## Summary

- **No data collection.** DeskBridge does not collect, transmit, sell, or share personal data.
- **No network access.** The app does not request the `INTERNET` permission, so it cannot send data anywhere.
- **No accounts.** There is no sign-in, cloud sync, or advertising identifier.
- **Local storage only.** Macros, settings, and paired-host details stay in the app's private storage on your phone.

## What the app stores

DeskBridge stores the following locally:

| Data | Where | Why |
|---|---|---|
| Macros (label, icon, key combination) | Room database | Recreate your shortcuts |
| Preferences (sensitivity, theme, haptics, etc.) | Android DataStore | Remember your setup |
| Last connected host address | Android DataStore | Reconnect more quickly |
| Paired host names and addresses | Read from Android Bluetooth APIs | Show the pairing list |

This data is removed when you clear the app's storage or uninstall it. Android's system backup may include app data if you have backup enabled in your device settings; that backup is controlled by Android and your Google account, not by DeskBridge.

## Bluetooth

DeskBridge uses Android's Bluetooth APIs to advertise itself as a Bluetooth HID keyboard/mouse and to connect to a host you choose. Bluetooth device names and addresses are processed on-device to display the pairing list and to reconnect. They are not sent anywhere.

On Android 12 and newer, the app requests the **Nearby Devices** permission (`BLUETOOTH_SCAN`, `BLUETOOTH_CONNECT`, `BLUETOOTH_ADVERTISE`). On Android 9–11 it requests legacy Bluetooth and location permissions, which Android required for Bluetooth scanning at the time. The app does not use location data for any other purpose.

## Permissions

| Permission | Purpose |
|---|---|
| `BLUETOOTH`, `BLUETOOTH_ADMIN` (Android ≤ 11) | Discover and connect to hosts |
| `ACCESS_FINE_LOCATION` (Android ≤ 11) | Required by Android for Bluetooth scanning |
| `BLUETOOTH_SCAN`, `BLUETOOTH_CONNECT`, `BLUETOOTH_ADVERTISE` (Android 12+) | Modern nearby-device access |
| `INTERNET` | **Not requested** |

## Children's privacy

DeskBridge does not collect any data and is safe for all audiences. It does not knowingly collect information from children because it collects no information at all.

## Changes

If this policy changes, the updated version will be published in this file with a new date. Because the app has no network access, any change will ship with a new app release.

## Contact

Questions about privacy can be sent to **npeersab77@gmail.com** or raised in the [issue tracker](https://github.com/npeersab/deskbridge/issues).
