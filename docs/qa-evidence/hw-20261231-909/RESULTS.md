# Check of qa-909-25ab030 (HW-108, then the open rest) - 31 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa, USB only. APK SHA-256 c5c1b0f4...750010dea = the one given.

# Retroid Flip 2: NOT RUN
It was not connected: looked for at 12:04, 12:07, 12:34 and 12:41. **Everything listed for it stays open:** HW-108 2 to 4 and 6 to 9, HW-107 5 to 14, HW-101.8 (HW-100 1, 2, 7, 8), HW-101 3 to 6 and 9, HW-103 1 and 4, HW-105 4 to 6, HW-106.

# AYN Thor
Android 13, main screen 1920x1080, lower screen 1240x1080. Installed over qa-904 with `install -r`, checksum on the device the same. Made-up library and covers (25 Super Nintendo games), launches blocked. Battery 90 %, 25 to 28 degrees. On the device from 12:07:43 to 12:41:15, 34 of the 60 minutes: nearly all that was left needs a started game, a login or a Steam game. **0 crashes.**
"Largest text" = font 1.6, parts 1.5.

## HW-108
- **1 PASS (D946).** Screensaver started three times, both screens filmed: they get brighter in the same steps of 0.2 s, no picture of the time before. A press and a touch below end both. No picture here: the films showed the owner's own games.
- **2 measured (D137): Case stacks in All is not better.** Right held 2 s, made-up covers:

| Home | Category | Frames | Janky | 90 % within |
|---|---|---|---|---|
| Case stacks, 5 times | All | 107 to 141 | 86 to 98 % (before 91 to 99 %) | 85 to 93 ms (before 85 to 101) |
| Case stacks, twice | Super Nintendo | 365 and 375 | 16 to 17 % (before 18 to 19 %) | 22 ms |
| Case flow, twice | All | 328 and 410 | 13 and 10 % | 18 to 19 ms |
| Rental shop, twice | All | 350 and 358 | 10 and 11 % | 17 ms |
| Voltcap row, twice | All | 278 and 334 | 25 and 20 % | 32 ms |

  The graphics chip needs 4 ms; the screen's thread is the slow part. New while filming this: **D954**.
- **3 PASS for the R1 panel (D951):** "Page" is whole. **Cube menu's window better, not quite whole (D947):** the list is there and Down and A work, but the first title takes three lines and its description is cut until Down is pressed. At the normal text size the wall and two whole achievements show. hw108_3_largest.jpg
- **4 PASS (D948).** First setup, Settings and a game's window: a touch beside the keys, then R1 / L1 turn at once; also when the light was really gone. hw108_4_touch.jpg
- **5 PASS (D949), but for D955.** "Add to dock" has its X free, the message stands in the middle of its bubble, a console's sheet touches nothing. hw108_5_lower.jpg
- **6 PASS (D950).** One light only. hw108_6_one_light.jpg
- **7 PASS (D952).** Camera and Discs: Down reads to "31.0 % of players", the next Down goes on; Up comes back to the start; a normal one takes one press; held it runs through and back. hw108_7_long.jpg
- **8 PASS (D953).** Normal text: the whole story in five lines. Largest text: one whole line a page, 1/7 turns to 2/7 by itself. Ten games one after the other: Play stays where it is. hw108_8_quest.jpg
- **9 PASS.** Locked achievements in Blades, Ember, Lobby and Volt: names 5.4 : 1, descriptions 5.8 : 1 (4.0 : 1 in qa-904). hw108_9_blades.jpg

## The open rest
- **HW-107.5 PASS.** Controller lights: on / off, off with the screensaver, pulse with music, theme colour, flash on an unlock, "Stick lights as a status light" (Off, Battery, Temperature). Only looked at.
- **HW-107.9 PASS.** Settings: L2 / R2 go six on and back in the list of sections; the line of keys says so.
- **HW-106.2 PASS (D930).** Light theme, Library's and Custom's window: you see which key you're on. hw106_2_light.jpg
- **HW-106.5 on the Thor, better (D934).** "Play game" on one line, L1 / R1 turn the pages; the one achievement's description is cut. It is meant for the Flip 2 and stays open there. hw108_3_largest.jpg
- **HW-106.12 held PASS (D941)** in Bar and Tiles, 120 achievements down and up.
- **HW-104.3 PASS.** "Stay on the second screen while an app is open" off: no page of Voltcap beside the app; on: it is there.
- **HW-103.1 Timeline PASS.** By release year (many groups), Down and Up held: the game you're on is on the screen in every picture. hw103_1_timeline.jpg
- **HW-103.2 PASS (D914).** A two-line title at x1.3 keeps off its points.
- **HW-102.3 PASS (D911), fade to black after 5 minutes, both screens filmed:** both begin within 0.2 s of each other, get darker over the same 3 s and are quite black within 0.2 s of each other; a press brings both back. hw102_3_fade.jpg
- **NOT TESTED:** HW-106.7 "All games" (needs a RetroAchievements login), HW-106.10 (Steam game), HW-107.6 (needs the real Voltcap), HW-102.5 (a guide, a started game), HW-102.6 (Android's own timeout is 30 minutes), HW-90.5 (a started game), HW-105.3 (badges that load late: not tried). HW-104.4 and HW-19 are LEVEL 2 and wait.

## New (both small)
- **D954** Case stacks, a direction held: games without a cover pass as blank coloured cases, without name or console picture. Seen in category All (68 made-up games and apps of many consoles), at the first pass and at the third over the same games; one with a cover (Final Fantasy VII) also came blank for a moment. Single presses and holds in Super Nintendo alone: never blank; where the hold ends the front is there. Case flow and Rental shop, held in All: as good as never (Rental shop: one row for a moment when it jumped back to the start). By the code it comes from 908 (Case3D.kt, rememberMade: a front that isn't kept yet is painted beside the screen's thread and the case is plain until then); no film of an older build to compare. d954_blank.jpg
- **D955** Lower screen, Achievements: a tap on the third achievement opens its details below the list's lower edge; only their top shows, nothing scrolls. d955_details.jpg

## Put back
- Settings compared with the start: nothing you would notice differs; what does are counters, time stamps, facts about the made-up games and the last settings page opened. The screensaver's fade (5 minutes for the test) is 10 again.
- **The two leftovers of qa-904 are put right:** the Save Vault opens "By console" again, and "Cinema" is no longer remembered as the last look picked.
- Made-up games, covers and all my files are gone; the test app's 6 files of before are there.
- Brightness, screen timeout, rotation, font size, density, Wi-Fi, Bluetooth and do not disturb as before.
- Production Voltcap was not opened for a test and is in front again.
