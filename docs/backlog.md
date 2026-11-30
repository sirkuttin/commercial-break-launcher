# Backlog

Loose list, newest ideas at the bottom of each section. Tick when done; the bigger picture is in the [plan](plan.md).

## Milestone 1: a basic launcher you can live with

- [ ] Home on Google TV: accessibility service that replaces the stock home screen, and a setup screen to turn it on. **Needs a Google TV test device.**
- [ ] Home on Fire TV: the same, checked on Fire OS 7 and 8. **Needs a Fire TV.**
- [ ] A way into the TV's Settings (and decide what else from the stock home screen needs a button: inputs, notifications, sleep).
- [ ] Long-press menu on an app: open, app info, uninstall, hide.
- [ ] Hidden apps: a place to bring them back.
- [ ] Coming back from an app: decide where the focus goes (now: the tile you left; Home while on the home screen: the first service).
- [ ] The focused tile at the end of a row is cut off on the right.
- [ ] Check tile size and text on a 720p screen.
- [ ] Should Commercial Break²'s own tile (its picker) show in Apps, now that its services have their own row?
- [ ] The launcher's own banner and icon (it uses Commercial Break²'s as a placeholder).

## Milestone 2: Commercial Break², rock solid

- [ ] Install Commercial Break² from its GitHub releases from the "Get Commercial Break²" tile (download, check, install, "Install unknown apps" prompt).
- [ ] Run Commercial Break²'s first-run service choice from the launcher and come back to the home screen.
- [ ] An explicit contract with Commercial Break² for which services are TV services and which you chose (today: `service` meta-data plus a banner). Needs a change in Commercial Break² too.
- [ ] Show and install Commercial Break² updates.
- [ ] Clear messages for every failure: download, install refused, Commercial Break² too old, a service gone.

## Milestone 3: first release

- [ ] Release key and signed release builds.
- [ ] Self-update from GitHub releases.
- [ ] GitHub repository, guide with screenshots, release notes.

## Later

- [ ] "Continue watching" from Commercial Break².
- [ ] Favourites and reordering.
- [ ] Clock and status bar.
- [ ] Wallpaper.
- [ ] Voice search.
