# Backlog

One card per feature, written so it can be decided without more questions. The bigger picture is in the [plan](plan.md).

- **Up next:** agreed, in order. Only these get built.
- **Proposed:** waiting for the owner's yes or no. Brought to the chat a few at a time.
- **Done:** finished, newest first, with the commit.
- **Later / dropped:** not now, with the reason.

Each card: **what you'd see**, **why**, **cost** (size of the job and its risks), **recommendation**, and the **verdict** once given.

## Up next

The milestone-2 cards below are designed in [the home-screen spec](design/home-screen-spec.md), section 7 ("Other situations": installing CB², a failed download, an update, CB² too old, no internet), shown in the message bar and Favorites.

### A written agreement between the two apps
*Milestone 2.* **What you'd see:** nothing new by itself. Behind it, Favorites shows exactly the services you chose in Commercial Break² (not all four), new TV services appear without a launcher update, and a too-old Commercial Break² is recognised. **Why:** today the launcher guesses (any CB² screen with a "service" label and a TV picture counts as a TV service) and can't see your choice at all, because CB² keeps it private; the guess breaks quietly if CB² changes. **Cost:** small to medium, in both projects. CB² adds a plain "tv" mark on each TV service, an agreement number, a small read-only list of your chosen services the launcher can ask for (and be told when it changes), and the setup way in from the card below. Both projects' notes describe it. Old CB² versions fall back to today's guess. **Recommendation:** yes, first: the other cards build on it. **Verdict:** yes (2026-11-30): "the CB² flow sounds good".

### Install Commercial Break² from the home screen
*Milestone 2.* **What you'd see:** when Commercial Break² isn't on the TV, Favorites shows one tile, "Get Commercial Break²" (the tile is there already; this card makes it install). Pressing it downloads the latest version from GitHub with a progress bar, then shows Android's own "Install?" screen. The first time, the launcher explains in one sentence that the TV must allow it to "install unknown apps" and opens that setting; when you come back it carries on by itself. **Why:** the first step from a fresh TV to ad-free TV; today you'd need a computer or a file manager. **Cost:** medium. CB² already does all of this for its own updates (download, checks that the file really is CB², install); the launcher copies that code. Risks: each kind of TV hides the "unknown apps" switch somewhere different (Fire TV under Developer options), Google's Play Protect may warn, and TVs older than Android 8 can't run CB² (the tile says so). **Recommendation:** yes. **Verdict:** yes (2026-11-30): "the CB² flow sounds good".

### First-time service choice, then straight back home
*Milestone 2.* **What you'd see:** right after the install (or the first press of a CB² tile), Commercial Break²'s own welcome and "Which services do you use?" screens; press Continue and you land back on the home screen with only the services you ticked in Favorites. CB²'s third step ("Add them to your home screen?") is skipped, since the launcher shows them anyway. **Why:** today you'd be left in CB²'s picker afterwards, and step 3 would say your launcher can't add tiles, which is confusing. **Cost:** small in the launcher; small in CB², which needs a new way in ("set up, then close and say what was chosen"). The screens are reused as they are. **Recommendation:** yes; it needs a CB² release first. **Verdict:** yes (2026-11-30): "the CB² flow sounds good".

### Commercial Break² updates on the home screen
*Milestone 2.* **What you'd see:** when a new Commercial Break² is out, a small "Commercial Break² v0.9.1 is available: Update / Later" bar on the home screen. Update downloads and installs it right there, with one "Update?" confirmation from Android. **Why:** today you only find out inside CB²'s picker, which the launcher mostly skips (services open directly), so updates could go unseen for months. **Cost:** small once the install card exists (same download and checks); asks GitHub at most once a day. Risk: both apps may offer the same update; harmless, and the launcher stops offering it once CB² has updated itself. **Recommendation:** yes. **Verdict:** yes (2026-11-30): "the CB² flow sounds good".

### Every failure says what happened and what to do
*Milestone 2.* **What you'd see:** short plain messages with one button, never a silent nothing: "Couldn't reach GitHub. Check the connection." (Try again), "The TV didn't allow the install." (Open settings), "Your Commercial Break² was installed from a different copy; uninstall it first." (Uninstall), "This Commercial Break² is too old for the launcher." (Update), "That service isn't in Commercial Break² any more." (Remove tile), "Commercial Break² needs Android 8 or newer." **Why:** installs and updates depend on the network, the TV's settings and Android's installer; when one fails, the person on the sofa needs the next step. **Cost:** small; CB²'s update screen already has most of these sentences. **Recommendation:** yes, built with each card above rather than at the end. **Verdict:** yes (2026-11-30): "the CB² flow sounds good".

### Now playing for Commercial Break²'s own players
*Milestone 2.* **What you'd see:** the Now playing card at the top of the home screen (picture, title, Pause/Play, Next) while a Commercial Break² service plays YouTube, Tubi, Pluto TV or Paramount+ in its web view, just as it shows for other apps today. **Why:** today CB²'s web pages publish no media session, so the launcher can't see them (the Shield showed none while YouTube CB² played); CB²'s native player already has one. **Cost:** small to medium, in the Commercial Break² repo, not the launcher: a MediaSession fed by the page's video element (title, picture, playing or paused, position, and Pause/Play/Next passed back to the page). **Recommendation:** yes. **Verdict:** yes (2026-11-30): "let's handle one and two here" (built from this project, in both repos).

### Picture-in-picture for every Commercial Break² service
*Milestone 2. The owner, 2026-11-30: "now playing for video only makes sense if we can fully support a service for PIP. we need to go hard on this".* **What you'd see:** watching anything in a Commercial Break² service (YouTube, Tubi, Pluto TV, Paramount+; in its web page or in CB²'s own player), Home shrinks the video into a corner window that keeps playing, picture only, never black; the launcher's Now playing card controls it (Pause/Play, Next) and selecting the card brings it back full screen. Opening another CB² service or starting another video closes the old window: one video at a time. On the Shield (Android TV) and the onn (Google TV). A CB² setting can turn the corner window off. **Why:** a Now playing card for a video you can't see makes no sense; with the window it's a remote for what you're watching. **Cost:** large, mostly in Commercial Break² (the web-view services can't go picture-in-picture today; its own player's window can get stuck and black); small in the launcher. Tested service by service on both TVs. **Verdict:** yes (2026-11-30), with these rules: Home always moves a playing video into the corner window (setting to turn it off), and a CB² video only has a Now playing card while its window is open. A video that stopped, or was left without a window, is Continue watching's job (later).

## Proposed

### Continue watching from Commercial Break²
*Milestone 2, after "A written agreement between the two apps". Spec section 5.4.* **What you'd see:** a row of what you were watching in Commercial Break²'s services, newest first, with time left and a progress bar; Select resumes where you left off. **Why:** the stock launchers' best feature, without the ads; Android doesn't let a launcher read other apps' lists, so only Commercial Break²'s. **Cost:** medium, in both projects (CB² has to share the list). **Recommendation:** yes, once the agreement exists; designed and liked in the prototype. **Note (2026-11-30):** this is also where a video goes that stopped or was left without a picture-in-picture window (the owner: "if a video stops and has no PIP, that might be a continue watching type deal").

### Home button on Google TV and Fire TV
*Milestone 1.* **What you'd see:** pressing Home on a Google TV or Fire TV lands on this launcher instead of Google's or Amazon's home screen. A one-time setup screen in the launcher walks you through turning on its "Home button" permission (an Android accessibility service). **Why:** neither system lets you choose a different home screen (only Android TV, like the Shield, does), so without this the launcher is just another app there. This is what makes it a launcher on most TVs. **Cost:** medium to large, the hardest item in milestone 1. It works the way Projectivy does: it notices the stock home screen appearing and replaces it, so the stock home screen may flash briefly. Risks, from Projectivy's experience (reviewed 2026-11-29): a Google TV update in March 2026 stopped Projectivy's Home takeover on some devices (switching its accessibility permission off and on fixed many, not all); the fallback people use is turning off Google's launcher over ADB. Amazon blocks replacing the Fire TV home screen; the usual way there is a remote button mapped to the launcher (Button Mapper and the like), so on Fire TV this may end up as a setup guide rather than a feature. Also wanted: start the launcher when the TV turns on (Projectivy's "Boot on Power"). **Needs a Google TV and a Fire TV to test on.** **Recommendation:** yes, after the items above, built so it can be switched off and the setup screen explains the fallbacks; I'll ask you to set up the test devices when we get here.

### Wallpaper, with rows fading when not focused
*Later. From Projectivy.* **What you'd see:** a picture behind the rows instead of the plain dark background, and the rows you're not in fade out a little. **Why:** it's most of what makes Projectivy look good, and the fading shows at a glance which row you're in. **Cost:** medium: picking pictures (bundled ones, or your own from a USB stick or URL), keeping text readable on any picture. **Recommendation:** later, after milestone 2; it's polish, not function.

### Inputs (HDMI) as tiles
*Later. From Projectivy.* **What you'd see:** on TVs with HDMI inputs (Google TV and Fire TV televisions, not the Shield or the onn), tiles for each input ("PlayStation", "Cable box") that switch to it in one press. **Why:** reviewers single this out in Projectivy; on a TV set it replaces digging through the input menu. **Cost:** medium, and only testable on an actual TV set. **Recommendation:** later, and only if you have such a TV to test on.

## Done

### Design D home screen (2026-11-30)
The cards "Home screen layout D", "TV shortcuts" and "Now playing", built to [the home-screen spec](design/home-screen-spec.md). Commits: groundwork `17c0cd4` (spec, Apps row order, CB² services added to favorites) and `d84516f` (the HomeRow interface); merges `7202351` (side-panel menu, hidden apps in All apps, "Came with the TV", Settings' CB² services), `272d8ac` (Now playing and TV shortcuts rows; then `b5993fd`, Settings' Show what's playing), `529f7e3` (layout D: rows, sizes, moving around, scrolling, focus rules), `e28e671` (message bar, no internet, Get CB² and dropped-service tiles, Show what's playing panel, no favorites); fixes `6d8d07d` (All apps tile's label centred) and `5a11245` (more room under each row).
- **Built:** rows lower on the screen; the Commercial Break² row gone, its services added to Favorites by themselves (seen once, never re-added; Settings adds removed ones back); the Apps row in a fixed order ending with an All apps tile; the page and rows scrolling only as far as the focus needs; Home, Back and waking up go to the first favorite; the menu as a side panel; Hide from home screen, with hidden apps dimmed in All apps (Show on home screen) and All apps' "Came with the TV"; Now playing (with Settings' Show what's playing for Notification access); TV shortcuts; the message bar (No internet); Get Commercial Break² and greyed dropped-service tiles.
- **Tested on the NVIDIA Shield (Android TV 11) and the onn 4K Pro (Google TV 14):** Favorites filled with the CB² services (in front of the existing favorites on the Shield); the Apps row's order with the All apps tile; page scrolling; TV shortcuts (Sleep now, Wi-Fi, Sound, All TV settings; Bluetooth and Picture don't resolve on either box, so they're left out); the side-panel menu; Hide from home screen and Show on home screen via All apps ("Came with the TV" split; hidden apps dimmed); the gear panel with Show what's playing first (the Shield hides the Notification access switch, so the panel shows the adb command); the notification bell only on the Shield; held Back opens the Settings side panel on the Shield but Google TV's full Settings screen on the onn.
- **Changed from the spec, owner-approved:** 16 dp more room under each row (`NAME_SPACE` 48), so the focused name doesn't sit on the next row's title.
- **Not yet tested:** the message bar's No internet (Wi-Fi can't be dropped while adb runs over Wi-Fi); a service dropped by CB²; Now playing with something playing (the Shield showed no media sessions while YouTube CB² played: CB²'s web-view YouTube publishes none, a Commercial Break² change, see the proposed card "Now playing for Commercial Break²'s own players").

### Milestone 1, second batch (2026-11-30, commit `b5000c3`)
Tested on the Shield. Partly superseded by "Home screen layout D" (the Commercial Break² row, the old Apps row order).
- **Top bar:** Search, All apps, notifications (the TV's own panel; no count, Android keeps it to system apps), network, gear, clock; Left/Right never jump out of it.
- **Focused tile's name** under its row.
- **Favorites** (any app, CB² services too; Move with a yellow outline), the **Apps** row, and **All apps** (grid with Apps, Games, Phone apps).
- **Hidden apps** in Settings; **Settings** as a panel on the right.
- **Hold Back** opens the TV's Settings panel (Sleep now first).
- **The launcher's own banner** (house, "Launcher", CB² mark; `tools/banner.ps1`).
- **Commercial Break² settings** from the gear, through CB²'s public settings entry (CB² 0.9.1+; greyed on older).

### Milestone 1 basics (2026-11-29, commit "Milestone 1 basics: gear and Settings, app menu, focus rules, tiles never cut off")
Tested on the Shield, at 1080p and at 720p.
- **Tiles never cut off:** a row scrolls a little further than Android would, so the focused tile at either end shows whole. *(Card: fix the cut-off tile.)*
- **720p:** same layout as 1080p, nothing clipped (Android scales by screen density). The Settings screen wasn't shot at 720p. *(Card: 720p check.)*
- **Gear and Settings:** changed by the owner from the agreed cards ("Settings button" and "Commercial Break²'s own tile"): instead of a Settings tile and a Commercial Break² settings tile, one gear in the top right corner (Up from the services row) opens the launcher's Settings, with links to Commercial Break²'s settings and the TV's settings, and the launcher's version. Commercial Break²'s own tile and the TV's Settings app left the Apps row. Fire TV's Settings still to be checked on a Fire TV.
- **App menu:** hold Select (or press Menu) on an app: Open, App info, Uninstall (apps that aren't part of the system), Hide. Hidden apps are under a "Hidden apps" tile at the end of the row (Open, Show in Apps). Held Select is told by the remote's key repeats, so it works with remotes, controllers and adb alike.
- **Focus rules:** back from an app, on the tile that opened it; Home while the home screen shows, and after the TV slept, on the first Commercial Break² service.

### Scaffold (2026-11-29, commit `032edde`)
Two rows working on the Shield.

## Later / dropped

- **Milestone 2: Commercial Break², rock solid:** install CB² from the launcher, run its first-time setup, a proper agreement between the two apps, CB² updates, clear failure messages. Cards come when milestone 1 is done.
- **Milestone 3: first release:** release key, self-updates, guide. Cards come after milestone 2.
- **Ideas for after the first release:** "continue watching" from Commercial Break², reordering, custom rows (Projectivy's categories), backing up and restoring the layout to another TV, voice search.
- **Not copying from Projectivy:** a paid tier, display calibration and multiple profiles; a side panel for Settings (worth a look later, but the full Settings screen is simpler for now).
- **Dropped: recommendation rows from other apps.** Android only lets the system launcher read them.
