# Check of qa-904-3e5b2cc (HW-107, HW-102 to HW-106) - 31 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa, USB only. APK SHA-256 a8a7a802...d8af5ae = the one given.

# Retroid Flip 2: NOT RUN
It was not connected, neither at the start nor at the end. **Everything listed for it stays open:** HW-107 5 to 14, HW-101.8 (HW-100 1, 2, 7, 8), HW-101 3 to 6 and 9, HW-103 1 and 4, HW-105 4 to 6, HW-106.

# AYN Thor
Android 13, main screen 1920x1080, lower screen 1240x1080. Installed over qa-894 with `install -r`, checksum on the device the same. Made-up library and covers (25 Super Nintendo games), launches blocked. Battery 90 %, 19 to 27 degrees. On the device from 09:03:37 to 10:03:27, 60 minutes. **0 crashes.**
"Largest text" = font 1.6, parts 1.5.

## HW-107
- **1 PASS beside an app; with a game NOT TESTED** (launches are blocked). Android's settings in front: all 11 pages, dock, "Add to dock". Small: D949. hw107_beside_app.jpg
- **2 PASS.** Games, Game Boy Advance, Golden Sun: Voltcap is back with that window open. The cog: Settings, Screens. Endless row switches twice, the app stays in front.
- **3 PASS.** Wall: PlayStation tapped comes up in Voltcap.
- **4 PASS.** Start with "Who's playing?": lower screen quiet, "Voltcap" only; after A its pages. Seen with one player; two made-up players don't outlive a restart. First setup NOT TESTED.
- **5 PASS in part.** No Performance page and no Sleep mode; Device, Overlay and Theme with Controller lights are there; the R1 panel has no gap. What is inside Controller lights was not opened.
- **6 NOT TESTED.** The section isn't shown in the QA app.
- **7 PASS.** "More on this page" names what is left out; "Show all settings" brings Overlay, Permissions, Device, Diagnostics. Eight pages looked at.
- **8 PASS.** Voltcap row, Grid, Game shelf, Cross menu, Storage boxes and a window. hw107_8_easy.jpg
- **9 PASS in part.** L1 / R1 in Settings, achievement list, Save Vault and R1 panel; X, Y; L2 / R2 in the achievement list and in the vault by console. Once R2 did nothing in the vault's "All saves" (12 games); not repeated. L2 / R2 in Settings NOT TESTED.
- **10 PASS but for D948.** Five steps by pad and by touch, something is lit in each. hw107_10_setup.jpg
- **11 PASS.** All nine pictures are sharp. Big cover, Console hub, Cinema picked; "Have a look" shows Cinema.
- **12 PASS.** Steps 6 to 9 of 12, L1 and R1 there and back. B goes one step back.
- **13 PASS.** Through the consoles quickly there and back: never empty where the box had been seen before. On a first visit it was empty in one picture (1/7 to 1/8 s) in four consoles. hw107_13_box.jpg
- **14 measured.** Settings, first after a start: 186 frames, 2.7 % janky, 99 % within 93 ms; then five times 1.6 to 2.5 %, 34 to 44 ms. **Case stacks in All, Right held 2 s: 104 to 127 frames, 91 to 99 % janky, 90 % within 85 to 101 ms, five times of five (D137).** In Super Nintendo alone 18 to 19 %; Voltcap row in All 21 %.

## HW-102
- **1 PASS (D910).** After 10 s (set for the test) both screens dim in the same 0.2 s, twice. A press lights both, a touch on the lower one too. hw102_dim.jpg
- **2 PASS (D912).** The same in Settings and in a game's window; a press every 5 s keeps both lit.
- **3 PASS but for D946 (D911).** Same picture on both, changing together; a press and a touch below end both. Fade to black NOT TESTED. D946 has no picture here: the films showed the owner's own games.
- **4 PASS.** Keep normal view, Clock and Black do what they say. "Both screens together" off: only the lower one dims. hw102_4_saver.jpg
- **5 and 6 NOT TESTED** (no guide, a game's start is blocked; Android's timeout is 30 minutes).

## HW-103
- **1 PASS but for Timeline.** Grid, normal and largest text: the game you're on is there in every picture (D915); Library too, whole (D916); TV room, Pocket Quest (Right), Choose a category. Timeline: the film doesn't settle it, NOT TESTED. d915_grid_held.jpg
- **2 PASS (D913, D918, D904).** Filters by pad; Wall's name whole; at x1.3 a long name keeps off the count (a two-line title NOT TESTED); Lobby's console name 6.4 : 1 and 8.1 : 1. hw103_2_second.jpg
- **3 PASS but for D947.** Rental shop: one whole achievement (D907). **Cube menu's window: no line of the achievements.** hw103_3_windows.jpg
- **4 PASS (D917, D919).** All 13 homes and Cube's own menu: nothing covered, no number cut. hw103_4_largest.jpg
- **5 PASS.** The same homes at the normal size.

## HW-104
- **1 PASS beside an app** (as HW-107.1), with a game NOT TESTED. **2 PASS:** dims after 10 s, the first touch only lights it, "Voltcap" comes back, no second copy.
- **3 NOT TESTED.** For the developer: the QA way of showing the page (LauncherViewModel.kt, TestHooks.showsAppPage) doesn't ask the switch "stays with apps"; the real way does.
- **4** is LEVEL 2 and waits. **5 PASS (D921).**

## HW-105
- **1 PASS (D922).** Lobby, all 11 pages in both looks. **2 PASS:** dark logos on the light page. hw105_light.jpg
- **3 NOT TESTED.** **4 PASS:** the dots can be seen. **5 PASS (D926) but for D950.** **6 PASS (D927).** hw105_4_6.jpg

## HW-106
- **1 PASS in eight windows, both themes.** Weakest: locked achievements in Blades, 4.0 : 1. "Hide from library" isn't offered for these games, NOT TESTED. hw106_1_ember.jpg
- **2 PASS in the dark theme** (D929); D930 (light) NOT TESTED. **3 and 4 PASS** (D931 to D933). hw106_2_4.jpg
- **6 PASS (D935)** by pad and by touch, dark and light; Down held goes one by one. hw106_6_list.jpg
- **7 NOT TESTED:** "All games" only says to connect RetroAchievements. **8 in part:** the achievement page and the windows; menus NOT TESTED. **10 NOT TESTED** (no Steam game).
- **9 PASS (D938)** in seven layouts, TV room among them.
- **11 PASS in part (D939).** All, locked, unlocked, next up in Bar, Camera, Discs, Tiles; Pocket classic, Terminal and TV room with a game without unlocks. Y opens the full list on the same achievement; B back into the window NOT TESTED. hw106_11_windows.jpg
- **12 PASS in part (D941, D942).** One by one, bright and whole; A tells how many have it. Held NOT TESTED. A very long one is taller than Camera's and Discs' window: Down goes to the next one, its end can then be read above it.
- HW-90.5 and HW-19 NOT TESTED (need a started game).

## New (all small)
- **D946** Screensaver, second start: the lower screen shows the last picture of the run before for a moment.
- **D947** Cube menu's window, largest text: no line of the achievements.
- **D948** First setup: after a touch beside the keys L1 / R1 do nothing until a direction is pressed.
- **D949** Lower screen beside an app: "Voltcap" lies on the X of "Add to dock"; a message stands at the top of its bubble.
- **D950** Choose a category: "Options" and the category under it are lit at once.
- **D951** R1 panel, largest text: "Page" broken in two. d947_d951.jpg

## Put back
- Settings compared with the start: no setting of Voltcap has another effect; most of what differs are counters, time stamps and defaults now written down. **Two things stayed in the test app:** its Save Vault opens as "All saves" instead of "By console" (Y puts it back), and it remembers "Cinema" as the last look picked (the home itself is the old one). The time was up before they could be put back.
- Made-up games, covers and all my files are gone; the test app's 6 files of before are there.
- Brightness, screen timeout, rotation, font size, density, Wi-Fi, Bluetooth and do not disturb as before.
- Production Voltcap 0.7.2 was not opened for a test and is in front again.
