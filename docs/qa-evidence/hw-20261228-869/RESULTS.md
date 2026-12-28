# Flip 2 check of qa-869-5482981 (HW-79, 78, 77, 76, open parts of 75 and 73) - 28 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa on the owner's Retroid Flip 2, USB only, 13:14 to 13:58 (44 of 60 minutes). Android 13, 1920x1080, 360 dpi (480 dp high), battery 79-80 %, 28 degrees.
APK SHA-256 65bb34ff...caf6 = CURRENT_TASK.md, installed over qa-863 with `install -r`. Made-up library, covers, achievements and saves, launches blocked. **0 crashes.**
Test covers with their edges marked: square "STARFALL TACTICS" (its logo picture is missing on purpose), tall 2:3 "TALL TOWER", wide "WIDE WORLD RALLY". Films at 30 a second, looked at frame by frame. Films and most screenshots stay on the owner's PC (they show installed apps).

## HW-79
- **1 PASS (D797).** Whole covers on, all 14 windows (Airy, Arctic, Classic, Cards, File select, Night, Panels, Blades, Green Core, Magazine, Live, Resume, Timeline, Cube) with the square, the tall and the wide cover: the frame has the cover's shape, no empty bars, nothing cut. Opening and closing filmed: the cover grows out of the row and goes back without a jump. hw79_1_windows.jpg
  Small things seen there: **D808** (File select: a gap), **D812** (Resume), **D814** (Cube), **D815** (Night). Panels: with a small cover the header band shows the cover a second time.
- **2 PASS.** Whole covers off: the same frames and tiles as before in Classic, Airy, Cube, Panels, Grid, Spotlight and Library. On again: fine.
- **3 PASS, all five.** Terminal: the story under the facts, whole (D798). Storage: columns under each other (D800). Pocket Quest: the first achievement whole (D801). Cinema with three games: tiles stand still (D802). Record crate: the keys at the foot, also after More and B (D799); with More open they jump to the middle, that is D807, fixed in 870. At the largest text a fourth fact is cut there: **D816**.

## HW-78
- **1 PASS as far as it goes.** Studio, Airy, Cube: no empty lines (D788). Case flow, Cinema, Library, Panels, Side menu opened and closed: nothing in the window moves once it stands, and it closes without a jump (filmed, pictures held back 900 ms, opened right after holding Right). The small cover was in the window from its first full frame, so a picture arriving after the window is open was not seen on film. A made-up game has only a cover and no screenshot, so "scenery fills the band" (D789) is NOT TESTED; a cover on its own stands whole and small in the middle of the band.
  popclip.sh + popclip.py on Pocket Quest, Cube, Studio, Airy: everything PASS; its one FAIL (Pocket Quest's Status page, "TROPHIES ... cut, 15 of 37 px") is a false alarm, that page scrolls and fades out there. R1 and fast presses not part of this run.
  **D791 does not reach the Flip 2:** Pocket Quest shows two buttons (Play game, Status) and an arrow; Trophies, More and what More opens are all reached by pad, B goes back. The new rule holds below 420 dp height, the Flip 2 has 480.
  **D809:** Library and Hero carousel show no game name at all when the logo picture can't be loaded. **D813:** Case flow, thin stubs under Play / Details.
- **2 PASS (D790).** TV room, Grid, Dashboard and Hub, text at normal size and at the largest: no "..." in the story anywhere. Normal size: the whole story in Grid, Dashboard and Hub. Largest: whole in Dashboard and Hub; Grid lets it fade out with "Full story on Details". TV room's Info scrolls. hw78_2_story.jpg
- **3 PASS (D787).** Green Core in Lime, Cyan, Amber, Red, White, Green: menu, bar, panel, status bar and window all in that colour.
- **4 PASS (D792).** Category and game name above the Side menu's row; long names slide; the name changes with the press; L2 / R2 fine; switch off and on works; News and Achievements parts don't touch it, also at the largest text.
- **5 PASS but for D810.** Live tiles: shortcuts whole, all one size, normal and largest text (D793). Cinema by steps: nothing covered, no jump (D795); **held Left: the picked game is half to almost all outside the left edge (D810).** Grid: badge top left and count beside each other (D794). Live tiles: the orange marker covers the count's last digit (**D811**).

## HW-77
- **1 In part.** Right and Left held 3 s each:

| Home | Result |
|---|---|
| Tile home Big cover (D760) | PASS both ways: the big framed one is always the picked game, whole on screen |
| Spotlight (D760) | PASS both ways |
| Arctic (D760) | Not fixed. Right: the picked card stands at the right edge, now and then only half of it in view. Left: often half cut at the left edge. d760_d761_held.jpg |
| Record flip (preset 9, D760) | Not fixed: the picked game is a thumbnail or a thin edge while held. **New, D818: the News card jumps between two places several times a second.** d818_news_jumps.jpg |
| Channel grid (D761) | Not fixed: pages still slide while held, two half pages side by side, the picked channel out of view. One press at a time glides. d760_d761_held.jpg |

- **2 PASS (D762, D777).** Started from the window in Voltcap row, Tile home and Grid: the light goes down in one move (mean brightness Voltcap row 25, 23, 21; Tile home 34, 30, 19; Grid 34, 30, 20), no bright frame. Grid: the flying cover is whole.
- **3 PASS but for D819.** Square, tall and wide cover: nothing cut in Big cover, Trading cards and Grid (D766, D779). Badge at the foot, clear of the title (D775). Hub, Spotlight, Icon bar whole too; **in Hub and Icon bar the picked game's frame stays square, so a tall or wide cover stands in it with empty strips (D819).** Record crate cuts the covers to a square sleeve on purpose. Cinema and Arctic: the long name without a logo is whole (D774); in Cinema's presets with narrow cards, games without a cover show their whole name on the card.
- **4 PASS (D768, D769).** Side menu's Game clip: no black card first, it fades in; it stands still behind the game window (counter 3 before, 3 after) and plays on after B; no sound player started.
- **5 PASS (D772, D773).** Largest text: News whole and clear of everything in Side menu and Icon bar; description whole and clear of the categories in the receding row (Voltcap row, preset 8); memcard_rows: "Game Boy Advance" whole beside the achievements bar, at the largest text the bar goes away.
- **6 PASS (D776), small rest D820.** B from a save's window lands on the same save 5 of 5, also far down the list. L1 / R1 to the next console: there in 0.25 s, right save outlined. **From the last console round to the first, or back: the list walks through every console in separate pushes for 1.0 s and more, nothing outlined, while the side panel already shows the new save (D820).** It ends on the right save every time. d820_vault.jpg
- **7 PASS.** Recap: right after opening Left goes to last week, Left again to the week before, Right back (filmed, D771). Search "Collections as folders" in Tile home, twice: the light lies on the switch and stays (D770). Arcade 1 with its background: the console's name stands on a dark pill, readable (D778). On the cabinet's side the cover is mirrored, letters backwards.

## HW-76
- **1 PASS (D780, D781), small rests.** One screenshot each with the square, the tall and the wide cover in all 17 homes: **no blurred copy of a cover behind or beside another anywhere**; frame, glow and badges stand on the cover itself in Voltcap row, Tile home, Big cover, Grid, Side menu, Spotlight, Circuit, Library, Timeline, Consoles, File select and Carousel. hw76_1_covers.jpg
  Rests: Hub, Icon bar, Hero tiles keep a square frame (D819). Arctic and Cinema (also Live tiles' wide tiles) crop a square or wide cover in the wide tile, a tall one stands whole (**D821**). Carousel, and the Voltcap row's wide card: the console badge lies on the title's first letters (**D817**). Library: the story in the side panel is one line that slides, no fault.
- **2 PASS for covers that come late, on nine homes.** The test app restarted with every cover held back 5 s (Voltcap row, Tile home, Grid, Hub, Spotlight, Library, Circuit, Carousel, Consoles): the empty tiles keep their places, and when the covers come no neighbour moves sideways; a tile only gets as low as its square or wide cover, badges go with it. hw76_2_late.jpg
  Right held 3 s, then R2 / L2, in all 16 homes (covers already in memory by then): tiles and badges stay in their row, no gaps. Two small things: **D823** (L2 shows the first games for one to three frames in nine homes) and **D824** (Arctic's strip empty for 0.2 to 0.3 s). Held with the covers still missing: NOT TESTED.
  `gfxinfo`, Voltcap row, Right held: **PASS.** Three runs each, taken in turn: Whole covers on 4.2, 0.6, 2.2 % janky (p50 23 to 28 ms, p90 32 to 44 ms); off 2.8, 4.5, 4.0 % (p50 24 to 25 ms, p90 34 to 40 ms). 27 Dec before the repair: 26 %.
- **3 PASS.** See HW-79.2: off, tiles full as before; on again.
- **4 PASS but for Arctic (D782) and Spotlight (D822).** Voltcap's text at its largest, the parts each page offers switched on, Case flow, Circuit, Consoles, Cover details, Cross menu, Memory card, Icon bar: nothing over the layout's words. **Spotlight with News and Description: the hints at the foot need two lines at that size, the description lies over "ACHIEVEMENTS", "START" and "OPTIONS".** **Arctic: the News card half covers "/ 10" of the achievements in the facts line.** In Circuit, Consoles and Cross menu there is no room at that size, so News simply stays away. hw76_4_5.jpg
- **5 PASS (D783).** Circuit and Cross menu with a pale theme in its own colours, on Game Boy Advance and on All: names, facts, categories and buttons readable; the smallest words (Circuit's chip numbers) are faint but there. The Cross menu crops covers in its wide tiles too (D821).
- **6 PASS with made-up photos (D785, D786).** Two plain test photos put in as "Disc / cartridge" (Game Boy Advance, Game Boy Color), look Cartridge & disc, turned to 0, 55, 90, 180, 235 degrees and tilted: the sides follow the photo's outline, front, sides and back fit together, no board sticks out. The dark Game Boy Color cartridge (a game that also runs on Game Boy) has a solid grey back, not see-through. A real cartridge photo was not tried. hw76_6_photo.jpg

## HW-75, what was open
- **7 PASS.** Side menu, News switched on by hand, then preset 4 and preset 1: News is still on.
- **Music player parts NOT TESTED:** they need real music on the device; a made-up song has no length.
- **11 NOT TESTED:** golden frame and podium name need a mastered game with play time.

## HW-73, what was open
- **1 NOT TESTED:** a recap with play time (podium, calendar, Most played). The made-up library has none and there is no test hook that adds some.

## New defects
- **D808** (medium): File select: after B the picked file's place stays empty for about 0.3 s (9 frames of 30/s, filmed twice) before the card turns back in.
- **D809** (medium): Library and Hero carousel windows: no game name at all when the game's logo picture can't be loaded; on the Icon bar home the big name above Play is missing the same way (the small label beside the row has it).
- **D810** (medium): Cinema: with Left held the picked game is half to almost fully outside the left edge the whole way; with Right held it stays in view.
- **D811** (low): Live tiles: the small orange marker of the picked tile covers the last digit of the achievements count (count in the corner).
- **D812** (low): Resume: the DISCOVER / JUMP BACK IN label lies on the cover's title in the game window.
- **D813** (low): Case flow window: a short bright stub under Play and Details (a 70 dp and 50 dp wide 'reflection' under pills about 290 dp wide).
- **D814** (low): Cube: while the cover flies into the window an empty frame already stands at its place, and the cover passes over the game's name (about 0.3 s, opening and closing).
- **D815** (low): Night menu: the slanted frame cuts the cover's corners, the first letters of its title are gone (square, tall and wide; home and window).
- **D816** (low): Record crate at the largest text: the fourth fact (Trophies 8 / 10) is cut in half above Play.
- **D817** (low): Hero carousel, and the Voltcap row's wide card: the console badge lies on the first letters of a square or wide cover's title.
- **D818** (medium): Voltcap row, preset Record flip (row_flip): the News card jumps between two places several times a second while Left or Right is held.
- **D819** (low): Hub, Icon bar and Hero tiles: the picked game's frame stays square, a tall or wide whole cover stands in it with empty strips (Spotlight, Grid, Side menu, Circuit fit the frame to the cover).
- **D820** (low): Save Vault by console, L1 or R1 round the end (last console to first or back): the list walks through every console in separate pushes for a second or more, nothing outlined, while the side panel already shows the new save; it does end on the right save.
- **D821** (low): Arctic, Cinema and Live tiles: a game with only a square or wide cover (no wide picture) has it cropped in the wide tile, its title cut or gone, though Whole covers is on; a tall cover stands whole there.
- **D822** (medium): Spotlight at the largest text, News and Description on: the hints at the foot wrap to two lines and the description lies over ACHIEVEMENTS, START and OPTIONS.
- **D823** (low): Side menu, Spotlight, Hub, Icon bar, Circuit, Hero tiles, Library, Timeline and File select, L2 back to a category with a remembered game: for one to three frames the row stands at its first games, then it is at the remembered one (Voltcap row, Tile home and Grid go there directly).
- **D824** (low): Arctic, R2 or L2 to another category: the strip of games is empty for 0.3 s (R2) or 0.2 s (L2) while the name, story and picture are already there, then the games slide in from the side.

## Not tested
- Steam sign-in, Peanuts (the owner's). HW-80 (needs 870). HW-75 and HW-73 as above. HW-78.1 with a real screenshot.

## Pictures (made-up games only)
hw79_1_windows, hw79_3_five, hw78_2_story, hw78_3_greencore, hw78_4_5, hw77_3_covers, hw77_3_narrow, hw77_5_largest_text, hw76_1_covers, hw76_4_5, hw76_6_photo, d760_d761_held (D760, D761, D810), d808_d814_films, d818_news_jumps, d823_l2_back, d824_arctic, d820_vault, small_ones (the small new ones).

## After the check
- Test app's settings put back from the snapshot taken at the start and compared: 1032 entries, 15 differ, all counters, time stamps, the last page, the active preset's mark and the presets' "Undo" memory (trying presets changes those two).
- Its files folder: the same 85 files as before. The check's own files, folders and test photos removed from the device. The seven old screen readouts in qa_clip were overwritten with new ones of the same name.
- Brightness, screen time-out, rotation, text size, density, Wi-Fi, Bluetooth, do-not-disturb: as before. The device's own text size was never changed.
- The real Voltcap: not touched, install date still 26 Dec 2026 08:03, in front again at the end.
- Twice (13:46 to 13:49 and 13:51 to 13:52) the device's storage was slow, single screenshots took 10 s and more. The app was idle then; the one film it spoiled was made again.
