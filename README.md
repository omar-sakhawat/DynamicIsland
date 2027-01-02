# Dynamic Island · داینامیک آیلند

**A Material 3 Dynamic Island for Android 8+ — fully localized in English (LTR) and Persian (RTL).**

`com.dynamicisland` · [github.com/omar-sakhawat/DynamicIsland](https://github.com/omar-sakhawat/DynamicIsland) · GNU GPL v3

---

## Screenshots

| English · Light | Persian · RTL |
| --- | --- |
| ![English home](assets/screenshots/en/01_home_light.png) | ![Persian home](assets/screenshots/fa/17_home_fa.png) |
| ![Color studio](assets/screenshots/en/20_colorstudio_light.png) | ![Color studio, Persian](assets/screenshots/fa/20_colorstudio_fa.png) |

Full sets: [`assets/screenshots/en/`](assets/screenshots/en/) and [`assets/screenshots/fa/`](assets/screenshots/fa/) — 61 scenes covering Home, Settings, Color Studio, Notifications, Apps, Gestures, Timing, Idle Widgets, Shortcuts, Status Bar, Backup, Updates, Developer, Face ID, About, Help, Demo, Weather, Net Speed and Calendar, including the Persian dark home (`17b_home_fa_dark.png`).

---

## Highlights (v1.0.23)

- **Material 3 design system** — semantic `MaterialTheme.colorScheme` roles, tonal elevation in dark mode, Material You dynamic colors on Android 12+ (API 31+) with a cohesive fallback palette on Android 8–11, WCAG AA text contrast, `Scaffold` + `TopAppBar`, window-inset padding and an 8dp spacing grid.
- **Persian (RTL) done properly** — bundled **Vazirmatn** (SIL OFL 1.1, see [THIRD_PARTY_FONTS.md](THIRD_PARTY_FONTS.md)) with `lineHeight` ≥ 1.5× `fontSize`, ZWNJ half-spaces throughout `values-fa`, localized device profiles, gesture labels, speed units and changelog. `LocalLayoutDirection` is provided for the whole Compose hierarchy and `Icons.AutoMirrored.*` mirrors directional icons.
- **Touch & layout fixes** — 48dp minimum targets on chips, segments and icon buttons; info `(i)` buttons moved next to the title rather than the switch; RTL-aware chip flow from lowest to highest.
- **Structural upgrades** — sticky live preview in Color Studio, collapsible advanced groups, a structured bilingual "What's New" changelog and an `errorContainer` permission-health banner on Home with one-tap recovery.
- **Crash fixes & battery** — `ACTION_SCREEN_OFF` / `ACTION_SCREEN_ON` pausing network-speed, weather and idle polling; guarded `WindowManager` add/update/remove calls against `BadTokenException`, `SecurityException` and rotation races; `derivedStateOf`, `graphicsLayer` and stable state in high-frequency composables.
- **Network checks enabled by default** — weather, synced lyrics (LRCLIB) and GitHub release checks work out of the box; the privacy toggle still allows a fully offline mode.

## Build & install

```bash
git clone https://github.com/omar-sakhawat/DynamicIsland.git
cd DynamicIsland
./gradlew lintDebug testDebugUnitTest assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Requires JDK 17, Android SDK 26–36. A signed `assembleRelease` needs `ANDROID_KEYSTORE_BASE64` and `ANDROID_KEYSTORE_PASSWORD` (see [docs/RELEASE_SIGNING.md](docs/RELEASE_SIGNING.md)); otherwise the release workflow falls back to `assembleDebug`.

**Pushing any `v*` tag** (or a manual workflow dispatch) compiles the APK, generates release notes and publishes it to [GitHub Releases](https://github.com/omar-sakhawat/DynamicIsland/releases).

After installing, grant **Display over other apps**, **Notification access**, **Accessibility** (if requested) and disable battery optimization. The Home banner guides you if Android revokes any of them.

## Permissions & privacy

All settings and notification history stay on the device. Network requests are unauthenticated, read-only calls for GitHub release checks, weather (Open-Meteo) and optional synced lyrics. See [PRIVACY.md](PRIVACY.md).

## Project layout

```
app/src/main/java/com/dynamicisland/   services, overlay, DataStore, Compose UI
app/src/main/res/{values,values-fa}/   English + Persian strings
app/src/main/res/font/                 Vazirmatn, Inter, Lora, Poppins
app/src/test/                         unit tests + Robolectric visual tour
assets/screenshots/{en,fa}/            light/dark and RTL screenshots
baselineprofile/                       startup / frame-rate baseline profile
docs/                                  audit reports, signing & setup guides
.github/workflows/                     CI, visual tour, signed release on v* tags
```

## License

GNU General Public License v3 — see [LICENSE](LICENSE). Font attribution in [NOTICE.md](NOTICE.md) and [THIRD_PARTY_FONTS.md](THIRD_PARTY_FONTS.md).
