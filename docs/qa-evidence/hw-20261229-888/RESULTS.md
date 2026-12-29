# Flip 2 check of qa-888-3943cde (HW-95, HW-76.2 Library, HW-82.3) - 29 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa on the owner's Retroid Flip 2, USB only. On the device from 17:32:41 to 17:47:05, 14 min 24 s with putting back. Android 13, 1920x1080, 360 dpi, battery 79 to 80 %, 23.5 to 24.7 degrees.
APK SHA-256 dacc3629...03ff = the one given, installed over qa-887 with `install -r`, checksum on the device the same. Made-up library and made-up covers, the page "Who's playing?" passed before the first film, launches blocked. **0 crashes.** Films looked at at 60 frames a second.
Films and most screenshots stay on the owner's PC (they show installed apps). Two films froze (the device's recorder, not the app: its frames ran on); both were filmed again in short pieces.

## HW-95
- **1 PASS but for one swipe (D882 verified, D887 new).** Endless on, five presses each way, then held each way:

  | home | 2 games | 3 games | 5 games |
  |---|---|---|---|
  | Panels | PASS | NOT TESTED (film froze) | NOT TESTED (film froze) |
  | Pocket Quest | PASS | PASS | PASS |
  | Artwork library | PASS | PASS | PASS |

  Swipe with 2 games, three each way: **Hero, Card binder, Night menu PASS. Voltcap row FAIL:** swipes left and right move the row in the same way (D887). hw95_1_two_games.jpg, hw95_1_swipe.jpg, d887_voltcap_row_swipe.jpg
- **2 PASS, Cinema's tile NOT TESTED (D883).** Cinema's and Arctic hub's rows stop at both ends. Arctic hub's R1 panel has no Endless tile. In the Voltcap row the tile with the round arrows is there and lit (its label is just off the picture). Cinema's panel stayed folded on the picture. hw95_2_arctic.jpg
- **3 PASS (D880 verified).** 6 holds, 12 single presses: no flash while held, the picture comes after letting go. hw95_3_hero_held.jpg
- **4 PASS but for two rests (D876).** First visits, a press about every 0.9 s. hw95_4_first_frame.jpg
  - Disc station: printed disc and logo in the first frame for Game Boy, N64, NES, 3DS, GBA, GBC, GameCube, Genesis, DS, Dreamcast. **"Other apps": only the word on a plain disc for 4 frames**, then the printed one.
  - Spotlight: no black bars, the name in its place at once. A game without a cover: N64's console picture at once, **Game Boy's 3 frames late**.
  - Storage boxes: the same, Game Boy's 2 frames late.
- **5 PASS for tiles and name (D884), the logo coming in NOT TESTED.** Waiting tiles have a dark colour of their own in Spotlight, Hub, Bar, Hero tiles. Bar: empty for 0.32 s, then the name in letters. The logo itself never came in while its game was on the screen. hw95_5_late.jpg. New: D888, D889.
- **6 PASS for Airy (D881 verified), cut at the sides NOT TESTED.** The lit Play is whole on the main page, Details and Achievements, at text x1.3 too. At x1.3 no row had to scroll: Panels and Blades have an upright menu, Case flow's and Airy's four keys fit, none of them cut. hw95_6_windows.jpg. New: D885.
- **7 PASS (D879 verified).** hw95_7_signs.jpg
- **8 PASS (D870 verified).** "Nintendo 64" and "3 games" 6.7 : 1 (was 1.6). hw95_8_consoles.jpg
- **9 PASS, 0 crashes.** Held, late frames of all, no film running:

  | home | build | R2 | L2 | R2 | L2 |
  |---|---|---|---|---|---|
  | Disc station | qa-887 (its own round, same day) | 1 of 219 | 1 of 218 | 2 of 215 | 1 of 216 |
  | Disc station | qa-888 | 1 of 215 | 1 of 215 | 1 of 217 | 1 of 212 |
  | Spotlight | qa-887 (its own round, same day) | 2 of 211 | 2 of 210 | 2 of 217 | 1 of 210 |
  | Spotlight | qa-888 | 1 of 221 | 3 of 211 | 1 of 216 | 1 of 210 |

  | Hero held | Down | Up | Down | Up |
  |---|---|---|---|---|
  | qa-887, right before the update | 41 of 114 (36 %) | 43 of 166 (26 %) | 28 of 189 (15 %) | 33 of 180 (18 %) |
  | qa-888 | 46 of 126 (37 %) | 31 of 185 (17 %) | 30 of 192 (16 %) | 32 of 184 (17 %) |

  No worse, but Hero is still the heaviest of the three, most of all at the first hold after a start.

## HW-76.2, Library
Covers 3.5 s late, R2, R2, L2, L2, back on Nintendo 64: **PASS on film.** Tiles keep their places, waiting tiles have their own colour. As in qa-887 the covers came in while another category was on the screen, so the moment itself was not seen.

## Older open points
- HW-82.3, Master System with a made-up game: PASS in the Voltcap row, Grid and the game window. hw82_3_master_system.jpg
- NOT TESTED: a song in the R1 panel (HW-90, needs a full build), HW-89 1 to 5 and HW-90.5 (need a Thor), Steam, Peanuts and the music buttons (need the owner), late covers in Timeline, Consoles, Circuit, Cinema, Arctic hub (no time left).
- HW-96 (update 889, a swipe in every home): NOT RUN, 889 is not in this build. It doesn't touch GameDock.kt, so D887 should still be there (not tested).

## New, all small
- **D885** Panels' and Blades' window: Right moves the focus onto the "B Back" hint, which shows no light; Airy's after its last key too. d885_no_light.jpg
- **D886** Artwork library: one black frame when you go to a game with a picture. d886_artwork_library_black.jpg
- **D887** Voltcap row, 2 games, Endless: a swipe either way moves the row the same way.
- **D888** Hero tiles: no name while the logo is loading. d888_hero_tiles_name.jpg
- **D889** Spotlight, Hub, Bar: the last game's console stays beside the new game while its cover is loading. d889_console_before.jpg

## Put back
Settings compared entry by entry with the snapshot of the start: 1039 before, 1040 after, 14 differ. 11 are counters and time stamps. The other three are test data in the QA app: the made-up Master System game left a "first seen" date, a cover entry and an achievement number, and one other made-up game's achievement number changed by one. No setting differs. Theme Volt again. The 84 files of before are there, mine are gone, and so are my folders on the device. Brightness, screen timeout, rotation, font size, Wi-Fi, Bluetooth, do not disturb, density and volume (0) as before.
Production Voltcap 0.7.2 (installed 26 Dec 08:03) never opened for a test, in front again at the end.
