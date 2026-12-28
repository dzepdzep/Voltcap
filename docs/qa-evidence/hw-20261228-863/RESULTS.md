# Flip 2 check of qa-863-29eac42 (HW-75, HW-73, open parts of HW-58 to HW-62) - 28 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa on the owner's Retroid Flip 2, USB only, 56 of 60 minutes (08:14 to 09:10). Android 13, 1920x1080, battery 79-80 %, 26 degrees.
APK SHA-256 51177e91...04fe = CURRENT_TASK.md, installed over qa-858 with `install -r`. Made-up library, covers, achievements and saves, launches blocked. **0 crashes.**
Films were looked at frame by frame at 30 a second. Films and most screenshots stay on the owner's PC (they show installed apps).

## HW-75
- **1, what part 1 of 27 Dec found: D763, D764, D765 and half of D761 fixed; D760, D762, D766 better but not gone; Channel grid (D761) as before.**

| Defect | Result |
|---|---|
| D760 Tile home Big cover | No empty places and no standing still any more. **But while held the big cover isn't the picked game:** it runs one or more games behind the name; going Left the picked game stands outside or half cut at the left edge. Right is good most of the time. d760_bigcover_left_held.jpg |
| D760 Spotlight | Right PASS. Left: the picked game is in view now, but at moments small at the left edge, its neighbour bigger, its name missing. |
| D760 Arctic | Left PASS. Right: the picked card is often only a sliver at the right edge (about every second frame looked at). |
| D761 File select | PASS: pages are full at once, the picked file is always in view |
| D761 Channel grid | **FAIL:** pages still slide while held, both ways; the picked channel and its name are out of view, only a sliver at the edge |
| D762 game started from its window | Profile picture gone, cover flies once: PASS. **The bright home still flashes for one frame** (0.03 s; 27 Dec: 0.1 s). Mean brightness of three frames in a row: Voltcap row 27, 66, 18; Tile home 34, 48, 19; Grid 35, 70, 24 |
| D763 search "Collections as folders" | From Voltcap row PASS: "Only in Tile home", opens that page, the light stays. In Tile home itself: D770 |
| D764 Deck row | PASS: the pile is clear of the category names (held 4.7 % janky) |
| D765 Grid, pale theme | PASS: pills readable |
| D766 Big cover, sides | **Not gone:** a square cover now stands in a band with room above and below, but is still cut 3.5 % on each side (352 of 378 px wide shown): the first and last letter of its title are trimmed |
| Record flip held (preset 9) | Less empty than on 27 Dec, but the picked game is still only a thumbnail or a thin edge while held (6.6 % janky) |

- **2 PASS, D767 is not a defect.** "Apply with this background" by touch 5 of 5, by pad 5 of 5, each with the first press: preset "In use", "This background" ticked, home looks like it. On 27 Dec my own tap probably came while the page was still gliding (such a tap only stops the page).
- **3 PASS.** The receding row gets smaller all the way to the right edge, at rest and with Right held.
- **4 PASS at the normal size, FAIL at large text (D772).** Settings page: News, Game clip and Music player on with one press and off with one press in every one of the six layouts that has room; Achievements on its own in Side menu, Spotlight, Icon bar and Cross menu. Where nothing fits the page says so ("No free place now for ..."). Nothing lies over anything at the normal size. R1 > More tiles > Home parts by pad (Side menu): on, off, B closes the window.
  Large text: Hub, Spotlight, Cross menu clean. **Side menu: News lies over the console heading. Icon bar: News lies over "Never played". Voltcap row with the receding preset: the description lies over the category pills.** d772_large_text_parts.jpg
- **5 In part.** Side menu, with a video file of our own: it plays on its card, muted, not behind the home too; without video and picture: no card. Speed: 1.8 and 1.9 % janky with it, 1.4 and 1.3 % without (Right held 2 s).
  **FAIL, D768: it plays on behind an open game window** (its counter goes 6, 7, 8, 9 while the window is open). **D769:** the card stands there black for about 0.3 s before the video fades in.
- **6 PASS as far as it goes.** One player only, in its place; all five colours, each readable. Pad: Up reaches it, Previous / Pause / Next in order, Down leaves it. The made-up song has no length, so the bar, and pressing the buttons, are NOT TESTED.
- **7 PASS but for D773, D774.** All 13 applied and looked at: side_carts, row_even, row_deck, row_flip, bar_low, l_circuit, con_std, crate_shop, l_cross, cross_ember, memcard_rows, cinema_mixed, arctic_open. **memcard_rows: the achievements box covers the end of "Game Boy Advance" (D773). cinema_mixed: the name of a game without a cover is cut inside a word (D774).** The next preset takes the parts away. side_carts shows the picked game's name nowhere when its cartridge has a picture. A part placed by hand: NOT TESTED.
- **8 PASS.** Spotlight, "4 more backgrounds": Polar veil, Aurora, Winter peaks, Still dusk, Blurred art, each with one press, seen on the home; "Back to my background" gives the old one back.
- **9 PASS.** Switch found by search, on, Side menu cartridges in the real shape; GBA, SNES, N64, Game Boy, Genesis in the game window from the front, the side, behind and tilted: edges and backs fit. Off again. hw75_9_cartridges.jpg
- **10 PASS, much better.** Voltcap row, Right held 2 s, four runs each in turn: whole covers on 3.4, 2.3, 1.7, 2.3 % janky, off 2.9, 2.2, 1.7, 2.2 % (27 Dec: 26 and 9 %). p99 44 to 48 ms. (The row's look was that of a preset with cases, so not quite the row of 27 Dec.)
- **11** 72.6: PASS, Box collection in Grid: six boxes a row at their real sizes, L2 / R2 at once. 74.1 by pad: PASS: Down goes Apply, Use this background, more backgrounds, next preset, and Up the same way back; nothing cut. At large text only the list of Settings > Home was walked (PASS). Presets of 74.3 / 74.4: 51 presets applied with one press, their background on where the page offers one, and each home looked at: all in use, 0 crashes. Clean but for D778 (Arcade 1) and D779 (Trading cards 1 and 3); in Cinema 1 the achievements box lies over part of the big cover. Presets, by their place on the page: Tile home 1; Dashboard 1; Live tiles 1; Side menu 1; Cross menu 1; Spotlight 1, 3, 4; Icon bar 1; Shelf 1, 3; Hub 1; Resume 1, 3; Channel grid 1, 4; Library 1, 3; Timeline 1, 3; Consoles 1, 2; Hero 1, 3; Trading cards 1, 3; Cube 1, 3; Memory card 1; Case stacks 1, 3; Arcade 1, 4; Pocket Quest 1, 4; File select 3; Circuit 3; Cinema 1; TV room 1, 4; Green core 4; Coverflow details 3; Discs 3; Twin desk 2; Twin icons 2; Twin showcase 2; Box collection 4; Orbit 3; Airy 3; Night menu 3; Blades 3. **NOT TESTED for time:** Green core 3 (not reached), Bubbles 4, Camera 3, Panels 3, Magazine 3, Shop 3, Terminal 4, Storage 2, Stacks 3, Pocket classic 3, Pocket ribbon 3. Screensaver PASS: ten pictures, games only (and two installed Android games), no plain app. Golden frame, podium name: NOT TESTED (no mastered game, no play time in the made-up library).

## HW-73
- **1 In part.** Stats > This week / month / year: opened, whole, nothing cut; the made-up library has no play time, so only the empty page could be seen. Podium, calendar, Most played: NOT TESTED. Stats and the empty recap at large text: nothing cut.
- **2 PASS but for D771.** Filmed: Left to the week before, twice, Right back, R2 / L2 through week, month, year: title and page change in one go, never blank; the empty week says so in the middle; X opens Remove apps, B closes it.
  **D771:** the page says "earlier / later" for Left / Right, but right after opening they move between Week, Month and Year (Left does nothing at all). Only after Down do they change the week.
- **3 PASS but for the way back (D776).** The panel follows the pad at once, no getting stuck; Filters & look; all seven styles show their picture whole in the panel. A opens the save, so does a tap on the panel. **B goes back to another save than the one opened, 2 of 3 times (D776).** L1 / R1 go by console.
- **4 PASS as far as it goes.** Three cards, Last week / month / year; What should I play?: three games with covers, A opens one. Most played covers: NOT TESTED (no play time).
- **5 PASS.** Whole covers in Airy, File select, Pocket Quest, Cinema, Arctic, Library with small boxes; TV room untouched. Night menu's tilted card still cuts the cover a little at both sides ("ARFALL").
- **6 PASS.** Rummaged box: crooked, no box through another; Right held: boxes stand still, the label follows, the next box slides in.
- **7 PASS.** L1 without shortcuts, a game without achievements: icon and line in the middle, B closes. What the buttons do, Library, Accounts: whole. The app drawer has no search field; Add a shortcut > "zzz" says "Nothing matches." (small, top left, no icon).

## HW-58 to HW-62
- Steam (HW-62.2), Peanuts (HW-62.5): NOT TESTED (sign-in is the owner's; the QA app never syncs).
- HW-61.1 Tuner: NOT TESTED. The simulated tuner runs without a crash, but shows no notification in the QA app.
- Everything else open there needs a real account, a server, a phone or a renamed file: NOT TESTED.

## New, small
D768 to D779 in tools/qa/defects.json. D775: the console badge lies on the first letters of a square cover's title in Hub, Spotlight, Icon bar, Record crate; in Grid the picked game's achievement bar does. D777: in Grid the cover that flies at the start of a game is cut at both sides.
D778: preset Arcade 1 with its background, the console's name in pale green on the bright sun is hard to read. D779: Trading cards cut the top and bottom of a square cover though Whole covers is on. d778_d779_presets.jpg
What should I play? opened by touch: nothing lit, the first Down lights the first game (as wanted).

## Afterwards
- Snapshot put back, the app's own check OK. Settings files compared, 1022 entries before: layout, theme, background, text size, whole covers, cartridge shapes as before.
- Different, and left so: counters and times; three settings new in this version at "off" / "own"; "recap seen" marks; the tuner simulation's stock values; **the presets page remembers the last preset tried, so its Undo in the QA app no longer leads to the state before this check.** The snapshot doesn't hold that.
- My made-up covers, video and working folders removed from the device; nothing there that wasn't before. Screen dumps of my earlier checks (qa_clip) were cleared.
- Brightness, screen timeout, rotation, font size, Wi-Fi, Bluetooth, do not disturb: as before. The owner's Voltcap 0.7.2 not touched (last update still 26 Dec 08:03), in front again.
