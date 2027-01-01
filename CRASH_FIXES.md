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
