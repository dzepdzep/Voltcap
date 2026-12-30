# Check of qa-894-f44b47c on the AYN Thor (HW-101, HW-26) - 30 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa, USB only. APK SHA-256 98833fea...7bdc = the one given, signer 4d133dde.

# Retroid Flip 2: NOT RUN
It was not connected. **HW-101 point 8 (HW-100 1, 2, 7, 8), and 3 to 6 and 9 for the Flip 2, stay open.**

# AYN Thor
Android 13, main screen 1920x1080, lower screen 1240x1080. Installed over qa-893 with `install -r`, checksum on the device the same. Made-up library and covers, 20 more made-up SNES games for Grid (25 in all), "Who's playing?" passed, launches blocked. Battery 80 %, 21 to 24 degrees. **0 crashes.**
On the device from 13:52:59 to 14:10:05: **17 minutes, 2 more than allowed.** Testing ended in time (about 14:05:45); then the tester's own time limit also stopped the put-back, which had to be started again.
"Largest text" = font 1.6, parts 1.5.

## HW-101
- **1 PASS (D905 verified).** Showcase look, 120 achievements: nine single Downs, then held to number 120; the bar comes only after it; Up returns to 120, then 119; held Up to number 1. Look with tabs and bar: single and held down to number 38, not to the end. Details with a long story (text enlarged): Down scrolls it to its end, then goes on. Games: down through all five rows of folders, then the bar, and up again. hw101_1_pad.jpg, hw101_1_details_folders.jpg
- **2 PASS in part (D904 better).** The console's name can be read. Measured 3.1 : 1 on Okami, 2.7 : 1 on Super Metroid's lighter picture (was 1.8 : 1). hw101_2_lobby.jpg
- **3 PASS (D906 verified).** Library, Live tiles, Console stack, Cross menu, one tap each: "Nothing in this category yet." hw101_3_empty.jpg
- **4 PASS but for Rental shop (D907).** Closed, Details, Achievements and one more key: Hero, Night, Timeline, Airy, Discs, Record crate, Memory card, Storage boxes keep facts and list. Rental shop: "Rent & play" is whole now, but **its Achievements page still shows no line of the list.** **Cube menu's window: NOT TESTED** (the press only opened the category; no time for a second try). hw101_4_windows.jpg
- **5 PASS but for D916 and D917.** All 18 homes: the clock is whole and nothing lies on it. Memory card, Panels, Green Core and Channel grid are fixed (D908). hw101_5_homes.jpg
- **6 in part.** Grid with 25 games, normal and largest text: on every row where you stop the game is whole (D909). **Held: FAIL (D915).** Homes at the normal size: Memory card, Panels, Green Core, Channel grid, Orbit fine; **the other 13 NOT TESTED** (time). hw101_6_grid.jpg, hw101_6_normal.jpg
- **7 PASS but for D913 and D914.** The hook reaches the lower screen. Wall at font 1.6: count and name whole (D902 verified). HW-26 at x1.3: Art, Video, Details, Achievements, Widgets, Wall, Games; in the look with tabs and bar Art, Details, Achievements; the four folder looks; a picked achievement: no ellipsis anywhere, long names wrap or slide. A game in a folder opened and picked by pad: its window opens on the main screen. hw101_7_wall.jpg, hw26_x13.jpg
- **8 NOT RUN** (Flip 2). **9 PASS on the Thor.**
- HW-90.5 NOT TESTED (needs a started game). HW-19 NOT TESTED (needs the owner's real Voltcap).

## New
- **D915, medium, first.** Grid, Up or Down held 1.8 s: the list falls behind the game you're on. It can be seen in 1 of 20 frames (normal text) and 2 of 20 (largest), then again when you let go. d915_grid_held.jpg
- **D913, small.** Wall on the lower screen, largest text: only a sliver of the console's name on its plate, 2 consoles of 2.
- **D914, small.** Achievements on the lower screen at x1.3: a long game name touches the count, a two-line title its points.
- **D916, small.** Library, largest text: the game you're on is cut by the lower edge, its name can't be seen.
- **D917, small.** Largest text: Spotlight's console name covers the "Menu" hint; Cube menu's runs under the clock's plate; Icon bar's game name is cut at its lower edge; the counts on the covers are cut in Tiles and Voltcap row. d916_d917_homes.jpg
- **D918, small.** Lower screen, Achievements by pad: the filters can't be reached, Up on the first achievement leaves for the main screen.
- Seen by the way, no number: in Grid a single Down on the last game stays there, held it goes round.

## Put back
- Settings compared with the start: none of Voltcap's own differs. What differs are counters, time stamps, where the Cube menu was last, and notes the app made about the made-up games.
- The 52 made-up games, the covers and all my files are gone from the test app and the device; its 6 files of before are there.
- Brightness, screen timeout, rotation, font size, density, Wi-Fi, Bluetooth, do not disturb and volume (4) as before.
- Production Voltcap 0.7.2 was not opened for a test and is in front again.
