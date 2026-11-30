# Commercial Break Launcher: development

How the launcher works and how to build it. Where it's going: the [plan](plan.md) and the [backlog](https://github.com/sirkuttin/commercial-break-launcher/issues).

## How it works

- **[`HomeActivity.kt`](../app/src/main/java/com/commercialbreakbreak/launcher/HomeActivity.kt)** is the home screen: a row of Commercial Break²'s services above a row of installed apps, plain views moved through with the D-pad (no AndroidX, like Commercial Break²). It rebuilds when an app is installed, removed or updated, keeps the focus on the same tile when it does, and Home while it's showing goes back to the first service. Back does nothing there.
- **[`Apps.kt`](../app/src/main/java/com/commercialbreakbreak/launcher/Apps.kt)** finds the tiles:
  - **Commercial Break²'s services** are its exported activities with a `service` meta-data and a TV banner (`TubiCB2`, `YouTubeCB2`, `PlutoCB2`, `ParamountCB2`; the phone-only services carry the same meta-data but no banner). They're opened directly, each in its own task as in Commercial Break², so a service comes back as it was left. A TV service Commercial Break² adds later appears without a launcher update.
  - **Installed apps** are every app with a TV launcher entry (`LEANBACK_LAUNCHER`) or, failing that, a phone one (`LAUNCHER`), since many Fire TV apps have only that. One tile each, by name: the app's banner, or its icon and name on a card.
- **[`AndroidManifest.xml`](../app/src/main/AndroidManifest.xml)** declares `HomeActivity` as a home screen (`HOME`) and as an ordinary app, and lists the apps it needs to see (Android 11+ hides other apps unless asked for in `<queries>`).

### The Home button on each kind of TV

| Kind | Can a launcher be chosen as home? | What the launcher does |
|---|---|---|
| Android TV (e.g. NVIDIA Shield) | Yes: Home asks once, or Settings > Apps > Default apps | The `HOME` intent filter is enough |
| Google TV (e.g. onn 4K Pro, Chromecast) | No: Google's launcher always takes Home | Not yet: see the plan, milestone 1 |
| Fire TV | No: Amazon's launcher always takes Home | Not yet: see the plan, milestone 1 |

## Build

Requirements: JDK 17 or newer and the Android SDK (platform 37). `local.properties` (not committed) gives the SDK's place: `sdk.dir=C:/Users/<you>/AppData/Local/Android/Sdk`.

```
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/`. Release builds (`assembleRelease`) are shrunk with R8; their signing comes with the first release (milestone 3).

Test device: NVIDIA Shield TV 2017 (Android 11, `adb -s 192.168.12.101:5555`). Google TV and Fire TV test devices are still to be settled (see the plan).
