# Flip 2 check of qa-892-b4e60a4 (HW-99, what HW-96, HW-95, HW-90, HW-89 and HW-88 left open) - 29 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa on the owner's Retroid Flip 2, USB only. On the device from 22:14:51 to 22:26:34, 11 min 43 s with putting back. Android 13, 1920x1080, 360 dpi, battery 79 to 80 %, 26.7 to 27.2 degrees.
APK SHA-256 298408f4...2308 = the one given, package com.shelf.launcher.qa, signer 4d133dde, installed over qa-891 with `install -r`, checksum on the device the same. Made-up library and covers, "Who's playing?" passed before the first film, launches blocked. **0 crashes.**
Films and most screenshots stay on the owner's PC (they show installed apps). The USB link dropped twice for a moment; the two steps it hit were run again from their start.

## HW-99
- **1 PASS (D894 verified).** Case flow's window, themes Volt and Lobby, Right through all keys: one key looks chosen, the round ones too. hw99_1_caseflow_window.jpg
- **2 PASS (D895 verified), but D899.** hw99_2_cube_counts.jpg

  | category | look | it says | opened |
  |---|---|---|---|
  | Other apps | Classic and Hub | 0 games | goes on to Sega Dreamcast (D899) |
  | Android | Classic, 22:16 | 7 games | 7 |
  | Android | Hub, 22:20 | 8 games | 8 |
  | Game Boy, Game Boy Advance | Classic | 1, 3 | 1, 3 |
  | SNES | Classic and Hub | 6 games | 6 |

  7 and 8: an app was installed on the device from elsewhere at 22:17:47, between the two looks; probably that one. Number and list agree both times.
- **3 PASS (D896 verified).** Pocket classic, on the game card: five short flicks each way = one game each; a long swipe four games, each way; a tap opens. hw99_3_pocket_swipes.jpg
- **4 PASS but for Airy with "More" open (D897 in part).** Font 1.6, parts 1.5. Storage boxes, File select and TV room: no line cut, "More" closed and open. hw99_4_large_text.jpg. **Airy: fine closed; with "More" open the facts line is cut at its lower edge.** d897_airy_more_open.jpg
- **5 PASS (D898 verified).** Tiles, Wide cards, Small cards, row by row down to the end and up: at every stop the lit tile's name and count are clear of the fade. hw99_5_categories.jpg
- **6 PASS but for the news row (D900).**
  - Player card: a sideways swipe opens the playlists and the next one closes them, as the code means it; the games stay. **Its slider: NOT TESTED.** The made-up song has no length, so the card shows none.
  - **News card: FAIL.** A sideways swipe on it opened the article in the browser (D900). That page was closed again with Back; nothing was done on it. Not repeated.
  - Edit Home: a finger drags the news card to its new place; Discard puts it back.
  - Key rows of Resume's and Cube menu's windows while they scroll: cut cleanly beside the arrows, at rest again after 5 to 8 frames.
  - Taps: Cube menu's Classic look, Arctic hub, Game shelf: the first picks, the second opens. hw99_6_taps.jpg

## Left open by older points
- **HW-89.6 PASS, now with covers.** Screensaver: a name of five lines stays beside the cover; with music, title and artist together. hw89_6_screensaver.jpg
- **HW-88.1 again PASS.** 8 starts with Right or Left held at once: Case flow 4, Case stacks 2, Game shelf 2. No crash.

## Not tested
- The player's slider, and a song in the R1 panel (HW-90.1): the compatibility build has no playback control; needs a full build.
- HW-96.5 (second screen), HW-90.5, HW-89.1 to 89.5: need a Thor.
- Steam, Peanuts and the music buttons (need the owner).

## New, both small
- **D899** Cube menu: opening an empty category lands in the next console instead of saying it is empty. d899_empty_category.jpg
- **D900** A sideways swipe on the news card opens the article in the browser. Film only (it shows other people's headlines).

Seen by the way, no number given: Storage boxes' window at the largest text, the "NINTENDO 64" label covers part of the cartridge's picture. Edit Home: a swipe over the games still changes the game. Choose a category, back up in the first row: the title "Choose a category" stays in the fade until one more Up goes to Options.

## Put back
Settings compared entry by entry with the snapshot of the start: 1041 before, 1045 after, 20 differ: counters and time stamps, notes the app made about the app installed meanwhile, an empty Edit Home mark, and the place the Cube menu was last at. No setting differs. Theme Volt, text size, tile look and Cube look as before. The 84 files of before are there, mine are gone, and so are my folders on the device. Brightness, screen timeout, rotation, font size, Wi-Fi, Bluetooth, do not disturb, density and volume (0) as before.
Production Voltcap 0.7.2 (installed 26 Dec 08:03) never opened for a test, in front again at the end.
