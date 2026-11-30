# Backlog

One card per feature, written so it can be decided without more questions. The bigger picture is in the [plan](plan.md).

- **Up next:** agreed, in order. Only these get built.
- **Proposed:** waiting for the owner's yes or no. Brought to the chat a few at a time.
- **Done:** finished, newest first, with the commit.
- **Later / dropped:** not now, with the reason.

Each card: **what you'd see**, **why**, **cost** (size of the job and its risks), **recommendation**, and the **verdict** once given.

## Up next

### Clock and Wi-Fi next to the gear
*Milestone 1. From Projectivy.* **What you'd see:** the time, and a Wi-Fi (or Ethernet) symbol, in the top right corner next to the gear, as Projectivy shows them. A crossed-out symbol when the TV is offline. **Why:** the stock home screens show the time; without it you'd lose it, and "no network" is the first thing to know when a service won't load. **Cost:** small. **Recommendation:** yes. **Verdict:** yes (2026-11-29).

### The focused tile's name under its row
*Milestone 1. From Projectivy.* **What you'd see:** the name of the focused tile ("YouTube CB²", "GeForce NOW") in large text under its row. Banners without text (or with a logo only) become clear. **Why:** many banners are just a logo; Projectivy does this and it reads well from the sofa. **Cost:** small. **Recommendation:** yes. **Verdict:** yes (2026-11-29).

### Favorites row and an All apps grid
*Milestone 1. From your Projectivy setup and the Shield's stock launcher (both seen 2026-11-29).* **What you'd see:** the top row is your Commercial Break² services first, then any apps you add (hold Select on an app: "Add to favorites"), like Pandora in your Projectivy Favorites. Below it, instead of one long row of every app, an "All apps" tile opens a grid of everything installed, six across, with games in their own section, as the stock launcher's Apps tab does. Favorites can be moved (hold Select: "Move", arrows, Select to drop), as on the stock launcher. **Why:** your own setups put CB² and Pandora together, so the top row is really "what I watch"; and with 30+ apps one long row is many presses to scroll, while a grid is quick. **Cost:** medium (a remembered list and order, the grid screen, Move). **Recommendation:** yes. Open question: does the top row stay titled "Commercial Break²" with other apps in it? I'd call it "Favorites" with the CB² services always first. **Verdict:** yes (2026-11-29). Owner's change: the Commercial Break² services keep their own row; a Favorites row goes above it, and any app can be added to it, CB² services included. The top of the home screen is then Favorites, then Commercial Break², and All apps opens the grid.

### Phone-only apps in their own section
*Milestone 1. From Projectivy.* **What you'd see:** apps that only have a phone-style entry (no TV banner; Brave, Files on the Shield) get their own section of smaller square icons ("Phone apps") at the end of All apps, instead of grey cards among the TV apps. (The stock launcher doesn't show them at all.) **Why:** they have no TV banner, so they're drawn as an icon on a grey card, which makes the Apps row look patchy; they're also often awkward with a remote. Fire TV has many of these. **Cost:** small. **Recommendation:** yes. **Verdict:** yes (2026-11-29).

### Hidden apps in Settings instead of a tile
*Milestone 1.* **What you'd see:** the "Hidden apps" tile leaves the end of the Apps row; hidden apps are listed under the gear's Settings instead ("Hidden apps", with Open and Show in Apps as now). **Why:** the Settings screen has no launcher settings of its own yet, and hidden apps are a setting more than a destination; the row stays only apps. **Cost:** tiny. **Recommendation:** yes, but it's a matter of taste: the tile is easier to find, Settings is tidier. **Verdict:** yes (2026-11-29).

### Notifications: a bubble next to the gear
*Milestone 1. From the Shield's stock launcher.* **What you'd see:** a small number next to the gear when the TV has notifications (2 on the Shield today: "New features available now" and "USB debugging connected"); selecting it opens the TV's own notifications panel, the same one the stock launcher opens. **Why:** without the stock home screen there'd be no way to see them. **Cost:** small if Android TV lets another app open that panel (it belongs to Google's recommendations app, not the launcher) and read the count; medium to large otherwise (a permission you'd switch on and our own panel). Fire TV and Google TV do it differently. **Recommendation:** yes, but first a quick check whether the system panel can be opened; if it can't, later. **Verdict:** yes (2026-11-29).

### Search button
*Milestone 1. From the Shield's stock launcher.* **What you'd see:** a Search (microphone) button at the top, as the stock launcher has at its top left, opening the TV's own search and Google Assistant. **Why:** remotes without a mic button would otherwise have no way to search; the stock launcher's Search goes with it. **Cost:** small; opened differently on Google TV and Fire TV. **Recommendation:** yes. **Verdict:** yes (2026-11-29).

### The launcher's own banner and icon
*Milestone 1.* **What you'd see:** its own tile picture in the TV's app list and in Settings, instead of Commercial Break²'s placeholder. **Why:** two apps with the same picture is confusing, especially in the "choose a home app" dialog; on the Shield's stock launcher it already shows as a second "Commercial Break²" tile next to CB²'s own. **Cost:** small; drawn with a script like CB²'s `tools/icon.ps1`. **Recommendation:** yes, but you choose the look (I'd suggest CB²'s style with a "Launcher" or house mark). **Verdict:** yes (2026-11-29).

### Hold Back for the Settings panel (Sleep in one press)
*Milestone 1. The owner's favorite thing about the stock launcher (seen 2026-11-29).* **What you'd see:** holding Back on the home screen opens the TV's Settings side panel, whose first item is "Sleep now", so hold Back then Select puts the TV to sleep. On the Shield that panel is the system's own (`com.android.tv.settings` MainSettings, opened by `Settings.ACTION_SETTINGS`), not the stock launcher's, so it's the same panel. **Why:** the quickest way to turn the TV off from the sofa. **Cost:** tiny on the home screen (the launcher already takes Back there). Inside other apps it needs the accessibility permission of "Home button on Google TV and Fire TV", so it would come with that card. Fire TV's settings screen is different; checked when there's a Fire TV. **Recommendation:** yes, the home-screen part now. **Verdict:** yes (2026-11-29): "that's what I want on the long press".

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

### Home button on Google TV and Fire TV
*Milestone 1.* **What you'd see:** pressing Home on a Google TV or Fire TV lands on this launcher instead of Google's or Amazon's home screen. A one-time setup screen in the launcher walks you through turning on its "Home button" permission (an Android accessibility service). **Why:** neither system lets you choose a different home screen (only Android TV, like the Shield, does), so without this the launcher is just another app there. This is what makes it a launcher on most TVs. **Cost:** medium to large, the hardest item in milestone 1. It works the way Projectivy does: it notices the stock home screen appearing and replaces it, so the stock home screen may flash briefly. Risks, from Projectivy's experience (reviewed 2026-11-29): a Google TV update in March 2026 stopped Projectivy's Home takeover on some devices (switching its accessibility permission off and on fixed many, not all); the fallback people use is turning off Google's launcher over ADB. Amazon blocks replacing the Fire TV home screen; the usual way there is a remote button mapped to the launcher (Button Mapper and the like), so on Fire TV this may end up as a setup guide rather than a feature. Also wanted: start the launcher when the TV turns on (Projectivy's "Boot on Power"). **Needs a Google TV and a Fire TV to test on.** **Recommendation:** yes, after the items above, built so it can be switched off and the setup screen explains the fallbacks; I'll ask you to set up the test devices when we get here.

### Wallpaper, with rows fading when not focused
*Later. From Projectivy.* **What you'd see:** a picture behind the rows instead of the plain dark background, and the rows you're not in fade out a little. **Why:** it's most of what makes Projectivy look good, and the fading shows at a glance which row you're in. **Cost:** medium: picking pictures (bundled ones, or your own from a USB stick or URL), keeping text readable on any picture. **Recommendation:** later, after milestone 2; it's polish, not function.

### Inputs (HDMI) as tiles
*Later. From Projectivy.* **What you'd see:** on TVs with HDMI inputs (Google TV and Fire TV televisions, not the Shield or the onn), tiles for each input ("PlayStation", "Cable box") that switch to it in one press. **Why:** reviewers single this out in Projectivy; on a TV set it replaces digging through the input menu. **Cost:** medium, and only testable on an actual TV set. **Recommendation:** later, and only if you have such a TV to test on.

## Done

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
