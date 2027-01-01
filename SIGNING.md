# Personal Release Signing — Dynamic Island (`com.dynamicisland`)

This is a **completely independent personal app**, with its own package name, brand and permanent
release signing key. It does not share an identity or upgrade path with upstream SmartIsland.

## Key details

| Item | Value |
| --- | --- |
| Package / applicationId | `com.dynamicisland` |
| Namespace | `com.dynamicisland` (+ `com.dynamicisland.baselineprofile`) |
| Keystore | `signing/dynamicisland-personal.jks` (PKCS12, RSA 4096) |
| Alias | `dynamicisland` |
| Validity | 2027-01-01 → 2056-12-24 (30 years) |
| Owner | `CN=Dynamic Island (af.herat), OU=Personal Builds, O=Personal, L=Herat, ST=Herat, C=AF` |
| Certificate SHA-256 | `6B:02:DA:BC:F8:7E:AC:D0:F2:2D:9C:B9:E7:2C:9F:58:73:E9:48:BF:F2:3B:61:DE:13:BB:43:C2:EB:C6:EA:C9` |
| Passwords | `signing/signing.properties` (chmod 600, gitignored) |

`app/build.gradle.kts` loads `signing/signing.properties` automatically, so a normal release build
is signed with the same permanent key:

```bash
./gradlew --no-daemon lintDebug testDebugUnitTest assembleRelease
# app/build/outputs/apk/release/app-release.apk
```

Verify the signature:

```bash
apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
```

Environment variables (`SIGNING_STORE_FILE`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`,
`SIGNING_KEY_PASSWORD`) override the properties file if you prefer.

The delivered `DynamicIsland-1.0.0.apk` was signed with this exact key (`apksigner verify`: v2 + v3,
certificate SHA-256 `6b02dabcf87eacd0f22d9cb9e72c9f5873e948bff23b61de13bb43c2ebc6eac9`), so all
future builds from this repository upgrade it in place.

## Backup (critical)

Back up **both** files to two separate private locations:

* `signing/dynamicisland-personal.jks`
* `signing/signing.properties`

Losing the keystore means you can never publish an in-place update for this package again; users
would have to uninstall and lose their settings. Never commit these files to a public repository
(`.gitignore` covers `*.jks` and `signing/signing.properties`).

## Why a new package is good for you

* Installs **side by side** with upstream SmartIsland — no conflict on the Shizuku provider
  authority (`${applicationId}.shizuku`) or accessibility service.
* Independent DataStore/SQLite/backup namespace (`com.dynamicisland`).
* Your own app name **Dynamic Island / داینامیک آیلند**, your own version chain starting at
  `1.0.0` (`versionCode 1`), your own signature.
