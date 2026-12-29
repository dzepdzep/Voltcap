# Flip 2 check of qa-883-a5bc0e7 (HW-88, HW-90, HW-89.6 and 89.7) - 29 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa on the owner's Retroid Flip 2, USB only, 07:40:09 to 07:54:39 (14 min 30 s of 15 minutes), then the clean-up. Android 13, 1920x1080, 360 dpi (480 dp high), battery 79 to 80 %, 23 to 24 degrees.
APK SHA-256 b1233fcd...68f7 = the one given, package com.shelf.launcher.qa 0.7.2-qa, signer 4d133dde, installed over qa-881 with `install -r` (the installed file has the same SHA-256). Made-up library, achievements, play time and saves, launches blocked. **0 crashes.**
"Case sides like the real ones" and "Realistic cartridge shapes" were stored as off (the last round's putting back); on for the run, then off again.

**A mistake of the tester: the made-up cover pictures were not put on the device this time.** The games had a cover on record but its file was missing. So everything with covers was looked at with empty or drawn ones; it says so below where it matters. Two older film checks failed for another reason: the page "Who's playing?" lay over the home.
Films and most screenshots stay on the owner's PC (they show installed apps).

## HW-88
- **1 PASS (D851 verified).** 10 starts, 0 crashes, nothing in the crash log; the last picture of each shows the right home and that the row had moved.
  - The order of 28 Dec (start, Voltcap row, Metroid Fusion, then the home, All, 1 s later the key held): Case flow Right and Left, Case stacks Left and Right, Game shelf Right and Left.
  - Straight from the start: Case flow four times (Right, Left, Right, Left).
  - No covers this time. With covers, qa-881 had 18 such starts without a crash earlier the same day.
- **2 PASS.** The switch by touch, off and on, over Case flow: the sides change to the plain ones and back. It keeps its stored value, **off in this QA app**. hw88_vault_sides.jpg
- **3 PASS (D849 verified).** Metroid Fusion, whose logo can't be loaded. Game shelf: the name is on the side in the first frame, the first time and the second. Case flow: a plain side for 3 frames (0.1 s) the first time, right in the first frame the second time.
- **4 PASS (D850).** `playfix mastered=Super Mario 3D Land`, Golden border: the gold frame is there in Voltcap row, Grid, Tiles and Hero, none round a cartridge or case. Library and Channel grid drew their own cover this time, and there it has no gold frame (D869); with a picture both had it in qa-881. Grid held 3 s: 1.9 % (Right) and 0.0 % (Left) late frames.
- **5 PASS (D848, D834 verified).** L1 and Down in the same instant ten of ten, R1 and Down ten of ten, both also round the end of the list. L1 alone eight of eight.
- **6 PASS.** Game shelf, All (42 games), new sides on, held 3 s:

  | late frames | Right 1 | Left 1 | Right 2 | Left 2 | half of the frames within | nine of ten within |
  |---|---|---|---|---|---|---|
  | qa-883 (no covers) | 1.88 % | 1.41 % | 2.83 % | 2.80 % | 11 to 12 ms | 17 to 21 ms |
  | qa-881 (with covers) | 0.46 % | 0.93 % | 0.97 % | 0.93 % | 11 to 12 ms | 17 to 21 ms |
  | qa-880 (with covers) | 5.16 % | 2.30 % | 4.25 % | 1.42 % | 14 to 25 ms | 29 to 36 ms |

  The frame times are those of qa-881; the share of late frames is a little higher. The missing covers make the two runs unlike, so this says nothing about a step back.

## HW-90 (theme Lobby, put back afterwards)
- **1 PASS, but the song in the R1 panel is NOT TESTED** (this build's panel says "Not in the compatibility version" there). Settings (Home, Theme, Controls, Game look), the game window with options and details, achievements list, save sync, the Controls card (R3) and the R1 panel are readable; off switches and empty bars can be seen; cards are pale and clean. Still weak: "L1 / R1" and the lit "Quick" in the R1 panel and "Any button closes this" on the Controls card (2.6 to 2.7 : 1), and lines on a selected achievement (3.2 to 3.8 : 1). hw90_1_windows.jpg
- **2 PASS.** All eight interface styles: Settings > Theme and Settings > Home readable. In Memory card the home shows through (D864). hw90_2_styles.jpg
- **3 PASS.** Inspect, Who is playing, Slides and All platforms: light writing on dark, buttons too. The Save Vault's own page and list still have dark blue writing (D863). hw90_3_dark_parts.jpg
- **4 PASS (D860 verified).** Dark theme (Volt), twelve pictures of the same places with qa-881 and qa-883: at most 0.33 % of the points differ, and the mean colours are the same. Wall: the count is readable on the slice looked at (white on a dark pill); Archive: captions readable; both in light and dark. hw90_4_dark_theme.jpg
- 5 NOT RUN (needs a Thor).

## HW-89
- **6 PASS (D854 verified).** Six long names on the screensaver, up to five lines: each stays left of the cover's frame. The covers themselves were empty. With music: title and artist together. hw89_saver_category.jpg
- **7 PASS.** System Blades and Arctic Panes: the console's name directly over its count.
- 1 to 5 NOT RUN (need a second screen).

## New
- **D862, first: light theme, Choose a category (its default view, Tiles): the names and counts under the tiles are white on white** (1.1 to 1.2 : 1). Only the selected one can be read. The rest of D857. By the code: `CompactTile` in CategoryScreen.kt has `Color.White` fixed. d862_category_names.jpg
- D863, light theme, Save Vault: dark blue writing on dark blue (3.3 to 3.8 : 1). d863_vault_blue.jpg
- D864, light theme, style Memory card: the home's words show through the left list of Settings. d864_shows_through.jpg
- D865, light theme, Voltcap row: the small blue lines at the game's name are weak (1.9 and 2.6 : 1), seen without a cover behind them. d865_header_blue.jpg
- D868, a game whose cover file is gone: Voltcap row, Grid, Hero and Case flow show an empty dark card without a name; Tiles, Library and Channel grid draw a cover. qa-881 did it too (Voltcap row). d868_no_picture.jpg
- D869, golden border: no gold frame on a drawn cover in Library and Channel grid. d869_no_gold.jpg

From the qa-881 round (there named D852 and D853; those numbers are taken by now, and its patch is not in the branch):
- D866, Game shelf held: nothing on the shelf shows where you are. Seen again on film. d866_shelf_held.jpg
- D867, Case flow, L2 / R2: the middle case is empty for 2 to 4 frames. Not checked again: without covers it is always empty.

## Not tested
HW-76.2 (held while covers are still missing) and HW-48 (Endless with 2, 3 and 5 games): the page "Who's playing?" lay over the home on both films. A song in the R1 panel. HW-89 1 to 5 and HW-90 5 (second screen). Steam, Peanuts and the music player's buttons (the owner's).

## Put back
The test app's settings put back from the snapshot of the start ("verify: OK") and compared entry by entry: 1037 before and after, 11 differ, all of them counters and time stamps. The 84 files of before are there, mine are gone, and so are my folders on the device. Brightness, screen timeout, rotation, font size, Wi-Fi, Bluetooth, do not disturb, density and volume (0) as before.
Production Voltcap 0.7.2 (installed 26 Dec 08:03) never opened for a test, in front again at the end.
