# Retroid Pocket Flip 2, 25 Dec 2026 - qa-831-319ffb7 (LEVEL 1, QA app only)
Device 2037b27d on USB, Android 13, 1920x1080 @ 360 dpi, battery 79-80 %, 27.5-29.5 C. APK SHA-256 78adb53e...b0ca = CURRENT_TASK.md, signer
4d133dde. The QA app that was installed (0.6.72, 15 Nov) had the older key a48b27ed: the owner approved removing it in chat; its files
(11,542, sizes checked) and APK were copied to the owner's PC first. The owner's Voltcap (0.7.1 / 82) was not touched, checked before and after.
Input time about 13 minutes (limit 15). Crashes: 0. Launches blocked. Settings snapshot restore: OK; device settings unchanged afterwards.
Stand-in library and synthetic RetroAchievements sets; no covers were loaded, so everything below is the no-cover look. Full
screenshots, dumps and logs stay on the owner's PC (they show the owner's installed apps).

| Request | Result |
|---|---|
| HW-55.1 achievements | PASS for the full list (10 and 120), a row's details and the window's page on Classic (RetroAchievements stand-ins). Steam, the other views, Wi-Fi off: NOT TESTED (Steam needs the owner's sign-in) |
| HW-55.2 unlock moment | PASS: Volt capsule, Trophy flip and Glow burst play over the window's page; B skips and the page stays; not again the next time. Sound, A / tap to skip, closing by itself, the setting's own page: NOT TESTED |
| HW-55.3 R1 tiles | PARTIAL: Tiles - Badges, Corners, Row change the home; Classic - Corners does. **FAIL D593** (L1 / R1 page flip). Every other tile, held tiles, Spotlight: NOT TESTED |
| HW-55.4 alignment | NOT TESTED (search lists it; the page was not reached) |
| HW-55.5 late cover | NOT TESTED |
| HW-54 nothing jumps | **FAIL on Arctic, D594.** No move of the compared controls (QaClip, 3 stops each, games with and without details) on Bar, Library, Artwork library, Storage grid, Disc station, Arcade, Cinema, Resume; Terminal and Green core by eye only. Ten-game walks, x1.3, game windows: NOT TESTED |
| HW-53 no empty pictures | PARTIAL: a console picture or logo on 11 HW-54 homes. **FAIL on Artwork library, D595.** Real covers, year recap, second screen, speed before / after: NOT TESTED |
| HW-52 small fixes | PARTIAL: Arctic's rail whole with Settings and one-line clock at x1.0, but the clock runs late (**D596**); Rental shop with 37 games whole. The rest: NOT TESTED |
| HW-51 settings | PARTIAL: search finds "Steam achievements", "Home app", "Cover light", "Quick menu". Landing on the setting: NOT TESTED (see below) |
| HW-50 movement | PARTIAL: one step, back, five quick steps on Game shelf, Cross, Case flow, Cube hub, Orbit deck, Case stacks, File select, Bubbles, Rental shop, Cinema, Arctic: ends on the right game. No motion was judged frame by frame; hold 2 s: NOT TESTED |
| HW-49 R1 panel | PARTIAL: visible captions whole on Quick (x1.0, x1.3) and Device (x1.0). AutoTDP toast, first touch, Device at x1.3: NOT TESTED |

## New defects
- **D593** R1 panel: after it opens, R1 (or L1) does nothing until a D-pad press. Classic, Tiles and Spotlight, 3 of 3: R1, R1 - still Quick;
  Down, R1 - Device. NotificationsPanel's `onPreviewKeyEvent` needs a focus inside the sheet and nothing takes it on opening
  (`firstTileFocus` is asked only when `focusAfterFlip > 0`). `r1_open_R1_R1_down-then-R1.jpg`
- **D594** Arctic: the rows move 32 px down and back when a game's facts take two lines (All 497 > 529 > 497), seen in two runs. Two lines are
  kept only when the column is under 430 dp x font scale (`two` in ArcticInfo); at 16:9 the four facts still wrap. `arctic_row_jump.jpg`
- **D595** Artwork library: the game's name lies over the console's picture (ActRaiser, Crazy Taxi, Daxter, Donkey Konga). `ArtlessHome(artless,
  0.5f)` puts the picture in the upper half, where the panel's name is. `artlib_name_on_console.jpg`
- **D596** Arctic: the clock on the rail stayed at 6:56 while the status bar said 6:57 (it is read every 20 s, not at the minute).

## Look again by hand (not counted as defects)
- Settings opened with a search text (test hook): the first Right only outlined "Home" in the side menu, A then stayed there (6 of 6). Does the
  pad reach the results from the search field as a person uses it?
- Case flow, Case stacks: a GameCube game without a cover is a plain coloured block, while Game shelf draws its case.
- The full achievements list says "Chrono Trigger (USA)", the window "Chrono Trigger".
- Classic, tile walk: Badges / Header / Row read "no effect" with the category screen left open over the home by the run itself: void, NOT TESTED.

## Frame times (gfxinfo, the walk only: janky % / p50 / p90 ms)
Bar 2.8/11/26, Library 5.6/13/30, Artwork library 0.4/16/16, Terminal 1.7/5/10, Storage grid 2.1/22/27, Green core 3.4/16/30, Disc station
1.2/25/28, Arcade 1.6/24/30, Arctic 3.9/12/21, Cinema 1.2/15/17, Resume 4.0/16/21, Game shelf 1.7/13/18, Cross 0.4/12/15, Case flow 1.6/16/21,
Cube hub 1.1/16/19, Orbit deck 1.6/17/24, Case stacks 0.8/12/22, File select 1.7/13/17, Bubbles 2.8/15/20, Rental shop 3.2/13/19. 120
achievements scrolled 1.8/18/24. Unlock moment (with the window opening): Volt 8.9/16/26, Flip 7.6/15/23, Burst 3.1/13/15. (Artwork library's
walk pressed Right, which stays on its buttons.)
