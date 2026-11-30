# Home screen spec: design D (for the developers)

Everything the home screen shows and does, as approved by the owner on 2026-11-30, precise enough to build without guessing. Written by the designer; the owner reviewed every feature in the clickable prototype.

- **Try it:** the prototype (published as "Prototype: the home screen", built from `outputs/design/prototype-src.html`, local only). Keyboard: arrows = D-pad, Enter = Select (hold = menu), Esc = Back (hold = the TV's Settings), H = Home, P = music on/off, I = a TV set with HDMI inputs, N = many apps. It opens on design D. When this spec and the prototype disagree, **this spec wins**; tell the designer.
- **Pictures:** `outputs/design/mockups/v3-*.jpg` (design D) and the published "Mockups" page.
- **Background:** [`docs/design/research.md`](research.md).
- **How we work still applies** (`CLAUDE.md`): each feature becomes a backlog card, built in order, solid on the Shield before the next. Section 11 suggests the cards.

Sizes are in dp. On the Shield at 1080p, 1 dp = 2 px (screen 960 × 540 dp); the prototype is drawn in px, so halve its numbers.

---

## 1. The owner's decisions (2026-11-30)

| Decision | Owner's words |
|---|---|
| Design D: a page of rows, top to bottom: Now playing, Favorites, Continue watching, Apps, Inputs, TV shortcuts | "design d is great" |
| **No Commercial Break² row.** Its services go into Favorites automatically | "get rid of the commercial break row and just auto add them to favorites" |
| The Apps row of design A (your apps first, then the TV's own apps, games, phone apps, then All apps) | "option A is nice" |
| Now playing card | "now playing is sweet" |
| TV shortcuts row | "tv shortcuts are nice" |
| Rows start lower on the screen | "rows lower please" |
| App menu as a side panel, and everything else in the prototype | "i like the menu options and everything else i didn't mention" |
| Hidden apps stay findable in All apps, with "Show on home screen" | Found while testing: "i hid pandora … i wanted to go to all apps to find it and unhide it" |

Reversed earlier decisions: the Commercial Break² row (it existed "always"); the All apps grid stays, as before. Section 9 lists what changes in today's code.

---

## 2. The screen at a glance

```
 [mic] [all apps]                                  [bell 2] [wifi] [gear]  12:13
                         (space)
 Now playing                                    ← only while something plays
 [ Pandora art | Golden Hour / The Lanterns ][Pause][Next]
 Favorites
 [Tubi CB²][YouTube CB²][Pluto TV CB²][Paramount+ CB²][Pandora] …
 Continue watching                              ← from Commercial Break² only
 [The Long Road Home · 42 min left] [ … ] …
 Apps
 [Pandora][Plex][Plex Media Server][Projectivy][Play Movies][Play Store] … [Brave][Files] … [All apps]
 Inputs                                         ← only on TV sets with HDMI
 [HDMI 1 · PlayStation][HDMI 2 · Cable box] …
 TV shortcuts
 [Sleep now][Wi-Fi][Bluetooth][Picture][Sound][All TV settings]
```

A row appears only when it has something in it; no row ever shows an empty message. Rows are always in this order. The page scrolls up and down (section 4); each row scrolls sideways on its own when it's longer than the screen.

---

## 3. Sizes and spacing

| Thing | dp |
|---|---|
| Left and right margin | 46 |
| Banner tile (apps, favorites, Continue watching) | 164 × 92, corners 8 |
| Square tile (phone apps, Inputs, TV shortcuts, Now playing buttons) | 92 × 92, corners 8 |
| Now playing card | 340 × 92 (two banners and the gap) |
| Gap between tiles in a row | 12 |
| Row title | 18 sp bold, white; its top is 30 above the tiles |
| Space under each row's tiles (holds the focused tile's name) | 32 |
| Focused tile's name | 17 sp, 10 below the tile, left-aligned with it (right-aligned with it when the tile is in the right half of the screen) |
| First row title, page at the top | **145 from the top of the screen** ("rows lower") |
| Top bar | round buttons 44 at 12 from the top; clock 32 sp |
| Focused tile | grows to 110%, white outline 3; while moving: yellow outline (#FFD400) |
| Phone app icon inside its square | 48, centred |
| Square tile icon (shortcuts, inputs, buttons) | 32, label 11 sp under it, up to 2 lines |

Five banners make the full width exactly: 46 + 5 × 164 + 4 × 12 + 46 = 960. The focused tile's 10% growth must never touch the row title above it (that is why titles sit 30 above). At 720p the dp sizes are the same, so the layout is the same; check it.

---

## 4. Moving around (applies everywhere on the home screen)

- **Left / Right:** along the row. No wrapping at either end. Left from the first tile and Right from the last tile do nothing (the same fix the top bar just got: never jump into another row).
- **Up / Down:** to the row above or below, onto the tile whose centre is nearest horizontally. Up from the first row goes to the top bar (nearest button); Down from the top bar goes to the first row.
- **Rows slide sideways** only as far as needed for the focused tile to show whole (as today).
- **The page scrolls up and down:** at the top, the first row title is 145 dp down. While the focused row and its name fit on the screen with the page at the top, the page stays at the top. Otherwise the page moves so the focused row's tiles sit **246 dp** from the top of the screen (one row visible above, about one below), never past the end of the page. Smooth, about 200 ms.
- **Home:** page to the top, focus on the **first favorite** (or the first app if there are no favorites). Same after the TV wakes from sleep (today's rule, with "first CB² service" replaced by "first favorite").
- **Back on the home screen:** if the focus isn't on the first favorite, go there and scroll to the top. If it already is, nothing. **Hold Back:** the TV's Settings panel (unchanged).
- **Back from an app:** focus on the tile that opened it, page scrolled so it shows.
- **When a tile disappears** (hidden, uninstalled, removed from favorites, Continue watching item removed, Now playing ends): focus goes to the tile that took its place, or the one before it if it was the last; if the whole row went, to the same position in the row below (or above if it was the last row).
- **When a row appears above the focus** (Now playing starts while you're in Favorites): the focus stays on the same tile and the page adjusts so it doesn't jump under the remote.

---

## 5. The rows

### 5.1 Top bar (unchanged)

Left: Search (mic), All apps (grid). Right: notifications bell with count, network symbol (offline symbol when there's no network), gear, clock. Built as today (`TopBar.kt`), including the new rule that Left from the first button and Right from the last go nowhere.

### 5.2 Now playing

**What you see:** while any app plays music or video in the background (Pandora, Spotify, a YouTube video in the background), a row titled "Now playing" at the very top: one wide card (the track's artwork, or the app's banner if there is none; the title in 18 sp bold; artist and app name in 12 sp grey; a 4 dp progress bar along the bottom in #FFD54A when the app reports position and length), then a **Pause** (or **Play**) square and a **Next** square. The card goes away when playback stops; it stays while paused.

**What it does:**
- Select on the card: opens the playing app (its launch intent, or the session's `sessionActivity` if it has one).
- Pause/Play: toggles playback; the square changes between Pause and Play at once.
- Next: skips to the next track. Shown only if the app supports skipping (`PlaybackState.ACTION_SKIP_TO_NEXT`).
- No menu on these tiles.
- If two apps have sessions, show the one that is playing; if none is playing, the most recently paused one.

**How (Android):** `MediaSessionManager.getActiveSessions(ComponentName(this, NowPlayingListener::class.java))` with `addOnActiveSessionsChangedListener`, plus a `MediaController.Callback` per session for metadata and state. This requires the launcher to have **Notification access**: declare an empty `NotificationListenerService` (`NowPlayingListener`) in the manifest with `BIND_NOTIFICATION_LISTENER_SERVICE`.

**Turning it on (the permission):** without notification access the row simply never appears. Settings (gear) then shows an item **"Show what's playing"** ("Lets the home screen show music and videos playing in the background"), which opens `Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS`. Some TVs hide that screen (Projectivy users on Android 11 couldn't find it). If the intent doesn't resolve, the item instead shows one sentence: "This TV hides that switch. It can be turned on from a computer:" and the command `adb shell cmd notification allow_listener com.commercialbreakbreak.launcher/.NowPlayingListener`. When access is granted, the item disappears. *(The owner saw the card, not this setup step; show the owner the wording when it's built.)*

### 5.3 Favorites (with the Commercial Break² services in it)

**What you see:** the row titled "Favorites": the Commercial Break² services first (their banners, with the CB² mark already on them), then the apps the owner added (Pandora on the owner's Shield). Tiles are the 164 × 92 banners.

**Commercial Break² services are added by themselves:**
- The launcher remembers which services it has already seen (a set of component names, like favorites).
- When it finds a service it hasn't seen (on first start, or when CB² adds a new one later), it adds it to Favorites and marks it seen. On the **first** start they go at the **front**, in Commercial Break²'s order (Tubi, YouTube, Pluto TV, Paramount+). A service that appears **later** goes at the **end** of Favorites.
- Once in Favorites, a service is an ordinary favorite: it can be moved and removed like Pandora.
- A service the owner removed stays "seen" and is **never re-added by itself**. It can be added back from Settings (5.8) or from All apps (5.9).
- If Commercial Break² is uninstalled, its services disappear from the row but stay in the favorites list, so they come back in the same places if CB² is reinstalled.
- **Existing setups:** today's favorites keep their order; services not yet in Favorites are added at the front, in CB²'s order, before the existing ones. (On the owner's Shield: Tubi, Pluto TV, Paramount+, then YouTube CB² and Pandora where they were. The owner can move them.)
- When the two apps' written agreement exists (milestone-2 card "A written agreement between the two apps"), "services" means the services the user **chose** in Commercial Break², not every TV service CB² has. Until then, every TV service (today's rule in `Apps.kt`).

**Moving a favorite:** as today (menu, Move, Left/Right, Select or Back to put it down, yellow outline meanwhile).

### 5.4 Continue watching (from Commercial Break² only)

**What you see:** a row of 164 × 92 tiles, newest first, at most 10: a picture of the show or video filling the tile (or a dark gradient if there's none), the service's banner small in the top-left corner (48 × 27), the title (13 sp bold, up to 2 lines, white with a shadow), the time left in 10.5 sp ("42 min left", or "Live" for a live channel), and a 4 dp progress bar along the bottom in #FFD54A (none for live).

**What it does:**
- Select: opens that service in Commercial Break² at that item, where it was left.
- Hold Select: a menu with **Resume** and **Remove from Continue watching**. Removed items don't come back unless they are watched again.

**Where the data comes from:** only Commercial Break² can provide it (Android doesn't let a launcher read other apps' Continue watching; see section 10). Commercial Break² needs to share, per item: an id, the service, the title, a picture (a content URI or URL), position and length (or "live"), the time it was last watched, and an intent that resumes it. Proposed as part of the milestone-2 "written agreement" (a read-only content provider in CB², with change notifications). **Until CB² provides it, the row doesn't appear.** This needs work in the Commercial Break² repo too; agree the fields with it first.

### 5.5 Apps

**What you see:** one row titled "Apps", in this order:
1. TV apps **you installed** (not part of the system, not games), A to Z.
2. TV apps that **came with the TV** (system apps: `FLAG_SYSTEM`, including updated system apps), A to Z.
3. **Games** (`ApplicationInfo.CATEGORY_GAME` or the old `FLAG_IS_GAME`, as All apps decides now), A to Z.
4. **Phone apps** (only a phone launcher entry, no TV banner) as 92 × 92 squares with the icon, A to Z.
5. An **All apps** tile (164 × 92, dark, dashed outline, grid icon and "All apps") that opens All apps.

No titles between the groups inside the row. Left out, as today: hidden apps, the launcher itself, Commercial Break² (reached from Settings), the TV's Settings app. CB² services are never in this row (they're in Favorites). An app can be both a favorite and in Apps.

The order is fixed: no Move in this row (the owner arranges things in Favorites). On the Shield it starts: Pandora, Plex, Plex Media Server, Projectivy Launcher, Google Play Movies & TV, Google Play Store, Live Channels, Photos & Videos, GeForce NOW, Google Play Games, Brave, Files, Input Viewer, All apps. On Fire TV, check that Amazon's own apps land in group 2.

### 5.6 Inputs (TV sets only)

**What you see:** on TVs with HDMI inputs (Google TV and Fire TV televisions; **not** the Shield or the onn), a row titled "Inputs" of 92 × 92 squares: the input icon and the input's name ("HDMI 1 · PlayStation" when the TV knows a name, else "HDMI 1").

**What it does:** Select switches the TV to that input. No menu.

**How:** `TvInputManager.getTvInputList()`, keeping `TvInputInfo.TYPE_HDMI` inputs that aren't hidden (`isHidden(context)`), labelled with `loadCustomLabel` or `loadLabel`, ordered by HDMI number. Select: `Intent(Intent.ACTION_VIEW, TvContract.buildChannelUriForPassthroughInput(inputId))`. **Untested: needs a TV set.** This is the existing backlog card "Inputs (HDMI) as tiles"; build it only when there's a TV set to test on. If the list is empty, there's no row.

### 5.7 TV shortcuts

**What you see:** the last row, "TV shortcuts", of 92 × 92 squares with an icon and a label: **Sleep now, Wi-Fi, Bluetooth, Picture, Sound, All TV settings**, plus **Inputs** on TVs with HDMI inputs. A shortcut appears only if its screen exists on that TV (the intent resolves).

| Tile | Opens |
|---|---|
| Sleep now | See below |
| Wi-Fi | `Settings.ACTION_WIFI_SETTINGS` |
| Bluetooth | `Settings.ACTION_BLUETOOTH_SETTINGS` |
| Picture | `Settings.ACTION_DISPLAY_SETTINGS` (on TV sets, the TV's picture settings if they answer it) |
| Sound | `Settings.ACTION_SOUND_SETTINGS` |
| Inputs | The TV's own input picker, if the TV has one that another app can open (check on a TV set; otherwise leave the tile out) |
| All TV settings | `Settings.ACTION_SETTINGS` (on the Shield, the side panel with Sleep now first, as hold Back) |

**Sleep now:** a launcher can't put the TV to sleep by itself without a system permission. Until the accessibility service from the "Home button on Google TV and Fire TV" card exists, Sleep now opens the same panel as hold Back (Sleep now is its first item, so it's Select, Select). Once that service exists, try `AccessibilityService.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)` (Android 9+) on the Shield; if it really puts the TV to sleep, use it for one-press sleep. Report to the owner what Sleep now does before shipping it: the label promises one press.

No menu on these tiles.

### 5.8 The menu (hold Select, or the Menu button)

A **side panel on the right** (like Settings: 380 dp wide, the home screen dimmed behind it), with the tile's banner (or icon) and name at the top, then the items as 18 sp rows; the focused item has a white outline. Back closes it. Items depend on the tile:

| Tile | Items, in order |
|---|---|
| An app, on the home screen | Open · Add to favorites / Remove from favorites · Move (in Favorites only) · App info · Uninstall (not for system apps) · **Hide from home screen** ("It stays in All apps") |
| A Commercial Break² service in Favorites | Open · Remove from favorites · Move |
| An app in All apps | Open · **Show on home screen** (hidden apps only, right after Open) · Add to favorites / Remove from favorites (not for hidden apps) · App info · Uninstall · Hide from home screen (apps that aren't hidden) |
| Continue watching | Resume · Remove from Continue watching |
| Now playing, Inputs, TV shortcuts, All apps tile | No menu |

Short messages after an action (a toast at the bottom, about 3 s):
- Add to favorites: "Pandora added to Favorites, at the end of the row."
- Remove a service from favorites: "Tubi CB² removed. Add it back from the gear: Settings, Commercial Break² services."
- Hide: "Pandora is hidden from the home screen. It's still in All apps."
- Show on home screen: "Pandora is back on the home screen."

### 5.9 Hiding and getting an app back

- **Hide from home screen** takes the app out of Favorites and Apps on the home screen (Favorites remembers its place, so it comes back there).
- **All apps still lists it**, in its normal place, its picture at 35% opacity with a "Hidden" pill (11 sp, white on black, bottom-right corner); its focused name reads "Pandora (hidden from the home screen)".
- Its menu in All apps has **Show on home screen** right after Open.
- Settings keeps "Hidden apps" as a second way back (as today).

### 5.10 All apps

As today (`AllAppsActivity`: a grid, five banners across, sections, phone apps as squares eight across), with two changes:
- The **Apps** section is split like the Apps row: apps you installed, then a small grey sub-title **"Came with the TV"** (13 sp, #9A9AA2) and the system apps. Then Games, then Phone apps.
- **Hidden apps are included** (5.9).

Back returns to the home screen, focus on whatever opened All apps (the top-bar button or the All apps tile).

### 5.11 Settings (the gear)

The side panel as today, items in this order, each shown only when it applies:
1. **Commercial Break² services** ("2 not in Favorites"), while any CB² service isn't in Favorites: a list of those services; Select adds one back at the end of Favorites.
2. **Show what's playing**, while the launcher doesn't have notification access (5.2).
3. **Hidden apps**, while any app is hidden (as today).
4. **Commercial Break² settings** (as now in `SettingsActivity`: CB²'s own settings screen on 0.9.1 and newer; dimmed with "Needs Commercial Break² 0.9.1 or newer" on older; "Get Commercial Break²" when it isn't installed).
5. **TV settings**.
6. The launcher's version.

---

## 6. Flows, step by step

1. **First start (CB² installed):** home screen, rows lower; Favorites holds the four services (Tubi first, focused); Apps below; TV shortcuts at the bottom; no Now playing (nothing plays, or no permission); no Continue watching until CB² provides it.
2. **Open and come back:** Select on a tile → the app opens → Back (or the app closes) → home, focus on the same tile, page scrolled to it.
3. **Add a favorite:** in Apps, hold Select → Add to favorites → toast; the tile appears at the end of Favorites; focus stays in Apps on the same app.
4. **Move a favorite:** hold Select → Move → Left/Right → Select (or Back) to put it down.
5. **Remove a service and get it back:** hold Select on Tubi CB² → Remove from favorites → toast → gear → Commercial Break² services → Tubi CB² → it's back at the end of Favorites.
6. **Hide and unhide:** hold Select on Pandora → Hide from home screen → toast → All apps (top-bar button or the tile at the end of Apps) → Pandora is dimmed with "Hidden" → hold Select → Show on home screen → Back → Pandora is back in Favorites (same place) and Apps.
7. **Resume a show:** Down to Continue watching → Select on "The Long Road Home" → Tubi CB² opens at 42 minutes left.
8. **Control music:** Pandora playing → Home → the Now playing card is at the top → Pause → (Play) → Next → Select on the card opens Pandora.
9. **Switch input (TV set):** Down to Inputs → Select on "HDMI 1 · PlayStation" → the TV shows HDMI 1.
10. **Sleep:** hold Back → Select (Sleep now) → the TV sleeps → any key → home, focus on the first favorite. Or TV shortcuts → Sleep now (5.7).
11. **Commercial Break² adds a service:** CB² updates with a new TV service → the launcher notices (package update broadcast, as it already listens) → the service appears at the end of Favorites.
12. **App installed or removed while the home screen shows:** Apps updates in place (new app in its group, A to Z); the focus doesn't jump.

---

## 7. States not designed yet (interim rules; ask the owner before shipping)

The owner hasn't seen these screens yet. Until the designer draws them, build these plain versions:

| State | Interim behaviour |
|---|---|
| Commercial Break² not installed | Favorites starts with a "Get Commercial Break²" tile (164 × 92, CB²'s style). Select: today's behaviour (where to get it); the milestone-2 card "Install Commercial Break² from the home screen" replaces it with a real install. No Continue watching. |
| Commercial Break² too old for the agreement | Services as today (the guess in `Apps.kt`); no Continue watching. |
| No network | Offline symbol in the top bar (exists). Continue watching keeps showing what CB² last shared. |
| No favorites at all (all removed) | No Favorites row; Home and Back go to the first app. |
| Commercial Break² update available | Not on the home screen yet (milestone-2 card "Commercial Break² updates on the home screen"). |

Note for whoever plans milestone 2: the cards "Install Commercial Break² from the home screen" and "First-time service choice" in the backlog say "the Commercial Break² row". With that row gone, they mean **Favorites**: the "Get Commercial Break²" tile sits in Favorites, and the services you choose land in Favorites.

---

## 8. Looks

- Background as today (#141416), no wallpaper yet (separate proposed card).
- Row titles 18 sp bold white; the "Came with the TV" sub-title in All apps 13 sp #9A9AA2.
- Panels (menu, Settings): #202024, items #2A2A30 with corners 10, focused item white outline 3, dimmed home screen behind at 62% black.
- Yellow (#FFD54A) only for progress bars; yellow (#FFD400) outline only while moving a favorite.
- No ads, no promoted content, ever.

---

## 9. What changes in today's code

- `HomeActivity`: remove the Commercial Break² row; add the auto-add rule to Favorites; new rows (Now playing, Continue watching, Inputs, TV shortcuts) behind their own cards; Apps row order (section 5.5) and its All apps tile; rows start 145 dp down; vertical page scrolling rule (section 4); Home/Back/after-sleep focus to the first favorite; Back to the top.
- `AppMenu`: side panel instead of the centred dialog; "Hide" becomes "Hide from home screen"; All apps menu gains "Show on home screen".
- `AllAppsActivity`: "Came with the TV" split; hidden apps shown dimmed.
- `SettingsActivity`: "Commercial Break² services" and "Show what's playing" items.
- `Apps`: a "seen services" set; the auto-add; groups for the Apps row; `FLAG_SYSTEM` check.
- Manifest: `NowPlayingListener` (notification listener service) for Now playing.
- `TopBar`: unchanged.

---

## 10. What Android allows (so nobody promises more)

- **Continue watching from other apps (Netflix, Plex …): not possible.** Android's Watch Next list is for the system launcher; reading it needs system-level permissions a normal app can't get ([TvProvider manifest](https://android.googlesource.com/platform/packages/providers/TvProvider/+/93b0278/AndroidManifest.xml), [Watch Next docs](https://developer.android.com/training/tv/discovery/watch-next-add-programs)). Only Commercial Break²'s own history is ours.
- **Now playing** needs notification access, a switch some TVs hide ([Projectivy users, 2025](https://redlib.ssps.io/r/Projectivy_Launcher/comments/1knerxm/exact_adb_commant_to_grant_notification_access)).
- **One-press Sleep** needs a system permission or the accessibility service (5.7).
- **Inputs** only exist on TV sets; untested until we have one.

---

## 11. Suggested backlog cards, in order

1. **Home screen layout D** (milestone 1): CB² row out, services auto-added to Favorites, Apps row order with the All apps tile, rows lower, page scrolling, focus rules, side-panel menu, hide/unhide via All apps, "Came with the TV" in All apps, Settings "Commercial Break² services". *Medium.*
2. **TV shortcuts** (milestone 1): the row, with Sleep now as the panel for now. *Small.*
3. **Now playing** (milestone 1 or later): the card, the permission item in Settings. *Small to medium.*
4. **Continue watching from Commercial Break²** (milestone 2, after "A written agreement between the two apps"): the row and its menu; the CB² side in its own repo. *Medium.*
5. **Inputs** (later; needs a TV set): the row and the Inputs shortcut. *Medium.*
6. **The unusual states** (section 7): the designer draws them first.

---

## 12. Checks before calling a card done

On the Shield, at 1080p and 720p, with screenshots for the owner:

1. First screen: top bar, space, the first rows; nothing clipped; the focused tile never touches a title.
2. Down through every row to the last TV shortcut: the page moves as in section 4; the focused tile and its name always fully visible; Up all the way back works.
3. Home from anywhere and after sleep: top of the page, first favorite. Back from the bottom: the same.
4. Fresh install with CB²: the four services in Favorites, in CB²'s order. Existing setup (YouTube CB² and Pandora as favorites): the others added at the front. A service removed stays removed after a restart, a reboot and a CB² update; Settings brings it back.
5. Apps row order matches 5.5; a newly installed app appears in its group; an uninstalled one leaves without the focus jumping.
6. Hide from the home screen, find it dimmed in All apps, Show on home screen: back in its old Favorites place.
7. Now playing: Pandora playing → card appears; Pause, Play, Next work; stop → card goes; without notification access → no row, and the Settings item works (or explains the adb command on this TV).
8. TV shortcuts: each tile opens its screen; tiles whose screen doesn't exist aren't shown; Sleep now does what the owner was told.
9. Menus: right items per tile kind (5.8); Back closes; the toasts read as written.
10. 40+ apps (or temporary fake ones): scrolling stays smooth.
