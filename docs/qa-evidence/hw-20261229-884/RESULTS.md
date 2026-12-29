# Flip 2 check of qa-884-c6b0cf3 (HW-91, HW-76.2, HW-48 in part) - 29 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa on the owner's Retroid Flip 2, USB only. Tests 10:54:01 to 11:08:13. **Everything was put back at 11:11:04, so the device was in use for 17 min 3 s, 2 minutes over the 15; the extra time was only for putting back.** Android 13, 1920x1080, 360 dpi, battery 79 to 80 %, 24 to 25 degrees.
APK SHA-256 9515e007...fdb1 = the one given, signer 4d133dde, installed over qa-883 with `install -r`. Made-up library, 39 made-up covers on the device before the first film, the page "Who's playing?" passed before every film, launches blocked. **0 crashes.**
The USB link dropped several times: a program on the PC kept closing the shared adb server (which one was not found). The steps that were cut off were done again; that cost the time for most of HW-48.
Films and most screenshots stay on the owner's PC (they show installed apps).

## HW-91
- **1 PASS (D862, D863, D865 verified).** Lobby. Choose a category in Tiles and with small cards: names 8.9 to 9.3 : 1, counts 5.6 : 1 (paler only where the page fades out at its lower edge); the lit name's blue is a little weak (3.2 to 4.1 : 1). Save Vault, list and page, with the "?" button: readable. Weekly recap: big number 5.6 : 1, bars in the same light blue. Voltcap row, three games with covers: console line 6.8 to 13.9 : 1, "NEW - NOT PLAYED YET" 8.4 to 14.5 : 1. hw91_1_light.jpg
- **2 PASS (D864 verified).** Lobby with Memory card: Settings' left list and the Controls card are solid; in the dark theme (Volt) the card too. hw91_2_solid.jpg
- **3 PASS (D866 verified).** Film at 60 frames, Right and Left held 2 s: each case rises a little as you pass; on letting go the last one comes out whole, once, without a jump back. Late frames, held, no film running: 0.48, 0.47, 0.46, 0.46 % (qa-881 0.46 to 0.97 %), half within 11 to 13 ms, nine of ten within 18 to 21 ms. Single steps were not filmed on their own. hw91_3_shelf_held.jpg
- **4 FAIL (D867 only in part).** Films looked at frame by frame at 60 a second:

  | home | changes to a game with a cover picture | frames with an empty middle case |
  |---|---|---|
  | Case flow, a press about every 0.9 s | 7 | 5, 6, 5, 7, 4, 5, 5 |
  | Case flow, after a wait of 1 s or more | 3 | 2, 2, 2 |
  | Case stacks | 3 | 2, 2, 0 (the 0 on coming back) |
  | Rental shop | 2 | 2, 2 |

  Before (qa-881): 2 to 4 frames of 30, that is 4 to 8 of 60. So it is better after a wait and as before with quick presses. Games with a drawn cover have it in the first frame. For one frame the old game's name still stands under the new case. hw91_4_empty_case.jpg
  A category left in the middle opens on the game you left, in the first frame; that game (Super Metroid) has a drawn cover, so with a cover picture this is NOT TESTED.
- **5 PASS (D868 verified), Tiles in wide shape NOT TESTED** (the look I set left the tile square). One cover file renamed and renamed back: Voltcap row, Grid, Hero, Case flow and Tiles show the drawn cover; Channel grid, a wide card, too. In Voltcap row and Hero the name stands beside the cover, not on it. hw91_5_cover_gone.jpg
- **6 PASS (D869 verified).** Golden border, mastered game without a cover: gold frame in Library, Channel grid (thin, inside the blue focus frame), Grid and Hero; in Voltcap row and Tiles too. hw91_6_gold.jpg

## HW-76.2
**PASS, held, in Voltcap row, Tiles and Grid.** Covers made to come 5 s late, Right held about 2.5 s from a fresh home, on film: the tiles keep their places while covers are missing, and nothing moves when they come in. hw76_2_late_covers.jpg
Seen: in Tiles a tile that is still waiting is plain black with only the console's logo; Voltcap row and Grid have a coloured one.
NOT TESTED: L2 / R2 with covers missing, and the other homes.

## HW-48
Consoles with 2 (GameCube), 3 (Game Boy Advance) and 5 games (SNES), Endless on; Right six times, Left six times, then both held 0.9 s.
- **Voltcap row PASS:** the games slide one way, none jumps to the other side, none is missing at rest. hw48_endless.jpg
- **Tiles PASS:** with 5 games the row slides one way; 2 and 3 games all fit on the screen, so they stand still and only the frame goes round.
- Hero NOT TESTED: Left and Right turn its info pages there; the games go up and down.
- NOT TESTED, no time left: the carousel look, Airy, Night, Cards, Cross, Panels, Custom, Cinema, Bar, and swipe.

## New
- **D872, small: Case flow and Case stacks, L2 / R2: the middle case changes its look after it opens.** Saturn: empty, cover with the SEGA SATURN band (2 frames), empty (1 frame), then the cover without the band, which stays. Game Boy: the band goes for 1 frame and comes back. d872_case_changes.jpg

## Not run
HW-92 (not in this build). D870 and D871 are fixed in 885 and were not looked at.

## Put back
Settings from the snapshot of the start, compared entry by entry: 1038 before, 1039 after, 14 differ. Twelve are counters, time stamps and one new entry in the back-cover look-up list. The other two belong to the made-up library, which the test hooks write: seven games have another made-up achievement number (990010 instead of 990012 and so on), and the made-up pictures' list was written again. The theme had stayed on Lobby after the first putting back; found by the comparison and set to Volt again.
The 84 files of before are there, mine are gone, and so are my folders on the device. Brightness, screen timeout, rotation, font size, Wi-Fi, Bluetooth, do not disturb, density and volume (0) as before.
Production Voltcap 0.7.2 (installed 26 Dec 08:03) never opened for a test, in front again at the end.
