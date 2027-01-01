# Crash investigation & fixes (personal app `com.dynamicisland`, based on SmartIsland v7.9.2)

## Reported crashes examined

| Issue | Device / version | Symptom | Most likely cause |
| --- | --- | --- | --- |
| #196 | Redmi Note 9 Pro, Android 10, MIUI 12.0.3; v7.9.0/7.9.2 (v7.6.0 OK) | Instant launch crash before setup | R8 optimizer re-enabled in v7.9.0 (`-dontoptimize` and `-keep class androidx.compose.**` removed; APK shrank 9.8 MB → 3.9 MB) → ART verification / runtime failure on older Android 10–11; plus unguarded first-composition work (settings search index, cutout detection) |
| #182 | Redmi K20 Pro, Android 11, MIUI; v7.9.0 | "New version keeps crashing" | Same v7.9.0 R8/startup change |
| #191 | No details ("crashing when I open the application") | Launch crash | Startup composition / init path |
| #184 | "Crashing when I activate notifications" | Listener activation crash | `onListenerConnected()` ran diagnostics, VOIP, recordings watchdog, transfer sweep and media watcher **without** exception guard |
| #201 | Advan Matcha S50, Android 15; v7.9.2 | Overlapping text in Demo cards (not a crash) | Separate UI layout bug (reported upstream) |

Evidence: dependency versions are **identical** between v7.6.0 and v7.9.2; `targetSdk`/`minSdk` are
unchanged; the biggest difference is the ProGuard/R8 configuration and ~143 commits of new startup
and notification code. A static scan of the released v7.9.2 DEX found no literal
`if-eqz` on float constants, so the exact old VerifyError pattern is not present — but aggressive
R8 optimization plus removal of the Compose keep rule remains the highest-probability cause for a
crash that is specific to older ART and to v7.9.x.

**Diagnostic gap:** none of the issues included a stack trace. `AppLogRecorder.recordCrash()` now
always writes uncaught exceptions to `files/smartisland_crash_log.txt`, so future crashes can be
diagnosed precisely via:

```bash
adb shell run-as com.dynamicisland cat files/smartisland_crash_log.txt
```

(or via the app's Diagnostics → export log if the app opens).

## Galaxy A80 / Android 11 (One UI) root-cause investigation

Confirmed on the user's Galaxy A80 (Android 11):

* **Both** the personal APK (binary-patched from v7.9.2) and the unmodified upstream v7.9.2 crash.
* **Clearing app data / Clear storage does not help** — the crash happens deterministically on a
  clean install, so it is *not* corrupted SharedPreferences/DataStore state.
* Upstream v7.6.0 shipped with `-dontoptimize` + `-keep class androidx.compose.** { *; }` and had no
  launch-crash reports on Android 10/11 (issues #196, #182); v7.9.0 removed both and shrank the APK
  from ~9.8 MB to ~3.9 MB. The personal APK was binary-patched from v7.9.2, so it inherited the same
  aggressively optimized DEX — which explains why both crashed identically on A80.
* Secondary risk on Samsung Android 11: `HiddenApiBypass.addHiddenApiExemptions("L")` grants a
  blanket exemption for all platform classes; blanket `"L"` exemptions are known to destabilise OEM
  platform code during launch. Only `Landroid/view/` is actually needed (the internal insets listener
  used by `OverlayTouchableRegion`).

Fixes for this device class (all in this repository, built from source on GitHub Actions):

* Real release build from source with the known-good v7.6.0 ProGuard/R8 configuration applied.
* Targeted hidden-API exemption (`"Landroid/view/"`) instead of blanket `"L"`.
* `CrashReportActivity` in a separate `:crash` process: if the main process still dies on launch, a
  screen appears with the exact stack trace, device model/Android version and a Share button, so the
  cause can be reported **without root or ADB**. `AppLogRecorder` continues to write
  `files/smartisland_crash_log.txt`.

## Fixes applied in this fork

1. `app/proguard-rules.pro` — restored `-keep class androidx.compose.** { *; }` and
   `-dontoptimize` from the known-good v7.6.0 configuration (shrinking and obfuscation stay on).
2. `SmartIslandApp.kt` — each `Application.onCreate()` initialiser isolated with `quietly`
   (catches `Throwable`), so an OEM-specific failure cannot kill the process before UI loads.
3. `AppLogRecorder.kt` — `recordCrash()` always writes a dedicated crash log file even when
   diagnostic recording is off.
4. `SmartIslandHomeScreen.kt` — `buildSettingsSearchIndex`, `CutoutFitOnFirstEntry` and
   `NoCutoutPromptOnEntry` guarded so a missing localized string or cutout-detection error on
   first composition cannot crash launch.
5. `SmartIslandNotificationListenerService.kt` — `onListenerConnected()` wrapped in
   `runCatchingLogged`; `onListenerDisconnected()` diagnostics guarded with `quietly`.
6. Personalization: full package rename to `com.dynamicisland`, app label
   "Dynamic Island / داینامیک آیلند", Persian (`values-fa`) localization, `allowNetworkChecks = false`
   by default (offline-first), `versionName = 1.0.0` / `versionCode = 1`, accurate `PRIVACY.md`,
   `README.md`, `SECURITY.md`, and a permanent personal signing key (see `SIGNING.md`).
   Matching unit test/golden expectation updated.

## Building the fixed APK

This sandbox has 2 GB RAM, which is not enough for the Kotlin 2.3.21 + kapt + R8 build of a
111k-line project (the Gradle daemon is OOM-killed during `kaptGenerateStubsDebugKotlin`). Build on
a machine with **at least 6 GB RAM** (the upstream project's own `gradle.properties` asks for
`-Xmx3g`):

```bash
cd SmartIsland
./gradlew --no-daemon lintDebug testDebugUnitTest assembleRelease
# signed with signing/smartisland-personal.jks automatically
```

### New 1.0.1 source-built APK (for Galaxy A80 / Android 11)

`DynamicIsland-1.0.1.apk` is **compiled from this repository on GitHub Actions** (`Personal release build`
workflow, JDK 21, `lintDebug testDebugUnitTest assembleRelease` all green), then zipaligned and signed
locally with the permanent personal key. Size **9.9 MB** — matching the known-good v7.6.0 size instead
of the over-optimized 4.0 MB v7.9.2. It contains all 1131 Persian strings (100% of app strings),
the v7.6.0 ProGuard/R8 rules, target-scoped hidden-API exemptions and `CrashReportActivity`.
Certificate SHA-256: `6b02dabcf87eacd0f22d9cb9e72c9f5873e948bff23b61de13bb43c2ebc6eac9`
(same permanent key as `1.0.0`, so it upgrades cleanly).

If the app still crashes on the A80, a dedicated crash-report screen from the `:crash` process
automatically appears with the exact stack trace and a Share button — no ADB or root needed.

### New 1.0.3: "no cutout" style + full Persian sweep (Galaxy A80)

Real-device testing on the Galaxy A80 (Android 11) then showed two UX problems, both fixed in
1.0.3 (see `PROBLEMS-AND-FIXES.md` for the full Persian report):

- **Camera cutout "not detected" red banner**: the A80 has *no* camera cutout at all (rotating
  camera), so auto-detection legitimately never finds one — but the app showed it as a red error
  card. The banner is now a neutral info card, and a new **None** (`CUTOUT_STYLE_NONE`) camera
  style draws/plans no hole at all (portrait, landscape, pulse splitting and the first-entry
  prompt all honour it).
- **Mixed English/Persian UI**: ~140 user-visible strings were hardcoded in Kotlin and never
  picked up the Persian translations. They are all moved to `values/strings.xml` +
  `values-fa/strings.xml` now (positions sections, Face ID/Face unlock, about/update/GitHub
  cards, status-bar hiding, history dialogs, in-island texts like "Contents hidden"/"Flashlight
  ON"/battery and VPN events, gesture guide structure, and more).

### Shizuku one-tap setup on Samsung One UI / Android 11 (fixed in 1.0.2)

Real-world test on the Galaxy A80 confirmed the app no longer crashes, but the Shizuku one-tap
setup reported "راه‌اندازی Shizuku ناموفق بود: Shizuku command failed (exit 255)" because several
commands in the auto-grant script are Xiaomi/HyperOS- or newer-API-specific and **do not exist on
Samsung One UI / Android 11**:

| Command | Error on Galaxy A80 / Android 11 | Why |
| --- | --- | --- |
| `appops set pkg ACCESS_RESTRICTED_SETTINGS allow` | `Error: Unknown operation string: ACCESS_RESTRICTED_SETTINGS` | HyperOS/MIUI restriction op |
| `appops set pkg AUTO_START allow` | `Error: Unknown operation string: AUTO_START` | Xiaomi autostart op (Samsung has none) |
| `pm grant pkg android.permission.BLUETOOTH_CONNECT` | `Unknown permission: android.permission.BLUETOOTH_CONNECT` | runtime permission only since Android 12 |
| `pm grant pkg android.permission.POST_NOTIFICATIONS` | `Unknown permission: android.permission.POST_NOTIFICATIONS` | runtime permission only since Android 13 |
| `pm grant`/`appops` `RECEIVE_SENSITIVE_NOTIFICATIONS` | `Unknown permission` / `Unknown operation string` | AOSP 12+/OEM op |

Because the script is joined with `;` every command still ran, but the last command's exit code
(255) made `runShizukuCommands` report the whole setup as failed. In 1.0.2:

- OEM/API-specific app ops and runtime-permission grants run **best-effort**
  (`2>/dev/null || true`): `ACCESS_RESTRICTED_SETTINGS`, `AUTO_START`, `RUN_IN_BACKGROUND`,
  `RUN_ANY_IN_BACKGROUND`, `RECEIVE_SENSITIVE_NOTIFICATIONS`, `BLUETOOTH_CONNECT`,
  `POST_NOTIFICATIONS`, `allow_listener`, `allow_dnd`, `GET_USAGE_STATS`, location grants,
  `set-standby-bucket`, `deviceidle whitelist`.
- `runShizukuCommands` additionally filters benign `Unknown operation string` /
  `Unknown permission` / `Unknown command` lines and Java stack frames before deciding a script
  failed, so a missing op can no longer abort the setup.
- The commands that actually make the island work (`settings put secure
  enabled_accessibility_services`, `accessibility_enabled`,
  `enabled_notification_listeners`, `SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`,
  `BIND_ACCESSIBILITY_SERVICE`, `POST_NOTIFICATION`) are still strict — a real failure there
  still reports.
- On Samsung the equivalent of Xiaomi's `AUTO_START` is **Settings → Apps → Dynamic Island →
  Battery → Unrestricted**; the setup's standby-bucket + battery-whitelist part covers the same
  need.

A signed `1.0.0` APK (`DynamicIsland-1.0.0.apk`) was produced by binary-patching the upstream
v7.9.2 release: manifest/smali/resources package rename to `com.dynamicisland`, Persian strings,
Dynamic Island branding, and a `try/catch Throwable` guard around `SmartIslandApp.onCreate()`.
It is signed with `signing/dynamicisland-personal.jks` and installs alongside upstream SmartIsland.
The **full source fixes** listed above (ProGuard `-dontoptimize`, listener/UI guards, permanent
crash log file, offline default) are in this repository and will be included when building `1.0.0`
from source on a machine with ≥6 GB RAM:

```bash
./gradlew --no-daemon lintDebug testDebugUnitTest assembleRelease
```
