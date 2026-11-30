# Backlog

One card per feature, written so it can be decided without more questions. The bigger picture is in the [plan](plan.md).

- **Up next:** agreed, in order. Only these get built.
- **Proposed:** waiting for the owner's yes or no. Brought to the chat a few at a time.
- **Done:** finished, newest first, with the commit.
- **Later / dropped:** not now, with the reason.

Each card: **what you'd see**, **why**, **cost** (size of the job and its risks), **recommendation**, and the **verdict** once given.

## Up next

### Home screen layout D
*Milestone 1. Designed and approved in the designer's prototype (2026-11-30); full detail in [the home-screen spec](design/home-screen-spec.md).* **What you'd see:** rows lower on the screen; the Commercial Break² row gone, its services added to Favorites by themselves (first start: at the front; a new service later: at the end; one you removed stays removed, and Settings can add it back); the Apps row in a fixed order (your apps, then the TV's own apps, then games, then phone apps, then an All apps tile); the page scrolling so the focused row sits a little below the top; Home, Back and waking up go to the first favorite; the menu as a side panel; "Hide from home screen", with hidden apps still in All apps (dimmed, "Show on home screen"); All apps splitting off "Came with the TV". **Why:** the owner's verdict on the design. **Cost:** medium. **Verdict:** yes (2026-11-30): "design d is great", "get rid of the commercial break row and just auto add them to favorites", "option A is nice", "rows lower please", "i like the menu options and everything else".

### TV shortcuts
*Milestone 1. Spec section 5.7.* **What you'd see:** the last row: Sleep now, Wi-Fi, Bluetooth, Picture, Sound, All TV settings (each only if the TV has that screen). Sleep now opens the TV's Settings panel with Sleep now first, until a one-press sleep is possible. **Why:** quick ways into the settings people use most. **Cost:** small. **Verdict:** yes (2026-11-30): "tv shortcuts are nice".

### Now playing
*Milestone 1. Spec section 5.2.* **What you'd see:** while music or a video plays in the background, a "Now playing" card at the top (picture, title, app) with Pause/Play and Next. It needs a one-time "notification access" switch; Settings offers it ("Show what's playing"), or explains the command for TVs that hide the switch. **Why:** control what's playing without opening the app. **Cost:** small to medium. **Verdict:** yes (2026-11-30): "now playing is sweet".

### A written agreement between the two apps
*Milestone 2.* **What you'd see:** nothing new by itself. Behind it, the Commercial Break² row shows exactly the services you chose in Commercial Break² (not all four), new TV services appear without a launcher update, and a too-old Commercial Break² is recognised. **Why:** today the launcher guesses (any CB² screen with a "service" label and a TV picture counts as a TV service) and can't see your choice at all, because CB² keeps it private; the guess breaks quietly if CB² changes. **Cost:** small to medium, in both projects. CB² adds a plain "tv" mark on each TV service, an agreement number, a small read-only list of your chosen services the launcher can ask for (and be told when it changes), and the setup way in from the card below. Both projects' notes describe it. Old CB² versions fall back to today's guess. **Recommendation:** yes, first: the other cards build on it. **Verdict:** yes (2026-11-30): "the CB² flow sounds good".

### Install Commercial Break² from the home screen
*Milestone 2.* **What you'd see:** when Commercial Break² isn't on the TV, its row shows one tile, "Get Commercial Break²". Pressing it downloads the latest version from GitHub with a progress bar, then shows Android's own "Install?" screen. The first time, the launcher explains in one sentence that the TV must allow it to "install unknown apps" and opens that setting; when you come back it carries on by itself. **Why:** the first step from a fresh TV to ad-free TV; today you'd need a computer or a file manager. **Cost:** medium. CB² already does all of this for its own updates (download, checks that the file really is CB², install); the launcher copies that code. Risks: each kind of TV hides the "unknown apps" switch somewhere different (Fire TV under Developer options), Google's Play Protect may warn, and TVs older than Android 8 can't run CB² (the tile says so). **Recommendation:** yes. **Verdict:** yes (2026-11-30): "the CB² flow sounds good".

### First-time service choice, then straight back home
*Milestone 2.* **What you'd see:** right after the install (or the first press of a CB² tile), Commercial Break²'s own welcome and "Which services do you use?" screens; press Continue and you land back on the home screen with only the services you ticked in the Commercial Break² row. CB²'s third step ("Add them to your home screen?") is skipped, since the launcher shows them anyway. **Why:** today you'd be left in CB²'s picker afterwards, and step 3 would say your launcher can't add tiles, which is confusing. **Cost:** small in the launcher; small in CB², which needs a new way in ("set up, then close and say what was chosen"). The screens are reused as they are. **Recommendation:** yes; it needs a CB² release first. **Verdict:** yes (2026-11-30): "the CB² flow sounds good".

### Commercial Break² updates on the home screen
*Milestone 2.* **What you'd see:** when a new Commercial Break² is out, a small "Commercial Break² v0.9.1 is available: Update / Later" bar on the home screen. Update downloads and installs it right there, with one "Update?" confirmation from Android. **Why:** today you only find out inside CB²'s picker, which the launcher mostly skips (services open directly), so updates could go unseen for months. **Cost:** small once the install card exists (same download and checks); asks GitHub at most once a day. Risk: both apps may offer the same update; harmless, and the launcher stops offering it once CB² has updated itself. **Recommendation:** yes. **Verdict:** yes (2026-11-30): "the CB² flow sounds good".

### Every failure says what happened and what to do
*Milestone 2.* **What you'd see:** short plain messages with one button, never a silent nothing: "Couldn't reach GitHub. Check the connection." (Try again), "The TV didn't allow the install." (Open settings), "Your Commercial Break² was installed from a different copy; uninstall it first." (Uninstall), "This Commercial Break² is too old for the launcher." (Update), "That service isn't in Commercial Break² any more." (Remove tile), "Commercial Break² needs Android 8 or newer." **Why:** installs and updates depend on the network, the TV's settings and Android's installer; when one fails, the person on the sofa needs the next step. **Cost:** small; CB²'s update screen already has most of these sentences. **Recommendation:** yes, built with each card above rather than at the end. **Verdict:** yes (2026-11-30): "the CB² flow sounds good".

## Proposed

### Continue watching from Commercial Break²
*Milestone 2, after "A written agreement between the two apps". Spec section 5.4.* **What you'd see:** a row of what you were watching in Commercial Break²'s services, newest first, with time left and a progress bar; Select resumes where you left off. **Why:** the stock launchers' best feature, without the ads; Android doesn't let a launcher read other apps' lists, so only Commercial Break²'s. **Cost:** medium, in both projects (CB² has to share the list). **Recommendation:** yes, once the agreement exists; designed and liked in the prototype.

### Home button on Google TV and Fire TV
*Milestone 1.* **What you'd see:** pressing Home on a Google TV or Fire TV lands on this launcher instead of Google's or Amazon's home screen. A one-time setup screen in the launcher walks you through turning on its "Home button" permission (an Android accessibility service). **Why:** neither system lets you choose a different home screen (only Android TV, like the Shield, does), so without this the launcher is just another app there. This is what makes it a launcher on most TVs. **Cost:** medium to large, the hardest item in milestone 1. It works the way Projectivy does: it notices the stock home screen appearing and replaces it, so the stock home screen may flash briefly. Risks, from Projectivy's experience (reviewed 2026-11-29): a Google TV update in March 2026 stopped Projectivy's Home takeover on some devices (switching its accessibility permission off and on fixed many, not all); the fallback people use is turning off Google's launcher over ADB. Amazon blocks replacing the Fire TV home screen; the usual way there is a remote button mapped to the launcher (Button Mapper and the like), so on Fire TV this may end up as a setup guide rather than a feature. Also wanted: start the launcher when the TV turns on (Projectivy's "Boot on Power"). **Needs a Google TV and a Fire TV to test on.** **Recommendation:** yes, after the items above, built so it can be switched off and the setup screen explains the fallbacks; I'll ask you to set up the test devices when we get here.

### Wallpaper, with rows fading when not focused
*Later. From Projectivy.* **What you'd see:** a picture behind the rows instead of the plain dark background, and the rows you're not in fade out a little. **Why:** it's most of what makes Projectivy look good, and the fading shows at a glance which row you're in. **Cost:** medium: picking pictures (bundled ones, or your own from a USB stick or URL), keeping text readable on any picture. **Recommendation:** later, after milestone 2; it's polish, not function.

### Inputs (HDMI) as tiles
*Later. From Projectivy.* **What you'd see:** on TVs with HDMI inputs (Google TV and Fire TV televisions, not the Shield or the onn), tiles for each input ("PlayStation", "Cable box") that switch to it in one press. **Why:** reviewers single this out in Projectivy; on a TV set it replaces digging through the input menu. **Cost:** medium, and only testable on an actual TV set. **Recommendation:** later, and only if you have such a TV to test on.

## Done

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
