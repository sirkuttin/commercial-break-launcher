# Commercial Break Launcher

Commercial Break Launcher is a home screen for Android TV. It puts your Commercial Break² services in Favorites, with your other apps below. Commercial Break² (CB²) and the launcher are two separate apps.

![Commercial Break Launcher home screen](docs/guide/home-screen.png)

The launcher has Favorites, Continue watching (when CB² provides items), Apps, TV shortcuts and a Now playing card when a supported app publishes a media session. There are no promoted films or apps on this home screen.

## Get it

Download the APK from [GitHub Releases](https://github.com/sirkuttin/commercial-break-launcher/releases). For setup and use, see the [user guide](docs/guide.md).

On Android TV devices such as the NVIDIA Shield, Android can ask which home screen to use when you press Home. Google TV and Fire TV do not offer that choice; open the launcher like an app there for now.

Commercial Break² is a separate companion app: [get Commercial Break²](https://github.com/sirkuttin/commercial-break-break).

## Build

Use JDK 17 or newer and Android SDK platform 37. Set `sdk.dir` in the untracked `local.properties`, then run:

```sh
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`. See [development notes](docs/development.md#build) for release signing and more.

## License

Public domain, under [The Unlicense](LICENSE).
