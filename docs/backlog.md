# Backlog

One card per feature, written so it can be decided without more questions. The bigger picture is in the [plan](plan.md).

- **Up next:** agreed, in order. Only these get built.
- **Proposed:** waiting for the owner's yes or no. Brought to the chat a few at a time.
- **Done:** finished, newest first, with the commit.
- **Later / dropped:** not now, with the reason.

Each card: **what you'd see**, **why**, **cost** (size of the job and its risks), **recommendation**, and the **verdict** once given.

## Up next

### Fix: the focused tile at the end of a row is cut off
*Milestone 1.* **What you'd see:** the last tile in a row grows and gets its white outline fully, like the others; today its right edge is cut off when focused. **Why:** it looks broken, and it's the first thing anyone notices scrolling a row. **Cost:** tiny (spacing at the row's ends). **Recommendation:** yes. **Verdict:** yes (2026-11-29).

### Check how it looks on a 720p screen
*Milestone 1.* **What you'd see:** nothing new, if all's well: tiles and text sized right on 720p TVs (many cheap sticks and older TVs), not just 1080p. **Why:** sizes tuned on the Shield at 1080p may be too big or clipped at 720p. **Cost:** tiny; the Shield can be set to 720p for a test. **Recommendation:** yes, alongside the clipped-tile fix. **Verdict:** yes (2026-11-29).

### Settings button on the home screen
*Milestone 1.* **What you'd see:** a gear tile at the end of the Apps row (or a small gear in a corner) that opens the TV's own Settings. **Why:** once this launcher replaces Google's or Amazon's home screen, their Settings gear goes with it; without this there's no way into Settings short of ADB. **Cost:** small. Fire TV's Settings is opened differently; checked once there's a Fire TV to test on. **Recommendation:** yes. Without it, using this as the real home screen leaves you stranded. **Verdict:** yes (2026-11-29).

### App menu: hold Select on an app
*Milestone 1.* **What you'd see:** holding Select (or pressing Menu) on an app tile opens a small menu: Open, App info, Uninstall, Hide. Hidden apps go to a "Hidden apps" tile at the end of the Apps row, where they can be brought back. **Why:** every TV has apps you never open (vendor apps, setup tools) cluttering the row, and uninstalling shouldn't mean a trip through Settings. **Cost:** small to medium. App info and Uninstall hand over to the system's own screens, so little can go wrong; hiding needs the launcher to remember a list. **Recommendation:** yes. **Verdict:** yes (2026-11-29).

### Where the focus lands on the home screen
*Milestone 1.* **What you'd see:** a fixed rule. My proposal: coming back from an app puts you on the tile you opened; pressing Home while already on the home screen goes to the first Commercial Break² service; when the TV wakes up, the first service. **Why:** today it's whatever was last focused, which is how my test opened GeForce NOW instead of Paramount+ by accident. A predictable spot is what makes a remote-driven screen feel solid. **Cost:** small. **Recommendation:** yes, with the rule above (or tell me a different one). **Verdict:** yes (2026-11-29).

### Commercial Break²'s own tile in the Apps row
*Milestone 1.* **What you'd see:** today the Apps row also has a "Commercial Break²" tile (its picker). Options: keep it there, remove it from Apps and put a "Commercial Break² settings" tile at the end of the services row, or hide it. **Why:** with the services in their own row it looks like a duplicate, but it's still where CB²'s settings and updates live. **Cost:** tiny. **Recommendation:** move it to the end of the services row as "Settings" (one place for everything Commercial Break²). **Verdict:** yes, moved to the end of the services row (2026-11-29).

## Proposed

### Home button on Google TV and Fire TV
*Milestone 1.* **What you'd see:** pressing Home on a Google TV or Fire TV lands on this launcher instead of Google's or Amazon's home screen. A one-time setup screen in the launcher walks you through turning on its "Home button" permission (an Android accessibility service). **Why:** neither system lets you choose a different home screen (only Android TV, like the Shield, does), so without this the launcher is just another app there. This is what makes it a launcher on most TVs. **Cost:** medium to large, the hardest item in milestone 1. It works the way Projectivy does: it notices the stock home screen appearing and replaces it, so the stock home screen may flash briefly. Risk: Amazon has broken this approach in Fire TV updates before, so it may not work on every Fire TV, and Google could restrict it in future. **Needs a Google TV and a Fire TV to test on.** **Recommendation:** yes, after the items above; I'll ask you to set up the test devices when we get here.

### The launcher's own banner and icon
*Milestone 1.* **What you'd see:** its own tile picture in the TV's app list and in Settings, instead of Commercial Break²'s placeholder. **Why:** two apps with the same picture is confusing, especially in the "choose a home app" dialog. **Cost:** small; drawn with a script like CB²'s `tools/icon.ps1`. **Recommendation:** yes, but you choose the look (I'd suggest CB²'s style with a "Launcher" or house mark).

## Done

(Nothing yet. The scaffold, two rows working on the Shield, is commit `032edde`.)

## Later / dropped

- **Milestone 2: Commercial Break², rock solid:** install CB² from the launcher, run its first-time setup, a proper agreement between the two apps, CB² updates, clear failure messages. Cards come when milestone 1 is done.
- **Milestone 3: first release:** release key, self-updates, guide. Cards come after milestone 2.
- **Ideas for after the first release:** "continue watching" from Commercial Break², favourites and reordering, clock, wallpaper, voice search.
- **Dropped: recommendation rows from other apps.** Android only lets the system launcher read them.
