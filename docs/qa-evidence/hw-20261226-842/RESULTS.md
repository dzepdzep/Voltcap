# Flip 2 check of qa-842-9f9ea6f (HW-64, open parts of HW-58 to HW-62) - 26 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa on the owner's Retroid Flip 2, USB only, 18:23:51 to 18:35:41 (12 of 15 minutes). Android 13,
1920x1080 @ 360 dpi, screen at 60 Hz, battery 79-80 %. APK SHA-256 0c0866c9...3b3d = CURRENT_TASK.md, signer 4d133dde, installed over qa-841 with `install -r`.
Made-up library, covers and achievements, launches blocked. **0 crashes.** Screenshots, dumps and recordings are on the owner's PC only (they show installed apps).
"x1.3" = the QA scale hook (letters x1.3, everything x1.15).

A first round of HW-64.1 is NOT counted: the app was still on "Who's playing?", so no home moved. It was left with B and everything measured again; from then on each
run checked that the home was in front, and the pictures before and after show that the games moved.

## HW-64
- **1 Right held 2 s, no recording** (`gfxinfo`, reset before):

| Home | Frames | Janky | p50 | p90 | p99 |
|---|---|---|---|---|---|
| Case stacks, run 1 / 2 / 3 | 154 / 168 / 173 | **13.6 / 8.3 / 1.7 %** | 26 / 26 / 16 ms | 48 / 42 / 31 ms | 69 / 69 / 53 ms |
| the same on qa-841 | 138 / 149 / 146 | 23.9 / 20.8 / 20.6 % | 30 / 28 / 32 ms | 77 / 65 / 69 ms | 125 / 93 / 93 ms |
| Game shelf | 181 | 0.6 % | 12 | 19 | 26 |
| Rental shop | 182 | 0.6 % | 12 | 24 | 38 |
| Side menu | 177 | 1.7 % | 18 | 32 | 42 |
| Circuit | 181 | 1.1 % | 14 | 28 | 38 |
| Spotlight | 176 | 5.1 % | 22 | 36 | 57 |
| Grid | 180 | 1.1 % | 15 | 27 | 36 |
| TV room | 173 | 5.8 % | 15 | 38 | 69 |
| Arctic (reference) | 174 | 1.7 % | 15 | 24 | 44 |

  **Case stacks is clearly better (D137) but not even yet on the first two passes**; the third is smooth. The other seven: one run each, no numbers from 841 to compare with.
- **2 At rest, 5 s after a press:** Grid 35.5 %, TV room 34.2 % of one core (`top`); Voltcap row 35.7 %, Arctic 25.2 % the same way. All four draw about 60 frames a second at rest.
  qa-841 was not measured, so the gain itself (D717) is NOT confirmed.
- **3 Moving, filmed (three slow steps, then Right held 0.9 s), looked at frame by frame at 30 a second: PASS.** Frame, glow and lift on the right game, spines and cases in their places, nothing blinks in the slow steps.
  Held, the background follows every game that passes, so with a red cover between white ones Side menu, Spotlight and Case stacks go white - red - white within 0.1 s (seen, not counted as a defect).
- **4 Windows: PASS (D713, D714).** Artwork & details, Cartridge shell, Guide opened with the pad, x1.0 and x1.3: the first control lit. The same three by touch, x1.0: nothing lit, the first Down lights the first control.
  Cartridge shell x1.3: a whole row of three shells beside the filters, two rows by scrolling; RIGHT goes to the shells, LEFT back to the filters.
  Seen: Guide opened while its list still loads lights "Add guides folder"; the guides then come in before it.
- **5 PASS (D706, D712, D715).** Recap, x1.0 and x1.3: opened by touch nothing lit, R2 and L2 take the light to month, year and back. Cinema, no cover: the 80-letter name whole in five lines on the tile.
  Library's selected name on a nearly white picture: white, 2.8 : 1 to its dark edge (841, measured the same way: 2.1), readable by eye; the edge is a soft shadow, so it stays the weakest name on such a picture.
- **6 Memory card: PASS (D711).** Okami's save whole in ten screenshots, from flat to its tallest, with the small figure in the ball of light. God of War, Kingdom Hearts and Shadow of the Colossus whole.

## HW-65
NOT TESTED: 843 and 844 are not in this build. For the comparison later, qa-842, Right held 2 s: Voltcap row 14.4 % janky, p50 27, p90 57, p99 101 ms (153 frames); Hero carousel 0 %, p50 29, p90 31, p99 36 ms (184 frames).

## HW-58 to HW-62, what was open
- HW-58.4 Case stacks: see HW-64.1.
- HW-59 a 4:3 handheld: NOT TESTED.
- HW-60.1: Recap x1.3 PASS (only empty pages, the QA app has no play time). Battery saver (R1, tile held by touch) x1.0 and x1.3: buttons on the screen, nothing cut, but **a button is lit after touch: D719**.
  Working in the background: NOT TESTED (the window needs a real artwork search).
- HW-60.3: NOT TESTED, the QA app stops every start before the file is looked for. 60.4: NOT TESTED (needs an artwork account; Wi-Fi was left on). 60.6: NOT TESTED (the owner's account).
- HW-61.1, .3, .5, .6, .9, .11, .12 and RetroArch's core in .10, HW-62.2 (Steam), HW-62.5 (Peanuts): NOT TESTED (app games, the owner's accounts or server, a phone, apps that aren't installed).

## New
- **D719** (low, new with 842): R1 opened with the button, the Battery saver tile held by touch: "When the battery is low" is lit when the window opens; on qa-841 nothing was. By the code: the R1 panel is a window of its own
  and doesn't tell KeyInput about a touch (`noteInput`), so the next window still counts as opened with the pad (`openedByPad`). Other windows opened by touch from that panel: not checked.

## Restored
"restore verify: OK"; font 1.0, brightness 161, timeout 1800000, rotation 1, Wi-Fi 1, Do not disturb and Bluetooth as before; the owner's Voltcap untouched (0.7.2 / 83, same install time) and in front;
the check's own files (pictures, five made-up games, scripts, recordings) removed from the device.
