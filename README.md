# Commercial Break Launcher

**A home screen for Android TV, Google TV and Fire TV, built around [Commercial Break²](https://github.com/sirkuttin/commercial-break-break): ad-free streaming apps first, your other apps below.**

Early days: the home screen shows Favorites, with Commercial Break²'s services (Tubi, YouTube, Pluto TV, Paramount+) added by themselves, then the apps installed on the TV, then shortcuts to the TV's settings (Sleep now, Wi-Fi, Sound…). While music or a video plays in the background, a Now playing card at the top lets you pause it or skip. All apps lists everything, including apps you've hidden from the home screen. Where it's going is in the [plan](docs/plan.md) and the [backlog](docs/backlog.md).

## Try it

Build it (see [development](docs/development.md#build)) and install it with ADB:

```
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

On Android TV (e.g. the NVIDIA Shield) the next press of Home asks which home screen to use. Google TV and Fire TV don't offer that choice; until the launcher handles it (see the plan), open it like any app.

Commercial Break²'s services need Commercial Break² installed; without it Favorites shows a "Get Commercial Break²" tile.

## For developers

How it works and how to build: **[docs/development.md](docs/development.md)**.

## License

Public domain, under [The Unlicense](LICENSE).
