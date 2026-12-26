# Flip 2 check of qa-840-34b3d1c (HW-62, HW-58, parts of HW-59 to HW-61) - 26 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa on the owner's Retroid Flip 2, USB only, two runs: 11:05:47 to 11:19:57 and 11:28:14 to 11:38:17 (the second with the owner's OK). Android 13,
1920x1080 @ 360 dpi, battery 79-80 %. APK SHA-256 6779d47f...5d73 = CURRENT_TASK.md, signer 4d133dde, installed over qa-833 with `install -r`.
Made-up library, covers and achievements, launches blocked. **0 crashes.** Screenshots and dumps are on the owner's PC only (they show installed apps).

## HW-62
- **1 Achievement lists: PASS (D698, D700).** A made-up set of 120. Full list: 119 presses down and 119 up, a dump after each: one achievement per press,
  no wrong step; the lit one always in view (at most 12 px still scrolling in). After the last one Down goes to "All games".
  Disc station: 119 down and 118 up the same. Camera: 119 down one by one, the first 23 up one by one, the rest up fast and counted right.
  Arcade: opened on "Locked only" (the order picked before is kept), 71 down and 11 up one by one.
  All / Locked / Unlocked / Next up by touch: one tap each, right list. By pad in the full list only "All" was pressed. The layouts' order key with A: one press, one order
  (Disc: locked, got, next up, to get; Arcade: locked, unlocked, next up, to get, earned; Camera: earned, latest, points, rarest, set).
- **2 Steam: NOT TESTED** (needs the owner's sign-in).
- **3 Settings: PASS (D701).** By touch: all 21 sections, and 31 sub-pages in Home, Game look, Theme, Achievements and Metadata, each open on the first tap, most of them
  tapped shortly after Back. By pad: the 15 sub-pages of Home and Controls, one A each, B back on the same row.
  Second run: the 8 sub-pages of Music & sound and Controls by touch, all open on the first tap. (Six taps missed in the first pass: the script's own swipe had put the row under the header; the four sections
  and Round shortcuts were done again after a slower scroll, all right.)
- **4 Names on a light picture: game names PASS (D702), the orange category line FAIL (D706).** Second run: a made-up near-white cover, background "game art", style "Nothing" tapped
  and lit. x1.0 only. Game name (white, thin dark edge) readable in Voltcap row, Tiles, Arctic, Case flow, also Library's panel, Spotlight, Cinema, Hero. In Tiles and Arctic the home
  dims the picture behind the name by itself, so those two say little about the edge. Category readable in Tiles, Arctic, Case flow. Voltcap row's category line and Library's
  selected name are orange on light: **D706**. The same with "Names over pictures" on Soft shadow and Dark edge (Voltcap row and Arctic looked at).
  The search "hard to read" finds "Names over pictures", A opens Name & logo with it lit: PASS (D703).
- **5 Peanuts Native: NOT TESTED** (needs the owner's games and Drive).

## HW-58: PASS (D601 to D605), Case stacks FAIL
- 1 Search by pad + B, by pad + tick, by touch + tick: the field is lit, Down goes to the first result, Down again to the second. A profile's name by touch: "Toni" + "qa" = "Toniqa".
- 2 Dashboard x1.3: "Library", "Network", "On this device" whole, the right column's lines in one size.
- 3 No cover, Ocarina of Time: Handheld ribbon, Cross menu, Pocket Quest: nothing on the name. A folder "wonderswancolor": "WonderSwan Color", badge "WSC".
- 4 **Case stacks, Right held 2 s, no recording, three runs: 24.5 % / 22.9 % / 17.2 % janky, p50 30 / 29 / 32 ms, p90 77 / 73 / 65 ms, p99 113 / 117 / 109 ms**
  (139 / 144 / 151 frames; layout opened about 2.5 s before, made-up covers). Added to D137.

## HW-59
- 1 Pocket Quest x1.0: category names in line with their icons.
- 2 Library x1.0, very long names: the names not selected stand still in three screenshots over about 4 seconds. The selected one stood still too: **sliding NOT CONFIRMED**
  (no recording made). Cinema x1.0: names on coverless tiles whole for real names ("Crash Bandicoot", "Donkey Konga"); a made-up name of about 80 letters is one cut line there,
  though D608's fix speaks of three lines (its whole name stands under the row).
- 3 Memory card: the light behind the lit disc fades out all round. PS2 save icons: not right, **D711**.
- 4 x1.3, "The Legend Of Zelda Ocarina Of Time": PASS. Channel, Twin icons whole lines, File select's two lines together. Twin desk: the name fitted one line, the console's line under it whole (a two-line name there, D616, NOT TESTED).
  N-Gage folder: "N-Gage".
- 5 File select x1.0, first game: "SELECT FILE" free of its corner in five screenshots over about ten seconds: PASS. Cover details x1.3, two-line name: the console's line free of the case: PASS.
- NOT TESTED: a 4:3 handheld.

## HW-60
- 1 Windows: the Start menu by pad (x1.0): first row lit. Artwork & details (x1.0), Cartridge shell and Guide (x1.0 and x1.3) by touch: nothing lit, the first Down lights the first field;
  the last two closed by touch: nothing lit, no button off the screen. NOT TESTED: these windows opened with the pad, Working in the background, Battery saver, Recap.
- 2 Console browsers, three quick rights, two lefts, one right: all five turn and stop on the right console. x1.0: names whole in all five. x1.3: Blades and Channel whole;
  **Generations D707, Drawers D708, Slides D709**.
- 5 Search: "RetroAchievements" and "Clock" open the right place with it lit. "ROM folders" and "Steam games" open Library, but the light stays on "Home": **D704**.
- 3, 4, 6: NOT TESTED (launches were blocked; Wi-Fi was left on; the owner's account).

## HW-61
- 2 Screensaver: its console line reads "Nintendo GameCube", "Other apps"; no PS2 game came up. Black screen NOT TESTED (Settings' shortest choice is 5 minutes, the task says 1).
- 4 Text size on Larger, by D-pad: Screensaver to its end, Backup to "Reset settings" (only lit, never pressed), Categories to "Category screen": every button whole.
  Accounts: "RetroAchievement / s" breaks inside the word: **D710**. NOT TESTED: Spotify's own part (only its row seen), "Colours for this layout" (the D-pad walked the side list).
- 7 R1 > overlays, 640 dp wide: the first line is in view when it opens: PASS.
- 8 Touch: PASS. Cinema, Arctic, Case flow, Circuit: two games on, the game in the middle tapped: that one opens. After R2 a tap on "Game Boy" opens Game Boy. A tap on a profile
  with a PIN asks for it (nothing typed).
- 1, 3, 5, 6, 9 to 12: NOT TESTED (app games, the owner's accounts or server, a phone).

## New
- **D704** (low): Settings search, "ROM folders" or "Steam games", A: the right page (Library, Your games), but "Home" is lit in the side list instead of the setting, still after 2.8 s;
  Down then goes to "Game look". Five of five tries.
- **D705** (low, looks only): Twin icons x1.3: the "All games" pill lies over the top edge of the left panel (about 20 px).
- **D706** (medium): on a light picture the orange category line ("SEGA DREAMCAST") in Voltcap row is hard to read, about 1.2 : 1 measured from the screenshot ("NEW · NOT PLAYED YET" about 2 : 1);
  Library's selected name in orange on white about 2 : 1, its category tabs grey on light grey.
- **D707** (medium): Generations x1.3: the lower third of the console's name is cut off by the line under it; "HANDHELD" touches the console's picture.
- **D708** (low): Drawers x1.3: "Nintendo Entertainment System" and "Super Nintendo Entertainment System" are one line sliding through the label, also on drawers not selected; at x1.0 two whole lines.
- **D709** (low): Slides x1.3: the cover lies over the lower part of "Platforms" and "14 / 24".
- **D710** (low): Accounts, Text size Larger: "RetroAchievement / s".
- **D711** (low, to be looked at): Memory card, PS2: Okami's save icon is a small flat green shape beside the light, Shadow of the Colossus' a flat black horse. The first one changes between two
  screenshots, so it turns. Not compared with the real icons.
- D137 again: Case stacks, numbers above.

## Restored
"restore verify: OK"; font 1.0, brightness 161, timeout 1800000, rotation 1, Wi-Fi 1 as before; the owner's Voltcap untouched (0.7.2 / 83, same install time) and in front;
the check's own files removed from the device. After the second run the same, verified again.
