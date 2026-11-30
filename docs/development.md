# Commercial Break Launcher: development

How the launcher works and how to build it. Where it's going: the [plan](plan.md) and the [backlog](backlog.md).

## How it works

- **[`HomeActivity.kt`](../app/src/main/java/com/commercialbreakbreak/launcher/HomeActivity.kt)** is the home screen: the top bar, then Favorites (apps the user adds, Commercial Break²'s services included, ending with an All apps tile), then Commercial Break²'s services in their own row. The focused tile's name shows under its row. Plain views moved through with the D-pad (no AndroidX, like Commercial Break²). It rebuilds when an app is installed, removed or updated and after a change from a tile's menu, keeping the focus on the same tile.
  - **Where the focus lands:** back from an app, on the tile that opened it (the focus never moved); Home while the home screen shows (`onNewIntent` with the window focused), and the first time it shows after the screen went off (`ACTION_SCREEN_OFF`, listened to for the activity's whole life), on the first service.
  - **Back** does nothing there, but **held** it opens the TV's Settings panel (`Settings.ACTION_SETTINGS`; on the Shield that's the system's side panel with "Sleep now" first, the same one the stock launcher shows).
  - **Moving a favorite** (its menu's Move): Left and Right move it (`Apps.moveFavorite`), Select or Back ends the move; its outline is yellow meanwhile.
- **[`TopBar.kt`](../app/src/main/java/com/commercialbreakbreak/launcher/TopBar.kt)** is the home screen's top bar: Search on the left (`ACTION_ASSIST`, or `GLOBAL_SEARCH`; on the Shield both open Google's TV search), and on the right the notifications (the TV's own panel, `com.android.tv.action.OPEN_NOTIFICATIONS_PANEL`, with a count read from `com.android.tv.notifications.NotificationContentProvider` where Android lets the launcher read it), the network (Wi-Fi, cable, or "Offline", from the default network's callback), the gear and the clock. Search and notifications only show where the TV has them.
- **[`TileViews.kt`](../app/src/main/java/com/commercialbreakbreak/launcher/TileViews.kt)** draws the tiles for every screen: a focusable frame that grows and gets an outline when focused, a banner or an icon and name, and the menu on a held Select or Menu. Held Select is told by the key's repeats or adb's long-press flag, not View's long-click timer, which adb's quick long press never reaches; the release after it doesn't open the app. `Row` and `Page` scroll a little further than Android would, so the focused tile is never cut off at the edges.
- **[`AppMenu.kt`](../app/src/main/java/com/commercialbreakbreak/launcher/AppMenu.kt)** is a tile's menu: Open, Add to or Remove from favorites, Move (favorites on the home screen), and for apps App info, Uninstall (apps that aren't part of the system; Android's own prompt, which needs `REQUEST_DELETE_PACKAGES`) and Hide. Also the hidden apps' list (Open, Show again).
- **[`AllAppsActivity.kt`](../app/src/main/java/com/commercialbreakbreak/launcher/AllAppsActivity.kt)** is All apps: every app that isn't hidden in a grid six across, in sections: Apps, Games (apps that say they're games), and Phone apps (only a phone-style launcher entry; small icon tiles, eight across).
- **[`SettingsActivity.kt`](../app/src/main/java/com/commercialbreakbreak/launcher/SettingsActivity.kt)** is Settings, from the gear: Hidden apps (while there are any), Commercial Break²'s settings (its picker, `Apps.cb2Settings`; "Get Commercial Break²" when it isn't installed), the TV's settings (`Settings.ACTION_SETTINGS`), and the launcher's version. [`Look.kt`](../app/src/main/java/com/commercialbreakbreak/launcher/Look.kt) has the colours the screens share.
- **[`Apps.kt`](../app/src/main/java/com/commercialbreakbreak/launcher/Apps.kt)** finds the tiles:
  - **Commercial Break²'s services** are its exported activities with a `service` meta-data and a TV banner (`TubiCB2`, `YouTubeCB2`, `PlutoCB2`, `ParamountCB2`; the phone-only services carry the same meta-data but no banner). They're opened directly, each in its own task as in Commercial Break², so a service comes back as it was left. A TV service Commercial Break² adds later appears without a launcher update.
  - **Installed apps** are every app with a TV launcher entry (`LEANBACK_LAUNCHER`) or, failing that, a phone one (`LAUNCHER`), since many Fire TV apps have only that. One tile each, by name: the app's banner, or its icon and name on a card. Left out: the launcher itself, Commercial Break² (reached from Settings) and the TV's Settings app (Settings links to it).
  - **What the user chose** is kept in `Apps` too: favorites in their order (by component name, so a CB² service can be one) and hidden apps (by package).
- **[`AndroidManifest.xml`](../app/src/main/AndroidManifest.xml)** declares `HomeActivity` as a home screen (`HOME`) and as an ordinary app, and lists the apps it needs to see (Android 11+ hides other apps unless asked for in `<queries>`).

- **The launcher's banner** (`res/drawable/tile_launcher.png`, also its icon) is drawn by [`tools/banner.ps1`](../tools/banner.ps1), in Commercial Break²'s style: `toolsanner.ps1 -Out app\src\maines\drawable	ile_launcher.png`.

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
