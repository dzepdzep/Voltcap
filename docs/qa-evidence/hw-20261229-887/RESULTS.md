# Flip 2 check of qa-887-35eedac (HW-94, rest of HW-48, HW-76.2) - 29 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa on the owner's Retroid Flip 2, USB only. On the device from 15:32:09 to 15:48:33, **16 min 24 s with putting back: 1 min 24 s over the 15 minutes** (the tests ended after 14 and a half, putting back took longer than planned). Android 13, 1920x1080, 360 dpi, battery 79 to 80 %, 23.7 to 25.2 degrees.
APK SHA-256 7fe5b2fb...b8ea = the one given, installed over qa-886 with `install -r`, checksum on the device the same. Made-up library and made-up covers, the page "Who's playing?" passed before the first film, launches blocked. **0 crashes.** Films looked at at 60 frames a second.
Films and most screenshots stay on the owner's PC (they show installed apps). Contrast is measured on the screenshots.

## HW-94
- **1 PASS but for one line (D870).** Lobby: Grid's lit name 3.7 : 1 (was 1.3), Library's count 3.6, Timeline's "3 games" 4.3, Bar's count 3.7. **Consoles' heading "Nintendo 64 - 3 games" is white on pale grey, 1.6 : 1**; its dark edge makes it readable to the eye, but it is not 3 : 1. hw94_1_lobby.jpg
  Dark theme (Volt), before and after the update: Grid and Blades' home the same (1.1 and 0.5 % of the pixels differ), Bar differs only by its slowly moving background, Blades' window is the calmer green. hw94_1_dark_before_after.jpg
- **2 PASS (rests of D873 gone).** Airy's console name 4.4 : 1, Blades' console name 4.3, the game's name under a page's title 4.2. hw94_2_windows.jpg
- **3 PASS for the black frame (D874 verified):** none in 27 changes, single and held. **Held there is a bright flicker instead: D880.** d880_hero_held.jpg
- **4 PASS (D875 verified).** 2 games: Down five times, Up five times, held both ways: always the way you press. 3 and 5 as before. hw94_4_cross.jpg
- **5 in part (D876).** First visits, a press about every 0.9 s:

  | home | first frame |
  |---|---|
  | Case flow (15 changes), Case stacks (10) | complete, the app with only an icon too |
  | Rental shop (9 found on film) | the middle case complete; once the app beside it empty for 2 frames |
  | Disc station | Dreamcast, GameCube complete. **3DS, Game Boy, GBA, GBC: a blank silver disc for 4, 7, 8 and about 6 frames**, Game Boy's logo 3 late |
  | Storage boxes | complete, but a drawn cover (Game Boy) lacks its console picture for 2 |
  | Spotlight | 1 frame with black bars round the cover and the name beside its place; the drawn cover as in Storage boxes |

  Second visits are complete at once. Likely cause: for consoles without a disc of their own Disc station draws a generic disc with the console's branding, and warmLanding makes only the cover picture ahead. d876_left.jpg
- **6 PASS (D877 verified).** The label is in its place in the first frame in all 15 changes; moved to the left it stays there as well (5 changes). hw94_6_label.jpg
- **7 PASS (D878 verified).** The message lies under the status bar; the home moves by 0 px, also while L2 / R2 are pressed. hw94_7_message.jpg
- **8 PASS, 0 crashes.** L2 / R2 held 2.7 s, no film running, late frames of all:

  | home | build | R2 | L2 | R2 | L2 |
  |---|---|---|---|---|---|
  | Disc station | qa-886 | 1 of 214 | 1 of 213 | 1 of 218 | 1 of 217 |
  | Disc station | qa-887 | 1 of 219 | 1 of 218 | 2 of 215 | 1 of 216 |
  | Spotlight | qa-886 | 6 of 217 | 2 of 210 | 3 of 219 | 3 of 208 |
  | Spotlight | qa-887 | 2 of 211 | 2 of 210 | 2 of 217 | 1 of 210 |

  Holding L2 / R2 moves one category only. So also 12 quick presses each way, new build only (nothing to compare with): Disc station 0.5 to 1.9 % late, Spotlight 5.7 to 9.5 %.

## HW-48, the rest
2 (GameCube), 3 (Game Boy Advance) and 5 games (SNES), Endless on; six times on, three times back, back held 0.8 s.
- **Airy, Cards, Custom, Bar: PASS** with 2, 3 and 5. hw48_two_games.jpg
- **Panels: PASS with 3 and 5, FAIL with 2** (D882). d882_panels_two_games.jpg
- **Cinema: no Endless there**, the row stops at both ends (D883). d883_cinema_end.jpg
- **Swipe, 3 games: PASS in Voltcap row and Tiles.** Bar: a swipe on the covers does nothing; its code knows taps only. The other homes' swipe NOT TESTED.

## HW-76.2, L2 / R2 with covers missing, covers 3.5 s late
R2, R2, L2, L2, back on Nintendo 64 with the covers there. **Spotlight, Hub, Bar, Live tiles, Hero tiles, Side menu: PASS on film**, the tiles keep their places. Grid: the same on the screenshots before and after, its film broke off after 2 s. In the films the covers came in while another category was on the screen, so the moment itself was not seen. Library NOT TESTED, no time left. hw76_2_late_covers.jpg
Seen: black waiting tiles in four homes (D884).

## Older open points
- HW-93.5, Bar, Left / Right: PASS, name and covers move together.
- HW-90, a song in the R1 panel: can't be tested with this build. The panel says that the compatibility version has no playback control; it needs a full build. The panel's own writing in Lobby reads (4.3 : 1 and more).
- NOT RUN: HW-82 (Master System), HW-89 and HW-90.5 (need a Thor), Steam, Peanuts and music buttons (need the owner).

## New, all small
- **D879** Rental shop's sign: Game Boy's logo dark blue on black, of Game Boy Color only "COLOR" reads. d879_shop_sign.jpg
- **D880** Hero held: the bright background of a game already passed stands for 1 to 3 frames between dark grounds.
- **D881** Airy's window: the lit Play key is cut flat at its top; the same in qa-886. d881_airy_play.jpg
- **D882** Panels, 2 games, Endless: every other Right goes left.
- **D883** Cinema ignores Endless.
- **D884** Late covers: black waiting tiles in Spotlight, Hub, Bar, Hero tiles; Bar's big name missing while its logo loads.

## Put back
Settings compared entry by entry with the snapshot of the start: 1039 before, 1039 after, 11 differ, all of them counters and time stamps. Theme Volt again. The 84 files of before are there, mine are gone, and so are my folders on the device. Brightness, screen timeout, rotation, font size, Wi-Fi, Bluetooth, do not disturb, density and volume (0) as before.
Production Voltcap 0.7.2 (installed 26 Dec 08:03) never opened for a test, in front again at the end.
