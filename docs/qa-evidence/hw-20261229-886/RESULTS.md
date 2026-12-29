# Flip 2 check of qa-886-4ed8bb3 (HW-93, HW-92, HW-91's open points, HW-76.2 and HW-48 in part) - 29 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa on the owner's Retroid Flip 2, USB only. On the device from 14:00:44 to 14:15:09, **14 min 25 s with putting back** (a last look that my folders are gone: 14:15:22). Android 13, 1920x1080, 360 dpi, battery 79 to 80 %, 23.5 to 24.5 degrees.
APK SHA-256 66f992ea...728b = the one given, installed over qa-884 with `install -r`, checksum on the device the same. Made-up library, 39 made-up covers on the device and the page "Who's playing?" passed before the first film, launches blocked. **0 crashes.** Films looked at at 60 frames a second.
The USB link dropped twice (a program on the PC closes the shared adb server); those steps were done again.
Films and most screenshots stay on the owner's PC (they show installed apps). Contrast is measured on the screenshots.

## HW-93
- **1 PASS (D867 verified).** Case flow: 15 changes with a press about every 0.8 s and 7 after a wait of about 2 s; Case stacks 12, Rental shop 9 (as far as a detector could tell them apart there). To a game with a cover picture or a drawn one the middle case is complete in the first frame, and the name changes in the same frame. hw93_1_first_frame.jpg
  Only the category of apps, which have an icon and no cover, still opens with an empty case for 2 to 4 frames (D876).
- **2 PASS (D872 verified).** Saturn and Game Boy go to their final look at once.
- **3 PASS in Case flow, Rental shop not quite.** Right and Left held 2.7 s, twice each, no film running, 0 crashes. Late frames in %:

  | home | build | Right | Left | Right | Left | all |
  |---|---|---|---|---|---|---|
  | Case flow | qa-884 | 19.9 | 6.5 | 4.7 | 2.2 | 64 of 828 |
  | Case flow | qa-886 | 23.2 | 2.3 | 3.2 | 0.9 | 52 of 819 |
  | Rental shop | qa-884 | 3.8 | 1.4 | 1.9 | 1.9 | 19 of 854 |
  | Rental shop | qa-886 | 7.7 | 1.4 | 2.4 | 0.5 | 25 of 852 |

  The first hold after a fresh start is a little worse in both homes, the later ones together are better. One run each, so small differences say little.
- **4 PASS.** Tiles, covers 5 s late: a waiting tile has its own dark colour with the console's badge, not black. Lobby, Choose a category: the lit name 6.2 and 6.3 : 1. hw93_4_lit_category.jpg
  Seen: the glow round the lit tile reaches into the name under it; still easy to read.
- **5 PASS.** Disc station, Spotlight, Library, Green Core, Bar, Consoles, Storage boxes: after one press on L2 / R2 the new game's name stands there alone in the first frame. hw93_5_name_at_once.jpg
  Left / Right: "fades as before" is not what the films show, there is nearly no fade: in Consoles and Green Core the old and the new name lie over each other for one frame, in Library and Storage boxes the name changes at once, Spotlight's name fades with the tile. (Features.kt's default for this is "Just appear".) Bar: the film stopped after 2 s, so Left / Right is NOT TESTED there.
- **6 PASS (D873 verified), two small rests.** Lobby, Details and Achievements in the windows of Airy, Channel, Custom, Resume, Case flow, Blades, Live: all labels and tags 3.7 : 1 or more. hw93_6_windows_light.jpg
  Rests: Airy's first page, console name orange on white 2.5 : 1; Blades' green pages, "Nintendo 64" 2.2 : 1 on the first page, the game's name under the page title 2.4 : 1.

## HW-92
- **1 FAIL in part (D870 only partly fixed).** Lobby, with covers and backgrounds:
  - **Grid: the lit game's name is nearly invisible, 1.3 : 1** (pale blue on mid grey), so just the name you want to read. The other names are white, 3.0 to 3.3 : 1. GridHome.kt:350 takes accentOnDark(), but the ground there is a mid grey in Lobby, not dark.
  - The same pale blue on the same grey: Consoles "3 games" 2.1 : 1, Library's count 1.9, Timeline's "3 games" 2.4, Bar's count 2.0.
  - Hero, Cover and details, Side menu, TV room and Game shelf: fine, and so are the other names in Library, Timeline and Consoles (3.4 : 1 and more).
  - hw92_1_d870_left.jpg, hw92_1_good.jpg
- **2 PASS (D871 verified).** Console's name in Tiles and Grid 4.0 : 1, Custom 3.8 : 1; Disc station's display labels 3.1 to 3.6 : 1 (before 2.5 and less); Timeline's year 8.4 : 1. hw92_2_windows.jpg
- **3 PASS.** Dark theme (Volt), the eight homes, compared with pictures of the old build taken just before the update: 0 to 0.88 % of the pixels differ (clock, moving text, the frame's glow); they look the same.

## HW-91, what was open
- **4 PASS.** A category left on a game with a cover picture (Super Mario 64, Super Mario Sunshine) opens on it with its cover in the first frame. hw91_4_left_category.jpg
- **5 PASS (D868 verified).** Wide tiles without a cover file: Spotlight set to wide capsules and Live tiles show the drawn wide cover with the name. Tile home itself has no wide tiles, so the point can't be done there as written. hw91_5_wide_no_cover.jpg

## HW-76.2, L2 / R2 with covers missing
**Voltcap row and Tiles: the tiles keep their places** (covers 5 s late; R2, R2, L2, R2, one every 0.6 s). Covers coming in after that were not seen: the film ended in a category without cover files. Other homes NOT TESTED.

## HW-48
2 (GameCube), 3 (Game Boy Advance) and 5 games (SNES), Endless on; six times on, three times back, back held 0.8 s.
- **Hero (Up / Down), the carousel look, Night: PASS** with 2, 3 and 5: one way, nothing jumps to the other side, no game missing at rest.
- **Cross: PASS with 3 and 5, FAIL with 2** (D875).
- NOT TESTED, no time left: Airy, Cards, Panels, Custom, Cinema, Bar, swipe.

## New, all small
- **D874** Hero: from a game without a background picture to one with a background the whole ground is black for 2 frames (3 while held), 19 of 19 times. d874_hero_black.jpg
- **D875** Cross menu with 2 games: every other Down goes up. d875_cross_two_games.jpg
- **D876** First visit of a category: Disc station shows a blank silver disc for 7 frames, Storage boxes a stand-in for 3, Spotlight a cover with black bars for 1; apps without a cover are an empty case for 2 to 4 in Case flow, Case stacks and Rental shop. d876_late_pictures.jpg
- **D877** Case flow: the category's label is beside its place in the first frame of some changes. d877_label.jpg
- **D878** Voltcap row, Tiles: the message "Found 37 ROMs." pushes the home down, and up again by about 100 px when it goes. No picture (the film shows an installed app).

## Not run
Everything after HW-91 in the list but for the parts above: the 15 minutes were used up.

## Put back
Settings compared entry by entry with the snapshot of the start: 1039 before, 1039 after, 12 differ, all of them counters, time stamps and the last page. Theme Volt again. The 84 files of before are there, my 92 are gone, and so are my folders on the device. Brightness, screen timeout, rotation, font size, Wi-Fi, Bluetooth, do not disturb, density and volume (0) as before.
Production Voltcap 0.7.2 (installed 26 Dec 08:03) never opened for a test, in front again at the end.
