# Flip 2 check of qa-890-51613bd (HW-97, HW-96, what HW-95 left open) - 29 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa on the owner's Retroid Flip 2, USB only. On the device from 19:02:59 to 19:17:12, 14 min 13 s with putting back. Android 13, 1920x1080, 360 dpi, battery 79 to 80 %, 27.0 to 28.2 degrees.
APK SHA-256 fd271bbf...1719 = the one given, installed over qa-888 with `install -r`, checksum on the device the same. Made-up library and made-up covers, the page "Who's playing?" passed before the first film, launches blocked. **0 crashes.** Films looked at at 60 frames a second.
Films and most screenshots stay on the owner's PC (they show installed apps). One film froze (Panels' window; the device's recorder, not the app): that check was done again with a picture after each press.

## HW-97
- **1 PASS (D885 verified).** Panels, Blades, Airy, Case flow, Hero, Spotlight, Artwork library: from Play Right five times, Down five times: one key always has the light. A tap on "B Back" closes each of the seven. hw97_1_windows.jpg. New: D892.
- **2 PASS for black frames (D886 verified), but D890.** Super Mario 64 (cover) and Mario Kart 64 (none): ten times each way in Artwork library, Dashboard, Cinema, Arctic hub, six times in Hero tiles: no black frame. hw97_2_no_black.jpg. **Artwork library, going to the game without a picture: the old cover blown up for one frame, 10 of 10.** Home just opened, L2 / R2: the big picture is there after 0 to 4 frames in Artwork library and Hero tiles (not measured with qa-888).
- **3 PASS (D887 verified).** Voltcap row, Endless: 2 games, three swipes left, three right, each the way of the finger. 3 and 5 games, Left / Right held: PASS. hw97_3_row_swipe.jpg
- **4 PASS (D888 verified), but D890; Bar's logo NOT TESTED.** Pictures 3.5 s late: the place is empty for 18 to 20 frames (0.3 s), then the name, then the logo in its place, no jump, in Hero tiles, Artwork library, Cinema, Arctic hub. hw97_4_late_logo.jpg. **Artwork library: the late cover comes in blown up and jumps to its right size 4.5 s later.** Bar's logo was already in memory when its game came.
- **5 PASS (D889 verified).** DS to NES: the DS gives way to the NES's own ground after 0.37 s, then the cover fades in: Spotlight, Hub, Bar. With quick covers no ground in between (looked at in Spotlight only). hw97_5_late_cover.jpg
- **6 PASS (D876 verified).** Disc station: "Other apps" and 3DS, Dreamcast, Game Boy, GBA, GBC, GameCube, Genesis, N64, DS, NES complete in the first frame. Game Boy's drawn cover has its console in the first frame in Spotlight and Storage boxes. hw97_6_first_frame.jpg. Seen besides: in Spotlight a few app icons further along the row come 2 frames late.
- **7 Spotlight PASS, Voltcap row FAIL (D891), 0 crashes.** Held 2.7 s, late frames of all, no film running, qa-888 right before the update:

  | home | build | Right | Left | Right | Left | together |
  |---|---|---|---|---|---|---|
  | Voltcap row | qa-888 | 51 of 121 | 41 of 171 | 16 of 204 | 11 of 209 | 16.9 % |
  | Voltcap row | qa-890 | 53 of 117 | 44 of 165 | 35 of 180 | 18 of 203 | 22.6 % |
  | Spotlight | qa-888 | 44 of 158 | 11 of 211 | 5 of 216 | 5 of 211 | 8.2 % |
  | Spotlight | qa-890 | 39 of 170 | 5 of 213 | 5 of 219 | 2 of 217 | 6.2 % |

  One measurement each, and qa-890 had only just been installed. To be measured again before anyone looks for a cause.

## HW-96
- **1 PASS.** Bar, Spotlight, Console hub, Game shelf, Disc station, Resume, Custom: a flick of 110 px = one game, a swipe of 620 px three or four, both ways; picture and name follow, nothing jumps back.
- **2 PASS.** Live tiles a page; Channel grid and Hero tiles a column, a long swipe several columns. Cinema, Arctic hub: along the row, up / down to the next row and back. Cross menu: up / down games, sideways categories.
- **3 PASS.** Endless on: Bar (3 and 2 games), Channel grid, Live tiles go round the end and on the same way. Off: Bar stops at both ends, Channel grid at its start. hw96_3_bar_endless.jpg
- **4 PASS in part.** Bar and Live tiles: a tap picks, a second one opens. hw96_4_tap.jpg. A swipe in from the left edge in Bar moves no game. NOT TESTED: other homes' taps, news row, player bar and its slider, dragging in Edit Home.
- **5 PASS in part, one screen.** Twin icons up and down a row at a time. Twin showcase to the left; to the right NOT TESTED (that flick began on the big picture, which takes none). Second screen: needs a Thor.
- **6 Done.** A long swipe sideways (at half height and low) and up (left and right side):

  | home | does a finger get you further? |
  |---|---|
  | Side menu | yes, the row scrolls |
  | Library | yes, the grid scrolls up and down |
  | Timeline | yes, the line scrolls |
  | Cover details | yes, on the covers, game by game |
  | Blades | sideways changes the blade; up / down in the games list NOT TESTED |
  | Dashboard, Pocket classic, Cube menu | **no, nothing moves (D893)** |

- **7 NOT TESTED** (no time left).

## What HW-95 left open
- 1, Panels with 3 and 5 games, Endless: six on, three back, held back: **PASS.** hw95_1_panels.jpg
- NOT TESTED, no time left: Cinema's tiles in the R1 panel, a key row that really scrolls. Bar's logo coming in: see HW-97.4.

## Not run
HW-88, 90, 89 and older points (no time left); HW-89 1 to 5, HW-90.5, HW-96.5's second screen (need a Thor); Steam, Peanuts and the music buttons (need the owner).

## New, all small
- **D890** Artwork library: a tall cover is blown up over the whole screen for one frame when you leave it, and for seconds when it comes late. d890_artwork_library.jpg (the third picture is right again, the fourth is the late cover)
- **D891** Voltcap row held: more late frames than qa-888 in one measurement.
- **D892** Artwork library's game window: Play and the lit key are the same orange. d892_two_orange_keys.jpg
- **D893** Dashboard, Pocket classic, Cube menu: a finger doesn't move the games.

## Put back
Settings compared entry by entry with the snapshot of the start: 1041 before, 1041 after, 13 differ. 11 are counters and time stamps, one is the same list of made-up covers in another order, one is the last blade open in the Blades home (Games before, Settings now), which the QA app remembers. No setting differs. Theme Volt. The 84 files of before are there, mine are gone, and so are my folders on the device. Brightness, screen timeout, rotation, font size, Wi-Fi, Bluetooth, do not disturb, density and volume (0) as before.
Production Voltcap 0.7.2 (installed 26 Dec 08:03) never opened for a test, in front again at the end.
