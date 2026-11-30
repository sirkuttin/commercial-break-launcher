# The agreement between Commercial Break² and the launcher (contract 1)

What Commercial Break² (CB², package `com.commercialbreakbreak.app`, repo `C:\REPOS\braveTV`) offers the launcher (`com.commercialbreakbreak.launcher`), and how the launcher uses it. Changing any of it means changing both apps and raising the contract number. Backlog card: "A written agreement between the two apps".

## 1. Which CB² this is

- Application meta-data `com.commercialbreakbreak.contract` = `1` (an integer). Missing: an older CB²; the launcher falls back to its guess (exported activities with a `service` meta-data and a TV banner) and offers an update.

## 2. TV services

- Every TV service activity (`TubiCB2`, `YouTubeCB2`, `PlutoCB2`, `ParamountCB2`, and future ones) keeps its `service` meta-data (the id: `tubi`, `youtube`, `pluto`, `paramount`) and gains meta-data `tv` = `true`. Phone-only services don't get it.

## 3. The services list (read-only content provider)

- Authority `com.commercialbreakbreak.app.launcher`, exported, no permission (the data isn't sensitive; the launcher is signed with a different key, so a signature permission can't work), read-only (insert/update/delete throw `UnsupportedOperationException`).
- `content://com.commercialbreakbreak.app.launcher/services`: one row per TV service, in CB²'s order, columns:
  - `id` (String: `tubi`, …)
  - `component` (String: flattened component name of the service's activity, e.g. `com.commercialbreakbreak.app/.TubiCB2`)
  - `label` (String: "Tubi CB²")
  - `chosen` (Int 1/0: ticked in CB²'s "Which services do you use?")
  - `set_up` (Int 1/0: CB²'s first-run service choice has been completed; same value on every row)
- CB² calls `contentResolver.notifyChange(uri, null)` whenever the choice changes (`ServiceChoice.setTvChosen` and first-run completion), so the launcher can register a `ContentObserver`.
- The launcher declares `<provider android:authorities="com.commercialbreakbreak.app.launcher" />` in its `<queries>`.

## 4. Setup, then come back

- Exported activity answering action `com.commercialbreakbreak.app.action.SETUP` (category DEFAULT), started by the launcher with `setPackage("com.commercialbreakbreak.app")` and `startActivityForResult`.
- It shows CB²'s own welcome and "Which services do you use?" steps (`TvSetup`), **without** the third step ("Add them to your home screen?"), then finishes with `RESULT_OK` and a String array extra `services` (the chosen ids). Back before the end: `RESULT_CANCELED`.
- If CB² is already set up, it opens straight on the choice step (as "Choose services" does), so the launcher can also use it to change the choice.
- It never shows CB²'s picker.

## 5. Settings (exists since CB² 0.9.1)

- Action `com.commercialbreakbreak.app.action.SETTINGS` with `setPackage`, optional String extra `service` (`tubi`, `youtube`, `pluto`, `paramount`, `controller`). Unchanged.

## 6. Now playing

- While a service's web page (or CB²'s own player) plays audio or video, CB² keeps an active media session for it: PlaybackState (state, position, speed, update time; actions PLAY, PAUSE, PLAY_PAUSE, SEEK_TO, and SKIP_TO_NEXT only when there is a next item), MediaMetadata (TITLE, ARTIST = channel/show/service name, DURATION unless live, ART or ART_URI), and a `sessionActivity` that brings that service back as it was. Released or inactive when playback ends or the service closes. The launcher finds it with `MediaSessionManager.getActiveSessions` (notification access).

- **Video only while it's on screen** (2026-11-30): a CB² video's session is active only while the video is visible, full screen or in its picture-in-picture window. Home moves a playing video into the window (unless the user turned that off), so the session stays and keeps playing; when the window closes, or the video was left without one, the session ends and the launcher's card goes. A stopped video is Continue watching's, later. One CB² video at a time: opening another service or video closes the old window.

## How the launcher uses it

- With contract ≥ 1: the services and choice come from the provider. Favorites gets the **chosen** services (home-screen spec 5.3: first time at the front in CB²'s order; a service chosen later at the end; one the user removed from Favorites stays removed). Unchosen services aren't added and aren't marked seen, so choosing them later in CB² adds them.
- Without it: today's guess, every TV service, and a message-bar offer to update CB².
- Installing CB², the first-time setup and updates: home-screen spec section 7.
