# Backlog

One card per feature, written so it can be decided without more questions. The bigger picture is in the [plan](plan.md).

- **Up next:** agreed, in order. Only these get built.
- **Proposed:** waiting for the owner's yes or no. Brought to the chat a few at a time.
- **Done:** finished, newest first, with the commit.
- **Later / dropped:** not now, with the reason.

Each card: **what you'd see**, **why**, **cost** (size of the job and its risks), **recommendation**, and the **verdict** once given.

## Up next

(Nothing agreed. Next proposals are below.)

## Proposed

### Hidden apps in Settings instead of a tile
*Milestone 1.* **What you'd see:** the "Hidden apps" tile leaves the end of the Apps row; hidden apps are listed under the gear's Settings instead ("Hidden apps", with Open and Show in Apps as now). **Why:** the Settings screen has no launcher settings of its own yet, and hidden apps are a setting more than a destination; the row stays only apps. **Cost:** tiny. **Recommendation:** yes, but it's a matter of taste: the tile is easier to find, Settings is tidier.

### Home button on Google TV and Fire TV
*Milestone 1.* **What you'd see:** pressing Home on a Google TV or Fire TV lands on this launcher instead of Google's or Amazon's home screen. A one-time setup screen in the launcher walks you through turning on its "Home button" permission (an Android accessibility service). **Why:** neither system lets you choose a different home screen (only Android TV, like the Shield, does), so without this the launcher is just another app there. This is what makes it a launcher on most TVs. **Cost:** medium to large, the hardest item in milestone 1. It works the way Projectivy does: it notices the stock home screen appearing and replaces it, so the stock home screen may flash briefly. Risks, from Projectivy's experience (reviewed 2026-11-29): a Google TV update in March 2026 stopped Projectivy's Home takeover on some devices (switching its accessibility permission off and on fixed many, not all); the fallback people use is turning off Google's launcher over ADB. Amazon blocks replacing the Fire TV home screen; the usual way there is a remote button mapped to the launcher (Button Mapper and the like), so on Fire TV this may end up as a setup guide rather than a feature. Also wanted: start the launcher when the TV turns on (Projectivy's "Boot on Power"). **Needs a Google TV and a Fire TV to test on.** **Recommendation:** yes, after the items above, built so it can be switched off and the setup screen explains the fallbacks; I'll ask you to set up the test devices when we get here.

### Clock and Wi-Fi next to the gear
*Milestone 1. From Projectivy.* **What you'd see:** the time, and a Wi-Fi (or Ethernet) symbol, in the top right corner next to the gear, as Projectivy shows them. A crossed-out symbol when the TV is offline. **Why:** the stock home screens show the time; without it you'd lose it, and "no network" is the first thing to know when a service won't load. **Cost:** small. **Recommendation:** yes.

### The focused tile's name under its row
*Milestone 1. From Projectivy.* **What you'd see:** the name of the focused tile ("YouTube CB²", "GeForce NOW") in large text under its row. Banners without text (or with a logo only) become clear. **Why:** many banners are just a logo; Projectivy does this and it reads well from the sofa. **Cost:** small. **Recommendation:** yes.

### Put any app in the top row
*Milestone 1 or 2. From your Projectivy setup.* **What you'd see:** the top row stays "Commercial Break²" services first, and you can add other apps after them (hold Select on an app: "Add to top row"), like Pandora in your Projectivy Favourites. **Why:** your own Projectivy setup puts the CB² services and Pandora together, which says the top row is really "what I watch". **Cost:** small (a remembered list, and the app menu gets two items). **Recommendation:** yes. The open question is whether the row is still called "Commercial Break²" once it has other apps in it (I'd call it "Favourites" with the CB² services always first).

### Phone-only apps in their own row
*Milestone 1. From Projectivy.* **What you'd see:** apps that only have a phone-style entry (no TV banner; Brave, Files on the Shield) move from the Apps row into a smaller "Phone apps" row of square icons below it. **Why:** they have no TV banner, so they're drawn as an icon on a grey card, which makes the Apps row look patchy; they're also often awkward with a remote. Fire TV has many of these. **Cost:** small. **Recommendation:** yes.

### Wallpaper, with rows fading when not focused
*Later. From Projectivy.* **What you'd see:** a picture behind the rows instead of the plain dark background, and the rows you're not in fade out a little. **Why:** it's most of what makes Projectivy look good, and the fading shows at a glance which row you're in. **Cost:** medium: picking pictures (bundled ones, or your own from a USB stick or URL), keeping text readable on any picture. **Recommendation:** later, after milestone 2; it's polish, not function.

### Inputs (HDMI) as tiles
*Later. From Projectivy.* **What you'd see:** on TVs with HDMI inputs (Google TV and Fire TV televisions, not the Shield or the onn), tiles for each input ("PlayStation", "Cable box") that switch to it in one press. **Why:** reviewers single this out in Projectivy; on a TV set it replaces digging through the input menu. **Cost:** medium, and only testable on an actual TV set. **Recommendation:** later, and only if you have such a TV to test on.

### The launcher's own banner and icon
*Milestone 1.* **What you'd see:** its own tile picture in the TV's app list and in Settings, instead of Commercial Break²'s placeholder. **Why:** two apps with the same picture is confusing, especially in the "choose a home app" dialog. **Cost:** small; drawn with a script like CB²'s `tools/icon.ps1`. **Recommendation:** yes, but you choose the look (I'd suggest CB²'s style with a "Launcher" or house mark).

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
