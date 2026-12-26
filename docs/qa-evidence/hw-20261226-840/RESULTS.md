# Flip 2 check of qa-840-34b3d1c (HW-62, HW-58, parts of HW-59 to HW-61) - 26 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa on the owner's Retroid Flip 2, USB only, 11:05:47 to 11:19:57 (14 of 15 minutes). Android 13,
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
  Not touched: the sub-pages of Music & sound and Controls. (Six taps missed in the first pass: the script's own swipe had put the row under the header; the four sections
  and Round shortcuts were done again after a slower scroll, all right.)
- **4 Names on a light picture: NOT TESTED (D702).** The game picked had no cover, so the near-white picture never showed; style "Nothing" wasn't set either.
  The search "hard to read" finds "Names over pictures", A opens Name & logo with it lit: PASS (D703).
- **5 Peanuts Native: NOT TESTED** (needs the owner's games and Drive).

## HW-58: PASS (D601 to D605), Case stacks FAIL
- 1 Search by pad + B, by pad + tick, by touch + tick: the field is lit, Down goes to the first result, Down again to the second. A profile's name by touch: "Toni" + "qa" = "Toniqa".
- 2 Dashboard x1.3: "Library", "Network", "On this device" whole, the right column's lines in one size.
- 3 No cover, Ocarina of Time: Handheld ribbon, Cross menu, Pocket Quest: nothing on the name. A folder "wonderswancolor": "WonderSwan Color", badge "WSC".
- 4 **Case stacks, Right held 2 s, no recording, three runs: 24.5 % / 22.9 % / 17.2 % janky, p50 30 / 29 / 32 ms, p90 77 / 73 / 65 ms, p99 113 / 117 / 109 ms**
  (139 / 144 / 151 frames; layout opened about 2.5 s before, made-up covers). Added to D137.

## HW-59 (samples)
- Pocket Quest x1.0: category names in line with their icons. Cinema x1.0: the name on a coverless tile whole. x1.3: Channel, Twin icons, Twin desk and File select: the names on
  screen whole (short names only). Memory card: the light behind the lit disc fades out all round.
- NOT TESTED: long and two-line names, names standing still in Library, the PS2 save icon, N-Gage (the made-up file wasn't listed), File select for ten seconds, Cover details.

## HW-60, HW-61 (samples)
- HW-60.5 Search: "RetroAchievements" and "Clock" open the right place with it lit. "ROM folders" opens Library, but the light stays on "Home" in the side list: **D704**.
- HW-61.8 Case flow: two games on, the game in the middle tapped: that one opens. Cinema, Arctic, Circuit: NOT TESTED (the taps missed the game).
- Everything else in HW-60 and HW-61: NOT TESTED (time, or the owner's accounts, a phone, app games).

## New
- **D704** (low): Settings search, "ROM folders", A: the right page (Library, Your games), but "Home" is lit in the side list instead of the setting. Seen once, read from the dump 1 s after A.
- **D705** (low, looks only): Twin icons x1.3: the "All games" pill lies over the top edge of the left panel (about 20 px).
- D137 again: Case stacks, numbers above.

## Restored
"restore verify: OK"; font 1.0, brightness 161, timeout 1800000, rotation 1, Wi-Fi 1 as before; the owner's Voltcap untouched (0.7.2 / 83, same install time) and in front;
the check's own files removed from the device.
