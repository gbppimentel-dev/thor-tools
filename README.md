# Thor Tools

A small Android companion for the **AYN Thor**: an independent fading blue controller-focus border, an optional RetroArch guide-focus helper, and a controller/touch keyboard that can type across the two screens.

**Current source: 1.28.** [Standalone Thor Keyboard](https://github.com/gbppimentel-dev/thor-keyboard) · [Wayfinder](https://github.com/Thor-Wayfinder/thor-wayfinder) · [Setup](docs/SETUP.md) · [Build](docs/BUILD.md) · [Architecture](docs/ARCHITECTURE.md)

## Screenshots & Previews

The settings image is a source-based layout illustration, not a native Android screenshot. The keyboard image is a real earlier bundled capture from Thor Tools v1.12; current details may differ. Click an image to view it at full size.

<table>
<tr><td valign="top"><a href="docs/images/settings-source-preview.jpg"><img src="docs/images/settings-source-preview.jpg" width="440" alt="Source-based Thor Tools settings illustration showing shortcuts and focus settings"></a><br><b>Settings Layout Preview</b></td><td valign="top"><a href="docs/images/keyboard-bundled-v1.12.png"><img src="docs/images/keyboard-bundled-v1.12.png" width="440" alt="Earlier Thor Tools keyboard capture with controller labels over a game"></a><br><b>Earlier Bundled Keyboard</b></td></tr>
</table>

## What It Does

- Brief blue border when controller focus changes. Its own **Blue Focus Border** switch is independent of the removed persistent corner dots.
- A dark keyboard with touch previews, immediate press/release feedback and controller navigation.
- Keyboard opens opposite the editor: a top-screen field uses the bottom keyboard, and a bottom-screen field uses the top keyboard.
- Split thumb layout on top, normal layout on bottom; R1 swaps screens.
- Shift and Caps Lock with distinct indicators, local action sounds, and a softer navigation tick.
- Optional guide-focus behavior for RetroArch. This is a focus-based helper, not general game-process suspension.
- Shortcuts to installed companion tools and a controller reference.

## Choose The Right App

| App | Purpose | Package |
| --- | --- | --- |
| Thor Tools | Focus border, guide helper and bundled Compact Keyboard | `dev.gbppimentel.thortools` |
| [Thor Keyboard](https://github.com/gbppimentel-dev/thor-keyboard) | Standalone version of the keyboard without guide/focus features | `dev.gbppimentel.thorkeyboard` |
| [Wayfinder](https://github.com/Thor-Wayfinder/thor-wayfinder) | Independent screen-management, shortcuts and keyboard/trackpad deck | `app.wayfinder` |

These apps can coexist. Select **one** input method in Android. Wayfinder's Home + Y deck remains Wayfinder's own UI; installing this project does not replace or modify its keyboard.

## Quick Start

1. [Build the APK](docs/BUILD.md) or use a build artifact when available.
2. Install Thor Tools. Enable its accessibility service for the focus border and optional accessibility-hosted keyboard overlay.
3. Enable **Blue Focus Border** in Thor Tools if you want the brief focus flash. Persistent side dots are not included.
4. To use the bundled keyboard, enable **Compact Keyboard** under Android keyboard settings and select it using the system picker. Allow an overlay for cross-screen typing.
5. Keep guide pause off unless you intentionally use the documented RetroArch/guide arrangement.

See [setup and Wayfinder coexistence](docs/SETUP.md) and [troubleshooting](docs/TROUBLESHOOTING.md).

## Build

```sh
export ANDROID_SDK_ROOT=/path/to/android-sdk
export JAVA_HOME=/path/to/jdk-21
python3 build.py
```

Output: `dist/ThorTools-debug.apk`. No Gradle or third-party runtime dependencies. The build script uses Android SDK platform 36 and build-tools 36.0.0 or a configured compatible version. Signing credentials are supplied locally, never committed. See [release signing](docs/BUILD.md).

## Scope And Status

Designed around Thor display IDs **0 (top)** and **4 (bottom)**, Android API 30+, and AYN firmware focus settings. Other dual-screen devices are not validated. The current app evolved through device checks on an AYN Thor; the latest border-separation update was built, signature-checked and installed without automated focus-switch testing. Public repository builds use their own debug signing key and cannot update an installation signed with another key.

## Privacy And Attribution

No Internet permission, prediction service, typed-text history, or analytics is implemented. Accessibility access retrieves app/window information for focus/guide behavior; clipboard access happens when Paste is invoked. Screenshots and adaptive corner-dot sampling were removed with the persistent dots. Read [privacy and permissions](docs/PRIVACY.md).

This is an independent project maintained by Glenn Pimentel with AI assistance. Wayfinder is a related upstream app, not code included in this repository. See [NOTICE](NOTICE.md). No reuse license has been selected yet.

## Repository Guide

| Path | Purpose |
| --- | --- |
| [src/](src/) | Android services, keyboard and settings |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | Component boundaries |
| [docs/SETUP.md](docs/SETUP.md) | Installation and configuration |
| [docs/TROUBLESHOOTING.md](docs/TROUBLESHOOTING.md) | Known issues and diagnostics |
| [docs/BUILD.md](docs/BUILD.md) | Local build workflow |
