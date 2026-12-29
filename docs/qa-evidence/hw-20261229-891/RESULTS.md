# Flip 2 check of qa-891-b618048 (HW-98, what HW-97, HW-96 and HW-95 left open) - 29 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa on the owner's Retroid Flip 2, USB only. On the device from 20:31:59 to 20:45:41, 13 min 42 s with putting back. Android 13, 1920x1080, 360 dpi, battery 79 to 80 %, 25.2 to 26.7 degrees.
APK SHA-256 7ccc3642...3b2b = the one given, package com.shelf.launcher.qa, signer 4d133dde, installed over qa-890 with `install -r`, checksum on the device the same. Made-up library and covers, "Who's playing?" passed before the first film, launches blocked. **0 crashes.** Films looked at at 60 frames a second.
Films and most screenshots stay on the owner's PC (they show installed apps). Two films stalled with the device's storage and were made again.

## HW-98
- **1 PASS (D890 verified).** Super Mario 64 (tall cover) and Mario Kart 64 (no picture), ten times each way, Artwork library and Cover details: the cover is never blown up, not for one frame. hw98_1_tall_cover.jpg. Covers 3.5 s late: whole from their first frame in both. hw98_1_late_cover.jpg
- **2 PASS.** A 16:9, a square and a tall picture in both homes: the same as in qa-890, compared picture by picture (no difference). hw98_2_wide_square.jpg
- **3 PASS (D892 verified), but D894.** Artwork library, Card binder, Tiles, Grid, Case flow, themes Volt and Lobby: after Right from Play one key looks chosen; Play reads well at rest. hw98_3_windows.jpg. **Case flow's round keys (Achievements, More) turn the same colour as Play.** d894_caseflow_round_key.jpg
- **4 PASS (D893 verified), but D896.** hw98_4_swipes.jpg

  | home | what a finger does |
  |---|---|
  | Dashboard, 3 and 6 games | over the card and over the row: a flick one game, a long swipe several |
  | Dashboard, 44 games | over the card the same; the row runs under the finger and the chosen game stays, as the code means it |
  | Pocket classic, home | a long swipe several games; a flick below the card one game; **a flick on the card nothing, 2 of 2 (D896)** |
  | Pocket classic, list | 44 games: a page (15) a swipe, both ways, short or long; 6 games: the edge lights up, nothing else to show |
  | Cube menu, Hub look | over the games, in Systems and beside the cube: along the row |
  | Cube menu, Classic look | beside the big cube sideways: it turns; up / down: it tips to Settings and Apps and back; over its games: along them |

  Taps: Cube menu's Hub look picks and then opens; Dashboard and Pocket classic's list pick (the second tap not tried). NOT TESTED: a tap in Cube menu's Classic look.
- **5 PASS (D891).** Voltcap row, Right, Left, Right, Left held 2.7 s, late frames of all, no film running:

  | how | build | Right | Left | Right | Left | together |
  |---|---|---|---|---|---|---|
  | **44 games, app open for 3 min 42 s** | qa-891 | 15 of 212 | 8 of 215 | 7 of 214 | 9 of 214 | **4.6 %** |
  | 6 games, first round | qa-890 | 28 of 192 | 18 of 203 | 14 of 207 | 16 of 209 | 9.4 % |
  | 6 games, first round | qa-891 | 51 of 151 | 36 of 185 | 5 of 214 | 10 of 211 | 13.4 % |
  | 6 games, second round | qa-890 | 6 of 214 | 11 of 212 | 7 of 220 | 13 of 210 | 4.3 % |
  | 6 games, second round | qa-891 | 6 of 221 | 8 of 203 | 13 of 213 | 3 of 220 | 3.5 % |
  | right after a fresh start, as in the rounds before | qa-891 | 52 of 113 | 50 of 155 | 23 of 198 | 14 of 207 | 20.7 % |

  For the last line qa-888 had 16.9 % and qa-890 22.6 %, one measurement each. So the late frames belong to the first holds after a start, in every build; after that both builds run alike. The app was 44 s old in qa-891's first round. qa-888 itself was not measured the new way (it was no longer installed).
- **6** see below. 0 crashes.

## Left open by HW-97, HW-96, HW-95
- **HW-97.4, Bar's logo coming in: PASS (D884 verified).** Empty for 20 frames of 60 (0.33 s), the name in letters, then the logo in its place, no jump. hw97_4_bar_logo.jpg
- **HW-96.4 in part.** Taps: Spotlight, Console hub, Resume, Cinema, Cross menu, Channel grid, Hero tiles pick and open; Arctic hub and Game shelf pick (the opening tap not seen: in Arctic hub the row had moved on and it picked the neighbour). hw96_4_taps.jpg. NOT TESTED, no time left: news row, player bar and slider, dragging in Edit Home.
- **HW-96.5 PASS, one screen:** Twin showcase to the right and back. No picture (installed apps in it). Second screen: needs a Thor.
- **HW-96.7 PASS.** Choose a category as tiles: the glow ends above the name. hw96_7_glow.jpg. New: D898.
- **HW-95.2 PASS.** Cinema's R1 panel, all rows: no Endless tile. hw95_2_cinema_r1.jpg
- **HW-95.6 still open.** With the largest text (font 1.6, parts 1.5) the keys of Case flow and Airy still fit, so nothing scrolls; Airy showed D897. The windows of Resume and Cube menu have a scrolling key row at normal text size: cut cleanly at rest, while it scrolls NOT TESTED.

## Not run
HW-88, 90, 89 and older points (no time left); what needs a Thor; Steam, Peanuts and the music buttons (need the owner).

## New, all small
- **D894** Case flow's window: the round keys and Play in the same colour. d894_caseflow_round_key.jpg
- **D895** Cube menu: "Other apps, 22 games", then an empty category. d895_other_apps.jpg
- **D896** Pocket classic: a short flick on the game card does nothing. Film only.
- **D897** Airy's window with the largest text: a line cut at its lower edge. d897_airy_large_text.jpg
- **D898** Choose a category as tiles: the lit tile's name in the dark fade at the bottom. d898_name_in_fade.jpg

Not known whether older builds have D894 to D898 too.

## Put back
Settings compared entry by entry with the snapshot of the start: 1041 before, 1041 after, 12 differ: 11 counters and time stamps, and the place the Cube menu was last at. No setting differs. Theme Volt, Cube look as before. The 84 files of before are there, mine are gone, and so are my folders on the device. Brightness, screen timeout, rotation, font size, Wi-Fi, Bluetooth, do not disturb, density and volume (0) as before.
Production Voltcap 0.7.2 (installed 26 Dec 08:03) never opened for a test, in front again at the end.
