# Commercial Break Launcher

**A home screen for Android TV, Google TV and Fire TV, built around [Commercial Break²](https://github.com/sirkuttin/commercial-break-break): ad-free streaming apps first, your other apps below.**

Early days: the launcher shows two rows, Commercial Break²'s services (Tubi, YouTube, Pluto TV, Paramount+) and the apps installed on the TV. Where it's going is in the [plan](docs/plan.md) and the [backlog](https://github.com/sirkuttin/commercial-break-launcher/issues).

## Try it

Build it (see [development](docs/development.md#build)) and install it with ADB:

```
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

On Android TV (e.g. the NVIDIA Shield) the next press of Home asks which home screen to use. Google TV and Fire TV don't offer that choice; until the launcher handles it (see the plan), open it like any app.

The services row needs Commercial Break² installed; without it the row says where to get it.

## For developers

How it works and how to build: **[docs/development.md](docs/development.md)**.

## License

Public domain, under [The Unlicense](LICENSE).
