# Flip 2 check of qa-841-8c7c3aa (HW-63, open parts of HW-58 to HW-61) - 26 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa on the owner's Retroid Flip 2, USB only, 12:57:32 to 13:11:19 (14 of 15 minutes). Android 13,
1920x1080 @ 360 dpi, battery 79-80 %. APK SHA-256 54d9cb6a...e406 = CURRENT_TASK.md, signer 4d133dde, installed over qa-840 with `install -r`.
Made-up library, covers and achievements, launches blocked. **0 crashes.** Screenshots and dumps are on the owner's PC only (they show installed apps).
"Larger" = Voltcap's own Text size, set by touch and put back. "x1.3" = the QA scale hook (letters x1.3, everything x1.15).

## HW-63
- **1 Settings search: PASS (D704).** "ROM folders", "Steam games", "Check for updates", "Rediscover": the setting itself lit 1 s after A, Down goes on from there.
  "Over other apps" (a heading): 1 s after A "Home" is still lit in the side list, at 3 s "Allow "Display over other apps"" under the heading is, Down goes on from there.
- **2 Orange on a nearly white picture (D706): better, one part left.** x1.0, style "Nothing", measured from the screenshots (the same picture on 840 in brackets):
  Voltcap row's category: letters to their dark edge 3.4 : 1 (2.3), to the picture 1.4 : 1 (1.1): readable. "NEW - NOT PLAYED YET": 5.7 : 1 to the edge (2.3), 3.0 : 1 to the picture (2.2): readable.
  Library's other tabs and count: readable by eye. **Library's selected name: 2.2 : 1 to its edge (1.6), 1.5 : 1 to the white picture (2.0): still pale**, carried by a soft shadow only.
- **3 Text size on Larger: PASS (D705, D707 to D710).** Generations with Dreamcast and "Super Nintendo Entertainment System": name whole, nothing over it. Drawers: "Nintendo Entertainment System"
  and "Super Nintendo Entertainment System" in three whole lines, also on closed drawers. Slides: the cover clear of "Platforms 14 / 24". Twin icons: "All games" ends above the left panel.
  Accounts: "RetroAchievements" in one piece. x1.0 once each: whole as before.
- **4 PS2 saves (D711): in part.** Okami's icon (a flat green ball) turns in the middle of its place now. It stretches to about twice its height and is then **cut off flat at the top**
  (three of eight screenshots). Not selected it rests in the long shape over its own shadow. God of War (a blade), Kingdom Hearts (a picture box) and Shadow of the Colossus (a black horse) turn in place, whole.
- **5 Cinema, no cover, a name of 80 letters, x1.0: FAIL (D712).** One line on the tile, cut after "The Long Chr"; the same with the made-up long names. The name above and the line under the row are whole.

## HW-58
- 4 **Case stacks, Right held 2 s, no recording, three runs: FAIL (D137): 23.9 % / 20.8 % / 20.6 % janky**, p50 30 / 28 / 32 ms, p90 77 / 65 / 69 ms, p99 125 / 93 / 93 ms
  (138 / 149 / 146 frames). For comparison Arctic, the same press: 1.8 % janky, p50 16, p90 28, p99 38 ms (226 frames).

## HW-59
- 2 Library: after a button press the selected long name slides, the others stand still (six screenshots): PASS (D610). (Without a press for 30 s the home rests; that is why it stood still on 840.)
  Cinema: see HW-63.5.
- NOT TESTED: a 4:3 handheld.

## HW-60
- 1 Windows, x1.0 and x1.3, opened with the pad: Artwork & details, Cartridge shell, Guide: buttons on the screen, B goes back. **Nothing is lit when they open: D713** (the Start menu itself lights "Play").
  **Cartridge shell x1.3: the list of shells has no room, only filters and buttons show: D714.**
  Battery saver (R1, tile held) x1.0 by touch: all on the screen, nothing lit: PASS; x1.3 NOT TESTED (the script missed the tile).
  Recap x1.0 (Stats > This week): week, month, year with R2, buttons on the screen; no play time in the QA app, so only empty pages. Opened by touch "Week" is lit, and the light stays on "Week" on month and year: **D715**.
  NOT TESTED: Working in the background, Recap at x1.3.
- 2 Console browsers with Text size on Larger: Generations, Drawers, Slides whole (HW-63.3); Blades and Channel passed on 840: PASS.
- 3, 4, 6: NOT TESTED (the QA app never starts a game; Wi-Fi was left on; the owner's account).

## HW-61
- 2 Screensaver, "Fade to black after" 5 minutes (Settings' shortest; the task says 1): PASS. Black after 5 minutes, two frames counts 4 s apart the same (11356), one press brings Home back. The console line says "PlayStation 2". Set back to 10 minutes.
- 4 Text size on Larger, all by D-pad: Accounts > Spotify (field, Copy, the switch, then Steam and RomM) and Home > Layout options > Colours for this layout and the options after it: every lit button whole, no name cut: PASS.
- 10 "wonderswancolor": the console is in Settings > Emulators as "WonderSwan Color". Whether RetroArch's core is offered: NOT TESTED (RetroArch isn't installed on this Flip 2).
- 1, 3, 5, 6, 9, 11, 12: NOT TESTED (app games, the owner's accounts or server, a phone).

HW-62.2 (Steam) and .5 (Peanuts): NOT TESTED (the owner's sign-in, games and Drive).

## New
- **D712** (low): Cinema, no cover: a very long name is still one line, cut. 841 changed the tile's own text to four lines; what shows on the Flip 2 is the console's plate with the name (SmartTileArt's title), one line.
- **D713** (low): Artwork & details, Cartridge shell and Guide opened with the pad: nothing is lit until the first Down.
- **D714** (low): Cartridge shell x1.3: search field, two rows of filters and the footer fill the window, no shell is visible until you scroll.
- **D715** (low): Recap: the light stays on "Week" when R2 turns to month or year; opened by touch "Week" is lit too.
- Still open: D706 (Library's selected name), D711 (Okami's icon cut at the top), D137 (Case stacks).

## Restored
"restore verify: OK"; font 1.0, brightness 161, timeout 1800000, rotation 1, Wi-Fi 1, Do not disturb and Bluetooth as before; the owner's Voltcap untouched (0.7.2 / 83, same install time) and in front;
the check's own files (pictures, five made-up games, scripts) removed from the device.
