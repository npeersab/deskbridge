# Security Policy

## Supported versions

DeskBridge is developed on the `main` branch. Security fixes are applied there and released as soon as possible.

| Version | Supported |
|---|---|
| Latest release | ✅ |
| Older releases | ❌ |

## Reporting a vulnerability

**Please do not open a public issue for security problems.**

Report vulnerabilities privately using GitHub's [private vulnerability reporting](https://github.com/npeersab/deskbridge/security/advisories/new). If that is unavailable, email **npeersab77@gmail.com**.

Please include:

- A description of the issue and its impact.
- Steps to reproduce or a proof of concept.
- The app version, Android version, and device model.
- Any suggested mitigation.

You can expect an acknowledgement within 72 hours. We will keep you informed about the fix and credit you in the release notes unless you prefer to stay anonymous.

## Scope

DeskBridge runs entirely on-device, holds no network permission, and does not process accounts, payments, or personal data. Relevant areas include:

- Bluetooth HID report handling and pairing logic.
- Parsing of host-supplied HID output reports (LED state).
- Local data storage (Room, DataStore).
- Build and release configuration.

## Out of scope

- Vulnerabilities in Android itself, Bluetooth hardware, or the host operating system.
- Issues that require a rooted device, physical access to an unlocked phone, or a malicious Bluetooth host with which the user deliberately paired.
- Denial of service caused by intentionally malformed macros created by the user.

## Safe harbour

We will not pursue legal action against researchers who act in good faith, avoid privacy violations and data destruction, and give us reasonable time to respond before public disclosure.
