# Flip 2 check of qa-880-fbb2032 (HW-87, HW-86) - 28 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa on the owner's Retroid Flip 2, USB only, 22:38 to 22:52 (14 of 15 minutes). Android 13, 1920x1080, 360 dpi (480 dp high), battery 79-80 %, 27 degrees.
APK SHA-256 d4c20b31...939e = the one given, installed over the older QA app with `install -r`. Made-up library, covers, achievements, play time and saves, launches blocked. **1 crash (D851, the first thing to fix), with the new switch "Case sides like the real ones" on; none otherwise.**
In this QA app "Realistic cartridge shapes" was switched off in an earlier round. For the run it was set to what a new install has (on), and put back afterwards.
L2 / R2 filmed at 60 frames a second, the rest at 30, looked at frame by frame. Films and most screenshots stay on the owner's PC (they show installed apps).

## HW-87
- **1 PASS for L1 and R1 (D834 verified).** Save Vault, eight consoles. L1 every 3 s: nine of nine, the console's name in view above its saves, the lit save whole. L1 every 0.7 s: nine of nine on film; R1 every 0.7 s: nine of nine. d834_vault.jpg
  **Down after L1: PASS with 0.3 s between the two (four of four), with 0.2 s (four of four) and with 0.1 s (four of four), FAIL right behind it (D848, small):** with no pause between the presses you land in another console, four of four: twice Down went on from the save you were on before L1 (from Game Boy Advance to Super Nintendo instead of back to Game Boy Advance), twice, L1 having gone round the end of the list, it ended one console above. Wherever it lands, the name is in view and the save whole. d848_l1_then_down.jpg
- **2 PASS (D843, D844 verified).** Metroid Fusion, whose logo can't be loaded: its sticker is printed in the first frame it is on screen, in Grid (twice), the game window, Pocket Quest (twice) and Inspect; no empty one at any change in the two films (639 frames). d843_sticker.jpg. Stickers without a cover read "Pokemon Emerald", "Tetris", "Mario Kart 64", "Super Metroid". d844_names.jpg
- **3 PASS (D845 verified).** An own picture set for the cartridge shows; removed, the drawn cartridge is back at once, in Grid and in the window, and after a restart. d845_removed.jpg
- **4 PASS (D846, D847 verified).** Whole covers off: 2:3 covers fill their tiles in Tiles and Spotlight, no strip. d846_tiles.jpg. Magazine: four whole achievement pictures. Orbit, largest text: "NOV 1, 2026" on one line. d847_magazine_orbit.jpg
- **5: Cardboard box 5 frames without a case (D829, better: 12 with qa-871, 7 with qa-878), recap PASS.** L2 back to All at 60 frames a second, the second and third time alike: 5 frames, 0.08 s; the shadows of the cases are there already in them. d829_box.jpg. The recap: the falling covers stay below the date, "This week - 28 Dec - 3 Jan" is readable in every frame. hw87_5_recap.jpg
- **6: PASS in Voltcap row, not in Grid and Tiles (D850).** `playfix` works (log: "playfix mastered=Super Mario 3D Land (USA)"). Golden mark, on its selected card:
  - As installed ("Badge with text"): Voltcap row the pill "Mastered" and the golden sheen, Tiles the sheen, Grid the sheen on a cartridge and on a case, but **nothing on an ordinary cover**.
  - Settings > Game look > Mastered games on "Golden border": **PASS in Voltcap row** (golden frame, no pill), **FAIL in Grid and Tiles (D850, small)**: the picture is the same as with the badge, no golden frame, though that page says "The same in every layout". By the code only GameCard reads the setting. hw87_6_golden.jpg

## HW-86, "Case sides like the real ones"
- **The switch: PASS** by touch, its text whole. Switched on and saved (by the test hook; while hooks preview, a touch isn't written on purpose) it is still on after a restart of the app.
- **The new sides: PASS** in Game shelf, Case flow and Case stacks for GBA, SNES, N64, PlayStation 2, GameCube and Mega Drive, and in Inspect turned to both sides for GBA, SNES, N64, PlayStation 2 and GameCube. Names whole, a very long one on four lines. A cardboard box has the same side left and right; a plastic case keeps its opening edge on the right. hw86_shelf.jpg, hw86_caseflow.jpg, hw86_stacks.jpg, hw86_inspect.jpg
- **Empty dark side: PASS but for D849.** On film, going to the console and back twice: a side is there with the case or 1 frame after it. **D849, small: a game whose logo can't be loaded (Metroid Fusion) shows a dark, empty side for 1.5 s, then its name, on every visit** (Game shelf two of two; Case flow two of two, there a side in the cover's colour without a name). Cause by the code: `rememberCaseSide` still has the wait that was taken out for the stickers (D843). d849_dark_side.jpg
- **Games with a scan: PASS**, the same with the switch on and off (Game shelf, Case flow). hw86_scans.jpg
- **Left / Right held, three runs each way, switch on and off in turn: PASS.** Case flow 1.2 to 3.0 % janky on (8.3 % once, the very first pass), 0.6 to 2.4 % off. Case stacks 0.6 to 4.3 % on, 1.2 to 8.8 % off. First hold right after a restart: 26 % janky off; on: the crash below, so no number.
- **Off again: PASS**, Game shelf and Case flow look as before the switch was touched. Set by the test hook; switching it off by touch at the end is NOT TESTED (the crash came first).
- **D851, crash, once.** Switch on, app restarted, Case flow, Right held about 1 s after the home was there: "IllegalStateException: Reading a state that was created after the snapshot was taken", in HomeScans.of, from Case3D in CaseFlowRow. One of two starts with the switch on (the other one was not held right away); one start with it off was fine. Not repeated, the time was needed for putting back.
  Cause by the code: WarmCaseNeighbours (RealMedia.kt, 879) asks `HomeScans.knownHere(key)` for the cases ahead on Dispatchers.IO, only when `caseSideFor(g)`, so only with the switch on. `knownHere` makes the game's Slot there (two `mutableStateOf` in a plain HashMap); if the row, whose snapshot is older, reads that slot, Compose throws. `HomeScans.known(key)` asks the same without making a slot. **To be fixed before the switch is on by default.** d851_crash.txt

Seen, no number:
- A logo picture with clear margins is printed on the side with its margins, so it comes out small (the made-up logos: a third of the name's length). Real logos cut close don't show it.
- Game shelf, switch on, several games of the console with a side scan: a game without one gets its new side in the width learnt from those scans (RealSpineShape). With the made-up, very slim scans that leaves a thin side with tiny letters beside an empty strip. With scans of the real shape the two agree; worth a thought when a console's scans are odd.

## Not tested
Steam, Peanuts and the music player's buttons (the owner's). A new install's defaults (the QA app may not be uninstalled).

## Put back
Test app's settings put back from the snapshot of the start and compared entry by entry (1033 before, 1034 now): 16 differ, all counters, time stamps, the last place and the last page of Settings. The one entry more is `case_spines` = off, the app's default, now written down. `lit_carts` is off and `whole_covers` on again, as before the run. Of its 85 files 84 are there; the missing one, `voltcap_test_snapshot_verify.txt`, is the test hook's own note of the last restore. The 45 I had added are gone, and so are my folders on the device.
Brightness, screen timeout, rotation, font size, Wi-Fi, Bluetooth, do not disturb and density as before. Production Voltcap 0.7.2 (installed 26 Dec 08:03) never opened for a test, in front again as at the start.
After the crash the QA app showed its own page "Voltcap closed unexpectedly last time"; it may show it once more at its next start (Continue).
